package com.nexusteam.internal;

/**
 * Sketchware Pro ViewBean type  <->  BlackLogics ViewBean type.
 *
 * <p>Sketchware Pro numbers its views 0..48:
 * {@code com.besome.sketch.beans.ViewBean} holds 0..18 and
 * {@code mod.agus.jcoderz.beans.ViewBeans} holds 19..48. BlackLogics uses the same numbers
 * only for 0..19, 25, 27 and 28; from 20 on the two numbering schemes collide, so a type number
 * taken straight out of a .swb backup lands on a different widget:
 * Sketchware 30 = TabLayout but BlackLogics 30 = MaterialCardView, Sketchware 31 = ViewPager but
 * BlackLogics 31 = TextInputLayout, Sketchware 36 = CardView but BlackLogics 36 = TabLayout,
 * Sketchware 38 = TextInputLayout but BlackLogics 38 = Slider, Sketchware 40 = RadioGroup but
 * BlackLogics 40 = ViewPager, Sketchware 42 = SignInButton but BlackLogics 42 = CardView ...</p>
 *
 * <p>Use this class on every import/restore path that reads a type NUMBER out of a Sketchware
 * file, and prefer {@link #blTypeForName(String)} when only the XML tag is known: a layout XML
 * carries tags, not numbers, so the tag is always the safe source.</p>
 *
 * <p>Java 7 only, no Android dependency.</p>
 */
public final class SwbTypeMap {

    private SwbTypeMap() {}

    /** Sketchware Pro type numbers 0..48 -> widget name (index = Sketchware type). */
    private static final String[] SW_NAMES = {
        "LinearLayout", // 0
        "RelativeLayout", // 1
        "HorizontalScrollView", // 2
        "Button", // 3
        "TextView", // 4
        "EditText", // 5
        "ImageView", // 6
        "WebView", // 7
        "ProgressBar", // 8
        "ListView", // 9
        "Spinner", // 10
        "CheckBox", // 11
        "ScrollView", // 12
        "Switch", // 13
        "SeekBar", // 14
        "CalendarView", // 15
        "FloatingActionButton", // 16
        "AdView", // 17
        "MapView", // 18
        "RadioButton", // 19
        "RatingBar", // 20
        "VideoView", // 21
        "SearchView", // 22
        "AutoCompleteTextView", // 23
        "MultiAutoCompleteTextView", // 24
        "GridView", // 25
        "AnalogClock", // 26
        "DatePicker", // 27
        "TimePicker", // 28
        "DigitalClock", // 29
        "TabLayout", // 30
        "ViewPager", // 31
        "BottomNavigationView", // 32
        "BadgeView", // 33
        "PatternLockView", // 34
        "WaveSideBar", // 35
        "CardView", // 36
        "CollapsingToolbarLayout", // 37
        "TextInputLayout", // 38
        "SwipeRefreshLayout", // 39
        "RadioGroup", // 40
        "MaterialButton", // 41
        "SignInButton", // 42
        "CircleImageView", // 43
        "LottieAnimationView", // 44
        "YoutubePlayerView", // 45
        "OTPView", // 46
        "CodeView", // 47
        "RecyclerView", // 48
    };

    /** Sketchware Pro type -> BlackLogics type (-1 = BlackLogics has no such widget). */
    private static final int[] SW_TO_BL = {
          0, //  0 LinearLayout
          1, //  1 RelativeLayout
          2, //  2 HorizontalScrollView
          3, //  3 Button
          4, //  4 TextView
          5, //  5 EditText
          6, //  6 ImageView
          7, //  7 WebView
          8, //  8 ProgressBar
          9, //  9 ListView
         10, // 10 Spinner
         11, // 11 CheckBox
         12, // 12 ScrollView
         13, // 13 Switch
         14, // 14 SeekBar
         15, // 15 CalendarView
         16, // 16 FloatingActionButton
         17, // 17 AdView
         18, // 18 MapView
         19, // 19 RadioButton
         22, // 20 RatingBar
         24, // 21 VideoView
         49, // 22 SearchView
         26, // 23 AutoCompleteTextView
        110, // 24 MultiAutoCompleteTextView
         25, // 25 GridView
        100, // 26 AnalogClock
         27, // 27 DatePicker
         28, // 28 TimePicker
        101, // 29 DigitalClock
         36, // 30 TabLayout
         40, // 31 ViewPager
         35, // 32 BottomNavigationView
         72, // 33 BadgeView
         68, // 34 PatternLockView
         -1, // 35 WaveSideBar
         42, // 36 CardView
         55, // 37 CollapsingToolbarLayout
         31, // 38 TextInputLayout
         59, // 39 SwipeRefreshLayout
         20, // 40 RadioGroup
         29, // 41 MaterialButton
        113, // 42 SignInButton
         47, // 43 CircleImageView
         46, // 44 LottieAnimationView
         73, // 45 YoutubePlayerView
         70, // 46 OTPView
         69, // 47 CodeView
         39, // 48 RecyclerView
    };

