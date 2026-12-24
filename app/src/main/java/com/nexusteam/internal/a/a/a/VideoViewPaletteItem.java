package com.nexusteam.internal;

import android.content.Context;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ViewBean;

/** Palette tile for VideoView (ViewBean type 24). Pattern: see im (Button) / is (Linear(H)). */
public class VideoViewPaletteItem extends il {

    public VideoViewPaletteItem(Context context) {
        super(context);
    }

    public void a(Context context) {
        super.a(context);
        setWidgetImage(PaletteIcons.res(context, "widget_video_view", R.drawable.widget_web_view));
        setWidgetName("VideoView");
    }

    public ViewBean getBean() {
        ViewBean viewBean = new ViewBean();
        viewBean.type = 24;
        viewBean.layout.width = -1;
        viewBean.layout.height = 200;
        return viewBean;
    }
}
