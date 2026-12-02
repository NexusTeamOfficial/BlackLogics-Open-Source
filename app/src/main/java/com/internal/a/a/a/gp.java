package com.nexusteam.internal;
import com.nexusteam.blacklogics.R;

import android.app.Activity;
import android.content.Context;
import com.google.android.material.textfield.TextInputLayout;
import androidx.core.view.InputDeviceCompat;
import androidx.appcompat.widget.ActivityChooserView;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import com.nexusteam.internal.beans.ProjectFileBean;

public class gp extends RelativeLayout implements View.OnClickListener {
    
    private Context f210a;
    public String b = "";
    public String c = "";
    private ImageView d;
    private int e;
    private TextView f;
    private TextView g;
    private View h;
    private View i;
    private String j;
    private ProjectFileBean k;
    /** id of the widget whose property this row edits (never offered as its own target) */
    private String selfId;

    public void setSelfId(String id) {
        this.selfId = id;
    }
    public gi l;
    
    public gp(Context context, boolean z) {
        super(context);
        a(context, z);
    }
    
    private void a(Context context, boolean z) {
        this.f210a = context;
        kp.a(context, this, R.layout.property_input_item);
        this.f = (TextView) findViewById(R.id.tv_name);
        this.g = (TextView) findViewById(R.id.tv_value);
        this.d = (ImageView) findViewById(R.id.img_left_icon);
        this.h = findViewById(R.id.property_item);
        this.i = findViewById(R.id.property_menu_item);
        if (z) {
            setSoundEffectsEnabled(true);
            setOnClickListener(this);
        }
    }
    
    public void setOrientationItem(int i2) {
        if (i2 == 0) {
            this.h.setVisibility(8);
            this.i.setVisibility(0);
            return;
        }
        this.h.setVisibility(0);
        this.i.setVisibility(8);
    }
    
    public void a(String str, ProjectFileBean projectFileBean) {
        this.j = str;
        this.k = projectFileBean;
    }
    
    public void setKey(String str) {
        this.b = str;
        int identifier = getResources().getIdentifier(str, "string", getContext().getPackageName());
        if (identifier > 0) {
            this.f.setText(kq.a().a(getResources(), identifier));
            if (this.i.getVisibility() == 0) {
                setIcon((ImageView) findViewById(R.id.img_icon));
                ((TextView) findViewById(R.id.tv_title)).setText(kq.a().a(getContext(), identifier));
                return;
            }
            setIcon(this.d);
        } else {
            String label = humanLabel(str);
            this.f.setText(label);
            if (this.i.getVisibility() == 0) {
                setIcon((ImageView) findViewById(R.id.img_icon));
                TextView tv = (TextView) findViewById(R.id.tv_title);
                if (tv != null) tv.setText(label);
            } else {
                setIcon(this.d);
            }
        }
    }

