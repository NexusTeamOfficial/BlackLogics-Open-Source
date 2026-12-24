package com.nexusteam.blacklogics.design;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pure-Java helpers behind the resource managers: colour maths, contrast, dimension conversion,
 * plural rules, style inheritance, reference renaming and bulk-text parsing.
 *
 * No Android classes, Java 7 compatible, covered by unit tests.
 */
final class ResTools {

    private ResTools() { }

    // ================================================================== colours

    /** Parses {@code #RGB}, {@code #ARGB}, {@code #RRGGBB}, {@code #AARRGGBB}; null if not a literal. */
    static Integer parseColor(String value) {
        String v = value == null ? "" : value.trim();
        if (v.length() < 4 || v.charAt(0) != '#') return null;
        String hex = v.substring(1);
        try {
            if (hex.length() == 3) {
                int r = Integer.parseInt(hex.substring(0, 1), 16);
                int g = Integer.parseInt(hex.substring(1, 2), 16);
                int b = Integer.parseInt(hex.substring(2, 3), 16);
                return Integer.valueOf(0xFF000000 | (r * 17) << 16 | (g * 17) << 8 | (b * 17));
            }
            if (hex.length() == 4) {
                int a = Integer.parseInt(hex.substring(0, 1), 16);
                int r = Integer.parseInt(hex.substring(1, 2), 16);
                int g = Integer.parseInt(hex.substring(2, 3), 16);
                int b = Integer.parseInt(hex.substring(3, 4), 16);
                return Integer.valueOf((a * 17) << 24 | (r * 17) << 16 | (g * 17) << 8 | (b * 17));
            }
            if (hex.length() == 6) return Integer.valueOf((int) (0xFF000000L | Long.parseLong(hex, 16)));
            if (hex.length() == 8) return Integer.valueOf((int) Long.parseLong(hex, 16));
        } catch (NumberFormatException ignored) {
            return null;
        }
        return null;
    }

    /** {@code #RRGGBB} when opaque (unless {@code forceAlpha}), otherwise {@code #AARRGGBB}. */
    static String toHex(int argb, boolean forceAlpha) {
        int a = (argb >>> 24) & 0xFF;
        if (a == 0xFF && !forceAlpha) return String.format(Locale.US, "#%06X", argb & 0xFFFFFF);
        return String.format(Locale.US, "#%08X", argb);
    }

    /** @return {hue 0..360, saturation 0..1, value 0..1} */
    static float[] toHsv(int argb) {
        float r = ((argb >> 16) & 0xFF) / 255f;
        float g = ((argb >> 8) & 0xFF) / 255f;
        float b = (argb & 0xFF) / 255f;
        float max = Math.max(r, Math.max(g, b));
        float min = Math.min(r, Math.min(g, b));
        float d = max - min;
        float h;
        if (d == 0f) h = 0f;
        else if (max == r) h = 60f * (((g - b) / d) % 6f);
        else if (max == g) h = 60f * (((b - r) / d) + 2f);
        else h = 60f * (((r - g) / d) + 4f);
        if (h < 0f) h += 360f;
        float s = max == 0f ? 0f : d / max;
        return new float[]{h, s, max};
    }

    static int fromHsv(float h, float s, float v, int alpha) {
        h = ((h % 360f) + 360f) % 360f;
        s = clamp01(s);
        v = clamp01(v);
        float c = v * s;
        float x = c * (1f - Math.abs((h / 60f) % 2f - 1f));
        float m = v - c;
        float r, g, b;
        if (h < 60f) { r = c; g = x; b = 0; }
        else if (h < 120f) { r = x; g = c; b = 0; }
        else if (h < 180f) { r = 0; g = c; b = x; }
        else if (h < 240f) { r = 0; g = x; b = c; }
        else if (h < 300f) { r = x; g = 0; b = c; }
        else { r = c; g = 0; b = x; }
        int ri = Math.round((r + m) * 255f);
        int gi = Math.round((g + m) * 255f);
        int bi = Math.round((b + m) * 255f);
        return ((alpha & 0xFF) << 24) | (ri << 16) | (gi << 8) | bi;
    }

    private static float clamp01(float f) {
        return f < 0f ? 0f : (f > 1f ? 1f : f);
    }

