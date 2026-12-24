package com.nexusteam.internal.manager;

import android.text.TextUtils;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.nexusteam.internal.beans.CustomEventBean;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

/**
 * Custom / system events from events.json — same role as ComponentManager for component.json.
 *
 * Path (same folder style as components):
 *   /storage/emulated/0/.blacklogics/system/events.json
 *
 * JSON fields (per entry):
 *   name, code, headerSpec, var, icon, listener, description, parameters
 *
 * var empty  → activity-level event (Imports-like / lifecycle-like / helper methods)
 * var set    → view or component target type hint (e.g. "WebView", "ScrollView")
 */
public class EventManager {

    private static EventManager instance;
    private static final String[] EVENTS_JSON_PATHS = new String[] {
            "/storage/emulated/0/.blacklogics/system/events.json",
            "/storage/emulated/0/.sketchware/resources/events.json",
            "/storage/emulated/0/.blacklogics/resources/events.json",
            "/storage/emulated/0/.blacklogics/data/system/events.json"
    };

    private final List<CustomEventBean> events = new ArrayList<CustomEventBean>();
    private final Gson gson = new Gson();

    private EventManager() {
        loadEventsFromJson();
    }

    public static EventManager getInstance() {
        if (instance == null) {
            instance = new EventManager();
        }
        return instance;
    }

    public void refresh() {
        events.clear();
        loadEventsFromJson();
    }

    public List<CustomEventBean> getAllEvents() {
        return new ArrayList<CustomEventBean>(events);
    }

