package com.nexusteam.internal.editor;
import com.nexusteam.blacklogics.R;


import com.nexusteam.internal.BlockStorage;
import com.nexusteam.internal.FullStorage;
import com.nexusteam.internal.manager.ComponentManager;
import com.nexusteam.internal.manager.EventManager;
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
 * LogicEditorActivity
 * Final Activity: lifecycle (onCreate, onResume ...), storage load/save, getJavaName/getXmlName.
 * Part of the split of the original LogicEditorActivity (chain: LogicEditorBase -> LogicEditorListeners -> LogicEditorViewSelector -> LogicEditorPalette -> LogicEditorDialogs -> LogicEditorHelpers -> LogicEditorCodeToBlock -> LogicEditorBlockCallbacks -> LogicEditorTouchHandler -> LogicEditorActivity).
 */
public class LogicEditorActivity extends LogicEditorTouchHandler {

public static java.lang.ref.WeakReference<android.widget.EditText> pendingArgEditText;
	/** Block arg socket waiting for Code Editor result (dialog may already be dismissed). */
	public static fn pendingArgFn;
	public static boolean pendingArgIsNumber;
	/** After Code Editor returns, reopen free-text dialog with updated value. */
	public static boolean pendingReopenArgDialog;

	public void finish() {
		try {
			// Persist current event blocks into lw cache (SK key: javaName + target_event)
			if (this.e != null && this.f != null) {
				java.util.ArrayList blocks = this.e.getBlocks();
				String javaName = getJavaName();
				String eventKey = (this.g != null ? this.g : "") + "_" + (this.h != null ? this.h : "");
				if (javaName != null && blocks != null) {
					ma.a(this.f).a(javaName, eventKey, blocks);
				}
				// Same as view editor: write data/<sc_id>/view + data/<sc_id>/logic
				ma.a(this.f).d();
			}
		} catch (Throwable t) {
			t.printStackTrace();
		}
		try { lu.a(this.f).c(this.h()); } catch (Throwable ignore) {}
		super.finish();
	}

	public  String getSourceCode() {
		es projectSettings = new es();
		ArrayList<BlockBean> blocks = this.e.getBlocks();
		
		if (blocks == null || blocks.isEmpty()) {
			return "";
		}
		
		hb generator = new hb(this.h, projectSettings, activityName, blocks);
		
		String javaCode = generator.a();
		
		return javaCode;
		
	}

protected void onActivityResult(int requestCode, int resultCode, Intent data) {
    super.onActivityResult(requestCode, resultCode, data);

    // ── Code Editor result for block free-text arg ──
    if (requestCode == 9911) {
        if (resultCode == RESULT_OK && data != null) {
            String path = data.getStringExtra("content");
            String text = null;
            if (path != null) {
                try {
                    text = com.nexusteam.blacklogics.utils.FileUtil.readFile(path);
                } catch (Throwable t) {
                    android.util.Log.e("LogicEditor", "read code editor result", t);
                }
            }
            if (text == null) text = "";

            // 1) Live EditText (if dialog somehow still alive)
            if (pendingArgEditText != null) {
                android.widget.EditText et = pendingArgEditText.get();
                if (et != null) {
                    try { et.setText(text); } catch (Throwable ignore) {}
                }
            }

            // 2) Always commit value onto the block arg (dialog may already be gone)
            if (pendingArgFn != null) {
                String obj = text;
                if (pendingArgIsNumber) {
                    try {
                        double d = Double.parseDouble(obj);
                        if (Double.isNaN(d) || Double.isInfinite(d)) obj = "";
                    } catch (NumberFormatException e) {
                        obj = "";
                    }
                } else if (obj.length() > 0 && obj.charAt(0) == '@') {
                    obj = " " + obj;
                }
                try {
                    this.a(pendingArgFn, (Object) obj);
                } catch (Throwable t) {
                    android.util.Log.e("LogicEditor", "commit arg from code editor", t);
                }
            }

            // 3) Re-open free-text dialog so user still sees it with new value
            if (pendingReopenArgDialog && pendingArgFn != null) {
                final fn fnReopen = pendingArgFn;
                final boolean isNum = pendingArgIsNumber;
                // clear statics BEFORE reopen to avoid loops
                pendingArgEditText = null;
                pendingArgFn = null;
                pendingReopenArgDialog = false;
                try {
                    // post so activity is fully resumed
                    new android.os.Handler(android.os.Looper.getMainLooper()).post(new Runnable() {
                        public void run() {
                            try {
                                a(fnReopen, isNum); // LogicEditorBlockCallbacks.a(fn, boolean)
                            } catch (Throwable t) {
                                android.util.Log.e("LogicEditor", "reopen arg dialog", t);
                            }
                        }
                    });
                } catch (Throwable t) {
                    android.util.Log.e("LogicEditor", "schedule reopen", t);
                }
                return;
            }
        }
        pendingArgEditText = null;
        pendingArgFn = null;
        pendingReopenArgDialog = false;
        return;
    }

    // ── existing code ──
    if (requestCode != 222) {
        if (requestCode != 224) {
            if (requestCode == 463 && resultCode == -1 && data.getBooleanExtra("req_update_design_activity", false)) {
                this.y();
            }
        } else if (resultCode == -1) {
            this.a(7, -13851166);
        }
    } else if (resultCode == -1) {
        String blockName = data.getStringExtra("block_name");
        String blockSpec = data.getStringExtra("block_spec");
        this.a(blockName, blockSpec);
        loadFunctionsIntoMemory();
    }
}

