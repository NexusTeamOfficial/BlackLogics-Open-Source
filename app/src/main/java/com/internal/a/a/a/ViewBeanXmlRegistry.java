package com.nexusteam.internal;

import com.nexusteam.internal.beans.ViewBean;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

/**
 * Single source of truth: ViewBean.type -> XML tag + how that widget is written.
 * Also supplies clean, deduplicated import statements for code generation.
 * Java 7 only. Existing public names preserved.
 */
public final class ViewBeanXmlRegistry {

    public static final String ATTR_TAG = "_tag";

    public static final int C_NONE = 0;
    public static final int C_LINEAR = 1;
    public static final int C_FRAME = 2;
    public static final int C_POSITIONAL = 3;

    public static final int F_TEXT = 1;
    public static final int F_EDIT = 1 << 1;
    public static final int F_PLAIN_TEXT = 1 << 2;
    public static final int F_IMAGE = 1 << 3;
    public static final int F_GRAVITY = 1 << 4;
    public static final int F_CHECKABLE = 1 << 5;
    public static final int F_PROGRESS = 1 << 6;
    public static final int F_PROGRESS_MD = 1 << 7;
    public static final int F_SLIDER = 1 << 8;
    public static final int F_RATING = 1 << 9;
    public static final int F_CARD = 1 << 10;
    public static final int F_LAYOUT_HINT = 1 << 11;
    public static final int F_LISTLIKE = 1 << 12;
    public static final int F_AD = 1 << 13;
    public static final int F_FAB = 1 << 14;
    public static final int F_NOFOCUS_IN_ITEM = 1 << 15;
    public static final int F_SPINNER = 1 << 16;
    public static final int F_CALENDAR = 1 << 17;

    public static final class Spec {
        public final String tag;
        public final int container;
        public final int flags;
        public final String style;

        Spec(String tag, int container, int flags, String style) {
            this.tag = tag;
            this.container = container;
            this.flags = flags;
            this.style = style;
        }

        public boolean has(int flag) {
            return (flags & flag) != 0;
        }

        public boolean isContainer() {
            return container != C_NONE;
        }
    }

    private static final Map<Integer, Spec> SPECS = new HashMap<Integer, Spec>();

    private static void r(int type, String tag, int container, int flags) {
        SPECS.put(Integer.valueOf(type), new Spec(tag, container, flags, null));
    }

    private static void r(int type, String tag, int container, int flags, String style) {
        SPECS.put(Integer.valueOf(type), new Spec(tag, container, flags, style));
    }

