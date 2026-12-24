package com.nexusteam.internal;

import android.content.Context;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ViewBean;

/** Palette tile for CircleImageView (type 47). */
public class CircleImageViewPaletteItem extends il {

    public CircleImageViewPaletteItem(Context context) {
        super(context);
    }

    public void a(Context context) {
        super.a(context);
        setWidgetImage(PaletteIcons.res(context, "widget_imageview", R.drawable.widget_button));
        setWidgetName("CircleImageView");
    }

    public ViewBean getBean() {
        ViewBean viewBean = new ViewBean();
        viewBean.type = 47;
        viewBean.layout.width = 64;
        viewBean.layout.height = 64;
        viewBean.layout.paddingLeft = 4;
        viewBean.layout.paddingTop = 4;
        viewBean.layout.paddingRight = 4;
        viewBean.layout.paddingBottom = 4;
        viewBean.text.text = "CircleImageView";
        // ensure XML tag for libraries without stock type mapping
        try {
            ViewAttrs.setConvert(viewBean, "de.hdodenhof.circleimageview.CircleImageView");
        } catch (Throwable ignored) {}
        return viewBean;
    }
}
