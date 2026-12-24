package com.nexusteam.blacklogics.manager;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

/**
 * Local library folders ko Maven coordinate me badalta hai, taaki export ke waqt
 * build.gradle me {@code implementation 'group:artifact:version'} add ho sake -
 * libs folder copy karne ki zaroorat na pade.
 *
 * Library ka folder LibraryDownloader banata hai aur uska naam
 * {@code <artifactId>_V_<version>} hota hai (MavenCoord.getFolderName()).
 * Group id folder me nahi hota, isliye:
 *
 *   1) agar folder me {@code maven.txt} / {@code dependency.txt} ho to wahi use hota hai
 *   2) warna folder ke {@code config} file ka package dekhte hain (LibraryDownloader
 *      usme package name likhta hai) - androidx.* aur material isse seedha ban jaate hain
 *   3) warna common artifacts ki table
 *
 * Jo library resolve na ho, uske liye null milta hai - caller usko chhod deta hai
 * (aur log me naam likh deta hai).
 */
public final class LibraryDependencyResolver {

    private LibraryDependencyResolver() {
    }

    /**
     * Dono libs folders scan karke saari gradle dependency lines deta hai.
     * Line format: {@code implementation 'group:artifact:version'}
     */
    public static List<String> resolve(File projectLibs, File localLibs) {
        List<String> out = new ArrayList<String>();
        scan(projectLibs, out);
        scan(localLibs, out);
        return out;
    }

    /** Ek folder scan karta hai. */
    public static void scan(File libsRoot, List<String> out) {
        if (libsRoot == null || !libsRoot.isDirectory() || out == null) {
            return;
        }
        File[] children = libsRoot.listFiles();
        if (children == null) {
            return;
        }
        for (File child : children) {
            if (child == null) {
                continue;
            }
            if (child.isFile()) {
                // flat jar/aar: naam se version nikalna possible nahi, chhod do
                continue;
            }
            String dependency = resolveSingle(child);
            if (dependency != null && !out.contains(dependency)) {
                out.add(dependency);
            }
        }
    }

    /**
     * Ek library folder ka dependency line, ya null agar coordinate pata na chale.
     */
    public static String resolveSingle(File libDir) {
        if (libDir == null || !libDir.isDirectory()) {
            return null;
        }

        // 1) folder me saaf-saaf likha coordinate
        String explicit = firstLine(new File(libDir, "maven.txt"));
        if (explicit == null) {
            explicit = firstLine(new File(libDir, "dependency.txt"));
        }
        if (explicit != null) {
            String normalized = normalize(explicit);
            if (normalized != null) {
                return normalized;
            }
        }

        // 2) folder ka naam: <artifact>_V_<version>
        String folderName = libDir.getName();
        String artifact = folderName;
        String version = null;

        int marker = folderName.lastIndexOf("_V_");
        if (marker > 0 && marker + 3 < folderName.length()) {
            artifact = folderName.substring(0, marker);
            version = folderName.substring(marker + 3);
        }

        if (version == null || version.trim().isEmpty()) {
            // version ke bina gradle dependency nahi ban sakti
            return null;
        }
        version = version.trim();
        artifact = artifact.trim();
        if (artifact.isEmpty()) {
            return null;
        }

        String group = guessGroup(artifact, firstLine(new File(libDir, "config")));
        if (group == null) {
            return null;
        }
        return "implementation '" + group + ":" + artifact + ":" + version + "'";
    }