    static {
        // ---- Material 3 / AndroidX widgets ----
        r(200, "com.google.android.material.floatingactionbutton.FloatingActionButton", C_NONE, F_FAB);
        r(201, "com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton", C_NONE, F_TEXT);
        r(202, "com.google.android.material.button.MaterialButtonToggleGroup", C_LINEAR, 0);
        r(203, "com.google.android.material.button.MaterialButtonToggleGroup", C_LINEAR, 0);
        r(204, "com.google.android.material.progressindicator.LinearProgressIndicator", C_NONE, F_PROGRESS);
        r(205, "com.google.android.material.progressindicator.CircularProgressIndicator", C_NONE, F_PROGRESS);
        r(206, "androidx.core.widget.ContentLoadingProgressBar", C_NONE, F_PROGRESS);
        r(207, "com.google.android.material.appbar.AppBarLayout", C_LINEAR, 0);
        r(208, "androidx.drawerlayout.widget.DrawerLayout", C_LINEAR, 0);
        r(209, "com.google.android.material.navigationrail.NavigationRailView", C_LINEAR, 0);
        r(210, "com.google.android.material.checkbox.MaterialCheckBox", C_NONE, F_TEXT | F_CHECKABLE);
        r(211, "com.google.android.material.radiobutton.MaterialRadioButton", C_NONE, F_TEXT | F_CHECKABLE);
        r(212, "com.google.android.material.materialswitch.MaterialSwitch", C_NONE, F_TEXT | F_CHECKABLE);
        r(213, "com.google.android.material.slider.RangeSlider", C_NONE, F_SLIDER);
        r(214, "com.google.android.material.textfield.MaterialAutoCompleteTextView", C_NONE, F_TEXT);
        r(215, "com.google.android.material.divider.MaterialDivider", C_NONE, 0);
        r(234, "androidx.constraintlayout.widget.Barrier", C_NONE, 0);
        r(235, "androidx.constraintlayout.helper.widget.Flow", C_NONE, 0);
        r(236, "androidx.constraintlayout.widget.Group", C_NONE, 0);
        r(216, "androidx.appcompat.widget.AppCompatButton", C_NONE, F_TEXT);
        r(217, "androidx.appcompat.widget.AppCompatTextView", C_NONE, F_TEXT | F_GRAVITY);
        r(218, "androidx.appcompat.widget.AppCompatEditText", C_NONE, F_TEXT | F_EDIT | F_GRAVITY);
        r(219, "androidx.appcompat.widget.AppCompatImageView", C_NONE, F_IMAGE);
        r(220, "androidx.appcompat.widget.AppCompatImageButton", C_NONE, F_IMAGE);
        r(221, "androidx.appcompat.widget.AppCompatCheckBox", C_NONE, F_TEXT | F_CHECKABLE);
        r(222, "androidx.appcompat.widget.AppCompatRadioButton", C_NONE, F_TEXT | F_CHECKABLE);
        r(223, "androidx.appcompat.widget.AppCompatAutoCompleteTextView", C_NONE, F_TEXT);
        r(224, "androidx.appcompat.widget.AppCompatMultiAutoCompleteTextView", C_NONE, F_TEXT);
        r(225, "androidx.appcompat.widget.AppCompatSpinner", C_NONE, F_SPINNER);
        r(226, "androidx.appcompat.widget.AppCompatSeekBar", C_NONE, F_PROGRESS);
        r(227, "androidx.appcompat.widget.AppCompatRatingBar", C_NONE, F_RATING);
        r(228, "androidx.appcompat.widget.AppCompatToggleButton", C_NONE, F_TEXT);
        r(229, "androidx.appcompat.widget.AppCompatCheckedTextView", C_NONE, F_TEXT | F_CHECKABLE);
        r(230, "androidx.appcompat.widget.Toolbar", C_NONE, F_TEXT);
        r(231, "androidx.appcompat.widget.LinearLayoutCompat", C_LINEAR, F_GRAVITY);
        r(232, "com.google.android.material.textview.MaterialTextView", C_NONE, F_TEXT | F_GRAVITY);
        r(233, "com.google.android.material.search.SearchBar", C_NONE, F_TEXT);

        r(43, "androidx.constraintlayout.widget.ConstraintLayout", C_POSITIONAL, 0);
        r(44, "androidx.coordinatorlayout.widget.CoordinatorLayout", C_FRAME, 0);
        r(45, "androidx.core.widget.NestedScrollView", C_FRAME, 0);
        r(46, "com.airbnb.lottie.LottieAnimationView", C_NONE, 0);
        r(47, "de.hdodenhof.circleimageview.CircleImageView", C_NONE, F_IMAGE);
        r(48, "com.google.android.material.navigation.NavigationView", C_FRAME, 0);
        r(49, "androidx.appcompat.widget.SearchView", C_NONE, 0);
        r(50, "FrameLayout", C_FRAME, F_GRAVITY);
        r(51, "GridLayout", C_FRAME, 0);
        r(52, "TableLayout", C_FRAME, 0);
        r(53, "ImageButton", C_NONE, F_IMAGE | F_NOFOCUS_IN_ITEM);
        r(54, "ExpandableListView", C_NONE, F_LISTLIKE);
        r(55, "com.google.android.material.appbar.CollapsingToolbarLayout", C_FRAME, 0);
        r(56, "androidx.constraintlayout.motion.widget.MotionLayout", C_POSITIONAL, 0);
        r(57, "WebView", C_NONE, 0);
        r(58, "com.google.android.material.appbar.MaterialToolbar", C_NONE, F_TEXT);
        r(59, "androidx.swiperefreshlayout.widget.SwipeRefreshLayout", C_FRAME, 0);
        r(60, "com.google.android.material.imageview.ShapeableImageView", C_NONE, F_IMAGE);
        r(61, "com.google.android.material.progressindicator.CircularProgressIndicator", C_NONE, F_PROGRESS);
        r(62, "com.google.android.material.progressindicator.LinearProgressIndicator", C_NONE, F_PROGRESS);
        r(63, "com.google.android.material.chip.Chip", C_NONE, F_TEXT | F_CHECKABLE);
        r(64, "com.google.android.material.chip.Chip", C_NONE, F_TEXT | F_CHECKABLE);
        r(65, "com.google.android.material.chip.Chip", C_NONE, F_TEXT);
        r(66, "com.google.android.material.bottomappbar.BottomAppBar", C_FRAME, 0);
        r(67, "com.google.android.material.slider.Slider", C_NONE, F_SLIDER);
        r(68, "com.andrognito.patternlockview.PatternLockView", C_NONE, 0);
        r(69, "br.tiagohm.codeview.CodeView", C_NONE, 0);
        r(70, "com.chaos.view.PinView", C_NONE, 0);
        r(71, "BubbleLayout", C_FRAME, 0);
        r(72, "q.rorbin.badgeview.QBadgeView", C_NONE, 0);
        r(73, "com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView", C_NONE, 0);
        r(74, "androidx.appcompat.widget.AppCompatButton", C_NONE, F_TEXT);
        r(75, "com.google.android.gms.ads.nativead.NativeAdView", C_NONE, 0);
        r(76, "com.google.android.material.tabs.TabLayout", C_NONE, 0);
        r(77, "com.google.android.material.tabs.TabItem", C_NONE, 0);
        r(78, "androidx.appcompat.widget.AppCompatImageButton", C_NONE, F_IMAGE);
        r(79, "androidx.appcompat.widget.AppCompatCheckBox", C_NONE, F_TEXT | F_CHECKABLE);
        r(80, "androidx.appcompat.widget.AppCompatRadioButton", C_NONE, F_TEXT | F_CHECKABLE);
        r(81, "MaterialSpinner", C_NONE, 0);
        r(82, "androidx.appcompat.widget.AppCompatMultiAutoCompleteTextView", C_NONE, F_TEXT);
        r(83, "androidx.appcompat.widget.AppCompatSpinner", C_NONE, 0);
        r(84, "androidx.appcompat.widget.AppCompatSeekBar", C_NONE, F_PROGRESS);
        r(85, "androidx.appcompat.widget.AppCompatRatingBar", C_NONE, F_RATING);
        r(86, "androidx.appcompat.widget.AppCompatToggleButton", C_NONE, F_TEXT);
        r(87, "androidx.appcompat.widget.AppCompatCheckedTextView", C_NONE, F_TEXT | F_CHECKABLE);
        r(88, "androidx.appcompat.widget.SwitchCompat", C_NONE, F_TEXT | F_CHECKABLE);
        r(89, "androidx.appcompat.widget.Toolbar", C_NONE, F_TEXT);
        r(90, "MaterialSpinner", C_NONE, 0);
        r(91, "RadioGroup", C_LINEAR, F_GRAVITY);
        r(92, "com.google.android.material.checkbox.MaterialCheckBox", C_NONE, F_TEXT | F_CHECKABLE);
        r(93, "androidx.appcompat.widget.SwitchCompat", C_NONE, F_TEXT | F_CHECKABLE);
        r(94, "com.google.android.material.textfield.TextInputEditText", C_NONE, F_TEXT);
        r(95, "FrameLayout", C_FRAME, 0);
        r(96, "FrameLayout", C_FRAME, 0);
        r(0, "LinearLayout", C_LINEAR, F_GRAVITY);
        r(1, "RelativeLayout", C_POSITIONAL, 0);
        r(2, "HorizontalScrollView", C_FRAME, F_GRAVITY);
        r(3, "Button", C_NONE, F_TEXT | F_NOFOCUS_IN_ITEM);
        r(4, "TextView", C_NONE, F_TEXT | F_PLAIN_TEXT | F_GRAVITY | F_NOFOCUS_IN_ITEM);
        r(5, "EditText", C_NONE, F_TEXT | F_EDIT | F_GRAVITY | F_NOFOCUS_IN_ITEM);
        r(6, "ImageView", C_NONE, F_IMAGE | F_NOFOCUS_IN_ITEM);
        r(7, "WebView", C_NONE, 0);
        r(8, "ProgressBar", C_NONE, F_PROGRESS | F_GRAVITY | F_NOFOCUS_IN_ITEM);
        r(9, "ListView", C_NONE, F_LISTLIKE);
        r(10, "Spinner", C_NONE, F_SPINNER);
        r(11, "CheckBox", C_NONE, F_TEXT | F_CHECKABLE | F_NOFOCUS_IN_ITEM);
        r(12, "ScrollView", C_FRAME, F_GRAVITY);
        r(13, "Switch", C_NONE, F_TEXT | F_CHECKABLE | F_NOFOCUS_IN_ITEM);
        r(14, "SeekBar", C_NONE, F_PROGRESS | F_GRAVITY | F_NOFOCUS_IN_ITEM);
        r(15, "CalendarView", C_NONE, F_CALENDAR | F_NOFOCUS_IN_ITEM);
        r(16, "com.google.android.material.floatingactionbutton.FloatingActionButton", C_NONE, F_FAB);
        r(17, "com.google.android.gms.ads.AdView", C_NONE, F_AD);
        r(18, "com.google.android.gms.maps.MapView", C_NONE, 0);
        r(19, "RadioButton", C_NONE, F_TEXT | F_CHECKABLE | F_NOFOCUS_IN_ITEM);
        r(20, "RadioGroup", C_LINEAR, F_GRAVITY);
        r(21, "ToggleButton", C_NONE, F_TEXT | F_CHECKABLE | F_NOFOCUS_IN_ITEM);
        r(22, "RatingBar", C_NONE, F_RATING | F_NOFOCUS_IN_ITEM);
        r(23, "NumberPicker", C_NONE, 0);
        r(24, "VideoView", C_NONE, 0);
        r(25, "GridView", C_NONE, 0);
        r(26, "AutoCompleteTextView", C_NONE, F_TEXT | F_EDIT | F_GRAVITY | F_NOFOCUS_IN_ITEM);
        r(27, "DatePicker", C_NONE, 0);
        r(28, "TimePicker", C_NONE, 0);
        r(29, "com.google.android.material.button.MaterialButton", C_NONE, F_TEXT | F_NOFOCUS_IN_ITEM);
        r(30, "com.google.android.material.card.MaterialCardView", C_FRAME, F_CARD);
        r(31, "com.google.android.material.textfield.TextInputLayout", C_POSITIONAL, F_LAYOUT_HINT);
        r(32, "com.google.android.material.textfield.TextInputEditText", C_NONE, F_TEXT | F_EDIT | F_GRAVITY | F_NOFOCUS_IN_ITEM);
        r(33, "com.google.android.material.chip.Chip", C_NONE, F_TEXT | F_CHECKABLE | F_NOFOCUS_IN_ITEM);
        r(34, "com.google.android.material.chip.ChipGroup", C_POSITIONAL, 0);
        r(35, "com.google.android.material.bottomnavigation.BottomNavigationView", C_NONE, 0);
        r(36, "com.google.android.material.tabs.TabLayout", C_NONE, 0);
        r(37, "com.google.android.material.switchmaterial.SwitchMaterial", C_NONE, F_TEXT | F_CHECKABLE | F_NOFOCUS_IN_ITEM);
        r(38, "com.google.android.material.slider.Slider", C_NONE, F_SLIDER | F_NOFOCUS_IN_ITEM);
        r(39, "androidx.recyclerview.widget.RecyclerView", C_NONE, 0);
        r(40, "androidx.viewpager.widget.ViewPager", C_POSITIONAL, 0);
        r(41, "androidx.viewpager2.widget.ViewPager2", C_NONE, 0);
        r(42, "androidx.cardview.widget.CardView", C_FRAME, F_CARD);
        // legacy numbers that were missing completely (hj skipped them on export)
        r(100, "AnalogClock", C_NONE, 0);
        r(101, "DigitalClock", C_NONE, 0);
        r(102, "Space", C_NONE, 0);
        r(103, "View", C_NONE, 0);
        r(104, "com.google.android.material.appbar.AppBarLayout", C_LINEAR, 0);
        r(105, "androidx.drawerlayout.widget.DrawerLayout", C_LINEAR, 0);
        r(106, "Chronometer", C_NONE, 0);
        r(107, "com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton", C_NONE, F_TEXT | F_NOFOCUS_IN_ITEM);
        r(108, "androidx.constraintlayout.widget.Guideline", C_NONE, 0);
        r(109, "TableRow", C_LINEAR, F_GRAVITY);
        r(110, "MultiAutoCompleteTextView", C_NONE, F_TEXT | F_EDIT | F_GRAVITY | F_NOFOCUS_IN_ITEM);
        r(111, "CheckedTextView", C_NONE, F_TEXT | F_CHECKABLE | F_NOFOCUS_IN_ITEM);
        r(112, "com.google.android.material.divider.MaterialDivider", C_NONE, 0);
        r(113, "com.google.android.gms.common.SignInButton", C_NONE, 0);
    }

