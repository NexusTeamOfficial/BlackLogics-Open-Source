package com.nexusteam.internal.editor.view;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.RelativeLayout;
import android.widget.TableRow;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.CollapsingToolbarLayout;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import com.nexusteam.internal.ViewAttrs;
import com.nexusteam.internal.ViewBeanXmlRegistry;
import com.nexusteam.internal.editor.view.ops.LayoutOps;
import com.nexusteam.internal.hq;
import com.nexusteam.internal.kp;
import com.nexusteam.internal.beans.ViewBean;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Real design-time behaviour of FrameLayout / RelativeLayout / ConstraintLayout parents on the canvas.
 *
 *  - stable numeric ids per ViewBean id, so rules/constraints never depend on the order in which
 *    siblings are created or attached (forward references work);
 *  - the LayoutParams class is chosen from the REAL parent, not from the stored parentType;
 *  - every attribute that ViewPane/ha.java write (attrs map or WidgetAttrBean) is applied live;
 *  - dropping into such a parent writes real attributes (margins + gravity / alignParent / constraints to parent),
 *    and while dragging the ghost box follows the finger.
 */
public final class PositionalLayout {

    /**
     * false = Sketchware Pro style: dropping never writes free-position data (margins / gravity /
     * alignParent / constraints) and the ghost box does not follow the finger. Existing attributes
     * of widgets are still rendered. true = Android-Studio style free drop (old behaviour).
     */
    public static final boolean FREE_POSITION_ENABLED = false;

    public static final int K_NONE = 0;   // linear / scroll / unknown -> old behaviour
    public static final int K_FRAME = 1;
    public static final int K_REL = 2;
    public static final int K_CON = 3;
    /** TableRow: its children MUST carry TableRow.LayoutParams or the measure pass throws
     *  "LinearLayout$LayoutParams cannot be cast to TableRow$LayoutParams". */
    public static final int K_ROW = 4;
    /** CoordinatorLayout: children must carry CoordinatorLayout.LayoutParams (it casts in onMeasure). */
    public static final int K_COORD = 5;
    /** Toolbar / BottomAppBar / MaterialToolbar: children must carry Toolbar.LayoutParams. */
    public static final int K_TOOLBAR = 6;
    /** AppBarLayout: it casts children to AppBarLayout.LayoutParams in onLayout (crash otherwise). */
    public static final int K_APPBAR = 7;
    /** CollapsingToolbarLayout: it reads LayoutParams.collapseMode, so it needs its own class. */
    public static final int K_COLLAPSING = 8;

    private static final int NO_REF = Integer.MIN_VALUE;

    // ------------------------------------------------------------------ stable ids

    private static final Map<String, Integer> IDS = new HashMap<String, Integer>();

    /** Same ViewBean id always gets the same numeric view id (also across reloads). */
    public static synchronized int idFor(String beanId) {
        Integer id = IDS.get(beanId);
        if (id == null) {
            id = Integer.valueOf(View.generateViewId());
            IDS.put(beanId, id);
        }
        return id.intValue();
    }

    // ------------------------------------------------------------------ parent kind

    public static int kindOfBeanType(int type) {
        if (type == 109) return K_ROW;                             // TableRow
        if (type == 44) return K_COORD;                            // CoordinatorLayout
        if (type == 66) return K_TOOLBAR;                          // BottomAppBar (a Toolbar)
        if (type == 58 || type == 230) return K_TOOLBAR;           // MaterialToolbar / Toolbar
        if (type == 1) return K_REL;
        if (type == 43 || type == 56) return K_CON;
        if (type == 2 || type == 12 || type == 45) return K_NONE; // single child scroll containers
        if (type == 42 || type == 30) return K_NONE;               // CardView / MaterialCardView: single child wrapper, no free position
        if (type == 207 || type == 104) return K_APPBAR;           // AppBarLayout
        if (type == 55) return K_COLLAPSING;                       // CollapsingToolbarLayout
        return ViewBeanXmlRegistry.containerKind(type) == ViewBeanXmlRegistry.C_FRAME ? K_FRAME : K_NONE;
    }

