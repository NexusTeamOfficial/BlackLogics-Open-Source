package com.nexusteam.internal;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.Gravity;
import android.view.MotionEvent;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.VideoView;

import com.nexusteam.internal.beans.ViewBean;

/**
 * Real VideoView with play-icon overlay for editor visibility.
 * VideoView alone is black/empty without a URI — overlay keeps it useful on canvas.
 * Java 7.
 */
public class VideoViewWidget extends FrameLayout implements hq {

    private ViewBean bean;
    private boolean selected;
    private boolean fixed;
    private final Paint selectionPaint;
    private final Paint iconPaint;
    private final float dip;
    private final VideoView video;

    public VideoViewWidget(Context context) {
        super(context);
        dip = kp.a(context, 1.0f);
        selectionPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        selectionPaint.setColor(0x9599d5d0);
        iconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        iconPaint.setColor(0xCCFFFFFF);
        iconPaint.setStyle(Paint.Style.FILL);
        setWillNotDraw(false);
        setClickable(false);
        setFocusable(false);
        setBackgroundColor(0xFF212121);
        setMinimumWidth((int) (120 * dip));
        setMinimumHeight((int) (80 * dip));

        video = new VideoView(context);
        video.setClickable(false);
        video.setFocusable(false);
        addView(video, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));

        TextView label = new TextView(context);
        label.setText("VideoView");
        label.setTextColor(0xFFFFFFFF);
        label.setTextSize(12f);
        label.setGravity(Gravity.CENTER);
        label.setClickable(false);
        label.setFocusable(false);
        addView(label, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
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
        // play triangle
        int w = getWidth();
        int h = getHeight();
        if (w > 0 && h > 0) {
            float cx = w / 2f;
            float cy = h / 2f;
            float s = Math.min(w, h) * 0.15f;
            android.graphics.Path path = new android.graphics.Path();
            path.moveTo(cx - s * 0.5f, cy - s);
            path.lineTo(cx - s * 0.5f, cy + s);
            path.lineTo(cx + s, cy);
            path.close();
            canvas.drawPath(path, iconPaint);
        }
        if (selected) canvas.drawRect(0, 0, w, h, selectionPaint);
    }
}
