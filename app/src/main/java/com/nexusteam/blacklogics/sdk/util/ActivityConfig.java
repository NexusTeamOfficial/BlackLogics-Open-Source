package com.nexusteam.blacklogics.sdk.util;

import com.nexusteam.blacklogics.manager.ProjectConfigManager;
import com.nexusteam.blacklogics.generator.source.AndroidManifestGenerator;
import com.nexusteam.blacklogics.manager.GradleConfigManager;
import com.nexusteam.blacklogics.utils.FileUtil;
import android.content.Context;
import org.json.JSONObject;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;
import android.util.Base64;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.FileInputStream;

public class ActivityConfig {
    
    private Map<String, Object> activitiesConfig;
    private AndroidManifestGenerator manifestGenerator;
    private GradleConfigManager gradleConfig;
    private ProjectConfigManager projectConfig;
    private String currentScId;
    private Context currentContext;
    
    public ActivityConfig() {
        this.activitiesConfig = new HashMap<String, Object>();
        this.manifestGenerator = new AndroidManifestGenerator();
        this.gradleConfig = new GradleConfigManager();
        this.projectConfig = new ProjectConfigManager();
    }
    
    public void init(Context context, String sc_id) {
        this.currentContext = context;
        this.currentScId = sc_id;
        projectConfig.load(context, sc_id);
        gradleConfig.load(context, sc_id);
        manifestGenerator.load(context, sc_id);
        load(context, sc_id);
    }
    
    public ActivityConfig setActivityConfig(String activityName, 
                                           boolean statusBar,
                                           boolean toolbar, 
                                           boolean drawer,
                                           boolean fab,
                                           String type,
                                           String orientation,
                                           String layoutName) {
        
        Map<String, Object> config = new HashMap<String, Object>();
        config.put("statusBar", Boolean.valueOf(statusBar));
        config.put("toolbar", Boolean.valueOf(toolbar));
        config.put("drawer", Boolean.valueOf(drawer));
        config.put("fab", Boolean.valueOf(fab));
        config.put("type", type);
        config.put("orientation", orientation);
        config.put("layoutName", layoutName);
        config.put("lastModified", Long.valueOf(System.currentTimeMillis()));
        config.put("androidX", Boolean.valueOf(isAndroidXEnabled()));
        
        setupManifestAttributes(activityName, config);
        
        activitiesConfig.put(normalizeActivityName(activityName), config);
        return this;
    }
    
    private void setupManifestAttributes(String activityName, Map<String, Object> config) {
        String fullActivityName = getFullActivityName(activityName, (String) config.get("type"));
        Map<String, String> attrs = new HashMap<String, String>();
        
        String theme = resolveTheme(
            ((Boolean) config.get("toolbar")).booleanValue(),
            ((Boolean) config.get("statusBar")).booleanValue(),
            ((Boolean) config.get("androidX")).booleanValue()
        );
        attrs.put("theme", "@style/" + theme);
        
        attrs.put("configChanges", "orientation|keyboardHidden|screenSize");
        
        attrs.put("windowSoftInputMode", "adjustResize");
        
        String orientation = (String) config.get("orientation");
        if (!"Both".equals(orientation)) {
            if ("Portrait".equals(orientation)) {
                attrs.put("screenOrientation", "portrait");
            } else {
                attrs.put("screenOrientation", "landscape");
            }
        }
        
        if (isLauncherActivity(activityName)) {
            attrs.put("exported", "true");
            manifestGenerator.addLauncherActivity(fullActivityName);
        } else {
            if (isExported(activityName)) {
                attrs.put("exported", "true");
            } else {
                attrs.put("exported", "false");
            }
        }
        
        String parentActivity = getParentActivity(activityName);
        if (parentActivity != null) {
            attrs.put("parentActivityName", parentActivity);
        }
        
         manifestGenerator.addActivity(fullActivityName, attrs);
        
        if (((Boolean) config.get("drawer")).booleanValue()) {
            setupDrawerDependencies();
        }
        
        if (((Boolean) config.get("fab")).booleanValue()) {
            setupFabDependencies();
        }
    }
    
