package com.nexusteam.blacklogics.sdk.layouteditor;

import android.content.Context;
import android.graphics.Color;
import android.util.Log;

import com.nexusteam.blacklogics.generator.source.ResourceManager;
import com.nexusteam.internal.mc;

import java.util.HashMap;
import java.util.Map;

/**
 * Single bridge between the two places a project keeps its theme colours:
 *
 * <pre>
 *   Material Manager  ->  MaterialThemeConfig  ->  "material_theme_data" (project_data)
 *   Material theme    ->  ResourceManager      ->  "resource_data"      (project_data)
 *                                                  + project map ints (color_primary, color_accent, …)
 *                                                  -> colors.xml / styles.xml
 * </pre>
 *
 * Before this class the two stores drifted apart: Project Settings wrote the five
 * legacy colours into resource_data, Material Manager wrote its own palette into
 * material_theme_data, and colors.xml was generated from whichever ran last.
 *
 * Rules enforced here:
 * <ul>
 *   <li>The Material Manager palette is the source of truth for the roles
 *       (colorPrimary, colorSecondary, containers, …).</li>
 *   <li>The five legacy colours (colorPrimary, colorPrimaryDark, colorAccent,
 *       colorControlHighlight, colorControlNormal) are a <b>projection</b> of those
 *       roles and are re-derived by {@link #syncAliases(MaterialThemeConfig)}.</li>
 *   <li>Editing a legacy colour from either screen writes through to its role, so
 *       the M3 palette stays consistent.</li>
 * </ul>
 */
public final class MaterialColorSync {

    private static final String TAG = "MaterialColorSync";

    // ---- legacy (Material 2 style) colour names written to colors.xml ----

    public static final String KEY_PRIMARY = "colorPrimary";
    public static final String KEY_PRIMARY_DARK = "colorPrimaryDark";
    public static final String KEY_ACCENT = "colorAccent";
    public static final String KEY_CONTROL_HIGHLIGHT = "colorControlHighlight";
    public static final String KEY_CONTROL_NORMAL = "colorControlNormal";
    public static final String KEY_BACKGROUND = "colorBackground";

    /**
     * Legacy colours in the exact order MyProjectSettingActivity keeps them
     * (its int[] j). {@link #legacyColors(MaterialThemeConfig)} returns ints in
     * this same order so both sides line up index for index.
     */
    public static final String[] LEGACY_KEYS = {
            KEY_ACCENT, KEY_PRIMARY, KEY_PRIMARY_DARK, KEY_CONTROL_HIGHLIGHT, KEY_CONTROL_NORMAL
    };

    /** Project-map keys (int ARGB) that mirror {@link #LEGACY_KEYS}, same order. */
    public static final String[] PROJECT_KEYS = {
            "color_accent", "color_primary", "color_primary_dark",
            "color_control_highlight", "color_control_normal"
    };

    private static final String FALLBACK_PRIMARY = "#FF6750A4";
    private static final float PRIMARY_DARK_FACTOR = 0.72f;

    private MaterialColorSync() {
    }

    // ------------------------------------------------------------------ aliases

    /**
     * Which Material 3 role feeds a legacy colour. {@code null} means the legacy
     * key is its own role (colorPrimary, colorPrimaryDark, colorBackground).
     */
    public static String roleForAlias(String legacyKey) {
        if (legacyKey == null) return null;
        if (KEY_ACCENT.equals(legacyKey)) return "colorSecondary";
        if (KEY_CONTROL_HIGHLIGHT.equals(legacyKey)) return "colorSecondaryContainer";
        if (KEY_CONTROL_NORMAL.equals(legacyKey)) return KEY_PRIMARY;
        return null;
    }

    /**
     * Re-derive the legacy colours from the Material 3 roles (role -> alias).
     * Safe to call any number of times; it only rewrites the alias keys.
     */
    public static void syncAliases(MaterialThemeConfig cfg) {
        if (cfg == null) return;
        Map<String, String> c = cfg.getColors();

        String primary = valueOf(c, KEY_PRIMARY, FALLBACK_PRIMARY);
        String secondary = valueOf(c, "colorSecondary", primary);
        String secondaryContainer = valueOf(c, "colorSecondaryContainer",
                valueOf(c, "colorPrimaryContainer", primary));

        c.put(KEY_PRIMARY, primary);
        if (!c.containsKey(KEY_PRIMARY_DARK)) {
            c.put(KEY_PRIMARY_DARK, shade(primary, PRIMARY_DARK_FACTOR));
        }
        c.put(KEY_ACCENT, secondary);
        c.put(KEY_CONTROL_HIGHLIGHT, secondaryContainer);
        c.put(KEY_CONTROL_NORMAL, primary);
        if (!c.containsKey(KEY_BACKGROUND)) {
            c.put(KEY_BACKGROUND, valueOf(c, "colorSurface", "#FFFFFBFE"));
        }
    }

