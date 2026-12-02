package com.nexusteam.blacklogics.compiler;

import com.nexusteam.blacklogics.builder.ApplicationLoader;
import com.nexusteam.blacklogics.builder.model.Library;
import com.nexusteam.blacklogics.builder.model.Project;
import com.nexusteam.blacklogics.builder.util.Decompress;
import com.nexusteam.blacklogics.compiler.exception.CompilerException;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Google Maps local libs – same pattern as FirebaseBuildSupport / AdMobBuildSupport.
 *
 * assets/googlemap.zip → filesDir/temp/googlemap → project.getLibraries()
 *
 * Detection: ma.d(scId).f()  → type 3 Google Map (ManageLibraryActivity)
 *
 * Call from generateProjectSource():
 *
 *   GoogleMapBuildSupport.setupIfEnabled(project, sc_id, progress);
 *
 * API key lives in ProjectLibraryBean.data — inject into manifest via
 * AndroidManifestGenerator / ProjectBuilder (meta-data com.google.android.geo.API_KEY).
 */
public final class GoogleMapBuildSupport {

    private static final String TAG = "GoogleMapBuild";

    public interface Progress {
        void onProgress(String message);
    }

    private GoogleMapBuildSupport() {}

    public static void setupIfEnabled(Project project, String scId, Progress progress) {
        if (project == null || scId == null || scId.trim().isEmpty()) return;
        if (!isGoogleMapEnabled(scId)) {
            log(project, "GoogleMap OFF");
            return;
        }
        keep(progress);
        try {
            enableGoogleMapLibraries(project, progress);
        } catch (Throwable t) {
            logErr(project, "GoogleMap libs failed: " + t.getMessage());
            t.printStackTrace();
        }
        keep(progress);
    }

    /** type 3 → ma.d(scId).f() per ManageLibraryActivity */
    public static boolean isGoogleMapEnabled(String scId) {
        try {
            com.nexusteam.internal.beans.ProjectLibraryBean bean =
                    com.nexusteam.internal.ma.d(scId).f();
            return bean != null
                    && com.nexusteam.internal.beans.ProjectLibraryBean.LIB_USE_Y.equals(bean.useYn);
        } catch (Throwable t) {
            return false;
        }
    }

    public static void enableGoogleMapLibraries(Project project, Progress progress)
            throws CompilerException {
        if (project == null) throw new CompilerException("Project is null");
        keep(progress);

        String destPath = ApplicationLoader.applicationContext.getFilesDir()
                .getAbsolutePath() + "/temp/googlemap";
        File destDir = new File(destPath);
        File marker = new File(destDir, ".extracted_ok");

        boolean ok = marker.exists() && destDir.isDirectory()
                && destDir.listFiles() != null && destDir.listFiles().length > 2;

        if (!ok) {
            log(project, "GoogleMap first extract assets/googlemap.zip");
            keep(progress);
            if (!destDir.exists() && !destDir.mkdirs()) {
                throw new CompilerException("Cannot create googlemap dir");
            }
            try {
                Decompress.unzipFromAssets(
                        ApplicationLoader.applicationContext, "googlemap.zip", destPath);
            } catch (Exception e) {
                throw new CompilerException("GoogleMap unzip failed: " + e.getMessage());
            }
            try {
                FileOutputStream fos = new FileOutputStream(marker);
                fos.write(("ok@" + System.currentTimeMillis()).getBytes());
                fos.close();
            } catch (Exception ignored) {}
            keep(progress);
        } else {
            log(project, "GoogleMap cache hit");
        }

        List<Library> libs = Library.fromFile(destDir);
        if (libs == null || libs.isEmpty()) {
            log(project, "No GoogleMap libraries found");
            return;
        }

        List<Library> projectLibs = project.getLibraries();
        if (projectLibs == null) {
            projectLibs = new ArrayList<Library>();
            project.setLibraries(projectLibs);
        }

        int added = 0;
        for (Library lib : libs) {
            if (lib == null || lib.getName() == null) continue;
            boolean exists = false;
            for (Library ex : projectLibs) {
                if (ex != null && lib.getName().equals(ex.getName())) {
                    exists = true;
                    break;
                }
            }
            if (!exists) {
                projectLibs.add(lib);
                added++;
            }
        }
        log(project, "GoogleMap libraries added: " + added);
        keep(progress);
    }

    private static void keep(Progress p) {
        if (p != null) p.onProgress("Generating source code...");
    }

    private static void log(Project p, String m) {
        try {
            if (p != null && p.getLogger() != null) p.getLogger().d(TAG, m);
        } catch (Throwable ignored) {}
    }

    private static void logErr(Project p, String m) {
        try {
            if (p != null && p.getLogger() != null) p.getLogger().e(TAG, m);
        } catch (Throwable ignored) {}
    }
}
