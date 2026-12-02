package com.nexusteam.blacklogics.compiler;

import com.nexusteam.blacklogics.builder.ApplicationLoader;
import com.nexusteam.blacklogics.utils.FileUtil;
import com.nexusteam.blacklogics.builder.model.Project;
import com.nexusteam.blacklogics.builder.util.Decompress;
import com.nexusteam.blacklogics.compiler.exception.CompilerException;

import com.github.megatronking.stringfog.IKeyGenerator;
import com.github.megatronking.stringfog.plugin.StringFogClassInjector;
import com.github.megatronking.stringfog.plugin.StringFogMode;
import com.github.megatronking.stringfog.plugin.kg.RandomKeyGenerator;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import android.util.Log;

public class StringFogCompiler extends Compiler {

    private static final String TAG = "StringFog";
    private static final String ASSET_ZIP = "stringfog.zip";
    private static final String RUNTIME_MARKER =
            "com/github/megatronking/stringfog/xor/StringFogImpl.class";
    private static final String FOG_IMPL =
            "com.github.megatronking.stringfog.xor.StringFogImpl";

    private final Project mProject;
    private File runtimeDir;

    private StringFogClassInjector fogInjector;
    private String lastFogFailureReason;
    private int lastFogScannedCount;

    public StringFogCompiler(Project project) {
        this.mProject = project;
        setProject(project);
        this.runtimeDir = new File(
                ApplicationLoader.applicationContext.getFilesDir(),
                "temp/stringfog");
    }

    @Override
    public void prepare() throws CompilerException, IOException {
        onProgressUpdate("StringFog > Preparing...");
        Log.d(TAG, "Preparing StringFog (direct dependency mode)");

        if (!isEnabled()) {
            Log.d(TAG, "StringFog disabled – skip prepare");
            return;
        }

        FileUtil.makeDir(runtimeDir.getAbsolutePath());
        ensureRuntimeClassesExtracted();

        IKeyGenerator keyGenerator = new RandomKeyGenerator();

        // Mapping OFF permanently.
        // StringFogMappingPrinter final hai aur uske andar ka NPE catch nahi ho sakta.
        // Mapping optional hai — encryption zaroori hai. Isliye null.
        fogInjector = new StringFogClassInjector(
                new String[0],
                keyGenerator,
                FOG_IMPL,
                StringFogMode.base64,
                FOG_IMPL,
                null
        );

        Log.d(TAG, "StringFog ready (mapping=off, encryption=on)");
    }

    @Override
    public void run() throws CompilerException, IOException {
        if (!isEnabled()) {
            onProgressUpdate("StringFog > Skipped (disabled)");
            return;
        }

        onProgressUpdate("StringFog > Injecting runtime...");
        Log.d(TAG, "Injecting StringFog runtime classes");

        File destDir;
        try {
            destDir = getClassOutputDir();
        } catch (CompilerException e) {
            destDir = new File(mProject.getOutputFile(), "bin/classes");
            if (!destDir.exists()) destDir.mkdirs();
        }

        int copied = copyClassFiles(runtimeDir, destDir);
        Log.d(TAG, "Injected " + copied + " runtime class file(s)");

        onProgressUpdate("StringFog > Encrypting strings (ASM)...");
        Log.d(TAG, "Running StringFog ASM transform (direct)");

        int transformed = 0;
        try {
            transformed = fogDirectory(destDir);
        } catch (Throwable t) {
            Log.e(TAG, "ASM transform failed: " + t.getMessage(), t);
            Log.w(TAG, "StringFog transform failed (build continues): " + t.getMessage());
            onProgressUpdate("StringFog > Skipped (transform error)");
            return;
        }

        Log.d(TAG, "StringFog complete. Transformed classes: " + transformed);

        if (transformed == 0) {
            String reason = (lastFogFailureReason != null)
                    ? lastFogFailureReason
                    : "no eligible .class files found — " + lastFogScannedCount
                      + " file(s) scanned in " + destDir.getAbsolutePath();

            Log.w(TAG, "StringFog transformed 0 classes (build continues): " + reason);
            onProgressUpdate("StringFog > Skipped (" + reason + ")");
            return;
        }

        onProgressUpdate("StringFog > Complete (" + transformed + " classes)");
    }

