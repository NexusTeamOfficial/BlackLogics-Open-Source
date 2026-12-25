package com.nexusteam.blacklogics.events;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.airbnb.lottie.LottieAnimationView;
import com.airbnb.lottie.LottieComposition;
import com.airbnb.lottie.LottieCompositionFactory;
import com.airbnb.lottie.LottieListener;

import java.io.File;

/**
 * Live event ko UI pe lagane ke helpers.
 *
 * Splash:
 *   EventRenderer.applySplash(this, (TextView) findViewById(R.id.splash_greeting),
 *                                   findViewById(R.id.santa_hat));
 *
 * Dialog (kisi bhi activity me, frequency cap ke saath):
 *   EventRenderer.showDialogIfAny(this);
 */
public final class EventRenderer {

    private static final String TAG = "LiveEvents";

    private EventRenderer() {
    }

    // ------------------------------------------------------------------
    // Splash greeting (jaise "🎄 Merry Christmas 🎄" — par JSON se, hardcoded nahi)
    // ------------------------------------------------------------------

    /**
     * Splash ka greeting TextView active event se bharta hai. Koi event active nahi hai
     * to greeting (aur optional santa hat) chhup jaate hain — kuch hardcoded nahi.
     */
    public static LiveEvent applySplash(Activity a, TextView greeting, View hat) {
        if (a == null) return null;
        LiveEvent e = null;
        try {
            e = EventEngine.get(a).pickAny("splash");
        } catch (Throwable t) {
            Log.e(TAG, "applySplash pick failed", t);
        }
        try {
            if (greeting != null) {
                if (e == null) {
                    // Koi live event nahi -> theme JSON ka "strings.greeting" dikhao
                    // (flags.splash_greeting false ho to chhupa do).
                    String g = com.nexusteam.blacklogics.themepack.Skin.text(a, "greeting");
                    boolean allow = com.nexusteam.blacklogics.themepack.Skin
                            .flag(a, "splash_greeting", true);
                    if (allow && g != null && g.length() > 0) {
                        greeting.setText(g);
                        int col = com.nexusteam.blacklogics.themepack.Skin.color(a, "secondary", 0);
                        if (col != 0) greeting.setTextColor(col);
                        greeting.setVisibility(View.VISIBLE);
                    } else {
                        greeting.setVisibility(View.GONE);
                    }
                } else {
                    String text = e.greeting.length() > 0 ? e.greeting : e.title;
                    greeting.setText(text);
                    if (e.accent != 0) greeting.setTextColor(e.accent);
                    greeting.setVisibility(View.VISIBLE);
                }
            }
            if (hat != null) {
                hat.setVisibility(e != null && e.festive ? View.VISIBLE : View.GONE);
            }
        } catch (Throwable t) {
            Log.e(TAG, "applySplash failed", t);
        }
        return e;
    }

    /** Splash ka greeting text (agar khud ka TextView banana ho). */
    public static String greetingText(Context c) {
        try {
            LiveEvent e = EventEngine.get(c).pickAny("splash");
            if (e == null) {
                return com.nexusteam.blacklogics.themepack.Skin.text(c, "greeting");
            }
            return e.greeting.length() > 0 ? e.greeting : e.title;
        } catch (Throwable t) {
            return "";
        }
    }

    // ------------------------------------------------------------------
    // Dialog
    // ------------------------------------------------------------------

    /** "dialog" placement wala active event — ek baar (frequency cap) dikhata hai. */
    public static boolean showDialogIfAny(final Activity a) {
        if (a == null || a.isFinishing()) return false;
        try {
            final EventEngine eng = EventEngine.get(a);
            final LiveEvent e = eng.pick("dialog");
            if (e == null) return false;

            com.google.android.material.dialog.MaterialAlertDialogBuilder b =
                    new com.google.android.material.dialog.MaterialAlertDialogBuilder(a);
            if (e.title.length() > 0) b.setTitle(e.title);
            String msg = e.subtitle.length() > 0 ? e.subtitle : e.body;
            if (msg.length() > 0) b.setMessage(msg);
            if (e.actionType.length() > 0 && e.actionValue.length() > 0) {
                b.setPositiveButton("Open", new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface d, int w) {
                        handleAction(a, e);
                    }
                });
                b.setNegativeButton("Later", null);
            } else {
                b.setPositiveButton("OK", null);
            }
            b.show();
            eng.markShown(e);
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "showDialogIfAny failed", t);
            return false;
        }
    }

    // ------------------------------------------------------------------
    // Action
    // ------------------------------------------------------------------

    /** Event ka action chalao: url kholo / theme active karo. */
    public static void handleAction(Activity a, LiveEvent e) {
        if (a == null || e == null) return;
        try {
            if ("url".equals(e.actionType) && e.actionValue.length() > 0) {
                a.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(e.actionValue)));
            } else if ("theme".equals(e.actionType) && e.actionValue.length() > 0) {
                com.nexusteam.blacklogics.themepack.ThemePackManager.get(a)
                        .setActiveTheme(e.actionValue);
            }
        } catch (Throwable t) {
            Log.e(TAG, "handleAction failed", t);
        }
    }

    // ------------------------------------------------------------------
    // Assets (image / lottie)
    // ------------------------------------------------------------------

    /** Event ki image (background download + cache) — ImageView pe lagata hai. */
    public static void applyImage(final Activity a, final LiveEvent e, final ImageView iv) {
        if (a == null || e == null || iv == null || e.imageUrl.length() == 0) return;
        final Handler h = new Handler(Looper.getMainLooper());
        new Thread(new Runnable() {
            @Override
            public void run() {
                final File f = EventEngine.get(a).assetFile(e.imageUrl);
                if (f == null) return;
                h.post(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            Drawable d = new BitmapDrawable(a.getResources(),
                                    BitmapFactory.decodeFile(f.getAbsolutePath()));
                            iv.setImageDrawable(d);
                            iv.setVisibility(View.VISIBLE);
                        } catch (Throwable t) {
                            Log.e(TAG, "applyImage failed", t);
                        }
                    }
                });
            }
        }, "event-asset").start();
    }

    /** Event ki lottie (background download + cache) — LottieAnimationView pe. */
    public static void applyLottie(final Activity a, final LiveEvent e,
                                   final LottieAnimationView view) {
        if (a == null || e == null || view == null || e.lottieUrl.length() == 0) return;
        final Handler h = new Handler(Looper.getMainLooper());
        new Thread(new Runnable() {
            @Override
            public void run() {
                File f = EventEngine.get(a).assetFile(e.lottieUrl);
                if (f == null) return;
                String json = null;
                try {
                    java.io.FileInputStream in = new java.io.FileInputStream(f);
                    java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = in.read(buf)) != -1) bos.write(buf, 0, n);
                    in.close();
                    json = new String(bos.toByteArray(), "UTF-8");
                } catch (Throwable t) {
                    Log.e(TAG, "read lottie failed", t);
                }
                if (json == null || json.length() == 0) return;
                LottieCompositionFactory.fromJsonString(json, "evt_" + e.id)
                        .addListener(new LottieListener<LottieComposition>() {
                            @Override
                            public void onResult(LottieComposition composition) {
                                try {
                                    view.setComposition(composition);
                                    view.playAnimation();
                                } catch (Throwable t) {
                                    Log.e(TAG, "lottie set failed", t);
                                }
                            }
                        })
                        .addFailureListener(new LottieListener<Throwable>() {
                            @Override
                            public void onResult(Throwable result) {
                                Log.e(TAG, "lottie failed", result);
                            }
                        });
            }
        }, "event-lottie").start();
    }
}
