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
* LogicEditorListeners
* All the decompiled click-listener / runnable inner classes (LogicEditorActivity$1..$46) + save-task class b.
* Part of the split of the original LogicEditorActivity (chain: LogicEditorBase -> LogicEditorListeners -> LogicEditorViewSelector -> LogicEditorPalette -> LogicEditorDialogs -> LogicEditorHelpers -> LogicEditorCodeToBlock -> LogicEditorBlockCallbacks -> LogicEditorTouchHandler -> LogicEditorActivity).
*/
public abstract class LogicEditorListeners extends LogicEditorBase {
	public  class LogicEditorActivity$23 implements Runnable {
		
		final LogicEditorActivity a;
		
		public LogicEditorActivity$23(LogicEditorActivity activity) {
			this.a = activity;
		}
		
		@Override
		public void run() {
			a.b(); // Calls the b() method of LogicEditorActivity
		}
	}
	
	public  class LogicEditorActivity$1 implements View.OnClickListener {
		
		final LogicEditorActivity a;
		
		public LogicEditorActivity$1(LogicEditorActivity activity) {
			this.a = activity;
		}
		
		@Override
		public void onClick(View v) {
			
			if (ki.a()) {
				return;
			}
			
			a.onBackPressed();
		}
	}
	
	public class LogicEditorActivity$2 implements View.OnClickListener {
		final CustomAlertDialog a;
		final LogicEditorActivity b;
		
		public LogicEditorActivity$2(LogicEditorActivity activity, CustomAlertDialog dialog) {
			this.b = activity;
			this.a = dialog;
		}
		
		@Override
		public void onClick(View v) {
			a.dismiss();
		}
	}
	
	public class LogicEditorActivity$3 implements View.OnClickListener {
		final lr a;           // Validator
		final RadioGroup b;   // RadioGroup for type selection
		final EditText c;     // EditText for list name
		final CustomAlertDialog d;  // Dialog
		final LogicEditorActivity e; // Activity
		
		public LogicEditorActivity$3(LogicEditorActivity activity, lr validator, 
		RadioGroup group, EditText input, CustomAlertDialog dialog) {
			this.e = activity;
			this.a = validator;
			this.b = group;
			this.c = input;
			this.d = dialog;
		}
		
		@Override
		public void onClick(View v) {
			// Validate input
			if (!a.a()) {
				return;
			}
			
			// Get selected list type
			int checkedId = b.getCheckedRadioButtonId();
			int listType = 1; // default: List<Double>
			if (checkedId == com.nexusteam.blacklogics.R.id.rb_int) {
				listType = 1;
			} else if (checkedId == com.nexusteam.blacklogics.R.id.rb_string) {
				listType = 2;
			} else if (checkedId == com.nexusteam.blacklogics.R.id.rb_map) {
				listType = 3;
			}
			
			String listName = c.getText().toString().trim();
			if (listName.isEmpty()) {
				Toast.makeText(e.getApplicationContext(), 
				StringResourceManager.a().a(LogicEditorListeners.this, com.nexusteam.blacklogics.R.string.ui_please_enter_list_name), Toast.LENGTH_SHORT).show();
				return;
			}
			
			// SK-only: lists live in lw
			lw storage = ma.a(e.f);
			boolean exists = storage.e(e.getJavaName(), listType, listName);
			if (!exists) {
				storage.b(e.getJavaName(), listType, listName);
				Toast.makeText(e.getApplicationContext(),
				StringResourceManager.a().a(LogicEditorListeners.this, com.nexusteam.blacklogics.R.string.ui_list_added_successfully, listName),
				Toast.LENGTH_SHORT).show();
			} else {
				Toast.makeText(e.getApplicationContext(),
				StringResourceManager.a().a(LogicEditorListeners.this, com.nexusteam.blacklogics.R.string.ui_list_already_exists),
				Toast.LENGTH_SHORT).show();
			}
			
			ki.a(e.getApplicationContext(), c);
			d.dismiss();
		}
	}
	
	public  class LogicEditorActivity$4 implements View.OnClickListener {
		
		final EditText a;
		final CustomAlertDialog b;
		final LogicEditorActivity c;
		
		public LogicEditorActivity$4(LogicEditorActivity logicEditorActivity, EditText editText, CustomAlertDialog dialog) {
			this.c = logicEditorActivity;
			this.a = editText;
			this.b = dialog;
		}
		
