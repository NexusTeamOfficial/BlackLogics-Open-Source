package com.nexusteam.blacklogics.compiler;

import com.nexusteam.blacklogics.builder.ApplicationLoader;
import com.nexusteam.blacklogics.builder.model.Project;
import com.nexusteam.blacklogics.builder.model.Library;
import com.nexusteam.blacklogics.compiler.exception.*;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringWriter;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.nio.file.Path;

import com.nexusteam.sdk.project.stringfog.StringfogHandler;

import com.android.tools.r8.D8;
import com.android.tools.r8.D8Command;
import com.android.tools.r8.CompilationMode;
import com.android.tools.r8.OutputMode;
import com.android.tools.r8.CompilationFailedException;

/**
 * D8 compiler with Sketchware-Pro style prebuilt AndroidX dex support.
 *
 * Assets expected:
 *   androidx-core.zip  → extracted by Compiler.enableAndroidX() into temp/androidx/<lib>/
 *   androidx-dex.zip   → extracted here into temp/androidx_dex/<libname>.dex  (flat)
 *
 * Lookup order for each library:
 *   1. Flat prebuilt:  temp/androidx_dex/<libname>.dex          (Sketchware style)
 *   2. Folder prebuilt: <libDir>/classes.dex + .prebuilt marker (legacy)
 *   3. Disk cache
 *   4. Live D8 of classes.jar
 */
public class D8Compiler extends Compiler {

    private static final String TAG = "D8";
    private final Project mProject;
    private StringfogHandler stringfogHandler;
    private List<String> classpath;
    private Set<String> processedLibraries;

    // Sketchware-style flat dex root
    private static final String DEX_ASSET = "androidx-dex.zip";
    private static final String DEX_VERSION_FILE = ".dex_version";
    private static final String FLAT_DEX_DIR = "temp/androidx_dex";

    public D8Compiler(Project project) {
        this.mProject = project;
        setProject(project);
        stringfogHandler = new StringfogHandler(mProject.getId());
        processedLibraries = new HashSet<String>();
    }

    @Override
    public void prepare() throws CompilerException {
        mProject.getLogger().d(TAG, "Preparing D8 compiler");

        Runtime runtime = Runtime.getRuntime();
        mProject.getLogger().d(TAG, "Memory before D8: " +
            (runtime.freeMemory() / (1024 * 1024)) + "MB free / " +
            (runtime.totalMemory() / (1024 * 1024)) + "MB total");

        File workingDir = mProject.getWorkingDirectory();
        if (workingDir == null || !workingDir.exists() || !workingDir.isDirectory()) {
            throw new CompilerException("Invalid working directory for D8: " +
                (workingDir != null ? workingDir.getAbsolutePath() : "null"));
        }

        File classesBase = getClassOutputDir();
        File[] checkFiles = classesBase.listFiles();
        if (checkFiles == null || checkFiles.length == 0) {
            throw new CompilerException("Class directory is empty: " + classesBase.getAbsolutePath());
        }
        mProject.getLogger().d(TAG, "Using class dir: " + classesBase.getAbsolutePath());

        String androidxPath = ApplicationLoader.applicationContext.getFilesDir() + "/temp/androidx";
        File androidxDir = new File(androidxPath);
        if (androidxDir.exists() && androidxDir.isDirectory()) {
            for (Library library : mProject.getLibraries()) {
                if (library.getName().contains("androidx") || isUnderDir(library.getClassJarFile(), androidxDir)) {
                    File classJar = library.getClassJarFile();
                    if (!classJar.exists()) {
                        mProject.getLogger().e(TAG, "AndroidX classes.jar missing: " + classJar.getAbsolutePath());
                        throw new CompilerException("AndroidX classes.jar missing: " + library.getName());
                    }
                    if (library.requiresResourceFile() && !library.getResourcesFile().exists()) {
                        mProject.getLogger().w(TAG, "AndroidX resources missing for: " + library.getName());
                    }
                }
            }
        } else {
            mProject.getLogger().w(TAG, "AndroidX directory not found: " + androidxPath);
        }
    }

