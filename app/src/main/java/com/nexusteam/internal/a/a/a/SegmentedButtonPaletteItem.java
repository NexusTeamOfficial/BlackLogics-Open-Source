package com.nexusteam.internal;

import android.content.Context;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ViewBean;

/** Palette tile for SegmentedButton (ViewBean type 47). */
public class SegmentedButtonPaletteItem extends il {

	public SegmentedButtonPaletteItem(Context context) {
		super(context);
	}

	@Override
	public void a(Context context) {
		super.a(context);
		try {
			setWidgetImage(PaletteIcons.res(context, "widget_segmented_button", R.drawable.widget_check_box));
		} catch (Throwable ignore) {
		}
		setWidgetName("SegmentedButton");
	}

	@Override
	public ViewBean getBean() {
		ViewBean bean = new ViewBean();
		bean.type = 203;
		bean.layout.width = -1;
		bean.layout.height = -2;
		bean.layout.paddingLeft = 8;
		bean.layout.paddingTop = 8;
		bean.layout.paddingRight = 8;
		bean.layout.paddingBottom = 8;
		if (bean.text != null) {
			bean.text.text = getName() == null ? "SegmentedButton" : getName();
			bean.text.textSize = 14;
		}
		// A Material 3 segmented button IS a MaterialButtonToggleGroup with these two flags;
		// without them the generated XML is a plain (multi select) toggle group.
		try {
			ViewAttrs.set(bean, "app:singleSelection", "true");
			ViewAttrs.set(bean, "app:selectionRequired", "true");
		} catch (Throwable ignore) {
		}
		return bean;
	}
}
