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
 * Lossless editor for one values XML file, for every simple resource type
 * ({@code color}, {@code dimen}, {@code integer}, {@code bool}, {@code string}) and for the
 * container types ({@code style}, {@code string-array}, {@code integer-array}, {@code array},
 * {@code plurals}).
 *
 * The file text is kept as-is: only the exact character range of the edited element is replaced,
 * so comments, other resource types, blank lines and the user's own indentation stay untouched.
 *
 * Pure Java (no Android classes), Java 7 compatible.
 */
final class ResXmlDoc {

    static final int OK = 0;
    static final int ERR_EMPTY = 1;
    static final int ERR_COLOR = 2;
    static final int ERR_DIMEN = 3;
    static final int ERR_INTEGER = 4;
    static final int ERR_BOOL = 5;
    static final int ERR_AMP = 6;
    static final int ERR_MARKUP = 7;

    private static final Pattern ATTR = Pattern.compile(
            "([A-Za-z_][A-Za-z0-9_.:\\-]*)\\s*=\\s*(?:\"([^\"]*)\"|'([^']*)')");
    private static final Pattern NAME = Pattern.compile("[A-Za-z_][A-Za-z0-9_.]*");
    private static final Pattern ENTITY = Pattern.compile(
            "&(#[0-9]+|#[xX][0-9a-fA-F]+|amp|lt|gt|quot|apos);");
    private static final Pattern COLOR_HEX = Pattern.compile(
            "#(?:[0-9a-fA-F]{3}|[0-9a-fA-F]{4}|[0-9a-fA-F]{6}|[0-9a-fA-F]{8})");
    private static final Pattern DIMEN = Pattern.compile(
            "-?[0-9]+(?:\\.[0-9]+)?(?:dp|dip|sp|px|pt|in|mm)");
    private static final Pattern INT = Pattern.compile("-?[0-9]+");
    private static final Pattern REF = Pattern.compile("[@?][A-Za-z0-9_.:+/\\-]+");

    // ------------------------------------------------------------------ model

    /** One {@code <item>} child of a style / array / plurals entry. */
    static final class Item {
        /** Attribute name for styles, quantity for plurals, empty for arrays. */
        String key = "";
        String value = "";
        /** Extra attributes in file order, key included. */
        final List<String[]> attrs = new ArrayList<String[]>();

        Item() { }

        Item(String key, String value) {
            this.key = key == null ? "" : key;
            this.value = value == null ? "" : value;
        }
    }

    static final class Entry {
        ResXmlDoc doc;
        /** Real resource type, e.g. {@code color} or {@code string-array}. */
        String tag;
        String name;
        String parent;
        boolean translatable = true;
        /** Every attribute in file order, name included. */
        final List<String[]> attrs = new ArrayList<String[]>();
        /** Exactly what sits between the tags in the file. */
        String inner = "";
        /** Parsed children, only for container types. */
        final List<Item> items = new ArrayList<Item>();
        int start;
        int end;

        String decoded() {
            return decode(inner);
        }

        String attr(String key) {
            for (String[] a : attrs) if (a[0].equals(key)) return a[1];
            return null;
        }

        boolean isContainer() {
            return isContainerTag(tag);
        }

        int itemCount() {
            return items.size();
        }

        String tagText() {
            return doc.text.substring(start, end);
        }

        /** Copy of this entry as an editable draft. */
        Draft draft() {
            Draft d = new Draft();
            d.tag = tag;
            d.name = name;
            d.parent = parent;
            d.translatable = translatable;
            d.value = inner;
            for (String[] a : attrs) {
                if ("name".equals(a[0]) || "parent".equals(a[0]) || "translatable".equals(a[0])) continue;
                d.extras.add(new String[]{a[0], a[1]});
            }
            for (Item it : items) {
                Item c = new Item(it.key, it.value);
                for (String[] a : it.attrs) {
                    if ("name".equals(a[0]) || "quantity".equals(a[0])) continue;
                    c.attrs.add(new String[]{a[0], a[1]});
                }
                d.items.add(c);
            }
            return d;
        }
    }

    /** Everything needed to build (or rebuild) one resource element. */
    static final class Draft {
        String tag;
        String name = "";
        String parent;
        boolean translatable = true;
        String value = "";
        final List<String[]> extras = new ArrayList<String[]>();
        final List<Item> items = new ArrayList<Item>();
    }

    static final class Change {
        final Entry entry;
        final Draft draft;

        Change(Entry entry, Draft draft) {
            this.entry = entry;
            this.draft = draft;
        }
    }

    // ------------------------------------------------------------------ state

