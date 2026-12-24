package com.nexusteam.internal.editor.view.chrome;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

/**
 * Tiny hand-drawn icons for the canvas chrome (phone / tablet / desktop / rotate / more / play /
 * wrench / grid / gear / check / chevron / fit / ruler / save / layers).
 *
 * <p>Drawn in code instead of shipping drawables: the editor already has hundreds of {@code R.drawable}
 * entries and a new one would have to be added to the resource set of every build. A glyph is a few
 * strokes, scales with dp and inherits the theme colour.</p>
 */
public class ChromeGlyphView extends View {

	public static final int GLYPH_PHONE = 0;
	public static final int GLYPH_TABLET = 1;
	public static final int GLYPH_DESKTOP = 2;
	public static final int GLYPH_ROTATE = 3;
	public static final int GLYPH_MORE = 4;
	public static final int GLYPH_PLAY = 5;
	public static final int GLYPH_WRENCH = 6;
	public static final int GLYPH_GRID = 7;
	public static final int GLYPH_GEAR = 8;
	public static final int GLYPH_CHECK = 9;
	public static final int GLYPH_CHEVRON_DOWN = 10;
	public static final int GLYPH_FIT = 11;
	public static final int GLYPH_RULER = 12;
	public static final int GLYPH_SAVE = 13;
	public static final int GLYPH_LAYERS = 14;
	// v8: widget menu
	public static final int GLYPH_DUPLICATE = 15;
	public static final int GLYPH_COPY = 16;
	public static final int GLYPH_CUT = 17;
	public static final int GLYPH_PASTE = 18;
	public static final int GLYPH_DELETE = 19;
	public static final int GLYPH_WRAP = 20;
	public static final int GLYPH_FRONT = 21;
	public static final int GLYPH_BACK = 22;
	public static final int GLYPH_EDIT = 23;
	public static final int GLYPH_LINEAR_V = 24;
	public static final int GLYPH_LINEAR_H = 25;
	public static final int GLYPH_FRAME = 26;
	public static final int GLYPH_CONSTRAINT = 27;

	private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Path path = new Path();
	private final RectF rect = new RectF();
	private int glyph = GLYPH_PHONE;
	private float strokeDp = 1.6f;

	public ChromeGlyphView(Context context) {
		super(context);
		paint.setStyle(Paint.Style.STROKE);
		paint.setStrokeCap(Paint.Cap.ROUND);
		paint.setStrokeJoin(Paint.Join.ROUND);
		paint.setColor(0xFFE6E1E5);
		setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
	}

	/** Glyph for a device profile kind, so the bar icon always matches the frame. */
	public static int forKind(int kind) {
		if (kind == CanvasDeviceProfile.KIND_TABLET) return GLYPH_TABLET;
		if (kind == CanvasDeviceProfile.KIND_DESKTOP) return GLYPH_DESKTOP;
		return GLYPH_PHONE;
	}

	public void setGlyph(int glyph) {
		this.glyph = glyph;
		invalidate();
	}

	public int getGlyph() {
		return glyph;
	}

	public void setGlyphColor(int color) {
		paint.setColor(color);
		invalidate();
	}

	public void setStrokeDp(float dp) {
		strokeDp = dp;
		invalidate();
	}

