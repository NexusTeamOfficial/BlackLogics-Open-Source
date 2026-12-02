package com.nexusteam.internal;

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
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

import com.nexusteam.internal.beans.ViewBean;

/**
 * Constraint editor for a widget whose parent is a ConstraintLayout.
 *
 * <p>Bottom sheet with the four anchors (start / top / end / bottom), their margins and the two
 * bias sliders. Values are written as real ConstraintLayout attributes, so the XML and the canvas
 * both follow. Pure Android widgets — no extra dependency.</p>
 */
public final class ConstraintEditor {

	public interface OnChange {
		void onChanged(ViewBean bean);
	}

	private static final String[] ANCHORS = new String[]{"start", "top", "end", "bottom"};

	private ConstraintEditor() {
	}

	public static boolean isConstraintChild(ViewBean bean) {
		if (bean == null) return false;
		return bean.parentType == 43 || bean.parentType == 56;   // ConstraintLayout / MotionLayout
	}

	public static void show(final Context ctx, final ViewBean bean, final OnChange onChange) {
		if (ctx == null || bean == null) return;
		try {
			LinearLayout root = new LinearLayout(ctx);
			root.setOrientation(LinearLayout.VERTICAL);
			root.setPadding(dp(ctx, 20), dp(ctx, 14), dp(ctx, 20), dp(ctx, 18));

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
			hp.bottomMargin = dp(ctx, 12);
			root.addView(handle, hp);

			TextView title = new TextView(ctx);
			title.setText("Constraints");
			title.setTextSize(17.0f);
			title.setTypeface(null, Typeface.BOLD);
			title.setTextColor(color(ctx, com.google.android.material.R.attr.colorOnSurface, 0xFFE6E1E5));
			root.addView(title);

			TextView sub = new TextView(ctx);
			sub.setText(bean.id == null ? "" : bean.id);
			sub.setTextSize(11.0f);
			sub.setTextColor(color(ctx, com.google.android.material.R.attr.colorOnSurfaceVariant, 0xFFCAC4D0));
			LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-2, -2);
			sp.bottomMargin = dp(ctx, 8);
			root.addView(sub, sp);

			final boolean[] attach = new boolean[4];
			final EditText[] margins = new EditText[4];

			for (int i = 0; i < ANCHORS.length; i++) {
				final int idx = i;
				LinearLayout row = new LinearLayout(ctx);
				row.setOrientation(LinearLayout.HORIZONTAL);
				row.setGravity(Gravity.CENTER_VERTICAL);
				LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, -2);
				rp.topMargin = dp(ctx, 6);
				root.addView(row, rp);

				TextView name = new TextView(ctx);
				name.setText(cap(ANCHORS[i]));
				name.setTextSize(13.0f);
				name.setTextColor(color(ctx, com.google.android.material.R.attr.colorOnSurface, 0xFFE6E1E5));
				row.addView(name, new LinearLayout.LayoutParams(0, -2, 1f));

				attach[i] = get(bean, anchorKey(ANCHORS[i])).length() > 0;
				Switch sw = new Switch(ctx);
				sw.setChecked(attach[i]);
				sw.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
					public void onCheckedChanged(android.widget.CompoundButton b, boolean checked) {
						attach[idx] = checked;
					}
				});
				row.addView(sw);

				EditText margin = new EditText(ctx);
				margin.setSingleLine(true);
				margin.setText(digits(get(bean, marginKey(ANCHORS[i]))));
				margin.setHint("dp");
				margin.setTextSize(12.0f);
				margin.setTextColor(color(ctx, com.google.android.material.R.attr.colorOnSurface, 0xFFE6E1E5));
				LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(dp(ctx, 64), -2);
				mp.setMargins(dp(ctx, 6), 0, 0, 0);
				row.addView(margin, mp);
				margins[i] = margin;
			}

			final int[] bias = new int[]{
					(int) (parse(get(bean, "app:layout_constraintHorizontal_bias"), 0.5f) * 100),
					(int) (parse(get(bean, "app:layout_constraintVertical_bias"), 0.5f) * 100)
			};
			root.addView(biasRow(ctx, "Horizontal bias", bias, 0));
			root.addView(biasRow(ctx, "Vertical bias", bias, 1));

			LinearLayout buttons = new LinearLayout(ctx);
			buttons.setOrientation(LinearLayout.HORIZONTAL);
			buttons.setGravity(Gravity.END);
			LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, -2);
			bp.topMargin = dp(ctx, 14);
			root.addView(buttons, bp);

			final android.app.Dialog dialog = new android.app.Dialog(ctx);
			TextView cancel = pill(ctx, "Cancel", false);
			TextView apply = pill(ctx, "Apply", true);
			cancel.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) {
					dialog.dismiss();
				}
			});
			apply.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) {
					try {
						for (int i = 0; i < ANCHORS.length; i++) {
							String ak = anchorKey(ANCHORS[i]);
							ViewAttrs.set(bean, ak, attach[i] ? "parent" : "");
							String mv = margins[i].getText() == null ? "" : margins[i].getText().toString().trim();
							ViewAttrs.set(bean, marginKey(ANCHORS[i]), mv.length() == 0 ? "" : mv + "dp");
						}
						ViewAttrs.set(bean, "app:layout_constraintHorizontal_bias",
								String.format(java.util.Locale.US, "%.2f", bias[0] / 100.0f));
						ViewAttrs.set(bean, "app:layout_constraintVertical_bias",
								String.format(java.util.Locale.US, "%.2f", bias[1] / 100.0f));
					} catch (Throwable ignored) {
					}
					dialog.dismiss();
					if (onChange != null) onChange.onChanged(bean);
				}
			});
			LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(-2, -2);
			pp.setMargins(dp(ctx, 6), 0, 0, 0);
			buttons.addView(cancel);
			buttons.addView(apply, pp);

			ScrollView scroll = new ScrollView(ctx);
			scroll.addView(root);
			dialog.setContentView(scroll);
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

	private static View biasRow(Context ctx, String label, final int[] bias, final int idx) {
		LinearLayout wrap = new LinearLayout(ctx);
		wrap.setOrientation(LinearLayout.VERTICAL);
		LinearLayout.LayoutParams wp = new LinearLayout.LayoutParams(-1, -2);
		wp.topMargin = dp(ctx, 10);
		wrap.setLayoutParams(wp);

		final TextView head = new TextView(ctx);
		head.setText(label + "  " + bias[idx] + "%");
		head.setTextSize(12.0f);
		head.setTextColor(color(ctx, com.google.android.material.R.attr.colorOnSurfaceVariant, 0xFFCAC4D0));
		wrap.addView(head);

		SeekBar bar = new SeekBar(ctx);
		bar.setMax(100);
		bar.setProgress(bias[idx]);
		bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
			public void onProgressChanged(SeekBar s, int progress, boolean fromUser) {
				bias[idx] = progress;
				head.setText((idx == 0 ? "Horizontal bias  " : "Vertical bias  ") + progress + "%");
			}
			public void onStartTrackingTouch(SeekBar s) {}
			public void onStopTrackingTouch(SeekBar s) {}
		});
		wrap.addView(bar);
		return wrap;
	}

	private static String anchorKey(String a) {
		if ("start".equals(a)) return "app:layout_constraintStart_toStartOf";
		if ("top".equals(a)) return "app:layout_constraintTop_toTopOf";
		if ("end".equals(a)) return "app:layout_constraintEnd_toEndOf";
		return "app:layout_constraintBottom_toBottomOf";
	}

	private static String marginKey(String a) {
		if ("start".equals(a)) return "android:layout_marginStart";
		if ("top".equals(a)) return "android:layout_marginTop";
		if ("end".equals(a)) return "android:layout_marginEnd";
		return "android:layout_marginBottom";
	}

	private static String cap(String s) {
		if (s == null || s.length() == 0) return "";
		return Character.toUpperCase(s.charAt(0)) + s.substring(1);
	}

	private static String get(ViewBean bean, String key) {
		try {
			String v = ViewAttrs.get(bean, key);
			return v == null ? "" : v.trim();
		} catch (Throwable ignored) {
			return "";
		}
	}

	private static String digits(String v) {
		if (v == null) return "";
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < v.length(); i++) {
			char c = v.charAt(i);
			if (Character.isDigit(c) || c == '.') sb.append(c);
		}
		return sb.toString();
	}

	private static float parse(String v, float fallback) {
		try {
			return Float.parseFloat(digits(v));
		} catch (Throwable ignored) {
			return fallback;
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
