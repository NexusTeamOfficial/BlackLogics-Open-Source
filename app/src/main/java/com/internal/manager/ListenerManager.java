package com.nexusteam.internal.manager;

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
 * Custom listeners from listeners.json — same role as EventManager does for events.json.
 *
 * <p>Entry format (as shipped with BlackLogics):</p>
 * <pre>
 * { "name": "ScreenRecord", "code": "###.setOnRecordListener(new RecordListener(){ %s });",
 *   "imports": "", "s": "true" }
 * </pre>
 *
 * <p>{@code ###} is the widget/component id placeholder, {@code %s} is the user's block body.
 * Entries whose code contains {@code ###} are widget-attachable and show up in that widget's
 * event list; the rest are helper classes / methods and are offered as activity events.</p>
 */
public class ListenerManager {

    private static ListenerManager instance;

    private static final String[] LISTENER_JSON_PATHS = new String[] {
            "/storage/emulated/0/.blacklogics/system/listeners.json",
            "/storage/emulated/0/.sketchware/resources/listeners.json",
            "/storage/emulated/0/.blacklogics/resources/listeners.json",
            "/storage/emulated/0/.blacklogics/data/system/listeners.json"
    };

    private final List<CustomEventBean> listeners = new ArrayList<CustomEventBean>();

    private ListenerManager() {
        load();
    }

    public static ListenerManager getInstance() {
        if (instance == null) instance = new ListenerManager();
        return instance;
    }

    public void refresh() {
        listeners.clear();
        load();
    }

    /** Every listeners.json entry. */
    public List<CustomEventBean> getAllListeners() {
        return new ArrayList<CustomEventBean>(listeners);
    }

    /** Entries that can be attached to a widget (code contains ###). */
    public List<CustomEventBean> getWidgetListeners() {
        ArrayList<CustomEventBean> out = new ArrayList<CustomEventBean>();
        for (int i = 0; i < listeners.size(); i++) {
            CustomEventBean b = listeners.get(i);
            if (b != null && b.code != null && b.code.contains("###")) out.add(b);
        }
        return out;
    }

    /** Entries that are helper classes / methods (no ###). */
    public List<CustomEventBean> getHelperListeners() {
        ArrayList<CustomEventBean> out = new ArrayList<CustomEventBean>();
        for (int i = 0; i < listeners.size(); i++) {
            CustomEventBean b = listeners.get(i);
            if (b != null && (b.code == null || !b.code.contains("###"))) out.add(b);
        }
        return out;
    }

    public CustomEventBean findByName(String name) {
        if (name == null) return null;
        for (int i = 0; i < listeners.size(); i++) {
            CustomEventBean b = listeners.get(i);
            if (b != null && name.equals(b.name)) return b;
        }
        return null;
    }

    // ------------------------------------------------------------------ load

    private void load() {
        File file = null;
        for (int i = 0; i < LISTENER_JSON_PATHS.length; i++) {
            File f = new File(LISTENER_JSON_PATHS[i]);
            if (f.exists() && f.isFile()) { file = f; break; }
        }
        if (file == null) {
            android.util.Log.w("ListenerManager", "listeners.json not found in known paths");
            return;
        }
        android.util.Log.d("ListenerManager", "loading " + file.getAbsolutePath());
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) sb.append(line).append('\n');
            String json = sb.toString().trim();
            if (json.length() == 0) return;

            JsonElement root = new JsonParser().parse(json);
            if (root == null || !root.isJsonArray()) return;
            JsonArray arr = root.getAsJsonArray();
            for (int i = 0; i < arr.size(); i++) {
                JsonElement el = arr.get(i);
                if (el == null || !el.isJsonObject()) continue;
                JsonObject obj = el.getAsJsonObject();
                String enabled = getStr(obj, "s");
                if (enabled.length() > 0 && "false".equalsIgnoreCase(enabled)) continue;
                String name = getStr(obj, "name");
                if (name.length() == 0) continue;
                if (findByName(name) != null) continue;

                CustomEventBean bean = new CustomEventBean();
                bean.name = name;
                bean.code = getStr(obj, "code");
                bean.imports = getStr(obj, "imports");
                bean.headerSpec = name;
                bean.var = getStr(obj, "var");     // optional in the json
                bean.listener = getStr(obj, "listener");
                bean.description = getStr(obj, "description");
                bean.parameters = getStr(obj, "parameters");
                listeners.add(bean);
            }
        } catch (Throwable t) {
            t.printStackTrace();
        } finally {
            if (reader != null) {
                try { reader.close(); } catch (Exception ignored) {}
            }
        }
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
