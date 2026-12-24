package com.nexusteam.internal;

import android.content.Context;
import androidx.appcompat.widget.AppCompatRadioButton;
import com.nexusteam.internal.beans.ViewBean;

/** Real AppCompatRadioButton (androidx.appcompat.widget.AppCompatRadioButton). */
public class AppCompatRadioButtonWidget extends AppCompatRadioButton implements hq {

	private ViewBean bean;
	private boolean fixed;
	private boolean selected;

	public AppCompatRadioButtonWidget(Context context) {
		super(context);
		setClickable(false);
		setFocusable(false);
		setSaveEnabled(false);
		try {
			setText("Text");
			setTextSize(14f);
			setChecked(false);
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
			if (viewBean.text != null && viewBean.text.text != null
					&& viewBean.text.text.length() > 0) {
				setText(viewBean.text.text);
			}
			setChecked(viewBean.checked == 1);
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
