package com.nexusteam.blacklogics.design;

import android.content.Context;
import android.content.DialogInterface;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.color.DynamicColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import com.nexusteam.blacklogics.R;
import com.nexusteam.blacklogics.lib.language.LanguageManager;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Per-activity attribute manager (exported, theme, launchMode, orientation, ...).
 *
 * Intent extras:
 *   "sc_id"          – project id
 *   "activity_name"  – e.g. ".MainActivity" or "MainActivity"
 *
 * Stores to Injection/androidmanifest/activity_attrs.json via ManifestStore.
 * Reuses AppCompat manager layouts (appcompat_manager, item, dialog, chips).
 * Theme: @style/Theme.AppCompatManager
 */
public class ManifestActivityAttrsActivity extends AppCompatActivity {

	private static final boolean USE_DYNAMIC_COLORS = true;

	public static final String EXTRA_ACTIVITY_NAME = "activity_name";

	private static final String[] SUGGESTIONS = {
			"android:exported",
			"android:screenOrientation",
			"android:theme",
			"android:launchMode",
			"android:configChanges",
			"android:windowSoftInputMode",
			"android:hardwareAccelerated",
			"android:noHistory",
			"android:excludeFromRecents",
			"android:taskAffinity",
			"android:process",
			"android:permission",
			"android:parentActivityName",
			"android:label",
			"android:icon",
			"android:enabled",
			"android:finishOnTaskLaunch",
			"android:clearTaskOnLaunch",
			"android:stateNotNeeded",
			"android:alwaysRetainTaskState",
			"android:allowTaskReparenting",
			"android:resizeableActivity",
			"android:supportsPictureInPicture"
	};

	private String scId;
	private String activityName; // normalized ".XxxActivity"
	private final List<ManifestStore.Attr> items = new ArrayList<ManifestStore.Attr>();

	private View root;
	private AppBarLayout appBar;
	private MaterialToolbar toolbar;
	private RecyclerView recycler;
	private View emptyState;
	private ImageView emptyIcon;
	private TextView emptyTitle;
	private TextView emptyMessage;
	private ExtendedFloatingActionButton fab;

	private Adapter adapter;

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

		scId = getIntent().getStringExtra("sc_id");
		if (scId == null) scId = "";

		String rawName = getIntent().getStringExtra(EXTRA_ACTIVITY_NAME);
		activityName = ManifestStore.normalizeActivityName(rawName);
		if (activityName == null) activityName = ".MainActivity";

		WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
		boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
				== Configuration.UI_MODE_NIGHT_YES;
		WindowInsetsControllerCompat bars = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
		bars.setAppearanceLightStatusBars(!night);
		bars.setAppearanceLightNavigationBars(!night);

		setContentView(R.layout.appcompat_manager);

		root = findViewById(R.id.root);
		appBar = findViewById(R.id.app_bar);
		toolbar = findViewById(R.id.toolbar);
		recycler = findViewById(R.id.recycler);
		emptyState = findViewById(R.id.empty_state);
		emptyIcon = findViewById(R.id.empty_icon);
		emptyTitle = findViewById(R.id.empty_title);
		emptyMessage = findViewById(R.id.empty_message);
		fab = findViewById(R.id.fab);

		setSupportActionBar(toolbar);
		String title = getString(R.string.mf_activity_attrs_title,
				ManifestStore.simpleActivityName(activityName));
		getSupportActionBar().setTitle(title);
		toolbar.setNavigationOnClickListener(new View.OnClickListener() {
			@Override public void onClick(View v) { finish(); }
		});

		fab.setText(R.string.mf_add_attribute);
		fab.setOnClickListener(new View.OnClickListener() {
			@Override public void onClick(View v) { showDialogApi(-1); }
		});

		adapter = new Adapter();
		recycler.setLayoutManager(new LinearLayoutManager(this));
		recycler.setAdapter(adapter);

