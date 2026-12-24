package com.nexusteam.internal;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.color.MaterialColors;
import com.nexusteam.internal.beans.ViewBean;

/**
 * Editor canvas container for MaterialCardView (ViewBean type 30) - Material 3 elevated card.
 * Java 7.
 *
 * FIX: the old version returned true from onInterceptTouchEvent() and false from onTouchEvent(),
 * so every touch was swallowed by the card and the widgets inside could never be selected,
 * dragged or edited. A design-time container must let touches reach its children (like
 * FrameLayoutWidget); selection / drag is handled by the OnTouchListener that ViewEditor
 * installs on every canvas view.
 */
public class MaterialCardWidget extends MaterialCardView implements hq, hr {

    private ViewBean bean;
    private boolean selected;
    private boolean fixed;
    private final Paint selectionPaint;
    private final Paint outlinePaint;
    private final float dip;

    public MaterialCardWidget(Context context) {
        super(context);
        dip = kp.a(context, 1.0f);
        selectionPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        selectionPaint.setColor(0x9599d5d0);
        outlinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        outlinePaint.setStyle(Paint.Style.STROKE);
        outlinePaint.setStrokeWidth(1f * dip);
        outlinePaint.setColor(0x40000000);

        // children must stay selectable -> the card itself is not a click target
        setClickable(false);
        setFocusable(false);
        setCheckable(false);
        setSaveEnabled(false);

        // Material 3 elevated card defaults: 12dp corners, 1dp elevation
        setRadius(12 * dip);
        setCardElevation(1 * dip);
        setUseCompatPadding(false);
        setMinimumWidth((int) (48 * dip));
        setMinimumHeight((int) (48 * dip));
        setContentPadding((int) (8 * dip), (int) (8 * dip), (int) (8 * dip), (int) (8 * dip));
        applyDefaultSurface();
    }

    /** Tonal surface of the current theme (M3 surfaceContainerLow, falls back to colorSurface). */
    private void applyDefaultSurface() {
        int color;
        try {
            color = MaterialColors.getColor(this, com.google.android.material.R.attr.colorSurface);
        } catch (Throwable t) {
            color = 0xFFFFFFFF;
        }
        super.setCardBackgroundColor(color);
    }

    /** Re-reads radius + elevation from the bean (dp). */
    public void refreshCard() {
        if (bean == null) return;
        float radius = bean.cardCornerRadius * dip;
        float elevation = bean.cardElevation * dip;
        if (radius != getRadius()) setRadius(radius);
        if (elevation != getCardElevation()) setCardElevation(elevation);
    }

    @Override public ViewBean getBean() { return bean; }

    @Override
    public void setBean(ViewBean viewBean) {
        this.bean = viewBean;
        refreshCard();
        invalidate();
    }

    @Override public void setSelection(boolean z) { selected = z; invalidate(); }
    public boolean getSelection() { return selected; }
    public void setFixed(boolean z) { fixed = z; }
    @Override public boolean getFixed() { return fixed; }

    /** 0x00FFFFFF is ViewBean's "unset" colour -> keep the theme surface. */
    @Override
    public void setBackgroundColor(int color) {
        if (color == 0x00FFFFFF || color == 0) {
            applyDefaultSurface();
        } else {
            super.setCardBackgroundColor(color);
        }
    }

    /** setPadding() on a card is a no-op, so route it to content padding (values are dp). */
    @Override
    public void setPadding(int left, int top, int right, int bottom) {
        super.setContentPadding((int) (left * dip), (int) (top * dip),
                (int) (right * dip), (int) (bottom * dip));
    }

    @Override
    public void setContentPadding(int left, int top, int right, int bottom) {
        setPadding(left, top, right, bottom);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        refreshCard();
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
    }

    @Override public void a() { ViewContainers.reindex(this); }

    @Override
    public void setChildScrollEnabled(boolean enabled) {
        ViewContainers.setChildScrollEnabled(this, enabled);
    }

    @Override
    public void addView(View child, int index) {
        ViewContainers.fixParams(this, child);
        super.addView(child, ViewContainers.resolveInsertIndex(this, index));
    }

    @Override
    protected void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
        if (!fixed) {
            // hairline so a transparent / empty card is still visible on the canvas
            float r = getRadius();
            canvas.drawRoundRect(0.5f, 0.5f, getWidth() - 0.5f, getHeight() - 0.5f, r, r, outlinePaint);
        }
        if (selected) {
            canvas.drawRect(0, 0, getWidth(), getHeight(), selectionPaint);
        }
    }
}
