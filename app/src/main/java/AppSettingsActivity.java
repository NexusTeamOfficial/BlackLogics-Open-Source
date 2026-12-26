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
import com.nexusteam.blacklogics.lib.language.LanguageSelectActivity;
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
	private static final int REQUEST_LANGUAGE = 431;
	private static final int KEY_CUSTOM_EVENTS = 6;
	private static final int KEY_CUSTOM_LISTENERS = 7;
	private static final int KEY_THEME_UPDATES = 8;
	private static final int KEY_FESTIVAL_SKIN = 9;
	private static final int KEY_THEME_TRANSFER = 10;
	private static final int KEY_PATH_SETTINGS = 11;

	private View root;
	private AppBarLayout appBar;
	private View content;

	private LinearLayout contentTools;
	private LinearLayout contentPrefs;
	private AdLayout adLayout;
	private SharedPreferences prefs;
	private static final int KEY_SNOW = 9001;
	private View snowRow;

	private View themeRow;
	private View languageRow;
	private View themeUpdatesRow;
	private View festivalSkinRow;

	@Override
	protected void onResume() {
		super.onResume();
		// the picker may have changed the language while we were away
		if (languageRow != null) {
			setRowDesc(languageRow, languageLabel());
		}
	}

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		if (USE_DYNAMIC_COLORS) com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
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
		themeUpdatesRow = addTwoLine(contentPrefs, KEY_THEME_UPDATES, R.drawable.ic_ast_theme,
		getString(R.string.set_theme_updates),
		themeUpdatesLabel());
		festivalSkinRow = addTwoLine(contentPrefs, KEY_FESTIVAL_SKIN, R.drawable.ic_ast_theme,
		getString(R.string.set_festival_theme),
		festivalSkinLabel());
		addTwoLine(contentPrefs, KEY_THEME_TRANSFER, R.drawable.ic_ast_theme,
		getString(R.string.set_theme_transfer),
		getString(R.string.set_theme_transfer_desc));
		addTwoLine(contentPrefs, KEY_PATH_SETTINGS, R.drawable.ic_ast_theme,
		getString(R.string.path_settings_title),
		getString(R.string.path_settings_desc));
		// Snowfall user ke liye hamesha available — Settings se on/off.
		if (com.nexusteam.blacklogics.ui.ChristmasTheme.ENABLED) {
			snowRow = addTwoLine(contentPrefs, KEY_SNOW, R.drawable.ic_ast_snow,
			getString(R.string.set_snowfall),
			snowLabel());
		}
	}

	private String snowLabel() {
		return com.nexusteam.blacklogics.ui.ChristmasTheme.isSnowEnabled(this)
		? getString(R.string.set_snowfall_on) : getString(R.string.set_snowfall_off);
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
			case KEY_SNOW:
			com.nexusteam.blacklogics.ui.ChristmasTheme.setSnowEnabled(this,
			!com.nexusteam.blacklogics.ui.ChristmasTheme.isSnowEnabled(this));
			setRowDesc(snowRow, snowLabel());
			break;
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
			case KEY_THEME_UPDATES:
			checkThemeUpdates();
			break;
			case KEY_PATH_SETTINGS:
			startActivity(new Intent(this,
			com.nexusteam.blacklogics.settings.PathSettingsActivity.class));
			break;
			case KEY_THEME_TRANSFER:
			startActivity(new Intent(this,
			com.nexusteam.blacklogics.themepack.ThemeTransferActivity.class));
			break;
			case KEY_FESTIVAL_SKIN:
			com.nexusteam.blacklogics.themepack.FestivalSkin.setEnabled(this,
			!com.nexusteam.blacklogics.themepack.FestivalSkin.enabled(this));
			setRowDesc(festivalSkinRow, festivalSkinLabel());
			recreate();
			break;
			default:
			break;
		}
	}

	// ------------------------------------------------------------------
	// Theme packs (GitHub manifest se one-time download)
	// ------------------------------------------------------------------

	private String festivalSkinLabel() {
		return com.nexusteam.blacklogics.themepack.FestivalSkin.enabled(this)
		? getString(R.string.set_festival_on) : getString(R.string.set_festival_off);
	}

	private String themeUpdatesLabel() {
		com.nexusteam.blacklogics.themepack.ThemePackManager m =
		com.nexusteam.blacklogics.themepack.ThemePackManager.get(this);
		long last = m.lastCheckTime();
		if (last <= 0) return getString(R.string.set_theme_updates_desc);
		try {
			java.text.DateFormat df = java.text.DateFormat.getDateTimeInstance(
			java.text.DateFormat.MEDIUM, java.text.DateFormat.SHORT);
			return "Last check: " + df.format(new java.util.Date(last));
		} catch (Throwable t) {
			return getString(R.string.set_theme_updates_desc);
		}
	}

	private void checkThemeUpdates() {
		setRowDesc(themeUpdatesRow, "Checking...");
		com.nexusteam.blacklogics.themepack.ThemePackManager.get(this).checkNow(
		new com.nexusteam.blacklogics.themepack.ThemePackManager.Callback() {
			@Override
			public void onDone(boolean changed, String message) {
				if (isFinishing()) return;
				setRowDesc(themeUpdatesRow, message);
				if (root != null) {
					Snackbar.make(root, message, Snackbar.LENGTH_SHORT).show();
				}
			}
		});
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
		if (lang == null) return "English";
		switch (lang) {
			case "hi":  return "\u0939\u093f\u0928\u094d\u0926\u0940";
			case "mr":  return "\u092e\u0930\u093e\u0920\u0940";
			case "gu":  return "\u0a97\u0ac1\u0a9c\u0ab0\u0abe\u0aa4\u0ac0";
			case "ahr": return "\u0916\u093e\u0928\u094d\u0926\u0947\u0936\u0940";
			case "ta":  return "\u0ba4\u0bae\u0bbf\u0bb4\u0bcd";
			case "te":  return "\u0c24\u0c46\u0c32\u0c41\u0c17\u0c41";
			case "ml":  return "\u0d2e\u0d32\u0d2f\u0d3e\u0c33\u0c02";
			case "as":  return "\u0985\u09b8\u09ae\u09c0\u09af\u09bc\u09be";
			case "bgc": return "\u0939\u0930\u093f\u092f\u093e\u0923\u0935\u0940";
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
		// full-screen Material You picker instead of the old radio list
		startActivityForResult(new Intent(this, LanguageSelectActivity.class), REQUEST_LANGUAGE);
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
