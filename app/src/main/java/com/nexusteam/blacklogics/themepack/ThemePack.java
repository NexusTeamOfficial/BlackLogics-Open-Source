package com.nexusteam.blacklogics.themepack;

import android.graphics.Color;
import android.util.Log;

import org.json.JSONObject;

import java.io.File;
import java.util.HashMap;
import java.util.Iterator;

/**
 * Ek downloaded theme pack. Iske andar colours, editor colours, icons, fonts aur lottie
 * animations ke path hote hain (theme.json se parse hote hain).
 *
 * Pack folder structure (filesDir/theme_packs/&lt;id&gt;/&lt;version&gt;/):
 *   theme.json
 *   icons/&lt;name&gt;.png|webp
 *   fonts/&lt;name&gt;.ttf|otf
 *   lottie/&lt;name&gt;.json
 */
public class ThemePack {

    private static final String TAG = "ThemePack";

    public final String id;
    public final String name;
    public final int version;
    public final File dir;

    private final HashMap<String, Integer> colors = new HashMap<String, Integer>();
    private final HashMap<String, Integer> editorColors = new HashMap<String, Integer>();
    private final HashMap<String, String> icons = new HashMap<String, String>();
    private final HashMap<String, String> fonts = new HashMap<String, String>();
    private final HashMap<String, String> lottie = new HashMap<String, String>();
    private final HashMap<String, Boolean> effects = new HashMap<String, Boolean>();

    ThemePack(String id, String name, int version, File dir) {
        this.id = id == null ? "" : id;
        this.name = name == null || name.length() == 0 ? this.id : name;
        this.version = version;
        this.dir = dir;
    }

    /** theme.json ko parse karke ThemePack banata hai. File na mile / galat ho to null. */
    public static ThemePack load(File dir, String fallbackId, int fallbackVersion) {
        try {
            if (dir == null) return null;
            File jsonFile = new File(dir, "theme.json");
            String text = ThemePackFiles.readText(jsonFile);
            if (text == null) {
                Log.w(TAG, "theme.json missing in " + dir);
                return null;
            }
            JSONObject o = new JSONObject(text);
            String id = o.optString("id", fallbackId);
            String name = o.optString("name", id);
            int version = o.optInt("version", fallbackVersion);
            ThemePack p = new ThemePack(id, name, version, dir);
            readColorMap(o.optJSONObject("colors"), p.colors);
            readColorMap(o.optJSONObject("editor"), p.editorColors);
            readPathMap(o.optJSONObject("icons"), p.icons);
            readPathMap(o.optJSONObject("fonts"), p.fonts);
            readPathMap(o.optJSONObject("lottie"), p.lottie);
            readBoolMap(o.optJSONObject("effects"), p.effects);
            return p;
        } catch (Throwable t) {
            Log.e(TAG, "ThemePack.load failed " + dir, t);
            return null;
        }
    }

    private static void readColorMap(JSONObject src, HashMap<String, Integer> dst) {
        if (src == null) return;
        Iterator<String> it = src.keys();
        while (it.hasNext()) {
            String k = it.next();
            Integer c = parseColor(src.optString(k, null));
            if (c != null) dst.put(k, c);
        }
    }

    private static void readPathMap(JSONObject src, HashMap<String, String> dst) {
        if (src == null) return;
        Iterator<String> it = src.keys();
        while (it.hasNext()) {
            String k = it.next();
            String v = src.optString(k, null);
            if (v != null && v.trim().length() > 0) dst.put(k, v.trim());
        }
    }

    private static void readBoolMap(JSONObject src, HashMap<String, Boolean> dst) {
        if (src == null) return;
        Iterator<String> it = src.keys();
        while (it.hasNext()) {
            String k = it.next();
            dst.put(k, Boolean.valueOf(src.optBoolean(k, true)));
        }
    }

    /** effects.snow / effects.christmas jaise on-off switches. */
    public boolean effect(String key, boolean fallback) {
        Boolean v = effects.get(key);
        return v == null ? fallback : v.booleanValue();
    }

    /** "#RRGGBB", "#AARRGGBB", "0xAARRGGBB" ya decimal — sab chalta hai. */
    static Integer parseColor(String s) {
        if (s == null) return null;
        String t = s.trim();
        if (t.length() == 0) return null;
        try {
            if (t.charAt(0) == '#') return Integer.valueOf(Color.parseColor(t));
            if (t.startsWith("0x") || t.startsWith("0X")) {
                return Integer.valueOf((int) Long.parseLong(t.substring(2), 16));
            }
            return Integer.valueOf((int) Long.parseLong(t));
        } catch (Throwable ignore) {
            return null;
        }
    }

    // ------------------------------------------------------------------
    // Colours
    // ------------------------------------------------------------------

    public int color(String key, int fallback) {
        Integer v = colors.get(key);
        return v == null ? fallback : v.intValue();
    }

    public boolean hasColor(String key) {
        return colors.containsKey(key);
    }

    public int editorColor(String key, int fallback) {
        Integer v = editorColors.get(key);
        return v == null ? fallback : v.intValue();
    }

    public boolean hasEditorColor(String key) {
        return editorColors.containsKey(key);
    }

    // ------------------------------------------------------------------
    // Files (icon / font / lottie)
    // ------------------------------------------------------------------

    public File iconFile(String key) {
        return resolve(icons.get(key));
    }

    public File fontFile(String key) {
        return resolve(fonts.get(key));
    }

    public File lottieFile(String key) {
        return resolve(lottie.get(key));
    }

    private File resolve(String relPath) {
        if (relPath == null || dir == null) return null;
        try {
            File f = new File(dir, relPath);
            return f.exists() ? f : null;
        } catch (Throwable t) {
            return null;
        }
    }

    public String toString() {
        return "ThemePack{" + id + " v" + version + "}";
    }
}
