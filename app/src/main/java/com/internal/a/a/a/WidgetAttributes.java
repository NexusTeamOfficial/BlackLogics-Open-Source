package com.nexusteam.internal;

import java.util.ArrayList;
import java.util.List;

import com.nexusteam.internal.beans.ViewBean;

/**
 * Every widget's OWN attributes (no layout ones like margin / padding / width / height).
 * Constants + the per-type list used by the properties rows and by the code blocks.
 */
public final class WidgetAttributes {

	private WidgetAttributes() {
	}

	public static final String BACKGROUNDTINT = "backgroundTint";
	public static final String BASELINEALIGNED = "baselineAligned";
	public static final String BOXBACKGROUNDMODE = "boxBackgroundMode";
	public static final String BOXCORNERRADIUSBOTTOMEND = "boxCornerRadiusBottomEnd";
	public static final String BOXCORNERRADIUSBOTTOMSTART = "boxCornerRadiusBottomStart";
	public static final String BOXCORNERRADIUSTOPEND = "boxCornerRadiusTopEnd";
	public static final String BOXCORNERRADIUSTOPSTART = "boxCornerRadiusTopStart";
	public static final String BOXSTROKECOLOR = "boxStrokeColor";
	public static final String BOXSTROKEWIDTH = "boxStrokeWidth";
	public static final String BUTTONTINT = "buttonTint";
	public static final String CARDBACKGROUNDCOLOR = "cardBackgroundColor";
	public static final String CARDELEVATION = "cardElevation";
	public static final String CHECKMARKTINT = "checkMarkTint";
	public static final String CHECKABLE = "checkable";
	public static final String CHECKED = "checked";
	public static final String CHECKEDBUTTON = "checkedButton";
	public static final String CHIPBACKGROUNDCOLOR = "chipBackgroundColor";
	public static final String CHIPCORNERRADIUS = "chipCornerRadius";
	public static final String CHIPICON = "chipIcon";
	public static final String CHIPICONTINT = "chipIconTint";
	public static final String CHIPSPACINGHORIZONTAL = "chipSpacingHorizontal";
	public static final String CHIPSPACINGVERTICAL = "chipSpacingVertical";
	public static final String CHIPSTROKECOLOR = "chipStrokeColor";
	public static final String CHIPSTROKEWIDTH = "chipStrokeWidth";
	public static final String CLOSEICON = "closeIcon";
	public static final String CORNERRADIUS = "cornerRadius";
	public static final String COUNTERENABLED = "counterEnabled";
	public static final String CURRENTITEM = "currentItem";
	public static final String DIVIDER = "divider";
	public static final String DIVIDERCOLOR = "dividerColor";
	public static final String DIVIDERINSETEND = "dividerInsetEnd";
	public static final String DIVIDERINSETSTART = "dividerInsetStart";
	public static final String DIVIDERTHICKNESS = "dividerThickness";
	public static final String DRAWERELEVATION = "drawerElevation";
	public static final String ELEVATION = "elevation";
	public static final String ENDICONDRAWABLE = "endIconDrawable";
	public static final String ENTRIES = "entries";
	public static final String ERROR = "error";
	public static final String ERRORENABLED = "errorEnabled";
	public static final String ERRORTEXT = "errorText";
	public static final String FABALIGNMENTMODE = "fabAlignmentMode";
	public static final String FABCRADLEMARGIN = "fabCradleMargin";
	public static final String FABCRADLEROUNDEDCORNERRADIUS = "fabCradleRoundedCornerRadius";
	public static final String FILLVIEWPORT = "fillViewport";
	public static final String FITSYSTEMWINDOWS = "fitSystemWindows";
	public static final String GRAVITY = "gravity";
	public static final String HALOCOLOR = "haloColor";
	public static final String HEADERLAYOUT = "headerLayout";
	public static final String HELPERTEXT = "helperText";
	public static final String HINT = "hint";
	public static final String HINTENABLED = "hintEnabled";
	public static final String ICON = "icon";
	public static final String ICONGRAVITY = "iconGravity";
	public static final String ICONTINT = "iconTint";
	public static final String ICONIFIED = "iconified";
	public static final String ICONIFIEDBYDEFAULT = "iconifiedByDefault";
	public static final String IMEOPTIONS = "imeOptions";
	public static final String INDETERMINATE = "indeterminate";
	public static final String INDICATORCOLOR = "indicatorColor";
	public static final String INDICATORSIZE = "indicatorSize";
	public static final String INPUTTYPE = "inputType";
	public static final String ISINDICATOR = "isIndicator";
	public static final String ITEMBACKGROUND = "itemBackground";
	public static final String ITEMICONTINT = "itemIconTint";
	public static final String ITEMRIPPLECOLOR = "itemRippleColor";
	public static final String ITEMTEXTCOLOR = "itemTextColor";
	public static final String LABELVISIBILITYMODE = "labelVisibilityMode";
	public static final String LAYOUT = "layout";
	public static final String LAYOUT_BEHAVIOR = "layout_behavior";
	public static final String LIFTONSCROLL = "liftOnScroll";
	public static final String LOGO = "logo";
	public static final String MAX = "max";
	public static final String MAXLINES = "maxLines";
	public static final String MENU = "menu";
	public static final String NAVIGATIONICON = "navigationIcon";
	public static final String NUMSTARS = "numStars";
	public static final String ORIENTATION = "orientation";
	public static final String PROGRESS = "progress";
	public static final String PROGRESSTINT = "progressTint";
	public static final String QUERY = "query";
	public static final String QUERYHINT = "queryHint";
	public static final String RATING = "rating";
	public static final String RIPPLECOLOR = "rippleColor";
	public static final String SCALETYPE = "scaleType";
	public static final String SCRIMCOLOR = "scrimColor";
	public static final String SELECTION = "selection";
	public static final String SELECTIONREQUIRED = "selectionRequired";
	public static final String SHAPEAPPEARANCE = "shapeAppearance";
	public static final String SHOWTEXT = "showText";
	public static final String SIMPLEITEMS = "simpleItems";
	public static final String SINGLELINE = "singleLine";
	public static final String SINGLESELECTION = "singleSelection";
	public static final String SIZE = "size";
	public static final String SMOOTHSCROLLINGENABLED = "smoothScrollingEnabled";
	public static final String SPINNERMODE = "spinnerMode";
	public static final String SRC = "src";
	public static final String STARTICONDRAWABLE = "startIconDrawable";
	public static final String STEPSIZE = "stepSize";
	public static final String STROKECOLOR = "strokeColor";
	public static final String STROKEWIDTH = "strokeWidth";
	public static final String SUBTITLE = "subtitle";
	public static final String SUBTITLETEXTCOLOR = "subtitleTextColor";
	public static final String TABGRAVITY = "tabGravity";
	public static final String TABINDICATORCOLOR = "tabIndicatorColor";
	public static final String TABINDICATORFULLWIDTH = "tabIndicatorFullWidth";
	public static final String TABINDICATORHEIGHT = "tabIndicatorHeight";
	public static final String TABMODE = "tabMode";
	public static final String TABSELECTEDTEXTCOLOR = "tabSelectedTextColor";
	public static final String TABTEXTCOLOR = "tabTextColor";
	public static final String TEXT = "text";
	public static final String TEXTCOLOR = "textColor";
	public static final String TEXTOFF = "textOff";
	public static final String TEXTON = "textOn";
	public static final String TEXTSIZE = "textSize";
	public static final String TEXTSTYLE = "textStyle";
	public static final String THRESHOLD = "threshold";
	public static final String THUMBCOLOR = "thumbColor";
	public static final String THUMBICON = "thumbIcon";
	public static final String THUMBTINT = "thumbTint";
	public static final String TINT = "tint";
	public static final String TITLE = "title";
	public static final String TITLETEXTCOLOR = "titleTextColor";
	public static final String TOKENIZER = "tokenizer";
	public static final String TRACKCOLOR = "trackColor";
	public static final String TRACKCOLORACTIVE = "trackColorActive";
	public static final String TRACKCOLORINACTIVE = "trackColorInactive";
	public static final String TRACKTHICKNESS = "trackThickness";
	public static final String TRACKTINT = "trackTint";
	public static final String USERINPUTENABLED = "userInputEnabled";
	public static final String VALUE = "value";
	public static final String VALUEFROM = "valueFrom";
	public static final String VALUETO = "valueTo";
	public static final String VALUES = "values";

	public static final String TEXT_SIZE = "text_size";
	public static final String TEXT_COLOR = "text_color";
	public static final String IMAGE = "image";

	private static List<String> list(String... names) {
		ArrayList<String> out = new ArrayList<String>();
		for (int i = 0; i < names.length; i++) out.add(names[i]);
		return out;
	}
























