    /** BlackLogics type -> widget name, primary number per widget (from ViewBeanXmlRegistry). */
    private static final Object[][] BL_NAMES = {
        { Integer.valueOf(0), "LinearLayout" },
        { Integer.valueOf(1), "RelativeLayout" },
        { Integer.valueOf(2), "HorizontalScrollView" },
        { Integer.valueOf(3), "Button" },
        { Integer.valueOf(4), "TextView" },
        { Integer.valueOf(5), "EditText" },
        { Integer.valueOf(6), "ImageView" },
        { Integer.valueOf(7), "WebView" },
        { Integer.valueOf(8), "ProgressBar" },
        { Integer.valueOf(9), "ListView" },
        { Integer.valueOf(10), "Spinner" },
        { Integer.valueOf(11), "CheckBox" },
        { Integer.valueOf(12), "ScrollView" },
        { Integer.valueOf(13), "Switch" },
        { Integer.valueOf(14), "SeekBar" },
        { Integer.valueOf(15), "CalendarView" },
        { Integer.valueOf(16), "FloatingActionButton" },
        { Integer.valueOf(17), "AdView" },
        { Integer.valueOf(18), "MapView" },
        { Integer.valueOf(19), "RadioButton" },
        { Integer.valueOf(20), "RadioGroup" },
        { Integer.valueOf(21), "ToggleButton" },
        { Integer.valueOf(22), "RatingBar" },
        { Integer.valueOf(23), "NumberPicker" },
        { Integer.valueOf(24), "VideoView" },
        { Integer.valueOf(25), "GridView" },
        { Integer.valueOf(26), "AutoCompleteTextView" },
        { Integer.valueOf(27), "DatePicker" },
        { Integer.valueOf(28), "TimePicker" },
        { Integer.valueOf(29), "MaterialButton" },
        { Integer.valueOf(30), "MaterialCardView" },
        { Integer.valueOf(31), "TextInputLayout" },
        { Integer.valueOf(32), "TextInputEditText" },
        { Integer.valueOf(33), "Chip" },
        { Integer.valueOf(34), "ChipGroup" },
        { Integer.valueOf(35), "BottomNavigationView" },
        { Integer.valueOf(36), "TabLayout" },
        { Integer.valueOf(37), "SwitchMaterial" },
        { Integer.valueOf(38), "Slider" },
        { Integer.valueOf(39), "RecyclerView" },
        { Integer.valueOf(40), "ViewPager" },
        { Integer.valueOf(41), "ViewPager2" },
        { Integer.valueOf(42), "CardView" },
        { Integer.valueOf(43), "ConstraintLayout" },
        { Integer.valueOf(44), "CoordinatorLayout" },
        { Integer.valueOf(45), "NestedScrollView" },
        { Integer.valueOf(46), "LottieAnimationView" },
        { Integer.valueOf(47), "CircleImageView" },
        { Integer.valueOf(48), "NavigationView" },
        { Integer.valueOf(49), "SearchView" },
        { Integer.valueOf(50), "FrameLayout" },
        { Integer.valueOf(51), "GridLayout" },
        { Integer.valueOf(52), "TableLayout" },
        { Integer.valueOf(53), "ImageButton" },
        { Integer.valueOf(54), "ExpandableListView" },
        { Integer.valueOf(55), "CollapsingToolbarLayout" },
        { Integer.valueOf(56), "MotionLayout" },
        { Integer.valueOf(58), "MaterialToolbar" },
        { Integer.valueOf(59), "SwipeRefreshLayout" },
        { Integer.valueOf(60), "ShapeableImageView" },
        { Integer.valueOf(61), "CircularProgressIndicator" },
        { Integer.valueOf(62), "LinearProgressIndicator" },
        { Integer.valueOf(66), "BottomAppBar" },
        { Integer.valueOf(68), "PatternLockView" },
        { Integer.valueOf(69), "CodeView" },
        { Integer.valueOf(70), "PinView" },
        { Integer.valueOf(71), "BubbleLayout" },
        { Integer.valueOf(72), "QBadgeView" },
        { Integer.valueOf(73), "YouTubePlayerView" },
        { Integer.valueOf(74), "AppCompatButton" },
        { Integer.valueOf(75), "NativeAdView" },
        { Integer.valueOf(77), "TabItem" },
        { Integer.valueOf(78), "AppCompatImageButton" },
        { Integer.valueOf(79), "AppCompatCheckBox" },
        { Integer.valueOf(80), "AppCompatRadioButton" },
        { Integer.valueOf(81), "MaterialSpinner" },
        { Integer.valueOf(82), "AppCompatMultiAutoCompleteTextView" },
        { Integer.valueOf(83), "AppCompatSpinner" },
        { Integer.valueOf(84), "AppCompatSeekBar" },
        { Integer.valueOf(85), "AppCompatRatingBar" },
        { Integer.valueOf(86), "AppCompatToggleButton" },
        { Integer.valueOf(87), "AppCompatCheckedTextView" },
        { Integer.valueOf(88), "SwitchCompat" },
        { Integer.valueOf(89), "Toolbar" },
        { Integer.valueOf(92), "MaterialCheckBox" },
        { Integer.valueOf(100), "AnalogClock" },
        { Integer.valueOf(101), "DigitalClock" },
        { Integer.valueOf(102), "Space" },
        { Integer.valueOf(103), "View" },
        { Integer.valueOf(104), "AppBarLayout" },
        { Integer.valueOf(105), "DrawerLayout" },
        { Integer.valueOf(106), "Chronometer" },
        { Integer.valueOf(107), "ExtendedFloatingActionButton" },
        { Integer.valueOf(108), "Guideline" },
        { Integer.valueOf(109), "TableRow" },
        { Integer.valueOf(110), "MultiAutoCompleteTextView" },
        { Integer.valueOf(111), "CheckedTextView" },
        { Integer.valueOf(112), "MaterialDivider" },
        { Integer.valueOf(113), "SignInButton" },
        { Integer.valueOf(202), "MaterialButtonToggleGroup" },
        { Integer.valueOf(206), "ContentLoadingProgressBar" },
        { Integer.valueOf(209), "NavigationRailView" },
        { Integer.valueOf(211), "MaterialRadioButton" },
        { Integer.valueOf(212), "MaterialSwitch" },
        { Integer.valueOf(213), "RangeSlider" },
        { Integer.valueOf(214), "MaterialAutoCompleteTextView" },
        { Integer.valueOf(217), "AppCompatTextView" },
        { Integer.valueOf(218), "AppCompatEditText" },
        { Integer.valueOf(219), "AppCompatImageView" },
        { Integer.valueOf(223), "AppCompatAutoCompleteTextView" },
        { Integer.valueOf(231), "LinearLayoutCompat" },
        { Integer.valueOf(232), "MaterialTextView" },
        { Integer.valueOf(233), "SearchBar" },
        { Integer.valueOf(234), "Barrier" },
        { Integer.valueOf(235), "Flow" },
        { Integer.valueOf(236), "Group" },
    };

