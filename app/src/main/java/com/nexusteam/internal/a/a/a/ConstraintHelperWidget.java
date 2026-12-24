package com.nexusteam.internal;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import com.nexusteam.internal.beans.ViewBean;

/**
 * Design-time stand-in for the ConstraintLayout helpers that are not visible at runtime:
 * Barrier, Flow, Group and Guideline. The real thing has no pixels, so the canvas used to show
 * nothing (Guideline was an invisible Space). This draws what Android Studio draws:
 *   Barrier   - dashed line across the parent at the edge of the referenced views (barrierDirection)
 *   Guideline - dashed line at layout_constraintGuide_begin / _end / _percent
 *   Group/Flow - dashed box around the referenced views
 * Everything is painted on top of the parent (translated into its coordinates), nothing is measured
 * or laid out differently, and the XML is untouched.
 */
public class ConstraintHelperWidget extends View implements hq {

	public static final int BARRIER = 0;
	public static final int FLOW = 1;
	public static final int GROUP = 2;
	public static final int GUIDELINE = 3;

	private final int kind;
	private ViewBean bean;
	private boolean fixed;
	private boolean selected;
	private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final float dp;
	private ViewTreeObserver.OnGlobalLayoutListener layoutListener;

	public ConstraintHelperWidget(Context context, int kind) {
		super(context);
		this.kind = kind;
		this.dp = context.getResources().getDisplayMetrics().density;
		setClickable(false);
		setFocusable(false);
		setSaveEnabled(false);
		line.setStyle(Paint.Style.STROKE);
		line.setStrokeWidth(2f * dp);
		line.setPathEffect(new DashPathEffect(new float[]{6f * dp, 4f * dp}, 0f));
		fill.setStyle(Paint.Style.FILL);
		text.setTextSize(10f * dp);
		text.setColor(0xFFFFFFFF);
		text.setFakeBoldText(true);
	}

	// ---------------------------------------------------------------- hq

	@Override public ViewBean getBean() { return bean; }

	@Override public void setBean(ViewBean viewBean) {
		this.bean = viewBean;
		invalidate();
	}

	@Override public boolean getFixed() { return fixed; }

	@Override public void setSelection(boolean value) {
		this.selected = value;
		this.fixed = value;
		invalidate();
	}

	// ---------------------------------------------------------------- measure / lifecycle

