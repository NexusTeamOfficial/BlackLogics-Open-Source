package com.nexusteam.internal.editor.view.chrome;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.ViewGroup;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * The one bar above the design canvas.
 *
 * <p>v5 spent a whole 48dp row on a device switcher, a zoom pill and a blueprint toggle, and the
 * zoom percentage was the only thing that changed all day. v6 keeps exactly one chip — the device
 * the design is previewed on — and moves every switch into the Canvas &amp; build sheet it opens.
 * The row is 40dp on a phone, 44dp on a tablet and 48dp on a desktop window, and it holds:</p>
 *
 * <pre>
 * [📱 Phone · 360 × 800 ▾ •]                                [⤢ Fit]
 *  └ device chip: tap = canvas settings, long-press = rotate  └ only while zoomed
 * </pre>
 *
 * <p>The Fit chip is invisible while the frame is at its fit scale, so the bar normally carries a
 * single control. It appears the moment the user pinches or pans away from fit, which is exactly
 * when "get me back" is useful.</p>
 */
public class CanvasBar extends LinearLayout {

	public interface Listener {
		void onOpenSettings();

		void onFit();

		void onRotate();
	}

	private final ChromeGlyphView deviceGlyph;
	private final ChromeGlyphView chevron;
	private final ChromeGlyphView fitGlyph;
	private final TextView deviceLabel;
	private final TextView fitLabel;
	private final LinearLayout deviceChip;
	private final LinearLayout fitChip;
	private final View blueprintDot;

	private CanvasUiSpec spec;
	private Listener listener;
	private CanvasDeviceProfile profile = CanvasDeviceProfile.phone();
	private CanvasSettings settings = new CanvasSettings();
	private boolean zoomed = false;

	public CanvasBar(Context context) {
		this(context, null);
	}

