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
 * LogicEditorHelpers
 * Layout/animation helpers, undo-redo, save helpers, block (bean <-> view) utilities.
 * Part of the split of the original LogicEditorActivity (chain: LogicEditorBase -> LogicEditorListeners -> LogicEditorViewSelector -> LogicEditorPalette -> LogicEditorDialogs -> LogicEditorHelpers -> LogicEditorCodeToBlock -> LogicEditorBlockCallbacks -> LogicEditorTouchHandler -> LogicEditorActivity).
 */
public abstract class LogicEditorHelpers extends LogicEditorDialogs {
	public  void f(fn var1) {
		View var4 = ViewHelper.a(owner(), com.nexusteam.blacklogics.R.layout.color_picker_reuse);
		var4.setAnimation(AnimationUtils.loadAnimation(owner(), com.nexusteam.blacklogics.R.anim.abc_fade_in));
		int var2;
		if (var1.getArgValue() != null && var1.getArgValue().toString().length() > 0 && var1.getArgValue().toString().indexOf("0xFF") == 0) {
			var2 = Color.parseColor(var1.getArgValue().toString().replace("0xFF", "#"));
		} else {
			var2 = 0;
		}
		
		hl var3 = new hl(var4, owner(), var2, true, false);
		var3.a(new LogicEditorActivity$20(owner(), var1));
		var3.setAnimationStyle(com.nexusteam.blacklogics.R.anim.abc_fade_in);
		var3.showAtLocation(var4, 17, 0, 0);
	}

	public  void E() {
		this.r = el.f().g();
		this.q.notifyDataSetChanged();
	}

	public  View a(String var1, String var2, String var3) {
		fo var4 = this.c.a(var1, var2, var3);
		var4.setTag(var3);
		var4.setClickable(true);
		var4.setOnTouchListener(owner());
		return var4;
	}

	public  View a(String var1, String var2, String var3, String var4) {
		fo var5 = this.c.a(var1, var2, var3, var4);
		var5.setTag(var4);
		var5.setClickable(true);
		var5.setOnTouchListener(owner());
		return var5;
	}

	public  LinearLayout a(String var1, boolean var2) {
		float var3 = ViewHelper.a(owner(), 1.0F);
		LinearLayout var5 = new LinearLayout(owner());
		LayoutParams var6 = new LayoutParams(-1, (int)(60.0F * var3));
		var5.setLayoutParams(var6);
		var5.setGravity(19);
		var5.setOrientation(0);
		TextView var7 = new TextView(owner());
		var6 = new LayoutParams(0, -2);
		var6.weight = 1.0F;
		var7.setLayoutParams(var6);
		var7.setText(var1);
		var5.addView(var7);
		ImageView var14 = new ImageView(owner());
		var14.setScaleType(ScaleType.CENTER_CROP);
		int var4 = (int)(var3 * 48.0F);
		var14.setLayoutParams(new LayoutParams(var4, var4));
		if (!"NONE".equals(var1)) {
			if (var2) {
				var14.setImageResource(this.getResources().getIdentifier(var1, "drawable", this.getApplicationContext().getPackageName()));
			} else {
				Uri var11;
				if (VERSION.SDK_INT >= 24) {
					Context var15 = this.K;
					StringBuilder var8 = new StringBuilder();
					var8.append(this.getApplicationContext().getPackageName());
					var8.append(".provider");
					String var17 = var8.toString();
					String var9 = this.f;
					File var10 = new File(ma.c(var9).b(var1));
					var11 = FileProvider.getUriForFile(var15, var17, var10);
				} else {
					var11 = Uri.fromFile(new File(ma.c(this.f).b(var1)));
				}
				
				Glide.with(owner())
				.load(var11)
				.error(com.nexusteam.blacklogics.R.drawable.ic_remove_grey600_24dp)
				.into(var14);
				
				/*    RequestManager var16 = Glide.with(this);
DrawableTypeRequest var12 = var16.load(var11);
DrawableRequestBuilder var13 = var12.signature(mb.b());
var13 = var13.error(com.nexusteam.internal.R.drawable.ic_remove_grey600_24dp);
var13.into(var14);*/				
			}
			
			// Material dark/light support
			var14.setBackgroundColor(MaterialColors.getColor(var14, com.google.android.material.R.attr.colorSurfaceVariant));
		} else {
			var14.setBackgroundColor(MaterialColors.getColor(var14, com.google.android.material.R.attr.colorSurface));
		}
		
		var5.addView(var14);
		return var5;
	}

	public  ArrayList<BlockBean> a(ArrayList<BlockBean> var1, int var2, int var3, boolean var4) {
		HashMap var8 = new HashMap();
		ArrayList var9 = new ArrayList();
		Iterator var14 = var1.iterator();
		
		BlockBean var10;
		while(var14.hasNext()) {
			var10 = (BlockBean)var14.next();
			if (var10.id != null && !var10.id.equals("")) {
				var10 = var10.clone();
				var9.add(var10);
			}
		}
		
		var14 = var9.iterator();
		
		int var5;
		while(var14.hasNext()) {
			var10 = (BlockBean)var14.next();
			if (Integer.valueOf(var10.id) >= 99000000) {
				Integer var19 = Integer.valueOf(var10.id);
				fq var11 = this.e;
				var5 = var11.a++;
				var8.put(var19, var5);
			} else {
				var8.put(Integer.valueOf(var10.id), Integer.valueOf(var10.id));
			}
		}
		
		var5 = var9.size();
		
		while(true) {
			int var6 = var5 - 1;
			if (var6 < 0) {
				var14 = var9.iterator();
				
				while(var14.hasNext()) {
					var10 = (BlockBean)var14.next();
					if (var8.containsKey(Integer.valueOf(var10.id))) {
						var10.id = String.valueOf(var8.get(Integer.valueOf(var10.id)));
					} else {
						var10.id = "";
					}
					
					int var7 = var10.parameters.size();
					
					for(var5 = 0; var5 < var7; ++var5) {
						String var20 = (String)var10.parameters.get(var5);
						if (var20 != null && var20.length() > 0 && var20.charAt(0) == '@') {
							var6 = Integer.valueOf(var20.substring(1));
							if (var8.containsKey(var6)) {
								var6 = (Integer)var8.get(var6);
							} else {
								var6 = 0;
							}
							
							Integer var12 = var6;
							if (var12 >= 0) {
								ArrayList var21 = var10.parameters;
								StringBuilder var13 = new StringBuilder();
								var13.append('@');
								var13.append(String.valueOf(var12));
								var21.set(var5, var13.toString());
							} else {
								var10.parameters.set(var5, "");
							}
						}
					}
					
					if (var10.subStack1 >= 0 && var8.containsKey(var10.subStack1)) {
						var10.subStack1 = (Integer)var8.get(var10.subStack1);
					}
					
					if (var10.subStack2 >= 0 && var8.containsKey(var10.subStack2)) {
						var10.subStack2 = (Integer)var8.get(var10.subStack2);
					}
					
					if (var10.nextBlock >= 0 && var8.containsKey(var10.nextBlock)) {
						var10.nextBlock = (Integer)var8.get(var10.nextBlock);
					}
				}
				
				fm var16 = null;
				
				fm var17;
				for(var5 = 0; var5 < var9.size(); var16 = var17) {
					var10 = (BlockBean)var9.get(var5);
					var17 = var16;
					if (var10.id != null) {
						if (var10.id.equals("")) {
							var17 = var16;
						} else {
							var17 = this.a(var10);
							if (var5 == 0) {
								var16 = var17;
							}
							
							this.e.c(var17, var2, var3);
							var17.setOnTouchListener(owner());
							var17 = var16;
						}
					}
					
					++var5;
				}
				
				Iterator var18 = var9.iterator();
				
				while(var18.hasNext()) {
					var10 = (BlockBean)var18.next();
					if (var10.id != null && !var10.id.equals("")) {
						this.a(var10, false);
					}
				}
				
				if (var16 != null && var4) {
					var16.c().b();
					this.e.c();
				}
				
				return var9;
			}
			
			BlockBean var15 = (BlockBean)var9.get(var6);
			var5 = var6;
			if (!this.b(var15)) {
				var9.remove(var6);
				var8.remove(Integer.valueOf(var15.id));
				var5 = var6;
			}
		}
	}

