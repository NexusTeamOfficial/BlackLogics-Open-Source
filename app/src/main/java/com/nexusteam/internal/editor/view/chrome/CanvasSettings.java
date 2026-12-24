package com.nexusteam.internal.editor.view.chrome;

/**
 * Everything the canvas chrome remembers, in one object.
 *
 * <p>v5 kept the state in three places (a switch inside {@link CanvasChrome}, the device id in
 * {@link CanvasChromePrefs} and the zoom inside the frame view), so the settings dialog could not
 * show the truth and "reset canvas" was impossible. This class is the single source of truth: the
 * sheet edits a {@link #copy()} and hands it back through
 * {@link CanvasChrome#apply(CanvasSettings, boolean)}, which applies it, persists it and tells the
 * host once.</p>
 *
 * <p>Pure Java: {@link #toStorage()} / {@link #fromStorage(String)} are the whole persistence
 * format, so the round trip is unit-tested without Android.</p>
 */
public final class CanvasSettings {

	/** Frame is scaled down until the whole device fits the canvas (old behaviour). */
	public static final int FIT_MODE_FIT = 0;
	/** Frame is drawn at a readable size and the user pans — good on a small phone. */
	public static final int FIT_MODE_READABLE = 1;

	public static final int MIN_SIZE_DP = 240;
	public static final int MAX_WIDTH_DP = 2000;
	public static final int MAX_HEIGHT_DP = 2400;

	private static final String KEY_PROFILE = "profile";
	private static final String KEY_CUSTOM_W = "cw";
	private static final String KEY_CUSTOM_H = "ch";
	private static final String KEY_BLUEPRINT = "bp";
	private static final String KEY_SHOW_IDS = "ids";
	private static final String KEY_GRID = "grid";
	private static final String KEY_GRID_STEP = "step";
	private static final String KEY_RULERS = "rul";
	private static final String KEY_SAFE_AREA = "safe";
	private static final String KEY_FIT_MODE = "fit";
	private static final String KEY_HINTS = "hints";
	private static final String KEY_TOUCH_ZOOM = "tzoom";
	private static final String KEY_SIZE_LABELS = "sz";
	private static final String KEY_SPACING = "sp";
	private static final String KEY_TOUCH_CHECK = "tc";
	private static final String KEY_WRAP_CHIP = "wc";
	private static final String KEY_NIGHT = "night";
	private static final String KEY_ANIM = "anim";

	/** Persisted device id (may carry the {@code #land} landscape suffix). */
	public String profileId = "phone_s";
	public int customWidthDp = 412;
	public int customHeightDp = 915;

	public boolean blueprint = false;
	/** View ids on top of the blueprint outlines. */
	public boolean showIds = true;
	public boolean grid = false;
	public int gridStepDp = 8;
	public boolean rulers = false;
	public boolean safeArea = false;
	public int fitMode = FIT_MODE_FIT;
	/** Empty-canvas hint ("drag a widget here") — shown until the first widget is added. */
	public boolean hints = true;
	/**
	 * Two-finger pinch zoom / pan on the design canvas. <b>Default off</b>: a pinch used to fight
	 * with widget drag, and most people edit at fit size. User choice hai — Canvas popup se on.
	 */
	public boolean touchZoom = false;
	/** Every widget shows its size in dp (MeasureOverlay). */
	public boolean sizeLabels = false;
	/** Margin (orange) and padding (green) bands on every widget (MeasureOverlay). */
	public boolean spacing = false;
	/** Red outline on tappable widgets smaller than the accessibility minimum (MeasureOverlay). */
	public boolean touchCheck = false;
	/** Floating "Wrap" chip on the selected widget (SelectionChip). */
	public boolean wrapChip = false;
	/**
	 * Draw the previewed screen in the dark (night) palette instead of the light one. The canvas
	 * widgets are rebuilt with a night {@link android.content.Context}, so Material colours,
	 * text colours and the screen background all come from the same theme.
	 */
	public boolean nightPreview = false;
	/**
	 * Play the entrance motion of a screen / a dropped widget (see
	 * {@code com.nexusteam.internal.editor.view.PreviewAnimation}). Preview only.
	 */
	public boolean animatePreview = false;

	public CanvasSettings() {
	}

