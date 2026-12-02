package com.nexusteam.internal.editor;
import com.nexusteam.blacklogics.R;

import com.nexusteam.internal.BlockStorage;
import com.nexusteam.internal.FullStorage;
import com.nexusteam.blacklogics.editor.layout.parser.ViewParser;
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
 * LogicEditorBase
 * Fields/state, static accessors, adapter class (a), abstract method contract for the whole editor chain.
 * Part of the split of the original LogicEditorActivity (chain: LogicEditorBase -> LogicEditorListeners -> LogicEditorViewSelector -> LogicEditorPalette -> LogicEditorDialogs -> LogicEditorHelpers -> LogicEditorCodeToBlock -> LogicEditorBlockCallbacks -> LogicEditorTouchHandler -> LogicEditorActivity).
 */
public abstract class LogicEditorBase extends BaseAppCompatActivity implements fr, OnClickListener, OnTouchListener {
	public  int A;

	public  int B;

	public  int[] C = new int[2];

	public  int D = 0;

	public  Vibrator E;

	public  boolean F;

	public  kv G;

	public  kk H = new kk();

	public  int I = 0;

	public  int P = -30;

	public  ObjectAnimator Q;

	public  ObjectAnimator R;

	public  boolean S = false;

	public  boolean T = false;

	public  final Handler U = new Handler();

	public Runnable V;

	public  ObjectAnimator W;

	public  ObjectAnimator X;

	public  boolean Y = false;

	public  boolean Z = false;

	public  Toolbar a;

	public  ObjectAnimator aa;

	public  ObjectAnimator ab;

	public  boolean ac = false;

	public  boolean ad = false;

	public  ArrayList<Pair<Integer, String>> ae;

	public  ArrayList<Pair<Integer, String>> af;

	public  ArrayList<ProjectResourceBean> ag;

	public  ArrayList<ProjectResourceBean> ah;

	public  ArrayList<ProjectResourceBean> ai;

	public  PaletteSelector b;

	public  PaletteBlock c;

	public  ViewLogicEditor d;

	public  fq e;

	public  String f = "";

	public  String g = "";

	public  String h = "";

	public  String i = "";

	public  LinearLayout j;

	public  LinearLayout k;

	public  FloatingActionButton l;

	public  ProjectFileBean m;

	public  LogicTopMenu n;

	public  LogicEditorDrawer o;

	public  View p = null;

	public LogicEditorActivity.a q;

	public ArrayList<MoreBlockCollectionBean> r;

	public  ViewDummy s;

	public  float t = 0.0F;

	public  float u = 0.0F;

	public  float v = 0.0F;

	public  float w = 0.0F;

	public  boolean x = false;

	public  int[] y = new int[2];

	public  fm z;

	public  String type;

	public  String widgetId;

	public  String activityName;

	public  Complex complex;

	public  static final String BLOCK_PATH =
	"/storage/emulated/0/.blacklogics/resources/block/My Block/block.json";

	public  String id;

	public static void a(LogicEditorActivity var0, MoreBlockCollectionBean var1) {
		var0.d(var1);
	}

	public static void a(LogicEditorActivity var0, String var1) {
		var0.m(var1);
	}

	public static void a(LogicEditorActivity var0, String var1, fm var2) {
		var0.a(var1, var2);
	}

	public static boolean a(LogicEditorActivity var0) {
		return var0.T;
	}

	public static void b(LogicEditorActivity var0, MoreBlockCollectionBean var1) {
		var0.f(var1);
	}

	public static void b(LogicEditorActivity var0, String var1) {
		var0.n(var1);
	}

	public static void c(LogicEditorActivity var0, MoreBlockCollectionBean var1) {
		var0.a(var1);
	}

	public static void c(LogicEditorActivity var0, String var1) {
		var0.o(var1);
	}

	public static ArrayList e(LogicEditorActivity var0) {
		return var0.ae;
	}

	public static ArrayList f(LogicEditorActivity var0) {
		return var0.af;
	}

	public static ArrayList g(LogicEditorActivity var0) {
		return var0.ag;
	}

	public static ArrayList h(LogicEditorActivity var0) {
		return var0.ah;
	}

	public static ArrayList i(LogicEditorActivity var0) {
		return var0.ai;
	}

	public  class a extends RecyclerView.Adapter<a.aA> {
		
		int a;
		final LogicEditorActivity b;
		
		public a(LogicEditorActivity var1) {
			this.b = var1;
			this.a = -1;
		}
		
		public aA onCreateViewHolder(ViewGroup parent, int viewType) {
			View view = LayoutInflater.from(b.getBaseContext()).inflate(com.nexusteam.blacklogics.R.layout.manage_collection_popup_import_more_block_list_item, parent, false);
			return new aA(this, view);
		}
		
