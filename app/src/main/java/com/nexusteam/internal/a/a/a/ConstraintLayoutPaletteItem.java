package com.nexusteam.internal;

import android.content.Context;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ViewBean;

/** Palette tile for ConstraintLayout (ViewBean type 43). Pattern: see im (Button) / is (Linear(H)). */
public class ConstraintLayoutPaletteItem extends il {

    public ConstraintLayoutPaletteItem(Context context) {
        super(context);
    }

    public void a(Context context) {
        super.a(context);
        setWidgetImage(PaletteIcons.res(context, "widget_constraint_layout", R.drawable.widget_scrollview));
        setWidgetName("ConstraintLayout");
    }

    public ViewBean getBean() {
        ViewBean viewBean = new ViewBean();
        viewBean.type = 43;
        viewBean.layout.width = -1;
        viewBean.layout.height = 150;
        viewBean.layout.paddingLeft = 8;
        viewBean.layout.paddingTop = 8;
        viewBean.layout.paddingRight = 8;
        viewBean.layout.paddingBottom = 8;
        return viewBean;
    }
}