    private ViewBeanXmlRegistry() {}

    public static Spec get(int type) {
        return SPECS.get(Integer.valueOf(type));
    }

    public static Spec get(ViewBean v) {
        if (v == null) return null;
        String custom = null;
        try {
            if (v.convert != null && v.convert.trim().length() > 0) {
                custom = v.convert.trim();
            }
        } catch (Throwable ignored) {}
        if (custom == null && v.attrs != null) {
            custom = v.attrs.get(ATTR_TAG);
        }
        Spec base = SPECS.get(Integer.valueOf(v.type));
        if (custom != null && custom.trim().length() > 0) {
            Spec b = base;
            return new Spec(custom.trim(),
                    b != null ? b.container : C_NONE,
                    b != null ? b.flags : 0,
                    b != null ? b.style : null);
        }
        return base;
    }

    /**
     * Authoritative container kind for the legacy type numbers (1..113).
     *
     * <p>The r(43..96) block above carries a foreign numbering, so its container flags do not
     * match the widgets ViewPane really builds for those types (e.g. 45 = NestedScrollView,
     * not ExtendedFAB; 65 = Chip, not ChipGroup). Because {@link #isContainer(int)} drives the
     * drop targets, that made most view groups refuse a dropped child and made a few plain
     * widgets (Chip, WebView, CheckBox, ImageButton) swallow drops.</p>
     *
     * <p>Every value here is derived from {@code ViewPane.createWidgetForType()} + the widget's
     * real base class: a type is a container only when its preview is a ViewGroup that accepts
     * arbitrary children, and the kind matches that ViewGroup (LinearLayout -> C_LINEAR,
     * FrameLayout/scroll/card -> C_FRAME, Relative/Constraint -> C_POSITIONAL).</p>
     */
    private static final Map<Integer, Integer> CONTAINER_KIND = new HashMap<Integer, Integer>();