    /** Kind of the REAL parent view; falls back to the stored parentType while the view is still detached. */
    public static int kindFor(ViewGroup parent, int parentTypeHint) {
        // TableRow is a LinearLayout subclass, so every LinearLayout check below would match it
        // first — check it before anything else.
        if (parent instanceof TableRow) return K_ROW;
        if (parent instanceof AppBarLayout) return K_APPBAR;
        if (parent instanceof CollapsingToolbarLayout) return K_COLLAPSING;
        if (parent instanceof CoordinatorLayout) return K_COORD;
        if (parent instanceof Toolbar) return K_TOOLBAR;
        if (parent instanceof hq) {
            ViewBean pb = ((hq) parent).getBean();
            if (pb != null) return kindOfBeanType(pb.type);
        }
        if (parent instanceof ConstraintLayout) return K_CON;
        if (parent != null && !(parent instanceof ViewPane) && parent instanceof RelativeLayout) return K_REL;
        if (parent != null) return K_NONE;
        return kindOfBeanType(parentTypeHint);
    }

    /** true when the LayoutParams of the child do not match its real parent (view was built before attach). */
    public static boolean needsParamFix(ViewGroup parent, View child) {
        int kind = kindFor(parent, -1);
        ViewGroup.LayoutParams lp = child.getLayoutParams();
        if (lp == null) return true;
        switch (kind) {
            case K_ROW: return !(lp instanceof TableRow.LayoutParams);
            case K_COORD: return !(lp instanceof CoordinatorLayout.LayoutParams);
            case K_TOOLBAR: return !(lp instanceof Toolbar.LayoutParams);
            case K_APPBAR: return !(lp instanceof AppBarLayout.LayoutParams);
            case K_COLLAPSING: return !(lp instanceof CollapsingToolbarLayout.LayoutParams);
            case K_CON: return !(lp instanceof ConstraintLayout.LayoutParams);
            case K_REL: return !(lp instanceof RelativeLayout.LayoutParams);
            case K_FRAME: return !(lp instanceof FrameLayout.LayoutParams);
            default: return false;
        }
    }

    // ------------------------------------------------------------------ attribute access

    public static String attr(ViewBean bean, String key) {
        if (bean == null || key == null) return "";
        // 1) attrs map (primary after putAttr)
        try {
            if (bean.attrs != null) {
                String v = bean.attrs.get(key);
                if (v != null && v.trim().length() > 0) return v.trim();
            }
        } catch (Throwable ignored) {}
        // 2) WidgetAttrBean
        try {
            if (bean.attr != null) {
                String v = bean.attr.get(key);
                if (v != null && v.trim().length() > 0) return v.trim();
            }
        } catch (Throwable ignored) {}
        // 3) inject string — same as Sketchware-Pro InjectAttributeHandler
        //    Relative/Constraint parent attrs are often only in inject until hydrate
        try {
            String inject = bean.inject;
            if (inject != null && inject.length() > 0) {
                String[] parts = inject.replace('\n', ';').split(";");
                for (int i = 0; i < parts.length; i++) {
                    String p = parts[i].trim();
                    int eq = p.indexOf('=');
                    if (eq <= 0) continue;
                    String k = p.substring(0, eq).trim();
                    if (!key.equals(k)) continue;
                    String val = p.substring(eq + 1).trim();
                    if (val.length() >= 2
                            && ((val.charAt(0) == '"' && val.charAt(val.length() - 1) == '"')
                            || (val.charAt(0) == '\'' && val.charAt(val.length() - 1) == '\''))) {
                        val = val.substring(1, val.length() - 1);
                    }
                    if (val.length() > 0) return val;
                }
            }
        } catch (Throwable ignored) {}
        return "";
    }

    private static String stripId(String v) {
        if (v == null) return "";
        v = v.trim();
        if (v.startsWith("@+id/")) return v.substring(5);
        if (v.startsWith("@id/")) return v.substring(4);
        return v;
    }

    /** NO_REF = not set, PARENT_ID = "parent", otherwise the stable numeric id of the referenced sibling. */
    private static int refId(ViewBean bean, String key) {
        String v = attr(bean, key);
        if (v.length() == 0) return NO_REF;
        String id = stripId(v);
        if ("parent".equalsIgnoreCase(id)) return ConstraintLayout.LayoutParams.PARENT_ID;
        if (id.length() == 0) return NO_REF;
        return idFor(id);
    }

    private static boolean bool(ViewBean bean, String key) {
        String v = attr(bean, key);
        return "true".equalsIgnoreCase(v) || "1".equals(v) || "parent".equalsIgnoreCase(v);
    }

