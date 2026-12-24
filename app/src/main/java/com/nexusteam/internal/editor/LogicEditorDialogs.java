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
 * LogicEditorDialogs
 * Every CustomAlertDialog based popup (add/remove variable, list, more block, selectors).
 * Part of the split of the original LogicEditorActivity (chain: LogicEditorBase -> LogicEditorListeners -> LogicEditorViewSelector -> LogicEditorPalette -> LogicEditorDialogs -> LogicEditorHelpers -> LogicEditorCodeToBlock -> LogicEditorBlockCallbacks -> LogicEditorTouchHandler -> LogicEditorActivity).
 */
public abstract class LogicEditorDialogs extends LogicEditorPalette {
	public  void A() {
		CustomAlertDialog var3 = new CustomAlertDialog(owner());
		var3.a(StringResourceManager.a().a(this.getApplicationContext(), 
		com.nexusteam.blacklogics.R.string.logic_editor_title_remove_variable));
		var3.a(com.nexusteam.blacklogics.R.drawable.delete_96);
		
		View var2 = ViewHelper.a(owner(), com.nexusteam.blacklogics.R.layout.property_popup_selector_single);
		ViewGroup var1 = (ViewGroup)var2.findViewById(com.nexusteam.blacklogics.R.id.rg_content);
		
		
		ArrayList<Pair<Integer, String>> var4 = ma.a(this.f).e(this.getJavaName());
		Iterator var7 = var4.iterator();
		
		while(var7.hasNext()) {
			Pair var5 = (Pair)var7.next();
			RadioButton var6 = this.e((String)var5.second);
			var6.setTag(var5.first);  // type set kiya (0,1,2,3)
			var1.addView(var6);
		}
		
		
		ArrayList<Pair<Integer, String>> listVars = ma.a(this.f).f(this.getJavaName());
		Iterator listIter = listVars.iterator();
		
		while(listIter.hasNext()) {
			Pair var5 = (Pair)listIter.next();
			RadioButton var6 = this.e((String)var5.second);
			
			var6.setTag((Integer)var5.first + 100);  
			var1.addView(var6);
		}
		
		var3.a(var2);
		
		var3.a(StringResourceManager.a().a(this.getApplicationContext(), 
		com.nexusteam.blacklogics.R.string.common_word_remove), 
		new LogicEditorActivity$46(owner(), var1, var3));  // Naya listener $46
		var3.b(StringResourceManager.a().a(this.getApplicationContext(), 
		com.nexusteam.blacklogics.R.string.common_word_cancel), 
		new LogicEditorActivity$2(owner(), var3));
		var3.show();
	}

