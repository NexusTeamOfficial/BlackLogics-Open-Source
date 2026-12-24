package com.nexusteam.internal.editor.logic;
import com.nexusteam.blacklogics.R;

import com.nexusteam.internal.kp;
import com.nexusteam.internal.kq;
import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import com.google.android.material.color.MaterialColors;
import android.util.AttributeSet;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public class LogicTopMenu extends LinearLayout {

    private LinearLayout f1115a;
    private TextView b;
    private LinearLayout c;
    private TextView d;
    private LinearLayout e;
    private TextView f;
    private LinearLayout g;
    private TextView h;
    private boolean i;
    private boolean j;
    private boolean k;
    private boolean l;
    private ImageView m;
    private ImageView n;
    private ImageView o;
    private ImageView p;

    public LogicTopMenu(Context context) {
        super(context);
        a(context);
    }

    public LogicTopMenu(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        a(context);
    }

    private void a(Context context) {
        kp.a(context, this, R.layout.logic_editor_top_menu);
        this.f1115a = (LinearLayout) findViewById(R.id.layout_delete);
        this.b = (TextView) findViewById(R.id.tv_delete);
        this.c = (LinearLayout) findViewById(R.id.layout_copy);
        this.d = (TextView) findViewById(R.id.tv_copy);
        this.e = (LinearLayout) findViewById(R.id.layout_favorite);
        this.f = (TextView) findViewById(R.id.tv_favorite);
        this.g = (LinearLayout) findViewById(R.id.layout_detail);
        this.h = (TextView) findViewById(R.id.tv_detail);
        this.m = (ImageView) findViewById(R.id.iv_trash);
        this.n = (ImageView) findViewById(R.id.iv_copy);
        this.o = (ImageView) findViewById(R.id.iv_bookmark);
        this.p = (ImageView) findViewById(R.id.iv_detail);
        this.b.setText(kq.a().a(getContext(), R.string.common_word_delete));
        this.d.setText(kq.a().a(getContext(), R.string.common_word_copy));
        this.f.setText(kq.a().a(getContext(), R.string.common_word_collection));
        this.h.setText(kq.a().a(getContext(), R.string.common_word_detail));
        b(false);
        c(false);
        d(false);
        e(false);
    }

    public void a(boolean z) {
        if (z) {
            this.e.setVisibility(0);
            this.c.setVisibility(0);
            this.g.setVisibility(8);
            return;
        }
        this.e.setVisibility(8);
        this.c.setVisibility(8);
        this.g.setVisibility(0);
    }

    public boolean a(float f2, float f3) {
        if (this.f1115a.getVisibility() == 8) {
            return false;
        }
        int[] iArr = new int[2];
        this.f1115a.getLocationOnScreen(iArr);
        if (f2 <= ((float) iArr[0]) || f2 >= ((float) (iArr[0] + this.f1115a.getWidth())) || f3 <= ((float) iArr[1]) || f3 >= ((float) (iArr[1] + this.f1115a.getHeight()))) {
            return false;
        }
        return true;
    }

    public boolean b(float f2, float f3) {
        if (this.c.getVisibility() == 8) {
            return false;
        }
        int[] iArr = new int[2];
        this.c.getLocationOnScreen(iArr);
        if (f2 <= ((float) iArr[0]) || f2 >= ((float) (iArr[0] + this.c.getWidth())) || f3 <= ((float) iArr[1]) || f3 >= ((float) (iArr[1] + this.c.getHeight()))) {
            return false;
        }
        return true;
    }

    public boolean c(float f2, float f3) {
        if (this.e.getVisibility() == 8) {
            return false;
        }
        int[] iArr = new int[2];
        this.e.getLocationOnScreen(iArr);
        if (f2 <= ((float) iArr[0]) || f2 >= ((float) (iArr[0] + this.e.getWidth())) || f3 <= ((float) iArr[1]) || f3 >= ((float) (iArr[1] + this.e.getHeight()))) {
            return false;
        }
        return true;
    }

    public boolean d(float f2, float f3) {
        if (this.g.getVisibility() == 8) {
            return false;
        }
        int[] iArr = new int[2];
        this.g.getLocationOnScreen(iArr);
        if (f2 <= ((float) iArr[0]) || f2 >= ((float) (iArr[0] + this.g.getWidth())) || f3 <= ((float) iArr[1]) || f3 >= ((float) (iArr[1] + this.g.getHeight()))) {
            return false;
        }
        return true;
    }

    public void b(boolean z) {
        this.i = z;
        this.m.setImageResource(z ? R.drawable.ic_trashcan_white_48dp : R.drawable.icon_delete);
        style(this.f1115a, this.b, this.m, z, androidx.appcompat.R.attr.colorError, com.google.android.material.R.attr.colorOnError);
    }

    public void c(boolean z) {
        this.j = z;
        this.n.setImageResource(z ? R.drawable.copy_48_white : R.drawable.copy_48_gray);
        style(this.c, this.d, this.n, z, androidx.appcompat.R.attr.colorPrimary, com.google.android.material.R.attr.colorOnPrimary);
    }

    public void d(boolean z) {
        this.k = z;
        this.o.setImageResource(z ? R.drawable.bookmark_48_white : R.drawable.ic_bookmark_red_48dp);
        style(this.e, this.f, this.o, z, androidx.appcompat.R.attr.colorPrimary, com.google.android.material.R.attr.colorOnPrimary);
    }

    public void e(boolean z) {
        this.l = z;
        this.p.setImageResource(z ? R.drawable.block_96_white : R.drawable.block_flled_grey);
        style(this.g, this.h, this.p, z, androidx.appcompat.R.attr.colorPrimary, com.google.android.material.R.attr.colorOnPrimary);
    }

    private void style(View item, TextView label, ImageView icon, boolean active, int activeBg, int activeFg) {
        GradientDrawable pill = new GradientDrawable();
        pill.setCornerRadius(100 * getResources().getDisplayMetrics().density);
        pill.setColor(MaterialColors.getColor(item, active ? activeBg : com.google.android.material.R.attr.colorSurfaceContainerHighest));
        item.setBackground(pill);
        int fg = MaterialColors.getColor(item, active ? activeFg : com.google.android.material.R.attr.colorOnSurface);
        label.setTextColor(fg);
        icon.setColorFilter(fg);
    }

    public boolean a() {
        return this.i;
    }

    public boolean b() {
        return this.j;
    }

    public boolean c() {
        return this.k;
    }

    public boolean d() {
        return this.l;
    }
}
