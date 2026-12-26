package com.nexusteam.blacklogics.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.ImageView;
import android.widget.CompoundButton;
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
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.color.DynamicColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.nexusteam.blacklogics.R;
import com.nexusteam.blacklogics.bean.BuildSettingsConfig;
import com.nexusteam.blacklogics.model.BuildSettings;

/**
 * Full-screen replacement for {@code BuildSettingsDialog}, with the extra settings the dialog
 * never exposed.
 *
 * <p>Storage is unchanged: {@link BuildSettings#loadConfig()} on open and
 * {@link BuildSettings#saveConfig(BuildSettingsConfig)} on save, so the build pipeline keeps
 * reading exactly the same file.</p>
 */
public class BuildSettingsActivity extends AppCompatActivity {

    /** Set false to always use the static palette. */
    private static final boolean USE_DYNAMIC_COLORS = true;

    public static final String EXTRA_SC_ID = "sc_id";

    private static final String[] DEXERS = {"Dx", "D8", "R8"};
    private static final String[] JAVA_VERSIONS = {"1.7", "1.8", "10", "16"};

    private String scId;
    private BuildSettings settings;
    private BuildSettingsConfig config;

    private View root;
    private AppBarLayout appBar;
    private View vscroll;
    private ExtendedFloatingActionButton fab;
    private ChipGroup chips;

    private TextInputEditText edJar;
    private TextInputEditText edClasspath;
    private TextInputLayout tiJar;
    private TextInputLayout tiClasspath;
    private MaterialButtonToggleGroup grpDexer;
    private MaterialButtonToggleGroup grpJava;
    private MaterialSwitch swWarn;
    private MaterialSwitch swHttp;
    private MaterialSwitch swLogcat;
    private MaterialSwitch swIncremental;
    private MaterialSwitch swBackground;
    private MaterialSwitch swSelective;
    private TextView tvScheduleDesc;
    private long scheduledAt = 0L;

    private boolean advancedOpen = false;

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

        setContentView(R.layout.build_settings_m3);
        setupShell();

        this.scId = getIntent() != null ? getIntent().getStringExtra(EXTRA_SC_ID) : null;
        if (this.scId == null) this.scId = "";
        this.settings = new BuildSettings(this.scId);
        this.config = this.settings.loadConfig();
        this.scheduledAt = com.nexusteam.blacklogics.compiler.BuildScheduler.scheduledAt(this);

        bindInputs();
        bindChoices();
        bindToggles();
        bindAdvanced();
        showConfigPath();
        refreshSummary();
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
        this.chips = (ChipGroup) findViewById(R.id.summary_chips);
        applyInsets();

