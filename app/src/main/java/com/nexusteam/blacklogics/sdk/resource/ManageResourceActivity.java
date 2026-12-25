package com.nexusteam.sdk.resource;

import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.BitmapFactory;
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

import com.bumptech.glide.Glide;
import com.bumptech.glide.signature.ObjectKey;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.checkbox.MaterialCheckBox;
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
import com.nexusteam.sdk.activity.SrcCodeEditor;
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
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Material 3 manager for the project's resource/ folder (anim, drawable, layout, menu, values...).
 *
 * Intent extra: "sc_id" (project id).
 * Theme: @style/Theme.AppCompatManager (Material 3 DayNight, NoActionBar).
 * Pure Java 7: no lambdas, no method references, no streams.
 *
 * At the root only resource folders exist (new folder). Inside a folder you create XML files
 * from templates, import files, preview images, rename, duplicate, move, share and delete
 * (with undo). Search, filter, sort and multi-select work everywhere.
 */
public class ManageResourceActivity extends AppCompatActivity {

    private static final boolean USE_DYNAMIC_COLORS = true;

    private static final String EXTRA_SC_ID = "sc_id";
    private static final String STATE_PATH = "state_path";

    private static final String PREFS = "manage_resource_prefs";
    private static final String PREF_SORT = "sort_by";
    private static final String PREF_DESC = "sort_desc";
    private static final String PREF_FOLDERS_FIRST = "folders_first";
    private static final String PREF_SEARCH_ALL = "search_all";

    private static final int SORT_NAME = 0;
    private static final int SORT_DATE = 1;
    private static final int SORT_SIZE = 2;
    private static final int SORT_TYPE = 3;

    private static final int F_ALL = 0;
    private static final int F_IMAGES = 1;
    private static final int F_XML = 2;
    private static final int F_OTHER = 3;

    private static final int TPL_EMPTY = 0;
    private static final int TPL_VALUES = 1;
    private static final int TPL_LAYOUT = 2;
    private static final int TPL_SHAPE = 3;
    private static final int TPL_SELECTOR = 4;
    private static final int TPL_MENU = 5;
    private static final int TPL_ANIM = 6;

    private static final int MAX_SEARCH_RESULTS = 1000;
    private static final int SEARCH_DEBOUNCE_MS = 250;
    private static final int UNDO_DURATION_MS = 6000;

    private static final String XML_HEADER = "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n";

    private static final Pattern FILE_BASE = Pattern.compile("[a-z_][a-z0-9_]*");
    private static final Pattern FOLDER_NAME = Pattern.compile("[a-z][A-Za-z0-9_+\\-]*");
    private static final Pattern ROOT_TAG = Pattern.compile("<([A-Za-z][\\w.:\\-]*)");

    private static final Set<String> IMAGE_EXT = new HashSet<String>(Arrays.asList(
            ".png", ".jpg", ".jpeg", ".webp", ".gif", ".bmp"));

    private static final String[] COMMON_FOLDERS = {
            "anim", "animator", "color", "drawable", "drawable-hdpi", "drawable-mdpi",
            "drawable-xhdpi", "drawable-xxhdpi", "drawable-xxxhdpi", "drawable-night",
            "drawable-v21", "font", "layout", "layout-land", "menu", "mipmap-hdpi",
            "mipmap-mdpi", "mipmap-xhdpi", "mipmap-xxhdpi", "mipmap-xxxhdpi", "raw",
            "values", "values-night", "values-v21", "xml"};

    // ------------------------------------------------------------------ model

    private static class Entry {
        File file;
        String path;
        String name;
        boolean dir;
        boolean image;
        boolean xml;
        long size;
        long modified;
        int children;
        String tag;      // root element of an XML file
        String where;    // relative parent folder (subfolder search results only)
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
    private int emptyActionMode;

    private int cSurfaceHigh;
    private int cSelected;
    private int cSecondaryContainer;
    private int cOnSecondaryContainer;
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
        rootDir = new File(fpu.getPathResource(numProj));
        ensureResourceDirs();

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

        setContentView(R.layout.manage_resource);

