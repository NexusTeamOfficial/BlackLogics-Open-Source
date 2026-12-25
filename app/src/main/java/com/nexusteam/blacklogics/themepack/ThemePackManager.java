package com.nexusteam.blacklogics.themepack;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Remote theme / icon / font / lottie pack system.
 *
 * Flow:
 *   1. App start pe (throttled, silent) ya Settings se manual: GitHub raw se manifest.json padho.
 *   2. Manifest me har theme ka version + zip url + sha256 hota hai.
 *   3. Jo theme local se purana hai (ya install hi nahi hai) usko ek baar download karke
 *      filesDir/theme_packs/&lt;id&gt;/&lt;version&gt;/ me extract kar dete hain.
 *   4. Uske baad app hamesha LOCAL file se load karta hai — koi network call nahi.
 *   5. Naya theme aane par sirf manifest me entry push karo; app next check pe khud le lega.
 *      APK update ki zaroorat nahi.
 */
public final class ThemePackManager {

    /** Manifest ka URL (repo ke main branch me themes/manifest.json). */
    public static final String MANIFEST_URL =
            "https://raw.githubusercontent.com/NexusTeamOfficial/BlackLogics-Open-Source/main/themes/manifest.json";

    /** Jab active theme badle to ye broadcast jaata hai (activity recreate ke liye). */
    public static final String ACTION_THEME_CHANGED =
            "com.nexusteam.blacklogics.theme.THEME_PACK_CHANGED";

    private static final String TAG = "ThemePack";
    private static final String PREFS = "theme_pack_prefs";
    private static final String KEY_LAST_CHECK = "last_check";
    private static final String KEY_ETAG = "etag";
    private static final String KEY_ACTIVE = "active_id";
    private static final String KEY_INSTALLED_PREFIX = "installed_";

    private static final long CHECK_INTERVAL_MS = 12L * 60L * 60L * 1000L; // 12 ghante
    private static final int CONNECT_TIMEOUT_MS = 15000;
    private static final int READ_TIMEOUT_MS = 20000;

    private static ThemePackManager sInstance;

    private final Context app;
    private final SharedPreferences prefs;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final HashMap<String, ThemePack> cache = new HashMap<String, ThemePack>();
    private volatile boolean running;

    /** Main thread par callback. */
    public interface Callback {
        void onDone(boolean changed, String message);
    }

