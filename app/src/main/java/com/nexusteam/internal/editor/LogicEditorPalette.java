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
 * LogicEditorPalette
 * Palette block builders: built-in blocks, event specific blocks, Recycler/extra widget blocks, Sk/Swp blocks, custom blocks, variable/list palette fillers.
 * Part of the split of the original LogicEditorActivity (chain: LogicEditorBase -> LogicEditorListeners -> LogicEditorViewSelector -> LogicEditorPalette -> LogicEditorDialogs -> LogicEditorHelpers -> LogicEditorCodeToBlock -> LogicEditorBlockCallbacks -> LogicEditorTouchHandler -> LogicEditorActivity).
 */
public abstract class LogicEditorPalette extends LogicEditorViewSelector {
	/** Built-in palette block with full spec (sockets) — same path as custom blocks. */
	public  void addBuiltInBlock(String spec, String type, String opcode) {
		try {
			fo block = this.c.a(spec, type, opcode);
			if (block != null) {
				block.setTag(opcode);
				block.setClickable(true);
				block.setOnTouchListener(owner());
			}
		} catch (Exception e) {
			Log.e("BUILT_IN_BLOCK", "Failed: " + opcode + " — " + e.getMessage());
		}
	}

	/** RecyclerView + extra list/widget built-in blocks (palette only uses this; codegen in hb). */
	
	
	/** Current editor event Imports hai? */
	public  boolean isImportsEvent() {
		if (this.h != null && (this.h.equals("Imports") || this.h.contains("Imports"))) return true;
		if (this.type != null && this.type.equals("Imports")) return true;
		return false;
	}

	/** Event name normalize (placeholder strip) */
	public  String getCurrentEventName() {
		if (this.type != null && this.type.length() > 0) {
			// type often pure event name
			if (!this.type.contains("%") && !this.type.contains(" ")) return this.type;
		}
		if (this.h != null && this.h.length() > 0) {
			String e = this.h;
			// "onCustomListBind %d.position" → onCustomListBind
			int sp = e.indexOf(' ');
			if (sp > 0) e = e.substring(0, sp);
			return e;
		}
		return "";
	}

	/**
* Event-specific special blocks — sirf us event ke editor me.
* Sketchware Pro style: Menu blocks only on onCreateOptionsMenu, etc.
*/	
	public  void addEventSpecificBlocks() {
		String event = getCurrentEventName();
		if (event == null) event = "";
		
		// ── Imports ──
		if (isImportsEvent() || "Imports".equals(event)) {
			this.a("Imports", 0xFF5D4037);
			this.b(" ", "addSourceDirectly");
			this.b(" ", "customImport");
			this.b(" ", "customImport2");
			return;
		}
		
		// ── Options Menu ──
		if ("onCreateOptionsMenu".equals(event)) {
			this.a("Menu", 0xFF1565C0);
			this.b(" ", "menuInflater");
			this.b(" ", "menuAddItem");
			this.b(" ", "menuAddMenuItem");
			this.b("c", "menuAddSubmenu");
			this.b(" ", "submenuAddItem");
			return;
		}
		
		// ── Custom list bind ──
		if ("onCustomListBind".equals(event) || "onBindCustomView".equals(event)
		|| (this.h != null && (this.h.contains("onCustomListBind") || this.h.contains("onBindCustomView")))) {
			this.a("List item", 0xFF1565C0);
			this.b(" ", "setRecyclerViewLayoutParams");
			return;
		}

		// ── FragmentAdapter events (getItem / getPageTitle / getCount) ──
		// Also aliases used in some builds: onFragmentAdded, onTabAdded
		boolean isFaGetItem = "getItem".equals(event) || "onFragmentAdded".equals(event)
		|| (this.h != null && (this.h.contains("getItem") || this.h.contains("onFragmentAdded")));
		boolean isFaGetTitle = "getPageTitle".equals(event) || "onTabAdded".equals(event)
		|| (this.h != null && (this.h.contains("getPageTitle") || this.h.contains("onTabAdded")));
		boolean isFaGetCount = "getCount".equals(event)
		|| (this.h != null && this.h.contains("getCount") && !this.h.contains("getItemCount"));
		
		if (isFaGetItem || isFaGetTitle) {
			this.a("Fragment & TabLayout", 0xFF1565C0);
			if (isFaGetItem) {
				// return Fragment (selector / context)
				this.b("f", "returnFragment");
			}
			if (isFaGetTitle) {
				this.b("f", "returnTitle");
			}
			return;
		}
	}

