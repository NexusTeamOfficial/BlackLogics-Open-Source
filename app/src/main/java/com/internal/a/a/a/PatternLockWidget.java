package com.nexusteam.internal;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.view.MotionEvent;
import android.view.View;

import com.nexusteam.internal.beans.ViewBean;

/**
 * Editor canvas widget for PatternLockView — SP ItemView pattern.
 * Draws 3x3 dot grid (real preview, not TextView). Java 7 compatible.
 */
public class PatternLockWidget extends View implements hq {

    private final Paint paint;
    private final Paint dotPaint;
    private final Paint ringPaint;
    private final Rect rect;
    private final float dip;
    private ViewBean viewBean;
    private boolean selected;
    private boolean fixed;
    private int dotCount = 3;

    public PatternLockWidget(Context context) {
        super(context);
        dip = kp.a(context, 1.0f);
        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(0x9599d5d0);
        dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        dotPaint.setColor(0xFF757575);
        ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        ringPaint.setStyle(Paint.Style.STROKE);
        ringPaint.setStrokeWidth(kp.a(context, 1.5f));
        ringPaint.setColor(0xFF9E9E9E);
        rect = new Rect();
        setDrawingCacheEnabled(true);
        setClickable(false);
        setFocusable(false);
        setMinimumWidth((int) (120 * dip));
        setMinimumHeight((int) (120 * dip));
        setSaveEnabled(false);
        setBackgroundColor(0x08FFFFFF);
    }

    @Override
    public ViewBean getBean() {
        return viewBean;
    }

    @Override
    public void setBean(ViewBean viewBean) {
        this.viewBean = viewBean;
        invalidate();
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
    public void setPadding(int left, int top, int right, int bottom) {
        super.setPadding((int) (left * dip), (int) (top * dip),
                (int) (right * dip), (int) (bottom * dip));
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        return false;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int w = getMeasuredWidth();
        int h = getMeasuredHeight();
        float pad = 16 * dip;
        float cellW = (w - pad * 2) / (float) (dotCount - 1);
        float cellH = (h - pad * 2) / (float) (dotCount - 1);
        float r = 5 * dip;
        float R = 12 * dip;

        for (int row = 0; row < dotCount; row++) {
            for (int col = 0; col < dotCount; col++) {
                float cx = pad + col * cellW;
                float cy = pad + row * cellH;
                canvas.drawCircle(cx, cy, R, ringPaint);
                canvas.drawCircle(cx, cy, r, dotPaint);
            }
        }

        if (selected) {
            rect.set(0, 0, w, h);
            canvas.drawRect(rect, paint);
        }
    }
}
