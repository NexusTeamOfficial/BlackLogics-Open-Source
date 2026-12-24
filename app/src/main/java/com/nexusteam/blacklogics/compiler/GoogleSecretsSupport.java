package com.nexusteam.blacklogics.compiler;

import com.nexusteam.blacklogics.builder.model.Library;
import com.nexusteam.blacklogics.builder.model.Project;
import com.nexusteam.blacklogics.utils.FileUtil;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Legacy fg.java ka "secrets.xml" step (Firebase / AdMob / Maps).
 *
 * Writes:  {ext}/.blacklogics/mysc/{scId}/app/src/main/res/values/secrets.xml
 *
 *   <integer google_play_services_version>   (Firebase / AdMob / Maps me se koi bhi ON)
 *   firebase_database_url, project_id, google_app_id,
 *   google_api_key, google_storage_bucket     (Firebase ON)
 *   google_maps_key                           (Maps ON)
 *
 * Duplicate-safe: agar koi key res/values ki kisi dusri xml
 * (jaise firebase_config.xml) me pehle se defined hai to usse skip karta hai.
 *
 * Call from CompilerAsyncTask.generateProjectSource() AFTER buildProject()
 * and after the Firebase/AdMob/GoogleMap BuildSupport calls:
 *
 *   GoogleSecretsSupport.writeIfNeeded(project, sc_id);
 */
public final class GoogleSecretsSupport {

    private static final String TAG = "GoogleSecrets";
    private static final String FILE_NAME = "secrets.xml";

    /** Legacy value (fg.java). Agar libs ke AAR me ye integer already hai aur
     *  "duplicate value" error aaye to isko false kar do. */
    private static final boolean WRITE_PLAY_SERVICES_VERSION = true;
    /**
     * Fallback jab library folder se version padha na ja sake.
     * 18.9.0 -> 18 * 1000000 + 9 * 100000 + 0 * 1000 = 18900000.
     * Ye value play-services-basement ke version se match karni chahiye.
     */
    private static final int DEFAULT_PLAY_SERVICES_VERSION = 18900000;

    private GoogleSecretsSupport() {}

    public static void writeIfNeeded(Project project, String scId) {
        if (scId == null || scId.trim().isEmpty()) return;
        scId = scId.trim();

        File valuesDir = new File(FileUtil.getExternalStorageDir()
                + "/.blacklogics/mysc/" + scId + "/app/src/main/res/values");
        File out = new File(valuesDir, FILE_NAME);

        try {
            com.nexusteam.internal.lz lz = com.nexusteam.internal.ma.d(scId);
            if (lz == null) return;

            com.nexusteam.internal.beans.ProjectLibraryBean fb = lz.c();
            com.nexusteam.internal.beans.ProjectLibraryBean ad = lz.e();
            com.nexusteam.internal.beans.ProjectLibraryBean mp = lz.f();

            boolean fbOn = isOn(fb);
            boolean adOn = isOn(ad);
            boolean mpOn = isOn(mp);

            // Koi Google library ON nahi → purani generated secrets.xml hata do
            if (!fbOn && !adOn && !mpOn) {
                if (out.exists()) out.delete();
                return;
            }

            Map<String, String> strings = new LinkedHashMap<String, String>();

            if (fbOn) {
                strings.put("firebase_database_url", "https://" + nz(fb.data) + ".firebaseio.com");
                strings.put("project_id", nz(fb.data));
                strings.put("google_app_id", nz(fb.reserved1));
                if (!nz(fb.reserved2).isEmpty()) strings.put("google_api_key", fb.reserved2);
                // FirebaseConfigGenerator jaisa fallback: bucket khaali ho to <project>.appspot.com
                String bucket = nz(fb.reserved3);
                if (bucket.isEmpty() && !nz(fb.data).isEmpty()) bucket = nz(fb.data) + ".appspot.com";
                if (!bucket.isEmpty()) strings.put("google_storage_bucket", bucket);
            }
            if (mpOn) {
                strings.put("google_maps_key", nz(mp.data));
            }

            StringBuilder xml = new StringBuilder();
            xml.append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n");
            xml.append("<resources>\n");

            if (WRITE_PLAY_SERVICES_VERSION && !definedElsewhere(valuesDir, "google_play_services_version")) {
                int playServicesVersion = playServicesVersion(project);
                log(project, "google_play_services_version = " + playServicesVersion);
                xml.append("    <integer name=\"google_play_services_version\">")
                   .append(playServicesVersion).append("</integer>\n");
            }
            for (Map.Entry<String, String> e : strings.entrySet()) {
                if (definedElsewhere(valuesDir, e.getKey())) {
                    log(project, "skip (already defined): " + e.getKey());
                    continue;
                }
                xml.append("    <string name=\"").append(e.getKey()).append("\">")
                   .append(esc(e.getValue())).append("</string>\n");
            }
            xml.append("</resources>\n");

            if (!valuesDir.exists()) valuesDir.mkdirs();
            FileOutputStream fos = new FileOutputStream(out);
            try { fos.write(xml.toString().getBytes(StandardCharsets.UTF_8)); }
            finally { fos.close(); }

            log(project, "secrets.xml written: " + out.getAbsolutePath());
        } catch (Throwable t) {
            try {
                if (project != null && project.getLogger() != null)
                    project.getLogger().e(TAG, "secrets.xml failed: " + t.getMessage());
            } catch (Throwable ignored) {}
            t.printStackTrace();
        }
    }

