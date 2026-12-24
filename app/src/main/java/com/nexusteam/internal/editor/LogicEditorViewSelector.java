package com.nexusteam.internal.editor;
import com.nexusteam.blacklogics.R;

import com.nexusteam.internal.BlockStorage;
import com.nexusteam.internal.FullStorage;
import com.nexusteam.internal.manager.ComponentManager;
import com.nexusteam.internal.ei;
import com.nexusteam.internal.ej;
import com.nexusteam.internal.es;
import com.nexusteam.internal.hb;
import com.nexusteam.internal.ek;
import com.nexusteam.internal.el;
import com.nexusteam.internal.em;
import com.nexusteam.internal.et;
import com.nexusteam.internal.fa;
import com.nexusteam.internal.fc;
import com.nexusteam.internal.fe;
import com.nexusteam.internal.ff;
import com.nexusteam.internal.fm;
import com.nexusteam.internal.fn;
import com.nexusteam.internal.fo;
import com.nexusteam.internal.fp;
import com.nexusteam.internal.fq;
import com.nexusteam.internal.fr;
import com.nexusteam.internal.hc;
import com.nexusteam.internal.hl;
import com.nexusteam.internal.jg;
import com.nexusteam.internal.jq;
import com.nexusteam.internal.CustomAlertDialog;
import com.nexusteam.internal.ke;
import com.nexusteam.internal.ki;
import com.nexusteam.internal.kk;
import com.nexusteam.internal.kq;
import com.nexusteam.internal.ViewHelper;
import com.nexusteam.internal.StringResourceManager;
import com.nexusteam.blacklogics.logic.ProjectLogicRepository;
import com.nexusteam.internal.kv;
import com.nexusteam.internal.kx;
import com.nexusteam.internal.ky;
import com.nexusteam.internal.lf;
import com.nexusteam.internal.lr;
import com.nexusteam.internal.lu;
import com.nexusteam.internal.lw;
import com.nexusteam.internal.ma;
import com.nexusteam.internal.mb;
import com.nexusteam.blacklogics.utils.FileUtil;
import com.nexusteam.internal.model.ComponentData;
import com.nexusteam.internal.model.VariableData;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.media.AudioAttributes.Builder;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Vibrator;
import android.os.Build.VERSION;
import android.util.Log;
import androidx.fragment.app.FragmentActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.content.FileProvider;
import androidx.appcompat.app.ActionBar;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.RecyclerView.*;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.textfield.TextInputLayout;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.color.MaterialColors;
import android.util.Pair;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.View.OnClickListener;
import android.view.View.OnTouchListener;
import android.view.animation.AnimationUtils;
import android.view.animation.DecelerateInterpolator;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ImageView.ScaleType;
import android.widget.LinearLayout.LayoutParams;
import com.nexusteam.internal.beans.BlockBean;
import com.nexusteam.internal.beans.BlockCollectionBean;
import com.nexusteam.internal.beans.ComponentBean;
import com.nexusteam.internal.beans.HistoryBlockBean;
import com.nexusteam.internal.beans.MoreBlockCollectionBean;
import com.nexusteam.internal.beans.ProjectFileBean;
import com.nexusteam.internal.beans.ProjectResourceBean;
import com.nexusteam.internal.beans.ViewBean;
import com.nexusteam.internal.editor.component.ComponentAddActivity;
import com.nexusteam.internal.editor.logic.LogicTopMenu;
import com.nexusteam.internal.editor.logic.PaletteBlock;
import com.nexusteam.internal.editor.logic.PaletteSelector;
import com.nexusteam.internal.editor.makeblock.MakeBlockActivity;
import com.nexusteam.blacklogics.development.Complex;

import com.nexusteam.internal.editor.view.ViewDummy;
import com.nexusteam.internal.editor.view.ViewLogicEditor;
import com.nexusteam.internal.lib.base.BaseAppCompatActivity;

import com.nexusteam.internal.editor.blockparser.CodeToBlockDialog;
import com.nexusteam.internal.editor.blockparser.CodeToBlockManager;
import com.nexusteam.internal.beans.BlockBean;
import java.util.List;

//import com.bumptech.glide.DrawableRequestBuilder;
//import com.bumptech.glide.DrawableTypeRequest;
import com.bumptech.glide.Glide;
import com.bumptech.glide.RequestManager;
//import com.fasterxml.jackson.core.util.MinimalPrettyPrinter;

import java.util.Map;
import java.io.File;
import java.io.FileInputStream;
import java.io.DataInputStream;
import java.io.ByteArrayInputStream;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONException;
import java.util.Iterator;

/**
* LogicEditorViewSelector
* Universal view / component selector: menu->type maps, layout-store XML reader, custom view id loaders.
* Part of the split of the original LogicEditorActivity (chain: LogicEditorBase -> LogicEditorListeners -> LogicEditorViewSelector -> LogicEditorPalette -> LogicEditorDialogs -> LogicEditorHelpers -> LogicEditorCodeToBlock -> LogicEditorBlockCallbacks -> LogicEditorTouchHandler -> LogicEditorActivity).
*/
public abstract class LogicEditorViewSelector extends LogicEditorListeners {
	// ===================== Universal selector support (added) =====================
	/** menu name (lowercase) -> view type name, for EVERY ViewBean type + aliases */
	/** Palette category currently being built (set by the palette dispatcher). */
	protected int currentPaletteIndex = -1;

	public  static final java.util.HashMap<String, String> VIEW_MENU_TYPES = new java.util.HashMap<String, String>();
	
	/** menu name (lowercase) -> component type id (1..33) */
	public  static final java.util.HashMap<String, Integer> COMPONENT_MENU_TYPES = new java.util.HashMap<String, Integer>();
	
