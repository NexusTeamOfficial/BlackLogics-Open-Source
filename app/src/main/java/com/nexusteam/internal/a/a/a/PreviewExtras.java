package com.nexusteam.internal;

import android.content.Context;
import android.graphics.Color;
import android.text.TextUtils;
import android.view.View;
import android.widget.CalendarView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.nexusteam.internal.beans.ViewBean;

/**
 * Canvas preview for the attributes that no applier read yet.
 *
 * <p>{@link ViewAttrs#applyAttrs} and {@link DesignTimeValues#apply} already cover most widgets
 * (buttonTint included); these were offered in the property panel and written to the generated XML
 * but did nothing on the canvas, so the preview never matched the app: {@code ellipsize},
 * {@code lineSpacingExtra}, {@code maxWidth}/{@code maxHeight}, {@code showDividers},
 * {@code minDate}/{@code maxDate}, {@code endIconDrawable}, {@code passwordToggleEnabled} and
 * {@code app:badge_text}.</p>
 *
 * <p>Every call is guarded: an unknown or unresolvable value leaves the widget exactly as it was.
 * Java 7 only.</p>
 */
public final class PreviewExtras {

	private PreviewExtras() {
	}

	public static void apply(View view, ViewBean bean) {
		if (view == null || bean == null) return;
		try { applyText(view, bean); } catch (Throwable ignored) {}
		try { applyLinear(view, bean); } catch (Throwable ignored) {}
		try { applyCalendar(view, bean); } catch (Throwable ignored) {}
		try { applyTextInputLayout(view, bean); } catch (Throwable ignored) {}
		try { applyBadge(view, bean); } catch (Throwable ignored) {}
	}

	// ------------------------------------------------------------------ text

	private static void applyText(View view, ViewBean bean) {
		if (!(view instanceof TextView)) return;
		TextView tv = (TextView) view;

		String ellipsize = first(bean, "android:ellipsize");
		if (ellipsize.length() > 0) {
			TextUtils.TruncateAt where = truncateAt(ellipsize);
			if (where != null) tv.setEllipsize(where);
		}

		float extra = dimen(view.getContext(), first(bean, "android:lineSpacingExtra"), -1f);
		if (extra >= 0f) {
			float mult = 1f;
			String ls = first(bean, "android:lineSpacingMultiplier");
			if (ls.length() > 0) {
				try { mult = Float.parseFloat(ls.trim()); } catch (Throwable ignored) {}
			}
			tv.setLineSpacing(extra, mult <= 0f ? 1f : mult);
		}

		float maxWidth = dimen(view.getContext(), first(bean, "android:maxWidth"), -1f);
		if (maxWidth > 0f) tv.setMaxWidth((int) maxWidth);
		float maxHeight = dimen(view.getContext(), first(bean, "android:maxHeight"), -1f);
		if (maxHeight > 0f) tv.setMaxHeight((int) maxHeight);
	}

	private static TextUtils.TruncateAt truncateAt(String value) {
		String v = value.trim().toLowerCase(java.util.Locale.US);
		if (v.startsWith("start")) return TextUtils.TruncateAt.START;
		if (v.startsWith("middle")) return TextUtils.TruncateAt.MIDDLE;
		if (v.startsWith("end")) return TextUtils.TruncateAt.END;
		if (v.startsWith("marquee")) return TextUtils.TruncateAt.MARQUEE;
		return null;
	}

	// ------------------------------------------------------------------ LinearLayout

	private static void applyLinear(View view, ViewBean bean) {
		if (!(view instanceof LinearLayout)) return;
		String token = first(bean, "android:showDividers");
		if (token.length() == 0) return;
		int flags = 0;
		String v = token.toLowerCase(java.util.Locale.US);
		if (v.contains("beginning")) flags |= LinearLayout.SHOW_DIVIDER_BEGINNING;
		if (v.contains("middle")) flags |= LinearLayout.SHOW_DIVIDER_MIDDLE;
		if (v.contains("end")) flags |= LinearLayout.SHOW_DIVIDER_END;
		if (flags != 0) ((LinearLayout) view).setShowDividers(flags);
	}

	// ------------------------------------------------------------------ CalendarView

