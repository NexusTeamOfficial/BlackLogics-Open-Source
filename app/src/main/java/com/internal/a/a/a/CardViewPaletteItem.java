package com.nexusteam.internal;

import android.content.Context;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ViewBean;

/** Palette tile for CardView (ViewBean type 42). Pattern: see im (Button) / is (Linear(H)). */
public class CardViewPaletteItem extends il {

    public CardViewPaletteItem(Context context) {
        super(context);
    }

    public void a(Context context) {
        super.a(context);
        setWidgetImage(PaletteIcons.res(context, "widget_card_view", R.drawable.widget_scrollview));
        setWidgetName("CardView");
    }

    public ViewBean getBean() {
        ViewBean viewBean = new ViewBean();
        viewBean.type = 42;
        viewBean.layout.width = -1;
        viewBean.layout.height = -2;
        viewBean.layout.paddingLeft = 8;
        viewBean.layout.paddingTop = 8;
        viewBean.layout.paddingRight = 8;
        viewBean.layout.paddingBottom = 8;
        viewBean.cardCornerRadius = 8.0f;
        viewBean.cardElevation = 4.0f;
        return viewBean;
    }
}
