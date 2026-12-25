package com.nexusteam.blacklogics.themepack;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Deep skin: HAR activity pe active (downloaded) theme ka colour / text / flag lagata hai.
 *
 * Sab kuch theme JSON se aata hai — koi colour code me hardcoded nahi:
 *
 *   "colors":   {"primary":"#1565C0","secondary":"#00897B","on_primary":"#FFFFFF",
 *                "background":"#F4F8FD","surface":"#FFFFFF","text":"#10233B",
 *                "text_muted":"#5B7185","stroke_1":"#1565C0","stroke_2":"#00897B"},
 *   "colors_dark": { ... night mode ke liye ... },
 *   "strings":  {"greeting":"🌊 Ocean Theme 🌊", ...},
 *   "flags":    {"skin":true,"tint_text":true,"tint_cards":true,"tint_bars":true,
 *                "splash_greeting":true,"snow":true}
 *
 * flags = true/false switches (JSON me badlo, app me turant asar).
 */
public final class Skin {

    private static final String TAG = "Skin";
    private static final int MAX_DEPTH = 40;

    private Skin() {
    }

    /** Application.onCreate me ek baar — har activity ke resume pe skin lagta hai. */
    public static void install(Application app) {
        try {
            app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityCreated(Activity a, Bundle b) {
                }

                @Override
                public void onActivityStarted(Activity a) {
                }

                @Override
                public void onActivityResumed(Activity a) {
                    apply(a);
                }

                @Override
                public void onActivityPaused(Activity a) {
                }

                @Override
                public void onActivityStopped(Activity a) {
                }

                @Override
                public void onActivitySaveInstanceState(Activity a, Bundle b) {
                }

                @Override
                public void onActivityDestroyed(Activity a) {
                }
            });
        } catch (Throwable t) {
            Log.e(TAG, "install failed", t);
        }
    }

    // ------------------------------------------------------------------
    // Theme readers
    // ------------------------------------------------------------------

    /** Active pack — skin off (Settings) ya koi theme active na ho to null. */
    public static ThemePack pack(Context c) {
        try {
            if (!FestivalSkin.enabled(c)) return null;
            return ThemePackManager.get(c).getActiveTheme();
        } catch (Throwable t) {
            return null;
        }
    }

    public static boolean isNight(Context c) {
        try {
            return (c.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        } catch (Throwable t) {
            return false;
        }
    }

    /** JSON ka true/false switch. */
    public static boolean flag(Context c, String key, boolean fallback) {
        try {
            ThemePack p = pack(c);
            return p == null ? fallback : p.effect(key, fallback);
        } catch (Throwable t) {
            return fallback;
        }
    }

    public static int color(Context c, String key, int fallback) {
        try {
            ThemePack p = pack(c);
            return p == null ? fallback : p.color(key, isNight(c), fallback);
        } catch (Throwable t) {
            return fallback;
        }
    }

    public static String text(Context c, String key) {
        try {
            ThemePack p = pack(c);
            return p == null ? "" : p.string(key);
        } catch (Throwable t) {
            return "";
        }
    }

    // ------------------------------------------------------------------
    // Apply
    // ------------------------------------------------------------------

    /** Jin activities ka UI skin nahi chhoota (home screen ka apna look hai). */
    private static boolean skip(Activity a) {
        try {
            String n = a.getClass().getName();
            return n.endsWith(".MyProjectsActivity");
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * Home screen (MyProjectsActivity) pe skin ka sirf ek hissa lagta hai: theme ka home_logo.
     * Baaki UI (background, text, cards) waisa hi rehta hai jaisa original layout me hai.
     */
    private static void applyHomeLogo(Activity a) {
        try {
            android.graphics.drawable.Drawable d = FestivalSkin.image(a, "home_logo");
            if (d == null) return;
            int id = a.getResources().getIdentifier("baseTop", "id", a.getPackageName());
            View v = id == 0 ? null : a.findViewById(id);
            if (v instanceof android.widget.ImageView) {
                ((android.widget.ImageView) v).setImageDrawable(d);
                v.setVisibility(View.VISIBLE);
            }
        } catch (Throwable t) {
            Log.e(TAG, "applyHomeLogo failed", t);
        }
    }

    /** Ek activity pe poori skin. Har activity ke resume pe chalta hai. */
    public static void apply(Activity a) {
        if (a == null) return;
        if (skip(a)) {
            applyHomeLogo(a);
            return;
        }
        try {
            ThemePack p = pack(a);
            if (p == null) return;
            if (!p.effect("skin", true)) return;

            boolean night = isNight(a);
            int bg = p.color("background", night, 0);
            int surface = p.color("surface", night, 0);
            int primary = p.color("primary", night, 0);
            int secondary = p.color("secondary", night, 0);
            int onPrimary = p.color("on_primary", night, 0xFFFFFFFF);
            int text = p.color("text", night, 0);
            int muted = p.color("text_muted", night, 0);

            boolean tintText = p.effect("tint_text", false);
            boolean tintCards = p.effect("tint_cards", true);
            boolean tintBars = p.effect("tint_bars", true);

            if (bg != 0) {
                View content = a.findViewById(android.R.id.content);
                if (content != null) content.setBackgroundColor(bg);
            }
            View decor = a.getWindow() != null ? a.getWindow().getDecorView() : null;
            if (decor != null) {
                walk(decor, primary, secondary, onPrimary, bg, surface, text, muted,
                        tintText, tintCards, tintBars, false, 0);
            }

            // Status bar / navigation bar bhi theme ke primary colour me + icons ka
            // light/dark appearance primary ki luminance se.
            if (tintBars && primary != 0 && a.getWindow() != null) {
                try {
                    a.getWindow().setStatusBarColor(primary);
                    a.getWindow().setNavigationBarColor(primary);
                    androidx.core.view.WindowInsetsControllerCompat bars =
                            androidx.core.view.WindowCompat.getInsetsController(
                                    a.getWindow(), a.getWindow().getDecorView());
                    boolean light = androidx.core.graphics.ColorUtils
                            .calculateLuminance(primary) > 0.5;
                    bars.setAppearanceLightStatusBars(light);
                    bars.setAppearanceLightNavigationBars(light);
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable t) {
            Log.e(TAG, "apply failed", t);
        }
    }

    private static void walk(View v, int primary, int secondary, int onPrimary, int bg, int surface,
                             int text, int muted, boolean tintText, boolean tintCards,
                             boolean tintBars, boolean inBar, int depth) {
        if (v == null || depth > MAX_DEPTH) return;
        try {
            if (v instanceof com.google.android.material.appbar.CollapsingToolbarLayout) {
                // CollapsingToolbar ka title khud draw karta hai (koi TextView nahi hota),
                // isliye iske expanded/collapsed title colours alag set karne padte hain.
                com.google.android.material.appbar.CollapsingToolbarLayout ctl =
                        (com.google.android.material.appbar.CollapsingToolbarLayout) v;
                if (tintBars && primary != 0) {
                    ctl.setContentScrimColor(primary);
                    ctl.setStatusBarScrimColor(primary);
                    ctl.setCollapsedTitleTextColor(onPrimary);
                    ctl.setExpandedTitleTextColor(ColorStateList.valueOf(onPrimary));
                }
                inBar = true;
            } else if (v instanceof MaterialToolbar) {
                if (tintBars && primary != 0) v.setBackgroundColor(primary);
                ((MaterialToolbar) v).setTitleTextColor(onPrimary);
                ((MaterialToolbar) v).setSubtitleTextColor(onPrimary);
                inBar = true;
            } else if (v instanceof androidx.appcompat.widget.Toolbar) {
                if (tintBars && primary != 0) v.setBackgroundColor(primary);
                ((androidx.appcompat.widget.Toolbar) v).setTitleTextColor(onPrimary);
                inBar = true;
            } else if (v instanceof AppBarLayout) {
                if (tintBars && primary != 0) v.setBackgroundColor(primary);
                inBar = true;
            } else if (v instanceof FloatingActionButton) {
                if (primary != 0) {
                    ((FloatingActionButton) v).setBackgroundTintList(
                            ColorStateList.valueOf(primary));
                    ((FloatingActionButton) v).setImageTintList(
                            ColorStateList.valueOf(onPrimary));
                }
            } else if (v instanceof TextInputLayout) {
                if (primary != 0) ((TextInputLayout) v).setBoxStrokeColor(primary);
                if (secondary != 0) ((TextInputLayout) v).setHintTextColor(
                        ColorStateList.valueOf(secondary));
            } else if (v instanceof MaterialCardView) {
                if (tintCards) {
                    if (surface != 0) ((MaterialCardView) v).setCardBackgroundColor(surface);
                    if (primary != 0) ((MaterialCardView) v).setStrokeColor(primary);
                }
            } else if (v instanceof MaterialButton) {
                // Button ka text white rehta hai, sirf filled background tint karte hain.
                if (primary != 0 && !(v instanceof FloatingActionButton)) {
                    ((MaterialButton) v).setBackgroundTintList(ColorStateList.valueOf(primary));
                    ((MaterialButton) v).setTextColor(onPrimary);
                    ((MaterialButton) v).setIconTint(ColorStateList.valueOf(onPrimary));
                }
            } else if (v instanceof TextView) {
                if (tintText && !inBar && text != 0) {
                    ((TextView) v).setTextColor(text);
                }
            }
        } catch (Throwable ignored) {
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                walk(g.getChildAt(i), primary, secondary, onPrimary, bg, surface, text, muted,
                        tintText, tintCards, tintBars, inBar, depth + 1);
            }
        }
    }
}
