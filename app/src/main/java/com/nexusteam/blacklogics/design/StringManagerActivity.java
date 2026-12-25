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
import android.widget.ArrayAdapter;
import android.widget.ImageView;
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

import com.nexusteam.blacklogics.R;
import com.nexusteam.blacklogics.lib.language.LanguageManager;

import java.io.File;
import java.io.IOException;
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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * String Manager.
 *
 * Reads every {@code <string>} of every XML file inside
 *   /storage/emulated/0/.blacklogics/data/&lt;sc_id&gt;/files/resource/values[-xx]/
 * (strings.xml AND any other file name, e.g. myy_strings.xml) and lets the user
 * search, filter, create, edit, move, delete and bulk-edit them.
 *
 * Files are edited losslessly (see {@link StringsXmlDoc}): comments, string-arrays, plurals,
 * attributes and formatting are never touched. Every change is written to disk straight away
 * and can be undone from the snackbar.
 *
 * Intent extras:
 *   "sc_id"    project id
 *   "res_dir"  (optional) full path of the resource folder, overrides the default
 *
 * Theme: @style/Theme.AppCompatManager (shared M3 DayNight chrome)
 */
public class StringManagerActivity extends AppCompatActivity {

    private static final boolean USE_DYNAMIC_COLORS = true;
    private static final String BASE_PATH = "/storage/emulated/0/.blacklogics/data/";
    private static final String BASE_FOLDER = "values";
    private static final String DEFAULT_FILE = "strings.xml";

    private static final String F_ALL = "\u0001all";
    private static final String F_ISSUES = "\u0001issues";
    private static final String F_MISSING = "\u0001missing";

    private static final int SORT_FILE = 0;
    private static final int SORT_NAME = 1;
    private static final int SORT_NAME_DESC = 2;
    private static final int SORT_VALUE = 3;

    private static final int ISSUE_DUP = 1;
    private static final int ISSUE_EMPTY = 2;
    private static final int ISSUE_NAME = 4;
    private static final int ISSUE_ESCAPE = 8;
    private static final int ISSUE_FORMAT = 16;

    private static final int T_HEADER = 0;
    private static final int T_STRING = 1;
    private static final int T_MISSING = 2;

    private static final Pattern FILE_NAME = Pattern.compile("[A-Za-z0-9_.\\-]+");
    private static final Pattern LANG_CODE = Pattern.compile(
            "^[a-z]{2,3}(-r[A-Z]{2})?$|^b\\+[A-Za-z]{2,3}(\\+[A-Za-z0-9]+)*$");
    private static final Pattern LANG_CODE_LOOSE = Pattern.compile("^([a-z]{2,3})-([A-Z]{2})$");

    // ------------------------------------------------------------------ state

    private String scId;
    private File resRoot;
    private String folder = BASE_FOLDER;

    private final LinkedHashMap<String, StringsXmlDoc> docs = new LinkedHashMap<String, StringsXmlDoc>();
    private final LinkedHashMap<String, StringsXmlDoc> baseDocs = new LinkedHashMap<String, StringsXmlDoc>();
    private final Map<String, Integer> nameCounts = new HashMap<String, Integer>();
    private final Map<String, StringsXmlDoc.Entry> baseByName = new HashMap<String, StringsXmlDoc.Entry>();
    private final Map<StringsXmlDoc.Entry, Integer> issueMap = new HashMap<StringsXmlDoc.Entry, Integer>();
    private final List<StringsXmlDoc.Entry> missing = new ArrayList<StringsXmlDoc.Entry>();
    private int readErrors = 0;

    private String filter = F_ALL;
    private String query = "";
    private int sortMode = SORT_FILE;

    private final Set<StringsXmlDoc.Entry> selected = new HashSet<StringsXmlDoc.Entry>();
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

    private ListAdapter adapter;
    private int hlBg;
    private int hlFg;
    private Drawable swipeIcon;
    private GradientDrawable swipeBg;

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
        String custom = getIntent().getStringExtra("res_dir");
        resRoot = new File(custom != null ? custom : BASE_PATH + scId + "/files/resource/");

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat bars = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        bars.setAppearanceLightStatusBars(!night);
        bars.setAppearanceLightNavigationBars(!night);

        setContentView(R.layout.string_manager);

        root = findViewById(R.id.root);
        appBar = findViewById(R.id.app_bar);
        toolbar = findViewById(R.id.toolbar);
        recycler = findViewById(R.id.recycler);
        fab = findViewById(R.id.fab);
        chipGroup = findViewById(R.id.chip_group);
        chipLanguage = findViewById(R.id.chip_language);
        emptyState = findViewById(R.id.empty_state);
        emptyIcon = findViewById(R.id.empty_icon);
        emptyTitle = findViewById(R.id.empty_title);
        emptyMessage = findViewById(R.id.empty_message);

