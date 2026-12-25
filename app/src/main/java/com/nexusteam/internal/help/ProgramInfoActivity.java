package com.nexusteam.internal.help;
import com.nexusteam.internal.StringResourceManager;

import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.color.DynamicColors;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

//import com.google.android.gms.analytics.HitBuilders;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.jq;
import com.nexusteam.internal.ki;
import com.nexusteam.internal.kp;
import com.nexusteam.internal.kq;
import com.nexusteam.internal.ky;
import com.nexusteam.internal.lib.base.BaseAppCompatActivity;
//import com.nexusteam.internal.lib.utils.GoogleApiUtil;

import org.apache.http.protocol.HTTP;

import java.net.URLEncoder;

/**
* "Program Information" help screen — about, share, docs, community, license, etc.
*
* Rows are Material 3 cards inflated from hlp_one_m3 (name only) or
* hlp_two_m3 (name + description); the row key travels in the view tag.
*
* Readable rewrite. Java 7, AndroidX.
*/
public class ProgramInfoActivity extends BaseAppCompatActivity
implements View.OnClickListener {
	
	// Row keys
	private static final int KEY_SYSTEM_INFO = 1;
	private static final int KEY_SHARE = 2;
	private static final int KEY_DOCS = 4;
	private static final int KEY_COMMUNITY = 5;
	private static final int KEY_FACEBOOK = 6;
	private static final int KEY_BLOG = 8;
	private static final int KEY_COMPANY_INTRO = 9;
	private static final int KEY_COMPANY_URL = 11;
	private static final int KEY_COMPANY_EMAIL = 12;
	private static final int KEY_COMPANY_TEL = 13;
	private static final int KEY_TERMS = 14;
	private static final int KEY_LICENSE = 15;
	private static final int KEY_IDEAS = 17;
	
	// Telegram / official links
	private static final String TELEGRAM_URL = "https://t.me/blacklogics_official";
	private static final String SUPPORT_EMAIL = "supportnexusteam@gmail.com";
	
	/** Set false to always use the static palette. */
	private static final boolean USE_DYNAMIC_COLORS = true;

	private View root;
	private AppBarLayout appBar;
	private View vscroll;

	private Toolbar toolbar;
	private LinearLayout content;
	
	// ------------------------------------------------------------------
	// Lifecycle
	// ------------------------------------------------------------------
	
	@Override
	public void onCreate(Bundle savedInstanceState) {
		if (USE_DYNAMIC_COLORS) com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
		super.onCreate(savedInstanceState);
		
		WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
		boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
		== Configuration.UI_MODE_NIGHT_YES;
		WindowInsetsControllerCompat bars =
		WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
		bars.setAppearanceLightStatusBars(!night);
		bars.setAppearanceLightNavigationBars(!night);
		
		setContentView(R.layout.program_info);
		
		root = findViewById(R.id.root);
		appBar = (AppBarLayout) findViewById(R.id.app_bar);
		vscroll = findViewById(R.id.vscroll);
		applyInsets();
		
		toolbar = (Toolbar) findViewById(R.id.toolbar);
		setSupportActionBar(toolbar);
		getSupportActionBar().setDisplayHomeAsUpEnabled(true);
		getSupportActionBar().setHomeButtonEnabled(true);
		getSupportActionBar().setTitle(kq.a().a(this,
		R.string.main_drawer_title_program_information));
		toolbar.setNavigationOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View view) {
				if (ki.a()) return;
				ProgramInfoActivity.this.onBackPressed();
			}
		});
		
		content = (LinearLayout) findViewById(R.id.content);
		
		((TextView) findViewById(R.id.tv_sketch_ver))
		.setText(StringResourceManager.a().a((Context) this, R.string.ui_version, ky.c(getApplicationContext())));
		
		Button resetButton = (Button) findViewById(R.id.btn_app_init);
		resetButton.setText(kq.a().a(getApplicationContext(),
		R.string.program_information_button_reset_system));
		resetButton.setOnClickListener(this);
		
		Button updateButton = (Button) findViewById(R.id.btn_app_upgrade);
		updateButton.setText(kq.a().a(getApplicationContext(),
		R.string.program_information_button_check_update));
		updateButton.setOnClickListener(this);
		
		// Simple rows (clickable)
		addSimpleRow(KEY_DOCS,
		getString(R.string.program_information_title_docs),
		"Official Telegram — BlackLogics support, Java 16, R8, D8, DX & advanced development options\n" + TELEGRAM_URL);
		//  addSimpleRow(KEY_IDEAS, R.string.program_information_title_suggest_ideas, R.string.ideas_url);
		addSimpleRow(KEY_SHARE, kq.a().a(this, R.string.main_drawer_title_share_with_friends));
		addSimpleRow(KEY_COMMUNITY, R.string.title_community);
		// addSimpleRow(KEY_FACEBOOK, R.string.title_facebook_community, R.string.facebook_url);
		//   addSimpleRow(KEY_BLOG, R.string.title_besome_blog, R.string.besome_blog_url);
		//  addSimpleRow(KEY_COMPANY_INTRO, R.string.title_company_intro);
		//  addSimpleRow(KEY_COMPANY_URL, R.string.title_company_url, R.string.company_url);
		//  addSimpleRow(KEY_COMPANY_EMAIL, R.string.title_company_email, R.string.company_email);
		//  addSimpleRow(KEY_COMPANY_TEL, R.string.title_company_tel, R.string.company_tel);
		//    addSimpleRow(KEY_TERMS, R.string.program_information_title_service_terms);
		addSimpleRow(KEY_SYSTEM_INFO, R.string.program_information_title_system_information);
		addSimpleRow(KEY_LICENSE, R.string.program_information_title_open_source_license);
	}
	
	// ------------------------------------------------------------------
	// Row builders
	// ------------------------------------------------------------------
	
	private void addSimpleRow(int key, int nameRes) {
		addSimpleRow(key, getString(nameRes));
	}
	
	private void addSimpleRow(int key, String name) {
		View item = LayoutInflater.from(this).inflate(R.layout.hlp_one_m3, content, false);
		((TextView) item.findViewById(R.id.name)).setText(name);
		item.setTag(Integer.valueOf(key));
		content.addView(item);
		
		// Only certain rows are clickable
		boolean clickable = false;
		switch (key) {
			case KEY_SYSTEM_INFO:
			case KEY_SHARE:
			case KEY_TERMS:
			case KEY_LICENSE:
			clickable = true;
			break;
		}
		if (clickable) {
			item.setOnClickListener(this);
			View chevron = item.findViewById(R.id.chevron);
			if (chevron != null) chevron.setVisibility(View.VISIBLE);
		}
	}
	
	private void addSimpleRow(int key, int nameRes, int descRes) {
		addSimpleRow(key, getString(nameRes), getString(descRes));
	}
	
	private void addSimpleRow(int key, String name, String desc) {
		View item = LayoutInflater.from(this).inflate(R.layout.hlp_two_m3, content, false);
		((TextView) item.findViewById(R.id.name)).setText(name);
		((TextView) item.findViewById(R.id.desc)).setText(desc);
		item.setTag(Integer.valueOf(key));
		item.setOnClickListener(this);
		View chevron = item.findViewById(R.id.chevron);
		if (chevron != null) chevron.setVisibility(View.VISIBLE);
		content.addView(item);
	}
	
	// ------------------------------------------------------------------
	// Click handling
	// ------------------------------------------------------------------
	
	@Override
	public void onClick(View view) {
		if (ki.a()) return;
		
		int id = view.getId();
		if (id == R.id.btn_app_init) {
			showResetSystemDialog();
			return;
		}
		if (id == R.id.btn_app_upgrade) {
			if (!ky.d(getApplicationContext())) {
				snack(kq.a().a(getApplicationContext(), R.string.common_message_check_network));
				return;
			}
			openPlayStoreUpdate();
			return;
		}
		
		Object tag = view.getTag();
		if (!(tag instanceof Integer)) return;
		
		switch (((Integer) tag).intValue()) {
			case KEY_SYSTEM_INFO:
			openSystemInfo();
			break;
			case KEY_SHARE:
			if (!ky.d(getApplicationContext())) {
				snack(kq.a().a(getApplicationContext(), R.string.common_message_check_network));
				return;
			}
			new ShareLinkTask(getApplicationContext()).execute();
			break;
			case KEY_TERMS:
			if (!ky.d(getApplicationContext())) {
				snack(kq.a().a(getApplicationContext(), R.string.common_message_check_network));
				return;
			}
			openTerms();
			break;
			case KEY_LICENSE:
			if (!ky.d(getApplicationContext())) {
				snack(kq.a().a(getApplicationContext(), R.string.common_message_check_network));
				return;
			}
			openLicense();
			break;
			case KEY_DOCS:
			if (!ky.d(getApplicationContext())) {
				snack(kq.a().a(getApplicationContext(), R.string.common_message_check_network));
			} else {
				openDocs();
			}
			break;
			case KEY_FACEBOOK:
			openFacebook();
			break;
			case KEY_BLOG:
			openBesomeBlog();
			break;
			case KEY_IDEAS:
			openIdeas();
			break;
			case KEY_COMPANY_URL:
			if (!ky.d(getApplicationContext())) {
				snack(kq.a().a(getApplicationContext(), R.string.common_message_check_network));
			} else {
				openCompanySite();
			}
			break;
			case KEY_COMPANY_EMAIL:
			openEmailIntent();
			break;
			default:
			break;
		}
	}
	
	// ------------------------------------------------------------------
	// Edge-to-edge insets + Snackbar (same plumbing as the design managers)
	// ------------------------------------------------------------------
	
	private void applyInsets() {
		ViewCompat.setOnApplyWindowInsetsListener(root, new OnApplyWindowInsetsListener() {
			@Override
			public WindowInsetsCompat onApplyWindowInsets(View v, WindowInsetsCompat insets) {
				Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars()
				| WindowInsetsCompat.Type.displayCutout());
				appBar.setPadding(sb.left, sb.top, sb.right, 0);
				vscroll.setPadding(dp(16) + sb.left, dp(8), dp(16) + sb.right,
				dp(24) + sb.bottom);
				return insets;
			}
		});
	}
	
	private void snack(String message) {
		Snackbar.make(root, message, Snackbar.LENGTH_LONG).show();
	}
	
	private int dp(int v) {
		return Math.round(v * getResources().getDisplayMetrics().density);
	}
	
	// ------------------------------------------------------------------
	// Navigation helpers
	// ------------------------------------------------------------------
	
	private void openFacebook() {
		String fbUrl = kq.a().a(getApplicationContext(), R.string.facebook_url);
		try {
			startActivity(new Intent(Intent.ACTION_VIEW,
			Uri.parse("fb://facewebmodal/f?href=" + fbUrl)));
		} catch (Exception e) {
			startActivity(Intent.createChooser(
			new Intent(Intent.ACTION_VIEW, Uri.parse(fbUrl)),
			kq.a().a(getApplicationContext(), R.string.common_word_choose)));
		}
	}
	
	private void openBesomeBlog() {
		Intent intent = new Intent(Intent.ACTION_VIEW,
		Uri.parse(kq.a().a(getApplicationContext(), R.string.besome_blog_url)));
		intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		Intent chooser = Intent.createChooser(intent,
		kq.a().a(getApplicationContext(), R.string.common_word_choose));
		intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
		intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
		intent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
		startActivity(chooser);
	}
	
	private void openIdeas() {
		Intent intent = new Intent(Intent.ACTION_VIEW,
		Uri.parse("https://ideas.sketchware.io/"));
		intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		Intent chooser = Intent.createChooser(intent,
		kq.a().a(getApplicationContext(), R.string.common_word_choose));
		intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
		intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
		intent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
		startActivity(chooser);
	}
	
	private void openPlayStoreUpdate() {
		Intent intent = new Intent(Intent.ACTION_VIEW,
		Uri.parse("market://details?id=com.besome.sketch&referrer=utm_source%3Din_sketchware%26utm_medium%3Dcheck_update"));
		intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
		intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
		intent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
		intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		startActivity(intent);
	}
	
	private void openTerms() {
		Intent intent = new Intent(Intent.ACTION_VIEW);
		intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		Uri uri = Uri.parse("http://sketchware.io/terms.html");
		intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
		intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
		intent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
		intent.setData(uri);
		startActivity(Intent.createChooser(intent,
		kq.a().a(getApplicationContext(), R.string.common_word_choose)));
	}
	
	private void openCompanySite() {
		Intent intent = new Intent(Intent.ACTION_VIEW);
		intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		intent.setData(Uri.parse("http://sketchware.io"));
		intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
		intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
		intent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
		startActivity(Intent.createChooser(intent,
		kq.a().a(getApplicationContext(), R.string.common_word_choose)));
	}
	
	private void openSystemInfo() {
		Intent intent = new Intent(getApplicationContext(), SystemInfoActivity.class);
		intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
		intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
		intent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
		startActivity(intent);
	}
	
	private void openEmailIntent() {
		Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + SUPPORT_EMAIL));
		intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
		intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
		intent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
		startActivity(intent);
	}
	
	private void openDocs() {
		Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(TELEGRAM_URL));
		intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		Intent chooser = Intent.createChooser(intent,
		kq.a().a(getApplicationContext(), R.string.common_word_choose));
		intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
		intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
		intent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
		startActivity(chooser);
	}
	
	private void openLicense() {
		/*  Intent intent = new Intent(getApplicationContext(), LicenseActivity.class);
intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
intent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
startActivity(intent);*/		
	}
	
	// ------------------------------------------------------------------
	// Reset system dialog
	// ------------------------------------------------------------------
	
	private void showResetSystemDialog() {
		View contentView = kp.a((Context) this, R.layout.all_init_popup);
		final RadioGroup radioGroup = (RadioGroup) contentView.findViewById(R.id.rg_type);
		((RadioButton) contentView.findViewById(R.id.rb_all)).setText(
		kq.a().a(getApplicationContext(),
		R.string.program_information_reset_system_title_all_settings_data));
		((RadioButton) contentView.findViewById(R.id.rb_only_config)).setText(
		kq.a().a(getApplicationContext(),
		R.string.program_information_reset_system_title_all_settings));
		
		new MaterialAlertDialogBuilder(this)
		.setTitle(kq.a().a(getApplicationContext(),
		R.string.program_information_reset_system_title))
		.setIcon(R.drawable.rollback_96)
		.setView(contentView)
		.setNegativeButton(R.string.common_word_cancel, null)
		.setPositiveButton(R.string.common_word_yes,
		new android.content.DialogInterface.OnClickListener() {
			@Override
			public void onClick(android.content.DialogInterface d, int w) {
				boolean onlyConfig = radioGroup.getCheckedRadioButtonId() != R.id.rb_all;
				setResult(RESULT_OK, getIntent().putExtra("onlyConfig", onlyConfig));
				finish();
			}
		})
		.show();
	}
	
	// ------------------------------------------------------------------
	// Share via link
	// ------------------------------------------------------------------
	
	private void shareText(String text) {
		Intent intent = new Intent(Intent.ACTION_SEND);
		intent.addCategory(Intent.CATEGORY_DEFAULT);
		intent.putExtra(Intent.EXTRA_SUBJECT,
		"BlackLogics - Build real Android apps with block coding, Java 16, R8, D8, DX & advanced development options — right on your device!");
		intent.putExtra(Intent.EXTRA_TEXT, text);
		intent.setType(HTTP.PLAIN_TEXT_TYPE);
		startActivity(Intent.createChooser(intent, "Share"));
		
		/*  HitBuilders.EventBuilder builder = new HitBuilders.EventBuilder();
builder.setCategory("user_campign");
builder.setAction("share");
builder.setLabel("friend");
this.J.send(builder.build());*/		
	}
	
	class ShareLinkTask extends jq {
		String shareLink;
		
		public ShareLinkTask(Context context) {
			super(context);
			ProgramInfoActivity.this.a(this);
		}
		
		@Override
		public void a() {
			/*  try {
shareLink = new GoogleApiUtil().a(
"http://sketchware.io/link.jsp?id=hbyp&title="
+ URLEncoder.encode("Sketchware - IDE in Your Pocket", "utf-8")
+ "&description="
+ URLEncoder.encode("Create your own mobile applications on your smartphone", "utf-8")
+ "&image="
+ URLEncoder.encode("http://sketchware.io/images/sketchware_meta_en.png", "utf-8"));
} catch (Exception e) {
e.printStackTrace();
}*/			
		}
		
		@Override
		public void b() {
			if (shareLink != null) {
				ProgramInfoActivity.this.shareText(shareLink);
			} else {
				snack(kq.a().a(this.h, R.string.shared_project_error_failed_generate_shareable_link));
			}
		}
		
		@Override
		public void a(String error) {
			snack(kq.a().a(this.h, R.string.shared_project_error_failed_generate_shareable_link));
		}
	}
}
