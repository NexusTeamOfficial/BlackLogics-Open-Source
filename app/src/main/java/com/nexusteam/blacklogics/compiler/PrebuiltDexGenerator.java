package com.nexusteam.blacklogics.compiler;

import com.nexusteam.blacklogics.builder.ApplicationLoader;
import com.nexusteam.blacklogics.builder.model.Library;
import com.nexusteam.blacklogics.builder.model.Project;
import com.nexusteam.blacklogics.builder.util.Decompress;
import com.android.tools.r8.D8;
import com.android.tools.r8.D8Command;
import com.android.tools.r8.CompilationMode;
import com.android.tools.r8.OutputMode;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * One-time (or when libs update) generator:
 *   assets/firebase.zip / admob.zip  folders
 *        →  each classes.jar D8 →  <libname>.dex
 *        →  write .dex_version
 *        →  optional zip to external storage for assets/
 *
 * Call from a debug button / settings once, NOT every build.
 *
 *   PrebuiltDexGenerator.generate("firebase", minSdk);
 *   PrebuiltDexGenerator.generate("admob", minSdk);
 *
 * Output folder:
 *   filesDir/temp/firebase_dex_out/   or admob_dex_out/
 * Copy that zip into assets as firebase-dex.zip / admob-dex.zip
 */
public final class PrebuiltDexGenerator {

    private PrebuiltDexGenerator() {}

    /**
     * @param kind "firebase" or "admob"
     * @param minSdk usually 21+
     * @return folder containing flat *.dex + .dex_version
     */
    public static File generate(String kind, int minSdk) throws Exception {
        if (kind == null) throw new IllegalArgumentException("kind null");
        kind = kind.trim().toLowerCase();

        String assetZip = kind + ".zip";          // firebase.zip / admob.zip
        String extractDir = ApplicationLoader.applicationContext.getFilesDir()
                .getAbsolutePath() + "/temp/" + kind + "_src";
        String outDirPath = ApplicationLoader.applicationContext.getFilesDir()
                .getAbsolutePath() + "/temp/" + kind + "_dex_out";

        File srcRoot = new File(extractDir);
        deleteRecursive(srcRoot);
        srcRoot.mkdirs();

        Decompress.unzipFromAssets(
                ApplicationLoader.applicationContext, assetZip, extractDir);

        File outDir = new File(outDirPath);
        deleteRecursive(outDir);
        outDir.mkdirs();

        File androidJar = new File(
                ApplicationLoader.applicationContext.getFilesDir(), "temp/android.jar");
        if (!androidJar.exists() || androidJar.length() < 1024 * 1024) {
            Decompress.unzipFromAssets(
                    ApplicationLoader.applicationContext,
                    "android.jar.zip",
                    androidJar.getParentFile().getAbsolutePath());
        }

        File[] kids = srcRoot.listFiles();
        if (kids == null) throw new Exception("No libs in " + extractDir);

        int ok = 0;
        for (File libFolder : kids) {
            if (!libFolder.isDirectory()) continue;
            File jar = new File(libFolder, "classes.jar");
            if (!jar.exists() || jar.length() < 50) continue;

            File tmp = new File(outDir, "_tmp_" + libFolder.getName());
            deleteRecursive(tmp);
            tmp.mkdirs();

            D8Command cmd = D8Command.builder()
                    .setMode(CompilationMode.RELEASE)
                    .setMinApiLevel(Math.max(21, minSdk))
                    .setOutput(tmp.toPath(), OutputMode.DexIndexed)
                    .addLibraryFiles(androidJar.toPath())
                    .addProgramFiles(jar.toPath())
                    .build();
            D8.run(cmd);

            // Prefer single classes.dex → rename to <libname>.dex (flat Sketchware style)
            File classesDex = new File(tmp, "classes.dex");
            File target = new File(outDir, libFolder.getName() + ".dex");
            if (classesDex.exists()) {
                if (target.exists()) target.delete();
                classesDex.renameTo(target);
                ok++;
            } else {
                // multi-dex rare for single jar – merge first only
                File[] dx = tmp.listFiles();
                if (dx != null) {
                    for (File f : dx) {
                        if (f.getName().endsWith(".dex")) {
                            File t = new File(outDir, libFolder.getName() + ".dex");
                            if (!t.exists()) {
                                f.renameTo(t);
                                ok++;
                            }
                            break;
                        }
                    }
                }
            }
            deleteRecursive(tmp);
        }

        // version marker
        File ver = new File(outDir, ".dex_version");
        FileOutputStream fos = new FileOutputStream(ver);
        try {
            String v = kind + "-1-" + System.currentTimeMillis();
            fos.write(v.getBytes("UTF-8"));
        } finally {
            fos.close();
        }

        // also write zip next to out for easy copy to assets
        File zipOut = new File(outDir.getParentFile(), kind + "-dex.zip");
        zipFolderFlat(outDir, zipOut);

        return outDir;
    }

    private static void zipFolderFlat(File dir, File zipFile) throws Exception {
        ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipFile));
        try {
            File[] files = dir.listFiles();
            if (files == null) return;
            byte[] buf = new byte[8192];
            for (File f : files) {
                if (!f.isFile()) continue;
                zos.putNextEntry(new ZipEntry(f.getName()));
                FileInputStream in = new FileInputStream(f);
                try {
                    int n;
                    while ((n = in.read(buf)) > 0) zos.write(buf, 0, n);
                } finally {
                    in.close();
                }
                zos.closeEntry();
            }
        } finally {
            zos.close();
        }
    }

    private static void deleteRecursive(File f) {
        if (f == null || !f.exists()) return;
        File[] c = f.listFiles();
        if (c != null) {
            for (File x : c) deleteRecursive(x);
        }
        f.delete();
    }
}
