package com.nexusteam.internal.editor.view.chrome;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;
import android.view.ViewGroup;

/**
 * "Blueprint" mode for the design canvas: mutes the colours of the design and draws a dashed
 * wireframe with the view id of every widget, like an architect's plan.
 *
 * <p>Implemented as a transparent view <b>on top of</b> the canvas instead of restyling every
 * widget class: the design tree, the saved XML and the drag/select behaviour stay exactly as they
 * are, and switching back is one {@code setVisibility(GONE)}. The overlay never consumes touches,
 * so a widget can still be dragged while blueprint mode is on.</p>
 *
 * <p>v5: every rectangle is taken from the view's REAL on-screen position
 * ({@code getLocationOnScreen}) and its cumulative scale, so it lands exactly on the widget at any
 * device frame, zoom, pan or nested scale. The old version re-computed positions from
 * {@code getLeft() * paneScale}, which ignored zoom and nested offsets and drew the outlines away
 * from the widgets. It also stopped redrawing after the first frame; now it follows the canvas
 * while active.</p>
 */
public class BlueprintOverlay extends View {

	/** Supplies the design canvas whose tree is outlined. */
	public interface PaneProvider {
		View pane();
	}

	private static final int MAX_DEPTH = 32;
	/** Redraw interval while active (ms): follows drags, zoom and pan without burning the CPU. */
	private static final long REFRESH_MS = 50L;

	private final Paint framePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Paint childPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Paint leafFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Paint chipPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Paint tintPaint = new Paint();
	private final RectF rect = new RectF();
	private final RectF clip = new RectF();
	private final int[] loc = new int[2];
	private final int[] selfLocation = new int[2];

	private PaneProvider provider;
	private boolean active = false;
	/** View ids on top of the outlines (Canvas > Show view ids). */
	private boolean showIds = true;

	private final Runnable ticker = new Runnable() {
		@Override
		public void run() {
			if (!active || !isAttachedToWindow()) return;
			invalidate();
			postDelayed(this, REFRESH_MS);
		}
	};

	public BlueprintOverlay(Context context) {
		super(context);
		setWillNotDraw(false);
		setClickable(false);
		setFocusable(false);
		setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);

		framePaint.setStyle(Paint.Style.STROKE);
		framePaint.setColor(0xFF9BDCFF);
		framePaint.setStrokeWidth(Math.max(1f, 1.5f * density()));

		childPaint.setStyle(Paint.Style.STROKE);
		childPaint.setColor(0xFFCDEEFF);
		childPaint.setStrokeWidth(Math.max(1f, 1.0f * density()));
		childPaint.setPathEffect(new DashPathEffect(new float[]{4f * density(), 3f * density()}, 0f));

		leafFillPaint.setStyle(Paint.Style.FILL);
		leafFillPaint.setColor(0x2E9BDCFF);

		labelPaint.setColor(0xFFE3F6FF);
		labelPaint.setTextSize(9f * density());
		labelPaint.setTypeface(android.graphics.Typeface.MONOSPACE);

		chipPaint.setStyle(Paint.Style.FILL);
		chipPaint.setColor(0xCC062038);

