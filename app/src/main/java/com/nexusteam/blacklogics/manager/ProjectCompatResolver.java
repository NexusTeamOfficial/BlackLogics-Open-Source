package com.nexusteam.blacklogics.manager;

import com.nexusteam.internal.beans.ProjectLibraryBean;
import com.nexusteam.internal.ma;

/**
 * Single source of truth for AndroidX/AppCompat state of a project.
 *
 * Resolves the actual AndroidX status from {@link ProjectLibraryBean}
 * (compat library, type 1) instead of scattered per-generator flags.
 *
 * All generators (ResourceManager, AndroidManifestGenerator,
 * GradleConfigManager) must query this class instead of storing their
 * own useAndroidX flag.
 */
public final class ProjectCompatResolver {

    private ProjectCompatResolver() {}

    /** Returns true iff the compat (AppCompat/AndroidX) library is enabled. */
    public static boolean isAndroidXEnabled(String scId) {
        if (scId == null || scId.trim().isEmpty()) return false;
        try {
            ProjectLibraryBean compat = ma.d(scId.trim()).d();
            return compat != null
                    && ProjectLibraryBean.LIB_USE_Y.equals(compat.useYn);
        } catch (Throwable t) {
            return false;
        }
    }

    /** Enables or disables AndroidX for the given project. */
    public static void setAndroidXEnabled(String scId, boolean enabled) {
        if (scId == null || scId.trim().isEmpty()) return;
        try {
            ProjectLibraryBean compat = ma.d(scId.trim()).d();
            if (compat == null) {
                compat = new ProjectLibraryBean(1);
                ma.d(scId.trim()).b(compat);
            }
            compat.useYn = enabled
                    ? ProjectLibraryBean.LIB_USE_Y
                    : ProjectLibraryBean.LIB_USE_N;
            ma.d(scId.trim()).b(compat);
            ma.d(scId.trim()).i();
        } catch (Throwable ignored) {}
    }
}