		@Override
		public void onClick(View v) {
			
			Context context = c.getApplicationContext();
			
			
			ki.a(context, a);
			
			
			b.dismiss();
		}
	}
	
	public class LogicEditorActivity$5 implements View.OnClickListener {
		final ViewGroup a;      // ViewGroup containing radio buttons
		final CustomAlertDialog b;  // Dialog
		final LogicEditorActivity c; // Activity
		
		public LogicEditorActivity$5(LogicEditorActivity logicEditorActivity, 
		ViewGroup viewGroup, CustomAlertDialog dialog) {
			this.c = logicEditorActivity;
			this.a = viewGroup;
			this.b = dialog;
		}
		
		@Override
		public void onClick(View v) {
			int childCount = a.getChildCount();
			
			for (int i = 0; i < childCount; i++) {
				RadioButton rb = (RadioButton) a.getChildAt(i);
				
				if (rb.isChecked()) {
					String listName = rb.getText().toString();
					int listType = (int) rb.getTag(); // Get stored list type (1,2,3)
					
					// SK-only: remove list from lw
					ma.a(c.f).g(c.getJavaName(), listName);
					Toast.makeText(c.getApplicationContext(),
					StringResourceManager.a().a(LogicEditorListeners.this, com.nexusteam.blacklogics.R.string.ui_list_removed_successfully, listName),
					Toast.LENGTH_SHORT).show();
					
					break;
				}
			}
			
			// Dismiss dialog
			b.dismiss();
			
			// Refresh palette
			c.a(1, -3384542);
		}
	}
	
	public class LogicEditorActivity$6 implements View.OnClickListener {
		final CustomAlertDialog a;
		final LogicEditorActivity b;
		
		public LogicEditorActivity$6(LogicEditorActivity activity, CustomAlertDialog dialog) {
			this.b = activity;
			this.a = dialog;
		}
		
		@Override
		public void onClick(View v) {
			a.dismiss();
		}
	}
	
	public  class LogicEditorActivity$7 implements View.OnClickListener {
		
		final String a;
		final CustomAlertDialog b;
		final LogicEditorActivity c;
		
		public LogicEditorActivity$7(LogicEditorActivity logicEditorActivity, String str, CustomAlertDialog dialog) {
			this.c = logicEditorActivity;
			this.a = str;
			this.b = dialog;
		}
		
		@Override
		public void onClick(View v) {
			
			ei manager = ei.f();
			manager.a(a, true);
			
			
			c.o.a(a);
			
			
			b.dismiss();
		}
	}
	
	public  class LogicEditorActivity$8 implements View.OnClickListener {
		
		final CustomAlertDialog a;
		final LogicEditorActivity b;
		
		public LogicEditorActivity$8(LogicEditorActivity logicEditorActivity, CustomAlertDialog dialog) {
			this.b = logicEditorActivity;
			this.a = dialog;
		}
		
		@Override
		public void onClick(View v) {
			
			a.dismiss();
		}
	}
	
	public class LogicEditorActivity$9 implements View.OnClickListener {
		
		final fn a;
		final EditText b;
		final CustomAlertDialog c;
		final LogicEditorActivity d;
		
		public LogicEditorActivity$9(LogicEditorActivity d, fn a, EditText b, CustomAlertDialog c) {
			this.d = d;
			this.a = a;
			this.b = b;
			this.c = c;
		}
		
		@Override
		public void onClick(View view) {
			d.a(a, b.getText().toString());
			
			
			Context context = d.getApplicationContext();
			ki.a(context, b);
			
			
			c.dismiss();
		}
	}
	
	public class LogicEditorActivity$10 implements View.OnClickListener {
		
		final EditText a;
		final CustomAlertDialog b;
		final LogicEditorActivity c;
		
		public LogicEditorActivity$10(LogicEditorActivity c, EditText a, CustomAlertDialog b) {
			this.c = c;
			this.a = a;
			this.b = b;
		}
		
		@Override
		public void onClick(View view) {
			Context context = c.getApplicationContext();
			ki.a(context, a); // Smali me static method call
			b.dismiss();
		}
	}
	
	public class LogicEditorActivity$11 implements View.OnClickListener {
		
		final fn a;
		final EditText b;
		final CustomAlertDialog c;
		final LogicEditorActivity d;
		