	public  void a(int var1) {
		int var2;
		LayoutParams var3;
		android.widget.RelativeLayout.LayoutParams var4;
		if (2 == var1) {
			var2 = (int)ViewHelper.a(owner(), 320.0F);
			var3 = new LayoutParams(var2, -1);
			this.k.setLayoutParams(var3);
			var3 = new LayoutParams(-2, -2);
			var3.gravity = 81;
			var2 = (int)this.getResources().getDimension(com.nexusteam.blacklogics.R.dimen.action_button_margin);
			var3.setMargins(var2, var2, var2, var2);
			this.l.setLayoutParams(var3);
			var4 = new android.widget.RelativeLayout.LayoutParams(-2, -1);
			var4.addRule(10);
			var4.addRule(11);
			var4.topMargin = ky.g(this.K);
			this.j.setOrientation(0);
			this.j.setLayoutParams(var4);
		} else {
			var2 = (int)ViewHelper.a(owner(), 240.0F);
			var3 = new LayoutParams(-1, var2);
			this.k.setLayoutParams(var3);
			var3 = new LayoutParams(-2, -2);
			var3.gravity = 21;
			var2 = (int)this.getResources().getDimension(com.nexusteam.blacklogics.R.dimen.action_button_margin);
			var3.setMargins(var2, var2, var2, var2);
			this.l.setLayoutParams(var3);
			var4 = new android.widget.RelativeLayout.LayoutParams(-1, -2);
			var4.addRule(9);
			var4.addRule(12);
			this.j.setOrientation(1);
			this.j.setLayoutParams(var4);
		}
		
		this.b(var1);
		this.c(var1);
	}

	public @Deprecated
	 void showMessage(String _s) {
		Toast.makeText(getApplicationContext(), _s, Toast.LENGTH_SHORT).show();
	}

