package com.nexusteam.internal;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Environment;
import android.util.Log;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Resolves {@code @color/}, {@code @string/}, {@code @drawable/} against
 * BlackLogics project data under {@code .blacklogics/data/<sc_id>/...}.
 * Drawable fallback is WHITE (never pure black).
 * Java 7 compatible.
 */
public final class ResourceResolver {

    private static final String TAG = "BL_ResourceResolver";
    private static final Pattern COLOR_TAG = Pattern.compile(
            "<color\\s+name\\s*=\\s*\"([^\"]+)\"\\s*>([^<]+)</color>",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern STRING_TAG = Pattern.compile(
            "<string\\s+name\\s*=\\s*\"([^\"]+)\"[^>]*>([^<]*)</string>",
            Pattern.CASE_INSENSITIVE);
    /** <dimen name="x">16dp</dimen> — project dimens were never read at all. */
    private static final Pattern DIMEN_TAG = Pattern.compile(
            "<dimen\\s+name\\s*=\\s*\"([^\"]+)\"[^>]*>([^<]+)</dimen>",
            Pattern.CASE_INSENSITIVE);
    /** <item name="x" type="id"/> and <item type="id" name="x"/> */
    private static final Pattern ID_TAG_A = Pattern.compile(
            "<item\\s+[^>]*type\\s*=\\s*\"id\"[^>]*name\\s*=\\s*\"([^\"]+)\"",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern ID_TAG_B = Pattern.compile(
            "<item\\s+[^>]*name\\s*=\\s*\"([^\"]+)\"[^>]*type\\s*=\\s*\"id\"",
            Pattern.CASE_INSENSITIVE);
    /** <item name="x" type="dimen">16dp</item> (Sketchware style) */
    private static final Pattern ITEM_DIMEN = Pattern.compile(
            "<item\\s+[^>]*name\\s*=\\s*\"([^\"]+)\"[^>]*type\\s*=\\s*\"dimen\"[^>]*>([^<]+)</item>",
            Pattern.CASE_INSENSITIVE);
    /** <item android:color="#fff" android:state_...="true"/> inside res/color/name.xml */
    private static final Pattern COLOR_ITEM = Pattern.compile(
            "<item\\s+[^>]*color\\s*=\\s*\"([^\"]+)\"",
            Pattern.CASE_INSENSITIVE);
    /** <item name="x" type="color">#FF0000</item> */
    private static final Pattern ITEM_COLOR = Pattern.compile(
            "<item\\s+[^>]*name\\s*=\\s*\"([^\"]+)\"[^>]*type\\s*=\\s*\"color\"[^>]*>([^<]+)</item>",
            Pattern.CASE_INSENSITIVE);

    private static String scId = "";
    private static final Map<String, Integer> colorCache = java.util.Collections.synchronizedMap(new HashMap<String, Integer>());
    private static final Map<String, String> stringCache = java.util.Collections.synchronizedMap(new HashMap<String, String>());
    private static long colorCacheTime = 0L;
    private static long stringCacheTime = 0L;
    private static final Map<String, String> dimenCache = java.util.Collections.synchronizedMap(new HashMap<String, String>());
    private static final java.util.Set<String> idCache = java.util.Collections.synchronizedSet(new java.util.HashSet<String>());
    private static long treeStamp = -1L;
    private static long treeLastScan = 0L;

    private ResourceResolver() {}

    /** Bind to a project (call when editor opens a project). */
    public static void setScId(String projectScId) {
        String next = projectScId == null ? "" : projectScId.trim();
        boolean changed = !next.equals(scId);
        scId = next;
        if (changed) {
            synchronized (styleCache) { styleCache.clear(); nightStyleCache.clear(); }
            synchronized (nightColorRaw) { nightColorRaw.clear(); }
            colorCache.clear();
            stringCache.clear();
            dimenCache.clear();
            idCache.clear();
            fileIndex = new HashMap<String, File>();
            colorCacheTime = 0L;
            stringCacheTime = 0L;
            treeStamp = -1L;
            indexStamp = -1L;
            indexBuilt = false;
            quickDone = false;
        }
        Log.d(TAG, "bound sc_id=" + scId);
        // Build the file index + parse the whole tree OFF the UI thread. Doing this lazily
        // from the first widget blocked the main thread for seconds on a real project
        // (hundreds of drawable xml files) — the canvas froze right after returning from
        // the code editor, then ANR'd.
        startBackgroundScan();
    }

    // -------------------------------------------------------------------------
    // Threading + file index (all lookups must be cheap on the UI thread)
    // -------------------------------------------------------------------------

    private static volatile boolean scanning = false;
    /** Replaced as a whole when a scan finishes: a lookup never sees a half built / empty index. */
    private static volatile Map<String, File> fileIndex = new HashMap<String, File>();
    /** The map the running scan fills (null when no scan runs). */
    private static volatile Map<String, File> indexTarget = null;
    /** A lookup missed while a scan was running -> the canvas must redraw once the scan is done. */
    private static volatile boolean missedWhileScanning = false;
    private static volatile Runnable resourcesReadyListener = null;

    /**
     * True when the drawable file index has been built at least once. A lookup that misses while
     * this is false is not a real miss — the scan simply has not run yet (this is what turned
     * project images into {@code default_image} right after switching screens).
     */
    public static boolean isIndexReady() {
        // NOT "the map is not empty": a project whose drawables live only in its image library
        // (or that has no drawable at all) never filled this map, so it stayed false forever and
        // every image lookup re-walked the tree and re-posted its retry on the UI thread.
        return indexBuilt;
    }

    /** True once a scan has finished, whatever it found (an empty project is a valid result). */
    private static volatile boolean indexBuilt = false;

    /** Called on the UI thread after a scan that some lookup missed (drawables / colours were not ready yet). */
    public static void setOnResourcesReady(Runnable r) { resourcesReadyListener = r; }

    private static void notifyResourcesReady() {
        final Runnable r = resourcesReadyListener;
        if (r == null || !missedWhileScanning) return;
        missedWhileScanning = false;
        try {
            new android.os.Handler(android.os.Looper.getMainLooper()).post(r);
        } catch (Throwable ignored) {}
    }
    private static long indexStamp = -1L;

    private static boolean isMainThread() {
        try {
            return android.os.Looper.myLooper() == android.os.Looper.getMainLooper();
        } catch (Throwable t) {
            return true;
        }
    }

    private static void startBackgroundScan() {
        if (scanning || scId.length() == 0) return;
        scanning = true;
        try {
            Thread t = new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        scanNow();
                    } catch (Throwable ignored) {
                    } finally {
                        scanning = false;
                        notifyResourcesReady();
                    }
                }
            }, "bl-resource-scan");
            t.setPriority(Thread.MIN_PRIORITY);
            t.start();
        } catch (Throwable t) {
            scanning = false;
        }
    }

    /** name ("ic_x.png") → File, for O(1) drawable lookup. */
    private static void indexFile(File f) {
        if (f == null) return;
        Map<String, File> target = indexTarget != null ? indexTarget : fileIndex;
        String name = f.getName().toLowerCase(Locale.US);
        if (!target.containsKey(name)) target.put(name, f);
        int dot = name.lastIndexOf('.');
        if (dot > 0) {
            String base = name.substring(0, dot);
            if (!target.containsKey(base)) target.put(base, f);
        }
    }

    public static String getScId() {
        return scId;
    }

    /**
     * The project's own name for a resource, ignoring case. The XML writer stores image names in
     * lower case (Android requires it), so "heartView" came back from the saved layout as
     * "heartview", the exact-name lookup missed and the canvas fell back to default_image.
     */
    public static String projectResourceName(String name) {
        if (name == null || name.length() == 0) return name;
        try {
            String sc = getScId();
            if (sc == null || sc.length() == 0) return name;
            java.util.ArrayList<String> names = ma.c(sc).m();
            if (names != null) {
                for (int i = 0; i < names.size(); i++) {
                    String n = names.get(i);
                    if (n != null && n.equalsIgnoreCase(name)) return n;
                }
            }
        } catch (Throwable ignored) {}
        return name;
    }

    // -------------------------------------------------------------------------
    // Paths
    // -------------------------------------------------------------------------

    public static File getProjectRoot() {
        if (scId.length() == 0) return null;
        return new File(Environment.getExternalStorageDirectory(),
                ".blacklogics" + File.separator + "data" + File.separator + scId);
    }

    public static File getColorsXml() {
        File root = getProjectRoot();
        if (root == null) return null;
        File[] candidates = new File[] {
                new File(root, "files" + File.separator + "resource" + File.separator + "colors" + File.separator + "colors.xml"),
                new File(root, "files" + File.separator + "resource" + File.separator + "values" + File.separator + "colors.xml"),
                new File(root, "files" + File.separator + "resource" + File.separator + "colors.xml"),
                new File(root, "resource" + File.separator + "colors" + File.separator + "colors.xml"),
                new File(root, "resources" + File.separator + "colors.xml")
        };
        for (int i = 0; i < candidates.length; i++) {
            if (candidates[i].isFile()) return candidates[i];
        }
        return candidates[0];
    }

    public static File getStringsXml() {
        File root = getProjectRoot();
        if (root == null) return null;
        File[] candidates = new File[] {
                new File(root, "files" + File.separator + "resource" + File.separator + "strings" + File.separator + "strings.xml"),
                new File(root, "files" + File.separator + "resource" + File.separator + "values" + File.separator + "strings.xml"),
                new File(root, "files" + File.separator + "resource" + File.separator + "strings.xml"),
                new File(root, "resource" + File.separator + "strings" + File.separator + "strings.xml")
        };
        for (int i = 0; i < candidates.length; i++) {
            if (candidates[i].isFile()) return candidates[i];
        }
        return candidates[0];
    }

    public static File findDrawableFile(String name) {
        if (name == null || name.length() == 0) return null;
        String n = stripEscape(name.trim());
        if (n.startsWith("@drawable/")) n = n.substring(10);
        if (n.startsWith("@mipmap/")) n = n.substring(8);
        int slash = n.lastIndexOf('/');
        if (slash >= 0) n = n.substring(slash + 1);
        int dot = n.lastIndexOf('.');
        String base = dot > 0 ? n.substring(0, dot) : n;
        String ext = dot > 0 ? n.substring(dot) : "";

        File root = getProjectRoot();

        // O(1) from the background-built index — the directory probes below (and especially the
        // recursive findInTree) are what made the canvas hang on a project with many drawables.
        File indexed = fileIndex.get(n.toLowerCase(Locale.US));
        if (indexed == null) indexed = fileIndex.get(base.toLowerCase(Locale.US));
        if (indexed != null && indexed.isFile()) return indexed;

        File imagesRoot = new File(Environment.getExternalStorageDirectory(),
                ".blacklogics" + File.separator + "resources" + File.separator + "images");
        // The project's own image library is .blacklogics/resources/images/<sc_id> (see fe.r() and
        // mb, which builds every image path as that folder). Only the parent folder was probed
        // here, so an image that lives in the library - the normal place for every image the user
        // adds - was never found and the canvas showed default_image.
        File libraryImages = scId.length() == 0 ? null : new File(imagesRoot, scId);

        File[] dirs = new File[] {
                libraryImages,
                root == null ? null : new File(root, "files" + File.separator + "resource" + File.separator + "images"),
                root == null ? null : new File(root, "files" + File.separator + "resource" + File.separator + "drawable"),
                root == null ? null : new File(root, "resource" + File.separator + "images"),
                root == null ? null : new File(root, "resources" + File.separator + "images"),
                imagesRoot
        };
        // project drawables are very often VECTOR / shape XML (drawable/ic_x.xml).
        // They were never looked for, so every @drawable/ from files/resource was a miss.
        String[] tryNames = ext.length() > 0
                ? new String[]{ n, base + ".png", base + ".jpg", base + ".jpeg", base + ".webp",
                        base + ".9.png", base + ".xml" }
                : new String[]{ base + ".png", base + ".jpg", base + ".jpeg", base + ".webp",
                        base + ".9.png", base + ".xml", base };

        for (int i = 0; i < dirs.length; i++) {
            if (dirs[i] == null || !dirs[i].isDirectory()) continue;
            for (int j = 0; j < tryNames.length; j++) {
                File f = new File(dirs[i], tryNames[j]);
                if (f.isFile()) return f;
            }
        }
        // last resort: a deep walk of the resource tree — only while the index has never been
        // built. Doing it on every miss put one recursive walk of the whole project on the UI
        // thread per image of the layout, which is what froze the view editor.
        File root2 = getProjectRoot();
        if (root2 != null && !indexBuilt) {
            File res = new File(root2, "files" + File.separator + "resource");
            File hit = findInTree(res, base, 0);
            if (hit != null) return hit;
        }
        if (scanning) {
            missedWhileScanning = true;
        } else if (!indexBuilt) {
            startBackgroundScan();
        }
        return null;
    }

    /** Deep search for {@code <base>.png/.jpg/.webp/.xml} inside the project resource tree. */
    private static File findInTree(File dir, String base, int depth) {
        if (dir == null || depth > 4) return null;
        File[] list = dir.listFiles();
        if (list == null) return null;
        for (int i = 0; i < list.length; i++) {
            File f = list[i];
            if (f == null) continue;
            String name = f.getName().toLowerCase(Locale.US);
            if (f.isDirectory()) {
                File hit = findInTree(f, base, depth + 1);
                if (hit != null) return hit;
            } else if (name.equals(base + ".png") || name.equals(base + ".jpg")
                    || name.equals(base + ".jpeg") || name.equals(base + ".webp")
                    || name.equals(base + ".9.png") || name.equals(base + ".xml")) {
                return f;
            }
        }
        return null;
    }

    // -------------------------------------------------------------------------
    // Color
    // -------------------------------------------------------------------------

    /** Resolve #hex, 0x, @color/name, or integer string. Fallback WHITE. */
    public static int resolveColor(String token) {
        return resolveColor(token, Color.WHITE);
    }

    /** @color/x → @color/y → @color/x would recurse forever without this. */
    private static final java.util.HashSet<String> resolving = new java.util.HashSet<String>();

    public static int resolveColor(String token, int fallback) {
        if (token == null) return fallback;
        String v = stripEscape(token.trim());
        if (v.length() == 0) return fallback;

        if (v.charAt(0) == '?') return themeColorFor(v, fallback);

        if (v.startsWith("@color/")) {
            String name = v.substring(7);
            if (!resolving.add(name)) {
                Log.w(TAG, "colour cycle: @color/" + name);
                return fallback;
            }
            try {
                Integer c = getProjectColor(name);
                return c != null ? c.intValue() : fallback;
            } finally {
                resolving.remove(name);
            }
        }
        if (v.startsWith("@android:color/")) {
            return resolveAndroidColor(v.substring(15), fallback);
        }

        try {
            if (v.charAt(0) == '#') {
                String hex = v.substring(1);
                if (hex.length() == 3) {
                    int r = Character.digit(hex.charAt(0), 16);
                    int g = Character.digit(hex.charAt(1), 16);
                    int b = Character.digit(hex.charAt(2), 16);
                    return 0xFF000000 | (r << 20) | (r << 16) | (g << 12) | (g << 8) | (b << 4) | b;
                }
                if (hex.length() == 6) {
                    return (int) (0xFF000000L | Long.parseLong(hex, 16));
                }
                if (hex.length() == 8) {
                    return (int) Long.parseLong(hex, 16);
                }
            }
            if (v.startsWith("0x") || v.startsWith("0X")) {
                return (int) Long.parseLong(v.substring(2), 16);
            }
            return (int) Long.parseLong(v);
        } catch (Exception e) {
            return fallback;
        }
    }

    public static Integer getProjectColor(String colorName) {
        if (colorName == null || colorName.length() == 0) return null;
        loadColorsIfNeeded();
        if (nightMode) {
            String raw;
            synchronized (nightColorRaw) { raw = nightColorRaw.get(colorName); }
            if (raw != null) {
                int nc = resolveColor(raw, Integer.MIN_VALUE);
                if (nc != Integer.MIN_VALUE) return Integer.valueOf(nc);
            }
        }
        Integer c = colorCache.get(colorName);
        if (c != null) return c;
        String lower = colorName.toLowerCase(Locale.US);
        synchronized (colorCache) {
            for (Map.Entry<String, Integer> e : colorCache.entrySet()) {
                if (e.getKey() != null && e.getKey().toLowerCase(Locale.US).equals(lower)) {
                    return e.getValue();
                }
            }
        }
        if (scanning) missedWhileScanning = true;
        return null;
    }

    private static void loadColorsIfNeeded() {
        loadResourceTree();
    }

    // -------------------------------------------------------------------------
    // Whole resource tree: files/resource/**/*.xml
    // -------------------------------------------------------------------------

    /**
     * Every *.xml under {@code files/resource/} — any file name, any sub folder
     * ({@code values/}, {@code colors/}, {@code strings/}, {@code dimens/}, {@code drawable/} ...).
     * The editor used to read exactly ONE colors.xml and ONE strings.xml by fixed name, so a
     * project that keeps its resources in {@code files/resource/*} saw nothing.
     */
    public static List<File> getResourceXmlFiles() {
        List<File> out = new ArrayList<File>();
        File root = getProjectRoot();
        if (root == null) return out;
        File res = new File(root, "files" + File.separator + "resource");

        // FAST PATH: the standard res layout this project uses is
        //   files/resource/values/{colors,strings,dimens,ids,styles}.xml
        // Read those first so they are always in the cache, whatever else is in the tree.
        File values = new File(res, "values");
        String[] first = new String[]{"colors.xml", "strings.xml", "dimens.xml", "ids.xml", "styles.xml"};
        for (int i = 0; i < first.length; i++) {
            File f = new File(values, first[i]);
            if (f.isFile()) out.add(f);
        }

        List<File> tree = new ArrayList<File>();
        collectXml(res, tree, 0);
        if (tree.isEmpty()) {
            // older projects keep them a level higher
            collectXml(new File(root, "resource"), tree, 0);
        }
        // plain values/ must WIN over values-night / values-v21 / values-land, so the qualified
        // folders are added first and the plain ones last (later entries overwrite the cache).
        List<File> qualified = new ArrayList<File>();
        List<File> plain = new ArrayList<File>();
        for (int i = 0; i < tree.size(); i++) {
            File f = tree.get(i);
            if (f == null) continue;
            if (out.contains(f)) continue;
            String path = f.getAbsolutePath();
            if (path.contains("values-") || path.contains("-night") || path.contains("-v2")
                    || path.contains("-land") || path.contains("-sw")) {
                qualified.add(f);
            } else {
                plain.add(f);
            }
        }
        out.addAll(qualified);
        out.addAll(plain);
        return out;
    }

    private static void collectXml(File dir, List<File> out, int depth) {
        if (dir == null || depth > 5 || out.size() > 400) return;
        File[] list = dir.listFiles();
        if (list == null) return;
        for (int i = 0; i < list.length; i++) {
            File f = list[i];
            if (f == null) continue;
            if (f.isDirectory()) {
                collectXml(f, out, depth + 1);
            } else if (f.getName().toLowerCase(Locale.US).endsWith(".xml")) {
                out.add(f);
            }
        }
    }

    /**
     * Blocking load of the whole resource tree. Only call this OFF the UI thread (the XML loader
     * does) — it guarantees {@code @color/}, {@code @dimen/}, {@code @string/} resolve while the
     * XML is being parsed. Without it a code-editor paste turned every {@code @color/x} into
     * black 000000.
     */
    public static void loadAllNow() {
        // the code editor also parses XML on the UI thread just to validate it — never block there
        if (isMainThread()) {
            loadResourceTree();
            return;
        }
        try {
            quickDone = true;
            scanNow();
        } catch (Throwable t) {
            Log.w(TAG, "loadAllNow failed", t);
        }
    }

    /** Parses colors / strings / dimens / ids out of every resource xml (cached by mtime). */
    /**
     * Values for {@code @color/@string/@dimen/@id}.
     *
     * <p>UI thread: only the five small {@code values/*.xml} files are read (a few KB), and the
     * full tree + file index is built on a background thread. Before this, the first widget on a
     * real project read EVERY resource xml and walked the whole directory tree on the main thread —
     * the canvas hung right after coming back from the code editor, then ANR'd.</p>
     */
    private static void loadResourceTree() {
        File root = getProjectRoot();
        if (root == null) return;
        if (!quickDone) {
            quickDone = true;
            loadQuickValues();
        }
        startBackgroundScan();
    }

    private static boolean quickDone = false;

    /** The standard {@code files/resource/values/*.xml} — small, safe to read on the UI thread. */
    private static void loadQuickValues() {
        File root = getProjectRoot();
        if (root == null) return;
        File values = new File(new File(root, "files" + File.separator + "resource"), "values");
        String[] names = new String[]{"colors.xml", "strings.xml", "dimens.xml", "ids.xml", "styles.xml"};
        for (int i = 0; i < names.length; i++) {
            File f = new File(values, names[i]);
            if (f.isFile()) parseResourceFile(f);
        }
        // res/color/*.xml — ColorStateList files, one colour per file name (@color/bg_chip)
        File colorDir = new File(new File(root, "files" + File.separator + "resource"), "color");
        File[] colorFiles = colorDir.listFiles();
        if (colorFiles != null) {
            for (int i = 0; i < colorFiles.length; i++) {
                File f = colorFiles[i];
                if (f == null || !f.isFile()) continue;
                String n = f.getName().toLowerCase(Locale.US);
                if (n.endsWith(".xml")) parseColorStateFile(f);
            }
        }
        Log.d(TAG, "quick values: colors=" + colorCache.size() + " strings=" + stringCache.size()
                + " dimens=" + dimenCache.size() + " ids=" + idCache.size());
    }

    /** Full tree scan + drawable file index. Always called on a background thread. */
    private static void scanNow() {
        File root = getProjectRoot();
        if (root == null) return;
        List<File> files = getResourceXmlFiles();
        long stamp = files.size();
        for (int i = 0; i < files.size(); i++) {
            stamp = stamp * 31 + files.get(i).lastModified();
        }
        if (stamp == treeStamp) return;
        treeStamp = stamp;

        // NOTE: the caches are NOT cleared first any more. clear() + refill on this background
        // thread left a window where every @color / @drawable lookup on the UI thread missed (white,
        // default_image) - that is why a vector vanished after coming back from another screen.
        // Entries are simply overwritten; the drawable index is built aside and swapped in.
        for (int i = 0; i < files.size(); i++) {
            File f = files.get(i);
            parseResourceFile(f);
            String parent = f.getParent();
            if (parent != null && parent.toLowerCase(Locale.US).endsWith(File.separator + "color")) {
                parseColorStateFile(f);
            }
        }
        // index every image / drawable file for O(1) lookups
        File res = new File(root, "files" + File.separator + "resource");
        File library = new File(Environment.getExternalStorageDirectory(),
                ".blacklogics" + File.separator + "resources" + File.separator + "images" + File.separator + scId);
        Map<String, File> fresh = new HashMap<String, File>();
        indexTarget = fresh;
        try {
            indexTree(res, 0);
            // the project's image library belongs in the same index, otherwise every image that
            // is only there missed the O(1) lookup (and the folder probe ran for each widget)
            indexTree(library, 0);
        } finally {
            indexTarget = null;
        }
        fileIndex = fresh;
        indexBuilt = true;

        colorCacheTime = stamp;
        stringCacheTime = stamp;
        Log.d(TAG, "resource tree: " + files.size() + " xml, colors=" + colorCache.size()
                + " strings=" + stringCache.size() + " dimens=" + dimenCache.size()
                + " ids=" + idCache.size() + " files=" + fileIndex.size());
    }

    private static void indexTree(File dir, int depth) {
        if (dir == null || depth > 5) return;
        File[] list = dir.listFiles();
        if (list == null) return;
        for (int i = 0; i < list.length; i++) {
            File f = list[i];
            if (f == null) continue;
            if (f.isDirectory()) indexTree(f, depth + 1);
            else indexFile(f);
        }
    }

    /** res/color/name.xml → colour cache entry "name". */
    private static void parseColorStateFile(File file) {
        String xml = readFile(file);
        if (xml == null || xml.length() == 0) return;
        String name = file.getName();
        int dot = name.lastIndexOf('.');
        if (dot > 0) name = name.substring(0, dot);
        if (isNightFile(file)) {
            Matcher nm = COLOR_ITEM.matcher(xml);
            while (nm.find()) {
                String val = nm.group(1) == null ? "" : nm.group(1).trim();
                if (val.length() == 0 || "@null".equals(val) || val.equals("@color/" + name)) continue;
                synchronized (nightColorRaw) { nightColorRaw.put(name, val); }
                break;
            }
            return;
        }
        // <selector><item android:color="#fff"/>…</selector> — first USABLE item wins.
        // A res/color/primary.xml that says android:color="@color/primary" (self reference) must
        // not wipe the real value from values/colors.xml — that is what made @color/primary
        // resolve to nothing (log: "colour cycle: @color/primary").
        Matcher m = COLOR_ITEM.matcher(xml);
        while (m.find()) {
            String val = m.group(1);
            if (val == null) continue;
            String v = val.trim();
            if (v.length() == 0 || "@null".equals(v)) continue;
            if (v.equals("@color/" + name) || v.equals("@android:color/" + name)) continue;
            int c = resolveColor(v, Integer.MIN_VALUE);
            if (c == Integer.MIN_VALUE) continue;
            colorCache.put(name, Integer.valueOf(c));
            return;
        }
        // nothing usable: keep whatever values/colors.xml already gave us
    }

    /** colors + styles of a *-night folder: raw strings, resolved lazily (night mode only). */
    private static void parseNightFile(String xml) {
        parseStylesInto(xml, nightStyleCache);
        Matcher m = COLOR_TAG.matcher(xml);
        synchronized (nightColorRaw) {
            while (m.find()) {
                if (m.group(1) != null && m.group(2) != null) nightColorRaw.put(m.group(1), m.group(2).trim());
            }
            m = ITEM_COLOR.matcher(xml);
            while (m.find()) {
                if (m.group(1) != null && m.group(2) != null) nightColorRaw.put(m.group(1), m.group(2).trim());
            }
        }
    }

    /** colors / strings / dimens / ids out of one xml file. */
    private static void parseResourceFile(File file) {
        String xml = readFile(file);
        if (xml == null || xml.length() == 0) return;
        if (isNightFile(file)) { parseNightFile(xml); return; }
        parseStyles(xml);
        Matcher m = COLOR_TAG.matcher(xml);
        while (m.find()) {
            if (m.group(1) == null || m.group(2) == null) continue;
            try {
                colorCache.put(m.group(1), Integer.valueOf(resolveColor(m.group(2).trim(), Color.WHITE)));
            } catch (Throwable ignored) {}
        }
        m = STRING_TAG.matcher(xml);
        while (m.find()) {
            if (m.group(1) != null) stringCache.put(m.group(1), unescape(m.group(2)));
        }
        m = DIMEN_TAG.matcher(xml);
        while (m.find()) {
            if (m.group(1) != null && m.group(2) != null) dimenCache.put(m.group(1), m.group(2).trim());
        }
        m = ITEM_DIMEN.matcher(xml);
        while (m.find()) {
            if (m.group(1) != null && m.group(2) != null) dimenCache.put(m.group(1), m.group(2).trim());
        }
        m = ITEM_COLOR.matcher(xml);
        while (m.find()) {
            if (m.group(1) == null || m.group(2) == null) continue;
            try {
                colorCache.put(m.group(1), Integer.valueOf(resolveColor(m.group(2).trim(), Color.WHITE)));
            } catch (Throwable ignored) {}
        }
        m = ID_TAG_A.matcher(xml);
        while (m.find()) {
            if (m.group(1) != null) idCache.add(m.group(1));
        }
        m = ID_TAG_B.matcher(xml);
        while (m.find()) {
            if (m.group(1) != null) idCache.add(m.group(1));
        }
    }

    /** XML entity + Android escape decoding for string resources. */
    private static String unescape(String s) {
        if (s == null) return "";
        String v = s;
        v = v.replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"")
                .replace("&apos;", "'").replace("&amp;", "&");
        v = v.replace("\\n", "\n").replace("\\t", "\t");
        v = v.replace("\\'", "'").replace("\\\"", "\"");
        if (v.startsWith("\\@")) v = v.substring(1);
        return v;
    }

    /** {@code @dimen/x} / {@code 16dp} → dp value string ("16dp"), null when unknown. */
    public static String resolveDimenValue(String token) {
        if (token == null) return null;
        String v = stripEscape(token.trim());
        if (v.length() == 0) return null;
        if (v.startsWith("@dimen/")) {
            loadResourceTree();
            String name = v.substring(7);
            String d = dimenCache.get(name);
            if (d != null) return d;
            String lower = name.toLowerCase(Locale.US);
            synchronized (dimenCache) {
                for (Map.Entry<String, String> e : dimenCache.entrySet()) {
                    if (e.getKey() != null && e.getKey().toLowerCase(Locale.US).equals(lower)) return e.getValue();
                }
            }
            return null;
        }
        if (v.startsWith("@") || v.startsWith("?")) return null;
        return v;
    }

    /** {@code @dimen/x} → pixels (density applied), fallback when unknown. */
    public static float resolveDimen(Context ctx, String token, float fallback) {
        String raw = resolveDimenValue(token);
        if (raw == null || ctx == null) return fallback;
        String s = raw.trim().toLowerCase(Locale.US);
        float mult = 1f;
        try {
            if (s.endsWith("dip")) {
                s = s.substring(0, s.length() - 3);
                mult = ctx.getResources().getDisplayMetrics().density;
            } else if (s.endsWith("dp")) {
                s = s.substring(0, s.length() - 2);
                mult = ctx.getResources().getDisplayMetrics().density;
            } else if (s.endsWith("sp")) {
                s = s.substring(0, s.length() - 2);
                mult = ctx.getResources().getDisplayMetrics().scaledDensity;
            } else if (s.endsWith("px")) {
                s = s.substring(0, s.length() - 2);
            }
            return Float.parseFloat(s.trim()) * mult;
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    // ------------------------------------------------------------------ styles / textAppearance / theme

    private static final Pattern STYLE_TAG = Pattern.compile(
            "<style\\s+([^>]*)>(.*?)</style>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern STYLE_ITEM = Pattern.compile(
            "<item\\s+name\\s*=\\s*\"([^\"]+)\"[^>]*>([^<]*)</item>", Pattern.CASE_INSENSITIVE);
    private static final Pattern STYLE_NAME_ATTR = Pattern.compile("\\bname\\s*=\\s*\"([^\"]+)\"");
    private static final Pattern STYLE_PARENT_ATTR = Pattern.compile("\\bparent\\s*=\\s*\"([^\"]*)\"");

    private static final class StyleDef {
        String parent;   // null = not declared (implicit dotted parent), "" = explicitly none
        final java.util.LinkedHashMap<String, String> items = new java.util.LinkedHashMap<String, String>();
    }

    private static final java.util.LinkedHashMap<String, StyleDef> styleCache =
            new java.util.LinkedHashMap<String, StyleDef>();
    private static final Map<String, Float> BUILTIN_SP = new HashMap<String, Float>();
    private static final java.util.HashSet<String> BUILTIN_MEDIUM = new java.util.HashSet<String>();
    private static final Map<String, Integer> BUILTIN_THEME = new HashMap<String, Integer>();

    private static void bsp(String key, float sp, boolean medium) {
        BUILTIN_SP.put(key, Float.valueOf(sp));
        if (medium) BUILTIN_MEDIUM.add(key);
    }

    private static final Map<String, Integer> BUILTIN_THEME_NIGHT = new HashMap<String, Integer>();

    private static void bthn(String key, int rgb) {
        BUILTIN_THEME_NIGHT.put(key, Integer.valueOf(0xFF000000 | rgb));
    }

    private static void bth(String key, int rgb) {
        BUILTIN_THEME.put(key, Integer.valueOf(0xFF000000 | rgb));
    }

    static {
        // Material 3 type scale
        bsp("displaylarge", 57, false); bsp("displaymedium", 45, false); bsp("displaysmall", 36, false);
        bsp("headlinelarge", 32, false); bsp("headlinemedium", 28, false); bsp("headlinesmall", 24, false);
        bsp("titlelarge", 22, false); bsp("titlemedium", 16, true); bsp("titlesmall", 14, true);
        bsp("bodylarge", 16, false); bsp("bodymedium", 14, false); bsp("bodysmall", 12, false);
        bsp("labellarge", 14, true); bsp("labelmedium", 12, true); bsp("labelsmall", 11, true);
        // Material 2 / MaterialComponents
        bsp("headline1", 96, false); bsp("headline2", 60, false); bsp("headline3", 48, false);
        bsp("headline4", 34, false); bsp("headline5", 24, false); bsp("headline6", 20, true);
        bsp("subtitle1", 16, false); bsp("subtitle2", 14, true); bsp("body1", 16, false);
        bsp("body2", 14, false); bsp("button", 14, true); bsp("caption", 12, false); bsp("overline", 10, false);
        // android / appcompat generic
        bsp("large", 22, false); bsp("medium", 18, false); bsp("small", 14, false);
        // Material 3 baseline (light) theme colours, used when the project theme does not define them
        bth("colorprimary", 0x6750A4); bth("coloronprimary", 0xFFFFFF);
        bth("colorprimarycontainer", 0xEADDFF); bth("coloronprimarycontainer", 0x21005D);
        bth("colorsecondary", 0x625B71); bth("coloronsecondary", 0xFFFFFF);
        bth("colorsecondarycontainer", 0xE8DEF8); bth("coloronsecondarycontainer", 0x1D192B);
        bth("colortertiary", 0x7D5260); bth("colorontertiary", 0xFFFFFF);
        bth("colorerror", 0xB3261E); bth("coloronerror", 0xFFFFFF);
        bth("colorsurface", 0xFEF7FF); bth("coloronsurface", 0x1D1B20);
        bth("colorsurfacevariant", 0xE7E0EC); bth("coloronsurfacevariant", 0x49454F);
        bth("coloroutline", 0x79747E); bth("coloroutlinevariant", 0xCAC4D0);
        bth("colorbackground", 0xFEF7FF); bth("coloronbackground", 0x1D1B20);
        bth("colorsurfacecontainer", 0xF3EDF7); bth("colorsurfacecontainerlow", 0xF7F2FA);
        bth("colorsurfacecontainerhigh", 0xECE6F0); bth("colorsurfacecontainerhighest", 0xE6E0E9);
        bth("colorsurfaceinverse", 0x322F35); bth("coloronsurfaceinverse", 0xF5EFF7);
        bth("colorcontrolnormal", 0x49454F); bth("colorcontrolactivated", 0x6750A4);
        bth("coloraccent", 0x6750A4); bth("colorprimarydark", 0x4F378B);
        bth("textcolorprimary", 0x1D1B20); bth("textcolorsecondary", 0x49454F);
        bth("textcolorhint", 0x79747E);
        bth("colortertiarycontainer", 0xFFD8E4); bth("colorontertiarycontainer", 0x31111D);
        // Material 3 baseline (dark)
        bthn("colorprimary", 0xD0BCFF); bthn("coloronprimary", 0x381E72);
        bthn("colorprimarycontainer", 0x4F378B); bthn("coloronprimarycontainer", 0xEADDFF);
        bthn("colorsecondary", 0xCCC2DC); bthn("coloronsecondary", 0x332D41);
        bthn("colorsecondarycontainer", 0x4A4458); bthn("coloronsecondarycontainer", 0xE8DEF8);
        bthn("colortertiary", 0xEFB8C8); bthn("colorontertiary", 0x492532);
        bthn("colorerror", 0xF2B8B5); bthn("coloronerror", 0x601410);
        bthn("colorsurface", 0x141218); bthn("coloronsurface", 0xE6E0E9);
        bthn("colorsurfacevariant", 0x49454F); bthn("coloronsurfacevariant", 0xCAC4D0);
        bthn("coloroutline", 0x938F99); bthn("coloroutlinevariant", 0x49454F);
        bthn("colorbackground", 0x141218); bthn("coloronbackground", 0xE6E0E9);
        bthn("colorsurfacecontainer", 0x211F26); bthn("colorsurfacecontainerlow", 0x1D1B20);
        bthn("colorsurfacecontainerhigh", 0x2B2930); bthn("colorsurfacecontainerhighest", 0x36343B);
        bthn("colorsurfaceinverse", 0xE6E0E9); bthn("coloronsurfaceinverse", 0x322F35);
        bthn("colorcontrolnormal", 0xCAC4D0); bthn("colorcontrolactivated", 0xD0BCFF);
        bthn("coloraccent", 0xD0BCFF); bthn("colorprimarydark", 0xD0BCFF);
        bthn("textcolorprimary", 0xE6E0E9); bthn("textcolorsecondary", 0xCAC4D0);
        bthn("textcolorhint", 0x938F99);
        bthn("colortertiarycontainer", 0x633B48); bthn("colorontertiarycontainer", 0xFFD8E4);
    }

    /** values-night / color-night: kept apart, they only apply while the night preview is on. */
    private static final Map<String, String> nightColorRaw = new HashMap<String, String>();
    private static final java.util.LinkedHashMap<String, StyleDef> nightStyleCache =
            new java.util.LinkedHashMap<String, StyleDef>();

    private static boolean isNightFile(File f) {
        try {
            File dir = f == null ? null : f.getParentFile();
            return dir != null && dir.getName().toLowerCase(Locale.US).indexOf("-night") >= 0;
        } catch (Throwable t) {
            return false;
        }
    }

    private static void parseStyles(String xml) { parseStylesInto(xml, styleCache); }

    private static void parseStylesInto(String xml, java.util.LinkedHashMap<String, StyleDef> target) {
        if (xml == null || xml.indexOf("<style") < 0) return;
        Matcher m = STYLE_TAG.matcher(xml);
        synchronized (styleCache) {
            while (m.find()) {
                String head = m.group(1);
                Matcher nm = STYLE_NAME_ATTR.matcher(head == null ? "" : head);
                if (!nm.find()) continue;
                StyleDef def = new StyleDef();
                Matcher pm = STYLE_PARENT_ATTR.matcher(head);
                if (pm.find()) {
                    String p = pm.group(1).trim();
                    if (p.startsWith("@style/")) p = p.substring(7);
                    if (p.startsWith("@android:style/")) p = p.substring(15);
                    def.parent = p;
                }
                Matcher im = STYLE_ITEM.matcher(m.group(2));
                while (im.find()) {
                    def.items.put(normStyleKey(im.group(1)), im.group(2).trim());
                }
                target.put(nm.group(1).trim(), def);
            }
        }
    }

    private static String normStyleKey(String k) {
        if (k == null) return "";
        k = k.trim();
        int c = k.indexOf(':');
        return c >= 0 ? k.substring(c + 1) : k;
    }

    private static String parentStyleName(String name, StyleDef def) {
        if (def != null && def.parent != null) return def.parent.length() == 0 ? null : def.parent;
        int dot = name.lastIndexOf('.');
        return dot > 0 ? name.substring(0, dot) : null;
    }

    /** Value of one item of a style, walking the parent chain (explicit parent= or dotted name). */
    private static String lookupStyleItem(String styleName, String key) {
        String cur = styleName;
        synchronized (styleCache) {
            for (int i = 0; i < 14 && cur != null && cur.length() > 0; i++) {
                StyleDef d = styleCache.get(cur);
                StyleDef nd = nightMode ? nightStyleCache.get(cur) : null;
                if (nd != null) {
                    String nv = nd.items.get(key);
                    if (nv != null && nv.length() > 0) return nv;
                }
                if (d != null) {
                    String v = d.items.get(key);
                    if (v != null && v.length() > 0) return v;
                }
                cur = parentStyleName(cur, nd != null && nd.parent != null ? nd : d);
            }
        }
        return null;
    }

    /**
     * One item of a project style: {@code styleItem("@style/App.Toolbar", "android:background")}.
     * Walks the parent chain, and the values-night copy while the night preview is on. null when the
     * style or the item does not exist — the normal case for the Material built-in styles, which the
     * canvas paints from its own palette and not from the project's styles.xml.
     */
    public static String styleItem(String styleRef, String attrName) {
        if (styleRef == null || attrName == null) return null;
        String name = styleRef.trim();
        if (name.length() == 0) return null;
        if (name.startsWith("@style/")) name = name.substring(7).trim();
        else if (name.startsWith("@android:style/")) return null;
        if (name.length() == 0 || name.charAt(0) == '?' || name.charAt(0) == '@') return null;
        loadResourceTree();
        String v = lookupStyleItem(name, normStyleKey(attrName));
        if (v == null) return null;
        v = v.trim();
        return v.length() == 0 ? null : v;
    }

    /** An item from the project's theme (colorPrimary, textAppearanceBodyMedium ...). */
    private static String getThemeItem(String attrName) {
        String key = normStyleKey(attrName);
        synchronized (styleCache) {
            String[] pref = new String[]{"AppTheme", "Theme.App", "AppTheme.Base"};
            for (int i = 0; i < pref.length; i++) {
                if (styleCache.containsKey(pref[i])) {
                    String v = lookupStyleItem(pref[i], key);
                    if (v != null) return v;
                }
            }
            for (Map.Entry<String, StyleDef> e : styleCache.entrySet()) {
                String n = e.getKey();
                if (n.startsWith("Theme") || n.startsWith("Base.Theme") || n.indexOf("Theme") >= 0) {
                    String v = lookupStyleItem(n, key);
                    if (v != null) return v;
                }
            }
        }
        return null;
    }

    private static final java.util.HashSet<String> themeResolving = new java.util.HashSet<String>();

    /** ?attr/colorPrimary, ?android:attr/textColorPrimary, ?colorOnSurface -> argb (or fallback). */
    private static int themeColorFor(String token, int fallback) {
        String t = token.trim();
        String name = t.indexOf('/') >= 0 ? t.substring(t.lastIndexOf('/') + 1) : t.substring(1);
        name = normStyleKey(name);
        String key = name.toLowerCase(Locale.US);
        if (!themeResolving.add(key)) return fallback;
        try {
            String v = getThemeItem(name);
            if (v != null) {
                int c = resolveColor(v, Integer.MIN_VALUE);
                if (c != Integer.MIN_VALUE) return c;
            }
            Integer b = nightMode ? BUILTIN_THEME_NIGHT.get(key) : BUILTIN_THEME.get(key);
            return b != null ? b.intValue() : fallback;
        } finally {
            themeResolving.remove(key);
        }
    }

    /** What a style / textAppearance says about text. Every field is null when unspecified. */
    public static final class TextStyle {
        public Float sizeSp;
        public Integer color;
        public Integer face;          // 0 normal, 1 bold, 2 italic, 3 bold|italic
        public String family;
        public Float letterSpacing;
        public Boolean allCaps;

        void overlay(TextStyle o) {
            if (o == null) return;
            if (o.sizeSp != null) sizeSp = o.sizeSp;
            if (o.color != null) color = o.color;
            if (o.face != null) face = o.face;
            if (o.family != null) family = o.family;
            if (o.letterSpacing != null) letterSpacing = o.letterSpacing;
            if (o.allCaps != null) allCaps = o.allCaps;
        }

        public boolean isEmpty() {
            return sizeSp == null && color == null && face == null && family == null
                    && letterSpacing == null && allCaps == null;
        }
    }

    private static Float styleSize(String v) {
        if (v == null) return null;
        String raw = v.trim();
        if (raw.startsWith("@")) raw = resolveDimenValue(raw);
        if (raw == null) return null;
        raw = raw.trim().toLowerCase(Locale.US);
        if (raw.endsWith("dip")) raw = raw.substring(0, raw.length() - 3);
        else if (raw.endsWith("sp") || raw.endsWith("dp") || raw.endsWith("px")) raw = raw.substring(0, raw.length() - 2);
        try { return Float.valueOf(Float.parseFloat(raw.trim())); } catch (Throwable ignored) { return null; }
    }

    private static String normAppearanceKey(String name) {
        if (name == null) return "";
        String n = name.trim();
        int slash = n.lastIndexOf('/');
        if (slash >= 0) n = n.substring(slash + 1);
        int dot = n.lastIndexOf('.');
        if (dot >= 0) n = n.substring(dot + 1);
        n = n.toLowerCase(Locale.US);
        if (n.startsWith("textappearance")) n = n.substring(14);
        return n;
    }

    private static void fillBuiltin(TextStyle ts, String name) {
        String key = normAppearanceKey(name);
        Float sp = BUILTIN_SP.get(key);
        if (sp != null && ts.sizeSp == null) ts.sizeSp = sp;
        if (BUILTIN_MEDIUM.contains(key) && ts.family == null && ts.face == null) ts.family = "sans-serif-medium";
    }

    /** Reads size / colour / style / font from a style's own items (parent chain included). */
    private static TextStyle readStyleItems(String styleName) {
        TextStyle ts = new TextStyle();
        ts.sizeSp = styleSize(lookupStyleItem(styleName, "textSize"));
        String col = lookupStyleItem(styleName, "textColor");
        if (col != null) {
            int c = resolveColor(col, Integer.MIN_VALUE);
            if (c != Integer.MIN_VALUE) ts.color = Integer.valueOf(c);
        }
        String st = lookupStyleItem(styleName, "textStyle");
        if (st != null) {
            String l = st.toLowerCase(Locale.US);
            int f = 0;
            if (l.indexOf("bold") >= 0) f |= 1;
            if (l.indexOf("italic") >= 0) f |= 2;
            ts.face = Integer.valueOf(f);
        }
        String fam = lookupStyleItem(styleName, "fontFamily");
        if (fam != null && !fam.startsWith("@")) ts.family = fam;
        String ls = lookupStyleItem(styleName, "letterSpacing");
        if (ls != null) {
            try { ts.letterSpacing = Float.valueOf(Float.parseFloat(ls.trim())); } catch (Throwable ignored) {}
        }
        String caps = lookupStyleItem(styleName, "textAllCaps");
        if (caps != null) ts.allCaps = Boolean.valueOf("true".equalsIgnoreCase(caps.trim()));
        return ts;
    }

    private static TextStyle collectAppearance(String ref, int depth) {
        TextStyle ts = new TextStyle();
        if (ref == null || depth > 6) return ts;
        String r = ref.trim();
        if (r.length() == 0) return ts;
        if (r.startsWith("?")) {
            String attrName = r.indexOf('/') >= 0 ? r.substring(r.lastIndexOf('/') + 1) : r.substring(1);
            String themed = getThemeItem(attrName);
            if (themed != null) {
                ts = collectAppearance(themed, depth + 1);
            }
            fillBuiltin(ts, attrName);
            return ts;
        }
        String name = r;
        if (name.startsWith("@style/")) name = name.substring(7);
        else if (name.startsWith("@android:style/")) name = name.substring(15);
        else if (name.startsWith("@")) return ts;
        ts = readStyleItems(name);
        String nested = lookupStyleItem(name, "textAppearance");
        if (nested != null) {
            TextStyle base = collectAppearance(nested, depth + 1);
            base.overlay(ts);
            ts = base;
        }
        // library styles (TextAppearance.Material3.BodyLarge ...) are not in the project: use the known scale
        String cur = name;
        for (int i = 0; i < 8 && cur != null && ts.sizeSp == null; i++) {
            fillBuiltin(ts, cur);
            cur = parentStyleName(cur, styleCache.get(cur));
        }
        return ts;
    }

    /**
     * Text look for a view: textAppearance is the weakest, then the style's own items.
     * Attributes written directly on the view always win (the caller checks those).
     */
    public static TextStyle resolveTextStyle(String styleRef, String appearanceRef) {
        TextStyle ts = new TextStyle();
        try {
            String styleName = null;
            if (styleRef != null && styleRef.trim().length() > 0) {
                styleName = styleRef.trim();
                if (styleName.startsWith("@style/")) styleName = styleName.substring(7);
                else if (styleName.startsWith("@android:style/")) styleName = styleName.substring(15);
            }
            if (styleName != null) {
                String sap = lookupStyleItem(styleName, "textAppearance");
                if (sap != null) ts.overlay(collectAppearance(sap, 0));
            }
            if (appearanceRef != null) ts.overlay(collectAppearance(appearanceRef, 0));
            if (styleName != null) {
                ts.overlay(readStyleItems(styleName));
                // style named like a type role (Widget.Material3.TextView.Headline) keeps working
                if (ts.sizeSp == null) fillBuiltin(ts, styleName);
            }
        } catch (Throwable t) {
            Log.w(TAG, "resolveTextStyle failed", t);
        }
        return ts;
    }

    /** {@code @id/x} / {@code @+id/x} → true when the project declares that id. */
    public static boolean hasId(String token) {
        if (token == null) return false;
        String v = token.trim();
        if (v.startsWith("@+id/")) v = v.substring(5);
        else if (v.startsWith("@id/")) v = v.substring(4);
        else if (v.startsWith("@android:id/")) return true;
        loadResourceTree();
        if (idCache.contains(v)) return true;
        String lower = v.toLowerCase(Locale.US);
        for (String id : idCache) {
            if (id != null && id.toLowerCase(Locale.US).equals(lower)) return true;
        }
        return false;
    }

    private static int resolveAndroidColor(String androidName, int fallback) {
        if ("white".equals(androidName)) return Color.WHITE;
        if ("black".equals(androidName)) return Color.BLACK;
        if ("transparent".equals(androidName)) return Color.TRANSPARENT;
        if ("holo_blue_light".equals(androidName)) return 0xFF33B5E5;
        if ("holo_blue_dark".equals(androidName)) return 0xFF0099CC;
        if ("darker_gray".equals(androidName)) return Color.DKGRAY;
        return fallback;
    }

    // -------------------------------------------------------------------------
    // String
    // -------------------------------------------------------------------------

    public static String resolveString(String token) {
        if (token == null) return "";
        // "\@string/card_expiry" is what the code editor / XML produces for an escaped reference.
        // The backslash is an Android escape, it must never end up in the value.
        String v = stripEscape(token.trim());
        if (v.startsWith("@android:string/")) {
            // platform string: show something readable in the preview
            String name = v.substring(16);
            if ("ok".equals(name)) return "OK";
            if ("cancel".equals(name)) return "Cancel";
            if ("yes".equals(name)) return "Yes";
            if ("no".equals(name)) return "No";
            return name;
        }
        if (v.startsWith("@string/")) {
            String name = v.substring(8);
            loadStringsIfNeeded();
            String s = stringCache.get(name);
            if (s != null) return s;
            String lower = name.toLowerCase(Locale.US);
            synchronized (stringCache) {
                for (Map.Entry<String, String> e : stringCache.entrySet()) {
                    if (e.getKey() != null && e.getKey().toLowerCase(Locale.US).equals(lower)) {
                        return e.getValue();
                    }
                }
            }
            Log.d(TAG, "@string miss: " + name + " (tree strings=" + stringCache.size() + ")");
            return name;
        }
        return v;
    }

    /**
     * Drops Android's leading escape: {@code \@string/x} → {@code @string/x}, {@code \?attr/x} →
     * {@code ?attr/x}. A value that starts with a backslash never resolved to anything before.
     */
    public static String stripEscape(String value) {
        if (value == null) return "";
        String s = value;
        int i = 0;
        while (i < s.length() && s.charAt(i) == '\\') i++;
        if (i == 0) return s;
        // \n / \t at the start are real escapes, keep them
        if (s.length() > 1 && (s.charAt(1) == 'n' || s.charAt(1) == 't' || s.charAt(1) == 'r')) return s;
        return s.substring(i);
    }

    private static void loadStringsIfNeeded() {
        loadResourceTree();
    }

    // -------------------------------------------------------------------------
    // Drawable
    // -------------------------------------------------------------------------

    /**
     * Load drawable for editor preview.
     * Fallback: white ColorDrawable (never black empty).
     */
    public static Drawable resolveDrawable(Context ctx, String token) {
        if (ctx == null) return new ColorDrawable(Color.WHITE);
        if (token == null || token.trim().length() == 0) {
            return new ColorDrawable(Color.WHITE);
        }
        String v = token.trim();

        if (v.startsWith("@color/") || v.startsWith("#") || v.startsWith("0x")) {
            return new ColorDrawable(resolveColor(v, Color.WHITE));
        }

        if (!v.startsWith("@")) {
            try {
                int id = ctx.getResources().getIdentifier(v, "drawable", ctx.getPackageName());
                if (id != 0) {
                    Drawable d = ctx.getResources().getDrawable(id);
                    if (d != null) return d;
                }
            } catch (Throwable ignored) {}
        }

        File file = findDrawableFile(v);
        if (file != null && file.isFile()) {
            // vector / shape / selector / layer-list XML: decodeFile cannot read these
            if (file.getName().toLowerCase(Locale.US).endsWith(".xml")) {
                Drawable xml = inflateDrawableXml(ctx, file);
                if (xml != null) return xml;
            }
            try {
                Bitmap bmp = BitmapFactory.decodeFile(file.getAbsolutePath());
                if (bmp != null) {
                    return new BitmapDrawable(ctx.getResources(), bmp);
                }
            } catch (Throwable t) {
                Log.w(TAG, "drawable decode failed " + file, t);
            }
            Drawable fallbackXml = inflateDrawableXml(ctx, file);
            if (fallbackXml != null) return fallbackXml;
        }

        if (v.startsWith("@android:drawable/")) {
            try {
                String n = v.substring(18);
                int id = ctx.getResources().getIdentifier(n, "drawable", "android");
                if (id != 0) {
                    Drawable d = ctx.getResources().getDrawable(id);
                    if (d != null) return d;
                }
            } catch (Throwable ignored) {}
        }

        Log.d(TAG, "drawable miss → white: " + v);
        return new ColorDrawable(Color.WHITE);
    }

    /**
     * Inflates a project {@code .xml} drawable from a FILE.
     *
     * <p>{@code Drawable.createFromXml(res, parser)} cannot be used here: on API 31+ it calls
     * {@code Resources.obtainAttributes()}, which casts the parser to {@code XmlBlock$Parser} —
     * our KXml parser is not one, so every shape/vector threw
     * {@code ClassCastException: XmlPullAttributes cannot be cast to XmlBlock$Parser}.
     * So the XML is read by hand and the matching Drawable is built directly.</p>
     *
     * <p>shape (solid / corners / stroke / gradient / padding / size), selector, layer-list,
     * ripple, inset — sab manually bante hain. vector ke liye path fill colour ka fallback.</p>
     */
    private static Drawable inflateDrawableXml(Context ctx, File file) {
        if (ctx == null || file == null) return null;
        String key;
        try {
            key = file.getCanonicalPath();
        } catch (Throwable t) {
            key = file.getAbsolutePath();
        }
        // A selector / layer-list whose item points back at itself (or an a.xml -> b.xml -> a.xml
        // loop) recursed buildSelector -> inflateDrawableXml -> buildDrawable forever and threw
        // StackOverflowError while the editor was setting the image up. One file may be inflated
        // once per call stack; a second attempt is a cycle, not a real drawable. Per thread, so a
        // background parse of the same file is never mistaken for a cycle.
        java.util.HashSet<String> inFlight = inflatingPaths.get();
        if (!inFlight.add(key)) {
            Log.w(TAG, "drawable cycle, skipping " + file.getName());
            return null;
        }
        try {
            return inflateDrawableXmlInner(ctx, file);
        } finally {
            inFlight.remove(key);
        }
    }

    /** Drawable xml files currently being inflated on this thread's call stack (cycle guard). */
    private static final ThreadLocal<java.util.HashSet<String>> inflatingPaths =
            new ThreadLocal<java.util.HashSet<String>>() {
                @Override protected java.util.HashSet<String> initialValue() {
                    return new java.util.HashSet<String>();
                }
            };

    private static Drawable inflateDrawableXmlInner(Context ctx, File file) {
        try {
            long mod = file.lastModified();
            Drawable cached = drawableCache.get(file.getAbsolutePath());
            Long stamp = drawableStamp.get(file.getAbsolutePath());
            if (cached != null && stamp != null && stamp.longValue() == mod) return cached;

            org.xmlpull.v1.XmlPullParserFactory factory = org.xmlpull.v1.XmlPullParserFactory.newInstance();
            factory.setNamespaceAware(true);
            org.xmlpull.v1.XmlPullParser parser = factory.newPullParser();
            parser.setInput(new java.io.FileReader(file));
            Drawable d = buildDrawable(ctx, parser);
            if (d instanceof VectorXmlDrawable) {
                // vectors are never cached (their animation state and bounds belong to one view),
                // but one that drew nothing is a miss: the caller must retry, not show a blank
                if (!((VectorXmlDrawable) d).hasVisiblePaint()) {
                    Log.d(TAG, "vector without visible paint: " + file.getName());
                    return null;
                }
                Log.d(TAG, "xml vector ok: " + file.getName());
            } else if (d != null) {
                drawableCache.put(file.getAbsolutePath(), d);
                drawableStamp.put(file.getAbsolutePath(), Long.valueOf(mod));
                Log.d(TAG, "xml drawable ok: " + file.getName());
            } else {
                Log.d(TAG, "xml drawable unsupported: " + file.getName());
            }
            return d;
        } catch (Throwable t) {
            Log.w(TAG, "xml drawable failed: " + file, t);
            return null;
        }
    }

    // ------------------------------------------------------------------ xml → Drawable

    private static final Map<String, Drawable> drawableCache = new HashMap<String, Drawable>();
    private static final Map<String, Long> drawableStamp = new HashMap<String, Long>();

    private static Drawable buildDrawable(Context ctx, org.xmlpull.v1.XmlPullParser p) throws Exception {
        int ev = p.getEventType();
        while (ev != org.xmlpull.v1.XmlPullParser.START_TAG && ev != org.xmlpull.v1.XmlPullParser.END_DOCUMENT) {
            ev = p.next();
        }
        if (ev == org.xmlpull.v1.XmlPullParser.END_DOCUMENT) return null;
        String tag = localName(p);
        if ("shape".equals(tag)) return buildShape(ctx, p);
        if ("selector".equals(tag)) return buildSelector(ctx, p);
        if ("layer-list".equals(tag)) return buildLayerList(ctx, p);
        if ("ripple".equals(tag)) return buildRipple(ctx, p);
        if ("inset".equals(tag)) return buildInset(ctx, p);
        if ("vector".equals(tag)) return buildVector(ctx, p);
        if ("animated-vector".equals(tag)) return buildAnimatedVector(ctx, p);
        if ("color".equals(tag)) {
            int c = resolveColor(attr(p, "color"), Color.TRANSPARENT);
            return new ColorDrawable(c);
        }
        return null;
    }

    private static String localName(org.xmlpull.v1.XmlPullParser p) {
        String n = p.getName();
        if (n == null) return "";
        int i = n.indexOf(':');
        return i >= 0 ? n.substring(i + 1) : n;
    }

    /** Attribute by local name, namespace-agnostic (android:, app:, none). */
    private static String attr(org.xmlpull.v1.XmlPullParser p, String name) {
        for (int i = 0; i < p.getAttributeCount(); i++) {
            String an = p.getAttributeName(i);
            if (an == null) continue;
            int c = an.indexOf(':');
            if (c >= 0) an = an.substring(c + 1);
            if (an.equals(name)) return p.getAttributeValue(i);
        }
        return null;
    }

    private static GradientDrawable buildShape(Context ctx, org.xmlpull.v1.XmlPullParser p) throws Exception {
        GradientDrawable gd = new GradientDrawable();
        String shape = attr(p, "shape");
        if ("oval".equalsIgnoreCase(shape)) gd.setShape(GradientDrawable.OVAL);
        else if ("line".equalsIgnoreCase(shape)) gd.setShape(GradientDrawable.LINE);
        else if ("ring".equalsIgnoreCase(shape)) gd.setShape(GradientDrawable.RING);
        else gd.setShape(GradientDrawable.RECTANGLE);

        int depth = p.getDepth();
        int ev = p.next();
        while (!(ev == org.xmlpull.v1.XmlPullParser.END_TAG && p.getDepth() == depth)) {
            if (ev == org.xmlpull.v1.XmlPullParser.END_DOCUMENT) break;
            if (ev == org.xmlpull.v1.XmlPullParser.START_TAG) {
                String t = localName(p);
                if ("solid".equals(t)) {
                    gd.setColor(resolveColor(attr(p, "color"), Color.TRANSPARENT));
                } else if ("corners".equals(t)) {
                    String r = attr(p, "radius");
                    if (r != null) {
                        gd.setCornerRadius(resolveDimen(ctx, r, 0f));
                    } else {
                        float[] radii = new float[]{
                                resolveDimen(ctx, attr(p, "topLeftRadius"), 0f),
                                resolveDimen(ctx, attr(p, "topLeftRadius"), 0f),
                                resolveDimen(ctx, attr(p, "topRightRadius"), 0f),
                                resolveDimen(ctx, attr(p, "topRightRadius"), 0f),
                                resolveDimen(ctx, attr(p, "bottomRightRadius"), 0f),
                                resolveDimen(ctx, attr(p, "bottomRightRadius"), 0f),
                                resolveDimen(ctx, attr(p, "bottomLeftRadius"), 0f),
                                resolveDimen(ctx, attr(p, "bottomLeftRadius"), 0f)};
                        gd.setCornerRadii(radii);
                    }
                } else if ("stroke".equals(t)) {
                    int w = (int) resolveDimen(ctx, attr(p, "width"), 0f);
                    int c = resolveColor(attr(p, "color"), Color.TRANSPARENT);
                    float dashW = resolveDimen(ctx, attr(p, "dashWidth"), 0f);
                    float dashG = resolveDimen(ctx, attr(p, "dashGap"), 0f);
                    if (dashW > 0f) gd.setStroke(w, c, dashW, dashG);
                    else gd.setStroke(w, c);
                } else if ("gradient".equals(t)) {
                    String type = attr(p, "type");
                    if ("radial".equalsIgnoreCase(type)) gd.setGradientType(GradientDrawable.RADIAL_GRADIENT);
                    else if ("sweep".equalsIgnoreCase(type)) gd.setGradientType(GradientDrawable.SWEEP_GRADIENT);
                    else gd.setGradientType(GradientDrawable.LINEAR_GRADIENT);
                    int start = resolveColor(attr(p, "startColor"), Color.TRANSPARENT);
                    int end = resolveColor(attr(p, "endColor"), Color.TRANSPARENT);
                    String center = attr(p, "centerColor");
                    if (center != null) {
                        gd.setColors(new int[]{start, resolveColor(center, Color.TRANSPARENT), end});
                    } else {
                        gd.setColors(new int[]{start, end});
                    }
                    gd.setOrientation(angleToOrientation(attr(p, "angle")));
                    String gradRadius = attr(p, "gradientRadius");
                    if (gradRadius != null) gd.setGradientRadius(resolveDimen(ctx, gradRadius, 0f));
                    String useLevel = attr(p, "useLevel");
                    if ("true".equalsIgnoreCase(useLevel)) gd.setUseLevel(true);
                } else if ("padding".equals(t)) {
                    gd.setPadding((int) resolveDimen(ctx, attr(p, "left"), 0f),
                            (int) resolveDimen(ctx, attr(p, "top"), 0f),
                            (int) resolveDimen(ctx, attr(p, "right"), 0f),
                            (int) resolveDimen(ctx, attr(p, "bottom"), 0f));
                } else if ("size".equals(t)) {
                    gd.setSize((int) resolveDimen(ctx, attr(p, "width"), 0f),
                            (int) resolveDimen(ctx, attr(p, "height"), 0f));
                }
            }
            ev = p.next();
        }
        return gd;
    }

    private static GradientDrawable.Orientation angleToOrientation(String angle) {
        int a = 0;
        try {
            if (angle != null) a = (int) Float.parseFloat(angle.trim());
        } catch (Throwable ignored) {}
        if (a < 0) a += 360;
        a = a % 360;
        if (a == 45) return GradientDrawable.Orientation.BL_TR;
        if (a == 90) return GradientDrawable.Orientation.BOTTOM_TOP;
        if (a == 135) return GradientDrawable.Orientation.BR_TL;
        if (a == 180) return GradientDrawable.Orientation.RIGHT_LEFT;
        if (a == 225) return GradientDrawable.Orientation.TR_BL;
        if (a == 270) return GradientDrawable.Orientation.TOP_BOTTOM;
        if (a == 315) return GradientDrawable.Orientation.TL_BR;
        return GradientDrawable.Orientation.LEFT_RIGHT;
    }

    /** First usable {@code <item>} of a selector. */
    private static Drawable buildSelector(Context ctx, org.xmlpull.v1.XmlPullParser p) throws Exception {
        int depth = p.getDepth();
        int ev = p.next();
        while (!(ev == org.xmlpull.v1.XmlPullParser.END_TAG && p.getDepth() == depth)) {
            if (ev == org.xmlpull.v1.XmlPullParser.END_DOCUMENT) break;
            if (ev == org.xmlpull.v1.XmlPullParser.START_TAG && "item".equals(localName(p))) {
                String drawable = attr(p, "drawable");
                if (drawable != null) {
                    String resolved = drawable.startsWith("@") ? drawable : "@drawable/" + drawable;
                    File f = findDrawableFile(resolved);
                    if (f != null && f.isFile()) {
                        if (f.getName().toLowerCase(Locale.US).endsWith(".xml")) {
                            Drawable d = inflateDrawableXml(ctx, f);
                            if (d != null) return d;
                        }
                    }
                }
                String color = attr(p, "color");
                if (color != null) return new ColorDrawable(resolveColor(color, Color.TRANSPARENT));
                skip(p, depth + 1);
            }
            ev = p.next();
        }
        return null;
    }

    private static Drawable buildLayerList(Context ctx, org.xmlpull.v1.XmlPullParser p) throws Exception {
        ArrayList<Drawable> layers = new ArrayList<Drawable>();
        ArrayList<int[]> insets = new ArrayList<int[]>();
        int depth = p.getDepth();
        int ev = p.next();
        while (!(ev == org.xmlpull.v1.XmlPullParser.END_TAG && p.getDepth() == depth)) {
            if (ev == org.xmlpull.v1.XmlPullParser.END_DOCUMENT) break;
            if (ev == org.xmlpull.v1.XmlPullParser.START_TAG && "item".equals(localName(p))) {
                Drawable inner = null;
                String drawable = attr(p, "drawable");
                if (drawable != null) {
                    File f = findDrawableFile(drawable.startsWith("@") ? drawable : "@drawable/" + drawable);
                    if (f != null && f.isFile() && f.getName().toLowerCase(Locale.US).endsWith(".xml")) {
                        inner = inflateDrawableXml(ctx, f);
                    }
                }
                if (inner == null) {
                    String color = attr(p, "color");
                    inner = new ColorDrawable(color != null ? resolveColor(color, Color.TRANSPARENT) : Color.TRANSPARENT);
                }
                layers.add(inner);
                insets.add(new int[]{
                        (int) resolveDimen(ctx, attr(p, "left"), 0f),
                        (int) resolveDimen(ctx, attr(p, "top"), 0f),
                        (int) resolveDimen(ctx, attr(p, "right"), 0f),
                        (int) resolveDimen(ctx, attr(p, "bottom"), 0f)});
                skip(p, depth + 1);
            }
            ev = p.next();
        }
        if (layers.isEmpty()) return null;
        LayerDrawable ld = new LayerDrawable(layers.toArray(new Drawable[layers.size()]));
        for (int i = 0; i < insets.size(); i++) {
            int[] in = insets.get(i);
            try {
                ld.setLayerInset(i, in[0], in[1], in[2], in[3]);
            } catch (Throwable ignored) {}
        }
        return ld;
    }

    private static Drawable buildRipple(Context ctx, org.xmlpull.v1.XmlPullParser p) throws Exception {
        String color = attr(p, "color");
        int depth = p.getDepth();
        int ev = p.next();
        while (!(ev == org.xmlpull.v1.XmlPullParser.END_TAG && p.getDepth() == depth)) {
            if (ev == org.xmlpull.v1.XmlPullParser.END_DOCUMENT) break;
            if (ev == org.xmlpull.v1.XmlPullParser.START_TAG) {
                Drawable inner = buildDrawable(ctx, p);
                if (inner != null) return inner;
            }
            ev = p.next();
        }
        return new ColorDrawable(color != null ? resolveColor(color, Color.TRANSPARENT) : Color.TRANSPARENT);
    }

    private static Drawable buildInset(Context ctx, org.xmlpull.v1.XmlPullParser p) throws Exception {
        Drawable inner = null;
        int depth = p.getDepth();
        int ev = p.next();
        while (!(ev == org.xmlpull.v1.XmlPullParser.END_TAG && p.getDepth() == depth)) {
            if (ev == org.xmlpull.v1.XmlPullParser.END_DOCUMENT) break;
            if (ev == org.xmlpull.v1.XmlPullParser.START_TAG && inner == null) {
                inner = buildDrawable(ctx, p);
            }
            ev = p.next();
        }
        if (inner == null) return null;
        try {
            return new android.graphics.drawable.InsetDrawable(inner,
                    (int) resolveDimen(ctx, attr(p, "insetLeft"), 0f),
                    (int) resolveDimen(ctx, attr(p, "insetTop"), 0f),
                    (int) resolveDimen(ctx, attr(p, "insetRight"), 0f),
                    (int) resolveDimen(ctx, attr(p, "insetBottom"), 0f));
        } catch (Throwable t) {
            return inner;
        }
    }

    /** Vector: a platform parser is required to inflate it, so show its first path colour. */
    // ------------------------------------------------------------------ vector renderer (dynamic: animatable)

    private static final class VecGrad {
        int type;            // 0 linear, 1 radial, 2 sweep
        float x0, y0, x1, y1, cx, cy, r;
        int tile;            // 0 clamp, 1 repeat, 2 mirror
        int sc = Integer.MIN_VALUE, mc = Integer.MIN_VALUE, ec = Integer.MIN_VALUE;
        java.util.ArrayList<Integer> cols = new java.util.ArrayList<Integer>();
        java.util.ArrayList<Float> offs = new java.util.ArrayList<Float>();

        android.graphics.Shader build() {
            int[] c;
            float[] pos = null;
            if (cols.size() >= 2) {
                c = new int[cols.size()];
                pos = new float[cols.size()];
                for (int i = 0; i < c.length; i++) {
                    c[i] = cols.get(i).intValue();
                    pos[i] = offs.get(i).floatValue();
                }
            } else if (sc != Integer.MIN_VALUE && ec != Integer.MIN_VALUE) {
                if (mc != Integer.MIN_VALUE) { c = new int[]{sc, mc, ec}; pos = new float[]{0f, 0.5f, 1f}; }
                else c = new int[]{sc, ec};
            } else {
                return null;
            }
            android.graphics.Shader.TileMode tm = tile == 1 ? android.graphics.Shader.TileMode.REPEAT
                    : tile == 2 ? android.graphics.Shader.TileMode.MIRROR : android.graphics.Shader.TileMode.CLAMP;
            if (type == 1) return new android.graphics.RadialGradient(cx, cy, r <= 0 ? 1f : r, c, pos, tm);
            if (type == 2) return new android.graphics.SweepGradient(cx, cy, c, pos);
            return new android.graphics.LinearGradient(x0, y0, x1, y1, c, pos, tm);
        }
    }

    /** One &lt;group&gt;: its transform is recomputed from these fields every draw, so animators can move them. */
    private static final class VecGroup {
        VecGroup parent;
        float px, py, tx, ty, sx = 1f, sy = 1f, rot;
        float[] init;

        void captureInitial() { init = new float[]{px, py, tx, ty, sx, sy, rot}; }

        void resetInitial() {
            if (init == null) return;
            px = init[0]; py = init[1]; tx = init[2]; ty = init[3]; sx = init[4]; sy = init[5]; rot = init[6];
        }

        android.graphics.Matrix world() {
            android.graphics.Matrix m = parent == null ? new android.graphics.Matrix() : parent.world();
            m.preTranslate(tx + px, ty + py);
            m.preRotate(rot);
            m.preScale(sx, sy);
            m.preTranslate(-px, -py);
            return m;
        }
    }

    private static final class VecClip {
        android.graphics.Path path;
        VecGroup group;
    }

    private static final class VecItem {
        String name;
        android.graphics.Path raw;
        String pathData;
        android.graphics.Path iraw;
        VecGroup group;
        int fc, sc;
        float fa, sa, sw, miter, ts, te, to;
        String cap, join;
        android.graphics.Shader fillShader, strokeShader;
        java.util.ArrayList<VecClip> clips;
        // trim cache
        android.graphics.Path trimmed;
        float cts = -1f, cte = -1f, cto = -1f;
        // initial values (animation reset)
        int ifc, isc;
        float ifa, isa, isw, its, ite, ito;

        void captureInitial() {
            ifc = fc; isc = sc; ifa = fa; isa = sa; isw = sw; its = ts; ite = te; ito = to; iraw = raw;
        }

        void resetInitial() {
            fc = ifc; sc = isc; fa = ifa; sa = isa; sw = isw; ts = its; te = ite; to = ito;
            if (iraw != null) { raw = iraw; trimmed = null; cts = -1f; }
        }

        android.graphics.Path shown() {
            if (ts == 0f && te == 1f && to == 0f) return raw;
            if (trimmed != null && cts == ts && cte == te && cto == to) return trimmed;
            android.graphics.Path out = new android.graphics.Path();
            android.graphics.PathMeasure pm = new android.graphics.PathMeasure(raw, false);
            float len = pm.getLength();
            if (len > 0f) {
                float s = (ts + to) % 1f, e = (te + to) % 1f;
                if (s < 0f) s += 1f;
                if (e < 0f) e += 1f;
                if (te - ts >= 1f) { s = 0f; e = 1f; }
                if (e > s || (te - ts) >= 1f) {
                    pm.getSegment(s * len, e * len, out, true);
                } else if (e < s) {
                    pm.getSegment(s * len, len, out, true);
                    pm.getSegment(0f, e * len, out, true);
                }
            }
            out.setFillType(raw.getFillType());
            trimmed = out; cts = ts; cte = te; cto = to;
            return out;
        }
    }

    /** Real vector renderer: groups, clip-path, gradients, trimPath, fill/stroke, tint, animation. */
    private static Drawable buildVector(Context ctx, org.xmlpull.v1.XmlPullParser p) throws Exception {
        float density = ctx.getResources().getDisplayMetrics().density;
        float w = vecDim(attr(p, "width"), density, 24f * density);
        float h = vecDim(attr(p, "height"), density, 24f * density);
        float vw = vecNum(attr(p, "viewportWidth"), w / density);
        float vh = vecNum(attr(p, "viewportHeight"), h / density);
        VectorXmlDrawable vd = new VectorXmlDrawable((int) w, (int) h, vw, vh);
        vd.setAlpha((int) (vecNum(attr(p, "alpha"), 1f) * 255));
        String tint = attr(p, "tint");
        if (tint != null) {
            int c = vecColor(ctx, tint, Integer.MIN_VALUE);
            if (c != Integer.MIN_VALUE) vd.setTintColor(c);
        }
        VecGroup rootGroup = new VecGroup();
        vd.registerGroup(attr(p, "name"), rootGroup);
        java.util.ArrayList<VecGroup> stack = new java.util.ArrayList<VecGroup>();
        java.util.ArrayList<java.util.ArrayList<VecClip>> clips = new java.util.ArrayList<java.util.ArrayList<VecClip>>();
        stack.add(rootGroup);
        clips.add(new java.util.ArrayList<VecClip>());
        int depth = p.getDepth();
        int ev = p.next();
        while (!(ev == org.xmlpull.v1.XmlPullParser.END_TAG && p.getDepth() == depth)) {
            if (ev == org.xmlpull.v1.XmlPullParser.END_DOCUMENT) break;
            if (ev == org.xmlpull.v1.XmlPullParser.START_TAG) {
                String n = localName(p);
                VecGroup top = stack.get(stack.size() - 1);
                if ("group".equals(n)) {
                    VecGroup g = new VecGroup();
                    g.parent = top;
                    g.px = vecNum(attr(p, "pivotX"), 0f); g.py = vecNum(attr(p, "pivotY"), 0f);
                    g.tx = vecNum(attr(p, "translateX"), 0f); g.ty = vecNum(attr(p, "translateY"), 0f);
                    g.sx = vecNum(attr(p, "scaleX"), 1f); g.sy = vecNum(attr(p, "scaleY"), 1f);
                    g.rot = vecNum(attr(p, "rotation"), 0f);
                    vd.registerGroup(attr(p, "name"), g);
                    stack.add(g);
                    clips.add(new java.util.ArrayList<VecClip>(clips.get(clips.size() - 1)));
                } else if ("clip-path".equals(n)) {
                    String data = attr(p, "pathData");
                    if (data != null && data.length() > 0) {
                        try {
                            android.graphics.Path cp = androidx.core.graphics.PathParser.createPathFromPathData(data);
                            if (cp != null) {
                                VecClip vc = new VecClip();
                                vc.path = cp; vc.group = top;
                                clips.get(clips.size() - 1).add(vc);
                            }
                        } catch (Throwable t) { Log.w(TAG, "clip-path skipped", t); }
                    }
                } else if ("path".equals(n)) {
                    try {
                        readVectorPath(ctx, p, vd, top, clips.get(clips.size() - 1));
                    } catch (Throwable t) { Log.w(TAG, "vector path skipped", t); }
                }
            } else if (ev == org.xmlpull.v1.XmlPullParser.END_TAG && "group".equals(localName(p)) && stack.size() > 1) {
                stack.remove(stack.size() - 1);
                clips.remove(clips.size() - 1);
            }
            ev = p.next();
        }
        vd.seal();
        return vd;
    }

    /** Reads one &lt;path&gt; including nested aapt:attr gradients; leaves parser on the path END_TAG. */
    private static void readVectorPath(Context ctx, org.xmlpull.v1.XmlPullParser p, VectorXmlDrawable vd,
                                       VecGroup group, java.util.ArrayList<VecClip> clips) throws Exception {
        String pname = attr(p, "name");
        String data = attr(p, "pathData");
        String fill = attr(p, "fillColor");
        String stroke = attr(p, "strokeColor");
        String fillType = attr(p, "fillType");
        float fa = vecNum(attr(p, "fillAlpha"), 1f), sa = vecNum(attr(p, "strokeAlpha"), 1f);
        float sw = vecNum(attr(p, "strokeWidth"), 0f), miter = vecNum(attr(p, "strokeMiterLimit"), 4f);
        float ts = vecNum(attr(p, "trimPathStart"), 0f), te = vecNum(attr(p, "trimPathEnd"), 1f);
        float to = vecNum(attr(p, "trimPathOffset"), 0f);
        String cap = attr(p, "strokeLineCap"), join = attr(p, "strokeLineJoin");
        VecGrad fillG = null, strokeG = null, cur = null;
        boolean toFill = true;
        int depth = p.getDepth();
        int ev = p.next();
        while (!(ev == org.xmlpull.v1.XmlPullParser.END_TAG && p.getDepth() == depth)) {
            if (ev == org.xmlpull.v1.XmlPullParser.END_DOCUMENT) break;
            if (ev == org.xmlpull.v1.XmlPullParser.START_TAG) {
                String n = localName(p);
                if ("attr".equals(n)) {
                    String an = attr(p, "name");
                    toFill = an == null || an.indexOf("stroke") < 0;
                } else if ("gradient".equals(n)) {
                    cur = new VecGrad();
                    String type = attr(p, "type");
                    cur.type = "radial".equals(type) ? 1 : "sweep".equals(type) ? 2 : 0;
                    cur.x0 = vecNum(attr(p, "startX"), 0f); cur.y0 = vecNum(attr(p, "startY"), 0f);
                    cur.x1 = vecNum(attr(p, "endX"), 0f); cur.y1 = vecNum(attr(p, "endY"), 0f);
                    cur.cx = vecNum(attr(p, "centerX"), 0f); cur.cy = vecNum(attr(p, "centerY"), 0f);
                    cur.r = vecNum(attr(p, "gradientRadius"), 0f);
                    String tm = attr(p, "tileMode");
                    cur.tile = "repeat".equals(tm) ? 1 : "mirror".equals(tm) ? 2 : 0;
                    String s1 = attr(p, "startColor"), s2 = attr(p, "centerColor"), s3 = attr(p, "endColor");
                    if (s1 != null) cur.sc = vecColor(ctx, s1, Color.TRANSPARENT);
                    if (s2 != null) cur.mc = vecColor(ctx, s2, Color.TRANSPARENT);
                    if (s3 != null) cur.ec = vecColor(ctx, s3, Color.TRANSPARENT);
                    if (toFill) fillG = cur; else strokeG = cur;
                } else if ("item".equals(n) && cur != null) {
                    String c = attr(p, "color");
                    if (c != null) {
                        cur.cols.add(Integer.valueOf(vecColor(ctx, c, Color.TRANSPARENT)));
                        cur.offs.add(Float.valueOf(vecNum(attr(p, "offset"), 0f)));
                    }
                }
            }
            ev = p.next();
        }
        if (data == null || data.length() == 0) return;
        android.graphics.Path path = androidx.core.graphics.PathParser.createPathFromPathData(data);
        if (path == null) return;
        if ("evenOdd".equals(fillType)) path.setFillType(android.graphics.Path.FillType.EVEN_ODD);
        VecItem it = new VecItem();
        it.name = pname;
        it.pathData = data;
        it.raw = path;
        it.group = group;
        it.fc = (fill == null) ? Color.TRANSPARENT : vecColor(ctx, fill, Color.BLACK);
        it.sc = (stroke == null) ? Color.TRANSPARENT : vecColor(ctx, stroke, Color.BLACK);
        it.fa = fa; it.sa = sa; it.sw = sw; it.miter = miter; it.cap = cap; it.join = join;
        it.ts = ts; it.te = te; it.to = to;
        if (fillG != null) { it.fillShader = fillG.build(); if (it.fillShader != null) it.fc = Color.BLACK; }
        if (strokeG != null) { it.strokeShader = strokeG.build(); if (it.strokeShader != null) it.sc = Color.BLACK; }
        it.clips = new java.util.ArrayList<VecClip>(clips);
        vd.addItem(it);
    }

    private static float vecNum(String v, float def) {
        if (v == null) return def;
        try { return Float.parseFloat(v.trim()); } catch (Throwable t) { return def; }
    }

    private static float vecDim(String v, float density, float def) {
        if (v == null) return def;
        v = v.trim();
        try {
            if (v.endsWith("dp")) return Float.parseFloat(v.substring(0, v.length() - 2)) * density;
            if (v.endsWith("dip")) return Float.parseFloat(v.substring(0, v.length() - 3)) * density;
            if (v.endsWith("px")) return Float.parseFloat(v.substring(0, v.length() - 2));
            return Float.parseFloat(v);
        } catch (Throwable t) { return def; }
    }

    /** @color/x, #hex, ?attr/x, ?android:attr/x -> argb; def when nothing resolves. */
    private static int vecColor(Context ctx, String s, int def) {
        if (s == null) return def;
        s = s.trim();
        int c = Integer.MIN_VALUE;
        try { c = resolveColor(s, Integer.MIN_VALUE); } catch (Throwable ignored) {}
        if (c != Integer.MIN_VALUE) return c;
        if (s.startsWith("?")) {
            try {
                boolean isAndroidAttr = s.startsWith("?android:");
                String name = s.substring(s.lastIndexOf('/') + 1);
                int id = ctx.getResources().getIdentifier(name, "attr", isAndroidAttr ? "android" : ctx.getPackageName());
                if (id != 0) {
                    android.util.TypedValue tv = new android.util.TypedValue();
                    if (ctx.getTheme().resolveAttribute(id, tv, true)
                            && tv.type >= android.util.TypedValue.TYPE_FIRST_COLOR_INT
                            && tv.type <= android.util.TypedValue.TYPE_LAST_COLOR_INT) {
                        return tv.data;
                    }
                }
            } catch (Throwable ignored) {}
            return 0xFF9E9E9E; // theme colour not resolvable in the editor: neutral grey so it stays visible
        }
        return def;
    }

    /** ColorDrawable subclass only so resolveDrawableOrNull can tell it from a "miss". */
    public static final class VectorXmlDrawable extends ColorDrawable {
        private final int iw, ih;
        private final float vw, vh;
        private final java.util.ArrayList<VecItem> items = new java.util.ArrayList<VecItem>();
        private final java.util.HashMap<String, VecGroup> groups = new java.util.HashMap<String, VecGroup>();
        private final java.util.HashMap<String, VecItem> named = new java.util.HashMap<String, VecItem>();
        private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private int tint = Integer.MIN_VALUE;
        private int alpha = 255;
        private java.util.ArrayList<android.animation.Animator> anims;
        private boolean running = false;
        private VecGroup[] allGroups = new VecGroup[0];

        VectorXmlDrawable(int iw, int ih, float vw, float vh) {
            super(Color.TRANSPARENT);
            this.iw = iw; this.ih = ih;
            this.vw = vw <= 0 ? 24f : vw; this.vh = vh <= 0 ? 24f : vh;
        }

        void setTintColor(int c) { tint = c; }
        void addItem(VecItem it) {
            items.add(it);
            if (it.name != null && it.name.length() > 0) named.put(it.name, it);
        }
        void registerGroup(String name, VecGroup g) {
            if (name != null && name.length() > 0) groups.put(name, g);
            VecGroup[] n = new VecGroup[allGroups.length + 1];
            System.arraycopy(allGroups, 0, n, 0, allGroups.length);
            n[allGroups.length] = g;
            allGroups = n;
        }
        void seal() {
            for (int i = 0; i < allGroups.length; i++) allGroups[i].captureInitial();
            for (int i = 0; i < items.size(); i++) items.get(i).captureInitial();
        }

        public boolean hasAnimators() { return anims != null && !anims.isEmpty(); }

        /** False when every path came out transparent — the widget would show nothing at all. */
        boolean hasVisiblePaint() {
            for (int i = 0; i < items.size(); i++) {
                VecItem it = items.get(i);
                if (it.fillShader != null || it.strokeShader != null) return true;
                if (it.fc != Color.TRANSPARENT && it.fa > 0f) return true;
                if (it.sc != Color.TRANSPARENT && it.sa > 0f && it.sw > 0f) return true;
            }
            return false;
        }
        void setAnimators(java.util.ArrayList<android.animation.Animator> list) { anims = list; }

        /** Canvas: park an animated vector on its first frame instead of a half-played state. */
        public void resetAnimation() { stopAnimators(); }

        void applyFloat(String target, String prop, float v) {
            VecGroup g = groups.get(target);
            if (g != null) {
                if ("rotation".equals(prop)) g.rot = v;
                else if ("translateX".equals(prop)) g.tx = v;
                else if ("translateY".equals(prop)) g.ty = v;
                else if ("scaleX".equals(prop)) g.sx = v;
                else if ("scaleY".equals(prop)) g.sy = v;
                else if ("pivotX".equals(prop)) g.px = v;
                else if ("pivotY".equals(prop)) g.py = v;
            }
            VecItem it = named.get(target);
            if (it != null) {
                if ("fillAlpha".equals(prop)) it.fa = v;
                else if ("strokeAlpha".equals(prop)) it.sa = v;
                else if ("strokeWidth".equals(prop)) it.sw = v;
                else if ("trimPathStart".equals(prop)) it.ts = v;
                else if ("trimPathEnd".equals(prop)) it.te = v;
                else if ("trimPathOffset".equals(prop)) it.to = v;
            }
            invalidateSelf();
        }

        String pathDataOf(String target) {
            VecItem it = named.get(target);
            return it == null ? null : it.pathData;
        }

        void applyPath(String target, android.graphics.Path np) {
            VecItem it = named.get(target);
            if (it == null) return;
            np.setFillType(it.raw.getFillType());
            it.raw = np;
            it.trimmed = null;
            it.cts = -1f;
            invalidateSelf();
        }

        void applyColor(String target, String prop, int c) {
            VecItem it = named.get(target);
            if (it != null) {
                if ("fillColor".equals(prop)) { it.fc = c; it.fillShader = null; }
                else if ("strokeColor".equals(prop)) { it.sc = c; it.strokeShader = null; }
            }
            invalidateSelf();
        }

        private void stopAnimators() {
            running = false;
            if (anims != null) {
                for (int i = 0; i < anims.size(); i++) {
                    try { anims.get(i).cancel(); } catch (Throwable ignored) {}
                }
            }
            for (int i = 0; i < allGroups.length; i++) allGroups[i].resetInitial();
            for (int i = 0; i < items.size(); i++) items.get(i).resetInitial();
        }

        private void syncAnimationState() {
            if (anims == null || anims.isEmpty()) return;
            boolean enabled = isAnimationEnabled();
            if (enabled && !running) {
                running = true;
                for (int i = 0; i < anims.size(); i++) {
                    try { anims.get(i).start(); } catch (Throwable t) { Log.w(TAG, "vector animator", t); }
                }
            } else if (!enabled && running) {
                stopAnimators();
            }
        }

        /** Called by animators: when nobody shows this drawable any more, stop (infinite loops must not leak). */
        boolean stillShown() {
            if (getCallback() != null) return true;
            stopAnimators();
            return false;
        }

        @Override public int getIntrinsicWidth() { return iw; }
        @Override public int getIntrinsicHeight() { return ih; }
        @Override public void setAlpha(int a) { alpha = a; invalidateSelf(); }
        @Override public int getAlpha() { return alpha; }
        @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
        @Override public void setColorFilter(android.graphics.ColorFilter cf) { paint.setColorFilter(cf); invalidateSelf(); }

        @Override public void draw(android.graphics.Canvas canvas) {
            android.graphics.Rect b = getBounds();
            if (b.width() <= 0 || b.height() <= 0) return;
            syncAnimationState();
            int save = canvas.save();
            canvas.translate(b.left, b.top);
            canvas.scale(b.width() / vw, b.height() / vh);
            for (int i = 0; i < items.size(); i++) {
                VecItem it = items.get(i);
                android.graphics.Matrix w = it.group.world();
                android.graphics.Path tp = new android.graphics.Path();
                android.graphics.Path src = it.shown();
                src.transform(w, tp);
                tp.setFillType(src.getFillType());
                int s2 = canvas.save();
                for (int k = 0; k < it.clips.size(); k++) {
                    VecClip vc = it.clips.get(k);
                    android.graphics.Path cp = new android.graphics.Path();
                    vc.path.transform(vc.group.world(), cp);
                    canvas.clipPath(cp);
                }
                if (it.fc != Color.TRANSPARENT || it.fillShader != null) {
                    paint.reset();
                    paint.setAntiAlias(true);
                    paint.setStyle(android.graphics.Paint.Style.FILL);
                    if (it.fillShader != null && tint == Integer.MIN_VALUE) {
                        it.fillShader.setLocalMatrix(w);
                        paint.setShader(it.fillShader);
                    }
                    paint.setColor(tint != Integer.MIN_VALUE ? tint : it.fc);
                    int base = it.fillShader != null && tint == Integer.MIN_VALUE ? 255 : Color.alpha(paint.getColor());
                    paint.setAlpha(Math.round(base * it.fa * alpha / 255f));
                    canvas.drawPath(tp, paint);
                }
                if ((it.sc != Color.TRANSPARENT || it.strokeShader != null) && it.sw > 0) {
                    paint.reset();
                    paint.setAntiAlias(true);
                    paint.setStyle(android.graphics.Paint.Style.STROKE);
                    paint.setStrokeWidth(it.sw);
                    paint.setStrokeMiter(it.miter);
                    if ("round".equals(it.cap)) paint.setStrokeCap(android.graphics.Paint.Cap.ROUND);
                    else if ("square".equals(it.cap)) paint.setStrokeCap(android.graphics.Paint.Cap.SQUARE);
                    if ("round".equals(it.join)) paint.setStrokeJoin(android.graphics.Paint.Join.ROUND);
                    else if ("bevel".equals(it.join)) paint.setStrokeJoin(android.graphics.Paint.Join.BEVEL);
                    if (it.strokeShader != null && tint == Integer.MIN_VALUE) {
                        it.strokeShader.setLocalMatrix(w);
                        paint.setShader(it.strokeShader);
                    }
                    paint.setColor(tint != Integer.MIN_VALUE ? tint : it.sc);
                    int base = it.strokeShader != null && tint == Integer.MIN_VALUE ? 255 : Color.alpha(paint.getColor());
                    paint.setAlpha(Math.round(base * it.sa * alpha / 255f));
                    canvas.drawPath(tp, paint);
                }
                canvas.restoreToCount(s2);
            }
            canvas.restoreToCount(save);
        }
    }

    // ------------------------------------------------------------------ animated-vector

    /** The vector is inflated fresh (never the shared cached one) and gets its objectAnimators. */
    private static Drawable buildAnimatedVector(Context ctx, org.xmlpull.v1.XmlPullParser p) throws Exception {
        String ref = attr(p, "drawable");
        Drawable base = null;
        if (ref != null && ref.length() > 0) {
            File vf = findDrawableFile(ref);
            if (vf != null && vf.isFile() && vf.getName().toLowerCase(Locale.US).endsWith(".xml")) {
                base = inflateDrawableXmlFresh(ctx, vf);
            }
            if (base == null) base = resolveDrawable(ctx, ref);
        }
        if (!(base instanceof VectorXmlDrawable)) return base;
        VectorXmlDrawable vd = (VectorXmlDrawable) base;
        java.util.ArrayList<android.animation.Animator> list = new java.util.ArrayList<android.animation.Animator>();
        String currentTarget = null;
        int depth = p.getDepth();
        int ev = p.next();
        while (!(ev == org.xmlpull.v1.XmlPullParser.END_TAG && p.getDepth() == depth)) {
            if (ev == org.xmlpull.v1.XmlPullParser.END_DOCUMENT) break;
            if (ev == org.xmlpull.v1.XmlPullParser.START_TAG) {
                String n = localName(p);
                if ("target".equals(n)) {
                    currentTarget = attr(p, "name");
                    String animRef = attr(p, "animation");
                    if (currentTarget != null && animRef != null) {
                        try {
                            android.animation.Animator a = loadAnimatorFile(ctx, animRef, vd, currentTarget);
                            if (a != null) list.add(a);
                        } catch (Throwable t) { Log.w(TAG, "animator " + animRef, t); }
                    }
                } else if (("objectAnimator".equals(n) || "set".equals(n)) && currentTarget != null) {
                    try {
                        android.animation.Animator a = parseAnimator(ctx, p, vd, currentTarget);
                        if (a != null) list.add(a);
                    } catch (Throwable t) { Log.w(TAG, "inline animator", t); }
                }
            }
            ev = p.next();
        }
        vd.setAnimators(list);
        return vd;
    }

    private static android.animation.Animator loadAnimatorFile(Context ctx, String ref, VectorXmlDrawable vd,
                                                               String target) throws Exception {
        String n = ref.trim();
        int slash = n.lastIndexOf('/');
        if (slash >= 0) n = n.substring(slash + 1);
        File f = findDrawableFile(n);
        if (f == null || !f.isFile()) return null;
        org.xmlpull.v1.XmlPullParserFactory factory = org.xmlpull.v1.XmlPullParserFactory.newInstance();
        factory.setNamespaceAware(true);
        org.xmlpull.v1.XmlPullParser parser = factory.newPullParser();
        java.io.FileReader reader = new java.io.FileReader(f);
        try {
            parser.setInput(reader);
            int ev = parser.getEventType();
            while (ev != org.xmlpull.v1.XmlPullParser.START_TAG && ev != org.xmlpull.v1.XmlPullParser.END_DOCUMENT) {
                ev = parser.next();
            }
            if (ev != org.xmlpull.v1.XmlPullParser.START_TAG) return null;
            return parseAnimator(ctx, parser, vd, target);
        } finally {
            try { reader.close(); } catch (Throwable ignored) {}
        }
    }

    private static float animDefault(String prop) {
        if ("fillAlpha".equals(prop) || "strokeAlpha".equals(prop) || "trimPathEnd".equals(prop)
                || "scaleX".equals(prop) || "scaleY".equals(prop)) return 1f;
        return 0f;
    }

    private static android.animation.TimeInterpolator animInterpolator(String ref) {
        android.animation.TimeInterpolator def = new android.view.animation.AccelerateDecelerateInterpolator();
        if (ref == null) return def;
        String r = ref.toLowerCase(Locale.US);
        try {
            if (android.os.Build.VERSION.SDK_INT >= 21) {
                if (r.indexOf("fast_out_slow_in") >= 0) return new android.view.animation.PathInterpolator(0.4f, 0f, 0.2f, 1f);
                if (r.indexOf("fast_out_linear_in") >= 0) return new android.view.animation.PathInterpolator(0.4f, 0f, 1f, 1f);
                if (r.indexOf("linear_out_slow_in") >= 0) return new android.view.animation.PathInterpolator(0f, 0f, 0.2f, 1f);
            }
            if (r.indexOf("accelerate_decelerate") >= 0) return def;
            if (r.indexOf("linear") >= 0) return new android.view.animation.LinearInterpolator();
            if (r.indexOf("accelerate") >= 0) return new android.view.animation.AccelerateInterpolator();
            if (r.indexOf("decelerate") >= 0) return new android.view.animation.DecelerateInterpolator();
            if (r.indexOf("overshoot") >= 0 && r.indexOf("anticipate") < 0) return new android.view.animation.OvershootInterpolator();
            if (r.indexOf("anticipate") >= 0) return new android.view.animation.AnticipateInterpolator();
            if (r.indexOf("bounce") >= 0) return new android.view.animation.BounceInterpolator();
        } catch (Throwable ignored) {}
        return def;
    }

    /** Parser sits on a START_TAG of &lt;set&gt; / &lt;objectAnimator&gt;; it is left on that element's END_TAG. */
    private static android.animation.Animator parseAnimator(Context ctx, org.xmlpull.v1.XmlPullParser p,
                                                            final VectorXmlDrawable vd, final String target) throws Exception {
        String tag = localName(p);
        int depth = p.getDepth();
        if ("set".equals(tag)) {
            String ordering = attr(p, "ordering");
            java.util.ArrayList<android.animation.Animator> kids = new java.util.ArrayList<android.animation.Animator>();
            int ev = p.next();
            while (!(ev == org.xmlpull.v1.XmlPullParser.END_TAG && p.getDepth() == depth)) {
                if (ev == org.xmlpull.v1.XmlPullParser.END_DOCUMENT) break;
                if (ev == org.xmlpull.v1.XmlPullParser.START_TAG) {
                    android.animation.Animator a = parseAnimator(ctx, p, vd, target);
                    if (a != null) kids.add(a);
                }
                ev = p.next();
            }
            if (kids.isEmpty()) return null;
            android.animation.AnimatorSet set = new android.animation.AnimatorSet();
            if ("sequentially".equals(ordering)) set.playSequentially(kids);
            else set.playTogether(kids);
            return set;
        }
        final java.util.ArrayList<AnimHolder> holders = new java.util.ArrayList<AnimHolder>();
        final String prop = attr(p, "propertyName");
        if (prop != null && attr(p, "valueTo") != null) {
            AnimHolder single = new AnimHolder();
            single.prop = prop;
            single.from = attr(p, "valueFrom");
            single.to = attr(p, "valueTo");
            holders.add(single);
        }
        String durS = attr(p, "duration");
        String delayS = attr(p, "startOffset");
        String repS = attr(p, "repeatCount");
        String modeS = attr(p, "repeatMode");
        String interp = attr(p, "interpolator");
        AnimHolder curHolder = null;
        int ev2 = p.next();
        while (!(ev2 == org.xmlpull.v1.XmlPullParser.END_TAG && p.getDepth() == depth)) {
            if (ev2 == org.xmlpull.v1.XmlPullParser.END_DOCUMENT) break;
            if (ev2 == org.xmlpull.v1.XmlPullParser.START_TAG) {
                String ct = localName(p);
                if ("propertyValuesHolder".equals(ct)) {
                    curHolder = new AnimHolder();
                    curHolder.prop = attr(p, "propertyName");
                    curHolder.from = attr(p, "valueFrom");
                    curHolder.to = attr(p, "valueTo");
                    if (curHolder.prop != null) holders.add(curHolder);
                } else if ("keyframe".equals(ct) && curHolder != null) {
                    String frac = attr(p, "fraction");
                    String kv = attr(p, "value");
                    if (frac != null && kv != null) {
                        curHolder.fr.add(Float.valueOf(vecNum(frac, 0f)));
                        curHolder.raw.add(kv);
                    }
                }
            }
            ev2 = p.next();
        }
        if (!"objectAnimator".equals(tag) || holders.isEmpty()) return null;
        final java.util.ArrayList<HolderEval> evals = new java.util.ArrayList<HolderEval>();
        for (int h = 0; h < holders.size(); h++) {
            HolderEval he = buildHolderEval(ctx, holders.get(h), vd, target);
            if (he != null) evals.add(he);
        }
        if (evals.isEmpty()) return null;
        android.animation.ValueAnimator va = android.animation.ValueAnimator.ofFloat(0f, 1f);
        va.addUpdateListener(new android.animation.ValueAnimator.AnimatorUpdateListener() {
            @Override public void onAnimationUpdate(android.animation.ValueAnimator a) {
                if (!vd.stillShown()) return;
                float t = ((Float) a.getAnimatedValue()).floatValue();
                for (int k = 0; k < evals.size(); k++) evals.get(k).apply(vd, target, t);
            }
        });
        va.setDuration((long) vecNum(durS, 300f));
        va.setStartDelay((long) vecNum(delayS, 0f));
        int rc = 0;
        if (repS != null) rc = "infinite".equals(repS.trim()) ? android.animation.ValueAnimator.INFINITE : (int) vecNum(repS, 0f);
        va.setRepeatCount(rc);
        if (modeS != null && ("reverse".equals(modeS.trim()) || "2".equals(modeS.trim()))) {
            va.setRepeatMode(android.animation.ValueAnimator.REVERSE);
        }
        va.setInterpolator(animInterpolator(interp));
        return va;
    }

    // ---- value holders: single objectAnimator, propertyValuesHolder + keyframes, pathData morph

    private static final class AnimHolder {
        String prop, from, to;
        final java.util.ArrayList<Float> fr = new java.util.ArrayList<Float>();
        final java.util.ArrayList<String> raw = new java.util.ArrayList<String>();
    }

    /** "M 1,2 L 3,4 Z" as command letters + numbers, so two paths with the same shape can be blended. */
    private static final class PathNodes {
        char[] cmds;
        float[][] args;
    }

    private static final class HolderEval {
        String prop;
        boolean color, path;
        float[] fr;
        float[] f;
        int[] c;
        PathNodes[] nodes;
        /** Structures differ (command letters / counts): step through the keyframe paths instead. */
        android.graphics.Path[] stepPaths;

        void apply(VectorXmlDrawable vd, String target, float t) {
            int n = fr.length;
            int i = 0;
            while (i < n - 2 && t > fr[i + 1]) i++;
            float span = fr[i + 1] - fr[i];
            float local = span <= 0f ? 1f : (t - fr[i]) / span;
            if (path) {
                if (stepPaths != null) {
                    // no morph possible: show the nearer keyframe's path (before this the whole
                    // pathData animation was dropped and the shape never changed)
                    int k = local >= 0.5f ? i + 1 : i;
                    if (k >= stepPaths.length) k = stepPaths.length - 1;
                    android.graphics.Path sp = stepPaths[k];
                    if (sp != null) vd.applyPath(target, sp);
                } else {
                    String d = nodesToString(lerpNodes(nodes[i], nodes[i + 1], local));
                    try {
                        android.graphics.Path np = androidx.core.graphics.PathParser.createPathFromPathData(d);
                        if (np != null) vd.applyPath(target, np);
                    } catch (Throwable ignored) {}
                }
            } else if (color) {
                int v = ((Integer) new android.animation.ArgbEvaluator().evaluate(local,
                        Integer.valueOf(c[i]), Integer.valueOf(c[i + 1]))).intValue();
                vd.applyColor(target, prop, v);
            } else {
                vd.applyFloat(target, prop, f[i] + (f[i + 1] - f[i]) * local);
            }
        }
    }

    private static HolderEval buildHolderEval(Context ctx, AnimHolder h, VectorXmlDrawable vd, String target) {
        try {
            HolderEval he = new HolderEval();
            he.prop = h.prop;
            he.path = "pathData".equals(h.prop);
            he.color = "fillColor".equals(h.prop) || "strokeColor".equals(h.prop);
            java.util.ArrayList<Float> fr = new java.util.ArrayList<Float>(h.fr);
            java.util.ArrayList<String> raw = new java.util.ArrayList<String>(h.raw);
            if (raw.isEmpty()) {
                String from = h.from;
                if (from == null) from = he.path ? vd.pathDataOf(target) : (he.color ? "#00000000" : String.valueOf(animDefault(h.prop)));
                fr.add(Float.valueOf(0f)); raw.add(from);
                fr.add(Float.valueOf(1f)); raw.add(h.to == null ? from : h.to);
            } else if (raw.size() == 1) {
                fr.add(Float.valueOf(1f)); raw.add(raw.get(0));
            }
            int n = raw.size();
            he.fr = new float[n];
            for (int i = 0; i < n; i++) he.fr[i] = fr.get(i).floatValue();
            if (he.path) {
                he.nodes = new PathNodes[n];
                boolean morphable = true;
                for (int i = 0; i < n; i++) {
                    String d = raw.get(i);
                    if (d != null && d.startsWith("@")) d = resolveString(d);
                    he.nodes[i] = parseNodes(d);
                    if (he.nodes[i] == null) { morphable = false; continue; }
                    if (i > 0 && he.nodes[0] != null && !canMorph(he.nodes[0], he.nodes[i])) morphable = false;
                }
                if (!morphable) {
                    // different structure (or an unparsable path): no blend, so step through the
                    // keyframes' own paths instead of returning null and losing the animation
                    he.nodes = null;
                    he.stepPaths = new android.graphics.Path[n];
                    boolean any = false;
                    for (int i = 0; i < n; i++) {
                        String d = raw.get(i);
                        if (d != null && d.startsWith("@")) d = resolveString(d);
                        try {
                            he.stepPaths[i] = androidx.core.graphics.PathParser.createPathFromPathData(d);
                        } catch (Throwable ignored) {
                            he.stepPaths[i] = null;
                        }
                        if (he.stepPaths[i] != null) any = true;
                    }
                    if (!any) return null;
                }
            } else if (he.color) {
                he.c = new int[n];
                for (int i = 0; i < n; i++) he.c[i] = vecColor(ctx, raw.get(i), Color.TRANSPARENT);
            } else {
                he.f = new float[n];
                for (int i = 0; i < n; i++) he.f[i] = vecNum(raw.get(i), animDefault(h.prop));
            }
            return he;
        } catch (Throwable t) {
            Log.w(TAG, "animation holder " + h.prop, t);
            return null;
        }
    }

    private static final Pattern PATH_TOKEN = Pattern.compile(
            "([MmLlHhVvCcSsQqTtAaZz])|([-+]?(?:\\d*\\.\\d+|\\d+\\.?)(?:[eE][-+]?\\d+)?)");

    private static int pathArgCount(char c) {
        switch (Character.toUpperCase(c)) {
            case 'M': case 'L': case 'T': return 2;
            case 'H': case 'V': return 1;
            case 'C': return 6;
            case 'S': case 'Q': return 4;
            case 'A': return 7;
            default: return 0;
        }
    }

    private static boolean isPathSep(char c) {
        return c == ' ' || c == ',' || c == '\n' || c == '\r' || c == '\t';
    }

    private static boolean isPathCommand(char c) {
        return "MmLlHhVvCcSsQqTtAaZz".indexOf(c) >= 0;
    }

    /** Reads one number at pos[0] (sign, digits, '.', exponent); NaN when there is none. */
    private static float readPathNumber(String d, int[] pos) {
        int i = pos[0], n = d.length();
        int start = i;
        if (i < n && (d.charAt(i) == '-' || d.charAt(i) == '+')) i++;
        boolean digits = false;
        while (i < n && Character.isDigit(d.charAt(i))) { i++; digits = true; }
        if (i < n && d.charAt(i) == '.') {
            i++;
            while (i < n && Character.isDigit(d.charAt(i))) { i++; digits = true; }
        }
        if (!digits) return Float.NaN;
        if (i < n && (d.charAt(i) == 'e' || d.charAt(i) == 'E')) {
            int save = i;
            i++;
            if (i < n && (d.charAt(i) == '-' || d.charAt(i) == '+')) i++;
            boolean exp = false;
            while (i < n && Character.isDigit(d.charAt(i))) { i++; exp = true; }
            if (!exp) i = save;
        }
        pos[0] = i;
        try {
            return Float.parseFloat(d.substring(start, i));
        } catch (Throwable t) {
            return Float.NaN;
        }
    }

    private static PathNodes parseNodes(String d) {
        if (d == null) return null;
        java.util.ArrayList<Character> cmds = new java.util.ArrayList<Character>();
        java.util.ArrayList<float[]> args = new java.util.ArrayList<float[]>();
        int[] pos = new int[]{0};
        int n = d.length();
        char cur = 0;
        while (true) {
            while (pos[0] < n && isPathSep(d.charAt(pos[0]))) pos[0]++;
            if (pos[0] >= n) break;
            char c = d.charAt(pos[0]);
            if (isPathCommand(c)) {
                cur = c;
                pos[0]++;
                if (pathArgCount(cur) == 0) {
                    cmds.add(Character.valueOf(cur));
                    args.add(new float[0]);
                }
                continue;
            }
            int need = cur == 0 ? 0 : pathArgCount(cur);
            if (need == 0) return null;
            float[] a = new float[need];
            boolean arc = cur == 'A' || cur == 'a';
            for (int k = 0; k < need; k++) {
                while (pos[0] < n && isPathSep(d.charAt(pos[0]))) pos[0]++;
                if (arc && (k == 3 || k == 4)) {
                    // the two arc flags are single characters and may be glued to the next number
                    if (pos[0] >= n) return null;
                    char f = d.charAt(pos[0]);
                    if (f != '0' && f != '1') return null;
                    a[k] = f == '1' ? 1f : 0f;
                    pos[0]++;
                } else {
                    float v = readPathNumber(d, pos);
                    if (Float.isNaN(v)) return null;
                    a[k] = v;
                }
            }
            cmds.add(Character.valueOf(cur));
            args.add(a);
            if (cur == 'M') cur = 'L'; else if (cur == 'm') cur = 'l';
        }
        if (cmds.isEmpty()) return null;
        PathNodes out = new PathNodes();
        out.cmds = new char[cmds.size()];
        out.args = new float[cmds.size()][];
        for (int i = 0; i < out.cmds.length; i++) { out.cmds[i] = cmds.get(i).charValue(); out.args[i] = args.get(i); }
        return out;
    }

    private static boolean canMorph(PathNodes a, PathNodes b) {
        if (a == null || b == null || a.cmds.length != b.cmds.length) return false;
        for (int i = 0; i < a.cmds.length; i++) {
            // 'M' vs 'm' (or 'A' vs 'a') is the same geometry, only absolute vs relative: morphing
            // between them is fine because the first path's letters are kept for the whole blend.
            if (Character.toUpperCase(a.cmds[i]) != Character.toUpperCase(b.cmds[i])
                    || a.args[i].length != b.args[i].length) return false;
        }
        return true;
    }

    private static PathNodes lerpNodes(PathNodes a, PathNodes b, float t) {
        PathNodes out = new PathNodes();
        out.cmds = a.cmds;
        out.args = new float[a.cmds.length][];
        for (int i = 0; i < a.cmds.length; i++) {
            float[] x = new float[a.args[i].length];
            for (int k = 0; k < x.length; k++) x[k] = a.args[i][k] + (b.args[i][k] - a.args[i][k]) * t;
            out.args[i] = x;
        }
        return out;
    }

    private static String nodesToString(PathNodes n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n.cmds.length; i++) {
            sb.append(n.cmds[i]);
            boolean arc = n.cmds[i] == 'A' || n.cmds[i] == 'a';
            for (int k = 0; k < n.args[i].length; k++) {
                if (k > 0) sb.append(',');
                // arc flags must be a plain 0 / 1 (not 1.0) or PathParser reads them wrong
                if (arc && (k == 3 || k == 4)) sb.append(n.args[i][k] >= 0.5f ? 1 : 0);
                else sb.append(n.args[i][k]);
            }
        }
        return sb.toString();
    }

    /** Like inflateDrawableXml but never cached: animated vectors are per-ImageView. */
    private static Drawable inflateDrawableXmlFresh(Context ctx, File file) {
        try {
            org.xmlpull.v1.XmlPullParserFactory factory = org.xmlpull.v1.XmlPullParserFactory.newInstance();
            factory.setNamespaceAware(true);
            org.xmlpull.v1.XmlPullParser parser = factory.newPullParser();
            java.io.FileReader reader = new java.io.FileReader(file);
            try {
                parser.setInput(reader);
                return buildDrawable(ctx, parser);
            } finally {
                try { reader.close(); } catch (Throwable ignored) {}
            }
        } catch (Throwable t) {
            Log.w(TAG, "fresh xml drawable failed: " + file, t);
            return null;
        }
    }

    // ------------------------------------------------------------------ Material Components (M2) palette

    private static final Map<String, Integer> M2_LIGHT = new HashMap<String, Integer>();
    private static final Map<String, Integer> M2_DARK = new HashMap<String, Integer>();

    private static void m2(String key, int light, int dark) {
        M2_LIGHT.put(key, Integer.valueOf(0xFF000000 | light));
        M2_DARK.put(key, Integer.valueOf(0xFF000000 | dark));
    }

    static {
        m2("colorprimary", 0x6200EE, 0xBB86FC);       m2("coloronprimary", 0xFFFFFF, 0x000000);
        m2("colorprimaryvariant", 0x3700B3, 0x3700B3);
        m2("colorsecondary", 0x03DAC6, 0x03DAC6);     m2("coloronsecondary", 0x000000, 0x000000);
        m2("colorsurface", 0xFFFFFF, 0x121212);       m2("coloronsurface", 0x000000, 0xFFFFFF);
        m2("colorbackground", 0xFFFFFF, 0x121212);    m2("coloronbackground", 0x000000, 0xFFFFFF);
        m2("colorerror", 0xB00020, 0xCF6679);         m2("coloronerror", 0xFFFFFF, 0x000000);
    }

    /**
     * Colour for a Material Components (M2, "Widget.MaterialComponents.*") style: the project theme
     * first, otherwise the M2 baseline palette (light / dark) - NOT the Material 3 one.
     */
    public static int resolveThemeColorM2(String attrName, int fallback) {
        String name = normStyleKey(attrName == null ? "" : attrName);
        try {
            String v = getThemeItem(name);
            if (v != null) {
                int c = resolveColor(v, Integer.MIN_VALUE);
                if (c != Integer.MIN_VALUE) return c;
            }
        } catch (Throwable ignored) {}
        Integer b = (nightMode ? M2_DARK : M2_LIGHT).get(name.toLowerCase(Locale.US));
        return b != null ? b.intValue() : fallback;
    }

    // ------------------------------------------------------------------ preview switches (night / animation)

    private static volatile boolean nightMode = false;
    private static volatile boolean animationEnabled = false;

    /** Canvas "Dark theme preview": @color/ and ?attr/ resolve against values-night + the dark palette. */
    public static void setNightMode(boolean on) {
        if (nightMode == on) return;
        nightMode = on;
        synchronized (drawableCache) { drawableCache.clear(); drawableStamp.clear(); } // colours are baked in
    }

    public static boolean isNightMode() { return nightMode; }

    /** Canvas "Animate preview": animated-vector (and Lottie, see DesignTimeValues) really play. */
    public static void setAnimationEnabled(boolean on) { animationEnabled = on; }

    public static boolean isAnimationEnabled() { return animationEnabled; }

    private static Drawable buildVectorFallback(Context ctx, org.xmlpull.v1.XmlPullParser p) throws Exception {
        int color = Color.TRANSPARENT;
        String tint = attr(p, "tint");
        if (tint != null) color = resolveColor(tint, Color.TRANSPARENT);
        int depth = p.getDepth();
        int ev = p.next();
        while (!(ev == org.xmlpull.v1.XmlPullParser.END_TAG && p.getDepth() == depth)) {
            if (ev == org.xmlpull.v1.XmlPullParser.END_DOCUMENT) break;
            if (ev == org.xmlpull.v1.XmlPullParser.START_TAG && "path".equals(localName(p))) {
                String fill = attr(p, "fillColor");
                if (fill != null && !"@null".equals(fill)) {
                    color = resolveColor(fill, color);
                    break;
                }
            }
            ev = p.next();
        }
        if (color == Color.TRANSPARENT) return null;
        Log.d(TAG, "vector drawable → flat colour (needs a real resource id)");
        return new ColorDrawable(color);
    }

    /** Skips the subtree of the current START_TAG. */
    private static void skip(org.xmlpull.v1.XmlPullParser p, int targetDepth) throws Exception {
        int ev = p.getEventType();
        while (!(ev == org.xmlpull.v1.XmlPullParser.END_TAG && p.getDepth() < targetDepth)) {
            if (ev == org.xmlpull.v1.XmlPullParser.END_DOCUMENT) return;
            ev = p.next();
        }
    }

    /** Drawable for an editor attribute value, or null when nothing matches. */
    public static Drawable resolveDrawableOrNull(Context ctx, String token) {
        if (ctx == null || token == null) return null;
        String v = token.trim();
        if (v.length() == 0) return null;
        Drawable d = resolveDrawable(ctx, v);
        // resolveDrawable never returns null (white fallback); report a real miss instead
        return (d instanceof ColorDrawable && !(d instanceof VectorXmlDrawable)) ? null : d;
    }

    // -------------------------------------------------------------------------
    // Persist custom color
    // -------------------------------------------------------------------------

    public static boolean saveProjectColor(String name, int argb) {
        if (name == null || name.trim().length() == 0) return false;
        name = name.trim().replaceAll("[^A-Za-z0-9_]", "_");
        File f = getColorsXml();
        if (f == null) return false;
        try {
            File parent = f.getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();
            String hex = String.format("#%08X", argb);
            String existing = f.isFile() ? readFile(f) : null;
            if (existing == null || existing.length() == 0) {
                existing = "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<resources>\n</resources>\n";
            }
            Pattern one = Pattern.compile(
                    "<color\\s+name\\s*=\\s*\"" + Pattern.quote(name) + "\"\\s*>[^<]*</color>",
                    Pattern.CASE_INSENSITIVE);
            String tag = "<color name=\"" + name + "\">" + hex + "</color>";
            String updated;
            if (one.matcher(existing).find()) {
                updated = one.matcher(existing).replaceFirst(Matcher.quoteReplacement(tag));
            } else {
                int idx = existing.lastIndexOf("</resources>");
                if (idx < 0) {
                    updated = existing + "\n" + tag + "\n";
                } else {
                    updated = existing.substring(0, idx) + "    " + tag + "\n" + existing.substring(idx);
                }
            }
            FileOutputStream fos = new FileOutputStream(f);
            fos.write(updated.getBytes("UTF-8"));
            fos.close();
            colorCache.put(name, Integer.valueOf(argb));
            colorCacheTime = f.lastModified();
            Log.d(TAG, "saved color " + name + "=" + hex);
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "save color failed", t);
            return false;
        }
    }

    // -------------------------------------------------------------------------
    // IO
    // -------------------------------------------------------------------------

    private static String readFile(File file) {
        BufferedReader br = null;
        try {
            br = new BufferedReader(new InputStreamReader(new FileInputStream(file), "UTF-8"));
            StringBuilder sb = new StringBuilder();
            char[] buf = new char[4096];
            int n;
            while ((n = br.read(buf)) >= 0) {
                sb.append(buf, 0, n);
            }
            return sb.toString();
        } catch (Throwable t) {
            Log.w(TAG, "read fail " + file, t);
            return null;
        } finally {
            if (br != null) try { br.close(); } catch (Throwable ignored) {}
        }
    }
}
