package com.nexusteam.internal.editor.manage.projects;
import com.nexusteam.internal.StringResourceManager;

import com.nexusteam.blacklogics.R;

import com.nexusteam.internal.fe;
import com.nexusteam.internal.hl;
import com.nexusteam.internal.jq;
import com.nexusteam.internal.kf;
import com.nexusteam.internal.kh;
import com.nexusteam.internal.ki;
import com.nexusteam.internal.kj;
import com.nexusteam.internal.kk;
import com.nexusteam.internal.kp;
import com.nexusteam.internal.kq;
import com.nexusteam.internal.kr;
import com.nexusteam.internal.ky;
import com.nexusteam.internal.kz;
import com.nexusteam.internal.ld;
import com.nexusteam.internal.lm;
import com.nexusteam.internal.ln;
import com.nexusteam.internal.mc;
import com.nexusteam.internal.lib.base.BaseAppCompatActivity;

import com.nexusteam.blacklogics.development.Complex;
import com.nexusteam.blacklogics.generator.source.ResourceManager;
import com.nexusteam.blacklogics.sdk.layouteditor.MaterialColorSync;
import com.nexusteam.blacklogics.manager.ActivityManager;
import com.nexusteam.blacklogics.model.DataModel;
import com.nexusteam.blacklogics.project.CreateProjectManager;
import com.nexusteam.internal.os.layouteditor.util.TheBlockLogicsUtil;

import android.animation.Animator;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import androidx.core.content.FileProvider;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.color.DynamicColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import android.content.res.Configuration;
import android.graphics.Color;
import android.view.ViewGroup;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.NumberPicker;
import android.widget.TextView;

//import com.google.android.gms.analytics.HitBuilders;
// FirebaseAnalytics import REMOVED

