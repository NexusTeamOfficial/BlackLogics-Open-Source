package com.nexusteam.internal;

import android.graphics.Color;
import android.util.Log;
import com.nexusteam.internal.beans.ViewBean;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;

/**
 * XML layout -> ArrayList of ViewBean.
 * Fills structured LayoutBean / TextBean / ImageBean / WidgetAttrBean
 * so the design canvas can show real attributes for complex nested layouts.
 * Java 7 only (no lambdas, no streams).
 */
public final class XmlLayoutLoader {

    private static final String TAG = "BL_VE";
    public static final String ATTR_TAG = "_tag";

    /** Hard cap on layout nesting (recursion + canvas both need a limit). */
    public static final int MAX_DEPTH = 60;

    public static final class ImportReport {
        public int imported;
        public int skipped;
        public final ArrayList<String> unknownTags = new ArrayList<String>();
        public final ArrayList<String> messages = new ArrayList<String>();
    }

    private XmlLayoutLoader() {}

    public static ArrayList<ViewBean> parse(String xml) {
        return parse(xml, null);
    }

    public static ArrayList<ViewBean> parse(String xml, ImportReport report) {
        ArrayList<ViewBean> out = new ArrayList<ViewBean>();
        if (xml == null || xml.trim().isEmpty()) {
            if (report != null) report.messages.add("empty xml");
            return out;
        }
        try {
            // we run on a worker thread here, so a blocking load is fine — and it is required:
            // @color/@dimen/@string must be resolvable WHILE the elements are converted
            try { com.nexusteam.internal.ResourceResolver.loadAllNow(); } catch (Throwable ignored) {}
            DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
            f.setNamespaceAware(true);
            Document doc = f.newDocumentBuilder()
                    .parse(new InputSource(new StringReader(xml.trim())));
            Element root = doc.getDocumentElement();
            if (root == null) return out;
            walk(root, "root", 0, out, new int[]{0}, report, 0);
        } catch (Throwable t) {
            Log.e(TAG, "XmlLayoutLoader.parse failed", t);
            if (report != null) report.messages.add("parse exception: " + t.getMessage());
        }
        return out;
    }

    /**
     * Depth-first walk. Each element becomes one ViewBean.
     * parentId / parentType come from the parent element; index is sibling order.
     */
    private static void walk(Element el, String parentId, int parentType,
                             ArrayList<ViewBean> out, int[] idSeq, ImportReport report, int depth) {
        // A pasted layout can be nested hundreds of levels deep; without this the recursive walk
        // ended in StackOverflowError and left a half-parsed layout behind.
        if (depth > MAX_DEPTH) {
            if (report != null) report.messages.add("nesting too deep (> " + MAX_DEPTH + "), skipped: " + el.getTagName());
            Log.w(TAG, "nesting too deep at <" + el.getTagName() + ">, skipped");
            return;
        }
        ViewBean bean = elementToBean(el, parentId, parentType, idSeq[0]++, report);
        int siblingIndex = 0;
        for (int i = 0; i < out.size(); i++) {
            ViewBean existing = out.get(i);
            if (existing != null && parentId != null && parentId.equals(existing.parent)) {
                siblingIndex++;
            }
        }
        bean.index = siblingIndex;
        out.add(bean);

        NodeList kids = el.getChildNodes();
        for (int i = 0; i < kids.getLength(); i++) {
            Node n = kids.item(i);
            if (n == null || n.getNodeType() != Node.ELEMENT_NODE) continue;
            walk((Element) n, bean.id, bean.type, out, idSeq, report, depth + 1);
        }
    }

