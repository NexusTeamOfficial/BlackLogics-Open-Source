package com.nexusteam.internal;

import android.content.Context;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ViewBean;

/** Palette tile for SearchBar (ViewBean type 95). */
public class SearchBarPaletteItem extends il {

	public SearchBarPaletteItem(Context context) {
		super(context);
	}

	@Override
	public void a(Context context) {
		super.a(context);
		try {
			setWidgetImage(PaletteIcons.res(context, "widget_search_bar", R.drawable.widget_check_box));
		} catch (Throwable ignore) {
		}
		setWidgetName("SearchBar");
	}

	@Override
	public ViewBean getBean() {
		ViewBean bean = new ViewBean();
		bean.type = 233;
		bean.layout.width = -1;
		bean.layout.height = -2;
		bean.layout.paddingLeft = 8;
		bean.layout.paddingTop = 8;
		bean.layout.paddingRight = 8;
		bean.layout.paddingBottom = 8;
		if (bean.text != null) {
			bean.text.text = getName() == null ? "SearchBar" : getName();
			bean.text.textSize = 14;
		}
		return bean;
	}
}
