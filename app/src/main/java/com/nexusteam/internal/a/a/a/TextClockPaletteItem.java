package com.nexusteam.internal;

import android.content.Context;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ViewBean;

/** Palette tile for RatingBar (type 22). */
public class TextClockPaletteItem extends il {

    public TextClockPaletteItem(Context context) {
        super(context);
    }

    public void a(Context context) {
        super.a(context);
        setWidgetImage(PaletteIcons.res(context, "widget_digital_clock", R.drawable.widget_button));
        setWidgetName("TextClock");
    }

    public ViewBean getBean() {
        ViewBean viewBean = new ViewBean();
        viewBean.type = 101;
        viewBean.text.text = "12:00";
        viewBean.convert = "android.widget.TextClock";
        viewBean.layout.width = -2;
        viewBean.layout.height = -2;
        viewBean.layout.paddingLeft = 4;
        viewBean.layout.paddingTop = 4;
        viewBean.layout.paddingRight = 4;
        viewBean.layout.paddingBottom = 4;
        return viewBean;
    }
}
