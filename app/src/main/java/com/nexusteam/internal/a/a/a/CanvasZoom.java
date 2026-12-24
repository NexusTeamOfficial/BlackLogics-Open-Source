package com.nexusteam.internal;

import android.content.Context;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;

/**
 * Zoom + pan MODEL of the design canvas (v5).
 *
 * <p>Old versions scaled the design <i>root</i> inside the frame. That is why zoom-out showed a
 * white strip around a shrunk black box, zoom-in clipped the layout, and the blueprint overlay
 * (which only knew the frame's scale) was drawn in the wrong place.</p>
 *
 * <p>Now this class only stores the numbers. {@code ViewEditor.a()} multiplies them into the
 * scale/position of the WHOLE device frame (status bar + toolbar + design), so everything that
 * reads {@code getScaleX()} (hit-testing, drag &amp; drop, blueprint) stays correct at any zoom.</p>
 *
 * <ul>
 *   <li>{@code scale} is relative to "fit" (1.0 = the frame exactly fits the canvas).</li>
 *   <li>{@code tx/ty} are the pan offset in px.</li>
 *   <li>Gestures: 2 fingers = pinch + pan, 3 fingers = back to fit.</li>
 * </ul>
 */
public final class CanvasZoom {

	public static final float MIN_SCALE = 0.5f;
	public static final float MAX_SCALE = 5.0f;
	/** Button step (multiplicative, so every press feels the same at any zoom). */
	public static final float STEP = 1.25f;

	private final ScaleGestureDetector scaleDetector;

	private float scale = 1.0f;
	private float tx = 0.0f;
	private float ty = 0.0f;

	private float lastX = 0.0f;
	private float lastY = 0.0f;
	private boolean panning = false;
	private boolean gesture = false;

	private Runnable onChanged;

	/** {@code target} is only used for its Context; the model never transforms it. */
	public CanvasZoom(View target) {
		Context context = target.getContext();
		this.scaleDetector = new ScaleGestureDetector(context,
				new ScaleGestureDetector.SimpleOnScaleGestureListener() {
					public boolean onScale(ScaleGestureDetector detector) {
						float factor = detector.getScaleFactor();
						float next = scale * factor;
						if (next < MIN_SCALE) factor = MIN_SCALE / scale;
						if (next > MAX_SCALE) factor = MAX_SCALE / scale;
						// pan offset is relative to the frame centre, so a pinch around the
						// centre keeps tx/ty; the focus shift is added by the pan below
						scale = scale * factor;
						tx = tx * factor;
						ty = ty * factor;
						changed();
						return true;
					}
				});
		this.scaleDetector.setQuickScaleEnabled(false);
	}

	/** True while a 2-finger gesture is running (ViewEditor keeps intercepting until it ends). */
	public boolean isGesture() {
		return gesture;
	}

	/** True when the event was consumed by a zoom / pan / reset gesture. */
	public boolean onTouch(MotionEvent event) {
		if (event == null) return false;
		int pointers = event.getPointerCount();
		int action = event.getActionMasked();

		if (pointers >= 3 && action == MotionEvent.ACTION_POINTER_DOWN) {
			reset();
			gesture = true;
			return true;
		}
		if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
			panning = false;
			gesture = false;
			return true;
		}
		if (pointers < 2) {
			panning = false;
			if (action == MotionEvent.ACTION_POINTER_UP) gesture = false;
			return gesture;
		}
		gesture = true;
		scaleDetector.onTouchEvent(event);

		float cx = (event.getX(0) + event.getX(1)) / 2f;
		float cy = (event.getY(0) + event.getY(1)) / 2f;
		if (action == MotionEvent.ACTION_POINTER_DOWN || !panning) {
			lastX = cx;
			lastY = cy;
			panning = true;
		} else if (action == MotionEvent.ACTION_MOVE) {
			tx += cx - lastX;
			ty += cy - lastY;
			lastX = cx;
			lastY = cy;
			changed();
		}
		if (action == MotionEvent.ACTION_POINTER_UP) {
			panning = false;
		}
		return true;
	}

	public float getScale() {
		return scale;
	}

	public float getTx() {
		return tx;
	}

	public float getTy() {
		return ty;
	}

	/** Lets the editor clamp the pan so the frame can never be lost off screen. */
	public void setPan(float x, float y) {
		tx = x;
		ty = y;
	}

	public void setScale(float value) {
		scale = Math.max(MIN_SCALE, Math.min(MAX_SCALE, value));
		changed();
	}

	/** Back to "fit": frame centred, whole device visible. */
	public void reset() {
		scale = 1.0f;
		tx = 0.0f;
		ty = 0.0f;
		changed();
	}

	private void changed() {
		if (onChanged != null) {
			try {
				onChanged.run();
			} catch (Throwable ignored) {
			}
		}
	}

	/** Called after every zoom / pan / reset (the editor re-fits the frame and updates the label). */
	public void setOnChanged(Runnable r) {
		this.onChanged = r;
	}

	/** Button zoom: keeps the current pan (scaled), so the view does not jump. */
	public void zoomIn() {
		float next = Math.min(MAX_SCALE, scale * STEP);
		float f = next / scale;
		tx *= f;
		ty *= f;
		scale = next;
		changed();
	}

	public void zoomOut() {
		float next = Math.max(MIN_SCALE, scale / STEP);
		float f = next / scale;
		tx *= f;
		ty *= f;
		scale = next;
		if (Math.abs(scale - 1.0f) < 0.02f) {
			// snap back to fit so the user can always find "fit" again
			scale = 1.0f;
			tx = 0.0f;
			ty = 0.0f;
		}
		changed();
	}

	public static String label(float scale) {
		return Math.round(scale * 100) + "%";
	}
}
