package com.nexusteam.blacklogics.design;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import com.nexusteam.blacklogics.R;
import com.nexusteam.blacklogics.sdk.layouteditor.MaterialColorAttrs;
import com.nexusteam.blacklogics.sdk.layouteditor.MaterialThemeConfig;
import com.nexusteam.internal.ResourceResolver;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Color guide — "which Material attribute do I use for this widget?"
 *
 * <p>Every row shows a live swatch (from the project palette), what it colors, the XML attribute
 * name, and the exact reference to paste into the layout (for example
 * {@code ?attr/colorOnSurface}). Tapping a row opens a dialog with the current color and a
 * "Copy reference" button.</p>
 *
 * <p><b>Translations.</b> No label is hardcoded: each row carries a string key such as
 * {@code mcg_body_text}. {@link #t(String, String)} looks that key up with
 * {@code getIdentifier}, so every {@code values-xx/strings_guide.xml} file translates the screen
 * with no Java change. The English text passed in is only the fallback used when a project has
 * not added the strings yet — the screen never breaks because of a missing translation.</p>
 *
 * <p>Intent extra: {@code "sc_id"} (falls back to the project bound in {@link ResourceResolver}).</p>
 */
public class MaterialColorGuideActivity extends AppCompatActivity {

    /** String keys — the same keys are used in every values-xx/strings_guide.xml file. */
    private static final String K_TITLE = "mcg_title";
    private static final String K_EMPTY = "mcg_empty";
    private static final String K_INTRO = "mcg_dialog_intro";
    private static final String K_CURRENT = "mcg_dialog_current";
    private static final String K_HINT = "mcg_dialog_hint";
    private static final String K_CLOSE = "mcg_close";
    private static final String K_COPY = "mcg_copy";
    private static final String K_COPIED = "mcg_copied";
    private static final String K_PROJECT_NOTE = "mcg_project_note";

    /**
     * {string key, english fallback, xml attribute, material role}.
     * A null attribute marks a section header (then field 2 is the role slot unused).
     */
    private static final String[][] GUIDE = {
            {"mcg_s_text", "TEXT", null, null},
            {"mcg_body_text", "Body text", "android:textColor", "colorOnSurface"},
            {"mcg_secondary_text", "Secondary text", "android:textColor", "colorOnSurfaceVariant"},
            {"mcg_input_hint", "Input hint", "android:textColorHint", "colorOnSurfaceVariant"},
            {"mcg_error_text", "Error text", "android:textColor", "colorError"},

            {"mcg_s_background", "BACKGROUND", null, null},
            {"mcg_screen_bg", "Screen background", "android:background", "colorSurface"},
            {"mcg_card", "Card / panel", "app:cardBackgroundColor", "colorSurfaceVariant"},
            {"mcg_divider", "Divider / line", "android:background", "colorOutlineVariant"},

            {"mcg_s_button", "BUTTON", null, null},
            {"mcg_btn_filled_bg", "Filled button \u2014 background", "app:backgroundTint", "colorPrimary"},
            {"mcg_btn_filled_label", "Filled button \u2014 label", "android:textColor", "colorOnPrimary"},
            {"mcg_btn_tonal_bg", "Tonal button \u2014 background", "app:backgroundTint", "colorSecondaryContainer"},
            {"mcg_btn_tonal_label", "Tonal button \u2014 label", "android:textColor", "colorOnSecondaryContainer"},
            {"mcg_btn_outlined_stroke", "Outlined button \u2014 stroke", "app:strokeColor", "colorOutline"},
            {"mcg_btn_outlined_label", "Outlined button \u2014 label", "android:textColor", "colorPrimary"},
            {"mcg_fab_bg", "FAB \u2014 background", "app:backgroundTint", "colorPrimaryContainer"},
            {"mcg_fab_icon", "FAB \u2014 icon", "app:tint", "colorOnPrimaryContainer"},

            {"mcg_s_icon", "ICON / CONTROL", null, null},
            {"mcg_icon_default", "Icon (default)", "app:tint", "colorOnSurfaceVariant"},
            {"mcg_icon_active", "Icon (active / selected)", "app:iconTint", "colorPrimary"},
            {"mcg_switch", "Switch / CheckBox / Radio", "app:buttonTint", "colorPrimary"},
            {"mcg_slider_thumb", "Slider \u2014 thumb", "app:thumbTint", "colorPrimary"},
            {"mcg_slider_track", "Slider \u2014 track", "app:trackTint", "colorSurfaceVariant"},
            {"mcg_ripple", "Ripple (touch feedback)", "app:rippleColor", "colorPrimary"},

            {"mcg_s_appbar", "APP BAR / NAVIGATION", null, null},
            {"mcg_toolbar", "Toolbar / app bar", "android:background", "colorSurface"},
            {"mcg_bottom_nav_items", "Bottom navigation \u2014 items", "app:itemIconTint", "colorOnSurfaceVariant"},
            {"mcg_bottom_nav_selected", "Bottom navigation \u2014 selected", "app:itemTextColor", "colorPrimary"},
            {"mcg_tab_indicator", "Tab indicator", "app:tabIndicatorColor", "colorPrimary"},

            {"mcg_s_chip", "CHIP", null, null},
            {"mcg_chip_bg", "Chip \u2014 background", "app:chipBackgroundColor", "colorSecondaryContainer"},
            {"mcg_chip_label", "Chip \u2014 label", "android:textColor", "colorOnSecondaryContainer"},
            {"mcg_chip_border", "Chip \u2014 border", "app:chipStrokeColor", "colorOutline"}
    };

    private String scId;
    private LinearLayout content;
    /** role -> ARGB (project palette) and reference -> ARGB (project colors.xml) */
    private final Map<String, Integer> roleColors = new LinkedHashMap<String, Integer>();
    private final Map<String, Integer> refColors = new LinkedHashMap<String, Integer>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        scId = getIntent() == null ? null : getIntent().getStringExtra("sc_id");
        if (scId == null || scId.trim().length() == 0) {
            try {
                scId = ResourceResolver.getScId();
            } catch (Throwable ignored) {
            }
        }

        setContentView(R.layout.material_color_guide);

        MaterialToolbar toolbar = (MaterialToolbar) findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setTitle(t(K_TITLE, "Color guide"));
            toolbar.setNavigationOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { finish(); }
            });
        }
        content = (LinearLayout) findViewById(R.id.content);

        loadColors();
        buildRows();
    }

    // ------------------------------------------------------------------ translations

    /**
     * Looks the key up in the current language's resources.
     * Missing key (or a project that has not added strings_guide.xml yet) -> English fallback.
     */
    private String t(String key, String fallback) {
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

    // ------------------------------------------------------------------ data

    private void loadColors() {
        roleColors.clear();
        refColors.clear();
        try {
            MaterialThemeConfig cfg = MaterialThemeConfig.load(scId);
            if (cfg != null && cfg.getColors() != null) {
                for (Map.Entry<String, String> e : cfg.getColors().entrySet()) {
                    if (e.getKey() == null) continue;
                    Integer c = MaterialColorAttrs.parseColor(e.getValue());
                    if (c != null) roleColors.put(e.getKey(), c);
                }
            }
        } catch (Throwable ignored) {
        }
        // the project's own colors (files/resource/**/colors.xml)
        try {
            List<MaterialColorAttrs.Entry> list = MaterialColorAttrs.projectColors(scId);
            if (list != null) {
                for (int i = 0; i < list.size(); i++) {
                    MaterialColorAttrs.Entry en = list.get(i);
                    if (en == null) continue;
                    refColors.put(en.reference, Integer.valueOf(en.argb));
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private int colorFor(String role) {
        try {
            if (role == null) return 0;
            Integer c = roleColors.get(role);
            if (c != null) return c.intValue();
            String safe = MaterialColorAttrs.safeRole(role);
            if (safe != null) {
                c = roleColors.get(safe);
                if (c != null) return c.intValue();
            }
            String hex = MaterialThemeConfig.DEFAULT_M3_COLORS.get(role);
            Integer d = MaterialColorAttrs.parseColor(hex);
            if (d != null) return d.intValue();
        } catch (Throwable ignored) {
        }
        return 0;
    }

    private String refFor(String role) {
        try {
            return "?attr/" + MaterialColorAttrs.safeRole(role);
        } catch (Throwable ignored) {
            return "?attr/" + role;
        }
    }

    // ------------------------------------------------------------------ UI

    private void buildRows() {
        if (content == null) return;
        content.removeAllViews();

        boolean any = false;
        for (int i = 0; i < GUIDE.length; i++) {
            String[] g = GUIDE[i];
            if (g == null) continue;
            String label = t(g[0], g[1]);
            if (g[2] == null) {
                addSection(label);
            } else {
                addRow(label, g[2], g[3]);
                any = true;
            }
        }

        // colors that come from the project's own resource files
        List<MaterialColorAttrs.Entry> own = new ArrayList<MaterialColorAttrs.Entry>();
        try {
            List<MaterialColorAttrs.Entry> list = MaterialColorAttrs.projectColors(scId);
            if (list != null) {
                for (int i = 0; i < list.size(); i++) {
                    MaterialColorAttrs.Entry en = list.get(i);
                    if (en != null && !en.themeRole) own.add(en);
                }
            }
        } catch (Throwable ignored) {
        }
        if (!own.isEmpty()) {
            addSection(t("mcg_s_project", "YOUR PROJECT COLORS (from resources)"));
            for (int i = 0; i < own.size(); i++) {
                MaterialColorAttrs.Entry en = own.get(i);
                addRefRow(en.name, en.reference, en.argb,
                        "@color/" + en.name + "  \u00b7  " + t(K_PROJECT_NOTE, "from colors.xml"));
            }
            any = true;
        }

        if (!any) {
            TextView tv = new TextView(this);
            tv.setText(t(K_EMPTY,
                    "No project palette found. Open Material Manager and save the colors once."));
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            tv.setTextColor(themeColor(android.R.attr.textColorSecondary, 0xFF49454F));
            tv.setPadding(0, dp(12), 0, dp(12));
            content.addView(tv);
        }
    }

    private void addSection(String title) {
        TextView tv = new TextView(this);
        tv.setText(title == null ? "" : title.toUpperCase(Locale.US));
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tv.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        tv.setLetterSpacing(0.08f);
        tv.setTextColor(themeColor(android.R.attr.textColorSecondary, 0xFF49454F));
        tv.setPadding(0, dp(20), 0, dp(6));
        content.addView(tv);
    }

    /** One guide row: swatch + label + XML attribute + reference. Tap copies the reference. */
    private void addRow(String label, String attribute, String role) {
        addRefRow(label, refFor(role), colorFor(role), attribute);
    }

    private void addRefRow(final String label, final String reference, int argb, String detail) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(10), 0, dp(10));

        View sw = new View(this);
        LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(dp(28), dp(28));
        swLp.setMarginEnd(dp(14));
        sw.setLayoutParams(swLp);
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.OVAL);
        gd.setColor(argb == 0 ? 0x11000000 : argb);
        gd.setStroke(dp(1), 0x33000000);
        sw.setBackground(gd);
        row.addView(sw);

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView title = new TextView(this);
        title.setText(label);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        title.setTextColor(themeColor(android.R.attr.textColorPrimary, 0xFF1C1B1F));
        col.addView(title);

        TextView sub = new TextView(this);
        sub.setText(detail == null ? "" : detail);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        sub.setTextColor(themeColor(android.R.attr.textColorSecondary, 0xFF49454F));
        col.addView(sub);

        TextView ref = new TextView(this);
        ref.setText(reference);
        ref.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        ref.setTypeface(Typeface.MONOSPACE);
        ref.setTextColor(colorFor("colorPrimary") == 0 ? 0xFF6750A4 : colorFor("colorPrimary"));
        ref.setPadding(0, dp(2), 0, 0);
        col.addView(ref);

        row.addView(col);

        row.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                showDetails(label, reference);
            }
        });
        content.addView(row);
    }

    /** Row tap: current color, the reference, and a copy button. */
    private void showDetails(String label, final String reference) {
        Integer argb = refColors.get(reference);
        int value = argb == null ? 0 : argb.intValue();
        if (value == 0 && reference != null && reference.startsWith("?attr/")) {
            value = colorFor(reference.substring(6));
        }
        String hex = String.format("#%08X", Integer.valueOf(value));

        new MaterialAlertDialogBuilder(this)
                .setTitle(label)
                .setMessage(t(K_INTRO, "Paste this into the layout XML:") + "\n" + reference
                        + "\n\n" + t(K_CURRENT, "Current color") + ": " + hex
                        + "\n\n" + t(K_HINT, "This value follows light and dark mode automatically."))
                .setNegativeButton(t(K_CLOSE, "Close"), null)
                .setPositiveButton(t(K_COPY, "Copy reference"), new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        copy(reference);
                    }
                })
                .show();
    }

    private void copy(String text) {
        try {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("color reference", text));
                Toast.makeText(this, text + " " + t(K_COPIED, "copied"), Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (Throwable ignored) {
        }
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }

    // ------------------------------------------------------------------ helpers

    private int themeColor(int attr, int fallback) {
        try {
            TypedValue tv = new TypedValue();
            if (getTheme().resolveAttribute(attr, tv, true)) {
                if (tv.resourceId != 0) return getResources().getColor(tv.resourceId);
                return tv.data;
            }
        } catch (Throwable ignored) {
        }
        return fallback;
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    /** Shortcut used by Material Manager. */
    public static void open(AppCompatActivity from, String scId) {
        try {
            android.content.Intent i = new android.content.Intent(from, MaterialColorGuideActivity.class);
            if (scId != null) i.putExtra("sc_id", scId);
            from.startActivity(i);
        } catch (Throwable ignored) {
        }
    }
}
