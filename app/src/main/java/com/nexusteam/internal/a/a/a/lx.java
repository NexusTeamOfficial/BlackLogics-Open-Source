package com.nexusteam.internal;

import android.util.Pair;

import com.nexusteam.internal.beans.BlockBean;
import com.nexusteam.internal.beans.ComponentBean;
import com.nexusteam.internal.beans.EventBean;
import com.nexusteam.internal.beans.ViewBean;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.BufferedReader;
import java.io.StringReader;
import java.util.ArrayList;

/**
 * Parses project data sections (view / fab / var / list / func / components / events / logic).
 * Typed dispatch matches original Sketchware so EventBean/BlockBean are not
 * incorrectly deserialized as ViewBean (ClassCastException fix).
 */
public class lx {
    private final String a = "dataParser";
    private String b;
    private String c;
    private DataType d;
    private Gson e;

    public lx(String str) {
        this.e = new GsonBuilder().excludeFieldsWithoutExposeAnnotation().create();
        h(str);
    }

    private void h(String str) {
        String trim = str == null ? "" : str.trim();
        this.b = trim;
        this.c = null;
        this.d = DataType.DATA_TYPE_VIEW;

        int xml = trim.indexOf(".xml");
        int java = trim.indexOf(".java");
        if (xml >= 0 && (java < 0 || xml < java)) {
            this.b = trim.substring(0, xml + 4);
            String rest = trim.substring(xml + 4);
            this.d = "_fab".equals(rest) ? DataType.DATA_TYPE_FAB : DataType.DATA_TYPE_VIEW;
            return;
        }
        if (java >= 0) {
            this.b = trim.substring(0, java + 5);
            String rest = trim.substring(java + 5);
            if (rest.startsWith("_")) {
                rest = rest.substring(1);
            }
            if ("var".equals(rest)) {
                this.d = DataType.DATA_TYPE_VARIABLE;
            } else if ("list".equals(rest)) {
                this.d = DataType.DATA_TYPE_LIST;
            } else if ("func".equals(rest)) {
                this.d = DataType.DATA_TYPE_FUNCTION;
            } else if ("components".equals(rest)) {
                this.d = DataType.DATA_TYPE_COMPONENT;
            } else if ("events".equals(rest)) {
                this.d = DataType.DATA_TYPE_EVENT;
            } else {
                this.d = DataType.DATA_TYPE_LOGIC;
                this.c = rest;
            }
        }
    }

    @SuppressWarnings("unchecked")
    public <T> T a(String str) {
        switch (this.d) {
            case DATA_TYPE_VIEW:
                return (T) parseViews(str);
            case DATA_TYPE_FAB:
                return (T) parseFab(str);
            case DATA_TYPE_VARIABLE:
                return (T) parseIntStringPairs(str);
            case DATA_TYPE_LIST:
                return (T) parseIntStringPairs(str);
            case DATA_TYPE_FUNCTION:
                return (T) parseStringStringPairs(str);
            case DATA_TYPE_COMPONENT:
                return (T) parseComponents(str);
            case DATA_TYPE_EVENT:
                return (T) parseEvents(str);
            case DATA_TYPE_LOGIC:
                return (T) parseBlocks(str);
            default:
                return null;
        }
    }