	private static void applyCalendar(View view, ViewBean bean) {
		if (!(view instanceof CalendarView)) return;
		CalendarView calendar = (CalendarView) view;
		long min = millis(first(bean, "android:minDate"));
		if (min > 0L) calendar.setMinDate(min);
		long max = millis(first(bean, "android:maxDate"));
		if (max > 0L) calendar.setMaxDate(max);
	}

	/** Accepts plain millis (what the panel stores) and ignores anything else. */
	private static long millis(String value) {
		if (value == null) return -1L;
		String v = value.trim();
		if (v.length() == 0) return -1L;
		try {
			return Long.parseLong(v);
		} catch (Throwable ignored) {
			return -1L;
		}
	}

	// ------------------------------------------------------------------ TextInputLayout

	private static void applyTextInputLayout(View view, ViewBean bean) {
		if (!(view instanceof com.google.android.material.textfield.TextInputLayout)) return;
		com.google.android.material.textfield.TextInputLayout til =
				(com.google.android.material.textfield.TextInputLayout) view;

		String endIcon = first(bean, "app:endIconDrawable");
		if (endIcon.length() > 0) {
			int id = drawableId(view.getContext(), endIcon);
			if (id != 0) {
				try {
					til.setEndIconDrawable(id);
					til.setEndIconMode(com.google.android.material.textfield.TextInputLayout.END_ICON_CUSTOM);
				} catch (Throwable ignored) {}
			}
		}

		String password = first(bean, "app:passwordToggleEnabled");
		if (password.length() > 0 && truthy(password)) {
			try {
				til.setEndIconMode(
						com.google.android.material.textfield.TextInputLayout.END_ICON_PASSWORD_TOGGLE);
			} catch (Throwable ignored) {}
		}
	}

	// ------------------------------------------------------------------ badge

	private static void applyBadge(View view, ViewBean bean) {
		if (!(view instanceof BadgeViewWidget)) return;
		String text = first(bean, "app:badge_text");
		if (text.length() > 0) ((BadgeViewWidget) view).setBadgeText(text);
	}

	// ------------------------------------------------------------------ helpers

	/** First non-empty value of the given attribute keys. */
	private static String first(ViewBean bean, String... keys) {
		for (int i = 0; i < keys.length; i++) {
			String v = ViewAttrs.get(bean, keys[i]);
			if (v != null && v.trim().length() > 0) return v.trim();
		}
		return "";
	}

	private static boolean truthy(String value) {
		String v = value.trim().toLowerCase(java.util.Locale.US);
		return "true".equals(v) || "1".equals(v);
	}

	private static float dimen(Context context, String token, float fallback) {
		if (token == null || token.length() == 0) return fallback;
		try {
			float px = com.nexusteam.internal.ResourceResolver.resolveDimen(context, token, fallback);
			if (px >= 0f) return px;
		} catch (Throwable ignored) {}
		try {
			String v = token.trim().toLowerCase(java.util.Locale.US);
			if (v.endsWith("dp") || v.endsWith("dip")) {
				v = v.substring(0, v.length() - 2);
			} else if (v.endsWith("sp")) {
				v = v.substring(0, v.length() - 2);
				return Float.parseFloat(v.trim())
						* context.getResources().getDisplayMetrics().scaledDensity;
			} else if (v.endsWith("px")) {
				v = v.substring(0, v.length() - 2);
			}
			return Float.parseFloat(v.trim()) * context.getResources().getDisplayMetrics().density;
		} catch (Throwable ignored) {}
		return fallback;
	}

	private static int drawableId(Context context, String token) {
		try {
			String name = com.nexusteam.internal.ResourceResolver.projectResourceName(token);
			if (name.startsWith("@")) name = name.substring(name.lastIndexOf('/') + 1);
			int id = context.getResources().getIdentifier(name, "drawable", context.getPackageName());
			if (id != 0) return id;
			java.io.File file = com.nexusteam.internal.ResourceResolver.findDrawableFile(name);
			if (file != null && file.isFile()) {
				return context.getResources().getIdentifier(
						stripExtension(file.getName()), "drawable", context.getPackageName());
			}
		} catch (Throwable ignored) {}
		return 0;
	}

	private static String stripExtension(String name) {
		int dot = name.lastIndexOf('.');
		return dot > 0 ? name.substring(0, dot) : name;
	}
}