	public void onBackPressed() {
		if (this.ad) {
			this.h(false);
		} else if (this.T) {
			this.a(this.T ^ true);
		} else {
			this.m();
			if (this.d()) {
				if (this.e()) {
					this.f();
				}
			}
		}
	}

	public void onClick(View var1) {
		if (!ki.a()) {
			if (var1.getTag() != null) {
				if (var1.getTag().equals("variableAdd")) {
					this.z();
				} else if (var1.getTag().equals("variableRemove")) {
					this.A();
				} else if (var1.getTag().equals("variableCustom")) {
					this.nbCustomVariableDialog();
				} else if (var1.getTag().equals("variableDuplicate")) {
					this.nbDuplicateVariable();
				} else if (var1.getTag().equals("variableAddMany")) {
					this.nbAddManyVariables();
				} else if (var1.getTag().equals("variableList")) {
					this.nbShowVariables();
				} else if (var1.getTag().equals("nbSearch")) {
					this.nbSearchBlocks();
				} else if (var1.getTag().equals("nbConvert")) {
					this.nbPickConverter();
				} else if (var1.getTag().equals("variableUnused")) {
					this.nbUnusedVariables();
				} else if (var1.getTag().equals("listAdd")) {
					this.B();
				} else if (var1.getTag().equals("listRemove")) {
					this.C();
				} else {
					Intent var3;
					if (var1.getTag().equals("blockAdd")) {
						var3 = new Intent(this.getApplicationContext(), MakeBlockActivity.class);
						var3.putExtra("sc_id", this.f);
						var3.putExtra("project_file", this.m);
						var3.putExtra("activityName", this.activityName);
						var3.setFlags(536870912);                        
						this.startActivityForResult(var3, 222);                    
					} else if (var1.getTag().equals("componentAdd")) {
						var3 = new Intent(this.getApplicationContext(), ComponentAddActivity.class);
						var3.putExtra("sc_id", this.f);
						var3.putExtra("project_file", this.m);
						var3.putExtra("filename", this.getJavaName());
						var3.putExtra("activityName", this.activityName);
						this.startActivityForResult(var3, 224);                        
					} else if (var1.getTag().equals("blockImport")) {
						this.D();
					} else if (var1.getTag().equals("sharedMoreBlock")) {
						/* var3 = new Intent(this.getApplicationContext(), SharedMoreBlocksListActivity.class);
var3.setFlags(536870912);
this.startActivityForResult(var3, 464);*/						
					}
				}
			}
			
			int var2 = var1.getId();
			if (var2 != com.nexusteam.blacklogics.R.id.btn_accept) {
				if (var2 == com.nexusteam.blacklogics.R.id.btn_cancel) {
					this.setResult(0);
					this.finish();
				}
			} else {
				Intent var4 = new Intent();
				this.setResult(-1, var4);
				this.finish();
			}
			
		}
	}