    private static void ck(int type, int kind) {
        CONTAINER_KIND.put(Integer.valueOf(type), Integer.valueOf(kind));
    }

    static {
        // --- real containers -------------------------------------------------
        ck(0, C_LINEAR);        // LinearLayout
        ck(1, C_POSITIONAL);    // RelativeLayout
        ck(2, C_FRAME);         // HorizontalScrollView
        ck(12, C_FRAME);        // ScrollView
        ck(20, C_LINEAR);       // RadioGroup
        ck(30, C_FRAME);        // MaterialCardView
        ck(31, C_FRAME);        // TextInputLayout — it IS a FrameLayout. C_LINEAR handed its children
                                // LinearLayout params (crash: "LinearLayout$LayoutParams cannot be
                                // cast to FrameLayout$LayoutParams") and made the XML writer emit
                                // android:layout_weight instead of layout_gravity for its child.
        ck(42, C_FRAME);        // CardView
        ck(43, C_POSITIONAL);   // ConstraintLayout
        ck(44, C_FRAME);        // CoordinatorLayout
        ck(45, C_FRAME);        // NestedScrollView
        ck(48, C_FRAME);        // NavigationView (preview is a FrameLayout)
        ck(50, C_FRAME);        // FrameLayout
        ck(51, C_FRAME);
        ck(52, C_FRAME);
        ck(55, C_FRAME);        // CollapsingToolbarLayout
        ck(56, C_POSITIONAL);   // MotionLayout (ConstraintLayout subclass)
        ck(59, C_FRAME);        // SwipeRefreshLayout
        ck(230, C_LINEAR);      // Toolbar (accepts children)
        ck(66, C_FRAME);        // BottomAppBar
        ck(71, C_FRAME);        // BubbleLayout
        ck(91, C_LINEAR);       // RadioGroup (legacy number)
        ck(95, C_FRAME);
        ck(96, C_FRAME);
        ck(109, C_LINEAR);      // TableRow
        ck(202, C_LINEAR);      // MaterialButtonToggleGroup
        ck(203, C_LINEAR);      // SegmentedButton
        ck(207, C_LINEAR);      // AppBarLayout
        ck(208, C_LINEAR);      // DrawerLayout
        ck(209, C_LINEAR);      // NavigationRailView
        ck(231, C_LINEAR);      // LinearLayoutCompat
        ck(65, C_NONE);         // ChipGroup → preview is a Chip (not a ViewGroup)

        // --- not containers (dropping into them must not be offered) ---------
        ck(33, C_NONE);         // Chip
        ck(34, C_LINEAR);       // ChipGroup (previews as ChipGroupWidget — accepts Chips)
        ck(40, C_NONE);         // ViewPager — the preview is a text view, not a ViewGroup
        ck(46, C_NONE);         // LottieAnimationView
        ck(47, C_NONE);         // CircleImageView
        ck(49, C_NONE);         // SearchView
        ck(53, C_NONE);         // ImageButton — was C_LINEAR (type 53 is AppBarLayout in the wrong block)
        ck(54, C_NONE);         // ExpandableListView
        ck(57, C_NONE);         // WebView — was C_LINEAR (DrawerLayout)
        ck(58, C_LINEAR);       // MaterialToolbar (a real ViewGroup: accepts children)
        ck(60, C_NONE);         // ShapeableImageView
        ck(61, C_NONE);         // CircularProgress
        ck(62, C_NONE);         // LinearProgress
        ck(63, C_NONE);         // Chip
        ck(64, C_NONE);         // Chip
        ck(67, C_NONE);         // Slider
        ck(68, C_NONE);         // PatternLockView
        ck(69, C_NONE);         // CodeView
        ck(70, C_NONE);         // OTPView
        ck(72, C_NONE);         // BadgeView
        ck(73, C_NONE);         // YouTubePlayerView
        ck(76, C_NONE);         // TabLayout — only accepts TabItem
        ck(77, C_NONE);         // Chip
        ck(92, C_NONE);         // MaterialCheckBox — was C_LINEAR (CoordinatorLayout)
        ck(93, C_NONE);         // SwitchCompat
        ck(94, C_NONE);         // MaterialTextView
    }

