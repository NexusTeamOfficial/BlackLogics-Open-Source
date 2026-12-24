package com.nexusteam.blacklogics.compiler;

import com.nexusteam.blacklogics.builder.model.Library;
import com.nexusteam.blacklogics.builder.model.Project;
import com.nexusteam.blacklogics.utils.FileUtil;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;

/**
 * Incremental build ka shared helper.
 *
 * Build Settings me "Incremental Build" ON ho to har step (resources, java, proguard,
 * dex, apk packaging) apne inputs ka signature cache karta hai. Agla build pe agar
 * inputs wahi hain aur output maujood hai, to wo step dobara nahi chalta.
 *
 * Signature = har input file ka path + size + MD5. Isliye file ka sirf mtime badalne se
 * (ProjectBuilder har build pe resources/java dobara likhta hai) cache galat nahi hota.
 *
 * OFF ho to kuch bhi cache nahi hota - purana full build behaviour.
 */
public final class IncrementalBuild {

    private static final String TAG = "Incremental";
    /**
     * Cache ka version. Cache format ya uske inputs badalne par ye badhao -
     * purana (galat) cache apne aap ignore ho jayega aur ek full build hoga.
     */
    private static final String CACHE_VERSION = "v4";

    private static final String CACHE_DIR = "build_cache/incremental/" + CACHE_VERSION;

    private IncrementalBuild() {
    }

    /** Build settings ka toggle. Koi bhi gadbad -> false (safe: full build). */
    public static boolean isEnabled(Project project) {
        if (project == null) {
            return false;
        }
        try {
            String scId = project.getId();
            if (scId == null || scId.trim().isEmpty()) {
                return false;
            }
            com.nexusteam.blacklogics.model.BuildSettings settings =
                    new com.nexusteam.blacklogics.model.BuildSettings(scId);
            boolean enabled = settings.loadConfig().isIncrementalBuildActive();
            if (project.getLogger() != null) {
                project.getLogger().d(TAG, "Incremental build (" + scId + ") = " + enabled);
            }
            return enabled;
        } catch (Throwable t) {
            if (project.getLogger() != null) {
                project.getLogger().w(TAG, "Incremental setting read fail, full build: " + t.getMessage());
            }
            return false;
        }
    }

    public static File cacheRoot(Project project) {
        return new File(project.getOutputFile(), CACHE_DIR);
    }

    /**
     * Step ka signature match karta hai?
     *
     * @param key       step ka naam (java, dex, proguard, apk)
     * @param signature abhi ke inputs ka signature
     * @param outputs   jo files is step se banti hain - sab maujood honi chahiye
     */
    public static boolean isUpToDate(Project project, String key, String signature, File... outputs) {
        if (signature == null) {
            return false;
        }
        if (!allOutputsPresent(outputs)) {
            return false;
        }
        File file = signatureFile(project, key);
        if (!file.isFile()) {
            return false;
        }
        try {
            return signature.equals(FileUtil.readFile(file.getPath()).trim());
        } catch (Throwable t) {
            return false;
        }
    }

    public static void markUpToDate(Project project, String key, String signature) {
        if (signature == null) {
            return;
        }
        try {
            File file = signatureFile(project, key);
            FileUtil.makeDir(file.getParentFile().getPath());
            FileUtil.writeFile(file.getPath(), signature);
        } catch (Throwable t) {
            if (project.getLogger() != null) {
                project.getLogger().w(TAG, "Signature save fail (" + key + "): " + t.getMessage());
            }
        }
    }

    public static void invalidate(Project project, String key) {
        try {
            File file = signatureFile(project, key);
            if (file.isFile()) {
                file.delete();
            }
        } catch (Throwable ignored) {
        }
    }

    private static File signatureFile(Project project, String key) {
        return new File(cacheRoot(project), key + ".sig");
    }

    private static boolean allOutputsPresent(File[] outputs) {
        if (outputs == null || outputs.length == 0) {
            return true;
        }
        for (File output : outputs) {
            if (output == null) {
                return false;
            }
            if (output.isDirectory()) {
                File[] children = output.listFiles();
                if (children == null || children.length == 0) {
                    return false;
                }
            } else if (!output.isFile() || output.length() == 0) {
                return false;
            }
        }
        return true;
    }

    // ------------------------------------------------------------------
    //  Signatures
    // ------------------------------------------------------------------

    /** Ek file ka "path:size:md5" line. */
    public static String describe(File file) {
        if (file == null) {
            return "null";
        }
        return file.getAbsolutePath() + ":" + file.length() + ":" + md5(file);
    }

    /** Kuch bhi extra jo inputs ka hissa ho (settings strings etc). */
    public static String describe(String value) {
        return value == null ? "null" : value;
    }