	public CanvasSettings copy() {
		CanvasSettings out = new CanvasSettings();
		out.profileId = profileId;
		out.customWidthDp = customWidthDp;
		out.customHeightDp = customHeightDp;
		out.blueprint = blueprint;
		out.showIds = showIds;
		out.grid = grid;
		out.gridStepDp = gridStepDp;
		out.rulers = rulers;
		out.safeArea = safeArea;
		out.fitMode = fitMode;
		out.hints = hints;
		out.touchZoom = touchZoom;
		out.sizeLabels = sizeLabels;
		out.spacing = spacing;
		out.touchCheck = touchCheck;
		out.wrapChip = wrapChip;
		out.nightPreview = nightPreview;
		out.animatePreview = animatePreview;
		return out;
	}

	/** The frame this settings object describes. Never null. */
	public CanvasDeviceProfile profile() {
		if (isCustomFrame()) {
			return CanvasDeviceProfile.custom(customWidthDp, customHeightDp);
		}
		return CanvasDeviceProfile.byId(profileId);
	}

	/** True when the frame is a free width x height instead of a preset. */
	public boolean isCustomFrame() {
		return "custom".equals(profileId)
				|| (profileId != null && profileId.startsWith("custom"));
	}

	/**
	 * Orientation of the frame. A custom frame has no preset flag, so it is landscape when it is
	 * wider than it is tall — exactly what the user typed.
	 */
	public boolean isLandscape() {
		if (isCustomFrame()) return customWidthDp > customHeightDp;
		return profile().isLandscape();
	}

	public CanvasSettings withProfile(CanvasDeviceProfile profile) {
		if (profile == null) return this;
		if (profile.isCustom()) {
			profileId = "custom";
			customWidthDp = profile.widthDp();
			customHeightDp = profile.heightDp();
		} else {
			profileId = profile.persistId();
		}
		return this;
	}

	/**
	 * Portrait / landscape. A preset keeps its dp size and only flips the flag (the preset keeps its
	 * name); a custom frame simply swaps the two numbers the user typed.
	 */
	public CanvasSettings withLandscape(boolean landscape) {
		if (isLandscape() == landscape) return this;
		if (isCustomFrame()) {
			int width = customWidthDp;
			customWidthDp = customHeightDp;
			customHeightDp = width;
			return this;
		}
		return withProfile(profile().rotated());
	}

	/** Defaults again, but keeps the device the developer is working on. */
	public CanvasSettings resetOptions() {
		CanvasSettings out = new CanvasSettings();
		out.profileId = profileId;
		out.customWidthDp = customWidthDp;
		out.customHeightDp = customHeightDp;
		return out;
	}

	public boolean sameAs(CanvasSettings other) {
		if (other == null) return false;
		return eq(profileId, other.profileId)
				&& customWidthDp == other.customWidthDp
				&& customHeightDp == other.customHeightDp
				&& blueprint == other.blueprint
				&& showIds == other.showIds
				&& grid == other.grid
				&& gridStepDp == other.gridStepDp
				&& rulers == other.rulers
				&& safeArea == other.safeArea
				&& fitMode == other.fitMode
				&& hints == other.hints
				&& touchZoom == other.touchZoom
				&& sizeLabels == other.sizeLabels
				&& spacing == other.spacing
				&& touchCheck == other.touchCheck
				&& wrapChip == other.wrapChip
				&& nightPreview == other.nightPreview
				&& animatePreview == other.animatePreview;
	}

	private static boolean eq(String a, String b) {
		return a == null ? b == null : a.equals(b);
	}

	/** Flat {@code key=value;key=value} text — one line in SharedPreferences. */
	public String toStorage() {
		StringBuilder sb = new StringBuilder();
		sb.append(KEY_PROFILE).append('=').append(profileId == null ? "" : profileId);
		sb.append(';').append(KEY_CUSTOM_W).append('=').append(customWidthDp);
		sb.append(';').append(KEY_CUSTOM_H).append('=').append(customHeightDp);
		sb.append(';').append(KEY_BLUEPRINT).append('=').append(blueprint ? 1 : 0);
		sb.append(';').append(KEY_SHOW_IDS).append('=').append(showIds ? 1 : 0);
		sb.append(';').append(KEY_GRID).append('=').append(grid ? 1 : 0);
		sb.append(';').append(KEY_GRID_STEP).append('=').append(gridStepDp);
		sb.append(';').append(KEY_RULERS).append('=').append(rulers ? 1 : 0);
		sb.append(';').append(KEY_SAFE_AREA).append('=').append(safeArea ? 1 : 0);
		sb.append(';').append(KEY_FIT_MODE).append('=').append(fitMode);
		sb.append(';').append(KEY_HINTS).append('=').append(hints ? 1 : 0);
		sb.append(';').append(KEY_TOUCH_ZOOM).append('=').append(touchZoom ? 1 : 0);
		sb.append(';').append(KEY_SIZE_LABELS).append('=').append(sizeLabels ? 1 : 0);
		sb.append(';').append(KEY_SPACING).append('=').append(spacing ? 1 : 0);
		sb.append(';').append(KEY_TOUCH_CHECK).append('=').append(touchCheck ? 1 : 0);
		sb.append(';').append(KEY_WRAP_CHIP).append('=').append(wrapChip ? 1 : 0);
		sb.append(';').append(KEY_NIGHT).append('=').append(nightPreview ? 1 : 0);
		sb.append(';').append(KEY_ANIM).append('=').append(animatePreview ? 1 : 0);
		return sb.toString();
	}

