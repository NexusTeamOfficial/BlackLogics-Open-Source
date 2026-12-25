package com.nexusteam.blacklogics.activities;

import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.format.DateUtils;
import android.text.format.Formatter;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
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
import com.github.angads25.filepicker.controller.DialogSelectionListener;
import com.github.angads25.filepicker.model.DialogConfigs;
import com.github.angads25.filepicker.model.DialogProperties;
import com.github.angads25.filepicker.view.FilePickerDialog;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.color.DynamicColors;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import com.nexusteam.blacklogics.R;
import com.nexusteam.blacklogics.bean.AssetItem;
import com.nexusteam.blacklogics.models.AssetManagerModel;
import com.nexusteam.blacklogics.utils.AssetHelper;
import com.nexusteam.blacklogics.utils.FilePathUtil;
import com.nexusteam.blacklogics.utils.FileUtil;
import com.nexusteam.blacklogics.utils.Helper;
import com.nexusteam.internal.StringResourceManager;

import java.io.Closeable;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;

/**
 * Material 3 manager for the project's assets/ folder.
 *
 * Intent extra: "sc_id" (project id), unchanged.
 * The model/helper classes are used exactly like before:
 *   AssetManagerModel  loadAssets / getItem / getItemCount / navigateToFolder / navigateUp / getCurrentPath
 *   AssetItem          getName / getPath / isFolder / isImage
 *   AssetHelper        createFile / createFolder / renameFile / openFile
 *
 * Theme: @style/Theme.AppCompatManager (Material 3 DayNight, NoActionBar) in the manifest.
 * Java 7 source level, no lambdas.
 */
public class ManageAssetsActivity extends AppCompatActivity {

    private static final boolean USE_DYNAMIC_COLORS = true;

    private static final String PREFS = "manage_assets_prefs";
    private static final String PREF_SORT = "sort_by";
    private static final String PREF_DESC = "sort_desc";
    private static final String PREF_FOLDERS_FIRST = "folders_first";

    private static final int SORT_NAME = 0;
    private static final int SORT_DATE = 1;
    private static final int SORT_SIZE = 2;
    private static final int SORT_TYPE = 3;

    private static final int F_ALL = 0;
    private static final int F_IMAGES = 1;
    private static final int F_FILES = 2;

    private static final int SEARCH_DEBOUNCE_MS = 250;
    private static final int UNDO_DURATION_MS = 6000;

    // ------------------------------------------------------------------ model

    private static class Entry {
        String path;
        String name;
        boolean dir;
        boolean image;
        long size;
        long modified;
        int children;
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
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    private AssetManagerModel assetModel;
    private FilePathUtil fpu;
    private String sc_id;
    private SharedPreferences prefs;

    private int sortBy = SORT_NAME;
    private boolean sortDesc;
    private boolean foldersFirst = true;
    private int filter = F_ALL;
    private String query = "";
    private boolean busy;
    private int emptyActionMode;   // 0 = create, 1 = clear filters

