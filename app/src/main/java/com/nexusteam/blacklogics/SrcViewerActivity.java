package com.nexusteam.blacklogics;

import com.nexusteam.blacklogics.lib.language.LanguageManager;
import com.nexusteam.internal.StringResourceManager;

import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.airbnb.lottie.LottieAnimationView;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.RequestConfiguration;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.color.DynamicColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;

import com.nexusteam.blacklogics.development.Complex;
import com.nexusteam.blacklogics.generator.source.SourceCodeGenerator;
import com.nexusteam.internal.beans.SrcCodeBean;

import io.github.rosemoe.sora.event.EventReceiver;
import io.github.rosemoe.sora.event.SelectionChangeEvent;
import io.github.rosemoe.sora.event.Unsubscribe;
import io.github.rosemoe.sora.langs.java.JavaLanguage;
import io.github.rosemoe.sora.widget.CodeEditor;
import io.github.rosemoe.sora.widget.EditorSearcher;
import io.github.rosemoe.sora.widget.component.Magnifier;
import io.github.rosemoe.sora.widget.schemes.EditorColorScheme;
import io.github.rosemoe.sora.widget.schemes.SchemeDarcula;
import io.github.rosemoe.sora.widget.schemes.SchemeEclipse;
import io.github.rosemoe.sora.widget.schemes.SchemeGitHub;
import io.github.rosemoe.sora.widget.schemes.SchemeVS2019;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Generated source viewer.
 *
 * Layout follows the app's M3 grammar: toolbar with title + subtitle and icon actions only,
 * a filter-chip strip for switching files, the editor inside a rounded surface card,
 * a slim status line under it, and a centred empty state with a tonal action.
 * Icons are Material library resources (no new SVGs).
 * Java 7 compatible — no lambdas.
 */
public class SrcViewerActivity extends AppCompatActivity {

    private static final boolean USE_DYNAMIC_COLORS = true;

    private static final String PREF_FONT_SIZE = "font_size";
    private static final String PREF_WORD_WRAP = "word_wrap";
    private static final String PREF_THEME = "editor_theme";

    private static final int THEME_AUTO = 0;
    private static final int THEME_DARCULA = 1;
    private static final int THEME_ECLIPSE = 2;
    private static final int THEME_GITHUB = 3;
    private static final int THEME_VS2019 = 4;

    private static final int FONT_MIN = 10;
    private static final int FONT_MAX = 70;
    private static final int FONT_DEFAULT = 11;

    private CoordinatorLayout root;
    private AppBarLayout appBar;
    private MaterialToolbar toolbar;
    private View filesScroll;
    private ChipGroup filesGroup;
    private TextView status;
    private TextView tvLanguage;

    private View searchPanel;
    private TextInputEditText searchEdit;
    private TextView searchCount;

    private View emptyState;
    private MaterialButton btnRetry;

    private CodeEditor editor;

    public SharedPreferences logViewerPreferences;
    public Complex complex;
    private SourceCodeGenerator codeGenerator;
    /** One entry per generated file (name + content), built by SourceCodeGenerator. */
    private final ArrayList<SrcCodeBean> sources = new ArrayList<SrcCodeBean>();
    private final List<Chip> fileChips = new ArrayList<Chip>();
    private Dialog loadingDialog;

    private int fontSize = FONT_DEFAULT;
    private int themePref = THEME_AUTO;
    private int currentIndex = 0;

    // ------------------------------------------------------------------ lifecycle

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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        if (USE_DYNAMIC_COLORS) com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
        super.onCreate(savedInstanceState);

        MobileAds.initialize(this);
        List<String> testDeviceIds = Arrays.asList();
        MobileAds.setRequestConfiguration(new RequestConfiguration.Builder()
                .setTestDeviceIds(testDeviceIds).build());

        logViewerPreferences = getPreferences(Context.MODE_PRIVATE);
        fontSize = logViewerPreferences.getInt(PREF_FONT_SIZE, FONT_DEFAULT);
        themePref = logViewerPreferences.getInt(PREF_THEME, THEME_AUTO);