	private static final List<String> T29 = list(
			"text", "textColor", "textSize", "textStyle",
			"maxLines", "singleLine", "icon", "iconTint",
			"iconGravity", "cornerRadius", "strokeWidth", "strokeColor",
			"backgroundTint", "rippleColor", "checkable", "checked",
			"elevation");
	private static final List<String> T30 = list(
			"cardBackgroundColor", "cardElevation", "cornerRadius", "strokeColor",
			"strokeWidth", "checkable", "checked");
	private static final List<String> T31 = list(
			"hint", "hintEnabled", "boxBackgroundMode", "boxStrokeColor",
			"boxStrokeWidth", "boxCornerRadiusTopStart", "boxCornerRadiusTopEnd", "boxCornerRadiusBottomStart",
			"boxCornerRadiusBottomEnd", "startIconDrawable", "endIconDrawable", "errorEnabled",
			"errorText", "counterEnabled", "helperText");
	private static final List<String> T32 = list(
			"text", "textColor", "textSize", "textStyle",
			"maxLines", "singleLine", "hint", "inputType",
			"error", "imeOptions");
	private static final List<String> T33 = list(
			"text", "textColor", "textSize", "textStyle",
			"maxLines", "singleLine", "chipIcon", "chipIconTint",
			"closeIcon", "checkable", "checked", "chipBackgroundColor",
			"chipStrokeColor", "chipStrokeWidth", "chipCornerRadius");
	private static final List<String> T34 = list(
			"singleSelection", "singleLine", "chipSpacingHorizontal", "chipSpacingVertical",
			"selectionRequired");
	private static final List<String> T35 = list(
			"menu", "itemIconTint", "itemTextColor", "labelVisibilityMode",
			"itemRippleColor");
	/**
	 * TabLayout — both type numbers (36 and the legacy 76) and the full Material attribute set,
	 * including {@code tabTextAppearance} which Sketchware Pro writes by default.
	 */
	private static final List<String> TABLAYOUT = list(
			"tabMode", "tabGravity", "tabIndicatorColor", "tabIndicatorHeight",
			"tabTextColor", "tabSelectedTextColor", "tabIndicatorFullWidth",
			"tabTextAppearance", "background");
	private static final List<String> T36 = list(
			"title", "subtitle", "titleTextColor", "subtitleTextColor",
			"navigationIcon", "logo", "menu", "tabMode",
			"tabGravity", "tabIndicatorColor", "tabIndicatorHeight", "tabTextColor",
			"tabSelectedTextColor", "tabIndicatorFullWidth");
	private static final List<String> T37 = list(
			"text", "textColor", "textSize", "textStyle",
			"maxLines", "singleLine", "checked", "thumbTint",
			"trackTint");
	private static final List<String> T38 = list(
			"backgroundTint", "fabAlignmentMode", "fabCradleMargin", "fabCradleRoundedCornerRadius",
			"value", "valueFrom", "valueTo", "stepSize",
			"thumbColor", "trackColorActive", "trackColorInactive", "haloColor");
	private static final List<String> T41 = list(
			"text", "textColor", "textSize", "textStyle",
			"maxLines", "singleLine", "checked", "thumbTint",
			"trackTint", "showText", "orientation", "currentItem",
			"userInputEnabled");
	private static final List<String> T44 = list(
			"layout_behavior", "fitSystemWindows");
	private static final List<String> T45 = list(
			"fillViewport", "smoothScrollingEnabled");
	private static final List<String> T48 = list(
			"menu", "headerLayout", "itemIconTint", "itemTextColor",
			"itemBackground");
	private static final List<String> T49 = list(
			"query", "queryHint", "iconified", "iconifiedByDefault");
	private static final List<String> T60 = list(
			"src", "scaleType", "strokeWidth", "strokeColor",
			"shapeAppearance");
	private static final List<String> T77 = list(
			"text", "icon", "layout");
	private static final List<String> T103 = list(
			"icon", "iconTint", "backgroundTint", "elevation",
			"size", "cornerRadius", "rippleColor");
	private static final List<String> T104 = list(
			"text", "textColor", "textSize", "textStyle",
			"maxLines", "singleLine", "icon", "iconTint",
			"backgroundTint", "elevation");
	private static final List<String> T105 = list(
			"singleSelection", "selectionRequired", "checkedButton");
	private static final List<String> T106 = list(
			"singleSelection", "selectionRequired", "checkedButton");
	private static final List<String> T107 = list(
			"indicatorColor", "trackColor", "trackThickness", "indeterminate",
			"progress", "max");
	private static final List<String> T108 = list(
			"indicatorColor", "trackColor", "indicatorSize", "indeterminate",
			"progress");
	private static final List<String> T109 = list(
			"indeterminate", "progress");
	private static final List<String> T110 = list(
			"liftOnScroll", "elevation");
	private static final List<String> T111 = list(
			"drawerElevation", "scrimColor");
	private static final List<String> T112 = list(
			"menu", "itemIconTint", "itemTextColor", "headerLayout");
	private static final List<String> T113 = list(
			"text", "textColor", "textSize", "textStyle",
			"maxLines", "singleLine", "checked", "buttonTint");
	private static final List<String> T114 = list(
			"text", "textColor", "textSize", "textStyle",
			"maxLines", "singleLine", "checked", "buttonTint");
	private static final List<String> T115 = list(
			"text", "textColor", "textSize", "textStyle",
			"maxLines", "singleLine", "checked", "thumbTint",
			"trackTint", "thumbIcon");
	private static final List<String> T116 = list(
			"values", "valueFrom", "valueTo", "stepSize",
			"thumbColor", "trackColorActive");
	private static final List<String> T117 = list(
			"text", "textColor", "textSize", "textStyle",
			"maxLines", "singleLine", "hint", "inputType",
			"simpleItems", "threshold");
	private static final List<String> T118 = list(
			"dividerColor", "dividerThickness", "dividerInsetStart", "dividerInsetEnd");
	private static final List<String> T119 = list(
			"text", "textColor", "textSize", "textStyle",
			"maxLines", "singleLine", "backgroundTint");
	private static final List<String> T120 = list(
			"text", "textColor", "textSize", "textStyle",
			"maxLines", "singleLine");
	private static final List<String> T121 = list(
			"text", "textColor", "textSize", "textStyle",
			"maxLines", "singleLine", "hint", "inputType");
	private static final List<String> T122 = list(
			"src", "scaleType", "tint");
	private static final List<String> T123 = list(
			"src", "scaleType", "backgroundTint");
	private static final List<String> T124 = list(
			"text", "textColor", "textSize", "textStyle",
			"maxLines", "singleLine", "checked", "buttonTint");
	private static final List<String> T125 = list(
			"text", "textColor", "textSize", "textStyle",
			"maxLines", "singleLine", "checked", "buttonTint");
	private static final List<String> T126 = list(
			"text", "textColor", "textSize", "textStyle",
			"maxLines", "singleLine", "hint", "inputType");
	private static final List<String> T127 = list(
			"text", "textColor", "textSize", "textStyle",
			"maxLines", "singleLine", "hint", "tokenizer");
	private static final List<String> T128 = list(
			"entries", "spinnerMode", "prompt", "dropDownWidth");
	private static final List<String> T129 = list(
			"progress", "max", "thumbTint", "progressTint");
	private static final List<String> T130 = list(
			"rating", "numStars", "stepSize", "isIndicator");
	private static final List<String> T131 = list(
			"text", "textColor", "textSize", "textStyle",
			"maxLines", "singleLine", "checked", "textOn",
			"textOff");
	private static final List<String> T132 = list(
			"text", "textColor", "textSize", "textStyle",
			"maxLines", "singleLine", "checked", "checkMarkTint");
	private static final List<String> T133 = list(
			"title", "subtitle", "titleTextColor", "navigationIcon",
			"logo", "menu");
	private static final List<String> T134 = list(
			"orientation", "weightSum", "gravity", "baselineAligned", "divider",
			"showDividers", "clipChildren", "clipToPadding");
	private static final List<String> T135 = list(
			"text", "textColor", "textSize", "textStyle",
			"maxLines", "singleLine");
	private static final List<String> T136 = list(
			"hint", "text", "icon");

	/** Own attributes of one widget type (empty for unknown types). */
	public static List<String> forType(int type) {
		List<String> base = baseForType(type);
		List<String> extra = EXTRA.get(Integer.valueOf(type));
		if (extra == null || extra.isEmpty()) return base;
		ArrayList<String> out = new ArrayList<String>(base.size() + extra.size());
		for (int i = 0; i < base.size(); i++) out.add(base.get(i));
		for (int i = 0; i < extra.size(); i++) {
			String name = extra.get(i);
			if (!out.contains(name)) out.add(name);
		}
		return out;
	}

	/**
	 * Attributes Sketchware Pro supports for a widget and BlackLogics did not offer yet, per
	 * ViewBean type. Names taken from Sketchware Pro's own sources:
	 * <ul>
	 *   <li>palette defaults — {@code viewBean.inject} in its {@code Icon*PaletteItem}s</li>
	 *   <li>the layout writer — {@code a/a/a/Ox.java} ({@code addAttribute(...)} per type)</li>
	 *   <li>the design-time reader — {@code pro.sketchware.utility.InjectAttributeHandler}
	 *       ({@code getAttributeValueOf(...)} in {@code ViewPane.update*})</li>
	 * </ul>
	 * Merged after the BlackLogics list by {@link #forType(int)}, duplicates dropped.
	 */
	private static final java.util.Map<Integer, List<String>> EXTRA =
			new java.util.HashMap<Integer, List<String>>();

	private static void ex(int type, String... names) {
		EXTRA.put(Integer.valueOf(type), java.util.Arrays.asList(names));
	}

