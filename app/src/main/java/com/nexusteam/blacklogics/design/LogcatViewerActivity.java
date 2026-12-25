package com.nexusteam.blacklogics.design;

import android.content.BroadcastReceiver;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.style.BackgroundColorSpan;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.content.ContextCompat;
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
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.color.DynamicColors;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import com.nexusteam.blacklogics.R;
import com.nexusteam.blacklogics.lib.language.LanguageManager;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Logcat viewer for the logs that a generated project app sends through BlackLogger.
 *
 * Receives broadcasts with extras:
 *   "log"          one logcat line (threadtime format) or any plain text
 *   "packageName"  package of the app that sent it
 *
 * Intent extras:
 *   "package_name" (optional) package of the project being tested. When given, only its
 *                  logs are shown by default ("Only this project" can be switched off).
 *
 * Theme: @style/Theme.AppCompatManager (Material 3 DayNight, NoActionBar).
 * Pure Java 7: no lambdas, no method references, no java.nio.file.
 */
public class LogcatViewerActivity extends AppCompatActivity {

    /** Set false to always use the static palette. */
    private static final boolean USE_DYNAMIC_COLORS = true;

    public static final String EXTRA_PROJECT_PACKAGE = "package_name";

    /** What BlackLogger sends today. */
    private static final String ACTION_LOGGER = "com.besome.blacklogics.ACTION_NEW_BLACKLOG";
    /** What BlackLogReceiver listens to. Both are accepted so the viewer works either way. */
    private static final String ACTION_RECEIVER = "com.nexusteam.blacklogics.ACTION_NEW_BLACKLOG";
    private static final String EXTRA_LOG = "log";
    private static final String EXTRA_PACKAGE = "packageName";

    /** Change this if your logs folder lives somewhere else. */
    private static final String EXPORT_DIR = "/storage/emulated/0/.blacklogics/logs/";

    private static final int MAX_LOGS = 5000;
    private static final int TRIM_BY = 500;
    private static final int FLUSH_DELAY_MS = 120;
    private static final int COLLAPSED_LINES = 3;
    private static final int SHARE_MAX_LINES = 2000;
    private static final int SHARE_MAX_CHARS = 200000;

    private static final int LEVEL_V = 0;
    private static final int LEVEL_D = 1;
    private static final int LEVEL_I = 2;
    private static final int LEVEL_W = 3;
    private static final int LEVEL_E = 4;
    private static final String LEVEL_CHARS = "VDIWE";

    // ------------------------------------------------------------------ model

    private static class LogEntry {
        int level = LEVEL_I;
        String time = "";
        String tag = "";
        String message = "";
        String pkg = "";
        String lower;          // lazily built, used for search
        boolean expanded;
    }

    /** Survives re-opening the screen while the app process is alive. Main thread only. */
    private static final List<LogEntry> BUFFER = new ArrayList<LogEntry>();
    private static final SimpleDateFormat NOW_FORMAT = new SimpleDateFormat("HH:mm:ss.SSS", Locale.US);

    // ------------------------------------------------------------------ state

    private final List<LogEntry> shown = new ArrayList<LogEntry>();
    private final List<LogEntry> pending = new ArrayList<LogEntry>();
    private final Handler handler = new Handler(Looper.getMainLooper());

    private String projectPackage;
    private int minLevel = LEVEL_V;
    private String query = "";
    private boolean onlyProject = true;
    private boolean paused;
    private boolean autoScroll = true;
    private boolean expandAll;
    private boolean showTime = true;
    private boolean flushScheduled;

    private int[] levelColors;
    private int highlightColor;

    private View root;
    private AppBarLayout appBar;
    private MaterialToolbar toolbar;
    private TextInputLayout searchLayout;
    private TextInputEditText searchEdit;
    private ChipGroup chipGroup;
    private RecyclerView recycler;
    private LinearLayoutManager layoutManager;
    private View emptyState;
    private TextView emptyTitle;
    private TextView emptyMessage;
    private FloatingActionButton fab;

    private LogAdapter adapter;

    private final Runnable flushRunnable = new Runnable() {
        @Override
        public void run() {
            flushScheduled = false;
            flushPending();
        }
    };

