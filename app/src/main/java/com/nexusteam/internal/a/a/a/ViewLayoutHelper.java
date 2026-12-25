package com.nexusteam.internal;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TableRow;

import androidx.appcompat.widget.LinearLayoutCompat;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.CollapsingToolbarLayout;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.coordinatorlayout.widget.CoordinatorLayout;

import com.nexusteam.internal.beans.ViewBean;

import java.util.Map;

/**
 * Real design-time LayoutParams application.
 *
 * Source of truth: Sketchware-Pro ViewPane.updateLayout() + updateRelative().
 * Adapted to BlackLogics: ViewBean.layout (LayoutBean) + ViewAttrs inject/attrs.
 *
 * Call after:
 *   - child is added under Relative / Frame / Constraint / Linear
 *   - any property change that touches size / margin / gravity / inject rules
 *   - XML reload
 */
public final class ViewLayoutHelper {

    private ViewLayoutHelper() {}

    private static final int KIND_LINEAR = 1;
    private static final int KIND_RELATIVE = 2;
    private static final int KIND_FRAME = 3;
    private static final int KIND_CONSTRAINT = 4;
    private static final int KIND_ROW = 5;   // TableRow — needs TableRow.LayoutParams
    private static final int KIND_APPBAR = 6;       // AppBarLayout
    private static final int KIND_COLLAPSING = 7;   // CollapsingToolbarLayout
    // These two used to share a value with the constants above (COORD == APPBAR, TOOLBAR ==
    // COLLAPSING), so a CollapsingToolbarLayout child got Toolbar.LayoutParams and
    // CollapsingToolbarLayout.onMeasure() crashed with
    // "Toolbar$LayoutParams cannot be cast to FrameLayout$LayoutParams".
    private static final int KIND_COORD = 8;        // CoordinatorLayout
    private static final int KIND_TOOLBAR = 9;      // Toolbar / BottomAppBar
    private static final int KIND_DRAWER = 10;      // DrawerLayout (casts children to its params)
    private static final int KIND_LLCOMPAT = 11;    // androidx LinearLayoutCompat (own params)

    // -------------------------------------------------------------------------
    // Public API
    // -------------------------------------------------------------------------

    /** Apply LayoutParams using the child's current parent. */
    public static void apply(View child, ViewBean bean) {
        if (child == null || bean == null) return;
        ViewGroup parent = (ViewGroup) child.getParent();
        if (parent == null) return;
        apply(child, bean, parent);
    }

