package com.nexusteam.blacklogics.manager;

import android.content.Context;

import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

/**
 * Manages gradle/build config for a project.
 *
 * AndroidX state is NOT stored here — it is resolved live from the compat
 * library bean via {@link ProjectCompatResolver}. That means:
 *   - AndroidX ON  → androidx.appcompat + com.google.android.material added
 *                    + gradle.properties gets android.useAndroidX=true
 *   - AndroidX OFF → those deps are removed, no useAndroidX line
 *
 * Callers may still add extra dependencies via {@link #addDependency(String)};
 * those are preserved regardless of AndroidX mode.
 */
public class GradleConfigManager {

    private static final String ANDROIDX_APPCOMPAT =
            "implementation 'androidx.appcompat:appcompat:1.6.1'";
    private static final String ANDROIDX_MATERIAL =
            "implementation 'com.google.android.material:material:1.9.0'";
    private static final String ANDROIDX_CONSTRAINTLAYOUT =
            "implementation 'androidx.constraintlayout:constraintlayout:2.1.4'";
    private static final String ANDROIDX_CORE =
            "implementation 'androidx.core:core:1.12.0'";

    private static final String SUPPORT_V4 =
            "implementation 'com.android.support:support-v4:28.0.0'";
    private static final String SUPPORT_APPCOMPAT =
            "implementation 'com.android.support:appcompat-v7:28.0.0'";
    private static final String SUPPORT_DESIGN =
            "implementation 'com.android.support:design:28.0.0'";
    private static final String SUPPORT_CONSTRAINTLAYOUT =
            "implementation 'com.android.support.constraint:constraint-layout:2.0.4'";

    /** Which known deps belong to AndroidX vs support-v4 family. */
    private static final List<String> ANDROIDX_KNOWN_DEPS = Arrays.asList(
            ANDROIDX_APPCOMPAT,
            ANDROIDX_MATERIAL,
            ANDROIDX_CONSTRAINTLAYOUT,
            ANDROIDX_CORE
    );

    private static final List<String> SUPPORT_KNOWN_DEPS = Arrays.asList(
            SUPPORT_V4,
            SUPPORT_APPCOMPAT,
            SUPPORT_DESIGN,
            SUPPORT_CONSTRAINTLAYOUT
    );

    private Map<String, Object> gradleConfig = new HashMap<String, Object>();

    public GradleConfigManager() {
        setDefaultConfig();
    }

    @SuppressWarnings("unchecked")
    private void setDefaultConfig() {
        Map<String, Object> buildGradle = new HashMap<String, Object>();
        buildGradle.put("minSdk", 21);
        buildGradle.put("targetSdk", 34);
        buildGradle.put("compileSdk", 34);
        buildGradle.put("versionCode", 1);
        buildGradle.put("versionName", "1.0");
        buildGradle.put("applicationId", "com.myapp.project");

        // Default deps: none of the AndroidX/support families here.
        // They are decided at generation time from ProjectCompatResolver.
        List<String> dependencies = new ArrayList<String>();

        gradleConfig.put("buildGradle", buildGradle);
        gradleConfig.put("dependencies", dependencies);
        gradleConfig.put("plugins", new ArrayList<String>(Arrays.asList("com.android.application")));
    }

    // ------------------------------------------------------------------
    // Setters
    // ------------------------------------------------------------------

    @SuppressWarnings("unchecked")
    private Map<String, Object> build() {
        Map<String, Object> b = (Map<String, Object>) gradleConfig.get("buildGradle");
        if (b == null) {
            b = new HashMap<String, Object>();
            gradleConfig.put("buildGradle", b);
        }
        return b;
    }

    public GradleConfigManager setMinSdk(int minSdk) {
        build().put("minSdk", minSdk);
        return this;
    }

    public GradleConfigManager setTargetSdk(int targetSdk) {
        build().put("targetSdk", targetSdk);
        return this;
    }

    public GradleConfigManager setCompileSdk(int compileSdk) {
        build().put("compileSdk", compileSdk);
        return this;
    }

    public GradleConfigManager setVersionCode(int versionCode) {
        build().put("versionCode", versionCode);
        return this;
    }

    public GradleConfigManager setVersionName(String versionName) {
        build().put("versionName", versionName);
        return this;
    }

    public GradleConfigManager setApplicationId(String applicationId) {
        build().put("applicationId", applicationId);
        return this;
    }

    @SuppressWarnings("unchecked")
    public GradleConfigManager addDependency(String dependency) {
        List<String> deps = (List<String>) gradleConfig.get("dependencies");
        if (deps == null) {
            deps = new ArrayList<String>();
            gradleConfig.put("dependencies", deps);
        }
        if (dependency != null && !dependency.trim().isEmpty() && !deps.contains(dependency)) {
            deps.add(dependency);
        }
        return this;
    }

