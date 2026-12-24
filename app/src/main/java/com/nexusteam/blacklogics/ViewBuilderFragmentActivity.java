package com.nexusteam.blacklogics;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.viewpager.widget.ViewPager;

import com.nexusteam.blacklogics.R;
import com.nexusteam.blacklogics.custom.LoadingDialog;
import com.nexusteam.internal.ViewAttrs;
import com.nexusteam.internal.ViewLayoutHelper;
import com.nexusteam.internal.XmlLayoutLoader;
import com.nexusteam.internal.beans.EventBean;
import com.nexusteam.internal.beans.HistoryViewBean;
import com.nexusteam.internal.beans.ProjectFileBean;
import com.nexusteam.internal.beans.ViewBean;
import com.nexusteam.internal.editor.view.ViewEditor;
import com.nexusteam.internal.editor.view.ViewProperty;
import com.nexusteam.internal.editor.view.ops.LayoutOps;
import com.nexusteam.internal.editor.view.ops.WidgetActionController;
import com.nexusteam.internal.editor.view.palette.PaletteWidget;
import com.nexusteam.internal.en;
import com.nexusteam.internal.fl;
import com.nexusteam.internal.gg;
import com.nexusteam.internal.gh;
import com.nexusteam.internal.gj;
import com.nexusteam.internal.hm;
import com.nexusteam.internal.hn;
import com.nexusteam.internal.hp;
import com.nexusteam.internal.jq;
import com.nexusteam.internal.lv;
import com.nexusteam.internal.lw;
import com.nexusteam.internal.lib.base.BaseActivity;
import com.nexusteam.internal.lib.base.BaseAppCompatActivity;
import com.nexusteam.internal.ma;

import java.util.ArrayList;
import java.util.Iterator;

public class ViewBuilderFragmentActivity extends Fragment {
	
	private static final String TAG = "VIEW_DEBUG";
	
	public static View fab;
	public static ViewBuilderFragmentActivity instance;
	public static boolean isMainActivity = true;
	public static String projectPath;
	public static String scName = "NewProject";
	public static String sc_id = "601";
	
	public String layoutName = "main";
	public String activityName = "MainActivity";
	public boolean isCustomLayout = false;
	
	public ViewEditor viewEditor;
	
	private ViewProperty viewProperty;
	private ProjectFileBean projectFile;
	private ProjectFileBean pendingBean;
	private ObjectAnimator showAnim;
	private ObjectAnimator hideAnim;
	private ValueAnimator panelAnim;
	private boolean panelAnimCancelled = false;
	/** Panel wrap_content hai; ye sirf pehle layout se pehle wali max doori hai (Event tab sabse lamba). */
	private static final int PANEL_HEIGHT_DP = 208;
	private boolean propertyShown = false;
	private boolean dragging = false;
	private Dialog loadingDialog;
	/** Kitne load chal rahe hain - nested load ek dusre ka dialog band na kare. */
	private int loadingRefs = 0;
	private final Handler uiHandler = new Handler(Looper.getMainLooper());
	private boolean paletteBuilt = false;
	private boolean xmlSyncRegistered = false;
	
	/** Race guard — har naya load generation badhata hai. */
	private volatile int loadGeneration = 0;
	
	private String lastAppliedSignature = "";
	
	// canvas rebuild asked for while the screen was not resumed (e.g. coming back from the code
	// editor): kept here and run once in onResume
	private ArrayList<ViewBean> pendingReloadBeans;
	private String pendingReloadXml;
	private ArrayList<ViewBean> pendingReloadOld;
	private String lastViewsSignature = "";
	
	// ================= XML SYNC RECEIVER =================
	
	private final BroadcastReceiver xmlSyncReceiver = new BroadcastReceiver() {
		@Override
		public void onReceive(Context context, Intent intent) {
			if (intent == null) return;
			String action = intent.getAction();
			String want = "com.nexusteam.blacklogics.ACTION_XML_SYNC";
			if (action == null || !action.equals(want)) {
				if (!intent.hasExtra("xml") && !intent.hasExtra("EXTRA_XML")) return;
			}
			String xml = intent.getStringExtra("xml");
			if (xml == null) xml = intent.getStringExtra("EXTRA_XML");
			String lay = intent.getStringExtra("layoutName");
			applyXmlFromCodeEditor(xml, lay);
		}
	};
	
	// ================= LIFECYCLE =================
	
