package com.nexusteam.internal;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;

import com.nexusteam.internal.beans.ViewBean;

import java.util.List;

/**
 * Material You attribute chips for the property strip.
 *
 * <p>Every chip is one attribute of the selected widget (list comes from
 * {@link WidgetAttributes#forType(int)}, so a RecyclerView no longer offers text attributes).
 * Tapping a chip opens a bottom sheet whose editor depends on the attribute type: switch for
 * booleans, swatches + hex for colours, slider for dp sizes, text otherwise.</p>
 */
public final class AttributeStrip {

	/** Called after a value was written into the bean. */
	public interface OnChange {
		void onChanged(ViewBean bean);
	}

	/** Called when the "See All" chip is tapped — the host opens the full property screen. */
	public interface OnSeeAll {
		void onSeeAll(ViewBean bean);
	}

	private static final int[] SWATCHES = new int[]{
			0xFF6750A4, 0xFF625B71, 0xFF7D5260, 0xFFB3261E, 0xFFEF6C00, 0xFFFFB300,
			0xFF2E7D32, 0xFF00695C, 0xFF1565C0, 0xFF37474F, 0xFF000000, 0xFFFFFFFF
	};

	private static final String[] BOOL_ATTRS = new String[]{
			"checked", "enabled", "clickable", "focusable", "singleLine", "textAllCaps",
			"isIndicator", "tickVisible", "barrierAllowsGoneWidgets", "liftOnScroll", "adjustViewBounds", "fillViewport",
			"baselineAligned", "wrapSelectorWheel", "showWeekNumber", "calendarViewShown",
			"countDown", "splitTrack", "showText", "useDefaultMargins", "nestedScrollingEnabled",
			"fadeScrollbars", "measureAllChildren", "checkable", "clipChildren", "clipToPadding",
			"titleEnabled", "keepScreenOn"
	};

	private AttributeStrip() {
	}

	// ------------------------------------------------------------------ chips

	/** Attributes whose editor name differs from the row key ("src" is the "property_image" row). */
	private static final java.util.HashMap<String, String[]> ROW_ALIASES = new java.util.HashMap<String, String[]>();

	private static void alias(String attribute, String... rowKeys) {
		ROW_ALIASES.put(attribute, rowKeys);
	}

	static {
		alias("src", "property_image");
		alias("background", "property_background_color", "property_background_resource");
		alias("tint", "property_tint_attr");
		alias("elevation", "property_elevation_attr");
		alias("title", "property_title_attr");
		alias("subtitle", "property_subtitle_attr");
		alias("checkable", "property_checkable_attr");
		alias("singleLine", "property_single_line_attr");
		alias("imeOptions", "property_ime_option");
		alias("icon", "property_icon_resource");
		alias("rotation", "property_rotate");
		alias("nestedScrollingEnabled", "property_nested_scroll");
		alias("progressBarStyle", "property_progressbar_style");
		alias("labelVisibilityMode", "property_label_visibility");
		alias("shapeAppearance", "property_shape_appearance_overlay");
		alias("chipBackgroundColor", "property_chip_bg");
		alias("chipCornerRadius", "property_chip_corner");
		alias("chipSpacingHorizontal", "property_chip_spacing_h");
		alias("chipSpacingVertical", "property_chip_spacing_v");
		alias("chipStrokeColor", "property_chip_stroke");
		alias("value", "property_slider_value");
		alias("valueFrom", "property_slider_value_from");
		alias("valueTo", "property_slider_value_to");
		alias("columnWidth", "property_grid_column_width");
		alias("numColumns", "property_grid_columns");
		alias("horizontalSpacing", "property_grid_h_spacing");
		alias("verticalSpacing", "property_grid_v_spacing");
		alias("stretchMode", "property_grid_stretch_mode");
		alias("dropDownWidth", "property_dropdown_width");
		alias("hintTextColor", "property_hint_text_color");
		alias("customView", "property_custom_view_listview");
	}

	/** textSize -> property_text_size */
	private static String rowKeyOf(String attribute) {
		StringBuilder sb = new StringBuilder("property_");
		for (int i = 0; i < attribute.length(); i++) {
			char c = attribute.charAt(i);
			if (Character.isUpperCase(c)) sb.append('_').append(Character.toLowerCase(c));
			else sb.append(c);
		}
		return sb.toString();
	}