	public  void addRecyclerAndExtraWidgetBlocks() {
		// Only emit a group when at least one matching view type exists in the layout.
		// Prevents spam of BlackLogics / Material blocks when the widget is not present.

		if (hasAnyViewType("RecyclerView")) {
			this.b(" ", "recyclerSetLayoutManager");
			this.b(" ", "recyclerSetLayoutManagerHorizontal");
			this.b(" ", "recyclerScrollToPositionWithOffset");
			this.b("d", "recyclerscrollparam");
			this.b(" ", "recyclerSetHasFixedSize");
			this.b(" ", "recyclerSetCustomViewData");
			this.b(" ", "recyclerSmoothScrollToPosition");
		}

		if (hasAnyViewType("ListView", "GridView", "ExpandableListView")) {
			this.b(" ", "listViewSetSelection");
			this.b(" ", "notifyDataSetChanged");
			this.b(" ", "refreshingList");
			this.b(" ", "ListViewAddHeader");
			this.b(" ", "ListViewAddFooter");
			this.b(" ", "listViewRemoveHeader");
			this.b(" ", "listViewRemoveFooter");
			this.b("d", "getLastVisiblePosition");
			this.b("d", "listscrollparam");
			this.b(" ", "listSetSelector");
			this.b(" ", "listSetTranscriptMode");
			this.b(" ", "listSetStackFromBottom");
			if (hasAnyViewType("GridView")) {
				this.b(" ", "gridSetNumColumns");
				this.b(" ", "gridSetCustomViewData");
				this.b(" ", "gridSetHorizontalSpacing");
				this.b(" ", "gridSetVerticalSpacing");
				this.b(" ", "gridSetColumnWidth");
				this.b(" ", "gridSetStretchMode");
			}
		}

		if (hasAnyViewType("ViewPager", "ViewPager2")) {
			this.b("d", "pagerscrollparam");
			this.b(" ", "pagerSetCustomViewData");
			this.b(" ", "pagerSetFragmentAdapter");
			this.b("d", "pagerGetOffscreenPageLimit");
			this.b(" ", "pagerSetOffscreenPageLimit");
			this.b("d", "pagerGetCurrentItem");
			this.b(" ", "pagerSetCurrentItem");
			this.b(" ", "ViewPagerNotifyOnDtatChange");
		}

		if (hasAnyViewType("TabLayout")) {
			this.b(" ", "addTab");
			this.b(" ", "setupWithViewPager");
			this.b(" ", "setInlineLabel");
			this.b(" ", "setSelectedTabIndicatorColor");
			this.b(" ", "setSelectedTabIndicatorHeight");
			this.b(" ", "setTabTextColors");
			this.b(" ", "setTabRippleColor");
		}

		if (hasAnyViewType("CardView", "MaterialCardView")) {
			this.b(" ", "setCardRadius");
			this.b(" ", "setCardElevation");
			this.b(" ", "setCardBackgroundColor");
			this.b(" ", "setUseCompatPadding");
			this.b(" ", "setPreventCornerOverlap");
		}

		if (hasAnyViewType("Switch", "SwitchMaterial", "SwitchCompat",
				"CheckBox", "MaterialCheckBox", "RadioButton", "RadioGroup", "ToggleButton")) {
			if (hasAnyViewType("CheckBox", "MaterialCheckBox")) {
				this.b("b", "checkboxIsChecked");
			}
		}

		if (hasAnyViewType("ProgressBar", "SeekBar", "RatingBar", "Slider", "MaterialSlider")) {
			if (hasAnyViewType("ProgressBar")) {
				this.b(" ", "progressBarSetIndeterminate");
			}
			if (hasAnyViewType("SeekBar")) {
				this.b(" ", "seekBarSetProgress");
				this.b("d", "seekBarGetProgress");
				this.b(" ", "seekBarSetMax");
			}
			if (hasAnyViewType("RatingBar")) {
				this.b(" ", "setRating");
				this.b("d", "getRating");
				this.b(" ", "setNumStars");
				this.b(" ", "setStepSize");
			}
		}


		if (hasAnyViewType("VideoView")) {
			this.b(" ", "videoviewStart");
			this.b(" ", "videoviewPause");
			this.b(" ", "videoviewStop");
			this.b("b", "videoviewIsPlaying");
			this.b("b", "videoviewCanPause");
			this.b("b", "videoviewCanSeekForward");
			this.b("b", "videoviewCanSeekBackward");
			this.b("d", "videoviewGetDuration");
			this.b("d", "videoviewGetCurrentPosition");
			this.b(" ", "videoviewSetVideoUri");
		}

		if (hasAnyViewType("TextInputLayout")) {
			this.b(" ", "tilSetError");
			this.b(" ", "tilSetErrorEnabled");
			this.b(" ", "tilSetCounterEnabled");
			this.b(" ", "tilSetCounterMaxLength");
			this.b("d", "tilGetCounterMaxLength");
			this.b(" ", "tilSetBoxBgColor");
			this.b(" ", "tilSetBoxStrokeColor");
			this.b(" ", "tilSetBoxBgMode");
			this.b(" ", "tilSetBoxCornerRadii");
		}

		if (hasAnyViewType("FloatingActionButton", "BottomNavigationView", "SwipeRefreshLayout")) {
			if (hasAnyViewType("FloatingActionButton")) {
				this.b(" ", "fabIcon");
				this.b(" ", "fabSize");
				this.b(" ", "fabVisibility");
			}
			if (hasAnyViewType("BottomNavigationView")) {
				this.b(" ", "bottomMenuAddItem");
			}
			if (hasAnyViewType("SwipeRefreshLayout")) {
				this.b("c", "onSwipeRefreshLayout");
				this.b(" ", "setRefreshing");
			}
		}


		if (hasAnyViewType("YouTubePlayerView")) {
			this.b(" ", "YTPVLifecycle");
			this.b("c", "YTPVSetListener");
			this.b(" ", "YTPVPlay");
			this.b(" ", "YTPVPause");
			this.b(" ", "YTPVLoadVideo");
			this.b(" ", "YTPVCueVideo");
			this.b(" ", "YTPVSeekTo");
		}


		if (hasAnyViewType("LottieAnimationView")) {
			this.b(" ", "lottieSetAnimationFromAsset");
			this.b(" ", "lottieSetAnimationFromJson");
			this.b(" ", "lottieSetAnimationFromUrl");
			this.b(" ", "lottieSetRepeatCount");
			this.b(" ", "lottieSetSpeed");
		}

		if (hasAnyViewType("BadgeView")) {
			this.b("d", "getBadgeCount");
			this.b(" ", "setBadgeNumber");
			this.b(" ", "setBadgeString");
			this.b(" ", "setBadgeBackground");
			this.b(" ", "setBadgeTextColor");
			this.b(" ", "setBadgeTextSize");
		}

		if (hasAnyViewType("BubbleLayout")) {
			this.b(" ", "setBubbleColor");
			this.b(" ", "setBubbleStrokeColor");
			this.b(" ", "setBubbleStrokeWidth");
			this.b(" ", "setBubbleCornerRadius");
			this.b(" ", "setBubbleArrowHeight");
			this.b(" ", "setBubbleArrowWidth");
			this.b(" ", "setBubbleArrowPosition");
		}

		if (hasAnyViewType("PatternLockView")) {
			this.b("s", "patternToString");
			this.b("s", "patternToMD5");
			this.b("s", "patternToSha1");
			this.b(" ", "patternSetDotCount");
			this.b(" ", "patternSetNormalStateColor");
			this.b(" ", "patternSetCorrectStateColor");
			this.b(" ", "patternSetWrongStateColor");
			this.b(" ", "patternSetViewMode");
			this.b(" ", "patternLockClear");
		}

		if (hasAnyViewType("CodeView")) {
			this.b(" ", "codeviewSetCode");
			this.b(" ", "codeviewSetTheme");
			this.b(" ", "codeviewSetLanguage");
			this.b(" ", "codeviewApply");
		}

		if (hasAnyViewType("TimePicker")) {
			this.b(" ", "timepickerSetIs24Hour");
			this.b(" ", "timepickerSetCurrentHour");
			this.b(" ", "timepickerSetCurrentMinute");
			this.b(" ", "timepickerSetHour");
			this.b(" ", "timepickerSetMinute");
		}

	}

