package com.nexusteam.sdk.project.aab;

import com.google.gson.Gson;
import com.nexusteam.blacklogics.utils.FileUtil;
import com.nexusteam.sdk.util.Helper;

import java.lang.reflect.Type;
import java.util.HashMap;

public class AABHandler {

    public static final Type hashMapStringStringType = Helper.TYPE_STRING_MAP;

    private final String config_path;
    private final String sc_id;

    public AABHandler(String sc_id) {
        this.sc_id = sc_id;
        config_path = FileUtil.getExternalStorageDir()
                + "/.blacklogics/data/" + sc_id + "/aab_config";

        if (!FileUtil.isExistFile(config_path)) {
            FileUtil.writeFile(config_path, getDefaultConfig());
        }
    }

    private String getDefaultConfig() {
        HashMap<String, String> defaultConfig = new HashMap<String, String>();
        defaultConfig.put("enabled", "false");
        defaultConfig.put("generate_with_apk", "false");
        defaultConfig.put("sign_aab", "true");
        return new Gson().toJson(defaultConfig);
    }

    private HashMap<String, String> readConfig() {
        try {
            if (!FileUtil.isExistFile(config_path)) {
                FileUtil.writeFile(config_path, getDefaultConfig());
            }
            String content = FileUtil.readFile(config_path);
            if (content == null || content.trim().isEmpty()) {
                return new HashMap<String, String>();
            }
            HashMap<String, String> config = new Gson().fromJson(content, hashMapStringStringType);
            if (config == null) {
                return new HashMap<String, String>();
            }
            return config;
        } catch (Exception e) {
            return new HashMap<String, String>();
        }
    }

    private void writeConfig(HashMap<String, String> config) {
        FileUtil.writeFile(config_path, new Gson().toJson(config));
    }

    /** AAB generation master switch */
    public boolean isAabEnabled() {
        HashMap<String, String> config = readConfig();
        String enabled = config.get("enabled");
        return enabled != null && enabled.equals("true");
    }

    public void setAabEnabled(boolean enabled) {
        HashMap<String, String> config = readConfig();
        config.put("enabled", String.valueOf(enabled));
        writeConfig(config);
    }

    /** Agar true hai to APK build ke saath AAB bhi generate hoga */
    public boolean isGenerateWithApk() {
        HashMap<String, String> config = readConfig();
        String value = config.get("generate_with_apk");
        return value != null && value.equals("true");
    }

    public void setGenerateWithApk(boolean enabled) {
        HashMap<String, String> config = readConfig();
        config.put("generate_with_apk", String.valueOf(enabled));
        writeConfig(config);
    }

    /** AAB ko sign karna hai ya nahi */
    public boolean isSignAab() {
        HashMap<String, String> config = readConfig();
        String value = config.get("sign_aab");
        // default true
        if (value == null) return true;
        return value.equals("true");
    }

    public void setSignAab(boolean enabled) {
        HashMap<String, String> config = readConfig();
        config.put("sign_aab", String.valueOf(enabled));
        writeConfig(config);
    }

    public String getScId() {
        return sc_id;
    }
}