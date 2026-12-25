package com.nexusteam.blacklogics.tools;

import com.google.android.material.color.DynamicColors;
import com.nexusteam.internal.StringResourceManager;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.Layout;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.TextWatcher;
import android.text.style.BackgroundColorSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.KeyEvent;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.HorizontalScrollView;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.core.widget.NestedScrollView;

import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.slider.Slider;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;

import com.nexusteam.blacklogics.R;
import com.nexusteam.sdk.compilerlog.CompileErrorSaver;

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
 * Compile log screen, redesigned in Material 3 (Java 7, no lambdas).
 *
 * Intent extras (unchanged): "sc_id" (required), "error" (optional log text),
 * "showingLastError" (optional boolean, only changes the title).
 *
 * New:
 *  - Error / warning / line counts in the toolbar subtitle
 *  - Filter chips: All / Errors / Warnings (a javac error keeps its source + caret lines)
 *  - Jump-to-next-error button (long-press = previous)
 *  - Search with highlight, match counter and next/previous
 *  - Copy log, copy errors only, share, save to file
 *  - Display sheet: wrap, monospaced, text size slider (same preference keys as before)
 *  - Confirm before clearing, empty state, edge-to-edge insets
 *
 * Needs an AppCompat + Material 3 NoActionBar theme (e.g. Theme.AppCompatManager).
 * Lines are classified by classify(): tweak it if your compiler output differs.
 */
public class CompileLogActivity extends AppCompatActivity {

    private static final String PREFERENCE_WRAPPED_TEXT = "wrapped_text";
    private static final String PREFERENCE_USE_MONOSPACED_FONT = "use_monospaced_font";
    private static final String PREFERENCE_FONT_SIZE = "font_size";

    private static final String EXPORT_DIR = "/storage/emulated/0/.blacklogics/logs/";
    private static final int SEARCH_DELAY_MS = 200;
    private static final int MAX_MATCHES = 2000;
    private static final int SHARE_MAX_CHARS = 200000;

    private static final int T_NONE = 0;
    private static final int T_ERROR = 1;
    private static final int T_WARN = 2;
    private static final int T_NOTE = 3;

    private static final int FILTER_ALL = 0;
    private static final int FILTER_ERRORS = 1;
    private static final int FILTER_WARNINGS = 2;

    // ---- views
    private View root;
    private AppBarLayout appBar;
    private MaterialToolbar toolbar;
    private View searchRow;
    private TextInputEditText searchEdit;
    private TextView searchCount;
    private View chipsScroll;
    private Chip chipAll;
    private Chip chipErrors;
    private Chip chipWarnings;
    private NestedScrollView vScroll;
    private HorizontalScrollView hScroll;
    private TextView logView;
    private View emptyState;
    private ExtendedFloatingActionButton fabNext;

    // ---- data
    private CompileErrorSaver compileErrorSaver;
    private SharedPreferences prefs;
    private String rawLog = "";
    private String[] lines = new String[0];
    private int[] types = new int[0];
    private boolean[] blockStart = new boolean[0];
    private int lineCount;
    private int errorCount;
    private int warnCount;

    private int filter = FILTER_ALL;
    private final List<Integer> errorOffsets = new ArrayList<Integer>();
    private int lastErrorJump = -1;

    private Spannable displayed;
    private String query = "";
    private final List<Integer> matchStarts = new ArrayList<Integer>();
    private final List<Object> matchSpans = new ArrayList<Object>();
    private final List<Object> currentSpans = new ArrayList<Object>();
    private int currentMatch = -1;

    private int errorColor;
    private int warnColor;
    private int noteColor;
    private int matchBg;
    private int currentBg;
    private int currentFg;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable searchRunnable = new Runnable() {
        @Override
        public void run() {
            applyHighlights();
        }
    };

