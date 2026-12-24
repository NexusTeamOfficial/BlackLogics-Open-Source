package com.nexusteam.blacklogics.sdk.layouteditor;

import android.util.Base64;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Project-level Material theme configuration.
 *
 * Stored inside:
 *   /storage/emulated/0/.blacklogics/data/&lt;sc_id&gt;/logic
 * under key "material_theme_data" (Base64 JSON).
 *
 * Used by ResourceManager to pick AppTheme parent + emit M3 color tokens.
 */
public class MaterialThemeConfig {

    private static final String TAG = "MaterialThemeConfig";
    private static final String BASE = "/storage/emulated/0/.blacklogics/data/";
    private static final String KEY = "material_theme_data";

    /** Material 2 / Material 3 theme families. */
    public static final String FAMILY_MATERIAL2 = "material2";
    public static final String FAMILY_MATERIAL3 = "material3";

    /** Light / Dark / DayNight. */
    public static final String MODE_LIGHT = "light";
    public static final String MODE_DARK = "dark";
    public static final String MODE_DAYNIGHT = "daynight";

    /** Predefined Material parents (AndroidX / Material Components). */
    public static final String[] MATERIAL3_PARENTS = {
            "Theme.Material3.Light.NoActionBar",
            "Theme.Material3.Dark.NoActionBar",
            "Theme.Material3.DayNight.NoActionBar",
            "Theme.Material3.Light",
            "Theme.Material3.Dark",
            "Theme.Material3.DayNight",
            "Theme.Material3.DynamicColors.Light.NoActionBar",
            "Theme.Material3.DynamicColors.Dark.NoActionBar",
            "Theme.Material3.DynamicColors.DayNight.NoActionBar"
    };

    public static final String[] MATERIAL2_PARENTS = {
            "Theme.MaterialComponents.Light.NoActionBar",
            "Theme.MaterialComponents.Dark.NoActionBar",
            "Theme.MaterialComponents.DayNight.NoActionBar",
            "Theme.MaterialComponents.Light",
            "Theme.MaterialComponents.Dark",
            "Theme.MaterialComponents.DayNight",
            "Theme.MaterialComponents.Light.DarkActionBar",
            "Theme.MaterialComponents.Bridge"
    };

    /** Default M3 seed palette (Indigo / Pink style, matches ResourceManager defaults). */
    public static final Map<String, String> DEFAULT_M3_COLORS = new LinkedHashMap<String, String>();

    static {
        DEFAULT_M3_COLORS.put("colorPrimary", "#FF6750A4");
        DEFAULT_M3_COLORS.put("colorOnPrimary", "#FFFFFFFF");
        DEFAULT_M3_COLORS.put("colorPrimaryContainer", "#FFEADDFF");
        DEFAULT_M3_COLORS.put("colorOnPrimaryContainer", "#FF21005D");
        DEFAULT_M3_COLORS.put("colorSecondary", "#FF625B71");
        DEFAULT_M3_COLORS.put("colorOnSecondary", "#FFFFFFFF");
        DEFAULT_M3_COLORS.put("colorSecondaryContainer", "#FFE8DEF8");
        DEFAULT_M3_COLORS.put("colorOnSecondaryContainer", "#FF1D192B");
        DEFAULT_M3_COLORS.put("colorTertiary", "#FF7D5260");
        DEFAULT_M3_COLORS.put("colorOnTertiary", "#FFFFFFFF");
        DEFAULT_M3_COLORS.put("colorTertiaryContainer", "#FFFFD8E4");
        DEFAULT_M3_COLORS.put("colorOnTertiaryContainer", "#FF31111D");
        DEFAULT_M3_COLORS.put("colorError", "#FFB3261E");
        DEFAULT_M3_COLORS.put("colorOnError", "#FFFFFFFF");
        DEFAULT_M3_COLORS.put("colorErrorContainer", "#FFF9DEDC");
        DEFAULT_M3_COLORS.put("colorOnErrorContainer", "#FF410E0B");
        DEFAULT_M3_COLORS.put("colorBackground", "#FFFFFBFE");
        DEFAULT_M3_COLORS.put("colorOnBackground", "#FF1C1B1F");
        DEFAULT_M3_COLORS.put("colorSurface", "#FFFFFBFE");
        DEFAULT_M3_COLORS.put("colorOnSurface", "#FF1C1B1F");
        DEFAULT_M3_COLORS.put("colorSurfaceVariant", "#FFE7E0EC");
        DEFAULT_M3_COLORS.put("colorOnSurfaceVariant", "#FF49454F");
        DEFAULT_M3_COLORS.put("colorOutline", "#FF79747E");
        DEFAULT_M3_COLORS.put("colorOutlineVariant", "#FFCAC4D0");
        DEFAULT_M3_COLORS.put("colorInverseSurface", "#FF313033");
        DEFAULT_M3_COLORS.put("colorInverseOnSurface", "#FFF4EFF4");
        DEFAULT_M3_COLORS.put("colorInversePrimary", "#FFD0BCFF");
        // legacy aliases used by ResourceManager / generators
        DEFAULT_M3_COLORS.put("colorPrimaryDark", "#FF4F378B");
        DEFAULT_M3_COLORS.put("colorAccent", "#FF625B71");
        DEFAULT_M3_COLORS.put("colorControlHighlight", "#FFE8DEF8");
        DEFAULT_M3_COLORS.put("colorControlNormal", "#FF6750A4");
    }

