package com.nexusteam.internal.editor.manage.library;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.color.DynamicColors;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

//import com.google.android.gms.analytics.HitBuilders;
//import com.google.firebase.auth.FirebaseAuthProvider;

import com.nexusteam.blacklogics.development.Complex;

import org.apache.http.HttpStatus;

import java.util.ArrayList;

import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ProjectLibraryBean;
import com.nexusteam.internal.editor.manage.library.admob.AdmobActivity;
import com.nexusteam.internal.editor.manage.library.admob.ManageAdmobActivity;
import com.nexusteam.internal.editor.manage.library.compat.ManageCompatActivity;
import com.nexusteam.internal.editor.manage.library.firebase.FirebaseActivity;
import com.nexusteam.internal.editor.manage.library.firebase.ManageFirebaseActivity;
import com.nexusteam.internal.editor.manage.library.googlemap.ManageGoogleMapActivity;
import com.nexusteam.internal.fv;
import com.nexusteam.internal.fw;
import com.nexusteam.internal.jj;
import com.nexusteam.internal.jq;
import com.nexusteam.internal.kd;
import com.nexusteam.internal.ke;
import com.nexusteam.internal.ki;
import com.nexusteam.internal.kq;
import com.nexusteam.internal.ky;
import com.nexusteam.internal.ma;
import com.nexusteam.internal.lib.base.BaseSessionAppCompatActivity;

