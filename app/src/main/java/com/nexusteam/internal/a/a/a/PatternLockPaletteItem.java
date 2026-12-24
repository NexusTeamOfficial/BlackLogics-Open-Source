package com.nexusteam.internal;

import android.content.Context;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ViewBean;

/** Palette tile for PatternLock (type 68). */
public class PatternLockPaletteItem extends il {

    public PatternLockPaletteItem(Context context) {
        super(context);
    }

    public void a(Context context) {
        super.a(context);
        setWidgetImage(PaletteIcons.res(context, "widget_linear_horizontal", R.drawable.widget_button));
        setWidgetName("PatternLock");
    }

    public ViewBean getBean() {
        ViewBean viewBean = new ViewBean();
        viewBean.type = 68;
        viewBean.layout.width = -2;
        viewBean.layout.height = 200;
        viewBean.layout.paddingLeft = 4;
        viewBean.layout.paddingTop = 4;
        viewBean.layout.paddingRight = 4;
        viewBean.layout.paddingBottom = 4;
        viewBean.text.text = "PatternLock";
        // ensure XML tag for libraries without stock type mapping
        try {
            ViewAttrs.setConvert(viewBean, "com.andrognito.patternlockview.PatternLockView");
        } catch (Throwable ignored) {}
        return viewBean;
    }
}
