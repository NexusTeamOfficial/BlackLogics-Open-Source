package com.nexusteam.internal;

import android.content.Context;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ViewBean;

/** Palette tile for MaterialCardView (ViewBean type 30). Pattern: see im (Button) / is (Linear(H)). */
public class MaterialCardPaletteItem extends il {

    public MaterialCardPaletteItem(Context context) {
        super(context);
    }

    public void a(Context context) {
        super.a(context);
        setWidgetImage(PaletteIcons.res(context, "widget_material_card", R.drawable.widget_scrollview));
        setWidgetName("MaterialCard");
    }

    public ViewBean getBean() {
        ViewBean viewBean = new ViewBean();
        viewBean.type = 30;
        viewBean.layout.width = -1;
        viewBean.layout.height = -2;
        viewBean.layout.paddingLeft = 8;
        viewBean.layout.paddingTop = 8;
        viewBean.layout.paddingRight = 8;
        viewBean.layout.paddingBottom = 8;
        viewBean.cardCornerRadius = 12.0f;
        viewBean.cardElevation = 1.0f;
        return viewBean;
    }
}
