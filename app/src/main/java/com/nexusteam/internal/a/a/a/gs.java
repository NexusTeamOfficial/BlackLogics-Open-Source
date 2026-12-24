package com.nexusteam.internal;
import com.nexusteam.blacklogics.R;

import android.app.Activity;
import android.content.Context;
import android.util.Pair;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import com.nexusteam.blacklogics.R;

public class gs extends RelativeLayout implements View.OnClickListener {

    public String f231a = "";
    public int b = -1;
    private TextView c;
    private TextView d;
    private ImageView e;
    private int f;
    private View g;
    private View h;
    public ViewGroup i;
    public gi j;
    /** When set, user picked custom dp (Sketchware Pro style). Index b == CUSTOM_INDEX. */
    public String customValue = null;
    public static final int CUSTOM_INDEX = -999;

    public gs(Context context, boolean z) {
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
        this.f231a = str;
        // Always prefer professional titles for known keys (avoid broken/truncated string resources)
        String forced = null;
        if ("property_grid_stretch_mode".equals(str)) forced = "Grid Stretch Mode";
        else if ("property_grid_h_spacing".equals(str)) forced = "Grid H Spacing";
        else if ("property_grid_v_spacing".equals(str)) forced = "Grid V Spacing";
        else if ("property_grid_column_width".equals(str)) forced = "Grid Column Width";
        else if ("property_grid_columns".equals(str)) forced = "Grid Columns";
        else if ("property_completion_threshold".equals(str)) forced = "Completion Threshold";
        else if ("property_dropdown_width".equals(str)) forced = "Dropdown Width";
        else if ("property_label_visibility".equals(str)) forced = "Label Visibility";
        else if ("property_tab_mode".equals(str)) forced = "Tab Mode";
        else if ("property_tab_gravity".equals(str)) forced = "Tab Gravity";
        else if ("property_box_background_mode".equals(str)) forced = "Box Background Mode";
        else if ("property_scrollbars".equals(str)) forced = "Scrollbars";
        else if ("property_scrollbar_style".equals(str)) forced = "Scrollbar Style";
        else if ("property_nested_scroll".equals(str)) forced = "Nested Scrolling";
        else if ("property_user_input_enabled".equals(str)) forced = "User Input Enabled";
        else if ("property_button_size".equals(str)) forced = "Button Size";
        else if ("property_color_scheme".equals(str)) forced = "Color Scheme";
        if (forced != null) {
            this.c.setText(forced);
        } else {
            int identifier = getResources().getIdentifier(str, "string", getContext().getPackageName());
            if (identifier > 0) {
                this.c.setText(kq.a().a(getResources(), identifier));
            } else {
                String pretty = str != null && str.startsWith("property_") ? str.substring(9).replace('_', ' ') : str;
                if (pretty != null && pretty.length() > 0) {
                    pretty = Character.toUpperCase(pretty.charAt(0)) + pretty.substring(1);
                }
                this.c.setText(pretty != null ? pretty : "");
            }
        }

        // Icon selection
        this.f = R.drawable.grid_3_48; // default
        if ("property_text_size".equals(str)) this.f = R.drawable.text_width_96;
        else if ("property_text_style".equals(str)) this.f = R.drawable.abc_96_color;
        else if ("property_ime_option".equals(str) || "property_input_type".equals(str)) this.f = R.drawable.keyboard_48;
        else if ("property_spinner_mode".equals(str)) this.f = R.drawable.pull_down_48;
        else if ("property_choice_mode".equals(str)) this.f = R.drawable.multiple_choice_48;
        else if ("property_first_day_of_week".equals(str)) this.f = R.drawable.monday_48;
        else if ("property_orientation".equals(str)) this.f = R.drawable.grid_3_48;
        else if ("property_grid_stretch_mode".equals(str)) this.f = R.drawable.grid_3_48;
        else if (str.contains("tab") || str.contains("mode") || str.contains("visibility") || str.contains("gravity")) this.f = R.drawable.pull_down_48;

        if (this.h.getVisibility() == 0) {
            ((ImageView) findViewById(R.id.img_icon)).setImageResource(this.f);
            ((TextView) findViewById(R.id.tv_title)).setText(this.c.getText());
            return;
        }
        this.e.setImageResource(this.f);
    }