	public void onConfigurationChanged(Configuration var1) {
		super.onConfigurationChanged(var1);
		this.a(var1.orientation);
	}

	public void onCreate(Bundle var1) {
		super.onCreate(var1);
		com.google.android.material.color.com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
com.nexusteam.blacklogics.ui.ChristmasTheme.apply(this);
		com.nexusteam.internal.NewBlocks.registerConverters(getApplicationContext());
		this.setContentView(com.nexusteam.blacklogics.R.layout.logic_editor);
		if (!super.n()) {
			this.finish();
		}
		
		readExtras(var1);
		
		complex = new Complex();
		complex.setId(this.f);

		// ViewBeans: ma/lw only (same save/load as design editor).
		// Palette uses loadActivityViewBeans() / loadCustomViewItemBeans() — no ViewParser.
		
		String projectDataDir = com.nexusteam.internal.fe.d(this.f);
		// Imports only (build-time source). NOT used for block persistence.
		ProjectLogicRepository.setPath(projectDataDir);
		
		if (getIntent().hasExtra("type")) {
			this.type = getIntent().getStringExtra("type");
		}

		if (getIntent().hasExtra("widgetid")) {
			this.widgetId = getIntent().getStringExtra("widgetid");
		}

		if (getIntent().hasExtra("id")) {
			this.id = getIntent().getStringExtra("id");
		}
		
		this.G = new kv(this.K, "P1");
		this.P = (int)ViewHelper.a(this.getBaseContext(), (float)this.P);
		this.a = (Toolbar)this.findViewById(com.nexusteam.blacklogics.R.id.toolbar);
		this.setSupportActionBar(this.a);
		this.findViewById(com.nexusteam.blacklogics.R.id.layout_main_logo).setVisibility(8);
		this.getSupportActionBar().setDisplayHomeAsUpEnabled(true);
		this.getSupportActionBar().setHomeButtonEnabled(true);
		this.a.setNavigationOnClickListener(new LogicEditorActivity$1(this));
		this.a.setPopupTheme(com.nexusteam.blacklogics.R.style.ThemeOverlay);
		kv var4 = new kv(this.K, "P12");
		this.F = var4.a("P12I0", true);
		ViewConfiguration var5 = ViewConfiguration.get(this.K);
		this.D = var5.getScaledTouchSlop();
		this.E = (Vibrator)this.getSystemService("vibrator");
		String var6 = this.getIntent().getStringExtra("event_text");
		if (this.g.equals("onCreate")) {
			this.getSupportActionBar().setTitle(var6);
		} else if (this.g.equals("_fab")) {
			ActionBar var2 = this.getSupportActionBar();
			StringBuilder var3 = new StringBuilder();
			var3.append("fab : ");
			var3.append(var6);
			var2.setTitle(var3.toString());
		} else {
			ActionBar var8 = this.getSupportActionBar();
			StringBuilder var7 = new StringBuilder();
			var7.append(this.g);
			var7.append(" : ");
			var7.append(var6);
			var8.setTitle(var7.toString());
		}
		
		this.b = (PaletteSelector)this.findViewById(com.nexusteam.blacklogics.R.id.palette_selector);
		this.b.setOnBlockCategorySelectListener(this);
		this.c = (PaletteBlock)this.findViewById(com.nexusteam.blacklogics.R.id.palette_block);
		this.c.setSearchListener(new com.nexusteam.internal.editor.logic.PaletteBlock.SearchListener() {
			@Override
			public void onSearch(boolean all) {
				int selected = currentPaletteIndex;
				int[] ids = {0, 1, 2, 3, 4, 5, 6, 7, 8, -2};
				int[] colors = {-1147626, -3384542, -1988310, -10701022, -14435927,
						-6190977, -11899692, -13851166, -7711273, 0xFF37474F};
				if (all) {
					for (int i = 0; i < ids.length; i++) {
						a(ids[i], colors[i]);
					}
					currentPaletteIndex = selected;
				} else {
					int color = 0xFF37474F;
					for (int i = 0; i < ids.length; i++) {
						if (ids[i] == selected) color = colors[i];
					}
					a(selected, color);
				}
			}
		});
		this.s = (ViewDummy)this.findViewById(com.nexusteam.blacklogics.R.id.dummy);
		this.d = (ViewLogicEditor)this.findViewById(com.nexusteam.blacklogics.R.id.editor);
		this.e = this.d.getBlockPane();
		this.j = (LinearLayout)this.findViewById(com.nexusteam.blacklogics.R.id.layout_palette);
		this.k = (LinearLayout)this.findViewById(com.nexusteam.blacklogics.R.id.area_palette);
		this.l = (FloatingActionButton)this.findViewById(com.nexusteam.blacklogics.R.id.fab_toggle_palette);
		this.l.setOnClickListener(new LogicEditorActivity$12(this));
		this.n = (LogicTopMenu)this.findViewById(com.nexusteam.blacklogics.R.id.top_menu);
		this.o = (LogicEditorDrawer)this.findViewById(com.nexusteam.blacklogics.R.id.right_drawer);
	}