    private static Float number(ViewBean bean, String key) {
        String v = attr(bean, key);
        if (v.length() == 0) return null;
        try { return Float.valueOf(v); } catch (Throwable t) { return null; }
    }

    /** "16dp" / "16" / "16.5dip" -> 16f (dp). null when empty or not a plain dp value. */
    public static Float parseDp(String v) {
        if (v == null) return null;
        String s = v.trim().toLowerCase();
        if (s.length() == 0) return null;
        if (s.endsWith("dip")) s = s.substring(0, s.length() - 3);
        else if (s.endsWith("dp")) s = s.substring(0, s.length() - 2);
        try { return Float.valueOf(s.trim()); } catch (Throwable t) { return null; }
    }

    public static int parseGravity(String s) {
        if (s == null) return 0;
        int g = 0;
        String[] parts = s.split("\\|");
        for (int i = 0; i < parts.length; i++) {
            String t = parts[i].trim();
            if (t.equals("top")) g |= Gravity.TOP;
            else if (t.equals("bottom")) g |= Gravity.BOTTOM;
            else if (t.equals("left")) g |= Gravity.LEFT;
            else if (t.equals("right")) g |= Gravity.RIGHT;
            else if (t.equals("start")) g |= Gravity.START;
            else if (t.equals("end")) g |= Gravity.END;
            else if (t.equals("center")) g |= Gravity.CENTER;
            else if (t.equals("center_horizontal")) g |= Gravity.CENTER_HORIZONTAL;
            else if (t.equals("center_vertical")) g |= Gravity.CENTER_VERTICAL;
            else if (t.equals("fill")) g |= Gravity.FILL;
            else if (t.equals("fill_horizontal")) g |= Gravity.FILL_HORIZONTAL;
            else if (t.equals("fill_vertical")) g |= Gravity.FILL_VERTICAL;
        }
        return g;
    }

    private static void setField(Object target, String name, Object value) {
        try {
            Field f = target.getClass().getField(name);
            Class<?> t = f.getType();
            if (t == int.class && value instanceof Number) f.setInt(target, ((Number) value).intValue());
            else if (t == float.class && value instanceof Number) f.setFloat(target, ((Number) value).floatValue());
            else if (t == boolean.class && value instanceof Boolean) f.setBoolean(target, ((Boolean) value).booleanValue());
            else f.set(target, value);
        } catch (Throwable ignored) {
            // field does not exist in this constraintlayout version
        }
    }

    // ------------------------------------------------------------------ LayoutParams

    private static void margins(ViewGroup.MarginLayoutParams lp, Context ctx, ViewBean b) {
        lp.leftMargin = (int) kp.a(ctx, (float) b.layout.marginLeft);
        lp.topMargin = (int) kp.a(ctx, (float) b.layout.marginTop);
        lp.rightMargin = (int) kp.a(ctx, (float) b.layout.marginRight);
        lp.bottomMargin = (int) kp.a(ctx, (float) b.layout.marginBottom);
        Float ms = parseDp(attr(b, "android:layout_marginStart"));
        if (ms != null) lp.setMarginStart((int) kp.a(ctx, ms.floatValue()));
        Float me = parseDp(attr(b, "android:layout_marginEnd"));
        if (me != null) lp.setMarginEnd((int) kp.a(ctx, me.floatValue()));
    }

    /** LayoutParams for a child of the given parent kind. w/h are already in px (-1/-2/0 kept). */
    public static ViewGroup.LayoutParams buildParams(Context ctx, int kind, ViewBean b, int w, int h) {
        switch (kind) {
            case K_ROW: return tableRowParams(ctx, b, w, h);
            case K_COORD: return coordinatorParams(ctx, b, w, h);
            case K_TOOLBAR: return toolbarParams(ctx, b, w, h);
            case K_APPBAR: return appBarParams(ctx, b, w, h);
            case K_COLLAPSING: return collapsingParams(ctx, b, w, h);
            case K_CON: return constraintParams(ctx, b, w, h);
            case K_REL: return relativeParams(ctx, b, w, h);
            default: return frameParams(ctx, b, w, h);
        }
    }

