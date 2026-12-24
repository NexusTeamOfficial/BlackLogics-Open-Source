package com.nexusteam.blacklogics.design;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Lossless editor for the {@code <string>} elements of one values XML file.
 *
 * The file text is kept as-is. Only the exact character range of a {@code <string>} tag is
 * replaced / removed / appended, so comments, string-arrays, plurals, colours, blank lines and
 * the user's own indentation are never touched.
 *
 * Pure Java (no Android classes), Java 7 compatible.
 */
final class StringsXmlDoc {

    static final int OK = 0;
    static final int ERR_APOSTROPHE = 1;
    static final int ERR_AMPERSAND = 2;
    static final int ERR_MARKUP = 3;

    private static final Pattern ATTR = Pattern.compile(
            "([A-Za-z_][A-Za-z0-9_.:\\-]*)\\s*=\\s*(?:\"([^\"]*)\"|'([^']*)')");
    private static final Pattern ENTITY = Pattern.compile(
            "&(#[0-9]+|#[xX][0-9a-fA-F]+|amp|lt|gt|quot|apos);");
    private static final Pattern FMT = Pattern.compile(
            "%(?:(\\d+)\\$)?[-#+ 0,(<]*\\d*(?:\\.\\d+)?([a-zA-Z%])");
    private static final Pattern NAME = Pattern.compile("[A-Za-z_][A-Za-z0-9_.]*");

    // ------------------------------------------------------------------ model

    static final class Entry {
        StringsXmlDoc doc;
        String name;
        /** Exactly what sits between the tags in the file (escapes and markup untouched). */
        String raw;
        boolean translatable = true;
        /** Every attribute in file order, including name. {key, value}. */
        final List<String[]> attrs = new ArrayList<String[]>();
        int start;
        int end;
        private String decoded;

        String decoded() {
            if (decoded == null) decoded = decode(raw);
            return decoded;
        }

        /** The original tag text, e.g. {@code <string name="a">Hi</string>}. */
        String tag() {
            return doc.text.substring(start, end);
        }
    }

    static final class Change {
        final Entry entry;
        final String name;
        final String value;
        final boolean translatable;

        Change(Entry entry, String name, String value, boolean translatable) {
            this.entry = entry;
            this.name = name;
            this.value = value;
            this.translatable = translatable;
        }
    }

    static final class NewItem {
        final String name;
        final String value;
        final boolean translatable;
        /** Extra attributes (formatted, product, tools:ignore ...), not name / translatable. */
        final List<String[]> extras = new ArrayList<String[]>();

        NewItem(String name, String value, boolean translatable) {
            this.name = name;
            this.value = value;
            this.translatable = translatable;
        }

        /** Copy of an existing entry, optionally with a different name / value. */
        static NewItem from(Entry e, String name, String value, boolean translatable) {
            NewItem n = new NewItem(name, value, translatable);
            for (String[] a : e.attrs) {
                if ("name".equals(a[0]) || "translatable".equals(a[0])) continue;
                n.extras.add(new String[]{a[0], a[1]});
            }
            return n;
        }

        static NewItem from(Entry e) {
            return from(e, e.name, e.raw, e.translatable);
        }
    }

    // ------------------------------------------------------------------ state

    File file;
    String text;
    final List<Entry> entries = new ArrayList<Entry>();

    private StringsXmlDoc(File file, String text) {
        this.file = file;
        this.text = text;
        reparse();
    }

