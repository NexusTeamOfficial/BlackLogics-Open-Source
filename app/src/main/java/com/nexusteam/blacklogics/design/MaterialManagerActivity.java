package com.nexusteam.blacklogics.design;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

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
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.color.DynamicColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import com.nexusteam.blacklogics.R;
import com.nexusteam.blacklogics.lib.language.LanguageManager;
import com.nexusteam.blacklogics.sdk.layouteditor.MaterialColorSync;
import com.nexusteam.blacklogics.sdk.layouteditor.MaterialThemeConfig;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Material Theme / Colors / Styles manager.
 *
 * Persists via MaterialThemeConfig → logic file (material_theme_data).
 * ResourceManager reads it with:
 *   resourceManager.setMaterialTheme(MaterialThemeConfig.load(scId));
 *
 * Intent extra: "sc_id"
 * Theme: @style/Theme.AppCompatManager (shared M3 DayNight chrome)
 */
public class MaterialManagerActivity extends AppCompatActivity {

    private static final boolean USE_DYNAMIC_COLORS = true;

    private String scId;
    private MaterialThemeConfig config;

    private CoordinatorLayout root;
    private AppBarLayout appBar;
    private MaterialToolbar toolbar;
    private RecyclerView recycler;
    private ExtendedFloatingActionButton fab;

    private SectionAdapter adapter;
    private boolean dirty = false;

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

        config = MaterialThemeConfig.load(scId);
        // Project never opened this screen before: start from the colours Project
        // Settings already saved, instead of the stock palette.
        if (!MaterialThemeConfig.hasSavedConfig(scId)) {
            MaterialColorSync.adoptProjectColors(scId, config);
        }

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat bars = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        bars.setAppearanceLightStatusBars(!night);
        bars.setAppearanceLightNavigationBars(!night);

        setContentView(R.layout.material_manager);