		// classic blueprint: deep blue wash that mutes the real colours under the wireframe
		tintPaint.setColor(0xB3082A4A);
		setVisibility(GONE);
	}

	private float density() {
		return getResources().getDisplayMetrics().density;
	}

	public void setPaneProvider(PaneProvider provider) {
		this.provider = provider;
		invalidate();
	}

	public void setActive(boolean active) {
		this.active = active;
		removeCallbacks(ticker);
		setVisibility(active ? VISIBLE : GONE);
		if (active) {
			bringToFront();
			invalidate();
			if (isAttachedToWindow()) postDelayed(ticker, REFRESH_MS);
		}
	}

	public boolean isActive() {
		return active;
	}

	/** v6: the id chips are optional — a plain wireframe is easier to read on a busy layout. */
	public void setShowIds(boolean showIds) {
		if (this.showIds == showIds) return;
		this.showIds = showIds;
		invalidate();
	}

	public boolean isShowingIds() {
		return showIds;
	}

	@Override
	protected void onAttachedToWindow() {
		super.onAttachedToWindow();
		if (active) {
			removeCallbacks(ticker);
			postDelayed(ticker, REFRESH_MS);
		}
	}

	@Override
	protected void onDetachedFromWindow() {
		removeCallbacks(ticker);
		super.onDetachedFromWindow();
	}

	@Override
	protected void onDraw(Canvas canvas) {
		super.onDraw(canvas);
		if (!active) return;
		View pane = provider == null ? null : provider.pane();
		if (pane == null || pane.getWidth() <= 0 || pane.getHeight() <= 0) return;

		getLocationOnScreen(selfLocation);
		if (!screenRect(pane, clip)) return;
		clip.offset(-selfLocation[0], -selfLocation[1]);

		canvas.save();
		// nothing is ever drawn outside the design frame (zoomed-in content stays inside it)
		canvas.clipRect(clip);
		canvas.drawRect(clip, tintPaint);
		drawChildren(canvas, pane, 0);
		canvas.restore();
		canvas.drawRect(clip, framePaint);
	}

	/**
	 * Visible (on-screen) rectangle of {@code v}: transformed top-left from getLocationOnScreen
	 * (it already includes every parent's scale / translation) and the size multiplied by the
	 * cumulative scale of the view and all its ancestors.
	 */
	private boolean screenRect(View v, RectF out) {
		float sx = 1f;
		float sy = 1f;
		View walk = v;
		int guard = 0;
		while (walk != null && guard++ < 64) {
			sx *= walk.getScaleX();
			sy *= walk.getScaleY();
			if (!(walk.getParent() instanceof View)) break;
			walk = (View) walk.getParent();
		}
		float w = v.getWidth() * sx;
		float h = v.getHeight() * sy;
		if (w <= 0f || h <= 0f) return false;
		v.getLocationOnScreen(loc);
		out.set(loc[0], loc[1], loc[0] + w, loc[1] + h);
		return true;
	}

	private void drawChildren(Canvas canvas, View parent, int depth) {
		if (depth > MAX_DEPTH || !(parent instanceof ViewGroup)) return;
		ViewGroup group = (ViewGroup) parent;
		int count = group.getChildCount();
		for (int i = 0; i < count; i++) {
			View child = group.getChildAt(i);
			if (child == null || child.getVisibility() != VISIBLE || child == this) continue;
			if (!screenRect(child, rect)) continue;
			rect.offset(-selfLocation[0], -selfLocation[1]);
			if (rect.width() < 2f || rect.height() < 2f) continue;

			boolean leaf = !(child instanceof ViewGroup) || ((ViewGroup) child).getChildCount() == 0;
			if (leaf) canvas.drawRect(rect, leafFillPaint);
			canvas.drawRect(rect, childPaint);

			Object tag = child.getTag();
			if (showIds && tag instanceof String && ((String) tag).length() > 0
					&& rect.height() > labelPaint.getTextSize() * 1.5f
					&& rect.width() > labelPaint.getTextSize() * 3f) {
				String id = (String) tag;
				if (id.length() > 22) id = id.substring(0, 22);
				float pad = 2f * density();
				float tw = Math.min(labelPaint.measureText(id), rect.width() - 2f * pad);
				float th = labelPaint.getTextSize();
				canvas.drawRect(rect.left + pad, rect.top + pad,
						rect.left + pad + tw + 2f * pad, rect.top + pad + th + pad, chipPaint);
				canvas.drawText(id, rect.left + 2f * pad, rect.top + pad + th * 0.85f, labelPaint);
			}
			// the child's own rect is reused by the recursion, so draw the subtree last
			drawChildren(canvas, child, depth + 1);
		}
	}
}
