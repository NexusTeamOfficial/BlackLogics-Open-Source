package com.nexusteam.blacklogics.ui;

import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.color.DynamicColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.nexusteam.blacklogics.R;
import com.nexusteam.blacklogics.manager.ProjectSettingsManager;

/**
 * Full-screen replacement for {@code ProjectSettingsBuilder}.
 *
 * <p>Every view comes from XML now — the old class built a ScrollView, three TextInputLayouts,
 * three checkboxes and a button row by hand. The values still go through
 * {@link ProjectSettingsManager#save(android.content.Context)}, so the generated project is
 * unchanged.</p>
 *
 * <p>It also exposes the six flags the manager already stored but the dialog never showed:
 * encrypt, obfuscate, logging, compress, backup and auto save.</p>
 */
public class ProjectSettingsActivity extends AppCompatActivity {

    /** Set false to always use the static palette. */
    private static final boolean USE_DYNAMIC_COLORS = true;

    public static final String EXTRA_SC_ID = "sc_id";

    private String scId;
    private ProjectSettingsManager settings;

    // loaded values, used for the dirty check
    private int startMinSdk, startTargetSdk;
    private String startAppClass;
    private boolean startViewBinding, startDeprecated, startMaterial;
    private boolean startEncrypt, startObfuscate, startLogging, startCompress, startBackup, startAutosave;

    private View root;
    private AppBarLayout appBar;
    private View vscroll;
    private ExtendedFloatingActionButton fab;

    private TextInputLayout tiMinSdk, tiTargetSdk;
    private TextInputEditText edMinSdk, edTargetSdk, edAppClass;
    private MaterialSwitch swViewBinding, swDeprecated, swMaterial;
    private MaterialSwitch swEncrypt, swObfuscate, swLogging, swCompress, swBackup, swAutosave;

