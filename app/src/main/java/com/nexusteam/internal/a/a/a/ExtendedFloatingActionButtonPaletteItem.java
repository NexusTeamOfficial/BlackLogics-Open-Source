package com.nexusteam.internal;

import android.content.Context;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ViewBean;

/** Palette tile for ExtendedFloatingActionButton (ViewBean type 45). */
public class ExtendedFloatingActionButtonPaletteItem extends il {

	public ExtendedFloatingActionButtonPaletteItem(Context context) {
		super(context);
	}

	@Override
	public void a(Context context) {
		super.a(context);
		try {
			setWidgetImage(PaletteIcons.res(context, "widget_extended_floating_action_button", R.drawable.widget_check_box));
		} catch (Throwable ignore) {
		}
		setWidgetName("ExtendedFloatingActionButton");
	}

	@Override
	public ViewBean getBean() {
		ViewBean bean = new ViewBean();
		bean.type = 201;
		bean.layout.width = -2;
		bean.layout.height = -2;
		bean.layout.paddingLeft = 8;
		bean.layout.paddingTop = 8;
		bean.layout.paddingRight = 8;
		bean.layout.paddingBottom = 8;
		if (bean.text != null) {
			bean.text.text = getName() == null ? "ExtendedFloatingActionButton" : getName();
			bean.text.textSize = 14;
		}
		return bean;
	}
}