	static {
		String[] viewNames = new String[] {
			"AdView",
			"AnimatedStateListDrawable",
			"AnimatedVectorDrawable",
			"AutoCompleteTextView",
			"BadgeView",
			"BottomAppBar",
			"BottomNavigationView",
			"BubbleLayout",
			"Button",
			"CalendarView",
			"CardView",
			"CheckBox",
			"Chip",
			"ChipGroup",
			"CircleImageView",
			"CircularProgressIndicator",
			"CodeView",
			"CollapsingToolbarLayout",
			"ConstraintLayout",
			"ConstraintLayoutBarrier",
			"ConstraintLayoutFlow",
			"CoordinatorLayout",
			"CoordinatorLayoutMaterial",
			"DatePicker",
			"EditText",
			"ExoPlayerView",
			"ExpandableListView",
			"FilterChip",
			"FloatingActionButton",
			"FrameLayout",
			"FrameLayoutAndroidX",
			"GoogleMapView",
			"GridLayout",
			"GridView",
			"HScrollView",
			"ImageButton",
			"ImageView",
			"InputChip",
			"LinearLayout",
			"LinearProgressIndicator",
			"ListView",
			"LottieAnimationView",
			"MapFragment",
			"MapView",
			"MaterialButton",
			"MaterialCalendarView",
			"MaterialCardView",
			"MaterialCheckBox",
			"MaterialDatePicker",
			"MaterialRadioGroup",
			"MaterialSlider",
			"MaterialSpinner",
			"MaterialTimePicker",
			"MaterialToolbar",
			"MotionLayout",
			"NativeAdView",
			"NavigationView",
			"NestedScrollView",
			"NumberPicker",
			"OTPView",
			"OpenStreetMapView",
			"PagerTabStrip",
			"PatternLockView",
			"PlayerView",
			"ProgressBar",
			"RadioButton",
			"RadioGroup",
			"RatingBar",
			"RecyclerView",
			"RelativeLayout",
			"ScrollView",
			"SearchView",
			"SeekBar",
			"ShapeableImageView",
			"Slider",
			"Spinner",
			"StateListAnimator",
			"SuggestionChip",
			"SupportMapFragment",
			"SwipeRefreshLayout",
			"Switch",
			"SwitchCompat",
			"SwitchMaterial",
			"TabItem",
			"TabLayout",
			"TableLayout",
			"TextInputEditText",
			"TextInputEditTextMaterial",
			"TextInputLayout",
			"TextView",
			"TimePicker",
			"ToggleButton",
			"VideoView",
			"ViewPager",
			"ViewPager2",
			"WebView",
			"WebView2",
			"YouTubePlayerView",
			"ExtendedFloatingActionButton",
			"MaterialButtonToggleGroup",
			"SegmentedButton",
			"ContentLoadingProgressBar",
			"AppBarLayout",
			"DrawerLayout",
			"NavigationRailView",
			"MaterialRadioButton",
			"MaterialSwitch",
			"RangeSlider",
			"MaterialAutoCompleteTextView",
			"MaterialDivider",
			"AppCompatButton",
			"AppCompatTextView",
			"AppCompatEditText",
			"AppCompatImageView",
			"AppCompatImageButton",
			"AppCompatCheckBox",
			"AppCompatRadioButton",
			"AppCompatAutoCompleteTextView",
			"AppCompatMultiAutoCompleteTextView",
			"AppCompatSpinner",
			"AppCompatSeekBar",
			"AppCompatRatingBar",
			"AppCompatToggleButton",
			"AppCompatCheckedTextView",
			"Toolbar",
			"LinearLayoutCompat",
			"MaterialTextView",
			"SearchBar",
		};
		for (int i = 0; i < viewNames.length; i++) {
			VIEW_MENU_TYPES.put(viewNames[i].toLowerCase(), viewNames[i]);
		}
		String[][] viewAlias = new String[][] {
			{"autocomplete", "AutoCompleteTextView"}, {"multiautocomplete", "MultiAutoCompleteTextView"},
			{"badge", "BadgeView"}, {"bubble", "BubbleLayout"}, {"fab", "FloatingActionButton"},
			{"signinbutton", "SignInButton"}, {"viewgroup", "View"}, {"view", "View"},
			{"youtubeplayer", "YouTubePlayerView"},
			{"lottie", "LottieAnimationView"}, {"patternlock", "PatternLockView"}, {"otp", "OTPView"},
			{"exoplayer", "ExoPlayerView"}, {"toolbar", "MaterialToolbar"}, {"appbarlayout", "MaterialToolbar"},
			{"bottomnavigation", "BottomNavigationView"}, {"materialswitch", "SwitchMaterial"},
			{"horizontalscrollview", "HorizontalScrollView"}, {"hscrollview", "HScrollView"},
			{"viewstub", "ViewStub"}, {"multiautocompletetextview", "MultiAutoCompleteTextView"}
		};
		for (int i = 0; i < viewAlias.length; i++) {
			VIEW_MENU_TYPES.put(viewAlias[i][0], viewAlias[i][1]);
		}
		// Explicit correct IDs (index+1 mapping galat thi — FragmentAdapter ko 22 de raha tha instead of 27)
		COMPONENT_MENU_TYPES.put("intent",           ComponentBean.COMPONENT_TYPE_INTENT);
		COMPONENT_MENU_TYPES.put("file",             ComponentBean.COMPONENT_TYPE_SHAREDPREF);
		COMPONENT_MENU_TYPES.put("calendar",         ComponentBean.COMPONENT_TYPE_CALENDAR);
		COMPONENT_MENU_TYPES.put("vibrator",         ComponentBean.COMPONENT_TYPE_VIBRATOR);
		COMPONENT_MENU_TYPES.put("timer",            ComponentBean.COMPONENT_TYPE_TIMERTASK);
		COMPONENT_MENU_TYPES.put("firebasedb",       ComponentBean.COMPONENT_TYPE_FIREBASE);
		COMPONENT_MENU_TYPES.put("dialog",           ComponentBean.COMPONENT_TYPE_DIALOG);
		COMPONENT_MENU_TYPES.put("mediaplayer",      ComponentBean.COMPONENT_TYPE_MEDIAPLAYER);
		COMPONENT_MENU_TYPES.put("soundpool",        ComponentBean.COMPONENT_TYPE_SOUNDPOOL);
		COMPONENT_MENU_TYPES.put("objectanimator",   ComponentBean.COMPONENT_TYPE_OBJECTANIMATOR);
		COMPONENT_MENU_TYPES.put("gyroscope",        ComponentBean.COMPONENT_TYPE_GYROSCOPE);
		COMPONENT_MENU_TYPES.put("firebaseauth",     ComponentBean.COMPONENT_TYPE_FIREBASE_AUTH);
		COMPONENT_MENU_TYPES.put("interstitialad",   ComponentBean.COMPONENT_TYPE_INTERSTITIAL_AD);
		COMPONENT_MENU_TYPES.put("firebasestorage",  ComponentBean.COMPONENT_TYPE_FIREBASE_STORAGE);
		COMPONENT_MENU_TYPES.put("camera",           ComponentBean.COMPONENT_TYPE_CAMERA);
		COMPONENT_MENU_TYPES.put("filepicker",       ComponentBean.COMPONENT_TYPE_FILE_PICKER);
		COMPONENT_MENU_TYPES.put("requestnetwork",   ComponentBean.COMPONENT_TYPE_REQUEST_NETWORK);
		COMPONENT_MENU_TYPES.put("texttospeech",     ComponentBean.COMPONENT_TYPE_TEXT_TO_SPEECH);
		COMPONENT_MENU_TYPES.put("speechtotext",     ComponentBean.COMPONENT_TYPE_SPEECH_TO_TEXT);
		COMPONENT_MENU_TYPES.put("bluetoothconnect", ComponentBean.COMPONENT_TYPE_BLUETOOTH_CONNECT);
		COMPONENT_MENU_TYPES.put("locationmanager",  ComponentBean.COMPONENT_TYPE_LOCATION_MANAGER);
		COMPONENT_MENU_TYPES.put("fragmentadapter",  ComponentBean.COMPONENT_TYPE_FRAGMENT_ADAPTER);
		COMPONENT_MENU_TYPES.put("progressdialog",   ComponentBean.COMPONENT_TYPE_PROGRESS_DIALOG);
		COMPONENT_MENU_TYPES.put("datepickerdialog", ComponentBean.COMPONENT_TYPE_DATE_PICKER_DIALOG);
		COMPONENT_MENU_TYPES.put("timepickerdialog", ComponentBean.COMPONENT_TYPE_TIME_PICKER_DIALOG);
		COMPONENT_MENU_TYPES.put("asynctask",        ComponentBean.COMPONENT_TYPE_ASYNC_TASK);
		COMPONENT_MENU_TYPES.put("notification",     ComponentBean.COMPONENT_TYPE_NOTIFICATION);
		COMPONENT_MENU_TYPES.put("rewardedvideoad",  ComponentBean.COMPONENT_TYPE_REWARDED_VIDEO_AD);
		Object[][] compAlias = new Object[][] {
			{"sharedpreferences", ComponentBean.COMPONENT_TYPE_SHAREDPREF},
			{"sharedpref",        ComponentBean.COMPONENT_TYPE_SHAREDPREF},
			{"speechrecognize",   ComponentBean.COMPONENT_TYPE_SPEECH_TO_TEXT},
			{"speechrecognizer",  ComponentBean.COMPONENT_TYPE_SPEECH_TO_TEXT},
			{"firebase",          ComponentBean.COMPONENT_TYPE_FIREBASE},
			{"firebasedatabase",  ComponentBean.COMPONENT_TYPE_FIREBASE},
			{"interstitial",      ComponentBean.COMPONENT_TYPE_INTERSTITIAL_AD},
			{"rewardedad",        ComponentBean.COMPONENT_TYPE_REWARDED_VIDEO_AD},   // 22 ✔
			{"rewardedvideo",     ComponentBean.COMPONENT_TYPE_REWARDED_VIDEO_AD},   // 22 ✔
			{"bluetooth",         ComponentBean.COMPONENT_TYPE_BLUETOOTH_CONNECT},
			{"location",          ComponentBean.COMPONENT_TYPE_LOCATION_MANAGER},
			{"timertask",         ComponentBean.COMPONENT_TYPE_TIMERTASK},
			{"firebasedb",        ComponentBean.COMPONENT_TYPE_FIREBASE}
		};
		for (int i = 0; i < compAlias.length; i++) {
			COMPONENT_MENU_TYPES.put((String) compAlias[i][0], (Integer) compAlias[i][1]);
		}
	}
	