        hlBg = MaterialColors.getColor(this, com.google.android.material.R.attr.colorTertiaryContainer, 0xFFFFE08A);
        hlFg = MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnTertiaryContainer, 0xFF000000);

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
            @Override public void onClick(View v) { showEditDialog(null, null); }
        });
        chipLanguage.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { showFolderDialog(); }
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() { handleBack(); }
        });

        reload();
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
        getMenuInflater().inflate(R.menu.string_manager_menu, menu);
        searchItem = menu.findItem(R.id.action_search);
        searchView = (SearchView) searchItem.getActionView();
        searchView.setQueryHint(getString(R.string.sm_search_hint));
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
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_sort) { showSortDialog(); return true; }
        if (id == R.id.action_find_replace) { showReplaceDialog(); return true; }
        if (id == R.id.action_new_file) { showNewFileDialog(); return true; }
        if (id == R.id.action_import) { importFromClipboard(); return true; }
        if (id == R.id.action_copy_visible) { copyVisibleXml(); return true; }
        if (id == R.id.action_fill_missing) { fillMissing(); return true; }
        if (id == R.id.action_reload) {
            reload();
            Snackbar.make(root, R.string.sm_reloaded, Snackbar.LENGTH_SHORT).setAnchorView(fab).show();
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
        rebuildChips();
        applyFilter();
        invalidateOptionsMenu();
        if (readErrors > 0) {
            Snackbar.make(root, getString(R.string.sm_read_failed, readErrors), Snackbar.LENGTH_LONG)
                    .setAnchorView(fab).show();
        }
    }

    private void loadFolder(String name, Map<String, StringsXmlDoc> out) {
        File[] files = new File(resRoot, name).listFiles();
        if (files == null) return;
        List<File> list = new ArrayList<File>();
        for (File f : files) {
            if (f.isFile() && f.getName().toLowerCase(Locale.US).endsWith(".xml")) list.add(f);
        }
        Collections.sort(list, new Comparator<File>() {
            @Override public int compare(File a, File b) {
                boolean da = DEFAULT_FILE.equalsIgnoreCase(a.getName());
                boolean db = DEFAULT_FILE.equalsIgnoreCase(b.getName());
                if (da != db) return da ? -1 : 1;
                return a.getName().compareToIgnoreCase(b.getName());
            }
        });
        for (File f : list) {
            try {
                StringsXmlDoc d = StringsXmlDoc.load(f);
                if (!d.isResources()) continue;
                boolean looksLikeStrings = f.getName().toLowerCase(Locale.US).contains("string");
                if (d.entries.isEmpty() && !looksLikeStrings) continue;
                out.put(f.getName(), d);
            } catch (IOException ex) {
                readErrors++;
            }
        }
    }

    private void recomputeIndexes() {
        nameCounts.clear();
        baseByName.clear();
        issueMap.clear();
        missing.clear();
        for (StringsXmlDoc d : docs.values()) {
            for (StringsXmlDoc.Entry e : d.entries) {
                Integer c = nameCounts.get(e.name);
                nameCounts.put(e.name, c == null ? 1 : c + 1);
            }
        }
        for (StringsXmlDoc d : baseDocs.values()) {
            for (StringsXmlDoc.Entry e : d.entries) {
                if (!baseByName.containsKey(e.name)) baseByName.put(e.name, e);
            }
        }
        for (StringsXmlDoc d : docs.values()) {
            for (StringsXmlDoc.Entry e : d.entries) issueMap.put(e, Integer.valueOf(issuesOf(e)));
        }
        Set<String> seen = new HashSet<String>();
        for (StringsXmlDoc d : baseDocs.values()) {
            for (StringsXmlDoc.Entry e : d.entries) {
                if (!e.translatable) continue;
                if (nameCounts.containsKey(e.name)) continue;
                if (seen.add(e.name)) missing.add(e);
            }
        }
    }

    private int issuesOf(StringsXmlDoc.Entry e) {
        int f = 0;
        Integer c = nameCounts.get(e.name);
        if (c != null && c > 1) f |= ISSUE_DUP;
        if (e.raw.trim().length() == 0) f |= ISSUE_EMPTY;
        if (!StringsXmlDoc.isValidName(e.name)) f |= ISSUE_NAME;
        if (StringsXmlDoc.validate(e.raw) != StringsXmlDoc.OK) f |= ISSUE_ESCAPE;
        StringsXmlDoc.Entry b = baseByName.get(e.name);
        if (b != null && !StringsXmlDoc.argSignature(b.raw).equals(StringsXmlDoc.argSignature(e.raw))) {
            f |= ISSUE_FORMAT;
        }
        return f;
    }

    private String issueText(int f) {
        List<String> parts = new ArrayList<String>();
        if ((f & ISSUE_DUP) != 0) parts.add(getString(R.string.sm_issue_duplicate));
        if ((f & ISSUE_EMPTY) != 0) parts.add(getString(R.string.sm_issue_empty));
        if ((f & ISSUE_NAME) != 0) parts.add(getString(R.string.sm_issue_name));
        if ((f & ISSUE_ESCAPE) != 0) parts.add(getString(R.string.sm_issue_escape));
        if ((f & ISSUE_FORMAT) != 0) parts.add(getString(R.string.sm_issue_format));
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (sb.length() > 0) sb.append(" \u00B7 ");
            sb.append(p);
        }
        return sb.toString();
    }

    private int totalStrings() {
        int n = 0;
        for (StringsXmlDoc d : docs.values()) n += d.entries.size();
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
        if (F_MISSING.equals(f)) return !missing.isEmpty();
        return docs.containsKey(f);
    }

    // ------------------------------------------------------------------ chips

    private void rebuildChips() {
        chipGroup.removeAllViews();
        addChip(F_ALL, getString(R.string.sm_chip_all, totalStrings()), null);
        int ic = issueCount();
        if (ic > 0) addChip(F_ISSUES, getString(R.string.sm_chip_issues, ic), null);
        if (!missing.isEmpty()) addChip(F_MISSING, getString(R.string.sm_chip_missing, missing.size()), null);
        for (Map.Entry<String, StringsXmlDoc> e : docs.entrySet()) {
            addChip(e.getKey(), getString(R.string.sm_chip_file, e.getKey(), e.getValue().entries.size()),
                    e.getValue());
        }
    }

    private void addChip(final String key, String label, final StringsXmlDoc fileDoc) {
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
        final StringsXmlDoc.Entry entry;
        final int issues;

        Row(int type, String title, StringsXmlDoc.Entry entry, int issues) {
            this.type = type;
            this.title = title;
            this.entry = entry;
            this.issues = issues;
        }
    }

    private boolean matches(StringsXmlDoc.Entry e, String q) {
        if (q.length() == 0) return true;
        return e.name.toLowerCase(Locale.getDefault()).contains(q)
                || e.decoded().toLowerCase(Locale.getDefault()).contains(q)
                || e.raw.toLowerCase(Locale.getDefault()).contains(q)
                || e.doc.file.getName().toLowerCase(Locale.getDefault()).contains(q);
    }

    private void applyFilter() {
        rows.clear();
        String q = query.trim().toLowerCase(Locale.getDefault());

        if (F_MISSING.equals(filter)) {
            List<StringsXmlDoc.Entry> list = new ArrayList<StringsXmlDoc.Entry>();
            for (StringsXmlDoc.Entry e : missing) if (matches(e, q)) list.add(e);
            sortEntries(list);
            for (StringsXmlDoc.Entry e : list) rows.add(new Row(T_MISSING, null, e, 0));
        } else {
            boolean fileFilter = !F_ALL.equals(filter) && !F_ISSUES.equals(filter);
            List<List<StringsXmlDoc.Entry>> groups = new ArrayList<List<StringsXmlDoc.Entry>>();
            List<StringsXmlDoc> groupDocs = new ArrayList<StringsXmlDoc>();
            for (StringsXmlDoc d : docs.values()) {
                if (fileFilter && !d.file.getName().equals(filter)) continue;
                List<StringsXmlDoc.Entry> part = new ArrayList<StringsXmlDoc.Entry>();
                for (StringsXmlDoc.Entry e : d.entries) {
                    Integer is = issueMap.get(e);
                    if (F_ISSUES.equals(filter) && (is == null || is == 0)) continue;
                    if (!matches(e, q)) continue;
                    part.add(e);
                }
                if (part.isEmpty()) continue;
                groups.add(part);
                groupDocs.add(d);
            }
            boolean grouped = sortMode == SORT_FILE && !fileFilter && groups.size() > 1;
            if (grouped) {
                for (int i = 0; i < groups.size(); i++) {
                    rows.add(new Row(T_HEADER, getString(R.string.sm_file_header,
                            groupDocs.get(i).file.getName(), groups.get(i).size()), null, 0));
                    for (StringsXmlDoc.Entry e : groups.get(i)) rows.add(stringRow(e));
                }
            } else {
                List<StringsXmlDoc.Entry> flat = new ArrayList<StringsXmlDoc.Entry>();
                for (List<StringsXmlDoc.Entry> g : groups) flat.addAll(g);
                sortEntries(flat);
                for (StringsXmlDoc.Entry e : flat) rows.add(stringRow(e));
            }
        }
        adapter.notifyDataSetChanged();
        updateSubtitle();
        updateEmpty();
    }

    private Row stringRow(StringsXmlDoc.Entry e) {
        Integer is = issueMap.get(e);
        return new Row(T_STRING, null, e, is == null ? 0 : is);
    }

    private void sortEntries(List<StringsXmlDoc.Entry> list) {
        if (sortMode == SORT_FILE) return;
        final int mode = sortMode;
        Collections.sort(list, new Comparator<StringsXmlDoc.Entry>() {
            @Override public int compare(StringsXmlDoc.Entry a, StringsXmlDoc.Entry b) {
                if (mode == SORT_NAME) return a.name.compareToIgnoreCase(b.name);
                if (mode == SORT_NAME_DESC) return b.name.compareToIgnoreCase(a.name);
                return a.decoded().compareToIgnoreCase(b.decoded());
            }
        });
    }

    private void updateSubtitle() {
        if (getSupportActionBar() == null) return;
        getSupportActionBar().setSubtitle(BASE_FOLDER.equals(folder) || missing.isEmpty()
                ? getString(R.string.sm_subtitle, totalStrings(), docs.size())
                : getString(R.string.sm_subtitle_missing, totalStrings(), docs.size(), missing.size()));
    }

    private void updateEmpty() {
        boolean empty = rows.isEmpty();
        emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        if (!empty) return;
        if (query.trim().length() > 0) {
            emptyIcon.setImageResource(R.drawable.ic_sm_search);
            emptyTitle.setText(R.string.sm_empty_search_title);
            emptyMessage.setText(getString(R.string.sm_empty_search_msg, query.trim()));
        } else if (F_MISSING.equals(filter) || F_ISSUES.equals(filter)) {
            emptyIcon.setImageResource(R.drawable.ic_sm_file);
            emptyTitle.setText(R.string.sm_empty_clean_title);
            emptyMessage.setText(R.string.sm_empty_clean_msg);
        } else if (!new File(resRoot, folder).isDirectory()) {
            emptyIcon.setImageResource(R.drawable.ic_sm_file);
            emptyTitle.setText(R.string.sm_empty_nofolder_title);
            emptyMessage.setText(getString(R.string.sm_empty_nofolder_msg, folder));
        } else {
            emptyIcon.setImageResource(R.drawable.ic_sm_file);
            emptyTitle.setText(R.string.sm_empty_title);
            emptyMessage.setText(R.string.sm_empty_msg);
        }
    }

    // ------------------------------------------------------------------ mutation core

    /**
     * Runs {@code op} on the given docs, writes them to disk, reloads and offers Undo.
     * Undo restores the exact previous file text (or deletes a file that did not exist before).
     */
    private void mutate(String message, List<StringsXmlDoc> touched, Runnable op) {
        final Map<File, String> before = new LinkedHashMap<File, String>();
        for (StringsXmlDoc d : touched) {
            before.put(d.file, d.file.exists() ? d.text : null);
        }
        try {
            op.run();
            for (StringsXmlDoc d : touched) d.save();
        } catch (IOException ex) {
            restore(before);
            reload();
            Toast.makeText(this, getString(R.string.sm_save_failed, ex.getMessage()), Toast.LENGTH_LONG).show();
            return;
        }
        reload();
        Snackbar.make(root, message, Snackbar.LENGTH_LONG)
                .setAnchorView(fab)
                .setAction(R.string.sm_undo, new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        restore(before);
                        reload();
                    }
                })
                .show();
    }

    private void restore(Map<File, String> before) {
        for (Map.Entry<File, String> e : before.entrySet()) {
            try {
                if (e.getValue() == null) {
                    if (e.getKey().exists()) e.getKey().delete();
                } else {
                    StringsXmlDoc.write(e.getKey(), e.getValue());
                }
            } catch (IOException ex) {
                Toast.makeText(this, getString(R.string.sm_save_failed, ex.getMessage()), Toast.LENGTH_LONG).show();
            }
        }
    }

    private StringsXmlDoc docFor(String fileName) {
        StringsXmlDoc d = docs.get(fileName);
        if (d == null) d = StringsXmlDoc.blank(new File(new File(resRoot, folder), fileName));
        return d;
    }

    private String defaultTargetFile() {
        if (!F_ALL.equals(filter) && !F_ISSUES.equals(filter) && !F_MISSING.equals(filter)
                && docs.containsKey(filter)) {
            return filter;
        }
        if (docs.containsKey(DEFAULT_FILE) || docs.isEmpty()) return DEFAULT_FILE;
        return docs.keySet().iterator().next();
    }

    private static String normalizeFileName(String s) {
        String n = s.trim();
        if (!n.toLowerCase(Locale.US).endsWith(".xml")) n = n + ".xml";
        return n;
    }

    // ------------------------------------------------------------------ edit / create dialog

    /**
     * @param existing  entry to edit, or null to create
     * @param baseHint  default-language entry when translating a missing string (name locked)
     */
    private void showEditDialog(final StringsXmlDoc.Entry existing, final StringsXmlDoc.Entry baseHint) {
        final boolean isEdit = existing != null;
        final boolean isTranslate = !isEdit && baseHint != null;

        View body = LayoutInflater.from(this).inflate(R.layout.string_manager_dialog_edit, null);
        final TextInputLayout tilName = body.findViewById(R.id.til_name);
        final TextInputLayout tilValue = body.findViewById(R.id.til_value);
        final TextInputLayout tilFile = body.findViewById(R.id.til_file);
        final TextInputEditText etName = body.findViewById(R.id.et_name);
        final TextInputEditText etValue = body.findViewById(R.id.et_value);
        final MaterialAutoCompleteTextView autoFile = body.findViewById(R.id.auto_file);
        final MaterialSwitch swTr = body.findViewById(R.id.sw_translatable);
        final TextView preview = body.findViewById(R.id.preview);
        final ChipGroup quick = body.findViewById(R.id.quick);
        final View baseCard = body.findViewById(R.id.base_card);
        final TextView baseText = body.findViewById(R.id.base_text);
        final MaterialButton btnBase = body.findViewById(R.id.btn_copy_base);

        // target file options
        List<String> fileNames = new ArrayList<String>(docs.keySet());
        if (!fileNames.contains(DEFAULT_FILE)) fileNames.add(0, DEFAULT_FILE);
        String target;
        if (isEdit) target = existing.doc.file.getName();
        else if (isTranslate) target = baseHint.doc.file.getName();
        else target = defaultTargetFile();
        if (!fileNames.contains(target)) fileNames.add(target);
        autoFile.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, fileNames));
        autoFile.setText(target, false);

        if (isEdit) {
            etName.setText(existing.name);
            etValue.setText(existing.raw);
            swTr.setChecked(existing.translatable);
        } else if (isTranslate) {
            etName.setText(baseHint.name);
            etName.setEnabled(false);
            swTr.setChecked(true);
            baseCard.setVisibility(View.VISIBLE);
            baseText.setText(baseHint.decoded());
            btnBase.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    etValue.setText(baseHint.raw);
                    etValue.setSelection(etValue.getText().length());
                }
            });
        }

        // live validation + preview
        etValue.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) {
                String raw = s == null ? "" : s.toString();
                int err = StringsXmlDoc.validate(raw);
                tilValue.setError(err == StringsXmlDoc.OK ? null : errorText(err));
                String dec = StringsXmlDoc.decode(raw);
                preview.setText(dec.length() == 0 ? "\u2014" : dec);
            }
        });
        etName.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) { tilName.setError(null); }
        });
        String initialRaw = etValue.getText() == null ? "" : etValue.getText().toString();
        String dec0 = StringsXmlDoc.decode(initialRaw);
        preview.setText(dec0.length() == 0 ? "\u2014" : dec0);

        // quick-insert chips
        addQuickChip(quick, getString(R.string.sm_quick_fix), null, etValue);
        addQuickChip(quick, "\u2019", "\u2019", etValue);
        addQuickChip(quick, "\\n", "\\n", etValue);
        addQuickChip(quick, "%s", "%s", etValue);
        addQuickChip(quick, "%d", "%d", etValue);
        addQuickChip(quick, "%1$s", "%1$s", etValue);
        addQuickChip(quick, "%1$d", "%1$d", etValue);
        addQuickChip(quick, "<b></b>", "<b></b>", etValue);
        addQuickChip(quick, "&amp;", "&amp;", etValue);

        int title = isEdit ? R.string.sm_edit_string : (isTranslate ? R.string.sm_translate_string : R.string.sm_new_string);
        MaterialAlertDialogBuilder b = new MaterialAlertDialogBuilder(this)
                .setTitle(title)
                .setView(body)
                .setNegativeButton(R.string.sm_cancel, null)
                .setPositiveButton(R.string.sm_save, null);
        if (isEdit) b.setNeutralButton(R.string.sm_delete, null);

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
                boolean tr = swTr.isChecked();
                String fileName = autoFile.getText() == null ? "" : autoFile.getText().toString().trim();
                if (fileName.length() == 0) fileName = DEFAULT_FILE;
                fileName = normalizeFileName(fileName);

                if (name.length() == 0) { tilName.setError(getString(R.string.sm_err_name_empty)); return; }
                if (!StringsXmlDoc.isValidName(name)) { tilName.setError(getString(R.string.sm_err_name_invalid)); return; }
                String owner = findNameOwner(name, existing);
                if (owner != null) {
                    tilName.setError(getString(R.string.sm_err_name_exists, name, owner));
                    return;
                }
                int err = StringsXmlDoc.validate(value);
                if (err != StringsXmlDoc.OK) { tilValue.setError(errorText(err)); return; }
                if (!FILE_NAME.matcher(fileName).matches()) { tilFile.setError(getString(R.string.sm_err_file_name)); return; }

                dialog.dismiss();
                commitEdit(existing, name, value, tr, fileName);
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

    private void addQuickChip(ChipGroup group, String label, final String insert,
                              final TextInputEditText target) {
        Chip c = (Chip) getLayoutInflater().inflate(R.layout.appcompat_manager_chip_assist, group, false);
        c.setText(label);
        if (insert == null) {
            c.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    String raw = target.getText() == null ? "" : target.getText().toString();
                    String fixed = StringsXmlDoc.autoFix(raw);
                    if (!fixed.equals(raw)) {
                        target.setText(fixed);
                        target.setSelection(fixed.length());
                    }
                }
            });
        } else {
            c.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    Editable ed = target.getText();
                    if (ed == null) return;
                    int s = Math.max(target.getSelectionStart(), 0);
                    int e = Math.max(target.getSelectionEnd(), 0);
                    int lo = Math.min(s, e);
                    int hi = Math.max(s, e);
                    ed.replace(lo, hi, insert);
                    int caret = lo + insert.length();
                    // for "<b></b>" place the caret between the tags; for others keep it at the end
                    if (insert.startsWith("<b>")) caret = lo + 3;
                    target.setSelection(Math.min(caret, ed.length()));
                }
            });
        }
        group.addView(c);
    }

    private String errorText(int err) {
        switch (err) {
            case StringsXmlDoc.ERR_APOSTROPHE: return getString(R.string.sm_err_apostrophe);
            case StringsXmlDoc.ERR_AMPERSAND: return getString(R.string.sm_err_ampersand);
            case StringsXmlDoc.ERR_MARKUP: return getString(R.string.sm_err_markup);
            default: return null;
        }
    }

    /** Returns the file name that already owns {@code name}, ignoring the entry being edited. */
    private String findNameOwner(String name, StringsXmlDoc.Entry ignore) {
        for (StringsXmlDoc d : docs.values()) {
            for (StringsXmlDoc.Entry e : d.entries) {
                if (e != ignore && e.name.equals(name)) return d.file.getName();
            }
        }
        return null;
    }

    private void commitEdit(final StringsXmlDoc.Entry existing, final String name, final String value,
                            final boolean tr, String fileName) {
        final StringsXmlDoc target = docFor(fileName);
        List<StringsXmlDoc> touched = new ArrayList<StringsXmlDoc>();
        if (existing == null) {
            touched.add(target);
            mutate(getString(R.string.sm_created, name), touched, new Runnable() {
                @Override public void run() {
                    target.append(Collections.singletonList(new StringsXmlDoc.NewItem(name, value, tr)));
                }
            });
            return;
        }
        final StringsXmlDoc src = existing.doc;
        if (src == target) {
            touched.add(src);
            mutate(getString(R.string.sm_saved, name), touched, new Runnable() {
                @Override public void run() {
                    src.apply(Collections.singletonList(new StringsXmlDoc.Change(existing, name, value, tr)));
                }
            });
        } else {
            touched.add(src);
            touched.add(target);
            mutate(getString(R.string.sm_moved, name, target.file.getName()), touched, new Runnable() {
                @Override public void run() {
                    StringsXmlDoc.NewItem item = StringsXmlDoc.NewItem.from(existing, name, value, tr);
                    src.remove(Collections.singletonList(existing));
                    target.append(Collections.singletonList(item));
                }
            });
        }
    }

    // ------------------------------------------------------------------ delete / move

    private void deleteEntries(Collection<StringsXmlDoc.Entry> entries) {
        if (entries.isEmpty()) return;
        final Map<StringsXmlDoc, List<StringsXmlDoc.Entry>> byDoc =
                new LinkedHashMap<StringsXmlDoc, List<StringsXmlDoc.Entry>>();
        for (StringsXmlDoc.Entry e : entries) {
            List<StringsXmlDoc.Entry> l = byDoc.get(e.doc);
            if (l == null) {
                l = new ArrayList<StringsXmlDoc.Entry>();
                byDoc.put(e.doc, l);
            }
            l.add(e);
        }
        String msg = entries.size() == 1
                ? getString(R.string.sm_deleted_one, entries.iterator().next().name)
                : getString(R.string.sm_deleted_n, entries.size());
        mutate(msg, new ArrayList<StringsXmlDoc>(byDoc.keySet()), new Runnable() {
            @Override public void run() {
                for (Map.Entry<StringsXmlDoc, List<StringsXmlDoc.Entry>> m : byDoc.entrySet()) {
                    m.getKey().remove(m.getValue());
                }
            }
        });
    }

    private void showMoveDialog() {
        if (selected.isEmpty()) return;
        final List<StringsXmlDoc.Entry> picked = new ArrayList<StringsXmlDoc.Entry>(selected);
        final List<String> names = new ArrayList<String>(docs.keySet());
        if (!names.contains(DEFAULT_FILE)) names.add(0, DEFAULT_FILE);
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.sm_move_to_file)
                .setItems(names.toArray(new String[names.size()]), new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int which) {
                        moveEntries(picked, names.get(which));
                    }
                })
                .setNegativeButton(R.string.sm_cancel, null)
                .show();
    }

    private void moveEntries(List<StringsXmlDoc.Entry> picked, String fileName) {
        final StringsXmlDoc target = docFor(fileName);
        final Map<StringsXmlDoc, List<StringsXmlDoc.Entry>> byDoc =
                new LinkedHashMap<StringsXmlDoc, List<StringsXmlDoc.Entry>>();
        final List<StringsXmlDoc.NewItem> items = new ArrayList<StringsXmlDoc.NewItem>();
        for (StringsXmlDoc.Entry e : picked) {
            if (e.doc == target) continue;
            List<StringsXmlDoc.Entry> l = byDoc.get(e.doc);
            if (l == null) {
                l = new ArrayList<StringsXmlDoc.Entry>();
                byDoc.put(e.doc, l);
            }
            l.add(e);
            items.add(StringsXmlDoc.NewItem.from(e));
        }
        if (items.isEmpty()) return;
        List<StringsXmlDoc> touched = new ArrayList<StringsXmlDoc>(byDoc.keySet());
        touched.add(target);
        mutate(getString(R.string.sm_moved_n, items.size(), fileName), touched, new Runnable() {
            @Override public void run() {
                for (Map.Entry<StringsXmlDoc, List<StringsXmlDoc.Entry>> m : byDoc.entrySet()) {
                    m.getKey().remove(m.getValue());
                }
                target.append(items);
            }
        });
    }

    // ------------------------------------------------------------------ files

    private void showNewFileDialog() {
        final View body = LayoutInflater.from(this).inflate(R.layout.appcompat_manager_dialog_input, null);
        final TextInputLayout til = body.findViewById(R.id.til);
        final TextInputEditText et = body.findViewById(R.id.et);
        til.setHint(R.string.sm_hint_file_name);
        til.setHelperText(getString(R.string.sm_helper_file_name));
        final AlertDialog d = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.sm_new_file)
                .setView(body)
                .setNegativeButton(R.string.sm_cancel, null)
                .setPositiveButton(R.string.sm_create, null)
                .create();
        d.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        d.show();
        et.requestFocus();
        d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String n = et.getText() == null ? "" : et.getText().toString().trim();
                if (n.length() == 0 || !FILE_NAME.matcher(normalizeFileName(n)).matches()) {
                    til.setError(getString(R.string.sm_err_file_name));
                    return;
                }
                n = normalizeFileName(n);
                if (docs.containsKey(n) || new File(new File(resRoot, folder), n).exists()) {
                    til.setError(getString(R.string.sm_err_file_exists));
                    return;
                }
                d.dismiss();
                StringsXmlDoc doc = StringsXmlDoc.blank(new File(new File(resRoot, folder), n));
                try {
                    doc.save();
                } catch (IOException ex) {
                    Toast.makeText(StringManagerActivity.this,
                            getString(R.string.sm_save_failed, ex.getMessage()), Toast.LENGTH_LONG).show();
                    return;
                }
                filter = n;
                reload();
                Snackbar.make(root, getString(R.string.sm_file_created, n), Snackbar.LENGTH_SHORT)
                        .setAnchorView(fab).show();
            }
        });
    }

    private void showFileActions(final StringsXmlDoc doc) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(doc.file.getName())
                .setItems(new String[]{getString(R.string.sm_rename_file), getString(R.string.sm_delete_file)},
                        new DialogInterface.OnClickListener() {
                            @Override public void onClick(DialogInterface d, int which) {
                                if (which == 0) showRenameFileDialog(doc);
                                else confirmDeleteFile(doc);
                            }
                        })
                .show();
    }

    private void showRenameFileDialog(final StringsXmlDoc doc) {
        final View body = LayoutInflater.from(this).inflate(R.layout.appcompat_manager_dialog_input, null);
        final TextInputLayout til = body.findViewById(R.id.til);
        final TextInputEditText et = body.findViewById(R.id.et);
        til.setHint(R.string.sm_hint_file_name);
        et.setText(doc.file.getName());
        final AlertDialog d = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.sm_rename_file)
                .setView(body)
                .setNegativeButton(R.string.sm_cancel, null)
                .setPositiveButton(R.string.sm_rename, null)
                .create();
        d.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        d.show();
        et.requestFocus();
        et.selectAll();
        d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String n = et.getText() == null ? "" : et.getText().toString().trim();
                if (n.length() == 0 || !FILE_NAME.matcher(normalizeFileName(n)).matches()) {
                    til.setError(getString(R.string.sm_err_file_name));
                    return;
                }
                n = normalizeFileName(n);
                if (n.equals(doc.file.getName())) { d.dismiss(); return; }
                File dest = new File(doc.file.getParentFile(), n);
                if (dest.exists()) { til.setError(getString(R.string.sm_err_file_exists)); return; }
                d.dismiss();
                if (doc.file.renameTo(dest)) {
                    filter = n;
                    reload();
                } else {
                    Toast.makeText(StringManagerActivity.this,
                            getString(R.string.sm_save_failed, dest.getName()), Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    private void confirmDeleteFile(final StringsXmlDoc doc) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(getString(R.string.sm_delete_file_title, doc.file.getName()))
                .setMessage(getString(R.string.sm_delete_file_msg, doc.entries.size()))
                .setNegativeButton(R.string.sm_cancel, null)
                .setPositiveButton(R.string.sm_delete, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        final Map<File, String> before = new LinkedHashMap<File, String>();
                        before.put(doc.file, doc.text);
                        if (!doc.file.delete()) {
                            Toast.makeText(StringManagerActivity.this,
                                    getString(R.string.sm_save_failed, doc.file.getName()),
                                    Toast.LENGTH_LONG).show();
                            return;
                        }
                        filter = F_ALL;
                        reload();
                        Snackbar.make(root, getString(R.string.sm_file_deleted, doc.file.getName()),
                                Snackbar.LENGTH_LONG)
                                .setAnchorView(fab)
                                .setAction(R.string.sm_undo, new View.OnClickListener() {
                                    @Override public void onClick(View v) {
                                        restore(before);
                                        reload();
                                    }
                                }).show();
                    }
                })
                .show();
    }

    // ------------------------------------------------------------------ language folders

    private void showFolderDialog() {
        final List<String> names = new ArrayList<String>();
        File[] dirs = resRoot.listFiles();
        if (dirs != null) {
            for (File f : dirs) {
                String n = f.getName();
                if (f.isDirectory() && (n.equals(BASE_FOLDER) || n.startsWith("values-"))) names.add(n);
            }
        }
        if (!names.contains(BASE_FOLDER)) names.add(BASE_FOLDER);
        Collections.sort(names, new Comparator<String>() {
            @Override public int compare(String a, String b) {
                if (a.equals(BASE_FOLDER)) return -1;
                if (b.equals(BASE_FOLDER)) return 1;
                return a.compareToIgnoreCase(b);
            }
        });
        final String[] labels = new String[names.size() + 1];
        int checked = 0;
        for (int i = 0; i < names.size(); i++) {
            labels[i] = getString(R.string.sm_folder_item, folderLabel(names.get(i)), names.get(i),
                    countStrings(new File(resRoot, names.get(i))));
            if (names.get(i).equals(folder)) checked = i;
        }
        labels[names.size()] = getString(R.string.sm_new_language);
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.sm_language)
                .setSingleChoiceItems(labels, checked, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int which) {
                        d.dismiss();
                        if (which == names.size()) {
                            showNewLanguageDialog();
                        } else if (!names.get(which).equals(folder)) {
                            folder = names.get(which);
                            filter = F_ALL;
                            reload();
                        }
                    }
                })
                .setNegativeButton(R.string.sm_cancel, null)
                .show();
    }

    private int countStrings(File dir) {
        int n = 0;
        File[] files = dir.listFiles();
        if (files == null) return 0;
        for (File f : files) {
            if (!f.isFile() || !f.getName().toLowerCase(Locale.US).endsWith(".xml")) continue;
            try {
                n += StringsXmlDoc.load(f).entries.size();
            } catch (IOException ignored) {
            }
        }
        return n;
    }

    private void showNewLanguageDialog() {
        final View body = LayoutInflater.from(this).inflate(R.layout.appcompat_manager_dialog_input, null);
        final TextInputLayout til = body.findViewById(R.id.til);
        final TextInputEditText et = body.findViewById(R.id.et);
        til.setHint(R.string.sm_hint_lang_code);
        til.setHelperText(getString(R.string.sm_helper_lang_code));
        final AlertDialog d = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.sm_new_language)
                .setView(body)
                .setNegativeButton(R.string.sm_cancel, null)
                .setPositiveButton(R.string.sm_create, null)
                .create();
        d.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        d.show();
        et.requestFocus();
        d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String code = et.getText() == null ? "" : et.getText().toString().trim();
                Matcher loose = LANG_CODE_LOOSE.matcher(code);
                if (loose.matches()) code = loose.group(1) + "-r" + loose.group(2);
                if (code.startsWith("values-")) code = code.substring(7);
                if (!LANG_CODE.matcher(code).matches()) {
                    til.setError(getString(R.string.sm_err_lang_code));
                    return;
                }
                File dir = new File(resRoot, "values-" + code);
                if (dir.exists()) { til.setError(getString(R.string.sm_err_lang_exists)); return; }
                d.dismiss();
                try {
                    StringsXmlDoc.blank(new File(dir, DEFAULT_FILE)).save();
                } catch (IOException ex) {
                    Toast.makeText(StringManagerActivity.this,
                            getString(R.string.sm_save_failed, ex.getMessage()), Toast.LENGTH_LONG).show();
                    return;
                }
                folder = "values-" + code;
                filter = F_ALL;
                reload();
            }
        });
    }

    /** "values-hi-rIN" -> "Hindi (IN)"; "values" -> "Default". */
    private String folderLabel(String name) {
        if (BASE_FOLDER.equals(name)) return getString(R.string.sm_default_language);
        String q = name.startsWith("values-") ? name.substring(7) : name;
        try {
            if (q.startsWith("b+")) {
                String[] p = q.substring(2).split("\\+");
                Locale l = p.length > 1 ? new Locale(p[0], p[1].length() == 2 ? p[1] : "") : new Locale(p[0]);
                String dn = l.getDisplayName();
                if (dn != null && dn.length() > 0) return dn;
            } else {
                String[] p = q.split("-");
                if (p[0].matches("[a-z]{2,3}")) {
                    String region = (p.length > 1 && p[1].matches("r[A-Z]{2}")) ? p[1].substring(1) : "";
                    String dn = new Locale(p[0], region).getDisplayName();
                    if (dn != null && dn.length() > 0) return dn;
                }
            }
        } catch (Throwable ignored) {
        }
        return name;
    }

    // ------------------------------------------------------------------ sort

    private void showSortDialog() {
        String[] items = {
                getString(R.string.sm_sort_file), getString(R.string.sm_sort_name),
                getString(R.string.sm_sort_name_desc), getString(R.string.sm_sort_value)
        };
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.sm_sort)
                .setSingleChoiceItems(items, sortMode, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int which) {
                        d.dismiss();
                        sortMode = which;
                        applyFilter();
                    }
                })
                .show();
    }

    // ------------------------------------------------------------------ clipboard: copy / import

    private void copyText(String label, String text) {
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) cm.setPrimaryClip(ClipData.newPlainText(label, text));
    }

    private void copyVisibleXml() {
        List<StringsXmlDoc.Entry> list = new ArrayList<StringsXmlDoc.Entry>();
        for (Row r : rows) if (r.entry != null) list.add(r.entry);
        if (list.isEmpty()) return;
        copyText("strings", xmlOf(list));
        Snackbar.make(root, getString(R.string.sm_copied_n, list.size()), Snackbar.LENGTH_SHORT)
                .setAnchorView(fab).show();
    }

    private String xmlOf(Collection<StringsXmlDoc.Entry> list) {
        StringBuilder sb = new StringBuilder();
        for (StringsXmlDoc.Entry e : list) sb.append("    ").append(e.tag()).append('\n');
        return sb.toString();
    }

    private void importFromClipboard() {
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        String text = "";
        if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip() != null
                && cm.getPrimaryClip().getItemCount() > 0) {
            CharSequence cs = cm.getPrimaryClip().getItemAt(0).coerceToText(this);
            if (cs != null) text = cs.toString();
        }
        StringsXmlDoc parsed = StringsXmlDoc.fromText(null, text);
        if (parsed.entries.isEmpty()) {
            Snackbar.make(root, R.string.sm_import_nothing, Snackbar.LENGTH_LONG).setAnchorView(fab).show();
            return;
        }
        final String targetFile = defaultTargetFile();
        final List<StringsXmlDoc.Change> overwrite = new ArrayList<StringsXmlDoc.Change>();
        final List<StringsXmlDoc.NewItem> fresh = new ArrayList<StringsXmlDoc.NewItem>();
        int fixed = 0;
        Set<String> seen = new HashSet<String>();
        for (StringsXmlDoc.Entry p : parsed.entries) {
            if (!StringsXmlDoc.isValidName(p.name) || !seen.add(p.name)) continue;
            String value = p.raw;
            if (StringsXmlDoc.validate(value) != StringsXmlDoc.OK) {
                value = StringsXmlDoc.autoFix(value);
                fixed++;
            }
            StringsXmlDoc.Entry cur = null;
            for (StringsXmlDoc d : docs.values()) {
                cur = d.find(p.name);
                if (cur != null) break;
            }
            if (cur != null) overwrite.add(new StringsXmlDoc.Change(cur, p.name, value, p.translatable));
            else fresh.add(new StringsXmlDoc.NewItem(p.name, value, p.translatable));
        }
        if (overwrite.isEmpty() && fresh.isEmpty()) {
            Snackbar.make(root, R.string.sm_import_nothing, Snackbar.LENGTH_LONG).setAnchorView(fab).show();
            return;
        }
        String msg = getString(R.string.sm_import_msg, fresh.size(), overwrite.size(), targetFile);
        if (fixed > 0) msg = msg + "\n" + getString(R.string.sm_import_fixed, fixed);
        MaterialAlertDialogBuilder b = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.sm_import_clipboard)
                .setMessage(msg)
                .setNegativeButton(R.string.sm_cancel, null)
                .setPositiveButton(R.string.sm_import_all, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        runImport(fresh, overwrite, targetFile);
                    }
                });
        if (!overwrite.isEmpty() && !fresh.isEmpty()) {
            b.setNeutralButton(R.string.sm_import_new_only, new DialogInterface.OnClickListener() {
                @Override public void onClick(DialogInterface d, int w) {
                    runImport(fresh, new ArrayList<StringsXmlDoc.Change>(), targetFile);
                }
            });
        }
        b.show();
    }

    private void runImport(final List<StringsXmlDoc.NewItem> fresh, List<StringsXmlDoc.Change> overwrite,
                           String targetFile) {
        final Map<StringsXmlDoc, List<StringsXmlDoc.Change>> byDoc =
                new LinkedHashMap<StringsXmlDoc, List<StringsXmlDoc.Change>>();
        for (StringsXmlDoc.Change c : overwrite) {
            List<StringsXmlDoc.Change> l = byDoc.get(c.entry.doc);
            if (l == null) {
                l = new ArrayList<StringsXmlDoc.Change>();
                byDoc.put(c.entry.doc, l);
            }
            l.add(c);
        }
        final StringsXmlDoc target = docFor(targetFile);
        List<StringsXmlDoc> touched = new ArrayList<StringsXmlDoc>(byDoc.keySet());
        if (!fresh.isEmpty() && !touched.contains(target)) touched.add(target);
        if (touched.isEmpty()) return;
        mutate(getString(R.string.sm_imported, fresh.size() + overwrite.size()), touched, new Runnable() {
            @Override public void run() {
                for (Map.Entry<StringsXmlDoc, List<StringsXmlDoc.Change>> m : byDoc.entrySet()) {
                    m.getKey().apply(m.getValue());
                }
                if (!fresh.isEmpty()) target.append(fresh);
            }
        });
    }

    // ------------------------------------------------------------------ missing translations

    private void fillMissing() {
        if (missing.isEmpty()) return;
        final Map<String, List<StringsXmlDoc.NewItem>> byFile = new LinkedHashMap<String, List<StringsXmlDoc.NewItem>>();
        for (StringsXmlDoc.Entry e : missing) {
            String f = e.doc.file.getName();
            List<StringsXmlDoc.NewItem> l = byFile.get(f);
            if (l == null) {
                l = new ArrayList<StringsXmlDoc.NewItem>();
                byFile.put(f, l);
            }
            l.add(StringsXmlDoc.NewItem.from(e));
        }
        final int count = missing.size();
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.sm_fill_missing)
                .setMessage(getString(R.string.sm_fill_missing_msg, count, folderLabel(folder)))
                .setNegativeButton(R.string.sm_cancel, null)
                .setPositiveButton(R.string.sm_fill, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        final Map<StringsXmlDoc, List<StringsXmlDoc.NewItem>> byDoc =
                                new LinkedHashMap<StringsXmlDoc, List<StringsXmlDoc.NewItem>>();
                        for (Map.Entry<String, List<StringsXmlDoc.NewItem>> m : byFile.entrySet()) {
                            byDoc.put(docFor(m.getKey()), m.getValue());
                        }
                        mutate(getString(R.string.sm_filled, count), new ArrayList<StringsXmlDoc>(byDoc.keySet()),
                                new Runnable() {
                                    @Override public void run() {
                                        for (Map.Entry<StringsXmlDoc, List<StringsXmlDoc.NewItem>> m : byDoc.entrySet()) {
                                            m.getKey().append(m.getValue());
                                        }
                                    }
                                });
                    }
                })
                .show();
    }

    // ------------------------------------------------------------------ find & replace

    private void showReplaceDialog() {
        View body = LayoutInflater.from(this).inflate(R.layout.string_manager_dialog_replace, null);
        final TextInputEditText etFind = body.findViewById(R.id.et_find);
        final TextInputEditText etRep = body.findViewById(R.id.et_replace);
        final MaterialCheckBox cbCase = body.findViewById(R.id.cb_case);
        final MaterialCheckBox cbVisible = body.findViewById(R.id.cb_visible);
        final TextView tvCount = body.findViewById(R.id.tv_count);
        cbVisible.setChecked(query.trim().length() > 0 || !F_ALL.equals(filter));

        final Runnable refresh = new Runnable() {
            @Override public void run() {
                String f = etFind.getText() == null ? "" : etFind.getText().toString();
                if (f.length() == 0) { tvCount.setText(""); return; }
                int[] c = countMatches(f, cbCase.isChecked(), cbVisible.isChecked());
                tvCount.setText(getString(R.string.sm_replace_count, c[0], c[1]));
            }
        };
        TextWatcher tw = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) { refresh.run(); }
        };
        etFind.addTextChangedListener(tw);
        View.OnClickListener cl = new View.OnClickListener() {
            @Override public void onClick(View v) { refresh.run(); }
        };
        cbCase.setOnClickListener(cl);
        cbVisible.setOnClickListener(cl);

        final AlertDialog d = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.sm_find_replace)
                .setView(body)
                .setNegativeButton(R.string.sm_cancel, null)
                .setPositiveButton(R.string.sm_replace_all, null)
                .create();
        d.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        d.show();
        etFind.requestFocus();
        d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String f = etFind.getText() == null ? "" : etFind.getText().toString();
                String r = etRep.getText() == null ? "" : etRep.getText().toString();
                if (f.length() == 0) return;
                d.dismiss();
                runReplace(f, r, cbCase.isChecked(), cbVisible.isChecked());
            }
        });
    }

    private List<StringsXmlDoc.Entry> replaceScope(boolean onlyVisible) {
        List<StringsXmlDoc.Entry> list = new ArrayList<StringsXmlDoc.Entry>();
        if (onlyVisible) {
            for (Row r : rows) if (r.type == T_STRING && r.entry != null) list.add(r.entry);
        } else {
            for (StringsXmlDoc d : docs.values()) list.addAll(d.entries);
        }
        return list;
    }

    /** @return {matches, stringsAffected} */
    private int[] countMatches(String find, boolean matchCase, boolean onlyVisible) {
        Pattern p = Pattern.compile(Pattern.quote(find), matchCase ? 0 : Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
        int total = 0;
        int strings = 0;
        for (StringsXmlDoc.Entry e : replaceScope(onlyVisible)) {
            Matcher m = p.matcher(e.raw);
            int c = 0;
            while (m.find()) c++;
            if (c > 0) {
                total += c;
                strings++;
            }
        }
        return new int[]{total, strings};
    }

    private void runReplace(String find, String rep, boolean matchCase, boolean onlyVisible) {
        Pattern p = Pattern.compile(Pattern.quote(find), matchCase ? 0 : Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
        final Map<StringsXmlDoc, List<StringsXmlDoc.Change>> byDoc =
                new LinkedHashMap<StringsXmlDoc, List<StringsXmlDoc.Change>>();
        int changed = 0;
        int skipped = 0;
        for (StringsXmlDoc.Entry e : replaceScope(onlyVisible)) {
            Matcher m = p.matcher(e.raw);
            if (!m.find()) continue;
            String nv = p.matcher(e.raw).replaceAll(Matcher.quoteReplacement(rep));
            if (nv.equals(e.raw)) continue;
            if (StringsXmlDoc.validate(e.raw) == StringsXmlDoc.OK && StringsXmlDoc.validate(nv) != StringsXmlDoc.OK) {
                skipped++;
                continue;
            }
            List<StringsXmlDoc.Change> l = byDoc.get(e.doc);
            if (l == null) {
                l = new ArrayList<StringsXmlDoc.Change>();
                byDoc.put(e.doc, l);
            }
            l.add(new StringsXmlDoc.Change(e, e.name, nv, e.translatable));
            changed++;
        }
        if (changed == 0) {
            Snackbar.make(root, skipped > 0 ? getString(R.string.sm_replace_none_skipped, skipped)
                    : getString(R.string.sm_replace_none), Snackbar.LENGTH_LONG).setAnchorView(fab).show();
            return;
        }
        String msg = skipped > 0 ? getString(R.string.sm_replaced_skipped, changed, skipped)
                : getString(R.string.sm_replaced, changed);
        mutate(msg, new ArrayList<StringsXmlDoc>(byDoc.keySet()), new Runnable() {
            @Override public void run() {
                for (Map.Entry<StringsXmlDoc, List<StringsXmlDoc.Change>> m : byDoc.entrySet()) {
                    m.getKey().apply(m.getValue());
                }
            }
        });
    }

    // ------------------------------------------------------------------ selection mode

    private final ActionMode.Callback actionCallback = new ActionMode.Callback() {
        @Override public boolean onCreateActionMode(ActionMode mode, Menu menu) {
            mode.getMenuInflater().inflate(R.menu.string_manager_action_menu, menu);
            return true;
        }

        @Override public boolean onPrepareActionMode(ActionMode mode, Menu menu) { return false; }

        @Override public boolean onActionItemClicked(ActionMode mode, MenuItem item) {
            int id = item.getItemId();
            if (id == R.id.action_delete) {
                List<StringsXmlDoc.Entry> picked = new ArrayList<StringsXmlDoc.Entry>(selected);
                mode.finish();
                deleteEntries(picked);
                return true;
            }
            if (id == R.id.action_select_all) {
                for (Row r : rows) if (r.type == T_STRING) selected.add(r.entry);
                updateSelectionTitle();
                adapter.notifyDataSetChanged();
                return true;
            }
            if (id == R.id.action_move) {
                showMoveDialog();
                return true;
            }
            if (id == R.id.action_copy_xml) {
                copyText("strings", xmlOf(orderedSelection()));
                Snackbar.make(root, getString(R.string.sm_copied_n, selected.size()), Snackbar.LENGTH_SHORT)
                        .setAnchorView(fab).show();
                mode.finish();
                return true;
            }
            if (id == R.id.action_copy_refs) {
                StringBuilder sb = new StringBuilder();
                for (StringsXmlDoc.Entry e : orderedSelection()) {
                    if (sb.length() > 0) sb.append('\n');
                    sb.append("@string/").append(e.name);
                }
                copyText("refs", sb.toString());
                Snackbar.make(root, getString(R.string.sm_copied_n, selected.size()), Snackbar.LENGTH_SHORT)
                        .setAnchorView(fab).show();
                mode.finish();
                return true;
            }
            return false;
        }

        @Override public void onDestroyActionMode(ActionMode mode) {
            actionMode = null;
            selected.clear();
            adapter.notifyDataSetChanged();
            fab.show();
        }
    };

    private List<StringsXmlDoc.Entry> orderedSelection() {
        List<StringsXmlDoc.Entry> out = new ArrayList<StringsXmlDoc.Entry>();
        for (Row r : rows) if (r.type == T_STRING && selected.contains(r.entry)) out.add(r.entry);
        return out;
    }

    private void startSelection(StringsXmlDoc.Entry e) {
        if (actionMode == null) {
            actionMode = startSupportActionMode(actionCallback);
            fab.hide();
        }
        toggleSelection(e);
    }

    private void toggleSelection(StringsXmlDoc.Entry e) {
        if (!selected.remove(e)) selected.add(e);
        if (selected.isEmpty()) {
            if (actionMode != null) actionMode.finish();
        } else {
            updateSelectionTitle();
        }
        adapter.notifyDataSetChanged();
    }

    private void updateSelectionTitle() {
        if (actionMode != null) actionMode.setTitle(getString(R.string.sm_selected, selected.size()));
    }

    // ------------------------------------------------------------------ swipe to delete

    private void setupSwipe() {
        swipeBg = new GradientDrawable();
        swipeBg.setCornerRadius(dp(16));
        swipeBg.setColor(MaterialColors.getColor(this, com.google.android.material.R.attr.colorErrorContainer, 0xFFF9DEDC));
        Drawable ic = ContextCompat.getDrawable(this, R.drawable.ic_appcompat_delete);
        if (ic != null) {
            swipeIcon = DrawableCompat.wrap(ic.mutate());
            DrawableCompat.setTint(swipeIcon,
                    MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnErrorContainer, 0xFF410E0B));
        }
        ItemTouchHelper helper = new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0,
                ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override public int getSwipeDirs(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh) {
                int pos = vh.getAdapterPosition();
                if (actionMode != null || pos < 0 || pos >= rows.size() || rows.get(pos).type != T_STRING) return 0;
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

    private final class ListAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

        @Override public int getItemViewType(int position) { return rows.get(position).type; }

        @Override public int getItemCount() { return rows.size(); }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            LayoutInflater inf = LayoutInflater.from(parent.getContext());
            if (viewType == T_HEADER) {
                return new HeaderHolder(inf.inflate(R.layout.material_manager_item_header, parent, false));
            }
            return new StringHolder(inf.inflate(R.layout.string_manager_item_string, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            final Row row = rows.get(position);
            if (holder instanceof HeaderHolder) {
                ((HeaderHolder) holder).title.setText(row.title);
                return;
            }
            final StringHolder h = (StringHolder) holder;
            final StringsXmlDoc.Entry e = row.entry;
            h.name.setText(highlight(e.name));

            String dec = e.decoded();
            if (dec.length() == 0) {
                h.value.setText(R.string.sm_empty_value);
                h.value.setAlpha(0.6f);
            } else {
                h.value.setText(highlight(dec));
                h.value.setAlpha(1f);
            }

            if (row.type == T_MISSING) {
                h.card.setChecked(false);
                h.card.setAlpha(0.75f);
                h.copy.setVisibility(View.GONE);
                h.meta.setText(getString(R.string.sm_missing_meta, e.doc.file.getName()));
                h.issue.setVisibility(View.GONE);
                h.itemView.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        if (actionMode == null) showEditDialog(null, e);
                    }
                });
                h.itemView.setOnLongClickListener(null);
                return;
            }

            h.card.setAlpha(1f);
            h.card.setChecked(selected.contains(e));
            h.copy.setVisibility(actionMode == null ? View.VISIBLE : View.GONE);

            StringBuilder meta = new StringBuilder(e.doc.file.getName());
            if (!e.translatable) meta.append(" \u00B7 ").append(getString(R.string.sm_meta_not_translatable));
            int args = StringsXmlDoc.argCount(e.raw);
            if (args > 0) meta.append(" \u00B7 ").append(getString(R.string.sm_meta_args, args));
            h.meta.setText(meta.toString());

            if (row.issues != 0) {
                h.issue.setVisibility(View.VISIBLE);
                h.issue.setText("\u26A0 " + issueText(row.issues));
            } else {
                h.issue.setVisibility(View.GONE);
            }

            h.itemView.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    if (actionMode != null) toggleSelection(e);
                    else showEditDialog(e, null);
                }
            });
            h.itemView.setOnLongClickListener(new View.OnLongClickListener() {
                @Override public boolean onLongClick(View v) {
                    startSelection(e);
                    return true;
                }
            });
            h.copy.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    copyText("string", "@string/" + e.name);
                    Snackbar.make(root, getString(R.string.sm_copied_ref, e.name), Snackbar.LENGTH_SHORT)
                            .setAnchorView(fab).show();
                }
            });
        }

        final class HeaderHolder extends RecyclerView.ViewHolder {
            final TextView title;
            HeaderHolder(View v) {
                super(v);
                title = v.findViewById(R.id.title);
            }
        }

        final class StringHolder extends RecyclerView.ViewHolder {
            final MaterialCardView card;
            final TextView name;
            final TextView value;
            final TextView meta;
            final TextView issue;
            final MaterialButton copy;
            StringHolder(View v) {
                super(v);
                card = v.findViewById(R.id.card);
                name = v.findViewById(R.id.tv_name);
                value = v.findViewById(R.id.tv_value);
                meta = v.findViewById(R.id.tv_meta);
                issue = v.findViewById(R.id.tv_issue);
                copy = v.findViewById(R.id.btn_copy);
            }
        }
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
