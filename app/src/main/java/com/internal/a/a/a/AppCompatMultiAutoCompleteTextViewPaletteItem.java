package com.nexusteam.internal;

import android.content.Context;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ViewBean;

/** Palette tile for AppCompatMultiAutoCompleteTextView (ViewBean type 82). */
public class AppCompatMultiAutoCompleteTextViewPaletteItem extends il {

	public AppCompatMultiAutoCompleteTextViewPaletteItem(Context context) {
		super(context);
	}

	@Override
	public void a(Context context) {
		super.a(context);
		try {
			setWidgetImage(PaletteIcons.res(context, "widget_app_compat_multi_auto_complete_text_view", R.drawable.widget_check_box));
		} catch (Throwable ignore) {
		}
		setWidgetName("AppCompatMultiAutoCompleteTextView");
	}

	@Override
	public ViewBean getBean() {
		ViewBean bean = new ViewBean();
		bean.type = 224;
		bean.layout.width = -2;
		bean.layout.height = -2;
		bean.layout.paddingLeft = 8;
		bean.layout.paddingTop = 8;
		bean.layout.paddingRight = 8;
		bean.layout.paddingBottom = 8;
		if (bean.text != null) {
			bean.text.text = getName() == null ? "AppCompatMultiAutoCompleteTextView" : getName();
			bean.text.textSize = 14;
		}
		return bean;
	}
}
