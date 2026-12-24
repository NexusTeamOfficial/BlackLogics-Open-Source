package com.nexusteam.internal.manager;

import android.text.TextUtils;

import com.nexusteam.internal.beans.ComponentBean;
import com.nexusteam.blacklogics.R;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Built-in + custom component manager.
 * Same role as Sketchware Pro ComponentsHandler for custom components.
 *
 * component.json:
 *   /storage/emulated/0/.blacklogics/system/component.json
 *
 * Static API (used by ComponentBean):
 *   id, typeName, name, icon, docs, description, getBuildClassById,
 *   extraVar, defineExtraVar, getImports, add
 */
public class ComponentManager {

    private static ComponentManager instance;
    private final List<ComponentBean> defaultComponents = new ArrayList<ComponentBean>();
    private final List<ComponentBean> customComponents = new ArrayList<ComponentBean>();
    private static final String COMPONENT_JSON_PATH =
            "/storage/emulated/0/.blacklogics/system/component.json";
    private final Gson gson = new Gson();

    private ComponentManager() {
        loadDefaultComponents();
        loadCustomComponentsFromJson();
    }

    public static ComponentManager getInstance() {
        if (instance == null) {
            instance = new ComponentManager();
        }
        return instance;
    }

    // ========== SWP ComponentsHandler-style STATIC API ==========

    public static int id(String typeName) {
        if (typeName == null) return -1;
        if ("AsyncTask".equals(typeName)) return ComponentBean.COMPONENT_TYPE_ASYNC_TASK;
        return getInstance().findCustomTypeByTypeName(typeName);
    }

    public static String typeName(int type) {
        if (type == ComponentBean.COMPONENT_TYPE_ASYNC_TASK) return "AsyncTask";
        ComponentBean c = getInstance().getComponentByType(type);
        if (c != null) {
            if (c.typeName != null && !c.typeName.isEmpty()) return c.typeName;
            if (c.name != null && !c.name.isEmpty()) return c.name;
        }
        return "";
    }

    public static String name(int type) {
        if (type == ComponentBean.COMPONENT_TYPE_ASYNC_TASK) return "AsyncTask";
        ComponentBean c = getInstance().getComponentByType(type);
        if (c != null && c.name != null && !c.name.isEmpty()) return c.name;
        return "component";
    }

    public static int icon(int type) {
        if (type == ComponentBean.COMPONENT_TYPE_ASYNC_TASK) return R.drawable.widget_timer;
        ComponentBean c = getInstance().getComponentByType(type);
        if (c != null && c.icon != null && !c.icon.isEmpty()) {
            try {
                return Integer.parseInt(c.icon);
            } catch (NumberFormatException ignored) {
            }
        }
        return R.drawable.widget_module;
    }

    public static String docs(int type) {
        if (type == ComponentBean.COMPONENT_TYPE_ASYNC_TASK) return "";
        ComponentBean c = getInstance().getComponentByType(type);
        if (c != null && c.url != null) return c.url;
        return "";
    }

    public static String description(int type) {
        ComponentBean c = getInstance().getComponentByType(type);
        if (c != null && c.description != null) return c.description;
        return "new component";
    }

    public static String getBuildClassById(int type) {
        if (type == ComponentBean.COMPONENT_TYPE_ASYNC_TASK) return "AsyncTask";
        ComponentBean c = getInstance().getComponentByType(type);
        if (c != null) {
            if (c.buildClass != null && !c.buildClass.isEmpty()) return c.buildClass;
            if (c.className != null && !c.className.isEmpty()) return c.className;
            if (c.typeName != null && !c.typeName.isEmpty()) return c.typeName;
        }
        return "";
    }

    /** Field injection. Placeholders: ###, $name, $Name, $NAME */
    public static String extraVar(String typeName, String existingCode, String varName) {
        ComponentBean c = getInstance().findCustomByTypeName(typeName);
        if (c == null || TextUtils.isEmpty(c.additionalVar)) return existingCode;
        String add = c.additionalVar
                .replace("###", varName)
                .replace("$name", varName)
                .replace("$Name", capitalize(varName))
                .replace("$NAME", varName.toUpperCase());
        return existingCode + "\r\n" + add;
    }

