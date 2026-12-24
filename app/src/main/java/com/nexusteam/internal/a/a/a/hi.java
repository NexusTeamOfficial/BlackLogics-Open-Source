package com.nexusteam.internal;

import java.util.ArrayList;
import java.util.Iterator;

public class hi {

    private String f262a;
    private int b;
    private String c;
    private boolean d;
    private ArrayList<a> e;
    private ArrayList<hi> f;

    public hi(String str) {
        this(str, false);
    }

    public hi(String str, boolean z) {
        this.d = z;
        this.f262a = str;
        this.b = 0;
        this.e = new ArrayList<>();
        this.f = new ArrayList<>();
    }

    public void a(int i, String str, String str2, String str3) {
        // Duplicate attribute kabhi na bane: same namespace + name pehle se hai to value
        // replace kar do (aapt "duplicate attribute" error isi se aata tha).
        int idx = indexOfAttr(str, str2);
        if (idx >= 0) {
            this.e.set(idx, new a(str, str2, str3));
            return;
        }
        if (i < 0 || i > this.e.size()) {
            i = this.e.size();
        }
        this.e.add(i, new a(str, str2, str3));
    }

    public void a(String str, String str2, String str3) {
        int idx = indexOfAttr(str, str2);
        if (idx >= 0) {
            android.util.Log.d("BL_ATTR", "duplicate attr replaced: "
                    + (str == null || str.length() == 0 ? "" : str + ":") + str2
                    + " = " + str3 + "  (tag " + this.f262a + ")");
            this.e.set(idx, new a(str, str2, str3));
            return;
        }
        this.e.add(new a(str, str2, str3));
    }

    /** true when an attribute with the same namespace + name already exists. */
    public boolean has(String ns, String name) {
        return indexOfAttr(ns, name) >= 0;
    }

    /** Adds the attribute, or replaces the value if it already exists (avoids duplicate attributes). */
    public void set(String ns, String name, String value) {
        int idx = indexOfAttr(ns, name);
        if (idx >= 0) {
            this.e.set(idx, new a(ns, name, value));
        } else {
            this.e.add(new a(ns, name, value));
        }
    }

    private int indexOfAttr(String ns, String name) {
        String n1 = ns == null ? "" : ns;
        String nm = name == null ? "" : name;
        for (int i = 0; i < this.e.size(); i++) {
            a at = this.e.get(i);
            String n2 = at.b == null ? "" : at.b;
            String n3 = at.c == null ? "" : at.c;
            if (n1.equals(n2) && nm.equals(n3)) return i;
        }
        return -1;
    }

    public void a(hi hiVar) {
        hiVar.a(this.b + 1);
        this.f.add(hiVar);
    }

    public void a(int i) {
        this.b = i;
        if (this.f != null) {
            Iterator<hi> it = this.f.iterator();
            while (it.hasNext()) {
                it.next().a(i + 1);
            }
        }
    }

    private String b() {
        return b(0);
    }

    private String b(int i) {
        String str = "";
        for (int i2 = 0; i2 < this.b + i; i2++) {
            str = str + "\t";
        }
        return str;
    }

    public void a(String str) {
        this.c = str;
    }

    public String a() {
        StringBuilder sb = new StringBuilder();
        sb.append(b());
        sb.append("<");
        sb.append(this.f262a);
        Iterator<a> it = this.e.iterator();
        java.util.HashSet<String> _seenAttr = new java.util.HashSet<String>();
        while (it.hasNext()) {
            a next = it.next();
            // Safety net: agar list me duplicate ghus hi gaya ho to yahan drop ho jayega.
            String _attrKey = (next.b == null ? "" : next.b) + ":" + (next.c == null ? "" : next.c);
            if (!_seenAttr.add(_attrKey)) {
                continue;
            }
            if (this.e.size() <= 1 || this.d) {
                sb.append("\t");
            } else {
                sb.append("\r\n");
                sb.append(b(1));
            }
            sb.append(next.a());
        }
        if (this.f.size() > 0) {
            sb.append(">");
            sb.append("\r\n");
            Iterator<hi> it2 = this.f.iterator();
            while (it2.hasNext()) {
                sb.append(it2.next().a());
            }
            sb.append(b());
            sb.append("</");
            sb.append(this.f262a);
            sb.append(">");
            sb.append("\r\n");
        } else if (this.c == null || this.c.length() <= 0) {
            sb.append("/>");
            sb.append("\r\n");
        } else {
            sb.append(">");
            sb.append(this.c);
            sb.append("</");
            sb.append(this.f262a);
            sb.append(">");
            sb.append("\r\n");
        }
        return sb.toString();
    }

    class a {
        private String b;
        private String c;
        private String d;

        public a(String str, String str2, String str3) {
            this.b = str;
            this.c = str2;
            this.d = str3;
        }

        public String a() {
            if (this.b == null || this.b.length() <= 0) {
                return this.c + "=" + "\"" + this.d + "\"";
            }
            return this.b + ":" + this.c + "=" + "\"" + this.d + "\"";
        }
    }
}
