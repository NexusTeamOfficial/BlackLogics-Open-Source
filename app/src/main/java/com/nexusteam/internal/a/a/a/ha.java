package com.nexusteam.internal;
import com.nexusteam.blacklogics.R;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.util.Pair;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.android.dx.io.Opcodes;
import com.nexusteam.internal.beans.BlockBean;
import com.nexusteam.internal.beans.EventBean;
import com.nexusteam.internal.beans.ProjectFileBean;
import com.nexusteam.internal.beans.ViewBean;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class ha extends LinearLayout implements gi {

    String f247a;
    protected ViewBean b;
    protected ProjectFileBean c;
    protected HashMap<String, View> d = new HashMap<>();
    public boolean e = false;
    private gj f;

    public ha(Context context) {
        super(context);
        a(context);
    }

    private void a(Context context) {
        gz.a().a(context);
    }

    public void setProjectFileBean(ProjectFileBean projectFileBean) {
        this.c = projectFileBean;
    }

    public void a() {
        gz.a().b();
    }

    private static float parseFloatOr(String text, float fallback) {
        try {
            return Float.parseFloat(text.trim());
        } catch (Exception e) {
            return fallback;
        }
    }

    private static int intOr(String text, int fallback) {
        try {
            return Integer.parseInt(text.trim());
        } catch (Exception e) {
            return fallback;
        }
    }


    /** Default XML class name for Convert dialog (from registry / classInfo). */
    private static String defaultClassName(ViewBean bean) {
        if (bean == null) return "";
        try {
            ViewBeanXmlRegistry.Spec spec = ViewBeanXmlRegistry.get(bean.type);
            if (spec != null && spec.tag != null && spec.tag.length() > 0) return spec.tag;
        } catch (Throwable ignored) {}
        try {
            hc ci = bean.getClassInfo();
            if (ci != null && ci.a() != null) return ci.a();
        } catch (Throwable ignored) {}
        return "";
    }

    /**
     * Custom attributes row: ONLY free-form attrs the user typed.
     * Named attrs that already have dedicated property rows (trackThickness, colors, …)
     * must NOT appear here — that was the glitch.
     */
    private static String collectSetAttributes(ViewBean bean) {
        if (bean == null) return "";
        java.util.LinkedHashMap<String, String> map = new java.util.LinkedHashMap<String, String>();
        try {
            if (bean.attrs != null) {
                for (java.util.Map.Entry<String, String> e : bean.attrs.entrySet()) {
                    if (e.getKey() == null) continue;
                    if (ViewBeanXmlRegistry.ATTR_TAG.equals(e.getKey())) continue;
                    if (isManagedAttrKey(e.getKey())) continue;
                    if (e.getValue() != null && e.getValue().length() > 0) {
                        map.put(e.getKey(), e.getValue());
                    }
                }
            }
        } catch (Throwable ignored) {}
        // WidgetAttrBean only for keys that are NOT managed by a property row
        try {
            if (bean.attr != null) {
                String[] names = com.nexusteam.internal.beans.WidgetAttrBean.NAMES;
                for (int i = 0; i < names.length; i++) {
                    if (isManagedAttrKey(names[i])) continue;
                    String v = bean.attr.get(names[i]);
                    if (v != null && v.length() > 0 && !map.containsKey(names[i])) {
                        map.put(names[i], v);
                    }
                }
            }
        } catch (Throwable ignored) {}
        return ViewAttrs.serialize(map);
    }

    /** Keys that have their own property panel control — exclude from Custom attributes. */
    private static boolean isManagedAttrKey(String key) {
        if (key == null) return true;
        String k = key.trim();
        // layout / constraint rules handled by positioning rows
        if (k.startsWith("android:layout_") || k.startsWith("app:layout_constraint")) return true;
        if (k.startsWith("app:layout_gone")) return true;
        // Registry based (easy to extend)
        if (AttrRegistry.isManaged(k)) return true;
        // remaining special cases not yet in registry
        if (k.equals("android:indeterminate") || k.equals("android:hint") || k.equals("android:text")) return true;
        if (k.equals("android:fillViewport") || k.equals("android:scrollbars") || k.equals("android:fadeScrollbars")) return true;
        if (k.equals("android:nestedScrollingEnabled") || k.equals("android:measureAllChildren")) return true;
        if (k.equals("android:scrollbarStyle") || k.equals("android:foregroundGravity")) return true;
        if (k.equals("app:haloColor") || k.equals("app:cardCornerRadius") || k.equals("app:cardElevation")) return true;
        return false;
    }

    /**
     * Read attr — same pattern as layout.width / backgroundColor:
     *   1) WidgetAttrBean (first-class @Expose field, like LayoutBean)
     *   2) attrs map
     *   3) inject string
     */
    private static String attrOf(ViewBean bean, String key) {
        if (bean == null || key == null) return "";
        // 1) WidgetAttrBean — primary store (same idea as viewBean.layout.width)
        try {
            if (bean.attr == null) bean.attr = new com.nexusteam.internal.beans.WidgetAttrBean();
            String fromAttr = bean.attr.get(key);
            if (fromAttr != null && fromAttr.length() > 0) return fromAttr;
        } catch (Throwable ignored) {}
        // 2) attrs map + inject hydrate
        try { ViewAttrs.hydrate(bean); } catch (Throwable ignored) {}
        if (bean.attrs != null) {
            String v = bean.attrs.get(key);
            if (v != null && v.length() > 0) return v;
        }
        // 3) inject text fallback
        try {
            String inject = bean.inject;
            if (inject != null && inject.length() > 0) {
                String[] parts = inject.replace('\n', ';').split(";");
                for (int i = 0; i < parts.length; i++) {
                    String p = parts[i].trim();
                    int eq = p.indexOf('=');
                    if (eq <= 0) continue;
                    String k = p.substring(0, eq).trim();
                    if (key.equals(k)) {
                        String val = p.substring(eq + 1).trim();
                        if (val.length() >= 2
                                && ((val.charAt(0) == '"' && val.charAt(val.length() - 1) == '"')
                                || (val.charAt(0) == '\'' && val.charAt(val.length() - 1) == '\''))) {
                            val = val.substring(1, val.length() - 1);
                        }
                        return val;
                    }
                }
            }
        } catch (Throwable ignored) {}
        return "";
    }

    /**
     * Write attr — same pattern as layout.width = value:
     *   WidgetAttrBean field + attrs map + inject (all three stay in sync)
     */
    private static void putAttr(ViewBean bean, String key, String value) {
        if (bean == null || key == null) return;
        String v = (value == null) ? "" : value.trim();

        // 1) WidgetAttrBean — primary (Gson @Expose, survives save like LayoutBean)
        try {
            if (bean.attr == null) bean.attr = new com.nexusteam.internal.beans.WidgetAttrBean();
            bean.attr.set(key, v.length() == 0 ? null : v);
        } catch (Throwable ignored) {}

        // 2) attrs map (used by hj.applyExtraAttrs)
        if (bean.attrs == null) {
            bean.attrs = new java.util.LinkedHashMap<String, String>();
        }
        if (v.length() == 0) {
            bean.attrs.remove(key);
        } else {
            bean.attrs.put(key, v);
        }

        // 3) inject string (legacy / free-form path)
        try { ViewAttrs.persist(bean); } catch (Throwable ignored) {}
    }

    /** Map attr string value to radio index using fa options. Returns 0 if not found. */
    private static int attrIndex(String propertyKey, String attrValue) {
        if (attrValue == null || attrValue.trim().length() == 0) return 0;
        Pair[] opts = fa.a(propertyKey);
        if (opts == null) return 0;
        String want = attrValue.trim().toLowerCase();
        // strip quotes
        if (want.length() >= 2 && ((want.charAt(0) == '"' && want.charAt(want.length()-1) == '"')
                || (want.charAt(0) == '\'' && want.charAt(want.length()-1) == '\''))) {
            want = want.substring(1, want.length() - 1);
        }
        for (int i = 0; i < opts.length; i++) {
            Pair p = opts[i];
            if (p.second != null && p.second.toString().toLowerCase().equals(want)) {
                return ((Integer) p.first).intValue();
            }
            if (String.valueOf(p.first).equals(want)) {
                return ((Integer) p.first).intValue();
            }
        }
        // "4" matches "4dp"
        String wantDp = want.endsWith("dp") ? want : (want + "dp");
        String wantNum = want.endsWith("dp") ? want.substring(0, want.length() - 2) : want;
        for (int i = 0; i < opts.length; i++) {
            Pair p = opts[i];
            if (p.second == null) continue;
            String s = p.second.toString().toLowerCase();
            if (s.equals(wantDp) || s.equals(wantNum) || s.replace("dp", "").equals(wantNum)) {
                return ((Integer) p.first).intValue();
            }
        }
        if ("true".equals(want) || "1".equals(want)) return 1;
        if ("false".equals(want) || "0".equals(want)) return 0;
        return 0;
    }


    /** Resolve gs value to attr string — supports Custom DP (Sketchware Pro). */
    private static String gsToAttr(gs gsVar) {
        if (gsVar == null) return "";
        try {
            if (gsVar.hasCustomValue()) {
                return gsVar.getCustomValue();
            }
        } catch (Throwable ignored) {}
        return attrValueFromIndex(gsVar.getKey(), gsVar.getValue());
    }

    /**
     * Load a dimension selector. If stored value is not in the fixed options,
     * treat as Custom DP so user-entered values round-trip.
     */
    private void loadDimenSelector(String propertyKey, String attrValue) {
        if (attrValue == null) attrValue = "";
        attrValue = attrValue.trim();
        if (attrValue.length() >= 2
                && ((attrValue.charAt(0) == '"' && attrValue.charAt(attrValue.length() - 1) == '"')
                || (attrValue.charAt(0) == '\'' && attrValue.charAt(attrValue.length() - 1) == '\''))) {
            attrValue = attrValue.substring(1, attrValue.length() - 1).trim();
        }
        int idx = attrIndex(propertyKey, attrValue);
        String matched = attrValueFromIndex(propertyKey, idx);
        boolean isCustom = attrValue.length() > 0
                && !attrValue.equalsIgnoreCase(matched)
                && !attrValue.equals(String.valueOf(idx));
        if (isCustom) {
            String cv = attrValue;
            if (!cv.endsWith("dp") && !cv.equals("match_parent") && !cv.equals("wrap_content")
                    && !cv.equals("auto_fit") && !cv.contains("%")
                    && cv.matches("^-?\\d+(\\.\\d+)?$")) {
                cv = cv + "dp";
            }
            gs gsVar = (gs) this.d.get(propertyKey);
            if (gsVar == null) {
                gsVar = new gs(getContext(), !this.e);
                gsVar.setOrientationItem(getOrientation());
                gsVar.setKey(propertyKey);
                gsVar.setTag(propertyKey);
                gsVar.setOnPropertyValueChangeListener(this);
                this.d.put(propertyKey, gsVar);
            }
            gsVar.setCustomValue(cv);
            safeAddView(gsVar);
        } else {
            b(propertyKey, idx);
        }
    }

    /** Reverse: index -> string value for putAttr */
    private static String attrValueFromIndex(String propertyKey, int index) {
        Pair[] opts = fa.a(propertyKey);
        if (opts == null) return String.valueOf(index);
        for (Pair p : opts) {
            if (((Integer) p.first).intValue() == index) {
                return p.second != null ? p.second.toString() : String.valueOf(index);
            }
        }
        return String.valueOf(index);
    }

    /** Parse #hex / @color/name / int via {@link ResourceResolver}. Empty → 0. */
    private static int parseColorAttr(String v) {
        if (v == null || v.trim().length() == 0) return 0;
        // 0 means "not set" for color picker when unresolved
        int c = ResourceResolver.resolveColor(v.trim(), 1); // 1 = not "empty 0"
        if (c == 1 && !v.trim().startsWith("#") && !v.trim().startsWith("@")
                && !v.trim().startsWith("0x") && !v.trim().startsWith("0X")) {
            // plain "1" unlikely; treat failed non-ref as 0
            try {
                return (int) Long.parseLong(v.trim());
            } catch (Exception e) {
                return 0;
            }
        }
        return c;
    }

    private static String colorToHex(int color) {
        // always full AARRGGBB so custom colors reopen correctly
        return String.format("#%08X", color);
    }

    private static boolean isColorProp(String str) {
        return "property_background_tint".equals(str)
                || "property_stroke_color".equals(str)
                || "property_chip_bg".equals(str)
                || "property_chip_stroke".equals(str)
                || "property_thumb_tint".equals(str)
                || "property_track_tint".equals(str)
                || "property_indicator_color".equals(str)
                || "property_track_color".equals(str)
                || "property_item_icon_tint".equals(str)
                || "property_item_text_color".equals(str)
                || "property_tab_indicator_color".equals(str)
                || "property_ripple_color".equals(str)
                || "property_icon_tint".equals(str);
    }

    /** true: value ek resource/theme reference hai ("?attr/colorPrimary", "@color/brand"), hex nahi. */
    private static boolean isColorRef(String v) {
        if (v == null) return false;
        String s = v.trim();
        return s.startsWith("?") || s.startsWith("@color/") || s.startsWith("@android:color/");
    }

    /**
     * Adds ONE property row. Never throws: a single row that cannot be built (missing attr, odd
     * class, bad colour value) used to abort the whole panel, which is why a widget could show no
     * attributes at all.
     */
    private void a(ViewBean viewBean, String str) {
        try {
            aRow(viewBean, str);
        } catch (Throwable t) {
            android.util.Log.w("ha", "property row failed: " + str, t);
        }
    }

    private void aRow(ViewBean viewBean, String str) {
        // rows of the new widgets (CardView / MaterialCardView / Slider)
        if (str.equals("property_card_corner_radius")) {
            a(str, String.valueOf(viewBean.cardCornerRadius));
            return;
        }
        if (str.equals("property_card_elevation")) {
            a(str, String.valueOf(viewBean.cardElevation));
            return;
        }
        if (str.equals("property_slider_value_from")) {
            a(str, String.valueOf(viewBean.sliderValueFrom));
            return;
        }
        if (str.equals("property_slider_value_to")) {
            a(str, String.valueOf(viewBean.sliderValueTo));
            return;
        }
        if (str.equals("property_slider_value")) {
            a(str, String.valueOf(viewBean.sliderValue));
            return;
        }
        // ===== AttrRegistry based load (easy to extend) =====
        AttrRegistry.Def def = AttrRegistry.getByKey(str);
        if (def != null) {
            String value = attrOf(viewBean, def.attrName);
            if (def.type == AttrRegistry.TYPE_COLOR) {
                e(str, parseColorAttr(value));
                return;
            }
            if (def.type == AttrRegistry.TYPE_TEXT || def.type == AttrRegistry.TYPE_DIMEN) {
                a(str, value);
                return;
            }
            if (def.type == AttrRegistry.TYPE_SELECTOR) {
                b(str, attrIndex(str, value));
                return;
            }
            if (def.type == AttrRegistry.TYPE_RESOURCE) {
                // resource picker row (b with true flag if available)
                try {
                    b(str, value, true);
                } catch (Throwable t) {
                    a(str, value); // fallback to text
                }
                return;
            }
        }

        // Named Material / Chip / Switch / Nav attributes (stored in attrs map) - fallback / specials
        if (str.equals("property_corner_radius")) {
            a(str, attrOf(viewBean, "app:cornerRadius"));
            return;
        }
        if (str.equals("property_background_tint")) {
            e(str, parseColorAttr(attrOf(viewBean, "app:backgroundTint")));
            return;
        }
        if (str.equals("property_stroke_color")) {
            e(str, parseColorAttr(attrOf(viewBean, "app:strokeColor")));
            return;
        }
        if (str.equals("property_stroke_width")) {
            b(str, attrIndex(str, attrOf(viewBean, "app:strokeWidth")));
            return;
        }
        if (str.equals("property_chip_bg")) {
            e(str, parseColorAttr(attrOf(viewBean, "app:chipBackgroundColor")));
            return;
        }
        if (str.equals("property_chip_stroke")) {
            e(str, parseColorAttr(attrOf(viewBean, "app:chipStrokeColor")));
            return;
        }
        if (str.equals("property_chip_corner")) {
            b(str, attrIndex(str, attrOf(viewBean, "app:chipCornerRadius")));
            return;
        }
        if (str.equals("property_thumb_tint")) {
            e(str, parseColorAttr(attrOf(viewBean, "app:thumbTint")));
            return;
        }
        if (str.equals("property_track_tint")) {
            e(str, parseColorAttr(attrOf(viewBean, "app:trackTint")));
            return;
        }
        if (str.equals("property_indicator_color")) {
            e(str, parseColorAttr(attrOf(viewBean, "app:indicatorColor")));
            return;
        }
        if (str.equals("property_track_color")) {
            e(str, parseColorAttr(attrOf(viewBean, "app:trackColor")));
            return;
        }
        if (str.equals("property_item_icon_tint")) {
            e(str, parseColorAttr(attrOf(viewBean, "app:itemIconTint")));
            return;
        }
        if (str.equals("property_item_text_color")) {
            e(str, parseColorAttr(attrOf(viewBean, "app:itemTextColor")));
            return;
        }
        if (str.equals("property_tab_indicator_color")) {
            e(str, parseColorAttr(attrOf(viewBean, "app:tabIndicatorColor")));
            return;
        }
        if (str.equals("property_elevation_attr")) {
            b(str, attrIndex(str, attrOf(viewBean, "android:elevation")));
            return;
        }
        if (str.equals("property_icon_tint")) {
            e(str, parseColorAttr(attrOf(viewBean, "app:iconTint")));
            return;
        }
        if (str.equals("property_ripple_color")) {
            e(str, parseColorAttr(attrOf(viewBean, "app:rippleColor")));
            return;
        }

        // ---- extra named attrs load (Sketchware Pro style: radio / boolean / color) ----
        if (str.equals("property_chip_icon_visible")) { b(str, attrIndex(str, attrOf(viewBean, "app:chipIconVisible"))); return; }
        if (str.equals("property_close_icon_visible")) { b(str, attrIndex(str, attrOf(viewBean, "app:closeIconVisible"))); return; }
        if (str.equals("property_checkable_attr")) { b(str, attrIndex(str, attrOf(viewBean, "android:checkable"))); return; }
        if (str.equals("property_button_tint")) { e(str, parseColorAttr(attrOf(viewBean, "app:buttonTint"))); return; }
        if (str.equals("property_track_thickness")) {
            b(str, attrIndex(str, attrOf(viewBean, "app:trackThickness")));
            return;
        }
        if (str.equals("property_indicator_size")) {
            b(str, attrIndex(str, attrOf(viewBean, "app:indicatorSize")));
            return;
        }
        if (str.equals("property_corner_radius")) {
            b(str, attrIndex(str, attrOf(viewBean, "app:cornerRadius")));
            return;
        }
        if (str.equals("property_card_corner")) {
            b(str, attrIndex(str, attrOf(viewBean, "app:cardCornerRadius")));
            return;
        }
        if (str.equals("property_card_elevation")) {
            b(str, attrIndex(str, attrOf(viewBean, "app:cardElevation")));
            return;
        }
        if (str.equals("property_item_icon_size")) { a(str, attrOf(viewBean, "app:itemIconSize")); return; }
        if (str.equals("property_label_visibility")) { b(str, attrIndex(str, attrOf(viewBean, "app:labelVisibilityMode"))); return; }
        if (str.equals("property_tab_selected_text_color")) { e(str, parseColorAttr(attrOf(viewBean, "app:tabSelectedTextColor"))); return; }
        if (str.equals("property_tab_mode")) { b(str, attrIndex(str, attrOf(viewBean, "app:tabMode"))); return; }
        if (str.equals("property_tab_gravity")) { b(str, attrIndex(str, attrOf(viewBean, "app:tabGravity"))); return; }
        if (str.equals("property_tab_indicator_height")) { a(str, attrOf(viewBean, "app:tabIndicatorHeight")); return; }
        if (str.equals("property_halo_color")) { e(str, parseColorAttr(attrOf(viewBean, "app:haloColor"))); return; }
        if (str.equals("property_box_stroke_color")) { e(str, parseColorAttr(attrOf(viewBean, "app:boxStrokeColor"))); return; }
        if (str.equals("property_hint_text_color")) { e(str, parseColorAttr(attrOf(viewBean, "app:hintTextColor"))); return; }
        if (str.equals("property_box_background_mode")) { b(str, attrIndex(str, attrOf(viewBean, "app:boxBackgroundMode"))); return; }
        if (str.equals("property_box_stroke_width")) { a(str, attrOf(viewBean, "app:boxStrokeWidth")); return; }
        if (str.equals("property_helper_text")) { a(str, attrOf(viewBean, "app:helperText")); return; }
        if (str.equals("property_counter_enabled")) { b(str, attrIndex(str, attrOf(viewBean, "app:counterEnabled"))); return; }
        if (str.equals("property_title_attr")) { a(str, attrOf(viewBean, "app:title")); return; }
        if (str.equals("property_subtitle_attr")) { a(str, attrOf(viewBean, "app:subtitle")); return; }
        if (str.equals("property_title_text_color")) { e(str, parseColorAttr(attrOf(viewBean, "app:titleTextColor"))); return; }
        if (str.equals("property_subtitle_text_color")) { e(str, parseColorAttr(attrOf(viewBean, "app:subtitleTextColor"))); return; }
        if (str.equals("property_navigation_icon_tint")) { e(str, parseColorAttr(attrOf(viewBean, "app:navigationIconTint"))); return; }
        if (str.equals("property_calendar_view_shown")) { b(str, attrIndex(str, attrOf(viewBean, "android:calendarViewShown"))); return; }
        if (str.equals("property_spinners_shown")) { b(str, attrIndex(str, attrOf(viewBean, "android:spinnersShown"))); return; }
        if (str.equals("property_time_24hour")) { b(str, attrIndex(str, attrOf(viewBean, "android:timePickerMode"))); return; }
        if (str.equals("property_format_12h")) { i(str, attrOf(viewBean, "android:format12Hour")); return; }
        if (str.equals("property_format_24h")) { i(str, attrOf(viewBean, "android:format24Hour")); return; }
        if (str.equals("property_time_zone")) { h(str, attrOf(viewBean, "android:timeZone")); return; }
        // GridView — selectors + Custom DP support
        if (str.equals("property_grid_columns")) { b(str, attrIndex(str, attrOf(viewBean, "android:numColumns"))); return; }
        if (str.equals("property_grid_h_spacing")) { loadDimenSelector(str, attrOf(viewBean, "android:horizontalSpacing")); return; }
        if (str.equals("property_grid_v_spacing")) { loadDimenSelector(str, attrOf(viewBean, "android:verticalSpacing")); return; }
        if (str.equals("property_grid_stretch_mode")) { b(str, attrIndex(str, attrOf(viewBean, "android:stretchMode"))); return; }
        if (str.equals("property_grid_column_width")) { loadDimenSelector(str, attrOf(viewBean, "android:columnWidth")); return; }
        // SignInButton
        if (str.equals("property_button_size")) { b(str, attrIndex(str, attrOf(viewBean, "app:buttonSize"))); return; }
        if (str.equals("property_color_scheme")) { b(str, attrIndex(str, attrOf(viewBean, "app:colorScheme"))); return; }
        // AutoComplete / MultiAutoComplete — selectors + Custom DP for width
        if (str.equals("property_completion_threshold")) { b(str, attrIndex(str, attrOf(viewBean, "android:completionThreshold"))); return; }
        if (str.equals("property_dropdown_width")) { loadDimenSelector(str, attrOf(viewBean, "android:dropDownWidth")); return; }
        // Extra
        if (str.equals("property_chip_stroke_width")) { a(str, attrOf(viewBean, "app:chipStrokeWidth")); return; }
        if (str.equals("property_icon_resource")) { b(str, attrOf(viewBean, "app:icon"), true); return; }
        if (str.equals("property_tab_text_color")) { e(str, parseColorAttr(attrOf(viewBean, "app:tabTextColor"))); return; }
        if (str.equals("property_lottie_file")) { a(str, attrOf(viewBean, "app:lottie_fileName")); return; }
        if (str.equals("property_lottie_autoplay")) { b(str, attrIndex(str, attrOf(viewBean, "app:lottie_autoPlay"))); return; }
        if (str.equals("property_lottie_loop")) { b(str, attrIndex(str, attrOf(viewBean, "app:lottie_loop"))); return; }
        if (str.equals("property_lottie_speed")) { a(str, attrOf(viewBean, "app:lottie_speed")); return; }
        // Layout Manager → proper selector (Linear / Grid / Staggered) instead of free EditText
        if (str.equals("property_layout_manager")) {
            String lm = attrOf(viewBean, "app:layoutManager");
            if (lm == null || lm.length() == 0) lm = "LinearLayoutManager";
            b(str, lm);   // uses gv (radio selector)
            return;
        }
        if (str.equals("property_nested_scroll")) { b(str, attrIndex(str, attrOf(viewBean, "android:nestedScrollingEnabled"))); return; }
        if (str.equals("property_fill_viewport")) { b(str, attrIndex(str, attrOf(viewBean, "android:fillViewport"))); return; }
        if (str.equals("property_fade_scrollbars")) { b(str, attrIndex(str, attrOf(viewBean, "android:fadeScrollbars"))); return; }
        if (str.equals("property_measure_all_children")) { b(str, attrIndex(str, attrOf(viewBean, "android:measureAllChildren"))); return; }
        if (str.equals("property_scrollbars")) { b(str, attrIndex(str, attrOf(viewBean, "android:scrollbars"))); return; }
        if (str.equals("property_scrollbar_style")) { b(str, attrIndex(str, attrOf(viewBean, "android:scrollbarStyle"))); return; }
        if (str.equals("property_user_input_enabled")) { b(str, attrIndex(str, attrOf(viewBean, "app:userInputEnabled"))); return; }

        // Constraint bias — must load from attrs (putAttr writes app:layout_constraint*_bias)
        // Without this, dialog reopen shows empty/default after user set a value.
        if (str.equals("property_constraint_h_bias")) {
            a(str, attrOf(viewBean, "app:layout_constraintHorizontal_bias"));
            return;
        }
        if (str.equals("property_constraint_v_bias")) {
            a(str, attrOf(viewBean, "app:layout_constraintVertical_bias"));
            return;
        }

        // Free-form XML attributes (app:xxx / android:xxx) for Material & custom widgets
        if (str.equals("property_attributes")) {
            try { ViewAttrs.hydrate(viewBean); } catch (Throwable ignored) {}
            // Show only attributes the user has actually set (WidgetAttrBean + attrs map)
            a(str, collectSetAttributes(viewBean));
            return;
        }
        if (str.equals("property_convert")) {
            try { ViewAttrs.hydrate(viewBean); } catch (Throwable ignored) {}
            // Prefer explicit convert; else show current widget class name
            String conv = ViewAttrs.getConvert(viewBean);
            if (conv == null || conv.trim().length() == 0) {
                conv = defaultClassName(viewBean);
            }
            a(str, conv);
            return;
        }
        boolean z = !viewBean.getClassInfo().a("AdView");
        boolean z2 = viewBean.id.charAt(0) == '_';
        char c2 = 65535;
        switch (str.hashCode()) {
            case -1949646187:
                if (str.equals("property_background_resource")) {
                    c2 = 22;
                    break;
                }
                break;
            case -1919612745:
                if (str.equals("property_divider_height")) {
                    c2 = ' ';
                    break;
                }
                break;
            case -1667468645:
                if (str.equals("property_layout_width")) {
                    c2 = 1;
                    break;
                }
                break;
            case -1623888455:
                if (str.equals("property_scale_type")) {
                    c2 = 21;
                    break;
                }
                break;
            case -1567696407:
                if (str.equals("property_text_size")) {
                    c2 = 11;
                    break;
                }
                break;
            case -1553367436:
                if (str.equals("property_alpha")) {
                    c2 = 26;
                    break;
                }
                break;
            case -1545963919:
                if (str.equals("property_image")) {
                    c2 = 20;
                    break;
                }
                break;
            case -1543300075:
                if (str.equals("property_lines")) {
                    c2 = 17;
                    break;
                }
                break;
            case -1474767389:
                if (str.equals("property_layout_gravity")) {
                    c2 = 8;
                    break;
                }
                break;
            case -1368558981:
                if (str.equals("property_text_color")) {
                    c2 = 13;
                    break;
                }
                break;
            case -1353621303:
                if (str.equals("property_text_style")) {
                    c2 = 12;
                    break;
                }
                break;
            case -1260841412:
                if (str.equals("property_background_color")) {
                    c2 = 23;
                    break;
                }
                break;
            case -1244048924:
                if (str.equals("property_gravity")) {
                    c2 = 7;
                    break;
                }
                break;
            case -1019734351:
                if (str.equals("property_hint")) {
                    c2 = 14;
                    break;
                }
                break;
            case -1019380393:
                if (str.equals("property_text")) {
                    c2 = 10;
                    break;
                }
                break;
            case -1018178217:
                if (str.equals("property_progress")) {
                    c2 = '$';
                    break;
                }
                break;
            case -864174086:
                if (str.equals("property_max")) {
                    c2 = '#';
                    break;
                }
                break;
            case -782258371:
                if (str.equals("property_checked")) {
                    c2 = '\"';
                    break;
                }
                break;
            case -710204242:
                if (str.equals("property_weight_sum")) {
                    c2 = 6;
                    break;
                }
                break;
            case -584915214:
                if (str.equals("property_layout_height")) {
                    c2 = 2;
                    break;
                }
                break;
            case -576300200:
                if (str.equals("property_margin")) {
                    c2 = 3;
                    break;
                }
                break;
            case -522792099:
                if (str.equals("property_ime_option")) {
                    c2 = 19;
                    break;
                }
                break;
            case -512158157:
                if (str.equals("property_spinner_mode")) {
                    c2 = 31;
                    break;
                }
                break;
            case -420171003:
                if (str.equals("property_rotate")) {
                    c2 = 25;
                    break;
                }
                break;
            case -286582750:
                if (str.equals("property_weight")) {
                    c2 = 9;
                    break;
                }
                break;
            case -78143730:
                if (str.equals("property_progressbar_style")) {
                    c2 = '\'';
                    break;
                }
                break;
            case -56658399:
                if (str.equals("property_single_line")) {
                    c2 = 16;
                    break;
                }
                break;
            case -10402863:
                if (str.equals("property_indeterminate")) {
                    c2 = '(';
                    break;
                }
                break;
            case 20737408:
                if (str.equals("property_translation_x")) {
                    c2 = 27;
                    break;
                }
                break;
            case 20737409:
                if (str.equals("property_translation_y")) {
                    c2 = 28;
                    break;
                }
                break;
            case 235805286:
                if (str.equals("property_orientation")) {
                    c2 = 5;
                    break;
                }
                break;
            case 386320985:
                if (str.equals("property_scale_x")) {
                    c2 = 29;
                    break;
                }
                break;
            case 386320986:
                if (str.equals("property_scale_y")) {
                    c2 = 30;
                    break;
                }
                break;
            case 1096920256:
                if (str.equals("property_first_day_of_week")) {
                    c2 = '%';
                    break;
                }
                break;
            case 1118712953:
                if (str.equals("property_custom_view_listview")) {
                    c2 = '!';
                    break;
                }
                break;
            case 1160800983:
                if (str.equals("property_enabled")) {
                    c2 = 24;
                    break;
                }
                break;
            case 1357596613:
                if (str.equals("property_id")) {
                    c2 = 0;
                    break;
                }
                break;
            case 1618119219:
                if (str.equals("property_ad_size")) {
                    c2 = '&';
                    break;
                }
                break;
            case 1964055463:
                if (str.equals("property_padding")) {
                    c2 = 4;
                    break;
                }
                break;
            case 2101485653:
                if (str.equals("property_hint_color")) {
                    c2 = 15;
                    break;
                }
                break;
            case 2133471033:
                if (str.equals("property_input_type")) {
                    c2 = 18;
                    break;
                }
                break;
        }
        switch (c2) {
            case 0:
                a(str, z2 ? viewBean.id.substring(1) : viewBean.id, z2);
                return;
            case 1:
                a(str, viewBean.layout.width, z);
                return;
            case 2:
                a(str, viewBean.layout.height, z);
                return;
            case 3:
                a(str, viewBean.layout.marginLeft, viewBean.layout.marginTop, viewBean.layout.marginRight, viewBean.layout.marginBottom);
                return;
            case 4:
                a("property_padding", viewBean.layout.paddingLeft, viewBean.layout.paddingTop, viewBean.layout.paddingRight, viewBean.layout.paddingBottom);
                return;
            case 5:
                b(str, viewBean.layout.orientation);
                return;
            case 6:
                a(str, String.valueOf(viewBean.layout.weightSum));
                return;
            case 7:
                d(str, viewBean.layout.gravity);
                return;
            case 8:
                d(str, viewBean.layout.layoutGravity);
                return;
            case 9:
                a(str, String.valueOf(viewBean.layout.weight));
                return;
            case 10:
                a(str, viewBean.text.text);
                return;
            case 11:
                b(str, viewBean.text.textSize);
                return;
            case 12:
                b(str, viewBean.text.textType);
                return;
            case 13:
                e(str, viewBean.text.textColor);
                colorRefRow(str, "android:textColor", viewBean);
                return;
            case 14:
                a(str, viewBean.text.hint);
                return;
            case 15:
                e(str, viewBean.text.hintColor);
                colorRefRow(str, "android:textColorHint", viewBean);
                return;
            case 16:
                a(str, viewBean.text.singleLine);
                return;
            case 17:
                a(str, String.valueOf(viewBean.text.line));
                return;
            case 18:
                b(str, viewBean.text.inputType);
                return;
            case 19:
                b(str, viewBean.text.imeOption);
                return;
            case 20:
                b(str, viewBean.image.resName, true);
                return;
            case 21:
                b(str, viewBean.image.scaleType);
                return;
            case 22:
                b(str, viewBean.layout.backgroundResource, false);
                return;
            case 23:
                e(str, viewBean.layout.backgroundColor);
                colorRefRow(str, "android:background", viewBean);
                return;
            case 24:
                a(str, viewBean.enabled);
                return;
            case 25:
                a(str, String.valueOf(viewBean.image.rotate));
                return;
            case 26:
                a(str, String.valueOf(viewBean.alpha));
                return;
            case 27:
                a(str, String.valueOf(viewBean.translationX));
                return;
            case 28:
                a(str, String.valueOf(viewBean.translationY));
                return;
            case 29:
                a(str, String.valueOf(viewBean.scaleX));
                return;
            case 30:
                a(str, String.valueOf(viewBean.scaleY));
                return;
            case 31:
                b(str, viewBean.spinnerMode);
                return;
            case ' ':
                c(str, viewBean.dividerHeight);
                return;
            case '!':
                d(str, viewBean.customView);
                return;
            case '\"':
                a(str, viewBean.checked);
                return;
            case '#':
                a(str, String.valueOf(viewBean.max));
                return;
            case '$':
                a(str, String.valueOf(viewBean.progress));
                return;
            case '%':
                b(str, viewBean.firstDayOfWeek);
                return;
            case '&':
                b(str, viewBean.adSize);
                return;
            case '\'':
                c(str, viewBean.progressStyle);
                return;
            case '(':
                b(str, viewBean.indeterminate);
                return;
            default:
                return;
        }
    }

    public void setOnPropertyValueChangedListener(gj gjVar) {
        this.f = gjVar;
    }

    /** true while the rows are being (re)built: a row that gets its initial value must not write it back. */
    private boolean binding = false;
    /** What every row showed when the panel was built / last committed (key -> value). */
    private final java.util.HashMap<String, String> rowBaseline = new java.util.HashMap<String, String>();

    public void a(String str, ViewBean viewBean) {
        binding = true;
        try {
            bindRows(str, viewBean);
        } finally {
            binding = false;
            snapshotRows();
        }
    }

    private void bindRows(String str, ViewBean viewBean) {
        this.f247a = str;
        this.b = viewBean;
        try { ResourceResolver.setScId(str); } catch (Throwable ignored) {}
        // Always hydrate attrs from inject/convert so property rows show saved values
        try { ViewAttrs.hydrate(viewBean); } catch (Throwable ignored) {}
        try {
            if (viewBean.attr == null) viewBean.attr = new com.nexusteam.internal.beans.WidgetAttrBean();
        } catch (Throwable ignored) {}
        gz.a().b(this.b.getClassInfo().a());
        removeAllViews();
        if (viewBean.id.equals("_fab")) {
            f(viewBean);
            return;
        }
        if (getOrientation() == 1) {
            a("property_id", viewBean.id);
        }
        // Order (user request):
        //   Convert → Custom attributes → Width → Height → rest
        // Every stage is independent: if one of them fails for a widget, the others still render
        // (before this, one exception left the panel completely empty).
        try { eConvertAndAttributes(viewBean); } catch (Throwable t) { logStage("convert", t); }
        try { b(viewBean); } catch (Throwable t) { logStage("size", t); }
        try { addPositioningProperties(viewBean); } catch (Throwable t) { logStage("position", t); }
        try { e(viewBean); } catch (Throwable t) { logStage("widget", t); }
        try { c(viewBean); } catch (Throwable t) { logStage("extra", t); }
        try { d(viewBean); } catch (Throwable t) { logStage("common", t); }
        if (getOrientation() == 0) {
            a("property_id", viewBean.id);
        }
    }


    /**
     * When parent is RelativeLayout or ConstraintLayout, show positioning attributes.
     * View-target fields open a dialog listing sibling ViewBean ids + "parent".
     */
    /**
 * Single summary row for Relative / Constraint positioning.
 * Opens Material BottomSheet (PropertyPositionItem).
 */
private void addPositioningProperties(ViewBean viewBean) {
    if (viewBean == null || viewBean.id == null || viewBean.id.equals("_fab")) return;

    // 1. Try classInfo first
    hc parentInfo = viewBean.getParentClassInfo();
    boolean isRelative = parentInfo != null && parentInfo.a("RelativeLayout");
    boolean isConstraint = parentInfo != null && parentInfo.a("ConstraintLayout");

    // 2. Fallback: parentType number se check karo (zyada reliable)
    if (!isRelative && !isConstraint) {
        int pt = viewBean.parentType;
        // RelativeLayout = 1, ConstraintLayout = 43 (tumhare ViewBeanXmlRegistry ke hisaab se)
        if (pt == 1) isRelative = true;
        else if (pt == 43) isConstraint = true;
    }

    if (!isRelative && !isConstraint) return;

    // Siblings collect
    ArrayList<ViewBean> siblings = new ArrayList<ViewBean>();
    try {
        if (this.c != null && this.f247a != null) {
            ArrayList<ViewBean> all = ma.a(this.f247a).a(this.c.getXmlName());
            if (all != null) siblings.addAll(all);
        }
    } catch (Throwable ignored) {}

    PropertyPositionItem item = new PropertyPositionItem(getContext());
    item.bind(viewBean, siblings, isConstraint);
    item.setOnPropertyValueChangeListener(this);
    safeAddView(item);
}
    /** Boolean relative attr (true/false radio). */
    private void aBoolAttr(ViewBean viewBean, String propKey, String xmlAttr) {
        String v = attrOf(viewBean, xmlAttr);
        int idx = ("true".equalsIgnoreCase(v)) ? 1 : 0;
        b(propKey, idx);
        // store mapping on the gs widget via tag is hard; save path uses prop→xml map
    }

    /**
     * View-reference attr: shows current target id; click opens sibling list dialog.
     * Stored value is the raw id, or "parent", or empty.
     */
    private void aViewRef(ViewBean viewBean, String propKey, String xmlAttr) {
        String current = attrOf(viewBean, xmlAttr);
        if (current == null) current = "";
        android.util.Log.d("BL_ViewRef", "LOAD key=" + propKey + " xml=" + xmlAttr
                + " raw=" + current + " bean=" + (viewBean != null ? viewBean.id : "null")
                + " inject=" + (viewBean != null && viewBean.inject != null
                    ? viewBean.inject.substring(0, Math.min(80, viewBean.inject.length())) : "null"));
        // @id/xxx → xxx
        if (current.startsWith("@id/")) current = current.substring(4);
        if (current.startsWith("@+id/")) current = current.substring(5);
        a(propKey, current.length() == 0 ? "(none)" : current);
        // tell gp which id is "self" so picker excludes it
        try {
            View row = this.d.get(propKey);
            if (row instanceof gp && viewBean != null && viewBean.id != null) {
                ((gp) row).setSelfId(viewBean.id);
            }
        } catch (Throwable ignored) {}
    }


    /** Convert + Custom attributes only (called before width/height). */
    private void eConvertAndAttributes(ViewBean viewBean) {
        if (viewBean == null || viewBean.id == null) return;
        if (viewBean.id.equals("_fab")) return;
        // Convert + Custom attributes for every widget (user request)
        a(viewBean, "property_convert");
        a(viewBean, "property_attributes");
    }

    /**
     * Property keys ("property_text", "property_text_size" ...) of the rows this panel shows right
     * now. The row cache {@code d} also keeps rows of EARLIER widgets (they are re-used), so only
     * rows that are attached to the panel count.
     */
    public java.util.Set<String> shownRowKeys() {
        java.util.HashSet<String> out = new java.util.HashSet<String>();
        for (Map.Entry<String, View> e : this.d.entrySet()) {
            View v = e.getValue();
            if (v != null && v.getParent() != null && v.getVisibility() != View.GONE) out.add(e.getKey());
        }
        return out;
    }

    public void a(ViewBean viewBean) {
        binding = true;
        try {
            bindRows(viewBean);
        } finally {
            binding = false;
            snapshotRows();
        }
    }

    private void bindRows(ViewBean viewBean) {
        this.b = viewBean;
        removeAllViews();
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -1);
        layoutParams.gravity = 3;
        setLayoutParams(layoutParams);
        setGravity(3);
        ArrayList<String> a2 = gz.a().a(viewBean.getClassInfo().a());
        if (a2 == null) {
            c();
            return;
        }
        Iterator<String> it = a2.iterator();
        while (it.hasNext()) {
            a(viewBean, it.next());
        }
    }

    private void c() {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -1);
        layoutParams.gravity = 17;
        setLayoutParams(layoutParams);
        setGravity(17);
        TextView textView = new TextView(getContext());
        textView.setTextColor(getResources().getColor(R.color.grey));
        textView.setGravity(17);
        textView.setPadding(8, 8, 8, 8);
        textView.setTextSize(2, 12.0f);
        textView.setText(kq.a().a(getContext(), R.string.design_property_recent_message_nodata));
        safeAddView(textView);
    }

    public void b() {
    }

    public void b(ViewBean viewBean) {
        if (getOrientation() == 1) {
            a(kq.a().a(getResources(), R.string.property_header_layout));
        }
        hc classInfo = viewBean.getClassInfo();
        hc parentClassInfo = viewBean.getParentClassInfo();
        a(viewBean, "property_layout_width");
        a(viewBean, "property_layout_height");
        a(viewBean, "property_padding");
        a(viewBean, "property_margin");
        if (classInfo.a("LinearLayout")) {
            a(viewBean, "property_orientation");
            a(viewBean, "property_weight_sum");
            a(viewBean, "property_gravity");
        }
        if (classInfo.a("TextView")) {
            a(viewBean, "property_gravity");
        }
        // FrameLayout: gravity for children default + measureAllChildren
        if (classInfo.a("FrameLayout") && !classInfo.a("ScrollView")
                && !classInfo.a("HorizontalScrollView")
                && !classInfo.a("NestedScrollView")) {
            a(viewBean, "property_gravity");
            a(viewBean, "property_measure_all_children");
        }
        // Scroll containers
        if (classInfo.a("ScrollView") || classInfo.a("HorizontalScrollView")
                || classInfo.a("NestedScrollView")) {
            a(viewBean, "property_fill_viewport");
            a(viewBean, "property_scrollbars");
            a(viewBean, "property_fade_scrollbars");
            a(viewBean, "property_nested_scroll");
            a(viewBean, "property_scrollbar_style");
        }
        if (parentClassInfo != null) {
            if (parentClassInfo.a("LinearLayout")) {
                a(viewBean, "property_layout_gravity");
                a(viewBean, "property_weight");
            }
            if (parentClassInfo.a("ScrollView") || parentClassInfo.a("HorizontalScrollView")
                    || parentClassInfo.a("FrameLayout")
                    || parentClassInfo.a("NestedScrollView")) {
                a(viewBean, "property_layout_gravity");
            }
        }
    }

    public void c(ViewBean viewBean) {
        hc classInfo = viewBean.getClassInfo();
        if (classInfo.a("TextInputLayout")) {
            a(viewBean, "property_hint");
        }
        if (classInfo.a("TextView")) {
            if (getOrientation() == 1) {
                a(kq.a().a(getResources(), R.string.property_header_text));
            }
            a(viewBean, "property_text");
            a(viewBean, "property_text_size");
            a(viewBean, "property_text_style");
            a(viewBean, "property_text_color");
            if (classInfo.a("EditText")) {
                a(viewBean, "property_hint");
                a(viewBean, "property_hint_color");
                if (getOrientation() == 1) {
                    a(viewBean, "property_single_line");
                }
                a(viewBean, "property_lines");
                a(viewBean, "property_input_type");
                a(viewBean, "property_ime_option");
            }
            if (classInfo.b("TextView")) {
                if (getOrientation() == 1) {
                    a(viewBean, "property_single_line");
                }
                a(viewBean, "property_lines");
            }
        }
    }

    public void d(ViewBean viewBean) {
        hc classInfo = viewBean.getClassInfo();
        viewBean.getParentClassInfo();
        if (getOrientation() == 1) {
            if (classInfo.a("ImageView")) {
                a(kq.a().a(getResources(), R.string.property_header_image), (View.OnClickListener) new View.OnClickListener() {
                    public void onClick(View view) {
                        if (!ki.a() && !ha.this.e) {
                            ha.this.b();
                        }
                    }
                });
                a(viewBean, "property_image");
                a(viewBean, "property_scale_type");
            } else {
                a(kq.a().a(getResources(), R.string.property_header_image));
            }
        } else if (classInfo.a("ImageView")) {
            a(viewBean, "property_image");
            a(viewBean, "property_scale_type");
        }
        if (viewBean.type != 18) {
            a(viewBean, "property_background_resource");
            a(viewBean, "property_background_color");
        }
        if (getOrientation() == 1 && !classInfo.b("LinearLayout") && !classInfo.b("ScrollView") && !classInfo.b("HorizontalScrollView") && !classInfo.b("ListView") && !classInfo.b("FloatingActionButton")) {
            a(viewBean, "property_enabled");
        }
        a(viewBean, "property_rotate");
        a(viewBean, "property_alpha");
        a(viewBean, "property_translation_x");
        a(viewBean, "property_translation_y");
        a(viewBean, "property_scale_x");
        a(viewBean, "property_scale_y");
    }

    /**
     * Property rows are cached in this.d and re-added after removeAllViews().
     * If a row is requested twice in one pass (e.g. Card/Slider/ProgressBar blocks
     * overlap), a second addView() throws "child already has a parent".
     * Skip rows that are already attached here, and detach from any other parent.
     */
    private void safeAddView(View child) {
        if (child == null) return;
        android.view.ViewParent parent = child.getParent();
        if (parent == this) return;
        if (parent instanceof android.view.ViewGroup) {
            ((android.view.ViewGroup) parent).removeView(child);
        }
        addView(child);
    }

    private void logStage(String stage, Throwable t) {
        android.util.Log.w("ha", "property stage failed: " + stage, t);
    }

    public void e(ViewBean viewBean) {
        if (!viewBean.id.equals("_fab")) {
            hc classInfo = viewBean.getClassInfo();
            viewBean.getParentClassInfo();
            // a(...) not b(...): AppCompatSpinner / MaterialSpinner are Spinner subclasses and
            // used to get no spinner row at all (b() is an exact class name match).
            if (classInfo.a("Spinner")) {
                a(viewBean, "property_spinner_mode");
                a(viewBean, "property_custom_view_listview");
            }
            if (classInfo.a("ListView") || classInfo.a("ExpandableListView")
                    || classInfo.a("RecyclerView") || classInfo.a("GridView")) {
                a(viewBean, "property_divider_height");
                a(viewBean, "property_custom_view_listview");
            }
            if (classInfo.a("CompoundButton") && getOrientation() == 1) {
                a(viewBean, "property_checked");
            }
            // SeekBar + AppCompatSeekBar (its class chain contains SeekBar)
            if (classInfo.a("SeekBar")) {
                a(viewBean, "property_max");
                a(viewBean, "property_progress");
            }
            if (classInfo.a("CalendarView")) {
                a(viewBean, "property_first_day_of_week");
            }
            if (classInfo.a("AdView")) {
                a(viewBean, "property_ad_size");
            }
            if (classInfo.a("CircularProgressIndicator") || classInfo.a("LinearProgressIndicator")) {
                a(viewBean, "property_max");
                a(viewBean, "property_progress");
                a(viewBean, "property_indeterminate");
            }
            if (classInfo.a("CardView") || classInfo.a("MaterialCardView")) {
                a(viewBean, "property_card_corner_radius");
                a(viewBean, "property_card_elevation");
            }
            if (classInfo.a("Slider")) {
                a(viewBean, "property_slider_value_from");
                a(viewBean, "property_slider_value_to");
                a(viewBean, "property_slider_value");
            }
            // ProgressBar + ContentLoadingProgressBar (exact names: a Material indicator has its
            // own rows above and must not get the classic progressBarStyle / indeterminate rows)
            if (classInfo.b("ProgressBar") || classInfo.b("ContentLoadingProgressBar")) {
                a(viewBean, "property_max");
                a(viewBean, "property_progress");
                a(viewBean, "property_progressbar_style");
                a(viewBean, "property_indeterminate");
            }
            // RatingBar + AppCompatRatingBar: Max row = stars (numStars), Progress row = rating
            if (classInfo.a("RatingBar")) {
                a(viewBean, "property_max");
                a(viewBean, "property_progress");
            }
            // Named attributes – every new/Material widget gets proper rows
            if (classInfo.a("MaterialButton")) {
                a(viewBean, "property_corner_radius");
                a(viewBean, "property_background_tint");
                a(viewBean, "property_stroke_color");
                a(viewBean, "property_stroke_width");
                a(viewBean, "property_icon_tint");
                a(viewBean, "property_ripple_color");
                a(viewBean, "property_elevation_attr");
            }
            if (classInfo.a("MaterialCardView") || classInfo.a("CardView")) {
                a(viewBean, "property_card_corner_radius");
                a(viewBean, "property_card_elevation");
                a(viewBean, "property_stroke_color");
                a(viewBean, "property_stroke_width");
                a(viewBean, "property_elevation_attr");
            }
            if (classInfo.a("Chip") || classInfo.a("InputChip") || classInfo.a("FilterChip")
                    || classInfo.a("SuggestionChip")) {
                a(viewBean, "property_chip_bg");
                a(viewBean, "property_chip_stroke");
                a(viewBean, "property_chip_corner");
                a(viewBean, "property_stroke_width");
                a(viewBean, "property_chip_stroke_width");
                a(viewBean, "property_chip_icon_visible");
                a(viewBean, "property_close_icon_visible");
                a(viewBean, "property_checkable_attr");
                a(viewBean, "property_chip_icon");
                a(viewBean, "property_chip_icon_size");
                a(viewBean, "property_checked_icon");
                a(viewBean, "property_checked_icon_visible");
                a(viewBean, "property_close_icon");
            }
            // RadioGroup
            if (classInfo.a("RadioGroup")) {
                a(viewBean, "property_checked_button");
                a(viewBean, "property_orientation_rg");
            }
            // ChipGroup
            if (classInfo.a("ChipGroup")) {
                a(viewBean, "property_single_selection");
                a(viewBean, "property_selection_required");
                a(viewBean, "property_chip_spacing");
                a(viewBean, "property_chip_spacing_h");
                a(viewBean, "property_chip_spacing_v");
            }
            if (classInfo.a("SwitchMaterial") || classInfo.a("MaterialSwitch")
                    || classInfo.a("SwitchCompat")) {
                a(viewBean, "property_thumb_tint");
                a(viewBean, "property_track_tint");
            }
            if (classInfo.a("MaterialCheckBox") || classInfo.a("CheckBox")) {
                a(viewBean, "property_button_tint");
            }
            if (classInfo.a("CircularProgressIndicator") || classInfo.a("LinearProgressIndicator")) {
                a(viewBean, "property_indicator_color");
                a(viewBean, "property_track_color");
                a(viewBean, "property_track_thickness");
                a(viewBean, "property_indicator_size");
            }
            if (classInfo.a("BottomNavigationView")) {
                a(viewBean, "property_item_icon_tint");
                a(viewBean, "property_item_text_color");
                a(viewBean, "property_item_icon_size");
                a(viewBean, "property_label_visibility");
                a(viewBean, "property_elevation_attr");
            }
            if (classInfo.a("TabLayout")) {
                a(viewBean, "property_tab_indicator_color");
                a(viewBean, "property_item_text_color");
                a(viewBean, "property_tab_selected_text_color");
                a(viewBean, "property_tab_mode");
                a(viewBean, "property_tab_gravity");
                a(viewBean, "property_tab_indicator_height");
            }
            if (classInfo.a("Slider")) {
                a(viewBean, "property_slider_value_from");
                a(viewBean, "property_slider_value_to");
                a(viewBean, "property_slider_value");
                a(viewBean, "property_thumb_tint");
                a(viewBean, "property_track_tint");
                a(viewBean, "property_halo_color");
            }
            if (classInfo.a("TextInputLayout")) {
                a(viewBean, "property_box_stroke_color");
                a(viewBean, "property_hint_text_color");
                a(viewBean, "property_box_background_mode");
                a(viewBean, "property_box_stroke_width");
                a(viewBean, "property_helper_text");
                a(viewBean, "property_counter_enabled");
            }
            if (classInfo.a("MaterialToolbar") || classInfo.a("Toolbar")) {
                a(viewBean, "property_title_attr");
                a(viewBean, "property_subtitle_attr");
                a(viewBean, "property_title_text_color");
                a(viewBean, "property_subtitle_text_color");
                a(viewBean, "property_navigation_icon_tint");
                a(viewBean, "property_elevation_attr");
            }
            if (classInfo.a("DatePicker")) {
                a(viewBean, "property_calendar_view_shown");
                a(viewBean, "property_spinners_shown");
            }
            if (classInfo.a("TimePicker")) {
                a(viewBean, "property_time_24hour");
            }
            if (classInfo.a("DigitalClock") || classInfo.a("TextClock")) {
                a(viewBean, "property_format_12h");
                a(viewBean, "property_format_24h");
                a(viewBean, "property_time_zone");
            }
            if (classInfo.a("AnalogClock")) {
                a(viewBean, "property_elevation_attr");
            }
            if (classInfo.a("LottieAnimationView")) {
                a(viewBean, "property_lottie_file");
                a(viewBean, "property_lottie_autoplay");
                a(viewBean, "property_lottie_loop");
                a(viewBean, "property_lottie_speed");
            }
            if (classInfo.a("RecyclerView")) {
                a(viewBean, "property_layout_manager");
                a(viewBean, "property_nested_scroll");
            }
            if (classInfo.a("ViewPager2")) {
                a(viewBean, "property_user_input_enabled");
            }
            // ShapeableImageView
            if (classInfo.a("ShapeableImageView")) {
                a(viewBean, "property_corner_radius");
                a(viewBean, "property_stroke_color");
                a(viewBean, "property_stroke_width");
            }
            // ExtendedFloatingActionButton
            if (classInfo.a("ExtendedFloatingActionButton")) {
                a(viewBean, "property_icon_tint");
                a(viewBean, "property_background_tint");
                a(viewBean, "property_corner_radius");
                a(viewBean, "property_stroke_color");
                a(viewBean, "property_stroke_width");
                a(viewBean, "property_ripple_color");
                a(viewBean, "property_icon_resource");
            }
            // GridView — customView + all grid attrs (Sketchware Pro style)
            if (classInfo.a("GridView") || classInfo.b("GridView")) {
                a(viewBean, "property_custom_view_listview");
                a(viewBean, "property_divider_height");
                a(viewBean, "property_grid_columns");
                a(viewBean, "property_grid_h_spacing");
                a(viewBean, "property_grid_v_spacing");
                a(viewBean, "property_grid_stretch_mode");
                a(viewBean, "property_grid_column_width");
            }
            // SignInButton
            if (classInfo.a("SignInButton")) {
                a(viewBean, "property_button_size");
                a(viewBean, "property_color_scheme");
            }
            // AutoCompleteTextView + MultiAutoCompleteTextView (Sketchware Pro style)
            if (classInfo.a("AutoCompleteTextView") || classInfo.b("AutoCompleteTextView")
                    || classInfo.a("MultiAutoCompleteTextView") || classInfo.b("MultiAutoCompleteTextView")) {
                a(viewBean, "property_completion_threshold");
                a(viewBean, "property_dropdown_width");
            }
            // Chip extra stroke width
            if (classInfo.a("Chip") || classInfo.a("InputChip") || classInfo.a("FilterChip")
                    || classInfo.a("SuggestionChip")) {
                a(viewBean, "property_chip_stroke_width");
            }
            // TabLayout text color
            if (classInfo.a("TabLayout")) {
                a(viewBean, "property_tab_text_color");
            }

            // card attributes
            if (classInfo.a("MaterialCardView") || classInfo.a("CardView")) {
                a(viewBean, "property_card_background_color");
                a(viewBean, "property_card_use_compat_padding");
                a(viewBean, "property_card_prevent_corner_overlap");
                a(viewBean, "property_content_padding");
            }
            // mbutton attributes
            if (classInfo.a("MaterialButton") || classInfo.a("ExtendedFloatingActionButton")) {
                a(viewBean, "property_checked_icon_tint");
                a(viewBean, "property_icon_gravity");
                a(viewBean, "property_icon_padding");
                a(viewBean, "property_icon_size");
                a(viewBean, "property_inset_top");
                a(viewBean, "property_inset_bottom");
            }
            // chip attributes
            if (classInfo.a("Chip") || classInfo.a("InputChip") || classInfo.a("FilterChip") || classInfo.a("SuggestionChip")) {
                a(viewBean, "property_chip_min_height");
                a(viewBean, "property_single_line_attr");
                a(viewBean, "property_chip_icon_tint");
                a(viewBean, "property_close_icon_tint");
            }
            // switch attributes
            if (classInfo.a("CompoundButton")) {
                a(viewBean, "property_show_text");
                a(viewBean, "property_switch_padding");
                a(viewBean, "property_text_on");
                a(viewBean, "property_text_off");
                a(viewBean, "property_thumb_icon");
                a(viewBean, "property_thumb_icon_tint");
                a(viewBean, "property_track_decoration_tint");
            }
            // slider attributes
            if (classInfo.a("Slider")) {
                a(viewBean, "property_track_color_active");
                a(viewBean, "property_track_color_inactive");
                a(viewBean, "property_thumb_color");
                a(viewBean, "property_tick_color_active");
                a(viewBean, "property_tick_color_inactive");
                a(viewBean, "property_track_height");
                a(viewBean, "property_thumb_radius");
                a(viewBean, "property_halo_radius");
                a(viewBean, "property_thumb_elevation");
                a(viewBean, "property_label_behavior");
                a(viewBean, "property_tick_visible");
                a(viewBean, "property_track_corner_radius");
                a(viewBean, "property_show_animation_behavior");
                a(viewBean, "property_hide_animation_behavior");
            }
            // progress attributes
            if (classInfo.a("CircularProgressIndicator") || classInfo.a("LinearProgressIndicator")) {
                a(viewBean, "property_indicator_inset");
                a(viewBean, "property_indicator_direction_circular");
                a(viewBean, "property_indicator_direction_linear");
                a(viewBean, "property_indeterminate_animation_type");
            }
            // bottomnav attributes
            if (classInfo.a("BottomNavigationView")) {
                a(viewBean, "property_item_ripple_color");
                a(viewBean, "property_menu");
                a(viewBean, "property_item_background");
                a(viewBean, "property_item_horizontal_padding");
                a(viewBean, "property_item_icon_padding");
            }
            // tabs attributes
            if (classInfo.a("TabLayout")) {
                a(viewBean, "property_tab_icon_tint");
                a(viewBean, "property_tab_ripple_color");
                a(viewBean, "property_tab_indicator_gravity");
                a(viewBean, "property_tab_indicator_full_width");
                a(viewBean, "property_tab_inline_label");
                a(viewBean, "property_tab_unbounded_ripple");
                a(viewBean, "property_tab_background");
            }
            // textinput attributes
            if (classInfo.a("TextInputLayout")) {
                a(viewBean, "property_box_background_color");
                a(viewBean, "property_box_corner_radius_top_start");
                a(viewBean, "property_box_corner_radius_top_end");
                a(viewBean, "property_box_corner_radius_bottom_start");
                a(viewBean, "property_box_corner_radius_bottom_end");
                a(viewBean, "property_hint_enabled");
                a(viewBean, "property_helper_text_text_color");
                a(viewBean, "property_error_enabled");
                a(viewBean, "property_counter_max_length");
                a(viewBean, "property_end_icon_mode");
                a(viewBean, "property_end_icon_tint");
                a(viewBean, "property_start_icon_drawable");
                a(viewBean, "property_start_icon_tint");
                a(viewBean, "property_prefix_text");
                a(viewBean, "property_suffix_text");
                a(viewBean, "property_placeholder_text");
                a(viewBean, "property_expanded_hint_enabled");
                a(viewBean, "property_use_material_theme_colors");
                a(viewBean, "property_checked_state");
                a(viewBean, "property_error_shown");
            }
            // toolbar attributes
            if (classInfo.a("MaterialToolbar") || classInfo.a("Toolbar")) {
                a(viewBean, "property_navigation_icon");
                a(viewBean, "property_title_centered");
                a(viewBean, "property_subtitle_centered");
                a(viewBean, "property_title_margin_start");
            }
            // recycler attributes
            if (classInfo.a("RecyclerView")) {
                a(viewBean, "property_span_count");
                a(viewBean, "property_reverse_layout");
                a(viewBean, "property_clip_to_padding");
                a(viewBean, "property_over_scroll_mode");
                a(viewBean, "property_listitem");
            }
            // lottie attributes
            if (classInfo.a("LottieAnimationView")) {
                a(viewBean, "property_lottie_raw_res");
                a(viewBean, "property_lottie_url");
                a(viewBean, "property_lottie_repeat_count");
                a(viewBean, "property_lottie_repeat_mode");
                a(viewBean, "property_lottie_progress");
                a(viewBean, "property_lottie_scale");
                a(viewBean, "property_lottie_color_filter");
                a(viewBean, "property_lottie_render_mode");
            }
            // civ attributes
            if (classInfo.a("CircleImageView")) {
                a(viewBean, "property_civ_border_width");
                a(viewBean, "property_civ_border_color");
                a(viewBean, "property_civ_border_overlay");
                a(viewBean, "property_civ_circle_background_color");
            }
            // shapeable attributes
            if (classInfo.a("ShapeableImageView")) {
                a(viewBean, "property_shape_appearance_overlay");
            }
            // navview attributes
            if (classInfo.a("NavigationView")) {
                a(viewBean, "property_header_layout");
                a(viewBean, "property_item_shape_fill_color");
            }
            // search attributes
            if (classInfo.a("SearchView")) {
                a(viewBean, "property_query_hint");
                a(viewBean, "property_iconified_by_default");
                a(viewBean, "property_search_icon");
                a(viewBean, "property_default_query_hint");
                a(viewBean, "property_query_background");
            }
            // collapsing attributes
            if (classInfo.a("CollapsingToolbarLayout")) {
                a(viewBean, "property_expanded_title_text_color");
                a(viewBean, "property_collapsed_title_text_color");
                a(viewBean, "property_content_scrim");
                a(viewBean, "property_status_bar_scrim");
                a(viewBean, "property_expanded_title_gravity");
                a(viewBean, "property_title_enabled");
                a(viewBean, "property_scrim_animation_duration");
                a(viewBean, "property_elevation_attr");
            }
            // bottomappbar attributes
            if (classInfo.a("BottomAppBar")) {
                a(viewBean, "property_fab_alignment_mode");
                a(viewBean, "property_fab_animation_mode");
                a(viewBean, "property_hide_on_scroll");
                a(viewBean, "property_fab_cradle_margin");
                a(viewBean, "property_fab_cradle_rounded_corner_radius");
                a(viewBean, "property_fab_cradle_vertical_offset");
            }
            // grid attributes
            if (classInfo.a("GridLayout")) {
                a(viewBean, "property_column_count");
                a(viewBean, "property_row_count");
                a(viewBean, "property_use_default_margins");
                a(viewBean, "property_alignment_mode");
            }
            // table attributes
            if (classInfo.a("TableLayout")) {
                a(viewBean, "property_stretch_columns");
                a(viewBean, "property_shrink_columns");
                a(viewBean, "property_collapse_columns");
            }
            // datepicker attributes
            if (classInfo.a("DatePicker")) {
                a(viewBean, "property_date_picker_mode");
            }
            // timepicker attributes
            if (classInfo.a("TimePicker")) {
                a(viewBean, "property_dial");
            }
            // analogclock attributes
            if (classInfo.a("AnalogClock")) {
                a(viewBean, "property_hand_hour");
                a(viewBean, "property_hand_minute");
            }
            // ratingbar attributes
            if (classInfo.a("RatingBar")) {
                a(viewBean, "property_is_indicator");
                a(viewBean, "property_step_size");
            }
            // imageview attributes
            if (classInfo.a("ImageView")) {
                a(viewBean, "property_disabled_alpha");
                a(viewBean, "property_tint");
                a(viewBean, "property_tint_attr");
            }
            // all attributes
            if (classInfo.a("View")) {
                a(viewBean, "property_min_width");
                a(viewBean, "property_min_height");
                a(viewBean, "property_content_description");
                a(viewBean, "property_focusable");
                a(viewBean, "property_visibility");
                a(viewBean, "property_clip_children");
            }
        }
    }

    public void f(ViewBean viewBean) {
        if (getOrientation() == 1) {
            a(viewBean, "property_id");
        }
        h(viewBean);
        i(viewBean);
        if (getOrientation() == 0) {
            a(viewBean, "property_id");
        }
    }

    private void h(ViewBean viewBean) {
        viewBean.getClassInfo();
        viewBean.getParentClassInfo();
        if (getOrientation() == 1) {
            a(kq.a().a(getResources(), R.string.property_header_layout));
        }
        a(viewBean, "property_margin");
        a(viewBean, "property_layout_gravity");
    }

    private void i(ViewBean viewBean) {
        viewBean.getClassInfo();
        viewBean.getParentClassInfo();
        if (getOrientation() == 1) {
            a(kq.a().a(getResources(), R.string.property_header_image), (View.OnClickListener) new View.OnClickListener() {
                public void onClick(View view) {
                    if (!ki.a() && !ha.this.e) {
                        ha.this.b();
                    }
                }
            });
        }
        a(viewBean, "property_image");
        a(viewBean, "property_rotate");
        a(viewBean, "property_alpha");
        a(viewBean, "property_translation_x");
        a(viewBean, "property_translation_y");
        a(viewBean, "property_scale_x");
        a(viewBean, "property_scale_y");
    }

    public void a(String str) {
        gw gwVar = new gw(getContext());
        gwVar.setHeaderName(str);
        safeAddView(gwVar);
    }

    public void a(String str, View.OnClickListener onClickListener) {
        gw gwVar = new gw(getContext());
        gwVar.setHeaderName(str);
        gwVar.setOnClickListener(onClickListener);
        safeAddView(gwVar);
    }

    public void a(String str, int i, boolean z) {
        gq gqVar = (gq) this.d.get(str);
        int i2 = z ? 7 : 3;
        if (gqVar == null) {
            gqVar = new gq(getContext(), !this.e);
            gqVar.setOrientationItem(getOrientation());
            gqVar.setItemEnabled(i2);
            gqVar.setKey(str);
            gqVar.setValue(i);
            gqVar.setTag(str);
            gqVar.setOnPropertyValueChangeListener(this);
            this.d.put(str, gqVar);
        } else {
            gqVar.setItemEnabled(i2);
            gqVar.setValue(i);
        }
        safeAddView(gqVar);
    }

    public void a(String str, String str2) {
        a(str, str2, this.e);
    }

    public void a(String str, String str2, boolean z) {
        gp gpVar = (gp) this.d.get(str);
        if (gpVar == null) {
            gpVar = new gp(getContext(), !z);
            gpVar.setOrientationItem(getOrientation());
            gpVar.a(this.f247a, this.c);
            gpVar.setKey(str);
            gpVar.setValue(str2);
            gpVar.setTag(str);
            gpVar.setOnPropertyValueChangeListener(this);
            this.d.put(str, gpVar);
        } else {
            gpVar.a(this.f247a, this.c);
            gpVar.setValue(str2);
        }
        safeAddView(gpVar);
    }

    public void a(String str, int i, int i2, int i3, int i4) {
        go goVar = (go) this.d.get(str);
        if (goVar == null) {
            goVar = new go(getContext(), !this.e);
            goVar.setOrientationItem(getOrientation());
            goVar.setKey(str);
            goVar.a(i, i2, i3, i4);
            goVar.setTag(str);
            goVar.setOnPropertyValueChangeListener(this);
            this.d.put(str, goVar);
        } else {
            goVar.a(i, i2, i3, i4);
        }
        safeAddView(goVar);
    }

    public void b(String str, String str2, boolean z) {
        gr grVar = (gr) this.d.get(str);
        if (grVar == null) {
            grVar = new gr(getContext(), !this.e, this.f247a, z);
            grVar.setOrientationItem(getOrientation());
            grVar.setKey(str);
            grVar.setValue(str2);
            grVar.setTag(str);
            grVar.setOnPropertyValueChangeListener(this);
            this.d.put(str, grVar);
        } else {
            grVar.setValue(str2);
        }
        safeAddView(grVar);
    }

    public void a(String str, int i) {
        gy gyVar = (gy) this.d.get(str);
        boolean z = false;
        if (gyVar == null) {
            gyVar = new gy(getContext(), !this.e);
            gyVar.setOrientationItem(getOrientation());
            gyVar.setKey(str);
            if (i == 1) {
                z = true;
            }
            gyVar.setValue(z);
            gyVar.setTag(str);
            gyVar.setOnPropertyValueChangeListener(this);
            this.d.put(str, gyVar);
        } else {
            if (i == 1) {
                z = true;
            }
            gyVar.setValue(z);
        }
        safeAddView(gyVar);
    }

    public void b(String str, int i) {
        gs gsVar = (gs) this.d.get(str);
        if (gsVar == null) {
            gsVar = new gs(getContext(), !this.e);
            gsVar.setOrientationItem(getOrientation());
            gsVar.setKey(str);
            gsVar.setValue(i);
            gsVar.setTag(str);
            gsVar.setOnPropertyValueChangeListener(this);
            this.d.put(str, gsVar);
        } else {
            gsVar.setValue(i);
        }
        safeAddView(gsVar);
    }

    public void c(String str, int i) {
        gt gtVar = (gt) this.d.get(str);
        if (gtVar == null) {
            gtVar = new gt(getContext(), !this.e);
            gtVar.setOrientationItem(getOrientation());
            gtVar.setKey(str);
            gtVar.setValue(i);
            gtVar.setTag(str);
            gtVar.setOnPropertyValueChangeListener(this);
            this.d.put(str, gtVar);
        } else {
            gtVar.setValue(i);
        }
        safeAddView(gtVar);
    }

    public void b(String str, String str2) {
        gv gvVar = (gv) this.d.get(str);
        if (gvVar == null) {
            gvVar = new gv(getContext(), !this.e);
            gvVar.setOrientationItem(getOrientation());
            gvVar.setKey(str);
            gvVar.setValue(str2);
            gvVar.setTag(str);
            gvVar.setOnPropertyValueChangeListener(this);
            this.d.put(str, gvVar);
        } else {
            gvVar.setValue(str2);
        }
        safeAddView(gvVar);
    }

    public void c(String str, String str2) {
        gu guVar = (gu) this.d.get(str);
        if (guVar == null) {
            guVar = new gu(getContext(), !this.e);
            guVar.setOrientationItem(getOrientation());
            guVar.setKey(str);
            guVar.setValue(str2);
            guVar.setTag(str);
            guVar.setOnPropertyValueChangeListener(this);
            this.d.put(str, guVar);
        } else {
            guVar.setValue(str2);
        }
        safeAddView(guVar);
    }

    public void d(String str, String str2) {
        gl glVar = (gl) this.d.get(str);
        if (glVar == null) {
            glVar = new gl(getContext(), !this.e);
            glVar.setOrientationItem(getOrientation());
            glVar.setKey(str);
            glVar.setTag(str);
            glVar.setOnPropertyValueChangeListener(this);
            this.d.put(str, glVar);
        }
        glVar.setCustomView(ma.b(this.f247a).b());
        glVar.setValue(str2);
        safeAddView(glVar);
    }

    public void d(String str, int i) {
        gn gnVar = (gn) this.d.get(str);
        if (gnVar == null) {
            gnVar = new gn(getContext(), !this.e);
            gnVar.setOrientationItem(getOrientation());
            gnVar.setKey(str);
            gnVar.setValue(i);
            gnVar.setTag(str);
            gnVar.setOnPropertyValueChangeListener(this);
            this.d.put(str, gnVar);
        } else {
            gnVar.setValue(i);
        }
        safeAddView(gnVar);
    }

    public void e(String str, int i) {
        gk gkVar = (gk) this.d.get(str);
        if (gkVar == null) {
            gkVar = new gk(getContext(), !this.e);
            gkVar.setOrientationItem(getOrientation());
            gkVar.setKey(str);
            gkVar.setValue(i);
            gkVar.setTag(str);
            gkVar.setOnPropertyValueChangeListener(this);
            this.d.put(str, gkVar);
        } else {
            gkVar.setValue(i);
        }
        safeAddView(gkVar);
    }

    /**
     * Colour row ka reference wapas dikhao: agar bean me "?attr/colorPrimary" / "@color/x"
     * saved hai to row hex ki jagah wahi reference dikhaye (MATERIAL tab se chuna gaya tha).
     */
    private void colorRefRow(String key, String attrName, ViewBean bean) {
        try {
            gk row = (gk) this.d.get(key);
            if (row == null) return;
            String v = attrOf(bean, attrName);
            row.setRef(isColorRef(v) ? v : null);
        } catch (Throwable ignored) {
        }
    }

    /** Timezone selector row (gtz). */
    public void h(String str, String str2) {
        gtz g = (gtz) this.d.get(str);
        if (g == null) {
            g = new gtz(getContext(), !this.e);
            g.setOrientationItem(getOrientation());
            g.setKey(str);
            g.setValue(str2);
            g.setTag(str);
            g.setOnPropertyValueChangeListener(this);
            this.d.put(str, g);
        } else {
            g.setValue(str2);
        }
        safeAddView(g);
    }

    /** Date/time pattern selector row (gdp). */
    public void i(String str, String str2) {
        gdp g = (gdp) this.d.get(str);
        if (g == null) {
            g = new gdp(getContext(), !this.e);
            g.setOrientationItem(getOrientation());
            g.setKey(str);
            g.setValue(str2);
            g.setTag(str);
            g.setOnPropertyValueChangeListener(this);
            this.d.put(str, g);
        } else {
            g.setValue(str2);
        }
        safeAddView(g);
    }

    private static int parseIntOr(String s, int fallback) {
        if (s == null) return fallback;
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return fallback;
        }
    }

	/**
	 * Remember what every row shows. g() used to write EVERY row into the bean whenever any one row
	 * changed, so a freshly dropped widget got visibility / tint / alpha / clickable ... as explicit
	 * attributes the user never set (and a leftover tint made the image invisible). Now only a row whose
	 * value differs from this snapshot is written - user value only.
	 */
	public void snapshotRows() {
		rowBaseline.clear();
		int n = getChildCount();
		for (int i = 0; i < n; i++) {
			try {
				String[] kv = rowPair(getChildAt(i));
				if (kv != null && kv[0] != null) rowBaseline.put(kv[0], kv[1] == null ? "" : kv[1]);
			} catch (Throwable ignored) {}
		}
	}

	/** true when this row still shows what it showed when the panel was built / last committed. */
	private boolean rowUntouched(View child) {
		try {
			String[] kv = rowPair(child);
			if (kv == null || kv[0] == null) return false;
			String prev = rowBaseline.get(kv[0]);
			return prev != null && prev.equals(kv[1] == null ? "" : kv[1]);
		} catch (Throwable t) {
			return false;
		}
	}

	/** {key, value} a row currently holds (same values applyRowValue / g() read); null for rows without one. */
	private String[] rowPair(View child) {
		if (child instanceof gp) {
			gp row = (gp) child;
			return new String[]{row.getKey(), row.getValue()};
		} else if (child instanceof gs) {
			gs row = (gs) child;
			return new String[]{row.getKey(), gsToAttr(row)};
		} else if (child instanceof gq) {
			gq row = (gq) child;
			return new String[]{row.getKey(), String.valueOf(row.getValue())};
		} else if (child instanceof gt) {
			gt row = (gt) child;
			return new String[]{row.getKey(), String.valueOf(row.getValue())};
		} else if (child instanceof gy) {
			gy row = (gy) child;
			return new String[]{row.getKey(), row.getValue() ? "true" : "false"};
		} else if (child instanceof gu) {
			gu row = (gu) child;
			return new String[]{row.getKey(), row.getValue()};
		} else if (child instanceof gv) {
			gv row = (gv) child;
			return new String[]{row.getKey(), row.getValue()};
		} else if (child instanceof gn) {
			gn row = (gn) child;
			return new String[]{row.getKey(), String.valueOf(row.getValue())};
		} else if (child instanceof gr) {
			gr row = (gr) child;
			return new String[]{row.getKey(), row.getValue()};
		} else if (child instanceof gk) {
			gk row = (gk) child;
			// reference chuna gaya ho to wahi row ki value hai (snapshot bhi usi se match kare)
			return new String[]{row.getKey(),
					row.getRef() != null ? row.getRef() : colorToHex(row.getValue())};
		} else if (child instanceof gtz) {
			gtz row = (gtz) child;
			return new String[]{row.getKey(), row.getValue()};
		} else if (child instanceof gdp) {
			gdp row = (gdp) child;
			return new String[]{row.getKey(), row.getValue()};
		}
		return null;
	}

	public void g(ViewBean viewBean) {
		int childCount = getChildCount();
		for (int i = 0; i < childCount; i++) {
			View childAt = getChildAt(i);
			if (rowUntouched(childAt)) continue;   // never set by the user: do not turn the default into an attribute
			if (childAt instanceof gp) {
				gp gpVar = (gp) childAt;
				applyRegistryAttr(viewBean, gpVar);
				applyKeyValue(viewBean, gpVar.getKey(), gpVar.getValue());
			} else {
				applyRowValue(viewBean, childAt);
			}
		}
		snapshotRows();
	}

	/**
	 * One key/value pair onto the bean: first the typed ViewBean fields (progress bar style,
	 * indeterminate, text, checked, max ...), then the AttrRegistry attributes.
	 *
	 * <p>This is what {@code applyGPart0..3} always did — but they were only called for a row of
	 * class {@code gp}, and every row widget in this editor (gs / gq / gt / gy / gu / gv / gl ...)
	 * extends {@code RelativeLayout}, never {@code gp}. So the whole typed half was dead code: the
	 * progress bar style, indeterminate, measure-all-children and every other bean-field property
	 * was read from the row and then thrown away.</p>
	 */
	private void applyKeyValue(ViewBean viewBean, String key, String value) {
		if (viewBean == null || key == null || value == null) return;
		try {
			applyGPart0(viewBean, key, value);
			applyGPart1(viewBean, key, value);
			applyGPart2(viewBean, key, value);
			applyGPart3(viewBean, key, value);
			applyMissingKey(viewBean, key, value);
		} catch (Throwable ignored) {
		}
	}

	/**
	 * Keys the panel builds rows for but nothing ever wrote: background, gravity, orientation,
	 * text size/colour/style, hint colour, input type, IME option, image, scale type,
	 * layout_gravity, measureAllChildren, scrollbar flags, fillViewport, singleLine, enabled.
	 * Values go to the same places the canvas and the XML generator read.
	 */
	private void applyMissingKey(ViewBean bean, String key, String value) {
		if (bean == null || key == null || value == null) return;
		String v = value.trim();
		try {
			// ---- layout / background -------------------------------------------------
			if (key.equals("property_background_color")) {
				if (bean.layout != null) bean.layout.backgroundColor = parseColorAttr(v);
				// reference (?attr/colorSurface / @color/bg) XML me hi rahe
				if (isColorRef(v)) putAttr(bean, "android:background", v);
				return;
			}
			if (key.equals("property_background_resource")) {
				if (bean.layout != null) bean.layout.backgroundResource = v;
				return;
			}
			if (key.equals("property_gravity")) {
				AttrFields.apply(bean, "android:gravity", v);
				return;
			}
			if (key.equals("property_layout_gravity")) {
				if (bean.layout != null) {
					int g = intOr(v, -1);
					if (g >= 0) {
						bean.layout.layoutGravity = g;
					} else {
						// "top|start" style value → reuse the XML gravity parser
						ViewBean probe = bean.clone();
						if (AttrFields.apply(probe, "android:gravity", v) && probe.layout != null) {
							bean.layout.layoutGravity = probe.layout.gravity;
						}
					}
				}
				return;
			}
			if (key.equals("property_orientation")) {
				AttrFields.apply(bean, "android:orientation", v);
				return;
			}
			// ---- text ----------------------------------------------------------------
			if (bean.text != null) {
				if (key.equals("property_text_size")) {
					bean.text.textSize = (int) parseFloatOr(v.replace("sp", "").replace("dp", "").trim(), bean.text.textSize);
					return;
				}
				if (key.equals("property_text_color")) {
					bean.text.textColor = parseColorAttr(v);
					if (isColorRef(v)) putAttr(bean, "android:textColor", v);
					return;
				}
				if (key.equals("property_text_style")) {
					bean.text.textType = intOr(v, bean.text.textType);
					return;
				}
				if (key.equals("property_hint_color")) {
					bean.text.hintColor = parseColorAttr(v);
					if (isColorRef(v)) putAttr(bean, "android:textColorHint", v);
					return;
				}
				if (key.equals("property_input_type")) {
					bean.text.inputType = intOr(v, bean.text.inputType);
					return;
				}
				if (key.equals("property_ime_option")) {
					bean.text.imeOption = intOr(v, bean.text.imeOption);
					return;
				}
				if (key.equals("property_single_line")) {
					bean.text.singleLine = intOr(v, bean.text.singleLine);
					return;
				}
			}
			// ---- image ----------------------------------------------------------------
			if (key.equals("property_image")) {
				if (bean.image != null) bean.image.resName = v;
				return;
			}
			if (key.equals("property_scale_type")) {
				AttrFields.apply(bean, "android:scaleType", v);
				return;
			}
			// ---- flags that are plain XML attributes ----------------------------------
			if (key.equals("property_enabled")) {
				bean.enabled = "true".equalsIgnoreCase(v) || "1".equals(v) ? 1 : 0;
				return;
			}
			if (key.equals("property_measure_all_children")) {
				putAttr(bean, "android:measureAllChildren", v);
				return;
			}
			if (key.equals("property_fill_viewport")) {
				putAttr(bean, "android:fillViewport", v);
				return;
			}
			if (key.equals("property_fade_scrollbars")) {
				putAttr(bean, "android:fadeScrollbars", v);
				return;
			}
			if (key.equals("property_scrollbars")) {
				putAttr(bean, "android:scrollbars", v);
				return;
			}
			if (key.equals("property_scrollbar_style")) {
				putAttr(bean, "android:scrollbarStyle", v);
			}
		} catch (Throwable ignored) {
		}
	}

	/**
	 * Selector (gs) / option (gq) / dp (gt) / toggle (gy) rows are separate widgets, not gp.
	 * applyGPart* only ever saw gp rows, so every value coming from these rows was dropped —
	 * that is why attribute values never got saved. This writes them through AttrRegistry.
	 */
	private void applyRowValue(ViewBean viewBean, View child) {
		try {
			// Size + spacing rows are LayoutBean fields, not AttrRegistry attrs: the canvas
			// (ViewPane.b) and the generated XML (hj) both read LayoutBean. They used to be
			// dropped here, which is why width/height/padding never got saved.
			if (child instanceof gq && applySizeRow(viewBean, (gq) child)) return;
			if (child instanceof go && applyBoxRow(viewBean, (go) child)) return;
			String key;
			String value;
			if (child instanceof gs) {
				gs row = (gs) child;
				key = row.getKey();
				value = gsToAttr(row);
			} else if (child instanceof gq) {
				gq row = (gq) child;
				key = row.getKey();
				value = attrValueFromIndex(key, row.getValue());
			} else if (child instanceof gt) {
				gt row = (gt) child;
				key = row.getKey();
				value = String.valueOf(row.getValue());
			} else if (child instanceof gy) {
				gy row = (gy) child;
				key = row.getKey();
				value = row.getValue() ? "true" : "false";
			} else if (child instanceof gu) {
				// radio/selector row: progress bar style, measureAllChildren, scale type ...
				gu row = (gu) child;
				key = row.getKey();
				value = row.getValue();
			} else if (child instanceof gv) {
				gv row = (gv) child;
				key = row.getKey();
				value = row.getValue();
			} else if (child instanceof gn) {
				gn row = (gn) child;
				key = row.getKey();
				value = String.valueOf(row.getValue());
			} else if (child instanceof gr) {
				gr row = (gr) child;
				key = row.getKey();
				value = row.getValue();
			} else if (child instanceof gk) {
				// COLOUR row: background colour, text colour, hint colour, every *tint*.
				// This row class was never handled, so no colour ever reached the bean.
				gk row = (gk) child;
				key = row.getKey();
				// MATERIAL tab se reference chuna gaya ho to hex nahi, "?attr/colorPrimary" jaye.
				value = row.getRef() != null ? row.getRef() : colorToHex(row.getValue());
			} else if (child instanceof gtz) {
				gtz row = (gtz) child;
				key = row.getKey();
				value = row.getValue();
			} else if (child instanceof gdp) {
				gdp row = (gdp) child;
				key = row.getKey();
				value = row.getValue();
			} else if (child instanceof gl) {
				// customView picker (RecyclerView / ListView item layout) — it is a bean field,
				// not an AttrRegistry attr, so it used to be dropped here and never saved.
				gl row = (gl) child;
				if ("property_custom_view_listview".equals(row.getKey())) {
					String picked = row.getValue();
					viewBean.customView = (picked == null || picked.length() == 0) ? "none" : picked;
				} else if ("property_image".equals(row.getKey()) && viewBean.image != null) {
					// the image picker row used to be dropped here as well
					viewBean.image.resName = row.getValue();
				}
				return;
			} else {
				return;
			}
			if (key == null || value == null) return;
			// 1) typed ViewBean field (progressStyle / indeterminate / text / checked / max ...)
			applyKeyValue(viewBean, key, value);
			// 2) plain attribute through AttrRegistry
			AttrRegistry.Def def = AttrRegistry.getByKey(key);
			if (def == null) return;
			if (def.type == AttrRegistry.TYPE_DIMEN && value.matches("-?\\d+(\\.\\d+)?")) {
				value = value + "dp";
			}
			putAttr(viewBean, def.attrName, value);
		} catch (Throwable ignored) {
		}
	}

    /** Width / height row (gq) → LayoutBean.width / LayoutBean.height. */
    private static boolean applySizeRow(ViewBean bean, gq row) {
        if (bean == null || bean.layout == null || row == null) return false;
        String key = row.getKey();
        if (key == null) return false;
        int v = row.getValue();
        if ("property_layout_width".equals(key)) {
            bean.layout.width = v;
            return true;
        }
        if ("property_layout_height".equals(key)) {
            bean.layout.height = v;
            return true;
        }
        return false;
    }

    /** Padding / margin row (go, four sides) → LayoutBean padding* / margin*. */
    private static boolean applyBoxRow(ViewBean bean, go row) {
        if (bean == null || bean.layout == null || row == null) return false;
        String key = row.getKey();
        if (key == null) return false;
        if ("property_padding".equals(key)) {
            bean.layout.paddingLeft = row.b;
            bean.layout.paddingTop = row.c;
            bean.layout.paddingRight = row.d;
            bean.layout.paddingBottom = row.e;
            return true;
        }
        if ("property_margin".equals(key)) {
            bean.layout.marginLeft = row.b;
            bean.layout.marginTop = row.c;
            bean.layout.marginRight = row.d;
            bean.layout.marginBottom = row.e;
            return true;
        }
        return false;
    }

    /** Generic save for every AttrRegistry key (rows without an explicit handler above). */
    private void applyRegistryAttr(ViewBean viewBean, gp gpVar) {
        if (viewBean == null || gpVar == null) return;
        AttrRegistry.Def def = AttrRegistry.getByKey(gpVar.getKey());
        if (def == null) return;
        putAttr(viewBean, def.attrName, gpVar.getValue());
    }

	private void applyGPart0(ViewBean viewBean, String key, String value) {
		if (key == null || value == null) return;
		if (key.equals("property_id")) {
		                    // an empty row must never blank the widget id, and an unchanged row must
		                    // not look like a rename
		                    if (value.trim().length() == 0) return;
		                    // keep the case the user typed: R.id.recyclerView / findViewById are case sensitive
		                    String newId = value.trim();
		                    if (!newId.equals(viewBean.id)) {
		                        viewBean.preId = viewBean.id;
		                        if (viewBean.id.charAt(0) != '_') {
		                            viewBean.id = newId;
		                        }
		                    }
		                }
		if (key.equals("property_text")) {
		                    viewBean.text.text = value;
		                }
		if (key.equals("property_hint")) {
		                    viewBean.text.hint = value;
		                }
		if (key.equals("property_weight")) {
		                    viewBean.layout.weight = Integer.valueOf(value).intValue();
		                }
		if (key.equals("property_weight_sum")) {
		                    viewBean.layout.weightSum = Integer.valueOf(value).intValue();
		                }
		if (key.equals("property_rotate")) {
		                    viewBean.image.rotate = Integer.valueOf(value).intValue();
		                }
		if (key.equals("property_alpha")) {
		                    viewBean.alpha = Float.valueOf(value).floatValue();
		                }
		if (key.equals("property_translation_x")) {
		                    viewBean.translationX = Float.valueOf(value).floatValue();
		                }
		if (key.equals("property_translation_y")) {
		                    viewBean.translationY = Float.valueOf(value).floatValue();
		                }
		if (key.equals("property_scale_x")) {
		                    viewBean.scaleX = Float.valueOf(value).floatValue();
		                }
		if (key.equals("property_scale_y")) {
		                    viewBean.scaleY = Float.valueOf(value).floatValue();
		                }
		if (key.equals("property_lines")) {
		                    viewBean.text.line = Integer.valueOf(value).intValue();
		                }
		if (key.equals("property_max")) {
		                    // a RatingBar has no "max": its Max row is the star count (android:numStars)
		                    if (viewBean.getClassInfo().a("RatingBar")) {
		                        viewBean.numStars = Math.max(1, Integer.valueOf(value).intValue());
		                    } else {
		                        viewBean.max = Integer.valueOf(value).intValue();
		                    }
		                }
		if (key.equals("property_progress")) {
		                    // a RatingBar has no "progress": its Progress row is the rating value
		                    if (viewBean.getClassInfo().a("RatingBar")) {
		                        viewBean.rating = Float.valueOf(value).floatValue();
		                    } else {
		                        viewBean.progress = Integer.valueOf(value).intValue();
		                    }
		                }
		if (key.equals("property_attributes")) {
		                    // only when the row text really differs — a stale row must not rewrite
		                    // (and thereby drop) the attributes map on every property change
		                    String current = ViewAttrs.getInjectText(viewBean);
		                    if (!value.trim().equals(current.trim())) {
		                        ViewAttrs.parseInto(viewBean, value);
		                    }
		                }
		if (key.equals("property_convert")) {
		                    if (value.trim().length() > 0) ViewAttrs.setConvert(viewBean, value);
		                }
		if (key.equals("property_constraint_h_bias")) {
		                    putAttr(viewBean, "app:layout_constraintHorizontal_bias", value);
		                }
		if (key.equals("property_constraint_v_bias")) {
		                    putAttr(viewBean, "app:layout_constraintVertical_bias", value);
		                }
		if (key.equals("property_card_corner_radius")) {
		                    viewBean.cardCornerRadius = parseFloatOr(value, viewBean.cardCornerRadius);
		                }
	}

	private void applyGPart1(ViewBean viewBean, String key, String value) {
		if (key == null || value == null) return;
		if (key.equals("property_card_elevation")) {
		                    viewBean.cardElevation = parseFloatOr(value, viewBean.cardElevation);
		                }
		if (key.equals("property_slider_value_from")) {
		                    viewBean.sliderValueFrom = parseFloatOr(value, viewBean.sliderValueFrom);
		                }
		if (key.equals("property_slider_value_to")) {
		                    viewBean.sliderValueTo = parseFloatOr(value, viewBean.sliderValueTo);
		                }
		if (key.equals("property_slider_value")) {
		                    viewBean.sliderValue = parseFloatOr(value, viewBean.sliderValue);
		                }
		if (key.equals("property_corner_radius")) {
		                    putAttr(viewBean, "app:cornerRadius", value);
		                }
		if (key.equals("property_background_tint")) {
		                    putAttr(viewBean, "app:backgroundTint", value);
		                }
		if (key.equals("property_stroke_color")) {
		                    putAttr(viewBean, "app:strokeColor", value);
		                }
		if (key.equals("property_stroke_width")) {
		                    putAttr(viewBean, "app:strokeWidth", value);
		                }
		if (key.equals("property_chip_bg")) {
		                    putAttr(viewBean, "app:chipBackgroundColor", value);
		                }
		if (key.equals("property_chip_stroke")) {
		                    putAttr(viewBean, "app:chipStrokeColor", value);
		                }
		if (key.equals("property_chip_corner")) {
		                    putAttr(viewBean, "app:chipCornerRadius", value);
		                }
		if (key.equals("property_thumb_tint")) {
		                    putAttr(viewBean, "app:thumbTint", value);
		                }
		if (key.equals("property_track_tint")) {
		                    putAttr(viewBean, "app:trackTint", value);
		                }
		if (key.equals("property_indicator_color")) {
		                    putAttr(viewBean, "app:indicatorColor", value);
		                }
		if (key.equals("property_track_color")) {
		                    putAttr(viewBean, "app:trackColor", value);
		                }
		if (key.equals("property_item_icon_tint")) {
		                    putAttr(viewBean, "app:itemIconTint", value);
		                }
		if (key.equals("property_item_text_color")) {
		                    putAttr(viewBean, "app:itemTextColor", value);
		                }
		if (key.equals("property_tab_indicator_color")) {
		                    putAttr(viewBean, "app:tabIndicatorColor", value);
		                }
		if (key.equals("property_elevation_attr")) {
		                    putAttr(viewBean, "android:elevation", value);
		                }
	}

	private void applyGPart2(ViewBean viewBean, String key, String value) {
		if (key == null || value == null) return;
		if (key.equals("property_chip_icon_visible")) {
		                    putAttr(viewBean, "app:chipIconVisible", value);
		                }
		if (key.equals("property_close_icon_visible")) {
		                    putAttr(viewBean, "app:closeIconVisible", value);
		                }
		if (key.equals("property_checkable_attr")) {
		                    putAttr(viewBean, "android:checkable", value);
		                }
		if (key.equals("property_track_thickness")) {
		                    putAttr(viewBean, "app:trackThickness", value);
		                }
		if (key.equals("property_indicator_size")) {
		                    putAttr(viewBean, "app:indicatorSize", value);
		                }
		if (key.equals("property_item_icon_size")) {
		                    putAttr(viewBean, "app:itemIconSize", value);
		                }
		if (key.equals("property_label_visibility")) {
		                    putAttr(viewBean, "app:labelVisibilityMode", value);
		                }
		if (key.equals("property_tab_mode")) {
		                    putAttr(viewBean, "app:tabMode", value);
		                }
		if (key.equals("property_tab_gravity")) {
		                    putAttr(viewBean, "app:tabGravity", value);
		                }
		if (key.equals("property_tab_indicator_height")) {
		                    putAttr(viewBean, "app:tabIndicatorHeight", value);
		                }
		if (key.equals("property_box_background_mode")) {
		                    putAttr(viewBean, "app:boxBackgroundMode", value);
		                }
		if (key.equals("property_box_stroke_width")) {
		                    putAttr(viewBean, "app:boxStrokeWidth", value);
		                }
		if (key.equals("property_helper_text")) {
		                    putAttr(viewBean, "app:helperText", value);
		                }
		if (key.equals("property_counter_enabled")) {
		                    putAttr(viewBean, "app:counterEnabled", value);
		                }
		if (key.equals("property_title_attr")) {
		                    putAttr(viewBean, "app:title", value);
		                }
		if (key.equals("property_subtitle_attr")) {
		                    putAttr(viewBean, "app:subtitle", value);
		                }
		if (key.equals("property_calendar_view_shown")) {
		                    putAttr(viewBean, "android:calendarViewShown", value);
		                }
		if (key.equals("property_spinners_shown")) {
		                    putAttr(viewBean, "android:spinnersShown", value);
		                }
		if (key.equals("property_time_24hour")) {
		                    putAttr(viewBean, "android:timePickerMode", value);
		                }
	}

	private void applyGPart3(ViewBean viewBean, String key, String value) {
		if (key == null || value == null) return;
		if (key.equals("property_format_12h")) {
		                    putAttr(viewBean, "android:format12Hour", value);
		                }
		if (key.equals("property_format_24h")) {
		                    putAttr(viewBean, "android:format24Hour", value);
		                }
		if (key.equals("property_time_zone")) {
		                    putAttr(viewBean, "android:timeZone", value);
		                }
		if (key.equals("property_lottie_file")) {
		                    putAttr(viewBean, "app:lottie_fileName", value);
		                }
		if (key.equals("property_lottie_autoplay")) {
		                    putAttr(viewBean, "app:lottie_autoPlay", value);
		                }
		if (key.equals("property_lottie_loop")) {
		                    putAttr(viewBean, "app:lottie_loop", value);
		                }
		if (key.equals("property_lottie_speed")) {
		                    putAttr(viewBean, "app:lottie_speed", value);
		                }
		if (key.equals("property_layout_manager")) {
		                    putAttr(viewBean, "app:layoutManager", value);
		                }
		if (key.equals("property_nested_scroll")) {
		                    putAttr(viewBean, "android:nestedScrollingEnabled", value);
		                }
		if (key.equals("property_user_input_enabled")) {
		                    putAttr(viewBean, "app:userInputEnabled", value);
		                }
		if (key.equals("property_grid_columns")) {
		                    putAttr(viewBean, "android:numColumns", value);
		                }
		if (key.equals("property_completion_threshold")) {
		                    putAttr(viewBean, "android:completionThreshold", value);
		                }
		if (key.equals("property_grid_h_spacing")) {
		                    putAttr(viewBean, "android:horizontalSpacing", value);
		                }
		if (key.equals("property_grid_v_spacing")) {
		                    putAttr(viewBean, "android:verticalSpacing", value);
		                }
		if (key.equals("property_grid_column_width")) {
		                    putAttr(viewBean, "android:columnWidth", value);
		                }
		if (key.equals("property_dropdown_width")) {
		                    putAttr(viewBean, "android:dropDownWidth", value);
		                }
		if (key.equals("property_chip_stroke_width")) {
		                    putAttr(viewBean, "app:chipStrokeWidth", value);
		                }

		// ---- rows that existed in the panel but never saved (no handler here) ----
		if (key.equals("property_box_stroke_color")) {
		                    putAttr(viewBean, "app:boxStrokeColor", value);
		                }
		if (key.equals("property_hint_text_color")) {
		                    putAttr(viewBean, "app:hintTextColor", value);
		                }
		if (key.equals("property_button_size")) {
		                    putAttr(viewBean, "app:buttonSize", value);
		                }
		if (key.equals("property_button_tint")) {
		                    putAttr(viewBean, "app:buttonTint", value);
		                }
		if (key.equals("property_color_scheme")) {
		                    putAttr(viewBean, "app:colorScheme", value);
		                }
		if (key.equals("property_grid_stretch_mode")) {
		                    putAttr(viewBean, "android:stretchMode", value);
		                }
		if (key.equals("property_halo_color")) {
		                    putAttr(viewBean, "app:haloColor", value);
		                }
		if (key.equals("property_icon_resource")) {
		                    putAttr(viewBean, "app:icon", value);
		                }
		if (key.equals("property_icon_tint")) {
		                    putAttr(viewBean, "app:iconTint", value);
		                }
		if (key.equals("property_navigation_icon_tint")) {
		                    putAttr(viewBean, "app:navigationIconTint", value);
		                }
		if (key.equals("property_ripple_color")) {
		                    putAttr(viewBean, "app:rippleColor", value);
		                }
		if (key.equals("property_title_text_color")) {
		                    putAttr(viewBean, "app:titleTextColor", value);
		                }
		if (key.equals("property_subtitle_text_color")) {
		                    putAttr(viewBean, "app:subtitleTextColor", value);
		                }
		if (key.equals("property_tab_text_color")) {
		                    putAttr(viewBean, "app:tabTextColor", value);
		                }
		if (key.equals("property_tab_selected_text_color")) {
		                    putAttr(viewBean, "app:tabSelectedTextColor", value);
		                }
		if (key.equals("property_checked_button")) {
		                    putAttr(viewBean, "android:checkedButton", value);
		                }
		if (key.equals("property_orientation_rg")) {
		                    putAttr(viewBean, "android:orientation", value);
		                }
		if (key.equals("property_checked_icon")) {
		                    putAttr(viewBean, "app:checkedIcon", value);
		                }
		if (key.equals("property_checked_icon_visible")) {
		                    putAttr(viewBean, "app:checkedIconVisible", value);
		                }
		if (key.equals("property_chip_icon")) {
		                    putAttr(viewBean, "app:chipIcon", value);
		                }
		if (key.equals("property_chip_icon_size")) {
		                    putAttr(viewBean, "app:chipIconSize", value);
		                }
		if (key.equals("property_close_icon")) {
		                    putAttr(viewBean, "app:closeIcon", value);
		                }
		if (key.equals("property_single_selection")) {
		                    putAttr(viewBean, "app:singleSelection", value);
		                }
		if (key.equals("property_selection_required")) {
		                    putAttr(viewBean, "app:selectionRequired", value);
		                }
		if (key.equals("property_chip_spacing")) {
		                    putAttr(viewBean, "app:chipSpacing", value);
		                }
		if (key.equals("property_chip_spacing_h")) {
		                    putAttr(viewBean, "app:chipSpacingHorizontal", value);
		                }
		if (key.equals("property_chip_spacing_v")) {
		                    putAttr(viewBean, "app:chipSpacingVertical", value);
		                }
		// ---- rows backed by ViewBean fields instead of an XML attribute ----
		if (key.equals("property_ad_size")) {
		                    viewBean.adSize = value;
		                }
		if (key.equals("property_checked")) {
		                    viewBean.checked = intOr(value, viewBean.checked);
		                }
		if (key.equals("property_custom_view_listview")) {
		                    viewBean.customView = value;
		                }
		if (key.equals("property_divider_height")) {
		                    viewBean.dividerHeight = intOr(value, viewBean.dividerHeight);
		                }
		if (key.equals("property_first_day_of_week")) {
		                    viewBean.firstDayOfWeek = intOr(value, viewBean.firstDayOfWeek);
		                }
		if (key.equals("property_indeterminate")) {
		                    viewBean.indeterminate = value;
		                }
		if (key.equals("property_progressbar_style")) {
		                    viewBean.progressStyle = value;
		                }
		if (key.equals("property_spinner_mode")) {
		                    viewBean.spinnerMode = intOr(value, viewBean.spinnerMode);
		                }
	}


    public void a(String str, Object obj) {
        if (binding) return;   // a row being filled with its initial value is not a user change
        android.util.Log.d("BL_ViewRef", "propertyChanged key=" + str
                + " obj=" + obj + " bean=" + (this.b != null ? this.b.id : "null"));
                
        if ("property_position".equals(str) && obj instanceof ViewBean) {
            ViewBean updated = (ViewBean) obj;
            if (this.b != null && this.b.id != null && this.b.id.equals(updated.id)) {
                // copy attrs / inject back
                this.b.attrs = updated.attrs;
                this.b.inject = updated.inject;
                if (updated.attr != null) {
                    this.b.attr = updated.attr;
                }

                try {
                    ViewAttrs.persist(this.b);
                } catch (Throwable ignored) {}

                if (this.f != null) {
                    ViewBean clone = this.b.clone();
                    if (!this.e) {
                        try {
                            lv.a(this.f247a).a(this.c.getXmlName(), clone, this.b.clone());
                        } catch (Throwable ignored) {}
                    }
                    this.f.a(this.b);   // triggers ViewEditor → ViewPane re-layout
                }
            }
            return;
        }
        
        if (this.b == null) return;
        try { gz.a().a(this.b.getClassInfo().a(), str); } catch (Throwable ignored) {}
        // A row can hand the value over directly: the colour row (gk) sends an Integer from the
        // hl colour picker, a toggle sends a Boolean, the text rows send their String. Use it —
        // the row may already be detached (or rebuilt) while its popup was open, and then reading
        // the rows alone would lose the colour the user just picked.
        String direct = null;
        if (obj instanceof String) {
            direct = (String) obj;
        } else if (obj instanceof Integer) {
            direct = String.valueOf(((Integer) obj).intValue());
        } else if (obj instanceof Boolean) {
            direct = String.valueOf(((Boolean) obj).booleanValue());
        }
        // Write the value FIRST, listener or not: g() used to run only when a value-changed
        // listener was attached, so without one every property change was silently dropped.
        ViewBean clone = null;
        try { clone = this.b.clone(); } catch (Throwable ignored) {}
        g(this.b);
        if (direct != null && str != null && str.startsWith("property_")) {
            // the row that fired wins over whatever the other rows still show
            try { applyKeyValue(this.b, str, direct); } catch (Throwable ignored) {}
            android.util.Log.d("BL_ViewRef", "direct value " + str + " = " + direct);
        }
        try { ViewAttrs.persist(this.b); } catch (Throwable ignored) {}
        android.util.Log.d("BL_ViewRef", "after g() key=" + str
                + " inject=" + (this.b.inject != null ? this.b.inject : "null"));
        if (this.f != null && !this.e) {
            try {
                if (clone != null && this.c != null) {
                    lv.a(this.f247a).a(this.c.getXmlName(), clone, this.b.clone());
                }
            } catch (Throwable ignored) {}
            this.f.a(this.b);          // triggers ViewEditor → ViewPane re-layout
        }
    }

    private static boolean isViewRefProperty(String key) {
        if (key == null) return false;
        if ("property_constraint_h_bias".equals(key)
                || "property_constraint_v_bias".equals(key)) {
            return false;
        }
        return key.startsWith("property_constraint_")
                || "property_layout_above".equals(key)
                || "property_layout_below".equals(key)
                || "property_layout_to_left_of".equals(key)
                || "property_layout_to_right_of".equals(key)
                || "property_layout_align_top".equals(key)
                || "property_layout_align_bottom".equals(key)
                || "property_layout_align_left".equals(key)
                || "property_layout_align_right".equals(key)
                || "property_layout_align_start".equals(key)
                || "property_layout_align_end".equals(key);
    }

    private static boolean isBoolLayoutProperty(String key) {
        if (key == null) return false;
        return key.startsWith("property_layout_align_parent")
                || key.startsWith("property_layout_center");
    }

    private static String xmlAttrForProperty(String key) {
        if (key == null) return null;
        switch (key) {
            case "property_layout_above": return "android:layout_above";
            case "property_layout_below": return "android:layout_below";
            case "property_layout_to_left_of": return "android:layout_toLeftOf";
            case "property_layout_to_right_of": return "android:layout_toRightOf";
            case "property_layout_align_top": return "android:layout_alignTop";
            case "property_layout_align_bottom": return "android:layout_alignBottom";
            case "property_layout_align_left": return "android:layout_alignLeft";
            case "property_layout_align_right": return "android:layout_alignRight";
            case "property_layout_align_start": return "android:layout_alignStart";
            case "property_layout_align_end": return "android:layout_alignEnd";
            case "property_layout_align_parent_top": return "android:layout_alignParentTop";
            case "property_layout_align_parent_bottom": return "android:layout_alignParentBottom";
            case "property_layout_align_parent_left": return "android:layout_alignParentLeft";
            case "property_layout_align_parent_right": return "android:layout_alignParentRight";
            case "property_layout_align_parent_start": return "android:layout_alignParentStart";
            case "property_layout_align_parent_end": return "android:layout_alignParentEnd";
            case "property_layout_center_in_parent": return "android:layout_centerInParent";
            case "property_layout_center_horizontal": return "android:layout_centerHorizontal";
            case "property_layout_center_vertical": return "android:layout_centerVertical";
            case "property_constraint_top_to_top": return "app:layout_constraintTop_toTopOf";
            case "property_constraint_top_to_bottom": return "app:layout_constraintTop_toBottomOf";
            case "property_constraint_bottom_to_top": return "app:layout_constraintBottom_toTopOf";
            case "property_constraint_bottom_to_bottom": return "app:layout_constraintBottom_toBottomOf";
            case "property_constraint_start_to_start": return "app:layout_constraintStart_toStartOf";
            case "property_constraint_start_to_end": return "app:layout_constraintStart_toEndOf";
            case "property_constraint_end_to_start": return "app:layout_constraintEnd_toStartOf";
            case "property_constraint_end_to_end": return "app:layout_constraintEnd_toEndOf";
            case "property_constraint_left_to_left": return "app:layout_constraintLeft_toLeftOf";
            case "property_constraint_left_to_right": return "app:layout_constraintLeft_toRightOf";
            case "property_constraint_right_to_left": return "app:layout_constraintRight_toLeftOf";
            case "property_constraint_right_to_right": return "app:layout_constraintRight_toRightOf";
            case "property_constraint_baseline": return "app:layout_constraintBaseline_toBaselineOf";
            default: return null;
        }
    }

    private static void putViewRefAttr(ViewBean bean, String propKey, String value) {
        String xml = xmlAttrForProperty(propKey);
        if (xml == null) {
            android.util.Log.w("BL_ViewRef", "putViewRef UNKNOWN key=" + propKey + " value=" + value);
            return;
        }
        if (value == null) value = "";
        value = value.trim();
        if (value.length() == 0 || "(none)".equalsIgnoreCase(value) || "none".equalsIgnoreCase(value)) {
            android.util.Log.d("BL_ViewRef", "putViewRef CLEAR key=" + propKey + " xml=" + xml
                    + " bean=" + (bean != null ? bean.id : "null"));
            putAttr(bean, xml, "");
            return;
        }
        if ("parent".equalsIgnoreCase(value)) {
            android.util.Log.d("BL_ViewRef", "putViewRef PARENT key=" + propKey + " xml=" + xml
                    + " bean=" + (bean != null ? bean.id : "null"));
            putAttr(bean, xml, "parent");
            return;
        }
        if (value.startsWith("@+id/")) value = value.substring(5);
        if (value.startsWith("@id/")) value = value.substring(4);
        String stored = "@id/" + value;
        android.util.Log.d("BL_ViewRef", "putViewRef SET key=" + propKey + " xml=" + xml
                + " stored=" + stored + " bean=" + (bean != null ? bean.id : "null"));
        putAttr(bean, xml, stored);
    }


}