	static {
		// CardView (Sketchware 36) and MaterialCardView (Sketchware 30)
		String[] card = {"cardBackgroundColor", "cardCornerRadius", "cardElevation",
				"cardUseCompatPadding", "cardMaxElevation", "strokeColor", "strokeWidth",
				"contentPadding", "contentPaddingLeft", "contentPaddingTop",
				"contentPaddingRight", "contentPaddingBottom"};
		ex(42, card);
		ex(30, card);
		// CircleImageView (Sketchware 43) — app:civ_*
		ex(47, "civ_border_width", "civ_border_color", "civ_border_overlay",
				"civ_circle_background_color", "src");
		// CollapsingToolbarLayout (Sketchware 37)
		ex(55, "fitsSystemWindows", "layout_scrollFlags", "titleEnabled", "contentScrim",
				"statusBarScrim", "collapsedTitleTextColor", "expandedTitleTextColor",
				"maxLines");
		// LottieAnimationView (Sketchware 44)
		ex(46, "lottie_fileName", "lottie_autoPlay", "lottie_loop", "lottie_speed",
				"lottie_scale", "lottie_renderMode", "scaleType", "layout_centerInParent");
		// MaterialButton (Sketchware 41)
		ex(29, "cornerRadius", "strokeWidth", "strokeColor", "icon", "iconTint", "iconSize",
				"iconGravity", "rippleColor", "backgroundTint");
		// TabLayout (Sketchware 30) — every app:tab* attribute of the Material widget
		String[] tabs = {"tabMode", "tabGravity", "tabIndicatorColor", "tabIndicatorHeight",
				"tabTextColor", "tabSelectedTextColor", "tabIndicatorFullWidth",
				"tabTextAppearance", "tabRippleColor", "tabPaddingStart", "tabPaddingEnd"};
		ex(36, tabs);
		ex(76, tabs);
		// TextInputLayout (Sketchware 38)
		ex(31, "style", "hintEnabled", "errorEnabled", "counterEnabled", "helperText",
				"boxBackgroundMode", "boxStrokeColor", "boxStrokeWidth", "startIconDrawable",
				"endIconDrawable", "passwordToggleEnabled");
		// YouTubePlayerView (Sketchware 45)
		ex(73, "autoPlay", "useWebUi", "showYouTubeButton", "showFullScreenButton",
				"showVideoCurrentTime", "showVideoDuration", "showSeekBar",
				"handleNetworkEvents", "enableAutomaticInitialization");
		// Image widgets — app:srcCompat (Sketchware Pro writes it, AppCompat needs it)
		String[] images = {"src", "srcCompat", "scaleType", "tint", "adjustViewBounds"};
		ex(6, images);
		ex(219, images);
		ex(60, images);
		ex(220, images);
		ex(53, images);
		ex(47, images);
		// Text widgets — android:lines (Sketchware Pro writes it next to maxLines)
		String[] texts = {"text", "textColor", "textSize", "textStyle", "fontFamily", "lines",
				"maxLines", "singleLine", "gravity", "textAllCaps", "ellipsize"};
		ex(3, texts);
		ex(4, texts);
		ex(217, texts);
		ex(232, texts);
		String[] edits = {"text", "hint", "textColor", "textSize", "fontFamily", "lines",
				"maxLines", "singleLine", "inputType", "imeOptions", "textColorHint"};
		ex(5, edits);
		ex(218, edits);
		ex(26, edits);
		ex(110, edits);
		// GridView (Sketchware 25)
		ex(25, "numColumns", "columnWidth", "horizontalSpacing", "verticalSpacing",
				"stretchMode", "gravity");
	}

