package com.nexusteam.blacklogics.compiler;

import android.util.Log;

import com.nexusteam.blacklogics.compiler.exception.CompilerException;

import com.nexusteam.blacklogics.utils.FileUtil;
import com.nexusteam.blacklogics.builder.BinaryExecutor;
import com.nexusteam.blacklogics.builder.model.Project;
import com.nexusteam.blacklogics.builder.model.Library;
import com.nexusteam.blacklogics.builder.ApplicationLoader;

import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;
import java.io.File;
import java.io.IOException;
import java.io.BufferedReader;
import java.io.FileReader;
import java.util.zip.ZipFile;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import java.util.Enumeration;
import java.util.Map;
import java.util.LinkedHashMap;
import java.io.BufferedOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.security.MessageDigest;

public class AAPT2Compiler extends Compiler {
    
    private static final String TAG = "AAPT2";
    
    private Project mProject;
    private final File mFilesDir;
    private List<Library> mLibraries;
    private List<Library> mLibrariesCopy;
    
    private File binDir;
    private File genDir;
    private File outputPath;
    private File resPath;
    
    private BinaryExecutor executor;
    
    private Set<String> compiledLibraries;

    // Incremental build (build settings: "incremental_build").
    // ON  -> sirf badle hue resource files dobara compile hote hain, baaki cached .flat reuse.
    // OFF -> pehle jaisa full compile.
    private boolean incrementalBuild = false;
    private File resCacheRoot;
    
    public AAPT2Compiler(Project project) {
        mProject = project;
        mFilesDir = ApplicationLoader.applicationContext.getFilesDir();
        compiledLibraries = new HashSet<String>();
    }
    