    @SuppressWarnings("unchecked")
    public GradleConfigManager addPlugin(String plugin) {
        List<String> plugins = (List<String>) gradleConfig.get("plugins");
        if (plugins == null) {
            plugins = new ArrayList<String>();
            gradleConfig.put("plugins", plugins);
        }
        if (plugin != null && !plugin.trim().isEmpty() && !plugins.contains(plugin)) {
            plugins.add(plugin);
        }
        return this;
    }

    // ------------------------------------------------------------------
    // Generation
    // ------------------------------------------------------------------

    /**
     * Renders build.gradle for the given project.
     *
     * @param scId        project id — used to resolve AndroidX state. May be null
     *                    (then AndroidX deps are omitted).
     */
    @SuppressWarnings("unchecked")
    public String generateBuildGradle(String scId) {
        Map<String, Object> buildConfig = build();
        List<String> plugins = (List<String>) gradleConfig.get("plugins");
        if (plugins == null) plugins = new ArrayList<String>(Arrays.asList("com.android.application"));

        List<String> userDeps = (List<String>) gradleConfig.get("dependencies");
        if (userDeps == null) userDeps = new ArrayList<String>();

        List<String> finalDeps = resolveDependencies(scId, userDeps);

        StringBuilder gradle = new StringBuilder();

        // plugins block
        gradle.append("plugins {\n");
        for (String plugin : plugins) {
            gradle.append("    id '").append(plugin).append("'\n");
        }
        gradle.append("}\n\n");

        // android block
        gradle.append("android {\n");
        gradle.append("    compileSdk ").append(buildConfig.get("compileSdk")).append("\n\n");

        gradle.append("    defaultConfig {\n");
        gradle.append("        applicationId \"").append(buildConfig.get("applicationId")).append("\"\n");
        gradle.append("        minSdk ").append(buildConfig.get("minSdk")).append("\n");
        gradle.append("        targetSdk ").append(buildConfig.get("targetSdk")).append("\n");
        gradle.append("        versionCode ").append(buildConfig.get("versionCode")).append("\n");
        gradle.append("        versionName \"").append(buildConfig.get("versionName")).append("\"\n");
        gradle.append("        multiDexEnabled true\n");
        gradle.append("    }\n\n");

        gradle.append("    buildTypes {\n");
        gradle.append("        release {\n");
        gradle.append("            minifyEnabled false\n");
        gradle.append("            proguardFiles getDefaultProguardFile('proguard-android.txt'), 'proguard-rules.pro'\n");
        gradle.append("        }\n");
        gradle.append("    }\n\n");

        gradle.append("    compileOptions {\n");
        gradle.append("        sourceCompatibility JavaVersion.VERSION_1_8\n");
        gradle.append("        targetCompatibility JavaVersion.VERSION_1_8\n");
        gradle.append("    }\n");
        gradle.append("}\n\n");

        gradle.append("dependencies {\n");

        // app/libs me rakhi jars (export me project ki libraries wahin copy hoti hain).
        // Pehle ye line nahi thi, isliye Android Studio me libs compile hi nahi hoti thin.
        boolean hasLibsTree = false;
        for (String dependency : finalDeps) {
            if (dependency != null && dependency.contains("fileTree") && dependency.contains("libs")) {
                hasLibsTree = true;
                break;
            }
        }
        if (!hasLibsTree) {
            gradle.append("    implementation fileTree(dir: 'libs', include: ['*.jar', '*.aar'])\n");
        }

        // minSdk 21 se neeche multidex support library zaroori hai.
        try {
            int minSdk = 21;
            Object value = buildConfig.get("minSdk");
            if (value != null) minSdk = Integer.parseInt(String.valueOf(value).trim());
            if (minSdk < 21) {
                gradle.append("    implementation 'androidx.multidex:multidex:2.0.1'\n");
            }
        } catch (Throwable ignored) {
        }

        for (String dependency : finalDeps) {
            gradle.append("    ").append(dependency).append("\n");
        }
        gradle.append("}\n");

        return gradle.toString();
    }

    /**
     * Backward-compatible overload — AndroidX deps omitted when scId is null.
     * Prefer {@link #generateBuildGradle(String)}.
     */
    @Deprecated
    public String generateBuildGradle() {
        return generateBuildGradle(null);
    }

    /**
     * Merges user deps with the family (AndroidX / support-v4) that matches the
     * current compat state. Known family deps that do not belong to the active
     * family are dropped.
     */
    private List<String> resolveDependencies(String scId, List<String> userDeps) {
        boolean androidx;
        try {
            androidx = ProjectCompatResolver.isAndroidXEnabled(scId);
        } catch (Throwable t) {
            androidx = false;
        }

        List<String> out = new ArrayList<String>();

        // 1) Family deps first
        if (androidx) {
            out.add(ANDROIDX_APPCOMPAT);
            out.add(ANDROIDX_MATERIAL);
            out.add(ANDROIDX_CONSTRAINTLAYOUT);
        } else {
            // For very old support-v4 builds — nothing is strictly required,
            // but if the user has any support dep we keep support family out
            // of the box; add only if user asked. Add nothing by default.
        }

        // 2) User deps, filtering out the opposite family
        for (String dep : userDeps) {
            if (dep == null) continue;
            if (out.contains(dep)) continue;
            if (androidx && SUPPORT_KNOWN_DEPS.contains(dep)) continue;
            if (!androidx && ANDROIDX_KNOWN_DEPS.contains(dep)) continue;
            out.add(dep);
        }

        return out;
    }

