package com.nexusteam.blacklogics.project;

import android.content.Context;
import android.graphics.Color;
import android.text.TextUtils;

import com.nexusteam.blacklogics.development.Complex;
import com.nexusteam.blacklogics.activityfile.ActivitySyncBridge;
import com.nexusteam.internal.beans.ProjectFileBean;
import com.nexusteam.blacklogics.security.crypto.FileEncryptionUtil;
import com.nexusteam.internal.os.layouteditor.util.TheBlockLogicsUtil;

import org.json.JSONObject;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import a.a.a.*;
import com.nexusteam.blacklogics.generator.source.ResourceManager;
import com.nexusteam.blacklogics.generator.source.AndroidManifestGenerator;
import com.nexusteam.blacklogics.manager.ProjectSettingsManager;
import com.nexusteam.blacklogics.generator.source.model.ActivityStructureRegistry;
import com.nexusteam.blacklogics.manager.ProjectCompatResolver;
import com.nexusteam.blacklogics.manager.ProjectConfigManager;
import com.nexusteam.blacklogics.manager.GradleConfigManager;
import com.nexusteam.blacklogics.sdk.layouteditor.MaterialColorSync;
import com.nexusteam.internal.fe;
import com.nexusteam.internal.mc;

/**
 * Creates or updates a BlackLogics project.
 *
 * AndroidX state is the single source of truth from
 * {@link ProjectCompatResolver} (backed by ProjectLibraryBean compat).
 * Per-activity UI features (toolbar / fab / drawer / statusBar) come from
 * extraConfig; if absent, they are read from the stored ProjectFileBean
 * so update-mode does not clobber what the user set up.
 */
public class CreateProjectManager {

    private final Context context;
    private final char[] cryptoPassword;
    private int selectedColorAccent = Color.parseColor("#FF4081");
    private int selectedColorPrimary = Color.parseColor("#3F51B5");
    private int selectedColorPrimaryDark = Color.parseColor("#303F9F");
    private int selectedColorPrimaryHighlight = Color.parseColor("#FF9800");
    private int selectedColorPrimaryNormal = Color.parseColor("#2196F3");
    private ResourceManager resourceManager;

    public CreateProjectManager(Context context, char[] cryptoPassword) {
        this.context = context;
        this.cryptoPassword = cryptoPassword;
        initializeResourceManager();
    }

    public void setVariables(int selectedColorAccent, int selectedColorPrimary,
                             int selectedColorPrimaryDark,
                             int selectedColorPrimaryHighlight,
                             int selectedColorPrimaryNormal) {
        this.selectedColorAccent = selectedColorAccent;
        this.selectedColorPrimary = selectedColorPrimary;
        this.selectedColorPrimaryDark = selectedColorPrimaryDark;
        this.selectedColorPrimaryHighlight = selectedColorPrimaryHighlight;
        this.selectedColorPrimaryNormal = selectedColorPrimaryNormal;

        updateResourceColors();
    }

