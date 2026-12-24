package com.nexusteam.internal;

import java.util.HashMap;
import java.util.Map;

/**
 * Central attribute registry.
 * Naya attribute add karne ke liye sirf r(...) line add karo.
 * Load / Save / isManaged automatic ho jata hai.
 * Java 7 only. No lambdas.
 */
public final class AttrRegistry {

    public static final int TYPE_COLOR    = 1;
    public static final int TYPE_TEXT     = 2;
    public static final int TYPE_SELECTOR = 3;  // gs row (true/false, dimen list, options)
    public static final int TYPE_DIMEN    = 4;  // free text (dp)
    public static final int TYPE_RESOURCE = 5;  // icon / drawable picker

    public static final class Def {
        public final String propertyKey;
        public final String attrName;
        public final int type;

        public Def(String propertyKey, String attrName, int type) {
            this.propertyKey = propertyKey;
            this.attrName = attrName;
            this.type = type;
        }
    }

    private static final Map<String, Def> BY_KEY  = new HashMap<String, Def>();
    private static final Map<String, Def> BY_ATTR = new HashMap<String, Def>();

    static {
        // ==================== CHIP / INPUTCHIP / FILTERCHIP / SUGGESTIONCHIP ====================
        r("property_chip_bg",            "app:chipBackgroundColor",  TYPE_COLOR);
        r("property_chip_stroke",        "app:chipStrokeColor",      TYPE_COLOR);
        r("property_chip_corner",        "app:chipCornerRadius",     TYPE_SELECTOR);
        r("property_chip_stroke_width",  "app:chipStrokeWidth",      TYPE_DIMEN);
        r("property_chip_icon_visible",  "app:chipIconVisible",      TYPE_SELECTOR);
        r("property_close_icon_visible", "app:closeIconVisible",     TYPE_SELECTOR);
        r("property_checkable_attr",     "android:checkable",        TYPE_SELECTOR);
        r("property_chip_icon",          "app:chipIcon",             TYPE_RESOURCE);
        r("property_chip_icon_size",     "app:chipIconSize",         TYPE_DIMEN);
        r("property_checked_icon",       "app:checkedIcon",          TYPE_RESOURCE);
        r("property_checked_icon_visible","app:checkedIconVisible",  TYPE_SELECTOR);
        r("property_close_icon",         "app:closeIcon",            TYPE_RESOURCE);

        // ==================== RADIO GROUP ====================
        r("property_checked_button",     "android:checkedButton",    TYPE_RESOURCE);
        r("property_orientation_rg",     "android:orientation",      TYPE_SELECTOR); // avoid clash with layout

        // ==================== CHIP GROUP ====================
        r("property_single_selection",   "app:singleSelection",      TYPE_SELECTOR);
        r("property_selection_required", "app:selectionRequired",    TYPE_SELECTOR);
        r("property_chip_spacing",       "app:chipSpacing",          TYPE_DIMEN);
        r("property_chip_spacing_h",     "app:chipSpacingHorizontal",TYPE_DIMEN);
        r("property_chip_spacing_v",     "app:chipSpacingVertical",  TYPE_DIMEN);

        // ==================== COMMON MATERIAL / BUTTON / CARD ====================
        r("property_background_tint",    "app:backgroundTint",       TYPE_COLOR);
        r("property_stroke_color",       "app:strokeColor",          TYPE_COLOR);
        r("property_stroke_width",       "app:strokeWidth",          TYPE_SELECTOR);
        r("property_corner_radius",      "app:cornerRadius",         TYPE_SELECTOR);
        r("property_ripple_color",       "app:rippleColor",          TYPE_COLOR);
        r("property_icon_tint",          "app:iconTint",             TYPE_COLOR);
        r("property_button_tint",        "app:buttonTint",           TYPE_COLOR);
        r("property_elevation_attr",     "android:elevation",        TYPE_SELECTOR);

        // ==================== SWITCH / CHECKBOX ====================
        r("property_thumb_tint",         "app:thumbTint",            TYPE_COLOR);
        r("property_track_tint",         "app:trackTint",            TYPE_COLOR);

        // ==================== PROGRESS / SLIDER ====================
        r("property_indicator_color",    "app:indicatorColor",       TYPE_COLOR);
        r("property_track_color",        "app:trackColor",           TYPE_COLOR);
        r("property_track_thickness",    "app:trackThickness",       TYPE_SELECTOR);
        r("property_indicator_size",     "app:indicatorSize",        TYPE_SELECTOR);

        // ==================== BOTTOM NAV / TAB ====================
        r("property_item_icon_tint",     "app:itemIconTint",         TYPE_COLOR);
        r("property_item_text_color",    "app:itemTextColor",        TYPE_COLOR);
        r("property_item_icon_size",     "app:itemIconSize",         TYPE_DIMEN);
        r("property_label_visibility",   "app:labelVisibilityMode",  TYPE_SELECTOR);
        r("property_tab_indicator_color","app:tabIndicatorColor",    TYPE_COLOR);
        r("property_tab_selected_text_color","app:tabSelectedTextColor", TYPE_COLOR);
        r("property_tab_text_color",     "app:tabTextColor",         TYPE_COLOR);
        r("property_tab_mode",           "app:tabMode",              TYPE_SELECTOR);
        r("property_tab_gravity",        "app:tabGravity",           TYPE_SELECTOR);
        r("property_tab_indicator_height","app:tabIndicatorHeight",  TYPE_DIMEN);

        // ==================== TEXT INPUT ====================
        r("property_box_stroke_color",   "app:boxStrokeColor",       TYPE_COLOR);
        r("property_hint_text_color",    "app:hintTextColor",        TYPE_COLOR);
        r("property_box_background_mode","app:boxBackgroundMode",    TYPE_SELECTOR);

        // ==================== TOOLBAR ====================
        r("property_title_text_color",   "app:titleTextColor",       TYPE_COLOR);
        r("property_subtitle_text_color","app:subtitleTextColor",    TYPE_COLOR);
        r("property_navigation_icon_tint", "app:navigationIconTint", TYPE_COLOR);

        // ==================== LOTTIE ====================
        r("property_lottie_file",        "app:lottie_fileName",      TYPE_TEXT);
        r("property_lottie_autoplay",    "app:lottie_autoPlay",      TYPE_SELECTOR);
        r("property_lottie_loop",        "app:lottie_loop",          TYPE_SELECTOR);
        r("property_lottie_speed",       "app:lottie_speed",         TYPE_TEXT);

        // ==================== GRID / LIST ====================
        r("property_grid_columns",       "android:numColumns",       TYPE_SELECTOR);
        r("property_grid_h_spacing",     "android:horizontalSpacing",TYPE_DIMEN);
        r("property_grid_v_spacing",     "android:verticalSpacing",  TYPE_DIMEN);
        r("property_grid_stretch_mode",  "android:stretchMode",      TYPE_SELECTOR);
        r("property_grid_column_width",  "android:columnWidth",      TYPE_DIMEN);

        // ==================== SIGN IN BUTTON ====================
        r("property_button_size",        "app:buttonSize",           TYPE_SELECTOR);
        r("property_color_scheme",       "app:colorScheme",          TYPE_SELECTOR);

        // ==================== AUTO COMPLETE ====================
        r("property_completion_threshold","android:completionThreshold", TYPE_SELECTOR);
        r("property_dropdown_width",     "android:dropDownWidth",    TYPE_DIMEN);

        // ==================== generated from WidgetAttrBean.NAMES ====================
        r("property_card_background_color", "app:cardBackgroundColor", TYPE_COLOR);
        r("property_card_use_compat_padding", "app:cardUseCompatPadding", TYPE_SELECTOR);
        r("property_card_prevent_corner_overlap", "app:cardPreventCornerOverlap", TYPE_SELECTOR);
        r("property_content_padding", "app:contentPadding", TYPE_DIMEN);
        r("property_checked_icon_tint", "app:checkedIconTint", TYPE_COLOR);
        r("property_icon_gravity", "app:iconGravity", TYPE_SELECTOR);
        r("property_icon_padding", "app:iconPadding", TYPE_DIMEN);
        r("property_icon_size", "app:iconSize", TYPE_DIMEN);
        r("property_inset_top", "app:insetTop", TYPE_DIMEN);
        r("property_inset_bottom", "app:insetBottom", TYPE_DIMEN);
        r("property_chip_min_height", "app:chipMinHeight", TYPE_DIMEN);
        r("property_single_line_attr", "app:singleLine", TYPE_SELECTOR);
        r("property_chip_icon_tint", "app:chipIconTint", TYPE_COLOR);
        r("property_close_icon_tint", "app:closeIconTint", TYPE_COLOR);
        r("property_show_text", "app:showText", TYPE_SELECTOR);
        r("property_switch_padding", "app:switchPadding", TYPE_DIMEN);
        r("property_text_on", "android:textOn", TYPE_TEXT);
        r("property_text_off", "android:textOff", TYPE_TEXT);
        r("property_thumb_icon", "app:thumbIcon", TYPE_RESOURCE);
        r("property_thumb_icon_tint", "app:thumbIconTint", TYPE_COLOR);
        r("property_track_decoration_tint", "app:trackDecorationTint", TYPE_COLOR);
        r("property_track_color_active", "app:trackColorActive", TYPE_COLOR);
        r("property_track_color_inactive", "app:trackColorInactive", TYPE_COLOR);
        r("property_thumb_color", "app:thumbColor", TYPE_COLOR);
        r("property_tick_color_active", "app:tickColorActive", TYPE_COLOR);
        r("property_tick_color_inactive", "app:tickColorInactive", TYPE_COLOR);
        r("property_track_height", "app:trackHeight", TYPE_DIMEN);
        r("property_thumb_radius", "app:thumbRadius", TYPE_DIMEN);
        r("property_halo_radius", "app:haloRadius", TYPE_DIMEN);
        r("property_thumb_elevation", "app:thumbElevation", TYPE_DIMEN);
        r("property_step_size", "android:stepSize", TYPE_TEXT);
        r("property_label_behavior", "app:labelBehavior", TYPE_SELECTOR);
        r("property_tick_visible", "app:tickVisible", TYPE_SELECTOR);
        r("property_track_corner_radius", "app:trackCornerRadius", TYPE_DIMEN);
        r("property_show_animation_behavior", "app:showAnimationBehavior", TYPE_SELECTOR);
        r("property_hide_animation_behavior", "app:hideAnimationBehavior", TYPE_SELECTOR);
        r("property_indicator_inset", "app:indicatorInset", TYPE_DIMEN);
        r("property_indicator_direction_circular", "app:indicatorDirectionCircular", TYPE_SELECTOR);
        r("property_indicator_direction_linear", "app:indicatorDirectionLinear", TYPE_SELECTOR);
        r("property_indeterminate_animation_type", "app:indeterminateAnimationType", TYPE_SELECTOR);
        r("property_item_ripple_color", "app:itemRippleColor", TYPE_COLOR);
        r("property_menu", "app:menu", TYPE_TEXT);
        r("property_item_background", "app:itemBackground", TYPE_RESOURCE);
        r("property_item_horizontal_padding", "app:itemHorizontalPadding", TYPE_DIMEN);
        r("property_item_icon_padding", "app:itemIconPadding", TYPE_DIMEN);
        r("property_tab_icon_tint", "app:tabIconTint", TYPE_COLOR);
        r("property_tab_ripple_color", "app:tabRippleColor", TYPE_COLOR);
        r("property_tab_indicator_gravity", "app:tabIndicatorGravity", TYPE_SELECTOR);
        r("property_tab_indicator_full_width", "app:tabIndicatorFullWidth", TYPE_SELECTOR);
        r("property_tab_inline_label", "app:tabInlineLabel", TYPE_SELECTOR);
        r("property_tab_unbounded_ripple", "app:tabUnboundedRipple", TYPE_SELECTOR);
        r("property_tab_background", "app:tabBackground", TYPE_RESOURCE);
        r("property_box_background_color", "app:boxBackgroundColor", TYPE_COLOR);
        r("property_box_corner_radius_top_start", "app:boxCornerRadiusTopStart", TYPE_DIMEN);
        r("property_box_corner_radius_top_end", "app:boxCornerRadiusTopEnd", TYPE_DIMEN);
        r("property_box_corner_radius_bottom_start", "app:boxCornerRadiusBottomStart", TYPE_DIMEN);
        r("property_box_corner_radius_bottom_end", "app:boxCornerRadiusBottomEnd", TYPE_DIMEN);
        r("property_hint_enabled", "app:hintEnabled", TYPE_SELECTOR);
        r("property_helper_text_text_color", "app:helperTextTextColor", TYPE_COLOR);
        r("property_error_enabled", "app:errorEnabled", TYPE_SELECTOR);
        r("property_counter_max_length", "app:counterMaxLength", TYPE_TEXT);
        r("property_end_icon_mode", "app:endIconMode", TYPE_SELECTOR);
        r("property_end_icon_tint", "app:endIconTint", TYPE_COLOR);
        r("property_start_icon_drawable", "app:startIconDrawable", TYPE_RESOURCE);
        r("property_start_icon_tint", "app:startIconTint", TYPE_COLOR);
        r("property_prefix_text", "app:prefixText", TYPE_TEXT);
        r("property_suffix_text", "app:suffixText", TYPE_TEXT);
        r("property_placeholder_text", "app:placeholderText", TYPE_TEXT);
        r("property_expanded_hint_enabled", "app:expandedHintEnabled", TYPE_SELECTOR);
        r("property_use_material_theme_colors", "app:useMaterialThemeColors", TYPE_SELECTOR);
        r("property_checked_state", "app:checkedState", TYPE_TEXT);
        r("property_error_shown", "app:errorShown", TYPE_SELECTOR);
        r("property_navigation_icon", "app:navigationIcon", TYPE_RESOURCE);
        r("property_title_centered", "app:titleCentered", TYPE_SELECTOR);
        r("property_subtitle_centered", "app:subtitleCentered", TYPE_SELECTOR);
        r("property_title_margin_start", "app:titleMarginStart", TYPE_DIMEN);
        r("property_span_count", "app:spanCount", TYPE_SELECTOR);
        r("property_reverse_layout", "app:reverseLayout", TYPE_SELECTOR);
        r("property_clip_to_padding", "android:clipToPadding", TYPE_SELECTOR);
        r("property_over_scroll_mode", "android:overScrollMode", TYPE_SELECTOR);
        r("property_listitem", "tools:listitem", TYPE_TEXT);
        r("property_lottie_raw_res", "app:lottie_rawRes", TYPE_TEXT);
        r("property_lottie_url", "app:lottie_url", TYPE_TEXT);
        r("property_lottie_repeat_count", "app:lottie_repeatCount", TYPE_TEXT);
        r("property_lottie_repeat_mode", "app:lottie_repeatMode", TYPE_SELECTOR);
        r("property_lottie_progress", "app:lottie_progress", TYPE_TEXT);
        r("property_lottie_scale", "app:lottie_scale", TYPE_TEXT);
        r("property_lottie_color_filter", "app:lottie_colorFilter", TYPE_COLOR);
        r("property_lottie_render_mode", "app:lottie_renderMode", TYPE_SELECTOR);
        r("property_civ_border_width", "app:civ_border_width", TYPE_DIMEN);
        r("property_civ_border_color", "app:civ_border_color", TYPE_COLOR);
        r("property_civ_border_overlay", "app:civ_border_overlay", TYPE_SELECTOR);
        r("property_civ_circle_background_color", "app:civ_circle_background_color", TYPE_COLOR);
        r("property_shape_appearance_overlay", "app:shapeAppearanceOverlay", TYPE_TEXT);
        r("property_header_layout", "app:headerLayout", TYPE_TEXT);
        r("property_item_shape_fill_color", "app:itemShapeFillColor", TYPE_COLOR);
        r("property_query_hint", "app:queryHint", TYPE_TEXT);
        r("property_iconified_by_default", "app:iconifiedByDefault", TYPE_SELECTOR);
        r("property_search_icon", "app:searchIcon", TYPE_RESOURCE);
        r("property_default_query_hint", "app:defaultQueryHint", TYPE_TEXT);
        r("property_query_background", "app:queryBackground", TYPE_RESOURCE);
        r("property_expanded_title_text_color", "app:expandedTitleTextColor", TYPE_COLOR);
        r("property_collapsed_title_text_color", "app:collapsedTitleTextColor", TYPE_COLOR);
        r("property_content_scrim", "app:contentScrim", TYPE_COLOR);
        r("property_status_bar_scrim", "app:statusBarScrim", TYPE_COLOR);
        r("property_expanded_title_gravity", "app:expandedTitleGravity", TYPE_SELECTOR);
        r("property_title_enabled", "app:titleEnabled", TYPE_SELECTOR);
        r("property_scrim_animation_duration", "app:scrimAnimationDuration", TYPE_DIMEN);
        r("property_fab_alignment_mode", "app:fabAlignmentMode", TYPE_SELECTOR);
        r("property_fab_animation_mode", "app:fabAnimationMode", TYPE_SELECTOR);
        r("property_hide_on_scroll", "app:hideOnScroll", TYPE_SELECTOR);
        r("property_fab_cradle_margin", "app:fabCradleMargin", TYPE_DIMEN);
        r("property_fab_cradle_rounded_corner_radius", "app:fabCradleRoundedCornerRadius", TYPE_DIMEN);
        r("property_fab_cradle_vertical_offset", "app:fabCradleVerticalOffset", TYPE_DIMEN);
        r("property_column_count", "android:columnCount", TYPE_TEXT);
        r("property_row_count", "android:rowCount", TYPE_TEXT);
        r("property_use_default_margins", "android:useDefaultMargins", TYPE_SELECTOR);
        r("property_alignment_mode", "android:alignmentMode", TYPE_SELECTOR);
        r("property_stretch_columns", "android:stretchColumns", TYPE_TEXT);
        r("property_shrink_columns", "android:shrinkColumns", TYPE_TEXT);
        r("property_collapse_columns", "android:collapseColumns", TYPE_TEXT);
        r("property_date_picker_mode", "android:datePickerMode", TYPE_SELECTOR);
        r("property_dial", "android:dial", TYPE_TEXT);
        r("property_hand_hour", "android:hand_hour", TYPE_TEXT);
        r("property_hand_minute", "android:hand_minute", TYPE_TEXT);
        r("property_is_indicator", "android:isIndicator", TYPE_SELECTOR);
        r("property_disabled_alpha", "android:disabledAlpha", TYPE_TEXT);
        r("property_tint", "app:tint", TYPE_COLOR);
        r("property_tint_attr", "android:tint", TYPE_COLOR);
        r("property_min_width", "android:minWidth", TYPE_DIMEN);
        r("property_min_height", "android:minHeight", TYPE_DIMEN);
        r("property_content_description", "android:contentDescription", TYPE_TEXT);
        r("property_focusable", "android:focusable", TYPE_SELECTOR);
        r("property_visibility", "android:visibility", TYPE_SELECTOR);
        r("property_clip_children", "android:clipChildren", TYPE_SELECTOR);

        // yahan se naya attribute add karo — sirf ek line
        // r("property_foo_color", "app:fooColor", TYPE_COLOR);
    }

