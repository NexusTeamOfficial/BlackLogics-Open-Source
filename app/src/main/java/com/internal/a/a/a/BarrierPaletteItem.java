package com.nexusteam.internal;

import android.content.Context;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ViewBean;

/** Palette tile for the ConstraintLayout helper Barrier (ViewBean type 234). */
public class BarrierPaletteItem extends il {

	public BarrierPaletteItem(Context context) {
		super(context);
	}

	@Override
	public void a(Context context) {
		super.a(context);
		try {
			setWidgetImage(PaletteIcons.res(context, "widget_barrier", R.drawable.widget_check_box));
		} catch (Throwable ignore) {
		}
		setWidgetName("Barrier");
	}

	@Override
	public ViewBean getBean() {
		ViewBean bean = new ViewBean();
		bean.type = 234;
		bean.layout.width = -2;
		bean.layout.height = -2;
		try { ViewAttrs.set(bean, "app:barrierDirection", "end"); } catch (Throwable ignore) {}
		return bean;
	}
}