    /** Activity-level custom events (var empty) + listeners.json helper classes/methods. */
    public List<CustomEventBean> getActivityEvents() {
        ArrayList<CustomEventBean> out = new ArrayList<CustomEventBean>();
        for (CustomEventBean e : events) {
            if (e != null && e.isActivityEvent()) out.add(e);
        }
        try {
            List<CustomEventBean> helpers = ListenerManager.getInstance().getHelperListeners();
            for (CustomEventBean e : helpers) {
                if (e == null || e.name == null || e.name.length() == 0) continue;
                if (!containsName(out, e.name)) out.add(e);
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    /** Events whose var matches a view/component type name (case-insensitive). */
    public List<CustomEventBean> getEventsForVar(String varName) {
        ArrayList<CustomEventBean> out = new ArrayList<CustomEventBean>();
        if (varName == null) return out;
        String key = varName.trim();
        for (CustomEventBean e : events) {
            if (e == null || e.var == null) continue;
            if (key.equalsIgnoreCase(e.var.trim())) out.add(e);
        }
        // listeners.json — entries with ### are attachable to any widget
        // (or only to the one named in their optional "var")
        try {
            List<CustomEventBean> lw = ListenerManager.getInstance().getWidgetListeners();
            for (CustomEventBean e : lw) {
                if (e == null || e.name == null || e.name.length() == 0) continue;
                if (e.var != null && e.var.trim().length() > 0
                        && !key.equalsIgnoreCase(e.var.trim())) continue;
                if (findByNameLocal(e.name) == null && !containsName(out, e.name)) out.add(e);
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    /**
     * Strict variant: only events.json entries whose {@code var} matches. listeners.json
     * templates are widget listeners, so components must not get them.
     */
    public List<CustomEventBean> getEventsForVarStrict(String varName) {
        ArrayList<CustomEventBean> out = new ArrayList<CustomEventBean>();
        if (varName == null) return out;
        String key = varName.trim();
        if (key.length() == 0) return out;
        for (CustomEventBean e : events) {
            if (e == null || e.var == null) continue;
            if (key.equalsIgnoreCase(e.var.trim())) out.add(e);
        }
        return out;
    }

    private static boolean containsName(List<CustomEventBean> list, String name) {
        for (int i = 0; i < list.size(); i++) {
            CustomEventBean b = list.get(i);
            if (b != null && name.equals(b.name)) return true;
        }
        return false;
    }

    public CustomEventBean findByName(String name) {
        if (name == null) return null;
        // A custom event must never shadow a built-in one: events.json entries named
        // "onConfigurationChanged" / "onNewIntent" replaced the real @Override methods with their
        // own template, so the generated activity lost the correct signature.
        if (isBuiltInEventName(name)) return null;
        for (CustomEventBean e : events) {
            if (e != null && name.equals(e.name)) return e;
        }
        // also try headerSpec / listener
        for (CustomEventBean e : events) {
            if (e == null) continue;
            if (name.equals(e.listener) || name.equals(e.headerSpec)) return e;
        }
        // listeners.json
        try {
            return ListenerManager.getInstance().findByName(name);
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** True if this event name comes from events.json. */
    /** Built-in activity / container event names that a custom event may not replace. */
    public static boolean isBuiltInEventName(String name) {
        if (name == null || name.length() == 0) return false;
        String n = name.trim();
        try {
            String[] activity = com.nexusteam.internal.ex.a();
            if (activity != null) {
                for (int i = 0; i < activity.length; i++) {
                    if (n.equals(activity[i])) return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return n.equals("initializeLogic") || n.equals("moreBlock")
                || n.equals("onClick") || n.equals("onLongClick") || n.equals("onTouch")
                || n.equals("onTextChanged") || n.equals("beforeTextChanged") || n.equals("afterTextChanged")
                || n.equals("onCheckedChange") || n.equals("onItemClicked")
                || n.equals("onItemLongClicked") || n.equals("onBindCustomView")
                || n.equals("onCustomListBind");
    }

    public static boolean isCustomEvent(String eventName) {
        return getInstance().findByName(eventName) != null;
    }

    /** headerSpec for logic-editor root block (or name fallback). */
    public static String getHeaderSpec(String eventName) {
        CustomEventBean e = getInstance().findByName(eventName);
        if (e == null) return null;
        if (e.headerSpec != null && e.headerSpec.trim().length() > 0) {
            return e.headerSpec.trim();
        }
        return e.name;
    }

    /** Label shown in AddEvent / LogicList (headerSpec preferred, else description, else name). */
    public static String getDisplayLabel(String eventName) {
        CustomEventBean e = getInstance().findByName(eventName);
        if (e == null) return null;
        if (e.headerSpec != null && e.headerSpec.trim().length() > 0) return e.headerSpec.trim();
        if (e.description != null && e.description.trim().length() > 0) return e.description.trim();
        return e.name;
    }


    /** Build Java for a custom event: template code + user block body. */
    public static String buildCode(String eventName, String blockBody) {
        return buildCode(eventName, blockBody, null);
    }

    /** Same, but also fills the listeners.json ### widget-id placeholder. */
    public static String buildCode(String eventName, String blockBody, String widgetId) {
        CustomEventBean e = getInstance().findByName(eventName);
        if (e == null) return blockBody != null ? blockBody : "";
        String out = e.buildCode(blockBody);
        if (out != null && out.indexOf("###") >= 0) {
            out = out.replace("###", (widgetId == null || widgetId.length() == 0) ? "_target" : widgetId);
        }
        return out == null ? "" : out;
    }

    /** Extra import lines declared by the event (listeners.json "imports"). */
    public static String getImports(String eventName) {
        CustomEventBean e = getInstance().findByName(eventName);
        if (e == null || e.imports == null) return "";
        return e.imports.trim();
    }

    // ------------------------------------------------------------------
    // Load
    // ------------------------------------------------------------------

    private void loadEventsFromJson() {
        File file = null;
        for (int pi = 0; pi < EVENTS_JSON_PATHS.length; pi++) {
            File f = new File(EVENTS_JSON_PATHS[pi]);
            if (f.exists() && f.isFile()) { file = f; break; }
        }
        if (file == null) {
            android.util.Log.w("EventManager", "events.json not found in known paths");
            return;
        }
        android.util.Log.d("EventManager", "loading " + file.getAbsolutePath());
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append('\n');
            }
            String json = sb.toString().trim();
            if (json.length() == 0) return;

            JsonElement root = new JsonParser().parse(json);
            if (root == null || !root.isJsonArray()) return;
            JsonArray arr = root.getAsJsonArray();
            for (int i = 0; i < arr.size(); i++) {
                JsonElement el = arr.get(i);
                if (el == null || !el.isJsonObject()) continue;
                JsonObject obj = el.getAsJsonObject();
                CustomEventBean bean = new CustomEventBean();
                bean.name = getStr(obj, "name");
                bean.code = getStr(obj, "code");
                bean.headerSpec = getStr(obj, "headerSpec");
                bean.var = getStr(obj, "var");
                bean.icon = getStr(obj, "icon");
                bean.listener = getStr(obj, "listener");
                bean.description = getStr(obj, "description");
                bean.parameters = getStr(obj, "parameters");
                if (bean.name == null || bean.name.length() == 0) continue;
                // de-dupe by name (keep first)
                if (findByNameLocal(bean.name) != null) continue;
                events.add(bean);
            }
        } catch (Throwable t) {
            t.printStackTrace();
        } finally {
            if (reader != null) {
                try { reader.close(); } catch (Exception ignored) {}
            }
        }
    }

    private CustomEventBean findByNameLocal(String name) {
        for (CustomEventBean e : events) {
            if (e != null && name.equals(e.name)) return e;
        }
        return null;
    }

    private static String getStr(JsonObject obj, String key) {
        if (obj == null || key == null || !obj.has(key) || obj.get(key).isJsonNull()) return "";
        try {
            return obj.get(key).getAsString();
        } catch (Throwable t) {
            return "";
        }
    }
}