    /** WCAG relative luminance (alpha ignored). */
    static double luminance(int argb) {
        double r = lin(((argb >> 16) & 0xFF) / 255.0);
        double g = lin(((argb >> 8) & 0xFF) / 255.0);
        double b = lin((argb & 0xFF) / 255.0);
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    private static double lin(double c) {
        return c <= 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    /** Alpha-composites {@code fg} over an opaque {@code bg}. */
    static int over(int fg, int bg) {
        int a = (fg >>> 24) & 0xFF;
        if (a == 255) return fg | 0xFF000000;
        int r = ((fg >> 16) & 0xFF) * a / 255 + ((bg >> 16) & 0xFF) * (255 - a) / 255;
        int g = ((fg >> 8) & 0xFF) * a / 255 + ((bg >> 8) & 0xFF) * (255 - a) / 255;
        int b = (fg & 0xFF) * a / 255 + (bg & 0xFF) * (255 - a) / 255;
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    /** WCAG contrast ratio (1..21) of {@code fg} drawn on {@code bg}. */
    static double contrast(int fg, int bg) {
        int opaqueBg = bg | 0xFF000000;
        double l1 = luminance(over(fg, opaqueBg));
        double l2 = luminance(opaqueBg);
        double hi = Math.max(l1, l2);
        double lo = Math.min(l1, l2);
        return (hi + 0.05) / (lo + 0.05);
    }

    /** "AAA", "AA", "AA Large" or "Fail". */
    static String wcagLevel(double ratio) {
        if (ratio >= 7.0) return "AAA";
        if (ratio >= 4.5) return "AA";
        if (ratio >= 3.0) return "AA Large";
        return "Fail";
    }

    /** Black or white, whichever reads better on {@code bg}. */
    static int onColor(int bg) {
        return contrast(0xFFFFFFFF, bg) >= contrast(0xFF000000, bg) ? 0xFFFFFFFF : 0xFF000000;
    }

    static int rotateHue(int argb, float degrees) {
        float[] hsv = toHsv(argb);
        return fromHsv(hsv[0] + degrees, hsv[1], hsv[2], (argb >>> 24) & 0xFF);
    }

    /** Mixes with white (amount 0..1). */
    static int tint(int argb, float amount) {
        return mix(argb, 0xFFFFFFFF, amount);
    }

    /** Mixes with black (amount 0..1). */
    static int shade(int argb, float amount) {
        return mix(argb, 0xFF000000, amount);
    }

    private static int mix(int from, int to, float t) {
        t = clamp01(t);
        int a = (from >>> 24) & 0xFF;
        int r = Math.round(((from >> 16) & 0xFF) * (1 - t) + ((to >> 16) & 0xFF) * t);
        int g = Math.round(((from >> 8) & 0xFF) * (1 - t) + ((to >> 8) & 0xFF) * t);
        int b = Math.round((from & 0xFF) * (1 - t) + (to & 0xFF) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    /**
     * Follows {@code @color/x} references through {@code colors} (name to raw value).
     * Returns null for a missing target, a cycle or something that is not a colour.
     */
    static Integer resolveColor(String value, Map<String, String> colors) {
        String v = value == null ? "" : value.trim();
        Set<String> seen = new HashSet<String>();
        for (int depth = 0; depth < 12; depth++) {
            Integer lit = parseColor(v);
            if (lit != null) return lit;
            if (v.startsWith("@android:color/")) {
                String n = v.substring("@android:color/".length());
                if ("white".equals(n)) return Integer.valueOf(0xFFFFFFFF);
                if ("black".equals(n)) return Integer.valueOf(0xFF000000);
                if ("transparent".equals(n)) return Integer.valueOf(0);
                return null;
            }
            if (!v.startsWith("@color/")) return null;
            String n = v.substring(7);
            if (!seen.add(n)) return null;
            String next = colors.get(n);
            if (next == null) return null;
            v = next.trim();
        }
        return null;
    }

    // ================================================================== dimensions

    static final class Dimen {
        final double value;
        final String unit;

        Dimen(double value, String unit) {
            this.value = value;
            this.unit = unit;
        }
    }

    private static final Pattern DIMEN = Pattern.compile("(-?[0-9]+(?:\\.[0-9]+)?)(dp|dip|sp|px|pt|in|mm)");

    static Dimen parseDimen(String value) {
        if (value == null) return null;
        Matcher m = DIMEN.matcher(value.trim());
        if (!m.matches()) return null;
        String u = m.group(2);
        if ("dip".equals(u)) u = "dp";
        return new Dimen(Double.parseDouble(m.group(1)), u);
    }

    /** Pixels for a dimension on a screen with the given densities. */
    static double toPx(Dimen d, double density, double scaledDensity) {
        double dpi = density * 160.0;
        if ("dp".equals(d.unit)) return d.value * density;
        if ("sp".equals(d.unit)) return d.value * scaledDensity;
        if ("px".equals(d.unit)) return d.value;
        if ("pt".equals(d.unit)) return d.value * dpi / 72.0;
        if ("in".equals(d.unit)) return d.value * dpi;
        if ("mm".equals(d.unit)) return d.value * dpi / 25.4;
        return d.value;
    }

    /** "16", "16.5": no trailing zeros. */
    static String num(double v) {
        if (v == Math.rint(v) && Math.abs(v) < 1e9) return String.valueOf((long) v);
        String s = String.format(Locale.US, "%.2f", v);
        while (s.endsWith("0")) s = s.substring(0, s.length() - 1);
        if (s.endsWith(".")) s = s.substring(0, s.length() - 1);
        return s;
    }

    /**
     * Multiplies a dimension by {@code factor} and rounds to {@code step} (0 = no rounding).
     * Returns null when the value is not a literal dimension.
     */
    static String scaleDimen(String value, double factor, double step) {
        Dimen d = parseDimen(value);
        if (d == null) return null;
        double v = d.value * factor;
        if (step > 0) v = Math.round(v / step) * step;
        return num(v) + d.unit;
    }

    // ================================================================== plurals

    private static final String[] ORDER = {"zero", "one", "two", "few", "many", "other"};

    /** Language subtag of a values folder: values-hi-rIN -> hi, values-b+ahr -> ahr, values -> en. */
    static String langOfFolder(String folder) {
        if (folder == null || "values".equals(folder)) return "en";
        String q = folder.startsWith("values-") ? folder.substring(7) : folder;
        if (q.startsWith("b+")) {
            String[] p = q.substring(2).split("\\+");
            return p.length > 0 ? p[0].toLowerCase(Locale.US) : "en";
        }
        String first = q.split("-")[0];
        return first.matches("[a-z]{2,3}") ? first : "en";
    }

    /** Quantities a language needs in every {@code <plurals>}; always contains "other". */
    static String[] pluralRequired(String lang) {
        String l = lang == null ? "en" : lang.toLowerCase(Locale.US);
        if (in(l, "ja", "zh", "ko", "th", "vi", "id", "ms", "my", "lo", "km")) return new String[]{"other"};
        if (in(l, "ru", "uk", "be", "pl")) return new String[]{"one", "few", "many", "other"};
        if (in(l, "cs", "sk")) return new String[]{"one", "few", "other"};
        if (in(l, "hr", "sr", "bs")) return new String[]{"one", "few", "other"};
        if (in(l, "sl")) return new String[]{"one", "two", "few", "other"};
        if (in(l, "lt")) return new String[]{"one", "few", "many", "other"};
        if (in(l, "lv")) return new String[]{"zero", "one", "other"};
        if (in(l, "ar", "cy")) return new String[]{"zero", "one", "two", "few", "many", "other"};
        if (in(l, "he", "iw")) return new String[]{"one", "two", "other"};
        if (in(l, "ga")) return new String[]{"one", "two", "few", "many", "other"};
        return new String[]{"one", "other"};
    }

    private static boolean in(String v, String... options) {
        for (String o : options) if (o.equals(v)) return true;
        return false;
    }

    /** Required quantities that {@code present} does not contain, in canonical order. */
    static List<String> missingQuantities(String lang, Collection<String> present) {
        List<String> out = new ArrayList<String>();
        for (String q : pluralRequired(lang)) if (!present.contains(q)) out.add(q);
        return out;
    }

    static int quantityRank(String q) {
        for (int i = 0; i < ORDER.length; i++) if (ORDER[i].equals(q)) return i;
        return ORDER.length;
    }

    // ================================================================== references

    /** Type used in {@code @type/name}: all array tags share "array". */
    static String refType(String tag) {
        if ("string-array".equals(tag) || "integer-array".equals(tag) || "array".equals(tag)) return "array";
        return tag;
    }

    private static Pattern refPattern(String tag, String name) {
        String type = Pattern.quote(refType(tag));
        String n = Pattern.quote(name);
        String boundary = "style".equals(tag) ? "(?![A-Za-z0-9_])" : "(?![A-Za-z0-9_.])";
        return Pattern.compile("(@\\+?)" + type + "/" + n + boundary);
    }

    private static Pattern codePattern(String tag, String name) {
        String type = Pattern.quote(refType(tag).replace('-', '_'));
        String n = Pattern.quote(name.replace('.', '_'));
        return Pattern.compile("(\\bR\\." + type + "\\.)" + n + "(?![A-Za-z0-9_])");
    }

    /** Number of places in {@code text} that point at {@code tag}/{@code name}. */
    static int countRefs(String text, String tag, String name) {
        if (text == null) return 0;
        int n = 0;
        Matcher m = refPattern(tag, name).matcher(text);
        while (m.find()) n++;
        m = codePattern(tag, name).matcher(text);
        while (m.find()) n++;
        if ("style".equals(tag)) n += countStyleAttrs(text, name);
        return n;
    }

    private static Pattern parentAttr(String name) {
        return Pattern.compile("(parent\\s*=\\s*\")" + Pattern.quote(name) + "(?=[\".])");
    }

    private static Pattern styleNameAttr(String name) {
        return Pattern.compile("(<style\\s+[^>]*?name\\s*=\\s*\")" + Pattern.quote(name) + "(?=\\.)");
    }

    private static int countStyleAttrs(String text, String name) {
        int n = 0;
        Matcher m = parentAttr(name).matcher(text);
        while (m.find()) n++;
        m = styleNameAttr(name).matcher(text);
        while (m.find()) n++;
        return n;
    }

    /**
     * Renames every reference to {@code tag}/{@code oldName}: {@code @type/old}, {@code R.type.old}
     * and, for styles, {@code parent="old"} and the dotted children {@code old.Child}.
     */
    static String renameRefs(String text, String tag, String oldName, String newName) {
        if (text == null || oldName.equals(newName)) return text;
        String out = refPattern(tag, oldName).matcher(text)
                .replaceAll("$1" + Matcher.quoteReplacement(refType(tag) + "/" + newName));
        out = codePattern(tag, oldName).matcher(out)
                .replaceAll("$1" + Matcher.quoteReplacement(newName.replace('.', '_')));
        if ("style".equals(tag)) {
            out = parentAttr(oldName).matcher(out).replaceAll("$1" + Matcher.quoteReplacement(newName));
            out = styleNameAttr(oldName).matcher(out).replaceAll("$1" + Matcher.quoteReplacement(newName));
        }
        return out;
    }

    // ================================================================== style inheritance

    private static String cleanParent(String p) {
        if (p == null) return "";
        String s = p.trim();
        if (s.startsWith("@style/")) return s.substring(7);
        if (s.startsWith("@android:style/")) return "android:" + s.substring(14);
        return s;
    }

    /**
     * Parent chain of a style: {@code name, parent, grandparent, ...}.
     * {@code parents} maps every project style to its explicit parent (may be null / empty).
     * Ends with the first parent that is not a project style. A cycle ends with the repeated name
     * and sets {@code cycle[0]}.
     */
    static List<String> styleChain(String name, Map<String, String> parents, boolean[] cycle) {
        List<String> chain = new ArrayList<String>();
        Set<String> seen = new HashSet<String>();
        String cur = name;
        if (cycle != null && cycle.length > 0) cycle[0] = false;
        while (cur != null && cur.length() > 0) {
            chain.add(cur);
            if (!seen.add(cur)) {
                if (cycle != null && cycle.length > 0) cycle[0] = true;
                break;
            }
            if (!parents.containsKey(cur)) break;
            String p = cleanParent(parents.get(cur));
            if (p.length() == 0) {
                int dot = cur.lastIndexOf('.');
                if (dot > 0 && parents.containsKey(cur.substring(0, dot))) p = cur.substring(0, dot);
            }
            cur = p;
            if (chain.size() > 40) break;
        }
        return chain;
    }

    /** Parents offered in the style editor besides the project's own styles. */
    static final String[] COMMON_PARENTS = {
            "Theme.Material3.DayNight.NoActionBar", "Theme.Material3.Light.NoActionBar",
            "Theme.Material3.Dark.NoActionBar", "Theme.MaterialComponents.DayNight.NoActionBar",
            "Theme.AppCompat.DayNight.NoActionBar", "Theme.AppCompat.Light.NoActionBar",
            "ThemeOverlay.Material3", "Widget.Material3.Button", "Widget.Material3.Button.TonalButton",
            "Widget.Material3.Button.OutlinedButton", "Widget.Material3.Button.TextButton",
            "Widget.Material3.CardView.Filled", "Widget.Material3.CardView.Elevated",
            "Widget.Material3.Chip.Assist", "Widget.Material3.TextInputLayout.OutlinedBox",
            "TextAppearance.Material3.TitleMedium", "TextAppearance.Material3.BodyLarge",
            "TextAppearance.Material3.LabelLarge", "ShapeAppearance.Material3.Corner.Medium"
    };

    /** Frequently used attribute names for style items. */
    static final String[] COMMON_ATTRS = {
            "colorPrimary", "colorOnPrimary", "colorPrimaryContainer", "colorOnPrimaryContainer",
            "colorSecondary", "colorOnSecondary", "colorTertiary", "colorError", "colorSurface",
            "colorOnSurface", "colorSurfaceVariant", "colorOutline", "android:statusBarColor",
            "android:navigationBarColor", "android:windowBackground", "android:textColor",
            "android:textSize", "android:textStyle", "android:fontFamily", "android:background",
            "android:padding", "android:layout_margin", "android:minHeight", "android:elevation",
            "cornerRadius", "shapeAppearance", "shapeAppearanceOverlay", "textAppearance",
            "android:windowLightStatusBar", "android:windowLightNavigationBar", "windowActionBar",
            "windowNoTitle", "android:colorBackground", "android:enforceNavigationBarContrast"
    };

    // ================================================================== bulk text

    /**
     * Parses text typed in the bulk editor. Each non-empty line is one row.
     * {@code keyed} rows are {@code key=value} or {@code key: value}; unkeyed rows are plain values.
     * @return list of {key, value}
     */
    static List<String[]> parseBulk(String text, boolean keyed) {
        List<String[]> out = new ArrayList<String[]>();
        if (text == null) return out;
        for (String line : text.split("\\r?\\n")) {
            String t = line.trim();
            if (t.length() == 0) continue;
            if (!keyed) {
                out.add(new String[]{"", t});
                continue;
            }
            int eq = indexOfSeparator(t);
            if (eq < 0) out.add(new String[]{t, ""});
            else out.add(new String[]{t.substring(0, eq).trim(), t.substring(eq + 1).trim()});
        }
        return out;
    }

    private static int indexOfSeparator(String t) {
        int eq = t.indexOf('=');
        int colon = -1;
        // "android:textColor: @color/x" - the key may contain a colon, so look for ": "
        int c = t.indexOf(": ");
        if (c >= 0) colon = c;
        if (eq < 0) return colon;
        if (colon < 0) return eq;
        return Math.min(eq, colon);
    }

    static String joinBulk(List<String[]> rows, boolean keyed) {
        StringBuilder sb = new StringBuilder();
        for (String[] r : rows) {
            if (sb.length() > 0) sb.append('\n');
            if (keyed && r[0].length() > 0) sb.append(r[0]).append(" = ").append(r[1]);
            else sb.append(r[1]);
        }
        return sb.toString();
    }

    /** Removes later rows whose key/value pair already appeared. */
    static List<String[]> dedupe(List<String[]> rows) {
        List<String[]> out = new ArrayList<String[]>();
        Set<String> seen = new LinkedHashSet<String>();
        for (String[] r : rows) if (seen.add(r[0] + "\u0000" + r[1])) out.add(r);
        return out;
    }

    /** Sorts rows by value (arrays) or by key (styles); plurals by canonical quantity order. */
    static List<String[]> sortRows(List<String[]> rows, final boolean byKey, final boolean plurals) {
        List<String[]> out = new ArrayList<String[]>(rows);
        Collections.sort(out, new java.util.Comparator<String[]>() {
            @Override public int compare(String[] a, String[] b) {
                if (plurals) return quantityRank(a[0]) - quantityRank(b[0]);
                if (byKey) return a[0].compareToIgnoreCase(b[0]);
                return a[1].compareToIgnoreCase(b[1]);
            }
        });
        return out;
    }
}