	/** true when the property panel already has a row for this attribute (the chip would be a duplicate). */
	static boolean hasRow(String attribute, java.util.Set<String> rowKeys) {
		if (rowKeys == null || rowKeys.isEmpty() || attribute == null) return false;
		attribute = attribute.trim();
		if (rowKeys.contains(rowKeyOf(attribute))) return true;
		String[] alias = ROW_ALIASES.get(attribute);
		if (alias != null) {
			for (int i = 0; i < alias.length; i++) if (rowKeys.contains(alias[i])) return true;
		}
		return false;
	}

	public static void bind(final ViewGroup host, final ViewBean bean, final OnChange onChange) {
		bind(host, bean, onChange, null);
	}

	/** {@code rowKeys}: keys of the rows the panel shows (ha.shownRowKeys()); those attributes get no chip. */
	public static void bind(final ViewGroup host, final ViewBean bean, final OnChange onChange,
			final java.util.Set<String> rowKeys) {
		bind(host, bean, onChange, rowKeys, null);
	}

	/**
	 * @param onSeeAll when non-null, "See All" calls this instead of opening the popup card.
	 */
	public static void bind(final ViewGroup host, final ViewBean bean, final OnChange onChange,
			final java.util.Set<String> rowKeys, final OnSeeAll onSeeAll) {
		if (host == null) return;
		host.removeAllViews();
		if (bean == null) return;
		try {
			// ConstraintLayout child -> dedicated constraint editor
			if (ConstraintEditor.isConstraintChild(bean)) {
				try {
					host.addView(actionChip(host.getContext(), "Constraints",
							com.google.android.material.R.attr.colorSecondaryContainer,
							com.google.android.material.R.attr.colorOnSecondaryContainer,
							new View.OnClickListener() {
								public void onClick(View v) {
									ConstraintEditor.show(v.getContext(), bean, new ConstraintEditor.OnChange() {
										public void onChanged(ViewBean b) {
											if (onChange != null) onChange.onChanged(b);
										}
									});
								}
							}));
				} catch (Throwable ignore) {
				}
			}
			List<String> attrs = WidgetAttributes.forType(bean.type);
			// Order: attributes that HAVE a value first, then the rest of this widget's own
			// attributes. Hiding the unset ones entirely made a CollapsingToolbarLayout look like it
			// had no attributes at all, so they stay — but only after the real values.
			java.util.ArrayList<String> withValue = new java.util.ArrayList<String>();
			java.util.ArrayList<String> withoutValue = new java.util.ArrayList<String>();
			for (int i = 0; i < attrs.size(); i++) {
				String attribute = attrs.get(i);
				String value = WidgetAttributes.value(bean, attribute);
				if (value != null && value.length() > 0) {
					withValue.add(attribute);
				} else {
					withoutValue.add(attribute);
				}
			}
			java.util.ArrayList<String> ordered = new java.util.ArrayList<String>();
			ordered.addAll(withValue);
			ordered.addAll(withoutValue);

			// Drop every attribute the property panel already shows as a row: no duplicate chip.
			// (customView / spinnerMode etc. are rows, so they never become a chip.)
			java.util.ArrayList<String> chips = new java.util.ArrayList<String>();
			for (int i = 0; i < ordered.size(); i++) {
				if (hasRow(ordered.get(i), rowKeys)) continue;
				chips.add(ordered.get(i));
			}

			for (int i = 0; i < chips.size() && i < 12; i++) {
				try {
					host.addView(chip(host.getContext(), bean, chips.get(i), onChange));
				} catch (Throwable t) {
					// one attribute with no icon / no colour must not blank the whole strip
					android.util.Log.w("AttrStrip", "chip failed: " + chips.get(i), t);
				}
			}
			try {
				host.addView(seeAllChip(host.getContext(), bean, onChange, onSeeAll));
			} catch (Throwable ignore) {
			}
			// live generated XML
			try {
				host.addView(actionChip(host.getContext(), "XML",
						com.google.android.material.R.attr.colorPrimary,
						com.google.android.material.R.attr.colorOnPrimary,
						new View.OnClickListener() {
							public void onClick(View v) {
								XmlPreview.show(v.getContext());
							}
						}));
			} catch (Throwable ignore) {
			}
			// Last resort: never leave the band empty — one chip that opens the full list.
			if (host.getChildCount() == 0) {
				host.addView(seeAllChip(host.getContext(), bean, onChange, onSeeAll));
			}
		} catch (Throwable ignored) {
		}
	}