    /** Params for a child of a TableRow (width/height/margins/gravity/weight are all honoured). */
    private static TableRow.LayoutParams tableRowParams(Context ctx, ViewBean b, int w, int h) {
        TableRow.LayoutParams lp = new TableRow.LayoutParams(w, h);
        margins(lp, ctx, b);
        int g = b.layout.layoutGravity;
        String ga = attr(b, "android:layout_gravity");
        if (ga.length() > 0) g = parseGravity(ga);
        if (g != 0) lp.gravity = g;
        lp.weight = b.layout.weight;
        return lp;
    }

    /** Params for a child of a CoordinatorLayout (margins + layout_gravity). */
    private static CoordinatorLayout.LayoutParams coordinatorParams(Context ctx, ViewBean b, int w, int h) {
        CoordinatorLayout.LayoutParams lp = new CoordinatorLayout.LayoutParams(w, h);
        margins(lp, ctx, b);
        int g = b.layout.layoutGravity;
        String ga = attr(b, "android:layout_gravity");
        if (ga.length() > 0) g = parseGravity(ga);
        if (g != 0) lp.gravity = g;
        return lp;
    }

    /** Params for a child of a Toolbar / BottomAppBar. */
    private static Toolbar.LayoutParams toolbarParams(Context ctx, ViewBean b, int w, int h) {
        Toolbar.LayoutParams lp = new Toolbar.LayoutParams(w, h);
        margins(lp, ctx, b);
        int g = b.layout.layoutGravity;
        String ga = attr(b, "android:layout_gravity");
        if (ga.length() > 0) g = parseGravity(ga);
        if (g != 0) lp.gravity = g;
        return lp;
    }

    /** AppBarLayout casts children to its own LayoutParams in onLayout. */
    private static AppBarLayout.LayoutParams appBarParams(Context ctx, ViewBean b, int w, int h) {
        AppBarLayout.LayoutParams lp = new AppBarLayout.LayoutParams(w, h);
        margins(lp, ctx, b);
        int g = b.layout.layoutGravity;
        String ga = attr(b, "android:layout_gravity");
        if (ga.length() > 0) g = parseGravity(ga);
        if (g != 0) lp.gravity = g;   // LinearLayout.LayoutParams exposes gravity as a field
        // keep the default scroll behaviour of a toolbar inside an app bar
        lp.setScrollFlags(AppBarLayout.LayoutParams.SCROLL_FLAG_SCROLL
                | AppBarLayout.LayoutParams.SCROLL_FLAG_ENTER_ALWAYS);
        return lp;
    }

    /** CollapsingToolbarLayout reads LayoutParams.collapseMode / parallaxMultiplier. */
    private static CollapsingToolbarLayout.LayoutParams collapsingParams(Context ctx, ViewBean b, int w, int h) {
        CollapsingToolbarLayout.LayoutParams lp = new CollapsingToolbarLayout.LayoutParams(w, h);
        margins(lp, ctx, b);
        int g = b.layout.layoutGravity;
        String ga = attr(b, "android:layout_gravity");
        if (ga.length() > 0) g = parseGravity(ga);
        if (g != 0) lp.gravity = g;
        return lp;
    }

    private static FrameLayout.LayoutParams frameParams(Context ctx, ViewBean b, int w, int h) {
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(w, h);
        margins(lp, ctx, b);
        int g = b.layout.layoutGravity;
        String ga = attr(b, "android:layout_gravity");
        if (ga.length() > 0) g = parseGravity(ga);
        if (g != 0) lp.gravity = g;
        return lp;
    }