/**
* Library manager screen: Firebase / Compat / AdMob / Google Map per project.
*
* Readable rewrite of the decompiled class. Java 7, AndroidX.
*
* Obfuscated helpers used here (names unchanged, package com.nexusteam.internal):
*   ma  - per-project store: ma.d(scId) = project library store (lz)
*   kq  - string resources        ke  - toast helper (a = normal, b = error)
*   ki  - UI helpers (a() = debounce)
*   kd  - custom dialog           ky  - misc helpers (b()/d())
*   fv  - common library item view
*   fw  - firebase library item view
*   jq  - base async task helper
*   jj  - "unknown error" wrapper task exception
*/
public class ManageLibraryActivity extends BaseSessionAppCompatActivity
implements View.OnClickListener {
	
	private static final int REQUEST_FIREBASE = 230;
	private static final int REQUEST_COMPAT = 231;
	private static final int REQUEST_ADMOB = 234;
	private static final int REQUEST_GOOGLE_MAP = 241;
	private static final int REQUEST_SUBSCRIBE = HttpStatus.SC_HTTP_VERSION_NOT_SUPPORTED; // 505
	private static final int REQUEST_ADMOB_SUBSCRIBE = 505;
	
	private String scId;
	
	private Toolbar toolbar;
	private LinearLayout contents;
	
	private ProjectLibraryBean firebaseLibrary;
	private ProjectLibraryBean compatLibrary;
	private ProjectLibraryBean admobLibrary;
	private ProjectLibraryBean googleMapLibrary;
	
	private String originalFirebaseUseYn = ProjectLibraryBean.LIB_USE_N;
	private String originalCompatUseYn = ProjectLibraryBean.LIB_USE_N;
	private String originalAdmobUseYn = ProjectLibraryBean.LIB_USE_N;
	private String originalGoogleMapUseYn = ProjectLibraryBean.LIB_USE_N;
	
	// ------------------------------------------------------------------
	// Base session hooks (no-op here)
	// ------------------------------------------------------------------
	
	@Override
	public void a() {
	}
	
	@Override
	public void a(int i) {
	}
	
	@Override
	public void b() {
	}
	
	@Override
	public void b(int i) {
	}
	
	// ------------------------------------------------------------------
	// Lifecycle
	// ------------------------------------------------------------------
	
	@Override
	public void onCreate(Bundle savedInstanceState) {
		com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
		super.onCreate(savedInstanceState);
		if (!super.n()) {
			finish();
		}
		
		if (savedInstanceState == null) {
			scId = getIntent().getStringExtra("sc_id");
		} else {
			scId = savedInstanceState.getString("sc_id");
		}
		
		setContentView(R.layout.manage_library_m3);
		
		toolbar = (Toolbar) findViewById(R.id.toolbar);
		setSupportActionBar(toolbar);
		getSupportActionBar().setTitle(
		kq.a().a(getApplicationContext(), R.string.design_actionbar_title_library));
		getSupportActionBar().setHomeButtonEnabled(true);
		getSupportActionBar().setDisplayHomeAsUpEnabled(true);
		
		toolbar.setNavigationOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View view) {
				if (ki.a()) {
					return;
				}
				ManageLibraryActivity.this.onBackPressed();
			}
		});
		
		contents = (LinearLayout) findViewById(R.id.contents);
	}
	
	@Override
	protected void onPostCreate(@Nullable Bundle savedInstanceState) {
		super.onPostCreate(savedInstanceState);
		
		if (savedInstanceState == null) {
			// Firebase library (type 0)
			firebaseLibrary = ma.d(scId).c();
			if (firebaseLibrary == null) {
				firebaseLibrary = new ProjectLibraryBean(0);
			}
			originalFirebaseUseYn = firebaseLibrary.useYn;
			
			// Compat library (type 1)
			compatLibrary = ma.d(scId).d();
			if (compatLibrary == null) {
				compatLibrary = new ProjectLibraryBean(1);
			}
			originalCompatUseYn = compatLibrary.useYn;
			
			// AdMob library (type 2)
			admobLibrary = ma.d(scId).e();
			if (admobLibrary == null) {
				admobLibrary = new ProjectLibraryBean(2);
			}
			originalAdmobUseYn = admobLibrary.useYn;
			
			// Google Map library (type 3)
			googleMapLibrary = ma.d(scId).f();
			if (googleMapLibrary == null) {
				googleMapLibrary = new ProjectLibraryBean(3);
			}
			originalGoogleMapUseYn = googleMapLibrary.useYn;
			
		} else {
			firebaseLibrary = savedInstanceState.getParcelable("firebase");
			originalFirebaseUseYn = savedInstanceState.getString("originalFirebaseUseYn");
			compatLibrary = savedInstanceState.getParcelable("compat");
			originalCompatUseYn = savedInstanceState.getString("originalCompatUseYn");
			admobLibrary = savedInstanceState.getParcelable("admob");
			originalAdmobUseYn = savedInstanceState.getString("originalAdmobUseYn");
			googleMapLibrary = savedInstanceState.getParcelable("google_map");
			originalGoogleMapUseYn = savedInstanceState.getString("originalGoogleMapUseYn");
		}
		
		addLibraryItem(compatLibrary);
		addFirebaseItem(firebaseLibrary);
		addLibraryItem(admobLibrary);
		addLibraryItem(googleMapLibrary);
	}
	
	@Override
	protected void onSaveInstanceState(Bundle outState) {
		outState.putString("sc_id", scId);
		outState.putParcelable("firebase", firebaseLibrary);
		outState.putParcelable("compat", compatLibrary);
		outState.putParcelable("admob", admobLibrary);
		outState.putParcelable("google_map", googleMapLibrary);
		outState.putString("originalFirebaseUseYn", originalFirebaseUseYn);
		outState.putString("originalCompatUseYn", originalCompatUseYn);
		outState.putString("originalAdmobUseYn", originalAdmobUseYn);
		outState.putString("originalGoogleMapUseYn", originalGoogleMapUseYn);
		super.onSaveInstanceState(outState);
	}
	
	@Override
	public void onResume() {
		super.onResume();
		if (!super.n()) {
			finish();
		}
		/* this.J.setScreenName(getClass().getSimpleName());
this.J.send(new HitBuilders.ScreenViewBuilder().build());*/		
	}
	
	// ------------------------------------------------------------------
	// Views
	// ------------------------------------------------------------------
	
	/** Adds a generic (non-firebase) library row. */
	private void addLibraryItem(ProjectLibraryBean library) {
		fv item = new fv(this);
		item.a(R.layout.manage_library_common_item_m3);
		item.setTag(Integer.valueOf(library.libType));
		item.setData(library);
		item.setOnClickListener(this);
		contents.addView(item);
	}
	
	/** Adds the firebase row (which has 3 extra "open console" buttons). */
	private void addFirebaseItem(ProjectLibraryBean library) {
		fw item = new fw(this);
		item.a(R.layout.manage_library_firebase_item_m3);
		item.setTag(Integer.valueOf(library.libType));
		item.setData(library);
		item.setOnClickListener(this);
		
		item.h.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View view) {
				openFirebaseDatabaseConsole();
			}
		});
		item.i.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View view) {
				openFirebaseAuthConsole();
			}
		});
		item.j.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View view) {
				openFirebaseStorageConsole();
			}
		});
		
		contents.addView(item);
	}
	
	// ------------------------------------------------------------------
	// Click handlers
	// ------------------------------------------------------------------
	
	@Override
	public void onClick(View view) {
		if (ki.a()) {
			return;
		}
		
		switch (((Integer) view.getTag()).intValue()) {
			case 0: // Firebase
			openFirebaseEditor(firebaseLibrary);
			break;
			
			case 1: // Compat
			openCompatEditor(compatLibrary, firebaseLibrary);
			break;
			
			case 2: // AdMob
			openAdmobEditor(admobLibrary);
			/*if (admobLibrary.isEnabled()) {
				openAdmobEditor(admobLibrary);
			} else {
				openSubscribe(REQUEST_ADMOB_SUBSCRIBE);
			}*/
			break;
			
			case 3: // Google Map
			openGoogleMapEditor(googleMapLibrary);
			break;
			
			default:
			break;
		}
	}
	
	@Override
	public void a(int requestCode, String extra) {
		if (requestCode != REQUEST_ADMOB) {
			return;
		}
		// After subscription success for AdMob, open the admob editor.
		openAdmobEditorOrSubscribe();
	}
	
	private void openAdmobEditorOrSubscribe() {
		if (this.O.h()) {
			openAdmobEditor(admobLibrary);
			return;
		}
		// TODO: SubscribeActivity does not exist in this module; launch your own subscribe screen here.
		// Intent intent = new Intent(getApplicationContext(), SubscribeActivity.class);
		// intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		// startActivityForResult(intent, REQUEST_SUBSCRIBE);
	}
	
	private void openSubscribe(int requestCode) {
		// TODO: SubscribeActivity does not exist in this module; launch your own subscribe screen here.
		// Intent intent = new Intent(getApplicationContext(), SubscribeActivity.class);
		// intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		// startActivityForResult(intent, requestCode);
	}
	
	// ------------------------------------------------------------------
	// Save (called from the async save task on back)
	// ------------------------------------------------------------------
	
	private void saveAll() throws Throwable {
		ma.d(scId).b(compatLibrary);
		ma.d(scId).a(firebaseLibrary);
		ma.d(scId).c(admobLibrary);
		ma.d(scId).d(googleMapLibrary);
		ma.d(scId).i();
		
		Complex complex = new Complex();
		complex.setId(scId);
		complex.enableAndroidX(ProjectLibraryBean.LIB_USE_Y.equals(compatLibrary.useYn));
		
		
		ma.b(scId).a(ma.d(scId));
		ma.a(scId).a(ma.b(scId));
		ma.a(scId).a(firebaseLibrary);
		ma.a(scId).b(admobLibrary, ma.b(scId));
		ma.a(scId).a(googleMapLibrary, ma.b(scId));
	}
	
	// ------------------------------------------------------------------
	// Activity result
	// ------------------------------------------------------------------
	
	@Override
	public void onActivityResult(int requestCode, int resultCode, Intent data) {
		super.onActivityResult(requestCode, resultCode, data);
		
		if (requestCode == REQUEST_ADMOB) {
			if (resultCode == RESULT_OK) {
				applyLibraryResult((ProjectLibraryBean) data.getParcelableExtra("admob"));
			}
			return;
		}
		
		if (requestCode == REQUEST_GOOGLE_MAP) {
			if (resultCode == RESULT_OK) {
				applyLibraryResult((ProjectLibraryBean) data.getParcelableExtra("google_map"));
			}
			return;
		}
		
		if (requestCode == REQUEST_ADMOB_SUBSCRIBE) {
			if (resultCode == RESULT_OK) {
				openAdmobEditor(admobLibrary);
			}
			return;
		}
		
		switch (requestCode) {
			case REQUEST_FIREBASE:
			if (resultCode == RESULT_OK) {
				ProjectLibraryBean result = data.getParcelableExtra("firebase");
				applyLibraryResult(result);
				
				// If Firebase was just enabled and Compat isn't yet, turn Compat on.
				if (result != null
				&& ProjectLibraryBean.LIB_USE_Y.equals(result.useYn)
				&& !ProjectLibraryBean.LIB_USE_Y.equals(compatLibrary.useYn)) {
					compatLibrary.useYn = ProjectLibraryBean.LIB_USE_Y;
					applyLibraryResult(compatLibrary);
					showFirebaseNeedsCompatWarning();
				}
			}
			break;
			
			case REQUEST_COMPAT:
			if (resultCode == RESULT_OK) {
				applyLibraryResult((ProjectLibraryBean) data.getParcelableExtra("compat"));
			}
			break;
			
			default:
			break;
		}
	}
	
	/** Replaces the matching library row by libType. */
	private void applyLibraryResult(ProjectLibraryBean library) {
		if (library == null) {
			return;
		}
		
		switch (library.libType) {
			case 0:
			firebaseLibrary = library;
			break;
			case 1:
			compatLibrary = library;
			break;
			case 2:
			admobLibrary = library;
			break;
			case 3:
			googleMapLibrary = library;
			break;
			default:
			break;
		}
		
		for (int i = 0; i < contents.getChildCount(); i++) {
			fv item = (fv) contents.getChildAt(i);
			if (library.libType == ((Integer) item.getTag()).intValue()) {
				item.setData(library);
				if (item instanceof fw) {
					((fw) item).setData(library);
				}
			}
		}
	}
	
	// ------------------------------------------------------------------
	// Navigation
	// ------------------------------------------------------------------
	
	private void openFirebaseEditor(ProjectLibraryBean library) {
		Intent intent;
		// data null ho sakta hai (purane project ki library file se aaya bean),
		// isliye isEmpty() se pehle null check.
		if (library.data != null && !library.data.isEmpty()) {
			intent = new Intent(getApplicationContext(), ManageFirebaseActivity.class);
		} else {
			intent = new Intent(getApplicationContext(), FirebaseActivity.class);
		}
		intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		intent.putExtra("firebase", library);
		// Wizard ko apna project pata hona chahiye, warna "Import from other
		// project" list me khud ka project bhi aa jata hai.
		intent.putExtra("sc_id", scId);
		startActivityForResult(intent, REQUEST_FIREBASE);
	}
	
	private void openCompatEditor(ProjectLibraryBean compat, ProjectLibraryBean firebase) {
		Intent intent = new Intent(getApplicationContext(), ManageCompatActivity.class);
		intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		intent.putExtra("compat", compat);
		intent.putExtra("firebase", firebase);
		startActivityForResult(intent, REQUEST_COMPAT);
	}
	
	private void openAdmobEditor(ProjectLibraryBean library) {
		Intent intent;
		if (!library.reserved1.isEmpty()) {
			intent = new Intent(getApplicationContext(), ManageAdmobActivity.class);
		} else {
			intent = new Intent(getApplicationContext(), AdmobActivity.class);
		}
		intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		intent.putExtra("admob", library);
		startActivityForResult(intent, REQUEST_ADMOB);
	}
	
	private void openGoogleMapEditor(ProjectLibraryBean library) {
		Intent intent = new Intent(getApplicationContext(), ManageGoogleMapActivity.class);
		intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		intent.putExtra("sc_id", scId);
		intent.putExtra("google_map", library);
		startActivityForResult(intent, REQUEST_GOOGLE_MAP);
	}
	
	// ------------------------------------------------------------------
	// Firebase console links
	// ------------------------------------------------------------------
	
	private void openFirebaseDatabaseConsole() {
		openUrlInChrome("https://console.firebase.google.com/project/"
		+ firebaseLibrary.data + "/database/" + firebaseLibrary.data + "/data");
	}
	
	private void openFirebaseAuthConsole() {
		openUrlInChrome("https://console.firebase.google.com/project/"
		+ firebaseLibrary.data + "/authentication/users");
	}
	
	private void openFirebaseStorageConsole() {
		openUrlInChrome("https://console.firebase.google.com/project/"
		+ firebaseLibrary.data + "/storage/" + firebaseLibrary.data + ".appspot.com/files");
	}
	
	private void openUrlInChrome(String url) {
		if (ky.d(getApplicationContext())) {
			try {
				Uri uri = Uri.parse("googlechrome://navigate?url=" + url);
				Intent intent = new Intent(Intent.ACTION_VIEW);
				intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
				intent.setData(uri);
				intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
				intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
				intent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
				startActivity(intent);
				return;
			} catch (Exception e) {
				e.printStackTrace();
				showChromeDialog();
				return;
			}
		}
		Toast.makeText(getApplicationContext(),
		kq.a().a(getApplicationContext(), R.string.common_message_check_network),
		Toast.LENGTH_SHORT).show();
	}
	
	// ------------------------------------------------------------------
	// Dialogs
	// ------------------------------------------------------------------
	
	private void showChromeDialog() {
		final kd dialog = new kd(this);
		dialog.a(R.drawable.chrome_96);
		dialog.a(kq.a().a(getApplicationContext(), R.string.title_compatible_chrome_browser));
		dialog.b(kq.a().a(getApplicationContext(), R.string.message_compatible_chrome_brower));
		dialog.a(kq.a().a(getApplicationContext(), R.string.common_word_ok), new View.OnClickListener() {
			@Override
			public void onClick(View view) {
				Intent intent = new Intent(Intent.ACTION_VIEW);
				intent.setData(Uri.parse("market://details?id=com.android.chrome"));
				ManageLibraryActivity.this.startActivity(intent);
				dialog.dismiss();
			}
		});
		dialog.b(kq.a().a(getApplicationContext(), R.string.common_word_cancel), new View.OnClickListener() {
			@Override
			public void onClick(View view) {
				dialog.dismiss();
			}
		});
		dialog.show();
	}
	
	private void showFirebaseNeedsCompatWarning() {
		final kd dialog = new kd(this);
		dialog.a(R.drawable.widget_firebase);
		dialog.a(kq.a().a(getApplicationContext(), R.string.common_word_warning));
		dialog.b(kq.a().a(getApplicationContext(), R.string.design_library_firebase_message_need_compat));
		dialog.a(kq.a().a(getApplicationContext(), R.string.common_word_ok), new View.OnClickListener() {
			@Override
			public void onClick(View view) {
				dialog.dismiss();
			}
		});
		dialog.show();
	}
	
	// ------------------------------------------------------------------
	// Back → save task
	// ------------------------------------------------------------------
	
	@Override
	public void onBackPressed() {
		m();
		new Handler().postDelayed(new Runnable() {
			@Override
			public void run() {
				new SaveTask(getBaseContext()).execute();
			}
		}, 500L);
	}
	
	/** Background save task, mirrors jq base helper. */
	class SaveTask extends jq {
		
		SaveTask(Context context) {
			super(context);
			ManageLibraryActivity.this.a(this);
		}
		
		@Override
		public void a() {
			try {
				publishProgress(new String[]{"Now processing.."});
				saveAll();
			} catch (Throwable e) {
				e.printStackTrace();
				throw new RuntimeException(kq.a().a(this.h, R.string.common_error_unknown), e);
			}
		}
		
		@Override
		public void b() {
			ManageLibraryActivity.this.o();
			Intent result = new Intent();
			result.putExtra("sc_id", scId);
			result.putExtra("firebase", firebaseLibrary);
			result.putExtra("compat", compatLibrary);
			result.putExtra("admob", admobLibrary);
			result.putExtra("google_map", googleMapLibrary);
			ManageLibraryActivity.this.setResult(RESULT_OK, result);
			ManageLibraryActivity.this.finish();
		}
		
		@Override
		public void a(String errorMessage) {
			ManageLibraryActivity.this.o();
		}
	}
}