    public File createOrUpdateProject(
            boolean isUpdate,
            File originalProjectDir,
            String scId,
            String projectName,
            String packageName,
            String appName,
            int versionCode,
            String versionName,
            Map<String, String> mainActivityAttrs,
            JSONObject extraConfig) throws Exception {

        File projectDir = isUpdate
                ? originalProjectDir
                : new File(TheBlockLogicsUtil.mysc + scId);

        if (!isUpdate && !projectDir.exists()) {
            projectDir.mkdirs();
        }

        // =====================================================================
        // 1. AndroidX — single source of truth (compat library bean)
        // =====================================================================
        boolean androidXEnabled = ProjectCompatResolver.isAndroidXEnabled(scId);

        // Keep config.enc in sync for reference only — never read back.
        if (extraConfig != null) {
            extraConfig.put("androidX", androidXEnabled);
        }

        // =====================================================================
        // 2. SDK versions
        // =====================================================================
        int minSdk = 26;
        int targetSdk = 34;
        if (extraConfig != null) {
            minSdk = extraConfig.optInt("minSdk", 26);
            targetSdk = extraConfig.optInt("targetSdk", 34);
        }
        if (minSdk < 14) minSdk = 14;
        if (targetSdk < minSdk) targetSdk = minSdk;

        // =====================================================================
        // 3. Per-activity UI features
        //    Prefer extraConfig values (caller has already resolved them from
        //    ProjectFileBean / ActivityConfig). Fall back to stored bean, then
        //    to safe defaults.
        // =====================================================================
        boolean toolbar   = true;
        boolean drawer    = false;
        boolean fab       = false;
        boolean statusBar = true;

        if (extraConfig != null) {
            toolbar   = extraConfig.optBoolean("toolbar",   true);
            drawer    = extraConfig.optBoolean("drawer",    false);
            fab       = extraConfig.optBoolean("fab",       false);
            statusBar = extraConfig.optBoolean("statusBar", true);
        } else if (isUpdate) {
            ProjectFileBean stored = lookupStoredMainBean(scId);
            if (stored != null) {
                toolbar = stored.hasActivityOption(ProjectFileBean.OPTION_ACTIVITY_TOOLBAR);
                drawer  = stored.hasActivityOption(ProjectFileBean.OPTION_ACTIVITY_DRAWER);
                fab     = stored.hasActivityOption(ProjectFileBean.OPTION_ACTIVITY_FAB);
                statusBar = !stored.hasActivityOption(ProjectFileBean.OPTION_ACTIVITY_FULLSCREEN);
            }
        }

        // =====================================================================
        // 4. Persist project identity
        // =====================================================================
        ProjectConfigManager projectManager = new ProjectConfigManager();

        if (isUpdate) {
            projectManager.load(context, scId);
        }

        projectManager
                .setProjectId(scId)
                .setPackageName(packageName)
                .setProjectName(projectName)
                .setScName(projectName)
                .setMinSdk(minSdk)
                .setTargetSdk(targetSdk)
                .setVersionCode(versionCode)
                .setVersionName(versionName);

        projectManager.save(context);

        // =====================================================================
        // 4b. Sketchware project file + per-project prefs + colour palette
        //     The projects list (mc.b()), the design editor (fg) and the backup/restore
        //     path (BlbBackup) all read .blacklogics/mysc/list/<sc_id>/project. Without it a
        //     project created here existed only as files on disk: it never showed up in the
        //     list, its colours/settings were missing and restore had nothing to match.
        // =====================================================================
        writeProjectMetadata(scId, projectName, packageName, appName,
                versionCode, versionName, isUpdate);

        // =====================================================================
        // 5. Manifest generator
        // =====================================================================
        AndroidManifestGenerator manifest = new AndroidManifestGenerator();
        if (isUpdate) {
            manifest.load(context, scId);
        }

        if (resourceManager != null) {
            resourceManager.setAppName(appName);
            resourceManager.setAndroidX(androidXEnabled);
            resourceManager.save(context, scId);
        }

        ProjectSettingsManager updateSettings = new ProjectSettingsManager(scId);
        if (isUpdate) {
            updateSettings.load(context);
        }
        String applicationClassName = updateSettings.getApplicationClassName();

        manifest.setPackageName(packageName)
                .setAppName(appName)
                .setThemeColor("AppTheme")
                .setAppIcon("@mipmap/icon")
                .setAndroidX(androidXEnabled)
                .setApplicationClassName(applicationClassName)
                .addActivity(".MainActivity", mainActivityAttrs)
                .addLauncherActivity(".MainActivity")
                .save(context, scId);

        manifest.extractManifest(scId, projectDir.getAbsolutePath() + "/app/src/main");

        // =====================================================================
        // 6. Activity structure
        // =====================================================================
        if (!isUpdate) {
            new ActivityStructureRegistry()
                    .addActivity("MainActivity", "main")
                    .save(context, scId);
        }

        updateSettings
                .setMinSdk(minSdk)
                .setTargetSdk(targetSdk)
                .setResourceEncrypt(false)
                .save(context);

        // =====================================================================
        // 7. Gradle config (deps + gradle.properties derived from resolver)
        // =====================================================================
        new GradleConfigManager()
                .setApplicationId(packageName)
                .setMinSdk(minSdk)
                .setTargetSdk(targetSdk)
                .setCompileSdk(targetSdk)
                .setVersionCode(versionCode)
                .setVersionName(versionName)
                .save(context, scId);

        // =====================================================================
        // 8. Complex — for toolbar/fab/drawer flags and downstream Java generation
        // =====================================================================
        Complex complex = new Complex();
        complex.setC(context);
        complex.setId(scId);
        complex.setAcName("MainActivity");
        complex.setXName("main");
        complex.setPkgName(packageName);
        complex.setProjectName(projectName);
        // deprecated but kept in sync via resolver — see Complex patches
        complex.enableAndroidX(androidXEnabled);

        int options = 0;
        if (toolbar)   options |= ProjectFileBean.OPTION_ACTIVITY_TOOLBAR;
        if (!statusBar) options |= ProjectFileBean.OPTION_ACTIVITY_FULLSCREEN;
        if (drawer)    options |= ProjectFileBean.OPTION_ACTIVITY_DRAWER;
        if (fab)       options |= ProjectFileBean.OPTION_ACTIVITY_FAB;

        try {
            ProjectFileBean mainBean = new ProjectFileBean(0, "main");
            mainBean.options = options;
            mainBean.orientation = 2;
            ActivitySyncBridge.syncNewOrUpdatedActivity(context, scId, complex, mainBean);
        } catch (Throwable t) {
            android.util.Log.e("CreateProjectManager", "ActivitySyncBridge failed", t);
            try {
                complex.enableToolBar("MainActivity", androidXEnabled, toolbar);
                complex.addActivity("MainActivity", "main", fab, true, drawer);
            } catch (Throwable ignore) {}
            try {
                com.nexusteam.blacklogics.sdk.util.ActivityConfig ac =
                        new com.nexusteam.blacklogics.sdk.util.ActivityConfig();
                ac.init(context, scId);
                ac.setActivityConfig("MainActivity", statusBar, toolbar, drawer, fab,
                        "Activity", "Both", "main");
                ac.save(context, scId);
            } catch (Throwable ignore) {}
        }

        // =====================================================================
        // 9. Save encrypted config snapshot for tooling / restore
        // =====================================================================
        saveEncryptedConfig(projectDir, extraConfig);

        return projectDir;
    }

