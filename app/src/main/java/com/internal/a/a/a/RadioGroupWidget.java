package com.nexusteam.internal;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.view.MotionEvent;
import android.widget.RadioGroup;

import com.nexusteam.internal.beans.ViewBean;

/** Real RadioGroup container — same border style as FrameLayoutWidget/RelativeLayoutWidget. Java 7. */
public class RadioGroupWidget extends RadioGroup implements hq, hr {

    private ViewBean bean;
    private boolean selected;
    private boolean fixed;
    private Paint paint;
    private Rect rect;

    public RadioGroupWidget(Context context) {
        super(context);
        setOrientation(RadioGroup.VERTICAL);
        setClickable(false);
        setFocusable(false);
        setDrawingCacheEnabled(true);
        setWillNotDraw(false);
        setMinimumWidth((int) kp.a(context, 48.0f));
        setMinimumHeight((int) kp.a(context, 48.0f));
        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStrokeWidth(kp.a(context, 2.0f));
        rect = new Rect();
    }

    @Override public ViewBean getBean() { return bean; }
    @Override public void setBean(ViewBean viewBean) { this.bean = viewBean; }

    @Override
    public void setSelection(boolean z) {
        this.selected = z;
        invalidate();
    }
    public boolean getSelection() { return selected; }

    public void setFixed(boolean z) { this.fixed = z; }
    @Override public boolean getFixed() { return fixed; }

    @Override public void a() { ViewContainers.reindex(this); }
    @Override public void setChildScrollEnabled(boolean enabled) {
        ViewContainers.setChildScrollEnabled(this, enabled);
    }
    // Design-time container: children must receive touches (see MaterialCardWidget).
    @Override public boolean onInterceptTouchEvent(MotionEvent ev) { return false; }
    @Override public boolean onTouchEvent(MotionEvent event) { return false; }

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