    public ArrayList<ViewBean> parseViews(String str) {
        ArrayList<ViewBean> list = new ArrayList<>();
        if (str == null) return list;
        try (BufferedReader reader = new BufferedReader(new StringReader(str))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.startsWith("{")) {
                    try {
                        ViewBean vb = e.fromJson(line, ViewBean.class);
                        if (vb != null) list.add(vb);
                    } catch (Exception ignore) {}
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return list;
    }

    public ViewBean parseFab(String str) {
        if (str == null || str.trim().isEmpty() || str.trim().charAt(0) != '{') {
            return new ViewBean("_fab", 16);
        }
        try {
            ViewBean vb = e.fromJson(str.trim().split("\n")[0], ViewBean.class);
            return vb != null ? vb : new ViewBean("_fab", 16);
        } catch (Exception e) {
            return new ViewBean("_fab", 16);
        }
    }

    public ArrayList<Pair<Integer, String>> parseIntStringPairs(String str) {
        ArrayList<Pair<Integer, String>> list = new ArrayList<>();
        if (str == null) return list;
        try (BufferedReader reader = new BufferedReader(new StringReader(str))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                int colon = line.indexOf(':');
                if (colon <= 0) continue;
                try {
                    int type = Integer.parseInt(line.substring(0, colon).trim());
                    String name = line.substring(colon + 1).trim();
                    if (!name.isEmpty()) list.add(new Pair<>(type, name));
                } catch (NumberFormatException ignore) {}
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return list;
    }

    public ArrayList<Pair<String, String>> parseStringStringPairs(String str) {
        ArrayList<Pair<String, String>> list = new ArrayList<>();
        if (str == null) return list;
        try (BufferedReader reader = new BufferedReader(new StringReader(str))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                int colon = line.indexOf(':');
                if (colon <= 0) continue;
                String name = line.substring(0, colon).trim();
                String spec = line.substring(colon + 1).trim();
                if (!name.isEmpty()) list.add(new Pair<>(name, spec));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return list;
    }

    public ArrayList<ComponentBean> parseComponents(String str) {
        ArrayList<ComponentBean> list = new ArrayList<>();
        if (str == null) return list;
        try (BufferedReader reader = new BufferedReader(new StringReader(str))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.startsWith("{")) {
                    try {
                        ComponentBean comp = e.fromJson(line, ComponentBean.class);
                        if (comp != null) {
                            try { comp.initValue(); } catch (Throwable ignore) {}
                            list.add(comp);
                        }
                    } catch (Exception ignore) {}
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return list;
    }

    public ArrayList<EventBean> parseEvents(String str) {
        ArrayList<EventBean> list = new ArrayList<>();
        if (str == null) return list;
        try (BufferedReader reader = new BufferedReader(new StringReader(str))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.startsWith("{")) {
                    try {
                        EventBean ev = e.fromJson(line, EventBean.class);
                        if (ev != null) {
                            try { ev.initValue(); } catch (Throwable ignore) {}
                            list.add(ev);
                        }
                    } catch (Exception ignore) {}
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return list;
    }

    public ArrayList<BlockBean> parseBlocks(String str) {
        ArrayList<BlockBean> list = new ArrayList<>();
        if (str == null) return list;
        try (BufferedReader reader = new BufferedReader(new StringReader(str))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.startsWith("{")) {
                    try {
                        BlockBean bean = e.fromJson(line, BlockBean.class);
                        if (bean != null) {
                            if (bean.spec == null) bean.spec = "";
                            if (bean.type == null) bean.type = "";
                            if (bean.typeName == null) bean.typeName = "";
                            if (bean.opCode == null) bean.opCode = "";
                            if (bean.id == null) bean.id = "";
                            if (bean.parameters == null) bean.parameters = new ArrayList<>();
                            list.add(bean);
                        }
                    } catch (Exception ignore) {}
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return list;
    }

    public static ArrayList<ViewBean> a(Gson gson, String str) {
        ArrayList<ViewBean> list = new ArrayList<>();
        if (str == null) return list;
        try (BufferedReader reader = new BufferedReader(new StringReader(str))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.startsWith("{")) {
                    try {
                        ViewBean vb = gson.fromJson(line, ViewBean.class);
                        if (vb != null) list.add(vb);
                    } catch (Exception ignore) {}
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return list;
    }

    public static ArrayList<BlockBean> b(Gson gson, String str) {
        ArrayList<BlockBean> list = new ArrayList<>();
        if (str == null) return list;
        try (BufferedReader reader = new BufferedReader(new StringReader(str))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.startsWith("{")) {
                    try {
                        BlockBean bean = gson.fromJson(line, BlockBean.class);
                        if (bean != null) list.add(bean);
                    } catch (Exception ignore) {}
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return list;
    }

    public ArrayList<EventBean> g(String str) { return parseEvents(str); }
    public ArrayList<ComponentBean> f(String str) { return parseComponents(str); }
    public ArrayList<BlockBean> b(String str) { return parseBlocks(str); }

    public String a() { return this.b; }
    public String b() { return this.c; }
    public DataType c() { return this.d; }
    public Gson d() { return this.e; }
    public String e() { return this.a; }

    public enum DataType {
        DATA_TYPE_VIEW,
        DATA_TYPE_FAB,
        DATA_TYPE_VARIABLE,
        DATA_TYPE_LIST,
        DATA_TYPE_COMPONENT,
        DATA_TYPE_EVENT,
        DATA_TYPE_FUNCTION,
        DATA_TYPE_LOGIC
    }
}
