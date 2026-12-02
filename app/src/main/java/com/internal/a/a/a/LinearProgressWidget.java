package com.nexusteam.internal;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.nexusteam.internal.beans.ViewBean;

/**
 * Real LinearProgressIndicator — never collapses to empty after attr change.
 * Java 7 + Material 1.14.
 */
public class LinearProgressWidget extends LinearProgressIndicator implements hq {

    private ViewBean viewBean;
    private boolean selected;
    private boolean fixed;
    private final Paint selectionPaint;
    private final float dip;
    private int lastTrackPx;

    public LinearProgressWidget(Context context) {
        super(context);
        dip = kp.a(context, 1.0f);
        selectionPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        selectionPaint.setColor(0x9599d5d0);
        setClickable(false);
        setFocusable(false);
        setSaveEnabled(false);

        lastTrackPx = (int) (4 * dip);
        setTrackThickness(lastTrackPx);
        setMinimumWidth((int) (120 * dip));
        setMinimumHeight(lastTrackPx + (int) (12 * dip));
        setIndeterminate(false);
        setMax(100);
        try {
            setProgressCompat(65, false);
        } catch (Throwable t) {
            try { setProgress(65); } catch (Throwable ignored) {}
        }
        setVisibility(View.VISIBLE);
        try {
            setIndicatorColor(themePrimary());
            setTrackColor(themeTrack());
        } catch (Throwable ignored) {}
        try { show(); } catch (Throwable ignored) {}
    }

    @Override public ViewBean getBean() { return viewBean; }

    @Override
    public void setBean(ViewBean viewBean) {
        this.viewBean = viewBean;
        applyFromBean();
    }

    public void applyFromBean() {
        if (viewBean == null) return;
        try {
            ViewAttrs.hydrate(viewBean);

            int trackThickPx = lastTrackPx > 0 ? lastTrackPx : (int) (4 * dip);
            int indicatorColor = themePrimary();
            int trackColor = themeTrack();

            if (viewBean.attrs != null) {
                String thick = firstAttr("app:trackThickness", "trackThickness");
                if (thick != null) trackThickPx = dpToPx(thick, 4);
                String indColor = firstAttr("app:indicatorColor", "indicatorColor");
                if (indColor != null) indicatorColor = parseColor(indColor, themePrimary());
                String trackC = firstAttr("app:trackColor", "trackColor");
                if (trackC != null) trackColor = parseColor(trackC, themeTrack());
            }

            if (trackThickPx < (int) (2 * dip)) trackThickPx = (int) (4 * dip);
            if ((indicatorColor & 0xFF000000) == 0) indicatorColor = themePrimary();
            if ((trackColor & 0xFF000000) == 0) trackColor = themeTrack();

            lastTrackPx = trackThickPx;
            setTrackThickness(trackThickPx);
            setMinimumHeight(trackThickPx + (int) (12 * dip));
            setMinimumWidth((int) (120 * dip));
            try {
                setIndicatorColor(indicatorColor);
                setTrackColor(trackColor);
            } catch (Throwable ignored) {}

            // editor preview is always determinate + static (no endless animation on the canvas)
            int max = viewBean.max > 0 ? viewBean.max : 100;
            int progress = viewBean.progress;
            setIndeterminate(false);
            setMax(max);
            if (progress <= 0) progress = Math.max(1, (int) (max * 0.65f));
            if (progress > max) progress = max;
            try {
                setProgressCompat(progress, false);
            } catch (Throwable t) {
                try { setProgress(progress); } catch (Throwable ignored) {}
            }

            setVisibility(View.VISIBLE);
            setAlpha(1f);
            try { show(); } catch (Throwable ignored) {}
        } catch (Throwable t) {
            android.util.Log.e("BL_Progress", "Linear apply failed", t);
            try {
                setIndeterminate(false);
                setMax(100);
                setProgressCompat(40, false);
                setVisibility(View.VISIBLE);
                show();
            } catch (Throwable ignored) {}
        }
        requestLayout();
        invalidate();
    }

    private int themePrimary() {
        try {
            return com.google.android.material.color.MaterialColors.getColor(this, com.google.android.material.R.attr.colorPrimary);
        } catch (Throwable t) {
            return 0xFF6750A4;
        }
    }

    private int themeTrack() {
        try {
            return com.google.android.material.color.MaterialColors.getColor(this, com.google.android.material.R.attr.colorSurfaceVariant);
        } catch (Throwable t) {
            return 0xFFE7E0EC;
        }
    }

    private String firstAttr(String k1, String k2) {
        if (viewBean == null || viewBean.attrs == null) return null;
        String v = viewBean.attrs.get(k1);
        if (v != null && v.trim().length() > 0) return v.trim();
        v = viewBean.attrs.get(k2);
        if (v != null && v.trim().length() > 0) return v.trim();
        return null;
    }

    private boolean isIndeterminateValue(Object ind) {
        if (ind == null) return false; // linear default determinate
        String s = String.valueOf(ind).trim().toLowerCase();
        if (s.length() == 0) return false;
        return "true".equals(s) || "1".equals(s) || "yes".equals(s);
    }

    private int dpToPx(String v, int defDp) {
        if (v == null) return (int) (defDp * dip);
        v = v.trim().toLowerCase();
        try {
            if (v.endsWith("dp")) v = v.substring(0, v.length() - 2).trim();
            if (v.endsWith("px")) {
                return Math.max(1, Integer.parseInt(v.substring(0, v.length() - 2).trim()));
            }
            float f = Float.parseFloat(v);
            return Math.max(1, Math.round(f * dip));
        } catch (Exception e) {
            return (int) (defDp * dip);
        }
    }

    private int parseColor(String v, int def) {
        if (v == null) return def;
        v = v.trim();
        try {
            if (v.startsWith("#")) {
                long c = Long.parseLong(v.substring(1), 16);
                if (v.length() == 7) c |= 0xFF000000L;
                return (int) c;
            }
            if (v.startsWith("0x") || v.startsWith("0X")) {
                return (int) Long.parseLong(v.substring(2), 16);
            }
            return (int) Long.parseLong(v);
        } catch (Exception e) {
            return def;
        }
    }

    @Override public boolean getFixed() { return fixed; }
    public void setFixed(boolean fixed) { this.fixed = fixed; }
    public boolean getSelection() { return selected; }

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
        int minW = Math.max(getSuggestedMinimumWidth(), (int) (120 * dip));
        int minH = Math.max(getTrackThickness() + (int) (12 * dip), (int) (16 * dip));
        int w = resolve(widthMeasureSpec, minW);
        int h = resolve(heightMeasureSpec, minH);
        if (w < 1) w = minW;
        if (h < 1) h = minH;
        setMeasuredDimension(w, h);
    }

    private static int resolve(int spec, int intrinsic) {
        int mode = MeasureSpec.getMode(spec);
        int size = MeasureSpec.getSize(spec);
        if (mode == MeasureSpec.EXACTLY) {
            return size > 0 ? size : intrinsic;
        }
        if (mode == MeasureSpec.AT_MOST) {
            if (size <= 0) return intrinsic;
            return Math.min(Math.max(intrinsic, 1), size);
        }
        return intrinsic;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (selected) {
            canvas.drawRect(0, 0, getWidth(), getHeight(), selectionPaint);
        }
    }

    public void forceLayoutRefresh() {
        ViewGroup.LayoutParams lp = getLayoutParams();
        if (lp != null) {
            if (lp.width == 0) lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
            if (lp.height == 0) lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
        }
        requestLayout();
        invalidate();
        try { show(); } catch (Throwable ignored) {}
    }
}
