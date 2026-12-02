package com.nexusteam.internal.editor.view.ops;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.nexusteam.internal.editor.view.chrome.ChromeGlyphView;
import com.nexusteam.internal.editor.view.chrome.ChromeTheme;

import java.util.ArrayList;
import java.util.List;

/**
 * Long-press menu of a widget: a Material bottom sheet, header chip (type + id) on top and a
 * two-column grid of tiles (icon + label, 56dp high). Same shell as CanvasSettingsSheet
 * ({@link BottomSheetDialog}, {@link ChromeTheme} colours, {@link ChromeGlyphView} icons).
 * A disabled tile stays visible, dimmed, and tells why when tapped. Java 7 only.
 */
public final class WidgetActionSheet {

	/** One tile. {@code disabledReason} is shown as a toast when a disabled tile is tapped. */
	public static final class Item {
		final int glyph;
		final String label;
		final boolean enabled;
		final String disabledReason;
		final boolean danger;
		final Runnable action;

		public Item(int glyph, String label, boolean enabled, String disabledReason, boolean danger,
				Runnable action) {
			this.glyph = glyph;
			this.label = label;
			this.enabled = enabled;
			this.disabledReason = disabledReason;
			this.danger = danger;
			this.action = action;
		}
	}

	private final Context context;
	private final String typeLabel;
	private final String idLabel;
	private final List<Item> items = new ArrayList<Item>();
	private BottomSheetDialog dialog;

	public WidgetActionSheet(Context context, String typeLabel, String idLabel) {
		this.context = context;
		this.typeLabel = typeLabel;
		this.idLabel = idLabel;
	}

	public WidgetActionSheet add(Item item) {
		items.add(item);
		return this;
	}

	public void show() {
		dialog = new BottomSheetDialog(context);
		LinearLayout root = new LinearLayout(context);
		root.setOrientation(LinearLayout.VERTICAL);
		root.setBackgroundColor(ChromeTheme.surface(context));
		root.setGravity(Gravity.CENTER_HORIZONTAL);

		View handle = new View(context);
		GradientDrawable hd = new GradientDrawable();
		hd.setCornerRadius(dp(2));
		hd.setColor(ChromeTheme.outlineVariant(context));
		handle.setBackground(hd);
		LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(dp(36), dp(4));
		hp.topMargin = dp(10);
		root.addView(handle, hp);

		root.addView(header(), new LinearLayout.LayoutParams(
				ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

		ScrollView scroll = new ScrollView(context);
		LinearLayout grid = new LinearLayout(context);
		grid.setOrientation(LinearLayout.VERTICAL);
		grid.setPadding(dp(16), dp(4), dp(16), dp(20));
		for (int i = 0; i < items.size(); i += 2) {
			LinearLayout row = new LinearLayout(context);
			row.setOrientation(LinearLayout.HORIZONTAL);
			row.addView(tile(items.get(i)), cellParams(true));
			if (i + 1 < items.size()) {
				row.addView(tile(items.get(i + 1)), cellParams(false));
			} else {
				row.addView(new View(context), cellParams(false));
			}
			LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(
					ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
			rp.topMargin = dp(8);
			grid.addView(row, rp);
		}
		scroll.addView(grid, new ScrollView.LayoutParams(
				ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
		root.addView(scroll, new LinearLayout.LayoutParams(
				ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

		dialog.setContentView(root);
		dialog.show();
	}

	public void dismiss() {
		try {
			if (dialog != null) dialog.dismiss();
		} catch (Throwable ignored) {
		}
		dialog = null;
	}

	/** Type name + id chip, like the selection label on the canvas. */
	private View header() {
		LinearLayout row = new LinearLayout(context);
		row.setOrientation(LinearLayout.HORIZONTAL);
		row.setGravity(Gravity.CENTER_VERTICAL);
		row.setPadding(dp(20), dp(12), dp(20), dp(8));

		TextView type = new TextView(context);
		type.setText(typeLabel);
		type.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
		type.setTextColor(ChromeTheme.onSurface(context));
		row.addView(type);

		TextView chip = new TextView(context);
		chip.setText(idLabel);
		chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
		chip.setTextColor(ChromeTheme.onSecondaryContainer(context));
		chip.setTypeface(android.graphics.Typeface.MONOSPACE);
		chip.setPadding(dp(10), dp(4), dp(10), dp(4));
		chip.setBackground(ChromeTheme.pill(context,
				com.google.android.material.R.attr.colorSecondaryContainer, 0, 12f));
		LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(
				ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
		cp.leftMargin = dp(10);
		row.addView(chip, cp);
		return row;
	}

	private LinearLayout.LayoutParams cellParams(boolean first) {
		LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(56), 1f);
		if (first) p.rightMargin = dp(4); else p.leftMargin = dp(4);
		return p;
	}

	private View tile(final Item item) {
		LinearLayout tile = new LinearLayout(context);
		tile.setOrientation(LinearLayout.HORIZONTAL);
		tile.setGravity(Gravity.CENTER_VERTICAL);
		tile.setPadding(dp(14), 0, dp(10), 0);
		tile.setBackground(ChromeTheme.pill(context,
				com.google.android.material.R.attr.colorSurfaceContainerHigh, 0, 16f));
		tile.setClickable(true);
		tile.setContentDescription(item.label);

		int ink = item.danger
				? ChromeTheme.color(context, com.google.android.material.R.attr.colorError, 0xFFF2B8B5)
				: ChromeTheme.onSurface(context);

		ChromeGlyphView glyph = new ChromeGlyphView(context);
		glyph.setGlyph(item.glyph);
		glyph.setGlyphColor(ink);
		tile.addView(glyph, new LinearLayout.LayoutParams(dp(24), dp(24)));

		TextView label = new TextView(context);
		label.setText(item.label);
		label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
		label.setTextColor(ink);
		label.setSingleLine(true);
		label.setEllipsize(android.text.TextUtils.TruncateAt.END);
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
				ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
		lp.leftMargin = dp(12);
		tile.addView(label, lp);

		tile.setAlpha(item.enabled ? 1f : 0.38f);
		tile.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				if (!item.enabled) {
					if (item.disabledReason != null) {
						Toast.makeText(context, item.disabledReason, Toast.LENGTH_SHORT).show();
					}
					return;
				}
				dismiss();
				if (item.action != null) item.action.run();
			}
		});
		return tile;
	}

	private int dp(float v) {
		return ChromeTheme.dp(context, v);
	}
}
