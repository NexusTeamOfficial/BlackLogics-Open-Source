package com.nexusteam.internal.editor.manage.library.firebase;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuthProvider;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ProjectLibraryBean;
import com.nexusteam.internal.fe;
import com.nexusteam.internal.gc;
import com.nexusteam.internal.gd;
import com.nexusteam.internal.ge;
import com.nexusteam.internal.gf;
import com.nexusteam.internal.kd;
import com.nexusteam.internal.ke;
import com.nexusteam.internal.ki;
import com.nexusteam.internal.kp;
import com.nexusteam.internal.kq;
import com.nexusteam.internal.kr;
import com.nexusteam.internal.ky;
import com.nexusteam.internal.lib.base.BaseAppCompatActivity;
import com.nexusteam.internal.lib.ui.CircleImageView;
import com.nexusteam.internal.lz;
import com.nexusteam.internal.mc;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;

/**
 * Firebase setup wizard — 3 steps:
 *   1. Project settings (gd)
 *   2. Storage bucket URL (ge)
 *   3. Review + enable toggle (gc)
 *
 * Step 4 (import from other project) is a dialog opened via
 * "Import from other project" button.
 *
 * Readable rewrite. Java 7, AndroidX.
 */
public class FirebaseActivity extends BaseAppCompatActivity
        implements View.OnClickListener {

    // Wizard steps
    private static final int STEP_PROJECT = 0;
    private static final int STEP_STORAGE = 1;
    private static final int STEP_REVIEW = 2;

    private static final int REQ_IMPORT = 0;   // (unused — kept for parity)

    // Views
    private CardView consoleCard;
    private TextView consoleLink;
    private TextView prevButton;
    private TextView nextButton;
    private TextView topTitle;
    private TextView stepTitle;
    private TextView stepDesc;
    private ImageView stepIcon;
    private ImageView backButton;
    private Button openDocButton;
    private Button importButton;
    private LinearLayout stepContainer;

    // State
    private String scId;
    private String step1Title, step2Title, step3Title;
    private String step1Desc, step2Desc, step3Desc;
    private String[] stepTitles;
    private String[] stepDescriptions;
    private int currentStep = STEP_PROJECT;

    private ProjectLibraryBean firebaseLibrary;
    private gf currentStepView;
    private ImportAdapter importAdapter;
    private ArrayList<HashMap<String, Object>> importableProjects = new ArrayList<>();

    // ------------------------------------------------------------------
    // Lifecycle
    // ------------------------------------------------------------------

    @Override
    public void onCreate(Bundle savedInstanceState) {
        com.google.android.material.color.DynamicColors.applyToActivityIfAvailable(this);
        super.onCreate(savedInstanceState);
        overridePendingTransition(R.anim.ani_fade_in, R.anim.ani_fade_out);
        setContentView(R.layout.manage_library_firebase_m3);

        if (savedInstanceState != null) {
            scId = savedInstanceState.getString("sc_id");
        } else {
            scId = getIntent().getStringExtra("sc_id");
        }

        // Step titles / descs
        step1Title = kq.a().a(getApplicationContext(), R.string.design_library_firebase_setting_step1_title);
        step2Title = kq.a().a(getApplicationContext(), R.string.design_library_firebase_setting_step2_title);
        step3Title = kq.a().a(getApplicationContext(), R.string.design_library_firebase_setting_step3_title);
        step1Desc = kq.a().a(getApplicationContext(), R.string.design_library_firebase_setting_step1_desc);
        step2Desc = kq.a().a(getApplicationContext(), R.string.design_library_firebase_setting_step2_desc);
        step3Desc = kq.a().a(getApplicationContext(), R.string.design_library_firebase_setting_step3_desc);

        stepTitles = new String[]{step1Title, step2Title, step3Title};
        stepDescriptions = new String[]{step1Desc, step2Desc, step3Desc};

        // Bind views
        consoleCard = (CardView) findViewById(R.id.cv_console);
        consoleCard.setOnClickListener(this);

        consoleLink = (TextView) findViewById(R.id.tv_goto_console);
        consoleLink.setText(kq.a().a(getApplicationContext(),
                R.string.design_library_firebase_button_goto_firebase_console));

        prevButton = (TextView) findViewById(R.id.tv_prevbtn);
        prevButton.setText(kq.a().a(getApplicationContext(), R.string.common_word_prev));
        prevButton.setOnClickListener(this);

        nextButton = (TextView) findViewById(R.id.tv_nextbtn);
        nextButton.setText(kq.a().a(getApplicationContext(), R.string.common_word_next));
        nextButton.setOnClickListener(this);

        topTitle = (TextView) findViewById(R.id.tv_toptitle);
        stepTitle = (TextView) findViewById(R.id.tv_step_title);
        stepDesc = (TextView) findViewById(R.id.tv_step_desc);

        stepIcon = (ImageView) findViewById(R.id.icon);
        stepIcon.setImageResource(R.drawable.widget_firebase);

        backButton = (ImageView) findViewById(R.id.img_backbtn);
        backButton.setOnClickListener(this);

        openDocButton = (Button) findViewById(R.id.btn_open_doc);
        openDocButton.setText(kq.a().a(getApplicationContext(),
                R.string.common_word_go_to_documentation));
        openDocButton.setOnClickListener(this);

        importButton = (Button) findViewById(R.id.btn_import);
        importButton.setText(kq.a().a(getApplicationContext(),
                R.string.design_library_button_import_from_other_project));
        importButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                try {
                    showImportDialog();
                } catch (Throwable t) {
                    t.printStackTrace();
                }
            }
        });

        stepContainer = (LinearLayout) findViewById(R.id.layout_container);
    }

    @Override
    protected void onPostCreate(@Nullable Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        firebaseLibrary = (ProjectLibraryBean) getIntent().getParcelableExtra(FirebaseAuthProvider.PROVIDER_ID);
        showStep(currentStep);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putString("sc_id", scId);
        super.onSaveInstanceState(outState);
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.ani_fade_in, R.anim.ani_fade_out);
    }

    // ------------------------------------------------------------------
    // Click handling
    // ------------------------------------------------------------------

    @Override
    public void onClick(View view) {
        if (ki.a()) return;

        switch (view.getId()) {
            case R.id.btn_open_doc:
                openStepDocumentation();
                break;
            case R.id.cv_console:
                openFirebaseConsole();
                break;
            case R.id.img_backbtn:
            case R.id.tv_prevbtn:
                onBackPressed();
                break;
            case R.id.tv_nextbtn:
                advanceStep();
                break;
        }
    }

    private void advanceStep() {
        if (!currentStepView.a()) {
            return;
        }
        currentStepView.a(firebaseLibrary);

        if (currentStep < STEP_REVIEW) {
            currentStep = currentStep + 1;
            showStep(currentStep);
        } else {
            Intent result = new Intent();
            result.putExtra(FirebaseAuthProvider.PROVIDER_ID, firebaseLibrary);
            setResult(RESULT_OK, result);
            finish();
        }
    }

    @Override
    public void onBackPressed() {
        if (currentStep > 0) {
            currentStep = currentStep - 1;
            showStep(currentStep);
        } else {
            setResult(RESULT_CANCELED);
            finish();
        }
    }

    // ------------------------------------------------------------------
    // Chrome intents
    // ------------------------------------------------------------------

    private void openStepDocumentation() {
        if (currentStepView.getDocUrl().isEmpty()) {
            return;
        }
        if (ky.d(getApplicationContext())) {
            try {
                Uri uri = Uri.parse("googlechrome://navigate?url=" + currentStepView.getDocUrl());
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
                kq.a().a(getApplicationContext(), R.string.common_message_check_network),
                0).show();
    }

    private void openFirebaseConsole() {
        if (ky.d(getApplicationContext())) {
            try {
                Uri uri = Uri.parse("googlechrome://navigate?url=https://console.firebase.google.com");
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
                kq.a().a(getApplicationContext(), R.string.common_message_check_network),
                0).show();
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
                        FirebaseActivity.this.startActivity(intent);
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
    // Step display
    // ------------------------------------------------------------------

    private void showStep(int step) {
        // Cleanup previous step
        if (currentStepView != null) {
            currentStepView.b();
        }

        // Header text
        if (step == STEP_REVIEW) {
            topTitle.setText(kq.a().a(getApplicationContext(), R.string.common_word_review));
            nextButton.setText(kq.a().a(getApplicationContext(), R.string.common_word_save));
        } else {
            topTitle.setText(kq.a().a(getApplicationContext(), R.string.common_word_step,
                    Integer.valueOf(step + 1)));
            nextButton.setText(kq.a().a(getApplicationContext(), R.string.common_word_next));
        }

        // Back / prev visibility
        if (step == STEP_PROJECT) {
            backButton.setVisibility(View.VISIBLE);
            prevButton.setVisibility(View.GONE);
        } else {
            backButton.setVisibility(View.GONE);
            prevButton.setVisibility(View.VISIBLE);
        }

        // Title / desc
        stepTitle.setText(stepTitles[step]);
        stepDesc.setText(stepDescriptions[step]);

        // Replace step content view
        stepContainer.removeAllViews();
        switch (step) {
            case STEP_PROJECT:
                consoleCard.setVisibility(View.VISIBLE);
                gd projectStep = new gd(this);
                stepContainer.addView(projectStep);
                projectStep.setData(firebaseLibrary);
                currentStepView = projectStep;
                break;

            case STEP_STORAGE:
                consoleCard.setVisibility(View.VISIBLE);
                ge storageStep = new ge(this);
                stepContainer.addView(storageStep);
                storageStep.setData(firebaseLibrary);
                currentStepView = storageStep;
                break;

            case STEP_REVIEW:
                consoleCard.setVisibility(View.GONE);
                gc reviewStep = new gc(this);
                stepContainer.addView(reviewStep);
                reviewStep.setData(firebaseLibrary);
                currentStepView = reviewStep;
                break;
        }

        // Doc button visibility
        if (currentStepView.getDocUrl().isEmpty()) {
            openDocButton.setVisibility(View.GONE);
        } else {
            openDocButton.setVisibility(View.VISIBLE);
        }

        // Import button only on first step
        if (step > 0) {
            importButton.setVisibility(View.GONE);
        } else {
            importButton.setVisibility(View.VISIBLE);
        }
    }

    // ------------------------------------------------------------------
    // Import dialog (from other project)
    // ------------------------------------------------------------------

    private void showImportDialog() throws Throwable {
        final kd dialog = new kd(this);
        dialog.a(kq.a().a(getApplicationContext(), R.string.design_library_title_select_project));
        dialog.a(R.drawable.widget_firebase);

        View content = kp.a((Context) this, R.layout.manage_library_popup_project_selector_m3);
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
                            firebaseLibrary = (ProjectLibraryBean) map.get("firebase_setting");
                            currentStep = STEP_REVIEW;
                            showStep(STEP_REVIEW);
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
            if (!projectId.equals(scId)) {   // as-is original check
                lz libraryStore = new lz(projectId);
                libraryStore.b();
                if (libraryStore.c().useYn.equals(ProjectLibraryBean.LIB_USE_Y)) {
                    map.put("firebase_setting", libraryStore.c().clone());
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

    public class ImportAdapter extends RecyclerView.Adapter<ImportAdapter.ViewHolder> {

        int selectedPosition = -1;

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            return new ViewHolder(
                    LayoutInflater.from(parent.getContext())
                            .inflate(R.layout.manage_library_popup_project_list_item_m3, parent, false));
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            HashMap map = (HashMap) importableProjects.get(position);
            String projectId = kr.c(map, "sc_id");

            holder.icon.setImageResource(R.drawable.default_icon);
            if (kr.b(map, "custom_icon")) {
                Uri iconUri;
                if (Build.VERSION.SDK_INT >= 24) {
                    iconUri = FileProvider.getUriForFile(
                            FirebaseActivity.this.getApplicationContext(),
                            FirebaseActivity.this.getPackageName() + ".provider",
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

        class ViewHolder extends RecyclerView.ViewHolder {

            public LinearLayout projectLayout;
            public CircleImageView icon;
            public TextView projectName;
            public TextView appName;
            public TextView packageName;
            public TextView version;
            public ImageView checkmark;

            public ViewHolder(View view) {
                super(view);
                projectLayout = (LinearLayout) view.findViewById(R.id.project_layout);
                projectName = (TextView) view.findViewById(R.id.project_name);
                icon = (CircleImageView) view.findViewById(R.id.img_icon);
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

    class ProjectComparator implements Comparator<HashMap<String, Object>> {
        @Override
        public int compare(HashMap<String, Object> a, HashMap<String, Object> b) {
            return kr.c(a, "sc_id").compareTo(kr.c(b, "sc_id")) * (-1);
        }
    }
}