    public String generateSettingsGradle() {
        return "include ':app'";
    }

    /**
     * Renders gradle.properties content. Returns null when AndroidX is off
     * (so we don't emit android.useAndroidX=false which confuses AGP).
     */
    public String generateGradleProperties(String scId) {
        boolean androidx;
        try {
            androidx = ProjectCompatResolver.isAndroidXEnabled(scId);
        } catch (Throwable t) {
            androidx = false;
        }
        if (!androidx) {
            // Non-AndroidX build → no flags needed
            return null;
        }
        return "org.gradle.jvmargs=-Xmx1536m\n"
                + "android.useAndroidX=true\n"
                + "android.enableJetifier=true\n";
    }

    // ------------------------------------------------------------------
    // Save / load
    // ------------------------------------------------------------------

    public void save(Context context, String sc_id) {
        if (sc_id == null || sc_id.trim().isEmpty()) return;
        try {
            File dir = new File("/storage/emulated/0/.blacklogics/data/" + sc_id);
            if (!dir.exists()) dir.mkdirs();

            File file = new File(dir, "project_data");
            JSONObject json = new JSONObject();
            if (file.exists()) {
                String existing = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
                if (existing != null && !existing.trim().isEmpty()) {
                    json = new JSONObject(existing);
                }
            }

            Map<String, Object> data = new HashMap<String, Object>();
            if (json.has("gradle_data")) {
                try {
                    String decoded = new String(
                            Base64.getDecoder().decode(json.getString("gradle_data")),
                            StandardCharsets.UTF_8);
                    if (decoded != null && !decoded.trim().isEmpty()) {
                        data = new Gson().fromJson(decoded,
                                new TypeToken<Map<String, Object>>() { }.getType());
                        if (data == null) data = new HashMap<String, Object>();
                    }
                } catch (Exception ignored) {
                    data = new HashMap<String, Object>();
                }
            }

            data.put("gradle", gradleConfig);
            String base64 = Base64.getEncoder().encodeToString(
                    new Gson().toJson(data).getBytes(StandardCharsets.UTF_8));
            json.put("gradle_data", base64);

            try (FileOutputStream fos = new FileOutputStream(file)) {
                fos.write(json.toString().getBytes(StandardCharsets.UTF_8));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    public void load(Context context, String sc_id) {
        if (sc_id == null || sc_id.trim().isEmpty()) return;
        try {
            File dir = new File("/storage/emulated/0/.blacklogics/data/" + sc_id);
            File file = new File(dir, "project_data");
            if (!file.exists()) return;

            JSONObject json = new JSONObject(
                    new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));
            if (!json.has("gradle_data")) return;

            String decoded = new String(
                    Base64.getDecoder().decode(json.getString("gradle_data")),
                    StandardCharsets.UTF_8);
            if (decoded == null || decoded.trim().isEmpty()) return;

            Map<String, Object> data = new Gson().fromJson(decoded,
                    new TypeToken<Map<String, Object>>() { }.getType());
            if (data == null) return;

            Object g = data.get("gradle");
            if (g instanceof Map) {
                gradleConfig = (Map<String, Object>) g;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ------------------------------------------------------------------
    // Extraction
    // ------------------------------------------------------------------

    public void extractGradleFiles(String sc_id, String outputPath) {
        try {
            load(null, sc_id);

            File buildGradle = new File(outputPath + "/build.gradle");
            File parent = buildGradle.getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();
            try (FileOutputStream fos = new FileOutputStream(buildGradle)) {
                fos.write(generateBuildGradle(sc_id).getBytes(StandardCharsets.UTF_8));
            }

            File settingsGradle = new File(outputPath + "/settings.gradle");
            try (FileOutputStream fos = new FileOutputStream(settingsGradle)) {
                fos.write(generateSettingsGradle().getBytes(StandardCharsets.UTF_8));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Writes gradle.properties to {@code <projectRoot>/gradle.properties}.
     * Only writes the file when AndroidX is enabled — otherwise deletes it if
     * present (avoid stale {@code android.useAndroidX=true}).
     */
    public void extractGradleProperties(String sc_id, String projectRootPath) {
        try {
            File out = new File(projectRootPath, "gradle.properties");
            String content = generateGradleProperties(sc_id);
            if (content == null) {
                if (out.exists()) out.delete();
                return;
            }
            File parent = out.getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();
            try (FileOutputStream fos = new FileOutputStream(out)) {
                fos.write(content.getBytes(StandardCharsets.UTF_8));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}