		ViewCompat.setOnApplyWindowInsetsListener(root, new OnApplyWindowInsetsListener() {
			@NonNull
			@Override
			public WindowInsetsCompat onApplyWindowInsets(@NonNull View v, @NonNull WindowInsetsCompat insets) {
				Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars()
						| WindowInsetsCompat.Type.displayCutout());
				appBar.setPadding(sb.left, sb.top, sb.right, 0);
				recycler.setPadding(recycler.getPaddingLeft(), recycler.getPaddingTop(),
						recycler.getPaddingRight(), dp(96) + sb.bottom);
				CoordinatorLayout.LayoutParams lp = (CoordinatorLayout.LayoutParams) fab.getLayoutParams();
				lp.bottomMargin = dp(16) + sb.bottom;
				lp.rightMargin = dp(16) + sb.right;
				lp.leftMargin = dp(16) + sb.left;
				fab.setLayoutParams(lp);
				return insets;
			}
		});

		getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
			@Override public void handleOnBackPressed() { finish(); }
		});

		items.clear();
		items.addAll(ManifestStore.loadActivityAttrs(scId, activityName));
		adapter.notifyDataSetChanged();
		updateEmpty();

		if (emptyTitle != null) emptyTitle.setText(R.string.mf_empty_act_attr_title);
		if (emptyMessage != null) emptyMessage.setText(R.string.mf_empty_act_attr_msg);
	}

	private void updateEmpty() {
		boolean empty = items.isEmpty();
		if (emptyState != null) emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
		recycler.setVisibility(empty ? View.GONE : View.VISIBLE);
	}

	private void commit() {
		try {
			ManifestStore.saveActivityAttrs(scId, activityName, items);
			adapter.notifyDataSetChanged();
			updateEmpty();
		} catch (IOException e) {
			Toast.makeText(this, getString(R.string.mf_save_failed, e.getMessage()), Toast.LENGTH_LONG).show();
		}
	}

	private void removeWithUndo(final int index) {
		if (index < 0 || index >= items.size()) return;
		final ManifestStore.Attr removed = items.remove(index);
		commit();
		Snackbar.make(root, getString(R.string.mf_removed, removed.name), Snackbar.LENGTH_LONG)
				.setAction(R.string.mf_undo, new View.OnClickListener() {
					@Override
					public void onClick(View v) {
						if (index <= items.size()) items.add(index, removed);
						else items.add(removed);
						commit();
					}
				})
				.show();
	}

	private ManifestStore.Attr find(String name) {
		for (int i = 0; i < items.size(); i++) {
			if (name.equals(items.get(i).name)) return items.get(i);
		}
		return null;
	}

	private static String text(TextInputEditText et) {
		return et.getText() == null ? "" : et.getText().toString().trim();
	}

	private void showDialogApi(final int index) {
		final ManifestStore.Attr existing = index >= 0 ? items.get(index) : null;
		View v = getLayoutInflater().inflate(R.layout.appcompat_manager_dialog_attr, null);
		final TextInputLayout nameTil = v.findViewById(R.id.til_name);
		final MaterialAutoCompleteTextView nameEt = v.findViewById(R.id.et_name);
		final TextInputEditText valEt = v.findViewById(R.id.et_value);
		final ChipGroup quick = v.findViewById(R.id.quick_values);

		nameEt.setSimpleItems(SUGGESTIONS);
		if (existing != null) {
			nameEt.setText(existing.name);
			valEt.setText(existing.value);
		}

		rebuildQuickValues(quick, existing != null ? existing.name : "", valEt);
		nameEt.setOnItemClickListener(new android.widget.AdapterView.OnItemClickListener() {
			@Override
			public void onItemClick(android.widget.AdapterView<?> parent, View view, int pos, long id) {
				rebuildQuickValues(quick, nameEt.getText() == null ? "" : nameEt.getText().toString(), valEt);
			}
		});

		MaterialAlertDialogBuilder b = new MaterialAlertDialogBuilder(this)
				.setTitle(existing == null ? R.string.mf_dialog_add_attr : R.string.mf_dialog_edit_attr)
				.setView(v)
				.setNegativeButton(R.string.mf_cancel, null)
				.setPositiveButton(R.string.mf_save, null);
		if (existing != null) {
			b.setNeutralButton(R.string.mf_delete, new DialogInterface.OnClickListener() {
				@Override public void onClick(DialogInterface d, int w) { removeWithUndo(index); }
			});
		}
		final AlertDialog dialog = b.show();
		dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View view) {
				String name = nameEt.getText() == null ? "" : nameEt.getText().toString().trim();
				String val = text(valEt);
				if (name.length() == 0 || name.contains(" ")) {
					nameTil.setError(getString(R.string.mf_error_attr_name));
					return;
				}
				if (existing != null) {
					existing.name = name;
					existing.value = val;
				} else {
					ManifestStore.Attr dup = find(name);
					if (dup != null) dup.value = val;
					else items.add(new ManifestStore.Attr(name, val));
				}
				dialog.dismiss();
				commit();
			}
		});
	}

	private void rebuildQuickValues(ChipGroup group, String attrName, final TextInputEditText target) {
		group.removeAllViews();
		String[] vals = quickValues(attrName);
		group.setVisibility(vals.length == 0 ? View.GONE : View.VISIBLE);
		for (final String val : vals) {
			Chip c = (Chip) getLayoutInflater().inflate(R.layout.appcompat_manager_chip_assist, group, false);
			c.setText(val);
			c.setOnClickListener(new View.OnClickListener() {
				@Override
				public void onClick(View view) {
					target.setText(val);
					target.setSelection(val.length());
				}
			});
			group.addView(c);
		}
	}

	private static String[] quickValues(String name) {
		String n = name == null ? "" : name.trim();
		if (n.endsWith("exported") || n.endsWith("hardwareAccelerated")
				|| n.endsWith("noHistory") || n.endsWith("excludeFromRecents")
				|| n.endsWith("enabled") || n.endsWith("finishOnTaskLaunch")
				|| n.endsWith("clearTaskOnLaunch") || n.endsWith("stateNotNeeded")
				|| n.endsWith("alwaysRetainTaskState") || n.endsWith("allowTaskReparenting")
				|| n.endsWith("resizeableActivity") || n.endsWith("supportsPictureInPicture")) {
			return new String[]{"true", "false"};
		}
		if (n.endsWith("screenOrientation")) {
			return new String[]{"portrait", "landscape", "sensor", "fullSensor",
					"user", "behind", "unspecified", "reversePortrait", "reverseLandscape"};
		}
		if (n.endsWith("launchMode")) {
			return new String[]{"standard", "singleTop", "singleTask", "singleInstance"};
		}
		if (n.endsWith("windowSoftInputMode")) {
			return new String[]{"stateUnspecified", "stateHidden", "stateAlwaysHidden",
					"stateVisible", "stateAlwaysVisible", "adjustResize", "adjustPan", "adjustNothing"};
		}
		if (n.endsWith("configChanges")) {
			return new String[]{
					"orientation|screenSize",
					"orientation|keyboardHidden|screenSize",
					"keyboard|keyboardHidden|orientation|screenLayout|uiMode|screenSize|smallestScreenSize"
			};
		}
		if (n.endsWith("theme")) {
			return new String[]{"@style/AppTheme", "@style/AppTheme.FullScreen",
					"@style/NoActionBar", "@android:style/Theme.Translucent"};
		}
		return new String[0];
	}

	// ------------------------------------------------------------------ adapter

	private class Adapter extends RecyclerView.Adapter<Adapter.VH> {
		@NonNull
		@Override
		public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
			View v = getLayoutInflater().inflate(R.layout.appcompat_manager_item_attr, parent, false);
			return new VH(v);
		}

		@Override
		public void onBindViewHolder(@NonNull final VH h, int position) {
			final ManifestStore.Attr a = items.get(position);
			h.title.setText(a.name);
			h.subtitle.setText(a.value.length() == 0 ? getString(R.string.am_empty_value) : a.value);
			h.itemView.setOnClickListener(new View.OnClickListener() {
				@Override public void onClick(View v) { showDialogApi(h.getBindingAdapterPosition()); }
			});
		}

		@Override
		public int getItemCount() {
			return items.size();
		}

		class VH extends RecyclerView.ViewHolder {
			final TextView title;
			final TextView subtitle;

			VH(View itemView) {
				super(itemView);
				title = itemView.findViewById(R.id.tv_name);
				subtitle = itemView.findViewById(R.id.tv_value);
			}
		}
	}

	private int dp(int v) {
		return Math.round(v * getResources().getDisplayMetrics().density);
	}
}
