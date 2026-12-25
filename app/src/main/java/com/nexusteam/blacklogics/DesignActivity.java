package com.nexusteam.blacklogics;

import android.animation.*;
import com.nexusteam.blacklogics.design.AppCompatManagerActivity;
import android.app.*;
import android.content.*;
import android.content.Intent;
import android.content.res.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.media.*;
import android.net.*;
import android.net.Uri;
import android.os.*;
import android.os.Bundle;
import android.text.*;
import android.text.style.*;
import android.util.*;
import android.view.*;
import android.view.View;
import android.view.View.*;
import android.view.animation.*;
import android.webkit.*;
import android.widget.*;
import android.widget.ImageView;
import android.widget.LinearLayout;
import androidx.annotation.*;
import androidx.appcompat.*;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatSpinner;
import androidx.appcompat.widget.LinearLayoutCompat;
import androidx.appcompat.widget.Toolbar;
import androidx.constraintlayout.solver.*;
import androidx.constraintlayout.widget.*;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.*;
import androidx.core.view.GravityCompat;
import androidx.customview.*;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.dynamicanimation.*;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.multidex.*;
import androidx.recyclerview.widget.*;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.RecyclerView.Adapter;
import androidx.recyclerview.widget.RecyclerView.ViewHolder;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;
import androidx.viewpager.widget.ViewPager.OnAdapterChangeListener;
import androidx.viewpager.widget.ViewPager.OnPageChangeListener;
import com.airbnb.viewmodeladapter.*;
import com.bumptech.glide.*;
import com.bumptech.glide.gifdecoder.*;
import com.example.myapp.*;
import com.github.angads25.filepicker.*;
import com.google.android.flexbox.*;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.RequestConfiguration;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.material.*;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.color.DynamicColors;
import android.content.res.Configuration;
import androidx.annotation.NonNull;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import com.google.android.material.button.*;
import com.google.android.material.card.*;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayout.OnTabSelectedListener;
import com.google.android.material.textfield.*;
import com.google.android.material.textview.MaterialTextView;
import com.google.gson.*;
import com.googlecode.d2j.*;
import com.larswerkman.holocolorpicker.*;
import com.nexusteam.nexatask.*;
import com.squareup.leakcanary.*;
import de.hdodenhof.circleimageview.*;
import io.github.rosemoe.editor.*;
import io.github.rosemoe.sora.*;
import io.github.rosemoe.sora.langs.java.*;
import io.github.rosemoe.sora.langs.textmate.*;
import java.io.*;
import java.io.InputStream;
import java.text.*;
import java.util.*;
import java.util.ArrayList;
import java.util.regex.*;
import org.antlr.v4.runtime.*;
import org.benf.cfr.reader.*;
import org.json.*;
import a.a.a.Lx;
import com.nexusteam.blacklogics.generator.source.AndroidManifestGenerator;
import com.nexusteam.blacklogics.manager.ActivityManager;
import com.nexusteam.blacklogics.utils.BlackLogicsUtil;
import android.widget.Space;
import com.nexusteam.blacklogics.model.*;
import com.nexusteam.blacklogics.development.*;
import com.nexusteam.blacklogics.design.DesignDrawer;
import com.nexusteam.blacklogics.design.MaterialManagerActivity;
import com.nexusteam.blacklogics.interfaces.CompilerLogListener;
import com.nexusteam.blacklogics.util.FileHandler;
import com.nexusteam.internal.*;
import com.nexusteam.internal.beans.*;
import androidx.lifecycle.ViewModelProvider;
import com.nexusteam.internal.os.layouteditor.widget.Widget;
import com.google.gson.Gson;
import com.google.gson.internal.LinkedTreeMap;
import android.widget.LinearLayout.LayoutParams;
import androidx.cardview.widget.CardView;
import com.nexusteam.internal.os.layouteditor.widget.*;
import com.nexusteam.internal.os.layouteditor.util.*;
import com.nexusteam.internal.os.layouteditor.color.*;


import com.nexusteam.blacklogics.design.LogcatViewerActivity;

import android.view.View.OnDragListener;
import android.view.View.OnLongClickListener;
import android.view.DragEvent;
import android.widget.ArrayAdapter;
import android.widget.AdapterView;
import android.os.Environment;
import android.util.Base64;
import com.google.gson.reflect.TypeToken;
import android.content.Context;
import java.net.URISyntaxException;
import java.util.function.Consumer;
import java.lang.reflect.Type;
import com.nexusteam.blacklogics.builder.model.Project;
import com.nexusteam.blacklogics.builder.model.Library;
import com.nexusteam.blacklogics.utils.FileUtil;
import com.nexusteam.blacklogics.builder.logger.*;
import com.nexusteam.blacklogics.compiler.CompilerAsyncTask;
import com.nexusteam.blacklogics.builder.SystemLogPrinter;
import com.nexusteam.blacklogics.builder.model.BuildSettings.DexCompilerType;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.nexusteam.blacklogics.util.FileHandler;


import com.nexusteam.blacklogics.font_manager.ManageFontActivity;
import com.nexusteam.internal.beans.ProjectFileBean;
import com.nexusteam.internal.editor.view.ProjectFileSelector;
import com.nexusteam.blacklogics.activityfile.ProjectFileBootstrap;
import com.nexusteam.blacklogics.activityfile.HoBridge;
import com.nexusteam.blacklogics.activityfile.OnProjectFileChangeListener;
import com.nexusteam.blacklogics.activityfile.ActivityFileController;
import com.nexusteam.blacklogics.manage.view.ManageViewActivity;
import com.nexusteam.blacklogics.activities.ViewCodeEditorActivity;
import com.nexusteam.blacklogics.file.AssetCopyUtil;
import com.nexusteam.blacklogics.development.Complex.ViewItem;
import com.nexusteam.blacklogics.design.*;
import com.nexusteam.internal.beans.ProjectFileBean;
import com.nexusteam.internal.helper.ProjectFileBeanFactory;
import java.lang.ref.WeakReference;
import com.nexusteam.blacklogics.lib.base.BaseActivity;
import com.nexusteam.blacklogics.model.BuildSettings;
import com.nexusteam.blacklogics.ui.BuildSettingsActivity;
import com.nexusteam.blacklogics.ui.SourceCodeDialog;
import com.nexusteam.blacklogics.activities.ManageAssetsActivity;
import com.nexusteam.blacklogics.permission.ManagePermissionActivity;
import com.nexusteam.blacklogics.utils.Helper;
import com.nexusteam.sdk.compilerlog.CompileErrorSaver;
import com.nexusteam.blacklogics.custom_blocks.CustomBlocksDialog;
import com.nexusteam.sdk.java.ManageJavaActivity;
import com.nexusteam.sdk.resource.ManageResourceActivity;
import com.nexusteam.sdk.manage.ManageLocalLibraryActivity;
import com.nexusteam.sdk.nativelib.ManageNativelibsActivity;
import com.nexusteam.blacklogics.tools.CompileLogActivity;
import com.nexusteam.sdk.activities.tools.ConfigActivity;
import androidx.core.content.ContextCompat;
import com.nexusteam.sdk.project.proguard.ManageProguardActivity;
import com.nexusteam.sdk.project.stringfog.ManageStringfogActivity;
import com.nexusteam.blacklogics.generator.source.SourceCodeGenerator;
import android.util.Log;
import java.net.URI;
import java.io.File;
import com.nexusteam.blacklogics.utils.LoadingAsyncTask;
import com.nexusteam.blacklogics.interfaces.AsyncTaskListener;

