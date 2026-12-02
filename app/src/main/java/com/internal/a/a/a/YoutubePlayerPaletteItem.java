package com.nexusteam.internal;

import android.content.Context;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ViewBean;

/** Palette tile for YoutubePlayer (type 73). */
public class YoutubePlayerPaletteItem extends il {

    public YoutubePlayerPaletteItem(Context context) {
        super(context);
    }

    public void a(Context context) {
        super.a(context);
        setWidgetImage(PaletteIcons.res(context, "widget_video_view", R.drawable.widget_button));
        setWidgetName("YoutubePlayer");
    }

    public ViewBean getBean() {
        ViewBean viewBean = new ViewBean();
        viewBean.type = 73;
        viewBean.layout.width = -1;
        viewBean.layout.height = 180;
        viewBean.layout.paddingLeft = 4;
        viewBean.layout.paddingTop = 4;
        viewBean.layout.paddingRight = 4;
        viewBean.layout.paddingBottom = 4;
        viewBean.text.text = "YoutubePlayer";
        // ensure XML tag for libraries without stock type mapping
        try {
            ViewAttrs.setConvert(viewBean, "com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView");
        } catch (Throwable ignored) {}
        return viewBean;
    }
}
