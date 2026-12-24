package com.nexusteam.blacklogics;

import androidx.annotation.NonNull;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.graphics.Insets;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.color.DynamicColors;
import android.animation.*;
import android.app.*;
import android.content.*;
import android.content.res.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.media.*;
import android.net.*;
import android.os.*;
import android.text.*;
import android.text.style.*;
import android.util.*;
import android.view.*;
import android.view.View.*;
import android.view.animation.*;
import android.webkit.*;
import android.widget.*;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.annotation.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.solver.*;
import androidx.constraintlayout.widget.*;
import androidx.core.*;
import androidx.core.splashscreen.*;
import androidx.customview.*;
import androidx.dynamicanimation.*;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.multidex.*;
import com.airbnb.viewmodeladapter.*;
import com.bumptech.glide.*;
import com.bumptech.glide.gifdecoder.*;
import com.developer.filepicker.*;
import com.example.myapp.*;
import com.github.angads25.filepicker.*;
import com.google.android.flexbox.*;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.RequestConfiguration;
import com.google.android.gms.auth.api.*;
import com.google.android.material.*;
import com.google.android.material.card.*;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.firebase.auth.*;
import com.google.gson.*;
import com.googlecode.d2j.*;
import com.larswerkman.holocolorpicker.*;
import com.nexusteam.blacklogics.widget.AdLayout;
import com.nexusteam.filepicker.elitefileselector.*;
import com.nexusteam.nexatask.*;
import com.squareup.leakcanary.*;
import de.hdodenhof.circleimageview.*;
import io.github.rosemoe.editor.*;
import io.github.rosemoe.sora.*;
import io.github.rosemoe.sora.langs.java.*;
import io.github.rosemoe.sora.langs.textmate.*;
import java.io.*;
import java.text.*;
import java.util.*;
import java.util.regex.*;
import org.antlr.v4.runtime.*;
import org.benf.cfr.reader.*;
import org.json.*;
import q.rorbin.badgeview.*;
import com.nexusteam.blacklogics.manager.ProjectSettingsManager;
import com.nexusteam.blacklogics.utils.Helper;

public class ResourceEncryptActivity extends com.nexusteam.blacklogics.lib.base.LocaleBaseActivity {
	
	private String projectId = "";
	private boolean isEncryptEnabled = false;
	private ProjectSettingsManager projectSettings;
	
	private ScrollView vscroll2;
	private LinearLayout linear10;
	private MaterialCardView cardview4;
	private MaterialCardView cardview5;
	private MaterialCardView cardview6;
	private AdLayout adLayout;
	private LinearLayout linear11;
	private MaterialSwitch sw_encrypt_enabled;
	private LinearLayout linear12;
	private ImageView imageview3;
	private TextView textview5;
	private LinearLayout linear13;
	private ImageView imageview2;
	private LinearLayout linear4;
	private TextView textview6;
	private TextView textview7;
	private LinearLayout linear14;
	private LinearLayout linear15;
	private LinearLayout linear16;
	private TextView textview9;
	private ImageView btn_edit_key;
	private ImageView imageview4;
	private TextView textview8;
	
	@Override
	protected void onCreate(Bundle _savedInstanceState) {
		DynamicColors.applyToActivityIfAvailable(this);
		super.onCreate(_savedInstanceState);
		setContentView(R.layout.resource_encrypt_m3);
		setupM3Insets();
		initialize(_savedInstanceState);
		
		MobileAds.initialize(this);
		
		List<String> testDeviceIds = Arrays.asList();
		MobileAds.setRequestConfiguration(new RequestConfiguration.Builder().setTestDeviceIds(testDeviceIds).build());
		initializeLogic();
	}
	
	private void initialize(Bundle _savedInstanceState) {
		projectId = getIntent().getStringExtra("sc_id");
		projectSettings = new ProjectSettingsManager(projectId);
		projectSettings.load(this);
		vscroll2 = findViewById(R.id.vscroll2);
		linear10 = findViewById(R.id.linear10);
		cardview4 = findViewById(R.id.cardview4);
		cardview5 = findViewById(R.id.cardview5);
		cardview6 = findViewById(R.id.cardview6);
		adLayout = findViewById(R.id.adLayout);
		linear11 = findViewById(R.id.linear11);
		sw_encrypt_enabled = findViewById(R.id.sw_encrypt_enabled);
		linear12 = findViewById(R.id.linear12);
		imageview3 = findViewById(R.id.imageview3);
		textview5 = findViewById(R.id.textview5);
		linear13 = findViewById(R.id.linear13);
		imageview2 = findViewById(R.id.imageview2);
		linear4 = findViewById(R.id.linear4);
		textview6 = findViewById(R.id.textview6);
		textview7 = findViewById(R.id.textview7);
		linear14 = findViewById(R.id.linear14);
		linear15 = findViewById(R.id.linear15);
		linear16 = findViewById(R.id.linear16);
		textview9 = findViewById(R.id.textview9);
		btn_edit_key = findViewById(R.id.btn_edit_key);
		imageview4 = findViewById(R.id.imageview4);
		textview8 = findViewById(R.id.textview8);
		
		sw_encrypt_enabled.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
			@Override
			public void onCheckedChanged(CompoundButton _param1, boolean _param2) {
				final boolean _isChecked = _param2;
				projectSettings.setResourceEncrypt(_isChecked);
				projectSettings.save(ResourceEncryptActivity.this);
			}
		});
	}
	
	private void setupM3Insets() {
		WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
		final View appBar = findViewById(R.id.app_bar);
		final View scroll = findViewById(R.id.vscroll2);
		ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.root), new OnApplyWindowInsetsListener() {
			@NonNull
			@Override
			public WindowInsetsCompat onApplyWindowInsets(@NonNull View v, @NonNull WindowInsetsCompat insets) {
				Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars()
						| WindowInsetsCompat.Type.displayCutout());
				appBar.setPadding(sb.left, sb.top, sb.right, 0);
				scroll.setPadding(sb.left, 0, sb.right,
						Math.round(24 * getResources().getDisplayMetrics().density) + sb.bottom);
				return insets;
			}
		});
	}

	private void initializeLogic() {
		adLayout.loadBannerAd();
		MaterialToolbar toolbar = (MaterialToolbar) findViewById(R.id.toolbar);
		toolbar.setTitle("Resource Encryption");
		toolbar.setNavigationOnClickListener(Helper.getBackPressedClickListener(this));
		isEncryptEnabled = projectSettings.isResourceEncrypt();
		sw_encrypt_enabled.setChecked(isEncryptEnabled);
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
			_result.add((double)_arr.keyAt(_iIdx));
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