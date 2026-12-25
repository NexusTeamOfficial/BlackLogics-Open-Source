package com.nexusteam.blacklogics.themepack;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.util.Log;

import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Theme pack import / export.
 *
 * Ek theme = ek .bltheme file (zip): theme.json + icons/ + lottie/ + fonts/ jo usme use hue hain.
 * - export: installed theme ko zip me daal deta hai (share / save kar sakte ho).
 * - import: zip uthata hai, validate karta hai, theme_packs/&lt;id&gt;/&lt;version&gt;/ me install
 *   karta hai aur active kar deta hai.
 *
 * Export file kahan banti hai: getExternalFilesDir(null)/theme_exports/&lt;id&gt;-v&lt;version&gt;.bltheme
 */
public final class ThemePackTransfer {

    private static final String TAG = "ThemeTransfer";
    public static final String EXT = ".bltheme";
    private static final String[] SECTIONS = new String[] {"icons", "lottie", "fonts"};

    /** Last import ka error message (activity me dikhane ke liye). */
    public static String lastError = "";

    private ThemePackTransfer() {
    }

    /** theme.json validate karta hai. null = theek, warna error text. */
    public static String validate(JSONObject o) {
        try {
            if (o == null) return "theme.json is empty";
            String id = o.optString("id", "").trim();
            if (id.length() == 0) return "Missing \"id\"";
            if (!id.matches("[A-Za-z0-9_-]+")) {
                return "\"id\" can use only letters, digits, _ and -";
            }
            JSONObject colors = o.optJSONObject("colors");
            if (colors == null) return "Missing \"colors\"";
            if (ThemePack.color(colors.optString("primary", "")) == null) {
                return "colors.primary is not a valid colour";
            }
            String bad = badColor(colors);
            if (bad != null) return "colors." + bad + " is not a valid colour";
            JSONObject dark = o.optJSONObject("colors_dark");
            if (dark != null) {
                bad = badColor(dark);
                if (bad != null) return "colors_dark." + bad + " is not a valid colour";
            }
            return null;
        } catch (Throwable t) {
            return "Invalid theme.json";
        }
    }

    private static String badColor(JSONObject map) {
        if (map == null) return null;
        Iterator<String> it = map.keys();
        while (it.hasNext()) {
            String k = it.next();
            if (ThemePack.color(map.optString(k, "")) == null) return k;
        }
        return null;
    }

    // ------------------------------------------------------------------
    // Export
    // ------------------------------------------------------------------