    @Override
    protected void onCreate(Bundle bundle) {
        if (USE_DYNAMIC_COLORS) com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
        super.onCreate(bundle);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat bars =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        bars.setAppearanceLightStatusBars(!night);
        bars.setAppearanceLightNavigationBars(!night);

        setContentView(R.layout.project_settings_m3);
        setupShell();

        this.scId = getIntent() != null ? getIntent().getStringExtra(EXTRA_SC_ID) : null;
        if (this.scId == null) this.scId = "";
        TextView subtitle = (TextView) findViewById(R.id.subtitle);
        if (subtitle != null) subtitle.setText(this.scId);

        this.settings = new ProjectSettingsManager(this.scId);
        try {
            this.settings.load(this);
        } catch (Throwable ignored) {
        }

        bindInputs();
        bindToggles();
        bindAdvanced();
        snapshot();
        updateSaveState();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                confirmDiscard();
            }
        });
    }

    // ------------------------------------------------------------------ shell

    private void setupShell() {
        this.root = findViewById(R.id.root);
        this.appBar = (AppBarLayout) findViewById(R.id.app_bar);
        this.vscroll = findViewById(R.id.vscroll);
        this.fab = (ExtendedFloatingActionButton) findViewById(R.id.fab_save);
        applyInsets();

        MaterialToolbar toolbar = (MaterialToolbar) findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setNavigationOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    confirmDiscard();
                }
            });
        }

        if (this.fab != null) {
            this.fab.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    save();
                }
            });
        }
    }

    private void applyInsets() {
        if (this.root == null || this.appBar == null || this.vscroll == null) return;
        ViewCompat.setOnApplyWindowInsetsListener(this.root, new OnApplyWindowInsetsListener() {
            @NonNull
            @Override
            public WindowInsetsCompat onApplyWindowInsets(@NonNull View v,
                                                          @NonNull WindowInsetsCompat insets) {
                Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                        | WindowInsetsCompat.Type.displayCutout());
                appBar.setPadding(sb.left, sb.top, sb.right, 0);
                vscroll.setPadding(0, 0, 0, sb.bottom);
                if (fab != null) {
                    androidx.coordinatorlayout.widget.CoordinatorLayout.LayoutParams lp =
                            (androidx.coordinatorlayout.widget.CoordinatorLayout.LayoutParams)
                                    fab.getLayoutParams();
                    lp.bottomMargin = dp(16) + sb.bottom;
                    lp.rightMargin = dp(16) + sb.right;
                    fab.setLayoutParams(lp);
                }
                return insets;
            }
        });
    }

    // ------------------------------------------------------------------ rows

    private void bindInputs() {
        View minRow = findViewById(R.id.row_min_sdk);
        if (minRow != null) {
            this.tiMinSdk = (TextInputLayout) minRow.findViewById(R.id.ti);
            if (this.tiMinSdk != null) this.tiMinSdk.setHint(getString(R.string.pst_min_sdk));
            this.edMinSdk = (TextInputEditText) minRow.findViewById(R.id.ed);
            if (this.edMinSdk != null) {
                this.edMinSdk.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
                this.edMinSdk.setText(String.valueOf(this.settings.getMinSdk()));
                this.edMinSdk.addTextChangedListener(new SimpleWatcher() {
                    @Override
                    public void afterTextChanged(android.text.Editable s) {
                        if (tiMinSdk != null) tiMinSdk.setError(null);
                        updateSaveState();
                    }
                });
            }
        }

        View targetRow = findViewById(R.id.row_target_sdk);
        if (targetRow != null) {
            this.tiTargetSdk = (TextInputLayout) targetRow.findViewById(R.id.ti);
            if (this.tiTargetSdk != null) this.tiTargetSdk.setHint(getString(R.string.pst_target_sdk));
            this.edTargetSdk = (TextInputEditText) targetRow.findViewById(R.id.ed);
            if (this.edTargetSdk != null) {
                this.edTargetSdk.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
                this.edTargetSdk.setText(String.valueOf(this.settings.getTargetSdk()));
                this.edTargetSdk.addTextChangedListener(new SimpleWatcher() {
                    @Override
                    public void afterTextChanged(android.text.Editable s) {
                        if (tiTargetSdk != null) tiTargetSdk.setError(null);
                        updateSaveState();
                    }
                });
            }
        }

        View classRow = findViewById(R.id.row_app_class);
        if (classRow != null) {
            TextInputLayout ti = (TextInputLayout) classRow.findViewById(R.id.ti);
            if (ti != null) ti.setHint(getString(R.string.pst_app_class));
            this.edAppClass = (TextInputEditText) classRow.findViewById(R.id.ed);
            if (this.edAppClass != null) {
                this.edAppClass.setInputType(android.text.InputType.TYPE_CLASS_TEXT);
                this.edAppClass.setText(this.settings.getApplicationClassName());
                this.edAppClass.addTextChangedListener(new SimpleWatcher() {
                    @Override
                    public void afterTextChanged(android.text.Editable s) {
                        updateSaveState();
                    }
                });
            }
        }
    }

    private void bindToggles() {
        View vb = findViewById(R.id.row_view_binding);
        if (vb != null) {
            setToggle(vb, R.drawable.ic_pst_code, getString(R.string.pst_view_binding), null);
            this.swViewBinding = (MaterialSwitch) vb.findViewById(R.id.switch_view);
            if (this.swViewBinding != null) {
                this.swViewBinding.setChecked(this.settings.isViewBinding());
                this.swViewBinding.setOnCheckedChangeListener(new Watcher());
            }
        }

        View dep = findViewById(R.id.row_deprecated);
        if (dep != null) {
            setToggle(dep, R.drawable.ic_pst_advanced, getString(R.string.pst_remove_deprecated), null);
            this.swDeprecated = (MaterialSwitch) dep.findViewById(R.id.switch_view);
            if (this.swDeprecated != null) {
                this.swDeprecated.setChecked(this.settings.isRemoveDeprecated());
                this.swDeprecated.setOnCheckedChangeListener(new Watcher());
            }
        }

        View mat = findViewById(R.id.row_material);
        if (mat != null) {
            setToggle(mat, R.drawable.ic_pst_settings, getString(R.string.pst_material), null);
            this.swMaterial = (MaterialSwitch) mat.findViewById(R.id.switch_view);
            if (this.swMaterial != null) {
                this.swMaterial.setChecked(this.settings.isMaterialComponents());
                this.swMaterial.setOnCheckedChangeListener(new Watcher());
            }
        }
    }

    private void bindAdvanced() {
        View enc = findViewById(R.id.row_encrypt);
        if (enc != null) {
            setToggle(enc, R.drawable.ic_pst_advanced, getString(R.string.pst_encrypt), null);
            this.swEncrypt = (MaterialSwitch) enc.findViewById(R.id.switch_view);
            if (this.swEncrypt != null) {
                this.swEncrypt.setChecked(this.settings.isResourceEncrypt());
                this.swEncrypt.setOnCheckedChangeListener(new Watcher());
            }
        }

        View obf = findViewById(R.id.row_obfuscate);
        if (obf != null) {
            setToggle(obf, R.drawable.ic_pst_code, getString(R.string.pst_obfuscate), null);
            this.swObfuscate = (MaterialSwitch) obf.findViewById(R.id.switch_view);
            if (this.swObfuscate != null) {
                this.swObfuscate.setChecked(this.settings.isObfuscateCode());
                this.swObfuscate.setOnCheckedChangeListener(new Watcher());
            }
        }

        View log = findViewById(R.id.row_logging);
        if (log != null) {
            setToggle(log, R.drawable.ic_pst_sdk, getString(R.string.pst_logging), null);
            this.swLogging = (MaterialSwitch) log.findViewById(R.id.switch_view);
            if (this.swLogging != null) {
                this.swLogging.setChecked(this.settings.isEnableLogging());
                this.swLogging.setOnCheckedChangeListener(new Watcher());
            }
        }

        View cmp = findViewById(R.id.row_compress);
        if (cmp != null) {
            setToggle(cmp, R.drawable.ic_pst_advanced, getString(R.string.pst_compress), null);
            this.swCompress = (MaterialSwitch) cmp.findViewById(R.id.switch_view);
            if (this.swCompress != null) {
                this.swCompress.setChecked(this.settings.isCompressResources());
                this.swCompress.setOnCheckedChangeListener(new Watcher());
            }
        }

        View bak = findViewById(R.id.row_backup);
        if (bak != null) {
            setToggle(bak, R.drawable.ic_pst_save, getString(R.string.pst_backup), null);
            this.swBackup = (MaterialSwitch) bak.findViewById(R.id.switch_view);
            if (this.swBackup != null) {
                this.swBackup.setChecked(this.settings.isBackupEnabled());
                this.swBackup.setOnCheckedChangeListener(new Watcher());
            }
        }

        View auto = findViewById(R.id.row_autosave);
        if (auto != null) {
            setToggle(auto, R.drawable.ic_pst_save, getString(R.string.pst_autosave), null);
            this.swAutosave = (MaterialSwitch) auto.findViewById(R.id.switch_view);
            if (this.swAutosave != null) {
                this.swAutosave.setChecked(this.settings.isAutoSave());
                this.swAutosave.setOnCheckedChangeListener(new Watcher());
            }
        }

        View header = findViewById(R.id.advanced_header);
        if (header != null) {
            header.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    toggleAdvanced();
                }
            });
        }
    }

    private void toggleAdvanced() {
        View body = findViewById(R.id.advanced_body);
        ImageView chevron = (ImageView) findViewById(R.id.advanced_chevron);
        if (body == null) return;
        boolean open = body.getVisibility() != View.VISIBLE;
        body.setVisibility(open ? View.VISIBLE : View.GONE);
        if (chevron != null) {
            chevron.animate().rotation(open ? 180f : 0f).setDuration(180).start();
        }
    }

    private void setToggle(View row, int icon, String title, String desc) {
        ImageView iconView = (ImageView) row.findViewById(R.id.icon);
        if (iconView != null) iconView.setImageResource(icon);

        TextView titleView = (TextView) row.findViewById(R.id.title);
        if (titleView != null) titleView.setText(title);

        TextView descView = (TextView) row.findViewById(R.id.desc);
        if (descView != null) {
            if (desc == null || desc.isEmpty()) {
                descView.setVisibility(View.GONE);
            } else {
                descView.setText(desc);
                descView.setVisibility(View.VISIBLE);
            }
        }
    }

    // ------------------------------------------------------------------ state

    private void snapshot() {
        this.startMinSdk = this.settings.getMinSdk();
        this.startTargetSdk = this.settings.getTargetSdk();
        this.startAppClass = this.settings.getApplicationClassName();
        this.startViewBinding = this.settings.isViewBinding();
        this.startDeprecated = this.settings.isRemoveDeprecated();
        this.startMaterial = this.settings.isMaterialComponents();
        this.startEncrypt = this.settings.isResourceEncrypt();
        this.startObfuscate = this.settings.isObfuscateCode();
        this.startLogging = this.settings.isEnableLogging();
        this.startCompress = this.settings.isCompressResources();
        this.startBackup = this.settings.isBackupEnabled();
        this.startAutosave = this.settings.isAutoSave();
    }

    private boolean isDirty() {
        return parseInt(this.edMinSdk, this.startMinSdk) != this.startMinSdk
                || parseInt(this.edTargetSdk, this.startTargetSdk) != this.startTargetSdk
                || !text(this.edAppClass, this.startAppClass).equals(this.startAppClass)
                || checked(this.swViewBinding, this.startViewBinding) != this.startViewBinding
                || checked(this.swDeprecated, this.startDeprecated) != this.startDeprecated
                || checked(this.swMaterial, this.startMaterial) != this.startMaterial
                || checked(this.swEncrypt, this.startEncrypt) != this.startEncrypt
                || checked(this.swObfuscate, this.startObfuscate) != this.startObfuscate
                || checked(this.swLogging, this.startLogging) != this.startLogging
                || checked(this.swCompress, this.startCompress) != this.startCompress
                || checked(this.swBackup, this.startBackup) != this.startBackup
                || checked(this.swAutosave, this.startAutosave) != this.startAutosave;
    }

    private void updateSaveState() {
        if (this.fab == null) return;
        boolean dirty = isDirty();
        this.fab.setEnabled(dirty);
        this.fab.setAlpha(dirty ? 1f : 0.6f);
    }

    private void confirmDiscard() {
        if (!isDirty()) {
            setResult(RESULT_CANCELED);
            finish();
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.pst_unsaved_title)
                .setMessage(R.string.pst_unsaved_msg)
                .setNegativeButton(R.string.pst_keep, null)
                .setPositiveButton(R.string.pst_discard,
                        new android.content.DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(android.content.DialogInterface d, int w) {
                                setResult(RESULT_CANCELED);
                                finish();
                            }
                        })
                .show();
    }

    // ------------------------------------------------------------------ save

    private void save() {
        String minStr = text(this.edMinSdk, "");
        String targetStr = text(this.edTargetSdk, "");

        boolean bad = false;
        if (minStr.isEmpty()) {
            if (this.tiMinSdk != null) this.tiMinSdk.setError(getString(R.string.pst_err_empty));
            bad = true;
        }
        if (targetStr.isEmpty()) {
            if (this.tiTargetSdk != null) this.tiTargetSdk.setError(getString(R.string.pst_err_empty));
            bad = true;
        }
        if (bad) {
            snack(getString(R.string.pst_err_empty));
            return;
        }

        int minSdk, targetSdk;
        try {
            minSdk = Integer.parseInt(minStr);
            targetSdk = Integer.parseInt(targetStr);
        } catch (NumberFormatException e) {
            snack(getString(R.string.pst_err_number));
            return;
        }

        try {
            this.settings
                    .setMinSdk(minSdk)
                    .setTargetSdk(targetSdk)
                    .setApplicationClassName(text(this.edAppClass, ""))
                    .setViewBinding(checked(this.swViewBinding, false))
                    .setRemoveDeprecated(checked(this.swDeprecated, false))
                    .setMaterialComponents(checked(this.swMaterial, false))
                    .setResourceEncrypt(checked(this.swEncrypt, false))
                    .setObfuscateCode(checked(this.swObfuscate, false))
                    .setEnableLogging(checked(this.swLogging, false))
                    .setCompressResources(checked(this.swCompress, false))
                    .setBackupEnabled(checked(this.swBackup, false))
                    .setAutoSave(checked(this.swAutosave, false))
                    .save(this);
        } catch (Throwable ignored) {
        }

        snack(getString(R.string.pst_saved));
        setResult(RESULT_OK);
        finish();
    }

    // ------------------------------------------------------------------ helpers

    private String text(TextInputEditText ed, String fallback) {
        if (ed == null || ed.getText() == null) return fallback;
        return ed.getText().toString().trim();
    }

    private int parseInt(TextInputEditText ed, int fallback) {
        try {
            return Integer.parseInt(text(ed, ""));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private boolean checked(MaterialSwitch sw, boolean fallback) {
        return sw == null ? fallback : sw.isChecked();
    }

    private void snack(String message) {
        if (this.root != null) Snackbar.make(this.root, message, Snackbar.LENGTH_SHORT).show();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    /** Fires updateSaveState() on every toggle. */
    private class Watcher implements android.widget.CompoundButton.OnCheckedChangeListener {
        @Override
        public void onCheckedChanged(android.widget.CompoundButton button, boolean isChecked) {
            updateSaveState();
        }
    }

    /** TextWatcher with the first two methods already stubbed. */
    abstract static class SimpleWatcher implements android.text.TextWatcher {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
        }
    }
}
