package com.nexusteam.sdk.project.proguard;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.appbar.AppBarLayout;
import com.nexusteam.internal.StringResourceManager;
import android.content.Context;

import androidx.annotation.NonNull;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import com.google.android.material.color.DynamicColors;
import com.nexusteam.blacklogics.lib.language.LanguageManager;
import android.content.res.Configuration;

import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.android.material.materialswitch.MaterialSwitch;
import com.nexusteam.blacklogics.R;
import com.nexusteam.sdk.library.locallibrary.ManageLocalLibrary;
import com.nexusteam.sdk.util.Helper;

import java.util.ArrayList;
import java.util.HashMap;

public class ManageProguardActivity
    extends AppCompatActivity implements View.OnClickListener, CompoundButton.OnCheckedChangeListener {

    /** Set false to always use the static palette. */
    private static final boolean USE_DYNAMIC_COLORS = true;

    private View root;
    private AppBarLayout appBar;
    private MaterialToolbar toolbar;
    private View scroll;

    private ProguardHandler pg;
    private MaterialSwitch sw_pg_enabled;
    private MaterialSwitch sw_pg_debug;

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.ln_pg_rules) {
            new ProguardRulesDialog(ManageProguardActivity.this, pg).show();
        } else if (id == R.id.ln_pg_fm) {
            fmDialog();
        }
    }

    private void fmDialog() {
        ManageLocalLibrary mll = new ManageLocalLibrary(getIntent().getStringExtra("sc_id"));

        final String[] libraries = new String[mll.list.size()];
        final boolean[] enabledLibraries = new boolean[mll.list.size()];

        for (int i = 0; i < mll.list.size(); i++) {
            HashMap<String, Object> current = mll.list.get(i);

            Object name = current.get("name");
            if (name instanceof String) {
                libraries[i] = (String) name;
                enabledLibraries[i] = pg.libIsProguardFMEnabled(libraries[i]);
            } else {
                libraries[i] = "(broken library configuration)";
                enabledLibraries[i] = false;
            }
        }

        MaterialAlertDialogBuilder bld = new MaterialAlertDialogBuilder(this);
        bld.setTitle(StringResourceManager.a().a((Context) this, R.string.ui_select_local_libraries));
        bld.setMultiChoiceItems(
            libraries, enabledLibraries, new DialogInterface.OnMultiChoiceClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which, boolean isChecked) {
                    enabledLibraries[which] = isChecked;
                }
            });
        bld.setPositiveButton(R.string.common_word_save, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                ArrayList<String> finalList = new ArrayList<>();

                for (int i = 0; i < libraries.length; i++) {
                    if (enabledLibraries[i]) {
                        finalList.add(libraries[i]);
                    }
                }

                pg.setProguardFMLibs(finalList);
                dialog.dismiss();
            }
        });
        bld.setNegativeButton(R.string.common_word_cancel, null);
        bld.create().show();
    }

    @Override
    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
        int id = buttonView.getId();
        if (id == R.id.sw_pg_enabled) {
            pg.setProguardEnabled(isChecked);
        } else if (id == R.id.sw_pg_debug) {
            pg.setDebugEnabled(isChecked);
        }
    }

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

        setContentView(R.layout.manage_proguard);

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
        sw_pg_enabled = findViewById(R.id.sw_pg_enabled);
        sw_pg_debug = findViewById(R.id.sw_pg_debug);

        LinearLayout ln_pg_rules = findViewById(R.id.ln_pg_rules);
        LinearLayout ln_pg_fm = findViewById(R.id.ln_pg_fm);

        sw_pg_enabled.setOnCheckedChangeListener(this);
        sw_pg_debug.setOnCheckedChangeListener(this);

        ln_pg_rules.setOnClickListener(this);
        ln_pg_fm.setOnClickListener(this);
    }

    private void initializeLogic() {
        _initToolbar();
        pg = new ProguardHandler(getIntent().getStringExtra("sc_id"));
        sw_pg_enabled.setChecked(pg.isProguardEnabled());
        sw_pg_debug.setChecked(pg.isDebugFilesEnabled());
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

    private void _initToolbar() {
        toolbar.setTitle(StringResourceManager.a().a((Context) this, R.string.ui_proguard_manager));
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
}