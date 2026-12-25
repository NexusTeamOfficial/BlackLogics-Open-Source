package com.nexusteam.sdk.code;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.ArrayAdapter;
import android.widget.CompoundButton;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.color.DynamicColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.slider.Slider;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import com.nexusteam.blacklogics.R;
import com.nexusteam.blacklogics.lib.language.LanguageManager;
import com.nexusteam.blacklogics.utils.BlackLogicsUtil;
import com.nexusteam.blacklogics.utils.FileUtil;
import com.nexusteam.internal.StringResourceManager;
import com.nexusteam.sdk.jbk.code.CodeEditorColorSchemes;
import com.nexusteam.sdk.jbk.code.CodeEditorLanguages;

import io.github.rosemoe.sora.event.ContentChangeEvent;
import io.github.rosemoe.sora.event.EventReceiver;
import io.github.rosemoe.sora.event.PublishSearchResultEvent;
import io.github.rosemoe.sora.event.SelectionChangeEvent;
import io.github.rosemoe.sora.event.Unsubscribe;
import io.github.rosemoe.sora.langs.java.JavaLanguage;
import io.github.rosemoe.sora.langs.textmate.TextMateColorScheme;
import io.github.rosemoe.sora.text.Content;
import io.github.rosemoe.sora.text.Cursor;
import io.github.rosemoe.sora.widget.CodeEditor;
import io.github.rosemoe.sora.widget.EditorSearcher;
import io.github.rosemoe.sora.widget.component.EditorAutoCompletion;
import io.github.rosemoe.sora.widget.schemes.EditorColorScheme;
import io.github.rosemoe.sora.widget.schemes.SchemeDarcula;
import io.github.rosemoe.sora.widget.schemes.SchemeEclipse;
import io.github.rosemoe.sora.widget.schemes.SchemeGitHub;
import io.github.rosemoe.sora.widget.schemes.SchemeNotepadXX;
import io.github.rosemoe.sora.widget.schemes.SchemeVS2019;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

/**
* Material 3 source editor built on sora-editor 0.23.7.
*
* Intent extras (unchanged):
*   "title"    file name shown in the toolbar (its extension also selects the language)
*   "content"  absolute path of the file to edit
*   "java"     present for Java sources (kept for callers; language is taken from the title first)
*   "xml"      present for XML sources
*   "disableHeader"  omit the XML declaration when pretty printing
*
* Result: RESULT_OK with extra "content" (path) after a save, exactly as before.
*
* Theme: @style/Theme.AppCompatManager (Material 3 DayNight, NoActionBar).
* Pure Java 7: no lambdas, no method references.
*/
public class SrcCodeEditor extends AppCompatActivity {
	
	public static SharedPreferences pref;
	
	private static final boolean USE_DYNAMIC_COLORS = true;
	
	private static final int K_TEXT = 0;
	private static final int K_JAVA = 1;
	private static final int K_KOTLIN = 2;
	private static final int K_XML = 3;
	
	private static final int THEME_AUTO = 6;
	private static final int WS_FLAGS = CodeEditor.FLAG_DRAW_WHITESPACE_LEADING
	| CodeEditor.FLAG_DRAW_WHITESPACE_INNER
	| CodeEditor.FLAG_DRAW_WHITESPACE_TRAILING;
	
	private static final int DIRTY_CHECK_DELAY_MS = 300;
	private static final int LARGE_FILE_CHARS = 2000000;
	
	private static final String[] SYMBOLS = {
		"Tab", "{", "}", "(", ")", "[", "]", ";", "\"", "'", "<", ">", "=", "+", "-", "*",
		"/", "\\", "&", "|", "!", "?", ":", ",", ".", "_", "#", "@", "$", "%", "^", "~", "`"};
	
	// ------------------------------------------------------------------ static helpers (used by other classes)
	
	public static void loadCESettings(Context c, CodeEditor ed, String prefix) {
		pref = c.getSharedPreferences("hsce", Activity.MODE_PRIVATE);
		
		int text_size = pref.getInt(prefix + "_ts", 12);
		int theme = pref.getInt(prefix + "_theme", 3);
		boolean word_wrap = pref.getBoolean(prefix + "_ww", false);
		boolean auto_c = pref.getBoolean(prefix + "_ac", true);
		boolean auto_complete_symbol_pairs = pref.getBoolean(prefix + "_acsp", true);
		boolean line_numbers = pref.getBoolean(prefix + "_ln", true);
		boolean whitespace = pref.getBoolean(prefix + "_ws", false);
		
		selectTheme(ed, theme, c);
		
		ed.setTextSize(text_size);
		ed.setWordwrap(word_wrap);
		ed.getProps().symbolPairAutoCompletion = auto_complete_symbol_pairs;
		ed.getComponent(EditorAutoCompletion.class).setEnabled(auto_c);
		ed.setLineNumberEnabled(line_numbers);
		ed.setNonPrintablePaintingFlags(whitespace ? WS_FLAGS : 0);
	}
	
