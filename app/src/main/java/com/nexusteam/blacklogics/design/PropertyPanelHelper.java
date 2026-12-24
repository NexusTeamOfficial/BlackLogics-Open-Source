package com.nexusteam.blacklogics.design;

import android.view.View;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;

import androidx.annotation.NonNull;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Shows and hides the property panel of the design screen.
 *
 * <p>The panel is a tall view anchored to the bottom of the layout. The only reliable way to hide
 * it is to translate it down by its own measured height: the panel changes height between the
 * properties tab and the events tab, so a constant offset leaves a strip of the panel visible
 * above the control bar. The layout wraps it in a clipping host, so even a partial translation can
 * never draw outside the host.
 *
 * <pre>
 * PropertyPanelHelper.show(viewProperty);   // slide up
 * PropertyPanelHelper.hide(viewProperty);   // slide down, fully gone
 * </pre>
 *
 * <p>Java 7 compatible.
 */
public final class PropertyPanelHelper {

    private static final int DURATION_OPEN = 220;
    private static final int DURATION_CLOSE = 180;

    private PropertyPanelHelper() {
    }

    /** Slides the panel up and makes it visible. */
    public static void show(View panel) {
        if (panel == null) return;
        panel.animate().cancel();
        panel.animate()
                .translationY(0f)
                .setDuration(DURATION_OPEN)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    /** Slides the panel down by its own height, so nothing of it stays on screen. */
    public static void hide(View panel) {
        if (panel == null) return;
        panel.animate().cancel();
        panel.animate()
                .translationY(panel.getHeight())
                .setDuration(DURATION_CLOSE)
                .setInterpolator(new AccelerateInterpolator())
                .start();
    }

    /** Hides the panel at once, without animation. Use it right after inflating the screen. */
    public static void hideNow(View panel) {
        if (panel == null) return;
        panel.setTranslationY(panel.getHeight() == 0 ? 600f : panel.getHeight());
    }

    /** True when the panel is at least half way up. */
    public static boolean isOpen(View panel) {
        return panel != null && panel.getTranslationY() < panel.getHeight() / 2f;
    }

    /**
     * Keeps the control bar and the property panel above the navigation bar on gesture navigation
     * devices, where the system bar is transparent and a bottom aligned view would slide under it.
     *
     * @param root  the view that fills the screen, usually the RelativeLayout that holds the panel
     * @param panel the property panel, or {@code null} when only the root needs the inset
     */
    public static void applyBottomInset(final View root, final View panel) {
        if (root == null) return;
        ViewCompat.setOnApplyWindowInsetsListener(root, new OnApplyWindowInsetsListener() {
            @NonNull
            @Override
            public WindowInsetsCompat onApplyWindowInsets(@NonNull View v, @NonNull WindowInsetsCompat insets) {
                Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                        | WindowInsetsCompat.Type.displayCutout());
                v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                if (panel != null) {
                    panel.setPadding(bars.left, panel.getPaddingTop(), bars.right, 0);
                }
                return insets;
            }
        });
        ViewCompat.requestApplyInsets(root);
    }
}