    private static String humanLabel(String key) {
        if (key == null) return "";
        switch (key) {
            case "property_attributes": return "Attributes";
            case "property_grid_columns": return "Grid Columns";
            case "property_grid_h_spacing": return "Grid H Spacing";
            case "property_grid_v_spacing": return "Grid V Spacing";
            case "property_grid_stretch_mode": return "Grid Stretch Mode";
            case "property_grid_column_width": return "Grid Column Width";
            case "property_completion_threshold": return "Completion Threshold";
            case "property_custom_view_listview": return "Custom View";
            case "property_divider_height": return "Divider Height";
            case "property_convert": return "Convert";
            case "property_layout_above": return "Above";
            case "property_layout_below": return "Below";
            case "property_layout_to_left_of": return "To Left Of";
            case "property_layout_to_right_of": return "To Right Of";
            case "property_layout_align_top": return "Align Top";
            case "property_layout_align_bottom": return "Align Bottom";
            case "property_layout_align_left": return "Align Left";
            case "property_layout_align_right": return "Align Right";
            case "property_layout_align_start": return "Align Start";
            case "property_layout_align_end": return "Align End";
            case "property_layout_align_parent_top": return "Align Parent Top";
            case "property_layout_align_parent_bottom": return "Align Parent Bottom";
            case "property_layout_align_parent_left": return "Align Parent Left";
            case "property_layout_align_parent_right": return "Align Parent Right";
            case "property_layout_align_parent_start": return "Align Parent Start";
            case "property_layout_align_parent_end": return "Align Parent End";
            case "property_layout_center_in_parent": return "Center In Parent";
            case "property_layout_center_horizontal": return "Center Horizontal";
            case "property_layout_center_vertical": return "Center Vertical";
            case "property_constraint_top_to_top": return "Top → Top Of";
            case "property_constraint_top_to_bottom": return "Top → Bottom Of";
            case "property_constraint_bottom_to_top": return "Bottom → Top Of";
            case "property_constraint_bottom_to_bottom": return "Bottom → Bottom Of";
            case "property_constraint_start_to_start": return "Start → Start Of";
            case "property_constraint_start_to_end": return "Start → End Of";
            case "property_constraint_end_to_start": return "End → Start Of";
            case "property_constraint_end_to_end": return "End → End Of";
            case "property_constraint_left_to_left": return "Left → Left Of";
            case "property_constraint_left_to_right": return "Left → Right Of";
            case "property_constraint_right_to_left": return "Right → Left Of";
            case "property_constraint_right_to_right": return "Right → Right Of";
            case "property_constraint_baseline": return "Baseline → Baseline";
            case "property_constraint_h_bias": return "Horizontal Bias";
            case "property_constraint_v_bias": return "Vertical Bias";
            case "property_card_corner_radius": return "Corner Radius";
            case "property_card_elevation": return "Card Elevation";
            case "property_slider_value_from": return "Value From";
            case "property_slider_value_to": return "Value To";
            case "property_slider_value": return "Value";
            case "property_corner_radius": return "Corner Radius";
            case "property_background_tint": return "Background Tint";
            case "property_stroke_color": return "Stroke Color";
            case "property_stroke_width": return "Stroke Width";
            case "property_chip_bg": return "Chip Background";
            case "property_chip_stroke": return "Chip Stroke";
            case "property_chip_corner": return "Chip Corner";
            case "property_thumb_tint": return "Thumb Tint";
            case "property_track_tint": return "Track Tint";
            case "property_indicator_color": return "Indicator Color";
            case "property_track_color": return "Track Color";
            case "property_item_icon_tint": return "Item Icon Tint";
            case "property_item_text_color": return "Item Text Color";
            case "property_tab_indicator_color": return "Tab Indicator";
            case "property_elevation_attr": return "Elevation";
            case "property_chip_icon_visible": return "Chip Icon Visible";
            case "property_close_icon_visible": return "Close Icon Visible";
            case "property_checkable_attr": return "Checkable";
            case "property_button_tint": return "Button Tint";
            case "property_track_thickness": return "Track Thickness";
            case "property_indicator_size": return "Indicator Size";
            case "property_item_icon_size": return "Item Icon Size";
            case "property_label_visibility": return "Label Visibility";
            case "property_tab_selected_text_color": return "Selected Text Color";
            case "property_tab_mode": return "Tab Mode";
            case "property_tab_gravity": return "Tab Gravity";
            case "property_tab_indicator_height": return "Indicator Height";
            case "property_halo_color": return "Halo Color";
            case "property_box_stroke_color": return "Box Stroke Color";
            case "property_hint_text_color": return "Hint Text Color";
            case "property_box_background_mode": return "Box Background Mode";
            case "property_box_stroke_width": return "Box Stroke Width";
            case "property_helper_text": return "Helper Text";
            case "property_counter_enabled": return "Counter Enabled";
            case "property_title_attr": return "Title";
            case "property_subtitle_attr": return "Subtitle";
            case "property_title_text_color": return "Title Text Color";
            case "property_subtitle_text_color": return "Subtitle Text Color";
            case "property_navigation_icon_tint": return "Nav Icon Tint";
            case "property_calendar_view_shown": return "Calendar View Shown";
            case "property_spinners_shown": return "Spinners Shown";
            case "property_time_24hour": return "24 Hour Mode";
            case "property_format_12h": return "Format 12h";
            case "property_format_24h": return "Format 24h";
            case "property_time_zone": return "Time Zone";
            case "property_lottie_file": return "Lottie File";
            case "property_lottie_autoplay": return "Lottie AutoPlay";
            case "property_lottie_loop": return "Lottie Loop";
            case "property_lottie_speed": return "Lottie Speed";
            case "property_layout_manager": return "Layout Manager";
            case "property_nested_scroll": return "Nested Scroll";
            case "property_user_input_enabled": return "User Input Enabled";
            default:
                String s = key.startsWith("property_") ? key.substring(9) : key;
                String[] parts = s.split("_");
                StringBuilder sb = new StringBuilder();
                for (String p : parts) {
                    if (p.isEmpty()) continue;
                    if (sb.length() > 0) sb.append(' ');
                    sb.append(Character.toUpperCase(p.charAt(0)));
                    if (p.length() > 1) sb.append(p.substring(1));
                }
                return sb.toString();
        }
    }
    

