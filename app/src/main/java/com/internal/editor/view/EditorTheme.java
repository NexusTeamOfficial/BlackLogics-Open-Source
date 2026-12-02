package com.nexusteam.internal.editor.view;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.os.Build;
import android.util.Log;
import android.util.TypedValue;

/**
 * Material 3 theme helper for the View Editor.
 * Resolves theme attrs safely (never crashes if attr is missing).
 * Supports Dynamic Color on API 31+ with seed-colour fallback.
 * Java 7 only.
 */
public final class EditorTheme {

    private static final String TAG = "BL_VE";

    // Fallback seed (Material baseline purple)
    public static final int SEED_FALLBACK = 0xFF6750A4;

    private EditorTheme() {}

    /** Resolve a colour attr; returns fallback on any failure. */
    public static int color(Context ctx, int attr, int fallback) {
        if (ctx == null) return fallback;
        try {
            TypedValue tv = new TypedValue();
            Resources.Theme theme = ctx.getTheme();
            if (theme != null && theme.resolveAttribute(attr, tv, true)) {
                if (tv.type >= TypedValue.TYPE_FIRST_COLOR_INT
                        && tv.type <= TypedValue.TYPE_LAST_COLOR_INT) {
                    return tv.data;
                }
                if (tv.resourceId != 0) {
                    return ctx.getResources().getColor(tv.resourceId);
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "color attr resolve failed: " + attr, t);
        }
        return fallback;
    }

    /** Common M3 roles with safe fallbacks. */
    public static int colorPrimary(Context ctx) {
        return color(ctx, android.R.attr.colorPrimary, 0xFF6750A4);
    }

    public static int colorOnPrimary(Context ctx) {
        return color(ctx, getAttr(ctx, "colorOnPrimary"), 0xFFFFFFFF);
    }

    public static int colorPrimaryContainer(Context ctx) {
        return color(ctx, getAttr(ctx, "colorPrimaryContainer"), 0xFFEADDFF);
    }

    public static int colorSurface(Context ctx) {
        return color(ctx, getAttr(ctx, "colorSurface"), isNight(ctx) ? 0xFF1C1B1F : 0xFFFFFBFE);
    }

    public static int colorOnSurface(Context ctx) {
        return color(ctx, getAttr(ctx, "colorOnSurface"), isNight(ctx) ? 0xFFE6E1E5 : 0xFF1C1B1F);
    }

    public static int colorSurfaceVariant(Context ctx) {
        return color(ctx, getAttr(ctx, "colorSurfaceVariant"), isNight(ctx) ? 0xFF49454F : 0xFFE7E0EC);
    }

    public static int colorOnSurfaceVariant(Context ctx) {
        return color(ctx, getAttr(ctx, "colorOnSurfaceVariant"), isNight(ctx) ? 0xFFCAC4D0 : 0xFF49454F);
    }

    public static int colorOutline(Context ctx) {
        return color(ctx, getAttr(ctx, "colorOutline"), isNight(ctx) ? 0xFF938F99 : 0xFF79747E);
    }

    public static int colorError(Context ctx) {
        return color(ctx, getAttr(ctx, "colorError"), 0xFFB3261E);
    }

    /** Selection fill = primary @ 24 % alpha. */
    public static int selectionFill(Context ctx) {
        int p = colorPrimary(ctx);
        return (p & 0x00FFFFFF) | 0x3D000000; // ~24 %
    }

    /** 2 dp stroke colour. */
    public static int selectionStroke(Context ctx) {
        return colorPrimary(ctx);
    }

    public static boolean isNight(Context ctx) {
        if (ctx == null) return false;
        try {
            int night = ctx.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK;
            return night == Configuration.UI_MODE_NIGHT_YES;
        } catch (Throwable t) {
            return false;
        }
    }

    /** Try to resolve a custom attr by name; returns 0 if missing. */
    private static int getAttr(Context ctx, String name) {
        try {
            return ctx.getResources().getIdentifier(name, "attr", ctx.getPackageName());
        } catch (Throwable t) {
            return 0;
        }
    }

    /**
     * Apply a seed colour for Dynamic Color (API 31+).
     * On lower APIs this is a no-op; caller should still use the role methods above.
     */
    public static void applySeed(Context ctx, int seed) {
        if (Build.VERSION.SDK_INT < 31) return;
        // Placeholder – real DynamicColors.applyToActivitiesIfAvailable lives in
        // the host Application. Here we only log so the editor can show the seed.
        Log.i(TAG, "Dynamic Color seed requested: #" + Integer.toHexString(seed));
    }

    public static float dp(Context ctx, float value) {
        if (ctx == null) return value;
        return TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, ctx.getResources().getDisplayMetrics());
    }
}
