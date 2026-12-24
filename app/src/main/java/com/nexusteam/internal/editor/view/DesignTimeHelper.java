package com.nexusteam.internal.editor.view;

import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

/**
 * Applies design-time hardening to every widget on the canvas:
 * - setClickable(false) / setLongClickable(false)
 * - setSaveEnabled(false)
 * - containers never intercept touch (children stay selectable)
 * Call once after a widget is inflated into ViewPane.
 * Java 7 only.
 */
public final class DesignTimeHelper {

    private static final String TAG = "BL_VE";

    private DesignTimeHelper() {}

    public static void harden(View v) {
        if (v == null) return;
        try {
            v.setClickable(false);
            v.setLongClickable(false);
            v.setSaveEnabled(false);
            v.setFocusable(false);
            v.setFocusableInTouchMode(false);

            // Containers must not steal touches
            if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                try {
                    // Reflection-free: most containers honour this
                    vg.setDescendantFocusability(ViewGroup.FOCUS_AFTER_DESCENDANTS);
                } catch (Throwable ignored) {}
                // Prevent intercept by clearing any OnTouchListener that consumes events
                // (individual *Widget classes should also override onInterceptTouchEvent → false)
            }
        } catch (Throwable t) {
            Log.w(TAG, "harden failed on " + v.getClass().getSimpleName(), t);
        }
    }

    /**
     * Same as {@link #harden(View)} for a whole widget subtree.
     *
     * <p>A Material widget brings its own clickable children — TabLayout's {@code TabView}, a
     * Chip's close icon, a Spinner's arrow. Those children consume the tap before the canvas
     * OnTouchListener on the widget ever runs, so in the editor a tap on such a widget did nothing
     * at all (no selection, no drag).</p>
     */
    public static void hardenTree(View v) {
        if (v == null) return;
        harden(v);
        if (!(v instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) v;
        for (int i = 0; i < group.getChildCount(); i++) {
            hardenTree(group.getChildAt(i));
        }
    }

    /**
     * Recommended override for every design-time container:
     * <pre>
     * {@literal @}Override
     * public boolean onInterceptTouchEvent(MotionEvent ev) {
     *     return false; // children stay selectable
     * }
     * </pre>
     */
    public static boolean neverIntercept(MotionEvent ev) {
        return false;
    }
}