    File file;
    String text;
    final List<Entry> entries = new ArrayList<Entry>();

    private ResXmlDoc(File file, String text) {
        this.file = file;
        this.text = text;
        reparse();
    }

    static ResXmlDoc load(File f) throws IOException {
        InputStream in = new FileInputStream(f);
        try {
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) bo.write(buf, 0, n);
            String s = new String(bo.toByteArray(), "UTF-8");
            if (s.length() > 0 && s.charAt(0) == '\uFEFF') s = s.substring(1);
            return new ResXmlDoc(f, s);
        } finally {
            try { in.close(); } catch (IOException ignored) { }
        }
    }

    static ResXmlDoc blank(File f) {
        return new ResXmlDoc(f, blankText());
    }

    static ResXmlDoc fromText(File f, String text) {
        return new ResXmlDoc(f, text == null ? "" : text);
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

    static boolean isContainerTag(String tag) {
        return "style".equals(tag) || "string-array".equals(tag) || "integer-array".equals(tag)
                || "array".equals(tag) || "plurals".equals(tag) || "attr".equals(tag);
    }

    // ------------------------------------------------------------------ parsing

    void reparse() {
        entries.clear();
        int n = text.length();
        int pos = 0;
        while (pos < n) {
            int lt = text.indexOf('<', pos);
            if (lt < 0) break;
            if (text.startsWith("<!--", lt)) {
                int e = text.indexOf("-->", lt + 4);
                pos = e < 0 ? n : e + 3;
                continue;
            }
            if (text.startsWith("<![CDATA[", lt)) {
                int e = text.indexOf("]]>", lt + 9);
                pos = e < 0 ? n : e + 3;
                continue;
            }
            if (text.startsWith("</", lt) || text.startsWith("<!", lt) || text.startsWith("<?", lt)) {
                int e = text.indexOf('>', lt);
                pos = e < 0 ? n : e + 1;
                continue;
            }
            int j = lt + 1;
            while (j < n && isNameChar(text.charAt(j))) j++;
            if (j == lt + 1) { pos = lt + 1; continue; }
            String tag = text.substring(lt + 1, j);

            int k = j;
            char q = 0;
            boolean found = false;
            while (k < n) {
                char c = text.charAt(k);
                if (q != 0) {
                    if (c == q) q = 0;
                } else if (c == '"' || c == '\'') {
                    q = c;
                } else if (c == '>') {
                    found = true;
                    break;
                }
                k++;
            }
            if (!found) break;
            boolean selfClose = text.charAt(k - 1) == '/';
            // The root element only wraps the resources: step inside it instead of skipping it.
            if ("resources".equals(tag) && !selfClose) {
                pos = k + 1;
                continue;
            }
            String attrText = text.substring(j, selfClose ? k - 1 : k);

            int end;
            int innerStart;
            int innerEnd;
            if (selfClose) {
                end = k + 1;
                innerStart = innerEnd = k;
            } else {
                int close = findClose(text, k + 1, tag);
                if (close < 0) { pos = k + 1; continue; }
                int closeEnd = text.indexOf('>', close);
                if (closeEnd < 0) break;
                end = closeEnd + 1;
                innerStart = k + 1;
                innerEnd = close;
            }

            Entry e = new Entry();
            e.doc = this;
            e.tag = tag;
            e.start = lt;
            e.end = end;
            e.inner = text.substring(innerStart, innerEnd);
            Matcher m = ATTR.matcher(attrText);
            while (m.find()) {
                String v = m.group(2) != null ? m.group(2) : m.group(3);
                e.attrs.add(new String[]{m.group(1), v});
                if ("name".equals(m.group(1))) e.name = v;
                if ("parent".equals(m.group(1))) e.parent = v;
                if ("translatable".equals(m.group(1))) e.translatable = !"false".equals(v);
            }
            if ("item".equals(tag)) {
                String type = e.attr("type");
                if (type == null) { pos = end; continue; }
                e.tag = type;
            }
            if (e.name == null) { pos = end; continue; }
            if (isContainerTag(e.tag)) parseItems(e);
            entries.add(e);
            pos = end;
        }
    }

    private void parseItems(Entry e) {
        String s = e.inner;
        int n = s.length();
        int pos = 0;
        while (pos < n) {
            int i = s.indexOf("<item", pos);
            if (i < 0) break;
            int after = i + 5;
            if (after >= n) break;
            char nextCh = s.charAt(after);
            // "<item>" (arrays) has no attributes, so '>' and '/' must be accepted too
            if (!Character.isWhitespace(nextCh) && nextCh != '>' && nextCh != '/') { pos = after; continue; }
            int j = after;
            char q = 0;
            boolean found = false;
            while (j < n) {
                char c = s.charAt(j);
                if (q != 0) {
                    if (c == q) q = 0;
                } else if (c == '"' || c == '\'') {
                    q = c;
                } else if (c == '>') {
                    found = true;
                    break;
                }
                j++;
            }
            if (!found) break;
            boolean selfClose = s.charAt(j - 1) == '/';
            Item it = new Item();
            Matcher m = ATTR.matcher(s.substring(after, selfClose ? j - 1 : j));
            while (m.find()) {
                String v = m.group(2) != null ? m.group(2) : m.group(3);
                it.attrs.add(new String[]{m.group(1), v});
                if ("name".equals(m.group(1))) it.key = v;
                if ("quantity".equals(m.group(1))) it.key = v;
            }
            if (selfClose) {
                pos = j + 1;
            } else {
                int close = s.indexOf("</item>", j + 1);
                if (close < 0) break;
                it.value = s.substring(j + 1, close);
                pos = close + 7;
            }
            e.items.add(it);
        }
    }

    private static boolean isNameChar(char c) {
        return Character.isLetterOrDigit(c) || c == '_' || c == '-' || c == '.' || c == ':';
    }

    private static int findClose(String s, int from, String tag) {
        String needle = "</" + tag;
        int p = from;
        while (true) {
            int i = s.indexOf(needle, p);
            if (i < 0) return -1;
            int after = i + needle.length();
            if (after < s.length()) {
                char c = s.charAt(after);
                if (c == '>' || Character.isWhitespace(c)) return i;
            }
            p = after;
        }
    }

    // ------------------------------------------------------------------ editing

    /** Replace one element with its rebuilt text. */
    void apply(Entry e, Draft d) {
        String indent = indentOf(e.start);
        String xml = build(indent, d);
        StringBuilder sb = new StringBuilder(text);
        sb.replace(e.start, e.end, xml);
        text = sb.toString();
        reparse();
    }

    /** Replace several elements in one pass (offsets are applied back to front). */
    void applyAll(List<Change> changes) {
        if (changes.isEmpty()) return;
        List<Change> list = new ArrayList<Change>(changes);
        Collections.sort(list, new Comparator<Change>() {
            @Override public int compare(Change a, Change b) {
                return b.entry.start - a.entry.start;
            }
        });
        StringBuilder sb = new StringBuilder(text);
        for (Change c : list) {
            sb.replace(c.entry.start, c.entry.end, build(indentOf(c.entry.start), c.draft));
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

    void append(Draft d) {
        if (!isResources()) text = blankText();
        String indent = detectIndent();
        String xml = build(indent, d);
        int close = text.lastIndexOf("</resources>");
        if (close < 0) {
            text = text + "\n" + xml + "\n</resources>\n";
        } else {
            int ls = text.lastIndexOf('\n', close - 1) + 1;
            if (text.substring(ls, close).trim().length() == 0) {
                text = text.substring(0, ls) + xml + "\n" + text.substring(ls);
            } else {
                text = text.substring(0, close) + "\n" + xml + "\n" + text.substring(close);
            }
        }
        reparse();
    }

    private String indentOf(int index) {
        int ls = text.lastIndexOf('\n', index - 1) + 1;
        String lead = text.substring(ls, index);
        return lead.trim().length() == 0 ? lead : "    ";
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

    /** Builds the XML text of one element, with children indented one level deeper. */
    static String build(String indent, Draft d) {
        StringBuilder sb = new StringBuilder();
        sb.append(indent).append('<').append(d.tag);
        sb.append(" name=\"").append(esc(d.name)).append('"');
        if (d.parent != null && d.parent.trim().length() > 0) {
            sb.append(" parent=\"").append(esc(d.parent.trim())).append('"');
        }
        if (!d.translatable) sb.append(" translatable=\"false\"");
        for (String[] a : d.extras) {
            if ("name".equals(a[0]) || "parent".equals(a[0]) || "translatable".equals(a[0])) continue;
            sb.append(' ').append(a[0]).append("=\"").append(esc(a[1])).append('"');
        }
        if (d.items.isEmpty()) {
            sb.append('>').append(d.value == null ? "" : d.value).append("</").append(d.tag).append('>');
        } else {
            sb.append(">\n");
            for (Item it : d.items) {
                sb.append(indent).append("    <item");
                if (it.key != null && it.key.length() > 0) {
                    String attr = "plurals".equals(d.tag) ? "quantity" : "name";
                    if (!"string-array".equals(d.tag) && !"integer-array".equals(d.tag) && !"array".equals(d.tag)) {
                        sb.append(' ').append(attr).append("=\"").append(esc(it.key)).append('"');
                    }
                }
                for (String[] a : it.attrs) {
                    if ("name".equals(a[0]) || "quantity".equals(a[0])) continue;
                    sb.append(' ').append(a[0]).append("=\"").append(esc(a[1])).append('"');
                }
                sb.append('>').append(it.value == null ? "" : it.value).append("</item>\n");
            }
            sb.append(indent).append("</").append(d.tag).append('>');
        }
        return sb.toString();
    }

    private static String esc(String v) {
        if (v == null) return "";
        return v.replace("&", "&amp;").replace("\"", "&quot;").replace("<", "&lt;");
    }

    // ------------------------------------------------------------------ validation

    static boolean isValidName(String name) {
        return name != null && NAME.matcher(name).matches();
    }

    /**
     * Checks one value the way aapt would, for the given resource type.
     * Container types are only checked for unescaped ampersands and stray markup.
     */
    static int validate(String tag, String value) {
        String v = value == null ? "" : value.trim();
        if (v.length() == 0) return ERR_EMPTY;
        int markup = checkMarkup(value);
        if (markup != OK) return markup;
        if ("color".equals(tag)) {
            if (COLOR_HEX.matcher(v).matches()) return OK;
            if (REF.matcher(v).matches()) return OK;
            return ERR_COLOR;
        }
        if ("dimen".equals(tag)) {
            if (DIMEN.matcher(v).matches()) return OK;
            if ("0".equals(v)) return OK;
            if (REF.matcher(v).matches()) return OK;
            return ERR_DIMEN;
        }
        if ("integer".equals(tag) || "fraction".equals(tag)) {
            if (INT.matcher(v).matches()) return OK;
            if (REF.matcher(v).matches()) return OK;
            return ERR_INTEGER;
        }
        if ("bool".equals(tag)) {
            if ("true".equals(v) || "false".equals(v)) return OK;
            if (REF.matcher(v).matches()) return OK;
            return ERR_BOOL;
        }
        return OK;
    }

    private static int checkMarkup(String raw) {
        int n = raw.length();
        int depth = 0;
        for (int i = 0; i < n; i++) {
            char ch = raw.charAt(i);
            if (raw.startsWith("<![CDATA[", i)) {
                int e = raw.indexOf("]]>", i + 9);
                if (e < 0) return ERR_MARKUP;
                i = e + 2;
                continue;
            }
            if (ch == '<') {
                int e = raw.indexOf('>', i);
                if (e < 0) return ERR_MARKUP;
                boolean closing = i + 1 < n && raw.charAt(i + 1) == '/';
                boolean self = raw.charAt(e - 1) == '/';
                if (closing) depth--;
                else if (!self) depth++;
                i = e;
                continue;
            }
            if (ch == '&') {
                Matcher m = ENTITY.matcher(raw);
                m.region(i, n);
                if (!m.lookingAt()) return ERR_AMP;
                i = m.end() - 1;
            }
        }
        return depth == 0 ? OK : ERR_MARKUP;
    }

    /** Human readable form of a raw value. */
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
                if (nx == 'n') out.append('\n');
                else if (nx == 't') out.append('\t');
                else out.append(nx);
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

    /** Parses a colour value to ARGB, or returns 0 when it is not a literal colour. */
    static int parseColor(String value) {
        String v = value == null ? "" : value.trim();
        if (v.length() < 4 || v.charAt(0) != '#') return 0;
        String hex = v.substring(1);
        try {
            if (hex.length() == 3) {
                int r = Integer.parseInt(hex.substring(0, 1), 16);
                int g = Integer.parseInt(hex.substring(1, 2), 16);
                int b = Integer.parseInt(hex.substring(2, 3), 16);
                return 0xFF000000 | (r * 17) << 16 | (g * 17) << 8 | (b * 17);
            }
            if (hex.length() == 4) {
                int a = Integer.parseInt(hex.substring(0, 1), 16);
                int r = Integer.parseInt(hex.substring(1, 2), 16);
                int g = Integer.parseInt(hex.substring(2, 3), 16);
                int b = Integer.parseInt(hex.substring(3, 4), 16);
                return (a * 17) << 24 | (r * 17) << 16 | (g * 17) << 8 | (b * 17);
            }
            if (hex.length() == 6) {
                return (int) (0xFF000000L | Long.parseLong(hex, 16));
            }
            if (hex.length() == 8) {
                return (int) Long.parseLong(hex, 16);
            }
        } catch (NumberFormatException ignored) {
            return 0;
        }
        return 0;
    }
}
