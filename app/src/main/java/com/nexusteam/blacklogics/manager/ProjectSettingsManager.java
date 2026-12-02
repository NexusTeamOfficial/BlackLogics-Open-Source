package com.nexusteam.blacklogics.manager;

import android.content.Context;
import android.os.Environment;
import org.json.JSONObject;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Base64;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class ProjectSettingsManager {
    
    private Map<String, Object> settingsData = new HashMap<>();
    private String projectId;
    
    public ProjectSettingsManager(String projectId) {
        this.projectId = projectId;
        setDefaultSettings();
    }
    
    private void setDefaultSettings() {
        settingsData.put("resource_encrypt", false);
        settingsData.put("obfuscate_code", false);
        settingsData.put("enable_logging", false);
        settingsData.put("compress_resources", false);
        settingsData.put("backup_enabled", false);
        settingsData.put("auto_save", false);
        settingsData.put("target_sdk", 34);
        settingsData.put("min_sdk", 21);
        settingsData.put("application_class", ".BlackApplication");
        settingsData.put("view_binding", false);
        settingsData.put("remove_deprecated", false);
        settingsData.put("material_components", true);
    }
    
    public ProjectSettingsManager setResourceEncrypt(boolean enable) {
        settingsData.put("resource_encrypt", enable);
        return this;
    }
    
    public ProjectSettingsManager setObfuscateCode(boolean enable) {
        settingsData.put("obfuscate_code", enable);
        return this;
    }
    
    public ProjectSettingsManager setEnableLogging(boolean enable) {
        settingsData.put("enable_logging", enable);
        return this;
    }
    
    public ProjectSettingsManager setCompressResources(boolean enable) {
        settingsData.put("compress_resources", enable);
        return this;
    }
    
    public ProjectSettingsManager setBackupEnabled(boolean enable) {
        settingsData.put("backup_enabled", enable);
        return this;
    }
    
    public ProjectSettingsManager setAutoSave(boolean enable) {
        settingsData.put("auto_save", enable);
        return this;
    }
    

    public ProjectSettingsManager setTargetSdk(int targetSdk) {
        settingsData.put("target_sdk", targetSdk);
        return this;
    }
    
    public ProjectSettingsManager setMinSdk(int minSdk) {
        settingsData.put("min_sdk", minSdk);
        return this;
    }
    
    public ProjectSettingsManager setApplicationClassName(String name) {
        if (name != null && !name.trim().isEmpty()) {
            settingsData.put("application_class", name.trim());
        }
        return this;
    }

    public ProjectSettingsManager setViewBinding(boolean enable) {
        settingsData.put("view_binding", enable);
        return this;
    }

    public ProjectSettingsManager setRemoveDeprecated(boolean enable) {
        settingsData.put("remove_deprecated", enable);
        return this;
    }

    public ProjectSettingsManager setMaterialComponents(boolean enable) {
        settingsData.put("material_components", enable);
        return this;
    }
    
    public void save(Context context) {
        try {
            File dir = new File("/storage/emulated/0" + "/.blacklogics/data/" + projectId);
            if (!dir.exists()) dir.mkdirs();
            
            File file = new File(dir, "settings");
            
            JSONObject json = new JSONObject();
            String encodedData = Base64.getEncoder().encodeToString(
                new JSONObject(settingsData).toString().getBytes(StandardCharsets.UTF_8)
            );
            json.put("settings_data", encodedData);
            
            try (FileOutputStream fos = new FileOutputStream(file)) {
                fos.write(json.toString().getBytes(StandardCharsets.UTF_8));
            }

            // a save here must reach the stores the build really reads, otherwise the dialog
            // was a dead end: min/target sdk stayed at the old value in project_data / gradle
            // config and the MaterialComponents switch never touched the AndroidX bean.
            applyToProject(context);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Pushes min/target SDK and the MaterialComponents switch into the real project stores.
     * Only touches stores that already exist, so a save can never invent default values
     * (package name, project name) for a project that has not been created yet.
     */
    private void applyToProject(Context context) {
        if (projectId == null || projectId.trim().isEmpty()) return;

        File dataDir = new File("/storage/emulated/0/.blacklogics/data/" + projectId);

        if (new File(dataDir, "project_data").exists()) {
            try {
                ProjectConfigManager cfg = new ProjectConfigManager();
                cfg.load(context, projectId);
                cfg.setProjectId(projectId);
                cfg.setMinSdk(getMinSdk());
                cfg.setTargetSdk(getTargetSdk());
                cfg.save(context);
            } catch (Throwable t) {
                t.printStackTrace();
            }
        }

        if (new File(dataDir, "project_data").exists()) {
            try {
                GradleConfigManager gradle = new GradleConfigManager();
                gradle.load(context, projectId);
                gradle.setMinSdk(getMinSdk());
                gradle.setTargetSdk(getTargetSdk());
                gradle.setCompileSdk(getTargetSdk());
                gradle.save(context, projectId);
            } catch (Throwable t) {
                t.printStackTrace();
            }
        }

        try {
            ProjectCompatResolver.setAndroidXEnabled(projectId, isMaterialComponents());
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }
    
    public void load(Context context) {
        try {
            File dir = new File("/storage/emulated/0" + "/.blacklogics/data/" + projectId);
            File file = new File(dir, "settings");
            
            if (file.exists()) {
                JSONObject json = new JSONObject(new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));
                if (json.has("settings_data")) {
                    String decoded = new String(Base64.getDecoder().decode(json.getString("settings_data")), StandardCharsets.UTF_8);
                    JSONObject dataJson = new JSONObject(decoded);
                    
                    settingsData.clear();
                    Iterator<String> keys = dataJson.keys();
                    while (keys.hasNext()) {
                        String key = keys.next();
                        settingsData.put(key, dataJson.get(key));
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    

    public boolean isResourceEncrypt() {
        return (boolean) settingsData.get("resource_encrypt");
    }
    
    public boolean isObfuscateCode() {
        return (boolean) settingsData.get("obfuscate_code");
    }
    
    public boolean isEnableLogging() {
        return (boolean) settingsData.get("enable_logging");
    }
    
    public boolean isCompressResources() {
        return (boolean) settingsData.get("compress_resources");
    }
    
    public boolean isBackupEnabled() {
        return (boolean) settingsData.get("backup_enabled");
    }
    
    public boolean isAutoSave() {
        return (boolean) settingsData.get("auto_save");
    }
    

    public int getTargetSdk() {
        Object value = settingsData.get("target_sdk");
        if (value instanceof Integer) {
            return (int) value;
        } else if (value instanceof Long) {
            return ((Long) value).intValue();
        }
        return 34; 
    }
    
    public int getMinSdk() {
        Object value = settingsData.get("min_sdk");
        if (value instanceof Integer) {
            return (int) value;
        } else if (value instanceof Long) {
            return ((Long) value).intValue();
        }
        return 21;
    }
    
    public String getApplicationClassName() {
        Object value = settingsData.get("application_class");
        if (value instanceof String && !((String) value).trim().isEmpty()) {
            return (String) value;
        }
        return ".BlackApplication";
    }

    public boolean isViewBinding() {
        Object v = settingsData.get("view_binding");
        return v instanceof Boolean ? ((Boolean) v).booleanValue() : false;
    }

    public boolean isRemoveDeprecated() {
        Object v = settingsData.get("remove_deprecated");
        return v instanceof Boolean ? ((Boolean) v).booleanValue() : false;
    }

    public boolean isMaterialComponents() {
        Object v = settingsData.get("material_components");
        return v instanceof Boolean ? ((Boolean) v).booleanValue() : true;
    }
    












}