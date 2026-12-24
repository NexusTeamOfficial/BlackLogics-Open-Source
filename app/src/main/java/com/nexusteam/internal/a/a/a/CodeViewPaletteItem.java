package com.nexusteam.internal;

import android.content.Context;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ViewBean;

/** Palette tile for CodeView (type 69). */
public class CodeViewPaletteItem extends il {

    public CodeViewPaletteItem(Context context) {
        super(context);
    }

    public void a(Context context) {
        super.a(context);
        setWidgetImage(PaletteIcons.res(context, "widget_text_view", R.drawable.widget_button));
        setWidgetName("CodeView");
    }

    public ViewBean getBean() {
        ViewBean viewBean = new ViewBean();
        viewBean.type = 69;
        viewBean.layout.width = -1;
        viewBean.layout.height = 120;
        viewBean.layout.paddingLeft = 4;
        viewBean.layout.paddingTop = 4;
        viewBean.layout.paddingRight = 4;
        viewBean.layout.paddingBottom = 4;
        viewBean.text.text = "CodeView";
        // ensure XML tag for libraries without stock type mapping
        try {
            ViewAttrs.setConvert(viewBean, "br.tiagohm.codeview.CodeView");
        } catch (Throwable ignored) {}
        return viewBean;
    }
}