	public  void a(BlockBean var1, boolean var2) {
		fm var10 = this.e.c(var1.id);
		if (var10 != null) {
			var10.m = -1;
			var10.n = -1;
			var10.l = -1;
			int var5 = var1.parameters.size();
			
			// Always restore custom block metadata
			if (var1.isCustomBlock) {
				var10.isCustomBlock = true;
				var10.originalId = var1.originalId;
				var10.z = var1.color;
			}
			
			fm var18;
			for(int var4 = 0; var4 < var5; ++var4) {
				String var11 = (String)var1.parameters.get(var4);
				if (var11 != null) {
					int var3 = var11.length();
					boolean var7 = true;
					if (var3 > 0 && var11.charAt(0) == '@') {
						var3 = Integer.valueOf(var11.substring(1));
						if (var3 > 0 && var4 < var10.c.size()) {
							var18 = this.e.a(var3);
							if (var18 != null) {
								var10.a((fo)var10.c.get(var4), var18);
							}
						}
					} else if (var4 < var10.c.size() && var10.c.get(var4) instanceof fn) {
						fn var12 = (fn)var10.c.get(var4);
						String var13 = this.getJavaName();
						String var9 = getXmlName();
						String var8 = var9;
						if (this.h.equals("onBindCustomView")) {
							ViewBean var14 = ViewParser.getInstance().getViewBean(this.activityName, this.g);
							var8 = var9;
							if (var14.customView != null) {
								var8 = ProjectFileBean.getXmlName(var14.customView);
							}
						}
						
						boolean var6 = var7;
						if (var11.length() > 0) {
							var6 = var7;
							if ("m".equals(var12.w)) {
								byte var16;
								label275: {
									var9 = var12.x;
									switch(var9.hashCode()) {
										case -2004438503:
										if (var9.equals("spinner")) {
											var16 = 15;
											break label275;
										}
										break;
										case -1811660373:
										if (var9.equals("soundpool")) {
											var16 = 27;
											break label275;
										}
										break;
										case -1677313857:
										if (var9.equals("requestnetwork")) {
											var16 = 34;
											break label275;
										}
										break;
										case -1655966961:
										if (var9.equals("activity")) {
											var16 = 41;
											break label275;
										}
										break;
										case -1558241498:
										if (var9.equals("objectanimator")) {
											var16 = 28;
											break label275;
										}
										break;
										case -1421968056:
										if (var9.equals("adview")) {
											var16 = 13;
											break label275;
										}
										break;
										case -1332085432:
										if (var9.equals("dialog")) {
											var16 = 25;
											break label275;
										}
										break;
										case -1197746358:
										if (var9.equals("texttospeech")) {
											var16 = 35;
											break label275;
										}
										break;
										case -1183762788:
										if (var9.equals("intent")) {
											var16 = 20;
											break label275;
										}
										break;
										case -1002626734:
										if (var9.equals("textview")) {
											var16 = 8;
											break label275;
										}
										break;
										case -961721768:
										if (var9.equals("locationmanager")) {
											var16 = 38;
											break label275;
										}
										break;
										case -889473228:
										if (var9.equals("switch")) {
											var16 = 17;
											break label275;
										}
										break;
										case -877150592:
										if (var9.equals("imageview")) {
											var16 = 10;
											break label275;
										}
										break;
										case -823676088:
										if (var9.equals("varInt")) {
											var16 = 0;
											break label275;
										}
										break;
										case -823666294:
										if (var9.equals("varStr")) {
											var16 = 2;
											break label275;
										}
										break;
										case -563351033:
										if (var9.equals("firebase")) {
											var16 = 29;
											break label275;
										}
										break;
										case -351639837:
										if (var9.equals("calendarview")) {
											var16 = 12;
											break label275;
										}
										break;
										case -341064690:
										if (var9.equals("resource")) {
											var16 = 40;
											break label275;
										}
										break;
										case -290065014:
										if (var9.equals("speechtotext")) {
											var16 = 36;
											break label275;
										}
										break;
										case -178324674:
										if (var9.equals("calendar")) {
											var16 = 22;
											break label275;
										}
										break;
										case 3143036:
										if (var9.equals("file")) {
											var16 = 21;
											break label275;
										}
										break;
										case 3322014:
										if (var9.equals("list")) {
											var16 = 6;
											break label275;
										}
										break;
										case 3619493:
										if (var9.equals("view")) {
											var16 = 7;
											break label275;
										}
										break;
										case 62092335:
										if (var9.equals("firebaseauth")) {
											var16 = 30;
											break label275;
										}
										break;
										case 109627663:
										if (var9.equals("sound")) {
											var16 = 42;
											break label275;
										}
										break;
										case 110364485:
										if (var9.equals("timer")) {
											var16 = 23;
											break label275;
										}
										break;
										case 181944945:
										if (var9.equals("listInt")) {
											var16 = 3;
											break label275;
										}
										break;
										case 181948382:
										if (var9.equals("listMap")) {
											var16 = 5;
											break label275;
										}
										break;
										case 181954739:
										if (var9.equals("listStr")) {
											var16 = 4;
											break label275;
										}
										break;
										case 235637425:
										if (var9.equals("varBool")) {
											var16 = 1;
											break label275;
										}
										break;
										case 325741829:
										if (var9.equals("gyroscope")) {
											var16 = 32;
											break label275;
										}
										break;
										case 485199813:
										if (var9.equals("mediaplayer")) {
											var16 = 26;
											break label275;
										}
										break;
										case 690484860:
										if (var9.equals("bluetoothconnect")) {
											var16 = 37;
											break label275;
										}
										break;
										case 837734913:
										if (var9.equals("mapview")) {
											var16 = 19;
											break label275;
										}
										break;
										case 1105738265:
										if (var9.equals("vibrator")) {
											var16 = 24;
											break label275;
										}
										break;
										case 1131540166:
										if (var9.equals("progressbar")) {
											var16 = 18;
											break label275;
										}
										break;
										case 1224424441:
										if (var9.equals("webview")) {
											var16 = 16;
											break label275;
										}
										break;
										case 1234536982:
										if (var9.equals("resource_bg")) {
											var16 = 39;
											break label275;
										}
										break;
										case 1322145871:
										if (var9.equals("interstitialad")) {
											var16 = 33;
											break label275;
										}
										break;
										case 1346661443:
										if (var9.equals("listview")) {
											var16 = 14;
											break label275;
										}
										break;
										case 1536891843:
										if (var9.equals("checkbox")) {
											var16 = 9;
											break label275;
										}
										break;
										case 1719159444:
										if (var9.equals("firebasestorage")) {
											var16 = 31;
											break label275;
										}
										break;
										case 1971813019:
										if (var9.equals("seekbar")) {
											var16 = 11;
											break label275;
										}
										break;
										// naye variable types — inhein variable slot samjho, view slot nahi
										case -1278736473:
										if (var9.equals("varInt32")) {
											var16 = 0;
											break label275;
										}
										break;
										case -1281569931:
										if (var9.equals("varFloat")) {
											var16 = 0;
											break label275;
										}
										break;
										case 235935299:
										if (var9.equals("varLong")) {
											var16 = 0;
											break label275;
										}
										break;
										case 235660061:
										if (var9.equals("varChar")) {
											var16 = 2;
											break label275;
										}
									}
									
									var16 = -1;
								}
								
								Iterator var17;
								label227:
								switch(var16) {
									case 0:
									var6 = ma.a(this.f).d(var13, 1, var11);
									break;
									case 1:
									var6 = ma.a(this.f).d(var13, 0, var11);
									break;
									case 2:
									var6 = ma.a(this.f).d(var13, 2, var11);
									break;
									case 3:
									var6 = ma.a(this.f).e(var13, 1, var11);
									break;
									case 4:
									var6 = ma.a(this.f).e(var13, 2, var11);
									break;
									case 5:
									var6 = ma.a(this.f).e(var13, 3, var11);
									break;
									case 6:
									var7 = ma.a(this.f).e(var13, 1, var11);
									var6 = var7;
									if (!var7) {
										var6 = ma.a(this.f).e(var13, 2, var11);
									}
									
									var7 = var6;
									var6 = var6;
									if (!var7) {
										var6 = ma.a(this.f).e(var13, 3, var11);
									}
									break;
									case 7:
									var6 = ma.a(this.f).n(var8, var11);
									break;
									case 8:
									var6 = ma.a(this.f).o(var8, var11);
									break;
									case 9:
									var6 = ma.a(this.f).p(var8, var11);
									break;
									case 10:
									var6 = ma.a(this.f).f(var8, 6, var11);
									break;
									case 11:
									var6 = ma.a(this.f).f(var8, 14, var11);
									break;
									case 12:
									var6 = ma.a(this.f).f(var8, 15, var11);
									break;
									case 13:
									var6 = ma.a(this.f).f(var8, 17, var11);
									break;
									case 14:
									var6 = ma.a(this.f).f(var8, 9, var11);
									break;
									case 15:
									var6 = ma.a(this.f).f(var8, 10, var11);
									break;
									case 16:
									var6 = ma.a(this.f).f(var8, 7, var11);
									break;
									case 17:
									var6 = ma.a(this.f).f(var8, 13, var11);
									break;
									case 18:
									var6 = ma.a(this.f).f(var8, 8, var11);
									break;
									case 19:
									var6 = ma.a(this.f).f(var8, 18, var11);
									break;
									case 20:
									var6 = ma.a(this.f).g(var13, 1, var11);
									break;
									case 21:
									var6 = ma.a(this.f).g(var13, 2, var11);
									break;
									case 22:
									var6 = ma.a(this.f).g(var13, 3, var11);
									break;
									case 23:
									var6 = ma.a(this.f).g(var13, 5, var11);
									break;
									case 24:
									var6 = ma.a(this.f).g(var13, 4, var11);
									break;
									case 25:
									var6 = ma.a(this.f).g(var13, 7, var11);
									break;
									case 26:
									var6 = ma.a(this.f).g(var13, 8, var11);
									break;
									case 27:
									var6 = ma.a(this.f).g(var13, 9, var11);
									break;
									case 28:
									var6 = ma.a(this.f).g(var13, 10, var11);
									break;
									case 29:
									var6 = ma.a(this.f).g(var13, 6, var11);
									break;
									case 30:
									var6 = ma.a(this.f).g(var13, 12, var11);
									break;
									case 31:
									var6 = ma.a(this.f).g(var13, 14, var11);
									break;
									case 32:
									var6 = ma.a(this.f).g(var13, 11, var11);
									break;
									case 33:
									var6 = ma.a(this.f).g(var13, 13, var11);
									break;
									case 34:
									var6 = ma.a(this.f).g(var13, 17, var11);
									break;
									case 35:
									var6 = ma.a(this.f).g(var13, 18, var11);
									break;
									case 36:
									var6 = ma.a(this.f).g(var13, 19, var11);
									break;
									case 37:
									var6 = ma.a(this.f).g(var13, 20, var11);
									break;
									case 38:
									var6 = ma.a(this.f).g(var13, 21, var11);
									break;
									case 39:
									case 40:
									var17 = ma.c(this.f).m().iterator();
									var7 = false;
									
									while(true) {
										var6 = var7;
										if (!var17.hasNext()) {
											break label227;
										}
										
										var9 = (String)var17.next();
										if (var11.equals(var9)) {
											var7 = true;
										}
									}
									case 41:
									var17 = ma.b(this.f).k().iterator();
									var7 = false;
									
									while(true) {
										var6 = var7;
										if (!var17.hasNext()) {
											break label227;
										}
										
										var9 = (String)var17.next();
										var9 = var9.substring(0, var9.indexOf(".java"));
										if (var11.equals(var9)) {
											var7 = true;
										}
									}
									case 42:
									var17 = ma.c(this.f).n().iterator();
									var7 = false;
									
									while(true) {
										var6 = var7;
										if (!var17.hasNext()) {
											break label227;
										}
										
										var9 = (String)var17.next();
										if (var11.equals(var9)) {
											var7 = true;
										}
									}
									default:
									var6 = true;
								}
							}
						}
						
						// Always restore arg value when present.
						// Validation (var6) used to skip setArgValue when view not found,
						// which made view selector empty after Copy / Collection rebuild.
						if (var11.length() > 0) {
							var12.setArgValue(var11);
							var10.g();
						} else if (var6) {
							var12.setArgValue(var11);
							var10.g();
						}
					}
				}
			}
			
			if (var1.subStack1 >= 0) {
				var18 = this.e.a(var1.subStack1);
				if (var18 != null) {
					var10.d(var18);
				}
			}
			
			if (var1.subStack2 >= 0) {
				var18 = this.e.a(var1.subStack2);
				if (var18 != null) {
					var10.e(var18);
				}
			}
			
			if (var1.nextBlock >= 0) {
				fm var15 = this.e.a(var1.nextBlock);
				if (var15 != null) {
					var10.a(var15);
				}
			}
			
			var10.g();
			if (var2) {
				var10.c().b();
				this.e.c();
			}
			
		}
	}