    /** Tags Sketchware writes differently from BlackLogics. */
    private static final String[][] NAME_ALIASES = {
        { "HScrollView", "HorizontalScrollView" },
        { "VScrollView", "ScrollView" },
        { "OTPView", "PinView" },
        { "BadgeView", "QBadgeView" },
        { "YoutubePlayerView", "YouTubePlayerView" },
        { "FAB", "FloatingActionButton" },
    };

    /**
     * @param swType a Sketchware Pro ViewBean type (0..48)
     * @return the BlackLogics type for the same widget, or -1 when BlackLogics has no such widget
     *         (only Sketchware 35 WaveSideBar today). Callers should then fall back to
     *         {@link #blTypeForName(String)} with the tag from the layout XML.
     */
    public static int toBlackLogics(int swType) {
        if (swType < 0 || swType >= SW_TO_BL.length) return -1;
        return SW_TO_BL[swType];
    }

    /**
     * Reverse direction, for writing a .swb that Sketchware Pro can open.
     *
     * @return the Sketchware Pro type, or -1 when Sketchware Pro has no equivalent
     */
    public static int toSketchware(int blType) {
        for (int i = 0; i < SW_TO_BL.length; i++) {
            if (SW_TO_BL[i] == blType) return i;
        }
        return -1;
    }

    public static String swName(int swType) {
        if (swType < 0 || swType >= SW_NAMES.length) return "";
        return SW_NAMES[swType];
    }

    public static String blName(int blType) {
        for (int i = 0; i < BL_NAMES.length; i++) {
            if (((Integer) BL_NAMES[i][0]).intValue() == blType) return (String) BL_NAMES[i][1];
        }
        return "";
    }

    /**
     * Tag (or widget name, or FQCN) -> BlackLogics type. This is the safe route for a restored
     * layout: a Sketchware layout XML stores tags like {@code <LinearLayout>}, never numbers.
     *
     * @return the BlackLogics type, or -1 when the name is unknown (caller keeps the tag and
     *         imports the widget as a generic View, type 103)
     */
    public static int blTypeForName(String tag) {
        if (tag == null) return -1;
        String name = tag.trim();
        if (name.length() == 0) return -1;
        int dot = name.lastIndexOf('.');
        if (dot >= 0) name = name.substring(dot + 1);
        int colon = name.indexOf(':');
        if (colon >= 0) name = name.substring(colon + 1);
        for (int i = 0; i < NAME_ALIASES.length; i++) {
            if (NAME_ALIASES[i][0].equalsIgnoreCase(name)) name = NAME_ALIASES[i][1];
        }
        for (int i = 0; i < BL_NAMES.length; i++) {
            if (((String) BL_NAMES[i][1]).equalsIgnoreCase(name)) {
                return ((Integer) BL_NAMES[i][0]).intValue();
            }
        }
        return -1;
    }

    /**
     * Repairs a type that was copied out of a Sketchware backup without translation.
     *
     * <p>Rule: when the tag of the widget is known, the tag wins. Only when there is no tag do we
     * trust {@link #toBlackLogics(int)}.</p>
     */
    public static int fixRestoredType(int storedType, String tag) {
        int byName = blTypeForName(tag);
        if (byName >= 0) return byName;
        int byNumber = toBlackLogics(storedType);
        return byNumber >= 0 ? byNumber : storedType;
    }
}
