package com.nexusteam.internal;

import android.content.Context;
import android.view.View;
import android.widget.TextView;

import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ProjectLibraryBean;

/**
 * Firebase-specific library row for ManageLibraryActivity.
 *
 * Extends the generic {@link fv} item and adds three "open in console" 
 * buttons that only make sense for Firebase:
 *   goToDatabaseButton → Open Firebase Database console
 *   goToAuthButton     → Open Firebase Authentication console
 *   goToStorageButton  → Open Firebase Storage console
 *
 * The buttons are hidden when the firebase library has no data 
 * (project id / data path) configured yet.
 *
 * Backward compatibility:
 *   The old field names {@code h}, {@code i}, {@code j} are kept as 
 *   deprecated aliases pointing to the same TextView instances. 
 *   Both names can be used safely; only one set should be attached 
 *   click listeners in practice.
 */
public class fw extends fv {

    /** Container holding the three console buttons. */
    View consoleButtonsContainer;

    /** "Go to Database" text button. */
    public TextView goToDatabaseButton;

    /** "Go to Authentication" text button. */
    public TextView goToAuthButton;

    /** "Go to Storage" text button. */
    public TextView goToStorageButton;

    // ------------------------------------------------------------------
    // Backward-compat aliases (old obfuscated names).
    // ManageLibraryActivity and any other caller using .h / .i / .j 
    // will still work. New code should use the readable names above.
    // ------------------------------------------------------------------

    /** @deprecated use {@link #goToDatabaseButton}. */
    @Deprecated
    public TextView h;

    /** @deprecated use {@link #goToAuthButton}. */
    @Deprecated
    public TextView i;

    /** @deprecated use {@link #goToStorageButton}. */
    @Deprecated
    public TextView j;

    public fw(Context context) {
        super(context);
    }

    @Override
    public void a(int layoutResId) {
        super.a(layoutResId);

        consoleButtonsContainer = findViewById(R.id.sub_layout);

        goToDatabaseButton = (TextView) findViewById(R.id.tv_goto_db);
        goToAuthButton     = (TextView) findViewById(R.id.tv_goto_auth);
        goToStorageButton  = (TextView) findViewById(R.id.tv_goto_storage);

        // Point the deprecated aliases at the same instances so both 
        // API surfaces stay in sync.
        h = goToDatabaseButton;
        i = goToAuthButton;
        j = goToStorageButton;
    }

    @Override
    public void setData(ProjectLibraryBean library) {
        super.setData(library);

        // No firebase project id / data → hide the console buttons row
        if (library.data == null || library.data.length() <= 0) {
            consoleButtonsContainer.setVisibility(View.GONE);
            return;
        }

        consoleButtonsContainer.setVisibility(View.VISIBLE);
        goToDatabaseButton.setText(
                kq.a().a(getContext(),
                        R.string.design_library_firebase_button_goto_firebase_database));
        goToAuthButton.setText(
                kq.a().a(getContext(),
                        R.string.design_library_firebase_button_goto_firebase_authentication));
        goToStorageButton.setText(
                kq.a().a(getContext(),
                        R.string.design_library_firebase_button_goto_firebase_storage));
    }
}