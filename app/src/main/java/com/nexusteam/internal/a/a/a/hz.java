package com.nexusteam.internal;
import com.nexusteam.blacklogics.R;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import androidx.appcompat.widget.AppCompatImageView;
import com.nexusteam.internal.beans.ViewBean;

public class hz extends AppCompatImageView implements hq {

    public Paint f286a;
    private ViewBean b;
    private boolean c;
    private boolean d;
    private float e;

    public hz(Context context) {
        super(context);
        a(context);
    }

    public void a(Context context) {
        this.e = kp.a(context, 1.0f);
        this.f286a = new Paint(1);
        this.f286a.setColor(-1785080368);
        setDrawingCacheEnabled(true);
        // design-time placeholder so an empty ImageView is visible
        try {
            setImageResource(android.R.drawable.ic_menu_gallery);
            setMinimumWidth((int) kp.a(context, 48.0f));
            setMinimumHeight((int) kp.a(context, 48.0f));
        } catch (Throwable ignore) {
        }
    }

    public ViewBean getBean() {
        return this.b;
    }

    public void setBean(ViewBean viewBean) {
        this.b = viewBean;
    }

    public void setSelection(boolean z) {
        this.c = z;
        invalidate();
    }

    public boolean getSelection() {
        return this.c;
    }

    public void setFixed(boolean z) {
        this.d = z;
    }

    public boolean getFixed() {
        return this.d;
    }

    public void setPadding(int i, int i2, int i3, int i4) {
        super.setPadding((int) (((float) i) * this.e), (int) (((float) i2) * this.e), (int) (((float) i3) * this.e), (int) (((float) i4) * this.e));
    }

    public void onDraw(Canvas canvas) {
        if (this.c) {
            canvas.drawRect(new Rect(0, 0, getMeasuredWidth(), getMeasuredHeight()), this.f286a);
        }
        super.onDraw(canvas);
    }
}