import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class MyProjectSettingActivity extends BaseAppCompatActivity implements View.OnClickListener {
	
	/** Set false to always use the static palette. */
	private static final boolean USE_DYNAMIC_COLORS = true;

	private View root;
	private AppBarLayout appBar;
	private View vscroll;
	private ExtendedFloatingActionButton fab;

	// seed + Material varieties
	private int seedColor;
	private View seedSwatch;
	private EditText seedHex;
	private LinearLayout varietiesRow;

	private ld A;
	int c;
	int d;
	int e;
	int f;
	boolean g;
	
	private String k;
	private TextInputLayout l;
	private TextInputLayout m;
	private TextInputLayout n;
	private EditText o;
	private EditText p;
	private EditText q;
	private LinearLayout r;
	private ImageView s;
	private ImageView t;
	private LinearLayout u;
	private ImageView v;
	private TextView w;
	private TextView x;
	private lm y;
	private ln z;
	
	private final String[] h = {"color_accent", "color_primary", "color_primary_dark", "color_control_highlight", "color_control_normal"};
	private final String[] i = {"colorAccent", "colorPrimary", "colorPrimaryDark", "colorControlHighlight", "colorControlNormal"};
	private int[] j = new int[this.h.length];
	
	private boolean B = false;
	private boolean C = false;
	private boolean D = false;
	
	int f1608a = 1;
	int b = 1;
	
	@Override
	public void onCreate(Bundle bundle) {
		if (USE_DYNAMIC_COLORS) com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
		super.onCreate(bundle);
		
		WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
		boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
		== Configuration.UI_MODE_NIGHT_YES;
		WindowInsetsControllerCompat bars =
		WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
		bars.setAppearanceLightStatusBars(!night);
		bars.setAppearanceLightNavigationBars(!night);
		
		setContentView(R.layout.myproject_setting);
		if (!super.n()) {
			finish();
		}
		setupShell();
		this.k = getIntent().getStringExtra("sc_id");
		this.C = getIntent().getBooleanExtra("is_update", false);
		this.D = getIntent().getBooleanExtra("advanced_open", false);
		
		((TextView) findViewById(R.id.tv_change_icon)).setText(
		kq.a().a(this, R.string.myprojects_settings_description_change_icon));
		
		findViewById(R.id.contents).setOnClickListener(this);
		findViewById(R.id.app_icon_layout).setOnClickListener(this);
		findViewById(R.id.advanced_setting).setOnClickListener(this);
		
		this.w = (TextView) findViewById(R.id.ver_code);
		this.w.setOnClickListener(this);
		this.x = (TextView) findViewById(R.id.ver_name);
		this.x.setOnClickListener(this);
		
		this.l = (TextInputLayout) findViewById(R.id.ti_app_name);
		this.m = (TextInputLayout) findViewById(R.id.ti_package_name);
		this.n = (TextInputLayout) findViewById(R.id.ti_project_name);
		this.l.setHint(kq.a().a(this, R.string.myprojects_settings_hint_enter_application_name));
		this.m.setHint(kq.a().a(this, R.string.myprojects_settings_hint_enter_package_name));
		this.n.setHint(kq.a().a(this, R.string.myprojects_settings_hint_enter_project_name));
		
		this.o = (EditText) findViewById(R.id.et_app_name);
		this.p = (EditText) findViewById(R.id.et_package_name);
		this.q = (EditText) findViewById(R.id.et_project_name);
		
		((TextView) findViewById(R.id.tv_advanced_settings)).setText(
		kq.a().a(this, R.string.myprojects_settings_title_advanced_settings));
		
		this.v = (ImageView) findViewById(R.id.app_icon);
		
		this.A = new ld(getApplicationContext(), this.l);
		this.y = new lm(getApplicationContext(), this.m);
		this.z = new ln(getApplicationContext(), this.n);
		
		this.p.setPrivateImeOptions("defaultInputmode=english;");
		this.q.setPrivateImeOptions("defaultInputmode=english;");
		
		this.p.setOnFocusChangeListener(new View.OnFocusChangeListener() {
			@Override
			public void onFocusChange(View view, boolean hasFocus) {
				if (hasFocus) {
					EditText editText = (EditText) view;
					if (MyProjectSettingActivity.this.g
					|| editText.getText().toString().trim().contains("com.my.newproject")) {
						return;
					}
					MyProjectSettingActivity.this.j();
				}
			}
		});
		
		this.r = (LinearLayout) findViewById(R.id.layout_theme_colors);
		this.s = (ImageView) findViewById(R.id.img_theme_color_help);
		this.s.setOnClickListener(this);
		this.t = (ImageView) findViewById(R.id.img_color_guide);
		this.u = (LinearLayout) findViewById(R.id.advanced_setting_layout);
		// OK / Cancel are the FAB and the toolbar back arrow now.
		
		this.j[0] = getResources().getColor(R.color.color_accent);
		this.j[1] = getResources().getColor(R.color.color_primary);
		this.j[2] = getResources().getColor(R.color.color_primary_dark);
		this.j[3] = getResources().getColor(R.color.color_control_highlight);
		this.j[4] = getResources().getColor(R.color.color_control_normal);
		
		for (int idx = 0; idx < this.h.length; idx++) {
			a colorRow = new a(this, idx);   // getApplicationContext() ki jagah
			colorRow.c.setText(this.i[idx]);
			setSwatch(colorRow.b, -1);
			this.r.addView(colorRow);
			colorRow.setOnClickListener(new View.OnClickListener() {
				@Override
				public void onClick(View view) {
					if (ki.a()) return;
					MyProjectSettingActivity.this.b(((Integer) view.getTag()).intValue());
				}
			});
		}
		

		
		if (this.C) {
			setBarTitle(kq.a().a(getApplicationContext(), R.string.myprojects_settings_actionbar_title_project_settings));
			setSaveLabel(kq.a().a(this, R.string.myprojects_settings_button_save));
			HashMap<String, Object> mapA = mc.a(this.k);
			this.p.setText(kr.c(mapA, "my_sc_pkg_name"));
			this.q.setText(kr.c(mapA, "my_ws_name"));
			this.o.setText(kr.c(mapA, "my_app_name"));
			this.f1608a = a(kr.c(mapA, "sc_ver_code"), 1);
			e(kr.c(mapA, "sc_ver_name"));
			this.w.setText(kr.c(mapA, "sc_ver_code"));
			this.x.setText(kr.c(mapA, "sc_ver_name"));
			this.B = kr.b(mapA, "custom_icon");
			if (this.B) {
				if (Build.VERSION.SDK_INT >= 24) {
					this.v.setImageURI(FileProvider.getUriForFile(
					getApplicationContext(),
					getApplicationContext().getPackageName() + ".provider",
					e()));
				} else {
					this.v.setImageURI(Uri.fromFile(e()));
				}
			}
			for (int idx = 0; idx < this.h.length; idx++) {
				this.j[idx] = kr.a(mapA, this.h[idx], this.j[idx]);
			}
			c();
		} else {
			setBarTitle(kq.a().a(getApplicationContext(), R.string.myprojects_settings_actionbar_title_new_projet));
			setSaveLabel(kq.a().a(this, R.string.myprojects_settings_button_create_app));
			String stringExtra = getIntent().getStringExtra("my_ws_name");
			String stringExtra2 = getIntent().getStringExtra("my_sc_pkg_name");
			if (this.k == null || this.k.equals("")) {
				this.k = mc.c();
				stringExtra = mc.d();
				stringExtra2 = "com.my." + stringExtra.toLowerCase();
			}
			this.p.setText(stringExtra2);
			this.q.setText(stringExtra);
			this.o.setText(getIntent().getStringExtra("my_app_name"));
			
			String stringExtra3 = getIntent().getStringExtra("sc_ver_code");
			String stringExtra4 = getIntent().getStringExtra("sc_ver_name");
			if (stringExtra3 == null || stringExtra3.isEmpty()) stringExtra3 = "1";
			if (stringExtra4 == null || stringExtra4.isEmpty()) stringExtra4 = "1.0";
			this.f1608a = a(stringExtra3, 1);
			e(stringExtra4);
			this.w.setText(stringExtra3);
			this.x.setText(stringExtra4);
			this.B = getIntent().getBooleanExtra("custom_icon", false);
			if (this.B) {
				if (Build.VERSION.SDK_INT >= 24) {
					this.v.setImageURI(FileProvider.getUriForFile(
					getApplicationContext(),
					getApplicationContext().getPackageName() + ".provider",
					e()));
				} else {
					this.v.setImageURI(Uri.fromFile(e()));
				}
			}
			c();
		}
		// Material Manager palette -> these five theme colours (single source of truth)
		syncThemeColorsFromMaterialManager();
		wireSeedSection();
		
		if (this.D) {
			this.u.setVisibility(View.VISIBLE);
			findViewById(R.id.icon).setRotation(180.0f);
			this.p.requestFocus();
		}
	}
	
	// ------------------------------------------------------------------
	// Full-activity chrome
	// ------------------------------------------------------------------
	
	private void setupShell() {
		root = findViewById(R.id.root);
		appBar = (AppBarLayout) findViewById(R.id.app_bar);
		vscroll = findViewById(R.id.vscroll);
		fab = (ExtendedFloatingActionButton) findViewById(R.id.fab_save);
		applyInsets();
		
		MaterialToolbar toolbar = (MaterialToolbar) findViewById(R.id.toolbar);
		if (toolbar != null) {
			toolbar.setNavigationOnClickListener(new View.OnClickListener() {
				@Override
				public void onClick(View view) {
					finish();
				}
			});
		}
		if (fab != null) fab.setOnClickListener(this);
	}
	
	private void applyInsets() {
		ViewCompat.setOnApplyWindowInsetsListener(root, new OnApplyWindowInsetsListener() {
			@Override
			public WindowInsetsCompat onApplyWindowInsets(View v, WindowInsetsCompat insets) {
				Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars()
				| WindowInsetsCompat.Type.displayCutout());
				appBar.setPadding(sb.left, sb.top, sb.right, 0);
				vscroll.setPadding(dp(16) + sb.left, dp(8), dp(16) + sb.right,
				dp(96) + sb.bottom);
				CoordinatorLayout.LayoutParams lp =
				(CoordinatorLayout.LayoutParams) fab.getLayoutParams();
				lp.bottomMargin = dp(16) + sb.bottom;
				lp.rightMargin = dp(16) + sb.right;
				lp.leftMargin = dp(16) + sb.left;
				fab.setLayoutParams(lp);
				return insets;
			}
		});
	}
	
	private void setBarTitle(String title) {
		MaterialToolbar toolbar = (MaterialToolbar) findViewById(R.id.toolbar);
		if (toolbar != null) toolbar.setTitle(title);
	}
	
	private void setSaveLabel(String label) {
		if (fab != null) fab.setText(label);
	}
	
	private void snack(int res) {
		if (root != null) Snackbar.make(root, res, Snackbar.LENGTH_SHORT).show();
	}
	
	private int dp(int v) {
		return Math.round(v * getResources().getDisplayMetrics().density);
	}
	
	// ------------------------------------------------------------------
	// Seed colour + Material varieties (7 tones)
	// ------------------------------------------------------------------
	
	private void wireSeedSection() {
		seedSwatch = findViewById(R.id.seed_swatch);
		seedHex = (EditText) findViewById(R.id.et_seed_hex);
		varietiesRow = (LinearLayout) findViewById(R.id.layout_varieties);
		
		seedColor = this.j[1];
		refreshSeedUi();
		buildVarieties();
		
		seedSwatch.setOnClickListener(this);
		findViewById(R.id.btn_seed_gen).setOnClickListener(this);
		findViewById(R.id.btn_seed_random).setOnClickListener(this);
		findViewById(R.id.btn_seed_reset).setOnClickListener(this);
	}
	
	private void refreshSeedUi() {
		if (seedHex != null) seedHex.setText(hex(seedColor));
		if (seedSwatch != null) setSwatch(seedSwatch, seedColor);
		TextView tv = (TextView) findViewById(R.id.tv_seed_hex);
		if (tv != null) tv.setText(hex(seedColor));
	}
	
	/** Seven tonal steps derived from the seed — tap one to make it the primary. */
	private void buildVarieties() {
		if (varietiesRow == null) return;
		varietiesRow.removeAllViews();
		
		final int[] tones = tonalPalette(seedColor);
		for (int idx = 0; idx < tones.length; idx++) {
			final int color = tones[idx];
			View cell = new View(this);
			LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(44), dp(44));
			lp.setMargins(dp(4), 0, dp(4), 0);
			cell.setLayoutParams(lp);
			cell.setContentDescription(hex(color));
			setSwatch(cell, color);
			cell.setOnClickListener(new View.OnClickListener() {
				@Override
				public void onClick(View view) {
					applySeed(color);
					snack(R.string.mps_seed_done);
				}
			});
			cell.setOnLongClickListener(new View.OnLongClickListener() {
				@Override
				public boolean onLongClick(View view) {
					copyHex(color);
					return true;
				}
			});
			varietiesRow.addView(cell);
		}
	}
	
	private void pickSeedColor() {
		View viewA = kp.a((Context) getApplicationContext(), R.layout.color_picker_reuse);
		viewA.setAnimation(AnimationUtils.loadAnimation(getApplicationContext(), R.anim.abc_fade_in));
		hl hlVar = new hl(viewA, this, seedColor, false, false);
		hlVar.a(new hl.b() {
			@Override
			public void a(int color) {
				applySeed(color);
			}
		});
		hlVar.setAnimationStyle(R.anim.abc_fade_in);
		hlVar.showAtLocation(viewA, 17, 0, 0);
	}
	
	/** Seed -> the five legacy theme colours, then repaint everything. */
	private void applySeed(int seed) {
		int[] tones = tonalPalette(seed);
		this.j[1] = seed;            // colorPrimary
		this.j[2] = tones[5];        // colorPrimaryDark
		this.j[0] = accentOf(seed);  // colorAccent
		this.j[3] = tones[0];        // colorControlHighlight
		this.j[4] = tones[3];        // colorControlNormal
		seedColor = seed;
		c();
		refreshSeedUi();
		buildVarieties();
	}
	
	private void generateFromSeed() {
		String raw = seedHex == null ? "" : seedHex.getText().toString().trim();
		if (raw.length() > 0) {
			try {
				applySeed(Color.parseColor(raw.startsWith("#") ? raw : "#" + raw));
			} catch (Exception e) {
				snack(R.string.mps_seed_bad);
				return;
			}
		} else {
			applySeed(seedColor);
		}
		snack(R.string.mps_seed_done);
	}
	
	private void randomSeed() {
		float[] hsv = {
			(float) (Math.random() * 360f),
			0.45f + (float) Math.random() * 0.35f,
			0.55f + (float) Math.random() * 0.30f
		};
		applySeed(Color.HSVToColor(hsv));
		snack(R.string.mps_seed_done);
	}
	
	private void resetTheme() {
		this.j[0] = getResources().getColor(R.color.color_accent);
		this.j[1] = getResources().getColor(R.color.color_primary);
		this.j[2] = getResources().getColor(R.color.color_primary_dark);
		this.j[3] = getResources().getColor(R.color.color_control_highlight);
		this.j[4] = getResources().getColor(R.color.color_control_normal);
		seedColor = this.j[1];
		c();
		refreshSeedUi();
		buildVarieties();
		snack(R.string.mps_reset_done);
	}
	
	private void copyHex(int color) {
		android.content.ClipboardManager cm =
		(android.content.ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
		if (cm == null) return;
		cm.setPrimaryClip(android.content.ClipData.newPlainText("hex", hex(color)));
		snack(R.string.mps_copied);
	}
	
	/** Seven tones (light -> dark) of the seed hue, Material-style. */
	private static int[] tonalPalette(int seed) {
		float[] hsl = new float[3];
		Color.colorToHSV(seed, hsl);
		float hue = hsl[0];
		float sat = Math.min(0.85f, Math.max(0.22f, hsl[1]));
		float[] tones = {0.94f, 0.84f, 0.72f, 0.58f, 0.44f, 0.30f, 0.18f};
		int[] out = new int[tones.length];
		for (int i = 0; i < tones.length; i++) {
			out[i] = Color.HSVToColor(new float[]{hue, sat, tones[i]});
		}
		return out;
	}
	
	/** Secondary hue for colorAccent — rotated away from the seed. */
	private static int accentOf(int seed) {
		float[] hsl = new float[3];
		Color.colorToHSV(seed, hsl);
		hsl[0] = (hsl[0] + 55f) % 360f;
		hsl[1] = Math.min(0.90f, Math.max(0.35f, hsl[1] * 0.85f + 0.12f));
		hsl[2] = Math.min(0.80f, Math.max(0.45f, hsl[2]));
		return Color.HSVToColor(hsl);
	}
	
	/** Round colour swatch with a thin outline (so white/very light colours stay visible). */
	private void setSwatch(View view, int color) {
		android.graphics.drawable.GradientDrawable swatch = new android.graphics.drawable.GradientDrawable();
		swatch.setShape(android.graphics.drawable.GradientDrawable.OVAL);
		swatch.setColor(color);
		swatch.setStroke((int) getResources().getDisplayMetrics().density,
				com.google.android.material.color.MaterialColors.getColor(view,
						com.google.android.material.R.attr.colorOutline, 0x33000000));
		view.setBackground(swatch);
	}
	
	private void c() {
		for (int idx = 0; idx < this.j.length; idx++) {
			setSwatch(((a) this.r.getChildAt(idx)).b, this.j[idx]);
		}
	}

	/**
	 * Pull the Material Manager palette into the five project theme colours so
	 * both screens always show the same values. Does nothing when the project has
	 * no saved Material theme.
	 */
	private void syncThemeColorsFromMaterialManager() {
		try {
			int[] palette = MaterialColorSync.projectColors(this.k);
			if (palette == null || palette.length != this.j.length) return;
			for (int idx = 0; idx < this.j.length; idx++) {
				this.j[idx] = palette[idx];
			}
			c();
		} catch (Throwable ignored) {
		}
	}
	
	private void b(final int index) {
		View viewA = kp.a((Context) this, R.layout.color_picker_reuse);
		viewA.setAnimation(AnimationUtils.loadAnimation(this, R.anim.abc_fade_in));
		hl hlVar = new hl(viewA, this, this.j[index], false, false);
		hlVar.a(new hl.b() {
			@Override
			public void a(int color) {
				MyProjectSettingActivity.this.j[index] = color;
				MyProjectSettingActivity.this.c();
			}
		});
		hlVar.setAnimationStyle(R.anim.abc_fade_in);
		hlVar.showAtLocation(viewA, 17, 0, 0);
	}
	
	private int a(String str, int def) {
		try {
			return Integer.valueOf(str).intValue();
		} catch (Exception unused) {
			return def;
		}
	}
	
	@Override
	public void onStart() {
		super.onStart();
		kk kkVar = new kk();
		kkVar.c(fe.q() + File.separator + this.k);
		kkVar.c(fe.r() + File.separator + this.k);
		kkVar.c(fe.s() + File.separator + this.k);
		kkVar.c(fe.t() + File.separator + this.k);
		File fileE = e();
		if (fileE.exists()) return;
		try {
			fileE.createNewFile();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	@Override
	public void onResume() {
		super.onResume();
		if (!super.n()) {
			finish();
		}
		//  this.J.setScreenName(getClass().getSimpleName());
		// this.J.send(new HitBuilders.ScreenViewBuilder().build());
	}
	
	@Override
	public void onActivityResult(int requestCode, int resultCode, Intent intent) {
		super.onActivityResult(requestCode, resultCode, intent);
		
		if (requestCode != 207) {
			if (requestCode == 216 && resultCode == -1) {
				Bundle extras = intent != null ? intent.getExtras() : null;
				if (extras != null) {
					try {
						Bitmap bitmap = (Bitmap) extras.getParcelable("data");
						this.v.setImageBitmap(bitmap);
						this.B = true;
						a(bitmap, d());
					} catch (Exception unused) {
					}
				}
			}
			return;
		}
		
		if (resultCode != -1 || intent == null) return;
		Uri data = intent.getData();
		if (data == null) return;
		
		String strA = kz.a(getApplicationContext(), data);
		Bitmap bitmapA = kh.a(strA, 96, 96);
		try {
			int orientation = new ExifInterface(strA).getAttributeInt("Orientation", -1);
			Bitmap rotated = kh.a(bitmapA,
			orientation != 3 ? orientation != 6 ? orientation != 8 ? 0 : 270 : 90 : 180);
			this.v.setImageBitmap(rotated);
			a(rotated, d());
			this.B = true;
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	@Override
	public void onClick(View view) {
		int id = view.getId();
		if (id == R.id.advanced_setting) {
			l();
		} else if (id == R.id.app_icon_layout) {
			f();
		} else if (id == R.id.fab_save) {
			ki.a(view);
			if (k()) {
				new b(getApplicationContext()).execute();
			}
		} else if (id == R.id.seed_swatch) {
			pickSeedColor();
		} else if (id == R.id.btn_seed_gen) {
			generateFromSeed();
		} else if (id == R.id.btn_seed_random) {
			randomSeed();
		} else if (id == R.id.btn_seed_reset) {
			resetTheme();
		} else if (id == R.id.img_theme_color_help) {
			this.t.setVisibility(this.t.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE);
		} else if (id == R.id.ver_code || id == R.id.ver_name) {
			r();
		}
	}
	
	private String d() {
		return fe.q() + File.separator + this.k + File.separator + "icon.png";
	}
	
	private File e() {
		return new File(d());
	}
	
	private void f() {
		AlertDialog.Builder builder = new AlertDialog.Builder(this);
		builder.setTitle(kq.a().a(this, R.string.myprojects_settings_context_menu_title_choose));
		builder.setItems(new String[]{
			kq.a().a(this, R.string.myprojects_settings_context_menu_title_choose_gallery),
			kq.a().a(this, R.string.myprojects_settings_context_menu_title_choose_gallery_with_crop),
			kq.a().a(this, R.string.myprojects_settings_context_menu_title_choose_gallery_default)
		}, new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialogInterface, int which) {
				if (which == 0) {
					MyProjectSettingActivity.this.g();
				} else if (which == 1) {
					MyProjectSettingActivity.this.h();
				} else if (which == 2) {
					if (MyProjectSettingActivity.this.B) {
						MyProjectSettingActivity.this.i();
					}
				}
			}
		});
		AlertDialog alertDialog = builder.create();
		alertDialog.setCanceledOnTouchOutside(true);
		alertDialog.show();
	}
	
	private void g() {
		Uri uriFromFile;
		if (Build.VERSION.SDK_INT >= 24) {
			uriFromFile = FileProvider.getUriForFile(
			getApplicationContext(),
			getApplicationContext().getPackageName() + ".provider",
			e());
		} else {
			uriFromFile = Uri.fromFile(e());
		}
		Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
		intent.setType("image/*");
		intent.putExtra("output", uriFromFile);
		intent.putExtra("outputFormat", Bitmap.CompressFormat.PNG.toString());
		intent.putExtra("return-data", true);
		startActivityForResult(Intent.createChooser(intent,
		kq.a().a(this, R.string.common_word_choose)), 207);
	}
	
	private void h() {
		Uri uriFromFile;
		Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Audio.Media.EXTERNAL_CONTENT_URI);
		if (Build.VERSION.SDK_INT >= 24) {
			uriFromFile = FileProvider.getUriForFile(
			getApplicationContext(),
			getApplicationContext().getPackageName() + ".provider",
			e());
			intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
			intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
			intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
		} else {
			uriFromFile = Uri.fromFile(e());
		}
		intent.setType("image/*");
		intent.putExtra("crop", "true");
		intent.putExtra("aspectX", 1);
		intent.putExtra("aspectY", 1);
		intent.putExtra("outputX", 96);
		intent.putExtra("outputY", 96);
		intent.putExtra("scale", true);
		intent.putExtra("output", uriFromFile);
		intent.putExtra("outputFormat", Bitmap.CompressFormat.PNG.toString());
		intent.putExtra("return-data", true);
		startActivityForResult(Intent.createChooser(intent,
		kq.a().a(this, R.string.common_word_choose)), 216);
	}
	
	private void i() {
		new MaterialAlertDialogBuilder(this)
		.setTitle(kq.a().a(getApplicationContext(), R.string.common_word_settings))
		.setIcon(R.drawable.default_icon)
		.setMessage(kq.a().a(this, R.string.myprojects_settings_confirm_reset_icon))
		.setNegativeButton(R.string.common_word_cancel, null)
		.setPositiveButton(kq.a().a(this, R.string.common_word_reset),
		new android.content.DialogInterface.OnClickListener() {
			@Override
			public void onClick(android.content.DialogInterface dialog, int which) {
				MyProjectSettingActivity.this.v.setImageResource(R.drawable.default_icon);
				MyProjectSettingActivity.this.B = false;
			}
		})
		.show();
	}
	
	private void j() {
		this.g = true;
		new MaterialAlertDialogBuilder(this)
		.setTitle(kq.a().a(getApplicationContext(), R.string.common_word_warning))
		.setIcon(R.drawable.break_warning_96_red)
		.setMessage(kq.a().a(this, R.string.myprojects_settings_message_package_rename))
		.setPositiveButton(R.string.common_word_ok, null)
		.show();
	}
	
	private void a(Bitmap bitmap, String path) {
		FileOutputStream fileOutputStream = null;
		try {
			fileOutputStream = new FileOutputStream(new File(path));
			bitmap.compress(Bitmap.CompressFormat.PNG, 100, fileOutputStream);
			fileOutputStream.flush();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			if (fileOutputStream != null) {
				try {
					fileOutputStream.close();
				} catch (IOException ignored) {
				}
			}
		}
	}
	
	private boolean k() {
		return this.y.a() && this.z.a() && this.A.a();
	}
	
	private void l() {
		findViewById(R.id.icon).animate().rotation(this.u.isShown() ? 0.0f : 180.0f).setDuration(200).start();
		if (!this.u.isShown()) {
			this.u.setVisibility(View.VISIBLE);
			kf.a((ViewGroup) this.u, 300, (Animator.AnimatorListener) null);
		} else {
			kf.b(this.u, 300, new Animator.AnimatorListener() {
				@Override public void onAnimationCancel(Animator animator) {}
				@Override public void onAnimationRepeat(Animator animator) {}
				@Override public void onAnimationStart(Animator animator) {}
				@Override
				public void onAnimationEnd(Animator animator) {
					MyProjectSettingActivity.this.u.setVisibility(View.GONE);
				}
			});
		}
	}
	
	private void r() {
		this.b = this.f1608a;
		
		View viewA = kp.a(MyProjectSettingActivity.this, R.layout.property_popup_version_control);
		((TextView) viewA.findViewById(R.id.tv_code)).setText(
		kq.a().a(this, R.string.myprojects_settings_version_control_title_code));
		((TextView) viewA.findViewById(R.id.tv_name)).setText(
		kq.a().a(this, R.string.myprojects_settings_version_control_title_name));
		
		final NumberPicker numberPicker = (NumberPicker) viewA.findViewById(R.id.version_code);
		NumberPicker numberPicker2 = (NumberPicker) viewA.findViewById(R.id.version_name1);
		final NumberPicker numberPicker3 = (NumberPicker) viewA.findViewById(R.id.version_name2);
		numberPicker.setWrapSelectorWheel(false);
		numberPicker2.setWrapSelectorWheel(false);
		numberPicker3.setWrapSelectorWheel(false);
		
		int verCode = Integer.parseInt(this.w.getText().toString());
		int minCode = verCode - 5;
		if (minCode <= 0) minCode = 1;
		numberPicker.setMinValue(minCode);
		numberPicker.setMaxValue(verCode + 5);
		numberPicker.setValue(verCode);
		
		String[] verParts = this.x.getText().toString().split("\\.");
		this.e = a(verParts[0], 1);
		this.f = a(verParts[1], 0);
		numberPicker2.setMinValue(this.e - 5 > 0 ? this.e - 5 : 1);
		numberPicker2.setMaxValue(this.e + 5);
		numberPicker2.setValue(this.e);
		numberPicker3.setMinValue(this.f - 20 > 0 ? this.f - 20 : 0);
		numberPicker3.setMaxValue(this.f + 20);
		numberPicker3.setValue(this.f);
		
		numberPicker.setOnValueChangedListener(new NumberPicker.OnValueChangeListener() {
			@Override
			public void onValueChange(NumberPicker picker, int oldVal, int newVal) {
				if (oldVal <= newVal || newVal >= MyProjectSettingActivity.this.f1608a) {
					return;
				}
				picker.setValue(MyProjectSettingActivity.this.f1608a);
			}
		});
		numberPicker2.setOnValueChangedListener(new NumberPicker.OnValueChangeListener() {
			@Override
			public void onValueChange(NumberPicker picker, int oldVal, int newVal) {
				MyProjectSettingActivity.this.e = newVal;
				if (oldVal > newVal) {
					if (newVal < MyProjectSettingActivity.this.c) {
						picker.setValue(MyProjectSettingActivity.this.c);
					}
					if (MyProjectSettingActivity.this.e == MyProjectSettingActivity.this.c
					|| MyProjectSettingActivity.this.f <= MyProjectSettingActivity.this.d) {
						numberPicker3.setValue(MyProjectSettingActivity.this.d);
						MyProjectSettingActivity.this.f = MyProjectSettingActivity.this.d;
					}
				}
			}
		});
		numberPicker3.setOnValueChangedListener(new NumberPicker.OnValueChangeListener() {
			@Override
			public void onValueChange(NumberPicker picker, int oldVal, int newVal) {
				MyProjectSettingActivity.this.f = newVal;
				if (oldVal <= newVal || newVal >= MyProjectSettingActivity.this.d
				|| MyProjectSettingActivity.this.e >= MyProjectSettingActivity.this.c) {
					return;
				}
				picker.setValue(MyProjectSettingActivity.this.d);
			}
		});
		
		new MaterialAlertDialogBuilder(this)
		.setIcon(R.drawable.numbers_48)
		.setTitle(kq.a().a(this, R.string.myprojects_settings_version_control_title))
		.setView(viewA)
		.setNegativeButton(R.string.common_word_cancel, null)
		.setPositiveButton(kq.a().a(this, R.string.common_word_save),
		new android.content.DialogInterface.OnClickListener() {
			@Override
			public void onClick(android.content.DialogInterface dialog, int which) {
				MyProjectSettingActivity.this.w.setText(String.valueOf(numberPicker.getValue()));
				MyProjectSettingActivity.this.x.setText(MyProjectSettingActivity.this.e + "."
				+ MyProjectSettingActivity.this.f);
			}
		})
		.show();
	}
	
	private void e(String str) {
		try {
			String[] strArrSplit = str.split("\\.");
			this.c = a(strArrSplit[0], 1);
			this.d = a(strArrSplit[1], 0);
		} catch (Exception unused) {
		}
	}
	
	private static String hex(int color) {
		return String.format("#FF%06X", 0xFFFFFF & color);
	}
	
	class b extends jq {
		public b(Context context) {
			super(context);
			MyProjectSettingActivity.this.a(this);
			MyProjectSettingActivity.this.m();
		}
		
		@Override
		public void a() {
			final MyProjectSettingActivity act = MyProjectSettingActivity.this;
			try {
				int i = 0;
				if (act.C) {
					HashMap map = new HashMap();
					map.put("sc_id", act.k);
					map.put("my_sc_pkg_name", act.p.getText().toString());
					map.put("my_ws_name", act.q.getText().toString());
					map.put("my_app_name", act.o.getText().toString());
					map.put("custom_icon", Boolean.valueOf(act.B));
					map.put("sc_ver_code", act.w.getText().toString());
					map.put("sc_ver_name", act.x.getText().toString());
					map.put("sketchware_ver", Integer.valueOf(ky.b(act.getApplicationContext())));
					while (i < act.h.length) {
						map.put(act.h[i], Integer.valueOf(act.j[i]));
						i++;
					}
					mc.b(act.k, map);
				} else {
					HashMap map2 = new HashMap();
					String strA = new kj().a("yyyyMMddHHmmss");
					map2.put("sc_id", act.k);
					map2.put("my_sc_pkg_name", act.p.getText().toString());
					map2.put("my_ws_name", act.q.getText().toString());
					map2.put("my_app_name", act.o.getText().toString());
					map2.put("my_sc_reg_dt", strA);
					map2.put("custom_icon", Boolean.valueOf(act.B));
					map2.put("sc_ver_code", act.w.getText().toString());
					map2.put("sc_ver_name", act.x.getText().toString());
					map2.put("sketchware_ver", Integer.valueOf(ky.b(act.getApplicationContext())));
					while (i < act.h.length) {
						map2.put(act.h[i], Integer.valueOf(act.j[i]));
						i++;
					}
					mc.a(act.k, (HashMap<String, Object>) map2);
					fe.a(act.getApplicationContext(), act.k);
					new kk().d(fe.d(act.k));
				}
				
				String appNameStr  = act.o.getText().toString().trim();
				String pkgNameStr  = act.p.getText().toString().trim();
				String projNameStr = act.q.getText().toString().trim();
				String vCode       = act.w.getText().toString().trim();
				String vName       = act.x.getText().toString().trim();
				
				int minSdk          = 26;
				int targetSdk       = 36;
				
				// AndroidX mode — single source of truth is the compat library
				// bean (ProjectLibraryBean, type 1). For a brand-new project the
				// bean does not exist yet → resolver returns false (safe default).
				// For updates the user's compat toggle is honoured.
				boolean useAndroidX = com.nexusteam.blacklogics.manager
				.ProjectCompatResolver.isAndroidXEnabled(act.k);
				
				// Update mode: make sure the compat bean exists so the rest of
				// the pipeline (ResourceManager / AndroidManifestGenerator /
				// GradleConfigManager) sees the same value.
				if (act.C) {
					com.nexusteam.blacklogics.manager.ProjectCompatResolver
					.setAndroidXEnabled(act.k, useAndroidX);
				}
				
				ResourceManager rm = new ResourceManager();
				rm.setAndroidX(useAndroidX);
				rm.setAppName(appNameStr);
				if (useAndroidX) {
					rm.setStyle("AppTheme",    "Theme.MaterialComponents.Light.DarkActionBar");
					rm.setStyle("FullScreen",  "Theme.MaterialComponents.Light.NoActionBar");
					rm.setStyle("NoActionBar", "Theme.MaterialComponents.Light.NoActionBar");
				} else {
					rm.setStyle("AppTheme",    "@android:style/Theme.Material.Light.DarkActionBar");
					rm.setStyle("FullScreen",  "@android:style/Theme.Material.Light.NoActionBar.Fullscreen");
					rm.setStyle("NoActionBar", "@android:style/Theme.Material.Light.NoActionBar");
				}
				rm.setDimen("app_margin", "8dp");
				rm.setDimen("button_corner", "4dp");
				rm.setDimen("text_size", "16sp");
				rm.setColor("colorPrimary",          hex(act.j[1]));
				rm.setColor("colorPrimaryDark",      hex(act.j[2]));
				rm.setColor("colorAccent",           hex(act.j[0]));
				rm.setColor("colorControlHighlight", hex(act.j[3]));
				rm.setColor("colorControlNormal",    hex(act.j[4]));
				rm.setColor("colorBackground",       MaterialColorSync.backgroundColor(act.k));
				rm.save(act, act.k);
				
				// Push these five colours back into the Material Manager palette so the
				// theme editor shows what was just saved here.
				MaterialColorSync.storeProjectColors(act.k, act.j);
				
				// Per-activity UI features (toolbar / fab / drawer / statusBar).
				// Read from the stored ProjectFileBean (options flags) so that
				// updating a project preserves whatever the user set up in
				// Manage View / activity config.
				boolean fabOn     = false;
				boolean toolbarOn = true;
				boolean drawerOn  = false;
				boolean statusBarOn = true;
				
				com.nexusteam.internal.beans.ProjectFileBean existingMainBean = null;
				try {
					com.nexusteam.internal.ly ly =
					(com.nexusteam.internal.ly) com.nexusteam.internal.ma.b(act.k);
					if (ly != null) {
						// fileName "main" → ProjectFileBean for MainActivity
						existingMainBean = ly.a("main.xml");
						if (existingMainBean == null) {
							existingMainBean = ly.b("MainActivity.java");
						}
					}
				} catch (Throwable t) {
					android.util.Log.w("MyProjectSetting", "ly lookup failed", t);
				}
				
				if (existingMainBean != null) {
					toolbarOn   = existingMainBean.hasActivityOption(
					com.nexusteam.internal.beans.ProjectFileBean.OPTION_ACTIVITY_TOOLBAR);
					fabOn       = existingMainBean.hasActivityOption(
					com.nexusteam.internal.beans.ProjectFileBean.OPTION_ACTIVITY_FAB);
					drawerOn    = existingMainBean.hasActivityOption(
					com.nexusteam.internal.beans.ProjectFileBean.OPTION_ACTIVITY_DRAWER);
					statusBarOn = !existingMainBean.hasActivityOption(
					com.nexusteam.internal.beans.ProjectFileBean.OPTION_ACTIVITY_FULLSCREEN);
				}
				
				Complex cx = new Complex();
				cx.setC(act);
				cx.setId(act.k);
				// useAndroidX decides the theme family; enable decides toolbar on/off.
				cx.enableToolBar("MainActivity", useAndroidX, toolbarOn);
				cx.addActivity("MainActivity", "main", fabOn, true, drawerOn);
				
				com.nexusteam.blacklogics.sdk.util.ActivityConfig ac =
				new com.nexusteam.blacklogics.sdk.util.ActivityConfig();
				ac.init(act, act.k);
				ac.setActivityConfig("MainActivity",
				statusBarOn, toolbarOn, drawerOn, fabOn,
				"Activity", "Both", "main");
				ac.save(act, act.k);
				
				JSONObject config = new JSONObject();
				config.put("projectName", projNameStr);
				config.put("packageName", pkgNameStr);
				config.put("appName",     appNameStr);
				config.put("sc_id",       act.k);
				config.put("versionCode", vCode);
				config.put("versionName", vName);
				config.put("colorAccent",           hex(act.j[0]));
				config.put("colorPrimary",          hex(act.j[1]));
				config.put("colorPrimaryDark",      hex(act.j[2]));
				config.put("colorPrimaryHighlight", hex(act.j[3]));
				config.put("colorPrimaryNormal",    hex(act.j[4]));
				config.put("toolbar",   toolbarOn);
				config.put("drawer",    drawerOn);
				config.put("fab",       fabOn);
				config.put("statusBar", statusBarOn);
				config.put("minSdk",    minSdk);
				config.put("targetSdk", targetSdk);
				config.put("androidX",  useAndroidX);
			
				
				new ActivityManager()
				.addActivity(DataModel.DEFAULT_ACTIVITY, DataModel.DEFAULT_LAYOUT_NAME)
				.save(act, act.k);
				
				CreateProjectManager mgr = new CreateProjectManager(act,
				"blacklogics@2026".toCharArray());
				mgr.setVariables(act.j[0], act.j[1], act.j[2], act.j[3], act.j[4]);
				
				Map<String, String> attrs = new HashMap<String, String>();
				attrs.put("exported", "true");
				attrs.put("launchMode", "singleTop");
				attrs.put("configChanges", "orientation|keyboardHidden|screenSize");
				attrs.put("windowSoftInputMode", "adjustResize");
				
				File originalDir = act.C ? new File(fe.q() + File.separator + act.k) : null;
				
				File projectDir = mgr.createOrUpdateProject(
				act.C, originalDir, act.k,
				projNameStr, pkgNameStr, appNameStr,
				Integer.parseInt(vCode), vName,
				attrs, config);
				
				String resPath = projectDir.getAbsolutePath() + "/app/src/main/res";
				rm.extractResources(act.k, resPath);
				
				// Re-assert after the generator ran, so nothing it rewrote in project_data
				// can leave the Material Manager palette out of step.
				MaterialColorSync.storeProjectColors(act.k, act.j);
				
			} catch (Exception e) {
				e.printStackTrace();
				// Agar chaho to yahan UI thread pe toast dikha sakte ho, par jq ke andar
				// UI access karne ke liye runOnUiThread use karo:
				act.runOnUiThread(new Runnable() {
					@Override public void run() {
						android.widget.Toast.makeText(act,
						StringResourceManager.a().a(MyProjectSettingActivity.this, R.string.ui_save_failed_check_logs), android.widget.Toast.LENGTH_LONG).show();
					}
				});
			}
		}
		
		@Override
		public void b() {
			MyProjectSettingActivity.this.o();
			Intent intent = MyProjectSettingActivity.this.getIntent();
			intent.putExtra("sc_id", MyProjectSettingActivity.this.k);
			intent.putExtra("is_new", !MyProjectSettingActivity.this.C);
			intent.putExtra("index",                    // FirebaseAnalytics.Param.INDEX removed
			intent.getIntExtra("index", -1));
			MyProjectSettingActivity.this.setResult(RESULT_OK, intent);
			MyProjectSettingActivity.this.finish();
		}
		
		@Override
		public void a(String errorMessage) {
			MyProjectSettingActivity.this.o();
		}
	}
	
	public class a extends LinearLayout {
		
		public LinearLayout f1622a;
		public TextView b;
		public TextView c;
		private Context e;
		private int f;
		
		public a(Context context, int index) {
			super(context);
			a(context, index);
		}
		
		private void a(Context context, int index) {
			this.e = context;
			this.f = index;
			setTag(Integer.valueOf(index));
			kp.a(context, this, R.layout.myproject_color);
			this.f1622a = (LinearLayout) findViewById(R.id.layout_theme_color);
			this.b = (TextView) findViewById(R.id.color);
			this.c = (TextView) findViewById(R.id.name);
		}
	}
}
