package com.nexusteam.internal.editor.view;

import android.view.View;
import android.view.ViewGroup;

import com.nexusteam.internal.beans.ViewBean;
import com.nexusteam.internal.hq;

/**
 * Paints the project's theme colours on the widgets INSIDE the design canvas.
 *
 * <p>My Project Settings stores colorPrimary / colorPrimaryDark in the project's
 * ResourceManager. The exported app gets them through its theme, but the canvas is inflated
 * against the editor's own light Material theme, so a Toolbar / AppBarLayout placed in the layout
 * kept the editor's default look no matter what the user picked. This walks the canvas after every
 * theme refresh and after every widget is added, and gives those chrome widgets the project colour
 * (plus a readable title colour).</p>
 *
 * <p>A widget that sets its own background drawable is left alone — the canvas must show what the
 * user set on that widget.</p>
 *
 * Java 7 only.
 */
public final class ThemeTint {

	private ThemeTint() {}

	public static void apply(View root, int primary, int onPrimary) {
		if (root == null || primary == 0) return;
		walk(root, primary, onPrimary, 0);
	}

	private static void walk(View v, int primary, int onPrimary, int depth) {
		if (v == null || depth > 48) return;
		try {
			if (v instanceof androidx.appcompat.widget.Toolbar) {
				androidx.appcompat.widget.Toolbar tb = (androidx.appcompat.widget.Toolbar) v;
				if (!hasOwnBackground(v)) {
					tb.setBackgroundColor(primary);
					tb.setTitleTextColor(onPrimary);
					tb.setSubtitleTextColor(onPrimary);
				}
			} else if (v instanceof com.google.android.material.appbar.AppBarLayout) {
				if (!hasOwnBackground(v)) {
					((com.google.android.material.appbar.AppBarLayout) v).setBackgroundColor(primary);
				}
			}
		} catch (Throwable ignored) {
		}
		if (v instanceof ViewGroup) {
			ViewGroup group = (ViewGroup) v;
			for (int i = 0; i < group.getChildCount(); i++) {
				walk(group.getChildAt(i), primary, onPrimary, depth + 1);
			}
		}
	}

	/** True when this widget carries its own background drawable (set on the widget itself). */
	private static boolean hasOwnBackground(View v) {
		try {
			if (v instanceof hq) {
				ViewBean bean = ((hq) v).getBean();
				if (bean != null && bean.layout != null) {
					String res = bean.layout.backgroundResource;
					return res != null && res.trim().length() > 0;
				}
			}
		} catch (Throwable ignored) {
		}
		return false;
	}
}
