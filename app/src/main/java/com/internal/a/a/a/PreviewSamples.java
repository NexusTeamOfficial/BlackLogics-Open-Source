package com.nexusteam.internal;

import android.view.View;
import android.view.ViewGroup;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.chip.Chip;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Placeholder content for empty container previews, so the canvas looks like Android Studio's
 * design view: a SegmentedButton shows segments, a ChipGroup shows chips, a TextInputLayout
 * shows a boxed field.
 *
 * <p>Preview only. Every view added here has no tag, so ViewPane never treats it as a real
 * widget (no drop target, no selection, not part of the saved XML).</p>
 */
public final class PreviewSamples {

	private PreviewSamples() {
	}

	private static MaterialButton button(ViewGroup group, String label, int defStyleAttr) {
		MaterialButton b = new MaterialButton(group.getContext(), null, defStyleAttr);
		b.setId(View.generateViewId());
		b.setText(label);
		b.setTextSize(11.0f);
		b.setMinimumWidth(0);
		b.setMinimumHeight((int) kp.a(group.getContext(), 30.0f));
		b.setInsetTop(0);
		b.setInsetBottom(0);
		b.setClickable(false);
		b.setFocusable(false);
		b.setTag(null);
		return b;
	}

	/**
	 * MaterialButtonToggleGroup: filled buttons, one selected — that is what the plain
	 * toggle group looks like.
	 */
	public static void buttons(ViewGroup group, String... labels) {
		if (group == null || labels == null) return;
		int firstId = 0;
		for (int i = 0; i < labels.length; i++) {
			try {
				MaterialButton b = button(group, labels[i], 0);
				group.addView(b);
				if (firstId == 0) firstId = b.getId();
			} catch (Throwable ignore) {
			}
		}
		applySelection(group, firstId, false);
	}

	/**
	 * Material 3 segmented button: OUTLINED buttons that touch each other (no insets), exactly
	 * one segment selected and it cannot be deselected. This is what makes it different from a
	 * plain toggle group.
	 */
	public static void segments(ViewGroup group, String... labels) {
		if (group == null || labels == null) return;
		int firstId = 0;
		for (int i = 0; i < labels.length; i++) {
			try {
				MaterialButton b = button(group, labels[i],
						com.google.android.material.R.attr.materialButtonOutlinedStyle);
				// segments sit next to each other (MaterialButton has no insetLeft/Right here)
				b.setMinWidth(0);
				group.addView(b);
				if (firstId == 0) firstId = b.getId();
			} catch (Throwable ignore) {
			}
		}
		applySelection(group, firstId, true);
	}

	/**
	 * Order matters: a MaterialButtonToggleGroup throws "must have a selected button" if
	 * selectionRequired is set while nothing is checked, so check first and configure after.
	 */
	private static void applySelection(ViewGroup group, int firstId, boolean required) {
		if (!(group instanceof MaterialButtonToggleGroup)) return;
		MaterialButtonToggleGroup g = (MaterialButtonToggleGroup) group;
		try {
			if (firstId != 0) g.check(firstId);
			g.setSingleSelection(true);
			if (required) g.setSelectionRequired(true);
		} catch (Throwable ignore) {
		}
	}

	/** Adds chips (a ChipGroup looks like a chip group). */
	public static void chips(ViewGroup group, String... labels) {
		if (group == null || labels == null) return;
		for (int i = 0; i < labels.length; i++) {
			try {
				Chip chip = new Chip(group.getContext());
				chip.setText(labels[i]);
				chip.setTextSize(11.0f);
				chip.setCheckable(false);
				chip.setClickable(false);
				chip.setFocusable(false);
				chip.setTag(null);
				group.addView(chip);
			} catch (Throwable ignore) {
			}
		}
	}

	/** Turns an empty TextInputLayout into a boxed field with a floating label. */
	public static void outlineField(TextInputLayout layout, String hint) {
		if (layout == null) return;
		try {
			layout.setBoxBackgroundMode(TextInputLayout.BOX_BACKGROUND_OUTLINE);
		} catch (Throwable ignore) {
		}
		try {
			if (hint != null && hint.length() > 0) layout.setHint(hint);
		} catch (Throwable ignore) {
		}
	}
}
