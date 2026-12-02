package com.nexusteam.blacklogics.generator.source;

import android.util.Log;

import com.nexusteam.internal.beans.ProjectFileBean;
import com.nexusteam.internal.beans.ViewBean;
import com.nexusteam.internal.es;
import com.nexusteam.internal.hj;
import com.nexusteam.internal.lw;
import com.nexusteam.internal.ly;
import com.nexusteam.internal.ma;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Bridge: Sketchware ViewBean store (ma / lw)  →  layout XML + widget maps.
 *
 * Primary source of truth for code generation. LayoutLoader (layoutstore / layout.bin)
 * is only a fallback when ma has no data for a layout.
 *
 * Used by SourceCodeGenerator, JavaCodeBuilder, FragmentCodeBuilder, LayoutLoader callers.
 */
public final class ViewBeanLayoutBridge {

    private static final String TAG = "ViewBeanLayoutBridge";

    private static String scId;
    private static boolean androidX = true;
    /** javaName / xmlName aliases so callers can pass either. */
    private static final Map<String, String> javaToXml = new LinkedHashMap<String, String>();
    private static final Map<String, String> xmlToJava = new LinkedHashMap<String, String>();

    private ViewBeanLayoutBridge() {}

    // ------------------------------------------------------------------ init

    public static void init(String sc_id, boolean useAndroidX) {
        scId = sc_id;
        androidX = useAndroidX;
        javaToXml.clear();
        xmlToJava.clear();
        Log.i(TAG, "init sc_id=" + sc_id + " androidX=" + useAndroidX);
    }

    public static void registerActivity(String javaName, String xmlName) {
        if (javaName == null && xmlName == null) return;
        String j = stripExt(javaName);
        String x = stripExt(xmlName);
        if (j != null && x != null) {
            javaToXml.put(j, x);
            javaToXml.put(j + ".java", x);
            xmlToJava.put(x, j);
            xmlToJava.put(x + ".xml", j);
            xmlToJava.put(x.toLowerCase(), j);
        } else if (j != null) {
            // guess xml from java (MainActivity → main)
            String guess = toSnake(j);
            if (guess.endsWith("_activity") && guess.length() > 9) {
                guess = guess.substring(0, guess.length() - 9);
            }
            if (guess.isEmpty()) guess = "main";
            javaToXml.put(j, guess);
            xmlToJava.put(guess, j);
        } else if (x != null) {
            xmlToJava.put(x, x);
        }
    }

    // ------------------------------------------------------------------ public API used by generators

    /**
     * Merge ViewBean-generated XML into the map returned by LayoutLoader.getAllLayoutXmls.
     * ViewBean data wins when present.
     */
    public static Map<String, String> mergeInto(Map<String, String> existing) {
        Map<String, String> out = new LinkedHashMap<String, String>();
        if (existing != null) {
            for (Map.Entry<String, String> e : existing.entrySet()) {
                if (e.getKey() == null) continue;
                if (looksLikeJavaName(e.getKey())) continue; // drop MainActivity.java etc.
                out.put(e.getKey(), e.getValue());
            }
        }

        if (scId == null) return out;

        try {
            List<ProjectFileBean> files = listProjectFiles();
            for (ProjectFileBean bean : files) {
                if (bean == null) continue;
                String xmlName = bean.getXmlName();
                if (xmlName == null || xmlName.isEmpty()) {
                    xmlName = bean.fileName;
                }
                if (xmlName == null || xmlName.isEmpty()) continue;
                String key = stripExt(xmlName);
                if (key == null) continue;

                String xml = generateXml(bean);
                if (xml != null && !xml.trim().isEmpty()) {
                    // ONLY layout resource keys — never java class names.
                    // Putting "MainActivity" / "MainActivity.java" here makes
                    // extractAndSaveAllXmlCodes write mainactivity.java.xml.
                    if (looksLikeJavaName(key)) {
                        Log.w(TAG, "skip non-layout key from bean: " + key);
                    } else {
                        out.put(key, xml);
                        out.put(key + ".xml", xml);
                        out.put(key.toLowerCase(), xml);
                    }
                }
            }
        } catch (Throwable t) {
            Log.e(TAG, "mergeInto failed", t);
        }
        return out;
    }

