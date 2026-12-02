package com.nexusteam.internal;

import android.content.Context;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ProjectLibraryBean;
import com.nexusteam.internal.editor.manage.library.firebase.FirebaseActivity;

/**
 * Firebase setup step 3 — Storage Bucket URL.
 *
 * Reads/writes ProjectLibraryBean.reserved3.
 *
 * Normalization on save:
 *   - trim whitespace
 *   - strip "gs://" prefix
 *   - strip trailing "/"
 *
 * Implements {@link gf}.
 *
 * Readable rewrite. Java 7, AndroidX.
 */
public class ge extends LinearLayout implements gf {

    private EditText storageUrlInput;

    // ------------------------------------------------------------------
    // gf interface
    // ------------------------------------------------------------------

    @Override
    public boolean a() {
        return true;
    }

    @Override
    public String getDocUrl() {
        return "https://docs.sketchware.io/docs/firebase-storage.html";
    }

    @Override
    public void setData(ProjectLibraryBean library) {
        if (library.reserved3 == null || library.reserved3.length() <= 0) {
            return;
        }
        storageUrlInput.setText(library.reserved3);
    }

    @Override
    public void a(ProjectLibraryBean library) {
        String input = storageUrlInput.getText().toString().trim();
        if (input.isEmpty()) {
            return;
        }

        String normalized = input;

        // Strip "gs://" prefix
        if (normalized.startsWith("gs://")) {
            normalized = normalized.replaceFirst("gs://", "");
        }

        // Strip trailing "/"
        if (normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.lastIndexOf("/"));
        }

        library.reserved3 = normalized;
    }

    @Override
    public void b() {
        ki.a(getContext(), storageUrlInput);
    }

    // ------------------------------------------------------------------
    // Init
    // ------------------------------------------------------------------

    public ge(FirebaseActivity activity) {
        super(activity);
        bindViews(activity);
    }

    private void bindViews(Context context) {
        kp.a(context, this, R.layout.manage_library_firebase_storage_url_settings);
        kf.a(this, 600, 200, null);

        ((TextView) findViewById(R.id.tv_title_storage_url))
                .setText(kq.a().a(context,
                        R.string.design_library_firebase_title_storage_bucket_url));

        storageUrlInput = (EditText) findViewById(R.id.ed_input_storage_url);
    }
}