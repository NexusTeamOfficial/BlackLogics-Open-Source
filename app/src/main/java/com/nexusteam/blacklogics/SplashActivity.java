package com.nexusteam.blacklogics;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;

import androidx.core.graphics.Insets;
import androidx.core.splashscreen.SplashScreen;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.airbnb.lottie.LottieAnimationView;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.RequestConfiguration;
import com.google.android.material.color.DynamicColors;

import com.nexusteam.blacklogics.lib.base.LocaleBaseActivity;
import com.nexusteam.internal.StringResourceManager;

import java.util.Arrays;
import java.util.List;

/**
 * Splash.
 *
 * Kept: system splash hand-off, the Lottie wordmark (the only motion), the app icon, app tag,
 * the "pray god" line, version line, and the seen_welcome / skip_welcome_next_time routing.
 * Removed: the icon frame + pulse ring, the icon spring, the tag and bottom-block animations,
 * the zero-size FrameLayout that hid the icon, the two spacer views, the single-child wrapper
 * around the Lottie view, the duplicate root nesting, the unused fields and the broken
 * "colorFilter" ObjectAnimator.
 * Java 7 compatible — no lambdas.
 */
public class SplashActivity extends LocaleBaseActivity {

    private static final String PREFS = "app_prefs";
    private static final String KEY_SEEN_WELCOME = "seen_welcome";
    private static final String KEY_SKIP_WELCOME = "skip_welcome_next_time";

    /** Total time the splash stays up. Change this one number to taste. */
    private static final long SPLASH_MS = 2200L;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean navigated;

    private static final boolean USE_DYNAMIC_COLORS = true;

    private TextView baseGodTag;
    private TextView tvVersion;
    private LottieAnimationView boot;

    private final Runnable navigateRunnable = new Runnable() {
        @Override
        public void run() {
            navigate();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SplashScreen.installSplashScreen(this);
        if (USE_DYNAMIC_COLORS) DynamicColors.applyToActivityIfAvailable(this);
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

        baseGodTag = findViewById(R.id.baseGodTag);
        tvVersion = findViewById(R.id.tv_version);
        boot = findViewById(R.id.boot);

        final View root = findViewById(R.id.root);
        ViewCompat.setOnApplyWindowInsetsListener(root, new OnApplyWindowInsetsListener() {
            @Override
            public WindowInsetsCompat onApplyWindowInsets(View v, WindowInsetsCompat insets) {
                Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                        | WindowInsetsCompat.Type.displayCutout());
                root.setPadding(sb.left, sb.top, sb.right, sb.bottom);
                return insets;
            }
        });

        baseGodTag.setText(getString(R.string.pray_god));

        try {
            String versionName = getPackageManager()
                    .getPackageInfo(getPackageName(), 0).versionName;
            tvVersion.setText(StringResourceManager.a().a((Context) this,
                    R.string.ui_blacklogics_v, versionName));
        } catch (Exception e) {
            tvVersion.setVisibility(View.GONE);
        }

        if (boot != null) {
            com.nexusteam.blacklogics.util.NexusLottieHelper.apply(boot);
        }

        handler.postDelayed(navigateRunnable, SPLASH_MS);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(navigateRunnable);
        super.onDestroy();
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
            next = new Intent(SplashActivity.this, com.nexusteam.blacklogics.projects.MyProjectsActivity.class);
        }
        startActivity(next);
        finish();
    }
}
