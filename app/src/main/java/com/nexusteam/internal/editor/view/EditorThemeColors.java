package com.nexusteam.internal.editor.view;

import android.content.Context;
import android.util.Log;
import java.util.HashMap;
import java.util.Map;

/**
 * Colors for the fake status bar / toolbar of the view editor.
 * Same source as the exported app (colors.xml): ResourceManager colors, then the Material theme palette on top
 * (identical order to ProjectBuilder / ResourceManager.extractResources).
 */
public final class EditorThemeColors {

    public static final int DEFAULT_STATUS_BAR = -16743230;
    public static final int DEFAULT_TOOLBAR = -16740915;

    private EditorThemeColors() {}

    // Reading + JSON-parsing project_data on every onResume is what made the ViewBuilder
    // hang (then ANR) when coming back from the code editor: the file can be megabytes
    // (base64 resource_data). Cache it per project + file stamp.
    private static String cachedScId;
    private static long cachedStamp = -1L;
    private static Map<String, String> cachedColors;

    /** Drops the cache (call after My Project Settings saves colours). */
    public static void invalidate() {
        cachedScId = null;
        cachedStamp = -1L;
        cachedColors = null;
    }

    private static long projectDataStamp(String scId) {
        try {
            java.io.File f = new java.io.File("/storage/emulated/0/.blacklogics/data/" + scId, "project_data");
            return f.isFile() ? f.lastModified() : -1L;
        } catch (Throwable t) {
            return -1L;
        }
    }

    public static Map<String, String> load(Context context, String scId) {
        Map<String, String> out = new HashMap<String, String>();
        if (scId == null || scId.trim().length() == 0) return out;
        long stamp = projectDataStamp(scId);
        if (cachedColors != null && scId.equals(cachedScId) && stamp == cachedStamp) {
            out.putAll(cachedColors);
            return out;
        }
        try {
            com.nexusteam.blacklogics.generator.source.ResourceManager rm =
                    new com.nexusteam.blacklogics.generator.source.ResourceManager();
            rm.load(context, scId);
            try {
// REMOVED_LAYOUT_EDITOR:                 rm.setMaterialTheme(com.nexusteam.blacklogics.sdk.layouteditor.MaterialThemeConfig.load(scId));
            } catch (Throwable ignore) {
                // Material theme is optional
            }
            Map<String, String> colors = rm.getColors();
            if (colors != null) out.putAll(colors);
            // one line so a wrong colour is diagnosable from logcat: adb logcat -s BL_Theme
            Log.d("BL_Theme", "scId=" + scId
                    + " primary=" + out.get("colorPrimary")
                    + " dark=" + out.get("colorPrimaryDark"));
            cachedScId = scId;
            cachedStamp = stamp;
            cachedColors = new HashMap<String, String>(out);
        } catch (Throwable t) {
            Log.w("EditorThemeColors", "load failed for scId=" + scId, t);
        }
        return out;
    }

    /** "#RRGGBB" / "#AARRGGBB" / "RRGGBB" -> color int, fallback when missing or invalid. */
    public static int parse(String value, int fallback) {
        if (value == null) return fallback;
        try {
            String c = value.trim();
            if (c.length() == 0) return fallback;
            if (!c.startsWith("#")) c = "#" + c;
            return android.graphics.Color.parseColor(c);
        } catch (Throwable t) {
            return fallback;
        }
    }

    public static int darken(int color, float factor) {
        int a = (color >>> 24) & 0xFF;
        int r = Math.round(((color >> 16) & 0xFF) * factor);
        int g = Math.round(((color >> 8) & 0xFF) * factor);
        int b = Math.round((color & 0xFF) * factor);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    /** Readable text color (white / near black) on the given background. */
    public static int onColorFor(int background) {
        int r = (background >> 16) & 0xFF;
        int g = (background >> 8) & 0xFF;
        int b = background & 0xFF;
        double lum = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0;
        return lum > 0.6 ? 0xFF212121 : 0xFFFFFFFF;
    }
}
