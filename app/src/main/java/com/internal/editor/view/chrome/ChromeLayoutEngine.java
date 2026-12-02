package com.nexusteam.internal.editor.view.chrome;

/**
 * Where the canvas chrome (device switcher, zoom pill, blueprint toggle, RUN bar) goes.
 *
 * <p>This is the answer to "positions are wrong": every control used to be pinned with fixed
 * margins, so on a small phone the zoom pill sat under the properties panel, the RUN bar covered
 * the drop area and the tooltips pointed at empty space. The engine places all four controls from
 * the real numbers it is given — canvas size, window insets, palette width and the height the
 * properties panel currently covers — and guarantees three rules:</p>
 *
 * <ol>
 *   <li>a visible control never leaves the safe area (insets + margin + reserved bands);</li>
 *   <li>two visible controls never overlap — the start column stacks above the end column instead;
 *       when there is no room left the control is reported hidden, never placed on top of another;</li>
 *   <li>the RUN bar keeps the bottom-end corner (thumb reach) and the device switcher the top
 *       centre, as long as the canvas is wide enough for them.</li>
 * </ol>
 *
 * <p>Pure Java (no Android imports) so the rules can be unit-tested — see
 * {@code tools/chrome_test/ChromeLayoutEngineTest.java} in the delivered zip.</p>
 */
public final class ChromeLayoutEngine {

	public static final int SLOT_DEVICE = 0;
	public static final int SLOT_ZOOM = 1;
	public static final int SLOT_BLUEPRINT = 2;
	public static final int SLOT_RUN = 3;
	public static final int SLOT_COUNT = 4;

	private ChromeLayoutEngine() {
	}

	/** Window insets in px (status bar, nav bar, cutout, IME when it is open). */
	public static final class Insets {
		public int left;
		public int top;
		public int right;
		public int bottom;

		public Insets() {
		}

		public Insets(int left, int top, int right, int bottom) {
			set(left, top, right, bottom);
		}

		public void set(int left, int top, int right, int bottom) {
			this.left = Math.max(0, left);
			this.top = Math.max(0, top);
			this.right = Math.max(0, right);
			this.bottom = Math.max(0, bottom);
		}

		@Override
		public String toString() {
			return "Insets(" + left + "," + top + "," + right + "," + bottom + ")";
		}
	}

	/** Plain integer rectangle. */
	public static final class Box {
		public int left;
		public int top;
		public int right;
		public int bottom;

		public Box() {
		}

		public Box(int left, int top, int right, int bottom) {
			set(left, top, right, bottom);
		}

		public void set(int left, int top, int right, int bottom) {
			this.left = left;
			this.top = top;
			this.right = right;
			this.bottom = bottom;
		}

		public void set(Box other) {
			set(other.left, other.top, other.right, other.bottom);
		}

		public int width() {
			return right - left;
		}

		public int height() {
			return bottom - top;
		}

		public boolean isEmpty() {
			return width() <= 0 || height() <= 0;
		}

		public boolean intersects(Box other) {
			if (other == null) return false;
			return left < other.right && other.left < right
					&& top < other.bottom && other.top < bottom;
		}

		public boolean inside(int l, int t, int r, int b) {
			return left >= l && top >= t && right <= r && bottom <= b;
		}

		@Override
		public String toString() {
			return "[" + left + "," + top + " " + width() + "x" + height() + "]";
		}
	}

	/** Everything the engine needs to know before it can place the controls. */
	public static final class Spec {
		public int containerWidth;
		public int containerHeight;
		public final Insets insets = new Insets();
		/** Free space kept between a control and the canvas edge. */
		public int margin;
		/** Free space kept between two stacked controls. */
		public int gap;
		/** px the properties panel currently covers at the bottom of the canvas (0 when hidden). */
		public int bottomReserved;
		/** px reserved at the top (selection strip, banner). */
		public int topReserved;
		/** Below this canvas width the chrome collapses to the RUN bar only. */
		public int minWidth = 240;

