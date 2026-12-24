package com.nexusteam.internal;

import android.content.Context;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ViewBean;

/** Palette tile for RelativeLayout (ViewBean type 1). */
public class RelativeLayoutPaletteItem extends il {

    public RelativeLayoutPaletteItem(Context context) {
        super(context);
    }

    public void a(Context context) {
        super.a(context);
        setWidgetImage(PaletteIcons.res(context, "widget_relative_layout", R.drawable.widget_linear_horizontal));
        setWidgetName("RelativeLayout");
    }

    public ViewBean getBean() {
        ViewBean viewBean = new ViewBean();
        viewBean.type = 1;
        viewBean.layout.width = -1;
        viewBean.layout.height = 150;
        viewBean.layout.paddingLeft = 8;
        viewBean.layout.paddingTop = 8;
        viewBean.layout.paddingRight = 8;
        viewBean.layout.paddingBottom = 8;
        return viewBean;
    }
}
