package com.nexusteam.internal;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.view.Gravity;
import android.widget.Chronometer;

import com.nexusteam.internal.beans.ViewBean;

/**
 * Real Chronometer on design canvas (type 106).
 * Does not start ticking in editor — static preview text.
 * Java 7 compatible.
 */
public class ChronometerWidget extends Chronometer implements hq {

    private Paint selectionPaint;
    private ViewBean bean;
    private boolean selected;
    private boolean fixed;
    private float dip;

    public ChronometerWidget(Context context) {
        super(context);
        a(context);
    }

    public void a(Context context) {
        this.dip = kp.a(context, 1.0f);
        this.selectionPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        this.selectionPaint.setColor(0x9599d5d0);
        setDrawingCacheEnabled(true);
        setMinimumWidth((int) (48 * this.dip));
        setMinimumHeight((int) (24 * this.dip));
        setText("00:00");
        setTextSize(16f);
        setGravity(Gravity.CENTER);
        setClickable(false);
        setFocusable(false);
        // do not start() in editor
    }

    @Override
    public ViewBean getBean() {
        return this.bean;
    }

    @Override
    public void setBean(ViewBean viewBean) {
        this.bean = viewBean;
        if (viewBean != null && viewBean.text != null) {
            if (viewBean.text.text != null && viewBean.text.text.length() > 0
                    && !viewBean.text.text.startsWith("@")) {
                setText(viewBean.text.text);
            }
            if (viewBean.text.textSize > 0) {
                setTextSize(viewBean.text.textSize);
            }
        }
        invalidate();
    }

    @Override
    public void setSelection(boolean z) {
        this.selected = z;
        invalidate();
    }

    public boolean getSelection() {
        return this.selected;
    }

    public void setFixed(boolean z) {
        this.fixed = z;
    }

    @Override
    public boolean getFixed() {
        return this.fixed;
    }

    @Override
    public void setPadding(int i, int i2, int i3, int i4) {
        super.setPadding((int) (i * this.dip), (int) (i2 * this.dip),
                (int) (i3 * this.dip), (int) (i4 * this.dip));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (this.selected) {
            canvas.drawRect(new Rect(0, 0, getMeasuredWidth(), getMeasuredHeight()),
                    this.selectionPaint);
        }
    }
}
