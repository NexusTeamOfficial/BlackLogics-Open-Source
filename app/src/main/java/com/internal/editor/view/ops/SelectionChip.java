package com.nexusteam.internal.editor.view.ops;

import android.content.Context;
import android.graphics.RectF;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.nexusteam.internal.beans.ViewBean;
import com.nexusteam.internal.editor.view.chrome.ChromeGlyphView;
import com.nexusteam.internal.editor.view.chrome.ChromeStrings;
import com.nexusteam.internal.editor.view.chrome.ChromeTheme;

/**
 * Floating "Wrap" chip that sits on the top-right corner of the selected widget (above it, or
 * below when the widget touches the top). Off by default (Canvas settings → Selection tools).
 * It only shows while a widget is selected, nothing is being dragged and the widget can be wrapped,
 * and it follows the widget while the canvas is zoomed or panned. Java 7 only.
 */
public final class SelectionChip extends LinearLayout {

	private static final long REFRESH_MS = 100L;

	private final int[] loc = new int[2];
	private final int[] parentLoc = new int[2];
	private final RectF rect = new RectF();

	private boolean featureOn = false;
	private boolean dragging = false;
	private View selectionView;
	private ViewBean selectionBean;
	private WidgetActions actions;

	private final Runnable ticker = new Runnable() {
		@Override
		public void run() {
			if (getVisibility() != VISIBLE || !isAttachedToWindow()) return;
			reposition();
			postDelayed(this, REFRESH_MS);
		}
	};

	public SelectionChip(Context context) {
		super(context);
		setOrientation(HORIZONTAL);
		setGravity(Gravity.CENTER_VERTICAL);
		setPadding(dp(10), 0, dp(14), 0);
		setMinimumHeight(dp(40));
		setBackground(ChromeTheme.pill(context, com.google.android.material.R.attr.colorSecondaryContainer,
				com.google.android.material.R.attr.colorOutlineVariant, 20f));
		setElevation(dp(3));
		setClickable(true);
		setContentDescription(ChromeStrings.wrapChip());

		ChromeGlyphView glyph = new ChromeGlyphView(context);
		glyph.setGlyph(ChromeGlyphView.GLYPH_WRAP);
		glyph.setGlyphColor(ChromeTheme.onSecondaryContainer(context));
		addView(glyph, new LayoutParams(dp(20), dp(20)));

		TextView label = new TextView(context);
		label.setText(ChromeStrings.wrapChip());
		label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
		label.setTextColor(ChromeTheme.onSecondaryContainer(context));
		LayoutParams lp = new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
		lp.leftMargin = dp(6);
		addView(label, lp);

		setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				if (actions != null && selectionBean != null) actions.onWrapChipClicked(selectionBean, SelectionChip.this);
			}
		});
		setVisibility(GONE);
	}

	public void setActions(WidgetActions actions) {
		this.actions = actions;
	}

	public void setFeatureEnabled(boolean on) {
		featureOn = on;
		refresh();
	}

	public void setDragging(boolean dragging) {
		this.dragging = dragging;
		refresh();
	}

	/** Call on every selection change; {@code view} / {@code bean} null = nothing selected. */
	public void setSelection(View view, ViewBean bean) {
		selectionView = view;
		selectionBean = bean;
		refresh();
	}

	private void refresh() {
		removeCallbacks(ticker);
		boolean show = featureOn && !dragging && selectionView != null && selectionBean != null
				&& actions != null && actions.canWrap(selectionBean);
		setVisibility(show ? VISIBLE : GONE);
		if (show) {
			reposition();
			if (isAttachedToWindow()) postDelayed(ticker, REFRESH_MS);
		}
	}

	@Override
	protected void onAttachedToWindow() {
		super.onAttachedToWindow();
		if (getVisibility() == VISIBLE) {
			removeCallbacks(ticker);
			postDelayed(ticker, REFRESH_MS);
		}
	}

	@Override
	protected void onDetachedFromWindow() {
		removeCallbacks(ticker);
		super.onDetachedFromWindow();
	}

	private void reposition() {
		View sel = selectionView;
		if (sel == null || !(getParent() instanceof View) || sel.getWidth() <= 0 || sel.getHeight() <= 0) {
			setAlpha(0f);
			return;
		}
		// on-screen rectangle of the selection, scale of every ancestor included
		float sx = 1f;
		float sy = 1f;
		View walk = sel;
		int guard = 0;
		while (walk != null && guard++ < 64) {
			sx *= walk.getScaleX();
			sy *= walk.getScaleY();
			if (!(walk.getParent() instanceof View)) break;
			walk = (View) walk.getParent();
		}
		sel.getLocationOnScreen(loc);
		rect.set(loc[0], loc[1], loc[0] + sel.getWidth() * sx, loc[1] + sel.getHeight() * sy);

		View parent = (View) getParent();
		parent.getLocationOnScreen(parentLoc);
		float cw = getWidth() > 0 ? getWidth() : dp(80);
		float ch = getHeight() > 0 ? getHeight() : dp(40);
		float gap = dp(6);

		float x = rect.right - cw;
		float y = rect.top - ch - gap;
		if (y < parentLoc[1]) y = rect.top + gap;   // no room above: sit inside the top-right corner
		// stay inside the canvas area
		float minX = parentLoc[0] + gap;
		float maxX = parentLoc[0] + parent.getWidth() - cw - gap;
		float minY = parentLoc[1] + gap;
		float maxY = parentLoc[1] + parent.getHeight() - ch - gap;
		x = Math.max(minX, Math.min(x, Math.max(minX, maxX)));
		y = Math.max(minY, Math.min(y, Math.max(minY, maxY)));

		setTranslationX(x - parentLoc[0]);
		setTranslationY(y - parentLoc[1]);
		setAlpha(1f);
	}

	private int dp(float v) {
		return ChromeTheme.dp(getContext(), v);
	}
}