    // ---------------------------------------------------------------------
    // Sketchware project metadata
    // ---------------------------------------------------------------------

    /**
     * Writes the Sketchware-style project file (and, for a new project, its prefs) so the
     * project is visible to {@code mc.b()}, loadable by the design editor and restorable.
     *
     * <p>Update mode only refreshes the fields this method owns: the project keeps its own
     * registration date, icon flag and type.</p>
     */
    private void writeProjectMetadata(String scId, String projectName, String packageName,
                                      String appName, int versionCode, String versionName,
                                      boolean isUpdate) {
        try {
            int[] colors = new int[]{
                    selectedColorAccent, selectedColorPrimary, selectedColorPrimaryDark,
                    selectedColorPrimaryHighlight, selectedColorPrimaryNormal};

            HashMap<String, Object> map = isUpdate ? mc.a(scId) : null;
            if (map == null) map = new HashMap<String, Object>();

            map.put("sc_id", scId);
            map.put("my_sc_pkg_name", packageName == null ? "" : packageName);
            map.put("my_ws_name", projectName == null ? "" : projectName);
            map.put("my_app_name", appName == null ? "" : appName);
            map.put("sc_ver_code", String.valueOf(versionCode));
            map.put("sc_ver_name", versionName == null ? "1.0" : versionName);
            map.put("sketchware_ver", Integer.valueOf(61));
            map.put("color_accent", Integer.valueOf(colors[0]));
            map.put("color_primary", Integer.valueOf(colors[1]));
            map.put("color_primary_dark", Integer.valueOf(colors[2]));
            map.put("color_control_highlight", Integer.valueOf(colors[3]));
            map.put("color_control_normal", Integer.valueOf(colors[4]));
            if (!map.containsKey("custom_icon")) {
                map.put("custom_icon", Boolean.FALSE);
            }
            if (!map.containsKey("my_sc_reg_dt")) {
                map.put("my_sc_reg_dt", new SimpleDateFormat("yyyyMMddHHmmss", Locale.US)
                        .format(new Date()));
            }

            if (isUpdate) {
                mc.b(scId, map);
            } else {
                mc.a(scId, map);
                // P13 / P14 / P17 / P18 / D01..D04 — a new project starts with clean prefs
                try {
                    fe.a(context, scId);
                } catch (Throwable ignored) {
                }
            }

            // keep the editor's theme palette in sync with the colours just written
            try {
                MaterialColorSync.storeProjectColors(scId, colors);
            } catch (Throwable ignored) {
            }
        } catch (Throwable t) {
            android.util.Log.e("CreateProjectManager", "writeProjectMetadata failed", t);
        }
    }

