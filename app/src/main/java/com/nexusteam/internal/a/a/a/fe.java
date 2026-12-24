package com.nexusteam.internal;
import com.nexusteam.blacklogics.R;

import android.content.Context;
import android.os.Environment;
import com.android.sdklib.repository.RepoConstants;
import java.io.File;

public class fe {
    public static final String A = ("blacklogics" + File.separator + "localization" + File.separator + "strings_provided.xml");
    public static final String B;
    public static final String C = ("blacklogics" + File.separator + "keystore");
    public static final String D = ("blacklogics" + File.separator + "keystore" + File.separator + "release_key.jks");
    public static final String E;
    public static final String F = (".blacklogics" + File.separator + "upload");
    public static final String[] G = {"subs_year_01", "subs_50_year_01", "subs_30_year_01", "subs_20_year_01", "subs_month_06", "subs_month_03", "subs_month_01", "subs_50_month_01", "subs_30_month_01", "subs_20_month_01"};
    public static final long[] H = {32140800000L, 32140800000L, 32140800000L, 32140800000L, 16070400000L, 8035200000L, 2678400000L, 2678400000L, 2678400000L, 2678400000L};
    public static final String[] I = {"subs_month_01", "subs_year_01"};
    public static final String[] J = {"subs_50_month_01", "subs_50_year_01"};
    public static final String[] K = {"subs_30_month_01", "subs_30_year_01"};
    public static final String[] L = {"subs_20_month_01", "subs_20_year_01"};
    public static final String[] M = {"F83085529A75E7A8CEDD64013B1A374B", "90C443DFAB7F23424DE7E079787466CD", "F83085529A75E7A8CEDD64013B1A374B", "C99E5B3F179203AE2749F8F9B5A7493A", "100EFD7391FF1BEE4A1E2F960A1B8AF2"};
    public static final String[] N = {"1486507718310013_1788685811425534", "1486507718310013_1804931006467681", "1486507718310013_1805009746459807", "1486507718310013_1805001526460629", "1486507718310013_1805273579766757", "1486507718310013_1805397669754348", "1486507718310013_1805436593083789", "1486507718310013_1805666736394108", "1486507718310013_1805724186388363", "1486507718310013_1809233042704144"};
    public static final String[] O = {"255022168522663_266931247331755", "255022168522663_268282677196612", "255022168522663_268283823863164", "255022168522663_266575314034015", "255022168522663_279474749410738"};
    public static final String[] P = {"Activity", "CustomView"};

    public static final String f134a = (".blacklogics" + File.separator + RepoConstants.NODE_LIBS);
    public static final String b = (".blacklogics" + File.separator + "mysc");
    public static final String c = (".blacklogics" + File.separator + "mysc" + File.separator + "list");
    public static final String d;
    public static final String e = (".blacklogics" + File.separator + "bak");
    public static final String f = (".blacklogics" + File.separator + RepoConstants.FD_TEMP + File.separator + "images");
    public static final String g = (".blacklogics" + File.separator + RepoConstants.FD_TEMP + File.separator + "sounds");
    public static final String h = (".blacklogics" + File.separator + RepoConstants.FD_TEMP + File.separator + "fonts");
    public static final String i = (".blacklogics" + File.separator + RepoConstants.FD_TEMP + File.separator + "proj");
    public static final String j = (".blacklogics" + File.separator + RepoConstants.FD_TEMP + File.separator + "data");
    public static final String k = (".blacklogics" + File.separator + RepoConstants.FD_TEMP + File.separator + "iconpack");
    public static final String l;
    public static final String m = (".blacklogics" + File.separator + "resources" + File.separator + "icons");
    public static final String n = (".blacklogics" + File.separator + "resources" + File.separator + "images");
    public static final String o = (".blacklogics" + File.separator + "resources" + File.separator + "sounds");
    public static final String p = (".blacklogics" + File.separator + "resources" + File.separator + "fonts");
    public static final String q = "";
    public static final String r = (q + File.separator + "apk");
    public static final String s = (q + File.separator + "data");
    public static final String t = (".blacklogics" + File.separator + "tutorial" + File.separator + "images");
    public static final String u = (".blacklogics" + File.separator + "tutorial" + File.separator + "sounds");
    public static final String v = (".blacklogics" + File.separator + "tutorial" + File.separator + "fonts");
    public static final String w = (".blacklogics" + File.separator + "tutorial" + File.separator + "proj");
    public static final String x;
    public static final String y = ("blacklogics" + File.separator + "localization");
    public static final String z = ("blacklogics" + File.separator + "localization" + File.separator + "strings.xml");