	public CanvasBar(Context context, AttributeSet attrs) {
		super(context, attrs);
		setOrientation(HORIZONTAL);
		setGravity(Gravity.CENTER_VERTICAL);
		setBackground(barBackground(context));

		// ---- device chip -------------------------------------------------
		deviceChip = new LinearLayout(context);
		deviceChip.setOrientation(HORIZONTAL);
		deviceChip.setGravity(Gravity.CENTER_VERTICAL);
		deviceChip.setClickable(true);
		deviceChip.setFocusable(true);
		deviceChip.setBackground(ripple(context,
				ChromeTheme.pill(context, com.google.android.material.R.attr.colorSurfaceContainerHigh,
						com.google.android.material.R.attr.colorOutlineVariant, 18f)));

		deviceGlyph = new ChromeGlyphView(context);
		deviceGlyph.setGlyphColor(ChromeTheme.onSurface(context));
		deviceChip.addView(deviceGlyph, square(18));

		blueprintDot = new View(context);
		GradientDrawable dot = new GradientDrawable();
		dot.setShape(GradientDrawable.OVAL);
		dot.setColor(0xFF9BDCFF);
		blueprintDot.setBackground(dot);
		blueprintDot.setVisibility(GONE);
		LinearLayout.LayoutParams dotParams = new LinearLayout.LayoutParams(dp(6), dp(6));
		dotParams.leftMargin = dp(4);
		deviceChip.addView(blueprintDot, dotParams);

		deviceLabel = new TextView(context);
		deviceLabel.setTextColor(ChromeTheme.onSurface(context));
		deviceLabel.setSingleLine(true);
		deviceLabel.setMaxLines(1);
		// never let a long frame name push the Fit chip off a 360dp bar
		deviceLabel.setEllipsize(android.text.TextUtils.TruncateAt.END);
		deviceLabel.setMaxWidth(Math.round(
				getResources().getDisplayMetrics().widthPixels * 0.58f));
		LinearLayout.LayoutParams labelParams =
				new LinearLayout.LayoutParams(
				ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
		labelParams.leftMargin = dp(8);
		deviceChip.addView(deviceLabel, labelParams);

		chevron = new ChromeGlyphView(context);
		chevron.setGlyph(ChromeGlyphView.GLYPH_CHEVRON_DOWN);
		chevron.setGlyphColor(ChromeTheme.onSurfaceVariant(context));
		LinearLayout.LayoutParams chevronParams = square(14);
		chevronParams.leftMargin = dp(4);
		deviceChip.addView(chevron, chevronParams);

		deviceChip.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
				if (listener != null) listener.onOpenSettings();
			}
		});
		deviceChip.setOnLongClickListener(new OnLongClickListener() {
			@Override
			public boolean onLongClick(View v) {
				v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
				if (listener != null) listener.onRotate();
				return true;
			}
		});

		LinearLayout.LayoutParams chipParams =
				new LinearLayout.LayoutParams(
				ViewGroup.LayoutParams.WRAP_CONTENT, dp(32));
		chipParams.gravity = Gravity.CENTER_VERTICAL;
		addView(deviceChip, chipParams);

		// ---- spacer ------------------------------------------------------
		View spacer = new View(context);
		addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));

		// ---- fit chip (only while zoomed / panned) -----------------------
		fitChip = new LinearLayout(context);
		fitChip.setOrientation(HORIZONTAL);
		fitChip.setGravity(Gravity.CENTER_VERTICAL);
		fitChip.setClickable(true);
		fitChip.setFocusable(true);
		fitChip.setVisibility(GONE);
		fitChip.setContentDescription(ChromeStrings.fitHint());
		fitChip.setBackground(ripple(context,
				ChromeTheme.pill(context, com.google.android.material.R.attr.colorSecondaryContainer,
						0, 18f)));
		fitGlyph = new ChromeGlyphView(context);
		fitGlyph.setGlyph(ChromeGlyphView.GLYPH_FIT);
		fitGlyph.setGlyphColor(ChromeTheme.onSecondaryContainer(context));
		fitChip.addView(fitGlyph, square(16));
		fitLabel = new TextView(context);
		fitLabel.setText(ChromeStrings.fit());
		fitLabel.setTextColor(ChromeTheme.onSecondaryContainer(context));
		fitLabel.setSingleLine(true);
		LinearLayout.LayoutParams fitLabelParams =
				new LinearLayout.LayoutParams(
				ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
		fitLabelParams.leftMargin = dp(6);
		fitChip.addView(fitLabel, fitLabelParams);
		fitChip.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
				if (listener != null) listener.onFit();
			}
		});
		LinearLayout.LayoutParams fitChipParams =
				new LinearLayout.LayoutParams(
				ViewGroup.LayoutParams.WRAP_CONTENT, dp(32));
		fitChipParams.gravity = Gravity.CENTER_VERTICAL;
		addView(fitChip, fitChipParams);

		applySpec(CanvasUiSpec.of(360, 800));
		applyState(profile, settings);
	}

	// ---------------------------------------------------------------- api

	public void setListener(Listener listener) {
		this.listener = listener;
	}

	/** Sizes the bar for the current window size class (phone / tablet / desktop). */
	public void applySpec(CanvasUiSpec spec) {
		if (spec == null) return;
		// the host calls this from onLayoutChange; without this guard every apply would request
		// another layout and the bar would never settle
		boolean unchanged = this.spec != null
				&& this.spec.sizeClass() == spec.sizeClass()
				&& this.spec.widthDp() == spec.widthDp();
		this.spec = spec;
		if (unchanged) return;
		int sidePadding = dp(spec.isCompact() ? 6 : 8);
		setPadding(sidePadding, 0, sidePadding, 0);
		setMinimumHeight(dp(spec.barHeightDp()));

		int chipHeight = spec.isCompact() ? 32 : 36;
		LayoutParams chipParams = (LayoutParams) deviceChip.getLayoutParams();
		if (chipParams != null) {
			chipParams.height = dp(chipHeight);
			deviceChip.setLayoutParams(chipParams);
		}
		LayoutParams fitParams = (LayoutParams) fitChip.getLayoutParams();
		if (fitParams != null) {
			fitParams.height = dp(chipHeight);
			fitChip.setLayoutParams(fitParams);
		}

		deviceLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, spec.bodySp());
		fitLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, spec.bodySp());
		requestLayout();
	}

	/** Shows the device + state on the chip. */
	public void applyState(CanvasDeviceProfile profile, CanvasSettings settings) {
		if (profile == null) profile = CanvasDeviceProfile.phone();
		if (settings == null) settings = new CanvasSettings();
		this.profile = profile;
		this.settings = settings;

		deviceGlyph.setGlyph(ChromeGlyphView.forKind(profile.kind()));
		deviceLabel.setText(summary(profile));
		blueprintDot.setVisibility(settings.blueprint ? VISIBLE : GONE);
		deviceChip.setContentDescription(ChromeStrings.canvas() + ": " + summary(profile)
				+ ". " + ChromeStrings.canvasHint());
	}

	/** The Fit chip only exists while the frame is away from its fit scale. */
	public void setZoomed(boolean zoomed) {
		if (this.zoomed == zoomed) return;
		this.zoomed = zoomed;
		fitChip.animate().cancel();
		if (zoomed) {
			fitChip.setVisibility(VISIBLE);
			fitChip.setAlpha(0f);
			fitChip.animate().alpha(1f).setDuration(140L).start();
		} else {
			fitChip.animate().alpha(0f).setDuration(140L).withEndAction(new Runnable() {
				@Override
				public void run() {
					fitChip.setVisibility(GONE);
				}
			}).start();
		}
	}

	public CanvasDeviceProfile getProfile() {
		return profile;
	}

	/** "Phone · 360 × 800 dp" — the chip text. */
	private String summary(CanvasDeviceProfile profile) {
		boolean hindi = ChromeStrings.hindi();
		String kind = profile.shortLabel(hindi);
		String dims = profile.dimensions(hindi);
		if (spec.isCompact() && dims.length() > 16) {
			// a 360dp phone has no room for "Tablet 7" · 600 × 960 dp" — keep the size only
			dims = profile.isAuto() ? dims : profile.widthDp() + " × " + profile.heightDp();
		}
		return kind + " · " + dims;
	}

	// ---------------------------------------------------------------- drawing

	private GradientDrawable barBackground(Context context) {
		GradientDrawable drawable = new GradientDrawable();
		drawable.setColor(ChromeTheme.surfaceLow(context));
		drawable.setStroke(Math.max(1, dp(1)), ChromeTheme.outlineVariant(context));
		return drawable;
	}

	private RippleDrawable ripple(Context context, GradientDrawable content) {
		return new RippleDrawable(ColorStateList.valueOf(0x33FFFFFF), content, null);
	}

	private LinearLayout.LayoutParams square(int dp) {
		return new LinearLayout.LayoutParams(dp(dp), dp(dp));
	}

	private int dp(int value) {
		return ChromeTheme.dp(getContext(), value);
	}
}
