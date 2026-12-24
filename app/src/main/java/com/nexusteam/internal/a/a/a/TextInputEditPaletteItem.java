package com.nexusteam.internal;

import android.content.Context;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ViewBean;

/** Palette tile for TextInputEditText (ViewBean type 32). Pattern: see im (Button) / is (Linear(H)). */
public class TextInputEditPaletteItem extends il {

    public TextInputEditPaletteItem(Context context) {
        super(context);
    }

    public void a(Context context) {
        super.a(context);
        setWidgetImage(PaletteIcons.res(context, "widget_text_input_edit", R.drawable.widget_edit_text));
        setWidgetName("TextInputEditText");
    }

    public ViewBean getBean() {
        ViewBean viewBean = new ViewBean();
        viewBean.type = 32;
        viewBean.layout.width = -2;
        viewBean.layout.paddingLeft = 8;
        viewBean.layout.paddingTop = 8;
        viewBean.layout.paddingRight = 8;
        viewBean.layout.paddingBottom = 8;
        viewBean.text.hint = "Hint";
        return viewBean;
    }
}
