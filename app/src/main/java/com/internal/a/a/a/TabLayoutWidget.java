package com.nexusteam.internal;

import android.content.Context;
import com.google.android.material.tabs.TabLayout;
import com.nexusteam.internal.beans.ViewBean;

/** Real TabLayout (com.google.android.material.tabs.TabLayout). */
public class TabLayoutWidget extends TabLayout implements hq {

	private ViewBean bean;
	private boolean fixed;
	private boolean selected;

	public TabLayoutWidget(Context context) {
		super(context);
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

	/**
	 * Canvas only: the tab strip must never swallow the tap.
	 *
	 * <p>TabLayout creates a clickable {@code TabView} for every tab, so a tap on a tab was
	 * consumed by that child: the canvas never got the gesture, the widget could not be selected
	 * and the property panel never opened. Intercepting here hands the whole strip to the canvas
	 * (nothing inside a TabLayout preview is meant to be interactive).</p>
	 */
	@Override
	public boolean onInterceptTouchEvent(android.view.MotionEvent ev) {
		return true;
	}

	@Override
	protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
		super.onLayout(changed, left, top, right, bottom);
		// the TabViews are created during the first layout pass, after ViewPane hardened the
		// widget itself — harden them again so no tab can eat a later tap
		try {
			com.nexusteam.internal.editor.view.DesignTimeHelper.hardenTree(this);
		} catch (Throwable ignored) {
		}
	}
}
