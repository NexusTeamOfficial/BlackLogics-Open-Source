package com.nexusteam.blacklogics.design;

import android.content.Context;
import android.content.DialogInterface;
import android.content.res.Configuration;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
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
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.color.DynamicColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import com.nexusteam.blacklogics.R;
import com.nexusteam.blacklogics.lib.language.LanguageManager;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Manifest &lt;application&gt; attribute manager (allowBackup, largeHeap, theme, ...).
 *
 * Intent extra: "sc_id"
 * Stores to Injection/androidmanifest/application_attrs.json (see ManifestStore).
 * Reuses the AppCompat manager layout/item/dialog/chip resources.
 * Theme: @style/Theme.AppCompatManager (Material 3 DayNight, NoActionBar).
 */
public class ManifestApplicationActivity extends AppCompatActivity {

    private static final boolean USE_DYNAMIC_COLORS = true;

    private static final String[] SUGGESTIONS = {
            "android:allowBackup", "android:usesCleartextTraffic", "android:largeHeap",
            "android:hardwareAccelerated", "android:requestLegacyExternalStorage",
            "android:supportsRtl", "android:resizeableActivity", "android:extractNativeLibs",
            "android:enableOnBackInvokedCallback", "android:theme", "android:label",
            "android:icon", "android:roundIcon", "android:networkSecurityConfig",
            "android:dataExtractionRules", "android:fullBackupContent", "android:name"
    };

    private String scId;
    private final List<ManifestStore.Attr> items = new ArrayList<ManifestStore.Attr>();

    private View root;
    private AppBarLayout appBar;
    private MaterialToolbar toolbar;
    private RecyclerView recycler;
    private View emptyState;
    private ImageView emptyIcon;
    private TextView emptyTitle;
    private TextView emptyMessage;
    private ExtendedFloatingActionButton fab;

    private Adapter adapter;

    // ------------------------------------------------------------------ lifecycle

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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        if (USE_DYNAMIC_COLORS) com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
        super.onCreate(savedInstanceState);

        scId = getIntent().getStringExtra("sc_id");
        if (scId == null) scId = "";

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat bars = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        bars.setAppearanceLightStatusBars(!night);
        bars.setAppearanceLightNavigationBars(!night);

        setContentView(R.layout.appcompat_manager);

