package com.nexusteam.internal;
import com.nexusteam.blacklogics.R;

import android.content.Context;
import android.util.Log;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;

public class mc {

    private static final String TAG = "mc";   // logcat filter: adb logcat -s mc
    private static kv f374a;

    public static void a(Context context, boolean z) {
        Log.d(TAG, "[a(ctx,z)] ENTER z=" + z);
        if (f374a == null) {
            f374a = new kv(context, "P15");
            Log.d(TAG, "[a(ctx,z)] SUCCESS: kv initialized");
        } else {
            Log.d(TAG, "[a(ctx,z)] SKIP: kv already initialized");
        }
    }

    public static void a() {
        Log.d(TAG, "[a()] ENTER — syncing P15 prefs to disk");
        if (f374a == null) {
            Log.e(TAG, "[a()] FAIL: f374a is NULL — a(ctx,z) not called first?");
            return;
        }
        int count = 0;
        try {
            for (String next : f374a.a().keySet()) {
                a(next, f374a.c(next));
                count++;
            }
            f374a.c();
            Log.d(TAG, "[a()] SUCCESS: synced " + count + " entries");
        } catch (Exception e) {
            Log.e(TAG, "[a()] FAIL during sync: " + e.getMessage(), e);
        }
    }

    public static ArrayList<HashMap<String, Object>> b() {
        Log.d(TAG, "[b()] ENTER — scanning projects");
        ArrayList<HashMap<String, Object>> arrayList = new ArrayList<>();
        kk kkVar = new kk();
        File projectsRoot = new File(fe.d());
        File[] listFiles = projectsRoot.listFiles();
        if (listFiles == null) {
            Log.e(TAG, "[b()] FAIL: listFiles() returned null for dir=" + projectsRoot.getAbsolutePath());
            return arrayList;
        }
        Log.d(TAG, "[b()] Found " + listFiles.length + " entries in " + projectsRoot.getAbsolutePath());
        int loaded = 0;
        for (File file : listFiles) {
            try {
                if (new File(file, "project").exists()) {
                    HashMap<String, Object> a2 = ko.a(kkVar.b(kkVar.f(file.getAbsolutePath() + File.separator + "project")));
                    if (kr.c(a2, "sc_id").equals(file.getName())) {
                        arrayList.add(a2);
                        loaded++;
                        Log.d(TAG, "[b()] LOADED project sc_id=" + file.getName());
                    } else {
                        Log.w(TAG, "[b()] SKIP project: sc_id mismatch for dir=" + file.getName()
                                + " (meta sc_id=" + kr.c(a2, "sc_id") + ")");
                    }
                } else {
                    Log.d(TAG, "[b()] SKIP: no 'project' file in " + file.getName());
                }
            } catch (Exception e) {
                Log.e(TAG, "[b()] ERROR loading project dir=" + file.getName() + " : " + e.getMessage(), e);
            }
        }
        Log.d(TAG, "[b()] SUCCESS: loaded " + loaded + " projects");
        return arrayList;
    }

    public static String c() {
        Log.d(TAG, "[c()] ENTER — generate next sc_id");
        int parseInt = Integer.parseInt("600") + 1;
        Iterator<HashMap<String, Object>> it = b().iterator();
        while (it.hasNext()) {
            parseInt = Math.max(parseInt, Integer.parseInt(kr.c(it.next(), "sc_id")) + 1);
        }
        String result = String.valueOf(parseInt);
        Log.d(TAG, "[c()] SUCCESS: next sc_id=" + result);
        return result;
    }

    public static String d() {
        Log.d(TAG, "[d()] ENTER — generate next project name");
        ArrayList<HashMap<String, Object>> b = b();
        ArrayList arrayList = new ArrayList();
        Iterator<HashMap<String, Object>> it = b.iterator();
        while (it.hasNext()) {
            String c = kr.c(it.next(), "my_ws_name");
            if (c.equals("NewProject")) {
                arrayList.add(1);
            } else if (c.indexOf("NewProject") == 0) {
                try {
                    arrayList.add(Integer.valueOf(Integer.parseInt(c.substring(10))));
                } catch (Exception e) {
                    Log.w(TAG, "[d()] Could not parse name='" + c + "': " + e.getMessage());
                }
            }
        }
        Collections.sort(arrayList, new a());
        int i = 0;
        Iterator it2 = arrayList.iterator();
        while (it2.hasNext()) {
            int intValue = ((Integer) it2.next()).intValue();
            int i2 = i + 1;
            if (intValue != i2) {
                if (intValue != i) {
                    break;
                }
            } else {
                i = i2;
            }
        }
        if (i == 0) {
            Log.d(TAG, "[d()] SUCCESS: next name='NewProject' (none exists)");
            return "NewProject";
        }
        String result = "NewProject" + (i + 1);
        Log.d(TAG, "[d()] SUCCESS: next name='" + result + "'");
        return result;
    }

    public static HashMap<String, Object> a(String str) {
        Log.d(TAG, "[a(str)] ENTER sc_id=" + str);
        kk kkVar = new kk();
        HashMap<String, Object> hashMap = null;
        try {
            String b = fe.b(str);
            Log.d(TAG, "[a(str)] resolved path=" + b);
            if (!new File(b).exists()) {
                Log.e(TAG, "[a(str)] FAIL: project dir does NOT exist: " + b);
                return null;
            }
            HashMap<String, Object> a2 = ko.a(kkVar.b(kkVar.f(b + File.separator + "project")));
            try {
                if (!kr.c(a2, "sc_id").equals(str)) {
                    Log.e(TAG, "[a(str)] FAIL: sc_id mismatch (expected=" + str
                            + ", got=" + kr.c(a2, "sc_id") + ")");
                    return null;
                }
                Log.d(TAG, "[a(str)] SUCCESS: loaded project " + str);
                return a2;
            } catch (Exception e) {
                hashMap = a2;
                Log.e(TAG, "[a(str)] ERROR parsing meta: " + e.getMessage(), e);
                return hashMap;
            }
        } catch (Exception e2) {
            Log.e(TAG, "[a(str)] ERROR: " + e2.getMessage(), e2);
            return hashMap;
        }
    }

