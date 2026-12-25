package com.nexusteam.blacklogics.activities;

import android.util.Log;
import android.widget.Toast;

import com.nexusteam.internal.StringResourceManager;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.color.DynamicColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import com.nexusteam.blacklogics.R;
import com.nexusteam.blacklogics.development.Complex;
import com.nexusteam.blacklogics.editor.layout.storage.LayoutStorage;
import com.nexusteam.blacklogics.lib.language.LanguageManager;
import com.nexusteam.internal.XmlLayoutLoader;
import com.nexusteam.internal.beans.ViewBean;

import io.github.rosemoe.sora.event.ContentChangeEvent;
import io.github.rosemoe.sora.event.EventReceiver;
import io.github.rosemoe.sora.event.SelectionChangeEvent;
import io.github.rosemoe.sora.event.Unsubscribe;
import io.github.rosemoe.sora.widget.CodeEditor;
import io.github.rosemoe.sora.widget.EditorSearcher;
import io.github.rosemoe.sora.widget.schemes.SchemeDarcula;

import org.w3c.dom.Document;
import org.xml.sax.InputSource;

import java.io.StringReader;
import java.util.ArrayList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

/**
* XML layout code editor.
*
* Chrome: Material 3 DayNight, edge-to-edge, toolbar + undo/redo/status/save strip,
* collapsible find &amp; replace panel, settings dialog (text size, wrap, gutter, auto-save).
* Saves through LayoutStorage and broadcasts ACTION_XML_SYNC so ViewBeans reload.
* Intent extras: "sc_id", "code", "layoutName", "pkgName", "projectPath".
* Java 7 compatible — no lambdas. Verified against sora-editor 0.23.7.
*/
public class ViewCodeEditorActivity extends AppCompatActivity {
	
	static {
		AppCompatDelegate.setCompatVectorFromResourcesEnabled(true);
	}
	
	private static final String TAG = "VIEW_CODE_EDITOR";
	
	private static final boolean USE_DYNAMIC_COLORS = true;
	
	public static final String ACTION_XML_SYNC = "com.nexusteam.blacklogics.ACTION_XML_SYNC";
	
	private static final String EXTRA_SC_ID = "sc_id";
	private static final String EXTRA_CODE = "code";
	private static final String EXTRA_LAYOUT_NAME = "layoutName";
	private static final String EXTRA_PKG_NAME = "pkgName";
	private static final String EXTRA_PROJECT_PATH = "projectPath";
	
	private static final String DEFAULT_LAYOUT = "main";
	private static final String XML_EXT = ".xml";
	
	private static final String PREFS = "view_code_editor_prefs";
	private static final String PREF_FONT_SIZE = "font_size";
	private static final String PREF_WORD_WRAP = "word_wrap";
	private static final String PREF_LINE_NUMBERS = "line_numbers";
	private static final String PREF_AUTOSAVE = "autosave";
	
	private static final int FONT_MIN = 10;
	private static final int FONT_MAX = 28;
	private static final int FONT_DEFAULT = 14;
	private static final int SEARCH_DEBOUNCE_MS = 150;
	
	private static final int MENU_FIND = 1001;
	private static final int MENU_JUMP = 1002;
	private static final int MENU_SETTINGS = 1003;
	private static final int MENU_COPY = 1004;
	private static final int MENU_SHARE = 1005;
	private static final int MENU_REVERT = 1006;
	
	private static final String DEFAULT_XML =
	"<?xml version=\"1.0\" encoding=\"utf-8\"?>\n"
	+ "<LinearLayout xmlns:android=\"http://schemas.android.com/apk/res/android\"\n"
	+ "    android:layout_width=\"match_parent\"\n"
	+ "    android:layout_height=\"match_parent\"\n"
	+ "    android:orientation=\"vertical\">\n"
	+ "\n"
	+ "</LinearLayout>\n";
	
	private CoordinatorLayout root;
	private AppBarLayout appBar;
	private MaterialToolbar toolbar;
	private MaterialButton undo;
	private MaterialButton redo;
	private MaterialButton save;
	private TextView status;
	private CodeEditor editor;
	
