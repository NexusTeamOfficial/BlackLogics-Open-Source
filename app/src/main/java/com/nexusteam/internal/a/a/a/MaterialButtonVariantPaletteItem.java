package com.nexusteam.internal;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.color.MaterialColors;
import com.nexusteam.internal.beans.ViewBean;

/**
 * Palette tile for one Material 3 button <b>variant</b> — Tonal, Outlined, Text and Elevated.
 *
 * <p>The ViewBean stays type 29 (MaterialButton); the variant travels as the {@code style}
 * attribute, so the exported XML is the same thing Android Studio writes:</p>
 *
 * <pre>style="@style/Widget.Material3.Button.TonalButton"</pre>
 *
 * <p>The tile icon is drawn from the theme colours of that variant (a filled / tonal / outlined /
 * text / raised chip), so the palette shows the difference without shipping five PNGs, and the
 * canvas shows the real widget because {@code MaterialButtonWidget} applies the same style with
 * {@link MaterialButton#setStyle(int)}.</p>
 */
public class MaterialButtonVariantPaletteItem extends MaterialButtonPaletteItem {

	public static final String STYLE_TONAL = "Widget.Material3.Button.TonalButton";
	public static final String STYLE_OUTLINED = "Widget.Material3.Button.OutlinedButton";
	public static final String STYLE_TEXT = "Widget.Material3.Button.TextButton";
	public static final String STYLE_ELEVATED = "Widget.Material3.Button.ElevatedButton";

	public static final String LABEL_TONAL = "Button Tonal";
	public static final String LABEL_OUTLINED = "Button Outline";
	public static final String LABEL_TEXT = "Button Text";
	public static final String LABEL_ELEVATED = "Button Raised";

	/** Default text a dropped variant button carries. */
	private static final String TEXT_DEFAULT = "Button";

	private final String styleName;
	private final String label;

	public MaterialButtonVariantPaletteItem(Context context, String styleName, String label) {
		super(context);
		this.styleName = styleName;
		this.label = label;
		setName(label);
		try {
			setWidgetName(label);
		} catch (Throwable ignored) {
		}
		applyVariantIcon();
	}

	@Override
	public ViewBean getBean() {
		ViewBean bean = super.getBean();
		if (bean == null) return null;
		if (bean.attrs == null) {
			bean.attrs = new java.util.LinkedHashMap<String, String>();
		}
		// written as style="@style/..." by hj.java (no android: prefix for this key)
		bean.attrs.put("style", "@style/" + styleName);
		if (bean.text != null) {
			// the widget's own text stays short — the variant is the style, not the label
			bean.text.text = TEXT_DEFAULT;
		}
		return bean;
	}

	/** Filled / tonal / outlined / text / raised chip in the palette, from the theme colours. */
	private void applyVariantIcon() {
		try {
			Context ctx = getContext();
			float radius = kp.a(ctx, 6.0f);
			GradientDrawable shape = new GradientDrawable();
			shape.setCornerRadius(radius);
			int primary = MaterialColors.getColor(this, com.google.android.material.R.attr.colorPrimary);
			int secondaryContainer = MaterialColors.getColor(this,
					com.google.android.material.R.attr.colorSecondaryContainer);
			int outline = MaterialColors.getColor(this, com.google.android.material.R.attr.colorOutline);
			int surfaceHigh = MaterialColors.getColor(this,
					com.google.android.material.R.attr.colorSurfaceContainerHigh);
			int stroke = Math.max(1, (int) kp.a(ctx, 1.0f));
			// a GradientDrawable has no intrinsic size — without this the ImageView stays blank
			shape.setSize((int) kp.a(ctx, 20.0f), (int) kp.a(ctx, 12.0f));
			if (STYLE_TONAL.equals(styleName)) {
				shape.setColor(secondaryContainer);
			} else if (STYLE_OUTLINED.equals(styleName)) {
				shape.setColor(0x00000000);
				shape.setStroke(stroke, outline);
			} else if (STYLE_TEXT.equals(styleName)) {
				// a text button has no container — only its label, drawn here as a primary outline
				shape.setColor(0x00000000);
				shape.setStroke(stroke, primary);
			} else if (STYLE_ELEVATED.equals(styleName)) {
				shape.setColor(surfaceHigh);
				shape.setStroke(stroke, outline);
			} else {
				shape.setColor(primary);
			}
			setWidgetImageDrawable(shape);
		} catch (Throwable ignored) {
			// the MaterialButton icon from the super class stays
		}
	}
}