        root = findViewById(R.id.root);
        appBar = findViewById(R.id.app_bar);
        toolbar = findViewById(R.id.toolbar);
        recycler = findViewById(R.id.recycler);
        emptyState = findViewById(R.id.empty_state);
        emptyIcon = findViewById(R.id.empty_icon);
        emptyTitle = findViewById(R.id.empty_title);
        emptyMessage = findViewById(R.id.empty_message);
        fab = findViewById(R.id.fab);

        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle(R.string.mf_application_title);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        });

        fab.setText(R.string.mf_add_attribute);
        fab.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { showDialogApi(-1); }
        });

        adapter = new Adapter();
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);
        recycler.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView rv, int dx, int dy) {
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

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() { finish(); }
        });

        items.addAll(ManifestStore.loadAttrs(scId));
        render();
    }

    // ------------------------------------------------------------------ rendering

    private void render() {
        getSupportActionBar().setSubtitle(getString(R.string.mf_attr_count, items.size()));
        adapter.notifyDataSetChanged();
        boolean empty = items.isEmpty();
        emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        if (empty) {
            emptyIcon.setImageResource(R.drawable.ic_appcompat_tune);
            emptyTitle.setText(R.string.mf_empty_attr_title);
            emptyMessage.setText(R.string.mf_empty_attr_msg);
        }
    }

    private void commit() {
        try {
            ManifestStore.saveAttrs(scId, items);
        } catch (IOException ex) {
            Toast.makeText(this, getString(R.string.mf_save_failed, ex.getMessage()), Toast.LENGTH_LONG).show();
        }
        render();
    }

    // ------------------------------------------------------------------ dialog

    private void showDialogApi(final int index) {
        View v = getLayoutInflater().inflate(R.layout.appcompat_manager_dialog_attr, null);
        final TextInputLayout nameTil = v.findViewById(R.id.til_name);
        final MaterialAutoCompleteTextView nameEt = v.findViewById(R.id.et_name);
        final TextInputEditText valEt = v.findViewById(R.id.et_value);
        final ChipGroup quick = v.findViewById(R.id.quick_values);

        nameEt.setSimpleItems(SUGGESTIONS);

        final ManifestStore.Attr existing = index >= 0 ? items.get(index) : null;
        if (existing != null) {
            nameEt.setText(existing.name, false);
            valEt.setText(existing.value);
            rebuildQuickValues(quick, existing.name, valEt);
        }
        nameEt.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                nameTil.setError(null);
                rebuildQuickValues(quick, s.toString(), valEt);
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        MaterialAlertDialogBuilder b = new MaterialAlertDialogBuilder(this)
                .setTitle(existing == null ? R.string.mf_dialog_add_attr : R.string.mf_dialog_edit_attr)
                .setView(v)
                .setNegativeButton(R.string.mf_cancel, null)
                .setPositiveButton(R.string.mf_save, null);
        if (existing != null) {
            b.setNeutralButton(R.string.mf_delete, new DialogInterface.OnClickListener() {
                @Override public void onClick(DialogInterface d, int w) { removeWithUndo(index); }
            });
        }
        final AlertDialog dialog = b.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String name = text(nameEt);
                String val = text(valEt);
                if (name.length() == 0 || name.contains(" ")) {
                    nameTil.setError(getString(R.string.mf_error_attr_name));
                    return;
                }
                if (existing != null) {
                    existing.name = name;
                    existing.value = val;
                } else {
                    ManifestStore.Attr dup = find(name);
                    if (dup != null) dup.value = val;
                    else items.add(new ManifestStore.Attr(name, val));
                }
                dialog.dismiss();
                commit();
            }
        });
    }

    private void rebuildQuickValues(ChipGroup group, String attrName, final TextInputEditText target) {
        group.removeAllViews();
        String[] vals = quickValues(attrName);
        group.setVisibility(vals.length == 0 ? View.GONE : View.VISIBLE);
        for (final String val : vals) {
            Chip c = (Chip) getLayoutInflater().inflate(R.layout.appcompat_manager_chip_assist, group, false);
            c.setText(val);
            c.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    target.setText(val);
                    target.setSelection(val.length());
                }
            });
            group.addView(c);
        }
    }

    private static String[] quickValues(String name) {
        String n = name == null ? "" : name.trim();
        if (n.endsWith("allowBackup") || n.endsWith("usesCleartextTraffic") || n.endsWith("largeHeap")
                || n.endsWith("hardwareAccelerated") || n.endsWith("requestLegacyExternalStorage")
                || n.endsWith("supportsRtl") || n.endsWith("resizeableActivity")
                || n.endsWith("extractNativeLibs") || n.endsWith("enableOnBackInvokedCallback"))
            return new String[]{"true", "false"};
        if (n.endsWith("android:theme"))
            return new String[]{"@style/AppTheme", "@style/Theme.Material3.DayNight.NoActionBar",
                    "@style/Theme.Material3.DynamicColors.DayNight"};
        if (n.endsWith("android:icon") || n.endsWith("roundIcon"))
            return new String[]{"@mipmap/ic_launcher", "@mipmap/ic_launcher_round"};
        if (n.endsWith("networkSecurityConfig"))
            return new String[]{"@xml/network_security_config"};
        return new String[0];
    }

    private void removeWithUndo(final int index) {
        if (index < 0 || index >= items.size()) return;
        final ManifestStore.Attr removed = items.remove(index);
        commit();
        Snackbar.make(root, getString(R.string.mf_removed, removed.name), Snackbar.LENGTH_LONG)
                .setAnchorView(fab)
                .setAction(R.string.mf_undo, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        items.add(Math.min(index, items.size()), removed);
                        commit();
                    }
                }).show();
    }

    private ManifestStore.Attr find(String name) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).name.equals(name)) return items.get(i);
        }
        return null;
    }

    // ------------------------------------------------------------------ adapter

    private class Adapter extends RecyclerView.Adapter<Adapter.VH> {

        class VH extends RecyclerView.ViewHolder {
            final TextView name;
            final TextView value;
            final View delete;

            VH(View v) {
                super(v);
                name = v.findViewById(R.id.tv_name);
                value = v.findViewById(R.id.tv_value);
                delete = v.findViewById(R.id.btn_delete);
            }
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new VH(getLayoutInflater().inflate(R.layout.appcompat_manager_item_attr, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull final VH h, int position) {
            ManifestStore.Attr a = items.get(position);
            h.name.setText(a.name);
            h.value.setText(a.value.length() == 0 ? getString(R.string.am_empty_value) : a.value);
            h.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int p = h.getAdapterPosition();
                    if (p != RecyclerView.NO_POSITION) showDialogApi(p);
                }
            });
            h.delete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int p = h.getAdapterPosition();
                    if (p != RecyclerView.NO_POSITION) removeWithUndo(p);
                }
            });
        }

        @Override
        public int getItemCount() {
            return items.size();
        }
    }

    // ------------------------------------------------------------------ helpers

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private static String text(TextView tv) {
        return tv.getText() == null ? "" : tv.getText().toString().trim();
    }
}