		public LogicEditorActivity$11(LogicEditorActivity d, fn a, EditText b, CustomAlertDialog c) {
			this.d = d;
			this.a = a;
			this.b = b;
			this.c = c;
		}
		
		@Override
		public void onClick(View view) {
			d.a(a, b.getText().toString());
			Context context = d.getApplicationContext();
			ki.a(context, b); // Likely to hide keyboard
			c.dismiss();
		}
	}
	
	public class LogicEditorActivity$12 implements View.OnClickListener {
		
		final LogicEditorActivity a;
		
		public LogicEditorActivity$12(LogicEditorActivity a) {
			this.a = a;
		}
		
		@Override
		public void onClick(View view) {
			boolean current = LogicEditorActivity.a(a);
			a.a(!current); // XOR logic in smali = toggle boolean
		}
	}
	
	public class LogicEditorActivity$13 implements View.OnClickListener {
		
		final EditText a;
		final CustomAlertDialog b;
		final LogicEditorActivity c;
		
		public LogicEditorActivity$13(LogicEditorActivity c, EditText a, CustomAlertDialog b) {
			this.c = c;
			this.a = a;
			this.b = b;
		}
		
		@Override
		public void onClick(View view) {
			Context context = c.getApplicationContext();
			ki.a(context, a); // Smali me static method call
			b.dismiss();
		}
	}
	
	public class LogicEditorActivity$14 implements View.OnClickListener {
		
		final EditText a;
		final boolean b;
		final fn c;
		final CustomAlertDialog d;
		final LogicEditorActivity e;
		
		public LogicEditorActivity$14(LogicEditorActivity e, EditText a, boolean b, fn c, CustomAlertDialog d) {
			this.e = e;
			this.a = a;
			this.b = b;
			this.c = c;
			this.d = d;
		}
		
		@Override
		public void onClick(View view) {
			String text = a.getText().toString();
			
			if (b) { // numeric check
				try {
					double value = Double.parseDouble(text);
					if (Double.isNaN(value) || Double.isInfinite(value)) {
						text = "";
					}
				} catch (NumberFormatException ex) {
					ex.printStackTrace();
					text = "";
				}
			} else {
				
				if (text.length() > 0 && text.charAt(0) == '@') {
					text = " " + text;
				}
			}
			
			//	e.a(c, text);
			
			
			Context context = e.getApplicationContext();
			ki.a(context, a);
			
			
			d.dismiss();
		}
	}
	
	public class LogicEditorActivity$15 implements View.OnClickListener {
		
		final EditText a;
		final CustomAlertDialog b;
		final LogicEditorActivity c;
		
		public LogicEditorActivity$15(LogicEditorActivity c, EditText a, CustomAlertDialog b) {
			this.c = c;
			this.a = a;
			this.b = b;
		}
		
		@Override
		public void onClick(View view) {
			
			Context context = c.getApplicationContext();
			ki.a(context, a);
			
			
			b.dismiss();
		}
	}
	
	public class LogicEditorActivity$16 implements View.OnClickListener {
		
		final ViewGroup a;
		final fn b;
		final CustomAlertDialog c;
		final LogicEditorActivity d;
		
		public LogicEditorActivity$16(LogicEditorActivity d, ViewGroup a, fn b, CustomAlertDialog c) {
			this.d = d;
			this.a = a;
			this.b = b;
			this.c = c;
		}
		
		@Override
		public void onClick(View view) {
			int count = a.getChildCount();
			for (int i = 0; i < count; i++) {
				RadioButton radioButton = (RadioButton) a.getChildAt(i);
				if (radioButton.isChecked()) {
					d.a(b, radioButton.getText());
					break;
				}
			}
			c.dismiss();
		}
	}
	
	public class LogicEditorActivity$17 implements View.OnClickListener {
		
		final CustomAlertDialog a;
		final LogicEditorActivity b;
		
		public LogicEditorActivity$17(LogicEditorActivity b, CustomAlertDialog a) {
			this.b = b;
			this.a = a;
		}
		
		@Override
		public void onClick(View view) {
			a.dismiss();
		}
	}
	
	public class LogicEditorActivity$18 implements View.OnClickListener {
		
		final ViewGroup a;
		final fn b;
		final CustomAlertDialog c;
		final LogicEditorActivity d;
		
		public LogicEditorActivity$18(LogicEditorActivity activity, ViewGroup viewGroup, fn fnObj, CustomAlertDialog kdObj) {
			this.d = activity;
			this.a = viewGroup;
			this.b = fnObj;
			this.c = kdObj;
		}
		
