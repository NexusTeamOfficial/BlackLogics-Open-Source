package com.nexusteam.internal;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import com.nexusteam.internal.beans.ViewBean;

/**
 * Design-time FrameLayout — same structure as Sketchware Pro ItemFrameLayout / hy.
 * Java 7 compatible. Interfaces: hq + hr.
 */
public class FrameLayoutWidget extends FrameLayout implements hq, hr {

    private ViewBean viewBean;
    private boolean selected;
    private boolean fixed;
    private Paint paint;
    private Rect rect;

    public FrameLayoutWidget(Context context) {
        super(context);
        initialize(context);
    }

    public FrameLayoutWidget(Context context, AttributeSet attrs) {
        super(context, attrs);
        initialize(context);
    }

    private void initialize(Context context) {
        setDrawingCacheEnabled(true);
        setWillNotDraw(false); 
        setMinimumWidth((int) kp.a(context, 32.0f));
        setMinimumHeight((int) kp.a(context, 32.0f));
        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStrokeWidth(kp.a(context, 2.0f));
        rect = new Rect();
    }

    @Override
    public FrameLayout.LayoutParams generateLayoutParams(AttributeSet attrs) {
        return new FrameLayout.LayoutParams(getContext(), attrs);
    }

    @Override
    protected FrameLayout.LayoutParams generateDefaultLayoutParams() {
        return new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT);
    }

    @Override
    protected ViewGroup.LayoutParams generateLayoutParams(ViewGroup.LayoutParams p) {
        if (p instanceof FrameLayout.LayoutParams) {
            return new FrameLayout.LayoutParams((FrameLayout.LayoutParams) p);
        }
        if (p instanceof ViewGroup.MarginLayoutParams) {
            return new FrameLayout.LayoutParams((ViewGroup.MarginLayoutParams) p);
        }
        return new FrameLayout.LayoutParams(p);
    }

    @Override
    protected boolean checkLayoutParams(ViewGroup.LayoutParams p) {
        return p instanceof FrameLayout.LayoutParams;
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