	public  void a(MoreBlockCollectionBean var1) {
		this.b(var1);
	}

	public  void a(String var1, int var2) {
		this.c.a(var1, var2);
	}

	public  void a(String var1, fm var2) {
		ArrayList var3 = var2.getAllChildren();
		ArrayList var11 = new ArrayList();
		
		BlockBean var4;
		label53:
		for(Iterator var12 = var3.iterator(); var12.hasNext(); var11.add(var4)) {
			fm var5 = (fm)var12.next();
			var4 = new BlockBean();
			BlockBean var13 = var5.getBean();
			var4.copy(var13);
			var4.id = String.format("99%06d", Integer.valueOf(var13.id));
			if (var13.subStack1 > 0) {
				var4.subStack1 = var13.subStack1 + 99000000;
			}
			
			if (var13.subStack2 > 0) {
				var4.subStack2 = var13.subStack2 + 99000000;
			}
			
			if (var13.nextBlock > 0) {
				var4.nextBlock = var13.nextBlock + 99000000;
			}
			
			var4.parameters.clear();
			Iterator var14 = var13.parameters.iterator();
			
			while(true) {
				while(true) {
					if (!var14.hasNext()) {
						continue label53;
					}
					
					String var6 = (String)var14.next();
					if (var6.length() > 1 && var6.charAt(0) == '@') {
						var6 = String.format("99%06d", Integer.valueOf(var6.substring(1)));
						ArrayList var8 = var4.parameters;
						StringBuilder var7 = new StringBuilder();
						var7.append('@');
						var7.append(var6);
						var8.add(var7.toString());
					} else {
						var4.parameters.add(var6);
					}
				}
			}
		}
		
		try {
			ei.f().a(var1, var11, true);
			View var10 = this.o.a(var1, var11);
			var10.setOnTouchListener(owner());
		} catch (jg var9) {
			var9.printStackTrace();
		}
		
	}

	public  boolean a(float var1, float var2) {
		return this.n.a(var1, var2);
	}

	/**
	 * Add a palette block.
	 * @param var1 block type (" ", "c", "d", "b", "s", …)
	 * @param var2 opcode
	 * Spec is resolved from StringResourceManager / kq professional labels
	 * so NEW SK blocks are never blank.
	 */
	public  View b(String var1, String var2) {
		// Resolve full professional spec instead of empty string
		String spec = "";
		try {
			// 1) StringResourceManager cache (preferred)
			spec = StringResourceManager.a().a(this.getApplicationContext(), var2);
			if (spec == null) spec = "";
		} catch (Throwable ignore) {}
		// 2) kq professional map
		if (spec.length() == 0) {
			try {
				if (kq.BL_PROFESSIONAL_LABELS != null && kq.BL_PROFESSIONAL_LABELS.containsKey(var2)) {
					spec = kq.BL_PROFESSIONAL_LABELS.get(var2);
				}
			} catch (Throwable ignore) {}
		}
		// 3) Fallback: just opcode (at least something shows)
		if (spec == null || spec.length() == 0) {
			spec = var2;
		}

		fo var3 = this.c.a(spec, var1, var2);
		if (var3 != null) {
			var3.setTag(var2);
			var3.setClickable(true);
			var3.setOnTouchListener(owner());
		}
		return var3;
	}

	public  void b(int var1) {
		if (2 == var1) {
			if (this.T) {
				this.j.setTranslationX(0.0F);
				this.j.setTranslationY(0.0F);
			} else {
				this.j.setTranslationX((float)((int)ViewHelper.a(owner(), 320.0F)));
				this.j.setTranslationY(0.0F);
			}
		} else if (this.T) {
			this.j.setTranslationX(0.0F);
			this.j.setTranslationY(0.0F);
		} else {
			this.j.setTranslationX(0.0F);
			this.j.setTranslationY((float)((int)ViewHelper.a(owner(), 240.0F)));
		}
		
		if (2 == var1) {
			this.Q = ObjectAnimator.ofFloat(this.j, "TranslationX", new float[]{0.0F});
			this.R = ObjectAnimator.ofFloat(this.j, "TranslationX", new float[]{(float)((int)ViewHelper.a(owner(), 320.0F))});
		} else {
			this.Q = ObjectAnimator.ofFloat(this.j, "TranslationY", new float[]{0.0F});
			this.R = ObjectAnimator.ofFloat(this.j, "TranslationY", new float[]{(float)((int)ViewHelper.a(owner(), 240.0F))});
		}
		
		this.Q.setDuration(500L);
		this.Q.setInterpolator(new DecelerateInterpolator());
		this.R.setDuration(300L);
		this.R.setInterpolator(new DecelerateInterpolator());
		this.S = true;
	}

	public  void b(fm var1) {
		this.z = null;
		this.B = -1;
		this.A = 0;
		this.C = new int[2];
		var1.getLocationOnScreen(this.C);
		if (var1.ac != null) {
			this.z = var1.ac;
		}
		
		if (this.z != null) {
			if (this.z.l == (Integer)var1.getTag()) {
				this.A = 0;
			} else if (this.z.m == (Integer)var1.getTag()) {
				this.A = 2;
			} else if (this.z.n == (Integer)var1.getTag()) {
				this.A = 3;
			} else if (this.z.c.contains(var1)) {
				this.A = 5;
				this.B = this.z.c.indexOf(var1);
			}
			
		}
	}

	public  void b(MoreBlockCollectionBean var1) {
		String var6 = var1.spec;
		boolean var4 = var6.contains(" ");
		boolean var3 = false;
		String var5 = var6;
		if (var4) {
			var5 = var6.substring(0, var6.indexOf(32));
		}
		
		ArrayList var8 = ma.a(this.f).h(this.getJavaName());
		Iterator var9 = var8.iterator();
		
		boolean var2;
		while(true) {
			var2 = var3;
			if (!var9.hasNext()) {
				break;
			}
			
			Pair var7 = (Pair)var9.next();
			if (((String)var7.first).equals(var5)) {
				var2 = true;
				break;
			}
		}
		
		if (!var2) {
			this.d(var1);
		} else {
			this.c(var1);
		}
		
	}

	public  void b(boolean var1) {
		this.n.b(false);
		this.n.c(false);
		this.n.d(false);
		this.n.e(false);
		if (!this.Y) {
			this.u();
		}
		
		if (this.Z != var1) {
			this.Z = var1;
			this.v();
			if (var1) {
				this.W.start();
			} else {
				this.X.start();
			}
			
		}
	}

	public  boolean b(float var1, float var2) {
		return this.n.b(var1, var2);
	}