    // ---------- instance state ----------

    private String family = FAMILY_MATERIAL3;          // material2 | material3
    private String mode = MODE_DAYNIGHT;               // light | dark | daynight
    private String parentTheme = "Theme.Material3.DayNight.NoActionBar";
    private boolean useDynamicColors = false;
    /** Draw behind the system bars (generated activities call _enableEdgeToEdge / _applyWindowInsets). */
    private boolean edgeToEdge = true;
    private boolean enabled = true;
    /**
     * true: XML generator hex ki jagah theme attribute (?attr/colorPrimary ...) likhta hai,
     * taaki light / dark / DayNight me colour apne aap badle. false: purana behaviour (hex).
     */
    private boolean colorAttrs = false;
    /** Seed color used to generate the full Material palette (ARGB hex). */
    private String seedColor = "#FF6750A4";
    private Map<String, String> colors = new LinkedHashMap<String, String>(DEFAULT_M3_COLORS);
    private Map<String, String> customStyles = new LinkedHashMap<String, String>();

    public MaterialThemeConfig() {
        // defaults already set
    }

    // ---------- getters / setters ----------

    public boolean isEnabled() { return enabled; }
    public MaterialThemeConfig setEnabled(boolean v) { this.enabled = v; return this; }

    public String getFamily() { return family; }
    public MaterialThemeConfig setFamily(String v) {
        this.family = (v == null || v.trim().isEmpty()) ? FAMILY_MATERIAL3 : v.trim().toLowerCase();
        return this;
    }

    public String getMode() { return mode; }
    public MaterialThemeConfig setMode(String v) {
        this.mode = (v == null || v.trim().isEmpty()) ? MODE_DAYNIGHT : v.trim().toLowerCase();
        return this;
    }

    public String getParentTheme() { return parentTheme; }
    public MaterialThemeConfig setParentTheme(String v) {
        this.parentTheme = (v == null || v.trim().isEmpty())
                ? "Theme.Material3.DayNight.NoActionBar" : v.trim();
        return this;
    }

    public boolean isEdgeToEdge() { return edgeToEdge; }
    public MaterialThemeConfig setEdgeToEdge(boolean v) {
        this.edgeToEdge = v;
        return this;
    }

    public boolean isColorAttrs() { return colorAttrs; }
    public MaterialThemeConfig setColorAttrs(boolean v) {
        this.colorAttrs = v;
        return this;
    }

    public boolean isUseDynamicColors() { return useDynamicColors; }
    public MaterialThemeConfig setUseDynamicColors(boolean v) {
        this.useDynamicColors = v;
        if (v) {
            // Prefer DynamicColors parent when enabled
            syncDynamicParent();
        }
        return this;
    }

    public String getSeedColor() {
        return seedColor == null ? "#FF6750A4" : seedColor;
    }

    public MaterialThemeConfig setSeedColor(String hex) {
        this.seedColor = normalizeColor(hex);
        return this;
    }