	public  String resolveViewTypeForMenu(String menu) {
		if (menu == null) return null;
		return VIEW_MENU_TYPES.get(menu.toLowerCase().replace(" ", "").trim());
	}
	
	public  int componentTypeForMenu(String menuLower) {
		if (menuLower == null) return -1;
		Integer t = COMPONENT_MENU_TYPES.get(menuLower.replace(" ", "").trim());
		if (t != null) return t.intValue();
		int custom = customComponentTypeForMenu(menuLower);
		return custom > 0 ? custom : -1;
	}
	
	/** %m.icon / %m.drawable -> image picker */
	public  boolean isImagePickerMenu(String menu) {
		if (menu == null) return false;
		String m = menu.toLowerCase();
		return m.equals("icon") || m.equals("drawable");
	}
	
	/** Fixed value lists for menus that are neither views nor components. */
	public  ArrayList<String> getExtraSelectorValues(String menuLower) {
		if (menuLower == null) return null;
		ArrayList<String> out = new ArrayList<String>();
		if (menuLower.equals("gravity")) {
			String[] g = new String[] {"CENTER", "CENTER_HORIZONTAL", "CENTER_VERTICAL", "LEFT", "RIGHT",
				"TOP", "BOTTOM", "START", "END", "FILL", "FILL_HORIZONTAL", "FILL_VERTICAL"};
			for (int i = 0; i < g.length; i++) out.add("android.view.Gravity." + g[i]);
			return out;
		}
		// %m.locale — Text to Speech / Speech to Text ke setLanguage blocks ke liye.
		// Values quoted language tags hain, isliye code me seedha Locale.forLanguageTag("hi-IN")
		// ban jata hai. Device ke saare locales list hote hain (Indian languages pehle).
		if (menuLower.equals("locale") || menuLower.equals("language")) {
			String[] common = new String[] {"en-IN", "hi-IN", "mr-IN", "gu-IN", "ta-IN",
				"te-IN", "kn-IN", "ml-IN", "bn-IN", "pa-IN", "or-IN", "as-IN", "ur-IN",
				"ne-IN", "en-US", "en-GB"};
			java.util.LinkedHashSet<String> tags = new java.util.LinkedHashSet<String>();
			for (int i = 0; i < common.length; i++) tags.add("\"" + common[i] + "\"");
			try {
				java.util.Locale[] all = java.util.Locale.getAvailableLocales();
				for (int i = 0; i < all.length && tags.size() < 160; i++) {
					String tag = all[i].toLanguageTag();
					if (tag == null || tag.length() == 0 || tag.equals("und")) continue;
					tags.add("\"" + tag + "\"");
				}
			} catch (Throwable ignore) {
			}
			out.addAll(tags);
			return out;
		}
		if (menuLower.equals("layoutparam")) {
			out.add("MATCH_PARENT");
			out.add("WRAP_CONTENT");
			return out;
		}
		if (menuLower.equals("command")) {
			String[] a = new String[] {"insert", "add", "replace", "find-replace", "find-replace-first", "find-replace-all"};
			for (int i = 0; i < a.length; i++) out.add(a[i]);
			return out;
		}
		// SWP selector values (a.a.a.uq), same order as Sketchware Pro
		if (menuLower.equals("fabvisible")) {
			String[] a = new String[] {"show", "hide"};
			for (int i = 0; i < a.length; i++) out.add(a[i]);
			return out;
		}
		if (menuLower.equals("fabsize")) {
			String[] a = new String[] {"AUTO", "MINI", "NORMAL"};
			for (int i = 0; i < a.length; i++) out.add(a[i]);
			return out;
		}
		if (menuLower.equals("styleprogress")) {
			String[] a = new String[] {"STYLE_HORIZONTAL", "STYLE_SPINNER"};
			for (int i = 0; i < a.length; i++) out.add(a[i]);
			return out;
		}
		if (menuLower.equals("transcriptmode")) {
			String[] a = new String[] {"TRANSCRIPT_MODE_NORMAL", "TRANSCRIPT_MODE_DISABLED", "TRANSCRIPT_MODE_ALWAYS_SCROLL"};
			for (int i = 0; i < a.length; i++) out.add(a[i]);
			return out;
		}
		if (menuLower.equals("til_box_mode")) {
			String[] a = new String[] {"NONE", "OUTLINED", "FILLED"};
			for (int i = 0; i < a.length; i++) out.add(a[i]);
			return out;
		}
		if (menuLower.equals("porterduff")) {
			String[] a = new String[] {"MULTIPLY", "SCREEN", "ADD", "SRC_IN", "SRC_ATOP", "SRC_OVER"};
			for (int i = 0; i < a.length; i++) out.add(a[i]);
			return out;
		}
		if (menuLower.equals("menuaction")) {
			String[] a = new String[] {"SHOW_AS_ACTION_ALWAYS", "SHOW_AS_ACTION_COLLAPSE_ACTION_VIEW", "SHOW_AS_ACTION_IF_ROOM", "SHOW_AS_ACTION_NEVER", "SHOW_AS_ACTION_WITH_TEXT"};
			for (int i = 0; i < a.length; i++) out.add(a[i]);
			return out;
		}
		if (menuLower.equals("patternviewmode")) {
			String[] a = new String[] {"CORRECT", "WRONG", "AUTO_DRAW"};
			for (int i = 0; i < a.length; i++) out.add(a[i]);
			return out;
		}
		if (menuLower.equals("gridstretchmode")) {
			String[] a = new String[] {"STRETCH_COLUMN_WIDTH", "STRETCH_SPACING_UNIFORM", "STRETCH_SPACING"};
			for (int i = 0; i < a.length; i++) out.add(a[i]);
			return out;
		}
		if (menuLower.equals("gravity_v")) {
			String[] a = new String[] {"TOP", "BOTTOM", "CENTER_VERTICAL"};
			for (int i = 0; i < a.length; i++) out.add(a[i]);
			return out;
		}
		if (menuLower.equals("gravity_h")) {
			String[] a = new String[] {"LEFT", "RIGHT", "CENTER_HORIZONTAL"};
			for (int i = 0; i < a.length; i++) out.add(a[i]);
			return out;
		}
		if (menuLower.equals("gravity_t")) {
			String[] a = new String[] {"TOP", "CENTER", "BOTTOM"};
			for (int i = 0; i < a.length; i++) out.add(a[i]);
			return out;
		}
		if (menuLower.equals("listscrollparam")) {
			String[] a = new String[] {"SCROLL_STATE_IDLE", "SCROLL_STATE_FLING", "SCROLL_STATE_TOUCH_SCROLL"};
			for (int i = 0; i < a.length; i++) out.add(a[i]);
			return out;
		}
		if (menuLower.equals("recyclerscrollparam")) {
			String[] a = new String[] {"SCROLL_STATE_IDLE", "SCROLL_STATE_SETTLING", "SCROLL_STATE_DRAGGING"};
			for (int i = 0; i < a.length; i++) out.add(a[i]);
			return out;
		}
		if (menuLower.equals("pagerscrollparam")) {
			String[] a = new String[] {"SCROLL_STATE_IDLE", "SCROLL_STATE_SETTLING", "SCROLL_STATE_DRAGGING"};
			for (int i = 0; i < a.length; i++) out.add(a[i]);
			return out;
		}
		if (menuLower.equals("cv_theme")) {
			String[] a = new String[] {"AGATE", "ANDROIDSTUDIO", "ARDUINO_LIGHT", "ARTA", "ASCETIC", "ATELIER_CAVE_DARK", "ATELIER_CAVE_LIGHT", "ATELIER_DUNE_DARK", "ATELIER_DUNE_LIGHT", "ATELIER_ESTUARY_DARK", "ATELIER_ESTUARY_LIGHT", "ATELIER_FOREST_DARK", "ATELIER_FOREST_LIGHT", "ATELIER_HEATH_DARK", "ATELIER_HEATH_LIGHT", "ATELIER_LAKESIDE_DARK", "ATELIER_LAKESIDE_LIGHT", "ATELIER_PLATEAU_DARK", "ATELIER_PLATEAU_LIGHT", "ATELIER_SAVANNA_DARK", "ATELIER_SAVANNA_LIGHT", "ATELIER_SEASIDE_DARK", "ATELIER_SEASIDE_LIGHT", "ATELIER_SULPHURPOOL_DARK", "ATELIER_SULPHURPOOL_LIGHT", "ATOM_ONE_DARK", "ATOM_ONE_LIGHT", "BROWN_PAPER", "CODEPEN_EMBED", "COLOR_BREWER", "DARCULA", "DARK", "DARKULA", "DEFAULT", "DOCCO", "DRACULA", "FAR", "FOUNDATION", "GITHUB", "GITHUB_GIST", "GOOGLECODE", "GRAYSCALE", "GRUVBOX_DARK", "GRUVBOX_LIGHT", "HOPSCOTCH", "HYBRID", "IDEA", "IR_BLACK", "KIMBIE_DARK", "KIMBIE_LIGHT", "MAGULA", "MONO_BLUE", "MONOKAI", "MONOKAI_SUBLIME", "OBSIDIAN", "OCEAN", "PARAISO_DARK", "PARAISO_LIGHT", "POJOAQUE", "PUREBASIC", "QTCREATOR_DARK", "QTCREATOR_LIGHT", "RAILSCASTS", "RAINBOW", "SCHOOL_BOOK", "SOLARIZED_DARK", "SOLARIZED_LIGHT", "SUNBURST", "TOMORROW", "TOMORROW_NIGHT", "TOMORROW_NIGHT_BLUE", "TOMORROW_NIGHT_BRIGHT", "TOMORROW_NIGHT_EIGHTIES", "VS", "VS2015", "XCODE", "XT256", "ZENBURN"};
			for (int i = 0; i < a.length; i++) out.add(a[i]);
			return out;
		}
		if (menuLower.equals("cv_language")) {
			String[] a = new String[] {"AUTO", "1C", "ABNF", "ACCESS_LOG", "ACTIONSCRIPT", "ADA", "APACHE", "APPLESCRIPT", "ARDUINO", "ARM_ASSEMBLY", "ASCII_DOC", "ASPECTJ", "AUTOHOTKEY", "AUTOIT", "AVR_ASSEMBLER", "AWK", "AXAPTA", "BASH", "BASIC", "BNF", "BRAINFUCK", "C_AL", "CAP_N_PROTO", "CEYLON", "CLEAN", "CLOJURE", "CLOJURE_REPL", "CMAKE", "COFFEESCRIPT", "COQ", "CACHE_OBJECT_SCRIPT", "CPP", "CRMSH", "CRYSTAL", "C_SHARP", "CSP", "CSS", "D", "DART", "DELPHI", "DIFF", "DJANGO", "DNS", "DOCKERFILE", "DOS", "DSCONFIG", "DEVICE_TREE", "DUST", "EBNF", "ELIXIR", "ELM", "ERB", "ERLANG", "ERLANG_REPL", "EXCEL", "FIX", "FLIX", "FORTRAN", "F_SHARP", "GAMS", "GAUSS", "GCODE", "GHERKIN", "GLSL", "GO", "GOLO", "GRADLE", "GROOVY", "HAML", "HANDLEBARS", "HASKELL", "HAXE", "HSP", "HTML", "HTMLBARS", "HTTP", "HY", "INFORM_7", "INI", "IRPF90", "JAVA", "JAVASCRIPT", "JBOSS_CLI", "JSON", "JULIA", "KOTLIN", "LASSO", "LDIF", "LEAF", "LESS", "LISP", "LIVECODESERVER", "LIVESCRIPT", "LLVM", "LSL", "LUA", "MAKEFILE", "MARKDOWN", "MATHEMATICA", "MATLAB", "MAXIMA", "MEL", "MERCURY", "MIPS_ASSEMBLY", "MIZAR", "MOJOLICIOUS", "MONKEY", "MOONSCRIPT", "N1QL", "NGINX", "NIMROD", "NIX", "NSIS", "OBJECTIVE_C", "OCAML", "OPENSCAD", "OXYGENE", "PARSER3", "PERL", "PF", "PHP", "PONY", "POWERSHELL", "PROCESSING", "PROFILE", "PROLOG", "PROTOCOL_BUFFERS", "PUPPET", "PURE_BASIC", "PYTHON", "Q", "QML", "R", "RIB", "ROBOCONF", "ROUTEROS", "RSL", "RUBY", "ORACLE_RULES_LANGUAGE", "RUST", "SCALA", "SCHEME", "SCILAB", "SCSS", "SHELL", "SMALI", "SMALLTALK", "SML", "SQF", "SQL", "STAN", "STATA", "STEP21", "STYLUS", "SUBUNIT", "SWIFT", "TAGGERSCRIPT", "TAP", "TCL", "TEX", "THRIFT", "TP", "TWIG", "TYPESCRIPT", "VALA", "VB_NET", "VBSCRIPT", "VBSCRIPT_HTML", "VERILOG", "VHDL", "VIM", "X86_ASSEMBLY", "XL", "XML", "XQUERY", "YAML", "ZEPHIR"};
			for (int i = 0; i < a.length; i++) out.add(a[i]);
			return out;
		}
		if (menuLower.equals("signbuttoncolor")) {
			String[] a = new String[] {"COLOR_DARK", "COLOR_LIGHT", "COLOR_AUTO"};
			for (int i = 0; i < a.length; i++) out.add(a[i]);
			return out;
		}
		if (menuLower.equals("signbuttonsize")) {
			String[] a = new String[] {"SIZE_STANDARD", "SIZE_WIDE", "SIZE_ICON_ONLY"};
			for (int i = 0; i < a.length; i++) out.add(a[i]);
			return out;
		}
		if (menuLower.equals("type")) {
			String[] t = new String[] {"int", "double", "long", "float", "boolean", "String",
				"HashMap<String, Object>", "ArrayList<String>", "ArrayList<Double>",
				"ArrayList<HashMap<String, Object>>"};
			for (int i = 0; i < t.length; i++) out.add(t[i]);
			return out;
		}
		return null;
	}
	