	@Override protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
		int min = (int) (kind == GUIDELINE ? 14f * dp : 30f * dp);
		setMeasuredDimension(resolveSize(min, widthMeasureSpec), resolveSize(min, heightMeasureSpec));
	}

	@Override protected void onAttachedToWindow() {
		super.onAttachedToWindow();
		try {
			if (getParent() instanceof ViewGroup) ((ViewGroup) getParent()).setClipChildren(false);   // draw across the parent
			layoutListener = new ViewTreeObserver.OnGlobalLayoutListener() {
				@Override public void onGlobalLayout() { invalidate(); }
			};
			getViewTreeObserver().addOnGlobalLayoutListener(layoutListener);
		} catch (Throwable ignored) {}
	}

	@Override protected void onDetachedFromWindow() {
		try {
			if (layoutListener != null) getViewTreeObserver().removeOnGlobalLayoutListener(layoutListener);
		} catch (Throwable ignored) {}
		layoutListener = null;
		super.onDetachedFromWindow();
	}

	// ---------------------------------------------------------------- attributes

	private String attr(String... keys) {
		if (bean == null) return "";
		for (int i = 0; i < keys.length; i++) {
			try {
				String v = ViewAttrs.get(bean, keys[i]);
				if (v != null && v.trim().length() > 0) return v.trim();
			} catch (Throwable ignored) {}
		}
		return "";
	}

	/** "16dp" / "16" / "16px" -> px */
	private float px(String v, float def) {
		if (v == null || v.length() == 0) return def;
		try {
			String s = v.trim().toLowerCase(java.util.Locale.US);
			if (s.endsWith("dp")) return Float.parseFloat(s.substring(0, s.length() - 2)) * dp;
			if (s.endsWith("dip")) return Float.parseFloat(s.substring(0, s.length() - 3)) * dp;
			if (s.endsWith("px")) return Float.parseFloat(s.substring(0, s.length() - 2));
			return Float.parseFloat(s) * dp;
		} catch (Throwable t) {
			return def;
		}
	}

	/** constraint_referenced_ids="a,b" -> the sibling views with those ids. */
	private java.util.ArrayList<View> referenced(View parent) {
		java.util.ArrayList<View> out = new java.util.ArrayList<View>();
		String ids = attr("app:constraint_referenced_ids", "constraint_referenced_ids");
		if (ids.length() == 0 || !(parent instanceof ViewGroup)) return out;
		String[] parts = ids.split("[,\\s]+");
		for (int i = 0; i < parts.length; i++) {
			String id = parts[i].trim();
			if (id.startsWith("@+id/")) id = id.substring(5);
			else if (id.startsWith("@id/")) id = id.substring(4);
			if (id.length() == 0) continue;
			View v = ((ViewGroup) parent).findViewWithTag(id);
			if (v != null && v != this) out.add(v);
		}
		return out;
	}

	private String label() {
		switch (kind) {
			case BARRIER: return "barrier · " + direction();
			case FLOW: return "flow";
			case GROUP: return "group";
			default: return "guide";
		}
	}

	private String direction() {
		String d = attr("app:barrierDirection", "barrierDirection");
		return d.length() == 0 ? "end" : d;
	}

	// ---------------------------------------------------------------- drawing

	@Override protected void onDraw(Canvas canvas) {
		super.onDraw(canvas);
		int color = kind == BARRIER ? 0xFF7C4DFF : kind == GUIDELINE ? 0xFF1E88E5
				: kind == FLOW ? 0xFF00897B : 0xFFF57C00;
		line.setColor(color);
		fill.setColor(color);
		View parent = getParent() instanceof View ? (View) getParent() : null;
		int save = canvas.save();
		try {
			if (parent == null) { drawOwn(canvas, color); return; }
			canvas.translate(-getLeft(), -getTop());          // from here on: the parent's coordinates
			float pw = parent.getWidth(), ph = parent.getHeight();
			if (pw <= 0 || ph <= 0) { canvas.restoreToCount(save); save = canvas.save(); drawOwn(canvas, color); return; }

			boolean drawn = false;
			if (kind == GUIDELINE) {
				drawn = drawGuideline(canvas, pw, ph);
			} else if (kind == BARRIER) {
				drawn = drawBarrier(canvas, parent, pw, ph);
			} else {
				drawn = drawBox(canvas, parent);
			}
			canvas.restoreToCount(save);
			save = canvas.save();
			if (!drawn || selected) drawOwn(canvas, color);   // helper itself (also when nothing is referenced yet)
		} finally {
			canvas.restoreToCount(save);
		}
	}

	/** The little marker where the helper itself sits (it is still the widget you tap / select). */
	private void drawOwn(Canvas canvas, int color) {
		RectF r = new RectF(2f * dp, 2f * dp, getWidth() - 2f * dp, getHeight() - 2f * dp);
		Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
		p.setStyle(Paint.Style.FILL);
		p.setColor((color & 0x00FFFFFF) | 0x33000000);
		canvas.drawRoundRect(r, 4f * dp, 4f * dp, p);
		canvas.drawRoundRect(r, 4f * dp, 4f * dp, line);
		if (selected) {
			Paint sel = new Paint(Paint.ANTI_ALIAS_FLAG);
			sel.setStyle(Paint.Style.STROKE);
			sel.setColor(0xFFA8C7FA);
			sel.setStrokeWidth(2f * dp);
			canvas.drawRect(1f * dp, 1f * dp, getWidth() - 1f * dp, getHeight() - 1f * dp, sel);
		}
	}

	private void tag(Canvas canvas, float x, float y) {
		String s = label();
		float w = text.measureText(s) + 10f * dp;
		RectF r = new RectF(x, y, x + w, y + 16f * dp);
		canvas.drawRoundRect(r, 8f * dp, 8f * dp, fill);
		canvas.drawText(s, x + 5f * dp, y + 12f * dp, text);
	}

	private boolean drawGuideline(Canvas canvas, float pw, float ph) {
		String o = attr("android:orientation", "orientation").toLowerCase(java.util.Locale.US);
		boolean vertical = "vertical".equals(o);
		String begin = attr("app:layout_constraintGuide_begin", "layout_constraintGuide_begin");
		String end = attr("app:layout_constraintGuide_end", "layout_constraintGuide_end");
		String pct = attr("app:layout_constraintGuide_percent", "layout_constraintGuide_percent");
		float total = vertical ? pw : ph;
		float pos;
		if (pct.length() > 0) {
			float f;
			try { f = Float.parseFloat(pct); } catch (Throwable t) { f = 0.5f; }
			pos = total * f;
		} else if (end.length() > 0) {
			pos = total - px(end, 0f);
		} else if (begin.length() > 0) {
			pos = px(begin, 0f);
		} else {
			return false;               // not positioned yet: only the marker
		}
		if (vertical) canvas.drawLine(pos, 0f, pos, ph, line);
		else canvas.drawLine(0f, pos, pw, pos, line);
		tag(canvas, vertical ? pos + 4f * dp : 4f * dp, vertical ? 4f * dp : pos + 4f * dp);
		return true;
	}

	private boolean drawBarrier(Canvas canvas, View parent, float pw, float ph) {
		java.util.ArrayList<View> refs = referenced(parent);
		if (refs.isEmpty()) return false;
		String d = direction().toLowerCase(java.util.Locale.US);
		float margin = px(attr("app:barrierMargin", "barrierMargin"), 0f);
		float edge;
		boolean vertical;                           // a vertical line = start / end barrier
		if ("top".equals(d)) {
			edge = Float.MAX_VALUE;
			for (int i = 0; i < refs.size(); i++) edge = Math.min(edge, refs.get(i).getTop());
			edge -= margin; vertical = false;
		} else if ("bottom".equals(d)) {
			edge = -Float.MAX_VALUE;
			for (int i = 0; i < refs.size(); i++) edge = Math.max(edge, refs.get(i).getBottom());
			edge += margin; vertical = false;
		} else if ("start".equals(d) || "left".equals(d)) {
			edge = Float.MAX_VALUE;
			for (int i = 0; i < refs.size(); i++) edge = Math.min(edge, refs.get(i).getLeft());
			edge -= margin; vertical = true;
		} else {                                     // end / right (default)
			edge = -Float.MAX_VALUE;
			for (int i = 0; i < refs.size(); i++) edge = Math.max(edge, refs.get(i).getRight());
			edge += margin; vertical = true;
		}
		if (vertical) canvas.drawLine(edge, 0f, edge, ph, line);
		else canvas.drawLine(0f, edge, pw, edge, line);
		tag(canvas, vertical ? edge + 4f * dp : 4f * dp, vertical ? 4f * dp : edge + 4f * dp);
		return true;
	}

	private boolean drawBox(Canvas canvas, View parent) {
		java.util.ArrayList<View> refs = referenced(parent);
		if (refs.isEmpty()) return false;
		float l = Float.MAX_VALUE, t = Float.MAX_VALUE, r = -Float.MAX_VALUE, b = -Float.MAX_VALUE;
		for (int i = 0; i < refs.size(); i++) {
			View v = refs.get(i);
			l = Math.min(l, v.getLeft()); t = Math.min(t, v.getTop());
			r = Math.max(r, v.getRight()); b = Math.max(b, v.getBottom());
		}
		float pad = 4f * dp;
		RectF box = new RectF(l - pad, t - pad, r + pad, b + pad);
		Paint tint = new Paint(Paint.ANTI_ALIAS_FLAG);
		tint.setStyle(Paint.Style.FILL);
		tint.setColor((line.getColor() & 0x00FFFFFF) | 0x14000000);
		canvas.drawRoundRect(box, 6f * dp, 6f * dp, tint);
		canvas.drawRoundRect(box, 6f * dp, 6f * dp, line);
		tag(canvas, box.left + 4f * dp, box.top - 8f * dp < 0 ? box.top + 2f * dp : box.top - 8f * dp);
		return true;
	}
}
