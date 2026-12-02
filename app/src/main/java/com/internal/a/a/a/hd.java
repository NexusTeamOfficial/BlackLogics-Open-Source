package com.nexusteam.internal;

import com.nexusteam.internal.beans.BlockBean;
import com.nexusteam.internal.beans.ComponentBean;
import com.nexusteam.internal.beans.EventBean;
import com.nexusteam.internal.beans.ProjectFileBean;
import com.nexusteam.internal.beans.ViewBean;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class hd {

    private ProjectFileBean f252a;
    private es b;
    private ArrayList<c> c = new ArrayList<>();
    private ArrayList<c> d = new ArrayList<>();
    private ArrayList<a> e = new ArrayList<>();
    private ArrayList<c> f = new ArrayList<>();
    private ArrayList<c> g = new ArrayList<>();
    private ArrayList<b> h = new ArrayList<>();
    /** Import targets only ("a.b.C"). hf writes each of these as {@code import a.b.C;}. */
    public ArrayList<String> i = new ArrayList<>();
    /**
     * Listener / custom-event snippets that belong in the CLASS BODY (or in initialize() as a
     * statement) — never in the import block. They used to be pushed into {@link #i}, which is why
     * a listeners.json component came out as {@code import public void testListeners() { ... }}.
     */
    public ArrayList<String> listenerCode = new ArrayList<>();
    /**
     * onBackPressed event body. AndroidX projects get a modern OnBackPressedCallback (registered in
     * initialize()) instead of the deprecated {@code @Override onBackPressed()}.
     */
    private String backPressedBody = "";
    private HashMap<String, String> j = new HashMap<>();

    public hd(es esVar, ProjectFileBean projectFileBean, lw lwVar) {
        this.b = esVar;
        this.f252a = projectFileBean;
        ArrayList arrayList = new ArrayList();
        arrayList.addAll(lwVar.a(projectFileBean.getXmlName()));
        if (projectFileBean.hasActivityOption(8)) {
            arrayList.add(lwVar.d(projectFileBean.getXmlName()));
        }
        if (arrayList.size() > 0) {
            Iterator it = arrayList.iterator();
            while (it.hasNext()) {
                ViewBean viewBean = (ViewBean) it.next();
                this.c.add(new c(viewBean.id, viewBean.getClassInfo()));
            }
        }
        ArrayList<ComponentBean> k = lwVar.k(projectFileBean.getJavaName());
        if (k.size() > 0) {
            Iterator<ComponentBean> it2 = k.iterator();
            while (it2.hasNext()) {
                ComponentBean next = it2.next();
                if (next.type == 12 || next.type == 13) {
                    this.f.add(new c(next.componentId, next.getClassInfo()));
                } else {
                    this.d.add(new c(next.componentId, next.getClassInfo()));
                }
            }
        }
        if (projectFileBean.hasActivityOption(4)) {
            ArrayList<ViewBean> a2 = lwVar.a(projectFileBean.getDrawerXmlName());
            if (a2.size() > 0) {
                Iterator<ViewBean> it3 = a2.iterator();
                while (it3.hasNext()) {
                    ViewBean next2 = it3.next();
                    ArrayList<c> arrayList2 = this.g;
                    arrayList2.add(new c("_drawer_" + next2.id, next2.getClassInfo()));
                }
            }
        }
        a(lwVar.j(projectFileBean.getJavaName()), lwVar.l(projectFileBean.getJavaName()));
    }

    private void a(ArrayList<EventBean> arrayList, HashMap<String, ArrayList<BlockBean>> hashMap) {
        Iterator<EventBean> it = arrayList.iterator();
        while (it.hasNext()) {
            EventBean next = it.next();
            ArrayList arrayList2 = hashMap.get(next.targetId + EventBean.SEPARATOR + next.eventName);
            String str = "";
            if (arrayList2 != null && arrayList2.size() > 0) {
                str = new hb(this.f252a.getActivityName(), this.b, next.eventName, arrayList2).a();
            }
            switch (next.eventType) {
                case 1:
                    b(next.targetId, next.eventName, str);
                    break;
                case 2:
                    if (next.targetType != 12 && next.targetType != 13) {
                        if (next.targetType != 15 && next.targetType != 16) {
                            d(next.targetId, next.eventName, str);
                            break;
                        } else {
                            a(next.targetType, next.targetId, next.eventName, str);
                            break;
                        }
                    } else {
                        e(next.targetId, next.eventName, str);
                        break;
                    }
                case 3:
    // Imports event ka body raw import lines hota hai.
    // Ise class body me method/code ki tarah emit mat karo.
    if ("Imports".equals(next.eventName)) {
        break;
    }
    a(next.eventName, str);
    break;
                case 4:
                    c(next.targetId, next.eventName, str);
                    break;
            }
        }
    }

    public ArrayList<String> a() {
        return this.i;
    }

    public void a(String str, String str2, String str3) {
        if (!this.j.containsKey(str)) {
            this.j.put(str, hg.c(str, str2, str3));
        }
    }

    private void a(String str, String str2) {
        // AndroidX: the back press goes through the dispatcher, not the deprecated override
        if ("onBackPressed".equals(str) && this.b != null && this.b.k) {
            this.backPressedBody = (this.backPressedBody.length() == 0)
                    ? (str2 == null ? "" : str2)
                    : this.backPressedBody + "\r\n" + (str2 == null ? "" : str2);
            return;
        }
        Iterator<a> it = this.e.iterator();
        while (it.hasNext()) {
            a next = it.next();
            if (next.f253a.equals(str)) {
                next.a(str2);
                return;
            }
        }
        a aVar = new a(str);
        aVar.a(str2);
        this.e.add(aVar);
    }

    private void a(int i2, String str, String str2, String str3) {
        Iterator<b> it = this.h.iterator();
        boolean z = false;
        while (it.hasNext()) {
            b next = it.next();
            if (next.b.equals(str)) {
                if (str2.equals("onPictureTaken") || str2.equals("onFilesPicked")) {
                    next.a(str3);
                    return;
                } else if (str2.equals("onPictureTakenCancel") || str2.equals("onFilesPickedCancel")) {
                    next.b(str3);
                    return;
                } else {
                    z = true;
                }
            }
        }
        if (!z) {
            b bVar = new b(i2, str);
            if (str2.equals("onPictureTaken") || str2.equals("onFilesPicked")) {
                bVar.a(str3);
            } else if (str2.equals("onPictureTakenCancel") || str2.equals("onFilesPickedCancel")) {
                bVar.b(str3);
            }
            this.h.add(bVar);
        }
    }

    public String b() {
        StringBuilder sb = new StringBuilder(4096);
        Iterator<b> it = this.h.iterator();
        while (it.hasNext()) {
            String a2 = it.next().a();
            if (sb.length() > 0 && a2.length() > 0) {
                sb.append("\r\n");
                sb.append("\r\n");
            }
            sb.append(a2);
        }
        return sb.toString();
    }

    public String c() {
        StringBuilder sb = new StringBuilder(4096);
        for (Map.Entry next : this.j.entrySet()) {
            String str = (String) next.getKey();
            String str2 = (String) next.getValue();
            boolean z = false;
            Iterator<a> it = this.e.iterator();
            while (true) {
                if (it.hasNext()) {
                    if (it.next().f253a.equals(str)) {
                        z = true;
                        break;
                    }
                } else {
                    break;
                }
            }
            if (!z) {
                a aVar = new a(str);
                aVar.a(str2);
                this.e.add(aVar);
            }
        }
        Iterator<a> it2 = this.e.iterator();
while (it2.hasNext()) {
    a nextA = it2.next();
    if ("Imports".equals(nextA.f253a)) {
        continue; // body already handled in hf.collectImportsEvent()
    }
    String a2 = nextA.a();
    if (sb.length() > 0 && a2.length() > 0) {
        sb.append("\r\n");
        sb.append("\r\n");
    }
    sb.append(a2);
}
        return sb.toString();
    }

    /**
     * Registration line for the modern back callback (empty when the screen has no onBackPressed
     * event or the project is not AndroidX). hf puts this inside initialize().
     */
    public String backPressWiring() {
        if (this.backPressedBody.length() == 0) return "";
        return "getOnBackPressedDispatcher().addCallback(this, new androidx.activity.OnBackPressedCallback(true) {"
                + "\r\n@Override public void handleOnBackPressed() { _onBackPressed(); }\r\n});";
    }

    /** The user's onBackPressed blocks, as a private method (empty when there is no such event). */
    public String backPressedMethod() {
        if (this.backPressedBody.length() == 0) return "";
        return "private void _onBackPressed() {\r\n" + this.backPressedBody + "\r\n}";
    }

    /** Attaches {@code body} to the listener variable called {@code name}. */
    private boolean a(c owner, String name, String body) {
        boolean matched = false;
        if (owner == null || owner.c.size() == 0) return false;
        Iterator<d> it = owner.c.iterator();
        while (it.hasNext()) {
            d next = it.next();
            if (next.c.size() > 0) {
                Iterator<a> it2 = next.c.iterator();
                while (it2.hasNext()) {
                    a next2 = it2.next();
                    if (next2.f253a.equals(name)) {
                        next2.a(body);
                        next.b = true;
                        matched = true;
                        break;
                    }
                }
                if (next.b) {
                    this.i.addAll(ev.e(next.f256a));
                }
            }
        }
        return matched;
    }

    /** Design event name -> the listener variable that hg can wire it to. */
    static String listenerNameFor(String event) {
        if (event == null) return null;
        if ("onClick".equals(event)) return "onClickListener";
        if ("onLongClick".equals(event)) return "onLongClickListener";
        if ("onTouch".equals(event)) return "onTouchListener";
        if ("onFocusChange".equals(event)) return "onFocusChangeListener";
        if ("onTextChanged".equals(event)) return "onTextChangedListener";
        if ("onEditorAction".equals(event)) return "onEditorActionListener";
        if ("onCheckedChange".equals(event)) return "onCheckChangedListener";
        if ("onProgressChanged".equals(event)) return "onSeekBarChangeListener";
        if ("onStartTrackingTouch".equals(event) || "onStopTrackingTouch".equals(event)) return "onSeekBarChangeListener";
        if ("onItemSelected".equals(event) || "onNothingSelected".equals(event)) return "onItemSelectedListener";
        if ("onItemClicked".equals(event)) return "onItemClickListener";
        if ("onItemLongClicked".equals(event)) return "onItemLongClickListener";
        if ("onTabSelected".equals(event) || "onTabUnselected".equals(event) || "onTabReselected".equals(event)) return "onTabSelectedListener";
        if ("onPageSelected".equals(event) || "onPageScrolled".equals(event) || "onPageScrollStateChanged".equals(event)) return "onPageChangeListener";
        if ("onRefresh".equals(event)) return "onRefreshListener";
        if ("onNavigationItemSelected".equals(event)) return "onNavigationItemSelectedListener";
        if ("onOffsetChanged".equals(event)) return "onOffsetChangedListener";
        if ("onQueryTextSubmit".equals(event) || "onQueryTextChange".equals(event)) return "onQueryTextListener";
        if ("onRatingChanged".equals(event)) return "onRatingBarChangeListener";
        if ("onValueChange".equals(event)) return "onValueChangeListener";
        if ("onDateChange".equals(event)) return "onDateChangeListener";
        if ("onMapReady".equals(event)) return "onMapReadyCallback";
        if ("onPatternDetected".equals(event)) return "onPatternLockListener";
        if ("onOTPComplete".equals(event)) return "onOTPCompleteListener";
        if ("onCloseIconClick".equals(event)) return "onCloseIconClickListener";
        if ("onEndIconClick".equals(event)) return "onEndIconClickListener";
        if ("onMenuItemClick".equals(event)) return "onMenuItemClickListener";
        if ("onNavigationClick".equals(event)) return "onNavigationClickListener";
        if ("onScrolled".equals(event) || "onScrollStateChanged".equals(event)) return "recyclerScrollListener";
        if ("onPageStarted".equals(event) || "onPageFinished".equals(event)) return "webViewClient";
        return null;
    }

    private void b(String str, String str2, String str3) {
        Iterator<c> it = this.c.iterator();
        while (it.hasNext()) {
            c next = it.next();
            if (next.f255a.equals(str)) {
                next.a(str2, str3);
                return;
            }
        }
    }

    private void c(String str, String str2, String str3) {
        String str4 = "_drawer_" + str;
        Iterator<c> it = this.g.iterator();
        while (it.hasNext()) {
            c next = it.next();
            if (next.f255a.equals(str4)) {
                next.a(str2, str3);
                return;
            }
        }
    }

    public String d() {
        StringBuilder sb = new StringBuilder(4096);
        Iterator<c> it = this.g.iterator();
        while (it.hasNext()) {
            String a2 = it.next().a();
            if (sb.length() > 0 && a2.length() > 0) {
                sb.append("\r\n");
                sb.append("\r\n");
            }
            sb.append(a2);
        }
        return sb.toString();
    }

    public String e() {
        StringBuilder sb = new StringBuilder(4096);
        Iterator<c> it = this.c.iterator();
        while (it.hasNext()) {
            String a2 = it.next().a();
            if (sb.length() > 0 && a2.length() > 0) {
                sb.append("\r\n");
                sb.append("\r\n");
            }
            sb.append(a2);
        }
        return sb.toString();
    }

    private void d(String str, String str2, String str3) {
        Iterator<c> it = this.d.iterator();
        while (it.hasNext()) {
            c next = it.next();
            if (next.f255a.equals(str)) {
                next.a(str2, str3);
                return;
            }
        }
    }

    public String f() {
        StringBuilder sb = new StringBuilder(4096);
        Iterator<c> it = this.d.iterator();
        while (it.hasNext()) {
            String a2 = it.next().a();
            if (sb.length() > 0 && a2.length() > 0) {
                sb.append("\r\n");
                sb.append("\r\n");
            }
            sb.append(a2);
        }
        return sb.toString();
    }

    private void e(String str, String str2, String str3) {
        Iterator<c> it = this.f.iterator();
        while (it.hasNext()) {
            c next = it.next();
            if (next.f255a.equals(str)) {
                next.a(str2, str3);
                return;
            }
        }
    }

    public String g() {
        StringBuilder sb = new StringBuilder(4096);
        Iterator<c> it = this.f.iterator();
        while (it.hasNext()) {
            c next = it.next();
            next.b();
            String a2 = next.a();
            if (sb.length() > 0 && a2.length() > 0) {
                sb.append("\r\n");
                sb.append("\r\n");
            }
            sb.append(a2);
        }
        return sb.toString();
    }

    class c {

        String f255a;
        hc b;
        ArrayList<d> c = new ArrayList<>();

        public void b() {
        }

        public c(String str, hc hcVar) {
            this.f255a = str;
            this.b = hcVar;
            String[] c2 = ex.c(hcVar);
            if (c2.length > 0) {
                for (String str2 : c2) {
                    if (this.c.indexOf(str2) < 0) {
                        this.c.add(new d(str2));
                    }
                }
                // Force-generate listener wrappers for these component types.
                // InterstitialAd removed — modern AdMob 25+ uses InterstitialAdLoadCallback, not old AdListener.
                if (hcVar.a().equals("FirebaseDB") || hcVar.a().equals("FirebaseStorage") || hcVar.a().equals("FirebaseAuth") || hcVar.a().equals("Gyroscope") || hcVar.a().equals("WebView") || hcVar.a().equals("RequestNetwork") || hcVar.a().equals("BluetoothConnect") || hcVar.a().equals("PhoneAuth") || hcVar.a().equals("RewardedAd") || hcVar.a().equals("BroadcastReceiver")) {
                    Iterator<d> it = this.c.iterator();
                    while (it.hasNext()) {
                        it.next().b = true;
                    }
                }
            }
        }

        public void a(String str, String str2) {
            // RecyclerView item bind/click events are generated inside the Adapter (hf.l / hg.k),
            // not via AdapterView.setOnItemClickListener (invalid on RecyclerView).
            if (this.b != null && this.b.a("RecyclerView")) {
                if ("onItemClicked".equals(str)
                        || "onItemLongClicked".equals(str)
                        || "onBindCustomView".equals(str)
                        || "onCustomListBind".equals(str)
                        || "onScrolled".equals(str)
                        || "onScrollStateChanged".equals(str)) {
                    return;
                }
            }
            // 1) exact listener-variable name
            if (hd.this.a(this, str, str2)) return;
            // 2) design event -> its listener variable (onClick -> onClickListener)
            String alt = listenerNameFor(str);
            if (alt != null && !alt.equals(str) && hd.this.a(this, alt, str2)) return;
            // 3) custom event from events.json / listeners.json, or an event with no listener
            //    variable: wire it straight through hg (it knows the per-class listener API).
            try {
                String code = null;
                boolean custom = false;
                try {
                    custom = com.nexusteam.internal.manager.EventManager.isCustomEvent(str);
                } catch (Throwable ignored) {
                }
                if (custom) {
                    // the template (with %s = blocks and ### = component id) lives in the 2-arg
                    // builder; the 3-arg one only wraps built-in events, so use it directly.
                    code = hg.b(str, str2);
                    if (code != null && code.length() > 0) {
                        code = code.replace("###", this.f255a);
                    }
                }
                if (code == null || code.length() == 0) {
                    code = hg.b(str, this.f255a, str2);
                }
                // NOT an import: this is listener code (###.setOnXListener(...) or a whole
                // method). hf.routeExtraCode() decides whether it goes into the class body or
                // into initialize().
                if (code != null && code.length() > 0) hd.this.listenerCode.add(code);
            } catch (Throwable ignored) {
            }
        }

        public String a() {
            StringBuilder sb = new StringBuilder(4096);
            Iterator<d> it = this.c.iterator();
            while (it.hasNext()) {
                String a2 = it.next().a(this.f255a);
                if (sb.length() > 0 && a2.length() > 0) {
                    sb.append("\r\n");
                    sb.append("\r\n");
                }
                sb.append(a2);
            }
            return sb.toString();
        }
    }

    class d {

        String f256a;
        boolean b = false;
        ArrayList<a> c;

        public d(String str) {
            this.f256a = str;
            this.c = new ArrayList<>();
            String[] a2 = ex.a(str);
            if (a2.length > 0) {
                for (String aVar : a2) {
                    this.c.add(new a(aVar));
                }
            }
        }

        public String a(String str) {
            if (!this.b) {
                return "";
            }
            StringBuilder sb = new StringBuilder(4096);
            Iterator<a> it = this.c.iterator();
            while (it.hasNext()) {
                String a2 = it.next().a();
                if (a2 == null || a2.trim().length() == 0) continue;
                if (sb.length() > 0) {
                    sb.append("\r\n");
                    sb.append("\r\n");
                }
                sb.append(a2.trim());
            }
            String combined = sb.toString().trim();
            if (combined.length() == 0) return "";
            return hg.b(this.f256a, str, combined);
        }
    }

    class a {

        String f253a = "";
        String b = "";

        public a(String str) {
            this.f253a = str;
        }

        public void a(String str) {
            this.b = str;
        }

        public String a() {
            return hg.b(this.f253a, this.b);
        }
    }

    class b {

        int f254a = 0;
        String b = "";
        String c = "";
        String d = "";

        public b(int i, String str) {
            this.f254a = i;
            this.b = str;
        }

        public void a(String str) {
            this.c = str;
        }

        public void b(String str) {
            this.d = str;
        }

        public String a() {
            return hg.a(this.f254a, this.b, this.c, this.d);
        }
    }
}
