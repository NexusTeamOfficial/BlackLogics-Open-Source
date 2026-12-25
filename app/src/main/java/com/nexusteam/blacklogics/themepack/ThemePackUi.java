package com.nexusteam.blacklogics.themepack;

import android.app.Activity;
import android.content.Context;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;

import com.airbnb.lottie.LottieAnimationView;
import com.airbnb.lottie.LottieComposition;
import com.airbnb.lottie.LottieCompositionFactory;
import com.airbnb.lottie.LottieListener;

import java.io.File;
import java.util.HashMap;

/**
 * Active theme pack ko app me lagane ke helpers. Sab local file se — koi network nahi.
 *
 * Example:
 *   ThemePack pack = ThemePackManager.get(this).getActiveTheme();
 *   if (pack != null) {
 *       ThemePackUi.applyChrome(this, pack);                        // status/nav bar
 *       imageView.setImageDrawable(ThemePackUi.icon(this, "ic_ast_theme", R.drawable.ic_ast_theme));
 *       textView.setTypeface(ThemePackUi.font(this, "default", null));
 *       ThemePackUi.applyLottie(lottieView, "splash");
 *       int keyword = pack.editorColor("keyword", 0xFF000000);
 *   }
 */
public final class ThemePackUi {

    private static final String TAG = "ThemePack";

    private static final HashMap<String, Typeface> FONT_CACHE = new HashMap<String, Typeface>();

    private ThemePackUi() {
    }

    private static ThemePack active(Context c) {
        try {
            return ThemePackManager.get(c).getActiveTheme();
        } catch (Throwable t) {
            return null;
        }
    }

    // ------------------------------------------------------------------
    // Colours
    // ------------------------------------------------------------------

    /** Status bar / navigation bar ko pack ke colours se rang deta hai (agar pack me hain). */
    public static void applyChrome(Activity a, ThemePack pack) {
        if (a == null || pack == null) return;
        try {
            int status = pack.color("status_bar", pack.color("primary_dark", 0));
            int nav = pack.color("navigation_bar", pack.color("primary_dark", status));
            if (a.getWindow() != null) {
                if (status != 0) a.getWindow().setStatusBarColor(status);
                if (nav != 0) a.getWindow().setNavigationBarColor(nav);
            }
        } catch (Throwable t) {
            Log.e(TAG, "applyChrome failed", t);
        }
    }

    // ------------------------------------------------------------------
    // Icons (PNG / WebP files from the pack)
    // ------------------------------------------------------------------

    /** Pack ka icon (key se) ya fallback drawable resource. */
    public static Drawable icon(Context c, String key, int fallbackRes) {
        try {
            ThemePack pack = active(c);
            if (pack != null) {
                File f = pack.iconFile(key);
                if (f != null) {
                    Drawable d = loadDrawable(c, f);
                    if (d != null) return d;
                }
            }
        } catch (Throwable t) {
            Log.e(TAG, "icon failed " + key, t);
        }
        try {
            if (fallbackRes != 0) return c.getResources().getDrawable(fallbackRes);
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** ImageView pe pack ka icon lagata hai; na mile to fallbackRes. */
    public static void applyIcon(ImageView iv, String key, int fallbackRes) {
        if (iv == null) return;
        try {
            Drawable d = icon(iv.getContext(), key, fallbackRes);
            if (d != null) iv.setImageDrawable(d);
        } catch (Throwable t) {
            Log.e(TAG, "applyIcon failed " + key, t);
        }
    }

    private static Drawable loadDrawable(Context c, File f) {
        try {
            return new BitmapDrawable(c.getResources(), BitmapFactory.decodeFile(f.getAbsolutePath()));
        } catch (Throwable t) {
            Log.e(TAG, "loadDrawable failed " + f, t);
            return null;
        }
    }

    // ------------------------------------------------------------------
    // Fonts
    // ------------------------------------------------------------------

    /** Pack ka typeface (key se), warna fallback. */
    public static Typeface font(Context c, String key, Typeface fallback) {
        try {
            ThemePack pack = active(c);
            if (pack != null) {
                File f = pack.fontFile(key);
                if (f != null) {
                    String path = f.getAbsolutePath();
                    Typeface cached = FONT_CACHE.get(path);
                    if (cached != null) return cached;
                    Typeface tf = Typeface.createFromFile(f);
                    if (tf != null) {
                        FONT_CACHE.put(path, tf);
                        return tf;
                    }
                }
            }
        } catch (Throwable t) {
            Log.e(TAG, "font failed " + key, t);
        }
        return fallback;
    }

    public static void applyFont(TextView tv, String key) {
        if (tv == null) return;
        try {
            Typeface tf = font(tv.getContext(), key, null);
            if (tf != null) tv.setTypeface(tf);
        } catch (Throwable t) {
            Log.e(TAG, "applyFont failed " + key, t);
        }
    }

    // ------------------------------------------------------------------
    // Lottie animations
    // ------------------------------------------------------------------

    /** Pack ke lottie json ko LottieAnimationView pe load karke chalata hai. */
    public static void applyLottie(final LottieAnimationView view, String key) {
        if (view == null) return;
        try {
            Context c = view.getContext();
            ThemePack pack = active(c);
            if (pack == null) return;
            File f = pack.lottieFile(key);
            if (f == null) return;
            String json = ThemePackFiles.readText(f);
            if (json == null || json.length() == 0) return;

            LottieCompositionFactory.fromJsonString(json, "tp_" + pack.id + "_" + key)
                    .addListener(new LottieListener<LottieComposition>() {
                        @Override
                        public void onResult(LottieComposition composition) {
                            try {
                                view.setComposition(composition);
                                view.setRepeatCount(0);
                                view.playAnimation();
                            } catch (Throwable t) {
                                Log.e(TAG, "applyLottie setComposition failed", t);
                            }
                        }
                    })
                    .addFailureListener(new LottieListener<Throwable>() {
                        @Override
                        public void onResult(Throwable result) {
                            Log.e(TAG, "applyLottie failed", result);
                        }
                    });
        } catch (Throwable t) {
            Log.e(TAG, "applyLottie failed", t);
        }
    }
}
