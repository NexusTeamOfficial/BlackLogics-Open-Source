package com.nexusteam.internal;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;

import com.nexusteam.internal.beans.ViewBean;

/**
 * Editor canvas widget for YouTubePlayerView — SP ItemView pattern.
 * Player chrome preview. Java 7 compatible.
 */
public class YoutubePlayerWidget extends View implements hq {

    private final Paint paint;
    private final Paint bgPaint;
    private final Paint redPaint;
    private final Paint whitePaint;
    private final Rect rect;
    private final RectF round = new RectF();
    private final Path path = new Path();
    private final float dip;
    private ViewBean viewBean;
    private boolean selected;
    private boolean fixed;

    public YoutubePlayerWidget(Context context) {
        super(context);
        dip = kp.a(context, 1.0f);
        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(0x9599d5d0);
        bgPaint = new Paint();
        bgPaint.setColor(0xFF212121);
        redPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        redPaint.setColor(0xFFFF0000);
        whitePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        whitePaint.setColor(0xFFFFFFFF);
        rect = new Rect();
        setDrawingCacheEnabled(true);
        setClickable(false);
        setFocusable(false);
        setMinimumWidth((int) (160 * dip));
        setMinimumHeight((int) (90 * dip));
        setSaveEnabled(false);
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
        canvas.drawRect(0, 0, w, h, bgPaint);

        float cx = w / 2f;
        float cy = h / 2f;
        float rw = Math.min(w, h) * 0.28f;
        float rh = rw * 0.7f;
        round.set(cx - rw, cy - rh, cx + rw, cy + rh);
        canvas.drawRoundRect(round, 8 * dip, 8 * dip, redPaint);

        path.reset();
        float s = rh * 0.55f;
        path.moveTo(cx - s * 0.35f, cy - s);
        path.lineTo(cx - s * 0.35f, cy + s);
        path.lineTo(cx + s * 0.75f, cy);
        path.close();
        canvas.drawPath(path, whitePaint);

        // bottom progress bar hint
        Paint bar = new Paint();
        bar.setColor(0x33FFFFFF);
        canvas.drawRect(0, h - 4 * dip, w, h, bar);
        bar.setColor(0xFFFF0000);
        canvas.drawRect(0, h - 4 * dip, w * 0.35f, h, bar);

        if (selected) {
            rect.set(0, 0, w, h);
            canvas.drawRect(rect, paint);
        }
    }
}
