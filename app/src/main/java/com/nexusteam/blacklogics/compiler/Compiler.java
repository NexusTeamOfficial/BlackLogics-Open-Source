package com.nexusteam.blacklogics.compiler;

import com.nexusteam.blacklogics.builder.ApplicationLoader;
import com.nexusteam.blacklogics.builder.util.Decompress;
import com.nexusteam.blacklogics.compiler.exception.CompilerException;
import com.nexusteam.blacklogics.builder.model.Project;
import com.nexusteam.blacklogics.builder.model.Library;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public abstract class Compiler {

    public interface OnProgressUpdateListener {
        void onProgressUpdate(String... update);
    }

    protected OnProgressUpdateListener listener;
    protected Project project;

    public void setProject(Project project) {
        this.project = project;
    }

    public void setProgressListener(OnProgressUpdateListener listener) {
        this.listener = listener;
    }

    public void onProgressUpdate(String... update) {
        if (listener != null) {
            listener.onProgressUpdate(update);
        }
    }

    abstract public void prepare() throws CompilerException, IOException;

    abstract public void run() throws CompilerException, IOException;

    protected File getClassOutputDir() throws CompilerException {
        if (project == null) {
            throw new CompilerException("Project not set for compiler");
        }
        File proguardDir = new File(project.getOutputFile(), "bin/classes_proguard");
        if (proguardDir.exists() && proguardDir.isDirectory()) {
            File[] check = proguardDir.listFiles();
            if (check != null && check.length > 0) {
                project.getLogger().d("Compiler",
                        "Using ProGuard output for dexing: " + proguardDir.getAbsolutePath());
                return proguardDir;
            } else {
                project.getLogger().w("Compiler",
                        "classes_proguard exists but is empty, falling back to classes");
            }
        }
        File classesDir = new File(project.getOutputFile(), "bin/classes");
        if (classesDir.exists() && classesDir.isDirectory()) {
            project.getLogger().d("Compiler",
                    "Using original classes for dexing: " + classesDir.getAbsolutePath());
            return classesDir;
        }
        throw new CompilerException(
                "No class output directory found (neither classes_proguard nor classes)");
    }

    public File getAndroidJarFile() throws CompilerException {
        File check = new File(ApplicationLoader.applicationContext.getFilesDir() + "/temp/android.jar");

        if (check.exists() && check.length() > 1024 * 1024) {
            return check;
        }

        try {
            Decompress.unzipFromAssets(ApplicationLoader.applicationContext, "android.jar.zip",
                    check.getParentFile().getAbsolutePath());
            if (!check.exists()) {
                throw new CompilerException("Failed to unzip android.jar: File not found at "
                        + check.getAbsolutePath());
            }
            project.getLogger().d("Compiler", "Extracted android.jar to: " + check.getAbsolutePath());
        } catch (Exception e) {
            e.printStackTrace();
            project.getLogger().e("Compiler", "Failed to extract android.jar: " + e.getMessage());
            throw new CompilerException("Failed to extract android.jar: " + e.getMessage());
        }

        return check;
    }

/**
 * AndroidX enable – pure Sketchware Pro style.
 *
 * assets/androidx-core.zip → files/temp/androidx/<libname>/
 * NO usage filter. Saari libraries add hoti hain.
 */
public void enableAndroidX() throws CompilerException, IOException {
    if (project == null) {
        throw new CompilerException("Project not set for compiler");
    }

    onProgressUpdate("Enabling AndroidX support...");
    project.getLogger().d("Compiler", "Starting AndroidX enable (Sketchware style, no filter)...");

    String destinationPath = ApplicationLoader.applicationContext.getFilesDir().getAbsolutePath()
            + "/temp/androidx";
    File destinationDir = new File(destinationPath);
    File markerFile = new File(destinationDir, ".extracted_ok");

    boolean alreadyExtracted = markerFile.exists()
            && destinationDir.exists()
            && destinationDir.isDirectory()
            && destinationDir.listFiles() != null
            && destinationDir.listFiles().length > 5;

    if (alreadyExtracted) {
        project.getLogger().d("Compiler",
                "AndroidX core already extracted, reusing: " + destinationPath);
        onProgressUpdate("AndroidX libraries already available");
    } else {
        project.getLogger().d("Compiler", "First-time AndroidX core extraction...");
        onProgressUpdate("Extracting AndroidX libraries (first time only)...");

        if (!destinationDir.exists()) {
            if (!destinationDir.mkdirs()) {
                throw new CompilerException(
                        "Failed to create AndroidX directory: " + destinationPath);
            }
        }

        try {
            // Sketchware: libs.zip  →  BlackLogics: androidx-core.zip
            Decompress.unzipFromAssets(ApplicationLoader.applicationContext,
                    "androidx-core.zip", destinationPath);
            project.getLogger().d("Compiler", "androidx-core.zip extraction completed.");
        } catch (Exception e) {
            e.printStackTrace();
            throw new CompilerException(
                    "Failed to extract AndroidX (androidx-core.zip): " + e.getMessage());
        }

        try {
            FileOutputStream fos = new FileOutputStream(markerFile);
            fos.write(("extracted@" + System.currentTimeMillis()).getBytes());
            fos.close();
        } catch (Exception e) {
            project.getLogger().w("Compiler",
                    "Could not write marker: " + e.getMessage());
        }
    }

    if (!destinationDir.exists() || destinationDir.listFiles() == null
            || destinationDir.listFiles().length == 0) {
        throw new CompilerException(
                "No files extracted to AndroidX directory: " + destinationPath);
    }

    // ----- Saari libs add (NO filter) -----
    List<Library> allAndroidX = Library.fromFile(destinationDir);
    if (allAndroidX == null || allAndroidX.isEmpty()) {
        project.getLogger().w("Compiler", "No AndroidX libraries found in: " + destinationPath);
        return;
    }

    project.getLogger().d("Compiler",
            "Found " + allAndroidX.size() + " AndroidX libraries (adding ALL, no filter)");

    List<Library> projectLibraries = project.getLibraries();
    if (projectLibraries == null) {
        projectLibraries = new ArrayList<Library>();
        project.setLibraries(projectLibraries);
    }

    int addedCount = 0;
    for (Library androidxLibrary : allAndroidX) {
        if (androidxLibrary == null || androidxLibrary.getName() == null) continue;

        boolean exists = false;
        for (Library existing : projectLibraries) {
            if (existing != null && existing.getName() != null
                    && existing.getName().equals(androidxLibrary.getName())) {
                exists = true;
                break;
            }
        }
        if (!exists) {
            projectLibraries.add(androidxLibrary);
            addedCount++;
        }
    }

    project.getLogger().d("Compiler", "AndroidX ready. Added " + addedCount
            + " new libraries (total: " + projectLibraries.size() + ")");
    onProgressUpdate("AndroidX libraries ready (" + addedCount + " new added)");
}

private String readFileQuick(File file) {
    java.io.BufferedReader reader = null;
    try {
        reader = new java.io.BufferedReader(new java.io.FileReader(file));
        StringBuilder sb = new StringBuilder((int) Math.min(file.length(), 200000));
        char[] buf = new char[8192];
        int n;
        while ((n = reader.read(buf)) > 0) {
            sb.append(buf, 0, n);
            if (sb.length() > 300000) break;
        }
        return sb.toString();
    } catch (Exception e) {
        return null;
    } finally {
        if (reader != null) {
            try { reader.close(); } catch (Exception ignored) {}
        }
    }
}
}