package com.nexusteam.internal.editor.manage.library.firebase;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import com.google.android.material.materialswitch.MaterialSwitch;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;

import com.google.firebase.auth.FirebaseAuthProvider;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ProjectLibraryBean;
import com.nexusteam.internal.kd;
import com.nexusteam.internal.ke;
import com.nexusteam.internal.ki;
import com.nexusteam.internal.kq;
import com.nexusteam.internal.kv;
import com.nexusteam.internal.ky;
import com.nexusteam.internal.lib.base.BaseAppCompatActivity;

/**
 * Firebase manager — shows configured Firebase settings.
 *
 * Opening this screen after FirebaseActivity (wizard) finishes
 * returns the configured ProjectLibraryBean.
 *
 * Behavior:
 *   - Enable toggle (with confirmation on disable)
 *   - "Open Firebase console" button
 *   - Help menu → Chrome docs
 *   - Settings menu → re-run FirebaseActivity wizard
 *
 * Readable rewrite. Java 7, AndroidX.
 */
public class ManageFirebaseActivity extends BaseAppCompatActivity
        implements View.OnClickListener {

    private static final int REQ_EDIT_FIREBASE = 237;

    private LinearLayout enableRow;
    private MaterialSwitch enableSwitch;
    private TextView projectIdView;
    private TextView appIdView;
    private TextView apiKeyView;
    private TextView storageUrlView;
    private Toolbar toolbar;
    private Button openConsoleButton;

    private kv preferences;
    private ProjectLibraryBean firebaseLibrary;

    // ------------------------------------------------------------------
    // Lifecycle
    // ------------------------------------------------------------------

    @Override
    public void onCreate(Bundle savedInstanceState) {
        com.google.android.material.color.com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.manage_library_manage_firebase_m3);

        // Toolbar
        toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle(
                kq.a().a(this.K, R.string.design_library_firebase_title_firebase_manager));
        getSupportActionBar().setHomeButtonEnabled(true);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (ki.a()) return;
                ManageFirebaseActivity.this.onBackPressed();
            }
        });

        preferences = new kv(getApplicationContext(), "P1");

        // Firebase library bean from intent
        firebaseLibrary = (ProjectLibraryBean) getIntent().getParcelableExtra(FirebaseAuthProvider.PROVIDER_ID);

        // Enable toggle
        enableRow = (LinearLayout) findViewById(R.id.layout_switch);
        enableRow.setOnClickListener(this);
        enableSwitch = (MaterialSwitch) findViewById(R.id.lib_switch);

        // Static labels
        ((TextView) findViewById(R.id.tv_enable))
                .setText(kq.a().a(getApplicationContext(),
                        R.string.design_library_settings_title_enabled));

        ((TextView) findViewById(R.id.tv_title_project_id))
                .setText(kq.a().a(this.K, R.string.design_library_firebase_title_project_id));

        ((TextView) findViewById(R.id.tv_title_app_id))
                .setText(kq.a().a(this.K, R.string.design_library_firebase_title_app_id));

        ((TextView) findViewById(R.id.tv_title_api_key))
                .setText(kq.a().a(this.K, R.string.design_library_firebase_title_api_key));

        ((TextView) findViewById(R.id.tv_title_storage_url))
                .setText(kq.a().a(this.K, R.string.design_library_firebase_title_storage_bucket_url));

        // Values
        projectIdView = (TextView) findViewById(R.id.tv_project_id);
        appIdView = (TextView) findViewById(R.id.tv_app_id);
        apiKeyView = (TextView) findViewById(R.id.tv_api_key);
        storageUrlView = (TextView) findViewById(R.id.tv_storage_url);

        // Console button
        openConsoleButton = (Button) findViewById(R.id.btn_console);
        openConsoleButton.setText(
                kq.a().a(getApplicationContext(),
                        R.string.design_library_firebase_button_goto_firebase_console));
        openConsoleButton.setOnClickListener(this);

        refreshUi();
    }

    @Override
    protected void onPostCreate(@Nullable Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    // ------------------------------------------------------------------
    // Menu
    // ------------------------------------------------------------------

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.manage_firebase_menu_m3, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case R.id.menu_firebase_help:
                openFirebaseDocs();
                break;
            case R.id.menu_firebase_settings:
                openFirebaseWizard();
                break;
        }
        return super.onOptionsItemSelected(item);
    }

    // ------------------------------------------------------------------
    // Click handling
    // ------------------------------------------------------------------

    @Override
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.btn_console) {
            openFirebaseConsole();
            return;
        }
        if (id != R.id.layout_switch) return;

        // Toggle switch first
        enableSwitch.setChecked(!enableSwitch.isChecked());

        // Disabling while enabled → confirm
        if (ProjectLibraryBean.LIB_USE_Y.equals(firebaseLibrary.useYn)
                && !enableSwitch.isChecked()) {
            showDisableConfirmation();
        } else {
            // Switch and bean were out of sync: make both say "enabled".
            firebaseLibrary.useYn = ProjectLibraryBean.LIB_USE_Y;
            enableSwitch.setChecked(true);
        }
    }

    // ------------------------------------------------------------------
    // Activity result
    // ------------------------------------------------------------------

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == REQ_EDIT_FIREBASE && resultCode == RESULT_OK) {
            applyFirebaseResult((ProjectLibraryBean) data.getParcelableExtra(FirebaseAuthProvider.PROVIDER_ID));
        }
    }

    private void openFirebaseWizard() {
        Intent intent = new Intent(getApplicationContext(), FirebaseActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        intent.putExtra(FirebaseAuthProvider.PROVIDER_ID, firebaseLibrary);
        startActivityForResult(intent, REQ_EDIT_FIREBASE);
    }

    private void applyFirebaseResult(ProjectLibraryBean library) {
        this.firebaseLibrary = library;
        refreshUi();
    }

    @Override
    public void onBackPressed() {
        getIntent().putExtra(FirebaseAuthProvider.PROVIDER_ID, firebaseLibrary);
        setResult(RESULT_OK, getIntent());
        super.onBackPressed();
    }

    // ------------------------------------------------------------------
    // UI refresh
    // ------------------------------------------------------------------

    private void refreshUi() {
        enableSwitch.setChecked(ProjectLibraryBean.LIB_USE_Y.equals(firebaseLibrary.useYn));
        if (firebaseLibrary.data != null && firebaseLibrary.data.length() > 0) {
            projectIdView.setText(firebaseLibrary.data);
        }
        if (firebaseLibrary.reserved1 != null && firebaseLibrary.reserved1.length() > 0) {
            appIdView.setText(firebaseLibrary.reserved1);
        }
        if (firebaseLibrary.reserved2 != null && firebaseLibrary.reserved2.length() > 0) {
            apiKeyView.setText(firebaseLibrary.reserved2);
        }
        if (firebaseLibrary.reserved3 != null && firebaseLibrary.reserved3.length() > 0) {
            storageUrlView.setText(firebaseLibrary.reserved3);
        }
    }

    // ------------------------------------------------------------------
    // Disable confirmation
    // ------------------------------------------------------------------

    private void showDisableConfirmation() {
        final kd dialog = new kd(this);
        dialog.a(kq.a().a(getApplicationContext(), R.string.common_word_warning));
        dialog.a(R.drawable.delete_96);
        dialog.b(kq.a().a(getApplicationContext(),
                R.string.design_library_firebase_dialog_description_confirm_uncheck_firebase));
        dialog.setCancelable(false);
        dialog.a(kq.a().a(getApplicationContext(), R.string.common_word_delete),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        firebaseLibrary.useYn = ProjectLibraryBean.LIB_USE_N;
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
    // Chrome intents
    // ------------------------------------------------------------------

    private void openFirebaseDocs() {
        try {
            preferences.a("P1I15", (Object) true);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            intent.setData(Uri.parse("googlechrome://navigate?url=https://docs.sketchware.io/docs/firebase-getting-started.html"));
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            intent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
            startActivity(intent);
        } catch (Exception e) {
            showChromeDialog();
        }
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
                        Intent intent = new Intent(Intent.ACTION_VIEW);
                        intent.setData(Uri.parse("market://details?id=com.android.chrome"));
                        ManageFirebaseActivity.this.startActivity(intent);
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
}