package com.nexusteam.internal;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.widget.RatingBar;

import com.nexusteam.internal.beans.ViewBean;

/** Real RatingBar (type 22). */
public class RatingBarWidget extends RatingBar implements hq {

    public Paint f1;
    private ViewBean b;
    private boolean c;
    private boolean d;
    private float e;

    public RatingBarWidget(Context context) {
        super(context, null, android.R.attr.ratingBarStyleIndicator);
        a(context);
    }

    private void a(Context context) {
        this.e = kp.a(context, 1.0f);
        this.f1 = new Paint(1);
        this.f1.setColor(-1785080368);
        setDrawingCacheEnabled(true);
        setNumStars(5);
        setRating(3f);
        setStepSize(1f);
        setIsIndicator(true);
    }

    public ViewBean getBean() { return this.b; }
    public void setBean(ViewBean viewBean) { this.b = viewBean; }
    public void setSelection(boolean z) { this.c = z; invalidate(); }
    public boolean getSelection() { return this.c; }
    public void setFixed(boolean z) { this.d = z; }
    public boolean getFixed() { return this.d; }

    public void setPadding(int i, int i2, int i3, int i4) {
        super.setPadding((int) (i * this.e), (int) (i2 * this.e),
                (int) (i3 * this.e), (int) (i4 * this.e));
    }

    @Override
    protected void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
        if (this.c) {
            canvas.drawRect(new Rect(0, 0, getWidth(), getHeight()), this.f1);
        }
    }
}