    @Override
    public void run() throws CompilerException {
        onProgressUpdate("D8 > Compiling to DEX...");
        mProject.getLogger().d(TAG, "Running D8 compilation...");

        processedLibraries.clear();

        // Extract flat prebuilt dex (Sketchware style) once
        ensurePrebuiltAndroidxDex();

        Runtime runtime = Runtime.getRuntime();
        mProject.getLogger().d(TAG, "Memory before D8 run: " +
            (runtime.freeMemory() / (1024 * 1024)) + "MB free");

        File androidJar = getAndroidJarFile();
        if (!androidJar.exists()) {
            throw new CompilerException("Android.jar not found: " + androidJar.getAbsolutePath());
        }

        File dexOutput = new File(mProject.getOutputFile(), "bin/dex");
        if (!dexOutput.exists() && !dexOutput.mkdirs()) {
            throw new CompilerException("Failed to create DEX output dir: " + dexOutput.getAbsolutePath());
        }

        File classesBase = getClassOutputDir();
        List<File> classFiles = getClassFiles(classesBase);
        mProject.getLogger().d(TAG, "Found " + classFiles.size() + " class files in " + classesBase.getName());

        if (classFiles.isEmpty()) {
            throw new CompilerException("No .class files found in: " + classesBase.getAbsolutePath());
        }

        // ---------- Libraries: prebuilt / cache / fallback ----------
        List<File> libraryDexes = new ArrayList<File>();
        List<File> fallbackJars = new ArrayList<File>();
        Set<String> addedFiles = new HashSet<String>();
        int libraryCount = 0;
        int cacheMisses = 0;

        for (Library lib : mProject.getLibraries()) {
            if (processedLibraries.contains(lib.getName())) {
                mProject.getLogger().d(TAG, "Skipping duplicate library: " + lib.getName());
                continue;
            }

            File jar = lib.getClassJarFile();
            if (jar == null || !jar.exists()) {
                // Dex-only library (classes.jar nahi hai): prebuilt dex ko hi program input banao.
                List<File> prebuilt = lib.getPrebuiltDexFiles();
                if (!prebuilt.isEmpty()) {
                    libraryDexes.addAll(prebuilt);
                    processedLibraries.add(lib.getName());
                    libraryCount++;
                    mProject.getLogger().d(TAG, "Prebuilt dex library: " + lib.getName()
                        + " (" + prebuilt.size() + " dex)");
                } else {
                    mProject.getLogger().w(TAG, "Library file missing, skipping: " + lib.getName());
                }
                continue;
            }

            if (addedFiles.contains(jar.getAbsolutePath())) {
                mProject.getLogger().d(TAG, "File already added: " + jar.getName());
                continue;
            }

            try {
                List<File> dexes = getOrCreateLibraryDexes(lib);
                if (dexes != null && !dexes.isEmpty()) {
                    libraryDexes.addAll(dexes);
                    addedFiles.add(jar.getAbsolutePath());
                    processedLibraries.add(lib.getName());
                    libraryCount++;
                } else {
                    fallbackJars.add(jar);
                    addedFiles.add(jar.getAbsolutePath());
                    processedLibraries.add(lib.getName());
                    libraryCount++;
                    cacheMisses++;
                }
            } catch (Exception e) {
                mProject.getLogger().w(TAG, "Cache failed for " + lib.getName() + ", fallback to jar: " + e.getMessage());
                fallbackJars.add(jar);
                addedFiles.add(jar.getAbsolutePath());
                processedLibraries.add(lib.getName());
                libraryCount++;
                cacheMisses++;
            }

            if (libraryCount % 5 == 0) {
                runtime = Runtime.getRuntime();
                mProject.getLogger().d(TAG, "After " + libraryCount + " libraries: " +
                    (runtime.freeMemory() / (1024 * 1024)) + "MB free");
            }
        }

        mProject.getLogger().d(TAG, "Total libraries processed: " + libraryCount +
            " | prebuilt/cache hits≈" + (libraryCount - cacheMisses) +
            " | fallback jars=" + fallbackJars.size());

        if (stringfogHandler.isStringfogEnabled()) {
            mProject.getLogger().d(TAG, "StringFog encryption is enabled.");
        }

        mProject.getLogger().d(TAG, "D8 program inputs: " + classFiles.size() +
            " class files + " + libraryDexes.size() + " cached/prebuilt dexes + " +
            fallbackJars.size() + " jars");

        // ---- FAST PATH: libraries ka merged dex cache + sirf app classes ka D8 ----
        // minSdk >= 21 (native multidex) par har build me saari AndroidX dex dobara merge
        // karne ki zaroorat nahi. Libraries ek baar merge hoke cache me jaati hain, har build
        // me sirf app + R classes dex hoti hain aur cached dex files classesN.dex ban kar copy.
        if (mProject.getMinSdk() >= 21 && (!libraryDexes.isEmpty() || !fallbackJars.isEmpty())) {
            long fastStart = System.currentTimeMillis();
            boolean fastOk = false;
            try {
                fastOk = runSplit(androidJar, dexOutput, classFiles, libraryDexes, fallbackJars);
            } catch (Throwable t) {
                if (t instanceof OutOfMemoryError) {
                    System.gc();
                }
                mProject.getLogger().w(TAG, "Fast dex path failed, full D8 merge par fallback: " + t);
            }
            if (fastOk) {
                mProject.getLogger().d(TAG, "Fast dex path done in "
                        + (System.currentTimeMillis() - fastStart) + "ms");
                return;
            }
        }

        ByteArrayOutputStream errorStream = new ByteArrayOutputStream();
        PrintStream originalErr = System.err;
        PrintStream errorPrintStream = new PrintStream(errorStream);
        System.setErr(errorPrintStream);

        ByteArrayOutputStream outStream = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        PrintStream outPrintStream = new PrintStream(outStream);
        System.setOut(outPrintStream);

        try {
            mProject.getLogger().d(TAG, "Building D8Command...");

            D8Command.Builder commandBuilder = D8Command.builder()
                .setMode(CompilationMode.RELEASE)
                .setMinApiLevel(mProject.getMinSdk())
                .setOutput(dexOutput.toPath(), OutputMode.DexIndexed)
                .addLibraryFiles(androidJar.toPath());

            for (File f : classFiles) {
                commandBuilder.addProgramFiles(f.toPath());
            }

            for (File dex : libraryDexes) {
                commandBuilder.addProgramFiles(dex.toPath());
            }

            for (File jar : fallbackJars) {
                commandBuilder.addProgramFiles(jar.toPath());
            }

            D8Command command = commandBuilder.build();

            mProject.getLogger().d(TAG, "Executing D8...");
            D8.run(command);

            System.setErr(originalErr);
            System.setOut(originalOut);

            String errorMsg = errorStream.toString();
            String outMsg = outStream.toString();

            mProject.getLogger().d(TAG, "D8 compilation completed successfully");
            if (!outMsg.isEmpty()) {
                mProject.getLogger().d(TAG, "D8 output: " + outMsg);
            }
            if (!errorMsg.isEmpty()) {
                mProject.getLogger().w(TAG, "D8 stderr (non-fatal): " + errorMsg);
            }

        } catch (Throwable t) {
            System.setErr(originalErr);
            System.setOut(originalOut);

            if (t instanceof OutOfMemoryError) {
                errorStream.reset();
                outStream.reset();
                System.gc();

                long freeMb = 0, maxMb = 0;
                try {
                    Runtime r = Runtime.getRuntime();
                    freeMb = r.freeMemory() / (1024 * 1024);
                    maxMb = r.maxMemory() / (1024 * 1024);
                } catch (Throwable ignored) {
                }

                mProject.getLogger().e(TAG, "D8 ran out of memory. Free=" + freeMb + "MB Max=" + maxMb + "MB.");

                throw new CompilerException("D8 out of memory (Free=" + freeMb + "MB, Max=" + maxMb
                    + "MB). Reduce the number of libraries being dexed. D8 runs inside the BlackLogics "
                    + "process, so BlackLogics itself needs android:largeHeap=\"true\" in its own manifest.");
            }

            String errorMsg = errorStream.toString();
            String outMsg = outStream.toString();

            mProject.getLogger().e(TAG, "D8 System.err: " + errorMsg);
            mProject.getLogger().e(TAG, "D8 System.out: " + outMsg);
            mProject.getLogger().e(TAG, "D8 Throwable: " + t.getClass().getSimpleName() + ": " + t.getMessage());

            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            t.printStackTrace(pw);
            mProject.getLogger().e(TAG, "D8 Stack trace: " + sw.toString());

            StringBuilder fullError = new StringBuilder();
            fullError.append("D8 compilation failed: ");
            if (t.getMessage() != null && !t.getMessage().isEmpty()) {
                fullError.append(t.getMessage());
            } else if (!errorMsg.isEmpty()) {
                fullError.append(errorMsg);
            } else {
                fullError.append(t.getClass().getSimpleName());
            }
            fullError.append("\nStack trace: ").append(sw.toString());

            throw new CompilerException(fullError.toString());
        }

        File[] dexFiles = dexOutput.listFiles();
        if (dexFiles == null || dexFiles.length == 0) {
            throw new CompilerException("No DEX files generated!");
        }

        mProject.getLogger().d(TAG, "Generated " + dexFiles.length + " DEX files");
        for (File f : dexFiles) {
            mProject.getLogger().d(TAG, "  - " + f.getName() + " (" + f.length() + " bytes)");
        }
    }

