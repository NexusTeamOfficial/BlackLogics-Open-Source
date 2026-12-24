package com.nexusteam.internal;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.Gravity;

import androidx.appcompat.widget.AppCompatTextView;

import com.nexusteam.internal.beans.ViewBean;

/**
 * Editor preview for a TabLayout TabItem (type 77).
 * TabItem is not a View — it only lives inside a TabLayout — so the canvas shows a small tab
 * shaped label. Previously it was previewed with a Chip, which made the tile look wrong.
 */
public class TabItemWidget extends AppCompatTextView implements hq {

	private ViewBean bean;
	private boolean selected;
	private boolean fixed;
	private final Paint selectionPaint;
	private final Paint borderPaint;

	public TabItemWidget(Context context) {
		super(context);
		float dip = kp.a(context, 1.0f);
		selectionPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
		selectionPaint.setColor(0x9599d5d0);
		borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
		borderPaint.setStyle(Paint.Style.STROKE);
		borderPaint.setStrokeWidth(Math.max(1f, dip));
		borderPaint.setColor(0xFF79747E);
		setText("Tab");
		setTextSize(13.0f);
		setGravity(Gravity.CENTER);
		setPadding((int) kp.a(context, 12.0f), (int) kp.a(context, 6.0f),
				(int) kp.a(context, 12.0f), (int) kp.a(context, 6.0f));
		setClickable(false);
		setFocusable(false);
		setSaveEnabled(false);
		setWillNotDraw(false);
		setMinimumWidth((int) kp.a(context, 64.0f));
		setMinimumHeight((int) kp.a(context, 36.0f));
	}

	@Override
	public ViewBean getBean() {
		return bean;
	}

	@Override
	public void setBean(ViewBean viewBean) {
		this.bean = viewBean;
		if (viewBean != null && viewBean.text != null && viewBean.text.text != null
				&& viewBean.text.text.length() > 0) {
			setText(viewBean.text.text);
		}
		invalidate();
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
	protected void onDraw(Canvas canvas) {
		super.onDraw(canvas);
		if (selected) {
			canvas.drawRect(0, 0, getWidth(), getHeight(), selectionPaint);
		}
	}
}
