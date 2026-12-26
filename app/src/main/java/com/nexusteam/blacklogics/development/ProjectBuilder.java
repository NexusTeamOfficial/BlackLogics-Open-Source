package com.nexusteam.blacklogics.development;

import android.content.Context;
import android.util.Log;

import com.nexusteam.blacklogics.generator.source.ResourceManager;
import com.nexusteam.blacklogics.manager.GradleConfigManager;
import com.nexusteam.blacklogics.manager.ProjectConfigManager;
import com.nexusteam.blacklogics.generator.source.AndroidManifestGenerator;
import com.nexusteam.blacklogics.generator.source.JavaCodeBuilder;
import com.nexusteam.blacklogics.generator.source.SourceCodeGenerator;
import com.nexusteam.blacklogics.file.FileExtractor;
import com.nexusteam.blacklogics.generator.source.model.ActivityStructureRegistry;
import com.nexusteam.blacklogics.logic.ProjectLogicRepository;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import a.a.a.Lx;

public class ProjectBuilder {

    private static final String TAG = "ProjectBuilder";

    private ResourceManager resourceManager;
    private AndroidManifestGenerator manifestManager;
    private GradleConfigManager gradleManager;
    private ProjectConfigManager projectManager;
    private SourceCodeGenerator dataManager;
    private Complex complex;

    private String sc_id;
    private String basePath;
    private String projectPath;
    private String packageName;
    private String packagePath;      // computed ONCE
    private String packagePathFs;    // separator-based, for File use
    private Context context;

    public ProjectBuilder(Context context, Complex complex, String basePath, String sc_id) {
        this.context = context;
        this.complex = complex;
        this.basePath = basePath;
        this.sc_id = sc_id;

        this.resourceManager = new ResourceManager();
        this.resourceManager.load(context, sc_id);
        this.resourceManager.setMaterialTheme(
                com.nexusteam.blacklogics.sdk.layouteditor.MaterialThemeConfig.load(sc_id));

        this.manifestManager = new AndroidManifestGenerator();
        this.manifestManager.load(context, sc_id);

        this.gradleManager = new GradleConfigManager();
        this.gradleManager.load(context, sc_id);

        this.projectManager = new ProjectConfigManager();
        this.projectManager.load(context, sc_id);

        this.packageName = projectManager.getPackageName();
        this.packagePath = packageName.replace('.', '/');
        this.packagePathFs = packageName.replace('.', File.separatorChar);

        this.projectPath = basePath + "/.blacklogics/mysc/" + sc_id + "/";

        this.dataManager = new SourceCodeGenerator(context, sc_id);
        this.dataManager.setXmlOutPut(projectPath + "app/src/main/res/layout/");
        this.dataManager.setOutPut(projectPath + "app/src/main/java/" + packagePath + "/");
    }

    public void setContext(Context context) {
        this.context = context;
    }

    public boolean buildProject() {
        try {
            createDirectories();
            // BlockRuntime extra class hata di gayi hai — NewBlocks ke saare 174 blocks ab plain
            // Java code generate karte hain, isliye koi runtime helper class likhne ki zarurat
            // nahi. Purane projects me pada BlockRuntime.java yahan se delete ho jaata hai.
            removeBlockRuntime();
            extractManifest();
            generateDebug();
            dataManager.extractAllJavaCodes();
            extractJavaFiles();
            dataManager.extractAndSaveAllXmlCodes();
            // Deleted screens ka generated source mysc/ aur files/java me pada rehta tha aur
            // ECJ use phir bhi compile karta tha (R.layout.xxx missing wale errors).
            removeStaleScreens();
            extractGradleFiles();
            extractProGuardRules();
            extractResources();
            return true;
        } catch (Exception e) {
            Log.e(TAG, "buildProject failed", e);
            return false;
        }
    }


