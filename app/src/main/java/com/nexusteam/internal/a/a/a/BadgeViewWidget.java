package com.nexusteam.internal;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;

import com.nexusteam.internal.beans.ViewBean;

import q.rorbin.badgeview.QBadgeView;

/**
 * BadgeView (type 72) — editor preview with the real QBadgeView.
 *
 * A QBadgeView is never a plain child: QBadgeView.onAttachedToWindow() calls
 * findViewRoot(mTargetView), which does mTargetView.getRootView(). If the badge was never bound
 * to a target, mTargetView is null and that line throws NullPointerException the moment the
 * parent is attached to the window (canvas drop, paste, undo/redo, project reload).
 *
 * So the widget holds one target view and binds the badge to it with bindTarget(). bindTarget()
 * requires the target to already have a parent, and it puts a BadgeContainer around that target
 * inside this FrameLayout — after which mTargetView is set and attaching is safe.
 */
public class BadgeViewWidget extends FrameLayout implements hq {

    private ViewBean bean;
    private boolean selected;
    private boolean fixed;
    private final Paint selectionPaint;
    private final float dip;
    private View target;
    private QBadgeView badge;
    private String badgeText = "9+";

    public BadgeViewWidget(Context context) {
        super(context);
        dip = kp.a(context, 1.0f);
        selectionPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        selectionPaint.setColor(0x9599d5d0);
        setWillNotDraw(false);
        setClickable(false);
        setFocusable(false);
        setMinimumWidth((int) (28 * dip));
        setMinimumHeight((int) (28 * dip));
        setSaveEnabled(false);

        // 1. the view the badge sits on — a badge always needs a target view
        target = new View(context);
        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.RECTANGLE);
        shape.setCornerRadius(8 * dip);
        shape.setColor(0xFFBDBDBD);
        target.setBackground(shape);
        addView(target, new FrameLayout.LayoutParams(
                (int) (40 * dip), (int) (40 * dip), Gravity.CENTER));

        // 2. real QBadgeView, bound to that target (target must have a parent first)
        badge = new QBadgeView(context);
        badge.setBadgeText(badgeText);
        badge.setClickable(false);
        badge.setFocusable(false);
        badge.bindTarget(target);
    }

    @Override
    public ViewBean getBean() {
        return bean;
    }

    @Override
    public void setBean(ViewBean viewBean) {
        this.bean = viewBean;
        if (viewBean != null && viewBean.text != null
                && viewBean.text.text != null && viewBean.text.text.length() > 0
                && !viewBean.text.text.startsWith("@")) {
            setBadgeText(viewBean.text.text);
        }
        invalidate();
    }

    /** Badge label shown in the preview ("9+" by default). */
    public void setBadgeText(String text) {
        this.badgeText = (text == null) ? "" : text;
        if (badge != null) {
            badge.setBadgeText(badgeText);
        }
        invalidate();
    }

    public String getBadgeText() {
        return badgeText;
    }

    @Override
    public void setSelection(boolean z) {
        selected = z;
        invalidate();
    }

    public boolean getSelection() {
        return selected;
    }

    public void setFixed(boolean z) {
        fixed = z;
    }

    @Override
    public boolean getFixed() {
        return fixed;
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        return true;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        return false;
    }

    @Override
    protected void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
        if (selected) {
            canvas.drawRect(0, 0, getWidth(), getHeight(), selectionPaint);
        }
    }
}
