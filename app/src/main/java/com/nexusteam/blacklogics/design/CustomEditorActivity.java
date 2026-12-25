package com.nexusteam.blacklogics.design;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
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
import com.google.android.material.color.DynamicColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import com.nexusteam.blacklogics.R;
import com.nexusteam.blacklogics.lib.language.LanguageManager;
import com.nexusteam.internal.manager.EventManager;
import com.nexusteam.internal.manager.ListenerManager;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Creates or edits one entry in events.json / listeners.json.
 *
 * The field list is driven by the kind, so both stores share one screen:
 *
 *   events    -> name, headerSpec, var, listener, icon, code, description, parameters
 *   listeners -> name, var, listener, s (enabled), code, imports, description, parameters
 */
public class CustomEditorActivity extends AppCompatActivity {

    public static final String EXTRA_INDEX = "edit_index";

    private static final boolean USE_DYNAMIC_COLORS = true;

    private static final int K_HEAD = 0;
    private static final int K_TEXT = 1;
    private static final int K_TOGGLE = 2;
    private static final int K_ICON = 3;

    private final Map<String, String> values = new LinkedHashMap<String, String>();
    private final List<Row> rows = new ArrayList<Row>();

    private String kind = CustomListActivity.KIND_EVENTS;
    private int editIndex = -1;

    private int iconRes = 0;
    private String iconName = "";
    private boolean enabled = true;
    private boolean dirty = false;

