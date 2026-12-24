package com.nexusteam.internal;

import com.nexusteam.blacklogics.design.AppCompatInjectionReader;
import com.nexusteam.blacklogics.sdk.layouteditor.MaterialColorAttrs;
import com.nexusteam.internal.ViewBeanXmlRegistry.Spec;
import com.nexusteam.internal.beans.ImageBean;
import com.nexusteam.internal.beans.ProjectFileBean;
import com.nexusteam.internal.beans.TextBean;
import com.nexusteam.internal.beans.ViewBean;
import java.nio.CharBuffer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * ViewBean list  ->  layout XML.
 *
 * Changes compared to the decompiled version:
 *  - the widget -> tag mapping lives in {@link ViewBeanXmlRegistry} (all types 0..98, not only 0..18);
 *  - containers are recognised through the registry, so children of CardView / RadioGroup / TabLayout /
 *    ConstraintLayout ... are exported too;
 *  - children are ordered by ViewBean.index here, the caller does not have to pre-sort;
 *  - views whose parent does not exist any more are attached to the root instead of being lost
 *    (their ids are still used by the generated Java code);
 *  - layout_gravity / layout_weight depend on the real parent container, not on the stored parentType;
 *  - ViewBean.attrs (extra attributes) are written and override generated attributes;
 *  - AndroidX tags for the activity chrome; with setAndroidX(false) no chrome is generated, only the plain LinearLayout root.
 */
public class hj {

    private es a;
    private ProjectFileBean b;
    private ViewBean c;
    private ArrayList<ViewBean> d;
    private hi e = null;

    /** Project id — Material "Color attributes" toggle padhne ke liye. */
    private String scId = null;

    private boolean androidX = false;
    /** true: also write app:customView (needed by JavaCodeBuilder to find list item layouts). Never ship this to aapt. */
    private boolean emitInternalAttrs = false;

    /** AppCompat injection (Injection/appcompat/<layout>) - overrides the default chrome attributes. */
    private AppCompatInjectionReader injection = null;

    private final List<String> skipped = new ArrayList<String>();
    private final Map<String, List<ViewBean>> children = new HashMap<String, List<ViewBean>>();
    private final Map<String, ViewBean> byId = new HashMap<String, ViewBean>();

    public hj(es var1, ProjectFileBean var2) {
        this.a = var1;
        this.b = var2;
        this.scId = var1 == null ? null : var1.f124a;
    }

    /** Material Manager ka "Color attributes" toggle padhne ke liye project id. */
    public hj setScId(String value) {
        this.scId = value;
        return this;
    }

    private String scId() {
        if (this.scId != null && this.scId.trim().length() > 0) return this.scId;
        // 1) editor ne jo project khola hai (sabse bharosemand)
        try {
            String bound = ResourceResolver.getScId();
            if (bound != null && bound.trim().length() > 0) {
                this.scId = bound;
                return this.scId;
            }
        } catch (Throwable ignored) {
        }
        // 2) es.f124a — dhyan rahe: export path me isme PACKAGE NAME aata hai, project id nahi.
        if (this.a != null) this.scId = this.a.f124a;
        return this.scId;
    }

    /**
     * Colour value jo XML me jayegi.
     * Toggle ON: attribute ka Material role -> "?attr/colorOnSurface" (light / dark apne aap).
     * Toggle OFF: purana behaviour -> "#RRGGBB".
     */
    private String color(String attrName, int argb) {
        try {
            return MaterialColorAttrs.xmlColor(scId(), attrName, argb);
        } catch (Throwable t) {
            return String.format("#%06X", Integer.valueOf(argb & 0xFFFFFF));
        }
    }

    public hj setAndroidX(boolean value) {
        this.androidX = value;
        return this;
    }

    public hj setEmitInternalAttrs(boolean value) {
        this.emitInternalAttrs = value;
        return this;
    }

    /** Pass an already loaded reader (or null to disable injection). */
    public hj setInjection(AppCompatInjectionReader reader) {
        this.injection = reader;
        return this;
    }

    /**
     * Loads Injection/appcompat/<layout> for this project/file.
     * Tries the XML name (ProjectFileBean.fileName) and the Java name (+ "Activity" form).
     */
    public hj loadInjection(String scId) {
        this.injection = null;
        if (scId == null || this.b == null) return this;
        java.util.List<String> names = new java.util.ArrayList<String>();
        try { names.add(this.b.getXmlName()); } catch (Throwable ignored) {}
        try { names.add(this.b.getJavaName()); } catch (Throwable ignored) {}
        if (this.b.fileName != null) {
            names.add(this.b.fileName);
            names.add(toJavaName(this.b.fileName));
        }
        for (String n : names) {
            if (n == null || n.trim().length() == 0) continue;
            AppCompatInjectionReader r = AppCompatInjectionReader.load(scId, n);
            if (r != null) {
                this.injection = r;
                break;
            }
        }
        return this;
    }

