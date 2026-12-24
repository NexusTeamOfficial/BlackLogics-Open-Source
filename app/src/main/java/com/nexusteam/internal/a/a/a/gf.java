package com.nexusteam.internal;

import com.nexusteam.internal.beans.ProjectLibraryBean;

/**
 * Contract for Firebase setup wizard step views.
 *
 * Implemented by:
 *   gd  → Step 2: Project settings (Project ID, App ID, API Key)
 *   ge  → Step 3: Storage bucket URL
 *   gc  → Step 4: Review / Enable toggle
 *
 * FirebaseActivity manages the wizard flow and calls these methods.
 *
 * Compare with {@link gb} (AdMob wizard):
 *   gb → AdMob steps (fx, fz, ga, fy) + setData()
 *   gf → Firebase steps (gd, ge, gc) + b()  (keyboard hide)
 */
public interface gf {

    /** Write collected data back to the library bean (called on step save). */
    void a(ProjectLibraryBean library);

    /** Validate step inputs. Return true if the user can proceed. */
    boolean a();

    /** Step cleanup (Firebase variant of gb's hide-keyboard hook). */
    void b();

    /** Documentation URL for this step, or "" if none. */
    String getDocUrl();
    void setData(ProjectLibraryBean library); 
}