    public static String a() {
        return "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAxqe7Fu3i3VfnKRSRRljTsMuk7Br0dXaFdGnMNCzMGLQ72PSTEAUo4sXs5+Utmdf9R2s2tZyArdnehk9+Q72F0XzEZGeVfgzfLky7ffuk04yxUye/FlXBun/s0F7g2496+PyfXCP9jIBdncvQ9kaT8Xn6F/j0s2TqS/6xlCD38eYgCVFyp1mld1vYhGCZBlQvXFVJAoKCzqN2QZVO5KarkyTQSGeudvV/UQsJgyHh5zTZKnla1VIVj1Wl3nBb//s2dsmFnAx3500Y/h//XHveLUS7BkP34AGGWPLuoyJruLNvrZ3uUNDnCgnW4+z8Ilaj2SwCTeqQvvw/suZdExs88QIDAQAB";
    }

    public static String a(int i2) {
        switch (i2) {
            case 0: return "linear";
            case 1: return "relative";
            case 2: return "hscroll";
            case 3: return "button";
            case 4: return "textview";
            case 5: return "edittext";
            case 6: return "imageview";
            case 7: return "webview";
            case 8: return "progressbar";
            case 9: return "listview";
            case 10: return "spinner";
            case 11: return "checkbox";
            case 12: return "vscroll";
            case 13: return "switch";
            case 14: return "seekbar";
            case 15: return "calendarview";
            case 16: return "fab";
            case 17: return "adview";
            case 18: return "mapview";
            case 19: return "radiobutton";
            case 20: return "radiogroup";
            case 21: return "togglebutton";
            case 22: return "ratingbar";
            case 23: return "numberpicker";
            case 24: return "videoview";
            case 25: return "gridview";
            case 26: return "autocomplete";
            case 27: return "datepicker";
            case 28: return "timepicker";
            case 29: return "materialbutton";
            case 30: return "materialcard";
            case 31: return "textinputlayout";
            case 32: return "textinputedittext";
            case 33: return "chip";
            case 34: return "chipgroup";
            case 35: return "bottomnav";
            case 36: return "tablayout";
            case 37: return "switchmaterial";
            case 38: return "slider";
            case 39: return "recyclerview";
            case 40: return "viewpager";
            case 41: return "viewpager2";
            case 42: return "cardview";
            case 43: return "constraint";
            case 44: return "coordinator";
            case 45: return "nestedscroll";
            case 46: return "lottie";
            case 47: return "circleimage";
            case 48: return "navigationview";
            case 49: return "searchview";
            case 50: return "framelayout";
            case 51: return "gridlayout";
            case 52: return "tablelayout";
            case 53: return "imagebutton";
            case 54: return "expandablelistview";
            case 55: return "collapsingtoolbar";   // FIXED: was "materialbutton"
            case 56: return "motionlayout";
            case 57: return "webview";             // FIXED: was "materialbutton" (registry: WebView)
            case 58: return "materialtoolbar";
            case 59: return "swiperefresh";
            case 60: return "shapeableimage";
            case 61: return "circularprogress";
            case 62: return "linearprogress";
            case 63: return "inputchip";
            case 64: return "filterchip";
            case 65: return "choicechip";
            case 66: return "bottomappbar";
            case 67: return "slider";              // FIXED: was "bottomnav" (registry: Slider)
            case 68: return "patternlockview";
            case 69: return "codeview";
            case 70: return "otpview";
            case 71: return "bubblelayout";
            case 72: return "badgeview";
            case 73: return "youtubeplayer";
            case 75: return "nativeadview";
            case 76: return "tablayout";
            case 77: return "chip";
            case 84: return "mapview";
            case 90: return "materialspinner";
            case 85: return "mapview";
            case 91: return "radiogroup";
            case 92: return "materialcheckbox";
            case 93: return "switchmaterial";
            case 94: return "textinputedittext";
            case 95: return "framelayout";
            case 96: return "framelayout";
            case 97: return "space";
            case 98: return "space";
            case 100: return "analogclock";
            case 101: return "textclock";
            case 102: return "space";
            case 103: return "view";
            case 104: return "appbar";
            case 105: return "drawer";
            case 106: return "chronometer";
            case 200: return "fab";
            case 201: return "extendedfab";
            case 202: return "buttongroup";
            case 203: return "segmentedbutton";
            case 204: return "linearprogress";
            case 205: return "circularprogress";
            case 206: return "loadingbar";
            case 207: return "appbar";
            case 208: return "drawer";
            case 209: return "navigationrail";
            case 210: return "materialcheckbox";
            case 211: return "materialradio";
            case 212: return "materialswitch";
            case 213: return "rangeslider";
            case 214: return "autocomplete";
            case 215: return "divider";
            case 216: return "button";
            case 217: return "textview";
            case 218: return "edittext";
            case 219: return "imageview";
            case 220: return "imagebutton";
            case 221: return "checkbox";
            case 222: return "radiobutton";
            case 223: return "autocomplete";
            case 224: return "multiautocomplete";
            case 225: return "spinner";
            case 226: return "seekbar";
            case 227: return "ratingbar";
            case 228: return "togglebutton";
            case 229: return "checkedtextview";
            case 230: return "toolbar";
            case 231: return "linear";
            case 232: return "textview";
            case 233: return "searchbar";
            case 234: return "barrier";
            case 235: return "flow";
            case 236: return "group";
            case 107: return "extendedfab";
            case 108: return "space";
            case 109: return "tablerow";
            case 110: return "multiautocomplete";
            case 111: return "checkedtextview";
            case 112: return "materialdivider";
            case 113: return "signinbutton";
            case 74:
            return "exoplayer";
            case 78:
            return "materialcalendar";
            case 79:
            return "timepicker";
            case 80:
            return "datepicker";
            case 81:
            return "materialspinner";
            case 82:
            return "mapfragment";
            case 83:
            return "mapfragment";
            case 86:
            return "playerview";
            case 87:
            return "vector";
            case 88:
            return "animator";
            case 89:
            return "drawable";
            default: return "widget";
        }
    }

