package com.nexusteam.blacklogics.projects;

import android.Manifest;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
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
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.color.DynamicColors;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import com.nexusteam.blacklogics.AppSettingsActivity;
import com.nexusteam.blacklogics.DesignActivity;
import com.nexusteam.blacklogics.DonateActivity;
import com.nexusteam.blacklogics.JavaToSmaliActivity;
import com.nexusteam.blacklogics.NewKeyStoreActivity;
import com.nexusteam.blacklogics.R;
import com.nexusteam.blacklogics.WebToApkActivity;
import com.nexusteam.blacklogics.activities.AboutTeamActivity;
import com.nexusteam.blacklogics.lib.language.LanguageManager;
import com.nexusteam.blacklogics.manager.BackupManager;
import com.nexusteam.blacklogics.manager.BlbBackup;
import com.nexusteam.blacklogics.manager.ProjectSettingsManager;
import com.nexusteam.blacklogics.sdk.util.BlockWrite;
import com.nexusteam.blacklogics.design.ExportProjectActivity;
import com.nexusteam.blacklogics.ui.CrashLogUpdateNotice;
import com.nexusteam.blacklogics.ui.ProjectSettingsBuilder;
import com.nexusteam.internal.StringResourceManager;
import com.nexusteam.internal.editor.manage.projects.MyProjectSettingActivity;
import com.nexusteam.internal.fe;
import com.nexusteam.internal.help.ProgramInfoActivity;
import com.nexusteam.internal.jq;
import com.nexusteam.internal.kr;
import com.nexusteam.internal.lib.base.BaseAppCompatActivity;
import com.nexusteam.internal.mc;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;

/**
 * Material 3 project list.
 *
 * Theme: @style/Theme.AppCompatManager (Material 3 DayNight, NoActionBar) in the manifest.
 * Pure Java 7: no lambdas, no method references.
 *
 * Everything that talks to the app's internals (mc / kr / fe / jq, BackupManager, BlockWrite,
 * DesignActivity extras, MyProjectSettingActivity extras, storage permission flow, delete task)
 * is unchanged. Only the UI layer was rebuilt.
 */
public class MyProjectsActivity extends BaseAppCompatActivity implements View.OnClickListener {

    private static final boolean USE_DYNAMIC_COLORS = true;
    /** Set to false to fall back to fitsSystemWindows if the base activity manages the window itself. */
    private static final boolean EDGE_TO_EDGE = true;

    private static final int REQ_CREATE_OR_UPDATE = 206;
    private static final int REQ_DESIGN = 204;
    private static final int REQ_STORAGE_LEGACY = 1000;
    private static final int REQ_PICK_BLB = 207;

    /** Backup / restore entries are added in code, so no menu xml has to change. */
    private static final int MENU_BACKUP = 9101;
    private static final int MENU_EXPORT = 9102;
    private static final int MENU_RESTORE = 9102;

    private static final String PREFS = "my_projects_prefs";
    private static final String PREF_SORT = "sort";
    private static final String PREF_OPENED = "opened_";

    private static final int SORT_NEWEST = 0;
    private static final int SORT_OPENED = 1;
    private static final int SORT_NAME_ASC = 2;
    private static final int SORT_NAME_DESC = 3;

    private static final long CLICK_GUARD_MS = 600;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    private SharedPreferences prefs;

    private DrawerLayout drawer;
    private CoordinatorLayout coordinator;
    private AppBarLayout appBar;
    private MaterialToolbar toolbar;
    private TextInputLayout searchLayout;
    private TextInputEditText searchEdit;
    private TextView projectCount;
    private SwipeRefreshLayout swipeRefresh;
    private RecyclerView recycler;
    private View emptyState;
    private TextView emptyTitle;
    private TextView emptyMessage;
    private MaterialButton emptyAction;
    private ExtendedFloatingActionButton fab;

    /** All projects, sorted newest-first exactly like before (delete / edit use indexes into this list). */
    private ArrayList<HashMap<String, Object>> projectList = new ArrayList<>();
    /** What the screen shows: projectList filtered by the search text and ordered by the chosen sort. */
    private final ArrayList<HashMap<String, Object>> displayList = new ArrayList<>();
    private ProjectAdapter adapter;

    private int sortMode = SORT_NEWEST;
    private String query = "";
    private long lastClick;

    private int cSecondaryContainer;
    private int cOnSecondaryContainer;

    private BackupManager backUpRestore;
    private BlockWrite blockWrite;
    private AlertDialog storageDialog;
    /** true while a backup / restore / import task is running (only one at a time). */
    private boolean blbBusy;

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
    public void onCreate(Bundle savedInstanceState) {
        if (USE_DYNAMIC_COLORS) com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        sortMode = prefs.getInt(PREF_SORT, SORT_NEWEST);

        if (EDGE_TO_EDGE) {
            WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
            boolean night = (getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            WindowInsetsControllerCompat bars =
                    WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
            bars.setAppearanceLightStatusBars(!night);
            bars.setAppearanceLightNavigationBars(!night);
        }

        setContentView(R.layout.myprojects_m3);

        cSecondaryContainer = MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorSecondaryContainer, 0xFFE8DEF8);
        cOnSecondaryContainer = MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorOnSecondaryContainer, 0xFF1D192B);

        bindViews();
        setupToolbar();
        setupInsets();
        setupDrawerAndFab();