	@NonNull
	@Override
	public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
	@Nullable Bundle savedInstanceState) {
		Log.e(TAG, "--> onCreateView START");
		View root = inflater.inflate(R.layout.view_builder_fragment, container, false);
		instance = this;
		
		try {
			projectPath = requireActivity().getIntent().getStringExtra("projectPath");
			String id = requireActivity().getIntent().getStringExtra("sc_id");
			if (id == null && savedInstanceState != null) id = savedInstanceState.getString("sc_id");
			if (id != null) sc_id = id;
			scName = requireActivity().getIntent().getStringExtra("scName");
		} catch (Exception e) {
			Log.e(TAG, "onCreateView intent extras error", e);
		}
		
		viewEditor = root.findViewById(R.id.viewEditor);
		viewProperty = requireActivity().findViewById(R.id.view_property);
		// Panel ki height tab badalti hai jab rows ya events tab dikhte hain. Closed state me
		// translationY ko hamesha asli height par rakho, warna neeche se ek patti dikhti hai.
		if (viewProperty != null) {
			viewProperty.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
				@Override
				public void onLayoutChange(View v, int left, int top, int right, int bottom,
										   int oldLeft, int oldTop, int oldRight, int oldBottom) {
					if (propertyShown) return;
					int height = v.getHeight();
					if (height > 0 && Math.abs(v.getTranslationY() - height) > 0.5f) {
						v.setTranslationY(height);
					}
				}
			});
		}
		
		setupListeners();
		
		if (pendingBean != null) {
			ProjectFileBean b = pendingBean;
			pendingBean = null;
			projectFile = b;
			applyProjectFile(b);
		}
		
		return root;
	}
	
	@Override
	public void onActivityCreated(@Nullable Bundle savedInstanceState) {
		super.onActivityCreated(savedInstanceState);
		
		if (viewEditor == null) return;
		
		registerXmlSyncReceiver();
		
		if (pendingBean != null) {
			ProjectFileBean b = pendingBean;
			pendingBean = null;
			projectFile = b;
			applyProjectFile(b);
			return;
		}
		
		if (paletteBuilt) return;
		
		if (projectFile != null) {
			applyProjectFile(projectFile);
			return;
		}
		
		ProjectFileBean fromActivity = pullBeanFromDesignActivity();
		if (fromActivity != null) {
			projectFile = fromActivity;
			applyProjectFile(fromActivity);
			return;
		}
		
		loadLayout();
	}
	
	private void registerXmlSyncReceiver() {
		if (xmlSyncRegistered || getContext() == null) return;
		try {
			String action = "com.nexusteam.blacklogics.ACTION_XML_SYNC";
			IntentFilter filter = new IntentFilter(action);
			LocalBroadcastManager.getInstance(requireContext())
			.registerReceiver(xmlSyncReceiver, filter);
			xmlSyncRegistered = true;
		} catch (Throwable t) {
			Log.e(TAG, "registerXmlSyncReceiver failed", t);
		}
	}
	
	private void unregisterXmlSyncReceiver() {
		if (!xmlSyncRegistered || getContext() == null) return;
		try {
			LocalBroadcastManager.getInstance(requireContext()).unregisterReceiver(xmlSyncReceiver);
			xmlSyncRegistered = false;
		} catch (Throwable t) {
			Log.e(TAG, "unregisterXmlSyncReceiver failed", t);
		}
	}
	
	@Override
	public void onResume() {
		super.onResume();
		
		if (viewEditor == null) return;
		
		registerXmlSyncReceiver();
		try { viewEditor.refreshThemeColors(); } catch (Throwable ignore) {}
		try { runPendingReload(); } catch (Throwable t) { Log.e(TAG, "pending reload", t); }
		// My Project Settings saves on a background thread; the write can land a moment after we
		// resume. One extra refresh keeps the canvas colours in step with the settings screen.
		try {
			viewEditor.postDelayed(new Runnable() {
				@Override public void run() {
					try { viewEditor.refreshThemeColors(); } catch (Throwable ignored) {}
				}
			}, 450);
		} catch (Throwable ignore) {}
		
		if (pendingBean != null) {
			ProjectFileBean b = pendingBean;
			pendingBean = null;
			projectFile = b;
			applyProjectFile(b);
			return;
		}
		
		if (!paletteBuilt) {
			if (projectFile == null) {
				ProjectFileBean bean = pullBeanFromDesignActivity();
				if (bean != null) projectFile = bean;
				else projectFile = resolveProjectFile();
			}
			if (projectFile != null) {
				applyProjectFile(projectFile);
			} else {
				loadLayout();
			}
		}
		
		if (!paletteBuilt) {
			viewEditor.postDelayed(new Runnable() {
				@Override
				public void run() {
					if (!paletteBuilt && projectFile != null) {
						applyProjectFile(projectFile);
					}
				}
			}, 500);
		}
	}
	
	@Override
	public void onSaveInstanceState(@NonNull Bundle outState) {
		super.onSaveInstanceState(outState);
		outState.putString("sc_id", sc_id);
		outState.putString("layoutName", layoutName);
		outState.putString("activityName", activityName);
	}
	
	@Override
	public void onDestroyView() {
		unregisterXmlSyncReceiver();
		loadingRefs = 0;
		if (loadingDialog != null) {
			try {
				if (loadingDialog.isShowing()) loadingDialog.dismiss();
			} catch (Throwable t) {
				Log.e(TAG, "loadingDialog dismiss failed", t);
			}
			loadingDialog = null;
		}
		super.onDestroyView();
		paletteBuilt = false;
		loadGeneration++;
		// never keep a parsed layout alive after the view is gone
		pendingReloadBeans = null;
		pendingReloadXml = null;
		pendingReloadOld = null;
	}
	
	// ================= BEAN RESOLUTION =================
	
	private ProjectFileBean pullBeanFromDesignActivity() {
		try {
			if (getActivity() instanceof DesignActivity) {
				ProjectFileBean cur = ((DesignActivity) getActivity()).getCurrentFileBean();
				if (cur != null) return cur;
			}
		} catch (Throwable t) {
			Log.e(TAG, "pullBean failed", t);
		}
		return null;
	}
	
	private ProjectFileBean resolveProjectFile() {
		if (projectFile != null && sameFile(projectFile)) return projectFile;
		
		ProjectFileBean fromAct = pullBeanFromDesignActivity();
		if (fromAct != null) return fromAct;
		
		try {
			String xml = layoutName == null ? "" : layoutName.trim();
			if (xml.endsWith(".xml")) xml = xml.substring(0, xml.length() - 4);
			if (xml.isEmpty()) xml = "main";
			
			Object lyRaw = ma.b(sc_id);
			if (lyRaw == null) return null;
			com.nexusteam.internal.ly ly = (com.nexusteam.internal.ly) lyRaw;
			
			ProjectFileBean bean = null;
			try { bean = ly.a(xml + ".xml"); } catch (Throwable ignore) {}
			if (bean == null && activityName != null && !activityName.isEmpty()) {
				String java = activityName.trim();
				if (!java.endsWith(".java")) java = java + ".java";
				try { bean = ly.b(java); } catch (Throwable ignore) {}
			}
			return bean;
		} catch (Throwable t) {
			Log.e(TAG, "resolveProjectFile failed", t);
			return null;
		}
	}
	
	private boolean sameFile(ProjectFileBean bean) {
		try {
			String want = layoutName == null ? "" : layoutName;
			if (want.endsWith(".xml")) want = want.substring(0, want.length() - 4);
			String have = bean.getXmlName() == null ? "" : bean.getXmlName();
			if (have.endsWith(".xml")) have = have.substring(0, have.length() - 4);
			return want.isEmpty() || want.equals(have);
		} catch (Throwable t) { return true; }
	}
	
	private ProjectFileBean preferStored(ProjectFileBean bean) {
		if (bean == null) return null;
		try {
			Object raw = ma.b(sc_id);
			if (raw == null) return bean;
			com.nexusteam.internal.ly ly = (com.nexusteam.internal.ly) raw;
			ProjectFileBean s = null;
			try { s = ly.a(bean.getXmlName()); } catch (Throwable ignore) {}
			if (s == null && bean.fileType == 0) {
				try { s = ly.b(bean.getJavaName()); } catch (Throwable ignore) {}
			}
			return s != null ? s : bean;
		} catch (Throwable t) { return bean; }
	}
	
	// ================= APPLY (ASYNC) =================
	
	public void setProjectFile(ProjectFileBean bean) {
		bean = preferStored(bean);
		if (bean == null) return;
		
		if (this.projectFile != null && this.paletteBuilt && sameFile(bean)) {
			if (bean != this.projectFile || !stateSignature(bean).equals(lastAppliedSignature)) {
				refreshProjectFile(bean);
				return;
			}
			return;
		}
		
		this.projectFile = bean;
		if (viewEditor == null) {
			pendingBean = bean;
			return;
		}
		applyProjectFile(bean);
	}
	
	/** Light UI sync + heavy palette/reload jq me. */
	private void applyProjectFile(final ProjectFileBean beanIn) {
		final ProjectFileBean bean = preferStored(beanIn);
		if (bean == null || viewEditor == null) return;
		
		this.projectFile = bean;
		lastAppliedSignature = stateSignature(bean);
		paletteBuilt = false;
		// bind the resource resolver as soon as the layout opens, so @color/@string/@dimen/
		// @drawable from files/resource/values are available before the property panel binds
		try { com.nexusteam.internal.ResourceResolver.setScId(sc_id); } catch (Throwable ignored) {}
		// A resource scan that finished AFTER the widgets were built (drawable index / colours were
		// not ready yet) makes the canvas redraw once - otherwise vectors stayed blank until reopen.
		try {
			com.nexusteam.internal.ResourceResolver.setOnResourcesReady(new Runnable() {
				@Override public void run() {
					try {
						if (!isAdded() || viewEditor == null || projectFile == null) return;
						// NOT reloadWidgets(): that hides the property panel and rebuilds the canvas
						java.util.ArrayList<ViewBean> beans = ma.a(sc_id).a(projectFile.getXmlName());
						viewEditor.refreshResourceLooks(beans);
					} catch (Throwable ignored) {}
				}
			});
		} catch (Throwable ignored) {}
		
		final int myGen = ++loadGeneration;
		
		try { viewEditor.a(sc_id, bean); } catch (Throwable t) { Log.e(TAG, "viewEditor.a", t); }
		try { viewEditor.g(); } catch (Throwable t) { Log.e(TAG, "viewEditor.g", t); }
		if (viewProperty != null) {
			try { viewProperty.a(sc_id, bean); } catch (Throwable t) { Log.e(TAG, "viewProperty.a", t); }
		}
		
		showLoading();
		new jq(requireContext()) {
			@Override
			public void a() {
				publishProgress(new String[]{"Loading project..."});
				// background — ma.a ensure
				try { ma.a(sc_id); } catch (Throwable ignore) {}
			}
			
			@Override
			public void b() {
				if (myGen != loadGeneration) {
					hideLoading();
					return;
				}
				if (viewEditor == null) {
					hideLoading();
					return;
				}
				buildPalette();
				diagnosePalette("apply");
				reloadWidgets();
				onHistoryChanged();
				hideLoading();
			}
			
			@Override
			public void a(String error) {
				hideLoading();
				Log.e(TAG, "applyProjectFile failed: " + error);
			}
		}.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
	}
	
	/** Config / preset changed — re-apply toolbar/statusbar/fab + reload. */
	public void refreshProjectFile(ProjectFileBean bean) {
		if (bean == null || viewEditor == null) return;
		boolean rebuildPalette = projectFile == null || projectFile.fileType != bean.fileType || !paletteBuilt;
		this.projectFile = bean;
		lastAppliedSignature = stateSignature(bean);
		
		try { viewEditor.refreshProjectFile(bean); } catch (Throwable t) { Log.e(TAG, "viewEditor.refreshProjectFile", t); }
		if (viewProperty != null) {
			try { viewProperty.a(sc_id, bean); } catch (Throwable t) { Log.e(TAG, "viewProperty.a", t); }
		}
		if (rebuildPalette) {
			paletteBuilt = false;
			try { buildPalette(); } catch (Throwable t) { Log.e(TAG, "buildPalette", t); }
		}
		
		try {
			String now = viewsSignature(ma.a(sc_id).a(bean.getXmlName()));
			if (!now.equals(lastViewsSignature)) {
				lv.a(sc_id).b(bean.getXmlName());
			}
		} catch (Throwable ignore) {}
		
		reloadWidgets();
		onHistoryChanged();
	}
	
	// ================= LOADING DIALOG =================
	
	/**
	 * Dialog banate hain usi class se jo app ka loading dikhata hai - com.nexusteam.internal.jz
	 * (BaseAppCompatActivity ka `L`, BaseActivity ka `c`; LogicEditor me yahi dikhta hai).
	 * Reflection isliye ki jz ka access/constructor badalne par build na toote - fail hone par
	 * LoadingDialog fallback chalega.
	 */
	private Dialog createLoadingDialog() {
		try {
			Class<?> cls = Class.forName("com.nexusteam.internal.jz");
			try {
				return (Dialog) cls.getConstructor(Activity.class).newInstance(requireActivity());
			} catch (NoSuchMethodException ignored) {
				return (Dialog) cls.getConstructor(Context.class).newInstance(requireContext());
			}
		} catch (Throwable t) {
			Log.e(TAG, "jz loading dialog unavailable, LoadingDialog fallback", t);
		}
	/*	try {
			return new LoadingDialog(requireActivity());
		} catch (Throwable t) {
			Log.e(TAG, "LoadingDialog unavailable", t);
		}*/
		return null;
	}
	
	private void setupLoadingDialog() {
		if (loadingDialog != null) return;
		try {
			loadingDialog = createLoadingDialog();
			if (loadingDialog != null) loadingDialog.setCancelable(false);
		} catch (Throwable t) {
			Log.e(TAG, "setupLoadingDialog failed", t);
			loadingDialog = null;
		}
	}
	
	/**
	 * Loading wahi dikhate hain jo app khud dikhata hai (LogicEditor / base activity wala jz dialog):
	 * BaseAppCompatActivity.m() se show, o() se dismiss; purane BaseActivity me a() / b().
	 * Isi liye yahan apna koi alag dialog nahi banate.
	 */
	private boolean baseShowLoading() {
		Activity act = getActivity();
		if (act instanceof BaseAppCompatActivity) {
			((BaseAppCompatActivity) act).m();
			return true;
		}
		if (act instanceof BaseActivity) {
			((BaseActivity) act).a();
			return true;
		}
		return false;
	}
	
	private void baseHideLoading() {
		Activity act = getActivity();
		if (act instanceof BaseAppCompatActivity) {
			((BaseAppCompatActivity) act).o();
		} else if (act instanceof BaseActivity) {
			((BaseActivity) act).b();
		}
	}
	
	/** UI thread par hi chalao - warna post kar do. */
	private void onUi(Runnable r) {
		if (Looper.myLooper() == Looper.getMainLooper()) r.run();
		else uiHandler.post(r);
	}
	
	/**
	 * Har heavy load se pehle. Ref count isliye ki ek load ke andar dusra load chalta hai
	 * (loadLayout -> applyProjectFile -> reloadWidgets): dialog tabhi band hoga jab sab khatam.
	 */
	public void showLoading() {
		loadingRefs++;
		onUi(new Runnable() {
			@Override
			public void run() {
				if (loadingRefs <= 0) return;
				if (!isAdded() || getActivity() == null) return;
				if (baseShowLoading()) return;
				if (loadingDialog == null) setupLoadingDialog();
				if (loadingDialog == null) return;
				try {
					if (!loadingDialog.isShowing()) loadingDialog.show();
				} catch (Throwable t) {
					Log.e(TAG, "showLoading failed", t);
				}
			}
		});
	}
	
	/** Ek load khatam - last wala hi dialog band karta hai. */
	public void hideLoading() {
		if (loadingRefs > 0) loadingRefs--;
		if (loadingRefs > 0) return;
		onUi(new Runnable() {
			@Override
			public void run() {
				if (loadingRefs > 0) return;
				baseHideLoading();
				try {
					if (loadingDialog != null && loadingDialog.isShowing()) loadingDialog.dismiss();
				} catch (Throwable t) {
					Log.e(TAG, "hideLoading failed", t);
				}
			}
		});
	}
	
	public void loadLayout() {
		android.util.Log.d("BL_VIEW", "loadLayout() start");
		if (viewEditor == null) return;
		final int myGen = ++loadGeneration;
		
		showLoading();
		new jq(requireContext()) {
			ProjectFileBean bean;
			
			@Override
			public void a() {
				publishProgress(new String[]{"Loading layout..."});   
				bean = resolveProjectFile();
				if (bean == null) {
					String xml = layoutName == null || layoutName.trim().isEmpty()
					? "main" : layoutName.trim();
					if (xml.endsWith(".xml")) xml = xml.substring(0, xml.length() - 4);
					try {
						bean = com.nexusteam.internal.helper.ProjectFileBeanFactory
						.createActivity(xml, 0, false, false, true, false);
					} catch (Throwable t) { Log.e(TAG, "fallback", t); }
				}
			}
			
			@Override
			public void b() {
				if (myGen != loadGeneration) {
					hideLoading();
					return;
				}
				if (bean == null || viewEditor == null) {
					hideLoading();
					return;
				}
				projectFile = bean;
				applyProjectFile(bean);
				refreshUI();
				hideLoading();
			}
			
			@Override
			public void a(String error) {
				hideLoading();
				Log.e(TAG, "loadLayout failed: " + error);
			}
		}.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
	}
	
	/** Background: lw read + hydrate. UI: viewEditor attach + LayoutParams. */
	private void reloadWidgets() {
		if (projectFile == null || viewEditor == null) return;
		showProperties(false);
		
		final String xml = projectFile.getXmlName();
		final boolean hasFab = projectFile.hasActivityOption(8);
		final int myGen = ++loadGeneration;
		
		showLoading();
		new jq(requireContext()) {
			ArrayList<ViewBean> list;
			ViewBean fabBean;
			
			@Override
			public void a() {
				list = ma.a(sc_id).a(xml);
				if (list != null) {
					for (ViewBean vb : list) {
						if (vb != null) ViewAttrs.hydrate(vb);
					}
				}
				if (hasFab) {
					fabBean = ma.a(sc_id).d(xml);
					if (fabBean != null) ViewAttrs.hydrate(fabBean);
				}
			}
			
			@Override
			public void b() {
				if (myGen != loadGeneration) {
					hideLoading();
					return;
				}
				if (viewEditor == null) {
					hideLoading();
					return;
				}
				
				lastViewsSignature = viewsSignature(list);
				viewEditor.d();
				viewEditor.g();
				viewEditor.a(lw.a(list));
				viewEditor.e();
				if (fabBean != null) viewEditor.d(fabBean);
				
				final ArrayList<ViewBean> toApply = list;
				viewEditor.post(new Runnable() {
					@Override
					public void run() {
						if (myGen != loadGeneration) return;
						if (toApply == null) return;
						for (ViewBean vb : toApply) {
							try { applyLayoutParamsToDesignView(vb); }
							catch (Throwable t) { Log.e(TAG, "applyLayoutParams " + vb.id, t); }
						}
					}
				});
				hideLoading();
			}
			
			@Override
			public void a(String error) {
				hideLoading();
				Log.e(TAG, "reloadWidgets failed: " + error);
			}
		}.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
	}
	
	/** Background: parse XML + persist. UI: reload canvas. */
	public void applyXmlFromCodeEditor(String xml, String layoutNameExtra) {
		if (xml == null || xml.trim().isEmpty() || viewEditor == null) return;
		
		String xmlName = null;
		if (projectFile != null) xmlName = projectFile.getXmlName();
		if ((xmlName == null || xmlName.length() == 0) && layoutNameExtra != null) {
			xmlName = layoutNameExtra;
		}
		if (xmlName == null || xmlName.length() == 0) {
			xmlName = layoutName != null ? layoutName : "main";
		}
		if (!xmlName.endsWith(".xml")) xmlName = xmlName + ".xml";
		
		final String finalXmlName = xmlName;
		final String finalXml = xml;
		final int myGen = ++loadGeneration;
		
		showLoading();
		new jq(requireContext()) {
			ArrayList<ViewBean> beans;
			ArrayList<ViewBean> oldClone;
			
			@Override
			public void a() {
				// 1) pehle current layout snapshot (undo ke liye)
				oldClone = null;
				try {
					lw data = ma.a(sc_id);
					if (data != null) {
						ArrayList<ViewBean> old = data.a(finalXmlName);
						if (old != null && !old.isEmpty()) {
							oldClone = deepCloneBeans(old);
						}
					}
				} catch (Throwable t) {
					Log.e(TAG, "snapshot old beans", t);
				}
				
				// 2) naya XML parse + persist
				beans = XmlLayoutLoader.parse(finalXml);
				try { sanitizeBeans(beans); } catch (Throwable t) { Log.e(TAG, "sanitize", t); }
				String problem = layoutProblem(beans);
				if (problem != null) {
					// NEVER persist / load a list that cannot build a canvas: that is what took the
					// whole ViewBuilder down after pasting code from the code editor.
					Log.e(TAG, "xml rejected: " + problem);
					errorMessage = problem;
					beans = null;
					return;
				}
				lw data = ma.a(sc_id);
				if (data != null) {
					data.setViews(finalXmlName, beans);
					try { data.e(); } catch (Throwable t) { Log.e(TAG, "lw.e persist", t); }
				}
			}
			
			String errorMessage;
			
			@Override
			public void b() {
				if (myGen != loadGeneration) {
					hideLoading();
					return;
				}
				if (viewEditor == null) {
					hideLoading();
					return;
				}
				if (beans == null || beans.isEmpty()) {
					hideLoading();
					try {
						Toast.makeText(requireContext(),
								"XML load nahi hua: " + (errorMessage == null ? "khali layout" : errorMessage),
								Toast.LENGTH_LONG).show();
					} catch (Throwable ignored) {}
					return;
				}
				
				// Rebuilding the canvas is heavy (one View per widget). Doing it while the screen is
				// still coming back from the code editor is what made it hang / ANR: defer it to
				// onResume when we are not resumed yet.
				if (!isResumed() || !isAdded()) {
					hideLoading();
					pendingReloadBeans = beans;
					pendingReloadXml = finalXmlName;
					pendingReloadOld = oldClone;
					Log.d(TAG, "canvas reload deferred until onResume");
					return;
				}
				reloadCanvas(beans, finalXmlName, oldClone);
				hideLoading();
			}
			
			@Override
			public void a(String error) {
				hideLoading();
				Log.e(TAG, "applyXmlFromCodeEditor failed: " + error);
			}
		}.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
	}
	
	/**
	 * Makes a parsed layout safe to load: no empty ids, no duplicates, no orphan parents.
	 * A code-editor paste can contain any of these, and each one used to break the canvas load.
	 */
	private void sanitizeBeans(ArrayList<ViewBean> beans) {
		if (beans == null || beans.isEmpty()) return;
		java.util.HashSet<String> ids = new java.util.HashSet<String>();
		int seq = 1;
		for (int i = 0; i < beans.size(); i++) {
			ViewBean b = beans.get(i);
			if (b == null) continue;
			String id = b.id == null ? "" : b.id.trim();
			if (id.length() == 0 || "root".equals(id)) {
				id = "view" + (seq++);
				while (ids.contains(id)) id = "view" + (seq++);
				b.id = id;
			}
			if (ids.contains(id)) {
				String base = id;
				int n = 2;
				while (ids.contains(base + "_" + n)) n++;
				b.id = base + "_" + n;
			}
			ids.add(b.id);
		}
		boolean hasRoot = false;
		for (int i = 0; i < beans.size(); i++) {
			ViewBean b = beans.get(i);
			if (b == null) continue;
			if ("root".equals(b.parent)) hasRoot = true;
		}
		for (int i = 0; i < beans.size(); i++) {
			ViewBean b = beans.get(i);
			if (b == null) continue;
			if (b.parent == null || b.parent.trim().length() == 0) {
				b.parent = "root";
			} else if (!"root".equals(b.parent) && !ids.contains(b.parent)) {
				// parent ka bean hi nahi hai -> root me daal do (warna view gum ho jayega)
				Log.w(TAG, "orphan view " + b.id + " (parent " + b.parent + ") -> root");
				b.parent = "root";
			}
		}
		if (!hasRoot && !beans.isEmpty() && beans.get(0) != null) {
			beans.get(0).parent = "root";
		}
		// break parent cycles (A.parent=B, B.parent=A): a cyclic list builds a cyclic VIEW tree and
		// every recursive walk over it (canvas, XML generator, history) dies with StackOverflowError
		java.util.HashMap<String, String> parentOf = new java.util.HashMap<String, String>();
		for (int i = 0; i < beans.size(); i++) {
			ViewBean b = beans.get(i);
			if (b != null && b.id != null) parentOf.put(b.id, b.parent);
		}
		for (int i = 0; i < beans.size(); i++) {
			ViewBean b = beans.get(i);
			if (b == null || b.id == null) continue;
			java.util.HashSet<String> seen = new java.util.HashSet<String>();
			String cur = b.id;
			int hops = 0;
			while (cur != null && !"root".equals(cur) && hops++ < 80) {
				if (!seen.add(cur)) {
					Log.w(TAG, "parent cycle at " + b.id + " -> root");
					b.parent = "root";
					parentOf.put(b.id, "root");
					break;
				}
				cur = parentOf.get(cur);
			}
		}
	}

	/** One place that swaps the canvas to a parsed layout (history + reload, all guarded). */
	private void reloadCanvas(final ArrayList<ViewBean> beans, final String xml,
			ArrayList<ViewBean> oldClone) {
		if (viewEditor == null || beans == null || beans.isEmpty()) return;
		try {
			if (oldClone != null && !oldClone.isEmpty()) {
				lv.a(sc_id).b(xml, oldClone);              // actionRemove
			}
			lv.a(sc_id).a(xml, deepCloneBeans(beans));     // actionAdd
		} catch (Throwable t) {
			Log.e(TAG, "history record xml sync", t);
		}
		try { viewEditor.d(); } catch (Throwable t) { Log.e(TAG, "reload d", t); }
		try { viewEditor.g(); } catch (Throwable t) { Log.e(TAG, "reload g", t); }
		try { viewEditor.a(lw.a(beans)); } catch (Throwable t) { Log.e(TAG, "reload a", t); }
		try { viewEditor.e(); } catch (Throwable t) { Log.e(TAG, "reload e", t); }
		try {
			if (projectFile != null && projectFile.hasActivityOption(8)) {
				viewEditor.d(ma.a(sc_id).d(xml));
			}
		} catch (Throwable ignore) {}
		onHistoryChanged();
	}
	
	/** Runs a canvas rebuild that was deferred while the screen was not resumed. */
	private void runPendingReload() {
		final ArrayList<ViewBean> beans = pendingReloadBeans;
		final String xml = pendingReloadXml;
		final ArrayList<ViewBean> old = pendingReloadOld;
		pendingReloadBeans = null;
		pendingReloadXml = null;
		pendingReloadOld = null;
		if (beans == null || viewEditor == null) return;
		viewEditor.post(new Runnable() {
			@Override public void run() {
				reloadCanvas(beans, xml, old);
			}
		});
	}
	
	/** null when the parsed list can build a canvas, else a short reason for the user. */
	private String layoutProblem(ArrayList<ViewBean> beans) {
		if (beans == null || beans.isEmpty()) {
			return "XML se koi view nahi bana (tag galat ya file khali)";
		}
		ViewBean root = null;
		for (int i = 0; i < beans.size(); i++) {
			ViewBean b = beans.get(i);
			if (b != null && "root".equals(b.parent)) {
				root = b;
				break;
			}
		}
		if (root == null) return "root layout nahi mila";
		com.nexusteam.internal.ViewBeanXmlRegistry.Spec spec =
				com.nexusteam.internal.ViewBeanXmlRegistry.get(root.type);
		int c = spec == null ? -1 : spec.container;
		if (c != com.nexusteam.internal.ViewBeanXmlRegistry.C_LINEAR
				&& c != com.nexusteam.internal.ViewBeanXmlRegistry.C_FRAME
				&& c != com.nexusteam.internal.ViewBeanXmlRegistry.C_POSITIONAL) {
			return "root ek layout hona chahiye (Linear / Frame / Relative / Constraint)";
		}
		return null;
	}

	// ================= v8: widget actions (long-press menu, Wrap chip) =================
	
	/**
	 * Replaces the open layout by {@code source} and rebuilds the canvas from it, then selects
	 * {@code selectId} (no property panel). Used by every whole-layout edit and by its undo / redo, so
	 * the screen after "undo" is exactly the screen before the edit. Runs on the UI thread.
	 */
	private void loadLayoutIntoCanvas(ArrayList<ViewBean> source, final String selectId) {
		if (projectFile == null || viewEditor == null || source == null) return;
		final String xml = projectFile.getXmlName();
		lw data = ma.a(sc_id);
		if (data == null) return;
		final ArrayList<ViewBean> list = deepCloneBeans(source);
		for (ViewBean vb : list) {
			try { ViewAttrs.hydrate(vb); } catch (Throwable ignore) {}
		}
		data.setViews(xml, list);
		final int myGen = ++loadGeneration;
		lastViewsSignature = viewsSignature(list);
		showProperties(false);
		viewEditor.d();
		viewEditor.g();
		viewEditor.a(lw.a(list));
		viewEditor.e();
		try {
			if (projectFile.hasActivityOption(8)) viewEditor.d(data.d(xml));
		} catch (Throwable ignore) {}
		viewEditor.post(new Runnable() {
			@Override
			public void run() {
				if (myGen != loadGeneration || viewEditor == null) return;
				for (ViewBean vb : list) {
					try { applyLayoutParamsToDesignView(vb); }
					catch (Throwable t) { Log.e(TAG, "applyLayoutParams " + vb.id, t); }
				}
				if (selectId != null && selectId.length() > 0) {
					try {
						com.nexusteam.internal.hq target = viewEditor.f1388a.a(selectId);
						if (target != null) viewEditor.a(target, false);
					} catch (Throwable t) { Log.e(TAG, "reselect " + selectId, t); }
				}
			}
		});
	}
	
	private final WidgetActionController.Host widgetHost = new WidgetActionController.Host() {
		@Override
		public ArrayList<ViewBean> beans() {
			try { return ma.a(sc_id).a(projectFile.getXmlName()); } catch (Throwable t) { return null; }
		}
		
		@Override
		public void apply(LayoutOps.Result result, String selectIdBefore) {
			if (result == null || projectFile == null || viewEditor == null) return;
			String xml = projectFile.getXmlName();
			ArrayList<ViewBean> before = deepCloneBeans(ma.a(sc_id).a(xml));
			loadLayoutIntoCanvas(result.beans, result.selectId);
			// ONE history entry for the whole edit: undo / redo restore layout and selection together
			lv.a(sc_id).snapshot(xml, result.label, before, result.beans, selectIdBefore, result.selectId);
			onHistoryChanged();
		}
		
		@Override
		public void delete(ViewBean bean) {
			if (viewEditor != null) viewEditor.deleteWidget(bean);
		}
		
		@Override
		public void editId(ViewBean bean) {
			if (viewEditor == null || bean == null) return;
			com.nexusteam.internal.hq target = viewEditor.f1388a.a(bean.id);
			if (target != null) viewEditor.a(target, true);   // opens the property panel; the ID row is there
		}
		
		@Override
		public LayoutOps.IdNamer namer() {
			return new LayoutOps.IdNamer() {
				@Override public String prefix(int type) { return com.nexusteam.internal.fe.a(type); }
			};
		}
		
		@Override
		public LayoutOps.IdUsed used() {
			return new LayoutOps.IdUsed() {
				@Override public boolean isUsed(String id) {
					try { return ma.a(sc_id).n(projectFile.getXmlName(), id); } catch (Throwable t) { return false; }
				}
			};
		}
		
		@Override
		public LayoutOps.ChildRule rule() {
			return new LayoutOps.ChildRule() {
				@Override public boolean allowedChild(int parentType, int childType) {
					return com.nexusteam.internal.ViewContainers.allowedChild(parentType, childType);
				}
			};
		}
		
		@Override
		public LayoutOps.AttrWriter attrs() {
			return new LayoutOps.AttrWriter() {
				@Override public void set(ViewBean bean, String key, String value) { ViewAttrs.set(bean, key, value); }
			};
		}
	};
	
	/** deep clone list so history apni copy rakhe */
	private static ArrayList<ViewBean> deepCloneBeans(ArrayList<ViewBean> src) {
		ArrayList<ViewBean> out = new ArrayList<ViewBean>();
		if (src == null) return out;
		for (int i = 0; i < src.size(); i++) {
			ViewBean b = src.get(i);
			if (b != null) out.add(b.clone());
		}
		return out;
	}
	
	// ================= PALETTE =================
	
	private void buildPalette() {
		if (viewEditor == null) return;
		int fileType = projectFile != null ? projectFile.fileType : 0;
		try {
			viewEditor.c();
			viewEditor.setPaletteLayoutVisible(0);
			addLayoutItems(fileType);
			addWidgetItems(fileType);
			addExtraPaletteItems(fileType);
			paletteBuilt = true;
		} catch (Throwable t) {
			Log.e(TAG, "buildPalette failed", t);
		}
	}
	
	private void addLayoutItems(int fileType) {
		// containers first, in a fixed order (WidgetCatalog)
		java.util.List<com.nexusteam.internal.editor.view.palette.WidgetCatalog.Item> items =
				com.nexusteam.internal.editor.view.palette.WidgetCatalog.layouts();
		java.util.HashSet<String> added = new java.util.HashSet<String>();
		for (int i = 0; i < items.size(); i++) {
			com.nexusteam.internal.editor.view.palette.WidgetCatalog.Item item = items.get(i);
			if (item == null) continue;
			if (item.layout == PaletteWidget.a.eRadioGroup && fileType != 0) continue;
			// the catalogue lists a few tiles twice (MaterialCardView, NestedScrollView ...)
			if (!isNewTile(added, item.name)) continue;
			try {
				if (item.layout != null) {
					viewEditor.a(layoutCategory(item.layout), item.layout, "");
				} else if (item.widget != null) {
					// SwipeRefreshLayout is a widget entry sitting in the container list —
					// it used to be dropped silently because item.layout was null
					viewEditor.a(widgetCategory(item.widget), item.widget,
							"", item.name, item.text);
				}
			} catch (Throwable ignore) {
			}
		}
	}

	private void addWidgetItems(int fileType) {
		// widgets after the containers, alphabetical (WidgetCatalog)
		boolean basicOnly = (fileType == 1 || fileType == 2);
		java.util.List<com.nexusteam.internal.editor.view.palette.WidgetCatalog.Item> items =
				com.nexusteam.internal.editor.view.palette.WidgetCatalog.widgets();
		java.util.HashSet<String> added = new java.util.HashSet<String>();
		for (int i = 0; i < items.size(); i++) {
			com.nexusteam.internal.editor.view.palette.WidgetCatalog.Item item = items.get(i);
			if (item == null || item.widget == null) continue;
			if (basicOnly && !isBasicWidget(item.widget)) continue;
			// duplicate tiles (CircularProgressIndicator, LinearProgressIndicator,
			// ExtendedFloatingActionButton, BottomNavigationView, ShapeableImageView ...)
			if (!isNewTile(added, item.name)) continue;
			try {
				viewEditor.a(widgetCategory(item.widget), item.widget,
						"", item.name, item.text);
			} catch (Throwable ignore) {
			}
		}
	}

	/** Widgets that still make sense on a Fragment / include layout. */
	private boolean isBasicWidget(PaletteWidget.b widget) {
		switch (widget) {
			case eMaterialTextView:
			case eMaterialButton:
			case eMaterialButtonTonal:
			case eMaterialButtonOutlined:
			case eMaterialButtonText:
			case eMaterialButtonElevated:
			case eTextInputEditText:
			case eMaterialAutoCompleteTextView:
			case eImageView:
			case eMaterialCheckBox:
			case eMaterialRadioButton:
			case eMaterialSwitch:
			case eSlider:
			case eLinearProgressIndicator:
			case eCircularProgressIndicator:
			case eMaterialDivider:
			case eChip:
			case eSearchBar:
				return true;
			default:
				return false;
		}
	}	/** Names that appear twice on purpose (vertical + horizontal variant). */
	private static final java.util.HashSet<String> REPEATABLE_NAMES =
			new java.util.HashSet<String>();
	static {
		REPEATABLE_NAMES.add("LinearLayout");
	}

	/** false when a tile with this name is already on the palette. */
	private static boolean isNewTile(java.util.HashSet<String> added, String name) {
		if (name == null || name.length() == 0) return true;
		if (REPEATABLE_NAMES.contains(name)) return true;
		return added.add(name);
	}

	// ---- palette sections ---------------------------------------------------
	// Har tile apne section me jata hai, ek lambi list me nahi. Ye mapping
	// PaletteWidget.categoryOf() se exactly same hai.

	/** Section for a container tile. */
	private static PaletteWidget.Category layoutCategory(PaletteWidget.a aVar) {
        if (aVar == null) return PaletteWidget.Category.lContainer;
        switch (aVar) {
            case eScrollHorizontal:
            case eScrollVertical:
            case eNestedScroll:
            case eNestedScrollView:
                return PaletteWidget.Category.lScroll;

            case eMaterialCard:
            case eTextInputLayout:
            case eMaterialButtonToggleGroup:
            case eSegmentedButton:
            case eChipGroup:
            case eCardView:
            case eMaterialCardView:
                return PaletteWidget.Category.lMaterial;

            case eAppBarLayout:
            case eDrawerLayout:
            case eCoordinatorLayout:
            case eNavigationRailView:
                return PaletteWidget.Category.lAppBar;

            case eLinearHorizontal:
            case eLinearVertical:
            case eRelativeLayout:
            case eFrameLayout:
            case eConstraintLayout:
            case eRadioGroup:
                return PaletteWidget.Category.lContainer;
        }
		return PaletteWidget.Category.lContainer;
	}

	/** Section for a widget tile. */
	private static PaletteWidget.Category widgetCategory(PaletteWidget.b bVar) {
        if (bVar == null) return PaletteWidget.Category.wOther;
        switch (bVar) {
            case eButton:
            case eTextView:
            case eEditText:
            case eImageView:
            case eCheckBox:
            case eSwitch:
            case eMaterialButton:
            case eMaterialButtonTonal:
            case eMaterialButtonOutlined:
            case eMaterialButtonText:
            case eMaterialButtonElevated:
            case eRadioButton:
            case eMaterialDivider:
            case eMaterialTextView:
            case eSeekBar:
            case eProgressBar:
            case eImageButton:
            case eMaterialCheckBox:
            case eMaterialRadioButton:
            case eMaterialSwitch:
                return PaletteWidget.Category.wBasic;

            case eTextInputLayout:
            case eChip:
            case eTextInputEditText:
            case eSlider:
            case ePatternLock:
            case eOTPView:
            case eRangeSlider:
            case eMaterialAutoCompleteTextView:
            case eSearchBar:
            case eSpinner:
            case eInputChip:
            case eFilterChip:
            case eSuggestionChip:
            case eRatingBar:
            case eSearchView:
            case eAutoCompleteTextView:
            case eCalendarView:
            case eDatePicker:
            case eTimePicker:
                return PaletteWidget.Category.wInput;

            case eWebView:
            case eLottie:
            case eLinearProgressIndicator:
            case eCircularProgressIndicator:
            case eAdView:
            case eMapView:
            case eVideoView:
            case eCircularProgress:
            case eLinearProgress:
            case eCircleImageView:
            case eShapeableImage:
            case eCodeView:
            case eYoutubePlayer:
            case eBadgeView:
            case eSignInButton:
            case eShapeableImageView:
                return PaletteWidget.Category.wDisplay;

            case eSwipeRefresh:
            case eMaterialToolbar:
            case eCollapsingToolbar:
            case eExtendedFab:
            case eFloatingActionButton:
            case eExtendedFloatingActionButton:
            case eBottomAppBar:
                return PaletteWidget.Category.wMaterial;

            case eRecyclerView:
            case eTabLayout:
            case eBottomNavigationView:
            case eViewPager2:
            case eListView:
            case eBottomNav:
            case eGridView:
            case eNavigationView:
            case eTabItem:
                return PaletteWidget.Category.wLists;


        }
		return PaletteWidget.Category.wOther;
	}

	private void addExtraPaletteItems(int fileType) {
		// the catalogue already lists every Material 3 widget — nothing extra here
	}

	private PaletteWidget findPalette(View v) {
		if (v instanceof PaletteWidget) return (PaletteWidget) v;
		if (v instanceof ViewGroup) {
			ViewGroup g = (ViewGroup) v;
			for (int i = 0; i < g.getChildCount(); i++) {
				PaletteWidget p = findPalette(g.getChildAt(i));
				if (p != null) return p;
			}
		}
		return null;
	}
	
	private void diagnosePalette(final String where) {
		if (viewEditor == null) return;
		viewEditor.postDelayed(new Runnable() {
			@Override
			public void run() {
				try {
					PaletteWidget p = findPalette(viewEditor);
					if (p == null) {
						Log.e(TAG, where + ": PaletteWidget NOT FOUND");
					} else {
						ViewGroup layouts = p.findViewById(R.id.layout);
						ViewGroup widgets = p.findViewById(R.id.widget);
						Log.e(TAG, where + " DIAGNOSE: layouts="
						+ (layouts == null ? -1 : layouts.getChildCount())
						+ ", widgets=" + (widgets == null ? -1 : widgets.getChildCount()));
					}
				} catch (Throwable t) {
					Log.e(TAG, where + ": diagnose failed", t);
				}
			}
		}, 1000);
	}
	
	// ================= LISTENERS (original ke hisaab se) =================
	
	private void setupListeners() {
		if (viewEditor == null || viewProperty == null) return;
		
		viewProperty.setOnPropertyListener(new gg() {
			@Override public void a(String str, ViewBean viewBean) { openPropertyActivity(viewBean); }
			@Override public void a() { viewEditor.setFavoriteData(en.f().g()); }
		});
		
		viewProperty.setOnPropertyValueChangedListener(new gj() {
			@Override
			public void a(ViewBean viewBean) {
				try { ViewAttrs.persist(viewBean); } catch (Throwable ignored) {}
				try {
					if (projectFile != null && sc_id != null && viewBean != null) {
						lw data = ma.a(sc_id);
						if (data != null) {
							ViewBean stored = "_fab".equals(viewBean.id)
							? data.d(projectFile.getXmlName())
							: data.e(projectFile.getXmlName(), viewBean.id);
							if (stored != null && stored != viewBean) {
								// copy the WHOLE bean: progress / max / indeterminate / progressStyle / rating /
								// checked / text live in typed fields, not in attrs — copying only attrs+inject
								// dropped every value the panel had just set.
								try {
									stored.copy(viewBean);
								} catch (Throwable ignored) {
									if (viewBean.attrs != null) {
										if (stored.attrs == null)
										stored.attrs = new java.util.LinkedHashMap<String, String>();
										stored.attrs.clear();
										stored.attrs.putAll(viewBean.attrs);
									}
									stored.inject = viewBean.inject;
									stored.convert = viewBean.convert;
								}
								try { ViewAttrs.persist(stored); } catch (Throwable ignored) {}
							}
						}
					}
				} catch (Throwable ignored) {}
				refreshWidget(viewBean.id);
				viewProperty.b();
				onHistoryChanged();
			}
		});
		
		viewProperty.setOnEventClickListener(new fl() {
			@Override public void a(EventBean eventBean) {
				openLogicEditor(eventBean.targetId, eventBean.eventName, eventBean.eventName);
			}
		});
		
		viewProperty.setOnPropertyTargetChangeListener(new gh() {
			@Override public void a(String str) { viewEditor.a(str); }
		});
		
		viewEditor.setOnWidgetSelectedListener(new hp() {
			@Override
			public void a(boolean show, String id) {
				if (!id.isEmpty()) {
					viewEditor.setFavoriteData(en.f().g());
					bindPropertyData();
					viewProperty.b();
					viewProperty.a(id);
					viewProperty.b();
				}
				showProperties(show);
			}
			@Override public void a(String id) { bindPropertyData(); viewProperty.a(id); }
			@Override public void a() { bindPropertyData(); viewProperty.b(); }
		});
		
		viewEditor.setOnDraggingListener(new hm() {
			@Override public void a() { dragging = true; showProperties(false); setPagerSwipeEnabled(false); }
			@Override public void b() { dragging = false; setPagerSwipeEnabled(true); }
			@Override public boolean c() {
				try { return ma.d(sc_id).e().isEnabled(); } catch (Throwable t) { return false; }
			}
			@Override public boolean d() {
				try { return ma.d(sc_id).f().isEnabled(); } catch (Throwable t) { return false; }
			}
		});
		
		viewEditor.setOnHistoryChangeListener(new hn() {
			@Override public void a() { onHistoryChanged(); }
		});
		
		// v8: long-press menu (duplicate / copy / cut / paste / delete / wrap / z-order / edit id) + Wrap chip
		viewEditor.setWidgetActions(new WidgetActionController(requireContext(), viewEditor, widgetHost));
		
		viewEditor.setFavoriteData(en.f().g());
	}
	
	private void setPagerSwipeEnabled(boolean enabled) {
		try {
			View pager = requireActivity().findViewById(R.id.customViewPager);
			if (pager instanceof ViewPager) {
				pager.getParent().requestDisallowInterceptTouchEvent(!enabled);
				((ViewPager) pager).requestDisallowInterceptTouchEvent(!enabled);
			}
		} catch (Throwable ignore) {}
	}
	
	/** Async hydrate + UI bind. */
	private void bindPropertyData() {
		if (viewProperty == null || projectFile == null) return;
		
		final String xml = projectFile.getXmlName();
		final boolean hasFab = projectFile.hasActivityOption(8);
		final int myGen = ++loadGeneration;
		
		new jq(requireContext()) {
			ArrayList<ViewBean> views;
			ViewBean fabBean;
			
			@Override
			public void a() {
				lw data = ma.a(sc_id);
				if (data == null) return;
				views = data.a(xml);
				if (views != null) {
					for (ViewBean vb : views) {
						if (vb != null) ViewAttrs.hydrate(vb);
					}
				}
				if (hasFab) {
					fabBean = data.d(xml);
					if (fabBean != null) ViewAttrs.hydrate(fabBean);
				}
			}
			
			@Override
			public void b() {
				if (myGen != loadGeneration) return;
				if (viewProperty == null) return;
				viewProperty.a(lw.a(views), fabBean);
			}
			
			@Override
			public void a(String error) {
				Log.e(TAG, "bindPropertyData failed: " + error);
			}
		}.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
	}
	
	private void onHistoryChanged() {
		try {
			if (getActivity() != null) getActivity().invalidateOptionsMenu();
			if (getActivity() instanceof DesignActivity) {
				((DesignActivity) getActivity())._updateUndoRedoIcons();
			}
		} catch (Throwable ignore) {}
	}
	
	private void refreshWidget(String id) {
		if (projectFile == null) return;
		ViewBean bean = "_fab".equals(id)
		? ma.a(sc_id).d(projectFile.getXmlName())
		: ma.a(sc_id).e(projectFile.getXmlName(), id);
		if (bean != null) {
			try { ViewAttrs.persist(bean); } catch (Throwable ignored) {}
			viewEditor.c(bean);
			try { applyLayoutParamsToDesignView(bean); }
			catch (Throwable t) { Log.e(TAG, "applyLayoutParams " + id, t); }
		}
		viewProperty.b();
	}
	
	private void applyLayoutParamsToDesignView(ViewBean bean) {
		if (bean == null || viewEditor == null) return;
		View designView = viewEditor.findViewWithTag(bean.id);
		if (designView == null) return;
		try {
			android.view.ViewParent vp = designView.getParent();
			if (vp instanceof android.view.ViewGroup) {
				android.view.ViewGroup parent = (android.view.ViewGroup) vp;
				int kind = com.nexusteam.internal.editor.view.PositionalLayout.kindFor(parent, bean.parentType);
				if (kind != com.nexusteam.internal.editor.view.PositionalLayout.K_NONE) {
					android.content.Context ctx = designView.getContext();
					int w = bean.layout.width;
					int h = bean.layout.height;
					if (w > 0) w = (int) com.nexusteam.internal.kp.a(ctx, (float) w);
					if (h > 0) h = (int) com.nexusteam.internal.kp.a(ctx, (float) h);
					designView.setId(com.nexusteam.internal.editor.view.PositionalLayout.idFor(bean.id));
					designView.setLayoutParams(com.nexusteam.internal.editor.view.PositionalLayout.buildParams(ctx, kind, bean, w, h));
					parent.requestLayout();
					return;
				}
			}
			ViewLayoutHelper.apply(designView, bean);
		} catch (Throwable t) {
			Log.e(TAG, "ViewLayoutHelper.apply failed", t);
		}
	}
	
	private Class<?> findEditorClass(String simpleName) {
		String[] pkgs = {
			"com.nexusteam.internal.editor.",
			"com.nexusteam.internal.",
			"com.nexusteam.blacklogics.",
		};
		for (String pkg : pkgs) {
			try { return Class.forName(pkg + simpleName); } catch (ClassNotFoundException ignore) {}
		}
		return null;
	}
	
	private void openLogicEditor(String id, String event, String eventText) {
		try {
			Class<?> target = findEditorClass("LogicEditorActivity");
			if (target == null) return;
			Intent intent = new Intent(getContext(), target);
			intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
			intent.putExtra("sc_id", sc_id);
			intent.putExtra("id", id);
			intent.putExtra("event", event);
			intent.putExtra("project_file", projectFile);
			intent.putExtra("event_text", eventText);
			
			String act = null;
			try {
				if (projectFile != null) {
					act = projectFile.getJavaName();
					if (act != null && act.endsWith(".java")) act = act.substring(0, act.length() - 5);
					if ((act == null || act.length() == 0) && projectFile.fileName != null) {
						String fn = projectFile.fileName;
						if (fn.length() > 0) {
							act = Character.toUpperCase(fn.charAt(0)) + fn.substring(1);
							if (!act.endsWith("Activity") && !act.endsWith("Fragment")) act += "Activity";
						}
					}
				}
			} catch (Throwable ignore) {}
			if (act == null || act.length() == 0) act = "MainActivity";
			intent.putExtra("activityName", act);
			startActivity(intent);
		} catch (Throwable t) { Log.e(TAG, "openLogicEditor", t); }
	}
	
	private void openPropertyActivity(ViewBean viewBean) {
		try {
			Class<?> target = findEditorClass("PropertyActivity");
			if (target == null) return;
			Intent intent = new Intent(getContext(), target);
			intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
			intent.putExtra("sc_id", sc_id);
			intent.putExtra("bean", viewBean);
			intent.putExtra("project_file", projectFile);
			startActivityForResult(intent, 213);
		} catch (Throwable t) { Log.e(TAG, "openPropertyActivity", t); }
	}
	
	@Override
	public void onActivityResult(int requestCode, int resultCode, Intent data) {
		super.onActivityResult(requestCode, resultCode, data);
		handleEditPropertiesResult(requestCode, resultCode, data);
	}
	
	public void handleEditPropertiesResult(int requestCode, int resultCode, Intent data) {
		if (requestCode != 213 || projectFile == null) return;
		if (resultCode == android.app.Activity.RESULT_OK && data != null) {
			ViewBean bean = data.getParcelableExtra("bean");
			if (bean != null) viewEditor.c(bean);
		}
		if (data != null && data.getBooleanExtra("is_edit_image", false)) {
			Iterator<ViewBean> it = ma.a(sc_id).a(projectFile.getXmlName()).iterator();
			while (it.hasNext()) viewEditor.c(it.next());
			if (projectFile.hasActivityOption(8)) {
				viewEditor.c(ma.a(sc_id).d(projectFile.getXmlName()));
			}
		}
		onHistoryChanged();
	}
	
	// ================= PROPERTIES PANEL (original) =================
	
	/**
	 * Property panel ab layout ke flow me hai (design.xml: canvas ke neeche, RUN bar ke upar) —
	 * canvas ke upar overlay nahi hota. Panel dikhne par ViewPager (canvas) khud chhota ho jata
	 * hai, isliye chrome inset ki zarurat bhi nahi.
	 */
	private void cancelPanelAnims() {
		if (showAnim != null && showAnim.isRunning()) showAnim.cancel();
		if (hideAnim != null && hideAnim.isRunning()) hideAnim.cancel();
		if (panelAnim != null && panelAnim.isRunning()) {
			panelAnimCancelled = true;
			panelAnim.cancel();
		}
	}
	
	/**
	 * Property panel RUN bar ko dhak leta hai — bar ko GONE nahi karte, panel bas neeche se
	 * slide hokar uske upar aa jata hai (design.xml: main_container me alignParentBottom +
	 * translationY). Khula: translationY = 0. Band: translationY = panel ki height (screen ke neeche).
	 */
	private void showProperties(boolean show) {
		propertyShown = show;
		if (viewProperty == null) return;
		cancelPanelAnims();
		int panelPx = panelHeightPx();
		viewProperty.setVisibility(View.VISIBLE);
		slidePanelTo(show ? 0f : panelPx);
		if (!show) {
			// agar panel abhi laid out nahi hua to animation ka target purani height par tha
			viewProperty.post(new Runnable() {
				@Override
				public void run() {
					if (propertyShown || viewProperty == null) return;
					int height = viewProperty.getHeight();
					if (height > 0 && Math.abs(viewProperty.getTranslationY() - height) > 0.5f) {
						viewProperty.setTranslationY(height);
					}
				}
			});
		}
	}
	
	/** Tab switch: View tab par panel purani state me wapas, Event/Component par neeche slide hokar chhupa. */
	public void setPropertyPanelVisible(boolean visible) {
		if (viewProperty == null) return;
		if (!visible) {
			showProperties(false);
			return;
		}
		cancelPanelAnims();
		viewProperty.setVisibility(View.VISIBLE);
		viewProperty.setTranslationY(propertyShown ? 0f : panelHeightPx());
	}
	
	private void slidePanelTo(final float target) {
		if (Math.abs(viewProperty.getTranslationY() - target) < 0.5f) {
			viewProperty.setTranslationY(target);
			return;
		}
		panelAnimCancelled = false;
		panelAnim = ValueAnimator.ofFloat(viewProperty.getTranslationY(), target);
		panelAnim.setDuration(220L);
		panelAnim.setInterpolator(new DecelerateInterpolator());
		panelAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
			@Override
			public void onAnimationUpdate(ValueAnimator anim) {
				viewProperty.setTranslationY((Float) anim.getAnimatedValue());
			}
		});
		panelAnim.addListener(new AnimatorListenerAdapter() {
			@Override
			public void onAnimationEnd(Animator anim) {
				if (panelAnimCancelled) return;
				viewProperty.setTranslationY(target);
			}
		});
		panelAnim.start();
	}
	
	/** Panel ki asli height (px); view abhi laid out na ho to XML wali 156dp. */
	private int panelHeightPx() {
		if (viewProperty != null) {
			if (viewProperty.getHeight() > 0) return viewProperty.getHeight();
			if (viewProperty.getMeasuredHeight() > 0) return viewProperty.getMeasuredHeight();
		}
		return dpToPx(PANEL_HEIGHT_DP);
	}
	
	private int dpToPx(int dp) {
		return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp,
		requireContext().getResources().getDisplayMetrics()));
	}
	
	/**
	 * v7: canvas ke upar koi bar nahi hai.
	 *
	 * <p>Device / blueprint / grid wale options ab <b>DesignActivity ke ⋮ menu</b> se khulte hain
	 * ("Canvas &amp; device"), isliye design area ko poori height milti hai — koi 40dp band nahi.</p>
	 */
	public void openCanvasSettings() {
		try {
			if (viewEditor == null) return;
			com.nexusteam.internal.editor.view.chrome.CanvasChrome chrome = viewEditor.getCanvasChrome();
			if (chrome != null) chrome.showSettings();
		} catch (Throwable t) {
			Log.e(TAG, "openCanvasSettings failed", t);
		}
	}

	/** Forwards a hardware key press to the canvas shortcuts (mouse + keyboard on emulators). */
	public boolean handleCanvasKey(android.view.KeyEvent event) {
		if (viewEditor == null) return false;
		return viewEditor.handleCanvasKey(event);
	}

	public ProjectFileBean getProjectFile() { return projectFile; }
	
	public void reloadViews() {
		if (projectFile == null || viewEditor == null) return;
		reloadWidgets();
	}
	
	public void refreshFavorites() {
		if (viewEditor != null) viewEditor.setFavoriteData(en.f().g());
	}
	
	public boolean isHiddenProperties() { return !propertyShown; }
	public void hideProperties() { showProperties(false); }
	public void unselectSelectedWidget() { showProperties(false); }
	
	// ================= SAVE / XML / UNDO / REDO (original) =================
	
	public void saveLayout() {
		try {
			if (projectFile == null) {
				Log.e(TAG, "saveLayout: projectFile is NULL");
				return;
			}
			String xml = projectFile.getXmlName();
			lw data = ma.a(sc_id);
			if (data != null) {
				data.d();
				java.io.File viewFile = new java.io.File(com.nexusteam.internal.fe.d(sc_id), "view");
				Log.e(TAG, "saveLayout SUCCESS for xml=" + xml + " | " + viewFile.getAbsolutePath()
				+ " exists=" + viewFile.exists() + " size=" + viewFile.length()
				+ " views=" + data.a(xml).size());
			}
		} catch (Throwable t) {
			Log.e(TAG, "saveLayout FAILED", t);
		}
	}
	
	public String getXMLCode() {
		if (projectFile == null || sc_id == null) return "";
		try {
			lw data = ma.a(sc_id);
			if (data == null) return "";
			String xmlName = projectFile.getXmlName();
			ArrayList<ViewBean> views = data.a(xmlName);
			if (views == null) views = new ArrayList<>();
			for (int i = 0; i < views.size(); i++) {
				ViewBean vb = views.get(i);
				if (vb != null) {
					try { ViewAttrs.hydrate(vb); } catch (Throwable ignored) {}
					try { ViewAttrs.persist(vb); } catch (Throwable ignored) {}
				}
			}
			ViewBean fab = null;
			try {
				if (projectFile.hasActivityOption(8)) fab = data.d(xmlName);
			} catch (Throwable ignore) {}
			if (fab != null) {
				try { ViewAttrs.hydrate(fab); } catch (Throwable ignored) {}
				try { ViewAttrs.persist(fab); } catch (Throwable ignored) {}
			}
			boolean androidX = isAndroidXEnabled();
			
			com.nexusteam.internal.es config = new com.nexusteam.internal.es();
			config.k = androidX;
			
			com.nexusteam.internal.hj gen = new com.nexusteam.internal.hj(config, projectFile);
			gen.setAndroidX(androidX);
			gen.loadInjection(sc_id);
			gen.a(views, fab);
			String out = gen.a();
			return out != null ? out : "";
		} catch (Throwable t) {
			Log.e(TAG, "getXMLCode failed", t);
			return "";
		}
	}
	
	private boolean isAndroidXEnabled() {
		try {
			if (sc_id != null && !sc_id.trim().isEmpty()) {
				return com.nexusteam.blacklogics.manager.ProjectCompatResolver
				.isAndroidXEnabled(sc_id);
			}
		} catch (Throwable t) {
			Log.e(TAG, "isAndroidXEnabled failed, defaulting to false", t);
		}
		return false;
	}
	
	public void setViewName(String xmlName) {}
	public void clearAllIds() {}
	
	public void forceRegistryRecovery() {
		if (projectFile == null) {
			ProjectFileBean b = pullBeanFromDesignActivity();
			if (b != null) { applyProjectFile(b); return; }
		}
		ProjectFileBean fresh = lookupStoredBean();
		if (fresh != null && (fresh != projectFile || !stateSignature(fresh).equals(lastAppliedSignature))) {
			refreshProjectFile(fresh);
			return;
		}
		// DesignActivity.onResume calls this EVERY time the screen comes back (an ad, the image picker,
		// a dialog ...). It used to rebuild the whole canvas each time: the property panel slid away, the
		// selection was lost and the frame re-fitted ("editor ka size apne aap badalta hai"). Only
		// rebuild when the layout really differs from what is on the canvas.
		if (lastViewsSignature != null && projectFile != null) {
			try {
				ArrayList<ViewBean> now = ma.a(sc_id).a(projectFile.getXmlName());
				if (now != null && viewsSignature(now).equals(lastViewsSignature)) return;
			} catch (Throwable ignore) {}
		}
		reloadWidgets();
	}
	
	private static String stateSignature(ProjectFileBean b) {
		if (b == null) return "";
		return b.fileType + "|" + b.fileName + "|" + b.options + "|" + b.orientation + "|"
		+ b.keyboardSetting + "|" + b.theme + "|" + b.presetName;
	}
	
	private static String viewsSignature(ArrayList<ViewBean> list) {
		if (list == null) return "";
		StringBuilder sb = new StringBuilder();
		for (ViewBean v : list) {
			if (v == null) continue;
			sb.append(v.id).append(':').append(v.type).append(':').append(v.parent).append(':').append(v.index).append(';');
		}
		return sb.toString();
	}
	
	public ProjectFileBean getProjectFileBean() { return projectFile; }
	
	private ProjectFileBean lookupStoredBean() {
		try {
			if (projectFile == null) return null;
			Object lyRaw = ma.b(sc_id);
			if (lyRaw == null) return null;
			com.nexusteam.internal.ly ly = (com.nexusteam.internal.ly) lyRaw;
			ProjectFileBean bean = null;
			try { bean = ly.a(projectFile.getXmlName()); } catch (Throwable ignore) {}
			if (bean == null && projectFile.fileType == 0) {
				try { bean = ly.b(projectFile.getJavaName()); } catch (Throwable ignore) {}
			}
			return bean;
		} catch (Throwable t) {
			return null;
		}
	}
	
	public void refreshFromStore() {
		if (viewEditor == null || projectFile == null) return;
		ProjectFileBean fresh = lookupStoredBean();
		if (fresh == null) fresh = projectFile;
		refreshProjectFile(fresh);
	}
	
	public void invalidateUiConfigCache() {}
	public void syncActivityUiPreview() { u(); }
	
	public boolean canUndo() { return projectFile != null && lv.a(sc_id).c(projectFile.getXmlName()); }
	public boolean canRedo() { return projectFile != null && lv.a(sc_id).e(projectFile.getXmlName()); }
	
	private ViewBean findBean(String xml, String... ids) {
		lw data = ma.a(sc_id);
		if (data == null) return null;
		for (String id : ids) {
			if (id == null || id.isEmpty()) continue;
			ViewBean b = "_fab".equals(id) ? data.d(xml) : data.e(xml, id);
			if (b != null) return b;
		}
		return null;
	}
	
	private void logMissingBean(String where, String xml, ViewBean prev, ViewBean cur) {
		StringBuilder ids = new StringBuilder();
		try {
			for (ViewBean b : ma.a(sc_id).a(xml)) ids.append(b.id).append(',');
		} catch (Throwable ignore) {}
		Log.e(TAG, where + ": widget not found in lw. xml=" + xml
		+ " prev.id=" + (prev != null ? prev.id : null)
		+ " cur.id=" + (cur != null ? cur.id : null)
		+ " existing=[" + ids + "]");
	}
	
	public void redo() {
		if (dragging || projectFile == null) return;
		String xml = projectFile.getXmlName();
		try {
			HistoryViewBean h = lv.a(sc_id).f(xml);
			if (h == null) {
				Log.w(TAG, "redo: no history entry for " + xml);
				onHistoryChanged();
				return;
			}
			Log.d(TAG, "redo case=" + h.getActionType());
			switch (h.getActionType()) {
				case 0:
				for (ViewBean b : h.getAddedData()) ma.a(sc_id).b(xml, b);
				viewEditor.a(viewEditor.a(h.getAddedData(), false), false);
				break;
				case 1: {
					ViewBean prev = h.getPrevUpdateData();
					ViewBean cur = h.getCurrentUpdateData();
					if (!prev.id.equals(cur.id)) cur.preId = prev.id;
					ViewBean target = findBean(xml, prev.id, cur.id, prev.preId, cur.preId);
					if (target == null) {
						logMissingBean("redo(update)", xml, prev, cur);
						reloadWidgets();
						break;
					}
					target.copy(cur);
					viewEditor.a(viewEditor.c(cur), false);
					break;
				}
				case 2:
				for (ViewBean b : h.getRemovedData()) ma.a(sc_id).a(projectFile, b);
				viewEditor.b(h.getRemovedData(), false);
				viewEditor.f();
				break;
				case 4:
				loadLayoutIntoCanvas(h.getSnapshotAfter(), h.getSnapshotSelectAfter());
				break;
				case 3: {
					ViewBean moved = h.getMovedData();
					ViewBean bean = findBean(xml, moved.id);
					if (bean == null) {
						logMissingBean("redo(move)", xml, moved, moved);
						reloadWidgets();
						break;
					}
					bean.copy(moved);
					viewEditor.a(viewEditor.b(bean, false), false);
					break;
				}
			}
		} catch (Throwable t) {
			Log.e(TAG, "redo failed", t);
			try { reloadWidgets(); } catch (Throwable ignore) {}
		}
		// the panel must show the re-applied values too, not the ones from before the undo
		try { if (viewProperty != null) viewProperty.b(); } catch (Throwable ignored) {}
		onHistoryChanged();
	}
	
	public void undo() {
		if (dragging || projectFile == null) return;
		String xml = projectFile.getXmlName();
		try {
			HistoryViewBean h = lv.a(sc_id).d(xml);
			if (h == null) {
				Log.w(TAG, "undo: no history entry for " + xml);
				onHistoryChanged();
				return;
			}
			Log.d(TAG, "undo case=" + h.getActionType());
			switch (h.getActionType()) {
				case 0:
				for (ViewBean b : h.getAddedData()) ma.a(sc_id).a(projectFile, b);
				viewEditor.b(h.getAddedData(), false);
				viewEditor.f();
				break;
				case 1: {
					ViewBean prev = h.getPrevUpdateData();
					ViewBean cur = h.getCurrentUpdateData();
					if (!prev.id.equals(cur.id)) prev.preId = cur.id;
					ViewBean target = findBean(xml, cur.id, prev.id, cur.preId, prev.preId);
					if (target == null) {
						logMissingBean("undo(update)", xml, prev, cur);
						reloadWidgets();
						break;
					}
					target.copy(prev);
					viewEditor.a(viewEditor.c(prev), false);
					break;
				}
				case 2:
				for (ViewBean b : h.getRemovedData()) ma.a(sc_id).b(xml, b);
				viewEditor.a(viewEditor.a(h.getRemovedData(), false), false);
				break;
				case 4:
				loadLayoutIntoCanvas(h.getSnapshotBefore(), h.getSnapshotSelectBefore());
				break;
				case 3: {
					ViewBean moved = h.getMovedData();
					ViewBean bean = findBean(xml, moved.id);
					if (bean == null) {
						logMissingBean("undo(move)", xml, moved, moved);
						reloadWidgets();
						break;
					}
					bean.preIndex = moved.index;
					bean.index = moved.preIndex;
					bean.parent = moved.preParent;
					bean.preParent = moved.parent;
					viewEditor.a(viewEditor.b(bean, false), false);
					break;
				}
			}
		} catch (Throwable t) {
			Log.e(TAG, "undo failed", t);
			try { reloadWidgets(); } catch (Throwable ignore) {}
		}
		// the panel must show the re-applied values too, not the ones from before the undo
		try { if (viewProperty != null) viewProperty.b(); } catch (Throwable ignored) {}
		onHistoryChanged();
	}
	
	// ================= FAB / UI =================
	
	public void _set_up() {}
	
	public void u() {
		if (viewEditor == null) return;
		refreshFromStore();
	}
	
	public void enableFAB(boolean enable) {
		fab = null;
		if (viewEditor == null || projectFile == null) return;
		try {
			ProjectFileBean b = lookupStoredBean();
			if (b == null) b = projectFile;
			if (b.hasActivityOption(8) != enable) {
				b.options = enable ? (b.options | 8) : (b.options & ~8);
				refreshProjectFile(b);
			}
		} catch (Throwable t) { Log.e(TAG, "enableFAB", t); }
	}
	
	public void refreshUI() {
		if (viewProperty != null && projectFile != null) {
			try { bindPropertyData(); } catch (Throwable ignore) {}
		}
	}
	
	/** Code editor / Direct XML: sirf user layout, no AndroidX chrome / injection */
	public String getXMLCodeForEditor() {
		if (projectFile == null || sc_id == null) return "";
		try {
			lw data = ma.a(sc_id);
			if (data == null) return "";
			String xmlName = projectFile.getXmlName();
			ArrayList<ViewBean> views = data.a(xmlName);
			if (views == null) views = new ArrayList<ViewBean>();
			for (int i = 0; i < views.size(); i++) {
				ViewBean vb = views.get(i);
				if (vb != null) {
					try { ViewAttrs.hydrate(vb); } catch (Throwable ignored) {}
				}
			}
			ViewBean fab = null;
			// Code editor me FAB chrome mat bhejo (user root only)
			// agar FAB bhi dikhana ho to yahan d(xmlName) laga sakte ho
			
			com.nexusteam.internal.es config = new com.nexusteam.internal.es();
			config.k = false; // AndroidX flag off for plain export
			
			com.nexusteam.internal.hj gen = new com.nexusteam.internal.hj(config, projectFile);
			gen.setAndroidX(false);           // no Coordinator / AppBar / Drawer chrome
			gen.setEmitInternalAttrs(false);  // no app:customView etc.
			// loadInjection(sc_id) MAT call karo — injection attrs nahi chahiye
			gen.a(views, fab);
			String out = gen.a();
			return out != null ? out : "";
		} catch (Throwable t) {
			Log.e(TAG, "getXMLCodeForEditor failed", t);
			return "";
		}
	}
	
	public void showMessage(String a) {}
	
	public int getDp(float dp) {
		Context context = getContext();
		if (context == null) return (int) dp;
		return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp,
		context.getResources().getDisplayMetrics());
	}
}
