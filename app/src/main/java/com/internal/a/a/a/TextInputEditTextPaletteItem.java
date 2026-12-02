package com.nexusteam.internal;

import android.content.Context;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ViewBean;

/** Palette tile for TextInputEditText (ViewBean type 69). */
public class TextInputEditTextPaletteItem extends il {

	public TextInputEditTextPaletteItem(Context context) {
		super(context);
	}

	@Override
	public void a(Context context) {
		super.a(context);
		try {
			setWidgetImage(PaletteIcons.res(context, "widget_text_input_edit_text", R.drawable.widget_check_box));
		} catch (Throwable ignore) {
		}
		setWidgetName("TextInputEditText");
	}

	@Override
	public ViewBean getBean() {
		ViewBean bean = new ViewBean();
		bean.type = 32;
		bean.layout.width = -2;
		bean.layout.height = -2;
		bean.layout.paddingLeft = 8;
		bean.layout.paddingTop = 8;
		bean.layout.paddingRight = 8;
		bean.layout.paddingBottom = 8;
		if (bean.text != null) {
			bean.text.text = getName() == null ? "TextInputEditText" : getName();
			bean.text.textSize = 14;
		}
		return bean;
	}
}
