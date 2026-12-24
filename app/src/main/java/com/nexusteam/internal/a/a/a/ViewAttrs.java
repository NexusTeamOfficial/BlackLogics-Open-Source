package com.nexusteam.internal;

import com.nexusteam.internal.beans.ViewBean;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Attribute management for widgets.
 *
 * Persistence strategy (Java 7 safe):
 *   Sketchware serializes ViewBean.inject (String) and ViewBean.convert (String).
 *   ViewBean.attrs (Map) is convenient at runtime but often NOT saved on reopen.
 *   So every write goes to inject; on read we hydrate attrs from inject.
 *
 * Convert:
 *   bean.convert / attrs["_tag"]  →  XML class name only (hj tag override). Never written as attr.
 *
 * Custom attributes (inject):
 *   Free-form "ns:name=value; name=value"  (name without prefix → android:name)
 *   hj appends these as raw attributes on the generated tag.
 *
 * Property rows:
 *   {@link #properties(int)} returns one PropertyDef per attribute with a selector type
 *   (BOOLEAN, NUMBER, COLOR, RADIO, DIMENSION, REFERENCE, STRING) so the property panel
 *   can show the right editor for each row.
 */
public final class ViewAttrs {

    public static final String ATTR_TAG = "_tag";

    /** Selector / editor type for a single property row. */
    public static final int TYPE_STRING = 0;
    public static final int TYPE_BOOLEAN = 1;
    public static final int TYPE_NUMBER = 2;
    public static final int TYPE_COLOR = 3;
    public static final int TYPE_RADIO = 4;
    public static final int TYPE_DIMENSION = 5;
    public static final int TYPE_REFERENCE = 6;

    private ViewAttrs() {}

    // -------------------------------------------------------------------------
    // Property descriptor (one row in the property panel)
    // -------------------------------------------------------------------------

    public static final class PropertyDef {
        /** XML attribute name, e.g. "app:cardCornerRadius" or special "convert". */
        public final String key;
        /** Human label for the row. */
        public final String label;
        /** One of TYPE_* */
        public final int type;
        /** For TYPE_RADIO: allowed values (display = value). */
        public final String[] options;
        /** Default value shown when empty. */
        public final String defaultValue;

        public PropertyDef(String key, String label, int type, String defaultValue, String[] options) {
            this.key = key;
            this.label = label;
            this.type = type;
            this.defaultValue = defaultValue == null ? "" : defaultValue;
            this.options = options;
        }

        public PropertyDef(String key, String label, int type) {
            this(key, label, type, "", null);
        }

        public PropertyDef(String key, String label, int type, String defaultValue) {
            this(key, label, type, defaultValue, null);
        }
    }

    // -------------------------------------------------------------------------
    // Ensure / sync inject <-> attrs  (fixes reopen + HJ not updating)
    // -------------------------------------------------------------------------

    /** Never returns null. Creates LinkedHashMap on bean if needed. */
    public static Map<String, String> ensureAttrs(ViewBean bean) {
        if (bean == null) {
            return new LinkedHashMap<String, String>();
        }
        if (bean.attrs == null) {
            bean.attrs = new LinkedHashMap<String, String>();
        }
        return bean.attrs;
    }

    /**
     * Call after loading a bean from disk (or before showing properties / generating XML).
     * Always merges inject → attrs (fills gaps; existing non-empty attrs keys win).
     * Also pulls convert into attrs["_tag"] when present.
     */
    private static final String[][] NOISE = {
            {"android:visibility", "visible"},
            {"android:alpha", "1"},
            {"android:alpha", "1.0"},
            {"android:tint", "#00000000"},
            {"app:tint", "#00000000"},
            {"android:backgroundTint", "#00000000"},
            {"app:backgroundTint", "#00000000"},
    };

    private static void stripDefaultNoise(ViewBean bean, Map<String, String> map) {
        for (int i = 0; i < NOISE.length; i++) {
            String v = map.get(NOISE[i][0]);
            if (v != null && NOISE[i][1].equalsIgnoreCase(v.trim())) {
                map.remove(NOISE[i][0]);
                try {
                    if (bean.attr != null) bean.attr.set(NOISE[i][0], null);
                } catch (Throwable ignored) {}
            }
        }
    }

    /**
     * Optimization: hydrate() har render par kai jagah se call hota hai (ViewPane, hj, ha,
     * DesignTimeValues ...). Same bean par dobara poora kaam karne se pehle signature check
     * hota hai — inject/convert/attrs badle nahi to seedha return. 1751 views par bada farak.
     */
    private static final java.util.WeakHashMap<ViewBean, String> HYDRATE_SIG =
            new java.util.WeakHashMap<ViewBean, String>();

    private static String signatureOf(ViewBean bean) {
        try {
            StringBuilder sb = new StringBuilder(64);
            sb.append(bean.inject == null ? "" : bean.inject).append('|');
            sb.append(bean.convert == null ? "" : bean.convert).append('|');
            sb.append(bean.attrs == null ? 0 : bean.attrs.size()).append('|');
            sb.append(bean.attr == null ? 0 : (bean.attr.extras == null ? 0 : bean.attr.extras.size())).append('|');
            sb.append(bean.text == null || bean.text.text == null ? 0 : bean.text.text.length());
            return sb.toString();
        } catch (Throwable t) {
            return null;
        }
    }

    public static void hydrate(ViewBean bean) {
        if (bean == null) return;
        try {
            String sig = signatureOf(bean);
            if (sig != null && sig.equals(HYDRATE_SIG.get(bean))) return;
            if (sig != null) HYDRATE_SIG.put(bean, sig);
        } catch (Throwable ignored) {
        }
        Map<String, String> map = ensureAttrs(bean);

        String inject = safeGetInject(bean);
        if (inject != null && inject.length() > 0) {
            LinkedHashMap<String, String> fromInject = new LinkedHashMap<String, String>();
            parseTextIntoMap(fromInject, inject);
            for (Map.Entry<String, String> e : fromInject.entrySet()) {
                if (e.getKey() == null) continue;
                String cur = map.get(e.getKey());
                if (cur == null || cur.length() == 0) {
                    map.put(e.getKey(), e.getValue() == null ? "" : e.getValue());
                }
            }
        }

        String convert = safeGetConvert(bean);
        if (convert != null && convert.trim().length() > 0) {
            map.put(ATTR_TAG, convert.trim());
        }

        // Older builds wrote every property row into the bean as soon as ANY row changed, so widgets
        // carried attributes nobody set. Drop the ones that are pure noise (they equal the default or
        // can only break the preview): visibility="visible", alpha="1", a fully transparent tint.
        try { stripDefaultNoise(bean, map); } catch (Throwable ignored) {}

        // old projects saved typed values as raw attributes (android:progress, android:max,
        // android:indeterminate, android:progressBarStyle, android:rating ...). Move them into the
        // fields the XML generator and the canvas read — see AttrFields.
        try { AttrFields.sync(bean); } catch (Throwable ignored) {}

        // Property panel agar sirf attrs me "android:text"/"android:hint" likhta hai, to canvas
        // bean.text.text padhta hai — khaali hone par attrs se bhar do, warna text set karne ke
        // baad bhi show nahi hota.
        try {
            if (bean.text != null) {
                String txt = map.get("android:text");
                if (txt != null && txt.length() > 0
                        && (bean.text.text == null || bean.text.text.length() == 0)) {
                    bean.text.text = txt;
                }
                String hint = map.get("android:hint");
                if (hint != null && hint.length() > 0
                        && (bean.text.hint == null || bean.text.hint.length() == 0)) {
                    bean.text.hint = hint;
                }
            }
        } catch (Throwable ignored) {}
    }

    /**
     * Write attrs map + convert into the serializable inject/convert fields
     * so save/reopen and HJ see the values.
     */
    public static void persist(ViewBean bean) {
        if (bean == null) return;
        Map<String, String> map = ensureAttrs(bean);

        // convert / class name
        String tag = map.get(ATTR_TAG);
        if (tag != null && tag.trim().length() > 0) {
            safeSetConvert(bean, tag.trim());
        } else {
            // keep existing convert if map has no _tag
            String existing = safeGetConvert(bean);
            if (existing == null || existing.trim().length() == 0) {
                safeSetConvert(bean, "");
            }
        }

        // inject = all attrs except _tag
        LinkedHashMap<String, String> forInject = new LinkedHashMap<String, String>();
        for (Map.Entry<String, String> e : map.entrySet()) {
            if (e.getKey() == null) continue;
            if (ATTR_TAG.equals(e.getKey())) continue;
            forInject.put(e.getKey(), e.getValue() == null ? "" : e.getValue());
        }
        safeSetInject(bean, serialize(forInject));
    }

    // -------------------------------------------------------------------------
    // Serialize / parse  (text form for the "Attributes" / inject row)
    // -------------------------------------------------------------------------

    public static String serialize(Map<String, String> attrs) {
        if (attrs == null || attrs.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> e : attrs.entrySet()) {
            if (e.getKey() == null) continue;
            if (ATTR_TAG.equals(e.getKey())) continue;
            if (sb.length() > 0) sb.append("; ");
            sb.append(e.getKey()).append('=').append(e.getValue() == null ? "" : e.getValue());
        }
        return sb.toString();
    }

    /** Full inject text currently stored on the bean (after hydrate). */
    public static String getInjectText(ViewBean bean) {
        if (bean == null) return "";
        hydrate(bean);
        return serialize(ensureAttrs(bean));
    }

    /** Replace custom attributes from the free-form text row. Keeps convert/_tag. */
    public static void parseInto(ViewBean bean, String text) {
        if (bean == null) return;
        Map<String, String> map = ensureAttrs(bean);
        String savedTag = map.get(ATTR_TAG);

        LinkedHashMap<String, String> parsed = new LinkedHashMap<String, String>();
        parseTextIntoMap(parsed, text);

        map.clear();
        map.putAll(parsed);
        if (savedTag != null && savedTag.length() > 0) {
            map.put(ATTR_TAG, savedTag);
        } else {
            String conv = safeGetConvert(bean);
            if (conv != null && conv.trim().length() > 0) {
                map.put(ATTR_TAG, conv.trim());
            }
        }
        // typed values written through the Custom attributes row land in their fields too
        try { AttrFields.sync(bean); } catch (Throwable ignored) {}
        persist(bean);
    }

    private static void parseTextIntoMap(Map<String, String> target, String text) {
        if (text == null || text.length() == 0) return;
        // support both "a=b; c=d" and multi-line, and raw XML-ish "a=\"b\" c=\"d\""
        String normalized = text.replace('\n', ';').replace('\r', ';');
        // also accept space-separated key="value" fragments
        String[] parts = normalized.split(";");
        for (int i = 0; i < parts.length; i++) {
            String p = parts[i].trim();
            if (p.length() == 0) continue;
            int eq = p.indexOf('=');
            if (eq <= 0) continue;
            String key = p.substring(0, eq).trim();
            String value = p.substring(eq + 1).trim();
            if (value.length() >= 2
                    && ((value.charAt(0) == '"' && value.charAt(value.length() - 1) == '"')
                    || (value.charAt(0) == '\'' && value.charAt(value.length() - 1) == '\''))) {
                value = value.substring(1, value.length() - 1);
            }
            if (isValidName(key) && !ATTR_TAG.equals(key)) {
                target.put(key, value);
            }
        }
    }

    public static boolean isValidName(String key) {
        return key != null && key.matches("[A-Za-z_][A-Za-z0-9_]*(:[A-Za-z_][A-Za-z0-9_]*)?");
    }

    // -------------------------------------------------------------------------
    // Convert (class name override for hj)
    // -------------------------------------------------------------------------

    public static String getConvert(ViewBean bean) {
        if (bean == null) return "";
        hydrate(bean);
        String tag = ensureAttrs(bean).get(ATTR_TAG);
        if (tag != null && tag.trim().length() > 0) return tag.trim();
        String c = safeGetConvert(bean);
        return c == null ? "" : c.trim();
    }

    public static void setConvert(ViewBean bean, String className) {
        if (bean == null) return;
        Map<String, String> map = ensureAttrs(bean);
        if (className == null || className.trim().length() == 0) {
            map.remove(ATTR_TAG);
            safeSetConvert(bean, "");
        } else {
            String t = className.trim();
            map.put(ATTR_TAG, t);
            safeSetConvert(bean, t);
        }
        persist(bean);
    }

    // -------------------------------------------------------------------------
    // Single attribute get / set (typed property rows)
    // -------------------------------------------------------------------------

    public static String get(ViewBean bean, String key) {
        if (bean == null || key == null) return "";
        hydrate(bean);
        if (ATTR_TAG.equals(key) || "convert".equals(key)) {
            return getConvert(bean);
        }
        String v = ensureAttrs(bean).get(key);
        if (v != null && v.length() > 0) return v;
        // no raw attribute: the value may live in a typed ViewBean field
        String fromField = null;
        try { fromField = AttrFields.read(bean, key); } catch (Throwable ignored) {}
        return fromField == null ? "" : fromField;
    }

    public static void set(ViewBean bean, String key, String value) {
        if (bean == null || key == null) return;
        if (ATTR_TAG.equals(key) || "convert".equals(key)) {
            setConvert(bean, value);
            return;
        }
        if (!isValidName(key)) return;
        Map<String, String> map = ensureAttrs(bean);

        // Attributes that have a typed home on ViewBean (progress / max / indeterminate /
        // progressBarStyle / rating / numStars / checked / text / padding ...) are written to that
        // field ONLY. Storing them in the attrs map as well is what made the panel look broken:
        // the canvas and the XML generator read the field, not the map.
        boolean field = false;
        try { field = AttrFields.apply(bean, key, value); } catch (Throwable ignored) {}
        if (field) {
            map.remove(key);        // drop any stale copy from an older save
            persist(bean);
            return;
        }

        if (value == null || value.length() == 0) {
            map.remove(key);
        } else {
            map.put(key, value);
        }
        persist(bean);
    }

    // -------------------------------------------------------------------------
    // Property rows for the panel (selector per attribute)
    // -------------------------------------------------------------------------

    /**
     * All property rows for a widget type: Convert + custom Attributes +
     * known attributes each as its own row with the correct selector type.
     */
    public static List<PropertyDef> properties(int type) {
        List<PropertyDef> out = new ArrayList<PropertyDef>();

        // Convert always first — only changes class name in HJ XML
        out.add(new PropertyDef("convert", "Convert", TYPE_STRING, "", null));

        // Common layout-ish extras as typed rows
        out.add(new PropertyDef("android:elevation", "Elevation", TYPE_DIMENSION, "0dp"));
        out.add(new PropertyDef("android:visibility", "Visibility", TYPE_RADIO, "visible",
                new String[]{"visible", "invisible", "gone"}));
        out.add(new PropertyDef("android:alpha", "Alpha", TYPE_NUMBER, "1"));
        out.add(new PropertyDef("android:clickable", "Clickable", TYPE_BOOLEAN, "false"));
        out.add(new PropertyDef("android:focusable", "Focusable", TYPE_BOOLEAN, "false"));
        out.add(new PropertyDef("android:contentDescription", "Content description", TYPE_STRING));
        out.add(new PropertyDef("android:backgroundTint", "Background tint", TYPE_COLOR));
        out.add(new PropertyDef("android:minWidth", "Min width", TYPE_DIMENSION));
        out.add(new PropertyDef("android:minHeight", "Min height", TYPE_DIMENSION));

        // Widget-specific
        addWidgetProperties(out, type);

        // Free-form custom attributes (full inject text)
        out.add(new PropertyDef("inject", "Custom attributes", TYPE_STRING,
                "", null));

        return out;
    }

    /** Suggestions only (attribute names) — kept for older UI. */
    public static List<String> suggestions(int type) {
        List<PropertyDef> defs = properties(type);
        List<String> out = new ArrayList<String>();
        for (int i = 0; i < defs.size(); i++) {
            PropertyDef d = defs.get(i);
            if ("convert".equals(d.key) || "inject".equals(d.key)) continue;
            out.add(d.key);
        }
        return out;
    }

    private static void addWidgetProperties(List<PropertyDef> out, int type) {
        switch (type) {
            case ViewBean.VIEW_TYPE_WIDGET_MATERIALCARDVIEW:
                out.add(new PropertyDef("app:cardCornerRadius", "Corner radius", TYPE_DIMENSION, "0dp"));
                out.add(new PropertyDef("app:cardElevation", "Card elevation", TYPE_DIMENSION, "0dp"));
                out.add(new PropertyDef("app:cardBackgroundColor", "Card background", TYPE_COLOR));
                out.add(new PropertyDef("app:strokeColor", "Stroke color", TYPE_COLOR));
                out.add(new PropertyDef("app:strokeWidth", "Stroke width", TYPE_DIMENSION, "0dp"));
                out.add(new PropertyDef("app:cardUseCompatPadding", "Compat padding", TYPE_BOOLEAN, "false"));
                out.add(new PropertyDef("app:contentPadding", "Content padding", TYPE_DIMENSION));
                out.add(new PropertyDef("app:cardMaxElevation", "Max elevation", TYPE_DIMENSION));
                break;

            case ViewBean.VIEW_TYPE_WIDGET_CARDVIEW:
                out.add(new PropertyDef("app:cardCornerRadius", "Corner radius", TYPE_DIMENSION, "0dp"));
                out.add(new PropertyDef("app:cardElevation", "Card elevation", TYPE_DIMENSION, "0dp"));
                out.add(new PropertyDef("app:cardBackgroundColor", "Card background", TYPE_COLOR));
                out.add(new PropertyDef("app:cardUseCompatPadding", "Compat padding", TYPE_BOOLEAN, "false"));
                out.add(new PropertyDef("app:contentPadding", "Content padding", TYPE_DIMENSION));
                out.add(new PropertyDef("app:cardMaxElevation", "Max elevation", TYPE_DIMENSION));
                break;

            case ViewBean.VIEW_TYPE_WIDGET_MATERIALBUTTON:
                out.add(new PropertyDef("app:cornerRadius", "Corner radius", TYPE_DIMENSION));
                out.add(new PropertyDef("app:icon", "Icon", TYPE_REFERENCE));
                out.add(new PropertyDef("app:iconGravity", "Icon gravity", TYPE_RADIO, "textStart",
                        new String[]{"textStart", "textTop", "textEnd", "textBottom", "start", "end"}));
                out.add(new PropertyDef("app:iconSize", "Icon size", TYPE_DIMENSION));
                out.add(new PropertyDef("app:iconPadding", "Icon padding", TYPE_DIMENSION));
                out.add(new PropertyDef("app:iconTint", "Icon tint", TYPE_COLOR));
                out.add(new PropertyDef("app:strokeColor", "Stroke color", TYPE_COLOR));
                out.add(new PropertyDef("app:strokeWidth", "Stroke width", TYPE_DIMENSION));
                out.add(new PropertyDef("app:backgroundTint", "Background tint", TYPE_COLOR));
                out.add(new PropertyDef("app:rippleColor", "Ripple color", TYPE_COLOR));
                out.add(new PropertyDef("android:insetTop", "Inset top", TYPE_DIMENSION));
                out.add(new PropertyDef("android:insetBottom", "Inset bottom", TYPE_DIMENSION));
                break;

            case ViewBean.VIEW_TYPE_WIDGET_TEXTINPUTLAYOUT:
                out.add(new PropertyDef("app:hintEnabled", "Hint enabled", TYPE_BOOLEAN, "true"));
                out.add(new PropertyDef("app:hintTextColor", "Hint color", TYPE_COLOR));
                out.add(new PropertyDef("app:boxBackgroundMode", "Box mode", TYPE_RADIO, "outline",
                        new String[]{"none", "filled", "outline"}));
                out.add(new PropertyDef("app:boxStrokeColor", "Box stroke color", TYPE_COLOR));
                out.add(new PropertyDef("app:boxStrokeWidth", "Box stroke width", TYPE_DIMENSION));
                out.add(new PropertyDef("app:boxCornerRadiusTopStart", "Radius top start", TYPE_DIMENSION));
                out.add(new PropertyDef("app:boxCornerRadiusTopEnd", "Radius top end", TYPE_DIMENSION));
                out.add(new PropertyDef("app:boxCornerRadiusBottomStart", "Radius bottom start", TYPE_DIMENSION));
                out.add(new PropertyDef("app:boxCornerRadiusBottomEnd", "Radius bottom end", TYPE_DIMENSION));
                out.add(new PropertyDef("app:startIconDrawable", "Start icon", TYPE_REFERENCE));
                out.add(new PropertyDef("app:endIconMode", "End icon mode", TYPE_RADIO, "none",
                        new String[]{"none", "clear_text", "password_toggle", "dropdown_menu", "custom"}));
                out.add(new PropertyDef("app:helperText", "Helper text", TYPE_STRING));
                out.add(new PropertyDef("app:errorEnabled", "Error enabled", TYPE_BOOLEAN, "false"));
                out.add(new PropertyDef("app:counterEnabled", "Counter enabled", TYPE_BOOLEAN, "false"));
                out.add(new PropertyDef("app:prefixText", "Prefix", TYPE_STRING));
                out.add(new PropertyDef("app:suffixText", "Suffix", TYPE_STRING));
                break;

            case ViewBean.VIEW_TYPE_WIDGET_TEXTINPUTEDITTEXT:
                out.add(new PropertyDef("android:inputType", "Input type", TYPE_STRING, "text"));
                out.add(new PropertyDef("android:maxLines", "Max lines", TYPE_NUMBER, "1"));
                out.add(new PropertyDef("android:imeOptions", "IME options", TYPE_STRING));
                out.add(new PropertyDef("android:textColorHint", "Hint color", TYPE_COLOR));
                break;

            case ViewBean.VIEW_TYPE_WIDGET_CHIP:
            case ViewBean.VIEW_TYPE_WIDGET_INPUTCHIP:
            case ViewBean.VIEW_TYPE_WIDGET_FILTERCHIP:
            case ViewBean.VIEW_TYPE_WIDGET_SUGGESTIONCHIP:
                out.add(new PropertyDef("app:chipIcon", "Chip icon", TYPE_REFERENCE));
                out.add(new PropertyDef("app:chipIconVisible", "Icon visible", TYPE_BOOLEAN, "true"));
                out.add(new PropertyDef("app:chipIconSize", "Icon size", TYPE_DIMENSION));
                out.add(new PropertyDef("app:chipBackgroundColor", "Chip background", TYPE_COLOR));
                out.add(new PropertyDef("app:chipStrokeColor", "Stroke color", TYPE_COLOR));
                out.add(new PropertyDef("app:chipStrokeWidth", "Stroke width", TYPE_DIMENSION));
                out.add(new PropertyDef("app:chipCornerRadius", "Corner radius", TYPE_DIMENSION));
                out.add(new PropertyDef("app:checkedIcon", "Checked icon", TYPE_REFERENCE));
                out.add(new PropertyDef("app:checkedIconVisible", "Checked icon visible", TYPE_BOOLEAN, "true"));
                out.add(new PropertyDef("app:closeIcon", "Close icon", TYPE_REFERENCE));
                out.add(new PropertyDef("app:closeIconVisible", "Close icon visible", TYPE_BOOLEAN, "false"));
                out.add(new PropertyDef("android:checkable", "Checkable", TYPE_BOOLEAN, "false"));
                break;

            case ViewBean.VIEW_TYPE_WIDGET_CHIPGROUP:
                out.add(new PropertyDef("app:singleSelection", "Single selection", TYPE_BOOLEAN, "false"));
                out.add(new PropertyDef("app:selectionRequired", "Selection required", TYPE_BOOLEAN, "false"));
                out.add(new PropertyDef("app:chipSpacing", "Chip spacing", TYPE_DIMENSION));
                out.add(new PropertyDef("app:chipSpacingHorizontal", "Spacing H", TYPE_DIMENSION));
                out.add(new PropertyDef("app:chipSpacingVertical", "Spacing V", TYPE_DIMENSION));
                break;

            case ViewBean.VIEW_TYPE_WIDGET_BOTTOMNAVIGATIONVIEW:
                out.add(new PropertyDef("app:menu", "Menu", TYPE_REFERENCE));
                out.add(new PropertyDef("app:itemIconTint", "Item icon tint", TYPE_COLOR));
                out.add(new PropertyDef("app:itemTextColor", "Item text color", TYPE_COLOR));
                out.add(new PropertyDef("app:itemIconSize", "Item icon size", TYPE_DIMENSION));
                out.add(new PropertyDef("app:labelVisibilityMode", "Label mode", TYPE_RADIO, "auto",
                        new String[]{"auto", "selected", "labeled", "unlabeled"}));
                out.add(new PropertyDef("app:itemBackground", "Item background", TYPE_REFERENCE));
                out.add(new PropertyDef("app:itemRippleColor", "Item ripple", TYPE_COLOR));
                out.add(new PropertyDef("app:elevation", "Elevation", TYPE_DIMENSION));
                break;

            case ViewBean.VIEW_TYPE_WIDGET_TABLAYOUT:
                out.add(new PropertyDef("app:tabMode", "Tab mode", TYPE_RADIO, "fixed",
                        new String[]{"fixed", "scrollable", "auto"}));
                out.add(new PropertyDef("app:tabGravity", "Tab gravity", TYPE_RADIO, "fill",
                        new String[]{"fill", "center", "start"}));
                out.add(new PropertyDef("app:tabIndicatorColor", "Indicator color", TYPE_COLOR));
                out.add(new PropertyDef("app:tabIndicatorHeight", "Indicator height", TYPE_DIMENSION));
                out.add(new PropertyDef("app:tabTextColor", "Tab text color", TYPE_COLOR));
                out.add(new PropertyDef("app:tabSelectedTextColor", "Selected text color", TYPE_COLOR));
                out.add(new PropertyDef("app:tabInlineLabel", "Inline label", TYPE_BOOLEAN, "false"));
                out.add(new PropertyDef("app:tabIconTint", "Icon tint", TYPE_COLOR));
                out.add(new PropertyDef("app:tabBackground", "Tab background", TYPE_REFERENCE));
                break;

            case ViewBean.VIEW_TYPE_WIDGET_RECYCLERVIEW:
                out.add(new PropertyDef("android:scrollbars", "Scrollbars", TYPE_RADIO, "none",
                        new String[]{"none", "vertical", "horizontal"}));
                out.add(new PropertyDef("app:layoutManager", "Layout manager", TYPE_STRING));
                out.add(new PropertyDef("android:overScrollMode", "Over scroll", TYPE_RADIO, "ifContentScrolls",
                        new String[]{"always", "ifContentScrolls", "never"}));
                out.add(new PropertyDef("android:clipToPadding", "Clip to padding", TYPE_BOOLEAN, "true"));
                out.add(new PropertyDef("android:nestedScrollingEnabled", "Nested scroll", TYPE_BOOLEAN, "true"));
                break;

            case ViewBean.VIEW_TYPE_WIDGET_LOTTIE:
                out.add(new PropertyDef("app:lottie_rawRes", "Lottie rawRes", TYPE_REFERENCE));
                out.add(new PropertyDef("app:lottie_fileName", "Lottie file name", TYPE_STRING));
                out.add(new PropertyDef("app:lottie_url", "Lottie URL", TYPE_STRING));
                out.add(new PropertyDef("app:lottie_autoPlay", "Auto play", TYPE_BOOLEAN, "true"));
                out.add(new PropertyDef("app:lottie_loop", "Loop", TYPE_BOOLEAN, "true"));
                out.add(new PropertyDef("app:lottie_repeatCount", "Repeat count", TYPE_NUMBER, "-1"));
                out.add(new PropertyDef("app:lottie_speed", "Speed", TYPE_NUMBER, "1"));
                out.add(new PropertyDef("app:lottie_progress", "Progress", TYPE_NUMBER, "0"));
                break;

            case ViewBean.VIEW_TYPE_WIDGET_MATERIALTOOLBAR:
                out.add(new PropertyDef("app:title", "Title", TYPE_STRING, "Title"));
                out.add(new PropertyDef("app:subtitle", "Subtitle", TYPE_STRING));
                out.add(new PropertyDef("app:titleTextColor", "Title color", TYPE_COLOR));
                out.add(new PropertyDef("app:subtitleTextColor", "Subtitle color", TYPE_COLOR));
                out.add(new PropertyDef("app:navigationIcon", "Nav icon", TYPE_REFERENCE));
                out.add(new PropertyDef("app:navigationIconTint", "Nav icon tint", TYPE_COLOR));
                out.add(new PropertyDef("app:menu", "Menu", TYPE_REFERENCE));
                out.add(new PropertyDef("app:logo", "Logo", TYPE_REFERENCE));
                out.add(new PropertyDef("app:titleCentered", "Title centered", TYPE_BOOLEAN, "false"));
                out.add(new PropertyDef("app:subtitleCentered", "Subtitle centered", TYPE_BOOLEAN, "false"));
                break;

            case ViewBean.VIEW_TYPE_WIDGET_CIRCULARPROGRESS:
            case ViewBean.VIEW_TYPE_WIDGET_LINEARPROGRESS:
                out.add(new PropertyDef("app:indicatorColor", "Indicator color", TYPE_COLOR));
                out.add(new PropertyDef("app:trackColor", "Track color", TYPE_COLOR));
                out.add(new PropertyDef("app:trackThickness", "Track thickness", TYPE_DIMENSION));
                out.add(new PropertyDef("app:indicatorSize", "Indicator size", TYPE_DIMENSION));
                out.add(new PropertyDef("app:trackCornerRadius", "Track corner radius", TYPE_DIMENSION));
                out.add(new PropertyDef("android:indeterminate", "Indeterminate", TYPE_BOOLEAN, "false"));
                break;

            case ViewBean.VIEW_TYPE_WIDGET_SLIDER:
            case ViewBean.VIEW_TYPE_WIDGET_MATERIALSLIDER:
                out.add(new PropertyDef("android:valueFrom", "Value from", TYPE_NUMBER, "0"));
                out.add(new PropertyDef("android:valueTo", "Value to", TYPE_NUMBER, "1"));
                out.add(new PropertyDef("android:value", "Value", TYPE_NUMBER, "0"));
                out.add(new PropertyDef("android:stepSize", "Step size", TYPE_NUMBER, "0"));
                out.add(new PropertyDef("app:trackColorActive", "Track active", TYPE_COLOR));
                out.add(new PropertyDef("app:trackColorInactive", "Track inactive", TYPE_COLOR));
                out.add(new PropertyDef("app:thumbColor", "Thumb color", TYPE_COLOR));
                out.add(new PropertyDef("app:haloColor", "Halo color", TYPE_COLOR));
                out.add(new PropertyDef("app:labelBehavior", "Label behavior", TYPE_RADIO, "floating",
                        new String[]{"floating", "withinBounds", "gone", "visible"}));
                out.add(new PropertyDef("app:thumbRadius", "Thumb radius", TYPE_DIMENSION));
                break;

            case ViewBean.VIEW_TYPE_WIDGET_SWITCHMATERIAL:
                out.add(new PropertyDef("app:thumbTint", "Thumb tint", TYPE_COLOR));
                out.add(new PropertyDef("app:trackTint", "Track tint", TYPE_COLOR));
                out.add(new PropertyDef("app:useMaterialThemeColors", "Material theme colors", TYPE_BOOLEAN, "true"));
                break;

            case ViewBean.VIEW_TYPE_WIDGET_CONSTRAINTLAYOUT:
                out.add(new PropertyDef("android:clipToPadding", "Clip to padding", TYPE_BOOLEAN, "true"));
                out.add(new PropertyDef("android:clipChildren", "Clip children", TYPE_BOOLEAN, "true"));
                break;

            case ViewBean.VIEW_TYPE_WIDGET_NAVIGATIONVIEW:
                out.add(new PropertyDef("app:menu", "Menu", TYPE_REFERENCE));
                out.add(new PropertyDef("app:headerLayout", "Header layout", TYPE_REFERENCE));
                out.add(new PropertyDef("app:itemIconTint", "Item icon tint", TYPE_COLOR));
                out.add(new PropertyDef("app:itemTextColor", "Item text color", TYPE_COLOR));
                break;

            case ViewBean.VIEW_TYPE_WIDGET_SEARCHVIEW:
                out.add(new PropertyDef("android:iconifiedByDefault", "Iconified by default", TYPE_BOOLEAN, "true"));
                out.add(new PropertyDef("android:queryHint", "Query hint", TYPE_STRING));
                out.add(new PropertyDef("app:queryBackground", "Query background", TYPE_REFERENCE));
                break;

            case ViewBean.VIEW_TYPE_WIDGET_BOTTOMAPPBAR:
                out.add(new PropertyDef("app:fabAlignmentMode", "FAB alignment", TYPE_RADIO, "center",
                        new String[]{"center", "end"}));
                out.add(new PropertyDef("app:fabCradleMargin", "FAB cradle margin", TYPE_DIMENSION));
                out.add(new PropertyDef("app:fabCradleRoundedCornerRadius", "Cradle corner radius", TYPE_DIMENSION));
                out.add(new PropertyDef("app:backgroundTint", "Background tint", TYPE_COLOR));
                break;

            case ViewBean.VIEW_TYPE_WIDGET_FAB:
                out.add(new PropertyDef("app:srcCompat", "Icon", TYPE_REFERENCE));
                out.add(new PropertyDef("app:backgroundTint", "Background tint", TYPE_COLOR));
                out.add(new PropertyDef("app:tint", "Tint", TYPE_COLOR));
                out.add(new PropertyDef("app:elevation", "Elevation", TYPE_DIMENSION));
                out.add(new PropertyDef("app:fabSize", "FAB size", TYPE_RADIO, "normal",
                        new String[]{"normal", "mini", "auto"}));
                break;

            case ViewBean.VIEW_TYPE_WIDGET_RADIOGROUP:
                out.add(new PropertyDef("android:checkedButton", "Checked button", TYPE_REFERENCE));
                out.add(new PropertyDef("android:orientation", "Orientation", TYPE_RADIO, "vertical",
                        new String[]{"horizontal", "vertical"}));
                break;

            case ViewBean.VIEW_TYPE_WIDGET_COORDINATORLAYOUT:
                out.add(new PropertyDef("android:fitsSystemWindows", "Fits system windows", TYPE_BOOLEAN, "false"));
                break;

            case ViewBean.VIEW_TYPE_WIDGET_NESTEDSCROLLVIEW:
                out.add(new PropertyDef("android:fillViewport", "Fill viewport", TYPE_BOOLEAN, "false"));
                out.add(new PropertyDef("android:scrollbars", "Scrollbars", TYPE_RADIO, "none",
                        new String[]{"none", "vertical", "horizontal"}));
                break;

            case ViewBean.VIEW_TYPE_WIDGET_VIEWPAGER:
                out.add(new PropertyDef("android:orientation", "Orientation", TYPE_RADIO, "horizontal",
                        new String[]{"horizontal", "vertical"}));
                break;

            case ViewBean.VIEW_TYPE_WIDGET_VIEWPAGER2:
                out.add(new PropertyDef("android:orientation", "Orientation", TYPE_RADIO, "horizontal",
                        new String[]{"horizontal", "vertical"}));
                out.add(new PropertyDef("app:userInputEnabled", "User input enabled", TYPE_BOOLEAN, "true"));
                break;

            case ViewBean.VIEW_TYPE_WIDGET_CIRCLEIMAGEVIEW:
                out.add(new PropertyDef("app:civ_border_width", "Border width", TYPE_DIMENSION, "0dp"));
                out.add(new PropertyDef("app:civ_border_color", "Border color", TYPE_COLOR));
                out.add(new PropertyDef("app:civ_circle_background_color", "Circle background", TYPE_COLOR));
                break;

            case ViewBean.VIEW_TYPE_WIDGET_SHAPEABLEIMAGEVIEW:
                out.add(new PropertyDef("app:shapeAppearance", "Shape appearance", TYPE_REFERENCE));
                out.add(new PropertyDef("app:shapeAppearanceOverlay", "Shape overlay", TYPE_REFERENCE));
                out.add(new PropertyDef("app:strokeWidth", "Stroke width", TYPE_DIMENSION, "0dp"));
                out.add(new PropertyDef("app:strokeColor", "Stroke color", TYPE_COLOR));
                out.add(new PropertyDef("app:contentPadding", "Content padding", TYPE_DIMENSION));
                out.add(new PropertyDef("android:scaleType", "Scale type", TYPE_RADIO, "centerCrop",
                        new String[]{"matrix", "fitXY", "fitStart", "fitCenter", "fitEnd",
                                "center", "centerCrop", "centerInside"}));
                out.add(new PropertyDef("android:src", "Image", TYPE_REFERENCE));
                break;

            // ── SwipeRefreshLayout ──
            case ViewBean.VIEW_TYPE_WIDGET_SWIPEREFRESHLAYOUT:
                out.add(new PropertyDef("app:refreshing", "Refreshing", TYPE_BOOLEAN, "false"));
                out.add(new PropertyDef("app:colorSchemeColors", "Color scheme", TYPE_COLOR));
                out.add(new PropertyDef("android:enabled", "Enabled", TYPE_BOOLEAN, "true"));
                break;

            // ── OTPView ──
            case ViewBean.VIEW_TYPE_WIDGET_OTPVIEW:
                out.add(new PropertyDef("app:otp_itemCount", "Field count", TYPE_NUMBER, "4"));
                out.add(new PropertyDef("app:otp_itemWidth", "Item width", TYPE_DIMENSION, "48dp"));
                out.add(new PropertyDef("app:otp_itemHeight", "Item height", TYPE_DIMENSION, "48dp"));
                out.add(new PropertyDef("app:otp_itemSpacing", "Item spacing", TYPE_DIMENSION, "8dp"));
                out.add(new PropertyDef("app:otp_itemRadius", "Item radius", TYPE_DIMENSION, "4dp"));
                out.add(new PropertyDef("app:otp_textSize", "Text size", TYPE_DIMENSION, "18sp"));
                out.add(new PropertyDef("app:otp_textColor", "Text color", TYPE_COLOR));
                out.add(new PropertyDef("app:otp_backgroundColor", "Item background", TYPE_COLOR));
                out.add(new PropertyDef("app:otp_cursorColor", "Cursor color", TYPE_COLOR));
                out.add(new PropertyDef("android:inputType", "Input type", TYPE_RADIO, "number",
                        new String[]{"number", "text", "numberPassword", "textPassword"}));
                break;

            // ── PatternLockView ──
            case ViewBean.VIEW_TYPE_WIDGET_PATTERNCLOCKVIEW:
                out.add(new PropertyDef("app:plv_dotCount", "Dot count", TYPE_NUMBER, "3"));
                out.add(new PropertyDef("app:plv_dotNormalSize", "Dot size", TYPE_DIMENSION, "12dp"));
                out.add(new PropertyDef("app:plv_dotSelectedSize", "Selected size", TYPE_DIMENSION, "24dp"));
                out.add(new PropertyDef("app:plv_pathWidth", "Path width", TYPE_DIMENSION, "3dp"));
                out.add(new PropertyDef("app:plv_normalStateColor", "Normal color", TYPE_COLOR));
                out.add(new PropertyDef("app:plv_correctStateColor", "Correct color", TYPE_COLOR));
                out.add(new PropertyDef("app:plv_wrongStateColor", "Wrong color", TYPE_COLOR));
                out.add(new PropertyDef("app:plv_pathColor", "Path color", TYPE_COLOR));
                out.add(new PropertyDef("app:plv_aspectRatioEnabled", "Aspect ratio", TYPE_BOOLEAN, "true"));
                out.add(new PropertyDef("app:plv_vibrate", "Vibrate", TYPE_BOOLEAN, "true"));
                break;

            // ── CodeView ──
            case ViewBean.VIEW_TYPE_WIDGET_CODEVIEW:
                out.add(new PropertyDef("app:cv_code", "Code", TYPE_STRING));
                out.add(new PropertyDef("app:cv_language", "Language", TYPE_RADIO, "java",
                        new String[]{"java", "kotlin", "xml", "json", "javascript", "python", "html", "css", "c", "cpp"}));
                out.add(new PropertyDef("app:cv_theme", "Theme", TYPE_RADIO, "monokai",
                        new String[]{"monokai", "github", "solarized", "dracula", "atom", "default"}));
                out.add(new PropertyDef("app:cv_showLineNumber", "Line numbers", TYPE_BOOLEAN, "true"));
                out.add(new PropertyDef("app:cv_highlightCurrentLine", "Highlight line", TYPE_BOOLEAN, "true"));
                out.add(new PropertyDef("app:cv_textSize", "Text size", TYPE_DIMENSION, "14sp"));
                out.add(new PropertyDef("android:scrollbars", "Scrollbars", TYPE_RADIO, "vertical",
                        new String[]{"none", "vertical", "horizontal", "both"}));
                break;

            // ── BadgeView ──
            case ViewBean.VIEW_TYPE_WIDGET_BADGEVIEW:
                out.add(new PropertyDef("app:bv_badgeNumber", "Badge number", TYPE_NUMBER, "0"));
                out.add(new PropertyDef("app:bv_badgeText", "Badge text", TYPE_STRING));
                out.add(new PropertyDef("app:bv_badgeBackgroundColor", "Background", TYPE_COLOR));
                out.add(new PropertyDef("app:bv_badgeTextColor", "Text color", TYPE_COLOR));
                out.add(new PropertyDef("app:bv_badgeTextSize", "Text size", TYPE_DIMENSION, "12sp"));
                out.add(new PropertyDef("app:bv_badgePadding", "Padding", TYPE_DIMENSION, "4dp"));
                out.add(new PropertyDef("app:bv_badgeGravity", "Gravity", TYPE_RADIO, "top|end",
                        new String[]{"top|start", "top|end", "bottom|start", "bottom|end", "center"}));
                out.add(new PropertyDef("app:bv_badgeShown", "Shown", TYPE_BOOLEAN, "true"));
                break;

            // ── BubbleLayout ──
            case ViewBean.VIEW_TYPE_WIDGET_BUBBLELAYOUT:
                out.add(new PropertyDef("app:bl_arrowWidth", "Arrow width", TYPE_DIMENSION, "16dp"));
                out.add(new PropertyDef("app:bl_arrowHeight", "Arrow height", TYPE_DIMENSION, "10dp"));
                out.add(new PropertyDef("app:bl_arrowPosition", "Arrow position", TYPE_NUMBER, "0.5"));
                out.add(new PropertyDef("app:bl_arrowDirection", "Arrow direction", TYPE_RADIO, "bottom",
                        new String[]{"left", "top", "right", "bottom"}));
                out.add(new PropertyDef("app:bl_cornersRadius", "Corner radius", TYPE_DIMENSION, "8dp"));
                out.add(new PropertyDef("app:bl_bubbleColor", "Bubble color", TYPE_COLOR));
                out.add(new PropertyDef("app:bl_strokeWidth", "Stroke width", TYPE_DIMENSION, "0dp"));
                out.add(new PropertyDef("app:bl_strokeColor", "Stroke color", TYPE_COLOR));
                break;

            // ── YouTubePlayerView ──
            case ViewBean.VIEW_TYPE_WIDGET_YOUTUBEPLAYERVIEW:
                out.add(new PropertyDef("app:videoId", "Video ID", TYPE_STRING));
                out.add(new PropertyDef("app:autoPlay", "Auto play", TYPE_BOOLEAN, "false"));
                out.add(new PropertyDef("app:showFullScreenButton", "Fullscreen button", TYPE_BOOLEAN, "true"));
                out.add(new PropertyDef("app:showSeekBar", "Seek bar", TYPE_BOOLEAN, "true"));
                out.add(new PropertyDef("app:showYouTubeButton", "YouTube button", TYPE_BOOLEAN, "true"));
                out.add(new PropertyDef("app:handleNetworkEvents", "Handle network", TYPE_BOOLEAN, "true"));
                out.add(new PropertyDef("app:enableAutomaticInitialization", "Auto init", TYPE_BOOLEAN, "true"));
                break;

            // ── ExoPlayer / PlayerView ──
            case ViewBean.VIEW_TYPE_WIDGET_EXOPLAYERVIEW:
            case ViewBean.VIEW_TYPE_WIDGET_PLAYERVIEW:
                out.add(new PropertyDef("app:use_controller", "Use controller", TYPE_BOOLEAN, "true"));
                out.add(new PropertyDef("app:show_timeout", "Controller timeout", TYPE_NUMBER, "5000"));
                out.add(new PropertyDef("app:resize_mode", "Resize mode", TYPE_RADIO, "fit",
                        new String[]{"fit", "fixed_width", "fixed_height", "fill", "zoom"}));
                out.add(new PropertyDef("app:surface_type", "Surface type", TYPE_RADIO, "surface_view",
                        new String[]{"surface_view", "texture_view", "none"}));
                out.add(new PropertyDef("app:shutter_background_color", "Shutter color", TYPE_COLOR));
                out.add(new PropertyDef("app:player_layout_id", "Player layout", TYPE_REFERENCE));
                out.add(new PropertyDef("app:controller_layout_id", "Controller layout", TYPE_REFERENCE));
                break;

            // ── CollapsingToolbarLayout ──
            case ViewBean.VIEW_TYPE_WIDGET_COLLAPSINGTOOLBAR:
                out.add(new PropertyDef("app:title", "Title", TYPE_STRING));
                out.add(new PropertyDef("app:titleEnabled", "Title enabled", TYPE_BOOLEAN, "true"));
                out.add(new PropertyDef("app:expandedTitleGravity", "Expanded gravity", TYPE_RADIO, "start|bottom",
                        new String[]{"start|bottom", "center|bottom", "end|bottom", "start|top", "center|center"}));
                out.add(new PropertyDef("app:collapsedTitleGravity", "Collapsed gravity", TYPE_RADIO, "start",
                        new String[]{"start", "center", "end"}));
                out.add(new PropertyDef("app:contentScrim", "Content scrim", TYPE_COLOR));
                out.add(new PropertyDef("app:statusBarScrim", "Status bar scrim", TYPE_COLOR));
                out.add(new PropertyDef("app:scrimAnimationDuration", "Scrim duration", TYPE_NUMBER, "600"));
                out.add(new PropertyDef("app:scrimVisibleHeightTrigger", "Scrim trigger", TYPE_DIMENSION));
                out.add(new PropertyDef("app:layout_scrollFlags", "Scroll flags", TYPE_STRING, "scroll|exitUntilCollapsed"));
                break;

            // ── MotionLayout ──
            case ViewBean.VIEW_TYPE_WIDGET_MOTIONLAYOUT:
                out.add(new PropertyDef("app:layoutDescription", "Scene file", TYPE_REFERENCE));
                out.add(new PropertyDef("app:applyMotionScene", "Apply scene", TYPE_BOOLEAN, "true"));
                out.add(new PropertyDef("app:showPaths", "Show paths", TYPE_BOOLEAN, "false"));
                out.add(new PropertyDef("app:motionProgress", "Progress", TYPE_NUMBER, "0"));
                out.add(new PropertyDef("app:currentState", "Current state", TYPE_REFERENCE));
                break;

            // ── WebView2 ──
            case ViewBean.VIEW_TYPE_WIDGET_WEBVIEW2:
                out.add(new PropertyDef("android:scrollbars", "Scrollbars", TYPE_RADIO, "none",
                        new String[]{"none", "vertical", "horizontal", "both"}));
                out.add(new PropertyDef("app:overScrollMode", "Over scroll", TYPE_RADIO, "ifContentScrolls",
                        new String[]{"always", "ifContentScrolls", "never"}));
                break;

            // ── VideoView ──
            case ViewBean.VIEW_TYPE_WIDGET_VIDEOVIEW:
                out.add(new PropertyDef("android:src", "Video URI / path", TYPE_STRING));
                out.add(new PropertyDef("app:autoPlay", "Auto play", TYPE_BOOLEAN, "false"));
                out.add(new PropertyDef("app:looping", "Loop", TYPE_BOOLEAN, "false"));
                out.add(new PropertyDef("android:keepScreenOn", "Keep screen on", TYPE_BOOLEAN, "true"));
                break;

            // ── SwitchCompat ──
            case ViewBean.VIEW_TYPE_WIDGET_SWITCHCOMPAT:
                out.add(new PropertyDef("app:thumbTint", "Thumb tint", TYPE_COLOR));
                out.add(new PropertyDef("app:trackTint", "Track tint", TYPE_COLOR));
                out.add(new PropertyDef("app:showText", "Show text", TYPE_BOOLEAN, "false"));
                out.add(new PropertyDef("android:textOn", "Text on", TYPE_STRING));
                out.add(new PropertyDef("android:textOff", "Text off", TYPE_STRING));
                out.add(new PropertyDef("android:checked", "Checked", TYPE_BOOLEAN, "false"));
                break;

            // ── RatingBar ──
            case ViewBean.VIEW_TYPE_WIDGET_RATINGBAR:
                out.add(new PropertyDef("android:numStars", "Num stars", TYPE_NUMBER, "5"));
                out.add(new PropertyDef("android:rating", "Rating", TYPE_NUMBER, "0"));
                out.add(new PropertyDef("android:stepSize", "Step size", TYPE_NUMBER, "1"));
                out.add(new PropertyDef("android:isIndicator", "Is indicator", TYPE_BOOLEAN, "false"));
                break;

            // ── SeekBar ──
            case ViewBean.VIEW_TYPE_WIDGET_SEEKBAR:
                out.add(new PropertyDef("android:max", "Max", TYPE_NUMBER, "100"));
                out.add(new PropertyDef("android:progress", "Progress", TYPE_NUMBER, "0"));
                out.add(new PropertyDef("android:min", "Min", TYPE_NUMBER, "0"));
                out.add(new PropertyDef("app:thumbTint", "Thumb tint", TYPE_COLOR));
                out.add(new PropertyDef("app:progressTint", "Progress tint", TYPE_COLOR));
                out.add(new PropertyDef("app:progressBackgroundTint", "Background tint", TYPE_COLOR));
                break;

            default:
                break;
        }

        // Everything the switch above does not know — every AndroidX widget (types 200+) and the
        // attributes Sketchware Pro supports — still gets an editable row. Without this an
        // AndroidX widget showed only the generic rows, so its app: attributes were unreachable.
        try {
            java.util.HashSet<String> already = new java.util.HashSet<String>();
            for (int i = 0; i < out.size(); i++) already.add(out.get(i).key);
            List<String> names = WidgetAttributes.forType(type);
            for (int i = 0; i < names.size(); i++) {
                String name = names.get(i);
                String key = WidgetAttributes.xmlKey(name);
                if (key == null || key.length() == 0 || already.contains(key)) continue;
                already.add(key);
                out.add(new PropertyDef(key, WidgetAttributes.label(name), selectorFor(name, key)));
            }
        } catch (Throwable ignored) {
        }
    }

    /** Selector for an attribute the switch does not know, guessed from its name. */
    private static int selectorFor(String name, String key) {
        String n = name == null ? "" : name.toLowerCase(java.util.Locale.US);
        if (n.contains("color") || n.contains("colour") || n.contains("tint")) {
            return TYPE_COLOR;
        }
        if (n.startsWith("show") || n.startsWith("is") || n.startsWith("enable") || n.startsWith("use")
                || n.startsWith("has") || n.endsWith("enabled") || n.endsWith("visible")
                || n.endsWith("fullwidth") || n.endsWith("loop") || n.endsWith("autoplay")
                || n.startsWith("auto")) {
            return TYPE_BOOLEAN;
        }
        if (n.contains("width") || n.contains("height") || n.contains("padding") || n.contains("margin")
                || n.contains("radius") || n.contains("elevation") || n.contains("size")
                || n.contains("spacing") || n.contains("thickness") || n.contains("offset")) {
            return TYPE_DIMENSION;
        }
        if (n.contains("drawable") || n.contains("icon") || n.contains("src")
                || n.contains("background")) {
            return TYPE_REFERENCE;
        }
        return TYPE_STRING;
    }

    private static void add(List<String> out, String... keys) {
        for (int i = 0; i < keys.length; i++) {
            out.add(keys[i]);
        }
    }

    // -------------------------------------------------------------------------
    // inject / convert field access (Java 7, no dependency on field presence)
    // -------------------------------------------------------------------------

    private static String safeGetInject(ViewBean bean) {
        try {
            return bean.inject;
        } catch (Throwable t) {
            return "";
        }
    }

    private static void safeSetInject(ViewBean bean, String value) {
        try {
            bean.inject = value == null ? "" : value;
        } catch (Throwable ignored) {
        }
    }

    private static String safeGetConvert(ViewBean bean) {
        try {
            return bean.convert;
        } catch (Throwable t) {
            return "";
        }
    }

    private static void safeSetConvert(ViewBean bean, String value) {
        try {
            bean.convert = value == null ? "" : value;
        } catch (Throwable ignored) {
        }
    }

    // -------------------------------------------------------------------------
    // Canvas preview: push the named attributes onto the real widget instance
    // -------------------------------------------------------------------------

    /**
     * Applies every named attribute of the bean to the live preview view.
     * Called by ViewPane after it has built / updated the view, so the canvas shows the
     * same values the generated XML will carry. Each group is guarded: a widget that does
     * not support an attribute simply ignores it, the editor never crashes.
     */
    public static void applyAttrs(android.view.View view, ViewBean bean) {
        if (view == null || bean == null) return;
        try { applyChip(view, bean); } catch (Throwable ignored) {}
        try { applyBottomNav(view, bean); } catch (Throwable ignored) {}
        try { applyTabs(view, bean); } catch (Throwable ignored) {}
        try { applyToolbar(view, bean); } catch (Throwable ignored) {}
        try { applyCompound(view, bean); } catch (Throwable ignored) {}
        try { applyCommon(view, bean); } catch (Throwable ignored) {}
        try { applyLottie(view, bean); } catch (Throwable ignored) {}
        try { applyAutoComplete(view, bean); } catch (Throwable ignored) {}
        try { applyExtras(view, bean); } catch (Throwable ignored) {}
        // attributes that had no applier at all (ellipsize, buttonTint, showDividers, minDate /
        // maxDate, endIconDrawable, passwordToggleEnabled, badge_text ...)
        try { PreviewExtras.apply(view, bean); } catch (Throwable ignored) {}
    }

    private static void applyChip(android.view.View view, ViewBean bean) {
        if (!(view instanceof com.google.android.material.chip.Chip)) return;
        com.google.android.material.chip.Chip chip = (com.google.android.material.chip.Chip) view;
        android.content.res.ColorStateList bg = csl(get(bean, "app:chipBackgroundColor"));
        if (bg != null) chip.setChipBackgroundColor(bg);
        android.content.res.ColorStateList sc = csl(get(bean, "app:chipStrokeColor"));
        if (sc != null) chip.setChipStrokeColor(sc);
        float sw = dimenPx(view.getContext(), get(bean, "app:chipStrokeWidth"), -1f);
        if (sw >= 0f) chip.setChipStrokeWidth(sw);
        float cr = dimenPx(view.getContext(), get(bean, "app:chipCornerRadius"), -1f);
        if (cr >= 0f) chip.setChipCornerRadius(cr);
        float cis = dimenPx(view.getContext(), get(bean, "app:chipIconSize"), -1f);
        if (cis >= 0f) chip.setChipIconSize(cis);
        String v = get(bean, "app:chipIconVisible");
        if (v.length() > 0) chip.setChipIconVisible(boolOf(v, true));
        String cv = get(bean, "app:closeIconVisible");
        if (cv.length() > 0) chip.setCloseIconVisible(boolOf(cv, true));
        String civ = get(bean, "app:checkedIconVisible");
        if (civ.length() > 0) chip.setCheckedIconVisible(boolOf(civ, true));
        String chk = get(bean, "android:checkable");
        if (chk.length() > 0) chip.setCheckable(boolOf(chk, false));
        int chipIcon = resId(view, get(bean, "app:chipIcon"));
        if (chipIcon != 0) chip.setChipIcon(view.getResources().getDrawable(chipIcon));
        int checkedIcon = resId(view, get(bean, "app:checkedIcon"));
        if (checkedIcon != 0) chip.setCheckedIcon(view.getResources().getDrawable(checkedIcon));
        int closeIcon = resId(view, get(bean, "app:closeIcon"));
        if (closeIcon != 0) chip.setCloseIcon(view.getResources().getDrawable(closeIcon));
    }

    private static void applyBottomNav(android.view.View view, ViewBean bean) {
        if (!(view instanceof com.google.android.material.bottomnavigation.BottomNavigationView)) return;
        com.google.android.material.bottomnavigation.BottomNavigationView nav =
                (com.google.android.material.bottomnavigation.BottomNavigationView) view;
        android.content.res.ColorStateList iconTint = csl(get(bean, "app:itemIconTint"));
        if (iconTint != null) nav.setItemIconTintList(iconTint);
        android.content.res.ColorStateList textColor = csl(get(bean, "app:itemTextColor"));
        if (textColor != null) nav.setItemTextColor(textColor);
        float iconSize = dimenPx(view.getContext(), get(bean, "app:itemIconSize"), -1f);
        if (iconSize >= 0f) nav.setItemIconSize((int) iconSize);
        int mode = intOf(get(bean, "app:labelVisibilityMode"), -1);
        if (mode >= 0) nav.setLabelVisibilityMode(mode);
    }

    private static void applyTabs(android.view.View view, ViewBean bean) {
        if (!(view instanceof com.google.android.material.tabs.TabLayout)) return;
        com.google.android.material.tabs.TabLayout tabs = (com.google.android.material.tabs.TabLayout) view;
        Integer indicator = colorOf(get(bean, "app:tabIndicatorColor"));
        if (indicator != null) tabs.setSelectedTabIndicatorColor(indicator.intValue());
        float indicatorHeight = dimenPx(view.getContext(), get(bean, "app:tabIndicatorHeight"), -1f);
        if (indicatorHeight >= 0f) tabs.setSelectedTabIndicatorHeight((int) indicatorHeight);
        android.content.res.ColorStateList normal = csl(get(bean, "app:tabTextColor"));
        android.content.res.ColorStateList selected = csl(get(bean, "app:tabSelectedTextColor"));
        if (normal != null || selected != null) {
            // TabLayout has only setTabTextColors(int, int) and (ColorStateList) — there is no
            // (ColorStateList, ColorStateList) overload. Keep whichever side was not written.
            android.content.res.ColorStateList cur = tabs.getTabTextColors();
            int normalColor = normal != null ? normal.getDefaultColor()
                    : (cur != null ? cur.getDefaultColor() : 0xFF000000);
            int selectedColor = selected != null
                    ? selected.getColorForState(new int[]{android.R.attr.state_selected}, normalColor)
                    : (cur != null ? cur.getColorForState(new int[]{android.R.attr.state_selected}, normalColor) : normalColor);
            tabs.setTabTextColors(normalColor, selectedColor);
        }
        int tabMode = intOf(get(bean, "app:tabMode"), -1);
        if (tabMode >= 0) tabs.setTabMode(tabMode);
        int tabGravity = intOf(get(bean, "app:tabGravity"), -1);
        if (tabGravity >= 0) tabs.setTabGravity(tabGravity);
    }

    private static void applyToolbar(android.view.View view, ViewBean bean) {
        if (view instanceof androidx.appcompat.widget.Toolbar) {
            androidx.appcompat.widget.Toolbar toolbar = (androidx.appcompat.widget.Toolbar) view;
            Integer title = colorOf(get(bean, "app:titleTextColor"));
            if (title != null) toolbar.setTitleTextColor(title.intValue());
            Integer subtitle = colorOf(get(bean, "app:subtitleTextColor"));
            if (subtitle != null) toolbar.setSubtitleTextColor(subtitle.intValue());
        }
        if (view instanceof com.google.android.material.appbar.MaterialToolbar) {
            Integer navTint = colorOf(get(bean, "app:navigationIconTint"));
            if (navTint != null) {
                ((com.google.android.material.appbar.MaterialToolbar) view).setNavigationIconTint(navTint.intValue());
            }
        }
    }

    private static void applyCompound(android.view.View view, ViewBean bean) {
        if (view instanceof android.widget.CompoundButton) {
            android.content.res.ColorStateList buttonTint = csl(get(bean, "app:buttonTint"));
            if (buttonTint != null) ((android.widget.CompoundButton) view).setButtonTintList(buttonTint);
        }
        if (view instanceof androidx.appcompat.widget.SwitchCompat) {
            androidx.appcompat.widget.SwitchCompat sw = (androidx.appcompat.widget.SwitchCompat) view;
            android.content.res.ColorStateList thumb = csl(get(bean, "app:thumbTint"));
            if (thumb != null) sw.setThumbTintList(thumb);
            android.content.res.ColorStateList track = csl(get(bean, "app:trackTint"));
            if (track != null) sw.setTrackTintList(track);
        }
    }

    private static void applyCommon(android.view.View view, ViewBean bean) {
        float elevation = dimenPx(view.getContext(), get(bean, "android:elevation"), -1f);
        if (elevation >= 0f) view.setElevation(elevation);
        if (view instanceof android.widget.LinearLayout) {
            String o = get(bean, "android:orientation");
            if (o.length() > 0) {
                int orientation;
                if (o.equalsIgnoreCase("horizontal")) orientation = 0;
                else if (o.equalsIgnoreCase("vertical")) orientation = 1;
                else orientation = intOf(o, -1);
                if (orientation >= 0) ((android.widget.LinearLayout) view).setOrientation(orientation);
            }
        }
    }

    private static void applyLottie(android.view.View view, ViewBean bean) {
        if (!(view instanceof com.airbnb.lottie.LottieAnimationView)) return;
        float speed = floatOf(get(bean, "app:lottie_speed"), -1f);
        if (speed > 0f) ((com.airbnb.lottie.LottieAnimationView) view).setSpeed(speed);
    }

    /**
     * Live preview for the attributes that used to be save-only: TextInputLayout, Chip, GridView,
     * SearchView, DatePicker, image tint, CircleImageView, Card, MaterialButton insets, Slider,
     * TabLayout, Toolbar, CollapsingToolbar, AutoComplete, Lottie, RecyclerView, BottomAppBar and
     * the Material progress indicators.
     */
    private static void applyExtras(android.view.View view, ViewBean bean) {
        android.content.Context ctx = view.getContext();

        // ---------- TextInputLayout ----------
        if (view instanceof com.google.android.material.textfield.TextInputLayout) {
            com.google.android.material.textfield.TextInputLayout til =
                    (com.google.android.material.textfield.TextInputLayout) view;
            Integer bg = colorOf(get(bean, "app:boxBackgroundColor"));
            if (bg != null) til.setBoxBackgroundColor(bg.intValue());
            int max = intOf(get(bean, "app:counterMaxLength"), Integer.MIN_VALUE);
            if (max != Integer.MIN_VALUE) til.setCounterMaxLength(max);
            android.content.res.ColorStateList helper = csl(get(bean, "app:helperTextTextColor"));
            if (helper != null) til.setHelperTextColor(helper);
            android.content.res.ColorStateList endTint = csl(get(bean, "app:endIconTint"));
            if (endTint != null) til.setEndIconTintList(endTint);
            android.content.res.ColorStateList startTint = csl(get(bean, "app:startIconTint"));
            if (startTint != null) til.setStartIconTintList(startTint);
            String ph = get(bean, "app:placeholderText");
            if (ph.length() > 0) til.setPlaceholderText(ph);
            String exp = get(bean, "app:expandedHintEnabled");
            if (exp.length() > 0) til.setExpandedHintEnabled(boolOf(exp, true));
        }

        // ---------- Chip ----------
        if (view instanceof com.google.android.material.chip.Chip) {
            com.google.android.material.chip.Chip chip = (com.google.android.material.chip.Chip) view;
            android.content.res.ColorStateList ci = csl(get(bean, "app:chipIconTint"));
            if (ci != null) chip.setChipIconTint(ci);
            android.content.res.ColorStateList cl = csl(get(bean, "app:closeIconTint"));
            if (cl != null) chip.setCloseIconTint(cl);
            android.content.res.ColorStateList ck = csl(get(bean, "app:checkedIconTint"));
            if (ck != null) chip.setCheckedIconTint(ck);
            float mh = dimenPx(ctx, get(bean, "app:chipMinHeight"), -1f);
            if (mh >= 0f) chip.setChipMinHeight(mh);
            String sl = get(bean, "app:singleLine");
            if (sl.length() > 0) chip.setSingleLine(boolOf(sl, true));
        }

        // ---------- GridView ----------
        if (view instanceof android.widget.GridView) {
            android.widget.GridView gv = (android.widget.GridView) view;
            int cw = (int) dimenPx(ctx, get(bean, "android:columnWidth"), -1f);
            if (cw >= 0) gv.setColumnWidth(cw);
            int nc = intOf(get(bean, "android:numColumns"), Integer.MIN_VALUE);
            if (nc != Integer.MIN_VALUE) gv.setNumColumns(nc);
            int hs = (int) dimenPx(ctx, get(bean, "android:horizontalSpacing"), -1f);
            if (hs >= 0) gv.setHorizontalSpacing(hs);
            int vs = (int) dimenPx(ctx, get(bean, "android:verticalSpacing"), -1f);
            if (vs >= 0) gv.setVerticalSpacing(vs);
            int sm = intOf(get(bean, "android:stretchMode"), Integer.MIN_VALUE);
            if (sm != Integer.MIN_VALUE) gv.setStretchMode(sm);
        }

        // ---------- SearchView ----------
        if (view instanceof androidx.appcompat.widget.SearchView) {
            androidx.appcompat.widget.SearchView sv = (androidx.appcompat.widget.SearchView) view;
            String qh = get(bean, "app:queryHint");
            if (qh.length() == 0) qh = get(bean, "app:defaultQueryHint");
            if (qh.length() > 0) sv.setQueryHint(qh);
            String ibd = get(bean, "app:iconifiedByDefault");
            if (ibd.length() > 0) sv.setIconifiedByDefault(boolOf(ibd, true));
        }

        // ---------- DatePicker ----------
        if (view instanceof android.widget.DatePicker) {
            String mode = get(bean, "android:datePickerMode");
            if (mode.length() > 0) {
                ((android.widget.DatePicker) view).setCalendarViewShown(mode.toLowerCase().contains("calendar"));
            }
        }

        // ---------- image tint (ImageView / ImageButton / CircleImageView / Shapeable) ----------
        if (view instanceof android.widget.ImageView) {
            android.content.res.ColorStateList tint = csl(get(bean, "android:tint"));
            if (tint != null) ((android.widget.ImageView) view).setImageTintList(tint);
        }

        // ---------- CircleImageView ----------
        if (view instanceof de.hdodenhof.circleimageview.CircleImageView) {
            String overlay = get(bean, "app:civ_border_overlay");
            if (overlay.length() > 0) {
                ((de.hdodenhof.circleimageview.CircleImageView) view).setBorderOverlay(boolOf(overlay, false));
            }
        }

        // ---------- Card ----------
        if (view instanceof androidx.cardview.widget.CardView) {
            String pco = get(bean, "app:cardPreventCornerOverlap");
            if (pco.length() > 0) {
                ((androidx.cardview.widget.CardView) view).setPreventCornerOverlap(boolOf(pco, true));
            }
        }

        // ---------- MaterialButton / Extended FAB ----------
        if (view instanceof com.google.android.material.button.MaterialButton) {
            com.google.android.material.button.MaterialButton mb =
                    (com.google.android.material.button.MaterialButton) view;
            int top = (int) dimenPx(ctx, get(bean, "app:insetTop"), -1f);
            if (top >= 0) mb.setInsetTop(top);
            int bottom = (int) dimenPx(ctx, get(bean, "app:insetBottom"), -1f);
            if (bottom >= 0) mb.setInsetBottom(bottom);
        }

        // ---------- Slider / RangeSlider ----------
        if (view instanceof com.google.android.material.slider.Slider) {
            com.google.android.material.slider.Slider sl = (com.google.android.material.slider.Slider) view;
            int halo = (int) dimenPx(ctx, get(bean, "app:haloRadius"), -1f);
            if (halo >= 0) sl.setHaloRadius(halo);
            float te = dimenPx(ctx, get(bean, "app:thumbElevation"), -1f);
            if (te >= 0f) sl.setThumbElevation(te);
            int th = (int) dimenPx(ctx, get(bean, "app:trackHeight"), -1f);
            if (th >= 0) sl.setTrackHeight(th);
            String tv = get(bean, "app:tickVisible");
            if (tv.length() > 0) sl.setTickVisible(boolOf(tv, false));
            android.content.res.ColorStateList ta = csl(get(bean, "app:tickColorActive"));
            if (ta != null) sl.setTickActiveTintList(ta);
            android.content.res.ColorStateList ti = csl(get(bean, "app:tickColorInactive"));
            if (ti != null) sl.setTickInactiveTintList(ti);
        }
        if (view instanceof com.google.android.material.slider.RangeSlider) {
            com.google.android.material.slider.RangeSlider rs = (com.google.android.material.slider.RangeSlider) view;
            int halo = (int) dimenPx(ctx, get(bean, "app:haloRadius"), -1f);
            if (halo >= 0) rs.setHaloRadius(halo);
            float te = dimenPx(ctx, get(bean, "app:thumbElevation"), -1f);
            if (te >= 0f) rs.setThumbElevation(te);
            int th = (int) dimenPx(ctx, get(bean, "app:trackHeight"), -1f);
            if (th >= 0) rs.setTrackHeight(th);
            String tv = get(bean, "app:tickVisible");
            if (tv.length() > 0) rs.setTickVisible(boolOf(tv, false));
            android.content.res.ColorStateList ta = csl(get(bean, "app:tickColorActive"));
            if (ta != null) rs.setTickActiveTintList(ta);
            android.content.res.ColorStateList ti = csl(get(bean, "app:tickColorInactive"));
            if (ti != null) rs.setTickInactiveTintList(ti);
        }

        // ---------- TabLayout ----------
        if (view instanceof com.google.android.material.tabs.TabLayout) {
            com.google.android.material.tabs.TabLayout tl = (com.google.android.material.tabs.TabLayout) view;
            String full = get(bean, "app:tabIndicatorFullWidth");
            if (full.length() > 0) tl.setTabIndicatorFullWidth(boolOf(full, true));
            int grav = intOf(get(bean, "app:tabIndicatorGravity"), Integer.MIN_VALUE);
            if (grav != Integer.MIN_VALUE) tl.setSelectedTabIndicatorGravity(grav);
            android.content.res.ColorStateList ripple = csl(get(bean, "app:tabRippleColor"));
            if (ripple != null) tl.setTabRippleColor(ripple);
            String unb = get(bean, "app:tabUnboundedRipple");
            if (unb.length() > 0) tl.setUnboundedRipple(boolOf(unb, false));
        }

        // ---------- Toolbar ----------
        if (view instanceof androidx.appcompat.widget.Toolbar) {
            int tms = (int) dimenPx(ctx, get(bean, "app:titleMarginStart"), -1f);
            if (tms >= 0) ((androidx.appcompat.widget.Toolbar) view).setTitleMarginStart(tms);
        }

        // ---------- CollapsingToolbarLayout ----------
        if (view instanceof com.google.android.material.appbar.CollapsingToolbarLayout) {
            com.google.android.material.appbar.CollapsingToolbarLayout ctl =
                    (com.google.android.material.appbar.CollapsingToolbarLayout) view;
            android.content.res.ColorStateList c = csl(get(bean, "app:collapsedTitleTextColor"));
            if (c != null) ctl.setCollapsedTitleTextColor(c);
            android.content.res.ColorStateList e = csl(get(bean, "app:expandedTitleTextColor"));
            if (e != null) ctl.setExpandedTitleTextColor(e);
        }

        // ---------- AutoCompleteTextView ----------
        if (view instanceof android.widget.AutoCompleteTextView) {
            int th = intOf(get(bean, "android:completionThreshold"), Integer.MIN_VALUE);
            if (th != Integer.MIN_VALUE) ((android.widget.AutoCompleteTextView) view).setThreshold(th);
        }

        // ---------- Lottie ----------
        if (view instanceof com.airbnb.lottie.LottieAnimationView) {
            com.airbnb.lottie.LottieAnimationView la = (com.airbnb.lottie.LottieAnimationView) view;
            int rm = intOf(get(bean, "app:lottie_repeatMode"), Integer.MIN_VALUE);
            if (rm != Integer.MIN_VALUE) la.setRepeatMode(rm);
            // setRenderMode takes the RenderMode enum in this Lottie version
            int rend = intOf(get(bean, "app:lottie_renderMode"), Integer.MIN_VALUE);
            if (rend >= 0 && rend < com.airbnb.lottie.RenderMode.values().length) {
                la.setRenderMode(com.airbnb.lottie.RenderMode.values()[rend]);
            }
            // LottieAnimationView has no setScale(float) — scale via scaleX/scaleY
            float sc = floatOf(get(bean, "app:lottie_scale"), -1f);
            if (sc > 0f) {
                la.setScaleX(sc);
                la.setScaleY(sc);
            }
        }

        // ---------- RecyclerView ----------
        if (view instanceof androidx.recyclerview.widget.RecyclerView) {
            androidx.recyclerview.widget.RecyclerView rv =
                    (androidx.recyclerview.widget.RecyclerView) view;
            int span = intOf(get(bean, "app:spanCount"), Integer.MIN_VALUE);
            String rev = get(bean, "app:reverseLayout");
            boolean reverse = rev.length() > 0 && boolOf(rev, false);
            if (span > 1) {
                rv.setLayoutManager(new androidx.recyclerview.widget.GridLayoutManager(ctx, span));
            } else if (rev.length() > 0 || rv.getLayoutManager() == null) {
                rv.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(
                        ctx, androidx.recyclerview.widget.LinearLayoutManager.VERTICAL, reverse));
            }
        }

        // ---------- BottomAppBar ----------
        if (view instanceof com.google.android.material.bottomappbar.BottomAppBar) {
            com.google.android.material.bottomappbar.BottomAppBar bar =
                    (com.google.android.material.bottomappbar.BottomAppBar) view;
            // this Material version has no setFabCradleVerticalOffset(float) — skip it
            String hide = get(bean, "app:hideOnScroll");
            if (hide.length() > 0) bar.setHideOnScroll(boolOf(hide, false));
            int fam = intOf(get(bean, "app:fabAnimationMode"), Integer.MIN_VALUE);
            if (fam != Integer.MIN_VALUE) bar.setFabAnimationMode(fam);
        }

        // ---------- Material progress indicators ----------
        if (view instanceof com.google.android.material.progressindicator.CircularProgressIndicator) {
            com.google.android.material.progressindicator.CircularProgressIndicator cpi =
                    (com.google.android.material.progressindicator.CircularProgressIndicator) view;
            int dir = intOf(get(bean, "app:indicatorDirectionCircular"), Integer.MIN_VALUE);
            if (dir != Integer.MIN_VALUE) cpi.setIndicatorDirection(dir);
            int anim = intOf(get(bean, "app:indeterminateAnimationType"), Integer.MIN_VALUE);
            if (anim != Integer.MIN_VALUE) cpi.setIndeterminateAnimationType(anim);
        }
        if (view instanceof com.google.android.material.progressindicator.LinearProgressIndicator) {
            com.google.android.material.progressindicator.LinearProgressIndicator lpi =
                    (com.google.android.material.progressindicator.LinearProgressIndicator) view;
            int dir = intOf(get(bean, "app:indicatorDirectionLinear"), Integer.MIN_VALUE);
            if (dir != Integer.MIN_VALUE) lpi.setIndicatorDirection(dir);
            int anim = intOf(get(bean, "app:indeterminateAnimationType"), Integer.MIN_VALUE);
            if (anim != Integer.MIN_VALUE) lpi.setIndeterminateAnimationType(anim);
        }
    }

    private static void applyAutoComplete(android.view.View view, ViewBean bean) {
        if (!(view instanceof android.widget.AutoCompleteTextView)) return;
        float width = dimenPx(view.getContext(), get(bean, "android:dropDownWidth"), -1f);
        if (width >= 0f) ((android.widget.AutoCompleteTextView) view).setDropDownWidth((int) width);
    }

    private static Integer colorOf(String value) {
        if (value == null) return null;
        String s = value.trim();
        if (s.length() == 0 || s.startsWith("@") || s.startsWith("?")) return null;
        try {
            return Integer.valueOf(android.graphics.Color.parseColor(s));
        } catch (Throwable ignored) {
        }
        try {
            String hex = s.startsWith("#") ? s.substring(1) : s;
            if (hex.length() == 6) hex = "FF" + hex;
            return Integer.valueOf((int) Long.parseLong(hex, 16));
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static android.content.res.ColorStateList csl(String value) {
        Integer c = colorOf(value);
        return c == null ? null : android.content.res.ColorStateList.valueOf(c.intValue());
    }

    private static boolean boolOf(String value, boolean fallback) {
        if (value == null) return fallback;
        String s = value.trim();
        if (s.equalsIgnoreCase("true") || s.equals("1")) return true;
        if (s.equalsIgnoreCase("false") || s.equals("0")) return false;
        return fallback;
    }

    private static int intOf(String value, int fallback) {
        try {
            return Integer.parseInt(value.trim());
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static float floatOf(String value, float fallback) {
        try {
            return Float.parseFloat(value.trim());
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    /** "12dp" / "12sp" / "12px" / "12" -> pixels. Returns fallback for empty or invalid input. */
    private static float dimenPx(android.content.Context ctx, String value, float fallback) {
        if (ctx == null || value == null) return fallback;
        // @dimen/... from the project's files/resource — resolved through ResourceResolver
        // (a @dimen used to be dropped, so every dimension attribute pointing at a project
        // dimen silently fell back to its default).
        try {
            String resolved = ResourceResolver.resolveDimenValue(value);
            if (resolved != null && !resolved.equals(value.trim())) value = resolved;
        } catch (Throwable ignored) {}
        String s = value.trim().toLowerCase(java.util.Locale.US);
        if (s.length() == 0 || s.startsWith("@") || s.startsWith("?")) return fallback;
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

    /** "@drawable/ic_x", "@mipmap/ic_x" or "ic_x" -> resource id, 0 when not found. */
    private static int resId(android.view.View view, String value) {
        if (view == null || value == null) return 0;
        String s = value.trim();
        if (s.length() == 0 || s.startsWith("?")) return 0;
        String type = "drawable";
        String name = s;
        if (s.startsWith("@")) {
            int slash = s.indexOf('/');
            if (slash > 0) {
                type = s.substring(1, slash);
                name = s.substring(slash + 1);
            } else {
                name = s.substring(1);
            }
        }
        try {
            return view.getResources().getIdentifier(name, type, view.getContext().getPackageName());
        } catch (Throwable ignored) {
            return 0;
        }
    }
}