    // ============================================================
    // LIBRARY DEX LOOKUP (Sketchware Pro order)
    // ============================================================

    private File getLibraryDexCacheDir(Library lib) {
        File cacheRoot = new File(ApplicationLoader.applicationContext.getFilesDir(), "temp/dex_cache");
        if (!cacheRoot.exists()) {
            cacheRoot.mkdirs();
        }

        File jar = lib.getClassJarFile();
        long size = jar.exists() ? jar.length() : 0;
        long modified = jar.exists() ? jar.lastModified() : 0;
        String key = lib.getName() + "_" + size + "_" + modified + "_api" + mProject.getMinSdk();
        key = key.replaceAll("[^a-zA-Z0-9._-]", "_");

        return new File(cacheRoot, key);
    }

    /**
     * Returns list of .dex files for this library.
     *
     * Order (Sketchware Pro inspired):
     * 1) Flat prebuilt:  files/temp/androidx_dex/<libname>.dex
     * 2) Folder prebuilt: <libDir>/classes.dex + .prebuilt marker (legacy)
     * 3) Cache hit
     * 4) Cache miss → D8 classes.jar
     */
    private List<File> getOrCreateLibraryDexes(Library lib) throws CompilerException {
        File jar = lib.getClassJarFile();
        if (jar == null || !jar.exists() || jar.length() == 0) {
            return null;
        }

        // ---- 1) Sketchware-style FLAT prebuilt (minSdk >= 21) ----
        if (mProject.getMinSdk() >= 21) {
            File flatDex = getFlatPrebuiltDex(lib.getName());
            if (flatDex != null && flatDex.exists() && flatDex.length() > 50) {
                List<File> list = new ArrayList<File>();
                list.add(flatDex);
                mProject.getLogger().d(TAG, "PREBUILT flat dex: " + lib.getName()
                        + " (" + flatDex.length() + " bytes)");
                return list;
            }
        }

        // ---- 2) Legacy folder prebuilt (classes.dex + .prebuilt next to jar) ----
        if (mProject.getMinSdk() >= 21) {
            File libDir = jar.getParentFile();
            if (libDir != null && new File(libDir, ".prebuilt").isFile()) {
                List<File> prebuilt = listDexFiles(libDir);
                if (!prebuilt.isEmpty()) {
                    mProject.getLogger().d(TAG, "PREBUILT folder dex: " + lib.getName()
                            + " (" + prebuilt.size() + " dex)");
                    return prebuilt;
                }
            }
        }

        // ---- 3) Cache hit ----
        File cacheDir = getLibraryDexCacheDir(lib);
        List<File> existing = listDexFiles(cacheDir);

        if (!existing.isEmpty()) {
            mProject.getLogger().d(TAG, "cache HIT: " + lib.getName() + " (" + existing.size() + " dex)");
            return existing;
        }

        // ---- 4) Cache miss: dex into tmp dir, then atomic rename ----
        mProject.getLogger().d(TAG, "cache MISS -> dexing: " + lib.getName());

        File tmpDir = new File(cacheDir.getParentFile(), cacheDir.getName() + ".tmp");

        try {
            File androidJar = getAndroidJarFile();

            deleteRecursive(tmpDir);
            deleteRecursive(cacheDir);
            if (!tmpDir.mkdirs()) {
                throw new CompilerException("Failed to create temp cache dir: " + tmpDir.getAbsolutePath());
            }

            D8Command.Builder b = D8Command.builder()
                    .setMode(CompilationMode.RELEASE)
                    .setMinApiLevel(mProject.getMinSdk())
                    .setIntermediate(true)
                    .setOutput(tmpDir.toPath(), OutputMode.DexIndexed)
                    .addLibraryFiles(androidJar.toPath())
                    .addProgramFiles(jar.toPath());

            D8.run(b.build());

            if (listDexFiles(tmpDir).isEmpty()) {
                throw new CompilerException("No dex produced for library: " + lib.getName());
            }

            if (!tmpDir.renameTo(cacheDir)) {
                throw new CompilerException("Cache rename failed for library: " + lib.getName());
            }

            List<File> produced = listDexFiles(cacheDir);
            mProject.getLogger().d(TAG, "cache SAVED: " + lib.getName() + " (" + produced.size() + " dex)");
            return produced;

        } catch (Exception e) {
            deleteRecursive(tmpDir);
            throw new CompilerException("Library dex failed (" + lib.getName() + "): " + e.getMessage());
        }
    }