    // ------------------------------------------------------------------ lifecycle

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.compile_log_build);

        String scId = getIntent().getStringExtra("sc_id");
        if (scId == null) {
            finish();
            return;
        }
        compileErrorSaver = new CompileErrorSaver(scId);
        prefs = getPreferences(Context.MODE_PRIVATE);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat bars = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        bars.setAppearanceLightStatusBars(!night);
        bars.setAppearanceLightNavigationBars(!night);

        root = findViewById(R.id.root);
        appBar = (AppBarLayout) findViewById(R.id.app_bar);
        toolbar = (MaterialToolbar) findViewById(R.id.toolbar);
        searchRow = findViewById(R.id.search_row);
        searchEdit = (TextInputEditText) findViewById(R.id.search_edit);
        searchCount = (TextView) findViewById(R.id.search_count);
        chipsScroll = findViewById(R.id.chips_scroll);
        chipAll = (Chip) findViewById(R.id.chip_all);
        chipErrors = (Chip) findViewById(R.id.chip_errors);
        chipWarnings = (Chip) findViewById(R.id.chip_warnings);
        vScroll = (NestedScrollView) findViewById(R.id.vscroll1);
        hScroll = (HorizontalScrollView) findViewById(R.id.hscroll1);
        logView = (TextView) findViewById(R.id.tv_compile_log);
        emptyState = findViewById(R.id.empty_state);
        fabNext = (ExtendedFloatingActionButton) findViewById(R.id.fab_next_error);

        errorColor = MaterialColors.getColor(this, com.google.android.material.R.attr.colorError, 0xFFB3261E);
        warnColor = ContextCompat.getColor(this, R.color.cl_warning);
        noteColor = MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnSurfaceVariant, Color.GRAY);
        matchBg = MaterialColors.getColor(this, com.google.android.material.R.attr.colorTertiaryContainer, 0x66FFEB3B);
        currentBg = MaterialColors.getColor(this, com.google.android.material.R.attr.colorPrimary, 0xFF6750A4);
        currentFg = MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnPrimary, Color.WHITE);

        if (getIntent().getBooleanExtra("showingLastError", false)) {
            toolbar.setTitle(StringResourceManager.a().a((Context) this, R.string.ui_last_compile_log));
        } else {
            toolbar.setTitle(StringResourceManager.a().a((Context) this, R.string.ui_compile_log));
        }
        toolbar.inflateMenu(R.menu.compile_log_menu);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goBack();
            }
        });
        toolbar.setOnMenuItemClickListener(new MaterialToolbar.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                return onMenuAction(item.getItemId());
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(root, new OnApplyWindowInsetsListener() {
            @NonNull
            @Override
            public WindowInsetsCompat onApplyWindowInsets(@NonNull View v, @NonNull WindowInsetsCompat insets) {
                Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                        | WindowInsetsCompat.Type.displayCutout());
                appBar.setPadding(sb.left, sb.top, sb.right, 0);
                vScroll.setPadding(sb.left, 0, sb.right, 0);
                logView.setPadding(dp(16), dp(12), dp(16), dp(96) + sb.bottom);
                androidx.coordinatorlayout.widget.CoordinatorLayout.LayoutParams lp =
                        (androidx.coordinatorlayout.widget.CoordinatorLayout.LayoutParams) fabNext.getLayoutParams();
                lp.bottomMargin = dp(16) + sb.bottom;
                lp.rightMargin = dp(16) + sb.right;
                fabNext.setLayoutParams(lp);
                return insets;
            }
        });

        // filter chips
        View.OnClickListener chipClick = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int id = v.getId();
                int f = FILTER_ALL;
                if (id == R.id.chip_errors) f = FILTER_ERRORS;
                else if (id == R.id.chip_warnings) f = FILTER_WARNINGS;
                if (f == filter) return;
                filter = f;
                render();
            }
        };
        chipAll.setOnClickListener(chipClick);
        chipErrors.setOnClickListener(chipClick);
        chipWarnings.setOnClickListener(chipClick);

        // next error
        fabNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                jumpError(true);
            }
        });
        fabNext.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                jumpError(false);
                return true;
            }
        });

        // search
        searchEdit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                query = s.toString().trim().toLowerCase(Locale.US);
                handler.removeCallbacks(searchRunnable);
                handler.postDelayed(searchRunnable, SEARCH_DELAY_MS);
            }
        });
        searchEdit.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    gotoMatch(1);
                    return true;
                }
                return false;
            }
        });
        findViewById(R.id.btn_next).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                gotoMatch(1);
            }
        });
        findViewById(R.id.btn_prev).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                gotoMatch(-1);
            }
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                goBack();
            }
        });

        applyDisplayPreferences();
        loadLog();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    private void goBack() {
        if (searchRow.getVisibility() == View.VISIBLE) {
            setSearchVisible(false);
        } else {
            finish();
        }
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    // ------------------------------------------------------------------ menu

    private boolean onMenuAction(int id) {
        if (id == R.id.action_search) {
            setSearchVisible(searchRow.getVisibility() != View.VISIBLE);
        } else if (id == R.id.action_delete) {
            confirmClear();
        } else if (id == R.id.action_copy) {
            copyText(displayed == null ? "" : displayed.toString());
        } else if (id == R.id.action_copy_errors) {
            String errors = buildText(T_ERROR);
            if (errors.length() == 0) {
                snack(getString(R.string.cl_no_errors));
            } else {
                copyText(errors);
            }
        } else if (id == R.id.action_share) {
            shareLog();
        } else if (id == R.id.action_save) {
            saveLog();
        } else if (id == R.id.action_top) {
            vScroll.smoothScrollTo(0, 0);
        } else if (id == R.id.action_bottom) {
            vScroll.post(new Runnable() {
                @Override
                public void run() {
                    vScroll.fullScroll(View.FOCUS_DOWN);
                }
            });
        } else if (id == R.id.action_display) {
            showDisplaySheet();
        } else {
            return false;
        }
        return true;
    }

    private void updateMenuState() {
        boolean has = rawLog.trim().length() > 0;
        toolbar.getMenu().findItem(R.id.action_search).setVisible(has);
        toolbar.getMenu().findItem(R.id.action_copy).setEnabled(has);
        toolbar.getMenu().findItem(R.id.action_copy_errors).setEnabled(has);
        toolbar.getMenu().findItem(R.id.action_share).setEnabled(has);
        toolbar.getMenu().findItem(R.id.action_save).setEnabled(has);
        toolbar.getMenu().findItem(R.id.action_top).setEnabled(has);
        toolbar.getMenu().findItem(R.id.action_bottom).setEnabled(has);
        toolbar.getMenu().findItem(R.id.action_delete).setVisible(compileErrorSaver.logFileExists());
    }

    // ------------------------------------------------------------------ load / parse / render

    private void loadLog() {
        String error = getIntent().getStringExtra("error");
        if (error == null) {
            error = compileErrorSaver.getLogsFromFile();
        }
        rawLog = error == null ? "" : error;
        parseLog(rawLog);

        boolean has = rawLog.trim().length() > 0;
        emptyState.setVisibility(has ? View.GONE : View.VISIBLE);
        vScroll.setVisibility(has ? View.VISIBLE : View.GONE);
        chipsScroll.setVisibility(has ? View.VISIBLE : View.GONE);

        chipErrors.setText(getString(R.string.cl_chip_errors, errorCount));
        chipWarnings.setText(getString(R.string.cl_chip_warnings, warnCount));
        if (has) {
            toolbar.setSubtitle(
                    getResources().getQuantityString(R.plurals.cl_errors, errorCount, errorCount) + " \u00B7 "
                            + getResources().getQuantityString(R.plurals.cl_warnings, warnCount, warnCount) + " \u00B7 "
                            + getResources().getQuantityString(R.plurals.cl_lines, lineCount, lineCount));
        } else {
            toolbar.setSubtitle(null);
        }
        updateMenuState();
        render();
    }

    private void parseLog(String text) {
        String[] raw = text.split("\n", -1);
        int n = raw.length;
        if (n > 0 && raw[n - 1].length() == 0) n--;      // trailing newline

        lines = new String[n];
        types = new int[n];
        blockStart = new boolean[n];
        errorCount = 0;
        warnCount = 0;
        lineCount = n;

        int prev = T_NONE;
        for (int i = 0; i < n; i++) {
            String l = raw[i];
            if (l.endsWith("\r")) l = l.substring(0, l.length() - 1);
            lines[i] = l;

            boolean indented = l.length() > 0 && (l.charAt(0) == ' ' || l.charAt(0) == '\t');
            int t = classify(l);
            if (t == T_NONE && indented && prev != T_NONE) {
                types[i] = prev;                 // continuation (source line, caret, symbol/location)
                blockStart[i] = false;
            } else {
                types[i] = t;
                blockStart[i] = t != T_NONE;
                if (t == T_ERROR) errorCount++;
                else if (t == T_WARN) warnCount++;
            }
            prev = l.trim().length() == 0 ? T_NONE : types[i];
        }
    }

    /** Edit this if your compiler output uses other markers. */
    private static int classify(String line) {
        String low = line.toLowerCase(Locale.US);
        String trimmed = low.trim();
        if (trimmed.length() == 0) return T_NONE;
        // javac summary lines: "1 error", "3 warnings"
        if (trimmed.matches("\\d+\\s+(errors?|warnings?)")) return T_NONE;
        if (low.startsWith("note:") || low.contains(": note:")) return T_NOTE;
        if (low.contains("error:") || low.startsWith("error") || low.contains(" error ")
                || low.contains("exception") || low.contains("failed") || low.contains("fatal")
                || low.startsWith("e: ")) {
            return T_ERROR;
        }
        if (low.contains("warning") || low.startsWith("w: ") || low.contains("deprecat")) {
            return T_WARN;
        }
        return T_NONE;
    }

    private boolean passesFilter(int i) {
        if (filter == FILTER_ALL) return true;
        if (filter == FILTER_ERRORS) return types[i] == T_ERROR;
        return types[i] == T_WARN;
    }

    private void render() {
        SpannableStringBuilder sb = new SpannableStringBuilder();
        errorOffsets.clear();
        lastErrorJump = -1;

        int lastShown = -2;
        for (int i = 0; i < lines.length; i++) {
            if (!passesFilter(i)) continue;
            if (filter != FILTER_ALL && lastShown != -2 && i != lastShown + 1) {
                sb.append('\n');                 // gap between separate blocks
            }
            int start = sb.length();
            String l = lines[i];
            sb.append(l).append('\n');
            int end = start + l.length();

            if (end > start) {
                int t = types[i];
                if (blockStart[i]) {
                    if (t == T_ERROR) {
                        sb.setSpan(new ForegroundColorSpan(errorColor), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                        sb.setSpan(new StyleSpan(Typeface.BOLD), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                    } else if (t == T_WARN) {
                        sb.setSpan(new ForegroundColorSpan(warnColor), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                    } else if (t == T_NOTE) {
                        sb.setSpan(new ForegroundColorSpan(noteColor), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                    }
                } else if (t != T_NONE && l.trim().equals("^")) {
                    int c = t == T_ERROR ? errorColor : warnColor;
                    sb.setSpan(new ForegroundColorSpan(c), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                }
            }
            if (types[i] == T_ERROR && blockStart[i]) errorOffsets.add(Integer.valueOf(start));
            lastShown = i;
        }

        logView.setText(sb, TextView.BufferType.SPANNABLE);
        logView.setTextIsSelectable(true);
        displayed = (Spannable) logView.getText();
        matchSpans.clear();
        currentSpans.clear();
        matchStarts.clear();
        currentMatch = -1;

        updateFab();
        applyHighlights();
        vScroll.scrollTo(0, 0);
    }

    private void updateFab() {
        boolean show = !errorOffsets.isEmpty() && filter != FILTER_WARNINGS;
        if (show) {
            fabNext.setText(R.string.cl_next_error);
            fabNext.show();
        } else {
            fabNext.hide();
        }
    }

    // ------------------------------------------------------------------ jump to error

    private int errorY(int index) {
        Layout l = logView.getLayout();
        int line = l.getLineForOffset(errorOffsets.get(index).intValue());
        return l.getLineTop(line) + logView.getTotalPaddingTop();
    }

    private void jumpError(boolean forward) {
        int n = errorOffsets.size();
        Layout l = logView.getLayout();
        if (n == 0 || l == null) return;

        int gap = dp(24);
        int anchor = vScroll.getScrollY() + gap;
        int tolerance = dp(4);
        int target = -1;
        if (forward) {
            for (int i = 0; i < n; i++) {
                if (errorY(i) > anchor + tolerance) {
                    target = i;
                    break;
                }
            }
            if (target < 0) target = 0;
        } else {
            for (int i = n - 1; i >= 0; i--) {
                if (errorY(i) < anchor - tolerance) {
                    target = i;
                    break;
                }
            }
            if (target < 0) target = n - 1;
        }
        if (target == lastErrorJump && n > 1) {
            target = forward ? (target + 1) % n : (target + n - 1) % n;
        }
        lastErrorJump = target;
        vScroll.smoothScrollTo(0, Math.max(0, errorY(target) - gap));
        fabNext.setText(getString(R.string.cl_error_position, target + 1, n));
    }

    // ------------------------------------------------------------------ search

    private void setSearchVisible(boolean visible) {
        WindowInsetsControllerCompat c = WindowCompat.getInsetsController(getWindow(), searchEdit);
        if (visible) {
            searchRow.setVisibility(View.VISIBLE);
            searchEdit.requestFocus();
            c.show(WindowInsetsCompat.Type.ime());
        } else {
            c.hide(WindowInsetsCompat.Type.ime());
            searchEdit.setText("");
            searchRow.setVisibility(View.GONE);
        }
    }

    private void applyHighlights() {
        if (displayed == null) return;
        for (int i = 0; i < matchSpans.size(); i++) displayed.removeSpan(matchSpans.get(i));
        for (int i = 0; i < currentSpans.size(); i++) displayed.removeSpan(currentSpans.get(i));
        matchSpans.clear();
        currentSpans.clear();
        matchStarts.clear();
        currentMatch = -1;

        if (query.length() > 0) {
            String hay = displayed.toString().toLowerCase(Locale.US);
            if (hay.length() == displayed.length()) {
                int from = 0;
                while (matchStarts.size() < MAX_MATCHES) {
                    int i = hay.indexOf(query, from);
                    if (i < 0) break;
                    matchStarts.add(Integer.valueOf(i));
                    BackgroundColorSpan sp = new BackgroundColorSpan(matchBg);
                    displayed.setSpan(sp, i, i + query.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                    matchSpans.add(sp);
                    from = i + query.length();
                }
            }
            if (!matchStarts.isEmpty()) selectMatch(0);
        }
        updateSearchCount();
    }

    private void selectMatch(int index) {
        for (int i = 0; i < currentSpans.size(); i++) displayed.removeSpan(currentSpans.get(i));
        currentSpans.clear();
        currentMatch = index;
        int start = matchStarts.get(index).intValue();
        int end = start + query.length();

        BackgroundColorSpan bg = new BackgroundColorSpan(currentBg);
        ForegroundColorSpan fg = new ForegroundColorSpan(currentFg);
        displayed.setSpan(bg, start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        displayed.setSpan(fg, start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        currentSpans.add(bg);
        currentSpans.add(fg);
        scrollToOffset(start);
        updateSearchCount();
    }

    private void gotoMatch(int direction) {
        int n = matchStarts.size();
        if (n == 0) return;
        int next = currentMatch + direction;
        if (next >= n) next = 0;
        if (next < 0) next = n - 1;
        selectMatch(next);
    }

    private void updateSearchCount() {
        if (query.length() == 0) {
            searchCount.setText("");
        } else if (matchStarts.isEmpty()) {
            searchCount.setText(R.string.cl_count_none);
        } else {
            searchCount.setText(getString(R.string.cl_count_pos, currentMatch + 1, matchStarts.size()));
        }
    }

    private void scrollToOffset(final int offset) {
        logView.post(new Runnable() {
            @Override
            public void run() {
                Layout l = logView.getLayout();
                if (l == null || offset > logView.length()) return;
                int line = l.getLineForOffset(offset);
                int y = l.getLineTop(line) + logView.getTotalPaddingTop();
                vScroll.smoothScrollTo(0, Math.max(0, y - vScroll.getHeight() / 3));
                if (logView.getParent() == hScroll) {
                    int x = (int) l.getPrimaryHorizontal(offset) + logView.getTotalPaddingLeft();
                    hScroll.smoothScrollTo(Math.max(0, x - hScroll.getWidth() / 3), 0);
                }
            }
        });
    }

    // ------------------------------------------------------------------ clear / copy / share / save

    private void confirmClear() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.cl_clear_title)
                .setMessage(R.string.cl_clear_msg)
                .setNegativeButton(R.string.cl_cancel, null)
                .setPositiveButton(R.string.cl_clear_confirm, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (compileErrorSaver.logFileExists()) {
                            compileErrorSaver.deleteSavedLogs();
                            getIntent().removeExtra("error");
                            snack(StringResourceManager.a().a(CompileLogActivity.this,
                                    R.string.ui_compile_logs_have_been_cleared));
                        } else {
                            snack(StringResourceManager.a().a(CompileLogActivity.this,
                                    R.string.ui_no_compile_logs_found));
                        }
                        setSearchVisible(false);
                        loadLog();
                    }
                })
                .show();
    }

    /** Text of the whole log (onlyType = -1) or of the blocks of one type. */
    private String buildText(int onlyType) {
        StringBuilder sb = new StringBuilder();
        int last = -2;
        for (int i = 0; i < lines.length; i++) {
            if (onlyType >= 0 && types[i] != onlyType) continue;
            if (onlyType >= 0 && last != -2 && i != last + 1) sb.append('\n');
            sb.append(lines[i]).append('\n');
            last = i;
        }
        return sb.toString();
    }

    private void copyText(String text) {
        if (text.length() == 0) {
            snack(getString(R.string.cl_nothing_to_copy));
            return;
        }
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("compile log", text));
        snack(getString(R.string.cl_copied));
    }

    private void shareLog() {
        String text = displayed == null ? "" : displayed.toString();
        if (text.length() == 0) return;
        if (text.length() > SHARE_MAX_CHARS) text = text.substring(text.length() - SHARE_MAX_CHARS);
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_TEXT, text);
        startActivity(Intent.createChooser(send, getString(R.string.cl_share_title)));
    }

    private void saveLog() {
        final String text = displayed == null ? "" : displayed.toString();
        if (text.length() == 0) return;
        final String scId = String.valueOf(getIntent().getStringExtra("sc_id"));
        new Thread(new Runnable() {
            @Override
            public void run() {
                String error = null;
                File dir = new File(EXPORT_DIR);
                //noinspection ResultOfMethodCallIgnored
                dir.mkdirs();
                String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
                final File out = new File(dir, "compile_log_" + scId + "_" + stamp + ".txt");
                Writer w = null;
                try {
                    w = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(out), "UTF-8"));
                    w.write(text);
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
                            snack(getString(R.string.cl_saved, out.getAbsolutePath()));
                        } else {
                            snack(getString(R.string.cl_save_failed, err));
                        }
                    }
                });
            }
        }).start();
    }

    private void snack(String message) {
        Snackbar.make(root, message, Snackbar.LENGTH_SHORT).show();
    }

    // ------------------------------------------------------------------ display preferences

    private boolean getWrapPreference() {
        return prefs.getBoolean(PREFERENCE_WRAPPED_TEXT, false);
    }

    private boolean getMonoPreference() {
        return prefs.getBoolean(PREFERENCE_USE_MONOSPACED_FONT, true);
    }

    private int getFontSizePreference() {
        return prefs.getInt(PREFERENCE_FONT_SIZE, 11);
    }

    private void applyDisplayPreferences() {
        setWrapText(getWrapPreference());
        setMonospaced(getMonoPreference());
        logView.setTextSize(getFontSizePreference());
    }

    private void setWrapText(boolean wrap) {
        prefs.edit().putBoolean(PREFERENCE_WRAPPED_TEXT, wrap).apply();
        ViewGroup parent = (ViewGroup) logView.getParent();
        if (parent != null) parent.removeView(logView);
        vScroll.removeAllViews();
        hScroll.removeAllViews();
        if (wrap) {
            vScroll.addView(logView);
        } else {
            hScroll.addView(logView);
            vScroll.addView(hScroll);
        }
    }

    private void setMonospaced(boolean mono) {
        prefs.edit().putBoolean(PREFERENCE_USE_MONOSPACED_FONT, mono).apply();
        logView.setTypeface(mono ? Typeface.MONOSPACE : Typeface.DEFAULT);
    }

    private void showDisplaySheet() {
        View view = getLayoutInflater().inflate(R.layout.compile_log_display_sheet, null);
        final SwitchMaterial swWrap = (SwitchMaterial) view.findViewById(R.id.switch_wrap);
        final SwitchMaterial swMono = (SwitchMaterial) view.findViewById(R.id.switch_mono);
        final TextView sizeLabel = (TextView) view.findViewById(R.id.text_size_label);
        final Slider slider = (Slider) view.findViewById(R.id.slider_size);
        MaterialButton reset = (MaterialButton) view.findViewById(R.id.btn_reset);

        swWrap.setChecked(getWrapPreference());
        swMono.setChecked(getMonoPreference());
        slider.setValue(getFontSizePreference());
        sizeLabel.setText(getString(R.string.cl_text_size, getFontSizePreference()));

        swWrap.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(android.widget.CompoundButton b, boolean checked) {
                setWrapText(checked);
            }
        });
        swMono.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(android.widget.CompoundButton b, boolean checked) {
                setMonospaced(checked);
            }
        });
        slider.addOnChangeListener(new Slider.OnChangeListener() {
            @Override
            public void onValueChange(@NonNull Slider s, float value, boolean fromUser) {
                int size = Math.round(value);
                prefs.edit().putInt(PREFERENCE_FONT_SIZE, size).apply();
                logView.setTextSize(size);
                sizeLabel.setText(getString(R.string.cl_text_size, size));
            }
        });
        reset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                swWrap.setChecked(false);
                swMono.setChecked(true);
                slider.setValue(11);
            }
        });

        BottomSheetDialog dialog = new BottomSheetDialog(this);
        dialog.setContentView(view);
        dialog.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);
        dialog.getBehavior().setSkipCollapsed(true);
        dialog.show();
    }
}