	private View searchPanel;
	private TextInputEditText searchEdit;
	private TextInputEditText replaceEdit;
	private TextView searchCount;
	
	private SharedPreferences prefs;
	private int fontSize = FONT_DEFAULT;
	
	private Complex complex;
	private String scId;
	private String layoutName;
	private String code;
	private String pkgName;
	private String projectPath;
	private String savedSnapshot = "";
	
	// ------------------------------------------------------------------ lifecycle
	
	@Override
	protected void attachBaseContext(Context newBase) {
		super.attachBaseContext(LanguageManager.apply(newBase));
	}
	
	@Override
	public void applyOverrideConfiguration(Configuration overrideConfiguration) {
		if (overrideConfiguration != null) {
			int uiMode = overrideConfiguration.uiMode;
			overrideConfiguration.setTo(getBaseContext().getResources().getConfiguration());
			overrideConfiguration.uiMode = uiMode;
		}
		super.applyOverrideConfiguration(overrideConfiguration);
	}
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		if (USE_DYNAMIC_COLORS) com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
		super.onCreate(savedInstanceState);
		
		Intent intent = getIntent();
		scId = intent.getStringExtra(EXTRA_SC_ID);
		layoutName = intent.getStringExtra(EXTRA_LAYOUT_NAME);
		code = intent.getStringExtra(EXTRA_CODE);
		pkgName = intent.getStringExtra(EXTRA_PKG_NAME);
		projectPath = intent.getStringExtra(EXTRA_PROJECT_PATH);
		if (layoutName == null || layoutName.length() == 0) layoutName = DEFAULT_LAYOUT;
		
		complex = new Complex();
		if (scId != null) complex.setId(scId);
		if (pkgName != null) complex.setPkgName(pkgName);
		
		prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
		fontSize = prefs.getInt(PREF_FONT_SIZE, FONT_DEFAULT);
		
		WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
		boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
		== Configuration.UI_MODE_NIGHT_YES;
		WindowInsetsControllerCompat bars = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
		bars.setAppearanceLightStatusBars(!night);
		bars.setAppearanceLightNavigationBars(!night);
		
		setContentView(R.layout.view_code_editor);
		
		root = findViewById(R.id.root);
		appBar = findViewById(R.id.app_bar);
		toolbar = findViewById(R.id.toolbar);
		undo = findViewById(R.id.menu_view_undo);
		redo = findViewById(R.id.menu_view_redo);
		save = findViewById(R.id.save);
		status = findViewById(R.id.status);
		editor = findViewById(R.id.editor);
		
		searchPanel = findViewById(R.id.search_panel);
		searchEdit = findViewById(R.id.search_edit);
		replaceEdit = findViewById(R.id.replace_edit);
		searchCount = findViewById(R.id.search_count);
		
