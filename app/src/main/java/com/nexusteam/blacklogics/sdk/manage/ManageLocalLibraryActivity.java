package com.nexusteam.sdk.manage;

import com.google.android.material.color.DynamicColors;
import com.nexusteam.internal.StringResourceManager;

import android.content.Context;
import android.content.DialogInterface;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.TextWatcher;
import android.text.style.BackgroundColorSpan;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.CompoundButton;
import android.widget.PopupMenu;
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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;

import com.google.gson.Gson;
import com.nexusteam.blacklogics.R;
import com.nexusteam.blacklogics.utils.FileUtil;
import com.nexusteam.sdk.project.library.LibraryDownloader;
import com.nexusteam.sdk.util.Helper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

/**
 * Local library manager, redesigned in Material 3 (Java 7, no lambdas).
 *
 * New: inline search with highlight, filter chips (All / Enabled / Disabled),
 * "enabled first" ordering, card rows that show the package name and what each
 * library contains (JAR, DEX, res, manifest, proguard, assets), switch to enable,
 * overflow menu with delete (now asks first and also removes the library from this
 * project), extended Import FAB that shrinks on scroll, empty states, insets.
 *
 * Unchanged: intent extra "sc_id", the local_library JSON entries (same keys:
 * name, packageName, resPath, jarPath, dexPath, manifestPath, pgRulesPath, assetsPath),
 * LibraryDownloader + D8/Dx choice, and the storage paths.
 *
 * Needs an AppCompat + Material 3 NoActionBar theme (e.g. Theme.AppCompatManager).
 */