    /**
     * Generate a full M3-style palette from {@link #seedColor} and replace {@link #colors}.
     * Uses HSV shifts for primary / secondary / tertiary + fixed neutral / error roles.
     */
    public MaterialThemeConfig generateFromSeed() {
        return generateFromSeed(getSeedColor());
    }

    public MaterialThemeConfig generateFromSeed(String seedHex) {
        this.seedColor = normalizeColor(seedHex);
        this.colors = buildPaletteFromSeed(this.seedColor);
        MaterialColorSync.syncAliases(this);
        return this;
    }

    /** Pick a random vivid seed and regenerate the palette. */
    public MaterialThemeConfig randomSeed() {
        java.util.Random r = new java.util.Random();
        // Prefer saturated mid-lightness hues for usable Material seeds
        float h = r.nextFloat() * 360f;
        float s = 0.55f + r.nextFloat() * 0.35f; // 0.55–0.90
        float v = 0.55f + r.nextFloat() * 0.30f; // 0.55–0.85
        int rgb = android.graphics.Color.HSVToColor(new float[]{h, s, v});
        String hex = String.format("#FF%06X", (0xFFFFFF & rgb));
        return generateFromSeed(hex);
    }

    /** Switch parentTheme to / from DynamicColors variant based on flag + mode. */
    public void syncDynamicParent() {
        if (!useDynamicColors) return;
        if (!FAMILY_MATERIAL3.equals(family)) return;
        String m = mode == null ? MODE_DAYNIGHT : mode;
        if (MODE_LIGHT.equals(m)) {
            parentTheme = "Theme.Material3.DynamicColors.Light.NoActionBar";
        } else if (MODE_DARK.equals(m)) {
            parentTheme = "Theme.Material3.DynamicColors.Dark.NoActionBar";
        } else {
            parentTheme = "Theme.Material3.DynamicColors.DayNight.NoActionBar";
        }
    }

    public Map<String, String> getColors() {
        if (colors == null) colors = new LinkedHashMap<String, String>();
        return colors;
    }

    public MaterialThemeConfig setColor(String name, String value) {
        if (name == null || name.trim().isEmpty()) return this;
        if (colors == null) colors = new LinkedHashMap<String, String>();
        colors.put(name.trim(), normalizeColor(value));
        return this;
    }

    public MaterialThemeConfig setColors(Map<String, String> map) {
        if (map == null) return this;
        if (colors == null) colors = new LinkedHashMap<String, String>();
        for (Map.Entry<String, String> e : map.entrySet()) {
            if (e.getKey() != null) colors.put(e.getKey(), normalizeColor(e.getValue()));
        }
        MaterialColorSync.syncAliases(this);
        return this;
    }

    /**
     * Colour edit that keeps the two views of the same theme in step.
     *
     * <ul>
     *   <li>Legacy alias keys (colorAccent, colorControlHighlight,
     *       colorControlNormal) are written through to the Material role that
     *       feeds them, so the M3 palette never contradicts the legacy colour.</li>
     *   <li>Editing colorPrimary also refreshes colorPrimaryDark.</li>
     *   <li>Everything else is stored as given, then the aliases are re-derived.</li>
     * </ul>
     */
    public MaterialThemeConfig setColorSynced(String name, String value) {
        if (name == null || name.trim().isEmpty()) return this;
        String key = name.trim();
        String v = normalizeColor(value);

        String role = MaterialColorSync.roleForAlias(key);
        String target = (role == null) ? key : role;

        setColor(target, v);
        if (MaterialColorSync.KEY_PRIMARY.equals(target)) {
            // keep the dark / status bar colour in step with primary
            setColor(MaterialColorSync.KEY_PRIMARY_DARK, MaterialColorSync.shade(v, 0.72f));
        }
        MaterialColorSync.syncAliases(this);
        return this;
    }

    /** Remove a colour role and re-derive the legacy aliases. */
    public MaterialThemeConfig removeColor(String name) {
        if (name == null) return this;
        if (colors != null) colors.remove(name.trim());
        MaterialColorSync.syncAliases(this);
        return this;
    }

    /** Re-derive colorPrimaryDark / colorAccent / colorControl* from the M3 roles. */
    public MaterialThemeConfig syncAliases() {
        MaterialColorSync.syncAliases(this);
        return this;
    }

