package com.nexusteam.internal;
import com.nexusteam.blacklogics.R;

import android.app.Activity;
import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RelativeLayout;
import android.widget.TextView;

public class gv extends RelativeLayout implements View.OnClickListener {
    public String f240a = "";
    public String b = "";
    private TextView c;
    private TextView d;
    private ImageView e;
    private int f;
    private View g;
    private View h;
    public ViewGroup i;
    public gi j;
    
    public gv(Context context, boolean z) {
        super(context);
        a(context, z);
    }
    
    private void a(Context context, boolean z) {
        kp.a(context, this, R.layout.property_selector_item);
        this.c = (TextView) findViewById(R.id.tv_name);
        this.d = (TextView) findViewById(R.id.tv_value);
        this.e = (ImageView) findViewById(R.id.img_left_icon);
        this.g = findViewById(R.id.property_item);
        this.h = findViewById(R.id.property_menu_item);
        if (z) {
            setOnClickListener(this);
            setSoundEffectsEnabled(true);
        }
    }
    
    public void setOrientationItem(int i2) {
        if (i2 == 0) {
            this.g.setVisibility(8);
            this.h.setVisibility(0);
            return;
        }
        this.g.setVisibility(0);
        this.h.setVisibility(8);
    }
    
    public void setKey(String str) {
        this.f240a = str;
        int identifier = getResources().getIdentifier(str, "string", getContext().getPackageName());
        if (identifier > 0) {
            this.c.setText(kq.a().a(getResources(), identifier));
            char c2 = 65535;
            int hashCode = str.hashCode();
            if (hashCode != -1623888455) {
                if (hashCode != -10402863) {
                    if (hashCode == 1618119219 && str.equals("property_ad_size")) {
                        c2 = 0;
                    }
                } else if (str.equals("property_indeterminate")) {
                    c2 = 2;
                }
            } else if (str.equals("property_scale_type")) {
                c2 = 1;
            }
            switch (c2) {
                case 0:
                    this.f = R.drawable.widget_admob;
                    break;
                case 1:
                    this.f = R.drawable.enlarge_48;
                    break;
                case 2:
                    this.f = R.drawable.event_on_accuracy_changed_48dp;
                    break;
            }
            if (this.h.getVisibility() == 0) {
                ((ImageView) findViewById(R.id.img_icon)).setImageResource(this.f);
                ((TextView) findViewById(R.id.tv_title)).setText(kq.a().a(getContext(), identifier));
                return;
            }
            this.e.setImageResource(this.f);
        }
    }
    
    public String getKey() {
        return this.f240a;
    }
    
    public void setValue(String str) {
        this.b = str;
        this.d.setText(str);
    }
    
    public String getValue() {
        return this.b;
    }
    
    public void setOnPropertyValueChangeListener(gi giVar) {
        this.j = giVar;
    }
    
    public void onClick(View view) {
        if (!ki.a()) {
            a();
        }
    }
    
    private void a() {
        kd dialog = new kd((Activity) getContext());
        String property = this.f240a;
        // Professional title (Sketchware Pro style)
        String title = professionalTitle(property);
        if (title == null || title.length() == 0) {
            title = this.c.getText().toString();
        }
        dialog.a(title);
        dialog.a(this.f);
        
        View layout = kp.a(getContext(), R.layout.property_popup_selector_single);
        this.i = (ViewGroup) layout.findViewById(R.id.rg_content);
        
        String[] options = optionsFor(property);
        
        for (String option : options) {
            RadioButton button = a(option);
            this.i.addView(button);
        }
        
        int count = this.i.getChildCount();
        for (int i = 0; i < count; i++) {
            RadioButton btn = (RadioButton) this.i.getChildAt(i);
            String tag = btn.getTag().toString();
            if (tag.equals(this.b)) {
                btn.setChecked(true);
                break;
            }
        }
        
        dialog.a(layout);
        
        String selectText = kq.a().a(getContext(), R.string.common_word_select);
        dialog.a(selectText, new gv$1(this, dialog));
        
        String cancelText = kq.a().a(getContext(), R.string.common_word_cancel);
        dialog.b(cancelText, new gv$2(this, dialog));
        
        dialog.show();
    }
    
