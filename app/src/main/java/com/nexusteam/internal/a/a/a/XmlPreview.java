package com.nexusteam.internal;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Live XML preview — shows the generated layout XML for the current project file and copies it.
 *
 * <p>The generator lives on the host activity ({@code getXMLCode()}), so it is called through
 * reflection: no compile-time dependency on the app module.</p>
 */
public final class XmlPreview {

	private XmlPreview() {
	}

	public static void show(Context ctx) {
		if (ctx == null) return;
		try {
			String xml = readXml(ctx);
			if (xml == null) xml = "";
			if (xml.trim().length() == 0) xml = "<!-- no layout loaded -->";

			LinearLayout root = new LinearLayout(ctx);
			root.setOrientation(LinearLayout.VERTICAL);
			root.setPadding(dp(ctx, 18), dp(ctx, 14), dp(ctx, 18), dp(ctx, 18));

			GradientDrawable bg = new GradientDrawable();
			float r = dp(ctx, 28);
			bg.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
			bg.setColor(color(ctx, com.google.android.material.R.attr.colorSurfaceContainerHigh, 0xFF211F26));
			root.setBackground(bg);

			View handle = new View(ctx);
			GradientDrawable hb = new GradientDrawable();
			hb.setCornerRadius(dp(ctx, 2));
			hb.setColor(color(ctx, com.google.android.material.R.attr.colorOutlineVariant, 0xFF49454F));
			handle.setBackground(hb);
			LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(dp(ctx, 36), dp(ctx, 4));
			hp.gravity = Gravity.CENTER_HORIZONTAL;
			hp.bottomMargin = dp(ctx, 10);
			root.addView(handle, hp);

			TextView title = new TextView(ctx);
			title.setText("Layout XML");
			title.setTextSize(17.0f);
			title.setTypeface(null, Typeface.BOLD);
			title.setTextColor(color(ctx, com.google.android.material.R.attr.colorOnSurface, 0xFFE6E1E5));
			root.addView(title);

			TextView size = new TextView(ctx);
			size.setText(xml.length() + " chars · generated from the current beans");
			size.setTextSize(11.0f);
			size.setTextColor(color(ctx, com.google.android.material.R.attr.colorOnSurfaceVariant, 0xFFCAC4D0));
			LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-2, -2);
			sp.bottomMargin = dp(ctx, 8);
			root.addView(size, sp);

			final TextView code = new TextView(ctx);
			code.setText(xml);
			code.setTextSize(10.5f);
			code.setTypeface(Typeface.MONOSPACE);
			code.setTextIsSelectable(true);
			code.setTextColor(color(ctx, com.google.android.material.R.attr.colorOnSurface, 0xFFE6E1E5));
			code.setPadding(dp(ctx, 10), dp(ctx, 10), dp(ctx, 10), dp(ctx, 10));
			GradientDrawable codeBg = new GradientDrawable();
			codeBg.setCornerRadius(dp(ctx, 12));
			codeBg.setColor(color(ctx, com.google.android.material.R.attr.colorSurfaceContainer, 0xFF1D1B20));
			code.setBackground(codeBg);

			HorizontalScrollView hsv = new HorizontalScrollView(ctx);
			hsv.addView(code);
			ScrollView vsv = new ScrollView(ctx);
			LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, dp(ctx, 320));
			vsv.addView(hsv);
			root.addView(vsv, cp);

			LinearLayout buttons = new LinearLayout(ctx);
			buttons.setOrientation(LinearLayout.HORIZONTAL);
			buttons.setGravity(Gravity.END);
			LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, -2);
			bp.topMargin = dp(ctx, 12);
			root.addView(buttons, bp);

			final android.app.Dialog dialog = new android.app.Dialog(ctx);
			final String finalXml = xml;
			TextView copy = pill(ctx, "Copy", false);
			TextView close = pill(ctx, "Close", true);
			copy.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) {
					try {
						ClipboardManager cm = (ClipboardManager) v.getContext()
								.getSystemService(Context.CLIPBOARD_SERVICE);
						cm.setPrimaryClip(ClipData.newPlainText("layout.xml", finalXml));
						Toast.makeText(v.getContext(), "XML copied", Toast.LENGTH_SHORT).show();
					} catch (Throwable ignored) {
					}
				}
			});
			close.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) {
					dialog.dismiss();
				}
			});
			LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(-2, -2);
			pp.setMargins(dp(ctx, 6), 0, 0, 0);
			buttons.addView(copy);
			buttons.addView(close, pp);

			dialog.setContentView(root);
			Window window = dialog.getWindow();
			if (window != null) {
				window.setBackgroundDrawable(new GradientDrawable());
				window.setGravity(Gravity.BOTTOM);
				WindowManager.LayoutParams wlp = window.getAttributes();
				wlp.width = ViewGroup.LayoutParams.MATCH_PARENT;
				window.setAttributes(wlp);
			}
			dialog.show();
			if (window != null) {
				window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
				window.setGravity(Gravity.BOTTOM);
			}
		} catch (Throwable ignored) {
		}
	}

	/** Calls the host activity's getXMLCode() through reflection (no compile dependency). */
	private static String readXml(Context ctx) {
		try {
			Activity activity = null;
			if (ctx instanceof Activity) {
				activity = (Activity) ctx;
			} else if (ctx instanceof android.content.ContextWrapper) {
				Context base = ((android.content.ContextWrapper) ctx).getBaseContext();
				if (base instanceof Activity) activity = (Activity) base;
			}
			if (activity == null) return "";
			java.lang.reflect.Method m = activity.getClass().getMethod("getXMLCode");
			Object out = m.invoke(activity);
			return out == null ? "" : String.valueOf(out);
		} catch (Throwable ignored) {
			return "";
		}
	}

	private static TextView pill(Context ctx, String text, boolean primary) {
		TextView b = new TextView(ctx);
		b.setText(text);
		b.setTextSize(13.0f);
		b.setTypeface(null, Typeface.BOLD);
		b.setGravity(Gravity.CENTER);
		b.setPadding(dp(ctx, 18), dp(ctx, 9), dp(ctx, 18), dp(ctx, 9));
		GradientDrawable bg = new GradientDrawable();
		bg.setCornerRadius(dp(ctx, 20));
		bg.setColor(primary
				? color(ctx, com.google.android.material.R.attr.colorPrimary, 0xFFD0BCFF)
				: color(ctx, com.google.android.material.R.attr.colorSurfaceContainerHigh, 0xFF36343B));
		b.setBackground(bg);
		b.setTextColor(primary
				? color(ctx, com.google.android.material.R.attr.colorOnPrimary, 0xFF381E72)
				: color(ctx, com.google.android.material.R.attr.colorOnSurface, 0xFFE6E1E5));
		return b;
	}

	private static int dp(Context ctx, int v) {
		return Math.round(v * ctx.getResources().getDisplayMetrics().density);
	}

	private static int color(Context ctx, int attrResId, int fallback) {
		try {
			TypedValue tv = new TypedValue();
			if (ctx.getTheme().resolveAttribute(attrResId, tv, true)) {
				if (tv.resourceId != 0) {
					if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) return ctx.getColor(tv.resourceId);
					return ctx.getResources().getColor(tv.resourceId);
				}
				return tv.data;
			}
		} catch (Throwable ignored) {
		}
		return fallback;
	}
}