    private static RelativeLayout.LayoutParams relativeParams(Context ctx, ViewBean b, int w, int h) {
        RelativeLayout.LayoutParams lp = new RelativeLayout.LayoutParams(w, h);
        margins(lp, ctx, b);

        rule(lp, b, "android:layout_above", RelativeLayout.ABOVE);
        rule(lp, b, "android:layout_below", RelativeLayout.BELOW);
        rule(lp, b, "android:layout_toLeftOf", RelativeLayout.LEFT_OF);
        rule(lp, b, "android:layout_toRightOf", RelativeLayout.RIGHT_OF);
        rule(lp, b, "android:layout_toStartOf", RelativeLayout.START_OF);
        rule(lp, b, "android:layout_toEndOf", RelativeLayout.END_OF);
        rule(lp, b, "android:layout_alignTop", RelativeLayout.ALIGN_TOP);
        rule(lp, b, "android:layout_alignBottom", RelativeLayout.ALIGN_BOTTOM);
        rule(lp, b, "android:layout_alignLeft", RelativeLayout.ALIGN_LEFT);
        rule(lp, b, "android:layout_alignRight", RelativeLayout.ALIGN_RIGHT);
        rule(lp, b, "android:layout_alignStart", RelativeLayout.ALIGN_START);
        rule(lp, b, "android:layout_alignEnd", RelativeLayout.ALIGN_END);
        rule(lp, b, "android:layout_alignBaseline", RelativeLayout.ALIGN_BASELINE);

        flag(lp, b, "android:layout_alignParentTop", RelativeLayout.ALIGN_PARENT_TOP);
        flag(lp, b, "android:layout_alignParentBottom", RelativeLayout.ALIGN_PARENT_BOTTOM);
        flag(lp, b, "android:layout_alignParentLeft", RelativeLayout.ALIGN_PARENT_LEFT);
        flag(lp, b, "android:layout_alignParentRight", RelativeLayout.ALIGN_PARENT_RIGHT);
        flag(lp, b, "android:layout_alignParentStart", RelativeLayout.ALIGN_PARENT_START);
        flag(lp, b, "android:layout_alignParentEnd", RelativeLayout.ALIGN_PARENT_END);
        flag(lp, b, "android:layout_centerInParent", RelativeLayout.CENTER_IN_PARENT);
        flag(lp, b, "android:layout_centerHorizontal", RelativeLayout.CENTER_HORIZONTAL);
        flag(lp, b, "android:layout_centerVertical", RelativeLayout.CENTER_VERTICAL);
        return lp;
    }

    private static void rule(RelativeLayout.LayoutParams lp, ViewBean b, String key, int verb) {
        String v = attr(b, key);
        if (v.length() == 0) return;
        String id = stripId(v);
        if (id.length() == 0 || "parent".equalsIgnoreCase(id) || "true".equalsIgnoreCase(id)) return;
        // numeric id of the sibling, valid even if the sibling is attached later (never RelativeLayout.TRUE)
        lp.addRule(verb, idFor(id));
    }

    private static void flag(RelativeLayout.LayoutParams lp, ViewBean b, String key, int verb) {
        if (bool(b, key)) lp.addRule(verb);
    }

