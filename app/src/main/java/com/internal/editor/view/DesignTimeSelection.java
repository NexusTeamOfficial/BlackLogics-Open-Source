package com.nexusteam.internal.editor.view;

import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.View;

/**
 * The blue-grey selection fill every canvas widget shows when it is picked.
 *
 * <p>Some widget classes paint it themselves in onDraw, most do not — so a selected
 * MaterialButton, Chip, Switch or TextView showed nothing at all. This applies the exact same
 * colour as a foreground layer on top of any widget, so selection looks identical everywhere
 * (LinearLayout, Button, Chip ... all get it).</p>
 */
public final class DesignTimeSelection {

	/** Same colour the container classes use (0x9599d5d0). */
	public static final int FILL = 0x9599d5d0;

	private DesignTimeSelection() {
	}

	public static void apply(View view, boolean selected) {
		if (view == null) return;
		if (Build.VERSION.SDK_INT < 23) return;   // View.setForeground needs API 23
		try {
			if (!selected) {
				view.setForeground(null);
				return;
			}
			GradientDrawable fill = new GradientDrawable();
			fill.setColor(FILL);
			view.setForeground(fill);
		} catch (Throwable ignored) {
		}
	}
}
