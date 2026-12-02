package com.nexusteam.blacklogics.manage.view;

import android.content.Context;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.shape.CornerFamily;
import com.google.android.material.shape.ShapeAppearanceModel;
import com.nexusteam.internal.jy;

/**
 * Material 3 single-select segmented button.
 *
 * <p>Replaces {@code com.nexusteam.internal.lib.ui.SelectableButtonBar} inside this module: that
 * view paints its selected segment with a flat colour pair and no M3 states, which is what made
 * the screens look off. This one is a {@link MaterialButtonToggleGroup} of outlined buttons:
 * 40dp high, fully rounded ends, 1dp outline, selected = secondary container (M3 token), sentence
 * case labels.
 *
 * <p>It keeps the old public surface ({@link #a(int, String)}, {@link #a()},
 * {@link #setSelectedItemByIndex(int)}, {@link #setSelectedItemByKey(int)},
 * {@link #getSelectedItemKey()}, {@link #setListener(jy)}) so callers did not have to change.
 */
public class MvSegmentedBar extends MaterialButtonToggleGroup {

	private jy listener;
	private int selectedIndex = 0;
	private boolean silent = false;

	public MvSegmentedBar(Context context) {
		this(context, null);
	}

	public MvSegmentedBar(Context context, AttributeSet attrs) {
		this(context, attrs, 0);
	}

	public MvSegmentedBar(Context context, AttributeSet attrs, int defStyleAttr) {
		super(context, attrs, defStyleAttr);
		setSingleSelection(true);
		setOrientation(HORIZONTAL);
		addOnButtonCheckedListener(new OnButtonCheckedListener() {
			@Override
			public void onButtonChecked(MaterialButtonToggleGroup group, int checkedId, boolean isChecked) {
				if (!isChecked) {
					return;
				}
				int index = indexOfId(checkedId);
				if (index < 0) {
					return;
				}
				boolean changed = index != selectedIndex;
				selectedIndex = index;
				if (!silent && changed && listener != null) {
					listener.a(index);
				}
			}
		});
	}

	/** Adds one segment. Call {@link #a()} once all segments are in. */
	public void a(int index, String label) {
		MaterialButton button = new MaterialButton(getContext(), null,
				com.google.android.material.R.attr.materialButtonOutlinedStyle);
		button.setId(View.generateViewId());
		button.setText(label == null ? "" : label);
		button.setAllCaps(false);
		button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
		button.setSingleLine(true);
		button.setEllipsize(TextUtils.TruncateAt.END);
		button.setGravity(Gravity.CENTER);
		button.setInsetTop(0);
		button.setInsetBottom(0);
		button.setMinWidth(0);
		button.setMinimumWidth(0);
		button.setMinHeight(0);
		button.setMinimumHeight(0);
		button.setPadding(dp(4), 0, dp(4), 0);

		LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(40), 1f);
		params.setMarginStart(0);
		params.setMarginEnd(0);
		button.setLayoutParams(params);

		addView(button);
	}

	/** Applies the segment shapes and the pending selection. */
	public void a() {
		int count = getChildCount();
		if (count == 0) {
			return;
		}
		float radius = dp(20);
		for (int i = 0; i < count; i++) {
			MaterialButton button = (MaterialButton) getChildAt(i);
			float left = i == 0 ? radius : 0f;
			float right = i == count - 1 ? radius : 0f;
			ShapeAppearanceModel shape = ShapeAppearanceModel.builder()
					.setTopLeftCorner(CornerFamily.ROUNDED, left)
					.setBottomLeftCorner(CornerFamily.ROUNDED, left)
					.setTopRightCorner(CornerFamily.ROUNDED, right)
					.setBottomRightCorner(CornerFamily.ROUNDED, right)
					.build();
			button.setShapeAppearanceModel(shape);
		}
		setSelectedItemByIndex(selectedIndex);
	}

	public void setSelectedItemByIndex(int index) {
		int count = getChildCount();
		if (count == 0) {
			selectedIndex = 0;
			return;
		}
		if (index < 0 || index >= count) {
			index = 0;
		}
		silent = true;
		try {
			for (int i = 0; i < count; i++) {
				MaterialButton button = (MaterialButton) getChildAt(i);
				button.setChecked(i == index);
			}
		} finally {
			silent = false;
		}
		selectedIndex = index;
	}

	/** Keys are segment indexes here, same as the view this replaced. */
	public void setSelectedItemByKey(int key) {
		setSelectedItemByIndex(key);
	}

	public int getSelectedItemKey() {
		return selectedIndex;
	}

	public int getSelectedItemIndex() {
		return selectedIndex;
	}

	public void setListener(jy listener) {
		this.listener = listener;
	}

	private int indexOfId(int id) {
		for (int i = 0; i < getChildCount(); i++) {
			if (getChildAt(i).getId() == id) {
				return i;
			}
		}
		return -1;
	}

	private int dp(float value) {
		return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
	}
}
