package com.nexusteam.internal.editor.view.palette;

import java.util.ArrayList;
import java.util.List;

/**
 * The widgets the view builder offers — one ordered list, nothing else.
 *
 * <p>Order is fixed and predictable:</p>
 * <ol>
 *   <li>every <b>view group</b> first (containers you can drop things into)</li>
 *   <li>then the <b>widgets</b>, alphabetically</li>
 * </ol>
 *
 * <p>Only widgets that are actually useful for building a Material 3 app are listed.
 * Junk / rarely used ones (AnalogClock, DigitalClock, GridView, MultiAutoComplete,
 * NumberPicker, Space, CheckedTextView, Chronometer, ImageButton, plain Switch,
 * ListView, plain CardView) are gone — the builder no longer shows them.</p>
 */
public final class WidgetCatalog {

	private WidgetCatalog() {
	}

	public static final int KIND_LAYOUT = 0;
	public static final int KIND_WIDGET = 1;

	/** One palette entry. */
	public static final class Item {
		public final int kind;
		public final PaletteWidget.a layout;   // non-null when kind == KIND_LAYOUT
		public final PaletteWidget.b widget;   // non-null when kind == KIND_WIDGET
		public final String name;              // id seed, e.g. "TextView"
		public final String text;              // default text / image name
		public final boolean material3;
		/** events the builder should offer for this widget (from ex.java) */
		public final String[] events;

		private Item(int kind, PaletteWidget.a layout, PaletteWidget.b widget,
				String name, String text, boolean material3, String[] events) {
			this.kind = kind;
			this.layout = layout;
			this.widget = widget;
			this.name = name;
			this.text = text;
			this.material3 = material3;
			this.events = events;
		}

		public boolean isGroup() {
			return kind == KIND_LAYOUT;
		}
	}

	private static final String[] NO_EVENTS = new String[0];

	private static Item L(PaletteWidget.a layout, String name) {
		return new Item(KIND_LAYOUT, layout, null, name, "", true, NO_EVENTS);
	}

	private static Item W(PaletteWidget.b widget, String name, String text,
			boolean m3, String... events) {
		return new Item(KIND_WIDGET, null, widget, name, text, m3, events);
	}

	// ------------------------------------------------------------------ containers

	private static final Item[] LAYOUTS = new Item[] {
		L(PaletteWidget.a.eLinearVertical,     "LinearLayout"),
		L(PaletteWidget.a.eLinearHorizontal,   "LinearLayout"),
		L(PaletteWidget.a.eConstraintLayout,   "Constraint"),
		L(PaletteWidget.a.eRelativeLayout,     "Relative"),
		L(PaletteWidget.a.eFrameLayout,        "Frame"),
		L(PaletteWidget.a.eScrollVertical,     "Scroll V"),
		L(PaletteWidget.a.eScrollHorizontal,   "Scroll H"),
		L(PaletteWidget.a.eNestedScroll,       "NestedScroll"),
		W(PaletteWidget.b.eSwipeRefresh, "SwipeRefresh", "", true),
		L(PaletteWidget.a.eRadioGroup,         "RadioGroup"),
		L(PaletteWidget.a.eMaterialCard,       "M3 Card"),
		L(PaletteWidget.a.eTextInputLayout,    "TextInputLayout"),
		L(PaletteWidget.a.eChipGroup,          "ChipGroup"),
		L(PaletteWidget.a.eCoordinatorLayout,  "Coordinator"),
		L(PaletteWidget.a.eAppBarLayout,       "AppBarLayout"),
		L(PaletteWidget.a.eDrawerLayout,       "DrawerLayout"),
		L(PaletteWidget.a.eMaterialButtonToggleGroup, "M3 ToggleGroup"),
		L(PaletteWidget.a.eSegmentedButton, "Segmented"),
		L(PaletteWidget.a.eNavigationRailView, "Nav Rail"),
		L(PaletteWidget.a.eLinearLayoutCompat, "LinearCompat"),
	};

	// ------------------------------------------------------------------ widgets (A → Z)

