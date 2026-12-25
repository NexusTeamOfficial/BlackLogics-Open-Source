package com.nexusteam.sdk.project.aab;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.appbar.AppBarLayout;
import com.nexusteam.internal.StringResourceManager;
import android.content.Context;
import android.content.res.Configuration;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import com.google.android.material.color.DynamicColors;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.android.material.materialswitch.MaterialSwitch;
import com.nexusteam.blacklogics.R;
import com.nexusteam.blacklogics.lib.language.LanguageManager;
import com.nexusteam.sdk.util.Helper;

public class ManageAABActivity extends AppCompatActivity
        implements View.OnClickListener, CompoundButton.OnCheckedChangeListener {

    /** Set false to always use the static palette. */
    private static final boolean USE_DYNAMIC_COLORS = true;

    private View root;
    private AppBarLayout appBar;
    private MaterialToolbar toolbar;
    private View scroll;

    private AABHandler aabHandler;
    private MaterialSwitch sw_aab_enabled;
    private MaterialSwitch sw_generate_with_apk;
    private MaterialSwitch sw_sign_aab;

    protected void onCreate(Bundle savedInstanceState) {
        if (USE_DYNAMIC_COLORS) com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
        super.onCreate(savedInstanceState);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat bars =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        bars.setAppearanceLightStatusBars(!night);
        bars.setAppearanceLightNavigationBars(!night);

        setContentView(R.layout.manage_aab);

        root = findViewById(R.id.root);
        appBar = (AppBarLayout) findViewById(R.id.app_bar);
        toolbar = (MaterialToolbar) findViewById(R.id.toolbar);
        scroll = findViewById(R.id.vscroll2);
        applyInsets();


        initialize();
        initializeLogic();
    }

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LanguageManager.apply(newBase));
    }

    @Override
    public void applyOverrideConfiguration(Configuration overrideConfiguration) {
        if (overrideConfiguration != null) {
            int uiMode = overrideConfiguration.uiMode;
            overrideConfiguration.setTo(getBaseContext().getResources().getConfiguration());
            overrideConfiguration.uiMode = uiMode;
        }
        super.applyOverrideConfiguration(overrideConfiguration);
    }

    private void initialize() {
        sw_aab_enabled = (MaterialSwitch) findViewById(R.id.sw_aab_enabled);
        sw_generate_with_apk = (MaterialSwitch) findViewById(R.id.sw_generate_with_apk);
        sw_sign_aab = (MaterialSwitch) findViewById(R.id.sw_sign_aab);

        sw_aab_enabled.setOnCheckedChangeListener(this);
        sw_generate_with_apk.setOnCheckedChangeListener(this);
        sw_sign_aab.setOnCheckedChangeListener(this);

        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void initializeLogic() {
        toolbar.setTitle(StringResourceManager.a().a((Context) this, R.string.ui_app_bundle_aab_manager));

        String scId = getIntent().getStringExtra("sc_id");
        if (scId == null || scId.trim().isEmpty()) {
            finish();
            return;
        }

        aabHandler = new AABHandler(scId);

        sw_aab_enabled.setChecked(aabHandler.isAabEnabled());
        sw_generate_with_apk.setChecked(aabHandler.isGenerateWithApk());
        sw_sign_aab.setChecked(aabHandler.isSignAab());

        updateDependentSwitches();
    }

    private void updateDependentSwitches() {
        boolean masterOn = sw_aab_enabled.isChecked();
        sw_generate_with_apk.setEnabled(masterOn);
        sw_sign_aab.setEnabled(masterOn);
    }

    @Override
    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
        int id = buttonView.getId();

        if (id == R.id.sw_aab_enabled) {
            aabHandler.setAabEnabled(isChecked);
            updateDependentSwitches();
        } else if (id == R.id.sw_generate_with_apk) {
            aabHandler.setGenerateWithApk(isChecked);
        } else if (id == R.id.sw_sign_aab) {
            aabHandler.setSignAab(isChecked);
        }
    }

    // ------------------------------------------------------------------
    // Edge-to-edge insets (same plumbing as AppCompatManager / MaterialManager)
    // ------------------------------------------------------------------

    private void applyInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(root, new OnApplyWindowInsetsListener() {
            @NonNull
            @Override
            public WindowInsetsCompat onApplyWindowInsets(@NonNull View v,
                                                          @NonNull WindowInsetsCompat insets) {
                Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                        | WindowInsetsCompat.Type.displayCutout());
                // status bar space goes to the app bar (so it lifts/tints like the other M3 screens)
                appBar.setPadding(sb.left, sb.top, sb.right, 0);
                scroll.setPadding(sb.left, 0, sb.right, dp(24) + sb.bottom);
                return insets;
            }
        });
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onClick(View v) {
        // back is handled by the MaterialToolbar navigation icon
    }
}