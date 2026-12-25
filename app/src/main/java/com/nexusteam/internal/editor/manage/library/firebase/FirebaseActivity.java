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
import com.nexusteam.internal.ma;
import com.nexusteam.internal.mc;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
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
    private static final int REQ_IMPORT_JSON = 231;  // picker: google-services.json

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
    private Button importJsonButton;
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
        com.google.android.material.color.com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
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

        // Import from google-services.json (Firebase console → Project settings)
        importJsonButton = (Button) findViewById(R.id.btn_import_json);
        importJsonButton.setText("Import from google-services.json");
        importJsonButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                pickJsonFile();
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

        // Import buttons only on first step
        int importVisibility = step > 0 ? View.GONE : View.VISIBLE;
        importButton.setVisibility(importVisibility);
        if (importJsonButton != null) {
            importJsonButton.setVisibility(importVisibility);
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

    /**
     * Existing projects ki list banata hai.
     *
     * Pehle yeh `new lz(projectId).b()` se sirf mysc/ wali copy padhta tha
     * aur `useYn` pe seedha .equals() karta tha — isliye purane projects
     * (jinki library file bak/ me hai, ya jinke bean me useYn/array fields
     * null aate hain) list me hi nahi aate the. Ab wahi load path use hota
     * hai jo Manage Library screen use karti hai (ma.d → bak fallback),
     * aur firebase "configured" hai ya nahi yeh null-safe check se decide
     * hota hai (project id hona kaafi hai).
     */
    private void loadImportableProjects() throws Throwable {
        importableProjects = new ArrayList<>();
        for (HashMap<String, Object> map : mc.b()) {
            String projectId = kr.c(map, "sc_id");
            if (projectId == null || projectId.trim().length() == 0) {
                continue;
            }
            if (scId != null && projectId.equals(scId)) {
                continue;   // khud ka project list me nahi
            }
            ProjectLibraryBean setting = null;
            try {
                lz libraryStore = ma.d(projectId);   // bak fallback + cache, manager jaisa hi
                if (libraryStore != null) {
                    setting = libraryStore.c();
                }
            } catch (Throwable t) {
                t.printStackTrace();
            }
            if (setting == null) {
                continue;
            }
            String projectKey = setting.data == null ? "" : setting.data.trim();
            if (projectKey.length() == 0) {
                continue;   // firebase configure hi nahi hai
            }
            HashMap<String, Object> row = new HashMap<String, Object>(map);
            row.put("selected", Boolean.FALSE);
            row.put("firebase_setting", setting.clone());
            importableProjects.add(row);
        }
        if (importableProjects.size() > 0) {
            Collections.sort(importableProjects, new ProjectComparator());
        }
        importAdapter.notifyDataSetChanged();
    }

    // ------------------------------------------------------------------
    // Import from JSON (google-services.json)
    // ------------------------------------------------------------------

    /** File picker: Firebase console se download kiya hua google-services.json. */
    private void pickJsonFile() {
        try {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("*/*");   // kai pickers application/json hide karte hain
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(Intent.createChooser(intent, "Select google-services.json"),
                    REQ_IMPORT_JSON);
        } catch (Throwable t) {
            t.printStackTrace();
            ke.a(getApplicationContext(), "File picker open nahi ho paya: " + t.getMessage(), 1).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQ_IMPORT_JSON || resultCode != RESULT_OK
                || data == null || data.getData() == null) {
            return;
        }
        importFromJson(data.getData());
    }

    private void importFromJson(Uri uri) {
        String text;
        try {
            text = readText(uri);
        } catch (Throwable t) {
            t.printStackTrace();
            ke.a(getApplicationContext(), "JSON file read nahi hui: " + t.getMessage(), 1).show();
            return;
        }
        if (firebaseLibrary == null) {
            firebaseLibrary = new ProjectLibraryBean(ProjectLibraryBean.PROJECT_LIB_TYPE_FIREBASE);
        }
        try {
            applyGoogleServicesJson(text, firebaseLibrary);
        } catch (Throwable t) {
            t.printStackTrace();
            ke.a(getApplicationContext(), "Invalid google-services.json: " + t.getMessage(), 1).show();
            return;
        }
        // Sab fields bhar gaye + Firebase ON → seedha review step
        currentStep = STEP_REVIEW;
        showStep(STEP_REVIEW);
        ke.a(getApplicationContext(), "Firebase config import ho gaya (ON)", 0).show();
    }

    private String readText(Uri uri) throws Throwable {
        InputStream in = getContentResolver().openInputStream(uri);
        if (in == null) {
            throw new Exception("file open nahi hui");
        }
        BufferedReader reader = new BufferedReader(new InputStreamReader(in, "UTF-8"));
        StringBuilder sb = new StringBuilder();
        try {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
                sb.append('\n');
            }
        } finally {
            try {
                reader.close();
            } catch (Exception ignored) {
            }
        }
        return sb.toString();
    }

    /**
     * google-services.json (Firebase console → Project settings → Android app)
     * ko ProjectLibraryBean me bharta hai:
     *   project_info.project_id       → data      (project id)
     *   client[].client_info.mobilesdk_app_id → reserved1
     *   client[].api_key[].current_key        → reserved2
     *   project_info.storage_bucket            → reserved3
     */
    private void applyGoogleServicesJson(String text, ProjectLibraryBean library) throws Throwable {
        JSONObject root = new JSONObject(text);

        JSONObject projectInfo = root.optJSONObject("project_info");
        if (projectInfo == null) {
            throw new Exception("project_info section missing");
        }

        String projectId = optString(projectInfo, "project_id");
        String bucket = optString(projectInfo, "storage_bucket");
        String databaseUrl = optString(projectInfo, "firebase_url");

        if (projectId.length() == 0 && databaseUrl.length() > 0) {
            projectId = hostToProjectId(databaseUrl);
        }
        if (projectId.length() == 0 && bucket.length() > 0) {
            projectId = hostToProjectId(bucket);
        }
        if (projectId.length() == 0) {
            throw new Exception("project_info.project_id missing");
        }

        JSONObject client = pickClient(root.optJSONArray("client"));
        String appId = "";
        String apiKey = "";
        if (client != null) {
            JSONObject clientInfo = client.optJSONObject("client_info");
            if (clientInfo != null) {
                appId = optString(clientInfo, "mobilesdk_app_id");
            }
            JSONArray keys = client.optJSONArray("api_key");
            if (keys != null && keys.length() > 0) {
                JSONObject keyObj = keys.optJSONObject(0);
                if (keyObj != null) {
                    apiKey = optString(keyObj, "current_key");
                }
            }
        }
        if (appId.length() == 0) {
            throw new Exception("client_info.mobilesdk_app_id missing");
        }
        if (bucket.length() == 0) {
            bucket = projectId + ".appspot.com";
        }

        library.libType = ProjectLibraryBean.PROJECT_LIB_TYPE_FIREBASE;
        library.data = projectId;
        library.reserved1 = appId;
        library.reserved2 = apiKey;
        library.reserved3 = bucket;
        library.useYn = ProjectLibraryBean.LIB_USE_Y;
        if (library.adUnits == null) {
            library.adUnits = new ArrayList<com.nexusteam.internal.beans.AdUnitBean>();
        }
        if (library.testDevices == null) {
            library.testDevices = new ArrayList<com.nexusteam.internal.beans.AdTestDeviceBean>();
        }
    }

    /** Pehla client jo android hai; package name wala mile to wahi. */
    private JSONObject pickClient(JSONArray clients) {
        if (clients == null || clients.length() == 0) {
            return null;
        }
        JSONObject first = clients.optJSONObject(0);
        for (int i = 0; i < clients.length(); i++) {
            JSONObject client = clients.optJSONObject(i);
            if (client == null) {
                continue;
            }
            JSONObject clientInfo = client.optJSONObject("client_info");
            if (clientInfo == null) {
                continue;
            }
            JSONObject androidInfo = clientInfo.optJSONObject("android_client_info");
            if (androidInfo != null && optString(androidInfo, "package_name").length() > 0) {
                return client;
            }
        }
        return first;
    }

    private static String optString(JSONObject obj, String key) {
        if (obj == null || obj.isNull(key)) {
            return "";
        }
        return obj.optString(key, "").trim();
    }

    /** "https://x-default-rtdb.firebaseio.com" / "x.appspot.com" → "x" */
    private static String hostToProjectId(String raw) {
        String s = raw.trim().toLowerCase();
        int scheme = s.indexOf("://");
        if (scheme >= 0) {
            s = s.substring(scheme + 3);
        }
        int slash = s.indexOf('/');
        if (slash > 0) {
            s = s.substring(0, slash);
        }
        String[] suffixes = {".firebaseio.com", ".firebasedatabase.app",
                ".firebasestorage.app", ".appspot.com"};
        for (int i = 0; i < suffixes.length; i++) {
            int idx = s.indexOf(suffixes[i]);
            if (idx > 0) {
                s = s.substring(0, idx);
                break;
            }
        }
        if (s.endsWith("-default-rtdb")) {
            s = s.substring(0, s.length() - "-default-rtdb".length());
        }
        return s;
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