        swipeRefresh.setColorSchemeColors(
                ContextCompat.getColor(this, R.color.xmas_shape),
                ContextCompat.getColor(this, R.color.xmas_leaf));
        swipeRefresh.setProgressBackgroundColorSchemeColor(MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorSurfaceContainerHigh, 0xFFECE6F0));
        swipeRefresh.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                swipeRefresh.setRefreshing(false);
                refreshProjects();
            }
        });

        recycler.setHasFixedSize(true);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProjectAdapter();
        recycler.setAdapter(adapter);
        recycler.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView rv, int dx, int dy) {
                if (dy > 4) fab.shrink();
                else if (dy < -4) fab.extend();
            }
        });

        searchEdit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {
            }

            @Override
            public void onTextChanged(CharSequence s, int a, int b, int c) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                query = s.toString().trim().toLowerCase(Locale.ROOT);
                applyView();
            }
        });

        emptyAction.setOnClickListener(this);

        backUpRestore = new BackupManager(this);
        backUpRestore.setOnImportListener(new BackupManager.OnImportListener() {
            @Override
            public void onImportSuccess(String newScId, String projectName) {
                refreshProjects();
            }

            @Override
            public void onImportError(String reason) {
                snack(getString(R.string.pr_import_failed, reason));
            }
        });

        blockWrite = new BlockWrite(this, new BlockWrite.BlockWriteCallback() {
            @Override
            public void onSuccess(String message) {
            }

            @Override
            public void onError(String error) {
            }
        });

        CrashLogUpdateNotice.showIfNeeded(this);
        // refreshProjects() runs in onResume (after the storage permission is granted)
    }

    private void bindViews() {
        drawer = findViewById(R.id._drawer);
        coordinator = findViewById(R.id._coordinator);
        appBar = findViewById(R.id.app_bar);
        toolbar = findViewById(R.id.baseTopLayout);
        searchLayout = findViewById(R.id.search_layout);
        searchEdit = findViewById(R.id.search_edit);
        projectCount = findViewById(R.id.project_count);
        swipeRefresh = findViewById(R.id.swipe_refresh);
        recycler = findViewById(R.id.myprojects);
        emptyState = findViewById(R.id.empty_state);
        emptyTitle = findViewById(R.id.empty_title);
        emptyMessage = findViewById(R.id.empty_message);
        emptyAction = findViewById(R.id.empty_action);
        fab = findViewById(R.id._fab);
    }

    private void setupToolbar() {
        toolbar.inflateMenu(R.menu.myprojects_m3_menu);
        MenuItem restoreItem = toolbar.getMenu().add(Menu.NONE, MENU_RESTORE, 900, R.string.bk_restore);
        restoreItem.setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        syncSortMenu();
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                drawer.openDrawer(GravityCompat.START);
            }
        });
        toolbar.setOnMenuItemClickListener(new androidx.appcompat.widget.Toolbar.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                int id = item.getItemId();
                if (id == R.id.pr_action_search) {
                    setSearchVisible(searchLayout.getVisibility() != View.VISIBLE);
                } else if (id == R.id.pr_sort_newest) {
                    setSort(SORT_NEWEST);
                } else if (id == R.id.pr_sort_opened) {
                    setSort(SORT_OPENED);
                } else if (id == R.id.pr_sort_name_asc) {
                    setSort(SORT_NAME_ASC);
                } else if (id == R.id.pr_sort_name_desc) {
                    setSort(SORT_NAME_DESC);
                } else if (id == R.id.pr_action_refresh) {
                    refreshProjects();
                } else if (id == MENU_RESTORE) {
                    showRestoreDialog();
                } else {
                    return false;
                }
                return true;
            }
        });
    }

    private void syncSortMenu() {
        int id = R.id.pr_sort_newest;
        if (sortMode == SORT_OPENED) id = R.id.pr_sort_opened;
        else if (sortMode == SORT_NAME_ASC) id = R.id.pr_sort_name_asc;
        else if (sortMode == SORT_NAME_DESC) id = R.id.pr_sort_name_desc;
        MenuItem item = toolbar.getMenu().findItem(id);
        if (item != null) item.setChecked(true);
    }

    private void setSort(int mode) {
        sortMode = mode;
        prefs.edit().putInt(PREF_SORT, mode).apply();
        syncSortMenu();
        applyView();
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
        }
    }

    private void setupInsets() {
        final LinearLayout navView = findViewById(R.id._nav_view);
        if (!EDGE_TO_EDGE) {
            coordinator.setFitsSystemWindows(true);
            return;
        }
        ViewCompat.setOnApplyWindowInsetsListener(coordinator, new OnApplyWindowInsetsListener() {
            @NonNull
            @Override
            public WindowInsetsCompat onApplyWindowInsets(@NonNull View v,
                                                          @NonNull WindowInsetsCompat insets) {
                Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                        | WindowInsetsCompat.Type.displayCutout());
                appBar.setPadding(sb.left, sb.top, sb.right, 0);
                recycler.setPadding(dpi(16) + sb.left, dpi(4), dpi(16) + sb.right, dpi(96) + sb.bottom);
                CoordinatorLayout.LayoutParams lp = (CoordinatorLayout.LayoutParams) fab.getLayoutParams();
                lp.bottomMargin = dpi(16) + sb.bottom;
                lp.rightMargin = dpi(16) + sb.right;
                lp.leftMargin = dpi(16) + sb.left;
                fab.setLayoutParams(lp);
                return insets;
            }
        });
        ViewCompat.setOnApplyWindowInsetsListener(navView, new OnApplyWindowInsetsListener() {
            @NonNull
            @Override
            public WindowInsetsCompat onApplyWindowInsets(@NonNull View v,
                                                          @NonNull WindowInsetsCompat insets) {
                Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                navView.setPadding(0, sb.top, 0, sb.bottom);
                return insets;
            }
        });
    }

    // ------------------------------------------------------------------ drawer + fab

    private void setupDrawerAndFab() {
        LinearLayout navView = findViewById(R.id._nav_view);

        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openCreateProject();
            }
        });

        com.nexusteam.blacklogics.ui.DrawerMenu.setup(this, drawer, navView, ProgramInfoActivity.class);
    }

    @Override
    public void onBackPressed() {
        if (drawer != null && drawer.isDrawerOpen(GravityCompat.START)) {
            drawer.closeDrawer(GravityCompat.START);
        } else if (searchLayout != null && searchLayout.getVisibility() == View.VISIBLE) {
            setSearchVisible(false);
        } else {
            super.onBackPressed();
        }
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.empty_action) {
            if (query.length() > 0) setSearchVisible(false);
            else openCreateProject();
        }
    }

    // ------------------------------------------------------------------ navigation to other screens

    private void openCreateProject() {
        Intent i = new Intent(this, MyProjectSettingActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        i.putExtra("sc_id", "");
        i.putExtra("is_update", false);
        startActivityForResult(i, REQ_CREATE_OR_UPDATE);
    }

    private HashMap<String, Object> findProject(String scId) {
        for (HashMap<String, Object> m : projectList) {
            if (scId.equals(kr.c(m, "sc_id"))) return m;
        }
        return null;
    }

    // MainActivity project click: same data goes to DesignActivity
    private void openDesign(String scId) {
        prefs.edit().putLong(PREF_OPENED + scId, System.currentTimeMillis()).apply();

        HashMap<String, Object> map = findProject(scId);
        String pkgName = map != null ? kr.c(map, "my_sc_pkg_name") : "";
        String varName = map != null ? kr.c(map, "sc_ver_name") : "1.0";
        String scName = map != null ? kr.c(map, "my_ws_name") : "";
        if (map != null && scName.isEmpty()) scName = kr.c(map, "my_app_name");
        int varCode = 1;
        try {
            if (map != null) varCode = Integer.parseInt(kr.c(map, "sc_ver_code"));
        } catch (NumberFormatException ignored) {
        }

        Intent i = new Intent(this, DesignActivity.class);
        i.putExtra("projectPath", new File(fe.q(), scId).getAbsolutePath());
        i.putExtra("sc_id", scId);
        i.putExtra("pkgName", pkgName);
        i.putExtra("varName", varName);
        i.putExtra("varCode", String.valueOf(varCode));
        i.putExtra("scName", scName);
        i.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivityForResult(i, REQ_DESIGN);
    }

    private void openEdit(int index) {
        if (index < 0 || index >= projectList.size()) return;
        String scId = kr.c(projectList.get(index), "sc_id");
        Intent i = new Intent(this, MyProjectSettingActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        i.putExtra("sc_id", scId);
        i.putExtra("is_update", true);
        i.putExtra("advanced_open", false);
        i.putExtra("index", index);
        startActivityForResult(i, REQ_CREATE_OR_UPDATE);
    }

    private void openProjectSettings(HashMap<String, Object> map) {
        String scId = kr.c(map, "sc_id");
        ProjectSettingsManager settings = new ProjectSettingsManager(scId);
        settings.load(MyProjectsActivity.this);
        ProjectSettingsBuilder dialog = new ProjectSettingsBuilder(MyProjectsActivity.this, settings);
        dialog.show();
    }

    /**
     * Project ko Android Studio structure me export karne wali screen.
     * ExportProjectActivity project id "sc_id" extra se padhti hai.
     */
    private void openExportProject(String scId) {
        if (scId == null || scId.trim().isEmpty()) {
            snack("Project id nahi mila");
            return;
        }
        try {
            Intent intent = new Intent(MyProjectsActivity.this, ExportProjectActivity.class);
            intent.putExtra("sc_id", scId);
            startActivity(intent);
        } catch (Throwable t) {
            snack("Export screen khul nahi payi: " + t.getMessage());
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQ_CREATE_OR_UPDATE) {
            if (resultCode == RESULT_OK) {
                refreshProjects();
                if (data != null && data.getBooleanExtra("is_new", false)) {
                    String scId = data.getStringExtra("sc_id");
                    if (scId != null && !scId.isEmpty()) openDesign(scId);
                }
            }
        } else if (requestCode == REQ_DESIGN) {
            if (resultCode == RESULT_OK) refreshProjects();
        } else if (requestCode == REQ_PICK_BLB) {
            if (resultCode == RESULT_OK && data != null && data.getData() != null) {
                if (blbBusy) {
                    snack(getString(R.string.bk_busy));
                } else {
                    new ImportBlbTask(this, data.getData()).execute();
                }
            }
        }
    }

    // ------------------------------------------------------------------ data

    public void refreshProjects() {
        projectList = mc.b();
        if (projectList == null) projectList = new ArrayList<>();
        if (!projectList.isEmpty()) {
            Collections.sort(projectList, new ProjectComparator());
        }
        applyView();
    }

    private int indexOfProject(HashMap<String, Object> map) {
        for (int i = 0; i < projectList.size(); i++) {
            if (projectList.get(i) == map) return i;
        }
        return -1;
    }

    private void applyView() {
        displayList.clear();
        for (int i = 0; i < projectList.size(); i++) {
            HashMap<String, Object> m = projectList.get(i);
            if (matches(m)) displayList.add(m);
        }
        sortDisplay();
        if (adapter != null) adapter.notifyDataSetChanged();
        updateEmptyAndCount();
    }

    private boolean matches(HashMap<String, Object> m) {
        if (query.length() == 0) return true;
        return kr.c(m, "my_ws_name").toLowerCase(Locale.ROOT).contains(query)
                || kr.c(m, "my_app_name").toLowerCase(Locale.ROOT).contains(query)
                || kr.c(m, "my_sc_pkg_name").toLowerCase(Locale.ROOT).contains(query);
    }

    private void sortDisplay() {
        if (sortMode == SORT_NEWEST) {
            Collections.sort(displayList, new ProjectComparator());
            return;
        }
        final int mode = sortMode;
        final SharedPreferences p = prefs;
        Collections.sort(displayList, new Comparator<HashMap<String, Object>>() {
            @Override
            public int compare(HashMap<String, Object> a, HashMap<String, Object> b) {
                if (mode == SORT_OPENED) {
                    long la = p.getLong(PREF_OPENED + kr.c(a, "sc_id"), 0L);
                    long lb = p.getLong(PREF_OPENED + kr.c(b, "sc_id"), 0L);
                    if (la != lb) return la > lb ? -1 : 1;
                    return kr.c(b, "sc_id").compareTo(kr.c(a, "sc_id"));
                }
                int r = displayName(a).compareToIgnoreCase(displayName(b));
                return mode == SORT_NAME_DESC ? -r : r;
            }
        });
    }

    private static String displayName(HashMap<String, Object> m) {
        String n = kr.c(m, "my_ws_name");
        return n.length() > 0 ? n : kr.c(m, "my_app_name");
    }

    private void updateEmptyAndCount() {
        boolean noProjects = projectList.isEmpty();
        boolean noMatches = !noProjects && displayList.isEmpty();
        emptyState.setVisibility(displayList.isEmpty() ? View.VISIBLE : View.GONE);

        if (noMatches) {
            emptyTitle.setText(R.string.pr_no_results_title);
            emptyMessage.setText(R.string.pr_no_results_msg);
            emptyAction.setText(R.string.pr_clear_search);
        } else if (noProjects) {
            emptyTitle.setText(R.string.pr_empty_title);
            emptyMessage.setText(R.string.pr_empty_msg);
            emptyAction.setText(StringResourceManager.a().a((Context) this,
                    R.string.myprojects_list_menu_title_create_a_new_project));
        }

        if (query.length() > 0) {
            projectCount.setText(getString(R.string.pr_projects_filtered,
                    displayList.size(), projectList.size()));
        } else {
            projectCount.setText(getResources().getQuantityString(R.plurals.pr_projects,
                    projectList.size(), projectList.size()));
        }
    }

    // ------------------------------------------------------------------ delete

    private void confirmDelete(final HashMap<String, Object> map) {
        final int index = indexOfProject(map);
        if (index < 0) return;
        String appName = kr.c(map, "my_app_name");
        new MaterialAlertDialogBuilder(this)
                .setTitle(StringResourceManager.a().a((Context) this, R.string.ui_delete_project))
                .setIcon(R.drawable.break_warning_96_red)
                .setMessage(StringResourceManager.a().a((Context) this,
                        R.string.ui_are_you_sure_you_want_to_5, appName))
                .setNegativeButton(StringResourceManager.a().a((Context) this,
                        R.string.common_word_cancel), null)
                .setPositiveButton(StringResourceManager.a().a((Context) this, R.string.delete),
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface d, int w) {
                                new DeleteProjectTask(MyProjectsActivity.this, index).execute();
                            }
                        })
                .show();
    }

    class DeleteProjectTask extends jq {
        private final int index;
        private String scId;
        private String deletedName = "";
        private File projectDir;

        DeleteProjectTask(Context ctx, int index) {
            super(ctx);
            this.index = index;
            MyProjectsActivity.this.a(this);
            MyProjectsActivity.this.m();
        }

        @Override
        public void a() {
            if (index < 0 || index >= projectList.size()) return;
            scId = kr.c(projectList.get(index), "sc_id");
            deletedName = displayName(projectList.get(index));
            projectDir = new File(fe.q() + File.separator + scId);

            mc.a(scId);

            deleteExtraResources(scId);
            deleteRecursive(projectDir);
        }

        @Override
        public void b() {
            MyProjectsActivity.this.o();
            if (scId != null) prefs.edit().remove(PREF_OPENED + scId).apply();
            refreshProjects();
            snack(getString(R.string.pr_deleted, deletedName));
        }

        @Override
        public void a(String err) {
            MyProjectsActivity.this.o();
        }
    }

    private void deleteExtraResources(String scId) {
        String base = "/storage/emulated/0/.blacklogics/";
        String[] types = {"images", "icon", "sounds", "font"};
        for (String t : types) {
            deleteRecursive(new File(base + "resources/" + t + File.separator + scId));
        }
        deleteRecursive(new File(base + "mysc" + File.separator + scId));
        deleteRecursive(new File(base + "data" + File.separator + scId));
        deleteRecursive(new File(base + "mysc/list" + File.separator + scId));
    }

    private boolean deleteRecursive(File f) {
        if (f == null || !f.exists()) return false;
        if (f.isDirectory()) {
            File[] children = f.listFiles();
            if (children != null) for (File c : children) deleteRecursive(c);
        }
        return f.delete();
    }

    // ------------------------------------------------------------------ details

    private void showDetails(HashMap<String, Object> map) {
        final String scId = kr.c(map, "sc_id");
        final File dir = new File(fe.q(), scId);
        final StringBuilder sb = new StringBuilder();
        sb.append(getString(R.string.pr_det_project)).append(": ").append(kr.c(map, "my_ws_name")).append('\n');
        sb.append(getString(R.string.pr_det_app)).append(": ").append(kr.c(map, "my_app_name")).append('\n');
        sb.append(getString(R.string.pr_det_package)).append(": ").append(kr.c(map, "my_sc_pkg_name")).append('\n');
        sb.append(getString(R.string.pr_det_version)).append(": ")
                .append(kr.c(map, "sc_ver_name")).append(" (").append(kr.c(map, "sc_ver_code")).append(")\n");
        sb.append(getString(R.string.pr_det_id)).append(": ").append(scId).append('\n');
        sb.append(getString(R.string.pr_det_path)).append(": ").append(dir.getAbsolutePath()).append('\n');
        if (dir.exists()) {
            sb.append(getString(R.string.pr_det_modified)).append(": ")
                    .append(DateFormat.getDateTimeInstance().format(new Date(dir.lastModified())))
                    .append('\n');
        }
        final String base = sb.toString();
        final String sizeLabel = getString(R.string.pr_det_size) + ": ";

        final AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(displayName(map))
                .setMessage(base + sizeLabel + getString(R.string.pr_det_calculating))
                .setPositiveButton(R.string.pr_ok, null)
                .show();

        try {
            io.execute(new Runnable() {
                @Override
                public void run() {
                    final long size = folderSize(dir);
                    handler.post(new Runnable() {
                        @Override
                        public void run() {
                            if (isFinishing() || !dialog.isShowing()) return;
                            dialog.setMessage(base + sizeLabel
                                    + Formatter.formatFileSize(MyProjectsActivity.this, size));
                        }
                    });
                }
            });
        } catch (RejectedExecutionException ignored) {
        }
    }

    private static long folderSize(File f) {
        if (f == null || !f.exists()) return 0;
        if (f.isFile()) return f.length();
        long total = 0;
        File[] list = f.listFiles();
        if (list != null) for (File c : list) total += folderSize(c);
        return total;
    }

    // ------------------------------------------------------------------ storage permission
    // Android 11+ => All files access, 10 and below => runtime popup (unchanged)

    private boolean hasStorageAccess() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return Environment.isExternalStorageManager();
        }
        return ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                == PackageManager.PERMISSION_GRANTED
                && ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void showStoragePermissionDialog() {
        if (storageDialog != null && storageDialog.isShowing()) return;

        final boolean allFiles = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R;
        String message = allFiles
                ? "BlackLogics needs \"All files access\" to load and save your projects.\n\n"
                + "Tap Grant, then turn on \"Allow access to manage all files\" for this app."
                : "BlackLogics needs storage permission to load and save your projects.";

        storageDialog = new MaterialAlertDialogBuilder(this)
                .setTitle(StringResourceManager.a().a((Context) this, R.string.ui_storage_permission_required_2))
                .setMessage(message)
                .setCancelable(false)
                .setPositiveButton(StringResourceManager.a().a((Context) this, R.string.ui_grant),
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface d, int which) {
                                requestStorageAccess();
                            }
                        })
                .setNegativeButton(StringResourceManager.a().a((Context) this, R.string.ui_exit),
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface d, int which) {
                                finish();
                            }
                        })
                .show();
    }

    private void requestStorageAccess() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                intent.addCategory("android.intent.category.DEFAULT");
                intent.setData(Uri.parse("package:" + getPackageName()));
                startActivity(intent);
            } catch (Exception e) {
                startActivity(new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION));
            }
        } else {
            ActivityCompat.requestPermissions(this, new String[]{
                    Manifest.permission.READ_EXTERNAL_STORAGE,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE}, REQ_STORAGE_LEGACY);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (backUpRestore != null) {
            backUpRestore.onRequestPermissionsResult(requestCode, permissions, grantResults);
        }
        if (requestCode == REQ_STORAGE_LEGACY) {
            if (hasStorageAccess()) refreshProjects();
            else openPermissionCenter();
        }
    }

    /** Permission Center (Material 3 screen) ek baar khola, loop se bachne ke liye flag. */
    private boolean permissionRedirected = false;

    @Override
    public void onResume() {
        super.onResume();
        if (hasStorageAccess()) {
            if (storageDialog != null && storageDialog.isShowing()) storageDialog.dismiss();
            refreshProjects();
            return;
        }
        // Pehle yahan seedha storage dialog aata tha. Ab pehli baar Material 3
        // PermissionCenterActivity khulta hai (Storage, Camera, Mic, Location ... sab ek jagah).
        if (!permissionRedirected) {
            permissionRedirected = true;
            openPermissionCenter();
        } else {
            // user grant kiye bina wapas aaya -> purana dialog (infinite loop se bachne ke liye)
            showStoragePermissionDialog();
        }
    }

    private void openPermissionCenter() {
        try {
            startActivity(new Intent(this,
                    com.nexusteam.blacklogics.permission.PermissionCenterActivity.class));
        } catch (Throwable t) {
            showStoragePermissionDialog();
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        if (blockWrite != null) blockWrite.writeMathBlocks();
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        io.shutdown();
        super.onDestroy();
    }

    // ------------------------------------------------------------------ adapter

    private boolean quickClick() {
        long now = System.currentTimeMillis();
        if (now - lastClick < CLICK_GUARD_MS) return true;
        lastClick = now;
        return false;
    }

    private void showItemMenu(View anchor, final HashMap<String, Object> map) {
        PopupMenu pm = new PopupMenu(this, anchor, Gravity.END);
        pm.inflate(R.menu.myprojects_item_menu);
        pm.getMenu().add(Menu.NONE, MENU_EXPORT, 800, "Export project");
        pm.getMenu().add(Menu.NONE, MENU_BACKUP, 900, R.string.bk_backup);
        pm.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                int id = item.getItemId();
                if (id == R.id.pr_item_open) {
                    openDesign(kr.c(map, "sc_id"));
                } else if (id == R.id.pr_item_edit) {
                    openEdit(indexOfProject(map));
                } else if (id == R.id.pr_item_settings) {
                    openProjectSettings(map);
                } else if (id == R.id.pr_item_copy_pkg) {
                    ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("package", kr.c(map, "my_sc_pkg_name")));
                    }
                    snack(getString(R.string.pr_copied));
                } else if (id == R.id.pr_item_details) {
                    showDetails(map);
                } else if (id == R.id.pr_item_delete) {
                    confirmDelete(map);
                } else if (id == MENU_EXPORT) {
                    openExportProject(kr.c(map, "sc_id"));
                } else if (id == MENU_BACKUP) {
                    startBackup(map);
                } else {
                    return false;
                }
                return true;
            }
        });
        pm.show();
    }

    public class ProjectAdapter extends RecyclerView.Adapter<ProjectViewHolder> {

        @NonNull
        @Override
        public ProjectViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new ProjectViewHolder(LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.myprojects_item_m3, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull ProjectViewHolder h, int position) {
            HashMap<String, Object> map = displayList.get(position);
            String scId = kr.c(map, "sc_id");

            h.icon.setImageResource(R.drawable.default_icon);

            if (kr.c(map, "sc_ver_code").isEmpty()) {
                map.put("sc_ver_code", "1");
                map.put("sc_ver_name", "1.0");
                mc.b(scId, map);
            }
            if (kr.a(map, "sketchware_ver") <= 0) {
                map.put("sketchware_ver", 61);
                mc.b(scId, map);
            }

            if (kr.b(map, "custom_icon")) {
                Uri uri;
                File iconFile = new File(fe.q() + File.separator + scId, "icon.png");
                if (Build.VERSION.SDK_INT >= 24) {
                    uri = FileProvider.getUriForFile(MyProjectsActivity.this,
                            getPackageName() + ".provider", iconFile);
                } else {
                    uri = Uri.fromFile(iconFile);
                }
                h.icon.setImageURI(uri);
            }

            h.projectName.setText(kr.c(map, "my_ws_name"));
            h.appName.setText(kr.c(map, "my_app_name"));
            h.packageName.setText(kr.c(map, "my_sc_pkg_name"));
            h.version.setText(String.format("%s (%s)",
                    kr.c(map, "sc_ver_name"), kr.c(map, "sc_ver_code")));
            // Christmas: alternate red and green per card
            int festive = ContextCompat.getColor(MyProjectsActivity.this,
                    position % 2 == 0 ? R.color.xmas_shape : R.color.xmas_leaf);
            h.card.setStrokeColor(festive);
            ViewCompat.setBackgroundTintList(h.version,
                    android.content.res.ColorStateList.valueOf(festive));
            h.version.setTextColor(0xFFFFFFFF);

            long opened = prefs.getLong(PREF_OPENED + scId, 0L);
            if (opened > 0) {
                h.lastOpened.setVisibility(View.VISIBLE);
                h.lastOpened.setText(getString(R.string.pr_opened_ago,
                        DateUtils.getRelativeTimeSpanString(opened, System.currentTimeMillis(),
                                DateUtils.MINUTE_IN_MILLIS, DateUtils.FORMAT_ABBREV_RELATIVE)));
            } else {
                h.lastOpened.setVisibility(View.GONE);
            }
        }

        @Override
        public int getItemCount() {
            return displayList.size();
        }
    }

    class ProjectViewHolder extends RecyclerView.ViewHolder {
        final MaterialCardView card;
        final View iconLayout;
        final ImageView icon;
        final TextView projectName;
        final TextView appName;
        final TextView packageName;
        final TextView version;
        final TextView lastOpened;
        final ImageView more;

        ProjectViewHolder(View item) {
            super(item);
            card = (MaterialCardView) item;
            iconLayout = item.findViewById(R.id.app_icon_layout);
            icon = item.findViewById(R.id.img_icon);
            projectName = item.findViewById(R.id.project_name);
            appName = item.findViewById(R.id.app_name);
            packageName = item.findViewById(R.id.package_name);
            version = item.findViewById(R.id.project_version);
            lastOpened = item.findViewById(R.id.last_opened);
            more = item.findViewById(R.id.more);

            card.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (quickClick()) return;
                    HashMap<String, Object> map = current();
                    if (map != null) openDesign(kr.c(map, "sc_id"));
                }
            });
            card.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    HashMap<String, Object> map = current();
                    if (map == null) return false;
                    showItemMenu(more, map);
                    return true;
                }
            });
            more.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    HashMap<String, Object> map = current();
                    if (map != null) showItemMenu(more, map);
                }
            });
            iconLayout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (quickClick()) return;
                    HashMap<String, Object> map = current();
                    if (map != null) openEdit(indexOfProject(map));
                }
            });
        }

        private HashMap<String, Object> current() {
            int p = getAdapterPosition();
            if (p == RecyclerView.NO_POSITION || p >= displayList.size()) return null;
            return displayList.get(p);
        }
    }

    static class ProjectComparator implements Comparator<HashMap<String, Object>> {
        @Override
        public int compare(HashMap<String, Object> a, HashMap<String, Object> b) {
            return kr.c(a, "sc_id").compareTo(kr.c(b, "sc_id")) * -1;
        }
    }

    // ------------------------------------------------------------------ backup / restore (.blb)
    // Same pattern as MyProjectSettingActivity: a jq task registered with the base activity
    // (a(this) cancels it in onDestroy), progress dialog = ka (a(OnCancelListener) / d(text) / p()).

    private void startBackup(HashMap<String, Object> map) {
        if (blbBusy) {
            snack(getString(R.string.bk_busy));
            return;
        }
        new BackupTask(this, kr.c(map, "sc_id"), displayName(map)).execute();
    }

    class BackupTask extends jq implements BlbBackup.Progress {
        private final String scId;
        private final String name;
        private File result;

        BackupTask(Context ctx, String scId, String name) {
            super(ctx);
            this.scId = scId;
            this.name = name;
            blbBusy = true;
            MyProjectsActivity.this.a(this);
            MyProjectsActivity.this.a(new DialogInterface.OnCancelListener() {
                @Override
                public void onCancel(DialogInterface d) {
                    BackupTask.this.cancel(true);
                }
            });
            MyProjectsActivity.this.d(getString(R.string.bk_backing_up, name));
        }

        @Override
        public void onStep(String message) {
            publishProgress(message);
        }

        @Override
        protected void onProgressUpdate(String... values) {
            if (values != null && values.length > 0) MyProjectsActivity.this.d(values[0]);
        }

        @Override
        public void a() {
            try {
                result = BlbBackup.createBackup(MyProjectsActivity.this.getApplicationContext(), scId, this);
            } catch (IOException e) {
                throw new RuntimeException(e.getMessage(), e);
            }
        }

        @Override
        public void b() {
            blbBusy = false;
            MyProjectsActivity.this.p();
            if (isFinishing() || result == null) return;
            new MaterialAlertDialogBuilder(MyProjectsActivity.this)
                    .setTitle(R.string.bk_backup_done_title)
                    .setMessage(getString(R.string.bk_backup_done_msg, result.getAbsolutePath(),
                            Formatter.formatFileSize(MyProjectsActivity.this, result.length())))
                    .setPositiveButton(R.string.pr_ok, null)
                    .show();
        }

        @Override
        public void a(String err) {
            blbBusy = false;
            MyProjectsActivity.this.p();
        }

        @Override
        protected void onCancelled() {
            blbBusy = false;
            MyProjectsActivity.this.p();
        }
    }

    // ---- restore: pick a backup

    private void showRestoreDialog() {
        if (blbBusy) {
            snack(getString(R.string.bk_busy));
            return;
        }
        final File[] files = BlbBackup.listBackups();
        MaterialAlertDialogBuilder b = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.bk_restore)
                .setNegativeButton(android.R.string.cancel, null)
                .setNeutralButton(R.string.bk_browse, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        pickBlbFile();
                    }
                });
        if (files.length == 0) {
            b.setMessage(getString(R.string.bk_no_backups, BlbBackup.backupDir().getAbsolutePath()));
        } else {
            String[] names = new String[files.length];
            for (int i = 0; i < files.length; i++) names[i] = files[i].getName();
            b.setItems(names, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface d, int which) {
                    onBlbChosen(files[which], false);
                }
            });
        }
        b.show();
    }

    private void pickBlbFile() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("*/*");
        try {
            startActivityForResult(i, REQ_PICK_BLB);
        } catch (Exception e) {
            snack(getString(R.string.bk_no_picker));
        }
    }

    /** temp = the file is our own cache copy of a picked file (deleted when we are done with it). */
    private void onBlbChosen(File file, boolean temp) {
        try {
            showRestoreConfirm(file, BlbBackup.readInfo(file), temp);
        } catch (IOException e) {
            if (temp) file.delete();
            snack(getString(R.string.pr_import_failed, e.getMessage()));
        }
    }

    private void showRestoreConfirm(final File file, final BlbBackup.Info info, final boolean temp) {
        if (isFinishing()) return;
        String title = info.projectName.length() > 0 ? info.projectName : info.appName;
        StringBuilder sb = new StringBuilder();
        sb.append(getString(R.string.pr_det_project)).append(": ").append(title).append('\n');
        sb.append(getString(R.string.pr_det_app)).append(": ").append(info.appName).append('\n');
        sb.append(getString(R.string.pr_det_package)).append(": ").append(info.packageName).append('\n');
        sb.append(getString(R.string.pr_det_version)).append(": ")
                .append(info.versionName).append(" (").append(info.versionCode).append(")\n");
        sb.append(getString(R.string.bk_created)).append(": ")
                .append(DateFormat.getDateTimeInstance().format(new Date(info.createdAt))).append('\n');
        sb.append(getString(R.string.pr_det_size)).append(": ")
                .append(Formatter.formatFileSize(this, info.fileSize));

        final boolean exists = findProject(info.scId) != null;
        MaterialAlertDialogBuilder b = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.bk_restore)
                .setNegativeButton(android.R.string.cancel, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        if (temp) file.delete();
                    }
                })
                .setOnCancelListener(new DialogInterface.OnCancelListener() {
                    @Override
                    public void onCancel(DialogInterface d) {
                        if (temp) file.delete();
                    }
                });
        if (exists) {
            sb.append("\n\n").append(getString(R.string.bk_exists_warn));
            b.setPositiveButton(R.string.bk_restore_as_copy, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface d, int w) {
                    startRestore(file, true, temp, info);
                }
            });
            b.setNeutralButton(R.string.bk_replace_existing, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface d, int w) {
                    startRestore(file, false, temp, info);
                }
            });
        } else {
            b.setPositiveButton(R.string.bk_restore_action, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface d, int w) {
                    startRestore(file, false, temp, info);
                }
            });
        }
        b.setMessage(sb.toString());
        b.show();
    }

    private void startRestore(File file, boolean asCopy, boolean temp, BlbBackup.Info info) {
        if (blbBusy) {
            snack(getString(R.string.bk_busy));
            if (temp) file.delete();
            return;
        }
        String title = info.projectName.length() > 0 ? info.projectName : info.appName;
        new RestoreTask(this, file, asCopy, temp, title).execute();
    }

    class RestoreTask extends jq implements BlbBackup.Progress {
        private final File file;
        private final boolean asCopy;
        private final boolean deleteWhenDone;
        private final String name;

        RestoreTask(Context ctx, File file, boolean asCopy, boolean deleteWhenDone, String name) {
            super(ctx);
            this.file = file;
            this.asCopy = asCopy;
            this.deleteWhenDone = deleteWhenDone;
            this.name = name;
            blbBusy = true;
            MyProjectsActivity.this.a(this);
            MyProjectsActivity.this.a(new DialogInterface.OnCancelListener() {
                @Override
                public void onCancel(DialogInterface d) {
                    RestoreTask.this.cancel(true);
                }
            });
            MyProjectsActivity.this.d(getString(R.string.bk_restoring, name));
        }

        @Override
        public void onStep(String message) {
            publishProgress(message);
        }

        @Override
        protected void onProgressUpdate(String... values) {
            if (values != null && values.length > 0) MyProjectsActivity.this.d(values[0]);
        }

        @Override
        public void a() {
            try {
                BlbBackup.restore(MyProjectsActivity.this.getApplicationContext(), file, asCopy, this);
            } catch (IOException e) {
                throw new RuntimeException(e.getMessage(), e);
            } finally {
                if (deleteWhenDone) file.delete();
            }
        }

        @Override
        public void b() {
            blbBusy = false;
            MyProjectsActivity.this.p();
            refreshProjects();
            snack(getString(R.string.bk_restored, name));
        }

        @Override
        public void a(String err) {
            blbBusy = false;
            MyProjectsActivity.this.p();
            refreshProjects();
        }

        @Override
        protected void onCancelled() {
            blbBusy = false;
            MyProjectsActivity.this.p();
            if (deleteWhenDone) file.delete();
            refreshProjects();
        }
    }

    /** Copies a file picked with the system picker into our cache and validates its header. */
    class ImportBlbTask extends jq {
        private final Uri uri;
        private final File cache;

        ImportBlbTask(Context ctx, Uri uri) {
            super(ctx);
            this.uri = uri;
            this.cache = new File(getCacheDir(), "import_" + System.currentTimeMillis() + "." + BlbBackup.EXTENSION);
            blbBusy = true;
            MyProjectsActivity.this.a(this);
            MyProjectsActivity.this.a(new DialogInterface.OnCancelListener() {
                @Override
                public void onCancel(DialogInterface d) {
                    ImportBlbTask.this.cancel(true);
                }
            });
            MyProjectsActivity.this.d(getString(R.string.bk_importing));
        }

        @Override
        public void a() {
            InputStream in = null;
            OutputStream out = null;
            boolean ok = false;
            try {
                in = getContentResolver().openInputStream(uri);
                if (in == null) throw new IOException("Cannot open file");
                out = new FileOutputStream(cache);
                byte[] buf = new byte[16 * 1024];
                int n;
                while ((n = in.read(buf)) > 0) {
                    if (isCancelled()) return;
                    out.write(buf, 0, n);
                }
                out.close();
                out = null;
                BlbBackup.readInfo(cache);   // throws if it is not a .blb
                ok = true;
            } catch (IOException e) {
                throw new RuntimeException(e.getMessage(), e);
            } finally {
                try {
                    if (in != null) in.close();
                } catch (IOException ignored) {
                }
                try {
                    if (out != null) out.close();
                } catch (IOException ignored) {
                }
                if (!ok) cache.delete();
            }
        }

        @Override
        public void b() {
            blbBusy = false;
            MyProjectsActivity.this.p();
            onBlbChosen(cache, true);
        }

        @Override
        public void a(String err) {
            blbBusy = false;
            MyProjectsActivity.this.p();
            cache.delete();
        }

        @Override
        protected void onCancelled() {
            blbBusy = false;
            MyProjectsActivity.this.p();
            cache.delete();
        }
    }

    // ------------------------------------------------------------------ helpers

    private void snack(String msg) {
        Snackbar s = Snackbar.make(coordinator, msg, Snackbar.LENGTH_SHORT);
        if (fab.getVisibility() == View.VISIBLE) s.setAnchorView(fab);
        s.show();
    }

    private int dpi(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
