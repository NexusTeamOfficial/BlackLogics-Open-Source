package com.nexusteam.internal;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.DatePicker;
import com.nexusteam.internal.beans.ViewBean;

/** Editor canvas widget for DatePicker (type 27). Non-interactive on canvas. */
public class DatePickerWidget extends DatePicker implements hq {

    public Paint f1;
    private ViewBean b;
    private boolean c;
    private boolean d;
    private float e;

    public DatePickerWidget(Context context) {
        super(context);
        a(context);
    }

    public void a(Context context) {
        this.e = kp.a(context, 1.0f);
        this.f1 = new Paint(1);
        this.f1.setColor(-1785080368);
        setDrawingCacheEnabled(true);
        setWillNotDraw(false); 
        setClickable(false);
        setFocusable(false);
        setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);
        disableChildren(this);
    }

    private void disableChildren(ViewGroup group) {
        disableChildren(group, 0);
    }

    private void disableChildren(ViewGroup group, int depth) {
        if (group == null || depth > 20) return;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            child.setClickable(false);
            child.setFocusable(false);
            child.setEnabled(false);
            if (child instanceof ViewGroup) {
                disableChildren((ViewGroup) child, depth + 1);
            }
        }
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        return true;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        return false;
    }

    public ViewBean getBean() { return this.b; }
    public void setBean(ViewBean viewBean) { this.b = viewBean; }
    public void setSelection(boolean z) { this.c = z; invalidate(); }
    public boolean getSelection() { return this.c; }
    public void setFixed(boolean z) { this.d = z; }
    public boolean getFixed() { return this.d; }

    public void setPadding(int i, int i2, int i3, int i4) {
        super.setPadding((int) (((float) i) * this.e), (int) (((float) i2) * this.e),
                (int) (((float) i3) * this.e), (int) (((float) i4) * this.e));
    }

    public void onDraw(Canvas canvas) {
        if (this.c) {
            canvas.drawRect(new Rect(0, 0, getMeasuredWidth(), getMeasuredHeight()), this.f1);
        }
        super.onDraw(canvas);
    }
}