    public static HashMap<String, Object> b(String str) {
        Log.d(TAG, "[b(str)] ENTER pkg=" + str);
        Iterator<HashMap<String, Object>> it = b().iterator();
        while (it.hasNext()) {
            HashMap<String, Object> next = it.next();
            if (kr.c(next, "my_sc_pkg_name").equals(str) && kr.a(next, "proj_type") == 1) {
                Log.d(TAG, "[b(str)] SUCCESS: found project for pkg=" + str);
                return next;
            }
        }
        Log.w(TAG, "[b(str)] NOT FOUND: pkg=" + str);
        return null;
    }

    public static void a(String str, HashMap<String, Object> hashMap) {
        Log.d(TAG, "[a(str,map)] ENTER sc_id=" + str);
        File file = new File(fe.d());
        if (!file.exists()) {
            boolean ok = file.mkdirs();
            Log.d(TAG, "[a(str,map)] created projects root dir: " + ok);
        }
        String str2 = fe.b(str) + File.separator + "project";
        Log.d(TAG, "[a(str,map)] target file=" + str2);
        String a2 = ko.a(hashMap);
        kk kkVar = new kk();
        try {
            kkVar.a(str2, kkVar.g(a2));
            Log.d(TAG, "[a(str,map)] SUCCESS: wrote " + str2);
        } catch (Exception e) {
            Log.e(TAG, "[a(str,map)] FAIL writing " + str2 + " : " + e.getMessage(), e);
        }
    }

    public static void b(String str, HashMap<String, Object> hashMap) {
        Log.d(TAG, "[b(str,map)] ENTER sc_id=" + str);
        File file = new File(fe.b(str));
        if (!file.exists()) {
            Log.e(TAG, "[b(str,map)] FAIL: project dir does NOT exist: " + file.getAbsolutePath());
            return;
        }
        String str2 = file + File.separator + "project";
        Log.d(TAG, "[b(str,map)] target file=" + str2);
        kk kkVar = new kk();
        try {
            HashMap<String, Object> a2 = ko.a(kkVar.b(kkVar.f(str2)));
            if (kr.c(a2, "sc_id").equals(str)) {
                if (hashMap.containsKey("custom_icon")) {
                    a2.put("custom_icon", hashMap.get("custom_icon"));
                }
                if (hashMap.containsKey("proj_type")) {
                    a2.put("proj_type", hashMap.get("proj_type"));
                }
                if (hashMap.containsKey("published_dt")) {
                    a2.put("published_dt", hashMap.get("published_dt"));
                }
                a2.put("my_sc_pkg_name", hashMap.get("my_sc_pkg_name"));
                a2.put("my_ws_name", hashMap.get("my_ws_name"));
                a2.put("my_app_name", hashMap.get("my_app_name"));
                a2.put("sc_ver_code", hashMap.get("sc_ver_code"));
                a2.put("sc_ver_name", hashMap.get("sc_ver_name"));
                a2.put("sketchware_ver", hashMap.get("sketchware_ver"));
                a2.put("color_accent", hashMap.get("color_accent"));
                a2.put("color_primary", hashMap.get("color_primary"));
                a2.put("color_primary_dark", hashMap.get("color_primary_dark"));
                a2.put("color_control_highlight", hashMap.get("color_control_highlight"));
                a2.put("color_control_normal", hashMap.get("color_control_normal"));
                kkVar.a(str2, kkVar.g(ko.a(a2)));
                Log.d(TAG, "[b(str,map)] SUCCESS: updated " + str2);
            } else {
                Log.e(TAG, "[b(str,map)] FAIL: sc_id mismatch (expected=" + str
                        + ", got=" + kr.c(a2, "sc_id") + ")");
            }
        } catch (Exception e) {
            Log.e(TAG, "[b(str,map)] ERROR: " + e.getMessage(), e);
        }
    }

    public static void a(Context context, String str) {
        Log.d(TAG, "[a(ctx,str)] ENTER delete project sc_id=" + str);
        File file = new File(fe.b(str));
        if (!file.exists()) {
            Log.e(TAG, "[a(ctx,str)] FAIL: project dir does NOT exist: " + file.getAbsolutePath());
            return;
        }
        kk kkVar = new kk();
        kkVar.a(file);
        kkVar.d(fe.a(str));
        kkVar.d(fe.r() + File.separator + str);
        kkVar.d(fe.s() + File.separator + str);
        kkVar.d(fe.t() + File.separator + str);
        kkVar.d(fe.q() + File.separator + str);
        kkVar.d(fe.d(str));
        kkVar.d(fe.e(str));
        new kv(context, "D01_" + str).c();
        new kv(context, "D02_" + str).c();
        new kv(context, "D03_" + str).c();
        new kv(context, "D04_" + str).c();
        Log.d(TAG, "[a(ctx,str)] SUCCESS: deleted project " + str);
    }

    static class a implements Comparator<Integer> {
        a() {
        }

        public int compare(Integer num, Integer num2) {
            return num.compareTo(num2);
        }
    }
}