    private static ViewBean elementToBean(Element el, String parentId, int parentType,
                                          int seq, ImportReport report) {
        ViewBean bean = new ViewBean();
        String tag = el.getTagName();
        String simple = tag;
        if (tag.contains(".")) {
            simple = tag.substring(tag.lastIndexOf('.') + 1);
        } else if (tag.contains(":")) {
            simple = tag.substring(tag.indexOf(':') + 1);
        }

        int type = ViewBean.getViewTypeByTypeName(tag);
        if (type < 0) type = ViewBean.getViewTypeByTypeName(simple);
        // second source of truth: the tag table in SwbTypeMap (built from ViewBeanXmlRegistry).
        // A Sketchware Pro backup can contain a widget the ViewBean switch does not list yet.
        if (type < 0) type = SwbTypeMap.blTypeForName(simple);
        if (type < 0) {
            // unknown tag: keep the real tag and import it as a generic View (103). Falling back to
            // 0 (LinearLayout) silently turned every widget BlackLogics does not know into a
            // LinearLayout — the canvas showed the wrong widget and the generated layout XML lost
            // the real tag.
            type = 103;
            if (bean.attrs == null) bean.attrs = new LinkedHashMap<String, String>();
            bean.attrs.put(ATTR_TAG, tag);
            try { ViewAttrs.setConvert(bean, tag); } catch (Throwable ignored) {}
            if (report != null) {
                report.skipped++;
                if (!report.unknownTags.contains(tag)) report.unknownTags.add(tag);
                report.messages.add("unknown tag -> generic View fallback: " + tag);
            }
        } else {
            if (report != null) report.imported++;
        }
        bean.type = type;
        bean.parent = parentId != null ? parentId : "";
        bean.parentType = parentType;

        String id = el.getAttribute("android:id");
        if (id == null || id.length() == 0) id = el.getAttribute("id");
        if (id != null && id.length() > 0) {
            if (id.startsWith("@+id/")) id = id.substring(5);
            else if (id.startsWith("@id/")) id = id.substring(4);
            bean.id = id;
        } else {
            bean.id = "view" + seq;
        }
        bean.name = bean.id;

        // LAYOUT
        bean.layout.width = parseSize(attr(el, "layout_width"), -1);
        bean.layout.height = parseSize(attr(el, "layout_height"), -2);

        int p = parseDp(attr(el, "padding"), -1);
        if (p >= 0) {
            bean.layout.paddingLeft = p;
            bean.layout.paddingTop = p;
            bean.layout.paddingRight = p;
            bean.layout.paddingBottom = p;
        } else {
            bean.layout.paddingLeft = parseDp(attr(el, "paddingLeft"), 0);
            bean.layout.paddingTop = parseDp(attr(el, "paddingTop"), 0);
            bean.layout.paddingRight = parseDp(attr(el, "paddingRight"), 0);
            bean.layout.paddingBottom = parseDp(attr(el, "paddingBottom"), 0);
            int ps = parseDp(attr(el, "paddingStart"), -1);
            int pe = parseDp(attr(el, "paddingEnd"), -1);
            if (ps >= 0) bean.layout.paddingLeft = ps;
            if (pe >= 0) bean.layout.paddingRight = pe;
        }

        int m = parseDp(attr(el, "layout_margin"), -1);
        if (m >= 0) {
            bean.layout.marginLeft = m;
            bean.layout.marginTop = m;
            bean.layout.marginRight = m;
            bean.layout.marginBottom = m;
        } else {
            bean.layout.marginLeft = parseDp(attr(el, "layout_marginLeft"), 0);
            bean.layout.marginTop = parseDp(attr(el, "layout_marginTop"), 0);
            bean.layout.marginRight = parseDp(attr(el, "layout_marginRight"), 0);
            bean.layout.marginBottom = parseDp(attr(el, "layout_marginBottom"), 0);
            int ms = parseDp(attr(el, "layout_marginStart"), -1);
            int me = parseDp(attr(el, "layout_marginEnd"), -1);
            if (ms >= 0) bean.layout.marginLeft = ms;
            if (me >= 0) bean.layout.marginRight = me;
        }

        String orient = attr(el, "orientation");
        if (orient != null && orient.length() > 0) {
            bean.layout.orientation = "horizontal".equalsIgnoreCase(orient) ? 0 : 1;
        }

        String gravity = attr(el, "gravity");
        if (gravity != null && gravity.length() > 0) {
            bean.layout.gravity = parseGravity(gravity);
        }
        String layoutGravity = attr(el, "layout_gravity");
        if (layoutGravity != null && layoutGravity.length() > 0) {
            bean.layout.layoutGravity = parseGravity(layoutGravity);
        }

        int weight = parseInt(attr(el, "layout_weight"), -1);
        if (weight >= 0) bean.layout.weight = weight;
        int weightSum = parseInt(attr(el, "weightSum"), -1);
        if (weightSum >= 0) bean.layout.weightSum = weightSum;

        String bg = attr(el, "background");
        if (bg != null && bg.length() > 0) {
            applyBackground(bean, bg);
        }

        // TEXT
        String text = attr(el, "text");
        if (text != null && text.length() > 0) {
            bean.text.text = stripResourceRef(text);
        }
        String hint = attr(el, "hint");
        if (hint != null && hint.length() > 0) {
            bean.text.hint = stripResourceRef(hint);
        }

        int textSize = parseDp(attr(el, "textSize"), -1);
        if (textSize > 0) bean.text.textSize = textSize;

        String textColor = attr(el, "textColor");
        if (textColor != null && textColor.length() > 0) {
            int c = parseColor(textColor, Integer.MIN_VALUE);
            if (c != Integer.MIN_VALUE) bean.text.textColor = c;
        }
        String hintColor = attr(el, "textColorHint");
        if (hintColor == null || hintColor.length() == 0) {
            hintColor = attr(el, "hintTextColor");
        }
        if (hintColor != null && hintColor.length() > 0) {
            int c = parseColor(hintColor, Integer.MIN_VALUE);
            if (c != Integer.MIN_VALUE) bean.text.hintColor = c;
        }

        String singleLine = attr(el, "singleLine");
        if (singleLine != null) {
            bean.text.singleLine = isTruthy(singleLine) ? 1 : 0;
        }
        int lines = parseInt(attr(el, "lines"), -1);
        if (lines > 0) bean.text.line = lines;
        int maxLines = parseInt(attr(el, "maxLines"), -1);
        if (maxLines > 0 && bean.text.line <= 0) bean.text.line = maxLines;

        String textStyle = attr(el, "textStyle");
        if (textStyle != null) {
            textStyle = textStyle.toLowerCase(Locale.US);
            int style = 0;
            if (textStyle.contains("bold")) style |= 1;
            if (textStyle.contains("italic")) style |= 2;
            bean.text.textType = style;
        }

        String inputType = attr(el, "inputType");
        if (inputType != null && inputType.length() > 0) {
            bean.text.inputType = mapInputType(inputType);
        }
        String imeOptions = attr(el, "imeOptions");
        if (imeOptions != null && imeOptions.length() > 0) {
            bean.text.imeOption = mapImeOption(imeOptions);
        }

        // IMAGE
        String src = attr(el, "src");
        if (src == null || src.length() == 0) src = attr(el, "srcCompat");
        if (src != null && src.length() > 0) {
            // the writer stores the name in lower case; map it back to the project's own name
            bean.image.resName = com.nexusteam.internal.ResourceResolver.projectResourceName(extractResName(src));
        }
        String scaleType = attr(el, "scaleType");
        if (scaleType != null && scaleType.length() > 0) {
            bean.image.scaleType = scaleType.toUpperCase(Locale.US);
        }

        // Common ViewBean fields
        String alpha = attr(el, "alpha");
        if (alpha != null && alpha.length() > 0) {
            try { bean.alpha = Float.parseFloat(alpha.trim()); } catch (Throwable ignore) {}
        }
        String enabled = attr(el, "enabled");
        if (enabled != null) {
            bean.enabled = isTruthy(enabled) ? 1 : 0;
        }
        String clickable = attr(el, "clickable");
        if (clickable != null) {
            bean.clickable = isTruthy(clickable) ? 1 : 0;
        }
        String translationX = attr(el, "translationX");
        if (translationX != null && translationX.length() > 0) {
            try { bean.translationX = parseDpFloat(translationX, 0f); } catch (Throwable ignore) {}
        }
        String translationY = attr(el, "translationY");
        if (translationY != null && translationY.length() > 0) {
            try { bean.translationY = parseDpFloat(translationY, 0f); } catch (Throwable ignore) {}
        }
        String scaleX = attr(el, "scaleX");
        if (scaleX != null && scaleX.length() > 0) {
            try { bean.scaleX = Float.parseFloat(scaleX.trim()); } catch (Throwable ignore) {}
        }
        String scaleY = attr(el, "scaleY");
        if (scaleY != null && scaleY.length() > 0) {
            try { bean.scaleY = Float.parseFloat(scaleY.trim()); } catch (Throwable ignore) {}
        }

        int max = parseInt(attr(el, "max"), -1);
        if (max >= 0) bean.max = max;
        int progress = parseInt(attr(el, "progress"), -1);
        if (progress >= 0) bean.progress = progress;
        String indeterminate = attr(el, "indeterminate");
        if (indeterminate != null) bean.indeterminate = isTruthy(indeterminate) ? "true" : "false";
        String style = attr(el, "style");
        if (style != null && style.length() > 0) {
            if (style.contains("Horizontal")) {
                bean.progressStyle = ViewBean.PROGRESSBAR_STYLE_HORIZONTAL;
            }
        }

        String checked = attr(el, "checked");
        if (checked != null) bean.checked = isTruthy(checked) ? 1 : 0;

        String spinnerMode = attr(el, "spinnerMode");
        if (spinnerMode != null) {
            if ("dialog".equalsIgnoreCase(spinnerMode)) bean.spinnerMode = 0;
            else if ("dropdown".equalsIgnoreCase(spinnerMode)) bean.spinnerMode = 1;
        }

        String rating = attr(el, "rating");
        if (rating != null && rating.length() > 0) {
            try { bean.rating = Float.parseFloat(rating.trim()); } catch (Throwable ignore) {}
        }
        int numStars = parseInt(attr(el, "numStars"), -1);
        if (numStars > 0) bean.numStars = numStars;

        int minValue = parseInt(attr(el, "minValue"), -1);
        if (minValue >= 0) bean.pickerMinValue = minValue;
        int maxValue = parseInt(attr(el, "maxValue"), -1);
        if (maxValue >= 0) bean.pickerMaxValue = maxValue;

        String choiceMode = attr(el, "choiceMode");
        if (choiceMode != null) {
            if ("none".equalsIgnoreCase(choiceMode)) bean.choiceMode = 0;
            else if ("singleChoice".equalsIgnoreCase(choiceMode)) bean.choiceMode = 1;
            else if ("multipleChoice".equalsIgnoreCase(choiceMode)) bean.choiceMode = 2;
        }
        int dividerHeight = parseDp(attr(el, "dividerHeight"), -1);
        if (dividerHeight >= 0) bean.dividerHeight = dividerHeight;

        int firstDay = parseInt(attr(el, "firstDayOfWeek"), -1);
        if (firstDay >= 1 && firstDay <= 7) bean.firstDayOfWeek = firstDay;

        String adSize = attr(el, "adSize");
        if (adSize != null && adSize.length() > 0) bean.adSize = adSize;
        String adUnitId = attr(el, "adUnitId");
        if (adUnitId != null && adUnitId.length() > 0) bean.adUnitId = adUnitId;

        String cardRadius = firstNonEmpty(
                attr(el, "cardCornerRadius"),
                el.getAttribute("app:cardCornerRadius"));
        if (cardRadius != null && cardRadius.length() > 0) {
            float r = parseDpFloat(cardRadius, -1f);
            if (r >= 0) bean.cardCornerRadius = r;
        }
        String cardElev = firstNonEmpty(
                attr(el, "cardElevation"),
                el.getAttribute("app:cardElevation"));
        if (cardElev != null && cardElev.length() > 0) {
            float e = parseDpFloat(cardElev, -1f);
            if (e >= 0) bean.cardElevation = e;
        }

        String valueFrom = firstNonEmpty(attr(el, "valueFrom"), el.getAttribute("app:valueFrom"));
        if (valueFrom != null && valueFrom.length() > 0) {
            try { bean.sliderValueFrom = Float.parseFloat(valueFrom.trim()); } catch (Throwable ignore) {}
        }
        String valueTo = firstNonEmpty(attr(el, "valueTo"), el.getAttribute("app:valueTo"));
        if (valueTo != null && valueTo.length() > 0) {
            try { bean.sliderValueTo = Float.parseFloat(valueTo.trim()); } catch (Throwable ignore) {}
        }
        String value = firstNonEmpty(attr(el, "value"), el.getAttribute("app:value"));
        if (value != null && value.length() > 0) {
            try { bean.sliderValue = Float.parseFloat(value.trim()); } catch (Throwable ignore) {}
        }

        String customView = firstNonEmpty(
                attr(el, "customView"),
                el.getAttribute("app:customView"));
        if (customView != null && customView.length() > 0) {
            bean.customView = customView;
        }

        // attrs + WidgetAttrBean + inject
        if (bean.attrs == null) bean.attrs = new LinkedHashMap<String, String>();
        if (bean.attr == null) {
            bean.attr = new com.nexusteam.internal.beans.WidgetAttrBean();
        }

        StringBuilder injectSb = new StringBuilder();
        NamedNodeMap map = el.getAttributes();
        if (map != null) {
            for (int i = 0; i < map.getLength(); i++) {
                Node a = map.item(i);
                String name = a.getNodeName();
                String val = a.getNodeValue();
                if (name == null || val == null) continue;

                if ("android:id".equals(name) || "id".equals(name)) continue;
                if ("android:layout_width".equals(name) || "android:layout_height".equals(name)) continue;
                if (name.startsWith("xmlns:") || "xmlns".equals(name)) continue;

                bean.attrs.put(name, val);

                try {
                    bean.attr.set(name, val);
                } catch (Throwable ignore) {}

                if (injectSb.length() > 0) injectSb.append("; ");
                injectSb.append(name).append("=").append(val);
            }
        }
        if (injectSb.length() > 0) {
            bean.inject = injectSb.toString();
        }

        try {
            ViewAttrs.hydrate(bean);
        } catch (Throwable ignore) {}
        try {
            ViewAttrs.persist(bean);
        } catch (Throwable ignore) {}

        return bean;
    }

