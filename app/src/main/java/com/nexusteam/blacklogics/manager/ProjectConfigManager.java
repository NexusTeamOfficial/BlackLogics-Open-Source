package com.nexusteam.blacklogics.manager;

import android.content.Context;

import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Base64;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Stores the identity of a project (id, name, package, sdk, version).
 *
 * AndroidX state is intentionally NOT stored here — see ProjectCompatResolver.
 */
public class ProjectConfigManager {

    private Map<String, Object> projectData = new HashMap<String, Object>();

    public ProjectConfigManager() {
        setDefaultData();
    }

    private void setDefaultData() {
        projectData.put("package_name", "com.myapp.project");
        projectData.put("project_name", "MyApp");
        projectData.put("sc_name", "main");
        projectData.put("project_id", "app_001");
        projectData.put("min_sdk", 21);
        projectData.put("target_sdk", 34);
        projectData.put("version_code", 1);
        projectData.put("version_name", "1.0");
    }

    public ProjectConfigManager setPackageName(String packageName) {
        projectData.put("package_name", packageName);
        return this;
    }

    public ProjectConfigManager setProjectName(String projectName) {
        projectData.put("project_name", projectName);
        return this;
    }

    public ProjectConfigManager setScName(String scName) {
        projectData.put("sc_name", scName);
        return this;
    }

    public ProjectConfigManager setProjectId(String projectId) {
        projectData.put("project_id", projectId);
        return this;
    }

    public ProjectConfigManager setMinSdk(int minSdk) {
        projectData.put("min_sdk", minSdk);
        return this;
    }

    public ProjectConfigManager setTargetSdk(int targetSdk) {
        projectData.put("target_sdk", targetSdk);
        return this;
    }

    public ProjectConfigManager setVersionCode(int versionCode) {
        projectData.put("version_code", versionCode);
        return this;
    }

    public ProjectConfigManager setVersionName(String versionName) {
        projectData.put("version_name", versionName);
        return this;
    }

    // ------------------------------------------------------------------
    // Save / load
    // ------------------------------------------------------------------

    public void save(Context context) {
        try {
            String scId = (String) projectData.get("project_id");
            if (scId == null || scId.trim().isEmpty()) {
                // nothing to write to — avoid creating .blacklogics/data/app_001
                return;
            }

            File dir = new File("/storage/emulated/0/.blacklogics/data/" + scId);
            if (!dir.exists()) dir.mkdirs();

            File file = new File(dir, "project_data");

            JSONObject json = new JSONObject();
            if (file.exists()) {
                try {
                    String existing = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
                    if (existing != null && !existing.trim().isEmpty()) {
                        json = new JSONObject(existing);
                    }
                } catch (Exception ignored) {
                }
            }

            String encodedData = Base64.getEncoder().encodeToString(
                    new JSONObject(projectData).toString().getBytes(StandardCharsets.UTF_8));
            json.put("project_data", encodedData);

            try (FileOutputStream fos = new FileOutputStream(file)) {
                fos.write(json.toString().getBytes(StandardCharsets.UTF_8));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void load(Context context, String projectId) {
        if (projectId == null || projectId.trim().isEmpty()) return;
        try {
            File dir = new File("/storage/emulated/0/.blacklogics/data/" + projectId);
            File file = new File(dir, "project_data");
            if (!file.exists()) return;

            JSONObject json = new JSONObject(
                    new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));

            if (json.has("project_data")) {
                String decoded = new String(
                        Base64.getDecoder().decode(json.getString("project_data")),
                        StandardCharsets.UTF_8);
                JSONObject dataJson = new JSONObject(decoded);

                projectData.clear();
                Iterator<String> keys = dataJson.keys();
                while (keys.hasNext()) {
                    String key = keys.next();
                    projectData.put(key, dataJson.get(key));
                }
            } else if (json.has("manifest_data")) {
                // Fallback: at least recover the package from the manifest blob
                try {
                    String decoded = new String(
                            Base64.getDecoder().decode(json.getString("manifest_data")),
                            StandardCharsets.UTF_8);
                    JSONObject root = new JSONObject(decoded);
                    if (root.has("manifest")) {
                        JSONObject manifest = root.getJSONObject("manifest");
                        if (manifest.has("package")) {
                            projectData.put("package_name", manifest.getString("package"));
                        }
                    }
                } catch (Exception ignored) {
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ------------------------------------------------------------------
    // Getters
    // ------------------------------------------------------------------

    public String getPackageName() {
        return (String) projectData.get("package_name");
    }

    public String getProjectName() {
        return (String) projectData.get("project_name");
    }

    public String getScName() {
        return (String) projectData.get("sc_name");
    }

    public String getProjectId() {
        return (String) projectData.get("project_id");
    }

    public int getMinSdk() {
        Object v = projectData.get("min_sdk");
        return v instanceof Number ? ((Number) v).intValue() : 21;
    }

    public int getTargetSdk() {
        Object v = projectData.get("target_sdk");
        return v instanceof Number ? ((Number) v).intValue() : 34;
    }

    public int getVersionCode() {
        Object v = projectData.get("version_code");
        return v instanceof Number ? ((Number) v).intValue() : 1;
    }

    public String getVersionName() {
        return (String) projectData.get("version_name");
    }
}