    public Map<String, String> getCustomStyles() {
        if (customStyles == null) customStyles = new LinkedHashMap<String, String>();
        return customStyles;
    }

    public MaterialThemeConfig setCustomStyle(String name, String parent) {
        if (name == null || name.trim().isEmpty()) return this;
        if (customStyles == null) customStyles = new LinkedHashMap<String, String>();
        customStyles.put(name.trim(), parent == null ? "" : parent.trim());
        return this;
    }

    public MaterialThemeConfig removeCustomStyle(String name) {
        if (customStyles != null && name != null) customStyles.remove(name);
        return this;
    }

    // ---------- resolve parent for ResourceManager ----------

    /**
     * Returns the parent style name for AppTheme / NoActionBar / Debug variants.
     * @param styleName e.g. "AppTheme", "AppTheme.NoActionBar", "FullScreen", "AppTheme.DebugActivity"
     * @return parent string, or null if this config should be ignored
     */
    public String resolveParent(String styleName) {
        if (!enabled || parentTheme == null || parentTheme.isEmpty()) return null;

        String base = parentTheme;
        boolean wantsNoActionBar = "AppTheme.NoActionBar".equals(styleName)
                || "NoActionBar".equals(styleName)
                || "FullScreen".equals(styleName)
                || "NoStatusBar".equals(styleName)
                || "AppTheme".equals(styleName); // AppTheme itself becomes NoActionBar when chrome is custom

        boolean wantsDarkActionBar = "AppTheme.DebugActivity".equals(styleName);

        if (wantsDarkActionBar) {
            // prefer DarkActionBar variant of the same family
            if (base.contains("Material3")) {
                if (base.contains("DayNight")) return "Theme.Material3.DayNight";
                if (base.contains("Dark")) return "Theme.Material3.Dark";
                return "Theme.Material3.Light";
            }
            if (base.contains("MaterialComponents")) {
                if (base.contains("DayNight")) return "Theme.MaterialComponents.DayNight.DarkActionBar";
                if (base.contains("Dark")) return "Theme.MaterialComponents.Dark.DarkActionBar";
                return "Theme.MaterialComponents.Light.DarkActionBar";
            }
            return base;
        }

        if (wantsNoActionBar) {
            if (base.endsWith(".NoActionBar")) return base;
            // strip trailing .Light / .Dark etc and append .NoActionBar if possible
            if (base.contains("Material3")) {
                if (base.contains("DynamicColors")) {
                    if (base.contains("DayNight")) return "Theme.Material3.DynamicColors.DayNight.NoActionBar";
                    if (base.contains("Dark")) return "Theme.Material3.DynamicColors.Dark.NoActionBar";
                    return "Theme.Material3.DynamicColors.Light.NoActionBar";
                }
                if (base.contains("DayNight")) return "Theme.Material3.DayNight.NoActionBar";
                if (base.contains("Dark")) return "Theme.Material3.Dark.NoActionBar";
                return "Theme.Material3.Light.NoActionBar";
            }
            if (base.contains("MaterialComponents")) {
                if (base.contains("DayNight")) return "Theme.MaterialComponents.DayNight.NoActionBar";
                if (base.contains("Dark")) return "Theme.MaterialComponents.Dark.NoActionBar";
                return "Theme.MaterialComponents.Light.NoActionBar";
            }
            return base + (base.endsWith("NoActionBar") ? "" : ".NoActionBar");
        }

        return base;
    }

    // ---------- persistence ----------