	public boolean onCreateOptionsMenu(Menu var1) {
		var1.add(0, MENU_VIEW_CODE, 100, "View code");
		this.getMenuInflater().inflate(com.nexusteam.blacklogics.R.menu.logic_menu, var1);
		var1.findItem(com.nexusteam.blacklogics.R.id.menu_logic_redo).setEnabled(false);
		var1.findItem(com.nexusteam.blacklogics.R.id.menu_logic_undo).setEnabled(false);
		if (this.m == null) {
			return true;
		} else {
			if (lu.a(this.f).f(this.h())) {
				var1.findItem(com.nexusteam.blacklogics.R.id.menu_logic_redo).setIcon(com.nexusteam.blacklogics.R.drawable.ic_redo_white_48dp);
				var1.findItem(com.nexusteam.blacklogics.R.id.menu_logic_redo).setEnabled(true);
			} else {
				var1.findItem(com.nexusteam.blacklogics.R.id.menu_logic_redo).setIcon(com.nexusteam.blacklogics.R.drawable.ic_redo_grey_48dp);
				var1.findItem(com.nexusteam.blacklogics.R.id.menu_logic_redo).setEnabled(false);
			}
			
			if (lu.a(this.f).d(this.h())) {
				var1.findItem(com.nexusteam.blacklogics.R.id.menu_logic_undo).setIcon(com.nexusteam.blacklogics.R.drawable.ic_undo_white_48dp);
				var1.findItem(com.nexusteam.blacklogics.R.id.menu_logic_undo).setEnabled(true);
			} else {
				var1.findItem(com.nexusteam.blacklogics.R.id.menu_logic_undo).setIcon(com.nexusteam.blacklogics.R.drawable.ic_undo_grey_48dp);
				var1.findItem(com.nexusteam.blacklogics.R.id.menu_logic_undo).setEnabled(false);
			}
			
			return true;
		}
	}

	public void loadFunctionsIntoMemory() {
		// SK-only: more-blocks already live in lw (ma.a(scId).h(javaName)).
		// No BlockStorage mirror.
	}