	private static List<String> baseForType(int type) {
		switch (type) {
			case ViewBean.VIEW_TYPE_WIDGET_MATERIALBUTTON:
				return T29;
			case ViewBean.VIEW_TYPE_WIDGET_FLOATINGACTIONBUTTON:
				return T103;
			case ViewBean.VIEW_TYPE_WIDGET_EXTENDEDFLOATINGACTIONBUTTON:
				return T104;
			case ViewBean.VIEW_TYPE_LAYOUT_MATERIALBUTTONTOGGLEGROUP:
				return T105;
			case ViewBean.VIEW_TYPE_LAYOUT_SEGMENTEDBUTTON:
				return T106;
			case ViewBean.VIEW_TYPE_WIDGET_LINEARPROGRESSINDICATOR:
				return T107;
			case ViewBean.VIEW_TYPE_WIDGET_CIRCULARPROGRESSINDICATOR:
				return T108;
			case ViewBean.VIEW_TYPE_WIDGET_CONTENTLOADINGPROGRESSBAR:
				return T109;
			case ViewBean.VIEW_TYPE_WIDGET_MATERIALCARDVIEW:
				return T30;
			case ViewBean.VIEW_TYPE_WIDGET_MATERIALTOOLBAR:
				// toolbar only — it used to share TabLayout's list, so a Toolbar offered tabMode etc.
				return list("title", "subtitle", "titleTextColor", "subtitleTextColor",
						"navigationIcon", "logo", "menu", "titleTextAppearance", "elevation");
			case ViewBean.VIEW_TYPE_LAYOUT_APPBARLAYOUT:
				return T110;
			case ViewBean.VIEW_TYPE_WIDGET_BOTTOMAPPBAR:
				return list("fabAlignmentMode", "fabCradleMargin", "fabCradleRoundedCornerRadius",
						"backgroundTint", "elevation");
			case ViewBean.VIEW_TYPE_WIDGET_BOTTOMNAVIGATIONVIEW:
				return T35;
			case ViewBean.VIEW_TYPE_WIDGET_NAVIGATIONVIEW:
				return list("menu", "itemIconTint", "itemTextColor", "itemBackground",
						"headerLayout", "itemHorizontalPadding", "elevation");
			case ViewBean.VIEW_TYPE_LAYOUT_DRAWERLAYOUT:
				return T111;
			case ViewBean.VIEW_TYPE_WIDGET_TABLAYOUT:
				return TABLAYOUT;
			case ViewBean.VIEW_TYPE_LAYOUT_NAVIGATIONRAILVIEW:
				return T112;
			case ViewBean.VIEW_TYPE_WIDGET_MATERIALCHECKBOX:
				return T113;
			case ViewBean.VIEW_TYPE_WIDGET_MATERIALRADIOBUTTON:
				return T114;
			case ViewBean.VIEW_TYPE_WIDGET_MATERIALSWITCH:
				return T115;
			case ViewBean.VIEW_TYPE_WIDGET_SWITCHMATERIAL:
				return T37;
			case ViewBean.VIEW_TYPE_WIDGET_CHIP:
				return T33;
			case ViewBean.VIEW_TYPE_WIDGET_CHIPGROUP:
				return T34;
			case ViewBean.VIEW_TYPE_WIDGET_SLIDER:
				return list("value", "valueFrom", "valueTo", "stepSize", "thumbColor",
						"trackColorActive", "trackColorInactive", "haloColor", "tickVisible");
			case ViewBean.VIEW_TYPE_WIDGET_RANGESLIDER:
				return T116;
			case ViewBean.VIEW_TYPE_WIDGET_TEXTINPUTLAYOUT:
				return T31;
			case ViewBean.VIEW_TYPE_WIDGET_TEXTINPUTEDITTEXT:
				return T32;
			case ViewBean.VIEW_TYPE_WIDGET_MATERIALAUTOCOMPLETETEXTVIEW:
				return T117;
			case ViewBean.VIEW_TYPE_WIDGET_SEARCHVIEW:
				return list("queryHint", "iconified", "iconifiedByDefault", "inputType",
						"imeOptions", "maxWidth");
			case ViewBean.VIEW_TYPE_WIDGET_SHAPEABLEIMAGEVIEW:
				return list("shapeAppearance", "strokeWidth", "strokeColor", "scaleType", "src", "tint");
			case ViewBean.VIEW_TYPE_WIDGET_MATERIALDIVIDER:
				return T118;
			case ViewBean.VIEW_TYPE_WIDGET_APPCOMPATBUTTON:
				return T119;
			case ViewBean.VIEW_TYPE_WIDGET_APPCOMPATTEXTVIEW:
				return T120;
			case ViewBean.VIEW_TYPE_WIDGET_APPCOMPATEDITTEXT:
				return T121;
			case ViewBean.VIEW_TYPE_WIDGET_APPCOMPATIMAGEVIEW:
				return T122;
			case ViewBean.VIEW_TYPE_WIDGET_APPCOMPATIMAGEBUTTON:
				return T123;
			case ViewBean.VIEW_TYPE_WIDGET_APPCOMPATCHECKBOX:
				return T124;
			case ViewBean.VIEW_TYPE_WIDGET_APPCOMPATRADIOBUTTON:
				return T125;
			case ViewBean.VIEW_TYPE_WIDGET_APPCOMPATAUTOCOMPLETETEXTVIEW:
				return T126;
			case ViewBean.VIEW_TYPE_WIDGET_APPCOMPATMULTIAUTOCOMPLETETEXTVIEW:
				return T127;
			case ViewBean.VIEW_TYPE_WIDGET_APPCOMPATSPINNER:
				return T128;
			case ViewBean.VIEW_TYPE_WIDGET_APPCOMPATSEEKBAR:
				return T129;
			case ViewBean.VIEW_TYPE_WIDGET_APPCOMPATRATINGBAR:
				return T130;
			case ViewBean.VIEW_TYPE_WIDGET_APPCOMPATTOGGLEBUTTON:
				return T131;
			case ViewBean.VIEW_TYPE_WIDGET_APPCOMPATCHECKEDTEXTVIEW:
				return T132;
			case ViewBean.VIEW_TYPE_WIDGET_SWITCHCOMPAT:
				return T41;
			case ViewBean.VIEW_TYPE_WIDGET_TOOLBAR:
				return T133;
			case ViewBean.VIEW_TYPE_LAYOUT_LINEARLAYOUTCOMPAT:
				return T134;
			case ViewBean.VIEW_TYPE_WIDGET_NESTEDSCROLLVIEW:
				return list("fillViewport", "scrollbars", "fadeScrollbars", "nestedScrollingEnabled");
			case ViewBean.VIEW_TYPE_WIDGET_COORDINATORLAYOUT:
				return list("clipChildren", "clipToPadding", "statusBarBackground");
			case ViewBean.VIEW_TYPE_WIDGET_VIEWPAGER2:
				return list("orientation", "offscreenPageLimit", "userInputEnabled");
			case ViewBean.VIEW_TYPE_WIDGET_MATERIALTEXTVIEW:
				return T135;
			case ViewBean.VIEW_TYPE_WIDGET_SEARCHBAR:
				return T136;
			case ViewBean.VIEW_TYPE_WIDGET_TABITEM:
				return list("text", "icon");
			case 0:
				return list("orientation", "weightSum", "baselineAligned", "divider", "showDividers", "gravity", "clipChildren", "clipToPadding");
			case 1:
				return list("gravity", "clipChildren", "clipToPadding", "keepScreenOn");
			case 2:
				return list("fillViewport", "scrollbars", "fadeScrollbars", "nestedScrollingEnabled");
			case 3:
				return list("text", "textColor", "textSize", "textStyle", "textAllCaps", "fontFamily", "maxLines", "gravity", "backgroundTint", "minWidth", "minHeight");
			case 4:
				return list("text", "textColor", "textSize", "textStyle", "fontFamily", "maxLines", "singleLine", "gravity", "textAllCaps", "ellipsize", "lineSpacingExtra");
			case 5:
				return list("text", "hint", "textColor", "textSize", "fontFamily", "inputType", "maxLines", "singleLine", "imeOptions", "textColorHint", "enabled");
			case 6:
				return list("src", "scaleType", "tint", "adjustViewBounds", "maxWidth", "maxHeight");
			case 7:
				return list("scrollbars", "background", "nestedScrollingEnabled");
			case 8:
				return list("max", "progress", "indeterminate", "progressTint", "indeterminateTint", "progressBarStyle");
			case 9:
				return list("entries", "divider", "dividerHeight", "choiceMode", "listSelector");
			case 10:
				return list("entries", "spinnerMode", "prompt", "dropDownWidth");
			case 11:
				return list("text", "textColor", "textSize", "checked", "buttonTint", "enabled");
			case 12:
				return list("fillViewport", "scrollbars", "fadeScrollbars", "nestedScrollingEnabled");
			case 13:
				return list("text", "textColor", "textSize", "checked", "thumbTint", "trackTint", "showText", "switchPadding");
			case 14:
				return list("max", "progress", "progressTint", "thumbTint", "splitTrack", "enabled");
			case 15:
				return list("firstDayOfWeek", "showWeekNumber", "minDate", "maxDate");
			case 16:
				return list("icon", "backgroundTint", "elevation", "rippleColor", "size");
			case 17:
				return list("adSize", "adUnitId");
			case 18:
				return list("background", "elevation");
			case 19:
				return list("text", "textColor", "textSize", "checked", "buttonTint", "enabled");
			case 20:
				return list("orientation", "checkedButton");
			case 21:
				return list("text", "textOn", "textOff", "textColor", "textSize", "checked", "buttonTint");
			case 22:
				return list("numStars", "rating", "stepSize", "isIndicator", "progressTint");
			case 23:
				return list("minValue", "maxValue", "value", "wrapSelectorWheel", "displayedValues");
			case 24:
				return list("background", "keepScreenOn");
			case 25:
				return list("numColumns", "columnWidth", "horizontalSpacing", "verticalSpacing", "stretchMode", "divider");
			case 26:
				return list("entries", "completionThreshold", "dropDownWidth", "hint", "text");
			case 27:
				return list("datePickerMode", "calendarViewShown", "minDate", "maxDate");
			case 28:
				return list("timePickerMode");
			case 39:
				return list("layoutManager", "spanCount", "reverseLayout", "nestedScrollingEnabled", "clipToPadding");
			case 40:
				return list("background", "keepScreenOn");
			case 42:
				return list("cardCornerRadius", "cardElevation", "cardBackgroundColor", "cardUseCompatPadding", "cardMaxElevation");
			case 43:
				return list("clipChildren", "clipToPadding");
			case 46:
				return list("lottie_fileName", "lottie_autoPlay", "lottie_loop", "lottie_speed", "lottie_scale", "lottie_renderMode");
			case 47:
				return list("civ_border_width", "civ_border_color", "civ_border_overlay", "civ_circle_background_color", "src");
			case 50:
				return list("foreground", "foregroundGravity", "measureAllChildren");
			case 51:
				return list("rowCount", "columnCount", "useDefaultMargins");
			case 52:
				return list("stretchColumns", "shrinkColumns", "collapseColumns");
			case 53:
				return list("src", "scaleType", "tint", "background", "padding");
			case 54:
				return list("entries", "divider", "dividerHeight", "choiceMode", "groupIndicator");
			case 55:
				// CollapsingToolbarLayout has its own attribute set — it used to show only 5 colour
				// keys, so the panel looked empty. These are the ones the widget really has.
				return list("title", "titleEnabled", "contentScrim", "statusBarScrim",
						"scrimAnimationDuration", "scrimVisibleHeightTrigger",
						"collapsedTitleTextColor", "collapsedTitleGravity",
						"expandedTitleTextColor", "expandedTitleGravity",
						"maxLines", "elevation");
			case 56:
				return list("clipChildren", "clipToPadding");
			case 57:
				return list("scrollbars", "background", "nestedScrollingEnabled");
			case 59:
				return list("background", "enabled");
			case 61:
				return list("indicatorColor", "trackColor", "trackThickness", "indicatorSize", "indeterminateAnimationType");
			case 62:
				return list("indicatorColor", "trackColor", "trackThickness", "indicatorDirectionLinear");
			case 63:
				return list("text", "chipIcon", "chipBackgroundColor", "closeIcon", "checkedIcon", "checkable", "chipStrokeColor", "chipCornerRadius");
			case 64:
				return list("text", "chipIcon", "chipBackgroundColor", "closeIcon", "checkedIcon", "checkable", "chipStrokeColor", "chipCornerRadius");
			case 65:
				return list("text", "chipIcon", "chipBackgroundColor", "closeIcon", "checkedIcon", "checkable", "chipStrokeColor", "chipCornerRadius");
			case 67:
				return list("valueFrom", "valueTo", "value", "stepSize", "thumbColor", "trackColorActive", "trackColorInactive", "tickVisible");
			case 68:
				return list("background");
			case 69:
				return list("background");
			case 70:
				return list("otpCount", "otpTextColor", "background");
			case 71:
				return list("background", "elevation");
			case 72:
				return list("badge_text", "badge_backgroundColor", "badge_textColor");
			case 73:
				return list("background", "keepScreenOn");
			case 74:
				return list("background", "keepScreenOn");
			case 75:
				return list("background");
			case 76:
				return TABLAYOUT;
			case 78:
				return list("firstDayOfWeek", "showWeekNumber", "minDate", "maxDate");
			case 79:
				return list("background");
			case 80:
				return list("background");
			case 81:
				return list("entries", "spinnerMode", "prompt");
			case 82:
				return list("background", "elevation");
			case 83:
				return list("background", "elevation");
			case 84:
				return list("background", "elevation");
			case 85:
				return list("background", "elevation");
			case 86:
				return list("background", "keepScreenOn");
			case 87:
				return list("background");
			case 88:
				return list("background");
			case 89:
				return list("background");
			case 90:
				return list("entries", "spinnerMode", "prompt");
			case 91:
				return list("orientation", "checkedButton");
			case 92:
				return list("text", "textColor", "textSize", "checked", "buttonTint");
			case 94:
				return list("text", "hint", "inputType", "maxLines", "textColorHint");
			case 95:
				return list("clipChildren", "clipToPadding");
			case 96:
				return list("foreground", "foregroundGravity", "measureAllChildren");
			case 97:
				return list("clipChildren", "clipToPadding");
			case 98:
				return list("clipChildren", "clipToPadding");
			case 100:
				return list("background");
			case 101:
				return list("background", "textColor", "textSize");
			case 102:
				return list("background", "minWidth", "minHeight");
			case 103:
				return list("background", "minWidth", "minHeight");
			case 104:
				return list("elevation", "liftOnScroll", "background");
			case 105:
				return list("drawerElevation");
			case 106:
				return list("format", "countDown", "textColor", "textSize");
			case 108:
				return list("orientation", "layout_constraintGuide_begin", "layout_constraintGuide_end",
						"layout_constraintGuide_percent");
			case 234:
				return list("barrierDirection", "constraint_referenced_ids", "barrierMargin", "barrierAllowsGoneWidgets");
			case 235:
				return list("constraint_referenced_ids", "flow_wrapMode", "flow_horizontalStyle", "flow_verticalStyle",
						"flow_horizontalGap", "flow_verticalGap", "flow_maxElementsWrap", "flow_horizontalAlign",
						"flow_verticalAlign", "flow_horizontalBias", "flow_verticalBias");
			case 236:
				return list("constraint_referenced_ids");
			case 109:
				return list("background");
			case 110:
				return list("entries", "completionThreshold", "dropDownWidth", "hint", "text");
			case 111:
				return list("text", "checkMark", "checked", "textColor", "textSize");
			case 112:
				return list("dividerThickness", "dividerColor", "dividerInsetStart", "dividerInsetEnd");
			case 113:
				return list("buttonSize", "colorScheme");
			default:
				return new ArrayList<String>();
		}
	}

