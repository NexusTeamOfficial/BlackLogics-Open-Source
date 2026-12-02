package com.nexusteam.internal;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.MotionEvent;

import com.nexusteam.internal.beans.ViewBean;

import de.hdodenhof.circleimageview.CircleImageView;

/**
 * Real de.hdodenhof.circleimageview.CircleImageView (types 47/48).
 * Project already has the dependency. Java 7 compatible.
 */
public class CircleImageViewWidget extends CircleImageView implements hq {

    private ViewBean bean;
    private boolean selected;
    private boolean fixed;
    private final Paint selectionPaint;
    private final float dip;

    public CircleImageViewWidget(Context context) {
        super(context);
        dip = kp.a(context, 1.0f);
        selectionPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        selectionPaint.setColor(0x9599d5d0);
        setClickable(false);
        setFocusable(false);
        setScaleType(ScaleType.CENTER_CROP);
        setMinimumWidth((int) (48 * dip));
        setMinimumHeight((int) (48 * dip));
        try {
            setImageResource(android.R.drawable.sym_def_app_icon);
        } catch (Throwable ignored) {}
        try {
            setBorderWidth((int) (2 * dip));
            setBorderColor(0xFFE0E0E0);
        setSaveEnabled(false);
        } catch (Throwable ignored) {}
    }

    @Override
    public ViewBean getBean() {
        return bean;
    }

    @Override
    public void setBean(ViewBean viewBean) {
        this.bean = viewBean;
        invalidate();
    }

    @Override
    public void setSelection(boolean z) {
        selected = z;
        invalidate();
    }

    public boolean getSelection() {
        return selected;
    }

    public void setFixed(boolean z) {
        fixed = z;
    }

    @Override
    public boolean getFixed() {
        return fixed;
    }

    @Override
    public void setPadding(int l, int t, int r, int b) {
        super.setPadding((int) (l * dip), (int) (t * dip), (int) (r * dip), (int) (b * dip));
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        return false;
    }

    @Override
    protected void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
        if (selected) {
            canvas.drawRect(0, 0, getWidth(), getHeight(), selectionPaint);
        }
    }
}
