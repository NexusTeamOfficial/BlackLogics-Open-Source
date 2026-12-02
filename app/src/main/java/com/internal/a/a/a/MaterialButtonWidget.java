package com.nexusteam.internal;

import android.content.Context;
import com.google.android.material.button.MaterialButton;
import com.nexusteam.internal.beans.ViewBean;

/** Real MaterialButton (com.google.android.material.button.MaterialButton). */
public class MaterialButtonWidget extends MaterialButton implements hq {

	private ViewBean bean;
	private boolean fixed;
	private boolean selected;

	/** true when the constructor already applied a variant style from the theme. */
	private boolean styleFromTheme = false;

	public MaterialButtonWidget(Context context) {
		super(context);
		initDefaults();
	}

	/**
	 * Creates the button with one of the Material 3 button styles. {@code defStyleAttr} is a THEME
	 * ATTRIBUTE ({@code ?attr/materialButtonTonalStyle} ...), which is how MaterialButton picks its
	 * style — there is no runtime setStyle in the Material 1.14 library.
	 */
	public MaterialButtonWidget(Context context, int defStyleAttr) {
		super(context, null, defStyleAttr);
		this.styleFromTheme = defStyleAttr != 0;
		initDefaults();
	}

	/**
	 * Factory used by the canvas: builds the widget with the variant style of the bean, or with the
	 * default constructor when this Material version / theme does not expose that style.
	 */
	public static MaterialButtonWidget createForBean(Context context, ViewBean bean) {
		int defStyleAttr = defStyleAttrFor(styleOf(bean));
		// only when the theme really defines that attribute — otherwise MaterialButton would fall
		// back to the filled default and the variant would silently disappear
		if (defStyleAttr != 0 && resolves(context, defStyleAttr)) {
			try {
				return new MaterialButtonWidget(context, defStyleAttr);
			} catch (Throwable ignored) {
			}
		}
		return new MaterialButtonWidget(context);
	}

	/** true when this theme resolves the attribute (i.e. ?attr/materialButtonTonalStyle exists). */
	private static boolean resolves(Context context, int attrResId) {
		try {
			android.util.TypedValue value = new android.util.TypedValue();
			return context.getTheme().resolveAttribute(attrResId, value, true);
		} catch (Throwable ignored) {
			return false;
		}
	}

	/**
	 * Style string -> Material theme attribute ({@code R.attr.materialButtonTonalStyle} ...).
	 * Reflection on purpose: an older library without one of these attrs must not break the build.
	 */
	public static int defStyleAttrFor(String style) {
		if (style == null || style.length() == 0) return 0;
		String name;
		if (style.contains("Tonal")) {
			name = "materialButtonTonalStyle";
		} else if (style.contains("Elevated")) {
			name = "materialButtonElevatedStyle";
		} else if (style.contains("Outlined")) {
			name = "materialButtonOutlinedStyle";
		} else if (style.contains("Text")) {
			name = "materialButtonTextStyle";
		} else {
			name = "materialButtonStyle";
		}
		try {
			Class<?> rAttr = Class.forName("com.google.android.material.R$attr");
			return rAttr.getField(name).getInt(null);
		} catch (Throwable ignored) {
			return 0;
		}
	}

	private void initDefaults() {
		setClickable(false);
		setFocusable(false);
		setSaveEnabled(false);
		try {
			setText("Text");
			setTextSize(14f);
		} catch (Throwable ignore) {
		}
	}

	@Override
	public ViewBean getBean() {
		return bean;
	}

	@Override
	public void setBean(ViewBean viewBean) {
		this.bean = viewBean;
		if (viewBean == null) return;
		try {
			if (viewBean.text != null && viewBean.text.text != null
					&& viewBean.text.text.length() > 0) {
				setText(viewBean.text.text);
			}
		} catch (Throwable ignore) {
		}
		applyVariant(viewBean);
	}

	/** M3 button corner radius. */
	private static final float CORNER_DP = 20.0f;

	/**
	 * Material 3 button variant from the {@code style} attribute:
	 * {@code Widget.Material3.Button.TonalButton}, {@code ...OutlinedButton},
	 * {@code ...TextButton}, {@code ...ElevatedButton} (anything else = filled).
	 *
	 * <p>Two steps, on purpose:</p>
	 * <ol>
	 *   <li>paint the variant with its real M3 colour roles (secondaryContainer / outline /
	 *       surface / primary) — this works on every material library version and never touches a
	 *       constant that may not exist;</li>
	 *   <li>then, best effort, hand the library the real style resource through
	 *       {@code setStyle(int)} by reflection — when that method is the style-resource variant
	 *       the widget re-applies itself exactly as the app will.</li>
	 * </ol>
	 *
	 * <p>The attribute stays in {@code bean.attrs}, so the exported XML keeps the
	 * {@code style="@style/..."} line and the real app always shows the true variant.</p>
	 */
	private void applyVariant(ViewBean viewBean) {
		String style = styleOf(viewBean);
		if (style == null || style.length() == 0) return;
		// built with the real style -> the library already painted it, do not overpaint
		if (this.styleFromTheme) return;
		paintVariant(variantOf(style));
	}