	@Override
	protected void onDraw(Canvas canvas) {
		int width = getWidth();
		int height = getHeight();
		if (width <= 0 || height <= 0) return;
		float density = getResources().getDisplayMetrics().density;
		float stroke = Math.max(1f, strokeDp * density);
		paint.setStrokeWidth(stroke);
		paint.setStyle(Paint.Style.STROKE);

		// a 24dp box centred in the view, so every glyph has the same optical size
		float size = Math.min(width, height) * 0.78f;
		float left = (width - size) / 2f;
		float top = (height - size) / 2f;
		float right = left + size;
		float bottom = top + size;
		float radius = size * 0.18f;
		float midX = (left + right) / 2f;
		float midY = (top + bottom) / 2f;

		switch (glyph) {
			case GLYPH_PHONE:
				rect.set(left + size * 0.22f, top, right - size * 0.22f, bottom);
				canvas.drawRoundRect(rect, radius * 0.7f, radius * 0.7f, paint);
				canvas.drawLine(left + size * 0.42f, bottom - size * 0.1f,
						right - size * 0.42f, bottom - size * 0.1f, paint);
				break;

			case GLYPH_TABLET:
				rect.set(left, top + size * 0.08f, right, bottom - size * 0.08f);
				canvas.drawRoundRect(rect, radius, radius, paint);
				canvas.drawCircle(midX, bottom - size * 0.16f, stroke * 0.9f, fill());
				break;

			case GLYPH_DESKTOP:
				rect.set(left, top + size * 0.06f, right, bottom - size * 0.3f);
				canvas.drawRoundRect(rect, radius * 0.6f, radius * 0.6f, paint);
				canvas.drawLine(midX, bottom - size * 0.3f, midX, bottom - size * 0.12f, paint);
				canvas.drawLine(left + size * 0.28f, bottom - size * 0.12f,
						right - size * 0.28f, bottom - size * 0.12f, paint);
				break;

			case GLYPH_ROTATE:
				rect.set(left + size * 0.08f, top + size * 0.2f, right - size * 0.2f, bottom - size * 0.08f);
				canvas.drawRoundRect(rect, radius * 0.7f, radius * 0.7f, paint);
				path.reset();
				float cx = right - size * 0.1f;
				float cy = top + size * 0.16f;
				path.addArc(new RectF(cx - size * 0.22f, cy - size * 0.22f,
						cx + size * 0.22f, cy + size * 0.22f), 150f, 200f);
				canvas.drawPath(path, paint);
				canvas.drawLine(cx - size * 0.1f, cy - size * 0.24f,
						cx - size * 0.02f, cy - size * 0.12f, paint);
				break;

			case GLYPH_MORE:
				paint.setStyle(Paint.Style.FILL);
				float dotY = (top + bottom) / 2f;
				canvas.drawCircle(left + size * 0.2f, dotY, stroke * 1.3f, paint);
				canvas.drawCircle(midX, dotY, stroke * 1.3f, paint);
				canvas.drawCircle(right - size * 0.2f, dotY, stroke * 1.3f, paint);
				break;

			case GLYPH_PLAY:
				path.reset();
				path.moveTo(left + size * 0.28f, top + size * 0.16f);
				path.lineTo(right - size * 0.16f, midY);
				path.lineTo(left + size * 0.28f, bottom - size * 0.16f);
				path.close();
				canvas.drawPath(path, fill());
				break;

			case GLYPH_WRENCH:
				// a spanner: shaft + open head
				canvas.drawLine(left + size * 0.3f, bottom - size * 0.2f,
						right - size * 0.34f, top + size * 0.3f, paint);
				path.reset();
				path.addArc(new RectF(right - size * 0.52f, top + size * 0.08f,
						right - size * 0.04f, top + size * 0.56f), 40f, 260f);
				canvas.drawPath(path, paint);
				break;

			case GLYPH_GRID:
				canvas.drawRect(left, top, right, bottom, paint);
				canvas.drawLine(midX, top, midX, bottom, paint);
				canvas.drawLine(left, midY, right, midY, paint);
				break;

			case GLYPH_GEAR:
				canvas.drawCircle(midX, midY, size * 0.26f, paint);
				for (int i = 0; i < 8; i++) {
					double angle = Math.PI / 4.0 * i;
					float inner = size * 0.32f;
					float outer = size * 0.46f;
					canvas.drawLine(midX + (float) Math.cos(angle) * inner,
							midY + (float) Math.sin(angle) * inner,
							midX + (float) Math.cos(angle) * outer,
							midY + (float) Math.sin(angle) * outer, paint);
				}
				break;

			case GLYPH_CHECK:
				canvas.drawLine(left + size * 0.18f, midY,
						left + size * 0.42f, bottom - size * 0.24f, paint);
				canvas.drawLine(left + size * 0.42f, bottom - size * 0.24f,
						right - size * 0.16f, top + size * 0.26f, paint);
				break;

			case GLYPH_CHEVRON_DOWN:
				canvas.drawLine(left + size * 0.24f, top + size * 0.36f, midX, midY + size * 0.1f, paint);
				canvas.drawLine(midX, midY + size * 0.1f, right - size * 0.24f, top + size * 0.36f, paint);
				break;

			case GLYPH_FIT:
				// four corner brackets = "fit into the screen"
				float arm = size * 0.24f;
				canvas.drawLine(left + size * 0.08f, top + size * 0.08f + arm,
						left + size * 0.08f, top + size * 0.08f, paint);
				canvas.drawLine(left + size * 0.08f, top + size * 0.08f,
						left + size * 0.08f + arm, top + size * 0.08f, paint);
				canvas.drawLine(right - size * 0.08f - arm, top + size * 0.08f,
						right - size * 0.08f, top + size * 0.08f, paint);
				canvas.drawLine(right - size * 0.08f, top + size * 0.08f,
						right - size * 0.08f, top + size * 0.08f + arm, paint);
				canvas.drawLine(left + size * 0.08f, bottom - size * 0.08f - arm,
						left + size * 0.08f, bottom - size * 0.08f, paint);
				canvas.drawLine(left + size * 0.08f, bottom - size * 0.08f,
						left + size * 0.08f + arm, bottom - size * 0.08f, paint);
				canvas.drawLine(right - size * 0.08f - arm, bottom - size * 0.08f,
						right - size * 0.08f, bottom - size * 0.08f, paint);
				canvas.drawLine(right - size * 0.08f, bottom - size * 0.08f - arm,
						right - size * 0.08f, bottom - size * 0.08f, paint);
				break;

			case GLYPH_RULER:
				canvas.drawRect(left, top + size * 0.28f, right, bottom - size * 0.28f, paint);
				canvas.drawLine(left + size * 0.3f, top + size * 0.28f,
						left + size * 0.3f, top + size * 0.42f, paint);
				canvas.drawLine(midX, top + size * 0.28f, midX, top + size * 0.5f, paint);
				canvas.drawLine(right - size * 0.3f, top + size * 0.28f,
						right - size * 0.3f, top + size * 0.42f, paint);
				break;

			case GLYPH_SAVE:
				canvas.drawRect(left, top, right, bottom, paint);
				canvas.drawRect(left + size * 0.24f, top, right - size * 0.24f,
						top + size * 0.34f, paint);
				canvas.drawRect(left + size * 0.2f, midY, right - size * 0.2f,
						bottom - size * 0.06f, paint);
				break;

			case GLYPH_LAYERS:
				path.reset();
				path.moveTo(midX, top + size * 0.1f);
				path.lineTo(right - size * 0.1f, top + size * 0.36f);
				path.lineTo(midX, top + size * 0.62f);
				path.lineTo(left + size * 0.1f, top + size * 0.36f);
				path.close();
				canvas.drawPath(path, paint);
				canvas.drawLine(left + size * 0.1f, top + size * 0.56f, midX,
						top + size * 0.82f, paint);
				canvas.drawLine(right - size * 0.1f, top + size * 0.56f, midX,
						top + size * 0.82f, paint);
				break;

			case GLYPH_DUPLICATE:
				canvas.drawRoundRect(rect(left, top + size * 0.18f, right - size * 0.18f, bottom), radius * 0.6f, radius * 0.6f, paint);
				canvas.drawRoundRect(rect(left + size * 0.18f, top, right, bottom - size * 0.18f), radius * 0.6f, radius * 0.6f, paint);
				break;

			case GLYPH_COPY:
				canvas.drawRoundRect(rect(left + size * 0.28f, top, right, bottom - size * 0.28f), radius * 0.6f, radius * 0.6f, paint);
				path.reset();
				path.moveTo(left + size * 0.28f, top + size * 0.18f);
				path.lineTo(left, top + size * 0.18f);
				path.lineTo(left, bottom);
				path.lineTo(right - size * 0.28f, bottom);
				path.lineTo(right - size * 0.28f, bottom - size * 0.28f);
				canvas.drawPath(path, paint);
				break;

			case GLYPH_CUT:
				canvas.drawCircle(left + size * 0.22f, bottom - size * 0.2f, size * 0.15f, paint);
				canvas.drawCircle(right - size * 0.22f, bottom - size * 0.2f, size * 0.15f, paint);
				canvas.drawLine(left + size * 0.3f, bottom - size * 0.34f, right - size * 0.12f, top + size * 0.08f, paint);
				canvas.drawLine(right - size * 0.3f, bottom - size * 0.34f, left + size * 0.12f, top + size * 0.08f, paint);
				break;

			case GLYPH_PASTE:
				canvas.drawRoundRect(rect(left + size * 0.08f, top + size * 0.1f, right - size * 0.08f, bottom), radius * 0.6f, radius * 0.6f, paint);
				canvas.drawRect(midX - size * 0.2f, top, midX + size * 0.2f, top + size * 0.2f, paint);
				canvas.drawLine(left + size * 0.28f, midY + size * 0.05f, right - size * 0.28f, midY + size * 0.05f, paint);
				canvas.drawLine(left + size * 0.28f, midY + size * 0.27f, right - size * 0.4f, midY + size * 0.27f, paint);
				break;

			case GLYPH_DELETE:
				canvas.drawLine(left + size * 0.05f, top + size * 0.2f, right - size * 0.05f, top + size * 0.2f, paint);
				canvas.drawRect(midX - size * 0.12f, top + size * 0.04f, midX + size * 0.12f, top + size * 0.2f, paint);
				path.reset();
				path.moveTo(left + size * 0.17f, top + size * 0.2f);
				path.lineTo(left + size * 0.23f, bottom);
				path.lineTo(right - size * 0.23f, bottom);
				path.lineTo(right - size * 0.17f, top + size * 0.2f);
				canvas.drawPath(path, paint);
				canvas.drawLine(midX, top + size * 0.4f, midX, bottom - size * 0.18f, paint);
				break;

			case GLYPH_WRAP:
				paint.setPathEffect(new android.graphics.DashPathEffect(new float[]{stroke * 2f, stroke * 1.6f}, 0f));
				canvas.drawRoundRect(rect(left, top, right, bottom), radius, radius, paint);
				paint.setPathEffect(null);
				canvas.drawRoundRect(rect(left + size * 0.27f, top + size * 0.27f, right - size * 0.27f, bottom - size * 0.27f), radius * 0.5f, radius * 0.5f, paint);
				break;

			case GLYPH_FRONT:
				canvas.drawRoundRect(rect(left, top, right - size * 0.3f, bottom - size * 0.3f), radius * 0.5f, radius * 0.5f, paint);
				fill();
				canvas.drawRoundRect(rect(left + size * 0.3f, top + size * 0.3f, right, bottom), radius * 0.5f, radius * 0.5f, paint);
				paint.setStyle(Paint.Style.STROKE);
				break;

			case GLYPH_BACK:
				canvas.drawRoundRect(rect(left + size * 0.3f, top + size * 0.3f, right, bottom), radius * 0.5f, radius * 0.5f, paint);
				fill();
				canvas.drawRoundRect(rect(left, top, right - size * 0.3f, bottom - size * 0.3f), radius * 0.5f, radius * 0.5f, paint);
				paint.setStyle(Paint.Style.STROKE);
				break;

			case GLYPH_EDIT:
				path.reset();
				path.moveTo(left + size * 0.08f, bottom - size * 0.08f);
				path.lineTo(left + size * 0.16f, bottom - size * 0.34f);
				path.lineTo(right - size * 0.3f, top + size * 0.12f);
				path.lineTo(right - size * 0.08f, top + size * 0.34f);
				path.lineTo(left + size * 0.34f, bottom - size * 0.16f);
				path.close();
				canvas.drawPath(path, paint);
				canvas.drawLine(left + size * 0.55f, bottom - size * 0.04f, right, bottom - size * 0.04f, paint);
				break;

			case GLYPH_LINEAR_V:
				canvas.drawRoundRect(rect(left, top, right, bottom), radius, radius, paint);
				fill();
				canvas.drawRect(left + size * 0.2f, top + size * 0.17f, right - size * 0.2f, top + size * 0.33f, paint);
				canvas.drawRect(left + size * 0.2f, top + size * 0.42f, right - size * 0.2f, top + size * 0.58f, paint);
				canvas.drawRect(left + size * 0.2f, top + size * 0.67f, right - size * 0.2f, top + size * 0.83f, paint);
				paint.setStyle(Paint.Style.STROKE);
				break;

			case GLYPH_LINEAR_H:
				canvas.drawRoundRect(rect(left, top, right, bottom), radius, radius, paint);
				fill();
				canvas.drawRect(left + size * 0.17f, top + size * 0.2f, left + size * 0.33f, bottom - size * 0.2f, paint);
				canvas.drawRect(left + size * 0.42f, top + size * 0.2f, left + size * 0.58f, bottom - size * 0.2f, paint);
				canvas.drawRect(left + size * 0.67f, top + size * 0.2f, left + size * 0.83f, bottom - size * 0.2f, paint);
				paint.setStyle(Paint.Style.STROKE);
				break;

			case GLYPH_FRAME:
				canvas.drawRoundRect(rect(left, top, right, bottom), radius, radius, paint);
				canvas.drawRect(left + size * 0.17f, top + size * 0.17f, midX + size * 0.1f, midY + size * 0.1f, paint);
				canvas.drawRect(midX - size * 0.1f, midY - size * 0.1f, right - size * 0.17f, bottom - size * 0.17f, paint);
				break;

			case GLYPH_CONSTRAINT:
				canvas.drawRoundRect(rect(left, top, right, bottom), radius, radius, paint);
				canvas.drawRect(midX - size * 0.13f, midY - size * 0.13f, midX + size * 0.13f, midY + size * 0.13f, paint);
				canvas.drawLine(left, midY, midX - size * 0.13f, midY, paint);
				canvas.drawLine(midX, top, midX, midY - size * 0.13f, paint);
				canvas.drawLine(midX + size * 0.13f, midY, right, midY, paint);
				canvas.drawLine(midX, midY + size * 0.13f, midX, bottom, paint);
				break;

			default:
				canvas.drawRect(left, top, right, bottom, paint);
				canvas.drawLine(midX, top, midX, bottom, paint);
				canvas.drawLine(left, midY, right, midY, paint);
				break;
		}
	}

	private RectF rect(float l, float t, float r, float b) {
		rect.set(l, t, r, b);
		return rect;
	}

	private Paint fill() {
		paint.setStyle(Paint.Style.FILL);
		return paint;
	}
}
