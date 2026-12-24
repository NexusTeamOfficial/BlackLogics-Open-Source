package com.nexusteam.internal;

import android.content.Context;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ViewBean;

/** Palette tile for AutoCompleteTextView (type 26). */
public class AutoCompleteTextViewPaletteItem extends il {

    public AutoCompleteTextViewPaletteItem(Context context) {
        super(context);
    }

    public void a(Context context) {
        super.a(context);
        setWidgetImage(PaletteIcons.res(context, "widget_edittext", R.drawable.widget_button));
        setWidgetName("AutoCompleteTextView");
    }

    public ViewBean getBean() {
        ViewBean viewBean = new ViewBean();
        viewBean.type = 26;
        viewBean.layout.width = -2;
        viewBean.layout.height = -2;
        viewBean.layout.paddingLeft = 4;
        viewBean.layout.paddingTop = 4;
        viewBean.layout.paddingRight = 4;
        viewBean.layout.paddingBottom = 4;
        viewBean.text.text = "AutoCompleteTextView";
        // ensure XML tag for libraries without stock type mapping
        try {
            ViewAttrs.setConvert(viewBean, "AutoCompleteTextView");
        } catch (Throwable ignored) {}
        return viewBean;
    }
}
