package com.nexusteam.internal;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.MotionEvent;

import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.shape.CornerFamily;
import com.google.android.material.shape.ShapeAppearanceModel;
import com.nexusteam.internal.beans.ViewBean;
import com.nexusteam.blacklogics.R;

/**
 * Real ShapeableImageView for editor canvas.
 * Safe applyShape (no recursion during layout/draw/drag).
 * Default 8dp corners, CENTER_CROP, default_image.
 */
public class ShapeableImageWidget extends ShapeableImageView implements hq {

    private ViewBean viewBean;
    private boolean selected;
    private boolean fixed;
    private final Paint paint;
    private final float dip;
    private float cornerRadiusDp = 8f;
    private float strokeWidthDp = 0f;
    private int strokeColor = 0;
    /** Guard against recursive applyShape during measure/layout/draw. */
    private boolean applyingShape;
    private boolean shapeDirty = true;

    public ShapeableImageWidget(Context context) {
        super(context);
        dip = kp.a(context, 1.0f);
        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(0x9599d5d0);
        setDrawingCacheEnabled(true);
        setClickable(false);
        setFocusable(false);
        setScaleType(ScaleType.CENTER_CROP);
        setMinimumWidth((int) (48 * dip));
        setMinimumHeight((int) (48 * dip));

        try {
            setImageResource(R.drawable.default_image);
        } catch (Throwable ignored) {
            try { setBackgroundColor(0x33CCCCCC); } catch (Throwable ignored2) {}
        }

        // apply once after construction (not during measure)
        post(new Runnable() {
            @Override public void run() {
                applyShapeSafe();
            }
        });
    }

    public void setCornerRadius(float dp) {
        if (Float.compare(this.cornerRadiusDp, dp) == 0) return;
        this.cornerRadiusDp = dp;
        shapeDirty = true;
        applyShapeSafe();
    }

    public float getCornerRadius() { return cornerRadiusDp; }

    public void setStrokeWidth(float dp) {
        if (Float.compare(this.strokeWidthDp, dp) == 0) return;
        this.strokeWidthDp = dp;
        shapeDirty = true;
        applyShapeSafe();
    }

    public float getStrokeWidthDp() { return strokeWidthDp; }

    public void setStrokeColor(int color) {
        if (this.strokeColor == color) return;
        this.strokeColor = color;
        shapeDirty = true;
        applyShapeSafe();
    }

    public int getStrokeColorValue() { return strokeColor; }

    private void applyShapeSafe() {
        if (applyingShape || !shapeDirty) return;
        applyingShape = true;
        try {
            float radiusPx = cornerRadiusDp * dip;
            ShapeAppearanceModel model = new ShapeAppearanceModel.Builder()
                    .setAllCorners(CornerFamily.ROUNDED, radiusPx)
                    .build();
            setShapeAppearanceModel(model);

            if (strokeWidthDp > 0f) {
                setStrokeWidth(strokeWidthDp * dip);
                setStrokeColor(ColorStateList.valueOf(
                        strokeColor != 0 ? strokeColor : 0xFF000000));
            } else {
                setStrokeWidth(0f);
                setStrokeColor(ColorStateList.valueOf(0x00000000));
            }
            shapeDirty = false;
        } catch (Throwable ignored) {
        } finally {
            applyingShape = false;
        }
    }

    @Override
    public ViewBean getBean() { return viewBean; }

    @Override
    public void setBean(ViewBean viewBean) {
        this.viewBean = viewBean;
        applyFromBean();
    }

    private void applyFromBean() {
        if (viewBean == null) return;
        try {
            ViewAttrs.hydrate(viewBean);
            if (viewBean.attrs != null) {
                String cr = viewBean.attrs.get("app:cornerRadius");
                if (cr == null) cr = viewBean.attrs.get("app:strokeWidth"); // no
                if (viewBean.attrs.get("app:cornerRadius") != null) {
                    cornerRadiusDp = parseDp(viewBean.attrs.get("app:cornerRadius"), 8f);
                }
                if (viewBean.attrs.get("app:strokeWidth") != null) {
                    strokeWidthDp = parseDp(viewBean.attrs.get("app:strokeWidth"), 0f);
                }
                String sc = viewBean.attrs.get("app:strokeColor");
                if (sc != null && sc.length() > 0) {
                    strokeColor = parseColor(sc, 0);
                }
                shapeDirty = true;
                post(new Runnable() {
                    @Override public void run() { applyShapeSafe(); }
                });
            }
        } catch (Throwable ignored) {}
    }

    private float parseDp(String v, float def) {
        try {
            String s = v.trim().toLowerCase().replace("dp", "").replace("px", "");
            return Float.parseFloat(s);
        } catch (Exception e) {
            return def;
        }
    }

    private int parseColor(String v, int def) {
        try {
            if (v.startsWith("#")) {
                long n = Long.parseLong(v.substring(1), 16);
                if (v.length() == 7) return (int) (0xFF000000L | n);
                if (v.length() == 9) return (int) n;
            }
            return (int) Long.parseLong(v);
        } catch (Exception e) {
            return def;
        }
    }

    @Override
    public boolean getFixed() { return fixed; }

    public void setFixed(boolean fixed) { this.fixed = fixed; }

    public boolean getSelection() { return selected; }

    @Override
    public void setSelection(boolean selected) {
        this.selected = selected;
        // only invalidate overlay — do NOT re-apply shape
        invalidate();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        return false;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (selected) {
            canvas.drawRect(0, 0, getWidth(), getHeight(), paint);
        }
    }

    @Override
    public void setPadding(int left, int top, int right, int bottom) {
        super.setPadding((int) (left * dip), (int) (top * dip),
                (int) (right * dip), (int) (bottom * dip));
    }
}
