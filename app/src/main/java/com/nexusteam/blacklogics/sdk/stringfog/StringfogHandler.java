package com.nexusteam.sdk.project.stringfog;

import com.google.gson.Gson;
import com.nexusteam.blacklogics.utils.FileUtil;
import com.nexusteam.sdk.project.proguard.ProguardHandler;
import java.util.HashMap;
import java.util.Random;

/**
 * BlackLogics String Encryption config.
 *
 * Stored at: /.blacklogics/data/{sc_id}/stringfog
 *
 * Keys:
 *   enabled          "true" | "false"
 *   engine           "official" | "xor" | "aes" | "base64"
 *   key_mode         "random" | "custom"
 *   custom_key       string (hex or plain, engine-dependent)
 *   min_length       int as string (default "1")
 *   skip_r           "true" | "false"  (skip R / BuildConfig)
 */
public class StringfogHandler {

    public static final String ENGINE_OFFICIAL = "official";
    public static final String ENGINE_XOR = "xor";
    public static final String ENGINE_AES = "aes";
    public static final String ENGINE_BASE64 = "base64";

    public static final String KEY_MODE_RANDOM = "random";
    public static final String KEY_MODE_CUSTOM = "custom";

    private final String config_path;
    private final String scId;

    public StringfogHandler(String sc_id) {
        this.scId = sc_id == null ? "" : sc_id.trim();
        config_path =
            FileUtil.getExternalStorageDir().concat("/.blacklogics/data/" + this.scId + "/stringfog");

        if (!FileUtil.isExistFile(config_path)) {
            FileUtil.writeFile(config_path, getDefaultConfig());
        }
    }

    private static String getDefaultConfig() {
        HashMap<String, String> config = new HashMap<>();
        config.put("enabled", "false");
        config.put("engine", ENGINE_XOR);
        config.put("key_mode", KEY_MODE_RANDOM);
        config.put("custom_key", "");
        config.put("min_length", "1");
        config.put("skip_r", "true");
        return new Gson().toJson(config);
    }

    private HashMap<String, String> readConfig() {
        HashMap<String, String> config = null;
        try {
            if (FileUtil.isExistFile(config_path)) {
                config = new Gson().fromJson(
                    FileUtil.readFile(config_path),
                    ProguardHandler.hashMapStringStringType);
            }
        } catch (Throwable ignored) {
        }
        if (config == null) {
            config = new HashMap<>();
        }
        // ensure defaults
        if (!config.containsKey("enabled")) config.put("enabled", "false");
        if (!config.containsKey("engine")) config.put("engine", ENGINE_XOR);
        if (!config.containsKey("key_mode")) config.put("key_mode", KEY_MODE_RANDOM);
        if (!config.containsKey("custom_key")) config.put("custom_key", "");
        if (!config.containsKey("min_length")) config.put("min_length", "1");
        if (!config.containsKey("skip_r")) config.put("skip_r", "true");
        return config;
    }

    private void writeConfig(HashMap<String, String> config) {
        FileUtil.writeFile(config_path, new Gson().toJson(config));
    }

    // ---------- enabled ----------

    public boolean isStringfogEnabled() {
        return "true".equalsIgnoreCase(readConfig().get("enabled"));
    }

    public void setStringfogEnabled(boolean enabled) {
        HashMap<String, String> config = readConfig();
        config.put("enabled", Boolean.valueOf(enabled).toString());
        writeConfig(config);
    }

    // ---------- engine ----------

    public String getEngine() {
        String e = readConfig().get("engine");
        if (e == null || e.trim().isEmpty()) return ENGINE_XOR;
        e = e.trim().toLowerCase();
        if (ENGINE_OFFICIAL.equals(e) || ENGINE_XOR.equals(e)
                || ENGINE_AES.equals(e) || ENGINE_BASE64.equals(e)) {
            return e;
        }
        return ENGINE_XOR;
    }

    public void setEngine(String engine) {
        if (engine == null) engine = ENGINE_XOR;
        engine = engine.trim().toLowerCase();
        if (!ENGINE_OFFICIAL.equals(engine) && !ENGINE_XOR.equals(engine)
                && !ENGINE_AES.equals(engine) && !ENGINE_BASE64.equals(engine)) {
            engine = ENGINE_XOR;
        }
        HashMap<String, String> config = readConfig();
        config.put("engine", engine);
        writeConfig(config);
    }

    // ---------- key mode ----------

