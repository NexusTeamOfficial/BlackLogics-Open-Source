package com.nexusteam.blacklogics.permission;

import com.google.android.material.color.DynamicColors;
import com.nexusteam.internal.StringResourceManager;

import android.content.Context;
import android.content.DialogInterface;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.TextWatcher;
import android.text.style.BackgroundColorSpan;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.CompoundButton;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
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
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.chip.Chip;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;

import com.google.gson.Gson;
import com.nexusteam.blacklogics.R;
import com.nexusteam.blacklogics.bean.PermissionItem;
import com.nexusteam.blacklogics.model.FileResConfig;
import com.nexusteam.blacklogics.model.PermissionManagerModel;
import com.nexusteam.blacklogics.utils.FilePathUtil;
import com.nexusteam.blacklogics.utils.FileUtil;
import com.nexusteam.blacklogics.utils.PermissionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Permission manager, redesigned in Material 3 (Java 7, no lambdas).
 *
 * New: inline search with highlight, filter chips (All / Selected / Not selected),
 * "selected first" ordering, live "N selected" subtitle, RecyclerView rows
 * (short name + package prefix), long-press to copy, confirm-before-reset,
 * empty state, edge-to-edge insets, and saving also when the screen stops.
 *
 * Unchanged: intent extra "sc_id", the model classes, the JSON file and
 * FileResConfig saving, the reset strings from StringResourceManager.
 *
 * Needs an AppCompat + Material 3 NoActionBar theme (e.g. Theme.AppCompatManager).
 */
public class ManagePermissionActivity extends com.nexusteam.blacklogics.lib.base.LocaleBaseActivity {

    private static final int FILTER_ALL = 0;
    private static final int FILTER_SELECTED = 1;
    private static final int FILTER_UNSELECTED = 2;
    private static final int SEARCH_DELAY_MS = 120;

    private PermissionManagerModel permissionModel;
    private FilePathUtil filePathUtil;
    private String numProj;

    private final List<PermissionItem> allItems = new ArrayList<PermissionItem>();
    private final List<PermissionItem> shown = new ArrayList<PermissionItem>();
    private String query = "";
    private String pendingQuery = "";
    private int filter = FILTER_ALL;
    private boolean selectedFirst = false;
    private boolean binding = false;
    private int highlightColor;

    private View root;
    private AppBarLayout appBar;
    private MaterialToolbar toolbar;
    private TextInputEditText searchEdit;
    private Chip chipAll;
    private Chip chipOn;
    private Chip chipOff;
    private RecyclerView recycler;
    private View emptyState;
    private TextView emptyTitle;
    private TextView emptyMessage;
    private PermissionAdapter adapter;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable searchRunnable = new Runnable() {
        @Override
        public void run() {
            query = pendingQuery;
            applyFilter(true);
        }
    };

    // ------------------------------------------------------------------ models

    private void initializeModels() {
        filePathUtil = new FilePathUtil();
        permissionModel = new PermissionManagerModel(numProj);

        permissionModel.setAllPermissions(PermissionUtils.getAllSystemPermissions());
        permissionModel.setSelectedPermissions(permissionModel.getFileResConfig().getPermissions());
    }

    private void checkFile() {
        String pathPermission = filePathUtil.getPathPermission(numProj);
        if (!FileUtil.isExistFile(pathPermission)) {
            FileUtil.writeFile(pathPermission, "[]");
        }
    }

    private void setItems() {
        List<PermissionItem> items = PermissionUtils.convertToPermissionItems(
                PermissionUtils.getPermissionNames(permissionModel.getAllPermissions()),
                permissionModel.getSelectedPermissions());
        allItems.clear();
        allItems.addAll(items);
        applyFilter(false);
    }

    private void savePermissions() {
        permissionModel.syncToAllPermissions();
        FileUtil.writeFile(filePathUtil.getPathPermission(numProj),
                new Gson().toJson(permissionModel.getSelectedPermissions()));
        permissionModel.getFileResConfig().savePermissions();
    }

