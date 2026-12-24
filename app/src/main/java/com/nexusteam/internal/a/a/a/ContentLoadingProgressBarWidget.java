package com.nexusteam.internal;

import android.content.Context;
import androidx.core.widget.ContentLoadingProgressBar;
import com.nexusteam.internal.beans.ViewBean;

/** Real ContentLoadingProgressBar (androidx.core.widget.ContentLoadingProgressBar). */
public class ContentLoadingProgressBarWidget extends ContentLoadingProgressBar implements hq {

	private ViewBean bean;
	private boolean fixed;
	private boolean selected;

	public ContentLoadingProgressBarWidget(Context context) {
		super(context);
		setClickable(false);
		setFocusable(false);
		setSaveEnabled(false);
		// ContentLoadingProgressBar stays INVISIBLE until show() — in the editor it must be visible
		setVisibility(android.view.View.VISIBLE);
		setMinimumWidth((int) kp.a(context, 32.0f));
		setMinimumHeight((int) kp.a(context, 32.0f));
		try {
			setMax(100);
			setProgress(50);
		} catch (Throwable ignore) {
		}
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
			setProgress(viewBean.progress);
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
}