		@Override
		public void onClick(View view) {
			int childCount = a.getChildCount();
			
			for (int i = 0; i < childCount; i++) {
				RadioButton rb = (RadioButton) a.getChildAt(i);
				if (rb.isChecked()) {
					
					Object tag = rb.getTag();
					d.a(b, tag);
					break;
				}
			}
			
			
			c.dismiss();
		}
	}
	
	public class LogicEditorActivity$19 implements View.OnClickListener {
		
		final CustomAlertDialog a;
		final LogicEditorActivity b;
		
		public LogicEditorActivity$19(LogicEditorActivity activity, CustomAlertDialog kdObj) {
			this.b = activity;
			this.a = kdObj;
		}
		
		@Override
		public void onClick(View view) {
			a.dismiss();
		}
	}
	
	public class LogicEditorActivity$20 implements hl.b {
		
		final fn a;
		final LogicEditorActivity b;
		
		public LogicEditorActivity$20(LogicEditorActivity b, fn a) {
			this.b = b;
			this.a = a;
		}
		
		@Override
		public void a(int p1) {
			if (p1 == 0) {
				b.a(a, (Object) "Color.TRANSPARENT");
			} else {
				String format = "0x%08X";
				Object[] args = new Object[1];
				args[0] = Integer.valueOf(p1 & 0xFFFFFFFF);
				String formatted = String.format(format, args);
				b.a(a, (Object) formatted);
			}
			
			
		}
	}
	
	public class LogicEditorActivity$21 implements View.OnClickListener {
		
		final ViewGroup a;
		final RadioGroup b;
		final LogicEditorActivity c;
		
		public LogicEditorActivity$21(LogicEditorActivity c, ViewGroup a, RadioGroup b) {
			this.c = c;
			this.a = a;
			this.b = b;
		}
		
		@Override
		public void onClick(View view) {
			int index = a.indexOfChild(view);
			RadioButton radioButton = (RadioButton) b.getChildAt(index);
			radioButton.setChecked(true);
		}
	}
	
	public class LogicEditorActivity$22 implements View.OnClickListener {
		
		final RadioGroup a;
		final fn b;
		final CustomAlertDialog c;
		final LogicEditorActivity d;
		
		public LogicEditorActivity$22(LogicEditorActivity d, RadioGroup a, fn b, CustomAlertDialog c) {
			this.d = d;
			this.a = a;
			this.b = b;
			this.c = c;
		}
		
		@Override
		public void onClick(View view) {
			int count = a.getChildCount();
			for (int i = 0; i < count; i++) {
				RadioButton radioButton = (RadioButton) a.getChildAt(i);
				if (radioButton.isChecked()) {
					d.a(b, radioButton.getTag());
					break;
				}
			}
			c.dismiss();
		}
	}
	
	public class LogicEditorActivity$24 implements View.OnClickListener {
		
		final CustomAlertDialog a;
		final LogicEditorActivity b;
		
		public LogicEditorActivity$24(LogicEditorActivity b, CustomAlertDialog a) {
			this.b = b;
			this.a = a;
		}
		
		@Override
		public void onClick(View view) {
			a.dismiss();
		}
	}
	
	public class LogicEditorActivity$25 implements SoundPool.OnLoadCompleteListener {
		
		final LogicEditorActivity a;
		
		public LogicEditorActivity$25(LogicEditorActivity activity) {
			this.a = activity;
		}
		
		@Override
		public void onLoadComplete(SoundPool soundPool, int sampleId, int status) {
			if (soundPool != null) {
				
				soundPool.play(
				sampleId, // sound ID
				1.0f,     // leftVolume
				1.0f,     // rightVolume
				1,        // priority
				0,        // loop
				1.0f      // rate
				);
			}
		}
	}
	
	public  class LogicEditorActivity$26 implements View.OnClickListener {
		
		private final LogicEditorActivity activity;
		private final SoundPool soundPool;
		
		public LogicEditorActivity$26(LogicEditorActivity activity, SoundPool soundPool) {
			this.activity = activity;
			this.soundPool = soundPool;
		}
		
		@Override
		public void onClick(View view) {
			
			mb soundManager = ma.c(activity.f);
			
			
			String soundFile = ((RadioButton) view).getText().toString();
			
			
			String path = soundManager.d(soundFile);
			
			
			soundPool.load(path, 1);
		}
	}
	
