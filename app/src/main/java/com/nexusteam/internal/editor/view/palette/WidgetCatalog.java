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
 * Junk / rarely used ones (AnalogClock, DigitalClock, MultiAutoComplete, NumberPicker,
 * Space, CheckedTextView, Chronometer, plain CardView, old ViewPager, SwitchCompat,
 * SwitchMaterial, legacy Toolbar, LoadingBar, LinearLayoutCompat and all 14 AppCompat*
 * duplicates) are gone. GridView, ListView, ImageButton and Switch stay (common, with events).
 * ViewPane still renders the removed ones so old projects keep opening.</p>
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
	};

	// ------------------------------------------------------------------ widgets (A → Z)

	private static final Item[] WIDGETS = new Item[] {
		// ---- Basic: text, image, buttons, toggles ----
		W(PaletteWidget.b.eTextView, "TextView", "TextView", false, "onClick", "onLongClick"),
		// Plain framework EditText (android.widget.EditText) — non-AndroidX projects ke liye
		W(PaletteWidget.b.eEditText, "EditText", "", false,
				"onTextChanged", "onEditorAction", "onFocusChange", "onClick"),
		W(PaletteWidget.b.eMaterialTextView, "M3 TextView", "TextView", true, "onClick"),
		W(PaletteWidget.b.eImageView, "ImageView", "default_image", false, "onClick", "onLongClick"),
		// Plain framework Button (android.widget.Button) — non-AndroidX projects ke liye
		W(PaletteWidget.b.eButton, "Button", "Button", false, "onClick", "onLongClick"),
		W(PaletteWidget.b.eImageButton, "ImageButton", "default_image", false, "onClick", "onLongClick"),
		W(PaletteWidget.b.eMaterialButton, "MaterialButton", "Button", true, "onClick", "onLongClick"),
		W(PaletteWidget.b.eMaterialButtonTonal, "ButtonTonal", "Button", true, "onClick", "onLongClick"),
		W(PaletteWidget.b.eMaterialButtonOutlined, "ButtonOutlined", "Button", true, "onClick", "onLongClick"),
		W(PaletteWidget.b.eMaterialButtonText, "ButtonText", "Button", true, "onClick", "onLongClick"),
		W(PaletteWidget.b.eMaterialButtonElevated, "ButtonElevated", "Button", true, "onClick", "onLongClick"),
		// Plain framework CheckBox (android.widget.CheckBox) — non-AndroidX projects ke liye
		W(PaletteWidget.b.eCheckBox, "CheckBox", "CheckBox", false, "onCheckedChange", "onClick"),
		W(PaletteWidget.b.eMaterialCheckBox, "M3 CheckBox", "CheckBox", true, "onCheckedChange", "onClick"),
		W(PaletteWidget.b.eRadioButton, "RadioButton", "RadioButton", false, "onCheckedChange", "onClick"),
		W(PaletteWidget.b.eMaterialRadioButton, "M3 RadioBtn", "Radio", true, "onCheckedChange"),
		W(PaletteWidget.b.eSwitch, "Switch", "Switch", false, "onCheckedChange"),
		W(PaletteWidget.b.eMaterialSwitch, "M3 Switch", "M3 Switch", true, "onCheckedChange"),
		W(PaletteWidget.b.eSeekBar, "SeekBar", "SeekBar", false,
				"onProgressChanged", "onStartTrackingTouch", "onStopTrackingTouch"),
		W(PaletteWidget.b.eProgressBar, "ProgressBar", "ProgressBar", false),
		W(PaletteWidget.b.eMaterialDivider, "M3 Divider", "Divider", true),
		// ---- Text & input: fields, sliders, chips, pickers ----
		W(PaletteWidget.b.eTextInputEditText, "TextInputEdit", "", true,
				"onTextChanged", "onEditorAction", "onFocusChange", "onClick"),
		W(PaletteWidget.b.eMaterialAutoCompleteTextView, "M3 AutoComplete", "M3 AutoComplete", true,
				"onItemSelected", "onNothingSelected", "onClick", "onFocusChange"),
		W(PaletteWidget.b.eAutoCompleteTextView, "AutoComplete", "AutoComplete", false,
				"onItemSelected", "onNothingSelected", "onClick", "onFocusChange"),
		W(PaletteWidget.b.eSearchBar, "SearchBar", "Search", true, "onQueryTextChange"),
		W(PaletteWidget.b.eSearchView, "SearchView", "Search", false,
				"onQueryTextSubmit", "onQueryTextChange", "onSearchClose"),
		//W(PaletteWidget.b.eOTPView, "OTPView", "OTP", true, "onOTPComplete", "onTextChanged"),
		W(PaletteWidget.b.eSlider, "Slider", "Slider", true, "onValueChange"),
		W(PaletteWidget.b.eRangeSlider, "RangeSlider", "Range", true, "onValueChange"),
		W(PaletteWidget.b.eToggleButton, "ToggleButton", "OFF", false, "onCheckedChange", "onClick"),
		W(PaletteWidget.b.eNumberPicker, "NumberPicker", "NumberPicker", false),
		W(PaletteWidget.b.eChronometer, "Chronometer", "00:00", false, "onClick"),
		W(PaletteWidget.b.eTextClock, "TextClock", "12:00", false, "onClick"),
		W(PaletteWidget.b.eAnalogClock, "AnalogClock", "Clock", false, "onClick"),
		W(PaletteWidget.b.eRatingBar, "RatingBar", "RatingBar", false, "onRatingChanged"),
		W(PaletteWidget.b.eSpinner, "Spinner", "Spinner", false, "onItemSelected", "onNothingSelected"),
		W(PaletteWidget.b.eChip, "Chip", "Chip", true, "onClick", "onCloseIconClick"),
		W(PaletteWidget.b.eFilterChip, "FilterChip", "FilterChip", true, "onCheckedChange", "onClick"),
		W(PaletteWidget.b.eInputChip, "InputChip", "InputChip", true, "onClick", "onCloseIconClick"),
		W(PaletteWidget.b.eSuggestionChip, "SuggestionChip", "Suggestion", true, "onClick"),
		W(PaletteWidget.b.eDatePicker, "DatePicker", "DatePicker", false, "onDateChange"),
		W(PaletteWidget.b.eTimePicker, "TimePicker", "TimePicker", false, "onTimeChanged"),
		W(PaletteWidget.b.eCalendarView, "Calendar", "Calendar", false, "onDateChange"),
		// ---- Media & display ----
		W(PaletteWidget.b.eShapeableImage, "ShapeableImage", "default_image", true, "onClick"),
		W(PaletteWidget.b.eVideoView, "VideoView", "VideoView", false, "onPrepared", "onCompletion", "onVideoError"),
		W(PaletteWidget.b.eWebView, "WebView", "WebView", false,
				"onPageStarted", "onPageFinished", "onReceivedError", "onReceivedTitle"),
		//W(PaletteWidget.b.eCodeView, "CodeView", "", true, "onTextChanged"),
		//W(PaletteWidget.b.eBadgeView, "BadgeView", "Badge", true, "onClick"),
		W(PaletteWidget.b.eCircularProgress, "CircularProgress", "CircularProgress", true),
		W(PaletteWidget.b.eLinearProgress, "LinearProgress", "LinearProgress", true),
		// ---- Material: FAB + bars ----
		//W(PaletteWidget.b.eFloatingActionButton, "FAB", "FAB", true, "onClick"),
		//W(PaletteWidget.b.eExtendedFab, "Ext. FAB", "Extended FAB", true, "onClick"),
		//W(PaletteWidget.b.eMaterialToolbar, "M3 Toolbar", "Toolbar", true, "onMenuItemClick", "onNavigationClick"),
		W(PaletteWidget.b.eCollapsingToolbar, "CollapsingBar", "CollapsingToolbar", true),
		W(PaletteWidget.b.eBottomAppBar, "BottomAppBar", "BottomAppBar", true),
		// ---- Lists & navigation ----
		W(PaletteWidget.b.eRecyclerView, "RecyclerView", "RecyclerView", true,
				"onItemClicked", "onItemLongClicked", "onScrolled", "onScrollStateChanged"),
		W(PaletteWidget.b.eListView, "ListView", "ListView", false,
				"onItemClicked", "onItemLongClicked", "onScrolled"),
		W(PaletteWidget.b.eGridView, "GridView", "GridView", false, "onItemClicked"),
		W(PaletteWidget.b.eTabLayout, "TabLayout", "TabLayout", true,
				"onTabSelected", "onTabUnselected", "onTabReselected"),
		W(PaletteWidget.b.eTabItem, "TabItem", "Tab", true),
		W(PaletteWidget.b.eViewPager2, "ViewPager2", "ViewPager2", true,
				"onPageSelected", "onPageScrolled", "onPageScrollStateChanged"),
		W(PaletteWidget.b.eBottomNav, "BottomNav", "BottomNav", true,
				"onNavigationItemSelected"),
		W(PaletteWidget.b.eNavigationView, "NavigationView", "NavigationView", true),
		// ---- Other: ConstraintLayout helpers ----
		W(PaletteWidget.b.eBarrier, "Barrier", "", true),
		W(PaletteWidget.b.eFlow, "Flow", "", true),
		W(PaletteWidget.b.eGroup, "Group", "", true),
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