    public static MaterialThemeConfig load(String scId) {
        MaterialThemeConfig cfg = new MaterialThemeConfig();
        if (scId == null || scId.trim().isEmpty()) return cfg;
        try {
            File logic = new File(BASE + scId.trim() + "/project_data");
            if (!logic.exists()) return cfg;
            String raw = new String(Files.readAllBytes(logic.toPath()), StandardCharsets.UTF_8);
            if (raw.trim().isEmpty()) return cfg;
            JSONObject root = new JSONObject(raw);
            if (!root.has(KEY)) return cfg;
            String encoded = root.optString(KEY, "");
            if (encoded == null || encoded.trim().isEmpty()) return cfg;
            String decoded = new String(Base64.decode(encoded.trim(), Base64.DEFAULT), StandardCharsets.UTF_8);
            Map<String, Object> data = new Gson().fromJson(decoded, new TypeToken<Map<String, Object>>(){}.getType());
            if (data == null) return cfg;

            if (data.get("enabled") instanceof Boolean) cfg.enabled = (Boolean) data.get("enabled");
            if (data.get("family") instanceof String) cfg.family = (String) data.get("family");
            if (data.get("mode") instanceof String) cfg.mode = (String) data.get("mode");
            if (data.get("parentTheme") instanceof String) cfg.parentTheme = (String) data.get("parentTheme");
            if (data.get("useDynamicColors") instanceof Boolean) cfg.useDynamicColors = (Boolean) data.get("useDynamicColors");
            if (data.get("edgeToEdge") instanceof Boolean) cfg.edgeToEdge = (Boolean) data.get("edgeToEdge");   // missing = on
            if (data.get("colorAttrs") instanceof Boolean) cfg.colorAttrs = (Boolean) data.get("colorAttrs");
            if (data.get("seedColor") instanceof String) cfg.seedColor = normalizeColor((String) data.get("seedColor"));

            Object cols = data.get("colors");
            if (cols instanceof Map) {
                cfg.colors = new LinkedHashMap<String, String>();
                for (Map.Entry<?, ?> e : ((Map<?, ?>) cols).entrySet()) {
                    if (e.getKey() != null && e.getValue() != null) {
                        cfg.colors.put(String.valueOf(e.getKey()), normalizeColor(String.valueOf(e.getValue())));
                    }
                }
            }

            Object styles = data.get("customStyles");
            if (styles instanceof Map) {
                cfg.customStyles = new LinkedHashMap<String, String>();
                for (Map.Entry<?, ?> e : ((Map<?, ?>) styles).entrySet()) {
                    if (e.getKey() != null) {
                        cfg.customStyles.put(String.valueOf(e.getKey()),
                                e.getValue() == null ? "" : String.valueOf(e.getValue()));
                    }
                }
            }
        } catch (Throwable t) {
            Log.e(TAG, "load failed for " + scId, t);
        }
        return cfg;
    }