	public class LogicEditorActivity$27 implements View.OnClickListener {
		
		final RadioGroup a;
		final fn b;
		final CustomAlertDialog c;
		final LogicEditorActivity d;
		
		public LogicEditorActivity$27(LogicEditorActivity activity, RadioGroup rg, fn fnObj, CustomAlertDialog kdObj) {
			this.d = activity;
			this.a = rg;
			this.b = fnObj;
			this.c = kdObj;
		}
		
		@Override
		public void onClick(View view) {
			int childCount = a.getChildCount();
			for (int i = 0; i < childCount; i++) {
				RadioButton rb = (RadioButton) a.getChildAt(i);
				if (rb.isChecked()) {
					// FIX: Object cast → setArgValue wala method, image dialog nahi
					d.a(b, (Object) rb.getText().toString());
					break;
				}
			}
			c.dismiss();
		}
	}
	
	public class LogicEditorActivity$28 implements View.OnClickListener {
		
		final CustomAlertDialog a; // Dialog
		final LogicEditorActivity b;
		
		public LogicEditorActivity$28(LogicEditorActivity activity, CustomAlertDialog dialog) {
			this.b = activity;
			this.a = dialog;
		}
		
		@Override
		public void onClick(View view) {
			
			a.dismiss();
		}
	}
	
	public class LogicEditorActivity$29 implements View.OnClickListener {
		
		final ViewGroup a; // Parent container
		final RadioGroup b; // RadioGroup to select
		final LogicEditorActivity c;
		
		public LogicEditorActivity$29(LogicEditorActivity activity, ViewGroup container, RadioGroup radioGroup) {
			this.c = activity;
			this.a = container;
			this.b = radioGroup;
		}
		
		@Override
		public void onClick(View view) {
			
			int index = a.indexOfChild(view);
			
			
			RadioButton rb = (RadioButton) b.getChildAt(index);
			rb.setChecked(true);
		}
	}
	
	public class LogicEditorActivity$30 implements View.OnClickListener {
		
		final RadioGroup a; // RadioGroup
		final fn b;          // fn object to update
		final CustomAlertDialog c;          // Dialog
		final LogicEditorActivity d;
		
		public LogicEditorActivity$30(LogicEditorActivity activity, RadioGroup rg, fn fnObj, CustomAlertDialog dialog) {
			this.d = activity;
			this.a = rg;
			this.b = fnObj;
			this.c = dialog;
		}
		
		@Override
		public void onClick(View view) {
			int count = a.getChildCount();
			for (int i = 0; i < count; i++) {
				RadioButton rb = (RadioButton) a.getChildAt(i);
				if (rb.isChecked()) {
					Object tag = rb.getTag();
					if (tag != null) {
						d.a(b, tag);
					}
					break;
				}
			}
			c.dismiss();
		}
	}
	
	public class LogicEditorActivity$31 implements View.OnClickListener {
		
		final CustomAlertDialog a; // Dialog
		final LogicEditorActivity b;
		
		public LogicEditorActivity$31(LogicEditorActivity activity, CustomAlertDialog dialog) {
			this.b = activity;
			this.a = dialog;
		}
		
		@Override
		public void onClick(View view) {
			a.dismiss();
		}
	}
	
	public class LogicEditorActivity$32 implements View.OnClickListener {
		
		final RadioGroup a; // RadioGroup
		final fn b;          // fn object to update
		final CustomAlertDialog c;          // Dialog
		final LogicEditorActivity d;
		
		public LogicEditorActivity$32(LogicEditorActivity activity, RadioGroup rg, fn fnObj, CustomAlertDialog dialog) {
			this.d = activity;
			this.a = rg;
			this.b = fnObj;
			this.c = dialog;
		}
		
		@Override
		public void onClick(View view) {
			int count = a.getChildCount();
			for (int i = 0; i < count; i++) {
				RadioButton rb = (RadioButton) a.getChildAt(i);
				if (rb.isChecked()) {
					d.a(b, (Object) rb.getText().toString());   // ← explicit Object cast!
					break;
				}
			}
			c.dismiss();
		}
	}
	
	public class LogicEditorActivity$33 implements View.OnClickListener {
		
		final CustomAlertDialog a; // Dialog
		final LogicEditorActivity b;
		