	public void readExtras(Bundle var1) {
		Intent intent = getIntent();
		Bundle bundle = var1;

		if (bundle == null && intent != null) {
			bundle = intent.getExtras();
		}

		if (bundle == null) {
			f = null;
			g = null;
			h = null;
			m = null;
			activityName = "MainActivity";
			return;
		}

		f = bundle.getString("sc_id", null);
		g = bundle.getString("id", null);
		h = bundle.getString("event", null);

		try {
			m = bundle.getParcelable("project_file");
		} catch (Exception e) {
			m = null;
		}

		// Prefer explicit extra, then ProjectFileBean, then MainActivity
		if (getIntent() != null && getIntent().hasExtra("activityName")) {
			this.activityName = getIntent().getStringExtra("activityName");
		}
		if (this.activityName == null || this.activityName.length() == 0) {
			if (this.m != null) {
				String jn = this.m.getJavaName();
				if (jn != null && jn.length() > 0) {
					this.activityName = jn.endsWith(".java")
						? jn.substring(0, jn.length() - 5)
						: jn;
				}
			}
		}
		if (this.activityName == null || this.activityName.length() == 0) {
			this.activityName = "MainActivity";
		}
	}

	public void loadComponenetsIntoMemory() {
		// SK-only: components already live in lw (ma.a(scId).k(javaName)).
		// No BlockStorage mirror.
	}


	public void saveAllVariablesToStorage() {
		// SK-only: variables already in lw — no BlockStorage mirror.
	}


	public void loadVariablesIntoMemory() {
		// SK-only: variables/lists already live in lw (e / f).
		// No BlockStorage mirror.
	}


	public void onDestroy() {
		super.onDestroy();
	}

	public boolean onOptionsItemSelected(MenuItem var1) {
		if (var1.getItemId() == MENU_VIEW_CODE) {
			showCodePreview();
			return true;
		}
		int var2 = var1.getItemId();
		if (var2 != com.nexusteam.blacklogics.R.id.menu_block_helper) {
			switch(var2) {
				case com.nexusteam.blacklogics.R.id.menu_logic_redo:
				this.i();
				break;
				case com.nexusteam.blacklogics.R.id.menu_logic_undo:
				this.j();
			}
		} else {
			this.a(false);
			this.h(this.ad ^ true);
		}
		
		if (var1.getItemId() == com.nexusteam.blacklogics.R.id.menu_code_to_block) {
			showCodeToBlockDialog();
			return true;
		}
		
		return super.onOptionsItemSelected(var1);
	}

