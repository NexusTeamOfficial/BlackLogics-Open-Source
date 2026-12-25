package com.nexusteam.blacklogics.themepack;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.android.material.color.MaterialColors;
import com.nexusteam.blacklogics.R;

/**
 * Active theme ke exact colours, text aur images screens pe lagata hai.
 * Theme na ho to layout ke normal Material colours hi rehte hain.
 * Ye Android 12 se neeche bhi chalta hai (dynamic colours wahan nahi chalte).
 */
public final class FestivalSkin {

    private static final String TAG = "FestivalSkin";

    /** Settings -> "Festival theme" toggle. Default ON = naya deep skin (JSON flags se control). */
    private static final String PREFS = "theme_pack_prefs";
    private static final String KEY_ENABLED = "festival_skin";

    private FestivalSkin() {
    }

    /** Festival skin (flat background / card strokes / banner / particles) on hai ya nahi. */
    public static boolean enabled(Context c) {
        try {
            return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .getBoolean(KEY_ENABLED, true);
        } catch (Throwable t) {
            return false;
        }
    }

    public static void setEnabled(Context c, boolean on) {
        try {
            c.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .edit().putBoolean(KEY_ENABLED, on).apply();
        } catch (Throwable t) {
            Log.e(TAG, "setEnabled failed", t);
        }
    }

    /**
     * Skin off hai to null -> neeche ke saare helpers Material ke normal colours pe gir jaate hain
     * (matlab app bilkul pehle jaisa dikhta hai, koi flat background / card stroke nahi).
     */
    public static ThemePack pack(Context c) {
        try {
            if (!enabled(c)) return null;
            return ThemePackManager.get(c).getActiveTheme();
        } catch (Throwable t) {
            return null;
        }
    }

