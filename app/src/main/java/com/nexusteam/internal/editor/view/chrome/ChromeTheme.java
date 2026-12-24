package com.nexusteam.internal.editor.view.chrome;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.TypedValue;

/**
 * Theme colours + dp maths for the canvas chrome, in one place.
 *
 * <p>Every control of the chrome is built in code (no new layout / drawable / colour resource), so
 * the Material 3 theme attributes have to be resolved by hand. v5 did that in three different
 * classes with three slightly different fallbacks; this is the single copy.</p>
 */
public final class ChromeTheme {

	private ChromeTheme() {
	}

	public static int color(Context context, int attrResId, int fallback) {
		if (context == null) return fallback;
		try {
			TypedValue value = new TypedValue();
			if (context.getTheme().resolveAttribute(attrResId, value, true)) {
				if (value.resourceId != 0) {
					if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
						return context.getColor(value.resourceId);
					}
					return context.getResources().getColor(value.resourceId);
				}
				return value.data;
			}
		} catch (Throwable ignored) {
		}
		return fallback;
	}

	public static int surface(Context c) {
		return color(c, com.google.android.material.R.attr.colorSurface, 0xFF141218);
	}

	public static int surfaceLow(Context c) {
		return color(c, com.google.android.material.R.attr.colorSurfaceContainerLow, 0xFF1D1B20);
	}

	public static int surfaceHigh(Context c) {
		return color(c, com.google.android.material.R.attr.colorSurfaceContainerHigh, 0xFF2B2930);
	}

	public static int onSurface(Context c) {
		return color(c, com.google.android.material.R.attr.colorOnSurface, 0xFFE6E1E5);
	}

	public static int onSurfaceVariant(Context c) {
		return color(c, com.google.android.material.R.attr.colorOnSurfaceVariant, 0xFFCAC4D0);
	}

	public static int primary(Context c) {
		return color(c, com.google.android.material.R.attr.colorPrimary, 0xFFD0BCFF);
	}

	public static int onPrimary(Context c) {
		return color(c, com.google.android.material.R.attr.colorOnPrimary, 0xFF381E72);
	}

	public static int secondaryContainer(Context c) {
		return color(c, com.google.android.material.R.attr.colorSecondaryContainer, 0xFF4A4458);
	}

	public static int onSecondaryContainer(Context c) {
		return color(c, com.google.android.material.R.attr.colorOnSecondaryContainer, 0xFFE8DEF8);
	}

	public static int outlineVariant(Context c) {
		return color(c, com.google.android.material.R.attr.colorOutlineVariant, 0xFF49454F);
	}

	/** Rounded pill: {@code fillAttr} background, optional 1dp {@code strokeAttr} outline. */
	public static GradientDrawable pill(Context c, int fillAttr, int strokeAttr, float radiusDp) {
		GradientDrawable drawable = new GradientDrawable();
		drawable.setShape(GradientDrawable.RECTANGLE);
		drawable.setColor(color(c, fillAttr, 0xFF2B2930));
		drawable.setCornerRadius(dp(c, radiusDp));
		if (strokeAttr != 0) {
			drawable.setStroke(Math.max(1, dp(c, 1f)), color(c, strokeAttr, 0xFF49454F));
		}
		return drawable;
	}

	public static int dp(Context context, float dp) {
		if (context == null) return Math.round(dp);
		return Math.round(dp * context.getResources().getDisplayMetrics().density);
	}

	public static float density(Context context) {
		Resources res = context == null ? null : context.getResources();
		if (res == null) return 1f;
		float d = res.getDisplayMetrics().density;
		return d <= 0f ? 1f : d;
	}
}