    /** Sketchware style: temp/androidx_dex/<libname>.dex */
    private File getFlatPrebuiltDex(String libName) {
        if (libName == null || libName.isEmpty()) return null;
        File root = new File(ApplicationLoader.applicationContext.getFilesDir(), FLAT_DEX_DIR);
        return new File(root, libName + ".dex");
    }

    // ============================================================
    // PREBUILT ANDROIDX DEX (assets/androidx-dex.zip) – FLAT
    // ============================================================

    /**
     * Extracts assets/androidx-dex.zip into files/temp/androidx_dex/
     * Expected zip layout (Sketchware Pro style):
     *   activity-1.9.3.dex
     *   material-1.14.0.dex
     *   ...
     *   .dex_version
     *
     * Skipped when local .dex_version already matches.
     * Version file is written LAST.
     */
    private void ensurePrebuiltAndroidxDex() {
        try {
            String zipVersion = readZipDexVersion();
            if (zipVersion == null) {
                mProject.getLogger().w(TAG, "No prebuilt dex zip (" + DEX_ASSET
                        + ") or no " + DEX_VERSION_FILE + " inside, using dexing fallback");
                return;
            }

            File root = new File(ApplicationLoader.applicationContext.getFilesDir(), FLAT_DEX_DIR);
            File localVersion = new File(root, DEX_VERSION_FILE);
            if (localVersion.isFile() && zipVersion.equals(readSmallFile(localVersion))) {
                mProject.getLogger().d(TAG, "Prebuilt AndroidX dex already extracted (version " + zipVersion + ")");
                // still merge Firebase/AdMob dex if present
                extractFlatDexZipIfPresent("firebase-dex.zip", root);
                extractFlatDexZipIfPresent("admob-dex.zip", root);
                extractFlatDexZipIfPresent("googlemap-dex.zip", root);
                return;
            }

            if (!root.exists() && !root.mkdirs()) {
                mProject.getLogger().w(TAG, "Cannot create " + root.getAbsolutePath()
                        + ", skipping prebuilt dex");
                return;
            }

            if (localVersion.exists()) {
                localVersion.delete();
            }

            String rootCanon = root.getCanonicalPath() + File.separator;
            mProject.getLogger().d(TAG, "Extracting prebuilt AndroidX dex (flat), version " + zipVersion);

            int files = 0;
            ZipInputStream zis = null;
            try {
                zis = new ZipInputStream(ApplicationLoader.applicationContext.getAssets().open(DEX_ASSET));
                byte[] buf = new byte[16384];
                ZipEntry entry;
                while ((entry = zis.getNextEntry()) != null) {
                    String name = entry.getName();
                    // skip directories and the version file (we write it ourselves at the end)
                    if (entry.isDirectory() || DEX_VERSION_FILE.equals(name)) {
                        zis.closeEntry();
                        continue;
                    }

                    // only accept .dex files at zip root (no subfolders)
                    if (name.contains("/") || name.contains("\\") || !name.endsWith(".dex")) {
                        mProject.getLogger().w(TAG, "Skipping non-flat entry: " + name);
                        zis.closeEntry();
                        continue;
                    }

                    File out = new File(root, name);
                    String outCanon = out.getCanonicalPath();
                    if (!outCanon.startsWith(rootCanon)) {
                        mProject.getLogger().w(TAG, "Skipping unsafe zip entry: " + name);
                        zis.closeEntry();
                        continue;
                    }

                    FileOutputStream fos = new FileOutputStream(out);
                    try {
                        int n;
                        while ((n = zis.read(buf)) > 0) {
                            fos.write(buf, 0, n);
                        }
                    } finally {
                        fos.close();
                    }
                    files++;
                    zis.closeEntry();
                }
            } finally {
                if (zis != null) {
                    try { zis.close(); } catch (IOException ignored) { }
                }
            }

            // version marker LAST
            FileOutputStream vf = new FileOutputStream(localVersion);
            try {
                vf.write(zipVersion.getBytes("UTF-8"));
            } finally {
                vf.close();
            }
            mProject.getLogger().d(TAG, "Prebuilt AndroidX dex ready (" + files + " flat .dex files)");

            // Firebase + AdMob flat prebuilt into same folder (AndroidX-style)
            extractFlatDexZipIfPresent("firebase-dex.zip", root);
            extractFlatDexZipIfPresent("admob-dex.zip", root);

        } catch (Throwable t) {
            mProject.getLogger().w(TAG, "Prebuilt dex extraction failed, using fallback: " + t.getMessage());
            // AndroidX fail ho to bhi Firebase/AdMob try karo
            try {
                File rootFb = new File(ApplicationLoader.applicationContext.getFilesDir(), FLAT_DEX_DIR);
                if (!rootFb.exists()) {
                    rootFb.mkdirs();
                }
                extractFlatDexZipIfPresent("firebase-dex.zip", rootFb);
                extractFlatDexZipIfPresent("admob-dex.zip", rootFb);
            } catch (Throwable ignored) {
            }
        }
    }

