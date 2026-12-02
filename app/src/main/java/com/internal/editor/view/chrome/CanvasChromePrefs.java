package com.nexusteam.internal.editor.view.chrome;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Remembers the canvas state between launches.
 *
 * <p>v6 stores the whole {@link CanvasSettings} object as one line, so a new toggle never needs a
 * new preference key and "reset canvas" is a single write. The old per-key helpers stay for the
 * device profile, because other editor code still asks for it directly.</p>
 *
 * <p>Stored device-wide (not per project): these are habits of the developer, not properties of one
 * layout.</p>
 */
public final class CanvasChromePrefs {

	private static final String FILE = "ve_canvas_chrome";
	private static final String KEY_PROFILE = "profile_id";
	private static final String KEY_CUSTOM_W = "custom_w";
	private static final String KEY_CUSTOM_H = "custom_h";
	private static final String KEY_BLUEPRINT = "blueprint";
	private static final String KEY_ZOOM = "zoom";
	private static final String KEY_SETTINGS = "settings_v6";

	private CanvasChromePrefs() {
	}

	private static SharedPreferences prefs(Context context) {
		return context.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
	}

	// ---- the whole settings object ---------------------------------------

	public static CanvasSettings loadSettings(Context context) {
		if (context == null) return new CanvasSettings();
		try {
			CanvasSettings settings = CanvasSettings.fromStorage(
					prefs(context).getString(KEY_SETTINGS, null));
			// first run after an update: keep the device the developer already had
			if (!prefs(context).contains(KEY_SETTINGS)) {
				settings.withProfile(loadProfile(context));
			}
			return settings;
		} catch (Throwable ignored) {
			return new CanvasSettings();
		}
	}

	public static void saveSettings(Context context, CanvasSettings settings) {
		if (context == null || settings == null) return;
		try {
			prefs(context).edit().putString(KEY_SETTINGS, settings.toStorage()).apply();
		} catch (Throwable ignored) {
		}
	}

	// ---- device profile (kept for the rest of the editor) -----------------

	public static CanvasDeviceProfile loadProfile(Context context) {
		try {
			SharedPreferences p = prefs(context);
			String id = p.getString(KEY_PROFILE, CanvasDeviceProfile.phone().persistId());
			if (id != null && id.startsWith("custom")) {
				int w = p.getInt(KEY_CUSTOM_W, 412);
				int h = p.getInt(KEY_CUSTOM_H, 915);
				return CanvasDeviceProfile.custom(w, h);
			}
			return CanvasDeviceProfile.byId(id);
		} catch (Throwable ignored) {
			return CanvasDeviceProfile.phone();
		}
	}

	public static void saveProfile(Context context, CanvasDeviceProfile profile) {
		if (context == null || profile == null) return;
		try {
			SharedPreferences.Editor editor = prefs(context).edit();
			if (profile.isCustom()) {
				editor.putString(KEY_PROFILE, "custom");
				editor.putInt(KEY_CUSTOM_W, profile.widthDp());
				editor.putInt(KEY_CUSTOM_H, profile.heightDp());
			} else {
				editor.putString(KEY_PROFILE, profile.persistId());
			}
			editor.apply();
		} catch (Throwable ignored) {
		}
	}

	public static boolean blueprint(Context context) {
		try {
			return prefs(context).getBoolean(KEY_BLUEPRINT, false);
		} catch (Throwable ignored) {
			return false;
		}
	}

	public static void saveBlueprint(Context context, boolean active) {
		try {
			prefs(context).edit().putBoolean(KEY_BLUEPRINT, active).apply();
		} catch (Throwable ignored) {
		}
	}

	public static float zoom(Context context) {
		try {
			return prefs(context).getFloat(KEY_ZOOM, 1.0f);
		} catch (Throwable ignored) {
			return 1.0f;
		}
	}

	public static void saveZoom(Context context, float zoom) {
		try {
			prefs(context).edit().putFloat(KEY_ZOOM, zoom).apply();
		} catch (Throwable ignored) {
		}
	}
}
