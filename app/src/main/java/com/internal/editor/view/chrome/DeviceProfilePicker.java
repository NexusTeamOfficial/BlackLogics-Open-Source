package com.nexusteam.internal.editor.view.chrome;

import android.content.Context;
import android.content.DialogInterface;
import android.text.InputType;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * "More device sizes" sheet: every preset plus a custom width/height.
 *
 * <p>The three segments on the canvas cover the common case in one tap; this dialog is for the exact
 * size ("Pixel 7", "Tab S8", "1280 × 800 desktop") and is opened by the ⋮ button or a long-press on
 * the switcher, so the canvas never shows a long dropdown.</p>
 */
public final class DeviceProfilePicker {

	public interface Callback {
		void onProfilePicked(CanvasDeviceProfile profile);
	}

	private DeviceProfilePicker() {
	}

	public static void show(final Context context, CanvasDeviceProfile current, final Callback callback) {
		if (context == null || callback == null) return;
		boolean hindi = ChromeStrings.hindi();
		final CanvasDeviceProfile[] profiles = CanvasDeviceProfile.all();
		CharSequence[] labels = new CharSequence[profiles.length + 1];
		int checked = -1;
		for (int i = 0; i < profiles.length; i++) {
			labels[i] = profiles[i].label(hindi) + "  ·  " + profiles[i].dimensions(hindi);
			if (current != null && !current.isCustom() && profiles[i].id().equals(current.id())
					&& profiles[i].isLandscape() == current.isLandscape()) {
				checked = i;
			}
		}
		labels[profiles.length] = ChromeStrings.customSize();

		final int checkedIndex = checked;
		new MaterialAlertDialogBuilder(context)
				.setTitle(ChromeStrings.pickDevice())
				.setSingleChoiceItems(labels, checkedIndex, new DialogInterface.OnClickListener() {
					@Override
					public void onClick(DialogInterface dialog, int which) {
						dialog.dismiss();
						if (which >= 0 && which < profiles.length) {
							callback.onProfilePicked(profiles[which]);
						} else {
							askCustomSize(context, callback);
						}
					}
				})
				.setNegativeButton(android.R.string.cancel, null)
				.show();
	}

	private static void askCustomSize(Context context, final Callback callback) {
		if (context == null) return;
		float density = context.getResources().getDisplayMetrics().density;
		int pad = Math.round(16 * density);

		LinearLayout column = new LinearLayout(context);
		column.setOrientation(LinearLayout.VERTICAL);
		column.setPadding(pad, pad, pad, 0);

		final EditText width = new EditText(context);
		width.setInputType(InputType.TYPE_CLASS_NUMBER);
		width.setHint(ChromeStrings.customWidth());
		width.setText("412");
		column.addView(width, new LinearLayout.LayoutParams(
				ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

		final EditText height = new EditText(context);
		height.setInputType(InputType.TYPE_CLASS_NUMBER);
		height.setHint(ChromeStrings.customHeight());
		height.setText("915");
		column.addView(height, new LinearLayout.LayoutParams(
				ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

		new MaterialAlertDialogBuilder(context)
				.setTitle(ChromeStrings.customSize())
				.setView(column)
				.setNegativeButton(android.R.string.cancel, null)
				.setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
					@Override
					public void onClick(DialogInterface dialog, int which) {
						int w = parseInt(width.getText().toString(), 412);
						int h = parseInt(height.getText().toString(), 915);
						callback.onProfilePicked(CanvasDeviceProfile.custom(w, h));
					}
				})
				.show();
	}

	private static int parseInt(String value, int fallback) {
		try {
			return Integer.parseInt(value.trim());
		} catch (Throwable ignored) {
			return fallback;
		}
	}

}