    // ------------------------------------------------------------------ read side

    /**
     * The five legacy colours of a palette as ARGB ints, in
     * {@link #LEGACY_KEYS} order (accent, primary, primaryDark,
     * controlHighlight, controlNormal).
     */
    public static int[] legacyColors(MaterialThemeConfig cfg) {
        if (cfg == null) return null;
        syncAliases(cfg);
        Map<String, String> c = cfg.getColors();
        int[] out = new int[LEGACY_KEYS.length];
        for (int i = 0; i < LEGACY_KEYS.length; i++) {
            out[i] = argb(valueOf(c, LEGACY_KEYS[i], FALLBACK_PRIMARY));
        }
        return out;
    }

    /**
     * The colours Project Settings should display, taken from the Material
     * Manager palette. Returns {@code null} when the project has no saved /
     * enabled Material theme, so the caller keeps whatever it already had.
     */
    public static int[] projectColors(String scId) {
        try {
            if (!MaterialThemeConfig.hasSavedConfig(scId)) return null;
            MaterialThemeConfig cfg = MaterialThemeConfig.load(scId);
            if (cfg == null || !cfg.isEnabled()) return null;
            return legacyColors(cfg);
        } catch (Throwable t) {
            Log.w(TAG, "projectColors failed", t);
            return null;
        }
    }

    /**
     * Background colour for the project's theme: the palette's colorBackground
     * when a Material theme exists, otherwise the Material 3 light surface.
     */
    public static String backgroundColor(String scId) {
        try {
            if (MaterialThemeConfig.hasSavedConfig(scId)) {
                MaterialThemeConfig cfg = MaterialThemeConfig.load(scId);
                if (cfg != null && cfg.isEnabled()) {
                    syncAliases(cfg);
                    String v = cfg.getColors().get(KEY_BACKGROUND);
                    if (v != null && !v.trim().isEmpty()) return normalize(v);
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "backgroundColor failed", t);
        }
        return "#FFFFFBFE";
    }

    // ------------------------------------------------------------------ write side

    /**
     * Material Manager -> project map. Copies the five legacy colours as ints into
     * the project row so Project Settings (and anything else reading
     * color_primary / color_accent / …) shows the same colours.
     */
    public static void pushToProjectMap(String scId, MaterialThemeConfig cfg) {
        if (cfg == null || !cfg.isEnabled()) return;
        if (scId == null || scId.trim().isEmpty()) return;
        try {
            int[] colors = legacyColors(cfg);
            if (colors == null) return;
            HashMap<String, Object> map = mc.a(scId);
            if (map == null) map = new HashMap<String, Object>();
            for (int i = 0; i < PROJECT_KEYS.length && i < colors.length; i++) {
                map.put(PROJECT_KEYS[i], Integer.valueOf(colors[i]));
            }
            mc.b(scId, map);
        } catch (Throwable t) {
            Log.w(TAG, "pushToProjectMap failed", t);
        }
    }

    /**
     * Material Manager -> ResourceManager. Loads the project's existing
     * resource_data first so strings / styles / dimens survive, then applies the
     * palette and saves. colors.xml is generated from this map, so the generated
     * theme now matches the Material Manager screen exactly.
     */
    public static void pushToResourceManager(Context ctx, String scId, MaterialThemeConfig cfg) {
        if (cfg == null || !cfg.isEnabled()) return;
        if (scId == null || scId.trim().isEmpty()) return;
        try {
            ResourceManager rm = new ResourceManager();
            rm.load(ctx, scId);
            rm.setMaterialTheme(cfg);
            rm.save(ctx, scId);
        } catch (Throwable t) {
            Log.w(TAG, "pushToResourceManager failed", t);
        }
    }

    /** Everything Material Manager writes when the user hits save. */
    public static void pushAll(Context ctx, String scId, MaterialThemeConfig cfg) {
        if (cfg == null) return;
        syncAliases(cfg);
        pushToResourceManager(ctx, scId, cfg);
        pushToProjectMap(scId, cfg);
    }

    /**
     * Project Settings -> Material Manager. Called after Project Settings saves
     * its five colours, so the palette in Material Manager moves with them
     * instead of showing stale values.
     *
     * @param colors ARGB ints in {@link #LEGACY_KEYS} order.
     */
    public static void storeProjectColors(String scId, int[] colors) {
        if (scId == null || scId.trim().isEmpty()) return;
        if (colors == null || colors.length < LEGACY_KEYS.length) return;
        try {
            MaterialThemeConfig cfg = MaterialThemeConfig.load(scId);
            if (cfg == null) cfg = new MaterialThemeConfig();

            String primaryHex = hex(colors[1]);
            cfg.setSeedColor(primaryHex);
            cfg.setColorSynced(KEY_PRIMARY, primaryHex);
            cfg.setColorSynced(KEY_PRIMARY_DARK, hex(colors[2]));
            cfg.setColorSynced(KEY_ACCENT, hex(colors[0]));
            cfg.setColorSynced(KEY_CONTROL_HIGHLIGHT, hex(colors[3]));
            // colorControlNormal always follows colorPrimary, so it is not stored
            // separately; syncAliases() has already derived it.
            syncAliases(cfg);
            cfg.save(scId);
        } catch (Throwable t) {
            Log.w(TAG, "storeProjectColors failed", t);
        }
    }

    /**
     * First open of Material Manager for a project that never had a palette:
     * adopt the colours Project Settings already stored, so the manager does not
     * show the stock palette over the user's real theme.
     *
     * @return true when something was adopted.
     */
    public static boolean adoptProjectColors(String scId, MaterialThemeConfig cfg) {
        if (cfg == null || scId == null || scId.trim().isEmpty()) return false;
        try {
            HashMap<String, Object> map = mc.a(scId);
            if (map == null) return false;
            Object rawPrimary = map.get(PROJECT_KEYS[1]);
            if (!(rawPrimary instanceof Number)) return false;

            int primary = ((Number) rawPrimary).intValue();
            String primaryHex = hex(primary);

            cfg.setSeedColor(primaryHex);
            cfg.generateFromSeed(primaryHex);

            cfg.setColorSynced(KEY_PRIMARY, primaryHex);
            cfg.setColorSynced(KEY_PRIMARY_DARK, hex(intOf(map, PROJECT_KEYS[2], primary)));
            cfg.setColorSynced(KEY_ACCENT, hex(intOf(map, PROJECT_KEYS[0], primary)));
            cfg.setColorSynced(KEY_CONTROL_HIGHLIGHT, hex(intOf(map, PROJECT_KEYS[3], primary)));
            syncAliases(cfg);
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "adoptProjectColors failed", t);
            return false;
        }
    }

