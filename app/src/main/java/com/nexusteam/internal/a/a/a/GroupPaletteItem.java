package com.nexusteam.internal;

import android.content.Context;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ViewBean;

/** Palette tile for the ConstraintLayout helper Group (ViewBean type 236). */
public class GroupPaletteItem extends il {

	public GroupPaletteItem(Context context) {
		super(context);
	}

	@Override
	public void a(Context context) {
		super.a(context);
		try {
			setWidgetImage(PaletteIcons.res(context, "widget_group", R.drawable.widget_check_box));
		} catch (Throwable ignore) {
		}
		setWidgetName("Group");
	}

	@Override
	public ViewBean getBean() {
		ViewBean bean = new ViewBean();
		bean.type = 236;
		bean.layout.width = -2;
		bean.layout.height = -2;
		return bean;
	}
}
