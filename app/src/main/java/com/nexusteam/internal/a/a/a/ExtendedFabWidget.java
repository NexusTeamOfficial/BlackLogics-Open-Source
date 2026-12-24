package com.nexusteam.internal;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Paint;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.nexusteam.internal.beans.ViewBean;

/**
 * Real editor canvas widget for ExtendedFloatingActionButton.
 * Default text "Extended FAB", icon android.R.drawable.ic_input_add.
 * No setBackgroundColor / setGravity — Material manages look.
 * Java 7 compatible. Selection overlay AFTER super.onDraw.
 */
public class ExtendedFabWidget extends ExtendedFloatingActionButton implements hq {

    private ViewBean viewBean;
    private boolean selected;
    private boolean fixed;
    private Paint paint;
    private float dip;

    public ExtendedFabWidget(Context context) {
        super(context);
        initialize(context);
    }

    private void initialize(Context context) {
        dip = kp.a(context, 1.0f);
        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(0x9599d5d0);
        setDrawingCacheEnabled(true);
        setText("Extended FAB");
        setMinimumHeight((int) (48 * dip));
        try {
            setIconResource(android.R.drawable.ic_input_add);
        } catch (Exception ignored) {
        }
    }

    public void setIconTintColor(int color) {
        setIconTint(ColorStateList.valueOf(color));
    }

    public void setBackgroundTintColor(int color) {
        setBackgroundTintList(ColorStateList.valueOf(color));
    }

    public void setRippleColorValue(int color) {
        setRippleColor(ColorStateList.valueOf(color));
    }

    public void setStrokeColorValue(int color) {
        setStrokeColor(ColorStateList.valueOf(color));
    }

    public void setStrokeWidthDp(float dp) {
        setStrokeWidth((int) (dp * dip));
    }

    public void setCornerRadiusDp(float dp) {
        try {
            setCornerRadius((int) (dp * dip));
        } catch (Throwable t) {
            // older Material may lack setCornerRadius
        }
    }

    public void setIconFromRes(int resId) {
        if (resId != 0) {
            setIconResource(resId);
        }
    }

    @Override
    public ViewBean getBean() {
        return viewBean;
    }

    @Override
    public void setBean(ViewBean viewBean) {
        this.viewBean = viewBean;
    }

    @Override
    public boolean getFixed() {
        return fixed;
    }

    public void setFixed(boolean fixed) {
        this.fixed = fixed;
    }

    public boolean getSelection() {
        return selected;
    }

    @Override
    public void setSelection(boolean selected) {
        this.selected = selected;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (selected) {
            canvas.drawRect(0, 0, getMeasuredWidth(), getMeasuredHeight(), paint);
        }
    }

    @Override
    public void setPadding(int left, int top, int right, int bottom) {
        super.setPadding((int) (left * dip), (int) (top * dip),
                (int) (right * dip), (int) (bottom * dip));
    }
}
