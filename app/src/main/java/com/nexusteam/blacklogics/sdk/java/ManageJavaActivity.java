package com.nexusteam.sdk.java;

import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.TextWatcher;
import android.text.format.DateUtils;
import android.text.format.Formatter;
import android.text.style.BackgroundColorSpan;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.color.DynamicColors;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;

import com.nexusteam.blacklogics.R;
import com.nexusteam.blacklogics.lib.language.LanguageManager;
import com.nexusteam.blacklogics.utils.FilePathUtil;
import com.nexusteam.blacklogics.utils.FileUtil;
import com.nexusteam.sdk.activities.tools.ConfigActivity;
import com.nexusteam.sdk.code.SrcCodeEditorLegacy;
import com.nexusteam.sdk.lib.FileResConfig;
import com.nexusteam.sdk.util.AdvancedRefactor;
import com.nexusteam.sdk.util.Helper;
import com.nexusteam.sdk.util.UniversalFilePicker;

import java.io.Closeable;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Material 3 source manager for the project's java/ folder (Java + Kotlin).
 *
 * Intent extras:
 *   "sc_id"    project id
 *   "pkgName"  application package (the package of files placed directly in the root)
 *
 * Theme: @style/Theme.AppCompatManager (Material 3 DayNight, NoActionBar).
 * Pure Java 7: no lambdas, no method references, no streams.
 *
 * Features: breadcrumb navigation, search (optionally in subfolders), type filters, sorting,
 * multi-select, move with automatic package fix, undo delete, duplicate, rename with class and
 * package rewrite, manifest (Activity / Service) management, properties, share, import with
 * conflict handling and package refactor with preview.
 */
public class ManageJavaActivity extends AppCompatActivity {

    private static final boolean USE_DYNAMIC_COLORS = true;

    private static final String EXTRA_SC_ID = "sc_id";
    private static final String EXTRA_PKG = "pkgName";
    private static final String STATE_PATH = "state_path";

    private static final String PREFS = "manage_java_prefs";
    private static final String PREF_SORT = "sort_by";
    private static final String PREF_DESC = "sort_desc";
    private static final String PREF_FOLDERS_FIRST = "folders_first";
    private static final String PREF_SEARCH_ALL = "search_all";

    private static final int SORT_NAME = 0;
    private static final int SORT_DATE = 1;
    private static final int SORT_SIZE = 2;
    private static final int SORT_TYPE = 3;

    private static final int F_ALL = 0;
    private static final int F_JAVA = 1;
    private static final int F_KOTLIN = 2;
    private static final int F_ACTIVITY = 3;
    private static final int F_SERVICE = 4;

    private static final int T_CLASS = 0;
    private static final int T_ACTIVITY = 1;
    private static final int T_SERVICE = 2;
    private static final int T_INTERFACE = 3;
    private static final int T_ENUM = 4;
    private static final int T_OBJECT = 5;
    private static final int T_FOLDER = 6;

    private static final int MAX_SEARCH_RESULTS = 1000;
    private static final int SEARCH_DEBOUNCE_MS = 250;
    private static final int UNDO_DURATION_MS = 6000;

    private static final Pattern PACKAGE_PATTERN =
            Pattern.compile("^[ \\t]*package\\s+([\\w.]+)\\s*;?", Pattern.MULTILINE);
    private static final Pattern PACKAGE_NAME =
            Pattern.compile("[A-Za-z_][A-Za-z0-9_]*(\\.[A-Za-z_][A-Za-z0-9_]*)*");

    private static final Set<String> KEYWORDS = new HashSet<String>(Arrays.asList(
            "abstract", "assert", "boolean", "break", "byte", "case", "catch", "char", "class",
            "const", "continue", "default", "do", "double", "else", "enum", "extends", "final",
            "finally", "float", "for", "goto", "if", "implements", "import", "instanceof", "int",
            "interface", "long", "native", "new", "package", "private", "protected", "public",
            "return", "short", "static", "strictfp", "super", "switch", "synchronized", "this",
            "throw", "throws", "transient", "try", "void", "volatile", "while", "true", "false",
            "null"));

    // ------------------------------------------------------------------ model

    private static class Entry {
        File file;
        String path;
        String name;
        boolean dir;
        boolean java;
        boolean kotlin;
        boolean activity;
        boolean service;
        long size;
        long modified;
        int children;
        String fullName;   // package + class for .java / .kt
        String where;      // relative parent folder (subfolder search results only)
    }

    private interface Job {
        String run() throws Exception;
    }

    private interface Done {
        void onDone(String message, boolean ok);
    }

    // ------------------------------------------------------------------ state

    private final List<Entry> allEntries = new ArrayList<Entry>();
    private final List<Entry> shown = new ArrayList<Entry>();
    private final Set<String> selected = new LinkedHashSet<String>();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    private String scId;
    private String pkgName;
    private FilePathUtil fpu;
    private FileResConfig frc;
    private File rootDir;
    private File currentDir;
    private SharedPreferences prefs;

    private int sortBy = SORT_NAME;
    private boolean sortDesc;
    private boolean foldersFirst = true;
    private boolean searchAll;
    private int filter = F_ALL;
    private String query = "";
    private int loadGen;
    private boolean loading;
    private boolean busy;
    private String pendingScroll;
    private int emptyActionMode;

    private int cSurfaceHigh;
    private int cSelected;
    private int cPrimaryContainer;
    private int cOnPrimaryContainer;
    private int cTertiaryContainer;
    private int cOnTertiaryContainer;
    private int cSecondaryContainer;
    private int highlightColor;

    private View root;
    private AppBarLayout appBar;
    private MaterialToolbar toolbar;
    private TextInputLayout searchLayout;
    private TextInputEditText searchEdit;
    private HorizontalScrollView breadcrumbScroll;
    private LinearLayout breadcrumb;
    private ChipGroup chipGroup;
    private View progress;
    private RecyclerView recycler;
    private View emptyState;
    private ImageView emptyIcon;
    private TextView emptyTitle;
    private TextView emptyMessage;
    private MaterialButton emptyAction;
    private ExtendedFloatingActionButton fab;

    private EntryAdapter adapter;

    private final Runnable searchRunnable = new Runnable() {
        @Override
        public void run() {
            String q = searchEdit.getText() == null ? ""
                    : searchEdit.getText().toString().trim().toLowerCase(Locale.ROOT);
            if (!q.equals(query)) {
                query = q;
                reload();
            }
        }
    };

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

        scId = getIntent().getStringExtra(EXTRA_SC_ID);
        if (scId == null) scId = "";
        pkgName = getIntent().getStringExtra(EXTRA_PKG);
        if (pkgName == null) pkgName = "";

        Helper.fixFileprovider();
        fpu = new FilePathUtil();
        frc = new FileResConfig(scId);
        rootDir = new File(Uri.parse(fpu.getPathJava(scId)).getPath());
        ensureProjectFiles();

        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        sortBy = prefs.getInt(PREF_SORT, SORT_NAME);
        sortDesc = prefs.getBoolean(PREF_DESC, false);
        foldersFirst = prefs.getBoolean(PREF_FOLDERS_FIRST, true);
        searchAll = prefs.getBoolean(PREF_SEARCH_ALL, false);

        currentDir = rootDir;
        if (savedInstanceState != null) {
            String p = savedInstanceState.getString(STATE_PATH);
            if (p != null && isSameOrChild(new File(p), rootDir) && new File(p).isDirectory()) {
                currentDir = new File(p);
            }
        }

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat bars =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        bars.setAppearanceLightStatusBars(!night);
        bars.setAppearanceLightNavigationBars(!night);

        setContentView(R.layout.manage_java);

