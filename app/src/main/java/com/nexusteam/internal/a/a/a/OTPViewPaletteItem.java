package com.nexusteam.internal;

import android.content.Context;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ViewBean;

/** Palette tile for OTPView (type 70). */
public class OTPViewPaletteItem extends il {

    public OTPViewPaletteItem(Context context) {
        super(context);
    }

    public void a(Context context) {
        super.a(context);
        setWidgetImage(PaletteIcons.res(context, "widget_edittext", R.drawable.widget_button));
        setWidgetName("OTPView");
    }

    public ViewBean getBean() {
        ViewBean viewBean = new ViewBean();
        viewBean.type = 70;
        viewBean.layout.width = -2;
        viewBean.layout.height = -2;
        viewBean.layout.paddingLeft = 4;
        viewBean.layout.paddingTop = 4;
        viewBean.layout.paddingRight = 4;
        viewBean.layout.paddingBottom = 4;
        viewBean.text.text = "OTPView";
        // ensure XML tag for libraries without stock type mapping
        try {
            ViewAttrs.setConvert(viewBean, "com.chaos.view.PinView");
        } catch (Throwable ignored) {}
        return viewBean;
    }
}