	/** Component ids of one type: ma cache + ComponentBean list. Tries multiple keys for Fragment screens. */
	public  ArrayList<String> resolveComponentIdsByType(int type, String typeName, ArrayList<ComponentData> storedComps) {
		ArrayList<String> out = new ArrayList<String>();
		String javaKey = this.activityName;
		if (javaKey == null || javaKey.length() == 0) javaKey = "MainActivity.java";
		if (!javaKey.endsWith(".java")) javaKey = javaKey + ".java";
		
		// Build candidate keys so Fragment screens also resolve (activityName mismatch fix)
		java.util.LinkedHashSet<String> keys = new java.util.LinkedHashSet<String>();
		keys.add(javaKey);
		keys.add(javaKey.replace(".java", ""));
		try {
			String xmlName = null;
			try { xmlName = getXmlName(); } catch (Throwable ignore) {}
			if (xmlName != null && xmlName.length() > 0) {
				String base = xmlName.replace(".xml", "").trim();
				if (base.length() > 0) {
					keys.add(base + ".java");
					keys.add(base);
					// Frag2 / frag2 style → Frag2Activity.java
					if (base.length() > 0) {
						String cap = Character.toUpperCase(base.charAt(0)) + (base.length() > 1 ? base.substring(1) : "");
						keys.add(cap + "Activity.java");
						keys.add(cap + "Activity");
						keys.add(cap + ".java");
						keys.add(cap);
					}
				}
			}
		} catch (Throwable ignore) {}
		
		for (String key : keys) {
			if (key == null || key.length() == 0) continue;
			try {
				ArrayList<String> m = ma.a(this.f).e(key, type);
				if (m != null) {
					for (int i = 0; i < m.size(); i++) {
						String v = m.get(i);
						if (v != null && v.length() > 0 && !out.contains(v)) out.add(v);
					}
				}
			} catch (Throwable ignore) {}
			try {
				ArrayList<ComponentBean> all = ma.a(this.f).k(key);
				if (all == null || all.isEmpty()) {
					String bare = key.endsWith(".java") ? key.substring(0, key.length() - 5) : key;
					all = ma.a(this.f).k(bare);
				}
				if (all != null) {
					for (int i = 0; i < all.size(); i++) {
						ComponentBean cb = all.get(i);
						if (cb == null) continue;
						boolean typeMatch = (cb.type == type);
						if (!typeMatch && typeName != null && cb.typeName != null) {
							typeMatch = typeName.replace(" ", "").equalsIgnoreCase(cb.typeName.replace(" ", ""));
						}
						// also accept FragmentAdapter by name when typeName matches
						if (!typeMatch && typeName != null && cb.name != null) {
							typeMatch = typeName.replace(" ", "").equalsIgnoreCase(cb.name.replace(" ", ""));
						}
						if (!typeMatch) continue;
						String id = cb.componentId != null ? cb.componentId : cb.name;
						if (id != null && id.length() > 0 && !out.contains(id)) out.add(id);
					}
				}
			} catch (Throwable ignore) {}
		}

		// last resort: match by name (case / space insensitive) so a component like
		// "ProgressDialog" is still found when the menu asks for "Progressdialog".
		// When the menu passes no name we fall back to the component type's own name.
		String wantName = typeName;
		if (wantName == null || wantName.trim().length() == 0) {
			try {
				wantName = com.nexusteam.internal.beans.ComponentBean.getComponentTypeName(type);
			} catch (Throwable ignore) {
			}
		}
		if (out.isEmpty() && wantName != null && wantName.trim().length() > 0) {
			String want = wantName.toLowerCase().replace(" ", "").trim();
			for (String key : keys) {
				try {
					ArrayList<ComponentBean> all = ma.a(this.f).k(key);
					if (all == null) continue;
					for (int i = 0; i < all.size(); i++) {
						ComponentBean cb = all.get(i);
						if (cb == null) continue;
						String id = cb.componentId != null ? cb.componentId : cb.name;
						String tn = ComponentBean.getComponentTypeName(cb.type);
						String have = ((id == null ? "" : id) + "|"
								+ (cb.name == null ? "" : cb.name) + "|"
								+ (cb.typeName == null ? "" : cb.typeName) + "|"
								+ (tn == null ? "" : tn)).toLowerCase().replace(" ", "");
						if (have.indexOf(want) >= 0 && id != null && id.length() > 0 && !out.contains(id)) {
							out.add(id);
						}
					}
				} catch (Throwable ignore) {}
			}
		}
		if (out.isEmpty() && wantName != null && wantName.trim().length() > 0) {
			// no matching component in the project: still offer one entry so the block works
			out.add(wantName.trim());
		}
		return out;
	}
	
