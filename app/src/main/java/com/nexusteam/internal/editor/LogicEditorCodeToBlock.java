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
 * LogicEditorCodeToBlock
 * Code -> Block dialog and insertion of converted blocks.
 * Part of the split of the original LogicEditorActivity (chain: LogicEditorBase -> LogicEditorListeners -> LogicEditorViewSelector -> LogicEditorPalette -> LogicEditorDialogs -> LogicEditorHelpers -> LogicEditorCodeToBlock -> LogicEditorBlockCallbacks -> LogicEditorTouchHandler -> LogicEditorActivity).
 */
public abstract class LogicEditorCodeToBlock extends LogicEditorHelpers {
	public  void showCodeToBlockDialog() {
		final LogicEditorActivity self = owner();
		CodeToBlockDialog.show(owner(), new CodeToBlockDialog.Callback() {
			@Override
			public void onBlocksReady(List blockBeans) {
				self.insertConvertedBlocks(blockBeans);
			}
		});
	}

	public void insertConvertedBlocks(List blockBeans) {
		if (blockBeans == null || blockBeans.size() == 0) {
			Toast.makeText(owner(),
					StringResourceManager.a().a((Context) this, com.nexusteam.blacklogics.R.string.ui_no_blocks_to_insert),
					Toast.LENGTH_SHORT).show();
			return;
		}

		java.util.HashMap oldToNew = new java.util.HashMap();
		ArrayList list = new ArrayList();

		for (int i = 0; i < blockBeans.size(); i++) {
			BlockBean bean = (BlockBean) blockBeans.get(i);
			int newId = 99000000 + i;
			try {
				int oldId = Integer.parseInt(bean.id);
				oldToNew.put(Integer.valueOf(oldId), Integer.valueOf(newId));
			} catch (Exception e) {
				oldToNew.put(Integer.valueOf(i + 1), Integer.valueOf(newId));
			}
			bean.id = String.valueOf(newId);
			if (bean.spec == null) bean.spec = "";
			// Normalize boolean values
			if (bean.opCode != null && bean.parameters != null && bean.parameters.size() >= 2) {
				if ("setVarBoolean".equals(bean.opCode)) {
					String val = String.valueOf(bean.parameters.get(1)).trim().toLowerCase();
					if ("1".equals(val) || "yes".equals(val)) bean.parameters.set(1, "true");
					else if ("0".equals(val) || "no".equals(val)) bean.parameters.set(1, "false");
					else if (!"true".equals(val) && !"false".equals(val)) {
						// keep as-is but prefer true/false tokens
						if (val.indexOf("true") >= 0) bean.parameters.set(1, "true");
						else if (val.indexOf("false") >= 0) bean.parameters.set(1, "false");
					} else {
						bean.parameters.set(1, val);
					}
				}
			}
			list.add(bean);
		}

		for (int i = 0; i < list.size(); i++) {
			BlockBean bean = (BlockBean) list.get(i);
			if (bean.nextBlock > 0) {
				Integer m = (Integer) oldToNew.get(Integer.valueOf(bean.nextBlock));
				bean.nextBlock = m != null ? m.intValue() : -1;
			}
			if (bean.subStack1 > 0) {
				Integer m = (Integer) oldToNew.get(Integer.valueOf(bean.subStack1));
				bean.subStack1 = m != null ? m.intValue() : -1;
			}
			if (bean.subStack2 > 0) {
				Integer m = (Integer) oldToNew.get(Integer.valueOf(bean.subStack2));
				bean.subStack2 = m != null ? m.intValue() : -1;
			}
			if (bean.parameters != null) {
				for (int p = 0; p < bean.parameters.size(); p++) {
					String val = (String) bean.parameters.get(p);
					if (val != null && val.length() > 1 && val.charAt(0) == '@') {
						try {
							int ref = Integer.parseInt(val.substring(1));
							Integer m = (Integer) oldToNew.get(Integer.valueOf(ref));
							if (m != null) bean.parameters.set(p, "@" + m.intValue());
						} catch (Exception ignored) {}
					}
				}
			}
		}

		int[] loc = new int[2];
		this.e.getLocationOnScreen(loc);
		int x = loc[0] + (int) ViewHelper.a(owner(), 40.0f);
		int y = loc[1] + (int) ViewHelper.a(owner(), 80.0f);
		a(list, x, y, true);

		// ---- Auto-create variables (from Holder + from setVar* blocks) ----
		try {
			ArrayList vars = BlockStorage.loadVariables(getJavaName());
			if (vars == null) vars = new ArrayList();
			java.util.HashSet known = new java.util.HashSet();
			for (int vi = 0; vi < vars.size(); vi++) {
				VariableData vd = (VariableData) vars.get(vi);
				if (vd != null && vd.name != null) known.add(vd.name);
			}
			boolean changed = false;

			// 1) DetectedVariable list from converter
			java.util.List detected =
					com.nexusteam.internal.editor.blockparser.CodeToBlockResultHolder.consumeVariables();
			if (detected != null) {
				for (int di = 0; di < detected.size(); di++) {
					Object o = detected.get(di);
					if (!(o instanceof com.nexusteam.internal.editor.blockparser.model.DetectedVariable)) continue;
					com.nexusteam.internal.editor.blockparser.model.DetectedVariable dv =
							(com.nexusteam.internal.editor.blockparser.model.DetectedVariable) o;
					if (dv.name == null || dv.name.length() == 0 || known.contains(dv.name)) continue;
					int vtype = 2; // string
					if (dv.kind == com.nexusteam.internal.editor.blockparser.model.DetectedVariable.KIND_NUMBER) vtype = 1;
					else if (dv.kind == com.nexusteam.internal.editor.blockparser.model.DetectedVariable.KIND_BOOLEAN) vtype = 0;
					String def = dv.initializerSnippet != null ? dv.initializerSnippet : "";
					if (vtype == 0 && !"true".equals(def) && !"false".equals(def)) def = "false";
					if (vtype == 1 && def.length() == 0) def = "0";
					vars.add(new VariableData(vtype, dv.name, def));
					known.add(dv.name);
					changed = true;
				}
			}

			// 2) From setVar* blocks in the inserted list
			for (int i = 0; i < list.size(); i++) {
				BlockBean bean = (BlockBean) list.get(i);
				if (bean.opCode == null || bean.parameters == null || bean.parameters.size() < 1) continue;
				String op = bean.opCode;
				if (!("setVarString".equals(op) || "setVarInt".equals(op) || "setVarBoolean".equals(op)
						|| "increaseInt".equals(op) || "decreaseInt".equals(op))) continue;
				String varName = String.valueOf(bean.parameters.get(0)).trim();
				if (varName.length() == 0 || known.contains(varName)) continue;
				if (bean.parameters.size() > 1) {
					String val = String.valueOf(bean.parameters.get(1));
					if (val.startsWith("new ")) continue;
				}
				int vtype = 2;
				if ("setVarInt".equals(op) || "increaseInt".equals(op) || "decreaseInt".equals(op)) vtype = 1;
				else if ("setVarBoolean".equals(op)) vtype = 0;
				String def = bean.parameters.size() > 1 ? String.valueOf(bean.parameters.get(1)) : "";
				if (vtype == 0) {
					def = def.trim().toLowerCase();
					if (!"true".equals(def) && !"false".equals(def)) def = "false";
				}
				if (vtype == 1 && def.length() == 0) def = "0";
				vars.add(new VariableData(vtype, varName, def));
				known.add(varName);
				changed = true;
			}

			if (changed) {
				BlockStorage.saveVariables(getJavaName(), vars);
				a(1, -3384542); // refresh palette
			}
		} catch (Exception e) {
			android.util.Log.e("CodeToBlock", "auto-var failed", e);
		}

		Toast.makeText(owner(),
				StringResourceManager.a().a((Context) this, com.nexusteam.blacklogics.R.string.ui_inserted_blocks, list.size()),
				Toast.LENGTH_SHORT).show();
	}

}