    private static ConstraintLayout.LayoutParams constraintParams(Context ctx, ViewBean b, int w, int h) {
        ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(w, h);
        margins(lp, ctx, b);

        int v;
        if ((v = refId(b, "app:layout_constraintTop_toTopOf")) != NO_REF) lp.topToTop = v;
        if ((v = refId(b, "app:layout_constraintTop_toBottomOf")) != NO_REF) lp.topToBottom = v;
        if ((v = refId(b, "app:layout_constraintBottom_toTopOf")) != NO_REF) lp.bottomToTop = v;
        if ((v = refId(b, "app:layout_constraintBottom_toBottomOf")) != NO_REF) lp.bottomToBottom = v;
        if ((v = refId(b, "app:layout_constraintStart_toStartOf")) != NO_REF) lp.startToStart = v;
        if ((v = refId(b, "app:layout_constraintStart_toEndOf")) != NO_REF) lp.startToEnd = v;
        if ((v = refId(b, "app:layout_constraintEnd_toStartOf")) != NO_REF) lp.endToStart = v;
        if ((v = refId(b, "app:layout_constraintEnd_toEndOf")) != NO_REF) lp.endToEnd = v;
        if ((v = refId(b, "app:layout_constraintLeft_toLeftOf")) != NO_REF) lp.leftToLeft = v;
        if ((v = refId(b, "app:layout_constraintLeft_toRightOf")) != NO_REF) lp.leftToRight = v;
        if ((v = refId(b, "app:layout_constraintRight_toLeftOf")) != NO_REF) lp.rightToLeft = v;
        if ((v = refId(b, "app:layout_constraintRight_toRightOf")) != NO_REF) lp.rightToRight = v;
        if ((v = refId(b, "app:layout_constraintBaseline_toBaselineOf")) != NO_REF) lp.baselineToBaseline = v;

        Float hb = number(b, "app:layout_constraintHorizontal_bias");
        if (hb != null) lp.horizontalBias = hb.floatValue();
        Float vb = number(b, "app:layout_constraintVertical_bias");
        if (vb != null) lp.verticalBias = vb.floatValue();

        // ---- extras (reflection: only set when this constraintlayout version has the field) ----
        setChain(lp, b, "app:layout_constraintHorizontal_chainStyle", "horizontalChainStyle");
        setChain(lp, b, "app:layout_constraintVertical_chainStyle", "verticalChainStyle");
        Float hw = number(b, "app:layout_constraintHorizontal_weight");
        if (hw != null) setField(lp, "horizontalWeight", hw);
        Float vw = number(b, "app:layout_constraintVertical_weight");
        if (vw != null) setField(lp, "verticalWeight", vw);

        Float wp = number(b, "app:layout_constraintWidth_percent");
        if (wp != null) {
            lp.width = 0;
            setField(lp, "matchConstraintDefaultWidth", Integer.valueOf(2));
            setField(lp, "matchConstraintPercentWidth", wp);
        }
        Float hp = number(b, "app:layout_constraintHeight_percent");
        if (hp != null) {
            lp.height = 0;
            setField(lp, "matchConstraintDefaultHeight", Integer.valueOf(2));
            setField(lp, "matchConstraintPercentHeight", hp);
        }
        setMatchDefault(lp, b, "app:layout_constraintWidth_default", "matchConstraintDefaultWidth");
        setMatchDefault(lp, b, "app:layout_constraintHeight_default", "matchConstraintDefaultHeight");
        setDpField(lp, ctx, b, "app:layout_constraintWidth_min", "matchConstraintMinWidth");
        setDpField(lp, ctx, b, "app:layout_constraintWidth_max", "matchConstraintMaxWidth");
        setDpField(lp, ctx, b, "app:layout_constraintHeight_min", "matchConstraintMinHeight");
        setDpField(lp, ctx, b, "app:layout_constraintHeight_max", "matchConstraintMaxHeight");
        if (bool(b, "app:layout_constrainedWidth")) setField(lp, "constrainedWidth", Boolean.TRUE);
        if (bool(b, "app:layout_constrainedHeight")) setField(lp, "constrainedHeight", Boolean.TRUE);

        setDpField(lp, ctx, b, "app:layout_goneMarginLeft", "goneLeftMargin");
        setDpField(lp, ctx, b, "app:layout_goneMarginTop", "goneTopMargin");
        setDpField(lp, ctx, b, "app:layout_goneMarginRight", "goneRightMargin");
        setDpField(lp, ctx, b, "app:layout_goneMarginBottom", "goneBottomMargin");
        setDpField(lp, ctx, b, "app:layout_goneMarginStart", "goneStartMargin");
        setDpField(lp, ctx, b, "app:layout_goneMarginEnd", "goneEndMargin");

        int circle = refId(b, "app:layout_constraintCircle");
        if (circle != NO_REF && circle != ConstraintLayout.LayoutParams.PARENT_ID) {
            setField(lp, "circleConstraint", Integer.valueOf(circle));
            setDpField(lp, ctx, b, "app:layout_constraintCircleRadius", "circleRadius");
            Float angle = number(b, "app:layout_constraintCircleAngle");
            if (angle != null) setField(lp, "circleAngle", angle);
        }

        String ratio = attr(b, "app:layout_constraintDimensionRatio");
        if (ratio.length() > 0) {
            setField(lp, "dimensionRatio", ratio);
            try {
                lp.getClass().getMethod("validate").invoke(lp); // parses the ratio into its internal value
            } catch (Throwable ignored) {}
        }
        return lp;
    }

    private static void setChain(ConstraintLayout.LayoutParams lp, ViewBean b, String key, String field) {
        String v = attr(b, key);
        if (v.length() == 0) return;
        int style = 0;
        if ("spread_inside".equals(v)) style = 1;
        else if ("packed".equals(v)) style = 2;
        setField(lp, field, Integer.valueOf(style));
    }

    private static void setMatchDefault(ConstraintLayout.LayoutParams lp, ViewBean b, String key, String field) {
        String v = attr(b, key);
        if (v.length() == 0) return;
        int mode = 0; // spread
        if ("wrap".equals(v)) mode = 1;
        else if ("percent".equals(v)) mode = 2;
        setField(lp, field, Integer.valueOf(mode));
    }

    private static void setDpField(ConstraintLayout.LayoutParams lp, Context ctx, ViewBean b, String key, String field) {
        Float dp = parseDp(attr(b, key));
        if (dp == null) return;
        setField(lp, field, Integer.valueOf((int) kp.a(ctx, dp.floatValue())));
    }

