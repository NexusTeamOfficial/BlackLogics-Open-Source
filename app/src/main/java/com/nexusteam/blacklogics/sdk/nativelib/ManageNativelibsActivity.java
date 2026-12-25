package com.nexusteam.sdk.nativelib;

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
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.color.DynamicColors;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import com.nexusteam.blacklogics.R;
import com.nexusteam.blacklogics.lib.language.LanguageManager;
import com.nexusteam.blacklogics.utils.FilePathUtil;
import com.nexusteam.blacklogics.utils.FileUtil;
import com.nexusteam.internal.StringResourceManager;
import com.nexusteam.sdk.util.Helper;
import com.nexusteam.sdk.util.UniversalFilePicker;

import java.io.Closeable;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.security.MessageDigest;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.regex.Pattern;

/**
 * Material 3 manager for the project's native_libs/ folder (one folder per ABI, .so files inside).
 *
 * Intent extra: "sc_id" (project id).
 * Theme: @style/Theme.AppCompatManager (Material 3 DayNight, NoActionBar).
 * Pure Java 7: no lambdas, no method references, no streams.
 *
 * Every .so is inspected (ELF header): architecture and word size are shown on the row and a
 * library that sits in the wrong ABI folder gets a warning badge.
 */
public class ManageNativelibsActivity extends AppCompatActivity {

    private static final boolean USE_DYNAMIC_COLORS = true;

    private static final String EXTRA_SC_ID = "sc_id";
    private static final String STATE_PATH = "state_path";

    private static final String PREFS = "manage_nativelibs_prefs";
    private static final String PREF_SORT = "sort_by";
    private static final String PREF_DESC = "sort_desc";
    private static final String PREF_FOLDERS_FIRST = "folders_first";
    private static final String PREF_SEARCH_ALL = "search_all";

    private static final int SORT_NAME = 0;
    private static final int SORT_DATE = 1;
    private static final int SORT_SIZE = 2;
    private static final int SORT_ARCH = 3;

    private static final int F_ALL = 0;
    private static final int F_ARM = 1;
    private static final int F_X86 = 2;
    private static final int F_ISSUES = 3;

    private static final int ELF_NONE = 0;      // not inspected (directory / non .so)
    private static final int ELF_OK = 1;
    private static final int ELF_INVALID = 2;

    private static final int EM_386 = 3;
    private static final int EM_MIPS = 8;
    private static final int EM_ARM = 40;
    private static final int EM_X86_64 = 62;
    private static final int EM_AARCH64 = 183;

    private static final int MAX_SEARCH_RESULTS = 1000;
    private static final int SEARCH_DEBOUNCE_MS = 250;
    private static final int UNDO_DURATION_MS = 6000;
    private static final long HASH_LIMIT = 128L * 1024 * 1024;

    private static final Pattern FOLDER_NAME = Pattern.compile("[A-Za-z0-9_\\-]+");

    private static final String[] ABI_FOLDERS = {
            "armeabi", "armeabi-v7a", "arm64-v8a", "x86", "x86_64"};

    // ------------------------------------------------------------------ model

    private static class Entry {
        File file;
        String path;
        String name;
        boolean dir;
        long size;          // for folders: total size of the files directly inside
        long modified;
        int children;
        int elf = ELF_NONE;
        int bits;
        int machine;
        boolean mismatch;
        String where;       // relative parent folder (subfolder search results only)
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

    private String numProj;
    private FilePathUtil fpu;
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
    private int emptyActionMode;   // 0 = main action (new folder / import), 1 = clear filters

    private int cSurfaceHigh;
    private int cSelected;
    private int cSecondaryContainer;
    private int cOnSecondaryContainer;
    private int cErrorContainer;
    private int cOnErrorContainer;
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

        numProj = getIntent().getStringExtra(EXTRA_SC_ID);
        if (numProj == null) numProj = "";

        Helper.fixFileprovider();
        fpu = new FilePathUtil();
        rootDir = new File(fpu.getPathNativelibs(numProj));
        ensureAbiDirs();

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

        setContentView(R.layout.manage_nativelibs);