    public String getKeyMode() {
        String m = readConfig().get("key_mode");
        if (KEY_MODE_CUSTOM.equalsIgnoreCase(m)) return KEY_MODE_CUSTOM;
        return KEY_MODE_RANDOM;
    }

    public void setKeyMode(String mode) {
        if (mode == null) mode = KEY_MODE_RANDOM;
        mode = mode.trim().toLowerCase();
        if (!KEY_MODE_CUSTOM.equals(mode)) mode = KEY_MODE_RANDOM;
        HashMap<String, String> config = readConfig();
        config.put("key_mode", mode);
        writeConfig(config);
    }

    // ---------- custom key ----------

    public String getCustomKey() {
        String k = readConfig().get("custom_key");
        return k == null ? "" : k;
    }

    public void setCustomKey(String key) {
        HashMap<String, String> config = readConfig();
        config.put("custom_key", key == null ? "" : key);
        writeConfig(config);
    }

    /** Generate a strong random key suitable for current engine and store it. */
    public String generateAndSaveRandomKey() {
        String engine = getEngine();
        String key;
        if (ENGINE_AES.equals(engine)) {
            // 16 / 24 / 32 bytes → 32 hex chars (16 bytes AES-128)
            key = randomHex(32);
        } else if (ENGINE_XOR.equals(engine)) {
            // 8–16 bytes hex
            key = randomHex(16);
        } else {
            // base64 / official – still give a usable seed
            key = randomHex(24);
        }
        setCustomKey(key);
        setKeyMode(KEY_MODE_CUSTOM);
        return key;
    }

    private static String randomHex(int hexChars) {
        Random r = new Random();
        StringBuilder sb = new StringBuilder(hexChars);
        final char[] hex = "0123456789abcdef".toCharArray();
        for (int i = 0; i < hexChars; i++) {
            sb.append(hex[r.nextInt(16)]);
        }
        return sb.toString();
    }

    // ---------- min length ----------

    public int getMinLength() {
        try {
            return Math.max(1, Integer.parseInt(readConfig().get("min_length")));
        } catch (Throwable t) {
            return 1;
        }
    }

    public void setMinLength(int len) {
        if (len < 1) len = 1;
        if (len > 64) len = 64;
        HashMap<String, String> config = readConfig();
        config.put("min_length", String.valueOf(len));
        writeConfig(config);
    }

    // ---------- skip R / BuildConfig ----------

    public boolean isSkipR() {
        return !"false".equalsIgnoreCase(readConfig().get("skip_r"));
    }

    public void setSkipR(boolean skip) {
        HashMap<String, String> config = readConfig();
        config.put("skip_r", Boolean.valueOf(skip).toString());
        writeConfig(config);
    }

    // ---------- helpers for compilers ----------

    /** Effective key bytes for XOR / AES (from custom or generated). */
    public byte[] getEffectiveKeyBytes() {
        String mode = getKeyMode();
        String raw = getCustomKey();
        if (KEY_MODE_RANDOM.equals(mode) || raw == null || raw.trim().isEmpty()) {
            // deterministic fallback from project id so rebuild is stable
            String seed = (scId == null || scId.isEmpty()) ? "blacklogics" : scId;
            return seedToKey(seed, ENGINE_AES.equals(getEngine()) ? 16 : 8);
        }
        String k = raw.trim();
        // try hex first
        if (k.matches("(?i)[0-9a-f]+") && k.length() % 2 == 0) {
            return hexToBytes(k);
        }
        try {
            return k.getBytes("UTF-8");
        } catch (Exception e) {
            return k.getBytes();
        }
    }

    private static byte[] seedToKey(String seed, int len) {
        byte[] out = new byte[len];
        byte[] s;
        try {
            s = seed.getBytes("UTF-8");
        } catch (Exception e) {
            s = seed.getBytes();
        }
        for (int i = 0; i < len; i++) {
            out[i] = (byte) (s[i % s.length] ^ (0x5A + i * 17));
        }
        return out;
    }

    private static byte[] hexToBytes(String hex) {
        int n = hex.length() / 2;
        byte[] out = new byte[n];
        for (int i = 0; i < n; i++) {
            out[i] = (byte) Integer.parseInt(hex.substring(i * 2, i * 2 + 2), 16);
        }
        return out;
    }

    public String getSummaryLabel() {
        if (!isStringfogEnabled()) return "Disabled";
        String eng = getEngine();
        String km = getKeyMode();
        return eng.toUpperCase() + " · " + (KEY_MODE_CUSTOM.equals(km) ? "Custom key" : "Random key");
    }
}