	/**
	 * Sketchware-style type name for a ViewBean palette block.
	 * Primary: ViewBean.getViewTypeName(type)
	 * Fallback: bean.name simple class, then "View"
	 * NO ViewParser.
	 */
	private String resolveViewTypeName(ViewBean vb) {
		if (vb == null) return "View";
		String typeName = null;
		try {
			typeName = ViewBean.getViewTypeName(vb.type);
		} catch (Throwable ignore) {}
		if (typeName == null || typeName.length() == 0) {
			if (vb.name != null && vb.name.length() > 0) {
				String nm = vb.name;
				if (nm.contains(".")) nm = nm.substring(nm.lastIndexOf('.') + 1);
				typeName = nm;
			}
		}
		if (typeName == null || typeName.length() == 0) typeName = "View";
		return typeName;
	}

	public  void k() {
		ArrayList var5 = ma.a(this.f).e(this.getJavaName());
		Iterator var6 = var5.iterator();
		int var4 = 0;
		int var3 = 0;
		int var2 = 0;
		int var1 = 0;
		int tInt = 0;
		int tFloat = 0;
		int tLong = 0;
		int tChar = 0;
		int tByte = 0;
		int tShort = 0;
		
		while(var6.hasNext()) {
			Pair var8 = (Pair)var6.next();
			View var7;
			if ((Integer)var8.first == 0) {
				var7 = this.a((String)var8.second, "b", "getVar");
				var7.setTag(var8.second);
				++var4;
			} else if ((Integer)var8.first == 1) {
				var7 = this.a((String)var8.second, "d", "getVar");
				var7.setTag(var8.second);
				++var3;
			} else if ((Integer)var8.first == 2) {
				var7 = this.a((String)var8.second, "s", "getVar");
				var7.setTag(var8.second);
				++var2;
			} else if ((Integer)var8.first == 3) {
				var7 = this.a((String)var8.second, "a", et.b((Integer)var8.first), "getVar");
				var7.setTag(var8.second);
				++var1;
			} else if ((Integer)var8.first == 4) {
				var7 = this.a((String)var8.second, "d", "getVar");
				var7.setTag(var8.second);
				++tInt;
			} else if ((Integer)var8.first == 5) {
				var7 = this.a((String)var8.second, "d", "getVar");
				var7.setTag(var8.second);
				++tFloat;
			} else if ((Integer)var8.first == 6) {
				var7 = this.a((String)var8.second, "d", "getVar");
				var7.setTag(var8.second);
				++tLong;
			} else if ((Integer)var8.first == 7) {
				var7 = this.a((String)var8.second, "s", "getVar");
				var7.setTag(var8.second);
				++tChar;
			} else if ((Integer)var8.first == 8 || (Integer)var8.first == 9) {
				var7 = this.a((String)var8.second, "d", "getVar");
				var7.setTag(var8.second);
				if ((Integer)var8.first == 8) ++tByte; else ++tShort;
			}
		}
		
		if (var4 > 0) {
			this.b(" ", "setVarBoolean");
		}
		
		if (var3 > 0) {
			this.b(" ", "setVarInt");
			this.b(" ", "increaseInt");
			this.b(" ", "decreaseInt");
		}
		
		if (var2 > 0) {
			this.b(" ", "setVarString");
		}

		// naye types (int / float / long / char): set blocks sirf tab, jab us type ka variable ho
		if (tInt > 0 || tFloat > 0 || tLong > 0 || tChar > 0 || tByte > 0 || tShort > 0) {
			com.nexusteam.internal.NewBlocks.registerVarTypeSetBlocks(this.getApplicationContext());
			if (tInt > 0) { this.b(" ", "setVarInt32"); this.b(" ", "addVarInt32"); this.b(" ", "subVarInt32"); }
			if (tFloat > 0) { this.b(" ", "setVarFloat"); this.b(" ", "addVarFloat"); this.b(" ", "subVarFloat"); }
			if (tLong > 0) { this.b(" ", "setVarLong"); this.b(" ", "addVarLong"); this.b(" ", "subVarLong"); }
			if (tChar > 0) this.b(" ", "setVarChar");
			if (tByte > 0) { this.b(" ", "setVarByte"); this.b(" ", "addVarByte"); this.b(" ", "subVarByte"); }
			if (tShort > 0) { this.b(" ", "setVarShort"); this.b(" ", "addVarShort"); this.b(" ", "subVarShort"); }
		}
		
		if (var1 > 0) {
			this.b(" ", "mapCreateNew");
			this.b(" ", "mapPut");
			this.b("s", "mapGet");
			this.b("b", "mapContainKey");
			this.b(" ", "mapRemoveKey");
			this.b("d", "mapSize");
			this.b(" ", "mapClear");
			this.b("b", "mapIsEmpty");
			this.b(" ", "mapGetAllKeys");
			this.b("b", "mapContainValue");
			this.b(" ", "hashmapPutNumber");
			this.b(" ", "hashmapPutNumber2");
			this.b(" ", "hashmapPutBoolean");
			this.b(" ", "hashmapPutMap");
			this.b(" ", "hashmapPutListstr");
			this.b(" ", "hashmapPutListmap");
			this.b("d", "hashmapGetNumber");
			this.b("b", "hashmapGetBoolean");
			this.b("a", "hashmapGetMap");
			this.a("", "l", "List String", "hashmapListstr");
			this.a("", "l", "List Map", "hashmapGetListmap");
		}
		
		// ============================================================
		// Views palette — Sketchware-style (ma/lw ViewBean only)
		// Same as LogicEditorActivity.k():
		//   a(id, "v", ViewBean.getViewTypeName(type), "getVar").setTag(id)
		// No ViewParser. Save/load path = ma.a(scId).a(xmlName)
		// ============================================================
		View var11;
		ViewBean var14;

		if (isCustomListBindEvent()) {
			// onCustomListBind / onBindCustomView → item-layout widgets only
			String customViewName = resolveCustomViewLayoutName();
			this.a("Views", -11184811);

			ArrayList<ViewBean> itemBeans = loadCustomViewItemBeans(customViewName);
			if (itemBeans != null) {
				for (int vi = 0; vi < itemBeans.size(); vi++) {
					var14 = itemBeans.get(vi);
					if (var14 == null) continue;
					String vid = LogicEditorHelpers.normalizeViewId(var14.id);
					if (vid.length() == 0) vid = LogicEditorHelpers.normalizeViewId(var14.name);
					if (vid.length() == 0) continue;
					String typeName = resolveViewTypeName(var14);
					if (var14.convert != null && var14.convert.trim().length() > 0) {
						String cv = var14.convert.trim();
						if (cv.contains(".")) cv = cv.substring(cv.lastIndexOf('.') + 1);
						typeName = cv;
					}
					var11 = this.a(vid, "v", typeName, "getVar");
					var11.setTag(vid);
				}
			}
		} else {
			// Normal activity / widget event → this activity's widgets only
			this.a("Views", -11184811);

			ArrayList<ViewBean> activityBeans = loadActivityViewBeans();
			if (activityBeans != null) {
				for (int vi = 0; vi < activityBeans.size(); vi++) {
					var14 = activityBeans.get(vi);
					if (var14 == null) continue;
					String vid = LogicEditorHelpers.normalizeViewId(var14.id);
					if (vid.length() == 0) vid = LogicEditorHelpers.normalizeViewId(var14.name);
					if (vid.length() == 0) continue;
					String typeName = resolveViewTypeName(var14);
					if (var14.convert != null && var14.convert.trim().length() > 0) {
						String cv = var14.convert.trim();
						if (cv.contains(".")) cv = cv.substring(cv.lastIndexOf('.') + 1);
						typeName = cv;
					}
					var11 = this.a(vid, "v", typeName, "getVar");
					var11.setTag(vid);
				}
			}

			try {
				if (this.m != null) {
					this.m.hasActivityOption(8);
					this.m.hasActivityOption(4);
				}
			} catch (Throwable ignore) {}
		}
		
		this.a("Components", -11184811);

		// SK-only: components from lw.k(javaName) — no BlockStorage
		ArrayList<ComponentBean> defaultComps = ma.a(this.f).k(this.getJavaName());
		if (defaultComps == null) defaultComps = new ArrayList<ComponentBean>();

		for (int i = 0; i < defaultComps.size(); i++) {
			ComponentBean comp = defaultComps.get(i);
			String dispType = ComponentBean.getComponentTypeName(comp.type);
			if (dispType == null || dispType.isEmpty()) {
				dispType = (comp.typeName != null && !comp.typeName.isEmpty())
					? comp.typeName
					: ("CustomComponent_" + comp.type);
			}
			View componentView = this.a(
				comp.componentId,
				"p",
				dispType,
				"getVar"
			);
			componentView.setTag(comp.componentId);
		}
	}

