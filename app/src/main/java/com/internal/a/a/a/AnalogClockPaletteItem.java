package com.nexusteam.internal;

import android.content.Context;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ViewBean;

/** Palette tile for AnalogClock (type 100). */
public class AnalogClockPaletteItem extends il {

    public AnalogClockPaletteItem(Context context) {
        super(context);
    }

    public void a(Context context) {
        super.a(context);
        setWidgetImage(PaletteIcons.res(context, "widget_calendar", R.drawable.widget_calendar));
        setWidgetName("AnalogClock");
    }

    public ViewBean getBean() {
        ViewBean viewBean = new ViewBean();
        viewBean.type = 100;
        viewBean.layout.width = 120;
        viewBean.layout.height = 120;
        viewBean.layout.paddingLeft = 4;
        viewBean.layout.paddingTop = 4;
        viewBean.layout.paddingRight = 4;
        viewBean.layout.paddingBottom = 4;
        return viewBean;
    }
}
