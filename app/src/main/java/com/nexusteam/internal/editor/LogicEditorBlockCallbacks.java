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
import com.nexusteam.internal.ev;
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
 * LogicEditorBlockCallbacks
 * fr interface callbacks (block click/long-press/drop) and block property popups.
 * Part of the split of the original LogicEditorActivity (chain: LogicEditorBase -> LogicEditorListeners -> LogicEditorViewSelector -> LogicEditorPalette -> LogicEditorDialogs -> LogicEditorHelpers -> LogicEditorCodeToBlock -> LogicEditorBlockCallbacks -> LogicEditorTouchHandler -> LogicEditorActivity).
 */
public abstract class LogicEditorBlockCallbacks extends LogicEditorCodeToBlock {

	/** view id -> converted class name (ViewBean.convert), shown in the selector label. */
	protected final java.util.HashMap<String, String> viewConvertNames =
			new java.util.HashMap<String, String>();
	public  fm a(fm var1, int var2, int var3, boolean var4) {
		var1 = this.e.a(var1, var2, var3, var4);
		if (!var4) {
			var1.setOnTouchListener(owner());
		}
		
		return var1;
	}

	public  fm a(BlockBean var1) {
		fm block = new fm(owner(), Integer.valueOf(var1.id), var1.spec, var1.type, var1.typeName, var1.opCode);
		// Preserve custom block flag + color from bean (constructor only sets isCustomBlock when id < 0)
		if (var1.isCustomBlock) {
			block.isCustomBlock = true;
			block.originalId = var1.originalId;
			block.z = var1.color;
			// remember it per project: /data/<sc_id>/custom_blocks/used.json
			try {
				com.nexusteam.internal.editor.CustomBlockStore.record(this.f, var1);
			} catch (Throwable ignore) {}
		}
		return block;
	}

	public  void a() {
		this.invalidateOptionsMenu();
	}

	public  void a(int var1, int var2) {
		this.c.a();
		this.currentPaletteIndex = var1;
		
		// Category -1 = XML Strings (Sketchware Pro style)
		// Path: /storage/emulated/0/.blacklogics/data/<sc_id>/files/resource/values/strings.xml
		if (var1 == -1) {
			loadXmlStringResourceBlocks();
			return;
		}
		
		if (var1 >= 9) {
			loadCustomBlocks(var1, var2);
			return;
		}
		
		
		switch(var1) {
			case -2:
			// "Utils Blocks" — the extra 500 blocks, grouped with section headers
			com.nexusteam.internal.NewBlocks.addToPalette(this, com.nexusteam.internal.NewBlocks.CAT_UTILS);
			break;
			case 0:
			if (isImportsEvent()) {
				// Sirf Imports-specific blocks — variable add/remove nahi
				this.addEventSpecificBlocks();
			} else {
				this.c(StringResourceManager.a().a(this.getApplicationContext(),
				com.nexusteam.blacklogics.R.string.logic_editor_panel_button_add_variable), "variableAdd");
				this.c(StringResourceManager.a().a(this.getApplicationContext(),
				com.nexusteam.blacklogics.R.string.logic_editor_panel_button_remove_variable), "variableRemove");
				this.c("Custom variable", "variableCustom");
				this.c("Duplicate variable", "variableDuplicate");
				this.c("Add many variables", "variableAddMany");
				this.c("Variable list", "variableList");
				this.c("Find unused variables", "variableUnused");
				this.addEventSpecificBlocks();
				this.k();
				this.addNewSwpVariableBlocks();
				// custom variable ke get / set blocks (NewBlocks: category 0)
				com.nexusteam.internal.NewBlocks.addToPalette(this, 0);
			}
			break;
			case 1:
			this.c(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.logic_editor_panel_button_add_list), "listAdd");
			this.c(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.logic_editor_panel_button_remove_list), "listRemove");
			this.l();
			this.addNewSwpListBlocks();
			break;
			case 2:
			this.b("c", "repeat");
			this.b("c", "forever");
			this.b("f", "break");
			this.b("c", "if");
			this.b("e", "ifElse");
			this.b("c", "repeatKnownNum");
			this.b("c", "RepeatKnownNumDescending");
			this.b("c", "forLoopIncrease");
			this.b("c", "switchStr");
			this.b("c", "caseStr");
			this.b("c", "switchNum");
			this.b("c", "caseNum");
			this.b("c", "defaultSwitch");
			this.b("f", "returnString");
			this.b("f", "returnNumber");
			this.b("f", "returnBoolean");
			this.b("f", "returnMap");
			this.b("f", "returnListStr");
			this.b("f", "returnListMap");
			this.b("f", "returnView");
		this.b("d", "ternaryNumber");
		this.b("s", "ternaryString");
		this.b("c", "whileLoop");
		this.b("e", "tryCatch");
			this.addNewSwpControlBlocks();
			break;
			case 3:
			this.b("b", "true");
			this.b("b", "false");
			this.b("b", "<");
			this.b("b", "=");
			this.b("b", ">");
			this.b("b", "&&");
			this.b("b", "||");
			this.b("b", "not");
			this.b("d", "+");
			this.b("d", "-");
			this.b("d", "*");
			this.b("d", "/");
			this.b("d", "%");
			this.b("d", "random");
			this.b("d", "stringLength");
			this.b("s", "stringJoin");
			this.b("d", "stringIndex");
			this.b("d", "stringLastIndex");
			this.b("s", "stringSub");
			this.b("b", "stringEquals");
			this.b("b", "stringContains");
			this.b("s", "stringReplace");
			this.b("s", "stringReplaceFirst");
			this.b("s", "stringReplaceAll");
			this.b("s", "trim");
			this.b("s", "toUpperCase");
			this.b("s", "toLowerCase");
			this.b("d", "toNumber");
			this.b("s", "toString");
			this.b("s", "toStringWithDecimal");
			this.b("s", "toStringFormat");
			this.b(" ", "strToMap");
			this.b("s", "mapToStr");
			this.b(" ", "strToListMap");
			this.b("s", "listMapToStr");
			this.b("b", "stringMatches");
		this.b("s", "reverse");
		this.b("s", "html");
		this.b("d", "toHashCode");
			this.b(" ", "GsonStringToListString");
		this.b(" ", "GsonStringToListNumber");
		this.b("s", "GsonListTojsonString");
		this.b(" ", "stringSplitToList");
			this.b(" ", "addSourceDirectly");
			this.b("b", "asdBoolean");
		this.b("d", "asdNumber");
		this.b("s", "asdString");
			
			this.addNewSwpOperatorBlocks();
			// naye operator + resource-value blocks (NewBlocks: CAT_OPERATOR)
			this.c("Search blocks", "nbSearch");
			com.nexusteam.internal.NewBlocks.addToPalette(this, com.nexusteam.internal.NewBlocks.CAT_OPERATOR);
			break;
			case 4:
			this.b("d", "mathGetDip");
			this.b("d", "mathGetDisplayWidth");
			this.b("d", "mathGetDisplayHeight");
			this.b("d", "mathPi");
			this.b("d", "mathE");
			this.b("d", "mathPow");
			this.b("d", "mathMin");
			this.b("d", "mathMax");
			this.b("d", "mathSqrt");
			this.b("d", "mathAbs");
			this.b("d", "mathRound");
			this.b("d", "mathCeil");
			this.b("d", "mathFloor");
			this.b("d", "mathSin");
			this.b("d", "mathCos");
			this.b("d", "mathTan");
			this.b("d", "mathAsin");
			this.b("d", "mathAcos");
			this.b("d", "mathAtan");
			this.b("d", "mathExp");
			this.b("d", "mathLog");
			this.b("d", "mathLog10");
			this.b("d", "mathToRadian");
			this.b("d", "mathToDegree");
			// extra Math blocks (abs/round/floor/ceil/sqrt/pow/min/max/random/percent/…)
			this.c("Search blocks", "nbSearch");
			this.c("Unit converters", "nbConvert");
			com.nexusteam.internal.NewBlocks.addToPalette(this, com.nexusteam.internal.NewBlocks.CAT_MATH);
			this.addNewSwpMathBlocks();
			break;
			case 5:
			this.b("s", "fileutilread");
			this.b(" ", "fileutilwrite");
			this.b(" ", "fileutilcopy");
			this.b(" ", "fileutilmove");
			this.b(" ", "renameFile");
			this.b(" ", "fileutildelete");
			this.b("b", "fileutilisexist");
			this.b(" ", "fileutilmakedir");
			this.b(" ", "fileutillistdir");
			this.b("b", "fileutilisdir");
			this.b("b", "fileutilisfile");
			this.b("d", "fileutillength");
			this.b("b", "fileutilStartsWith");
			this.b("b", "fileutilEndsWith");
			this.b("s", "fileutilGetLastSegmentPath");
			this.b(" ", "getAssetFile");
			this.b("s", "copyAssetFile");
			this.b("s", "getExternalStorageDir");
			this.b("s", "getPackageDataDir");
			this.b("s", "getPublicDir");
			this.b(" ", "resizeBitmapFileRetainRatio");
			this.b(" ", "resizeBitmapFileToSquare");
			this.b(" ", "resizeBitmapFileToCircle");
			this.b(" ", "resizeBitmapFileWithRoundedBorder");
			this.b(" ", "cropBitmapFileFromCenter");
			this.b(" ", "rotateBitmapFile");
			this.b(" ", "scaleBitmapFile");
			this.b(" ", "skewBitmapFile");
			this.b(" ", "setBitmapFileColorFilter");
			this.b(" ", "setBitmapFileBrightness");
			this.b(" ", "setBitmapFileContrast");
			this.b("d", "getJpegRotate");
			this.b(" ", "imageCrop");
			this.c("Search blocks", "nbSearch");
			com.nexusteam.internal.NewBlocks.addToPalette(this, 5);
			break;
			case 6:
			// extra view blocks — per widget, only for the views this layout has
			com.nexusteam.internal.NewBlocks.addToPalette(this,
					com.nexusteam.internal.NewBlocks.CAT_VIEW, null, presentViewTypes());
			if (this.m.hasActivityOption(4)) {
				this.b("b", "isDrawerOpen");
				this.b(" ", "openDrawer");
				this.b(" ", "closeDrawer");
			}
			
			this.b("c", "viewOnClick");
			this.b("c", "viewOnLongClick");
			this.b("c", "viewOnTouch");
			this.b(" ", "setEnable");
			this.b("b", "getEnable");
			this.b(" ", "setVisible");
			this.b(" ", "setRotate");
			this.b("d", "getRotate");
			this.b(" ", "setAlpha");
			this.b("d", "getAlpha");
			this.b(" ", "setTranslationX");
			this.b("d", "getTranslationX");
			this.b(" ", "setTranslationY");
			this.b("d", "getTranslationY");
			this.b(" ", "setScaleX");
			this.b("d", "getScaleX");
			this.b(" ", "setScaleY");
			this.b("d", "getScaleY");
			this.b(" ", "setGravity");
			this.b(" ", "setElevation");
			this.b("d", "getLocationX");
			this.b("d", "getLocationY");
			this.b("d", "getWidth");
			this.b("d", "getHeight");
			this.b(" ", "addView");
			this.b(" ", "addViews");
			this.b(" ", "removeView");
			this.b(" ", "removeViews");
			this.b(" ", "requestFocus");
			this.b(" ", "performClick");
			this.b(" ", "setText");
			this.b("s", "getText");
			this.b(" ", "setTypeface");
			this.b(" ", "setHint");
			this.b(" ", "setChecked");
			this.b("b", "getChecked");
			if (hasAnyViewType("CheckBox", "MaterialCheckBox")) {
				this.b("c", "checkboxOnChecked");
				this.b("b", "checkboxIsChecked");
			}
			this.b(" ", "setBgColor");
			this.b(" ", "setBgResource");
			this.b(" ", "setBgDrawable");
			this.b(" ", "setGradientBackground");
			this.b(" ", "setCornerRadiusView");
			this.b(" ", "setStrokeView");
			this.b(" ", "setRadiusAndStrokeView");
			this.b(" ", "setTextColor");
			this.b(" ", "setTextSize");
			this.b(" ", "setHintTextColor");
			if (hasAnyViewType("EditText", "TextInputEditText", "AutoCompleteTextView", "MultiAutoCompleteTextView")) {
				this.b(" ", "EditTextSelectAll");
				this.b(" ", "EditTextSetSelection");
				this.b("d", "EdittextGetselectionStart");
				this.b("d", "EdittextGetselectionEnd");
				this.b(" ", "EditTextSetMaxLines");
				this.b(" ", "EditTextLines");
				this.b(" ", "EditTextSingleLine");
				this.b(" ", "EditTextShowError");
				this.b(" ", "EditTextdiableSuggestion");
				if (hasAnyViewType("AutoCompleteTextView")) {
					this.b(" ", "setThreshold");
					this.b(" ", "autoComSetData");
				}
				if (hasAnyViewType("MultiAutoCompleteTextView")) {
					this.b(" ", "setTokenizer");
					this.b(" ", "multiAutoComSetData");
				}
			}
			this.b(" ", "setImage");
			this.b(" ", "setColorFilter");
			this.b(" ", "setColorFilterView");
			this.b(" ", "setImageFilePath");
			this.b(" ", "setImageUrl");
			this.b(" ", "setImageCustomRes");
			if (hasAnyViewType("ImageView", "CircleImageView", "ImageButton", "ShapeableImageView")) {
				this.b(" ", "setImageIdentifier");
			}
			this.b(" ", "seekBarSetProgress");
			this.b("d", "seekBarGetProgress");
			this.b(" ", "seekBarSetMax");
			this.b("d", "seekBarGetMax");
			this.b(" ", "progressBarSetIndeterminate");
			if (!this.h.equals("onBindCustomView")) {
				// Specialized blocks ONLY when matching view type exists in current ViewBeans
				boolean hasList = hasAnyViewType("ListView", "GridView", "ExpandableListView");
				boolean hasSpinner = hasAnyViewType("Spinner", "MaterialSpinner");
				boolean hasRecycler = hasAnyViewType("RecyclerView");
				boolean hasWeb = hasAnyViewType("WebView", "WebView2");
				boolean hasCalendar = hasAnyViewType("CalendarView", "MaterialCalendarView");
				boolean hasViewPager = hasAnyViewType("ViewPager", "ViewPager2");
				boolean hasTabLayout = hasAnyViewType("TabLayout");
				boolean hasCard = hasAnyViewType("CardView", "MaterialCardView");
				boolean hasCompound = hasAnyViewType("Switch", "SwitchMaterial", "SwitchCompat",
						"CheckBox", "MaterialCheckBox", "RadioButton", "RadioGroup", "ToggleButton");
				boolean hasProgress = hasAnyViewType("ProgressBar", "SeekBar", "RatingBar", "Slider", "MaterialSlider");
				boolean hasTil = hasAnyViewType("TextInputLayout");
				boolean hasFab = hasAnyViewType("FloatingActionButton");
				boolean hasBottomNav = hasAnyViewType("BottomNavigationView");
				boolean hasSwipe = hasAnyViewType("SwipeRefreshLayout");
				boolean hasNested = hasAnyViewType("NestedScrollView", "CollapsingToolbarLayout");
				boolean hasYoutube = hasAnyViewType("YouTubePlayerView");
				boolean hasMaterialBtn = hasAnyViewType("MaterialButton", "SignInButton");
				boolean hasCircleImg = hasAnyViewType("CircleImageView", "ImageButton");
				boolean hasVideo = hasAnyViewType("VideoView");
				boolean hasLottie = hasAnyViewType("LottieAnimationView");
				boolean hasSearch = hasAnyViewType("SearchView");
				boolean hasChip = hasAnyViewType("Chip", "ChipGroup");

				// Basic list / spinner (core)
				if (hasList) {
					this.b(" ", "listSetData");
					this.b(" ", "listSetCustomViewData");
					this.b(" ", "listRefresh");
					this.b(" ", "listSmoothScrollTo");
				}
				if (hasSpinner) {
					this.b(" ", "spnSetData");
					this.b(" ", "spnRefresh");
					this.b(" ", "spnSetSelection");
					this.b("d", "spnGetSelection");
					this.b(" ", "spnSetCustomViewData");
				}

				// Only call heavy extras when at least one specialized view exists
				if (hasRecycler || hasViewPager || hasTabLayout || hasCard || hasCompound
						|| hasProgress || hasTil || hasFab || hasBottomNav || hasSwipe
						|| hasNested || hasYoutube || hasMaterialBtn || hasCircleImg
						|| hasVideo || hasLottie || hasSearch || hasChip || hasList || hasSpinner
						|| hasAnyViewType("BadgeView", "BubbleLayout", "PatternLockView", "CodeView", "TimePicker")) {
					this.addRecyclerAndExtraWidgetBlocks();
				}


				if (hasWeb) {
					this.b(" ", "webViewLoadUrl");
					this.b("s", "webViewGetUrl");
					this.b(" ", "webViewSetCacheMode");
					this.b("b", "webViewCanGoBack");
					this.b("b", "webViewCanGoForward");
					this.b(" ", "webViewGoBack");
					this.b(" ", "webViewGoForward");
					this.b(" ", "webViewClearCache");
					this.b(" ", "webViewClearHistory");
					this.b(" ", "webViewStopLoading");
					this.b(" ", "webViewZoomIn");
					this.b(" ", "webViewZoomOut");
				}
				if (hasCalendar) {
					this.b(" ", "calendarViewSetDate");
					this.b(" ", "calendarViewSetMinDate");
					this.b(" ", "calnedarViewSetMaxDate");
				}
				if (hasAnyViewType("MapView")) {
					this.b(" ", "mapViewSetMapType");
					this.b(" ", "mapViewMoveCamera");
					this.b(" ", "mapViewZoomTo");
					this.b(" ", "mapViewZoomIn");
					this.b(" ", "mapViewZoomOut");
					this.b(" ", "mapViewAddMarker");
					this.b(" ", "mapViewSetMarkerInfo");
					this.b(" ", "mapViewSetMarkerPosition");
					this.b(" ", "mapViewSetMarkerColor");
					this.b(" ", "mapViewSetMarkerIcon");
					this.b(" ", "mapViewSetMarkerVisible");
				}
			}
			