    /** attr_row_color / _dimen / _text / _selector / _enum / _boolean / _resource by AttrRegistry type. */
    private int attrRowIcon(String propertyKey) {
        int type = -1;
        try {
            AttrRegistry.Def def = AttrRegistry.getByKey(propertyKey);
            if (def != null) type = def.type;
        } catch (Throwable ignored) {
        }
        String name;
        switch (type) {
            case AttrRegistry.TYPE_COLOR:
            name = "attr_row_color";
            break;
            case AttrRegistry.TYPE_DIMEN:
            name = "attr_row_dimen";
            break;
            case AttrRegistry.TYPE_RESOURCE:
            name = "attr_row_resource";
            break;
            case AttrRegistry.TYPE_SELECTOR:
            name = attrRowIsBoolean(propertyKey) ? "attr_row_boolean" : "attr_row_enum";
            break;
            case AttrRegistry.TYPE_TEXT:
            name = "attr_row_text";
            break;
            default:
            return 0;
        }
        try {
            return getResources().getIdentifier(name, "drawable", getContext().getPackageName());
        } catch (Throwable ignored) {
            return 0;
        }
    }

    /** true/false selector (fa returns the shared trueFalse pair) vs a real option list. */
    private boolean attrRowIsBoolean(String propertyKey) {
        try {
            android.util.Pair[] opts = fa.a(propertyKey);
            if (opts == null || opts.length != 2) return false;
            return "false".equalsIgnoreCase(String.valueOf(opts[0].second));
        } catch (Throwable ignored) {
            return false;
        }
    }

    private void setIcon(ImageView imageView) {
        String key = this.b;
        int iconResId = 0;
        
        if (key == null) {

            imageView.setImageResource(R.drawable.abc_96);
            return;
        }

        // attribute rows: icon comes from the value type (attr_row_* vectors in res/drawable).
        // Not found -> falls through to the old per-property drawables below.
        int typedIcon = attrRowIcon(key);
        if (typedIcon != 0) {
            this.e = typedIcon;
            imageView.setImageResource(typedIcon);
            return;
        }
        
        switch (key) {
            case "property_id":
            iconResId = R.drawable.rename_96_blue;
            break;
            case "property_text":
            iconResId = R.drawable.abc_96;
            break;
            case "property_hint":
            iconResId = R.drawable.help_96_blue;
            break;
            case "property_weight":
            case "property_weight_sum":
            iconResId = R.drawable.one_to_many_48;
            break;
            case "property_rotate":
            iconResId = R.drawable.ic_reset_color_32dp;
            break;
            case "property_lines":
            case "property_max":
            case "property_progress":
            iconResId = R.drawable.numbers_48;
            break;
            case "property_alpha":
            iconResId = R.drawable.opacity_48;
            break;
            case "property_translation_x":
            iconResId = R.drawable.swipe_right_48;
            break;
            case "property_translation_y":
            iconResId = R.drawable.swipe_down_48;
            break;
            case "property_scale_x":
            case "property_scale_y":
            iconResId = R.drawable.resize_48;
            break;
            

            case "property_background_color":
            iconResId = R.drawable.color_palette_48;
            break;
            case "property_background_resource":
            iconResId = R.drawable.full_image_48;
            break;
            case "property_text_color":
            iconResId = R.drawable.color_palette_48;
            break;
            case "property_image":
            iconResId = R.drawable.full_image_48;
            break;
            
            default:

            iconResId = R.drawable.abc_96;
            break;
        }
        
        if (iconResId == 0) {
            iconResId = R.drawable.abc_96;
        }
        
        this.e = iconResId;
        imageView.setImageResource(iconResId);
    }
    
    
    public String getKey() {
        return this.b;
    }
    