		public LogicEditorActivity$33(LogicEditorActivity activity, CustomAlertDialog dialog) {
			this.b = activity;
			this.a = dialog;
		}
		
		@Override
		public void onClick(View view) {
			a.dismiss();
		}
	}
	
	public  class LogicEditorActivity$34 implements Runnable {
		
		final LogicEditorActivity a;
		
		public LogicEditorActivity$34(LogicEditorActivity activity) {
			this.a = activity;
		}
		
		@Override
		public void run() {
			b task = new b(a, a.getApplicationContext());
			task.execute();
		}
	}
	
	public  class LogicEditorActivity$35 implements View.OnClickListener {
		
		final lr a;
		final MoreBlockCollectionBean b;
		final EditText c;
		final CustomAlertDialog d;
		final LogicEditorActivity e;
		
		public LogicEditorActivity$35(LogicEditorActivity e, lr a, MoreBlockCollectionBean b, EditText c, CustomAlertDialog d) {
			this.e = e;
			this.a = a;
			this.b = b;
			this.c = c;
			this.d = d;
		}
		
		@Override
		public void onClick(View view) {
			if (!a.a()) {
				return;
			}
			
			
			String spec = b.spec;
			if (spec.contains(" ")) {
				int index = spec.indexOf(" ");
				spec = spec.substring(index);
			} else {
				spec = "";
			}
			
			
			String newSpec = c.getText().toString() + spec;
			b.spec = newSpec;
			
			
			LogicEditorActivity.a(e, b);
			
			
			Context context = e.getApplicationContext();
			ki.a(context, c);
			
			
			d.dismiss();
		}
	}
	
	public  class LogicEditorActivity$36 implements View.OnClickListener {
		
		final EditText a;
		final CustomAlertDialog b;
		final LogicEditorActivity c;
		
		public LogicEditorActivity$36(LogicEditorActivity c, EditText a, CustomAlertDialog b) {
			this.c = c;
			this.a = a;
			this.b = b;
		}
		
		@Override
		public void onClick(View view) {
			
			Context context = c.getApplicationContext();
			ki.a(context, a);
			
			
			b.dismiss();
		}
	}
	
	public class LogicEditorActivity$37 implements View.OnClickListener {
		
		final MoreBlockCollectionBean a;
		final CustomAlertDialog b;
		final LogicEditorActivity c;
		
		public LogicEditorActivity$37(LogicEditorActivity c, MoreBlockCollectionBean a, CustomAlertDialog b) {
			this.c = c;
			this.a = a;
			this.b = b;
		}
		
		@Override
		public void onClick(View view) {
			
			Iterator<Pair<Integer, String>> it1 = LogicEditorActivity.e(c).iterator();
			while (it1.hasNext()) {
				Pair<Integer, String> pair = it1.next();
				lw obj = ma.a(c.f);
				obj.a(c.getJavaName(), pair.first.intValue(), pair.second);
			}
			
			
			Iterator<Pair<Integer, String>> it2 = LogicEditorActivity.f(c).iterator();
			while (it2.hasNext()) {
				Pair<Integer, String> pair = it2.next();
				lw obj = ma.a(c.f);
				obj.b(c.getJavaName(), pair.first.intValue(), pair.second);
			}
			
			
			Iterator<ProjectResourceBean> it3 = LogicEditorActivity.g(c).iterator();
			while (it3.hasNext()) {
				ProjectResourceBean res = it3.next();
				LogicEditorActivity.a(c, res.resName);
			}
			
			
			Iterator<ProjectResourceBean> it4 = LogicEditorActivity.h(c).iterator();
			while (it4.hasNext()) {
				ProjectResourceBean res = it4.next();
				LogicEditorActivity.b(c, res.resName);
			}
			
			
			Iterator<ProjectResourceBean> it5 = LogicEditorActivity.i(c).iterator();
			while (it5.hasNext()) {
				ProjectResourceBean res = it5.next();
				LogicEditorActivity.c(c, res.resName);
			}
			
			
			LogicEditorActivity.b(c, a);
			b.dismiss();
		}
	}
	
	public  class LogicEditorActivity$38 implements View.OnClickListener {
		
		private final CustomAlertDialog a;
		private final LogicEditorActivity b;
		
		public LogicEditorActivity$38(LogicEditorActivity activity, CustomAlertDialog dialog) {
			this.b = activity;
			this.a = dialog;
		}
		
		@Override
		public void onClick(View v) {
			
			a.dismiss();
		}
	}
	