    /**
     * Deleted screens ka generated java/layout ab build ke end me hat jata hai.
     * Current screens (ActivityStructureRegistry) ke alawa ...Activity.java / ...Fragment.java
     * mysc java dir, project data files/java aur files/resource/layout me se delete.
     */
    private void removeStaleScreens() {
        try {
            ActivityStructureRegistry reg = new ActivityStructureRegistry();
            reg.load(context, sc_id);
            List<ActivityStructureRegistry.ViewItem> items = reg.getActivities();

            java.util.HashSet<String> keepJava = new java.util.HashSet<String>();
            java.util.HashSet<String> keepXml = new java.util.HashSet<String>();
            for (int i = 0; i < items.size(); i++) {
                ActivityStructureRegistry.ViewItem it = items.get(i);
                if (it == null) continue;
                String j = it.getJavaName();
                if (j != null && j.trim().length() > 0) {
                    j = j.trim();
                    if (!j.endsWith(".java")) j = j + ".java";
                    keepJava.add(j);
                }
                String x = it.getXmlName();
                if (x != null && x.trim().length() > 0) {
                    x = x.trim();
                    if (!x.endsWith(".xml")) x = x + ".xml";
                    keepXml.add(x);
                }
            }
            if (keepJava.isEmpty()) return;

            int removed = 0;

            // 1. mysc ka generated java package dir
            removed += deleteStaleJava(new File(projectPath + "app/src/main/java/" + packagePath + "/"),
                    keepJava, false);
            // 2. project data ka files/java (ECJ isko bhi compile karta hai)
            removed += deleteStaleJava(new File(basePath + "/.blacklogics/data/" + sc_id + "/files/java"),
                    keepJava, true);
            // 3. project data ka files/resource/layout
            removed += deleteStaleLayouts(new File(basePath + "/.blacklogics/data/" + sc_id
                    + "/files/resource/layout"), keepXml);
            // 4. mysc ka res/layout
            removed += deleteStaleLayouts(new File(projectPath + "app/src/main/res/layout"), keepXml);

            if (removed > 0) Log.d(TAG, "stale deleted screens removed: " + removed + " file(s)");
        } catch (Throwable t) {
            Log.e(TAG, "removeStaleScreens failed", t);
        }
    }

    private int deleteStaleJava(File dir, java.util.HashSet<String> keep, boolean recursive) {
        int count = 0;
        try {
            if (dir == null || !dir.exists()) return 0;
            File[] files = dir.listFiles();
            if (files == null) return 0;
            for (int i = 0; i < files.length; i++) {
                File f = files[i];
                if (f.isDirectory()) {
                    if (recursive) count += deleteStaleJava(f, keep, true);
                    continue;
                }
                String n = f.getName();
                if (!n.endsWith(".java")) continue;
                // sirf generated screen files; support classes (RequestNetwork etc.) chhodo
                if (!(n.endsWith("Activity.java") || n.endsWith("Fragment.java"))) continue;
                if (keep.contains(n)) continue;
                if (f.delete()) {
                    count++;
                    Log.d(TAG, "stale java removed: " + f.getAbsolutePath());
                }
            }
        } catch (Throwable t) {
            Log.e(TAG, "deleteStaleJava failed", t);
        }
        return count;
    }

    private int deleteStaleLayouts(File dir, java.util.HashSet<String> keepXml) {
        int count = 0;
        try {
            if (dir == null || !dir.exists() || keepXml == null || keepXml.isEmpty()) return 0;
            File[] files = dir.listFiles();
            if (files == null) return 0;
            for (int i = 0; i < files.length; i++) {
                File f = files[i];
                if (!f.isFile()) continue;
                String n = f.getName();
                if (!n.endsWith(".xml")) continue;
                if (keepXml.contains(n)) continue;
                if (f.delete()) {
                    count++;
                    Log.d(TAG, "stale layout removed: " + f.getAbsolutePath());
                }
            }
        } catch (Throwable t) {
            Log.e(TAG, "deleteStaleLayouts failed", t);
        }
        return count;
    }

    private void createDirectories() {
        String[] directories = {
                "app/",
                "app/src/",
                "app/src/main/",
                "app/src/main/java/" + packagePath + "/",
                "app/src/main/java/com/nexusteam/blacklogics/",
                "app/src/main/res/",
                "app/src/main/res/drawable/",
                "app/src/main/res/layout/",
                "app/src/main/res/values/",
                "app/src/main/res/values-v21/",
                "app/src/main/res/mipmap/",
                "app/src/main/res/mipmap-hdpi/",
                "app/src/main/assets/",
                "app/libs/",
                "gradle/"
        };

        for (String dir : directories) {
            File directory = new File(projectPath + dir);
            if (!directory.exists()) {
                directory.mkdirs();
            }
        }
    }

    private void extractManifest() {
        manifestManager.extractManifest(sc_id, projectPath + "app/src/main/");
    }