	/** Editor attribute name -> real XML key ("text" -> "android:text", "cardElevation" -> "app:cardElevation"). */
	public static String xmlKey(String attribute) {
		if (attribute == null) return null;
		if (attribute.indexOf(':') > 0) return attribute;
		if ("text".equals(attribute)) return "android:text";
		if ("textSize".equals(attribute)) return "android:textSize";
		if ("textColor".equals(attribute)) return "android:textColor";
		if ("textStyle".equals(attribute)) return "android:textStyle";
		if ("fontFamily".equals(attribute)) return "android:fontFamily";
		if ("textColorHint".equals(attribute)) return "android:textColorHint";
		if ("hint".equals(attribute)) return "android:hint";
		if ("inputType".equals(attribute)) return "android:inputType";
		if ("imeOptions".equals(attribute)) return "android:imeOptions";
		if ("maxLines".equals(attribute)) return "android:maxLines";
		if ("singleLine".equals(attribute)) return "android:singleLine";
		if ("textAllCaps".equals(attribute)) return "android:textAllCaps";
		if ("ellipsize".equals(attribute)) return "android:ellipsize";
		if ("lineSpacingExtra".equals(attribute)) return "android:lineSpacingExtra";
		if ("lineSpacing".equals(attribute)) return "android:lineSpacing";
		if ("gravity".equals(attribute)) return "android:gravity";
		if ("layout_gravity".equals(attribute)) return "android:layout_gravity";
		if ("weight".equals(attribute)) return "android:weight";
		if ("maxWidth".equals(attribute)) return "android:maxWidth";
		if ("maxHeight".equals(attribute)) return "android:maxHeight";
		if ("minWidth".equals(attribute)) return "android:minWidth";
		if ("minHeight".equals(attribute)) return "android:minHeight";
		if ("padding".equals(attribute)) return "android:padding";
		if ("background".equals(attribute)) return "android:background";
		if ("src".equals(attribute)) return "android:src";
		if ("tint".equals(attribute)) return "android:tint";
		if ("scaleType".equals(attribute)) return "android:scaleType";
		if ("adjustViewBounds".equals(attribute)) return "android:adjustViewBounds";
		if ("visibility".equals(attribute)) return "android:visibility";
		if ("alpha".equals(attribute)) return "android:alpha";
		if ("enabled".equals(attribute)) return "android:enabled";
		if ("clickable".equals(attribute)) return "android:clickable";
		if ("focusable".equals(attribute)) return "android:focusable";
		if ("contentDescription".equals(attribute)) return "android:contentDescription";
		if ("elevation".equals(attribute)) return "android:elevation";
		if ("orientation".equals(attribute)) return "android:orientation";
		if ("weightSum".equals(attribute)) return "android:weightSum";
		if ("baselineAligned".equals(attribute)) return "android:baselineAligned";
		if ("divider".equals(attribute)) return "android:divider";
		if ("showDividers".equals(attribute)) return "android:showDividers";
		if ("clipChildren".equals(attribute)) return "android:clipChildren";
		if ("clipToPadding".equals(attribute)) return "android:clipToPadding";
		if ("foreground".equals(attribute)) return "android:foreground";
		if ("foregroundGravity".equals(attribute)) return "android:foregroundGravity";
		if ("measureAllChildren".equals(attribute)) return "android:measureAllChildren";
		if ("fillViewport".equals(attribute)) return "android:fillViewport";
		if ("scrollbars".equals(attribute)) return "android:scrollbars";
		if ("fadeScrollbars".equals(attribute)) return "android:fadeScrollbars";
		if ("nestedScrollingEnabled".equals(attribute)) return "android:nestedScrollingEnabled";
		if ("keepScreenOn".equals(attribute)) return "android:keepScreenOn";
		if ("max".equals(attribute)) return "android:max";
		if ("progress".equals(attribute)) return "android:progress";
		if ("indeterminate".equals(attribute)) return "android:indeterminate";
		if ("progressTint".equals(attribute)) return "android:progressTint";
		if ("indeterminateTint".equals(attribute)) return "android:indeterminateTint";
		if ("progressBarStyle".equals(attribute)) return "android:progressBarStyle";
		if ("thumbTint".equals(attribute)) return "android:thumbTint";
		if ("trackTint".equals(attribute)) return "android:trackTint";
		if ("buttonTint".equals(attribute)) return "android:buttonTint";
		if ("splitTrack".equals(attribute)) return "android:splitTrack";
		if ("showText".equals(attribute)) return "android:showText";
		if ("switchPadding".equals(attribute)) return "android:switchPadding";
		if ("textOn".equals(attribute)) return "android:textOn";
		if ("textOff".equals(attribute)) return "android:textOff";
		if ("checked".equals(attribute)) return "android:checked";
		if ("checkMark".equals(attribute)) return "android:checkMark";
		if ("entries".equals(attribute)) return "android:entries";
		if ("spinnerMode".equals(attribute)) return "android:spinnerMode";
		if ("prompt".equals(attribute)) return "android:prompt";
		if ("dividerHeight".equals(attribute)) return "android:dividerHeight";
		if ("choiceMode".equals(attribute)) return "android:choiceMode";
		if ("listSelector".equals(attribute)) return "android:listSelector";
		if ("groupIndicator".equals(attribute)) return "android:groupIndicator";
		if ("numColumns".equals(attribute)) return "android:numColumns";
		if ("columnWidth".equals(attribute)) return "android:columnWidth";
		if ("horizontalSpacing".equals(attribute)) return "android:horizontalSpacing";
		if ("verticalSpacing".equals(attribute)) return "android:verticalSpacing";
		if ("stretchMode".equals(attribute)) return "android:stretchMode";
		if ("rowCount".equals(attribute)) return "android:rowCount";
		if ("columnCount".equals(attribute)) return "android:columnCount";
		if ("useDefaultMargins".equals(attribute)) return "android:useDefaultMargins";
		if ("stretchColumns".equals(attribute)) return "android:stretchColumns";
		if ("shrinkColumns".equals(attribute)) return "android:shrinkColumns";
		if ("collapseColumns".equals(attribute)) return "android:collapseColumns";
		if ("completionThreshold".equals(attribute)) return "android:completionThreshold";
		if ("dropDownWidth".equals(attribute)) return "android:dropDownWidth";
		if ("numStars".equals(attribute)) return "android:numStars";
		if ("rating".equals(attribute)) return "android:rating";
		if ("stepSize".equals(attribute)) return "android:stepSize";
		if ("isIndicator".equals(attribute)) return "android:isIndicator";
		if ("wrapSelectorWheel".equals(attribute)) return "android:wrapSelectorWheel";
		if ("displayedValues".equals(attribute)) return "android:displayedValues";
		if ("minValue".equals(attribute)) return "android:minValue";
		if ("maxValue".equals(attribute)) return "android:maxValue";
		if ("firstDayOfWeek".equals(attribute)) return "android:firstDayOfWeek";
		if ("showWeekNumber".equals(attribute)) return "android:showWeekNumber";
		if ("minDate".equals(attribute)) return "android:minDate";
		if ("maxDate".equals(attribute)) return "android:maxDate";
		if ("datePickerMode".equals(attribute)) return "android:datePickerMode";
		if ("calendarViewShown".equals(attribute)) return "android:calendarViewShown";
		if ("timePickerMode".equals(attribute)) return "android:timePickerMode";
		if ("format".equals(attribute)) return "android:format";
		if ("countDown".equals(attribute)) return "android:countDown";
		if ("cardCornerRadius".equals(attribute)) return "app:cardCornerRadius";
		if ("cardElevation".equals(attribute)) return "app:cardElevation";
		if ("cardBackgroundColor".equals(attribute)) return "app:cardBackgroundColor";
		if ("cardUseCompatPadding".equals(attribute)) return "app:cardUseCompatPadding";
		if ("cardMaxElevation".equals(attribute)) return "app:cardMaxElevation";
		if ("cornerRadius".equals(attribute)) return "app:cornerRadius";
		if ("strokeColor".equals(attribute)) return "app:strokeColor";
		if ("strokeWidth".equals(attribute)) return "app:strokeWidth";
		if ("backgroundTint".equals(attribute)) return "app:backgroundTint";
		if ("rippleColor".equals(attribute)) return "app:rippleColor";
		if ("icon".equals(attribute)) return "app:icon";
		if ("iconTint".equals(attribute)) return "app:iconTint";
		if ("iconSize".equals(attribute)) return "app:iconSize";
		if ("iconPadding".equals(attribute)) return "app:iconPadding";
		if ("iconGravity".equals(attribute)) return "app:iconGravity";
		if ("insetTop".equals(attribute)) return "app:insetTop";
		if ("insetBottom".equals(attribute)) return "app:insetBottom";
		if ("chipIcon".equals(attribute)) return "app:chipIcon";
		if ("chipBackgroundColor".equals(attribute)) return "app:chipBackgroundColor";
		if ("chipStrokeColor".equals(attribute)) return "app:chipStrokeColor";
		if ("chipStrokeWidth".equals(attribute)) return "app:chipStrokeWidth";
		if ("chipCornerRadius".equals(attribute)) return "app:chipCornerRadius";
		if ("chipIconTint".equals(attribute)) return "app:chipIconTint";
		if ("chipIconSize".equals(attribute)) return "app:chipIconSize";
		if ("checkedIcon".equals(attribute)) return "app:checkedIcon";
		if ("checkedIconTint".equals(attribute)) return "app:checkedIconTint";
		if ("closeIcon".equals(attribute)) return "app:closeIcon";
		if ("closeIconTint".equals(attribute)) return "app:closeIconTint";
		if ("checkable".equals(attribute)) return "app:checkable";
		if ("singleSelection".equals(attribute)) return "app:singleSelection";
		if ("selectionRequired".equals(attribute)) return "app:selectionRequired";
		if ("chipSpacing".equals(attribute)) return "app:chipSpacing";
		if ("chipSpacingHorizontal".equals(attribute)) return "app:chipSpacingHorizontal";
		if ("chipSpacingVertical".equals(attribute)) return "app:chipSpacingVertical";
		if ("boxBackgroundMode".equals(attribute)) return "app:boxBackgroundMode";
		if ("boxStrokeColor".equals(attribute)) return "app:boxStrokeColor";
		if ("boxStrokeWidth".equals(attribute)) return "app:boxStrokeWidth";
		if ("boxCornerRadiusTopStart".equals(attribute)) return "app:boxCornerRadiusTopStart";
		if ("boxCornerRadiusTopEnd".equals(attribute)) return "app:boxCornerRadiusTopEnd";
		if ("boxCornerRadiusBottomStart".equals(attribute)) return "app:boxCornerRadiusBottomStart";
		if ("boxCornerRadiusBottomEnd".equals(attribute)) return "app:boxCornerRadiusBottomEnd";
		if ("startIconDrawable".equals(attribute)) return "app:startIconDrawable";
		if ("endIconMode".equals(attribute)) return "app:endIconMode";
		if ("hintEnabled".equals(attribute)) return "app:hintEnabled";
		if ("hintTextColor".equals(attribute)) return "app:hintTextColor";
		if ("helperText".equals(attribute)) return "app:helperText";
		if ("errorEnabled".equals(attribute)) return "app:errorEnabled";
		if ("counterEnabled".equals(attribute)) return "app:counterEnabled";
		if ("prefixText".equals(attribute)) return "app:prefixText";
		if ("suffixText".equals(attribute)) return "app:suffixText";
		if ("valueFrom".equals(attribute)) return "app:valueFrom";
		if ("valueTo".equals(attribute)) return "app:valueTo";
		if ("thumbColor".equals(attribute)) return "app:thumbColor";
		if ("trackColorActive".equals(attribute)) return "app:trackColorActive";
		if ("trackColorInactive".equals(attribute)) return "app:trackColorInactive";
		if ("tickVisible".equals(attribute)) return "app:tickVisible";
		if ("layoutManager".equals(attribute)) return "app:layoutManager";
		if ("spanCount".equals(attribute)) return "app:spanCount";
		if ("reverseLayout".equals(attribute)) return "app:reverseLayout";
		if ("liftOnScroll".equals(attribute)) return "app:liftOnScroll";
		if ("drawerElevation".equals(attribute)) return "app:drawerElevation";
		if ("dividerThickness".equals(attribute)) return "app:dividerThickness";
		if ("dividerInsetStart".equals(attribute)) return "app:dividerInsetStart";
		if ("dividerInsetEnd".equals(attribute)) return "app:dividerInsetEnd";
		if ("indicatorColor".equals(attribute)) return "app:indicatorColor";
		if ("trackColor".equals(attribute)) return "app:trackColor";
		if ("trackThickness".equals(attribute)) return "app:trackThickness";
		if ("indicatorSize".equals(attribute)) return "app:indicatorSize";
		if ("indeterminateAnimationType".equals(attribute)) return "app:indeterminateAnimationType";
		if ("contentScrim".equals(attribute)) return "app:contentScrim";
		if ("titleEnabled".equals(attribute)) return "app:titleEnabled";
		if ("scrimAnimationDuration".equals(attribute)) return "app:scrimAnimationDuration";
		if ("badge_text".equals(attribute)) return "app:badge_text";
		if ("badge_backgroundColor".equals(attribute)) return "app:badge_backgroundColor";
		if ("badge_textColor".equals(attribute)) return "app:badge_textColor";
		if ("civ_border_width".equals(attribute)) return "app:civ_border_width";
		if ("civ_border_color".equals(attribute)) return "app:civ_border_color";
		if ("civ_border_overlay".equals(attribute)) return "app:civ_border_overlay";
		if ("civ_circle_background_color".equals(attribute)) return "app:civ_circle_background_color";
		if ("lottie_fileName".equals(attribute)) return "app:lottie_fileName";
		if ("lottie_autoPlay".equals(attribute)) return "app:lottie_autoPlay";
		if ("lottie_loop".equals(attribute)) return "app:lottie_loop";
		if ("lottie_speed".equals(attribute)) return "app:lottie_speed";
		if ("lottie_scale".equals(attribute)) return "app:lottie_scale";
		if ("lottie_renderMode".equals(attribute)) return "app:lottie_renderMode";
		if ("otpCount".equals(attribute)) return "app:otpCount";
		if ("otpTextColor".equals(attribute)) return "app:otpTextColor";
		if ("buttonSize".equals(attribute)) return "app:buttonSize";
		if ("colorScheme".equals(attribute)) return "app:colorScheme";
		if ("thumbIcon".equals(attribute)) return "app:thumbIcon";
		if ("thumbIconTint".equals(attribute)) return "app:thumbIconTint";
		if ("trackDecorationTint".equals(attribute)) return "app:trackDecorationTint";
		if ("fabCradleMargin".equals(attribute)) return "app:fabCradleMargin";
		if ("fabAlignmentMode".equals(attribute)) return "app:fabAlignmentMode";
		// ---- namespaces that used to fall through as a bare name --------------------
		// A bare name was written as android:<name> by the XML generator, which is not an
		// attribute of the widget at all (so the value never reached the layout).
		if ("menu".equals(attribute)) return "app:menu";
		if ("navigationIcon".equals(attribute)) return "app:navigationIcon";
		if ("logo".equals(attribute)) return "app:logo";
		if ("title".equals(attribute)) return "app:title";
		if ("subtitle".equals(attribute)) return "app:subtitle";
		if ("titleTextColor".equals(attribute)) return "app:titleTextColor";
		if ("subtitleTextColor".equals(attribute)) return "app:subtitleTextColor";
		if ("titleTextAppearance".equals(attribute)) return "app:titleTextAppearance";
		if ("headerLayout".equals(attribute)) return "app:headerLayout";
		if ("itemIconTint".equals(attribute)) return "app:itemIconTint";
		if ("itemTextColor".equals(attribute)) return "app:itemTextColor";
		if ("itemBackground".equals(attribute)) return "app:itemBackground";
		if ("itemRippleColor".equals(attribute)) return "app:itemRippleColor";
		if ("itemHorizontalPadding".equals(attribute)) return "app:itemHorizontalPadding";
		if ("labelVisibilityMode".equals(attribute)) return "app:labelVisibilityMode";
		if ("tabMode".equals(attribute)) return "app:tabMode";
		if ("tabGravity".equals(attribute)) return "app:tabGravity";
		if ("tabIndicatorColor".equals(attribute)) return "app:tabIndicatorColor";
		if ("tabIndicatorHeight".equals(attribute)) return "app:tabIndicatorHeight";
		if ("tabTextColor".equals(attribute)) return "app:tabTextColor";
		if ("tabSelectedTextColor".equals(attribute)) return "app:tabSelectedTextColor";
		if ("tabIndicatorFullWidth".equals(attribute)) return "app:tabIndicatorFullWidth";
		if ("tabTextAppearance".equals(attribute)) return "app:tabTextAppearance";
		if ("srcCompat".equals(attribute)) return "app:srcCompat";
		if ("lines".equals(attribute)) return "android:lines";
		if ("contentPadding".equals(attribute)) return "app:contentPadding";
		if ("contentPaddingLeft".equals(attribute)) return "app:contentPaddingLeft";
		if ("contentPaddingTop".equals(attribute)) return "app:contentPaddingTop";
		if ("contentPaddingRight".equals(attribute)) return "app:contentPaddingRight";
		if ("contentPaddingBottom".equals(attribute)) return "app:contentPaddingBottom";
		if ("tabRippleColor".equals(attribute)) return "app:tabRippleColor";
		if ("tabPaddingStart".equals(attribute)) return "app:tabPaddingStart";
		if ("tabPaddingEnd".equals(attribute)) return "app:tabPaddingEnd";
		if ("fitsSystemWindows".equals(attribute)) return "android:fitsSystemWindows";
		if ("layout_scrollFlags".equals(attribute)) return "app:layout_scrollFlags";
		if ("layout_centerInParent".equals(attribute)) return "android:layout_centerInParent";
		if ("style".equals(attribute)) return "style";
		if ("passwordToggleEnabled".equals(attribute)) return "app:passwordToggleEnabled";
		// YouTubePlayerView (Sketchware Pro palette defaults)
		if ("autoPlay".equals(attribute)) return "app:autoPlay";
		if ("useWebUi".equals(attribute)) return "app:useWebUi";
		if ("showYouTubeButton".equals(attribute)) return "app:showYouTubeButton";
		if ("showFullScreenButton".equals(attribute)) return "app:showFullScreenButton";
		if ("showVideoCurrentTime".equals(attribute)) return "app:showVideoCurrentTime";
		if ("showVideoDuration".equals(attribute)) return "app:showVideoDuration";
		if ("showSeekBar".equals(attribute)) return "app:showSeekBar";
		if ("handleNetworkEvents".equals(attribute)) return "app:handleNetworkEvents";
		if ("enableAutomaticInitialization".equals(attribute)) return "app:enableAutomaticInitialization";
		if ("queryHint".equals(attribute)) return "app:queryHint";
		if ("iconifiedByDefault".equals(attribute) || "iconified".equals(attribute)) return "app:iconifiedByDefault";
		if ("scrimColor".equals(attribute)) return "app:scrimColor";
		if ("statusBarScrim".equals(attribute)) return "app:statusBarScrim";
		if ("collapsedTitleGravity".equals(attribute)) return "app:collapsedTitleGravity";
		if ("collapsedTitleTextColor".equals(attribute)) return "app:collapsedTitleTextColor";
		if ("expandedTitleGravity".equals(attribute)) return "app:expandedTitleGravity";
		if ("expandedTitleTextColor".equals(attribute)) return "app:expandedTitleTextColor";
		if ("scrimVisibleHeightTrigger".equals(attribute)) return "app:scrimVisibleHeightTrigger";
		if ("dividerColor".equals(attribute)) return "app:dividerColor";
		if ("haloColor".equals(attribute)) return "app:haloColor";
		if ("shapeAppearance".equals(attribute)) return "app:shapeAppearance";
		if ("checkMarkTint".equals(attribute)) return "app:checkMarkTint";
		if ("endIconDrawable".equals(attribute)) return "app:endIconDrawable";
		if ("adSize".equals(attribute)) return "app:adSize";
		if ("adUnitId".equals(attribute)) return "app:adUnitId";
		if ("simpleItems".equals(attribute)) return "app:simpleItems";
		if ("userInputEnabled".equals(attribute)) return "app:userInputEnabled";
		if ("currentItem".equals(attribute)) return "app:currentItem";
		if ("indicatorDirectionLinear".equals(attribute)) return "app:indicatorDirectionLinear";
		if ("fabCradleRoundedCornerRadius".equals(attribute)) return "app:fabCradleRoundedCornerRadius";
		if ("checkedButton".equals(attribute)) return "android:checkedButton";
		if ("threshold".equals(attribute)) return "android:threshold";
		if ("tokenizer".equals(attribute)) return "android:tokenizer";
		if ("value".equals(attribute)) return "android:value";
		if ("values".equals(attribute)) return "android:values";
		if ("fitSystemWindows".equals(attribute)) return "android:fitSystemWindows";
		return attribute;
	}

