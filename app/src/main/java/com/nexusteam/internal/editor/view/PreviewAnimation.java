package com.nexusteam.internal.editor.view;

import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;

import com.nexusteam.internal.kp;

/**
 * Animation preview of the design canvas (Canvas settings → "Animate preview").
 *
 * <p>Nothing here touches the saved XML: it only plays the small "enter" motion an app shows when
 * a screen or a widget appears, so the designer can see how the layout will feel. Every call is
 * guarded — a widget that refuses an animator must never take the editor down.</p>
 *
 * <p>Two motions:</p>
 * <ul>
 *   <li>{@link #enter(View)} — one widget fades in and rises a few dp (used when a widget is
 *       dropped on the canvas).</li>
 *   <li>{@link #screen(ViewGroup)} — the children of a screen appear one after another, the way a
 *       real activity builds up (used by the "Play animation" row in Canvas settings).</li>
 * </ul>
 */
public final class PreviewAnimation {

	private static final int ENTER_MS = 220;
	private static final int SCREEN_MS = 260;
	private static final int STAGGER_MS = 45;
	/** How far a widget rises while it fades in. */
	private static final float RISE_DP = 10.0f;

	private PreviewAnimation() {
	}

	/** Fade + rise for a single widget. Safe on any view (including null). */
	public static void enter(View view) {
		if (view == null) return;
		try {
			float rise = kp.a(view.getContext(), RISE_DP);
			view.setAlpha(0.0f);
			view.setTranslationY(rise);
			view.animate()
					.alpha(1.0f)
					.translationY(0.0f)
					.setDuration(ENTER_MS)
					.setInterpolator(new DecelerateInterpolator())
					.start();
		} catch (Throwable ignored) {
			reset(view);
		}
	}

	/**
	 * Staggered entrance for a whole screen: every direct child of {@code root} fades in and rises,
	 * one after another. A second call cancels the running one (the user can tap Play twice).
	 */
	public static void screen(ViewGroup root) {
		if (root == null) return;
		int count = root.getChildCount();
		if (count <= 0) return;
		for (int i = 0; i < count; i++) {
			View child = root.getChildAt(i);
			if (child == null) continue;
			try {
				float rise = kp.a(child.getContext(), RISE_DP);
				child.animate().cancel();
				child.setAlpha(0.0f);
				child.setTranslationY(rise);
				child.animate()
						.alpha(1.0f)
						.translationY(0.0f)
						.setStartDelay((long) i * STAGGER_MS)
						.setDuration(SCREEN_MS)
						.setInterpolator(new DecelerateInterpolator())
						.start();
			} catch (Throwable ignored) {
				reset(child);
			}
		}
	}

	/** Puts the view back to "no animation" — used when the feature is switched off. */
	public static void reset(View view) {
		if (view == null) return;
		try {
			view.animate().cancel();
			view.setAlpha(1.0f);
			view.setTranslationY(0.0f);
		} catch (Throwable ignored) {
		}
	}

	/** Clears a running / half finished entrance from a whole tree. */
	public static void resetTree(View view) {
		if (view == null) return;
		reset(view);
		if (!(view instanceof ViewGroup)) return;
		ViewGroup group = (ViewGroup) view;
		for (int i = 0; i < group.getChildCount(); i++) {
			resetTree(group.getChildAt(i));
		}
	}
}
