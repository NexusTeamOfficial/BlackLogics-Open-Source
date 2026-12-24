package com.nexusteam.internal.editor.view.chrome;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/**
 * Grid, dp rulers and safe-area guides for the design canvas.
 *
 * <p>Three small helpers that make an Android layout editor feel like a layout editor, drawn as one
 * transparent overlay instead of touching a single widget class — so the design tree, the saved XML
 * and drag/drop stay exactly as they are.</p>
 *
 * <ul>
 *   <li><b>Grid</b> — 4 / 8 / 16dp lines across the frame. Together with "Snap to grid" a dropped
 *       widget lands on a real dp value instead of a random pixel.</li>
 *   <li><b>Rulers</b> — a dp scale along the top and left edge of the frame, so "how wide is this
 *       button" is answered without opening the properties panel.</li>
 *   <li><b>Safe area</b> — the status-bar and navigation-bar bands of the previewed device, so a
 *       layout that looks fine does not end up under the system bars on a real phone.</li>
 * </ul>
 *
 * <p>Like {@link BlueprintOverlay} every rectangle comes from the pane's real on-screen position and
 * cumulative scale, so the guides stay on the frame at any device size, zoom or pan.</p>
 */
public class GridOverlay extends View {

	/** Supplies the design canvas the guides are drawn over. */
	public interface PaneProvider {
		View pane();
	}

	private static final long REFRESH_MS = 80L;

	private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Paint framePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Paint rulerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Paint rulerTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Paint safePaint = new Paint();
	private final Paint safeEdgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final RectF clip = new RectF();
	private final int[] loc = new int[2];
	private final int[] selfLocation = new int[2];

	private PaneProvider provider;
	private boolean grid = false;
	private boolean rulers = false;
	private boolean safeArea = false;
	private int stepDp = 8;
	private CanvasDeviceProfile profile = CanvasDeviceProfile.phone();

	private final Runnable ticker = new Runnable() {
		@Override
		public void run() {
			if (!isActive() || !isAttachedToWindow()) return;
			invalidate();
			postDelayed(this, REFRESH_MS);
		}
	};

	public GridOverlay(Context context) {
		super(context);
		setWillNotDraw(false);
		setClickable(false);
		setFocusable(false);
		setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);

		float density = density();
		gridPaint.setStyle(Paint.Style.STROKE);
		gridPaint.setColor(0x3364B5F6);
		gridPaint.setStrokeWidth(Math.max(1f, 0.7f * density));

		framePaint.setStyle(Paint.Style.STROKE);
		framePaint.setColor(0x6664B5F6);
		framePaint.setStrokeWidth(Math.max(1f, 1f * density));

		rulerPaint.setStyle(Paint.Style.FILL);
		rulerPaint.setColor(0xCC1B2A3A);
		rulerTextPaint.setColor(0xFFCFE6FF);
		rulerTextPaint.setTextSize(8f * density);
		rulerTextPaint.setTypeface(android.graphics.Typeface.MONOSPACE);

		safePaint.setStyle(Paint.Style.FILL);
		safePaint.setColor(0x33FF8A65);

		safeEdgePaint.setStyle(Paint.Style.STROKE);
		safeEdgePaint.setColor(0xCCFF8A65);
		safeEdgePaint.setStrokeWidth(Math.max(1f, 1f * density));
		safeEdgePaint.setPathEffect(new DashPathEffect(new float[]{4f * density, 3f * density}, 0f));

