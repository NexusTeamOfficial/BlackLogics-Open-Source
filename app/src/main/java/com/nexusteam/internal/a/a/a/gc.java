package com.nexusteam.internal;

import android.content.Context;
import android.view.View;
import android.widget.LinearLayout;
import com.google.android.material.materialswitch.MaterialSwitch;
import android.widget.TextView;

import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ProjectLibraryBean;
import com.nexusteam.internal.editor.manage.library.firebase.FirebaseActivity;

/**
 * Firebase setup step 4 — Review / Preview.
 *
 * Shows all collected config (project id, app id, api key, storage url)
 * and an enable/disable toggle. Writes useYn back to the bean.
 *
 * Implements {@link gf}.
 *
 * Readable rewrite. Java 7, AndroidX.
 */
public class gc extends LinearLayout implements gf {

    private FirebaseActivity firebaseActivity;
    private LinearLayout enableRow;
    private MaterialSwitch enableSwitch;
    private TextView projectIdView;
    private TextView appIdView;
    private TextView apiKeyView;
    private TextView storageUrlView;

    // ------------------------------------------------------------------
    // gf interface
    // ------------------------------------------------------------------

    @Override
    public boolean a() {
        return true;
    }

    @Override
    public void b() {
    }

    @Override
    public String getDocUrl() {
        return "";
    }

    @Override
    public void setData(ProjectLibraryBean library) {
        projectIdView.setText(library.data);
        appIdView.setText(library.reserved1);
        apiKeyView.setText(library.reserved2);
        storageUrlView.setText(library.reserved3);
        enableSwitch.setChecked(true);
    }

    @Override
    public void a(ProjectLibraryBean library) {
        if (enableSwitch.isChecked()) {
            library.useYn = ProjectLibraryBean.LIB_USE_Y;
        } else {
            library.useYn = ProjectLibraryBean.LIB_USE_N;
        }
    }

    // ------------------------------------------------------------------
    // Init
    // ------------------------------------------------------------------

    public gc(FirebaseActivity activity) {
        super(activity);
        this.firebaseActivity = activity;
        bindViews(activity);
    }

    private void bindViews(Context context) {
        kp.a(context, this, R.layout.manage_library_firebase_preview);
        kf.a(this, 600, 200, null);

        // Static labels
        ((TextView) findViewById(R.id.tv_enable))
                .setText(kq.a().a(context, R.string.design_library_settings_title_enabled));

        ((TextView) findViewById(R.id.tv_title_project_id))
                .setText(kq.a().a(context, R.string.design_library_firebase_title_project_id));

        ((TextView) findViewById(R.id.tv_title_app_id))
                .setText(kq.a().a(context, R.string.design_library_firebase_title_app_id));

        ((TextView) findViewById(R.id.tv_title_api_key))
                .setText(kq.a().a(context, R.string.design_library_firebase_title_api_key));

        ((TextView) findViewById(R.id.tv_title_storage_url))
                .setText(kq.a().a(context, R.string.design_library_firebase_title_storage_bucket_url));

        // Value views
        projectIdView = (TextView) findViewById(R.id.tv_project_id);
        appIdView = (TextView) findViewById(R.id.tv_app_id);
        apiKeyView = (TextView) findViewById(R.id.tv_api_key);
        storageUrlView = (TextView) findViewById(R.id.tv_storage_url);

        // Enable toggle
        enableSwitch = (MaterialSwitch) findViewById(R.id.lib_switch);
        enableSwitch.setChecked(true);
        enableRow = (LinearLayout) findViewById(R.id.layout_switch);
        enableRow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                enableSwitch.setChecked(!enableSwitch.isChecked());
            }
        });
    }
}