	private static final Item[] WIDGETS = new Item[] {
		W(PaletteWidget.b.eAdView, "AdView", "AdView", false),
		W(PaletteWidget.b.eAnalogClock, "AnalogClock", "AnalogClock", false),
		W(PaletteWidget.b.eChronometer, "Chronometer", "00:00", false, "onChronometerTick"),
		W(PaletteWidget.b.eCheckedTextView, "CheckedText", "Checked", false, "onClick"),
		W(PaletteWidget.b.eDigitalClock, "DigitalClock", "00:00", false),
		W(PaletteWidget.b.eGridView, "GridView", "GridView", false, "onItemClicked"),
		W(PaletteWidget.b.eImageButton, "ImageButton", "default_image", false, "onClick", "onLongClick"),
		W(PaletteWidget.b.eListView, "ListView", "ListView", false,
				"onItemClicked", "onItemLongClicked", "onScrolled"),
		W(PaletteWidget.b.eMultiAutoComplete, "MultiAutoComplete", "MultiAutoComplete", false,
				"onItemSelected", "onTextChanged"),
		W(PaletteWidget.b.eNumberPicker, "NumberPicker", "NumberPicker", false, "onValueChange"),
		W(PaletteWidget.b.eSearchView, "SearchView", "Search", false,
				"onQueryTextSubmit", "onQueryTextChange", "onSearchClose"),
		W(PaletteWidget.b.eSpace, "Space", "", false),
		W(PaletteWidget.b.eBarrier, "Barrier", "", true),
		W(PaletteWidget.b.eFlow, "Flow", "", true),
		W(PaletteWidget.b.eGroup, "Group", "", true),
		W(PaletteWidget.b.eSwitch, "Switch", "Switch", false, "onCheckedChange"),
		W(PaletteWidget.b.eCardView, "CardView", "Card", false),
		W(PaletteWidget.b.eSearchBar, "SearchBar", "Search", true, "onQueryTextChange"),
		W(PaletteWidget.b.eAutoCompleteTextView, "AutoComplete", "AutoComplete", false,
				"onItemSelected", "onNothingSelected", "onClick", "onFocusChange"),
		W(PaletteWidget.b.eBadgeView, "BadgeView", "Badge", true, "onClick"),
		W(PaletteWidget.b.eBottomNav, "BottomNav", "BottomNav", true,
				"onNavigationItemSelected"),
		W(PaletteWidget.b.eCalendarView, "Calendar", "Calendar", false, "onDateChange"),
		W(PaletteWidget.b.eChip, "Chip", "Chip", true, "onClick", "onCloseIconClick"),
		W(PaletteWidget.b.eCircleImageView, "CircleImage", "default_image", true, "onClick"),
		W(PaletteWidget.b.eCircularProgress, "CircularProgress", "CircularProgress", true),
		W(PaletteWidget.b.eCodeView, "CodeView", "", true, "onTextChanged"),
		W(PaletteWidget.b.eCollapsingToolbar, "CollapsingBar", "CollapsingToolbar", true),
		W(PaletteWidget.b.eDatePicker, "DatePicker", "DatePicker", false, "onDateChange"),
		W(PaletteWidget.b.eExtendedFab, "Ext. FAB", "Extended FAB", true, "onClick"),
		W(PaletteWidget.b.eFilterChip, "FilterChip", "FilterChip", true, "onCheckedChange", "onClick"),
		W(PaletteWidget.b.eImageView, "ImageView", "default_image", false, "onClick", "onLongClick"),
		W(PaletteWidget.b.eInputChip, "InputChip", "InputChip", true, "onClick", "onCloseIconClick"),
		W(PaletteWidget.b.eLinearProgress, "LinearProgress", "LinearProgress", true),
		W(PaletteWidget.b.eLottie, "Lottie", "Lottie", true),
		W(PaletteWidget.b.eMapView, "MapView", "MapView", false, "onMapReady", "onMarkerClicked"),
		W(PaletteWidget.b.eMaterialButton, "MaterialButton", "Button", true, "onClick", "onLongClick"),
		// M3 button variants — same widget, real style attribute (v28)
		W(PaletteWidget.b.eMaterialButtonTonal, "ButtonTonal", "Button", true, "onClick", "onLongClick"),
		W(PaletteWidget.b.eMaterialButtonOutlined, "ButtonOutlined", "Button", true, "onClick", "onLongClick"),
		W(PaletteWidget.b.eMaterialButtonText, "ButtonText", "Button", true, "onClick", "onLongClick"),
		W(PaletteWidget.b.eMaterialButtonElevated, "ButtonElevated", "Button", true, "onClick", "onLongClick"),
		W(PaletteWidget.b.eMaterialCheckBox, "M3 CheckBox", "CheckBox", true, "onCheckedChange", "onClick"),
		W(PaletteWidget.b.eMaterialDivider, "M3 Divider", "Divider", true),
		W(PaletteWidget.b.eMaterialToolbar, "M3 Toolbar", "Toolbar", true, "onMenuItemClick", "onNavigationClick"),
		W(PaletteWidget.b.eOTPView, "OTPView", "OTP", true, "onOTPComplete", "onTextChanged"),
		W(PaletteWidget.b.ePatternLock, "PatternLock", "Pattern", true, "onPatternDetected", "onPatternStart", "onPatternCleared"),
		W(PaletteWidget.b.eProgressBar, "ProgressBar", "ProgressBar", false),
		W(PaletteWidget.b.eRadioButton, "RadioButton", "RadioButton", false, "onCheckedChange", "onClick"),
		W(PaletteWidget.b.eRatingBar, "RatingBar", "RatingBar", false, "onRatingChanged"),
		W(PaletteWidget.b.eRecyclerView, "RecyclerView", "RecyclerView", true,
				"onItemClicked", "onItemLongClicked", "onScrolled", "onScrollStateChanged"),
		W(PaletteWidget.b.eSeekBar, "SeekBar", "SeekBar", false,
				"onProgressChanged", "onStartTrackingTouch", "onStopTrackingTouch"),
		W(PaletteWidget.b.eShapeableImage, "ShapeableImage", "default_image", true, "onClick"),
		W(PaletteWidget.b.eSignInButton, "SignInButton", "Sign in", true, "onClick"),
		W(PaletteWidget.b.eSlider, "Slider", "Slider", true, "onValueChange"),
		W(PaletteWidget.b.eSpinner, "Spinner", "Spinner", false, "onItemSelected", "onNothingSelected"),
		W(PaletteWidget.b.eSuggestionChip, "SuggestionChip", "Suggestion", true, "onClick"),
		W(PaletteWidget.b.eSwitchMaterial, "SwitchMaterial", "Switch", true, "onCheckedChange"),
		W(PaletteWidget.b.eTabLayout, "TabLayout", "TabLayout", true,
				"onTabSelected", "onTabUnselected", "onTabReselected"),
		W(PaletteWidget.b.eTextInputEditText, "TextInputEdit", "", true,
				"onTextChanged", "onEditorAction", "onFocusChange", "onClick"),
		W(PaletteWidget.b.eTextView, "TextView", "TextView", false, "onClick", "onLongClick"),
		W(PaletteWidget.b.eTimePicker, "TimePicker", "TimePicker", false, "onTimeChanged"),
		W(PaletteWidget.b.eVideoView, "VideoView", "VideoView", false, "onPrepared", "onCompletion", "onVideoError"),
		W(PaletteWidget.b.eViewPager, "ViewPager", "ViewPager", true,
				"onPageSelected", "onPageScrolled", "onPageScrollStateChanged"),
		W(PaletteWidget.b.eWebView, "WebView", "WebView", false,
				"onPageStarted", "onPageFinished", "onReceivedError", "onReceivedTitle"),
		W(PaletteWidget.b.eYoutubePlayer, "YouTube", "YouTube", true,
				"onReady", "onStateChange", "onYouTubeError"),
		// ---- full Material + AndroidX set ----
		W(PaletteWidget.b.eAppCompatButton, "AC Button", "Button", true, "onClick", "onLongClick"),
		W(PaletteWidget.b.eAppCompatCheckBox, "AC CheckBox", "CheckBox", true, "onCheckedChange"),
		W(PaletteWidget.b.eAppCompatEditText, "AC EditText", "", true, "onTextChanged", "onEditorAction"),
		W(PaletteWidget.b.eAppCompatImageView, "AC ImageView", "default_image", true, "onClick"),
		W(PaletteWidget.b.eAppCompatRadioButton, "AC RadioBtn", "Radio", true, "onCheckedChange"),
		W(PaletteWidget.b.eAppCompatRatingBar, "AC RatingBar", "Rating", true, "onRatingChanged"),
		W(PaletteWidget.b.eAppCompatSeekBar, "AC SeekBar", "Seek", true,
				"onProgressChanged", "onStartTrackingTouch", "onStopTrackingTouch"),
		W(PaletteWidget.b.eAppCompatSpinner, "AC Spinner", "Spinner", true,
				"onItemSelected", "onNothingSelected"),
		W(PaletteWidget.b.eAppCompatTextView, "AC TextView", "TextView", true, "onClick"),
		W(PaletteWidget.b.eBottomAppBar, "BottomAppBar", "BottomAppBar", true),
		W(PaletteWidget.b.eFloatingActionButton, "FAB", "FAB", true, "onClick"),
		W(PaletteWidget.b.eMaterialRadioButton, "M3 RadioBtn", "Radio", true, "onCheckedChange"),
		W(PaletteWidget.b.eMaterialTextView, "M3 TextView", "TextView", true, "onClick"),
		W(PaletteWidget.b.eRangeSlider, "RangeSlider", "Range", true, "onValueChange"),
		W(PaletteWidget.b.eSwitchCompat, "SwitchCompat", "Switch", true, "onCheckedChange"),
		W(PaletteWidget.b.eTabItem, "TabItem", "Tab", true),
		W(PaletteWidget.b.eToolbar, "Toolbar", "Toolbar", true, "onMenuItemClick", "onNavigationClick"),
		W(PaletteWidget.b.eViewPager2, "ViewPager2", "ViewPager2", true,
				"onPageSelected", "onPageScrolled", "onPageScrollStateChanged"),
		W(PaletteWidget.b.eContentLoadingProgressBar, "LoadingBar", "LoadingBar", false),
		W(PaletteWidget.b.eNavigationView, "NavigationView", "NavigationView", true),
		W(PaletteWidget.b.eMaterialSwitch, "M3 Switch", "M3 Switch", true),
		W(PaletteWidget.b.eMaterialAutoCompleteTextView, "M3 AutoComplete", "M3 AutoComplete", true),
		W(PaletteWidget.b.eAppCompatImageButton, "AC ImageBtn", "AC ImageBtn", false),
		W(PaletteWidget.b.eAppCompatAutoCompleteTextView, "AC AutoComplete", "AC AutoComplete", false),
		W(PaletteWidget.b.eAppCompatMultiAutoCompleteTextView, "AC MultiAuto", "AC MultiAuto", false),
		W(PaletteWidget.b.eAppCompatToggleButton, "AC ToggleBtn", "AC ToggleBtn", false),
		W(PaletteWidget.b.eAppCompatCheckedTextView, "AC CheckedText", "AC CheckedText", false),
	};

	/** Containers, in the order they are shown. */
	public static List<Item> layouts() {
		ArrayList<Item> out = new ArrayList<Item>();
		for (int i = 0; i < LAYOUTS.length; i++) out.add(LAYOUTS[i]);
		return out;
	}

	/** Widgets, already alphabetical. */
	public static List<Item> widgets() {
		ArrayList<Item> out = new ArrayList<Item>();
		for (int i = 0; i < WIDGETS.length; i++) out.add(WIDGETS[i]);
		return out;
	}

	/** Everything, groups first. */
	public static List<Item> all() {
		ArrayList<Item> out = new ArrayList<Item>();
		out.addAll(layouts());
		out.addAll(widgets());
		return out;
	}

	/** True when this widget is still offered (used to hide removed ones). */
	public static boolean isUsed(PaletteWidget.b widget) {
		for (int i = 0; i < WIDGETS.length; i++) {
			if (WIDGETS[i].widget == widget) return true;
		}
		return false;
	}

	public static boolean isUsedLayout(PaletteWidget.a layout) {
		for (int i = 0; i < LAYOUTS.length; i++) {
			if (LAYOUTS[i].layout == layout) return true;
		}
		return false;
	}
}