    private final BroadcastReceiver logReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String log = intent.getStringExtra(EXTRA_LOG);
            if (log == null || log.length() == 0) return;
            String pkg = intent.getStringExtra(EXTRA_PACKAGE);
            pending.add(parse(pkg == null ? "" : pkg, log));
            if (!flushScheduled) {
                flushScheduled = true;
                handler.postDelayed(flushRunnable, FLUSH_DELAY_MS);
            }
        }
    };

    // ------------------------------------------------------------------ lifecycle

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        if (USE_DYNAMIC_COLORS) com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
        super.onCreate(savedInstanceState);

        projectPackage = getIntent().getStringExtra(EXTRA_PROJECT_PACKAGE);
        if (projectPackage != null && projectPackage.length() == 0) projectPackage = null;
        onlyProject = projectPackage != null;

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat bars = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        bars.setAppearanceLightStatusBars(!night);
        bars.setAppearanceLightNavigationBars(!night);

        setContentView(R.layout.logcat_viewer);

        levelColors = new int[]{
                ContextCompat.getColor(this, R.color.lc_level_v),
                ContextCompat.getColor(this, R.color.lc_level_d),
                ContextCompat.getColor(this, R.color.lc_level_i),
                ContextCompat.getColor(this, R.color.lc_level_w),
                ContextCompat.getColor(this, R.color.lc_level_e)
        };
        highlightColor = MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorTertiaryContainer, 0x66FFEB3B);

        root = findViewById(R.id.root);
        appBar = findViewById(R.id.app_bar);
        toolbar = findViewById(R.id.toolbar);
        searchLayout = findViewById(R.id.search_layout);
        searchEdit = findViewById(R.id.search_edit);
        chipGroup = findViewById(R.id.chip_group);
        recycler = findViewById(R.id.recycler);
        emptyState = findViewById(R.id.empty_state);
        emptyTitle = findViewById(R.id.empty_title);
        emptyMessage = findViewById(R.id.empty_message);
        fab = findViewById(R.id.fab);

        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle(R.string.lc_title);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goBack();
            }
        });

        adapter = new LogAdapter();
        layoutManager = new LinearLayoutManager(this);
        recycler.setLayoutManager(layoutManager);
        recycler.setAdapter(adapter);
        recycler.setItemAnimator(null);
        recycler.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView rv, int dx, int dy) {
                if (!rv.canScrollVertically(1)) {
                    autoScroll = true;
                    fab.hide();
                } else if (dy < 0) {
                    autoScroll = false;
                    fab.show();
                }
            }
        });

        // edge-to-edge insets
        ViewCompat.setOnApplyWindowInsetsListener(root, new OnApplyWindowInsetsListener() {
            @NonNull
            @Override
            public WindowInsetsCompat onApplyWindowInsets(@NonNull View v, @NonNull WindowInsetsCompat insets) {
                Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                        | WindowInsetsCompat.Type.displayCutout());
                appBar.setPadding(sb.left, sb.top, sb.right, 0);
                recycler.setPadding(sb.left, dp(4), sb.right, dp(16) + sb.bottom);
                CoordinatorLayout.LayoutParams lp = (CoordinatorLayout.LayoutParams) fab.getLayoutParams();
                lp.bottomMargin = dp(16) + sb.bottom;
                lp.rightMargin = dp(16) + sb.right;
                lp.leftMargin = dp(16) + sb.left;
                fab.setLayoutParams(lp);
                return insets;
            }
        });

        // level chips (minimum level)
        View.OnClickListener chipClick = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int id = v.getId();
                if (id == R.id.chip_v) minLevel = LEVEL_V;
                else if (id == R.id.chip_d) minLevel = LEVEL_D;
                else if (id == R.id.chip_i) minLevel = LEVEL_I;
                else if (id == R.id.chip_w) minLevel = LEVEL_W;
                else if (id == R.id.chip_e) minLevel = LEVEL_E;
                applyFilter();
            }
        };
        int childCount = chipGroup.getChildCount();
        for (int i = 0; i < childCount; i++) {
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
                query = s.toString().trim().toLowerCase(Locale.ROOT);
                applyFilter();
            }
        });

        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                autoScroll = true;
                scrollToEnd();
                fab.hide();
            }
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                goBack();
            }
        });

        IntentFilter filter = new IntentFilter();
        filter.addAction(ACTION_LOGGER);
        filter.addAction(ACTION_RECEIVER);
        ContextCompat.registerReceiver(this, logReceiver, filter, ContextCompat.RECEIVER_EXPORTED);

        applyFilter();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(flushRunnable);
        try {
            unregisterReceiver(logReceiver);
        } catch (IllegalArgumentException ignored) {
        }
        super.onDestroy();
    }
    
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

    private void goBack() {
        if (searchLayout.getVisibility() == View.VISIBLE) {
            setSearchVisible(false);
        } else {
            finish();
        }
    }

    // ------------------------------------------------------------------ menu

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.logcat_viewer_menu, menu);
        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        MenuItem pause = menu.findItem(R.id.action_pause);
        pause.setIcon(paused ? R.drawable.ic_logcat_play : R.drawable.ic_logcat_pause);
        pause.setTitle(paused ? R.string.lc_resume : R.string.lc_pause);
        menu.findItem(R.id.action_expand).setChecked(expandAll);
        menu.findItem(R.id.action_time).setChecked(showTime);
        MenuItem only = menu.findItem(R.id.action_only_project);
        only.setVisible(projectPackage != null);
        only.setChecked(onlyProject);
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_pause) {
            paused = !paused;
            if (!paused) {
                flushPending();
                applyFilter();
            }
            updateSubtitle();
            invalidateOptionsMenu();
        } else if (id == R.id.action_search) {
            setSearchVisible(searchLayout.getVisibility() != View.VISIBLE);
        } else if (id == R.id.action_clear) {
            clearLogs();
        } else if (id == R.id.action_copy) {
            copyLogs();
        } else if (id == R.id.action_share) {
            shareLogs();
        } else if (id == R.id.action_save) {
            saveLogs();
        } else if (id == R.id.action_expand) {
            expandAll = !expandAll;
            adapter.notifyDataSetChanged();
        } else if (id == R.id.action_time) {
            showTime = !showTime;
            adapter.notifyDataSetChanged();
        } else if (id == R.id.action_only_project) {
            onlyProject = !onlyProject;
            applyFilter();
        } else {
            return super.onOptionsItemSelected(item);
        }
        return true;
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

    // ------------------------------------------------------------------ data flow

    private void flushPending() {
        if (pending.isEmpty()) return;
        List<LogEntry> batch = new ArrayList<LogEntry>(pending);
        pending.clear();
        BUFFER.addAll(batch);

        boolean trimmed = false;
        if (BUFFER.size() > MAX_LOGS) {
            BUFFER.subList(0, BUFFER.size() - MAX_LOGS + TRIM_BY).clear();
            trimmed = true;
        }

        if (paused) {
            updateSubtitle();
            return;
        }
        if (trimmed) {
            applyFilter();
            return;
        }

        int start = shown.size();
        for (int i = 0; i < batch.size(); i++) {
            LogEntry e = batch.get(i);
            if (matches(e)) shown.add(e);
        }
        int added = shown.size() - start;
        if (added > 0) {
            adapter.notifyItemRangeInserted(start, added);
            if (autoScroll) scrollToEnd();
        }
        updateSubtitle();
        updateEmpty();
    }

    private void applyFilter() {
        shown.clear();
        for (int i = 0; i < BUFFER.size(); i++) {
            LogEntry e = BUFFER.get(i);
            if (matches(e)) shown.add(e);
        }
        adapter.notifyDataSetChanged();
        updateSubtitle();
        updateEmpty();
        if (autoScroll) scrollToEnd();
    }

    private boolean matches(LogEntry e) {
        if (e.level < minLevel) return false;
        if (onlyProject && projectPackage != null && !projectPackage.equals(e.pkg)) return false;
        if (query.length() > 0) {
            if (e.lower == null) e.lower = (e.tag + " " + e.message).toLowerCase(Locale.ROOT);
            return e.lower.contains(query);
        }
        return true;
    }

    private void clearLogs() {
        BUFFER.clear();
        pending.clear();
        shown.clear();
        adapter.notifyDataSetChanged();
        updateSubtitle();
        updateEmpty();
        Snackbar.make(root, R.string.lc_cleared, Snackbar.LENGTH_SHORT).show();
    }

    private void scrollToEnd() {
        if (shown.size() > 0) recycler.scrollToPosition(shown.size() - 1);
    }

    private void updateSubtitle() {
        StringBuilder sb = new StringBuilder();
        if (projectPackage != null && onlyProject) sb.append(projectPackage).append(" \u00B7 ");
        sb.append(getString(R.string.lc_count, shown.size()));
        if (paused) sb.append(" \u00B7 ").append(getString(R.string.lc_paused));
        getSupportActionBar().setSubtitle(sb.toString());
    }

    private void updateEmpty() {
        boolean empty = shown.isEmpty();
        emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        if (!empty) return;
        if (BUFFER.isEmpty()) {
            emptyTitle.setText(R.string.lc_empty_title);
            emptyMessage.setText(R.string.lc_empty_msg);
        } else {
            emptyTitle.setText(R.string.lc_empty_filtered_title);
            emptyMessage.setText(R.string.lc_empty_filtered_msg);
        }
    }

    // ------------------------------------------------------------------ parsing

    /**
     * Parses a logcat "threadtime" line:
     *   11-11 10:20:30.123  1234  1234 D Tag     : message
     * Anything else (BlackLogger status text, crash stack traces) is kept as-is.
     */
    private static LogEntry parse(String pkg, String line) {
        LogEntry e = new LogEntry();
        e.pkg = pkg;
        e.tag = "BlackLog";
        e.message = line;
        e.time = NOW_FORMAT.format(new Date());

        int n = line.length();
        if (n > 24 && line.charAt(2) == '-' && line.charAt(5) == ' '
                && line.charAt(8) == ':' && line.charAt(11) == ':' && line.charAt(14) == '.') {
            int p = skipSpaces(line, 18);
            int q = skipToken(line, p);           // pid
            p = skipSpaces(line, q);
            q = skipToken(line, p);               // tid
            p = skipSpaces(line, q);              // level char
            if (p + 2 < n && line.charAt(p + 1) == ' ') {
                int lv = levelOf(line.charAt(p));
                if (lv >= 0) {
                    int sep = line.indexOf(": ", p + 2);
                    if (sep > 0) {
                        e.level = lv;
                        e.tag = line.substring(p + 2, sep).trim();
                        e.message = line.substring(sep + 2);
                        e.time = line.substring(6, 18);
                        return e;
                    }
                }
            }
        }

        if (line.startsWith("---------")) {
            e.tag = "logcat";
            e.level = LEVEL_V;
        } else if (line.contains("Exception") || line.contains("\n\tat ")) {
            e.level = LEVEL_E;
        }
        return e;
    }

    private static int skipSpaces(String s, int i) {
        while (i < s.length() && s.charAt(i) == ' ') i++;
        return i;
    }

    private static int skipToken(String s, int i) {
        while (i < s.length() && s.charAt(i) != ' ') i++;
        return i;
    }

    private static int levelOf(char c) {
        switch (c) {
            case 'V':
                return LEVEL_V;
            case 'D':
                return LEVEL_D;
            case 'I':
                return LEVEL_I;
            case 'W':
                return LEVEL_W;
            case 'E':
            case 'F':
            case 'A':
                return LEVEL_E;
            default:
                return -1;
        }
    }

    // ------------------------------------------------------------------ copy / share / save

    private static String buildText(List<LogEntry> src, int maxLines) {
        StringBuilder sb = new StringBuilder();
        int start = Math.max(0, src.size() - maxLines);
        for (int i = start; i < src.size(); i++) {
            LogEntry e = src.get(i);
            sb.append(e.time).append(' ')
                    .append(LEVEL_CHARS.charAt(e.level)).append('/')
                    .append(e.tag).append(": ")
                    .append(e.message).append('\n');
        }
        return sb.toString();
    }

    private void copyLogs() {
        if (shown.isEmpty()) return;
        String text = buildText(shown, SHARE_MAX_LINES);
        copyToClipboard(text);
        Snackbar.make(root, getString(R.string.lc_copied, Math.min(shown.size(), SHARE_MAX_LINES)),
                Snackbar.LENGTH_SHORT).show();
    }

    private void copyToClipboard(String text) {
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("log", text));
    }

    private void shareLogs() {
        if (shown.isEmpty()) return;
        String text = buildText(shown, SHARE_MAX_LINES);
        if (text.length() > SHARE_MAX_CHARS) text = text.substring(text.length() - SHARE_MAX_CHARS);
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_TEXT, text);
        startActivity(Intent.createChooser(send, getString(R.string.lc_share_title)));
    }

    private void saveLogs() {
        if (shown.isEmpty()) return;
        final List<LogEntry> snapshot = new ArrayList<LogEntry>(shown);
        final String label = projectPackage != null ? projectPackage : "all";
        new Thread(new Runnable() {
            @Override
            public void run() {
                String error = null;
                final File out;
                File dir = new File(EXPORT_DIR);
                //noinspection ResultOfMethodCallIgnored
                dir.mkdirs();
                String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
                out = new File(dir, "log_" + label.replace('/', '_') + "_" + stamp + ".txt");
                Writer w = null;
                try {
                    w = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(out), "UTF-8"));
                    w.write(buildText(snapshot, Integer.MAX_VALUE));
                } catch (IOException ex) {
                    error = String.valueOf(ex.getMessage());
                } finally {
                    if (w != null) {
                        try {
                            w.close();
                        } catch (IOException ignored) {
                        }
                    }
                }
                final String err = error;
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (isFinishing()) return;
                        if (err == null) {
                            Snackbar.make(root, getString(R.string.lc_saved, out.getAbsolutePath()),
                                    Snackbar.LENGTH_LONG).show();
                        } else {
                            Snackbar.make(root, getString(R.string.lc_save_failed, err),
                                    Snackbar.LENGTH_LONG).show();
                        }
                    }
                });
            }
        }).start();
    }

    // ------------------------------------------------------------------ adapter

    private static class LogHolder extends RecyclerView.ViewHolder {
        final TextView badge;
        final TextView tag;
        final TextView time;
        final TextView message;

        LogHolder(View v) {
            super(v);
            badge = v.findViewById(R.id.log_badge);
            tag = v.findViewById(R.id.log_tag);
            time = v.findViewById(R.id.log_time);
            message = v.findViewById(R.id.log_message);
        }
    }

    private class LogAdapter extends RecyclerView.Adapter<LogHolder> {

        @NonNull
        @Override
        public LogHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.logcat_viewer_item, parent, false);
            final LogHolder h = new LogHolder(v);
            v.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    int p = h.getAdapterPosition();
                    if (p == RecyclerView.NO_POSITION || p >= shown.size()) return;
                    LogEntry e = shown.get(p);
                    e.expanded = !e.expanded;
                    notifyItemChanged(p);
                }
            });
            v.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View view) {
                    int p = h.getAdapterPosition();
                    if (p == RecyclerView.NO_POSITION || p >= shown.size()) return false;
                    LogEntry e = shown.get(p);
                    copyToClipboard(e.message);
                    Snackbar.make(root, R.string.lc_line_copied, Snackbar.LENGTH_SHORT).show();
                    return true;
                }
            });
            return h;
        }

        @Override
        public void onBindViewHolder(@NonNull LogHolder h, int position) {
            LogEntry e = shown.get(position);
            int color = levelColors[e.level];

            h.badge.setText(String.valueOf(LEVEL_CHARS.charAt(e.level)));
            ViewCompat.setBackgroundTintList(h.badge, ColorStateList.valueOf(color));
            h.tag.setText(e.tag);
            h.tag.setTextColor(color);
            h.time.setVisibility(showTime ? View.VISIBLE : View.GONE);
            h.time.setText(e.time);

            boolean full = expandAll || e.expanded;
            h.message.setMaxLines(full ? Integer.MAX_VALUE : COLLAPSED_LINES);
            h.message.setEllipsize(full ? null : TextUtils.TruncateAt.END);
            h.message.setText(highlight(e.message));
            h.message.setTypeface(e.level == LEVEL_E ? Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                    : Typeface.MONOSPACE);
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

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
