package com.nexusteam.internal.editor.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import com.nexusteam.internal.hq;
import com.nexusteam.internal.beans.ViewBean;

/**
 * Preview helpers for the view builder.
 *
 * <p>Every container on the canvas gets a 1dp border so the user can see where it is and where a
 * widget will land. Scroll type containers (ScrollView, HorizontalScrollView, NestedScrollView,
 * SwipeRefreshLayout) get the red border the ScrollView preview has always used. Empty
 * containers also show a faint dashed "drop here" box. Preview only — the saved XML is untouched.</p>
 *
 * <p>The border is drawn as a background drawable that <b>wraps</b> the widget's own background,
 * so a card / chip / text field keeps its fill and shape and only gains the outline.</p>
 */
public final class PreviewBorders {

	/** M3 outline (dark theme friendly). */
	public static final int BORDER_COLOUR = 0xFF79747E;
	public static final int BORDER_COLOUR_ACTIVE = 0xFFA8C7FA;
	/** Same red the ScrollView / HorizontalScrollView previews draw themselves. */
	public static final int BORDER_COLOUR_SCROLL = 0xAAD50000;
	private static final int BORDER_DP = 1;
	private static final int DASH_DP = 4;

	private PreviewBorders() {
	}

	/** true for the containers that scroll (their border is red, like the ScrollView preview). */
	public static boolean isScrollContainer(View view) {
		if (!(view instanceof hq)) return false;
		ViewBean bean = ((hq) view).getBean();
		if (bean == null) return false;
		return bean.type == 2 || bean.type == 12 || bean.type == 45 || bean.type == 59;
	}

	/**
	 * The ScrollView / HorizontalScrollView previews draw their own red border in onDraw, so a
	 * second one from here would double it.
	 */
	private static boolean drawsOwnBorder(View view) {
		return view.getClass().getSimpleName().equals("hy")
				|| view.getClass().getSimpleName().equals("ii");
	}

	/** Draws the border around one container. Safe to call on any view: non-groups are ignored. */
	public static void apply(View view) {
		if (!(view instanceof ViewGroup)) return;
		if (drawsOwnBorder(view)) return;
		ViewGroup group = (ViewGroup) view;
		boolean scroll = isScrollContainer(group);
		boolean empty = group.getChildCount() == 0;
		if (group.getBackground() instanceof BorderDrawable) {
			BorderDrawable existing = (BorderDrawable) group.getBackground();
			existing.setScroll(scroll);
			existing.setEmpty(empty);
			group.invalidate();
			return;
		}
		BorderDrawable drawable = new BorderDrawable(group.getContext());
		drawable.wrap(group.getBackground());
		drawable.setScroll(scroll);
		drawable.setEmpty(empty);
		group.setBackground(drawable);
	}

	/** Applies the border to this view and every editor container inside it. */
	public static void applyDeep(View root) {
		applyDeep(root, 0);
	}

	/** depth-limited: a pathological / deeply nested layout must not blow the stack. */
	private static void applyDeep(View root, int depth) {
		if (root == null || depth > 40) return;
		if (root instanceof hq && root instanceof ViewGroup) apply(root);
		if (root instanceof ViewGroup) {
			ViewGroup g = (ViewGroup) root;
			for (int i = 0; i < g.getChildCount(); i++) {
				applyDeep(g.getChildAt(i), depth + 1);
			}
		}
	}

	/** Applies the border to every editor container inside {@code root}, recursively. */
	public static void applyAll(View root) {
		applyDeep(root);
	}

	/** Highlight helper while dragging. */
	public static void setActive(View view, boolean active) {
		if (view == null) return;
		apply(view);
		if (view.getBackground() instanceof BorderDrawable) {
			((BorderDrawable) view.getBackground()).setActive(active);
			view.invalidate();
		}
	}