		if (editor == null) {
			// R.id.editor missing (layout changed / wrong theme): fail loudly but never NPE
			Log.e(TAG, "R.id.editor missing in view_code_editor.xml");
			Toast.makeText(this, "Editor view missing (R.id.editor)", Toast.LENGTH_LONG).show();
			finish();
			return;
		}
		if (toolbar != null) {
			setSupportActionBar(toolbar);
			ActionBar bar = getSupportActionBar();
			if (bar != null) bar.setTitle(R.string.vc_title);
			toolbar.setSubtitle(displayName());
			toolbar.setNavigationOnClickListener(new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					goBack();
				}
			});
		}
		
		// edge-to-edge insets (keyboard aware, so the last lines stay visible)
		ViewCompat.setOnApplyWindowInsetsListener(root, new OnApplyWindowInsetsListener() {
			@NonNull
			@Override
			public WindowInsetsCompat onApplyWindowInsets(@NonNull View v, @NonNull WindowInsetsCompat insets) {
				Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars()
				| WindowInsetsCompat.Type.displayCutout());
				Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
				if (appBar != null) appBar.setPadding(sb.left, sb.top, sb.right, 0);
				if (editor != null) editor.setPadding(sb.left, 0, sb.right, Math.max(sb.bottom, ime.bottom));
				return insets;
			}
		});
		
		setupEditor();
		if (searchPanel != null && searchEdit != null && replaceEdit != null && searchCount != null) {
			setupSearch();
		}
		if (undo != null && redo != null && save != null) {
			setupActions();
		}
		
		getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
			@Override
			public void handleOnBackPressed() {
				goBack();
			}
		});
	}
	
	@Override
	protected void onPause() {
		try {
			if (prefs != null && prefs.getBoolean(PREF_AUTOSAVE, false) && hasUnsavedChanges()) {
				String t = text();
				// a big file must not be validated on the main thread (ANR), and autosave
				// must NEVER broadcast — the ViewBuilder would reload while we are leaving
				if (t.length() > 0 && (t.length() > 400000 || isValidXml(t))) {
					saveView(true, false);
					savedSnapshot = t;
				}
			}
		} catch (Throwable ignored) {
		}
		super.onPause();
	}
	
	@Override
	protected void onDestroy() {
		// last-chance autosave: persist only. Broadcasting from here made the ViewBuilder
		// reload its canvas while this activity was being torn down — that is the crash
		// people saw right after using the code editor.
		try {
			saveView(true, false);
		} catch (Throwable ignored) {
		}
		super.onDestroy();
	}
	
	// ------------------------------------------------------------------ menu
	
	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		getMenuInflater().inflate(R.menu.editor_more_menu, menu);
		menu.add(Menu.NONE, MENU_FIND, 100, R.string.vc_find_replace);
		menu.add(Menu.NONE, MENU_JUMP, 101, R.string.vc_jump_line);
		menu.add(Menu.NONE, MENU_SETTINGS, 102, R.string.vc_editor_settings);
		menu.add(Menu.NONE, MENU_COPY, 103, R.string.vc_copy_xml);
		menu.add(Menu.NONE, MENU_SHARE, 104, R.string.vc_share_xml);
		menu.add(Menu.NONE, MENU_REVERT, 105, R.string.vc_revert);
		return true;
	}
	
	@Override
	public boolean onOptionsItemSelected(@NonNull MenuItem item) {
		int id = item.getItemId();
		if (id == R.id.action_format) {
			formatCode();
		} else if (id == R.id.action_undo_all) {
			editor.undo();
			updateStatus();
		} else if (id == R.id.action_redo_all) {
			editor.redo();
			updateStatus();
		} else if (id == R.id.action_layout_view) {
			layoutPreview();
		} else if (id == MENU_FIND) {
			setSearchVisible(searchPanel.getVisibility() != View.VISIBLE);
		} else if (id == MENU_JUMP) {
			showJumpDialog();
		} else if (id == MENU_SETTINGS) {
			showSettingsDialog();
		} else if (id == MENU_COPY) {
			copyXml();
		} else if (id == MENU_SHARE) {
			shareXml();
		} else if (id == MENU_REVERT) {
			confirmRevert();
		} else {
			return super.onOptionsItemSelected(item);
		}
		return true;
	}
	
	// ------------------------------------------------------------------ setup
	
	private void setupEditor() {
		editor.setTypefaceText(Typeface.MONOSPACE);
		editor.setColorScheme(new SchemeDarcula());
		editor.setTextSize(fontSize);
		editor.setEditable(true);
		editor.setTabWidth(4);
		editor.setHighlightCurrentLine(true);
		editor.setWordwrap(prefs.getBoolean(PREF_WORD_WRAP, false));
		editor.setLineNumberEnabled(prefs.getBoolean(PREF_LINE_NUMBERS, true));
		
		if (code != null && code.trim().length() > 0
		&& !code.startsWith("Failed") && !code.startsWith("Error")) {
			editor.setText(code);
		} else {
			editor.setText(DEFAULT_XML);
		}
		savedSnapshot = text();
		
		editor.subscribeEvent(ContentChangeEvent.class, new EventReceiver<ContentChangeEvent>() {
			@Override
			public void onReceive(@NonNull ContentChangeEvent event, @NonNull Unsubscribe unsubscribe) {
				updateStatus();
				updateUndoRedo();
				if (searchPanel.getVisibility() == View.VISIBLE) scheduleSearchCount();
			}
		});
		editor.subscribeEvent(SelectionChangeEvent.class, new EventReceiver<SelectionChangeEvent>() {
			@Override
			public void onReceive(@NonNull SelectionChangeEvent event, @NonNull Unsubscribe unsubscribe) {
				updateStatus();
			}
		});
		
		updateStatus();
		updateUndoRedo();
	}
	
	private void setupSearch() {
		searchEdit.addTextChangedListener(new TextWatcher() {
			@Override
			public void beforeTextChanged(CharSequence s, int start, int count, int after) {
			}
			
			@Override
			public void onTextChanged(CharSequence s, int start, int before, int count) {
			}
			
			@Override
			public void afterTextChanged(Editable s) {
				doSearch();
			}
		});
		searchEdit.setOnEditorActionListener(new TextView.OnEditorActionListener() {
			@Override
			public boolean onEditorAction(TextView v, int actionId, android.view.KeyEvent event) {
				gotoNextMatch();
				return true;
			}
		});
		findViewById(R.id.search_next).setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				gotoNextMatch();
			}
		});
		findViewById(R.id.search_prev).setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				gotoPreviousMatch();
			}
		});
		findViewById(R.id.replace_all).setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				replaceAllMatches();
			}
		});
	}
	
	private void setupActions() {
		undo.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				editor.undo();
				updateStatus();
				updateUndoRedo();
			}
		});
		redo.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				editor.redo();
				updateStatus();
				updateUndoRedo();
			}
		});
		save.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				saveAndNotify();
			}
		});
	}
	
	private void goBack() {
		if (searchPanel != null && searchPanel.getVisibility() == View.VISIBLE) {
			setSearchVisible(false);
			return;
		}
		if (!hasUnsavedChanges()) {
			finish();
			return;
		}
		new MaterialAlertDialogBuilder(this)
		.setTitle(R.string.vc_discard_title)
		.setMessage(R.string.vc_discard_msg)
		.setNegativeButton(R.string.vc_cancel, null)
		.setPositiveButton(R.string.vc_save, new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface d, int w) {
				if (saveAndNotify()) finish();
			}
		})
		.setNeutralButton(R.string.vc_discard, new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface d, int w) {
				finish();
			}
		})
		.show();
	}
	
	// ------------------------------------------------------------------ find & replace
	
	private void setSearchVisible(boolean visible) {
		if (searchPanel == null) return;
		WindowInsetsControllerCompat c = WindowCompat.getInsetsController(getWindow(), searchEdit);
		if (visible) {
			searchPanel.setVisibility(View.VISIBLE);
			searchEdit.requestFocus();
			c.show(WindowInsetsCompat.Type.ime());
			if (searchEdit.getText() != null && searchEdit.getText().length() > 0) doSearch();
		} else {
			c.hide(WindowInsetsCompat.Type.ime());
			searchPanel.setVisibility(View.GONE);
			searchCount.setVisibility(View.GONE);
			try {
				editor.getSearcher().stopSearch();
			} catch (Exception ignored) {
			}
		}
	}
	
	private void doSearch() {
		String query = searchEdit.getText() == null ? "" : searchEdit.getText().toString();
		if (query.length() == 0) {
			try {
				editor.getSearcher().stopSearch();
			} catch (Exception ignored) {
			}
			searchCount.setVisibility(View.GONE);
			return;
		}
		try {
			editor.getSearcher().search(query,
			new EditorSearcher.SearchOptions(EditorSearcher.SearchOptions.TYPE_NORMAL, true));
			scheduleSearchCount();
		} catch (Exception e) {
			searchCount.setVisibility(View.GONE);
		}
	}
	
	private void scheduleSearchCount() {
		if (root == null) return;
		root.removeCallbacks(countRunnable);
		root.postDelayed(countRunnable, SEARCH_DEBOUNCE_MS);
	}
	
	private final Runnable countRunnable = new Runnable() {
		@Override
		public void run() {
			updateSearchCount();
		}
	};
	
	private void updateSearchCount() {
		try {
			EditorSearcher s = editor.getSearcher();
			int total = s.getMatchedPositionCount();
			int index = s.getCurrentMatchedPositionIndex();
			if (total <= 0) {
				searchCount.setText(R.string.vc_no_matches);
			} else {
				searchCount.setText(getString(R.string.vc_matches, index + 1, total));
			}
			searchCount.setVisibility(View.VISIBLE);
		} catch (Exception e) {
			searchCount.setVisibility(View.GONE);
		}
	}
	
	private void gotoNextMatch() {
		try {
			editor.getSearcher().gotoNext();
			scheduleSearchCount();
		} catch (Exception ignored) {
		}
	}
	
	private void gotoPreviousMatch() {
		try {
			editor.getSearcher().gotoPrevious();
			scheduleSearchCount();
		} catch (Exception ignored) {
		}
	}
	
	private void replaceAllMatches() {
		String replacement = replaceEdit.getText() == null ? "" : replaceEdit.getText().toString();
		try {
			EditorSearcher s = editor.getSearcher();
			if (!s.hasQuery()) return;
			int before = s.getMatchedPositionCount();
			s.replaceAll(replacement);
			showMessage(getString(R.string.vc_replaced, before));
			updateStatus();
		} catch (Exception e) {
			showMessage(getString(R.string.vc_replace_all));
		}
	}
	
	// ------------------------------------------------------------------ dialogs
	
	private void showSettingsDialog() {
		View body = LayoutInflater.from(this).inflate(R.layout.view_code_editor_dialog_settings, null);
		final TextView fontValue = body.findViewById(R.id.font_value);
		final MaterialSwitch wrap = body.findViewById(R.id.switch_word_wrap);
		final MaterialSwitch gutter = body.findViewById(R.id.switch_line_numbers);
		final MaterialSwitch auto = body.findViewById(R.id.switch_autosave);
		if (fontValue == null || wrap == null || gutter == null || auto == null) {
			Log.e(TAG, "settings dialog layout incomplete");
			return;
		}
		
		fontValue.setText(getString(R.string.vc_font_value, fontSize));
		wrap.setChecked(prefs.getBoolean(PREF_WORD_WRAP, false));
		gutter.setChecked(prefs.getBoolean(PREF_LINE_NUMBERS, true));
		auto.setChecked(prefs.getBoolean(PREF_AUTOSAVE, false));
		
		body.findViewById(R.id.font_minus).setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				applyFontSize(fontSize - 1);
				fontValue.setText(getString(R.string.vc_font_value, fontSize));
			}
		});
		body.findViewById(R.id.font_plus).setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				applyFontSize(fontSize + 1);
				fontValue.setText(getString(R.string.vc_font_value, fontSize));
			}
		});
		wrap.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
			@Override
			public void onCheckedChanged(android.widget.CompoundButton b, boolean checked) {
				editor.setWordwrap(checked);
				prefs.edit().putBoolean(PREF_WORD_WRAP, checked).apply();
			}
		});
		gutter.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
			@Override
			public void onCheckedChanged(android.widget.CompoundButton b, boolean checked) {
				editor.setLineNumberEnabled(checked);
				prefs.edit().putBoolean(PREF_LINE_NUMBERS, checked).apply();
			}
		});
		auto.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
			@Override
			public void onCheckedChanged(android.widget.CompoundButton b, boolean checked) {
				prefs.edit().putBoolean(PREF_AUTOSAVE, checked).apply();
			}
		});
		
		new MaterialAlertDialogBuilder(this)
		.setTitle(R.string.vc_editor_settings)
		.setView(body)
		.setPositiveButton(R.string.vc_done, null)
		.show();
	}
	
	private void applyFontSize(int size) {
		fontSize = Math.max(FONT_MIN, Math.min(FONT_MAX, size));
		editor.setTextSize(fontSize);
		prefs.edit().putInt(PREF_FONT_SIZE, fontSize).apply();
	}
	
	private void showJumpDialog() {
		View body = LayoutInflater.from(this).inflate(R.layout.view_code_editor_dialog_input, null);
		final TextInputLayout til = body.findViewById(R.id.til_line);
		final TextInputEditText input = body.findViewById(R.id.et_line);
		if (input == null) {
			Log.e(TAG, "jump dialog layout incomplete");
			return;
		}
		final int maxLine = Math.max(1, editor == null ? 1 : editor.getLineCount());
		if (til != null) til.setHelperText(getString(R.string.vc_jump_helper, maxLine));
		
		new MaterialAlertDialogBuilder(this)
		.setTitle(R.string.vc_jump_line)
		.setView(body)
		.setNegativeButton(R.string.vc_cancel, null)
		.setPositiveButton(R.string.vc_jump, new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface d, int w) {
				String raw = input.getText() == null ? "" : input.getText().toString().trim();
				int line;
				try {
					line = Integer.parseInt(raw);
				} catch (Exception e) {
					showMessage(getString(R.string.vc_jump_error, maxLine));
					return;
				}
				if (line < 1 || line > maxLine) {
					showMessage(getString(R.string.vc_jump_error, maxLine));
					return;
				}
				editor.jumpToLine(line - 1);
				updateStatus();
			}
		})
		.show();
	}
	
	private void confirmRevert() {
		if (!hasUnsavedChanges()) return;
		new MaterialAlertDialogBuilder(this)
		.setTitle(R.string.vc_revert_title)
		.setMessage(R.string.vc_revert_msg)
		.setNegativeButton(R.string.vc_cancel, null)
		.setPositiveButton(R.string.vc_revert, new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface d, int w) {
				editor.setText(savedSnapshot);
				updateStatus();
				updateUndoRedo();
				showMessage(getString(R.string.vc_reverted));
			}
		})
		.show();
	}
	
	// ------------------------------------------------------------------ data flow
	
	private boolean saveAndNotify() {
		if (!saveView(false)) return false;
		savedSnapshot = text();
		updateStatus();
		updateUndoRedo();
		try {
			showMessage(StringResourceManager.a().a((Context) this, R.string.ui_saved_canvas_updated));
		} catch (Throwable t) {
			showMessage("Saved");
		}
		return true;
	}
	
	private boolean saveView(boolean quiet) {
		return saveView(quiet, true);
	}
	
	/**
	 * @param broadcast false = only persist (autosave / onDestroy). Sending ACTION_XML_SYNC while
	 *                  the ViewBuilder is not attached made its receiver call requireContext()
	 *                  and die.
	 */
	private boolean saveView(boolean quiet, boolean broadcast) {
		String xml = text();
		if (xml == null) xml = "";
		xml = xml.trim();
		
		if (xml.length() == 0) {
			if (!quiet) {
				try {
					showMessage(StringResourceManager.a().a((Context) this, R.string.ui_xml_content_is_empty));
				} catch (Throwable t) {
					showMessage("XML is empty");
				}
			}
			return false;
		}
		
		if (!isValidXml(xml)) {
			if (!quiet) {
				try {
					showMessage(StringResourceManager.a().a((Context) this,
					R.string.ui_invalid_xml_format_please_check_the));
				} catch (Throwable t) {
					showMessage("Invalid XML");
				}
			}
			return false;
		}
		
		if (scId == null || scId.trim().length() == 0) {
			if (!quiet) {
				try {
					showMessage(StringResourceManager.a().a((Context) this, R.string.ui_missing_project_id_sc_id));
				} catch (Throwable t) {
					showMessage("Missing project id");
				}
			}
			return false;
		}
		
		try {
			// layout name without .xml
			String name = layoutName != null ? layoutName : DEFAULT_LAYOUT;
			if (name.endsWith(XML_EXT)) {
				name = name.substring(0, name.length() - XML_EXT.length());
			}
			
			// existing LayoutStorage API
			String projectDataDir = com.nexusteam.internal.fe.d(scId);
			LayoutStorage.save(
			new java.io.File(projectDataDir),
			name,
			xml,
			null);
			
			// parse for broadcast only (optional)
			try {
				ArrayList<ViewBean> beans = XmlLayoutLoader.parse(xml);
				// complex.vb_data mat use karo — field exist nahi karta
			} catch (Throwable ignored) {
			}
			
			// ViewBuilderFragmentActivity receiver: ACTION_XML_SYNC + "xml" + "layoutName"
			if (broadcast && !isFinishing() && !isDestroyed()) {
				try {
					Intent sync = new Intent(ACTION_XML_SYNC);
					sync.putExtra("sc_id", scId);
					sync.putExtra("layoutName", name);
					sync.putExtra("xml", xml);
					LocalBroadcastManager.getInstance(this).sendBroadcast(sync);
				} catch (Throwable t) {
					Log.e(TAG, "xml sync broadcast failed", t);
				}
			}
			
			return true;
		} catch (Exception e) {
			if (!quiet) {
				try {
					showMessage(StringResourceManager.a().a((Context) this, R.string.ui_save_error, e.getMessage()));
				} catch (Throwable t) {
					showMessage("Save failed: " + e.getMessage());
				}
			}
			return false;
		}
	}
	
	
	/**
	 * Real XML validation.
	 *
	 * <p>Uses Android's own pull parser (the same one the platform uses to inflate layouts)
	 * with namespace processing OFF, so {@code app:}, {@code tools:} and any other prefix is
	 * accepted even when the snippet has no xmlns declaration. Namespace-aware DOM parsing
	 * used to reject perfectly valid layout code.</p>
	 *
	 * <p>Falls back to a tolerant DOM parse only if the pull parser is unavailable.</p>
	 */
	private static boolean isValidXml(String xml) {
		if (xml == null) return false;
		String text = xml.trim();
		if (text.length() == 0) return false;
		// strip a BOM / leading whitespace, then require a tag
		if (text.charAt(0) == '\uFEFF') text = text.substring(1).trim();
		if (text.length() == 0 || text.charAt(0) != '<') return false;

		// 1) platform pull parser — tolerant, fast, no external library
		try {
			org.xmlpull.v1.XmlPullParser parser = android.util.Xml.newPullParser();
			parser.setFeature(org.xmlpull.v1.XmlPullParser.FEATURE_PROCESS_NAMESPACES, false);
			parser.setInput(new java.io.StringReader(text));
			int event = parser.getEventType();
			boolean sawStartTag = false;
			int guard = 0;
			while (event != org.xmlpull.v1.XmlPullParser.END_DOCUMENT && guard++ < 2000000) {
				if (event == org.xmlpull.v1.XmlPullParser.START_TAG) sawStartTag = true;
				event = parser.next();
			}
			if (sawStartTag) return true;
		} catch (Throwable ignored) {
		}

		// 2) tolerant DOM fallback (namespaces off, no external DTD)
		try {
			DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
			f.setNamespaceAware(false);
			f.setValidating(false);
			f.setExpandEntityReferences(false);
			try {
				f.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
			} catch (Throwable ignored) {
			}
			DocumentBuilder b = f.newDocumentBuilder();
			b.setErrorHandler(null);
			Document doc = b.parse(new InputSource(new StringReader(text)));
			return doc != null && doc.getDocumentElement() != null;
		} catch (Throwable ignored) {
		}
		return false;
	}
	
	// ------------------------------------------------------------------ actions
	
	private void formatCode() {
		String before = text();
		try {
			String formatted = formatXml(before);
			if (formatted != null && formatted.trim().length() > 0) {
				editor.setText(formatted);
				try {
					showMessage(StringResourceManager.a().a((Context) this, R.string.ui_code_formatted));
				} catch (Throwable t) {
					showMessage("Formatted");
				}
			} else {
				try {
					showMessage(StringResourceManager.a().a((Context) this, R.string.ui_formatting_error, ""));
				} catch (Throwable t) {
					showMessage("Format failed");
				}
			}
		} catch (Exception e) {
			try {
				showMessage(StringResourceManager.a().a((Context) this, R.string.ui_formatting_error, e.getMessage()));
			} catch (Throwable t) {
				showMessage("Format failed");
			}
		}
		updateStatus();
		updateUndoRedo();
	}
	
	
	private static String formatXml(String xml) {
		StringBuilder sb = new StringBuilder();
		int depth = 0;
		String[] parts = xml.split(">");
		for (int i = 0; i < parts.length; i++) {
			String p = parts[i].trim();
			if (p.length() == 0) continue;
			if (i < parts.length - 1) p = p + ">";
			if (p.startsWith("</")) depth = Math.max(0, depth - 1);
			for (int k = 0; k < depth; k++) sb.append("    ");
			sb.append(p).append("\n");
			if (p.startsWith("<") && !p.startsWith("</") && !p.startsWith("<?")
			&& !p.startsWith("<!") && !p.endsWith("/>")) {
				depth++;
			}
		}
		return sb.toString();
	}
	
	private void copyXml() {
		try {
			ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
			if (cm == null) throw new IllegalStateException("no clipboard");
			cm.setPrimaryClip(ClipData.newPlainText(displayName(), text()));
			showMessage(getString(R.string.vc_copied));
		} catch (Exception e) {
			showMessage(getString(R.string.vc_copy_failed));
		}
	}
	
	private void shareXml() {
		try {
			Intent send = new Intent(Intent.ACTION_SEND);
			send.setType("text/plain");
			send.putExtra(Intent.EXTRA_SUBJECT, displayName());
			send.putExtra(Intent.EXTRA_TEXT, text());
			startActivity(Intent.createChooser(send, getString(R.string.vc_share_title)));
		} catch (Exception e) {
			showMessage(getString(R.string.vc_share_failed));
		}
	}
	
	private void layoutPreview() {
		try {
			String xml = text();
			Class<?> c = Class.forName("com.besome.blacklogics.editor.layout.LayoutPreviewActivity");
			Intent i = new Intent(this, c);
			i.putExtra("xml", xml);
			i.putExtra("sc_id", scId);
			i.putExtra("layout_name", layoutName);
			startActivity(i);
		} catch (Exception e) {
			showMessage(getString(R.string.vc_preview_unavailable));
		}
	}
	
	// ------------------------------------------------------------------ helpers
	
	/** Editor text, never null (a null Editable used to NPE the status bar / autosave). */
	private String text() {
		try {
			CharSequence cs = editor == null ? null : editor.getText();
			return cs == null ? "" : cs.toString();
		} catch (Throwable t) {
			return "";
		}
	}
	
	private void updateStatus() {
		if (status == null || editor == null) return;
		String body = text();
		int lines = 1;
		for (int i = 0; i < body.length(); i++) {
			if (body.charAt(i) == '\n') lines++;
		}
		int line = 1;
		int column = 1;
		try {
			line = editor.getCursor().getLeftLine() + 1;
			column = editor.getCursor().getLeftColumn() + 1;
		} catch (Exception ignored) {
		}
		StringBuilder sb = new StringBuilder();
		sb.append(getString(R.string.vc_status_line, line, column));
		sb.append(" · ");
		sb.append(getString(R.string.vc_status_counts, lines, body.length()));
		if (hasUnsavedChanges()) {
			sb.append(" · ");
			sb.append(getString(R.string.vc_unsaved));
		}
		status.setText(sb.toString());
	}
	
	private void updateUndoRedo() {
		if (undo == null || redo == null || editor == null) return;
		try {
			undo.setEnabled(editor.canUndo());
			redo.setEnabled(editor.canRedo());
		} catch (Exception ignored) {
		}
	}
	
	private boolean hasUnsavedChanges() {
		if (editor == null) return false;
		return !savedSnapshot.equals(text());
	}
	
	private String displayName() {
		String base = layoutName == null ? DEFAULT_LAYOUT : layoutName;
		if (base.endsWith(XML_EXT)) return base;
		return base + XML_EXT;
	}
	
	private void showMessage(String message) {
		if (message == null) return;
		if (isFinishing() || isDestroyed() || root == null) return;
		Snackbar.make(root, message, Snackbar.LENGTH_SHORT).show();
	}
}