    private static void applyBackground(ViewBean bean, String bg) {
        if (bg == null || bg.length() == 0) return;
        bg = bg.trim();
        if (bg.startsWith("#")) {
            int c = parseColor(bg, Integer.MIN_VALUE);
            if (c != Integer.MIN_VALUE) bean.layout.backgroundColor = c;
            return;
        }
        if (bg.startsWith("@drawable/") || bg.startsWith("@mipmap/")) {
            bean.layout.backgroundResource = bg.substring(bg.indexOf('/') + 1);
            return;
        }
        if (bg.startsWith("@android:color/") || bg.startsWith("@color/")) {
            return;
        }
        if (bg.matches("(?i)[0-9a-f]{6,8}")) {
            int c = parseColor("#" + bg, Integer.MIN_VALUE);
            if (c != Integer.MIN_VALUE) bean.layout.backgroundColor = c;
        }
    }

    /**
     * Keeps the resource reference: {@code @string/hello} stays {@code @string/hello}.
     *
     * <p>Stripping it turned every text into the bare NAME ("hello"), so the canvas showed the
     * name instead of the value and the generated XML lost the reference. The canvas resolves
     * {@code @string/} for display (ViewPane → ResourceResolver.resolveString) and the XML
     * generator writes the reference back. A leading escape ({@code \@string/x}) is removed,
     * because that backslash makes it literal text in the APK.</p>
     */
    private static String stripResourceRef(String v) {
        if (v == null) return "";
        String s = v;
        if (s.startsWith("\\@") || s.startsWith("\\?")) s = s.substring(1);
        return s;
    }

