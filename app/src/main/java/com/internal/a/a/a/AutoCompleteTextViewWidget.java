package com.nexusteam.internal;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;

import com.nexusteam.internal.beans.ViewBean;

/** Real AutoCompleteTextView (type 26). Java 7 compatible. */
public class AutoCompleteTextViewWidget extends AutoCompleteTextView implements hq {

    public Paint selectionPaint;
    private ViewBean bean;
    private boolean selected;
    private boolean fixed;
    private float dip;

    public AutoCompleteTextViewWidget(Context context) {
        super(context);
        a(context);
    }

    private void a(Context context) {
        this.dip = kp.a(context, 1.0f);
        this.selectionPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        this.selectionPaint.setColor(0x9599d5d0);
        setDrawingCacheEnabled(true);
        setWillNotDraw(false); 
        setMinimumWidth((int) (64 * this.dip));
        setMinimumHeight((int) (36 * this.dip));
        setHint("AutoComplete");
        setTextSize(14f);
        setPadding((int) (12 * dip), (int) (8 * dip), (int) (12 * dip), (int) (8 * dip));
        setAdapter(new ArrayAdapter<String>(context, android.R.layout.simple_dropdown_item_1line,
                new String[]{"Apple", "Banana", "Cherry"}));
        setThreshold(1);
        setClickable(false);
        setFocusable(false);
        setFocusableInTouchMode(false);
    }

    @Override
    public ViewBean getBean() {
        return this.bean;
    }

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
            if (viewBean.text.textSize > 0) {
                setTextSize(viewBean.text.textSize);
            }
        }
        invalidate();
    }

    @Override
    public void setSelection(boolean z) {
        this.selected = z;
        invalidate();
    }

    public boolean getSelection() {
        return this.selected;
    }

    public void setFixed(boolean z) {
        this.fixed = z;
    }

    @Override
    public boolean getFixed() {
        return this.fixed;
    }

    @Override
    public void setPadding(int i, int i2, int i3, int i4) {
        super.setPadding((int) (i * this.dip), (int) (i2 * this.dip),
                (int) (i3 * this.dip), (int) (i4 * this.dip));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (this.selected) {
            canvas.drawRect(new Rect(0, 0, getMeasuredWidth(), getMeasuredHeight()),
                    this.selectionPaint);
        }
    }
}