	/** Every view of the activity (any type) - used when a menu has no concrete view type. */
	public ArrayList<Pair<Integer, String>> loadAnyViewPairs(String[] xmlCandidates) {
		ArrayList<Pair<Integer, String>> out = new ArrayList<Pair<Integer, String>>();
		try {
			ArrayList<ViewBean> allBeans = null;
			// PRIMARY: ma/lw
			try {
				lw data = ma.a(this.f);
				if (data != null && xmlCandidates != null) {
					for (int xi = 0; xi < xmlCandidates.length; xi++) {
						String cand = xmlCandidates[xi];
						if (cand == null || cand.length() == 0) continue;
						allBeans = data.a(cand);
						if (allBeans != null && !allBeans.isEmpty()) break;
						String alt = cand.endsWith(".xml") ? cand.substring(0, cand.length() - 4) : (cand + ".xml");
						allBeans = data.a(alt);
						if (allBeans != null && !allBeans.isEmpty()) break;
					}
				}
			} catch (Throwable ignore) {}
			// FALLBACK: reuse activity loader (ma + layoutstore)
			if (allBeans == null || allBeans.isEmpty()) {
				allBeans = loadActivityViewBeans();
			}
			if (allBeans != null) {
				for (int bi = 0; bi < allBeans.size(); bi++) {
					ViewBean vb = allBeans.get(bi);
					if (vb == null) continue;
					// clean field name ("@+id/button1" -> "button1"); fall back to the tag name
					String vid = LogicEditorHelpers.normalizeViewId(vb.id);
					if (vid.length() == 0) vid = LogicEditorHelpers.normalizeViewId(vb.name);
					if (vid.length() == 0) continue;
					out.add(new Pair<Integer, String>(Integer.valueOf(vb.type), vid));
				}
			}
		} catch (Throwable t) {
			Log.e("VIEW_PALETTE", "loadAnyViewPairs", t);
		}
		return out;
	}
	
	/**
* Menus that LogicEditorBlockCallbacks.d(fn) already handles with its own dialog
* (visibility, variable / list / map selectors, fixed value lists, built-in components).
* These must NEVER fall into the "unknown menu -> treat as view" fallback, otherwise the
* view selector (title "Select widget") opens with an empty list. Keep lowercase.
*/	
	public  static final java.util.HashSet<String> D_SELECTOR_MENUS = new java.util.HashSet<String>(
	java.util.Arrays.asList(
	"visible", "varint", "varbool", "varstr", "varmap",
	// typed variable menus (%m.varFloat / %m.float / %m.char ...) - variable selector, not widgets
	"varbyte", "varshort", "byte", "short",
	"varint32", "varfloat", "varlong", "varchar",
	"int", "float", "long", "char", "double", "boolean", "string",
	"listint", "liststr", "listmap", "list",
	"cachemode", "animatorproperty", "aniinterpolator", "anirepeatmode",
	"directorytype", "method", "requesttype", "providertype", "maptype",
	"markercolor", "orientation", "command", "name",
	"intentaction", "intentflags", "activity", "calendar", "calendarfield",
	"vibrator", "firebaseauth", "firebasestorage", "speechtotext",
	"datepickerdialog", "timepickerdialog", "asynctask", "notification",
	"resstring", "resstr", "fa", "fragmentadapterx"));
	
	/** All %m.xxx view menus that should open view selector (built-in + user custom class). */
	public  boolean isExtraViewMenu(String menu) {
		if (menu == null) return false;
		String m = menu.toLowerCase().replace(" ", "").trim();
		if (m.length() == 0) return false;
		// d(fn) ke apne dialog wale menus (visible, varMap, listMap, ...) view selector nahi hain
		if (D_SELECTOR_MENUS.contains(m)) return false;
		// Known map (MaterialSwitch, RecyclerView, …)
		if (resolveViewTypeForMenu(m) != null) return true;
		if (m.equals("view") || m.equals("textview") || m.equals("edittext")
		|| m.equals("button") || m.equals("imageview") || m.equals("imagebutton")
		|| m.equals("checkbox") || m.equals("radiobutton") || m.equals("switch")
		|| m.equals("listview") || m.equals("gridview") || m.equals("spinner")
		|| m.equals("webview") || m.equals("mapview") || m.equals("adview")
		|| m.equals("calendarview") || m.equals("progressbar") || m.equals("seekbar")
		|| m.equals("ratingbar") || m.equals("viewpager") || m.equals("viewpager2")
		|| m.equals("recyclerview") || m.equals("materialbutton")
		|| m.equals("materialcardview") || m.equals("cardview")
		|| m.equals("tablayout") || m.equals("bottomnavigation")
		|| m.equals("bottomnavigationview") || m.equals("navigationview")
		|| m.equals("textinputlayout") || m.equals("chip") || m.equals("chipgroup")
		|| m.equals("videoview") || m.equals("searchview")
		|| m.equals("lottie") || m.equals("lottieanimationview")
		|| m.equals("circleimageview") || m.equals("coordinatorlayout")
		|| m.equals("constraintlayout") || m.equals("nestedscrollview")
		|| m.equals("swiperefreshlayout") || m.equals("motionlayout")
		|| m.equals("collapsingtoolbarlayout") || m.equals("materialswitch")
		|| m.equals("switchmaterial") || m.equals("linearlayout")
		|| m.equals("gridlayout") || m.equals("framelayout")
		|| m.equals("relativelayout") || m.equals("scrollview")
		|| m.equals("horizontalscrollview") || m.equals("tablayout")
		|| m.equals("mywidget") || m.equals("viewgroup") || m.equals("signinbutton")) {
			return true;
		}
		// Component / fixed-value menus → not a view selector
		if (isComponentMenuExtra(menu) || componentTypeForMenu(m) > 0) return false;
		try {
			if (getExtraSelectorValues(m) != null) return false;
		} catch (Throwable ignore) {}
		// Custom component type from component.json (e.g. %m.ExFilePicker)
		// MUST open component selector (d), NOT view selector (e)
		if (isCustomComponentMenu(menu)) return false;
		// Unknown → still treat as possible view class name (custom widgets in layout)
		return true;
	}
	