    /**
     * Prefer ViewBean XML; fall back to the provided string (from layoutstore).
     */
    public static String xmlOrFallback(String fallbackXml, String activityOrLayoutName) {
        String fromBeans = generateXmlForName(activityOrLayoutName);
        if (fromBeans != null && !fromBeans.trim().isEmpty()) {
            return fromBeans;
        }
        return fallbackXml;
    }

    /**
     * Prefer widget map from ViewBeans; fall back to LayoutLoader map.
     */
    public static Map<String, String> widgetsOrFallback(Map<String, String> fallback,
                                                        String activityOrLayoutName) {
        Map<String, String> fromBeans = widgetsFromBeans(activityOrLayoutName);
        if (fromBeans != null && !fromBeans.isEmpty()) {
            return fromBeans;
        }
        return fallback != null ? fallback : new LinkedHashMap<String, String>();
    }

    // ------------------------------------------------------------------ core

    private static String generateXmlForName(String name) {
        if (name == null || scId == null) return null;
        ProjectFileBean bean = resolveBean(name);
        if (bean == null) return null;
        return generateXml(bean);
    }

    private static String generateXml(ProjectFileBean bean) {
        if (bean == null || scId == null) return null;
        String xmlName = bean.getXmlName();
        if (xmlName == null || xmlName.isEmpty()) xmlName = bean.fileName;
        if (xmlName == null) return null;

        try {
            lw data = ma.a(scId);
            if (data == null) {
                Log.w(TAG, "ma.a null for " + scId);
                return null;
            }
            ArrayList<ViewBean> views = data.a(xmlName);
            if (views == null) views = new ArrayList<ViewBean>();

            ViewBean fab = null;
            try {
                if (bean.hasActivityOption(8)) {
                    fab = data.d(xmlName);
                }
            } catch (Throwable ignore) {}

            es config = new es();
            config.k = true; // enable activity chrome generation when options set

            hj gen = new hj(config, bean);
            // newer hj may have setAndroidX – call via reflection if present
            try {
                java.lang.reflect.Method m = gen.getClass().getMethod("setAndroidX", boolean.class);
                m.invoke(gen, androidX);
            } catch (Throwable ignore) {}

            // AppCompat injection (Injection/appcompat/<layout>) on top of the default chrome
            try { gen.loadInjection(scId); } catch (Throwable ignore) {}

            gen.a(views, fab);
            String xml = gen.a();
            if (xml != null && !xml.trim().isEmpty()) {
                Log.i(TAG, "generateXml OK " + xmlName + " views=" + views.size()
                        + " len=" + xml.length());
                return xml;
            }
        } catch (Throwable t) {
            Log.e(TAG, "generateXml failed for " + xmlName, t);
        }
        return null;
    }

    private static Map<String, String> widgetsFromBeans(String name) {
        Map<String, String> map = new LinkedHashMap<String, String>();
        if (name == null || scId == null) return map;
        try {
            ProjectFileBean bean = resolveBean(name);
            String xmlName = bean != null ? bean.getXmlName() : null;
            if (xmlName == null || xmlName.isEmpty()) {
                xmlName = resolveXmlName(name);
            }
            if (xmlName == null) return map;

            lw data = ma.a(scId);
            if (data == null) return map;
            ArrayList<ViewBean> views = data.a(xmlName);
            if (views == null) return map;

            for (ViewBean v : views) {
                if (v == null || v.id == null || v.id.isEmpty()) continue;
                if ("root".equals(v.id)) continue;
                String typeName = typeNameOf(v);
                map.put(v.id, typeName);
            }
            // FAB
            try {
                if (bean != null && bean.hasActivityOption(8)) {
                    ViewBean fab = data.d(xmlName);
                    if (fab != null && fab.id != null) {
                        map.put(fab.id, "FloatingActionButton");
                    }
                }
            } catch (Throwable ignore) {}
        } catch (Throwable t) {
            Log.e(TAG, "widgetsFromBeans failed", t);
        }
        return map;
    }

