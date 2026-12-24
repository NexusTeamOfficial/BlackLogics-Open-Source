package com.nexusteam.internal;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;

import androidx.constraintlayout.widget.ConstraintLayout;

import com.nexusteam.internal.beans.ViewBean;

/**
 * Design-time ConstraintLayout (type 43).
 * Same structure as Sketchware Pro ItemRelativeLayout / containers.
 * Java 7 compatible. Interfaces: hq + hr.
 */
public class ConstraintLayoutWidget extends ConstraintLayout implements hq, hr {

    private ViewBean viewBean;
    private boolean selected;
    private boolean fixed;
    private Paint paint;
    private Rect rect;

    public ConstraintLayoutWidget(Context context) {
        super(context);
        initialize(context);
    }

    public ConstraintLayoutWidget(Context context, AttributeSet attrs) {
        super(context, attrs);
        initialize(context);
    }

    private void initialize(Context context) {
        setDrawingCacheEnabled(true);
        setMinimumWidth((int) kp.a(context, 32.0f));
        setMinimumHeight((int) kp.a(context, 32.0f));
        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStrokeWidth(kp.a(context, 2.0f));
        rect = new Rect();
    }

    @Override
    public ConstraintLayout.LayoutParams generateLayoutParams(AttributeSet attrs) {
        return new ConstraintLayout.LayoutParams(getContext(), attrs);
    }

    @Override
    protected ConstraintLayout.LayoutParams generateDefaultLayoutParams() {
        return new ConstraintLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    @Override
    protected ViewGroup.LayoutParams generateLayoutParams(ViewGroup.LayoutParams p) {
        if (p instanceof ConstraintLayout.LayoutParams) {
            return new ConstraintLayout.LayoutParams((ConstraintLayout.LayoutParams) p);
        }
        if (p instanceof ViewGroup.MarginLayoutParams) {
            return new ConstraintLayout.LayoutParams((ViewGroup.MarginLayoutParams) p);
        }
        return new ConstraintLayout.LayoutParams(p);
    }

    @Override
    protected boolean checkLayoutParams(ViewGroup.LayoutParams p) {
        return p instanceof ConstraintLayout.LayoutParams;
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

    public void a() {
        ViewContainers.reindex(this);
    }

    @Override
    public void setChildScrollEnabled(boolean enabled) {
        ViewContainers.setChildScrollEnabled(this, enabled);
    }

    @Override
    public void addView(View child, int index) {
        ViewContainers.fixParams(this, child);
        super.addView(child, ViewContainers.resolveInsertIndex(this, index));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (!fixed) {
            if (selected) {
                paint.setColor(0x9599d5d0);
                rect.set(0, 0, getMeasuredWidth(), getMeasuredHeight());
                canvas.drawRect(rect, paint);
            }
            paint.setColor(0x60000000);
            int w = getMeasuredWidth();
            int h = getMeasuredHeight();
            canvas.drawLine(0f, 0f, (float) w, 0f, paint);
            canvas.drawLine(0f, 0f, 0f, (float) h, paint);
            canvas.drawLine((float) w, 0f, (float) w, (float) h, paint);
            canvas.drawLine(0f, (float) h, (float) w, (float) h, paint);
        }
        super.onDraw(canvas);
    }

    @Override
    public void setPadding(int left, int top, int right, int bottom) {
        super.setPadding(
                (int) kp.a(getContext(), (float) left),
                (int) kp.a(getContext(), (float) top),
                (int) kp.a(getContext(), (float) right),
                (int) kp.a(getContext(), (float) bottom));
    }
}