    private ThemePackManager(Context c) {
        this.app = c.getApplicationContext();
        this.prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static synchronized ThemePackManager get(Context c) {
        if (sInstance == null) sInstance = new ThemePackManager(c);
        return sInstance;
    }

    // ------------------------------------------------------------------
    // Folders
    // ------------------------------------------------------------------

    public File rootDir() {
        return new File(app.getFilesDir(), "theme_packs");
    }

    private File manifestFile() {
        return new File(rootDir(), "manifest.json");
    }

    private File packDir(String id, int version) {
        return new File(new File(rootDir(), id), String.valueOf(version));
    }

    // ------------------------------------------------------------------
    // Entry points
    // ------------------------------------------------------------------

    /** App start pe: 12 ghante me ek baar, background me, bina UI ke. */
    public void onAppStart() {
        try {
            long last = prefs.getLong(KEY_LAST_CHECK, 0L);
            if (System.currentTimeMillis() - last >= CHECK_INTERVAL_MS) {
                check(false, null);
            }
        } catch (Throwable t) {
            Log.e(TAG, "onAppStart failed", t);
        }
    }

    /** Settings se manual check — throttle ignore karta hai. */
    public void checkNow(Callback cb) {
        check(true, cb);
    }

    public long lastCheckTime() {
        return prefs.getLong(KEY_LAST_CHECK, 0L);
    }

    public boolean isChecking() {
        return running;
    }

    // ------------------------------------------------------------------
    // Check + download
    // ------------------------------------------------------------------

    private void check(final boolean force, final Callback cb) {
        if (running) {
            post(cb, false, "Theme update check already running");
            return;
        }
        running = true;
        Thread t = new Thread(new Runnable() {
            @Override
            public void run() {
                boolean changed = false;
                String msg;
                try {
                    changed = doCheck(force);
                    msg = changed ? "Theme pack updated" : "All themes are up to date";
                } catch (Throwable t2) {
                    Log.e(TAG, "check failed", t2);
                    msg = "Theme update check failed";
                } finally {
                    running = false;
                }
                try {
                    prefs.edit().putLong(KEY_LAST_CHECK, System.currentTimeMillis()).apply();
                } catch (Throwable ignored) {
                }
                post(cb, changed, msg);
            }
        }, "theme-pack-check");
        t.start();
    }

    private void post(final Callback cb, final boolean changed, final String msg) {
        if (cb == null) return;
        main.post(new Runnable() {
            @Override
            public void run() {
                try {
                    cb.onDone(changed, msg);
                } catch (Throwable t) {
                    Log.e(TAG, "callback failed", t);
                }
            }
        });
    }

    /** Manifest fetch + naye packs download. @return true agar kuch download/update hua. */
    private boolean doCheck(boolean force) throws Exception {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(MANIFEST_URL);
            conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setRequestProperty("Accept", "application/json");
            conn.setRequestProperty("Cache-Control", "no-cache");
            String etag = prefs.getString(KEY_ETAG, "");
            if (!force && !TextUtils.isEmpty(etag)) {
                conn.setRequestProperty("If-None-Match", etag);
            }

            int code = conn.getResponseCode();
            if (code == HttpURLConnection.HTTP_NOT_MODIFIED) {
                Log.d(TAG, "manifest not modified (304)");
                return false;
            }
            if (code != HttpURLConnection.HTTP_OK) {
                Log.w(TAG, "manifest http " + code);
                return false;
            }

            String body = readAll(conn.getInputStream());
            String newEtag = conn.getHeaderField("ETag");
            if (!TextUtils.isEmpty(newEtag)) {
                prefs.edit().putString(KEY_ETAG, newEtag).apply();
            }
            if (body == null || body.trim().length() == 0) return false;

            JSONObject manifest = new JSONObject(body);
            JSONArray themes = manifest.optJSONArray("themes");
            if (themes == null) return false;

            boolean changed = false;
            for (int i = 0; i < themes.length(); i++) {
                JSONObject t = themes.optJSONObject(i);
                if (t == null) continue;
                String id = t.optString("id", "");
                int version = t.optInt("version", 0);
                String zipUrl = t.optString("zip", "");
                String sha256 = t.optString("sha256", "");
                if (id.length() == 0 || version <= 0 || zipUrl.length() == 0) continue;

                int installed = installedVersion(id);
                if (version <= installed) continue;   // pehle se latest

                if (install(id, version, zipUrl, sha256)) changed = true;
            }

            if (changed) {
                ThemePackFiles.writeText(manifestFile(), body);
            }
            return changed;
        } finally {
            if (conn != null) {
                try {
                    conn.disconnect();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private boolean install(String id, int version, String zipUrl, String sha256) {
        File tmpZip = new File(app.getCacheDir(), "theme_" + id + ".zip");
        File tmpDir = new File(rootDir(), id + ".tmp");
        try {
            if (!download(zipUrl, tmpZip)) return false;

            if (!TextUtils.isEmpty(sha256)) {
                String got = ThemePackFiles.sha256(tmpZip);
                if (got == null || !got.equalsIgnoreCase(sha256.trim())) {
                    Log.w(TAG, "sha256 mismatch for " + id + " (got " + got + ")");
                    return false;
                }
            }

            ThemePackFiles.deleteTree(tmpDir);
            if (!ThemePackFiles.unzip(tmpZip, tmpDir)) return false;

            File dest = packDir(id, version);
            ThemePackFiles.deleteTree(dest);
            File parent = dest.getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();
            if (!tmpDir.renameTo(dest)) {
                Log.w(TAG, "rename failed for " + dest);
                return false;
            }

            ThemePack pack = ThemePack.load(dest, id, version);
            if (pack == null) {
                Log.w(TAG, "theme.json invalid in pack " + id);
                ThemePackFiles.deleteTree(dest);
                return false;
            }

            prefs.edit().putInt(KEY_INSTALLED_PREFIX + id, version).apply();
            cache.put(id, pack);
            cleanupOldVersions(id, version);
            Log.d(TAG, "installed " + id + " v" + version);

            // agar koi theme active nahi hai to pehla install hi active ho jaye
            if (TextUtils.isEmpty(prefs.getString(KEY_ACTIVE, ""))) {
                setActiveTheme(id);
            }
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "install failed for " + id, t);
            return false;
        } finally {
            try {
                tmpZip.delete();
            } catch (Throwable ignored) {
            }
            ThemePackFiles.deleteTree(tmpDir);
        }
    }

    private boolean download(String urlStr, File out) {
        InputStream in = null;
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setInstanceFollowRedirects(true);
            int code = conn.getResponseCode();
            if (code != HttpURLConnection.HTTP_OK) {
                Log.w(TAG, "download http " + code + " " + urlStr);
                return false;
            }
            in = conn.getInputStream();
            return ThemePackFiles.copyStream(in, out);
        } catch (Throwable t) {
            Log.e(TAG, "download failed " + urlStr, t);
            return false;
        } finally {
            ThemePackFiles.closeQuietly(in);
            if (conn != null) {
                try {
                    conn.disconnect();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static String readAll(InputStream in) throws Exception {
        if (in == null) return null;
        try {
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
            return new String(out.toByteArray(), "UTF-8");
        } finally {
            ThemePackFiles.closeQuietly(in);
        }
    }

    private void cleanupOldVersions(String id, int keepVersion) {
        try {
            File idDir = new File(rootDir(), id);
            File[] kids = idDir.listFiles();
            if (kids == null) return;
            for (int i = 0; i < kids.length; i++) {
                File k = kids[i];
                if (!k.isDirectory()) continue;
                if (String.valueOf(keepVersion).equals(k.getName())) continue;
                ThemePackFiles.deleteTree(k);
            }
        } catch (Throwable t) {
            Log.e(TAG, "cleanupOldVersions failed", t);
        }
    }

    // ------------------------------------------------------------------
    // State
    // ------------------------------------------------------------------

    public int installedVersion(String id) {
        if (id == null) return 0;
        return prefs.getInt(KEY_INSTALLED_PREFIX + id, 0);
    }

    /** Disk se ek theme load karta hai (cached). Nahi mila to null. */
    public ThemePack getTheme(String id) {
        if (TextUtils.isEmpty(id)) return null;
        ThemePack cached = cache.get(id);
        if (cached != null) return cached;
        try {
            int v = installedVersion(id);
            if (v <= 0) return null;
            File dir = packDir(id, v);
            if (!dir.exists()) return null;
            ThemePack p = ThemePack.load(dir, id, v);
            if (p != null) cache.put(id, p);
            return p;
        } catch (Throwable t) {
            Log.e(TAG, "getTheme failed " + id, t);
            return null;
        }
    }

    public ArrayList<ThemePack> getInstalledThemes() {
        ArrayList<ThemePack> out = new ArrayList<ThemePack>();
        try {
            File root = rootDir();
            File[] dirs = root.listFiles();
            if (dirs == null) return out;
            for (int i = 0; i < dirs.length; i++) {
                File d = dirs[i];
                if (!d.isDirectory()) continue;
                String id = d.getName();
                if (id.endsWith(".tmp")) continue;
                ThemePack p = getTheme(id);
                if (p != null) out.add(p);
            }
        } catch (Throwable t) {
            Log.e(TAG, "getInstalledThemes failed", t);
        }
        return out;
    }

    public String getActiveThemeId() {
        return prefs.getString(KEY_ACTIVE, "");
    }

    /** Abhi active theme. Kuch active nahi hai to null (app apna default use kare). */
    public ThemePack getActiveTheme() {
        try {
            return getTheme(getActiveThemeId());
        } catch (Throwable t) {
            return null;
        }
    }

    /** Theme ko active karta hai + broadcast bhejta hai. */
    public boolean setActiveTheme(String id) {
        try {
            if (TextUtils.isEmpty(id)) {
                prefs.edit().remove(KEY_ACTIVE).apply();
            } else {
                if (installedVersion(id) <= 0) return false;
                prefs.edit().putString(KEY_ACTIVE, id).apply();
            }
            try {
                Intent i = new Intent(ACTION_THEME_CHANGED);
                i.setPackage(app.getPackageName());
                app.sendBroadcast(i);
            } catch (Throwable ignored) {
            }
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "setActiveTheme failed", t);
            return false;
        }
    }

    /** Sab downloaded packs delete (debug / reset ke liye). */
    public void clearAll() {
        try {
            ThemePackFiles.deleteTree(rootDir());
            cache.clear();
            SharedPreferences.Editor e = prefs.edit();
            e.remove(KEY_ACTIVE);
            e.remove(KEY_ETAG);
            e.remove(KEY_LAST_CHECK);
            e.apply();
        } catch (Throwable t) {
            Log.e(TAG, "clearAll failed", t);
        }
    }
}