    private void extractJavaFiles() {
        try {
            File logicFile = new File(basePath + "/.blacklogics/data/" + sc_id + "/root_logic");
            if (logicFile.isFile() && logicFile.length() > 0) {
                // its own try: a damaged root_logic must not stop the support files below
                try {
                    complex.extractAllLogicsFromJson(logicFile.getAbsolutePath());
                } catch (Exception e) {
                    Log.e(TAG, "root_logic could not be parsed, continuing without it", e);
                }
            }

            extractComponentSupportFiles();

            String javaOutputPath = projectPath + "app/src/main/java/" + packagePathFs + File.separator;
            complex.extractAllJavaCodes(javaOutputPath);
        } catch (Exception e) {
            Log.e(TAG, "extractJavaFiles failed", e);
        }
    }

    private void extractComponentSupportFiles() {
        try {
            boolean usesRequestNetwork = false;
            boolean usesBluetoothConnect = false;
            boolean usesFirebaseCloudMessage = false;

            ActivityStructureRegistry activityRegistry = new ActivityStructureRegistry();
            activityRegistry.load(context, sc_id);

            List<ActivityStructureRegistry.ViewItem> activities = activityRegistry.getActivities();

            for (int i = 0; i < activities.size(); i++) {
                String activityName = activities.get(i).getJavaName();

                List<HashMap<String, String>> components =
                        ProjectLogicRepository.loadComponentLogic(activityName);
                if (components == null) continue;

                for (HashMap<String, String> comp : components) {
                    String type = comp.get("componentName");

                    if ("RequestNetwork".equals(type)) {
                        usesRequestNetwork = true;
                    } else if ("BluetoothConnect".equals(type)) {
                        usesBluetoothConnect = true;
                    } else if ("FirebaseCloudMessage".equals(type)
                            || "Cloud Message".equals(type)
                            || "FirebaseMessaging".equals(type)) {
                        usesFirebaseCloudMessage = true;
                    }
                }

                if (usesRequestNetwork && usesBluetoothConnect && usesFirebaseCloudMessage) {
                    break;
                }
            }

            String javaOutputPath = projectPath + "app/src/main/java/" + packagePathFs + File.separator;
            String blockRuntime   = projectPath + "app/src/main/java/com/nexusteam/blacklogics/" + File.separator;

            if (usesRequestNetwork) {
                writeGeneratedFile(javaOutputPath + "RequestNetwork.java", Lx.h(packageName));
                writeGeneratedFile(javaOutputPath + "RequestNetworkController.java", Lx.g(packageName));
            }

            if (usesBluetoothConnect) {
                writeGeneratedFile(javaOutputPath + "BluetoothConnect.java", Lx.b(packageName));
                writeGeneratedFile(javaOutputPath + "BluetoothController.java", Lx.c(packageName));
            }

            if (usesFirebaseCloudMessage) {
                writeGeneratedFile(javaOutputPath + "MyFirebaseMessagingService.java", Lx.k(packageName));
            }

        } catch (Exception e) {
            Log.e(TAG, "extractComponentSupportFiles failed", e);
        }
    }

    /**
     * BlockRuntime.java ab generate nahi hota (blocks inline plain Java hain). Purane project
     * folder me pada file delete kar dete hain, warna wo compile me confusion deta hai.
     */
    private void removeBlockRuntime() {
        String dir = projectPath + "app/src/main/java/com/nexusteam/blacklogics/" + File.separator;
        try {
            File old = new File(dir + "BlockRuntime.java");
            if (old.isFile() && old.delete()) {
                Log.d(TAG, "old BlockRuntime.java deleted from " + dir);
            }
        } catch (Throwable t) {
            Log.e(TAG, "BlockRuntime.java delete failed", t);
        }
    }