    private static String extractResName(String src) {
        if (src == null) return "";
        if (src.startsWith("@drawable/") || src.startsWith("@mipmap/")) {
            return src.substring(src.indexOf('/') + 1);
        }
        if (src.startsWith("@")) {
            int slash = src.indexOf('/');
            if (slash >= 0) return src.substring(slash + 1);
            return src.substring(1);
        }
        return src;
    }

    private static String attr(Element el, String name) {
        String v = el.getAttribute("android:" + name);
        if (v == null || v.length() == 0) v = el.getAttribute(name);
        if (v == null || v.length() == 0) v = el.getAttribute("app:" + name);
        return (v != null && v.length() > 0) ? v : null;
    }

    private static String firstNonEmpty(String a, String b) {
        if (a != null && a.length() > 0) return a;
        if (b != null && b.length() > 0) return b;
        return null;
    }

    private static boolean isTruthy(String v) {
        if (v == null) return false;
        v = v.trim();
        return "true".equalsIgnoreCase(v) || "1".equals(v);
    }

    private static int parseSize(String v, int fallback) {
        if (v == null || v.length() == 0) return fallback;
        v = v.trim().toLowerCase(Locale.US);
        if ("match_parent".equals(v) || "fill_parent".equals(v)) return -1;
        if ("wrap_content".equals(v)) return -2;
        if ("0dp".equals(v) || "0px".equals(v) || "0".equals(v)) return 0;
        return parseDp(v, fallback);
    }

