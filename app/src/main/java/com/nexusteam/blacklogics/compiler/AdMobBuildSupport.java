package com.nexusteam.blacklogics.compiler;

import com.nexusteam.blacklogics.builder.ApplicationLoader;
import com.nexusteam.blacklogics.utils.FileUtil;
import com.nexusteam.blacklogics.builder.model.Library;
import com.nexusteam.blacklogics.builder.model.Project;
import com.nexusteam.blacklogics.builder.util.Decompress;
import com.nexusteam.blacklogics.compiler.exception.CompilerException;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * AdMob local libs – same pattern as FirebaseBuildSupport.
 * assets/admob.zip → filesDir/temp/admob → project.getLibraries()
 *
 * Call from generateProjectSource() when AdMob library is enabled:
 *
 *   AdMobBuildSupport.setupIfEnabled(project, sc_id, progress);
 */
public final class AdMobBuildSupport {

    private static final String TAG = "AdMobBuild";

    public interface Progress {
        void onProgress(String message);
    }

    private AdMobBuildSupport() {}

    public static void setupIfEnabled(Project project, String scId, Progress progress) {
        if (project == null || scId == null || scId.trim().isEmpty()) return;
        if (!isAdMobEnabled(scId)) {
            log(project, "AdMob OFF");
            return;
        }
        keep(progress);
        try {
            enableAdMobLibraries(project, progress);
        } catch (Throwable t) {
            logErr(project, "AdMob libs failed: " + t.getMessage());
            t.printStackTrace();
        }
        keep(progress);
    }

    public static boolean isAdMobEnabled(String scId) {
        try {
            // ProjectLibraryBean type 2 = AdMob (same as ManageLibraryActivity)
            com.nexusteam.internal.beans.ProjectLibraryBean bean =
                    com.nexusteam.internal.ma.d(scId).e(); // AdMob = type 2 (lz.e())
            // Fallback: try common accessors
            if (bean == null) {
                try {
                    Object mgr = com.nexusteam.internal.ma.d(scId);
                    java.lang.reflect.Method[] ms = mgr.getClass().getMethods();
                    for (java.lang.reflect.Method m : ms) {
                        if (m.getParameterTypes().length == 0
                                && m.getReturnType().getName().contains("ProjectLibraryBean")) {
                            Object o = m.invoke(mgr);
                            if (o instanceof com.nexusteam.internal.beans.ProjectLibraryBean) {
                                com.nexusteam.internal.beans.ProjectLibraryBean b =
                                        (com.nexusteam.internal.beans.ProjectLibraryBean) o;
                                if (b.libType == 2) { // AdMob
                                    bean = b;
                                    break;
                                }
                            }
                        }
                    }
                } catch (Throwable ignored) {}
            }
            return bean != null
                    && com.nexusteam.internal.beans.ProjectLibraryBean.LIB_USE_Y.equals(bean.useYn);
        } catch (Throwable t) {
            // If detection fails, still allow manual force via enableAdMobLibraries
            return false;
        }
    }

    public static void enableAdMobLibraries(Project project, Progress progress)
            throws CompilerException {
        if (project == null) throw new CompilerException("Project is null");
        keep(progress);

        String destPath = ApplicationLoader.applicationContext.getFilesDir()
                .getAbsolutePath() + "/temp/admob";
        File destDir = new File(destPath);
        File marker = new File(destDir, ".extracted_ok");

        boolean ok = marker.exists() && destDir.isDirectory()
                && destDir.listFiles() != null && destDir.listFiles().length > 3;

        if (!ok) {
            log(project, "AdMob first extract assets/admob.zip");
            keep(progress);
            if (!destDir.exists() && !destDir.mkdirs()) {
                throw new CompilerException("Cannot create admob dir");
            }
            try {
                Decompress.unzipFromAssets(
                        ApplicationLoader.applicationContext, "admob.zip", destPath);
            } catch (Exception e) {
                throw new CompilerException("AdMob unzip failed: " + e.getMessage());
            }
            try {
                FileOutputStream fos = new FileOutputStream(marker);
                fos.write(("ok@" + System.currentTimeMillis()).getBytes());
                fos.close();
            } catch (Exception ignored) {}
            keep(progress);
        } else {
            log(project, "AdMob cache hit");
        }

        List<Library> libs = Library.fromFile(destDir);
        if (libs == null || libs.isEmpty()) {
            log(project, "No AdMob libraries found");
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
        log(project, "AdMob libraries added: " + added);
        keep(progress);
    }

    private static void keep(Progress p) {
        if (p != null) p.onProgress("Generating source code...");
    }

    private static void log(Project p, String m) {
        try { if (p != null && p.getLogger() != null) p.getLogger().d(TAG, m); } catch (Throwable ignored) {}
    }

    private static void logErr(Project p, String m) {
        try { if (p != null && p.getLogger() != null) p.getLogger().e(TAG, m); } catch (Throwable ignored) {}
    }
}