        cSurfaceHigh = MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorSurfaceContainerHigh, 0xFFEEEEEE);
        cSecondaryContainer = MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorSecondaryContainer, 0xFFDDDDDD);
        cOnSecondaryContainer = MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorOnSecondaryContainer, 0xFF1D192B);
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
                if (id == R.id.mr_chip_images) filter = F_IMAGES;
                else if (id == R.id.mr_chip_xml) filter = F_XML;
                else if (id == R.id.mr_chip_other) filter = F_OTHER;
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

        purgeTrashAsync(new File(getCacheDir(), "mr_trash"));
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

    private void ensureResourceDirs() {
        String base = fpu.getPathResource(numProj);
        if (FileUtil.isExistFile(base)) return;
        FileUtil.makeDir(base);
        FileUtil.makeDir(base + "/anim");
        FileUtil.makeDir(base + "/drawable");
        FileUtil.makeDir(base + "/drawable-xhdpi");
        FileUtil.makeDir(base + "/layout");
        FileUtil.makeDir(base + "/menu");
        FileUtil.makeDir(base + "/values");
    }

    private boolean isRoot(File dir) {
        return dir.getAbsolutePath().equals(rootDir.getAbsolutePath());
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
        getMenuInflater().inflate(R.menu.manage_resource_menu, menu);
        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        boolean sel = !selected.isEmpty();
        menu.setGroupVisible(R.id.mr_group_normal, !sel);
        menu.setGroupVisible(R.id.mr_group_selection, sel);
        // like before: importing is only possible inside a resource folder
        MenuItem imp = menu.findItem(R.id.mr_action_import);
        if (imp != null) imp.setVisible(!sel && !isRoot(currentDir));

        int sortId = R.id.mr_sort_name;
        if (sortBy == SORT_DATE) sortId = R.id.mr_sort_date;
        else if (sortBy == SORT_SIZE) sortId = R.id.mr_sort_size;
        else if (sortBy == SORT_TYPE) sortId = R.id.mr_sort_type;
        MenuItem si = menu.findItem(sortId);
        if (si != null) si.setChecked(true);
        MenuItem desc = menu.findItem(R.id.mr_sort_desc);
        if (desc != null) desc.setChecked(sortDesc);
        MenuItem ff = menu.findItem(R.id.mr_action_folders_first);
        if (ff != null) ff.setChecked(foldersFirst);
        MenuItem sa = menu.findItem(R.id.mr_action_search_all);
        if (sa != null) sa.setChecked(searchAll);
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.mr_action_search) {
            setSearchVisible(searchLayout.getVisibility() != View.VISIBLE);
        } else if (id == R.id.mr_action_import) {
            showImportPicker();
        } else if (id == R.id.mr_sort_name) {
            setSort(SORT_NAME);
        } else if (id == R.id.mr_sort_date) {
            setSort(SORT_DATE);
        } else if (id == R.id.mr_sort_size) {
            setSort(SORT_SIZE);
        } else if (id == R.id.mr_sort_type) {
            setSort(SORT_TYPE);
        } else if (id == R.id.mr_sort_desc) {
            sortDesc = !sortDesc;
            savePrefs();
            resortAndRefresh();
        } else if (id == R.id.mr_action_folders_first) {
            foldersFirst = !foldersFirst;
            savePrefs();
            resortAndRefresh();
        } else if (id == R.id.mr_action_search_all) {
            searchAll = !searchAll;
            savePrefs();
            if (query.length() > 0) reload();
        } else if (id == R.id.mr_action_refresh) {
            reload();
        } else if (id == R.id.mr_action_select_all) {
            for (int i = 0; i < shown.size(); i++) selected.add(shown.get(i).path);
            onSelectionChanged();
        } else if (id == R.id.mr_action_move_sel) {
            List<Entry> items = selectedEntries();
            if (!items.isEmpty()) showMoveDialog(items);
        } else if (id == R.id.mr_action_delete_sel) {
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
        chipGroup.check(R.id.mr_chip_all);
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
        String count = getResources().getQuantityString(R.plurals.mr_items, shown.size(), shown.size());
        return relPath(currentDir) + " \u00B7 " + count;
    }

    private void applyToolbarState() {
        ActionBar ab = getSupportActionBar();
        if (ab == null) return;
        if (selected.isEmpty()) {
            ab.setTitle(R.string.manage_resource_title);
            ab.setSubtitle(subtitle());
            toolbar.setNavigationIcon(R.drawable.ic_appcompat_arrow_back);
            fab.setText(isRoot(currentDir) ? R.string.mr_new_folder : R.string.mr_new_file);
            if (!busy) fab.show();
        } else {
            ab.setTitle(getString(R.string.mr_selected, selected.size()));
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
            String[] l = f.list();
            e.children = l == null ? 0 : l.length;
        } else {
            e.size = f.length();
            String ext = extOf(e.name);
            e.image = IMAGE_EXT.contains(ext);
            e.xml = ".xml".equals(ext);
            if (e.xml) e.tag = rootTagOf(f);
        }
        File parent = f.getParentFile();
        String basePath = base.getAbsolutePath();
        if (parent != null && parent.getAbsolutePath().length() > basePath.length()) {
            e.where = parent.getAbsolutePath().substring(basePath.length() + 1);
        }
        return e;
    }

    private static String rootTagOf(File f) {
        Matcher m = ROOT_TAG.matcher(readHead(f, 2048));
        return m.find() ? m.group(1) : null;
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
            case F_IMAGES:
                return e.image;
            case F_XML:
                return e.xml;
            case F_OTHER:
                return !e.image && !e.xml;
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
            emptyTitle.setText(R.string.mr_no_results_title);
            emptyMessage.setText(R.string.mr_no_results_msg);
            emptyAction.setText(R.string.mr_clear_filters);
            emptyActionMode = 1;
        } else if (isRoot(currentDir)) {
            emptyTitle.setText(R.string.mr_empty_root_title);
            emptyMessage.setText(R.string.mr_empty_root_msg);
            emptyAction.setText(R.string.mr_new_folder);
            emptyActionMode = 0;
        } else {
            emptyTitle.setText(R.string.mr_empty_title);
            emptyMessage.setText(R.string.mr_empty_msg);
            emptyAction.setText(R.string.mr_new_file);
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
                    .inflate(R.layout.manage_resource_item, parent, false);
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

            bindIcon(h.icon, e);

            CharSequence meta;
            if (e.dir) {
                meta = getResources().getQuantityString(R.plurals.mr_items, e.children, e.children);
            } else {
                meta = Formatter.formatShortFileSize(ManageResourceActivity.this, e.size) + " \u00B7 "
                        + DateUtils.getRelativeTimeSpanString(e.modified, System.currentTimeMillis(),
                        DateUtils.MINUTE_IN_MILLIS, DateUtils.FORMAT_ABBREV_RELATIVE);
            }
            if (e.where != null) meta = e.where + " \u00B7 " + meta;
            h.meta.setText(meta);

            if (e.tag != null) {
                h.badge.setVisibility(View.VISIBLE);
                h.badge.setText(e.tag);
                ViewCompat.setBackgroundTintList(h.badge, ColorStateList.valueOf(cSecondaryContainer));
                h.badge.setTextColor(cOnSecondaryContainer);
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

    private void bindIcon(ImageView icon, Entry e) {
        try {
            if (e.dir) {
                Glide.with(this).clear(icon);
                icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
                icon.setPadding(0, 0, 0, 0);
                icon.setImageResource(R.drawable.ic_folder_48dp);
            } else if (e.image) {
                icon.setScaleType(ImageView.ScaleType.CENTER_CROP);
                icon.setPadding(dp(2), dp(2), dp(2), dp(2));
                Glide.with(this).load(e.file).signature(new ObjectKey(e.modified)).into(icon);
            } else {
                Glide.with(this).clear(icon);
                icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
                icon.setPadding(dp(6), dp(6), dp(6), dp(6));
                icon.setImageResource(R.drawable.file_48_blue);
            }
        } catch (Exception ex) {
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            icon.setImageResource(R.drawable.file_48_blue);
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
            openEntry(e);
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

    // ------------------------------------------------------------------ open / item menu

    private void openEntry(Entry e) {
        if (e.xml) {
            Intent intent = new Intent();
            intent.setClass(this, SrcCodeEditor.class);
            intent.putExtra("title", e.name);
            intent.putExtra("content", e.path);
            intent.putExtra("xml", "");
            startActivity(intent);
        } else if (e.image) {
            showImagePreview(e);
        } else {
            snack(getString(R.string.mr_only_xml));
        }
    }

    private void showItemMenu(View anchor, final Entry e) {
        if (busy) return;
        PopupMenu pm = new PopupMenu(this, anchor, Gravity.END);
        pm.inflate(R.menu.manage_resource_item_menu);
        Menu m = pm.getMenu();
        m.findItem(R.id.mr_item_open).setVisible(!e.dir && (e.xml || e.image));
        m.findItem(R.id.mr_item_open_with).setVisible(!e.dir);
        m.findItem(R.id.mr_item_move).setVisible(!e.dir);
        m.findItem(R.id.mr_item_copy_ref).setVisible(!e.dir && refOf(e) != null);
        m.findItem(R.id.mr_item_share).setVisible(!e.dir);

        pm.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                int id = item.getItemId();
                if (id == R.id.mr_item_open) {
                    openEntry(e);
                } else if (id == R.id.mr_item_open_with) {
                    openWith(e);
                } else if (id == R.id.mr_item_rename) {
                    showRenameDialog(e);
                } else if (id == R.id.mr_item_duplicate) {
                    showDuplicateDialog(e);
                } else if (id == R.id.mr_item_move) {
                    List<Entry> one = new ArrayList<Entry>();
                    one.add(e);
                    showMoveDialog(one);
                } else if (id == R.id.mr_item_copy_ref) {
                    copyToClipboard(refOf(e));
                    snack(getString(R.string.mr_copied));
                } else if (id == R.id.mr_item_copy_path) {
                    copyToClipboard(e.path);
                    snack(getString(R.string.mr_copied));
                } else if (id == R.id.mr_item_share) {
                    shareFile(e);
                } else if (id == R.id.mr_item_info) {
                    showInfoDialog(e);
                } else if (id == R.id.mr_item_delete) {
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

    /** "@drawable/name" for files that sit directly inside a resource folder (not values). */
    private String refOf(Entry e) {
        File parent = e.file.getParentFile();
        if (parent == null) return null;
        File grand = parent.getParentFile();
        if (grand == null || !grand.getAbsolutePath().equals(rootDir.getAbsolutePath())) return null;
        String folder = parent.getName();
        int dash = folder.indexOf('-');
        String type = dash > 0 ? folder.substring(0, dash) : folder;
        if (type.equals("values")) return null;
        return "@" + type + "/" + stripExt(e.name);
    }

    private String mimeOf(Entry e) {
        if (e.image) return "image/*";
        if (e.xml) return "text/plain";
        return "*/*";
    }

    private void openWith(Entry e) {
        try {
            Intent i = new Intent(Intent.ACTION_VIEW);
            i.setDataAndType(Uri.fromFile(e.file), mimeOf(e));
            startActivity(i);
        } catch (ActivityNotFoundException ex) {
            snack(getString(R.string.mr_no_app));
        }
    }

    private void shareFile(Entry e) {
        try {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType(e.xml ? "text/xml" : mimeOf(e));
            send.putExtra(Intent.EXTRA_STREAM, Uri.fromFile(e.file));
            startActivity(Intent.createChooser(send, e.name));
        } catch (ActivityNotFoundException ex) {
            snack(getString(R.string.mr_no_app));
        }
    }

    private void showImagePreview(final Entry e) {
        View v = LayoutInflater.from(this).inflate(R.layout.manage_resource_dialog_image, null);
        ImageView iv = v.findViewById(R.id.mr_preview_image);
        TextView info = v.findViewById(R.id.mr_preview_info);
        try {
            Glide.with(this).load(e.file).signature(new ObjectKey(e.modified)).into(iv);
        } catch (Exception ignored) {
        }
        StringBuilder sb = new StringBuilder();
        int[] wh = imageSize(e.file);
        if (wh[0] > 0) sb.append(wh[0]).append(" \u00D7 ").append(wh[1]).append(" px \u00B7 ");
        sb.append(Formatter.formatShortFileSize(this, e.size));
        info.setText(sb.toString());
        new MaterialAlertDialogBuilder(this)
                .setTitle(e.name)
                .setView(v)
                .setPositiveButton(android.R.string.ok, null)
                .setNeutralButton(R.string.mr_open_with, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        openWith(e);
                    }
                })
                .show();
    }

    private static int[] imageSize(File f) {
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(f.getAbsolutePath(), o);
        return new int[]{o.outWidth, o.outHeight};
    }

    // ------------------------------------------------------------------ create

    private static int defaultTemplateFor(String folder) {
        String f = folder == null ? "" : folder.toLowerCase(Locale.ROOT);
        if (f.startsWith("values")) return TPL_VALUES;
        if (f.startsWith("layout")) return TPL_LAYOUT;
        if (f.startsWith("menu")) return TPL_MENU;
        if (f.startsWith("anim")) return TPL_ANIM;
        if (f.startsWith("drawable")) return TPL_SHAPE;
        if (f.startsWith("color")) return TPL_SELECTOR;
        return TPL_EMPTY;
    }

    private String templateLabel(int t) {
        switch (t) {
            case TPL_VALUES:
                return getString(R.string.mr_tpl_values);
            case TPL_LAYOUT:
                return getString(R.string.mr_tpl_layout);
            case TPL_SHAPE:
                return getString(R.string.mr_tpl_shape);
            case TPL_SELECTOR:
                return getString(R.string.mr_tpl_selector);
            case TPL_MENU:
                return getString(R.string.mr_tpl_menu);
            case TPL_ANIM:
                return getString(R.string.mr_tpl_anim);
            default:
                return getString(R.string.mr_tpl_empty);
        }
    }

    private static String template(int t) {
        String ns = "xmlns:android=\"http://schemas.android.com/apk/res/android\"";
        switch (t) {
            case TPL_VALUES:
                return XML_HEADER + "<resources>\n\n</resources>\n";
            case TPL_LAYOUT:
                return XML_HEADER + "<LinearLayout " + ns + "\n"
                        + "    android:layout_width=\"match_parent\"\n"
                        + "    android:layout_height=\"match_parent\"\n"
                        + "    android:orientation=\"vertical\">\n\n</LinearLayout>\n";
            case TPL_SHAPE:
                return XML_HEADER + "<shape " + ns + "\n"
                        + "    android:shape=\"rectangle\">\n"
                        + "    <solid android:color=\"#FFFFFF\" />\n"
                        + "    <corners android:radius=\"8dp\" />\n</shape>\n";
            case TPL_SELECTOR:
                return XML_HEADER + "<selector " + ns + ">\n"
                        + "    <item android:state_pressed=\"true\" android:drawable=\"@android:color/darker_gray\" />\n"
                        + "    <item android:drawable=\"@android:color/transparent\" />\n</selector>\n";
            case TPL_MENU:
                return XML_HEADER + "<menu " + ns + ">\n\n</menu>\n";
            case TPL_ANIM:
                return XML_HEADER + "<set " + ns + "\n"
                        + "    android:duration=\"300\">\n"
                        + "    <alpha\n        android:fromAlpha=\"0.0\"\n        android:toAlpha=\"1.0\" />\n</set>\n";
            default:
                return XML_HEADER;
        }
    }

    private String validateFolderName(String name) {
        if (name.length() == 0) return getString(R.string.mr_err_empty);
        if (!FOLDER_NAME.matcher(name).matches()) return getString(R.string.mr_err_folder_name);
        if (new File(rootDir, name).exists()) return getString(R.string.mr_err_exists, name);
        return null;
    }

    private String validateFileBase(String base, String ext, File dir) {
        if (base.length() == 0) return getString(R.string.mr_err_empty);
        if (!FILE_BASE.matcher(base).matches()) return getString(R.string.mr_err_file_name);
        if (new File(dir, base + ext).exists()) return getString(R.string.mr_err_exists, base + ext);
        return null;
    }

    private static String normalizeFileBase(String raw) {
        String n = raw == null ? "" : raw.trim();
        if (n.toLowerCase(Locale.ROOT).endsWith(".xml")) n = n.substring(0, n.length() - 4);
        return n;
    }

    private void showCreateDialog() {
        if (busy) return;
        final boolean folderMode = isRoot(currentDir);
        View body = LayoutInflater.from(this).inflate(R.layout.manage_resource_dialog_create, null);
        final TextInputLayout templateLayout = body.findViewById(R.id.mr_template_layout);
        final MaterialAutoCompleteTextView templateAuto = body.findViewById(R.id.mr_template_auto);
        final TextInputLayout nameLayout = body.findViewById(R.id.mr_name_layout);
        final MaterialAutoCompleteTextView nameAuto = body.findViewById(R.id.mr_name_auto);
        final MaterialCheckBox cbOpen = body.findViewById(R.id.mr_cb_open);

        final int[] tpl = {defaultTemplateFor(currentDir.getName())};

        final Runnable validate = new Runnable() {
            @Override
            public void run() {
                String raw = String.valueOf(nameAuto.getText()).trim();
                if (raw.length() == 0) {
                    nameLayout.setError(null);
                    return;
                }
                nameLayout.setError(folderMode ? validateFolderName(raw)
                        : validateFileBase(normalizeFileBase(raw), ".xml", currentDir));
            }
        };

        if (folderMode) {
            nameLayout.setHint(R.string.mr_folder_name);
            cbOpen.setVisibility(View.GONE);
            List<String> free = new ArrayList<String>();
            for (int i = 0; i < COMMON_FOLDERS.length; i++) {
                if (!new File(rootDir, COMMON_FOLDERS[i]).exists()) free.add(COMMON_FOLDERS[i]);
            }
            nameAuto.setAdapter(new ArrayAdapter<String>(this,
                    android.R.layout.simple_list_item_1, free));
            nameAuto.setThreshold(1);
        } else {
            nameLayout.setHint(R.string.mr_name);
            nameLayout.setEndIconMode(TextInputLayout.END_ICON_NONE);
            nameLayout.setSuffixText(".xml");
            templateLayout.setVisibility(View.VISIBLE);
            final int[] tpls = {TPL_EMPTY, TPL_VALUES, TPL_LAYOUT, TPL_SHAPE, TPL_SELECTOR,
                    TPL_MENU, TPL_ANIM};
            String[] labels = new String[tpls.length];
            for (int i = 0; i < tpls.length; i++) labels[i] = templateLabel(tpls[i]);
            templateAuto.setAdapter(new ArrayAdapter<String>(this,
                    android.R.layout.simple_list_item_1, labels));
            templateAuto.setText(templateLabel(tpl[0]), false);
            templateAuto.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> p, View v, int pos, long id) {
                    tpl[0] = tpls[pos];
                }
            });
        }

        nameAuto.addTextChangedListener(new TextWatcher() {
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

        final AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(folderMode ? R.string.mr_create_folder_title : R.string.mr_create_file_title)
                .setView(body)
                .setNegativeButton(R.string.mr_cancel, null)
                .setPositiveButton(R.string.mr_create, null)
                .create();
        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        }
        nameAuto.requestFocus();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String raw = String.valueOf(nameAuto.getText()).trim();
                String err;
                String name;
                if (folderMode) {
                    name = raw;
                    err = validateFolderName(name);
                } else {
                    name = normalizeFileBase(raw);
                    err = validateFileBase(name, ".xml", currentDir);
                }
                if (err != null) {
                    nameLayout.setError(err);
                    return;
                }
                dialog.dismiss();
                if (folderMode) doCreateFolder(name);
                else doCreateFile(name, tpl[0], cbOpen.isChecked());
            }
        });
    }

    private void doCreateFolder(String name) {
        File dir = new File(rootDir, name);
        if (dir.mkdirs()) {
            pendingScroll = dir.getAbsolutePath();
            snack(getString(R.string.mr_created, name));
            reload();
        } else {
            snack(getString(R.string.mr_create_failed, name));
        }
    }

    private void doCreateFile(String base, int tpl, boolean open) {
        File f = new File(currentDir, base + ".xml");
        FileUtil.writeFile(f.getAbsolutePath(), template(tpl));
        if (!f.exists()) {
            snack(getString(R.string.mr_create_failed, f.getName()));
            return;
        }
        pendingScroll = f.getAbsolutePath();
        snack(getString(R.string.mr_created, f.getName()));
        reload();
        if (open) {
            Entry e = new Entry();
            e.file = f;
            e.path = f.getAbsolutePath();
            e.name = f.getName();
            e.xml = true;
            openEntry(e);
        }
    }

    // ------------------------------------------------------------------ import

    private void showImportPicker() {
        if (busy || isRoot(currentDir)) return;
        UniversalFilePicker.open(
                this,
                getString(R.string.mr_import_title),
                null,   // no extension filter: any file or folder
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
                .setTitle(R.string.mr_conflict_title)
                .setMessage(getString(R.string.mr_conflict_msg, conflicts))
                .setNegativeButton(R.string.mr_cancel, null)
                .setNeutralButton(R.string.mr_skip_existing, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        runImport(files, false);
                    }
                })
                .setPositiveButton(R.string.mr_overwrite, new DialogInterface.OnClickListener() {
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
                for (int i = 0; i < files.size(); i++) {
                    File src = new File(files.get(i));
                    File dst = new File(dir, src.getName());
                    if (dst.exists() && !overwrite) {
                        skipped++;
                        continue;
                    }
                    copyRecursive(src, dst);
                    ok++;
                }
                String msg = getString(R.string.mr_imported, ok);
                if (skipped > 0) msg += " \u00B7 " + getString(R.string.mr_skipped, skipped);
                return msg;
            }
        });
    }

    // ------------------------------------------------------------------ rename / duplicate

    private void showRenameDialog(final Entry e) {
        if (busy) return;
        final String ext = e.dir ? "" : extWithDot(e.name);
        final String oldBase = e.dir ? e.name : stripExt(e.name);

        View body = LayoutInflater.from(this).inflate(R.layout.manage_java_dialog_input, null);
        final TextInputLayout til = body.findViewById(R.id.mj_input_layout);
        final TextInputEditText edit = body.findViewById(R.id.mj_input_edit);
        til.setHint(e.dir ? getString(R.string.mr_folder_name) : getString(R.string.mr_name));
        if (ext.length() > 0) til.setSuffixText(ext);
        edit.setText(oldBase);
        edit.setSelection(oldBase.length());

        final AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.mr_rename_title)
                .setView(body)
                .setNegativeButton(R.string.mr_cancel, null)
                .setPositiveButton(R.string.mr_save, null)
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
                if (nb.equals(oldBase)) {
                    dialog.dismiss();
                    return;
                }
                File parent = e.file.getParentFile();
                String err = e.dir ? validateSiblingFolder(nb, parent)
                        : validateFileBase(nb, ext, parent);
                if (err != null) {
                    til.setError(err);
                    return;
                }
                dialog.dismiss();
                runJob(new Job() {
                    @Override
                    public String run() throws Exception {
                        File dst = new File(e.file.getParentFile(), nb + ext);
                        if (!e.file.renameTo(dst)) throw new IOException(dst.getName());
                        pendingScroll = dst.getAbsolutePath();
                        return getString(R.string.mr_renamed, dst.getName());
                    }
                });
            }
        });
    }

    private String validateSiblingFolder(String name, File parent) {
        if (name.length() == 0) return getString(R.string.mr_err_empty);
        if (!FOLDER_NAME.matcher(name).matches()) return getString(R.string.mr_err_folder_name);
        if (new File(parent, name).exists()) return getString(R.string.mr_err_exists, name);
        return null;
    }

    private void showDuplicateDialog(final Entry e) {
        if (busy) return;
        final String ext = e.dir ? "" : extWithDot(e.name);
        final String oldBase = e.dir ? e.name : stripExt(e.name);

        View body = LayoutInflater.from(this).inflate(R.layout.manage_java_dialog_input, null);
        final TextInputLayout til = body.findViewById(R.id.mj_input_layout);
        final TextInputEditText edit = body.findViewById(R.id.mj_input_edit);
        til.setHint(e.dir ? getString(R.string.mr_folder_name) : getString(R.string.mr_name));
        if (ext.length() > 0) til.setSuffixText(ext);
        String suggestion = oldBase + "_copy";
        edit.setText(suggestion);
        edit.setSelection(suggestion.length());

        final AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.mr_duplicate_title)
                .setView(body)
                .setNegativeButton(R.string.mr_cancel, null)
                .setPositiveButton(R.string.mr_create, null)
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
                File parent = e.file.getParentFile();
                String err = e.dir ? validateSiblingFolder(nb, parent)
                        : validateFileBase(nb, ext, parent);
                if (err != null) {
                    til.setError(err);
                    return;
                }
                dialog.dismiss();
                runJob(new Job() {
                    @Override
                    public String run() throws Exception {
                        File dst = new File(e.file.getParentFile(), nb + ext);
                        copyRecursive(e.file, dst);
                        pendingScroll = dst.getAbsolutePath();
                        return getString(R.string.mr_duplicated, dst.getName());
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
            msg = getString(e.dir ? R.string.mr_delete_msg_folder : R.string.mr_delete_msg_file, e.name);
        } else {
            msg = getString(R.string.mr_delete_msg_multi, items.size());
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.mr_delete_title)
                .setMessage(msg)
                .setNegativeButton(R.string.mr_cancel, null)
                .setPositiveButton(R.string.mr_delete, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        deleteEntries(items);
                    }
                })
                .show();
    }

    private void deleteEntries(final List<Entry> items) {
        final File trashRoot = new File(getCacheDir(), "mr_trash/" + System.currentTimeMillis());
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
                    snack(getString(R.string.mr_delete_failed, failed[0]));
                    return;
                }
                showUndo(moved, trashRoot, failed[0]);
            }
        });
    }

    private void showUndo(final List<String[]> moved, final File trashRoot, int failed) {
        String text = getString(R.string.mr_deleted_n, moved.size());
        if (failed > 0) text += " \u00B7 " + getString(R.string.mr_delete_failed, failed);
        Snackbar sb = Snackbar.make(root, text, Snackbar.LENGTH_LONG);
        sb.setDuration(UNDO_DURATION_MS);
        if (fab.getVisibility() == View.VISIBLE) sb.setAnchorView(fab);
        sb.setAction(R.string.mr_undo, new View.OnClickListener() {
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
                        return getString(R.string.mr_restored);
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
                .setTitle(R.string.mr_move_to)
                .setItems(labels, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        moveEntries(items, targets.get(which));
                    }
                })
                .setNegativeButton(R.string.mr_cancel, null)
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
                    if (e.dir || sameParent || dst.exists()) {   // only files move between folders
                        skipped++;
                        continue;
                    }
                    if (!e.file.renameTo(dst)) {
                        copyRecursive(e.file, dst);
                        FileUtil.deleteFile(e.path);
                    }
                    moved++;
                }
                String msg = getString(R.string.mr_moved, moved);
                if (skipped > 0) msg += " \u00B7 " + getString(R.string.mr_skipped, skipped);
                return msg;
            }
        });
    }

    // ------------------------------------------------------------------ properties

    private void showInfoDialog(Entry e) {
        StringBuilder sb = new StringBuilder();
        sb.append(getString(R.string.mr_prop_name)).append(": ").append(e.name).append('\n');
        int typeRes = e.dir ? R.string.mr_prop_folder : (e.image ? R.string.mr_prop_image
                : (e.xml ? R.string.mr_prop_xml : R.string.mr_prop_file));
        sb.append(getString(R.string.mr_prop_type)).append(": ").append(getString(typeRes)).append('\n');
        sb.append(getString(R.string.mr_prop_path)).append(": ").append(e.path).append('\n');
        if (e.dir) {
            long[] st = new long[3];
            folderStats(e.file, st);
            sb.append(getString(R.string.mr_prop_contents)).append(": ")
                    .append(getString(R.string.mr_prop_contents_value, (int) st[0], (int) st[1]))
                    .append('\n');
            sb.append(getString(R.string.mr_prop_size)).append(": ")
                    .append(Formatter.formatFileSize(this, st[2])).append('\n');
        } else {
            sb.append(getString(R.string.mr_prop_size)).append(": ")
                    .append(Formatter.formatFileSize(this, e.size))
                    .append(" (").append(e.size).append(" B)\n");
            if (e.image) {
                int[] wh = imageSize(e.file);
                if (wh[0] > 0) {
                    sb.append(getString(R.string.mr_prop_dimensions)).append(": ")
                            .append(wh[0]).append(" \u00D7 ").append(wh[1]).append(" px\n");
                }
            }
            if (e.tag != null) {
                sb.append(getString(R.string.mr_prop_root_tag)).append(": ").append(e.tag).append('\n');
            }
        }
        sb.append(getString(R.string.mr_prop_modified)).append(": ")
                .append(DateFormat.getDateTimeInstance().format(new Date(e.modified))).append('\n');
        String ref = e.dir ? null : refOf(e);
        if (ref != null) sb.append("\n").append(ref).append('\n');

        View v = LayoutInflater.from(this).inflate(R.layout.manage_java_dialog_text, null);
        ((TextView) v.findViewById(R.id.mj_text)).setText(sb.toString());
        new MaterialAlertDialogBuilder(this)
                .setTitle(e.name)
                .setView(v)
                .setPositiveButton(android.R.string.ok, null)
                .show();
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
                        msg = getString(R.string.mr_error, String.valueOf(t.getMessage()));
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