	public  void k(String var1) {
		if (this.ah == null) {
			this.ah = new ArrayList();
		}
		
		Iterator var4 = ma.c(this.f).n().iterator();
		
		while(var4.hasNext()) {
			String var5 = (String)var4.next();
		}
		
		ProjectResourceBean var7 = em.f().b(var1);
		if (var7 != null) {
			boolean var3 = false;
			Iterator var6 = this.ah.iterator();
			
			boolean var2;
			while(true) {
				var2 = var3;
				if (!var6.hasNext()) {
					break;
				}
				
				ProjectResourceBean var8 = (ProjectResourceBean)var6.next();
				if (var8.resName.equals(var1)) {
					var2 = true;
					break;
				}
			}
			
			if (!var2) {
				this.ah.add(var7);
			}
			
		}
	}

	public  void l() {
		ArrayList var4 = ma.a(this.f).f(this.getJavaName());
		if (var4 == null) var4 = new ArrayList();
		java.util.HashSet shown = new java.util.HashSet();
		Iterator var7 = var4.iterator();
		int var3 = 0;
		int var2 = 0;
		int var1 = 0;
		
		while(var7.hasNext()) {
			Pair var6 = (Pair)var7.next();
			int lt = ((Integer)var6.first).intValue();
			if (lt == 1) {
				++var3;
			} else if (lt == 2) {
				++var2;
			} else {
				// 3 = List Map (and any unknown treated as map list)
				++var1;
			}
			
			View var5 = this.a((String)var6.second, "l", et.a((Integer)var6.first), "getVar");
			var5.setTag(var6.second);
			if (var6.second != null) shown.add(String.valueOf(var6.second));
		}
		
		if (var3 > 0) {
			this.b(" ", "addListInt");
			this.b(" ", "insertListInt");
			this.b("d", "getAtListInt");
			this.b("d", "indexListInt");
			this.b("b", "containListInt");
			this.b(" ", "setAtPosListnum");
		}
		
		if (var2 > 0) {
			this.b(" ", "addListStr");
			this.b(" ", "insertListStr");
			this.b("s", "getAtListStr");
			this.b("d", "indexListStr");
			this.b("b", "containListStr");
			this.b(" ", "setAtPosListstr");
		}
		
		boolean bind = isCustomListBindEvent();
		if (var1 > 0 || bind) {
			this.b(" ", "addListMap");
			this.b(" ", "insertListMap");
			this.b(" ", "setListMap");
			this.b("s", "getAtListMap");
			this.b("b", "containListMap");
			this.b(" ", "addMapToList");
			this.b(" ", "insertMapToList");
			this.b(" ", "getMapInList");
			this.b("a", "getMapAtPosListmap");
			this.b(" ", "setMapAtPosListmap");
			this.b(" ", "deleteMapFromListmap");
			
		}
		
		if (var3 > 0 || var2 > 0 || var1 > 0 || bind) {
			this.b(" ", "deleteList");
			this.b("d", "lengthList");
			this.b(" ", "clearList");
			this.b(" ", "reverseList");
			this.b(" ", "sortList");
		this.b(" ", "sortListnum");
		this.b(" ", "sortListmap");
		this.b(" ", "shuffleList");
		this.b(" ", "swapInList");
		}
		
	}