    public String getKey() {
        return this.f231a;
    }

    public void setValue(int i2) {
        this.customValue = null;
        this.b = i2 < 0 ? 0 : i2;
        String label = null;
        try {
            label = fa.a(this.f231a, this.b);
        } catch (Throwable ignored) {
            label = null;
        }
        if (label == null || label.length() == 0) {
            label = String.valueOf(this.b);
        }
        if (this.d != null) {
            this.d.setText(label);
        }
    }

    /** Sketchware Pro style: set a free-form dp / dimension string. */
    public void setCustomValue(String value) {
        if (value == null) value = "";
        value = value.trim();
        this.customValue = value;
        this.b = CUSTOM_INDEX;
        if (this.d != null) {
            this.d.setText(value.length() > 0 ? value : "custom");
        }
    }

    public boolean hasCustomValue() {
        return this.b == CUSTOM_INDEX && this.customValue != null && this.customValue.length() > 0;
    }

    public String getCustomValue() {
        return this.customValue != null ? this.customValue : "";
    }

    /** True for dimension-like properties that should offer Custom DP input. */
    private boolean supportsCustomDp() {
        String k = this.f231a;
        if (k == null) return false;
        return k.equals("property_grid_h_spacing")
                || k.equals("property_grid_v_spacing")
                || k.equals("property_grid_column_width")
                || k.equals("property_dropdown_width")
                || k.equals("property_tab_indicator_height")
                || k.equals("property_box_stroke_width")
                || k.equals("property_chip_stroke_width")
                || k.equals("property_item_icon_size")
                || k.equals("property_stroke_width")
                || k.equals("property_corner_radius")
                || k.equals("property_card_corner")
                || k.equals("property_card_elevation")
                || k.equals("property_elevation_attr")
                || k.equals("property_chip_corner")
                || k.equals("property_track_thickness")
                || k.equals("property_indicator_size");
    }

    public int getValue() {
        // never leave at -1 (unset) — treat as 0 so dialog/save always have a valid index
        return this.b < 0 ? 0 : this.b;
    }

    public void setOnPropertyValueChangeListener(gi giVar) {
        this.j = giVar;
    }

    public void onClick(View view) {
        if (!ki.a()) {
            // Open radio dialog for any property that has options registered in fa
            if (fa.a(this.f231a) != null) {
                a();
            }
        }
    }

