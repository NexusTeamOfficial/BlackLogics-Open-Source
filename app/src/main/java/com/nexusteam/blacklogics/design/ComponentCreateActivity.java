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
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import com.nexusteam.blacklogics.R;
import com.nexusteam.blacklogics.lib.language.LanguageManager;
import com.nexusteam.internal.beans.ComponentBean;
import com.nexusteam.internal.manager.ComponentManager;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Creates a custom component and writes it to the same store ComponentManager reads:
 *
 *   /storage/emulated/0/.blacklogics/system/component.json
 *
 * JSON shape (one array entry per custom component):
 *   id, name, description, imports, additionalVar, defineAdditionalVar,
 *   icon (drawable res id as a string), typeName, class, buildClass, url
 *
 * Theme: Material 3 DayNight, dynamic colour, edge-to-edge.
 */
public class ComponentCreateActivity extends AppCompatActivity {

    private static final boolean USE_DYNAMIC_COLORS = true;

    /** Same file ComponentManager.loadCustomComponentsFromJson() reads. */
    private static final String SYSTEM_DIR = "/storage/emulated/0/.blacklogics/system";
    private static final String COMPONENT_FILE = "component.json";

    /** ComponentManager falls back to 100 + index, so start above that. */
    private static final int FIRST_CUSTOM_ID = 100;

    private static final int K_HEAD = 0;
    private static final int K_TEXT = 1;
    private static final int K_ICON = 2;

    private final Map<String, String> values = new LinkedHashMap<String, String>();
    private final List<Row> rows = new ArrayList<Row>();

    private int iconRes = 0;
    private String iconName = "";
    private boolean dirty = false;

    /** >= 0 when editing an existing entry instead of creating one. */
    private int editId = -1;

    private CoordinatorLayout root;
    private AppBarLayout appBar;
    private RecyclerView recycler;
    private ExtendedFloatingActionButton fab;
    private RowAdapter adapter;

    // ------------------------------------------------------------------ lifecycle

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

        setContentView(R.layout.cmp_create_m3);

        root = (CoordinatorLayout) findViewById(R.id.root);
        appBar = (AppBarLayout) findViewById(R.id.app_bar);
        recycler = (RecyclerView) findViewById(R.id.recycler);
        fab = (ExtendedFloatingActionButton) findViewById(R.id.fab);

