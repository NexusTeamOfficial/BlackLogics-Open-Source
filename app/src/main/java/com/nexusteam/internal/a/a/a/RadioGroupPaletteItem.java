package com.nexusteam.internal;

import android.content.Context;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ViewBean;

/** Palette tile for RadioGroup (ViewBean type 20). Pattern: see im (Button) / is (Linear(H)). */
public class RadioGroupPaletteItem extends il {

    public RadioGroupPaletteItem(Context context) {
        super(context);
    }

    public void a(Context context) {
        super.a(context);
        setWidgetImage(PaletteIcons.res(context, "widget_radio_group", R.drawable.widget_linear_vertical));
        setWidgetName("RadioGroup");
    }

    public ViewBean getBean() {
        ViewBean viewBean = new ViewBean();
        viewBean.type = 20;
        viewBean.layout.orientation = 1;
        viewBean.layout.width = -1;
        viewBean.layout.paddingLeft = 8;
        viewBean.layout.paddingTop = 8;
        viewBean.layout.paddingRight = 8;
        viewBean.layout.paddingBottom = 8;
        return viewBean;
    }
}