	public  void l(String var1) {
		if (this.ai == null) {
			this.ai = new ArrayList();
		}
		
		Iterator var5 = ma.c(this.f).o().iterator();
		
		while(var5.hasNext()) {
			String var4 = (String)var5.next();
		}
		
		ProjectResourceBean var8 = ej.f().b(var1);
		if (var8 != null) {
			boolean var3 = false;
			Iterator var7 = this.ai.iterator();
			
			boolean var2;
			while(true) {
				var2 = var3;
				if (!var7.hasNext()) {
					break;
				}
				
				ProjectResourceBean var6 = (ProjectResourceBean)var7.next();
				if (var6.resName.equals(var1)) {
					var2 = true;
					break;
				}
			}
			
			if (!var2) {
				this.ai.add(var8);
			}
			
		}
	}

	public  void m(String var1) {
		if (ek.f().a(var1)) {
			ProjectResourceBean var5 = ek.f().b(var1);
			StringBuilder var2 = new StringBuilder();
			var2.append(fe.w());
			var2.append(File.separator);
			var2.append("image");
			var2.append(File.separator);
			var2.append("data");
			var2.append(File.separator);
			var2.append(var5.resFullName);
			String var6 = var2.toString();
			StringBuilder var3 = new StringBuilder();
			var3.append(fe.r());
			var3.append(File.separator);
			var3.append(this.f);
			var3.append(File.separator);
			var3.append(var5.resFullName);
			String var7 = var3.toString();
			
			try {
				this.H.a(var6, var7);
				ma.c(this.f).f373a.add(var5);
			} catch (Exception var4) {
				var4.printStackTrace();
			}
			
		}
	}

