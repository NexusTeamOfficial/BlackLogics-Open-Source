package com.nexusteam.internal;

import android.content.Context;
import android.graphics.Typeface;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.android.material.color.MaterialColors;
import com.nexusteam.blacklogics.R;

/**
 * Row of the widget-id spinner. Colors come from the Material 3 theme now
 * (the old hard-coded greys/pastels were unreadable on dark surfaces).
 */
public class er extends LinearLayout {

    public ImageView f123a;
    public TextView b;
    public ImageView c;
    Context d;
    boolean e;

    public void setTextSize(int i) {
    }

    public er(Context context) {
        super(context);
        a(context);
    }

    private void a(Context context) {
        this.d = context;
        kp.a(context, this, R.layout.var_id_spinner_item);
        this.f123a = (ImageView) findViewById(R.id.icon);
        this.b = (TextView) findViewById(R.id.name);
        this.c = (ImageView) findViewById(R.id.imgv_selected);
    }

    public void setDropDown(boolean z) {
        this.e = z;
    }

    public void a(int i, String str, boolean z) {
        if (z) {
            this.c.setVisibility(0);
        } else {
            this.c.setVisibility(8);
        }
        int normal = MaterialColors.getColor(this.d, com.google.android.material.R.attr.colorOnSurface, 0xFF1C1B1F);
        int special = MaterialColors.getColor(this.d, com.google.android.material.R.attr.colorTertiary, 0xFF7D5260);
        if (str.charAt(0) == '_') {
            // system views (_fab, _toolbar, ...): italic + tertiary
            this.b.setText(str.substring(1));
            a(false, special, special);
        } else {
            this.b.setText(str);
            a(true, normal, normal);
        }
        this.f123a.setImageResource(i);
    }

    public void a(boolean z, int i, int i2) {
        if (z) {
            TextView textView = this.b;
            if (!this.e) {
                i = i2;
            }
            textView.setTextColor(i);
            this.b.setTypeface((Typeface) null, 0);
            return;
        }
        TextView textView2 = this.b;
        if (!this.e) {
            i = i2;
        }
        textView2.setTextColor(i);
        this.b.setTypeface((Typeface) null, 3);
    }
}