    /** True when this project already has a saved Material theme (material_theme_data). */
    public static boolean hasSavedConfig(String scId) {
        if (scId == null || scId.trim().isEmpty()) return false;
        try {
            File logic = new File(BASE + scId.trim() + "/project_data");
            if (!logic.exists()) return false;
            String raw = new String(Files.readAllBytes(logic.toPath()), StandardCharsets.UTF_8);
            if (raw.trim().isEmpty()) return false;
            return new JSONObject(raw).has(KEY);
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * Save the palette and immediately push it into the project's theme colours
     * (resource_data + project map) so Project Settings and colors.xml agree.
     */
    public void save(String scId, android.content.Context ctx) {
        save(scId);
        MaterialColorSync.pushAll(ctx, scId, this);
    }

    public void save(String scId) {
        if (scId == null || scId.trim().isEmpty()) return;
        MaterialColorSync.syncAliases(this);
        try {
            File dir = new File(BASE + scId.trim());
            if (!dir.exists()) dir.mkdirs();
            File logic = new File(dir, "project_data");

            JSONObject root = new JSONObject();
            if (logic.exists()) {
                String existing = new String(Files.readAllBytes(logic.toPath()), StandardCharsets.UTF_8);
                if (existing != null && !existing.trim().isEmpty()) {
                    root = new JSONObject(existing);
                }
            }

            Map<String, Object> data = new HashMap<String, Object>();
            data.put("enabled", enabled);
            data.put("family", family);
            data.put("mode", mode);
            data.put("parentTheme", parentTheme);
            data.put("useDynamicColors", useDynamicColors);
            data.put("edgeToEdge", edgeToEdge);
            data.put("colorAttrs", colorAttrs);
            data.put("seedColor", getSeedColor());
            data.put("colors", getColors());
            data.put("customStyles", getCustomStyles());

            String json = new Gson().toJson(data);
            String encoded = Base64.encodeToString(json.getBytes(StandardCharsets.UTF_8), Base64.DEFAULT);
            root.put(KEY, encoded);

            FileOutputStream fos = new FileOutputStream(logic);
            try {
                fos.write(root.toString(2).getBytes(StandardCharsets.UTF_8));
            } finally {
                fos.close();
            }
        } catch (Throwable t) {
            Log.e(TAG, "save failed for " + scId, t);
        }
    }

    public MaterialThemeConfig resetToDefaults() {
        this.family = FAMILY_MATERIAL3;
        this.mode = MODE_DAYNIGHT;
        this.parentTheme = "Theme.Material3.DayNight.NoActionBar";
        this.useDynamicColors = false;
        this.edgeToEdge = true;
        this.enabled = true;
        this.colorAttrs = false;
        this.seedColor = "#FF6750A4";
        this.colors = new LinkedHashMap<String, String>(DEFAULT_M3_COLORS);
        this.customStyles = new LinkedHashMap<String, String>();
        MaterialColorSync.syncAliases(this);
        return this;
    }

    // ---------- palette generation ----------

    /**
     * Build a Material-style role map from a single seed.
     * Approximates HCT tonal roles with HSV: primary at seed, secondary +60°,
     * tertiary +120°, then light/dark variants for containers / on-colors.
     */
    public static Map<String, String> buildPaletteFromSeed(String seedHex) {
        Map<String, String> out = new LinkedHashMap<String, String>();
        int seed = parseColorSafe(seedHex, 0xFF6750A4);
        float[] hsv = new float[3];
        android.graphics.Color.colorToHSV(seed, hsv);

        // Primary family
        int primary = tone(hsv, 0f, 0.70f, 0.72f);
        int onPrimary = contrastOn(primary);
        int primaryContainer = tone(hsv, 0f, 0.35f, 0.92f);
        int onPrimaryContainer = tone(hsv, 0f, 0.55f, 0.22f);
        int primaryDark = tone(hsv, 0f, 0.65f, 0.42f);

        // Secondary (+60°)
        int secondary = tone(hsv, 60f, 0.28f, 0.45f);
        int onSecondary = contrastOn(secondary);
        int secondaryContainer = tone(hsv, 60f, 0.22f, 0.90f);
        int onSecondaryContainer = tone(hsv, 60f, 0.30f, 0.20f);

        // Tertiary (+120°)
        int tertiary = tone(hsv, 120f, 0.35f, 0.48f);
        int onTertiary = contrastOn(tertiary);
        int tertiaryContainer = tone(hsv, 120f, 0.30f, 0.90f);
        int onTertiaryContainer = tone(hsv, 120f, 0.40f, 0.20f);

        // Neutrals (low chroma)
        int background = tone(hsv, 0f, 0.04f, 0.98f);
        int onBackground = tone(hsv, 0f, 0.08f, 0.12f);
        int surface = background;
        int onSurface = onBackground;
        int surfaceVariant = tone(hsv, 0f, 0.10f, 0.90f);
        int onSurfaceVariant = tone(hsv, 0f, 0.12f, 0.32f);
        int outline = tone(hsv, 0f, 0.08f, 0.50f);
        int outlineVariant = tone(hsv, 0f, 0.08f, 0.78f);
        int inverseSurface = tone(hsv, 0f, 0.08f, 0.22f);
        int inverseOnSurface = tone(hsv, 0f, 0.06f, 0.92f);
        int inversePrimary = tone(hsv, 0f, 0.40f, 0.85f);

        // Error (fixed Material red family)
        int error = 0xFFB3261E;
        int onError = 0xFFFFFFFF;
        int errorContainer = 0xFFF9DEDC;
        int onErrorContainer = 0xFF410E0B;

        out.put("colorPrimary", toHex(primary));
        out.put("colorOnPrimary", toHex(onPrimary));
        out.put("colorPrimaryContainer", toHex(primaryContainer));
        out.put("colorOnPrimaryContainer", toHex(onPrimaryContainer));
        out.put("colorSecondary", toHex(secondary));
        out.put("colorOnSecondary", toHex(onSecondary));
        out.put("colorSecondaryContainer", toHex(secondaryContainer));
        out.put("colorOnSecondaryContainer", toHex(onSecondaryContainer));
        out.put("colorTertiary", toHex(tertiary));
        out.put("colorOnTertiary", toHex(onTertiary));
        out.put("colorTertiaryContainer", toHex(tertiaryContainer));
        out.put("colorOnTertiaryContainer", toHex(onTertiaryContainer));
        out.put("colorError", toHex(error));
        out.put("colorOnError", toHex(onError));
        out.put("colorErrorContainer", toHex(errorContainer));
        out.put("colorOnErrorContainer", toHex(onErrorContainer));
        out.put("colorBackground", toHex(background));
        out.put("colorOnBackground", toHex(onBackground));
        out.put("colorSurface", toHex(surface));
        out.put("colorOnSurface", toHex(onSurface));
        out.put("colorSurfaceVariant", toHex(surfaceVariant));
        out.put("colorOnSurfaceVariant", toHex(onSurfaceVariant));
        out.put("colorOutline", toHex(outline));
        out.put("colorOutlineVariant", toHex(outlineVariant));
        out.put("colorInverseSurface", toHex(inverseSurface));
        out.put("colorInverseOnSurface", toHex(inverseOnSurface));
        out.put("colorInversePrimary", toHex(inversePrimary));
        // legacy aliases
        out.put("colorPrimaryDark", toHex(primaryDark));
        out.put("colorAccent", toHex(secondary));
        out.put("colorControlHighlight", toHex(secondaryContainer));
        out.put("colorControlNormal", toHex(primary));
        return out;
    }

    private static int tone(float[] baseHsv, float hueShift, float sat, float val) {
        float h = (baseHsv[0] + hueShift) % 360f;
        if (h < 0) h += 360f;
        float s = clamp01(sat);
        float v = clamp01(val);
        return android.graphics.Color.HSVToColor(new float[]{h, s, v});
    }

    private static int contrastOn(int bg) {
        double r = android.graphics.Color.red(bg) / 255.0;
        double g = android.graphics.Color.green(bg) / 255.0;
        double b = android.graphics.Color.blue(bg) / 255.0;
        // relative luminance (sRGB)
        r = (r <= 0.03928) ? r / 12.92 : Math.pow((r + 0.055) / 1.055, 2.4);
        g = (g <= 0.03928) ? g / 12.92 : Math.pow((g + 0.055) / 1.055, 2.4);
        b = (b <= 0.03928) ? b / 12.92 : Math.pow((b + 0.055) / 1.055, 2.4);
        double L = 0.2126 * r + 0.7152 * g + 0.0722 * b;
        return L > 0.45 ? 0xFF1C1B1F : 0xFFFFFFFF;
    }

    private static float clamp01(float v) {
        return v < 0f ? 0f : (v > 1f ? 1f : v);
    }

    private static int parseColorSafe(String hex, int fallback) {
        try {
            String c = normalizeColor(hex);
            return android.graphics.Color.parseColor(c);
        } catch (Throwable t) {
            return fallback;
        }
    }

    private static String toHex(int argb) {
        return String.format("#FF%06X", (0xFFFFFF & argb)).toUpperCase();
    }

    // ---------- helpers ----------

    private static String normalizeColor(String color) {
        if (color == null) return "#FF000000";
        color = color.trim();
        if (!color.startsWith("#")) color = "#" + color;
        if (color.length() == 7) color = "#FF" + color.substring(1);
        if (color.length() == 4) {
            char r = color.charAt(1), g = color.charAt(2), b = color.charAt(3);
            color = "#FF" + r + r + g + g + b + b;
        }
        return color.toUpperCase();
    }

    /** Apply this config's colors into a ResourceManager (call after setAndroidX). */
    public void applyTo(com.nexusteam.blacklogics.generator.source.ResourceManager rm) {
        if (rm == null || !enabled) return;
        // legacy colours must mirror the roles before they reach colors.xml
        MaterialColorSync.syncAliases(this);
        for (Map.Entry<String, String> e : getColors().entrySet()) {
            String key = e.getKey();
            if (key != null && key.startsWith("color")) {
                rm.setColor(key, e.getValue());
            }
        }
        for (Map.Entry<String, String> e : getCustomStyles().entrySet()) {
            if (e.getKey() != null && e.getValue() != null && !e.getValue().isEmpty()) {
                rm.setStyle(e.getKey(), e.getValue());
            }
        }
    }
}