	public  boolean b(BlockBean var1) {
		String var6;
		if (var1.opCode.equals("getArg")) {
			int var2 = 0;
			
			boolean var3;
			boolean var4;
			for(var4 = false; var2 < this.e.getRoot().c.size(); var4 = var3) {
				View var7 = (View)this.e.getRoot().c.get(var2);
				var3 = var4;
				if (var7 instanceof fm) {
					var6 = var1.type;
					fm var12 = (fm)var7;
					var3 = var4;
					if (var6.equals(var12.w)) {
						var3 = var4;
						if (var1.spec.equals(var12.a)) {
							var3 = true;
						}
					}
				}
				
				++var2;
			}
			
			if (!var4) {
				return false;
			}
		}
		
		if (var1.opCode.equals("definedFunc")) {
			ArrayList var10 = ma.a(this.f).h(this.getJavaName());
			Iterator var11 = var10.iterator();
			boolean var9 = false;
			
			while(var11.hasNext()) {
				Pair var13 = (Pair)var11.next();
				if (var1.spec.equals(var13.second)) {
					var9 = true;
				}
			}
			
			if (!var9) {
				return false;
			}
		}
		
		if (var1.opCode.equals("getVar")) {
			boolean var5;
			if (var1.type.equals("v")) {
				if (!this.h.equals("onBindCustomView")) {
					int vType = ViewBean.getViewTypeByTypeName(var1.typeName);
					// Converted / custom class name → no type id. Fall back to an id check so the
					// block still shows its view instead of going invalid (blank parameter).
					var5 = vType != -1
							? ma.a(this.f).f(getXmlName(), vType, var1.spec)
							: hasViewBeanWithId(getXmlName(), var1.spec);
				} else {
					var6 = "";
					ViewBean var14 = ViewParser.getInstance().getViewBean(this.activityName, this.g);
					if (var14.customView != null) {
						var6 = ProjectFileBean.getXmlName(var14.customView);
					}
					
					int vType2 = ViewBean.getViewTypeByTypeName(var1.typeName);
					var5 = vType2 != -1
							? ma.a(this.f).f(var6, vType2, var1.spec)
							: hasViewBeanWithId(var6, var1.spec);
				}
			} else if (var1.type.equals("p")) {
				var5 = ma.a(this.f).g(this.getJavaName(), ComponentBean.getComponentTypeByTypeName(var1.typeName), var1.spec);
			} else {
				label133: {
					if (var1.type.equals("l")) {
						if (var1.typeName.equals("List Number")) {
							var5 = ma.a(this.f).e(this.getJavaName(), 1, var1.spec);
							break label133;
						}
						
						if (var1.typeName.equals("List String")) {
							var5 = ma.a(this.f).e(this.getJavaName(), 2, var1.spec);
							break label133;
						}
						
						if (var1.typeName.equals("List Map")) {
							var5 = ma.a(this.f).e(this.getJavaName(), 3, var1.spec);
							break label133;
						}
						
						if (var1.typeName.equals("List") && (ma.a(this.f).e(this.getJavaName(), 1, var1.spec) || ma.a(this.f).e(this.getJavaName(), 2, var1.spec) || ma.a(this.f).e(this.getJavaName(), 3, var1.spec))) {
							var5 = true;
							break label133;
						}
					} else {
						if (var1.type.equals("b")) {
							var5 = ma.a(this.f).d(this.getJavaName(), 0, var1.spec);
							break label133;
						}
						
						if (var1.type.equals("d")) {
							var5 = ma.a(this.f).d(this.getJavaName(), 1, var1.spec);
							break label133;
						}
						
						if (var1.type.equals("s")) {
							var5 = ma.a(this.f).d(this.getJavaName(), 2, var1.spec);
							break label133;
						}
						
						if (var1.type.equals("a")) {
							var5 = ma.a(this.f).d(this.getJavaName(), 3, var1.spec);
							break label133;
						}
					}
					
					var5 = false;
				}
			}
			
			if (!var5) {
				return false;
			}
		}
		
		if (var1.opCode.equals("viewOnClick")) {
			String var8 = this.h;
			if (!var8.equals("onBindCustomView")) {
				return false;
			}
		}
		
		return true;
	}

	public  void c(int var1) {
		boolean var5 = this.T;
		byte var3 = -1;
		LayoutParams var6;
		if (var5) {
			int var2 = this.getResources().getDisplayMetrics().widthPixels;
			int var4 = this.getResources().getDisplayMetrics().heightPixels;
			if (var2 <= var4) {
				var2 = var4;
			}
			
			if (2 == var1) {
				var2 -= (int)ViewHelper.a(owner(), 320.0F);
				var1 = var3;
			} else {
				var1 = ky.g(this.K);
				int var7 = ky.h(this.K);
				var1 = var2 - var1 - var7 - (int)ViewHelper.a(owner(), 240.0F);
				var2 = -1;
			}
			
			var6 = new LayoutParams(var2, var1);
			this.d.setLayoutParams(var6);
			this.d.requestLayout();
		} else {
			var6 = new LayoutParams(-1, -1);
			this.d.setLayoutParams(var6);
			this.d.requestLayout();
		}
		
	}

	public  void c(int var1, String var2) {
		if (this.ae == null) {
			this.ae = new ArrayList();
		}
		
		ArrayList var5 = ma.a(this.f).e(this.getJavaName());
		Iterator var6 = var5.iterator();
		
		Pair var7;
		while(var6.hasNext()) {
			var7 = (Pair)var6.next();
			if ((Integer)var7.first == var1 && ((String)var7.second).equals(var2)) {
				return;
			}
		}
		
		boolean var4 = false;
		var6 = this.ae.iterator();
		
		boolean var3;
		while(true) {
			var3 = var4;
			if (!var6.hasNext()) {
				break;
			}
			
			var7 = (Pair)var6.next();
			if ((Integer)var7.first == var1 && ((String)var7.second).equals(var2)) {
				var3 = true;
				break;
			}
		}
		
		if (!var3) {
			this.ae.add(new Pair(var1, var2));
		}
		
	}

	public  void c(String var1, String var2) {
		TextView var3 = this.c.a(var1);
		var3.setTag(var2);
		var3.setSoundEffectsEnabled(true);
		var3.setOnClickListener(owner());
	}

	public  void c(boolean var1) {
		this.n.a(var1);
	}

	public  boolean c(float var1, float var2) {
		return this.n.c(var1, var2);
	}

	/**
	 * Loose match for widgets whose stored class name differs from the type name
	 * (e.g. a CodeView added as "com.github.…CodeEditor"). Compares the simple class name.
	 */
	public static boolean viewTypeMatchesLoose(String expected, String beanClassName) {
		if (expected == null || expected.length() == 0) return true;
		if (beanClassName == null || beanClassName.length() == 0) return false;
		String e = expected.replace(" ", "").toLowerCase();
		String c = beanClassName;
		if (c.contains(".")) c = c.substring(c.lastIndexOf('.') + 1);
		c = c.replace(" ", "").toLowerCase();
		if (c.length() == 0) return false;
		if (c.equals(e) || c.contains(e) || e.contains(c)) return true;
		String ef = viewTypeFamily(e);
		String cf = viewTypeFamily(c);
		return ef != null && ef.equals(cf);
	}

	/** True when `name` is a real widget type (ViewBean table or one of the families). */
	public static boolean isKnownViewType(String name) {
		if (name == null || name.length() == 0) return false;
		try {
			if (ViewBean.getViewTypeByTypeName(name) != -1) return true;
		} catch (Throwable ignore) {}
		return viewTypeFamily(name.replace(" ", "").toLowerCase()) != null;
	}

	/** Id-only existence check, used when a block's typeName is a converted/custom class. */
	protected boolean hasViewBeanWithId(String xmlName, String id) {
		try {
			String want = normalizeViewId(id);
			if (want.length() == 0) return false;
			ArrayList<ViewBean> beans = ma.a(this.f).a(xmlName);
			if (beans == null) return false;
			for (int i = 0; i < beans.size(); i++) {
				ViewBean b = beans.get(i);
				if (b == null) continue;
				if (want.equals(normalizeViewId(b.id))) return true;
			}
		} catch (Throwable ignore) {}
		return false;
	}