	/** 0 Default, 1 GitHub, 2 Eclipse, 3 Dracula, 4 VS2019, 5 NotepadXX, 6 Auto (light/dark). */
	public static void selectTheme(CodeEditor ed, int which, Context context) {
		if (which == THEME_AUTO) {
			boolean night = (context.getResources().getConfiguration().uiMode
			& Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
			which = night ? 3 : 1;
		}
		
		EditorColorScheme scheme;
		
		if (ed.getColorScheme() instanceof TextMateColorScheme) {
			switch (which) {
				case 1:
				scheme = CodeEditorColorSchemes.getGitHubScheme(context);
				break;
				
				case 3:
				default:
				scheme = CodeEditorColorSchemes.getDraculaScheme(context);
			}
		} else {
			switch (which) {
				default:
				case 0:
				scheme = new EditorColorScheme();
				break;
				
				case 1:
				scheme = new SchemeGitHub();
				break;
				
				case 2:
				scheme = new SchemeEclipse();
				break;
				
				case 3:
				scheme = new SchemeDarcula();
				break;
				
				case 4:
				scheme = new SchemeVS2019();
				break;
				
				case 5:
				scheme = new SchemeNotepadXX();
				break;
			}
		}
		
		ed.setColorScheme(scheme);
	}
	
	public static String prettifyXml(String xml, int indentAmount, Intent extras) {
		try {
			Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(
			new InputSource(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8))));
			
			document.normalize();
			XPath xPath = XPathFactory.newInstance().newXPath();
			NodeList nodeList = (NodeList)
			xPath.evaluate(
			"//text()[normalize-space()='']",
			document,
			XPathConstants.NODESET
			);
			
			for (int i = 0; i < nodeList.getLength(); ++i) {
				Node node = nodeList.item(i);
				node.getParentNode().removeChild(node);
			}
			
			TransformerFactory transformerFactory = TransformerFactory.newInstance();
			Transformer transformer = transformerFactory.newTransformer();
			
			transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
			transformer.setOutputProperty(OutputKeys.INDENT, "yes");
			transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", String.valueOf(indentAmount));
			transformer.setOutputProperty(OutputKeys.INDENT, "yes");
			
			if (extras.hasExtra("disableHeader"))
			transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
			
			StringWriter stringWriter = new StringWriter();
			transformer.transform(new DOMSource(document), new StreamResult(stringWriter));
			return stringWriter.toString();
			
		} catch (Exception e) {
			return null;
		}
	}
	
	public static void a(StringBuilder code, int tabAmount) {
		for (int i = 0; i < tabAmount; ++i) {
			code.append('\t');
		}
	}
	
	public static String paste(Activity act) {
		ClipboardManager clipboard =
		(ClipboardManager) act.getSystemService(Context.CLIPBOARD_SERVICE);
		
		if (clipboard.hasPrimaryClip()) {
			ClipDescription desc = clipboard.getPrimaryClipDescription();
			ClipData data = clipboard.getPrimaryClip();
			
			if (data != null && desc != null
			&& desc.hasMimeType(ClipDescription.MIMETYPE_TEXT_PLAIN)) {
				return String.valueOf(data.getItemAt(0).getText());
			}
		}
		
		return "";
	}
	
	// ------------------------------------------------------------------ state
	
	private final Handler handler = new Handler(Looper.getMainLooper());
	
	private View root;
	private AppBarLayout appBar;
	private MaterialToolbar toolbar;
	private CodeEditor editor;
	private HorizontalScrollView symbolScroll;
	private LinearLayout symbolBar;
	private TextView statusLeft;
	private TextView statusRight;
	
	private View searchPanel;
	private TextInputLayout findLayout;
	private TextInputEditText findEdit;
	private TextInputEditText replaceEdit;
	private View replaceRow;
	private TextView matchCount;
	private MaterialButton btnToggleReplace;
	private MaterialButton btnReplace;
	private MaterialButton btnReplaceAll;
	private Chip chipCase;
	private Chip chipWord;
	private Chip chipRegex;
	
	private MenuItem undoItem;
	private MenuItem redoItem;
	
	private String title = "";
	private String contentPath;
	private String beforeContent = "";
	private int kind = K_TEXT;
	private boolean dirty;
	private boolean pendingJump;
	
	private final Runnable dirtyCheck = new Runnable() {
		@Override
		public void run() {
			boolean d = computeDirty();
			if (d != dirty) {
				dirty = d;
				updateTitle();
			}
		}
	};
	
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
	public void onCreate(Bundle savedInstanceState) {
		if (USE_DYNAMIC_COLORS) com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
		super.onCreate(savedInstanceState);
		
		getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
		WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
		boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
		== Configuration.UI_MODE_NIGHT_YES;
		WindowInsetsControllerCompat bars =
		WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
		bars.setAppearanceLightStatusBars(!night);
		bars.setAppearanceLightNavigationBars(!night);
		
		setContentView(R.layout.src_code_editor);
		
		bindViews();
		setSupportActionBar(toolbar);
		toolbar.setNavigationOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				handleBack();
			}
		});
		
		ViewCompat.setOnApplyWindowInsetsListener(root, new OnApplyWindowInsetsListener() {
			@NonNull
			@Override
			public WindowInsetsCompat onApplyWindowInsets(@NonNull View v,
			@NonNull WindowInsetsCompat insets) {
				Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars()
				| WindowInsetsCompat.Type.displayCutout());
				Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
				appBar.setPadding(0, sb.top, 0, 0);
				root.setPadding(sb.left, 0, sb.right, Math.max(sb.bottom, ime.bottom));
				return insets;
			}
		});
		
		loadFile();
		setupEditor();
		buildSymbolBar();
		setupSearchPanel();
		
		getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
			@Override
			public void handleOnBackPressed() {
				handleBack();
			}
		});
		
		updateTitle();
		updateStatus();
	}
	
	private void bindViews() {
		root = findViewById(R.id.root);
		appBar = findViewById(R.id.app_bar);
		toolbar = findViewById(R.id.toolbar);
		editor = findViewById(R.id.editor);
		symbolScroll = findViewById(R.id.symbol_scroll);
		symbolBar = findViewById(R.id.symbol_bar);
		statusLeft = findViewById(R.id.status_left);
		statusRight = findViewById(R.id.status_right);
		
		searchPanel = findViewById(R.id.search_panel);
		findLayout = findViewById(R.id.find_layout);
		findEdit = findViewById(R.id.find_edit);
		replaceEdit = findViewById(R.id.replace_edit);
		replaceRow = findViewById(R.id.replace_row);
		matchCount = findViewById(R.id.match_count);
		btnToggleReplace = findViewById(R.id.btn_toggle_replace);
		btnReplace = findViewById(R.id.btn_replace);
		btnReplaceAll = findViewById(R.id.btn_replace_all);
		chipCase = findViewById(R.id.chip_case);
		chipWord = findViewById(R.id.chip_word);
		chipRegex = findViewById(R.id.chip_regex);
	}
	
	private void loadFile() {
		contentPath = getIntent().getStringExtra("content");
		title = getIntent().getStringExtra("title");
		if (title == null) title = contentPath == null ? "" : new File(contentPath).getName();
		setTitle(title);
		
		String lower = title.toLowerCase(java.util.Locale.ROOT);
		if (lower.endsWith(".java")) kind = K_JAVA;
		else if (lower.endsWith(".kt")) kind = K_KOTLIN;
		else if (lower.endsWith(".xml")) kind = K_XML;
		else if (getIntent().hasExtra("xml")) kind = K_XML;
		else kind = K_TEXT;
		
		beforeContent = FileUtil.readFile(contentPath);
		if (beforeContent == null) beforeContent = "";
	}
	
	private void setupEditor() {
		editor.setTypefaceText(Typeface.MONOSPACE);
		editor.setText(beforeContent);
		
		if (kind == K_JAVA) {
			editor.setEditorLanguage(new JavaLanguage());
		} else if (kind == K_KOTLIN) {
			editor.setEditorLanguage(
			CodeEditorLanguages.getKotlinLanguage(getApplicationContext()));
			editor.setColorScheme(CodeEditorColorSchemes.getDraculaScheme(getApplicationContext()));
		} else if (kind == K_XML) {
			editor.setEditorLanguage(CodeEditorLanguages.getXmlLanguage(getApplicationContext()));
			editor.setColorScheme(CodeEditorColorSchemes.getDraculaScheme(getApplicationContext()));
		}
		
		loadCESettings(this, editor, "act");
		symbolScroll.setVisibility(pref.getBoolean("act_sb", true) ? View.VISIBLE : View.GONE);
		
		editor.subscribeEvent(ContentChangeEvent.class, new EventReceiver<ContentChangeEvent>() {
			@Override
			public void onReceive(@NonNull ContentChangeEvent event, @NonNull Unsubscribe unsubscribe) {
				handleEditorChanged();
			}
		});
		editor.subscribeEvent(SelectionChangeEvent.class, new EventReceiver<SelectionChangeEvent>() {
			@Override
			public void onReceive(@NonNull SelectionChangeEvent event, @NonNull Unsubscribe unsubscribe) {
				updateStatus();
			}
		});
		editor.subscribeEvent(PublishSearchResultEvent.class, new EventReceiver<PublishSearchResultEvent>() {
			@Override
			public void onReceive(@NonNull PublishSearchResultEvent event, @NonNull Unsubscribe unsubscribe) {
				handler.post(new Runnable() {
					@Override
					public void run() {
						onSearchResultPublished();
					}
				});
			}
		});
	}
	
	@Override
	public void onStop() {
		super.onStop();
		
		if (pref != null) {
			float scaledDensity = getResources().getDisplayMetrics().scaledDensity;
			pref.edit().putInt("act_ts", (int) (editor.getTextSizePx() / scaledDensity)).apply();
		}
	}
	
	@Override
	protected void onDestroy() {
		handler.removeCallbacksAndMessages(null);
		editor.release();
		super.onDestroy();
	}
	
	// ------------------------------------------------------------------ toolbar / status
	
	private String languageLabel() {
		switch (kind) {
			case K_JAVA:
			return getString(R.string.ce_lang_java);
			case K_KOTLIN:
			return getString(R.string.ce_lang_kotlin);
			case K_XML:
			return getString(R.string.ce_lang_xml);
			default:
			return getString(R.string.ce_lang_text);
		}
	}
	
	private void updateTitle() {
		ActionBar ab = getSupportActionBar();
		if (ab == null) return;
		ab.setTitle(dirty ? title + " \u25CF" : title);
		ab.setSubtitle(languageLabel());
	}
	
	private void updateStatus() {
		Cursor c = editor.getCursor();
		StringBuilder left = new StringBuilder();
		left.append(getString(R.string.ce_status_pos, c.getLeftLine() + 1, c.getLeftColumn() + 1));
		if (c.isSelected()) {
			left.append(" \u00B7 ").append(getString(R.string.ce_status_selected, c.getRight() - c.getLeft()));
		}
		statusLeft.setText(left.toString());
		statusRight.setText(getString(R.string.ce_status_lines, editor.getText().getLineCount())
		+ " \u00B7 UTF-8");
	}
	
	private void handleEditorChanged() {
		updateUndoRedo();
		updateStatus();
		handler.removeCallbacks(dirtyCheck);
		handler.postDelayed(dirtyCheck, DIRTY_CHECK_DELAY_MS);
	}
	
	private boolean computeDirty() {
		Content text = editor.getText();
		if (text.length() > LARGE_FILE_CHARS) return editor.canUndo();
		return !text.toString().equals(beforeContent);
	}
	
	private void updateUndoRedo() {
		if (editor == null) return;
		setItemEnabled(undoItem, editor.canUndo());
		setItemEnabled(redoItem, editor.canRedo());
	}
	
	private void setItemEnabled(MenuItem item, boolean enabled) {
		if (item == null) return;
		item.setEnabled(enabled);
		Drawable d = item.getIcon();
		if (d != null) {
			d = d.mutate();
			d.setAlpha(enabled ? 255 : 90);
		}
	}
	
	// ------------------------------------------------------------------ menu
	
	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		getMenuInflater().inflate(R.menu.src_code_editor_menu, menu);
		undoItem = menu.findItem(R.id.ce_action_undo);
		redoItem = menu.findItem(R.id.ce_action_redo);
		updateUndoRedo();
		return true;
	}
	
	@Override
	public boolean onPrepareOptionsMenu(Menu menu) {
		MenuItem ro = menu.findItem(R.id.ce_action_readonly);
		if (ro != null) ro.setChecked(!editor.isEditable());
		updateUndoRedo();
		return super.onPrepareOptionsMenu(menu);
	}
	
	@Override
	public boolean onOptionsItemSelected(@NonNull MenuItem item) {
		int id = item.getItemId();
		if (id == R.id.ce_action_undo) {
			editor.undo();
		} else if (id == R.id.ce_action_redo) {
			editor.redo();
		} else if (id == R.id.ce_action_save) {
			save();
		} else if (id == R.id.ce_action_save_keep) {
			saveKeepEditing();
		} else if (id == R.id.ce_action_find) {
			openSearch();
		} else if (id == R.id.ce_action_goto) {
			showGotoDialog();
		} else if (id == R.id.ce_action_format) {
			formatCode();
		} else if (id == R.id.ce_action_readonly) {
			setReadOnly(editor.isEditable());
		} else if (id == R.id.ce_action_settings) {
			showSettingsDialog();
		} else {
			return super.onOptionsItemSelected(item);
		}
		return true;
	}
	
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		if (event.isCtrlPressed()) {
			if (keyCode == KeyEvent.KEYCODE_S) {
				saveKeepEditing();
				return true;
			}
			if (keyCode == KeyEvent.KEYCODE_F) {
				openSearch();
				return true;
			}
			if (keyCode == KeyEvent.KEYCODE_G) {
				showGotoDialog();
				return true;
			}
		}
		return super.onKeyDown(keyCode, event);
	}
	
	private void setReadOnly(boolean readOnly) {
		editor.setEditable(!readOnly);
		btnReplace.setEnabled(!readOnly);
		btnReplaceAll.setEnabled(!readOnly);
		snack(getString(readOnly ? R.string.ce_readonly_on : R.string.ce_readonly_off));
	}
	
	// ------------------------------------------------------------------ save / back
	
	private void writeToDisk() {
		beforeContent = editor.getText().toString();
		FileUtil.writeFile(contentPath, beforeContent);
		dirty = false;
		updateTitle();
	}
	
	/** Original behaviour: save, report the path to the caller and close. */
	public void save() {
		writeToDisk();
		BlackLogicsUtil.toast(StringResourceManager.a().a((Context) this, R.string.ui_saved));
		// Return path so LogicEditor can commit value + re-open free-text dialog
		Intent result = new Intent();
		result.putExtra("content", contentPath);
		setResult(RESULT_OK, result);
		finish(); // immediately return to LogicEditor
	}
	
	private void saveKeepEditing() {
		writeToDisk();
		Intent result = new Intent();
		result.putExtra("content", contentPath);
		setResult(RESULT_OK, result);
		snack(getString(R.string.ce_saved));
	}
	
	private void handleBack() {
		if (searchPanel.getVisibility() == View.VISIBLE) {
			closeSearch();
			return;
		}
		if (!computeDirty()) {
			finish();
			return;
		}
		new MaterialAlertDialogBuilder(this)
		.setTitle(R.string.ce_unsaved_title)
		.setMessage(R.string.ce_unsaved_msg)
		.setNegativeButton(R.string.ce_cancel, null)
		.setNeutralButton(R.string.ce_discard, new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface d, int w) {
				finish();
			}
		})
		.setPositiveButton(R.string.ce_save, new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface d, int w) {
				save();
			}
		})
		.show();
	}
	
	// ------------------------------------------------------------------ symbol bar
	
	private void buildSymbolBar() {
		for (int i = 0; i < SYMBOLS.length; i++) {
			final String label = SYMBOLS[i];
			final String insert = "Tab".equals(label) ? "    " : label;
			MaterialButton b = new MaterialButton(this, null, android.R.attr.borderlessButtonStyle);
			b.setText(label);
			b.setAllCaps(false);
			b.setMinWidth(0);
			b.setMinimumWidth(dp(40));
			b.setInsetTop(0);
			b.setInsetBottom(0);
			b.setPadding(dp(10), 0, dp(10), 0);
			// keep the keyboard and the caret in the editor
			b.setFocusable(false);
			b.setFocusableInTouchMode(false);
			b.setOnClickListener(new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					if (!editor.isEditable()) return;
					editor.insertText(insert, insert.length());
				}
			});
			symbolBar.addView(b, new LinearLayout.LayoutParams(
			LinearLayout.LayoutParams.WRAP_CONTENT, dp(40)));
		}
	}
	
	// ------------------------------------------------------------------ find & replace
	
	private void setupSearchPanel() {
		findEdit.addTextChangedListener(new TextWatcher() {
			@Override
			public void beforeTextChanged(CharSequence s, int a, int b, int c) {
			}
			
			@Override
			public void onTextChanged(CharSequence s, int a, int b, int c) {
			}
			
			@Override
			public void afterTextChanged(Editable s) {
				runSearch(true);
			}
		});
		findEdit.setOnEditorActionListener(new TextView.OnEditorActionListener() {
			@Override
			public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
				if (actionId == EditorInfo.IME_ACTION_SEARCH) {
					gotoMatch(true);
					return true;
				}
				return false;
			}
		});
		
		View.OnClickListener optionClick = new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				// whole word and regex exclude each other
				if (v == chipRegex && chipRegex.isChecked()) chipWord.setChecked(false);
				if (v == chipWord && chipWord.isChecked()) chipRegex.setChecked(false);
				runSearch(true);
			}
		};
		chipCase.setOnClickListener(optionClick);
		chipWord.setOnClickListener(optionClick);
		chipRegex.setOnClickListener(optionClick);
		
		findViewById(R.id.btn_next).setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				gotoMatch(true);
			}
		});
		findViewById(R.id.btn_prev).setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				gotoMatch(false);
			}
		});
		findViewById(R.id.btn_close_search).setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				closeSearch();
			}
		});
		btnToggleReplace.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				boolean show = replaceRow.getVisibility() != View.VISIBLE;
				replaceRow.setVisibility(show ? View.VISIBLE : View.GONE);
				btnToggleReplace.setIconResource(show ? R.drawable.ic_ed_up : R.drawable.ic_ed_down);
			}
		});
		btnReplace.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				EditorSearcher s = editor.getSearcher();
				if (!s.hasQuery() || !editor.isEditable()) return;
				s.replaceThis(String.valueOf(replaceEdit.getText()));
				handler.postDelayed(new Runnable() {
					@Override
					public void run() {
						onSearchResultPublished();
					}
				}, 150);
			}
		});
		btnReplaceAll.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				EditorSearcher s = editor.getSearcher();
				if (!s.hasQuery() || !editor.isEditable()) return;
				s.replaceAll(String.valueOf(replaceEdit.getText()), new Runnable() {
					@Override
					public void run() {
						runOnUiThread(new Runnable() {
							@Override
							public void run() {
								snack(getString(R.string.ce_replaced_all));
							}
						});
					}
				});
			}
		});
	}
	
	private void openSearch() {
		searchPanel.setVisibility(View.VISIBLE);
		Cursor c = editor.getCursor();
		if (c.isSelected() && c.getRight() - c.getLeft() <= 200) {
			String sel = editor.getText().subSequence(c.getLeft(), c.getRight()).toString();
			if (sel.indexOf('\n') < 0 && sel.length() > 0) findEdit.setText(sel);
		}
		findEdit.requestFocus();
		findEdit.selectAll();
		WindowCompat.getInsetsController(getWindow(), findEdit).show(WindowInsetsCompat.Type.ime());
		runSearch(true);
	}
	
	private void closeSearch() {
		searchPanel.setVisibility(View.GONE);
		editor.getSearcher().stopSearch();
		matchCount.setText("");
		findLayout.setError(null);
		editor.requestFocus();
	}
	
	private void runSearch(boolean jump) {
		if (searchPanel.getVisibility() != View.VISIBLE) return;
		EditorSearcher searcher = editor.getSearcher();
		String q = String.valueOf(findEdit.getText());
		findLayout.setError(null);
		if (q.length() == 0) {
			searcher.stopSearch();
			matchCount.setText("");
			return;
		}
		int type = chipRegex.isChecked() ? EditorSearcher.SearchOptions.TYPE_REGULAR_EXPRESSION
		: (chipWord.isChecked() ? EditorSearcher.SearchOptions.TYPE_WHOLE_WORD
		: EditorSearcher.SearchOptions.TYPE_NORMAL);
		try {
			pendingJump = jump;
			searcher.search(q, new EditorSearcher.SearchOptions(type, !chipCase.isChecked()));
		} catch (IllegalArgumentException e) {   // also covers an invalid regular expression
			pendingJump = false;
			searcher.stopSearch();
			matchCount.setText("");
			findLayout.setError(getString(R.string.ce_invalid_regex));
		}
	}
	
	private void gotoMatch(boolean next) {
		EditorSearcher s = editor.getSearcher();
		if (!s.hasQuery()) return;
		if (next) s.gotoNext();
		else s.gotoPrevious();
		updateMatchLabel();
	}
	
	private void onSearchResultPublished() {
		EditorSearcher s = editor.getSearcher();
		if (!s.hasQuery()) {
			matchCount.setText("");
			return;
		}
		if (pendingJump && s.getMatchedPositionCount() > 0) {
			pendingJump = false;
			if (!s.isMatchedPositionSelected()) s.gotoNext();
		}
		updateMatchLabel();
	}
	
	private void updateMatchLabel() {
		EditorSearcher s = editor.getSearcher();
		if (!s.hasQuery()) {
			matchCount.setText("");
			return;
		}
		int count = s.getMatchedPositionCount();
		if (count == 0) {
			matchCount.setText(R.string.ce_no_results);
			return;
		}
		int idx = s.getCurrentMatchedPositionIndex();
		matchCount.setText(idx >= 0 ? getString(R.string.ce_match_of, idx + 1, count)
		: getString(R.string.ce_match_total, count));
	}
	
	// ------------------------------------------------------------------ go to line
	
	private void showGotoDialog() {
		final int lines = editor.getText().getLineCount();
		View body = LayoutInflater.from(this).inflate(R.layout.src_code_editor_goto, null);
		final TextInputLayout layout = body.findViewById(R.id.goto_layout);
		final TextInputEditText edit = body.findViewById(R.id.goto_edit);
		layout.setHint(getString(R.string.ce_goto_hint, lines));
		edit.setText(String.valueOf(editor.getCursor().getLeftLine() + 1));
		edit.selectAll();
		
		final AlertDialog dialog = new MaterialAlertDialogBuilder(this)
		.setTitle(R.string.ce_goto_title)
		.setView(body)
		.setNegativeButton(R.string.ce_cancel, null)
		.setPositiveButton(R.string.ce_go, null)
		.create();
		dialog.show();
		if (dialog.getWindow() != null) {
			dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
		}
		edit.requestFocus();
		
		final Runnable go = new Runnable() {
			@Override
			public void run() {
				int n;
				try {
					n = Integer.parseInt(String.valueOf(edit.getText()).trim());
				} catch (NumberFormatException e) {
					n = -1;
				}
				if (n < 1 || n > lines) {
					layout.setError(getString(R.string.ce_goto_invalid, lines));
					return;
				}
				dialog.dismiss();
				editor.jumpToLine(n - 1);
				editor.requestFocus();
			}
		};
		dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				go.run();
			}
		});
		edit.setOnEditorActionListener(new TextView.OnEditorActionListener() {
			@Override
			public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
				go.run();
				return true;
			}
		});
	}
	
	// ------------------------------------------------------------------ format
	
	private void formatCode() {
		if (!editor.isEditable()) {
			snack(getString(R.string.ce_readonly_on));
			return;
		}
		String src = editor.getText().toString();
		String out;
		if (kind == K_XML) {
			out = prettifyXml(src, 4, getIntent());
			if (out == null) {
				snack(getString(R.string.ce_format_failed_xml));
				return;
			}
		} else if (kind == K_JAVA || kind == K_KOTLIN) {
			out = SrcCodeFormatter.reindent(src, 4);
		} else {
			snack(getString(R.string.ce_format_unsupported));
			return;
		}
		if (out.equals(src)) {
			snack(getString(R.string.ce_format_nothing));
			return;
		}
		replaceWholeText(out);
		snack(getString(R.string.ce_format_done));
	}
	
	/** Replaces everything through Content.replace so the change stays undoable. */
	private void replaceWholeText(String text) {
		Content c = editor.getText();
		int line = editor.getCursor().getLeftLine();
		int col = editor.getCursor().getLeftColumn();
		int last = c.getLineCount() - 1;
		c.replace(0, 0, last, c.getColumnCount(last), text);
		int nl = Math.min(line, c.getLineCount() - 1);
		int nc = Math.min(col, c.getColumnCount(nl));
		editor.setSelection(nl, nc);
	}
	
	// ------------------------------------------------------------------ settings
	
	private void showSettingsDialog() {
		View v = LayoutInflater.from(this).inflate(R.layout.src_code_editor_settings, null);
		final TextView sizeLabel = v.findViewById(R.id.set_size_label);
		final Slider size = v.findViewById(R.id.set_size);
		final MaterialAutoCompleteTextView theme = v.findViewById(R.id.set_theme);
		MaterialSwitch wrap = v.findViewById(R.id.set_wrap);
		MaterialSwitch autoComplete = v.findViewById(R.id.set_autocomplete);
		MaterialSwitch pairs = v.findViewById(R.id.set_pairs);
		MaterialSwitch lineNumbers = v.findViewById(R.id.set_linenumbers);
		MaterialSwitch whitespace = v.findViewById(R.id.set_whitespace);
		MaterialSwitch symbols = v.findViewById(R.id.set_symbolbar);
		
		float scaled = getResources().getDisplayMetrics().scaledDensity;
		int currentSize = Math.round(editor.getTextSizePx() / scaled);
		currentSize = Math.max(8, Math.min(32, currentSize));
		size.setValue(currentSize);
		sizeLabel.setText(getString(R.string.ce_set_size, currentSize));
		size.addOnChangeListener(new Slider.OnChangeListener() {
			@Override
			public void onValueChange(@NonNull Slider slider, float value, boolean fromUser) {
				int sp = Math.round(value);
				sizeLabel.setText(getString(R.string.ce_set_size, sp));
				editor.setTextSize(sp);
				pref.edit().putInt("act_ts", sp).apply();
			}
		});
		
		final String[] themes = new String[]{
			getString(R.string.ce_theme_default), getString(R.string.ce_theme_github),
			getString(R.string.ce_theme_eclipse), getString(R.string.ce_theme_dracula),
			getString(R.string.ce_theme_vs2019), getString(R.string.ce_theme_notepad),
			getString(R.string.ce_theme_auto)};
		int currentTheme = Math.max(0, Math.min(themes.length - 1, pref.getInt("act_theme", 3)));
		theme.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, themes));
		theme.setText(themes[currentTheme], false);
		theme.setOnItemClickListener(new android.widget.AdapterView.OnItemClickListener() {
			@Override
			public void onItemClick(android.widget.AdapterView<?> p, View view, int pos, long id) {
				selectTheme(editor, pos, SrcCodeEditor.this);
				pref.edit().putInt("act_theme", pos).apply();
			}
		});
		
		wrap.setChecked(editor.isWordwrap());
		wrap.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
			@Override
			public void onCheckedChanged(CompoundButton b, boolean checked) {
				editor.setWordwrap(checked);
				pref.edit().putBoolean("act_ww", checked).apply();
			}
		});
		
		autoComplete.setChecked(editor.getComponent(EditorAutoCompletion.class).isEnabled());
		autoComplete.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
			@Override
			public void onCheckedChanged(CompoundButton b, boolean checked) {
				editor.getComponent(EditorAutoCompletion.class).setEnabled(checked);
				pref.edit().putBoolean("act_ac", checked).apply();
			}
		});
		
		pairs.setChecked(editor.getProps().symbolPairAutoCompletion);
		pairs.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
			@Override
			public void onCheckedChanged(CompoundButton b, boolean checked) {
				editor.getProps().symbolPairAutoCompletion = checked;
				pref.edit().putBoolean("act_acsp", checked).apply();
			}
		});
		
		lineNumbers.setChecked(editor.isLineNumberEnabled());
		lineNumbers.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
			@Override
			public void onCheckedChanged(CompoundButton b, boolean checked) {
				editor.setLineNumberEnabled(checked);
				pref.edit().putBoolean("act_ln", checked).apply();
			}
		});
		
		whitespace.setChecked(pref.getBoolean("act_ws", false));
		whitespace.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
			@Override
			public void onCheckedChanged(CompoundButton b, boolean checked) {
				editor.setNonPrintablePaintingFlags(checked ? WS_FLAGS : 0);
				pref.edit().putBoolean("act_ws", checked).apply();
			}
		});
		
		symbols.setChecked(symbolScroll.getVisibility() == View.VISIBLE);
		symbols.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
			@Override
			public void onCheckedChanged(CompoundButton b, boolean checked) {
				symbolScroll.setVisibility(checked ? View.VISIBLE : View.GONE);
				pref.edit().putBoolean("act_sb", checked).apply();
			}
		});
		
		new MaterialAlertDialogBuilder(this)
		.setTitle(R.string.ce_set_title)
		.setView(v)
		.setPositiveButton(R.string.ce_done, null)
		.show();
	}
	
	// ------------------------------------------------------------------ helpers
	
	private void snack(String msg) {
		Snackbar s = Snackbar.make(root, msg, Snackbar.LENGTH_SHORT);
		if (symbolScroll.getVisibility() == View.VISIBLE) s.setAnchorView(symbolScroll);
		s.show();
	}
	
	private int dp(int v) {
		return Math.round(v * getResources().getDisplayMetrics().density);
	}
}