    /**
     * Writes file, creating parent dirs. Returns true on success.
     */
    private boolean writeGeneratedFile(String filePath, String content) {
        FileWriter writer = null;
        try {
            File file = new File(filePath);
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            writer = new FileWriter(file);
            writer.write(content);
            return true;
        } catch (IOException e) {
            Log.e(TAG, "writeGeneratedFile failed: " + filePath, e);
            return false;
        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    private void extractGradleFiles() {
        gradleManager.extractGradleFiles(sc_id, projectPath);
        gradleManager.extractGradleProperties(sc_id, projectPath);
        complex.extractGradleBuildConfig(projectPath + "app/");
        complex.extractGradleSettings(projectPath);
    }

    private void extractProGuardRules() {
        complex.extractProGuardRules(projectPath + "app/");
    }

    private void extractResources() {
        copyAssets();
        applyToolbarChromeFlag();
        resourceManager.extractResources(sc_id, projectPath + "app/src/main/res/");
        if ("include ':app'".equals(complex.getSettingsGradle())) {
            complex.settingsGradle(null);
        }
    }

    private void applyToolbarChromeFlag() {
        try {
            JavaCodeBuilder.setCurrentProject(sc_id, context);

            ActivityStructureRegistry activityRegistry = new ActivityStructureRegistry();
            activityRegistry.load(context, sc_id);

            List<ActivityStructureRegistry.ViewItem> activities = activityRegistry.getActivities();
            List<String> activityNames = new ArrayList<String>();
            if (activities != null) {
                for (int i = 0; i < activities.size(); i++) {
                    activityNames.add(activities.get(i).getJavaName());
                }
            }

            boolean hasChrome = JavaCodeBuilder.anyActivityHasCustomToolbarChrome(activityNames);
            resourceManager.setHasCustomToolbarChrome(hasChrome);
        } catch (Exception e) {
            Log.e(TAG, "applyToolbarChromeFlag failed", e);
        }
    }

    private void copyAssets() {
        String mipmapDir = projectPath + "app/src/main/res/mipmap/";
        String mipmapHdpiDir = projectPath + "app/src/main/res/mipmap-hdpi/";

        File mipmapFolder = new File(mipmapDir);
        if (!mipmapFolder.exists()) mipmapFolder.mkdirs();
        File mipmapHdpiFolder = new File(mipmapHdpiDir);
        if (!mipmapHdpiFolder.exists()) mipmapHdpiFolder.mkdirs();

        File destIcon      = new File(mipmapDir, "icon.png");
        File destIconHdpi  = new File(mipmapHdpiDir, "icon.png");
        boolean copied = false;

        // 1. User-picked icon
        File userIcon = new File(basePath + "/.blacklogics/resources/icons/" + sc_id + "/icon.png");
        if (userIcon.exists() && userIcon.length() > 0) {
            copied = copyFileSafe(userIcon, destIcon);
        }

        // 2. Bundled default icon
        if (!copied) {
            copied = copyAssetSafe("icon/icon.png", destIcon);
        }

        if (!copied) {
            if (destIcon.exists()) destIcon.delete();
            Log.w(TAG, "Icon copy failed! APK will use default icon.");
        } else {
            // Also drop into mipmap-hdpi for AAPT2 friendliness
            copyFileSafe(destIcon, destIconHdpi);
        }

        copyAssetSafe("icon/default_image.png", new File(mipmapDir, "default_image.png"));
    }

    private boolean copyFileSafe(File src, File dst) {
        InputStream in = null;
        OutputStream out = null;
        try {
            File parent = dst.getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();

            in = new FileInputStream(src);
            out = new FileOutputStream(dst);

            byte[] buf = new byte[8192];
            int len;
            boolean wrote = false;
            while ((len = in.read(buf)) > 0) {
                out.write(buf, 0, len);
                wrote = true;
            }
            out.flush();
            return wrote && dst.length() > 0;
        } catch (Exception e) {
            Log.e(TAG, "copyFileSafe failed: " + src + " -> " + dst, e);
            return false;
        } finally {
            closeQuietly(in);
            closeQuietly(out);
        }
    }

    private boolean copyAssetSafe(String assetName, File dst) {
        InputStream in = null;
        OutputStream out = null;
        try {
            File parent = dst.getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();

            in = context.getAssets().open(assetName);
            out = new FileOutputStream(dst);

            byte[] buf = new byte[8192];
            int len;
            boolean wrote = false;
            while ((len = in.read(buf)) > 0) {
                out.write(buf, 0, len);
                wrote = true;
            }
            out.flush();
            return wrote && dst.length() > 0;
        } catch (Exception e) {
            Log.e(TAG, "copyAssetSafe failed: " + assetName, e);
            return false;
        } finally {
            closeQuietly(in);
            closeQuietly(out);
        }
    }

    private static void closeQuietly(java.io.Closeable c) {
        if (c != null) {
            try { c.close(); } catch (IOException ignored) { }
        }
    }

    public void generateDebug() {
        String outputPath = projectPath + "app/src/main/java/" + packagePathFs + File.separator;

        FileExtractor extractor = new FileExtractor(context, packageName);
        extractor.extractAndReplace(outputPath);
    }
}