	/**
	 * "@+id/button1" / "@id/button1" / "@android:id/list" -> "button1" / "list".
	 * That stripped name is the field name the generated Java uses, so logic blocks must carry it.
	 */
	public static String normalizeViewId(String raw) {
		if (raw == null) return "";
		String s = raw.trim();
		if (s.length() == 0) return "";
		if (s.startsWith("@+id/")) return s.substring(5);
		if (s.startsWith("@id/")) return s.substring(4);
		if (s.startsWith("@+android:id/")) return s.substring(13);
		if (s.startsWith("@android:id/")) return s.substring(12);
		if (s.startsWith("@+")) return s.substring(2);
		if (s.startsWith("@")) return s.substring(1);
		return s;
	}

	/**
	 * True when a block that expects `expected` can use a view whose real type is `actual`.
	 * Exact name first, then explicit families below — no substring guessing, so a
	 * RecyclerView block never lists a GridLayout and a TextView block never lists a plain View.
	 */
	public static boolean viewTypeMatches(String expected, String actual) {
		if (expected == null || expected.length() == 0) return true;
		String e = expected.replace(" ", "").toLowerCase();
		if ("view".equals(e) || "object".equals(e) || "viewgroup".equals(e) || "any".equals(e)) {
			return true;
		}
		if (actual == null || actual.length() == 0) return false;
		String a = actual.replace(" ", "").toLowerCase();
		if (e.equals(a)) return true;
		String ef = viewTypeFamily(e);
		return ef != null && ef.equals(viewTypeFamily(a));
	}

	/** Explicit widget families — one entry per type name from ViewBean.getViewTypeName(). */
	private static final String[][] FAMILIES = new String[][] {
		// text
		{"text", "TextView", "EditText", "TextInputEditText", "TextInputEditTextMaterial",
			"AutoCompleteTextView", "MultiAutoCompleteTextView", "CheckedTextView"},
		// buttons
		{"button", "Button", "MaterialButton", "ImageButton", "ToggleButton",
			"FloatingActionButton", "ExtendedFloatingActionButton", "SignInButton"},
		{"checkbox", "CheckBox", "MaterialCheckBox"},
		{"radio", "RadioButton", "RadioGroup", "MaterialRadioGroup"},
		{"switch", "Switch", "SwitchMaterial", "SwitchCompat"},
		{"chip", "Chip", "ChipGroup", "InputChip", "FilterChip", "SuggestionChip"},
		{"range", "SeekBar", "Slider", "MaterialSlider", "RatingBar"},
		{"progress", "ProgressBar", "CircularProgressIndicator", "LinearProgressIndicator"},
		{"image", "ImageView", "CircleImageView", "ShapeableImageView"},
		// collections
		{"list", "ListView", "ExpandableListView", "RecyclerView", "GridView", "Spinner", "MaterialSpinner"},
		{"scroll", "ScrollView", "HScrollView", "HorizontalScrollView", "NestedScrollView"},
		{"pager", "ViewPager", "ViewPager2", "PagerTabStrip", "TabLayout", "TabItem"},
		// containers
		{"group", "LinearLayout", "RelativeLayout", "FrameLayout", "FrameLayoutAndroidX",
			"ConstraintLayout", "ConstraintLayoutBarrier", "ConstraintLayoutFlow",
			"CoordinatorLayout", "CoordinatorLayoutMaterial", "GridLayout", "TableLayout",
			"TableRow", "AppBarLayout", "CollapsingToolbarLayout", "MotionLayout", "DrawerLayout",
			"CardView", "MaterialCardView", "MaterialToolbar", "BottomAppBar", "NavigationView",
			"SwipeRefreshLayout", "BottomNavigationView", "TextInputLayout", "AdView", "NativeAdView"},
		// content
		{"web", "WebView", "WebView2"},
		{"map", "MapView", "GoogleMapView", "OpenStreetMapView", "MapFragment", "SupportMapFragment"},
		{"datetime", "CalendarView", "MaterialCalendarView", "DatePicker", "TimePicker",
			"MaterialDatePicker", "MaterialTimePicker", "Chronometer", "AnalogClock", "DigitalClock", "TextClock"},
		{"media", "VideoView", "PlayerView", "ExoPlayerView", "YouTubePlayerView", "LottieAnimationView",
			"Lottie", "YoutubePlayerView"},
		{"code", "CodeView", "CodeEditor", "CodeEditorView", "RichTextEditor", "MarkdownView"},
		{"misc", "View", "Space", "Guideline", "MaterialDivider", "NumberPicker", "PatternLockView",
			"OTPView", "BadgeView", "SearchView", "BubbleLayout", "AdView", "NativeAdView",
			"AnimatedVectorDrawable", "StateListAnimator", "AnimatedStateListDrawable",
			"ViewStub", "Space", "TabItem", "PagerTabStrip"},
	};

	/** Family id for a (lower-cased, space-stripped) type name, or null. */
	private static String viewTypeFamily(String type) {
		if (type == null || type.length() == 0) return null;
		for (int f = 0; f < FAMILIES.length; f++) {
			String[] family = FAMILIES[f];
			for (int i = 1; i < family.length; i++) {
				if (family[i].toLowerCase().equals(type)) {
					return family[0];
				}
			}
		}
		return null;
	}

	public  RadioButton d(String var1, String var2) {
		RadioButton var4 = new RadioButton(owner());
		StringBuilder var5 = new StringBuilder();
		var5.append(var1);
		var5.append(" : ");
		var5.append(var2);
		var4.setText(var5.toString());
		var4.setTag(var2);
		float var3 = ViewHelper.a(owner(), 1.0F);
		LayoutParams var6 = new LayoutParams(-1, (int)(var3 * 40.0F));
		var4.setGravity(19);
		var4.setLayoutParams(var6);
		return var4;
	}

	public  void d(int var1, String var2) {
		if (this.af == null) {
			this.af = new ArrayList();
		}
		
		ArrayList var5 = ma.a(this.f).f(this.getJavaName());
		Iterator var6 = var5.iterator();
		
		while(var6.hasNext()) {
			Pair var7 = (Pair)var6.next();
			if ((Integer)var7.first == var1 && ((String)var7.second).equals(var2)) {
				return;
			}
		}
		
		boolean var4 = false;
		Iterator var8 = this.af.iterator();
		
		boolean var3;
		while(true) {
			var3 = var4;
			if (!var8.hasNext()) {
				break;
			}
			
			Pair var9 = (Pair)var8.next();
			if ((Integer)var9.first == var1 && ((String)var9.second).equals(var2)) {
				var3 = true;
				break;
			}
		}
		
		if (!var3) {
			this.af.add(new Pair(var1, var2));
		}
		
	}

	public  void d(MoreBlockCollectionBean var1) {
		this.ae = new ArrayList();
		this.af = new ArrayList();
		this.ag = new ArrayList();
		this.ah = new ArrayList();
		this.ai = new ArrayList();
		Iterator var7 = var1.blocks.iterator();
		
		while(var7.hasNext()) {
			BlockBean var4 = (BlockBean)var7.next();
			if (var4.opCode.equals("getVar")) {
				if (var4.type.equals("b")) {
					this.c(0, var4.spec);
				} else if (var4.type.equals("d")) {
					this.c(1, var4.spec);
				} else if (var4.type.equals("s")) {
					this.c(2, var4.spec);
				} else if (var4.type.equals("a")) {
					this.c(3, var4.spec);
				} else if (var4.type.equals("l")) {
					if (var4.typeName.equals("List Number")) {
						this.d(1, var4.spec);
					} else if (var4.typeName.equals("List String")) {
						this.d(2, var4.spec);
					} else if (var4.typeName.equals("List Map")) {
						this.d(3, var4.spec);
					}
				}
			}
			
			ArrayList var3 = var4.getParamClassInfo();
			if (var3.size() > 0) {
				for(int var2 = 0; var2 < var3.size(); ++var2) {
					hc var6 = (hc)var3.get(var2);
					String var5 = (String)var4.parameters.get(var2);
					if (var5.length() > 0 && var5.charAt(0) != '@') {
						if (var6.b("boolean.SelectBoolean")) {
							this.c(0, var5);
						} else if (var6.b("double.SelectDouble")) {
							this.c(1, var5);
						} else if (var6.b("String.SelectString")) {
							this.c(2, var5);
						} else if (var6.b("Map")) {
							this.c(3, var5);
						} else if (var6.b("ListInt")) {
							this.d(1, var5);
						} else if (var6.b("ListString")) {
							this.d(2, var5);
						} else if (var6.b("ListMap")) {
							this.d(3, var5);
						} else if (!var6.b("resource_bg") && !var6.b("resource")) {
							if (var6.b("sound")) {
								this.k(var5);
							} else if (var6.b("font")) {
								this.l(var5);
							}
						} else {
							this.j(var5);
						}
					}
				}
			}
		}
		
		if (this.ae.size() <= 0 && this.af.size() <= 0 && this.ag.size() <= 0 && this.ah.size() <= 0 && this.ai.size() <= 0) {
			this.f(var1);
		} else {
			this.e(var1);
		}
		
	}

