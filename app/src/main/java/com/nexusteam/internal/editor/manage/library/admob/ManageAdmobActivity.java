package com.nexusteam.internal.editor.manage.library.admob;
import com.nexusteam.internal.StringResourceManager;
import android.content.Context;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.EditText;
import android.widget.Toast;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.text.InputType;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.AdTestDeviceBean;
import com.nexusteam.internal.beans.ProjectLibraryBean;
import com.nexusteam.internal.kd;
import com.nexusteam.internal.ke;
import com.nexusteam.internal.ki;
import com.nexusteam.internal.kq;
import com.nexusteam.internal.kv;
import com.nexusteam.internal.ky;
import com.nexusteam.internal.lib.base.BaseSessionAppCompatActivity;

import java.util.ArrayList;

/**
* AdMob manager — shows the configured ad units + test devices.
*
* Opening this screen after AdmobActivity (wizard) finishes returns
* the configured ProjectLibraryBean. Also:
*   - Enable toggle (with confirmation on disable)
*   - "Open AdMob Console" button
*   - Help menu → Chrome docs
*   - Settings menu → re-run AdmobActivity wizard
*
* Readable rewrite. Java 7, AndroidX.
*/
public class ManageAdmobActivity extends BaseSessionAppCompatActivity
implements View.OnClickListener {
	
	// Request codes
	private static final int REQ_SUBSCRIBE_ENABLE = 8001;
	private static final int REQ_SUBSCRIBE_CONSOLE = 8002;
	private static final int REQ_EDIT_ADMOB = 236;
	
	private LinearLayout layoutContent;
	private LinearLayout enableRow;
	private Switch enableSwitch;
	private TextView bannerNameView;
	private TextView bannerIdView;
	private TextView interstitialNameView;
	private TextView interstitialIdView;
	private TextView appIdValueView;
	private RecyclerView testDeviceList;
	private Toolbar toolbar;
	private Button openConsoleButton;
	
	private ProjectLibraryBean admobLibrary;
	private TestDeviceAdapter testDeviceAdapter;
	
	private kv preferences;
	/** Guards against the base class reporting the same check twice. */
	private boolean subscriptionCheckHandled = false;
	private ArrayList<AdTestDeviceBean> testDevices = new ArrayList<>();
	
	// ------------------------------------------------------------------
	// Base session hooks (no-ops)
	// ------------------------------------------------------------------
	
	@Override
	public void a() {
	}
	
	@Override
	public void a(int i) {
		// Some base-class builds report the finished subscription check through this
		// overload instead of a(int, String). Without this the enable toggle dead-ends.
		if (i == REQ_SUBSCRIBE_ENABLE || i == REQ_SUBSCRIBE_CONSOLE) {
			handleSubscriptionCheckResult(i);
		}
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
		com.google.android.material.color.com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
		super.onCreate(savedInstanceState);
		setContentView(R.layout.manage_library_manage_admob_m3);
		
		// Toolbar
		toolbar = (Toolbar) findViewById(R.id.toolbar);
		setSupportActionBar(toolbar);
		getSupportActionBar().setTitle(
		kq.a().a(getApplicationContext(),
		R.string.design_library_admob_title_admob_manager));
		getSupportActionBar().setHomeButtonEnabled(true);
		getSupportActionBar().setDisplayHomeAsUpEnabled(true);
		toolbar.setNavigationOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View view) {
				if (ki.a()) return;
				ManageAdmobActivity.this.onBackPressed();
			}
		});
		
		preferences = new kv(getApplicationContext(), "P1");
		
		// Existing admob library bean from intent
		admobLibrary = (ProjectLibraryBean) getIntent().getParcelableExtra("admob");
		
		// Static labels
		((TextView) findViewById(R.id.tv_enable))
		.setText(kq.a().a(getApplicationContext(),
		R.string.design_library_settings_title_enabled));
		
		((TextView) findViewById(R.id.tv_title_banner))
		.setText(kq.a().a(getApplicationContext(),
		R.string.design_library_admob_title_banner));
		
		((TextView) findViewById(R.id.tv_title_banner_name))
		.setText(kq.a().a(getApplicationContext(),
		R.string.design_library_admob_title_ad_name) + " : ");
		
		((TextView) findViewById(R.id.tv_title_banner_id))
		.setText(kq.a().a(getApplicationContext(),
		R.string.design_library_admob_title_ad_unit_id) + " : ");
		
		((TextView) findViewById(R.id.tv_title_inter))
		.setText(kq.a().a(getApplicationContext(),
		R.string.design_library_admob_title_interstitial));
		
		((TextView) findViewById(R.id.tv_title_inter_name))
		.setText(kq.a().a(getApplicationContext(),
		R.string.design_library_admob_title_ad_name) + " : ");
		
		((TextView) findViewById(R.id.tv_title_inter_id))
		.setText(kq.a().a(getApplicationContext(),
		R.string.design_library_admob_title_ad_unit_id) + " : ");
		
		((TextView) findViewById(R.id.tv_title_test_device))
		.setText(kq.a().a(getApplicationContext(),
		R.string.design_library_admob_dialog_set_test_device_title));
		
		// Preview text views
		bannerIdView = (TextView) findViewById(R.id.tv_banner_id);
		bannerNameView = (TextView) findViewById(R.id.tv_banner_name);
		interstitialIdView = (TextView) findViewById(R.id.tv_inter_id);
		interstitialNameView = (TextView) findViewById(R.id.tv_inter_name);
		
		// Test device list
		testDeviceList = (RecyclerView) findViewById(R.id.list_test_device);
		testDeviceList.setLayoutManager(
		new LinearLayoutManager(getApplicationContext(),
		LinearLayoutManager.VERTICAL, false));
		testDeviceAdapter = new TestDeviceAdapter();
		testDeviceList.setAdapter(testDeviceAdapter);
		
		// Enable switch
		enableSwitch = (Switch) findViewById(R.id.lib_switch);
		enableRow = (LinearLayout) findViewById(R.id.layout_switch);
		enableRow.setOnClickListener(this);
		
		// Open console button
		openConsoleButton = (Button) findViewById(R.id.btn_console);
		openConsoleButton.setText(
		kq.a().a(getApplicationContext(),
		R.string.design_library_admob_button_goto_console));
		openConsoleButton.setOnClickListener(this);
		
		setupAppIdRow();
		refreshUi();
	}
	
	@Override
	protected void onPostCreate(@Nullable Bundle savedInstanceState) {
		super.onPostCreate(savedInstanceState);
	}
	
	@Override
	public void onResume() {
		super.onResume();
	}
	
	// ------------------------------------------------------------------
	// Menu
	// ------------------------------------------------------------------
	
	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		getMenuInflater().inflate(R.menu.manage_admob_menu_m3, menu);
		return true;
	}
	
	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		switch (item.getItemId()) {
			case R.id.menu_admob_help:
			openAdmobDocs();
			break;
			case R.id.menu_admob_settings:
			openAdmobWizard();
			break;
		}
		return super.onOptionsItemSelected(item);
	}
	
	// ------------------------------------------------------------------
	// Click handling
	// ------------------------------------------------------------------
	
	@Override
	public void onClick(View view) {
		if (ki.a()) return;
		
		int id = view.getId();
		
		if (id == R.id.btn_console) {
			openAdmobConsole();
			return;
		}
		if (id != R.id.layout_switch) return;
		
		// Enable row click — no subscription check
		if (!enableSwitch.isChecked()) {
			// OFF → ON
			enableSwitch.setChecked(true);
			admobLibrary.useYn = ProjectLibraryBean.LIB_USE_Y;
		} else {
			// ON → OFF (confirmation ke saath)
			enableSwitch.setChecked(false);
			if (ProjectLibraryBean.LIB_USE_Y.equals(admobLibrary.useYn)) {
				showDisableConfirmation();
			}
		}
	}
	
	// ------------------------------------------------------------------
	// Activity result
	// ------------------------------------------------------------------
	
	@Override
	public void onActivityResult(int requestCode, int resultCode, Intent data) {
		if (requestCode == REQ_EDIT_ADMOB && resultCode == RESULT_OK) {
			applyAdmobResult((ProjectLibraryBean) data.getParcelableExtra("admob"));
		}
		super.onActivityResult(requestCode, resultCode, data);
	}
	
	@Override
	public void a(int requestCode, String extra) {
		if (requestCode == REQ_SUBSCRIBE_ENABLE || requestCode == REQ_SUBSCRIBE_CONSOLE) {
			handleSubscriptionCheckResult(requestCode);
		}
	}
	
	/** Runs the check result once, whichever of the two callbacks arrives first. */
	private void handleSubscriptionCheckResult(int requestCode) {
		if (subscriptionCheckHandled) return;
		subscriptionCheckHandled = true;
		checkSubscriptionAndProceed(requestCode);
	}
	
	/** Starts the session/subscription check; the result arrives in a(int) / a(int, String). */
	private void openSubscription(int requestCode) {
		subscriptionCheckHandled = false;
		g(requestCode);
	}
	
	private void checkSubscriptionAndProceed(int requestCode) {
		boolean subscribed = this.O != null && this.O.h();
		if (!subscribed) {
			// Not subscribed: keep the toggle where the data says it is and tell the
			// user, instead of doing nothing at all.
			enableSwitch.setChecked(ProjectLibraryBean.LIB_USE_Y.equals(admobLibrary.useYn));
			Toast.makeText(getApplicationContext(),
			kq.a().a(getApplicationContext(), R.string.admob_subscription_required),
			Toast.LENGTH_LONG).show();
			return;
		}
		if (requestCode == REQ_SUBSCRIBE_ENABLE) {
			// Subscribed — enable admob
			enableSwitch.setChecked(true);
			admobLibrary.useYn = ProjectLibraryBean.LIB_USE_Y;
		} else {
			// Subscribed — open wizard
			openAdmobWizard();
		}
	}
	
	private void openAdmobWizard() {
		Intent intent = new Intent(getApplicationContext(), AdmobActivity.class);
		intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		intent.putExtra("admob", admobLibrary);
		startActivityForResult(intent, REQ_EDIT_ADMOB);
	}
	
	@Override
	public void onBackPressed() {
		// Return updated library bean to caller
		getIntent().putExtra("admob", admobLibrary);
		setResult(RESULT_OK, getIntent());
		super.onBackPressed();
	}
	
	// ------------------------------------------------------------------
	// AdMob App ID (manifest APPLICATION_ID) — ProjectLibraryBean.data me store
	// ------------------------------------------------------------------
	
	private static final java.util.regex.Pattern APP_ID_PATTERN =
	java.util.regex.Pattern.compile("^ca-app-pub-\\d{16}~\\d{10}$");
	
	private void setupAppIdRow() {
		try {
			ViewGroup parent = (ViewGroup) enableRow.getParent();
			int index = parent.indexOfChild(enableRow) + 1;
			int pad = (int) (16 * getResources().getDisplayMetrics().density);
			
			LinearLayout row = new LinearLayout(this);
			row.setOrientation(LinearLayout.VERTICAL);
			row.setPadding(pad, pad / 2, pad, pad / 2);
			
			TextView title = new TextView(this);
			title.setText(StringResourceManager.a().a((Context) this, R.string.ui_admob_app_id));
			title.setTextSize(14);
			
			appIdValueView = new TextView(this);
			appIdValueView.setTextSize(12);
			
			row.addView(title);
			row.addView(appIdValueView);
			row.setOnClickListener(new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					if (ki.a()) return;
					showAppIdDialog();
				}
			});
			parent.addView(row, index);
		} catch (Throwable ignored) {
		}
	}
	
	private void updateAppIdView() {
		if (appIdValueView == null || admobLibrary == null) return;
		String id = admobLibrary.data;
		if (id == null || id.trim().isEmpty()) {
			appIdValueView.setText(StringResourceManager.a().a((Context) this, R.string.ui_not_set_google_test_app_id));
		} else {
			appIdValueView.setText(id.trim());
		}
	}
	
	private void showAppIdDialog() {
		final EditText input = new EditText(this);
		input.setSingleLine(true);
		input.setHint("ca-app-pub-XXXXXXXXXXXXXXXX~XXXXXXXXXX");
		input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
		if (admobLibrary.data != null) input.setText(admobLibrary.data.trim());
		
		new AlertDialog.Builder(this)
		.setTitle(StringResourceManager.a().a((Context) this, R.string.ui_admob_app_id))
		.setMessage(StringResourceManager.a().a((Context) this, R.string.ui_in_the_admob_console_app_settings))
		.setView(input)
		.setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				String value = input.getText().toString().trim();
				if (!value.isEmpty() && !APP_ID_PATTERN.matcher(value).matches()) {
					Toast.makeText(getApplicationContext(),
					StringResourceManager.a().a(ManageAdmobActivity.this, R.string.ui_invalid_format_ca_app_pub_xxxxxxxxxxxxxxxx),
					Toast.LENGTH_LONG).show();
					return;
				}
				admobLibrary.data = value;
				updateAppIdView();
			}
		})
		.setNegativeButton(android.R.string.cancel, null)
		.show();
	}
	
	// ------------------------------------------------------------------
	// UI refresh
	// ------------------------------------------------------------------
	
	private void applyAdmobResult(ProjectLibraryBean library) {
		this.admobLibrary = library;
		refreshUi();
	}
	
	private void refreshUi() {
		enableSwitch.setChecked(ProjectLibraryBean.LIB_USE_Y.equals(admobLibrary.useYn));
		setBannerPreview(admobLibrary.reserved1);
		setInterstitialPreview(admobLibrary.reserved2);
		this.testDevices = admobLibrary.testDevices;
		testDeviceAdapter.notifyDataSetChanged();
		updateAppIdView();
	}
	
	private void setBannerPreview(String combined) {
		if (combined == null || combined.isEmpty()) return;
		if (combined.contains(" : ")) {
			int split = combined.indexOf(" : ");
			bannerNameView.setText(combined.substring(0, split));
			bannerIdView.setText(combined.substring(split + 3));
		} else {
			bannerNameView.setText("");
			bannerIdView.setText(combined);
		}
	}
	
	private void setInterstitialPreview(String combined) {
		if (combined == null || combined.isEmpty()) return;
		if (combined.contains(" : ")) {
			int split = combined.indexOf(" : ");
			interstitialNameView.setText(combined.substring(0, split));
			interstitialIdView.setText(combined.substring(split + 3));
		} else {
			interstitialNameView.setText("");
			interstitialIdView.setText(combined);
		}
	}
	
	// ------------------------------------------------------------------
	// Disable confirmation
	// ------------------------------------------------------------------
	
	private void showDisableConfirmation() {
		final kd dialog = new kd(this);
		dialog.a(R.drawable.delete_96);
		dialog.a(kq.a().a(getApplicationContext(), R.string.common_word_warning));
		dialog.b(kq.a().a(getApplicationContext(),
		R.string.design_library_admob_dialog_description_confirm_uncheck));
		dialog.setCancelable(false);
		dialog.a(kq.a().a(getApplicationContext(), R.string.common_word_delete),
		new View.OnClickListener() {
			@Override
			public void onClick(View view) {
				if (ki.a()) return;
				admobLibrary.useYn = ProjectLibraryBean.LIB_USE_N;
				enableSwitch.setChecked(false);
				dialog.dismiss();
			}
		});
		dialog.b(kq.a().a(getApplicationContext(), R.string.common_word_cancel),
		new View.OnClickListener() {
			@Override
			public void onClick(View view) {
				enableSwitch.setChecked(true);
				dialog.dismiss();
			}
		});
		dialog.show();
	}
	
	// ------------------------------------------------------------------
	// Chrome intents
	// ------------------------------------------------------------------
	
	private void openAdmobDocs() {
		try {
			preferences.a("P1I16", (Object) true);
			Intent intent = new Intent(Intent.ACTION_VIEW);
			intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
			intent.setData(Uri.parse("googlechrome://navigate?url=https://docs.sketchware.io/docs/admob-getting-started.html"));
			intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
			intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
			intent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
			startActivity(intent);
		} catch (Exception e) {
			showChromeDialog();
		}
	}
	
	private void openAdmobConsole() {
		if (ky.d(getApplicationContext())) {
			try {
				Uri uri = Uri.parse("googlechrome://navigate?url=https://apps.admob.com/v2/home");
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
		ke.a(getApplicationContext(),
		kq.a().a(getApplicationContext(), R.string.common_message_check_network),
		0).show();
	}
	
	private void showChromeDialog() {
		final kd dialog = new kd(this);
		dialog.a(R.drawable.chrome_96);
		dialog.a(kq.a().a(getApplicationContext(), R.string.title_compatible_chrome_browser));
		dialog.b(kq.a().a(getApplicationContext(), R.string.message_compatible_chrome_brower));
		dialog.a(kq.a().a(getApplicationContext(), R.string.common_word_ok),
		new View.OnClickListener() {
			@Override
			public void onClick(View view) {
				if (ki.a()) return;
				Intent intent = new Intent(Intent.ACTION_VIEW);
				intent.setData(Uri.parse("market://details?id=com.android.chrome"));
				ManageAdmobActivity.this.startActivity(intent);
				dialog.dismiss();
			}
		});
		dialog.b(kq.a().a(getApplicationContext(), R.string.common_word_cancel),
		new View.OnClickListener() {
			@Override
			public void onClick(View view) {
				dialog.dismiss();
			}
		});
		dialog.show();
	}
	
	// ------------------------------------------------------------------
	// Adapter
	// ------------------------------------------------------------------
	
	class TestDeviceAdapter extends RecyclerView.Adapter<TestDeviceAdapter.ViewHolder> {
		
		@Override
		public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
			return new ViewHolder(
			LayoutInflater.from(parent.getContext())
			.inflate(R.layout.manage_library_setting_admob_test_device_item_m3, parent, false));
		}
		
		@Override
		public void onBindViewHolder(ViewHolder holder, int position) {
			holder.deviceId.setText(
			((AdTestDeviceBean) ManageAdmobActivity.this.testDevices.get(position)).deviceId);
		}
		
		@Override
		public int getItemCount() {
			return ManageAdmobActivity.this.testDevices.size();
		}
		
		class ViewHolder extends RecyclerView.ViewHolder {
			
			public TextView deviceId;
			public ImageView deleteButton;
			
			public ViewHolder(View view) {
				super(view);
				deviceId = (TextView) view.findViewById(R.id.tv_device_id);
				deleteButton = (ImageView) view.findViewById(R.id.img_delete);
				deleteButton.setVisibility(View.GONE);
			}
		}
	}
}