		public void onBindViewHolder(aA holder, int position) {
			MoreBlockCollectionBean bean = (MoreBlockCollectionBean) b.r.get(position);
			holder.b.setVisibility(bean.isSelected ? View.VISIBLE : View.GONE);
			holder.c.setText(bean.name);
			holder.d.removeAllViews();
			
			fm header = new fm(b.getBaseContext(), 0, bean.spec, " ", "definedFunc");
			holder.d.addView(header);
			
			ArrayList<String> list = kx.d(bean.spec);
			int index = 0;
			
			for (String s : list) {
				if (s.charAt(0) != '%') continue;
				
				fm block = null;
				switch (s.charAt(1)) {
					case 'b':
					block = new fm(b.getBaseContext(), index + 1, s.substring(3), "b", "getVar");
					break;
					case 'd':
					block = new fm(b.getBaseContext(), index + 1, s.substring(3), "d", "getVar");
					break;
					case 's':
					block = new fm(b.getBaseContext(), index + 1, s.substring(3), "s", "getVar");
					break;
					case 'm':
					// 🔧 FIX: same single-dot vs two-dot spec issue as onPostCreate() —
					// guard against StringIndexOutOfBoundsException on "%m.varName".
					int dot1m = s.indexOf(".");
					int dot2m = s.lastIndexOf(".");
					String var9;
					String var7;
					if (dot1m != dot2m) {
						var9 = s.substring(dot2m + 1);
						var7 = s.substring(dot1m + 1, dot2m);
					} else {
						var9 = s.substring(dot1m + 1);
						var7 = var9;
					}
					String typeName = et.b(var7);
					block = new fm(b.getBaseContext(), index + 1, var9, typeName, et.a(var7), "getVar");
					break;
				}
				
				if (block != null) {
					holder.d.addView(block);
					header.a((fo) header.c.get(index), block);
					index++;
				}
			}
			
			header.b();
		}
		
		public int getItemCount() {
			return b.r.size();
		}
		
		public class aA extends RecyclerView.ViewHolder {
			public ViewGroup a;
			public ImageView b;
			public TextView c;
			public ViewGroup d;
			final a e;
			
			public aA(a adapter, View itemView) {
				super(itemView);
				this.e = adapter;
				this.a = itemView.findViewById(com.nexusteam.blacklogics.R.id.layout_item);
				this.b = itemView.findViewById(com.nexusteam.blacklogics.R.id.img_selected);
				this.c = itemView.findViewById(com.nexusteam.blacklogics.R.id.tv_block_name);
				this.d = itemView.findViewById(com.nexusteam.blacklogics.R.id.block_area);
				this.b.setVisibility(View.GONE);
				
				this.a.setOnClickListener(new View.OnClickListener() {
					@Override
					public void onClick(View v) {
						e.a = getLayoutPosition();
						a(e.a);
					}
				});
				
				this.d.setOnClickListener(new View.OnClickListener() {
					@Override
					public void onClick(View v) {
						e.a = getLayoutPosition();
						a(e.a);
					}
				});
			}
			
			private void a(int position) {
				if (e.b.r.size() <= 0) return;
				
				for (Object o : e.b.r) {
					((MoreBlockCollectionBean) o).isSelected = false;
				}
				
				((MoreBlockCollectionBean) e.b.r.get(position)).isSelected = true;
				e.b.q.notifyDataSetChanged();
			}
		}
	}

	/** Typed self reference (all chain levels are really a LogicEditorActivity). */
	protected final LogicEditorActivity owner() {
		return (LogicEditorActivity) this;
	}

	/** Compat alias used by external helper classes (was e(String)). */
	public RadioButton createSimpleRadio(String name) {
		return e(name);
	}