import androidx.fragment.app.FragmentStatePagerAdapter;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import android.view.ViewGroup;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class DesignActivity extends BaseActivity implements CompilerLogListener, CustomBlocksDialog.OnBlocksSelectedListener, Complex.SyncData {
	
	private String _ad_unit_id;
	
	private Consumer<View> declareWidget;
	private Consumer<View> initializeWidget;
	private static Map<String, Map<String, List<String>>> variableMap = new HashMap<>();
	
	private int savedComponentPosition = 0;
	
	public static View selectedWidget;
	
	
	
	private static final String TAG = "DesignActivity";
	
	private BuildSettings settings;
	
	// activityList / ActivityBean removed.
	// Use activityName, layoutName fields + BaseActivity.fileBean (ProjectFileBean) as single source of truth.
	
	
	private Toolbar _toolbar;
	private AppBarLayout _app_bar;
	private CoordinatorLayout _coordinator;
	private DrawerLayout _drawer;
	private String sc_id = "";
	private ActivityFileController activityFileController;
	private ProjectFileSelector projectFileSelector;
	private String pkgName = "";
	public int pos = 0;
	private String varCode = "";
	private String varName = "";
	public Logger mLogger;
	private String scName = "";
	private String jsonLibraryPath = "";
	private String apkPath = "";
	private String baseMYSC = "";
	public static String scId;
	private boolean isViewLoading = false;
	public Dialog loadingDialog;
	
	
	public static String ROOT_VIEW_PATH;
	private String basePath = "";
	public static DesignActivity abc;
	public Context context;
	public static String projectPath;
	public static String defaultLayName = "main";
	private String xmlOutput = "";
	public int savedSpinnerPosition = 0;
	public boolean isMainActivity = true;
	public Complex complex;
	
	public String defaultAcName = "MainActivity";
	public static ObjectAnimator anim = new ObjectAnimator();
	public String activityName = "MainActivity";
	public String layoutName = "main";
	private boolean suppressEditorSave = false;
	private String projectPathBase = "";
	public static String sCId;
	
	
	private DesignAdapterFragmentAdapter designAdapterFragmentAdapter;
	
	private boolean isFirstLoad = true;
	
	private ArrayList<String> s = new ArrayList<>();
	
	private MaterialToolbar designToolbar;
	private MenuItem undoMenuItem;
	private MenuItem redoMenuItem;
	private TabLayout tab_layout;
	private ViewPager customViewPager;
	private RecyclerView ah;
	private LinearLayoutCompat anchor;
	private MaterialCardView controlPanelCard;
	private LinearLayoutCompat control_panel;
	private ImageView project_detail;
	private ExtendedFloatingActionButton execute_button;
	/** true jab build chal raha ho — run button ek hi baar dab sakta hai. */
	private boolean isBuildRunning = false;
	/** button ka normal text, build ke baad wapas lagane ke liye. */
	private CharSequence executeButtonIdleText;
	private DesignDrawer _drawer_drawer_layout_base_d;
	
	private InterstitialAd adS;
	private InterstitialAdLoadCallback _adS_interstitial_ad_load_callback;
	private FullScreenContentCallback _adS_full_screen_content_callback;
	private Intent i = new Intent();
	
	/** BL_MEM: memory kitni hai — bade project me OOM detect karne ke liye. */
	private static void logMem(String where) {
		try {
			Runtime r = Runtime.getRuntime();
			long usedMb = (r.totalMemory() - r.freeMemory()) / (1024 * 1024);
			long maxMb = r.maxMemory() / (1024 * 1024);
			android.util.Log.d("BL_MEM", where + ": used=" + usedMb + "MB max=" + maxMb + "MB");
		} catch (Throwable ignore) {
		}
	}

	@Override
	protected void onCreate(Bundle _savedInstanceState) {
		android.util.Log.d("BL_DESIGN", "onCreate start, sc_id=" + getIntent().getStringExtra("sc_id"));
		logMem("onCreate start");
		// same Material You colours as the other (already polished) screens
		com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
		super.onCreate(_savedInstanceState);
		
		// edge-to-edge: toolbar aur neeche ke controls system bars ke peeche paint hote hain
		WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
		boolean _night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
		== Configuration.UI_MODE_NIGHT_YES;
		WindowInsetsControllerCompat _bars =
		WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
		_bars.setAppearanceLightStatusBars(!_night);
		_bars.setAppearanceLightNavigationBars(!_night);
		
		setContentView(R.layout.design);
		applyDesignInsets();
		initialize(_savedInstanceState);
		
		MobileAds.initialize(this);
		_ad_unit_id = "ca-app-pub-3940256099942544/1033173712";
		List<String> testDeviceIds = Arrays.asList("D4516BAC0B080049F0FABC1AD69374C4", "09B7C7D54982B3ED7D75AC6D6E66BC22");
		MobileAds.setRequestConfiguration(new RequestConfiguration.Builder().setTestDeviceIds(testDeviceIds).build());
		initializeLogic();
	}
	
	/** Toolbar status bar ke neeche, controls nav bar ke upar — ek hi padding sabke liye. */
	private void applyDesignInsets() {
		final View _main = findViewById(R.id.main_container);
		if (_main == null) {
			return;
		}
		ViewCompat.setOnApplyWindowInsetsListener(_main, new OnApplyWindowInsetsListener() {
			@NonNull
			@Override
			public WindowInsetsCompat onApplyWindowInsets(@NonNull View v, @NonNull WindowInsetsCompat insets) {
				Insets _sb = insets.getInsets(WindowInsetsCompat.Type.systemBars()
				| WindowInsetsCompat.Type.displayCutout());
				v.setPadding(_sb.left, _sb.top, _sb.right, _sb.bottom);
				return insets;
			}
		});
	}
	
	private void initialize(Bundle _savedInstanceState) {
		abc = this;
		context = DesignActivity.this;
		complex = new Complex();
		complex.setC(DesignActivity.this);
		complex.setId(getIntent().getStringExtra("sc_id"));
		complex.setActivityName(defaultAcName);
		_app_bar = findViewById(R.id._app_bar);
		_coordinator = findViewById(R.id._coordinator);
		_toolbar = findViewById(R.id._toolbar);
		setSupportActionBar(_toolbar);
		getSupportActionBar().setDisplayHomeAsUpEnabled(true);
		getSupportActionBar().setHomeButtonEnabled(true);
		_toolbar.setNavigationOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View _v) {
				onBackPressed();
			}
		});
		_drawer = findViewById(R.id._drawer);
		ActionBarDrawerToggle _toggle = new ActionBarDrawerToggle(DesignActivity.this, _drawer, _toolbar, R.string.app_name, R.string.app_name);
		_drawer.addDrawerListener(_toggle);
		_toggle.syncState();
		
		LinearLayout _nav_view = findViewById(R.id._nav_view);
		
		designToolbar = findViewById(R.id.designToolbar);
		tab_layout = findViewById(R.id.tab_layout);
		customViewPager = findViewById(R.id.customViewPager);
		ah = findViewById(R.id.ah);
		anchor = findViewById(R.id.anchor);
		controlPanelCard = findViewById(R.id.controlPanelCard);
		control_panel = findViewById(R.id.control_panel);
		project_detail = findViewById(R.id.project_detail);
		execute_button = findViewById(R.id.execute_button);
		_drawer_drawer_layout_base_d = _nav_view.findViewById(R.id.drawer_layout_base_d);
		
		Menu _tbMenu = designToolbar.getMenu();
		undoMenuItem = _tbMenu.findItem(R.id.action_undo);
		redoMenuItem = _tbMenu.findItem(R.id.action_redo);
		
		designToolbar.setNavigationOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View _view) {
				if (!isAdapterReady()) {
					exibirMensagemEdt("Exit from this project", "Do you want to save before quitting?");
					return;
				}
				
				ViewBuilderFragmentActivity viewFragment = (ViewBuilderFragmentActivity) getFragmentFromViewPager(0);
				if (_drawer.isDrawerOpen(Gravity.END)) {
					_drawer.closeDrawer(Gravity.END);
					return;
				}
				
				if (viewFragment.isHiddenProperties()) {
					int n = tab_layout.getSelectedTabPosition();
					if (n != 0) {
						tab_layout.getTabAt(n - 1).select();
						return;
					}
					exibirMensagemEdt("Exit from this project", "Do you want to save before quitting?");
					return;
				}
				
				viewFragment.hideProperties();
			}
		});
		
		designToolbar.setOnMenuItemClickListener(new Toolbar.OnMenuItemClickListener() {
			@Override
			public boolean onMenuItemClick(MenuItem item) {
				int id = item.getItemId();
				if (id == R.id.action_undo) {
					ViewBuilderFragmentActivity viewFragment = (ViewBuilderFragmentActivity) getFragmentFromViewPager(0);
					if (viewFragment != null) {
						viewFragment.undo();
						_updateUndoRedoIcons();
					}
					return true;
				} else if (id == R.id.action_redo) {
					ViewBuilderFragmentActivity viewFragment = (ViewBuilderFragmentActivity) getFragmentFromViewPager(0);
					if (viewFragment != null) {
						viewFragment.redo();
						_updateUndoRedoIcons();
					}
					return true;
				} else if (id == R.id.action_save) {
					_loading();
					return true;
				} else if (id == R.id.action_more) {
					_drawer.openDrawer(Gravity.END);
					return true;
				}
				return false;
			}
		});
		
		project_detail.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View _view) {
				PopupMenu popupMenu = new PopupMenu(DesignActivity.this, project_detail);
				Menu menu = popupMenu.getMenu();
				
				if (pos == 0) {
					menu.add(Menu.NONE, 7, Menu.NONE, "Canvas & device");
				}
				menu.add(Menu.NONE, 1, Menu.NONE, "Build Settings");
				menu.add(Menu.NONE, 2, Menu.NONE, "Clean temporary files");
				menu.add(Menu.NONE, 3, Menu.NONE, "Show last compile error");
				menu.add(Menu.NONE, 5, Menu.NONE, "Show source code");
				if (FileUtil.isExistFile(apkPath)) {
					menu.add(Menu.NONE, 4, Menu.NONE, "Install last built APK");
				}
				if (pos == 0) {
					menu.add(Menu.NONE, 6, Menu.NONE, "Direct XML Editor");
				}
				
				
				popupMenu.setOnMenuItemClickListener(
				new PopupMenu.OnMenuItemClickListener() {
					
					@Override
					public boolean onMenuItemClick(MenuItem item) {
						
						switch (item.getItemId()) {
							
							case 7:
							{
								ViewBuilderFragmentActivity vf = (ViewBuilderFragmentActivity) getFragmentFromViewPager(0);
								if (vf != null) vf.openCanvasSettings();
							}
							break;

							case 1:
							startActivity(new Intent(DesignActivity.this, BuildSettingsActivity.class)
							.putExtra(BuildSettingsActivity.EXTRA_SC_ID, sc_id));
							break;
							
							case 2:
							startCleanTempThread();
							break;
							
							case 3:
							new CompileErrorSaver(sc_id)
							.showLastErrors(DesignActivity.this);
							break;
							
							case 4:
							if (FileUtil.isExistFile(apkPath)) {
								installBuiltApk();
							} else {
								BlackLogicsUtil.toast(
								StringResourceManager.a().a(DesignActivity.this, R.string.ui_apk_doesn_t_exist_anymore)
								);
							}
							break;
							
							case 5:
							showCurrentActivitySrcCode();
							break;
							
							case 6:
							directXMLEdit();
							break;
							
							default:
							return false;
						}
						return true;
					}
				}
				);
				
				popupMenu.show();
			}
		});
		
		executeButtonIdleText = execute_button.getText();
		execute_button.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View _view) {
				// ek hi baar: build shuru hone se pehle hi button band
				if (isBuildRunning) {
					return;
				}
				setBuildRunning(true);
				try {
					saveDesignBeforeRun();
					ViewBuilderFragmentActivity viewFragment = (ViewBuilderFragmentActivity) getFragmentFromViewPager(0);
					viewFragment.saveLayout();
					
					_processApk();
				} catch (Throwable t) {
					// build shuru hi nahi hua — button wapas chalu
					android.util.Log.e("BL_DESIGN", "run button: build start failed", t);
					setBuildRunning(false);
					Toast.makeText(DesignActivity.this, "Build start nahi ho paya: " + t.getMessage(), Toast.LENGTH_LONG).show();
				}
			}
		});
		
		_adS_interstitial_ad_load_callback = new InterstitialAdLoadCallback() {
			@Override
			public void onAdLoaded(InterstitialAd _param1) {
				
			}
			
			@Override
			public void onAdFailedToLoad(LoadAdError _param1) {
				final int _errorCode = _param1.getCode();
				final String _errorMessage = _param1.getMessage();
				
			}
		};
		
		_adS_full_screen_content_callback = new FullScreenContentCallback() {
			@Override
			public void onAdDismissedFullScreenContent() {
				
			}
			
			@Override
			public void onAdFailedToShowFullScreenContent(AdError _adError) {
				final int _errorCode = _adError.getCode();
				final String _errorMessage = _adError.getMessage();
				
			}
			
			@Override
			public void onAdShowedFullScreenContent() {
				
			}
		};
	}
	
	private void initializeLogic() {
		context = DesignActivity.this;
		getSupportActionBar().hide();
		
		complex = new Complex();
		complex.setC(DesignActivity.this);
		complex.setId(getIntent().getStringExtra("sc_id"));
		complex.setActivityName(defaultAcName);
		complex.refreshDataWithListener(this);
		
		// ✅ Force load 'lw' and 'ly' from disk
		android.util.Log.d("BL_DESIGN", "force loading lw/ly from disk");
		try {
			String sc = getIntent().getStringExtra("sc_id");
			lw viewManager = com.nexusteam.internal.ma.a(sc, true); 
			ly projectManager = com.nexusteam.internal.ma.b(sc, true);
			
			if (viewManager != null) {
				// Force reload from disk if needed
				long _t0 = System.currentTimeMillis();
				boolean _re = viewManager.reloadIfChanged(); // pehle j()+k() har baar: poori file dobara parse
				android.util.Log.d("BL_DESIGN", "reloadIfChanged=" + _re + " in " + (System.currentTimeMillis() - _t0) + "ms");
				android.util.Log.e("VIEW_DEBUG", "Force loaded lw. Views in main.xml: " + viewManager.a("main.xml").size());
				logMem("after lw force load");
			}
		} catch (Throwable t) {
			android.util.Log.e("BL_DESIGN", "Force load failed", t);
		}
		android.util.Log.d("BL_DESIGN", "force load done");
		
		sc_id    = getIntent().getStringExtra("sc_id");
		sCId     = getIntent().getStringExtra("sc_id");
		scId     = getIntent().getStringExtra("sc_id");
		projectPath = getIntent().getStringExtra("projectPath");
		pkgName  = getIntent().getStringExtra("pkgName");
		varCode  = getIntent().getStringExtra("varCode");
		varName  = getIntent().getStringExtra("varName");
		scName   = getIntent().getStringExtra("scName");
		
		ROOT_VIEW_PATH  = FileUtil.getExternalStorageDir()
		.concat("/.blacklogics/data/".concat(sc_id.concat("/root_view")));
		jsonLibraryPath = FileUtil.getExternalStorageDir()
		.concat("/.blacklogics/data/".concat(sc_id.concat("/local_library")));
		apkPath         = FileUtil.getExternalStorageDir()
		.concat("/.blacklogics/mysc/".concat(sc_id.concat("/bin/".concat(scName + ".apk"))));
		baseMYSC        = FileUtil.getExternalStorageDir()
		.concat("/.blacklogics/mysc/".concat(sc_id.concat("/")));
		basePath        = FileUtil.getExternalStorageDir()
		.concat("/.blacklogics/data/".concat(sc_id));
		projectPathBase = FileUtil.getExternalStorageDir() + "/.blacklogics/data/" + sc_id;
		
		
		ProjectFileBean intentBean = getIntent().getParcelableExtra("project_file");
		if (intentBean != null
		&& intentBean.fileType == ProjectFileBean.PROJECT_FILE_TYPE_ACTIVITY) {
			ProjectFileBean _stI = storedFileBean(intentBean.getXmlName());
			fileBean = _stI != null ? _stI : intentBean;
			defaultAcName = intentBean.getActivityName();          // "MainActivity"
			String xml = intentBean.getXmlName();                  // "main.xml"
			defaultLayName = (xml != null && xml.endsWith(".xml"))
			? xml.substring(0, xml.length() - 4) : "main";
		} else {
			// Fallback — MainActivity
			ProjectFileBean _stM = storedFileBean("main");
			fileBean = _stM != null ? _stM : ProjectFileBeanFactory.createActivity(
			"main", 0, false, false, true, false);
			defaultAcName = fileBean.getActivityName();
			defaultLayName = "main";
		}
		// activityName safety (SK: never null/empty)
		if (defaultAcName == null || defaultAcName.trim().isEmpty()) {
			defaultAcName = "MainActivity";
		}
		activityName = defaultAcName;
		layoutName   = defaultLayName;
		isMainActivity = "MainActivity".equalsIgnoreCase(defaultAcName);
		
		// BaseActivity session sync
		currentActivityName = defaultAcName;
		currentLayoutName   = defaultLayName;
		setCurrentActivityName(defaultAcName);
		setCurrentLayoutName(defaultLayName);
		
		
		
		LinearLayout _nav_view = findViewById(R.id._nav_view);
		androidx.drawerlayout.widget.DrawerLayout.LayoutParams lp =
		new androidx.drawerlayout.widget.DrawerLayout.LayoutParams(
		LinearLayout.LayoutParams.MATCH_PARENT,
		LinearLayout.LayoutParams.MATCH_PARENT);
		lp.gravity = Gravity.END;
		_nav_view.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
		_nav_view.setLayoutParams(lp);
		
		
		designToolbar.setTitle(scName);
		designToolbar.setSubtitle(sc_id);
		_setupTabs();
		
		
		
		// ProjectFileBean (fileBean) already holds activity/layout — no ActivityBean needed
		setupActivityFileSystem();
		
		File logicFile = new File(basePath, ".blacklogics/data/" + sc_id + "/root_logic");
		if (logicFile.isFile() && logicFile.length() > 0) {
			complex.extractAllLogicsFromJson(logicFile.getAbsolutePath());
		}
		
		settings = new BuildSettings(sc_id);
		mLogger = new Logger();
		mLogger.attach(ah);
		
		initializeActivityList();
		_ensureJavaCode("BlackLogicsUtil", Lx.i(pkgName));
		_setupViewPagerListener();
		_updateUndoRedoIcons();
		_setCurrentActivity(defaultAcName);
		if (customViewPager != null) {
			customViewPager.post(new Runnable() {
				@Override
				public void run() {
					try {
						// One-time BlockStorage → lw (before fragment refresh)
						migrateBlockStorageToLw();
						
						if (designAdapterFragmentAdapter == null) return;
						
						// View tab
						Fragment f0 = getFragmentFromViewPager(0);
						if (f0 instanceof ViewBuilderFragmentActivity && fileBean != null) {
							((ViewBuilderFragmentActivity) f0).setProjectFile(fileBean);
						}
						
						// Event/Logic tab — ProjectFileBean + lw only
						Fragment f1 = getFragmentFromViewPager(1);
						if (f1 instanceof com.nexusteam.internal.editor.LogicListFragment
						&& fileBean != null) {
							com.nexusteam.internal.editor.LogicListFragment lf =
							(com.nexusteam.internal.editor.LogicListFragment) f1;
							lf.setProjectFile(fileBean);
							lf.refreshEvents();
						}
					} catch (Throwable t) {
						android.util.Log.e("DesignActivity", "post bean push failed", t);
					}
				}
			});
		}
	}
	
	@Override
	public void onBackPressed() {
		try {
			
			ViewBuilderFragmentActivity viewFragment = (ViewBuilderFragmentActivity) getFragmentFromViewPager(0);
			
			if (viewFragment == null || viewFragment.viewEditor == null) {
				super.onBackPressed();
				return;
			}
			
			if (_drawer != null && _drawer.isDrawerOpen(Gravity.END)) {
				_drawer.closeDrawer(Gravity.END);
				return;
			}
			
			if (viewFragment.isHiddenProperties()) {
				int n = tab_layout.getSelectedTabPosition();
				if (n != 0) {
					tab_layout.getTabAt(n - 1).select();
					return;
				}
				
				exibirMensagemEdt(
				"Exit from this project",
				"Do you want to save before quitting?"
				);
				return;
			}
			
			viewFragment.unselectSelectedWidget();
			viewFragment.hideProperties();
			
		} catch (Exception e) {
			exibirMensagemEdt(
			"Exit from this project",
			"Do you want to save before quitting?"
			);
		}
	}
	
	
	/**
	 * Keyboard shortcuts of the design canvas (Ctrl 0 = fit, Ctrl B blueprint, Ctrl G grid,
	 * Ctrl R rotate, Ctrl K canvas sheet, F5 run) also work while the activity has focus — that is
	 * what a PC emulator or a Chromebook with a real keyboard expects.
	 */
	@Override
	public boolean dispatchKeyEvent(android.view.KeyEvent _event) {
		try {
			ViewBuilderFragmentActivity viewFragment = (ViewBuilderFragmentActivity) getFragmentFromViewPager(0);
			if (viewFragment != null && viewFragment.handleCanvasKey(_event)) return true;
		} catch (Throwable ignored) {
		}
		return super.dispatchKeyEvent(_event);
	}
	
	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		getMenuInflater().inflate(R.menu.design_toolbar_menu, menu);
		return super.onCreateOptionsMenu(menu);
	}
	
	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		final int _id = item.getItemId();
		final String _title = (String) item.getTitle();
		switch (item.getItemId()) {
			
			case android.R.id.home:
			finish();
			return true;
			
			case R.id.action_undo:
			ViewBuilderFragmentActivity viewFragmentQ =
			(ViewBuilderFragmentActivity) getFragmentFromViewPager(0);
			
			if (viewFragmentQ != null) {
				viewFragmentQ.undo();
			}
			
			return true;
			
			case R.id.action_redo:
			ViewBuilderFragmentActivity viewFragment =
			(ViewBuilderFragmentActivity) getFragmentFromViewPager(0);
			
			if (viewFragment != null) {
				viewFragment.redo();
			}
			
			return true;
			
			case R.id.action_save:
			_loading();
			return true;
			
			case R.id.action_more:
			_drawer.openDrawer(Gravity.END);
			return true;
		}
		
		return super.onOptionsItemSelected(item);
	}
	
	@Override
	protected void onSaveInstanceState(Bundle outState) {
		outState.putString("currentActivity", defaultAcName);
		outState.putString("currentLayout", defaultLayName);
		outState.putString("sc_id", sc_id);
		outState.putInt("currentTab", tab_layout.getSelectedTabPosition());
		outState.putString("activityName", activityName != null ? activityName : defaultAcName);
		outState.putString("layoutName", layoutName != null ? layoutName : defaultLayName);
		super.onSaveInstanceState(outState);
	}
	
	@Override
	protected void onRestoreInstanceState(Bundle savedInstanceState) {
		defaultAcName = savedInstanceState.getString("currentActivity");
		defaultLayName = savedInstanceState.getString("currentLayout");
		sc_id = savedInstanceState.getString("sc_id");
		int tabPos = savedInstanceState.getInt("currentTab", 0);
		tab_layout.getTabAt(tabPos).select();
		_setCurrentActivity(savedInstanceState.getString("activityName"));
		// fileBean / activityName already restored via BaseActivity + fields
		
		
		super.onRestoreInstanceState(savedInstanceState);
	}
	
	@Override
	public void onDestroy() {
		super.onDestroy();
		// The project list can open this screen again before the previous instance is destroyed. That
		// older instance must NOT export / overwrite the layout now: its editor is gone (empty) and the
		// newer instance already owns the shared project data - that overlap is what crashed on the
		// 2nd / 3rd launch.
		if (abc != null && abc != this) return;
		if (abc == this) abc = null;   // do not keep a destroyed activity alive
		if (isChangingConfigurations()) return;   // recreated at once: it exports when it really closes
		try {
			generateJavaCode();
		} catch (Throwable t) {
			android.util.Log.e(TAG, "onDestroy export failed", t);
		}
	}
	
	@Override
	public void onPause() {
		super.onPause();
		try {
			ViewBuilderFragmentActivity vf =
			(ViewBuilderFragmentActivity) getFragmentFromViewPager(0);
			if (vf != null) {
				vf.saveLayout();
			}
		} catch (Throwable t) {
			android.util.Log.e("DesignActivity", "onPause saveLayout failed", t);
		}
	}
	
	@Override
	public void onResume() {
		super.onResume();
		try {
			final ViewBuilderFragmentActivity vf =
			(ViewBuilderFragmentActivity) getFragmentFromViewPager(0);
			if (vf != null && vf.viewEditor != null) {
				vf.viewEditor.post(new Runnable() {
					@Override
					public void run() {
						try {
							vf.forceRegistryRecovery();
						} catch (Throwable t) {
							android.util.Log.e("DesignActivity", "onResume recovery failed", t);
						}
					}
				});
			}
		} catch (Throwable t) {
			android.util.Log.e("DesignActivity", "onResume failed", t);
		}
	}
	
	public void _b() {
	}
	
	public interface OnActivityListChangedListener {
		void onActivityListChanged();
	}
	
	private OnActivityListChangedListener activityListChangedListener;
	
	public void setOnActivityListChangedListener(OnActivityListChangedListener listener) {
		this.activityListChangedListener = listener;
	}
	
	public void yq(boolean yes, String no) {
		yq(yes, no, null);
	}
	
	public void yq(boolean yes, String no, final Runnable extraOnSaved) {
		this.pendingActivitySavedRunnable = extraOnSaved;
		Intent intent = new Intent(getApplicationContext(),
		com.nexusteam.blacklogics.manage.view.AddViewActivity.class);
		intent.putExtra("sc_id", sc_id);
		if (!yes && no != null && no.length() > 0) {
			try {
				com.nexusteam.internal.ly ly = com.nexusteam.internal.ma.b(sc_id);
				if (ly != null) {
					com.nexusteam.internal.beans.ProjectFileBean bean = ly.a(no.endsWith(".xml") ? no : no + ".xml");
					if (bean == null) bean = ly.a(no);
					if (bean != null) {
						intent.putExtra("project_file", bean);
					}
				}
			} catch (Throwable ignore) {
			}
		}
		startActivityForResult(intent, 264);
	}
	
	private transient Runnable pendingActivitySavedRunnable;
	
	public boolean saveView() {
		
		try {
			ViewBuilderFragmentActivity activity = (ViewBuilderFragmentActivity) getFragmentFromViewPager(0);
			
			if (activity == null) {
				return false;
			}
			
			if (ViewBuilderFragmentActivity.instance != null
			&& ViewBuilderFragmentActivity.instance.viewEditor != null) {
				
				ViewBuilderFragmentActivity.instance.saveLayout();
				return true;
			}
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		return false;
	}
	
	public void exibirMensagemEdt(String titulo, String texto) {
		new MaterialAlertDialogBuilder(this)
		.setIcon(R.drawable.exit_96)
		.setTitle(titulo)
		.setMessage(texto)
		.setNegativeButton(StringResourceManager.a().a((Context) this, R.string.ui_exit), new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				dialog.cancel();
				finish();
			}
		})
		.setPositiveButton(StringResourceManager.a().a((Context) this, R.string.ui_save_exit), new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				dialog.cancel();
				FragmentManager fragmentManager = getSupportFragmentManager();
				ViewBuilderFragmentActivity activity = (ViewBuilderFragmentActivity) fragmentManager
				.findFragmentByTag("android:switcher:" + customViewPager.getId() + ":0");
				if (activity != null && activity.viewEditor != null) {
					activity.saveLayout();
				}
				TheBlockLogicsUtil.showToast(getApplicationContext(), StringResourceManager.a().a(DesignActivity.this, R.string.ui_project_saved));
				finish();
			}
		})
		.show();
	}
	
	public void showCurrentActivitySrcCode() {
		switch (tab_layout.getSelectedTabPosition()) {
			case 0:
			SourceCodeDialog.show(DesignActivity.this, getXmlCode());
			break;
			case 1:
			SourceCodeDialog.show(DesignActivity.this, getJavaCode());
			break;
			
			case 2:
			SourceCodeDialog.show(DesignActivity.this, getJavaCode());
			break;
		}
	}
	
	private void notifyComponentListActivityChanged(String activityName) {
		if (activityName == null) return;
		String act = activityName;
		if (act.endsWith(".java")) act = act.substring(0, act.length() - 5);
		
		try {
			Object frag = getFragmentFromViewPager(2);
			if (frag != null) {
				try {
					java.lang.reflect.Method m = frag.getClass().getMethod("setActivityNameAndRefresh", String.class);
					m.invoke(frag, act);
					android.util.Log.i("DesignActivity", "ComponentList refreshed for " + act);
					return;
				} catch (NoSuchMethodException ignore) {}
				try {
					java.lang.reflect.Field f = frag.getClass().getDeclaredField("activityName");
					f.setAccessible(true);
					f.set(frag, act);
					try {
						java.lang.reflect.Method r = frag.getClass().getMethod("refreshComponentList");
						r.invoke(frag);
					} catch (NoSuchMethodException ignore2) {
						try {
							java.lang.reflect.Method r2 = frag.getClass().getMethod("refreshUi");
							r2.invoke(frag);
						} catch (Throwable ignore3) {}
					}
				} catch (Throwable t2) {
					android.util.Log.w("DesignActivity", "component field refresh", t2);
				}
			}
		} catch (Throwable t) {
			android.util.Log.w("DesignActivity", "notifyComponentList", t);
		}
	}
	
	
	private void showCreateCustomViewDialog() {
		Intent intent = new Intent(getApplicationContext(),
		com.nexusteam.blacklogics.manage.view.AddCustomViewActivity.class);
		intent.putExtra("sc_id", sc_id);
		startActivityForResult(intent, 266);
	}
	
	public void showCustomBlocksDialog() {
		CustomBlocksDialog dialog = CustomBlocksDialog.newInstance(sc_id);
		dialog.show(getSupportFragmentManager(), "CustomBlocksDialog");
	}
	
	@Override
	public void onBlocksSelected(List<CustomBlocksDialog.Block> selectedBlocks) {
		if (selectedBlocks == null || selectedBlocks.isEmpty()) {
			showMessage(StringResourceManager.a().a((Context) this, R.string.ui_no_blocks_selected));
			return;
		}
		
		try {
			File blocksFile = new File(getProjectBlocksPath());
			JSONArray existingBlocks = new JSONArray();
			
			if (blocksFile.exists()) {
				String existingJson = FileUtil.readFile(blocksFile.getAbsolutePath());
				if (!existingJson.isEmpty()) {
					existingBlocks = new JSONArray(existingJson);
				}
			}
			
			JSONObject myBlocks = null;
			for (int i = 0; i < existingBlocks.length(); i++) {
				JSONObject cat = existingBlocks.getJSONObject(i);
				if ("My Blocks".equals(cat.getString("name"))) {
					myBlocks = cat;
					break;
				}
			}
			if (myBlocks == null) {
				myBlocks = new JSONObject();
				myBlocks.put("name", "My Blocks");
				myBlocks.put("color", "#2196F3");
				myBlocks.put("blocks", new JSONArray());
				existingBlocks.put(myBlocks);
			}
			
			JSONArray blocksArray = myBlocks.getJSONArray("blocks");
			for (CustomBlocksDialog.Block block : selectedBlocks) {
				JSONObject blockObj = new JSONObject();
				blockObj.put("id", block.id);
				blockObj.put("type", block.type);
				blockObj.put("views", block.views);
				blockObj.put("code", block.code);
				blockObj.put("color", block.color);
				if (!block.tty.isEmpty()) {
					blockObj.put("tty", block.tty);
				}
				blocksArray.put(blockObj);
			}
			
			FileUtil.writeFile(blocksFile.getAbsolutePath(), existingBlocks.toString(2));
			showMessage(StringResourceManager.a().a((Context) this, R.string.ui_custom_blocks_imported_successfully));
			
			refreshBlocksView();
			
		} catch (Exception e) {
			e.printStackTrace();
			showMessage(StringResourceManager.a().a((Context) this, R.string.ui_error_importing_blocks, e.getMessage()));
		}
	}
	
	private String getProjectBlocksPath() {
		return FileHandler.getPettlePath() + "/blocks.json";
	}
	
	private void refreshBlocksView() {
	}
	
	
	public void installBuiltApk() {
		String PATH = apkPath;
		java.io.File file = new java.io.File(PATH);
		if (file.exists()) {
			Intent intent = new Intent(Intent.ACTION_VIEW);
			intent.setDataAndType(uriFromFile(this, new java.io.File(PATH)), "application/vnd.android.package-archive");
			intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
			intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
			try {
				startActivity(intent);
			} catch (ActivityNotFoundException e) {
				e.printStackTrace();
				android.util.Log.e("TAG", "Error in opening the file!");
			}
		} else {
			Toast.makeText(this, StringResourceManager.a().a((Context) this, R.string.ui_apk_not_found), Toast.LENGTH_LONG).show();
		}
	}
	
	Uri uriFromFile(Context context, java.io.File file) {
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
			return androidx.core.content.FileProvider.getUriForFile(context, context.getApplicationContext().getPackageName() + ".provider", file);
		} else {
			return Uri.fromFile(file);
		}
	}
	
	@Override
	public void onErrorLog(String errorLog) {
		new CompileErrorSaver(sc_id).writeLogsToFile(errorLog);
		_q(errorLog);
	}
	
	@Override
	public void onLog(String log) {
	}
	
	@Override
	public void onDataRefreshed() {
	}
	
	@Override
	public void onRefreshFailed(String errorMessage) {
	}
	
	public void directXMLEdit() {
		Intent intent = new Intent(getApplicationContext(), com.nexusteam.blacklogics.activities.ViewCodeEditorActivity.class);
		intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		intent.putExtra("sc_id", sc_id);
		// activityBean extra removed; use project_file (ProjectFileBean) + layoutName
		intent.putExtra("layoutName", "main");
		intent.putExtra("code", getXmlCode());
		intent.putExtra("pkgName", pkgName);
		intent.putExtra("projectPath", getIntent().getStringExtra("projectPath"));
		startActivity(intent);
	}
	
	private void showLoadingDialog(Activity activity) {
		android.util.Log.d("BL_DESIGN", "loading dialog shown");
		try {
			if (loadingDialog == null) {
				loadingDialog = new Dialog(activity);
				loadingDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
				loadingDialog.setCancelable(false);
				loadingDialog.setContentView(R.layout.loading);
				try {
					com.nexusteam.blacklogics.themepack.ThemePackUi.applyLoadingLottie(
						loadingDialog.getWindow() != null
								? loadingDialog.getWindow().getDecorView() : null);
				} catch (Throwable ignored) {}
				
				if (loadingDialog.getWindow() != null) {
					loadingDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
					loadingDialog.getWindow().setLayout(
					WindowManager.LayoutParams.MATCH_PARENT,
					WindowManager.LayoutParams.MATCH_PARENT
					);
				}
			}
			
			if (!loadingDialog.isShowing()) {
				loadingDialog.show();
			}
		} catch (Exception e) {
			Log.e("SaveProject", "Error showing loading dialog", e);
		}
	}
	
	private void dismissLoadingDialog() {
		android.util.Log.d("BL_DESIGN", "loading dialog dismissed");
		try {
			if (loadingDialog != null && loadingDialog.isShowing()) {
				loadingDialog.dismiss();
			}
		} catch (Exception e) {
			Log.e("SaveProject", "Error dismissing loading dialog", e);
		}
	}
	
	private void showToastSafe(final Activity activity, final String message) {
		if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
		
		activity.runOnUiThread(new Runnable() {
			@Override
			public void run() {
				try {
					Toast.makeText(activity, message, Toast.LENGTH_SHORT).show();
				} catch (Exception e) {
					Log.e("SaveProject", "Error showing toast", e);
				}
			}
		});
	}
	
	@Deprecated
	public void qr(final String _s) {
		runOnUiThread(new Runnable() {
			@Override
			public void run() {
				Toast.makeText(getApplicationContext(), _s, Toast.LENGTH_SHORT).show();
			}
		});
	}
	
	private void copyDirRecursive(File src, File dst) {
		if (src == null || !src.exists()) {
			return;
		}
		if (src.isDirectory()) {
			if (!dst.exists() && !dst.mkdirs()) {
				mLogger.e("AssetSync", "Failed to create dir: " + dst.getAbsolutePath());
				return;
			}
			File[] children = src.listFiles();
			if (children != null) {
				for (File child : children) {
					copyDirRecursive(child, new File(dst, child.getName()));
				}
			}
		} else {
			InputStream in = null;
			OutputStream out = null;
			try {
				in = new FileInputStream(src);
				out = new FileOutputStream(dst);
				byte[] buffer = new byte[8192];
				int len;
				while ((len = in.read(buffer)) > 0) {
					out.write(buffer, 0, len);
				}
			} catch (IOException e) {
				mLogger.e("AssetSync", "Failed to copy " + src.getAbsolutePath() + " -> " + dst.getAbsolutePath() + ": " + e);
			} finally {
				try { if (in != null) in.close(); } catch (IOException e) { }
				try { if (out != null) out.close(); } catch (IOException e) { }
			}
		}
	}
	
	private void syncFontsAndSoundsToAssets() {
		String externalRoot = FileUtil.getExternalStorageDir();
		File fontsSrc = new File(externalRoot + "/.blacklogics/resources/fonts/" + sc_id + "/");
		File soundsSrc = new File(externalRoot + "/.blacklogics/resources/sounds/" + sc_id + "/");
		
		String assetsBase = externalRoot + "/.blacklogics/data/" + sc_id + "/files/assets/";
		String soundFileBase = externalRoot + "/.blacklogics/mysc/" + sc_id + "/app/src/main/res/";
		File fontsDst = new File(assetsBase, "fonts");
		File soundsDst = new File(soundFileBase, "raw");
		
		if (fontsSrc.exists() && fontsSrc.isDirectory()) {
			copyDirRecursive(fontsSrc, fontsDst);
			mLogger.d("AssetSync", "Synced fonts: " + fontsSrc.getAbsolutePath() + " -> " + fontsDst.getAbsolutePath());
		} else {
			mLogger.w("AssetSync", "Fonts source not found: " + fontsSrc.getAbsolutePath());
		}
		
		if (soundsSrc.exists() && soundsSrc.isDirectory()) {
			copyDirRecursive(soundsSrc, soundsDst);
			mLogger.d("AssetSync", "Synced sounds: " + soundsSrc.getAbsolutePath() + " -> " + soundsDst.getAbsolutePath());
		} else {
			mLogger.w("AssetSync", "Sounds source not found: " + soundsSrc.getAbsolutePath());
		}
	}
	
	private void copyAssets() {
		AssetCopyUtil.copyAssetsToExternalStorage(this, "icon", ".blacklogics/mysc/" + sc_id + "/app/src/main/res/mipmap/");
		AssetCopyUtil.copyAssetsToExternalStorage(this, "default_image", ".blacklogics/mysc/" + sc_id + "/app/src/main/res/drawable-xhdpi/");
	}
	
	/** Stored bean (ly) for a layout name, or null. Single source of truth for toolbar/statusbar/fab. */
	private ProjectFileBean storedFileBean(String layoutOrXml) {
		try {
			if (layoutOrXml == null || layoutOrXml.isEmpty() || sc_id == null) return null;
			String xml = layoutOrXml.endsWith(".xml") ? layoutOrXml : layoutOrXml + ".xml";
			ly l = ma.b(sc_id);
			return l == null ? null : l.a(xml);
		} catch (Throwable t) { return null; }
	}
	
	public static boolean isToolbarEnabled(String scId, String layoutName) {
		try {
			String xml = layoutName.endsWith(".xml") ? layoutName : layoutName + ".xml";
			ProjectFileBean b = ma.b(scId).a(xml);
			return b != null && b.hasActivityOption(1);
		} catch (Throwable t) { return false; }
	}
	
	public static boolean isEnableFab(String scId, String layoutName) {
		try {
			String xml = layoutName.endsWith(".xml") ? layoutName : layoutName + ".xml";
			ProjectFileBean b = ma.b(scId).a(xml);
			return b != null && b.hasActivityOption(8);
		} catch (Throwable t) { return false; }
	}
	
	
	@Override
	protected boolean isAdapterReady() {
		
		if (customViewPager == null) return false;
		
		if (customViewPager.getAdapter() == null) return false;
		if (customViewPager.getAdapter().getCount() == 0) return false;
		
		Fragment f = getFragmentFromViewPager(customViewPager.getCurrentItem());
		return f != null && f.isAdded();
	}
	
	private void initializeActivityList() {
		// No-op: activity list is owned by project storage / ProjectFileBean (ma.b(scId).a(...))
		// Keep activityName / layoutName / fileBean in sync instead.
		if (activityName == null || activityName.isEmpty()) {
			activityName = "MainActivity";
			defaultAcName = "MainActivity";
		}
		if (layoutName == null || layoutName.isEmpty()) {
			layoutName = "main";
			defaultLayName = "main";
		}
	}
	
	/** @deprecated Use getCurrentFileBean() / activityName + layoutName. Kept for any leftover callers. */
	public com.nexusteam.internal.beans.ProjectFileBean getCurrentActivityBean() {
		return fileBean != null ? fileBean : ProjectFileBeanFactory.createActivity(
		layoutName != null ? layoutName : "main", 0, false, false, true, false);
	}
	
	
	
	public static String getScId() {
		return scId;
	}
	
	public String getXmlCode() {
		try {
			if (!isAdapterReady()) {
				return "Failed to generate xml code.";
			}
			
			ViewBuilderFragmentActivity viewFragment = (ViewBuilderFragmentActivity) getFragmentFromViewPager(0);
			
			String formattedXml = "";
			
			if (viewFragment.viewEditor != null) {
				formattedXml = viewFragment.getXMLCodeForEditor();
			}
			
			if (formattedXml == null || formattedXml.trim().isEmpty()) {
				return "Failed to generate XML layout. Please check your design.";
			}
			
			return formattedXml;
			
		} catch (Exception e) {
			e.printStackTrace();
			return "Error generating XML: " + e.getMessage();
		}
	}
	
	private Fragment getFragmentFromViewPager(int position) {
		if (designAdapterFragmentAdapter == null) return null;
		return designAdapterFragmentAdapter.getFragment(position);
	}
	
	public class DesignAdapterFragmentAdapter extends FragmentStatePagerAdapter {
		
		private final SparseArray<Fragment> fragmentMap = new SparseArray<>();
		private int tabCount = 0;
		
		public DesignAdapterFragmentAdapter(FragmentManager fm) {
			super(fm);
		}
		
		public void setTabCount(int count) {
			this.tabCount = count;
			notifyDataSetChanged();
		}
		
		@Override
		public int getCount() {
			return tabCount;
		}
		
		@Override
		public CharSequence getPageTitle(int position) {
			switch (position) {
				case 0:
				return "View";
				case 1:
				return "Event";
				case 2:
				return "Component";
				default:
				return "View";
			}
		}
		
		@Override
		public Fragment getItem(int position) {
			if (position == 0) return new ViewBuilderFragmentActivity();
			if (position == 1) return new com.nexusteam.internal.editor.LogicListFragment();
			if (position == 2) return new com.nexusteam.internal.editor.ComponentListFragment();
			return new Fragment();
		}
		
		@Override
		public Object instantiateItem(ViewGroup container, int position) {
			Fragment fragment = (Fragment) super.instantiateItem(container, position);
			fragmentMap.put(position, fragment);
			return fragment;
		}
		
		@Override
		public void destroyItem(ViewGroup container, int position, Object object) {
			fragmentMap.remove(position);
			super.destroyItem(container, position, object);
		}
		
		public Fragment getFragment(int position) {
			return fragmentMap.get(position);
		}
	}
	
	private void startCleanTempThread() {
		
		new Thread(new Runnable() {
			
			@Override
			public void run() {
				FileUtil.deleteFile(baseMYSC);
				
				runOnUiThread(new Runnable() {
					@Override
					public void run() {
						BlackLogicsUtil.toast(
						StringResourceManager.a().a(DesignActivity.this, R.string.ui_done_cleaning_temporary_files)
						);
					}
				});
			}
		}).start();
	}
	
	public void resetSpinnerState() {
	}
	
	{
	}
	
	/** Build chalu hone par run button band, build khatam (success/fail/cancel) hone par wapas chalu. */
	private void setBuildRunning(final boolean running) {
		isBuildRunning = running;
		runOnUiThread(new Runnable() {
			@Override
			public void run() {
				if (execute_button == null) {
					return;
				}
				execute_button.setEnabled(!running);
				execute_button.setAlpha(running ? 0.6f : 1.0f);
				if (running) {
					execute_button.setText("Building...");
				} else if (executeButtonIdleText != null) {
					execute_button.setText(executeButtonIdleText);
				}
			}
		});
	}
	
	/** CompilerAsyncTask ke onPostExecute / onCancelled se aata hai. */
	private void onBuildFinished() {
		if (isFinishing()) {
			return;
		}
		setBuildRunning(false);
	}
	
	public void _processApk() {
		// UI thread: sirf editor save + objects banana. Baaki sab heavy kaam task ke andar hota hai.
		saveDesignBeforeRun();
		
		final Project project = new Project();
		project.setId(sc_id);
		project.setLogger(mLogger);
		final int minSdk = getMinSdk();
		final int targetSdk = getTargetSdk();
		
		CompilerAsyncTask task = new CompilerAsyncTask(DesignActivity.this);
		task.setProject(project);
		task.setLogListener(this);
		task.setProjectJson(FileUtil.getExternalStorageDir().concat("/.blacklogics/data/".concat(sc_id.concat("/project.json"))));
		if (FileUtil.isExistFile(jsonLibraryPath)) {
			task.setLibraryJsonPath(jsonLibraryPath);
		}
		task.setScId(sc_id);
		task.setRecycler(ah);
		task.setProgressPanel((View) findViewById(R.id.compile_panel), (TextView) findViewById(R.id.compile_status), (Button) findViewById(R.id.compile_cancel));
		task.setOnFinish(new Runnable() {
			@Override
			public void run() {
				onBuildFinished();
			}
		});
		task.setPreBuildAction(new Runnable() {
			@Override
			public void run() {
				prepareProjectForBuild(project, minSdk, targetSdk);
			}
		});
		task.execute(project);
	}
	
	/** CompilerAsyncTask.doInBackground ke start me chalta hai (background thread). */
	private void prepareProjectForBuild(Project project, int minSdk, int targetSdk) {
		String projectRoot = FileUtil.getExternalStorageDir() + "/.blacklogics/mysc/" + sc_id;
		String projectBase = FileUtil.getExternalStorageDir() + "/.blacklogics/data/" + sc_id;
		String binPath = projectRoot + "/bin";
		String genPath = projectRoot + "/gen";
		String proguardPath = projectBase + "/proguard-rules.pro";
		
		if (FileUtil.isExistFile(binPath)) {
			FileUtil.deleteFile(binPath);
			mLogger.d("ProjectSetup", "Deleted bin directory: " + binPath);
		}
		if (FileUtil.isExistFile(genPath)) {
			FileUtil.deleteFile(genPath);
			mLogger.d("ProjectSetup", "Deleted gen directory: " + genPath);
		}
		if (FileUtil.isExistFile(projectRoot + "/")) {
			mLogger.d("ProjectSetup", "Keeping project root: " + projectRoot);
		}
		
		SystemLogPrinter.start(mLogger);
		
		AndroidManifestGenerator freshManifest = new AndroidManifestGenerator();
		freshManifest.load(this, sc_id);
		String freshPkgName = freshManifest.getPackageName();
		if (freshPkgName != null && !freshPkgName.trim().isEmpty()) {
			pkgName = freshPkgName;
		}
		project.setPackageName(pkgName);
		String dexer = settings.getValue(BuildSettings.SETTING_DEXER, BuildSettings.SETTING_DEXER_DX);
		
		if (BuildSettings.SETTING_DEXER_R8.equals(dexer)) {
			project.getBuildSettings().setDexCompilerType(DexCompilerType.R8);
		} else if (BuildSettings.SETTING_DEXER_D8.equals(dexer)) {
			project.getBuildSettings().setDexCompilerType(DexCompilerType.D8);
		} else if (BuildSettings.SETTING_DEXER_DX.equals(dexer)) {
			project.getBuildSettings().setDexCompilerType(DexCompilerType.DX);
		}
		
		project.getBuildSettings().setJavaVersion(
		settings.getValue(BuildSettings.SETTING_JAVA_VERSION, BuildSettings.SETTING_JAVA_VERSION_1_7));
		
		File workingDir = new File(projectRoot, "build_temp");
		if (!workingDir.exists() && !workingDir.mkdirs()) {
			mLogger.e("ProjectSetup", "Failed to create working directory: " + workingDir.getAbsolutePath());
			throw new RuntimeException("Failed to create working directory");
		}
		project.setWorkingDirectory(workingDir);
		mLogger.d("ProjectSetup", "Set working directory: " + workingDir.getAbsolutePath());
		
		project.setLibraries(Library.fromFile(new File(projectRoot + "/app/libs/")));
		
		project.setProjectName(scName);
		
		project.setProguardFile(new File(proguardPath));
		
		List<File> resourceDirs = new ArrayList<>();
		resourceDirs.add(new File(FileUtil.getExternalStorageDir() + "/.blacklogics/data/" + sc_id + "/files/resource/"));
		resourceDirs.add(new File(projectRoot + "/app/src/main/res/"));
		project.setResourcesFiles(resourceDirs);
		
		project.setOutputFile(new File(projectRoot + "/"));
		
		FileUtil.deleteFile(new File(project.getOutputFile(), "bin").getAbsolutePath());
		FileUtil.deleteFile(new File(project.getOutputFile(), "gen").getAbsolutePath());
		
		List<File> javaFiles = new ArrayList<>();
		javaFiles.add(new File(projectRoot + "/app/src/main/java/" + pkgName.replace(".", "/") + "/"));
		javaFiles.add(new File(FileUtil.getExternalStorageDir() + "/.blacklogics/data/" + sc_id + "/files/java/"));
		// The generated support classes (BlockRuntime, RequestNetwork, BluetoothConnect,
		// MyFirebaseMessagingService ...) are written into app/src/main/java/com/nexusteam/blacklogics.
		// That folder was never given to the compiler, so ECJ only compiled the activity package and
		// every palette block calling BlockRuntime.setColorAttr(...) failed with "cannot find symbol".
		File supportDir = new File(projectRoot + "/app/src/main/java/com/nexusteam/blacklogics/");
		javaFiles.add(supportDir);
		ensureBlockRuntime(supportDir);
		project.setJavaFiles(javaFiles);
		
		project.setManifestFile(new File(projectRoot + "/app/src/main/AndroidManifest.xml"));
		
		project.setVersionName(varName);
		
		syncFontsAndSoundsToAssets();
		String assetsPath = FileUtil.getExternalStorageDir() + "/.blacklogics/data/" + sc_id + "/files/assets/";
		if (!android.text.TextUtils.isEmpty(assetsPath)) {
			File assetsDir = new File(assetsPath);
			if (assetsDir.exists() && assetsDir.isDirectory() && assetsDir.canRead()) {
				project.setAssetsFile(assetsDir);
				mLogger.d("ProjectSetup", "Set assets folder: " + assetsDir.getAbsolutePath());
			} else {
				mLogger.w("ProjectSetup", "Assets path invalid or inaccessible: " + assetsPath);
			}
		}
		
		project.setLogger(mLogger);
		project.setMinSdk(minSdk);
		project.setVersionCode(Integer.parseInt(varCode));
		project.setTargetSdk(targetSdk);
		
	}

	/**
	 * Makes sure com/nexusteam/blacklogics/BlockRuntime.java is on disk before the compiler runs.
	 * The palette blocks (setColorAttr / setIntAttr / setBoolAttr / setMenu ...) call it, and a
	 * project that was created or restored before this file existed had no such class at all.
	 */
	private void ensureBlockRuntime(File supportDir) {
		try {
			File target = new File(supportDir, "BlockRuntime.java");
			if (target.isFile() && target.length() > 0) return;
			if (!supportDir.exists() && !supportDir.mkdirs()) {
				mLogger.e("ProjectSetup", "Cannot create support dir " + supportDir.getAbsolutePath());
				return;
			}
			java.io.FileWriter writer = null;
			try {
				writer = new java.io.FileWriter(target);
				writer.write(Lx.m());
				mLogger.d("ProjectSetup", "BlockRuntime.java written to " + supportDir.getAbsolutePath());
			} finally {
				if (writer != null) {
					try { writer.close(); } catch (Exception ignored) {}
				}
			}
		} catch (Throwable t) {
			mLogger.e("ProjectSetup", "BlockRuntime.java could not be written: " + t.getMessage());
		}
	}
	
	public void _a() {
	}
	
	public void toAABManager() {
		Intent intent = new Intent(getApplicationContext(),
		com.nexusteam.sdk.project.aab.ManageAABActivity.class);
		intent.putExtra("sc_id", sc_id);
		startActivity(intent);
	}
	
	public void toKeystoreManager() {
		Intent intent = new Intent(getApplicationContext(),
		com.nexusteam.sdk.project.keystore.ManageKeystoreActivity.class);
		intent.putExtra("sc_id", sc_id);
		startActivity(intent);
	}
	
	public void toAssets() {
		Intent intent = new Intent(getApplicationContext(), ManageAssetsActivity.class);
		intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		intent.putExtra("sc_id", sc_id);
		startActivity(intent);
	}
	
	public void toMaterialManager() {
		Intent i = new Intent(getApplicationContext(), MaterialManagerActivity.class);
		i.putExtra("sc_id", sc_id);
		startActivity(i);
	}
	
	public void toJava() {
		Intent intent = new Intent(getApplicationContext(), ManageJavaActivity.class);
		intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		intent.putExtra("sc_id", sc_id);
		intent.putExtra("pkgName", pkgName);
		startActivity(intent);
	}
	
	public void toNativelibs() {
		Intent intent = new Intent(getApplicationContext(), ManageNativelibsActivity.class);
		intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		intent.putExtra("sc_id", sc_id);
		startActivity(intent);
	}
	
	public void toPermission() {
		Intent intent = new Intent(getApplicationContext(), com.nexusteam.blacklogics.permission.ManagePermissionActivity.class);
		intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		intent.putExtra("sc_id", sc_id);
		startActivity(intent);
	}
	
	public void toResource() {
		Intent intent = new Intent(getApplicationContext(), ManageResourceActivity.class);
		intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		intent.putExtra("sc_id", sc_id);
		startActivity(intent);
	}
	
	public void toProguard() {
		Intent intent = new Intent(getApplicationContext(), ManageProguardActivity.class);
		intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		intent.putExtra("sc_id", sc_id);
		startActivity(intent);
	}
	
	public void toStringfog() {
		Intent intent = new Intent(getApplicationContext(), ManageStringfogActivity.class);
		intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		intent.putExtra("sc_id", sc_id);
		startActivity(intent);
	}
	
	public void toStringManager() {
		Intent intent = new Intent(getApplicationContext(), StringManagerActivity.class);
		intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		intent.putExtra("sc_id", sc_id);
		startActivity(intent);
	}
	public void toColorManager() {
		Intent intent = new Intent(getApplicationContext(),
		com.nexusteam.blacklogics.design.ColorManagerActivity.class);
		intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		intent.putExtra("sc_id", sc_id);
		startActivity(intent);
	}
	public void toStyleManager() {
		Intent intent = new Intent(getApplicationContext(),
		com.nexusteam.blacklogics.design.StyleManagerActivity.class);
		intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		intent.putExtra("sc_id", sc_id);
		startActivity(intent);
	}
	public void toDimenManager() {
		Intent intent = new Intent(getApplicationContext(),
		com.nexusteam.blacklogics.design.DimenManagerActivity.class);
		intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		intent.putExtra("sc_id", sc_id);
		startActivity(intent);
	}
	public void toIntegerManager() {
		Intent intent = new Intent(getApplicationContext(),
		com.nexusteam.blacklogics.design.IntegerManagerActivity.class);
		intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		intent.putExtra("sc_id", sc_id);
		startActivity(intent);
	}
	public void toBoolManager() {
		Intent intent = new Intent(getApplicationContext(),
		com.nexusteam.blacklogics.design.BoolManagerActivity.class);
		intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		intent.putExtra("sc_id", sc_id);
		startActivity(intent);
	}
	public void toArrayManager() {
		Intent intent = new Intent(getApplicationContext(),
		com.nexusteam.blacklogics.design.ArrayManagerActivity.class);
		intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		intent.putExtra("sc_id", sc_id);
		startActivity(intent);
	}
	public void toPluralsManager() {
		Intent intent = new Intent(getApplicationContext(),
		com.nexusteam.blacklogics.design.PluralsManagerActivity.class);
		intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		intent.putExtra("sc_id", sc_id);
		startActivity(intent);
	}
	
	public void toLocalLibrary() {
		Intent intent = new Intent(getApplicationContext(), ManageLocalLibraryActivity.class);
		intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		intent.putExtra("sc_id", sc_id);
		startActivity(intent);
	}
	
	public void toManageImageActivity() {
		Intent intent = new Intent(getApplicationContext(),
		com.nexusteam.blacklogics.editor.manage.image_manager.ManageImageActivity.class);
		intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		intent.putExtra("sc_id", sc_id);
		startActivityForResult(intent, 231);
	}
	
	public void toManageFontActivity() {
		Intent intent = new Intent(getApplicationContext(), com.nexusteam.internal.editor.manage.font.ManageFontActivity.class);
		intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		intent.putExtra("sc_id", sc_id);
		startActivityForResult(intent, 228);
	}
	
	public void toManageSoundActivity() {
		Intent intent = new Intent(getApplicationContext(), com.nexusteam.blacklogics.editor.manage.sound_manager.ManageSoundActivity.class);
		intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		intent.putExtra("sc_id", sc_id);
		startActivityForResult(intent, 232);
	}
	
	public void toManageViewActivity() {
		Intent intent = new Intent(getApplicationContext(),
		com.nexusteam.blacklogics.manage.view.ManageViewActivity.class);
		intent.putExtra("sc_id", sc_id);
		intent.putExtra("compatUseYn", "Y");
		startActivityForResult(intent, 270);
	}
	
	public void toSrcViewer() {
		Intent intent = new Intent(getApplicationContext(), SrcViewerActivity.class);
		intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		intent.putExtra("sc_id", sc_id);
		startActivity(intent);
	}
	
	public void toLibraryManager() {
		Intent intent = new Intent(getApplicationContext(), com.nexusteam.internal.editor.manage.library.ManageLibraryActivity.class);
		intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
		intent.putExtra("sc_id", sc_id);
		startActivityForResult(intent, 10); 
	}
	
	public void toEncryptManager() {
		Intent intent = new Intent(getApplicationContext(), ResourceEncryptActivity.class);
		intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		intent.putExtra("sc_id", sc_id);
		startActivity(intent);
	}
	
	public void toEncryptDex() {
		Intent intent = new Intent(getApplicationContext(), DexEncryptionActivity.class);
		intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		intent.putExtra("sc_id", sc_id);
		startActivity(intent);
	}
	
	public void toLogcatViewer() {
		Intent i = new Intent(this, LogcatViewerActivity.class);
		i.putExtra("package_name", pkgName);
		startActivity(i);
	}
	
	public void toManifestEditor() {
		Intent intent = new Intent(getApplicationContext(), AndroidManifestEditorActivity.class);
		intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		intent.putExtra("sc_id", sc_id);
		startActivity(intent);
	}
	
	{
	}
	
	
	public void _q(final String _q) {
		Snackbar snackbar = Snackbar.make(anchor, StringResourceManager.a().a((Context) this, R.string.ui_show_compile_log), Snackbar.LENGTH_LONG);
		
		snackbar.setAnchorView(R.id.anchor);
		
		snackbar.setAction(R.string.common_word_show, new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				Intent intent = new Intent(getApplicationContext(), CompileLogActivity.class);
				intent.putExtra("error", _q);
				intent.putExtra("sc_id", sc_id);
				intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
				startActivity(intent);
			}
		});
		
		snackbar.show();
	}
	
	
	public void _setupTabs() {
		designAdapterFragmentAdapter =
		new DesignAdapterFragmentAdapter(getSupportFragmentManager());
		
		customViewPager.setAdapter(designAdapterFragmentAdapter);
		
		designAdapterFragmentAdapter.setTabCount(3);
		
		customViewPager.setOffscreenPageLimit(2);
		customViewPager.setCurrentItem(0);
		
		tab_layout.addTab(tab_layout.newTab().setText(StringResourceManager.a().a((Context) this, R.string.view)));
		tab_layout.addTab(tab_layout.newTab().setText(StringResourceManager.a().a((Context) this, R.string.ui_event)));
		tab_layout.addTab(tab_layout.newTab().setText(StringResourceManager.a().a((Context) this, R.string.ui_component)));
		
		tab_layout.setupWithViewPager(customViewPager);
		tab_layout.setInlineLabel(true);
	}
	
	
	public void _ensureJavaCode(final String _className, final String _code) {
		if (!complex.isJavaActivityAvailable(_className)) {
			complex.setJavaCode(_className, _code);
		}
		
	}
	
	public void _setupViewPagerListener() {
		customViewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
			@Override
			public void onPageSelected(int position) {
				pos = position;
				try {
					ViewBuilderFragmentActivity editorFrag =
					(ViewBuilderFragmentActivity) getFragmentFromViewPager(0);
					if (editorFrag != null) editorFrag.setPropertyPanelVisible(position == 0);
				} catch (Throwable ignore) {}
				
				if (position == 0) {
					if (projectFileSelector != null) {
						projectFileSelector.setFileType(0);
						projectFileSelector.a();
					}
				} else {
					if (projectFileSelector != null) {
						projectFileSelector.setFileType(1);
						projectFileSelector.a();
					}
				}
				
				tab_layout.getTabAt(position).select();
			}
			
			@Override
			public void onPageScrolled(int position, float offset, int offsetPx) {
			}
			
			@Override
			public void onPageScrollStateChanged(int state) {
			}
		});
	}
	
	public void _updateUndoRedoIcons() {
		ViewBuilderFragmentActivity viewFragment =
		(ViewBuilderFragmentActivity) getFragmentFromViewPager(0);
		
		boolean canUndo = false;
		boolean canRedo = false;
		
		if (viewFragment != null && viewFragment.viewEditor != null) {
			canUndo = viewFragment.canUndo();
			canRedo = viewFragment.canRedo();
		}
		
		applyUndoRedoIconState(undoMenuItem, canUndo);
		applyUndoRedoIconState(redoMenuItem, canRedo);
	}
	
	private void applyUndoRedoIconState(MenuItem item, boolean available) {
		if (item == null) return;
		
		item.setEnabled(available);
		if (item.getIcon() != null) {
			Drawable icon = item.getIcon().mutate();
			icon.setAlpha(available ? 255 : 97);
			item.setIcon(icon);
		}
	}
	
	public void _setCurrentActivity(final String _activityName) {
		if (_activityName == null || _activityName.trim().isEmpty()) return;
		
		String act = _activityName.trim();
		if (act.endsWith(".java")) act = act.substring(0, act.length() - 5);   // ✅ strip
		
		if (act.equals(activityName)
		&& act.equals(defaultAcName)
		&& layoutName != null
		&& layoutName.equals(defaultLayName)) {
			applyActivitySwitchToFragments(act, layoutName);
			return;
		}
		
		setCurrentActivityName(act);
		activityName  = act;
		defaultAcName = act;
		
		// Derive layout from ProjectFileBean / naming convention — single source of truth
		String linkedLayout = null;
		if (fileBean != null && act.equals(fileBean.getActivityName())) {
			linkedLayout = fileBean.fileName; // layout name without .xml
		}
		if (linkedLayout == null || linkedLayout.isEmpty()) {
			if ("MainActivity".equalsIgnoreCase(act)) {
				linkedLayout = "main";
			} else {
				String base = act.endsWith("Activity")
				? act.substring(0, act.length() - 8) : act;
				if (base.length() > 0) {
					linkedLayout = Character.toLowerCase(base.charAt(0))
					+ (base.length() > 1 ? base.substring(1) : "");
				}
			}
		}
		
		// ✅ Bean refresh — ProjectFileBean authoritative
		String beanLayout = linkedLayout != null ? linkedLayout : "main";
		try {
			ProjectFileBean _st1 = storedFileBean(beanLayout);
			fileBean = _st1 != null ? _st1 : ProjectFileBeanFactory.createActivity(
			beanLayout, 0, false, false, true, false);
		} catch (Throwable ignore) {}
		
		// keep simple fields in sync
		activityName = act;
		if (linkedLayout != null) layoutName = linkedLayout;
		
		
		try { complex.setActivityName(act); } catch (Throwable ignore) {}
	
		applyActivitySwitchToFragments(act, linkedLayout);
		
		if (projectFileSelector != null) {
			projectFileSelector.setFileType(0);
			if (linkedLayout != null) projectFileSelector.setShownText(linkedLayout);
		}
	}
	
	
	public void _setCurrentLayout(final String _layoutName) {
		if (_layoutName == null || _layoutName.trim().isEmpty()) return;
		
		String lay = _layoutName.trim();
		if (lay.endsWith(".xml")) lay = lay.substring(0, lay.length() - 4);
		final String layout = lay;
		
		if (!suppressEditorSave) saveCurrentEditorLayoutNow();
		setFragmentCustomFlag(false);
		
		setCurrentLayoutName(layout);
		defaultLayName = layoutName = layout;
		
		// keep fields + ProjectFileBean in sync (single source of truth)
		layoutName = layout;
		
		String linkedAct = activityName;
		if (fileBean != null && layout.equals(fileBean.fileName)) {
			linkedAct = fileBean.getActivityName();
		}
		
		if (linkedAct != null && !linkedAct.isEmpty() && !linkedAct.equals(activityName)) {
			activityName = linkedAct;
			defaultAcName = linkedAct;
			setCurrentActivityName(linkedAct);
			try { complex.setActivityName(linkedAct); } catch (Throwable ignore) {}
			
		}
		
		// ✅ Bean refresh — layout ke saath
		try {
			ProjectFileBean _st2 = storedFileBean(layout);
			fileBean = _st2 != null ? _st2 : ProjectFileBeanFactory.createActivity(
			layout, 0, false, false, true, false);
			
		} catch (Throwable ignore) {}
		
		
		
		applyActivitySwitchToFragments(linkedAct, layout);
		
		if (projectFileSelector != null) {
			projectFileSelector.setFileType(0);
			projectFileSelector.setShownText(layout);
		}
	}
	
	/** One-time: migrate BlockStorage keys (id_event_activity) → lw (id_event). Call once, then delete. */
	private void migrateBlockStorageToLw() {
		if (sc_id == null) return;
		try {
			ly project = ma.b(sc_id);
			if (project == null) return;
			ArrayList<ProjectFileBean> acts = project.a();
			if (acts == null) return;
			for (ProjectFileBean bean : acts) {
				String javaName = bean.getJavaName();
				if (javaName == null) continue;
				ArrayList<EventBean> events = ma.a(sc_id).j(javaName);
				if (events == null) continue;
				for (EventBean ev : events) {
					String oldKey = ev.targetId + "_" + ev.eventName + "_" + javaName;
					ArrayList<BlockBean> old = com.nexusteam.internal.BlockStorage.load(oldKey);
					if (old != null && !old.isEmpty()) {
						String newKey = ev.targetId + EventBean.SEPARATOR + ev.eventName;
						ma.a(sc_id).a(javaName, newKey, old);
					}
				}
			}
			ma.a(sc_id).d();
			android.util.Log.d("MIGRATION", "BlockStorage→lw done");
		} catch (Throwable t) {
			android.util.Log.e("MIGRATION", "failed", t);
		}
	}
	
	private void applyActivitySwitchToFragments(final String actName, final String layoutName) {
		runOnUiThread(new Runnable() {
			@Override
			public void run() {
				try {
					final ViewBuilderFragmentActivity viewFragment =
					(ViewBuilderFragmentActivity) getFragmentFromViewPager(0);
					if (viewFragment != null) {
						String wantLay = layoutName;
						if (wantLay != null && wantLay.endsWith(".xml")) {
							wantLay = wantLay.substring(0, wantLay.length() - 4);
						}
						String curLay = viewFragment.layoutName;
						if (curLay != null && curLay.endsWith(".xml")) {
							curLay = curLay.substring(0, curLay.length() - 4);
						}
						boolean layoutChanged = wantLay != null && !wantLay.equals(curLay);
						boolean activityChanged = actName != null
						&& !actName.equals(viewFragment.activityName);
						
						if (actName != null && !viewFragment.isCustomLayout) {
							viewFragment.activityName = actName;
						}
						if (wantLay != null) {
							viewFragment.layoutName = wantLay;
							try {
								if (viewFragment.viewEditor != null) {
									viewFragment.clearAllIds();
								}
							} catch (Throwable ignore) {}
							try {
								if (viewFragment.viewEditor != null) {
									viewFragment.setViewName(wantLay + ".xml");
								}
							} catch (Throwable ignore) {}
						}
						if (layoutChanged || activityChanged || viewFragment.isCustomLayout) {
							logMem("before loadLayout");
							android.util.Log.d("BL_DESIGN", "calling fragment.loadLayout()");
							try {
								viewFragment.loadLayout();
								android.util.Log.d("BL_DESIGN", "loadLayout() ok");
								logMem("after loadLayout");
							} catch (Throwable t) {
								android.util.Log.e("BL_DESIGN", "loadLayout() CRASH", t);
								throw t;
							}
							try { viewFragment.u(); } catch (Throwable ignore) {}
						}
					}
				} catch (Throwable t) {
					android.util.Log.e("DesignActivity", "view switch", t);
				}
				
				try {
					Fragment f1 = getFragmentFromViewPager(1);
					if (f1 instanceof com.nexusteam.internal.editor.LogicListFragment
					&& fileBean != null) {
						com.nexusteam.internal.editor.LogicListFragment lf =
						(com.nexusteam.internal.editor.LogicListFragment) f1;
						lf.setProjectFile(fileBean);
						lf.refreshEvents();
					}
				} catch (Throwable t) {
					android.util.Log.w("DesignActivity", "logic fragment refresh", t);
				}
				
				try {
					notifyComponentListActivityChanged(actName != null ? actName : activityName);
				} catch (Throwable t) {
					android.util.Log.w("DesignActivity", "component refresh on switch", t);
				}
			}
		});
	}
	
	
	private void setupActivityFileSystem() {
		try {
			activityFileController = new ActivityFileController(this, sc_id, complex);
			activityFileController.setOnProjectFileChangeListener(new OnProjectFileChangeListener() {
				@Override
				public void onProjectFileSelected(int type, ProjectFileBean file) {
					if (file == null) return;
					switchToProjectFile(file);
				}
			});
			activityFileController.ensureProjectFileListBootstrapped();
			activityFileController.syncFromComplex();
		} catch (Throwable t) {
			android.util.Log.e("DesignActivity", "setupActivityFileSystem", t);
		}
		try {
			projectFileSelector = findViewById(R.id.file_selector);
			if (projectFileSelector != null) {
				projectFileSelector.setScId(sc_id);
				if (activityFileController != null) {
					projectFileSelector.setOnSelectedFileChangeListener(
					new HoBridge(activityFileController.getChangeListener()));
				}
			}
		} catch (Throwable t) {
			android.util.Log.w("DesignActivity", "no file_selector in layout", t);
		}
	}
	
	
	@Override
	protected void onActivityResult(int requestCode, int resultCode, Intent data) {
		super.onActivityResult(requestCode, resultCode, data);
		
		if (requestCode == 231 && resultCode == RESULT_OK) {
			try {
				ViewBuilderFragmentActivity editorFrag =
				(ViewBuilderFragmentActivity) getFragmentFromViewPager(0);
				if (editorFrag != null) editorFrag.reloadViews();
			} catch (Throwable t) {
				android.util.Log.w("DesignActivity", "ManageImage result", t);
			}
		}
		
		
		if ((requestCode == 263 || requestCode == 264 || requestCode == 266 || requestCode == 270) && resultCode == RESULT_OK) {
			try {
				if (data != null && data.hasExtra("project_file")) {
					com.nexusteam.internal.beans.ProjectFileBean bean =
					data.getParcelableExtra("project_file");
					if (bean != null) {
						try {
							com.nexusteam.internal.ly ly = com.nexusteam.internal.ma.b(sc_id);
							if (ly != null) {
								boolean found = false;
								java.util.ArrayList list = bean.fileType == 0 ? ly.a() : ly.b();
								if (list != null) {
									for (int idx = 0; idx < list.size(); idx++) {
										Object o = list.get(idx);
										if (o instanceof com.nexusteam.internal.beans.ProjectFileBean
										&& bean.fileName != null
										&& bean.fileName.equals(((com.nexusteam.internal.beans.ProjectFileBean) o).fileName)) {
											list.set(idx, bean);
											found = true;
											break;
										}
									}
								}
								if (!found) {
									ly.a(bean);
								}
								ly.e();
							}
						} catch (Throwable ignore) {
						}
						try {
							com.nexusteam.blacklogics.activityfile.ActivitySyncBridge
							.syncNewOrUpdatedActivity(DesignActivity.this, sc_id, complex, bean);
						} catch (Throwable ignore) {
						}
						try {
							if (projectFileSelector != null) projectFileSelector.setXmlFileName(bean);
						} catch (Throwable ignore) {
						}
						try {
							switchToProjectFile(bean);
						} catch (Throwable ignore) {
						}
					}
				}
			} catch (Throwable t) {
				android.util.Log.e("DesignActivity", "AddView result", t);
			}
			try {
				if (projectFileSelector != null) projectFileSelector.a();
			} catch (Throwable ignore) {
			}
			try {
				if (activityFileController != null) {
					activityFileController.reload();
					activityFileController.handleActivityResult(requestCode, resultCode, data);
				}
			} catch (Throwable ignore) {
			}
			try {
				if (activityListChangedListener != null) activityListChangedListener.onActivityListChanged();
			} catch (Throwable ignore) {
			}
			try {
				if (pendingActivitySavedRunnable != null) {
					pendingActivitySavedRunnable.run();
					pendingActivitySavedRunnable = null;
				}
			} catch (Throwable ignore) {
			}
			try {
				if (ViewBuilderFragmentActivity.instance != null) {
					try {
						ViewBuilderFragmentActivity.instance.refreshUI();
					} catch (Throwable ignore) {}
					if (ViewBuilderFragmentActivity.instance.viewEditor != null) {
						// preset / activity config changed in ManageView: re-apply stored bean + widgets right now
						try {
							ViewBuilderFragmentActivity.instance.refreshFromStore();
							com.nexusteam.internal.beans.ProjectFileBean _fresh =
							ViewBuilderFragmentActivity.instance.getProjectFileBean();
							if (_fresh != null) fileBean = _fresh;
						} catch (Throwable ignore) {}
					}
				}
			} catch (Throwable ignore) {
			}
			return;
		}
		
		if (requestCode == 270 && resultCode == RESULT_OK) {
			try {
				if (projectFileSelector != null) projectFileSelector.a();
			} catch (Throwable ignore) {
			}
			try {
				if (activityFileController != null) {
					activityFileController.reload();
					if (data != null) {
						activityFileController.handleActivityResult(requestCode, resultCode, data);
					}
				}
			} catch (Throwable t) {
				android.util.Log.e("DesignActivity", "ManageView result", t);
			}
			return;
		}
		try {
			if (activityFileController != null
			&& activityFileController.handleActivityResult(requestCode, resultCode, data)) {
				return;
			}
		} catch (Throwable ignore) {
		}
	}
	
	public com.nexusteam.internal.beans.ProjectFileBean getCurrentFileBean() {
		return fileBean;
	}
	
	public void switchToProjectFile(com.nexusteam.internal.beans.ProjectFileBean bean) {
		if (bean == null) return;
		
		// ✅ fileBean update FIRST (BaseActivity.fileBean static hai)
		fileBean = bean;
		
		saveCurrentEditorLayoutNow();
		suppressEditorSave = true;
		try {
			if (bean.fileType == ProjectFileBean.PROJECT_FILE_TYPE_ACTIVITY) {
				String java = bean.getJavaName();          // "MainActivity.java"
				String xml  = bean.getXmlName();           // "main.xml"
				if (xml  != null && xml.endsWith(".xml"))   xml  = xml.substring(0, xml.length() - 4);
				if (java != null && java.endsWith(".java")) java = java.substring(0, java.length() - 5);
				
				setFragmentCustomFlag(false);
				if (java != null && java.length() > 0) _setCurrentActivity(java);
				if (xml  != null && xml.length()  > 0) _setCurrentLayout(xml);
				
			} else if (bean.fileType == ProjectFileBean.PROJECT_FILE_TYPE_CUSTOM_VIEW
			|| bean.fileType == ProjectFileBean.PROJECT_FILE_TYPE_DRAWER) {
				String xml = bean.getXmlName();
				if (xml == null || xml.isEmpty()) xml = bean.fileName;
				if (xml != null && xml.endsWith(".xml")) xml = xml.substring(0, xml.length() - 4);
				setFragmentCustomFlag(true);
				if (xml != null && xml.length() > 0) _setCurrentLayoutForCustom(xml);
			}
		} finally {
			suppressEditorSave = false;
		}
		setFragmentProjectFile(bean);
		pushBeanToLogicFragment();
	}
	
	private void setFragmentProjectFile(com.nexusteam.internal.beans.ProjectFileBean bean) {
		try {
			ViewBuilderFragmentActivity vf =
			(ViewBuilderFragmentActivity) getFragmentFromViewPager(0);
			if (vf != null) vf.setProjectFile(bean);
		} catch (Throwable t) {
			android.util.Log.e("DesignActivity", "setFragmentProjectFile", t);
		}
	}
	
	private void saveCurrentEditorLayoutNow() {
		try {
			ViewBuilderFragmentActivity vf =
			(ViewBuilderFragmentActivity) getFragmentFromViewPager(0);
			if (vf != null) vf.saveLayout();
		} catch (Throwable t) {
			android.util.Log.e("DesignActivity", "saveCurrentEditorLayoutNow", t);
		}
	}
	
	private void setFragmentCustomFlag(boolean isCustom) {
		try {
			ViewBuilderFragmentActivity vf =
			(ViewBuilderFragmentActivity) getFragmentFromViewPager(0);
			if (vf != null) {
				vf.isCustomLayout = isCustom;
			}
		} catch (Throwable ignore) {}
	}
	
	public void _setCurrentLayoutForCustom(final String _layoutName) {
		if (_layoutName == null || _layoutName.trim().isEmpty()) return;
		String lay = _layoutName.trim();
		if (lay.endsWith(".xml")) lay = lay.substring(0, lay.length() - 4);
		final String layout = lay;
		
		setCurrentLayoutName(layout);
		defaultLayName = layoutName = layout;
		// layoutName / fileBean already updated
		
		
		setFragmentCustomFlag(true);
		applyActivitySwitchToFragments(activityName, layout);
		
		if (projectFileSelector != null) {
			projectFileSelector.setFileType(0);
			String shown = layout.endsWith(".xml") ? layout : layout + ".xml";
			projectFileSelector.setShownText(shown);
		}
	}
	
	
	@Override
	public void generateJavaCode() {
		flushDesignBeforeRun();
	}
	
	
	public String getJavaCode() {
		SourceCodeGenerator codeGenerator = new SourceCodeGenerator(this, sc_id);
		return codeGenerator.generateCompleteJavaCode(
		activityName != null ? activityName : "MainActivity",
		layoutName != null ? layoutName : "main");
	}
	
	public void generateJavaCode(String acName, String layoutName) {
	}
	
	
	{
	}
	
	
	public void _interfaces() {
	}
	
	
	public void toAppCompatManager() {
		Intent intent = new Intent(getApplicationContext(), AppCompatManagerActivity.class);
		intent.putExtra("sc_id", sc_id);   // use whatever your project-id field is called
		startActivity(intent);
	}
	
	{
	}
	
	
	/** true while a save started by the Save button is running (a second tap must not start another). */
	private volatile boolean saving = false;

	public void _loading() {
		if (saving) return;
		// BadTokenException ("token is not valid; is your activity running?"): the click can arrive after
		// this activity is already finishing (quick relaunch from the project list, double tap) and
		// there is no window left to attach the dialog to.
		if (isFinishing() || isDestroyed()) return;
		// BaseAppCompatActivity ka loading dialog (wahi jo LogicEditor me dikhta hai).
		m();
		saving = true;
		
		ExecutorService executor = Executors.newSingleThreadExecutor();
		final Handler mainHandler = new Handler(Looper.getMainLooper());
		
		executor.execute(new Runnable() {
			@Override
			public void run() {
				
				Exception error = null;
				
				try {
					boolean success = saveView();
					if (!success) {
						throw new Exception("Save failed");
					}
				} catch (Exception e) {
					error = e;
				}
				
				final Exception finalError = error;
				
				mainHandler.post(new Runnable() {
					@Override
					public void run() {
						
						saving = false;
						o();
						
						if (finalError == null) {
							TheBlockLogicsUtil.showToast(
							getApplicationContext(),
							StringResourceManager.a().a(DesignActivity.this, R.string.ui_project_saved_2)
							);
						} else {
							TheBlockLogicsUtil.showToast(
							getApplicationContext(),
							StringResourceManager.a().a(DesignActivity.this, R.string.ui_project_save_failed, finalError.getMessage())
							);
						}
					}
				});
			}
		});
		executor.shutdown();   // the thread used to stay alive after every save
		
	}
	
	/** Run se pehle sirf editor ka current layout save karta hai. XML/Java extraction ab
*  CompilerAsyncTask ke "Generating source code..." step (ProjectBuilder) me hota hai. */	
	private void saveDesignBeforeRun() {
		try {
			saveCurrentEditorLayoutNow();
		} catch (Throwable t) {
			android.util.Log.e("DesignActivity", "saveDesignBeforeRun: saveLayout failed", t);
		}
	}
	
	private void flushDesignBeforeRun() {
		try {
			saveCurrentEditorLayoutNow();
		} catch (Throwable t) {
			android.util.Log.e("DesignActivity", "flush: saveLayout failed", t);
		}
		
		try {
			SourceCodeGenerator gen = new SourceCodeGenerator(this, sc_id);
			gen.extractAndSaveAllXmlCodes();
			gen.extractAllJavaCodes();
		} catch (Throwable t) {
			android.util.Log.e("DesignActivity", "flush: extract code failed", t);
			try {
				Toast.makeText(this, StringResourceManager.a().a((Context) this, R.string.ui_layout_export_failed, t.getMessage()), Toast.LENGTH_LONG).show();
			} catch (Throwable ignore) {}
		}
	}
	
	private void pushBeanToLogicFragment() {
		try {
			if (designAdapterFragmentAdapter == null) return;
			Fragment f = getFragmentFromViewPager(1);
			if (f instanceof com.nexusteam.internal.editor.LogicListFragment
			&& fileBean != null) {
				com.nexusteam.internal.editor.LogicListFragment lf =
				(com.nexusteam.internal.editor.LogicListFragment) f;
				lf.setProjectFile(fileBean);
				lf.refreshEvents();
			}
		} catch (Throwable t) {
			android.util.Log.e("DesignActivity", "pushBeanToLogicFragment failed", t);
		}
	}
	
	
	
	@Deprecated
	public void showMessage(String _s) {
		Toast.makeText(getApplicationContext(), _s, Toast.LENGTH_SHORT).show();
	}
	
	@Deprecated
	public int getLocationX(View _v) {
		int _location[] = new int[2];
		_v.getLocationInWindow(_location);
		return _location[0];
	}
	
	@Deprecated
	public int getLocationY(View _v) {
		int _location[] = new int[2];
		_v.getLocationInWindow(_location);
		return _location[1];
	}
	
	@Deprecated
	public int getRandom(int _min, int _max) {
		Random random = new Random();
		return random.nextInt(_max - _min + 1) + _min;
	}
	
	@Deprecated
	public ArrayList<Double> getCheckedItemPositionsToArray(ListView _list) {
		ArrayList<Double> _result = new ArrayList<Double>();
		SparseBooleanArray _arr = _list.getCheckedItemPositions();
		for (int _iIdx = 0; _iIdx < _arr.size(); _iIdx++) {
			if (_arr.valueAt(_iIdx))
			_result.add((double) _arr.keyAt(_iIdx));
		}
		return _result;
	}
	
	@Deprecated
	public float getDip(int _input) {
		return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, _input, getResources().getDisplayMetrics());
	}
	
	@Deprecated
	public int getDisplayWidthPixels() {
		return getResources().getDisplayMetrics().widthPixels;
	}
	
	@Deprecated
	public int getDisplayHeightPixels() {
		return getResources().getDisplayMetrics().heightPixels;
	}
}