        root = findViewById(R.id.root);
        appBar = findViewById(R.id.app_bar);
        toolbar = findViewById(R.id.toolbar);
        recycler = findViewById(R.id.recycler);
        fab = findViewById(R.id.fab);

        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { goBack(); }
        });

        adapter = new SectionAdapter();
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);
        recycler.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override public void onScrolled(@NonNull RecyclerView rv, int dx, int dy) {
                if (dy > 4) fab.shrink();
                else if (dy < -4) fab.extend();
            }
        });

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
            @Override public void onClick(View v) { saveAndFinish(); }
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() { goBack(); }
        });

        rebuildList();
    }

    private void rebuildList() {
        List<Item> items = new ArrayList<Item>();

        items.add(Item.header(getString(R.string.mm_section_theme)));
        items.add(Item.toggle(getString(R.string.mm_enable), getString(R.string.mm_enable_hint),
                config.isEnabled(), new Item.ToggleListener() {
                    @Override public void onChanged(boolean on) {
                        config.setEnabled(on);
                        dirty = true;
                        rebuildList();
                    }
                }));

        items.add(Item.choice(getString(R.string.mm_family), config.getFamily(),
                new String[]{"material3", "material2"},
                new String[]{getString(R.string.mm_family_m3), getString(R.string.mm_family_m2)},
                new Item.ChoiceListener() {
                    @Override public void onChosen(String value) {
                        config.setFamily(value);
                        // auto-pick a sensible parent
                        if ("material3".equals(value)) {
                            config.setParentTheme("Theme.Material3.DayNight.NoActionBar");
                        } else {
                            config.setParentTheme("Theme.MaterialComponents.DayNight.NoActionBar");
                        }
                        dirty = true;
                        rebuildList();
                    }
                }));

        items.add(Item.choice(getString(R.string.mm_mode), config.getMode(),
                new String[]{"daynight", "light", "dark"},
                new String[]{getString(R.string.mm_mode_daynight), getString(R.string.mm_mode_light), getString(R.string.mm_mode_dark)},
                new Item.ChoiceListener() {
                    @Override public void onChosen(String value) {
                        config.setMode(value);
                        if (config.isUseDynamicColors()) {
                            config.syncDynamicParent();
                        } else {
                            syncParentFromMode();
                        }
                        dirty = true;
                        rebuildList();
                    }
                }));

        String[] parents = "material3".equals(config.getFamily())
                ? MaterialThemeConfig.MATERIAL3_PARENTS
                : MaterialThemeConfig.MATERIAL2_PARENTS;
        items.add(Item.dropdown(getString(R.string.mm_parent), config.getParentTheme(), parents,
                new Item.ChoiceListener() {
                    @Override public void onChosen(String value) {
                        config.setParentTheme(value);
                        dirty = true;
                        rebuildList();
                    }
                }));

        items.add(Item.toggle(getString(R.string.mm_dynamic), getString(R.string.mm_dynamic_hint),
                config.isUseDynamicColors(), new Item.ToggleListener() {
                    @Override public void onChanged(boolean on) {
                        config.setUseDynamicColors(on);
                        if (on) config.syncDynamicParent();
                        dirty = true;
                        rebuildList();
                    }
                }));

        // ---- Color attributes (XML me hex ki jagah ?attr/...) ----
        // ON: layout XML me har colour theme attribute ban jata hai, to light / dark / DayNight
        // apne aap sahi colour deta hai. OFF: purana behaviour, hex colours.
        items.add(Item.toggle(tr("mcg_attr_title", "Color attributes"),
                config.isColorAttrs()
                        ? tr("mcg_attr_on", "ON — layout XML uses theme attributes such as ?attr/colorPrimary, so light and dark mode both work")
                        : tr("mcg_attr_off", "OFF — layout XML uses fixed hex colors (#FF6750A4)"),
                config.isColorAttrs(), new Item.ToggleListener() {
                    @Override public void onChanged(boolean on) {
                        config.setColorAttrs(on);
                        // Turant asar: generator file save ka intezaar na kare.
                        try {
                            com.nexusteam.blacklogics.sdk.layouteditor.MaterialColorAttrs
                                    .setEnabledOverride(Boolean.valueOf(on));
                        } catch (Throwable ignored) {}
                        // Turant save: user save kiye bina back aaye to bhi setting na jaye.
                        try {
                            config.save(scId);
                        } catch (Throwable ignored) {}
                        dirty = true;
                        rebuildList();
                    }
                }));

        // ---- Colour guide (alag screen: kis attribute ke liye kaunsa role) ----
        items.add(Item.action(tr("mcg_title", "Color guide"),
                tr("mcg_guide_sub", "Which Material attribute to use for each widget and attribute, with live swatches"),
                new Runnable() {
                    @Override public void run() {
                        try {
                            android.content.Intent i = new android.content.Intent(
                                    MaterialManagerActivity.this,
                                    com.nexusteam.blacklogics.design.MaterialColorGuideActivity.class);
                            i.putExtra("sc_id", scId);
                            startActivity(i);
                        } catch (Throwable t) {
                            Toast.makeText(MaterialManagerActivity.this,
                                    "Could not open the guide screen: " + t,
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                }));

        // ---- Seed & palette ----
        items.add(Item.header(getString(R.string.mm_section_seed)));
        items.add(Item.color(getString(R.string.mm_seed_color), config.getSeedColor(),
                new Item.ColorListener() {
                    @Override public void onEdit(String name, String current) {
                        showSeedColorDialog(current);
                    }
                }));
        items.add(Item.action(getString(R.string.mm_generate_from_seed),
                getString(R.string.mm_generate_from_seed_hint),
                new Runnable() {
                    @Override public void run() {
                        config.generateFromSeed();
                        dirty = true;
                        rebuildList();
                        Snackbar.make(root, R.string.mm_palette_generated, Snackbar.LENGTH_SHORT).show();
                    }
                }));
        items.add(Item.action(getString(R.string.mm_random_seed),
                getString(R.string.mm_random_seed_hint),
                new Runnable() {
                    @Override public void run() {
                        config.randomSeed();
                        dirty = true;
                        rebuildList();
                        Snackbar.make(root,
                                getString(R.string.mm_random_seed_done, config.getSeedColor()),
                                Snackbar.LENGTH_SHORT).show();
                    }
                }));

        // ---- Colors ----
        items.add(Item.header(getString(R.string.mm_section_colors)));
        items.add(Item.action(getString(R.string.mm_reset_colors), getString(R.string.mm_reset_colors_hint),
                new Runnable() {
                    @Override public void run() {
                        config.setSeedColor("#FF6750A4");
                        config.setColors(MaterialThemeConfig.DEFAULT_M3_COLORS);
                        config.syncAliases();
                        dirty = true;
                        rebuildList();
                        Snackbar.make(root, R.string.mm_colors_reset, Snackbar.LENGTH_SHORT).show();
                    }
                }));

        for (Map.Entry<String, String> e : config.getColors().entrySet()) {
            final String key = e.getKey();
            final String val = e.getValue();
            items.add(Item.color(key, val, new Item.ColorListener() {
                @Override public void onEdit(String name, String current) {
                    showColorDialog(name, current);
                }
            }));
        }

        items.add(Item.action(getString(R.string.mm_add_color), getString(R.string.mm_add_color_hint),
                new Runnable() {
                    @Override public void run() { showAddColorDialog(); }
                }));

        // ---- Custom styles ----
        items.add(Item.header(getString(R.string.mm_section_styles)));
        if (config.getCustomStyles().isEmpty()) {
            items.add(Item.info(getString(R.string.mm_no_styles)));
        } else {
            for (Map.Entry<String, String> e : config.getCustomStyles().entrySet()) {
                final String name = e.getKey();
                final String parent = e.getValue();
                items.add(Item.style(name, parent, new Item.StyleListener() {
                    @Override public void onEdit(String n, String p) {
                        showStyleDialog(n, p);
                    }
                    @Override public void onDelete(String n) {
                        config.removeCustomStyle(n);
                        dirty = true;
                        rebuildList();
                    }
                }));
            }
        }
        items.add(Item.action(getString(R.string.mm_add_style), getString(R.string.mm_add_style_hint),
                new Runnable() {
                    @Override public void run() { showStyleDialog(null, null); }
                }));

        adapter.setItems(items);
    }

    private void syncParentFromMode() {
        boolean m3 = "material3".equals(config.getFamily());
        String mode = config.getMode();
        if (m3) {
            if ("light".equals(mode)) config.setParentTheme("Theme.Material3.Light.NoActionBar");
            else if ("dark".equals(mode)) config.setParentTheme("Theme.Material3.Dark.NoActionBar");
            else config.setParentTheme("Theme.Material3.DayNight.NoActionBar");
        } else {
            if ("light".equals(mode)) config.setParentTheme("Theme.MaterialComponents.Light.NoActionBar");
            else if ("dark".equals(mode)) config.setParentTheme("Theme.MaterialComponents.Dark.NoActionBar");
            else config.setParentTheme("Theme.MaterialComponents.DayNight.NoActionBar");
        }
    }

    // ------------------------------------------------------------------ dialogs

    private void showSeedColorDialog(String current) {
        View body = LayoutInflater.from(this).inflate(R.layout.material_manager_dialog_color, null);
        final TextInputEditText input = body.findViewById(R.id.input_value);
        final View preview = body.findViewById(R.id.color_preview);
        input.setText(current == null ? "" : current);
        updatePreview(preview, current);

        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) {
                updatePreview(preview, s == null ? "" : s.toString());
            }
        });

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.mm_seed_color)
                .setView(body)
                .setNegativeButton(R.string.mm_cancel, null)
                .setPositiveButton(R.string.mm_apply_seed, new android.content.DialogInterface.OnClickListener() {
                    @Override public void onClick(android.content.DialogInterface d, int w) {
                        String v = input.getText() == null ? "" : input.getText().toString().trim();
                        if (v.isEmpty()) return;
                        config.setSeedColor(v);
                        config.generateFromSeed();
                        dirty = true;
                        rebuildList();
                        Snackbar.make(root, R.string.mm_palette_generated, Snackbar.LENGTH_SHORT).show();
                    }
                })
                .setNeutralButton(R.string.mm_set_seed_only, new android.content.DialogInterface.OnClickListener() {
                    @Override public void onClick(android.content.DialogInterface d, int w) {
                        String v = input.getText() == null ? "" : input.getText().toString().trim();
                        if (v.isEmpty()) return;
                        config.setSeedColor(v);
                        dirty = true;
                        rebuildList();
                    }
                })
                .show();
    }

    private void showColorDialog(final String name, String current) {
        View body = LayoutInflater.from(this).inflate(R.layout.material_manager_dialog_color, null);
        final TextInputEditText input = body.findViewById(R.id.input_value);
        final View preview = body.findViewById(R.id.color_preview);
        input.setText(current == null ? "" : current);
        updatePreview(preview, current);

        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) {
                updatePreview(preview, s == null ? "" : s.toString());
            }
        });

        new MaterialAlertDialogBuilder(this)
                .setTitle(name)
                .setView(body)
                .setNegativeButton(R.string.mm_cancel, null)
                .setPositiveButton(R.string.mm_save, new android.content.DialogInterface.OnClickListener() {
                    @Override public void onClick(android.content.DialogInterface d, int w) {
                        String v = input.getText() == null ? "" : input.getText().toString().trim();
                        if (v.isEmpty()) return;
                        config.setColorSynced(name, v);
                        dirty = true;
                        rebuildList();
                    }
                })
                .setNeutralButton(R.string.mm_delete, new android.content.DialogInterface.OnClickListener() {
                    @Override public void onClick(android.content.DialogInterface d, int w) {
                        config.removeColor(name);
                        dirty = true;
                        rebuildList();
                    }
                })
                .show();
    }

    private void showAddColorDialog() {
        View body = LayoutInflater.from(this).inflate(R.layout.material_manager_dialog_color_add, null);
        final TextInputEditText nameIn = body.findViewById(R.id.input_name);
        final TextInputEditText valueIn = body.findViewById(R.id.input_value);
        final View preview = body.findViewById(R.id.color_preview);

        valueIn.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) {
                updatePreview(preview, s == null ? "" : s.toString());
            }
        });

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.mm_add_color)
                .setView(body)
                .setNegativeButton(R.string.mm_cancel, null)
                .setPositiveButton(R.string.mm_add, new android.content.DialogInterface.OnClickListener() {
                    @Override public void onClick(android.content.DialogInterface d, int w) {
                        String n = nameIn.getText() == null ? "" : nameIn.getText().toString().trim();
                        String v = valueIn.getText() == null ? "" : valueIn.getText().toString().trim();
                        if (n.isEmpty() || v.isEmpty()) {
                            Toast.makeText(MaterialManagerActivity.this, R.string.mm_error_color, Toast.LENGTH_SHORT).show();
                            return;
                        }
                        if (!n.startsWith("color")) n = "color" + Character.toUpperCase(n.charAt(0)) + (n.length() > 1 ? n.substring(1) : "");
                        config.setColorSynced(n, v);
                        dirty = true;
                        rebuildList();
                    }
                })
                .show();
    }

    private void showStyleDialog(final String existingName, String existingParent) {
        View body = LayoutInflater.from(this).inflate(R.layout.material_manager_dialog_style, null);
        final TextInputEditText nameIn = body.findViewById(R.id.input_name);
        final TextInputEditText parentIn = body.findViewById(R.id.input_parent);
        if (existingName != null) {
            nameIn.setText(existingName);
            nameIn.setEnabled(false);
        }
        if (existingParent != null) parentIn.setText(existingParent);

        new MaterialAlertDialogBuilder(this)
                .setTitle(existingName == null ? R.string.mm_add_style : R.string.mm_edit_style)
                .setView(body)
                .setNegativeButton(R.string.mm_cancel, null)
                .setPositiveButton(R.string.mm_save, new android.content.DialogInterface.OnClickListener() {
                    @Override public void onClick(android.content.DialogInterface d, int w) {
                        String n = nameIn.getText() == null ? "" : nameIn.getText().toString().trim();
                        String p = parentIn.getText() == null ? "" : parentIn.getText().toString().trim();
                        if (n.isEmpty() || p.isEmpty()) {
                            Toast.makeText(MaterialManagerActivity.this, R.string.mm_error_style, Toast.LENGTH_SHORT).show();
                            return;
                        }
                        config.setCustomStyle(n, p);
                        dirty = true;
                        rebuildList();
                    }
                })
                .show();
    }

    private void updatePreview(View preview, String hex) {
        if (preview == null) return;
        try {
            String c = hex == null ? "" : hex.trim();
            if (!c.startsWith("#")) c = "#" + c;
            if (c.length() == 7) c = "#FF" + c.substring(1);
            int color = Color.parseColor(c);
            GradientDrawable gd = new GradientDrawable();
            gd.setShape(GradientDrawable.OVAL);
            gd.setColor(color);
            gd.setStroke(dp(1), 0x33000000);
            preview.setBackground(gd);
        } catch (Exception e) {
            preview.setBackgroundColor(0x00000000);
        }
    }

    // ------------------------------------------------------------------ save / back

    private void saveAndFinish() {
        // One write path: palette -> material_theme_data + resource_data + the
        // project's five theme colours, so Project Settings and colors.xml match.
        config.save(scId, this);
        // XML generator colour cache (toggle / palette) turant naye values padhe.
        try {
            com.nexusteam.blacklogics.sdk.layouteditor.MaterialColorAttrs.invalidate();
        } catch (Throwable ignored) {}
        dirty = false;
        Snackbar.make(root, R.string.mm_saved, Snackbar.LENGTH_SHORT).show();
        // brief delay so user sees the snackbar, then finish
        root.postDelayed(new Runnable() {
            @Override public void run() { finish(); }
        }, 400);
    }

    private void goBack() {
        if (!dirty) {
            finish();
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.mm_discard_title)
                .setMessage(R.string.mm_discard_msg)
                .setNegativeButton(R.string.mm_cancel, null)
                .setPositiveButton(R.string.mm_discard, new android.content.DialogInterface.OnClickListener() {
                    @Override public void onClick(android.content.DialogInterface d, int w) {
                        finish();
                    }
                })
                .setNeutralButton(R.string.mm_save, new android.content.DialogInterface.OnClickListener() {
                    @Override public void onClick(android.content.DialogInterface d, int w) {
                        saveAndFinish();
                    }
                })
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.material_manager_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_reset) {
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.mm_reset_title)
                    .setMessage(R.string.mm_reset_msg)
                    .setNegativeButton(R.string.mm_cancel, null)
                    .setPositiveButton(R.string.mm_reset, new android.content.DialogInterface.OnClickListener() {
                        @Override public void onClick(android.content.DialogInterface d, int w) {
                            config.resetToDefaults();
                            dirty = true;
                            rebuildList();
                        }
                    })
                    .show();
            return true;
        }
        if (id == R.id.action_save) {
            saveAndFinish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Looks a guide string up in the current language (values-xx/strings_guide.xml).
     * Missing key -> English fallback, so the screen never breaks without translations.
     */
    private String tr(String key, String fallback) {
        try {
            int id = getResources().getIdentifier(key, "string", getPackageName());
            if (id != 0) {
                String s = getString(id);
                if (s != null && s.trim().length() > 0) return s;
            }
        } catch (Throwable ignored) {
        }
        return fallback;
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    // ================================================================== models

    static class Item {
        enum Kind { HEADER, TOGGLE, CHOICE, DROPDOWN, COLOR, STYLE, ACTION, INFO }
        final Kind kind;
        final String title;
        final String subtitle;
        final String value;
        final boolean checked;
        final String[] values;
        final String[] labels;
        final ToggleListener toggleListener;
        final ChoiceListener choiceListener;
        final ColorListener colorListener;
        final StyleListener styleListener;
        final Runnable action;

        private Item(Kind k, String t, String s, String v, boolean c,
                     String[] vals, String[] labs,
                     ToggleListener tl, ChoiceListener cl, ColorListener col, StyleListener sl, Runnable a) {
            kind = k; title = t; subtitle = s; value = v; checked = c;
            values = vals; labels = labs;
            toggleListener = tl; choiceListener = cl; colorListener = col; styleListener = sl; action = a;
        }

        static Item header(String t) {
            return new Item(Kind.HEADER, t, null, null, false, null, null, null, null, null, null, null);
        }
        static Item info(String t) {
            return new Item(Kind.INFO, t, null, null, false, null, null, null, null, null, null, null);
        }
        static Item toggle(String t, String s, boolean on, ToggleListener l) {
            return new Item(Kind.TOGGLE, t, s, null, on, null, null, l, null, null, null, null);
        }
        static Item choice(String t, String current, String[] vals, String[] labs, ChoiceListener l) {
            return new Item(Kind.CHOICE, t, null, current, false, vals, labs, null, l, null, null, null);
        }
        static Item dropdown(String t, String current, String[] vals, ChoiceListener l) {
            return new Item(Kind.DROPDOWN, t, null, current, false, vals, vals, null, l, null, null, null);
        }
        static Item color(String name, String hex, ColorListener l) {
            return new Item(Kind.COLOR, name, hex, hex, false, null, null, null, null, l, null, null);
        }
        static Item style(String name, String parent, StyleListener l) {
            return new Item(Kind.STYLE, name, parent, parent, false, null, null, null, null, null, l, null);
        }
        static Item action(String t, String s, Runnable r) {
            return new Item(Kind.ACTION, t, s, null, false, null, null, null, null, null, null, r);
        }

        interface ToggleListener { void onChanged(boolean on); }
        interface ChoiceListener { void onChosen(String value); }
        interface ColorListener { void onEdit(String name, String current); }
        interface StyleListener { void onEdit(String name, String parent); void onDelete(String name); }
    }

    // ================================================================== adapter

    class SectionAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
        private List<Item> items = new ArrayList<Item>();

        void setItems(List<Item> list) {
            items = list != null ? list : new ArrayList<Item>();
            notifyDataSetChanged();
        }

        @Override public int getItemViewType(int position) {
            return items.get(position).kind.ordinal();
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            LayoutInflater inf = LayoutInflater.from(parent.getContext());
            Item.Kind k = Item.Kind.values()[viewType];
            switch (k) {
                case HEADER:
                    return new SimpleHolder(inf.inflate(R.layout.material_manager_item_header, parent, false));
                case TOGGLE:
                    return new ToggleHolder(inf.inflate(R.layout.material_manager_item_toggle, parent, false));
                case CHOICE:
                    return new ChoiceHolder(inf.inflate(R.layout.material_manager_item_choice, parent, false));
                case DROPDOWN:
                    return new DropdownHolder(inf.inflate(R.layout.material_manager_item_dropdown, parent, false));
                case COLOR:
                    return new ColorHolder(inf.inflate(R.layout.material_manager_item_color, parent, false));
                case STYLE:
                    return new StyleHolder(inf.inflate(R.layout.material_manager_item_style, parent, false));
                case ACTION:
                    return new ActionHolder(inf.inflate(R.layout.material_manager_item_action, parent, false));
                case INFO:
                default:
                    return new SimpleHolder(inf.inflate(R.layout.material_manager_item_info, parent, false));
            }
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            final Item item = items.get(position);
            if (holder instanceof ToggleHolder) {
                ToggleHolder h = (ToggleHolder) holder;
                h.title.setText(item.title);
                h.sub.setText(item.subtitle);
                h.sw.setOnCheckedChangeListener(null);
                h.sw.setChecked(item.checked);
                h.sw.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
                    @Override public void onCheckedChanged(android.widget.CompoundButton b, boolean on) {
                        if (item.toggleListener != null) item.toggleListener.onChanged(on);
                    }
                });
            } else if (holder instanceof ChoiceHolder) {
                ChoiceHolder h = (ChoiceHolder) holder;
                h.title.setText(item.title);
                h.group.removeAllViews();
                for (int i = 0; i < item.values.length; i++) {
                    final String val = item.values[i];
                    MaterialButton btn = new MaterialButton(MaterialManagerActivity.this, null,
                            com.google.android.material.R.attr.materialButtonOutlinedStyle);
                    btn.setText(item.labels[i]);
                    btn.setCheckable(true);
                    btn.setChecked(val.equals(item.value));
                    btn.setOnClickListener(new View.OnClickListener() {
                        @Override public void onClick(View v) {
                            if (item.choiceListener != null) item.choiceListener.onChosen(val);
                        }
                    });
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    lp.setMargins(0, 0, dp(8), 0);
                    h.group.addView(btn, lp);
                }
            } else if (holder instanceof DropdownHolder) {
                DropdownHolder h = (DropdownHolder) holder;
                h.til.setHint(item.title);
                ArrayAdapter<String> ad = new ArrayAdapter<String>(MaterialManagerActivity.this,
                        android.R.layout.simple_list_item_1, item.values);
                h.auto.setAdapter(ad);
                h.auto.setText(item.value == null ? "" : item.value, false);
                h.auto.setOnItemClickListener(new android.widget.AdapterView.OnItemClickListener() {
                    @Override public void onItemClick(android.widget.AdapterView<?> p, View v, int pos, long id) {
                        if (item.choiceListener != null) item.choiceListener.onChosen(item.values[pos]);
                    }
                });
            } else if (holder instanceof ColorHolder) {
                ColorHolder h = (ColorHolder) holder;
                h.title.setText(item.title);
                h.sub.setText(item.subtitle);
                updatePreview(h.swatch, item.value);
                h.itemView.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        if (item.colorListener != null) item.colorListener.onEdit(item.title, item.value);
                    }
                });
            } else if (holder instanceof StyleHolder) {
                StyleHolder h = (StyleHolder) holder;
                h.title.setText(item.title);
                h.sub.setText(item.subtitle);
                h.itemView.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        if (item.styleListener != null) item.styleListener.onEdit(item.title, item.subtitle);
                    }
                });
                h.delete.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        if (item.styleListener != null) item.styleListener.onDelete(item.title);
                    }
                });
            } else if (holder instanceof ActionHolder) {
                ActionHolder h = (ActionHolder) holder;
                h.title.setText(item.title);
                h.sub.setText(item.subtitle);
                h.itemView.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        if (item.action != null) item.action.run();
                    }
                });
            } else if (holder instanceof SimpleHolder) {
                SimpleHolder h = (SimpleHolder) holder;
                h.title.setText(item.title);
            }
        }

        @Override public int getItemCount() { return items.size(); }

        class SimpleHolder extends RecyclerView.ViewHolder {
            final TextView title;
            SimpleHolder(View v) { super(v); title = v.findViewById(R.id.title); }
        }
        class ToggleHolder extends RecyclerView.ViewHolder {
            final TextView title, sub;
            final MaterialSwitch sw;
            ToggleHolder(View v) {
                super(v);
                title = v.findViewById(R.id.title);
                sub = v.findViewById(R.id.subtitle);
                sw = v.findViewById(R.id.toggle);
            }
        }
        class ChoiceHolder extends RecyclerView.ViewHolder {
            final TextView title;
            final LinearLayout group;
            ChoiceHolder(View v) {
                super(v);
                title = v.findViewById(R.id.title);
                group = v.findViewById(R.id.button_group);
            }
        }
        class DropdownHolder extends RecyclerView.ViewHolder {
            final TextInputLayout til;
            final MaterialAutoCompleteTextView auto;
            DropdownHolder(View v) {
                super(v);
                til = v.findViewById(R.id.til);
                auto = v.findViewById(R.id.auto);
            }
        }
        class ColorHolder extends RecyclerView.ViewHolder {
            final TextView title, sub;
            final View swatch;
            ColorHolder(View v) {
                super(v);
                title = v.findViewById(R.id.title);
                sub = v.findViewById(R.id.subtitle);
                swatch = v.findViewById(R.id.swatch);
            }
        }
        class StyleHolder extends RecyclerView.ViewHolder {
            final TextView title, sub;
            final ImageView delete;
            StyleHolder(View v) {
                super(v);
                title = v.findViewById(R.id.title);
                sub = v.findViewById(R.id.subtitle);
                delete = v.findViewById(R.id.delete);
            }
        }
        class ActionHolder extends RecyclerView.ViewHolder {
            final TextView title, sub;
            ActionHolder(View v) {
                super(v);
                title = v.findViewById(R.id.title);
                sub = v.findViewById(R.id.subtitle);
            }
        }
    }
}
