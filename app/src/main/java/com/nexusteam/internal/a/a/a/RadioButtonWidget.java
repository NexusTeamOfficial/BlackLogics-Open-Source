package com.nexusteam.internal;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import androidx.appcompat.widget.AppCompatRadioButton;
import com.nexusteam.internal.beans.ViewBean;

/**
 * Editor canvas widget for ViewBean type 19 (RadioButton).
 * Pattern: selection paint + bean + selected/fixed flags + dp-scaled padding (see ih / SliderWidget).
 */
public class RadioButtonWidget extends AppCompatRadioButton implements hq {

    public Paint f1;
    private ViewBean b;
    private boolean c;
    private boolean d;
    private float e;

    public RadioButtonWidget(Context context) {
        super(context);
        a(context);
    }

    public void a(Context context) {
        this.e = kp.a(context, 1.0f);
        this.f1 = new Paint(1);
        this.f1.setColor(-1785080368);
        setDrawingCacheEnabled(true);
        setSaveEnabled(false); // Prevent ClassCastException on hierarchy state restore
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
        super.setPadding((int) (((float) i) * this.e), (int) (((float) i2) * this.e),
                (int) (((float) i3) * this.e), (int) (((float) i4) * this.e));
    }

    public void onDraw(Canvas canvas) {
        if (this.c) {
            canvas.drawRect(new Rect(0, 0, getMeasuredWidth(), getMeasuredHeight()), this.f1);
        }
        super.onDraw(canvas);
    }
}