    class gv$1 implements View.OnClickListener {
        final  kd a;
        final  gv b;
        
        gv$1(gv gvVar, kd dialog) {
            this.b = gvVar;
            this.a = dialog;
        }
        
        @Override
        public void onClick(View v) {
            ViewGroup group = gv.a(this.b);
            int count = group.getChildCount();
            for (int i = 0; i < count; i++) {
                RadioButton button = (RadioButton) group.getChildAt(i);
                if (button.isChecked()) {
                    this.b.setValue(button.getTag().toString());
                    break;
                }
            }
            if (gv.b(this.b) != null) {
                gv.b(this.b).a(gv.c(this.b), gv.d(this.b));
            }
            this.a.dismiss();
        }
    }
    
    class gv$2 implements View.OnClickListener {
        final  kd a;
        final  gv b;
        
        gv$2(gv gvVar, kd dialog) {
            this.b = gvVar;
            this.a = dialog;
        }
        
        @Override
        public void onClick(View v) {
            this.a.dismiss();
        }
    }
    
    private RadioButton a(String str) {
        RadioButton radioButton = new RadioButton(getContext());
        radioButton.setTextSize(2, 12.0f);
        radioButton.setText(str);
        radioButton.setTag(str);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = (int) kp.a(getContext(), 4.0f);
        layoutParams.bottomMargin = (int) kp.a(getContext(), 4.0f);
        radioButton.setGravity(19);
        radioButton.setLayoutParams(layoutParams);
        return radioButton;
    }
    
    static ViewGroup a(gv gvVar) {
        return gvVar.i;
    }
    
    static gi b(gv gvVar) {
        return gvVar.j;
    }
    
    static String c(gv gvVar) {
        return gvVar.f240a;
    }
    
    static String d(gv gvVar) {
        return gvVar.b;
    }

    /** Fixed-option lists for selector properties (Sketchware Pro style). */
    private static String[] optionsFor(String property) {
        if (property == null) return new String[0];
        if (property.equals("property_scale_type")) {
            return fa.j != null ? fa.j : new String[] {
                "CENTER", "CENTER_CROP", "CENTER_INSIDE", "FIT_CENTER",
                "FIT_END", "FIT_START", "FIT_XY", "MATRIX"
            };
        }
        if (property.equals("property_ad_size")) {
            return fa.k != null ? fa.k : new String[] {
                "BANNER", "LARGE_BANNER", "MEDIUM_RECTANGLE", "FULL_BANNER", "LEADERBOARD", "SMART_BANNER"
            };
        }
        if (property.equals("property_indeterminate")) {
            return fa.l != null ? fa.l : new String[] { "true", "false" };
        }
        if (property.equals("property_layout_manager")) {
            return new String[] {
                "LinearLayoutManager",
                "GridLayoutManager",
                "StaggeredGridLayoutManager"
            };
        }
        if (property.equals("property_visibility")) {
            return new String[] { "visible", "invisible", "gone" };
        }
        if (property.equals("property_over_scroll") || property.equals("property_overscroll_mode")) {
            return new String[] { "always", "ifContentScrolls", "never" };
        }
        if (property.equals("property_icon_gravity")) {
            return new String[] { "textStart", "textTop", "textEnd", "textBottom", "start", "end" };
        }
        if (property.equals("property_end_icon_mode")) {
            return new String[] { "none", "clear_text", "password_toggle", "dropdown_menu", "custom" };
        }
        if (property.equals("property_box_background_mode")) {
            return new String[] { "none", "filled", "outline" };
        }
        if (property.equals("property_tab_mode")) {
            return new String[] { "fixed", "scrollable", "auto" };
        }
        if (property.equals("property_tab_gravity")) {
            return new String[] { "fill", "center", "start" };
        }
        if (property.equals("property_label_visibility") || property.equals("property_label_visibility_mode")) {
            return new String[] { "auto", "selected", "labeled", "unlabeled" };
        }
        if (property.equals("property_fab_size")) {
            return new String[] { "normal", "mini", "auto" };
        }
        if (property.equals("property_fab_alignment") || property.equals("property_fab_alignment_mode")) {
            return new String[] { "center", "end" };
        }
        if (property.equals("property_label_behavior")) {
            return new String[] { "floating", "withinBounds", "gone" };
        }
        if (property.equals("property_button_size")) {
            return new String[] { "standard", "wide", "icon_only" };
        }
        if (property.equals("property_color_scheme")) {
            return new String[] { "dark", "light", "auto" };
        }
        if (property.equals("property_resize_mode")) {
            return new String[] { "fit", "fixed_width", "fixed_height", "fill", "zoom" };
        }
        if (property.equals("property_surface_type")) {
            return new String[] { "surface_view", "texture_view", "none" };
        }
        if (property.equals("property_scrollbars")) {
            return new String[] { "none", "horizontal", "vertical", "both" };
        }
        if (property.equals("property_scrollbar_style")) {
            return new String[] { "insideOverlay", "insideInset", "outsideOverlay", "outsideInset" };
        }
        if (property.equals("property_orientation_attr") || property.equals("property_orientation")) {
            return new String[] { "horizontal", "vertical" };
        }
        if (property.equals("property_spinner_mode")) {
            return new String[] { "dialog", "dropdown" };
        }
        if (property.equals("property_choice_mode")) {
            return new String[] { "none", "singleChoice", "multipleChoice", "multipleChoiceModal" };
        }
        // Boolean-like fixed options
        if (property.equals("property_nested_scroll")
                || property.equals("property_fill_viewport")
                || property.equals("property_fade_scrollbars")
                || property.equals("property_measure_all_children")
                || property.equals("property_user_input_enabled")
                || property.equals("property_lottie_autoplay")
                || property.equals("property_lottie_loop")
                || property.equals("property_chip_icon_visible")
                || property.equals("property_close_icon_visible")
                || property.equals("property_checkable_attr")
                || property.equals("property_counter_enabled")
                || property.equals("property_calendar_view_shown")
                || property.equals("property_spinners_shown")) {
            return new String[] { "true", "false" };
        }
        return new String[0];
    }