    /** Reads root ".dex_version" from assets/androidx-dex.zip */
    private String readZipDexVersion() {
        ZipInputStream zis = null;
        try {
            zis = new ZipInputStream(ApplicationLoader.applicationContext.getAssets().open(DEX_ASSET));
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                if (DEX_VERSION_FILE.equals(entry.getName())) {
                    ByteArrayOutputStream bos = new ByteArrayOutputStream();
                    byte[] buf = new byte[256];
                    int n;
                    while ((n = zis.read(buf)) > 0) {
                        bos.write(buf, 0, n);
                    }
                    String v = bos.toString("UTF-8").trim();
                    return v.isEmpty() ? null : v;
                }
            }
        } catch (Throwable ignored) {
        } finally {
            if (zis != null) {
                try { zis.close(); } catch (IOException ignored) { }
            }
        }
        return null;
    }

    private String readSmallFile(File f) {
        InputStream in = null;
        try {
            in = new java.io.FileInputStream(f);
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[256];
            int n;
            while ((n = in.read(buf)) > 0) {
                bos.write(buf, 0, n);
            }
            return bos.toString("UTF-8").trim();
        } catch (Throwable t) {
            return null;
        } finally {
            if (in != null) {
                try { in.close(); } catch (IOException ignored) { }
            }
        }
    }

    private boolean isUnderDir(File file, File dir) {
        if (file == null || dir == null) return false;
        try {
            return file.getCanonicalPath().startsWith(dir.getCanonicalPath() + File.separator);
        } catch (IOException e) {
            return false;
        }
    }

    private void deleteRecursive(File f) {
        if (f == null || !f.exists()) return;
        File[] children = f.listFiles();
        if (children != null) {
            for (File c : children) {
                deleteRecursive(c);
            }
        }
        f.delete();
    }


    // ============================================================
    // FAST PATH: cached merged library dex + app-only D8
    // ============================================================

    private boolean runSplit(File androidJar, File dexOutput, List<File> classFiles,
                             List<File> libraryDexes, List<File> fallbackJars) throws Exception {
        File mergedDir = getOrCreateMergedLibraryDex(androidJar, libraryDexes, fallbackJars);
        List<File> mergedDexes = listDexFiles(mergedDir);
        if (mergedDexes.isEmpty()) {
            return false;
        }

        // Incremental: app classes + libs same hain aur bin/dex poora maujood hai -> D8 skip.
        String appSig = null;
        File appSigFile = new File(mProject.getOutputFile(), "build_cache/incremental/d8_app.sig");
        if (IncrementalBuild.isEnabled(mProject)) {
            try {
                appSig = IncrementalBuild.signatureOf(getClassOutputDir(),
                        "minSdk=" + mProject.getMinSdk(),
                        "merged=" + mergedDir.getName(),
                        IncrementalBuild.librariesSignature(mProject));
                String stored = appSigFile.isFile() ? readSmallFile(appSigFile) : null;
                if (stored != null && stored.startsWith(appSig + "|")) {
                    int total = Integer.parseInt(stored.substring(appSig.length() + 1).trim());
                    if (listDexFiles(dexOutput).size() == total) {
                        mProject.getLogger().d(TAG, "Incremental: app classes unchanged, D8 skipped ("
                                + total + " dex)");
                        return true;
                    }
                }
            } catch (Throwable t) {
                appSig = null;
                mProject.getLogger().w(TAG, "App dex signature check failed: " + t.getMessage());
            }
        }

        // Purane build ke dex hata do (incremental me bin/dex zinda rehta hai).
        File[] old = dexOutput.listFiles();
        if (old != null) {
            for (File f : old) {
                if (f.isFile() && f.getName().endsWith(".dex")) {
                    f.delete();
                }
            }
        }

        // Desugaring ke liye library jars classpath me (program input nahi).
        List<Path> classpathJars = new ArrayList<Path>();
        for (Library lib : mProject.getLibraries()) {
            File jar = lib.getClassJarFile();
            if (jar != null && jar.isFile() && jar.length() > 0) {
                classpathJars.add(jar.toPath());
            }
        }

        long t0 = System.currentTimeMillis();
        D8Command.Builder b = D8Command.builder()
            .setMode(CompilationMode.RELEASE)
            .setMinApiLevel(mProject.getMinSdk())
            .setOutput(dexOutput.toPath(), OutputMode.DexIndexed)
            .addLibraryFiles(androidJar.toPath());
        for (File f : classFiles) {
            b.addProgramFiles(f.toPath());
        }
        if (!classpathJars.isEmpty()) {
            b.addClasspathFiles(classpathJars);
        }

        ByteArrayOutputStream errBuf = new ByteArrayOutputStream();
        PrintStream origErr = System.err;
        PrintStream origOut = System.out;
        System.setErr(new PrintStream(errBuf));
        System.setOut(new PrintStream(new ByteArrayOutputStream()));
        try {
            D8.run(b.build());
        } finally {
            System.setErr(origErr);
            System.setOut(origOut);
        }
        String err = errBuf.toString();
        if (!err.isEmpty()) {
            mProject.getLogger().w(TAG, "D8 (app) stderr (non-fatal): " + err);
        }

        List<File> appDex = listDexFiles(dexOutput);
        if (appDex.isEmpty()) {
            return false;
        }
        mProject.getLogger().d(TAG, "App dex: " + appDex.size() + " file(s) in "
                + (System.currentTimeMillis() - t0) + "ms (" + classFiles.size() + " classes)");

        int next = appDex.size() + 1;
        for (File dex : mergedDexes) {
            File target = new File(dexOutput, "classes" + next + ".dex");
            copyDexFile(dex, target);
            next++;
        }
        if (appSig != null) {
            try {
                appSigFile.getParentFile().mkdirs();
                FileOutputStream sigOut = new FileOutputStream(appSigFile, false);
                try {
                    sigOut.write((appSig + "|" + (next - 1)).getBytes("UTF-8"));
                } finally {
                    sigOut.close();
                }
            } catch (Throwable ignored) {
            }
        }
        mProject.getLogger().d(TAG, "Dex total: " + (next - 1) + " file(s) ("
                + mergedDexes.size() + " from cached library merge)");
        return true;
    }

    private File getOrCreateMergedLibraryDex(File androidJar, List<File> libraryDexes,
                                             List<File> fallbackJars) throws Exception {
        StringBuilder sig = new StringBuilder();
        sig.append("v1|api").append(mProject.getMinSdk()).append('|')
           .append(androidJar.length()).append(':').append(androidJar.lastModified()).append('\n');
        for (File f : libraryDexes) {
            sig.append(f.getAbsolutePath()).append(':').append(f.length()).append(':')
               .append(f.lastModified()).append('\n');
        }
        sig.append("--jars--\n");
        for (File f : fallbackJars) {
            sig.append(f.getAbsolutePath()).append(':').append(f.length()).append(':')
               .append(f.lastModified()).append('\n');
        }
        String key = IncrementalBuild.md5OfString(sig.toString());

        File root = new File(ApplicationLoader.applicationContext.getFilesDir(), "temp/dex_merged");
        File dir = new File(root, key);
        File ok = new File(dir, ".ok");
        if (ok.isFile() && !listDexFiles(dir).isEmpty()) {
            dir.setLastModified(System.currentTimeMillis());
            mProject.getLogger().d(TAG, "Merged library dex cache HIT (" + key.substring(0, 8) + ")");
            return dir;
        }

        long t0 = System.currentTimeMillis();
        mProject.getLogger().d(TAG, "Merged library dex cache MISS -> merging "
                + libraryDexes.size() + " dex + " + fallbackJars.size() + " jar (sirf ek baar)");
        File tmp = new File(root, key + ".tmp");
        deleteRecursive(tmp);
        deleteRecursive(dir);
        if (!tmp.mkdirs()) {
            throw new CompilerException("Cannot create merged dex tmp dir: " + tmp.getAbsolutePath());
        }

        D8Command.Builder b = D8Command.builder()
            .setMode(CompilationMode.RELEASE)
            .setMinApiLevel(mProject.getMinSdk())
            .setOutput(tmp.toPath(), OutputMode.DexIndexed)
            .addLibraryFiles(androidJar.toPath());
        for (File f : libraryDexes) {
            b.addProgramFiles(f.toPath());
        }
        for (File f : fallbackJars) {
            b.addProgramFiles(f.toPath());
        }

        ByteArrayOutputStream errBuf = new ByteArrayOutputStream();
        PrintStream origErr = System.err;
        PrintStream origOut = System.out;
        System.setErr(new PrintStream(errBuf));
        System.setOut(new PrintStream(new ByteArrayOutputStream()));
        try {
            D8.run(b.build());
        } catch (Throwable t) {
            deleteRecursive(tmp);
            if (t instanceof Exception) {
                throw (Exception) t;
            }
            throw new CompilerException("Library merge failed: " + t);
        } finally {
            System.setErr(origErr);
            System.setOut(origOut);
        }

        if (listDexFiles(tmp).isEmpty()) {
            deleteRecursive(tmp);
            throw new CompilerException("Library merge produced no dex");
        }
        FileOutputStream marker = new FileOutputStream(new File(tmp, ".ok"));
        try {
            marker.write("ok".getBytes());
        } finally {
            marker.close();
        }
        if (!tmp.renameTo(dir)) {
            deleteRecursive(tmp);
            throw new CompilerException("Merged dex cache rename failed");
        }
        mProject.getLogger().d(TAG, "Merged library dex cached in "
                + (System.currentTimeMillis() - t0) + "ms (" + listDexFiles(dir).size() + " dex)");
        pruneMergedCaches(root, 3);
        return dir;
    }

    private void copyDexFile(File from, File to) throws IOException {
        java.io.FileInputStream in = new java.io.FileInputStream(from);
        try {
            FileOutputStream out = new FileOutputStream(to, false);
            try {
                byte[] buf = new byte[65536];
                int n;
                while ((n = in.read(buf)) > 0) {
                    out.write(buf, 0, n);
                }
            } finally {
                out.close();
            }
        } finally {
            in.close();
        }
    }

    /** Purane merged caches hata do (har ek tens of MB ho sakta hai). */
    private void pruneMergedCaches(File root, int keep) {
        File[] dirs = root.listFiles();
        if (dirs == null || dirs.length <= keep) {
            return;
        }
        java.util.Arrays.sort(dirs, new java.util.Comparator<File>() {
            @Override
            public int compare(File a, File b) {
                long x = a.lastModified();
                long y = b.lastModified();
                return x < y ? 1 : (x > y ? -1 : 0);
            }
        });
        for (int i = keep; i < dirs.length; i++) {
            deleteRecursive(dirs[i]);
        }
    }

    private List<File> listDexFiles(File dir) {
        List<File> list = new ArrayList<File>();
        if (dir == null || !dir.exists()) return list;
        File[] files = dir.listFiles();
        if (files == null) return list;
        for (File f : files) {
            if (f.isFile() && f.getName().endsWith(".dex") && f.length() > 50) {
                list.add(f);
            }
        }
        java.util.Collections.sort(list);
        return list;
    }


    /**
     * Merge firebase-dex.zip / admob-dex.zip into same flat dir as androidx-dex
     * so getFlatPrebuiltDex(libName) finds e.g. play-services-ads-25.5.0.dex
     */
    private void extractFlatDexZipIfPresent(String assetName, File root) {
        try {
            ApplicationLoader.applicationContext.getAssets().open(assetName).close();
        } catch (Throwable t) {
            return; // asset missing
        }
        try {
            if (!root.exists() && !root.mkdirs()) {
                mProject.getLogger().w(TAG, "Cannot create flat dex dir for " + assetName);
                return;
            }
            String rootCanon = root.getCanonicalPath() + File.separator;
            java.util.zip.ZipInputStream zis = new java.util.zip.ZipInputStream(
                    ApplicationLoader.applicationContext.getAssets().open(assetName));
            byte[] buf = new byte[16384];
            java.util.zip.ZipEntry entry;
            int files = 0;
            while ((entry = zis.getNextEntry()) != null) {
                String name = entry.getName();
                if (entry.isDirectory() || name.contains("/") || name.contains("\\")) {
                    zis.closeEntry();
                    continue;
                }
                if (!name.endsWith(".dex") && !DEX_VERSION_FILE.equals(name)) {
                    zis.closeEntry();
                    continue;
                }
                File out = new File(root, name);
                // do not overwrite existing androidx prebuilt dex of same name
                if (name.endsWith(".dex") && out.exists() && out.length() > 50) {
                    zis.closeEntry();
                    continue;
                }
                String outCanon = out.getCanonicalPath();
                if (!outCanon.startsWith(rootCanon)) {
                    mProject.getLogger().w(TAG, "Skipping unsafe zip entry: " + name);
                    zis.closeEntry();
                    continue;
                }
                FileOutputStream fos = new FileOutputStream(out);
                try {
                    int n;
                    while ((n = zis.read(buf)) > 0) {
                        fos.write(buf, 0, n);
                    }
                } finally {
                    fos.close();
                }
                files++;
                zis.closeEntry();
            }
            zis.close();
            mProject.getLogger().d(TAG, "Merged prebuilt from " + assetName + " (" + files + " files)");
        } catch (Throwable t) {
            mProject.getLogger().w(TAG, "Skip " + assetName + ": " + t.getMessage());
        }
    }

    // ============================================================
    // Existing helpers
    // ============================================================

    public List<File> getDexFiles() {
        List<File> files = new ArrayList<File>();
        File dexDir = new File(mProject.getOutputFile(), "bin/dex");
        File[] dexArr = dexDir.listFiles();
        if (dexArr != null) {
            for (File file : dexArr) {
                if (file.getName().endsWith(".dex")) {
                    files.add(file);
                }
            }
        }
        java.util.Collections.sort(files, new java.util.Comparator<File>() {
            @Override
            public int compare(File a, File b) {
                return dexSortIndex(a.getName()) - dexSortIndex(b.getName());
            }
        });
        return files;
    }

    private static int dexSortIndex(String name) {
        if ("classes.dex".equals(name)) {
            return 0;
        }
        String digits = name.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) {
            return Integer.MAX_VALUE;
        }
        try {
            return Integer.parseInt(digits);
        } catch (NumberFormatException e) {
            return Integer.MAX_VALUE;
        }
    }

    private List<File> getClassFiles(File dir) {
        List<File> files = new ArrayList<File>();
        if (dir.exists() && dir.isDirectory()) {
            File[] fileArr = dir.listFiles();
            if (fileArr != null) {
                for (File file : fileArr) {
                    if (file.isDirectory()) {
                        files.addAll(getClassFiles(file));
                    } else if (file.getName().endsWith(".class")) {
                        files.add(file);
                    }
                }
            }
        }
        return files;
    }

    private void dexLibrary(Library library) throws Exception {
        File classJar = library.getClassJarFile();
        if (!classJar.exists()) {
            throw new CompilerException("Classes.jar missing for library: " + library.getName());
        }

        try {
            D8Command.Builder commandBuilder = D8Command.builder()
                .setMode(CompilationMode.RELEASE)
                .setMinApiLevel(mProject.getMinSdk())
                .setOutput(library.getPath().toPath(), OutputMode.DexIndexed)
                .addLibraryFiles(getAndroidJarFile().toPath())
                .addProgramFiles(classJar.toPath());

            for (File cpJar : classpathFiles()) {
                commandBuilder.addClasspathFiles(cpJar.toPath());
            }

            D8Command command = commandBuilder.build();
            D8.run(command);
        } catch (CompilationFailedException e) {
            mProject.getLogger().e(TAG, "Failed to dex library " + library.getName() + ": " + e.getMessage());
            throw new CompilerException("Failed to dex library " + library.getName() + ": " + e.getMessage());
        } catch (Exception e) {
            mProject.getLogger().e(TAG, "Failed to dex library " + library.getName() + ": " + e.getMessage());
            throw new CompilerException("Failed to dex library " + library.getName() + ": " + e.getMessage());
        }
    }

    public List<String> classpath() {
        if (classpath != null) {
            return classpath;
        }
        classpath = new ArrayList<String>();
        Set<String> added = new HashSet<String>();
        for (Library library : mProject.getLibraries()) {
            File classJar = library.getClassJarFile();
            if (classJar.exists() && added.add(classJar.getAbsolutePath())) {
                classpath.add("--classpath");
                classpath.add(classJar.getAbsolutePath());
            }
        }
        return classpath;
    }

    private List<File> classpathFiles() {
        List<File> files = new ArrayList<File>();
        Set<String> added = new HashSet<String>();
        for (Library library : mProject.getLibraries()) {
            File classJar = library.getClassJarFile();
            if (classJar.exists() && added.add(classJar.getAbsolutePath())) {
                files.add(classJar);
            }
        }
        return files;
    }
}