	public  class LogicEditorActivity$39 implements View.OnClickListener {
		
		private final CustomAlertDialog a; // Dialog reference
		private final LogicEditorActivity b; // Outer activity reference
		
		public LogicEditorActivity$39(LogicEditorActivity activity, CustomAlertDialog dialog) {
			this.b = activity;
			this.a = dialog;
		}
		
		@Override
		public void onClick(View v) {
			
			if (ki.a()) {
				return;
			}
			
			
			int selectedIndex = b.q.a;
			if (selectedIndex < 0) {
				return;
			}
			
			
			MoreBlockCollectionBean bean = (MoreBlockCollectionBean) b.r.get(selectedIndex);
			
			
			LogicEditorActivity.c(b, bean);
			
			
			a.dismiss();
		}
	}
	
	public  class LogicEditorActivity$40 implements View.OnClickListener {
		
		private final CustomAlertDialog a; // The dialog to dismiss
		private final LogicEditorActivity b; // Outer activity reference
		
		public LogicEditorActivity$40(LogicEditorActivity activity, CustomAlertDialog dialog) {
			this.b = activity;
			this.a = dialog;
		}
		
		@Override
		public void onClick(View v) {
			a.dismiss(); // Close the dialog
		}
	}
	
	public  class LogicEditorActivity$41 implements View.OnClickListener {
		
		final lf a;
		final EditText b;
		final fm c;
		final CustomAlertDialog d;
		final LogicEditorActivity e;
		
		public LogicEditorActivity$41(LogicEditorActivity e, lf a, EditText b, fm c, CustomAlertDialog d) {
			this.e = e;
			this.a = a;
			this.b = b;
			this.c = c;
			this.d = d;
		}
		
		@Override
		public void onClick(View view) {
			
			if (a.a()) {
				
				LogicEditorActivity.a(e, b.getText().toString(), c);
				
				
				Context context = e.getApplicationContext();
				ki.a(context, b);
				
				
				d.dismiss();
			}
		}
	}
	
	public  class LogicEditorActivity$42 implements View.OnClickListener {
		
		final EditText a;
		final CustomAlertDialog b;
		final LogicEditorActivity c;
		
		public LogicEditorActivity$42(LogicEditorActivity c, EditText a, CustomAlertDialog b) {
			this.c = c;
			this.a = a;
			this.b = b;
		}
		
		@Override
		public void onClick(View view) {
			
			Context context = c.getApplicationContext();
			ki.a(context, a);
			
			
			b.dismiss();
		}
	}
	
	public class LogicEditorActivity$43 implements View.OnClickListener {
		
		final RadioGroup a;
		final EditText b;
		final lr c;
		final CustomAlertDialog d;
		final LogicEditorActivity e;
		
		public LogicEditorActivity$43(LogicEditorActivity activity, RadioGroup radioGroup, EditText editText, lr lrObj, CustomAlertDialog kdObj) {
			this.e = activity;
			this.a = radioGroup;
			this.b = editText;
			this.c = lrObj;
			this.d = kdObj;
		}
		
		@Override
		public void onClick(View view) {
			int checkedId = a.getCheckedRadioButtonId();
			int value = 1; // default
			String typeName = "double";
			
			if (checkedId == com.nexusteam.blacklogics.R.id.rb_boolean) {
				value = 0;
				typeName = "boolean";
			} else if (checkedId == com.nexusteam.blacklogics.R.id.rb_int) {
				value = 1;
				typeName = "double";
			} else if (checkedId == com.nexusteam.blacklogics.R.id.rb_string) {
				value = 2;
				typeName = "String";
			} else if (checkedId == com.nexusteam.blacklogics.R.id.rb_map) {
				value = 3;
				typeName = "HashMap<String, Object>";
			} else if (checkedId == com.nexusteam.blacklogics.R.id.rb_int32) {
				value = 4;
				typeName = "int";
			} else if (checkedId == com.nexusteam.blacklogics.R.id.rb_float) {
				value = 5;
				typeName = "float";
			} else if (checkedId == com.nexusteam.blacklogics.R.id.rb_long) {
				value = 6;
				typeName = "long";
			} else if (checkedId == com.nexusteam.blacklogics.R.id.rb_char) {
				value = 7;
				typeName = "char";
			} else if (checkedId == com.nexusteam.blacklogics.R.id.rb_byte) {
				value = 8;
				typeName = "byte";
			} else if (checkedId == com.nexusteam.blacklogics.R.id.rb_short) {
				value = 9;
				typeName = "short";
			}
			
			String text = b.getText().toString();
			
			if (!c.a()) { 
				return;
			}
			
			e.a(value, text);
			
			// save variable
			//	ProjectLogicRepository.saveVariable(e.activityName, typeName, text);
			
			Context context = e.getApplicationContext();
			ki.a(context, b);
			
			
			d.dismiss();
		}
	}
	
