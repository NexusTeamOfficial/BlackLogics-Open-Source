package com.nexusteam.internal;

import android.content.Context;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ViewBean;

/** Palette tile for AppCompatCheckedTextView (ViewBean type 87). */
public class AppCompatCheckedTextViewPaletteItem extends il {

	public AppCompatCheckedTextViewPaletteItem(Context context) {
		super(context);
	}

	@Override
	public void a(Context context) {
		super.a(context);
		try {
			setWidgetImage(PaletteIcons.res(context, "widget_app_compat_checked_text_view", R.drawable.widget_check_box));
		} catch (Throwable ignore) {
		}
		setWidgetName("AppCompatCheckedTextView");
	}

	@Override
	public ViewBean getBean() {
		ViewBean bean = new ViewBean();
		bean.type = 229;
		bean.layout.width = -2;
		bean.layout.height = -2;
		bean.layout.paddingLeft = 8;
		bean.layout.paddingTop = 8;
		bean.layout.paddingRight = 8;
		bean.layout.paddingBottom = 8;
		if (bean.text != null) {
			bean.text.text = getName() == null ? "AppCompatCheckedTextView" : getName();
			bean.text.textSize = 14;
		}
		return bean;
	}
}