	/**
	 * A TextInputLayout (or any empty container) previews as a plain four-side box so the user
	 * can drop an EditText inside — no hint text is drawn by the builder.
	 */
	public static void clearHintText(ViewGroup group) {
		clearHintText(group, 0);
	}

	private static void clearHintText(ViewGroup group, int depth) {
		if (group == null || depth > 40) return;
		for (int i = 0; i < group.getChildCount(); i++) {
			View child = group.getChildAt(i);
			if (child instanceof EditText) {
				((EditText) child).setHint(null);
			} else if (child instanceof TextView) {
				((TextView) child).setText("");
			} else if (child instanceof ViewGroup) {
				clearHintText((ViewGroup) child, depth + 1);
			}
		}
	}

	/** The 1dp four-side border (optionally wrapping the widget's own background). */
	public static final class BorderDrawable extends Drawable {

		private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
		private final Paint dash = new Paint(Paint.ANTI_ALIAS_FLAG);
		private final Rect bounds = new Rect();
		private final float density;
		private Drawable inner;
		private boolean empty;
		private boolean active;
		private boolean scroll;

		public BorderDrawable(Context context) {
			this(context == null ? 1f : context.getResources().getDisplayMetrics().density);
		}

		public BorderDrawable(float density) {
			this.density = density <= 0 ? 1f : density;
			paint.setStyle(Paint.Style.STROKE);
			paint.setStrokeWidth(BORDER_DP * this.density);
			paint.setColor(BORDER_COLOUR);
			dash.setStyle(Paint.Style.STROKE);
			dash.setStrokeWidth(BORDER_DP * this.density);
			dash.setColor(0x3379747E);
			dash.setPathEffect(new DashPathEffect(
					new float[] {DASH_DP * this.density, DASH_DP * this.density}, 0f));
		}

		/** Keeps the widget's own background (card fill, chip colour, ripple) under the border. */
		public void wrap(Drawable inner) {
			this.inner = inner;
		}

		public void setEmpty(boolean empty) {
			this.empty = empty;
		}

		public void setScroll(boolean scroll) {
			this.scroll = scroll;
			updateColour();
		}

		public void setActive(boolean active) {
			this.active = active;
			updateColour();
		}

		private void updateColour() {
			if (active) {
				paint.setColor(BORDER_COLOUR_ACTIVE);
			} else if (scroll) {
				paint.setColor(BORDER_COLOUR_SCROLL);
			} else {
				paint.setColor(BORDER_COLOUR);
			}
		}

		@Override
		public void draw(Canvas canvas) {
			Rect r = getBounds();
			if (r.width() <= 0 || r.height() <= 0) return;
			bounds.set(r);
			if (inner != null) {
				try {
					inner.setBounds(bounds);
					inner.draw(canvas);
				} catch (Throwable ignored) {
				}
			}
			float inset = (BORDER_DP * density) / 2f;
			// four sides, drawn separately so each one is visible even on tight layouts
			canvas.drawLine(bounds.left + inset, bounds.top + inset,
					bounds.right - inset, bounds.top + inset, paint);      // top
			canvas.drawLine(bounds.left + inset, bounds.bottom - inset,
					bounds.right - inset, bounds.bottom - inset, paint);   // bottom
			canvas.drawLine(bounds.left + inset, bounds.top + inset,
					bounds.left + inset, bounds.bottom - inset, paint);    // left
			canvas.drawLine(bounds.right - inset, bounds.top + inset,
					bounds.right - inset, bounds.bottom - inset, paint);   // right
		}

		@Override
		public void setAlpha(int alpha) {
			paint.setAlpha(alpha);
			dash.setAlpha(alpha);
		}

		@Override
		public void setColorFilter(android.graphics.ColorFilter colorFilter) {
			paint.setColorFilter(colorFilter);
			dash.setColorFilter(colorFilter);
		}

		@Override
		public int getOpacity() {
			return android.graphics.PixelFormat.TRANSLUCENT;
		}
	}
}
