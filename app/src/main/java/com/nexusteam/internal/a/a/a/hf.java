package com.nexusteam.internal;

import com.nexusteam.internal.hg;
import android.util.Pair;
import com.nexusteam.internal.beans.BlockBean;
import com.nexusteam.internal.beans.ComponentBean;
import com.nexusteam.internal.beans.EventBean;
import com.nexusteam.internal.beans.ProjectFileBean;
import com.nexusteam.internal.beans.ViewBean;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class hf {
    private static String b = "\r\n";

    ArrayList<String> f258a = new ArrayList<>();
    private String c;
    private ProjectFileBean d;
    private lw e;
    private hd f;
    private es g;
    private ArrayList<String> h = new ArrayList<>();
    private ArrayList<String> i = new ArrayList<>();
    private ArrayList<String> j = new ArrayList<>();
    private ArrayList<String> k = new ArrayList<>();
    private ArrayList<String> l = new ArrayList<>();
    private ArrayList<String> m = new ArrayList<>();
    private ArrayList<String> n = new ArrayList<>();
    private String o = "";
    private ArrayList<String> p = new ArrayList<>();
    private ArrayList<String> q = new ArrayList<>();
    private ArrayList<String> r = new ArrayList<>();
    // AndroidX additions: adapter classes (s) and adapter wiring lines for initialize() (t)
    private ArrayList<String> s = new ArrayList<>();
    private ArrayList<String> t = new ArrayList<>();
    private static final HashMap<String, String> LEGACY_TO_ANDROIDX = new HashMap<>();
    private static final HashMap<String, String> WIDGET_IMPORTS = new HashMap<>();

    static {
        LEGACY_TO_ANDROIDX.put("android.support.v7.app.AppCompatActivity", "androidx.appcompat.app.AppCompatActivity");
        LEGACY_TO_ANDROIDX.put("android.support.v7.app.ActionBarDrawerToggle", "androidx.appcompat.app.ActionBarDrawerToggle");
        LEGACY_TO_ANDROIDX.put("android.support.v7.app.AlertDialog", "androidx.appcompat.app.AlertDialog");
        LEGACY_TO_ANDROIDX.put("android.support.v7.widget.Toolbar", "androidx.appcompat.widget.Toolbar");
        LEGACY_TO_ANDROIDX.put("android.support.v7.widget.RecyclerView", "androidx.recyclerview.widget.RecyclerView");
        LEGACY_TO_ANDROIDX.put("android.support.v7.widget.LinearLayoutManager", "androidx.recyclerview.widget.LinearLayoutManager");
        LEGACY_TO_ANDROIDX.put("android.support.v7.widget.CardView", "androidx.cardview.widget.CardView");
        LEGACY_TO_ANDROIDX.put("android.support.design.widget.FloatingActionButton", "com.google.android.material.floatingactionbutton.FloatingActionButton");
        LEGACY_TO_ANDROIDX.put("android.support.design.widget.TabLayout", "com.google.android.material.tabs.TabLayout");
        LEGACY_TO_ANDROIDX.put("android.support.design.widget.Snackbar", "com.google.android.material.snackbar.Snackbar");
        LEGACY_TO_ANDROIDX.put("android.support.design.widget.AppBarLayout", "com.google.android.material.appbar.AppBarLayout");
        LEGACY_TO_ANDROIDX.put("android.support.design.widget.CoordinatorLayout", "androidx.coordinatorlayout.widget.CoordinatorLayout");
        LEGACY_TO_ANDROIDX.put("android.support.design.widget.BottomNavigationView", "com.google.android.material.bottomnavigation.BottomNavigationView");
        LEGACY_TO_ANDROIDX.put("android.support.design.widget.NavigationView", "com.google.android.material.navigation.NavigationView");
        LEGACY_TO_ANDROIDX.put("android.support.design.widget.TextInputLayout", "com.google.android.material.textfield.TextInputLayout");
        LEGACY_TO_ANDROIDX.put("android.support.v4.view.GravityCompat", "androidx.core.view.GravityCompat");
        LEGACY_TO_ANDROIDX.put("android.support.v4.view.ViewPager", "androidx.viewpager.widget.ViewPager");
        LEGACY_TO_ANDROIDX.put("android.support.v4.widget.DrawerLayout", "androidx.drawerlayout.widget.DrawerLayout");
        LEGACY_TO_ANDROIDX.put("android.support.v4.widget.SwipeRefreshLayout", "androidx.swiperefreshlayout.widget.SwipeRefreshLayout");
        LEGACY_TO_ANDROIDX.put("android.support.v4.content.FileProvider", "androidx.core.content.FileProvider");
        LEGACY_TO_ANDROIDX.put("android.support.v4.content.ContextCompat", "androidx.core.content.ContextCompat");
        LEGACY_TO_ANDROIDX.put("android.support.v4.app.ActivityCompat", "androidx.core.app.ActivityCompat");
        LEGACY_TO_ANDROIDX.put("android.support.v4.app.NotificationCompat", "androidx.core.app.NotificationCompat");
        LEGACY_TO_ANDROIDX.put("android.support.v4.app.Fragment", "androidx.fragment.app.Fragment");
        LEGACY_TO_ANDROIDX.put("android.support.v4.app.FragmentActivity", "androidx.fragment.app.FragmentActivity");
        LEGACY_TO_ANDROIDX.put("android.support.v4.app.FragmentManager", "androidx.fragment.app.FragmentManager");
        LEGACY_TO_ANDROIDX.put("android.support.v4.app.FragmentPagerAdapter", "androidx.fragment.app.FragmentPagerAdapter");
        LEGACY_TO_ANDROIDX.put("android.support.v4.app.FragmentStatePagerAdapter", "androidx.fragment.app.FragmentStatePagerAdapter");
        LEGACY_TO_ANDROIDX.put("android.support.annotation.NonNull", "androidx.annotation.NonNull");
        LEGACY_TO_ANDROIDX.put("android.support.annotation.Nullable", "androidx.annotation.Nullable");

        WIDGET_IMPORTS.put("RecyclerView", "androidx.recyclerview.widget.RecyclerView");
        WIDGET_IMPORTS.put("ViewPager", "androidx.viewpager.widget.ViewPager");
        WIDGET_IMPORTS.put("ViewPager2", "androidx.viewpager2.widget.ViewPager2");
        WIDGET_IMPORTS.put("CardView", "androidx.cardview.widget.CardView");
        WIDGET_IMPORTS.put("ConstraintLayout", "androidx.constraintlayout.widget.ConstraintLayout");
        WIDGET_IMPORTS.put("CoordinatorLayout", "androidx.coordinatorlayout.widget.CoordinatorLayout");
        WIDGET_IMPORTS.put("NestedScrollView", "androidx.core.widget.NestedScrollView");
        WIDGET_IMPORTS.put("SwipeRefreshLayout", "androidx.swiperefreshlayout.widget.SwipeRefreshLayout");
        WIDGET_IMPORTS.put("TabLayout", "com.google.android.material.tabs.TabLayout");
        WIDGET_IMPORTS.put("BottomNavigationView", "com.google.android.material.bottomnavigation.BottomNavigationView");
        WIDGET_IMPORTS.put("NavigationView", "com.google.android.material.navigation.NavigationView");
        WIDGET_IMPORTS.put("MaterialButton", "com.google.android.material.button.MaterialButton");
        WIDGET_IMPORTS.put("MaterialCardView", "com.google.android.material.card.MaterialCardView");
        WIDGET_IMPORTS.put("TextInputLayout", "com.google.android.material.textfield.TextInputLayout");
        WIDGET_IMPORTS.put("TextInputEditText", "com.google.android.material.textfield.TextInputEditText");
        WIDGET_IMPORTS.put("Chip", "com.google.android.material.chip.Chip");
        WIDGET_IMPORTS.put("ChipGroup", "com.google.android.material.chip.ChipGroup");
        WIDGET_IMPORTS.put("SwitchMaterial", "com.google.android.material.switchmaterial.SwitchMaterial");
        WIDGET_IMPORTS.put("Slider", "com.google.android.material.slider.Slider");
        WIDGET_IMPORTS.put("CollapsingToolbarLayout", "com.google.android.material.appbar.CollapsingToolbarLayout");
        WIDGET_IMPORTS.put("MaterialToolbar", "com.google.android.material.appbar.MaterialToolbar");
        WIDGET_IMPORTS.put("BottomAppBar", "com.google.android.material.bottomappbar.BottomAppBar");
        WIDGET_IMPORTS.put("ShapeableImageView", "com.google.android.material.imageview.ShapeableImageView");
        WIDGET_IMPORTS.put("CircularProgressIndicator", "com.google.android.material.progressindicator.CircularProgressIndicator");
        WIDGET_IMPORTS.put("LinearProgressIndicator", "com.google.android.material.progressindicator.LinearProgressIndicator");
    }

    public hf(es esVar, ProjectFileBean projectFileBean, lw lwVar) {
        this.c = esVar.f124a;
        this.g = esVar;
        this.d = projectFileBean;
        this.e = lwVar;
    }

    private void a(String str) {
        if (str == null || str.length() == 0) {
            return;
        }
        // Hard guard: only a dotted class name may enter the import block. Code that reaches this
        // method by mistake (a method body, a statement, a whole anonymous class) is routed to the
        // class body / initialize() instead of producing "import public void x() { ... }".
        if (!isImportTarget(str)) {
            for (String part : splitTopLevelBlocks(str)) {
                addSnippet(part);
            }
            return;
        }
        // "import com.foo.Bar;" / "com.foo.Bar" / "com.foo.Bar\r" all become "com.foo.Bar",
        // otherwise a json "imports" entry that already carries the keyword produced
        // "import import com.foo.Bar;;"
        str = j(importTarget(str));
        if (this.f258a.indexOf(str) < 0) {
            this.f258a.add(str);
        }
    }

    /** j: when es.k (AndroidX mode) maps legacy android.support.* import names to androidx / material. */
    private String j(String str) {
        return legacyToAndroidX(this.g, str);
    }

    /** k: import for Material/AndroidX widget class names (only in AndroidX mode), else null. */
    private String k(String widgetClass) {
        return widgetImport(this.g, widgetClass);
    }

    /** Shared (also used by FragmentCodeBuilder's old-stack path): legacy support-lib import -> androidx when es.k. */
    public static String legacyToAndroidX(es settings, String str) {
        if (settings == null || !settings.k || str == null || !str.startsWith("android.support.")) {
            return str;
        }
        String mapped = LEGACY_TO_ANDROIDX.get(str);
        return mapped != null ? mapped : str;
    }

    /** Shared: import line target for a Material/AndroidX widget class name (es.k only), else null. */
    public static String widgetImport(es settings, String widgetClass) {
        return (settings != null && settings.k) ? WIDGET_IMPORTS.get(widgetClass) : null;
    }

    private void a(ArrayList<String> arrayList) {
        if (arrayList != null && arrayList.size() > 0) {
            Iterator<String> it = arrayList.iterator();
            while (it.hasNext()) {
                a(it.next());
            }
        }
    }

    private void b() {
        String str;
        a("android.app.*");
        a("android.os.*");
        a("android.view.*");
        a("android.view.View.*");
        a("android.widget.*");
        a("android.content.*");
        a("android.graphics.*");
        a("android.media.*");
        a("android.net.*");
        a("android.text.*");
        a("android.util.*");
        a("android.webkit.*");
        a("android.animation.*");
        a("android.view.animation.*");
        a("java.util.*");
        a("java.text.*");
        if (this.g.k) {
            a("androidx.appcompat.app.AppCompatActivity");
        } else {
            a("android.app.Activity");
        }
        if (this.g.k) {
            if (this.d.hasActivityOption(1)) {
                this.i.add("private Toolbar _toolbar;");
                this.m.add("_toolbar = (Toolbar) findViewById(R.id._toolbar);" + b + "setSupportActionBar(_toolbar);" + b + "getSupportActionBar().setDisplayHomeAsUpEnabled(true);" + b + "getSupportActionBar().setHomeButtonEnabled(true);" + b + "_toolbar.setNavigationOnClickListener(new View.OnClickListener() {" + b + "@Override" + b + "public void onClick(View _v) {" + b + (this.g.k ? "getOnBackPressedDispatcher().onBackPressed();" : "onBackPressed();") + b + "}" + b + "});");
                a("androidx.appcompat.widget.Toolbar");
            }
            if (this.d.hasActivityOption(8)) {
                this.i.add("private FloatingActionButton _fab;");
                this.m.add("_fab = (FloatingActionButton) findViewById(R.id._fab);" + b);
                a("com.google.android.material.floatingactionbutton.FloatingActionButton");
            }
            if (this.d.hasActivityOption(4)) {
                this.i.add("private DrawerLayout _drawer;");
                if (this.d.hasActivityOption(1)) {
                    str = "_drawer = (DrawerLayout) findViewById(R.id._drawer);" + "ActionBarDrawerToggle _toggle = new ActionBarDrawerToggle(" + this.d.getActivityName() + ".this, _drawer, _toolbar, R.string.app_name, R.string.app_name);" + b;
                } else {
                    str = "_drawer = (DrawerLayout) findViewById(R.id._drawer);" + "ActionBarDrawerToggle _toggle = new ActionBarDrawerToggle(" + this.d.getActivityName() + ".this, _drawer, R.string.app_name, R.string.app_name);" + b;
                }
                this.m.add(str + "_drawer.addDrawerListener(_toggle);" + b + "_toggle.syncState();" + b + b + "LinearLayout _nav_view = (LinearLayout) findViewById(R.id._nav_view);" + b);
                a("androidx.core.view.GravityCompat");
                a("androidx.drawerlayout.widget.DrawerLayout");
                a("androidx.appcompat.app.ActionBarDrawerToggle");
                a(ev.d("LinearLayout"));
            }
        }
        this.o = new hb(this.d.getActivityName(), this.g, "onCreate_initializeLogic", this.e.l(this.d.getJavaName(), "onCreate_initializeLogic")).a();
    }

    private void c() {
        this.f = new hd(this.g, this.d, this.e);
        a(this.f.a());                       // real import targets only
        routeExtraCode(this.f.listenerCode); // listener code -> class body / initialize()
        // modern back press: the callback is registered in initialize(), the blocks live in
        // _onBackPressed() — no deprecated @Override onBackPressed() in AndroidX projects
        String backWiring = this.f.backPressWiring();
        if (backWiring.length() > 0) this.t.add(backWiring);
        String backMethod = this.f.backPressedMethod();
        if (backMethod.length() > 0) this.s.add(backMethod);
    }

    /**
     * Snippets that are CODE, not imports (listeners.json components, custom events attached to a
     * component). Each one goes where java allows it:
     * <ul>
     *   <li>a real import line -> the import block</li>
     *   <li>a method / inner class / field declaration -> the class body</li>
     *   <li>anything else (a statement) -> initialize()</li>
     * </ul>
     * Before this, everything landed in the import list and the generated file contained
     * {@code import public void testListeners() { } ;} — a syntax error.
     */
    private void routeExtraCode(ArrayList<String> snippets) {
        if (snippets == null || snippets.isEmpty()) return;
        for (String raw : snippets) {
            if (raw == null) continue;
            for (String part : splitTopLevelBlocks(raw)) {
                addSnippet(part);
            }
        }
    }

    /** Puts ONE generated snippet where java allows it (import / class body / initialize()). */
    private void addSnippet(String part) {
        // listeners.json templates start with a marker comment ("//MoreBlockMaker") — it must not
        // hide the declaration underneath it
        String t = stripLeadingComments(part).trim();
        if (t.length() == 0) return;
        if (isImportLine(t)) {
            a(importTarget(t));
        } else if (isClassMember(t)) {
            this.s.add(t);       // method / inner class / field -> class body
        } else {
            this.t.add(t);       // statement -> inside initialize()
        }
    }

    /** Drops the leading line / block comments of a snippet. */
    private static String stripLeadingComments(String code) {
        if (code == null) return "";
        String s = code;
        boolean changed = true;
        while (changed) {
            changed = false;
            String t = s.trim();
            if (t.startsWith("//")) {
                int nl = t.indexOf('\n');
                s = nl < 0 ? "" : t.substring(nl + 1);
                changed = true;
            } else if (t.startsWith("/*")) {
                int end = t.indexOf("*/");
                s = end < 0 ? "" : t.substring(end + 2);
                changed = true;
            }
        }
        return s;
    }

    /** Splits generated code on blank lines, but never inside an open { ... } block. */
    private static ArrayList<String> splitTopLevelBlocks(String code) {
        ArrayList<String> out = new ArrayList<String>();
        if (code == null || code.length() == 0) return out;
        String[] raw = code.split("\r\n\r\n|\n\n");
        StringBuilder cur = new StringBuilder();
        for (int i = 0; i < raw.length; i++) {
            if (cur.length() > 0) cur.append("\r\n\r\n");
            cur.append(raw[i]);
            if (braceDepth(cur.toString()) <= 0) {
                out.add(cur.toString());
                cur.setLength(0);
            }
        }
        if (cur.length() > 0) out.add(cur.toString());
        return out;
    }

    private void d() {
        String javaName = this.d.getJavaName();
        Iterator<Pair<String, String>> it = this.e.h(javaName).iterator();
        while (it.hasNext()) {
            Pair next = it.next();
            String str = ((String) next.first) + EventBean.SEPARATOR + "moreBlock";
            this.d.hasActivityOption(4);
            this.p.add(hg.d((String) next.first, (String) next.second, new hb(this.d.getActivityName(), this.g, str, this.e.l(javaName, str)).a()));
        }
    }

    private void e() {
        String xmlName = this.d.getXmlName();
        String javaName = this.d.getJavaName();
        ArrayList<ViewBean> a2 = this.e.a(xmlName);
        if (a2.size() > 0) {
            Iterator<ViewBean> it = a2.iterator();
            while (it.hasNext()) {
                this.m.add(c(it.next()));
            }
        }
        if (this.d.hasActivityOption(4)) {
            ArrayList<ViewBean> a3 = this.e.a(this.d.getDrawerXmlName());
            if (a3.size() > 0) {
                Iterator<ViewBean> it2 = a3.iterator();
                while (it2.hasNext()) {
                    this.m.add(d(it2.next()));
                }
            }
        }
        ArrayList<ComponentBean> k2 = this.e.k(javaName);
        if (k2.size() > 0) {
            Iterator<ComponentBean> it3 = k2.iterator();
            boolean _faHelpers = false;
            boolean _dbHelper = false;
            boolean _phaHelper = false;
            while (it3.hasNext()) {
                ComponentBean _cb = it3.next();
                try {
                    if (_cb.getClassInfo() != null && _cb.getClassInfo().a("FirebaseAuth")) _faHelpers = true;
                    if (_cb.getClassInfo() != null && _cb.getClassInfo().a("FirebaseDB")) _dbHelper = true;
                    if (_cb.getClassInfo() != null && _cb.getClassInfo().a("FirebasePhoneAuth")) _phaHelper = true;
                } catch (Throwable ignore) {
                }
                this.n.add(b(_cb));
            }
            // NewBlocks ke Firebase-Auth blocks inhi fixed naam ke listeners ko attach karte hain
            // (ek activity me ek hi baar declare hote hain, isliye do auth components par bhi
            // duplicate field ka error nahi aata). Default no-op hai, warna unused event par NPE.
            if (_faHelpers) {
                this.i.add("private com.google.android.gms.tasks.OnCompleteListener<Void> _fa_deleted_listener = new com.google.android.gms.tasks.OnCompleteListener<Void>() { @Override public void onComplete(com.google.android.gms.tasks.Task<Void> _task) { } };");
                this.i.add("private com.google.android.gms.tasks.OnCompleteListener<Void> _fa_verify_email_listener = new com.google.android.gms.tasks.OnCompleteListener<Void>() { @Override public void onComplete(com.google.android.gms.tasks.Task<Void> _task) { } };");
                this.i.add("private com.google.android.gms.tasks.OnCompleteListener<Void> _fa_update_email_listener = new com.google.android.gms.tasks.OnCompleteListener<Void>() { @Override public void onComplete(com.google.android.gms.tasks.Task<Void> _task) { } };");
                this.i.add("private com.google.android.gms.tasks.OnCompleteListener<Void> _fa_update_password_listener = new com.google.android.gms.tasks.OnCompleteListener<Void>() { @Override public void onComplete(com.google.android.gms.tasks.Task<Void> _task) { } };");
                this.i.add("private com.google.android.gms.tasks.OnCompleteListener<Void> _fa_profile_listener = new com.google.android.gms.tasks.OnCompleteListener<Void>() { @Override public void onComplete(com.google.android.gms.tasks.Task<Void> _task) { } };");
            }
            if (_dbHelper) {
                this.i.add("private com.google.firebase.database.ValueEventListener _db_value_listener = new com.google.firebase.database.ValueEventListener() { @Override public void onDataChange(com.google.firebase.database.DataSnapshot _snapshot) { } @Override public void onCancelled(com.google.firebase.database.DatabaseError _error) { } };");
            }
            if (_phaHelper) {
                this.i.add("private com.google.android.gms.tasks.OnCompleteListener<com.google.firebase.auth.AuthResult> _pha_sign_in_listener = new com.google.android.gms.tasks.OnCompleteListener<com.google.firebase.auth.AuthResult>() { @Override public void onComplete(com.google.android.gms.tasks.Task<com.google.firebase.auth.AuthResult> _task) { } };");
            }
        }
    }

    private void f() {
        String xmlName = this.d.getXmlName();
        String javaName = this.d.getJavaName();
        ArrayList<Pair<Integer, String>> e2 = this.e.e(javaName);
        if (e2.size() > 0) {
            Iterator<Pair<Integer, String>> it = e2.iterator();
            while (it.hasNext()) {
                Pair next = it.next();
                this.i.add(a(((Integer) next.first).intValue(), (String) next.second));
            }
        }
        ArrayList<Pair<Integer, String>> f2 = this.e.f(javaName);
        if (f2.size() > 0) {
            Iterator<Pair<Integer, String>> it2 = f2.iterator();
            while (it2.hasNext()) {
                Pair next2 = it2.next();
                this.j.add(b(((Integer) next2.first).intValue(), (String) next2.second));
            }
        }
        ArrayList<ViewBean> a2 = this.e.a(xmlName);
        if (a2.size() > 0) {
            Iterator<ViewBean> it3 = a2.iterator();
            while (it3.hasNext()) {
                this.k.add(a(it3.next()));
            }
        }
        if (this.d.hasActivityOption(4)) {
            ArrayList<ViewBean> a3 = this.e.a(this.d.getDrawerXmlName());
            if (a3.size() > 0) {
                Iterator<ViewBean> it4 = a3.iterator();
                while (it4.hasNext()) {
                    this.k.add(b(it4.next()));
                }
            }
        }
        ArrayList<ComponentBean> k2 = this.e.k(javaName);
        if (k2.size() > 0) {
            Iterator<ComponentBean> it5 = k2.iterator();
            while (it5.hasNext()) {
                this.l.add(a(it5.next()));
            }
        }
        if (k2.size() > 0) {
            Iterator<ComponentBean> it6 = k2.iterator();
            boolean z = false;
            boolean z2 = false;
            boolean z3 = false;
            while (it6.hasNext()) {
                ComponentBean next3 = it6.next();
                if (next3.type == 5) {
                    z = true;
                }
                if (next3.type == 6) {
                    z2 = true;
                }
                if (next3.type == 14) {
                    z3 = true;
                }
            }
            if (z) {
                this.h.add(hg.a("Timer"));
            }
            if (z2) {
                this.h.add(hg.a("FirebaseDB"));
            }
            if (z3) {
                this.h.add(hg.a("FirebaseStorage"));
            }
        }
    }

    private void g() {
        Iterator<ViewBean> it = this.e.b(this.d.getXmlName()).iterator();
        while (it.hasNext()) {
            ViewBean next = it.next();
            String xmlName = ProjectFileBean.getXmlName(next.customView);
            this.d.getJavaName();
            String str = next.id + EventBean.SEPARATOR + "onBindCustomView";
            this.q.add(hg.a(next.id, next.customView, this.e.a(xmlName), new hb(this.d.getActivityName(), this.g, str, this.e.l(this.d.getJavaName(), str)).a()));
        }
    }

    private void h() {
        Iterator<ComponentBean> it = this.e.k(this.d.getJavaName()).iterator();
        int i2 = 100;
        while (it.hasNext()) {
            ComponentBean next = it.next();
            if (next.type == 15 || next.type == 16) {
                i2++;
                this.r.add(hg.a(next.componentId, i2));
            }
        }
    }

    private void i() {
        for (Map.Entry<String, ArrayList<BlockBean>> value : this.e.l(this.d.getJavaName()).entrySet()) {
            Iterator it = ((ArrayList) value.getValue()).iterator();
            while (it.hasNext()) {
                String str = ((BlockBean) it.next()).opCode;
                char c2 = 65535;
                switch (str.hashCode()) {
                    case -1975568730:
                        if (str.equals("copyToClipboard")) {
                            c2 = 7;
                            break;
                        }
                        break;
                    case -1149848189:
                        if (str.equals("toStringFormat")) {
                            c2 = 1;
                            break;
                        }
                        break;
                    case -733318734:
                        if (str.equals("strToListMap")) {
                            c2 = 3;
                            break;
                        }
                        break;
                    case -208762465:
                        if (str.equals("toStringWithDecimal")) {
                            c2 = 0;
                            break;
                        }
                        break;
                    case 168740282:
                        if (str.equals("mapToStr")) {
                            c2 = 4;
                            break;
                        }
                        break;
                    case 470160234:
                        if (str.equals("fileutilGetLastSegmentPath")) {
                            c2 = 8;
                            break;
                        }
                        break;
                    case 1129709718:
                        if (str.equals("setImageUrl")) {
                            c2 = 9;
                            break;
                        }
                        break;
                    case 1252547704:
                        if (str.equals("listMapToStr")) {
                            c2 = 5;
                            break;
                        }
                        break;
                    case 1313527577:
                        if (str.equals("setTypeface")) {
                            c2 = 6;
                            break;
                        }
                        break;
                    case 1775620400:
                        if (str.equals("strToMap")) {
                            c2 = 2;
                            break;
                        }
                        break;
                }
                switch (c2) {
                    case 0:
                    case 1:
                        a("java.text.DecimalFormat");
                        break;
                    case 2:
                    case 3:
                        a("com.google.gson.Gson");
                        a("com.google.gson.reflect.TypeToken");
                        break;
                    case 4:
                    case 5:
                        a("com.google.gson.Gson");
                        break;
                    case 6:
                        a("android.graphics.Typeface");
                        break;
                    case 7:
                        a("android.content.ClipData");
                        a("android.content.ClipboardManager");
                        break;
                    case 8:
                        a("android.net.Uri");
                        break;
                    case 9:
                        a("com.bumptech.glide.Glide");
                        break;
                }
            }
        }
    }

    private String a(int i2, String str) {
        String b2 = ev.b(i2);
        a(ev.d(b2));
        return hg.a(b2, str, hg.a.a, new String[0]);
    }

    private String b(int i2, String str) {
        String c2 = ev.c(i2);
        a(ev.d(c2));
        return hg.a(c2, str, hg.a.a, new String[0]);
    }

    private String a(ViewBean viewBean) {
        String a2 = JavaViewType.simpleName(viewBean);
        a(ev.d(a2));
        a(JavaViewType.importOf(viewBean));
        return hg.a(a2, viewBean.id, hg.a.a, new String[0]);
    }

    private String b(ViewBean viewBean) {
        String a2 = JavaViewType.simpleName(viewBean);
        a(ev.d(a2));
        a(JavaViewType.importOf(viewBean));
        return hg.a(a2, "_drawer_" + viewBean.id, hg.a.a, new String[0]);
    }

    private String a(ComponentBean componentBean) {
        String a2 = ev.a(componentBean.type);
        // listeners.json components (MoreBlockMaker, WordsCounter, ShareApp ...) are CODE
        // TEMPLATES, not classes: a field of that type cannot compile because no such class is
        // ever generated. Their body is emitted as class members instead (hd.listenerCode).
        if (isCodeOnlyComponent(componentBean)) return "";
        a(ev.d(a2));
        if ("FragmentAdapter".equals(a2)) {
            // field type = generated inner adapter class (not the raw FragmentStatePagerAdapter)
            return "private " + hg.b(componentBean.componentId) + " " + componentBean.componentId + ";";
        }
        return hg.a(a2, componentBean.componentId, hg.a.a, componentBean.param1, componentBean.param2, componentBean.param3);
    }

    private String c(ViewBean viewBean) {
        return hg.a(JavaViewType.simpleName(viewBean), viewBean.id);
    }

    private String d(ViewBean viewBean) {
        return hg.a(JavaViewType.simpleName(viewBean), viewBean.id, "_nav_view");
    }

    private String b(ComponentBean componentBean) {
        // no field -> no "new X(...)" line either
        if (isCodeOnlyComponent(componentBean)) return "";
        if ("FragmentAdapter".equals(ev.a(componentBean.type))) {
    boolean vp2 = isViewPager2Adapter(this.d.getJavaName(), componentBean.componentId);
    return componentBean.componentId + " = new " + hg.b(componentBean.componentId)
            + (vp2 ? "(this);" : "(getApplicationContext(), getSupportFragmentManager());");
}
        return hg.b(ev.a(componentBean.type), componentBean.componentId, componentBean.param1, componentBean.param2, componentBean.param3);
    }

    /**
     * true when the adapter component is attached (via setAdapter blocks) to a ViewPager2 and NOT to a ViewPager.
     * This keeps the generated adapter type (FragmentStateAdapter / FragmentStatePagerAdapter) in sync with the pager.
     */
    /**
     * True when this component is really a code template from listeners.json (its "code" holds
     * ### / %s), not a component class. MoreBlockMaker is the common case: the IDE used to write
     * {@code private MoreBlockMaker test;} and {@code test = new MoreBlockMaker(...)}, and the
     * generated project then failed with "cannot find symbol class MoreBlockMaker".
     */
    private static boolean isCodeOnlyComponent(ComponentBean bean) {
        if (bean == null) return false;
        String typeName = bean.typeName;
        if (typeName == null || typeName.trim().length() == 0) {
            try {
                typeName = ev.a(bean.type);
            } catch (Throwable ignored) {
                typeName = null;
            }
        }
        if (typeName == null || typeName.trim().length() == 0) return false;
        try {
            return com.nexusteam.internal.manager.ListenerManager.getInstance()
                    .findByName(typeName.trim()) != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private boolean isViewPager2Adapter(String javaName, String adapterId) {
        boolean vp1 = false;
        boolean vp2 = false;
        HashMap<String, ArrayList<BlockBean>> all = this.e.l(javaName);
        if (all == null) {
            return false;
        }
        for (Map.Entry<String, ArrayList<BlockBean>> en : all.entrySet()) {
            for (BlockBean bb : en.getValue()) {
                if (bb == null || bb.opCode == null || bb.parameters == null || bb.parameters.size() < 2) {
                    continue;
                }
                if (!adapterId.equals(bb.parameters.get(1))) {
                    continue;
                }
                String op = bb.opCode;
                if (op.equals("viewPager2SetAdapter") || op.equals("viewPager2SetFragmentAdapter")) {
                    vp2 = true;
                } else if (op.equals("viewPagerSetAdapter") || op.equals("viewPagerSetFragmentAdapter") || op.equals("pagerSetFragmentAdapter")) {
                    vp1 = true;
                }
            }
        }
        return vp2 && !vp1;
    }

    
    /**
     * Sketchware Pro event name -> BlackLogics event name (same listener, different label).
     * Restored .swb projects carry the left side; the editor/codegen knows the right side.
     */
    private static final java.util.HashMap<String, String> ALIASES =
            new java.util.HashMap<String, String>();

    static {
        // RecyclerView
        ALIASES.put("onRecyclerScrolled", "onScrolled");
        ALIASES.put("onRecyclerScrollChanged", "onScrollStateChanged");
        // SwipeRefreshLayout / TabLayout / ViewPager
        ALIASES.put("onSwipeRefreshLayout", "onRefresh");
        ALIASES.put("onSwipeRefreshLayoutListener", "onRefresh");
        ALIASES.put("onTabAdded", "onTabSelected");
        ALIASES.put("onTabLayoutNewTabAdded", "onTabSelected");
        ALIASES.put("onPageChanged", "onPageSelected");
        // Search / date / scroll
        ALIASES.put("onQueryTextChanged", "onQueryTextChange");
        ALIASES.put("onDateChanged", "onDateChange");
        ALIASES.put("onScrollChanged", "onScrollChange");
        ALIASES.put("onScroll", "onScrollChange");
        // PatternLock
        ALIASES.put("onPatternLockComplete", "onPatternDetected");
        ALIASES.put("onPatternLockStarted", "onPatternStart");
        ALIASES.put("onPatternLockCleared", "onPatternCleared");
        ALIASES.put("onPatternLockProgress", "onPatternDetected");
        // ViewPager adapter events
        ALIASES.put("onFragmentAdded", "getItem");
        // Rewarded ad callback
        ALIASES.put("onUserEarnedRewardListener", "onUserEarnedReward");
    }

    private static String reverseAlias(String value) {
        for (java.util.Map.Entry<String, String> e : ALIASES.entrySet()) {
            if (e.getValue().equals(value)) return e.getKey();
        }
        return value;
    }

    /**
     * Load block body for a component/widget event.
     * LogicEditor saves keys as:  id + "_" + event  where event may include
     * placeholders, e.g.  "fa1_getItem %d.position".  We must match that.
     */
    private String eventBody(String javaName, String id, String eventName) {
        if (id == null || eventName == null) return "";
        String act = this.d.getActivityName();

        // Canonical event names + aliases
        String[] names;
        if ("getItem".equals(eventName)) {
            names = new String[]{"getItem", "onFragmentAdded", "createFragment"};
        } else if ("getPageTitle".equals(eventName)) {
            names = new String[]{"getPageTitle", "onTabAdded"};
        } else if ("getCount".equals(eventName)) {
            names = new String[]{"getCount", "getItemCount"};
        } else if (ALIASES.containsKey(eventName)) {
            // Sketchware Pro names the same listener differently ("onRecyclerScrolled" vs
            // "onScrolled"). A restored .swb keeps SK Pro's names, so the block body was never
            // found and the event generated nothing. Look the SK name up as well.
            names = new String[]{eventName, ALIASES.get(eventName)};
        } else if (ALIASES.containsValue(eventName)) {
            names = new String[]{eventName, reverseAlias(eventName)};
        } else {
            names = new String[]{eventName};
        }

        // 1) Direct tries: id_event, id_event with common placeholders
        String[] placeholders = new String[]{
            "",
            " %d.position",
            " %d.count",
            " %s.title"
        };
        String[] seps = new String[]{"_", ":"};
        java.util.ArrayList<String> tryKeys = new java.util.ArrayList<String>();
        for (String en : names) {
            for (String sep : seps) {
                for (String ph : placeholders) {
                    tryKeys.add(id + sep + en + ph);
                }
            }
        }

        String[] javaKeys = new String[]{
            javaName,
            javaName != null && javaName.endsWith(".java")
                ? javaName.substring(0, javaName.length() - 5) : (javaName + ".java")
        };

        for (String jk : javaKeys) {
            if (jk == null) continue;
            for (String key : tryKeys) {
                try {
                    ArrayList<BlockBean> blocks = this.e.l(jk, key);
                    if (blocks != null && !blocks.isEmpty()) {
                        String body = new hb(act, this.g, eventName, blocks).a();
                        if (body != null && body.trim().length() > 0) return body;
                    }
                } catch (Throwable ignore) {}
            }
        }

        // 2) Scan ALL event keys for this javaName: match prefix id_ + contains event name
        for (String jk : javaKeys) {
            if (jk == null) continue;
            try {
                HashMap<String, ArrayList<BlockBean>> all = this.e.l(jk);
                if (all == null) continue;
                for (Map.Entry<String, ArrayList<BlockBean>> en : all.entrySet()) {
                    String key = en.getKey();
                    if (key == null) continue;
                    ArrayList<BlockBean> blocks = en.getValue();
                    if (blocks == null || blocks.isEmpty()) continue;

                    // Must belong to this component/widget id
                    boolean idMatch = key.startsWith(id + "_") || key.startsWith(id + ":")
                            || key.equals(id);
                    if (!idMatch) continue;

                    // Remaining part after id+sep
                    String rest = key.length() > id.length() + 1 ? key.substring(id.length() + 1) : key;
                    // strip placeholder " %..."
                    int sp = rest.indexOf(' ');
                    String pure = sp > 0 ? rest.substring(0, sp) : rest;

                    boolean nameMatch = false;
                    for (String n : names) {
                        if (n.equals(pure) || rest.startsWith(n)) {
                            nameMatch = true;
                            break;
                        }
                    }
                    if (!nameMatch) continue;

                    String body = new hb(act, this.g, eventName, blocks).a();
                    if (body != null && body.trim().length() > 0) {
                        return body;
                    }
                }
            } catch (Throwable ignore) {}
        }
        return "";
    }
    
    /**
 * Collect imports required by component events that are handled by
 * ComponentEventCodeGenerator (Timer, Dialog, MediaPlayer, Firebase, etc.).
 *
 * Called after f()/e()/l()/m() so the import list is complete before
 * the source string is assembled.
 */
private void collectEventImports() {
    try {
        String javaName = this.d.getJavaName();
        HashMap<String, ArrayList<BlockBean>> all = this.e.l(javaName);
        if (all == null) return;

        java.util.HashSet<String> seenEvents = new java.util.HashSet<String>();

        for (Map.Entry<String, ArrayList<BlockBean>> entry : all.entrySet()) {
            String key = entry.getKey();
            if (key == null) continue;

            // Key format: <componentId>_<eventName>[ <placeholder>]
            int sep = key.indexOf('_');
            if (sep < 0 || sep + 1 >= key.length()) continue;

            String rest = key.substring(sep + 1);
            int sp = rest.indexOf(' ');
            String eventName = (sp > 0) ? rest.substring(0, sp) : rest;
            if (eventName.length() == 0) continue;

            // FIX: "Imports" event ka body raw import lines hota hai, method body nahi.
            // Usse ComponentEventCodeGenerator se process karne se garbage import lines banti hain.
            if ("Imports".equals(eventName)) continue;

            if (!seenEvents.add(eventName)) continue;

            // events.json / listeners.json custom event -> its "imports" lines
            try {
                String customImports = com.nexusteam.internal.manager.EventManager.getImports(eventName);
                if (customImports.length() > 0) {
                    for (String line : customImports.split("\r?\n")) {
                        String t = line.trim();
                        if (t.startsWith("import ") && t.endsWith(";")) {
                            a(t.substring(7, t.length() - 1));
                        }
                    }
                }
            } catch (Throwable ignored) {}

            if (com.nexusteam.sdk.ComponentEventCodeGenerator.supports(eventName)) {
                String imp = com.nexusteam.sdk.ComponentEventCodeGenerator.requiredImports(eventName);
                if (imp != null && imp.length() > 0) {
                    for (String line : imp.split("\r\n")) {
                        String t = line.trim();
                        if (t.startsWith("import ") && t.endsWith(";")) {
                            a(t.substring(7, t.length() - 1));
                        }
                    }
                }
            }
        }
    } catch (Throwable ignore) {}
}
/**
 * Special "Imports" event handling.
 * Body contains raw import lines (from customImport / customImport2 blocks).
 * Add them to f258a and never emit the body as class code.
 */
private void collectImportsEvent() {
    try {
        String javaName = this.d.getJavaName();
        if (javaName == null) return;

        // Possible keys used by different Sketchware-style stores
        String[] tryKeys = new String[]{
            "Imports",
            "Imports ",
            javaName + EventBean.SEPARATOR + "Imports",
            this.d.getActivityName() + EventBean.SEPARATOR + "Imports",
            // this app stores an event's body under "<targetId>_<eventName>", so the imports
            // event body lives under "Imports_Imports" - it was never looked for, which is why
            // every import of a restored Sketchware project was missing from the generated code
            "Imports" + EventBean.SEPARATOR + "Imports",
            javaName + EventBean.SEPARATOR + "Imports" + EventBean.SEPARATOR + "Imports"
        };

        ArrayList<BlockBean> blocks = null;
        String usedKey = null;

        for (String key : tryKeys) {
            try {
                ArrayList<BlockBean> tmp = this.e.l(javaName, key);
                if (tmp != null && !tmp.isEmpty()) {
                    blocks = tmp;
                    usedKey = key;
                    break;
                }
            } catch (Throwable ignore) {}
        }

        // Fallback: scan all events
        if (blocks == null) {
            HashMap<String, ArrayList<BlockBean>> all = this.e.l(javaName);
            if (all != null) {
                for (Map.Entry<String, ArrayList<BlockBean>> en : all.entrySet()) {
                    String k = en.getKey();
                    if (k != null && (k.equals("Imports") || k.endsWith("_Imports") || k.endsWith(EventBean.SEPARATOR + "Imports"))) {
                        if (en.getValue() != null && !en.getValue().isEmpty()) {
                            blocks = en.getValue();
                            usedKey = k;
                            break;
                        }
                    }
                }
            }
        }

        if (blocks == null || blocks.isEmpty()) return;

        String body = new hb(this.d.getActivityName(), this.g, "Imports", blocks).a();
        if (body == null || body.trim().isEmpty()) return;

        String[] lines = body.split("\\r?\\n");
        for (int li = 0; li < lines.length; li++) {
            String t = lines[li].trim();
            if (t.isEmpty()) continue;
            if (t.startsWith("//") || t.startsWith("/*") || t.startsWith("*")) continue;

            // Only a REAL import line becomes an import. Everything else in this body is
            // code (a custom listener method, an empty if block, a stray "};") and used to
            // be emitted as "import public void _X() { ... }" -> invalid java.
            if (isImportLine(t)) {
                a(importTarget(t));
            } else if (isClassMember(t)) {
                // helper method / class that ended up in the Imports event -> whole block
                // (balanced braces) goes to the class body, so it stays compilable
                StringBuilder block = new StringBuilder();
                int depth = 0;
                for (int k = li; k < lines.length; k++) {
                    String part = lines[k];
                    block.append(part).append(b);
                    depth += count(part, '{') - count(part, '}');
                    li = k;
                    if (depth <= 0) break;
                }
                String code = block.toString().trim();
                if (code.endsWith("};")) code = code.substring(0, code.length() - 1);
                if (code.length() > 0) this.s.add(code);
            }
            // anything else (stray braces, statements) is dropped on purpose
        }
    } catch (Throwable ignore) {}
}
    private static int count(String s, char c) {
        int n = 0;
        for (int i = 0; i < s.length(); i++) if (s.charAt(i) == c) n++;
        return n;
    }

    /** True when the string can be the TARGET of an import line (no braces, parens or newlines). */
    private static boolean isImportTarget(String raw) {
        if (raw == null) return false;
        String t = raw.trim();
        if (t.length() == 0) return false;
        if (t.indexOf('{') >= 0 || t.indexOf('(') >= 0 || t.indexOf(')') >= 0) return false;
        if (t.indexOf('\r') >= 0 || t.indexOf('\n') >= 0) return false;
        return isImportLine(t);
    }

    /** True only for "import a.b.C;" / "import static a.b.C.*;" / "a.b.C" lines. */
    private static boolean isImportLine(String t) {
        if (t == null) return false;
        String s = t.trim();
        if (s.startsWith("import ")) s = s.substring(7).trim();
        if (s.endsWith(";")) s = s.substring(0, s.length() - 1).trim();
        if (s.startsWith("static ")) s = s.substring(7).trim();
        if (s.length() == 0) return false;
        return s.matches("[A-Za-z_$][A-Za-z0-9_$]*(\\.[A-Za-z_$][A-Za-z0-9_$]*)*(\\.\\*)?");
    }

    /** The package path of an import line ("import a.b.C;" -> "a.b.C"). */
    private static String importTarget(String t) {
        String s = t.trim();
        if (s.startsWith("import ")) s = s.substring(7).trim();
        if (s.endsWith(";")) s = s.substring(0, s.length() - 1).trim();
        if (s.startsWith("static ")) s = "static " + s.substring(7).trim();
        return s;
    }

    /** A method / class declaration (goes to the class body, never to the imports). */
    private static boolean isClassMember(String t) {
        if (t == null) return false;
        String s = stripLeadingComments(t).trim();
        if (s.length() == 0) return false;
        if (s.startsWith("class ") || s.startsWith("interface ") || s.startsWith("enum ")
                || s.startsWith("abstract class ")) return true;
        // "private class X extends AsyncTask<String, Integer, String> {" — a type declaration with
        // modifiers, which used to be mistaken for a statement and written into initialize()
        if (s.matches("(?s)^(public|private|protected|static|final|abstract)\\s+"
                + "(static\\s+|final\\s+|abstract\\s+)*"
                + "(class|interface|enum)\\s+.*")) return true;
        if (!(s.startsWith("public ") || s.startsWith("private ") || s.startsWith("protected ")
                || s.startsWith("static ") || s.startsWith("final ") || s.startsWith("abstract ")
                || s.startsWith("synchronized ") || s.startsWith("@Override"))) return false;
        // must look like a declaration and not a statement
        return s.indexOf('(') > 0 || s.endsWith(";");
    }

    /** m: inner adapter class for every FragmentAdapter component (events getItem/getCount/getPageTitle -> methods). */
    private void m() {
        String javaName = this.d.getJavaName();
        ArrayList<ComponentBean> comps = this.e.k(javaName);
        if (comps == null || comps.isEmpty()) {
            // try activity name key
            try {
                comps = this.e.k(this.d.getActivityName());
            } catch (Throwable ignore) {}
        }
        if (comps == null) {
            return;
        }
        for (ComponentBean c : comps) {
            if (!"FragmentAdapter".equals(ev.a(c.type))) {
                continue;
            }
            String id = c.componentId;
            boolean vp2 = isViewPager2Adapter(javaName, id);
            a("android.content.Context");
            a("androidx.fragment.app.Fragment");
            a("androidx.annotation.NonNull");
            a("androidx.annotation.Nullable");
            if (vp2) {
                a("androidx.fragment.app.FragmentActivity");
                a("androidx.viewpager2.adapter.FragmentStateAdapter");
            } else {
                a("androidx.fragment.app.FragmentManager");
                a("androidx.fragment.app.FragmentStatePagerAdapter");
            }
            String getItem = eventBody(javaName, id, "getItem");
            String getTitle = eventBody(javaName, id, "getPageTitle");
            String getCount = eventBody(javaName, id, "getCount");
            this.s.add(hg.fragmentAdapterClass(id, vp2,
                    getItem, getTitle, getCount,
                    c.param1, c.param2));
        }
    }

    /**
     * Removes the legacy {@code _applyGenerationAttributes()} call and its empty stub.
     * Older project data still carries this call inside initializeLogic(), which produced a
     * dead line + empty method in the generated activity. Handles any indentation, optional
     * modifiers, spaces inside the parentheses and comments after the call.
     */
    /**
     * True only when the generated app should get the modern Material setup:
     * AndroidX mode ON (es.k), and the project's Material Manager has the Material theme enabled
     * with dynamic colours ON. Anything else keeps the plain generated activity — the templates
     * must never add Material 3 code to a Material 2 / non-AndroidX project.
     */
    private boolean isModernMaterial() {
        try {
            if (this.g == null || !this.g.k) return false;              // AndroidX off
            com.nexusteam.blacklogics.sdk.layouteditor.MaterialThemeConfig cfg =
                    com.nexusteam.blacklogics.sdk.layouteditor.MaterialThemeConfig.load(this.c);
            if (cfg == null || !cfg.isEnabled()) return false;          // Material theme off
            if (!cfg.isUseDynamicColors()) return false;                // dynamic colours off
            // dynamic colours are a Material 3 feature only
            return !com.nexusteam.blacklogics.sdk.layouteditor.MaterialThemeConfig.FAMILY_MATERIAL2
                    .equals(cfg.getFamily());
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Any AndroidX project: ComponentActivity APIs (Activity Result API, OnBackPressedDispatcher) are available. */
    private boolean isModernStructure() {
        return this.g != null && this.g.k;
    }

    /**
     * Edge-to-edge: AndroidX project with the Material theme on and the "edge to edge" switch of the
     * Material Manager (default ON). Read by reflection so an older MaterialThemeConfig still builds.
     */
    private boolean isEdgeToEdge() {
        try {
            if (this.g == null || !this.g.k) return false;
            com.nexusteam.blacklogics.sdk.layouteditor.MaterialThemeConfig cfg =
                    com.nexusteam.blacklogics.sdk.layouteditor.MaterialThemeConfig.load(this.c);
            if (cfg == null || !cfg.isEnabled()) return false;
            try {
                Object v = cfg.getClass().getMethod("isEdgeToEdge").invoke(cfg);
                return !(v instanceof Boolean) || ((Boolean) v).booleanValue();
            } catch (Throwable noFlagYet) {
                return true;
            }
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void emit(StringBuilder sb, String... lines) {
        for (int i = 0; i < lines.length; i++) {
            sb.append(lines[i]);
            sb.append(b);
        }
    }

    /** _enableEdgeToEdge() + _applyWindowInsets(): the activity draws behind the system bars and pads itself by the insets. */
    private void emitEdgeToEdge(StringBuilder sb) {
        boolean toolbar = this.d.hasActivityOption(1);
        boolean drawer = this.d.hasActivityOption(4);
        sb.append(b);
        emit(sb,
            "@SuppressWarnings(\"deprecation\")",
            "private void _enableEdgeToEdge() {",
            "androidx.core.view.WindowCompat.setDecorFitsSystemWindows(getWindow(), false);",
            "getWindow().setStatusBarColor(android.graphics.Color.TRANSPARENT);",
            "getWindow().setNavigationBarColor(android.graphics.Color.TRANSPARENT);",
            "if (android.os.Build.VERSION.SDK_INT >= 29) {",
            "getWindow().setNavigationBarContrastEnforced(false);",
            "}",
            "if (android.os.Build.VERSION.SDK_INT >= 28) {",
            "android.view.WindowManager.LayoutParams _lp = getWindow().getAttributes();",
            "_lp.layoutInDisplayCutoutMode = android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;",
            "getWindow().setAttributes(_lp);",
            "}",
            "boolean _night = (getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK) == android.content.res.Configuration.UI_MODE_NIGHT_YES;",
            "androidx.core.view.WindowInsetsControllerCompat _bars = androidx.core.view.WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());",
            "if (_bars != null) {",
            "_bars.setAppearanceLightStatusBars(!_night);",
            "_bars.setAppearanceLightNavigationBars(!_night);",
            "}",
            "}");
        sb.append(b);
        emit(sb,
            "private void _applyWindowInsets() {",
            "final android.view.View _content = findViewById(android.R.id.content);",
            "if (_content == null) return;",
            "final int _padL = _content.getPaddingLeft();",
            "final int _padT = _content.getPaddingTop();",
            "final int _padR = _content.getPaddingRight();",
            "final int _padB = _content.getPaddingBottom();");
        if (toolbar) {
            emit(sb,
                "// the app bar reaches under the status bar: it takes the top inset, the content does not",
                "final android.view.View _appBarChild = findViewById(R.id._toolbar);",
                "final android.view.View _appBar = (_appBarChild != null && _appBarChild.getParent() instanceof android.view.View) ? (android.view.View) _appBarChild.getParent() : null;",
                "final int _barTop = _appBar != null ? _appBar.getPaddingTop() : 0;",
                "if (_appBar != null && _appBar.getBackground() == null && _appBarChild.getBackground() instanceof android.graphics.drawable.ColorDrawable) {",
                "_appBar.setBackgroundColor(((android.graphics.drawable.ColorDrawable) _appBarChild.getBackground()).getColor());",
                "}");
        }
        emit(sb,
            "androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(_content, new androidx.core.view.OnApplyWindowInsetsListener() {",
            "@Override",
            "public androidx.core.view.WindowInsetsCompat onApplyWindowInsets(android.view.View _v, androidx.core.view.WindowInsetsCompat _insets) {",
            "androidx.core.graphics.Insets _sys = _insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars() | androidx.core.view.WindowInsetsCompat.Type.displayCutout());",
            "androidx.core.graphics.Insets _ime = _insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.ime());",
            "int _top = _sys.top;");
        if (toolbar) {
            emit(sb,
                "if (_appBar != null) {",
                "_appBar.setPadding(_appBar.getPaddingLeft(), _barTop + _top, _appBar.getPaddingRight(), _appBar.getPaddingBottom());",
                "_top = 0;",
                "}");
        }
        if (drawer) {
            emit(sb,
                "// DrawerLayout / NavigationView place themselves; padding the root would shift the drawer",
                "return _insets;");
        } else {
            emit(sb,
                "_v.setPadding(_padL + _sys.left, _padT + _top, _padR + _sys.right, _padB + Math.max(_sys.bottom, _ime.bottom));",
                "return androidx.core.view.WindowInsetsCompat.CONSUMED;");
        }
        emit(sb,
            "}",
            "});",
            "androidx.core.view.ViewCompat.requestApplyInsets(_content);",
            "}");
    }

    /** startForResult helper (Activity Result API) + the switch the old onActivityResult held. */
    private void emitActivityResult(StringBuilder sb) {
        sb.append(b);
        emit(sb,
            "// onActivityResult / startActivityForResult are deprecated: the Activity Result API keeps the same request codes",
            "private static int _pendingRequestCode = -1;",
            "private final androidx.activity.result.ActivityResultLauncher<Intent> _resultLauncher = registerForActivityResult(",
            "new androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult(),",
            "new androidx.activity.result.ActivityResultCallback<androidx.activity.result.ActivityResult>() {",
            "@Override",
            "public void onActivityResult(androidx.activity.result.ActivityResult _result) {",
            "int _code = _pendingRequestCode;",
            "_pendingRequestCode = -1;",
            "_handleActivityResult(_code, _result.getResultCode(), _result.getData());",
            "}",
            "});");
        sb.append(b);
        emit(sb,
            "private void _startForResult(Intent _intent, int _requestCode) {",
            "_pendingRequestCode = _requestCode;",
            "_resultLauncher.launch(_intent);",
            "}");
        sb.append(b);
        emit(sb,
            "private void _handleActivityResult(int _requestCode, int _resultCode, Intent _data) {",
            "switch (_requestCode) {");
        sb.append(this.f.b());
        sb.append(b);
        emit(sb,
            "default:",
            "break;",
            "}",
            "}");
    }

    private static String stripGenerationStub(String code) {
        if (code == null) return "";
        // 1) the call site (any indentation, optional trailing comment)
        code = code.replaceAll("(?m)^[ \\t]*_applyGenerationAttributes\\s*\\(\\s*\\)\\s*;[ \\t]*(//[^\\r\\n]*)?\\r?\\n?", "");
        // 2) the empty method (whitespace-only body, optional access modifier)
        code = code.replaceAll("(?s)\\r?\\n[ \\t]*(?:private|public|protected)?\\s*void\\s+_applyGenerationAttributes\\s*\\(\\s*\\)\\s*\\{\\s*\\}", "");
        // 3) single line empty declaration fallback
        code = code.replaceAll("(?m)^[ \\t]*(?:private|public|protected)?\\s*void\\s+_applyGenerationAttributes\\s*\\(\\s*\\)\\s*\\{[ \\t]*\\}[ \\t]*\\r?\\n?", "");
        // 4) leave no double blank lines behind
        code = code.replaceAll("(\\r?\\n){3,}", "$1$1");
        return code;
    }

    /**
     * l: AndroidX adapter classes + setAdapter wiring for list-type widgets (es.k only).
     * Adapter classes are INNER classes (like the old ListView adapter) so bind logic
     * can reach activity fields and more-blocks. Class name = hg.b(viewId).
     * ListView adapters are still emitted by g(); here only the wiring/data field is added.
     */
    private void l() {
        // IMPORTANT: RecyclerView (type 39) must generate even when AppCompat flag (g.k) is false.
        // Otherwise projects that still extend Activity get zero RecyclerView code.
        String javaName = this.d.getJavaName();
        ArrayList<ViewBean> views = this.e.a(this.d.getXmlName());
        if (views == null) {
            return;
        }
        Iterator<ViewBean> it = views.iterator();
        while (it.hasNext()) {
            ViewBean v = it.next();
            String item = v.customView == null ? "" : v.customView.trim();
            boolean hasItem = item.length() > 0 && !item.equals("none");
            String cls = hg.b(v.id);
            String data = "_" + v.id + "_data";
            String key = v.id + EventBean.SEPARATOR + "onBindCustomView";
            switch (v.type) {
                case 9:
                    if (!this.g.k) break; // ListView extra wiring only on AppCompat path
                    if (hasItem) {
                        this.i.add("private ArrayList<HashMap<String, Object>> " + data + " = new ArrayList<>();");
                        this.t.add(v.id + ".setAdapter(new " + cls + "(" + data + "));");
                    }
                    break;
                // Spinner (10) / MaterialSpinner (81, 90) / AppCompatSpinner (225): the same
                // ListView-style BaseAdapter works here (BaseAdapter implements SpinnerAdapter),
                // and hf#g() already emitted the class for these types (lw#b).
                case 10:
                case 81:
                case 90:
                case 225:
                    if (hasItem) {
                        this.i.add("private ArrayList<HashMap<String, Object>> " + data + " = new ArrayList<>();");
                        this.t.add(v.id + ".setAdapter(new " + cls + "(" + data + "));");
                    }
                    break;
                case 25:
                    // GridView (25): same ListView-style BaseAdapter as hf#g(), emitted here because
                    // lw#emitsListStyleAdapter() keeps 25 out of g(). It must generate on the plain
                    // Activity stack too (es.k == false) — previously "if (!this.g.k) break;" made the
                    // whole adapter + setAdapter disappear, which is why GridView had no adapter.
                    if (hasItem) {
                        try {
                            String gvBody = new hb(this.d.getActivityName(), this.g, key, this.e.l(javaName, key)).a();
                            if (gvBody == null) gvBody = "";
                            this.s.add(hg.a(v.id, item, this.e.a(ProjectFileBean.getXmlName(item)), gvBody));
                        } catch (Throwable t) {
                            this.s.add(hg.a(v.id, item, this.e.a(ProjectFileBean.getXmlName(item)), ""));
                        }
                        a("java.util.HashMap");
                        this.i.add("private ArrayList<HashMap<String, Object>> " + data + " = new ArrayList<>();");
                        this.t.add(v.id + ".setAdapter(new " + cls + "(" + data + "));");
                    }
                    break;
                case 39:
                    a("androidx.recyclerview.widget.RecyclerView");
                    a("androidx.recyclerview.widget.LinearLayoutManager");
                    a("androidx.recyclerview.widget.GridLayoutManager");
                    a("androidx.recyclerview.widget.StaggeredGridLayoutManager");
                    a("androidx.annotation.NonNull");
                    // Respect user-selected LayoutManager (from property selector)
                    String lm = "";
                    try {
                        if (v.attrs != null && v.attrs.containsKey("app:layoutManager")) {
                            lm = v.attrs.get("app:layoutManager");
                        }
                        if ((lm == null || lm.length() == 0) && v.attr != null) {
                            lm = v.attr.get("app:layoutManager");
                        }
                    } catch (Throwable ignored) {}
                    if (lm == null) lm = "";
                    lm = lm.trim();
                    if (lm.contains("GridLayoutManager") && !lm.contains("Staggered")) {
                        this.t.add(v.id + ".setLayoutManager(new GridLayoutManager(this, 2));");
                    } else if (lm.contains("StaggeredGridLayoutManager")) {
                        this.t.add(v.id + ".setLayoutManager(new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL));");
                    } else {
                        // default LinearLayoutManager
                        this.t.add(v.id + ".setLayoutManager(new LinearLayoutManager(this));");
                    }
                    if (hasItem) {
                        // onBindCustomView + onItemClicked + onItemLongClicked → adapter onBindViewHolder
                        // Always generate adapter when customView is set (ListView style)
                        String bindKey = key;
                        String clickKey = v.id + EventBean.SEPARATOR + "onItemClicked";
                        String longKey = v.id + EventBean.SEPARATOR + "onItemLongClicked";
                        String bindBody = "";
                        String clickBody = "";
                        String longBody = "";
                        try {
                            bindBody = new hb(this.d.getActivityName(), this.g, bindKey, this.e.l(javaName, bindKey)).a();
                        } catch (Throwable t) { bindBody = ""; }
                        try {
                            clickBody = new hb(this.d.getActivityName(), this.g, "onItemClicked", this.e.l(javaName, clickKey)).a();
                        } catch (Throwable t) { clickBody = ""; }
                        try {
                            longBody = new hb(this.d.getActivityName(), this.g, "onItemLongClicked", this.e.l(javaName, longKey)).a();
                        } catch (Throwable t) { longBody = ""; }
                        if (bindBody == null) bindBody = "";
                        if (clickBody == null) clickBody = "";
                        if (longBody == null) longBody = "";
                        String onBind = hg.buildRecyclerOnBindBody(bindBody, clickBody, longBody);
                        this.s.add(hg.k(v.id, item, this.e.a(ProjectFileBean.getXmlName(item)), onBind));
                        a("java.util.HashMap");
                        this.i.add("private ArrayList<HashMap<String, Object>> " + data + " = new ArrayList<>();");
                        this.t.add(v.id + ".setAdapter(new " + cls + "(" + data + "));");
                        // Optional scroll listeners on the RecyclerView itself
                        String scrolledKey = v.id + EventBean.SEPARATOR + "onScrolled";
                        String stateKey = v.id + EventBean.SEPARATOR + "onScrollStateChanged";
                        String scrolledBody = "";
                        String stateBody = "";
                        try {
                            scrolledBody = new hb(this.d.getActivityName(), this.g, "onScrolled", this.e.l(javaName, scrolledKey)).a();
                        } catch (Throwable t) { scrolledBody = ""; }
                        try {
                            stateBody = new hb(this.d.getActivityName(), this.g, "onScrollStateChanged", this.e.l(javaName, stateKey)).a();
                        } catch (Throwable t) { stateBody = ""; }
                        if (scrolledBody == null) scrolledBody = "";
                        if (stateBody == null) stateBody = "";
                        if (scrolledBody.length() > 0 || stateBody.length() > 0) {
                            this.t.add(hg.recyclerScrollListener(v.id, scrolledBody, stateBody));
                        }
                    }
                    break;
                case 40:
                case 41: 
                    break;
               
                case 54:
                    if (hasItem) {
                        String groupLayout = item;
                        String childLayout = item;
                        int comma = item.indexOf(',');
                        if (comma > 0) {
                            groupLayout = item.substring(0, comma).trim();
                            childLayout = item.substring(comma + 1).trim();
                        }
                        String gKey = this.e.l(javaName, v.id + EventBean.SEPARATOR + "onBindGroupView").size() > 0 ? v.id + EventBean.SEPARATOR + "onBindGroupView" : key;
                        String cKey = v.id + EventBean.SEPARATOR + "onBindChildView";
                        this.s.add(hg.n(v.id,
                                groupLayout, this.e.a(ProjectFileBean.getXmlName(groupLayout)),
                                new hb(this.d.getActivityName(), this.g, gKey, this.e.l(javaName, gKey)).a(),
                                childLayout, this.e.a(ProjectFileBean.getXmlName(childLayout)),
                                new hb(this.d.getActivityName(), this.g, cKey, this.e.l(javaName, cKey)).a()));
                        this.i.add("private ArrayList<HashMap<String, Object>> " + data + " = new ArrayList<>();");
                        this.i.add("private ArrayList<ArrayList<HashMap<String, Object>>> " + data + "_children = new ArrayList<>();");
                        this.t.add(v.id + ".setAdapter(new " + cls + "(" + data + ", " + data + "_children));");
                    }
                    break;
                default:
                    break;
            }
        }
    }

    public String a() {
        b();
        f();
        e();
        c();
        d();
        g();
        l();
        m();
        h();
        i();
        collectImportsEvent();  
        collectEventImports();
        StringBuilder sb = new StringBuilder(8192);
        sb.append("package " + this.c + ";");
        sb.append(b);
        sb.append(b);
        Iterator<String> it = this.f258a.iterator();
        while (it.hasNext()) {
            sb.append("import " + it.next() + ";");
            sb.append(b);
        }
        if (this.g.a(this.d.getActivityName()).a()) {
            if (this.g.k) {
                sb.append("import androidx.core.content.ContextCompat;");
                sb.append(b);
                sb.append("import androidx.core.app.ActivityCompat;");
                sb.append(b);
            }
            sb.append("import android.Manifest;");
            sb.append(b);
            sb.append("import android.content.pm.PackageManager;");
            sb.append(b);
        }
        sb.append(b);
        if (this.g.k) {
            sb.append("public class " + this.d.getActivityName() + " extends AppCompatActivity {");
            sb.append(b);
        } else {
            sb.append("public class " + this.d.getActivityName() + " extends Activity {");
            sb.append(b);
        }
        Iterator<String> it2 = this.r.iterator();
        while (it2.hasNext()) {
            String next = it2.next();
            if (next.length() > 0) {
                sb.append(b);
                sb.append(next);
            }
        }
        Iterator<String> it3 = this.h.iterator();
        while (it3.hasNext()) {
            String next2 = it3.next();
            if (next2.length() > 0) {
                sb.append(b);
                sb.append(next2);
            }
        }
        if (this.i.size() > 0) {
            sb.append(b);
        }
        Iterator<String> it4 = this.i.iterator();
        while (it4.hasNext()) {
            String next3 = it4.next();
            if (next3.length() > 0) {
                sb.append(b);
                sb.append(next3);
            }
        }
        if (this.j.size() > 0) {
            sb.append(b);
        }
        Iterator<String> it5 = this.j.iterator();
        while (it5.hasNext()) {
            String next4 = it5.next();
            if (next4.length() > 0) {
                sb.append(b);
                sb.append(next4);
            }
        }
        if (this.k.size() > 0) {
            sb.append(b);
        }
        Iterator<String> it6 = this.k.iterator();
        while (it6.hasNext()) {
            String next5 = it6.next();
            if (next5.length() > 0) {
                sb.append(b);
                sb.append(next5);
            }
        }
        if (this.l.size() > 0) {
            sb.append(b);
        }
        Iterator<String> it7 = this.l.iterator();
        while (it7.hasNext()) {
            String next6 = it7.next();
            if (next6.length() > 0) {
                sb.append(b);
                sb.append(next6);
            }
        }
        sb.append(b);
        sb.append("@Override");
        sb.append(b);
        sb.append("protected void onCreate(Bundle _savedInstanceState) {");
        sb.append(b);
        // Modern Material setup, exactly like the IDE's own manager screens: only for an AndroidX
        // project whose Material Manager has Material 3 + dynamic colours switched on.
        final boolean _edge = isEdgeToEdge();
        final boolean _modern = isModernStructure();
        if (isModernMaterial()) {
            sb.append("com.google.android.material.color.com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);");
            sb.append(b);
        }
        if (_edge) {
            sb.append("_enableEdgeToEdge();");
            sb.append(b);
        }
        sb.append("super.onCreate(_savedInstanceState);");
        sb.append(b);
        sb.append("setContentView(R.layout." + this.d.fileName + ");");
        sb.append(b);
        if (_edge) {
            sb.append("_applyWindowInsets();");
            sb.append(b);
        }
        if (isModernMaterial() && !_edge) {
            // status bar icons follow the night mode instead of staying black on a dark bar
            sb.append("androidx.core.view.WindowInsetsControllerCompat _m3Bars = androidx.core.view.WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());");
            sb.append(b);
            sb.append("if (_m3Bars != null) { _m3Bars.setAppearanceLightStatusBars((getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK) != android.content.res.Configuration.UI_MODE_NIGHT_YES); }");
            sb.append(b);
        }
        sb.append("initialize(_savedInstanceState);");
        sb.append(b);
        if (this.g.a(this.d.getActivityName()).a()) {
            sb.append(hg.a(this.g.k, this.g.a(this.d.getActivityName()).c));
        } else {
            sb.append("initializeLogic();");
            sb.append(b);
        }
        sb.append("}");
        sb.append(b);
        if (this.g.a(this.d.getActivityName()).a()) {
            sb.append("@Override");
            sb.append(b);
            sb.append("public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {");
            sb.append(b);
            sb.append("super.onRequestPermissionsResult(requestCode, permissions, grantResults);");
            sb.append(b);
            sb.append("if (requestCode == 1000) {");
            sb.append(b);
            sb.append("initializeLogic();");
            sb.append(b);
            sb.append("}");
            sb.append(b);
            sb.append("}");
            sb.append(b);
        }
        sb.append(b);
        sb.append("private void initialize(Bundle _savedInstanceState) {");
        sb.append(b);
        Iterator<String> it8 = this.m.iterator();
        while (it8.hasNext()) {
            String next7 = it8.next();
            if (next7.length() > 0) {
                sb.append(b);
                sb.append(next7);
            }
        }
        Iterator<String> it9 = this.n.iterator();
        while (it9.hasNext()) {
            String next8 = it9.next();
            if (next8.length() > 0) {
                sb.append(b);
                sb.append(next8);
            }
        }
        Iterator<String> itT = this.t.iterator();
        while (itT.hasNext()) {
            String nextT = itT.next();
            if (nextT.length() > 0) {
                sb.append(b);
                sb.append(nextT);
            }
        }
        // Assignment-style listeners stay in initialize(); full class declarations go to inner-class list (s).
        appendListenerCode(sb, this.f.e());
        appendListenerCode(sb, this.f.f());
        appendListenerCode(sb, this.f.d());
        appendListenerCode(sb, this.f.g());
        sb.append(b);
        sb.append("}");
        sb.append(b);
        sb.append("private void initializeLogic() {");
        sb.append(b);
        if (this.o.length() > 0) {
            sb.append(this.o);
            sb.append(b);
        }
        sb.append("}");
        sb.append(b);
        if (_edge) {
            emitEdgeToEdge(sb);
        }
        if (_modern) {
            emitActivityResult(sb);
        } else {
        sb.append(b);
            sb.append("@Override");
        sb.append(b);
        sb.append("protected void onActivityResult(int _requestCode, int _resultCode, Intent _data) {");
        sb.append(b);
        sb.append("super.onActivityResult(_requestCode, _resultCode, _data);");
        sb.append(b);
        sb.append(b);
        sb.append("switch (_requestCode) {");
        sb.append(b);
        sb.append(this.f.b());
        sb.append(b);
        sb.append("default:");
        sb.append(b);
        sb.append("break;");
        sb.append(b);
        sb.append("}");
        sb.append(b);
        sb.append("}");
        sb.append(b);
        }
        if (this.d.hasActivityOption(4)) {
            this.f.a("onBackPressed", "DrawerLayout", "_drawer");
        }
        ArrayList<ViewBean> a2 = this.e.a(this.d.getXmlName());
        if (a2.size() > 0) {
            Iterator<ViewBean> it10 = a2.iterator();
            while (it10.hasNext()) {
                ViewBean next9 = it10.next();
                if (next9.type == 18) {
                    this.f.a("onStart", "MapView", next9.id);
                    this.f.a("onResume", "MapView", next9.id);
                    this.f.a("onPause", "MapView", next9.id);
                    this.f.a("onStop", "MapView", next9.id);
                    this.f.a("onDestroy", "MapView", next9.id);
                }
            }
        }
        String c2 = this.f.c();
        if (c2.length() > 0) {
            sb.append(b);
            sb.append(c2);
        }
        Iterator<String> it11 = this.p.iterator();
        while (it11.hasNext()) {
            sb.append(b);
            sb.append(it11.next());
            sb.append(b);
        }
        Iterator<String> it12 = this.q.iterator();
        while (it12.hasNext()) {
            sb.append(b);
            sb.append(it12.next());
            sb.append(b);
        }
        Iterator<String> itS = this.s.iterator();
        while (itS.hasNext()) {
            sb.append(b);
            sb.append(itS.next());
            sb.append(b);
        }
        sb.append(b);
        a(sb);
        sb.append(b);
        sb.append("}");
        sb.append(b);
        String _out = sb.toString();
        if (_modern) {
            // deprecated calls the block generators still emit -> the modern equivalents
            _out = _out.replace("startActivityForResult(", "_startForResult(");
            _out = _out.replace("new Handler()", "new Handler(android.os.Looper.getMainLooper())");
        }
        return stripGenerationStub(hg.j(_out));
    }

    /**
     * Route generated listener code:
     * - blocks that declare a full class (public class ...) → this.s (inner classes)
     * - FCM service markers → this.s (still inner for now; separate file can be extracted later)
     * - assignment / setListener style → stay inside initialize() via sb
     */
    private void appendListenerCode(StringBuilder sb, String code) {
        if (code == null || code.length() == 0) return;
        // Split on blank lines between top-level listener blocks
        // Split on blank lines, but NEVER inside an open { ... } block: a listener class / anonymous class
        // whose body contains a blank line was being cut in two (class header went to inner classes
        // without its closing brace, the rest + the final "}" ended up inside initialize()).
        String[] rawParts = code.split("\r\n\r\n|\n\n");
        ArrayList<String> parts = new ArrayList<String>();
        StringBuilder cur = new StringBuilder();
        for (String chunk : rawParts) {
            if (cur.length() > 0) cur.append("\r\n\r\n");
            cur.append(chunk);
            if (braceDepth(cur.toString()) <= 0) {
                parts.add(cur.toString());
                cur.setLength(0);
            }
        }
        if (cur.length() > 0) parts.add(cur.toString());
        StringBuilder initPart = new StringBuilder();
        for (String part : parts) {
            String t = part.trim();
            if (t.length() == 0) continue;
            // Strip FCM markers but keep the class body
            if (t.contains("FCM_SERVICE_CLASS:") || t.contains("FCM_SERVICE_CLASS_END")) {
                t = t.replaceAll("/\\*\\s*FCM_SERVICE_CLASS:[^*]*\\*/", "")
                     .replaceAll("/\\*\\s*FCM_SERVICE_CLASS_END\\s*\\*/", "")
                     .trim();
            }
            // A method / inner class / field declaration is a class MEMBER: it must not be
            // written inside initialize() (a method inside a method is invalid java).
            if (isClassMember(stripLeadingComments(t))
                    || t.startsWith("public class ") || t.contains("\npublic class ")
                    || t.contains("\r\npublic class ")) {
                // Ensure it is treated as a member (inner) class — strip leading public if needed is optional;
                // keep as-is so it matches existing FragmentAdapter style in this.s
                this.s.add(t);
            } else {
                if (initPart.length() > 0) initPart.append("\r\n\r\n");
                initPart.append(t);
            }
        }
        if (initPart.length() > 0) {
            sb.append(b);
            sb.append(b);
            sb.append(initPart.toString());
        }
    }

    /** net { minus } count, ignoring string/char literals and comments. */
    private static int braceDepth(String src) {
        int depth = 0;
        int n = src.length();
        int i = 0;
        while (i < n) {
            char c = src.charAt(i);
            if (c == '/' && i + 1 < n && src.charAt(i + 1) == '/') {
                while (i < n && src.charAt(i) != '\n') i++;
                continue;
            }
            if (c == '/' && i + 1 < n && src.charAt(i + 1) == '*') {
                int e = src.indexOf("*/", i + 2);
                i = e < 0 ? n : e + 2;
                continue;
            }
            if (c == '"' || c == '\'') {
                char q = c;
                i++;
                while (i < n && src.charAt(i) != q) {
                    i += (src.charAt(i) == '\\') ? 2 : 1;
                }
                i++;
                continue;
            }
            if (c == '{') depth++;
            else if (c == '}') depth--;
            i++;
        }
        return depth;
    }

    private void a(StringBuilder sb) {
        sb.append(p());
    }

    /** p: the @Deprecated utility methods block appended to every generated class. */
    public static String p() {
        return "@Deprecated" + b + "public void showMessage(String _s) {" + b + "Toast.makeText(getApplicationContext(), _s, Toast.LENGTH_SHORT).show();" + b + "}" + b + b + "@Deprecated" + b + "public int getLocationX(View _v) {" + b + "int _location[] = new int[2];" + b + "_v.getLocationInWindow(_location);" + b + "return _location[0];" + b + "}" + b + b + "@Deprecated" + b + "public int getLocationY(View _v) {" + b + "int _location[] = new int[2];" + b + "_v.getLocationInWindow(_location);" + b + "return _location[1];" + b + "}" + b + b + "@Deprecated" + b + "public int getRandom(int _min, int _max) {" + b + "Random random = new Random();" + b + "return random.nextInt(_max - _min + 1) + _min;" + b + "}" + b + b + "@Deprecated" + b + "public ArrayList<Double> getCheckedItemPositionsToArray(ListView _list) {" + b + "ArrayList<Double> _result = new ArrayList<Double>();" + b + "SparseBooleanArray _arr = _list.getCheckedItemPositions();" + b + "for (int _iIdx = 0; _iIdx < _arr.size(); _iIdx++) {" + b + "if (_arr.valueAt(_iIdx))" + b + "_result.add((double)_arr.keyAt(_iIdx));" + b + "}" + b + "return _result;" + b + "}" + b + b + "@Deprecated" + b + "public float getDip(int _input){" + b + "return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, _input, getResources().getDisplayMetrics());" + b + "}" + b + b + "@Deprecated" + b + "public int getDisplayWidthPixels(){" + b + "return getResources().getDisplayMetrics().widthPixels;" + b + "}" + b + b + "@Deprecated" + b + "public int getDisplayHeightPixels(){" + b + "return getResources().getDisplayMetrics().heightPixels;" + b + "}" + b;
    }
}