	public  void n(String var1) {
		if (em.f().a(var1)) {
			ProjectResourceBean var5 = em.f().b(var1);
			StringBuilder var2 = new StringBuilder();
			var2.append(fe.w());
			var2.append(File.separator);
			var2.append("sound");
			var2.append(File.separator);
			var2.append("data");
			var2.append(File.separator);
			var2.append(var5.resFullName);
			String var6 = var2.toString();
			StringBuilder var3 = new StringBuilder();
			var3.append(fe.s());
			var3.append(File.separator);
			var3.append(this.f);
			var3.append(File.separator);
			var3.append(var5.resFullName);
			String var7 = var3.toString();
			
			try {
				this.H.a(var6, var7);
				ma.c(this.f).b.add(var5);
			} catch (Exception var4) {
				var4.printStackTrace();
			}
			
		}
	}

	public  void o(String var1) {
		if (ej.f().a(var1)) {
			ProjectResourceBean var5 = ej.f().b(var1);
			StringBuilder var2 = new StringBuilder();
			var2.append(fe.w());
			var2.append(File.separator);
			var2.append("font");
			var2.append(File.separator);
			var2.append("data");
			var2.append(File.separator);
			var2.append(var5.resFullName);
			String var6 = var2.toString();
			StringBuilder var3 = new StringBuilder();
			var3.append(fe.t());
			var3.append(File.separator);
			var3.append(this.f);
			var3.append(File.separator);
			var3.append(var5.resFullName);
			String var7 = var3.toString();
			
			try {
				this.H.a(var6, var7);
				ma.c(this.f).c.add(var5);
			} catch (Exception var4) {
				var4.printStackTrace();
			}
			
		}
	}