    private static String toJavaName(String xml) {
        String s = xml.endsWith(".xml") ? xml.substring(0, xml.length() - 4) : xml;
        StringBuilder sb = new StringBuilder();
        boolean up = true;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '_' || c == '-') { up = true; continue; }
            sb.append(up ? Character.toUpperCase(c) : c);
            up = false;
        }
        String n = sb.toString();
        return n.endsWith("Activity") ? n : n + "Activity";
    }

    /** Applies the injected attributes of one chrome type (toolbar, appbarlayout, ...) on top of the defaults. */
    private void inject(hi node, String type) {
        if (this.injection == null || node == null || !this.injection.has(type)) return;
        for (Map.Entry<String, String> en : this.injection.attrs(type).entrySet()) {
            String key = en.getKey();
            String val = en.getValue();
            if (key == null || val == null || val.length() == 0 || key.startsWith("xmlns")) continue;
            String ns = "android";
            String name = key;
            int colon = key.indexOf(':');
            if (colon > 0) {
                ns = key.substring(0, colon);
                name = key.substring(colon + 1);
            }
            if (name.length() == 0) continue;
            node.set(ns, name, escapeAttr(val));
        }
    }

    /** "id (type N)" of every view that has no XML representation and was left out. */
    public List<String> getSkippedWidgets() {
        return skipped;
    }

    // ------------------------------------------------------------------ entry points

    public void a(ArrayList<ViewBean> var1) {
        this.a(var1, (ViewBean) null);
    }

    public void a(ArrayList<ViewBean> var1, ViewBean var2) {
        android.util.Log.d("BL_XML", "generate start: beans=" + (var1 == null ? -1 : var1.size()));
        this.c = var2;
        this.d = var1 == null ? new ArrayList<ViewBean>() : var1;
        this.skipped.clear();
        this.indexViews();
        this.b();
    }

    public String a() {
        return this.e.a();
    }

    // ------------------------------------------------------------------ tree helpers

    private static boolean isRootParent(String parent) {
        return parent == null || parent.length() == 0 || "root".equals(parent);
    }

    /** Root bean ka id — wo khud root ka child nahi banana chahiye (warna duplicate nest). */
    private String rootId = null;

    private void indexViews() {
        this.children.clear();
        this.byId.clear();
        for (ViewBean v : this.d) {
            if (v != null && v.id != null) {
                this.byId.put(v.id, v);
            }
        }
        // root ka apna bean nahi hota — kuch skip nahi karna
        this.rootId = null;
        for (ViewBean v : this.d) {
            if (v == null || v.id == null) continue;
            String key;
            if (isRootParent(v.parent)) {
                key = "root";
            } else if (!this.byId.containsKey(v.parent) || v.parent.equals(v.id)) {
                key = "root"; // orphan: keep the widget instead of silently dropping it
            } else {
                key = v.parent;
            }
            List<ViewBean> list = this.children.get(key);
            if (list == null) {
                list = new ArrayList<ViewBean>();
                this.children.put(key, list);
            }
            list.add(v);
        }
        Comparator<ViewBean> byIndex = new Comparator<ViewBean>() {
            public int compare(ViewBean x, ViewBean y) {
                return x.index < y.index ? -1 : (x.index == y.index ? 0 : 1);
            }
        };
        for (List<ViewBean> list : this.children.values()) {
            Collections.sort(list, byIndex); // stable
        }
    }

    private List<ViewBean> childrenOf(String id) {
        List<ViewBean> list = this.children.get(id);
        return list == null ? new ArrayList<ViewBean>() : list;
    }

    private static Spec spec(ViewBean v) {
        Spec s = ViewBeanXmlRegistry.get(v);
        return s;
    }

    // ------------------------------------------------------------------ root / chrome

    private String tCoordinator() {
        return "androidx.coordinatorlayout.widget.CoordinatorLayout";
    }

    private String tToolbar() {
        return "androidx.appcompat.widget.Toolbar";
    }

    private String tAppBar() {
        return "com.google.android.material.appbar.AppBarLayout";
    }

    private String tFab() {
        return "com.google.android.material.floatingactionbutton.FloatingActionButton";
    }

    private String tDrawer() {
        return "androidx.drawerlayout.widget.DrawerLayout";
    }

    /**
     * Stored layout XML ka root tag. Isse code editor me root badalne par (jaise LinearLayout ->
     * FrameLayout) generate hua XML bhi wahi root rakhta hai. Pehle root hamesha LinearLayout
     * hardcoded tha, isliye root change "lagta hi nahi tha".
     */
    /**
     * Root ka type bean list se — SK Pro jaisa. Sketchware/BlackLogics me root ka apna bean nahi
     * hota; root ke direct children ka {@code parentType} hi root ka view type hota hai.
     * Isliye majority vote: parent == "root" wale beans ka parentType.
     */
    private int rootTypeFromBeans() {
        try {
            if (this.d == null || this.d.isEmpty()) return -1;
            java.util.HashMap<Integer, Integer> count = new java.util.HashMap<Integer, Integer>();
            for (ViewBean v : this.d) {
                if (v == null) continue;
                if (!isRootParent(v.parent)) continue;
                if (v.parentType < 0) continue;
                Integer c = count.get(v.parentType);
                count.put(v.parentType, c == null ? 1 : c + 1);
            }
            int best = -1, bestCount = 0;
            for (java.util.Map.Entry<Integer, Integer> e : count.entrySet()) {
                if (e.getValue() > bestCount) {
                    best = e.getKey();
                    bestCount = e.getValue();
                }
            }
            if (best >= 0) {
                android.util.Log.d("BL_XML", "root type from beans: " + best + " (votes " + bestCount + ")");
            }
            return best;
        } catch (Throwable t) {
            android.util.Log.e("BL_XML", "rootTypeFromBeans failed", t);
            return -1;
        }
    }

    /** Type number -> XML tag (root layouts ke liye). */
    private static String tagOfType(int type) {
        switch (type) {
            case 0: return "LinearLayout";
            case 1: return "RelativeLayout";
            case 2: return "HorizontalScrollView";
            case 12: return "ScrollView";
            default: break;
        }
        String name = ViewBean.getViewTypeName(type);
        return (name == null || name.length() == 0) ? null : name;
    }

    /** Root ka XML tag — bean list se, warna disk wali XML se, warna LinearLayout. */
    private String rootTagFromBeans() {
        int type = rootTypeFromBeans();
        if (type >= 0) {
            String tag = tagOfType(type);
            if (tag != null) return tag;
        }
        return storedRootTag();
    }

    /** Fallback: disk par rakhi layout XML ka pehla tag. */
    private String storedRootTag() {
        String name = null;
        String sc = null;
        try {
            if (this.b != null) {
                String file = this.b.getXmlName();
                if (file != null && file.length() > 0) {
                    name = file.endsWith(".xml") ? file.substring(0, file.length() - 4) : file;
                }
            }
            if (this.a != null) sc = this.a.f124a;
        } catch (Throwable ignored) {
        }
        if (name == null || name.length() == 0 || sc == null || sc.length() == 0) return null;
        String[] bases = new String[]{
                com.nexusteam.internal.fe.b(sc) + "/app/src/main/res/layout",
                com.nexusteam.internal.fe.d(sc) + "/res/layout",
                com.nexusteam.internal.fe.d(sc) + "/layout"
        };
        for (int i = 0; i < bases.length; i++) {
            String tag = rootTagOf(new java.io.File(bases[i], name + ".xml"));
            if (tag != null) return tag;
        }
        return null;
    }

    /** File ka pehla element tag ("LinearLayout", "FrameLayout" ...). */
    private static String rootTagOf(java.io.File f) {
        java.io.BufferedReader r = null;
        try {
            if (f == null || !f.isFile() || f.length() == 0) return null;
            r = new java.io.BufferedReader(new java.io.InputStreamReader(
                    new java.io.FileInputStream(f), "UTF-8"));
            String line;
            int guard = 0;
            while ((line = r.readLine()) != null && guard++ < 200) {
                String t = line.trim();
                if (t.length() == 0 || t.startsWith("<?") || t.startsWith("<!--")
                        || t.startsWith("<!") || t.startsWith("</")) {
                    continue;
                }
                if (t.charAt(0) != '<') continue;
                int i = 1;
                StringBuilder sb = new StringBuilder();
                while (i < t.length()) {
                    char c = t.charAt(i);
                    if (Character.isLetterOrDigit(c) || c == '.' || c == '_') {
                        sb.append(c);
                        i++;
                    } else {
                        break;
                    }
                }
                if (sb.length() > 0) {
                    android.util.Log.d("BL_XML", "root tag from " + f.getName() + ": " + sb);
                    return sb.toString();
                }
            }
        } catch (Throwable t) {
            android.util.Log.e("BL_XML", "rootTagOf failed: " + f, t);
        } finally {
            try { if (r != null) r.close(); } catch (Throwable ignored) {}
        }
        return null;
    }

    private void b() {
        String rootTag = rootTagFromBeans();
        if (rootTag == null || rootTag.length() == 0) rootTag = "LinearLayout";
        hi root = new hi(rootTag);
        root.a("android", "layout_width", "match_parent");
        root.a("android", "layout_height", "match_parent");
        root.a("android", "fitsSystemWindows", "true");
        if (rootTag.endsWith("LinearLayout")) {
            root.a("android", "orientation", "vertical");
        }

        for (ViewBean v : childrenOf("root")) {
            this.b(root, v, ViewBeanXmlRegistry.C_LINEAR, 0);
        }

        // injected attributes for the content root (the LinearLayout that holds the user's views)
        inject(root, "root");

        // AndroidX off -> no CoordinatorLayout/AppBar/Toolbar/FAB/Drawer, only the LinearLayout root
        boolean chrome = this.androidX && this.a != null && this.a.k && this.b != null && this.b.fileType == 0;
        if (chrome) {
            if (this.b.hasActivityOption(1)) {
                root.a("app", "layout_behavior", "@string/appbar_scrolling_view_behavior");
            }
            if (this.b.hasActivityOption(1) || this.b.hasActivityOption(8)) {
                hi coord = new hi(tCoordinator());
                coord.a("android", "layout_width", "match_parent");
                coord.a("android", "layout_height", "match_parent");
                inject(coord, "coordinatorlayout");
                this.e = coord;
            }
            if (this.b.hasActivityOption(1)) {
                hi toolbar = new hi(tToolbar());
                toolbar.a("android", "id", "@+id/_toolbar");
                toolbar.a("android", "layout_width", "match_parent");
                toolbar.a("android", "layout_height", "?attr/actionBarSize");
                toolbar.a("android", "background", "?attr/colorPrimary");
                toolbar.a("app", "popupTheme", "@style/AppTheme.PopupOverlay");
                hi appBar = new hi(tAppBar());
                appBar.a("android", "layout_width", "match_parent");
                appBar.a("android", "layout_height", "wrap_content");
                appBar.a("android", "theme", "@style/AppTheme.AppBarOverlay");
                inject(toolbar, "toolbar");
                inject(appBar, "appbarlayout");
                appBar.a(toolbar);
                this.e.a(appBar);
                this.e.a(root);
            } else if (this.e == null) {
                this.e = root;
            } else {
                this.e.a(root);
            }
            if (this.b.hasActivityOption(8)) {
                this.a(this.e, this.c);
            }
            if (this.b.hasActivityOption(4)) {
                hi drawer = new hi(tDrawer());
                drawer.a("android", "id", "@+id/_drawer");
                drawer.a("android", "layout_width", "match_parent");
                drawer.a("android", "layout_height", "match_parent");
                drawer.a("tools", "openDrawer", "start");
                inject(drawer, "drawerlayout");
                drawer.a(this.e);
                hi nav = new hi("LinearLayout");
                nav.a("android", "id", "@+id/_nav_view");
                nav.a("android", "layout_width", "320dp");
                nav.a("android", "layout_height", "match_parent");
                nav.a("android", "layout_gravity", "start");
                nav.a("android", "background", "#EEEEEE");
                inject(nav, "navigationdrawer");
                hi include = new hi("include", true);
                include.a("", "layout", "@layout/_drawer_" + this.b.fileName);
                nav.a(include);
                drawer.a(nav);
                this.e = drawer;
            }
        } else {
            this.e = root;
        }

        this.e.a(0, "xmlns", "tools", "http://schemas.android.com/tools");
        this.e.a(0, "xmlns", "app", "http://schemas.android.com/apk/res-auto");
        this.e.a(0, "xmlns", "android", "http://schemas.android.com/apk/res/android");
    }

    /** Activity FAB (the "_fab" ViewBean of an activity with the FAB option). */
    protected void a(hi var1, ViewBean var2) {
        if (var2 == null) return;
        hi fab = new hi(tFab());
        fab.a("android", "id", "@+id/" + var2.id);
        fab.a("android", "layout_width", "wrap_content");
        fab.a("android", "layout_height", "wrap_content");
        this.c(fab, var2);
        this.k(fab, var2);
        if (var2.image != null && var2.image.resName != null && var2.image.resName.length() > 0
                && !var2.image.resName.equals("NONE")) {
            fab.a("app", "srcCompat", "@drawable/" + var2.image.resName.toLowerCase());
        }
        this.g(fab, var2);
        inject(fab, "fab");
        var1.a(fab);
    }

    // ------------------------------------------------------------------ one view

    protected void b(hi var1, ViewBean var2) {
        int parentKind = ViewBeanXmlRegistry.C_LINEAR;
        if (!isRootParent(var2.parent)) {
            ViewBean p = this.byId.get(var2.parent);
            parentKind = p == null ? ViewBeanXmlRegistry.C_LINEAR : ViewBeanXmlRegistry.containerKind(p.type);
        }
        this.b(var1, var2, parentKind, 0);
    }

    private void b(hi parent, ViewBean v, int parentKind, int depth) {
        if (v == null || v.id == null || depth > 64) return;
        Spec s = spec(v);
        if (s == null) {
            this.skipped.add(v.id + " (type " + v.type + ")");
            return;
        }

        hi n = new hi(s.tag);
        n.a("android", "id", "@+id/" + v.id);

        if (this.b != null && this.b.fileType == 1 && s.has(ViewBeanXmlRegistry.F_NOFOCUS_IN_ITEM)) {
            n.a("android", "focusable", "false");
        }
        if (s.style != null) {
            n.a(null, "style", s.style);
        }

        if (v.layout != null) {
            n.a("android", "layout_width", dimen(v.layout.width));
            n.a("android", "layout_height", dimen(v.layout.height));
        } else {
            n.a("android", "layout_width", "wrap_content");
            n.a("android", "layout_height", "wrap_content");
        }

        if (v.layout != null) {
            this.c(n, v);
            this.d(n, v);
            this.m(n, v);
        }

        if (s.has(ViewBeanXmlRegistry.F_GRAVITY) && v.layout != null) {
            this.j(n, v);
        }
        if (s.container == ViewBeanXmlRegistry.C_LINEAR && v.layout != null) {
            this.l(n, v);
            this.i(n, v);
        }
        if (s.has(ViewBeanXmlRegistry.F_TEXT) && v.text != null) {
            this.e(n, v);
        } else if (s.has(ViewBeanXmlRegistry.F_EDIT) && v.text != null) {
            this.e(n, v);
        }
        if (s.has(ViewBeanXmlRegistry.F_IMAGE) && v.image != null) {
            this.f(n, v);
        }

        this.g(n, v);

        // parent dependent attributes
        if (v.layout != null) {
            if (parentKind == ViewBeanXmlRegistry.C_LINEAR) {
                this.k(n, v);
                this.h(n, v);
            } else if (parentKind == ViewBeanXmlRegistry.C_FRAME) {
                this.k(n, v);
            }
        }

        if (this.emitInternalAttrs && v.customView != null && v.customView.length() > 0
                && !"none".equalsIgnoreCase(v.customView)) {
            n.set("app", "customView", v.customView);
        }

        this.applyExtraAttrs(n, v);

        if (s.isContainer()) {
            for (ViewBean child : childrenOf(v.id)) {
                this.b(n, child, s.container, depth + 1);
            }
        }
        parent.a(n);
    }

    private static String dimen(int value) {
        if (value == -1) return "match_parent";
        if (value == -2) return "wrap_content";
        return value + "dp";
    }

    /**
     * Extra attrs for XML — same idea as writing layout.width:
     *   1) WidgetAttrBean fields (primary, like LayoutBean)
     *   2) attrs map / inject
     */
    private void applyExtraAttrs(hi n, ViewBean v) {
        if (v == null) return;
        try {
            applyExtraAttrsInner(n, v);
        } catch (Throwable _t) {
            android.util.Log.e("BL_XML", "attrs failed for view id=" + v.id + " type=" + v.type, _t);
        }
    }

    private void applyExtraAttrsInner(hi n, ViewBean v) {

        // 1) WidgetAttrBean — first-class fields (survives Gson like layout.width)
        try {
            if (v.attr != null && !v.attr.isEmpty()) {
                String[] names = com.nexusteam.internal.beans.WidgetAttrBean.NAMES;
                for (int i = 0; i < names.length; i++) {
                    String key = names[i];
                    String val = v.attr.get(key);
                    if (val == null || val.length() == 0) continue;
                    writeAttr(n, key, val);
                }
            }
        } catch (Throwable ignored) {}

        // 1a-2) WidgetAttrBean.extras — jo attribute names NAMES me nahi hain wo bhi XML me jayein
        try {
            if (v.attr != null && v.attr.extras != null && !v.attr.extras.isEmpty()) {
                for (Map.Entry<String, String> en : v.attr.extras.entrySet()) {
                    String key = en.getKey();
                    String val = en.getValue();
                    if (key == null || val == null) continue;
                    key = key.trim();
                    if (key.length() == 0 || key.startsWith("xmlns")) continue;
                    writeAttr(n, key, val);
                }
            }
        } catch (Throwable ignored) {}

        // 1b) parentAttributes — Sketchware ke view file me RelativeLayout ke rules
        //     (android:layout_below, android:layout_alignParentStart, android:layout_centerInParent
        //     ...) isi map me aate hain. Ye bean me store hote hain, par pehle XML me likhe hi nahi
        //     jaate the, isliye restore ke baad attributes gayab/galat dikhte the.
        try {
            if (v.parentAttributes != null && !v.parentAttributes.isEmpty()) {
                for (Map.Entry<String, String> en : v.parentAttributes.entrySet()) {
                    String key = en.getKey();
                    String val = en.getValue();
                    if (key == null || val == null) continue;
                    key = key.trim();
                    if (key.length() == 0 || key.startsWith("xmlns")) continue;
                    writeAttr(n, key, val);
                }
            }
        } catch (Throwable ignored) {}

        // 1c) extras — jo attribute keys bean ke kisi field me nahi thi (BeanExtras bharta hai).
        //     Isse Sketchware ke doosre versions / forks ke attributes bhi XML me jate hain.
        try {
            if (v.extras != null && !v.extras.isEmpty()) {
                for (Map.Entry<String, String> en : v.extras.entrySet()) {
                    String key = en.getKey();
                    String val = en.getValue();
                    if (key == null || val == null) continue;
                    key = key.trim();
                    if (key.length() == 0 || key.startsWith("xmlns")) continue;
                    writeAttr(n, key, val);
                }
            }
        } catch (Throwable ignored) {}

        // 2) attrs map + inject hydrate
        try { ViewAttrs.hydrate(v); } catch (Throwable ignored) {}
        if (v.attrs == null || v.attrs.isEmpty()) return;
        for (Map.Entry<String, String> en : v.attrs.entrySet()) {
            String key = en.getKey();
            String val = en.getValue();
            if (key == null || val == null || val.length() == 0) continue;
            key = key.trim();
            if (key.length() == 0 || ViewBeanXmlRegistry.ATTR_TAG.equals(key) || key.startsWith("xmlns")) continue;
            writeAttr(n, key, val);
        }
    }

    /** RelativeLayout ke wo attributes jinki value ek view id hoti hai. */
    private static final java.util.HashSet<String> ID_ATTRS = new java.util.HashSet<String>(java.util.Arrays.asList(
            "layout_below", "layout_above", "layout_toLeftOf", "layout_toRightOf",
            "layout_toStartOf", "layout_toEndOf", "layout_alignLeft", "layout_alignRight",
            "layout_alignStart", "layout_alignEnd", "layout_alignTop", "layout_alignBottom",
            "layout_alignBaseline"));

    /**
     * @id/ prefix lagata hai jab value sirf id ka naam ho. Warna aapt deta hai:
     * "'fabAddView' is incompatible with attribute layout_below (attr) reference".
     */
    private static String fixIdValue(String name, String val) {
        if (val == null) return null;
        String v = val.trim();
        if (v.length() == 0) return v;
        if (v.startsWith("@") || v.startsWith("?")) return v;
        if ("true".equalsIgnoreCase(v) || "false".equalsIgnoreCase(v)) return v;
        if (v.matches("-?\\d+(\\.\\d+)?")) return v;
        if (name != null && ID_ATTRS.contains(name)) {
            return "@id/" + v;
        }
        return v;
    }

    private void writeAttr(hi n, String key, String val) {
        String ns = "android";
        String name = key;
        int colon = key.indexOf(':');
        if (colon > 0) {
            ns = key.substring(0, colon);
            name = key.substring(colon + 1);
        } else if (key.startsWith("lottie_")) {
            // Lottie ke attributes app: namespace me hote hain (app:lottie_autoPlay ...).
            ns = "app";
        } else if (!"style".equals(key)) {
            // koi attribute chhupe na — bina namespace wali key waise hi likhi jaati hai.
            ns = "";
        } else if ("style".equals(key)) {
            // style="@style/Widget.Material3.Button.TonalButton" has no namespace; writing it as
            // android:style="..." would be an unknown attribute and the variant would be lost
            ns = "";
        }
        if (name.length() == 0) return;
        n.set(ns, name, escapeAttr(fixIdValue(name, materialColorAttr(name, val))));
    }

    /**
     * attrs map me pada hex colour ("#FF6750A4") — toggle ON ho to theme attribute
     * ("?attr/colorPrimary") me badal do. Reference (@color/x, ?attr/x) aur non-colour
     * values ko waise hi chhod dete hain.
     */
    private String materialColorAttr(String name, String val) {
        if (val == null) return null;
        String v = val.trim();
        if (v.length() < 4 || v.charAt(0) != '#') return val;
        if (v.length() != 4 && v.length() != 7 && v.length() != 9) return val;
        try {
            String sc = scId();
            if (sc == null || !MaterialColorAttrs.isEnabled(sc)) return val;
            Integer argb = MaterialColorAttrs.parseColor(v);
            if (argb == null) return val;
            if (argb.intValue() == 0 || argb.intValue() == 0xFFFFFF) return val;  // transparent / none
            String role = MaterialColorAttrs.roleFor(name, argb.intValue());
            if (role == null) return val;
            return "?attr/" + role;
        } catch (Throwable ignored) {
            return val;
        }
    }

    private static String escapeAttr(String s) {
        return s.replace("&", "&amp;").replace("\"", "&quot;").replace("<", "&lt;");
    }

    // ------------------------------------------------------------------ attribute groups

    public void c(hi hiVar, ViewBean viewBean) {
        if (viewBean.layout.marginLeft == viewBean.layout.marginRight
                && viewBean.layout.marginTop == viewBean.layout.marginBottom
                && viewBean.layout.marginLeft == viewBean.layout.marginTop
                && viewBean.layout.marginLeft > 0) {
            hiVar.a("android", "layout_margin", String.valueOf(viewBean.layout.marginLeft) + "dp");
            return;
        }
        if (viewBean.layout.marginLeft > 0) {
            hiVar.a("android", "layout_marginLeft", String.valueOf(viewBean.layout.marginLeft) + "dp");
        }
        if (viewBean.layout.marginTop > 0) {
            hiVar.a("android", "layout_marginTop", String.valueOf(viewBean.layout.marginTop) + "dp");
        }
        if (viewBean.layout.marginRight > 0) {
            hiVar.a("android", "layout_marginRight", String.valueOf(viewBean.layout.marginRight) + "dp");
        }
        if (viewBean.layout.marginBottom > 0) {
            hiVar.a("android", "layout_marginBottom", String.valueOf(viewBean.layout.marginBottom) + "dp");
        }
    }

    public void d(hi hiVar, ViewBean viewBean) {
        if (viewBean.layout.paddingLeft == viewBean.layout.paddingRight
                && viewBean.layout.paddingTop == viewBean.layout.paddingBottom
                && viewBean.layout.paddingLeft == viewBean.layout.paddingTop
                && viewBean.layout.paddingLeft > 0) {
            hiVar.a("android", "padding", String.valueOf(viewBean.layout.paddingLeft) + "dp");
            return;
        }
        if (viewBean.layout.paddingLeft > 0) {
            hiVar.a("android", "paddingLeft", String.valueOf(viewBean.layout.paddingLeft) + "dp");
        }
        if (viewBean.layout.paddingTop > 0) {
            hiVar.a("android", "paddingTop", String.valueOf(viewBean.layout.paddingTop) + "dp");
        }
        if (viewBean.layout.paddingRight > 0) {
            hiVar.a("android", "paddingRight", String.valueOf(viewBean.layout.paddingRight) + "dp");
        }
        if (viewBean.layout.paddingBottom > 0) {
            hiVar.a("android", "paddingBottom", String.valueOf(viewBean.layout.paddingBottom) + "dp");
        }
    }

    /** Escapes a literal for android:text / android:hint. */
    private String a(String str) {
        if (str == null) return "";
        // A LEADING @ or ? is a resource reference (@string/x, ?attr/x) — Android wants it raw.
        // Escaping it wrote android:text="\@string/x", which is literal text in the APK (and is
        // exactly where the stray "\@string/..." values came from).
        boolean reference = str.startsWith("@") || str.startsWith("?");
        CharBuffer buf = CharBuffer.wrap(str);
        StringBuilder out = new StringBuilder();
        boolean first = true;
        while (buf.hasRemaining()) {
            char ch = buf.get();
            if (first && reference) {
                out.append(ch);
                first = false;
                continue;
            }
            first = false;
            if (ch == '?') {
                out.append("\\?");
            } else if (ch == '@') {
                out.append("\\@");
            } else if (ch == '"') {
                out.append("&quot;");
            } else if (ch == '&') {
                out.append("&amp;");
            } else if (ch == '<') {
                out.append("&lt;");
            } else if (ch == '>') {
                out.append("&gt;");
            } else if (ch == '\n') {
                out.append("\\n");
            } else {
                out.append(ch);
            }
        }
        return out.toString();
    }

    public void e(hi hiVar, ViewBean viewBean) {
        Spec s = spec(viewBean);
        int flags = s == null ? 0 : s.flags;
        TextBean t = viewBean.text;
        if (t.text != null && t.text.length() > 0) {
            hiVar.a("android", "text", a(t.text));
        }
        if (t.textSize > 0) {
            hiVar.a("android", "textSize", String.valueOf(t.textSize) + "sp");
        }
        if (t.textType == TextBean.TEXT_TYPE_BOLD) {
            hiVar.a("android", "textStyle", "bold");
        } else if (t.textType == TextBean.TEXT_TYPE_ITALIC) {
            hiVar.a("android", "textStyle", "italic");
        } else if (t.textType == TextBean.TEXT_TYPE_BOLDITALIC) {
            hiVar.a("android", "textStyle", "bold|italic");
        }
        if (t.textColor != 0) {
            hiVar.a("android", "textColor", this.color("android:textColor", t.textColor));
        }
        if ((flags & ViewBeanXmlRegistry.F_EDIT) != 0) {
            if (t.hint != null && t.hint.length() > 0) {
                hiVar.a("android", "hint", a(t.hint));
            }
            if (t.hintColor != 0) {
                hiVar.a("android", "textColorHint", this.color("android:textColorHint", t.hintColor));
            }
            if (t.singleLine != 0) {
                hiVar.a("android", "singleLine", "true");
            }
            if (t.line > 0) {
                hiVar.a("android", "lines", String.valueOf(t.line));
            }
            if (t.inputType != TextBean.INPUT_TYPE_TEXT) {
                hiVar.a("android", "inputType", fa.a("property_input_type", t.inputType));
            }
            if (t.imeOption != TextBean.IME_OPTION_NORMAL) {
                if (t.imeOption == TextBean.IME_OPTION_NONE) {
                    hiVar.a("android", "imeOptions", "actionNone");
                } else if (t.imeOption == TextBean.IME_OPTION_GO) {
                    hiVar.a("android", "imeOptions", "actionGo");
                } else if (t.imeOption == TextBean.IME_OPTION_SEARCH) {
                    hiVar.a("android", "imeOptions", "actionSearch");
                } else if (t.imeOption == TextBean.IME_OPTION_SEND) {
                    hiVar.a("android", "imeOptions", "actionSend");
                } else if (t.imeOption == TextBean.IME_OPTION_NEXT) {
                    hiVar.a("android", "imeOptions", "actionNext");
                } else if (t.imeOption == TextBean.IME_OPTION_DONE) {
                    hiVar.a("android", "imeOptions", "actionDone");
                }
            }
        }
        if ((flags & ViewBeanXmlRegistry.F_PLAIN_TEXT) != 0) {
            if (t.singleLine != 0) {
                hiVar.a("android", "singleLine", "true");
            }
            if (t.line > 0) {
                hiVar.a("android", "lines", String.valueOf(t.line));
            }
        }
    }

    public void f(hi hiVar, ViewBean viewBean) {
        ImageBean img = viewBean.image;
        if (img.resName != null && img.resName.length() > 0 && !"NONE".equals(img.resName)) {
            hiVar.a("android", "src", "@drawable/" + img.resName.toLowerCase());
        }
        String st = img.scaleType;
        if (st == null) return;
        if (st.equals(ImageBean.SCALE_TYPE_CENTER)) {
            hiVar.a("android", "scaleType", "center");
        } else if (st.equals(ImageBean.SCALE_TYPE_FIT_XY)) {
            hiVar.a("android", "scaleType", "fitXY");
        } else if (st.equals(ImageBean.SCALE_TYPE_FIT_START)) {
            hiVar.a("android", "scaleType", "fitStart");
        } else if (st.equals(ImageBean.SCALE_TYPE_FIT_END)) {
            hiVar.a("android", "scaleType", "fitEnd");
        } else if (st.equals(ImageBean.SCALE_TYPE_FIT_CENTER)) {
            hiVar.a("android", "scaleType", "fitCenter");
        } else if (st.equals(ImageBean.SCALE_TYPE_CENTER_CROP)) {
            hiVar.a("android", "scaleType", "centerCrop");
        } else if (st.equals(ImageBean.SCALE_TYPE_CENTER_INSIDE)) {
            hiVar.a("android", "scaleType", "centerInside");
        }
    }

    private static String dp(float value) {
        if (value == (float) Math.rint(value)) {
            return String.valueOf((int) value) + "dp";
        }
        return String.valueOf(value) + "dp";
    }

    public void g(hi hiVar, ViewBean viewBean) {
        Spec s = spec(viewBean);
        int flags = s == null ? 0 : s.flags;

        if (viewBean.enabled == 0) {
            hiVar.a("android", "enabled", "false");
        }
        if (viewBean.clickable == 0) {
            hiVar.a("android", "clickable", "false");
        }
        if (viewBean.image != null && viewBean.image.rotate != 0) {
            hiVar.a("android", "rotation", String.valueOf(viewBean.image.rotate));
        }
        if (1.0f != viewBean.alpha) {
            hiVar.a("android", "alpha", String.valueOf(viewBean.alpha));
        }
        if (0.0f != viewBean.translationX) {
            hiVar.a("android", "translationX", String.valueOf(viewBean.translationX) + "dp");
        }
        if (0.0f != viewBean.translationY) {
            hiVar.a("android", "translationY", String.valueOf(viewBean.translationY) + "dp");
        }
        if (1.0f != viewBean.scaleX) {
            hiVar.a("android", "scaleX", String.valueOf(viewBean.scaleX));
        }
        if (1.0f != viewBean.scaleY) {
            hiVar.a("android", "scaleY", String.valueOf(viewBean.scaleY));
        }
        if ((flags & ViewBeanXmlRegistry.F_CHECKABLE) != 0 && 1 == viewBean.checked) {
            hiVar.a("android", "checked", "true");
        }

        // classic ProgressBar (8) / SeekBar (14)
        if ((flags & ViewBeanXmlRegistry.F_PROGRESS) != 0) {
            if (viewBean.progress > 0) {
                hiVar.a("android", "progress", String.valueOf(viewBean.progress));
            }
            if (100 != viewBean.max) {
                hiVar.a("android", "max", String.valueOf(viewBean.max));
            }
            if (viewBean.type == 8) {
                if (viewBean.indeterminate != null && viewBean.indeterminate.length() > 0) {
                    hiVar.a("android", "indeterminate", viewBean.indeterminate);
                }
                if (viewBean.progressStyle != null && viewBean.progressStyle.length() > 0) {
                    hiVar.a(null, "style", viewBean.progressStyle);
                }
            }
        }
        // Material progress indicators
        if ((flags & ViewBeanXmlRegistry.F_PROGRESS_MD) != 0) {
            if ("true".equals(viewBean.indeterminate)) {
                hiVar.a("android", "indeterminate", "true");
            } else {
                if (viewBean.progress > 0) {
                    hiVar.a("android", "progress", String.valueOf(viewBean.progress));
                }
                if (100 != viewBean.max) {
                    hiVar.a("android", "max", String.valueOf(viewBean.max));
                }
            }
        }
        if ((flags & ViewBeanXmlRegistry.F_CALENDAR) != 0 && viewBean.firstDayOfWeek != 1) {
            hiVar.a("android", "firstDayOfWeek", String.valueOf(viewBean.firstDayOfWeek));
        }
        if ((flags & ViewBeanXmlRegistry.F_SPINNER) != 0) {
            if (viewBean.spinnerMode == 1) {
                hiVar.a("android", "spinnerMode", "dropdown");
            } else if (viewBean.spinnerMode == 0) {
                hiVar.a("android", "spinnerMode", "dialog");
            }
        }
        if ((flags & ViewBeanXmlRegistry.F_LISTLIKE) != 0) {
            if (1 != viewBean.dividerHeight) {
                hiVar.a("android", "dividerHeight", viewBean.dividerHeight + "dp");
            }
            if (viewBean.dividerHeight == 0) {
                hiVar.a("android", "divider", "@null");
            }
            if (viewBean.choiceMode == 0) {
                hiVar.a("android", "choiceMode", "none");
            } else if (viewBean.choiceMode == 1) {
                hiVar.a("android", "choiceMode", "singleChoice");
            } else if (viewBean.choiceMode == 2) {
                hiVar.a("android", "choiceMode", "multipleChoice");
            }
        }
        if ((flags & ViewBeanXmlRegistry.F_AD) != 0) {
            if (viewBean.adSize == null || viewBean.adSize.length() <= 0) {
                hiVar.a("app", "adSize", "SMART_BANNER");
            } else {
                hiVar.a("app", "adSize", viewBean.adSize);
            }
            String unit = (viewBean.adUnitId != null && viewBean.adUnitId.length() > 0)
                    ? viewBean.adUnitId : (this.a != null ? this.a.q : "");
            hiVar.a("app", "adUnitId", unit);
        }
        if ((flags & ViewBeanXmlRegistry.F_FAB) != 0 && viewBean.image != null
                && viewBean.image.resName != null && viewBean.image.resName.length() > 0
                && !"NONE".equals(viewBean.image.resName)) {
            hiVar.a("app", "srcCompat", "@drawable/" + viewBean.image.resName.toLowerCase());
        }
        if ((flags & ViewBeanXmlRegistry.F_SLIDER) != 0) {
            float from = viewBean.sliderValueFrom;
            float to = viewBean.sliderValueTo;
            if (to <= from) {
                to = from + 100.0f; // Slider throws at runtime when valueTo <= valueFrom
            }
            float val = Math.max(from, Math.min(to, viewBean.sliderValue));
            hiVar.a("android", "valueFrom", String.valueOf(from));
            hiVar.a("android", "valueTo", String.valueOf(to));
            hiVar.a("android", "value", String.valueOf(val));
        }
        if ((flags & ViewBeanXmlRegistry.F_RATING) != 0) {
            if (viewBean.numStars > 0) {
                hiVar.a("android", "numStars", String.valueOf(viewBean.numStars));
            }
            if (viewBean.rating != 0.0f) {
                hiVar.a("android", "rating", String.valueOf(viewBean.rating));
            }
        }
        if ((flags & ViewBeanXmlRegistry.F_CARD) != 0) {
            hiVar.a("app", "cardCornerRadius", dp(viewBean.cardCornerRadius));
            hiVar.a("app", "cardElevation", dp(viewBean.cardElevation));
        }
        if ((flags & ViewBeanXmlRegistry.F_LAYOUT_HINT) != 0 && viewBean.text != null
                && viewBean.text.hint != null && viewBean.text.hint.length() > 0) {
            hiVar.a("android", "hint", a(viewBean.text.hint));
        }
    }

    public void h(hi hiVar, ViewBean viewBean) {
        if (viewBean.layout.weight > 0) {
            hiVar.a("android", "layout_weight", String.valueOf(viewBean.layout.weight));
        }
    }

    public void i(hi hiVar, ViewBean viewBean) {
        if (viewBean.layout.weightSum > 0) {
            hiVar.a("android", "weightSum", String.valueOf(viewBean.layout.weightSum));
        }
    }

    private static String gravityString(int g) {
        StringBuilder sb = new StringBuilder();
        int horizontal = g & 7;
        int vertical = g & 112;
        if (horizontal == 1) {
            sb.append("center_horizontal");
        } else {
            if ((horizontal & 3) == 3) {
                sb.append("left");
            }
            if ((horizontal & 5) == 5) {
                if (sb.length() > 0) sb.append('|');
                sb.append("right");
            }
        }
        if (vertical == 16) {
            if (sb.length() > 0) sb.append('|');
            sb.append("center_vertical");
        } else {
            if ((vertical & 48) == 48) {
                if (sb.length() > 0) sb.append('|');
                sb.append("top");
            }
            if ((vertical & 80) == 80) {
                if (sb.length() > 0) sb.append('|');
                sb.append("bottom");
            }
        }
        return sb.toString();
    }

    public void j(hi hiVar, ViewBean viewBean) {
        if (viewBean.layout.gravity != 0) {
            String str = gravityString(viewBean.layout.gravity);
            if (str.length() > 0) {
                hiVar.a("android", "gravity", str);
            }
        }
    }

    public void k(hi hiVar, ViewBean viewBean) {
        if (viewBean.layout.layoutGravity != 0) {
            String str = gravityString(viewBean.layout.layoutGravity);
            if (str.length() > 0) {
                hiVar.a("android", "layout_gravity", str);
            }
        }
    }

    public void l(hi hiVar, ViewBean viewBean) {
        if (viewBean.layout.orientation == 0) {
            hiVar.a("android", "orientation", "horizontal");
        } else if (viewBean.layout.orientation == 1) {
            hiVar.a("android", "orientation", "vertical");
        }
    }

    public void m(hi hiVar, ViewBean viewBean) {
        Spec s = spec(viewBean);
        boolean card = s != null && s.has(ViewBeanXmlRegistry.F_CARD);
        String res = viewBean.layout.backgroundResource;
        if (res != null && res.length() > 0 && !"none".equalsIgnoreCase(res)) {
            hiVar.a("android", "background",
                    String.format("@drawable/%s", res.endsWith(".9") ? res.replaceAll("\\.9", "") : res));
            return;
        }
        if (viewBean.layout.backgroundColor == 16777215) {
            return;
        }
        String ns = card ? "app" : "android";
        String name = card ? "cardBackgroundColor" : "background";
        if (viewBean.layout.backgroundColor == 0) {
            hiVar.a(ns, name, "@android:color/transparent");
        } else {
            hiVar.a(ns, name, this.color(ns + ":" + name, viewBean.layout.backgroundColor));
        }
    }
}