    // ---------------------------------------------------------------------
    // ResourceManager setup
    // ---------------------------------------------------------------------

    private void initializeResourceManager() {
        resourceManager = new ResourceManager().setAndroidX(false);
        updateResourceColors();

        resourceManager.setStyle("AppTheme", "@android:style/Theme.Material.Light");
        resourceManager.setStyle("FullScreen", "@android:style/Theme.Material.Light.NoActionBar.Fullscreen");
        resourceManager.setStyle("NoActionBar", "@android:style/Theme.Material.Light.NoActionBar");
        resourceManager.setStyle("NoStatusBar", "AppTheme");

        resourceManager.setDimen("app_margin", "16dp");
        resourceManager.setDimen("button_corner", "8dp");
        resourceManager.setDimen("text_size", "14sp");
    }

    private void updateResourceColors() {
        if (resourceManager != null) {
            resourceManager.setColor("colorPrimary",
                    String.format("#%06X", (0xFFFFFF & selectedColorPrimary)));
            resourceManager.setColor("colorPrimaryDark",
                    String.format("#%06X", (0xFFFFFF & selectedColorPrimaryDark)));
            resourceManager.setColor("colorAccent",
                    String.format("#%06X", (0xFFFFFF & selectedColorAccent)));
            resourceManager.setColor("colorControlHighlight",
                    String.format("#%06X", (0xFFFFFF & selectedColorPrimaryHighlight)));
            resourceManager.setColor("colorControlNormal",
                    String.format("#%06X", (0xFFFFFF & selectedColorPrimaryNormal)));
            resourceManager.setColor("colorBackground", "#F5F5F5");
        }
    }

    // ---------------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------------

    /** Stored ProjectFileBean for "main" / "MainActivity", or null. */
    private ProjectFileBean lookupStoredMainBean(String scId) {
        try {
            com.nexusteam.internal.ly ly =
                    (com.nexusteam.internal.ly) com.nexusteam.internal.ma.b(scId);
            if (ly == null) return null;
            ProjectFileBean bean = ly.a("main.xml");
            if (bean == null) bean = ly.b("MainActivity.java");
            return bean;
        } catch (Throwable t) {
            android.util.Log.w("CreateProjectManager", "lookupStoredMainBean failed", t);
            return null;
        }
    }

    // ---------------------------------------------------------------------
    // Encrypted config (currently plaintext, name kept for backward compat)
    // ---------------------------------------------------------------------

    private void saveEncryptedConfig(File projectDir, JSONObject json) throws Exception {
        if (json == null) return;

        File outFile = new File(projectDir, "config.enc");

        java.io.FileOutputStream fos = new java.io.FileOutputStream(outFile);
        fos.write(json.toString().getBytes(StandardCharsets.UTF_8));
        fos.flush();
        fos.close();
    }

    public JSONObject loadEncryptedConfig(File projectDir) throws Exception {
        File file = new File(projectDir, "config.enc");
        if (!file.exists()) return null;

        java.io.FileInputStream fis = new java.io.FileInputStream(file);
        byte[] data = new byte[(int) file.length()];
        fis.read(data);
        fis.close();

        return new JSONObject(new String(data, StandardCharsets.UTF_8));
    }
}