	/**
* True when menu name matches a ComponentManager typeName (custom component.json entry).
* Example: %m.ExFilePicker → menu "ExFilePicker" → true.
*/	
	public boolean isCustomComponentMenu(String menu) {
		if (menu == null || menu.length() == 0) return false;
		String key = menu.trim().replace(" ", "").toLowerCase();
		try {
			com.nexusteam.internal.manager.ComponentManager cm =
			com.nexusteam.internal.manager.ComponentManager.getInstance();
			try { cm.refreshCustomComponents(); } catch (Throwable ignore) {}
			java.util.List<com.nexusteam.internal.beans.ComponentBean> list = cm.getCustomComponents();
			if (list == null) return false;
			for (int i = 0; i < list.size(); i++) {
				com.nexusteam.internal.beans.ComponentBean cb = list.get(i);
				if (cb == null) continue;
				if (cb.typeName != null) {
					String tn = cb.typeName.replace(" ", "").toLowerCase();
					if (key.equals(tn)) return true;
				}
				if (cb.name != null) {
					String nm = cb.name.replace(" ", "").toLowerCase();
					if (key.equals(nm)) return true;
				}
			}
		} catch (Throwable ignore) {}
		return false;
	}
	
	/** Resolve custom component type int from ComponentManager, or -1. */
	public int customComponentTypeForMenu(String menu) {
		if (menu == null) return -1;
		String key = menu.trim().replace(" ", "").toLowerCase();
		try {
			com.nexusteam.internal.manager.ComponentManager cm =
			com.nexusteam.internal.manager.ComponentManager.getInstance();
			try { cm.refreshCustomComponents(); } catch (Throwable ignore) {}
			java.util.List<com.nexusteam.internal.beans.ComponentBean> list = cm.getCustomComponents();
			if (list == null) return -1;
			for (int i = 0; i < list.size(); i++) {
				com.nexusteam.internal.beans.ComponentBean cb = list.get(i);
				if (cb == null) continue;
				if (cb.typeName != null
				&& key.equals(cb.typeName.replace(" ", "").toLowerCase())) {
					return cb.type;
				}
				if (cb.name != null
				&& key.equals(cb.name.replace(" ", "").toLowerCase())) {
					return cb.type;
				}
			}
		} catch (Throwable ignore) {}
		return -1;
	}
	
	public  boolean isComponentMenuExtra(String menu) {
		if (menu == null) return false;
		String m = menu.toLowerCase().replace(" ", "").trim();
		if (componentTypeForMenu(m) > 0) return true;
		if (isCustomComponentMenu(menu)) return true;
		return m.equals("fragmentadapter") || m.equals("handler") || m.equals("clipboard")
		|| m.equals("adapter") || m.equals("progressdialog") || m.equals("file")
		|| m.equals("sharedpreferences") || m.equals("intent") || m.equals("timer")
		|| m.equals("dialog") || m.equals("mediaplayer") || m.equals("soundpool")
		|| m.equals("objectanimator") || m.equals("gyroscope") || m.equals("locationmanager")
		|| m.equals("camera") || m.equals("filepicker") || m.equals("requestnetwork")
		|| m.equals("bluetoothconnect") || m.equals("speechrecognize") || m.equals("texttospeech");
	}
	
	public  boolean isCustomListBindEvent() {
		// ONLY exact event name — never substring on h/placeholder.
		// type = real event ("onClick" / "onCustomListBind"); h = placeholder ("%m.view").
		try {
			String e = getCurrentEventName();
			if (e == null) e = "";
			e = e.trim();
			return "onCustomListBind".equals(e) || "onBindCustomView".equals(e);
		} catch (Throwable ignore) {}
		return false;
	}
	
	public  String bindOwnerWidgetId() {
		String ownerId = this.g;
		if (ownerId == null || ownerId.length() == 0) {
			try { ownerId = this.widgetId; } catch (Throwable ignore) {}
		}
		return ownerId;
	}
	
	public  String projectDataDir() {
		try {
			if (this.f != null && this.f.length() > 0) {
				return FileUtil.getExternalStorageDir() + "/.blacklogics/data/" + this.f + "/";
			}
		} catch (Throwable ignore) {}
		return null;
	}
	
	/** layoutstore binary se entry ka XML nikaalo (same format as IdXmlScanner). */
	public  String readLayoutStoreXml(String entryName) {
		if (entryName == null || entryName.trim().isEmpty()) return null;
		String dataDir = projectDataDir();
		if (dataDir == null) return null;
		String want = entryName.replace(".xml", "").trim();
		File storeFile = new File(dataDir, "layoutstore");
		if (!storeFile.exists()) return null;
		FileInputStream fis = null;
		DataInputStream in = null;
		try {
			byte[] raw = new byte[(int) storeFile.length()];
			fis = new FileInputStream(storeFile);
			int read = fis.read(raw);
			if (read <= 0) return null;
			byte[] key = "NEXUS_LAYOUT_KEY_7734".getBytes();
			byte[] plain = new byte[raw.length];
			for (int i = 0; i < raw.length; i++) {
				plain[i] = (byte) (raw[i] ^ key[i % key.length]);
			}
			in = new DataInputStream(new ByteArrayInputStream(plain));
			in.readInt(); // version
			int entryCount = in.readInt();
			for (int i = 0; i < entryCount; i++) {
				String name = in.readUTF();
				String xml = in.readUTF();
				int rootCount = in.readInt();
				for (int r = 0; r < rootCount; r++) {
					skipLayoutStoreNode(in);
				}
				if (name == null) continue;
				String n = name.replace(".xml", "").trim();
				if (want.equals(n) || want.equalsIgnoreCase(n)
				|| want.equals(name) || (want + ".xml").equals(name)) {
					return xml;
				}
			}
		} catch (Throwable t) {
			Log.e("VIEW_PALETTE", "readLayoutStoreXml " + entryName, t);
		} finally {
			try { if (in != null) in.close(); } catch (Throwable ignore) {}
			try { if (fis != null) fis.close(); } catch (Throwable ignore) {}
		}
		return null;
	}
	
	public  void skipLayoutStoreNode(DataInputStream in) throws Exception {
		in.readUTF();
		in.readBoolean();
		in.readBoolean();
		in.readUTF();
		in.readUTF();
		int attrCount = in.readInt();
		for (int i = 0; i < attrCount; i++) {
			in.readUTF();
			in.readUTF();
		}
		int childCount = in.readInt();
		for (int i = 0; i < childCount; i++) {
			skipLayoutStoreNode(in);
		}
	}
	
	/** Activity layout XML se listview/recycler ke app:customView value nikaalo. */
	public  String extractCustomViewAttrFromXml(String xml, String ownerId) {
		if (xml == null || ownerId == null) return null;
		try {
			org.xmlpull.v1.XmlPullParserFactory factory =
			org.xmlpull.v1.XmlPullParserFactory.newInstance();
			org.xmlpull.v1.XmlPullParser parser = factory.newPullParser();
			parser.setFeature(org.xmlpull.v1.XmlPullParser.FEATURE_PROCESS_NAMESPACES, false);
			parser.setInput(new StringReader(xml));
			int event = parser.getEventType();
			while (event != org.xmlpull.v1.XmlPullParser.END_DOCUMENT) {
				if (event == org.xmlpull.v1.XmlPullParser.START_TAG) {
					String foundId = null;
					String foundCv = null;
					for (int i = 0; i < parser.getAttributeCount(); i++) {
						String an = parser.getAttributeName(i);
						String av = parser.getAttributeValue(i);
						if (an == null || av == null) continue;
						if ("android:id".equals(an) || "id".equals(an)) {
							foundId = av;
							if (foundId.startsWith("@+id/")) foundId = foundId.substring(5);
							else if (foundId.startsWith("@id/")) foundId = foundId.substring(4);
							else if (foundId.startsWith("@+android:id/")) foundId = foundId.substring(13);
							else if (foundId.startsWith("@android:id/")) foundId = foundId.substring(12);
						}
						if ("app:customView".equals(an) || "customView".equals(an)) {
							foundCv = av.trim();
						}
					}
					if (ownerId.equals(foundId) && foundCv != null && foundCv.length() > 0
					&& !"none".equalsIgnoreCase(foundCv)) {
						return foundCv.replace(".xml", "");
					}
				}
				event = parser.next();
			}
		} catch (Throwable t) {
			Log.e("VIEW_PALETTE", "extractCustomViewAttrFromXml", t);
		}
		return null;
	}
	
