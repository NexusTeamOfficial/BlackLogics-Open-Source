package com.nexusteam.blacklogics.manager;

import android.content.Context;
import android.content.SharedPreferences;

import com.nexusteam.internal.fe;
import com.nexusteam.internal.kk;
import com.nexusteam.internal.ko;
import com.nexusteam.internal.kr;
import com.nexusteam.internal.mc;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

/**
 * BlackLogics project backup (.blb). The core layout is identical to a Sketchware .swb, so a .swb
 * can be restored here and a .blb opens in Sketchware (extra folder is ignored there):
 *
 *   project                      encrypted project file (mysc/list/[id]/project)
 *   data/                        .blacklogics/data/[id]
 *   resources/images|sounds|fonts|icons/   .blacklogics/resources/[type]/[id]
 *   blacklogics/                 BlackLogics-only extras (absent in a .swb)
 *       info.json                  backup date
 *       mysc/                      .blacklogics/mysc/[id]  (generated project, config.enc ...)
 *       bak/                       .blacklogics/bak/[id]
 *       list/                      rest of mysc/list/[id] (everything except "project")
 *       prefs/P13.json ...         per-project SharedPreferences (P13 P14 P17 P18 D01-D04)
 *
 * Pure Java 7, no UI. Call from a background thread (jq task).
 */
public final class BlbBackup {

    public static final String EXTENSION = "blb";
    public static final String EXTENSION_SWB = "swb";

    private static final String ENTRY_PROJECT = "project";
    private static final String ENTRY_INFO = "blacklogics/info.json";
    private static final Charset UTF8 = Charset.forName("UTF-8");

    /** Per-project SharedPreferences names are PREFIX + scId (see fe.a(ctx, id) / mc.a(ctx, id)). */
    private static final String[] PREFS = {"P13", "P14", "P17", "P18", "D01", "D02", "D03", "D04"};

    private static final String ROOT_LIST = "blacklogics/list";
    private static final String ROOT_PREFS = "blacklogics/prefs";
    /** Everything except the project file itself, which is the single "project" entry. */
    private static final String[] ROOTS = {
            "data", "resources/images", "resources/sounds", "resources/fonts", "resources/icons",
            "blacklogics/mysc", "blacklogics/bak", ROOT_LIST
    };

    private BlbBackup() {
    }

    // ------------------------------------------------------------------ public types

    public interface Progress {
        /** Called from the worker thread with a short status line. */
        void onStep(String message);

        boolean isCancelled();
    }

    public static class Info {
        public String scId = "";
        public String projectName = "";
        public String appName = "";
        public String packageName = "";
        public String versionName = "";
        public String versionCode = "";
        public long createdAt;
        public long fileSize;
    }

    // ------------------------------------------------------------------ locations

    /** Visible folder (like blacklogics/signed_apk), so the user can copy / share backups. */
    public static File backupDir() {
        return new File("/storage/emulated/0/blacklogics/backups");
    }

    /** Newest first. Never returns null. */
    public static File[] listBackups() {
        File[] all = backupDir().listFiles();
        if (all == null) return new File[0];
        List<File> out = new ArrayList<File>();
        for (File f : all) {
            String n = f.getName().toLowerCase(Locale.ROOT);
            if (f.isFile() && (n.endsWith("." + EXTENSION) || n.endsWith("." + EXTENSION_SWB))) out.add(f);
        }
        Collections.sort(out, new Comparator<File>() {
            @Override
            public int compare(File a, File b) {
                long x = a.lastModified();
                long y = b.lastModified();
                return x == y ? 0 : (x > y ? -1 : 1);
            }
        });
        return out.toArray(new File[out.size()]);
    }

    private static File sectionDir(String root, String scId) {
        if ("data".equals(root)) return new File(fe.d(scId));
        if ("resources/images".equals(root)) return new File(fe.r(), scId);
        if ("resources/sounds".equals(root)) return new File(fe.s(), scId);
        if ("resources/fonts".equals(root)) return new File(fe.t(), scId);
        if ("resources/icons".equals(root)) return new File(fe.q(), scId);
        if ("blacklogics/mysc".equals(root)) return new File(fe.a(scId));
        if ("blacklogics/bak".equals(root)) return new File(fe.e(scId));
        if (ROOT_LIST.equals(root)) return new File(fe.b(scId));
        return null;
    }

    // ------------------------------------------------------------------ backup

    public static File createBackup(Context ctx, String scId, Progress p) throws IOException {
        HashMap<String, Object> meta = mc.a(scId);
        if (meta == null) throw new IOException("Project data not found (" + scId + ")");

        File dir = backupDir();
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("Cannot create " + dir.getAbsolutePath());
        }

        String title = kr.c(meta, "my_ws_name");
        if (title.length() == 0) title = kr.c(meta, "my_app_name");
        // same naming idea as Sketchware: Name_v1_0__com_pkg_name__code__2026-07-23T220317.swb
        String stamp = new SimpleDateFormat("yyyy-MM-dd'T'HHmmss", Locale.US).format(new Date());
        String name = safeName(title) + "_v" + safeName(kr.c(meta, "sc_ver_name")).replace('.', '_') + "__"
                + safeName(kr.c(meta, "my_sc_pkg_name")).replace('.', '_') + "__" + safeName(kr.c(meta, "sc_ver_code"))
                + "__" + stamp + "." + EXTENSION;
        File out = new File(dir, name);
        File tmp = new File(dir, name + ".tmp");