			if (ma.d(this.f).e().useYn.equals("Y") && hasAnyViewType("AdView")) {
				this.b(" ", "adViewLoadAd");
			}
			
			this.b("c", "showSnackbar");
			
			// Views as draggable references — the View palette used to show only widget methods.
			this.addViewReferenceBlocks();
			
			break;
			case 7:
			// ── 1. Add Component button ──
			this.c(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.logic_editor_panel_button_add_component), "componentAdd");

			// ── 2. Always-useful Activity helpers (clean order) ──
			this.b(" ", "doToast");
			this.b(" ", "customToast");
			this.b(" ", "customToastWithIcon");
			this.b(" ", "setTitle");
			this.b(" ", "copyToClipboard");
			this.b(" ", "hideKeyboard");
			this.b(" ", "showKeyboard");
			this.b("f", "finishAffinity");
			this.b(" ", "LightStatusBar");
			this.b(" ", "changeStatebarColour");
			this.b("b", "isConnected");
			this.b(" ", "sendBroadcast");

			// ── 3. Intent ──
			if (ma.a(this.f).g(getJavaName(), 1)) {
				this.b(" ", "intentSetAction");
				this.b(" ", "intentSetData");
				if (ff.a(this.f) || ff.b(this.f)) {
					this.b(" ", "intentSetScreen");
					this.b(" ", "intentPutExtra");
				}
				this.b(" ", "intentSetFlags");
				this.b(" ", "startActivity");
				this.b(" ", "startActivityWithChooser");
				this.b(" ", "launchApp");
				this.b(" ", "startService");
				this.b(" ", "stopService");
			}
			if (ff.a(this.f) || ff.b(this.f)) {
				this.b("s", "intentGetString");
				this.b("f", "finishActivity");
			}

			// ── 4. SharedPreferences / File ──
			if (ma.a(this.f).g(getJavaName(), 2)) {
				this.b("s", "fileGetData");
				this.b(" ", "fileSetData");
				this.b(" ", "fileRemoveData");
			}

			// ── 5. Calendar ──
			if (ma.a(this.f).g(getJavaName(), 3)) {
				this.b(" ", "calendarGetNow");
				this.b(" ", "calendarAdd");
				this.b(" ", "calendarSet");
				this.b("s", "calendarFormat");
				this.b("d", "calendarDiff");
				this.b("d", "calendarGetTime");
				this.b(" ", "calendarSetTime");
			}

			// ── 6. Vibrator ──
			if (ma.a(this.f).g(getJavaName(), 4)) {
				this.b(" ", "vibratorAction");
			}

			// ── 7. Timer ──
			if (ma.a(this.f).g(getJavaName(), 5)) {
				this.b("c", "timerAfter");
				this.b("c", "timerEvery");
				this.b(" ", "timerCancel");
			}

			// ── 8. Dialog ──
			if (ma.a(this.f).g(getJavaName(), 7)) {
				this.b(" ", "dialogSetTitle");
				this.b(" ", "dialogSetMessage");
				this.b("c", "dialogOkButton");
				this.b("c", "dialogCancelButton");
				this.b("c", "dialogNeutralButton");
				this.b(" ", "dialogShow");
				this.b(" ", "Dialog SetIcon");
				this.b(" ", "dialogDismiss");
			}
			// ProgressDialog = type 23 (pehle 25 tha, isliye TimePickerDialog add karne par
			// progress dialog ke blocks dikh rahe the)
			if (ma.a(this.f).g(getJavaName(), 23)) {
				this.b(" ", "progressdialogCreate");
				this.b(" ", "progressdialogSetTitle");
				this.b(" ", "progressdialogSetMessage");
				this.b(" ", "progressdialogSetMax");
				this.b(" ", "progressdialogSetProgress");
				this.b(" ", "progressdialogSetCancelable");
				this.b(" ", "progressdialogSetCanceled");
				this.b(" ", "progressdialogSetCanceledOutside");
				this.b(" ", "progressdialogSetStyle");
				this.b(" ", "progressdialogShow");
				this.b(" ", "progressdialogDismiss");
			}
			// AsyncTask = type 36 (28 phone-auth hai)
			if (ma.a(this.f).g(getJavaName(), 36)) {
				this.b(" ", "AsyncTaskExecute");
				this.b(" ", "AsyncTaskPublishProgress");
			}
			// DatePickerDialog = type 24
			if (ma.a(this.f).g(getJavaName(), 24)) {
				this.b(" ", "datePickerDialogShow");
			}
			// TimePickerDialog = type 25
			if (ma.a(this.f).g(getJavaName(), 25)) {
				this.b(" ", "timePickerDialogShow");
			}
			
			if (ma.a(this.f).g(getJavaName(), 8)) {
				this.b(" ", "mediaplayerCreate");
				this.b(" ", "mediaplayerStart");
				this.b(" ", "mediaplayerPause");
				this.b(" ", "mediaplayerSeek");
				this.b("d", "mediaplayerGetCurrent");
				this.b("d", "mediaplayerGetDuration");
				this.b("b", "mediaplayerIsPlaying");
				this.b(" ", "mediaplayerSetLooping");
				this.b("b", "mediaplayerIsLooping");
				this.b(" ", "mediaplayerReset");
				this.b(" ", "mediaplayerRelease");
			}
			
			if (ma.a(this.f).g(getJavaName(), 9)) {
				this.b(" ", "soundpoolCreate");
				this.b("d", "soundpoolLoad");
				this.b("d", "soundpoolStreamPlay");
				this.b(" ", "soundpoolStreamStop");
			}
			
			if (ma.a(this.f).g(getJavaName(), 10)) {
				this.b(" ", "objectanimatorSetTarget");
				this.b(" ", "objectanimatorSetProperty");
				this.b(" ", "objectanimatorSetValue");
				this.b(" ", "objectanimatorSetFromTo");
				this.b(" ", "objectanimatorSetDuration");
				this.b(" ", "objectanimatorSetRepeatMode");
				this.b(" ", "objectanimatorSetRepeatCount");
				this.b(" ", "objectanimatorSetInterpolator");
				this.b(" ", "objectanimatorStart");
				this.b(" ", "objectanimatorCancel");
				this.b("b", "objectanimatorIsRunning");
			}
			
			if (ma.a(this.f).g(getJavaName(), 6)) {
				this.b(" ", "firebaseAdd");
				this.b(" ", "firebasePush");
				this.b("s", "firebaseGetPushKey");
				this.b(" ", "firebaseDelete");
				this.b("c", "firebaseGetChildren");
				this.b(" ", "firebaseStartListen");
				this.b(" ", "firebaseStopListen");
			}
			
			if (ma.a(this.f).g(getJavaName(), 12)) {
				this.b(" ", "firebaseauthCreateUser");
				this.b(" ", "firebaseauthSignInUser");
				this.b(" ", "firebaseauthSignInAnonymously");
				this.b("b", "firebaseauthIsLoggedIn");
				this.b("s", "firebaseauthGetCurrentUser");
				this.b("s", "firebaseauthGetUid");
				this.b(" ", "firebaseauthResetPassword");
				this.b(" ", "firebaseauthSignOutUser");
			}
			
			if (ma.a(this.f).g(getJavaName(), 11)) {
				this.b(" ", "gyroscopeStartListen");
				this.b(" ", "gyroscopeStopListen");
			}
			
			if (ma.a(this.f).g(getJavaName(), 13)) {
				this.b(" ", "interstitialadCreate");
				this.b(" ", "interstitialadLoadAd");
				this.b(" ", "interstitialadShow");
				this.b(" ", "interstitialAdLoad");
				this.b(" ", "interstitialAdShow");
				this.b("b", "interstitialAdIsLoaded");
			}
			
			if (ma.a(this.f).g(getJavaName(), 14)) {
				this.b(" ", "firebasestorageUploadFile");
				this.b(" ", "firebasestorageDownloadFile");
				this.b(" ", "firebasestorageDelete");
			}
			
			if (ma.a(this.f).g(getJavaName(), 15)) {
				this.b(" ", "camerastarttakepicture");
			}
			
			if (ma.a(this.f).g(getJavaName(), 16)) {
				this.b(" ", "filepickerstartpickfiles");
			}
			
			if (ma.a(this.f).g(getJavaName(), 17)) {
				this.b(" ", "requestnetworkSetParams");
				this.b(" ", "requestnetworkSetHeaders");
				this.b(" ", "requestnetworkStartRequestNetwork");
			}
			
			if (ma.a(this.f).g(getJavaName(), 18)) {
				this.b(" ", "textToSpeechSetPitch");
				this.b(" ", "textToSpeechSetSpeechRate");
				this.b(" ", "textToSpeechSpeak");
				this.b("b", "textToSpeechIsSpeaking");
				this.b(" ", "textToSpeechStop");
				this.b(" ", "textToSpeechShutdown");
			}
			
			if (ma.a(this.f).g(getJavaName(), 19)) {
				this.b(" ", "speechToTextStartListening");
				this.b(" ", "speechToTextStopListening");
				this.b(" ", "speechToTextShutdown");
			}
			
			if (ma.a(this.f).g(getJavaName(), 20)) {
				this.b(" ", "bluetoothConnectReadyConnection");
				this.b(" ", "bluetoothConnectReadyConnectionToUuid");
				this.b(" ", "bluetoothConnectStartConnection");
				this.b(" ", "bluetoothConnectStartConnectionToUuid");
				this.b(" ", "bluetoothConnectStopConnection");
				this.b(" ", "bluetoothConnectSendData");
				this.b("b", "bluetoothConnectIsBluetoothEnabled");
				this.b("b", "bluetoothConnectIsBluetoothActivated");
				this.b(" ", "bluetoothConnectActivateBluetooth");
				this.b(" ", "bluetoothConnectGetPairedDevices");
				this.b("s", "bluetoothConnectGetRandomUuid");
			}
			
			if (ma.a(this.f).g(getJavaName(), 21)) {
				this.b(" ", "locationManagerRequestLocationUpdates");
				this.b(" ", "locationManagerRemoveUpdates");
			}
			// component blocks — only for components this screen actually has
			com.nexusteam.internal.NewBlocks.addToPalette(this,
					com.nexusteam.internal.NewBlocks.CAT_COMPONENT, presentComponentTypes());
			break;
			case 8:
			this.c(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.logic_editor_panel_button_create_moreblock), "blockAdd");
			this.c("Import from collection", "blockImport");
			this.c("Explore Shared Collection", "sharedMoreBlock");
			this.addNewSkMoreBlocks();
			this.r();
		}
		
	}

	public  void a(int var1, String var2) {
		ma.a(this.f).a(this.getJavaName(), var1, var2);
		BlockStorage.addVariable(this.getJavaName(), new VariableData(var1, var2, ""));
		this.a(0, -1147626);
	}

	/**
	 * "Custom variable" dialog: naam + type + value. Variable wahi raste se banta hai jo
	 * Add variable use karta hai ({@link #a(int, String)}), aur uska value project ke
	 * SharedPreferences me naam ke saath save ho jata hai.
	 */
	public void nbCustomVariableDialog() {
		final android.app.Activity act = owner();
		if (act == null) return;
		final int pad = (int) (16 * act.getResources().getDisplayMetrics().density);

		final android.widget.LinearLayout box = new android.widget.LinearLayout(act);
		box.setOrientation(android.widget.LinearLayout.VERTICAL);
		box.setPadding(pad, pad, pad, pad);

		final android.widget.EditText nameIn = new android.widget.EditText(act);
		nameIn.setHint(StringResourceManager.a().a(act,
				com.nexusteam.blacklogics.R.string.logic_editor_hint_custom_variable_name));
		nameIn.setPrivateImeOptions("defaultInputmode=english;");

		final int[] typeIds = {1, 4, 5, 6, 7, 2, 0, 8, 9};
		final CharSequence[] typeNames = {
				StringResourceManager.a().a(act, com.nexusteam.blacklogics.R.string.logic_variable_type_number),
				StringResourceManager.a().a(act, com.nexusteam.blacklogics.R.string.logic_variable_type_int),
				StringResourceManager.a().a(act, com.nexusteam.blacklogics.R.string.logic_variable_type_float),
				StringResourceManager.a().a(act, com.nexusteam.blacklogics.R.string.logic_variable_type_long),
				StringResourceManager.a().a(act, com.nexusteam.blacklogics.R.string.logic_variable_type_char),
				StringResourceManager.a().a(act, com.nexusteam.blacklogics.R.string.logic_variable_type_string),
				StringResourceManager.a().a(act, com.nexusteam.blacklogics.R.string.logic_variable_type_boolean),
				StringResourceManager.a().a(act, com.nexusteam.blacklogics.R.string.logic_variable_type_byte),
				StringResourceManager.a().a(act, com.nexusteam.blacklogics.R.string.logic_variable_type_short)};
		final int[] picked = {0};

		final android.widget.TextView typeView = new android.widget.TextView(act);
		typeView.setPadding(0, pad / 2, 0, pad / 2);
		typeView.setText(StringResourceManager.a().a(act,
				com.nexusteam.blacklogics.R.string.logic_editor_hint_custom_variable_type) + ": " + typeNames[0]);
		typeView.setOnClickListener(new View.OnClickListener() {
			@Override public void onClick(View v) {
				new com.google.android.material.dialog.MaterialAlertDialogBuilder(act)
						.setTitle(StringResourceManager.a().a(act,
								com.nexusteam.blacklogics.R.string.logic_editor_hint_custom_variable_type))
						.setSingleChoiceItems(typeNames, picked[0],
								new android.content.DialogInterface.OnClickListener() {
							@Override public void onClick(android.content.DialogInterface d, int which) {
								picked[0] = which;
								typeView.setText(StringResourceManager.a().a(act,
										com.nexusteam.blacklogics.R.string.logic_editor_hint_custom_variable_type)
										+ ": " + typeNames[which]);
								d.dismiss();
							}
						}).show();
			}
		});

		final android.widget.EditText valueIn = new android.widget.EditText(act);
		valueIn.setHint(StringResourceManager.a().a(act,
				com.nexusteam.blacklogics.R.string.logic_editor_hint_custom_variable_value));

		box.addView(nameIn);
		box.addView(typeView);
		box.addView(valueIn);

		new com.google.android.material.dialog.MaterialAlertDialogBuilder(act)
				.setTitle(StringResourceManager.a().a(act,
						com.nexusteam.blacklogics.R.string.logic_editor_title_custom_variable))
				.setView(box)
				.setNegativeButton(StringResourceManager.a().a(act,
						com.nexusteam.blacklogics.R.string.common_word_cancel), null)
				.setPositiveButton(StringResourceManager.a().a(act,
						com.nexusteam.blacklogics.R.string.common_word_add),
				new android.content.DialogInterface.OnClickListener() {
					@Override public void onClick(android.content.DialogInterface d, int which) {
						String nm = nameIn.getText() == null ? "" : nameIn.getText().toString().trim();
						if (nm.length() == 0 || !nm.matches("[A-Za-z_][A-Za-z0-9_]*")) return;
						String val = valueIn.getText() == null ? "" : valueIn.getText().toString().trim();
						int type = typeIds[picked[0]];
						nbCustomVariableDialogAdd(type, nm, val);
					}
				}).show();
	}

	/** Custom variable ko declare karta hai aur uska value save karta hai. */
	public void nbCustomVariableDialogAdd(int type, String name, String value) {
		try {
			a(type, name);
		} catch (Throwable ignore) {
		}
		try {
			getApplicationContext().getSharedPreferences("bl_custom_variables", 0).edit()
					.putString(f + "|" + getJavaName() + "|" + name, type + "|" + value).apply();
		} catch (Throwable ignore) {
		}
	}

	public  void a(fm var1) {
		this.e.c(var1);
	}

	public  void a(fm var1, float var2, float var3) {
		Iterator var4 = var1.c.iterator();
		
		while(var4.hasNext()) {
			View var5 = (View)var4.next();
			if (var5 instanceof fn && var5.getX() < var2 && var5.getX() + (float)var5.getWidth() > var2 && var5.getY() < var3 && var5.getY() + (float)var5.getHeight() > var3) {
				this.a((fn)var5);
				break;
			}
		}
		
	}

	public  void a(fn var1) {
		boolean var4 = var1.w.equals("d");
		byte var3 = 1;
		byte var2 = 1;
		if (var4) {
			this.a(var1, true);
		} else {
			String var5;
			if (var1.w.equals("s")) {
				label84: {
					var5 = var1.getMenuName();
					int var6 = var5.hashCode();
					if (var6 != -1700991898) {
						if (var6 == 116079 && var5.equals("url")) {
							break label84;
						}
					} else if (var5.equals("intentData")) {
						var2 = 0;
						break label84;
					}
					
					var2 = -1;
				}
				
				switch(var2) {
					case 0:
					this.b(var1);
					break;
					case 1:
					this.c(var1);
					break;
					default:
					this.a(var1, false);
				}
			} else if (var1.w.equals("m")) {
				label112: {
					var5 = var1.getMenuName();
					switch(var5.hashCode()) {
						case -2004438503:
						if (var5.equals("spinner")) {
							var2 = 11;
							break label112;
						}
						break;
						case -1587760963:
						if (var5.equals("compoundButton")) {
							var2 = 18;
							break label112;
						}
						break;
						case -1421968056:
						if (var5.equals("adview")) {
							var2 = 19;
							break label112;
						}
						break;
						case -1002626734:
						if (var5.equals("textview")) {
							var2 = 7;
							break label112;
						}
						break;
						case -889473228:
						if (var5.equals("switch")) {
							var2 = 15;
							break label112;
						}
						break;
						case -877150592:
						if (var5.equals("imageview")) {
							var2 = 9;
							break label112;
						}
						break;
						case -675792745:
						if (var5.equals("typeface")) {
							var2 = 4;
							break label112;
						}
						break;
						case -351639837:
						if (var5.equals("calendarview")) {
							var2 = 17;
							break label112;
						}
						break;
						case -341064690:
						if (var5.equals("resource")) {
							var2 = 0;
							break label112;
						}
						break;
						case 3148879:
						if (var5.equals("font")) {
							var2 = 3;
							break label112;
						}
						break;
						case 3619493:
						if (var5.equals("view")) {
							var2 = 6;
							break label112;
						}
						break;
						case 94842723:
						if (var5.equals("color")) {
							var2 = 5;
							break label112;
						}
						break;
						case 109627663:
						if (var5.equals("sound")) {
							var2 = 2;
							break label112;
						}
						break;
						case 181954611:
						if (var5.equals("listSpn")) {
							var2 = 12;
							break label112;
						}
						break;
						case 837734913:
						if (var5.equals("mapview")) {
							var2 = 21;
							break label112;
						}
						break;
						case 1131540166:
						if (var5.equals("progressbar")) {
							var2 = 20;
							break label112;
						}
						break;
						case 1224424441:
						if (var5.equals("webview")) {
							var2 = 13;
							break label112;
						}
						break;
						case 1234536982:
						if (var5.equals("resource_bg")) {
							var2 = var3;
							break label112;
						}
						break;
						case 1346661443:
						if (var5.equals("listview")) {
							var2 = 10;
							break label112;
						}
						break;
						case 1536891843:
						if (var5.equals("checkbox")) {
							var2 = 14;
							break label112;
						}
						break;
						case 1602985527:
						if (var5.equals("edittext")) {
							var2 = 8;
							break label112;
						}
						break;
						case 1971813019:
						if (var5.equals("seekbar")) {
							var2 = 16;
							break label112;
						}
					}
					
					var2 = -1;
				}
				
				switch(var2) {
					case 0:
					if (String.valueOf(var1.getArgValue()).startsWith("0x")) {
						this.f(var1);
					} else {
						this.a(var1, "property_image");
					}
					break;
					case 1:
					this.a(var1, "property_background_resource");
					break;
					case 2:
					this.g(var1);
					break;
					case 3:
					this.h(var1);
					break;
					case 4:
					this.i(var1);
					break;
					case 5:
					this.f(var1);
					break;
					case 6:
					case 7:
					case 8:
					case 9:
					case 10:
					case 11:
					case 12:
					case 13:
					case 14:
					case 15:
					case 16:
					case 17:
					case 18:
					case 19:
					case 20:
					case 21:
					this.e(var1);
					break;
					default:
					if (isImagePickerMenu(var1.getMenuName())) {
						this.a(var1, "property_image");
					} else if (isComponentMenuExtra(var1.getMenuName())
							|| isCustomComponentMenu(var1.getMenuName())
							|| componentTypeForMenu(var1.getMenuName() != null
								? var1.getMenuName().toLowerCase().replace(" ", "") : "") > 0) {
						// %m.ExFilePicker / Intent / custom component.json → component selector
						this.d(var1);
					} else if (isExtraViewMenu(var1.getMenuName())) {
						this.e(var1);
					} else {
						this.d(var1);
					}
				}
			}
		}
		
	}

	public  void a(fn var1, Object var2) {
		BlockBean var3 = var1.ac.getBean().clone();
		var1.setArgValue(var2);
		var1.ac.g();
		var1.ac.c().b();
		var1.ac.s.c();
		BlockBean var4 = var1.ac.getBean().clone();
		lu.a(this.f).a(this.h(), var3, var4);
		this.a();
	}
