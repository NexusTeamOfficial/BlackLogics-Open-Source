package com.nexusteam.internal;

import com.nexusteam.internal.beans.ProjectLibraryBean;

/**
 * Contract for the four AdMob wizard step views (fx / fy / fz / ga).
 *
 * Each step view:
 *   - validates its inputs before the user can proceed (a())
 *   - writes its collected data back into the bean (a(ProjectLibraryBean))
 *   - populates itself from the bean (setData(ProjectLibraryBean))
 *   - optionally exposes a documentation URL (getDocUrl)
 */
public interface gb {
    void a(ProjectLibraryBean library);
    boolean a();
    String getDocUrl();
    void setData(ProjectLibraryBean library);
}