    @Override
    public void prepare() throws CompilerException {
        mProject.getLogger().d(TAG, "Preparing");
        onProgressUpdate("Preparing AAPT2...");
        
        mLibraries = new ArrayList<Library>();
        mLibraries.addAll(mProject.getLibraries());
        mLibrariesCopy = new ArrayList<Library>(mLibraries);
        
        for (Library library : mLibraries) {
            mProject.getLogger().d(TAG, "Library: " + library.getName() + ", Resource Path: " + library.getResourcesFile().getAbsolutePath());
            if (!library.getResourcesFile().exists()) {
                mProject.getLogger().w(TAG, "Library resource directory missing: " + library.getResourcesFile().getAbsolutePath());
            }
        }
        
        binDir = new File(mProject.getOutputFile(), "bin");
        genDir = new File(mProject.getOutputFile(), "gen");

        // Incremental ON hone par gen/R.java aur bin/classes, bin/dex ko zinda rakhna
        // zaroori hai, warna ECJ aur dex kabhi skip nahi kar payenge.
        incrementalBuild = isIncrementalBuildEnabled();
        // v2: purana cache (jisme library zip adhoora ho sakta tha) ignore ho jaye.
        resCacheRoot = new File(mProject.getOutputFile(), "build_cache/aapt2/v3");
        if (incrementalBuild) {
            FileUtil.makeDir(resCacheRoot.getPath());
            mProject.getLogger().d(TAG, "Incremental build ON, resource cache: " + resCacheRoot.getAbsolutePath());
        } else {
            deleteRecursive(resCacheRoot);
            // Saare steps ke signature bhi hata do, warna OFF karke wapas ON karne par
            // purana cache galat "up to date" bol sakta hai.
            IncrementalBuild.clearAll(mProject);
            mProject.getLogger().d(TAG, "Incremental build OFF, full resource compile");
        }

        if (!incrementalBuild) {
            deleteRecursive(genDir);
        } else {
            FileUtil.makeDir(genDir.getPath());
        }
        
        File resDir = new File(binDir, "res");
        if (resDir.exists()) {
            File[] files = resDir.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.getName().endsWith(".zip")) {
                        file.delete();
                        mProject.getLogger().d(TAG, "Deleted cached resource: " + file.getName());
                    }
                }
            }
        }

        if (!incrementalBuild) {
            // Purana behaviour: bin ke andar res ke alawa sab hata do.
            File[] childs = binDir.listFiles();
            if (childs != null) {
                for (File child : childs) {
                    if (child.getName().equals("res")) {
                        continue;
                    }
                    child.delete();
                }
            }
        } else {
            mProject.getLogger().d(TAG, "Incremental: bin/classes aur bin/dex rakhe gaye hain");
        }
        
        FileUtil.makeDir(binDir.getPath());
        FileUtil.makeDir(genDir.getPath());
        
        compiledLibraries.clear();
    }
    
    @Override
    public void run() throws CompilerException, IOException {
        ArrayList<String> args = new ArrayList<String>();
        executor = new BinaryExecutor();
        
        onProgressUpdate("AAPT2 > Compiling resources");
        mProject.getLogger().d(TAG, "Compiling project resources. Total resources: " + mProject.getResourcesFiles().size());
        
        resPath = new File(binDir, "res");
        resPath.mkdir();
        
        compiledLibraries.clear();
        
        if (mProject.getResourcesFiles() != null) {
            for (File resourcesDir : mProject.getResourcesFiles()) {
                if (!resourcesDir.exists()) {
                    mProject.getLogger().w(TAG, "Resources directory does not exist: " + resourcesDir.getAbsolutePath());
                    continue;
                }
                
                boolean isLibraryResource = false;
                for (Library library : mLibraries) {
                    if (library.getResourcesFile().equals(resourcesDir)) {
                        isLibraryResource = true;
                        break;
                    }
                }
                
                if (isLibraryResource) {
                    mProject.getLogger().d(TAG, "Skipping library resource in main loop: " + resourcesDir.getAbsolutePath());
                    continue;
                }
                
                mProject.getLogger().d(TAG, "Compiling project resource directory: " + resourcesDir.getAbsolutePath());

                String outputFileName = "project_" + Math.abs(resourcesDir.getAbsolutePath().hashCode()) + ".zip";
                mProject.getLogger().d(TAG, "Output zip for " + resourcesDir.getAbsolutePath() + " -> " + outputFileName);
                outputPath = createNewFile(resPath, outputFileName);

                compileProjectResourceDir(resourcesDir, outputPath);
            }
        }
        
        onProgressUpdate("AAPT2 > Compiling libraries");
        compileLibraries();

        // Link (resources.arsc + R.java) mehnga hai. Inputs (saare res zips,
        // manifest, android.jar, sdk/version) same hain aur pichhla output maujood
        // hai to skip.
        if (incrementalBuild) {
            String linkSignature = linkSignature();
            // Link tabhi skip hota hai jab: inputs (res zips, manifest, libs...) same hon,
            // generated.apk.res maujood ho AUR gen/ me app + har library ki R.java maujood ho
            // (androidx/appcompat/R.java jaisi). Warna link dobara chalta hai.
            if (linkOutputsOk()
                    && IncrementalBuild.isUpToDate(mProject, "aapt2_link", linkSignature,
                    new File(binDir, "generated.apk.res"), genDir)) {
                mProject.getLogger().d(TAG, "Incremental: resources unchanged, link skipped");
                onProgressUpdate("AAPT2 > Link skipped (unchanged)");
                cleanupTempFiles();
                return;
            }
            mProject.getLogger().d(TAG, "Incremental: link chalega (inputs badle ya output missing)");
        }

        args.clear();
        
        onProgressUpdate("AAPT2 > Linking resources");
        mProject.getLogger().d(TAG, "Linking resources");
        
        args.add(getAAPT2File().getAbsolutePath());
        args.add("link");
        args.add("--allow-reserved-package-id");
        args.add("--no-version-vectors");
        args.add("--no-version-transitions");
        args.add("--auto-add-overlay");
        args.add("--min-sdk-version");
        args.add(String.valueOf(mProject.getMinSdk()));
        args.add("--target-sdk-version");
        args.add(String.valueOf(mProject.getTargetSdk()));
        args.add("--version-code");
        args.add(String.valueOf(mProject.getVersionCode()));
        args.add("--version-name");
        args.add(String.valueOf(mProject.getVersionName()));
        args.add("-I");
        args.add(getAndroidJarFile().getAbsolutePath());
        
        if (mProject.getAssetsFile() != null) {
            args.add("-A");
            args.add(mProject.getAssetsFile().getAbsolutePath());
        }
        
        File[] resources = resPath.listFiles();
        if (resources != null) {
            for (File file : resources) {
                if (file.isDirectory()) {
                    continue;
                }
                if (file.getName().endsWith(".zip") && hasValidResources(file)) {
                    args.add("-R");
                    args.add(file.getAbsolutePath());
                    mProject.getLogger().d(TAG, "Adding resource file: " + file.getName());
                }
            }
        }
        
        args.add("--java");
        args.add(genDir.getAbsolutePath() + "/");
        
        args.add("--manifest");
        args.add(mProject.getManifestFile().getAbsolutePath());
        
        StringBuilder sb = new StringBuilder();
        for (Library library : mLibrariesCopy) {
            if (!library.requiresResourceFile()) continue;
            
            File resFile = library.getResourcesFile();
            if (!resFile.exists() || !hasActualResources(resFile)) {
                mProject.getLogger().w(TAG, "Skipping R.java — no real resources: " + library.getName());
                continue;
            }
            
            String packageName = getValidPackageName(library);
            if (packageName == null) {
                mProject.getLogger().w(TAG, "Skipping R.java — invalid package name: " + library.getName());
                continue;
            }
            
            mProject.getLogger().d(TAG, "Adding extra package: " + packageName);
            if (sb.length() > 0) {
                sb.append(":");
            }
            sb.append(packageName);
        }
        
        if (sb.length() > 0) {
            args.add("--extra-packages");
            args.add(sb.substring(0, sb.length()));
            mProject.getLogger().d(TAG, "Extra packages: " + sb.toString());
        } else {
            mProject.getLogger().d(TAG, "No valid extra packages to include");
        }
        
        args.add("-o");
        args.add(createNewFile(binDir, "generated.apk.res").getAbsolutePath());
        mProject.getLogger().d(TAG, "Link command: " + args);
        
        executor.setCommands(args);
        String result = executor.execute();
        mProject.getLogger().d(TAG, "Link output: " + result);
        if (!result.isEmpty()) {
            mProject.getLogger().e(TAG, "Resource linking failed: " + result);
            throw new CompilerException(result);
        }
        
        // ---- proto pass (sirf AAB ke liye) ----
try {
    com.nexusteam.sdk.project.aab.AABHandler h =
            new com.nexusteam.sdk.project.aab.AABHandler(mProject.getId());
    if (h.isAabEnabled() || h.isGenerateWithApk()) {
        ArrayList<String> p = new ArrayList<String>();
        for (int i = 0; i < args.size(); i++) {
            String a = args.get(i);
            if (a.equals("--java") || a.equals("--extra-packages") || a.equals("-o")) {
                i++; // iski value bhi skip
                continue;
            }
            p.add(a);
        }
        p.add("--proto-format");
        p.add("-o");
        p.add(createNewFile(binDir, "generated.proto.res").getAbsolutePath());
        mProject.getLogger().d(TAG, "Proto link command: " + p);
        executor.setCommands(p);
        String pr = executor.execute();
        mProject.getLogger().d(TAG, "Proto link output: " + pr);
        if (!pr.isEmpty()) {
            mProject.getLogger().w(TAG, "Proto link failed, AAB nahi banega: " + pr);
        }
    }
} catch (Throwable t) {
    mProject.getLogger().w(TAG, "Proto pass error: " + t.getMessage());
}
        
        cleanupTempFiles();

        if (incrementalBuild) {
            IncrementalBuild.markUpToDate(mProject, "aapt2_link", linkSignature());
        }
    }

    /**
     * AAPT2 link ke saare inputs ka signature: compiled res zips + manifest +
     * android.jar + sdk/version + assets + aab flag.
     */
    private String linkSignature() {
        StringBuilder extras = new StringBuilder();
        extras.append(mProject.getMinSdk()).append('|')
              .append(mProject.getTargetSdk()).append('|')
              .append(mProject.getVersionCode()).append('|')
              .append(mProject.getVersionName()).append('|');
        File manifest = mProject.getManifestFile();
        extras.append(manifest != null ? IncrementalBuild.describe(manifest) : "no-manifest").append('|');
        File assets = mProject.getAssetsFile();
        extras.append(assets != null ? IncrementalBuild.describeCheap(assets) : "no-assets").append('|');
        boolean aab = false;
        try {
            com.nexusteam.sdk.project.aab.AABHandler h =
                    new com.nexusteam.sdk.project.aab.AABHandler(mProject.getId());
            aab = h.isAabEnabled() || h.isGenerateWithApk();
        } catch (Throwable ignored) {
        }
        extras.append("aab=").append(aab).append('|');
        extras.append(IncrementalBuild.librariesSignature(mProject));

        // Library zips bade hote hain (AndroidX me tens of MB) aur cache se copy hote hain;
        // unka MD5 har build me padhna slow hai. Unke liye naam + size kaafi hai (content badalne
        // par library signature/cache sig badal kar size/zip alag ho jaata hai). Project zips ka MD5 lete hain.
        StringBuilder sb = new StringBuilder(extras.toString()).append('\n');
        File[] zips = resPath != null ? resPath.listFiles() : null;
        if (zips != null) {
            java.util.Arrays.sort(zips);
            for (File z : zips) {
                if (!z.isFile()) {
                    continue;
                }
                if (z.getName().startsWith("lib_")) {
                    sb.append(z.getName()).append(':').append(z.length()).append('\n');
                } else {
                    sb.append(IncrementalBuild.describe(z)).append('\n');
                }
            }
        }
        return IncrementalBuild.md5OfString(sb.toString());
    }
    
    // ==================================================================
    //  Incremental build support
    // ==================================================================

    /** Build settings ka "incremental_build" toggle padhta hai. Koi bhi gadbad -> OFF (safe). */
    private boolean isIncrementalBuildEnabled() {
        try {
            String scId = mProject != null ? mProject.getId() : null;
            if (scId == null || scId.trim().isEmpty()) {
                mProject.getLogger().d(TAG, "Incremental build: project id nahi hai, full build");
                return false;
            }
            com.nexusteam.blacklogics.model.BuildSettings settings =
                    new com.nexusteam.blacklogics.model.BuildSettings(scId);
            boolean enabled = settings.loadConfig().isIncrementalBuildActive();
            mProject.getLogger().d(TAG, "Incremental build setting (" + scId + ") = " + enabled);
            return enabled;
        } catch (Throwable t) {
            if (mProject != null && mProject.getLogger() != null) {
                mProject.getLogger().w(TAG, "Incremental build setting read fail, full build: " + t.getMessage());
            }
            return false;
        }
    }

    /** Ek project resource dir: incremental ON par sirf changed files compile. */
    private void compileProjectResourceDir(File resourcesDir, File outputZip) throws CompilerException, IOException {
        if (!incrementalBuild) {
            compileDirFull(resourcesDir, outputZip);
            return;
        }
        boolean done = false;
        try {
            done = compileDirIncremental(resourcesDir, outputZip);
        } catch (Throwable t) {
            mProject.getLogger().w(TAG, "Incremental resource compile fail ("
                    + resourcesDir.getName() + "): " + t.getMessage());
        }
        if (!done) {
            mProject.getLogger().d(TAG, "Incremental fail -> full compile: " + resourcesDir.getAbsolutePath());
            compileDirFull(resourcesDir, outputZip);
        }
    }

    /** Purana behaviour: poore resource dir ko ek saath compile karta hai. */
    private void compileDirFull(File resourcesDir, File outputZip) throws CompilerException, IOException {
        ArrayList<String> args = new ArrayList<String>();
        args.add(getAAPT2File().getAbsolutePath());
        args.add("compile");
        args.add("--dir");
        args.add(resourcesDir.getAbsolutePath());
        args.add("-o");
        args.add(outputZip.getAbsolutePath());

        mProject.getLogger().d(TAG, "Compile command: " + args);
        executor.setCommands(args);
        String result = executor.execute();
        mProject.getLogger().d(TAG, "Compile output: " + result);
        if (!result.isEmpty()) {
            mProject.getLogger().e(TAG, "Resource compilation failed: " + result);
            throw new CompilerException(result);
        }
    }

    /**
     * Per-file incremental compile.
     * Cache: build_cache/aapt2/d_<hash>/flat/*.flat + manifest.txt (relPath \t md5 \t flats).
     *  - content same  -> kuch compile nahi, cached flat reuse
     *  - file edit     -> sirf wahi file compile
     *  - file add      -> sirf nayi file compile
     *  - file delete   -> us dir ka full compile + cache re-seed (safe, aur delete rarely hota hai)
     *  - kuch doubtful -> full compile, build kabhi galat nahi hota
     */
    private boolean compileDirIncremental(File resourcesDir, File outputZip) throws Exception {
        String key = "d_" + Math.abs(resourcesDir.getAbsolutePath().hashCode());
        File dirCache = new File(resCacheRoot, key);
        File flatDir = new File(dirCache, "flat");
        File manifestFile = new File(dirCache, "manifest.txt");
        FileUtil.makeDir(flatDir.getPath());

        Map<String, Entry> previous = readManifest(manifestFile);

        List<File> files = new ArrayList<File>();
        collectResourceFiles(resourcesDir, files);

        Map<String, String> current = new LinkedHashMap<String, String>();
        for (File file : files) {
            current.put(relativePath(resourcesDir, file), hashOf(file));
        }

        // Pehla incremental build: cache khaali -> full compile se cache seed.
        if (previous.isEmpty()) {
            mProject.getLogger().d(TAG, "Incremental: cache empty, full compile + seed: "
                    + resourcesDir.getAbsolutePath());
            compileDirFull(resourcesDir, outputZip);
            seedCacheFromZip(outputZip, flatDir, current, manifestFile);
            return true;
        }

        // File delete: flat ka naam reliably map nahi hota, isliye full compile + re-seed.
        boolean hasRemoval = false;
        for (String rel : previous.keySet()) {
            if (!current.containsKey(rel)) {
                hasRemoval = true;
                break;
            }
        }
        if (hasRemoval) {
            mProject.getLogger().d(TAG, "Incremental: resource deleted, full compile + seed: "
                    + resourcesDir.getAbsolutePath());
            compileDirFull(resourcesDir, outputZip);
            seedCacheFromZip(outputZip, flatDir, current, manifestFile);
            return true;
        }

        // Kaun kaun se files badle / naye hain.
        ArrayList<File> changed = new ArrayList<File>();
        for (File file : files) {
            String rel = relativePath(resourcesDir, file);
            Entry old = previous.get(rel);
            if (old == null || !current.get(rel).equals(old.hash) || !flatsPresent(flatDir, old.flats)) {
                changed.add(file);
            }
        }

        if (changed.isEmpty()) {
            mProject.getLogger().d(TAG, "Incremental: 0 resource changed, " + files.size()
                    + " file(s) cached flat reuse (" + resourcesDir.getName() + ")");
            zipFlatDir(flatDir, outputZip);
            return true;
        }

        mProject.getLogger().d(TAG, "Incremental: " + changed.size() + " recompile, "
                + (files.size() - changed.size()) + " reused (" + resourcesDir.getName() + ")");
        onProgressUpdate("AAPT2 > " + changed.size() + " changed resource(s) recompiling");

        Map<String, Entry> result = new LinkedHashMap<String, Entry>(previous);
        for (File file : changed) {
            String rel = relativePath(resourcesDir, file);
            List<String> produced = compileSingleResource(file, flatDir);
            if (produced == null || produced.isEmpty()) {
                mProject.getLogger().w(TAG, "Single resource compile fail: " + file.getName());
                return false;
            }
            // Purani flat ka naam badal gaya ho to stale flat hata do,
            // warna link me wahi resource do baar chala jayega.
            Entry oldEntry = previous.get(rel);
            if (oldEntry != null && oldEntry.flats != null) {
                for (String stale : oldEntry.flats) {
                    if (!produced.contains(stale)) {
                        new File(flatDir, stale).delete();
                    }
                }
            }
            result.put(rel, new Entry(current.get(rel), produced));
            mProject.getLogger().d(TAG, "Recompiled resource: " + rel);
        }

        writeManifest(manifestFile, result);
        zipFlatDir(flatDir, outputZip);
        return true;
    }

    /** Sab flats maujood hain? (seeded entries me list khaali ho sakti hai -> maan lete hain) */
    private boolean flatsPresent(File flatDir, List<String> flats) {
        if (flats == null || flats.isEmpty()) {
            return true;
        }
        for (String flat : flats) {
            if (!new File(flatDir, flat).isFile()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Ek file ko khaali temp dir me compile karta hai, phir asli flat naam ke saath
     * flatDir me move karta hai. Return: produce hui flat file ke naam (fail par null).
     */
    private List<String> compileSingleResource(File file, File flatDir) {
        File tmpDir = new File(flatDir.getParentFile(), "tmp");
        deleteRecursive(tmpDir);
        FileUtil.makeDir(tmpDir.getPath());

        ArrayList<String> args = new ArrayList<String>();
        try {
            args.add(getAAPT2File().getAbsolutePath());
        } catch (Exception e) {
            return null;
        }
        args.add("compile");
        args.add(file.getAbsolutePath());
        args.add("-o");
        args.add(tmpDir.getAbsolutePath());

        executor.setCommands(args);
        String result = executor.execute();
        if (result != null && !result.isEmpty()) {
            mProject.getLogger().w(TAG, "aapt2 compile output for " + file.getName() + ": " + result);
            deleteRecursive(tmpDir);
            return null;
        }

        List<String> produced = new ArrayList<String>();
        File[] made = tmpDir.listFiles();
        if (made != null) {
            for (File flat : made) {
                if (!flat.isFile()) {
                    continue;
                }
                File dest = new File(flatDir, flat.getName());
                if (dest.exists()) {
                    dest.delete();
                }
                if (!flat.renameTo(dest)) {
                    try {
                        FileUtil.copyFile(flat.getAbsolutePath(), dest.getAbsolutePath());
                    } catch (Throwable t) {
                        mProject.getLogger().w(TAG, "flat move fail: " + flat.getName());
                        continue;
                    }
                }
                produced.add(dest.getName());
            }
        }
        deleteRecursive(tmpDir);
        return produced;
    }

    /** Full compile ke zip se flat cache seed karta hai (pehla incremental build fast rahe). */
    private void seedCacheFromZip(File zip, File flatDir, Map<String, String> hashes, File manifestFile) {
        deleteRecursive(flatDir);
        FileUtil.makeDir(flatDir.getPath());

        ZipFile zipFile = null;
        try {
            zipFile = new ZipFile(zip);
            Enumeration<? extends ZipEntry> entries = zipFile.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                if (entry.isDirectory() || !entry.getName().endsWith(".flat")) {
                    continue;
                }
                String flatName = new File(entry.getName()).getName();
                InputStream in = zipFile.getInputStream(entry);
                try {
                    copyStream(in, new FileOutputStream(new File(flatDir, flatName)));
                } finally {
                    in.close();
                }
            }
        } catch (Exception e) {
            mProject.getLogger().w(TAG, "Cache seed fail: " + e.getMessage());
        } finally {
            if (zipFile != null) {
                try {
                    zipFile.close();
                } catch (IOException ignored) {
                }
            }
        }

        // Seed me flat naam map nahi karte: ye entries "trusted" hain, content badalne
        // par us file ko compile karke asli naam record kar liya jaata hai.
        Map<String, Entry> seeded = new LinkedHashMap<String, Entry>();
        for (Map.Entry<String, String> e : hashes.entrySet()) {
            seeded.put(e.getKey(), new Entry(e.getValue(), new ArrayList<String>()));
        }
        writeManifest(manifestFile, seeded);
    }

    /** flat cache dir ko wapas aapt2 link ke liye zip me pack karta hai. */
    private void zipFlatDir(File flatDir, File outputZip) throws IOException {
        File[] flats = flatDir.listFiles();
        if (flats != null) {
            java.util.Arrays.sort(flats);
        }
        ZipOutputStream zos = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(outputZip, false)));
        try {
            if (flats != null) {
                for (File flat : flats) {
                    if (!flat.isFile()) {
                        continue;
                    }
                    ZipEntry flatEntry = new ZipEntry(flat.getName());
                    // Fixed time: warna har build me zip ka MD5 badalta hai aur link skip nahi hota.
                    flatEntry.setTime(315532800000L);
                    zos.putNextEntry(flatEntry);
                    InputStream in = new FileInputStream(flat);
                    try {
                        copyStream(in, zos);
                    } finally {
                        in.close();
                    }
                    zos.closeEntry();
                }
            }
        } finally {
            zos.close();
        }
    }

    /** Library resources: dir signature same -> cached zip copy, warna compile + cache. */
    private void compileLibraryResources(Library library, File resFile, File output)
            throws CompilerException, IOException {
        if (!incrementalBuild) {
            compileDirFull(resFile, output);
            return;
        }
        try {
            String key = "lib_" + Math.abs((library.getName() + "_" + resFile.getAbsolutePath()).hashCode());
            File cachedZip = new File(resCacheRoot, key + ".zip");
            File sigFile = new File(resCacheRoot, key + ".sig");
            String signature = dirSignature(resFile);

            // Cache tabhi use karo jab zip me asli .flat entries hon. Khaali/adhoora
            // zip use karne se library ke R class (jaise androidx.appcompat.R$drawable)
            // ban nahi paate aur app runtime pe ClassNotFoundException deta hai.
            if (cachedZip.exists() && hasFlatEntries(cachedZip) && signature != null
                    && signature.equals(FileUtil.readFile(sigFile.getPath()).trim())) {
                FileUtil.copyFile(cachedZip.getAbsolutePath(), output.getAbsolutePath());
                mProject.getLogger().d(TAG, "Incremental: library cache hit: " + library.getName());
                return;
            }

            compileDirFull(resFile, output);
            FileUtil.copyFile(output.getAbsolutePath(), cachedZip.getAbsolutePath());
            FileUtil.writeFile(sigFile.getPath(), signature != null ? signature : "");
        } catch (Throwable t) {
            mProject.getLogger().w(TAG, "Library incremental fail (" + library.getName() + "): " + t.getMessage());
            if (!output.exists() || output.length() == 0) {
                compileDirFull(resFile, output);
            }
        }
    }

    /** Res dir ke saare files ka signature (path + size + mtime). */
    private String dirSignature(File dir) {
        try {
            List<File> files = new ArrayList<File>();
            collectResourceFiles(dir, files);
            StringBuilder sb = new StringBuilder();
            for (File file : files) {
                sb.append(relativePath(dir, file)).append(':')
                  .append(file.length()).append(':')
                  .append(file.lastModified()).append('\n');
            }
            return md5(sb.toString());
        } catch (Throwable t) {
            return null;
        }
    }

    private void collectResourceFiles(File dir, List<File> out) {
        File[] children = dir.listFiles();
        if (children == null) {
            return;
        }
        for (File child : children) {
            if (child.isDirectory()) {
                collectResourceFiles(child, out);
            } else if (child.isFile() && !child.getName().startsWith(".")) {
                out.add(child);
            }
        }
    }

    private String relativePath(File root, File file) {
        String rootPath = root.getAbsolutePath();
        String path = file.getAbsolutePath();
        if (path.startsWith(rootPath)) {
            path = path.substring(rootPath.length());
            if (path.startsWith(File.separator)) {
                path = path.substring(File.separator.length());
            }
        }
        return path.replace(File.separatorChar, '/');
    }

    private String hashOf(File file) {
        FileInputStream in = null;
        try {
            MessageDigest digest = MessageDigest.getInstance("MD5");
            in = new FileInputStream(file);
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) > 0) {
                digest.update(buffer, 0, read);
            }
            return toHex(digest.digest());
        } catch (Exception e) {
            return file.length() + ":" + file.lastModified();
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    private String md5(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("MD5");
            return toHex(digest.digest(value.getBytes("UTF-8")));
        } catch (Exception e) {
            return String.valueOf(value.hashCode());
        }
    }

    private String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(b & 0xff);
            if (hex.length() == 1) {
                sb.append('0');
            }
            sb.append(hex);
        }
        return sb.toString();
    }

    /** Ek resource file ka cache entry: content hash + uski flat file name(s). */
    private static class Entry {
        String hash;
        List<String> flats;

        Entry(String hash, List<String> flats) {
            this.hash = hash;
            this.flats = flats != null ? flats : new ArrayList<String>();
        }
    }

    private Map<String, Entry> readManifest(File manifestFile) {
        Map<String, Entry> map = new LinkedHashMap<String, Entry>();
        if (manifestFile == null || !manifestFile.isFile()) {
            return map;
        }
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader(manifestFile));
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\t", -1);
                if (parts.length < 2 || parts[0].isEmpty()) {
                    continue;
                }
                List<String> flats = new ArrayList<String>();
                if (parts.length > 2 && !parts[2].isEmpty()) {
                    for (String flat : parts[2].split(",")) {
                        if (!flat.isEmpty()) {
                            flats.add(flat);
                        }
                    }
                }
                map.put(parts[0], new Entry(parts[1], flats));
            }
        } catch (Exception e) {
            mProject.getLogger().w(TAG, "Manifest read fail: " + e.getMessage());
            map.clear();
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException ignored) {
                }
            }
        }
        return map;
    }

    private void writeManifest(File manifestFile, Map<String, Entry> entries) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Entry> entry : entries.entrySet()) {
            StringBuilder flats = new StringBuilder();
            for (String flat : entry.getValue().flats) {
                if (flats.length() > 0) {
                    flats.append(',');
                }
                flats.append(flat);
            }
            sb.append(entry.getKey()).append('\t')
              .append(entry.getValue().hash).append('\t')
              .append(flats).append('\n');
        }
        FileUtil.writeFile(manifestFile.getPath(), sb.toString());
    }

    private void copyStream(InputStream in, OutputStream out) throws IOException {
        byte[] buffer = new byte[8192];
        int read;
        while ((read = in.read(buffer)) > 0) {
            out.write(buffer, 0, read);
        }
        out.flush();
    }

    private void compileLibraries() throws CompilerException, IOException {
        ArrayList<String> args = new ArrayList<String>();
        
        for (Library library : mLibraries) {
            if (compiledLibraries.contains(library.getName())) {
                mProject.getLogger().d(TAG, "Skipping duplicate library: " + library.getName());
                continue;
            }
            
            File resFile = library.getResourcesFile();
            if (!resFile.exists()) {
                mProject.getLogger().w(TAG, "Resource folder doesn't exist at path: " + resFile.getAbsolutePath());
                continue;
            }
            
            if (!hasActualResources(resFile)) {
                mProject.getLogger().d(TAG, "Library has no resources, skipping: " + library.getName());
                continue;
            }
            
            String packageName = getValidPackageName(library);
            if (packageName == null) {
                mProject.getLogger().e(TAG, "Cannot compile library without package name: " + library.getName());
                continue;
            }
            
            mProject.getLogger().d(TAG, "Compiling library: " + library.getName() + 
                " with package: " + packageName + " at " + resFile.getAbsolutePath());
            
            File output = createNewFile(resPath, "lib_" + library.getName() + "_" +
                Math.abs(resFile.getAbsolutePath().hashCode()) + ".zip");

            mProject.getLogger().d(TAG, "Library compile: " + library.getName()
                + " (" + resFile.getAbsolutePath() + ")");

            compileLibraryResources(library, resFile, output);
            
            compiledLibraries.add(library.getName());
        }
    }
    
    private String getValidPackageName(Library library) {
        String libName = library.getName();
        
        if (libName != null && libName.toLowerCase().contains("androidx")) {
            return getAndroidXPackage(libName);
        }
        
        // local_library JSON ka "packageName" sabse pehle - kai libs me
        // AndroidManifest.xml hota hi nahi, aur tab tak R class ka package
        // galat generate hota tha.
        String declared = library.getDeclaredPackageName();
        if (isValidPackage(declared)) {
            return declared;
        }
        
        String fromManifest = getPackageFromManifest(library);
        if (isValidPackage(fromManifest)) {
            return fromManifest;
        }
        
        String fromLibrary = library.getPackageName();
        if (isValidPackage(fromLibrary)) {
            return fromLibrary;
        }
        
        if (libName == null || libName.isEmpty()) {
            libName = "library_" + System.currentTimeMillis();
        }
        
        String generated = "com.lib." + libName.toLowerCase()
            .replaceAll("[^a-z0-9]", "_")
            .replaceAll("_+", "_")
            .replaceAll("^_|_$", "");
        
        if (generated.isEmpty() || generated.equals("com.lib.")) {
            generated = "com.lib." + System.currentTimeMillis();
        }
        
        mProject.getLogger().w(TAG, "Generated package for " + libName + ": " + generated);
        return generated;
    }
    
    private String getAndroidXPackage(String libName) {
        if (libName.contains("appcompat")) return "androidx.appcompat";
        if (libName.contains("material")) return "com.google.android.material";
        if (libName.contains("core")) return "androidx.core";
        if (libName.contains("constraintlayout")) return "androidx.constraintlayout";
        if (libName.contains("recyclerview")) return "androidx.recyclerview";
        if (libName.contains("cardview")) return "androidx.cardview";
        if (libName.contains("fragment")) return "androidx.fragment";
        if (libName.contains("lifecycle")) return "androidx.lifecycle";
        if (libName.contains("room")) return "androidx.room";
        if (libName.contains("paging")) return "androidx.paging";
        if (libName.contains("navigation")) return "androidx.navigation";
        if (libName.contains("work")) return "androidx.work";
        if (libName.contains("biometric")) return "androidx.biometric";
        if (libName.contains("camera")) return "androidx.camera";
        if (libName.contains("media")) return "androidx.media";
        if (libName.contains("preference")) return "androidx.preference";
        if (libName.contains("legacy")) return "androidx.legacy";
        if (libName.contains("multidex")) return "androidx.multidex";
        if (libName.contains("test")) return "androidx.test";
        
        String generated = "androidx." + libName.toLowerCase()
            .replace("androidx", "")
            .replaceAll("[^a-z0-9]", "_")
            .replaceAll("_+", "_")
            .replaceAll("^_|_$", "");
        
        if (generated.isEmpty() || generated.equals("androidx.")) {
            generated = "androidx.library";
        }
        
        return generated;
    }
    
    private String getPackageFromManifest(Library library) {
        BufferedReader reader = null;
        try {
            // JSON/local_library me diya gaya manifestPath pehle try karo, phir
            // <lib folder>/AndroidManifest.xml. AAR wali libs ka manifest bhi
            // getManifestFile() se hi milta hai.
            File manifest = library.getManifestFile();
            if (manifest == null || !manifest.exists()) {
                manifest = new File(library.getPath(), "AndroidManifest.xml");
            }
            if (!manifest.exists()) {
                return null;
            }
            
            reader = new BufferedReader(new FileReader(manifest));
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.contains("package=")) {
                    int start = line.indexOf("package=\"");
                    if (start != -1) {
                        start += 9;
                        int end = line.indexOf("\"", start);
                        if (end != -1) {
                            String pkg = line.substring(start, end).trim();
                            return pkg;
                        }
                    }
                }
            }
        } catch (Exception e) {
            mProject.getLogger().w(TAG, "Failed to read manifest for: " + library.getName());
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException e) {
                }
            }
        }
        return null;
    }
    
    private boolean isValidPackage(String packageName) {
        if (packageName == null) return false;
        if (packageName.trim().isEmpty()) return false;
        if (packageName.equalsIgnoreCase("null")) return false;
        if (!packageName.matches("[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+")) {
            return false;
        }
        return true;
    }
    
    private boolean hasActualResources(File resDir) {
        if (!resDir.exists() || !resDir.isDirectory()) return false;
        File[] subDirs = resDir.listFiles();
        if (subDirs == null || subDirs.length == 0) return false;
        for (File sub : subDirs) {
            if (sub.isDirectory()) {
                File[] files = sub.listFiles();
                if (files != null && files.length > 0) {
                    for (File f : files) {
                        if (f.isFile()) return true;
                    }
                }
            }
        }
        return false;
    }
    
    /**
     * Link skip se pehle ka safety check. Sirf signature match hone se link skip
     * nahi karte - output file, R.java aur har library ka res zip bhi maujood
     * hona chahiye. Warna R class adhoori ban jaati hai (runtime crash).
     */
    private boolean linkOutputsOk() {
        File linked = new File(binDir, "generated.apk.res");
        if (!linked.isFile() || linked.length() == 0) {
            mProject.getLogger().d(TAG, "Link skip nahi: generated.apk.res missing");
            return false;
        }

        if (!hasRJavaUnder(genDir)) {
            mProject.getLogger().d(TAG, "Link skip nahi: gen/ me R.java nahi hai");
            return false;
        }

        // Har us library ka res zip bin/res me hona chahiye jiske paas asli resources hain.
        for (Library library : mLibrariesCopy) {
            if (!library.requiresResourceFile()) {
                continue;
            }
            File resFile = library.getResourcesFile();
            if (resFile == null || !resFile.exists() || !hasActualResources(resFile)) {
                continue;
            }
            File expected = new File(resPath, "lib_" + library.getName() + "_" +
                    Math.abs(resFile.getAbsolutePath().hashCode()) + ".zip");
            if (!hasFlatEntries(expected)) {
                mProject.getLogger().d(TAG, "Link skip nahi: library res zip missing "
                        + library.getName());
                return false;
            }
            // Is library ki R.java (jaise gen/androidx/appcompat/R.java) bhi maujood honi chahiye.
            String pkg = getValidPackageName(library);
            if (pkg != null) {
                File libR = new File(genDir, pkg.replace('.', '/') + "/R.java");
                if (!libR.isFile() || libR.length() == 0) {
                    mProject.getLogger().d(TAG, "Link skip nahi: R.java missing for " + pkg);
                    return false;
                }
            }
        }
        return true;
    }

    private boolean hasRJavaUnder(File dir) {
        File[] children = dir != null ? dir.listFiles() : null;
        if (children == null) {
            return false;
        }
        for (File child : children) {
            if (child.isDirectory()) {
                if (hasRJavaUnder(child)) {
                    return true;
                }
            } else if (child.getName().equals("R.java") && child.length() > 0) {
                return true;
            }
        }
        return false;
    }

    /** Zip me kam se kam ek .flat entry hai? (khaali/adhoora cache pakadne ke liye) */
    private boolean hasFlatEntries(File zipFile) {
        if (zipFile == null || !zipFile.isFile() || zipFile.length() == 0) {
            return false;
        }
        ZipFile zip = null;
        try {
            zip = new ZipFile(zipFile);
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                if (!entry.isDirectory() && entry.getName().endsWith(".flat")) {
                    return true;
                }
            }
        } catch (Exception e) {
            return false;
        } finally {
            if (zip != null) {
                try {
                    zip.close();
                } catch (Exception ignored) {
                }
            }
        }
        return false;
    }

    private boolean hasValidResources(File zipFile) {
        ZipFile zip = null;
        try {
            zip = new ZipFile(zipFile);
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                if (!entry.isDirectory() && (entry.getName().endsWith(".flat") || 
                    entry.getName().endsWith(".xml") || 
                    entry.getName().endsWith(".png") ||
                    entry.getName().endsWith(".jpg") ||
                    entry.getName().endsWith(".9.png"))) {
                    zip.close();
                    return true;
                }
            }
            zip.close();
        } catch (Exception e) {
            return false;
        }
        return false;
    }
    
    private void deleteRecursive(File file) {
        if (file == null || !file.exists()) {
            return;
        }
        File[] children = file.listFiles();
        if (children != null) {
            for (File child : children) {
                deleteRecursive(child);
            }
        }
        file.delete();
    }

    private File createNewFile(File parent, String name) throws IOException {
        File createdFile = new File(parent, name);
        parent.mkdirs();
        createdFile.createNewFile();
        return createdFile;
    }
    
    private File getAAPT2File() throws CompilerException, IOException {
        File nativeLibrary = new File(ApplicationLoader.applicationContext.getApplicationInfo().nativeLibraryDir + "/libaapt2.so");
        
        if (!nativeLibrary.exists()) {
            throw new CompilerException("AAPT2 binary not found");
        }
        
        mProject.getLogger().d(TAG, "AAPT2 binary path: " + nativeLibrary.getAbsolutePath());
        return nativeLibrary;
    }
    
    private void cleanupTempFiles() {
        mProject.getLogger().d(TAG, "🧹 Cleaning up AAPT2 temporary files...");
        
        if (resPath != null && resPath.exists()) {
            File[] tempFiles = resPath.listFiles();
            if (tempFiles != null) {
                int deletedCount = 0;
                for (File file : tempFiles) {
                    if (file.getName().endsWith(".zip")) {
                        if (file.delete()) {
                            deletedCount++;
                        }
                    }
                }
                mProject.getLogger().d(TAG, "Deleted " + deletedCount + " temp resource files");
            }
        }
        
        System.gc();
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
        }
        
        Runtime runtime = Runtime.getRuntime();
        mProject.getLogger().d(TAG, "💾 Memory after AAPT2 cleanup: " +
            (runtime.freeMemory() / (1024 * 1024)) + "MB free / " +
            (runtime.totalMemory() / (1024 * 1024)) + "MB total");
    }
}