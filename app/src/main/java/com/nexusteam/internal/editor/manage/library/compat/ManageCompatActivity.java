package com.nexusteam.internal.editor.manage.library.compat;

import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.color.DynamicColors;

//import com.google.firebase.auth.FirebaseAuthProvider;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ProjectLibraryBean;
import com.nexusteam.internal.kd;
import com.nexusteam.internal.ki;
import com.nexusteam.internal.kq;
import com.nexusteam.internal.lib.base.BaseAppCompatActivity;

/**
 * AppCompat + Design library toggle screen.
 *
 * Rules:
 *   - If user tries to DISABLE AppCompat while Firebase is enabled →
 *     show warning dialog and revert switch to ON.
 *   - If user tries to DISABLE AppCompat (no Firebase) → show confirmation
 *     dialog before applying.
 *
 * Readable rewrite. Java 7, AndroidX.
 */
public class ManageCompatActivity extends BaseAppCompatActivity
        implements View.OnClickListener {

    /** Set false to always use the static palette. */
    private static final boolean USE_DYNAMIC_COLORS = true;

    private View root;
    private AppBarLayout appBar;
    private View content;

    private Toolbar toolbar;
    private LinearLayout enableRow;
    private Switch enableSwitch;

    private ProjectLibraryBean compatLibrary;
    private ProjectLibraryBean firebaseLibrary;

    // ------------------------------------------------------------------
    // Lifecycle
    // ------------------------------------------------------------------

    @Override
    public void onCreate(Bundle savedInstanceState) {
        if (USE_DYNAMIC_COLORS) com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
        super.onCreate(savedInstanceState);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat bars =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        bars.setAppearanceLightStatusBars(!night);
        bars.setAppearanceLightNavigationBars(!night);

        setContentView(R.layout.manage_library_manage_compat);

        root = findViewById(R.id.root);
        appBar = (AppBarLayout) findViewById(R.id.app_bar);
        content = findViewById(R.id.content);
        applyInsets();

        // Toolbar
        toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        findViewById(R.id.layout_main_logo).setVisibility(View.GONE);
        getSupportActionBar().setTitle(
                kq.a().a(getApplicationContext(),
                        R.string.design_library_title_appcompat_and_design));
        getSupportActionBar().setHomeButtonEnabled(true);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (ki.a()) return;
                ManageCompatActivity.this.onBackPressed();
            }
        });

        // Library beans from intent
        compatLibrary = (ProjectLibraryBean) getIntent().getParcelableExtra("compat");
        firebaseLibrary = (ProjectLibraryBean) getIntent().getParcelableExtra("firebase");

        // Enable toggle
        enableRow = (LinearLayout) findViewById(R.id.layout_switch);
        enableRow.setOnClickListener(this);
        enableSwitch = (Switch) findViewById(R.id.lib_switch);

        // Static text
        ((TextView) findViewById(R.id.tv_desc))
                .setText(kq.a().a(getApplicationContext(),
                        R.string.design_library_appcompat_description));

        ((TextView) findViewById(R.id.tv_enable))
                .setText(kq.a().a(getApplicationContext(),
                        R.string.design_library_settings_title_enabled));

        ((TextView) findViewById(R.id.tv_warning))
                .setText(kq.a().a(getApplicationContext(),
                        R.string.design_library_message_slow_down_compilation_time));

        // Sync switch with bean state
        syncSwitchFromBean();
    }

    @Override
    protected void onPostCreate(@Nullable Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    private void syncSwitchFromBean() {
        enableSwitch.setChecked(ProjectLibraryBean.LIB_USE_Y.equals(compatLibrary.useYn));
    }

    // ------------------------------------------------------------------
    // Click handling
    // ------------------------------------------------------------------

    @Override
    public void onClick(View view) {
        if (view.getId() != R.id.layout_switch) {
            return;
        }

        // Toggle switch first
        enableSwitch.setChecked(!enableSwitch.isChecked());

        // Case 1: Trying to DISABLE while Firebase is ON → block
        if (!enableSwitch.isChecked()
                && ProjectLibraryBean.LIB_USE_Y.equals(firebaseLibrary.useYn)) {
            showFirebaseConflictDialog();
            enableSwitch.setChecked(true);   // revert
            return;
        }

        // Case 2: Trying to DISABLE (no firebase conflict) → confirm
        if (ProjectLibraryBean.LIB_USE_Y.equals(compatLibrary.useYn)
                && !enableSwitch.isChecked()) {
            showDisableConfirmationDialog();
        }
    }

    // ------------------------------------------------------------------
    // Dialog: Firebase conflict
    // ------------------------------------------------------------------

    private void showFirebaseConflictDialog() {
        final kd dialog = new kd(this);
        dialog.a(R.drawable.chrome_96);
        dialog.b(kq.a().a(getApplicationContext(),
                R.string.design_library_appcompat_need_firebase_disable));
        dialog.a(kq.a().a(getApplicationContext(), R.string.common_word_ok),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        dialog.dismiss();
                    }
                });
        dialog.show();
    }

    // ------------------------------------------------------------------
    // Dialog: Confirm disable
    // ------------------------------------------------------------------

    private void showDisableConfirmationDialog() {
        final kd dialog = new kd(this);
        dialog.a(kq.a().a(getApplicationContext(), R.string.common_word_warning));
        dialog.a(R.drawable.delete_96);
        dialog.b(kq.a().a(getApplicationContext(),
                R.string.design_library_message_confirm_uncheck_appcompat_and_design));
        dialog.setCancelable(false);

        dialog.a(kq.a().a(getApplicationContext(), R.string.common_word_delete),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        // User confirmed — keep switch OFF
                        enableSwitch.setChecked(false);
                        dialog.dismiss();
                    }
                });

        dialog.b(kq.a().a(getApplicationContext(), R.string.common_word_cancel),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        // User cancelled — revert switch to ON
                        enableSwitch.setChecked(true);
                        dialog.dismiss();
                    }
                });
        dialog.show();
    }

    // ------------------------------------------------------------------
    // Result
    // ------------------------------------------------------------------

    @Override
    public void onBackPressed() {
        Intent result = new Intent();
        compatLibrary.useYn = enableSwitch.isChecked()
                ? ProjectLibraryBean.LIB_USE_Y
                : ProjectLibraryBean.LIB_USE_N;
        result.putExtra("compat", compatLibrary);
        setResult(RESULT_OK, result);
        super.onBackPressed();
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
                appBar.setPadding(sb.left, sb.top, sb.right, 0);
                content.setPadding(dp(16) + sb.left, dp(8), dp(16) + sb.right, dp(96) + sb.bottom);
                return insets;
            }
        });
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}