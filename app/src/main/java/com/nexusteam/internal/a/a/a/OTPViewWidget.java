package com.nexusteam.internal;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.nexusteam.internal.beans.ViewBean;

/**
 * OTP / PinView (type 70). Tries com.chaos.view.PinView if present,
 * else 4 professional digit boxes. Java 7.
 * Install: implementation 'io.github.chaosleung:pinview:1.4.4'
 */
public class OTPViewWidget extends FrameLayout implements hq {

    private ViewBean bean;
    private boolean selected;
    private boolean fixed;
    private final Paint selectionPaint;
    private final float dip;

    public OTPViewWidget(Context context) {
        super(context);
        dip = kp.a(context, 1.0f);
        selectionPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        selectionPaint.setColor(0x9599d5d0);
        setWillNotDraw(false);
        setClickable(false);
        setFocusable(false);
        setMinimumWidth((int) (160 * dip));
        setMinimumHeight((int) (48 * dip));

        View pin = tryCreatePinView(context);
        if (pin != null) {
            pin.setClickable(false);
            pin.setFocusable(false);
            addView(pin, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    Gravity.CENTER));
        } else {
            addView(createFallbackBoxes(context), new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    Gravity.CENTER));
        }
    }

    private static View tryCreatePinView(Context context) {
        try {
            Class<?> cls = Class.forName("com.chaos.view.PinView");
            Object instance = cls.getConstructor(Context.class).newInstance(context);
            if (instance instanceof View) {
                try {
                    cls.getMethod("setItemCount", int.class).invoke(instance, Integer.valueOf(4));
                } catch (Throwable ignored) {}
                return (View) instance;
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private View createFallbackBoxes(Context context) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER);
        Paint boxPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        boxPaint.setStyle(Paint.Style.STROKE);
        boxPaint.setStrokeWidth(Math.max(1f, dip));
        boxPaint.setColor(0xFF6200EE);
        for (int i = 0; i < 4; i++) {
            TextView box = new TextView(context);
            box.setText(i == 0 ? "•" : "");
            box.setGravity(Gravity.CENTER);
            box.setTextSize(18f);
            box.setTextColor(0xFF212121);
            box.setBackgroundColor(0x11000000);
            int size = (int) (40 * dip);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
            lp.setMargins((int) (4 * dip), 0, (int) (4 * dip), 0);
            row.addView(box, lp);
        }
        return row;
    }

    @Override public ViewBean getBean() { return bean; }
    @Override public void setBean(ViewBean viewBean) { this.bean = viewBean; invalidate(); }
    @Override public void setSelection(boolean z) { selected = z; invalidate(); }
    public boolean getSelection() { return selected; }
    public void setFixed(boolean z) { fixed = z; }
    @Override public boolean getFixed() { return fixed; }
    @Override public boolean onInterceptTouchEvent(MotionEvent ev) { return true; }
    @Override public boolean onTouchEvent(MotionEvent event) { return false; }

    @Override
    protected void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
        if (selected) canvas.drawRect(0, 0, getWidth(), getHeight(), selectionPaint);
    }
}
