package com.nexusteam.internal.editor.manage.library.admob;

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
import androidx.appcompat.widget.AppCompatImageView;
import androidx.cardview.widget.CardView;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.auth.api.Auth;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.AccountPicker;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.common.api.Scope;
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.jackson2.JacksonFactory;
import com.google.api.services.adsense.AdSense;
import com.google.api.services.adsense.AdSenseScopes;
import com.google.api.services.adsense.model.Account;
import com.google.api.services.adsense.model.Accounts;
import com.google.api.services.adsense.model.AdClient;
import com.google.api.services.adsense.model.AdUnit;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.AdUnitBean;
import com.nexusteam.internal.beans.ProjectLibraryBean;
import com.nexusteam.internal.fe;
import com.nexusteam.internal.fx;
import com.nexusteam.internal.fy;
import com.nexusteam.internal.fz;
import com.nexusteam.internal.ga;
import com.nexusteam.internal.gb;
import com.nexusteam.internal.jq;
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
 * AdMob library setup wizard (4 steps):
 *   1. AdMob signup
 *   2. Add app
 *   3. Create ad unit
 *   4. Import from another project (AdSense API — deprecated but kept as-is)
 *
 * Readable rewrite of the decompiled class. Java 7, AndroidX.
 * AdSense imports and logic are intentionally kept as-is (see note
 * in onConnectionFailed and importProjects()).
 *
 * Internal classes used:
 *   kq  - string resources   ke - toast helper    ki - debounce helper
 *   kd  - dialog             kp - inflate helper  ky - network check
 *   kr  - metadata map helper (kr.c / kr.b)
 *   mc  - global project list (mc.a / mc.b)
 *   lz  - project library store
 *   fe  - project paths
 *   gb  - step data view interface (fx / fy / fz / ga implementations)
 */
