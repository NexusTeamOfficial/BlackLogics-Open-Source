package com.nexusteam.blacklogics.settings;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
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
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.nexusteam.blacklogics.R;

import java.util.ArrayList;
import java.util.List;

/** App Settings -> Path settings. Saare project paths, SD card, auto-save, vibrate. */
public class PathSettingsActivity extends AppCompatActivity {

    private View root;
    private LinearLayout content;
    private ExtendedFloatingActionButton fab;

    private final List<String> keys = new ArrayList<String>();
    private final List<TextInputEditText> edits = new ArrayList<TextInputEditText>();

    private MaterialSwitch swAutoSave, swVibrate, swSdCard;

    @Override
    protected void onCreate(Bundle b) {
        if (true) com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
        super.onCreate(b);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat bars = WindowCompat.getInsetsController(getWindow(),
                getWindow().getDecorView());
        bars.setAppearanceLightStatusBars(!night);
        bars.setAppearanceLightNavigationBars(!night);

        setContentView(R.layout.path_settings_m3);
        this.root = findViewById(R.id.root);
        this.content = (LinearLayout) findViewById(R.id.content);
        this.fab = (ExtendedFloatingActionButton) findViewById(R.id.fab_save);

        MaterialToolbar toolbar = (MaterialToolbar) findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setNavigationOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    finish();
                }
            });
        }
        if (this.fab != null) {
            this.fab.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    save();
                }
            });
        }
        applyInsets();
        build();
    }

    private void applyInsets() {
        final AppBarLayout appBar = (AppBarLayout) findViewById(R.id.app_bar);
        final View vscroll = findViewById(R.id.vscroll);
        if (this.root == null || appBar == null || vscroll == null) return;
        ViewCompat.setOnApplyWindowInsetsListener(this.root, new OnApplyWindowInsetsListener() {
            @NonNull
            @Override
            public WindowInsetsCompat onApplyWindowInsets(@NonNull View v,
                                                          @NonNull WindowInsetsCompat insets) {
                Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                        | WindowInsetsCompat.Type.displayCutout());
                appBar.setPadding(sb.left, sb.top, sb.right, 0);
                vscroll.setPadding(0, 0, 0, sb.bottom);
                return insets;
            }
        });
    }

    private void build() {
        this.content.removeAllViews();
        this.keys.clear();
        this.edits.clear();

        // ---- toggles ----
        this.swAutoSave = addSwitch("Auto save projects", "Project changes khud save hote rahein");
        this.swAutoSave.setChecked(PathSettings.isAutoSave(this));
        this.swVibrate = addSwitch("Vibrate", "Tap par halka vibration");
        this.swVibrate.setChecked(PathSettings.isVibrate(this));
        this.swSdCard = addSwitch("Use memory card (SD card)",
                PathSettings.hasSdCard() ? "Paths SD card root me banenge" : "SD card nahi mila");
        this.swSdCard.setChecked(PathSettings.isSdCard(this));
        this.swSdCard.setEnabled(PathSettings.hasSdCard());

        // ---- path rows ----
        List<PathSettings.Item> items = PathSettings.items(this);
        for (int i = 0; i < items.size(); i++) {
            PathSettings.Item it = items.get(i);
            addPathRow(it.key, it.title, it.subtitle);
        }

        MaterialButton resetAll = new MaterialButton(this);
        resetAll.setText("Reset all to default");
        resetAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PathSettings.resetAll(PathSettingsActivity.this);
                build();
                snack("Paths reset ho gaye");
            }
        });
        this.content.addView(resetAll);
    }

    private MaterialSwitch addSwitch(String title, String desc) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(0, dp(12), 0, dp(12));

        TextView t = new TextView(this);
        t.setText(title);
        t.setTextSize(16f);
        box.addView(t);

        TextView d = new TextView(this);
        d.setText(desc);
        d.setTextSize(12f);
        d.setAlpha(0.7f);
        box.addView(d);

        MaterialSwitch sw = new MaterialSwitch(this);
        box.addView(sw);
        this.content.addView(box);
        return sw;
    }

    private void addPathRow(final String key, String title, String subtitle) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(0, dp(12), 0, dp(4));

        TextView t = new TextView(this);
        t.setText(title);
        t.setTextSize(15f);
        box.addView(t);

        TextView d = new TextView(this);
        d.setText(subtitle);
        d.setTextSize(11f);
        d.setAlpha(0.65f);
        box.addView(d);

        TextInputLayout til = new TextInputLayout(this);
        TextInputEditText ed = new TextInputEditText(this);
        ed.setSingleLine(true);
        ed.setText(PathSettings.get(this, key));
        til.addView(ed);
        box.addView(til);

        MaterialButton reset = new MaterialButton(this);
        reset.setText("Default");
        reset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PathSettings.reset(PathSettingsActivity.this, key);
                for (int i = 0; i < keys.size(); i++) {
                    if (keys.get(i).equals(key)) {
                        edits.get(i).setText(PathSettings.get(PathSettingsActivity.this, key));
                        break;
                    }
                }
            }
        });
        box.addView(reset);

        this.content.addView(box);
        this.keys.add(key);
        this.edits.add(ed);
    }

    private void save() {
        for (int i = 0; i < keys.size(); i++) {
            String v = edits.get(i).getText() == null ? "" : edits.get(i).getText().toString().trim();
            PathSettings.set(this, keys.get(i), v);
        }
        PathSettings.setAutoSave(this, this.swAutoSave != null && this.swAutoSave.isChecked());
        PathSettings.setVibrate(this, this.swVibrate != null && this.swVibrate.isChecked());
        boolean sd = this.swSdCard != null && this.swSdCard.isChecked();
        if (sd != PathSettings.isSdCard(this)) {
            PathSettings.setSdCard(this, sd);
            PathSettings.reset(this, PathSettings.KEY_ROOT);   // naya root default se aayega
        }
        snack("Path settings saved");
        setResult(RESULT_OK);
        finish();
    }

    private void snack(String msg) {
        if (this.root != null) Snackbar.make(this.root, msg, Snackbar.LENGTH_SHORT).show();
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
