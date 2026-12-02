package com.nexusteam.internal;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import com.nexusteam.internal.beans.ViewBean;

/**
 * Design-time stand-in for androidx.swiperefreshlayout.widget.SwipeRefreshLayout.
 * Uses FrameLayout (same idea as Linear/Frame editor containers) — no label, plain border.
 * XML export still emits real SwipeRefreshLayout via ViewBeanXmlRegistry type 59.
 */
public class SwipeRefreshWidget extends FrameLayout implements hq, hr {

    private ViewBean bean;
    private boolean selected;
    private boolean fixed;
    private final Paint paint;
    private final Rect rect = new Rect();
    private final float dip;

    public SwipeRefreshWidget(Context context) {
        super(context);
        dip = kp.a(context, 1.0f);
        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStrokeWidth(kp.a(context, 2.0f));
        setClickable(false);
        setFocusable(false);
        setWillNotDraw(false);
        setMinimumWidth((int) (32 * dip));
        setMinimumHeight((int) (32 * dip));
    }

    public SwipeRefreshWidget(Context context, AttributeSet attrs) {
        this(context);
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
    public void a() {
        ViewContainers.reindex(this);
    }

    @Override
    public void setChildScrollEnabled(boolean enabled) {
        ViewContainers.setChildScrollEnabled(this, enabled);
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
    public void addView(View child, int index) {
        try {
            ViewContainers.fixParams(this, child);
            super.addView(child, ViewContainers.resolveInsertIndex(this, index));
        } catch (Throwable t) {
            try {
                super.addView(child);
            } catch (Throwable ignore) {}
        }
    }

    // Design-time container: children must receive touches (see MaterialCardWidget).
    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        return false;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        return false;
    }

    /** Same style as LinearLayout / FrameLayout editor widgets — selection fill + solid border. */
    @Override
    protected void onDraw(Canvas canvas) {
        if (!fixed) {
            if (selected) {
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(0x9599d5d0);
                rect.set(0, 0, getMeasuredWidth(), getMeasuredHeight());
                canvas.drawRect(rect, paint);
            }
            paint.setStyle(Paint.Style.STROKE);
            // scroll type container: same red border the ScrollView preview uses
            paint.setColor(0xAAD50000);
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
