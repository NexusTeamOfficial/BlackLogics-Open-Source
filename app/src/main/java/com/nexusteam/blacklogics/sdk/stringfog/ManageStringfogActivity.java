package com.nexusteam.sdk.project.stringfog;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.appbar.AppBarLayout;
import com.nexusteam.internal.StringResourceManager;
import android.content.Context;
import android.content.res.Configuration;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import com.google.android.material.color.DynamicColors;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import com.nexusteam.blacklogics.lib.language.LanguageManager;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.nexusteam.blacklogics.R;
import com.nexusteam.sdk.util.Helper;

/**
* Professional String Encryption manager.
*
* Layout: res/layout/manage_stringfog.xml
* Config: StringfogHandler (XOR / AES / Base64 / Official + key modes)
*/
public class ManageStringfogActivity extends AppCompatActivity
implements CompoundButton.OnCheckedChangeListener {
	
	/** Set false to always use the static palette. */
	private static final boolean USE_DYNAMIC_COLORS = true;

	private View root;
	private AppBarLayout appBar;
	private MaterialToolbar toolbar;
	private View scroll;

	private StringfogHandler stringfogHandler;
	
	private MaterialSwitch swEnabled;
	private MaterialSwitch swSkipR;
	private TextView tvStatusSummary;
	private LinearLayout optionsContainer;
	
	private RadioGroup rgEngine;
	private RadioButton rbXor, rbAes, rbBase64, rbOfficial;
	
	private RadioGroup rgKeyMode;
	private RadioButton rbKeyRandom, rbKeyCustom;
	private TextInputLayout tilCustomKey;
	private TextInputEditText etCustomKey;
	private MaterialButton btnGenerateKey;
	
	private TextInputEditText etMinLen;
	
	private boolean suppressCallbacks;
	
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
	
		setContentView(R.layout.manage_stringfog);
	
		root = findViewById(R.id.root);
		appBar = (AppBarLayout) findViewById(R.id.app_bar);
		toolbar = (MaterialToolbar) findViewById(R.id.toolbar);
		scroll = findViewById(R.id.vscroll2);
		applyInsets();

		
		String scId = getIntent().getStringExtra("sc_id");
		if (scId == null) scId = "";
		stringfogHandler = new StringfogHandler(scId);
		
		bindViews();
		initToolbar();
		loadFromHandler();
		wireListeners();
	}
	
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
	
	
	private void bindViews() {
		swEnabled = findViewById(R.id.sw_pg_enabled);
		tvStatusSummary = findViewById(R.id.tv_status_summary);
		optionsContainer = findViewById(R.id.options_container);
		
		rgEngine = findViewById(R.id.rg_engine);
		rbXor = findViewById(R.id.rb_xor);
		rbAes = findViewById(R.id.rb_aes);
		rbBase64 = findViewById(R.id.rb_base64);
		rbOfficial = findViewById(R.id.rb_official);
		
		rgKeyMode = findViewById(R.id.rg_key_mode);
		rbKeyRandom = findViewById(R.id.rb_key_random);
		rbKeyCustom = findViewById(R.id.rb_key_custom);
		tilCustomKey = findViewById(R.id.til_custom_key);
		etCustomKey = findViewById(R.id.et_custom_key);
		btnGenerateKey = findViewById(R.id.btn_generate_key);
		
		swSkipR = findViewById(R.id.sw_skip_r);
		etMinLen = findViewById(R.id.et_min_len);
	}
	
	private void initToolbar() {
		toolbar.setTitle(StringResourceManager.a().a((Context) this, R.string.ui_string_encryption));
		toolbar.setNavigationOnClickListener(Helper.getBackPressedClickListener(this));
	}
	
	private void loadFromHandler() {
		suppressCallbacks = true;
		try {
			boolean on = stringfogHandler.isStringfogEnabled();
			swEnabled.setChecked(on);
			optionsContainer.setVisibility(on ? View.VISIBLE : View.GONE);
			tvStatusSummary.setText(stringfogHandler.getSummaryLabel());
			
			String engine = stringfogHandler.getEngine();
			if (StringfogHandler.ENGINE_AES.equals(engine)) {
				rbAes.setChecked(true);
			} else if (StringfogHandler.ENGINE_BASE64.equals(engine)) {
				rbBase64.setChecked(true);
			} else if (StringfogHandler.ENGINE_OFFICIAL.equals(engine)) {
				rbOfficial.setChecked(true);
			} else {
				rbXor.setChecked(true);
			}
			
			if (StringfogHandler.KEY_MODE_CUSTOM.equals(stringfogHandler.getKeyMode())) {
				rbKeyCustom.setChecked(true);
			} else {
				rbKeyRandom.setChecked(true);
			}
			
			etCustomKey.setText(stringfogHandler.getCustomKey());
			updateKeyFieldEnabled();
			
			swSkipR.setChecked(stringfogHandler.isSkipR());
			etMinLen.setText(String.valueOf(stringfogHandler.getMinLength()));
		} finally {
			suppressCallbacks = false;
		}
	}
	
	private void wireListeners() {
		swEnabled.setOnCheckedChangeListener(this);
		swSkipR.setOnCheckedChangeListener(this);
		
		rgEngine.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
			@Override
			public void onCheckedChanged(RadioGroup group, int checkedId) {
				if (suppressCallbacks) return;
				String engine = StringfogHandler.ENGINE_XOR;
				if (checkedId == R.id.rb_aes) {
					engine = StringfogHandler.ENGINE_AES;
				} else if (checkedId == R.id.rb_base64) {
					engine = StringfogHandler.ENGINE_BASE64;
				} else if (checkedId == R.id.rb_official) {
					engine = StringfogHandler.ENGINE_OFFICIAL;
				}
				stringfogHandler.setEngine(engine);
				refreshSummary();
			}
		});
		
		rgKeyMode.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
			@Override
			public void onCheckedChanged(RadioGroup group, int checkedId) {
				if (suppressCallbacks) return;
				if (checkedId == R.id.rb_key_custom) {
					stringfogHandler.setKeyMode(StringfogHandler.KEY_MODE_CUSTOM);
				} else {
					stringfogHandler.setKeyMode(StringfogHandler.KEY_MODE_RANDOM);
				}
				updateKeyFieldEnabled();
				refreshSummary();
			}
		});
		
		etCustomKey.addTextChangedListener(new TextWatcher() {
			@Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
			@Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
			@Override
			public void afterTextChanged(Editable s) {
				if (suppressCallbacks) return;
				stringfogHandler.setCustomKey(s == null ? "" : s.toString());
				refreshSummary();
			}
		});
		
		btnGenerateKey.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				String key = stringfogHandler.generateAndSaveRandomKey();
				suppressCallbacks = true;
				try {
					rbKeyCustom.setChecked(true);
					etCustomKey.setText(key);
					updateKeyFieldEnabled();
				} finally {
					suppressCallbacks = false;
				}
				refreshSummary();
				Snackbar.make(root,
				StringResourceManager.a().a(ManageStringfogActivity.this, R.string.ui_random_key_generated_saved), Snackbar.LENGTH_SHORT).show();
			}
		});
		
		etMinLen.addTextChangedListener(new TextWatcher() {
			@Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
			@Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
			@Override
			public void afterTextChanged(Editable s) {
				if (suppressCallbacks) return;
				try {
					int v = Integer.parseInt(s.toString().trim());
					stringfogHandler.setMinLength(v);
				} catch (Exception ignored) {
				}
			}
		});
	}
	
	private void updateKeyFieldEnabled() {
		boolean custom = rbKeyCustom.isChecked();
		etCustomKey.setEnabled(custom);
		tilCustomKey.setEnabled(custom);
		tilCustomKey.setAlpha(custom ? 1f : 0.55f);
	}
	
	private void refreshSummary() {
		if (tvStatusSummary != null) {
			tvStatusSummary.setText(stringfogHandler.getSummaryLabel());
		}
	}
	
	// ------------------------------------------------------------------
	// Edge-to-edge insets (same plumbing as AppCompatManager / MaterialManager)
	// ------------------------------------------------------------------
	
	private void applyInsets() {
		ViewCompat.setOnApplyWindowInsetsListener(root, new OnApplyWindowInsetsListener() {
			@NonNull
			@Override
			public WindowInsetsCompat onApplyWindowInsets(@NonNull View v,
														  @NonNull WindowInsetsCompat insets) {
				Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars()
						| WindowInsetsCompat.Type.displayCutout());
				// status bar space goes to the app bar (so it lifts/tints like the other M3 screens)
				appBar.setPadding(sb.left, sb.top, sb.right, 0);
				scroll.setPadding(sb.left, 0, sb.right, dp(24) + sb.bottom);
				return insets;
			}
		});
	}
	
	private int dp(int v) {
		return Math.round(v * getResources().getDisplayMetrics().density);
	}
	
	@Override
	public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
		if (suppressCallbacks) return;
		int id = buttonView.getId();
		if (id == R.id.sw_pg_enabled) {
			stringfogHandler.setStringfogEnabled(isChecked);
			optionsContainer.setVisibility(isChecked ? View.VISIBLE : View.GONE);
			refreshSummary();
		} else if (id == R.id.sw_skip_r) {
			stringfogHandler.setSkipR(isChecked);
		}
	}
}
