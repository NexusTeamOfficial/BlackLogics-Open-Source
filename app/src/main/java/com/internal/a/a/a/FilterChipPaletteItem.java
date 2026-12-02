package com.nexusteam.internal;

import android.content.Context;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ViewBean;

/** Palette tile for FilterChip (ViewBean type 64). Reuses ChipWidget on canvas. */
public class FilterChipPaletteItem extends il {

    public FilterChipPaletteItem(Context context) {
        super(context);
    }

    public void a(Context context) {
        super.a(context);
        setWidgetImage(PaletteIcons.res(context, "widget_chip", R.drawable.widget_check_box));
        setWidgetName("FilterChip");
    }

    public ViewBean getBean() {
        ViewBean viewBean = new ViewBean();
        viewBean.type = 64;
        viewBean.layout.paddingLeft = 8;
        viewBean.layout.paddingTop = 8;
        viewBean.layout.paddingRight = 8;
        viewBean.layout.paddingBottom = 8;
        viewBean.text.text = getName();
        return viewBean;
    }
}