	/** Custom layout XML se saare android:id → ViewBean list. */
	public  ArrayList<ViewBean> parseIdsFromXml(String xml) {
		ArrayList<ViewBean> out = new ArrayList<ViewBean>();
		if (xml == null || xml.trim().isEmpty()) return out;
		try {
			org.xmlpull.v1.XmlPullParserFactory factory =
			org.xmlpull.v1.XmlPullParserFactory.newInstance();
			org.xmlpull.v1.XmlPullParser parser = factory.newPullParser();
			parser.setFeature(org.xmlpull.v1.XmlPullParser.FEATURE_PROCESS_NAMESPACES, false);
			parser.setInput(new StringReader(xml));
			int event = parser.getEventType();
			while (event != org.xmlpull.v1.XmlPullParser.END_DOCUMENT) {
				if (event == org.xmlpull.v1.XmlPullParser.START_TAG) {
					String tag = parser.getName();
					String foundId = null;
					for (int i = 0; i < parser.getAttributeCount(); i++) {
						String an = parser.getAttributeName(i);
						String av = parser.getAttributeValue(i);
						if (an == null || av == null) continue;
						if ("android:id".equals(an) || "id".equals(an)) {
							foundId = av;
							if (foundId.startsWith("@+id/")) foundId = foundId.substring(5);
							else if (foundId.startsWith("@id/")) foundId = foundId.substring(4);
							else if (foundId.startsWith("@+android:id/")) foundId = foundId.substring(13);
							else if (foundId.startsWith("@android:id/")) foundId = foundId.substring(12);
							break;
						}
					}
					if (foundId != null && foundId.length() > 0) {
						ViewBean vb = new ViewBean();
						vb.id = foundId;
						try {
							int t = ViewBean.getViewTypeByTypeName(tag);
							if (t >= 0) vb.type = t;
						} catch (Throwable ignore) {}
						out.add(vb);
					}
				}
				event = parser.next();
			}
		} catch (Throwable t) {
			Log.e("VIEW_PALETTE", "parseIdsFromXml", t);
		}
		return out;
	}
	
	public String resolveCustomViewLayoutName() {
		String ownerId = bindOwnerWidgetId();
		String customViewName = null;
		
		// 1) PRIMARY — ma/lw ViewBean.customView (Sketchware path)
		try {
			if (ownerId != null) {
				String xn = null;
				try { xn = getXmlName(); } catch (Throwable ignore) {}
				ViewBean vb = null;
				if (xn != null) {
					try { vb = ma.a(this.f).e(xn, ownerId); } catch (Throwable ignore) {}
				}
				if (vb == null) {
					try {
						ArrayList<ViewBean> all = loadActivityViewBeans();
						if (all != null) {
							for (int i = 0; i < all.size(); i++) {
								ViewBean b = all.get(i);
								if (b != null && ownerId.equals(b.id)) { vb = b; break; }
							}
						}
					} catch (Throwable ignore) {}
				}
				if (vb != null && vb.customView != null
				&& vb.customView.trim().length() > 0
				&& !"none".equalsIgnoreCase(vb.customView.trim())) {
					customViewName = vb.customView;
				}
			}
		} catch (Exception ignored) {}
		
		// 3) NEW editor path: layoutstore activity XML → app:customView on listview
		if (customViewName == null || customViewName.length() == 0) {
			try {
				String[] actKeys = new String[] {
					this.activityName,
					this.activityName != null ? this.activityName.replace(".java", "") : null,
					getXmlName(),
					getXmlName() != null ? getXmlName().replace(".xml", "") : null
				};
				for (int i = 0; i < actKeys.length && (customViewName == null || customViewName.length() == 0); i++) {
					if (actKeys[i] == null) continue;
					String xml = readLayoutStoreXml(actKeys[i]);
					if (xml == null) continue;
					customViewName = extractCustomViewAttrFromXml(xml, ownerId);
				}
			} catch (Throwable t) {
				Log.e("VIEW_PALETTE", "resolve from layoutstore", t);
			}
		}
		
		if (customViewName == null || customViewName.length() == 0) return null;
		if ("none".equalsIgnoreCase(customViewName.trim())) return null;
		return customViewName.replace(".xml", "").trim();
	}
	
	/**
* Custom-list item layout widgets.
* PRIMARY = Sketchware path: ma.a(scId).a(xmlName)  (same save/load as design editor)
* FALLBACK = layoutstore / res XML → parseIdsFromXml (no ViewParser)
*/	
	public ArrayList<ViewBean> loadCustomViewItemBeans(String customViewName) {
		ArrayList<ViewBean> itemBeans = new ArrayList<ViewBean>();
		if (customViewName == null || customViewName.length() == 0) return itemBeans;
		
		String raw = customViewName.replace(".xml", "").trim();
		StringBuilder sn = new StringBuilder();
		for (int ci = 0; ci < raw.length(); ci++) {
			char ch = raw.charAt(ci);
			if (Character.isUpperCase(ch) && ci > 0) sn.append('_');
			sn.append(Character.toLowerCase(ch));
		}
		String itemXml = sn.toString();
		String[] keys = new String[] {
			raw + ".xml", itemXml + ".xml", raw, itemXml
		};
		
		// 1) PRIMARY — ma / lw (same store design editor writes to)
		try {
			lw data = ma.a(this.f);
			if (data != null) {
				for (int i = 0; i < keys.length; i++) {
					String k = keys[i];
					if (k == null || k.length() == 0) continue;
					ArrayList<ViewBean> got = data.a(k);
					if (got != null && !got.isEmpty()) {
						Log.d("VIEW_PALETTE", "loadCustomViewItemBeans ma hit=" + k + " n=" + got.size());
						return new ArrayList<ViewBean>(got);
					}
				}
			}
		} catch (Throwable t) {
			Log.e("VIEW_PALETTE", "loadCustomViewItemBeans ma", t);
		}
		
		// 2) FALLBACK — layoutstore XML → simple id parse (no ViewParser)
		for (int i = 0; i < keys.length; i++) {
			try {
				String xml = readLayoutStoreXml(keys[i]);
				if (xml == null || xml.trim().isEmpty()) continue;
				ArrayList<ViewBean> parsed = parseIdsFromXml(xml);
				if (parsed != null && !parsed.isEmpty()) {
					Log.d("VIEW_PALETTE", "loadCustomViewItemBeans layoutstore=" + keys[i] + " n=" + parsed.size());
					return parsed;
				}
			} catch (Throwable ignore) {}
		}
		
		Log.d("VIEW_PALETTE", "loadCustomViewItemBeans EMPTY for " + customViewName);
		return itemBeans;
	}
	
	/**
* Activity / normal event widgets — THIS activity only.
* PRIMARY = ma.a(scId).a(xmlName)  ← exact Sketchware LogicEditor path
* Key order: ProjectFileBean.getXmlName() → getXmlName() → common aliases → all ma keys
* FALLBACK = layoutstore XML → parseIdsFromXml (no ViewParser)
*/	
	/** Last non-empty view list of this screen: the layout cannot change while the logic editor is open. */
	private ArrayList<ViewBean> goodViewBeans;
	private String goodViewBeansFor;
	
	public ArrayList<ViewBean> loadActivityViewBeans() {
		String ck = this.activityName == null ? "" : this.activityName;
		ArrayList<ViewBean> r = loadActivityViewBeansRaw();
		if (r != null && !r.isEmpty()) {
			goodViewBeans = new ArrayList<ViewBean>(r);
			goodViewBeansFor = ck;
			return r;
		}
		// ma cache can be momentarily empty (not warmed up yet) -> reuse the last good list
		// instead of hiding every widget block / empty selector
		if (goodViewBeans != null && ck.equals(goodViewBeansFor)) {
			Log.d("VIEW_PALETTE", "loadActivityViewBeans EMPTY -> using cached n=" + goodViewBeans.size());
			return new ArrayList<ViewBean>(goodViewBeans);
		}
		return r != null ? r : new ArrayList<ViewBean>();
	}
	