	/** Current value of an attribute, for the row's right hand side. */
	public static String value(ViewBean bean, String attribute) {
		if (bean == null || attribute == null) return "";
		try {
			if (TEXT.equals(attribute)) return bean.text == null || bean.text.text == null ? "" : bean.text.text;
			if (TEXT_SIZE.equals(attribute)) return String.valueOf(bean.text == null ? 0 : bean.text.textSize);
			if (TEXT_COLOR.equals(attribute)) return "#" + Integer.toHexString(bean.text == null ? 0 : bean.text.textColor);
			if (SRC.equals(attribute) || ICON.equals(attribute) || IMAGE.equals(attribute))
				return bean.image == null ? "" : String.valueOf(bean.image.resName);
			if (CHECKED.equals(attribute)) return bean.checked == 1 ? "true" : "false";
			if ("customView".equals(attribute)) return bean.customView == null ? "" : bean.customView;
			if ("hint".equals(attribute)) return bean.text == null || bean.text.hint == null ? "" : bean.text.hint;
			if ("textStyle".equals(attribute)) return String.valueOf(bean.text == null ? 0 : bean.text.textType);
			if (PROGRESS.equals(attribute)) return String.valueOf(bean.progress);
			if (RATING.equals(attribute)) return String.valueOf(bean.progress);
			if (VALUE.equals(attribute)) return String.valueOf(bean.progress);
		} catch (Throwable ignore) {
		}
		// Widget attributes live in WidgetAttrBean / the attrs map (keys are "app:name").
		// Without this every Material attribute chip showed "—" even when it had a value.
		try {
			String[] keys = new String[]{"app:" + attribute, attribute, "android:" + attribute};
			for (int i = 0; i < keys.length; i++) {
				String value = null;
				if (bean.attr != null) {
					try {
						value = bean.attr.get(keys[i]);
					} catch (Throwable ignored) {
					}
				}
				if ((value == null || value.length() == 0) && bean.attrs != null) {
					try {
						value = bean.attrs.get(keys[i]);
					} catch (Throwable ignored) {
					}
				}
				if (value != null && value.length() > 0) return value;
			}
		} catch (Throwable ignore) {
		}
		return "";
	}

