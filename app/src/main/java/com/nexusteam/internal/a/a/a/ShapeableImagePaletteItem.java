package com.nexusteam.internal;

import android.content.Context;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ViewBean;

/** Palette tile for ShapeableImage (type 60). */
public class ShapeableImagePaletteItem extends il {

    public ShapeableImagePaletteItem(Context context) {
        super(context);
    }

    public void a(Context context) {
        super.a(context);
        setWidgetImage(PaletteIcons.res(context, "widget_imageview", R.drawable.widget_button));
        setWidgetName("ShapeableImage");
    }

    public ViewBean getBean() {
        ViewBean viewBean = new ViewBean();
        viewBean.type = 60;
        viewBean.layout.width = 64;
        viewBean.layout.height = 64;
        viewBean.layout.paddingLeft = 4;
        viewBean.layout.paddingTop = 4;
        viewBean.layout.paddingRight = 4;
        viewBean.layout.paddingBottom = 4;
        return viewBean;
    }
}