	protected void onPostCreate(@Nullable Bundle var1) {
		super.onPostCreate(var1);
		String var8;
		String safeH = (this.h != null) ? this.h : "";
		String safeG = (this.g != null) ? this.g : "";
		
		ComponentManager.getInstance().refreshCustomComponents();
		loadFunctionsIntoMemory();
		// REMOVED: loadComponenetsIntoMemory() / loadVariablesIntoMemory() — BlockStorage mirrors
		
		if (safeH.equals("moreBlock")) {
			var8 = ma.a(this.f).i(this.getJavaName(), safeG);
			String var5 = StringResourceManager.a()
			.a(this.getApplicationContext(),
			com.nexusteam.blacklogics.R.string.root_spec_common_define);
			this.i = var5 + " " + var8;
		} else if (safeG.equals("_fab")) {
			this.i = StringResourceManager.a().a(this.getApplicationContext(), "fab", safeH);
		} else {
			// Built-in SK string resources first
			this.i = StringResourceManager.a().a(this.getApplicationContext(), safeG, safeH);
		}
		
		// events.json custom events: use headerSpec as root block text
		if (this.i == null || this.i.isEmpty() || this.i.equals(safeH) || this.i.equals(safeG + " " + safeH)) {
			try {
				String hs = EventManager.getHeaderSpec(safeH);
				if (hs != null && hs.length() > 0) {
					this.i = hs;
				}
			} catch (Throwable ignore) {}
		}
		
		// If still empty, fallback
		if (this.i == null || this.i.isEmpty()) {
			String fallback = StringResourceManager.a()
			.a(this.getApplicationContext(),
			com.nexusteam.blacklogics.R.string.root_spec_common_define);
			this.i = fallback + " " + safeG + " " + safeH;
		}
		
		// ── FIX: ensure event root block carries parameter sockets ──
		// e.g. onItemClicked → %d.position, onBindCustomView → %m.listMap.data %d.position
		// StringResourceManager / EventManager sometimes return a label WITHOUT the
		// %x.param tokens, so getArg sockets never appear on the root block.
		try {
			java.util.ArrayList<String> rootParams = com.nexusteam.internal.eu.c(safeH);
			if (rootParams != null && rootParams.size() > 0) {
				StringBuilder missing = new StringBuilder();
				for (int pi = 0; pi < rootParams.size(); pi++) {
					String p = rootParams.get(pi);
					if (p == null || p.length() == 0) continue;
					// already present in the resolved root text?
					if (this.i != null && this.i.contains(p)) continue;
					// also accept bare token without the dotted name (%d vs %d.position)
					boolean bareOk = false;
					if (p.length() >= 2 && p.charAt(0) == '%') {
						String bare = p;
						int dot = p.indexOf('.');
						if (dot > 0) bare = p.substring(0, dot);
						// only skip if the exact full token is missing; bare match alone is weak
					}
					missing.append(' ').append(p);
				}
				if (missing.length() > 0) {
					this.i = (this.i == null ? "" : this.i) + missing.toString();
					android.util.Log.d("ROOT_SPEC", "appended params for " + safeH + " →" + missing);
				}
			}
		} catch (Throwable t) {
			android.util.Log.w("ROOT_SPEC", "param append failed for " + safeH, t);
		}
		
		this.e.a(this.i, this.h);
		ArrayList var10 = kx.d(this.i);
		int var3 = 0;
		
		int var2;
		for(int var4 = 0; var3 < var10.size(); var4 = var2) {
			String var11 = (String)var10.get(var3);
			var2 = var4;
			if (var11.charAt(0) == '%') {
				label43: {
					fm var9;
					if (var11.charAt(1) == 'b') {
						var9 = new fm(this.K, var4 + 1, var11.substring(3), "b", "getArg");
					} else if (var11.charAt(1) == 'd') {
						var9 = new fm(this.K, var4 + 1, var11.substring(3), "d", "getArg");
					} else if (var11.charAt(1) == 's') {
						var9 = new fm(this.K, var4 + 1, var11.substring(3), "s", "getArg");
					} else {
						var2 = var4;
						if (var11.charAt(1) != 'm') {
							break label43;
						}
						
						// 🔧 FIX: kuch specs "%m.varName" (ek hi dot) format mein aate hain
						// (jaise "%m.view", "%m.event", "%m.intent"), jabki purana code
						// hamesha do dot maan kar substring(begin, end) nikalta tha —
						// ek-dot format par begin > end ho jaata tha aur
						// StringIndexOutOfBoundsException crash karta tha (e.g. widget
						// "onClick" listener ka spec "%m.view" hai). Ab dono format handle
						// hote hain.
						int dot1 = var11.indexOf(".");
						int dot2 = var11.lastIndexOf(".");
						String var7;
						if (dot1 != dot2) {
							// legacy format: "%m.ClassName.varName"
							var8 = var11.substring(dot2 + 1);
							var7 = var11.substring(dot1 + 1, dot2);
						} else {
							// simple format: "%m.varName" — varName khud hi type key hai
							var8 = var11.substring(dot1 + 1);
							var7 = var8;
						}
						var11 = et.b(var7);
						var9 = new fm(this.K, var4 + 1, var8, var11, et.a(var7), "getArg");
					}
					
					var9.setBlockType(1);
					this.e.addView(var9);
					this.e.getRoot().a((fo)this.e.getRoot().c.get(var4), var9);
					var9.setOnTouchListener(this);
					var2 = var4 + 1;
				}
			}
			
			++var3;
		}
		
		
		
		this.e.getRoot().b();
		this.a(this.getResources().getConfiguration().orientation);
		this.a(0, -1147626);

		// SK-only: s() loads blocks via lw.l(javaName, targetId_eventName)
		this.s();
		this.y();
	}

	public void onResume() {
		super.onResume();
		if (!super.n()) {
			this.finish();
		}
		
		
		
	}

