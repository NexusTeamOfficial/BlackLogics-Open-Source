package com.nexusteam.internal;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.widget.FrameLayout;

import com.google.android.gms.common.SignInButton;
import com.nexusteam.internal.beans.ViewBean;

/**
 * Real Google SignInButton for editor canvas (composition — SignInButton is final).
 * Child is non-clickable so ViewEditor receives all touch/selection/drag events.
 * Material / play-services compatible. Java 7.
 */
public class SignInButtonWidget extends FrameLayout implements hq {

    private ViewBean viewBean;
    private boolean selected;
    private boolean fixed;
    private final Paint paint;
    private final float dip;
    private SignInButton realButton;

    public SignInButtonWidget(Context context) {
        super(context);
        dip = kp.a(context, 1.0f);
        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(0x9599d5d0);
        setWillNotDraw(false);
        setClickable(false);
        setFocusable(false);

        try {
            realButton = new SignInButton(context);
            realButton.setSize(SignInButton.SIZE_WIDE);
            realButton.setColorScheme(SignInButton.COLOR_LIGHT);
            realButton.setClickable(false);
            realButton.setFocusable(false);
            realButton.setEnabled(false);
            realButton.setDuplicateParentStateEnabled(true);
            addView(realButton, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT));
        } catch (Throwable t) {
            // play-services missing or theme issue — show placeholder text
            android.widget.TextView tv = new android.widget.TextView(context);
            tv.setText("  Sign in with Google  ");
            tv.setGravity(android.view.Gravity.CENTER);
            tv.setTextColor(0xFF4285F4);
            tv.setBackgroundColor(0xFFEFEFEF);
            tv.setClickable(false);
            tv.setFocusable(false);
            addView(tv, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT));
            realButton = null;
        }

        setMinimumHeight((int) (40 * dip));
        setMinimumWidth((int) (120 * dip));
    }

    /** 0 = SIZE_STANDARD, 1 = SIZE_WIDE, 2 = SIZE_ICON_ONLY */
    public void setButtonSize(int size) {
        if (size < 0 || size > 2) size = 1;
        if (realButton != null) {
            try {
                realButton.setSize(size);
                realButton.setClickable(false);
                realButton.setEnabled(false);
            } catch (Throwable ignored) {}
        }
    }

    /** 0 = COLOR_DARK, 1 = COLOR_LIGHT, 2 = COLOR_AUTO */
    public void setColorSchemeValue(int scheme) {
        if (scheme < 0 || scheme > 2) scheme = 1;
        if (realButton != null) {
            try {
                realButton.setColorScheme(scheme);
                realButton.setClickable(false);
                realButton.setEnabled(false);
            } catch (Throwable ignored) {}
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
                String bs = viewBean.attrs.get("app:buttonSize");
                if (bs != null && bs.length() > 0) {
                    int size = 1;
                    if ("standard".equalsIgnoreCase(bs) || "0".equals(bs)) size = 0;
                    else if ("icon_only".equalsIgnoreCase(bs) || "2".equals(bs)) size = 2;
                    setButtonSize(size);
                }
                String cs = viewBean.attrs.get("app:colorScheme");
                if (cs != null && cs.length() > 0) {
                    int scheme = 1;
                    if ("dark".equalsIgnoreCase(cs) || "0".equals(cs)) scheme = 0;
                    else if ("auto".equalsIgnoreCase(cs) || "2".equals(cs)) scheme = 2;
                    setColorSchemeValue(scheme);
                }
            }
        } catch (Throwable ignored) {}
    }

    @Override
    public boolean getFixed() { return fixed; }

    public void setFixed(boolean fixed) { this.fixed = fixed; }

    public boolean getSelection() { return selected; }

    @Override
    public void setSelection(boolean selected) {
        this.selected = selected;
        invalidate();
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        // Always take touches for the editor (selection / drag)
        return true;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        // Let ViewEditor OnTouchListener handle it — do not consume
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
