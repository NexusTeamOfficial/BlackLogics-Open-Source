package com.nexusteam.blacklogics.settings;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Environment;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Saare project paths ek jagah — model.
 *
 * Default: /storage/emulated/0/.blacklogics/...
 * User App Settings -> Path settings me koi bhi path badal sakta hai, ya SD card (memory card)
 * root choose kar sakta hai. Value SharedPreferences me save hoti hai aur sabhi path
 * getters isi se aate hain.
 */
public final class PathSettings {

    public static final String PREFS = "bl_path_settings";

    public static final String KEY_ROOT = "path_root";            // base .blacklogics folder
    public static final String KEY_PROJECTS = "path_projects";     // mysc (project workspaces)
    public static final String KEY_DATA = "path_data";             // data/<sc_id>
    public static final String KEY_JAVA = "path_java";             // files/java
    public static final String KEY_RESOURCE = "path_resource";     // files/resource
    public static final String KEY_ASSETS = "path_assets";         // files/assets
    public static final String KEY_LIBS = "path_libs";             // app/libs
    public static final String KEY_ICONS = "path_icons";           // resources/icons
    public static final String KEY_KEYSTORE = "path_keystore";     // keystore
    public static final String KEY_EXPORT = "path_export";         // exported projects / apks
    public static final String KEY_TEMP = "path_temp";             // build temp

    public static final String KEY_AUTOSAVE = "auto_save_projects";
    public static final String KEY_VIBRATE = "vibrate_on_click";
    public static final String KEY_SD_CARD = "use_sd_card";

    /** Ek row ka description (settings screen ke liye). */
    public static final class Item {
        public final String key;
        public final String title;
        public final String subtitle;

        public Item(String key, String title, String subtitle) {
            this.key = key;
            this.title = title;
            this.subtitle = subtitle;
        }
    }

    private PathSettings() {
    }

    private static SharedPreferences p(Context c) {
        return c.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** /storage/emulated/0 (ya SD card root agar user ne choose kiya ho). */
    public static String defaultRoot(Context c) {
        String base = Environment.getExternalStorageDirectory().getAbsolutePath();
        if (p(c).getBoolean(KEY_SD_CARD, false)) {
            String sd = sdCardRoot();
            if (sd != null) base = sd;
        }
        return base + "/.blacklogics";
    }

    public static String sdCardRoot() {
        try {
            File[] dirs = new File("/storage").listFiles();
            if (dirs == null) return null;
            for (int i = 0; i < dirs.length; i++) {
                String n = dirs[i].getName();
                if (n.equals("emulated") || n.equals("self")) continue;
                if (dirs[i].isDirectory() && dirs[i].canWrite()) return dirs[i].getAbsolutePath();
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    public static boolean hasSdCard() {
        return sdCardRoot() != null;
    }

    public static String get(Context c, String key) {
        String def = defaultFor(c, key);
        String v = p(c).getString(key, null);
        if (v == null || v.trim().length() == 0) return def;
        return v;
    }

    public static void set(Context c, String key, String value) {
        if (value == null || value.trim().length() == 0) {
            p(c).edit().remove(key).apply();
        } else {
            p(c).edit().putString(key, value.trim()).apply();
        }
    }

    public static void reset(Context c, String key) {
        p(c).edit().remove(key).apply();
    }

    public static void resetAll(Context c) {
        p(c).edit().clear().apply();
    }

    public static String defaultFor(Context c, String key) {
        String root = defaultRoot(c);
        if (KEY_ROOT.equals(key)) return root;
        if (KEY_PROJECTS.equals(key)) return root + "/mysc";
        if (KEY_DATA.equals(key)) return root + "/data";
        if (KEY_JAVA.equals(key)) return root + "/data/<sc_id>/files/java";
        if (KEY_RESOURCE.equals(key)) return root + "/data/<sc_id>/files/resource";
        if (KEY_ASSETS.equals(key)) return root + "/data/<sc_id>/files/assets";
        if (KEY_LIBS.equals(key)) return root + "/data/<sc_id>/app/libs";
        if (KEY_ICONS.equals(key)) return root + "/resources/icons";
        if (KEY_KEYSTORE.equals(key)) return root + "/keystore";
        if (KEY_EXPORT.equals(key)) return root + "/export";
        if (KEY_TEMP.equals(key)) return root + "/temp";
        return root;
    }

    public static List<Item> items(Context c) {
        List<Item> out = new ArrayList<Item>();
        out.add(new Item(KEY_ROOT, "Base folder", "Sab paths isi ke andar bante hain"));
        out.add(new Item(KEY_PROJECTS, "Projects folder", "Project workspace (mysc)"));
        out.add(new Item(KEY_DATA, "Project data folder", "data/<sc_id> — logic, layout, files"));
        out.add(new Item(KEY_JAVA, "Java files folder", "files/java (generated + user java)"));
        out.add(new Item(KEY_RESOURCE, "Resource folder", "files/resource (layout, drawable, values)"));
        out.add(new Item(KEY_ASSETS, "Assets folder", "files/assets"));
        out.add(new Item(KEY_LIBS, "Libraries folder", "app/libs"));
        out.add(new Item(KEY_ICONS, "Icons folder", "resources/icons"));
        out.add(new Item(KEY_KEYSTORE, "Keystore folder", "signing keys"));
        out.add(new Item(KEY_EXPORT, "Export folder", "exported projects and APKs"));
        out.add(new Item(KEY_TEMP, "Temp folder", "build temp / cache"));
        return out;
    }

    // ---- toggles ----
    public static boolean isAutoSave(Context c) {
        return p(c).getBoolean(KEY_AUTOSAVE, true);
    }

    public static void setAutoSave(Context c, boolean on) {
        p(c).edit().putBoolean(KEY_AUTOSAVE, on).apply();
    }

    public static boolean isVibrate(Context c) {
        return p(c).getBoolean(KEY_VIBRATE, true);
    }

    public static void setVibrate(Context c, boolean on) {
        p(c).edit().putBoolean(KEY_VIBRATE, on).apply();
    }

    public static boolean isSdCard(Context c) {
        return p(c).getBoolean(KEY_SD_CARD, false);
    }

    public static void setSdCard(Context c, boolean on) {
        p(c).edit().putBoolean(KEY_SD_CARD, on).apply();
    }

    /** Chhota helper: koi path valid folder hai ya nahi. */
    public static boolean isValid(String path) {
        try {
            if (path == null || path.trim().length() == 0) return false;
            return new File(path.replace("<sc_id>", "0")).exists()
                    || new File(path.replace("<sc_id>", "0")).mkdirs();
        } catch (Throwable t) {
            return false;
        }
    }
}
