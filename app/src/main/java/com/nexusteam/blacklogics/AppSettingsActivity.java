package com.nexusteam.blacklogics;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.RequestConfiguration;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.color.DynamicColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.radiobutton.MaterialRadioButton;
import com.google.android.material.snackbar.Snackbar;

import com.nexusteam.blacklogics.block_manager.BlocksManagerActivity;
import com.nexusteam.blacklogics.design.ComponentListActivity;
import com.nexusteam.blacklogics.design.CustomListActivity;
import com.nexusteam.blacklogics.lib.language.LanguageManager;
import com.nexusteam.blacklogics.utils.Helper;
import com.nexusteam.blacklogics.widget.AdLayout;
import com.nexusteam.internal.help.ProgramInfoActivity;
import com.nexusteam.internal.ki;

import java.util.Arrays;


public class AppSettingsActivity extends com.nexusteam.blacklogics.lib.base.LocaleBaseActivity
implements View.OnClickListener {

	/** Set false to always use the static palette. */
	private static final boolean USE_DYNAMIC_COLORS = true;

	private static final int REQUEST_MAKE_COMPONENT = 1001;

	private static final String THEME_PREF = "AppSettings";
	private static final String KEY_THEME_MODE = "theme_mode";

	private static final int KEY_BLOCK_MANAGER = 1;
	private static final int KEY_ABOUT_APP = 2;
	private static final int KEY_COMPONENT_MANAGER = 3;
	private static final int KEY_THEME = 4;
	private static final int KEY_LANGUAGE = 5;
	private static final int KEY_CUSTOM_EVENTS = 6;
	private static final int KEY_CUSTOM_LISTENERS = 7;

	private View root;
	private AppBarLayout appBar;
	private View content;

	private LinearLayout contentTools;
	private LinearLayout contentPrefs;
	private AdLayout adLayout;
	private SharedPreferences prefs;

	private View themeRow;
	private View languageRow;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		if (USE_DYNAMIC_COLORS) DynamicColors.applyToActivityIfAvailable(this);
		super.onCreate(savedInstanceState);

		WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
		boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
		== Configuration.UI_MODE_NIGHT_YES;
		WindowInsetsControllerCompat bars =
		WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
		bars.setAppearanceLightStatusBars(!night);
		bars.setAppearanceLightNavigationBars(!night);

		setContentView(R.layout.app_settings);

		root = findViewById(R.id.root);
		appBar = (AppBarLayout) findViewById(R.id.app_bar);
		content = findViewById(R.id.content);
		applyInsets();

		prefs = getSharedPreferences(THEME_PREF, MODE_PRIVATE);

		try {
			MobileAds.initialize(this);
			MobileAds.setRequestConfiguration(
			new RequestConfiguration.Builder()
			.setTestDeviceIds(Arrays.<String>asList())
			.build());
		} catch (Throwable ignored) {}

		setupToolbar();
		contentTools = (LinearLayout) findViewById(R.id.content_tools);
		contentPrefs = (LinearLayout) findViewById(R.id.content_prefs);
		adLayout = (AdLayout) findViewById(R.id.adLayout);

		buildToolRows();
		buildPrefRows();

		if (adLayout != null) {
			try {
				adLayout.loadBannerAd();
			} catch (Throwable ignored) {}
		}
	}

	// ------------------------------------------------------------------
	// Edge-to-edge insets (same plumbing as the design module managers)
	// ------------------------------------------------------------------

	private void applyInsets() {
		ViewCompat.setOnApplyWindowInsetsListener(root, new OnApplyWindowInsetsListener() {
			@Override
			public WindowInsetsCompat onApplyWindowInsets(View v, WindowInsetsCompat insets) {
				Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars()
				| WindowInsetsCompat.Type.displayCutout());
				appBar.setPadding(sb.left, sb.top, sb.right, 0);
				content.setPadding(dp(16) + sb.left, dp(8), dp(16) + sb.right,
				dp(24) + sb.bottom);
				return insets;
			}
		});
	}

	private void setupToolbar() {
		MaterialToolbar toolbar = (MaterialToolbar) findViewById(R.id.toolbar);
		if (toolbar == null) return;
		toolbar.setNavigationOnClickListener(Helper.getBackPressedClickListener(this));
	}

	// ------------------------------------------------------------------
	// Rows — M3 cards
	// ------------------------------------------------------------------

	private void buildToolRows() {
		contentTools.removeAllViews();
		addTwoLine(contentTools, KEY_BLOCK_MANAGER, R.drawable.ic_ast_block,
		getString(R.string.block_manager_title),
		getString(R.string.block_manager_sub_title));
		addTwoLine(contentTools, KEY_ABOUT_APP, R.drawable.ic_ast_info,
		getString(R.string.about_app_title),
		getString(R.string.application_environment_desc));
		addTwoLine(contentTools, KEY_COMPONENT_MANAGER, R.drawable.ic_ast_comp,
		getString(R.string.title_component_manager),
		getString(R.string.component_manager_desc));
		addTwoLine(contentTools, KEY_CUSTOM_EVENTS, R.drawable.ic_ast_event,
		getString(R.string.ast_events),
		getString(R.string.ast_events_sub));
		addTwoLine(contentTools, KEY_CUSTOM_LISTENERS, R.drawable.ic_ast_listener,
		getString(R.string.ast_listeners),
		getString(R.string.ast_listeners_sub));
	}

	private void buildPrefRows() {
		contentPrefs.removeAllViews();
		themeRow = addTwoLine(contentPrefs, KEY_THEME, R.drawable.ic_ast_theme,
		getString(R.string.app_dark_mode_title),
		themeLabel());
		languageRow = addTwoLine(contentPrefs, KEY_LANGUAGE, R.drawable.ic_ast_lang,
		getString(R.string.language),
		languageLabel());
	}

	private View addTwoLine(LinearLayout parent, int key, int iconRes, String name, String desc) {
		View row = LayoutInflater.from(this).inflate(R.layout.ast_row_m3, parent, false);
		ImageView icon = (ImageView) row.findViewById(R.id.icon);
		TextView title = (TextView) row.findViewById(R.id.title);
		TextView subtitle = (TextView) row.findViewById(R.id.subtitle);

		if (icon != null) icon.setImageResource(iconRes);
		if (title != null) title.setText(name);
		if (subtitle != null) subtitle.setText(desc);

		row.setTag(Integer.valueOf(key));
		row.setOnClickListener(this);
		parent.addView(row);
		return row;
	}

	private void setRowDesc(View row, String desc) {
		if (row == null) return;
		TextView subtitle = (TextView) row.findViewById(R.id.subtitle);
		if (subtitle != null) subtitle.setText(desc);
	}

	// ------------------------------------------------------------------
	// Clicks
	// ------------------------------------------------------------------

	@Override
	public void onClick(View view) {
		if (ki.a()) {
			return;
		}
		Object tag = view.getTag();
		if (!(tag instanceof Integer)) {
			return;
		}
		switch (((Integer) tag).intValue()) {
			case KEY_BLOCK_MANAGER:
			startActivity(new Intent(this, BlocksManagerActivity.class)
			.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP));
			break;
			case KEY_ABOUT_APP:
			try {
				startActivity(new Intent(this, ProgramInfoActivity.class));
			} catch (Throwable t) {
				Snackbar.make(root, R.string.about_app_title, Snackbar.LENGTH_SHORT).show();
			}
			break;
			case KEY_COMPONENT_MANAGER:
			startActivityForResult(
			new Intent(this, ComponentListActivity.class),
			REQUEST_MAKE_COMPONENT);
			break;
			case KEY_CUSTOM_EVENTS:
			openCustomStore(CustomListActivity.KIND_EVENTS);
			break;
			case KEY_CUSTOM_LISTENERS:
			openCustomStore(CustomListActivity.KIND_LISTENERS);
			break;
			case KEY_THEME:
			showThemeDialog();
			break;
			case KEY_LANGUAGE:
			showLanguageDialog();
			break;
			default:
			break;
		}
	}

	private void openCustomStore(String kind) {
		Intent intent = new Intent(this, CustomListActivity.class);
		intent.putExtra(CustomListActivity.EXTRA_KIND, kind);
		startActivityForResult(intent, REQUEST_MAKE_COMPONENT);
	}

	// ------------------------------------------------------------------
	// Dialogs — MaterialAlertDialogBuilder
	// ------------------------------------------------------------------

	private int getSavedThemeMode() {
		return prefs.getInt(KEY_THEME_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
	}

	private String themeLabel() {
		switch (getSavedThemeMode()) {
			case AppCompatDelegate.MODE_NIGHT_NO:
			return getString(R.string.theme_light);
			case AppCompatDelegate.MODE_NIGHT_YES:
			return getString(R.string.theme_dark);
			default:
			return getString(R.string.theme_system_default);
		}
	}

	private String languageLabel() {
		String lang = LanguageManager.getLanguage(this);
		switch (lang) {
			case "hi":  return "हिन्दी";
			case "mr":  return "मराठी";
			case "gu":  return "ગુજરાતી";
			case "ahr": return "खान्देशी";
			default:    return "English";
		}
	}

	private void showThemeDialog() {
		final String[] options = {
			getString(R.string.theme_system_default),
			getString(R.string.theme_light),
			getString(R.string.theme_dark)
		};
		final int[] modes = {
			AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM,
			AppCompatDelegate.MODE_NIGHT_NO,
			AppCompatDelegate.MODE_NIGHT_YES
		};
		int current = getSavedThemeMode();
		int checked = 0;
		for (int i = 0; i < modes.length; i++) {
			if (modes[i] == current) {
				checked = i;
				break;
			}
		}

		final RadioGroup group = buildRadioGroup(options, checked);

		new MaterialAlertDialogBuilder(this)
		.setTitle(R.string.theme_title)
		.setView(wrapInScroll(group))
		.setNegativeButton(R.string.common_word_cancel, null)
		.setPositiveButton(R.string.common_word_select,
		new android.content.DialogInterface.OnClickListener() {
			@Override
			public void onClick(android.content.DialogInterface d, int w) {
				int id = group.getCheckedRadioButtonId();
				if (id < 0 || id >= modes.length) return;

				int newMode = modes[id];
				prefs.edit().putInt(KEY_THEME_MODE, newMode).apply();
				if (AppCompatDelegate.getDefaultNightMode() != newMode) {
					AppCompatDelegate.setDefaultNightMode(newMode);
				}
				setRowDesc(themeRow, themeLabel());
			}
		})
		.show();
	}

	private void showLanguageDialog() {
		final String[] names = {"English", "हिन्दी", "मराठी", "ગુજરાતી", "खान्देशी"};
		final String[] codes = {"en", "hi", "mr", "gu", "ahr"};

		String current = LanguageManager.getLanguage(this);
		int checked = 0;
		for (int i = 0; i < codes.length; i++) {
			if (codes[i].equals(current)) {
				checked = i;
				break;
			}
		}

		final RadioGroup group = buildRadioGroup(names, checked);

		new MaterialAlertDialogBuilder(this)
		.setTitle(R.string.language_title)
		.setView(wrapInScroll(group))
		.setNegativeButton(R.string.common_word_cancel, null)
		.setPositiveButton(R.string.common_word_select,
		new android.content.DialogInterface.OnClickListener() {
			@Override
			public void onClick(android.content.DialogInterface d, int w) {
				int id = group.getCheckedRadioButtonId();
				if (id < 0 || id >= codes.length) return;

				String code = codes[id];
				if (!code.equals(LanguageManager.getLanguage(AppSettingsActivity.this))) {
					LanguageManager.changeLanguage(AppSettingsActivity.this, code);
				}
				setRowDesc(languageRow, languageLabel());
			}
		})
		.show();
	}

	/** Single-choice list of Material radio buttons. */
	private RadioGroup buildRadioGroup(String[] labels, int checkedIndex) {
		RadioGroup group = new RadioGroup(this);
		group.setOrientation(RadioGroup.VERTICAL);

		for (int i = 0; i < labels.length; i++) {
			MaterialRadioButton rb = new MaterialRadioButton(this);
			rb.setText(labels[i]);
			rb.setId(i);
			rb.setPadding(dp(8), dp(8), dp(8), dp(8));
			group.addView(rb);
			if (i == checkedIndex) rb.setChecked(true);
		}
		return group;
	}

	private View wrapInScroll(View child) {
		ScrollView scroll = new ScrollView(this);
		scroll.setPadding(dp(8), dp(4), dp(8), dp(4));
		scroll.addView(child);
		return scroll;
	}

	private int dp(int v) {
		return Math.round(v * getResources().getDisplayMetrics().density);
	}
}