    private static int parseDp(String v, int fallback) {
        if (v == null || v.length() == 0) return fallback;
        if (v.trim().startsWith("@dimen/")) {
            try {
                String resolved = com.nexusteam.internal.ResourceResolver.resolveDimenValue(v.trim());
                if (resolved != null) v = resolved;
            } catch (Throwable ignored) {}
        }
        v = v.trim().toLowerCase(Locale.US);
        try {
            if (v.endsWith("dp")) return Math.round(Float.parseFloat(v.substring(0, v.length() - 2)));
            if (v.endsWith("px")) return Math.round(Float.parseFloat(v.substring(0, v.length() - 2)));
            if (v.endsWith("sp")) return Math.round(Float.parseFloat(v.substring(0, v.length() - 2)));
            return Math.round(Float.parseFloat(v));
        } catch (Throwable t) {
            return fallback;
        }
    }

    private static float parseDpFloat(String v, float fallback) {
        if (v == null || v.length() == 0) return fallback;
        v = v.trim().toLowerCase(Locale.US);
        try {
            if (v.endsWith("dp") || v.endsWith("sp") || v.endsWith("px")) {
                return Float.parseFloat(v.substring(0, v.length() - 2));
            }
            return Float.parseFloat(v);
        } catch (Throwable t) {
            return fallback;
        }
    }