        MaterialToolbar toolbar = (MaterialToolbar) findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setNavigationOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    confirmDiscard();
                }
            });
            toolbar.setOnMenuItemClickListener(new MaterialToolbar.OnMenuItemClickListener() {
                @Override
                public boolean onMenuItemClick(android.view.MenuItem item) {
                    int id = item.getItemId();
                    if (id == R.id.action_reset) {
                        resetToDefaults();
                        return true;
                    }
                    if (id == R.id.action_copy) {
                        copyConfigPath();
                        return true;
                    }
                    return false;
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
        View jarRow = findViewById(R.id.row_jar);
        if (jarRow != null) {
            this.tiJar = (TextInputLayout) jarRow.findViewById(R.id.ti);
            if (this.tiJar != null) this.tiJar.setHint(getString(R.string.bs_jar));
            this.edJar = (TextInputEditText) jarRow.findViewById(R.id.ed);
            if (this.edJar != null) {
                this.edJar.setInputType(EditorInfo.TYPE_CLASS_TEXT);
                this.edJar.setText(this.config.getAndroidJarPath());
                this.edJar.addTextChangedListener(new SimpleWatcher() {
                    @Override
                    public void afterTextChanged(android.text.Editable s) {
                        clearError(tiJar);
                        updateSaveState();
                    }
                });
            }
        }

        View cpRow = findViewById(R.id.row_classpath);
        if (cpRow != null) {
            this.tiClasspath = (TextInputLayout) cpRow.findViewById(R.id.ti);
            if (this.tiClasspath != null) {
                this.tiClasspath.setHint(getString(R.string.bs_classpath));
                this.tiClasspath.setStartIconDrawable(R.drawable.ic_bs_copy);
            }
            this.edClasspath = (TextInputEditText) cpRow.findViewById(R.id.ed);
            if (this.edClasspath != null) {
                this.edClasspath.setInputType(EditorInfo.TYPE_CLASS_TEXT);
                this.edClasspath.setText(this.config.getClasspath());
                this.edClasspath.addTextChangedListener(new SimpleWatcher() {
                    @Override
                    public void afterTextChanged(android.text.Editable s) {
                        clearError(tiClasspath);
                        updateSaveState();
                    }
                });
            }
        }
    }

    private void bindChoices() {
        View dexerRow = findViewById(R.id.row_dexer);
        if (dexerRow != null) {
            TextView label = (TextView) dexerRow.findViewById(R.id.label);
            if (label != null) label.setText(R.string.bs_dexer);
            this.grpDexer = (MaterialButtonToggleGroup) dexerRow.findViewById(R.id.group);
            fillGroup(this.grpDexer, DEXERS, this.config.getDexer(),
                    BuildSettings.SETTING_DEXER_DX, true);
        }

        View javaRow = findViewById(R.id.row_java);
        if (javaRow != null) {
            TextView label = (TextView) javaRow.findViewById(R.id.label);
            if (label != null) label.setText(R.string.bs_java);
            this.grpJava = (MaterialButtonToggleGroup) javaRow.findViewById(R.id.group);
            fillGroup(this.grpJava, JAVA_VERSIONS, this.config.getJavaVersion(),
                    BuildSettings.SETTING_JAVA_VERSION_1_7, false);
        }
    }

    private void fillGroup(MaterialButtonToggleGroup group, String[] values,
                           String current, String fallback, final boolean isDexer) {
        if (group == null) return;
        group.removeAllViews();
        String active = (current == null || current.isEmpty()) ? fallback : current;

        for (int i = 0; i < values.length; i++) {
            final String value = values[i];
            MaterialButton button = new MaterialButton(this, null,
                    com.google.android.material.R.attr.materialButtonOutlinedStyle);
            button.setId(View.generateViewId());
            button.setText(value);
            button.setAllCaps(false);
            button.setSingleLine(true);
            button.setTag(value);
            button.setLayoutParams(new LinearLayout.LayoutParams(0, dp(44), 1f));
            group.addView(button);

            if (value.equals(active)) button.setChecked(true);

            button.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    warnFor(value, isDexer);
                    refreshSummary();
                    updateSaveState();
                }
            });
        }
    }

    private void warnFor(String value, boolean isDexer) {
        if (!isDexer) {
            if (BuildSettings.SETTING_JAVA_VERSION_1_8.equals(value)) {
                snack(getString(R.string.bs_warn_d8));
            }
            return;
        }
        if (Build.VERSION.SDK_INT < 26
                && (BuildSettings.SETTING_DEXER_D8.equals(value)
                || BuildSettings.SETTING_DEXER_R8.equals(value))) {
            snack(getString(R.string.bs_warn_sdk));
        }
    }

    private void bindToggles() {
        View warnRow = findViewById(R.id.row_warn);
        if (warnRow != null) {
            setToggle(warnRow, R.drawable.ic_bs_warn, getString(R.string.bs_warn), null);
            this.swWarn = (MaterialSwitch) warnRow.findViewById(R.id.switch_view);
            if (this.swWarn != null) {
                this.swWarn.setChecked(this.config.isNoWarnings());
                this.swWarn.setOnCheckedChangeListener(
                        new CompoundButton.OnCheckedChangeListener() {
                            @Override
                            public void onCheckedChanged(CompoundButton button, boolean checked) {
                                refreshSummary();
                                updateSaveState();
                            }
                        });
            }
        }

        View httpRow = findViewById(R.id.row_http);
        if (httpRow != null) {
            setToggle(httpRow, R.drawable.ic_bs_http, getString(R.string.bs_http), null);
            this.swHttp = (MaterialSwitch) httpRow.findViewById(R.id.switch_view);
            if (this.swHttp != null) {
                this.swHttp.setChecked(this.config.isNoHttpLegacy());
                this.swHttp.setOnCheckedChangeListener(
                        new CompoundButton.OnCheckedChangeListener() {
                            @Override
                            public void onCheckedChanged(CompoundButton button, boolean checked) {
                                if (checked) snack(getString(R.string.bs_warn_http));
                                refreshSummary();
                                updateSaveState();
                            }
                        });
            }
        }

        View logcatRow = findViewById(R.id.row_logcat);
        if (logcatRow != null) {
            setToggle(logcatRow, R.drawable.ic_bs_logcat, getString(R.string.bs_logcat),
                    getString(R.string.bs_logcat_desc));
            this.swLogcat = (MaterialSwitch) logcatRow.findViewById(R.id.switch_view);
            if (this.swLogcat != null) {
                this.swLogcat.setChecked(this.config.isEnableLogcat());
                this.swLogcat.setOnCheckedChangeListener(
                        new CompoundButton.OnCheckedChangeListener() {
                            @Override
                            public void onCheckedChanged(CompoundButton button, boolean checked) {
                                refreshSummary();
                                updateSaveState();
                            }
                        });
            }
        }
    }

    private void bindAdvanced() {
        View incRow = findViewById(R.id.row_incremental);
        if (incRow != null) {
            setToggle(incRow, R.drawable.ic_bs_incremental,
                    getString(R.string.bs_incremental),
                    getString(R.string.bs_incremental_desc));
            this.swIncremental = (MaterialSwitch) incRow.findViewById(R.id.switch_view);
            if (this.swIncremental != null) {
                this.swIncremental.setChecked(this.config.isIncrementalBuildActive());
                this.swIncremental.setOnCheckedChangeListener(
                        new CompoundButton.OnCheckedChangeListener() {
                            @Override
                            public void onCheckedChanged(CompoundButton button, boolean checked) {
                                updateSaveState();
                            }
                        });
            }
        }

        // ---- Background build ----
        View bgRow = findViewById(R.id.row_background_build);
        if (bgRow != null) {
            setToggle(bgRow, R.drawable.ic_bs_build,
                    com.nexusteam.internal.StringResourceManager.a().a(BuildSettingsActivity.this, R.string.bg_toggle_title),
                    com.nexusteam.internal.StringResourceManager.a().a(BuildSettingsActivity.this, R.string.bg_toggle_desc));
            this.swBackground = (MaterialSwitch) bgRow.findViewById(R.id.switch_view);
            if (this.swBackground != null) {
                this.swBackground.setChecked(this.config.isBackgroundBuildActive());
                this.swBackground.setOnCheckedChangeListener(
                        new CompoundButton.OnCheckedChangeListener() {
                            @Override
                            public void onCheckedChanged(CompoundButton button, boolean checked) {
                                updateSaveState();
                            }
                        });
            }
        }

        // ---- Compile only selected files ----
        View selRow = findViewById(R.id.row_selective);
        if (selRow != null) {
            setToggle(selRow, R.drawable.ic_bs_incremental,
                    getString(R.string.bg_sel_title),
                    selectiveDesc());
            this.swSelective = (MaterialSwitch) selRow.findViewById(R.id.switch_view);
            if (this.swSelective != null) {
                this.swSelective.setChecked(this.config.isSelectiveCompileActive());
                this.swSelective.setOnCheckedChangeListener(
                        new CompoundButton.OnCheckedChangeListener() {
                            @Override
                            public void onCheckedChanged(CompoundButton button, boolean checked) {
                                if (checked && !syncingSelective) openSelectFiles();
                                updateSaveState();
                            }
                        });
            }
        }

        // ---- Schedule build ----
        View schRow = findViewById(R.id.row_schedule);
        if (schRow != null) {
            setToggle(schRow, R.drawable.ic_bs_advanced,
                    getString(R.string.bg_sched_title),
                    scheduleDesc());
            View sw = schRow.findViewById(R.id.switch_view);
            if (sw != null) sw.setVisibility(View.GONE);
            TextView desc = (TextView) schRow.findViewById(R.id.desc);
            this.tvScheduleDesc = desc;
            schRow.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    pickScheduleTime();
                }
            });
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

    private String selectiveDesc() {
        int n = 0;
        try {
            String raw = this.config == null ? "" : this.config.getSelectedFiles();
            if (raw != null && raw.trim().length() > 0) {
                n = raw.split("\n").length;
            }
        } catch (Throwable ignored) {
        }
        return n > 0 ? getString(R.string.bg_sel_desc_n, n)
                : getString(R.string.bg_sel_desc);
    }

    private String scheduleDesc() {
        if (this.scheduledAt <= 0L) return getString(R.string.bg_sched_desc);
        try {
            java.text.SimpleDateFormat f = new java.text.SimpleDateFormat("dd MMM, HH:mm",
                    java.util.Locale.getDefault());
            return getString(R.string.bg_sched_at, f.format(new java.util.Date(this.scheduledAt)));
        } catch (Throwable t) {
            return getString(R.string.bg_sched_done);
        }
    }

    private boolean syncingSelective;

    @Override
    protected void onResume() {
        super.onResume();
        if (this.settings == null || this.config == null) return;
        BuildSettingsConfig fresh = this.settings.loadConfig();
        this.config.setSelectedFiles(fresh.getSelectedFiles());
        this.config.setSelectiveCompileActive(fresh.isSelectiveCompileActive());
        if (this.swSelective != null) {
            syncingSelective = true;
            this.swSelective.setChecked(fresh.isSelectiveCompileActive());
            syncingSelective = false;
        }
        View row = findViewById(R.id.row_selective);
        TextView desc = row == null ? null : (TextView) row.findViewById(R.id.desc);
        if (desc != null) desc.setText(selectiveDesc());
        updateSaveState();
    }

    private void openSelectFiles() {
        try {
            android.content.Intent i = new android.content.Intent(this,
                    SelectCompileFilesActivity.class);
            i.putExtra(SelectCompileFilesActivity.EXTRA_SC_ID, this.scId);
            startActivity(i);
        } catch (Throwable t) {
            snack(getString(R.string.bg_sel_open_fail));
        }
    }

    private void pickScheduleTime() {
        try {
            // Android 13+: notification permission
            if (android.os.Build.VERSION.SDK_INT >= 33 && checkSelfPermission(
                    "android.permission.POST_NOTIFICATIONS")
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 91);
                return;
            }
            // Android 12+: exact alarm ke bina scheduled service start nahi hoti
            if (android.os.Build.VERSION.SDK_INT >= 31) {
                Object am = getSystemService(ALARM_SERVICE);
                Boolean ok = (Boolean) android.app.AlarmManager.class
                        .getMethod("canScheduleExactAlarms").invoke(am);
                if (!ok) {
                    snack(com.nexusteam.internal.StringResourceManager.a().a(BuildSettingsActivity.this, R.string.bg_allow_alarm));
                    startActivity(new android.content.Intent(
                            "android.settings.REQUEST_SCHEDULE_EXACT_ALARM",
                            android.net.Uri.parse("package:" + getPackageName())));
                    return;
                }
            }
            java.util.Calendar now = java.util.Calendar.getInstance();
            android.app.TimePickerDialog dlg = new android.app.TimePickerDialog(this,
                    new android.app.TimePickerDialog.OnTimeSetListener() {
                        @Override
                        public void onTimeSet(android.widget.TimePicker view, int hour, int minute) {
                            java.util.Calendar c = java.util.Calendar.getInstance();
                            c.set(java.util.Calendar.HOUR_OF_DAY, hour);
                            c.set(java.util.Calendar.MINUTE, minute);
                            c.set(java.util.Calendar.SECOND, 0);
                            c.set(java.util.Calendar.MILLISECOND, 0);
                            if (c.getTimeInMillis() <= System.currentTimeMillis()) {
                                c.add(java.util.Calendar.DAY_OF_MONTH, 1);
                            }
                            scheduledAt = c.getTimeInMillis();
                            boolean ok = com.nexusteam.blacklogics.compiler.BuildScheduler
                                    .schedule(BuildSettingsActivity.this, scId, scheduledAt);
                            if (tvScheduleDesc != null) tvScheduleDesc.setText(scheduleDesc());
                            snack(com.nexusteam.internal.StringResourceManager.a().a(BuildSettingsActivity.this,
                                    ok ? R.string.bg_scheduled : R.string.bg_schedule_failed));
                        }
                    }, now.get(java.util.Calendar.HOUR_OF_DAY),
                    now.get(java.util.Calendar.MINUTE), true);
            dlg.show();
        } catch (Throwable t) {
            snack("Could not open the time picker");
        }
    }

    private void toggleAdvanced() {
        this.advancedOpen = !this.advancedOpen;
        View body = findViewById(R.id.advanced_body);
        ImageView chevron = (ImageView) findViewById(R.id.advanced_chevron);
        if (body != null) body.setVisibility(this.advancedOpen ? View.VISIBLE : View.GONE);
        if (chevron != null) {
            chevron.animate().rotation(this.advancedOpen ? 180f : 0f).setDuration(180).start();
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

    // ------------------------------------------------------------------ summary chips

    private void refreshSummary() {
        if (this.chips == null) return;
        this.chips.removeAllViews();

        addChip("Dexer: " + currentDexer());
        addChip("Java " + currentJava());
        if (isLogcat()) addChip("Logcat");
        if (isIncremental()) addChip(getString(R.string.bs_incremental));
    }

    private void addChip(String text) {
        Chip chip = new Chip(this);
        chip.setText(text);
        chip.setClickable(false);
        chip.setCheckable(false);
        chip.setEnsureMinTouchTargetSize(false);
        chip.setChipBackgroundColor(android.content.res.ColorStateList.valueOf(
                com.google.android.material.color.MaterialColors.getColor(chip,
                        com.google.android.material.R.attr.colorSecondaryContainer)));
        chip.setTextColor(com.google.android.material.color.MaterialColors.getColor(chip,
                com.google.android.material.R.attr.colorOnSecondaryContainer));
        this.chips.addView(chip);
    }

    private String currentDexer() {
        String v = checkedValue(this.grpDexer, null);
        return v != null ? v : this.config.getDexer();
    }

    private String currentJava() {
        String v = checkedValue(this.grpJava, null);
        return v != null ? v : this.config.getJavaVersion();
    }

    private boolean isLogcat() {
        return this.swLogcat != null && this.swLogcat.isChecked();
    }

    private boolean isIncremental() {
        return this.swIncremental != null && this.swIncremental.isChecked();
    }

    // ------------------------------------------------------------------ features

    private void showConfigPath() {
        TextView note = (TextView) findViewById(R.id.path_note);
        if (note == null) return;
        try {
            String path = this.settings.getPath();
            if (path != null && !path.isEmpty()) {
                note.setText(path);
                note.setVisibility(View.VISIBLE);
            }
        } catch (Throwable ignored) {
        }
    }

    private void copyConfigPath() {
        try {
            String path = this.settings.getPath();
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null && path != null) {
                cm.setPrimaryClip(ClipData.newPlainText("build_config", path));
                snack(getString(R.string.bs_copied));
            }
        } catch (Throwable ignored) {
        }
    }

    /** Puts every field back to what {@code loadConfig()} returns when nothing is saved. */
    private void resetToDefaults() {
        final BuildSettingsConfig before = capture();

        // matches what loadConfig() returns when nothing has been saved yet
        BuildSettingsConfig defaults = new BuildSettingsConfig();
        defaults.setAndroidJarPath("");
        defaults.setClasspath("");
        defaults.setDexer(BuildSettings.SETTING_DEXER_DX);
        defaults.setJavaVersion(BuildSettings.SETTING_JAVA_VERSION_1_7);
        defaults.setNoWarnings(true);
        defaults.setNoHttpLegacy(false);
        defaults.setEnableLogcat(true);
        defaults.setIncrementalBuildActive(false);
        defaults.setBackgroundBuildActive(false);
        defaults.setSelectiveCompileActive(false);
        defaults.setSelectedFiles("");
        defaults.setScheduledBuildAt(0L);
        apply(defaults);
        refreshSummary();
        updateSaveState();
        Snackbar.make(this.root, getString(R.string.bs_reset_done), Snackbar.LENGTH_LONG)
                .setAction(getString(R.string.bs_undo), new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        apply(before);
                        refreshSummary();
                        updateSaveState();
                    }
                })
                .show();
    }

    // ------------------------------------------------------------------ state

    private BuildSettingsConfig capture() {
        BuildSettingsConfig next = new BuildSettingsConfig();
        next.setAndroidJarPath(this.edJar != null
                ? this.edJar.getText().toString().trim() : this.config.getAndroidJarPath());
        next.setClasspath(this.edClasspath != null
                ? this.edClasspath.getText().toString().trim() : this.config.getClasspath());
        next.setDexer(currentDexer());
        next.setJavaVersion(currentJava());
        next.setNoWarnings(this.swWarn != null && this.swWarn.isChecked());
        next.setNoHttpLegacy(this.swHttp != null && this.swHttp.isChecked());
        next.setEnableLogcat(isLogcat());
        next.setIncrementalBuildActive(isIncremental());
        next.setBackgroundBuildActive(this.swBackground != null && this.swBackground.isChecked());
        next.setSelectiveCompileActive(this.swSelective != null && this.swSelective.isChecked());
        // picker seedha file me save karta hai, isliye taaza value lo
        next.setSelectedFiles(this.settings.loadConfig().getSelectedFiles());
        next.setScheduledBuildAt(this.scheduledAt);
        return next;
    }

    /** Writes a config back into the widgets. */
    private void apply(BuildSettingsConfig c) {
        if (c == null) return;
        if (this.edJar != null) this.edJar.setText(c.getAndroidJarPath());
        if (this.edClasspath != null) this.edClasspath.setText(c.getClasspath());
        selectInGroup(this.grpDexer, c.getDexer());
        selectInGroup(this.grpJava, c.getJavaVersion());
        if (this.swWarn != null) this.swWarn.setChecked(c.isNoWarnings());
        if (this.swHttp != null) this.swHttp.setChecked(c.isNoHttpLegacy());
        if (this.swLogcat != null) this.swLogcat.setChecked(c.isEnableLogcat());
        if (this.swIncremental != null) this.swIncremental.setChecked(c.isIncrementalBuildActive());
        if (this.swBackground != null) this.swBackground.setChecked(c.isBackgroundBuildActive());
        if (this.swSelective != null) this.swSelective.setChecked(c.isSelectiveCompileActive());
        this.scheduledAt = c.getScheduledBuildAt();
        if (this.tvScheduleDesc != null) this.tvScheduleDesc.setText(scheduleDesc());
    }

    private void selectInGroup(MaterialButtonToggleGroup group, String value) {
        if (group == null || value == null) return;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (value.equals(String.valueOf(child.getTag()))) {
                group.check(child.getId());
                return;
            }
        }
    }

    private boolean isDirty() {
        BuildSettingsConfig now = capture();
        return !eq(now.getAndroidJarPath(), this.config.getAndroidJarPath())
                || !eq(now.getClasspath(), this.config.getClasspath())
                || !eq(now.getDexer(), this.config.getDexer())
                || !eq(now.getJavaVersion(), this.config.getJavaVersion())
                || now.isNoWarnings() != this.config.isNoWarnings()
                || now.isNoHttpLegacy() != this.config.isNoHttpLegacy()
                || now.isEnableLogcat() != this.config.isEnableLogcat()
                || now.isIncrementalBuildActive() != this.config.isIncrementalBuildActive()
                || now.isBackgroundBuildActive() != this.config.isBackgroundBuildActive()
                || now.isSelectiveCompileActive() != this.config.isSelectiveCompileActive()
                || now.getScheduledBuildAt() != this.config.getScheduledBuildAt();
    }

    private boolean eq(String a, String b) {
        return a == null ? b == null : a.equals(b);
    }

    private void updateSaveState() {
        if (this.fab == null) return;
        // bg on ho to Save hamesha enabled, taaki dobara build chala sakein
        boolean dirty = isDirty()
                || (this.swBackground != null && this.swBackground.isChecked());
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
                .setTitle(R.string.bs_unsaved_title)
                .setMessage(R.string.bs_unsaved_msg)
                .setNegativeButton(R.string.bs_keep, null)
                .setPositiveButton(R.string.bs_discard,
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

    private boolean askedNotification;

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] results) {
        super.onRequestPermissionsResult(code, perms, results);
        if (code == 92) save(); // allow ho ya deny, build phir bhi chalega
    }

    private void save() {
        String jarError = null;
        if (this.edJar != null) {
            String jar = this.edJar.getText().toString().trim();
            if (!jar.isEmpty() && !jar.toLowerCase().endsWith(".jar")) {
                jarError = getString(R.string.bs_err_jar);
            }
        }
        String cpError = null;
        if (this.edClasspath != null) {
            String cp = this.edClasspath.getText().toString().trim();
            if (cp.contains(":") && cp.endsWith(":")) {
                cpError = getString(R.string.bs_err_classpath);
            }
        }

        boolean bad = false;
        if (jarError != null && this.tiJar != null) {
            this.tiJar.setError(jarError);
            bad = true;
        }
        if (cpError != null && this.tiClasspath != null) {
            this.tiClasspath.setError(cpError);
            bad = true;
        }
        if (bad) {
            snack(jarError != null ? jarError : cpError);
            return;
        }

        BuildSettingsConfig next = capture();

        // Android 13+: build notification dikhane ke liye permission
        if (next.isBackgroundBuildActive() && !this.askedNotification
                && android.os.Build.VERSION.SDK_INT >= 33
                && checkSelfPermission("android.permission.POST_NOTIFICATIONS")
                != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            this.askedNotification = true;
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 92);
            return;
        }

        // Compiler in dono fields ko use karta hai, isliye galat path pehle hi batao.
        // Save rok nahi rahe: compiler invalid path pe bundled android.jar use kar leta hai.
        String warning = null;
        String jarPath = next.getAndroidJarPath();
        if (jarPath != null && !jarPath.trim().isEmpty() && !new java.io.File(jarPath.trim()).isFile()) {
            warning = "Android JAR path me file nahi mili - build bundled android.jar use karega";
        }
        int missingClasspath = 0;
        String classpath = next.getClasspath();
        if (classpath != null && !classpath.trim().isEmpty()) {
            for (String part : classpath.split("[:;\\n\\r]+")) {
                String value = part.trim();
                if (!value.isEmpty() && !new java.io.File(value).exists()) {
                    missingClasspath++;
                }
            }
        }
        if (missingClasspath > 0) {
            String cpWarning = missingClasspath + " classpath entr"
                    + (missingClasspath == 1 ? "y" : "ies")
                    + " nahi mili - woh compiler se skip ho jayengi";
            warning = warning == null ? cpWarning : warning + " " + cpWarning;
        }

        boolean saved = false;
        try {
            this.settings.saveConfig(next);
            this.config = this.settings.loadConfig();
            saved = true;
        } catch (Throwable ignored) {
        }

        // bg on + Save = build turant shuru, Run dabane ki zarurat nahi
        if (saved && next.isBackgroundBuildActive()) {
            com.nexusteam.blacklogics.compiler.BuildService.start(this, this.scId);
            android.widget.Toast.makeText(this,
                    warning != null ? warning : com.nexusteam.internal.StringResourceManager.a().a(BuildSettingsActivity.this, R.string.bg_started),
                    android.widget.Toast.LENGTH_LONG).show();
        } else {
            snack(warning != null ? warning : getString(R.string.bs_saved));
        }
        setResult(RESULT_OK);
        finish();
    }

    private String checkedValue(MaterialButtonToggleGroup group, String fallback) {
        if (group == null) return fallback;
        int id = group.getCheckedButtonId();
        if (id == View.NO_ID) return fallback;
        View button = group.findViewById(id);
        if (button == null || button.getTag() == null) return fallback;
        return button.getTag().toString();
    }

    // ------------------------------------------------------------------ helpers

    private void clearError(TextInputLayout ti) {
        if (ti != null) ti.setError(null);
    }

    private void snack(String message) {
        if (this.root != null) Snackbar.make(this.root, message, Snackbar.LENGTH_SHORT).show();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    /** TextWatcher with the three methods already stubbed. */
    abstract static class SimpleWatcher implements android.text.TextWatcher {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
        }
    }
}