    // ------------------------------------------------------------------ helpers

    private static String valueOf(Map<String, String> map, String key, String fallback) {
        if (map == null) return fallback;
        String v = map.get(key);
        return (v == null || v.trim().isEmpty()) ? fallback : v;
    }

    private static int intOf(Map<String, Object> map, String key, int fallback) {
        if (map == null) return fallback;
        Object v = map.get(key);
        if (v instanceof Number) return ((Number) v).intValue();
        if (v instanceof String) {
            try {
                return Color.parseColor((String) v);
            } catch (Throwable ignored) {
                return fallback;
            }
        }
        return fallback;
    }

    /** Multiply the HSV value of a colour (keeps hue + saturation). */
    public static String shade(String hex, float factor) {
        try {
            int argb = Color.parseColor(normalize(hex));
            float[] hsv = new float[3];
            Color.colorToHSV(argb, hsv);
            hsv[2] = Math.max(0f, Math.min(1f, hsv[2] * factor));
            return hex(Color.HSVToColor(hsv));
        } catch (Throwable t) {
            return normalize(hex);
        }
    }

    public static String hex(int argb) {
        return String.format("#FF%06X", 0xFFFFFF & argb).toUpperCase();
    }

    public static int argb(String hex) {
        try {
            return Color.parseColor(normalize(hex));
        } catch (Throwable t) {
            return 0xFF6750A4;
        }
    }

    /** Same normalisation MaterialThemeConfig / ResourceManager use. */
    public static String normalize(String color) {
        if (color == null) return "#FF000000";
        String c = color.trim();
        if (!c.startsWith("#")) c = "#" + c;
        if (c.length() == 7) c = "#FF" + c.substring(1);
        if (c.length() == 4) {
            char r = c.charAt(1), g = c.charAt(2), b = c.charAt(3);
            c = "#FF" + r + r + g + g + b + b;
        }
        return c.toUpperCase();
    }
}
