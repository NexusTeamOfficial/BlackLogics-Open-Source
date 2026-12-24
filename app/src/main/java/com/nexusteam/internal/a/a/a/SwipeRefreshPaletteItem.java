package com.nexusteam.internal;

import android.content.Context;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ViewBean;

/** Palette tile for SwipeRefresh (type 59). */
public class SwipeRefreshPaletteItem extends il {

    public SwipeRefreshPaletteItem(Context context) {
        super(context);
    }

    public void a(Context context) {
        super.a(context);
        setWidgetImage(PaletteIcons.res(context, "widget_linear_vertical", R.drawable.widget_button));
        setWidgetName("SwipeRefresh");
    }

    public ViewBean getBean() {
        ViewBean viewBean = new ViewBean();
        viewBean.type = 59;
        viewBean.layout.width = -1;
        viewBean.layout.height = -1;
        viewBean.layout.paddingLeft = 4;
        viewBean.layout.paddingTop = 4;
        viewBean.layout.paddingRight = 4;
        viewBean.layout.paddingBottom = 4;
        return viewBean;
    }
}