		public final int[] width = new int[SLOT_COUNT];
		public final int[] height = new int[SLOT_COUNT];
		public final boolean[] wantsVisible = new boolean[SLOT_COUNT];

		public Spec() {
		}

		/** Declares one control's measured size. A 0 size means "not shown". */
		public void size(int slot, int widthPx, int heightPx) {
			if (slot < 0 || slot >= SLOT_COUNT) return;
			width[slot] = Math.max(0, widthPx);
			height[slot] = Math.max(0, heightPx);
			wantsVisible[slot] = width[slot] > 0 && height[slot] > 0;
		}

		public void hide(int slot) {
			if (slot < 0 || slot >= SLOT_COUNT) return;
			wantsVisible[slot] = false;
		}
	}

	/** Where each control ended up, plus why. */
	public static final class Result {
		public final Box[] boxes = new Box[SLOT_COUNT];
		public final boolean[] visible = new boolean[SLOT_COUNT];

		/** True when the control had to move above the end column to stay clear of it. */
		public boolean zoomStacked;
		public boolean deviceHidden;
		public boolean zoomHidden;
		public boolean blueprintHidden;
		public boolean runHidden;

		public Result() {
			for (int i = 0; i < SLOT_COUNT; i++) {
				boxes[i] = new Box();
				visible[i] = false;
			}
		}

		public Box box(int slot) {
			return (slot >= 0 && slot < SLOT_COUNT) ? boxes[slot] : new Box();
		}

		public boolean isVisible(int slot) {
			return slot >= 0 && slot < SLOT_COUNT && visible[slot];
		}

		/** Debug dump used by the unit test failure messages. */
		public String describe() {
			StringBuilder sb = new StringBuilder();
			String[] names = {"device", "zoom", "blueprint", "run"};
			for (int i = 0; i < SLOT_COUNT; i++) {
				if (i > 0) sb.append(' ');
				sb.append(names[i]).append('=');
				sb.append(visible[i] ? boxes[i].toString() : "hidden");
			}
			return sb.toString();
		}
	}

