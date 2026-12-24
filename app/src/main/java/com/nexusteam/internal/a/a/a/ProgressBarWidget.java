package com.nexusteam.internal;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.widget.ProgressBar;

import com.nexusteam.internal.beans.ViewBean;

/**
 * Editor preview for android.widget.ProgressBar (type 8).
 *
 * Two design-time bugs are fixed here:
 *  - The preview was always indeterminate, so the canvas showed a bar that kept animating and
 *    never stopped. The preview is now ALWAYS static: no animator is ever started.
 *  - The widget ignored its own attributes. progress / max / indeterminate / progressStyle
 *    (style="?android:progressBarStyleHorizontal") / tints are now read from the ViewBean and
 *    drawn, so the canvas shows exactly what the generated XML will show.
 *
 * Drawing is done here (super.onDraw is never called) because a ProgressBar's style is fixed at
 * construction time — a horizontal bar cannot be produced by changing a circular ProgressBar's
 * properties afterwards. Java 7 only.
 */
public class ProgressBarWidget extends ProgressBar implements hq {

	private ViewBean bean;
	private boolean selected;
	private boolean fixed;
	private boolean horizontal;
	private boolean indeterminatePreview;
	private final Paint selectionPaint;
	private final Paint trackPaint;
	private final Paint barPaint;
	private final RectF rect = new RectF();
	private final float dip;
	private int barColor = 0xFF3949AB;
	private int trackColor = 0xFFE0E0E0;
	private float thicknessDp = 4.0f;

	public ProgressBarWidget(Context context) {
		super(context);
		dip = kp.a(context, 1.0f);
		selectionPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
		selectionPaint.setColor(0x9599d5d0);
		trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
		barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
		setClickable(false);
		setFocusable(false);
		setSaveEnabled(false);
		// never animate on the design canvas
		setIndeterminate(false);
		setMax(100);
		setProgress(0);
		setMinimumWidth((int) (48 * dip));
		setMinimumHeight((int) (24 * dip));
	}

	@Override
	public ViewBean getBean() {
		return bean;
	}

	@Override
	public void setBean(ViewBean viewBean) {
		this.bean = viewBean;
		applyFromBean();
	}

	/** style attr from the property panel: circle (default) or horizontal. */
	public void setProgressBarStyle(String style) {
		boolean wasHorizontal = horizontal;
		horizontal = isHorizontalStyle(style);
		if (wasHorizontal != horizontal) {
			requestLayout();
		}
		invalidate();
	}

	public boolean isHorizontal() {
		return horizontal;
	}

	/** Re-reads every value from the bean and redraws. Safe to call on every property change. */
	public void applyFromBean() {
		if (bean == null) {
			return;
		}
		try {
			ViewAttrs.hydrate(bean);

			String style = bean.progressStyle == null ? "" : bean.progressStyle.trim();
			if (style.length() == 0) style = attr("style");
			if (style.length() == 0) style = attr("android:progressBarStyle");
			horizontal = isHorizontalStyle(style);

			String ind = bean.indeterminate == null ? "" : bean.indeterminate.trim();
			String indAttr = attr("android:indeterminate");
			if (indAttr.length() > 0) {
				ind = indAttr;
			}
			indeterminatePreview = "true".equalsIgnoreCase(ind) || "1".equals(ind);

			int max = bean.max;
			if (max <= 0) max = intValue(attr("android:max"), 100);
			int progress = bean.progress;
			if (progress <= 0) progress = intValue(attr("android:progress"), 0);
			if (progress < 0) progress = 0;
			if (progress > max) progress = max;
			setMax(max);
			setProgress(progress);

			int tint = parseColor(attr("android:progressTint"), 0);
			if (tint == 0) tint = parseColor(attr("android:progressBarTint"), 0);
			if (tint == 0) tint = parseColor(attr("app:indicatorColor"), 0);
			if (tint != 0) barColor = tint;

			int bg = parseColor(attr("android:progressBackgroundTint"), 0);
			if (bg == 0) bg = parseColor(attr("app:trackColor"), 0);
			if (bg != 0) trackColor = bg;

			String thick = attr("app:trackThickness");
			if (thick.length() > 0) {
				float dp = parseDp(thick, thicknessDp);
				if (dp > 0f) thicknessDp = dp;
			}
		} catch (Throwable t) {
			android.util.Log.w("BL_ProgressBar", "applyFromBean failed", t);
		}
		requestLayout();
		invalidate();
	}

	@Override
	public void setSelection(boolean z) {
		selected = z;
		invalidate();
	}

	public boolean getSelection() {
		return selected;
	}

	public void setFixed(boolean z) {
		fixed = z;
	}

	@Override
	public boolean getFixed() {
		return fixed;
	}