    // ------------------------------------------------------------------ drop (write real attributes)

    private static final String[] RELATIVE_KEYS = {
        "android:layout_above", "android:layout_below", "android:layout_toLeftOf", "android:layout_toRightOf",
        "android:layout_toStartOf", "android:layout_toEndOf", "android:layout_alignTop", "android:layout_alignBottom",
        "android:layout_alignLeft", "android:layout_alignRight", "android:layout_alignStart", "android:layout_alignEnd",
        "android:layout_alignBaseline", "android:layout_alignParentTop", "android:layout_alignParentBottom",
        "android:layout_alignParentLeft", "android:layout_alignParentRight", "android:layout_alignParentStart",
        "android:layout_alignParentEnd", "android:layout_centerInParent", "android:layout_centerHorizontal",
        "android:layout_centerVertical", "android:layout_alignWithParentIfMissing"
    };

    private static boolean isPositionKey(String key) {
        if (key == null) return false;
        if (key.startsWith("app:layout_constraint") || key.startsWith("app:layout_goneMargin")
                || key.startsWith("app:layout_editor") || key.startsWith("tools:layout_editor")
                || key.startsWith("app:layout_constrained")) {
            return true;
        }
        for (int i = 0; i < RELATIVE_KEYS.length; i++) {
            if (RELATIVE_KEYS[i].equals(key)) return true;
        }
        return false;
    }

    /** Removes Relative + Constraint attributes (they mean nothing in another parent). Persists the bean. */
    public static void clearPositionAttrs(ViewBean bean) {
        if (bean == null) return;
        // Leftovers of a free drop (margins + TOP|LEFT gravity written by placeOnDrop) mean nothing in
        // a flow / wrapper parent and make the widget "fly" away from where it was released.
        if (bean.layout != null && bean.layout.layoutGravity == (Gravity.TOP | Gravity.LEFT)) {
            bean.layout.layoutGravity = 0;
            bean.layout.marginLeft = 0;
            bean.layout.marginTop = 0;
        }
        try {
            ViewAttrs.hydrate(bean);
            if (bean.attrs == null || bean.attrs.isEmpty()) return;
            List<String> remove = new ArrayList<String>();
            for (String key : bean.attrs.keySet()) {
                if (isPositionKey(key)) remove.add(key);
            }
            if (remove.isEmpty()) return;
            for (int i = 0; i < remove.size(); i++) bean.attrs.remove(remove.get(i));
            ViewAttrs.persist(bean);
        } catch (Throwable ignored) {}
    }

    /**
     * Called when a widget is dropped into a container. screenLeft/Top = screen position of the widget's
     * top-left corner. Writes margins + the attributes that pin it to the parent's top-left, like the
     * Android Studio designer does.
     */
    public static void placeOnDrop(Context ctx, float scale, ViewBean bean, ViewBean parentBean,
                                   ViewGroup container, float screenLeft, float screenTop) {
        if (bean == null || container == null) return;
        int kind = parentBean != null ? kindOfBeanType(parentBean.type) : kindFor(container, -1);
        if (!FREE_POSITION_ENABLED) {
            // Sketchware Pro style: no free x/y. But the widget must not land with NO position
            // either — give it the attributes its parent understands (below the previous
            // sibling), so it places itself with no dragging and no attribute typing.
            if (bean.layout != null && bean.layout.layoutGravity == (Gravity.TOP | Gravity.LEFT)) {
                bean.layout.layoutGravity = 0;
                bean.layout.marginLeft = 0;
                bean.layout.marginTop = 0;
            }
            autoPositionOnDrop(bean, parentBean, container);
            return;
        }
        clearPositionAttrs(bean);
        if (kind == K_NONE || kind == K_ROW || kind == K_COORD || kind == K_TOOLBAR) return;

        int[] loc = new int[2];
        container.getLocationOnScreen(loc);
        if (scale <= 0f) scale = 1f;
        float density = ctx.getResources().getDisplayMetrics().density;
        float localX = (screenLeft - loc[0]) / scale - container.getPaddingLeft();
        float localY = (screenTop - loc[1]) / scale - container.getPaddingTop();
        int dpX = Math.max(0, Math.round(localX / density));
        int dpY = Math.max(0, Math.round(localY / density));

        bean.layout.marginLeft = dpX;
        bean.layout.marginTop = dpY;

        if (kind == K_FRAME) {
            bean.layout.layoutGravity = Gravity.TOP | Gravity.LEFT;
        } else if (kind == K_REL) {
            ViewAttrs.set(bean, "android:layout_alignParentLeft", "true");
            ViewAttrs.set(bean, "android:layout_alignParentTop", "true");
        } else if (kind == K_CON) {
            ViewAttrs.set(bean, "app:layout_constraintLeft_toLeftOf", "parent");
            ViewAttrs.set(bean, "app:layout_constraintTop_toTopOf", "parent");
        }
    }

