package com.nexusteam.blacklogics.sdk.layouteditor;

import android.graphics.Color;

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Hex colour  ->  Material theme attribute reference (?attr/colorPrimary ...).
 *
 * <p>Kyun: Material Manager me "Color attributes" toggle ON karte hi generated layout XML me
 * hardcoded "#FF6750A4" ki jagah "?attr/colorPrimary" jata hai, to light / dark / DayNight
 * apne aap kaam karta hai — user ko do baar colour set karne ki zarurat nahi.</p>
 *
 * <p>Do kaam karta hai:</p>
 * <ul>
 *   <li>{@link #xmlColor(String, String, int)} — XML generator (hj) ke liye: ek ARGB int aur
 *       attribute ka naam leke ya ?attr/… ya #hex deta hai.</li>
 *   <li>{@link #projectColors(String)} — colour picker (hl) ke MATERIAL tab ke liye: project ke
 *       resource path (.blacklogics/data/&lt;sc_id&gt;/files/resource/**) ki colors.xml se saare
 *       colour + Material palette roles, dono name + reference ke saath.</li>
 * </ul>
 *
 * <p>Java 7 only.</p>
 */
public final class MaterialColorAttrs {

    /** .blacklogics/data/<sc_id> — legacy constant, kept for older callers. */
    private static final String BASE = "/storage/emulated/0/.blacklogics/data/";

    /**
     * Project data roots. The screenshot of the device shows the resource tree under
     * {@code .../data/<sc_id>/files/resource}, so we look in every root a Sketchware-lineage
     * build uses instead of guessing one.
     */
    private static String[] dataRoots() {
        String sd;
        try {
            sd = android.os.Environment.getExternalStorageDirectory().getAbsolutePath();
        } catch (Throwable t) {
            sd = "/storage/emulated/0";
        }
        return new String[]{
                sd + "/.blacklogics/data/",
                sd + "/.sketchware/data/",
                sd + "/.BlackLogics/data/",
                sd + "/.Sketchware/data/"
        };
    }

    /** Material 3 roles jo theme me hamesha hote hain — picker inhe ?attr/ ke saath dikhata hai. */
    public static final String[] ROLE_ORDER = {
            "colorPrimary", "colorOnPrimary", "colorPrimaryContainer", "colorOnPrimaryContainer",
            "colorSecondary", "colorOnSecondary", "colorSecondaryContainer", "colorOnSecondaryContainer",
            "colorTertiary", "colorOnTertiary", "colorTertiaryContainer", "colorOnTertiaryContainer",
            "colorError", "colorOnError", "colorErrorContainer", "colorOnErrorContainer",
            "colorBackground", "colorOnBackground",
            "colorSurface", "colorOnSurface", "colorSurfaceVariant", "colorOnSurfaceVariant",
            "colorOutline", "colorOutlineVariant",
            "colorInverseSurface", "colorInverseOnSurface", "colorInversePrimary",
            "colorPrimaryDark", "colorAccent", "colorControlHighlight", "colorControlNormal"
    };

    /** Ek picker entry: display name, ARGB, aur woh reference jo XML me jayega. */
    public static final class Entry {
        public final String name;      // "colorPrimary" / "my_brand_red"
        public final int argb;
        public final String reference; // "?attr/colorPrimary" / "@color/my_brand_red"
        public final boolean themeRole; // true = ?attr/, false = @color/

        public Entry(String name, int argb, String reference, boolean themeRole) {
            this.name = name;
            this.argb = argb;
            this.reference = reference;
            this.themeRole = themeRole;
        }
    }

    private MaterialColorAttrs() {
    }

    // ------------------------------------------------------------------ config

    /** Toggle project ke Material theme se padha jata hai (har call pe file read na ho — cache). */
    private static String cacheScId = null;
    private static boolean cacheEnabled = false;
    private static Map<String, Integer> cacheRoles = null;
    /** material3 | material2 — M2 themes me M3-only attrs hote hi nahi, unhe map karna padta hai. */
    private static String cacheFamily = "material3";
    /**
     * Material Manager ke toggle ka turant asar. File save hone ka intezaar nahi —
     * toggle dabate hi generator isi value se chalega. null = file se padho.
     */
    private static Boolean enabledOverride = null;
    private static long cacheStamp = 0L;
    private static final long CACHE_MS = 1500L;

    private static void ensure(String scId) {
        String sc = scId == null ? "" : scId.trim();
        long now = System.currentTimeMillis();
        if (cacheRoles != null && sc.equals(cacheScId) && (now - cacheStamp) < CACHE_MS) return;
        cacheScId = sc;
        cacheStamp = now;
        cacheEnabled = false;
        cacheRoles = new LinkedHashMap<String, Integer>();
        cacheFamily = "material3";
        if (sc.length() == 0) return;
        try {
            MaterialThemeConfig cfg = MaterialThemeConfig.load(sc);
            if (cfg == null) return;
            cacheEnabled = cfg.isColorAttrs();
            if ("material2".equalsIgnoreCase(cfg.getFamily())) cacheFamily = "material2";
            if (enabledOverride != null) cacheEnabled = enabledOverride.booleanValue();
            android.util.Log.d("MaterialColorAttrs", "sc=" + sc + " colorAttrs=" + cacheEnabled
                    + " family=" + cacheFamily + " roles=" + (cacheRoles == null ? 0 : cacheRoles.size()));
            Map<String, String> colors = cfg.getColors();
            if (colors != null) {
                for (Map.Entry<String, String> e : colors.entrySet()) {
                    if (e.getKey() == null || e.getValue() == null) continue;
                    Integer c = parseColor(e.getValue());
                    if (c != null) cacheRoles.put(e.getKey(), c);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    /** true: is project ke liye XML me colour attributes likhe jayenge. */
    public static boolean isEnabled(String scId) {
        ensure(scId);
        return cacheEnabled;
    }

    /** Toggle badalne ke baad cache clear karne ke liye. */
    public static void invalidate() {
        cacheRoles = null;
        cacheScId = null;
        cacheStamp = 0L;
    }

    /**
     * Material Manager toggle ka turant asar (file save ka wait nahi).
     * null bhejo to wapas file se padha jayega.
     */
    public static void setEnabledOverride(Boolean value) {
        enabledOverride = value;
        invalidate();
    }

    // ------------------------------------------------------------------ XML value

    /**
     * XML generator ke liye colour value.
     *
     * @param scId     project id (toggle padhne ke liye)
     * @param attrName "android:textColor" / "app:backgroundTint" / "background" ...
     * @param argb     bean me stored colour
     * @return "?attr/colorOnSurface" (toggle on) ya "#RRGGBB"
     */
    public static String xmlColor(String scId, String attrName, int argb) {
        String hex = String.format("#%06X", Integer.valueOf(argb & 0xFFFFFF));
        try {
            ensure(scId);
            if (!cacheEnabled) return hex;
            if (argb == 0) return hex;                 // transparent: as-is
            String role = roleFor(attrName, argb);
            if (role == null) return hex;
            return "?attr/" + safeRole(role);
        } catch (Throwable ignored) {
            return hex;
        }
    }

    /**
     * Kis role me jayega. Order:
     *   1) palette me exact match (user ne colorPrimary hi chuna tha) — wahi role
     *   2) attribute ka semantic role (textColor -> colorOnSurface, background -> colorSurface ...)
     *   3) palette me nearest colour
     */
    public static String roleFor(String attrName, int argb) {
        if (cacheRoles == null || cacheRoles.isEmpty()) return semanticRole(attrName);

        int rgb = argb & 0xFFFFFF;
        // 1) exact match (alpha ignore: theme roles opaque hote hain)
        for (Map.Entry<String, Integer> e : cacheRoles.entrySet()) {
            if ((e.getValue().intValue() & 0xFFFFFF) == rgb) return e.getKey();
        }
        // 2) attribute ka apna semantic role
        String semantic = semanticRole(attrName);
        if (semantic != null) return semantic;
        // 3) nearest palette colour
        String best = null;
        int bestD = Integer.MAX_VALUE;
        for (Map.Entry<String, Integer> e : cacheRoles.entrySet()) {
            int d = distance(rgb, e.getValue().intValue() & 0xFFFFFF);
            if (d < bestD) {
                bestD = d;
                best = e.getKey();
            }
        }
        return best;
    }

    /** Attribute ke naam se uska natural Material role. */
    public static String semanticRole(String attrName) {
        if (attrName == null) return null;
        String n = attrName.toLowerCase(java.util.Locale.US);
        int colon = n.indexOf(':');
        if (colon >= 0) n = n.substring(colon + 1);

        if (n.equals("textcolor") || n.equals("titletextcolor") || n.equals("itemtextcolor")
                || n.equals("tabtextcolor") || n.equals("tabselectedtextcolor")) {
            return "colorOnSurface";
        }
        if (n.equals("textcolorhint") || n.equals("hinttextcolor")) return "colorOnSurfaceVariant";
        if (n.equals("background") || n.equals("cardbackgroundcolor") || n.equals("surfacecolor")) {
            return "colorSurface";
        }
        if (n.equals("backgroundtint") || n.equals("buttonint") || n.equals("buttontint")
                || n.equals("tint") || n.equals("iconint") || n.equals("icontint")
                || n.equals("thumbtint") || n.equals("tracktint") || n.equals("indicatorcolor")
                || n.equals("trackcolor") || n.equals("tabindicatorcolor")
                || n.equals("itemicontint") || n.equals("navigationicontint")) {
            return "colorPrimary";
        }
        if (n.equals("chipbackgroundcolor")) return "colorSecondaryContainer";
        if (n.equals("chipstrokecolor") || n.equals("strokecolor") || n.equals("boxstrokecolor")) {
            return "colorOutline";
        }
        if (n.equals("ripplecolor") || n.equals("halocolor")) return "colorPrimaryContainer";
        if (n.equals("errorcolor") || n.equals("errortextcolor")) return "colorError";
        return null;
    }

    private static int distance(int a, int b) {
        int dr = Color.red(a) - Color.red(b);
        int dg = Color.green(a) - Color.green(b);
        int db = Color.blue(a) - Color.blue(b);
        return dr * dr + dg * dg + db * db;
    }

    // ------------------------------------------------------------------ family guard

    /** MaterialComponents (M2) themes me sirf ye colour attrs hote hain — M3-only naam wahan nahi chalte. */
    private static final java.util.HashSet<String> M2_SAFE = new java.util.HashSet<String>(
            java.util.Arrays.asList(
                    "colorPrimary", "colorPrimaryVariant", "colorOnPrimary",
                    "colorSecondary", "colorSecondaryVariant", "colorOnSecondary",
                    "colorSurface", "colorOnSurface",
                    "colorError", "colorOnError",
                    "colorBackground", "colorOnBackground",
                    "colorAccent", "colorControlHighlight", "colorControlNormal"));

    /**
     * M3 role ko theme family ke hisaab se safe banao.
     * material2 project me "?attr/colorSurfaceVariant" likhne se aapt fail hota, isliye
     * usse M2 ke equivalent (colorSurface / colorOnSurface ...) me badal dete hain.
     */
    public static String safeRole(String role) {
        if (role == null) return null;
        if (!"material2".equals(cacheFamily)) return role;
        if (M2_SAFE.contains(role)) return role;
        if ("colorSurfaceVariant".equals(role) || "colorInverseSurface".equals(role)) {
            return "colorSurface";
        }
        if ("colorOnSurfaceVariant".equals(role) || "colorOutline".equals(role)
                || "colorOutlineVariant".equals(role) || "colorInverseOnSurface".equals(role)) {
            return "colorOnSurface";
        }
        if ("colorPrimaryDark".equals(role)) return "colorPrimaryVariant";
        if ("colorInversePrimary".equals(role)) return "colorPrimary";
        if ("colorPrimaryContainer".equals(role) || "colorOnPrimaryContainer".equals(role)) {
            return role.startsWith("colorOn") ? "colorOnPrimary" : "colorPrimary";
        }
        if ("colorSecondaryContainer".equals(role) || "colorOnSecondaryContainer".equals(role)
                || role.startsWith("colorTertiary") || role.startsWith("colorOnTertiary")) {
            return role.startsWith("colorOn") ? "colorOnSecondary" : "colorSecondary";
        }
        if ("colorErrorContainer".equals(role) || "colorOnErrorContainer".equals(role)) {
            return role.startsWith("colorOn") ? "colorOnError" : "colorError";
        }
        return "colorOnSurface";
    }

    // ------------------------------------------------------------------ picker data

    /**
     * Colour picker ke MATERIAL tab ka data: pehle theme roles (?attr/colorPrimary ...),
     * phir project ke resource path (.blacklogics/data/&lt;sc_id&gt;/files/resource) se colors.xml
     * ke apne colour (@color/name). Duplicate colour ek hi baar.
     */
    public static List<Entry> projectColors(String scId) {
        List<Entry> out = new ArrayList<Entry>();
        ensure(scId);
        try {
            Map<String, Integer> roles = cacheRoles == null
                    ? new LinkedHashMap<String, Integer>() : cacheRoles;
            // 1) Material roles, fixed order
            for (int i = 0; i < ROLE_ORDER.length; i++) {
                String role = ROLE_ORDER[i];
                Integer v = roles.get(role);
                if (v == null) continue;
                String ref = safeRole(role);
                if (indexOfEntry(out, ref) >= 0) continue;   // M2 me do roles ek hi attr ban jate hain
                out.add(new Entry(role, v.intValue(), "?attr/" + ref, true));
            }
            // palette me koi extra role (user ka custom name) bhi
            for (Map.Entry<String, Integer> e : roles.entrySet()) {
                if (indexOfRole(e.getKey()) >= 0) continue;
                String ref = safeRole(e.getKey());
                if (indexOfEntry(out, ref) >= 0) continue;
                out.add(new Entry(e.getKey(), e.getValue().intValue(),
                        "?attr/" + ref, true));
            }
            // 2) project colors.xml
            Map<String, Integer> project = scanProjectColors(scId);
            for (Map.Entry<String, Integer> e : project.entrySet()) {
                out.add(new Entry(e.getKey(), e.getValue().intValue(),
                        "@color/" + e.getKey(), false));
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    private static int indexOfRole(String name) {
        if (name == null) return -1;
        for (int i = 0; i < ROLE_ORDER.length; i++) {
            if (ROLE_ORDER[i].equals(name)) return i;
        }
        return -1;
    }

    /** List me wahi reference pehle se hai? (M2 me kai roles ek hi attr me collapse ho jate hain.) */
    private static int indexOfEntry(List<Entry> list, String reference) {
        if (list == null || reference == null) return -1;
        for (int i = 0; i < list.size(); i++) {
            Entry e = list.get(i);
            if (e != null && reference.equals(e.reference)) return i;
        }
        return -1;
    }

    /**
     * Reads every {@code <color name="x">} from {@code <data>/<sc_id>/files/resource}.
     *
     * <p>Qualified folders ({@code values-night}, {@code values-v21}, {@code values-hi} ...) are
     * read first and the plain {@code values/} + {@code color/} folders win, because the guide
     * lists the light-theme colour: the {@code ?attr/...} reference is what switches to the dark
     * value at runtime.</p>
     */
    public static Map<String, Integer> scanProjectColors(String scId) {
        Map<String, Integer> out = new LinkedHashMap<String, Integer>();
        if (scId == null || scId.trim().length() == 0) return out;
        String sc = scId.trim();
        try {
            String[] roots = dataRoots();
            for (int r = 0; r < roots.length; r++) {
                File res = new File(roots[r] + sc + File.separator + "files" + File.separator + "resource");
                if (!res.isDirectory()) continue;
                List<File> files = new ArrayList<File>();
                collect(res, files, 0);
                // pass 1: qualified folders — only names that are not there yet
                for (int i = 0; i < files.size(); i++) {
                    if (isQualified(files.get(i))) readColors(files.get(i), out, false);
                }
                // pass 2: plain values/ + color/ — these override
                for (int i = 0; i < files.size(); i++) {
                    if (!isQualified(files.get(i))) readColors(files.get(i), out, true);
                }
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    /** true for {@code values-night}, {@code values-v21}, {@code values-hi}, {@code drawable-v21} ... */
    private static boolean isQualified(File f) {
        try {
            File parent = f == null ? null : f.getParentFile();
            if (parent == null || parent.getName() == null) return false;
            return parent.getName().indexOf('-') >= 0;
        } catch (Throwable t) {
            return false;
        }
    }

    private static void collect(File dir, List<File> out, int depth) {
        if (dir == null || depth > 4 || out.size() > 200) return;
        File[] list;
        try {
            list = dir.listFiles();
        } catch (Throwable t) {
            return;
        }
        if (list == null) return;
        for (int i = 0; i < list.length; i++) {
            File f = list[i];
            if (f == null) continue;
            if (f.isDirectory()) {
                collect(f, out, depth + 1);
            } else if (f.getName() != null && f.getName().toLowerCase(java.util.Locale.US).endsWith(".xml")) {
                out.add(f);
            }
        }
    }

    private static final java.util.regex.Pattern COLOR_TAG = java.util.regex.Pattern.compile(
            "<color\\s+name\\s*=\\s*\"([^\"]+)\"\\s*>\\s*([^<]+?)\\s*</color>");

    private static void readColors(File file, Map<String, Integer> out, boolean override) {
        try {
            String text = new String(java.nio.file.Files.readAllBytes(file.toPath()),
                    java.nio.charset.StandardCharsets.UTF_8);
            java.util.regex.Matcher m = COLOR_TAG.matcher(text);
            while (m.find()) {
                String name = m.group(1);
                Integer c = parseColor(m.group(2));
                if (name != null && c != null && (override || !out.containsKey(name))) {
                    out.put(name, c);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    // ------------------------------------------------------------------ helpers

    /** #RGB / #RRGGBB / #AARRGGBB / @color/x -> ARGB, ya null. */
    public static Integer parseColor(String value) {
        if (value == null) return null;
        String v = value.trim();
        if (v.length() == 0) return null;
        if (v.startsWith("@color/")) {
            // doosri file ka reference: caller ke paas cache nahi — skip
            return null;
        }
        if (!v.startsWith("#")) v = "#" + v;
        try {
            int c = Color.parseColor(v);
            return Integer.valueOf(c);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Reference ya hex se ARGB (canvas preview ke liye). */
    public static int resolve(String value, int fallback) {
        Integer c = parseColor(value);
        return c == null ? fallback : c.intValue();
    }
}