    /** Installed theme ko .bltheme (zip) me export karta hai. Fail ho to null. */
    public static File exportTheme(Context c, String id) {
        ZipOutputStream zos = null;
        try {
            ThemePackManager m = ThemePackManager.get(c);
            ThemePack p = m.getTheme(id);
            if (p == null || p.dir == null) return null;

            File jsonFile = new File(p.dir, "theme.json");
            String text = ThemePackFiles.readText(jsonFile);
            if (text == null) return null;

            JSONObject o = new JSONObject(text);
            ArrayList<String[]> files = new ArrayList<String[]>();   // [zipPath, sourcePath]

            for (int s = 0; s < SECTIONS.length; s++) {
                String section = SECTIONS[s];
                JSONObject map = o.optJSONObject(section);
                if (map == null) continue;
                Iterator<String> it = map.keys();
                while (it.hasNext()) {
                    String key = it.next();
                    String val = map.optString(key, "");
                    if (val == null || val.length() == 0) continue;
                    if (val.startsWith("http") || val.startsWith("builtin:")) continue;
                    File src = new File(p.dir, val);
                    if (!src.exists()) continue;
                    String zipPath = section + "/" + val;
                    map.put(key, zipPath);
                    files.add(new String[] { zipPath, src.getAbsolutePath() });
                }
            }

            File outDir = new File(c.getExternalFilesDir(null), "theme_exports");
            if (!outDir.exists()) outDir.mkdirs();
            File out = new File(outDir, p.id + "-v" + p.version + EXT);

            zos = new ZipOutputStream(new FileOutputStream(out));
            zos.putNextEntry(new ZipEntry("theme.json"));
            zos.write(o.toString().getBytes("UTF-8"));
            zos.closeEntry();

            for (int i = 0; i < files.size(); i++) {
                FileInputStream in = new FileInputStream(files.get(i)[1]);
                try {
                    zos.putNextEntry(new ZipEntry(files.get(i)[0]));
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = in.read(buf)) != -1) zos.write(buf, 0, n);
                    zos.closeEntry();
                } finally {
                    ThemePackFiles.closeQuietly(in);
                }
            }
            zos.flush();
            return out;
        } catch (Throwable t) {
            Log.e(TAG, "exportTheme failed " + id, t);
            return null;
        } finally {
            ThemePackFiles.closeQuietly(zos);
        }
    }

    // ------------------------------------------------------------------
    // Import
    // ------------------------------------------------------------------

    /** .bltheme (zip) import karta hai. @return theme id, fail par null. */
    public static String importTheme(Context c, Uri uri) {
        lastError = "";
        File tmpZip = new File(c.getCacheDir(), "theme_import.zip");
        File tmpDir = new File(c.getCacheDir(), "theme_import_dir");
        try {
            InputStream in = c.getContentResolver().openInputStream(uri);
            if (in == null) return null;
            OutputStream out = new FileOutputStream(tmpZip);
            try {
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
                out.flush();
            } finally {
                ThemePackFiles.closeQuietly(out);
                ThemePackFiles.closeQuietly(in);
            }

            ThemePackFiles.deleteTree(tmpDir);
            if (!ThemePackFiles.unzip(tmpZip, tmpDir)) return null;

            File themeDir = findThemeDir(tmpDir);
            if (themeDir == null) return null;

            String text = ThemePackFiles.readText(new File(themeDir, "theme.json"));
            if (text == null) return null;
            JSONObject o = new JSONObject(text);

            String err = validate(o);
            if (err != null) {
                lastError = err;
                return null;
            }

            String id = o.optString("id", "");
            id = id.replaceAll("[^A-Za-z0-9_-]", "_");
            if (id.length() == 0) return null;

            int declared = o.optInt("version", 1);
            ThemePackManager m = ThemePackManager.get(c);
            int newVersion = Math.max(declared, m.installedVersion(id)) + 1;
            o.put("id", id);
            o.put("version", newVersion);
            ThemePackFiles.writeText(new File(themeDir, "theme.json"), o.toString());

            File dest = new File(new File(m.rootDir(), id), String.valueOf(newVersion));
            ThemePackFiles.deleteTree(dest);
            File parent = dest.getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();
            if (!copyTree(themeDir, dest)) return null;

            ThemePack check = ThemePack.load(dest, id, newVersion);
            if (check == null) {
                ThemePackFiles.deleteTree(dest);
                return null;
            }

            SharedPreferences prefs = c.getSharedPreferences("theme_pack_prefs", Context.MODE_PRIVATE);
            prefs.edit().putInt("installed_" + id, newVersion).apply();

            m.invalidate(id);
            m.setActiveTheme(id);
            Log.d(TAG, "imported " + id + " v" + newVersion);
            return id;
        } catch (Throwable t) {
            Log.e(TAG, "importTheme failed", t);
            if (lastError == null || lastError.length() == 0) {
                lastError = "Not a valid .bltheme file";
            }
            return null;
        } finally {
            try {
                tmpZip.delete();
            } catch (Throwable ignored) {
            }
            ThemePackFiles.deleteTree(tmpDir);
        }
    }

    private static File findThemeDir(File dir) {
        if (new File(dir, "theme.json").exists()) return dir;
        File[] kids = dir.listFiles();
        if (kids == null) return null;
        for (int i = 0; i < kids.length; i++) {
            if (kids[i].isDirectory() && new File(kids[i], "theme.json").exists()) return kids[i];
        }
        return null;
    }

    private static boolean copyTree(File from, File to) {
        try {
            if (!to.exists() && !to.mkdirs()) return false;
            File[] kids = from.listFiles();
            if (kids == null) return true;
            for (int i = 0; i < kids.length; i++) {
                File src = kids[i];
                File dst = new File(to, src.getName());
                if (src.isDirectory()) {
                    if (!copyTree(src, dst)) return false;
                } else {
                    FileInputStream in = new FileInputStream(src);
                    FileOutputStream out = new FileOutputStream(dst);
                    try {
                        byte[] buf = new byte[8192];
                        int n;
                        while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
                        out.flush();
                    } finally {
                        ThemePackFiles.closeQuietly(in);
                        ThemePackFiles.closeQuietly(out);
                    }
                }
            }
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "copyTree failed", t);
            return false;
        }
    }
}