    public void setValue(String str) {
        this.c = str;
        this.g.setText(str);
    }
    
    public String getValue() {
        return this.c;
    }
    
    public void setOnPropertyValueChangeListener(gi giVar) {
        this.l = giVar;
    }
    

    private static boolean isViewRefKey(String key) {
        if (key == null) return false;
        // bias is a float 0..1 — not a view-id target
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

    private void openViewRefPicker() {
        try {
            final kd kdVar = new kd((Activity) getContext());
            String title = this.f != null && this.f.getText() != null
                    ? this.f.getText().toString() : "Target";
            kdVar.a(title);
            android.view.View root = kp.a(getContext(), R.layout.property_popup_selector_single);
            final android.view.ViewGroup container = (android.view.ViewGroup) root.findViewById(R.id.rg_content);
            // CRITICAL: plain ViewGroup + RadioButtons do NOT exclusive-check.
            // Without RadioGroup, (none) stays checked and Select always returns (none).
            final android.widget.RadioGroup radioGroup = new android.widget.RadioGroup(getContext());
            radioGroup.setOrientation(android.widget.RadioGroup.VERTICAL);
            android.view.ViewGroup.LayoutParams full =
                    new android.view.ViewGroup.LayoutParams(
                            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                            android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
            radioGroup.setLayoutParams(full);

            java.util.ArrayList<String> options = new java.util.ArrayList<String>();
            options.add("(none)");
            options.add("parent");
            try {
                if (this.j != null && this.k != null) {
                    java.util.ArrayList<com.nexusteam.internal.beans.ViewBean> all =
                            ma.a(this.j).a(this.k.getXmlName());
                    if (all != null) {
                        for (int i = 0; i < all.size(); i++) {
                            com.nexusteam.internal.beans.ViewBean vb = all.get(i);
                            if (vb == null || vb.id == null) continue;
                            if (selfId != null && selfId.equals(vb.id)) continue;
                            if (vb.id.startsWith("_")) continue;
                            if (!options.contains(vb.id)) options.add(vb.id);
                        }
                    }
                }
            } catch (Throwable ignored) {}

            String current = this.c != null ? this.c.trim() : "";
            if (current.startsWith("@id/")) current = current.substring(4);
            if (current.startsWith("@+id/")) current = current.substring(5);
            if (current.length() == 0) current = "(none)";

            android.util.Log.d("BL_ViewRef", "open key=" + this.b
                    + " current=" + current + " options=" + options.size()
                    + " selfId=" + selfId);

            int checkedId = -1;
            for (int i = 0; i < options.size(); i++) {
                String opt = options.get(i);
                android.widget.RadioButton rb = new android.widget.RadioButton(getContext());
                int id = android.view.View.generateViewId();
                rb.setId(id);
                rb.setText(opt);
                rb.setTag(opt);
                android.widget.RadioGroup.LayoutParams lp =
                        new android.widget.RadioGroup.LayoutParams(
                                android.widget.RadioGroup.LayoutParams.MATCH_PARENT,
                                (int) (kp.a(getContext(), 1.0f) * 40.0f));
                rb.setGravity(19);
                rb.setLayoutParams(lp);
                radioGroup.addView(rb);
                if (opt.equals(current)) {
                    checkedId = id;
                }
            }
            if (checkedId != -1) {
                radioGroup.check(checkedId);
            }
            // Replace layout content with our RadioGroup
            container.removeAllViews();
            container.addView(radioGroup);

            kdVar.a(root);
            kdVar.a(kq.a().a(getContext(), R.string.common_word_select), new View.OnClickListener() {
                public void onClick(View v) {
                    String selected = "(none)";
                    int checked = radioGroup.getCheckedRadioButtonId();
                    if (checked != -1) {
                        android.view.View rb = radioGroup.findViewById(checked);
                        if (rb != null && rb.getTag() != null) {
                            selected = String.valueOf(rb.getTag());
                        }
                    }
                    android.util.Log.d("BL_ViewRef", "SELECT key=" + gp.this.b
                            + " value=" + selected + " checkedId=" + checked);
                    gp.this.setValue(selected);
                    if (gp.this.l != null) {
                        gp.this.l.a(gp.this.b, selected);
                    }
                    kdVar.dismiss();
                }
            });
            kdVar.b(kq.a().a(getContext(), R.string.common_word_cancel), new View.OnClickListener() {
                public void onClick(View v) { kdVar.dismiss(); }
            });
            kdVar.show();
        } catch (Throwable t) {
            android.util.Log.e("BL_ViewRef", "openViewRefPicker failed", t);
            a(0, 255);
        }
    }

    public void onClick(View view) {
        if (!ki.a()) {
            String str = this.b;
            // View-ref constraint / relative target → pick from sibling ViewBeans
            if (isViewRefKey(str)) {
                openViewRefPicker();
                return;
            }
            // Same dialog as Text / Hint (property_popup_input_text + lk)
            if ("property_attributes".equals(str)
                    || "property_convert".equals(str)
                    || "property_card_corner_radius".equals(str)
                    || "property_card_elevation".equals(str)
                    || "property_slider_value_from".equals(str)
                    || "property_slider_value_to".equals(str)
                    || "property_slider_value".equals(str)
                    || "property_corner_radius".equals(str)
                    || "property_stroke_width".equals(str)
                    || "property_chip_corner".equals(str)
                    || "property_elevation_attr".equals(str)
                    || "property_chip_icon_visible".equals(str)
                    || "property_close_icon_visible".equals(str)
                    || "property_checkable_attr".equals(str)
                    || "property_track_thickness".equals(str)
                    || "property_indicator_size".equals(str)
                    || "property_item_icon_size".equals(str)
                    || "property_label_visibility".equals(str)
                    || "property_tab_mode".equals(str)
                    || "property_tab_gravity".equals(str)
                    || "property_tab_indicator_height".equals(str)
                    || "property_box_background_mode".equals(str)
                    || "property_box_stroke_width".equals(str)
                    || "property_helper_text".equals(str)
                    || "property_counter_enabled".equals(str)
                    || "property_title_attr".equals(str)
                    || "property_subtitle_attr".equals(str)
                    || "property_calendar_view_shown".equals(str)
                    || "property_spinners_shown".equals(str)
                    || "property_time_24hour".equals(str)
                    || "property_format_12h".equals(str)
                    || "property_format_24h".equals(str)
                    || "property_time_zone".equals(str)
                    || "property_lottie_file".equals(str)
                    || "property_lottie_autoplay".equals(str)
                    || "property_lottie_loop".equals(str)
                    || "property_lottie_speed".equals(str)
                    || "property_layout_manager".equals(str)
                    || "property_nested_scroll".equals(str)
                    || "property_user_input_enabled".equals(str)
                    || "property_grid_columns".equals(str)
                    || "property_grid_h_spacing".equals(str)
                    || "property_grid_v_spacing".equals(str)
                    || "property_grid_column_width".equals(str)
                    || "property_completion_threshold".equals(str)
                    || "property_dropdown_width".equals(str)
                    || "property_chip_stroke_width".equals(str)
                    || "property_helper_text".equals(str)
                    || "property_divider_height".equals(str)) {
                a(0, 255);
                return;
            }
            // Generic: every AttrRegistry attribute opens the input editor.
            // Without this, rows whose key has no case below are dead on tap.
            if (AttrRegistry.getByKey(str) != null) {
                a(0, 255);
                return;
            }
            char c2 = 65535;
            switch (str.hashCode()) {
                case -1553367436:
                if (str.equals("property_alpha")) {
                    c2 = 9;
                    break;
                }
                break;
                case -1543300075:
                if (str.equals("property_lines")) {
                    c2 = 6;
                    break;
                }
                break;
                case -1019734351:
                if (str.equals("property_hint")) {
                    c2 = 2;
                    break;
                }
                break;
                case -1019380393:
                if (str.equals("property_text")) {
                    c2 = 1;
                    break;
                }
                break;
                case -1018178217:
                if (str.equals("property_progress")) {
                    c2 = 8;
                    break;
                }
                break;
                case -864174086:
                if (str.equals("property_max")) {
                    c2 = 7;
                    break;
                }
                break;
                case -710204242:
                if (str.equals("property_weight_sum")) {
                    c2 = 4;
                    break;
                }
                break;
                case -420171003:
                if (str.equals("property_rotate")) {
                    c2 = 5;
                    break;
                }
                break;
                case -286582750:
                if (str.equals("property_weight")) {
                    c2 = 3;
                    break;
                }
                break;
                case 20737408:
                if (str.equals("property_translation_x")) {
                    c2 = 10;
                    break;
                }
                break;
                case 20737409:
                if (str.equals("property_translation_y")) {
                    c2 = 11;
                    break;
                }
                break;
                case 386320985:
                if (str.equals("property_scale_x")) {
                    c2 = 12;
                    break;
                }
                break;
                case 386320986:
                if (str.equals("property_scale_y")) {
                    c2 = 13;
                    break;
                }
                break;
                case 1357596613:
                if (str.equals("property_id")) {
                    c2 = 0;
                    break;
                }
                break;
            }
            switch (c2) {
                case 0:
                a();
                return;
                case 1:
                case 2:
                a(0, 255);
                return;
                case 3:
                case 4:
                case 5:
                case 6:
                case 7:
                case 8:
                b();
                return;
                case 9:
                b(0, 1);
                return;
                case 10:
                case 11:
                b(-9999, 9999);
                return;
                case 12:
                case 13:
                b(0, 99);
                return;
                default:
                return;
            }
        }
    }
    
    private void a() {
        final kd kdVar = new kd((Activity) getContext());
        kdVar.a(this.f.getText().toString());
        kdVar.a(this.e);
        View a2 = kp.a(getContext(), R.layout.property_popup_input_text);
        final EditText editText = (EditText) a2.findViewById(R.id.ed_input);
        editText.setPrivateImeOptions("defaultInputmode=english;");
        editText.setLines(1);
        editText.setInputType(524289);
        editText.setImeOptions(6);
        final ls lsVar = new ls(this.f210a, (TextInputLayout) a2.findViewById(R.id.ti_input), fc.b, fc.c(), ma.a(this.j).b(this.k), this.c);
        lsVar.a(this.c);
        kdVar.a(a2);
        kdVar.a(kq.a().a(getContext(), R.string.common_word_save), new View.OnClickListener() {
            public void onClick(View view) {
                if (lsVar.a()) {
                    gp.this.setValue(editText.getText().toString());
                    if (gp.this.l != null) {
                        gp.this.l.a(gp.this.b, gp.this.c);
                    }
                    kdVar.dismiss();
                }
            }
        });
        kdVar.b(kq.a().a(getContext(), R.string.common_word_cancel), new View.OnClickListener() {
            public void onClick(View view) {
                kdVar.dismiss();
            }
        });
        kdVar.show();
    }
    
    private void a(int i2, int i3) {
        final kd kdVar = new kd((Activity) getContext());
        kdVar.a(this.f.getText().toString());
        kdVar.a(this.e);
        View a2 = kp.a(getContext(), R.layout.property_popup_input_text);
        final EditText editText = (EditText) a2.findViewById(R.id.ed_input);
        final lk lkVar = new lk(this.f210a, (TextInputLayout) a2.findViewById(R.id.ti_input), i2, i3);
        lkVar.a(this.c);
        kdVar.a(a2);
        kdVar.a(kq.a().a(getContext(), R.string.common_word_save), new View.OnClickListener() {
            public void onClick(View view) {
                if (lkVar.a()) {
                    gp.this.setValue(editText.getText().toString());
                    if (gp.this.l != null) {
                        gp.this.l.a(gp.this.b, gp.this.c);
                    }
                    kdVar.dismiss();
                }
            }
        });
        kdVar.b(kq.a().a(getContext(), R.string.common_word_cancel), new View.OnClickListener() {
            public void onClick(View view) {
                kdVar.dismiss();
            }
        });
        kdVar.show();
    }
    
    private void b() {
        final kd kdVar = new kd((Activity) getContext());
        kdVar.a(this.f.getText().toString());
        kdVar.a(this.e);
        View a2 = kp.a(getContext(), R.layout.property_popup_input_text);
        final EditText editText = (EditText) a2.findViewById(R.id.ed_input);
        editText.setInputType(InputDeviceCompat.SOURCE_TOUCHSCREEN);
        editText.setText(this.c);
        final ll llVar = new ll(
        this.f210a,
        (TextInputLayout) a2.findViewById(R.id.ti_input),
        0,
        ("property_max".equals(this.b) || "property_progress".equals(this.b))
        ? Integer.MAX_VALUE
        : 999
        );
        
        kdVar.a(a2);
        kdVar.a(kq.a().a(getContext(), R.string.common_word_save), new View.OnClickListener() {
            public void onClick(View view) {
                if (llVar.a()) {
                    gp.this.setValue(editText.getText().toString());
                    if (gp.this.l != null) {
                        gp.this.l.a(gp.this.b, gp.this.c);
                    }
                    kdVar.dismiss();
                }
            }
        });
        kdVar.b(kq.a().a(getContext(), R.string.common_word_cancel), new View.OnClickListener() {
            public void onClick(View view) {
                kdVar.dismiss();
            }
        });
        kdVar.show();
    }
    
    private void b(int i2, int i3) {
        final kd kdVar = new kd((Activity) getContext());
        kdVar.a(this.f.getText().toString());
        kdVar.a(this.e);
        View a2 = kp.a(getContext(), R.layout.property_popup_input_text);
        final EditText editText = (EditText) a2.findViewById(R.id.ed_input);
        editText.setInputType(i2 < 0 ? 12290 : 8194);
        editText.setText(this.c);
        final lg lgVar = new lg(this.f210a, (TextInputLayout) a2.findViewById(R.id.ti_input), i2, i3);
        kdVar.a(a2);
        kdVar.a(kq.a().a(getContext(), R.string.common_word_save), new View.OnClickListener() {
            public void onClick(View view) {
                if (lgVar.a()) {
                    gp.this.setValue(editText.getText().toString());
                    if (gp.this.l != null) {
                        gp.this.l.a(gp.this.b, gp.this.c);
                    }
                    kdVar.dismiss();
                }
            }
        });
        kdVar.b(kq.a().a(getContext(), R.string.common_word_cancel), new View.OnClickListener() {
            public void onClick(View view) {
                kdVar.dismiss();
            }
        });
        kdVar.show();
    }


}
