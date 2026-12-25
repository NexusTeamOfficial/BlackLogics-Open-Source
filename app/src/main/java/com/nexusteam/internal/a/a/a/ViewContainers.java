package com.nexusteam.internal;

import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;

import androidx.constraintlayout.widget.ConstraintLayout;

import com.nexusteam.internal.beans.ViewBean;

/**
 * Shared helpers for every design-time container widget (Frame, Relative, Card,
 * MaterialCard, Constraint, NestedScroll, SwipeRefresh, TextInputLayout, RadioGroup, TableRow).
 *
 * Ports Sketchware-Pro ItemView.addViewWithGoneOffset() and the container checks that
 * ViewPane uses while registering drop targets. Java 7 compatible.
 */
public final class ViewContainers {

    private static final String TAG = "ViewContainers";

    private ViewContainers() {}

    // ------------------------------------------------------------------
    // Insert index (fixes IndexOutOfBounds / wrong slot when a GONE child exists)
    // ------------------------------------------------------------------

    /**
     * @return index to pass to super.addView(child, index); -1 means "append".
     *
     * Old widget code returned index + 1 even when that was > childCount, which makes
     * ViewGroup.addInArray() throw IndexOutOfBoundsException. This is the SW Pro fix.
     */
    public static int resolveInsertIndex(ViewGroup parent, int index) {
        int count = parent.getChildCount();
        if (index < 0 || index >= count) {
            return -1;
        }
        int goneIndex = -1;
        for (int i = 0; i < count; i++) {
            if (parent.getChildAt(i).getVisibility() == View.GONE) {
                goneIndex = i;
                break;
            }
        }
        if (goneIndex >= 0 && index >= goneIndex) {
            int target = index + 1;
            return target >= count ? -1 : target;
        }
        return index;
    }

    // ------------------------------------------------------------------
    // reindex / scroll helpers (hr.a() and hr.setChildScrollEnabled())
    // ------------------------------------------------------------------

