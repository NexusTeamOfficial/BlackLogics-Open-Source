package com.nexusteam.internal;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.MotionEvent;

import com.google.android.material.textfield.TextInputEditText;
import com.nexusteam.internal.beans.ViewBean;

/** Real TextInputEditText. Java 7. */
public class TextInputEditWidget extends TextInputEditText implements hq {

    private ViewBean bean;
    private boolean selected;
    private boolean fixed;
    private final Paint selectionPaint;
    private final float dip;

    public TextInputEditWidget(Context context) {
        super(context);
        dip = kp.a(context, 1.0f);
        selectionPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        selectionPaint.setColor(0x9599d5d0);
        setHint("Text");
        setClickable(false);
        setFocusable(false);
        setFocusableInTouchMode(false);
        setSaveEnabled(false);
        setMinimumWidth((int) (64 * dip));
        setMinimumHeight((int) (36 * dip));
    }

    @Override public ViewBean getBean() { return bean; }
    @Override
    public void setBean(ViewBean viewBean) {
        this.bean = viewBean;
        if (viewBean != null && viewBean.text != null) {
            if (viewBean.text.text != null && viewBean.text.text.length() > 0
                    && !viewBean.text.text.startsWith("@")) {
                setText(viewBean.text.text);
            }
            if (viewBean.text.hint != null && viewBean.text.hint.length() > 0) {
                setHint(viewBean.text.hint);
            }
            if (viewBean.text.textSize > 0) setTextSize(viewBean.text.textSize);
        }
        invalidate();
    }
    @Override public void setSelection(boolean z) { selected = z; invalidate(); }
    public boolean getSelection() { return selected; }
    public void setFixed(boolean z) { fixed = z; }
    @Override public boolean getFixed() { return fixed; }
    @Override
    public void setPadding(int l, int t, int r, int b) {
        super.setPadding((int) (l * dip), (int) (t * dip), (int) (r * dip), (int) (b * dip));
    }
    @Override public boolean onTouchEvent(MotionEvent event) { return false; }
    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (selected) canvas.drawRect(0, 0, getWidth(), getHeight(), selectionPaint);
    }
}