        cSurfaceHigh = MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorSurfaceContainerHigh, 0xFFEEEEEE);
        cSecondaryContainer = MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorSecondaryContainer, 0xFFDDDDDD);
        cOnSecondaryContainer = MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorOnSecondaryContainer, 0xFF1D192B);
        cErrorContainer = MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorErrorContainer, 0xFFF9DEDC);
        cOnErrorContainer = MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorOnErrorContainer, 0xFF410E0B);
        cSelected = cSecondaryContainer;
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
                if (id == R.id.nl_chip_arm) filter = F_ARM;
                else if (id == R.id.nl_chip_x86) filter = F_X86;
                else if (id == R.id.nl_chip_issues) filter = F_ISSUES;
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
                mainAction();
            }
        });

        emptyAction.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (emptyActionMode == 1) clearFilters();
                else mainAction();
            }
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                handleBack();
            }
        });

        purgeTrashAsync(new File(getCacheDir(), "nl_trash"));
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

    private void ensureAbiDirs() {
        String base = fpu.getPathNativelibs(numProj);
        if (FileUtil.isExistFile(base)) return;
        FileUtil.makeDir(base);
        FileUtil.makeDir(base + "/armeabi");
        FileUtil.makeDir(base + "/armeabi-v7a");
        FileUtil.makeDir(base + "/arm64-v8a");
        FileUtil.makeDir(base + "/x86");
    }

    private boolean isRoot(File dir) {
        return dir.getAbsolutePath().equals(rootDir.getAbsolutePath());
    }

    /** Root: create an ABI folder. Inside a folder: import libraries. */
    private void mainAction() {
        if (isRoot(currentDir)) showCreateFolderDialog();
        else showImportPicker();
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
        if (!isRoot(currentDir)) {
            File p = currentDir.getParentFile();
            navigateTo(p != null ? p : rootDir);
            return;
        }
        finish();
    }

    // ------------------------------------------------------------------ menu

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.manage_nativelibs_menu, menu);
        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        boolean sel = !selected.isEmpty();
        menu.setGroupVisible(R.id.nl_group_normal, !sel);
        menu.setGroupVisible(R.id.nl_group_selection, sel);
        MenuItem imp = menu.findItem(R.id.nl_action_import);
        if (imp != null) imp.setVisible(!sel && !isRoot(currentDir));

        int sortId = R.id.nl_sort_name;
        if (sortBy == SORT_DATE) sortId = R.id.nl_sort_date;
        else if (sortBy == SORT_SIZE) sortId = R.id.nl_sort_size;
        else if (sortBy == SORT_ARCH) sortId = R.id.nl_sort_arch;
        MenuItem si = menu.findItem(sortId);
        if (si != null) si.setChecked(true);
        MenuItem desc = menu.findItem(R.id.nl_sort_desc);
        if (desc != null) desc.setChecked(sortDesc);
        MenuItem ff = menu.findItem(R.id.nl_action_folders_first);
        if (ff != null) ff.setChecked(foldersFirst);
        MenuItem sa = menu.findItem(R.id.nl_action_search_all);
        if (sa != null) sa.setChecked(searchAll);
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nl_action_search) {
            setSearchVisible(searchLayout.getVisibility() != View.VISIBLE);
        } else if (id == R.id.nl_action_import) {
            showImportPicker();
        } else if (id == R.id.nl_sort_name) {
            setSort(SORT_NAME);
        } else if (id == R.id.nl_sort_date) {
            setSort(SORT_DATE);
        } else if (id == R.id.nl_sort_size) {
            setSort(SORT_SIZE);
        } else if (id == R.id.nl_sort_arch) {
            setSort(SORT_ARCH);
        } else if (id == R.id.nl_sort_desc) {
            sortDesc = !sortDesc;
            savePrefs();
            resortAndRefresh();
        } else if (id == R.id.nl_action_folders_first) {
            foldersFirst = !foldersFirst;
            savePrefs();
            resortAndRefresh();
        } else if (id == R.id.nl_action_search_all) {
            searchAll = !searchAll;
            savePrefs();
            if (query.length() > 0) reload();
        } else if (id == R.id.nl_action_refresh) {
            reload();
        } else if (id == R.id.nl_action_select_all) {
            for (int i = 0; i < shown.size(); i++) selected.add(shown.get(i).path);
            onSelectionChanged();
        } else if (id == R.id.nl_action_move_sel) {
            List<Entry> items = selectedEntries();
            if (!items.isEmpty()) showAbiPicker(items, true);
        } else if (id == R.id.nl_action_delete_sel) {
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
        chipGroup.check(R.id.nl_chip_all);
        if (searchLayout.getVisibility() == View.VISIBLE) setSearchVisible(false);
        else applyFilter();
    }

    // ------------------------------------------------------------------ toolbar state

    private String relPath(File dir) {
        String r = rootDir.getAbsolutePath();
        String p = dir.getAbsolutePath();
        String rel = p.length() > r.length() ? p.substring(r.length() + 1) : "";
        return rel.length() == 0 ? rootDir.getName() : rootDir.getName() + "/" + rel;
    }

    private String subtitle() {
        int libs = 0;
        for (int i = 0; i < shown.size(); i++) if (!shown.get(i).dir) libs++;
        String count = isRoot(currentDir)
                ? getResources().getQuantityString(R.plurals.nl_items, shown.size(), shown.size())
                : getResources().getQuantityString(R.plurals.nl_libs, libs, libs);
        return relPath(currentDir) + " \u00B7 " + count;
    }

    private void applyToolbarState() {
        ActionBar ab = getSupportActionBar();
        if (ab == null) return;
        if (selected.isEmpty()) {
            ab.setTitle(StringResourceManager.a().a((Context) this, R.string.ui_native_library_manager));
            ab.setSubtitle(subtitle());
            toolbar.setNavigationIcon(R.drawable.ic_appcompat_arrow_back);
            fab.setText(isRoot(currentDir) ? R.string.nl_new_folder : R.string.nl_import_fab);
            if (!busy) fab.show();
        } else {
            ab.setTitle(getString(R.string.nl_selected, selected.size()));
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
        while (d != null) {
            chain.add(0, d);
            if (isRoot(d)) break;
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
            chip.setText(f.getName());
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
        while (!currentDir.isDirectory() && !isRoot(currentDir)) {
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
        final int by = sortBy;
        final boolean desc = sortDesc;
        final boolean ff = foldersFirst;

        try {
            io.execute(new Runnable() {
                @Override
                public void run() {
                    final List<Entry> result = new ArrayList<Entry>();
                    scanInto(dir, dir, recursive, q, result);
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

    private void scanInto(File base, File dir, boolean recursive, String q, List<Entry> out) {
        File[] files = dir.listFiles();
        if (files == null) return;
        for (int i = 0; i < files.length; i++) {
            if (out.size() >= MAX_SEARCH_RESULTS) return;
            File f = files[i];
            boolean match = q.length() == 0
                    || f.getName().toLowerCase(Locale.ROOT).contains(q);
            if (match) out.add(makeEntry(base, f));
            if (recursive && f.isDirectory()) scanInto(base, f, recursive, q, out);
        }
    }

    private Entry makeEntry(File base, File f) {
        Entry e = new Entry();
        e.file = f;
        e.path = f.getAbsolutePath();
        e.name = f.getName();
        e.dir = f.isDirectory();
        e.modified = f.lastModified();
        if (e.dir) {
            File[] kids = f.listFiles();
            if (kids != null) {
                e.children = kids.length;
                for (int i = 0; i < kids.length; i++) if (kids[i].isFile()) e.size += kids[i].length();
            }
        } else {
            e.size = f.length();
            if (e.name.toLowerCase(Locale.ROOT).endsWith(".so")) inspectElf(f, e);
        }
        File parent = f.getParentFile();
        String basePath = base.getAbsolutePath();
        if (parent != null && parent.getAbsolutePath().length() > basePath.length()) {
            e.where = parent.getAbsolutePath().substring(basePath.length() + 1);
        }
        return e;
    }

    /** Reads the 20 byte ELF header: class (32/64 bit), endianness and e_machine. */
    private void inspectElf(File f, Entry e) {
        byte[] h = new byte[20];
        InputStream in = null;
        int n = 0;
        try {
            in = new FileInputStream(f);
            int r;
            while (n < h.length && (r = in.read(h, n, h.length - n)) > 0) n += r;
        } catch (IOException ex) {
            n = 0;
        } finally {
            closeQuietly(in);
        }
        boolean magic = n >= 20 && h[0] == 0x7F && h[1] == 'E' && h[2] == 'L' && h[3] == 'F';
        if (!magic) {
            e.elf = ELF_INVALID;
            return;
        }
        e.elf = ELF_OK;
        e.bits = h[4] == 2 ? 64 : 32;
        boolean little = h[5] != 2;
        e.machine = little ? ((h[18] & 0xFF) | ((h[19] & 0xFF) << 8))
                : (((h[18] & 0xFF) << 8) | (h[19] & 0xFF));
        File parent = f.getParentFile();
        File grand = parent == null ? null : parent.getParentFile();
        if (grand != null && grand.getAbsolutePath().equals(rootDir.getAbsolutePath())) {
            e.mismatch = !compatible(parent.getName(), e.machine);
        }
    }

    /** Unknown folder names are never flagged. */
    private static boolean compatible(String folder, int machine) {
        if (folder.equals("armeabi") || folder.equals("armeabi-v7a")) return machine == EM_ARM;
        if (folder.equals("arm64-v8a")) return machine == EM_AARCH64;
        if (folder.equals("x86")) return machine == EM_386;
        if (folder.equals("x86_64")) return machine == EM_X86_64;
        return true;
    }

    private static String archLabel(int machine) {
        switch (machine) {
            case EM_ARM:
                return "ARM";
            case EM_AARCH64:
                return "ARM64";
            case EM_386:
                return "x86";
            case EM_X86_64:
                return "x86_64";
            case EM_MIPS:
                return "MIPS";
            default:
                return "machine " + machine;
        }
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
                } else if (by == SORT_ARCH) {
                    r = archLabel(a.machine).compareTo(archLabel(b.machine));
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
            case F_ARM:
                return e.elf == ELF_OK && (e.machine == EM_ARM || e.machine == EM_AARCH64);
            case F_X86:
                return e.elf == ELF_OK && (e.machine == EM_386 || e.machine == EM_X86_64);
            case F_ISSUES:
                return e.elf == ELF_INVALID || e.mismatch;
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
            emptyTitle.setText(R.string.nl_no_results_title);
            emptyMessage.setText(R.string.nl_no_results_msg);
            emptyAction.setText(R.string.nl_clear_filters);
            emptyActionMode = 1;
        } else if (isRoot(currentDir)) {
            emptyTitle.setText(R.string.nl_empty_root_title);
            emptyMessage.setText(R.string.nl_empty_root_msg);
            emptyAction.setText(R.string.nl_new_folder);
            emptyActionMode = 0;
        } else {
            emptyTitle.setText(R.string.nl_empty_title);
            emptyMessage.setText(R.string.nl_empty_msg);
            emptyAction.setText(R.string.nl_import_fab);
            emptyActionMode = 0;
        }
    }

    // ------------------------------------------------------------------ adapter

    private class EntryHolder extends RecyclerView.ViewHolder {
        final MaterialCardView card;
        final ImageView icon;
        final TextView title;
        final TextView meta;
        final TextView badge;
        final ImageView more;

        EntryHolder(View v) {
            super(v);
            card = (MaterialCardView) v;
            icon = v.findViewById(R.id.icon);
            title = v.findViewById(R.id.title);
            meta = v.findViewById(R.id.meta);
            badge = v.findViewById(R.id.badge);
            more = v.findViewById(R.id.more);
        }
    }

    private class EntryAdapter extends RecyclerView.Adapter<EntryHolder> {

        @NonNull
        @Override
        public EntryHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.manage_nativelibs_item, parent, false);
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
                h.icon.setPadding(0, 0, 0, 0);
                h.icon.setImageResource(R.drawable.ic_folder_48dp);
            } else {
                h.icon.setPadding(dp(6), dp(6), dp(6), dp(6));
                h.icon.setImageResource(R.drawable.file_96);
            }

            CharSequence meta;
            if (e.dir) {
                meta = getResources().getQuantityString(R.plurals.nl_libs, e.children, e.children)
                        + " \u00B7 " + Formatter.formatShortFileSize(ManageNativelibsActivity.this, e.size);
            } else {
                meta = Formatter.formatShortFileSize(ManageNativelibsActivity.this, e.size) + " \u00B7 "
                        + DateUtils.getRelativeTimeSpanString(e.modified, System.currentTimeMillis(),
                        DateUtils.MINUTE_IN_MILLIS, DateUtils.FORMAT_ABBREV_RELATIVE);
            }
            if (e.where != null) meta = e.where + " \u00B7 " + meta;
            h.meta.setText(meta);

            if (e.elf == ELF_INVALID) {
                showBadge(h.badge, getString(R.string.nl_badge_not_elf), true);
            } else if (e.elf == ELF_OK) {
                String label = archLabel(e.machine) + " \u00B7 " + e.bits;
                showBadge(h.badge, e.mismatch
                        ? getString(R.string.nl_badge_mismatch, archLabel(e.machine)) : label, e.mismatch);
            } else {
                h.badge.setVisibility(View.GONE);
            }

            h.more.setVisibility(selected.isEmpty() ? View.VISIBLE : View.INVISIBLE);
        }

        @Override
        public int getItemCount() {
            return shown.size();
        }
    }

    private void showBadge(TextView badge, String text, boolean error) {
        badge.setVisibility(View.VISIBLE);
        badge.setText(text);
        ViewCompat.setBackgroundTintList(badge,
                ColorStateList.valueOf(error ? cErrorContainer : cSecondaryContainer));
        badge.setTextColor(error ? cOnErrorContainer : cOnSecondaryContainer);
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
        if (!selected.isEmpty()) toggleSelect(e);
        else if (e.dir) navigateTo(e.file);
        else showInfoDialog(e);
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
        pm.inflate(R.menu.manage_nativelibs_item_menu);
        Menu m = pm.getMenu();
        m.findItem(R.id.nl_item_copy_to).setVisible(!e.dir);
        m.findItem(R.id.nl_item_move).setVisible(!e.dir);
        m.findItem(R.id.nl_item_share).setVisible(!e.dir);

        pm.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                int id = item.getItemId();
                List<Entry> one = new ArrayList<Entry>();
                one.add(e);
                if (id == R.id.nl_item_rename) {
                    showRenameDialog(e);
                } else if (id == R.id.nl_item_copy_to) {
                    showAbiPicker(one, false);
                } else if (id == R.id.nl_item_move) {
                    showAbiPicker(one, true);
                } else if (id == R.id.nl_item_copy_path) {
                    copyToClipboard(e.path);
                    snack(getString(R.string.nl_copied));
                } else if (id == R.id.nl_item_share) {
                    shareFile(e);
                } else if (id == R.id.nl_item_info) {
                    showInfoDialog(e);
                } else if (id == R.id.nl_item_delete) {
                    confirmDelete(one);
                } else {
                    return false;
                }
                return true;
            }
        });
        pm.show();
    }

    private void shareFile(Entry e) {
        try {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("application/octet-stream");
            send.putExtra(Intent.EXTRA_STREAM, Uri.fromFile(e.file));
            startActivity(Intent.createChooser(send, e.name));
        } catch (ActivityNotFoundException ex) {
            snack(getString(R.string.nl_no_app));
        }
    }

    // ------------------------------------------------------------------ create folder

    private String validateFolder(String name) {
        if (name.length() == 0) return getString(R.string.nl_err_empty);
        if (!FOLDER_NAME.matcher(name).matches()) return getString(R.string.nl_err_folder_name);
        if (new File(rootDir, name).exists()) return getString(R.string.nl_err_exists, name);
        return null;
    }

    private void showCreateFolderDialog() {
        if (busy) return;
        View body = LayoutInflater.from(this).inflate(R.layout.manage_nativelibs_dialog_create, null);
        final TextInputLayout layout = body.findViewById(R.id.nl_name_layout);
        final MaterialAutoCompleteTextView auto = body.findViewById(R.id.nl_name_auto);

        List<String> free = new ArrayList<String>();
        for (int i = 0; i < ABI_FOLDERS.length; i++) {
            if (!new File(rootDir, ABI_FOLDERS[i]).exists()) free.add(ABI_FOLDERS[i]);
        }
        auto.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, free));
        auto.setThreshold(1);

        auto.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {
            }

            @Override
            public void onTextChanged(CharSequence s, int a, int b, int c) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                String raw = String.valueOf(auto.getText()).trim();
                layout.setError(raw.length() == 0 ? null : validateFolder(raw));
            }
        });

        final AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.nl_create_folder_title)
                .setView(body)
                .setNegativeButton(R.string.nl_cancel, null)
                .setPositiveButton(R.string.nl_create, null)
                .create();
        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        }
        auto.requestFocus();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = String.valueOf(auto.getText()).trim();
                String err = validateFolder(name);
                if (err != null) {
                    layout.setError(err);
                    return;
                }
                dialog.dismiss();
                File dir = new File(rootDir, name);
                if (dir.mkdirs()) {
                    pendingScroll = dir.getAbsolutePath();
                    snack(getString(R.string.nl_created, name));
                    reload();
                } else {
                    snack(getString(R.string.nl_create_failed, name));
                }
            }
        });
    }

    // ------------------------------------------------------------------ import

    private void showImportPicker() {
        if (busy || isRoot(currentDir)) return;
        UniversalFilePicker.open(
                this,
                getString(R.string.nl_import_title),
                new String[]{"so"},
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
        final List<String> files = new ArrayList<String>(Arrays.asList(selections));
        int conflicts = 0;
        for (int i = 0; i < files.size(); i++) {
            if (new File(currentDir, new File(files.get(i)).getName()).exists()) conflicts++;
        }
        if (conflicts == 0) {
            runImport(files, true);
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.nl_conflict_title)
                .setMessage(getString(R.string.nl_conflict_msg, conflicts))
                .setNegativeButton(R.string.nl_cancel, null)
                .setNeutralButton(R.string.nl_skip_existing, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        runImport(files, false);
                    }
                })
                .setPositiveButton(R.string.nl_overwrite, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        runImport(files, true);
                    }
                })
                .show();
    }

    private void runImport(final List<String> files, final boolean overwrite) {
        final File dir = currentDir;
        runJob(new Job() {
            @Override
            public String run() throws Exception {
                int ok = 0;
                int skipped = 0;
                int wrongAbi = 0;
                File grand = dir.getParentFile();
                boolean abiFolder = grand != null
                        && grand.getAbsolutePath().equals(rootDir.getAbsolutePath());
                for (int i = 0; i < files.size(); i++) {
                    File src = new File(files.get(i));
                    File dst = new File(dir, src.getName());
                    if (dst.exists() && !overwrite) {
                        skipped++;
                        continue;
                    }
                    copyRecursive(src, dst);
                    ok++;
                    if (abiFolder) {
                        Entry probe = new Entry();
                        inspectElf(dst, probe);
                        if (probe.mismatch) wrongAbi++;
                    }
                }
                String msg = getString(R.string.nl_imported, ok);
                if (skipped > 0) msg += " \u00B7 " + getString(R.string.nl_skipped, skipped);
                if (wrongAbi > 0) msg += "\n" + getString(R.string.nl_import_warn, wrongAbi);
                return msg;
            }
        });
    }

    // ------------------------------------------------------------------ rename

    private void showRenameDialog(final Entry e) {
        if (busy) return;
        View body = LayoutInflater.from(this).inflate(R.layout.manage_java_dialog_input, null);
        final TextInputLayout til = body.findViewById(R.id.mj_input_layout);
        final TextInputEditText edit = body.findViewById(R.id.mj_input_edit);
        til.setHint(e.dir ? getString(R.string.nl_folder_name) : getString(R.string.nl_prop_name));
        edit.setText(e.name);
        edit.setSelection(e.name.length());

        final AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.nl_rename_title)
                .setView(body)
                .setNegativeButton(R.string.nl_cancel, null)
                .setPositiveButton(R.string.nl_save, null)
                .create();
        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        }
        edit.requestFocus();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String nn = String.valueOf(edit.getText()).trim();
                if (nn.equals(e.name)) {
                    dialog.dismiss();
                    return;
                }
                String err = null;
                if (nn.length() == 0) err = getString(R.string.nl_err_empty);
                else if (e.dir && !FOLDER_NAME.matcher(nn).matches()) err = getString(R.string.nl_err_folder_name);
                else if (nn.indexOf('/') >= 0) err = getString(R.string.nl_err_file_name);
                else if (!e.dir && e.name.toLowerCase(Locale.ROOT).endsWith(".so")
                        && !nn.toLowerCase(Locale.ROOT).endsWith(".so")) err = getString(R.string.nl_err_need_so);
                else if (new File(e.file.getParentFile(), nn).exists()) err = getString(R.string.nl_err_exists, nn);
                if (err != null) {
                    til.setError(err);
                    return;
                }
                dialog.dismiss();
                runJob(new Job() {
                    @Override
                    public String run() throws Exception {
                        File dst = new File(e.file.getParentFile(), nn);
                        if (!e.file.renameTo(dst)) throw new IOException(nn);
                        pendingScroll = dst.getAbsolutePath();
                        return getString(R.string.nl_renamed, nn);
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
            msg = getString(e.dir ? R.string.nl_delete_msg_folder : R.string.nl_delete_msg_file, e.name);
        } else {
            msg = getString(R.string.nl_delete_msg_multi, items.size());
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.nl_delete_title)
                .setMessage(msg)
                .setNegativeButton(R.string.nl_cancel, null)
                .setPositiveButton(R.string.nl_delete, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        deleteEntries(items);
                    }
                })
                .show();
    }

    private void deleteEntries(final List<Entry> items) {
        final File trashRoot = new File(getCacheDir(), "nl_trash/" + System.currentTimeMillis());
        final List<String[]> moved = new ArrayList<String[]>();   // {original, backup}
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
                    FileUtil.deleteFile(e.path);
                    moved.add(new String[]{e.path, backup.getAbsolutePath()});
                }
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
                    snack(getString(R.string.nl_delete_failed, failed[0]));
                    return;
                }
                showUndo(moved, trashRoot, failed[0]);
            }
        });
    }

    private void showUndo(final List<String[]> moved, final File trashRoot, int failed) {
        String text = getString(R.string.nl_deleted_n, moved.size());
        if (failed > 0) text += " \u00B7 " + getString(R.string.nl_delete_failed, failed);
        Snackbar sb = Snackbar.make(root, text, Snackbar.LENGTH_LONG);
        sb.setDuration(UNDO_DURATION_MS);
        if (fab.getVisibility() == View.VISIBLE) sb.setAnchorView(fab);
        sb.setAction(R.string.nl_undo, new View.OnClickListener() {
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
                        deleteRecursive(trashRoot);
                        return getString(R.string.nl_restored);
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

    // ------------------------------------------------------------------ copy / move to another ABI

    private void showAbiPicker(final List<Entry> items, final boolean move) {
        if (busy) return;
        File[] top = rootDir.listFiles();
        final List<File> targets = new ArrayList<File>();
        if (top != null) {
            Arrays.sort(top);
            for (int i = 0; i < top.length; i++) {
                if (top[i].isDirectory()) targets.add(top[i]);
            }
        }
        if (targets.isEmpty()) return;
        String[] labels = new String[targets.size()];
        for (int i = 0; i < targets.size(); i++) labels[i] = targets.get(i).getName();
        new MaterialAlertDialogBuilder(this)
                .setTitle(move ? R.string.nl_pick_abi_move : R.string.nl_pick_abi_copy)
                .setItems(labels, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        transfer(items, targets.get(which), move);
                    }
                })
                .setNegativeButton(R.string.nl_cancel, null)
                .show();
    }

    private void transfer(final List<Entry> items, final File target, final boolean move) {
        runJob(new Job() {
            @Override
            public String run() throws Exception {
                int done = 0;
                int skipped = 0;
                for (int i = 0; i < items.size(); i++) {
                    Entry e = items.get(i);
                    File dst = new File(target, e.name);
                    File parent = e.file.getParentFile();
                    boolean sameParent = parent != null
                            && parent.getAbsolutePath().equals(target.getAbsolutePath());
                    if (e.dir || sameParent || dst.exists()) {   // only libraries are transferred
                        skipped++;
                        continue;
                    }
                    if (move) {
                        if (!e.file.renameTo(dst)) {
                            copyRecursive(e.file, dst);
                            FileUtil.deleteFile(e.path);
                        }
                    } else {
                        copyRecursive(e.file, dst);
                    }
                    done++;
                }
                String msg = getString(move ? R.string.nl_moved_n : R.string.nl_copied_n, done);
                if (skipped > 0) msg += " \u00B7 " + getString(R.string.nl_skipped, skipped);
                return msg;
            }
        });
    }

    // ------------------------------------------------------------------ properties

    private void showInfoDialog(final Entry e) {
        final StringBuilder sb = new StringBuilder();
        sb.append(getString(R.string.nl_prop_name)).append(": ").append(e.name).append('\n');
        int typeRes = e.dir ? R.string.nl_prop_folder
                : (e.elf != ELF_NONE ? R.string.nl_prop_library : R.string.nl_prop_file);
        sb.append(getString(R.string.nl_prop_type)).append(": ").append(getString(typeRes)).append('\n');
        sb.append(getString(R.string.nl_prop_path)).append(": ").append(e.path).append('\n');

        if (e.dir) {
            sb.append(getString(R.string.nl_prop_contents)).append(": ")
                    .append(getResources().getQuantityString(R.plurals.nl_items, e.children, e.children))
                    .append('\n');
            sb.append(getString(R.string.nl_prop_size)).append(": ")
                    .append(Formatter.formatFileSize(this, e.size)).append('\n');
        } else {
            sb.append(getString(R.string.nl_prop_size)).append(": ")
                    .append(Formatter.formatFileSize(this, e.size))
                    .append(" (").append(e.size).append(" B)\n");
            if (e.elf == ELF_OK) {
                sb.append(getString(R.string.nl_prop_arch)).append(": ")
                        .append(archLabel(e.machine)).append('\n');
                sb.append(getString(R.string.nl_prop_bits)).append(": ")
                        .append(getString(R.string.nl_prop_bits_value, e.bits)).append('\n');
                File parent = e.file.getParentFile();
                File grand = parent == null ? null : parent.getParentFile();
                if (grand != null && grand.getAbsolutePath().equals(rootDir.getAbsolutePath())) {
                    sb.append(getString(R.string.nl_prop_expected)).append(": ")
                            .append(parent.getName()).append('\n');
                }
                if (e.mismatch) sb.append('\n').append(getString(R.string.nl_prop_mismatch)).append('\n');
            } else if (e.elf == ELF_INVALID) {
                sb.append('\n').append(getString(R.string.nl_prop_not_elf)).append('\n');
            }
        }
        sb.append(getString(R.string.nl_prop_modified)).append(": ")
                .append(DateFormat.getDateTimeInstance().format(new Date(e.modified))).append('\n');

        View v = LayoutInflater.from(this).inflate(R.layout.manage_java_dialog_text, null);
        final TextView tv = (TextView) v.findViewById(R.id.mj_text);
        final String base = sb.toString();
        final String hashLabel = "SHA-256: ";
        if (!e.dir && e.size <= HASH_LIMIT) {
            tv.setText(base + hashLabel + getString(R.string.nl_prop_computing));
            try {
                io.execute(new Runnable() {
                    @Override
                    public void run() {
                        final String hash = sha256(e.file);
                        handler.post(new Runnable() {
                            @Override
                            public void run() {
                                tv.setText(base + hashLabel + hash);
                            }
                        });
                    }
                });
            } catch (RejectedExecutionException ignored) {
                tv.setText(base);
            }
        } else {
            tv.setText(base);
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(e.name)
                .setView(v)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    private static String sha256(File f) {
        InputStream in = null;
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            in = new FileInputStream(f);
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) md.update(buf, 0, n);
            byte[] d = md.digest();
            StringBuilder hex = new StringBuilder();
            for (int i = 0; i < d.length; i++) {
                String h = Integer.toHexString(d[i] & 0xFF);
                if (h.length() == 1) hex.append('0');
                hex.append(h);
            }
            return hex.toString();
        } catch (Exception ex) {
            return "-";
        } finally {
            closeQuietly(in);
        }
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
                        msg = getString(R.string.nl_error, String.valueOf(t.getMessage()));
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

    // ------------------------------------------------------------------ helpers

    private static boolean isSameOrChild(File child, File parent) {
        String c = child.getAbsolutePath() + "/";
        String p = parent.getAbsolutePath() + "/";
        return c.startsWith(p);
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
