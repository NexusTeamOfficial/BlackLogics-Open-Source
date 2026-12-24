package com.nexusteam.internal;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.nexusteam.internal.beans.ViewBean;

/**
 * Real CircularProgressIndicator (Material 3) for the design canvas.
 * FIX: the editor preview is now always a STATIC determinate arc. Indeterminate mode runs an
 * endless animation on the canvas (looks like a spinner that is "loading" and keeps invalidating).
 * The real attribute (android:indeterminate) is still written to the XML by the code generator.
 * Java 7.
 */
public class CircularProgressWidget extends CircularProgressIndicator implements hq {

    private ViewBean viewBean;
    private boolean selected;
    private boolean fixed;
    private final Paint selectionPaint;
    private final float dip;
    private int lastIndicatorPx;
    private int lastTrackPx;

    public CircularProgressWidget(Context context) {
        super(context);
        dip = kp.a(context, 1.0f);
        selectionPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        selectionPaint.setColor(0x9599d5d0);
        setClickable(false);
        setFocusable(false);
        setSaveEnabled(false);

        lastIndicatorPx = (int) (48 * dip);
        lastTrackPx = (int) (4 * dip);
        setIndicatorSize(lastIndicatorPx);
        setTrackThickness(lastTrackPx);
        setMinimumWidth(lastIndicatorPx);
        setMinimumHeight(lastIndicatorPx);
        setIndeterminate(false);
        setMax(100);
        setVisibility(View.VISIBLE);
        applyThemeColors();
        try { setProgressCompat(65, false); } catch (Throwable ignored) {}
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

            int indicatorSizePx = lastIndicatorPx > 0 ? lastIndicatorPx : (int) (48 * dip);
            int trackThickPx = lastTrackPx > 0 ? lastTrackPx : (int) (4 * dip);
            int indicatorColor = themePrimary();
            int trackColor = themeTrack();

            if (viewBean.attrs != null) {
                String size = firstAttr("app:indicatorSize", "indicatorSize");
                if (size != null) indicatorSizePx = dpToPx(size, 48);
                String thick = firstAttr("app:trackThickness", "trackThickness");
                if (thick != null) trackThickPx = dpToPx(thick, 4);
                String indColor = firstAttr("app:indicatorColor", "indicatorColor");
                if (indColor != null) indicatorColor = parseColor(indColor, indicatorColor);
                String trackC = firstAttr("app:trackColor", "trackColor");
                if (trackC != null) trackColor = parseColor(trackC, trackColor);
            }

            // hard floors — never invisible geometry
            if (indicatorSizePx < (int) (24 * dip)) indicatorSizePx = (int) (24 * dip);
            if (trackThickPx < 1) trackThickPx = (int) (4 * dip);
            if (trackThickPx * 2 >= indicatorSizePx) {
                trackThickPx = Math.max(1, indicatorSizePx / 4);
            }
            // never fully transparent indicator
            if ((indicatorColor & 0xFF000000) == 0) indicatorColor = themePrimary();
            if ((trackColor & 0xFF000000) == 0) trackColor = themeTrack();

            lastIndicatorPx = indicatorSizePx;
            lastTrackPx = trackThickPx;

            setIndicatorSize(indicatorSizePx);
            setTrackThickness(trackThickPx);
            setMinimumWidth(indicatorSizePx);
            setMinimumHeight(indicatorSizePx);
            try {
                setIndicatorColor(indicatorColor);
                setTrackColor(trackColor);
            } catch (Throwable ignored) {}

            // editor preview is always determinate + static (never animate on the canvas)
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
            android.util.Log.e("BL_Progress", "Circular apply failed", t);
            try {
                setIndeterminate(false);
                setVisibility(View.VISIBLE);
            } catch (Throwable ignored) {}
        }
        requestLayout();
        invalidate();
    }

    private int themePrimary() {
        try {
            return com.google.android.material.color.MaterialColors.getColor(this, com.google.android.material.R.attr.colorPrimary);
        } catch (Throwable t) {
            return 0xFF6750A4; // M3 baseline primary
        }
    }

    private int themeTrack() {
        try {
            return com.google.android.material.color.MaterialColors.getColor(this, com.google.android.material.R.attr.colorSurfaceVariant);
        } catch (Throwable t) {
            return 0xFFE7E0EC; // M3 baseline surface-variant
        }
    }

    private void applyThemeColors() {
        try {
            setIndicatorColor(themePrimary());
            setTrackColor(themeTrack());
        } catch (Throwable ignored) {}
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
        if (ind == null) return true;
        String s = String.valueOf(ind).trim().toLowerCase();
        if (s.length() == 0) return true;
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
        int need = Math.max(lastIndicatorPx, (int) (48 * dip));
        need = Math.max(need, getIndicatorSize());
        int min = Math.max(getSuggestedMinimumWidth(), need);

        int w = resolve(widthMeasureSpec, min);
        int h = resolve(heightMeasureSpec, min);
        if (w < min) w = min;
        if (h < min) h = min;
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
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        // if layout squeezed us smaller than indicator, shrink indicator to fit
        int fit = Math.min(w, h);
        if (fit > 0 && getIndicatorSize() > fit) {
            int newSize = Math.max((int) (24 * dip), fit);
            int thick = Math.max(1, Math.min(getTrackThickness(), newSize / 4));
            try {
                setIndicatorSize(newSize);
                setTrackThickness(thick);
                lastIndicatorPx = newSize;
                lastTrackPx = thick;
            } catch (Throwable ignored) {}
        }
        try { show(); } catch (Throwable ignored) {}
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
            if (lp.width == 0) lp.width = ViewGroup.LayoutParams.WRAP_CONTENT;
            if (lp.height == 0) lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
        }
        requestLayout();
        invalidate();
        try { show(); } catch (Throwable ignored) {}
    }
}
