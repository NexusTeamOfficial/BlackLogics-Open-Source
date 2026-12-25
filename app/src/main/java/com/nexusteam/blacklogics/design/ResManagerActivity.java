package com.nexusteam.blacklogics.design;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextWatcher;
import android.text.style.BackgroundColorSpan;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.content.res.ColorStateList;
import android.text.InputType;
import android.widget.ArrayAdapter;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.view.ActionMode;
import androidx.appcompat.widget.SearchView;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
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
import com.google.android.material.shape.ShapeAppearanceModel;
import com.google.android.material.slider.Slider;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import com.nexusteam.blacklogics.R;
import com.nexusteam.blacklogics.lib.language.LanguageManager;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Shared screen for every resource manager (colour, dimen, integer, bool, array, plurals, style).
 *
 * It works exactly like {@code StringManagerActivity}: it reads every XML file of
 *   /storage/emulated/0/.blacklogics/data/&lt;sc_id&gt;/files/resource/values[-xx]/
 * and lets the user search, filter, create, edit, move and delete entries, shows what is still
 * missing in a translation folder, and writes every change to disk immediately (undo in the
 * snackbar).
 *
 * Subclasses only describe the resource type:
 *   {@link #resTags()}      the XML tags handled, e.g. {"color"}
 *   {@link #titleRes()}     toolbar title
 *   {@link #newLabelRes()}  floating button label
 *   {@link #iconRes()}      empty-state icon
 *   {@link #defaultFile()}  file created for new entries, e.g. colors.xml
 *   {@link #defaultValue()} value used by "add missing"
 *   {@link #kindName()}     resource type name used inside messages
 *   {@link #groupMode()}    MODE_NONE for one-value types, MODE_ARRAY / MODE_PLURALS / MODE_STYLE
 *
 * Intent extras:
 *   "sc_id"    project id
 *   "res_dir"  (optional) full path of the resource folder, overrides the default
 *
 * Theme: @style/AppTheme, or @style/AppThemeExpressive for the M3 Expressive look
 */
public abstract class ResManagerActivity extends AppCompatActivity {

    protected static final int MODE_NONE = 0;
    protected static final int MODE_ARRAY = 1;
    protected static final int MODE_PLURALS = 2;
    protected static final int MODE_STYLE = 3;

    private static final boolean USE_DYNAMIC_COLORS = true;
    /**
     * Project data root: the only one. BlackLogics keeps every project in {@code .blacklogics},
     * so a save can never land in a leftover {@code .sketchware} tree.
     */
    private static final String DATA_ROOT = "/storage/emulated/0/.blacklogics/data/";
    private static final String BASE_FOLDER = "values";

    private static final String F_ALL = "\u0001all";
    private static final String F_UNUSED = "\u0001unused";
    private static final String F_ISSUES = "\u0001issues";
    private static final String F_MISSING = "\u0001missing";

    private static final int SORT_FILE = 0;
    private static final int SORT_NAME = 1;
    private static final int SORT_NAME_DESC = 2;
    private static final int SORT_VALUE = 3;
    private static final int SORT_HUE = 4;
    private static final int SORT_LUMA = 5;

    private static final int ISSUE_DUP = 1;
    private static final int ISSUE_EMPTY = 2;
    private static final int ISSUE_NAME = 4;
    private static final int ISSUE_VALUE = 8;
    private static final int ISSUE_PLURAL = 16;
    private static final int ISSUE_CYCLE = 32;

    private static final int T_ENTRY = 0;
    private static final int T_MISSING = 1;
    private static final int T_HEADER = 2;

    private static final java.util.regex.Pattern FILE_NAME =
            java.util.regex.Pattern.compile("[A-Za-z0-9_.\\-]+");
    private static final java.util.regex.Pattern LANG_CODE = java.util.regex.Pattern.compile(
            "^[a-z]{2,3}(-r[A-Z]{2})?$|^b\\+[A-Za-z]{2,3}(\\+[A-Za-z0-9]+)*$");

    /** Language names shown in the folder chip. Data only, never translated. */
    private static final Map<String, String> LANG_NAMES = new HashMap<String, String>();

    static {
        LANG_NAMES.put("as", "Assamese");
        LANG_NAMES.put("ahr", "Ahirani");
        LANG_NAMES.put("bgc", "Haryanvi");
        LANG_NAMES.put("bn", "Bengali");
        LANG_NAMES.put("gu", "Gujarati");
        LANG_NAMES.put("hi", "Hindi");
        LANG_NAMES.put("kn", "Kannada");
        LANG_NAMES.put("ml", "Malayalam");
        LANG_NAMES.put("mr", "Marathi");
        LANG_NAMES.put("or", "Odia");
        LANG_NAMES.put("pa", "Punjabi");
        LANG_NAMES.put("ta", "Tamil");
        LANG_NAMES.put("te", "Telugu");
        LANG_NAMES.put("ur", "Urdu");
    }

    // ------------------------------------------------------------------ subclass config

    /** XML tags this screen edits, e.g. {@code {"color"}}. */
    protected abstract String[] resTags();

    protected abstract int titleRes();

    protected abstract int newLabelRes();

    protected abstract int iconRes();

    /** File created when a new entry has to be written, e.g. {@code colors.xml}. */
    protected abstract String defaultFile();

    /** Value copied by "add missing" into a translation folder. */
    protected abstract String defaultValue();

    /** Resource type name used inside messages, e.g. "color". */
    protected abstract String kindName();

    /** One of the MODE_ constants. */
    protected int groupMode() {
        return MODE_NONE;
    }

    // ------------------------------------------------------------------ state

    private String scId;
    private File resRoot;
    private String folder = BASE_FOLDER;

    private final LinkedHashMap<String, ResXmlDoc> docs = new LinkedHashMap<String, ResXmlDoc>();
    private final LinkedHashMap<String, ResXmlDoc> baseDocs = new LinkedHashMap<String, ResXmlDoc>();
    /** key = tag + "|" + name, value = how often it appears in this folder */
    private final Map<String, Integer> nameCounts = new HashMap<String, Integer>();
    private final Map<String, ResXmlDoc.Entry> baseByName = new HashMap<String, ResXmlDoc.Entry>();
    private final Map<ResXmlDoc.Entry, Integer> issueMap = new HashMap<ResXmlDoc.Entry, Integer>();
    private final List<ResXmlDoc.Entry> missing = new ArrayList<ResXmlDoc.Entry>();
    private int readErrors = 0;

    private String filter = F_ALL;
    private String query = "";
    private int sortMode = SORT_FILE;

    private final Set<ResXmlDoc.Entry> selected = new HashSet<ResXmlDoc.Entry>();

    /** Snapshots of every loaded file, newest last, for the multi-step undo. */
    private final List<Map<File, String>> history = new ArrayList<Map<File, String>>();
    private static final int HISTORY_LIMIT = 25;

    /** Keys ({@code tag|name}) that the project source actually references. */
    private final Set<String> usedRefs = new HashSet<String>();
    private final Map<String, Integer> useCounts = new HashMap<String, Integer>();
    /** name to raw value of every colour of the current folder, for alias resolution. */
    private final Map<String, String> colorMap = new HashMap<String, String>();
    /** name to explicit parent of every style of the current folder. */
    private final Map<String, String> styleParents = new HashMap<String, String>();
    private boolean unusedScanned = false;
    private ActionMode actionMode;

    private final List<Row> rows = new ArrayList<Row>();

    // ------------------------------------------------------------------ views

    private CoordinatorLayout root;
    private AppBarLayout appBar;
    private MaterialToolbar toolbar;
    private RecyclerView recycler;
    private ExtendedFloatingActionButton fab;
    private ChipGroup chipGroup;
    private Chip chipLanguage;
    private View emptyState;
    private ImageView emptyIcon;
    private TextView emptyTitle;
    private TextView emptyMessage;
    private MenuItem searchItem;
    private SearchView searchView;
    private View progress;

    private ListAdapter adapter;
    private int hlBg;
    private int hlFg;
    private Drawable swipeIcon;
    private GradientDrawable swipeBg;

    /** Expressive shape morph: a card changes its corners while it is selected. */
    private ShapeAppearanceModel cardShape;
    private ShapeAppearanceModel cardShapeSelected;

    /** Live item counter of the open group editor, {@code null} when none is open. */
    private TextView itemCounter;

    /** One row of the group editor (style item / array item / plural item). */
    private static final class ItemRow {
        View view;
        TextInputLayout tilKey;
        MaterialAutoCompleteTextView etKey;
        TextInputLayout tilValue;
        TextInputEditText etValue;
    }

    // ------------------------------------------------------------------ lifecycle

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LanguageManager.apply(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        if (USE_DYNAMIC_COLORS) com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
        super.onCreate(savedInstanceState);

        scId = getIntent().getStringExtra("sc_id");
        if (scId == null) scId = "";
        resRoot = resolveRoot(scId, getIntent().getStringExtra("res_dir"));

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat bars = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        bars.setAppearanceLightStatusBars(!night);
        bars.setAppearanceLightNavigationBars(!night);

        setContentView(R.layout.res_manager);

        root = findViewById(R.id.root);
        appBar = findViewById(R.id.app_bar);
        toolbar = findViewById(R.id.toolbar);
        recycler = findViewById(R.id.recycler);
        fab = findViewById(R.id.fab);
        chipGroup = findViewById(R.id.chip_group);
        chipLanguage = findViewById(R.id.chip_language);
        // The folder (language) picker is a menu entry now; it no longer sits in the header.
        chipLanguage.setVisibility(View.GONE);
        emptyState = findViewById(R.id.empty_state);
        emptyIcon = findViewById(R.id.empty_icon);
        emptyTitle = findViewById(R.id.empty_title);
        emptyMessage = findViewById(R.id.empty_message);
        progress = findViewById(R.id.progress);

        cardShape = ShapeAppearanceModel.builder(this, R.style.ShapeAppearance_Rm_Card, 0).build();
        cardShapeSelected = ShapeAppearanceModel
                .builder(this, R.style.ShapeAppearance_Rm_Card_Selected, 0).build();

        hlBg = MaterialColors.getColor(this, com.google.android.material.R.attr.colorTertiaryContainer, 0xFFFFE08A);
        hlFg = MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnTertiaryContainer, 0xFF000000);

        toolbar.setTitle(titleRes());
        fab.setText(getString(newLabelRes()));
        emptyIcon.setImageResource(iconRes());
        fab.setIconResource(iconRes());

        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { handleBack(); }
        });

        adapter = new ListAdapter();
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);
        recycler.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override public void onScrolled(@NonNull RecyclerView rv, int dx, int dy) {
                if (actionMode != null) return;
                if (dy > 4) fab.shrink();
                else if (dy < -4) fab.extend();
            }
        });
        setupSwipe();

        ViewCompat.setOnApplyWindowInsetsListener(root, new OnApplyWindowInsetsListener() {
            @NonNull
            @Override
            public WindowInsetsCompat onApplyWindowInsets(@NonNull View v, @NonNull WindowInsetsCompat insets) {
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

        fab.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { showEditor(null, null); }
        });
        chipLanguage.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { showFolderDialog(); }
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() { handleBack(); }
        });

        reload();
    }

    /**
     * Resource folder of a project: the explicit path when given, otherwise
     * {@code .blacklogics/data/<sc_id>/files/resource/}.
     */
    static File resolveRoot(String scId, String custom) {
        if (custom != null && custom.length() > 0) return new File(custom);
        String id = scId == null ? "" : scId;
        return new File(DATA_ROOT + id + "/files/resource/");
    }

    private void handleBack() {
        if (actionMode != null) {
            actionMode.finish();
        } else if (searchItem != null && searchItem.isActionViewExpanded()) {
            searchItem.collapseActionView();
        } else {
            finish();
        }
    }

    // ------------------------------------------------------------------ menu

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.res_manager_menu, menu);
        searchItem = menu.findItem(R.id.action_search);
        searchView = (SearchView) searchItem.getActionView();
        searchView.setQueryHint(getString(R.string.rm_search_hint));
        searchView.setMaxWidth(Integer.MAX_VALUE);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override public boolean onQueryTextSubmit(String q) {
                searchView.clearFocus();
                return true;
            }
            @Override public boolean onQueryTextChange(String q) {
                query = q == null ? "" : q;
                applyFilter();
                return true;
            }
        });
        searchItem.setOnActionExpandListener(new MenuItem.OnActionExpandListener() {
            @Override public boolean onMenuItemActionExpand(MenuItem item) { return true; }
            @Override public boolean onMenuItemActionCollapse(MenuItem item) {
                if (query.length() > 0) {
                    query = "";
                    applyFilter();
                }
                return true;
            }
        });
        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        MenuItem fill = menu.findItem(R.id.action_fill_missing);
        if (fill != null) fill.setVisible(!BASE_FOLDER.equals(folder) && !missing.isEmpty());
        MenuItem scale = menu.findItem(R.id.action_scale);
        if (scale != null) scale.setVisible("dimen".equals(resTags()[0]));
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_undo) { undoLast(); return true; }
        if (id == R.id.action_find_unused) { findUnused(); return true; }
        if (id == R.id.action_add_all_languages) { addMissingToAllLanguages(); return true; }
        if (id == R.id.action_scale) { showScaleDialog(); return true; }
        if (id == R.id.action_sort) { showSortDialog(); return true; }
        if (id == R.id.action_language) { showFolderDialog(); return true; }
        if (id == R.id.action_new_file) { showNewFileDialog(); return true; }
        if (id == R.id.action_import) { importFromClipboard(); return true; }
        if (id == R.id.action_copy_visible) { copyVisibleXml(); return true; }
        if (id == R.id.action_fill_missing) { fillMissing(); return true; }
        if (id == R.id.action_reload) {
            reload();
            Snackbar.make(root, R.string.rm_reloaded, Snackbar.LENGTH_SHORT).setAnchorView(fab).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ------------------------------------------------------------------ loading

    private void reload() {
        selected.clear();
        if (actionMode != null) actionMode.finish();
        readErrors = 0;
        docs.clear();
        baseDocs.clear();
        loadFolder(folder, docs);
        if (!BASE_FOLDER.equals(folder)) loadFolder(BASE_FOLDER, baseDocs);
        recomputeIndexes();
        if (!filterExists(filter)) filter = F_ALL;
        chipLanguage.setText(folderLabel(folder));
        updateSubtitle();
        rebuildChips();
        applyFilter();
        invalidateOptionsMenu();
        if (readErrors > 0) {
            Snackbar.make(root, getString(R.string.rm_read_failed, readErrors), Snackbar.LENGTH_LONG)
                    .setAnchorView(fab).show();
        }
    }

    /** Shows "141 colour · 3 files" under the title. */
    private void updateSubtitle() {
        int files = docs.size();
        int total = totalEntries();
        if (!BASE_FOLDER.equals(folder)) {
            // The header used to show the open folder in the language chip; keep that information.
            String s = missing.isEmpty()
                    ? getString(R.string.rm_subtitle, total, kindName(), files)
                    : getString(R.string.rm_subtitle_missing, total, kindName(), files, missing.size());
            toolbar.setSubtitle(s + " \u00B7 " + folderLabel(folder));
        } else if (missing.isEmpty()) {
            toolbar.setSubtitle(getString(R.string.rm_subtitle, total, kindName(), files));
        } else {
            toolbar.setSubtitle(getString(R.string.rm_subtitle_missing, total, kindName(), files,
                    missing.size()));
        }
    }

    private boolean handles(String tag) {
        for (String t : resTags()) if (t.equals(tag)) return true;
        return false;
    }

    private void loadFolder(String name, Map<String, ResXmlDoc> out) {
        File[] files = new File(resRoot, name).listFiles();
        if (files == null) return;
        List<File> list = new ArrayList<File>();
        for (File f : files) {
            if (f.isFile() && f.getName().toLowerCase(Locale.US).endsWith(".xml")) list.add(f);
        }
        Collections.sort(list, new Comparator<File>() {
            @Override public int compare(File a, File b) {
                boolean da = defaultFile().equalsIgnoreCase(a.getName());
                boolean db = defaultFile().equalsIgnoreCase(b.getName());
                if (da != db) return da ? -1 : 1;
                return a.getName().compareToIgnoreCase(b.getName());
            }
        });
        for (File f : list) {
            try {
                ResXmlDoc d = ResXmlDoc.load(f);
                if (!d.isResources()) continue;
                List<ResXmlDoc.Entry> mine = new ArrayList<ResXmlDoc.Entry>();
                for (ResXmlDoc.Entry e : d.entries) if (handles(e.tag)) mine.add(e);
                // A file that holds other resource types is not this screen's business. A blank
                // file (just created with "New file") is kept, so its chip shows up at once.
                if (mine.isEmpty() && !d.entries.isEmpty()
                        && !f.getName().equalsIgnoreCase(defaultFile())) continue;
                out.put(f.getName(), d);
            } catch (IOException ex) {
                readErrors++;
            }
        }
    }

    private List<ResXmlDoc.Entry> entriesOf(ResXmlDoc d) {
        List<ResXmlDoc.Entry> out = new ArrayList<ResXmlDoc.Entry>();
        for (ResXmlDoc.Entry e : d.entries) if (handles(e.tag)) out.add(e);
        return out;
    }

    private static String keyOf(ResXmlDoc.Entry e) {
        return e.tag + "|" + e.name;
    }

    private void recomputeIndexes() {
        nameCounts.clear();
        baseByName.clear();
        issueMap.clear();
        missing.clear();
        colorMap.clear();
        styleParents.clear();
        for (ResXmlDoc d : docs.values()) {
            for (ResXmlDoc.Entry e : entriesOf(d)) {
                if ("color".equals(e.tag)) colorMap.put(e.name, e.inner.trim());
                if ("style".equals(e.tag)) styleParents.put(e.name, e.parent == null ? "" : e.parent);
            }
        }
        for (ResXmlDoc d : docs.values()) {
            for (ResXmlDoc.Entry e : entriesOf(d)) {
                String k = keyOf(e);
                Integer c = nameCounts.get(k);
                nameCounts.put(k, c == null ? 1 : c + 1);
            }
        }
        for (ResXmlDoc d : baseDocs.values()) {
            for (ResXmlDoc.Entry e : entriesOf(d)) {
                String k = keyOf(e);
                if (!baseByName.containsKey(k)) baseByName.put(k, e);
            }
        }
        for (ResXmlDoc d : docs.values()) {
            for (ResXmlDoc.Entry e : entriesOf(d)) issueMap.put(e, Integer.valueOf(issuesOf(e)));
        }
        Set<String> seen = new HashSet<String>();
        for (ResXmlDoc d : baseDocs.values()) {
            for (ResXmlDoc.Entry e : entriesOf(d)) {
                if (!e.translatable) continue;
                String k = keyOf(e);
                if (nameCounts.containsKey(k)) continue;
                if (seen.add(k)) missing.add(e);
            }
        }
    }

    private int issuesOf(ResXmlDoc.Entry e) {
        int f = 0;
        Integer c = nameCounts.get(keyOf(e));
        if (c != null && c > 1) f |= ISSUE_DUP;
        if (e.isContainer()) {
            if (e.items.isEmpty()) f |= ISSUE_EMPTY;
            for (ResXmlDoc.Item it : e.items) {
                if (it.value.trim().length() == 0) f |= ISSUE_EMPTY;
                if (ResXmlDoc.validate(e.tag, it.value) != ResXmlDoc.OK) f |= ISSUE_VALUE;
            }
        } else {
            if (ResXmlDoc.validate(e.tag, e.inner) != ResXmlDoc.OK) {
                f |= ISSUE_VALUE;
                if (e.inner.trim().length() == 0) f |= ISSUE_EMPTY;
            }
        }
        if ("plurals".equals(e.tag) && !pluralMissing(e).isEmpty()) f |= ISSUE_PLURAL;
        if ("style".equals(e.tag)) {
            boolean[] cyc = new boolean[1];
            ResTools.styleChain(e.name, styleParents, cyc);
            if (cyc[0]) f |= ISSUE_CYCLE;
        }
        if (!ResXmlDoc.isValidName(e.name)) f |= ISSUE_NAME;
        return f;
    }

    /** Quantities the current language needs that this plurals entry does not have. */
    private List<String> pluralMissing(ResXmlDoc.Entry e) {
        List<String> keys = new ArrayList<String>();
        for (ResXmlDoc.Item it : e.items) keys.add(it.key);
        return ResTools.missingQuantities(ResTools.langOfFolder(folder), keys);
    }

    private String issueText(int f, ResXmlDoc.Entry e) {
        String s = issueText(f);
        if ((f & ISSUE_PLURAL) != 0 && e != null) {
            StringBuilder sb = new StringBuilder();
            for (String q : pluralMissing(e)) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(q);
            }
            s = s.replace(getString(R.string.rm_issue_plural), getString(R.string.rm_issue_plural_detail, sb.toString()));
        }
        return s;
    }

    private String issueText(int f) {
        List<String> parts = new ArrayList<String>();
        if ((f & ISSUE_DUP) != 0) parts.add(getString(R.string.rm_issue_duplicate));
        if ((f & ISSUE_EMPTY) != 0) parts.add(getString(R.string.rm_issue_empty));
        if ((f & ISSUE_NAME) != 0) parts.add(getString(R.string.rm_issue_name));
        if ((f & ISSUE_VALUE) != 0) parts.add(getString(R.string.rm_issue_value));
        if ((f & ISSUE_PLURAL) != 0) parts.add(getString(R.string.rm_issue_plural));
        if ((f & ISSUE_CYCLE) != 0) parts.add(getString(R.string.rm_issue_cycle));
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (sb.length() > 0) sb.append(" \u00B7 ");
            sb.append(p);
        }
        return sb.toString();
    }

    private int totalEntries() {
        int n = 0;
        for (ResXmlDoc d : docs.values()) n += entriesOf(d).size();
        return n;
    }

    private int issueCount() {
        int n = 0;
        for (Integer i : issueMap.values()) if (i != 0) n++;
        return n;
    }

    private boolean filterExists(String f) {
        if (F_ALL.equals(f)) return true;
        if (F_ISSUES.equals(f)) return issueCount() > 0;
        if (F_UNUSED.equals(f)) return unusedScanned && unusedCount() > 0;
        if (F_MISSING.equals(f)) return !missing.isEmpty();
        return docs.containsKey(f);
    }

    // ------------------------------------------------------------------ chips

    private void rebuildChips() {
        chipGroup.removeAllViews();
        addChip(F_ALL, getString(R.string.rm_chip_all, totalEntries()), null);
        int ic = issueCount();
        if (ic > 0) addChip(F_ISSUES, getString(R.string.rm_chip_issues, ic), null);
        if (!missing.isEmpty()) addChip(F_MISSING, getString(R.string.rm_chip_missing, missing.size()), null);
        int un = unusedScanned ? unusedCount() : 0;
        if (un > 0) addChip(F_UNUSED, getString(R.string.rm_chip_unused, un), null);
        for (Map.Entry<String, ResXmlDoc> e : docs.entrySet()) {
            addChip(e.getKey(), getString(R.string.rm_chip_file, e.getKey(), entriesOf(e.getValue()).size()),
                    e.getValue());
        }
    }

    private void addChip(final String key, String label, final ResXmlDoc fileDoc) {
        Chip chip = (Chip) getLayoutInflater().inflate(R.layout.appcompat_manager_chip, chipGroup, false);
        chip.setId(View.generateViewId());
        chip.setText(label);
        chip.setTag(key);
        chip.setChecked(key.equals(filter));
        chip.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                filter = key;
                if (actionMode != null) actionMode.finish();
                applyFilter();
            }
        });
        if (fileDoc != null) {
            chip.setOnLongClickListener(new View.OnLongClickListener() {
                @Override public boolean onLongClick(View v) {
                    showFileActions(fileDoc);
                    return true;
                }
            });
        }
        chipGroup.addView(chip);
    }

    // ------------------------------------------------------------------ list building

    private static final class Row {
        final int type;
        final String title;
        final ResXmlDoc.Entry entry;

        Row(int type, String title, ResXmlDoc.Entry entry) {
            this.type = type;
            this.title = title;
            this.entry = entry;
        }
    }

    private boolean matches(ResXmlDoc.Entry e, String q) {
        if (q.length() == 0) return true;
        if (e.name.toLowerCase(Locale.getDefault()).contains(q)) return true;
        if (e.inner.toLowerCase(Locale.getDefault()).contains(q)) return true;
        if (e.parent != null && e.parent.toLowerCase(Locale.getDefault()).contains(q)) return true;
        for (ResXmlDoc.Item it : e.items) {
            if (it.key.toLowerCase(Locale.getDefault()).contains(q)) return true;
            if (it.value.toLowerCase(Locale.getDefault()).contains(q)) return true;
        }
        return e.doc.file.getName().toLowerCase(Locale.getDefault()).contains(q);
    }

    private void applyFilter() {
        rows.clear();
        String q = query.trim().toLowerCase(Locale.getDefault());

        if (F_MISSING.equals(filter)) {
            List<ResXmlDoc.Entry> list = new ArrayList<ResXmlDoc.Entry>();
            for (ResXmlDoc.Entry e : missing) if (matches(e, q)) list.add(e);
            sortEntries(list);
            addRows(list, T_MISSING, sortMode == SORT_FILE);
        } else {
            boolean fileFilter = !F_ALL.equals(filter) && !F_ISSUES.equals(filter)
                    && !F_UNUSED.equals(filter);
            List<ResXmlDoc.Entry> all = new ArrayList<ResXmlDoc.Entry>();
            for (ResXmlDoc d : docs.values()) {
                if (fileFilter && !d.file.getName().equals(filter)) continue;
                for (ResXmlDoc.Entry e : entriesOf(d)) {
                    if (F_ISSUES.equals(filter)) {
                        Integer is = issueMap.get(e);
                        if (is == null || is == 0) continue;
                    }
                    if (F_UNUSED.equals(filter) && isUsed(e)) continue;
                    if (!matches(e, q)) continue;
                    all.add(e);
                }
            }
            sortEntries(all);
            addRows(all, T_ENTRY, sortMode == SORT_FILE && !fileFilter);
        }

        adapter.notifyDataSetChanged();
        updateEmpty();
    }

    /**
     * Appends the given entries to {@link #rows}, optionally with one file header in front of
     * every file group. Headers make a long list readable and are only used when the list is
     * ordered by file.
     */
    private void addRows(List<ResXmlDoc.Entry> list, int type, boolean withHeaders) {
        if (!withHeaders) {
            for (ResXmlDoc.Entry e : list) rows.add(new Row(type, null, e));
            return;
        }
        Map<String, Integer> perFile = new LinkedHashMap<String, Integer>();
        for (ResXmlDoc.Entry e : list) {
            String f = e.doc.file.getName();
            Integer c = perFile.get(f);
            perFile.put(f, c == null ? 1 : c + 1);
        }
        String current = null;
        for (ResXmlDoc.Entry e : list) {
            String f = e.doc.file.getName();
            if (!f.equals(current)) {
                current = f;
                rows.add(new Row(T_HEADER, getString(R.string.rm_chip_file, f, perFile.get(f)), null));
            }
            rows.add(new Row(type, null, e));
        }
    }

    private void sortEntries(List<ResXmlDoc.Entry> list) {
        if (sortMode == SORT_FILE) {
            Collections.sort(list, new Comparator<ResXmlDoc.Entry>() {
                @Override public int compare(ResXmlDoc.Entry a, ResXmlDoc.Entry b) {
                    int f = a.doc.file.getName().compareToIgnoreCase(b.doc.file.getName());
                    if (f != 0) return f;
                    return a.start - b.start;
                }
            });
        } else if (sortMode == SORT_NAME || sortMode == SORT_NAME_DESC) {
            final boolean desc = sortMode == SORT_NAME_DESC;
            Collections.sort(list, new Comparator<ResXmlDoc.Entry>() {
                @Override public int compare(ResXmlDoc.Entry a, ResXmlDoc.Entry b) {
                    int c = a.name.compareToIgnoreCase(b.name);
                    return desc ? -c : c;
                }
            });
        } else if (sortMode == SORT_HUE || sortMode == SORT_LUMA) {
            final boolean byHue = sortMode == SORT_HUE;
            Collections.sort(list, new Comparator<ResXmlDoc.Entry>() {
                @Override public int compare(ResXmlDoc.Entry a, ResXmlDoc.Entry b) {
                    return Double.compare(colorSortKey(a, byHue), colorSortKey(b, byHue));
                }
            });
        } else {
            Collections.sort(list, new Comparator<ResXmlDoc.Entry>() {
                @Override public int compare(ResXmlDoc.Entry a, ResXmlDoc.Entry b) {
                    int c = a.decoded().compareToIgnoreCase(b.decoded());
                    if (c != 0) return c;
                    return a.name.compareToIgnoreCase(b.name);
                }
            });
        }
    }

    private void updateEmpty() {
        boolean empty = rows.isEmpty();
        emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        if (!empty) return;
        if (query.trim().length() > 0) {
            emptyTitle.setText(R.string.rm_empty_search_title);
            emptyMessage.setText(getString(R.string.rm_empty_search_msg, query.trim()));
        } else if (!new File(resRoot, folder).exists()) {
            emptyTitle.setText(R.string.rm_empty_nofolder_title);
            emptyMessage.setText(getString(R.string.rm_empty_nofolder_msg, folder));
        } else if (F_ISSUES.equals(filter) || F_MISSING.equals(filter) || F_UNUSED.equals(filter)) {
            emptyTitle.setText(R.string.rm_empty_clean_title);
            emptyMessage.setText(R.string.rm_empty_clean_msg);
        } else {
            emptyTitle.setText(getString(R.string.rm_empty_title, kindName()));
            emptyMessage.setText(getString(R.string.rm_empty_msg, kindName()));
        }
    }

    // ------------------------------------------------------------------ file helpers

    private ResXmlDoc docFor(String fileName) throws IOException {
        ResXmlDoc d = docs.get(fileName);
        if (d != null) return d;
        File f = new File(new File(resRoot, folder), fileName);
        if (f.exists()) return ResXmlDoc.load(f);
        return ResXmlDoc.blank(f);
    }

    private String readText(File f) {
        if (f == null || !f.exists()) return null;
        try {
            InputStream in = new FileInputStream(f);
            try {
                ByteArrayOutputStream bo = new ByteArrayOutputStream();
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) > 0) bo.write(buf, 0, n);
                return new String(bo.toByteArray(), "UTF-8");
            } finally {
                try { in.close(); } catch (IOException ignored) { }
            }
        } catch (IOException ex) {
            return null;
        }
    }

    private Map<File, String> snapshot(Collection<File> extra) {
        Map<File, String> before = new HashMap<File, String>();
        for (ResXmlDoc d : docs.values()) before.put(d.file, d.text);
        for (File f : extra) if (!before.containsKey(f)) before.put(f, readText(f));
        return before;
    }

    private Map<File, String> snapshot() {
        return snapshot(Collections.<File>emptyList());
    }

    private void restore(Map<File, String> before) {
        for (Map.Entry<File, String> e : before.entrySet()) {
            try {
                if (e.getValue() == null) {
                    if (e.getKey().exists()) e.getKey().delete();
                } else {
                    ResXmlDoc.write(e.getKey(), e.getValue());
                }
            } catch (IOException ex) {
                Toast.makeText(this, getString(R.string.rm_save_failed, String.valueOf(ex.getMessage())),
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    private interface Op {
        void run() throws IOException;
    }

    private void runWithUndo(String message, Op op) {
        runWithUndo(message, op, Collections.<File>emptyList());
    }

    /** {@code extra} lists files outside the open folder that the operation may change. */
    private void runWithUndo(String message, Op op, Collection<File> extra) {
        final Map<File, String> before = snapshot(extra);
        history.add(before);
        while (history.size() > HISTORY_LIMIT) history.remove(0);
        try {
            op.run();
        } catch (IOException ex) {
            Snackbar.make(root, getString(R.string.rm_save_failed, String.valueOf(ex.getMessage())),
                    Snackbar.LENGTH_LONG).setAnchorView(fab).show();
            reload();
            return;
        }
        reload();
        Snackbar sb = Snackbar.make(root, message, Snackbar.LENGTH_LONG).setAnchorView(fab);
        sb.setAction(R.string.rm_undo, new View.OnClickListener() {
            @Override public void onClick(View v) {
                restore(before);
                reload();
            }
        });
        sb.show();
    }

    private String defaultTargetFile() {
        if (docs.containsKey(defaultFile())) return defaultFile();
        for (Map.Entry<String, ResXmlDoc> e : docs.entrySet()) {
            if (!entriesOf(e.getValue()).isEmpty()) return e.getKey();
        }
        return defaultFile();
    }

    private String findNameOwner(String tag, String name, ResXmlDoc.Entry ignore) {
        for (ResXmlDoc d : docs.values()) {
            for (ResXmlDoc.Entry e : entriesOf(d)) {
                if (e == ignore) continue;
                if (e.tag.equals(tag) && e.name.equals(name)) return d.file.getName();
            }
        }
        return null;
    }

    private String errorText(int err) {
        switch (err) {
            case ResXmlDoc.ERR_EMPTY: return getString(R.string.rm_err_value_empty);
            case ResXmlDoc.ERR_COLOR: return getString(R.string.rm_err_value_color);
            case ResXmlDoc.ERR_DIMEN: return getString(R.string.rm_err_value_dimen);
            case ResXmlDoc.ERR_INTEGER: return getString(R.string.rm_err_value_integer);
            case ResXmlDoc.ERR_BOOL: return getString(R.string.rm_err_value_bool);
            case ResXmlDoc.ERR_AMP: return getString(R.string.rm_err_ampersand);
            case ResXmlDoc.ERR_MARKUP: return getString(R.string.rm_err_markup);
            default: return getString(R.string.rm_err_value_generic);
        }
    }

    // ------------------------------------------------------------------ editing

    /** Opens the editor for a one-value type or the group editor for arrays, plurals and styles. */
    protected void showEditor(final ResXmlDoc.Entry existing, final ResXmlDoc.Entry baseHint) {
        if (groupMode() == MODE_NONE) showSimpleEditor(existing, baseHint);
        else showGroupEditor(existing, baseHint);
    }

    private void showSimpleEditor(final ResXmlDoc.Entry existing, final ResXmlDoc.Entry baseHint) {
        final boolean isEdit = existing != null;
        final boolean isTranslate = !isEdit && baseHint != null;
        final boolean isColor = "color".equals(resTags()[0]);

        View body = LayoutInflater.from(this).inflate(R.layout.res_manager_dialog_edit, null);
        final TextInputLayout tilName = body.findViewById(R.id.til_name);
        final TextInputLayout tilValue = body.findViewById(R.id.til_value);
        final TextInputLayout tilFile = body.findViewById(R.id.til_file);
        final TextInputEditText etName = body.findViewById(R.id.et_name);
        final TextInputEditText etValue = body.findViewById(R.id.et_value);
        final MaterialAutoCompleteTextView autoFile = body.findViewById(R.id.auto_file);
        final MaterialSwitch swTr = body.findViewById(R.id.sw_translatable);
        final TextView preview = body.findViewById(R.id.preview);
        final View swatch = body.findViewById(R.id.swatch);
        final View baseCard = body.findViewById(R.id.base_card);
        final TextView baseText = body.findViewById(R.id.base_text);
        final MaterialButton btnBase = body.findViewById(R.id.btn_copy_base);
        final View trRow = body.findViewById(R.id.sw_translatable_row);
        final boolean isDimen = "dimen".equals(resTags()[0]);
        final View colorExtras = body.findViewById(R.id.color_extras);
        final TextView tvResolved = body.findViewById(R.id.tv_resolved);
        final TextView sampleWhite = body.findViewById(R.id.sample_white);
        final TextView sampleBlack = body.findViewById(R.id.sample_black);
        final View nightRow = body.findViewById(R.id.night_row);
        final MaterialSwitch swNight = body.findViewById(R.id.sw_night);
        final View nightBlock = body.findViewById(R.id.night_block);
        final View swatchNight = body.findViewById(R.id.swatch_night);
        final TextInputLayout tilNight = body.findViewById(R.id.til_night);
        final TextInputEditText etNight = body.findViewById(R.id.et_night);
        final View dimenExtras = body.findViewById(R.id.dimen_extras);
        final TextView tvDimen = body.findViewById(R.id.tv_dimen_info);
        final View dimenBar = body.findViewById(R.id.dimen_bar);

        if (isColor) {
            swatch.setVisibility(View.VISIBLE);
            colorExtras.setVisibility(View.VISIBLE);
        }
        if (isDimen) dimenExtras.setVisibility(View.VISIBLE);
        final boolean nightAllowed = isColor && BASE_FOLDER.equals(folder) && !isTranslate;
        if (!nightAllowed) nightRow.setVisibility(View.GONE);

        List<String> fileNames = new ArrayList<String>(docs.keySet());
        if (!fileNames.contains(defaultFile())) fileNames.add(0, defaultFile());
        String target;
        if (isEdit) target = existing.doc.file.getName();
        else if (isTranslate) target = defaultTargetFile();
        else target = defaultTargetFile();
        if (!fileNames.contains(target)) fileNames.add(target);
        autoFile.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, fileNames));
        autoFile.setText(target, false);

        if (isEdit) {
            etName.setText(existing.name);
            etValue.setText(existing.inner);
            swTr.setChecked(existing.translatable);
        } else if (isTranslate) {
            etName.setText(baseHint.name);
            etName.setEnabled(false);
            swTr.setChecked(true);
            baseCard.setVisibility(View.VISIBLE);
            baseText.setText(baseHint.decoded());
            btnBase.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    etValue.setText(baseHint.inner);
                    etValue.setSelection(etValue.getText().length());
                }
            });
        } else {
            etValue.setText(defaultValue());
        }
        if (groupMode() != MODE_NONE || "style".equals(resTags()[0])) trRow.setVisibility(View.GONE);

        final String tag = isEdit ? existing.tag : (isTranslate ? baseHint.tag : resTags()[0]);

        if (nightAllowed) {
            ResXmlDoc.Entry nightEntry = isEdit
                    ? ResProject.findEntry(new File(resRoot, "values-night"), "color", existing.name) : null;
            if (nightEntry != null) {
                swNight.setChecked(true);
                nightBlock.setVisibility(View.VISIBLE);
                etNight.setText(nightEntry.inner.trim());
            }
            swNight.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override public void onCheckedChanged(CompoundButton b, boolean on) {
                    nightBlock.setVisibility(on ? View.VISIBLE : View.GONE);
                    if (on && (etNight.getText() == null || etNight.getText().length() == 0)) {
                        etNight.setText(etValue.getText() == null ? "" : etValue.getText().toString().trim());
                    }
                }
            });
            etNight.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
                @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
                @Override public void afterTextChanged(Editable s) {
                    String raw = s == null ? "" : s.toString();
                    int err = ResXmlDoc.validate("color", raw);
                    tilNight.setError(err == ResXmlDoc.OK ? null : errorText(err));
                    swatchNight.setBackground(roundedColor(swatchColor(raw), 12));
                }
            });
            swatchNight.setBackground(roundedColor(swatchColor(
                    etNight.getText() == null ? "" : etNight.getText().toString()), 12));
        }

        etValue.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) {
                String raw = s == null ? "" : s.toString();
                int err = ResXmlDoc.validate(tag, raw);
                tilValue.setError(err == ResXmlDoc.OK ? null : errorText(err));
                String dec = ResXmlDoc.decode(raw);
                preview.setText(dec.length() == 0 ? "\u2014" : dec);
                if (isColor) {
                    swatch.setBackground(roundedColor(swatchColor(raw), 12));
                    updateColorExtras(raw, tvResolved, sampleWhite, sampleBlack);
                }
                if (isDimen) updateDimenInfo(raw, tvDimen, dimenBar);
            }
        });
        etName.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) { tilName.setError(null); }
        });
        String initial = etValue.getText() == null ? "" : etValue.getText().toString();
        String dec0 = ResXmlDoc.decode(initial);
        preview.setText(dec0.length() == 0 ? "\u2014" : dec0);
        if (isColor) {
            swatch.setBackground(roundedColor(swatchColor(initial), 12));
            updateColorExtras(initial, tvResolved, sampleWhite, sampleBlack);
        }
        if (isDimen) updateDimenInfo(initial, tvDimen, dimenBar);

        ChipGroup helpers = body.findViewById(R.id.helpers);
        buildHelpers(helpers, tag, etValue);

        MaterialAlertDialogBuilder b = new MaterialAlertDialogBuilder(this)
                .setTitle(isEdit ? getString(R.string.rm_edit, kindName())
                        : (isTranslate ? getString(R.string.rm_translate, kindName())
                        : getString(R.string.rm_new, kindName())))
                .setView(body)
                .setNegativeButton(R.string.rm_cancel, null)
                .setPositiveButton(R.string.rm_save, null);
        if (isEdit) b.setNeutralButton(R.string.rm_delete, null);

        final AlertDialog dialog = b.create();
        dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE
                | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        dialog.show();

        if (isEdit || isTranslate) etValue.requestFocus();
        else etName.requestFocus();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String name = etName.getText() == null ? "" : etName.getText().toString().trim();
                String value = etValue.getText() == null ? "" : etValue.getText().toString();
                String fileName = autoFile.getText() == null ? "" : autoFile.getText().toString().trim();
                if (fileName.length() == 0) fileName = defaultFile();

                if (name.length() == 0) { tilName.setError(getString(R.string.rm_err_name_empty)); return; }
                if (!ResXmlDoc.isValidName(name)) { tilName.setError(getString(R.string.rm_err_name_invalid)); return; }
                String owner = findNameOwner(tag, name, existing);
                if (owner != null) {
                    tilName.setError(getString(R.string.rm_err_name_exists, name, owner));
                    return;
                }
                int err = ResXmlDoc.validate(tag, value);
                if (err != ResXmlDoc.OK) { tilValue.setError(errorText(err)); return; }
                if (!FILE_NAME.matcher(fileName).matches()) {
                    tilFile.setError(getString(R.string.rm_err_file_name));
                    return;
                }

                String nightText = null;
                if (nightAllowed && swNight.isChecked()) {
                    nightText = etNight.getText() == null ? "" : etNight.getText().toString().trim();
                    int nerr = ResXmlDoc.validate("color", nightText);
                    if (nerr != ResXmlDoc.OK) { tilNight.setError(errorText(nerr)); return; }
                }

                ResXmlDoc.Draft d = new ResXmlDoc.Draft();
                d.tag = tag;
                d.name = name;
                d.translatable = swTr.isChecked();
                d.value = value;
                if (isEdit) {
                    ResXmlDoc.Draft copy = existing.draft();
                    copy.name = name;
                    copy.translatable = swTr.isChecked();
                    copy.value = value;
                    d = copy;
                }
                dialog.dismiss();
                commitFull(existing, d, fileName, nightAllowed, nightText);
            }
        });
        if (isEdit) {
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    dialog.dismiss();
                    deleteEntries(Collections.singletonList(existing));
                }
            });
        }
    }

    private void showGroupEditor(final ResXmlDoc.Entry existing, final ResXmlDoc.Entry baseHint) {
        final boolean isEdit = existing != null;
        final boolean isTranslate = !isEdit && baseHint != null;
        final int mode = groupMode();

        View body = LayoutInflater.from(this).inflate(R.layout.res_manager_dialog_group, null);
        final TextInputLayout tilName = body.findViewById(R.id.til_name);
        final TextInputLayout tilType = body.findViewById(R.id.til_type);
        final TextInputLayout tilFile = body.findViewById(R.id.til_file);
        final TextInputEditText etName = body.findViewById(R.id.et_name);
        final MaterialAutoCompleteTextView autoType = body.findViewById(R.id.auto_type);
        final MaterialAutoCompleteTextView autoFile = body.findViewById(R.id.auto_file);
        final LinearLayout container = body.findViewById(R.id.rows);
        final MaterialButton btnAdd = body.findViewById(R.id.btn_add_row);
        itemCounter = body.findViewById(R.id.tv_item_count);
        final MaterialSwitch swTr = body.findViewById(R.id.sw_translatable);
        final View baseCard = body.findViewById(R.id.base_card);
        final TextView baseText = body.findViewById(R.id.base_text);
        final View trRow = body.findViewById(R.id.sw_translatable_row);
        final List<ItemRow> itemRows = new ArrayList<ItemRow>();

        if (mode == MODE_STYLE) {
            trRow.setVisibility(View.GONE);
            tilType.setHint(getString(R.string.rm_parent));
            tilType.setHelperText(getString(R.string.rm_helper_parent));
        } else if (mode == MODE_ARRAY) {
            trRow.setVisibility(View.GONE);
            tilType.setHint(getString(R.string.rm_array_type));
            autoType.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1,
                    new String[]{"string-array", "integer-array", "array"}));
            autoType.setText(existing != null ? existing.tag : resTags()[0], false);
        } else {
            trRow.setVisibility(View.GONE);
            tilType.setVisibility(View.GONE);
        }

        List<String> fileNames = new ArrayList<String>(docs.keySet());
        if (!fileNames.contains(defaultFile())) fileNames.add(0, defaultFile());
        String target = isEdit ? existing.doc.file.getName() : defaultTargetFile();
        if (!fileNames.contains(target)) fileNames.add(target);
        autoFile.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, fileNames));
        autoFile.setText(target, false);

        if (isEdit) {
            etName.setText(existing.name);
            swTr.setChecked(existing.translatable);
            if (mode == MODE_STYLE) autoType.setText(existing.parent == null ? "" : existing.parent, false);
            for (ResXmlDoc.Item it : existing.items) {
                addItemRow(container, itemRows, mode, it.key, it.value);
            }
        } else if (isTranslate) {
            etName.setText(baseHint.name);
            etName.setEnabled(false);
            baseCard.setVisibility(View.VISIBLE);
            baseText.setText(baseHint.decoded());
            if (mode == MODE_STYLE) autoType.setText(baseHint.parent == null ? "" : baseHint.parent, false);
            for (ResXmlDoc.Item it : baseHint.items) {
                addItemRow(container, itemRows, mode, it.key, it.value);
            }
        }
        if (itemRows.isEmpty()) addItemRow(container, itemRows, mode, defaultItemKey(mode, 0), "");
        updateItemCount(container);

        final TextView tvChain = body.findViewById(R.id.tv_chain);
        buildGroupTools((ChipGroup) body.findViewById(R.id.group_tools), container, itemRows, mode);
        if (mode == MODE_STYLE) setupStyleParent(autoType, tvChain, etName);

        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                addItemRow(container, itemRows, mode, defaultItemKey(mode, itemRows.size()), "");
                updateItemCount(container);
            }
        });

        MaterialAlertDialogBuilder b = new MaterialAlertDialogBuilder(this)
                .setTitle(isEdit ? getString(R.string.rm_edit, kindName())
                        : (isTranslate ? getString(R.string.rm_translate, kindName())
                        : getString(R.string.rm_new, kindName())))
                .setView(body)
                .setNegativeButton(R.string.rm_cancel, null)
                .setPositiveButton(R.string.rm_save, null);
        if (isEdit) b.setNeutralButton(R.string.rm_delete, null);

        final AlertDialog dialog = b.create();
        dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE
                | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override public void onDismiss(DialogInterface d) { itemCounter = null; }
        });
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String name = etName.getText() == null ? "" : etName.getText().toString().trim();
                String fileName = autoFile.getText() == null ? "" : autoFile.getText().toString().trim();
                if (fileName.length() == 0) fileName = defaultFile();
                String tag = mode == MODE_ARRAY
                        ? (autoType.getText() == null ? resTags()[0] : autoType.getText().toString().trim())
                        : resTags()[0];
                if (tag.length() == 0) tag = resTags()[0];

                if (name.length() == 0) { tilName.setError(getString(R.string.rm_err_name_empty)); return; }
                if (!ResXmlDoc.isValidName(name)) { tilName.setError(getString(R.string.rm_err_name_invalid)); return; }
                String owner = findNameOwner(tag, name, existing);
                if (owner != null) {
                    tilName.setError(getString(R.string.rm_err_name_exists, name, owner));
                    return;
                }
                if (!FILE_NAME.matcher(fileName).matches()) {
                    tilFile.setError(getString(R.string.rm_err_file_name));
                    return;
                }

                ResXmlDoc.Draft d = new ResXmlDoc.Draft();
                d.tag = tag;
                d.name = name;
                d.translatable = swTr.isChecked();
                if (mode == MODE_STYLE) {
                    String parent = autoType.getText() == null ? "" : autoType.getText().toString().trim();
                    if (parent.equals(name)) {
                        tilType.setError(getString(R.string.rm_err_parent_self));
                        return;
                    }
                    d.parent = parent;
                }
                Set<String> keys = new HashSet<String>();
                for (ItemRow r : itemRows) {
                    String key = r.etKey.getText() == null ? "" : r.etKey.getText().toString().trim();
                    String value = r.etValue.getText() == null ? "" : r.etValue.getText().toString().trim();
                    if (key.length() == 0 && value.length() == 0) continue;
                    if (mode != MODE_ARRAY && key.length() == 0) {
                        r.tilKey.setError(getString(R.string.rm_err_item_key));
                        return;
                    }
                    int err = ResXmlDoc.validate("array", value);
                    if (err != ResXmlDoc.OK) {
                        r.tilValue.setError(errorText(err));
                        return;
                    }
                    if (mode != MODE_ARRAY && !keys.add(key)) {
                        r.tilKey.setError(getString(R.string.rm_err_item_dup));
                        return;
                    }
                    ResXmlDoc.Item it = new ResXmlDoc.Item(mode == MODE_ARRAY ? "" : key, value);
                    d.items.add(it);
                }
                if (d.items.isEmpty()) {
                    Toast.makeText(ResManagerActivity.this, R.string.rm_err_no_items, Toast.LENGTH_SHORT).show();
                    return;
                }
                if (isEdit) {
                    ResXmlDoc.Draft copy = existing.draft();
                    copy.name = name;
                    copy.translatable = swTr.isChecked();
                    copy.tag = tag;
                    copy.parent = d.parent;
                    copy.items.clear();
                    copy.items.addAll(d.items);
                    d = copy;
                }
                dialog.dismiss();
                commit(existing, d, fileName);
            }
        });
        if (isEdit) {
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    dialog.dismiss();
                    deleteEntries(Collections.singletonList(existing));
                }
            });
        }
    }

    private void updateItemCount(LinearLayout container) {
        if (itemCounter == null) return;
        itemCounter.setText(String.valueOf(container.getChildCount()));
    }

    /**
     * Quick-value chips under the value field: a colour picker for colours, the usual dp / sp
     * steps for dimensions, small numbers for integers and true / false for booleans.
     */
    private void buildHelpers(ChipGroup group, String tag, final TextInputEditText target) {
        if (group == null) return;
        group.removeAllViews();
        if ("color".equals(tag)) {
            addHelperChip(group, getString(R.string.rm_pick_color), null, target);
            return;
        }
        if ("dimen".equals(tag)) {
            String[] sizes = {"4dp", "8dp", "12dp", "16dp", "24dp", "32dp", "16sp", "14sp"};
            for (String size : sizes) addHelperChip(group, size, size, target);
            return;
        }
        if ("integer".equals(tag)) {
            String[] numbers = {"-1", "0", "1", "10", "100"};
            for (String n : numbers) addHelperChip(group, n, n, target);
            return;
        }
        if ("bool".equals(tag)) {
            addHelperChip(group, getString(R.string.rm_true), "true", target);
            addHelperChip(group, getString(R.string.rm_false), "false", target);
        }
    }

    private void addHelperChip(ChipGroup group, String label, final String insert,
                               final TextInputEditText target) {
        Chip chip = (Chip) getLayoutInflater().inflate(R.layout.appcompat_manager_chip_assist, group, false);
        chip.setText(label);
        chip.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (insert == null) {
                    showColorPicker(target);
                    return;
                }
                target.setText(insert);
                target.setSelection(insert.length());
            }
        });
        group.addView(chip);
    }

    /**
     * Colour picker: live preview, hex field, hue / saturation / brightness / opacity sliders that
     * stay in step with the hex field, theme presets and harmony suggestions made from the colour.
     */
    private void showColorPicker(final TextInputEditText target) {
        View body = LayoutInflater.from(this).inflate(R.layout.res_manager_dialog_color, null);
        final View preview = body.findViewById(R.id.color_preview);
        final TextInputLayout tilHex = body.findViewById(R.id.til_hex);
        final TextInputEditText etHex = body.findViewById(R.id.et_hex);
        final ChipGroup presets = body.findViewById(R.id.presets);
        final ChipGroup harmony = body.findViewById(R.id.harmony);
        final Slider alpha = body.findViewById(R.id.alpha_slider);
        final Slider hue = body.findViewById(R.id.hue_slider);
        final Slider sat = body.findViewById(R.id.sat_slider);
        final Slider val = body.findViewById(R.id.val_slider);

        String current = target.getText() == null ? "" : target.getText().toString().trim();
        Integer cur = ResTools.resolveColor(current, colorMap);
        final int[] argb = {cur == null ? 0xFF6200EE : cur.intValue()};
        final boolean[] busy = {false};

        // source: 0 hex field, 1 HSV sliders, 2 opacity slider, 3 anything else
        final class Picker {
            void apply(int color, int source) {
                busy[0] = true;
                argb[0] = color;
                preview.setBackgroundColor(color);
                if (source != 0) {
                    etHex.setText(ResTools.toHex(color, false));
                    tilHex.setError(null);
                }
                float[] hsv = ResTools.toHsv(color);
                if (source != 1) {
                    hue.setValue(Math.min(360, Math.round(hsv[0])));
                    sat.setValue(Math.round(hsv[1] * 100f));
                    val.setValue(Math.round(hsv[2] * 100f));
                }
                if (source != 2) alpha.setValue((color >>> 24) & 0xFF);
                busy[0] = false;
                buildHarmony(color);
            }

            void buildHarmony(int base) {
                harmony.removeAllViews();
                addHarmonyChip(R.string.rm_h_complement, ResTools.rotateHue(base, 180f));
                addHarmonyChip(R.string.rm_h_analog_minus, ResTools.rotateHue(base, -30f));
                addHarmonyChip(R.string.rm_h_analog_plus, ResTools.rotateHue(base, 30f));
                addHarmonyChip(R.string.rm_h_triad_1, ResTools.rotateHue(base, 120f));
                addHarmonyChip(R.string.rm_h_triad_2, ResTools.rotateHue(base, 240f));
                addHarmonyChip(R.string.rm_h_lighter, ResTools.tint(base, 0.25f));
                addHarmonyChip(R.string.rm_h_darker, ResTools.shade(base, 0.25f));
            }

            void addHarmonyChip(int label, final int color) {
                Chip chip = (Chip) getLayoutInflater().inflate(R.layout.appcompat_manager_chip_assist,
                        harmony, false);
                chip.setText(getString(label));
                chip.setChipBackgroundColor(ColorStateList.valueOf(color));
                chip.setTextColor(ResTools.onColor(color));
                chip.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) { apply(color, 3); }
                });
                harmony.addView(chip);
            }
        }
        final Picker picker = new Picker();

        final String[] palette = {"#6750A4", "#7D5260", "#B3261E", "#386A20", "#006A6A",
                "#00639B", "#8B5000", "#49454F", "#1D1B20", "#FFFFFF", "#FFD8E4", "#CAC4D0"};
        for (final String hex : palette) {
            Chip chip = (Chip) getLayoutInflater().inflate(R.layout.appcompat_manager_chip_assist,
                    presets, false);
            chip.setText(hex);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    Integer c = ResTools.parseColor(hex);
                    if (c != null) picker.apply(c.intValue(), 3);
                }
            });
            presets.addView(chip);
        }

        etHex.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) {
                if (busy[0]) return;
                Integer c = ResTools.parseColor(s == null ? "" : s.toString());
                if (c == null) {
                    tilHex.setError(getString(R.string.rm_err_value_color));
                    return;
                }
                tilHex.setError(null);
                picker.apply(c.intValue(), 0);
            }
        });
        Slider.OnChangeListener hsvListener = new Slider.OnChangeListener() {
            @Override public void onValueChange(@NonNull Slider slider, float value, boolean fromUser) {
                if (!fromUser || busy[0]) return;
                int a = (argb[0] >>> 24) & 0xFF;
                picker.apply(ResTools.fromHsv(hue.getValue(), sat.getValue() / 100f, val.getValue() / 100f, a), 1);
            }
        };
        hue.addOnChangeListener(hsvListener);
        sat.addOnChangeListener(hsvListener);
        val.addOnChangeListener(hsvListener);
        alpha.addOnChangeListener(new Slider.OnChangeListener() {
            @Override public void onValueChange(@NonNull Slider slider, float value, boolean fromUser) {
                if (!fromUser || busy[0]) return;
                picker.apply((argb[0] & 0x00FFFFFF) | (Math.round(value) << 24), 2);
            }
        });
        picker.apply(argb[0], 3);

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.rm_pick_color)
                .setView(body)
                .setNegativeButton(R.string.rm_cancel, null)
                .setPositiveButton(R.string.rm_save, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int which) {
                        String raw = ResTools.toHex(argb[0], false);
                        target.setText(raw);
                        target.setSelection(raw.length());
                    }
                })
                .show();
    }

    // ------------------------------------------------------------------ colour / dimension helpers

    private int swatchColor(String raw) {
        Integer c = ResTools.resolveColor(raw, colorMap);
        return c == null ? 0x33888888 : c.intValue();
    }

    private GradientDrawable roundedColor(int color, int radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setCornerRadius(dp(radiusDp));
        g.setColor(color);
        return g;
    }

    /** Sort key: hue (greys first, by brightness) or relative luminance; unresolvable last. */
    private double colorSortKey(ResXmlDoc.Entry e, boolean byHue) {
        Integer c = ResTools.resolveColor(e.inner, colorMap);
        if (c == null) return 1e9;
        if (!byHue) return ResTools.luminance(c.intValue());
        float[] hsv = ResTools.toHsv(c.intValue());
        if (hsv[1] < 0.1f) return -1.0 + hsv[2];
        return hsv[0];
    }

    private static String one(double v) {
        return String.format(Locale.US, "%.1f", v);
    }

    /** Alias target and white / black text contrast for the colour being edited. */
    private void updateColorExtras(String raw, TextView resolved, TextView white, TextView black) {
        String v = raw == null ? "" : raw.trim();
        Integer c = ResTools.resolveColor(v, colorMap);
        if (v.startsWith("@")) {
            resolved.setVisibility(View.VISIBLE);
            resolved.setText(c == null ? getString(R.string.rm_unresolved)
                    : getString(R.string.rm_resolved, ResTools.toHex(c.intValue(), false)));
        } else {
            resolved.setVisibility(View.GONE);
        }
        int bg = c == null ? 0xFF888888 : ResTools.over(c.intValue(), 0xFFFFFFFF);
        fillSample(white, bg, 0xFFFFFFFF, c != null);
        fillSample(black, bg, 0xFF000000, c != null);
    }

    private void fillSample(TextView tv, int bg, int fg, boolean valid) {
        tv.setBackground(roundedColor(bg, 12));
        tv.setTextColor(fg);
        if (!valid) {
            tv.setText("\u2014");
            return;
        }
        double ratio = ResTools.contrast(fg, bg);
        tv.setText(getString(R.string.rm_sample, one(ratio), ResTools.wcagLevel(ratio)));
    }

    /** px / dp / sp / mm equivalents and a ruler bar for the dimension being edited. */
    private void updateDimenInfo(String raw, TextView info, View bar) {
        ResTools.Dimen d = ResTools.parseDimen(raw);
        if (d == null) {
            String v = raw == null ? "" : raw.trim();
            info.setText(v.length() == 0 || v.startsWith("@") ? "" : getString(R.string.rm_dimen_invalid));
            bar.setVisibility(View.INVISIBLE);
            return;
        }
        float density = getResources().getDisplayMetrics().density;
        float scaled = getResources().getDisplayMetrics().scaledDensity;
        double px = ResTools.toPx(d, density, scaled);
        info.setText(getString(R.string.rm_dimen_info, ResTools.num(Math.round(px * 10) / 10.0),
                ResTools.num(Math.round(px / density * 10) / 10.0),
                ResTools.num(Math.round(px / scaled * 10) / 10.0),
                ResTools.num(Math.round(px / (density * 160.0) * 25.4 * 10) / 10.0),
                one(density)));
        bar.setVisibility(View.VISIBLE);
        ViewGroup.LayoutParams lp = bar.getLayoutParams();
        lp.width = (int) Math.max(dp(1), Math.min(Math.abs(px), getResources().getDisplayMetrics().widthPixels * 0.8));
        bar.setLayoutParams(lp);
        GradientDrawable g = new GradientDrawable();
        g.setCornerRadius(dp(4));
        g.setColor(MaterialColors.getColor(bar, com.google.android.material.R.attr.colorPrimary));
        bar.setBackground(g);
    }

    private void toggleBool(final ResXmlDoc.Entry e, boolean on) {
        final ResXmlDoc.Draft d = e.draft();
        d.value = on ? "true" : "false";
        runWithUndo(getString(R.string.rm_saved, e.name), new Op() {
            @Override public void run() throws IOException {
                e.doc.apply(e, d);
                e.doc.save();
            }
        });
    }

    // ------------------------------------------------------------------ group editor tools

    private List<String[]> rowsToList(List<ItemRow> rows, boolean keyed) {
        List<String[]> out = new ArrayList<String[]>();
        for (ItemRow r : rows) {
            String k = keyed && r.etKey.getText() != null ? r.etKey.getText().toString().trim() : "";
            String v = r.etValue.getText() == null ? "" : r.etValue.getText().toString().trim();
            if (k.length() == 0 && v.length() == 0) continue;
            out.add(new String[]{k, v});
        }
        return out;
    }

    private void replaceRows(LinearLayout container, List<ItemRow> rows, int mode, List<String[]> data) {
        container.removeAllViews();
        rows.clear();
        for (String[] r : data) addItemRow(container, rows, mode, r[0], r[1]);
        if (rows.isEmpty()) addItemRow(container, rows, mode, defaultItemKey(mode, 0), "");
        updateItemCount(container);
    }

    private void addToolChip(ChipGroup group, int label, View.OnClickListener l) {
        Chip chip = (Chip) getLayoutInflater().inflate(R.layout.appcompat_manager_chip_assist, group, false);
        chip.setText(getString(label));
        chip.setOnClickListener(l);
        group.addView(chip);
    }

    /** Bulk edit, sort, remove duplicates and (plurals) add the quantities the language needs. */
    private void buildGroupTools(ChipGroup group, final LinearLayout container, final List<ItemRow> rows,
                                 final int mode) {
        if (group == null) return;
        final boolean keyed = mode != MODE_ARRAY;
        addToolChip(group, R.string.rm_tool_bulk, new View.OnClickListener() {
            @Override public void onClick(View v) { showBulkDialog(container, rows, mode); }
        });
        addToolChip(group, R.string.rm_tool_sort, new View.OnClickListener() {
            @Override public void onClick(View v) {
                replaceRows(container, rows, mode,
                        ResTools.sortRows(rowsToList(rows, keyed), mode == MODE_STYLE, mode == MODE_PLURALS));
            }
        });
        if (mode != MODE_PLURALS) {
            addToolChip(group, R.string.rm_tool_dedupe, new View.OnClickListener() {
                @Override public void onClick(View v) {
                    List<String[]> before = rowsToList(rows, keyed);
                    List<String[]> after = ResTools.dedupe(before);
                    replaceRows(container, rows, mode, after);
                    Toast.makeText(ResManagerActivity.this,
                            getString(R.string.rm_dedupe_done, before.size() - after.size()),
                            Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            addToolChip(group, R.string.rm_tool_quantities, new View.OnClickListener() {
                @Override public void onClick(View v) {
                    List<String[]> data = rowsToList(rows, true);
                    List<String> present = new ArrayList<String>();
                    for (String[] r : data) present.add(r[0]);
                    List<String> need = ResTools.missingQuantities(ResTools.langOfFolder(folder), present);
                    if (need.isEmpty()) {
                        Toast.makeText(ResManagerActivity.this, R.string.rm_quantities_complete,
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    for (String q : need) data.add(new String[]{q, ""});
                    replaceRows(container, rows, mode, ResTools.sortRows(data, true, true));
                }
            });
        }
    }

    private void showBulkDialog(final LinearLayout container, final List<ItemRow> rows, final int mode) {
        final boolean keyed = mode != MODE_ARRAY;
        View body = LayoutInflater.from(this).inflate(R.layout.res_manager_dialog_bulk, null);
        final TextInputEditText et = body.findViewById(R.id.et_bulk);
        final TextView count = body.findViewById(R.id.tv_bulk_count);
        ((TextView) body.findViewById(R.id.tv_bulk_hint)).setText(
                mode == MODE_ARRAY ? R.string.rm_bulk_hint_array
                        : (mode == MODE_PLURALS ? R.string.rm_bulk_hint_plurals : R.string.rm_bulk_hint_style));
        et.setText(ResTools.joinBulk(rowsToList(rows, keyed), keyed));
        et.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) {
                count.setText(getString(R.string.rm_bulk_count,
                        ResTools.parseBulk(s == null ? "" : s.toString(), keyed).size()));
            }
        });
        count.setText(getString(R.string.rm_bulk_count,
                ResTools.parseBulk(et.getText() == null ? "" : et.getText().toString(), keyed).size()));
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.rm_tool_bulk)
                .setView(body)
                .setNegativeButton(R.string.rm_cancel, null)
                .setPositiveButton(R.string.rm_apply, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        replaceRows(container, rows, mode,
                                ResTools.parseBulk(et.getText() == null ? "" : et.getText().toString(), keyed));
                    }
                })
                .show();
    }

    /** Free-text parent with suggestions, plus a live inheritance chain under the field. */
    private void setupStyleParent(final MaterialAutoCompleteTextView auto, final TextView chain,
                                  final TextInputEditText etName) {
        List<String> suggestions = new ArrayList<String>(styleParents.keySet());
        Collections.sort(suggestions, String.CASE_INSENSITIVE_ORDER);
        for (String c : ResTools.COMMON_PARENTS) if (!suggestions.contains(c)) suggestions.add(c);
        auto.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        auto.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, suggestions));
        auto.setThreshold(1);
        final Runnable refresh = new Runnable() {
            @Override public void run() {
                String name = etName.getText() == null ? "" : etName.getText().toString().trim();
                String parent = auto.getText() == null ? "" : auto.getText().toString().trim();
                if (name.length() == 0) { chain.setVisibility(View.GONE); return; }
                Map<String, String> map = new HashMap<String, String>(styleParents);
                map.put(name, parent);
                boolean[] cyc = new boolean[1];
                List<String> list = ResTools.styleChain(name, map, cyc);
                StringBuilder sb = new StringBuilder();
                for (String n : list) {
                    if (sb.length() > 0) sb.append(" \u2192 ");
                    sb.append(n);
                }
                chain.setVisibility(View.VISIBLE);
                chain.setText(getString(cyc[0] ? R.string.rm_chain_cycle : R.string.rm_chain, sb.toString()));
            }
        };
        TextWatcher w = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) { refresh.run(); }
        };
        auto.addTextChangedListener(w);
        etName.addTextChangedListener(w);
        refresh.run();
    }

    // ------------------------------------------------------------------ scale dimensions

    /** Entries of the current list whose value is a literal dimension. */
    private List<ResXmlDoc.Entry> scalable() {
        List<ResXmlDoc.Entry> out = new ArrayList<ResXmlDoc.Entry>();
        for (Row r : rows) {
            if (r.type == T_ENTRY && r.entry != null && ResTools.parseDimen(r.entry.inner) != null) {
                out.add(r.entry);
            }
        }
        return out;
    }

    private void showScaleDialog() {
        final List<ResXmlDoc.Entry> list = scalable();
        if (list.isEmpty()) {
            Snackbar.make(root, R.string.rm_scale_none, Snackbar.LENGTH_SHORT).setAnchorView(fab).show();
            return;
        }
        View body = LayoutInflater.from(this).inflate(R.layout.res_manager_dialog_scale, null);
        final TextInputEditText etFactor = body.findViewById(R.id.et_factor);
        final ChipGroup presets = body.findViewById(R.id.factor_presets);
        final ChipGroup roundGroup = body.findViewById(R.id.round_group);
        final TextView tvCount = body.findViewById(R.id.tv_scale_count);
        final double[] step = {0.5};

        final Runnable refresh = new Runnable() {
            @Override public void run() {
                double f = parseFactor(etFactor.getText() == null ? "" : etFactor.getText().toString());
                int n = 0;
                if (f > 0) {
                    for (ResXmlDoc.Entry e : list) {
                        String nv = ResTools.scaleDimen(e.inner.trim(), f, step[0]);
                        if (nv != null && !nv.equals(e.inner.trim())) n++;
                    }
                }
                tvCount.setText(getString(R.string.rm_scale_count, n, list.size()));
            }
        };
        String[] factors = {"0.75", "0.9", "1.1", "1.25", "1.5", "2"};
        for (final String f : factors) {
            Chip chip = (Chip) getLayoutInflater().inflate(R.layout.appcompat_manager_chip_assist, presets, false);
            chip.setText("\u00D7" + f);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { etFactor.setText(f); }
            });
            presets.addView(chip);
        }
        final double[] steps = {0, 0.5, 1};
        final int[] labels = {R.string.rm_round_none, R.string.rm_round_half, R.string.rm_round_one};
        for (int i = 0; i < steps.length; i++) {
            final double st = steps[i];
            Chip chip = (Chip) getLayoutInflater().inflate(R.layout.appcompat_manager_chip, roundGroup, false);
            chip.setId(View.generateViewId());
            chip.setText(getString(labels[i]));
            chip.setChecked(st == step[0]);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    step[0] = st;
                    refresh.run();
                }
            });
            roundGroup.addView(chip);
        }
        etFactor.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) { refresh.run(); }
        });
        refresh.run();

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.rm_scale)
                .setView(body)
                .setNegativeButton(R.string.rm_cancel, null)
                .setPositiveButton(R.string.rm_apply, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        double f = parseFactor(etFactor.getText() == null ? "" : etFactor.getText().toString());
                        if (f > 0) applyScale(list, f, step[0]);
                    }
                })
                .show();
    }

    private static double parseFactor(String s) {
        try {
            return Double.parseDouble(s.trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    private void applyScale(List<ResXmlDoc.Entry> list, double factor, double step) {
        final Map<ResXmlDoc, List<ResXmlDoc.Change>> byDoc = new LinkedHashMap<ResXmlDoc, List<ResXmlDoc.Change>>();
        int n = 0;
        for (ResXmlDoc.Entry e : list) {
            String nv = ResTools.scaleDimen(e.inner.trim(), factor, step);
            if (nv == null || nv.equals(e.inner.trim())) continue;
            ResXmlDoc.Draft dr = e.draft();
            dr.value = nv;
            List<ResXmlDoc.Change> l = byDoc.get(e.doc);
            if (l == null) {
                l = new ArrayList<ResXmlDoc.Change>();
                byDoc.put(e.doc, l);
            }
            l.add(new ResXmlDoc.Change(e, dr));
            n++;
        }
        if (n == 0) return;
        runWithUndo(getString(R.string.rm_scaled, n), new Op() {
            @Override public void run() throws IOException {
                for (Map.Entry<ResXmlDoc, List<ResXmlDoc.Change>> m : byDoc.entrySet()) {
                    m.getKey().applyAll(m.getValue());
                    m.getKey().save();
                }
            }
        });
    }

    private String defaultItemKey(int mode, int index) {
        if (mode == MODE_PLURALS) {
            String[] q = {"one", "other", "few", "many", "two", "zero"};
            return q[Math.min(index, q.length - 1)];
        }
        return "";
    }

    private void addItemRow(final LinearLayout container, final List<ItemRow> list, int mode,
                            String key, String value) {
        View v = LayoutInflater.from(this).inflate(R.layout.res_manager_row, container, false);
        final ItemRow r = new ItemRow();
        r.view = v;
        r.tilKey = v.findViewById(R.id.til_key);
        r.etKey = v.findViewById(R.id.et_key);
        r.tilValue = v.findViewById(R.id.til_value);
        r.etValue = v.findViewById(R.id.et_value);
        MaterialButton remove = v.findViewById(R.id.btn_remove);

        if (mode == MODE_ARRAY) {
            r.tilKey.setVisibility(View.GONE);
        } else if (mode == MODE_PLURALS) {
            r.tilKey.setHint(getString(R.string.rm_quantity));
            r.etKey.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1,
                    new String[]{"zero", "one", "two", "few", "many", "other"}));
            r.etKey.setInputType(0);
        } else {
            r.tilKey.setHint(getString(R.string.rm_hint_item_name));
        }
        r.etKey.setText(key == null ? "" : key, false);
        r.etValue.setText(value == null ? "" : value);
        r.tilValue.setHint(mode == MODE_STYLE ? getString(R.string.rm_hint_item_value)
                : getString(R.string.rm_hint_item));

        remove.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                container.removeView(r.view);
                list.remove(r);
                updateItemCount(container);
            }
        });

        list.add(r);
        container.addView(v);
    }

    private void commit(final ResXmlDoc.Entry existing, final ResXmlDoc.Draft draft, final String fileName) {
        commitFull(existing, draft, fileName, false, null);
    }

    /**
     * Saves an entry. When the name changed, the project is scanned for references first and the
     * user decides whether they are updated too. {@code nightSet} is true when the colour editor
     * controls the dark twin; {@code night} is its value or null to remove it.
     */
    private void commitFull(final ResXmlDoc.Entry existing, final ResXmlDoc.Draft draft,
                            final String fileName, final boolean nightSet, final String night) {
        final boolean renamed = existing != null && !existing.name.equals(draft.name);
        if (!renamed) {
            finishCommit(existing, draft, fileName, nightSet, night, false);
            return;
        }
        progress.setVisibility(View.VISIBLE);
        final File filesDir = resRoot.getParentFile();
        final String tag = existing.tag;
        final String oldName = existing.name;
        new Thread(new Runnable() {
            @Override public void run() {
                final ResProject.Scan scan = ResProject.scan(filesDir, tag, oldName);
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        progress.setVisibility(View.GONE);
                        if (scan.refs == 0) {
                            finishCommit(existing, draft, fileName, nightSet, night, false);
                            return;
                        }
                        new MaterialAlertDialogBuilder(ResManagerActivity.this)
                                .setTitle(R.string.rm_rename_refs_title)
                                .setMessage(getString(R.string.rm_rename_refs_msg, oldName, draft.name,
                                        scan.refs, scan.files.size()))
                                .setNeutralButton(R.string.rm_cancel, null)
                                .setNegativeButton(R.string.rm_rename_only, new DialogInterface.OnClickListener() {
                                    @Override public void onClick(DialogInterface d, int w) {
                                        finishCommit(existing, draft, fileName, nightSet, night, false);
                                    }
                                })
                                .setPositiveButton(R.string.rm_rename_update, new DialogInterface.OnClickListener() {
                                    @Override public void onClick(DialogInterface d, int w) {
                                        finishCommit(existing, draft, fileName, nightSet, night, true);
                                    }
                                })
                                .show();
                    }
                });
            }
        }).start();
    }

    private void finishCommit(final ResXmlDoc.Entry existing, final ResXmlDoc.Draft draft,
                              final String fileName, final boolean nightSet, final String night,
                              final boolean updateRefs) {
        final boolean renamed = existing != null && !existing.name.equals(draft.name);
        final String oldName = existing == null ? draft.name : existing.name;
        final String tag = draft.tag;
        final File filesDir = resRoot.getParentFile();
        final String currentFolder = folder;
        final List<File> extra = new ArrayList<File>();
        if (renamed) {
            extra.addAll(ResProject.otherDefinitions(resRoot, currentFolder, tag, oldName));
            if (updateRefs) extra.addAll(ResProject.scan(filesDir, tag, oldName).files);
        }
        if (nightSet) extra.addAll(ResProject.nightFiles(resRoot, fileName, tag, oldName));
        // The saved message names the file it went into, so the written path is never a guess.
        runWithUndo(getString(existing == null ? R.string.rm_created : R.string.rm_saved, draft.name)
                        + " \u00B7 " + currentFolder + "/" + fileName,
                new Op() {
                    @Override public void run() throws IOException {
                        if (existing == null) {
                            ResXmlDoc d = docFor(fileName);
                            d.append(draft);
                            d.save();
                        } else if (existing.doc.file.getName().equals(fileName)) {
                            existing.doc.apply(existing, draft);
                            existing.doc.save();
                        } else {
                            existing.doc.remove(Collections.singletonList(existing));
                            existing.doc.save();
                            ResXmlDoc target = docFor(fileName);
                            target.append(draft);
                            target.save();
                        }
                        if (renamed) {
                            ResProject.renameElsewhere(resRoot, currentFolder, tag, oldName, draft.name,
                                    updateRefs, filesDir);
                        }
                        if (nightSet) {
                            ResProject.setNight(resRoot, fileName, tag, draft.name, draft.name, night);
                        }
                    }
                }, extra);
    }

    private void deleteEntries(final Collection<ResXmlDoc.Entry> entries) {
        if (entries.isEmpty()) return;
        final List<ResXmlDoc.Entry> list = new ArrayList<ResXmlDoc.Entry>(entries);
        final int n = list.size();
        String msg = n == 1 ? getString(R.string.rm_deleted_one, list.get(0).name)
                : getString(R.string.rm_deleted_n, n);
        runWithUndo(msg,
                new Op() {
                    @Override public void run() throws IOException {
                        Map<ResXmlDoc, List<ResXmlDoc.Entry>> byDoc =
                                new LinkedHashMap<ResXmlDoc, List<ResXmlDoc.Entry>>();
                        for (ResXmlDoc.Entry e : list) {
                            List<ResXmlDoc.Entry> part = byDoc.get(e.doc);
                            if (part == null) {
                                part = new ArrayList<ResXmlDoc.Entry>();
                                byDoc.put(e.doc, part);
                            }
                            part.add(e);
                        }
                        for (Map.Entry<ResXmlDoc, List<ResXmlDoc.Entry>> e : byDoc.entrySet()) {
                            e.getKey().remove(e.getValue());
                            e.getKey().save();
                        }
                    }
                });
    }

    // ------------------------------------------------------------------ move / files

    private void showMoveDialog() {
        final List<String> names = new ArrayList<String>(docs.keySet());
        if (!names.contains(defaultFile())) names.add(defaultFile());
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.rm_move_to_file)
                .setItems(names.toArray(new String[0]), new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int which) {
                        moveEntries(new ArrayList<ResXmlDoc.Entry>(selected), names.get(which));
                    }
                })
                .setNegativeButton(R.string.rm_cancel, null)
                .show();
    }

    private void moveEntries(final List<ResXmlDoc.Entry> picked, final String fileName) {
        if (picked.isEmpty()) return;
        final int n = picked.size();
        if (actionMode != null) actionMode.finish();
        runWithUndo(getString(R.string.rm_moved_n, n, fileName), new Op() {
            @Override public void run() throws IOException {
                ResXmlDoc target = docFor(fileName);
                for (ResXmlDoc.Entry e : picked) {
                    if (e.doc == target) continue;
                    ResXmlDoc.Draft d = e.draft();
                    e.doc.remove(Collections.singletonList(e));
                    e.doc.save();
                    target.append(d);
                }
                target.save();
            }
        });
    }

    private void showNewFileDialog() {
        View body = LayoutInflater.from(this).inflate(R.layout.res_manager_dialog_input, null);
        final TextInputLayout til = body.findViewById(R.id.til_input);
        final TextInputEditText et = body.findViewById(R.id.et_input);
        til.setHint(getString(R.string.rm_hint_file_name));
        til.setHelperText(getString(R.string.rm_helper_file_name));
        et.setText(defaultFile());
        final AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(getString(R.string.rm_new_file, kindName()))
                .setView(body)
                .setNegativeButton(R.string.rm_cancel, null)
                .setPositiveButton(R.string.rm_create, null)
                .create();
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String name = et.getText() == null ? "" : et.getText().toString().trim();
                if (!name.toLowerCase(Locale.US).endsWith(".xml")) name = name + ".xml";
                if (!FILE_NAME.matcher(name).matches()) {
                    til.setError(getString(R.string.rm_err_file_name));
                    return;
                }
                File f = new File(new File(resRoot, folder), name);
                if (f.exists()) {
                    til.setError(getString(R.string.rm_err_file_exists));
                    return;
                }
                try {
                    ResXmlDoc.blank(f).save();
                } catch (IOException ex) {
                    til.setError(getString(R.string.rm_save_failed, String.valueOf(ex.getMessage())));
                    return;
                }
                dialog.dismiss();
                filter = name;
                reload();
                Snackbar.make(root, getString(R.string.rm_file_created, name), Snackbar.LENGTH_SHORT)
                        .setAnchorView(fab).show();
            }
        });
    }

    private void showFileActions(final ResXmlDoc doc) {
        final String[] items = {getString(R.string.rm_rename_file), getString(R.string.rm_delete_file)};
        new MaterialAlertDialogBuilder(this)
                .setTitle(doc.file.getName())
                .setItems(items, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int which) {
                        if (which == 0) showRenameFileDialog(doc);
                        else confirmDeleteFile(doc);
                    }
                })
                .setNegativeButton(R.string.rm_cancel, null)
                .show();
    }

    private void showRenameFileDialog(final ResXmlDoc doc) {
        View body = LayoutInflater.from(this).inflate(R.layout.res_manager_dialog_input, null);
        final TextInputLayout til = body.findViewById(R.id.til_input);
        final TextInputEditText et = body.findViewById(R.id.et_input);
        til.setHint(getString(R.string.rm_hint_file_name));
        til.setHelperText(getString(R.string.rm_helper_file_name));
        et.setText(doc.file.getName());
        final AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.rm_rename_file)
                .setView(body)
                .setNegativeButton(R.string.rm_cancel, null)
                .setPositiveButton(R.string.rm_save, null)
                .create();
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String name = et.getText() == null ? "" : et.getText().toString().trim();
                if (!name.toLowerCase(Locale.US).endsWith(".xml")) name = name + ".xml";
                if (!FILE_NAME.matcher(name).matches()) {
                    til.setError(getString(R.string.rm_err_file_name));
                    return;
                }
                File target = new File(new File(resRoot, folder), name);
                if (target.exists() && !target.equals(doc.file)) {
                    til.setError(getString(R.string.rm_err_file_exists));
                    return;
                }
                if (!doc.file.renameTo(target)) {
                    til.setError(getString(R.string.rm_err_file_rename));
                    return;
                }
                dialog.dismiss();
                filter = F_ALL;
                reload();
            }
        });
    }

    private void confirmDeleteFile(final ResXmlDoc doc) {
        final int n = entriesOf(doc).size();
        new MaterialAlertDialogBuilder(this)
                .setTitle(getString(R.string.rm_delete_file_title, doc.file.getName()))
                .setMessage(getString(R.string.rm_delete_file_msg, n, kindName()))
                .setNegativeButton(R.string.rm_cancel, null)
                .setPositiveButton(R.string.rm_delete, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int which) {
                        final String text = doc.text;
                        final File f = doc.file;
                        if (!f.delete()) {
                            Snackbar.make(root, getString(R.string.rm_save_failed, f.getName()),
                                    Snackbar.LENGTH_LONG).setAnchorView(fab).show();
                            return;
                        }
                        filter = F_ALL;
                        reload();
                        Snackbar sb = Snackbar.make(root, getString(R.string.rm_file_deleted, f.getName()),
                                Snackbar.LENGTH_LONG).setAnchorView(fab);
                        sb.setAction(R.string.rm_undo, new View.OnClickListener() {
                            @Override public void onClick(View v) {
                                try {
                                    ResXmlDoc.write(f, text);
                                } catch (IOException ignored) { }
                                reload();
                            }
                        });
                        sb.show();
                    }
                })
                .show();
    }

    // ------------------------------------------------------------------ language folders

    private void showFolderDialog() {
        List<String> folders = new ArrayList<String>();
        folders.add(BASE_FOLDER);
        File[] dirs = resRoot.listFiles();
        if (dirs != null) {
            List<String> extra = new ArrayList<String>();
            for (File d : dirs) {
                if (d.isDirectory() && d.getName().startsWith("values-") && !folders.contains(d.getName())) {
                    extra.add(d.getName());
                }
            }
            Collections.sort(extra);
            folders.addAll(extra);
        }
        final List<String> names = new ArrayList<String>();
        List<String> labels = new ArrayList<String>();
        for (String f : folders) {
            names.add(f);
            labels.add(getString(R.string.rm_folder_item, folderLabel(f), f, countEntries(new File(resRoot, f))));
        }
        labels.add(getString(R.string.rm_new_language));
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.rm_language)
                .setItems(labels.toArray(new String[0]), new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int which) {
                        if (which == names.size()) {
                            showNewLanguageDialog();
                        } else {
                            folder = names.get(which);
                            filter = F_ALL;
                            reload();
                        }
                    }
                })
                .setNegativeButton(R.string.rm_cancel, null)
                .show();
    }

    private int countEntries(File dir) {
        int n = 0;
        File[] files = dir.listFiles();
        if (files == null) return 0;
        for (File f : files) {
            if (!f.isFile() || !f.getName().toLowerCase(Locale.US).endsWith(".xml")) continue;
            try {
                ResXmlDoc d = ResXmlDoc.load(f);
                n += entriesOf(d).size();
            } catch (IOException ignored) { }
        }
        return n;
    }

    private void showNewLanguageDialog() {
        View body = LayoutInflater.from(this).inflate(R.layout.res_manager_dialog_input, null);
        final TextInputLayout til = body.findViewById(R.id.til_input);
        final TextInputEditText et = body.findViewById(R.id.et_input);
        til.setHint(getString(R.string.rm_hint_lang_code));
        til.setHelperText(getString(R.string.rm_helper_lang_code));
        final AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.rm_new_language)
                .setView(body)
                .setNegativeButton(R.string.rm_cancel, null)
                .setPositiveButton(R.string.rm_create, null)
                .create();
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String code = et.getText() == null ? "" : et.getText().toString().trim();
                if (!LANG_CODE.matcher(code).matches()) {
                    til.setError(getString(R.string.rm_err_lang_code));
                    return;
                }
                File dir = new File(resRoot, BASE_FOLDER + "-" + code);
                if (dir.exists()) {
                    til.setError(getString(R.string.rm_err_lang_exists));
                    return;
                }
                if (!dir.mkdirs()) {
                    til.setError(getString(R.string.rm_err_folder_create));
                    return;
                }
                dialog.dismiss();
                folder = dir.getName();
                filter = F_ALL;
                reload();
            }
        });
    }

    private String folderLabel(String name) {
        if (BASE_FOLDER.equals(name)) return getString(R.string.rm_default_language);
        String code = name.startsWith("values-") ? name.substring(7) : name;
        String plain = code.replace("b+", "").replace("-r", "-");
        String[] parts = plain.split("-");
        String base = parts[0].toLowerCase(Locale.US);
        String nice = LANG_NAMES.get(base);
        return nice == null ? code : nice + " (" + code + ")";
    }

    // ------------------------------------------------------------------ sorting / copy

    private void showSortDialog() {
        String[] items;
        if ("color".equals(resTags()[0])) {
            items = new String[]{
                    getString(R.string.rm_sort_file), getString(R.string.rm_sort_name),
                    getString(R.string.rm_sort_name_desc), getString(R.string.rm_sort_value),
                    getString(R.string.rm_sort_hue), getString(R.string.rm_sort_luma)};
        } else {
            items = new String[]{
                    getString(R.string.rm_sort_file), getString(R.string.rm_sort_name),
                    getString(R.string.rm_sort_name_desc), getString(R.string.rm_sort_value)};
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.rm_sort)
                .setSingleChoiceItems(items, sortMode, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int which) {
                        sortMode = which;
                        d.dismiss();
                        applyFilter();
                    }
                })
                .setNegativeButton(R.string.rm_cancel, null)
                .show();
    }

    private void copyText(String label, String text) {
        ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        if (cm == null) return;
        cm.setPrimaryClip(ClipData.newPlainText(label, text));
    }

    private void copyVisibleXml() {
        List<ResXmlDoc.Entry> list = new ArrayList<ResXmlDoc.Entry>();
        for (Row r : rows) if (r.entry != null) list.add(r.entry);
        if (list.isEmpty()) {
            Toast.makeText(this, R.string.rm_empty_clean_msg, Toast.LENGTH_SHORT).show();
            return;
        }
        copyText(getString(R.string.rm_copy_visible), xmlOf(list));
        Snackbar.make(root, getString(R.string.rm_copied_n, list.size()), Snackbar.LENGTH_SHORT)
                .setAnchorView(fab).show();
    }

    private String xmlOf(Collection<ResXmlDoc.Entry> list) {
        StringBuilder sb = new StringBuilder();
        for (ResXmlDoc.Entry e : list) {
            sb.append(e.tagText()).append('\n');
        }
        return sb.toString();
    }

    // ------------------------------------------------------------------ import / fill

    private void importFromClipboard() {
        ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        if (cm == null || !cm.hasPrimaryClip() || cm.getPrimaryClip() == null
                || cm.getPrimaryClip().getItemCount() == 0) {
            Toast.makeText(this, getString(R.string.rm_import_nothing, kindName()), Toast.LENGTH_SHORT).show();
            return;
        }
        CharSequence cs = cm.getPrimaryClip().getItemAt(0).coerceToText(this);
        String text = cs == null ? "" : cs.toString();
        ResXmlDoc parsed = ResXmlDoc.fromText(new File("clipboard.xml"), text);
        final List<ResXmlDoc.Draft> fresh = new ArrayList<ResXmlDoc.Draft>();
        final List<String> names = new ArrayList<String>();
        for (ResXmlDoc.Entry e : parsed.entries) {
            if (!handles(e.tag)) continue;
            ResXmlDoc.Draft d = e.draft();
            fresh.add(d);
            names.add(d.name);
        }
        if (fresh.isEmpty()) {
            Toast.makeText(this, getString(R.string.rm_import_nothing, kindName()), Toast.LENGTH_LONG).show();
            return;
        }
        int existingCount = 0;
        for (String n : names) if (nameCounts.containsKey(resTags()[0] + "|" + n)) existingCount++;
        final String fileName = defaultTargetFile();
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.rm_import_clipboard)
                .setMessage(getString(R.string.rm_import_msg, fresh.size(), existingCount, fileName, kindName()))
                .setNegativeButton(R.string.rm_cancel, null)
                .setNeutralButton(R.string.rm_import_new_only, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int which) {
                        importDrafts(fresh, names, fileName, false);
                    }
                })
                .setPositiveButton(R.string.rm_import_all, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int which) {
                        importDrafts(fresh, names, fileName, true);
                    }
                })
                .show();
    }

    private void importDrafts(final List<ResXmlDoc.Draft> drafts, final List<String> names,
                              final String fileName, final boolean overwrite) {
        final int[] added = {0};
        runWithUndo(getString(R.string.rm_imported, drafts.size(), kindName()), new Op() {
            @Override public void run() throws IOException {
                ResXmlDoc target = docFor(fileName);
                for (int i = 0; i < drafts.size(); i++) {
                    ResXmlDoc.Draft d = drafts.get(i);
                    ResXmlDoc.Entry old = null;
                    for (ResXmlDoc.Entry e : target.entries) {
                        if (e.name.equals(d.name) && e.tag.equals(d.tag)) old = e;
                    }
                    if (old != null) {
                        if (!overwrite) continue;
                        target.apply(old, d);
                    } else {
                        target.append(d);
                    }
                    added[0]++;
                }
                target.save();
            }
        });
    }

    private void fillMissing() {
        if (missing.isEmpty()) return;
        final String fileName = defaultTargetFile();
        final List<ResXmlDoc.Draft> drafts = new ArrayList<ResXmlDoc.Draft>();
        for (ResXmlDoc.Entry e : missing) {
            ResXmlDoc.Draft d = e.draft();
            if (!e.isContainer()) d.value = e.inner;
            drafts.add(d);
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.rm_fill_missing)
                .setMessage(getString(R.string.rm_fill_missing_msg, drafts.size(), fileName, kindName()))
                .setNegativeButton(R.string.rm_cancel, null)
                .setPositiveButton(R.string.rm_fill, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int which) {
                        runWithUndo(getString(R.string.rm_filled, drafts.size(), kindName()), new Op() {
                            @Override public void run() throws IOException {
                                ResXmlDoc target = docFor(fileName);
                                for (ResXmlDoc.Draft dr : drafts) target.append(dr);
                                target.save();
                            }
                        });
                    }
                })
                .show();
    }

    // ------------------------------------------------------------------ undo, duplicate, unused

    /** Reverts the newest snapshot in the history. Can be repeated. */
    private void undoLast() {
        if (history.isEmpty()) {
            Snackbar.make(root, R.string.rm_nothing_to_undo, Snackbar.LENGTH_SHORT)
                    .setAnchorView(fab).show();
            return;
        }
        Map<File, String> before = history.remove(history.size() - 1);
        restore(before);
        reload();
        Snackbar.make(root, R.string.rm_undone, Snackbar.LENGTH_SHORT).setAnchorView(fab).show();
    }

    /** Copies the selected entries inside their own file, under a free name. */
    private void duplicateEntries(final List<ResXmlDoc.Entry> picked) {
        if (picked.isEmpty()) return;
        if (actionMode != null) actionMode.finish();
        final List<ResXmlDoc.Draft> drafts = new ArrayList<ResXmlDoc.Draft>();
        final List<ResXmlDoc> targets = new ArrayList<ResXmlDoc>();
        final Set<String> taken = new HashSet<String>();
        for (ResXmlDoc.Entry e : picked) {
            ResXmlDoc.Draft d = e.draft();
            String candidate = e.name + "_copy";
            int i = 2;
            while (taken.contains(e.tag + "|" + candidate) || findNameOwner(e.tag, candidate, null) != null) {
                candidate = e.name + "_copy" + i;
                i++;
            }
            taken.add(e.tag + "|" + candidate);
            d.name = candidate;
            drafts.add(d);
            targets.add(e.doc);
        }
        runWithUndo(getString(R.string.rm_duplicated, drafts.get(0).name), new Op() {
            @Override public void run() throws IOException {
                Set<ResXmlDoc> saved = new HashSet<ResXmlDoc>();
                for (int i = 0; i < drafts.size(); i++) {
                    ResXmlDoc doc = targets.get(i);
                    doc.append(drafts.get(i));
                    saved.add(doc);
                }
                for (ResXmlDoc doc : saved) doc.save();
            }
        });
    }

    /** Number of entries of the current folder that no source file references. */
    private int unusedCount() {
        int n = 0;
        for (ResXmlDoc d : docs.values()) {
            for (ResXmlDoc.Entry e : entriesOf(d)) {
                if (!isUsed(e)) n++;
            }
        }
        return n;
    }

    /**
     * Reads every .java and .xml file of the project once and remembers which
     * {@code @type/name} and {@code R.type.name} references exist, so the Unused filter can
     * show what nothing points at. Runs off the main thread.
     */
    private void findUnused() {
        progress.setVisibility(View.VISIBLE);
        final File root = resRoot.getParentFile();
        new Thread(new Runnable() {
            @Override public void run() {
                final Map<String, Integer> found = scanRefs(root);
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        usedRefs.clear();
                        usedRefs.addAll(found.keySet());
                        useCounts.clear();
                        useCounts.putAll(found);
                        unusedScanned = true;
                        progress.setVisibility(View.GONE);
                        int un = unusedCount();
                        filter = un > 0 ? F_UNUSED : F_ALL;
                        rebuildChips();
                        applyFilter();
                        Snackbar.make(root(), un > 0
                                        ? getString(R.string.rm_unused_found, un, kindName())
                                        : getString(R.string.rm_unused_none, kindName()),
                                Snackbar.LENGTH_LONG).setAnchorView(fab).show();
                    }
                });
            }
        }).start();
    }

    private View root() {
        return root;
    }

    private static void bump(Map<String, Integer> m, String key) {
        Integer c = m.get(key);
        m.put(key, c == null ? 1 : c + 1);
    }

    /**
     * Counts how often every entry of this manager is referenced in the project. Array entries
     * are looked up as {@code @array/x}, styles also count as used when another style names them
     * as parent or inherits from them through a dotted name.
     */
    private Map<String, Integer> scanRefs(File root) {
        Map<String, Integer> used = new HashMap<String, Integer>();
        for (File f : ResProject.textFiles(root)) {
            String text;
            try {
                text = ResProject.readText(f);
            } catch (IOException ex) {
                continue;
            }
            for (String tag : resTags()) {
                String type = ResTools.refType(tag);
                java.util.regex.Matcher ref = java.util.regex.Pattern
                        .compile("@\\+?" + java.util.regex.Pattern.quote(type) + "/([A-Za-z0-9_.]+)")
                        .matcher(text);
                while (ref.find()) bump(used, tag + "|" + ref.group(1));
                java.util.regex.Matcher r = java.util.regex.Pattern
                        .compile("\\bR\\." + java.util.regex.Pattern.quote(type.replace('-', '_'))
                                + "\\.([A-Za-z0-9_]+)")
                        .matcher(text);
                while (r.find()) bump(used, tag + "|" + r.group(1));
                if ("style".equals(tag)) {
                    java.util.regex.Matcher par = java.util.regex.Pattern
                            .compile("parent\\s*=\\s*\"(?:@style/)?([^\"]+)\"").matcher(text);
                    while (par.find()) bump(used, "style|" + par.group(1));
                    java.util.regex.Matcher nm = java.util.regex.Pattern
                            .compile("<style\\s+[^>]*?name\\s*=\\s*\"([^\"]+)\"").matcher(text);
                    while (nm.find()) {
                        String n = nm.group(1);
                        int dot = n.lastIndexOf('.');
                        while (dot > 0) {
                            n = n.substring(0, dot);
                            bump(used, "style|" + n);
                            dot = n.lastIndexOf('.');
                        }
                    }
                }
            }
        }
        return used;
    }

    private boolean isUsed(ResXmlDoc.Entry e) {
        return usedRefs.contains(keyOf(e)) || usedRefs.contains(e.tag + "|" + e.name.replace('.', '_'));
    }

    /** Writes the missing entries of the default folder into every values-xx folder. */
    private void addMissingToAllLanguages() {
        final List<File> folders = new ArrayList<File>();
        File[] dirs = resRoot.listFiles();
        if (dirs != null) {
            for (File d : dirs) {
                if (d.isDirectory() && d.getName().startsWith(BASE_FOLDER + "-")) folders.add(d);
            }
        }
        Collections.sort(folders, new Comparator<File>() {
            @Override public int compare(File a, File b) {
                return a.getName().compareToIgnoreCase(b.getName());
            }
        });
        if (folders.isEmpty()) {
            Snackbar.make(root, R.string.rm_no_languages, Snackbar.LENGTH_SHORT)
                    .setAnchorView(fab).show();
            return;
        }
        final List<ResXmlDoc.Draft> base = new ArrayList<ResXmlDoc.Draft>();
        Map<String, ResXmlDoc> baseFolder = new LinkedHashMap<String, ResXmlDoc>();
        loadFolder(BASE_FOLDER, baseFolder);
        for (ResXmlDoc d : baseFolder.values()) {
            for (ResXmlDoc.Entry e : entriesOf(d)) base.add(e.draft());
        }
        int totalMissing = 0;
        for (File f : folders) {
            Map<String, ResXmlDoc> folderDocs = new LinkedHashMap<String, ResXmlDoc>();
            loadFolder(f.getName(), folderDocs);
            Set<String> present = new HashSet<String>();
            for (ResXmlDoc d : folderDocs.values()) {
                for (ResXmlDoc.Entry e : entriesOf(d)) present.add(keyOf(e));
            }
            for (ResXmlDoc.Draft d : base) {
                if (!present.contains(d.tag + "|" + d.name)) totalMissing++;
            }
        }
        if (totalMissing == 0) {
            Snackbar.make(root, getString(R.string.rm_unused_none, kindName()), Snackbar.LENGTH_SHORT)
                    .setAnchorView(fab).show();
            return;
        }
        final int missingTotal = totalMissing;
        final int folderCount = folders.size();
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.rm_add_all_languages)
                .setMessage(getString(R.string.rm_add_all_msg, missingTotal, kindName(), folderCount))
                .setNegativeButton(R.string.rm_cancel, null)
                .setPositiveButton(R.string.rm_fill, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int which) {
                        final int[] added = {0};
                        runWithUndo(getString(R.string.rm_added_languages, missingTotal,
                                kindName(), folderCount), new Op() {
                            @Override public void run() throws IOException {
                                for (File f : folders) {
                                    Map<String, ResXmlDoc> folderDocs =
                                            new LinkedHashMap<String, ResXmlDoc>();
                                    loadFolder(f.getName(), folderDocs);
                                    Set<String> present = new HashSet<String>();
                                    for (ResXmlDoc doc : folderDocs.values()) {
                                        for (ResXmlDoc.Entry e : entriesOf(doc)) present.add(keyOf(e));
                                    }
                                    File target = new File(f, defaultFile());
                                    ResXmlDoc doc = target.exists()
                                            ? ResXmlDoc.load(target) : ResXmlDoc.blank(target);
                                    for (ResXmlDoc.Draft draft : base) {
                                        if (present.contains(draft.tag + "|" + draft.name)) continue;
                                        doc.append(draft);
                                        added[0]++;
                                    }
                                    doc.save();
                                }
                            }
                        });
                    }
                })
                .show();
    }

    // ------------------------------------------------------------------ selection

    private void startSelection(ResXmlDoc.Entry e) {
        selected.clear();
        selected.add(e);
        actionMode = startSupportActionMode(new ActionMode.Callback() {
            @Override public boolean onCreateActionMode(ActionMode mode, Menu menu) {
                mode.getMenuInflater().inflate(R.menu.res_manager_action_menu, menu);
                return true;
            }

            @Override public boolean onPrepareActionMode(ActionMode mode, Menu menu) { return false; }

            @Override public boolean onActionItemClicked(ActionMode mode, MenuItem item) {
                int id = item.getItemId();
                if (id == R.id.action_delete) {
                    List<ResXmlDoc.Entry> list = new ArrayList<ResXmlDoc.Entry>(selected);
                    mode.finish();
                    deleteEntries(list);
                    return true;
                }
                if (id == R.id.action_select_all) {
                    selected.clear();
                    for (Row r : rows) if (r.entry != null) selected.add(r.entry);
                    updateSelectionTitle();
                    adapter.notifyDataSetChanged();
                    return true;
                }
                if (id == R.id.action_duplicate) {
                    List<ResXmlDoc.Entry> list = new ArrayList<ResXmlDoc.Entry>(selected);
                    duplicateEntries(list);
                    return true;
                }
                if (id == R.id.action_move) { showMoveDialog(); return true; }
                if (id == R.id.action_copy_xml) {
                    copyText(getString(R.string.rm_copy_xml), xmlOf(selected));
                    Snackbar.make(root, getString(R.string.rm_copied_n, selected.size()),
                            Snackbar.LENGTH_SHORT).setAnchorView(fab).show();
                    mode.finish();
                    return true;
                }
                if (id == R.id.action_copy_refs) {
                    StringBuilder sb = new StringBuilder();
                    for (ResXmlDoc.Entry e : selected) {
                        if (sb.length() > 0) sb.append('\n');
                        sb.append('@').append(ResTools.refType(e.tag)).append('/').append(e.name);
                    }
                    copyText(getString(R.string.rm_copy_refs), sb.toString());
                    Snackbar.make(root, getString(R.string.rm_copied_n, selected.size()),
                            Snackbar.LENGTH_SHORT).setAnchorView(fab).show();
                    mode.finish();
                    return true;
                }
                return false;
            }

            @Override public void onDestroyActionMode(ActionMode mode) {
                actionMode = null;
                selected.clear();
                adapter.notifyDataSetChanged();
            }
        });
        updateSelectionTitle();
    }

    private void toggleSelection(ResXmlDoc.Entry e) {
        if (selected.contains(e)) selected.remove(e);
        else selected.add(e);
        if (selected.isEmpty()) {
            if (actionMode != null) actionMode.finish();
        } else {
            updateSelectionTitle();
            adapter.notifyDataSetChanged();
        }
    }

    private void updateSelectionTitle() {
        if (actionMode == null) return;
        actionMode.setTitle(getString(R.string.rm_selected, selected.size()));
    }

    // ------------------------------------------------------------------ swipe

    private void setupSwipe() {
        swipeBg = new GradientDrawable();
        swipeBg.setCornerRadius(dp(16));
        swipeBg.setColor(MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorErrorContainer, 0xFFF9DEDC));
        Drawable ic = ContextCompat.getDrawable(this, R.drawable.ic_appcompat_delete);
        if (ic != null) {
            swipeIcon = DrawableCompat.wrap(ic.mutate());
            DrawableCompat.setTint(swipeIcon, MaterialColors.getColor(this,
                    com.google.android.material.R.attr.colorOnErrorContainer, 0xFF410E0B));
        }
        ItemTouchHelper helper = new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0,
                ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override public int getSwipeDirs(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh) {
                int pos = vh.getAdapterPosition();
                if (actionMode != null || pos < 0 || pos >= rows.size() || rows.get(pos).entry == null) return 0;
                return super.getSwipeDirs(rv, vh);
            }

            @Override public boolean onMove(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh,
                                            @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override public void onSwiped(@NonNull RecyclerView.ViewHolder vh, int direction) {
                int pos = vh.getAdapterPosition();
                if (pos < 0 || pos >= rows.size() || rows.get(pos).entry == null) {
                    adapter.notifyDataSetChanged();
                    return;
                }
                deleteEntries(Collections.singletonList(rows.get(pos).entry));
            }

            @Override public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView rv,
                                              @NonNull RecyclerView.ViewHolder vh, float dX, float dY,
                                              int state, boolean active) {
                View v = vh.itemView;
                if (dX != 0 && state == ItemTouchHelper.ACTION_STATE_SWIPE) {
                    int bottom = v.getBottom() - dp(8);
                    swipeBg.setBounds(v.getLeft(), v.getTop(), v.getRight(), bottom);
                    swipeBg.draw(c);
                    if (swipeIcon != null) {
                        int size = dp(24);
                        int cy = (v.getTop() + bottom) / 2;
                        int x = dX > 0 ? v.getLeft() + dp(20) : v.getRight() - dp(20) - size;
                        swipeIcon.setBounds(x, cy - size / 2, x + size, cy + size / 2);
                        swipeIcon.draw(c);
                    }
                }
                super.onChildDraw(c, rv, vh, dX, dY, state, active);
            }
        });
        helper.attachToRecyclerView(recycler);
    }

    // ------------------------------------------------------------------ adapter

    private CharSequence highlight(String text) {
        String q = query.trim();
        int ql = q.length();
        if (ql == 0 || text == null || text.length() < ql) return text;
        SpannableString ss = null;
        for (int i = 0; i + ql <= text.length(); i++) {
            if (text.regionMatches(true, i, q, 0, ql)) {
                if (ss == null) ss = new SpannableString(text);
                ss.setSpan(new BackgroundColorSpan(hlBg), i, i + ql, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                ss.setSpan(new ForegroundColorSpan(hlFg), i, i + ql, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                i += ql - 1;
            }
        }
        return ss == null ? text : ss;
    }

    /** Value line shown in the list for one entry. */
    private String valueLine(ResXmlDoc.Entry e) {
        if (!e.isContainer()) return e.decoded();
        StringBuilder sb = new StringBuilder();
        if (e.parent != null && e.parent.length() > 0) sb.append("parent: ").append(e.parent).append(" \u00B7 ");
        sb.append(getString(R.string.rm_items, e.items.size()));
        if (!e.items.isEmpty()) {
            sb.append(" \u00B7 ");
            ResXmlDoc.Item first = e.items.get(0);
            if (first.key.length() > 0) sb.append(first.key).append(": ");
            sb.append(ResXmlDoc.decode(first.value));
            if (e.items.size() > 1) sb.append(" \u2026");
        }
        return sb.toString();
    }

    private final class ListAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

        @Override public int getItemCount() { return rows.size(); }

        @Override public int getItemViewType(int position) { return rows.get(position).type; }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            LayoutInflater inf = LayoutInflater.from(parent.getContext());
            if (viewType == T_HEADER) {
                return new HeaderHolder(inf.inflate(R.layout.res_manager_header, parent, false));
            }
            return new EntryHolder(inf.inflate(R.layout.res_manager_item, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            final Row row = rows.get(position);
            if (holder instanceof HeaderHolder) {
                ((HeaderHolder) holder).title.setText(row.title);
                return;
            }
            final EntryHolder h = (EntryHolder) holder;
            final ResXmlDoc.Entry e = row.entry;

            h.name.setText(highlight(e.name));
            h.badge.setText(e.tag);
            h.badge.setVisibility(View.VISIBLE);

            if (row.type == T_MISSING) {
                h.value.setText(valueLine(e));
                h.meta.setText(getString(R.string.rm_missing_meta, e.doc.file.getName(), kindName()));
            } else if (unusedScanned && !isUsed(e)) {
                h.value.setText(valueLine(e));
                h.meta.setText(R.string.rm_unused_meta);
            } else {
                h.value.setText(valueLine(e));
                if (unusedScanned) {
                    Integer uc = useCounts.get(keyOf(e));
                    if (uc == null) uc = useCounts.get(e.tag + "|" + e.name.replace('.', '_'));
                    h.meta.setText(getString(R.string.rm_meta_used, e.doc.file.getName(), e.tag,
                            uc == null ? 0 : uc.intValue()));
                } else {
                    h.meta.setText(getString(R.string.rm_meta, e.doc.file.getName(), e.tag));
                }
            }
            if (h.value.getText().length() == 0) {
                h.value.setText(R.string.rm_empty_value);
                h.value.setAlpha(0.6f);
            } else {
                h.value.setAlpha(1f);
            }

            Integer is = issueMap.get(e);
            if (row.type == T_ENTRY && is != null && is.intValue() != 0) {
                h.issue.setVisibility(View.VISIBLE);
                h.issue.setText(issueText(is.intValue(), e));
            } else {
                h.issue.setVisibility(View.GONE);
            }

            if ("color".equals(e.tag)) {
                GradientDrawable g = new GradientDrawable();
                g.setCornerRadius(dp(10));
                g.setColor(swatchColor(e.inner));
                h.swatch.setBackground(g);
                h.swatch.setVisibility(View.VISIBLE);
            } else {
                h.swatch.setVisibility(View.GONE);
            }

            h.inlineSwitch.setOnCheckedChangeListener(null);
            String boolText = e.inner == null ? "" : e.inner.trim();
            if ("bool".equals(e.tag) && row.type == T_ENTRY
                    && ("true".equals(boolText) || "false".equals(boolText))) {
                h.inlineSwitch.setVisibility(View.VISIBLE);
                h.inlineSwitch.setChecked("true".equals(boolText));
                h.inlineSwitch.setEnabled(actionMode == null);
                h.inlineSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                    @Override public void onCheckedChanged(CompoundButton b, boolean on) {
                        toggleBool(e, on);
                    }
                });
            } else {
                h.inlineSwitch.setVisibility(View.GONE);
            }

            boolean isSelected = selected.contains(e);
            h.card.setChecked(isSelected);
            h.card.setShapeAppearanceModel(isSelected ? cardShapeSelected : cardShape);
            h.card.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    if (actionMode != null) toggleSelection(e);
                    else showEditor(e, null);
                }
            });
            h.card.setOnLongClickListener(new View.OnLongClickListener() {
                @Override public boolean onLongClick(View v) {
                    if (actionMode == null) startSelection(e);
                    else toggleSelection(e);
                    return true;
                }
            });
            h.copy.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    String ref = "@" + ResTools.refType(e.tag) + "/" + e.name;
                    copyText(getString(R.string.rm_cd_copy_ref), ref);
                    Snackbar.make(root, getString(R.string.rm_copied_ref, ref), Snackbar.LENGTH_SHORT)
                            .setAnchorView(fab).show();
                }
            });
            h.copy.setOnLongClickListener(new View.OnLongClickListener() {
                @Override public boolean onLongClick(View v) {
                    String value = e.isContainer() ? valueLine(e) : e.decoded();
                    copyText(getString(R.string.rm_copy_value), value);
                    Snackbar.make(root, getString(R.string.rm_copied_value, e.name),
                            Snackbar.LENGTH_SHORT).setAnchorView(fab).show();
                    return true;
                }
            });
        }

        final class HeaderHolder extends RecyclerView.ViewHolder {
            final TextView title;

            HeaderHolder(View v) {
                super(v);
                title = v.findViewById(R.id.tv_header);
            }
        }

        final class EntryHolder extends RecyclerView.ViewHolder {
            final MaterialCardView card;
            final View swatch;
            final TextView name;
            final TextView badge;
            final TextView value;
            final TextView meta;
            final TextView issue;
            final MaterialButton copy;
            final MaterialSwitch inlineSwitch;

            EntryHolder(View v) {
                super(v);
                card = v.findViewById(R.id.card);
                swatch = v.findViewById(R.id.swatch);
                name = v.findViewById(R.id.tv_name);
                badge = v.findViewById(R.id.tv_badge);
                value = v.findViewById(R.id.tv_value);
                meta = v.findViewById(R.id.tv_meta);
                issue = v.findViewById(R.id.tv_issue);
                copy = v.findViewById(R.id.btn_copy);
                inlineSwitch = v.findViewById(R.id.sw_inline);
            }
        }
    }

    private int dp(int v) {
        return Math.round(getResources().getDisplayMetrics().density * v);
    }
}