    private void a() {
        final kd kdVar = new kd((Activity) getContext());
        kdVar.a(this.c.getText().toString());
        kdVar.a(this.f);
        View a2 = kp.a(getContext(), R.layout.property_popup_selector_single);
        this.i = (ViewGroup) a2.findViewById(R.id.rg_content);
        TextView textView = (TextView) a2.findViewById(R.id.desc);
        int i2 = 0;
        if (this.f231a == "property_ime_option") {
            textView.setText(kq.a().a(getContext(), R.string.property_description_edittext_ime_options));
            textView.setVisibility(0);
        } else {
            textView.setVisibility(8);
        }
        Pair[] opts = fa.a(this.f231a);
        if (opts != null) {
            for (Pair a3 : opts) {
                this.i.addView(a((Pair<Integer, String>) a3));
            }
        }

        // Sketchware Pro style: Custom DP input for dimension properties
        final boolean allowCustom = supportsCustomDp();
        final EditText customEdit;
        final RadioButton customRadio;
        if (allowCustom) {
            customRadio = new RadioButton(getContext());
            customRadio.setText(StringResourceManager.a().a(this.getContext(), R.string.ui_custom_dp));
            customRadio.setTag(Integer.valueOf(CUSTOM_INDEX));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, (int) (kp.a(getContext(), 1.0f) * 40.0f));
            customRadio.setGravity(19);
            customRadio.setLayoutParams(lp);
            this.i.addView(customRadio);

            customEdit = new EditText(getContext());
            customEdit.setHint("e.g. 20");
            customEdit.setInputType(InputType.TYPE_CLASS_NUMBER);
            customEdit.setSingleLine(true);
            int pad = (int) (kp.a(getContext(), 1.0f) * 12.0f);
            customEdit.setPadding(pad, pad / 2, pad, pad / 2);
            LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(-1, -2);
            elp.setMargins(pad * 2, 0, pad, pad);
            customEdit.setLayoutParams(elp);
            if (hasCustomValue()) {
                // strip trailing dp for edit field
                String cv = this.customValue;
                if (cv.endsWith("dp")) cv = cv.substring(0, cv.length() - 2);
                customEdit.setText(cv);
            }
            customEdit.setEnabled(hasCustomValue());
            this.i.addView(customEdit);

            customRadio.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
                public void onCheckedChanged(android.widget.CompoundButton buttonView, boolean isChecked) {
                    customEdit.setEnabled(isChecked);
                    if (isChecked) customEdit.requestFocus();
                }
            });
        } else {
            customEdit = null;
            customRadio = null;
        }

        // Restore previously selected value
        int want = this.b;
        if (want < 0 && want != CUSTOM_INDEX && opts != null && opts.length > 0 && opts[0].first instanceof Integer) {
            want = ((Integer) opts[0].first).intValue();
        }
        int childCount = this.i.getChildCount();
        boolean checked = false;
        while (i2 < childCount) {
            View child = this.i.getChildAt(i2);
            if (child instanceof RadioButton) {
                RadioButton radioButton = (RadioButton) child;
                Object tag = radioButton.getTag();
                if (tag != null && Integer.valueOf(tag.toString()).intValue() == want) {
                    radioButton.setChecked(true);
                    checked = true;
                    break;
                }
            }
            i2++;
        }
        if (!checked && childCount > 0) {
            // prefer first RadioButton
            for (int c = 0; c < childCount; c++) {
                if (this.i.getChildAt(c) instanceof RadioButton) {
                    ((RadioButton) this.i.getChildAt(c)).setChecked(true);
                    break;
                }
            }
        }
        kdVar.a(a2);
        kdVar.a(kq.a().a(getContext(), R.string.common_word_select), new View.OnClickListener() {
            public void onClick(View view) {
                int childCount = gs.this.i.getChildCount();
                for (int i = 0; i < childCount; i++) {
                    View child = gs.this.i.getChildAt(i);
                    if (!(child instanceof RadioButton)) continue;
                    RadioButton radioButton = (RadioButton) child;
                    if (!radioButton.isChecked()) continue;
                    int tag = Integer.valueOf(radioButton.getTag().toString()).intValue();
                    if (tag == CUSTOM_INDEX && customEdit != null) {
                        String raw = customEdit.getText().toString().trim();
                        if (raw.length() == 0) raw = "0";
                        // accept "20" or "20dp"
                        if (!raw.endsWith("dp") && !raw.equals("match_parent") && !raw.equals("wrap_content")
                                && !raw.equals("auto_fit") && !raw.contains("%")) {
                            raw = raw + "dp";
                        }
                        gs.this.setCustomValue(raw);
                    } else {
                        gs.this.setValue(tag);
                    }
                    break;
                }
                if (gs.this.j != null) {
                    gs.this.j.a(gs.this.f231a, Integer.valueOf(gs.this.b));
                }
                kdVar.dismiss();
            }
        });
        kdVar.b(kq.a().a(getContext(), R.string.common_word_cancel), new View.OnClickListener() {
            public void onClick(View view) {
                kdVar.dismiss();
            }
        });
        kdVar.show();
    }

    private RadioButton a(Pair<Integer, String> pair) {
        RadioButton radioButton = new RadioButton(getContext());
        radioButton.setText((CharSequence) pair.second);
        radioButton.setTag(pair.first);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, (int) (kp.a(getContext(), 1.0f) * 40.0f));
        radioButton.setGravity(19);
        radioButton.setLayoutParams(layoutParams);
        return radioButton;
    }
}
