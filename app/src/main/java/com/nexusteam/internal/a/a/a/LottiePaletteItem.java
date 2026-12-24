package com.nexusteam.internal;

import android.content.Context;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ViewBean;

/** Palette tile for LottieAnimationView (ViewBean type 46). Pattern: see im (Button) / is (Linear(H)). */
public class LottiePaletteItem extends il {

    public LottiePaletteItem(Context context) {
        super(context);
    }

    public void a(Context context) {
        super.a(context);
        setWidgetImage(PaletteIcons.res(context, "widget_lottie", R.drawable.widget_image_view));
        setWidgetName("Lottie");
    }

    public ViewBean getBean() {
        ViewBean viewBean = new ViewBean();
        viewBean.type = 46;
        viewBean.layout.width = -1;
        viewBean.layout.height = 200;
        return viewBean;
    }
}