    private static String typeNameOf(ViewBean v) {
        try {
            String n = ViewBean.getViewTypeName(v.type);
            if (n != null && !n.isEmpty() && !"View".equals(n)) return n;
        } catch (Throwable ignore) {}
        if (v.name != null && v.name.length() > 0) {
            String n = v.name;
            if (n.contains(".")) n = n.substring(n.lastIndexOf('.') + 1);
            return n;
        }
        return "View";
    }

    // ------------------------------------------------------------------ resolve

    private static ProjectFileBean resolveBean(String name) {
        if (name == null) return null;
        String key = stripExt(name);
        List<ProjectFileBean> files = listProjectFiles();
        for (ProjectFileBean b : files) {
            if (b == null) continue;
            String xml = stripExt(b.getXmlName());
            String java = stripExt(b.getJavaName());
            String file = stripExt(b.fileName);
            if (key != null && (key.equals(xml) || key.equals(java) || key.equals(file)
                    || key.equalsIgnoreCase(xml) || key.equalsIgnoreCase(java))) {
                return b;
            }
        }
        // alias map
        String xmlAlias = javaToXml.get(key);
        if (xmlAlias == null) xmlAlias = javaToXml.get(name);
        if (xmlAlias != null) {
            for (ProjectFileBean b : files) {
                if (b == null) continue;
                if (xmlAlias.equals(stripExt(b.getXmlName()))
                        || xmlAlias.equalsIgnoreCase(stripExt(b.getXmlName()))) {
                    return b;
                }
            }
        }
        return null;
    }

    private static String resolveXmlName(String name) {
        String key = stripExt(name);
        if (key == null) return null;
        if (javaToXml.containsKey(key)) return javaToXml.get(key) + ".xml";
        if (javaToXml.containsKey(name)) return javaToXml.get(name) + ".xml";
        // already looks like layout name
        return key + ".xml";
    }

    @SuppressWarnings("unchecked")
    private static List<ProjectFileBean> listProjectFiles() {
        List<ProjectFileBean> out = new ArrayList<ProjectFileBean>();
        if (scId == null) return out;
        try {
            ly ly = ma.b(scId);
            if (ly == null) return out;
            // activities
            try {
                ArrayList list = ly.a();
                if (list != null) {
                    for (Object o : list) {
                        if (o instanceof ProjectFileBean) out.add((ProjectFileBean) o);
                    }
                }
            } catch (Throwable ignore) {}
            // custom views / drawers
            try {
                ArrayList list = ly.b();
                if (list != null) {
                    for (Object o : list) {
                        if (o instanceof ProjectFileBean) out.add((ProjectFileBean) o);
                    }
                }
            } catch (Throwable ignore) {}
        } catch (Throwable t) {
            Log.e(TAG, "listProjectFiles", t);
        }
        return out;
    }

    // ------------------------------------------------------------------ utils


    private static boolean looksLikeJavaName(String name) {
        if (name == null) return true;
        String n = name.trim();
        if (n.isEmpty()) return true;
        String lower = n.toLowerCase();
        if (lower.endsWith(".java") || lower.contains(".java")) return true;
        String base = n;
        if (base.endsWith(".xml")) base = base.substring(0, base.length() - 4);
        if (base.endsWith(".java")) return true;
        if (base.length() > 0 && Character.isUpperCase(base.charAt(0))) {
            if (base.endsWith("Activity") || base.endsWith("Fragment")
                    || base.endsWith("Dialog") || base.endsWith("Adapter")) return true;
        }
        if (!base.contains("_") && lower.endsWith("activity") && lower.length() > 8) return true;
        return false;
    }

    private static String stripExt(String name) {
        if (name == null) return null;
        String n = name.trim();
        if (n.endsWith(".xml")) n = n.substring(0, n.length() - 4);
        if (n.endsWith(".java")) n = n.substring(0, n.length() - 5);
        return n.isEmpty() ? null : n;
    }

    private static String toSnake(String name) {
        if (name == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if (Character.isUpperCase(c) && i > 0) sb.append('_');
            sb.append(Character.toLowerCase(c));
        }
        return sb.toString();
    }
}