    private CoordinatorLayout root;
    private AppBarLayout appBar;
    private RecyclerView recycler;
    private ExtendedFloatingActionButton fab;
    private RowAdapter adapter;

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LanguageManager.apply(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        if (USE_DYNAMIC_COLORS) com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
        super.onCreate(savedInstanceState);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat bars =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        bars.setAppearanceLightStatusBars(!night);
        bars.setAppearanceLightNavigationBars(!night);

        String requested = getIntent().getStringExtra(CustomListActivity.EXTRA_KIND);
        if (CustomListActivity.KIND_LISTENERS.equals(requested)) {
            kind = CustomListActivity.KIND_LISTENERS;
        }
        editIndex = getIntent().getIntExtra(EXTRA_INDEX, -1);

        setContentView(R.layout.cus_create_m3);

        root = (CoordinatorLayout) findViewById(R.id.root);
        appBar = (AppBarLayout) findViewById(R.id.app_bar);
        recycler = (RecyclerView) findViewById(R.id.recycler);
        fab = (ExtendedFloatingActionButton) findViewById(R.id.fab);

        MaterialToolbar toolbar = (MaterialToolbar) findViewById(R.id.toolbar);
        boolean editing = editIndex >= 0;
        if (editing) {
            toolbar.setTitle(R.string.cus_edit_title);
        } else {
            toolbar.setTitle(CustomListActivity.KIND_LISTENERS.equals(kind)
                    ? R.string.cus_listeners_title
                    : R.string.cus_events_title);
        }
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goBack();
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
                recycler.setPadding(dp(16) + sb.left, dp(8), dp(16) + sb.right,
                        dp(96) + sb.bottom);
                CoordinatorLayout.LayoutParams lp =
                        (CoordinatorLayout.LayoutParams) fab.getLayoutParams();
                lp.bottomMargin = dp(16) + sb.bottom;
                lp.rightMargin = dp(16) + sb.right;
                lp.leftMargin = dp(16) + sb.left;
                fab.setLayoutParams(lp);
                return insets;
            }
        });

        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView rv, int dx, int dy) {
                if (dy > 4) fab.shrink();
                else if (dy < -4) fab.extend();
            }
        });

        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveAndFinish();
            }
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                goBack();
            }
        });

        if (editing) loadEntry();

        buildRows();
        adapter = new RowAdapter();
        recycler.setAdapter(adapter);
    }

    private void goBack() {
        if (!dirty) {
            finish();
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.cus_discard_title)
                .setMessage(R.string.cus_discard_msg)
                .setNegativeButton(R.string.common_word_cancel, null)
                .setNeutralButton(R.string.common_word_save,
                        new android.content.DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(android.content.DialogInterface d, int w) {
                                saveAndFinish();
                            }
                        })
                .setPositiveButton(R.string.cus_discard,
                        new android.content.DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(android.content.DialogInterface d, int w) {
                                finish();
                            }
                        })
                .show();
    }

    // ------------------------------------------------------------------ rows

    private boolean isListeners() {
        return CustomListActivity.KIND_LISTENERS.equals(kind);
    }

    private void buildRows() {
        rows.clear();

        rows.add(Row.head(getString(R.string.cus_head_basic)));
        rows.add(Row.text("name", getString(R.string.cus_hint_name), true, false));
        if (!isListeners()) {
            rows.add(Row.text("headerSpec", getString(R.string.cus_hint_spec), false, false));
        }
        rows.add(Row.text("var", getString(R.string.cus_hint_var), false, false));
        rows.add(Row.text("listener", getString(R.string.cus_hint_listener), false, false));
        if (isListeners()) {
            rows.add(Row.toggle("s", getString(R.string.cus_enabled)));
        } else {
            rows.add(Row.icon());
        }

        rows.add(Row.head(getString(R.string.cus_head_code)));
        rows.add(Row.text("code", getString(R.string.cus_hint_code), true, true));
        if (isListeners()) {
            rows.add(Row.text("imports", getString(R.string.cus_hint_imports), false, true));
        }

        rows.add(Row.head(getString(R.string.cus_head_meta)));
        rows.add(Row.text("description", getString(R.string.cus_hint_desc), false, true));
        rows.add(Row.text("parameters", getString(R.string.cus_hint_params), false, false));
    }

    // ------------------------------------------------------------------ load

    private void loadEntry() {
        JsonArray array = readArray();
        if (array == null || editIndex < 0 || editIndex >= array.size()) return;

        JsonObject o;
        try {
            o = array.get(editIndex).getAsJsonObject();
        } catch (Exception e) {
            return;
        }

        values.put("name", CustomListActivity.stringOf(o, "name"));
        values.put("headerSpec", CustomListActivity.stringOf(o, "headerSpec"));
        values.put("var", CustomListActivity.stringOf(o, "var"));
        values.put("listener", CustomListActivity.stringOf(o, "listener"));
        values.put("code", CustomListActivity.stringOf(o, "code"));
        values.put("imports", CustomListActivity.stringOf(o, "imports"));
        values.put("description", CustomListActivity.stringOf(o, "description"));
        values.put("parameters", CustomListActivity.stringOf(o, "parameters"));

        iconRes = CustomListActivity.intOf(o, "icon", 0);
        iconName = iconNameOf(iconRes);

        String s = CustomListActivity.stringOf(o, "s");
        enabled = !"false".equalsIgnoreCase(s);
    }

    // ------------------------------------------------------------------ save

    private void saveAndFinish() {
        String name = trim(values.get("name"));
        String code = trim(values.get("code"));

        if (name.length() == 0) {
            snack(getString(R.string.cus_error_name));
            return;
        }
        if (code.length() == 0) {
            snack(getString(R.string.cus_error_code));
            return;
        }

        JsonArray array = readArray();
        if (array == null) {
            snack(getString(R.string.cus_save_fail));
            return;
        }
        if (nameExists(array, name, editIndex)) {
            snack(getString(R.string.cus_dup_name));
            return;
        }

        JsonObject entry;
        if (editIndex >= 0) {
            if (editIndex >= array.size()) {
                snack(getString(R.string.cus_save_fail));
                return;
            }
            try {
                entry = array.get(editIndex).getAsJsonObject();
            } catch (Exception e) {
                snack(getString(R.string.cus_save_fail));
                return;
            }
        } else {
            entry = new JsonObject();
            array.add(entry);
        }

        entry.addProperty("name", name);
        entry.addProperty("var", trim(values.get("var")));
        entry.addProperty("listener", trim(values.get("listener")));
        entry.addProperty("code", code);
        entry.addProperty("description", trim(values.get("description")));
        entry.addProperty("parameters", trim(values.get("parameters")));

        if (isListeners()) {
            entry.addProperty("imports", trim(values.get("imports")));
            entry.addProperty("s", enabled ? "true" : "false");
        } else {
            entry.addProperty("headerSpec", trim(values.get("headerSpec")));
            entry.addProperty("icon", String.valueOf(iconRes));
        }

        if (!writeArray(array)) {
            snack(getString(R.string.cus_save_fail));
            return;
        }

        try {
            if (isListeners()) ListenerManager.getInstance().refresh();
            else EventManager.getInstance().refresh();
        } catch (Throwable ignored) {
        }

        dirty = false;
        setResult(RESULT_OK);
        Snackbar.make(root, R.string.cus_saved, Snackbar.LENGTH_SHORT).show();
        root.postDelayed(new Runnable() {
            @Override
            public void run() {
                finish();
            }
        }, 400);
    }

    private boolean nameExists(JsonArray array, String name, int ignoreIndex) {
        for (int i = 0; i < array.size(); i++) {
            if (i == ignoreIndex) continue;
            try {
                String n = CustomListActivity.stringOf(array.get(i).getAsJsonObject(), "name");
                if (name.equals(n)) return true;
            } catch (Exception ignored) {
            }
        }
        return false;
    }

    // ------------------------------------------------------------------ storage

    private JsonArray readArray() {
        java.io.File f = storeFile();
        if (!f.exists()) return new JsonArray();

        java.io.InputStreamReader reader = null;
        try {
            reader = new java.io.InputStreamReader(new java.io.FileInputStream(f), "UTF-8");
            com.google.gson.JsonElement parsed = new com.google.gson.JsonParser().parse(reader);
            if (parsed != null && parsed.isJsonArray()) return parsed.getAsJsonArray();
        } catch (Exception e) {
            return null;
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (Exception ignored) {
                }
            }
        }
        return null;
    }

    private boolean writeArray(JsonArray array) {
        java.io.OutputStreamWriter writer = null;
        try {
            writer = new java.io.OutputStreamWriter(
                    new java.io.FileOutputStream(storeFile()), "UTF-8");
            writer.write(new com.google.gson.Gson().toJson(array));
            writer.flush();
            return true;
        } catch (Exception e) {
            return false;
        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (Exception ignored) {
                }
            }
        }
    }

    private java.io.File storeFile() {
        java.io.File dir = new java.io.File("/storage/emulated/0/.blacklogics/system");
        if (!dir.exists()) dir.mkdirs();
        return new java.io.File(dir, CustomListActivity.fileNameFor(kind));
    }

    // ------------------------------------------------------------------ helpers

    private String iconNameOf(int resId) {
        if (resId == 0) return "";
        try {
            return getResources().getResourceEntryName(resId);
        } catch (Exception e) {
            return "";
        }
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }

    private void snack(String message) {
        Snackbar.make(root, message, Snackbar.LENGTH_LONG).show();
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    // ================================================================== model

    static class Row {
        final int kind;
        final String key;
        final String title;
        final boolean required;
        final boolean multiline;

        private Row(int kind, String key, String title, boolean required, boolean multiline) {
            this.kind = kind;
            this.key = key;
            this.title = title;
            this.required = required;
            this.multiline = multiline;
        }

        static Row head(String title) {
            return new Row(K_HEAD, null, title, false, false);
        }

        static Row text(String key, String title, boolean required, boolean multiline) {
            return new Row(K_TEXT, key, title, required, multiline);
        }

        static Row toggle(String key, String title) {
            return new Row(K_TOGGLE, key, title, false, false);
        }

        static Row icon() {
            return new Row(K_ICON, null, null, false, false);
        }
    }

    // ================================================================== adapter

    class RowAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

        @Override
        public int getItemViewType(int position) {
            return rows.get(position).kind;
        }

        @Override
        public int getItemCount() {
            return rows.size();
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            LayoutInflater inf = LayoutInflater.from(parent.getContext());
            if (viewType == K_TEXT) {
                return new TextHolder(inf.inflate(R.layout.cus_row_text_m3, parent, false));
            } else if (viewType == K_TOGGLE) {
                return new ToggleHolder(inf.inflate(R.layout.cus_row_toggle_m3, parent, false));
            } else if (viewType == K_ICON) {
                return new IconHolder(inf.inflate(R.layout.cus_row_icon_m3, parent, false));
            }
            return new HeadHolder(inf.inflate(R.layout.cus_row_head_m3, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            Row row = rows.get(position);

            if (holder instanceof TextHolder) {
                TextHolder h = (TextHolder) holder;
                final String key = row.key;
                final TextInputLayout til = h.til;

                if (h.watcher != null) h.input.removeTextChangedListener(h.watcher);

                til.setHint(row.title);
                til.setHelperText(null);
                til.setError(null);

                h.input.setInputType(InputType.TYPE_CLASS_TEXT
                        | (row.multiline ? InputType.TYPE_TEXT_FLAG_MULTI_LINE : 0));
                h.input.setSingleLine(!row.multiline);
                h.input.setMinLines(row.multiline ? 4 : 1);
                h.input.setGravity(row.multiline
                        ? (android.view.Gravity.TOP | android.view.Gravity.START)
                        : (android.view.Gravity.CENTER_VERTICAL | android.view.Gravity.START));

                String current = values.get(key);
                h.input.setText(current == null ? "" : current);

                h.watcher = new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int a, int b, int c) {
                    }

                    @Override
                    public void onTextChanged(CharSequence s, int a, int b, int c) {
                    }

                    @Override
                    public void afterTextChanged(Editable s) {
                        values.put(key, s == null ? "" : s.toString());
                        til.setError(null);
                        dirty = true;
                    }
                };
                h.input.addTextChangedListener(h.watcher);

            } else if (holder instanceof ToggleHolder) {
                ToggleHolder h = (ToggleHolder) holder;
                h.title.setText(row.title);
                h.toggle.setOnCheckedChangeListener(null);
                h.toggle.setChecked(enabled);
                h.toggle.setOnCheckedChangeListener(
                        new android.widget.CompoundButton.OnCheckedChangeListener() {
                            @Override
                            public void onCheckedChanged(android.widget.CompoundButton b,
                                                         boolean on) {
                                enabled = on;
                                dirty = true;
                            }
                        });

            } else if (holder instanceof IconHolder) {
                final IconHolder h = (IconHolder) holder;
                if (iconRes == 0) {
                    h.preview.setImageResource(R.drawable.ic_cus_icon);
                    h.subtitle.setText(R.string.cus_icon_none);
                } else {
                    try {
                        h.preview.setImageResource(iconRes);
                    } catch (Exception e) {
                        h.preview.setImageResource(R.drawable.ic_cus_icon);
                    }
                    h.subtitle.setText(iconName);
                }
                h.row.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        IconChooserDialog.show(CustomEditorActivity.this,
                                iconName, iconRes, new IconChooserDialog.OnIconPicked() {
                                    @Override
                                    public void onPicked(String name, int resId) {
                                        iconName = name;
                                        iconRes = resId;
                                        dirty = true;
                                        notifyDataSetChanged();
                                    }
                                });
                    }
                });

            } else if (holder instanceof HeadHolder) {
                ((HeadHolder) holder).title.setText(row.title);
            }
        }

        class HeadHolder extends RecyclerView.ViewHolder {
            final TextView title;

            HeadHolder(View v) {
                super(v);
                title = (TextView) v.findViewById(R.id.title);
            }
        }

        class TextHolder extends RecyclerView.ViewHolder {
            final TextInputLayout til;
            final TextInputEditText input;
            TextWatcher watcher;

            TextHolder(View v) {
                super(v);
                til = (TextInputLayout) v.findViewById(R.id.til);
                input = (TextInputEditText) v.findViewById(R.id.input);
            }
        }

        class ToggleHolder extends RecyclerView.ViewHolder {
            final TextView title;
            final MaterialSwitch toggle;

            ToggleHolder(View v) {
                super(v);
                title = (TextView) v.findViewById(R.id.title);
                toggle = (MaterialSwitch) v.findViewById(R.id.toggle);
            }
        }

        class IconHolder extends RecyclerView.ViewHolder {
            final View row;
            final ImageView preview;
            final TextView subtitle;

            IconHolder(View v) {
                super(v);
                row = v.findViewById(R.id.icon_row);
                preview = (ImageView) v.findViewById(R.id.icon_preview);
                subtitle = (TextView) v.findViewById(R.id.subtitle);
            }
        }
    }
}