    private int fogDirectory(File dir) throws Exception {
        if (fogInjector == null) {
            throw new CompilerException("StringFog Injector not ready. Call prepare() first.");
        }

        List<File> classFiles = new ArrayList<File>();
        collectClassFiles(dir, classFiles);
        lastFogScannedCount = classFiles.size();

        int count = 0;
        File tempOut = new File(dir.getParentFile(), "stringfog_tmp");
        FileUtil.makeDir(tempOut.getAbsolutePath());

        for (File classFile : classFiles) {
            if (classFile.getName().contains("StringFog") ||
                    classFile.getAbsolutePath().contains("stringfog") ||
                    classFile.getAbsolutePath().contains("megatronking")) {
                continue;
            }

            String relativePath = classFile.getAbsolutePath()
                    .substring(dir.getAbsolutePath().length() + 1);
            File rel = new File(tempOut, relativePath);
            File parent = rel.getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();

            try {
                fogInjector.doFog2Class(classFile, rel);

                if (rel.exists() && rel.length() > 0) {
                    byte[] data = readFile(rel);
                    writeFile(classFile, data);
                    rel.delete();
                    count++;
                } else {
                    if (rel.exists()) rel.delete();
                }
            } catch (Throwable t) {
                Log.e(TAG, "Skip class " + classFile.getName() + ": "
                        + t.getClass().getName() + ": " + t.getMessage(), t);

                if (lastFogFailureReason == null) {
                    lastFogFailureReason = classFile.getName() + ": "
                            + t.getClass().getSimpleName() + ": " + t.getMessage();
                }
            }
        }

        deleteRecursive(tempOut);
        return count;
    }

    private void ensureRuntimeClassesExtracted() throws CompilerException {
        if (runtimeDir.exists()) {
            deleteRecursive(runtimeDir);
        }
        FileUtil.makeDir(runtimeDir.getAbsolutePath());

        Log.d(TAG, "Extracting runtime classes from " + ASSET_ZIP);
        try {
            Decompress.unzipFromAssets(
                    ApplicationLoader.applicationContext,
                    ASSET_ZIP,
                    runtimeDir.getAbsolutePath());
        } catch (Exception e) {
            throw new CompilerException(
                    "StringFog runtime assets missing. Put stringfog.zip in assets/\n"
                    + e.getMessage());
        }

        if (!new File(runtimeDir, RUNTIME_MARKER).exists()) {
            throw new CompilerException("StringFog runtime classes missing after extraction");
        }
        Log.d(TAG, "Runtime classes extracted OK");
    }

    private boolean isEnabled() {
        try {
            Class<?> cls = Class.forName(
                    "com.nexusteam.sdk.project.stringfog.StringfogHandler");
            Object h = cls.getConstructor(String.class).newInstance(mProject.getId());
            Object r = cls.getMethod("isStringfogEnabled").invoke(h);
            return r instanceof Boolean && (Boolean) r;
        } catch (Throwable t) {
            Log.d(TAG, "Handler check: " + t.getMessage());
            return false;
        }
    }

    private int copyClassFiles(File srcRoot, File destRoot) throws IOException {
        return copyClassFilesRecursive(srcRoot, srcRoot, destRoot);
    }

    private int copyClassFilesRecursive(File root, File current, File destRoot)
            throws IOException {
        int count = 0;
        File[] files = current.listFiles();
        if (files == null) return 0;

        for (File f : files) {
            if (f.isDirectory()) {
                count += copyClassFilesRecursive(root, f, destRoot);
            } else if (f.getName().endsWith(".class")) {
                String rel = f.getAbsolutePath()
                        .substring(root.getAbsolutePath().length() + 1)
                        .replace('\\', '/');
                File dest = new File(destRoot, rel);
                File parent = dest.getParentFile();
                if (parent != null && !parent.exists()) parent.mkdirs();
                copyFile(f, dest);
                count++;
            }
        }
        return count;
    }

    private void collectClassFiles(File dir, List<File> out) {
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (f.isDirectory()) {
                collectClassFiles(f, out);
            } else if (f.getName().endsWith(".class")) {
                out.add(f);
            }
        }
    }

    private void copyFile(File src, File dest) throws IOException {
        FileInputStream in = new FileInputStream(src);
        FileOutputStream out = new FileOutputStream(dest);
        try {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
            }
        } finally {
            try { out.close(); } catch (IOException ignored) {}
            try { in.close(); } catch (IOException ignored) {}
        }
    }

    private byte[] readFile(File f) throws IOException {
        FileInputStream in = new FileInputStream(f);
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream((int) f.length());
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) bos.write(buf, 0, n);
            return bos.toByteArray();
        } finally {
            try { in.close(); } catch (IOException ignored) {}
        }
    }

    private void writeFile(File f, byte[] data) throws IOException {
        FileOutputStream out = new FileOutputStream(f);
        try {
            out.write(data);
        } finally {
            try { out.close(); } catch (IOException ignored) {}
        }
    }

    private void deleteRecursive(File f) {
        if (f == null || !f.exists()) return;
        File[] c = f.listFiles();
        if (c != null) {
            for (File x : c) deleteRecursive(x);
        }
        f.delete();
    }
}