    // ------------------------------------------------------------------ lifecycle

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.manage_permission);

        if (getIntent().hasExtra("sc_id")) {
            numProj = getIntent().getStringExtra("sc_id");
        }
        if (numProj == null) {
            finish();
            return;
        }

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat bars = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        bars.setAppearanceLightStatusBars(!night);
        bars.setAppearanceLightNavigationBars(!night);

        root = findViewById(R.id.root);
        appBar = (AppBarLayout) findViewById(R.id.app_bar);
        toolbar = (MaterialToolbar) findViewById(R.id.toolbar);
        searchEdit = (TextInputEditText) findViewById(R.id.search_edit);
        chipAll = (Chip) findViewById(R.id.chip_all);
        chipOn = (Chip) findViewById(R.id.chip_on);
        chipOff = (Chip) findViewById(R.id.chip_off);
        recycler = (RecyclerView) findViewById(R.id.recycler);
        emptyState = findViewById(R.id.empty_state);
        emptyTitle = (TextView) findViewById(R.id.empty_title);
        emptyMessage = (TextView) findViewById(R.id.empty_message);

        highlightColor = MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorTertiaryContainer, 0x66FFEB3B);

        toolbar.setTitle(StringResourceManager.a().a((Context) this, R.string.ui_permission_manager));
        toolbar.inflateMenu(R.menu.manage_permission_menu);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveAndFinish();
            }
        });
        toolbar.setOnMenuItemClickListener(new MaterialToolbar.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                int id = item.getItemId();
                if (id == R.id.action_reset) {
                    showResetConfirmationDialog();
                    return true;
                } else if (id == R.id.action_selected_first) {
                    selectedFirst = !selectedFirst;
                    item.setChecked(selectedFirst);
                    applyFilter(false);
                    return true;
                }
                return false;
            }
        });

        adapter = new PermissionAdapter();
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);
        recycler.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView rv, int newState) {
                if (newState == RecyclerView.SCROLL_STATE_DRAGGING && searchEdit.hasFocus()) {
                    WindowCompat.getInsetsController(getWindow(), searchEdit).hide(WindowInsetsCompat.Type.ime());
                    searchEdit.clearFocus();
                }
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(root, new OnApplyWindowInsetsListener() {
            @NonNull
            @Override
            public WindowInsetsCompat onApplyWindowInsets(@NonNull View v, @NonNull WindowInsetsCompat insets) {
                Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                        | WindowInsetsCompat.Type.displayCutout());
                appBar.setPadding(sb.left, sb.top, sb.right, 0);
                recycler.setPadding(sb.left, dp(4), sb.right, dp(16) + sb.bottom);
                return insets;
            }
        });

        View.OnClickListener chipClick = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int id = v.getId();
                int f = FILTER_ALL;
                if (id == R.id.chip_on) f = FILTER_SELECTED;
                else if (id == R.id.chip_off) f = FILTER_UNSELECTED;
                if (f == filter) return;
                filter = f;
                applyFilter(true);
            }
        };
        chipAll.setOnClickListener(chipClick);
        chipOn.setOnClickListener(chipClick);
        chipOff.setOnClickListener(chipClick);

        searchEdit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                pendingQuery = s.toString().trim().toLowerCase(Locale.US);
                handler.removeCallbacks(searchRunnable);
                handler.postDelayed(searchRunnable, SEARCH_DELAY_MS);
            }
        });
        searchEdit.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    WindowCompat.getInsetsController(getWindow(), searchEdit).hide(WindowInsetsCompat.Type.ime());
                    searchEdit.clearFocus();
                    return true;
                }
                return false;
            }
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                saveAndFinish();
            }
        });

        initializeModels();
        checkFile();
        setItems();
    }

    @Override
    protected void onStop() {
        if (permissionModel != null) savePermissions();
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    private void saveAndFinish() {
        savePermissions();
        finish();
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    // ------------------------------------------------------------------ filter / header

    private void applyFilter(boolean scrollTop) {
        shown.clear();
        for (int pass = 0; pass < (selectedFirst ? 2 : 1); pass++) {
            for (int i = 0; i < allItems.size(); i++) {
                PermissionItem item = allItems.get(i);
                if (selectedFirst && item.isSelected() != (pass == 0)) continue;
                if (matches(item)) shown.add(item);
            }
        }
        adapter.notifyDataSetChanged();
        if (scrollTop) recycler.scrollToPosition(0);
        updateHeader();
        updateEmpty();
    }

    private boolean matches(PermissionItem item) {
        if (filter == FILTER_SELECTED && !item.isSelected()) return false;
        if (filter == FILTER_UNSELECTED && item.isSelected()) return false;
        if (query.length() > 0) {
            return item.getPermissionName().toLowerCase(Locale.US).contains(query);
        }
        return true;
    }

    private int selectedCount() {
        int n = 0;
        for (int i = 0; i < allItems.size(); i++) {
            if (allItems.get(i).isSelected()) n++;
        }
        return n;
    }

    private void updateHeader() {
        int selected = selectedCount();
        toolbar.setSubtitle(getString(R.string.mp_subtitle, selected, allItems.size()));
        chipOn.setText(getString(R.string.mp_chip_on, selected));
    }

    private void updateEmpty() {
        boolean empty = shown.isEmpty();
        emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        if (!empty) return;
        emptyTitle.setText(R.string.mp_empty_title);
        if (query.length() > 0) {
            emptyMessage.setText(getString(R.string.mp_empty_search, query));
        } else {
            emptyMessage.setText(R.string.mp_empty_filter);
        }
    }

    // ------------------------------------------------------------------ reset

    private void showResetConfirmationDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(StringResourceManager.a().a((Context) this, R.string.ui_reset_permissions))
                .setMessage(StringResourceManager.a().a((Context) this, R.string.ui_are_you_sure_you_want_to_2))
                .setPositiveButton(StringResourceManager.a().a((Context) this, R.string.common_reset_word),
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                FileUtil.writeFile(filePathUtil.getPathPermission(numProj), "[]");
                                permissionModel.resetPermissions();
                                permissionModel.setFileResConfig(new FileResConfig(numProj));
                                setItems();
                            }
                        })
                .setNegativeButton(StringResourceManager.a().a((Context) this, R.string.cancel), null)
                .show();
    }

    // ------------------------------------------------------------------ adapter

    private CharSequence highlight(String text) {
        if (query.length() == 0) return text;
        String lower = text.toLowerCase(Locale.US);
        if (lower.length() != text.length()) return text;
        SpannableString sp = new SpannableString(text);
        int from = 0;
        boolean any = false;
        while (true) {
            int i = lower.indexOf(query, from);
            if (i < 0) break;
            sp.setSpan(new BackgroundColorSpan(highlightColor), i, i + query.length(),
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            from = i + query.length();
            any = true;
        }
        return any ? sp : text;
    }

    private class PermissionAdapter extends RecyclerView.Adapter<PermissionAdapter.VH> {

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.manage_permission_item, parent, false);
            final VH h = new VH(v);

            h.check.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton button, boolean checked) {
                    if (binding) return;
                    int p = h.getAdapterPosition();
                    if (p == RecyclerView.NO_POSITION || p >= shown.size()) return;
                    PermissionItem item = shown.get(p);
                    String permission = item.getPermissionName();
                    item.setSelected(checked);
                    if (checked) {
                        permissionModel.addPermission(permission);
                    } else {
                        permissionModel.removePermission(permission);
                    }
                    updateHeader();
                }
            });
            v.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    h.check.toggle();
                }
            });
            v.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View view) {
                    int p = h.getAdapterPosition();
                    if (p == RecyclerView.NO_POSITION || p >= shown.size()) return false;
                    android.content.ClipboardManager cm = (android.content.ClipboardManager)
                            getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(android.content.ClipData.newPlainText("permission",
                                shown.get(p).getPermissionName()));
                    }
                    Snackbar.make(root, R.string.mp_copied, Snackbar.LENGTH_SHORT).show();
                    return true;
                }
            });
            return h;
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            PermissionItem item = shown.get(position);
            String full = item.getPermissionName();
            int dot = full.lastIndexOf('.');
            String shortName = dot >= 0 ? full.substring(dot + 1) : full;
            String group = dot >= 0 ? full.substring(0, dot) : "";

            h.name.setText(highlight(shortName));
            if (group.length() == 0) {
                h.group.setVisibility(View.GONE);
            } else {
                h.group.setVisibility(View.VISIBLE);
                h.group.setText(highlight(group));
            }
            binding = true;
            h.check.setChecked(item.isSelected());
            binding = false;
        }

        @Override
        public int getItemCount() {
            return shown.size();
        }

        class VH extends RecyclerView.ViewHolder {
            final TextView name;
            final TextView group;
            final MaterialCheckBox check;

            VH(View v) {
                super(v);
                name = (TextView) v.findViewById(R.id.perm_name);
                group = (TextView) v.findViewById(R.id.perm_group);
                check = (MaterialCheckBox) v.findViewById(R.id.perm_check);
            }
        }
    }
}