    /** Human-readable dialog titles (Sketchware Pro style). */
    private static String professionalTitle(String property) {
        if (property == null) return "";
        switch (property) {
            case "property_scale_type": return "Scale Type";
            case "property_ad_size": return "Ad Size";
            case "property_indeterminate": return "Indeterminate";
            case "property_layout_manager": return "Layout Manager";
            case "property_visibility": return "Visibility";
            case "property_over_scroll":
            case "property_overscroll_mode": return "Over Scroll Mode";
            case "property_icon_gravity": return "Icon Gravity";
            case "property_end_icon_mode": return "End Icon Mode";
            case "property_box_background_mode": return "Box Background Mode";
            case "property_tab_mode": return "Tab Mode";
            case "property_tab_gravity": return "Tab Gravity";
            case "property_label_visibility":
            case "property_label_visibility_mode": return "Label Visibility";
            case "property_fab_size": return "FAB Size";
            case "property_fab_alignment":
            case "property_fab_alignment_mode": return "FAB Alignment";
            case "property_label_behavior": return "Label Behavior";
            case "property_button_size": return "Button Size";
            case "property_color_scheme": return "Color Scheme";
            case "property_resize_mode": return "Resize Mode";
            case "property_surface_type": return "Surface Type";
            case "property_scrollbars": return "Scrollbars";
            case "property_scrollbar_style": return "Scrollbar Style";
            case "property_orientation":
            case "property_orientation_attr": return "Orientation";
            case "property_spinner_mode": return "Spinner Mode";
            case "property_choice_mode": return "Choice Mode";
            case "property_nested_scroll": return "Nested Scrolling";
            case "property_fill_viewport": return "Fill Viewport";
            case "property_fade_scrollbars": return "Fade Scrollbars";
            case "property_measure_all_children": return "Measure All Children";
            case "property_user_input_enabled": return "User Input Enabled";
            case "property_lottie_autoplay": return "Auto Play";
            case "property_lottie_loop": return "Loop";
            case "property_chip_icon_visible": return "Chip Icon Visible";
            case "property_close_icon_visible": return "Close Icon Visible";
            case "property_checkable_attr": return "Checkable";
            case "property_counter_enabled": return "Counter Enabled";
            case "property_calendar_view_shown": return "Calendar View Shown";
            case "property_spinners_shown": return "Spinners Shown";
            default: return "";
        }
    }

}