	public  void d(boolean var1) {
		this.n.b(var1);
	}

	public  boolean d(float var1, float var2) {
		return this.n.d(var1, var2);
	}

	public  RadioButton e(String var1) {
		RadioButton var2 = new RadioButton(owner());
		var2.setText(var1);
		LayoutParams var3 = new LayoutParams(-1, -2);
		var3.topMargin = (int)ViewHelper.a(this.getApplicationContext(), 4.0F);
		var3.bottomMargin = (int)ViewHelper.a(this.getApplicationContext(), 4.0F);
		var2.setGravity(19);
		var2.setLayoutParams(var3);
		return var2;
	}

	public  void e(boolean var1) {
		this.n.c(var1);
	}

	public  void f(MoreBlockCollectionBean var1) {
		String var3 = var1.spec;
		String var2;
		if (var3.contains(" ")) {
			var2 = var3.substring(0, var3.indexOf(32));
		} else {
			var2 = var3;
		}
		
		ma.a(this.f).c(this.getJavaName(), var2, var3);
		lw var6 = ma.a(this.f);
		String var5 = this.getJavaName();
		StringBuilder var4 = new StringBuilder();
		var4.append(var2);
		var4.append("_");
		var4.append("moreBlock");
		var6.a(var5, var4.toString(), var1.blocks);
		ke.a(this.getApplicationContext(), StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.common_message_complete_save), 0).show();
		this.a(8, -7711273);
	}

	public  void f(boolean var1) {
		this.n.d(var1);
	}

	public  RadioButton g(String var1) {
		RadioButton var3 = new RadioButton(owner());
		var3.setText("");
		var3.setTag(var1);
		float var2 = ViewHelper.a(owner(), 1.0F);
		LayoutParams var4 = new LayoutParams(-2, (int)(var2 * 60.0F));
		var3.setGravity(19);
		var3.setLayoutParams(var4);
		return var3;
	}

	public  void g() {
		if (this.Q.isRunning()) {
			this.Q.cancel();
		}
		
		if (this.R.isRunning()) {
			this.R.cancel();
		}
		
	}

	public  void g(boolean var1) {
		this.n.e(var1);
	}

	public  RadioButton h(String var1) {
		RadioButton var3 = new RadioButton(owner());
		var3.setText("");
		var3.setTag(var1);
		float var2 = ViewHelper.a(owner(), 1.0F);
		LayoutParams var4 = new LayoutParams(-2, (int)(var2 * 60.0F));
		var3.setGravity(19);
		var3.setLayoutParams(var4);
		return var3;
	}

	public  String h() {
		return lu.a(this.getJavaName(), this.g, this.h);
	}

	public  void h(boolean var1) {
		if (!this.ac) {
			this.w();
		}
		
		if (this.ad != var1) {
			this.ad = var1;
			this.x();
			if (var1) {
				this.aa.start();
			} else {
				this.ab.start();
			}
			
		}
	}

	public  LinearLayout i(String var1) {
		float var2 = ViewHelper.a(owner(), 1.0F);
		LinearLayout var3 = new LinearLayout(owner());
		LayoutParams var4 = new LayoutParams(-1, (int)(var2 * 60.0F));
		var3.setLayoutParams(var4);
		var3.setGravity(19);
		var3.setOrientation(0);
		TextView var5 = new TextView(owner());
		var4 = new LayoutParams(0, -2);
		var4.weight = 1.0F;
		var5.setLayoutParams(var4);
		var5.setText(var1);
		var3.addView(var5);
		var5 = new TextView(owner());
		LayoutParams var6 = new LayoutParams(0, -2);
		var6.weight = 1.0F;
		var5.setLayoutParams(var4);
		var5.setText(StringResourceManager.a().a((Context) this, com.nexusteam.blacklogics.R.string.refactor_preview));
		if (!var1.toLowerCase().equals("default_font".toLowerCase())) {
			var5.setTypeface(Typeface.createFromFile(ma.c(this.f).c(var1)));
		} else {
			var5.setTypeface(Typeface.DEFAULT);
		}
		
		var3.addView(var5);
		return var3;
	}

	public  void i() {
		if (!this.x) {
			HistoryBlockBean var2 = lu.a(this.f).g(this.h());
			if (var2 == null) {
				this.a();
			} else {
				int var1 = var2.getActionType();
				int[] var3;
				if (var1 == 0) {
					var3 = new int[2];
					this.e.getLocationOnScreen(var3);
					this.a(var2.getAddedData(), var2.getCurrentX() + var3[0], var2.getCurrentY() + var3[1], true);
					if (var2.getCurrentParentData() != null) {
						this.a(var2.getCurrentParentData(), true);
					}
				} else if (var1 == 1) {
					BlockBean var5 = var2.getCurrentUpdateData();
					this.a(var5, true);
				} else if (var1 == 2) {
					ArrayList var6 = var2.getRemovedData();
					var1 = var6.size();
					
					while(true) {
						--var1;
						if (var1 < 0) {
							if (var2.getCurrentParentData() != null) {
								this.a(var2.getCurrentParentData(), true);
							}
							break;
						}
						
						this.e.a((BlockBean)var6.get(var1), false);
					}
				} else if (var1 == 3) {
					Iterator var7 = var2.getAfterMoveData().iterator();
					
					while(var7.hasNext()) {
						BlockBean var4 = (BlockBean)var7.next();
						this.e.a(var4, true);
					}
					
					var3 = new int[2];
					this.e.getLocationOnScreen(var3);
					this.a(var2.getAfterMoveData(), var2.getCurrentX() + var3[0], var2.getCurrentY() + var3[1], true);
					if (var2.getCurrentParentData() != null) {
						this.a(var2.getCurrentParentData(), true);
					}
					
					if (var2.getCurrentOriginalParent() != null) {
						this.a(var2.getCurrentOriginalParent(), true);
					}
				}
				
				this.a();
			}
		}
	}

	public  void j() {
		if (!this.x) {
			HistoryBlockBean var2 = lu.a(this.f).e(this.h());
			if (var2 == null) {
				this.a();
			} else {
				int var1 = var2.getActionType();
				if (var1 == 0) {
					ArrayList var3 = var2.getAddedData();
					var1 = var3.size();
					
					while(true) {
						--var1;
						if (var1 < 0) {
							if (var2.getPrevParentData() != null) {
								var2.getPrevParentData().print();
								this.a(var2.getPrevParentData(), true);
							}
							break;
						}
						
						this.e.a((BlockBean)var3.get(var1), false);
					}
				} else if (var1 == 1) {
					BlockBean var5 = var2.getPrevUpdateData();
					this.a(var5, true);
				} else {
					int[] var6;
					if (var1 == 2) {
						ArrayList var4 = var2.getRemovedData();
						var6 = new int[2];
						this.e.getLocationOnScreen(var6);
						this.a(var4, var2.getCurrentX() + var6[0], var2.getCurrentY() + var6[1], true);
						if (var2.getPrevParentData() != null) {
							this.a(var2.getPrevParentData(), true);
						}
					} else if (var1 == 3) {
						Iterator var8 = var2.getBeforeMoveData().iterator();
						
						while(var8.hasNext()) {
							BlockBean var7 = (BlockBean)var8.next();
							this.e.a(var7, true);
						}
						
						var6 = new int[2];
						this.e.getLocationOnScreen(var6);
						this.a(var2.getBeforeMoveData(), var2.getPrevX() + var6[0], var2.getPrevY() + var6[1], true);
						if (var2.getPrevParentData() != null) {
							this.a(var2.getPrevParentData(), true);
						}
						
						if (var2.getPrevOriginalParent() != null) {
							this.a(var2.getPrevOriginalParent(), true);
						}
					}
				}
				
				this.a();
			}
		}
	}

	public  void j(String var1) {
		if (this.ag == null) {
			this.ag = new ArrayList();
		}
		
		Iterator var5 = ma.c(this.f).m().iterator();
		
		while(var5.hasNext()) {
			String var4 = (String)var5.next();
			if (var4.equals(var1)) {
				return;
			}
		}
		
		ProjectResourceBean var6 = ek.f().b(var1);
		if (var6 != null) {
			boolean var3 = false;
			var5 = this.ag.iterator();
			
			boolean var2;
			while(true) {
				var2 = var3;
				if (!var5.hasNext()) {
					break;
				}
				
				ProjectResourceBean var7 = (ProjectResourceBean)var5.next();
				if (var7.resName.equals(var1)) {
					var2 = true;
					break;
				}
			}
			
			if (!var2) {
				this.ag.add(var6);
			}
			
		}
	}

	public  void s() {
		HashMap var4 = new HashMap();
		lw var7 = ma.a(this.f);
		String var5 = this.getJavaName();
		StringBuilder var6 = new StringBuilder();
		var6.append(this.g);
		var6.append("_");
		var6.append(this.h);
		ArrayList var11 = var7.l(var5, var6.toString());
		if (var11 != null) {
			if (var11.size() == 0) {
				this.a(this.T);
			}
			
			Iterator var10 = var11.iterator();
			boolean var1 = true;
			
			fm var14;
			while(var10.hasNext()) {
				BlockBean var13 = (BlockBean)var10.next();
				if (this.h.equals("onTextChanged") && var13.opCode.equals("getArg") && var13.spec.equals("text")) {
					var13.spec = "charSeq";
				}
				
				var14 = this.a(var13);
				if (var13.isCustomBlock) {
					var14.z = var13.color;
					var14.isCustomBlock = true;
					var14.originalId = var13.originalId;
					var14.setSpec(var13.spec);
				}
				var4.put((Integer)var14.getTag(), var14);
				this.e.a = Math.max(this.e.a, (Integer)var14.getTag() + 1);
				this.e.c(var14, 0, 0);
				var14.setOnTouchListener(owner());
				if (var1) {
					this.e.getRoot().a(var14);
					var1 = false;
				}
			}
			
			var10 = var11.iterator();
			
			while(true) {
				BlockBean var12;
				do {
					if (!var10.hasNext()) {
						this.e.getRoot().b();
						this.e.c();
						return;
					}
					
					var12 = (BlockBean)var10.next();
					var14 = (fm)var4.get(Integer.valueOf(var12.id));
				} while(var14 == null);
				
				fm var8;
				if (var12.subStack1 >= 0) {
					var8 = (fm)var4.get(var12.subStack1);
					if (var8 != null) {
						var14.d(var8);
					}
				}
				
				if (var12.subStack2 >= 0) {
					var8 = (fm)var4.get(var12.subStack2);
					if (var8 != null) {
						var14.e(var8);
					}
				}
				
				if (var12.nextBlock >= 0) {
					var8 = (fm)var4.get(var12.nextBlock);
					if (var8 != null) {
						var14.a(var8);
					}
				}
				
				int var2 = var12.parameters.size();
				
				for(int var9 = 0; var9 < var2; ++var9) {
					String var15 = (String)var12.parameters.get(var9);
					if (var15 != null && var15.length() > 0) {
						if (var15.charAt(0) == '@') {
							int var3 = Integer.valueOf(var15.substring(1));
							var8 = (fm)var4.get(var3);
							if (var8 != null) {
								var14.a((fo)var14.c.get(var9), var8);
							}
						} else {
							((fn)var14.c.get(var9)).setArgValue(var15);
							var14.g();
						}
					}
				}
			}
		}
	}

	public void t() {
		ArrayList blocks = this.e.getBlocks();
		lw cache = ma.a(this.f);
		String javaName = this.getJavaName();
		String eventKey = (this.g != null ? this.g : "") + "_" + (this.h != null ? this.h : "");

		// 1) SK-native block persist
		if (javaName != null && blocks != null) {
			cache.a(javaName, eventKey, blocks);
		}

		// 2) Disk: only view + logic under data/<sc_id>/
		try {
			ma.a(this.f).d();
		} catch (Throwable t) {
			t.printStackTrace();
		}

		// 3) Imports special case (build-time source only — not block persistence)
		if ("Imports".equals(h)) {
			try {
				ProjectLogicRepository.setImports(activityName, getSourceCode());
			} catch (Throwable ignore) {}
			return;
		}

		// 4) Optional debug dump (does not affect storage)
		try {
			String sourceCode = getSourceCode();
			FileUtil.writeFile(
				FileUtil.getExternalStorageDir().concat("code/code.txt"),
				sourceCode != null ? sourceCode : ""
			);
		} catch (Throwable ignore) {}
	}

	public  void u() {
		this.W = ObjectAnimator.ofFloat(this.n, "TranslationY", new float[]{0.0F});
		this.W.setDuration(500L);
		this.W.setInterpolator(new DecelerateInterpolator());
		this.X = ObjectAnimator.ofFloat(this.n, "TranslationY", new float[]{(float)(this.n.getHeight() * -1)});
		this.X.setDuration(300L);
		this.X.setInterpolator(new DecelerateInterpolator());
		this.Y = true;
	}

	public  void v() {
		if (this.W.isRunning()) {
			this.W.cancel();
		}
		
		if (this.X.isRunning()) {
			this.X.cancel();
		}
		
	}

	public  void w() {
		this.aa = ObjectAnimator.ofFloat(this.o, "TranslationX", new float[]{0.0F});
		this.aa.setDuration(500L);
		this.aa.setInterpolator(new DecelerateInterpolator());
		this.ab = ObjectAnimator.ofFloat(this.o, "TranslationX", new float[]{(float)this.o.getHeight()});
		this.ab.setDuration(300L);
		this.ab.setInterpolator(new DecelerateInterpolator());
		this.ac = true;
	}

	public  void x() {
		if (this.aa.isRunning()) {
			this.aa.cancel();
		}
		
		if (this.ab.isRunning()) {
			this.ab.cancel();
		}
		
	}

	public  void y() {
		ArrayList var1 = ei.f().g();
		this.o.a();
		Iterator var3 = var1.iterator();
		
		while(var3.hasNext()) {
			BlockCollectionBean var2 = (BlockCollectionBean)var3.next();
			View var4 = this.o.a(var2.name, var2.blocks);
			var4.setOnTouchListener(owner());
		}
		
	}
}
