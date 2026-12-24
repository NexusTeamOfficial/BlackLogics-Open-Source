package com.nexusteam.internal.editor.view.ops;

import android.content.Context;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;

import com.nexusteam.internal.editor.view.chrome.ChromeGlyphView;
import com.nexusteam.internal.editor.view.chrome.ChromeStrings;
import com.nexusteam.internal.editor.view.chrome.ChromeTheme;

/**
 * Small popup next to the selection: Linear (V) / Linear (H) / Frame / Constraint, each with a
 * mini picture of the layout. Opens above the anchor's top-right corner (below it when there is
 * no room). A kind that cannot be used stays visible, dimmed, and says why when tapped.
 * Java 7 only.
 */
public final class WrapPopup {

	public interface Listener {
		void onKind(int kind);
	}

	private static final int[] KINDS = {
			LayoutOps.WRAP_LINEAR_V, LayoutOps.WRAP_LINEAR_H, LayoutOps.WRAP_FRAME, LayoutOps.WRAP_CONSTRAINT};
	private static final int[] GLYPHS = {
			ChromeGlyphView.GLYPH_LINEAR_V, ChromeGlyphView.GLYPH_LINEAR_H,
			ChromeGlyphView.GLYPH_FRAME, ChromeGlyphView.GLYPH_CONSTRAINT};

	private WrapPopup() {
	}

	/**
	 * @param blockedReason one entry per kind (same order as the constants), null = usable
	 */
	public static void show(final Context context, View anchor, String[] blockedReason, final Listener listener) {
		if (anchor == null || anchor.getRootView() == null) return;
		String[] names = {ChromeStrings.wrapLinearV(), ChromeStrings.wrapLinearH(),
				ChromeStrings.wrapFrame(), ChromeStrings.wrapConstraint()};

		LinearLayout box = new LinearLayout(context);
		box.setOrientation(LinearLayout.VERTICAL);
		box.setPadding(dp(context, 12), dp(context, 10), dp(context, 12), dp(context, 10));
		box.setBackground(ChromeTheme.pill(context,
				com.google.android.material.R.attr.colorSurfaceContainerHigh,
				com.google.android.material.R.attr.colorOutlineVariant, 20f));
		box.setElevation(dp(context, 6));

		TextView title = new TextView(context);
		title.setText(ChromeStrings.wrapTitle());
		title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
		title.setTextColor(ChromeTheme.onSurfaceVariant(context));
		title.setPadding(dp(context, 4), 0, 0, dp(context, 6));
		box.addView(title);

		LinearLayout row = new LinearLayout(context);
		row.setOrientation(LinearLayout.HORIZONTAL);
		box.addView(row);

		final PopupWindow[] holder = new PopupWindow[1];
		for (int i = 0; i < KINDS.length; i++) {
			final int kind = KINDS[i];
			final String reason = blockedReason != null && i < blockedReason.length ? blockedReason[i] : null;

			LinearLayout cell = new LinearLayout(context);
			cell.setOrientation(LinearLayout.VERTICAL);
			cell.setGravity(Gravity.CENTER_HORIZONTAL);
			cell.setPadding(dp(context, 4), dp(context, 4), dp(context, 4), dp(context, 4));
			cell.setClickable(true);
			cell.setContentDescription(names[i]);

			ChromeGlyphView preview = new ChromeGlyphView(context);
			preview.setGlyph(GLYPHS[i]);
			preview.setGlyphColor(ChromeTheme.onSecondaryContainer(context));
			LinearLayout tile = new LinearLayout(context);
			tile.setGravity(Gravity.CENTER);
			tile.setBackground(ChromeTheme.pill(context,
					com.google.android.material.R.attr.colorSecondaryContainer, 0, 14f));
			tile.addView(preview, new LinearLayout.LayoutParams(dp(context, 34), dp(context, 34)));
			cell.addView(tile, new LinearLayout.LayoutParams(dp(context, 56), dp(context, 56)));

			TextView label = new TextView(context);
			label.setText(names[i]);
			label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
			label.setTextColor(ChromeTheme.onSurface(context));
			label.setGravity(Gravity.CENTER);
			label.setSingleLine(true);
			LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
					ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
			lp.topMargin = dp(context, 4);
			cell.addView(label, lp);

			cell.setAlpha(reason == null ? 1f : 0.38f);
			cell.setOnClickListener(new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					if (reason != null) {
						Toast.makeText(context, reason, Toast.LENGTH_SHORT).show();
						return;
					}
					if (holder[0] != null) holder[0].dismiss();
					if (listener != null) listener.onKind(kind);
				}
			});
			row.addView(cell, new LinearLayout.LayoutParams(
					ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
		}

		PopupWindow popup = new PopupWindow(box, ViewGroup.LayoutParams.WRAP_CONTENT,
				ViewGroup.LayoutParams.WRAP_CONTENT, true);
		popup.setBackgroundDrawable(new ColorDrawable(0));   // outside tap dismisses
		popup.setOutsideTouchable(true);
		holder[0] = popup;

		View root = anchor.getRootView();
		box.measure(View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
				View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
		int w = box.getMeasuredWidth();
		int h = box.getMeasuredHeight();

		int[] loc = new int[2];
		anchor.getLocationOnScreen(loc);
		Rect frame = new Rect();
		root.getWindowVisibleDisplayFrame(frame);
		int gap = dp(context, 8);
		int x = loc[0] + anchor.getWidth() - w;                 // right edges line up
		int y = loc[1] - h - gap;                                // above the anchor
		if (y < frame.top + gap) y = loc[1] + anchor.getHeight() + gap;   // no room: below
		x = Math.max(frame.left + gap, Math.min(x, frame.right - w - gap));
		y = Math.max(frame.top + gap, Math.min(y, frame.bottom - h - gap));
		popup.showAtLocation(root, Gravity.TOP | Gravity.START, x, y);
	}

	private static int dp(Context c, float v) {
		return ChromeTheme.dp(c, v);
	}
}
