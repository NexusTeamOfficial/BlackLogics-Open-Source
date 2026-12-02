package com.nexusteam.internal;
import com.nexusteam.blacklogics.R;

import android.content.Context;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.nexusteam.blacklogics.R;

public class jr extends LinearLayout {

    private int f308a;
    private int b;
    protected ImageView c;
    protected TextView d;

    public enum a {
        eLayout,
        eWidget
    }

    public jr(Context context) {
        super(context);
        a(context);
    }

    public void a(Context context) {
        kp.a(context, this, R.layout.widget_layout);
        this.c = (ImageView) findViewById(R.id.img_widget);
        this.d = (TextView) findViewById(R.id.tv_widget);
        // v7: rows ~40% chhote — palette me ek screen par zyada widgets dikhte hain
        this.d.setTextSize(9.5f);
        this.d.setGravity(android.view.Gravity.CENTER_VERTICAL | android.view.Gravity.START);
        this.d.setPadding((int) kp.a(getContext(), 4.0f), 0, 0, 0);
        this.d.setMaxLines(2);
        this.d.setEllipsize(android.text.TextUtils.TruncateAt.END);
        // drawable (palette_tile_bg) ka padding hata kar row ko patla rakho
        setPadding((int) kp.a(getContext(), 2.0f), (int) kp.a(getContext(), 1.0f),
                (int) kp.a(getContext(), 2.0f), (int) kp.a(getContext(), 1.0f));
        setDrawingCacheEnabled(true);
    }

    public void setWidgetImage(int i) {
        this.f308a = i;
        this.c.setImageResource(i);
    }

    /** Palette icon drawn in code (button variants) instead of a PNG resource. */
    public void setWidgetImageDrawable(android.graphics.drawable.Drawable drawable) {
        if (drawable == null || this.c == null) return;
        this.f308a = 0;
        this.c.setImageDrawable(drawable);
        this.c.setImageTintList(null);
    }

    public int getWidgetImageResId() {
        return this.f308a;
    }

    public void setWidgetName(String str) {
        this.d.setText(str);
    }

    public String getWidgetName() {
        return this.d.getText().toString();
    }

    public void setWidgetType(a aVar) {
        setBackgroundResource(R.drawable.palette_tile_bg);
        this.b = aVar.ordinal();
    }

    public int getWidgetType() {
        return this.b;
    }
}
