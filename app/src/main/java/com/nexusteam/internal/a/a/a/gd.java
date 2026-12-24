package com.nexusteam.internal;

import android.content.Context;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ProjectLibraryBean;
import com.nexusteam.internal.editor.manage.library.firebase.FirebaseActivity;

/**
 * Firebase setup step 2 — Project Settings.
 *
 * Three inputs:
 *   Project ID  → library.data
 *   App ID      → library.reserved1
 *   API Key     → library.reserved2
 *
 * All three are required — validated on "Next" (gf.a()).
 *
 * Implements {@link gf}.
 *
 * Readable rewrite. Java 7, AndroidX.
 */
public class gd extends LinearLayout implements gf {

    private EditText projectIdInput;
    private EditText appIdInput;
    private EditText apiKeyInput;

    // ------------------------------------------------------------------
    // gf interface
    // ------------------------------------------------------------------

    @Override
    public void b() {
        // No cleanup needed for this step
    }

    @Override
    public String getDocUrl() {
        return "https://docs.sketchware.io/docs/firebase-project-settings.html";
    }

    @Override
    public void setData(ProjectLibraryBean library) {
        if (library.data != null && library.data.length() > 0) {
            projectIdInput.setText(library.data);
        }
        if (library.reserved1 != null && library.reserved1.length() > 0) {
            appIdInput.setText(library.reserved1);
        }
        if (library.reserved2 != null && library.reserved2.length() > 0) {
            apiKeyInput.setText(library.reserved2);
        }
    }

    @Override
    public boolean a() {
        if (projectIdInput.getText().toString().trim().length() <= 0) {
            projectIdInput.requestFocus();
            showInputRequiredWarning();
            return false;
        }
        if (appIdInput.getText().toString().trim().length() <= 0) {
            appIdInput.requestFocus();
            showInputRequiredWarning();
            return false;
        }
        if (apiKeyInput.getText().toString().trim().length() > 0) {
            return true;
        }
        apiKeyInput.requestFocus();
        showInputRequiredWarning();
        return false;
    }

    @Override
    public void a(ProjectLibraryBean library) {
        library.data = projectIdInput.getText().toString().trim();
        library.reserved1 = appIdInput.getText().toString().trim();
        library.reserved2 = apiKeyInput.getText().toString().trim();
    }

    // ------------------------------------------------------------------
    // Init
    // ------------------------------------------------------------------

    public gd(FirebaseActivity activity) {
        super(activity);
        bindViews(activity);
    }

    private void bindViews(Context context) {
        kp.a(context, this, R.layout.manage_library_firebase_project_settings);
        kf.a(this, 600, 200, null);

        // Static labels
        ((TextView) findViewById(R.id.tv_title_project_id))
                .setText(kq.a().a(context, R.string.design_library_firebase_title_project_id));

        ((TextView) findViewById(R.id.tv_title_app_id))
                .setText(kq.a().a(context, R.string.design_library_firebase_title_app_id));

        ((TextView) findViewById(R.id.tv_title_api_key))
                .setText(kq.a().a(context, R.string.design_library_firebase_title_api_key));

        // Inputs
        projectIdInput = (EditText) findViewById(R.id.ed_input_project_id);
        appIdInput = (EditText) findViewById(R.id.ed_input_app_id);
        apiKeyInput = (EditText) findViewById(R.id.ed_input_api_key);
    }

    private void showInputRequiredWarning() {
        ke.a(getContext(),
                kq.a().a(getContext(),
                        R.string.design_library_firebase_message_not_input_text),
                1).show();
    }
}