    private static void r(String key, String attr, int type) {
        Def d = new Def(key, attr, type);
        BY_KEY.put(key, d);
        BY_ATTR.put(attr, d);
    }

    public static Def getByKey(String propertyKey) {
        return propertyKey == null ? null : BY_KEY.get(propertyKey);
    }

    public static Def getByAttr(String attrName) {
        return attrName == null ? null : BY_ATTR.get(attrName);
    }

    /**
     * Attributes the editor itself reads/writes from its own property rows (the older rows in
     * ha.java that are not registry based yet). They are NOT user attributes, so they must never
     * show up in the "Custom attributes" box.
     */
    private static final String[] PANEL_MANAGED = {
        "android:calendarViewShown", "android:spinnersShown", "android:timePickerMode",
        "android:format12Hour", "android:format24Hour", "android:timeZone",
        "android:fillViewport", "android:scrollbars", "android:fadeScrollbars",
        "android:nestedScrollingEnabled", "android:measureAllChildren", "android:scrollbarStyle",
        "android:foregroundGravity", "android:indeterminate", "android:hint", "android:text",
        "app:boxStrokeWidth", "app:counterEnabled", "app:helperText", "app:icon",
        "app:layoutManager", "app:subtitle", "app:title", "app:userInputEnabled",
        "app:haloColor", "app:cardCornerRadius", "app:cardElevation"
    };

    private static final java.util.HashSet<String> PANEL_MANAGED_SET = new java.util.HashSet<String>();

    static {
        for (int i = 0; i < PANEL_MANAGED.length; i++) {
            PANEL_MANAGED_SET.add(PANEL_MANAGED[i]);
        }
    }

    public static boolean isManaged(String keyOrAttr) {
        if (keyOrAttr == null) return false;
        String k = keyOrAttr.trim();
        return BY_KEY.containsKey(k) || BY_ATTR.containsKey(k) || PANEL_MANAGED_SET.contains(k);
    }

    public static String getAttrName(String propertyKey) {
        Def d = getByKey(propertyKey);
        return d != null ? d.attrName : null;
    }
}
