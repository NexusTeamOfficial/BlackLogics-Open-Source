package com.nexusteam.blacklogics.ui;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.content.Context;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;

import com.nexusteam.blacklogics.R;
import com.nexusteam.blacklogics.SnowView;
import com.nexusteam.blacklogics.themepack.FestivalSkin;
import com.nexusteam.blacklogics.themepack.ThemePack;

import org.json.JSONArray;
import org.json.JSONObject;

/** Festival effects (naam purana hai). Sab kuch active theme ke JSON se aata hai. Java 7 safe. */
public final class ChristmasTheme {

    public static final boolean ENABLED = true;

    private static final String PREFS = "christmas_prefs";
    private static final String KEY_SNOW = "snow";
    private static final String SNOW_TAG = "christmas_snow";

    public static boolean isSnowEnabled(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getBoolean(KEY_SNOW, true);
    }

    public static void setSnowEnabled(Activity activity, boolean on) {
        activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putBoolean(KEY_SNOW, on).apply();
        syncSnow(activity);
    }

    /** Adds or removes the snow layer above the whole screen. Touches pass through it. */
    public static void syncSnow(Activity activity) {
        // Skip third party screens such as ads.
        if (activity.getClass().getName().startsWith("com.google.")) return;
        TypedValue value = new TypedValue();
        if (activity.getTheme().resolveAttribute(android.R.attr.windowIsTranslucent, value, true)
                && value.data != 0) {
            return;
        }
        try {
            ViewGroup decor = (ViewGroup) activity.getWindow().getDecorView();
            View old = decor.findViewWithTag(SNOW_TAG);
            if (old != null) decor.removeView(old);

            if (!ENABLED || !isSnowEnabled(activity)) return;
            ThemePack pack = FestivalSkin.pack(activity);
            JSONObject p = pack == null ? null : pack.particles();
            if (p == null || "none".equals(p.optString("type", "snow"))) return;

            boolean night = FestivalSkin.night(activity);
            SnowView view = new SnowView(activity, null);
           /* view.configure(p.optString("type", "snow"), p.optString("emoji", ""),
                    colors(p, night), p.optInt("count", 40),
                    "up".equals(p.optString("direction", "down")));*/
            view.setTag(SNOW_TAG);
            view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            decor.addView(view, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        } catch (Throwable ignored) {
        }
    }

    private static int[] colors(JSONObject p, boolean night) {
        JSONArray a = night ? p.optJSONArray("colors_dark") : null;
        if (a == null) a = p.optJSONArray("colors");
        if (a == null) return null;
        int[] out = new int[a.length()];
        for (int i = 0; i < out.length; i++) {
            Integer c = ThemePack.color(a.optString(i, ""));
            out[i] = c == null ? 0xFFFFFFFF : c.intValue();
        }
        return out;
    }

    /** Settings row tabhi dikhao jab current theme me particles hon. */
    public static boolean hasParticles(Context context) {
        ThemePack pack = FestivalSkin.pack(context);
        return pack != null && pack.particles() != null;
    }

    private ChristmasTheme() {
    }

    public static void apply(Activity activity) {
        if (!ENABLED) return;
        // Festival skin off (default) ho to Christmas overlay bhi nahi — app normal look me.
        if (!FestivalSkin.enabled(activity)) return;
        // Theme pack active ho (effects.christmas false) to Christmas overlay skip —
        // warna pack ke colours pe christmas overlay bhaari pad jaata hai.
        if (!com.nexusteam.blacklogics.themepack.ThemePackUi.effect(activity, "christmas", false)) {
            return;
        }
        activity.getTheme().applyStyle(R.style.ThemeOverlay_Christmas, true);
        TypedValue value = new TypedValue();
        boolean translucent = activity.getTheme().resolveAttribute(
                android.R.attr.windowIsTranslucent, value, true) && value.data != 0;
        if (!translucent) {
            activity.getTheme().applyStyle(R.style.ThemeOverlay_Christmas_Bars, true);
        }
    }

    public static void install(Application app) {
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                apply(activity);
            }

            @Override public void onActivityStarted(Activity activity) {}
            @Override public void onActivityResumed(Activity activity) {
                syncSnow(activity);
                if (activity.getClass().getName().endsWith(".MyProjectsActivity")) {
                    com.nexusteam.blacklogics.themepack.ThemePackUi.showWishIfAny(activity);
                }
            }
            @Override public void onActivityPaused(Activity activity) {}
            @Override public void onActivityStopped(Activity activity) {}
            @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}
            @Override public void onActivityDestroyed(Activity activity) {}
        });
    }
}
