package com.nexusteam.internal;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.View;

import androidx.cardview.widget.CardView;

import com.nexusteam.internal.beans.ViewBean;

/**
 * Editor canvas container for CardView (ViewBean type 42).
 *
 * Real androidx CardView (same base as Sketchware Pro ItemCardView), so corner radius,
 * elevation / shadow, card background colour and content padding behave like the built app.
 * Java 7 compatible. Interfaces: hq + hr.
 */
public class CardViewWidget extends CardView implements hq, hr {

    private ViewBean viewBean;
    private boolean selected;
    private boolean fixed;
    private Paint paint;
    private Rect rect;

    public CardViewWidget(Context context) {
        super(context);
        initialize(context);
    }

    public CardViewWidget(Context context, AttributeSet attrs) {
        super(context, attrs);
        initialize(context);
    }

    private void initialize(Context context) {
        setDrawingCacheEnabled(true);
        setWillNotDraw(false);
        // Keep a usable size in the editor even when the card is empty (wrap_content + no children)
        setMinimumWidth((int) kp.a(context, 48.0f));
        setMinimumHeight((int) kp.a(context, 48.0f));
        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStrokeWidth(kp.a(context, 2.0f));
        rect = new Rect();
    }

    // ------------------------------------------------------------------
    // Card attributes from ViewBean (cardCornerRadius / cardElevation are dp)
    // ------------------------------------------------------------------

    /** Re-reads radius + elevation from the bean. Call after the properties dialog changed them. */
    public void refreshCard() {
        if (viewBean == null) return;
        float radius = kp.a(getContext(), viewBean.cardCornerRadius);
        float elevation = kp.a(getContext(), viewBean.cardElevation);
        if (radius != getRadius()) {
            setRadius(radius);
        }
        if (elevation != getCardElevation()) {
            setCardElevation(elevation);
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        refreshCard(); // cheap: only touches CardView when a value really changed
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
    }

    /** Card colour. 0x00FFFFFF is the "unset" colour of ViewBean, show it as white like SW Pro. */
    @Override
    public void setBackgroundColor(int color) {
        super.setCardBackgroundColor(color == 0x00FFFFFF ? 0xFFFFFFFF : color);
    }

    /** setPadding() on CardView is a no-op, so route it to content padding (values are dp). */
    @Override
    public void setPadding(int left, int top, int right, int bottom) {
        super.setContentPadding(
                (int) kp.a(getContext(), (float) left),
                (int) kp.a(getContext(), (float) top),
                (int) kp.a(getContext(), (float) right),
                (int) kp.a(getContext(), (float) bottom));
    }

    @Override
    public void setContentPadding(int left, int top, int right, int bottom) {
        setPadding(left, top, right, bottom);
    }

    // ------------------------------------------------------------------
    // hq
    // ------------------------------------------------------------------

    @Override
    public ViewBean getBean() {
        return viewBean;
    }

    @Override
    public void setBean(ViewBean viewBean) {
        this.viewBean = viewBean;
        refreshCard();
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

    // ------------------------------------------------------------------
    // hr
    // ------------------------------------------------------------------

    @Override
    public void a() {
        ViewContainers.reindex(this);
    }

    @Override
    public void setChildScrollEnabled(boolean enabled) {
        ViewContainers.setChildScrollEnabled(this, enabled);
    }

    @Override
    public void addView(View child, int index) {
        ViewContainers.fixParams(this, child);
        super.addView(child, ViewContainers.resolveInsertIndex(this, index));
    }

    // ------------------------------------------------------------------
    // Drawing
    // ------------------------------------------------------------------

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (selected) {
            paint.setColor(0x9599d5d0);
            rect.set(0, 0, getMeasuredWidth(), getMeasuredHeight());
            canvas.drawRect(rect, paint);
        }
    }

    @Override
    protected void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
        if (!fixed) {
            // thin outline so an empty card is still visible / tappable in the editor
            paint.setColor(0x60000000);
            int w = getMeasuredWidth();
            int h = getMeasuredHeight();
            canvas.drawLine(0f, 0f, (float) w, 0f, paint);
            canvas.drawLine(0f, 0f, 0f, (float) h, paint);
            canvas.drawLine((float) w, 0f, (float) w, (float) h, paint);
            canvas.drawLine(0f, (float) h, (float) w, (float) h, paint);
        }
    }
}
