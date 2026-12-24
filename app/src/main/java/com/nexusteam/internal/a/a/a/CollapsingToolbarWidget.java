package com.nexusteam.internal;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.view.MotionEvent;

import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.nexusteam.internal.beans.ViewBean;

/** Real CollapsingToolbarLayout — empty container (drop target), Frame-style border. Java 7. */
public class CollapsingToolbarWidget extends CollapsingToolbarLayout implements hq, hr {

    private ViewBean bean;
    private boolean selected;
    private boolean fixed;
    private Paint paint;
    private Rect rect;

    public CollapsingToolbarWidget(Context context) {
        super(context);
        // NO title, NO scrim, NO toolbar behaviour — behave like a plain FrameLayout container
        setClickable(false);
        setFocusable(false);
        setDrawingCacheEnabled(true);
        setWillNotDraw(false);
        setMinimumWidth((int) kp.a(context, 120.0f));
        setMinimumHeight((int) kp.a(context, 120.0f));
        setSaveEnabled(false);
        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStrokeWidth(kp.a(context, 2.0f));
        rect = new Rect();
    }

    @Override public ViewBean getBean() { return bean; }
    @Override
    public void setBean(ViewBean viewBean) {
        this.bean = viewBean;
        // no setTitle() — children only
        invalidate();
    }
    @Override public void setSelection(boolean z) { selected = z; invalidate(); }
    public boolean getSelection() { return selected; }
    public void setFixed(boolean z) { fixed = z; }
    @Override public boolean getFixed() { return fixed; }
    @Override public void a() { ViewContainers.reindex(this); }
    @Override public void setChildScrollEnabled(boolean enabled) {
        ViewContainers.setChildScrollEnabled(this, enabled);
    }

    // ⚠️ NO onInterceptTouchEvent / onTouchEvent override — let children receive touches.
    // (Same reason MaterialCardWidget works: it does not swallow touches.)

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
}