public class AdmobActivity extends BaseAppCompatActivity
        implements View.OnClickListener, GoogleApiClient.OnConnectionFailedListener {

    // Wizard step indexes
    private static final int STEP_SIGNUP = 0;
    private static final int STEP_ADD_APP = 1;
    private static final int STEP_AD_UNIT = 2;
    private static final int STEP_IMPORT = 3;

    // Activity result codes
    private static final int REQ_GOOGLE_SIGN_IN = 109;
    private static final int REQ_ACCOUNT_PICKER = 112;
    private static final int REQ_ADSENSE_PERMISSION = 235;

    // ------------------------------------------------------------------
    // State
    // ------------------------------------------------------------------

    private String scId;
    private String step1Title;
    private String step2Title;
    private String step3Title;
    private String step4Title;
    private String step1Desc;
    private String step2Desc;
    private String step3Desc;
    private String step4Desc;

    private CardView consoleCard;
    private TextView consoleLink;
    private TextView prevButton;
    private ImageView stepIcon;
    private TextView topTitle;
    private TextView nextButton;
    private ImageView backButton;
    private TextView stepTitle;
    private TextView stepDesc;
    private Button openDocButton;
    private Button importButton;
    private LinearLayout stepContainer;

    private String[] stepTitles;
    private String[] stepDescriptions;

    private gb stepData;
    private int currentStep = STEP_SIGNUP;

    private String scopeAdsenseReadonly = AdSenseScopes.ADSENSE_READONLY;
    private Scope adsenseScope = new Scope(this.scopeAdsenseReadonly);

    private ProjectLibraryBean admobLibrary;
    private ArrayList<AdUnitBean> fetchedAdUnits = new ArrayList<>();

    private GoogleApiClient googleApiClient;
    private GoogleSignInAccount signedInAccount;
    private GoogleAccountCredential adsenseCredential;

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
        setContentView(R.layout.manage_library_admob_m3);

        if (savedInstanceState != null) {
            scId = savedInstanceState.getString("sc_id");
        } else {
            scId = getIntent().getStringExtra("sc_id");
        }

        // Step titles / descriptions
        step1Title = kq.a().a(getApplicationContext(), R.string.design_library_admob_setting_step1_title);
        step2Title = kq.a().a(getApplicationContext(), R.string.design_library_admob_setting_step2_title);
        step3Title = kq.a().a(getApplicationContext(), R.string.design_library_admob_setting_step3_title);
        step4Title = kq.a().a(getApplicationContext(), R.string.design_library_admob_setting_step4_title);
        step1Desc = kq.a().a(getApplicationContext(), R.string.design_library_admob_setting_step1_desc);
        step2Desc = kq.a().a(getApplicationContext(), R.string.design_library_admob_setting_step2_desc);
        step3Desc = kq.a().a(getApplicationContext(), R.string.design_library_admob_setting_step3_desc);
        step4Desc = kq.a().a(getApplicationContext(), R.string.design_library_admob_setting_step4_desc);

        stepTitles = new String[]{step1Title, step2Title, step3Title, step4Title};
        stepDescriptions = new String[]{step1Desc, step2Desc, step3Desc, step4Desc};

        // Bind views
        consoleCard = (CardView) findViewById(R.id.cv_console);
        consoleCard.setOnClickListener(this);

        consoleLink = (TextView) findViewById(R.id.tv_goto_console);
        consoleLink.setText(kq.a().a(getApplicationContext(), R.string.design_library_admob_button_goto_setting));

        prevButton = (TextView) findViewById(R.id.tv_prevbtn);
        prevButton.setText(kq.a().a(getApplicationContext(), R.string.common_word_prev));
        prevButton.setOnClickListener(this);

        stepIcon = (ImageView) findViewById(R.id.icon);
        stepIcon.setImageResource(R.drawable.widget_admob);

        topTitle = (TextView) findViewById(R.id.tv_toptitle);
        nextButton = (TextView) findViewById(R.id.tv_nextbtn);
        nextButton.setText(kq.a().a(getApplicationContext(), R.string.common_word_next));
        nextButton.setOnClickListener(this);

        backButton = (ImageView) findViewById(R.id.img_backbtn);
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (ki.a()) return;
                AdmobActivity.this.onBackPressed();
            }
        });

        stepTitle = (TextView) findViewById(R.id.tv_step_title);
        stepDesc = (TextView) findViewById(R.id.tv_step_desc);

        openDocButton = (Button) findViewById(R.id.btn_open_doc);
        openDocButton.setText(kq.a().a(getApplicationContext(), R.string.common_word_go_to_documentation));
        openDocButton.setOnClickListener(this);

        importButton = (Button) findViewById(R.id.btn_import);
        importButton.setText(kq.a().a(getApplicationContext(), R.string.design_library_button_import_from_other_project));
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
        admobLibrary = (ProjectLibraryBean) getIntent().getParcelableExtra("admob");
        showStep(currentStep);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putString("sc_id", scId);
        super.onSaveInstanceState(outState);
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

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.ani_fade_in, R.anim.ani_fade_out);
    }

    @Override
    public void onConnectionFailed(ConnectionResult connectionResult) {
        // AS-IS: silent failure. AdSense API (deprecated 2023) may
        // not respond for new accounts. Import feature depends on it.
    }

    // ------------------------------------------------------------------
    // Click handling
    // ------------------------------------------------------------------

    @Override
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.btn_open_doc) {
            openDocumentation();
        } else if (id == R.id.cv_console) {
            openAdmobConsole();
        } else if (id == R.id.tv_nextbtn) {
            advanceStep();
        } else if (id == R.id.tv_prevbtn) {
            onBackPressed();
        }
    }

    private void advanceStep() {
        if (!stepData.a()) {
            return;
        }
        stepData.a(admobLibrary);
        if (currentStep < STEP_IMPORT) {
            currentStep = currentStep + 1;
            showStep(currentStep);
        } else {
            Intent result = new Intent();
            result.putExtra("admob", admobLibrary);
            setResult(RESULT_OK, result);
            finish();
        }
    }

    // ------------------------------------------------------------------
    // Chrome intents
    // ------------------------------------------------------------------

    private void openDocumentation() {
        if (stepData.getDocUrl().isEmpty()) {
            return;
        }
        if (ky.d(getApplicationContext())) {
            try {
                Uri uri = Uri.parse("googlechrome://navigate?url=" + stepData.getDocUrl());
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

    private void openAdmobConsole() {
        if (ky.d(getApplicationContext())) {
            try {
                Uri uri = Uri.parse("googlechrome://navigate?url=https://apps.admob.com/v2/home");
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
        dialog.a(kq.a().a(getApplicationContext(), R.string.common_word_ok), new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (ki.a()) return;
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse("market://details?id=com.android.chrome"));
                AdmobActivity.this.startActivity(intent);
                dialog.dismiss();
            }
        });
        dialog.b(kq.a().a(getApplicationContext(), R.string.common_word_cancel), new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    // ------------------------------------------------------------------
    // Step content
    // ------------------------------------------------------------------

    private void showStep(int step) {
        // Update header text
        if (step == STEP_IMPORT) {
            topTitle.setText(kq.a().a(getApplicationContext(), R.string.common_word_review));
            nextButton.setText(kq.a().a(getApplicationContext(), R.string.common_word_save));
        } else {
            topTitle.setText(kq.a().a(getApplicationContext(), R.string.common_word_step,
                    Integer.valueOf(step + 1)));
            nextButton.setText(kq.a().a(getApplicationContext(), R.string.common_word_next));
        }

        // Back / prev buttons
        if (step == STEP_SIGNUP) {
            backButton.setVisibility(View.VISIBLE);
            prevButton.setVisibility(View.GONE);
        } else {
            backButton.setVisibility(View.GONE);
            prevButton.setVisibility(View.VISIBLE);
        }

        // Title / description
        stepTitle.setText(stepTitles[step]);
        stepDesc.setText(stepDescriptions[step]);

        // Replace content view
        stepContainer.removeAllViews();
        switch (step) {
            case STEP_SIGNUP:
                consoleCard.setVisibility(View.VISIBLE);
                fx signupStep = new fx(this);
                stepContainer.addView(signupStep);
                signupStep.setData(admobLibrary);
                stepData = signupStep;
                break;

            case STEP_ADD_APP:
                consoleCard.setVisibility(View.GONE);
                fz addAppStep = new fz(this);
                stepContainer.addView(addAppStep);
                addAppStep.setData(admobLibrary);
                stepData = addAppStep;
                break;

            case STEP_AD_UNIT:
                consoleCard.setVisibility(View.GONE);
                ga adUnitStep = new ga(this);
                stepContainer.addView(adUnitStep);
                adUnitStep.setData(admobLibrary);
                stepData = adUnitStep;
                break;

            case STEP_IMPORT:
                consoleCard.setVisibility(View.GONE);
                fy importStep = new fy(this);
                stepContainer.addView(importStep);
                importStep.setData(admobLibrary);
                stepData = importStep;
                break;
        }

        // Doc button visibility
        if (stepData.getDocUrl().isEmpty()) {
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
    // AdSense auth / fetch (AS-IS — deprecated but kept)
    // ------------------------------------------------------------------

    /** Opens Google account picker. */
    public void openAccountPicker() {
        startActivityForResult(
                AccountPicker.newChooseAccountIntent(
                        null, null, new String[]{"com.google"}, false,
                        null, null, null, null),
                REQ_ACCOUNT_PICKER);
    }

    private void connectGoogleApiClient(String accountName) {
        if (googleApiClient != null) {
            if (googleApiClient.isConnected()) {
                googleApiClient.disconnect();
            }
            googleApiClient.stopAutoManage(this);
            googleApiClient = null;
        }
        try {
            googleApiClient = new GoogleApiClient.Builder(this)
                    .enableAutoManage(this, this)
                    .addApi(Auth.GOOGLE_SIGN_IN_API,
                            new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                                    .requestEmail()
                                    .setAccountName(accountName)
                                    .build())
                    .build();
            startActivityForResult(Auth.GoogleSignInApi.getSignInIntent(googleApiClient),
                    REQ_GOOGLE_SIGN_IN);
        } catch (Exception e) {
            e.printStackTrace();
            ke.b(getApplicationContext(),
                    kq.a().a(getApplicationContext(), R.string.account_error_failed_login), 0).show();
            finish();
        }
    }

    private void checkAdsensePermissionAndFetch() {
        if (!GoogleSignIn.hasPermissions(signedInAccount, adsenseScope)) {
            GoogleSignIn.requestPermissions(this, REQ_ADSENSE_PERMISSION,
                    signedInAccount, adsenseScope);
        } else {
            new CreateCredentialTask(getApplicationContext()).execute();
        }
    }

    /** Sets up the AdSense OAuth credential. */
    class CreateCredentialTask extends jq {
        public CreateCredentialTask(Context context) {
            super(context);
            AdmobActivity.this.a(this);
            AdmobActivity.this.m();
        }

        @Override
        public void a() {
            GoogleAccountCredential credential = GoogleAccountCredential.usingOAuth2(
                    AdmobActivity.this.getApplicationContext(),
                    Collections.singleton(AdSenseScopes.ADSENSE_READONLY));
            credential.setSelectedAccount(signedInAccount.getAccount());
            adsenseCredential = credential;
        }

        @Override
        public void b() {
            AdmobActivity.this.o();
            startAdsenseFetch();
        }

        @Override
        public void a(String errorMessage) {
            AdmobActivity.this.o();
            showAdsenseErrorDialog();
        }

        @Override
        protected void onCancelled() {
            super.onCancelled();
        }
    }

    private void startAdsenseFetch() {
        if (adsenseCredential != null) {
            new FetchAdUnitsTask(getApplicationContext()).execute();
        }
    }

    /** Fetches AdSense accounts + ad clients + ad units. */
    class FetchAdUnitsTask extends jq {
        public FetchAdUnitsTask(Context context) {
            super(context);
            AdmobActivity.this.a(this);
            AdmobActivity.this.m();
            AdmobActivity.this.fetchedAdUnits = new ArrayList<>();
        }

        @Override
        public void a() {
            try {
                AdSense adsense = new AdSense.Builder(
                        new NetHttpTransport(),
                        new JacksonFactory(),
                        AdmobActivity.this.adsenseCredential)
                        .setApplicationName(AdmobActivity.this.getString(R.string.app_name))
                        .build();
                for (Account account : listAccounts(adsense)) {
                    for (AdClient adClient : listAdClients(adsense, account.getId())) {
                        fetchedAdUnits = listAdUnits(adsense, account.getId(), adClient.getId());
                    }
                }
            } catch (Exception ignored) {
                // AS-IS: silent — no AdSense API error surfaced
            }
        }

        @Override
        public void b() {
            AdmobActivity.this.o();
            if (stepData instanceof fx) {
                admobLibrary.adUnits = fetchedAdUnits;
                stepData.setData(admobLibrary);
            }
        }

        @Override
        public void a(String errorMessage) {
            AdmobActivity.this.o();
            showAdsenseErrorDialog();
        }
    }

    /** AS-IS: AdSense accounts().list() */
    private ArrayList<Account> listAccounts(AdSense adsense) throws java.io.IOException {
        ArrayList<Account> result = new ArrayList<>();
        Accounts accountsResponse = adsense.accounts().list()
                .setMaxResults(10)
                .setPageToken(null)
                .execute();
        Iterator<Account> it = accountsResponse.getItems().iterator();
        while (it.hasNext()) {
            result.add(it.next().clone());
        }
        accountsResponse.getNextPageToken();
        return result;
    }

    /** AS-IS: AdSense adclients().list() */
    private ArrayList<AdClient> listAdClients(AdSense adsense, String accountId) throws java.io.IOException {
        ArrayList<AdClient> result = new ArrayList<>();
        Iterator<AdClient> it = adsense.accounts().adclients().list(accountId)
                .setMaxResults(10)
                .setPageToken(null)
                .execute()
                .getItems().iterator();
        while (it.hasNext()) {
            result.add(it.next().clone());
        }
        return result;
    }

    /** AS-IS: AdSense adunits().list() */
    private ArrayList<AdUnitBean> listAdUnits(AdSense adsense, String accountId, String adClientId) throws java.io.IOException {
        ArrayList<AdUnitBean> result = new ArrayList<>();
        for (AdUnit adUnit : adsense.accounts().adunits().list(accountId, adClientId)
                .setMaxResults(100)
                .setPageToken(null)
                .execute()
                .getItems()) {
            result.add(new AdUnitBean(
                    adUnit.getId().replace(':', '/'),
                    adUnit.getName()));
        }
        return result;
    }

    // ------------------------------------------------------------------
    // Activity result
    // ------------------------------------------------------------------

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQ_GOOGLE_SIGN_IN) {
            if (resultCode == RESULT_OK) {
                signedInAccount = Auth.GoogleSignInApi.getSignInResultFromIntent(data).getSignInAccount();
                checkAdsensePermissionAndFetch();
            }
            return;
        }
        if (requestCode == REQ_ACCOUNT_PICKER) {
            if (resultCode == RESULT_OK) {
                connectGoogleApiClient(data.getStringExtra("authAccount"));
            }
            return;
        }
        if (requestCode == REQ_ADSENSE_PERMISSION && resultCode == RESULT_OK) {
            new CreateCredentialTask(getApplicationContext()).execute();
        }
    }

    // ------------------------------------------------------------------
    // Error dialog
    // ------------------------------------------------------------------

    private void showAdsenseErrorDialog() {
        final kd dialog = new kd(this);
        dialog.a(kq.a().a(getApplicationContext(), R.string.common_word_warning));
        dialog.a(R.drawable.break_warning_96_red);
        dialog.b(kq.a().a(getApplicationContext(), R.string.design_library_admob_message_failed_to_request,
                signedInAccount != null ? signedInAccount.getAccount().name : ""));
        dialog.a(kq.a().a(getApplicationContext(), R.string.common_word_ok), new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    // ------------------------------------------------------------------
    // Import from another project
    // ------------------------------------------------------------------

    private void showImportDialog() throws Throwable {
        final kd dialog = new kd(this);
        dialog.a(kq.a().a(getApplicationContext(), R.string.design_library_title_select_project));
        dialog.a(R.drawable.widget_admob);

        View content = kp.a((Context) this, R.layout.manage_library_popup_project_selector_m3);
        RecyclerView listView = (RecyclerView) content.findViewById(R.id.list);
        listView.setHasFixedSize(true);
        listView.setLayoutManager(new LinearLayoutManager(this));
        importAdapter = new ImportAdapter();
        listView.setAdapter(importAdapter);
        listView.setItemAnimator(new DefaultItemAnimator());

        loadImportableProjects();

        dialog.a(content);
        dialog.a(kq.a().a(getApplicationContext(), R.string.common_word_select), new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!ki.a() && importAdapter.selectedPosition >= 0) {
                    HashMap map = (HashMap) importableProjects.get(importAdapter.selectedPosition);
                    admobLibrary = (ProjectLibraryBean) map.get("admob_setting");
                    currentStep = STEP_IMPORT;
                    showStep(STEP_IMPORT);
                }
                dialog.dismiss();
            }
        });
        dialog.b(kq.a().a(getApplicationContext(), R.string.common_word_cancel), new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    /** AS-IS: reads all projects with AdMob enabled. */
    private void loadImportableProjects() throws Throwable {
        importableProjects = new ArrayList<>();
        for (HashMap<String, Object> map : mc.b()) {
            String projectId = kr.c(map, "sc_id");
            if (!projectId.equals(scId)) {   // AS-IS: string.equals(self) — no-op guard from decompile
                lz libraryStore = new lz(projectId);
                libraryStore.b();
                if (libraryStore.e().useYn.equals(ProjectLibraryBean.LIB_USE_Y)) {
                    map.put("admob_setting", libraryStore.e().clone());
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
    // Import list adapter
    // ------------------------------------------------------------------

    public class ImportAdapter extends RecyclerView.Adapter<ImportViewHolder> {

        int selectedPosition = -1;

        @Override
        public ImportViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            return new ImportViewHolder(
                    LayoutInflater.from(parent.getContext())
                            .inflate(R.layout.manage_library_popup_project_list_item_m3, parent, false));
        }

        @Override
        public void onBindViewHolder(ImportViewHolder holder, int position) {
            HashMap map = (HashMap) importableProjects.get(position);
            String projectId = kr.c(map, "sc_id");

            holder.icon.setImageResource(R.drawable.default_icon);
            if (kr.b(map, "custom_icon")) {
                Uri iconUri;
                if (Build.VERSION.SDK_INT >= 24) {
                    iconUri = FileProvider.getUriForFile(
                            AdmobActivity.this.getApplicationContext(),
                            AdmobActivity.this.getPackageName() + ".provider",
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

    }


    class ImportViewHolder extends RecyclerView.ViewHolder {

        public LinearLayout projectLayout;
        public CircleImageView icon;
        public TextView projectName;
        public TextView appName;
        public TextView packageName;
        public TextView version;
        public ImageView checkmark;

        public ImportViewHolder(View view) {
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
                    importAdapter.selectedPosition = getLayoutPosition();
                    selectRow(importAdapter.selectedPosition);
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

    /** Sorts projects by sc_id descending (newest first). */
    class ProjectComparator implements Comparator<HashMap<String, Object>> {
        @Override
        public int compare(HashMap<String, Object> a, HashMap<String, Object> b) {
            return kr.c(a, "sc_id").compareTo(kr.c(b, "sc_id")) * (-1);
        }
    }
}