    public static String b(int i2) {
        switch (i2) {
            case 1: return "SL-01";
            case 2: return "SL-02";
            case 3: return "SL-03";
            case 4: return "SL-04";
            default: return "SL-01";
        }
    }

    static {
        StringBuilder sb = new StringBuilder();
        sb.append(".blacklogics");
        sb.append(File.separator);
        sb.append("data");
        d = sb.toString();
        StringBuilder sb2 = new StringBuilder();
        sb2.append(".blacklogics");
        sb2.append(File.separator);
        sb2.append("resources");
        l = sb2.toString();
        StringBuilder sb4 = new StringBuilder();
        sb4.append(".blacklogics");
        sb4.append(File.separator);
        sb4.append("collection");
        x = sb4.toString();
        StringBuilder sb5 = new StringBuilder();
        sb5.append("blacklogics");
        sb5.append(File.separator);
        sb5.append("signed_apk");
        B = sb5.toString();
        StringBuilder sb6 = new StringBuilder();
        sb6.append("blacklogics");
        sb6.append(File.separator);
        sb6.append("service_account");
        E = sb6.toString();
    }

    public static String b() {
        File externalStorageDirectory = new File("/storage/emulated/0/");
        return new File(externalStorageDirectory, ".blacklogics" + File.separator).getAbsolutePath();
    }