    /** Apply LayoutParams when parent is known (call after addView). */
    public static void apply(View child, ViewBean bean, ViewGroup parent) {
        if (child == null || bean == null || parent == null) return;

        // SP: every view must have a stable android:id before relative/constraint rules resolve
        if (bean.id != null && bean.id.length() > 0) {
            int sid = com.nexusteam.internal.editor.view.PositionalLayout.idFor(bean.id);
            child.setId(sid);
            if (child.getTag() == null) child.setTag(bean.id);
        }

        Context ctx = child.getContext();
        int width = sizePx(ctx, bean.layout.width);
        int height = sizePx(ctx, bean.layout.height);
        int ml = dp(ctx, bean.layout.marginLeft);
        int mt = dp(ctx, bean.layout.marginTop);
        int mr = dp(ctx, bean.layout.marginRight);
        int mb = dp(ctx, bean.layout.marginBottom);

        int kind = resolveParentKind(parent, bean.parentType);

        if (kind == KIND_COORD) {
            CoordinatorLayout.LayoutParams lp = new CoordinatorLayout.LayoutParams(width, height);
            lp.setMargins(ml, mt, mr, mb);
            if (bean.layout.layoutGravity != 0) lp.gravity = bean.layout.layoutGravity;
            child.setLayoutParams(lp);
        } else if (kind == KIND_APPBAR) {
            // AppBarLayout only accepts its own params (scroll flags live there)
            AppBarLayout.LayoutParams lp = new AppBarLayout.LayoutParams(width, height);
            lp.setMargins(ml, mt, mr, mb);
            if (bean.layout.layoutGravity != 0) lp.gravity = bean.layout.layoutGravity;
            child.setLayoutParams(lp);
        } else if (kind == KIND_COLLAPSING) {
            // CollapsingToolbarLayout.onMeasure casts children to FrameLayout.LayoutParams and
            // onLayout to its own LayoutParams — Toolbar params crash it (see the constants above)
            CollapsingToolbarLayout.LayoutParams lp =
                    new CollapsingToolbarLayout.LayoutParams(width, height);
            lp.setMargins(ml, mt, mr, mb);
            if (bean.layout.layoutGravity != 0) lp.gravity = bean.layout.layoutGravity;
            child.setLayoutParams(lp);
        } else if (kind == KIND_DRAWER) {
            DrawerLayout.LayoutParams lp = new DrawerLayout.LayoutParams(width, height);
            lp.setMargins(ml, mt, mr, mb);
            if (bean.layout.layoutGravity != 0) lp.gravity = bean.layout.layoutGravity;
            child.setLayoutParams(lp);
        } else if (kind == KIND_LLCOMPAT) {
            LinearLayoutCompat.LayoutParams lp = new LinearLayoutCompat.LayoutParams(width, height);
            lp.setMargins(ml, mt, mr, mb);
            if (bean.layout.layoutGravity != 0) lp.gravity = bean.layout.layoutGravity;
            lp.weight = bean.layout.weight;
            child.setLayoutParams(lp);
        } else if (kind == KIND_TOOLBAR) {
            Toolbar.LayoutParams lp = new Toolbar.LayoutParams(width, height);
            lp.setMargins(ml, mt, mr, mb);
            if (bean.layout.layoutGravity != 0) lp.gravity = bean.layout.layoutGravity;
            child.setLayoutParams(lp);
        } else if (kind == KIND_ROW) {
            TableRow.LayoutParams lp = new TableRow.LayoutParams(width, height);
            lp.setMargins(ml, mt, mr, mb);
            if (bean.layout.layoutGravity != 0) {
                lp.gravity = bean.layout.layoutGravity;
            }
            lp.weight = bean.layout.weight;
            child.setLayoutParams(lp);
        } else if (kind == KIND_LINEAR) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(width, height);
            lp.setMargins(ml, mt, mr, mb);
            if (bean.layout.layoutGravity != 0) {
                lp.gravity = bean.layout.layoutGravity;
            }
            // android:layout_gravity as an ATTRIBUTE used to be read only for FrameLayout
            // children, so the same attribute did nothing inside a LinearLayout.
            int g = attrGravity(bean);
            if (g != 0) lp.gravity = g;
            lp.weight = bean.layout.weight;
            child.setLayoutParams(lp);
        } else if (kind == KIND_RELATIVE) {
            RelativeLayout.LayoutParams lp = new RelativeLayout.LayoutParams(width, height);
            lp.setMargins(ml, mt, mr, mb);
            child.setLayoutParams(lp);
            applyRelativeRules(child, bean);
        } else if (kind == KIND_CONSTRAINT) {
            ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(width, height);
            lp.setMargins(ml, mt, mr, mb);
            child.setLayoutParams(lp);
            applyConstraintRules(child, bean);
        } else {
            // FrameLayout (and CardView / NestedScroll etc that extend Frame)
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(width, height);
            lp.setMargins(ml, mt, mr, mb);
            if (bean.layout.layoutGravity != 0) {
                lp.gravity = bean.layout.layoutGravity;
            }
            int g = attrGravity(bean);
            if (g != 0) lp.gravity = g;
            child.setLayoutParams(lp);
        }
        // NOTE: do NOT setPadding here — design widgets override setPadding()
        // and treat args as dp (kp.a). Double conversion + re-entrancy risk.
    }

    /** Re-apply every child under a RelativeLayout (needed when sibling rules change). */
    public static void refreshRelativeChildren(ViewGroup relativeParent) {
        if (!(relativeParent instanceof RelativeLayout)) return;
        for (int i = 0; i < relativeParent.getChildCount(); i++) {
            View c = relativeParent.getChildAt(i);
            if (c instanceof hq) {
                ViewBean b = ((hq) c).getBean();
                if (b != null) apply(c, b, relativeParent);
            }
        }
    }

    /** Re-apply every child under a ConstraintLayout. */
    public static void refreshConstraintChildren(ViewGroup constraintParent) {
        if (!(constraintParent instanceof ConstraintLayout)) return;
        for (int i = 0; i < constraintParent.getChildCount(); i++) {
            View c = constraintParent.getChildAt(i);
            if (c instanceof hq) {
                ViewBean b = ((hq) c).getBean();
                if (b != null) apply(c, b, constraintParent);
            }
        }
    }

    // -------------------------------------------------------------------------
    // Parent kind
    // -------------------------------------------------------------------------

    private static int resolveParentKind(ViewGroup parent, int parentTypeFromBean) {
        // TableRow extends LinearLayout: without this check its children get LinearLayout
        // params and the next measure pass crashes.
        if (parent instanceof TableRow) return KIND_ROW;
        if (parent instanceof AppBarLayout) return KIND_APPBAR;
        if (parent instanceof CollapsingToolbarLayout) return KIND_COLLAPSING;
        if (parent instanceof CoordinatorLayout) return KIND_COORD;
        if (parent instanceof Toolbar) return KIND_TOOLBAR;
        if (parent instanceof DrawerLayout) return KIND_DRAWER;
        // LinearLayoutCompat is NOT an android.widget.LinearLayout: it casts children to its own
        // params, so FrameLayout params there crash the next measure pass
        if (parent instanceof LinearLayoutCompat) return KIND_LLCOMPAT;
        if (parent instanceof ConstraintLayout) return KIND_CONSTRAINT;
        if (parent instanceof RelativeLayout) return KIND_RELATIVE;
        // TextInputLayout is a LinearLayout subclass, but Material moves the EditText into its
        // inner inputFrame (a FrameLayout). LinearLayout params on that child crash onMeasure:
        // ClassCastException: LinearLayout$LayoutParams cannot be cast to FrameLayout$LayoutParams
        if (parent instanceof com.google.android.material.textfield.TextInputLayout) return KIND_FRAME;
        if (parent instanceof LinearLayout) return KIND_LINEAR;
        if (parent instanceof FrameLayout) return KIND_FRAME;

        // ViewBeanXmlRegistry type numbers (only when the real parent is unknown)
        if (parentTypeFromBean == 109) return KIND_ROW;
        if (parentTypeFromBean == 0) return KIND_LINEAR;
        if (parentTypeFromBean == 1) return KIND_RELATIVE;
        if (parentTypeFromBean == 43) return KIND_CONSTRAINT;
        if (parentTypeFromBean == 50) return KIND_FRAME;
        return KIND_FRAME;
    }

    // -------------------------------------------------------------------------
    // Relative rules — port of Sketchware-Pro ViewPane.updateRelative()
    // -------------------------------------------------------------------------

    private static void applyRelativeRules(View view, ViewBean bean) {
        ViewGroup.LayoutParams raw = view.getLayoutParams();
        if (!(raw instanceof RelativeLayout.LayoutParams)) return;
        RelativeLayout.LayoutParams lp = (RelativeLayout.LayoutParams) raw;

        // 1) legacy layoutGravity bit flags → parent rules
        int lg = bean.layout.layoutGravity;
        if (lg != 0) {
            if ((lg & Gravity.LEFT) == Gravity.LEFT) lp.addRule(RelativeLayout.ALIGN_PARENT_LEFT);
            if ((lg & Gravity.TOP) == Gravity.TOP) lp.addRule(RelativeLayout.ALIGN_PARENT_TOP);
            if ((lg & Gravity.RIGHT) == Gravity.RIGHT) lp.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
            if ((lg & Gravity.BOTTOM) == Gravity.BOTTOM) lp.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
            if ((lg & Gravity.CENTER_HORIZONTAL) == Gravity.CENTER_HORIZONTAL)
                lp.addRule(RelativeLayout.CENTER_HORIZONTAL);
            if ((lg & Gravity.CENTER_VERTICAL) == Gravity.CENTER_VERTICAL)
                lp.addRule(RelativeLayout.CENTER_VERTICAL);
            if ((lg & Gravity.CENTER) == Gravity.CENTER)
                lp.addRule(RelativeLayout.CENTER_IN_PARENT);
        }

        // 2) inject boolean parent rules
        if (isTrue(bean, "android:layout_centerInParent", "layout_centerInParent"))
            lp.addRule(RelativeLayout.CENTER_IN_PARENT);
        if (isTrue(bean, "android:layout_centerHorizontal", "layout_centerHorizontal"))
            lp.addRule(RelativeLayout.CENTER_HORIZONTAL);
        if (isTrue(bean, "android:layout_centerVertical", "layout_centerVertical"))
            lp.addRule(RelativeLayout.CENTER_VERTICAL);

        if (isTrue(bean, "android:layout_alignParentTop", "layout_alignParentTop"))
            lp.addRule(RelativeLayout.ALIGN_PARENT_TOP);
        if (isTrue(bean, "android:layout_alignParentBottom", "layout_alignParentBottom"))
            lp.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        if (isTrue(bean, "android:layout_alignParentLeft", "layout_alignParentLeft"))
            lp.addRule(RelativeLayout.ALIGN_PARENT_LEFT);
        if (isTrue(bean, "android:layout_alignParentRight", "layout_alignParentRight"))
            lp.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
        if (isTrue(bean, "android:layout_alignParentStart", "layout_alignParentStart"))
            lp.addRule(RelativeLayout.ALIGN_PARENT_START);
        if (isTrue(bean, "android:layout_alignParentEnd", "layout_alignParentEnd"))
            lp.addRule(RelativeLayout.ALIGN_PARENT_END);

        // 3) id-based rules (sibling references)
        ViewGroup parent = (ViewGroup) view.getParent();
        resolveIdRule(lp, parent, bean, RelativeLayout.ALIGN_START, "android:layout_alignStart", "layout_alignStart");
        resolveIdRule(lp, parent, bean, RelativeLayout.ALIGN_END, "android:layout_alignEnd", "layout_alignEnd");
        resolveIdRule(lp, parent, bean, RelativeLayout.ALIGN_LEFT, "android:layout_alignLeft", "layout_alignLeft");
        resolveIdRule(lp, parent, bean, RelativeLayout.ALIGN_RIGHT, "android:layout_alignRight", "layout_alignRight");
        resolveIdRule(lp, parent, bean, RelativeLayout.ALIGN_TOP, "android:layout_alignTop", "layout_alignTop");
        resolveIdRule(lp, parent, bean, RelativeLayout.ALIGN_BOTTOM, "android:layout_alignBottom", "layout_alignBottom");
        resolveIdRule(lp, parent, bean, RelativeLayout.ALIGN_BASELINE, "android:layout_alignBaseline", "layout_alignBaseline");
        resolveIdRule(lp, parent, bean, RelativeLayout.ABOVE, "android:layout_above", "layout_above");
        resolveIdRule(lp, parent, bean, RelativeLayout.BELOW, "android:layout_below", "layout_below");
        resolveIdRule(lp, parent, bean, RelativeLayout.LEFT_OF, "android:layout_toLeftOf", "layout_toLeftOf");
        resolveIdRule(lp, parent, bean, RelativeLayout.RIGHT_OF, "android:layout_toRightOf", "layout_toRightOf");
        resolveIdRule(lp, parent, bean, RelativeLayout.START_OF, "android:layout_toStartOf", "layout_toStartOf");
        resolveIdRule(lp, parent, bean, RelativeLayout.END_OF, "android:layout_toEndOf", "layout_toEndOf");

        view.setLayoutParams(lp);
    }

    private static void resolveIdRule(RelativeLayout.LayoutParams lp, ViewGroup parent,
                                      ViewBean bean, int rule, String key1, String key2) {
        String val = attr(bean, key1);
        if (val.length() == 0) val = attr(bean, key2);
        if (val.length() == 0) return;
        String idName = stripId(val);
        if (idName.length() == 0) return;

        // SP-style: stable numeric id from bean id string (same as PositionalLayout.idFor)
        // Always add the rule even if sibling is not yet attached — RelativeLayout resolves by id.
        int tid = com.nexusteam.internal.editor.view.PositionalLayout.idFor(idName);

        // Keep sibling view's android id in sync so layout can resolve the reference
        View target = findSibling(parent, idName);
        if (target != null) {
            target.setId(tid);
        }
        lp.addRule(rule, tid);
    }

    /** Find child by tag under parent; also search one level up (root) like SP rootLayout.findViewWithTag. */
    private static View findSibling(ViewGroup parent, String idName) {
        if (parent == null || idName == null) return null;
        View t = parent.findViewWithTag(idName);
        if (t != null) return t;
        // search from root of this hierarchy
        View root = parent;
        while (root.getParent() instanceof ViewGroup) {
            root = (View) root.getParent();
            if (root.getParent() == null || root.getParent() instanceof android.view.ViewParent
                    && !(root.getParent() instanceof ViewGroup)) break;
        }
        if (root instanceof ViewGroup) {
            t = ((ViewGroup) root).findViewWithTag(idName);
            if (t != null) return t;
        }
        return null;
    }

    // -------------------------------------------------------------------------
    // Constraint rules
    // -------------------------------------------------------------------------

    private static void applyConstraintRules(View view, ViewBean bean) {
        ViewGroup.LayoutParams raw = view.getLayoutParams();
        if (!(raw instanceof ConstraintLayout.LayoutParams)) return;
        ConstraintLayout.LayoutParams lp = (ConstraintLayout.LayoutParams) raw;
        ViewGroup parent = (ViewGroup) view.getParent();

        applyConstraintSide(lp, parent, bean, "app:layout_constraintTop_toTopOf", SIDE_TOP, ANCHOR_TOP);
        applyConstraintSide(lp, parent, bean, "app:layout_constraintTop_toBottomOf", SIDE_TOP, ANCHOR_BOTTOM);
        applyConstraintSide(lp, parent, bean, "app:layout_constraintBottom_toBottomOf", SIDE_BOTTOM, ANCHOR_BOTTOM);
        applyConstraintSide(lp, parent, bean, "app:layout_constraintBottom_toTopOf", SIDE_BOTTOM, ANCHOR_TOP);
        applyConstraintSide(lp, parent, bean, "app:layout_constraintStart_toStartOf", SIDE_START, ANCHOR_START);
        applyConstraintSide(lp, parent, bean, "app:layout_constraintStart_toEndOf", SIDE_START, ANCHOR_END);
        applyConstraintSide(lp, parent, bean, "app:layout_constraintEnd_toEndOf", SIDE_END, ANCHOR_END);
        applyConstraintSide(lp, parent, bean, "app:layout_constraintEnd_toStartOf", SIDE_END, ANCHOR_START);
        applyConstraintSide(lp, parent, bean, "app:layout_constraintLeft_toLeftOf", SIDE_LEFT, ANCHOR_LEFT);
        applyConstraintSide(lp, parent, bean, "app:layout_constraintLeft_toRightOf", SIDE_LEFT, ANCHOR_RIGHT);
        applyConstraintSide(lp, parent, bean, "app:layout_constraintRight_toRightOf", SIDE_RIGHT, ANCHOR_RIGHT);
        applyConstraintSide(lp, parent, bean, "app:layout_constraintRight_toLeftOf", SIDE_RIGHT, ANCHOR_LEFT);

        // without app: prefix
        applyConstraintSide(lp, parent, bean, "layout_constraintTop_toTopOf", SIDE_TOP, ANCHOR_TOP);
        applyConstraintSide(lp, parent, bean, "layout_constraintBottom_toBottomOf", SIDE_BOTTOM, ANCHOR_BOTTOM);
        applyConstraintSide(lp, parent, bean, "layout_constraintStart_toStartOf", SIDE_START, ANCHOR_START);
        applyConstraintSide(lp, parent, bean, "layout_constraintEnd_toEndOf", SIDE_END, ANCHOR_END);

        String hBias = attr(bean, "app:layout_constraintHorizontal_bias");
        if (hBias.length() == 0) hBias = attr(bean, "layout_constraintHorizontal_bias");
        if (hBias.length() > 0) {
            try { lp.horizontalBias = Float.parseFloat(hBias); } catch (Exception ignored) {}
        }
        String vBias = attr(bean, "app:layout_constraintVertical_bias");
        if (vBias.length() == 0) vBias = attr(bean, "layout_constraintVertical_bias");
        if (vBias.length() > 0) {
            try { lp.verticalBias = Float.parseFloat(vBias); } catch (Exception ignored) {}
        }

        view.setLayoutParams(lp);
    }

    private static final int SIDE_TOP = 1, SIDE_BOTTOM = 2, SIDE_START = 3, SIDE_END = 4,
            SIDE_LEFT = 5, SIDE_RIGHT = 6;
    private static final int ANCHOR_TOP = 1, ANCHOR_BOTTOM = 2, ANCHOR_START = 3, ANCHOR_END = 4,
            ANCHOR_LEFT = 5, ANCHOR_RIGHT = 6;

    private static void applyConstraintSide(ConstraintLayout.LayoutParams lp, ViewGroup parent,
                                            ViewBean bean, String key, int side, int anchor) {
        String val = attr(bean, key);
        if (val.length() == 0) return;
        val = val.trim();

        int targetId;
        if ("parent".equalsIgnoreCase(val) || "Parent".equals(val)) {
            targetId = ConstraintLayout.LayoutParams.PARENT_ID;
        } else {
            String idName = stripId(val);
            if (idName.length() == 0) return;
            // Stable id — same as PositionalLayout / ViewPane.setId
            targetId = com.nexusteam.internal.editor.view.PositionalLayout.idFor(idName);
            View target = findSibling(parent, idName);
            if (target != null) {
                target.setId(targetId);
            }
            // still apply even if target not found yet (id will resolve after sibling setId)
        }

        switch (side) {
            case SIDE_TOP:
                if (anchor == ANCHOR_TOP) lp.topToTop = targetId;
                else lp.topToBottom = targetId;
                break;
            case SIDE_BOTTOM:
                if (anchor == ANCHOR_BOTTOM) lp.bottomToBottom = targetId;
                else lp.bottomToTop = targetId;
                break;
            case SIDE_START:
                if (anchor == ANCHOR_START) lp.startToStart = targetId;
                else lp.startToEnd = targetId;
                break;
            case SIDE_END:
                if (anchor == ANCHOR_END) lp.endToEnd = targetId;
                else lp.endToStart = targetId;
                break;
            case SIDE_LEFT:
                if (anchor == ANCHOR_LEFT) lp.leftToLeft = targetId;
                else lp.leftToRight = targetId;
                break;
            case SIDE_RIGHT:
                if (anchor == ANCHOR_RIGHT) lp.rightToRight = targetId;
                else lp.rightToLeft = targetId;
                break;
        }
    }

    // -------------------------------------------------------------------------
    // Attr helpers
    // -------------------------------------------------------------------------

    private static String attr(ViewBean bean, String key) {
        if (bean == null || key == null) return "";
        ViewAttrs.hydrate(bean);
        Map<String, String> map = ViewAttrs.ensureAttrs(bean);
        String v = map.get(key);
        if (v != null && v.length() > 0) return v;
        if (key.contains(":")) {
            String local = key.substring(key.indexOf(':') + 1);
            v = map.get(local);
            if (v != null && v.length() > 0) return v;
        }
        return "";
    }

    private static boolean isTrue(ViewBean bean, String key1, String key2) {
        String v = attr(bean, key1);
        if (v.length() == 0) v = attr(bean, key2);
        return "true".equalsIgnoreCase(v) || "1".equals(v);
    }

    private static String stripId(String val) {
        if (val == null) return "";
        val = val.trim();
        if (val.startsWith("@+id/")) return val.substring(5);
        if (val.startsWith("@id/")) return val.substring(4);
        return val;
    }

    // -------------------------------------------------------------------------
    // Dimension helpers
    // -------------------------------------------------------------------------

    private static int sizePx(Context ctx, int value) {
        // LayoutBean: MATCH_PARENT=-1, WRAP_CONTENT=-2, positive = dp
        if (value <= 0) return value;
        return dp(ctx, value);
    }

    private static int dp(Context ctx, int value) {
        if (value == 0) return 0;
        return (int) kp.a(ctx, (float) value);
    }

    /**
     * android:layout_gravity / layout_gravity attribute as a Gravity int (0 when not set).
     * Every parent branch must honour it, not only FrameLayout.
     */
    private static int attrGravity(ViewBean bean) {
        String g = attr(bean, "android:layout_gravity");
        if (g.length() == 0) g = attr(bean, "layout_gravity");
        if (g.length() == 0) return 0;
        return parseGravity(g);
    }

    private static int parseGravity(String g) {
        if (g == null || g.length() == 0) return 0;
        int result = 0;
        String[] parts = g.toLowerCase().split("\\|");
        for (int i = 0; i < parts.length; i++) {
            String p = parts[i].trim();
            if ("center".equals(p)) result |= Gravity.CENTER;
            else if ("center_horizontal".equals(p) || "centerhorizontal".equals(p))
                result |= Gravity.CENTER_HORIZONTAL;
            else if ("center_vertical".equals(p) || "centervertical".equals(p))
                result |= Gravity.CENTER_VERTICAL;
            else if ("top".equals(p)) result |= Gravity.TOP;
            else if ("bottom".equals(p)) result |= Gravity.BOTTOM;
            else if ("left".equals(p) || "start".equals(p)) result |= Gravity.START;
            else if ("right".equals(p) || "end".equals(p)) result |= Gravity.END;
            else if ("fill".equals(p)) result |= Gravity.FILL;
            else if ("fill_horizontal".equals(p)) result |= Gravity.FILL_HORIZONTAL;
            else if ("fill_vertical".equals(p)) result |= Gravity.FILL_VERTICAL;
        }
        return result;
    }
}
