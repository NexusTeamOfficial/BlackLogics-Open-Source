package com.nexusteam.internal;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

import com.nexusteam.internal.beans.ViewBean;

/**
 * Editor canvas CodeView preview — dark monospace editor look.
 * Always measures to at least min size so it never renders empty.
 * Java 7 compatible.
 */
public class CodeViewWidget extends View implements hq {

    private final Paint selectionPaint;
    private final Paint bgPaint;
    private final Paint linePaint;
    private final Paint codePaint;
    private final Paint gutterPaint;
    private final Rect rect;
    private final float dip;
    private ViewBean viewBean;
    private boolean selected;
    private boolean fixed;
    private final String[] sample = new String[]{
            "public class Main {",
            "  void onCreate() {",
            "    // code here",
            "  }",
            "}"
    };

    public CodeViewWidget(Context context) {
        super(context);
        dip = kp.a(context, 1.0f);
        selectionPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        selectionPaint.setColor(0x9599d5d0);
        bgPaint = new Paint();
        bgPaint.setColor(0xFF272822);
        linePaint = new Paint();
        linePaint.setColor(0x33FFFFFF);
        linePaint.setStrokeWidth(Math.max(1f, dip * 0.5f));
        codePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        codePaint.setColor(0xFFF8F8F2);
        codePaint.setTextSize(11f * dip);
        codePaint.setTypeface(Typeface.MONOSPACE);
        gutterPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        gutterPaint.setColor(0xFF75715E);
        gutterPaint.setTextSize(10f * dip);
        gutterPaint.setTypeface(Typeface.MONOSPACE);
        rect = new Rect();
        setWillNotDraw(false);
        setClickable(false);
        setFocusable(false);
        setMinimumWidth((int) (160 * dip));
        setMinimumHeight((int) (100 * dip));
    }

    @Override
    public ViewBean getBean() {
        return viewBean;
    }

    @Override
    public void setBean(ViewBean viewBean) {
        this.viewBean = viewBean;
        requestLayout();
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
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int minW = getSuggestedMinimumWidth();
        if (minW < (int) (160 * dip)) minW = (int) (160 * dip);
        int minH = getSuggestedMinimumHeight();
        if (minH < (int) (100 * dip)) minH = (int) (100 * dip);

        int w = resolveSizeCompat(minW, widthMeasureSpec);
        int h = resolveSizeCompat(minH, heightMeasureSpec);
        if (w <= 0) w = minW;
        if (h <= 0) h = minH;
        setMeasuredDimension(w, h);
    }

    private static int resolveSizeCompat(int size, int measureSpec) {
        int mode = View.MeasureSpec.getMode(measureSpec);
        int spec = View.MeasureSpec.getSize(measureSpec);
        if (mode == View.MeasureSpec.EXACTLY) {
            return spec;
        }
        if (mode == View.MeasureSpec.AT_MOST) {
            return Math.min(size, spec > 0 ? spec : size);
        }
        return size;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int w = getMeasuredWidth();
        int h = getMeasuredHeight();
        if (w <= 0 || h <= 0) return;

        canvas.drawRect(0, 0, w, h, bgPaint);

        float gutter = 28 * dip;
        canvas.drawLine(gutter, 0, gutter, h, linePaint);

        float lineH = 16 * dip;
        float y = 14 * dip;
        for (int i = 0; i < sample.length; i++) {
            canvas.drawText(String.valueOf(i + 1), 8 * dip, y, gutterPaint);
            canvas.drawText(sample[i], gutter + 8 * dip, y, codePaint);
            y += lineH;
            if (y > h - 4) break;
        }

        if (selected) {
            rect.set(0, 0, w, h);
            canvas.drawRect(rect, selectionPaint);
        }
    }
}