    private static boolean isOn(com.nexusteam.internal.beans.ProjectLibraryBean b) {
        return b != null
                && com.nexusteam.internal.beans.ProjectLibraryBean.LIB_USE_Y.equals(b.useYn);
    }

    /**
     * play-services-basement ke version se google_play_services_version nikalta hai.
     * Library folder me jo play-services-basement.properties hoti hai, wahi padhi jaati hai,
     * taaki value aur actual library version kabhi mismatch na ho.
     */
    private static int playServicesVersion(Project project) {
        try {
            if (project != null && project.getLibraries() != null) {
                for (Library lib : project.getLibraries()) {
                    if (lib == null || lib.getPath() == null) {
                        continue;
                    }
                    File props = new File(lib.getPath(), "play-services-basement.properties");
                    if (!props.exists()) {
                        continue;
                    }
                    String text = new String(Files.readAllBytes(props.toPath()), StandardCharsets.UTF_8);
                    String version = null;
                    String[] lines = text.split("\\r?\\n");
                    for (int i = 0; i < lines.length; i++) {
                        String line = lines[i].trim();
                        if (line.startsWith("version=")) {
                            version = line.substring("version=".length()).trim();
                            break;
                        }
                    }
                    int code = encodePlayServicesVersion(version);
                    if (code > 0) {
                        return code;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return DEFAULT_PLAY_SERVICES_VERSION;
    }

    /** 18.9.0 -> 18900000 (wahi encoding jo Google google_play_services_version ke liye use karta hai). */
    private static int encodePlayServicesVersion(String version) {
        if (version == null || version.trim().isEmpty()) {
            return -1;
        }
        try {
            String[] parts = version.trim().split("\\.");
            if (parts.length < 2) {
                return -1;
            }
            int major = Integer.parseInt(parts[0].trim());
            int minor = Integer.parseInt(parts[1].trim());
            int patch = parts.length > 2 ? Integer.parseInt(parts[2].trim()) : 0;
            return major * 1000000 + minor * 100000 + patch * 1000;
        } catch (Throwable t) {
            return -1;
        }
    }

    /** res/values ki baaki xml files me name="key" already hai? */
    private static boolean definedElsewhere(File valuesDir, String key) {
        try {
            File[] files = valuesDir.listFiles();
            if (files == null) return false;
            String needle = "name=\"" + key + "\"";
            for (File f : files) {
                if (f == null || !f.isFile()) continue;
                String n = f.getName();
                if (!n.endsWith(".xml") || n.equals(FILE_NAME)) continue;
                String s = new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
                if (s.contains(needle)) return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static String nz(String s) { return s == null ? "" : s.trim(); }

    private static String esc(String v) {
        if (v == null) return "";
        return v.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("'", "\\'")
                .replace("\"", "\\\"");
    }

    private static void log(Project p, String m) {
        try { if (p != null && p.getLogger() != null) p.getLogger().d(TAG, m); }
        catch (Throwable ignored) {}
    }
}