    /**
     * Writes the position attributes the parent understands for a freshly dropped widget, using the
     * sibling above it as the anchor. Same rules as the "Auto position" action
     * ({@link LayoutOps#autoPositionAttrs}).
     */
    public static void autoPositionOnDrop(ViewBean bean, ViewBean parentBean, ViewGroup container) {
        if (bean == null) return;
        try {
            int parentType = parentBean != null ? parentBean.type : 0;
            String prevId = previousSiblingId(container, bean.id);
            LayoutOps.autoPositionAttrs(bean, parentType, prevId, new LayoutOps.AttrWriter() {
                public void set(ViewBean target, String key, String value) {
                    ViewAttrs.set(target, key, value);
                }
            });
            ViewAttrs.persist(bean);
        } catch (Throwable ignored) {
        }
    }

    /** The child above {@code id} in the container (used as the "below this one" anchor). */
    private static String previousSiblingId(ViewGroup container, String id) {
        if (container == null || id == null) return null;
        String prev = null;
        for (int i = 0; i < container.getChildCount(); i++) {
            View child = container.getChildAt(i);
            if (child == null) continue;
            Object tag = child.getTag();
            if (tag instanceof String) {
                if (id.equals(tag)) return prev;
                prev = (String) tag;
            }
        }
        return null;
    }

    // ------------------------------------------------------------------ drag preview (ghost box)

    /** Kind used for the preview box: only parents where the position is free. */
    public static int previewKind(ViewGroup parent) {
        if (!FREE_POSITION_ENABLED) return K_NONE;
        return kindFor(parent, -1);
    }

    public static ViewGroup.LayoutParams previewParams(int kind, int w, int h, int leftPx, int topPx) {
        if (kind == K_ROW) {
            // TableRow accepts nothing else
            return new TableRow.LayoutParams(w, h);
        }
        if (kind == K_COORD) {
            return new CoordinatorLayout.LayoutParams(w, h);
        }
        if (kind == K_TOOLBAR) {
            return new Toolbar.LayoutParams(w, h);
        }
        if (kind == K_CON) {
            ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(w, h);
            lp.leftToLeft = ConstraintLayout.LayoutParams.PARENT_ID;
            lp.topToTop = ConstraintLayout.LayoutParams.PARENT_ID;
            lp.leftMargin = leftPx;
            lp.topMargin = topPx;
            return lp;
        }
        if (kind == K_REL) {
            RelativeLayout.LayoutParams lp = new RelativeLayout.LayoutParams(w, h);
            lp.leftMargin = leftPx;
            lp.topMargin = topPx;
            return lp;
        }
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(w, h);
        lp.gravity = Gravity.TOP | Gravity.LEFT;
        lp.leftMargin = leftPx;
        lp.topMargin = topPx;
        return lp;
    }

    /** Moves the ghost box so its top-left follows the dragged widget. */
    public static void movePreview(View preview, ViewGroup container, float scale,
                                   float screenLeft, float screenTop, int w, int h) {
        int kind = previewKind(container);
        if (kind == K_NONE || preview == null) return;
        int[] loc = new int[2];
        container.getLocationOnScreen(loc);
        if (scale <= 0f) scale = 1f;
        int left = Math.max(0, Math.round((screenLeft - loc[0]) / scale - container.getPaddingLeft()));
        int top = Math.max(0, Math.round((screenTop - loc[1]) / scale - container.getPaddingTop()));
        ViewGroup.LayoutParams cur = preview.getLayoutParams();
        if (cur instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams m = (ViewGroup.MarginLayoutParams) cur;
            if (m.leftMargin == left && m.topMargin == top) return;
        }
        preview.setLayoutParams(previewParams(kind, w, h, left, top));
    }

    private PositionalLayout() {}
}