	/** Readable label: "cornerRadius" -> "Corner radius". */
	public static String label(String attribute) {
		if (attribute == null || attribute.length() == 0) return "";
		String known = KNOWN.get(attribute);
		if (known != null) return known;
		StringBuilder out = new StringBuilder();
		out.append(Character.toUpperCase(attribute.charAt(0)));
		for (int i = 1; i < attribute.length(); i++) {
			char c = attribute.charAt(i);
			if (Character.isUpperCase(c)) out.append(' ');
			out.append(Character.toLowerCase(c));
		}
		return out.toString();
	}

	private static final java.util.HashMap<String, String> KNOWN = new java.util.HashMap<String, String>();

	static {
		KNOWN.put("backgroundTint", "Background tint");
		KNOWN.put("adjustViewBounds", "Adjust view bounds");
		KNOWN.put("background", "Background");
		KNOWN.put("badge_backgroundColor", "Badge background");
		KNOWN.put("badge_text", "Badge text");
		KNOWN.put("badge_textColor", "Badge text color");
		KNOWN.put("buttonSize", "Button size");
		KNOWN.put("calendarViewShown", "Calendar view");
		KNOWN.put("checkMark", "Check mark");
		KNOWN.put("choiceMode", "Choice mode");
		KNOWN.put("civ_border_color", "Border color");
		KNOWN.put("civ_border_overlay", "Border overlay");
		KNOWN.put("civ_border_width", "Border width");
		KNOWN.put("civ_circle_background_color", "Circle background");
		KNOWN.put("collapseColumns", "Collapse columns");
		KNOWN.put("colorScheme", "Color scheme");
		KNOWN.put("columnCount", "Column count");
		KNOWN.put("columnWidth", "Column width");
		KNOWN.put("completionThreshold", "Completion threshold");
		KNOWN.put("contentScrim", "Content scrim");
		KNOWN.put("countDown", "Count down");
		KNOWN.put("customView", "Custom view");
		KNOWN.put("datePickerMode", "Date picker mode");
		KNOWN.put("displayedValues", "Displayed values");
		KNOWN.put("dividerHeight", "Divider height");
		KNOWN.put("dropDownWidth", "Drop-down width");
		KNOWN.put("ellipsize", "Ellipsize");
		KNOWN.put("enabled", "Enabled");
		KNOWN.put("fadeScrollbars", "Fade scrollbars");
		KNOWN.put("firstDayOfWeek", "First day of week");
		KNOWN.put("foreground", "Foreground");
		KNOWN.put("foregroundGravity", "Foreground gravity");
		KNOWN.put("format", "Format");
		KNOWN.put("groupIndicator", "Group indicator");
		KNOWN.put("horizontalSpacing", "Horizontal spacing");
		KNOWN.put("indeterminateAnimationType", "Animation type");
		KNOWN.put("indeterminateTint", "Indeterminate tint");
		KNOWN.put("layoutManager", "Layout manager");
		KNOWN.put("lineSpacing", "Line spacing");
		KNOWN.put("lineSpacingExtra", "Line spacing");
		KNOWN.put("listSelector", "List selector");
		KNOWN.put("lottie_autoPlay", "Auto play");
		KNOWN.put("lottie_fileName", "Lottie file");
		KNOWN.put("lottie_loop", "Loop");
		KNOWN.put("lottie_renderMode", "Render mode");
		KNOWN.put("lottie_scale", "Scale");
		KNOWN.put("lottie_speed", "Speed");
		KNOWN.put("maxDate", "Max date");
		KNOWN.put("maxHeight", "Max height");
		KNOWN.put("maxValue", "Max value");
		KNOWN.put("maxWidth", "Max width");
		KNOWN.put("measureAllChildren", "Measure all children");
		KNOWN.put("minDate", "Min date");
		KNOWN.put("minHeight", "Min height");
		KNOWN.put("minValue", "Min value");
		KNOWN.put("minWidth", "Min width");
		KNOWN.put("nestedScrollingEnabled", "Nested scrolling");
		KNOWN.put("numColumns", "Columns");
		KNOWN.put("otpCount", "OTP count");
		KNOWN.put("otpTextColor", "OTP text color");
		KNOWN.put("padding", "Padding");
		KNOWN.put("progressBarStyle", "Progress style");
		KNOWN.put("prompt", "Prompt");
		KNOWN.put("reverseLayout", "Reverse layout");
		KNOWN.put("rowCount", "Row count");
		KNOWN.put("scrimAnimationDuration", "Scrim duration");
		KNOWN.put("scrollbars", "Scrollbars");
		KNOWN.put("showDividers", "Show dividers");
		KNOWN.put("showWeekNumber", "Show week number");
		KNOWN.put("shrinkColumns", "Shrink columns");
		KNOWN.put("spanCount", "Span count");
		KNOWN.put("splitTrack", "Split track");
		KNOWN.put("stretchColumns", "Stretch columns");
		KNOWN.put("stretchMode", "Stretch mode");
		KNOWN.put("switchPadding", "Switch padding");
		KNOWN.put("textAllCaps", "All caps");
		KNOWN.put("textColorHint", "Hint color");
		KNOWN.put("tickVisible", "Show ticks");
		KNOWN.put("timePickerMode", "Time picker mode");
		KNOWN.put("titleEnabled", "Title enabled");
		KNOWN.put("useDefaultMargins", "Default margins");
		KNOWN.put("verticalSpacing", "Vertical spacing");
		KNOWN.put("weightSum", "Weight sum");
		KNOWN.put("wrapSelectorWheel", "Wrap selector");
		KNOWN.put("baselineAligned", "Baseline aligned");
		KNOWN.put("boxBackgroundMode", "Box background");
		KNOWN.put("boxCornerRadiusBottomEnd", "Corner bottom end");
		KNOWN.put("boxCornerRadiusBottomStart", "Corner bottom start");
		KNOWN.put("boxCornerRadiusTopEnd", "Corner top end");
		KNOWN.put("boxCornerRadiusTopStart", "Corner top start");
		KNOWN.put("boxStrokeColor", "Box stroke colour");
		KNOWN.put("boxStrokeWidth", "Box stroke width");
		KNOWN.put("buttonTint", "Button tint");
		KNOWN.put("cardBackgroundColor", "Card background");
		KNOWN.put("cardElevation", "Card elevation");
		KNOWN.put("checkMarkTint", "Check tint");
		KNOWN.put("checkable", "Checkable");
		KNOWN.put("checked", "Checked");
		KNOWN.put("checkedButton", "Checked button");
		KNOWN.put("chipBackgroundColor", "Chip background");
		KNOWN.put("chipCornerRadius", "Chip corner radius");
		KNOWN.put("chipIcon", "Chip icon");
		KNOWN.put("chipIconTint", "Chip icon tint");
		KNOWN.put("chipSpacingHorizontal", "Spacing horizontal");
		KNOWN.put("chipSpacingVertical", "Spacing vertical");
		KNOWN.put("chipStrokeColor", "Chip stroke colour");
		KNOWN.put("chipStrokeWidth", "Chip stroke width");
		KNOWN.put("closeIcon", "Close icon");
		KNOWN.put("cornerRadius", "Corner radius");
		KNOWN.put("counterEnabled", "Counter enabled");
		KNOWN.put("currentItem", "Current item");
		KNOWN.put("divider", "Divider");
		KNOWN.put("dividerColor", "Divider colour");
		KNOWN.put("dividerInsetEnd", "Inset end");
		KNOWN.put("dividerInsetStart", "Inset start");
		KNOWN.put("dividerThickness", "Divider thickness");
		KNOWN.put("drawerElevation", "Drawer elevation");
		KNOWN.put("elevation", "Elevation");
		KNOWN.put("endIconDrawable", "End icon");
		KNOWN.put("entries", "Entries");
		KNOWN.put("error", "Error");
		KNOWN.put("errorEnabled", "Error enabled");
		KNOWN.put("errorText", "Error text");
		KNOWN.put("fabAlignmentMode", "FAB alignment");
		KNOWN.put("fabCradleMargin", "FAB cradle margin");
		KNOWN.put("fabCradleRoundedCornerRadius", "FAB cradle radius");
		KNOWN.put("fillViewport", "Fill viewport");
		KNOWN.put("fontFamily", "Font family");
		KNOWN.put("srcCompat", "Image (srcCompat)");
		KNOWN.put("lines", "Lines");
		KNOWN.put("contentPadding", "Content padding");
		KNOWN.put("contentPaddingLeft", "Content padding left");
		KNOWN.put("contentPaddingTop", "Content padding top");
		KNOWN.put("contentPaddingRight", "Content padding right");
		KNOWN.put("contentPaddingBottom", "Content padding bottom");
		KNOWN.put("fitSystemWindows", "Fit system windows");
		KNOWN.put("gravity", "Gravity");
		KNOWN.put("haloColor", "Halo colour");
		KNOWN.put("headerLayout", "Header layout");
		KNOWN.put("helperText", "Helper text");
		KNOWN.put("hint", "Hint");
		KNOWN.put("hintEnabled", "Hint enabled");
		KNOWN.put("icon", "Icon");
		KNOWN.put("iconGravity", "Icon gravity");
		KNOWN.put("iconTint", "Icon tint");
		KNOWN.put("iconified", "Iconified");
		KNOWN.put("iconifiedByDefault", "Iconified by default");
		KNOWN.put("imeOptions", "IME options");
		KNOWN.put("indeterminate", "Indeterminate");
		KNOWN.put("indicatorColor", "Indicator colour");
		KNOWN.put("indicatorSize", "Indicator size");
		KNOWN.put("inputType", "Input type");
		KNOWN.put("isIndicator", "Indicator only");
		KNOWN.put("itemBackground", "Item background");
		KNOWN.put("itemIconTint", "Item icon tint");
		KNOWN.put("itemRippleColor", "Item ripple");
		KNOWN.put("itemTextColor", "Item text colour");
		KNOWN.put("labelVisibilityMode", "Label visibility");
		KNOWN.put("layout", "Layout");
		KNOWN.put("layout_behavior", "Layout behaviour");
		KNOWN.put("liftOnScroll", "Lift on scroll");
		KNOWN.put("logo", "Logo");
		KNOWN.put("max", "Maximum");
		KNOWN.put("maxLines", "Max lines");
		KNOWN.put("menu", "Menu");
		KNOWN.put("navigationIcon", "Navigation icon");
		KNOWN.put("numStars", "Number of stars");
		KNOWN.put("orientation", "Orientation");
		KNOWN.put("progress", "Progress");
		KNOWN.put("progressTint", "Progress tint");
		KNOWN.put("query", "Query");
		KNOWN.put("queryHint", "Query hint");
		KNOWN.put("rating", "Rating");
		KNOWN.put("rippleColor", "Ripple colour");
		KNOWN.put("scaleType", "Scale type");
		KNOWN.put("scrimColor", "Scrim colour");
		KNOWN.put("selection", "Selection");
		KNOWN.put("selectionRequired", "Selection required");
		KNOWN.put("shapeAppearance", "Shape appearance");
		KNOWN.put("showText", "Show text");
		KNOWN.put("simpleItems", "Simple items");
		KNOWN.put("singleLine", "Single line");
		KNOWN.put("singleSelection", "Single selection");
		KNOWN.put("size", "Size");
		KNOWN.put("smoothScrollingEnabled", "Smooth scrolling");
		KNOWN.put("spinnerMode", "Spinner mode");
		KNOWN.put("src", "Source");
		KNOWN.put("startIconDrawable", "Start icon");
		KNOWN.put("stepSize", "Step size");
		KNOWN.put("strokeColor", "Stroke colour");
		KNOWN.put("strokeWidth", "Stroke width");
		KNOWN.put("subtitle", "Subtitle");
		KNOWN.put("subtitleTextColor", "Subtitle colour");
		KNOWN.put("tabGravity", "Tab gravity");
		KNOWN.put("tabIndicatorColor", "Indicator colour");
		KNOWN.put("tabIndicatorFullWidth", "Indicator full width");
		KNOWN.put("tabIndicatorHeight", "Indicator height");
		KNOWN.put("tabMode", "Tab mode");
		KNOWN.put("tabSelectedTextColor", "Selected text colour");
		KNOWN.put("tabTextColor", "Tab text colour");
		KNOWN.put("tabTextAppearance", "Tab text appearance");
		KNOWN.put("tabRippleColor", "Tab ripple colour");
		KNOWN.put("tabPaddingStart", "Tab padding start");
		KNOWN.put("tabPaddingEnd", "Tab padding end");
		KNOWN.put("fitsSystemWindows", "Fits system windows");
		KNOWN.put("layout_scrollFlags", "Scroll flags");
		KNOWN.put("layout_centerInParent", "Center in parent");
		KNOWN.put("autoPlay", "Auto play");
		KNOWN.put("useWebUi", "Use web UI");
		KNOWN.put("showYouTubeButton", "Show YouTube button");
		KNOWN.put("showFullScreenButton", "Show full screen button");
		KNOWN.put("showVideoCurrentTime", "Show current time");
		KNOWN.put("showVideoDuration", "Show duration");
		KNOWN.put("showSeekBar", "Show seek bar");
		KNOWN.put("handleNetworkEvents", "Handle network events");
		KNOWN.put("enableAutomaticInitialization", "Automatic initialization");
		KNOWN.put("text", "Text");
		KNOWN.put("textColor", "Text colour");
		KNOWN.put("textOff", "Text off");
		KNOWN.put("textOn", "Text on");
		KNOWN.put("textSize", "Text size");
		KNOWN.put("textStyle", "Text style");
		KNOWN.put("threshold", "Threshold");
		KNOWN.put("thumbColor", "Thumb colour");
		KNOWN.put("thumbIcon", "Thumb icon");
		KNOWN.put("thumbTint", "Thumb tint");
		KNOWN.put("tint", "Tint");
		KNOWN.put("title", "Title");
		KNOWN.put("titleTextColor", "Title colour");
		KNOWN.put("tokenizer", "Tokenizer");
		KNOWN.put("trackColor", "Track colour");
		KNOWN.put("trackColorActive", "Active track");
		KNOWN.put("trackColorInactive", "Inactive track");
		KNOWN.put("trackThickness", "Track thickness");
		KNOWN.put("trackTint", "Track tint");
		KNOWN.put("userInputEnabled", "User input enabled");
		KNOWN.put("value", "Value");
		KNOWN.put("valueFrom", "Value from");
		KNOWN.put("valueTo", "Value to");
		KNOWN.put("values", "Values");
	}
}