    private static int parseInt(String v, int fallback) {
        if (v == null || v.length() == 0) return fallback;
        try {
            return Integer.parseInt(v.trim());
        } catch (Throwable t) {
            return fallback;
        }
    }

    private static int parseColor(String v, int fallback) {
        if (v == null || v.length() == 0) return fallback;
        v = v.trim();
        // @color/x · @android:color/x · ?attr/colorPrimary · @null
        // (this is the bug: a code-editor paste left "@color/x" here, the old code failed and
        // kept the default, so every colour showed up as black 000000)
        if (v.startsWith("@") || v.startsWith("?")) {
            String ref = com.nexusteam.internal.ResourceResolver.stripEscape(v);
            if ("@null".equalsIgnoreCase(ref) || "@empty".equalsIgnoreCase(ref)) {
                return android.graphics.Color.TRANSPARENT;
            }
            try {
                int c = com.nexusteam.internal.ResourceResolver.resolveColor(ref, Integer.MIN_VALUE);
                if (c != Integer.MIN_VALUE) return c;
            } catch (Throwable ignored) {}
            if (ref.startsWith("?attr/") || ref.startsWith("?android:attr/")) {
                // theme attribute: let the canvas keep its own default instead of forcing black
                return fallback;
            }
            return fallback;
        }
        try {
            if (v.startsWith("#")) {
                if (v.length() == 4) {
                    char r = v.charAt(1), g = v.charAt(2), b = v.charAt(3);
                    v = "#" + r + r + g + g + b + b;
                }
                return Color.parseColor(v);
            }
            if (v.matches("(?i)[0-9a-f]{6,8}")) {
                return Color.parseColor("#" + v);
            }
            return Color.parseColor(v);
        } catch (Throwable t) {
            return fallback;
        }
    }

    private static int parseGravity(String g) {
        if (g == null) return 0;
        g = g.toLowerCase(Locale.US);
        int out = 0;
        String[] parts = g.split("\\|");
        for (int i = 0; i < parts.length; i++) {
            String p = parts[i].trim();
            if ("center".equals(p)) out |= 0x11;
            else if ("center_horizontal".equals(p)) out |= 0x01;
            else if ("center_vertical".equals(p)) out |= 0x10;
            else if ("left".equals(p) || "start".equals(p)) out |= 0x03;
            else if ("right".equals(p) || "end".equals(p)) out |= 0x05;
            else if ("top".equals(p)) out |= 0x30;
            else if ("bottom".equals(p)) out |= 0x50;
            else if ("fill".equals(p)) out |= 0x77;
            else if ("fill_horizontal".equals(p)) out |= 0x07;
            else if ("fill_vertical".equals(p)) out |= 0x70;
            else if ("clip_horizontal".equals(p)) out |= 0x08;
            else if ("clip_vertical".equals(p)) out |= 0x80;
        }
        return out;
    }

    private static int mapInputType(String v) {
        if (v == null) return 1;
        v = v.toLowerCase(Locale.US);
        if (v.contains("textpassword") || v.contains("password")) return 129;
        if (v.contains("numberdecimal") && v.contains("numbersigned")) return 12290;
        if (v.contains("numberdecimal")) return 8194;
        if (v.contains("numbersigned")) return 4098;
        if (v.contains("number")) return 2;
        if (v.contains("phone")) return 3;
        if (v.contains("textemail") || v.contains("email")) return 32;
        if (v.contains("texturi") || v.contains("uri")) return 16;
        if (v.contains("textcap")) return 4097;
        if (v.contains("textmultine") || v.contains("textmultiline")) return 131073;
        return 1;
    }

    private static int mapImeOption(String v) {
        if (v == null) return 0;
        v = v.toLowerCase(Locale.US);
        if (v.contains("actiondone") || v.contains("done")) return 6;
        if (v.contains("actiongo") || v.contains("go")) return 2;
        if (v.contains("actionnext") || v.contains("next")) return 5;
        if (v.contains("actionsearch") || v.contains("search")) return 3;
        if (v.contains("actionsend") || v.contains("send")) return 4;
        if (v.contains("actionnone") || v.contains("none")) return 1;
        return 0;
    }
}