	/** 0 = filled, 1 = tonal, 2 = outlined, 3 = text, 4 = elevated. */
	private static int variantOf(String style) {
		if (style.contains("Tonal")) return 1;
		if (style.contains("Elevated")) return 4;
		if (style.contains("Outlined")) return 2;
		if (style.contains("Text")) return 3;
		return 0;
	}

	/** The M3 colour roles of each variant, painted by hand (no library constant needed). */
	private void paintVariant(int variant) {
		try {
			int primary = materialColor(com.google.android.material.R.attr.colorPrimary, 0xFF6750A4);
			int onPrimary = materialColor(com.google.android.material.R.attr.colorOnPrimary, 0xFFFFFFFF);
			int secondaryContainer = materialColor(
					com.google.android.material.R.attr.colorSecondaryContainer, 0xFFE8DEF8);
			int onSecondaryContainer = materialColor(
					com.google.android.material.R.attr.colorOnSecondaryContainer, 0xFF1D192B);
			int outline = materialColor(com.google.android.material.R.attr.colorOutline, 0xFF79747E);
			int surfaceLow = materialColor(
					com.google.android.material.R.attr.colorSurfaceContainerLow, 0xFFF7F2FA);

			// setBackground() on a MaterialButton replaces its MaterialShapeDrawable and flags the button
			// "background overwritten": MaterialButtonToggleGroup.addView() then throws
			// IllegalStateException ("Attempted to get ShapeAppearanceModel from a MaterialButton which has
			// an overwritten background"). The colour roles go through the button's own API instead.
			int fill;
			int textColor;
			int strokePx = 0;
			int strokeColor = 0;
			switch (variant) {
				case 1:  // tonal
					fill = secondaryContainer;
					textColor = onSecondaryContainer;
					break;
				case 2:  // outlined
					fill = 0x00000000;
					strokePx = Math.max(1, (int) kp.a(getContext(), 1.0f));
					strokeColor = outline;
					textColor = primary;
					break;
				case 3:  // text
					fill = 0x00000000;
					textColor = primary;
					break;
				case 4:  // elevated
					fill = surfaceLow;
					textColor = primary;
					break;
				default: // filled
					fill = primary;
					textColor = onPrimary;
					break;
			}
			setBackgroundTintList(android.content.res.ColorStateList.valueOf(fill));
			setStrokeWidth(strokePx);
			if (strokePx > 0) setStrokeColor(android.content.res.ColorStateList.valueOf(strokeColor));
			setCornerRadius((int) kp.a(getContext(), CORNER_DP));
			setTextColor(textColor);
			setElevation(variant == 4 ? kp.a(getContext(), 2.0f) : 0.0f);
		} catch (Throwable ignored) {
		}
	}

	private int materialColor(int attrResId, int fallback) {
		try {
			return com.google.android.material.color.MaterialColors.getColor(this, attrResId);
		} catch (Throwable ignored) {
			return fallback;
		}
	}

	/** "style", "app:style" or "android:style" — whichever the loader / palette wrote. */
	private static String styleOf(ViewBean viewBean) {
		try {
			if (viewBean.attrs == null) return null;
			String style = viewBean.attrs.get("style");
			if (style == null) style = viewBean.attrs.get("app:style");
			if (style == null) style = viewBean.attrs.get("android:style");
			return style;
		} catch (Throwable ignored) {
			return null;
		}
	}

	@Override
	public boolean getFixed() {
		return fixed;
	}

	@Override
	public void setSelection(boolean value) {
		this.selected = value;
		this.fixed = value;
		applySelectionBorder(value);
		try {
			invalidate();
		} catch (Throwable ignore) {
		}
	}

	/** 2dp selection outline drawn on top, so every widget shows it (not only containers). */
	private void applySelectionBorder(boolean on) {
		try {
			if (android.os.Build.VERSION.SDK_INT < 23) return;
			if (!on) {
				setForeground(null);
				return;
			}
			android.graphics.drawable.GradientDrawable outline =
					new android.graphics.drawable.GradientDrawable();
			outline.setColor(0x00000000);
			outline.setStroke((int) (2 * kp.a(getContext(), 1.0f)), 0xFFA8C7FA);
			setForeground(outline);
		} catch (Throwable ignore) {
		}
	}

	public boolean isSelectedForEdit() {
		return selected;
	}
}