public void a(final fn fnVar, final boolean z2) {
    final CustomAlertDialog kdVar = new CustomAlertDialog(owner());
    if (z2) {
        kdVar.a(StringResourceManager.a().a(getApplicationContext(),
            (int) com.nexusteam.blacklogics.R.string.logic_editor_title_enter_number_value));
    } else {
        kdVar.a(StringResourceManager.a().a(getApplicationContext(),
            (int) com.nexusteam.blacklogics.R.string.logic_editor_title_enter_string_value));
    }
    kdVar.a((int) com.nexusteam.blacklogics.R.drawable.rename_96_blue);

    View a2 = ViewHelper.a((Context) owner(),
        (int) com.nexusteam.blacklogics.R.layout.property_popup_input_text);
    final EditText editText = (EditText) a2.findViewById(com.nexusteam.blacklogics.R.id.ed_input);

    if (z2) {
        editText.setInputType(12290);
        editText.setImeOptions(6);
        editText.setMaxLines(1);
    } else {
        editText.setInputType(655361);
        editText.setImeOptions(1);
    }
    editText.setText(fnVar.getArgValue().toString());

    kdVar.a(a2);

    // ── Code Editor neutral button (bottom-left) ──
    // Dialog will dismiss on neutral click (Material default).
    // We store fn + flags so onActivityResult can commit value AND re-open this dialog.
    kdVar.c("</>", new View.OnClickListener() {
        public void onClick(View v) {
            try {
                String current = editText.getText() != null
                    ? editText.getText().toString() : "";
                java.io.File tmp = new java.io.File(owner().getCacheDir(),
                    "block_arg_edit.txt");
                com.nexusteam.blacklogics.utils.FileUtil.writeFile(
                    tmp.getAbsolutePath(), current);

                LogicEditorActivity.pendingArgEditText =
                    new java.lang.ref.WeakReference<>(editText);
                LogicEditorActivity.pendingArgFn = fnVar;
                LogicEditorActivity.pendingArgIsNumber = z2;
                LogicEditorActivity.pendingReopenArgDialog = true;

                Intent intent = new Intent(owner(),
                    com.nexusteam.sdk.code.SrcCodeEditor.class);
                intent.putExtra("title", "Block Value");
                intent.putExtra("content", tmp.getAbsolutePath());
                owner().startActivityForResult(intent, 9911);
            } catch (Throwable t) {
                android.util.Log.e("LogicEditor", "open code editor", t);
            }
        }
    });

    final EditText editText2 = editText;
    final boolean z3 = z2;
    final fn fnVar2 = fnVar;
    final CustomAlertDialog kdVar2 = kdVar;

    kdVar.a(StringResourceManager.a().a(getApplicationContext(),
        (int) com.nexusteam.blacklogics.R.string.common_word_save),
        new View.OnClickListener() {
            public void onClick(View view) {
                String obj = editText2.getText().toString();
                if (z3) {
                    try {
                        double parseDouble = Double.parseDouble(obj);
                        if (Double.isNaN(parseDouble) || Double.isInfinite(parseDouble)) {
                            obj = "";
                        }
                    } catch (NumberFormatException e2) {
                        e2.printStackTrace();
                        obj = "";
                    }
                } else if (obj.length() > 0 && obj.charAt(0) == '@') {
                    obj = " " + obj;
                }
                owner().a(fnVar2, (Object) obj);
                ki.a(owner().getApplicationContext(), editText2);
                kdVar2.dismiss();
            }
        });

    kdVar.b(StringResourceManager.a().a(getApplicationContext(),
        (int) com.nexusteam.blacklogics.R.string.common_word_cancel),
        new View.OnClickListener() {
            public void onClick(View view) {
                ki.a(owner().getApplicationContext(), editText);
                kdVar.dismiss();
            }
        });

    kdVar.show();
}

	public  void a(String var1) {
		/*Intent var2 = new Intent(this.getApplicationContext(), ShowBlockCollectionActivity.class);
var2.putExtra("block_name", var1);
this.startActivity(var2);*/		
	}

	public  void a(String var1, String var2) {
		ma.a(this.f).c(this.getJavaName(), var1, var2);
		ArrayList<Pair<String, String>> list =
		BlockStorage.loadFunctions(this.getJavaName());
		
		list.add(new Pair<>(var1, var2));
		
		BlockStorage.saveFunctions(this.getJavaName(), list);
		this.a(8, -7711273);
	}

	public  void a(boolean var1) {
		if (!this.S) {
			this.b(this.getResources().getConfiguration().orientation);
		}
		
		if (this.T != var1) {
			this.T = var1;
			this.g();
			if (var1) {
				this.h(false);
				this.Q.start();
			} else {
				this.R.start();
			}
			
			this.c(this.getResources().getConfiguration().orientation);
		}
	}

	public  void b() {
		if (this.p != null) {
			this.c.setDragEnabled(false);
			this.d.setScrollEnabled(false);
			this.o.setDragEnabled(false);
			if (this.ad) {
				this.h(false);
			}
			
			if (this.F) {
				this.E.vibrate(100L);
			}
			
			this.x = true;
			if (((fm)this.p).getBlockType() == 0) {
				this.b((fm)this.p);
				this.c(true);
				this.b(true);
				this.s.a((fm)this.p);
				this.e.a((fm)this.p, 8);
				this.e.b((fm)this.p);
				this.e.a((fm)this.p);
			} else if (((fm)this.p).getBlockType() == 2) {
				this.c(false);
				this.b(true);
				this.s.a((fm)this.p);
				this.e.a((fm)this.p, ((fp)this.p).getData());
			} else {
				this.s.a((fm)this.p);
				this.e.a((fm)this.p);
			}
			
			float var2 = this.t - this.v;
			float var1 = this.u - this.w;
			this.s.a(this.p, var2, var1, var2, var1, (float)this.I, (float)this.P);
			this.s.a(this.y);
			if (this.d.a((float)this.y[0], (float)this.y[1])) {
				this.s.setAllow(true);
				this.e.a((fm)this.p, this.y[0], this.y[1]);
			} else {
				this.s.setAllow(false);
				this.e.a();
			}
			
		}
	}

	public  void b(int var1, String var2) {
		ma.a(this.f).b(this.getJavaName(), var1, var2);
		this.a(1, -3384542);
	}

	public  void b(fn var1) {
		CustomAlertDialog var3 = new CustomAlertDialog(owner());
		var3.a(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.logic_editor_title_enter_data_value));
		var3.a(com.nexusteam.blacklogics.R.drawable.rename_96_blue);
		View var4 = ViewHelper.a(owner(), com.nexusteam.blacklogics.R.layout.property_popup_input_intent_data);
		((TextView)var4.findViewById(com.nexusteam.blacklogics.R.id.tv_desc_intent_usage)).setText(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.property_description_component_intent_usage));
		EditText var2 = (EditText)var4.findViewById(com.nexusteam.blacklogics.R.id.ed_input);
		((TextInputLayout)var4.findViewById(com.nexusteam.blacklogics.R.id.ti_input)).setHint(StringResourceManager.a().a(owner(), com.nexusteam.blacklogics.R.string.property_hint_enter_value));
		var2.setInputType(524289);
		var2.setText(var1.getArgValue().toString());
		var3.a(var4);
		var3.a(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.common_word_save), new LogicEditorActivity$9(owner(), var1, var2, var3));
		var3.b(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.common_word_cancel), new LogicEditorActivity$10(owner(), var2, var3));
		var3.show();
	}

	public  void b(String var1) {
		ma.a(this.f).f(this.getJavaName(), var1);
		this.a(0, -1147626);
	}

	public  void c() {
	}

	public  void c(fn var1) {
		CustomAlertDialog var3 = new CustomAlertDialog(owner());
		var3.a(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.logic_editor_title_enter_string_value));
		var3.a(com.nexusteam.blacklogics.R.drawable.rename_96_blue);
		View var2 = ViewHelper.a(owner(), com.nexusteam.blacklogics.R.layout.property_popup_input_text);
		((TextInputLayout)var2.findViewById(com.nexusteam.blacklogics.R.id.ti_input)).setHint(StringResourceManager.a().a(owner(), com.nexusteam.blacklogics.R.string.property_hint_enter_value));
		EditText var4 = (EditText)var2.findViewById(com.nexusteam.blacklogics.R.id.ed_input);
		var4.setSingleLine(true);
		var4.setInputType(524497);
		var4.setImeOptions(6);
		var4.setText(var1.getArgValue().toString());
		var3.a(var2);
		var3.a(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.common_word_save), new LogicEditorActivity$11(owner(), var1, var4, var3));
		var3.b(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.common_word_cancel), new LogicEditorActivity$13(owner(), var4, var3));
		var3.show();
	}

	public  void c(String var1) {
		ma.a(this.f).g(this.getJavaName(), var1);
		this.a(1, -3384542);
	}

	/** Component ids of one built-in type (ma cache first, then the screen's ComponentBean list). */
	private ArrayList<String> componentIdsOfType(int type) {
		ArrayList<String> out = new ArrayList<String>();
		try {
			ArrayList<String> m = ma.a(this.f).e(getJavaName(), type);
			if (m != null) {
				for (int i = 0; i < m.size(); i++) {
					String v = m.get(i);
					if (v != null && v.length() > 0 && !out.contains(v)) out.add(v);
				}
			}
		} catch (Throwable ignore) {}
		if (out.isEmpty()) {
			try {
				ArrayList<ComponentBean> all = ma.a(this.f).k(getJavaName());
				if (all != null) {
					for (int i = 0; i < all.size(); i++) {
						ComponentBean cb = all.get(i);
						if (cb == null || cb.type != type) continue;
						String id = cb.componentId != null ? cb.componentId : cb.name;
						if (id != null && id.length() > 0 && !out.contains(id)) out.add(id);
					}
				}
			} catch (Throwable ignore) {}
		}
		return out;
	}

	/** Instances of a custom (component.json) component: by type number OR by type name. */
	private ArrayList<String> componentIdsOfCustom(String typeName) {
		ArrayList<String> out = new ArrayList<String>();
		String want = typeName == null ? "" : typeName.replace(" ", "").toLowerCase();
		int type = -1;
		try { type = customComponentTypeForMenu(typeName); } catch (Throwable ignore) {}
		if (type > 0) out.addAll(componentIdsOfType(type));
		try {
			ArrayList<ComponentBean> all = ma.a(this.f).k(getJavaName());
			if (all != null) {
				for (int i = 0; i < all.size(); i++) {
					ComponentBean cb = all.get(i);
					if (cb == null) continue;
					boolean match = (type > 0 && cb.type == type);
					if (!match && want.length() > 0) {
						String tn = cb.typeName == null ? "" : cb.typeName.replace(" ", "").toLowerCase();
						String ct = "";
						try {
							String x = ComponentBean.getComponentTypeName(cb.type);
							if (x != null) ct = x.replace(" ", "").toLowerCase();
						} catch (Throwable ignore) {}
						match = want.equals(tn) || want.equals(ct);
					}
					if (!match) continue;
					String id = cb.componentId != null ? cb.componentId : cb.name;
					if (id != null && id.length() > 0 && !out.contains(id)) out.add(id);
				}
			}
		} catch (Throwable ignore) {}
		return out;
	}

	public  void d(fn var1) {
    
    final CustomAlertDialog var7 = new CustomAlertDialog(owner());
    View var9 = ViewHelper.a(owner(), com.nexusteam.blacklogics.R.layout.property_popup_selector_single);
    final ViewGroup var8 = (ViewGroup) var9.findViewById(com.nexusteam.blacklogics.R.id.rg_content);
    ArrayList<String> var6 = new ArrayList<String>();
    
    String menuName = var1.getMenuName() != null ? var1.getMenuName() : "";
    String menuLower = menuName.toLowerCase().replace(" ", "").trim();
    String menuRaw = menuName.trim();
    
    boolean var4 = menuName.equals("varInt") || menuLower.equals("double");
    
    // ================================================================
    // STEP 0: FragmentAdapter — built-in, type 27 (FIXED: was querying type 22)
    // ================================================================
    if (menuLower.equals("fragmentadapter") || menuLower.equals("fa")
        || menuLower.equals("fragmentadapterx")) {
        
        var7.a("Select FragmentAdapter");
        
        ArrayList<String> faList = new ArrayList<String>();
        
        // Source 1: ma cache with CORRECT type 27
        try {
            ArrayList<String> m27 = ma.a(this.f).e(getJavaName(), ComponentBean.COMPONENT_TYPE_FRAGMENT_ADAPTER);
            if (m27 != null) {
                for (int i = 0; i < m27.size(); i++) {
                    String v = m27.get(i);
                    if (v != null && v.length() > 0 && !faList.contains(v)) {
                        faList.add(v);
                    }
                }
            }
        } catch (Throwable ignore) {}
        
        // Source 2: direct ComponentBean list (most reliable after BlockStorage removal)
        try {
            String jn = getJavaName();
            ArrayList<ComponentBean> comps = ma.a(this.f).k(jn);
            if (comps == null || comps.isEmpty()) {
                // try bare activity name without .java
                if (jn != null && jn.endsWith(".java")) {
                    comps = ma.a(this.f).k(jn.substring(0, jn.length() - 5));
                }
            }
            if (comps != null) {
                for (int i = 0; i < comps.size(); i++) {
                    ComponentBean cb = comps.get(i);
                    if (cb != null
                        && cb.type == ComponentBean.COMPONENT_TYPE_FRAGMENT_ADAPTER
                        && cb.componentId != null
                        && cb.componentId.length() > 0
                        && !faList.contains(cb.componentId)) {
                        faList.add(cb.componentId);
                    }
                }
            }
        } catch (Throwable ignore) {}
        
        // Source 3: also try type-name lookup via ComponentManager (custom FA clones)
        try {
            ComponentManager cmm = ComponentManager.getInstance();
            cmm.refreshCustomComponents();
            List<ComponentBean> ccmList = cmm.getCustomComponents();
            if (ccmList != null) {
                for (int k = 0; k < ccmList.size(); k++) {
                    ComponentBean cb = ccmList.get(k);
                    if (cb == null) continue;
                    boolean isFA = (cb.type == ComponentBean.COMPONENT_TYPE_FRAGMENT_ADAPTER)
                        || (cb.typeName != null && cb.typeName.toLowerCase().replace(" ", "").contains("fragmentadapter"));
                    if (!isFA) continue;
                    if (cb.componentId != null && cb.componentId.length() > 0 && !faList.contains(cb.componentId)) {
                        faList.add(cb.componentId);
                    }
                }
            }
        } catch (Throwable ignore) {}
        
        // Build radio buttons
        for (int i = 0; i < faList.size(); i++) {
            String idv = faList.get(i);
            RadioButton rb = this.e(idv);
            var8.addView(rb);
        }
        
        // Pre-select saved value
        for (int i = 0; i < var8.getChildCount(); i++) {
            RadioButton rb = (RadioButton) var8.getChildAt(i);
            if (var1.getArgValue() != null
                && var1.getArgValue().toString().equals(rb.getText().toString())) {
                rb.setChecked(true);
                break;
            }
        }
        
        var7.a(var9);
        var7.a(
            StringResourceManager.a().a(this.getApplicationContext(),
                com.nexusteam.blacklogics.R.string.common_word_select),
            new LogicEditorActivity$16(owner(), var8, var1, var7)
        );
        var7.b(
            StringResourceManager.a().a(this.getApplicationContext(),
                com.nexusteam.blacklogics.R.string.common_word_cancel),
            new LogicEditorActivity$17(owner(), var7)
        );
        var7.show();
        return;
    }
    
    // ================================================================
    // STEP 1: Custom component check (BlockStorage scan)
    // ================================================================
    ComponentManager cm = ComponentManager.getInstance();
    cm.refreshCustomComponents();
    List<ComponentBean> customComponents = cm.getCustomComponents();
    
    boolean isCustomComponent = false;
    String customComponentType = "";
    
    ArrayList<ComponentData> storedComps = null /* BlockStorage removed */;
    if (storedComps == null) storedComps = new ArrayList<ComponentData>();
    
    // Skip FragmentAdapter/Handler/etc in custom check — handled separately
    boolean isBuiltinExtra = menuLower.equals("handler")
        || menuLower.equals("clipboard")
        || menuLower.equals("progressdialog")
        || menuLower.equals("datepickerdialog")
        || menuLower.equals("timepickerdialog")
        || menuLower.equals("asynctask")
        || menuLower.equals("notification");
    
    if (!isBuiltinExtra) {
        for (int j = 0; j < storedComps.size(); j++) {
            ComponentData data = storedComps.get(j);
            if (data == null || data.extraData == null) continue;
            String ed = data.extraData.toLowerCase().replace(" ", "").trim();
            String ml = menuLower;
            if (ed.equals(ml) && !ml.equals("fragmentadapter")) {
                isCustomComponent = true;
                customComponentType = data.extraData;
                break;
            }
        }
    }
    
    if (!isCustomComponent && !isBuiltinExtra) {
        if (customComponents != null) {
            for (int i = 0; i < customComponents.size(); i++) {
                ComponentBean comp = customComponents.get(i);
                if (comp == null || comp.typeName == null) continue;
                String tn = comp.typeName.toLowerCase().replace(" ", "").trim();
                if (tn.equals(menuLower) && !menuLower.equals("fragmentadapter")) {
                    isCustomComponent = true;
                    customComponentType = comp.typeName;
                    break;
                }
            }
        }
    }
    
    // ================================================================
    // STEP 2: CUSTOM COMPONENT → matching instances only
    // ================================================================
    if (isCustomComponent) {
        var7.a("Select " + customComponentType);
        ArrayList<String> list = new ArrayList<String>();
        for (int j = 0; j < storedComps.size(); j++) {
            ComponentData data = storedComps.get(j);
            if (data == null || data.extraData == null) continue;
            if (data.extraData.equalsIgnoreCase(customComponentType)
                && data.mainData != null
                && !list.contains(data.mainData)) {
                list.add(data.mainData);
            }
        }
        // storedComps is a stub in this build -> read the real component list of this screen
        ArrayList<String> realIds = componentIdsOfCustom(customComponentType);
        for (int j = 0; j < realIds.size(); j++) {
            if (!list.contains(realIds.get(j))) list.add(realIds.get(j));
        }
        // Build radio buttons + show dialog
        for (int i = 0; i < list.size(); i++) {
            RadioButton rb = this.e(list.get(i));
            var8.addView(rb);
        }
        for (int i = 0; i < var8.getChildCount(); i++) {
            RadioButton rb = (RadioButton) var8.getChildAt(i);
            if (var1.getArgValue() != null
                && var1.getArgValue().toString().equals(rb.getText().toString())) {
                rb.setChecked(true);
                break;
            }
        }
        var7.a(var9);
        var7.a(
            StringResourceManager.a().a(this.getApplicationContext(),
                com.nexusteam.blacklogics.R.string.common_word_select),
            new LogicEditorActivity$16(owner(), var8, var1, var7)
        );
        var7.b(
            StringResourceManager.a().a(this.getApplicationContext(),
                com.nexusteam.blacklogics.R.string.common_word_cancel),
            new LogicEditorActivity$17(owner(), var7)
        );
        var7.show();
        return;
    }
    
    // ================================================================
    // STEP 3: BUILT-IN component selectors (Handler, Clipboard, etc.)
    // ================================================================
    ArrayList<String> var5 = null;
    
    if (menuLower.equals("handler")) {
        var7.a("Select Handler");
        var5 = new ArrayList<String>();
        try {
            ArrayList<String> m = ma.a(this.f).e(getJavaName(), 23);
            if (m != null) var5.addAll(m);
        } catch (Throwable ignore) {}
        if (var5.isEmpty()) {
            for (int j = 0; j < storedComps.size(); j++) {
                ComponentData d = storedComps.get(j);
                if (d == null || d.extraData == null) continue;
                if (d.extraData.toLowerCase().replace(" ", "").equals("handler")
                    && d.mainData != null && !var5.contains(d.mainData)) {
                    var5.add(d.mainData);
                }
            }
        }
    } else if (menuLower.equals("clipboard")) {
        var7.a("Select Clipboard");
        var5 = new ArrayList<String>();
        try {
            ArrayList<String> m = ma.a(this.f).e(getJavaName(), 24);
            if (m != null) var5.addAll(m);
        } catch (Throwable ignore) {}
        if (var5.isEmpty()) {
            for (int j = 0; j < storedComps.size(); j++) {
                ComponentData d = storedComps.get(j);
                if (d == null || d.extraData == null) continue;
                if (d.extraData.toLowerCase().replace(" ", "").equals("clipboard")
                    && d.mainData != null && !var5.contains(d.mainData)) {
                    var5.add(d.mainData);
                }
            }
        }
    } else if (menuLower.equals("progressdialog")) {
        var7.a("Select ProgressDialog");
        var5 = componentIdsOfType(ComponentBean.COMPONENT_TYPE_PROGRESS_DIALOG);
    } else if (menuLower.equals("datepickerdialog")) {
        var7.a("Select DatePickerDialog");
        var5 = componentIdsOfType(ComponentBean.COMPONENT_TYPE_DATE_PICKER_DIALOG);
    } else if (menuLower.equals("timepickerdialog")) {
        var7.a("Select TimePickerDialog");
        var5 = componentIdsOfType(ComponentBean.COMPONENT_TYPE_TIME_PICKER_DIALOG);
    } else if (menuLower.equals("asynctask")) {
        var7.a("Select AsyncTask");
        var5 = componentIdsOfType(ComponentBean.COMPONENT_TYPE_ASYNC_TASK);
    } else if (menuLower.equals("notification")) {
        var7.a("Select Notification");
        var5 = componentIdsOfType(ComponentBean.COMPONENT_TYPE_NOTIFICATION);
    }
    
    // ================================================================
    // STEP 4: Res string / name / adapter
    // ================================================================
    else if (menuLower.equals("resstring") || menuLower.equals("resstr")
            || menuLower.equals("name")) {
        var7.a("Select Res String");
        var5 = new ArrayList<String>();
        try {
            Class<?> cls = Class.forName("com.nexusteam.blacklogics.util.ProjectStringResources");
            java.lang.reflect.Method m = cls.getMethod("loadKeys", String.class);
            Object keys = m.invoke(null, this.f);
            if (keys instanceof java.util.List) {
                for (Object k : (java.util.List) keys) {
                    if (k != null) var5.add(String.valueOf(k));
                }
            }
        } catch (Throwable ignore) {}
        if (var5.isEmpty()) var5.add("app_name");
    } else if (menuLower.equals("adapter")) {
        var7.a("Select Adapter");
        var5 = new ArrayList<String>();
        // Exclude FragmentAdapter (type 27) — handled elsewhere
        try {
            ArrayList<ComponentBean> allC = ma.a(this.f).k(getJavaName());
            if (allC != null) {
                for (int ai = 0; ai < allC.size(); ai++) {
                    ComponentBean cb = allC.get(ai);
                    if (cb == null || cb.type == ComponentBean.COMPONENT_TYPE_FRAGMENT_ADAPTER) continue;
                    String id = cb.componentId != null ? cb.componentId : cb.name;
                    if (id == null || id.length() == 0) continue;
                    String tn = ComponentBean.getComponentTypeName(cb.type);
                    if (tn != null && (tn.contains("Adapter") || tn.equals("ArrayAdapter"))) {
                        if (!var5.contains(id)) var5.add(id);
                    }
                }
            }
        } catch (Throwable ignore) {}
        // RecyclerView auto adapter names from lw views
        try {
            ArrayList<ViewBean> viewList = loadActivityViewBeans();
            if (viewList != null) {
                for (int vi = 0; vi < viewList.size(); vi++) {
                    ViewBean vb = viewList.get(vi);
                    if (vb == null || vb.id == null) continue;
                    String t = ViewBean.getViewTypeName(vb.type);
                    if ("RecyclerView".equals(t) || "ListView".equals(t)
                        || "GridView".equals(t) || "Spinner".equals(t)) {
                        String adName = vb.id + "Adapter";
                        if (!var5.contains(adName)) var5.add(adName);
                    }
                }
            }
        } catch (Throwable ignore) {}
    }
    
    // ================================================================
    // STEP 5: Variables (int / bool / str / map)
    // ================================================================
    else if (var4) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_select_variable_number));
        // Slot number wala hai, par list block ke opcode se — warna int/float/long ki
        // entries har number block me ghus kar confusion banati hain.
        String nbOp = "";
        try { nbOp = var1.ac.getBean().opCode == null ? "" : var1.ac.getBean().opCode; } catch (Throwable ignore) {}
        if ("setVarInt32".equals(nbOp)) {
            var5 = ma.a(this.f).a(this.getJavaName(), 4);
        } else if ("setVarFloat".equals(nbOp)) {
            var5 = ma.a(this.f).a(this.getJavaName(), 5);
        } else if ("setVarLong".equals(nbOp)) {
            var5 = ma.a(this.f).a(this.getJavaName(), 6);
        } else {
            var5 = ma.a(this.f).a(this.getJavaName(), 1);
        }
    } else if (menuName.equals("varBool") || menuLower.equals("boolean")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_select_variable_boolean));
        var5 = ma.a(this.f).a(this.getJavaName(), 0);
    } else if (menuName.equals("varStr") || menuLower.equals("string")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_select_variable_string));
        String nbOp2 = "";
        try { nbOp2 = var1.ac.getBean().opCode == null ? "" : var1.ac.getBean().opCode; } catch (Throwable ignore) {}
        if ("setVarChar".equals(nbOp2)) {
            var5 = ma.a(this.f).a(this.getJavaName(), 7);
        } else {
            var5 = ma.a(this.f).a(this.getJavaName(), 2);
        }
    } else if (menuName.equals("varMap")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_select_variable_map));
        var5 = ma.a(this.f).a(this.getJavaName(), 3);
    } else if (menuLower.equals("varint32") || menuLower.equals("int")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_variable_type_int));
        var5 = ma.a(this.f).a(this.getJavaName(), 4);
    } else if (menuLower.equals("varfloat") || menuLower.equals("float")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_variable_type_float));
        var5 = ma.a(this.f).a(this.getJavaName(), 5);
    } else if (menuLower.equals("varlong") || menuLower.equals("long")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_variable_type_long));
        var5 = ma.a(this.f).a(this.getJavaName(), 6);
    } else if (menuLower.equals("varbyte") || menuLower.equals("byte")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_variable_type_byte));
        var5 = ma.a(this.f).a(this.getJavaName(), 8);
    } else if (menuLower.equals("varshort") || menuLower.equals("short")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_variable_type_short));
        var5 = ma.a(this.f).a(this.getJavaName(), 9);
    } else if (menuLower.equals("varchar") || menuLower.equals("char")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_variable_type_char));
        var5 = ma.a(this.f).a(this.getJavaName(), 7);
    }
    
    // ================================================================
    // STEP 6: Lists
    // ================================================================
    else if (menuName.equals("listInt")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_select_list_number));
        var5 = ma.a(this.f).b(this.getJavaName(), 1);
    } else if (menuName.equals("listStr")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_select_list_string));
        var5 = ma.a(this.f).b(this.getJavaName(), 2);
    } else if (menuName.equals("listMap")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_select_list_map));
        var5 = ma.a(this.f).b(this.getJavaName(), 3);
    } else if (menuName.equals("list") || menuName.equals("listmap")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_select_list_map));
        var5 = ma.a(this.f).b(this.getJavaName(), 3);
        if (var5 == null || var5.isEmpty()) {
            try { var5 = ma.a(this.f).g(getJavaName()); } catch (Throwable ignore) {}
        }
        if (var5 == null) var5 = new ArrayList<String>();
    }
    
    // ================================================================
    // STEP 7: Built-in components (Intent, File, Calendar, etc.)
    // ================================================================
    else if (menuName.equals("intent")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_select_component_intent));
        var5 = ma.a(this.f).e(getJavaName(), 1);
    } else if (menuName.equals("file")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_select_component_file));
        var5 = ma.a(this.f).e(getJavaName(), 2);
    } else if (menuName.equals("intentAction")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_select_component_intent_action));
        var5 = new ArrayList<String>(Arrays.asList(fc.a()));
    } else if (menuName.equals("intentFlags")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_select_component_intent_flags));
        var5 = new ArrayList<String>(Arrays.asList(fc.b()));
    } else if (menuName.equals("activity")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_select_activity));
        // Project file beans (ly store) se activity list — Complex use nahi hota.
        var5 = new ArrayList<String>();
        try {
            ArrayList<ProjectFileBean> activityBeans = ma.b(this.f).a();   // activities
            if (activityBeans != null) {
                for (int ai = 0; ai < activityBeans.size(); ai++) {
                    ProjectFileBean bean = activityBeans.get(ai);
                    if (bean == null || bean.fileName == null) continue;
                    // the block needs the CLASS name (MainActivity), not the layout file
                    // (main.xml): with the xml name the code came out as "new Intent(this, main)"
                    String cls = "";
                    try { cls = bean.getJavaName(); } catch (Throwable ignore) {}
                    if (cls == null) cls = "";
                    cls = cls.trim();
                    if (cls.endsWith(".java")) cls = cls.substring(0, cls.length() - 5);
                    if (cls.length() == 0) cls = bean.fileName.trim();
                    if (cls.endsWith(".xml")) cls = cls.substring(0, cls.length() - 4);
                    if (cls.length() == 0) continue;
                    if (!var5.contains(cls)) var5.add(cls);
                }
            }
        } catch (Throwable ignore) {}
        // MainActivity hamesha list me sabse upar
        if (var5.remove("MainActivity")) var5.add(0, "MainActivity");
        if (var5.isEmpty()) var5.add("MainActivity");
    } else if (menuName.equals("calendar")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_select_component_calendar));
        var5 = ma.a(this.f).e(getJavaName(), 3);
    } else if (menuName.equals("calendarField")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_select_component_calendar_field));
        var5 = new ArrayList<String>(Arrays.asList(fc.e));
    } else if (menuName.equals("vibrator")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_select_component_vibrator));
        var5 = ma.a(this.f).e(getJavaName(), 4);
    } else if (menuName.equals("timer")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_select_component_timer));
        var5 = ma.a(this.f).e(getJavaName(), 5);
    } else if (menuName.equals("firebase")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_select_component_firebase));
        var5 = ma.a(this.f).e(getJavaName(), 6);
    } else if (menuName.equals("firebaseauth")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_component_firebaseauth_title_select_firebase_auth));
        var5 = ma.a(this.f).e(getJavaName(), 12);
    } else if (menuName.equals("firebasestorage")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_select_component_firebasestorage));
        var5 = ma.a(this.f).e(getJavaName(), 14);
    } else if (menuName.equals("dialog")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_select_component_dialog));
        var5 = ma.a(this.f).e(getJavaName(), 7);
    } else if (menuName.equals("mediaplayer")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_select_component_mediaplayer));
        var5 = ma.a(this.f).e(getJavaName(), 8);
    } else if (menuName.equals("soundpool")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_select_component_soundpool));
        var5 = ma.a(this.f).e(getJavaName(), 9);
    } else if (menuName.equals("objectanimator")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_select_component_objectanimator));
        var5 = ma.a(this.f).e(getJavaName(), 10);
    } else if (menuName.equals("aniRepeatMode")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_select_animator_repeat_mode));
        var5 = new ArrayList<String>(Arrays.asList(fc.j));
    } else if (menuName.equals("aniInterpolator")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_select_animator_interpolator));
        var5 = new ArrayList<String>(Arrays.asList(fc.k));
    } else if (menuName.equals("visible")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_select_visibility));
        var5 = new ArrayList<String>(Arrays.asList(fc.g));
    } else if (menuName.equals("cacheMode")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_select_cache_mode));
        var5 = new ArrayList<String>(Arrays.asList(fc.h));
    } else if (menuName.equals("animatorproperty")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_select_animator_target_property));
        var5 = new ArrayList<String>(Arrays.asList(fc.i));
    } else if (menuName.equals("gyroscope")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_select_component_gyroscope));
        var5 = ma.a(this.f).e(getJavaName(), 11);
    } else if (menuName.equals("interstitialad")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_select_component_interstitialad));
        var5 = ma.a(this.f).e(getJavaName(), 13);
    } else if (menuName.equals("camera")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_select_component_camera));
        var5 = ma.a(this.f).e(getJavaName(), 15);
    } else if (menuName.equals("filepicker")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_select_component_filepicker));
        var5 = ma.a(this.f).e(getJavaName(), 16);
    } else if (menuName.equals("directoryType")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_select_directory_type));
        var5 = new ArrayList<String>(Arrays.asList(fc.l));
    } else if (menuName.equals("requestnetwork")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_select_component_request_network));
        var5 = ma.a(this.f).e(getJavaName(), 17);
    } else if (menuName.equals("method")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_request_network_method));
        var5 = new ArrayList<String>(Arrays.asList(fc.n));
    } else if (menuName.equals("requestType")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_request_network_request_type));
        var5 = new ArrayList<String>(Arrays.asList(fc.o));
    } else if (menuName.equals("texttospeech")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_select_component_text_to_speech));
        var5 = ma.a(this.f).e(getJavaName(), 18);
    } else if (menuName.equals("speechtotext")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_select_component_speech_to_text));
        var5 = ma.a(this.f).e(getJavaName(), 19);
    } else if (menuName.equals("bluetoothconnect")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_select_component_bluetooth_connect));
        var5 = ma.a(this.f).e(getJavaName(), 20);
    } else if (menuName.equals("locationmanager")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_select_component_location_manager));
        var5 = ma.a(this.f).e(getJavaName(), 21);
    } else if (menuName.equals("providerType")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_location_manager_provider_type));
        var5 = new ArrayList<String>(Arrays.asList(fc.p));
    } else if (menuName.equals("mapType")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_mapview_map_type));
        var5 = new ArrayList<String>(Arrays.asList(fc.q));
    } else if (menuName.equals("orientation")) {
        var7.a("Select Orientation");
        var5 = new ArrayList<String>(Arrays.asList(fc.s));
    } else if (menuName.equals("Command") || menuName.equals("command")) {
        var7.a("Select command");
        var5 = new ArrayList<String>(Arrays.asList(fc.t));
    } else if (menuName.equals("markerColor")) {
        var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.logic_editor_title_mapview_marker_color));
        var5 = new ArrayList<String>(Arrays.asList(fc.r));
    }
    
    // ================================================================
    // STEP 8: Default — empty list
    // ================================================================
    else {
        ArrayList<String> extraVals = getExtraSelectorValues(menuLower);
        // fixed value menus (progressstyle, scaletype, inputtype …) live in fc
        if (extraVals == null || extraVals.isEmpty()) {
            try {
                String[] fixed = fc.menuValues(menuLower);
                if (fixed != null && fixed.length > 0) {
                    extraVals = new ArrayList<String>();
                    for (int fi = 0; fi < fixed.length; fi++) extraVals.add(fixed[fi]);
                }
            } catch (Throwable ignore) {
            }
        }
        int genType = componentTypeForMenu(menuLower);
        // an EMPTY extra list must not win over the component lookup: that is exactly why
        // "Select ProgressDialog" used to open with nothing inside
        if (extraVals != null && !extraVals.isEmpty()) {
            var7.a("Select " + menuName);
            var5 = extraVals;
        } else if (genType > 0) {
            String genName = ComponentBean.getComponentTypeName(genType);
            var7.a("Select " + genName);
            var5 = resolveComponentIdsByType(genType, genName, storedComps);
            if (var5 == null) var5 = new ArrayList<String>();
            // storedComps is a stub in this build (BlockStorage removed), so read the real
            // component list of this screen directly and filter it by the wanted type
            if (var5.isEmpty()) {
                try {
                    ArrayList<ComponentBean> beans = ma.a(this.f).k(getJavaName());
                    if (beans != null) {
                        for (int ci = 0; ci < beans.size(); ci++) {
                            ComponentBean cb = beans.get(ci);
                            if (cb == null) continue;
                            if (cb.type != genType) continue;
                            String cid = cb.componentId != null ? cb.componentId : cb.name;
                            if (cid != null && cid.length() > 0 && !var5.contains(cid)) {
                                var5.add(cid);
                            }
                        }
                    }
                } catch (Throwable ignore) {
                }
            }
            // still nothing: list every component of the screen, then the name itself
            if (var5.isEmpty()) {
                try {
                    ArrayList<ComponentBean> all = ma.a(this.f).k(getJavaName());
                    if (all != null) {
                        for (int ai = 0; ai < all.size(); ai++) {
                            ComponentBean cb = all.get(ai);
                            if (cb == null) continue;
                            String cid = cb.componentId != null ? cb.componentId : cb.name;
                            if (cid != null && cid.length() > 0 && !var5.contains(cid)) {
                                var5.add(cid);
                            }
                        }
                    }
                } catch (Throwable ignore) {
                }
            }
            if (var5.isEmpty() && genName != null && genName.length() > 0) {
                var5.add(genName);
            }
        } else {
            // unknown menu: never show an empty list - ask for the value directly
            var7.dismiss();
            this.a(var1, false);
            return;
        }
    }
    
    if (var5 == null) var5 = new ArrayList<String>();
    if (var5.isEmpty() && (menuLower.equals("int") || menuLower.equals("float")
        || menuLower.equals("long") || menuLower.equals("char")
        || menuLower.equals("varint32") || menuLower.equals("varfloat")
        || menuLower.equals("varlong") || menuLower.equals("varchar"))) {
        String typeLabel = menuLower.startsWith("var") ? menuLower.substring(3) : menuLower;
        if (typeLabel.equals("int32")) typeLabel = "int";
        android.widget.Toast.makeText(getApplicationContext(),
            "Create a " + typeLabel + " variable first", android.widget.Toast.LENGTH_SHORT).show();
    }
    
    // ================================================================
    // STEP 9: Build radio buttons + preselect
    // ================================================================
    for (int i = 0; i < var5.size(); i++) {
        String var11 = (String) var5.get(i);
        RadioButton var12 = this.e(var11);
        var8.addView(var12);
    }
    
    for (int i = 0; i < var8.getChildCount(); i++) {
        RadioButton var15 = (RadioButton) var8.getChildAt(i);
        if (var1.getArgValue() != null
            && var1.getArgValue().toString().equals(var15.getText().toString())) {
            var15.setChecked(true);
            break;
        }
    }
    
    // ================================================================
    // STEP 10: Show dialog
    // ================================================================
    var7.a(var9);
    var7.a(
        StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.common_word_select),
        new LogicEditorActivity$16(owner(), var8, var1, var7)
    );
    var7.b(
        StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.common_word_cancel),
        new LogicEditorActivity$17(owner(), var7)
    );
    var7.show();
}

	public  boolean d() {
		int var2 = this.e.getChildCount();
		
		for(int var1 = 0; var1 < var2; ++var1) {
			View var3 = this.e.getChildAt(var1);
			if (var3 instanceof fm) {
				((fm)var3).b.equals("Forever");
			}
		}
		
		return true;
	}

	public  void e(fn var1) {
    CustomAlertDialog var7 = new CustomAlertDialog(owner());
    View var6 = ViewHelper.a(owner(), com.nexusteam.blacklogics.R.layout.property_popup_selector_single);
    ViewGroup var8 = (ViewGroup) var6.findViewById(com.nexusteam.blacklogics.R.id.rg_content);
    new ArrayList();

    // ── 1. XML name decide karo ──
    String xmlName = this.activityName;
    boolean bindMode = isCustomListBindEvent();
    if (bindMode) {
        String cv = resolveCustomViewLayoutName();
        if (cv != null && cv.length() > 0) {
            try {
                xmlName = ProjectFileBean.getXmlName(cv);
            } catch (Throwable t) {
                xmlName = cv.endsWith(".xml") ? cv : cv + ".xml";
            }
        } else {
            try {
                // SK: resolve customView from lw ViewBean, not ViewParser
                ArrayList<ViewBean> beans = loadActivityViewBeans();
                String ownerId = bindOwnerWidgetId();
                if (beans != null && ownerId != null) {
                    for (int vi = 0; vi < beans.size(); vi++) {
                        ViewBean currentView = beans.get(vi);
                        if (currentView == null || currentView.id == null) continue;
                        if (!ownerId.equals(currentView.id)) continue;
                        if (currentView.customView != null
                                && currentView.customView.length() > 0
                                && !"none".equalsIgnoreCase(currentView.customView)) {
                            xmlName = ProjectFileBean.getXmlName(currentView.customView);
                        }
                        break;
                    }
                }
            } catch (Throwable ignore) {}
        }
        Log.d("VIEW_PALETTE", "viewSelector bind xmlName=" + xmlName + " cv=" + cv);
    }

    var7.a(StringResourceManager.a().a(this.getApplicationContext(),
        com.nexusteam.blacklogics.R.string.logic_editor_title_select_view));

    // ── 2. View type — the slot's own menu (%m.textview, %m.progressbar, %m.view) decides.
    //        classInfo is the block's RETURN type; using it first made every dialog list all views.
    String viewType = null;
    try {
        String slotMenu = var1.getMenuName();
        if (slotMenu != null) {
            viewType = resolveViewTypeForMenu(slotMenu.toLowerCase().replace(" ", "").trim());
        }
    } catch (Throwable ignore) {}

    if (viewType == null || viewType.length() == 0 || "Object".equals(viewType)) {
        try {
            if (var1.getClassInfo() != null) {
                viewType = var1.getClassInfo().a();
            }
        } catch (Throwable ignore) {}
    }

    if (viewType == null || viewType.length() == 0 || "Object".equals(viewType)) {
        String menu = var1.getMenuName();
        if (menu != null) {
            try {
                java.lang.reflect.Field f = et.class.getDeclaredField("BLACKLOGICS_TYPE_A");
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                java.util.HashMap<String, String> map =
                    (java.util.HashMap<String, String>) f.get(null);
                if (map != null && map.containsKey(menu.toLowerCase())) {
                    viewType = map.get(menu.toLowerCase());
                }
            } catch (Throwable ignore) {}

            if (viewType == null || viewType.length() == 0) {
                String mappedType = resolveViewTypeForMenu(menu);
                if (mappedType != null) viewType = mappedType;
            }
            if (viewType == null || viewType.length() == 0) {
                viewType = menu.substring(0, 1).toUpperCase() + menu.substring(1);
                if ("Viewpager".equals(viewType)) viewType = "ViewPager";
                if ("Viewpager2".equals(viewType)) viewType = "ViewPager2";
                if ("Recyclerview".equals(viewType)) viewType = "RecyclerView";
                if ("Materialbutton".equals(viewType)) viewType = "MaterialButton";
                if ("Materialcardview".equals(viewType)) viewType = "MaterialCardView";
                if ("Tablayout".equals(viewType)) viewType = "TabLayout";
                if ("Bottomnavigationview".equals(viewType)
                    || "Bottomnavigation".equals(viewType)) viewType = "BottomNavigationView";
                if ("Textinputlayout".equals(viewType)) viewType = "TextInputLayout";
                if ("Videoview".equals(viewType)) viewType = "VideoView";
                if ("Nestedscrollview".equals(viewType)) viewType = "NestedScrollView";
                if ("Circleimageview".equals(viewType)) viewType = "CircleImageView";
                if ("Lottieanimationview".equals(viewType)
                    || "Lottie".equals(viewType)) viewType = "LottieAnimationView";
                if ("Chipgroup".equals(viewType)) viewType = "ChipGroup";
                if ("Materialswitch".equals(viewType)
                    || "Switchmaterial".equals(viewType)) viewType = "SwitchMaterial";
                if ("Searchview".equals(viewType)) viewType = "SearchView";
                if ("Viewstub".equals(viewType)) viewType = "ViewStub";
                if ("Imagebutton".equals(viewType)) viewType = "ImageButton";
                if ("Togglebutton".equals(viewType)) viewType = "ToggleButton";
                if ("Ratingbar".equals(viewType)) viewType = "RatingBar";
                if ("Checkbox".equals(viewType)) viewType = "CheckBox";
                if ("Radiobutton".equals(viewType)) viewType = "RadioButton";
                if ("Radiogroup".equals(viewType)) viewType = "RadioGroup";
                if ("Numberpicker".equals(viewType)) viewType = "NumberPicker";
                if ("Gridview".equals(viewType)) viewType = "GridView";
                if ("Listview".equals(viewType)) viewType = "ListView";
                if ("Progressbar".equals(viewType)) viewType = "ProgressBar";
                if ("Seekbar".equals(viewType)) viewType = "SeekBar";
                if ("Calendarview".equals(viewType)) viewType = "CalendarView";
                if ("Datepicker".equals(viewType)) viewType = "DatePicker";
                if ("Timepicker".equals(viewType)) viewType = "TimePicker";
                if ("Floatingactionbutton".equals(viewType)) viewType = "FloatingActionButton";
                if ("Mapview".equals(viewType)) viewType = "MapView";
                if ("Adview".equals(viewType)) viewType = "AdView";
                if ("Webview".equals(viewType)) viewType = "WebView";
                if ("Expandablelistview".equals(viewType)) viewType = "ExpandableListView";
                if ("Autocompletetextview".equals(viewType)) viewType = "AutoCompleteTextView";
                if ("Multiautocompletetextview".equals(viewType)
                    || "Multiautocomplete".equals(viewType)) viewType = "MultiAutoCompleteTextView";
                if ("Textinputedittext".equals(viewType)) viewType = "TextInputEditText";
                if ("Cardview".equals(viewType)) viewType = "CardView";
                if ("Constraintlayout".equals(viewType)) viewType = "ConstraintLayout";
                if ("Coordinatorlayout".equals(viewType)) viewType = "CoordinatorLayout";
                if ("Framelayout".equals(viewType)) viewType = "FrameLayout";
                if ("Gridlayout".equals(viewType)) viewType = "GridLayout";
                if ("Tablelayout".equals(viewType)) viewType = "TableLayout";
                if ("Linearlayout".equals(viewType)) viewType = "LinearLayout";
                if ("Relativelayout".equals(viewType)) viewType = "RelativeLayout";
                if ("Scrollview".equals(viewType)) viewType = "ScrollView";
                if ("Horizontalscrollview".equals(viewType)) viewType = "HorizontalScrollView";
                if ("Swiperefreshlayout".equals(viewType)) viewType = "SwipeRefreshLayout";
                if ("Motionlayout".equals(viewType)) viewType = "MotionLayout";
                if ("Collapsingtoolbarlayout".equals(viewType)) viewType = "CollapsingToolbarLayout";
                if ("Navigationview".equals(viewType)) viewType = "NavigationView";
                if ("Shapeableimageview".equals(viewType)) viewType = "ShapeableImageView";
                if ("Chip".equals(viewType)) viewType = "Chip";
                if ("Inputchip".equals(viewType)) viewType = "InputChip";
                if ("Filterchip".equals(viewType)) viewType = "FilterChip";
                if ("Suggestionchip".equals(viewType)) viewType = "SuggestionChip";
                if ("Materialtoolbar".equals(viewType)
                    || "Appbarlayout".equals(viewType)
                    || "Toolbar".equals(viewType)) viewType = "MaterialToolbar";
                if ("Codeview".equals(viewType)) viewType = "CodeView";
                if ("Otpview".equals(viewType)) viewType = "OTPView";
                if ("Badgeview".equals(viewType)) viewType = "BadgeView";
                if ("Bubblelayout".equals(viewType)) viewType = "BubbleLayout";
                if ("Patternlockview".equals(viewType)) viewType = "PatternLockView";
                if ("Player".equals(viewType)) viewType = "PlayerView";
                if ("Exoplayerview".equals(viewType)) viewType = "ExoPlayerView";
                if ("Youtubepayerview".equals(viewType)
                    || "Youtubeplayerview".equals(viewType)) viewType = "YouTubePlayerView";
                if ("Circularprogressindicator".equals(viewType)) viewType = "CircularProgressIndicator";
                if ("Linearprogressindicator".equals(viewType)) viewType = "LinearProgressIndicator";
                if ("Slider".equals(viewType)) viewType = "Slider";
                if ("Materialslider".equals(viewType)) viewType = "MaterialSlider";
            }
        }
    }
    // A block whose menu name is not a widget type (viewOnClick, setVisible, setAlpha, …)
    // used to keep a bogus type like "Viewonclick", so nothing matched and the picker was empty.
    if (viewType != null && viewType.length() > 0
            && !"View".equalsIgnoreCase(viewType)
            && !"Object".equalsIgnoreCase(viewType)
            && !"ViewGroup".equalsIgnoreCase(viewType)
            && !LogicEditorHelpers.isKnownViewType(viewType)) {
        Log.d("VIEW_PALETTE", "unknown viewType '" + viewType + "' -> showing all views");
        viewType = null;
    }
    // viewType null = show all views (no forced "View" filter)

    // ── 3. Views list — SK only: ma/lw ViewBeans (NO ViewParser) ──
    viewConvertNames.clear();
    ArrayList<Pair<Integer, String>> viewList = null;

    // Bind event: custom item layout widgets FIRST (onBindCustomView)
    if (bindMode) {
        try {
            String cv = resolveCustomViewLayoutName();
            ArrayList<ViewBean> itemBeans = loadCustomViewItemBeans(cv);
            if (itemBeans != null && !itemBeans.isEmpty()) {
                viewList = new ArrayList<Pair<Integer, String>>();
                for (int bi = 0; bi < itemBeans.size(); bi++) {
                    ViewBean vb = itemBeans.get(bi);
                    if (vb == null) continue;
                    String vid = LogicEditorHelpers.normalizeViewId(vb.id);
                    if (vid.length() == 0) vid = LogicEditorHelpers.normalizeViewId(vb.name);
                    if (vid.length() == 0) continue;
                    String tn = ViewBean.getViewTypeName(vb.type);
                    // family-aware: Button block also lists MaterialButton/ImageButton, etc.
                    boolean accept = LogicEditorHelpers.viewTypeMatches(viewType, tn);
                    if (!accept && vb.getClassInfo() != null) {
                        try { accept = vb.getClassInfo().a(viewType); } catch (Throwable ignore) {}
                    }
                    if (accept) {
                        if (vb.convert != null && vb.convert.trim().length() > 0) {
                            viewConvertNames.put(vid, vb.convert.trim());
                        }
                        viewList.add(new Pair<Integer, String>(Integer.valueOf(vb.type), vid));
                    }
                }
                Log.d("VIEW_PALETTE", "bind itemBeans n=" + viewList.size());
            }
        } catch (Throwable t) {
            Log.e("VIEW_PALETTE", "bindMode itemBeans", t);
        }
    }

    // Prefer exact xmlName resolved above, then ProjectFileBean / activity loaders.
    // Declared here (not inside the block below) so the loadAnyViewPairs() fallback can use it too.
    String[] xmlCandidates = new String[] {
        xmlName,
        null,
        null,
        "main.xml",
        "main"
    };
    try { xmlCandidates[1] = getXmlName(); } catch (Throwable ignore) {}
    try {
        if (this.m != null) xmlCandidates[2] = this.m.getXmlName();
    } catch (Throwable ignore) {}

    // PRIMARY: activity / current xml layout from lw
    if (viewList == null || viewList.isEmpty()) {
        try {
            // Same loader the palette uses (design-editor key first), so the selector and the
            // widget blocks always look at the SAME layout.
            ArrayList<ViewBean> allBeans = bindMode ? null : loadActivityViewBeans();
            for (int xi = 0; xi < xmlCandidates.length; xi++) {
                if (allBeans != null && !allBeans.isEmpty()) break;
                String cand = xmlCandidates[xi];
                if (cand == null || cand.length() == 0) continue;
                try {
                    ArrayList<ViewBean> got = ma.a(this.f).a(cand);
                    if (got != null && !got.isEmpty()) { allBeans = got; break; }
                } catch (Throwable ignore) {}
                try {
                    String alt = cand.endsWith(".xml") ? cand.substring(0, cand.length() - 4) : (cand + ".xml");
                    ArrayList<ViewBean> got = ma.a(this.f).a(alt);
                    if (got != null && !got.isEmpty()) { allBeans = got; break; }
                } catch (Throwable ignore) {}
            }
            if (allBeans == null || allBeans.isEmpty()) {
                allBeans = loadActivityViewBeans();
            }
            viewList = new ArrayList<Pair<Integer, String>>();
            if (allBeans != null) {
                for (int bi = 0; bi < allBeans.size(); bi++) {
                    ViewBean vb = allBeans.get(bi);
                    if (vb == null) continue;
                    String vid = LogicEditorHelpers.normalizeViewId(vb.id);
                    if (vid.length() == 0) vid = LogicEditorHelpers.normalizeViewId(vb.name);
                    if (vid.length() == 0) continue;
                    String tn = ViewBean.getViewTypeName(vb.type);
                    // family-aware: Button block also lists MaterialButton/ImageButton, etc.
                    boolean accept = LogicEditorHelpers.viewTypeMatches(viewType, tn);
                    if (!accept && vb.getClassInfo() != null) {
                        try { accept = vb.getClassInfo().a(viewType); } catch (Throwable ignore) {}
                    }
                    // custom class name on bean (user widgets)
                    if (!accept && viewType != null && vb.convert != null) {
                        try {
                            accept = vb.convert.toLowerCase().contains(viewType.toLowerCase());
                        } catch (Throwable ignore) {}
                    }
                    if (accept) {
                        if (vb.convert != null && vb.convert.trim().length() > 0) {
                            viewConvertNames.put(vid, vb.convert.trim());
                        }
                        viewList.add(new Pair<Integer, String>(Integer.valueOf(vb.type), vid));
                    }
                }
            }
            // Nothing matched strictly → try the stored class name (CodeEditor ↔ CodeView etc.)
            // before ever falling back to "every view".
            if (viewList.isEmpty() && viewType != null && allBeans != null
                    && !"View".equalsIgnoreCase(viewType)
                    && !"Object".equalsIgnoreCase(viewType)
                    && !"ViewGroup".equalsIgnoreCase(viewType)) {
                for (int bi = 0; bi < allBeans.size(); bi++) {
                    ViewBean vb = allBeans.get(bi);
                    if (vb == null) continue;
                    String vid = LogicEditorHelpers.normalizeViewId(vb.id);
                    if (vid.length() == 0) vid = LogicEditorHelpers.normalizeViewId(vb.name);
                    if (vid.length() == 0) continue;
                    boolean loose = LogicEditorHelpers.viewTypeMatchesLoose(viewType, vb.name)
                        || LogicEditorHelpers.viewTypeMatchesLoose(viewType, vb.convert)
                        || LogicEditorHelpers.viewTypeMatchesLoose(viewType,
                               ViewBean.getViewTypeName(vb.type));
                    if (loose) {
                        if (vb.convert != null && vb.convert.trim().length() > 0) {
                            viewConvertNames.put(vid, vb.convert.trim());
                        }
                        viewList.add(new Pair<Integer, String>(Integer.valueOf(vb.type), vid));
                    }
                }
            }
            if (allBeans != null) {
                StringBuilder dbg = new StringBuilder();
                for (int di = 0; di < allBeans.size(); di++) {
                    ViewBean dv = allBeans.get(di);
                    if (dv != null) dbg.append(dv.id).append(':').append(ViewBean.getViewTypeName(dv.type)).append(' ');
                }
                Log.d("VIEW_PALETTE", "selector beans=" + dbg);
            }
            Log.d("VIEW_PALETTE", "lw views type=" + viewType + " n=" + viewList.size()
                    + " xml=" + xmlName);
        } catch (Throwable t) {
            android.util.Log.e("VIEW_PALETTE", "lw view load", t);
            if (viewList == null) viewList = new ArrayList<Pair<Integer, String>>();
        }
    }

    // onCustomListBind: load custom item widgets when parser still empty
    if ((viewList == null || viewList.isEmpty()) && bindMode) {
        try {
            String cv = resolveCustomViewLayoutName();
            ArrayList<ViewBean> itemBeans = loadCustomViewItemBeans(cv);
            viewList = new ArrayList<Pair<Integer, String>>();
            if (itemBeans != null) {
                for (int bi = 0; bi < itemBeans.size(); bi++) {
                    ViewBean vb = itemBeans.get(bi);
                    if (vb == null || vb.id == null) continue;
                    String tn = ViewBean.getViewTypeName(vb.type);
                    if (tn == null) tn = "";
                    if (viewType != null && !"View".equals(viewType)
                        && !"Object".equals(viewType)
                        && tn.length() > 0
                        && !viewType.equalsIgnoreCase(tn)
                        && !viewType.equalsIgnoreCase(tn.replace(" ", ""))) {
                        continue;
                    }
                    viewList.add(new Pair<Integer, String>(
                        Integer.valueOf(vb.type), vb.id));
                }
            }
        } catch (Throwable t) {
            Log.e("VIEW_PALETTE", "viewSelector bind fallback", t);
        }
    }
    if (viewList == null) viewList = new ArrayList<Pair<Integer, String>>();
    if (viewList.isEmpty()) {
        String mLow = var1.getMenuName() != null ? var1.getMenuName().toLowerCase() : "";
        boolean anyType = mLow.equals("viewgroup") || mLow.equals("signinbutton") || mLow.equals("view")
            || viewType == null || "View".equals(viewType) || "Object".equals(viewType);
        // Every view only for generic slots (View / Object / ViewGroup): a "ProgressBar :"
        // slot with no ProgressBar in the layout stays empty instead of listing everything.
        if (anyType) {
            ArrayList<Pair<Integer, String>> fallback = loadAnyViewPairs(xmlCandidates);
            if (fallback != null && !fallback.isEmpty()) {
                viewList = fallback;
            }
        } else {
            // typed menu and nothing of that type in the layout: do NOT list unrelated views
            // (picking e.g. a TextView for a SegmentedButton block generates wrong code)
            try {
                android.widget.Toast.makeText(owner(),
                    "No " + viewType + " in this layout", android.widget.Toast.LENGTH_SHORT).show();
            } catch (Throwable ignore) {}
        }
        // Removed forced toast + dismiss. Empty list is fine — user can cancel dialog.
        // No more "X layout me add karo pehle" blocking popup.
    }

    // ── 4. Radio buttons — REAL type name bhejo ──
    Iterator var11 = viewList.iterator();
    while (var11.hasNext()) {
        Pair var12 = (Pair) var11.next();
        String vid = (String) var12.second;
        int vtype = ((Integer) var12.first).intValue();

        // ✅ FIX: real type name resolve karo — 3-level fallback
        String typeDisplay = ViewBean.getViewTypeName(vtype);

        // Converted view (ViewBean.convert): show the class it was converted to.
        try {
            String converted = viewConvertNames.get(vid);
            if (converted != null && converted.length() > 0) {
                if (converted.contains(".")) converted = converted.substring(converted.lastIndexOf('.') + 1);
                typeDisplay = converted;
            }
        } catch (Throwable ignore) {}

        // Fallback 1: XML tag se
        if (typeDisplay == null || typeDisplay.length() == 0 || "View".equals(typeDisplay)) {
            try {
                String tag = null; // ViewParser removed
                if (tag != null && tag.length() > 0) {
                    if (tag.contains(".")) tag = tag.substring(tag.lastIndexOf('.') + 1);
                    typeDisplay = tag;
                }
            } catch (Throwable ignore) {}
        }

        // Fallback 2: bean.name se (real tag stored)
        if (typeDisplay == null || typeDisplay.length() == 0 || "View".equals(typeDisplay)) {
            try {
                ViewBean vb = null; // ViewParser removed — id already filtered above
                if (vb != null && vb.name != null && vb.name.length() > 0) {
                    String nm = vb.name;
                    if (nm.contains(".")) nm = nm.substring(nm.lastIndexOf('.') + 1);
                    typeDisplay = nm;
                }
            } catch (Throwable ignore) {}
        }

        // Fallback 3: getViewTypeByTypeName se reverse resolve
        if (typeDisplay == null || typeDisplay.length() == 0 || "View".equals(typeDisplay)) {
            try {
                if (viewType != null && viewType.length() > 0) {
                    typeDisplay = viewType;
                }
            } catch (Throwable ignore) {}
        }

        // Last resort
        if (typeDisplay == null || typeDisplay.length() == 0) {
            typeDisplay = "View";
        }

        RadioButton var13 = this.d(typeDisplay, vid);
        var8.addView(var13);
    }

    // ── 5. Selected value ──
    // "@+id/x" aur "x" ko same maano, warna current view kabhi checked nahi hota
    // aur list me pata nahi chalta kaunsa already selected hai.
    String currentValue = var1.getArgValue() != null
        ? LogicEditorHelpers.normalizeViewId(var1.getArgValue().toString()) : "";
    int var3 = var8.getChildCount();
    for (int var2 = 0; var2 < var3; ++var2) {
        RadioButton var14 = (RadioButton) var8.getChildAt(var2);
        String radioValue = var14.getTag() != null
            ? LogicEditorHelpers.normalizeViewId(var14.getTag().toString()) : "";
        if (currentValue.length() > 0 && currentValue.equals(radioValue)) {
            var14.setChecked(true);
            break;
        }
    }

    var7.a(var6);
    var7.a(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.common_word_select),
        new LogicEditorActivity$18(owner(), var8, var1, var7));
    var7.b(StringResourceManager.a().a(this.getApplicationContext(),
            com.nexusteam.blacklogics.R.string.common_word_cancel),
        new LogicEditorActivity$19(owner(), var7));
    var7.show();
}

	public  boolean e() {
		return true;
	}

	public  void f() {
		try {
			Handler var2 = new Handler();
			LogicEditorActivity$34 var1 = new LogicEditorActivity$34(owner());
			var2.postDelayed(var1, 500L);
		} catch (Exception var3) {
			var3.printStackTrace();
		}
		
	}

	/**
	 * Category -1: XML Strings (Sketchware Pro style).
	 * Loads string resources from:
	 *   /storage/emulated/0/.blacklogics/data/&lt;sc_id&gt;/files/resource/values/strings.xml
	 * Creates getResStr blocks for each &lt;string name="key"&gt; entry.
	 */
	private void loadXmlStringResourceBlocks() {
		try {
			// Always show generic helpers first
			this.b("s", "getResString");

			String scId = this.f != null ? this.f : "";
			if (scId.length() == 0) {
				android.util.Log.w("XML_STRINGS", "sc_id empty — only generic blocks");
				return;
			}

			java.util.ArrayList<String> paths = new java.util.ArrayList<>();
			// Primary Sketchware / BlackLogics path
			paths.add("/storage/emulated/0/.blacklogics/data/" + scId + "/files/resource/values/strings.xml");
			// Alternate locations some projects use
			paths.add("/storage/emulated/0/.blacklogics/data/" + scId + "/resource/values/strings.xml");
			paths.add("/storage/emulated/0/.sketchware/data/" + scId + "/files/resource/values/strings.xml");

			String xmlContent = null;
			String usedPath = null;
			for (String p : paths) {
				try {
					if (com.nexusteam.blacklogics.utils.FileUtil.isExistFile(p)) {
						xmlContent = com.nexusteam.blacklogics.utils.FileUtil.readFile(p);
						if (xmlContent != null && xmlContent.trim().length() > 0) {
							usedPath = p;
							break;
						}
					}
				} catch (Throwable ignore) {}
			}

			if (xmlContent == null || xmlContent.trim().length() == 0) {
				android.util.Log.w("XML_STRINGS", "strings.xml not found for sc_id=" + scId);
				// Fallback: at least app_name style block so palette is not empty
				try {
					// getVar-style: name pre-filled as first arg
					View fallback = this.a("app_name", "s", "String", "getResStr");
					if (fallback != null) fallback.setTag("app_name");
				} catch (Throwable ignore) {}
				return;
			}

			android.util.Log.d("XML_STRINGS", "Loading from: " + usedPath);

			java.util.LinkedHashSet<String> keys = new java.util.LinkedHashSet<>();
			// Primary: XmlPullParser
			try {
				org.xmlpull.v1.XmlPullParserFactory factory = org.xmlpull.v1.XmlPullParserFactory.newInstance();
				factory.setNamespaceAware(false);
				org.xmlpull.v1.XmlPullParser parser = factory.newPullParser();
				parser.setInput(new java.io.StringReader(xmlContent));
				int event = parser.getEventType();
				while (event != org.xmlpull.v1.XmlPullParser.END_DOCUMENT) {
					if (event == org.xmlpull.v1.XmlPullParser.START_TAG) {
						String tag = parser.getName();
						if ("string".equals(tag)) {
							String name = parser.getAttributeValue(null, "name");
							if (name != null) {
								name = name.trim();
								if (name.length() > 0) keys.add(name);
							}
						}
					}
					event = parser.next();
				}
			} catch (Throwable e) {
				android.util.Log.w("XML_STRINGS", "XmlPullParser failed, using regex: " + e.getMessage());
			}

			// Regex fallback if parser found nothing
			if (keys.isEmpty()) {
				try {
					java.util.regex.Pattern pat = java.util.regex.Pattern.compile(
						"<string\\s+name\\s*=\\s*\"([^\"]+)\"",
						java.util.regex.Pattern.CASE_INSENSITIVE);
					java.util.regex.Matcher m = pat.matcher(xmlContent);
					while (m.find()) {
						String name = m.group(1);
						if (name != null && name.trim().length() > 0) keys.add(name.trim());
					}
				} catch (Throwable ignore) {}
			}

			android.util.Log.d("XML_STRINGS", "Found " + keys.size() + " string keys");

			for (String key : keys) {
				try {
					// Same pattern as View palette getVar: a(name, type, typeName, opcode)
					// name is pre-filled so block shows "getResStr <key>" ready to use
					View blk = this.a(key, "s", "String", "getResStr");
					if (blk != null) {
						blk.setTag(key);
					}
				} catch (Throwable e) {
					android.util.Log.w("XML_STRINGS", "Failed block for key=" + key + ": " + e.getMessage());
				}
			}
		} catch (Throwable t) {
			android.util.Log.e("XML_STRINGS", "loadXmlStringResourceBlocks failed", t);
		}
	}



	/** ViewBean types present in this layout — used to hide blocks of missing views. */
	private java.util.HashSet<Integer> presentViewTypes() {
		java.util.HashSet<Integer> out = new java.util.HashSet<Integer>();
		try {
			java.util.ArrayList<com.nexusteam.internal.beans.ViewBean> views = loadActivityViewBeans();
			if (views != null) {
				for (int i = 0; i < views.size(); i++) {
					com.nexusteam.internal.beans.ViewBean vb = views.get(i);
					if (vb != null) out.add(Integer.valueOf(vb.type));
				}
			}
		} catch (Throwable ignore) {
		}
		return out;
	}

	/** ComponentBean types present in this screen — used to hide blocks of missing components. */
	private java.util.HashSet<Integer> presentComponentTypes() {
		java.util.HashSet<Integer> out = new java.util.HashSet<Integer>();
		try {
			java.util.ArrayList<ComponentBean> comps = ma.a(this.f).k(getJavaName());
			if (comps != null) {
				for (int i = 0; i < comps.size(); i++) {
					ComponentBean cb = comps.get(i);
					if (cb != null) out.add(Integer.valueOf(cb.type));
				}
			}
		} catch (Throwable ignore) {
		}
		return out;
	}
	// ── variable tools: duplicate / add many / list ──
	private void nbAddCopy(int type, String name) {
		String err = nbNameError(name);
		if (err != null) {
			android.widget.Toast.makeText(getApplicationContext(), name + ": " + err, android.widget.Toast.LENGTH_SHORT).show();
			return;
		}
		a(type, name);
	}

	private String nbNameError(String name) {
		if (!name.matches("[A-Za-z_][A-Za-z0-9_]*")) return "invalid name";
		for (String word : fc.b) if (word.equals(name)) return "reserved word";
		for (Object id : ma.a(this.f).b(this.m)) if (name.equals(id)) return "already used";
		for (android.util.Pair<Integer, String> p : ma.a(this.f).e(this.getJavaName())) if (name.equals(p.second)) return "already used";
		for (android.util.Pair<Integer, String> p : ma.a(this.f).f(this.getJavaName())) if (name.equals(p.second)) return "already used";
		return null;
	}

	public void nbDuplicateVariable() {
		final java.util.ArrayList<android.util.Pair<Integer, String>> vars = ma.a(this.f).e(this.getJavaName());
		if (vars.isEmpty()) {
			android.widget.Toast.makeText(getApplicationContext(), "No variables yet", android.widget.Toast.LENGTH_SHORT).show();
			return;
		}
		CharSequence[] items = new CharSequence[vars.size()];
		for (int i = 0; i < items.length; i++) items[i] = ev.b(vars.get(i).first.intValue()) + " " + vars.get(i).second;
		new com.google.android.material.dialog.MaterialAlertDialogBuilder(owner()).setTitle("Duplicate variable")
				.setItems(items, new android.content.DialogInterface.OnClickListener() {
					@Override public void onClick(android.content.DialogInterface d, int which) {
						String base = vars.get(which).second;
						int n = 2;
						while (nbNameError(base + n) != null && n < 100) n++;
						nbAddCopy(vars.get(which).first.intValue(), base + n);
					}
				}).show();
	}

	public void nbAddManyVariables() {
		final int[] types = {1, 4, 5, 6, 7, 2, 0, 8, 9};
		CharSequence[] names = new CharSequence[types.length];
		for (int i = 0; i < types.length; i++) names[i] = ev.b(types[i]);
		new com.google.android.material.dialog.MaterialAlertDialogBuilder(owner()).setTitle("Add many: choose type")
				.setItems(names, new android.content.DialogInterface.OnClickListener() {
					@Override public void onClick(android.content.DialogInterface d, final int which) {
						final android.widget.EditText in = new android.widget.EditText(owner());
						in.setHint("a, b, c");
						new com.google.android.material.dialog.MaterialAlertDialogBuilder(owner()).setTitle("Names (comma separated)").setView(in)
								.setNegativeButton("Cancel", null)
								.setPositiveButton("Add", new android.content.DialogInterface.OnClickListener() {
									@Override public void onClick(android.content.DialogInterface d2, int w) {
										for (String s : in.getText().toString().split(",")) {
											if (s.trim().length() > 0) nbAddCopy(types[which], s.trim());
										}
									}
								}).show();
					}
				}).show();
	}

	public void nbShowVariables() {
		StringBuilder sb = new StringBuilder();
		for (android.util.Pair<Integer, String> p : ma.a(this.f).e(this.getJavaName())) {
			int t = p.first.intValue();
			String type = t == 3 ? "HashMap<String, Object>" : ev.b(t);
			sb.append("private ").append(type).append(' ').append(p.second).append(";\n");
		}
		final String text = sb.length() == 0 ? "No variables yet" : sb.toString();
		new com.google.android.material.dialog.MaterialAlertDialogBuilder(owner()).setTitle("Variables").setMessage(text)
				.setNegativeButton("Close", null)
				.setPositiveButton("Copy", new android.content.DialogInterface.OnClickListener() {
					@Override public void onClick(android.content.DialogInterface d, int w) {
						((android.content.ClipboardManager) getSystemService(android.content.Context.CLIPBOARD_SERVICE))
								.setPrimaryClip(android.content.ClipData.newPlainText("variables", text));
					}
				}).show();
	}

	public void nbSearchBlocks() {
		final android.widget.EditText in = new android.widget.EditText(owner());
		in.setHint("e.g. file size, mile to metre");
		new com.google.android.material.dialog.MaterialAlertDialogBuilder(owner()).setTitle("Search blocks").setView(in)
				.setNegativeButton("Cancel", null)
				.setPositiveButton("Search", new android.content.DialogInterface.OnClickListener() {
					@Override public void onClick(android.content.DialogInterface d, int w) {
						String q = in.getText().toString().trim();
						if (q.length() == 0) return;
						c.a();
						if (com.nexusteam.internal.NewBlocks.search(LogicEditorBlockCallbacks.this, q) == 0) {
							android.widget.Toast.makeText(getApplicationContext(), "No block found", android.widget.Toast.LENGTH_SHORT).show();
						}
					}
				}).show();
	}

	public void nbPickConverter() {
		new com.google.android.material.dialog.MaterialAlertDialogBuilder(owner()).setTitle("Unit converters")
				.setItems(com.nexusteam.internal.NewBlocks.converterFamilies(), new android.content.DialogInterface.OnClickListener() {
					@Override public void onClick(android.content.DialogInterface d, int which) {
						c.a();
						com.nexusteam.internal.NewBlocks.showConverters(LogicEditorBlockCallbacks.this, which);
					}
				}).show();
	}

	public void nbUnusedVariables() {
		java.util.HashMap<String, java.util.ArrayList<BlockBean>> events = ma.a(this.f).l(this.getJavaName());
		StringBuilder unused = new StringBuilder();
		for (android.util.Pair<Integer, String> v : ma.a(this.f).e(this.getJavaName())) {
			java.util.regex.Pattern word = java.util.regex.Pattern.compile("\\b" + java.util.regex.Pattern.quote(v.second) + "\\b");
			boolean used = false;
			for (java.util.ArrayList<BlockBean> blocks : events.values()) {
				for (BlockBean b : blocks) {
					if ("getVar".equals(b.opCode) && v.second.equals(b.spec)) used = true;
					for (String p : b.parameters) used |= word.matcher(p).find();
				}
			}
			if (!used) unused.append(v.second).append('\n');
		}
		new com.google.android.material.dialog.MaterialAlertDialogBuilder(owner()).setTitle("Unused variables")
				.setMessage(unused.length() == 0 ? "All variables are used" : unused.toString())
				.setPositiveButton("OK", null).show();
	}

}