    private String getFullActivityName(String activityName, String type) {
        String suffix = "";
        if ("Fragment".equals(type)) {
            suffix = "FragmentActivity";
        } else if ("DialogFragment".equals(type)) {
            suffix = "DialogFragment";
        } else {
            suffix = "Activity";
        }
        
        String baseName = activityName;
        String[] knownSuffixes = { "FragmentActivity", "DialogFragment", "Activity" };
        for (String known : knownSuffixes) {
            if (baseName.endsWith(known)) {
                baseName = baseName.substring(0, baseName.length() - known.length());
                break;
            }
        }
        
        return "." + baseName + suffix;
    }

    private String normalizeActivityName(String activityName) {
        if (activityName == null) return null;
        String name = activityName.trim();
        if (name.endsWith(".java")) {
            name = name.substring(0, name.length() - 5);
        }
        if (name.endsWith(".xml")) {
            name = name.substring(0, name.length() - 4);
        }
        String[] suffixes = { "FragmentActivity", "DialogFragment", "Activity" };
        for (String suffix : suffixes) {
            if (name.length() > suffix.length() && name.endsWith(suffix)) {
                name = name.substring(0, name.length() - suffix.length());
                break;
            }
        }
        return name;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> resolveActivityConfig(String activityName) {
        if (activityName == null || activitiesConfig == null || activitiesConfig.isEmpty()) {
            return null;
        }
        String norm = normalizeActivityName(activityName);
        Object hit = activitiesConfig.get(norm);
        if (hit instanceof Map) return (Map<String, Object>) hit;
        String raw = activityName.trim();
        hit = activitiesConfig.get(raw);
        if (hit instanceof Map) return (Map<String, Object>) hit;
        String normLower = norm != null ? norm.toLowerCase() : "";
        for (Map.Entry<String, Object> e : activitiesConfig.entrySet()) {
            if (e.getKey() == null) continue;
            String k = e.getKey();
            String kn = normalizeActivityName(k);
            if (norm != null && (norm.equals(k) || norm.equals(kn)
                    || normLower.equals(k.toLowerCase())
                    || (kn != null && normLower.equals(kn.toLowerCase())))) {
                if (e.getValue() instanceof Map) return (Map<String, Object>) e.getValue();
            }
        }
        for (Map.Entry<String, Object> e : activitiesConfig.entrySet()) {
            if (!(e.getValue() instanceof Map)) continue;
            Map<String, Object> cfg = (Map<String, Object>) e.getValue();
            Object ln = cfg.get("layoutName");
            if (ln != null && norm != null
                    && norm.equalsIgnoreCase(String.valueOf(ln).replace(".xml", ""))) {
                return cfg;
            }
        }
        return null;
    }

    private static boolean readBool(Map<String, Object> config, String key, boolean def) {
        if (config == null) return def;
        Object v = config.get(key);
        if (v == null) return def;
        if (v instanceof Boolean) return ((Boolean) v).booleanValue();
        if (v instanceof Number) return ((Number) v).intValue() != 0;
        String s = String.valueOf(v).trim();
        if ("true".equalsIgnoreCase(s) || "1".equals(s) || "yes".equalsIgnoreCase(s)) return true;
        if ("false".equalsIgnoreCase(s) || "0".equals(s) || "no".equalsIgnoreCase(s)) return false;
        return def;
    }
    
    private String resolveTheme(boolean toolbar, boolean statusBar, boolean androidx) {
        if (androidx) {
            if (toolbar && statusBar) return "Theme.MaterialComponents.DayNight.NoActionBar";
            if (toolbar) return "Theme.MaterialComponents.DayNight.NoActionBar.Fullscreen";
            if (statusBar) return "Theme.MaterialComponents.DayNight.NoActionBar.Transparent";
            return "Theme.MaterialComponents.DayNight.NoActionBar.Fullscreen";
        } else {
            if (toolbar && statusBar) return "AppTheme";
            if (toolbar) return "AppTheme.NoStatusBar";
            if (statusBar) return "AppTheme.NoActionBar";
            return "AppTheme.FullScreen";
        }
    }
    
    private void setupDrawerDependencies() {
        if (isAndroidXEnabled()) {
            gradleConfig.addDependency(
                "implementation 'com.google.android.material:material:1.3.0'"
            );
            manifestGenerator.addActivity(
                "androidx.drawerlayout.widget.DrawerLayout",
                new HashMap<String, String>()
            );
        } else {
            gradleConfig.addDependency(
                "implementation 'androidx.drawerlayout:drawerlayout:1.2.0'"
            );
        }
    }
    
    private void setupFabDependencies() {
        if (isAndroidXEnabled()) {
            gradleConfig.addDependency(
                "implementation 'com.google.android.material:material:1.3.0'"
            );
        }
    }
    
    private boolean isAndroidXEnabled() {
        try {
            return manifestGenerator.isUseAndroidX();
        } catch (Exception e) {
            return false;
        }
    }
    
    public boolean getAndroidXEnabled() {
        return isAndroidXEnabled();
    }
    
    private boolean isLauncherActivity(String activityName) {
        try {
            Map<String, Object> mainConfig = (Map<String, Object>) activitiesConfig.get("main");
            if (mainConfig != null) {
                String launcher = (String) mainConfig.get("launcher");
                return launcher != null && launcher.equals(activityName);
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }
    
    private boolean isExported(String activityName) {
        Map<String, Object> config = getActivityConfig(activityName);
        if (config != null && config.get("exported") != null) {
            return ((Boolean) config.get("exported")).booleanValue();
        }
        return false;
    }
    
    private String getParentActivity(String activityName) {
        Map<String, Object> config = getActivityConfig(activityName);
        if (config != null) {
            return (String) config.get("parentActivity");
        }
        return null;
    }
    
    public void setLauncherActivity(String activityName) {
        Map<String, Object> mainConfig = new HashMap<String, Object>();
        mainConfig.put("launcher", activityName);
        activitiesConfig.put("main", mainConfig);
        
        Map<String, Object> activity = getActivityConfig(activityName);
        if (activity != null) {
            String type = (String) activity.get("type");
            String fullName = getFullActivityName(activityName, type);
            manifestGenerator.addLauncherActivity(fullName);
        }
    }
    
    public void updateActivityTheme(String activityName) {
        Map<String, Object> config = getActivityConfig(activityName);
        if (config != null) {
            String theme = resolveTheme(
                ((Boolean) config.get("toolbar")).booleanValue(),
                ((Boolean) config.get("statusBar")).booleanValue(),
                isAndroidXEnabled()
            );
            
            String type = (String) config.get("type");
            String fullName = getFullActivityName(activityName, type);
            
            Map<String, String> attrs = new HashMap<String, String>();
            attrs.put("theme", "@style/" + theme);
            manifestGenerator.addActivity(fullName, attrs);
        }
    }
    
    public String generateStyles() {
        StringBuilder styles = new StringBuilder();
        styles.append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n");
        styles.append("<resources>\n\n");
        
        boolean androidx = isAndroidXEnabled();
        String parent = androidx ? 
            "Theme.MaterialComponents.DayNight" : 
            "android:Theme.Material.Light.DarkActionBar";
        
        styles.append("    <style name=\"AppTheme\" parent=\"" + parent + "\">\n");
        styles.append("        <item name=\"colorPrimary\">@color/colorPrimary</item>\n");
        styles.append("        <item name=\"colorPrimaryDark\">@color/colorPrimaryDark</item>\n");
        styles.append("        <item name=\"colorAccent\">@color/colorAccent</item>\n");
        styles.append("    </style>\n\n");
        
        String actionBarAttrPrefix = androidx ? "" : "android:";
        styles.append("    <style name=\"AppTheme.NoActionBar\" parent=\"AppTheme\">\n");
        styles.append("        <item name=\"" + actionBarAttrPrefix + "windowActionBar\">false</item>\n");
        styles.append("        <item name=\"" + actionBarAttrPrefix + "windowNoTitle\">true</item>\n");
        styles.append("    </style>\n\n");
        
        styles.append("    <style name=\"AppTheme.NoStatusBar\" parent=\"AppTheme\">\n");
        styles.append("        <item name=\"android:windowFullscreen\">true</item>\n");
        styles.append("    </style>\n\n");
        
        styles.append("    <style name=\"AppTheme.FullScreen\" parent=\"AppTheme.NoActionBar\">\n");
        styles.append("        <item name=\"android:windowFullscreen\">true</item>\n");
        styles.append("        <item name=\"android:windowContentOverlay\">@null</item>\n");
        styles.append("    </style>\n\n");
        
        if (androidx) {
            styles.append("    <style name=\"Theme.MaterialComponents.DayNight.NoActionBar.Fullscreen\" parent=\"Theme.MaterialComponents.DayNight.NoActionBar\">\n");
            styles.append("        <item name=\"android:windowFullscreen\">true</item>\n");
            styles.append("    </style>\n\n");
            
            styles.append("    <style name=\"Theme.MaterialComponents.DayNight.NoActionBar.Transparent\" parent=\"Theme.MaterialComponents.DayNight.NoActionBar\">\n");
            styles.append("        <item name=\"android:windowIsTranslucent\">true</item>\n");
            styles.append("        <item name=\"android:windowBackground\">@android:color/transparent</item>\n");
            styles.append("    </style>\n");
        }
        
        styles.append("</resources>");
        return styles.toString();
    }
    
    
    public Map<String, Object> getActivityConfig(String activityName) {
        return resolveActivityConfig(activityName);
    }
    
    public Map<String, Object> getAllActivitiesConfig() {
        return activitiesConfig;
    }
    
    public boolean hasActivity(String activityName) {
        return activitiesConfig.containsKey(normalizeActivityName(activityName));
    }
    
    public ActivityConfig removeActivity(String activityName) {
        activitiesConfig.remove(normalizeActivityName(activityName));
        return this;
    }
    
    public String getActivityType(String activityName) {
        Map<String, Object> config = getActivityConfig(activityName);
        if (config != null && config.get("type") != null) {
            return (String) config.get("type");
        }
        return "Activity";
    }
    
    public String getActivityLayout(String activityName) {
        Map<String, Object> config = getActivityConfig(activityName);
        if (config != null && config.get("layoutName") != null) {
            return (String) config.get("layoutName");
        }
        return null;
    }
    
    public boolean hasToolbar(String activityName) {
        return readBool(getActivityConfig(activityName), "toolbar", true);
    }
    
    public boolean hasFab(String activityName) {
        return readBool(getActivityConfig(activityName), "fab", false);
    }
    
    public boolean hasDrawer(String activityName) {
        return readBool(getActivityConfig(activityName), "drawer", false);
    }
    
    public boolean hasStatusBar(String activityName) {
        return readBool(getActivityConfig(activityName), "statusBar", true);
    }
    
    public String getOrientation(String activityName) {
        Map<String, Object> config = getActivityConfig(activityName);
        if (config != null && config.get("orientation") != null) {
            return (String) config.get("orientation");
        }
        return "Both";
    }
    
    public Set<String> getActivityNames() {
        return activitiesConfig.keySet();
    }
    
    public int getActivityCount() {
        return activitiesConfig.size();
    }
    
    public void clear() {
        activitiesConfig.clear();
    }
    
    
    public void save(Context context, String sc_id) {
        try {
            File dir = new File(FileUtil.getExternalStorageDir() + "/.blacklogics/data/" + sc_id);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            
            File file = new File(dir, "logic");
            JSONObject json;
            
            if (file.exists()) {
                String content = readFile(file);
                json = new JSONObject(content);
            } else {
                json = new JSONObject();
            }
            
            String configJson = new Gson().toJson(activitiesConfig);
            String base64 = Base64.encodeToString(configJson.getBytes(StandardCharsets.UTF_8), Base64.DEFAULT);
            json.put("activities_config", base64);
            
            writeFile(file, json.toString());
            
            manifestGenerator.save(context, sc_id);
            
            gradleConfig.save(context, sc_id);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public void load(Context context, String sc_id) {
        try {
            File dir = new File(FileUtil.getExternalStorageDir() + "/.blacklogics/data/" + sc_id);
            File file = new File(dir, "logic");
            
            if (file.exists()) {
                String content = readFile(file);
                JSONObject json = new JSONObject(content);
                
                if (json.has("activities_config")) {
                    String base64 = json.getString("activities_config");
                    byte[] decoded = Base64.decode(base64, Base64.DEFAULT);
                    String configJson = new String(decoded, StandardCharsets.UTF_8);
                    
                    activitiesConfig = new Gson().fromJson(configJson, 
                        new TypeToken<Map<String, Object>>(){}.getType());
                    
                    if (activitiesConfig == null) {
                        activitiesConfig = new HashMap<String, Object>();
                    }
                }
            }
            
            manifestGenerator.load(context, sc_id);
            gradleConfig.load(context, sc_id);
            
        } catch (Exception e) {
            e.printStackTrace();
            activitiesConfig = new HashMap<String, Object>();
        }
    }
    
    public void extractAll(String sc_id, String outputPath) {
        manifestGenerator.extractManifest(sc_id, outputPath);
        
        try {
            File valuesDir = new File(outputPath + "/res/values");
            if (!valuesDir.exists()) {
                valuesDir.mkdirs();
            }
            
            File stylesFile = new File(valuesDir, "styles.xml");
            writeFile(stylesFile, generateStyles());
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        gradleConfig.extractGradleFiles(sc_id, outputPath);
    }
    
    
    private String readFile(File file) throws IOException {
        FileInputStream fis = new FileInputStream(file);
        byte[] data = new byte[(int) file.length()];
        fis.read(data);
        fis.close();
        return new String(data, StandardCharsets.UTF_8);
    }
    
    private void writeFile(File file, String content) throws IOException {
        FileOutputStream fos = new FileOutputStream(file);
        fos.write(content.getBytes(StandardCharsets.UTF_8));
        fos.close();
    }
    
    public String exportAsJson() {
        return new Gson().toJson(activitiesConfig);
    }
    
    public void importFromJson(String json) {
        try {
            activitiesConfig = new Gson().fromJson(json, 
                new TypeToken<Map<String, Object>>(){}.getType());
            if (activitiesConfig == null) {
                activitiesConfig = new HashMap<String, Object>();
            }
        } catch (Exception e) {
            e.printStackTrace();
            activitiesConfig = new HashMap<String, Object>();
        }
    }
    
    public List<String> getActivitiesByType(String type) {
        List<String> result = new ArrayList<String>();
        for (Map.Entry<String, Object> entry : activitiesConfig.entrySet()) {
            Map<String, Object> config = (Map<String, Object>) entry.getValue();
            if (config != null) {
                String configType = (String) config.get("type");
                if (type.equals(configType)) {
                    result.add(entry.getKey());
                }
            }
        }
        return result;
    }
    
    public boolean isValidActivity(String activityName) {
        Map<String, Object> config = getActivityConfig(activityName);
        if (config == null) return false;
        
        return config.containsKey("type") && 
               config.containsKey("layoutName") &&
               config.containsKey("statusBar") &&
               config.containsKey("toolbar");
    }
}