    static StringsXmlDoc load(File f) throws IOException {
        InputStream in = new FileInputStream(f);
        try {
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) bo.write(buf, 0, n);
            String s = new String(bo.toByteArray(), "UTF-8");
            if (s.length() > 0 && s.charAt(0) == '\uFEFF') s = s.substring(1);
            return new StringsXmlDoc(f, s);
        } finally {
            try { in.close(); } catch (IOException ignored) { }
        }
    }

    static StringsXmlDoc blank(File f) {
        return new StringsXmlDoc(f, blankText());
    }

    static StringsXmlDoc fromText(File f, String text) {
        return new StringsXmlDoc(f, text == null ? "" : text);
    }

    static String blankText() {
        return "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<resources>\n</resources>\n";
    }

    boolean isResources() {
        return text.contains("<resources");
    }

    void save() throws IOException {
        write(file, text);
    }

    static void write(File f, String content) throws IOException {
        File parent = f.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IOException("Cannot create " + parent);
        }
        OutputStream out = new FileOutputStream(f);
        try {
            out.write(content.getBytes("UTF-8"));
            out.flush();
        } finally {
            try { out.close(); } catch (IOException ignored) { }
        }
    }

    Entry find(String name) {
        for (Entry e : entries) if (e.name.equals(name)) return e;
        return null;
    }

    // ------------------------------------------------------------------ parsing

    void reparse() {
        entries.clear();
        List<int[]> comments = findComments(text);
        int n = text.length();
        int pos = 0;
        while (pos < n) {
            int i = text.indexOf("<string", pos);
            if (i < 0) break;
            int c = commentEnd(comments, i);
            if (c >= 0) { pos = c; continue; }
            int afterName = i + 7;
            if (afterName >= n || !Character.isWhitespace(text.charAt(afterName))) {
                pos = afterName;
                continue;
            }
            int j = afterName;
            char q = 0;
            boolean found = false;
            while (j < n) {
                char ch = text.charAt(j);
                if (q != 0) {
                    if (ch == q) q = 0;
                } else if (ch == '"' || ch == '\'') {
                    q = ch;
                } else if (ch == '>') {
                    found = true;
                    break;
                }
                j++;
            }
            if (!found) break;
            boolean selfClose = text.charAt(j - 1) == '/';
            String attrText = text.substring(afterName, selfClose ? j - 1 : j);
            int end;
            String raw;
            if (selfClose) {
                end = j + 1;
                raw = "";
            } else {
                int close = text.indexOf("</string>", j + 1);
                if (close < 0) break;
                raw = text.substring(j + 1, close);
                end = close + 9;
            }
            Entry e = new Entry();
            e.doc = this;
            e.raw = raw;
            e.start = i;
            e.end = end;
            Matcher m = ATTR.matcher(attrText);
            while (m.find()) {
                String v = m.group(2) != null ? m.group(2) : m.group(3);
                e.attrs.add(new String[]{m.group(1), v});
                if ("name".equals(m.group(1))) e.name = v;
                if ("translatable".equals(m.group(1))) e.translatable = !"false".equals(v);
            }
            if (e.name != null) entries.add(e);
            pos = end;
        }
    }

    private static List<int[]> findComments(String s) {
        List<int[]> out = new ArrayList<int[]>();
        int p = 0;
        while (true) {
            int a = s.indexOf("<!--", p);
            if (a < 0) break;
            int b = s.indexOf("-->", a + 4);
            if (b < 0) {
                out.add(new int[]{a, s.length()});
                break;
            }
            out.add(new int[]{a, b + 3});
            p = b + 3;
        }
        return out;
    }

    private static int commentEnd(List<int[]> comments, int idx) {
        for (int[] c : comments) {
            if (idx >= c[0] && idx < c[1]) return c[1];
        }
        return -1;
    }

    // ------------------------------------------------------------------ editing

    /** Replace entries in place. Offsets stay valid because edits run back to front. */
    void apply(List<Change> changes) {
        if (changes.isEmpty()) return;
        List<Change> list = new ArrayList<Change>(changes);
        Collections.sort(list, new Comparator<Change>() {
            @Override public int compare(Change a, Change b) {
                return b.entry.start - a.entry.start;
            }
        });
        StringBuilder sb = new StringBuilder(text);
        for (Change c : list) {
            Entry e = c.entry;
            List<String[]> attrs = new ArrayList<String[]>();
            boolean hasName = false;
            for (String[] a : e.attrs) {
                if ("translatable".equals(a[0])) continue;
                if ("name".equals(a[0])) {
                    attrs.add(new String[]{"name", c.name});
                    hasName = true;
                    if (!c.translatable) attrs.add(new String[]{"translatable", "false"});
                } else {
                    attrs.add(new String[]{a[0], a[1]});
                }
            }
            if (!hasName) {
                attrs.add(0, new String[]{"name", c.name});
                if (!c.translatable) attrs.add(1, new String[]{"translatable", "false"});
            }
            sb.replace(e.start, e.end, buildTag(attrs, c.value));
        }
        text = sb.toString();
        reparse();
    }

    void remove(Collection<Entry> toRemove) {
        if (toRemove.isEmpty()) return;
        List<Entry> list = new ArrayList<Entry>(toRemove);
        Collections.sort(list, new Comparator<Entry>() {
            @Override public int compare(Entry a, Entry b) {
                return b.start - a.start;
            }
        });
        StringBuilder sb = new StringBuilder(text);
        for (Entry e : list) {
            int s = e.start;
            int t = e.end;
            int ls = s;
            while (ls > 0 && (sb.charAt(ls - 1) == ' ' || sb.charAt(ls - 1) == '\t')) ls--;
            boolean atLineStart = ls == 0 || sb.charAt(ls - 1) == '\n';
            int te = t;
            while (te < sb.length() && (sb.charAt(te) == ' ' || sb.charAt(te) == '\t')) te++;
            int eol = te;
            if (eol < sb.length() && sb.charAt(eol) == '\r') eol++;
            boolean atLineEnd = eol >= sb.length() || sb.charAt(eol) == '\n';
            if (atLineStart && atLineEnd) {
                if (eol < sb.length()) eol++;
                sb.delete(ls, eol);
            } else {
                sb.delete(s, t);
            }
        }
        text = sb.toString();
        reparse();
    }

    void append(List<NewItem> items) {
        if (items.isEmpty()) return;
        if (!isResources()) text = blankText();
        String indent = detectIndent();
        StringBuilder add = new StringBuilder();
        for (NewItem it : items) {
            List<String[]> attrs = new ArrayList<String[]>();
            attrs.add(new String[]{"name", it.name});
            if (!it.translatable) attrs.add(new String[]{"translatable", "false"});
            attrs.addAll(it.extras);
            add.append(indent).append(buildTag(attrs, it.value)).append('\n');
        }
        int close = text.lastIndexOf("</resources>");
        if (close < 0) {
            text = text + "\n" + add + "</resources>\n";
        } else {
            int ls = text.lastIndexOf('\n', close - 1) + 1;
            if (text.substring(ls, close).trim().length() == 0) {
                text = text.substring(0, ls) + add + text.substring(ls);
            } else {
                text = text.substring(0, close) + "\n" + add + text.substring(close);
            }
        }
        reparse();
    }

    private String detectIndent() {
        if (!entries.isEmpty()) {
            Entry e = entries.get(0);
            int ls = text.lastIndexOf('\n', e.start - 1) + 1;
            String lead = text.substring(ls, e.start);
            if (lead.length() > 0 && lead.trim().length() == 0) return lead;
        }
        return "    ";
    }

    private static String buildTag(List<String[]> attrs, String value) {
        StringBuilder sb = new StringBuilder("<string");
        for (String[] a : attrs) {
            sb.append(' ').append(a[0]).append("=\"").append(a[1].replace("\"", "&quot;")).append('"');
        }
        sb.append('>').append(value == null ? "" : value).append("</string>");
        return sb.toString();
    }

    // ------------------------------------------------------------------ helpers

    static boolean isValidName(String name) {
        return name != null && NAME.matcher(name).matches();
    }

    private static boolean isEscaped(CharSequence s, int idx) {
        int n = 0;
        int i = idx - 1;
        while (i >= 0 && s.charAt(i) == '\\') {
            n++;
            i--;
        }
        return (n & 1) == 1;
    }

    private static boolean isQuoted(String raw) {
        String t = raw.trim();
        return t.length() >= 2 && t.charAt(0) == '"' && t.charAt(t.length() - 1) == '"'
                && !isEscaped(t, t.length() - 1);
    }

    /** Returns OK or the first aapt-breaking problem found in a raw value. */
    static int validate(String raw) {
        if (raw == null) return OK;
        boolean quoted = isQuoted(raw);
        int n = raw.length();
        List<String> stack = new ArrayList<String>();
        for (int i = 0; i < n; i++) {
            char ch = raw.charAt(i);
            if (raw.startsWith("<![CDATA[", i)) {
                int e = raw.indexOf("]]>", i + 9);
                if (e < 0) return ERR_MARKUP;
                i = e + 2;
                continue;
            }
            if (raw.startsWith("<!--", i)) {
                int e = raw.indexOf("-->", i + 4);
                if (e < 0) return ERR_MARKUP;
                i = e + 2;
                continue;
            }
            if (ch == '<') {
                int j = i + 1;
                boolean closing = false;
                if (j < n && raw.charAt(j) == '/') {
                    closing = true;
                    j++;
                }
                int ns = j;
                while (j < n && (Character.isLetterOrDigit(raw.charAt(j)) || raw.charAt(j) == '_'
                        || raw.charAt(j) == ':' || raw.charAt(j) == '-' || raw.charAt(j) == '.')) j++;
                if (j == ns) return ERR_MARKUP;
                String tag = raw.substring(ns, j);
                char q = 0;
                boolean found = false;
                boolean self = false;
                for (; j < n; j++) {
                    char c = raw.charAt(j);
                    if (q != 0) {
                        if (c == q) q = 0;
                    } else if (c == '"' || c == '\'') {
                        q = c;
                    } else if (c == '>') {
                        found = true;
                        self = raw.charAt(j - 1) == '/';
                        break;
                    }
                }
                if (!found) return ERR_MARKUP;
                if (closing) {
                    if (stack.isEmpty() || !stack.remove(stack.size() - 1).equals(tag)) return ERR_MARKUP;
                } else if (!self) {
                    stack.add(tag);
                }
                i = j;
                continue;
            }
            if (ch == '&') {
                Matcher m = ENTITY.matcher(raw);
                m.region(i, n);
                if (!m.lookingAt()) return ERR_AMPERSAND;
                i = m.end() - 1;
                continue;
            }
            if (ch == '\'' && !quoted && !isEscaped(raw, i)) return ERR_APOSTROPHE;
        }
        return stack.isEmpty() ? OK : ERR_MARKUP;
    }

    /** Escapes apostrophes / quotes / bare ampersands / lone '<' / real newlines; keeps real tags. */
    static String autoFix(String raw) {
        if (raw == null) return "";
        boolean quoted = isQuoted(raw);
        StringBuilder out = new StringBuilder();
        int n = raw.length();
        for (int i = 0; i < n; i++) {
            char ch = raw.charAt(i);
            if (raw.startsWith("<![CDATA[", i)) {
                int e = raw.indexOf("]]>", i + 9);
                int stop = e < 0 ? n : e + 3;
                out.append(raw, i, stop);
                i = stop - 1;
                continue;
            }
            if (ch == '<') {
                if (i + 1 < n && (Character.isLetter(raw.charAt(i + 1))
                        || raw.charAt(i + 1) == '/' || raw.charAt(i + 1) == '!')) {
                    int j = i;
                    char q = 0;
                    for (; j < n; j++) {
                        char c = raw.charAt(j);
                        if (q != 0) {
                            if (c == q) q = 0;
                        } else if (c == '"' || c == '\'') {
                            q = c;
                        } else if (c == '>') {
                            break;
                        }
                    }
                    if (j < n) {
                        out.append(raw, i, j + 1);
                        i = j;
                        continue;
                    }
                }
                out.append("&lt;");
                continue;
            }
            if (ch == '&') {
                Matcher m = ENTITY.matcher(raw);
                m.region(i, n);
                if (m.lookingAt()) {
                    out.append(raw, i, m.end());
                    i = m.end() - 1;
                } else {
                    out.append("&amp;");
                }
                continue;
            }
            if (ch == '\r') continue;
            if (ch == '\n') {
                out.append("\\n");
                continue;
            }
            if (!quoted && (ch == '\'' || ch == '"') && !isEscaped(out, out.length())) {
                out.append('\\').append(ch);
                continue;
            }
            out.append(ch);
        }
        return out.toString();
    }

    /** Human readable form of a raw value (what the user will actually see in the app). */
    static String decode(String raw) {
        if (raw == null) return "";
        String s = raw.trim();
        if (s.length() >= 2 && s.charAt(0) == '"' && s.charAt(s.length() - 1) == '"') {
            s = s.substring(1, s.length() - 1);
        }
        StringBuilder out = new StringBuilder();
        int n = s.length();
        boolean lastSpace = false;
        for (int i = 0; i < n; i++) {
            char ch = s.charAt(i);
            if (s.startsWith("<![CDATA[", i)) {
                int e = s.indexOf("]]>", i + 9);
                if (e < 0) e = n;
                out.append(s, i + 9, e);
                i = Math.min(n, e + 3) - 1;
                lastSpace = false;
                continue;
            }
            if (ch == '\\' && i + 1 < n) {
                char nx = s.charAt(i + 1);
                if (nx == 'n') {
                    out.append('\n');
                } else if (nx == 't') {
                    out.append('\t');
                } else if (nx == 'u' && i + 6 <= n) {
                    try {
                        out.append((char) Integer.parseInt(s.substring(i + 2, i + 6), 16));
                        i += 4;
                    } catch (NumberFormatException ex) {
                        out.append('u');
                    }
                } else {
                    out.append(nx);
                }
                i++;
                lastSpace = false;
                continue;
            }
            if (ch == '&') {
                int semi = s.indexOf(';', i);
                if (semi > i && semi - i <= 10) {
                    String rep = entity(s.substring(i + 1, semi));
                    if (rep != null) {
                        out.append(rep);
                        i = semi;
                        lastSpace = false;
                        continue;
                    }
                }
            }
            if (Character.isWhitespace(ch)) {
                if (!lastSpace) out.append(' ');
                lastSpace = true;
                continue;
            }
            out.append(ch);
            lastSpace = false;
        }
        return out.toString();
    }

    private static String entity(String e) {
        if ("amp".equals(e)) return "&";
        if ("lt".equals(e)) return "<";
        if ("gt".equals(e)) return ">";
        if ("quot".equals(e)) return "\"";
        if ("apos".equals(e)) return "'";
        if (e.length() > 1 && e.charAt(0) == '#') {
            try {
                int cp = (e.charAt(1) == 'x' || e.charAt(1) == 'X')
                        ? Integer.parseInt(e.substring(2), 16)
                        : Integer.parseInt(e.substring(1));
                return new String(Character.toChars(cp));
            } catch (RuntimeException ex) {
                return null;
            }
        }
        return null;
    }

    /** Sorted list of format conversions, e.g. "ds" for "%1$d of %2$s". Used to compare languages. */
    static String argSignature(String raw) {
        Matcher m = FMT.matcher(raw == null ? "" : raw);
        List<String> parts = new ArrayList<String>();
        while (m.find()) {
            char c = m.group(2).charAt(0);
            if (c == '%' || c == 'n') continue;
            parts.add(String.valueOf(Character.toLowerCase(c)));
        }
        Collections.sort(parts);
        StringBuilder sb = new StringBuilder();
        for (String p : parts) sb.append(p);
        return sb.toString();
    }

    static int argCount(String raw) {
        return argSignature(raw).length();
    }
}
