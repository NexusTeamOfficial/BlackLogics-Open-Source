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
 * Full Firebase support for BlackLogics build chain.
 *
 * Call from CompilerAsyncTask.generateProjectSource() AFTER ProjectBuilder.buildProject():
 *
 *   publishProgress("Generating source code...");
 *   FirebaseBuildSupport.setupIfEnabled(project, sc_id, new FirebaseBuildSupport.Progress() {
 *       public void onProgress(String msg) {
 *           publishProgress("Generating source code...");
 *       }
 *   });
 *
 * Requires: assets/firebase.zip
 *
 * Config is ALWAYS written to:
 *   {ext}/.blacklogics/mysc/{sc_id}/app/google-services.json
 *   {ext}/.blacklogics/mysc/{sc_id}/app/src/main/res/values/firebase_config.xml
 */
public final class FirebaseBuildSupport {

    private static final String TAG = "FirebaseBuild";

    public interface Progress {
        void onProgress(String message);
    }

    private FirebaseBuildSupport() {}

    public static void setupIfEnabled(Project project, String scId, Progress progress) {
        if (project == null || scId == null || scId.trim().isEmpty()) {
            return;
        }
        scId = scId.trim();

        if (!isFirebaseEnabled(scId)) {
            log(project, "Firebase OFF for sc_id=" + scId);
            return;
        }

        keepProgress(progress);
        log(project, "Firebase ON → loading libraries + config");

        try {
            enableFirebaseLibraries(project, progress);
        } catch (Throwable t) {
            logErr(project, "enableFirebaseLibraries failed: " + t.getMessage());
            t.printStackTrace();
        }

        keepProgress(progress);

        try {
            writeConfigFiles(project, scId);
        } catch (Throwable t) {
            logErr(project, "writeConfigFiles failed: " + t.getMessage());
            t.printStackTrace();
        }

        keepProgress(progress);
        log(project, "Firebase setup finished");
    }

    public static boolean isFirebaseEnabled(String scId) {
        try {
            com.nexusteam.internal.beans.ProjectLibraryBean fb =
                    com.nexusteam.internal.ma.d(scId).c();
            return fb != null
                    && com.nexusteam.internal.beans.ProjectLibraryBean.LIB_USE_Y
                    .equals(fb.useYn);
        } catch (Throwable t) {
            return false;
        }
    }

    public static void enableFirebaseLibraries(Project project, Progress progress)
            throws CompilerException {

        if (project == null) {
            throw new CompilerException("Project is null");
        }

        keepProgress(progress);

        String destinationPath = ApplicationLoader.applicationContext
                .getFilesDir().getAbsolutePath() + "/temp/firebase";
        File destinationDir = new File(destinationPath);
        File markerFile = new File(destinationDir, ".extracted_ok");

        boolean alreadyExtracted = markerFile.exists()
                && destinationDir.exists()
                && destinationDir.isDirectory()
                && destinationDir.listFiles() != null
                && destinationDir.listFiles().length > 5;

        if (alreadyExtracted) {
            log(project, "Firebase cache hit: " + destinationPath);
        } else {
            log(project, "Firebase first extract: assets/firebase.zip");
            keepProgress(progress);

            if (!destinationDir.exists() && !destinationDir.mkdirs()) {
                throw new CompilerException("Cannot create Firebase dir: " + destinationPath);
            }

            try {
                Decompress.unzipFromAssets(
                        ApplicationLoader.applicationContext,
                        "firebase.zip",
                        destinationPath
                );
            } catch (Exception e) {
                e.printStackTrace();
                throw new CompilerException("Firebase unzip failed: " + e.getMessage());
            }

            try {
                FileOutputStream fos = new FileOutputStream(markerFile);
                fos.write(("ok@" + System.currentTimeMillis()).getBytes());
                fos.close();
            } catch (Exception ignored) {
            }

            keepProgress(progress);
        }

        if (!destinationDir.exists() || destinationDir.listFiles() == null
                || destinationDir.listFiles().length == 0) {
            throw new CompilerException("Firebase dir empty: " + destinationPath);
        }

        List<Library> firebaseLibraries = Library.fromFile(destinationDir);
        if (firebaseLibraries == null || firebaseLibraries.isEmpty()) {
            log(project, "No Firebase Library objects from " + destinationPath);
            return;
        }

        List<Library> projectLibraries = project.getLibraries();
        if (projectLibraries == null) {
            projectLibraries = new ArrayList<Library>();
            project.setLibraries(projectLibraries);
        }

        int added = 0;
        for (int i = 0; i < firebaseLibraries.size(); i++) {
            Library lib = firebaseLibraries.get(i);
            if (lib == null || lib.getName() == null) continue;

            boolean exists = false;
            for (int j = 0; j < projectLibraries.size(); j++) {
                Library existing = projectLibraries.get(j);
                if (existing != null && lib.getName().equals(existing.getName())) {
                    exists = true;
                    break;
                }
            }
            if (!exists) {
                projectLibraries.add(lib);
                added++;
            }
        }

        log(project, "Firebase libraries added: " + added
                + " (project total libs: " + projectLibraries.size() + ")");
        keepProgress(progress);
    }

    /**
     * ALWAYS writes under:
     *   {storage}/.blacklogics/mysc/{scId}/app/...
     * so ProjectBuilder / AAPT2 pick them up with the rest of the project sources.
     */
    public static void writeConfigFiles(Project project, String scId) {
        String packageName = null;
        try {
            packageName = project.getPackageName();
        } catch (Throwable ignored) {
        }

        String projectRoot = FileUtil.getExternalStorageDir()
                + "/.blacklogics/mysc/" + scId;

        File rootDir = new File(projectRoot);
        if (!rootDir.exists()) {
            rootDir.mkdirs();
        }

        com.nexusteam.blacklogics.generator.source.FirebaseConfigGenerator
                .generateAll(scId, packageName, projectRoot);

        log(project, "Firebase config written under: " + projectRoot
                + "/app/google-services.json and .../res/values/firebase_config.xml");
    }

    private static void keepProgress(Progress progress) {
        if (progress != null) {
            progress.onProgress("Generating source code...");
        }
    }

    private static void log(Project project, String msg) {
        try {
            if (project != null && project.getLogger() != null) {
                project.getLogger().d(TAG, msg);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void logErr(Project project, String msg) {
        try {
            if (project != null && project.getLogger() != null) {
                project.getLogger().e(TAG, msg);
            }
        } catch (Throwable ignored) {
        }
    }
}
