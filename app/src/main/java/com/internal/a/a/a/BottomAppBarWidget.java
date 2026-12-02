package com.nexusteam.internal;

import android.content.Context;
import android.view.View;
import com.google.android.material.bottomappbar.BottomAppBar;
import com.nexusteam.internal.beans.ViewBean;

/** Real BottomAppBar (com.google.android.material.bottomappbar.BottomAppBar). */
public class BottomAppBarWidget extends BottomAppBar implements hq, hr {

	private ViewBean bean;
	private boolean fixed;
	private boolean selected;

	public BottomAppBarWidget(Context context) {
		super(context);
		try {
			// nothing to preset
		} catch (Throwable ignore) {
		}
		// empty container must stay visible / droppable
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
		if (viewBean == null) return;
		try {
			// value comes from the XML attributes
		} catch (Throwable ignore) {
		}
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
		ViewContainers.fixParams(this, child);
		super.addView(child, ViewContainers.resolveInsertIndex(this, index));
	}

	/** Canvas only: a container must never steal the touch from its children (select / drag). */
	@Override
	public boolean onInterceptTouchEvent(android.view.MotionEvent ev) {
		return false;
	}
}