	public class LogicEditorActivity$44 implements View.OnClickListener {
		
		final EditText a;
		final CustomAlertDialog b;
		final LogicEditorActivity c;
		
		public LogicEditorActivity$44(LogicEditorActivity c, EditText a, CustomAlertDialog b) {
			this.c = c;
			this.a = a;
			this.b = b;
		}
		
		@Override
		public void onClick(View view) {
			
			Context context = c.getApplicationContext();
			ki.a(context, a);
			
			
			b.dismiss();
		}
	}
	
	public  class LogicEditorActivity$45 implements View.OnClickListener {
		
		private final ViewGroup a;
		private final CustomAlertDialog b;
		private final LogicEditorActivity c;
		
		public LogicEditorActivity$45(LogicEditorActivity activity, ViewGroup viewGroup, CustomAlertDialog dialog) {
			this.c = activity;
			this.a = viewGroup;
			this.b = dialog;
		}
		
		@Override
		public void onClick(View v) {
			int childCount = a.getChildCount();
			
			for (int i = 0; i < childCount; i++) {
				RadioButton radio = (RadioButton) a.getChildAt(i);
				
				if (radio.isChecked()) {
					
					boolean exists = c.e.a(radio.getText().toString());
					
					if (!exists) {
						
						lw lwObject = ma.a(c.f);
						String javaName = c.getJavaName();
						String radioText = radio.getText().toString();
						String uniqueName = c.g + "_" + c.h;
						
						
						boolean result = lwObject.a(javaName, radioText, uniqueName);
						
						if (!result) {
							
							c.b(radio.getText().toString());
						} else {
							
							Context context = c.getApplicationContext();
							String msg = StringResourceManager.a().a(context, com.nexusteam.blacklogics.R.string.block_fileutil_write_tail);
							Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
							return;
						}
					} else {
						
						Context context = c.getApplicationContext();
						String msg = StringResourceManager.a().a(context, com.nexusteam.blacklogics.R.string.block_fileutil_write_tail);
						Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
						return;
					}
					break;
				}
			}
			
			
			b.dismiss();
		}
	}
	
	public class LogicEditorActivity$46 implements View.OnClickListener {
		
		private final ViewGroup a;
		private final CustomAlertDialog b;
		private final LogicEditorActivity c;
		
		public LogicEditorActivity$46(LogicEditorActivity activity, ViewGroup viewGroup, CustomAlertDialog dialog) {
			this.c = activity;
			this.a = viewGroup;
			this.b = dialog;
		}
		
		@Override
		public void onClick(View v) {
			int childCount = a.getChildCount();
			
			for (int i = 0; i < childCount; i++) {
				RadioButton radio = (RadioButton) a.getChildAt(i);
				
				if (radio.isChecked()) {
					int type = (Integer) radio.getTag();  // 0-6
					String name = radio.getText().toString();
					
					if (type < 100) {
						ma.a(c.f).f(c.getJavaName(), name);
					} else {
						ma.a(c.f).g(c.getJavaName(), name);
					}
					// REMOVED: BlockStorage.removeVariable / ProjectLogicRepository.removeVariable
					break;
				}
			}
			
			
			c.a(0, -1147626);  // variable palette refresh
			b.dismiss();
		}
	}
	
	public class b extends jq {
		final LogicEditorActivity a;
		
		public b(LogicEditorActivity var1, Context var2) {
			super(var2);
			this.a = var1;
			var1.a((jq)this);
		}
		
		public void a() {
			this.publishProgress(new String[]{"Now saving.."});
			this.a.t();
		}
		
		public void a(String var1) {
			Toast.makeText(this.h, StringResourceManager.a().a(this.a.getApplicationContext(), com.nexusteam.blacklogics.R.string.common_error_failed_to_save), 0).show();
			this.a.o();
		}
		
		public void b() {
			this.a.o();
			this.a.finish();
		}
	}
}
