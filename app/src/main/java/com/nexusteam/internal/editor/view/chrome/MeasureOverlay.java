package com.nexusteam.internal.editor.view.chrome;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.ImageButton;
import android.widget.Spinner;

/**
 * Three "measure" helpers for the design canvas, drawn on a transparent view ABOVE the design:
 *
 * <ul>
 * <li><b>Size labels</b> - every widget shows its real size in dp ({@code 120x48}).</li>
 * <li><b>Spacing</b> - margin is painted orange outside the widget, padding green inside it, so
 * "why is there a gap here?" is answered without opening the property panel.</li>
 * <li><b>Touch-target check</b> - a tappable widget smaller than the accessibility minimum gets a
 * red dashed outline and a chip with its size (see {@link MeasureMath}).</li>
 * </ul>
 *
 * <p>Same approach as {@link BlueprintOverlay}: nothing in the design tree or the saved XML
 * changes, the overlay never takes touches, and switching a mode off is one
 * {@code setVisibility(GONE)}. Every rectangle is taken from the view's real on-screen position and
 * its cumulative scale, so it stays on the widget at any device frame, zoom or pan.</p>
 *
 * <p>Java 7 only: no lambdas, no method references, no default methods.</p>
 */
public class MeasureOverlay extends View {

	/** Supplies the design canvas whose tree is measured. */
	public interface PaneProvider {
		View pane();
	}

	private static final int MAX_DEPTH = 32;
	/** Redraw interval while a mode is on (ms): follows drags, zoom and pan cheaply. */
	private static final long REFRESH_MS = 80L;

	private static final int COLOR_MARGIN = 0x66FF9800;
	private static final int COLOR_PADDING = 0x6643A047;
	private static final int COLOR_WARN = 0xFFE53935;

	private final Paint marginPaint = new Paint();
	private final Paint paddingPaint = new Paint();
	private final Paint warnStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Paint warnChip = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Paint sizeChip = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final RectF rect = new RectF();
	private final RectF clip = new RectF();
	private final int[] loc = new int[2];
	private final int[] selfLocation = new int[2];

	private PaneProvider provider;
	private boolean sizeLabels = false;
	private boolean spacing = false;
	private boolean touchCheck = false;

	private final Runnable ticker = new Runnable() {
		@Override
		public void run() {
			if (!anyMode() || !isAttachedToWindow()) return;
			invalidate();
			postDelayed(this, REFRESH_MS);
		}
	};

	public MeasureOverlay(Context context) {
		super(context);
		setWillNotDraw(false);
		setClickable(false);
		setFocusable(false);
		setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);

		marginPaint.setStyle(Paint.Style.FILL);
		marginPaint.setColor(COLOR_MARGIN);
		paddingPaint.setStyle(Paint.Style.FILL);
		paddingPaint.setColor(COLOR_PADDING);

		float d = density();
		warnStroke.setStyle(Paint.Style.STROKE);
		warnStroke.setColor(COLOR_WARN);
		warnStroke.setStrokeWidth(Math.max(1f, 1.5f * d));
		warnStroke.setPathEffect(new DashPathEffect(new float[]{4f * d, 3f * d}, 0f));

		warnChip.setStyle(Paint.Style.FILL);
		warnChip.setColor(COLOR_WARN);
		sizeChip.setStyle(Paint.Style.FILL);
		sizeChip.setColor(0xCC202124);

		textPaint.setColor(0xFFFFFFFF);
		textPaint.setTextSize(9f * d);
		textPaint.setTypeface(Typeface.MONOSPACE);