public class ManageLocalLibraryActivity extends com.nexusteam.blacklogics.lib.base.LocaleBaseActivity
        implements LibraryDownloader.OnCompleteListener {

    private static final int FILTER_ALL = 0;
    private static final int FILTER_ENABLED = 1;
    private static final int FILTER_DISABLED = 2;
    private static final int SEARCH_DELAY_MS = 120;

    public String sc_id = "";

    private String local_lib_file = "";
    private String local_libs_path = "";
    private ArrayList<HashMap<String, Object>> project_used_libs = new ArrayList<HashMap<String, Object>>();

    private static class LibItem {
        String name = "";
        String packageName = "";
        String contents = "";
        boolean enabled;
    }

    private final List<LibItem> allLibs = new ArrayList<LibItem>();
    private final List<LibItem> shown = new ArrayList<LibItem>();
    private String query = "";
    private String pendingQuery = "";
    private int filter = FILTER_ALL;
    private boolean enabledFirst = false;
    private boolean binding = false;
    private int highlightColor;

    private View root;
    private AppBarLayout appBar;
    private MaterialToolbar toolbar;
    private TextInputEditText searchEdit;
    private Chip chipAll;
    private Chip chipOn;
    private Chip chipOff;
    private RecyclerView recycler;
    private View emptyState;
    private TextView emptyTitle;
    private TextView emptyMessage;
    private MaterialButton btnEmptyImport;
    private ExtendedFloatingActionButton fab;
    private LibraryAdapter adapter;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable searchRunnable = new Runnable() {
        @Override
        public void run() {
            query = pendingQuery;
            applyFilter(true);
        }
    };

    // ------------------------------------------------------------------ lifecycle

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.manage_local_library);
        if (getIntent().hasExtra("sc_id")) {
            sc_id = getIntent().getStringExtra("sc_id");
        }
        if (sc_id == null) sc_id = "";

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat bars = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        bars.setAppearanceLightStatusBars(!night);
        bars.setAppearanceLightNavigationBars(!night);

        root = findViewById(R.id.root);
        appBar = (AppBarLayout) findViewById(R.id.app_bar);
        toolbar = (MaterialToolbar) findViewById(R.id.toolbar);
        searchEdit = (TextInputEditText) findViewById(R.id.search_edit);
        chipAll = (Chip) findViewById(R.id.chip_all);
        chipOn = (Chip) findViewById(R.id.chip_on);
        chipOff = (Chip) findViewById(R.id.chip_off);
        recycler = (RecyclerView) findViewById(R.id.recycler);
        emptyState = findViewById(R.id.empty_state);
        emptyTitle = (TextView) findViewById(R.id.empty_title);
        emptyMessage = (TextView) findViewById(R.id.empty_message);
        btnEmptyImport = (MaterialButton) findViewById(R.id.btn_empty_import);
        fab = (ExtendedFloatingActionButton) findViewById(R.id.fab_import);

        highlightColor = MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorTertiaryContainer, 0x66FFEB3B);

        toolbar.setTitle(StringResourceManager.a().a((Context) this, R.string.ui_local_library_manager));
        toolbar.inflateMenu(R.menu.manage_local_library_menu);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        toolbar.setOnMenuItemClickListener(new MaterialToolbar.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                int id = item.getItemId();
                if (id == R.id.action_import) {
                    showDexerDialog();
                    return true;
                } else if (id == R.id.action_enabled_first) {
                    enabledFirst = !enabledFirst;
                    item.setChecked(enabledFirst);
                    applyFilter(false);
                    return true;
                }
                return false;
            }
        });

        View.OnClickListener importClick = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDexerDialog();
            }
        };
        fab.setOnClickListener(importClick);
        btnEmptyImport.setOnClickListener(importClick);

        adapter = new LibraryAdapter();
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);
        recycler.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView rv, int dx, int dy) {
                if (dy > 4) fab.shrink();
                else if (dy < -4) fab.extend();
            }

            @Override
            public void onScrollStateChanged(@NonNull RecyclerView rv, int newState) {
                if (newState == RecyclerView.SCROLL_STATE_DRAGGING && searchEdit.hasFocus()) {
                    WindowCompat.getInsetsController(getWindow(), searchEdit).hide(WindowInsetsCompat.Type.ime());
                    searchEdit.clearFocus();
                }
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(root, new OnApplyWindowInsetsListener() {
            @NonNull
            @Override
            public WindowInsetsCompat onApplyWindowInsets(@NonNull View v, @NonNull WindowInsetsCompat insets) {
                Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                        | WindowInsetsCompat.Type.displayCutout());
                appBar.setPadding(sb.left, sb.top, sb.right, 0);
                recycler.setPadding(sb.left, dp(4), sb.right, dp(96) + sb.bottom);
                CoordinatorLayout.LayoutParams lp = (CoordinatorLayout.LayoutParams) fab.getLayoutParams();
                lp.bottomMargin = dp(16) + sb.bottom;
                lp.rightMargin = dp(16) + sb.right;
                fab.setLayoutParams(lp);
                return insets;
            }
        });

        View.OnClickListener chipClick = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int id = v.getId();
                int f = FILTER_ALL;
                if (id == R.id.chip_on) f = FILTER_ENABLED;
                else if (id == R.id.chip_off) f = FILTER_DISABLED;
                if (f == filter) return;
                filter = f;
                applyFilter(true);
            }
        };
        chipAll.setOnClickListener(chipClick);
        chipOn.setOnClickListener(chipClick);
        chipOff.setOnClickListener(chipClick);

        searchEdit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                pendingQuery = s.toString().trim().toLowerCase(Locale.US);
                handler.removeCallbacks(searchRunnable);
                handler.postDelayed(searchRunnable, SEARCH_DELAY_MS);
            }
        });
        searchEdit.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    WindowCompat.getInsetsController(getWindow(), searchEdit).hide(WindowInsetsCompat.Type.ime());
                    searchEdit.clearFocus();
                    return true;
                }
                return false;
            }
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();
            }
        });

        loadFiles();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    // ------------------------------------------------------------------ import

    private void showDexerDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.ml_dexer_title)
                .setMessage(StringResourceManager.a().a((Context) this, R.string.ui_would_you_like_to_use_dx))
                .setPositiveButton(R.string.ml_dexer_d8, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        new LibraryDownloader(ManageLocalLibraryActivity.this, true)
                                .showDialog(ManageLocalLibraryActivity.this);
                    }
                })
                .setNegativeButton(R.string.ml_dexer_dx, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        new LibraryDownloader(ManageLocalLibraryActivity.this, false)
                                .showDialog(ManageLocalLibraryActivity.this);
                    }
                })
                .setNeutralButton(StringResourceManager.a().a((Context) this, R.string.cancel), null)
                .show();
    }

    @Override
    public void onComplete() {
        loadFiles();
    }

    // ------------------------------------------------------------------ data

    @SuppressWarnings("unchecked")
    private void loadFiles() {
        allLibs.clear();
        project_used_libs = new ArrayList<HashMap<String, Object>>();

        local_libs_path = FileUtil.getExternalStorageDir().concat("/.blacklogics/libs/local_libs/");
        local_lib_file = FileUtil.getExternalStorageDir()
                .concat("/.blacklogics/data/")
                .concat(sc_id.concat("/local_library"));

        if (!FileUtil.isExistFile(local_lib_file) || FileUtil.readFile(local_lib_file).equals("")) {
            FileUtil.writeFile(local_lib_file, "[]");
        } else {
            ArrayList<HashMap<String, Object>> parsed = (ArrayList<HashMap<String, Object>>)
                    new Gson().fromJson(FileUtil.readFile(local_lib_file), Helper.TYPE_MAP_LIST);
            if (parsed != null) project_used_libs = parsed;
        }

        ArrayList<String> dirs = new ArrayList<String>();
        FileUtil.listDir(local_libs_path, dirs);
        Collections.sort(dirs, String.CASE_INSENSITIVE_ORDER);

        for (int i = 0; i < dirs.size(); i++) {
            String path = dirs.get(i);
            if (!FileUtil.isDirectory(path)) continue;
            LibItem item = new LibItem();
            item.name = String.valueOf(Uri.parse(path).getLastPathSegment());
            item.enabled = isUsed(item.name);
            String base = local_libs_path.concat(item.name);
            if (FileUtil.isExistFile(base.concat("/config"))) {
                item.packageName = FileUtil.readFile(base.concat("/config")).trim();
            }
            item.contents = describe(base);
            allLibs.add(item);
        }
        applyFilter(false);
    }

    private boolean isUsed(String name) {
        for (int i = 0; i < project_used_libs.size(); i++) {
            Object n = project_used_libs.get(i).get("name");
            if (n != null && name.equals(n.toString())) return true;
        }
        return false;
    }

    private String describe(String base) {
        StringBuilder sb = new StringBuilder();
        if (FileUtil.isExistFile(base.concat("/classes.jar"))) append(sb, "JAR");
        if (FileUtil.isExistFile(base.concat("/classes.dex"))) append(sb, "DEX");
        if (FileUtil.isExistFile(base.concat("/res"))) append(sb, "res");
        if (FileUtil.isExistFile(base.concat("/AndroidManifest.xml"))) append(sb, "manifest");
        if (FileUtil.isExistFile(base.concat("/proguard.txt"))) append(sb, "proguard");
        if (FileUtil.isExistFile(base.concat("/assets"))) append(sb, "assets");
        return sb.toString();
    }

    private static void append(StringBuilder sb, String part) {
        if (sb.length() > 0) sb.append(" \u00B7 ");
        sb.append(part);
    }

    /** Same entry (same keys) the old checkbox handler wrote. */
    private HashMap<String, Object> buildEntry(String name) {
        String base = local_libs_path.concat(name);
        HashMap<String, Object> map = new HashMap<String, Object>();
        map.put("name", name);
        if (FileUtil.isExistFile(base.concat("/config"))) {
            map.put("packageName", FileUtil.readFile(base.concat("/config")));
        }
        if (FileUtil.isExistFile(base.concat("/res"))) {
            map.put("resPath", base.concat("/res"));
        }
        if (FileUtil.isExistFile(base.concat("/classes.jar"))) {
            map.put("jarPath", base.concat("/classes.jar"));
        }
        if (FileUtil.isExistFile(base.concat("/classes.dex"))) {
            map.put("dexPath", base.concat("/classes.dex"));
        }
        if (FileUtil.isExistFile(base.concat("/AndroidManifest.xml"))) {
            map.put("manifestPath", base.concat("/AndroidManifest.xml"));
        }
        if (FileUtil.isExistFile(base.concat("/proguard.txt"))) {
            map.put("pgRulesPath", base.concat("/proguard.txt"));
        }
        if (FileUtil.isExistFile(base.concat("/assets"))) {
            map.put("assetsPath", base.concat("/assets"));
        }
        return map;
    }

    private void removeUsed(String name) {
        for (int i = project_used_libs.size() - 1; i >= 0; i--) {
            Object n = project_used_libs.get(i).get("name");
            if (n != null && name.equals(n.toString())) project_used_libs.remove(i);
        }
    }

    private void saveUsed() {
        FileUtil.writeFile(local_lib_file, new Gson().toJson(project_used_libs));
    }

    private void onToggle(LibItem item, boolean checked) {
        item.enabled = checked;
        removeUsed(item.name);
        if (checked) project_used_libs.add(buildEntry(item.name));
        saveUsed();
        updateHeader();
    }

    private void confirmDelete(final LibItem item) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.ml_delete_title)
                .setMessage(getString(R.string.ml_delete_msg, item.name))
                .setNegativeButton(StringResourceManager.a().a((Context) this, R.string.cancel), null)
                .setPositiveButton(R.string.ml_delete, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        FileUtil.deleteFile(local_libs_path.concat(item.name));
                        removeUsed(item.name);
                        saveUsed();
                        Snackbar.make(root, R.string.ml_deleted, Snackbar.LENGTH_SHORT).show();
                        loadFiles();
                    }
                })
                .show();
    }

    // ------------------------------------------------------------------ filter / header

    private void applyFilter(boolean scrollTop) {
        shown.clear();
        for (int pass = 0; pass < (enabledFirst ? 2 : 1); pass++) {
            for (int i = 0; i < allLibs.size(); i++) {
                LibItem item = allLibs.get(i);
                if (enabledFirst && item.enabled != (pass == 0)) continue;
                if (matches(item)) shown.add(item);
            }
        }
        adapter.notifyDataSetChanged();
        if (scrollTop) recycler.scrollToPosition(0);
        updateHeader();
        updateEmpty();
    }

    private boolean matches(LibItem item) {
        if (filter == FILTER_ENABLED && !item.enabled) return false;
        if (filter == FILTER_DISABLED && item.enabled) return false;
        if (query.length() > 0) {
            return item.name.toLowerCase(Locale.US).contains(query)
                    || item.packageName.toLowerCase(Locale.US).contains(query);
        }
        return true;
    }

    private int enabledCount() {
        int n = 0;
        for (int i = 0; i < allLibs.size(); i++) {
            if (allLibs.get(i).enabled) n++;
        }
        return n;
    }

    private void updateHeader() {
        int enabled = enabledCount();
        toolbar.setSubtitle(getResources().getQuantityString(R.plurals.ml_libraries, allLibs.size(), allLibs.size())
                + " \u00B7 " + getString(R.string.ml_enabled_count, enabled));
        chipOn.setText(getString(R.string.ml_chip_on, enabled));
    }

    private void updateEmpty() {
        boolean empty = shown.isEmpty();
        emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        if (!empty) return;
        if (allLibs.isEmpty()) {
            emptyTitle.setText(R.string.ml_empty_title);
            emptyMessage.setText(R.string.ml_empty_msg);
            btnEmptyImport.setVisibility(View.VISIBLE);
        } else if (query.length() > 0) {
            emptyTitle.setText(R.string.ml_empty_search_title);
            emptyMessage.setText(getString(R.string.ml_empty_search_msg, query));
            btnEmptyImport.setVisibility(View.GONE);
        } else {
            emptyTitle.setText(R.string.ml_empty_filter_title);
            emptyMessage.setText(R.string.ml_empty_filter_msg);
            btnEmptyImport.setVisibility(View.GONE);
        }
    }

    // ------------------------------------------------------------------ adapter

    private CharSequence highlight(String text) {
        if (query.length() == 0) return text;
        String lower = text.toLowerCase(Locale.US);
        if (lower.length() != text.length()) return text;
        SpannableString sp = new SpannableString(text);
        int from = 0;
        boolean any = false;
        while (true) {
            int i = lower.indexOf(query, from);
            if (i < 0) break;
            sp.setSpan(new BackgroundColorSpan(highlightColor), i, i + query.length(),
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            from = i + query.length();
            any = true;
        }
        return any ? sp : text;
    }

    private class LibraryAdapter extends RecyclerView.Adapter<LibraryAdapter.VH> {

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.manage_local_library_item, parent, false);
            final VH h = new VH(v);

            h.toggle.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton button, boolean checked) {
                    if (binding) return;
                    int p = h.getAdapterPosition();
                    if (p == RecyclerView.NO_POSITION || p >= shown.size()) return;
                    onToggle(shown.get(p), checked);
                }
            });
            v.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    h.toggle.toggle();
                }
            });
            h.more.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View anchor) {
                    final int p = h.getAdapterPosition();
                    if (p == RecyclerView.NO_POSITION || p >= shown.size()) return;
                    PopupMenu popup = new PopupMenu(ManageLocalLibraryActivity.this, anchor);
                    popup.getMenu().add(0, 0, 0, R.string.ml_delete);
                    popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                        @Override
                        public boolean onMenuItemClick(MenuItem menuItem) {
                            if (p < shown.size()) confirmDelete(shown.get(p));
                            return true;
                        }
                    });
                    popup.show();
                }
            });
            return h;
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            LibItem item = shown.get(position);
            h.name.setText(highlight(item.name));
            if (item.packageName.length() == 0) {
                h.pkg.setVisibility(View.GONE);
            } else {
                h.pkg.setVisibility(View.VISIBLE);
                h.pkg.setText(highlight(item.packageName));
            }
            if (item.contents.length() == 0) {
                h.contents.setVisibility(View.GONE);
            } else {
                h.contents.setVisibility(View.VISIBLE);
                h.contents.setText(item.contents);
            }
            binding = true;
            h.toggle.setChecked(item.enabled);
            binding = false;
        }

        @Override
        public int getItemCount() {
            return shown.size();
        }

        class VH extends RecyclerView.ViewHolder {
            final TextView name;
            final TextView pkg;
            final TextView contents;
            final SwitchMaterial toggle;
            final MaterialButton more;

            VH(View v) {
                super(v);
                name = (TextView) v.findViewById(R.id.lib_name);
                pkg = (TextView) v.findViewById(R.id.lib_package);
                contents = (TextView) v.findViewById(R.id.lib_contents);
                toggle = (SwitchMaterial) v.findViewById(R.id.lib_switch);
                more = (MaterialButton) v.findViewById(R.id.lib_more);
            }
        }
    }
}
