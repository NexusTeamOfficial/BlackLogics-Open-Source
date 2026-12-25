package com.nexusteam.blacklogics.design;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Bundle;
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
import com.google.android.material.textfield.TextInputLayout;

import com.nexusteam.blacklogics.R;
import com.nexusteam.blacklogics.lib.language.LanguageManager;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Manifest permissions manager.
 *
 * Intent extra: "sc_id"
 * Stores to Injection/androidmanifest/permissions.json (see ManifestStore).
 * Reuses the AppCompat manager layout/item/chip resources, so the look is identical.
 * Theme: @style/Theme.AppCompatManager (Material 3 DayNight, NoActionBar).
 */
public class ManifestPermissionsActivity extends AppCompatActivity {

    private static final boolean USE_DYNAMIC_COLORS = true;

    private static final String[] COMMON = {
            "INTERNET", "ACCESS_NETWORK_STATE", "ACCESS_WIFI_STATE", "CAMERA", "RECORD_AUDIO",
            "READ_EXTERNAL_STORAGE", "WRITE_EXTERNAL_STORAGE", "MANAGE_EXTERNAL_STORAGE",
            "READ_MEDIA_IMAGES", "READ_MEDIA_VIDEO", "READ_MEDIA_AUDIO", "POST_NOTIFICATIONS",
            "VIBRATE", "WAKE_LOCK", "ACCESS_FINE_LOCATION", "ACCESS_COARSE_LOCATION",
            "READ_CONTACTS", "CALL_PHONE", "READ_PHONE_STATE", "SEND_SMS", "READ_SMS",
            "BLUETOOTH_CONNECT", "BLUETOOTH_SCAN", "FOREGROUND_SERVICE", "SYSTEM_ALERT_WINDOW",
            "REQUEST_INSTALL_PACKAGES", "RECEIVE_BOOT_COMPLETED", "SET_WALLPAPER",
            "QUERY_ALL_PACKAGES"
    };

    private static final int MAX_QUICK_CHIPS = 8;

    private String scId;
    private final List<String> items = new ArrayList<String>();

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
        getSupportActionBar().setTitle(R.string.mf_permissions_title);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        });

        fab.setText(R.string.mf_add_permission);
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

        items.addAll(ManifestStore.loadPermissions(scId));
        render();
    }

    // ------------------------------------------------------------------ rendering

    private void render() {
        getSupportActionBar().setSubtitle(getString(R.string.mf_perm_count, items.size()));
        adapter.notifyDataSetChanged();
        boolean empty = items.isEmpty();
        emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        if (empty) {
            emptyIcon.setImageResource(R.drawable.ic_appcompat_layout);
            emptyTitle.setText(R.string.mf_empty_perm_title);
            emptyMessage.setText(R.string.mf_empty_perm_msg);
        }
    }

    private void commit() {
        try {
            ManifestStore.savePermissions(scId, items);
        } catch (IOException ex) {
            Toast.makeText(this, getString(R.string.mf_save_failed, ex.getMessage()), Toast.LENGTH_LONG).show();
        }
        render();
    }

    // ------------------------------------------------------------------ dialog

    private void showDialogApi(final int index) {
        View v = getLayoutInflater().inflate(R.layout.manifest_dialog_permission, null);
        final TextInputLayout til = v.findViewById(R.id.til_name);
        final MaterialAutoCompleteTextView et = v.findViewById(R.id.et_name);
        final ChipGroup quick = v.findViewById(R.id.quick_values);

        et.setSimpleItems(COMMON);
        if (index >= 0) et.setText(items.get(index), false);

        // quick chips: common permissions that are not added yet
        int shown = 0;
        for (int i = 0; i < COMMON.length && shown < MAX_QUICK_CHIPS; i++) {
            final String shortName = COMMON[i];
            if (items.contains(ManifestStore.PERMISSION_PREFIX + shortName)) continue;
            Chip c = (Chip) getLayoutInflater().inflate(R.layout.appcompat_manager_chip_assist, quick, false);
            c.setText(shortName);
            c.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    et.setText(shortName, false);
                    et.setSelection(shortName.length());
                    til.setError(null);
                }
            });
            quick.addView(c);
            shown++;
        }
        quick.setVisibility(shown == 0 ? View.GONE : View.VISIBLE);

        MaterialAlertDialogBuilder b = new MaterialAlertDialogBuilder(this)
                .setTitle(index < 0 ? R.string.mf_dialog_add_permission : R.string.mf_dialog_edit_permission)
                .setView(v)
                .setNegativeButton(R.string.mf_cancel, null)
                .setPositiveButton(index < 0 ? R.string.mf_add : R.string.mf_save, null);
        final AlertDialog dialog = b.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String text = et.getText() == null ? "" : et.getText().toString();
                String perm = ManifestStore.normalizePermission(text);
                if (perm == null) {
                    til.setError(getString(R.string.mf_error_permission));
                    return;
                }
                int dup = items.indexOf(perm);
                if (dup >= 0 && dup != index) {
                    til.setError(getString(R.string.mf_error_duplicate));
                    return;
                }
                if (index >= 0) items.set(index, perm);
                else items.add(perm);
                dialog.dismiss();
                commit();
            }
        });
    }

    private void removeWithUndo(final int index) {
        if (index < 0 || index >= items.size()) return;
        final String removed = items.remove(index);
        commit();
        Snackbar.make(root, getString(R.string.mf_removed, ManifestStore.shortName(removed)), Snackbar.LENGTH_LONG)
                .setAnchorView(fab)
                .setAction(R.string.mf_undo, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        items.add(Math.min(index, items.size()), removed);
                        commit();
                    }
                }).show();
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
            String full = items.get(position);
            h.name.setText(ManifestStore.shortName(full));
            h.value.setText(full);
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

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