	public static Result compute(Spec spec) {
		Result result = new Result();
		if (spec == null) return result;

		int safeLeft = spec.insets.left + spec.margin;
		int safeTop = spec.insets.top + spec.topReserved + spec.margin;
		int safeRight = spec.containerWidth - spec.insets.right - spec.margin;
		int safeBottom = spec.containerHeight - spec.insets.bottom - spec.bottomReserved - spec.margin;

		int availableWidth = safeRight - safeLeft;
		int availableHeight = safeBottom - safeTop;
		if (availableWidth <= 0 || availableHeight <= 0) {
			result.deviceHidden = spec.wantsVisible[SLOT_DEVICE];
			result.zoomHidden = spec.wantsVisible[SLOT_ZOOM];
			result.blueprintHidden = spec.wantsVisible[SLOT_BLUEPRINT];
			result.runHidden = spec.wantsVisible[SLOT_RUN];
			return result;
		}

		boolean collapsed = availableWidth < spec.minWidth;

		// ---- end column: RUN (bottom), blueprint above it -------------------
		int endLeft = safeRight;
		int cursor = safeBottom;
		/** the row above RUN — the zoom pill shares that row when it is too wide for the bottom row. */
		int secondRowBottom = -1;
		int secondRowLeft = -1;
		if (spec.wantsVisible[SLOT_RUN]) {
			if (placeInEndColumn(spec, result, SLOT_RUN, safeRight, cursor, availableWidth,
					availableHeight, safeTop)) {
				endLeft = Math.min(endLeft, result.boxes[SLOT_RUN].left);
				cursor = result.boxes[SLOT_RUN].top - spec.gap;
			} else {
				result.runHidden = true;
			}
		}
		if (spec.wantsVisible[SLOT_BLUEPRINT]) {
			if (collapsed) {
				result.blueprintHidden = true;
			} else if (placeInEndColumn(spec, result, SLOT_BLUEPRINT, safeRight, cursor,
					availableWidth, availableHeight, safeTop)) {
				endLeft = Math.min(endLeft, result.boxes[SLOT_BLUEPRINT].left);
				secondRowBottom = result.boxes[SLOT_BLUEPRINT].bottom;
				secondRowLeft = result.boxes[SLOT_BLUEPRINT].left;
				cursor = result.boxes[SLOT_BLUEPRINT].top - spec.gap;
			} else {
				result.blueprintHidden = true;
			}
		}
		int endColumnTop = cursor;

		// ---- start column: zoom pill ---------------------------------------
		if (spec.wantsVisible[SLOT_ZOOM]) {
			if (collapsed) {
				result.zoomHidden = true;
			} else {
				int width = Math.min(spec.width[SLOT_ZOOM], availableWidth);
				int height = Math.min(spec.height[SLOT_ZOOM], availableHeight);
				int widthBesideEndColumn = endLeft - spec.gap - safeLeft;
				boolean placed = false;
				if (width <= widthBesideEndColumn && safeBottom - height >= safeTop) {
					result.boxes[SLOT_ZOOM].set(safeLeft, safeBottom - height, safeLeft + width, safeBottom);
					placed = !collides(result, SLOT_ZOOM);
				}
				if (!placed && secondRowBottom > 0) {
					// no room beside RUN, but the row above it (blueprint) is free on the start side
					int bottom = secondRowBottom;
					int widthBesideSecondRow = secondRowLeft - spec.gap - safeLeft;
					if (width <= widthBesideSecondRow && bottom - height >= safeTop) {
						result.boxes[SLOT_ZOOM].set(safeLeft, bottom - height, safeLeft + width, bottom);
						placed = !collides(result, SLOT_ZOOM);
					}
				}
				if (!placed) {
					// last resort: stack above the whole end column
					int stackBottom = endColumnTop;
					if (stackBottom - height >= safeTop) {
						result.boxes[SLOT_ZOOM].set(safeLeft, stackBottom - height, safeLeft + width, stackBottom);
						placed = !collides(result, SLOT_ZOOM);
						result.zoomStacked = placed;
					}
				}
				if (placed) {
					result.visible[SLOT_ZOOM] = true;
				} else {
					result.zoomHidden = true;
				}
			}
		}

		// ---- device switcher: top centre -----------------------------------
		if (spec.wantsVisible[SLOT_DEVICE]) {
			if (collapsed) {
				result.deviceHidden = true;
			} else {
				int width = Math.min(spec.width[SLOT_DEVICE], availableWidth);
				int height = Math.min(spec.height[SLOT_DEVICE], availableHeight);
				int left = safeLeft + (availableWidth - width) / 2;
				result.boxes[SLOT_DEVICE].set(left, safeTop, left + width, safeTop + height);
				if (collides(result, SLOT_DEVICE)) {
					// nothing else may sit in the top band, but if it does, hide rather than overlap
					result.deviceHidden = true;
				} else {
					result.visible[SLOT_DEVICE] = true;
				}
			}
		}

		return result;
	}

	private static boolean placeInEndColumn(Spec spec, Result result, int slot, int safeRight,
			int cursor, int availableWidth, int availableHeight, int safeTop) {
		int width = Math.min(spec.width[slot], availableWidth);
		int height = Math.min(spec.height[slot], availableHeight);
		if (width <= 0 || height <= 0) return false;
		if (cursor - height < safeTop) return false;
		result.boxes[slot].set(safeRight - width, cursor - height, safeRight, cursor);
		if (collides(result, slot)) return false;
		result.visible[slot] = true;
		return true;
	}

	/** True when the candidate box overlaps a control that is already placed. */
	private static boolean collides(Result result, int slot) {
		Box candidate = result.boxes[slot];
		for (int other = 0; other < SLOT_COUNT; other++) {
			if (other == slot) continue;
			if (!result.visible[other]) continue;
			if (candidate.intersects(result.boxes[other])) return true;
		}
		return false;
	}
}