		setVisibility(GONE);
	}

	private float density() {
		return getResources().getDisplayMetrics().density;
	}

	public void setPaneProvider(PaneProvider provider) {
		this.provider = provider;
		invalidate();
	}

	/** Applies the current canvas settings; the overlay hides itself when all three are off. */
	public void setSettings(CanvasSettings settings) {
		if (settings == null) return;
		this.grid = settings.grid;
		this.rulers = settings.rulers;
		this.safeArea = settings.safeArea;
		this.stepDp = CanvasSettings.normalizeStep(settings.gridStepDp);
		applyVisibility();
	}

	public void setProfile(CanvasDeviceProfile profile) {
		if (profile != null) this.profile = profile;
		invalidate();
	}

	private boolean isActive() {
		return grid || rulers || safeArea;
	}

	private void applyVisibility() {
		removeCallbacks(ticker);
		setVisibility(isActive() ? VISIBLE : GONE);
		if (isActive()) {
			invalidate();
			if (isAttachedToWindow()) postDelayed(ticker, REFRESH_MS);
		}
	}

	@Override
	protected void onAttachedToWindow() {
		super.onAttachedToWindow();
		if (isActive()) {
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
		if (!isActive()) return;
		View pane = provider == null ? null : provider.pane();
		if (pane == null || pane.getWidth() <= 0 || pane.getHeight() <= 0) return;

		getLocationOnScreen(selfLocation);
		if (!screenRect(pane, clip)) return;
		clip.offset(-selfLocation[0], -selfLocation[1]);
		if (clip.width() < 4f || clip.height() < 4f) return;

		float scale = clip.width() / (float) pane.getWidth();
		canvas.save();
		canvas.clipRect(clip);

		if (grid) drawGrid(canvas, clip, scale);
		if (safeArea) drawSafeArea(canvas, clip, scale);
		canvas.drawRect(clip, framePaint);
		if (rulers) drawRulers(canvas, clip, scale);

		canvas.restore();
	}

	private void drawGrid(Canvas canvas, RectF frame, float scale) {
		float step = Math.max(3f, stepDp * density() * scale);
		// too dense to read (very zoomed out): draw every 4th line only
		while (step < 6f) step *= 2f;
		float x = frame.left + step;
		int guard = 0;
		while (x < frame.right && guard++ < 4000) {
			canvas.drawLine(x, frame.top, x, frame.bottom, gridPaint);
			x += step;
		}
		float y = frame.top + step;
		guard = 0;
		while (y < frame.bottom && guard++ < 4000) {
			canvas.drawLine(frame.left, y, frame.right, y, gridPaint);
			y += step;
		}
	}

	private void drawSafeArea(Canvas canvas, RectF frame, float scale) {
		if (profile.isAuto()) return;
		float top = profile.statusBarPx(density()) * scale;
		float bottom = profile.navBarPx(density()) * scale;
		if (top > 1f && top < frame.height()) {
			canvas.drawRect(frame.left, frame.top, frame.right, frame.top + top, safePaint);
			canvas.drawLine(frame.left, frame.top + top, frame.right, frame.top + top, safeEdgePaint);
		}
		if (bottom > 1f && bottom < frame.height()) {
			canvas.drawRect(frame.left, frame.bottom - bottom, frame.right, frame.bottom, safePaint);
			canvas.drawLine(frame.left, frame.bottom - bottom, frame.right, frame.bottom - bottom,
					safeEdgePaint);
		}
	}

	/** dp scale along the top and the left edge of the frame. */
	private void drawRulers(Canvas canvas, RectF frame, float scale) {
		float band = 11f * density();
		if (frame.width() < band * 4f || frame.height() < band * 4f) return;
		float pxPerDp = density() * scale;
		float stepDpValue = 50f;
		while (stepDpValue * pxPerDp < 34f) stepDpValue *= 2f;

		canvas.drawRect(frame.left, frame.top, frame.right, frame.top + band, rulerPaint);
		canvas.drawRect(frame.left, frame.top, frame.left + band, frame.bottom, rulerPaint);

		int guard = 0;
		for (float dpValue = 0f; dpValue * pxPerDp < frame.width() && guard++ < 400; dpValue += stepDpValue) {
			float x = frame.left + dpValue * pxPerDp;
			if (x > frame.right - band) break;
			canvas.drawLine(x, frame.top, x, frame.top + band * 0.55f, rulerTextPaint);
			canvas.drawText(String.valueOf(Math.round(dpValue)), x + 2f * density(),
					frame.top + band - 2.5f * density(), rulerTextPaint);
		}
		guard = 0;
		for (float dpValue = 0f; dpValue * pxPerDp < frame.height() && guard++ < 400; dpValue += stepDpValue) {
			float y = frame.top + dpValue * pxPerDp;
			if (y > frame.bottom - band) break;
			canvas.drawLine(frame.left, y, frame.left + band * 0.55f, y, rulerTextPaint);
			canvas.save();
			canvas.rotate(-90f, frame.left + band - 2f * density(), y + 2f * density());
			canvas.drawText(String.valueOf(Math.round(dpValue)), frame.left + band - 2f * density(),
					y + 2f * density(), rulerTextPaint);
			canvas.restore();
		}
	}

	/** On-screen rect of {@code v}, including every parent's scale (same maths as the blueprint). */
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
}
