package com.nexusteam.internal;

import android.content.Context;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ViewBean;

/** Palette tile for NumberPicker (type 23). */
public class NumberPickerPaletteItem extends il {

    public NumberPickerPaletteItem(Context context) {
        super(context);
    }

    public void a(Context context) {
        super.a(context);
        setWidgetImage(PaletteIcons.res(context, "widget_textview", R.drawable.widget_button));
        setWidgetName("NumberPicker");
    }

    public ViewBean getBean() {
        ViewBean viewBean = new ViewBean();
        viewBean.type = 23;
        viewBean.layout.width = -2;
        viewBean.layout.height = 80;
        viewBean.layout.paddingLeft = 4;
        viewBean.layout.paddingTop = 4;
        viewBean.layout.paddingRight = 4;
        viewBean.layout.paddingBottom = 4;
        return viewBean;
    }
}
