package com.nexusteam.internal;

import android.content.Context;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ViewBean;

/** Palette tile for the ConstraintLayout helper Flow (ViewBean type 235). */
public class FlowPaletteItem extends il {

	public FlowPaletteItem(Context context) {
		super(context);
	}

	@Override
	public void a(Context context) {
		super.a(context);
		try {
			setWidgetImage(PaletteIcons.res(context, "widget_flow", R.drawable.widget_check_box));
		} catch (Throwable ignore) {
		}
		setWidgetName("Flow");
	}

	@Override
	public ViewBean getBean() {
		ViewBean bean = new ViewBean();
		bean.type = 235;
		bean.layout.width = -2;
		bean.layout.height = -2;
		return bean;
	}
}
