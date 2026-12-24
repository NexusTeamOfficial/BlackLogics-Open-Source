package com.nexusteam.internal;

import android.content.Context;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ViewBean;

/** Palette tile for CircularProgressIndicator (type 61). */
public class CircularProgressPaletteItem extends il {

    public CircularProgressPaletteItem(Context context) {
        super(context);
    }

    public void a(Context context) {
        super.a(context);
        setWidgetImage(PaletteIcons.res(context, "widget_circular_progress", R.drawable.widget_progress_bar));
        setWidgetName("CircularProgress");
    }

    public ViewBean getBean() {
        ViewBean viewBean = new ViewBean();
        viewBean.type = 61;
        viewBean.layout.width = -2;  // wrap
        viewBean.layout.height = -2;
        viewBean.indeterminate = "true";
        viewBean.max = 100;
        viewBean.progress = 40;
        return viewBean;
    }
}
