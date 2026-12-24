package com.nexusteam.internal;

import android.content.Context;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ViewBean;

/** Palette tile for RecyclerView (ViewBean type 39). Pattern: see im (Button) / is (Linear(H)). */
public class RecyclerViewPaletteItem extends il {

    public RecyclerViewPaletteItem(Context context) {
        super(context);
    }

    public void a(Context context) {
        super.a(context);
        setWidgetImage(PaletteIcons.res(context, "widget_recycler_view", R.drawable.widget_list_view));
        setWidgetName("RecyclerView");
    }

    public ViewBean getBean() {
        ViewBean viewBean = new ViewBean();
        viewBean.type = 39;
        viewBean.layout.width = -1;
        viewBean.layout.height = 200;
        return viewBean;
    }
}
