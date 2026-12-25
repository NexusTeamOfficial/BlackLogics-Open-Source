package com.nexusteam.internal.editor.manage.library.googlemap;
import com.nexusteam.internal.StringResourceManager;

import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.color.DynamicColors;

import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ProjectLibraryBean;
import com.nexusteam.internal.fe;
import com.nexusteam.internal.kd;
import com.nexusteam.internal.ke;
import com.nexusteam.internal.ki;
import com.nexusteam.internal.kp;
import com.nexusteam.internal.kq;
import com.nexusteam.internal.kr;
import com.nexusteam.internal.ky;
import com.nexusteam.internal.lib.base.BaseAppCompatActivity;
import com.nexusteam.internal.lz;
import com.nexusteam.internal.mc;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;

/**
 * Google Map library settings — enable toggle + API key + import from another project.
 *
 * Readable rewrite. Java 7, AndroidX.
 */
public class ManageGoogleMapActivity extends BaseAppCompatActivity
        implements View.OnClickListener {

    private static final int REQ_IMPORT = 0;   // (unused marker)

    /** Set false to always use the static palette. */
    private static final boolean USE_DYNAMIC_COLORS = true;

    // Views
    private View root;
    private AppBarLayout appBar;
    private View content;

    private Toolbar toolbar;
    private LinearLayout enableRow;
    private Switch enableSwitch;
    private EditText apiKeyInput;
    private Button importButton;
    private Button openDocButton;

    // State
    private String scId;
    private ProjectLibraryBean googleMapLibrary;
    private ArrayList<HashMap<String, Object>> importableProjects = new ArrayList<>();
    private ImportAdapter importAdapter;

    // ------------------------------------------------------------------
    // Lifecycle
    // ------------------------------------------------------------------

    @Override
    public void onCreate(Bundle savedInstanceState) {
        if (USE_DYNAMIC_COLORS) com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
        super.onCreate(savedInstanceState);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat bars =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        bars.setAppearanceLightStatusBars(!night);
        bars.setAppearanceLightNavigationBars(!night);

        setContentView(R.layout.manage_library_manage_googlemap);

        root = findViewById(R.id.root);
        appBar = (AppBarLayout) findViewById(R.id.app_bar);
        content = findViewById(R.id.content);
        applyInsets();

        toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        findViewById(R.id.layout_main_logo).setVisibility(View.GONE);

        if (savedInstanceState == null) {
            scId = getIntent().getStringExtra("sc_id");
            googleMapLibrary = (ProjectLibraryBean) getIntent().getParcelableExtra("google_map");
        } else {
            scId = savedInstanceState.getString("sc_id");
            googleMapLibrary = (ProjectLibraryBean) savedInstanceState.getParcelable("google_map");
        }

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(StringResourceManager.a().a((Context) this, R.string.ui_googlemap_settings));
            getSupportActionBar().setHomeButtonEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (ki.a()) return;
                ManageGoogleMapActivity.this.onBackPressed();
            }
        });

        enableRow = (LinearLayout) findViewById(R.id.layout_switch);
        enableRow.setOnClickListener(this);

        enableSwitch = (Switch) findViewById(R.id.switch_lib);
        apiKeyInput = (EditText) findViewById(R.id.ed_api_key);

        ((TextView) findViewById(R.id.tv_api_key))
                .setText(kq.a().a(getApplicationContext(),
                        R.string.design_library_google_map_title_api_key));

        ((TextView) findViewById(R.id.tv_desc))
                .setText(kq.a().a(getApplicationContext(),
                        R.string.design_library_google_maps_description_operate_normally));

        ((TextView) findViewById(R.id.tv_enable))
                .setText(kq.a().a(getApplicationContext(),
                        R.string.design_library_settings_title_enabled));

        importButton = (Button) findViewById(R.id.btn_import);
        importButton.setText(kq.a().a(getApplicationContext(),
                R.string.design_library_button_import_from_other_project));
        importButton.setOnClickListener(this);

        openDocButton = (Button) findViewById(R.id.btn_open_doc);
        openDocButton.setText(kq.a().a(getApplicationContext(),
                R.string.design_library_google_map_button_open_doc));
        openDocButton.setOnClickListener(this);

        refreshUi();
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        outState.putString("sc_id", scId);
        outState.putParcelable("google_map", googleMapLibrary);
        super.onSaveInstanceState(outState);
    }

    @Override
    public void onPostCreate(@Nullable Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    // ------------------------------------------------------------------
    // UI refresh
    // ------------------------------------------------------------------

    private void refreshUi() {
        enableSwitch.setChecked(ProjectLibraryBean.LIB_USE_Y.equals(googleMapLibrary.useYn));
        apiKeyInput.setText(googleMapLibrary.data);
    }

    // ------------------------------------------------------------------
    // Click handling
    // ------------------------------------------------------------------

    @Override
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.btn_import) {
            try {
                showImportDialog();
            } catch (Throwable t) {
                t.printStackTrace();
            }
            return;
        }
        if (id == R.id.btn_open_doc) {
            openGoogleMapDocs();
            return;
        }
        if (id != R.id.layout_switch) return;

        // Toggle switch
        enableSwitch.setChecked(!enableSwitch.isChecked());

        // Only confirm on disable (Y → N)
        if (!ProjectLibraryBean.LIB_USE_Y.equals(googleMapLibrary.useYn) || enableSwitch.isChecked()) {
            return;
        }
        showDisableConfirmation();
    }

    @Override
    public void onBackPressed() {
        Intent result = new Intent();
        googleMapLibrary.useYn = enableSwitch.isChecked()
                ? ProjectLibraryBean.LIB_USE_Y
                : ProjectLibraryBean.LIB_USE_N;
        googleMapLibrary.data = apiKeyInput.getText().toString();
        result.putExtra("google_map", googleMapLibrary);
        setResult(RESULT_OK, result);
        super.onBackPressed();
    }

    // ------------------------------------------------------------------
    // Disable confirmation dialog
    // ------------------------------------------------------------------

    private void showDisableConfirmation() {
        final kd dialog = new kd(this);
        dialog.a(kq.a().a(getApplicationContext(), R.string.common_word_warning));
        dialog.a(R.drawable.delete_96);
        dialog.b(kq.a().a(getApplicationContext(),
                R.string.design_library_message_confirm_uncheck_google_map));
        dialog.setCancelable(false);
        dialog.a(kq.a().a(getApplicationContext(), R.string.common_word_delete),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        enableSwitch.setChecked(false);
                        dialog.dismiss();
                    }
                });
        dialog.b(kq.a().a(getApplicationContext(), R.string.common_word_cancel),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        enableSwitch.setChecked(true);
                        dialog.dismiss();
                    }
                });
        dialog.show();
    }

    // ------------------------------------------------------------------
    // Docs / Chrome intents
    // ------------------------------------------------------------------

    private void openGoogleMapDocs() {
        if (ky.d(getApplicationContext())) {
            try {
                Uri uri = Uri.parse("googlechrome://navigate?url=https://developers.google.com/maps/documentation/android-sdk/signup");
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                intent.setData(uri);
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                intent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
                startActivity(intent);
                return;
            } catch (Exception e) {
                e.printStackTrace();
                showChromeDialog();
                return;
            }
        }
        ke.a(getApplicationContext(),
                kq.a().a(getApplicationContext(), R.string.common_message_check_network), 0).show();
    }

    private void showChromeDialog() {
        final kd dialog = new kd(this);
        dialog.a(R.drawable.chrome_96);
        dialog.a(kq.a().a(getApplicationContext(), R.string.title_compatible_chrome_browser));
        dialog.b(kq.a().a(getApplicationContext(), R.string.message_compatible_chrome_brower));
        dialog.a(kq.a().a(getApplicationContext(), R.string.common_word_ok),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (ki.a()) return;
                        Intent intent = new Intent(Intent.ACTION_VIEW);
                        intent.setData(Uri.parse("market://details?id=com.android.chrome"));
                        ManageGoogleMapActivity.this.startActivity(intent);
                        dialog.dismiss();
                    }
                });
        dialog.b(kq.a().a(getApplicationContext(), R.string.common_word_cancel),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        dialog.dismiss();
                    }
                });
        dialog.show();
    }

    // ------------------------------------------------------------------
    // Import from other project dialog
    // ------------------------------------------------------------------

    private void showImportDialog() throws Throwable {
        final kd dialog = new kd(this);
        dialog.a(kq.a().a(getApplicationContext(), R.string.design_library_title_select_project));
        dialog.a(R.drawable.widget_google_map);

        View content = kp.a((Context) this, R.layout.manage_library_popup_project_selector);
        RecyclerView listView = (RecyclerView) content.findViewById(R.id.list);
        listView.setHasFixedSize(true);
        listView.setLayoutManager(new LinearLayoutManager(this));
        importAdapter = new ImportAdapter();
        listView.setAdapter(importAdapter);
        listView.setItemAnimator(new DefaultItemAnimator());

        loadImportableProjects();

        dialog.a(content);
        dialog.a(kq.a().a(getApplicationContext(), R.string.common_word_select),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (!ki.a() && importAdapter.selectedPosition >= 0) {
                            HashMap map = (HashMap) importableProjects.get(importAdapter.selectedPosition);
                            googleMapLibrary = (ProjectLibraryBean) map.get("google_map");
                            refreshUi();
                        }
                        dialog.dismiss();
                    }
                });
        dialog.b(kq.a().a(getApplicationContext(), R.string.common_word_cancel),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        dialog.dismiss();
                    }
                });
        dialog.show();
    }

    private void loadImportableProjects() throws Throwable {
        importableProjects = new ArrayList<>();
        for (HashMap<String, Object> map : mc.b()) {
            String projectId = kr.c(map, "sc_id");
            if (!scId.equals(projectId)) {
                lz libraryStore = new lz(projectId);
                libraryStore.b();
                if (libraryStore.f().useYn.equals(ProjectLibraryBean.LIB_USE_Y)) {
                    map.put("google_map", libraryStore.f().clone());
                    importableProjects.add(map);
                }
            }
        }
        if (importableProjects.size() > 0) {
            Collections.sort(importableProjects, new ProjectComparator());
        }
        importAdapter.notifyDataSetChanged();
    }

    // ------------------------------------------------------------------
    // Import adapter
    // ------------------------------------------------------------------

    public class ImportAdapter extends RecyclerView.Adapter<ImportAdapter.ImportViewHolder> {

        int selectedPosition = -1;

        @NonNull
        @Override
        public ImportViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new ImportViewHolder(
                    LayoutInflater.from(parent.getContext())
                            .inflate(R.layout.manage_library_popup_project_list_item, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull ImportViewHolder holder, int position) {
            HashMap map = (HashMap) importableProjects.get(position);
            String projectId = kr.c(map, "sc_id");

            holder.icon.setImageResource(R.drawable.default_icon);
            if (kr.b(map, "custom_icon")) {
                Uri iconUri;
                if (Build.VERSION.SDK_INT >= 24) {
                    iconUri = FileProvider.getUriForFile(
                            ManageGoogleMapActivity.this.getApplicationContext(),
                            ManageGoogleMapActivity.this.getPackageName() + ".provider",
                            new File(fe.q() + File.separator + projectId, "icon.png"));
                } else {
                    iconUri = Uri.fromFile(
                            new File(fe.q() + File.separator + projectId, "icon.png"));
                }
                holder.icon.setImageURI(iconUri);
            }

            holder.appName.setText(kr.c(map, "my_app_name"));
            holder.projectName.setText(kr.c(map, "my_ws_name"));
            holder.packageName.setText(kr.c(map, "my_sc_pkg_name"));
            holder.version.setText(String.format("%s(%s)",
                    kr.c(map, "sc_ver_name"), kr.c(map, "sc_ver_code")));

            if (kr.b(map, "selected")) {
                holder.checkmark.setVisibility(View.VISIBLE);
            } else {
                holder.checkmark.setVisibility(View.GONE);
            }
        }

        @Override
        public int getItemCount() {
            return importableProjects.size();
        }

        class ImportViewHolder extends RecyclerView.ViewHolder {

            public LinearLayout projectLayout;
            public ImageView icon;
            public TextView projectName;
            public TextView appName;
            public TextView packageName;
            public TextView version;
            public ImageView checkmark;

            public ImportViewHolder(View view) {
                super(view);
                projectLayout = (LinearLayout) view.findViewById(R.id.project_layout);
                projectName = (TextView) view.findViewById(R.id.project_name);
                icon = (ImageView) view.findViewById(R.id.img_icon);
                appName = (TextView) view.findViewById(R.id.app_name);
                packageName = (TextView) view.findViewById(R.id.package_name);
                version = (TextView) view.findViewById(R.id.project_version);
                checkmark = (ImageView) view.findViewById(R.id.img_selected);

                projectLayout.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (ki.a()) return;
                        selectedPosition = getLayoutPosition();
                        selectRow(selectedPosition);
                    }
                });
            }

            private void selectRow(int position) {
                if (importableProjects.size() <= 0) return;
                for (HashMap map : importableProjects) {
                    map.put("selected", false);
                }
                importableProjects.get(position).put("selected", true);
                importAdapter.notifyDataSetChanged();
            }
        }
    }

    // ------------------------------------------------------------------
    // Edge-to-edge insets (same plumbing as AppCompatManager / MaterialManager)
    // ------------------------------------------------------------------

    private void applyInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(root, new OnApplyWindowInsetsListener() {
            @NonNull
            @Override
            public WindowInsetsCompat onApplyWindowInsets(@NonNull View v,
                                                          @NonNull WindowInsetsCompat insets) {
                Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                        | WindowInsetsCompat.Type.displayCutout());
                appBar.setPadding(sb.left, sb.top, sb.right, 0);
                content.setPadding(dp(16) + sb.left, dp(8), dp(16) + sb.right, dp(96) + sb.bottom);
                return insets;
            }
        });
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    /** Sorts projects by sc_id descending (newest first). */
    class ProjectComparator implements Comparator<HashMap<String, Object>> {
        @Override
        public int compare(HashMap<String, Object> a, HashMap<String, Object> b) {
            return kr.c(a, "sc_id").compareTo(kr.c(b, "sc_id")) * (-1);
        }
    }
}