	/** Never throws: a broken or empty value gives defaults. */
	public static CanvasSettings fromStorage(String raw) {
		CanvasSettings out = new CanvasSettings();
		if (raw == null || raw.trim().length() == 0) return out;
		String[] parts = raw.split(";");
		for (int i = 0; i < parts.length; i++) {
			String part = parts[i];
			if (part == null) continue;
			int split = part.indexOf('=');
			if (split <= 0) continue;
			String key = part.substring(0, split).trim();
			String value = part.substring(split + 1).trim();
			try {
				if (KEY_PROFILE.equals(key)) {
					if (value.length() > 0) out.profileId = value;
				} else if (KEY_CUSTOM_W.equals(key)) {
					out.customWidthDp = clamp(parse(value, out.customWidthDp),
							MIN_SIZE_DP, MAX_WIDTH_DP);
				} else if (KEY_CUSTOM_H.equals(key)) {
					out.customHeightDp = clamp(parse(value, out.customHeightDp),
							MIN_SIZE_DP, MAX_HEIGHT_DP);
				} else if (KEY_BLUEPRINT.equals(key)) {
					out.blueprint = parse(value, 0) != 0;
				} else if (KEY_SHOW_IDS.equals(key)) {
					out.showIds = parse(value, 1) != 0;
				} else if (KEY_GRID.equals(key)) {
					out.grid = parse(value, 0) != 0;
				} else if (KEY_GRID_STEP.equals(key)) {
					out.gridStepDp = normalizeStep(parse(value, 8));
				} else if (KEY_RULERS.equals(key)) {
					out.rulers = parse(value, 0) != 0;
				} else if (KEY_SAFE_AREA.equals(key)) {
					out.safeArea = parse(value, 0) != 0;
				} else if (KEY_FIT_MODE.equals(key)) {
					out.fitMode = parse(value, FIT_MODE_FIT) == FIT_MODE_READABLE
							? FIT_MODE_READABLE : FIT_MODE_FIT;
				} else if (KEY_HINTS.equals(key)) {
					out.hints = parse(value, 1) != 0;
				} else if (KEY_TOUCH_ZOOM.equals(key)) {
					out.touchZoom = parse(value, 0) != 0;
				} else if (KEY_SIZE_LABELS.equals(key)) {
					out.sizeLabels = parse(value, 0) != 0;
				} else if (KEY_SPACING.equals(key)) {
					out.spacing = parse(value, 0) != 0;
				} else if (KEY_TOUCH_CHECK.equals(key)) {
					out.touchCheck = parse(value, 0) != 0;
				} else if (KEY_WRAP_CHIP.equals(key)) {
					out.wrapChip = parse(value, 0) != 0;
				} else if (KEY_NIGHT.equals(key)) {
					out.nightPreview = parse(value, 0) != 0;
				} else if (KEY_ANIM.equals(key)) {
					out.animatePreview = parse(value, 0) != 0;
				}
			} catch (Throwable ignored) {
				// one bad pair must not lose the rest of the settings
			}
		}
		return out;
	}

	/** Only 4, 8 and 16dp grids exist in the picker. */
	public static int normalizeStep(int stepDp) {
		if (stepDp <= 4) return 4;
		if (stepDp <= 8) return 8;
		return 16;
	}

	private static int parse(String value, int fallback) {
		try {
			return Integer.parseInt(value);
		} catch (Throwable ignored) {
			return fallback;
		}
	}

	private static int clamp(int value, int min, int max) {
		return Math.max(min, Math.min(max, value));
	}
}