	public  void B() {
		CustomAlertDialog var2 = new CustomAlertDialog(owner());
		var2.a(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.logic_editor_title_add_new_list));
		var2.a(com.nexusteam.blacklogics.R.drawable.add_96_blue);
		View var1 = ViewHelper.a(owner(), com.nexusteam.blacklogics.R.layout.logic_popup_add_list);
		RadioGroup var4 = (RadioGroup)var1.findViewById(com.nexusteam.blacklogics.R.id.rg_type);
		EditText var3 = (EditText)var1.findViewById(com.nexusteam.blacklogics.R.id.ed_input);
		((TextInputLayout)var1.findViewById(com.nexusteam.blacklogics.R.id.ti_input)).setHint(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.logic_editor_hint_enter_variable_name));
		((TextView)var1.findViewById(com.nexusteam.blacklogics.R.id.rb_int)).setText(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.logic_variable_type_number));
		((TextView)var1.findViewById(com.nexusteam.blacklogics.R.id.rb_string)).setText(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.logic_variable_type_string));
		((TextView)var1.findViewById(com.nexusteam.blacklogics.R.id.rb_map)).setText(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.logic_variable_type_map));
		Context var5 = this.K;
		TextInputLayout var7 = (TextInputLayout)var1.findViewById(com.nexusteam.blacklogics.R.id.ti_input);
		String[] var6 = fc.b;
		lr var8 = new lr(var5, var7, var6, fc.c(), ma.a(this.f).b(this.m));
		var3.setPrivateImeOptions("defaultInputmode=english;");
		var2.a(var1);
		var2.a(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.common_word_add), new LogicEditorActivity$3(owner(), var8, var4, var3, var2));
		var2.b(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.common_word_cancel), new LogicEditorActivity$4(owner(), var3, var2));
		var2.show();
	}

	public  void C() {
		CustomAlertDialog var2 = new CustomAlertDialog(owner());
		var2.a(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.logic_editor_title_remove_list));
		var2.a(com.nexusteam.blacklogics.R.drawable.delete_96);
		View var1 = ViewHelper.a(owner(), com.nexusteam.blacklogics.R.layout.property_popup_selector_single);
		ViewGroup var3 = (ViewGroup)var1.findViewById(com.nexusteam.blacklogics.R.id.rg_content);
		new ArrayList();
		ArrayList var4 = ma.a(this.f).f(this.getJavaName());
		Iterator var6 = var4.iterator();
		
		while(var6.hasNext()) {
			Pair var5 = (Pair)var6.next();
			RadioButton var7 = this.e((String)var5.second);
			var3.addView(var7);
		}
		
		var2.a(var1);
		var2.a(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.common_word_remove), new LogicEditorActivity$5(owner(), var3, var2));
		var2.b(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.common_word_cancel), new LogicEditorActivity$6(owner(), var2));
		var2.show();
	}

	public  void D() {
		CustomAlertDialog var4 = new CustomAlertDialog(owner());
		var4.a(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.logic_more_block_title_select_more_block));
		var4.a(com.nexusteam.blacklogics.R.drawable.more_block_96dp);
		View var1 = ViewHelper.a(this.getBaseContext(), com.nexusteam.blacklogics.R.layout.manage_collection_popup_import_more_block);
		RecyclerView var3 = (RecyclerView)var1.findViewById(com.nexusteam.blacklogics.R.id.list);
		var3.setHasFixedSize(true);
		LinearLayoutManager var2 = new LinearLayoutManager(this.getBaseContext());
		var3.setLayoutManager(var2);
		this.q = new LogicEditorActivity.a(owner());
		var3.setAdapter(this.q);
		this.E();
		var4.a(var1);
		var4.a(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.common_word_select), new LogicEditorActivity$39(owner(), var4));
		var4.b(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.common_word_cancel), new LogicEditorActivity$40(owner(), var4));
		var4.show();
	}

	public  void a(fn var1, String var2) {
		CustomAlertDialog var3 = new CustomAlertDialog(owner());
		if (var2.equals("property_image")) {
			var3.a(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.logic_editor_title_select_image));
		} else if (var2.equals("property_background_resource")) {
			var3.a(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.logic_editor_title_select_image_background));
		}
		
		var3.a(com.nexusteam.blacklogics.R.drawable.ic_picture_48dp);
		View var5 = ViewHelper.a(owner(), com.nexusteam.blacklogics.R.layout.property_popup_selector_color);
		RadioGroup var4 = (RadioGroup)var5.findViewById(com.nexusteam.blacklogics.R.id.rg);
		LinearLayout var6 = (LinearLayout)var5.findViewById(com.nexusteam.blacklogics.R.id.content);
		ArrayList var7 = ma.c(this.f).m();
		if (ff.a(this.f) || ff.b(this.f)) {
			if ("property_image" == var2) {
				var7.add(0, "default_image");
			} else if ("property_background_resource" == var2) {
				var7.add(0, "NONE");
			}
		}
		
		Iterator var11 = var7.iterator();
		
		while(var11.hasNext()) {
			String var8 = (String)var11.next();
			RadioButton var9 = this.g(var8);
			var4.addView(var9);
			if (var8.equals(var1.getArgValue())) {
				var9.setChecked(true);
			}
			
			LinearLayout var10;
			if (!ff.a(this.f) && !ff.b(this.f)) {
				var10 = this.a(var8, true);
			} else if (!var8.equals("default_image") && !"NONE".equals(var8)) {
				var10 = this.a(var8, false);
			} else {
				var10 = this.a(var8, true);
			}
			
			var10.setOnClickListener(new LogicEditorActivity$21(owner(), var6, var4));
			var6.addView(var10);
		}
		
		var3.a(var5);
		var3.a(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.common_word_save), new LogicEditorActivity$22(owner(), var4, var1, var3));
		var3.b(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.common_word_cancel), new LogicEditorActivity$24(owner(), var3));
		var3.show();
	}

	public  void c(fm var1) {
		CustomAlertDialog var2 = new CustomAlertDialog(owner());
		var2.a(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.logic_block_favorites_save_title));
		var2.a(com.nexusteam.blacklogics.R.drawable.ic_bookmark_red_48dp);
		View var3 = ViewHelper.a(owner(), com.nexusteam.blacklogics.R.layout.property_popup_save_to_favorite);
		((TextView)var3.findViewById(com.nexusteam.blacklogics.R.id.tv_favorites_guide)).setText(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.logic_block_favorites_save_guide));
		EditText var4 = (EditText)var3.findViewById(com.nexusteam.blacklogics.R.id.ed_input);
		var4.setPrivateImeOptions("defaultInputmode=english;");
		var4.setLines(1);
		var4.setInputType(524289);
		var4.setImeOptions(6);
		lf var5 = new lf(owner(), (TextInputLayout)var3.findViewById(com.nexusteam.blacklogics.R.id.ti_input), ei.f().h());
		var2.a(var3);
		var2.a(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.common_word_save), new LogicEditorActivity$41(owner(), var5, var4, var1, var2));
		var2.b(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.common_word_cancel), new LogicEditorActivity$42(owner(), var4, var2));
		var2.show();
	}

	public  void c(MoreBlockCollectionBean var1) {
		CustomAlertDialog var3 = new CustomAlertDialog(owner());
		var3.a(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.logic_more_block_title_change_block_name));
		var3.a(com.nexusteam.blacklogics.R.drawable.more_block_96dp);
		View var2 = ViewHelper.a(this.getBaseContext(), com.nexusteam.blacklogics.R.layout.property_popup_save_to_favorite);
		((TextView)var2.findViewById(com.nexusteam.blacklogics.R.id.tv_favorites_guide)).setText(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.logic_more_block_desc_change_block_name));
		EditText var4 = (EditText)var2.findViewById(com.nexusteam.blacklogics.R.id.ed_input);
		var4.setPrivateImeOptions("defaultInputmode=english;");
		var4.setLines(1);
		var4.setInputType(524289);
		var4.setImeOptions(6);
		lr var5 = new lr(this.getBaseContext(), (TextInputLayout)var2.findViewById(com.nexusteam.blacklogics.R.id.ti_input), fc.b, fc.c(), ma.a(this.f).b(this.m));
		var3.a(var2);
		var3.a(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.common_word_save), new LogicEditorActivity$35(owner(), var5, var1, var4, var3));
		var3.b(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.common_word_cancel), new LogicEditorActivity$36(owner(), var4, var3));
		var3.show();
	}

	public  void e(MoreBlockCollectionBean var1) {
		CustomAlertDialog var2 = new CustomAlertDialog(owner());
		var2.a(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.logic_more_block_title_add_variable_resource));
		var2.a(com.nexusteam.blacklogics.R.drawable.break_warning_96_red);
		var2.b(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.logic_more_block_desc_add_variable_resource));
		var2.a(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.common_word_continue), new LogicEditorActivity$37(owner(), var1, var2));
		var2.b(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.common_word_cancel), new LogicEditorActivity$38(owner(), var2));
		var2.show();
	}

	public  void f(String var1) {
		CustomAlertDialog var2 = new CustomAlertDialog(owner());
		var2.a(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.logic_block_favorites_delete_title));
		var2.a(com.nexusteam.blacklogics.R.drawable.high_priority_96_red);
		var2.b(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.logic_block_favorites_delete_message));
		var2.a(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.common_word_delete), new LogicEditorActivity$7(owner(), var1, var2));
		var2.b(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.common_word_cancel), new LogicEditorActivity$8(owner(), var2));
		var2.show();
	}

	public  void g(fn var1) {
		CustomAlertDialog var3 = new CustomAlertDialog(owner());
		var3.a(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.logic_editor_title_select_sound));
		var3.a(com.nexusteam.blacklogics.R.drawable.music_48);
		View var4 = ViewHelper.a(owner(), com.nexusteam.blacklogics.R.layout.property_popup_selector_single);
		RadioGroup var5 = (RadioGroup)var4.findViewById(com.nexusteam.blacklogics.R.id.rg_content);
		SoundPool var10;
		if (VERSION.SDK_INT >= 21) {
			Builder var2 = new Builder();
			var2.setUsage(1);
			var2.setContentType(2);
			AudioAttributes var9 = var2.build();
			android.media.SoundPool.Builder var6 = new android.media.SoundPool.Builder();
			var6.setMaxStreams(1);
			var6.setAudioAttributes(var9);
			var10 = var6.build();
		} else {
			var10 = new SoundPool(1, 3, 0);
		}
		
		var10.setOnLoadCompleteListener(new LogicEditorActivity$25(owner()));
		ArrayList var11 = ma.c(this.f).n();
		
		RadioButton var8;
		for(Iterator var7 = var11.iterator(); var7.hasNext(); var8.setOnClickListener(new LogicEditorActivity$26(owner(), var10))) {
			String var12 = (String)var7.next();
			var8 = this.e(var12);
			var5.addView(var8);
			if (var12.equals(var1.getArgValue())) {
				var8.setChecked(true);
			}
		}
		
		var3.a(var4);
		var3.a(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.common_word_select), new LogicEditorActivity$27(owner(), var5, var1, var3));
		var3.b(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.common_word_cancel), new LogicEditorActivity$28(owner(), var3));
		var3.show();
	}

	public  void h(fn var1) {
		CustomAlertDialog var3 = new CustomAlertDialog(owner());
		var3.a(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.logic_editor_title_select_font));
		var3.a(com.nexusteam.blacklogics.R.drawable.abc_96_color);
		View var5 = ViewHelper.a(owner(), com.nexusteam.blacklogics.R.layout.property_popup_selector_color);
		RadioGroup var2 = (RadioGroup)var5.findViewById(com.nexusteam.blacklogics.R.id.rg);
		LinearLayout var4 = (LinearLayout)var5.findViewById(com.nexusteam.blacklogics.R.id.content);
		ArrayList var6 = ma.c(this.f).o();
		if (ff.a(this.f) || ff.b(this.f)) {
			var6.add(0, "default_font");
		}
		
		Iterator var9 = var6.iterator();
		
		while(var9.hasNext()) {
			String var7 = (String)var9.next();
			RadioButton var8 = this.h(var7);
			var2.addView(var8);
			if (var7.equals(var1.getArgValue())) {
				var8.setChecked(true);
			}
			
			LinearLayout var10 = this.i(var7);
			var10.setOnClickListener(new LogicEditorActivity$29(owner(), var4, var2));
			var4.addView(var10);
		}
		
		var3.a(var5);
		var3.a(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.common_word_select), new LogicEditorActivity$30(owner(), var2, var1, var3));
		var3.b(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.common_word_cancel), new LogicEditorActivity$31(owner(), var3));
		var3.show();
	}

	public  void i(fn var1) {
		CustomAlertDialog var4 = new CustomAlertDialog(owner());
		var4.a(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.logic_editor_title_select_typeface));
		var4.a(com.nexusteam.blacklogics.R.drawable.abc_96_color);
		View var5 = ViewHelper.a(owner(), com.nexusteam.blacklogics.R.layout.property_popup_selector_single);
		RadioGroup var7 = (RadioGroup)var5.findViewById(com.nexusteam.blacklogics.R.id.rg_content);
		Pair[] var6 = fa.a("property_text_style");
		int var3 = var6.length;
		
		for(int var2 = 0; var2 < var3; ++var2) {
			Pair var8 = var6[var2];
			RadioButton var9 = this.e((String)var8.second);
			var7.addView(var9);
			if (((String)var8.second).equals(var1.getArgValue())) {
				var9.setChecked(true);
			}
		}
		
		var4.a(var5);
		var4.a(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.common_word_save), new LogicEditorActivity$32(owner(), var7, var1, var4));
		var4.b(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.common_word_cancel), new LogicEditorActivity$33(owner(), var4));
		var4.show();
	}

	/**
	 * "Custom variable" button ka dialog: naam + type + value. Implemented by
	 * {@link LogicEditorBlockCallbacks}, kyunki variable add karne ka rasta wahan hai.
	 */
	public abstract void nbCustomVariableDialog();

	public  void z() {
		CustomAlertDialog var4 = new CustomAlertDialog(owner());
		var4.a(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.logic_editor_title_add_new_variable));
		var4.a(com.nexusteam.blacklogics.R.drawable.add_96_blue);
		View var1 = ViewHelper.a(owner(), com.nexusteam.blacklogics.R.layout.logic_popup_add_variable);
		RadioGroup var3 = (RadioGroup)var1.findViewById(com.nexusteam.blacklogics.R.id.rg_type);
		EditText var2 = (EditText)var1.findViewById(com.nexusteam.blacklogics.R.id.ed_input);
		((TextInputLayout)var1.findViewById(com.nexusteam.blacklogics.R.id.ti_input)).setHint(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.logic_editor_hint_enter_variable_name));
		var2.setPrivateImeOptions("defaultInputmode=english;");
		((TextView)var1.findViewById(com.nexusteam.blacklogics.R.id.rb_boolean)).setText(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.logic_variable_type_boolean));
		((TextView)var1.findViewById(com.nexusteam.blacklogics.R.id.rb_int)).setText(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.logic_variable_type_number));
		((TextView)var1.findViewById(com.nexusteam.blacklogics.R.id.rb_string)).setText(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.logic_variable_type_string));
		((TextView)var1.findViewById(com.nexusteam.blacklogics.R.id.rb_map)).setText(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.logic_variable_type_map));
		((TextView)var1.findViewById(com.nexusteam.blacklogics.R.id.rb_int32)).setText(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.logic_variable_type_int));
		((TextView)var1.findViewById(com.nexusteam.blacklogics.R.id.rb_float)).setText(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.logic_variable_type_float));
		((TextView)var1.findViewById(com.nexusteam.blacklogics.R.id.rb_long)).setText(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.logic_variable_type_long));
		((TextView)var1.findViewById(com.nexusteam.blacklogics.R.id.rb_char)).setText(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.logic_variable_type_char));
		((TextView)var1.findViewById(com.nexusteam.blacklogics.R.id.rb_byte)).setText(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.logic_variable_type_byte));
		((TextView)var1.findViewById(com.nexusteam.blacklogics.R.id.rb_short)).setText(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.logic_variable_type_short));
		final CustomAlertDialog var4f = var4;
		var1.findViewById(com.nexusteam.blacklogics.R.id.btn_custom_variable).setOnClickListener(new View.OnClickListener() {
			@Override public void onClick(View view) {
				var4f.dismiss();
				nbCustomVariableDialog();
			}
		});
		Context var5 = this.getApplicationContext();
		TextInputLayout var6 = (TextInputLayout)var1.findViewById(com.nexusteam.blacklogics.R.id.ti_input);
		String[] var7 = fc.b;
		lr var8 = new lr(var5, var6, var7, fc.c(), ma.a(this.f).b(this.m));
		var4.a(var1);
		var4.a(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.common_word_add), new LogicEditorActivity$43(owner(), var3, var2, var8, var4));
		var4.b(StringResourceManager.a().a(this.getApplicationContext(), com.nexusteam.blacklogics.R.string.common_word_cancel), new LogicEditorActivity$44(owner(), var2, var4));
		var4.show();
	}

	// ==================================================================
	// Used custom blocks (category 9+) → pick some → add to a palette
	// ==================================================================

	/** Reads /data/<sc_id>/custom_blocks/used.json and lets the user re-add blocks. */
	public  void showUsedCustomBlocks() {
		// Catch anything the add-hook missed: walk the workspace blocks right now.
		collectWorkspaceCustomBlocks();
		final org.json.JSONArray used =
				com.nexusteam.internal.editor.CustomBlockStore.readUsed(this.f);
		if (used.length() == 0) {
			android.widget.Toast.makeText(getApplicationContext(),
					"No custom blocks used in this project yet", android.widget.Toast.LENGTH_SHORT).show();
			return;
		}

		final CustomAlertDialog dialog = new CustomAlertDialog(owner());
		dialog.a("Used custom blocks");
		dialog.a(com.nexusteam.blacklogics.R.drawable.more_block_96dp);

		android.widget.ScrollView scroll = new android.widget.ScrollView(owner());
		LinearLayout content = new LinearLayout(owner());
		content.setOrientation(LinearLayout.VERTICAL);
		content.setPadding(dp(8), dp(8), dp(8), dp(8));
		scroll.addView(content);

		// ── palette row ──
		final int[] paletteIndex = new int[] {9};
		final TextView paletteLabel = new TextView(owner());
		paletteLabel.setText("Palette : " + paletteIndex[0]);
		paletteLabel.setTextSize(12.0F);
		paletteLabel.setPadding(dp(4), dp(8), dp(4), dp(8));
		paletteLabel.setBackgroundResource(com.nexusteam.blacklogics.R.drawable.bg_round_surface_variant);
		paletteLabel.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View view) {
				choosePalette(paletteIndex, paletteLabel);
			}
		});
		content.addView(paletteLabel);

		// ── one row per used block ──
		final ArrayList<android.widget.CheckBox> boxes = new ArrayList<android.widget.CheckBox>();
		final ArrayList<org.json.JSONObject> entries = new ArrayList<org.json.JSONObject>();

		for (int i = 0; i < used.length(); i++) {
			org.json.JSONObject entry = used.optJSONObject(i);
			if (entry == null) continue;

			LinearLayout row = new LinearLayout(owner());
			row.setOrientation(LinearLayout.HORIZONTAL);
			row.setGravity(android.view.Gravity.CENTER_VERTICAL);
			row.setPadding(0, dp(4), 0, dp(4));

			android.widget.CheckBox box = new android.widget.CheckBox(owner());
			row.addView(box);

			LinearLayout column = new LinearLayout(owner());
			column.setOrientation(LinearLayout.VERTICAL);
			column.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0F));

			// real block preview, same factory the palette uses
			try {
				View preview = this.c.a(entry.optString("spec"), entry.optString("type", " "),
						entry.optString("code", ""));
				if (preview != null) {
					preview.setClickable(false);
					column.addView(preview);
				}
			} catch (Throwable ignore) {
			}

			TextView info = new TextView(owner());
			String name = entry.optString("name",
					com.nexusteam.internal.editor.CustomBlockStore.displayName(entry.optString("spec")));
			String typeName = entry.optString("typeName", "");
			info.setText(name + (typeName.length() > 0 ? "  ·  " + typeName : "")
					+ "  ·  used " + entry.optInt("count", 1) + "x");
			info.setTextSize(11.0F);
			info.setPadding(dp(4), dp(2), 0, dp(2));
			column.addView(info);

			row.addView(column);
			content.addView(row);

			boxes.add(box);
			entries.add(entry);
		}

		dialog.a(scroll);

		dialog.a(StringResourceManager.a().a(getApplicationContext(),
				com.nexusteam.blacklogics.R.string.common_word_add), new View.OnClickListener() {
			@Override
			public void onClick(View view) {
				org.json.JSONArray selected = new org.json.JSONArray();
				for (int i = 0; i < boxes.size(); i++) {
					if (boxes.get(i).isChecked()) {
						selected.put(entries.get(i));
					}
				}
				if (selected.length() == 0) {
					android.widget.Toast.makeText(getApplicationContext(),
							"Select at least one block", android.widget.Toast.LENGTH_SHORT).show();
					return;
				}
				int added = com.nexusteam.internal.editor.CustomBlockStore
						.appendToMain(selected, paletteIndex[0]);
				android.widget.Toast.makeText(getApplicationContext(),
						added + " block(s) added to palette " + paletteIndex[0],
						android.widget.Toast.LENGTH_SHORT).show();
				dialog.dismiss();
			}
		});
		dialog.b(StringResourceManager.a().a(getApplicationContext(),
				com.nexusteam.blacklogics.R.string.common_word_cancel),
				new View.OnClickListener() {
			@Override
			public void onClick(View view) {
				dialog.dismiss();
			}
		});
		dialog.show();
	}

	/** Walks the block workspace and records every custom block it finds. */
	private  void collectWorkspaceCustomBlocks() {
		try {
			if (this.e == null) return;
			Object root = null;
			try {
				root = this.e.getRoot();
			} catch (Throwable ignore) {
			}
			if (root instanceof ViewGroup) {
				scanForCustomBlocks((ViewGroup) root);
			}
		} catch (Throwable ignore) {
		}
	}

	private  void scanForCustomBlocks(ViewGroup group) {
		if (group == null) return;
		for (int i = 0; i < group.getChildCount(); i++) {
			View child = group.getChildAt(i);
			if (child instanceof fm) {
				try {
					BlockBean bean = ((fm) child).getBean();
					if (bean != null && bean.isCustomBlock) {
						com.nexusteam.internal.editor.CustomBlockStore.record(this.f, bean);
					}
				} catch (Throwable ignore) {
				}
			}
			if (child instanceof ViewGroup) {
				scanForCustomBlocks((ViewGroup) child);
			}
		}
	}

	/** Palette picker: known indices + whatever the palette file already uses. */
	private  void choosePalette(final int[] current, final TextView label) {
		final CustomAlertDialog dialog = new CustomAlertDialog(owner());
		dialog.a("Select palette");

		android.widget.ScrollView scroll = new android.widget.ScrollView(owner());
		final android.widget.RadioGroup group = new android.widget.RadioGroup(owner());
		group.setOrientation(android.widget.RadioGroup.VERTICAL);
		group.setPadding(dp(8), dp(8), dp(8), dp(8));

		java.util.TreeSet<Integer> indices = new java.util.TreeSet<Integer>();
		for (int i = 1; i <= 12; i++) indices.add(i);
		try {
			org.json.JSONArray main = com.nexusteam.internal.editor.CustomBlockStore.readMain();
			for (int i = 0; i < main.length(); i++) {
				org.json.JSONObject o = main.optJSONObject(i);
				if (o != null) indices.add(o.optInt("palette", 9));
			}
		} catch (Throwable ignore) {
		}

		for (Integer index : indices) {
			android.widget.RadioButton rb = new android.widget.RadioButton(owner());
			rb.setText("Palette " + index);
			rb.setId(index.intValue() + 1000);
			rb.setChecked(index.intValue() == current[0]);
			group.addView(rb);
		}
		scroll.addView(group);
		dialog.a(scroll);

		dialog.a(StringResourceManager.a().a(getApplicationContext(),
				com.nexusteam.blacklogics.R.string.common_word_select), new View.OnClickListener() {
			@Override
			public void onClick(View view) {
				int checked = group.getCheckedRadioButtonId();
				if (checked != -1) {
					current[0] = checked - 1000;
					label.setText("Palette : " + current[0]);
				}
				dialog.dismiss();
			}
		});
		dialog.b(StringResourceManager.a().a(getApplicationContext(),
				com.nexusteam.blacklogics.R.string.common_word_cancel),
				new View.OnClickListener() {
			@Override
			public void onClick(View view) {
				dialog.dismiss();
			}
		});
		dialog.show();
	}

	/** density helper (the chain has no dp() of its own) */
	private  int dp(float value) {
		return (int) (ViewHelper.a(owner(), value));
	}

}