	protected void onSaveInstanceState(Bundle var1) {
		var1.putString("sc_id", this.f);
		var1.putString("id", this.g);
		var1.putString("event", this.h);
		var1.putParcelable("project_file", this.m);
		super.onSaveInstanceState(var1);
		ArrayList var3 = this.e.getBlocks();
		lw var2 = ma.a(this.f);
		String var4 = this.getJavaName();
		StringBuilder var5 = new StringBuilder();
		var5.append(this.g);
		var5.append("_");
		var5.append(this.h);
		var2.a(var4, var5.toString(), var3);
		// SK: project path save (data/<sc_id>/logic) — not only temp c()
		try {
			ma.a(this.f).d();
		} catch (Throwable t) {
			try { ma.a(this.f).c(); } catch (Throwable ignore) {}
		}
	}

	public String getJavaName() {
		// 1) activityName already resolved in readExtras (no .java)
		if (activityName != null && activityName.length() > 0) {
			return activityName.endsWith(".java") ? activityName : activityName + ".java";
		}
		// 2) ProjectFileBean
		if (m != null) {
			String jn = m.getJavaName();
			if (jn != null && jn.length() > 0) {
				return jn.endsWith(".java") ? jn : jn + ".java";
			}
		}
		// 3) SK-safe fallback
		return "MainActivity.java";
	}

	/**
	 * Sketchware-compatible xml key for ma/lw.
	 * MUST match ProjectFileBean.getXmlName() (= fileName.toLowerCase() + ".xml"),
	 * e.g. fileName "main" → "main.xml".
	 * Never invent main_activity.xml from MainActivity — that key does not exist in lw.
	 */
	public String getXmlName() {
		// 1) ProjectFileBean from intent — exact same key design editor uses
		try {
			if (this.m != null) {
				String xn = this.m.getXmlName();
				if (xn != null && xn.length() > 0) return xn;
				if (this.m.fileName != null && this.m.fileName.length() > 0) {
					return this.m.fileName.toLowerCase() + ".xml";
				}
			}
		} catch (Throwable ignore) {}

		if (activityName == null || activityName.length() == 0) return null;

		String name = activityName.trim();
		if (name.endsWith(".java")) name = name.substring(0, name.length() - 5);
		if (name.endsWith(".xml")) return name.toLowerCase();

		// 2) "MainActivity" / "MainFragment" → strip suffix → "main.xml" (Sketchware style)
		String base = name;
		if (base.endsWith("Activity") && base.length() > 8) {
			base = base.substring(0, base.length() - 8);
		} else if (base.endsWith("Fragment") && base.length() > 8) {
			base = base.substring(0, base.length() - 8);
		}
		if (base.length() == 0) base = name;

		// fileName style: lowercase whole token (main, not main_activity)
		return base.toLowerCase() + ".xml";
	}

	{
		this.V = new LogicEditorActivity$23(this);
	}


	private static final int MENU_VIEW_CODE = 0x7001;

	/** Read only preview of the Java generated from the blocks on the canvas. */
	private void showCodePreview() {
		String generated;
		try {
			generated = getSourceCode();
		} catch (Exception e) {
			generated = "Could not generate code: " + e.getMessage();
		}
		final String code = generated == null || generated.length() == 0 ? "// No blocks yet" : generated;
		android.widget.TextView text = new android.widget.TextView(this);
		text.setText(code);
		text.setTypeface(android.graphics.Typeface.MONOSPACE);
		text.setTextSize(12);
		text.setTextIsSelectable(true);
		int pad = (int) (20 * getResources().getDisplayMetrics().density);
		text.setPadding(pad, pad, pad, pad);
		android.widget.ScrollView scroll = new android.widget.ScrollView(this);
		scroll.addView(text);
		new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
				.setTitle("Generated code")
				.setView(scroll)
				.setPositiveButton("Copy", new android.content.DialogInterface.OnClickListener() {
					@Override
					public void onClick(android.content.DialogInterface dialog, int which) {
						android.content.ClipboardManager clipboard = (android.content.ClipboardManager)
								getSystemService(CLIPBOARD_SERVICE);
						clipboard.setPrimaryClip(android.content.ClipData.newPlainText("code", code));
					}
				})
				.setNegativeButton("Close", null)
				.show();
	}
}
