package com.nexusteam.internal;

import android.content.Context;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ViewBean;

/** Palette tile for LinearProgressIndicator (type 62). */
public class LinearProgressPaletteItem extends il {

    public LinearProgressPaletteItem(Context context) {
        super(context);
    }

    public void a(Context context) {
        super.a(context);
        setWidgetImage(PaletteIcons.res(context, "widget_linear_progress", R.drawable.widget_progress_bar));
        setWidgetName("LinearProgress");
    }

    public ViewBean getBean() {
        ViewBean viewBean = new ViewBean();
        viewBean.type = 62;
        viewBean.layout.width = -1; // match_parent
        viewBean.layout.height = -2; // wrap
        viewBean.progress = 40;
        viewBean.max = 100;
        viewBean.indeterminate = "false";
        return viewBean;
    }
}