		setVisibility(GONE);
	}

	private float density() {
		return getResources().getDisplayMetrics().density;
	}

	public void setPaneProvider(PaneProvider provider) {
		this.provider = provider;
		invalidate();
	}

	/** Switches the three helpers; the overlay hides itself when all of them are off. */
	public void setModes(boolean sizeLabels, boolean spacing, boolean touchCheck) {
		this.sizeLabels = sizeLabels;
		this.spacing = spacing;
		this.touchCheck = touchCheck;
		removeCallbacks(ticker);
		boolean on = anyMode();
		setVisibility(on ? VISIBLE : GONE);
		if (on) {
			bringToFront();
			invalidate();
			if (isAttachedToWindow()) postDelayed(ticker, REFRESH_MS);
		}
	}

	public boolean anyMode() {
		return sizeLabels || spacing || touchCheck;
	}

	@Override
	protected void onAttachedToWindow() {
		super.onAttachedToWindow();
		if (anyMode()) {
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
		if (!anyMode()) return;
		View pane = provider == null ? null : provider.pane();
		if (pane == null || pane.getWidth() <= 0 || pane.getHeight() <= 0) return;

		getLocationOnScreen(selfLocation);
		if (!screenRect(pane, clip)) return;
		clip.offset(-selfLocation[0], -selfLocation[1]);

		canvas.save();
		// nothing is drawn outside the design frame
		canvas.clipRect(clip);
		drawChildren(canvas, pane, 0);
		canvas.restore();
	}

	/** Visible (on-screen) rectangle of {@code v}, including every ancestor's scale. */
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
			if (child.getWidth() <= 0 || child.getHeight() <= 0) continue;
			if (!screenRect(child, rect)) continue;
			rect.offset(-selfLocation[0], -selfLocation[1]);
			float scale = rect.width() / child.getWidth();

			if (spacing) drawSpacing(canvas, child, scale);
			if (touchCheck) drawTouchWarning(canvas, child);
			if (sizeLabels) drawSizeLabel(canvas, child);

			// rect is shared, so the subtree is drawn after everything that needs this view's rect
			drawChildren(canvas, child, depth + 1);
		}
	}

	/** Margin (orange) outside the widget, padding (green) inside it. */
	private void drawSpacing(Canvas canvas, View child, float scale) {
		float ml = 0f;
		float mt = 0f;
		float mr = 0f;
		float mb = 0f;
		ViewGroup.LayoutParams lp = child.getLayoutParams();
		if (lp instanceof ViewGroup.MarginLayoutParams) {
			ViewGroup.MarginLayoutParams m = (ViewGroup.MarginLayoutParams) lp;
			ml = MeasureMath.band(m.leftMargin, scale);
			mt = MeasureMath.band(m.topMargin, scale);
			mr = MeasureMath.band(m.rightMargin, scale);
			mb = MeasureMath.band(m.bottomMargin, scale);
		}
		float l = rect.left;
		float t = rect.top;
		float r = rect.right;
		float b = rect.bottom;

		fill(canvas, l - ml, t - mt, r + mr, t, marginPaint);          // top, full width
		fill(canvas, l - ml, b, r + mr, b + mb, marginPaint);          // bottom, full width
		fill(canvas, l - ml, t, l, b, marginPaint);                    // left
		fill(canvas, r, t, r + mr, b, marginPaint);                    // right

		float pl = MeasureMath.band(child.getPaddingLeft(), scale);
		float pt = MeasureMath.band(child.getPaddingTop(), scale);
		float pr = MeasureMath.band(child.getPaddingRight(), scale);
		float pb = MeasureMath.band(child.getPaddingBottom(), scale);

		fill(canvas, l, t, r, t + pt, paddingPaint);                   // top, full width
		fill(canvas, l, b - pb, r, b, paddingPaint);                   // bottom, full width
		fill(canvas, l, t + pt, l + pl, b - pb, paddingPaint);         // left
		fill(canvas, r - pr, t + pt, r, b - pb, paddingPaint);         // right
	}

	private void fill(Canvas canvas, float l, float t, float r, float b, Paint paint) {
		if (r <= l || b <= t) return;
		canvas.drawRect(l, t, r, b, paint);
	}

	/** Size chip in the bottom-right corner, only when it fits inside the widget. */
	private void drawSizeLabel(Canvas canvas, View child) {
		String text = MeasureMath.sizeLabel(child.getWidth(), child.getHeight(), density());
		float pad = 2f * density();
		float th = textPaint.getTextSize();
		float tw = textPaint.measureText(text);
		if (rect.width() < tw + 4f * pad || rect.height() < th * 1.6f + 2f * pad) return;
		float right = rect.right - pad;
		float bottom = rect.bottom - pad;
		canvas.drawRect(right - tw - 2f * pad, bottom - th - pad, right, bottom, sizeChip);
		canvas.drawText(text, right - tw - pad, bottom - pad - th * 0.15f, textPaint);
	}

	private void drawTouchWarning(Canvas canvas, View child) {
		if (!isTappable(child)) return;
		float d = density();
		int minDp = MeasureMath.minTouchDp(child.getClass().getName());
		if (!MeasureMath.isTooSmall(child.getWidth(), child.getHeight(), d, minDp)) return;

		canvas.drawRect(rect, warnStroke);

		String text = MeasureMath.touchLabel(child.getWidth(), child.getHeight(), d, minDp);
		float pad = 2f * d;
		float th = textPaint.getTextSize();
		float tw = textPaint.measureText(text);
		float chipH = th + pad;
		// above the widget, right aligned; below it when the top edge of the frame is too close
		float top = rect.top - chipH - pad;
		if (top < clip.top) top = rect.bottom + pad;
		float right = Math.min(Math.max(rect.right, clip.left + tw + 3f * pad), clip.right);
		canvas.drawRect(right - tw - 2f * pad, top, right, top + chipH, warnChip);
		canvas.drawText(text, right - tw - pad, top + th * 0.85f, textPaint);
	}

	/** Buttons, check boxes, switches, image buttons, spinners, or anything marked clickable. */
	private static boolean isTappable(View v) {
		return v instanceof Button
				|| v instanceof CompoundButton
				|| v instanceof ImageButton
				|| v instanceof Spinner
				|| v.isClickable();
	}
}