    /** In sab files/dirs ka mila-jula signature. */
    public static String signatureOf(List<File> roots, String... extras) {
        StringBuilder sb = new StringBuilder();
        if (extras != null) {
            for (String extra : extras) {
                sb.append(describe(extra)).append('\n');
            }
        }
        if (roots != null) {
            List<File> files = new ArrayList<File>();
            for (File root : roots) {
                collect(root, files);
            }
            java.util.Collections.sort(files, new java.util.Comparator<File>() {
                @Override
                public int compare(File a, File b) {
                    return a.getAbsolutePath().compareTo(b.getAbsolutePath());
                }
            });
            for (File file : files) {
                sb.append(describe(file)).append('\n');
            }
        }
        return md5OfString(sb.toString());
    }

    public static String signatureOf(File root, String... extras) {
        List<File> roots = new ArrayList<File>();
        if (root != null) {
            roots.add(root);
        }
        return signatureOf(roots, extras);
    }

    /**
     * Bade inputs ke liye (android.jar, class dirs): MD5 ki jagah size + mtime.
     * Content badla to mtime badalta hai, isliye ye kaafi safe hai aur bahut fast.
     */
    public static String describeCheap(File file) {
        if (file == null) {
            return "null";
        }
        return file.getAbsolutePath() + ":" + file.length() + ":" + file.lastModified();
    }

    public static String signatureCheap(File root, String... extras) {
        StringBuilder sb = new StringBuilder();
        if (extras != null) {
            for (String extra : extras) {
                sb.append(describe(extra)).append('\n');
            }
        }
        List<File> files = new ArrayList<File>();
        collect(root, files);
        java.util.Collections.sort(files, new java.util.Comparator<File>() {
            @Override
            public int compare(File a, File b) {
                return a.getAbsolutePath().compareTo(b.getAbsolutePath());
            }
        });
        for (File file : files) {
            sb.append(describeCheap(file)).append('\n');
        }
        return md5OfString(sb.toString());
    }

    // ------------------------------------------------------------------
    //  Source set tracking
    //
    //  ECJ har run me saare sources compile karta hai, isliye sirf content badalne
    //  se koi stale class nahi bachti. Lekin koi source file DELETE hui ho to uska
    //  purana .class bin/classes me pada reh jaata hai aur galti se dex ho jaata hai.
    //  Isliye source list badalne par classes dir saaf karni padti hai.
    // ------------------------------------------------------------------

    public static boolean pathSetChanged(Project project, String key, List<File> files) {
        String stored = readText(signatureFile(project, key + ".paths"));
        return stored == null || !stored.equals(pathSetOf(files));
    }

    public static void recordPathSet(Project project, String key, List<File> files) {
        try {
            File file = signatureFile(project, key + ".paths");
            FileUtil.makeDir(file.getParentFile().getPath());
            FileUtil.writeFile(file.getPath(), pathSetOf(files));
        } catch (Throwable ignored) {
        }
    }

    private static String pathSetOf(List<File> files) {
        if (files == null) {
            return "";
        }
        List<String> paths = new ArrayList<String>();
        for (File file : files) {
            if (file != null) {
                paths.add(file.getAbsolutePath());
            }
        }
        java.util.Collections.sort(paths);
        StringBuilder sb = new StringBuilder();
        for (String path : paths) {
            sb.append(path).append('\n');
        }
        return md5OfString(sb.toString());
    }

    private static String readText(File file) {
        try {
            if (file != null && file.isFile()) {
                return FileUtil.readFile(file.getPath()).trim();
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** Purana incremental cache hata do (jab setting OFF ho). */
    public static void clearAll(Project project) {
        try {
            File root = cacheRoot(project);
            deleteRecursive(root);
        } catch (Throwable ignored) {
        }
    }

    public static void deleteRecursive(File file) {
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

    /** Project ki saari libraries ka signature (jar path + size + mtime). */
    public static String librariesSignature(Project project) {
        StringBuilder sb = new StringBuilder();
        List<Library> libraries = project != null ? project.getLibraries() : null;
        if (libraries != null) {
            for (Library library : libraries) {
                if (library == null) {
                    continue;
                }
                File jar = null;
                try {
                    jar = library.getClassJarFile();
                } catch (Throwable ignored) {
                }
                sb.append(library.getName()).append('|')
                  .append(jar != null ? jar.getAbsolutePath() : "null").append('|')
                  .append(jar != null ? jar.length() : 0).append('|')
                  .append(jar != null ? jar.lastModified() : 0).append('\n');
            }
        }
        return md5OfString(sb.toString());
    }

    private static void collect(File root, List<File> out) {
        if (root == null || !root.exists()) {
            return;
        }
        if (root.isFile()) {
            out.add(root);
            return;
        }
        File[] children = root.listFiles();
        if (children == null) {
            return;
        }
        for (File child : children) {
            if (child.isDirectory()) {
                collect(child, out);
            } else if (child.isFile()) {
                out.add(child);
            }
        }
    }

    public static String md5(File file) {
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

    public static String md5OfString(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("MD5");
            return toHex(digest.digest(value.getBytes("UTF-8")));
        } catch (Exception e) {
            return String.valueOf(value.hashCode());
        }
    }

    private static String toHex(byte[] bytes) {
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
}
