package com.nexusteam.internal;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import com.google.android.material.card.MaterialCardView;
import com.nexusteam.internal.beans.ViewBean;

/** Real MaterialCardView (com.google.android.material.card.MaterialCardView) — container: preview shows a four side border. */
public class MaterialCardViewWidget extends MaterialCardView implements hq {

	private ViewBean bean;
	private boolean fixed;
	private boolean selected;
	private final Paint border = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final float dip;

	public MaterialCardViewWidget(Context context) {
		super(context);
		this.dip = kp.a(context, 1.0f);
		border.setStyle(Paint.Style.STROKE);
		border.setStrokeWidth(dip);
		border.setColor(0xFF79747E);
		setWillNotDraw(false);
	}

	@Override
	public ViewBean getBean() {
		return bean;
	}

	@Override
	public void setBean(ViewBean viewBean) {
		this.bean = viewBean;
	}

	@Override
	public boolean getFixed() {
		return fixed;
	}

	@Override
	public void setSelection(boolean value) {
		this.selected = value;
		this.fixed = value;
		applySelectionBorder(value);
		try {
			invalidate();
		} catch (Throwable ignore) {
		}
	}

	/** 2dp selection outline drawn on top, so every widget shows it (not only containers). */
	private void applySelectionBorder(boolean on) {
		try {
			if (android.os.Build.VERSION.SDK_INT < 23) return;
			if (!on) {
				setForeground(null);
				return;
			}
			android.graphics.drawable.GradientDrawable outline =
					new android.graphics.drawable.GradientDrawable();
			outline.setColor(0x00000000);
			outline.setStroke((int) (2 * kp.a(getContext(), 1.0f)), 0xFFA8C7FA);
			setForeground(outline);
		} catch (Throwable ignore) {
		}
	}

	public boolean isSelectedForEdit() {
		return selected;
	}

	@Override
	public void onDraw(Canvas canvas) {
		super.onDraw(canvas);
		float inset = dip / 2f;
		int w = getWidth(), h = getHeight();
		canvas.drawLine(inset, inset, w - inset, inset, border);
		canvas.drawLine(inset, h - inset, w - inset, h - inset, border);
		canvas.drawLine(inset, inset, inset, h - inset, border);
		canvas.drawLine(w - inset, inset, w - inset, h - inset, border);
	}
}
