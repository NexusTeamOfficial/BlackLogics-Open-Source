package com.nexusteam.internal;
import com.nexusteam.blacklogics.R;

import com.nexusteam.internal.hl;
import android.app.Activity;
import android.content.Context;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

public class gk extends RelativeLayout implements View.OnClickListener {

    private Context f191a;
    public String b;
    public int c;
    private TextView d;
    private TextView e;
    private View f;
    private ImageView g;
    private int h;
    private View i;
    private View j;
    public gi k;

    public gk(Context context, boolean z) {
        super(context);
        a(context, z);
    }

    private void a(Context context, boolean z) {
        this.f191a = context;
        kp.a(context, this, R.layout.property_color_item);
        this.d = (TextView) findViewById(R.id.tv_name);
        this.e = (TextView) findViewById(R.id.tv_value);
        this.f = findViewById(R.id.view_color);
        this.g = (ImageView) findViewById(R.id.img_left_icon);
        this.i = findViewById(R.id.property_item);
        this.j = findViewById(R.id.property_menu_item);
        if (z) {
            setOnClickListener(this);
            setSoundEffectsEnabled(true);
        }
    }

    public void setOrientationItem(int i2) {
        if (i2 == 0) {
            this.i.setVisibility(8);
            this.j.setVisibility(0);
            return;
        }
        this.i.setVisibility(0);
        this.j.setVisibility(8);
    }

    public void setKey(String str) {
        this.b = str;
        this.h = R.drawable.color_palette_48;
        int identifier = getResources().getIdentifier(str, "string", getContext().getPackageName());
        String label;
        if (identifier > 0) {
            label = kq.a().a(getResources(), identifier);
        } else {
            label = humanColorLabel(str);
        }
        this.d.setText(label);
        if (this.j.getVisibility() == 0) {
            ((ImageView) findViewById(R.id.img_icon)).setImageResource(this.h);
            TextView tv = (TextView) findViewById(R.id.tv_title);
            if (tv != null) tv.setText(label);
        } else {
            this.g.setImageResource(this.h);
        }
    }

    private static String humanColorLabel(String key) {
        if (key == null) return "Color";
        if ("property_background_tint".equals(key)) return "Background Tint";
        if ("property_stroke_color".equals(key)) return "Stroke Color";
        if ("property_chip_bg".equals(key)) return "Chip Background";
        if ("property_chip_stroke".equals(key)) return "Chip Stroke";
        if ("property_thumb_tint".equals(key)) return "Thumb Tint";
        if ("property_track_tint".equals(key)) return "Track Tint";
        if ("property_indicator_color".equals(key)) return "Indicator Color";
        if ("property_track_color".equals(key)) return "Track Color";
        if ("property_item_icon_tint".equals(key)) return "Item Icon Tint";
        if ("property_item_text_color".equals(key)) return "Item Text Color";
        if ("property_tab_indicator_color".equals(key)) return "Tab Indicator";
        if ("property_ripple_color".equals(key)) return "Ripple Color";
        if ("property_icon_tint".equals(key)) return "Icon Tint";
        if ("property_button_tint".equals(key)) return "Button Tint";
        if ("property_tab_selected_text_color".equals(key)) return "Selected Text Color";
        if ("property_halo_color".equals(key)) return "Halo Color";
        if ("property_box_stroke_color".equals(key)) return "Box Stroke Color";
        if ("property_hint_text_color".equals(key)) return "Hint Text Color";
        if ("property_title_text_color".equals(key)) return "Title Text Color";
        if ("property_subtitle_text_color".equals(key)) return "Subtitle Text Color";
        if ("property_navigation_icon_tint".equals(key)) return "Nav Icon Tint";
        String s = key.startsWith("property_") ? key.substring(9) : key;
        String[] parts = s.split("_");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            if (parts[i].length() == 0) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(Character.toUpperCase(parts[i].charAt(0)));
            if (parts[i].length() > 1) sb.append(parts[i].substring(1));
        }
        return sb.length() > 0 ? sb.toString() : "Color";
    }

    public String getKey() {
        return this.b;
    }

    public void setValue(int i2) {
        this.c = i2;
        if (i2 == 0) {
            this.e.setText("TRANSPARENT");
            this.f.setBackgroundColor(i2);
        } else if (i2 == 16777215) {
            this.e.setText("NONE");
            this.f.setBackgroundColor(i2);
        } else {
            this.e.setText(String.format("#%08X", new Object[]{Integer.valueOf(i2 & -1)}));
            this.f.setBackgroundColor(i2);
        }
    }

    public int getValue() {
        return this.c;
    }

    /**
     * Colour picker ke MATERIAL tab se chuna reference ("?attr/colorPrimary" / "@color/x").
     * null = plain hex colour chuna gaya.
     */
    public String ref = null;

    public String getRef() {
        return this.ref;
    }

    public void setRef(String value) {
        this.ref = (value == null || value.trim().length() == 0) ? null : value.trim();
        if (this.ref != null) {
            this.e.setText(this.ref);
        }
    }

    public void setOnPropertyValueChangeListener(gi giVar) {
        this.k = giVar;
    }

    public void onClick(View view) {
        if (!ki.a()) {
            a();
        }
    }

    private void a() {
        boolean z;
        boolean z2;
        View a2 = kp.a(this.f191a, R.layout.color_picker_reuse);
        a2.setAnimation(AnimationUtils.loadAnimation(this.f191a, R.anim.abc_fade_in));
        // == on a String only matches the same reference: the TRANSPARENT / NONE swatches were
        // therefore missing from the picker for most widgets.
        if ("property_background_color".equals(this.b)
                || "property_background_resource".equals(this.b)) {
            z2 = true;
            z = true;
        } else {
            z2 = false;
            z = false;
        }
        final hl hlVar = new hl(a2, (Activity) this.f191a, this.c, z2, z);
        hlVar.a((hl.b) new hl.b() {
            public void a(int i) {
                gk.this.setValue(i);
                // MATERIAL tab se aaya reference: hex ki jagah ?attr/colorPrimary bhejo,
                // tab hi XML me reference jayega.
                gk.this.ref = hlVar.r;
                if (gk.this.ref != null) {
                    gk.this.e.setText(gk.this.ref);
                }
                if (gk.this.k != null) {
                    gk.this.k.a(gk.this.b, gk.this.ref != null
                            ? (Object) gk.this.ref
                            : (Object) Integer.valueOf(gk.this.c));
                }
            }
        });
        hlVar.setAnimationStyle(R.anim.abc_fade_in);
        hlVar.showAtLocation(a2, 17, 0, 0);
    }
}