    public static boolean night(Context c) {
        return (c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    /** Theme ka colour "key", warna Material attribute ka colour. */
    public static int color(Context c, String key, int attr) {
        int fallback = MaterialColors.getColor(c, attr, 0xFF808080);
        ThemePack p = pack(c);
        return p == null ? fallback : p.color(key, night(c), fallback);
    }

    public static int primary(Context c) {
        return color(c, "primary", androidx.appcompat.R.attr.colorPrimary);
    }

    public static int secondary(Context c) {
        return color(c, "secondary", com.google.android.material.R.attr.colorSecondary);
    }

    /** Project cards: stroke_1 / stroke_2 alternate. */
    public static int stroke(Context c, int position) {
        return color(c, position % 2 == 0 ? "stroke_1" : "stroke_2",
                com.google.android.material.R.attr.colorOutlineVariant);
    }

    public static int badge(Context c, int position) {
        return color(c, position % 2 == 0 ? "stroke_1" : "stroke_2",
                com.google.android.material.R.attr.colorSecondaryContainer);
    }

    public static int badgeText(Context c) {
        ThemePack p = pack(c);
        if (p != null && p.hasColor("stroke_1")) {
            return p.color("on_primary", night(c), 0xFFFFFFFF);
        }
        return MaterialColors.getColor(c,
                com.google.android.material.R.attr.colorOnSecondaryContainer, 0xFF000000);
    }

    /** "builtin:name" = APK ka drawable, warna theme ki downloaded file. Na ho to null. */
    public static Drawable image(Context c, String key) {
        try {
            ThemePack p = pack(c);
            if (p == null) return null;
            String ref = p.iconRef(key);
            if (ref.startsWith("builtin:")) {
                int id = c.getResources().getIdentifier(ref.substring(8), "drawable",
                        c.getPackageName());
                return id == 0 ? null : androidx.core.content.ContextCompat.getDrawable(c, id);
            }
            return ref.length() == 0 ? null : ThemePackUi.icon(c, key, 0);
        } catch (Throwable t) {
            Log.e(TAG, "image failed " + key, t);
            return null;
        }
    }

    public static void applySplash(Activity a) {
        try {
            ThemePack p = pack(a);
            if (p == null) return;
            View root = a.findViewById(R.id.root);
            if (root != null) {
                root.setBackgroundColor(color(a, "background",
                        com.google.android.material.R.attr.colorSurface));
            }
            ImageView shape = (ImageView) a.findViewById(R.id.shape);
            if (shape != null) shape.setColorFilter(primary(a));
            text(a, R.id.brand, primary(a));

            TextView greeting = (TextView) a.findViewById(R.id.splash_greeting);
            if (greeting != null && p.string("greeting").length() > 0) {
                greeting.setText(p.string("greeting"));
                greeting.setTextColor(secondary(a));
                greeting.setVisibility(View.VISIBLE);
            }
            ImageView hat = (ImageView) a.findViewById(R.id.santa_hat);
            if (hat != null) {
                Drawable d = image(a, "splash_hat");
                if (d != null) hat.setImageDrawable(d);
                hat.setVisibility(d != null ? View.VISIBLE : View.GONE);
            }
            com.google.android.material.progressindicator.LinearProgressIndicator bar =
                    (com.google.android.material.progressindicator.LinearProgressIndicator)
                            a.findViewById(R.id.progress);
            if (bar != null) {
                bar.setIndicatorColor(primary(a));
                bar.setTrackColor(color(a, "track",
                        com.google.android.material.R.attr.colorSurfaceVariant));
            }
        } catch (Throwable t) {
            Log.e(TAG, "applySplash failed", t);
        }
    }

    public static void applyHome(Activity a) {
        try {
            ThemePack p = pack(a);
            if (p == null) return;
            int bg = color(a, "background", com.google.android.material.R.attr.colorSurface);
            View coordinator = a.findViewById(R.id._coordinator);
            if (coordinator != null) coordinator.setBackgroundColor(bg);
            View appBar = a.findViewById(R.id.app_bar);
            if (appBar != null) appBar.setBackgroundColor(bg);

            com.google.android.material.appbar.MaterialToolbar bar =
                    (com.google.android.material.appbar.MaterialToolbar)
                            a.findViewById(R.id.baseTopLayout);
            if (bar != null) bar.setNavigationIconTint(primary(a));

            com.google.android.material.textfield.TextInputLayout search =
                    (com.google.android.material.textfield.TextInputLayout)
                            a.findViewById(R.id.search_layout);
            if (search != null) {
                search.setBoxStrokeColor(primary(a));
                search.setStartIconTintList(ColorStateList.valueOf(secondary(a)));
            }
            text(a, R.id.project_count, secondary(a));
            ImageView empty = (ImageView) a.findViewById(R.id.empty_icon);
            if (empty != null) empty.setColorFilter(secondary(a));

            com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton fab =
                    (com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton)
                            a.findViewById(R.id._fab);
            if (fab != null && p.hasColor("primary")) {
                ColorStateList on = ColorStateList.valueOf(color(a, "on_primary",
                        com.google.android.material.R.attr.colorOnPrimary));
                fab.setBackgroundTintList(ColorStateList.valueOf(primary(a)));
                fab.setTextColor(on);
                fab.setIconTint(on);
            }
            picture(a, R.id.baseTop, "home_logo");
            // festival_banner layout me optional hai (restored UI me nahi hai) -> naam se
            // dhoondhte hain, id na mile to chup-chaap skip.
            pictureByName(a, "festival_banner", "home_banner");
        } catch (Throwable t) {
            Log.e(TAG, "applyHome failed", t);
        }
    }

    private static void text(Activity a, int id, int color) {
        TextView tv = (TextView) a.findViewById(id);
        if (tv != null) tv.setTextColor(color);
    }

    private static void pictureByName(Activity a, String idName, String key) {
        try {
            int id = a.getResources().getIdentifier(idName, "id", a.getPackageName());
            if (id != 0) picture(a, id, key);
        } catch (Throwable ignored) {
        }
    }

    private static void picture(Activity a, int id, String key) {
        ImageView iv = (ImageView) a.findViewById(id);
        Drawable d = image(a, key);
        if (iv == null || d == null) return;
        iv.setImageDrawable(d);
        iv.setVisibility(View.VISIBLE);
    }
}
