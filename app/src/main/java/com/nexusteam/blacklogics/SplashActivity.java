package com.nexusteam.blacklogics;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.view.animation.OvershootInterpolator;
import android.view.animation.PathInterpolator;
import android.widget.TextView;

import androidx.core.graphics.Insets;
import androidx.core.splashscreen.SplashScreen;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.RequestConfiguration;
import com.google.android.material.color.DynamicColors;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import com.nexusteam.blacklogics.lib.base.LocaleBaseActivity;
import com.nexusteam.internal.StringResourceManager;

import java.util.Arrays;
import java.util.List;

/** Material 3 splash: shape mark, brand, progress and footer. Java 7 safe. */
public class SplashActivity extends LocaleBaseActivity {

    private static final String PREFS = "app_prefs";
    private static final String KEY_SEEN_WELCOME = "seen_welcome";
    private static final String KEY_SKIP_WELCOME = "skip_welcome_next_time";

    /** Total time the splash stays up. */
    private static final long SPLASH_MS = 1800L;

    private static final boolean USE_DYNAMIC_COLORS = true;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean navigated;

    private View root;
    private View mark;
    private View shape;
    private View brand;
    private View baseTag;
    private LinearProgressIndicator progress;
    private View bottomSection;
    private TextView tvVersion;

    private ObjectAnimator spin;
    private ObjectAnimator fill;

    private final Runnable navigateRunnable = new Runnable() {
        @Override
        public void run() {
            navigate();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SplashScreen.installSplashScreen(this);
        if (USE_DYNAMIC_COLORS) com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
        super.onCreate(savedInstanceState);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat bars =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        bars.setAppearanceLightStatusBars(!night);
        bars.setAppearanceLightNavigationBars(!night);
        setContentView(R.layout.splash);

        MobileAds.initialize(this);
        List<String> testDeviceIds = Arrays.asList();
        MobileAds.setRequestConfiguration(new RequestConfiguration.Builder()
                .setTestDeviceIds(testDeviceIds).build());

        bindViews();
        applyInsets();
        applyVersion();

        startMotion();

        handler.postDelayed(navigateRunnable, SPLASH_MS);
    }

    // ------------------------------------------------------------------ setup

    private void bindViews() {
        root = findViewById(R.id.root);
        mark = findViewById(R.id.mark);
        shape = findViewById(R.id.shape);
        brand = findViewById(R.id.brand);
        baseTag = findViewById(R.id.baseTag);
        progress = (LinearProgressIndicator) findViewById(R.id.progress);
        bottomSection = findViewById(R.id.bottom_section);
        tvVersion = (TextView) findViewById(R.id.tv_version);
    }

    private void applyInsets() {
        if (this.root == null) return;
        ViewCompat.setOnApplyWindowInsetsListener(this.root, new OnApplyWindowInsetsListener() {
            @Override
            public WindowInsetsCompat onApplyWindowInsets(View v, WindowInsetsCompat insets) {
                Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                        | WindowInsetsCompat.Type.displayCutout());
                root.setPadding(sb.left, sb.top, sb.right, sb.bottom);
                return insets;
            }
        });
    }

    private void applyVersion() {
        if (this.tvVersion == null) return;
        try {
            String versionName = getPackageManager()
                    .getPackageInfo(getPackageName(), 0).versionName;
            this.tvVersion.setText(StringResourceManager.a().a((Context) this,
                    R.string.ui_blacklogics_v, versionName));
        } catch (Exception e) {
            this.tvVersion.setVisibility(View.GONE);
        }
    }

    // ------------------------------------------------------------------ motion

    private void startMotion() {
        mark.setAlpha(0f);
        mark.setScaleX(0.8f);
        mark.setScaleY(0.8f);
        mark.animate().alpha(1f).scaleX(1f).scaleY(1f)
                .setDuration(500)
                .setInterpolator(new PathInterpolator(0.05f, 0.7f, 0.1f, 1f))
                .start();
        dropHat();
        rise(brand, 100);
        rise(baseTag, 160);
        rise(bottomSection, 220);

        // Only the shape turns; the monogram stays upright.
        spin = ObjectAnimator.ofFloat(shape, View.ROTATION, 0f, 360f);
        spin.setDuration(12000);
        spin.setRepeatCount(ValueAnimator.INFINITE);
        spin.setInterpolator(new LinearInterpolator());
        spin.start();

        fill = ObjectAnimator.ofInt(progress, "progress", 0, 1000);
        fill.setDuration(SPLASH_MS);
        fill.setInterpolator(new PathInterpolator(0.2f, 0f, 0f, 1f));
        fill.start();
    }

    private void dropHat() {
        View hat = findViewById(R.id.santa_hat);
        if (hat == null) return;
        hat.setAlpha(0f);
        hat.setRotation(-40f);
        hat.setTranslationY(-48 * getResources().getDisplayMetrics().density);
        hat.animate().alpha(1f).rotation(-14f).translationY(0f)
                .setStartDelay(300)
                .setDuration(500)
                .setInterpolator(new OvershootInterpolator())
                .start();
    }

    private void rise(View view, long delay) {
        view.setAlpha(0f);
        view.setTranslationY(16 * getResources().getDisplayMetrics().density);
        view.animate().alpha(1f).translationY(0f)
                .setStartDelay(delay)
                .setDuration(400)
                .setInterpolator(new PathInterpolator(0.05f, 0.7f, 0.1f, 1f))
                .start();
    }

    // ------------------------------------------------------------------ routing

    private void navigate() {
        if (navigated || isFinishing()) return;
        navigated = true;

        SharedPreferences prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        boolean seenWelcome = prefs.getBoolean(KEY_SEEN_WELCOME, false);
        boolean skipNextTime = prefs.getBoolean(KEY_SKIP_WELCOME, false);

        Intent next;
        if (!seenWelcome || !skipNextTime) {
            next = new Intent(SplashActivity.this, WelcomeActivity.class);
        } else {
            next = new Intent(SplashActivity.this,
                    com.nexusteam.blacklogics.projects.MyProjectsActivity.class);
        }

        startActivity(next);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(navigateRunnable);
        if (spin != null) spin.cancel();
        if (fill != null) fill.cancel();
        super.onDestroy();
    }
}