	@Override
	protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
		float track = Math.max(2f, thicknessDp) * dip;
		int defaultW = horizontal ? (int) (160 * dip) : (int) (48 * dip);
		int defaultH = horizontal ? (int) (track + 4 * dip) : (int) (48 * dip);
		int minW = Math.max(defaultW, getSuggestedMinimumWidth());
		int minH = Math.max(defaultH, getSuggestedMinimumHeight());
		setMeasuredDimension(resolve(widthMeasureSpec, minW), resolve(heightMeasureSpec, minH));
	}

	private static int resolve(int spec, int intrinsic) {
		int mode = MeasureSpec.getMode(spec);
		int size = MeasureSpec.getSize(spec);
		if (mode == MeasureSpec.EXACTLY) {
			return size > 0 ? size : intrinsic;
		}
		if (mode == MeasureSpec.AT_MOST) {
			if (size <= 0) return intrinsic;
			return Math.min(Math.max(intrinsic, 1), size);
		}
		return intrinsic;
	}

	@Override
	protected void onDraw(Canvas canvas) {
		// deliberately NOT super.onDraw(): the framework drawable animates when indeterminate
		int w = getWidth();
		int h = getHeight();
		if (w <= 0 || h <= 0) {
			return;
		}
		int max = getMax() <= 0 ? 100 : getMax();
		float frac = (float) getProgress() / (float) max;
		if (indeterminatePreview) {
			// static "in progress" frame — nothing moves on the canvas
			frac = horizontal ? 0.45f : 0.28f;
		}
		if (frac < 0f) frac = 0f;
		if (frac > 1f) frac = 1f;

		float pad = 1.0f * dip;
		float track = Math.max(2f, thicknessDp) * dip;

		if (horizontal) {
			float cy = h / 2.0f;
			float left = pad;
			float right = w - pad;
			if (right - left < 2f) return;
			float r = track / 2.0f;
			if (cy - r < 0f) {
				r = Math.max(1f, Math.min(cy, h / 2.0f) - pad);
			}
			trackPaint.setStyle(Paint.Style.FILL);
			trackPaint.setColor(trackColor);
			rect.set(left, cy - r, right, cy + r);
			canvas.drawRoundRect(rect, r, r, trackPaint);
			if (frac > 0f) {
				float fill = left + Math.max(2f * r, (right - left) * frac);
				if (fill > right) fill = right;
				barPaint.setStyle(Paint.Style.FILL);
				barPaint.setColor(barColor);
				rect.set(left, cy - r, fill, cy + r);
				canvas.drawRoundRect(rect, r, r, barPaint);
			}
		} else {
			float size = Math.min(w, h);
			float t = Math.min(track, Math.max(2f, size / 6.0f));
			float cx = w / 2.0f;
			float cy = h / 2.0f;
			float rad = size / 2.0f - t / 2.0f - pad;
			if (rad <= 1f) {
				rad = Math.max(1f, size / 2.0f - pad);
			}
			trackPaint.setStyle(Paint.Style.STROKE);
			trackPaint.setStrokeWidth(t);
			trackPaint.setColor(trackColor);
			canvas.drawCircle(cx, cy, rad, trackPaint);
			if (frac > 0f) {
				barPaint.setStyle(Paint.Style.STROKE);
				barPaint.setStrokeWidth(t);
				barPaint.setColor(barColor);
				rect.set(cx - rad, cy - rad, cx + rad, cy + rad);
				canvas.drawArc(rect, -90f, 360f * frac, false, barPaint);
			}
		}

		if (selected) {
			canvas.drawRect(0, 0, w, h, selectionPaint);
		}
	}

	private boolean isHorizontalStyle(String style) {
		if (style == null) return false;
		String s = style.trim().toLowerCase();
		if (s.length() == 0) return false;
		return s.contains("horizontal");
	}

	private static int intValue(String v, int fallback) {
		if (v == null) return fallback;
		String s = v.trim();
		if (s.length() == 0) return fallback;
		try {
			return Integer.parseInt(s);
		} catch (Exception e) {
			return fallback;
		}
	}

	private String attr(String key) {
		if (bean == null) return "";
		try {
			String v = ViewAttrs.get(bean, key);
			return v == null ? "" : v.trim();
		} catch (Throwable t) {
			return "";
		}
	}

	private float parseDp(String v, float defDp) {
		if (v == null) return defDp;
		v = v.trim().toLowerCase();
		if (v.length() == 0) return defDp;
		try {
			if (v.endsWith("dp")) {
				return Float.parseFloat(v.substring(0, v.length() - 2).trim());
			}
			if (v.endsWith("px")) {
				return Float.parseFloat(v.substring(0, v.length() - 2).trim()) / dip;
			}
			return Float.parseFloat(v);
		} catch (Exception e) {
			return defDp;
		}
	}

	private int parseColor(String v, int def) {
		if (v == null) return def;
		v = v.trim();
		if (v.length() == 0) return def;
		try {
			if (v.startsWith("#")) {
				long c = Long.parseLong(v.substring(1), 16);
				if (v.length() == 7) c |= 0xFF000000L;
				return (int) c;
			}
			if (v.startsWith("0x") || v.startsWith("0X")) {
				return (int) Long.parseLong(v.substring(2), 16);
			}
			return (int) Long.parseLong(v);
		} catch (Exception e) {
			return def;
		}
	}
}
