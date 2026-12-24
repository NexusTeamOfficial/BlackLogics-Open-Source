package com.nexusteam.internal.editor.view.chrome;

import android.content.Context;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;

/**
 * Controller of the canvas chrome.
 *
 * <p><b>v6 — clean canvas.</b> v4/v5 put four controls (device switcher, zoom pill, blueprint
 * toggle, RUN bar) in a row above the canvas. On a 360dp phone that row was as tall as 48dp and as
 * wide as the whole screen, and it still could not show everything: the zoom percentage was the
 * least useful thing on it and the blueprint switch was hidden behind a horizontal scroll.</p>
 *
 * <p>Now the chrome is <b>one slim bar</b> with a single chip — the device the design is previewed
 * on — and everything else (device sizes, orientation, preview size, blueprint, view ids, grid,
 * rulers, safe-area guides, snap, reset) lives in one <b>Canvas &amp; build</b> sheet that opens
 * from that chip. Nothing floats over the design any more, so this class no longer places views:
 * it owns the state, persists it and tells the editor what changed.</p>
 *
 * <p>The public methods the editor and the host activity already used are kept
 * ({@link #applyProfile(CanvasDeviceProfile, boolean)}, {@link #setBottomReserved(int)},
 * {@link #refresh()}, {@link #handleKeyEvent(KeyEvent)}, {@link #onCanvasTouch(MotionEvent)},
 * {@link #getTopBandHeight()}), so the rest of the editor did not have to change.</p>
 */
public class CanvasChrome {

	/** Host callbacks — the editor does the real work, the chrome only asks. */
	public interface Listener {
		/** RUN tapped in the Build tab. */
		void onRun();

		/** "Build tools" tapped in the Build tab. */
		void onTools();

		/** A different device frame / orientation was chosen. */
		void onProfileChanged(CanvasDeviceProfile profile);

		/** Blueprint switched on or off. */
		void onBlueprintChanged(boolean active);

		/** Any other setting changed (grid, rulers, ids, snap, preview size...). */
		void onSettingsChanged(CanvasSettings settings);

		/** "Fit" tapped on the bar, or three fingers on the canvas. */
		void onFitRequested();

		/** "Play animation" tapped in Canvas settings — replay the screen entrance (v28). */
		void onPlayAnimation();
	}

	private final Context context;

	private Listener listener;
	private CanvasSettings settings;
	private CanvasDeviceProfile profile;
	private CanvasBar bar;
	private View hostView;

	/** px the properties panel covers (the frame must end above it). */
	private int bottomReserved;

	/** Last fit scale reported by the editor, so the bar knows whether "Fit" is useful. */
	private float lastScale = -1f;
	private float lastFitScale = -1f;

	public CanvasChrome(Context context) {
		this.context = context;
		this.settings = CanvasChromePrefs.loadSettings(context);
		this.profile = this.settings.profile();
	}

	// ---------------------------------------------------------------- wiring

	/** Host view used for dp measurements (the bar, or the editor when the bar is not there). */
	public void bind(View host) {
		if (host != null) this.hostView = host;
	}

	public void attachBar(CanvasBar bar) {
		this.bar = bar;
		if (bar != null) {
			this.hostView = bar;
			bar.applySpec(CanvasUiSpec.ofPixels(bar.getResources().getDisplayMetrics().widthPixels,
					bar.getResources().getDisplayMetrics().heightPixels,
					bar.getResources().getDisplayMetrics().density));
			bar.setListener(new CanvasBar.Listener() {
				@Override
				public void onOpenSettings() {
					showSettings();
				}

				@Override
				public void onFit() {
					if (listener != null) listener.onFitRequested();
				}

				@Override
				public void onRotate() {
					rotate();
				}
			});
		}
		updateBar();
	}

	public void setListener(Listener listener) {
		this.listener = listener;
	}

	public Context getContext() {
		return context;
	}

	// ---------------------------------------------------------------- state

	public CanvasSettings getSettings() {
		return settings;
	}

	/** The sheet asks the host to run / open build tools through the same listener. */
	public Listener listenerForSheet() {
		return listener;
	}

	/** Live device frame. */
	public CanvasDeviceProfile getProfile() {
		return profile;
	}

	/** Applies a whole settings object (from the sheet) once: persist, notify, refresh the bar. */
	public void apply(CanvasSettings next, boolean persist) {
		if (next == null) return;
		CanvasSettings before = settings;
		settings = next.copy();
		profile = settings.profile();
		if (persist) CanvasChromePrefs.saveSettings(context, settings);

		boolean profileChanged = before == null
				|| !sameText(before.profileId, settings.profileId)
				|| before.customWidthDp != settings.customWidthDp
				|| before.customHeightDp != settings.customHeightDp;

		if (profileChanged) {
			CanvasChromePrefs.saveProfile(context, profile);
			if (listener != null) listener.onProfileChanged(profile);
		}
		if (listener != null) listener.onSettingsChanged(settings);
		updateBar();
	}