	private static View chip(final Context ctx, final ViewBean bean,
			final String attribute, final OnChange onChange) {
		LinearLayout card = new LinearLayout(ctx);
		card.setOrientation(LinearLayout.VERTICAL);
		card.setGravity(Gravity.CENTER);
		card.setPadding(dp(ctx, 6), dp(ctx, 6), dp(ctx, 6), dp(ctx, 6));
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(ctx, 74), dp(ctx, 76));
		lp.setMargins(0, 0, dp(ctx, 6), 0);
		card.setLayoutParams(lp);

		GradientDrawable bg = new GradientDrawable();
		bg.setCornerRadius(dp(ctx, 14));
		bg.setColor(color(ctx, com.google.android.material.R.attr.colorSurfaceContainerHigh, 0xFF2B2930));
		card.setBackground(bg);

		ImageView icon = new ImageView(ctx);
		icon.setImageDrawable(EventIcons.get(ctx, attribute,
				color(ctx, com.google.android.material.R.attr.colorPrimary, 0xFFD0BCFF)));
		LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(dp(ctx, 22), dp(ctx, 22));
		icon.setLayoutParams(ip);
		card.addView(icon);

		TextView label = new TextView(ctx);
		label.setText(WidgetAttributes.label(attribute));
		label.setTextSize(10.0f);
		label.setGravity(Gravity.CENTER);
		label.setMaxLines(2);
		label.setTextColor(color(ctx, com.google.android.material.R.attr.colorOnSurface, 0xFFE6E1E5));
		LinearLayout.LayoutParams lpLbl = new LinearLayout.LayoutParams(-1, -2);
		lpLbl.topMargin = dp(ctx, 3);
		card.addView(label, lpLbl);

		TextView value = new TextView(ctx);
		String v = WidgetAttributes.value(bean, attribute);
		value.setText(v == null || v.length() == 0 ? "—" : v);
		value.setTextSize(9.0f);
		value.setMaxLines(1);
		value.setGravity(Gravity.CENTER);
		value.setTextColor(color(ctx, com.google.android.material.R.attr.colorOnSurfaceVariant, 0xFFCAC4D0));
		card.addView(value, new LinearLayout.LayoutParams(-1, -2));