    /**
     * Group id ka andaaza: pehle package (androidx/material), phir known table.
     */
    public static String guessGroup(String artifact, String packageName) {
        String lower = artifact != null ? artifact.toLowerCase() : "";

        if (packageName != null) {
            String pkg = packageName.trim();
            if (pkg.startsWith("androidx.")) {
                // androidx modules me group == package (androidx.appcompat:appcompat)
                return pkg;
            }
            if ("com.google.android.material".equals(pkg)) {
                return "com.google.android.material";
            }
            if (pkg.startsWith("com.google.firebase")) {
                return "com.google.firebase";
            }
            if (pkg.startsWith("com.google.android.gms")) {
                return "com.google.android.gms";
            }
        }

        // Known artifacts jinme package ka bharosa nahi hota
        if (lower.startsWith("play-services")) {
            return "com.google.android.gms";
        }
        if (lower.startsWith("firebase-")) {
            return "com.google.firebase";
        }
        if (lower.equals("material") || lower.startsWith("material-")) {
            return "com.google.android.material";
        }
        if (lower.equals("gson")) {
            return "com.google.code.gson";
        }
        if (lower.startsWith("okhttp")) {
            return "com.squareup.okhttp3";
        }
        if (lower.startsWith("retrofit")) {
            return "com.squareup.retrofit2";
        }
        if (lower.startsWith("glide")) {
            return "com.github.bumptech.glide";
        }
        if (lower.equals("eventbus")) {
            return "org.greenrobot";
        }
        if (lower.equals("jsoup")) {
            return "org.jsoup";
        }
        if (lower.equals("commons-io")) {
            return "commons-io";
        }

        // androidx ke common modules: group == androidx.<artifact>
        if (lower.startsWith("androidx")) {
            return "androidx." + lower.replace("androidx", "").replaceFirst("^[._-]+", "");
        }
        if (ANDROIDX_ARTIFACTS.contains(lower)) {
            return "androidx." + lower;
        }
        return null;
    }

    /** androidx ke modules jinke folder naam se group seedha ban jaata hai. */
    private static final List<String> ANDROIDX_ARTIFACTS = new ArrayList<String>();

    static {
        String[] names = {
                "appcompat", "appcompat-resources", "core", "core-ktx", "activity", "fragment",
                "recyclerview", "cardview", "constraintlayout", "coordinatorlayout", "drawerlayout",
                "viewpager", "viewpager2", "swiperefreshlayout", "slidingpanelayout", "customview",
                "palette", "percentlayout", "transition", "vectordrawable", "vectordrawable-animated",
                "dynamicanimation", "interpolator", "loader", "localbroadcastmanager", "print",
                "documentfile", "collection", "concurrent", "asynclayoutinflater", "cursoradapter",
                "exifinterface", "savedstate", "lifecycle-runtime", "lifecycle-common",
                "lifecycle-viewmodel", "lifecycle-livedata", "room-runtime", "room-common",
                "paging-runtime", "paging-common", "navigation-runtime", "navigation-fragment",
                "navigation-ui", "work-runtime", "biometric", "camera-core", "camera2", "media",
                "media3-exoplayer", "preference", "webkit", "multidex", "annotation", "sqlite",
                "security-crypto", "emoji2", "tracing", "startup-runtime", "gridlayout"
        };
        for (String name : names) {
            ANDROIDX_ARTIFACTS.add(name);
        }
    }

    /** "implementation 'g:a:v'" ya "g:a:v" ko "implementation 'g:a:v'" banata hai. */
    private static String normalize(String raw) {
        if (raw == null) {
            return null;
        }
        String value = raw.trim();
        if (value.isEmpty()) {
            return null;
        }

        int start = value.indexOf('\'');
        int end = value.lastIndexOf('\'');
        if (start >= 0 && end > start) {
            value = value.substring(start + 1, end).trim();
        } else {
            int dq1 = value.indexOf('"');
            int dq2 = value.lastIndexOf('"');
            if (dq1 >= 0 && dq2 > dq1) {
                value = value.substring(dq1 + 1, dq2).trim();
            }
        }

        // "implementation g:a:v" jaisa likha ho to prefix hata do
        int space = value.lastIndexOf(' ');
        if (space >= 0) {
            value = value.substring(space + 1).trim();
        }

        String[] parts = value.split(":");
        if (parts.length < 3) {
            return null;
        }
        for (String part : parts) {
            if (part.trim().isEmpty()) {
                return null;
            }
        }
        return "implementation '" + value + "'";
    }

    private static String firstLine(File file) {
        if (file == null || !file.isFile()) {
            return null;
        }
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader(file));
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty()) {
                    return trimmed;
                }
            }
        } catch (Exception ignored) {
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (Exception ignored) {
                }
            }
        }
        return null;
    }
}
