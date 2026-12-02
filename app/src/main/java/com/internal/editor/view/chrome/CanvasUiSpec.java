package com.nexusteam.internal.editor.view.chrome;

/**
 * One place that answers "how big should the canvas UI be on THIS screen".
 *
 * <p>The editor runs on phones (360–430dp), tablets (600–900dp) and on PC emulators /
 * Chromebooks / freeform windows (1280dp and up). Before this class every size was a constant in
 * the view code (48dp bar, 104dp palette, 16dp padding), so a tablet got a phone-sized palette and a
 * desktop window got a phone-sized settings sheet in the middle of a huge screen.</p>
 *
 * <p>Material's window size classes are used as the rule:</p>
 * <ul>
 *   <li><b>compact</b> — width &lt; 600dp: one-handed phone. Slim bar, narrow palette rail, the
 *       settings sheet slides up from the bottom and takes at most 72% of the height.</li>
 *   <li><b>medium</b> — 600–839dp: small tablet / folded phone. Taller bar, wider palette, the sheet
 *       gets 3 device columns and stays a bottom sheet.</li>
 *   <li><b>expanded</b> — 840dp and up: tablet landscape, PC emulator, resizable desktop window. The
 *       palette shows text labels, the sheet becomes a centred card (max 640dp wide) with 4 device
 *       columns, and gaps grow so nothing sticks to the window edge.</li>
 * </ul>
 *
 * <p>Pure Java (no Android imports) so every rule is unit-tested in
 * {@code tools/chrome_test/CanvasUiTest.java}.</p>
 */
public final class CanvasUiSpec {

	public static final int CLASS_COMPACT = 0;
	public static final int CLASS_MEDIUM = 1;
	public static final int CLASS_EXPANDED = 2;

	/** Material window size class breakpoints, in dp. */
	public static final int BREAKPOINT_MEDIUM_DP = 600;
	public static final int BREAKPOINT_EXPANDED_DP = 840;

	/** Material's minimum touch target; no control of this chrome may be smaller. */
	public static final int MIN_TOUCH_TARGET_DP = 48;

	/** Widest the settings sheet / dialog ever gets, however big the window is. */
	public static final int MAX_SHEET_WIDTH_DP = 640;

	private final int widthDp;
	private final int heightDp;

	private CanvasUiSpec(int widthDp, int heightDp) {
		this.widthDp = Math.max(1, widthDp);
		this.heightDp = Math.max(1, heightDp);
	}

	public static CanvasUiSpec of(int widthDp, int heightDp) {
		return new CanvasUiSpec(widthDp, heightDp);
	}

	/** Convenience for views: px + density in, spec out. */
	public static CanvasUiSpec ofPixels(int widthPx, int heightPx, float density) {
		float d = density <= 0f ? 1f : density;
		return new CanvasUiSpec(Math.round(widthPx / d), Math.round(heightPx / d));
	}

	public int widthDp() {
		return widthDp;
	}

	public int heightDp() {
		return heightDp;
	}

	public int sizeClass() {
		if (widthDp >= BREAKPOINT_EXPANDED_DP) return CLASS_EXPANDED;
		if (widthDp >= BREAKPOINT_MEDIUM_DP) return CLASS_MEDIUM;
		return CLASS_COMPACT;
	}

	public boolean isCompact() {
		return sizeClass() == CLASS_COMPACT;
	}

	public boolean isExpanded() {
		return sizeClass() == CLASS_EXPANDED;
	}

	public boolean isLandscape() {
		return widthDp > heightDp;
	}

	/** Height of the slim canvas bar above the design area. */
	public int barHeightDp() {
		switch (sizeClass()) {
			case CLASS_EXPANDED:
				return 48;
			case CLASS_MEDIUM:
				return 44;
			default:
				return 40;
		}
	}

	/**
	 * Palette rail width. On a phone the rail is deliberately narrow: every dp it gives up is a dp
	 * the design frame can use, and the frame is what the user is looking at.
	 */
	public int paletteWidthDp() {
		switch (sizeClass()) {
			case CLASS_EXPANDED:
				return 120;
			case CLASS_MEDIUM:
				return 112;
			default:
				return 96;
		}
	}

	/** Only a wide window has room for the widget names next to the palette icons. */
	public boolean paletteShowsLabels() {
		return isExpanded();
	}

	/** Columns of the device-preview grid inside the settings sheet. */
	public int deviceGridColumns() {
		switch (sizeClass()) {
			case CLASS_EXPANDED:
				return 4;
			case CLASS_MEDIUM:
				return 3;
			default:
				return 2;
		}
	}

	public int touchTargetDp() {
		return MIN_TOUCH_TARGET_DP;
	}

	/** Share of the window height the settings sheet may cover. */
	public float sheetMaxHeightFraction() {
		switch (sizeClass()) {
			case CLASS_EXPANDED:
				return 0.58f;
			case CLASS_MEDIUM:
				return 0.62f;
			default:
				// a landscape phone is short: leave the canvas visible behind the sheet
				return isLandscape() ? 0.82f : 0.72f;
		}
	}

	/** Sheet width in dp: full width on a phone, a centred card on tablet / desktop. */
	public int sheetWidthDp(int containerWidthDp) {
		int container = Math.max(240, containerWidthDp);
		int sideMargin = isCompact() ? 8 : 24;
		return Math.min(MAX_SHEET_WIDTH_DP, Math.max(240, container - sideMargin * 2));
	}

	/** Margin the design frame keeps from the canvas edge. */
	public int frameMarginDp() {
		switch (sizeClass()) {
			case CLASS_EXPANDED:
				return 16;
			case CLASS_MEDIUM:
				return 12;
			default:
				return 8;
		}
	}

	/** Vertical gap between two sections of the settings sheet. */
	public int sectionGapDp() {
		switch (sizeClass()) {
			case CLASS_EXPANDED:
				return 20;
			case CLASS_MEDIUM:
				return 16;
			default:
				return 12;
		}
	}

	public int chipHeightDp() {
		return isCompact() ? 36 : 40;
	}

	public float titleSp() {
		return isExpanded() ? 20f : 18f;
	}

	public float bodySp() {
		return isExpanded() ? 14f : 13f;
	}

	public float captionSp() {
		return isExpanded() ? 12f : 11f;
	}

	@Override
	public String toString() {
		return "CanvasUiSpec(" + widthDp + "x" + heightDp + "dp, class=" + sizeClass() + ")";
	}
}