    private int cSurfaceHigh;
    private int cSecondaryContainer;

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
                applyFilter();
            }
        }
    };

    // ------------------------------------------------------------------ lifecycle

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        if (USE_DYNAMIC_COLORS) com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
        super.onCreate(savedInstanceState);

        sc_id = getIntent().getStringExtra("sc_id");
        Helper.fixFileProvider();
        fpu = new FilePathUtil();
        String initialPath = fpu.getPathAssets(sc_id);
        assetModel = new AssetManagerModel(sc_id, initialPath);

        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        sortBy = prefs.getInt(PREF_SORT, SORT_NAME);
        sortDesc = prefs.getBoolean(PREF_DESC, false);
        foldersFirst = prefs.getBoolean(PREF_FOLDERS_FIRST, true);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        boolean night = (getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat bars =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        bars.setAppearanceLightStatusBars(!night);
        bars.setAppearanceLightNavigationBars(!night);

        setContentView(R.layout.manage_assets_m3);

        cSurfaceHigh = MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorSurfaceContainerHigh, 0xFFECE6F0);
        cSecondaryContainer = MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorSecondaryContainer, 0xFFE8DEF8);

        root = findViewById(R.id.root);
        appBar = (AppBarLayout) findViewById(R.id.app_bar);
        toolbar = (MaterialToolbar) findViewById(R.id.toolbar);
        searchLayout = (TextInputLayout) findViewById(R.id.search_layout);
        searchEdit = (TextInputEditText) findViewById(R.id.search_edit);
        breadcrumbScroll = (HorizontalScrollView) findViewById(R.id.breadcrumb_scroll);
        breadcrumb = (LinearLayout) findViewById(R.id.breadcrumb);
        chipGroup = (ChipGroup) findViewById(R.id.chip_group);
        progress = findViewById(R.id.progress);
        recycler = (RecyclerView) findViewById(R.id.recycler);
        emptyState = findViewById(R.id.empty_state);
        emptyTitle = (TextView) findViewById(R.id.empty_title);
        emptyMessage = (TextView) findViewById(R.id.empty_message);
        emptyAction = (MaterialButton) findViewById(R.id.empty_action);
        fab = (ExtendedFloatingActionButton) findViewById(R.id.fab);

        setupToolbar();
        setupInsets();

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

        View.OnClickListener chipClick = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int id = v.getId();
                if (id == R.id.as_chip_images) filter = F_IMAGES;
                else if (id == R.id.as_chip_files) filter = F_FILES;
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
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {
            }

            @Override
            public void onTextChanged(CharSequence s, int a, int b, int c) {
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

        purgeTrashAsync(new File(getCacheDir(), "as_trash"));
        refresh();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        io.shutdown();
        super.onDestroy();
    }

    private void setupToolbar() {
        toolbar.setTitle(StringResourceManager.a().a((Context) this, R.string.ui_asset_manager));
        toolbar.inflateMenu(R.menu.manage_assets_menu);
        syncMenuChecks();
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleBack();
            }
        });
        toolbar.setOnMenuItemClickListener(new androidx.appcompat.widget.Toolbar.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                int id = item.getItemId();
                if (id == R.id.as_action_search) {
                    setSearchVisible(searchLayout.getVisibility() != View.VISIBLE);
                } else if (id == R.id.as_action_import) {
                    showLoadDialog();
                } else if (id == R.id.as_sort_name) {
                    setSort(SORT_NAME);
                } else if (id == R.id.as_sort_date) {
                    setSort(SORT_DATE);
                } else if (id == R.id.as_sort_size) {
                    setSort(SORT_SIZE);
                } else if (id == R.id.as_sort_type) {
                    setSort(SORT_TYPE);
                } else if (id == R.id.as_sort_desc) {
                    sortDesc = !sortDesc;
                    savePrefs();
                    syncMenuChecks();
                    applyFilter();
                } else if (id == R.id.as_action_folders_first) {
                    foldersFirst = !foldersFirst;
                    savePrefs();
                    syncMenuChecks();
                    applyFilter();
                } else if (id == R.id.as_action_refresh) {
                    refresh();
                } else {
                    return false;
                }
                return true;
            }
        });
    }

    private void syncMenuChecks() {
        Menu m = toolbar.getMenu();
        int id = R.id.as_sort_name;
        if (sortBy == SORT_DATE) id = R.id.as_sort_date;
        else if (sortBy == SORT_SIZE) id = R.id.as_sort_size;
        else if (sortBy == SORT_TYPE) id = R.id.as_sort_type;
        MenuItem a = m.findItem(id);
        if (a != null) a.setChecked(true);
        MenuItem d = m.findItem(R.id.as_sort_desc);
        if (d != null) d.setChecked(sortDesc);
        MenuItem f = m.findItem(R.id.as_action_folders_first);
        if (f != null) f.setChecked(foldersFirst);
    }

    private void setSort(int by) {
        sortBy = by;
        savePrefs();
        syncMenuChecks();
        applyFilter();
    }

    private void savePrefs() {
        prefs.edit().putInt(PREF_SORT, sortBy).putBoolean(PREF_DESC, sortDesc)
                .putBoolean(PREF_FOLDERS_FIRST, foldersFirst).apply();
    }

    private void setupInsets() {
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
                applyFilter();
            }
        }
    }

    private void clearFilters() {
        filter = F_ALL;
        chipGroup.check(R.id.as_chip_all);
        if (searchLayout.getVisibility() == View.VISIBLE) setSearchVisible(false);
        else applyFilter();
    }

    private void handleBack() {
        if (searchLayout.getVisibility() == View.VISIBLE) {
            setSearchVisible(false);
            return;
        }
        if (assetModel.navigateUp()) {
            clearSearchQuiet();
            refresh();
        } else {
            finish();
        }
    }

    private void clearSearchQuiet() {
        handler.removeCallbacks(searchRunnable);
        query = "";
        if (searchLayout.getVisibility() == View.VISIBLE) {
            searchEdit.setText("");
            searchLayout.setVisibility(View.GONE);
        }
    }

    // ------------------------------------------------------------------ data

    private boolean isRoot() {
        String cur = new File(assetModel.getCurrentPath()).getAbsolutePath();
        return cur.equals(new File(fpu.getPathAssets(sc_id)).getAbsolutePath());
    }

    /** Re-reads the current folder through the model (same call as before) and rebuilds the list. */
    private void refresh() {
        if (!FileUtil.isExistFile(fpu.getPathAssets(sc_id))) {
            FileUtil.makeDir(fpu.getPathAssets(sc_id));
        }
        assetModel.loadAssets();

        allEntries.clear();
        for (int i = 0; i < assetModel.getItemCount(); i++) {
            AssetItem item = assetModel.getItem(i);
            if (item == null) continue;
            Entry e = new Entry();
            e.path = item.getPath();
            e.name = item.getName();
            e.dir = item.isFolder();
            e.image = item.isImage();
            File f = new File(e.path);
            e.modified = f.lastModified();
            if (e.dir) {
                String[] l = f.list();
                e.children = l == null ? 0 : l.length;
            } else {
                e.size = f.length();
            }
            allEntries.add(e);
        }
        updateBreadcrumb();
        applyFilter();
    }

    private void applyFilter() {
        shown.clear();
        for (int i = 0; i < allEntries.size(); i++) {
            Entry e = allEntries.get(i);
            if (query.length() > 0 && !e.name.toLowerCase(Locale.ROOT).contains(query)) continue;
            if (!e.dir) {
                if (filter == F_IMAGES && !e.image) continue;
                if (filter == F_FILES && e.image) continue;
            }
            shown.add(e);
        }
        sortEntries(shown, sortBy, sortDesc, foldersFirst);
        adapter.notifyDataSetChanged();
        updateEmpty();
        toolbar.setSubtitle(getResources().getQuantityString(R.plurals.as_items, shown.size(), shown.size()));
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

    private void updateEmpty() {
        boolean empty = shown.isEmpty();
        emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        if (!empty) return;
        if (query.length() > 0 || filter != F_ALL) {
            emptyTitle.setText(R.string.as_no_results_title);
            emptyMessage.setText(R.string.as_no_results_msg);
            emptyAction.setText(R.string.as_clear_filters);
            emptyActionMode = 1;
        } else {
            emptyTitle.setText(StringResourceManager.a().a((Context) this, R.string.manage_java_no_files));
            emptyMessage.setText("");
            emptyAction.setText(R.string.as_empty_action);
            emptyActionMode = 0;
        }
    }

    private void updateBreadcrumb() {
        breadcrumb.removeAllViews();
        String rootPath = new File(fpu.getPathAssets(sc_id)).getAbsolutePath();
        List<File> chain = new ArrayList<File>();
        File d = new File(assetModel.getCurrentPath());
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
                sep.setImageResource(R.drawable.ic_as_chevron);
                sep.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                breadcrumb.addView(sep, new LinearLayout.LayoutParams(dp(20), dp(20)));
            }
            Chip chip = new Chip(this);
            chip.setText(f.getName());
            if (i == 0) {
                chip.setChipIconResource(R.drawable.ic_as_home);
                chip.setChipIconVisible(true);
            }
            if (last) {
                chip.setChipBackgroundColor(ColorStateList.valueOf(cSecondaryContainer));
            } else {
                chip.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (busy) return;
                        assetModel.navigateToFolder(f.getAbsolutePath());
                        clearSearchQuiet();
                        refresh();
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

    // ------------------------------------------------------------------ adapter

    private class EntryHolder extends RecyclerView.ViewHolder {
        final com.google.android.material.card.MaterialCardView card;
        final ImageView icon;
        final TextView title;
        final TextView meta;
        final ImageView more;

        EntryHolder(View v) {
            super(v);
            card = (com.google.android.material.card.MaterialCardView) v;
            icon = (ImageView) v.findViewById(R.id.icon);
            title = (TextView) v.findViewById(R.id.title);
            meta = (TextView) v.findViewById(R.id.meta);
            more = (ImageView) v.findViewById(R.id.more);
        }
    }

    private class EntryAdapter extends RecyclerView.Adapter<EntryHolder> {

        @NonNull
        @Override
        public EntryHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.manage_assets_item_m3, parent, false);
            final EntryHolder h = new EntryHolder(v);
            v.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Entry e = entryAt(h.getAdapterPosition());
                    if (e != null) onEntryClick(e);
                }
            });
            // long press = the same action menu as the "more" button (as before)
            v.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View view) {
                    Entry e = entryAt(h.getAdapterPosition());
                    if (e == null) return false;
                    showItemMenu(h.more, e);
                    return true;
                }
            });
            h.more.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Entry e = entryAt(h.getAdapterPosition());
                    if (e != null) showItemMenu(h.more, e);
                }
            });
            return h;
        }

        @Override
        public void onBindViewHolder(@NonNull EntryHolder h, int position) {
            Entry e = shown.get(position);
            h.title.setText(e.name);
            h.card.setCardBackgroundColor(cSurfaceHigh);

            try {
                if (e.dir) {
                    Glide.with(ManageAssetsActivity.this).clear(h.icon);
                    h.icon.setPadding(0, 0, 0, 0);
                    h.icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
                    h.icon.setImageResource(R.drawable.ic_folder_48dp);
                } else if (e.image) {
                    h.icon.setPadding(0, 0, 0, 0);
                    h.icon.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    Glide.with(ManageAssetsActivity.this).load(new File(e.path))
                            .signature(new ObjectKey(e.modified)).into(h.icon);
                } else {
                    Glide.with(ManageAssetsActivity.this).clear(h.icon);
                    h.icon.setPadding(dp(6), dp(6), dp(6), dp(6));
                    h.icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
                    h.icon.setImageResource(R.drawable.file_48_blue);
                }
            } catch (Exception ex) {
                h.icon.setImageResource(R.drawable.file_48_blue);
            }

            CharSequence meta;
            if (e.dir) {
                meta = getResources().getQuantityString(R.plurals.as_items, e.children, e.children);
            } else {
                meta = Formatter.formatShortFileSize(ManageAssetsActivity.this, e.size) + " \u00B7 "
                        + DateUtils.getRelativeTimeSpanString(e.modified, System.currentTimeMillis(),
                        DateUtils.MINUTE_IN_MILLIS, DateUtils.FORMAT_ABBREV_RELATIVE);
            }
            h.meta.setText(meta);
        }

        @Override
        public int getItemCount() {
            return shown.size();
        }
    }

    private Entry entryAt(int position) {
        if (position == RecyclerView.NO_POSITION || position < 0 || position >= shown.size()) return null;
        return shown.get(position);
    }

    private void onEntryClick(Entry e) {
        if (busy) return;
        if (e.dir) {
            assetModel.navigateToFolder(e.path);
            clearSearchQuiet();
            refresh();
        } else {
            AssetHelper.openFile(ManageAssetsActivity.this, e.path, e.name);
        }
    }

    private void showItemMenu(View anchor, final Entry e) {
        if (busy) return;
        PopupMenu pm = new PopupMenu(this, anchor, Gravity.END);
        pm.inflate(R.menu.manage_assets_item_menu);
        Menu m = pm.getMenu();
        m.findItem(R.id.as_item_edit).setVisible(!e.dir);     // "Edit" was only offered for files
        m.findItem(R.id.as_item_share).setVisible(!e.dir);
        pm.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                int id = item.getItemId();
                if (id == R.id.as_item_edit) {
                    AssetHelper.openFile(ManageAssetsActivity.this, e.path, e.name);
                } else if (id == R.id.as_item_rename) {
                    showRenameDialog(e);
                } else if (id == R.id.as_item_duplicate) {
                    showDuplicateDialog(e);
                } else if (id == R.id.as_item_copy_path) {
                    ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("path", e.path));
                    snack(getString(R.string.as_copied));
                } else if (id == R.id.as_item_share) {
                    shareFile(e);
                } else if (id == R.id.as_item_info) {
                    showInfoDialog(e);
                } else if (id == R.id.as_item_delete) {
                    confirmDelete(e);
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
            send.setType(e.image ? "image/*" : "*/*");
            send.putExtra(Intent.EXTRA_STREAM, Uri.fromFile(new File(e.path)));
            startActivity(Intent.createChooser(send, e.name));
        } catch (ActivityNotFoundException ex) {
            snack(getString(R.string.as_no_app));
        }
    }

    // ------------------------------------------------------------------ create

    private void showCreateDialog() {
        if (busy) return;
        View body = LayoutInflater.from(this).inflate(R.layout.manage_assets_dialog_create, null);
        final MaterialButtonToggleGroup group = (MaterialButtonToggleGroup) body.findViewById(R.id.as_type_group);
        final MaterialButton fileBtn = (MaterialButton) body.findViewById(R.id.as_type_file);
        final TextInputLayout nameLayout = (TextInputLayout) body.findViewById(R.id.as_name_layout);
        final TextInputEditText nameEdit = (TextInputEditText) body.findViewById(R.id.as_name_edit);
        fileBtn.setText(StringResourceManager.a().a((Context) this, R.string.ui_file));
        group.check(R.id.as_type_file);

        final AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.as_create_title)
                .setView(body)
                .setNegativeButton(R.string.as_cancel, null)
                .setPositiveButton(R.string.as_create, null)
                .create();
        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        }
        nameEdit.requestFocus();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = String.valueOf(nameEdit.getText()).trim();
                String err = validateName(name, new File(assetModel.getCurrentPath()));
                if (err != null) {
                    nameLayout.setError(err);
                    return;
                }
                String currentPath = assetModel.getCurrentPath();
                boolean asFolder = group.getCheckedButtonId() == R.id.as_type_folder;
                if (asFolder) {
                    AssetHelper.createFolder(currentPath, name);
                } else {
                    AssetHelper.createFile(currentPath, name);
                }
                dialog.dismiss();
                if (new File(currentPath, name).exists()) {
                    snack(getString(R.string.as_created, name));
                } else {
                    snack(getString(R.string.as_create_failed, name));
                }
                refresh();
            }
        });
    }

    private String validateName(String name, File parent) {
        if (name.length() == 0) return getString(R.string.as_err_empty);
        if (name.indexOf('/') >= 0) return getString(R.string.as_err_invalid);
        if (new File(parent, name).exists()) return getString(R.string.as_err_exists, name);
        return null;
    }

    // ------------------------------------------------------------------ import (file picker unchanged)

    private void showLoadDialog() {
        if (busy) return;
        DialogProperties properties = new DialogProperties();
        properties.selection_mode = DialogConfigs.MULTI_MODE;
        properties.selection_type = DialogConfigs.FILE_AND_DIR_SELECT;
        properties.root = new File("/storage/emulated/0/");
        properties.error_dir = new File("/storage/emulated/0/");
        properties.offset = new File("/storage/emulated/0/");
        properties.extensions = null;

        FilePickerDialog dialog = new FilePickerDialog(this, properties);
        dialog.setTitle(StringResourceManager.a().a((Context) this, R.string.ui_select_an_asset_file));

        dialog.setDialogSelectionListener(new DialogSelectionListener() {
            @Override
            public void onSelectedFilePaths(String[] selections) {
                if (selections == null || selections.length == 0) return;
                handleImport(selections);
            }
        });
        dialog.show();
    }

    private void handleImport(String[] selections) {
        final List<String> files = new ArrayList<String>();
        for (int i = 0; i < selections.length; i++) files.add(selections[i]);
        final File dir = new File(assetModel.getCurrentPath());
        int conflicts = 0;
        for (int i = 0; i < files.size(); i++) {
            if (new File(dir, new File(files.get(i)).getName()).exists()) conflicts++;
        }
        if (conflicts == 0) {
            runImport(files, dir, true);
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.as_conflict_title)
                .setMessage(getString(R.string.as_conflict_msg, conflicts))
                .setNegativeButton(R.string.as_cancel, null)
                .setNeutralButton(R.string.as_skip_existing, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        runImport(files, dir, false);
                    }
                })
                .setPositiveButton(R.string.as_overwrite, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        runImport(files, dir, true);
                    }
                })
                .show();
    }

    private void runImport(final List<String> files, final File dir, final boolean overwrite) {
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
                    FileUtil.copyDirectory(src, dst);      // same call as before (files and folders)
                    ok++;
                }
                String msg = getString(R.string.as_imported, ok);
                if (skipped > 0) msg += " \u00B7 " + getString(R.string.as_skipped, skipped);
                return msg;
            }
        });
    }

    // ------------------------------------------------------------------ rename / duplicate

    private void showRenameDialog(final Entry e) {
        if (busy) return;
        View body = LayoutInflater.from(this).inflate(R.layout.manage_assets_dialog_input, null);
        final TextInputLayout til = (TextInputLayout) body.findViewById(R.id.as_input_layout);
        final TextInputEditText edit = (TextInputEditText) body.findViewById(R.id.as_input_edit);
        edit.setText(e.name);
        edit.setSelection(e.name.length());

        final AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.as_rename_title)
                .setView(body)
                .setNegativeButton(R.string.as_cancel, null)
                .setPositiveButton(R.string.as_save, null)
                .create();
        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        }
        edit.requestFocus();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String newName = String.valueOf(edit.getText()).trim();
                if (newName.equals(e.name)) {
                    dialog.dismiss();
                    return;
                }
                String err = validateName(newName, new File(assetModel.getCurrentPath()));
                if (err != null) {
                    til.setError(err);
                    return;
                }
                dialog.dismiss();
                String newPath = new File(assetModel.getCurrentPath(), newName).getAbsolutePath();
                AssetHelper.renameFile(e.path, newPath);   // same call as before
                if (new File(newPath).exists()) {
                    snack(getString(R.string.as_renamed, newName));
                } else {
                    snack(getString(R.string.as_rename_failed));
                }
                refresh();
            }
        });
    }

    private void showDuplicateDialog(final Entry e) {
        if (busy) return;
        View body = LayoutInflater.from(this).inflate(R.layout.manage_assets_dialog_input, null);
        final TextInputLayout til = (TextInputLayout) body.findViewById(R.id.as_input_layout);
        final TextInputEditText edit = (TextInputEditText) body.findViewById(R.id.as_input_edit);
        String ext = extWithDot(e.name);
        String base = ext.length() > 0 ? e.name.substring(0, e.name.length() - ext.length()) : e.name;
        String suggestion = base + "_copy" + ext;
        edit.setText(suggestion);
        edit.setSelection(base.length() + 5);

        final AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.as_duplicate_title)
                .setView(body)
                .setNegativeButton(R.string.as_cancel, null)
                .setPositiveButton(R.string.as_create, null)
                .create();
        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        }
        edit.requestFocus();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String newName = String.valueOf(edit.getText()).trim();
                final File parent = new File(assetModel.getCurrentPath());
                String err = validateName(newName, parent);
                if (err != null) {
                    til.setError(err);
                    return;
                }
                dialog.dismiss();
                runJob(new Job() {
                    @Override
                    public String run() throws Exception {
                        copyRecursive(new File(e.path), new File(parent, newName));
                        return getString(R.string.as_duplicated, newName);
                    }
                });
            }
        });
    }

    // ------------------------------------------------------------------ delete + undo

    private void confirmDelete(final Entry e) {
        if (busy) return;
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.as_delete_title)
                .setIcon(R.drawable.break_warning_96_red)
                .setMessage(getString(e.dir ? R.string.as_delete_msg_folder : R.string.as_delete_msg_file, e.name))
                .setNegativeButton(R.string.as_cancel, null)
                .setPositiveButton(R.string.as_delete, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        deleteEntry(e);
                    }
                })
                .show();
    }

    private void deleteEntry(final Entry e) {
        final File trashRoot = new File(getCacheDir(), "as_trash/" + System.currentTimeMillis());
        final File backup = new File(trashRoot, e.name);
        final boolean[] backedUp = {false};
        runJob(new Job() {
            @Override
            public String run() throws Exception {
                trashRoot.mkdirs();
                try {
                    copyRecursive(new File(e.path), backup);
                    backedUp[0] = true;
                } catch (IOException ex) {
                    backedUp[0] = false;      // delete anyway, just without Undo
                }
                FileUtil.deleteFile(e.path);
                return null;
            }
        }, new Done() {
            @Override
            public void onDone(String message, boolean ok) {
                if (!ok) {
                    snack(message);
                    return;
                }
                if (backedUp[0]) {
                    showUndo(e, backup, trashRoot);
                } else {
                    snack(StringResourceManager.a().a((Context) ManageAssetsActivity.this,
                            R.string.manage_java_deleted_successfully));
                }
            }
        });
    }

    private void showUndo(final Entry e, final File backup, final File trashRoot) {
        Snackbar sb = Snackbar.make(root, getString(R.string.as_deleted, e.name), Snackbar.LENGTH_LONG);
        sb.setDuration(UNDO_DURATION_MS);
        if (fab.getVisibility() == View.VISIBLE) sb.setAnchorView(fab);
        sb.setAction(R.string.as_undo, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                runJob(new Job() {
                    @Override
                    public String run() throws Exception {
                        File orig = new File(e.path);
                        if (!orig.exists()) copyRecursive(backup, orig);
                        deleteRecursive(trashRoot);
                        return getString(R.string.as_restored);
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

    // ------------------------------------------------------------------ properties

    private void showInfoDialog(Entry e) {
        final File f = new File(e.path);
        final StringBuilder sb = new StringBuilder();
        int typeRes = e.dir ? R.string.as_prop_folder : (e.image ? R.string.as_prop_image : R.string.as_prop_file);
        sb.append(getString(R.string.as_prop_name)).append(": ").append(e.name).append('\n');
        sb.append(getString(R.string.as_prop_type)).append(": ").append(getString(typeRes)).append('\n');
        sb.append(getString(R.string.as_prop_path)).append(": ").append(e.path).append('\n');
        sb.append(getString(R.string.as_prop_modified)).append(": ")
                .append(DateFormat.getDateTimeInstance().format(new Date(e.modified))).append('\n');
        final String base = sb.toString();
        final String sizeLabel = getString(R.string.as_prop_size) + ": ";

        final AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(e.name)
                .setMessage(base + sizeLabel + (e.dir ? getString(R.string.as_prop_calculating)
                        : Formatter.formatFileSize(this, e.size)))
                .setPositiveButton(R.string.as_ok, null)
                .show();

        if (e.dir) {
            try {
                io.execute(new Runnable() {
                    @Override
                    public void run() {
                        final long[] st = new long[3];
                        folderStats(f, st);
                        handler.post(new Runnable() {
                            @Override
                            public void run() {
                                if (isFinishing() || !dialog.isShowing()) return;
                                dialog.setMessage(base
                                        + getString(R.string.as_prop_contents) + ": "
                                        + getString(R.string.as_prop_contents_value, (int) st[0], (int) st[1]) + "\n"
                                        + sizeLabel + Formatter.formatFileSize(ManageAssetsActivity.this, st[2]));
                            }
                        });
                    }
                });
            } catch (RejectedExecutionException ignored) {
            }
        }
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

    private void updateProgress() {
        progress.setVisibility(busy ? View.VISIBLE : View.INVISIBLE);
    }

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
                        msg = getString(R.string.as_error, String.valueOf(t.getMessage()));
                    }
                    final String fMsg = msg;
                    final boolean fOk = ok;
                    handler.post(new Runnable() {
                        @Override
                        public void run() {
                            busy = false;
                            updateProgress();
                            if (isFinishing()) return;
                            if (done != null) done.onDone(fMsg, fOk);
                            else if (fMsg != null) snack(fMsg);
                            refresh();
                        }
                    });
                }
            });
        } catch (RejectedExecutionException ex) {
            busy = false;
            updateProgress();
        }
    }

    // ------------------------------------------------------------------ helpers

    private static String extWithDot(String name) {
        int i = name.lastIndexOf('.');
        return i > 0 ? name.substring(i) : "";
    }

    private static String extOf(String name) {
        return extWithDot(name).toLowerCase(Locale.ROOT);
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

    private void snack(String msg) {
        Snackbar s = Snackbar.make(root, msg, Snackbar.LENGTH_SHORT);
        if (fab.getVisibility() == View.VISIBLE) s.setAnchorView(fab);
        s.show();
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
