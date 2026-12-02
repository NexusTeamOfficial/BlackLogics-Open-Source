package com.nexusteam.internal;

import android.content.Context;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ViewBean;

/** Palette tile for ViewPager (ViewBean type 40). Pattern: see im (Button) / is (Linear(H)). */
public class ViewPagerPaletteItem extends il {

    public ViewPagerPaletteItem(Context context) {
        super(context);
    }

    public void a(Context context) {
        super.a(context);
        setWidgetImage(PaletteIcons.res(context, "widget_view_pager", R.drawable.widget_list_view));
        setWidgetName("ViewPager");
    }

    public ViewBean getBean() {
        ViewBean viewBean = new ViewBean();
        viewBean.type = 40;
        viewBean.layout.width = -1;
        viewBean.layout.height = 200;
        return viewBean;
    }
}