		card.setOnClickListener(new View.OnClickListener() {
			public void onClick(View v) {
				showEditor(ctx, bean, attribute, onChange);
			}
		});
		return card;
	}

	/** A chip that runs an action instead of editing one attribute. */
	private static View actionChip(final Context ctx, String text, int bgAttr, int fgAttr,
			final View.OnClickListener onClick) {
		LinearLayout card = new LinearLayout(ctx);
		card.setOrientation(LinearLayout.VERTICAL);
		card.setGravity(Gravity.CENTER);
		card.setPadding(dp(ctx, 6), dp(ctx, 6), dp(ctx, 6), dp(ctx, 6));
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(ctx, 74), dp(ctx, 76));
		lp.setMargins(0, 0, dp(ctx, 6), 0);
		card.setLayoutParams(lp);

		GradientDrawable bg = new GradientDrawable();
		bg.setCornerRadius(dp(ctx, 14));
		bg.setColor(color(ctx, bgAttr, 0xFF4F378B));
		card.setBackground(bg);

		TextView label = new TextView(ctx);
		label.setText(text);
		label.setTextSize(11.0f);
		label.setTypeface(null, Typeface.BOLD);
		label.setGravity(Gravity.CENTER);
		label.setMaxLines(2);
		label.setTextColor(color(ctx, fgAttr, 0xFFEADDFF));
		card.addView(label, new LinearLayout.LayoutParams(-1, -1));

		card.setOnClickListener(onClick);
		return card;
	}

	private static View seeAllChip(final Context ctx, final ViewBean bean, final OnChange onChange,
			final OnSeeAll onSeeAll) {
		LinearLayout card = new LinearLayout(ctx);
		card.setOrientation(LinearLayout.VERTICAL);
		card.setGravity(Gravity.CENTER);
		card.setPadding(dp(ctx, 6), dp(ctx, 6), dp(ctx, 6), dp(ctx, 6));
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(ctx, 74), dp(ctx, 76));
		lp.setMargins(0, 0, dp(ctx, 6), 0);
		card.setLayoutParams(lp);

		GradientDrawable bg = new GradientDrawable();
		bg.setCornerRadius(dp(ctx, 14));
		bg.setColor(color(ctx, com.google.android.material.R.attr.colorSecondaryContainer, 0xFFE8DEF8));
		card.setBackground(bg);

		TextView label = new TextView(ctx);
		label.setText("See All");
		label.setTextSize(11.0f);
		label.setTypeface(null, Typeface.BOLD);
		label.setGravity(Gravity.CENTER);
		label.setTextColor(color(ctx, com.google.android.material.R.attr.colorOnSecondaryContainer, 0xFF1D192B));
		card.addView(label, new LinearLayout.LayoutParams(-1, -1));

		card.setOnClickListener(new View.OnClickListener() {
			public void onClick(View v) {
				// "See All" opens the full PropertyActivity — the floating overlay is gone.
				if (onSeeAll != null) {
					try {
						onSeeAll.onSeeAll(bean);
					} catch (Throwable ignored) {
					}
				}
			}
		});
		return card;
	}

	// ------------------------------------------------------------------ editor sheet

	public static void showEditor(final Context ctx, final ViewBean bean,
			final String attribute, final OnChange onChange) {
		if (ctx == null || bean == null || attribute == null) return;
		try {
			final String key = WidgetAttributes.xmlKey(attribute);
			final String current = currentValue(bean, attribute);

			LinearLayout root = new LinearLayout(ctx);
			root.setOrientation(LinearLayout.VERTICAL);
			root.setPadding(dp(ctx, 20), dp(ctx, 14), dp(ctx, 20), dp(ctx, 18));

			GradientDrawable sheetBg = new GradientDrawable();
			float r = dp(ctx, 28);
			sheetBg.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
			sheetBg.setColor(color(ctx, com.google.android.material.R.attr.colorSurfaceContainerHigh, 0xFF211F26));
			root.setBackground(sheetBg);

			// drag handle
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
			title.setText(WidgetAttributes.label(attribute));
			title.setTextSize(17.0f);
			title.setTypeface(null, Typeface.BOLD);
			title.setTextColor(color(ctx, com.google.android.material.R.attr.colorOnSurface, 0xFFE6E1E5));
			root.addView(title);

			TextView sub = new TextView(ctx);
			sub.setText(attribute);
			sub.setTextSize(11.0f);
			sub.setTextColor(color(ctx, com.google.android.material.R.attr.colorOnSurfaceVariant, 0xFFCAC4D0));
			LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-2, -2);
			sp.bottomMargin = dp(ctx, 10);
			root.addView(sub, sp);

			final String[] result = new String[]{current};

			if (isBoolean(attribute)) {
				root.addView(boolEditor(ctx, current, result));
			} else if (isColor(attribute)) {
				root.addView(colorEditor(ctx, current, result));
			} else if (isDimension(attribute)) {
				root.addView(dimensionEditor(ctx, current, result));
			} else {
				root.addView(textEditor(ctx, current, result));
			}

			// buttons
			LinearLayout row = new LinearLayout(ctx);
			row.setOrientation(LinearLayout.HORIZONTAL);
			row.setGravity(Gravity.END);
			LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, -2);
			rp.topMargin = dp(ctx, 16);
			root.addView(row, rp);

			final android.app.Dialog dialog = new android.app.Dialog(ctx);
			TextView cancel = button(ctx, "Cancel", false);
			TextView apply = button(ctx, "Apply", true);
			cancel.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) {
					dialog.dismiss();
				}
			});
			apply.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) {
					try {
						// optional: nothing is written unless the user really typed / picked something
						// (Apply on an untouched editor used to store the shown default as an explicit attribute)
						boolean changed = !(result[0] == null ? "" : result[0]).equals(current == null ? "" : current);
						if (!changed) {
							// untouched: keep things exactly as they were
						} else if ("customView".equals(attribute)) {
							bean.customView = result[0];
						} else if (key != null) {
							ViewAttrs.set(bean, key, result[0]);   // empty value removes the attribute
						}
					} catch (Throwable ignored) {
					}
					dialog.dismiss();
					if (onChange != null) onChange.onChanged(bean);
				}
			});
			LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-2, -2);
			bp.setMargins(dp(ctx, 6), 0, 0, 0);
			row.addView(cancel);
			row.addView(apply, bp);

			ScrollView scroll = new ScrollView(ctx);
			scroll.addView(root);

			dialog.setContentView(scroll);
			Window window = dialog.getWindow();
			if (window != null) {
				window.setBackgroundDrawable(new GradientDrawable());   // transparent, sheet has its own bg
				window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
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

	// ---- editors

	private static View boolEditor(Context ctx, String current, final String[] out) {
		final android.widget.Switch sw = new android.widget.Switch(ctx);
		boolean on = "true".equalsIgnoreCase(current) || "1".equals(current);
		sw.setChecked(on);
		sw.setText(on ? "true" : "false");
		sw.setTextColor(color(ctx, com.google.android.material.R.attr.colorOnSurface, 0xFFE6E1E5));
		out[0] = on ? "true" : "false";
		sw.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
			public void onCheckedChanged(android.widget.CompoundButton b, boolean checked) {
				out[0] = checked ? "true" : "false";
				sw.setText(checked ? "true" : "false");
			}
		});
		return sw;
	}

	private static View colorEditor(Context ctx, String current, final String[] out) {
		LinearLayout wrap = new LinearLayout(ctx);
		wrap.setOrientation(LinearLayout.VERTICAL);

		final EditText hex = new EditText(ctx);
		hex.setSingleLine(true);
		hex.setText(current);
		hex.setHint("#AARRGGBB");
		hex.setTextSize(13.0f);
		hex.setTextColor(color(ctx, com.google.android.material.R.attr.colorOnSurface, 0xFFE6E1E5));
		hex.addTextChangedListener(new android.text.TextWatcher() {
			public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
			public void onTextChanged(CharSequence s, int a, int b, int c) {}
			public void afterTextChanged(android.text.Editable e) {
				out[0] = e == null ? "" : e.toString().trim();
			}
		});
		wrap.addView(hex);

		LinearLayout swatches = new LinearLayout(ctx);
		swatches.setOrientation(LinearLayout.HORIZONTAL);
		for (int i = 0; i < SWATCHES.length; i++) {
			final int color = SWATCHES[i];
			View dot = new View(ctx);
			GradientDrawable d = new GradientDrawable();
			d.setShape(GradientDrawable.OVAL);
			d.setColor(color);
			d.setStroke(dp(ctx, 1), 0x66FFFFFF);
			dot.setBackground(d);
			LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(ctx, 26), dp(ctx, 26));
			lp.setMargins(0, dp(ctx, 8), dp(ctx, 6), 0);
			dot.setLayoutParams(lp);
			dot.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) {
					String hexStr = String.format("#%08X", color);
					out[0] = hexStr;
					hex.setText(hexStr);
				}
			});
			swatches.addView(dot);
		}
		wrap.addView(swatches);
		return wrap;
	}

	private static View dimensionEditor(Context ctx, String current, final String[] out) {
		LinearLayout wrap = new LinearLayout(ctx);
		wrap.setOrientation(LinearLayout.VERTICAL);

		final EditText value = new EditText(ctx);
		value.setSingleLine(true);
		value.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
		value.setText(digits(current));
		value.setTextSize(13.0f);
		value.setTextColor(color(ctx, com.google.android.material.R.attr.colorOnSurface, 0xFFE6E1E5));
		wrap.addView(value);

		final SeekBar bar = new SeekBar(ctx);
		bar.setMax(96);
		bar.setProgress(Math.min(96, (int) parseFloat(digits(current), 0)));
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
		lp.topMargin = dp(ctx, 6);
		wrap.addView(bar, lp);

		bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
			public void onProgressChanged(SeekBar s, int progress, boolean fromUser) {
				value.setText(String.valueOf(progress));
				out[0] = progress + "dp";
			}
			public void onStartTrackingTouch(SeekBar s) {}
			public void onStopTrackingTouch(SeekBar s) {}
		});
		value.addTextChangedListener(new android.text.TextWatcher() {
			public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
			public void onTextChanged(CharSequence s, int a, int b, int c) {}
			public void afterTextChanged(android.text.Editable e) {
				String v = e == null ? "" : e.toString().trim();
				out[0] = v.length() == 0 ? "" : (v.endsWith("dp") ? v : v + "dp");
			}
		});
		out[0] = digits(current).length() == 0 ? "" : digits(current) + "dp";
		return wrap;
	}

	private static View textEditor(Context ctx, String current, final String[] out) {
		final EditText input = new EditText(ctx);
		input.setSingleLine(false);
		input.setText(current);
		input.setTextSize(13.0f);
		input.setTextColor(color(ctx, com.google.android.material.R.attr.colorOnSurface, 0xFFE6E1E5));
		input.addTextChangedListener(new android.text.TextWatcher() {
			public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
			public void onTextChanged(CharSequence s, int a, int b, int c) {}
			public void afterTextChanged(android.text.Editable e) {
				out[0] = e == null ? "" : e.toString().trim();
			}
		});
		return input;
	}

	private static TextView button(Context ctx, String text, boolean primary) {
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

	// ---- helpers

	private static String currentValue(ViewBean bean, String attribute) {
		if ("customView".equals(attribute)) {
			return bean.customView == null ? "" : bean.customView;
		}
		try {
			String v = WidgetAttributes.value(bean, attribute);
			if (v != null && v.length() > 0) return v;
			String key = WidgetAttributes.xmlKey(attribute);
			if (key != null) {
				String raw = ViewAttrs.get(bean, key);
				if (raw != null && raw.length() > 0) return raw;
			}
		} catch (Throwable ignored) {
		}
		return "";
	}

	private static boolean isBoolean(String a) {
		for (int i = 0; i < BOOL_ATTRS.length; i++) if (BOOL_ATTRS[i].equals(a)) return true;
		return false;
	}

	private static boolean isColor(String a) {
		return a.endsWith("Color") || a.endsWith("Tint") || a.endsWith("_color")
				|| a.endsWith("ColorActive") || a.endsWith("ColorInactive")
				|| "background".equals(a);
	}

	private static boolean isDimension(String a) {
		return a.contains("Width") || a.contains("Height") || a.contains("Size") || a.contains("Spacing")
				|| a.contains("Padding") || a.contains("Margin") || a.contains("Radius")
				|| a.contains("Elevation") || a.contains("Thickness") || a.contains("Inset")
				|| a.contains("stepSize") || a.contains("Stroke") || a.contains("spacing")
				|| a.endsWith("_width") || a.endsWith("_height");
	}

	private static String digits(String value) {
		if (value == null) return "";
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < value.length(); i++) {
			char c = value.charAt(i);
			if (Character.isDigit(c) || c == '.') sb.append(c);
		}
		return sb.toString();
	}

	private static float parseFloat(String v, float fallback) {
		try {
			return Float.parseFloat(v);
		} catch (Throwable ignored) {
			return fallback;
		}
	}

	private static int dp(Context ctx, int v) {
		return Math.round(v * ctx.getResources().getDisplayMetrics().density);
	}

	private static int color(Context ctx, int attrResId, int fallback) {
		try {
			TypedValue tv = new TypedValue();
			if (ctx.getTheme().resolveAttribute(attrResId, tv, true)) {
				if (tv.resourceId != 0) {
					if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
						return ctx.getColor(tv.resourceId);
					}
					return ctx.getResources().getColor(tv.resourceId);
				}
				return tv.data;
			}
		} catch (Throwable ignored) {
		}
		return fallback;
	}
}