        ZipOutputStream zos = null;
        boolean ok = false;
        try {
            zos = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(tmp)));

            // the encrypted project file, byte for byte as the app stores it
            File projectFile = new File(fe.b(scId), "project");
            byte[] projectBytes = new kk().f(projectFile.getAbsolutePath());
            if (projectBytes == null) throw new IOException("Project file not found (" + scId + ")");
            putBytes(zos, ENTRY_PROJECT, projectBytes);

            JSONObject info = new JSONObject();
            try {
                info.put("created", System.currentTimeMillis());
            } catch (JSONException e) {
                throw new IOException(e.getMessage());
            }
            putBytes(zos, ENTRY_INFO, info.toString().getBytes(UTF8));

            byte[] buf = new byte[16 * 1024];
            int total = ROOTS.length + 1;
            for (int i = 0; i < ROOTS.length; i++) {
                step(p, "Backing up " + shortName(ROOTS[i]) + " (" + (i + 1) + "/" + total + ")");
                File base = sectionDir(ROOTS[i], scId);
                if (base != null && base.exists()) {
                    addTree(zos, base, ROOTS[i], "", p, buf);
                }
            }

            step(p, "Backing up settings (" + total + "/" + total + ")");
            for (String prefix : PREFS) {
                SharedPreferences sp = ctx.getSharedPreferences(prefix + "_" + scId, 0);
                Map<String, ?> all = sp.getAll();
                if (all == null || all.isEmpty()) continue;
                putBytes(zos, ROOT_PREFS + "/" + prefix + ".json", prefsToJson(all).getBytes(UTF8));
            }

            zos.close();
            zos = null;
            if (out.exists()) out.delete();
            if (!tmp.renameTo(out)) throw new IOException("Cannot write " + out.getAbsolutePath());
            ok = true;
            return out;
        } finally {
            closeQuietly(zos);
            if (!ok) tmp.delete();
        }
    }

    private static void addTree(ZipOutputStream zos, File base, String root, String rel,
                                Progress p, byte[] buf) throws IOException {
        if (ROOT_LIST.equals(root) && rel.equals("project")) return;   // already stored as the "project" entry
        File cur = rel.length() == 0 ? base : new File(base, rel);
        if (!cur.exists()) return;
        if (p != null && p.isCancelled()) throw new IOException("Cancelled");

        String entry = rel.length() == 0 ? root : root + "/" + rel;
        if (cur.isDirectory()) {
            // generated build output is rebuilt by the app, no need to carry it around
            if (rel.equals("build") || rel.equals("app/build") || rel.equals(".gradle")) return;
            zos.putNextEntry(new ZipEntry(entry + "/"));
            zos.closeEntry();
            File[] kids = cur.listFiles();
            if (kids == null) return;
            Arrays.sort(kids, new Comparator<File>() {
                @Override
                public int compare(File a, File b) {
                    return a.getName().compareTo(b.getName());
                }
            });
            for (File k : kids) {
                addTree(zos, base, root, rel.length() == 0 ? k.getName() : rel + "/" + k.getName(), p, buf);
            }
        } else {
            ZipEntry ze = new ZipEntry(entry);
            ze.setTime(cur.lastModified());
            zos.putNextEntry(ze);
            InputStream in = null;
            try {
                in = new BufferedInputStream(new FileInputStream(cur));
                int n;
                while ((n = in.read(buf)) > 0) zos.write(buf, 0, n);
            } finally {
                closeQuietly(in);
            }
            zos.closeEntry();
        }
    }

    // ------------------------------------------------------------------ read header

    /** Works for a .blb and for a real Sketchware .swb: everything is read from the project file. */
    public static Info readInfo(File blb) throws IOException {
        ZipFile zf = null;
        try {
            zf = new ZipFile(blb);
            ZipEntry e = zf.getEntry(ENTRY_PROJECT);
            if (e == null) throw new IOException("Not a BlackLogics / Sketchware backup");
            kk k = new kk();
            String json = k.b(readAll(zf.getInputStream(e)));
            if (json == null) throw new IOException("Project file inside the backup is unreadable");
            HashMap<String, Object> m = ko.a(json);
            Info i = new Info();
            i.scId = m == null ? "" : kr.c(m, "sc_id");
            if (!i.scId.matches("\\d{1,12}")) throw new IOException("Backup header is damaged");
            i.projectName = kr.c(m, "my_ws_name");
            i.appName = kr.c(m, "my_app_name");
            i.packageName = kr.c(m, "my_sc_pkg_name");
            i.versionName = kr.c(m, "sc_ver_name");
            i.versionCode = kr.c(m, "sc_ver_code");
            i.createdAt = e.getTime() > 0 ? e.getTime() : blb.lastModified();
            ZipEntry ie = zf.getEntry(ENTRY_INFO);
            if (ie != null) {
                try {
                    i.createdAt = new JSONObject(new String(readAll(zf.getInputStream(ie)), UTF8))
                            .optLong("created", i.createdAt);
                } catch (JSONException ignored) {
                }
            }
            i.fileSize = blb.length();
            return i;
        } catch (java.util.zip.ZipException e) {
            throw new IOException("Not a valid backup file");
        } finally {
            if (zf != null) {
                try {
                    zf.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    // ------------------------------------------------------------------ restore

    /**
     * Restores the backup. asCopy=false puts it back under its original id (an existing project with
     * that id is deleted first), asCopy=true gives it a fresh id and keeps the existing project.
     *
     * @return the sc_id of the restored project
     */
    public static String restore(Context ctx, File blb, boolean asCopy, Progress p) throws IOException {
        Info info = readInfo(blb);
        String origId = info.scId;

        File stagingRoot = new File(fe.b(), "restore_tmp");
        File staging = new File(stagingRoot, String.valueOf(System.currentTimeMillis()));
        try {
            step(p, "Reading backup");
            extract(blb, staging, p);

            // check the project file BEFORE touching anything that exists
            kk k = new kk();
            File projectFile = new File(staging, ENTRY_PROJECT);
            if (!projectFile.isFile()) throw new IOException("Backup has no project file");
            byte[] raw = k.f(projectFile.getAbsolutePath());
            String json = raw == null ? null : k.b(raw);
            if (json == null) throw new IOException("Project file inside the backup is unreadable");
            HashMap<String, Object> meta = ko.a(json);
            if (meta == null || !origId.equals(kr.c(meta, "sc_id"))) {
                throw new IOException("Project file does not match the backup header");
            }

            // point of no return: from here on the restore always runs to the end (no cancel),
            // otherwise a cancelled "replace" could leave the old project deleted and the new one half-written
            String targetId = origId;
            if (asCopy) {
                targetId = mc.c();
            } else if (new File(fe.b(origId)).exists()) {
                note(p, "Removing old project");
                mc.a(ctx, origId);
            }

            // everything except the project file first, list/ last: the project only shows up when it is complete
            for (int i = 0; i < ROOTS.length; i++) {
                note(p, "Restoring " + shortName(ROOTS[i]));
                moveSection(new File(staging, ROOTS[i]), sectionDir(ROOTS[i], targetId));
            }

            note(p, "Restoring settings");
            for (String prefix : PREFS) {
                SharedPreferences sp = ctx.getSharedPreferences(prefix + "_" + targetId, 0);
                SharedPreferences.Editor ed = sp.edit();
                ed.clear();
                File pf = new File(staging, ROOT_PREFS + File.separator + prefix + ".json");
                if (pf.isFile()) {
                    try {
                        jsonToPrefs(new String(readAll(new FileInputStream(pf)), UTF8), ed);
                    } catch (JSONException e) {
                        // damaged settings file: project still restores with default settings
                    }
                }
                ed.commit();
            }

            note(p, "Finishing");
            if (!targetId.equals(origId)) {
                meta.put("sc_id", targetId);
                String n = kr.c(meta, "my_ws_name");
                meta.put("my_ws_name", (n.length() == 0 ? "Project" : n) + "_copy");
                byte[] enc = k.g(ko.a(meta));
                if (enc == null) throw new IOException("Cannot write project file");
                k.a(projectFile.getAbsolutePath(), enc);
            }
            // project file last: the project only shows up in the list when everything else is in place
            File listDir = new File(fe.b(targetId));
            if (!listDir.exists() && !listDir.mkdirs()) throw new IOException("Cannot create " + listDir);
            moveSection(projectFile, new File(listDir, "project"));

            if (mc.a(targetId) == null) throw new IOException("Restored project could not be loaded");

            // A restored project only has the files that were in the backup. The manifest, the
            // gradle files and the colour/theme resources are generated, so a project restored
            // from a Sketchware Pro .swb (or from an older .blb) had none of them — the first
            // build then failed or produced an app without permissions / theme.
            note(p, "Setting up project");
            runProjectSetup(ctx, targetId, mc.a(targetId));
            // Sketchware's names are fixed in the stored files too, not only in memory: the
            // project is then correct the moment it is restored, and every later backup or
            // export carries the names this app itself uses.
            normalizeLegacyLogicFiles(targetId);
            return targetId;
        } finally {
            new kk().d(staging.getAbsolutePath());
            String[] left = stagingRoot.list();
            if (left != null && left.length == 0) stagingRoot.delete();
        }
    }

    private static void extract(File blb, File dest, Progress p) throws IOException {
        if (!dest.exists() && !dest.mkdirs()) throw new IOException("Cannot create " + dest.getAbsolutePath());
        String destPath = dest.getCanonicalPath() + File.separator;
        ZipFile zf = new ZipFile(blb);
        try {
            int total = zf.size();
            int n = 0;
            byte[] buf = new byte[16 * 1024];
            Enumeration<? extends ZipEntry> en = zf.entries();
            while (en.hasMoreElements()) {
                ZipEntry e = en.nextElement();
                String name = e.getName().replace('\\', '/');
                n++;
                if (!isKnownEntry(name)) continue;

                File f = new File(dest, name);
                if (!f.getCanonicalPath().startsWith(destPath)) {
                    throw new IOException("Unsafe path in backup: " + name);
                }
                if (e.isDirectory()) {
                    f.mkdirs();
                } else {
                    File parent = f.getParentFile();
                    if (parent != null && !parent.exists()) parent.mkdirs();
                    InputStream in = null;
                    OutputStream os = null;
                    try {
                        in = zf.getInputStream(e);
                        os = new BufferedOutputStream(new FileOutputStream(f));
                        int r;
                        while ((r = in.read(buf)) > 0) os.write(buf, 0, r);
                    } finally {
                        closeQuietly(in);
                        closeQuietly(os);
                    }
                    if (e.getTime() > 0) f.setLastModified(e.getTime());
                }
                if (n % 40 == 0 && p != null) {
                    if (p.isCancelled()) throw new IOException("Cancelled");
                    p.onStep("Extracting " + n + "/" + total);
                }
            }
        } finally {
            try {
                zf.close();
            } catch (IOException ignored) {
            }
        }
    }

    private static boolean isKnownEntry(String name) {
        if (name.startsWith("/") || name.contains("../")) return false;
        if (name.equals(ENTRY_PROJECT) || name.equals(ENTRY_INFO)) return true;
        if (name.startsWith("data/") || name.startsWith("resources/") || name.startsWith("blacklogics/")) return true;
        return false;
    }

    private static void moveSection(File src, File dest) throws IOException {
        if (src == null || dest == null || !src.exists()) return;
        if (dest.exists()) new kk().d(dest.getAbsolutePath());
        File parent = dest.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();
        if (src.renameTo(dest)) return;
        copyTree(src, dest);
        new kk().d(src.getAbsolutePath());
    }

    private static void copyTree(File src, File dest) throws IOException {
        if (src.isDirectory()) {
            if (!dest.exists() && !dest.mkdirs()) throw new IOException("Cannot create " + dest);
            File[] kids = src.listFiles();
            if (kids != null) {
                for (File k : kids) copyTree(k, new File(dest, k.getName()));
            }
        } else {
            InputStream in = null;
            OutputStream os = null;
            try {
                in = new FileInputStream(src);
                os = new FileOutputStream(dest);
                byte[] buf = new byte[16 * 1024];
                int n;
                while ((n = in.read(buf)) > 0) os.write(buf, 0, n);
            } finally {
                closeQuietly(in);
                closeQuietly(os);
            }
            dest.setLastModified(src.lastModified());
        }
    }

    // ------------------------------------------------------------------ project setup

    /**
     * Runs the SAME pipeline a project goes through in MyProjectSettingActivity after saving
     * (see its {@code createOrUpdateProject} call): resources + colours, then
     * {@link com.nexusteam.blacklogics.project.CreateProjectManager} in update mode with the
     * restored values, then the resource extraction.
     *
     * <p>A restore only brings back the files that were in the backup; manifest, gradle,
     * project_data, activity config and the res/ files are generated, so without this step a
     * restored project had no manifest at all and the first build failed.</p>
     *
     * <p>Best effort: the project is already on disk, so a failure here must not fail the restore.</p>
     */
    private static void runProjectSetup(Context ctx, String scId, HashMap<String, Object> meta) {
        if (meta == null) {
            try {
                meta = mc.a(scId);
            } catch (Throwable ignored) {
            }
        }
        if (meta == null) return;

        String projectName = kr.c(meta, "my_ws_name");
        String packageName = kr.c(meta, "my_sc_pkg_name");
        String appName = kr.c(meta, "my_app_name");
        String verName = kr.c(meta, "sc_ver_name");
        if (projectName.length() == 0) projectName = "Project";
        if (appName.length() == 0) appName = projectName;
        if (verName.length() == 0) verName = "1.0";
        int verCode = 1;
        try {
            verCode = Integer.parseInt(kr.c(meta, "sc_ver_code").trim());
        } catch (Throwable ignored) {
        }

        int[] colors = new int[]{
                kr.a(meta, "color_accent", 0xFF4081),
                kr.a(meta, "color_primary", 0x3F51B5),
                kr.a(meta, "color_primary_dark", 0x303F9F),
                kr.a(meta, "color_control_highlight", 0xFF9800),
                kr.a(meta, "color_control_normal", 0x2196F3)};

        boolean androidX = true;
        try {
            androidX = com.nexusteam.blacklogics.manager.ProjectCompatResolver
                    .isAndroidXEnabled(scId);
        } catch (Throwable ignored) {
        }

        int minSdk = 26;
        int targetSdk = 34;
        try {
            ProjectSettingsManager settings = new ProjectSettingsManager(scId);
            settings.load(ctx);
            minSdk = settings.getMinSdk();
            targetSdk = settings.getTargetSdk();
        } catch (Throwable ignored) {
        }

        // per-activity UI features come from the restored ProjectFileBean, exactly like the
        // create flow reads them before it calls CreateProjectManager
        boolean toolbar = true;
        boolean fab = false;
        boolean drawer = false;
        boolean statusBar = true;
        try {
            com.nexusteam.internal.ly ly = com.nexusteam.internal.ma.b(scId);
            if (ly != null) {
                com.nexusteam.internal.beans.ProjectFileBean main = ly.a("main.xml");
                if (main == null) main = ly.b("MainActivity.java");
                if (main != null) {
                    toolbar = main.hasActivityOption(
                            com.nexusteam.internal.beans.ProjectFileBean.OPTION_ACTIVITY_TOOLBAR);
                    fab = main.hasActivityOption(
                            com.nexusteam.internal.beans.ProjectFileBean.OPTION_ACTIVITY_FAB);
                    drawer = main.hasActivityOption(
                            com.nexusteam.internal.beans.ProjectFileBean.OPTION_ACTIVITY_DRAWER);
                    statusBar = !main.hasActivityOption(
                            com.nexusteam.internal.beans.ProjectFileBean.OPTION_ACTIVITY_FULLSCREEN);
                }
            }
        } catch (Throwable ignored) {
        }

        // 1) resources: styles, dimens, colours (written to res/values)
        com.nexusteam.blacklogics.generator.source.ResourceManager rm =
                new com.nexusteam.blacklogics.generator.source.ResourceManager();
        try {
            rm.setAndroidX(androidX);
            rm.setAppName(appName);
            if (androidX) {
                rm.setStyle("AppTheme", "Theme.MaterialComponents.Light.DarkActionBar");
                rm.setStyle("FullScreen", "Theme.MaterialComponents.Light.NoActionBar");
                rm.setStyle("NoActionBar", "Theme.MaterialComponents.Light.NoActionBar");
            } else {
                rm.setStyle("AppTheme", "@android:style/Theme.Material.Light.DarkActionBar");
                rm.setStyle("FullScreen", "@android:style/Theme.Material.Light.NoActionBar.Fullscreen");
                rm.setStyle("NoActionBar", "@android:style/Theme.Material.Light.NoActionBar");
            }
            rm.setDimen("app_margin", "8dp");
            rm.setDimen("button_corner", "4dp");
            rm.setDimen("text_size", "16sp");
            rm.setColor("colorPrimary", hex(colors[1]));
            rm.setColor("colorPrimaryDark", hex(colors[2]));
            rm.setColor("colorAccent", hex(colors[0]));
            rm.setColor("colorControlHighlight", hex(colors[3]));
            rm.setColor("colorControlNormal", hex(colors[4]));
            rm.save(ctx, scId);
        } catch (Throwable ignored) {
        }

        try {
            com.nexusteam.blacklogics.sdk.layouteditor.MaterialColorSync
                    .storeProjectColors(scId, colors);
        } catch (Throwable ignored) {
        }

        // 2) the create pipeline, in update mode (the project already exists)
        File projectDir = null;
        try {
            JSONObject config = new JSONObject();
            config.put("projectName", projectName);
            config.put("packageName", packageName);
            config.put("appName", appName);
            config.put("sc_id", scId);
            config.put("versionCode", String.valueOf(verCode));
            config.put("versionName", verName);
            config.put("colorAccent", hex(colors[0]));
            config.put("colorPrimary", hex(colors[1]));
            config.put("colorPrimaryDark", hex(colors[2]));
            config.put("colorPrimaryHighlight", hex(colors[3]));
            config.put("colorPrimaryNormal", hex(colors[4]));
            config.put("toolbar", toolbar);
            config.put("drawer", drawer);
            config.put("fab", fab);
            config.put("statusBar", statusBar);
            config.put("minSdk", minSdk);
            config.put("targetSdk", targetSdk);
            config.put("androidX", androidX);

            HashMap<String, String> attrs = new HashMap<String, String>();
            attrs.put("exported", "true");
            attrs.put("launchMode", "singleTop");
            attrs.put("configChanges", "orientation|keyboardHidden|screenSize");
            attrs.put("windowSoftInputMode", "adjustResize");

            com.nexusteam.blacklogics.project.CreateProjectManager mgr =
                    new com.nexusteam.blacklogics.project.CreateProjectManager(ctx,
                            "blacklogics@2026".toCharArray());
            mgr.setVariables(colors[0], colors[1], colors[2], colors[3], colors[4]);
            projectDir = mgr.createOrUpdateProject(true, new File(fe.b(scId)), scId,
                    projectName, packageName, appName, verCode, verName, attrs, config);
        } catch (Throwable t) {
            android.util.Log.e("BlbBackup", "project setup failed for " + scId, t);
        }

        // 2b) The create pipeline calls ActivitySyncBridge with a fresh ProjectFileBean, which
        //     rewrites the design store (lw) for "main" from that empty bean: the layout XML keeps
        //     the restored widgets but the canvas then has none of them (empty screen, no
        //     attributes). Rebuild the store from the layout XML that was just restored.
        try {
            rebuildDesignStore(scId);
        } catch (Throwable t) {
            android.util.Log.e("BlbBackup", "design store rebuild failed for " + scId, t);
        }

        // 3) res/ files, then re-assert the palette (the generator may have rewritten it)
        try {
            String base = projectDir != null ? projectDir.getAbsolutePath()
                    : new File(fe.b(scId)).getAbsolutePath();
            rm.extractResources(scId, base + "/app/src/main/res");
        } catch (Throwable ignored) {
        }
        try {
            com.nexusteam.blacklogics.sdk.layouteditor.MaterialColorSync
                    .storeProjectColors(scId, colors);
        } catch (Throwable ignored) {
        }

        // 4) app icon. It is restored from resources/icons/<scId>/icon.png (a .swb may keep it
        //    next to the project instead), and a copy goes into res/ so @drawable/app_icon in the
        //    manifest resolves even before the compiler runs (the compiler also writes
        //    res/drawable-xhdpi/app_icon.png at build time).
        try {
            File iconDir = new File(fe.q(), scId);
            File icon = new File(iconDir, "icon.png");
            File projectIcon = new File(fe.b(scId), "icon.png");
            if (!icon.isFile() && projectIcon.isFile()) {
                if (!iconDir.exists()) iconDir.mkdirs();
                copyFile(projectIcon, icon);
            }
            if (icon.isFile()) {
                String base = projectDir != null ? projectDir.getAbsolutePath()
                        : new File(fe.b(scId)).getAbsolutePath();
                File res = new File(base, "app/src/main/res");
                copyFile(icon, new File(res, "drawable/app_icon.png"));
                copyFile(icon, new File(res, "mipmap/ic_launcher.png"));
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Rewrites the two Sketchware names of a restored project's logic store into this app's own
     * names, in the stored file (data/ and the bak/ copy), not only in memory:
     * the import event is "Import" in Sketchware and "Imports" here, and its block container is
     * "&lt;java&gt;_Import_Import" there but "&lt;java&gt;_Imports_Imports" here - so the import
     * blocks were never found by the code generator. Only those tokens are replaced; the rest of
     * the file stays byte for byte the same.
     */
    private static void normalizeLegacyLogicFiles(String scId) {
        try {
            String[] paths = new String[]{
                    new File(fe.d(scId), "logic").getAbsolutePath(),
                    new File(fe.e(scId), "logic").getAbsolutePath()
            };
            kk k = new kk();
            for (int i = 0; i < paths.length; i++) {
                File f = new File(paths[i]);
                if (!f.isFile() || f.length() == 0) continue;
                byte[] raw = k.f(f.getAbsolutePath());
                String text = k.b(raw);
                if (text == null || text.indexOf("Import") < 0) continue;
                String fixed = text.replace("\"eventName\":\"Import\"", "\"eventName\":\"Imports\"")
                        .replace("\"targetId\":\"Import\"", "\"targetId\":\"Imports\"")
                        .replace("_Import_Import", "_Imports_Imports");
                if (fixed.equals(text)) continue;
                byte[] enc = k.g(fixed);
                if (enc != null) k.a(f.getAbsolutePath(), enc);
            }
        } catch (Throwable t) {
            android.util.Log.w("BlbBackup", "legacy logic rewrite failed for " + scId, t);
        }
    }

    /** Small file copy used by the icon step; creates the parent folder. */
    private static void copyFile(File from, File to) {
        // An empty source is not a file worth copying: a backup whose resources/icons/icon.png is
        // 0 bytes (real Sketchware backups often are) used to write an empty app_icon.png /
        // ic_launcher.png into res/, and AAPT2 then failed the whole build on it.
        if (from == null || to == null || !from.isFile() || from.length() == 0) return;
        File parent = to.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();
        InputStream in = null;
        OutputStream out = null;
        try {
            in = new BufferedInputStream(new FileInputStream(from));
            out = new BufferedOutputStream(new FileOutputStream(to));
            byte[] buf = new byte[8 * 1024];
            int read;
            while ((read = in.read(buf)) > 0) {
                out.write(buf, 0, read);
            }
            out.flush();
        } catch (Throwable ignored) {
        } finally {
            closeQuietly(in);
            closeQuietly(out);
        }
    }

    /**
     * Rebuilds the editor's view-bean store (lw) for every screen from the layout XML that
     * {@link com.nexusteam.blacklogics.editor.layout.storage.LayoutStorage} holds.
     *
     * <p>The canvas draws the beans, the source-code dialog and the build read the XML. After a
     * restore the two disagreed: the XML had the widgets (RecyclerView etc.) but the bean list was
     * empty, so the design screen showed a blank page and no attribute rows.</p>
     */
    private static void rebuildDesignStore(String scId) {
        // The editor's bean store (lw) reads <bak>/<scId>/view and .../logic. A Sketchware
        // project keeps those two files in mysc/list/<scId>/ (and older ones in data/<scId>/),
        // so a directly restored project had no beans at all: blank canvas, no widgets, no
        // attribute rows — even though the layout XML and the view file were both restored.
        seedBeanStoreFiles(scId);

        com.nexusteam.internal.ly projectFiles = com.nexusteam.internal.ma.b(scId);
        if (projectFiles == null) return;
        com.nexusteam.internal.lw layouts = com.nexusteam.internal.ma.a(scId, true);
        if (layouts == null) return;

        // @color/... and @string/... inside the layout must resolve against THIS project
        try {
            com.nexusteam.internal.ResourceResolver.setScId(scId);
            com.nexusteam.internal.ResourceResolver.loadAllNow();
        } catch (Throwable ignored) {
        }

        File dataDir = new File(fe.d(scId));
        ArrayList<com.nexusteam.internal.beans.ProjectFileBean> files =
                new ArrayList<com.nexusteam.internal.beans.ProjectFileBean>();
        ArrayList<com.nexusteam.internal.beans.ProjectFileBean> activities = projectFiles.a();
        if (activities != null) files.addAll(activities);
        ArrayList<com.nexusteam.internal.beans.ProjectFileBean> others = projectFiles.b();
        if (others != null) files.addAll(others);

        int rebuilt = 0;
        for (int i = 0; i < files.size(); i++) {
            com.nexusteam.internal.beans.ProjectFileBean file = files.get(i);
            if (file == null || file.fileName == null) continue;
            String name = file.fileName.trim();
            if (name.length() == 0) continue;
            if (name.endsWith(".xml")) name = name.substring(0, name.length() - 4);
            if (name.length() == 0) continue;
            try {
                // the restored view file already has the full bean list (ids, attributes, order):
                // keep it and only fall back to the XML when there is nothing
                ArrayList<com.nexusteam.internal.beans.ViewBean> existing = layouts.a(name + ".xml");
                if (existing != null && existing.size() > 0) continue;
            } catch (Throwable ignored) {
            }
            try {
                com.nexusteam.blacklogics.editor.layout.model.LayoutData data =
                        com.nexusteam.blacklogics.editor.layout.storage.LayoutStorage
                                .load(dataDir, name, null);
                if (data == null || data.xml == null || data.xml.trim().length() == 0) continue;
                ArrayList<com.nexusteam.internal.beans.ViewBean> beans =
                        com.nexusteam.internal.XmlLayoutLoader.parse(data.xml);
                if (beans.isEmpty()) continue;
                layouts.setViews(name + ".xml", beans);
                rebuilt++;
            } catch (Throwable ignored) {
            }
        }
        // Fallback for a project that came from a Sketchware import: there is no LayoutStorage
        // entry yet, the layouts only exist as root_layout.json (bridge output) or as plain
        // <name>.xml files next to the project data.
        if (rebuilt == 0) {
            rebuilt += importBridgeLayouts(scId, dataDir, layouts);
        }
        if (rebuilt == 0) {
            rebuilt += importPlainLayouts(scId, dataDir, layouts);
        }

        if (rebuilt > 0) {
            try {
                layouts.e();   // persist to .blacklogics/bak/<scId>
            } catch (Throwable ignored) {
            }
        }
    }

    /**
     * Copies {@code view} and {@code logic} into {@code .blacklogics/bak/<scId>/}, the folder
     * {@code lw} loads from, when they are still sitting in the project list folder (that is where
     * a Sketchware .swb keeps them). Then drops the cached {@code lw} so it parses the files.
     */
    private static void seedBeanStoreFiles(String scId) {
        File bak = new File(fe.e(scId));
        if (!bak.exists() && !bak.mkdirs()) return;

        String[] names = {"view", "logic"};
        String[] sources = {fe.b(scId), fe.d(scId), fe.a(scId)};
        boolean copied = false;

        for (int i = 0; i < names.length; i++) {
            File target = new File(bak, names[i]);
            if (target.isFile() && target.length() > 0) continue;
            for (int j = 0; j < sources.length; j++) {
                File candidate = new File(sources[j], names[i]);
                if (candidate.isFile() && candidate.length() > 0) {
                    copyFile(candidate, target);
                    copied = true;
                    break;
                }
            }
        }

        if (copied) {
            try {
                com.nexusteam.internal.ma.b();          // drop the cached lw instance
                com.nexusteam.internal.lw loaded = com.nexusteam.internal.ma.a(scId, true);
                // writing the beans back stores them with BlackLogics type numbers, so the
                // Sketchware numbering (48 = RecyclerView ...) is translated once and stays
                if (loaded != null) loaded.e();
            } catch (Throwable ignored) {
            }
        }
    }

    /** Registers the layouts of a Sketchware import ({@code root_layout.json}) in both stores. */
    private static int importBridgeLayouts(String scId, File dataDir,
                                           com.nexusteam.internal.lw layouts) {
        File json = new File(dataDir, "root_layout.json");
        if (!json.isFile()) return 0;
        int count = 0;
        try {
            String text = new String(readAll(new FileInputStream(json)), UTF8);
            JSONArray array = new JSONArray(text);
            for (int i = 0; i < array.length(); i++) {
                JSONObject entry = array.optJSONObject(i);
                if (entry == null) continue;
                String name = entry.optString("name", "").trim();
                String xml = entry.optString("xml", "");
                if (name.length() == 0 || xml.trim().length() == 0) continue;
                if (name.endsWith(".xml")) name = name.substring(0, name.length() - 4);
                if (registerLayout(scId, dataDir, layouts, name, xml)) count++;
            }
        } catch (Throwable ignored) {
        }
        return count;
    }

    /** Registers plain {@code <name>.xml} layout files that sit next to the project data. */
    private static int importPlainLayouts(String scId, File dataDir,
                                          com.nexusteam.internal.lw layouts) {
        File[] files = dataDir.listFiles();
        if (files == null) return 0;
        int count = 0;
        for (int i = 0; i < files.length; i++) {
            File file = files[i];
            if (file == null || !file.isFile()) continue;
            String name = file.getName();
            if (!name.toLowerCase(Locale.ROOT).endsWith(".xml")) continue;
            if ("AndroidManifest.xml".equals(name)) continue;
            name = name.substring(0, name.length() - 4);
            try {
                String xml = new String(readAll(new FileInputStream(file)), UTF8);
                if (registerLayout(scId, dataDir, layouts, name, xml)) count++;
            } catch (Throwable ignored) {
            }
        }
        return count;
    }

    /** One layout: LayoutStorage + bean store. */
    private static boolean registerLayout(String scId, File dataDir,
                                          com.nexusteam.internal.lw layouts,
                                          String name, String xml) {
        try {
            com.nexusteam.blacklogics.editor.layout.storage.LayoutStorage
                    .save(dataDir, name, xml, null);
        } catch (Throwable ignored) {
        }
        try {
            if (layouts != null) {
                ArrayList<com.nexusteam.internal.beans.ViewBean> beans =
                        com.nexusteam.internal.XmlLayoutLoader.parse(xml);
                if (beans.isEmpty()) return false;
                layouts.setViews(name + ".xml", beans);
                return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static String hex(int color) {
        return String.format("#%06X", Integer.valueOf(0xFFFFFF & color));
    }

    // ------------------------------------------------------------------ prefs <-> json

    private static String prefsToJson(Map<String, ?> all) throws IOException {
        JSONObject root = new JSONObject();
        try {
            for (Map.Entry<String, ?> e : all.entrySet()) {
                Object v = e.getValue();
                JSONObject o = new JSONObject();
                if (v instanceof String) {
                    o.put("t", "s");
                    o.put("v", v);
                } else if (v instanceof Integer) {
                    o.put("t", "i");
                    o.put("v", v);
                } else if (v instanceof Long) {
                    o.put("t", "l");
                    o.put("v", v);
                } else if (v instanceof Boolean) {
                    o.put("t", "b");
                    o.put("v", v);
                } else if (v instanceof Float) {
                    o.put("t", "f");
                    o.put("v", ((Float) v).doubleValue());
                } else if (v instanceof Set) {
                    JSONArray arr = new JSONArray();
                    for (Object s : (Set<?>) v) arr.put(String.valueOf(s));
                    o.put("t", "ss");
                    o.put("v", arr);
                } else {
                    continue;
                }
                root.put(e.getKey(), o);
            }
        } catch (JSONException ex) {
            throw new IOException(ex.getMessage());
        }
        return root.toString();
    }

    private static void jsonToPrefs(String json, SharedPreferences.Editor ed) throws JSONException {
        JSONObject root = new JSONObject(json);
        Iterator<?> keys = root.keys();
        while (keys.hasNext()) {
            String key = String.valueOf(keys.next());
            JSONObject o = root.getJSONObject(key);
            String t = o.optString("t");
            if ("s".equals(t)) {
                ed.putString(key, o.getString("v"));
            } else if ("i".equals(t)) {
                ed.putInt(key, o.getInt("v"));
            } else if ("l".equals(t)) {
                ed.putLong(key, o.getLong("v"));
            } else if ("b".equals(t)) {
                ed.putBoolean(key, o.getBoolean("v"));
            } else if ("f".equals(t)) {
                ed.putFloat(key, (float) o.getDouble("v"));
            } else if ("ss".equals(t)) {
                JSONArray arr = o.getJSONArray("v");
                java.util.HashSet<String> set = new java.util.HashSet<String>();
                for (int i = 0; i < arr.length(); i++) set.add(arr.getString(i));
                ed.putStringSet(key, set);
            }
        }
    }

    // ------------------------------------------------------------------ small helpers

    private static void step(Progress p, String msg) throws IOException {
        if (p == null) return;
        if (p.isCancelled()) throw new IOException("Cancelled");
        p.onStep(msg);
    }

    private static String shortName(String root) {
        int i = root.lastIndexOf('/');
        return i < 0 ? root : root.substring(i + 1);
    }

    private static void note(Progress p, String msg) {
        if (p != null) p.onStep(msg);
    }

    private static void putBytes(ZipOutputStream zos, String name, byte[] data) throws IOException {
        zos.putNextEntry(new ZipEntry(name));
        zos.write(data);
        zos.closeEntry();
    }

    private static byte[] readAll(InputStream in) throws IOException {
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) bos.write(buf, 0, n);
            return bos.toByteArray();
        } finally {
            closeQuietly(in);
        }
    }

    private static void closeQuietly(Closeable c) {
        if (c == null) return;
        try {
            c.close();
        } catch (IOException ignored) {
        }
    }

    private static String safeName(String s) {
        String r = s == null ? "" : s.replaceAll("[^A-Za-z0-9._-]", "_");
        return r.length() == 0 ? "project" : r;
    }
}
