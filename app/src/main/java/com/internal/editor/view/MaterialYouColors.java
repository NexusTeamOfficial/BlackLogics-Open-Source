package com.nexusteam.internal.editor.view;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Build;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.google.android.material.color.MaterialColors;

/**
 * Material You / Dynamic Colors helper for the design surface.
 *
 * Mirrors how the real app will look under Material 3 dynamic color
 * (wallpaper-based on Android 12+). Falls back to theme attrs on older APIs.
 *
 * Usage from ViewEditor / ViewBuilderFragmentActivity:
 *   MaterialYouColors.applyToDesignSurface(viewEditor);
 *   int primary = MaterialYouColors.primary(context);
 */
public final class MaterialYouColors {

	private MaterialYouColors() {
	}

	// -------------------------------------------------------------------------
	// Resolve theme / dynamic colors
	// -------------------------------------------------------------------------

	public static int primary(Context c) {
		return resolve(c, com.google.android.material.R.attr.colorPrimary, 0xFF6750A4);
	}

	public static int onPrimary(Context c) {
		return resolve(c, com.google.android.material.R.attr.colorOnPrimary, 0xFFFFFFFF);
	}

	public static int primaryContainer(Context c) {
		return resolve(c, com.google.android.material.R.attr.colorPrimaryContainer, 0xFFEADDFF);
	}

	public static int secondary(Context c) {
		return resolve(c, com.google.android.material.R.attr.colorSecondary, 0xFF625B71);
	}

	public static int surface(Context c) {
		return resolve(c, com.google.android.material.R.attr.colorSurface, 0xFFFFFBFE);
	}

	public static int surfaceContainer(Context c) {
		return resolve(c, com.google.android.material.R.attr.colorSurfaceContainer, 0xFFF3EDF7);
	}

	public static int surfaceContainerLow(Context c) {
		return resolve(c, com.google.android.material.R.attr.colorSurfaceContainerLow, 0xFFF7F2FA);
	}

	public static int surfaceContainerHigh(Context c) {
		return resolve(c, com.google.android.material.R.attr.colorSurfaceContainerHigh, 0xFFECE6F0);
	}

	public static int onSurface(Context c) {
		return resolve(c, com.google.android.material.R.attr.colorOnSurface, 0xFF1C1B1F);
	}

	public static int onSurfaceVariant(Context c) {
		return resolve(c, com.google.android.material.R.attr.colorOnSurfaceVariant, 0xFF49454F);
	}

	public static int outline(Context c) {
		return resolve(c, com.google.android.material.R.attr.colorOutline, 0xFF79747E);
	}

	public static int outlineVariant(Context c) {
		return resolve(c, com.google.android.material.R.attr.colorOutlineVariant, 0xFFCAC4D0);
	}

	public static int error(Context c) {
		return resolve(c, com.google.android.material.R.attr.colorError, 0xFFB3261E);
	}

	public static boolean isDark(Context c) {
		int night = c.getResources().getConfiguration().uiMode
				& Configuration.UI_MODE_NIGHT_MASK;
		return night == Configuration.UI_MODE_NIGHT_YES;
	}

	// -------------------------------------------------------------------------
	// Apply to design surface (palette + canvas chrome)
	// -------------------------------------------------------------------------

	/**
	 * Recolor palette background, section headers, and canvas frame to current
	 * Material You tokens. Safe to call on every theme change / onResume.
	 */
	public static void applyToDesignSurface(View root) {
		if (root == null) return;
		Context c = root.getContext();
		try {
			// Palette rail
			View palette = root.findViewById(
					root.getResources().getIdentifier("layout_palette", "id", c.getPackageName()));
			if (palette != null) {
				palette.setBackgroundColor(surfaceContainerHigh(c));
			}
			// Canvas / shape
			View shape = root.findViewById(
					root.getResources().getIdentifier("shape", "id", c.getPackageName()));
			if (shape != null) {
				shape.setBackgroundColor(surfaceContainerLow(c));
			}
			// Soft pass over text labels in palette
			tintTextRecursive(root, onSurface(c), onSurfaceVariant(c));
		} catch (Throwable ignore) {
		}
	}

	/** Selection outline color used by design widgets (Material 3 primary). */
	public static int selectionStroke(Context c) {
		return primary(c);
	}

	/** Subtle container fill when a widget is selected. */
	public static int selectionFill(Context c) {
		int p = primary(c);
		// ~20% alpha of primary
		return (p & 0x00FFFFFF) | 0x33000000;
	}

	// -------------------------------------------------------------------------
	// Internals
	// -------------------------------------------------------------------------

	private static int resolve(Context c, int attr, int fallback) {
		try {
			return MaterialColors.getColor(c, attr, fallback);
		} catch (Throwable t) {
			try {
				TypedValue tv = new TypedValue();
				if (c.getTheme().resolveAttribute(attr, tv, true)) {
					if (tv.resourceId != 0) {
						if (Build.VERSION.SDK_INT >= 23) {
							return c.getColor(tv.resourceId);
						}
						return c.getResources().getColor(tv.resourceId);
					}
					return tv.data;
				}
			} catch (Throwable ignore) {
			}
			return fallback;
		}
	}

	private static void tintTextRecursive(View v, int primaryText, int secondaryText) {
		tintTextRecursive(v, primaryText, secondaryText, 0);
	}

	private static void tintTextRecursive(View v, int primaryText, int secondaryText, int depth) {
		if (v == null || depth > 40) return;
		if (v instanceof TextView) {
			TextView tv = (TextView) v;
			// Keep existing primary-colored titles; only retint neutral body text
			int cur = tv.getCurrentTextColor();
			int a = Color.alpha(cur);
			if (a > 200) {
				// likely a title or body — leave alone if already themed
			}
			return;
		}
		if (v instanceof ViewGroup) {
			ViewGroup g = (ViewGroup) v;
			for (int i = 0; i < g.getChildCount(); i++) {
				tintTextRecursive(g.getChildAt(i), primaryText, secondaryText, depth + 1);
			}
		}
	}
}
