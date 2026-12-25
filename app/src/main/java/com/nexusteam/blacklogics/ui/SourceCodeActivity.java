package com.nexusteam.blacklogics.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.color.DynamicColors;
import com.google.android.material.snackbar.Snackbar;
import com.nexusteam.blacklogics.R;
import com.nexusteam.blacklogics.bean.SourceCodeData;
import com.nexusteam.blacklogics.model.SourceCodeConfig;
import com.nexusteam.blacklogics.utils.SourceCodeHelper;

import io.github.rosemoe.sora.widget.CodeEditor;

/**
 * Full-screen code viewer, replacing the dialog that wrapped a Sora editor in an alert.
 *
 * <p>The editor widget itself still comes from
 * {@link SourceCodeHelper#createCodeEditor(Context, SourceCodeData, SourceCodeConfig)} — that is
 * a Sora view with no XML equivalent. Everything around it (toolbar, bottom bar, insets) is XML.</p>
 *
 * <p>Launch it through {@link SourceCodeDialog}, which keeps the old static API working.</p>
 */
public class SourceCodeActivity extends AppCompatActivity {

    /** Set false to always use the static palette. */
    private static final boolean USE_DYNAMIC_COLORS = true;

    public static final String EXTRA_CODE = "code";
    public static final String EXTRA_LANGUAGE = "language";
    public static final String EXTRA_TITLE = "title";
    public static final String EXTRA_EDITABLE = "editable";

    private static final int MIN_SIZE = 8;
    private static final int MAX_SIZE = 32;

    private View root;
    private AppBarLayout appBar;
    private MaterialToolbar toolbar;
    private FrameLayout editorContainer;
    private View bottomBar;
    private MaterialButton btnWrap;
    private TextView tvSize;

    private CodeEditor editor;
    private SourceCodeData data;
    private SourceCodeConfig config;
    private int textSize;

    @Override
    protected void onCreate(Bundle bundle) {
        if (USE_DYNAMIC_COLORS) com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
        super.onCreate(bundle);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat bars =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        bars.setAppearanceLightStatusBars(!night);
        bars.setAppearanceLightNavigationBars(!night);

        setContentView(R.layout.source_code_m3);
        setupShell();

        Intent intent = getIntent();
        String code = intent != null ? intent.getStringExtra(EXTRA_CODE) : null;
        String language = intent != null ? intent.getStringExtra(EXTRA_LANGUAGE) : null;
        String title = intent != null ? intent.getStringExtra(EXTRA_TITLE) : null;
        boolean editable = intent != null && intent.getBooleanExtra(EXTRA_EDITABLE, false);

        this.config = SourceCodeHelper.getDefaultConfig();
        this.data = (language == null || language.isEmpty())
                ? SourceCodeHelper.createDefaultSourceCodeData(code == null ? "" : code)
                : SourceCodeHelper.createSourceCodeData(code == null ? "" : code, language);
        if (title != null && !title.isEmpty()) this.data.setTitle(title);
        this.data.setEditable(editable);

        this.textSize = this.data.getTextSize();
        buildEditor();

        if (this.toolbar != null) {
            this.toolbar.setTitle(this.data.getTitle());
            this.toolbar.setSubtitle(getString(R.string.sc_lines, countLines()));
        }
        if (this.tvSize != null) this.tvSize.setText(String.valueOf(this.textSize));
    }

    // ------------------------------------------------------------------ shell

    private void setupShell() {
        this.root = findViewById(R.id.root);
        this.appBar = (AppBarLayout) findViewById(R.id.app_bar);
        this.toolbar = (MaterialToolbar) findViewById(R.id.toolbar);
        this.editorContainer = (FrameLayout) findViewById(R.id.editor_container);
        this.bottomBar = findViewById(R.id.bottom_bar);
        this.btnWrap = (MaterialButton) findViewById(R.id.btn_wrap);
        this.tvSize = (TextView) findViewById(R.id.tv_size);
        applyInsets();

        if (this.toolbar != null) {
            this.toolbar.setNavigationOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    finish();
                }
            });
            this.toolbar.setOnMenuItemClickListener(new MaterialToolbar.OnMenuItemClickListener() {
                @Override
                public boolean onMenuItemClick(android.view.MenuItem item) {
                    if (item.getItemId() == R.id.action_copy) {
                        copyCode();
                        return true;
                    }
                    return false;
                }
            });
        }

        if (this.btnWrap != null) {
            this.btnWrap.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    toggleWrap();
                }
            });
        }

        MaterialButton smaller = (MaterialButton) findViewById(R.id.btn_smaller);
        if (smaller != null) {
            smaller.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    changeSize(-1);
                }
            });
        }

        MaterialButton larger = (MaterialButton) findViewById(R.id.btn_larger);
        if (larger != null) {
            larger.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    changeSize(1);
                }
            });
        }
    }

    private void applyInsets() {
        if (this.root == null || this.appBar == null) return;
        ViewCompat.setOnApplyWindowInsetsListener(this.root, new OnApplyWindowInsetsListener() {
            @NonNull
            @Override
            public WindowInsetsCompat onApplyWindowInsets(@NonNull View v,
                                                          @NonNull WindowInsetsCompat insets) {
                Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                        | WindowInsetsCompat.Type.displayCutout());
                appBar.setPadding(sb.left, sb.top, sb.right, 0);
                if (bottomBar != null) {
                    bottomBar.setPadding(dp(8) + sb.left, 0, dp(8) + sb.right, sb.bottom);
                }
                return insets;
            }
        });
    }

    // ------------------------------------------------------------------ editor

    private void buildEditor() {
        if (this.editorContainer == null) return;
        this.editorContainer.removeAllViews();
        this.editor = SourceCodeHelper.createCodeEditor(this, this.data, this.config);
        this.editor.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        this.editorContainer.addView(this.editor);
    }

    private void toggleWrap() {
        if (this.editor == null) return;
        boolean wrap = !this.data.isWordWrap();
        this.data.setWordWrap(wrap);
        this.editor.setWordwrap(wrap);
        if (this.btnWrap != null) this.btnWrap.setSelected(wrap);
    }

    private void changeSize(int delta) {
        int next = Math.max(MIN_SIZE, Math.min(MAX_SIZE, this.textSize + delta));
        if (next == this.textSize) return;
        this.textSize = next;
        if (this.editor != null) this.editor.setTextSize(next);
        if (this.tvSize != null) this.tvSize.setText(String.valueOf(next));
    }

    private int countLines() {
        String text = this.editor != null ? this.editor.getText().toString() : this.data.getCode();
        if (text == null || text.isEmpty()) return 1;
        int lines = 1;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == '\n') lines++;
        }
        return lines;
    }

    private void copyCode() {
        String text = this.editor != null ? this.editor.getText().toString() : this.data.getCode();
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm == null || text == null) return;
        cm.setPrimaryClip(ClipData.newPlainText("source", text));
        if (this.root != null) {
            Snackbar.make(this.root, getString(R.string.sc_copied), Snackbar.LENGTH_SHORT).show();
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
