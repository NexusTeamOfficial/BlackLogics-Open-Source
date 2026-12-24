package com.nexusteam.internal;

import android.content.Context;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ViewBean;

/** Palette tile for BottomNavigationView (ViewBean type 35). Pattern: see im (Button) / is (Linear(H)). */
public class BottomNavPaletteItem extends il {

    public BottomNavPaletteItem(Context context) {
        super(context);
    }

    public void a(Context context) {
        super.a(context);
        setWidgetImage(PaletteIcons.res(context, "widget_bottom_nav", R.drawable.widget_list_view));
        setWidgetName("BottomNav");
    }

    public ViewBean getBean() {
        ViewBean viewBean = new ViewBean();
        viewBean.type = 35;
        viewBean.layout.width = -1;
        return viewBean;
    }
}