        complex = new Complex();
        complex.setC(this);
        complex.setId(getIntent().getStringExtra("sc_id"));
        codeGenerator = new SourceCodeGenerator(this, getIntent().getStringExtra("sc_id"));
        setupLoadingDialog();

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat bars = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        bars.setAppearanceLightStatusBars(!night);
        bars.setAppearanceLightNavigationBars(!night);

        setContentView(R.layout.src_viewer);

        root = findViewById(R.id.root);
        appBar = findViewById(R.id.app_bar);
        toolbar = findViewById(R.id.toolbar);
        filesScroll = findViewById(R.id.files_scroll);
        filesGroup = findViewById(R.id.files_group);
        status = findViewById(R.id.status);
        tvLanguage = findViewById(R.id.tv_language);
        searchPanel = findViewById(R.id.search_panel);
        searchEdit = findViewById(R.id.search_edit);
        searchCount = findViewById(R.id.search_count);
        emptyState = findViewById(R.id.empty_state);
        btnRetry = findViewById(R.id.btn_retry);
        editor = findViewById(R.id.editor);

        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle(R.string.src_title);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goBack();
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(root, new OnApplyWindowInsetsListener() {
            @NonNull
            @Override
            public WindowInsetsCompat onApplyWindowInsets(@NonNull View v, @NonNull WindowInsetsCompat insets) {
                Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                        | WindowInsetsCompat.Type.displayCutout());
                Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
                appBar.setPadding(sb.left, sb.top, sb.right, 0);
                root.setPadding(0, 0, 0, Math.max(sb.bottom, ime.bottom));
                return insets;
            }
        });

        setupEditor();
        setupSearch();

        btnRetry.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                emptyState.setVisibility(View.GONE);
                loadSources();
            }
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                goBack();
            }
        });

        loadSources();
    }

    @Override
    protected void onDestroy() {
        if (loadingDialog != null && loadingDialog.isShowing()) {
            loadingDialog.dismiss();
        }
        super.onDestroy();
    }

    // ------------------------------------------------------------------ setup

    private void setupEditor() {
        editor.setTextSize(fontSize);
        editor.setTypefaceText(Typeface.MONOSPACE);
        editor.setColorScheme(resolveScheme());
        editor.setEditable(false);
        editor.setWordwrap(logViewerPreferences.getBoolean(PREF_WORD_WRAP, false));
        editor.setLineNumberEnabled(true);
        editor.getComponent(Magnifier.class).setWithinEditorForcibly(true);
        editor.setText(getString(R.string.src_generating));

        editor.subscribeEvent(SelectionChangeEvent.class, new EventReceiver<SelectionChangeEvent>() {
            @Override
            public void onReceive(@NonNull SelectionChangeEvent event, @NonNull Unsubscribe unsubscribe) {
                updateStatus();
            }
        });
    }

    private void setupSearch() {
        searchEdit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                doSearch();
            }
        });
        searchEdit.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, android.view.KeyEvent event) {
                gotoNext();
                return true;
            }
        });
        findViewById(R.id.search_next).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                gotoNext();
            }
        });
        findViewById(R.id.search_prev).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                gotoPrevious();
            }
        });
        findViewById(R.id.search_close).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setSearchVisible(false);
            }
        });
    }

    private void goBack() {
        if (searchPanel.getVisibility() == View.VISIBLE) {
            setSearchVisible(false);
            return;
        }
        finish();
    }

    // ------------------------------------------------------------------ menu

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.src_viewer_menu, menu);
        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        MenuItem wrap = menu.findItem(R.id.action_wrap);
        if (wrap != null) wrap.setChecked(editor.isWordwrap());
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_find) {
            setSearchVisible(searchPanel.getVisibility() != View.VISIBLE);
        } else if (id == R.id.action_wrap) {
            boolean next = !editor.isWordwrap();
            editor.setWordwrap(next);
            logViewerPreferences.edit().putBoolean(PREF_WORD_WRAP, next).apply();
            invalidateOptionsMenu();
        } else if (id == R.id.action_copy) {
            copyCode();
        } else if (id == R.id.action_share) {
            shareCode();
        } else if (id == R.id.action_theme) {
            showThemeDialog();
        } else if (id == R.id.action_text_size) {
            showFontSizeDialog();
        } else {
            return super.onOptionsItemSelected(item);
        }
        return true;
    }

    // ------------------------------------------------------------------ find

    private void setSearchVisible(boolean visible) {
        WindowInsetsControllerCompat c = WindowCompat.getInsetsController(getWindow(), searchEdit);
        if (visible) {
            searchPanel.setVisibility(View.VISIBLE);
            searchEdit.requestFocus();
            c.show(WindowInsetsCompat.Type.ime());
            if (searchEdit.getText() != null && searchEdit.getText().length() > 0) doSearch();
        } else {
            c.hide(WindowInsetsCompat.Type.ime());
            searchPanel.setVisibility(View.GONE);
            searchEdit.setText("");
            searchCount.setText("");
            try {
                editor.getSearcher().stopSearch();
            } catch (Exception ignored) {
            }
        }
    }

    private void doSearch() {
        String query = searchEdit.getText() == null ? "" : searchEdit.getText().toString();
        if (query.length() == 0) {
            searchCount.setText("");
            try {
                editor.getSearcher().stopSearch();
            } catch (Exception ignored) {
            }
            return;
        }
        try {
            editor.getSearcher().search(query,
                    new EditorSearcher.SearchOptions(EditorSearcher.SearchOptions.TYPE_NORMAL, true));
            searchCount.postDelayed(countRunnable, 150);
        } catch (Exception e) {
            searchCount.setText("");
        }
    }

    private final Runnable countRunnable = new Runnable() {
        @Override
        public void run() {
            try {
                EditorSearcher s = editor.getSearcher();
                int total = s.getMatchedPositionCount();
                if (total <= 0) {
                    searchCount.setText(R.string.src_no_matches);
                } else {
                    searchCount.setText(getString(R.string.src_matches,
                            s.getCurrentMatchedPositionIndex() + 1, total));
                }
            } catch (Exception ignored) {
            }
        }
    };

    private void gotoNext() {
        try {
            editor.getSearcher().gotoNext();
            searchCount.postDelayed(countRunnable, 150);
        } catch (Exception ignored) {
        }
    }

    private void gotoPrevious() {
        try {
            editor.getSearcher().gotoPrevious();
            searchCount.postDelayed(countRunnable, 150);
        } catch (Exception ignored) {
        }
    }

    // ------------------------------------------------------------------ loading

    /** Same loading dialog as ImportIconActivity (R.layout.loading + process.json). */
    private void setupLoadingDialog() {
        loadingDialog = new Dialog(this, android.R.style.Theme_Translucent_NoTitleBar);
        View view = LayoutInflater.from(this).inflate(R.layout.loading, null);
        LottieAnimationView lottieAnimationView = view.findViewById(R.id.lottie1);
        lottieAnimationView.setAnimation("process.json");
        com.nexusteam.blacklogics.themepack.ThemePackUi.applyLottie(lottieAnimationView, "loading");
        lottieAnimationView.playAnimation();
        loadingDialog.setContentView(view);
        if (loadingDialog.getWindow() != null) {
            loadingDialog.getWindow().setLayout(
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.WRAP_CONTENT);
            loadingDialog.getWindow().setGravity(Gravity.CENTER);
            loadingDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            loadingDialog.getWindow().setDimAmount(0.5f);
        }
        loadingDialog.setCancelable(false);
    }

    private void loadSources() {
        new LoadSourcesTask().execute();
    }

    /** Generates every file in the background while the loading dialog is shown. */
    private class LoadSourcesTask extends AsyncTask<Void, Void, ArrayList<SrcCodeBean>> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingDialog.show();
        }

        @Override
        protected ArrayList<SrcCodeBean> doInBackground(Void... voids) {
            return codeGenerator.generateSrcCodeBeans();
        }

        @Override
        protected void onPostExecute(ArrayList<SrcCodeBean> result) {
            if (loadingDialog != null && loadingDialog.isShowing()) {
                loadingDialog.dismiss();
            }
            if (isFinishing() || isDestroyed()) return;

            sources.clear();
            if (result != null) sources.addAll(result);

            List<String> names = new ArrayList<String>();
            for (SrcCodeBean bean : sources) {
                names.add(bean.srcFileName == null ? "" : bean.srcFileName);
            }

            populateFileChips(names);

            if (names.isEmpty()) {
                emptyState.setVisibility(View.VISIBLE);
                toolbar.setSubtitle(null);
                tvLanguage.setText("");
                showMessage(StringResourceManager.a().a(SrcViewerActivity.this,
                        R.string.ui_no_files_found_for_project_id, complex.sc_id));
                return;
            }

            emptyState.setVisibility(View.GONE);
            showSource(0);
        }
    }

    private void populateFileChips(List<String> names) {
        filesGroup.removeAllViews();
        fileChips.clear();

        for (int i = 0; i < names.size(); i++) {
            final int index = i;
            Chip chip = (Chip) getLayoutInflater().inflate(R.layout.src_viewer_chip, filesGroup, false);
            chip.setId(2000 + i);
            chip.setText(names.get(i));
            chip.setCheckable(true);
            chip.setChecked(i == 0);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showSource(index);
                }
            });
            filesGroup.addView(chip);
            fileChips.add(chip);
        }

        filesScroll.setVisibility(names.isEmpty() ? View.GONE : View.VISIBLE);
    }

    // ------------------------------------------------------------------ highlighting

    private boolean textMateReady = false;
    private boolean textMateFailed = false;
    private boolean darkThemeLoaded = false;
    private boolean lightThemeLoaded = false;

    private static final String THEME_DARK = "darcula";
    private static final String THEME_LIGHT = "quietlight";
    private static final String ASSET_DARK = "textmate/darcula.json";
    private static final String ASSET_LIGHT = "textmate/quietlight.json";

    /** Resolves the chosen editor theme; AUTO follows the app's light/dark mode. */
    private EditorColorScheme resolveScheme() {
        boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        switch (themePref) {
            case THEME_DARCULA:
                return new SchemeDarcula();
            case THEME_ECLIPSE:
                return new SchemeEclipse();
            case THEME_GITHUB:
                return new SchemeGitHub();
            case THEME_VS2019:
                return new SchemeVS2019();
            default:
                return night ? new SchemeDarcula() : new SchemeEclipse();
        }
    }

    /** True when the resolved theme is dark — decides which TextMate theme is used for XML. */
    private boolean resolvedThemeIsDark() {
        boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        switch (themePref) {
            case THEME_DARCULA:
            case THEME_VS2019:
                return true;
            case THEME_ECLIPSE:
            case THEME_GITHUB:
                return false;
            default:
                return night;
        }
    }

    /**
     * One-time TextMate setup (grammars). Needs these assets (copy from the sora-editor sample):
     *   assets/textmate/languages.json, assets/textmate/darcula.json,
     *   assets/textmate/quietlight.json (light theme),
     *   assets/textmate/xml/syntaxes/xml.tmLanguage.json, assets/textmate/xml/language-configuration.json
     * If anything is missing it fails once and XML falls back to plain text.
     */
    private boolean ensureTextMate() {
        if (textMateReady) return true;
        if (textMateFailed) return false;
        try {
            io.github.rosemoe.sora.langs.textmate.registry.FileProviderRegistry.getInstance().addFileProvider(
                    new io.github.rosemoe.sora.langs.textmate.registry.provider.AssetsFileResolver(
                            getApplicationContext().getAssets()));
            io.github.rosemoe.sora.langs.textmate.registry.GrammarRegistry.getInstance()
                    .loadGrammars("textmate/languages.json");
            textMateReady = true;
        } catch (Throwable t) {
            textMateFailed = true;
            Log.e("SrcViewer", "TextMate setup failed, XML shown as plain text", t);
        }
        return textMateReady;
    }

    /**
     * Loads and selects the TextMate theme that matches the editor theme.
     * Returns false when the theme file is missing, so the caller can fall back to plain text.
     */
    private boolean applyTextMateTheme(boolean dark) {
        if (!ensureTextMate()) return false;
        String name = dark ? THEME_DARK : THEME_LIGHT;
        try {
            if (dark && !darkThemeLoaded) {
                loadTextMateTheme(ASSET_DARK, THEME_DARK);
                darkThemeLoaded = true;
            } else if (!dark && !lightThemeLoaded) {
                loadTextMateTheme(ASSET_LIGHT, THEME_LIGHT);
                lightThemeLoaded = true;
            }
            io.github.rosemoe.sora.langs.textmate.registry.ThemeRegistry.getInstance().setTheme(name);
            return true;
        } catch (Throwable t) {
            Log.e("SrcViewer", "TextMate theme " + name + " unavailable, XML shown as plain text", t);
            return false;
        }
    }

    private void loadTextMateTheme(String assetPath, String themeName) throws Exception {
        java.io.InputStream stream = io.github.rosemoe.sora.langs.textmate.registry.FileProviderRegistry
                .getInstance().tryGetInputStream(assetPath);
        if (stream == null) throw new IllegalStateException("missing asset " + assetPath);
        // IThemeSource.fromInputStream is a static interface method (needs Java 8 source level),
        // so it is called by reflection to keep this file compiling at Java 7.
        org.eclipse.tm4e.core.registry.IThemeSource themeSource =
                (org.eclipse.tm4e.core.registry.IThemeSource) Class
                        .forName("org.eclipse.tm4e.core.registry.IThemeSource")
                        .getMethod("fromInputStream", java.io.InputStream.class, String.class, String.class)
                        .invoke(null, stream, themeName + ".json", null);
        io.github.rosemoe.sora.langs.textmate.registry.ThemeRegistry.getInstance()
                .loadTheme(new io.github.rosemoe.sora.langs.textmate.registry.model.ThemeModel(
                        themeSource, themeName));
    }

    private void showSource(int position) {
        if (position < 0 || position >= sources.size()) return;
        currentIndex = position;
        SrcCodeBean bean = sources.get(position);
        String fileName = bean.srcFileName == null ? "" : bean.srcFileName;
        String name = fileName.toLowerCase();
        boolean highlighted = false;
        int language = R.string.src_lang_text;

        boolean dark = resolvedThemeIsDark();
        EditorColorScheme scheme = resolveScheme();

        if (name.endsWith(".java")) {
            editor.setColorScheme(scheme);
            editor.setEditorLanguage(new JavaLanguage());
            highlighted = true;
            language = R.string.src_lang_java;
        } else if (name.endsWith(".xml") && applyTextMateTheme(dark)) {
            try {
                editor.setColorScheme(io.github.rosemoe.sora.langs.textmate.TextMateColorScheme.create(
                        io.github.rosemoe.sora.langs.textmate.registry.ThemeRegistry.getInstance()));
                editor.setEditorLanguage(
                        io.github.rosemoe.sora.langs.textmate.TextMateLanguage.create("text.xml", true));
                highlighted = true;
                language = R.string.src_lang_xml;
            } catch (Throwable t) {
                textMateFailed = true;
                Log.e("SrcViewer", "XML language failed", t);
            }
        }
        if (!highlighted) {
            // TextMate theme asset missing → plain text, still with the chosen colour scheme.
            editor.setColorScheme(scheme);
            editor.setEditorLanguage(new io.github.rosemoe.sora.lang.EmptyLanguage());
        }

        editor.setText(bean.source == null ? "" : bean.source);
        toolbar.setSubtitle(fileName);
        tvLanguage.setText(language);

        for (int i = 0; i < fileChips.size(); i++) {
            fileChips.get(i).setChecked(i == position);
        }

        updateStatus();
        if (searchPanel.getVisibility() == View.VISIBLE) doSearch();
    }

    // ------------------------------------------------------------------ actions

    private void copyCode() {
        try {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) throw new IllegalStateException("no clipboard");
            cm.setPrimaryClip(ClipData.newPlainText(currentFileName(), editor.getText().toString()));
            showMessage(getString(R.string.src_copied));
        } catch (Exception e) {
            showMessage(getString(R.string.src_copy_failed));
        }
    }

    private void shareCode() {
        try {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_SUBJECT, currentFileName());
            send.putExtra(Intent.EXTRA_TEXT, editor.getText().toString());
            startActivity(Intent.createChooser(send, getString(R.string.src_share_title)));
        } catch (Exception e) {
            showMessage(getString(R.string.src_share_failed));
        }
    }

    private void showThemeDialog() {
        final int[] values = {THEME_AUTO, THEME_DARCULA, THEME_ECLIPSE, THEME_GITHUB, THEME_VS2019};
        String[] labels = {
                getString(R.string.src_theme_auto),
                getString(R.string.src_theme_darcula),
                getString(R.string.src_theme_eclipse),
                getString(R.string.src_theme_github),
                getString(R.string.src_theme_vs2019)
        };
        int checked = 0;
        for (int i = 0; i < values.length; i++) {
            if (values[i] == themePref) checked = i;
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.src_theme)
                .setSingleChoiceItems(labels, checked, new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface dialog, int which) {
                        themePref = values[which];
                        logViewerPreferences.edit().putInt(PREF_THEME, themePref).apply();
                        showSource(currentIndex);
                        dialog.dismiss();
                    }
                })
                .setNegativeButton(R.string.src_cancel, null)
                .show();
    }

    private void showFontSizeDialog() {
        View body = LayoutInflater.from(this).inflate(R.layout.src_viewer_dialog_font, null);
        final TextView fontValue = body.findViewById(R.id.font_value);
        fontValue.setText(getString(R.string.src_font_value, fontSize));

        body.findViewById(R.id.font_minus).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                applyFontSize(fontSize - 1);
                fontValue.setText(getString(R.string.src_font_value, fontSize));
            }
        });
        body.findViewById(R.id.font_plus).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                applyFontSize(fontSize + 1);
                fontValue.setText(getString(R.string.src_font_value, fontSize));
            }
        });

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.src_text_size)
                .setView(body)
                .setPositiveButton(R.string.src_done, null)
                .show();
    }

    private void applyFontSize(int size) {
        fontSize = Math.max(FONT_MIN, Math.min(FONT_MAX, size));
        editor.setTextSize(fontSize);
        logViewerPreferences.edit().putInt(PREF_FONT_SIZE, fontSize).apply();
        updateStatus();
    }

    // ------------------------------------------------------------------ helpers

    private String currentFileName() {
        CharSequence subtitle = toolbar.getSubtitle();
        if (subtitle != null && subtitle.length() > 0) return subtitle.toString();
        return getString(R.string.src_title);
    }

    private void updateStatus() {
        if (status == null || editor == null) return;
        int lines = Math.max(1, editor.getLineCount());
        int line = 1;
        int column = 1;
        try {
            line = editor.getCursor().getLeftLine() + 1;
            column = editor.getCursor().getLeftColumn() + 1;
        } catch (Exception ignored) {
        }
        status.setText(getString(R.string.src_status, line, column, lines));
    }

    private void showMessage(String message) {
        if (message == null) return;
        if (isFinishing() || isDestroyed() || root == null) return;
        Snackbar.make(root, message, Snackbar.LENGTH_SHORT).show();
    }

    public void _a() {
    }
}
