package com.nexusteam.internal;

import android.content.Context;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ViewBean;

/** Palette tile for SwitchCompat (ViewBean type 88). */
public class SwitchCompatPaletteItem extends il {

	public SwitchCompatPaletteItem(Context context) {
		super(context);
	}

	@Override
	public void a(Context context) {
		super.a(context);
		try {
			setWidgetImage(PaletteIcons.res(context, "widget_switch_compat", R.drawable.widget_check_box));
		} catch (Throwable ignore) {
		}
		setWidgetName("SwitchCompat");
	}

	@Override
	public ViewBean getBean() {
		ViewBean bean = new ViewBean();
		bean.type = 93;
		bean.layout.width = -1;
		bean.layout.height = -2;
		bean.layout.paddingLeft = 8;
		bean.layout.paddingTop = 8;
		bean.layout.paddingRight = 8;
		bean.layout.paddingBottom = 8;
		if (bean.text != null) {
			bean.text.text = getName() == null ? "SwitchCompat" : getName();
			bean.text.textSize = 14;
		}
		return bean;
	}
}
