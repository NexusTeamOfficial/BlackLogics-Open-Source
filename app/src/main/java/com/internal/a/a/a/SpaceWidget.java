package com.nexusteam.internal;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.View;

import com.nexusteam.internal.beans.ViewBean;

/**
 * Editor Space widget.
 * android.widget.Space is final — cannot subclass.
 * Uses plain View with light dashed guide in editor only.
 * XML still emits {@code <Space>} via convert/type mapping.
 * Java 7 compatible.
 */
public class SpaceWidget extends View implements hq {

    private ViewBean bean;
    private boolean selected;
    private boolean fixed;
    private final Paint selectionPaint;
    private final Paint guidePaint;
    private final float dip;

    public SpaceWidget(Context context) {
        super(context);
        dip = kp.a(context, 1.0f);
        selectionPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        selectionPaint.setColor(0x9599d5d0);
        guidePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        guidePaint.setStyle(Paint.Style.STROKE);
        guidePaint.setStrokeWidth(Math.max(1f, dip * 0.5f));
        guidePaint.setColor(0x66888888);
        setWillNotDraw(false);
        setClickable(false);
        setFocusable(false);
        setMinimumWidth((int) (16 * dip));
        setMinimumHeight((int) (16 * dip));
    }

    @Override
    public ViewBean getBean() {
        return bean;
    }

    @Override
    public void setBean(ViewBean viewBean) {
        this.bean = viewBean;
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
    public boolean onTouchEvent(MotionEvent event) {
        return false;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int w = getWidth();
        int h = getHeight();
        if (w > 0 && h > 0) {
            canvas.drawRect(1, 1, w - 1, h - 1, guidePaint);
        }
        if (selected) {
            canvas.drawRect(0, 0, w, h, selectionPaint);
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int minW = Math.max(getSuggestedMinimumWidth(), (int) (16 * dip));
        int minH = Math.max(getSuggestedMinimumHeight(), (int) (16 * dip));
        int w = resolve(widthMeasureSpec, minW);
        int h = resolve(heightMeasureSpec, minH);
        setMeasuredDimension(w, h);
    }

    private static int resolve(int spec, int intrinsic) {
        int mode = MeasureSpec.getMode(spec);
        int size = MeasureSpec.getSize(spec);
        if (mode == MeasureSpec.EXACTLY) {
            return size > 0 ? size : intrinsic;
        }
        if (mode == MeasureSpec.AT_MOST) {
            if (size <= 0) return intrinsic;
            return Math.min(Math.max(intrinsic, 1), size);
        }
        return intrinsic;
    }
}
