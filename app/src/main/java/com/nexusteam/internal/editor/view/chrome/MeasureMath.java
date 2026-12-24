package com.nexusteam.internal.editor.view.chrome;

/**
 * Pure-Java helpers for {@link MeasureOverlay} (size labels, margin/padding bands, small-touch-target
 * check). Kept free of Android classes so the rules can be unit-tested without an emulator.
 * Java 7 only.
 */
public final class MeasureMath {

	/** Android accessibility guideline: a tappable widget should be at least 48 x 48 dp. */
	public static final int MIN_TOUCH_DP = 48;
	/**
	 * Material components (MaterialButton, Chip, FAB ...) enlarge their own touch area, so their
	 * visible size may go down to 40dp without a warning. Heuristic, change here if you disagree.
	 */
	public static final int MIN_TOUCH_DP_MATERIAL = 40;

	private static final String MATERIAL_PREFIX = "com.google.android.material.";

	private MeasureMath() {
	}

	/** Pixels to dp. A broken density (0 / negative) is treated as 1. */
	public static float pxToDp(float px, float density) {
		if (density <= 0f) density = 1f;
		return px / density;
	}

	/** Whole dp, rounded half up, never negative. */
	public static int roundDp(float px, float density) {
		int value = Math.round(pxToDp(px, density));
		return value < 0 ? 0 : value;
	}

	/** {@code "120×48"} — width x height in dp. */
	public static String sizeLabel(int widthPx, int heightPx, float density) {
		return roundDp(widthPx, density) + "\u00D7" + roundDp(heightPx, density);
	}

	/** Smallest side (dp) a tappable view of this class may have before it is flagged. */
	public static int minTouchDp(String className) {
		if (className != null && className.startsWith(MATERIAL_PREFIX)) {
			return MIN_TOUCH_DP_MATERIAL;
		}
		return MIN_TOUCH_DP;
	}

	/** True when width or height (in dp, rounded) is below {@code minDp}. */
	public static boolean isTooSmall(int widthPx, int heightPx, float density, int minDp) {
		return roundDp(widthPx, density) < minDp || roundDp(heightPx, density) < minDp;
	}

	/** Chip text for a flagged widget, e.g. {@code "! 36×36 < 48"}. */
	public static String touchLabel(int widthPx, int heightPx, float density, int minDp) {
		return "! " + sizeLabel(widthPx, heightPx, density) + " < " + minDp;
	}

	/** A margin / padding value is only drawn when it is a positive size. */
	public static float band(int valuePx, float scale) {
		if (valuePx <= 0 || scale <= 0f) return 0f;
		return valuePx * scale;
	}
}
