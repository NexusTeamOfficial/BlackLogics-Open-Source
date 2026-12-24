package com.nexusteam.internal;

import android.content.Context;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ViewBean;

/** Palette tile for ViewPager2 (ViewBean type 93). */
public class ViewPager2PaletteItem extends il {

	public ViewPager2PaletteItem(Context context) {
		super(context);
	}

	@Override
	public void a(Context context) {
		super.a(context);
		try {
			setWidgetImage(PaletteIcons.res(context, "widget_view_pager2", R.drawable.widget_check_box));
		} catch (Throwable ignore) {
		}
		setWidgetName("ViewPager2");
	}

	@Override
	public ViewBean getBean() {
		ViewBean bean = new ViewBean();
		bean.type = 41;
		bean.layout.width = -1;
		bean.layout.height = -2;
		bean.layout.paddingLeft = 8;
		bean.layout.paddingTop = 8;
		bean.layout.paddingRight = 8;
		bean.layout.paddingBottom = 8;
		if (bean.text != null) {
			bean.text.text = getName() == null ? "ViewPager2" : getName();
			bean.text.textSize = 14;
		}
		return bean;
	}
}
