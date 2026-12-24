package com.nexusteam.internal;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.view.Gravity;
import android.widget.CheckedTextView;

import com.nexusteam.internal.beans.ViewBean;

/**
 * Real CheckedTextView on the design canvas (type 111).
 * Java 7 compatible.
 */
public class CheckedTextViewWidget extends CheckedTextView implements hq {

    private Paint selectionPaint;
    private ViewBean bean;
    private boolean selected;
    private boolean fixed;
    private float dip;

    public CheckedTextViewWidget(Context context) {
        super(context);
        a(context);
    }

    public void a(Context context) {
        this.dip = kp.a(context, 1.0f);
        this.selectionPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        this.selectionPaint.setColor(0x9599d5d0);
        setDrawingCacheEnabled(true);
        setWillNotDraw(false); 
        setSaveEnabled(false); // Prevent ClassCastException on hierarchy state restore
        setMinimumWidth((int) (32 * this.dip));
        setMinimumHeight((int) (24 * this.dip));
        setText("CheckedTextView");
        setTextSize(14f);
        setGravity(Gravity.CENTER_VERTICAL);
        setPadding((int) (12 * dip), (int) (8 * dip), (int) (12 * dip), (int) (8 * dip));
        setCheckMarkDrawable(android.R.drawable.checkbox_on_background);
        setChecked(true);
        setClickable(false);
        setFocusable(false);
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