	public  void r() {
		ArrayList var1 = ma.a(this.f).h(this.getJavaName());
		Iterator var2 = var1.iterator();
		
		while(var2.hasNext()) {
			Pair var4 = (Pair)var2.next();
			View var3 = this.a((String)var4.second, " ", "definedFunc");
			var3.setTag(var4.second);
		}
		
	}

	public  void loadCustomBlocks(int paletteIndex, int defaultColor) {
		try {
			Log.d("CUSTOM_BLOCK", "Loading custom blocks...");
			
			BufferedReader br = new BufferedReader(new FileReader(BLOCK_PATH));
			StringBuilder sb = new StringBuilder();
			String line;
			
			while ((line = br.readLine()) != null) {
				sb.append(line);
			}
			br.close();
			
			JSONArray arr = new JSONArray(sb.toString());
			Log.d("CUSTOM_BLOCK", "Total blocks in JSON = " + arr.length());
			
			for (int i = 0; i < arr.length(); i++) {
				JSONObject obj = arr.getJSONObject(i);
				
				String code = obj.getString("code");
				String type = obj.getString("type");
				String spec = obj.getString("spec");
				String name = obj.getString("name");
				int palette = obj.getInt("palette");
				
				Log.d("CUSTOM_BLOCK", "Block Found → name=" + name + " spec=" + spec);
				
				int color = defaultColor;
				if (obj.has("color")) {
					String c = obj.getString("color");
					if (c.startsWith("#"))
					color = Color.parseColor(c);
					else
					color = Integer.parseInt(c);
				}
				
				if (palette == paletteIndex) {
					Log.d("CUSTOM_BLOCK", "Palette matched → creating block");
					
					// Use PaletteBlock's a() method to create block
					fm block = (fm) this.c.a(spec, type, code);
					
					// Set all important fields
					block.setSpec(spec);
					block.z = color;
					block.w = type;
					block.b = code;
					
					// CRITICAL: Use NEGATIVE ID to identify custom blocks
					// This will be used in fq.c() to preserve data
					int uniqueId = -2000 - i;  // Negative IDs for palette blocks
					block.setTag(uniqueId);
					
					block.setClickable(true);
					block.setOnTouchListener(owner());
					
					block.setBlockType(1);  // Palette block
					
					// Force refresh to create parameter blocks
					block.b();  // This calls fm.b() which positions all children
					
					Log.d("CUSTOM_BLOCK", "Block created successfully → id=" + uniqueId + 
					" opcode=" + block.b + " type=" + block.w + " spec=" + block.a +
					" color=" + block.z);
				}
			}
			
			// Entry point for the "used custom blocks" dialog (category 9 and above).
			try {
				View usedEntry = this.a("Used custom blocks", " ", "usedCustomBlocks");
				usedEntry.setTag("usedCustomBlocks");
				usedEntry.setOnTouchListener(null);   // no drag — it opens a dialog
				usedEntry.setClickable(true);
				usedEntry.setOnClickListener(new View.OnClickListener() {
					@Override
					public void onClick(View view) {
						try {
							showUsedCustomBlocks();
						} catch (Throwable t) {
							Log.e("CUSTOM_BLOCK", "used blocks dialog", t);
						}
					}
				});
			} catch (Throwable ignore) {}

			Log.d("CUSTOM_BLOCK", "Custom block loading finished");
			
		} catch (Exception e) {
			Log.e("CUSTOM_BLOCK", "ERROR = " + e.toString());
		}
	}

