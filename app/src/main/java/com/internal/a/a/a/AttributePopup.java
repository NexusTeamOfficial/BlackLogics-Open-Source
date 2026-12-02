package com.nexusteam.internal;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ScrollView;
import android.widget.TextView;

import com.nexusteam.internal.beans.ViewBean;

import java.util.List;

/**
 * Floating attribute list for the Material 3 widgets (type 200+).
 *
 * <p>A PopupWindow — nothing is inserted into the properties panel, so it can never overlap the
 * tiles. Tapping a row reports the attribute back to the caller.</p>
 */
public final class AttributePopup {

	public interface OnPick {
		void onPick(ViewBean bean, String attribute);
	}

	private AttributePopup() {
	}

	public static void show(View anchor, ViewBean bean, final OnPick listener) {
		if (anchor == null || bean == null) return;
		Context context = anchor.getContext();
		try {
			LinearLayout root = new LinearLayout(context);
			root.setOrientation(LinearLayout.VERTICAL);
			int pad = dp(context, 16);
			root.setPadding(pad, pad, pad, pad);
			GradientDrawable bg = new GradientDrawable();
			bg.setColor(0xFF211F26);
			bg.setCornerRadius(dp(context, 20));
			root.setBackground(bg);

			TextView title = new TextView(context);
			title.setText(label(bean));
			title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
			title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
			title.setTextColor(0xFFE6E1E5);
			title.setPadding(0, 0, 0, dp(context, 8));
			root.addView(title);

			ScrollView scroll = new ScrollView(context);
			LinearLayout list = new LinearLayout(context);
			list.setOrientation(LinearLayout.VERTICAL);

			List<String> attributes = WidgetAttributes.forType(bean.type);
			final PopupWindow popup = new PopupWindow(root,
					ViewGroup.LayoutParams.WRAP_CONTENT,
					Math.min(dp(context, 420), (int) (context.getResources()
							.getDisplayMetrics().heightPixels * 0.55f)), true);
			popup.setBackgroundDrawable(new GradientDrawable());
			popup.setOutsideTouchable(true);

			final Context popupCtx = context;
			for (int i = 0; i < attributes.size(); i++) {
				final String attribute = attributes.get(i);
				final ViewBean target = bean;
				LinearLayout row = new LinearLayout(context);
				row.setOrientation(LinearLayout.HORIZONTAL);
				row.setGravity(Gravity.CENTER_VERTICAL);
				row.setPadding(dp(context, 8), dp(context, 9), dp(context, 8), dp(context, 9));
				row.setBackgroundColor(i % 2 == 0 ? 0x14FFFFFF : 0x08FFFFFF);

				TextView name = new TextView(context);
				name.setText(WidgetAttributes.label(attribute));
				name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
				name.setTextColor(0xFFE6E1E5);
				name.setLayoutParams(new LinearLayout.LayoutParams(0,
						ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
				row.addView(name);

				TextView value = new TextView(context);
				value.setText(WidgetAttributes.value(bean, attribute));
				value.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
				value.setTextColor(0xFFA8C7FA);
				value.setSingleLine(true);
				value.setEllipsize(TextUtils.TruncateAt.END);
				row.addView(value);

				row.setOnClickListener(new View.OnClickListener() {
					@Override
					public void onClick(View v) {
						popup.dismiss();
						showEditor(popupCtx, target, attribute, listener);
					}
				});
				list.addView(row);
			}
			scroll.addView(list);
			root.addView(scroll);

			popup.showAsDropDown(anchor, -dp(context, 140), -dp(context, 8));
		} catch (Throwable ignore) {
		}
	}

	/** Tap on an attribute -> small M3 dialog that writes the value straight into the bean. */
	private static void showEditor(final Context ctx, final ViewBean bean,
			final String attribute, final OnPick listener) {
		try {
			int pad = dp(ctx, 20);
			final EditText input = new EditText(ctx);
			input.setSingleLine(true);
			input.setText(WidgetAttributes.value(bean, attribute));
			input.setSelection(input.getText().length());
			LinearLayout box = new LinearLayout(ctx);
			box.setPadding(pad, dp(ctx, 8), pad, 0);
			box.addView(input, new LinearLayout.LayoutParams(
					ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

			new AlertDialog.Builder(ctx)
					.setTitle(WidgetAttributes.label(attribute))
					.setView(box)
					.setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
						@Override
						public void onClick(DialogInterface dialog, int which) {
							String value = input.getText() == null ? "" : input.getText().toString().trim();
							try {
								if ("customView".equals(attribute)) {
									bean.customView = value;
								} else {
									String key = WidgetAttributes.xmlKey(attribute);
									if (key != null) ViewAttrs.set(bean, key, value);
								}
							} catch (Throwable ignored) {
							}
							if (listener != null) listener.onPick(bean, attribute);
						}
					})
					.setNegativeButton(android.R.string.cancel, null)
					.show();
		} catch (Throwable ignore) {
		}
	}

	private static String label(ViewBean bean) {
		String name = ViewBean.getViewTypeName(bean.type);
		return name == null || name.length() == 0 ? "Attributes" : name + " attributes";
	}

	private static int dp(Context context, int value) {
		try {
			return (int) (value * context.getResources().getDisplayMetrics().density);
		} catch (Throwable ignore) {
			return value;
		}
	}
}
