package com.nexusteam.internal;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.nexusteam.internal.beans.ViewBean;

/** Real MaterialButtonToggleGroup (com.google.android.material.button.MaterialButtonToggleGroup) — container: preview shows a four side border. */
public class MaterialButtonToggleGroupWidget extends MaterialButtonToggleGroup implements hq, hr {

	private ViewBean bean;
	private boolean fixed;
	private boolean selected;
	private final Paint border = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final float dip;

	public MaterialButtonToggleGroupWidget(Context context) {
		super(context);
		this.dip = kp.a(context, 1.0f);
		border.setStyle(Paint.Style.STROKE);
		border.setStrokeWidth(dip);
		border.setColor(0xFF79747E);
		setWillNotDraw(false);
		// an empty container must still be visible (and big enough to drop into):
		// without this it measures 0 and looks like a missing widget
		setMinimumWidth((int) kp.a(context, 48.0f));
		setMinimumHeight((int) kp.a(context, 32.0f));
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

	// ---- real children (v28) -------------------------------------------------
	// A container that really accepts children in the app must accept them in the canvas too.
	// hq = editor widget, hr = "holds children" (reindex + scroll toggle).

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
		try {
			ViewContainers.fixParams(this, child);
			super.addView(child, ViewContainers.resolveInsertIndex(this, index));
		} catch (IllegalStateException e) {
			// a button whose background was replaced (android:background on a MaterialButton) cannot join a
			// MaterialButtonToggleGroup - the real app crashes the same way. Keep the editor alive.
			android.util.Log.w("ToggleGroup", "child rejected: " + e.getMessage());
			try {
				android.widget.Toast.makeText(getContext(),
						"MaterialButton with a custom background cannot be inside a toggle group",
						android.widget.Toast.LENGTH_SHORT).show();
			} catch (Throwable ignored) {}
		}
	}

	/** Canvas only: a container must never steal the touch from its children (select / drag). */
	@Override
	public boolean onInterceptTouchEvent(android.view.MotionEvent ev) {
		return false;
	}
}
