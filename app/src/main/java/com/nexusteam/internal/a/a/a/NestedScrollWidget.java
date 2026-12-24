package com.nexusteam.internal;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.MotionEvent;

import androidx.core.widget.NestedScrollView;
import com.nexusteam.internal.beans.ViewBean;

/** Real NestedScrollView container. Java 7. */
public class NestedScrollWidget extends NestedScrollView implements hq, hr {

    private ViewBean bean;
    private boolean selected;
    private boolean fixed;
    private final Paint selectionPaint;
    private final float dip;

    public NestedScrollWidget(Context context) {
        super(context);
        dip = kp.a(context, 1.0f);
        selectionPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        selectionPaint.setColor(0x9599d5d0);
        setClickable(false);
        setFocusable(false);
        setFillViewport(true);
        setMinimumWidth((int) (32 * dip));
        setMinimumHeight((int) (32 * dip));
    }

    @Override public ViewBean getBean() { return bean; }
    @Override public void setBean(ViewBean viewBean) { this.bean = viewBean; }
    @Override public void setSelection(boolean z) { selected = z; invalidate(); }
    public boolean getSelection() { return selected; }
    public void setFixed(boolean z) { fixed = z; }
    @Override public boolean getFixed() { return fixed; }
    @Override public void a() { ViewContainers.reindex(this); }
    @Override public void setChildScrollEnabled(boolean enabled) {
        ViewContainers.setChildScrollEnabled(this, enabled);
    }
    // Design-time container: children must receive touches, otherwise nothing inside
    // a NestedScrollView can be selected / dragged / edited.
    @Override public boolean onInterceptTouchEvent(MotionEvent ev) { return false; }
    @Override public boolean onTouchEvent(MotionEvent event) { return false; }

    @Override
    protected void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
        if (selected) canvas.drawRect(0, 0, getWidth(), getHeight(), selectionPaint);
    }
}