    public static String c() {
        return new File("/storage/emulated/0/", f134a).getAbsolutePath();
    }

    public static String a(String str) {
        return new File("/storage/emulated/0/", b + File.separator + str).getAbsolutePath();
    }

    public static String d() {
        return new File("/storage/emulated/0/", c).getAbsolutePath();
    }

    public static String b(String str) {
        return new File("/storage/emulated/0/", c + File.separator + str).getAbsolutePath();
    }

    public static final String e() {
        return new File("/storage/emulated/0/", "blacklogics").getAbsolutePath();
    }

    public static final String f() {
        return new File("/storage/emulated/0/", y).getAbsolutePath();
    }

    public static final String g() {
        return new File("/storage/emulated/0/", z).getAbsolutePath();
    }

    public static final String h() {
        return new File("/storage/emulated/0/", A).getAbsolutePath();
    }

    public static final String i() {
        return new File("/storage/emulated/0/", B).getAbsolutePath();
    }

    @Deprecated
    public static final String j() {
        return new File("/storage/emulated/0/", C).getAbsolutePath();
    }

    public static final String k() {
        return new File("/storage/emulated/0/", D).getAbsolutePath();
    }

    public static final String l() {
        return new File("/storage/emulated/0/", E).getAbsolutePath();
    }

    public static String m() {
        return new File("/storage/emulated/0/", f).getAbsolutePath();
    }

    public static String n() {
        return new File("/storage/emulated/0/", g).getAbsolutePath();
    }

    public static String o() {
        return new File("/storage/emulated/0/", h).getAbsolutePath();
    }

    public static String p() {
        return new File("/storage/emulated/0/", k).getAbsolutePath();
    }

    public static String q() {
        return new File("/storage/emulated/0/", m).getAbsolutePath();
    }

    public static String r() {
        return new File("/storage/emulated/0/", n).getAbsolutePath();
    }

    public static String s() {
        return new File("/storage/emulated/0/", o).getAbsolutePath();
    }

    public static String t() {
        return new File("/storage/emulated/0/", p).getAbsolutePath();
    }

    public static String u() {
        return new File("/storage/emulated/0/", q).getAbsolutePath();
    }

    public static String v() {
        return new File("/storage/emulated/0/", s).getAbsolutePath();
    }

    public static String w() {
        return new File("/storage/emulated/0/", x).getAbsolutePath();
    }

    public static String c(String str) {
        return "resource" + File.separator + str + File.separator + "res.zip";
    }

    public static String d(String str) {
        return new File("/storage/emulated/0/", d + File.separator + str).getAbsolutePath();
    }

    public static String e(String str) {
        return new File("/storage/emulated/0/", e + File.separator + str).getAbsolutePath();
    }

    public static String x() {
        return new File("/storage/emulated/0/", F).getAbsolutePath();
    }

    public static void a(Context context, String str) {
        kv kvVar = new kv(context, "P17_" + str);
        kv kvVar2 = new kv(context, "P18_" + str);
        kv kvVar3 = new kv(context, "P13_" + str);
        kv kvVar4 = new kv(context, "P14_" + str);
        kvVar.c();
        kvVar2.c();
        kvVar3.c();
        kvVar4.c();
        kv kvVar5 = new kv(context, "D03_" + str);
        kv kvVar6 = new kv(context, "D04_" + str);
        kv kvVar7 = new kv(context, "D01_" + str);
        kv kvVar8 = new kv(context, "D02_" + str);
        kvVar5.c();
        kvVar6.c();
        kvVar7.c();
        kvVar8.c();
    }
}