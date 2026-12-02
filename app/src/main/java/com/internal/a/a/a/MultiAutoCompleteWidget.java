package com.nexusteam.internal;
import com.nexusteam.blacklogics.R;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.widget.ArrayAdapter;
import android.widget.MultiAutoCompleteTextView;

import com.nexusteam.internal.beans.ViewBean;

/**
 * Real editor canvas widget for MultiAutoCompleteTextView.
 * Default suggestions: Apple..Grape, threshold 1, CommaTokenizer.
 * Java 7 compatible. Selection overlay AFTER super.onDraw.
 */
public class MultiAutoCompleteWidget extends MultiAutoCompleteTextView implements hq {

    private ViewBean viewBean;
    private boolean selected;
    private boolean fixed;
    private Paint paint;
    private float dip;

    public MultiAutoCompleteWidget(Context context) {
        super(context);
        a(context);
    }

    public void a(Context context) {
        this.dip = kp.a(context, 1.0f);
        this.paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        this.paint.setColor(0x9599d5d0);
        setDrawingCacheEnabled(true);
        setMinimumWidth((int) (32 * this.dip));
        setMinimumHeight((int) (24 * this.dip));
        setTextSize(14f);
        setHint(StringResourceManager.a().a(context, R.string.ui_type_tags));
        setPadding((int) (12 * dip), (int) (8 * dip), (int) (12 * dip), (int) (8 * dip));

        setTokenizer(new MultiAutoCompleteTextView.CommaTokenizer());
        setThreshold(1);

        String[] sample = new String[]{
                "Apple", "Banana", "Cherry", "Date", "Elderberry", "Fig", "Grape"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                context, android.R.layout.simple_dropdown_item_1line, sample);
        setAdapter(adapter);
    }

    public void setCompletionThreshold(int threshold) {
        if (threshold < 1) {
            threshold = 1;
        }
        setThreshold(threshold);
    }

    @Override
    public ViewBean getBean() {
        return this.viewBean;
    }

    @Override
    public void setBean(ViewBean viewBean) {
        this.viewBean = viewBean;
    }

    @Override
    public void setSelection(boolean z) {
        this.selected = z;
        invalidate();
    }

    // @Override NAHI — hq mein declared nahi hai
    public boolean getSelection() {
        return this.selected;
    }

    // @Override NAHI — hq mein declared nahi hai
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
            canvas.drawRect(0, 0, getMeasuredWidth(), getMeasuredHeight(), this.paint);
        }
    }
}