    public static boolean isContainer(int type) {
        return containerKind(type) != C_NONE;
    }

    public static int containerKind(int type) {
        Integer override = CONTAINER_KIND.get(Integer.valueOf(type));
        if (override != null) return override.intValue();
        Spec s = SPECS.get(Integer.valueOf(type));
        return s == null ? C_NONE : s.container;
    }

    public static boolean isLinearLike(int type) {
        return containerKind(type) == C_LINEAR;
    }

    /**
     * Returns FQCN that must be imported for a ViewBean, or null when
     * android.widget.* / android.view.* already covers it.
     */
    public static String importFor(ViewBean bean) {
        if (bean == null) return null;
        Spec s = get(bean);
        if (s == null || s.tag == null) return null;
        return importFor(s.tag);
    }

    /**
     * Overload used by code generators that only have the type name / tag string
     * (e.g. ev.java). Accepts either a simple name ("MaterialCardView") or a
     * fully-qualified class name.
     */
    public static String importFor(String tagOrTypeName) {
        if (tagOrTypeName == null) return null;
        String tag = tagOrTypeName.trim();
        if (tag.length() == 0) return null;

        // Already fully qualified
        if (tag.contains(".")) {
            if (tag.startsWith("android.widget.") || tag.startsWith("android.view.")) {
                return null;
            }
            return tag;
        }

        // Simple name – look up the Spec that owns this simple name
        for (Map.Entry<Integer, Spec> e : SPECS.entrySet()) {
            Spec s = e.getValue();
            if (s == null || s.tag == null) continue;
            String simple = s.tag;
            if (simple.contains(".")) {
                simple = simple.substring(simple.lastIndexOf('.') + 1);
            }
            if (tag.equals(simple)) {
                if (s.tag.contains(".")
                        && !s.tag.startsWith("android.widget.")
                        && !s.tag.startsWith("android.view.")) {
                    return s.tag;
                }
                return null;
            }
        }
        return null;
    }

    /** Unique sorted import list for a whole layout tree. */
    public static List<String> collectImports(List<ViewBean> beans) {
        LinkedHashSet<String> set = new LinkedHashSet<String>();
        if (beans == null) return new ArrayList<String>();
        for (int i = 0; i < beans.size(); i++) {
            String imp = importFor(beans.get(i));
            if (imp != null && imp.length() > 0) set.add(imp);
        }
        ArrayList<String> out = new ArrayList<String>(set);
        Collections.sort(out);
        return out;
    }

    public static String buildImportBlock(List<ViewBean> beans) {
        List<String> list = collectImports(beans);
        if (list.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            sb.append("import ").append(list.get(i)).append(";\n");
        }
        return sb.toString();
    }
}