        cSurfaceHigh = MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorSurfaceContainerHigh, 0xFFEEEEEE);
        cSecondaryContainer = MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorSecondaryContainer, 0xFFDDDDDD);
        cSelected = cSecondaryContainer;
        cPrimaryContainer = MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorPrimaryContainer, 0xFFD0BCFF);
        cOnPrimaryContainer = MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorOnPrimaryContainer, 0xFF21005D);
        cTertiaryContainer = MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorTertiaryContainer, 0xFFFFD8E4);
        cOnTertiaryContainer = MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorOnTertiaryContainer, 0xFF31111D);
        highlightColor = MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorTertiaryContainer, 0x66FFEB3B);

        root = findViewById(R.id.root);
        appBar = findViewById(R.id.app_bar);
        toolbar = findViewById(R.id.toolbar);
        searchLayout = findViewById(R.id.search_layout);
        searchEdit = findViewById(R.id.search_edit);
        breadcrumbScroll = findViewById(R.id.breadcrumb_scroll);
        breadcrumb = findViewById(R.id.breadcrumb);
        chipGroup = findViewById(R.id.chip_group);
        progress = findViewById(R.id.progress);
        recycler = findViewById(R.id.recycler);
        emptyState = findViewById(R.id.empty_state);
        emptyIcon = findViewById(R.id.empty_icon);
        emptyTitle = findViewById(R.id.empty_title);
        emptyMessage = findViewById(R.id.empty_message);
        emptyAction = findViewById(R.id.empty_action);
        fab = findViewById(R.id.fab);

        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleBack();
            }
        });

        adapter = new EntryAdapter();
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);
        recycler.setItemAnimator(null);
        recycler.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView rv, int dx, int dy) {
                if (dy > 4) fab.shrink();
                else if (dy < -4) fab.extend();
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(root, new OnApplyWindowInsetsListener() {
            @NonNull
            @Override
            public WindowInsetsCompat onApplyWindowInsets(@NonNull View v,
                                                          @NonNull WindowInsetsCompat insets) {
                Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                        | WindowInsetsCompat.Type.displayCutout());
                appBar.setPadding(sb.left, sb.top, sb.right, 0);
                recycler.setPadding(dp(16) + sb.left, dp(8), dp(16) + sb.right, dp(96) + sb.bottom);
                CoordinatorLayout.LayoutParams lp = (CoordinatorLayout.LayoutParams) fab.getLayoutParams();
                lp.bottomMargin = dp(16) + sb.bottom;
                lp.rightMargin = dp(16) + sb.right;
                lp.leftMargin = dp(16) + sb.left;
                fab.setLayoutParams(lp);
                return insets;
            }
        });

        View.OnClickListener chipClick = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int id = v.getId();
                if (id == R.id.mj_chip_java) filter = F_JAVA;
                else if (id == R.id.mj_chip_kotlin) filter = F_KOTLIN;
                else if (id == R.id.mj_chip_activity) filter = F_ACTIVITY;
                else if (id == R.id.mj_chip_service) filter = F_SERVICE;
                else filter = F_ALL;
                applyFilter();
            }
        };
        for (int i = 0; i < chipGroup.getChildCount(); i++) {
            View c = chipGroup.getChildAt(i);
            if (c instanceof Chip) c.setOnClickListener(chipClick);
        }

        searchEdit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                handler.removeCallbacks(searchRunnable);
                handler.postDelayed(searchRunnable, SEARCH_DEBOUNCE_MS);
            }
        });

        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showCreateDialog();
            }
        });

        emptyAction.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (emptyActionMode == 1) clearFilters();
                else showCreateDialog();
            }
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                handleBack();
            }
        });

        purgeTrashAsync(new File(getCacheDir(), "mj_trash"));
        updateBreadcrumb();
        applyToolbarState();
        reload();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_PATH, currentDir.getAbsolutePath());
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        io.shutdown();
        super.onDestroy();
    }

    private void ensureProjectFiles() {
        String javaPath = fpu.getPathJava(scId);
        if (!FileUtil.isExistFile(javaPath)) FileUtil.makeDir(javaPath);
        String manifest = fpu.getManifestJava(scId);
        if (!FileUtil.isExistFile(manifest)) FileUtil.writeFile(manifest, "");
    }

    private void handleBack() {
        if (!selected.isEmpty()) {
            selected.clear();
            onSelectionChanged();
            return;
        }
        if (searchLayout.getVisibility() == View.VISIBLE) {
            setSearchVisible(false);
            return;
        }
        if (!currentDir.getAbsolutePath().equals(rootDir.getAbsolutePath())) {
            File p = currentDir.getParentFile();
            navigateTo(p != null ? p : rootDir);
            return;
        }
        finish();
    }

    // ------------------------------------------------------------------ menu

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.manage_java_menu, menu);
        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        boolean sel = !selected.isEmpty();
        menu.setGroupVisible(R.id.mj_group_normal, !sel);
        menu.setGroupVisible(R.id.mj_group_selection, sel);

        int sortId = R.id.mj_sort_name;
        if (sortBy == SORT_DATE) sortId = R.id.mj_sort_date;
        else if (sortBy == SORT_SIZE) sortId = R.id.mj_sort_size;
        else if (sortBy == SORT_TYPE) sortId = R.id.mj_sort_type;
        MenuItem si = menu.findItem(sortId);
        if (si != null) si.setChecked(true);
        MenuItem desc = menu.findItem(R.id.mj_sort_desc);
        if (desc != null) desc.setChecked(sortDesc);
        MenuItem ff = menu.findItem(R.id.mj_action_folders_first);
        if (ff != null) ff.setChecked(foldersFirst);
        MenuItem sa = menu.findItem(R.id.mj_action_search_all);
        if (sa != null) sa.setChecked(searchAll);
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.mj_action_search) {
            setSearchVisible(searchLayout.getVisibility() != View.VISIBLE);
        } else if (id == R.id.mj_action_import) {
            showImportPicker();
        } else if (id == R.id.mj_action_refactor) {
            showRefactorDialog();
        } else if (id == R.id.mj_sort_name) {
            setSort(SORT_NAME);
        } else if (id == R.id.mj_sort_date) {
            setSort(SORT_DATE);
        } else if (id == R.id.mj_sort_size) {
            setSort(SORT_SIZE);
        } else if (id == R.id.mj_sort_type) {
            setSort(SORT_TYPE);
        } else if (id == R.id.mj_sort_desc) {
            sortDesc = !sortDesc;
            savePrefs();
            resortAndRefresh();
        } else if (id == R.id.mj_action_folders_first) {
            foldersFirst = !foldersFirst;
            savePrefs();
            resortAndRefresh();
        } else if (id == R.id.mj_action_search_all) {
            searchAll = !searchAll;
            savePrefs();
            if (query.length() > 0) reload();
        } else if (id == R.id.mj_action_copy_package) {
            String pkg = pkgForDir(currentDir);
            copyToClipboard(pkg);
            snack(getString(R.string.mj_package_copied, pkg));
        } else if (id == R.id.mj_action_refresh) {
            reload();
        } else if (id == R.id.mj_action_select_all) {
            for (int i = 0; i < shown.size(); i++) selected.add(shown.get(i).path);
            onSelectionChanged();
        } else if (id == R.id.mj_action_move_sel) {
            List<Entry> items = selectedEntries();
            if (!items.isEmpty()) showMoveDialog(items);
        } else if (id == R.id.mj_action_delete_sel) {
            List<Entry> items = selectedEntries();
            if (!items.isEmpty()) confirmDelete(items);
        } else {
            return super.onOptionsItemSelected(item);
        }
        return true;
    }

    private void setSort(int by) {
        sortBy = by;
        savePrefs();
        resortAndRefresh();
    }

    private void savePrefs() {
        prefs.edit().putInt(PREF_SORT, sortBy).putBoolean(PREF_DESC, sortDesc)
                .putBoolean(PREF_FOLDERS_FIRST, foldersFirst)
                .putBoolean(PREF_SEARCH_ALL, searchAll).apply();
    }

    private void resortAndRefresh() {
        sortEntries(allEntries, sortBy, sortDesc, foldersFirst);
        applyFilter();
    }

    private void setSearchVisible(boolean visible) {
        WindowInsetsControllerCompat c = WindowCompat.getInsetsController(getWindow(), searchEdit);
        if (visible) {
            searchLayout.setVisibility(View.VISIBLE);
            searchEdit.requestFocus();
            c.show(WindowInsetsCompat.Type.ime());
        } else {
            c.hide(WindowInsetsCompat.Type.ime());
            searchEdit.setText("");
            searchLayout.setVisibility(View.GONE);
            handler.removeCallbacks(searchRunnable);
            if (query.length() > 0) {
                query = "";
                reload();
            }
        }
    }

    private void clearFilters() {
        filter = F_ALL;
        chipGroup.check(R.id.mj_chip_all);
        if (searchLayout.getVisibility() == View.VISIBLE) setSearchVisible(false);
        else applyFilter();
    }

    // ------------------------------------------------------------------ toolbar state

    private String subtitle() {
        String pkg = pkgForDir(currentDir);
        String count = getResources().getQuantityString(R.plurals.mj_items, shown.size(), shown.size());
        return (pkg.length() == 0 ? getString(R.string.mj_default_package) : pkg) + " \u00B7 " + count;
    }

    private void applyToolbarState() {
        ActionBar ab = getSupportActionBar();
        if (ab == null) return;
        if (selected.isEmpty()) {
            ab.setTitle(getString(R.string.manage_java_title,
                    getString(R.string.text_title_menu_java)));
            ab.setSubtitle(subtitle());
            toolbar.setNavigationIcon(R.drawable.ic_appcompat_arrow_back);
            if (!busy) fab.show();
        } else {
            ab.setTitle(getString(R.string.mj_selected, selected.size()));
            ab.setSubtitle(null);
            toolbar.setNavigationIcon(R.drawable.ic_mj_close);
            fab.hide();
        }
        invalidateOptionsMenu();
    }

    private void onSelectionChanged() {
        adapter.notifyDataSetChanged();
        applyToolbarState();
    }

    private void updateProgress() {
        progress.setVisibility(loading || busy ? View.VISIBLE : View.INVISIBLE);
    }

    // ------------------------------------------------------------------ navigation / breadcrumb

    private void navigateTo(File dir) {
        selected.clear();
        currentDir = dir;
        if (searchLayout.getVisibility() == View.VISIBLE) {
            searchEdit.setText("");
            searchLayout.setVisibility(View.GONE);
        }
        handler.removeCallbacks(searchRunnable);
        query = "";
        updateBreadcrumb();
        applyToolbarState();
        reload();
    }

    private void updateBreadcrumb() {
        breadcrumb.removeAllViews();
        List<File> chain = new ArrayList<File>();
        File d = currentDir;
        String rootPath = rootDir.getAbsolutePath();
        while (d != null) {
            chain.add(0, d);
            if (d.getAbsolutePath().equals(rootPath)) break;
            d = d.getParentFile();
        }
        for (int i = 0; i < chain.size(); i++) {
            final File f = chain.get(i);
            boolean last = i == chain.size() - 1;
            if (i > 0) {
                ImageView sep = new ImageView(this);
                sep.setImageResource(R.drawable.ic_mj_chevron);
                sep.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                breadcrumb.addView(sep, new LinearLayout.LayoutParams(dp(20), dp(20)));
            }
            Chip chip = new Chip(this);
            chip.setText(i == 0 ? getString(R.string.mj_root) : f.getName());
            if (i == 0) {
                chip.setChipIconResource(R.drawable.ic_mj_home);
                chip.setChipIconVisible(true);
            }
            if (last) {
                chip.setChipBackgroundColor(ColorStateList.valueOf(cSecondaryContainer));
            } else {
                chip.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (!busy) navigateTo(f);
                    }
                });
            }
            breadcrumb.addView(chip, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        breadcrumbScroll.post(new Runnable() {
            @Override
            public void run() {
                breadcrumbScroll.fullScroll(View.FOCUS_RIGHT);
            }
        });
    }

    // ------------------------------------------------------------------ loading

    private void ensureCurrentDir() {
        if (!rootDir.isDirectory()) rootDir.mkdirs();
        while (!currentDir.isDirectory()
                && !currentDir.getAbsolutePath().equals(rootDir.getAbsolutePath())) {
            File p = currentDir.getParentFile();
            currentDir = p != null ? p : rootDir;
            updateBreadcrumb();
        }
    }

    private void reload() {
        if (isFinishing()) return;
        ensureCurrentDir();
        final int gen = ++loadGen;
        loading = true;
        updateProgress();

        final File dir = currentDir;
        final String q = query;
        final boolean recursive = searchAll && q.length() > 0;
        final Set<String> acts = new HashSet<String>(frc.getJavaManifestList());
        final Set<String> svcs = new HashSet<String>(frc.getServiceManifestList());
        final int by = sortBy;
        final boolean desc = sortDesc;
        final boolean ff = foldersFirst;

        try {
            io.execute(new Runnable() {
                @Override
                public void run() {
                    final List<Entry> result = new ArrayList<Entry>();
                    scanInto(dir, dir, recursive, q, acts, svcs, result);
                    sortEntries(result, by, desc, ff);
                    handler.post(new Runnable() {
                        @Override
                        public void run() {
                            if (gen != loadGen || isFinishing()) return;
                            allEntries.clear();
                            allEntries.addAll(result);
                            loading = false;
                            updateProgress();
                            onEntriesChanged();
                        }
                    });
                }
            });
        } catch (RejectedExecutionException e) {
            loading = false;
            updateProgress();
        }
    }

    private void scanInto(File base, File dir, boolean recursive, String q,
                          Set<String> acts, Set<String> svcs, List<Entry> out) {
        File[] files = dir.listFiles();
        if (files == null) return;
        for (int i = 0; i < files.length; i++) {
            if (out.size() >= MAX_SEARCH_RESULTS) return;
            File f = files[i];
            boolean match = q.length() == 0
                    || f.getName().toLowerCase(Locale.ROOT).contains(q);
            if (match) out.add(makeEntry(base, f, acts, svcs));
            if (recursive && f.isDirectory()) scanInto(base, f, recursive, q, acts, svcs, out);
        }
    }

    private Entry makeEntry(File base, File f, Set<String> acts, Set<String> svcs) {
        Entry e = new Entry();
        e.file = f;
        e.path = f.getAbsolutePath();
        e.name = f.getName();
        e.dir = f.isDirectory();
        e.modified = f.lastModified();
        if (e.dir) {
            String[] l = f.list();
            e.children = l == null ? 0 : l.length;
        } else {
            e.size = f.length();
            String lower = e.name.toLowerCase(Locale.ROOT);
            e.java = lower.endsWith(".java");
            e.kotlin = lower.endsWith(".kt");
            if (e.java || e.kotlin) {
                e.fullName = fullNameOf(f);
                e.activity = acts.contains(e.fullName);
                e.service = svcs.contains(e.fullName);
            }
        }
        File parent = f.getParentFile();
        String basePath = base.getAbsolutePath();
        if (parent != null && parent.getAbsolutePath().length() > basePath.length()) {
            e.where = parent.getAbsolutePath().substring(basePath.length() + 1);
        }
        return e;
    }

    private static void sortEntries(List<Entry> list, final int by, final boolean desc,
                                    final boolean foldersFirst) {
        Collections.sort(list, new Comparator<Entry>() {
            @Override
            public int compare(Entry a, Entry b) {
                if (foldersFirst && a.dir != b.dir) return a.dir ? -1 : 1;
                int r = 0;
                if (by == SORT_DATE) {
                    r = a.modified < b.modified ? -1 : (a.modified > b.modified ? 1 : 0);
                } else if (by == SORT_SIZE) {
                    r = a.size < b.size ? -1 : (a.size > b.size ? 1 : 0);
                } else if (by == SORT_TYPE) {
                    r = extOf(a.name).compareTo(extOf(b.name));
                }
                if (r == 0) r = a.name.compareToIgnoreCase(b.name);
                return desc ? -r : r;
            }
        });
    }

    private void onEntriesChanged() {
        Set<String> paths = new HashSet<String>();
        for (int i = 0; i < allEntries.size(); i++) paths.add(allEntries.get(i).path);
        selected.retainAll(paths);
        applyFilter();
        if (pendingScroll != null) {
            for (int i = 0; i < shown.size(); i++) {
                if (shown.get(i).path.equals(pendingScroll)) {
                    recycler.scrollToPosition(i);
                    break;
                }
            }
            pendingScroll = null;
        }
    }

    private void applyFilter() {
        shown.clear();
        for (int i = 0; i < allEntries.size(); i++) {
            Entry e = allEntries.get(i);
            if (passes(e)) shown.add(e);
        }
        adapter.notifyDataSetChanged();
        updateEmpty();
        applyToolbarState();
    }

    private boolean passes(Entry e) {
        if (e.dir || filter == F_ALL) return true;
        switch (filter) {
            case F_JAVA:
                return e.java;
            case F_KOTLIN:
                return e.kotlin;
            case F_ACTIVITY:
                return e.activity;
            case F_SERVICE:
                return e.service;
            default:
                return true;
        }
    }

    private void updateEmpty() {
        boolean empty = shown.isEmpty();
        emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        if (!empty) return;
        emptyIcon.setImageResource(R.drawable.ic_folder_48dp);
        boolean filtered = query.length() > 0 || filter != F_ALL;
        if (filtered) {
            emptyTitle.setText(R.string.mj_no_results_title);
            emptyMessage.setText(R.string.mj_no_results_msg);
            emptyAction.setText(R.string.mj_clear_filters);
            emptyActionMode = 1;
        } else {
            emptyTitle.setText(R.string.mj_empty_title);
            emptyMessage.setText(R.string.mj_empty_msg);
            emptyAction.setText(R.string.mj_empty_action);
            emptyActionMode = 0;
        }
    }

    // ------------------------------------------------------------------ adapter

    private class EntryHolder extends RecyclerView.ViewHolder {
        final MaterialCardView card;
        final ImageView icon;
        final TextView title;
        final TextView meta;
        final TextView badgeActivity;
        final TextView badgeService;
        final ImageView more;

        EntryHolder(View v) {
            super(v);
            card = (MaterialCardView) v;
            icon = v.findViewById(R.id.icon);
            title = v.findViewById(R.id.title);
            meta = v.findViewById(R.id.meta);
            badgeActivity = v.findViewById(R.id.badge_activity);
            badgeService = v.findViewById(R.id.badge_service);
            more = v.findViewById(R.id.more);
        }
    }

    private class EntryAdapter extends RecyclerView.Adapter<EntryHolder> {

        @NonNull
        @Override
        public EntryHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.manage_java_item, parent, false);
            final EntryHolder h = new EntryHolder(v);
            v.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    int p = h.getAdapterPosition();
                    if (p == RecyclerView.NO_POSITION || p >= shown.size()) return;
                    onEntryClick(shown.get(p));
                }
            });
            v.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View view) {
                    int p = h.getAdapterPosition();
                    if (p == RecyclerView.NO_POSITION || p >= shown.size()) return false;
                    if (busy) return true;
                    toggleSelect(shown.get(p));
                    return true;
                }
            });
            h.more.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    int p = h.getAdapterPosition();
                    if (p == RecyclerView.NO_POSITION || p >= shown.size()) return;
                    showItemMenu(h.more, shown.get(p));
                }
            });
            return h;
        }

        @Override
        public void onBindViewHolder(@NonNull EntryHolder h, int position) {
            Entry e = shown.get(position);
            boolean isSel = selected.contains(e.path);

            h.title.setText(highlight(e.name));
            h.card.setChecked(isSel);
            h.card.setCardBackgroundColor(isSel ? cSelected : cSurfaceHigh);

            if (e.dir) {
                h.icon.setImageResource(R.drawable.ic_folder_48dp);
                h.icon.setPadding(0, 0, 0, 0);
            } else if (e.java) {
                h.icon.setImageResource(R.drawable.java_96);
                h.icon.setPadding(0, 0, 0, 0);
            } else if (e.kotlin) {
                h.icon.setImageResource(R.drawable.kotlin_full_color_mark);
                h.icon.setPadding(dp(4), dp(4), dp(4), dp(4));
            } else {
                h.icon.setImageResource(R.drawable.default_image);
                h.icon.setPadding(dp(6), dp(6), dp(6), dp(6));
            }

            CharSequence meta;
            if (e.dir) {
                meta = getResources().getQuantityString(R.plurals.mj_items, e.children, e.children);
            } else {
                meta = Formatter.formatShortFileSize(ManageJavaActivity.this, e.size) + " \u00B7 "
                        + DateUtils.getRelativeTimeSpanString(e.modified, System.currentTimeMillis(),
                        DateUtils.MINUTE_IN_MILLIS, DateUtils.FORMAT_ABBREV_RELATIVE);
            }
            if (e.where != null) meta = e.where + " \u00B7 " + meta;
            h.meta.setText(meta);

            h.badgeActivity.setVisibility(e.activity ? View.VISIBLE : View.GONE);
            h.badgeService.setVisibility(e.service ? View.VISIBLE : View.GONE);
            if (e.activity) {
                ViewCompat.setBackgroundTintList(h.badgeActivity,
                        ColorStateList.valueOf(cPrimaryContainer));
                h.badgeActivity.setTextColor(cOnPrimaryContainer);
            }
            if (e.service) {
                ViewCompat.setBackgroundTintList(h.badgeService,
                        ColorStateList.valueOf(cTertiaryContainer));
                h.badgeService.setTextColor(cOnTertiaryContainer);
            }

            h.more.setVisibility(selected.isEmpty() ? View.VISIBLE : View.INVISIBLE);
        }

        @Override
        public int getItemCount() {
            return shown.size();
        }
    }

    private CharSequence highlight(String text) {
        if (query.length() == 0) return text;
        String lower = text.toLowerCase(Locale.ROOT);
        if (lower.length() != text.length()) return text;
        SpannableString sp = new SpannableString(text);
        int from = 0;
        while (true) {
            int i = lower.indexOf(query, from);
            if (i < 0) break;
            sp.setSpan(new BackgroundColorSpan(highlightColor), i, i + query.length(),
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            from = i + query.length();
        }
        return sp;
    }

    private void onEntryClick(Entry e) {
        if (busy) return;
        if (!selected.isEmpty()) {
            toggleSelect(e);
        } else if (e.dir) {
            navigateTo(e.file);
        } else {
            openPath(e.path, e.name);
        }
    }

    private void toggleSelect(Entry e) {
        if (!selected.remove(e.path)) selected.add(e.path);
        onSelectionChanged();
    }

    private List<Entry> selectedEntries() {
        List<Entry> out = new ArrayList<Entry>();
        for (int i = 0; i < allEntries.size(); i++) {
            if (selected.contains(allEntries.get(i).path)) out.add(allEntries.get(i));
        }
        return out;
    }

    // ------------------------------------------------------------------ item menu

    private void showItemMenu(View anchor, final Entry e) {
        if (busy) return;
        PopupMenu pm = new PopupMenu(this, anchor, Gravity.END);
        pm.inflate(R.menu.manage_java_item_menu);
        Menu m = pm.getMenu();
        boolean src = !e.dir && (e.java || e.kotlin);
        m.findItem(R.id.mj_item_open).setVisible(!e.dir);
        m.findItem(R.id.mj_item_open_with).setVisible(!e.dir);
        m.findItem(R.id.mj_item_add_activity).setVisible(src && !e.activity && !e.service);
        m.findItem(R.id.mj_item_remove_activity).setVisible(src && e.activity);
        m.findItem(R.id.mj_item_add_service).setVisible(src && !e.service && !e.activity);
        m.findItem(R.id.mj_item_remove_service).setVisible(src && e.service);
        m.findItem(R.id.mj_item_duplicate).setVisible(!e.dir);
        m.findItem(R.id.mj_item_copy_name).setVisible(src);
        m.findItem(R.id.mj_item_share).setVisible(!e.dir);

        pm.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                int id = item.getItemId();
                if (id == R.id.mj_item_open) {
                    openPath(e.path, e.name);
                } else if (id == R.id.mj_item_open_with) {
                    openWith(e.file);
                } else if (id == R.id.mj_item_add_activity) {
                    setManifest(e, false, true);
                } else if (id == R.id.mj_item_remove_activity) {
                    setManifest(e, false, false);
                } else if (id == R.id.mj_item_add_service) {
                    setManifest(e, true, true);
                } else if (id == R.id.mj_item_remove_service) {
                    setManifest(e, true, false);
                } else if (id == R.id.mj_item_rename) {
                    showRenameDialog(e);
                } else if (id == R.id.mj_item_duplicate) {
                    showDuplicateDialog(e);
                } else if (id == R.id.mj_item_move) {
                    List<Entry> one = new ArrayList<Entry>();
                    one.add(e);
                    showMoveDialog(one);
                } else if (id == R.id.mj_item_copy_name) {
                    copyToClipboard(e.fullName);
                    snack(getString(R.string.mj_copied));
                } else if (id == R.id.mj_item_copy_path) {
                    copyToClipboard(e.path);
                    snack(getString(R.string.mj_copied));
                } else if (id == R.id.mj_item_share) {
                    shareFile(e.file);
                } else if (id == R.id.mj_item_info) {
                    showInfoDialog(e);
                } else if (id == R.id.mj_item_delete) {
                    List<Entry> one = new ArrayList<Entry>();
                    one.add(e);
                    confirmDelete(one);
                } else {
                    return false;
                }
                return true;
            }
        });
        pm.show();
    }

    private void openPath(String path, String name) {
        Intent intent = new Intent();
        if (ConfigActivity.isLegacyCeEnabled()) {
            intent.setClass(this, SrcCodeEditorLegacy.class);
        } else {
            intent.setClass(this, com.nexusteam.sdk.code.SrcCodeEditor.class);
        }
        intent.putExtra("java", "");
        intent.putExtra("title", name);
        intent.putExtra("content", path);
        startActivity(intent);
    }

    private void openWith(File f) {
        try {
            Intent i = new Intent(Intent.ACTION_VIEW);
            i.setDataAndType(Uri.fromFile(f), "text/plain");
            startActivity(i);
        } catch (ActivityNotFoundException ex) {
            snack(getString(R.string.mj_no_app));
        }
    }

    private void shareFile(File f) {
        try {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_STREAM, Uri.fromFile(f));
            startActivity(Intent.createChooser(send, f.getName()));
        } catch (ActivityNotFoundException ex) {
            snack(getString(R.string.mj_no_app));
        }
    }

    private void setManifest(Entry e, boolean service, boolean add) {
        if (e.fullName == null) return;
        List<String> list = service ? frc.getServiceManifestList() : frc.getJavaManifestList();
        if (add) {
            if (!list.contains(e.fullName)) list.add(e.fullName);
        } else {
            list.remove(e.fullName);
        }
        if (service) saveServiceManifest();
        else saveActivityManifest();
        String base = stripExt(e.name);
        snack(getString(add ? R.string.mj_manifest_added : R.string.mj_manifest_removed, base));
        reload();
    }

    private void saveActivityManifest() {
        FileUtil.writeFile(fpu.getManifestJava(scId), new Gson().toJson(frc.listJavaManifest));
    }

    private void saveServiceManifest() {
        FileUtil.writeFile(fpu.getManifestService(scId), new Gson().toJson(frc.listServiceManifest));
    }

    // ------------------------------------------------------------------ create

    private static int[] typesFor(boolean kotlin) {
        if (kotlin) {
            return new int[]{T_CLASS, T_ACTIVITY, T_SERVICE, T_INTERFACE, T_ENUM, T_OBJECT, T_FOLDER};
        }
        return new int[]{T_CLASS, T_ACTIVITY, T_SERVICE, T_INTERFACE, T_ENUM, T_FOLDER};
    }

    private String typeLabel(int t) {
        switch (t) {
            case T_ACTIVITY:
                return getString(R.string.mj_type_activity);
            case T_SERVICE:
                return getString(R.string.mj_type_service);
            case T_INTERFACE:
                return getString(R.string.mj_type_interface);
            case T_ENUM:
                return getString(R.string.mj_type_enum);
            case T_OBJECT:
                return getString(R.string.mj_type_object);
            case T_FOLDER:
                return getString(R.string.mj_type_folder);
            default:
                return getString(R.string.mj_type_class);
        }
    }

    private static String pkgLine(String pkg, boolean kt) {
        if (pkg == null || pkg.length() == 0) return "";
        return "package " + pkg + (kt ? "" : ";") + "\n\n";
    }

    private static String template(boolean kt, int type, String pkg, String n) {
        String h = pkgLine(pkg, kt);
        switch (type) {
            case T_ACTIVITY:
                if (kt) {
                    return h + "import android.app.Activity\nimport android.os.Bundle\n\n"
                            + "class " + n + " : Activity() {\n\n"
                            + "    override fun onCreate(savedInstanceState: Bundle?) {\n"
                            + "        super.onCreate(savedInstanceState)\n    }\n}\n";
                }
                return h + "import android.app.Activity;\nimport android.os.Bundle;\n\n"
                        + "public class " + n + " extends Activity {\n\n"
                        + "    @Override\n    protected void onCreate(Bundle savedInstanceState) {\n"
                        + "        super.onCreate(savedInstanceState);\n    }\n}\n";
            case T_SERVICE:
                if (kt) {
                    return h + "import android.app.Service\nimport android.content.Intent\n"
                            + "import android.os.IBinder\n\n"
                            + "class " + n + " : Service() {\n\n"
                            + "    override fun onBind(intent: Intent?): IBinder? {\n"
                            + "        return null\n    }\n}\n";
                }
                return h + "import android.app.Service;\nimport android.content.Intent;\n"
                        + "import android.os.IBinder;\n\n"
                        + "public class " + n + " extends Service {\n\n"
                        + "    @Override\n    public IBinder onBind(Intent intent) {\n"
                        + "        return null;\n    }\n}\n";
            case T_INTERFACE:
                return h + (kt ? "interface " : "public interface ") + n + " {\n    \n}\n";
            case T_ENUM:
                return h + (kt ? "enum class " : "public enum ") + n + " {\n    \n}\n";
            case T_OBJECT:
                return h + "object " + n + " {\n    \n}\n";
            default:
                return h + (kt ? "class " : "public class ") + n + " {\n    \n}\n";
        }
    }

    private String validateNewName(String name, boolean folder, boolean kt) {
        if (name.length() == 0) return getString(R.string.mj_err_empty);
        if (folder) {
            String[] seg = name.split("\\.", -1);
            for (int i = 0; i < seg.length; i++) {
                if (!isIdentifier(seg[i])) return getString(R.string.mj_err_invalid_pkg);
            }
            if (new File(currentDir, name.replace('.', '/')).exists()) {
                return getString(R.string.mj_err_exists, name);
            }
            return null;
        }
        if (!isIdentifier(name)) return getString(R.string.mj_err_invalid);
        String full = name + (kt ? ".kt" : ".java");
        if (new File(currentDir, full).exists()) return getString(R.string.mj_err_exists, full);
        return null;
    }

    private static String normalizeNewName(String raw, boolean folder, boolean kt) {
        String n = raw == null ? "" : raw.trim();
        if (!folder) {
            String ext = kt ? ".kt" : ".java";
            if (n.toLowerCase(Locale.ROOT).endsWith(ext)) n = n.substring(0, n.length() - ext.length());
        }
        return n;
    }

    private void showCreateDialog() {
        if (busy) return;
        View body = LayoutInflater.from(this).inflate(R.layout.manage_java_dialog_create, null);
        final MaterialButtonToggleGroup langGroup = body.findViewById(R.id.mj_lang_group);
        final MaterialButton kotlinBtn = body.findViewById(R.id.mj_lang_kotlin);
        final MaterialAutoCompleteTextView typeAuto = body.findViewById(R.id.mj_type_auto);
        final TextInputLayout nameLayout = body.findViewById(R.id.mj_name_layout);
        final TextInputEditText nameEdit = body.findViewById(R.id.mj_name_edit);
        final MaterialCheckBox cbManifest = body.findViewById(R.id.mj_cb_manifest);
        final MaterialCheckBox cbOpen = body.findViewById(R.id.mj_cb_open);

        final boolean[] kt = {false};
        final int[] type = {T_CLASS};

        String pkg = pkgForDir(currentDir);
        nameLayout.setHelperText(getString(R.string.mj_package_in,
                pkg.length() == 0 ? getString(R.string.mj_default_package) : pkg));
        kotlinBtn.setEnabled(Build.VERSION.SDK_INT >= 26);
        langGroup.check(R.id.mj_lang_java);

        final Runnable validate = new Runnable() {
            @Override
            public void run() {
                String n = normalizeNewName(String.valueOf(nameEdit.getText()),
                        type[0] == T_FOLDER, kt[0]);
                nameLayout.setError(n.length() == 0 ? null
                        : validateNewName(n, type[0] == T_FOLDER, kt[0]));
            }
        };

        final Runnable update = new Runnable() {
            @Override
            public void run() {
                boolean folder = type[0] == T_FOLDER;
                nameLayout.setSuffixText(folder ? "" : (kt[0] ? ".kt" : ".java"));
                nameLayout.setHint(folder ? getString(R.string.mj_folder_name)
                        : getString(R.string.mj_name));
                boolean manifestType = type[0] == T_ACTIVITY || type[0] == T_SERVICE;
                cbManifest.setVisibility(manifestType ? View.VISIBLE : View.GONE);
                cbManifest.setText(type[0] == T_SERVICE ? R.string.mj_add_service_manifest
                        : R.string.mj_add_activity_manifest);
                cbOpen.setVisibility(folder ? View.GONE : View.VISIBLE);

                int[] types = typesFor(kt[0]);
                String[] labels = new String[types.length];
                for (int i = 0; i < types.length; i++) labels[i] = typeLabel(types[i]);
                typeAuto.setAdapter(new ArrayAdapter<String>(ManageJavaActivity.this,
                        android.R.layout.simple_list_item_1, labels));
                typeAuto.setText(typeLabel(type[0]), false);
                validate.run();
            }
        };

        typeAuto.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> p, View v, int pos, long id) {
                type[0] = typesFor(kt[0])[pos];
                update.run();
            }
        });

        langGroup.addOnButtonCheckedListener(new MaterialButtonToggleGroup.OnButtonCheckedListener() {
            @Override
            public void onButtonChecked(MaterialButtonToggleGroup group, int checkedId,
                                        boolean isChecked) {
                if (!isChecked) return;
                kt[0] = checkedId == R.id.mj_lang_kotlin;
                if (type[0] == T_OBJECT && !kt[0]) type[0] = T_CLASS;
                update.run();
            }
        });

        nameEdit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {
            }

            @Override
            public void onTextChanged(CharSequence s, int a, int b, int c) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                validate.run();
            }
        });

        update.run();

        final AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.mj_create_title)
                .setView(body)
                .setNegativeButton(R.string.mj_cancel, null)
                .setPositiveButton(R.string.mj_create, null)
                .create();
        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        }
        nameEdit.requestFocus();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean folder = type[0] == T_FOLDER;
                String n = normalizeNewName(String.valueOf(nameEdit.getText()), folder, kt[0]);
                String err = validateNewName(n, folder, kt[0]);
                if (err != null) {
                    nameLayout.setError(err);
                    return;
                }
                doCreate(kt[0], type[0], n, cbOpen.isChecked(), cbManifest.isChecked());
                dialog.dismiss();
            }
        });
    }

    private void doCreate(boolean kt, int type, String name, boolean open, boolean manifest) {
        if (type == T_FOLDER) {
            File dir = new File(currentDir, name.replace('.', '/'));
            if (dir.mkdirs()) {
                String first = name.indexOf('.') < 0 ? name : name.substring(0, name.indexOf('.'));
                pendingScroll = new File(currentDir, first).getAbsolutePath();
                snack(getString(R.string.mj_created, name));
                reload();
            } else {
                snack(getString(R.string.mj_create_failed, name));
            }
            return;
        }
        if (kt && Build.VERSION.SDK_INT < 26) {
            snack(getString(R.string.mj_kotlin_unsupported));
            return;
        }
        String pkg = pkgForDir(currentDir);
        String fileName = name + (kt ? ".kt" : ".java");
        File f = new File(currentDir, fileName);
        FileUtil.writeFile(f.getAbsolutePath(), template(kt, type, pkg, name));
        if (!f.exists()) {
            snack(getString(R.string.mj_create_failed, fileName));
            return;
        }
        String full = pkg.length() == 0 ? name : pkg + "." + name;
        if (manifest && type == T_ACTIVITY) {
            if (!frc.getJavaManifestList().contains(full)) frc.getJavaManifestList().add(full);
            saveActivityManifest();
        } else if (manifest && type == T_SERVICE) {
            if (!frc.getServiceManifestList().contains(full)) frc.getServiceManifestList().add(full);
            saveServiceManifest();
        }
        pendingScroll = f.getAbsolutePath();
        snack(getString(R.string.mj_created, fileName));
        reload();
        if (open) openPath(f.getAbsolutePath(), fileName);
    }

    // ------------------------------------------------------------------ import

    private void showImportPicker() {
        if (busy) return;
        String[] extensions = new String[]{"java", "kt"};
        UniversalFilePicker.open(
                this,
                getString(R.string.mj_import_title),
                extensions,
                true,
                new UniversalFilePicker.SimpleFileSelectionListener() {
                    @Override
                    public void onFilesSelected(final String[] selections) {
                        if (selections == null || selections.length == 0) return;
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                handleImport(selections);
                            }
                        });
                    }
                });
    }

    private void handleImport(String[] selections) {
        final List<String> files = new ArrayList<String>();
        int skippedKt = 0;
        for (int i = 0; i < selections.length; i++) {
            String p = selections[i];
            if (Build.VERSION.SDK_INT < 26 && p.toLowerCase(Locale.ROOT).endsWith(".kt")) {
                skippedKt++;
                continue;
            }
            files.add(p);
        }
        if (skippedKt > 0) snack(getString(R.string.mj_kotlin_unsupported));
        if (files.isEmpty()) return;

        int conflicts = 0;
        for (int i = 0; i < files.size(); i++) {
            if (new File(currentDir, new File(files.get(i)).getName()).exists()) conflicts++;
        }
        if (conflicts == 0) {
            runImport(files, true);
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.mj_conflict_title)
                .setMessage(getString(R.string.mj_conflict_msg, conflicts))
                .setNegativeButton(R.string.mj_cancel, null)
                .setNeutralButton(R.string.mj_skip_existing, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        runImport(files, false);
                    }
                })
                .setPositiveButton(R.string.mj_overwrite, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        runImport(files, true);
                    }
                })
                .show();
    }

    private void runImport(final List<String> files, final boolean overwrite) {
        final String pkg = pkgForDir(currentDir);
        final File dir = currentDir;
        runJob(new Job() {
            @Override
            public String run() throws Exception {
                int ok = 0;
                int skipped = 0;
                for (int i = 0; i < files.size(); i++) {
                    File src = new File(files.get(i));
                    File dst = new File(dir, src.getName());
                    if (dst.exists() && !overwrite) {
                        skipped++;
                        continue;
                    }
                    String content = FileUtil.readFile(src.getAbsolutePath());
                    content = withPackage(content, pkg, src.getName().endsWith(".kt"));
                    FileUtil.writeFile(dst.getAbsolutePath(), content);
                    ok++;
                }
                String msg = getString(R.string.mj_imported, ok);
                if (skipped > 0) msg += " \u00B7 " + getString(R.string.mj_skipped, skipped);
                return msg;
            }
        });
    }

    // ------------------------------------------------------------------ rename / duplicate

    private void showRenameDialog(final Entry e) {
        if (busy) return;
        final boolean src = !e.dir && (e.java || e.kotlin);
        final String ext = e.dir ? "" : extWithDot(e.name);
        final String oldBase = e.dir ? e.name : stripExt(e.name);

        View body = LayoutInflater.from(this).inflate(R.layout.manage_java_dialog_input, null);
        final TextInputLayout til = body.findViewById(R.id.mj_input_layout);
        final TextInputEditText edit = body.findViewById(R.id.mj_input_edit);
        final MaterialCheckBox cb = body.findViewById(R.id.mj_input_check);
        if (ext.length() > 0) til.setSuffixText(ext);
        edit.setText(oldBase);
        edit.setSelection(oldBase.length());
        if (src) {
            cb.setVisibility(View.VISIBLE);
            cb.setText(R.string.mj_rename_refs);
        } else if (e.dir) {
            cb.setVisibility(View.VISIBLE);
            cb.setText(R.string.mj_rename_folder_pkgs);
        }

        final AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.mj_rename_title)
                .setView(body)
                .setNegativeButton(R.string.mj_cancel, null)
                .setPositiveButton(R.string.mj_save, null)
                .create();
        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        }
        edit.requestFocus();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String nb = String.valueOf(edit.getText()).trim();
                String err = null;
                if (nb.length() == 0) err = getString(R.string.mj_err_empty);
                else if ((src || e.dir) && !isIdentifier(nb)) err = getString(R.string.mj_err_invalid);
                else if (nb.indexOf('/') >= 0) err = getString(R.string.mj_err_invalid);
                else if (!nb.equals(oldBase) && new File(e.file.getParentFile(), nb + ext).exists()) {
                    err = getString(R.string.mj_err_exists, nb + ext);
                }
                if (err != null) {
                    til.setError(err);
                    return;
                }
                dialog.dismiss();
                if (!nb.equals(oldBase)) doRename(e, oldBase, nb, ext, cb.isChecked());
            }
        });
    }

    private void doRename(final Entry e, final String oldBase, final String newBase,
                          final String ext, final boolean option) {
        runJob(new Job() {
            @Override
            public String run() throws Exception {
                File srcFile = e.file;
                File dst = new File(srcFile.getParentFile(), newBase + ext);
                if (dst.exists()) throw new IOException(getString(R.string.mj_err_exists, dst.getName()));
                boolean isSrc = !e.dir && (e.java || e.kotlin);
                Map<String, String> names = (isSrc || e.dir) ? gatherNames(srcFile)
                        : new LinkedHashMap<String, String>();

                if (isSrc && option) {
                    String content = FileUtil.readFile(srcFile.getAbsolutePath());
                    String out = renameWord(content, oldBase, newBase);
                    if (!out.equals(content)) FileUtil.writeFile(srcFile.getAbsolutePath(), out);
                }
                if (!srcFile.renameTo(dst)) throw new IOException(dst.getName());
                pendingScroll = dst.getAbsolutePath();

                if (e.dir) {
                    if (option) {
                        rewritePackages(dst);
                        retargetManifest(names, dst);
                    }
                    return getString(R.string.mj_renamed, dst.getName());
                }
                if (isSrc) {
                    if (option) {
                        retargetManifest(names, dst);
                    } else if (!names.isEmpty()) {
                        boolean changed = false;
                        for (String old : names.keySet()) {
                            changed |= frc.getJavaManifestList().remove(old);
                            changed |= frc.getServiceManifestList().remove(old);
                        }
                        if (changed) {
                            saveActivityManifest();
                            saveServiceManifest();
                            return getString(R.string.mj_renamed_manifest_dropped);
                        }
                    }
                }
                return getString(R.string.mj_renamed, dst.getName());
            }
        });
    }

    private void showDuplicateDialog(final Entry e) {
        if (busy) return;
        final String ext = extWithDot(e.name);
        final String oldBase = stripExt(e.name);
        final boolean src = e.java || e.kotlin;

        View body = LayoutInflater.from(this).inflate(R.layout.manage_java_dialog_input, null);
        final TextInputLayout til = body.findViewById(R.id.mj_input_layout);
        final TextInputEditText edit = body.findViewById(R.id.mj_input_edit);
        if (ext.length() > 0) til.setSuffixText(ext);
        String suggestion = oldBase + "Copy";
        edit.setText(suggestion);
        edit.setSelection(suggestion.length());

        final AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.mj_duplicate_title)
                .setView(body)
                .setNegativeButton(R.string.mj_cancel, null)
                .setPositiveButton(R.string.mj_create, null)
                .create();
        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        }
        edit.requestFocus();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String nb = String.valueOf(edit.getText()).trim();
                String err = null;
                if (nb.length() == 0) err = getString(R.string.mj_err_empty);
                else if (src && !isIdentifier(nb)) err = getString(R.string.mj_err_invalid);
                else if (nb.indexOf('/') >= 0) err = getString(R.string.mj_err_invalid);
                else if (new File(e.file.getParentFile(), nb + ext).exists()) {
                    err = getString(R.string.mj_err_exists, nb + ext);
                }
                if (err != null) {
                    til.setError(err);
                    return;
                }
                dialog.dismiss();
                runJob(new Job() {
                    @Override
                    public String run() throws Exception {
                        File dst = new File(e.file.getParentFile(), nb + ext);
                        if (src) {
                            String content = FileUtil.readFile(e.path);
                            FileUtil.writeFile(dst.getAbsolutePath(), renameWord(content, oldBase, nb));
                        } else {
                            copyRecursive(e.file, dst);
                        }
                        pendingScroll = dst.getAbsolutePath();
                        return getString(R.string.mj_duplicated, dst.getName());
                    }
                });
            }
        });
    }

    // ------------------------------------------------------------------ delete + undo

    private void confirmDelete(final List<Entry> items) {
        if (busy) return;
        String msg;
        if (items.size() == 1) {
            Entry e = items.get(0);
            msg = getString(e.dir ? R.string.mj_delete_msg_folder : R.string.mj_delete_msg_file, e.name);
        } else {
            msg = getString(R.string.mj_delete_msg_multi, items.size());
        }
        boolean manifest = false;
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).activity || items.get(i).service) manifest = true;
        }
        if (manifest) msg += "\n\n" + getString(R.string.mj_delete_manifest_note);

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.mj_delete_title)
                .setMessage(msg)
                .setNegativeButton(R.string.mj_cancel, null)
                .setPositiveButton(R.string.mj_delete, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        deleteEntries(items);
                    }
                })
                .show();
    }

    private void deleteEntries(final List<Entry> items) {
        final File trashRoot = new File(getCacheDir(), "mj_trash/" + System.currentTimeMillis());
        final List<String[]> moved = new ArrayList<String[]>();   // {original, backup}
        final List<String> removedActs = new ArrayList<String>();
        final List<String> removedSvcs = new ArrayList<String>();
        final int[] failed = {0};

        runJob(new Job() {
            @Override
            public String run() throws Exception {
                trashRoot.mkdirs();
                for (int i = 0; i < items.size(); i++) {
                    Entry e = items.get(i);
                    File backup = new File(trashRoot, i + "_" + e.name);
                    try {
                        copyRecursive(e.file, backup);
                    } catch (IOException ex) {
                        failed[0]++;
                        continue;
                    }
                    List<File> sources = new ArrayList<File>();
                    collectSources(e.file, sources);
                    for (int s = 0; s < sources.size(); s++) {
                        String full = fullNameOf(sources.get(s));
                        if (frc.getJavaManifestList().remove(full)) removedActs.add(full);
                        if (frc.getServiceManifestList().remove(full)) removedSvcs.add(full);
                    }
                    FileUtil.deleteFile(e.path);
                    moved.add(new String[]{e.path, backup.getAbsolutePath()});
                }
                if (!removedActs.isEmpty()) saveActivityManifest();
                if (!removedSvcs.isEmpty()) saveServiceManifest();
                return null;
            }
        }, new Done() {
            @Override
            public void onDone(String message, boolean ok) {
                if (!ok) {
                    snack(message);
                    return;
                }
                if (moved.isEmpty()) {
                    snack(getString(R.string.mj_delete_failed, failed[0]));
                    return;
                }
                showUndo(moved, removedActs, removedSvcs, trashRoot, failed[0]);
            }
        });
    }

    private void showUndo(final List<String[]> moved, final List<String> acts,
                          final List<String> svcs, final File trashRoot, int failed) {
        String text = getString(R.string.mj_deleted_n, moved.size());
        if (failed > 0) text += " \u00B7 " + getString(R.string.mj_delete_failed, failed);
        Snackbar sb = Snackbar.make(root, text, Snackbar.LENGTH_LONG);
        sb.setDuration(UNDO_DURATION_MS);
        if (fab.getVisibility() == View.VISIBLE) sb.setAnchorView(fab);
        sb.setAction(R.string.mj_undo, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                runJob(new Job() {
                    @Override
                    public String run() throws Exception {
                        for (int i = 0; i < moved.size(); i++) {
                            File orig = new File(moved.get(i)[0]);
                            File backup = new File(moved.get(i)[1]);
                            if (!orig.exists()) copyRecursive(backup, orig);
                        }
                        for (int i = 0; i < acts.size(); i++) {
                            if (!frc.getJavaManifestList().contains(acts.get(i))) {
                                frc.getJavaManifestList().add(acts.get(i));
                            }
                        }
                        for (int i = 0; i < svcs.size(); i++) {
                            if (!frc.getServiceManifestList().contains(svcs.get(i))) {
                                frc.getServiceManifestList().add(svcs.get(i));
                            }
                        }
                        if (!acts.isEmpty()) saveActivityManifest();
                        if (!svcs.isEmpty()) saveServiceManifest();
                        deleteRecursive(trashRoot);
                        return getString(R.string.mj_restored);
                    }
                });
            }
        });
        sb.addCallback(new Snackbar.Callback() {
            @Override
            public void onDismissed(Snackbar transientBottomBar, int event) {
                if (event != DISMISS_EVENT_ACTION) purgeTrashAsync(trashRoot);
            }
        });
        sb.show();
    }

    private void purgeTrashAsync(final File dir) {
        try {
            io.execute(new Runnable() {
                @Override
                public void run() {
                    deleteRecursive(dir);
                }
            });
        } catch (RejectedExecutionException ignored) {
        }
    }

    // ------------------------------------------------------------------ move

    private void showMoveDialog(final List<Entry> items) {
        if (busy) return;
        List<File> all = new ArrayList<File>();
        all.add(rootDir);
        collectDirs(rootDir, all);
        final List<File> targets = new ArrayList<File>();
        for (int i = 0; i < all.size(); i++) {
            File d = all.get(i);
            boolean ok = true;
            for (int k = 0; k < items.size(); k++) {
                Entry e = items.get(k);
                if (e.dir && isSameOrChild(d, e.file)) ok = false;
            }
            if (ok) targets.add(d);
        }
        String[] labels = new String[targets.size()];
        for (int i = 0; i < targets.size(); i++) {
            File d = targets.get(i);
            String pkg = pkgForDir(d);
            if (pkg.length() == 0) pkg = getString(R.string.mj_default_package);
            boolean isRoot = d.getAbsolutePath().equals(rootDir.getAbsolutePath());
            labels[i] = isRoot ? getString(R.string.mj_root_suffix, pkg) : pkg;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.mj_move_to)
                .setItems(labels, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        moveEntries(items, targets.get(which));
                    }
                })
                .setNegativeButton(R.string.mj_cancel, null)
                .show();
    }

    private void moveEntries(final List<Entry> items, final File target) {
        runJob(new Job() {
            @Override
            public String run() throws Exception {
                int moved = 0;
                int skipped = 0;
                for (int i = 0; i < items.size(); i++) {
                    Entry e = items.get(i);
                    File dst = new File(target, e.name);
                    File parent = e.file.getParentFile();
                    boolean sameParent = parent != null
                            && parent.getAbsolutePath().equals(target.getAbsolutePath());
                    if (sameParent || dst.exists() || (e.dir && isSameOrChild(target, e.file))) {
                        skipped++;
                        continue;
                    }
                    Map<String, String> names = gatherNames(e.file);
                    if (!e.file.renameTo(dst)) {
                        copyRecursive(e.file, dst);
                        FileUtil.deleteFile(e.path);
                    }
                    rewritePackages(dst);
                    retargetManifest(names, dst);
                    moved++;
                }
                String msg = getString(R.string.mj_moved, moved);
                if (skipped > 0) msg += " \u00B7 " + getString(R.string.mj_skipped, skipped);
                if (moved > 0) msg += "\n" + getString(R.string.mj_move_note);
                return msg;
            }
        });
    }

    // ------------------------------------------------------------------ properties

    private void showInfoDialog(Entry e) {
        StringBuilder sb = new StringBuilder();
        DateFormat df = DateFormat.getDateTimeInstance();
        sb.append(getString(R.string.mj_prop_name)).append(": ").append(e.name).append('\n');
        sb.append(getString(R.string.mj_prop_type)).append(": ")
                .append(getString(e.dir ? R.string.mj_prop_folder : R.string.mj_prop_file)).append('\n');
        sb.append(getString(R.string.mj_prop_path)).append(": ").append(e.path).append('\n');
        if (e.fullName != null) {
            sb.append(getString(R.string.mj_prop_class)).append(": ").append(e.fullName).append('\n');
        }
        if (e.dir) {
            long[] st = new long[3];
            folderStats(e.file, st);
            sb.append(getString(R.string.mj_prop_contents)).append(": ")
                    .append(getString(R.string.mj_prop_contents_value, (int) st[0], (int) st[1]))
                    .append('\n');
            sb.append(getString(R.string.mj_prop_size)).append(": ")
                    .append(Formatter.formatFileSize(this, st[2])).append('\n');
        } else {
            sb.append(getString(R.string.mj_prop_size)).append(": ")
                    .append(Formatter.formatFileSize(this, e.size))
                    .append(" (").append(e.size).append(" B)\n");
            if ((e.java || e.kotlin) && e.size < 2 * 1024 * 1024) {
                sb.append(getString(R.string.mj_prop_lines)).append(": ")
                        .append(countLines(FileUtil.readFile(e.path))).append('\n');
            }
        }
        sb.append(getString(R.string.mj_prop_modified)).append(": ")
                .append(df.format(new Date(e.modified))).append('\n');
        if (e.java || e.kotlin) {
            String m = e.activity ? getString(R.string.mj_badge_activity)
                    : (e.service ? getString(R.string.mj_badge_service)
                    : getString(R.string.mj_prop_none));
            sb.append(getString(R.string.mj_prop_manifest)).append(": ").append(m).append('\n');
        }
        showTextDialog(e.name, sb.toString());
    }

    private void showTextDialog(CharSequence title, CharSequence text) {
        View v = LayoutInflater.from(this).inflate(R.layout.manage_java_dialog_text, null);
        ((TextView) v.findViewById(R.id.mj_text)).setText(text);
        new MaterialAlertDialogBuilder(this)
                .setTitle(title)
                .setView(v)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    private static int countLines(String s) {
        if (s == null || s.length() == 0) return 0;
        int n = 1;
        for (int i = 0; i < s.length(); i++) if (s.charAt(i) == '\n') n++;
        return n;
    }

    private static void folderStats(File dir, long[] out) {
        File[] list = dir.listFiles();
        if (list == null) return;
        for (int i = 0; i < list.length; i++) {
            if (list[i].isDirectory()) {
                out[1]++;
                folderStats(list[i], out);
            } else {
                out[0]++;
                out[2] += list[i].length();
            }
        }
    }

    // ------------------------------------------------------------------ refactor

    private void showRefactorDialog() {
        if (busy) return;
        View body = LayoutInflater.from(this).inflate(R.layout.manage_java_dialog_refactor, null);
        final TextInputLayout oldLayout = body.findViewById(R.id.mj_old_layout);
        final TextInputLayout newLayout = body.findViewById(R.id.mj_new_layout);
        final TextInputEditText oldEdit = body.findViewById(R.id.mj_old_edit);
        final TextInputEditText newEdit = body.findViewById(R.id.mj_new_edit);
        final MaterialSwitch dry = body.findViewById(R.id.mj_dry_run);
        final TextView preview = body.findViewById(R.id.mj_preview_text);

        String cur = pkgForDir(currentDir);
        oldEdit.setText(cur);
        newEdit.setText(cur);

        final AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.mj_refactor_title)
                .setView(body)
                .setNegativeButton(R.string.mj_cancel, null)
                .setNeutralButton(R.string.mj_preview, null)
                .setPositiveButton(R.string.mj_run, null)
                .create();
        dialog.show();

        final View.OnClickListener previewClick = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String o = String.valueOf(oldEdit.getText()).trim();
                final String n = String.valueOf(newEdit.getText()).trim();
                if (!validPackages(oldLayout, newLayout, o, n)) return;
                preview.setVisibility(View.VISIBLE);
                preview.setText(R.string.mj_loading);
                try {
                    io.execute(new Runnable() {
                        @Override
                        public void run() {
                            final String text = buildPreview(o, n);
                            handler.post(new Runnable() {
                                @Override
                                public void run() {
                                    if (!isFinishing()) preview.setText(text);
                                }
                            });
                        }
                    });
                } catch (RejectedExecutionException ignored) {
                }
            }
        };
        dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(previewClick);

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String o = String.valueOf(oldEdit.getText()).trim();
                final String n = String.valueOf(newEdit.getText()).trim();
                if (!validPackages(oldLayout, newLayout, o, n)) return;
                final boolean isDry = dry.isChecked();
                dialog.dismiss();
                if (isDry) {
                    startRefactor(o, n, true);
                } else {
                    new MaterialAlertDialogBuilder(ManageJavaActivity.this)
                            .setTitle(R.string.mj_refactor_title)
                            .setMessage(R.string.mj_refactor_confirm)
                            .setNegativeButton(R.string.mj_cancel, null)
                            .setPositiveButton(R.string.mj_run, new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface d, int w) {
                                    startRefactor(o, n, false);
                                }
                            })
                            .show();
                }
            }
        });
    }

    private boolean validPackages(TextInputLayout oldLayout, TextInputLayout newLayout,
                                  String o, String n) {
        oldLayout.setError(null);
        newLayout.setError(null);
        if (!PACKAGE_NAME.matcher(o).matches()) {
            oldLayout.setError(getString(R.string.mj_refactor_invalid));
            return false;
        }
        if (!PACKAGE_NAME.matcher(n).matches()) {
            newLayout.setError(getString(R.string.mj_refactor_invalid));
            return false;
        }
        if (o.equals(n)) {
            newLayout.setError(getString(R.string.mj_refactor_same));
            return false;
        }
        return true;
    }

    private String buildPreview(String oldPkg, String newPkg) {
        List<File> sources = new ArrayList<File>();
        collectSources(rootDir, sources);
        StringBuilder lines = new StringBuilder();
        int declares = 0;
        int refs = 0;
        String rootPath = rootDir.getAbsolutePath();
        for (int i = 0; i < sources.size(); i++) {
            File f = sources.get(i);
            String content = FileUtil.readFile(f.getAbsolutePath());
            Matcher m = PACKAGE_PATTERN.matcher(content);
            boolean decl = false;
            if (m.find()) {
                String p = m.group(1);
                decl = p.equals(oldPkg) || p.startsWith(oldPkg + ".");
            }
            boolean ref = !decl && (content.contains("import " + oldPkg + ".")
                    || content.contains("import " + oldPkg + ";"));
            if (decl || ref) {
                if (decl) declares++;
                else refs++;
                String rel = f.getAbsolutePath().substring(Math.min(rootPath.length() + 1,
                        f.getAbsolutePath().length()));
                lines.append("  ").append(rel).append("  [")
                        .append(getString(decl ? R.string.mj_refactor_declares
                                : R.string.mj_refactor_imports)).append("]\n");
            }
        }
        StringBuilder out = new StringBuilder();
        out.append(oldPkg).append("  ->  ").append(newPkg).append("\n\n");
        if (declares + refs == 0) {
            out.append(getString(R.string.mj_refactor_nothing));
        } else {
            out.append(getString(R.string.mj_refactor_preview_header, declares, refs))
                    .append("\n\n").append(lines);
        }
        return out.toString();
    }

    private void startRefactor(final String oldPkg, final String newPkg, final boolean dry) {
        if (busy) return;
        busy = true;
        updateProgress();
        final String projectRoot = fpu.getPathJava(scId);
        try {
            io.execute(new Runnable() {
                @Override
                public void run() {
                    String text;
                    int fixed = 0;
                    try {
                        AdvancedRefactor refactor = new AdvancedRefactor(dry);
                        AdvancedRefactor.PackageRenameResult result =
                                refactor.renamePackage(projectRoot, oldPkg, newPkg);
                        text = String.valueOf(result);
                        if (!dry) fixed = fixManifestsAfterRefactor(oldPkg, newPkg);
                    } catch (Throwable t) {
                        text = getString(R.string.mj_error, String.valueOf(t.getMessage()));
                    }
                    final String fText = text + (fixed > 0
                            ? "\n\n" + getString(R.string.mj_refactor_manifest_fixed, fixed) : "");
                    handler.post(new Runnable() {
                        @Override
                        public void run() {
                            busy = false;
                            updateProgress();
                            if (isFinishing()) return;
                            showTextDialog(getString(dry ? R.string.mj_refactor_dry_results
                                    : R.string.mj_refactor_done), fText);
                            if (!dry) {
                                updateBreadcrumb();
                                reload();
                            }
                        }
                    });
                }
            });
        } catch (RejectedExecutionException e) {
            busy = false;
            updateProgress();
        }
    }

    /**
     * After a package rename the manifest still lists old class names. Only entries whose
     * renamed class really exists on disk are rewritten, so nothing is guessed.
     */
    private int fixManifestsAfterRefactor(String oldPkg, String newPkg) {
        List<File> sources = new ArrayList<File>();
        collectSources(rootDir, sources);
        Set<String> existing = new HashSet<String>();
        for (int i = 0; i < sources.size(); i++) existing.add(fullNameOf(sources.get(i)));

        int fixed = fixList(frc.getJavaManifestList(), existing, oldPkg, newPkg);
        if (fixed > 0) saveActivityManifest();
        int fixedSvc = fixList(frc.getServiceManifestList(), existing, oldPkg, newPkg);
        if (fixedSvc > 0) saveServiceManifest();
        return fixed + fixedSvc;
    }

    private static int fixList(List<String> list, Set<String> existing, String oldPkg, String newPkg) {
        int fixed = 0;
        for (int i = 0; i < list.size(); i++) {
            String entry = list.get(i);
            if (existing.contains(entry)) continue;
            if (entry.startsWith(oldPkg + ".")) {
                String candidate = newPkg + entry.substring(oldPkg.length());
                if (existing.contains(candidate)) {
                    list.set(i, candidate);
                    fixed++;
                }
            }
        }
        return fixed;
    }

    // ------------------------------------------------------------------ jobs

    private void runJob(Job job) {
        runJob(job, null);
    }

    private void runJob(final Job job, final Done done) {
        if (busy) return;
        busy = true;
        updateProgress();
        try {
            io.execute(new Runnable() {
                @Override
                public void run() {
                    String msg;
                    boolean ok = true;
                    try {
                        msg = job.run();
                    } catch (Throwable t) {
                        ok = false;
                        msg = getString(R.string.mj_error, String.valueOf(t.getMessage()));
                    }
                    final String fMsg = msg;
                    final boolean fOk = ok;
                    handler.post(new Runnable() {
                        @Override
                        public void run() {
                            busy = false;
                            updateProgress();
                            if (isFinishing()) return;
                            selected.clear();
                            applyToolbarState();
                            if (done != null) done.onDone(fMsg, fOk);
                            else if (fMsg != null) snack(fMsg);
                            reload();
                        }
                    });
                }
            });
        } catch (RejectedExecutionException e) {
            busy = false;
            updateProgress();
        }
    }

    // ------------------------------------------------------------------ package / manifest helpers

    private String pkgForDir(File dir) {
        String rootPath = rootDir.getAbsolutePath();
        String p = dir.getAbsolutePath();
        String rel = "";
        if (p.length() > rootPath.length() && p.startsWith(rootPath)) {
            rel = p.substring(rootPath.length() + 1).replace(File.separatorChar, '.');
        }
        if (rel.length() == 0) return pkgName;
        return pkgName.length() == 0 ? rel : pkgName + "." + rel;
    }

    private static boolean isSource(String name) {
        String l = name.toLowerCase(Locale.ROOT);
        return l.endsWith(".java") || l.endsWith(".kt");
    }

    private static void collectSources(File f, List<File> out) {
        if (f.isDirectory()) {
            File[] list = f.listFiles();
            if (list != null) for (int i = 0; i < list.length; i++) collectSources(list[i], out);
        } else if (isSource(f.getName())) {
            out.add(f);
        }
    }

    private static void collectDirs(File dir, List<File> out) {
        File[] list = dir.listFiles();
        if (list == null) return;
        Arrays.sort(list);
        for (int i = 0; i < list.length; i++) {
            if (list[i].isDirectory()) {
                out.add(list[i]);
                collectDirs(list[i], out);
            }
        }
    }

    /** oldFullName -> path relative to the item itself ("" when the item is the file). */
    private Map<String, String> gatherNames(File item) {
        Map<String, String> map = new LinkedHashMap<String, String>();
        List<File> sources = new ArrayList<File>();
        collectSources(item, sources);
        String base = item.getAbsolutePath();
        for (int i = 0; i < sources.size(); i++) {
            File f = sources.get(i);
            String rel = f.getAbsolutePath().equals(base) ? "" : f.getAbsolutePath().substring(base.length() + 1);
            map.put(fullNameOf(f), rel);
        }
        return map;
    }

    private void retargetManifest(Map<String, String> names, File newItem) {
        boolean actChanged = false;
        boolean svcChanged = false;
        for (Map.Entry<String, String> en : names.entrySet()) {
            File nf = en.getValue().length() == 0 ? newItem : new File(newItem, en.getValue());
            if (!nf.exists()) continue;
            String newFull = fullNameOf(nf);
            if (newFull.equals(en.getKey())) continue;
            actChanged |= replaceInList(frc.getJavaManifestList(), en.getKey(), newFull);
            svcChanged |= replaceInList(frc.getServiceManifestList(), en.getKey(), newFull);
        }
        if (actChanged) saveActivityManifest();
        if (svcChanged) saveServiceManifest();
    }

    private static boolean replaceInList(List<String> list, String oldV, String newV) {
        int i = list.indexOf(oldV);
        if (i < 0) return false;
        if (list.contains(newV)) list.remove(i);
        else list.set(i, newV);
        return true;
    }

    /** Makes every .java/.kt below f declare the package that matches its folder. */
    private void rewritePackages(File f) {
        List<File> sources = new ArrayList<File>();
        collectSources(f, sources);
        for (int i = 0; i < sources.size(); i++) {
            File s = sources.get(i);
            String pkg = pkgForDir(s.getParentFile());
            String content = FileUtil.readFile(s.getAbsolutePath());
            String out = withPackage(content, pkg, s.getName().toLowerCase(Locale.ROOT).endsWith(".kt"));
            if (!out.equals(content)) FileUtil.writeFile(s.getAbsolutePath(), out);
        }
    }

    private static String withPackage(String content, String pkg, boolean kt) {
        if (content == null) content = "";
        if (pkg == null || pkg.length() == 0) return content;
        Matcher m = PACKAGE_PATTERN.matcher(content);
        if (m.find()) {
            return content.substring(0, m.start(1)) + pkg + content.substring(m.end(1));
        }
        return pkgLine(pkg, kt) + content;
    }

    private static String renameWord(String content, String oldWord, String newWord) {
        if (content == null) return "";
        return Pattern.compile("\\b" + Pattern.quote(oldWord) + "\\b").matcher(content)
                .replaceAll(Matcher.quoteReplacement(newWord));
    }

    private static String fullNameOf(File f) {
        String base = stripExt(f.getName());
        Matcher m = PACKAGE_PATTERN.matcher(readHead(f, 8192));
        if (m.find()) return m.group(1) + "." + base;
        return base;
    }

    // ------------------------------------------------------------------ low level helpers

    private static String stripExt(String name) {
        int i = name.lastIndexOf('.');
        return i > 0 ? name.substring(0, i) : name;
    }

    private static String extWithDot(String name) {
        int i = name.lastIndexOf('.');
        return i > 0 ? name.substring(i) : "";
    }

    private static String extOf(String name) {
        return extWithDot(name).toLowerCase(Locale.ROOT);
    }

    private static boolean isIdentifier(String s) {
        if (s == null || s.length() == 0) return false;
        if (!Character.isJavaIdentifierStart(s.charAt(0))) return false;
        for (int i = 1; i < s.length(); i++) {
            if (!Character.isJavaIdentifierPart(s.charAt(i))) return false;
        }
        return !KEYWORDS.contains(s);
    }

    private static boolean isSameOrChild(File child, File parent) {
        String c = child.getAbsolutePath() + "/";
        String p = parent.getAbsolutePath() + "/";
        return c.startsWith(p);
    }

    private static String readHead(File f, int max) {
        InputStream in = null;
        try {
            in = new FileInputStream(f);
            byte[] buf = new byte[max];
            int total = 0;
            int r;
            while (total < max && (r = in.read(buf, total, max - total)) > 0) total += r;
            return total <= 0 ? "" : new String(buf, 0, total, "UTF-8");
        } catch (IOException e) {
            return "";
        } finally {
            closeQuietly(in);
        }
    }

    private static void copyRecursive(File src, File dst) throws IOException {
        if (src.isDirectory()) {
            if (!dst.exists() && !dst.mkdirs()) throw new IOException("mkdir " + dst);
            File[] list = src.listFiles();
            if (list != null) {
                for (int i = 0; i < list.length; i++) {
                    copyRecursive(list[i], new File(dst, list[i].getName()));
                }
            }
            return;
        }
        File parent = dst.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();
        InputStream in = null;
        OutputStream out = null;
        try {
            in = new FileInputStream(src);
            out = new FileOutputStream(dst);
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        } finally {
            closeQuietly(in);
            closeQuietly(out);
        }
        dst.setLastModified(src.lastModified());
    }

    private static void deleteRecursive(File f) {
        if (f == null || !f.exists()) return;
        if (f.isDirectory()) {
            File[] list = f.listFiles();
            if (list != null) for (int i = 0; i < list.length; i++) deleteRecursive(list[i]);
        }
        f.delete();
    }

    private static void closeQuietly(Closeable c) {
        if (c == null) return;
        try {
            c.close();
        } catch (IOException ignored) {
        }
    }

    private void copyToClipboard(String text) {
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("text", text));
    }

    private void snack(String msg) {
        Snackbar s = Snackbar.make(root, msg, Snackbar.LENGTH_SHORT);
        if (fab.getVisibility() == View.VISIBLE) s.setAnchorView(fab);
        s.show();
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