	private ArrayList<ViewBean> loadActivityViewBeansRaw() {
		ArrayList<ViewBean> beans = new ArrayList<ViewBean>();
		
		try {
			lw data = ma.a(this.f);
			if (data != null) {
				// Build candidate keys in priority order
				java.util.LinkedHashSet<String> candidates = new java.util.LinkedHashSet<String>();
				
				// A) ProjectFileBean (design editor key) — highest priority
				try {
					if (this.m != null) {
						String px = this.m.getXmlName();
						if (px != null && px.length() > 0) candidates.add(px);
						if (this.m.fileName != null && this.m.fileName.length() > 0) {
							candidates.add(this.m.fileName.toLowerCase() + ".xml");
							candidates.add(this.m.fileName.toLowerCase());
						}
					}
				} catch (Throwable ignore) {}
				
				// B) getXmlName() (now fixed to return main.xml not main_activity.xml)
				try {
					String xn = getXmlName();
					if (xn != null && xn.length() > 0) {
						candidates.add(xn);
						candidates.add(xn.endsWith(".xml") ? xn.substring(0, xn.length() - 4) : xn + ".xml");
					}
				} catch (Throwable ignore) {}
				
				// C) activityName aliases
				String act = this.activityName != null ? this.activityName.replace(".java", "").trim() : "";
				if (act.length() > 0) {
					candidates.add(act.toLowerCase() + ".xml");
					candidates.add(act.toLowerCase());
					// MainActivity → main.xml
					if (act.endsWith("Activity") && act.length() > 8) {
						String base = act.substring(0, act.length() - 8).toLowerCase();
						candidates.add(base + ".xml");
						candidates.add(base);
					}
					candidates.add("main.xml");
					candidates.add("main");
				}
				
				// Try each candidate
				for (String key : candidates) {
					if (key == null || key.length() == 0) continue;
					// Skip drawer layout files — those are side menus, not activity body
					String low = key.toLowerCase();
					if (low.startsWith("_drawer_") || low.contains("_drawer_")) continue;
					ArrayList<ViewBean> got = data.a(key);
					if (got != null && !got.isEmpty()) {
						Log.d("VIEW_PALETTE", "loadActivityViewBeans HIT key=" + key
						+ " n=" + got.size() + " ids=" + idsPreview(got));
						return new ArrayList<ViewBean>(got);
					}
				}
				
				// D) Last resort: scan ALL keys in ma, pick best non-drawer match
				try {
					java.util.Set<String> allKeys = data.getViewFileNames();
					Log.d("VIEW_PALETTE", "loadActivityViewBeans miss; ma keys=" + allKeys);
					if (allKeys != null) {
						for (String key : allKeys) {
							if (key == null) continue;
							String low = key.toLowerCase();
							if (low.startsWith("_drawer_") || low.contains("_drawer_")) continue;
							ArrayList<ViewBean> got = data.a(key);
							if (got != null && !got.isEmpty()) {
								// Prefer key that looks like this activity
								boolean nameMatch = act.length() > 0
								&& (low.contains(act.toLowerCase())
								|| (act.toLowerCase().startsWith(low.replace(".xml", ""))));
								if (nameMatch || "main.xml".equals(low) || "main".equals(low)) {
									Log.d("VIEW_PALETTE", "loadActivityViewBeans SCAN hit key=" + key
									+ " n=" + got.size() + " ids=" + idsPreview(got));
									return new ArrayList<ViewBean>(got);
								}
							}
						}
						// absolute last: first non-drawer non-empty list
						for (String key : allKeys) {
							if (key == null) continue;
							String low = key.toLowerCase();
							if (low.startsWith("_drawer_") || low.contains("_drawer_")) continue;
							ArrayList<ViewBean> got = data.a(key);
							if (got != null && !got.isEmpty()) {
								Log.d("VIEW_PALETTE", "loadActivityViewBeans SCAN fallback key=" + key
								+ " n=" + got.size() + " ids=" + idsPreview(got));
								return new ArrayList<ViewBean>(got);
							}
						}
					}
				} catch (Throwable t) {
					Log.e("VIEW_PALETTE", "getViewFileNames", t);
				}
			}
		} catch (Throwable t) {
			Log.e("VIEW_PALETTE", "loadActivityViewBeans ma", t);
		}
		
		// 2) FALLBACK — layoutstore XML → simple id parse (no ViewParser)
		String[] fbKeys = new String[] {
			"main", "main.xml",
			this.activityName,
			this.activityName != null ? this.activityName.replace(".java", "") : null,
			null
		};
		try { fbKeys[4] = getXmlName(); } catch (Throwable ignore) {}
		for (int i = 0; i < fbKeys.length; i++) {
			if (fbKeys[i] == null || fbKeys[i].length() == 0) continue;
			try {
				String xml = readLayoutStoreXml(fbKeys[i]);
				if (xml == null || xml.trim().isEmpty()) continue;
				ArrayList<ViewBean> parsed = parseIdsFromXml(xml);
				if (parsed != null && !parsed.isEmpty()) {
					Log.d("VIEW_PALETTE", "loadActivityViewBeans layoutstore=" + fbKeys[i]
					+ " n=" + parsed.size() + " ids=" + idsPreview(parsed));
					return parsed;
				}
			} catch (Throwable ignore) {}
		}
		
		Log.d("VIEW_PALETTE", "loadActivityViewBeans EMPTY activity=" + this.activityName);
		return beans;
	}
	
	private static String idsPreview(ArrayList<ViewBean> list) {
		if (list == null) return "[]";
		StringBuilder sb = new StringBuilder("[");
		int n = Math.min(list.size(), 8);
		for (int i = 0; i < n; i++) {
			ViewBean vb = list.get(i);
			if (i > 0) sb.append(',');
			sb.append(vb != null ? vb.id : "null");
		}
		if (list.size() > 8) sb.append(",...");
		sb.append(']');
		return sb.toString();
	}
	
	/**
* Collect unique view type names currently present in this activity's ViewBeans
* (or custom-item beans when onBindCustomView). Used to hide specialized palette
* blocks that have no matching widget in the layout.
*/	
	public java.util.HashSet<String> getPresentViewTypeNames() {
		java.util.HashSet<String> out = new java.util.HashSet<String>();
		try {
			ArrayList<ViewBean> beans;
			if (isCustomListBindEvent()) {
				beans = loadCustomViewItemBeans(resolveCustomViewLayoutName());
			} else {
				beans = loadActivityViewBeans();
			}
			if (beans == null) return out;
			for (int i = 0; i < beans.size(); i++) {
				ViewBean vb = beans.get(i);
				if (vb == null) continue;
				String tn = null;
				try { tn = ViewBean.getViewTypeName(vb.type); } catch (Throwable ignore) {}
				if (tn == null || tn.length() == 0) {
					if (vb.name != null && vb.name.length() > 0) {
						tn = vb.name;
						if (tn.contains(".")) tn = tn.substring(tn.lastIndexOf('.') + 1);
					}
				}
				if (tn != null && tn.length() > 0) {
					out.add(tn);
					out.add(tn.toLowerCase());
				}
				if (vb.convert != null && vb.convert.length() > 0) {
					String c = vb.convert;
					if (c.contains(".")) c = c.substring(c.lastIndexOf('.') + 1);
					out.add(c);
					out.add(c.toLowerCase());
				}
			}
		} catch (Throwable t) {
			Log.e("VIEW_PALETTE", "getPresentViewTypeNames", t);
		}
		return out;
	}
	
	/** True if layout currently has a view whose type matches any of the given names (case-insensitive). */
	public boolean hasAnyViewType(String... typeNames) {
		if (typeNames == null || typeNames.length == 0) return false;
		java.util.HashSet<String> present = getPresentViewTypeNames();
		if (present.isEmpty()) return false;
		for (int i = 0; i < typeNames.length; i++) {
			String t = typeNames[i];
			if (t == null) continue;
			if (present.contains(t) || present.contains(t.toLowerCase())) return true;
		}
		return false;
	}
}
