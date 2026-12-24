package com.nexusteam.internal;

import android.content.Context;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ViewBean;

/** Palette tile for TabLayout (ViewBean type 58). */
public class TabLayoutPaletteItem extends il {

	public TabLayoutPaletteItem(Context context) {
		super(context);
	}

	@Override
	public void a(Context context) {
		super.a(context);
		try {
			setWidgetImage(PaletteIcons.res(context, "widget_tab_layout", R.drawable.widget_check_box));
		} catch (Throwable ignore) {
		}
		setWidgetName("TabLayout");
	}

	@Override
	public ViewBean getBean() {
		ViewBean bean = new ViewBean();
		bean.type = 36;
		bean.layout.width = -1;
		bean.layout.height = -2;
		bean.layout.paddingLeft = 8;
		bean.layout.paddingTop = 8;
		bean.layout.paddingRight = 8;
		bean.layout.paddingBottom = 8;
		// Same defaults Sketchware Pro gives its TabLayout palette item
		// (dev/aldi/sayuti/editor/view/palette/IconTabLayout.java): match_parent width, the blue
		// background, the Material class and the seven app:tab* attributes. A TabLayout holds no
		// text and no child views — tabs are added with the TabLayout blocks.
		bean.layout.backgroundColor = 0xFF008DCD;
		try {
			ViewAttrs.setConvert(bean, "com.google.android.material.tabs.TabLayout");
			ViewAttrs.set(bean, "app:tabGravity", "fill");
			ViewAttrs.set(bean, "app:tabMode", "fixed");
			ViewAttrs.set(bean, "app:tabIndicatorHeight", "3dp");
			ViewAttrs.set(bean, "app:tabIndicatorColor", "@android:color/white");
			ViewAttrs.set(bean, "app:tabSelectedTextColor", "@android:color/white");
			ViewAttrs.set(bean, "app:tabTextColor", "@android:color/white");
			ViewAttrs.set(bean, "app:tabTextAppearance",
					"@android:style/TextAppearance.Widget.TabWidget");
		} catch (Throwable ignored) {
		}
		return bean;
	}
}