	// ===================== Sketchware Pro extra blocks (added) =====================
	/** Typed block (a / l ...) with typeName, spec resolved exactly like b(type, opcode). */
	public  View addTypedSwpBlock(String type, String typeName, String opcode) {
		String spec = "";
		try {
			spec = StringResourceManager.a().a(this.getApplicationContext(), opcode);
			if (spec == null) spec = "";
		} catch (Throwable ignore) {}
		if (spec.length() == 0) {
			try {
				if (kq.BL_PROFESSIONAL_LABELS.containsKey(opcode)) spec = kq.BL_PROFESSIONAL_LABELS.get(opcode);
			} catch (Throwable ignore) {}
		}
		if (spec == null || spec.length() == 0) spec = opcode;
		fo blk = this.c.a(spec, type, typeName, opcode);
		if (blk != null) {
			blk.setTag(opcode);
			blk.setClickable(true);
			blk.setOnTouchListener(owner());
		}
		return blk;
	}

	/** Variable palette (case 0): HashMap extra blocks */
	/**
	 * Adds every view of the current layout as a draggable reference block (same shape as the
	 * variable blocks, so it can be dragged into a block slot). Used by the Variable palette and
	 * by the View palette — before this the View palette had only widget methods, no view list.
	 */
	public  void addViewReferenceBlocks() {
		// Guard: the view list belongs to the Variable palette only. Even if an old call site
		// survives in another build, views can never leak into the View / custom palettes.
		if (this.currentPaletteIndex != 0) {
			return;
		}
		try {
			ArrayList<ViewBean> activityBeans = loadActivityViewBeans();
			if (activityBeans == null || activityBeans.isEmpty()) return;
			this.a("Views", -11184811);
			for (int vi = 0; vi < activityBeans.size(); vi++) {
				ViewBean vb = activityBeans.get(vi);
				if (vb == null) continue;
				String vid = LogicEditorHelpers.normalizeViewId(vb.id);
				if (vid.length() == 0) vid = LogicEditorHelpers.normalizeViewId(vb.name);
				if (vid.length() == 0) continue;
				String typeName = resolveViewTypeName(vb);
				if (vb.convert != null && vb.convert.trim().length() > 0) {
					String cv = vb.convert.trim();
					if (cv.contains(".")) cv = cv.substring(cv.lastIndexOf('.') + 1);
					typeName = cv;
				}
				View block = this.a(vid, "v", typeName, "getVar");
				block.setTag(vid);
			}
		} catch (Throwable t) {
			android.util.Log.e("VIEW_PALETTE", "addViewReferenceBlocks", t);
		}
	}

	public  void addNewSwpVariableBlocks() {
		// SK-Pro spam blocks removed
	}

	/** List palette (case 1) */
	public  void addNewSwpListBlocks() {
		// SK-Pro spam blocks removed
	}

	/** Control palette (case 2) */
	public  void addNewSwpControlBlocks() {
		// merged directly into the main palette (LogicEditorBlockCallbacks)
	}

	/** Operator palette (case 3) */
	public  void addNewSwpOperatorBlocks() {
		// merged directly into the main palette (LogicEditorBlockCallbacks)
	}

	/** Math palette (case 4) */
	public  void addNewSwpMathBlocks() {
		// SK-Pro spam blocks removed
	}

	/** NEW SK blocks that belong to the View palette (case 6) */
	public  void addNewSkViewBlocks() {
		// merged directly into the main palette (LogicEditorBlockCallbacks)
	}

	/** NEW SK blocks that belong to the File palette (case 5) — cleaned */
	public  void addNewSkFileBlocks() {
		// merged directly into the main palette (LogicEditorBlockCallbacks)
	}

	/** NEW SK blocks that belong to the Component palette (case 7) — only solid ones */
	public  void addNewSkComponentBlocks() {
		// merged directly into the main palette (LogicEditorBlockCallbacks)
	}

		/** NEW SK blocks that belong to the More Block palette (case 8) */
	public  void addNewSkMoreBlocks() {
		this.b("c", "CommandBlockJava");
		this.b("c", "CommandBlockXML");
	}

}