    /** Writes ViewBean.index = position among hq children (same as stock hy/ii). */
    public static void reindex(ViewGroup parent) {
        int index = 0;
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            if (child instanceof hq) {
                ViewBean bean = ((hq) child).getBean();
                if (bean != null) {
                    bean.index = index;
                    index++;
                }
            }
        }
    }

    public static void setChildScrollEnabled(ViewGroup parent, boolean enabled) {
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            if (child instanceof hr) {
                ((hr) child).setChildScrollEnabled(enabled);
            }
            if (child instanceof hy) {
                ((hy) child).setScrollEnabled(enabled);
            }
            if (child instanceof ii) {
                ((ii) child).setScrollEnabled(enabled);
            }
        }
    }

    // ------------------------------------------------------------------
    // Container detection — use these in ViewPane instead of instanceof chains
    // ------------------------------------------------------------------

    /** True for every design-time view that can hold dropped children. */
    public static boolean isContainer(View view) {
        return view instanceof ViewGroup && view instanceof hq && view instanceof hr;
    }

    /**
     * Content containers accept only their own kind of child — a ChipGroup takes chips, a
     * MaterialButtonToggleGroup / SegmentedButton takes MaterialButtons (it throws for anything
     * else at runtime), a TextInputLayout takes an EditText. Everything else takes anything.
     *
     * @param parentType ViewBean type of the container
     * @param childType  ViewBean type of the widget being dropped
     */
    public static boolean allowedChild(int parentType, int childType) {
        if (childType < 0) return true;
        switch (parentType) {
            case 34:   // ChipGroup
                return childType == 33 || childType == 63 || childType == 64 || childType == 65;
            case 202:  // MaterialButtonToggleGroup
            case 203:  // SegmentedButton
                return childType == 29;                 // MaterialButton only
            case 31:   // TextInputLayout
            case 68:   // TextInputLayout (legacy number)
                return childType == 5 || childType == 32 || childType == 69 || childType == 94
                        || childType == 26 || childType == 110 || childType == 214
                        || childType == 223 || childType == 224;
            // ---- real behaviour per widget (v35) -------------------------------------------
            // These are real ViewGroups, but in Android they hold ONE kind of child. Accepting
            // every widget made the canvas nest everything into everything ("sab widgets ek ke
            // ander ek drop ho rahe hain"), and the generated XML was invalid.
            case 55:   // CollapsingToolbarLayout -> its toolbar (that is all it is for)
                return childType == 58 || childType == 230 || childType == 89;
            case 207:  // AppBarLayout
            case 104:  // AppBarLayout (legacy number)
                return childType == 58 || childType == 230 || childType == 89   // toolbar
                        || childType == 55                                      // collapsing toolbar
                        || childType == 76 || childType == 36;                  // tab layout
            case 58:   // MaterialToolbar
            case 230:  // Toolbar
            case 89:   // Toolbar (legacy)
            case 66:   // BottomAppBar — hosts a FAB / menu, not free content
            case 48:   // NavigationView — menu driven
            case 209:  // NavigationRailView — menu driven
                return false;
            default:
                return true;
        }
    }

    /**
     * ViewBean parent type for a container view (0 linear, 1 relative, 42 card,
     * 43 constraint, 50 frame ...). Prefer the bean's own type; fall back to class checks.
     */
    public static int parentTypeOf(View parent, int defaultType) {
        if (parent instanceof hq) {
            ViewBean bean = ((hq) parent).getBean();
            if (bean != null) {
                return bean.type;
            }
        }
        if (parent instanceof ConstraintLayout) return 43;
        if (parent instanceof RelativeLayout) return 1;
        if (parent instanceof android.widget.LinearLayout) return 0;
        return defaultType;
    }

    // ------------------------------------------------------------------
    // After a child was dropped / reloaded into a container
    // ------------------------------------------------------------------

    /**
     * Gives the child LayoutParams that match this container (margins, size, layout_gravity,
     * relative / constraint rules) and refreshes siblings whose rules reference it.
     */
    public static void onChildAdded(ViewGroup parent, View child) {
        if (!(child instanceof hq)) return;
        ViewBean bean = ((hq) child).getBean();
        if (bean == null) return;
        try {
            ViewLayoutHelper.apply(child, bean, parent);
            if (parent instanceof RelativeLayout) {
                ViewLayoutHelper.refreshRelativeChildren(parent);
            } else if (parent instanceof ConstraintLayout) {
                ViewLayoutHelper.refreshConstraintChildren(parent);
            }
        } catch (RuntimeException e) {
            // never crash the editor because of a bad rule
            Log.e(TAG, "onChildAdded failed for " + bean.id, e);
        }
    }

    // ------------------------------------------------------------------
    // LayoutParams of a dropped / reloaded child
    // ------------------------------------------------------------------

    /**
     * Gives the child LayoutParams of the class its new parent measures with.
     *
     * <p>ViewGroup.addView(child, index) keeps the child's existing params, so a widget that comes
     * from a LinearLayout arrives in a FrameLayout / TextInputLayout / CardView still carrying
     * LinearLayout.LayoutParams and the next measure pass dies with
     * "LinearLayout$LayoutParams cannot be cast to FrameLayout$LayoutParams"
     * (TextInputLayout.onMeasure -> FrameLayout.onMeasure). Called by every container widget
     * before addView, so no add path (drop, reload, palette insert) can leave stale params.</p>
     */
    public static void fixParams(ViewGroup parent, View child) {
        if (parent == null || child == null) return;
        try {
            ViewGroup.LayoutParams old = child.getLayoutParams();
            if (old == null) return;
            ViewGroup.LayoutParams wanted = paramsFor(parent, old);
            if (wanted != null && wanted.getClass() != old.getClass()) {
                child.setLayoutParams(wanted);
            }
        } catch (Throwable ignore) {
            // a params fix must never crash the editor
        }
    }

    /**
     * @return LayoutParams of the class {@code parent} accepts, sized / spaced like {@code like};
     *         null for a plain ViewGroup (it takes anything).
     */
    public static ViewGroup.LayoutParams paramsFor(ViewGroup parent, ViewGroup.LayoutParams like) {
        int w = like == null ? -2 : like.width;
        int h = like == null ? -2 : like.height;
        ViewGroup.MarginLayoutParams out;
        if (parent instanceof android.widget.TableRow) {
            android.widget.TableRow.LayoutParams p = new android.widget.TableRow.LayoutParams(w, h);
            p.weight = weightOf(like);
            p.gravity = gravityOf(like);
            out = p;
        } else if (parent instanceof com.google.android.material.appbar.AppBarLayout) {
            com.google.android.material.appbar.AppBarLayout.LayoutParams p =
                    new com.google.android.material.appbar.AppBarLayout.LayoutParams(w, h);
            p.gravity = gravityOf(like);
            out = p;
        } else if (parent instanceof com.google.android.material.appbar.CollapsingToolbarLayout) {
            com.google.android.material.appbar.CollapsingToolbarLayout.LayoutParams p =
                    new com.google.android.material.appbar.CollapsingToolbarLayout.LayoutParams(w, h);
            p.gravity = gravityOf(like);
            out = p;
        } else if (parent instanceof androidx.coordinatorlayout.widget.CoordinatorLayout) {
            androidx.coordinatorlayout.widget.CoordinatorLayout.LayoutParams p =
                    new androidx.coordinatorlayout.widget.CoordinatorLayout.LayoutParams(w, h);
            p.gravity = gravityOf(like);
            out = p;
        } else if (parent instanceof androidx.appcompat.widget.Toolbar) {
            androidx.appcompat.widget.Toolbar.LayoutParams p =
                    new androidx.appcompat.widget.Toolbar.LayoutParams(w, h);
            p.gravity = gravityOf(like);
            out = p;
        } else if (parent instanceof androidx.drawerlayout.widget.DrawerLayout) {
            androidx.drawerlayout.widget.DrawerLayout.LayoutParams p =
                    new androidx.drawerlayout.widget.DrawerLayout.LayoutParams(w, h);
            p.gravity = gravityOf(like);
            out = p;
        } else if (parent instanceof androidx.appcompat.widget.LinearLayoutCompat) {
            androidx.appcompat.widget.LinearLayoutCompat.LayoutParams p =
                    new androidx.appcompat.widget.LinearLayoutCompat.LayoutParams(w, h);
            p.weight = weightOf(like);
            p.gravity = gravityOf(like);
            out = p;
        } else if (parent instanceof ConstraintLayout) {
            out = new ConstraintLayout.LayoutParams(w, h);
        } else if (parent instanceof RelativeLayout) {
            out = new RelativeLayout.LayoutParams(w, h);
        } else if (parent instanceof com.google.android.material.textfield.TextInputLayout) {
            // TextInputLayout ka child inputFrame (FrameLayout) me rehta hai — LinearLayout params crash karte hain
            android.widget.FrameLayout.LayoutParams p =
                    new android.widget.FrameLayout.LayoutParams(w, h);
            p.gravity = gravityOf(like);
            out = p;
        } else if (parent instanceof android.widget.LinearLayout) {
            android.widget.LinearLayout.LayoutParams p =
                    new android.widget.LinearLayout.LayoutParams(w, h);
            p.weight = weightOf(like);
            p.gravity = gravityOf(like);
            out = p;
        } else if (parent instanceof android.widget.FrameLayout) {
            android.widget.FrameLayout.LayoutParams p =
                    new android.widget.FrameLayout.LayoutParams(w, h);
            p.gravity = gravityOf(like);
            out = p;
        } else {
            return null;
        }
        if (like instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) like;
            out.setMargins(margins.leftMargin, margins.topMargin, margins.rightMargin, margins.bottomMargin);
        }
        return out;
    }

    private static float weightOf(ViewGroup.LayoutParams lp) {
        if (lp instanceof android.widget.LinearLayout.LayoutParams) {
            return ((android.widget.LinearLayout.LayoutParams) lp).weight;
        }
        if (lp instanceof androidx.appcompat.widget.LinearLayoutCompat.LayoutParams) {
            return ((androidx.appcompat.widget.LinearLayoutCompat.LayoutParams) lp).weight;
        }
        if (lp instanceof android.widget.TableRow.LayoutParams) {
            return ((android.widget.TableRow.LayoutParams) lp).weight;
        }
        return 0f;
    }

    private static int gravityOf(ViewGroup.LayoutParams lp) {
        if (lp instanceof android.widget.FrameLayout.LayoutParams) {
            return ((android.widget.FrameLayout.LayoutParams) lp).gravity;
        }
        if (lp instanceof android.widget.LinearLayout.LayoutParams) {
            return ((android.widget.LinearLayout.LayoutParams) lp).gravity;
        }
        if (lp instanceof androidx.appcompat.widget.LinearLayoutCompat.LayoutParams) {
            return ((androidx.appcompat.widget.LinearLayoutCompat.LayoutParams) lp).gravity;
        }
        if (lp instanceof android.widget.TableRow.LayoutParams) {
            return ((android.widget.TableRow.LayoutParams) lp).gravity;
        }
        if (lp instanceof androidx.drawerlayout.widget.DrawerLayout.LayoutParams) {
            return ((androidx.drawerlayout.widget.DrawerLayout.LayoutParams) lp).gravity;
        }
        return android.view.Gravity.NO_GRAVITY;
    }
}