    public static String defineExtraVar(String typeName, String varName) {
        ComponentBean c = getInstance().findCustomByTypeName(typeName);
        if (c == null || TextUtils.isEmpty(c.defineAdditionalVar)) return "";
        return c.defineAdditionalVar
                .replace("###", varName)
                .replace("$name", varName)
                .replace("$Name", capitalize(varName))
                .replace("$NAME", varName.toUpperCase());
    }

    public static void getImports(String typeName, ArrayList<String> out) {
        ComponentBean c = getInstance().findCustomByTypeName(typeName);
        if (c == null || TextUtils.isEmpty(c.imports)) return;
        out.addAll(Arrays.asList(c.imports.split("\n")));
    }

    /** Add AsyncTask + customs into Add-Component list */
    public static void add(ArrayList<ComponentBean> list) {
        list.add(new ComponentBean(ComponentBean.COMPONENT_TYPE_ASYNC_TASK));
        for (ComponentBean c : getInstance().customComponents) {
            list.add(new ComponentBean(c.type));
        }
    }

    public static void refreshCachedCustomComponents() {
        getInstance().loadCustomComponentsFromJson();
    }

    private static String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    // ========== Instance ==========

    private void loadDefaultComponents() {
        defaultComponents.clear();
        addDefault(ComponentBean.COMPONENT_TYPE_INTENT, "Intent", "Intent component for navigation", R.drawable.widget_intent);
        addDefault(ComponentBean.COMPONENT_TYPE_SHAREDPREF, "SharedPreferences", "Store data locally", R.drawable.widget_shared_preference);
        addDefault(ComponentBean.COMPONENT_TYPE_CALENDAR, "Calendar", "Calendar events", R.drawable.widget_calendar);
        addDefault(ComponentBean.COMPONENT_TYPE_VIBRATOR, "Vibrator", "Vibration control", R.drawable.widget_vibrator);
        addDefault(ComponentBean.COMPONENT_TYPE_TIMERTASK, "Timer", "Timer tasks", R.drawable.widget_timer);
        addDefault(ComponentBean.COMPONENT_TYPE_FIREBASE, "Firebase DB", "Firebase database", R.drawable.widget_firebase);
        addDefault(ComponentBean.COMPONENT_TYPE_DIALOG, "Dialog", "Alert dialogs", R.drawable.widget_alertdialog);
        addDefault(ComponentBean.COMPONENT_TYPE_MEDIAPLAYER, "MediaPlayer", "Play audio/video", R.drawable.widget_mediaplayer);
        addDefault(ComponentBean.COMPONENT_TYPE_SOUNDPOOL, "SoundPool", "Sound effects", R.drawable.widget_soundpool);
        addDefault(ComponentBean.COMPONENT_TYPE_OBJECTANIMATOR, "ObjectAnimator", "Animate objects", R.drawable.widget_objectanimator);
        addDefault(ComponentBean.COMPONENT_TYPE_GYROSCOPE, "Gyroscope", "Gyroscope sensor", R.drawable.widget_gyroscope);
        addDefault(ComponentBean.COMPONENT_TYPE_FIREBASE_AUTH, "Firebase Auth", "Firebase authentication", R.drawable.widget_firebase);
        addDefault(ComponentBean.COMPONENT_TYPE_INTERSTITIAL_AD, "Interstitial Ad", "Full screen ads", R.drawable.widget_admob);
        addDefault(ComponentBean.COMPONENT_TYPE_FIREBASE_STORAGE, "Firebase Storage", "Firebase storage", R.drawable.widget_firebase);
        addDefault(ComponentBean.COMPONENT_TYPE_CAMERA, "Camera", "Camera capture", R.drawable.widget_camera);
        addDefault(ComponentBean.COMPONENT_TYPE_FILE_PICKER, "FilePicker", "Pick files", R.drawable.widget_file);
        addDefault(ComponentBean.COMPONENT_TYPE_REQUEST_NETWORK, "RequestNetwork", "Network requests", R.drawable.widget_network_request);
        addDefault(ComponentBean.COMPONENT_TYPE_TEXT_TO_SPEECH, "TextToSpeech", "Text to speech", R.drawable.widget_text_to_speech);
        addDefault(ComponentBean.COMPONENT_TYPE_SPEECH_TO_TEXT, "SpeechToText", "Speech to text", R.drawable.widget_speech_to_text);
        addDefault(ComponentBean.COMPONENT_TYPE_BLUETOOTH_CONNECT, "BluetoothConnect", "Bluetooth connection", R.drawable.widget_bluetooth);
        addDefault(ComponentBean.COMPONENT_TYPE_LOCATION_MANAGER, "LocationManager", "Location services", R.drawable.widget_location);
        addDefault(ComponentBean.COMPONENT_TYPE_REWARDED_VIDEO_AD, "RewardedVideoAd", "Rewarded video ads", R.drawable.widget_admob);
        addDefault(ComponentBean.COMPONENT_TYPE_PROGRESS_DIALOG, "ProgressDialog", "Progress dialog", R.drawable.widget_module);
        addDefault(ComponentBean.COMPONENT_TYPE_DATE_PICKER_DIALOG, "DatePickerDialog", "Date picker dialog", R.drawable.widget_calendar);
        addDefault(ComponentBean.COMPONENT_TYPE_TIME_PICKER_DIALOG, "TimePickerDialog", "Time picker dialog", R.drawable.widget_timer);
        addDefault(ComponentBean.COMPONENT_TYPE_NOTIFICATION, "Notification", "System notifications", R.drawable.widget_module);
        addDefault(ComponentBean.COMPONENT_TYPE_FRAGMENT_ADAPTER, "FragmentAdapter", "FragmentStatePagerAdapter for ViewPager", R.drawable.widget_module);
        addDefault(ComponentBean.COMPONENT_TYPE_FIREBASE_AUTH_PHONE, "PhoneAuth", "Firebase Phone Auth", R.drawable.widget_firebase);
        addDefault(ComponentBean.COMPONENT_TYPE_FIREBASE_CLOUD_MESSAGE, "Cloud Message", "Firebase Cloud Messaging", R.drawable.widget_firebase);
        addDefault(ComponentBean.COMPONENT_TYPE_FIREBASE_AUTH_GOOGLE_LOGIN, "Google Login", "Firebase Google Login", R.drawable.widget_firebase);
        addDefault(ComponentBean.COMPONENT_TYPE_ASYNC_TASK, "AsyncTask", "Background task execution", R.drawable.widget_timer);
    }

