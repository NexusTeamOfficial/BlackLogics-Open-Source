package com.nexusteam.internal;

import android.content.Context;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ViewBean;

/** Palette tile for CollapsingToolbar (type 55). */
public class CollapsingToolbarPaletteItem extends il {

    public CollapsingToolbarPaletteItem(Context context) {
        super(context);
    }

    public void a(Context context) {
        super.a(context);
        setWidgetImage(PaletteIcons.res(context, "widget_scrollview", R.drawable.widget_button));
        setWidgetName("CollapsingToolbar");
    }

    public ViewBean getBean() {
        ViewBean viewBean = new ViewBean();
        viewBean.type = 55;
        viewBean.layout.width = -1;
        viewBean.layout.height = 180;
        viewBean.layout.paddingLeft = 4;
        viewBean.layout.paddingTop = 4;
        viewBean.layout.paddingRight = 4;
        viewBean.layout.paddingBottom = 4;
        viewBean.text.text = "CollapsingToolbar";
        // ensure XML tag for libraries without stock type mapping
        try {
            ViewAttrs.setConvert(viewBean, "com.google.android.material.appbar.CollapsingToolbarLayout");
        } catch (Throwable ignored) {}
        return viewBean;
    }
}
