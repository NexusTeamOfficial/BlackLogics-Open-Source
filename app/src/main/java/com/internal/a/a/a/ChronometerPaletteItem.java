package com.nexusteam.internal;

import android.content.Context;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ViewBean;

/** Palette tile for Chronometer (type 106). */
public class ChronometerPaletteItem extends il {

    public ChronometerPaletteItem(Context context) {
        super(context);
    }

    public void a(Context context) {
        super.a(context);
        setWidgetImage(PaletteIcons.res(context, "widget_calendar", R.drawable.widget_button));
        setWidgetName("Chronometer");
    }

    public ViewBean getBean() {
        ViewBean viewBean = new ViewBean();
        viewBean.type = 106;
        viewBean.layout.width = -2;
        viewBean.layout.height = -2;
        viewBean.layout.paddingLeft = 4;
        viewBean.layout.paddingTop = 4;
        viewBean.layout.paddingRight = 4;
        viewBean.layout.paddingBottom = 4;
        viewBean.text.text = "00:00";
        viewBean.text.textSize = 14;
        return viewBean;
    }
}
