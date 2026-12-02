package com.nexusteam.internal;

import android.content.Context;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ViewBean;

/** Palette tile for SignInButton (type 42). */
public class SignInButtonPaletteItem extends il {

    public SignInButtonPaletteItem(Context context) {
        super(context);
    }

    public void a(Context context) {
        super.a(context);
        setWidgetImage(PaletteIcons.res(context, "widget_button", R.drawable.widget_button));
        setWidgetName("SignInButton");
    }

    public ViewBean getBean() {
        ViewBean viewBean = new ViewBean();
        viewBean.type = 113;
        viewBean.layout.width = -2;
        viewBean.layout.height = -2;
        viewBean.layout.paddingLeft = 4;
        viewBean.layout.paddingTop = 4;
        viewBean.layout.paddingRight = 4;
        viewBean.layout.paddingBottom = 4;
        viewBean.text.text = "SignInButton";
        // ensure XML tag for libraries without stock type mapping
        try {
            ViewAttrs.setConvert(viewBean, "com.google.android.gms.common.SignInButton");
        } catch (Throwable ignored) {}
        return viewBean;
    }
}