        MaterialToolbar toolbar = (MaterialToolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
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
                recycler.setPadding(dp(16) + sb.left, dp(8), dp(16) + sb.right, dp(96) + sb.bottom);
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

        editId = getIntent().getIntExtra("edit_id", -1);
        if (editId >= 0) {
            loadEntryForEdit();
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle(R.string.mcm_edit_title);
            }
        }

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
                .setTitle(R.string.mcm_discard_title)
                .setMessage(R.string.mcm_discard_msg)
                .setNegativeButton(R.string.common_word_cancel, null)
                .setNeutralButton(R.string.common_word_save, new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface d, int w) {
                        saveAndFinish();
                    }
                })
                .setPositiveButton(R.string.mcm_discard, new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface d, int w) {
                        finish();
                    }
                })
                .show();
    }

    // ------------------------------------------------------------------ rows

    private void buildRows() {
        rows.clear();

        rows.add(Row.head(getString(R.string.mcm_head_basic)));
        rows.add(Row.text("name", getString(R.string.mcm_hint_name),
                getString(R.string.mcm_helper_name), InputType.TYPE_CLASS_TEXT, true));
        rows.add(Row.text("typeName", getString(R.string.mcm_hint_type),
                getString(R.string.mcm_helper_type), InputType.TYPE_CLASS_TEXT, true));
        rows.add(Row.icon());

        rows.add(Row.head(getString(R.string.mcm_head_code)));
        rows.add(Row.text("class", getString(R.string.mcm_hint_class),
                getString(R.string.mcm_helper_class), InputType.TYPE_CLASS_TEXT, true));
        rows.add(Row.text("buildClass", getString(R.string.mcm_hint_build),
                getString(R.string.mcm_note_code), InputType.TYPE_CLASS_TEXT, false));
        rows.add(Row.text("imports", getString(R.string.mcm_hint_imports), null,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE, false));
        rows.add(Row.text("additionalVar", getString(R.string.mcm_hint_addvar), null,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE, false));
        rows.add(Row.text("defineAdditionalVar", getString(R.string.mcm_hint_defvar), null,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE, false));

        rows.add(Row.head(getString(R.string.mcm_head_meta)));
        rows.add(Row.text("description", getString(R.string.mcm_hint_desc), null,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE, false));
        rows.add(Row.text("url", getString(R.string.mcm_hint_url), null,
                InputType.TYPE_TEXT_VARIATION_URI, false));
    }

    // ------------------------------------------------------------------ save

    private void saveAndFinish() {
        String name = trim(values.get("name"));
        String typeName = trim(values.get("typeName"));
        String className = trim(values.get("class"));

        if (name.length() == 0) {
            snack(getString(R.string.mcm_error_name));
            return;
        }
        if (typeName.length() == 0) {
            snack(getString(R.string.mcm_error_type));
            return;
        }
        if (!typeName.matches("[A-Za-z_][A-Za-z0-9_]*")) {
            snack(getString(R.string.mcm_error_fmt));
            return;
        }
        if (className.length() == 0) {
            snack(getString(R.string.mcm_error_class));
            return;
        }

        JsonArray existing = readComponentArray();
        if (existing == null) {
            snack(getString(R.string.mcm_save_fail));
            return;
        }
        if (typeNameExists(existing, typeName, name, editId)) {
            snack(getString(R.string.mcm_dup_type));
            return;
        }

        JsonObject entry;
        if (editId >= 0) {
            int index = indexOfId(existing, editId);
            if (index < 0) {
                snack(getString(R.string.mcm_save_fail));
                return;
            }
            entry = existing.get(index).getAsJsonObject();
        } else {
            entry = new JsonObject();
            entry.addProperty("id", nextId(existing));
            existing.add(entry);
        }

        entry.addProperty("name", name);
        entry.addProperty("typeName", typeName);
        entry.addProperty("class", className);
        entry.addProperty("buildClass", trim(values.get("buildClass")));
        entry.addProperty("description", trim(values.get("description")));
        entry.addProperty("url", trim(values.get("url")));
        entry.addProperty("imports", trim(values.get("imports")));
        entry.addProperty("additionalVar", trim(values.get("additionalVar")));
        entry.addProperty("defineAdditionalVar", trim(values.get("defineAdditionalVar")));
        entry.addProperty("icon", String.valueOf(iconRes == 0
                ? R.drawable.widget_module
                : iconRes));

        if (!writeComponentArray(existing)) {
            snack(getString(R.string.mcm_save_fail));
            return;
        }

        ComponentManager.refreshCachedCustomComponents();

        dirty = false;
        setResult(RESULT_OK);
        Snackbar.make(root, R.string.mcm_saved, Snackbar.LENGTH_SHORT).show();
        root.postDelayed(new Runnable() {
            @Override
            public void run() {
                finish();
            }
        }, 400);
    }

    // ------------------------------------------------------------------ storage

    private File componentFile() {
        File dir = new File(SYSTEM_DIR);
        if (!dir.exists()) dir.mkdirs();
        return new File(dir, COMPONENT_FILE);
    }

    /** Returns the current array, an empty one if the file is absent, null if unreadable. */
    private JsonArray readComponentArray() {
        File f = componentFile();
        if (!f.exists()) return new JsonArray();

        InputStreamReader reader = null;
        try {
            reader = new InputStreamReader(new FileInputStream(f), "UTF-8");
            JsonElement parsed = new JsonParser().parse(reader);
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

    private boolean writeComponentArray(JsonArray array) {
        OutputStreamWriter writer = null;
        try {
            writer = new OutputStreamWriter(new FileOutputStream(componentFile()), "UTF-8");
            writer.write(new Gson().toJson(array));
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

    private int nextId(JsonArray array) {
        Set<Integer> used = new HashSet<Integer>();
        for (int i = 0; i < array.size(); i++) {
            try {
                JsonObject o = array.get(i).getAsJsonObject();
                if (o.has("id") && !o.get("id").isJsonNull()) {
                    used.add(o.get("id").getAsInt());
                }
            } catch (Exception ignored) {
            }
        }
        int id = FIRST_CUSTOM_ID;
        while (used.contains(id) || ComponentBean.isBuiltIn(id)) id++;
        return id;
    }

    /** ComponentManager matches a custom component by typeName OR name. */
    private boolean typeNameExists(JsonArray array, String typeName, String name, int ignoreId) {
        for (int i = 0; i < array.size(); i++) {
            try {
                JsonObject o = array.get(i).getAsJsonObject();
                if (ignoreId >= 0 && intOf(o, "id", -1) == ignoreId) continue;
                String t = o.has("typeName") && !o.get("typeName").isJsonNull()
                        ? o.get("typeName").getAsString() : "";
                String n = o.has("name") && !o.get("name").isJsonNull()
                        ? o.get("name").getAsString() : "";
                if (typeName.equals(t) || typeName.equals(n) || name.equals(n)) return true;
            } catch (Exception ignored) {
            }
        }
        return false;
    }

    private int indexOfId(JsonArray array, int id) {
        for (int i = 0; i < array.size(); i++) {
            try {
                if (intOf(array.get(i).getAsJsonObject(), "id", -1) == id) return i;
            } catch (Exception ignored) {
            }
        }
        return -1;
    }

    private static int intOf(JsonObject o, String key, int def) {
        try {
            if (o.has(key) && !o.get(key).isJsonNull()) return o.get(key).getAsInt();
        } catch (Exception ignored) {
        }
        return def;
    }

    private static String stringOf(JsonObject o, String key) {
        try {
            if (o.has(key) && !o.get(key).isJsonNull()) return o.get(key).getAsString();
        } catch (Exception ignored) {
        }
        return "";
    }

    /** Prefills every field from the entry being edited. */
    private void loadEntryForEdit() {
        JsonArray array = readComponentArray();
        if (array == null) return;

        int index = indexOfId(array, editId);
        if (index < 0) return;

        JsonObject o;
        try {
            o = array.get(index).getAsJsonObject();
        } catch (Exception e) {
            return;
        }

        values.put("name", stringOf(o, "name"));
        values.put("typeName", stringOf(o, "typeName"));
        values.put("class", stringOf(o, "class"));
        values.put("buildClass", stringOf(o, "buildClass"));
        values.put("description", stringOf(o, "description"));
        values.put("url", stringOf(o, "url"));
        values.put("imports", stringOf(o, "imports"));
        values.put("additionalVar", stringOf(o, "additionalVar"));
        values.put("defineAdditionalVar", stringOf(o, "defineAdditionalVar"));

        iconRes = intOf(o, "icon", 0);
        iconName = iconNameOf(iconRes);
    }

    private String iconNameOf(int resId) {
        if (resId == 0) return "";
        try {
            return getResources().getResourceEntryName(resId);
        } catch (Exception e) {
            return "";
        }
    }

    // ------------------------------------------------------------------ helpers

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
        final String helper;
        final int inputType;
        final boolean required;

        private Row(int kind, String key, String title, String helper,
                    int inputType, boolean required) {
            this.kind = kind;
            this.key = key;
            this.title = title;
            this.helper = helper;
            this.inputType = inputType;
            this.required = required;
        }

        static Row head(String title) {
            return new Row(K_HEAD, null, title, null, 0, false);
        }

        static Row text(String key, String title, String helper, int inputType, boolean required) {
            return new Row(K_TEXT, key, title, helper, inputType, required);
        }

        static Row icon() {
            return new Row(K_ICON, null, null, null, 0, false);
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
            switch (viewType) {
                case K_TEXT:
                    return new TextHolder(inf.inflate(R.layout.cmp_row_text_m3, parent, false));
                case K_ICON:
                    return new IconHolder(inf.inflate(R.layout.cmp_row_icon_m3, parent, false));
                case K_HEAD:
                    return new HeadHolder(inf.inflate(R.layout.cmp_row_head_m3, parent, false));
                default:
                    return new HeadHolder(inf.inflate(R.layout.cmp_row_head_m3, parent, false));
            }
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
                til.setHelperText(row.helper);
                til.setError(null);

                boolean multiline = (row.inputType & InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0;
                h.input.setInputType(row.inputType);
                h.input.setSingleLine(!multiline);
                if (multiline) {
                    h.input.setMinLines(3);
                    h.input.setGravity(android.view.Gravity.TOP | android.view.Gravity.START);
                } else {
                    h.input.setMinLines(1);
                }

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

            } else if (holder instanceof IconHolder) {
                final IconHolder h = (IconHolder) holder;
                if (iconRes == 0) {
                    h.preview.setImageResource(R.drawable.ic_cmp_icon);
                    h.subtitle.setText(R.string.mcm_icon_none);
                } else {
                    try {
                        h.preview.setImageResource(iconRes);
                    } catch (Exception e) {
                        h.preview.setImageResource(R.drawable.ic_cmp_icon);
                    }
                    h.subtitle.setText(iconName);
                }
                h.row.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        IconChooserDialog.show(ComponentCreateActivity.this,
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