    private void addDefault(int type, String name, String desc, int iconRes) {
        ComponentBean c = new ComponentBean(type, String.valueOf(type));
        c.name = name;
        c.description = desc;
        c.icon = String.valueOf(iconRes);
        c.typeName = ComponentBean.getComponentTypeName(type);
        defaultComponents.add(c);
    }

    public void loadCustomComponentsFromJson() {
        customComponents.clear();
        File jsonFile = new File(COMPONENT_JSON_PATH);
        if (!jsonFile.exists()) return;

        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new InputStreamReader(new FileInputStream(jsonFile), "UTF-8"));
            JsonArray jsonArray = new JsonParser().parse(reader).getAsJsonArray();
            int fallbackBase = 100;

            for (int i = 0; i < jsonArray.size(); i++) {
                JsonObject obj = jsonArray.get(i).getAsJsonObject();
                ComponentBean c = new ComponentBean();

                int jsonId = -1;
                try {
                    String idStr = getJsonString(obj, "id", "");
                    if (!idStr.isEmpty()) jsonId = Integer.parseInt(idStr);
                } catch (NumberFormatException ignored) {
                }

                boolean usable = jsonId > 0 && !ComponentBean.isBuiltIn(jsonId);
                if (usable) {
                    for (ComponentBean other : customComponents) {
                        if (other.type == jsonId) {
                            usable = false;
                            break;
                        }
                    }
                }
                c.type = usable ? jsonId : (fallbackBase + i);

                c.componentId = getJsonString(obj, "id", String.valueOf(c.type));
                c.name = getJsonString(obj, "name", "Unknown");
                c.param1 = c.name;
                c.description = getJsonString(obj, "description", "");
                c.param2 = c.description;
                c.imports = getJsonString(obj, "imports", "");
                c.additionalVar = getJsonString(obj, "additionalVar", "");
                c.defineAdditionalVar = getJsonString(obj, "defineAdditionalVar", "");
                c.icon = getJsonString(obj, "icon", String.valueOf(R.drawable.widget_module));
                c.typeName = getJsonString(obj, "typeName", "");
                // same hijack, one level earlier: fix the entry itself so nothing downstream sees it
                if (isBuiltInTypeName(c.typeName)) {
                    String fixed = (c.className != null && c.className.length() > 0) ? c.className : c.name;
                    fixed = toJavaIdentifier(fixed);
                    android.util.Log.w("ComponentManager", "component '" + c.name + "' declares the built-in"
                            + " typeName '" + c.typeName + "', using '" + fixed + "' instead");
                    c.typeName = fixed;
                }
                // "class":"Text Encryptor" produced "private Text Encryptor x;" - not Java
                if (c.className != null && c.className.length() > 0) {
                    String safe = toJavaIdentifier(c.className);
                    if (!safe.equals(c.className)) {
                        android.util.Log.w("ComponentManager", "component '" + c.name + "' has an invalid class"
                                + " name '" + c.className + "', using '" + safe + "'");
                        c.className = safe;
                    }
                }
                c.className = getJsonString(obj, "class", "");
                c.buildClass = getJsonString(obj, "buildClass", "");
                c.url = getJsonString(obj, "url", "");

                if (obj.has("properties") && !obj.get("properties").isJsonNull()) {
                    try {
                        c.properties = parseJsonObject(obj.getAsJsonObject("properties"));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                StringBuilder p3 = new StringBuilder();
                if (c.imports != null && !c.imports.isEmpty()) p3.append(c.imports);
                p3.append("||");
                if (c.additionalVar != null && !c.additionalVar.isEmpty()) p3.append(c.additionalVar);
                c.param3 = p3.toString();

                customComponents.add(c);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (reader != null) {
                try { reader.close(); } catch (Exception ignored) {}
            }
        }
    }

    private int findCustomTypeByTypeName(String typeName) {
        // A custom component must never answer for a built-in class name: an entry like
        // {"id":40,"name":"SuperUser","typeName":"Intent"} made every lookup of "Intent" return
        // SuperUser, so a plain Intent component was generated as
        // "private SuperUser xd = new Intent();" - which cannot compile.
        if (isBuiltInTypeName(typeName)) return -1;
        for (ComponentBean c : customComponents) {
            if (typeName.equals(c.typeName) || typeName.equals(c.name)) return c.type;
        }
        return -1;
    }

    private ComponentBean findCustomByTypeName(String typeName) {
        if (isBuiltInTypeName(typeName)) return null;
        for (ComponentBean c : customComponents) {
            if (typeName.equals(c.typeName) || typeName.equals(c.name)) return c;
        }
        return null;
    }

    /** Drops everything Java does not allow in a class name ("Text Encryptor" -> "TextEncryptor"). */
    private static String toJavaIdentifier(String raw) {
        if (raw == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < raw.length(); i++) {
            char ch = raw.charAt(i);
            if (Character.isLetterOrDigit(ch) || ch == '_' || ch == '$') sb.append(ch);
        }
        if (sb.length() == 0) return "";
        if (Character.isDigit(sb.charAt(0))) sb.insert(0, '_');
        return sb.toString();
    }

    /** Class names of the built-in components (Intent, Timer, Dialog ...), cached once. */
    private static java.util.HashSet<String> builtInTypeNames;

    public static boolean isBuiltInTypeName(String name) {
        if (name == null || name.length() == 0) return false;
        if (builtInTypeNames == null) {
            java.util.HashSet<String> set = new java.util.HashSet<String>();
            // exactly the class names the code generator uses for the built-in ids
            for (int t = 1; t <= 31; t++) {
                if (t == 29) continue;
                try {
                    String cls = com.nexusteam.internal.ev.a(t);
                    if (cls != null && cls.length() > 0) set.add(cls);
                } catch (Throwable ignored) {
                }
            }
            set.add("AsyncTask");
            builtInTypeNames = set;
        }
        return builtInTypeNames.contains(name.trim());
    }

    public ComponentBean getComponentByType(int type) {
        if (ComponentBean.isBuiltIn(type)) {
            for (ComponentBean c : defaultComponents) {
                if (c.type == type) return c;
            }
        } else {
            for (ComponentBean c : customComponents) {
                if (c.type == type) return createSafeCopy(c);
            }
        }
        return null;
    }

    public ComponentBean getComponentById(String componentId) {
        if (componentId == null) return null;
        for (ComponentBean c : defaultComponents) {
            if (componentId.equals(c.componentId)) return c;
        }
        for (ComponentBean c : customComponents) {
            if (componentId.equals(c.componentId)) return createSafeCopy(c);
        }
        return null;
    }

    public List<ComponentBean> getAllComponents() {
        List<ComponentBean> all = new ArrayList<ComponentBean>();
        all.addAll(defaultComponents);
        for (ComponentBean c : customComponents) all.add(createSafeCopy(c));
        return all;
    }

    public List<ComponentBean> getDefaultComponents() {
        return new ArrayList<ComponentBean>(defaultComponents);
    }

    public List<ComponentBean> getCustomComponents() {
        List<ComponentBean> copy = new ArrayList<ComponentBean>();
        for (ComponentBean c : customComponents) copy.add(createSafeCopy(c));
        return copy;
    }

    public void refreshCustomComponents() {
        loadCustomComponentsFromJson();
    }

    private ComponentBean createSafeCopy(ComponentBean o) {
        ComponentBean c = new ComponentBean();
        c.type = o.type;
        c.componentId = o.componentId;
        c.name = o.name;
        c.param1 = o.param1;
        c.description = o.description;
        c.param2 = o.param2;
        c.imports = o.imports;
        c.additionalVar = o.additionalVar;
        c.defineAdditionalVar = o.defineAdditionalVar;
        c.icon = o.icon;
        c.typeName = o.typeName;
        c.className = o.className;
        c.buildClass = o.buildClass;
        c.url = o.url;
        c.param3 = o.param3;
        if (o.properties != null) {
            Map<String, Object> m = new HashMap<String, Object>();
            copyMap(o.properties, m);
            c.properties = m;
        }
        if (o.events != null) c.events = new ArrayList<String>(o.events);
        return c;
    }

    private void copyMap(Map<String, Object> src, Map<String, Object> dst) {
        if (src == null) return;
        for (Map.Entry<String, Object> e : src.entrySet()) {
            Object v = e.getValue();
            if (v instanceof Map) {
                Map<String, Object> n = new HashMap<String, Object>();
                copyMap((Map<String, Object>) v, n);
                dst.put(e.getKey(), n);
            } else if (v instanceof List) {
                List<Object> list = new ArrayList<Object>();
                for (Object item : (List<?>) v) {
                    if (item instanceof Map) {
                        Map<String, Object> n = new HashMap<String, Object>();
                        copyMap((Map<String, Object>) item, n);
                        list.add(n);
                    } else list.add(item);
                }
                dst.put(e.getKey(), list);
            } else {
                dst.put(e.getKey(), v);
            }
        }
    }

    private Map<String, Object> parseJsonObject(JsonObject jsonObj) {
        Map<String, Object> result = new HashMap<String, Object>();
        if (jsonObj == null) return result;
        Type t = new TypeToken<HashMap<String, Object>>(){}.getType();
        Map<String, Object> temp = gson.fromJson(jsonObj, t);
        copyMap(temp, result);
        return result;
    }

    private String getJsonString(JsonObject obj, String key, String def) {
        if (obj.has(key) && !obj.get(key).isJsonNull()) {
            return obj.get(key).getAsString();
        }
        return def;
    }

    /**
     * SWP-style: collect imports for every custom component instance.
     * Call from activity Java builder when emitting imports.
     */
    public static void collectImportsForComponents(java.util.List<com.nexusteam.internal.beans.ComponentBean> components,
                                                   ArrayList<String> out) {
        if (components == null || out == null) return;
        for (com.nexusteam.internal.beans.ComponentBean bean : components) {
            if (bean == null) continue;
            String tn = bean.typeName;
            if (tn == null || tn.isEmpty()) {
                tn = com.nexusteam.internal.beans.ComponentBean.getComponentTypeName(bean.type);
            }
            if (tn == null || tn.isEmpty()) continue;
            getImports(tn, out);
        }
    }

    /**
     * Field type for a component instance (built-in or custom).
     */
    public static String fieldTypeFor(com.nexusteam.internal.beans.ComponentBean bean) {
        if (bean == null) return "Object";
        if (com.nexusteam.internal.beans.ComponentBean.isBuiltIn(bean.type)) {
            String n = com.nexusteam.internal.beans.ComponentBean.getComponentTypeName(bean.type);
            return n != null ? n : "Object";
        }
        String build = getBuildClassById(bean.type);
        if (build != null && !build.isEmpty()) return build;
        if (bean.typeName != null && !bean.typeName.isEmpty()) return bean.typeName;
        if (bean.className != null && !bean.className.isEmpty()) return bean.className;
        return "Object";
    }

}