	/** Kept for the editor: updates the frame without calling back into it. */
	public void applyProfile(CanvasDeviceProfile next, boolean notify) {
		if (next == null) return;
		profile = next;
		settings.withProfile(next);
		CanvasChromePrefs.saveProfile(context, profile);
		if (notify && listener != null) listener.onProfileChanged(profile);
		updateBar();
	}

	public boolean isBlueprintActive() {
		return settings.blueprint;
	}

	/** Blueprint switch, from the sheet, a shortcut or the editor restoring its state. */
	public void setBlueprintActive(boolean active, boolean notify) {
		if (settings.blueprint == active) return;
		settings.blueprint = active;
		CanvasChromePrefs.saveSettings(context, settings);
		if (notify && listener != null) listener.onBlueprintChanged(active);
		updateBar();
	}

	public void rotate() {
		CanvasDeviceProfile rotated = profile.rotated();
		settings.withProfile(rotated);
		apply(settings, true);
	}

	/** Puts every toggle back to its default and keeps the current device. */
	public void resetOptions() {
		apply(settings.resetOptions(), true);
	}

	// ---------------------------------------------------------------- bar

	/** Editor reports the scale it just used (fit scale + user zoom). */
	public void onScaleChanged(float scale, float fitScale) {
		lastScale = scale;
		lastFitScale = fitScale;
		if (bar != null) bar.setZoomed(isZoomed());
	}

	public boolean isZoomed() {
		if (lastScale <= 0f || lastFitScale <= 0f) return false;
		return Math.abs(lastScale - lastFitScale) > 0.01f;
	}

	private void updateBar() {
		if (bar == null) return;
		bar.applyState(profile, settings);
		bar.setZoomed(isZoomed());
	}

	/** Re-applies sizes after a rotation / window resize (tablet ⇄ desktop, freeform window). */
	public void refresh() {
		updateBar();
	}

	// ---------------------------------------------------------------- sheet

	/** Opens the Canvas &amp; build sheet. */
	public void showSettings() {
		View anchor = hostView != null ? hostView : bar;
		try {
			new CanvasSettingsSheet(context, this, anchor).show();
		} catch (Throwable ignored) {
			// a dead activity (rotation race) must not crash the editor
		}
	}

	// ---------------------------------------------------------------- input

	/** px of the canvas the properties panel covers (0 when it is hidden). */
	public void setBottomReserved(int px) {
		bottomReserved = Math.max(0, px);
	}

	public int getBottomReserved() {
		return bottomReserved;
	}

	/** The bar sits outside the canvas, so the canvas reserves no band for it. */
	public int getTopBandHeight() {
		return 0;
	}

	/** No control floats over the design any more. */
	public int getBottomBandHeight() {
		return 0;
	}

	/** v4/v5 compatibility: the chrome is always a bar now. */
	public void setToolbarMode(boolean value) {
	}

	/**
	 * Shortcuts for emulator / Chromebook users. Returns true when the key was consumed.
	 *
	 * <p>{@code Ctrl B} blueprint, {@code Ctrl G} grid, {@code Ctrl R} rotate, {@code Ctrl K} open
	 * the canvas sheet, {@code F5} run. Zoom keys stay in the editor.</p>
	 */
	public boolean handleKeyEvent(KeyEvent event) {
		if (event == null || event.getAction() != KeyEvent.ACTION_DOWN) return false;
		int key = event.getKeyCode();
		boolean ctrl = (event.getMetaState() & KeyEvent.META_CTRL_ON) != 0
				|| (event.getMetaState() & KeyEvent.META_META_ON) != 0;
		if (ctrl && key == KeyEvent.KEYCODE_B) {
			setBlueprintActive(!settings.blueprint, true);
			return true;
		}
		if (ctrl && key == KeyEvent.KEYCODE_G) {
			settings.grid = !settings.grid;
			apply(settings, true);
			return true;
		}
		if (ctrl && key == KeyEvent.KEYCODE_R) {
			rotate();
			return true;
		}
		if (ctrl && key == KeyEvent.KEYCODE_K) {
			showSettings();
			return true;
		}
		if (key == KeyEvent.KEYCODE_F5) {
			if (listener != null) listener.onRun();
			return true;
		}
		return false;
	}

	/** Kept so the editor's touch hook keeps compiling; the bar is not over the canvas. */
	public void onCanvasTouch(MotionEvent event) {
	}

	private static boolean sameText(String a, String b) {
		return a == null ? b == null : a.equals(b);
	}
}