	// ======================= ABSTRACT CONTRACT (implemented in the chain) =======================
	public abstract void A();
	public abstract void f(fn var1);
	public abstract void B();
	public abstract void C();
	public abstract void D();
	public abstract void E();
	public abstract View a(String var1, String var2, String var3);
	public abstract View a(String var1, String var2, String var3, String var4);
	public abstract LinearLayout a(String var1, boolean var2);
	public abstract ArrayList<BlockBean> a(ArrayList<BlockBean> var1, int var2, int var3, boolean var4);
	public abstract void a(int var1);
	public abstract void a(fn var1, String var2);
	public abstract @Deprecated void showMessage(String _s);
	public abstract void a(BlockBean var1, boolean var2);
	public abstract void a(MoreBlockCollectionBean var1);
	public abstract void a(String var1, int var2);
	public abstract void a(String var1, fm var2);
	public abstract boolean a(float var1, float var2);
	public abstract View b(String var1, String var2);
	public abstract void b(int var1);
	public abstract void b(fm var1);
	public abstract void b(MoreBlockCollectionBean var1);
	public abstract void b(boolean var1);
	public abstract boolean b(float var1, float var2);
	public abstract boolean b(BlockBean var1);
	public abstract void c(int var1);
	public abstract void c(int var1, String var2);
	public abstract void c(fm var1);
	public abstract void c(MoreBlockCollectionBean var1);
	public abstract void c(String var1, String var2);
	public abstract void c(boolean var1);
	public abstract boolean c(float var1, float var2);
	public abstract RadioButton d(String var1, String var2);
	public abstract void d(int var1, String var2);
	public abstract void d(MoreBlockCollectionBean var1);
	public abstract void d(boolean var1);
	public abstract boolean d(float var1, float var2);
	public abstract RadioButton e(String var1);
	public abstract void e(MoreBlockCollectionBean var1);
	public abstract void e(boolean var1);
	public abstract void f(MoreBlockCollectionBean var1);
	public abstract void f(String var1);
	public abstract void f(boolean var1);
	public abstract RadioButton g(String var1);
	public abstract void g();
	public abstract void g(fn var1);
	public abstract void g(boolean var1);
	public abstract RadioButton h(String var1);
	public abstract String h();
	public abstract void h(fn var1);
	public abstract void h(boolean var1);
	public abstract LinearLayout i(String var1);
	public abstract void i();
	public abstract void i(fn var1);
	public abstract void j();
	public abstract void j(String var1);
	public abstract void addBuiltInBlock(String spec, String type, String opcode);
	public abstract boolean isImportsEvent();
	public abstract String getCurrentEventName();
	public abstract void addEventSpecificBlocks();
	public abstract String resolveViewTypeForMenu(String menu);
	public abstract int componentTypeForMenu(String menuLower);
	public abstract boolean isImagePickerMenu(String menu);
	public abstract ArrayList<String> getExtraSelectorValues(String menuLower);
	public abstract ArrayList<String> resolveComponentIdsByType(int type, String typeName, ArrayList<ComponentData> storedComps);
	public abstract ArrayList<Pair<Integer, String>> loadAnyViewPairs(String[] xmlCandidates);
	public abstract boolean isExtraViewMenu(String menu);
	public abstract boolean isComponentMenuExtra(String menu);
	public abstract void addRecyclerAndExtraWidgetBlocks();
	public abstract boolean isCustomListBindEvent();
	public abstract String bindOwnerWidgetId();
	public abstract String projectDataDir();
	public abstract String readLayoutStoreXml(String entryName);
	public abstract void skipLayoutStoreNode(DataInputStream in) throws Exception;
	public abstract String extractCustomViewAttrFromXml(String xml, String ownerId);
	public abstract ArrayList<ViewBean> parseIdsFromXml(String xml);
	public abstract String resolveCustomViewLayoutName();
	public abstract ArrayList<ViewBean> loadCustomViewItemBeans(String customViewName);
	public abstract ArrayList<ViewBean> loadActivityViewBeans();
	public abstract void k();
	public abstract void k(String var1);
	public abstract void l();
	public abstract void l(String var1);
	public abstract void m(String var1);
	public abstract void n(String var1);
	public abstract void o(String var1);
	public abstract void r();
	public abstract void s();
	public abstract void t();
	public abstract void u();
	public abstract void v();
	public abstract void w();
	public abstract void x();
	public abstract void y();
	public abstract void z();
	public abstract fm a(fm var1, int var2, int var3, boolean var4);
	public abstract fm a(BlockBean var1);
	public abstract void a();
	public abstract void a(int var1, int var2);
	public abstract void a(int var1, String var2);
	public abstract void a(fm var1);
	public abstract void a(fm var1, float var2, float var3);
	public abstract void a(fn var1);
	public abstract void a(fn var1, Object var2);
	public abstract void a(fn fnVar, boolean z2);
	public abstract void a(String var1);
	public abstract void a(String var1, String var2);
	public abstract void a(boolean var1);
	public abstract void b();
	public abstract void b(int var1, String var2);
	public abstract void b(fn var1);
	public abstract void b(String var1);
	public abstract void c();
	public abstract void c(fn var1);
	public abstract void c(String var1);
	public abstract void d(fn var1);
	public abstract boolean d();
	public abstract void e(fn var1);
	public abstract boolean e();
	public abstract void f();
	public abstract String getSourceCode();
	public abstract void loadFunctionsIntoMemory();
	public abstract void readExtras(Bundle var1);
	public abstract void loadComponenetsIntoMemory();
	public abstract void saveAllVariablesToStorage();
	public abstract void loadVariablesIntoMemory();
	public abstract String getJavaName();
	public abstract String getXmlName();
	public abstract void loadCustomBlocks(int paletteIndex, int defaultColor);
	/** Dialog: used custom blocks of this project → re-add selected ones to a palette. */
	public abstract void showUsedCustomBlocks();
	public abstract void showCodeToBlockDialog();
	public abstract void insertConvertedBlocks(List blockBeans);
	public abstract View addTypedSwpBlock(String type, String typeName, String opcode);
	public abstract void addNewSwpVariableBlocks();
	public abstract void addNewSwpListBlocks();
	public abstract void addNewSwpControlBlocks();
	public abstract void addNewSwpOperatorBlocks();
	public abstract void addNewSwpMathBlocks();
	public abstract void addNewSkViewBlocks();
	public abstract void addNewSkFileBlocks();
	public abstract void addNewSkComponentBlocks();
	public abstract void addNewSkMoreBlocks();

}
