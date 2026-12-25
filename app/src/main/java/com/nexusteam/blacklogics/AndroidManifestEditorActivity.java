package com.nexusteam.blacklogics;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.ads.MobileAds;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.color.DynamicColors;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import com.nexusteam.blacklogics.design.ManifestActivityAttrsActivity;
import com.nexusteam.blacklogics.design.ManifestApplicationActivity;
import com.nexusteam.blacklogics.design.ManifestPermissionsActivity;
import com.nexusteam.blacklogics.design.ManifestStore;
import com.nexusteam.blacklogics.generator.source.AndroidManifestGenerator;
import com.nexusteam.blacklogics.lib.language.LanguageManager;
import com.nexusteam.blacklogics.ui.SourceCodeDialog;

import java.io.File;
import java.io.IOException;
import com.nexusteam.internal.beans.ProjectFileBean;
import com.nexusteam.internal.ly;
import com.nexusteam.internal.ma;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * AndroidManifest manager (Material 3, dynamic colors, edge-to-edge).
 *
 * Intent extra: "sc_id"
 * Theme: @style/Theme.AppCompatManager (shared M3 DayNight, NoActionBar)
 * Pure Java 7: no lambdas, no AsyncTask.
 *
 * Rows:
 *   Application  -> ManifestApplicationActivity (application attributes)
 *   Permissions  -> ManifestPermissionsActivity (uses-permission list)
 *   Launcher     -> dialog
 *   Components   -> CustomAttributesEditorActivity
 * FAB:
 *   Add activity -> dialog + list in activities_recycler
 * Activity row:
 *   opens ManifestActivityAttrsActivity for advanced attributes
 */
public class AndroidManifestEditorActivity extends AppCompatActivity {

	/** Set false to always use the static palette. */
	private static final boolean USE_DYNAMIC_COLORS = true;

	private static final int MENU_SOURCE = 1;

	private AndroidManifestGenerator androidManifestGenerator;
	private String sc_id = "";
	private String launcherPath = "";

	private final Handler uiHandler = new Handler(Looper.getMainLooper());

	private View root;
	private AppBarLayout appBar;
	private MaterialToolbar toolbar;
	private NestedScrollView scroll;
	private ExtendedFloatingActionButton fab;
	private TextView launcherValue;
	private TextView applicationValue;
	private TextView permissionsValue;
	private TextView activitiesHeader;
	private RecyclerView activitiesRecycler;
	private View activitiesEmpty;

	private final List<String> activities = new ArrayList<String>();
	private ActivitiesAdapter activitiesAdapter;

	private androidx.appcompat.app.AlertDialog progressDialog;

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

		sc_id = getIntent().getStringExtra("sc_id");
		if (sc_id == null) sc_id = "";

		WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
		boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
				== Configuration.UI_MODE_NIGHT_YES;
		WindowInsetsControllerCompat bars = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
		bars.setAppearanceLightStatusBars(!night);
		bars.setAppearanceLightNavigationBars(!night);

		setContentView(R.layout.android_manifest_editor);

		MobileAds.initialize(this);

		root = findViewById(R.id.root);
		appBar = findViewById(R.id.app_bar);
		toolbar = findViewById(R.id.toolbar);
		scroll = findViewById(R.id.scroll);
		fab = findViewById(R.id.button1);
		launcherValue = findViewById(R.id.launcher_value);
		applicationValue = findViewById(R.id.application_value);
		permissionsValue = findViewById(R.id.permissions_value);
		activitiesHeader = findViewById(R.id.textview19);
		activitiesRecycler = findViewById(R.id.activities_recycler);
		activitiesEmpty = findViewById(R.id.activities_empty);

		setSupportActionBar(toolbar);
		toolbar.setNavigationOnClickListener(new View.OnClickListener() {
			@Override public void onClick(View v) { finish(); }
		});

		// edge-to-edge insets
		ViewCompat.setOnApplyWindowInsetsListener(root, new OnApplyWindowInsetsListener() {
			@NonNull
			@Override
			public WindowInsetsCompat onApplyWindowInsets(@NonNull View v, @NonNull WindowInsetsCompat insets) {
				Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars()
						| WindowInsetsCompat.Type.displayCutout());
				appBar.setPadding(sb.left, sb.top, sb.right, 0);
				scroll.setPadding(dp(16) + sb.left, dp(8), dp(16) + sb.right, dp(96) + sb.bottom);
				CoordinatorLayout.LayoutParams lp = (CoordinatorLayout.LayoutParams) fab.getLayoutParams();
				lp.bottomMargin = dp(16) + sb.bottom;
				lp.rightMargin = dp(16) + sb.right;
				lp.leftMargin = dp(16) + sb.left;
				fab.setLayoutParams(lp);
				return insets;
			}
		});

		scroll.setOnScrollChangeListener(new NestedScrollView.OnScrollChangeListener() {
			@Override
			public void onScrollChange(NestedScrollView v, int x, int y, int oldX, int oldY) {
				if (y - oldY > 4) fab.shrink();
				else if (y - oldY < -4) fab.extend();
			}
		});

		findViewById(R.id.row_application).setOnClickListener(new View.OnClickListener() {
			@Override public void onClick(View v) { open(ManifestApplicationActivity.class); }
		});

		findViewById(R.id.row_permissions).setOnClickListener(new View.OnClickListener() {
			@Override public void onClick(View v) { open(ManifestPermissionsActivity.class); }
		});

		findViewById(R.id.change_launcher).setOnClickListener(new View.OnClickListener() {
			@Override public void onClick(View v) { showLauncherDialog(); }
		});

		findViewById(R.id.linear18).setOnClickListener(new View.OnClickListener() {
			@Override public void onClick(View v) { open(CustomAttributesEditorActivity.class); }
		});

		// All activities row — scroll to the list
		View rowAll = findViewById(R.id.row_all_activities);
		if (rowAll != null) {
			rowAll.setOnClickListener(new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					if (activitiesHeader != null) {
						scroll.smoothScrollTo(0, activitiesHeader.getTop());
					}
				}
			});
		}

		// FAB — Add activity
		fab.setOnClickListener(new View.OnClickListener() {
			@Override public void onClick(View v) { showAddActivityDialog(); }
		});

		activitiesAdapter = new ActivitiesAdapter();
		if (activitiesRecycler != null) {
			activitiesRecycler.setLayoutManager(new LinearLayoutManager(this) {
				@Override
				public boolean canScrollVertically() {
					return false;
				}
			});
			activitiesRecycler.setNestedScrollingEnabled(false);
			activitiesRecycler.setAdapter(activitiesAdapter);
		}

		getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
			@Override public void handleOnBackPressed() { finish(); }
		});

		initializeLogic();
	}

	@Override
	protected void onResume() {
		super.onResume();
		refreshSummaries();
		refreshActivitiesList();
	}

	@Override
	protected void onDestroy() {
		dismissProgress();
		uiHandler.removeCallbacksAndMessages(null);
		super.onDestroy();
	}

	private void initializeLogic() {
		androidManifestGenerator = new AndroidManifestGenerator();
		androidManifestGenerator.load(this, sc_id);
		launcherPath = FileUtil.getExternalStorageDir()
				.concat("/.blacklogics/data/".concat(sc_id.concat("/Injection/androidmanifest/activity_launcher.txt")));
		androidManifestGenerator.setLauncherActivityPath(launcherPath);
		refreshLauncherValue();
		refreshSummaries();
		refreshActivitiesList();
	}

	private void open(Class<?> target) {
		Intent intent = new Intent(this, target);
		intent.putExtra("sc_id", sc_id);
		startActivity(intent);
	}

	private void openActivityAttrs(String activityName) {
		Intent intent = new Intent(this, ManifestActivityAttrsActivity.class);
		intent.putExtra("sc_id", sc_id);
		intent.putExtra(ManifestActivityAttrsActivity.EXTRA_ACTIVITY_NAME, activityName);
		startActivity(intent);
	}

	/** Live counts under "Application" and "Permissions". */
	private void refreshSummaries() {
		int perms = ManifestStore.loadPermissions(sc_id).size();
		permissionsValue.setText(perms > 0
				? getString(R.string.mf_perm_summary, perms)
				: getString(R.string.permissions_desc));

		int attrs = ManifestStore.loadAttrs(sc_id).size();
		applicationValue.setText(attrs > 0
				? getString(R.string.mf_attr_summary, attrs)
				: getString(R.string.application_desc));
	}

	// ------------------------------------------------------------------ activities list

	private void refreshActivitiesList() {
		activities.clear();
		List<String> stored = ManifestStore.loadActivities(sc_id);
		for (int i = 0; i < stored.size(); i++) {
			String n = stored.get(i);
			if (n != null && !activities.contains(n)) activities.add(n);
		}
		// Also surface any activities already known to the generator (legacy project_data)
		try {
			if (androidManifestGenerator != null) {
				// generator keeps internal list after load/generate; force a light sync
				androidManifestGenerator.autoRegisterActivities(sc_id);
			}
		} catch (Throwable ignored) {
		}
		if (activitiesAdapter != null) activitiesAdapter.notifyDataSetChanged();
		updateActivitiesEmpty();
		if (activitiesHeader != null) {
			if (activities.isEmpty()) {
				activitiesHeader.setText(R.string.activities);
			} else {
				activitiesHeader.setText(getString(R.string.mf_act_summary, activities.size())
						+ " · " + getString(R.string.activities));
			}
		}
	}

	private void updateActivitiesEmpty() {
		boolean empty = activities.isEmpty();
		if (activitiesEmpty != null) {
			activitiesEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
		}
		if (activitiesRecycler != null) {
			activitiesRecycler.setVisibility(empty ? View.GONE : View.VISIBLE);
		}
	}

	private void persistActivities() {
		try {
			ManifestStore.saveActivities(sc_id, activities);
		} catch (IOException e) {
			showMessage(getString(R.string.mf_save_failed, e.getMessage()));
		}
	}

	private void showAddActivityDialog() {
		View body = getLayoutInflater().inflate(R.layout.dialog_input_dropdown, null);
		final TextInputLayout til = body.findViewById(R.id.til);
		final MaterialAutoCompleteTextView edit = body.findViewById(R.id.et);
		til.setHint(R.string.mf_hint_activity);
		til.setHelperText(getString(R.string.mf_helper_activity));
		// purane activity naam suggest karo, par naya type karne ki chhoot bani rahe
		// manifest ki apni list — iska role alag hai
		edit.setSimpleItems(activities.toArray(new String[0]));
		openOnTap(edit);
		edit.setText("");

		final androidx.appcompat.app.AlertDialog dialog = new MaterialAlertDialogBuilder(this)
				.setTitle(R.string.mf_dialog_add_activity)
				.setView(body)
				.setNegativeButton(R.string.mf_cancel, null)
				.setPositiveButton(R.string.mf_add, null)
				.create();
		dialog.show();
		dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				String raw = edit.getText() == null ? "" : edit.getText().toString().trim();
				String name = ManifestStore.normalizeActivityName(raw);
				if (name == null) {
					til.setError(getString(R.string.mf_error_activity));
					return;
				}
				if (activities.contains(name)) {
					til.setError(getString(R.string.mf_error_duplicate));
					return;
				}
				activities.add(name);
				persistActivities();
				// Also register in generator so generate() includes it immediately
				try {
					androidManifestGenerator.addActivity(name, null);
					androidManifestGenerator.save(AndroidManifestEditorActivity.this, sc_id);
				} catch (Throwable ignored) {
				}
				if (activitiesAdapter != null) activitiesAdapter.notifyDataSetChanged();
				updateActivitiesEmpty();
				dialog.dismiss();
				showMessage(getString(R.string.mf_activity_added, name));
			}
		});
	}

	private void removeActivityAt(final int index) {
		if (index < 0 || index >= activities.size()) return;
		final String removed = activities.remove(index);
		persistActivities();
		try {
			androidManifestGenerator.removeActivity(removed);
			androidManifestGenerator.save(this, sc_id);
		} catch (Throwable ignored) {
		}
		if (activitiesAdapter != null) activitiesAdapter.notifyDataSetChanged();
		updateActivitiesEmpty();
		Snackbar.make(root, getString(R.string.mf_removed, removed), Snackbar.LENGTH_LONG)
				.setAction(R.string.mf_undo, new View.OnClickListener() {
					@Override
					public void onClick(View v) {
						if (index <= activities.size()) activities.add(index, removed);
						else activities.add(removed);
						persistActivities();
						try {
							androidManifestGenerator.addActivity(removed, null);
							androidManifestGenerator.save(AndroidManifestEditorActivity.this, sc_id);
						} catch (Throwable ignored) {
						}
						if (activitiesAdapter != null) activitiesAdapter.notifyDataSetChanged();
						updateActivitiesEmpty();
					}
				})
				.show();
	}

	private class ActivitiesAdapter extends RecyclerView.Adapter<ActivitiesAdapter.VH> {

		@NonNull
		@Override
		public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
			View v = LayoutInflater.from(parent.getContext())
					.inflate(R.layout.manifest_item_activity, parent, false);
			return new VH(v);
		}

		@Override
		public void onBindViewHolder(@NonNull final VH h, int position) {
			final String name = activities.get(position);
			h.title.setText(ManifestStore.simpleActivityName(name));

			int attrCount = ManifestStore.loadActivityAttrs(sc_id, name).size();
			if (attrCount > 0) {
				h.subtitle.setText(getString(R.string.mf_act_attr_summary, attrCount)
						+ " · " + name);
			} else {
				h.subtitle.setText(getString(R.string.mf_act_no_attrs) + " · " + name);
			}

			h.itemView.setOnClickListener(new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					openActivityAttrs(name);
				}
			});
			h.btnDelete.setOnClickListener(new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					int pos = h.getBindingAdapterPosition();
					if (pos != RecyclerView.NO_POSITION) removeActivityAt(pos);
				}
			});
		}

		@Override
		public int getItemCount() {
			return activities.size();
		}

		class VH extends RecyclerView.ViewHolder {
			final TextView title;
			final TextView subtitle;
			final ImageButton btnDelete;

			VH(View itemView) {
				super(itemView);
				title = itemView.findViewById(R.id.title);
				subtitle = itemView.findViewById(R.id.subtitle);
				btnDelete = itemView.findViewById(R.id.btn_delete);
			}
		}
	}

	// ------------------------------------------------------------------ menu

	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		MenuItem item = menu.add(Menu.NONE, MENU_SOURCE, Menu.NONE, R.string.mf_source_code);
		Drawable icon = getResources().getDrawable(R.drawable.icon_code_round).mutate();
		icon.setTint(MaterialColors.getColor(toolbar,
				com.google.android.material.R.attr.colorOnSurface));
		item.setIcon(icon);
		item.setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
		return true;
	}

	@Override
	public boolean onOptionsItemSelected(@NonNull MenuItem item) {
		if (item.getItemId() == MENU_SOURCE) {
			generateManifest();
			return true;
		}
		return super.onOptionsItemSelected(item);
	}

	// ------------------------------------------------------------------ generate manifest

	private void generateManifest() {
		showProgress(getString(R.string.mf_generating));
		new Thread(new Runnable() {
			@Override
			public void run() {
				String out;
				try {
					androidManifestGenerator.setLauncherActivityPath(launcherPath);
					out = androidManifestGenerator.generateFull(sc_id);
				} catch (Exception e) {
					out = "// Error: " + e;
				}
				final String result = out;
				uiHandler.post(new Runnable() {
					@Override
					public void run() {
						dismissProgress();
						if (isFinishing() || isDestroyed()) return;
						SourceCodeDialog.show(AndroidManifestEditorActivity.this, result);
					}
				});
			}
		}).start();
	}

	private void showProgress(String message) {
		dismissProgress();
		LinearLayout box = new LinearLayout(this);
		box.setOrientation(LinearLayout.HORIZONTAL);
		box.setGravity(Gravity.CENTER_VERTICAL);
		box.setPadding(dp(24), dp(16), dp(24), dp(8));

		CircularProgressIndicator indicator = new CircularProgressIndicator(this);
		indicator.setIndeterminate(true);
		box.addView(indicator, new LinearLayout.LayoutParams(
				ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

		TextView tv = new TextView(this);
		tv.setText(message);
		tv.setTextAppearance(this, com.google.android.material.R.style.TextAppearance_Material3_BodyLarge);
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
				ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
		lp.setMargins(dp(20), 0, 0, 0);
		box.addView(tv, lp);

		progressDialog = new MaterialAlertDialogBuilder(this)
				.setView(box)
				.setCancelable(false)
				.show();
	}

	private void dismissProgress() {
		if (progressDialog != null && progressDialog.isShowing()) {
			try {
				progressDialog.dismiss();
			} catch (IllegalArgumentException ignored) {
			}
		}
		progressDialog = null;
	}

	// ------------------------------------------------------------------ launcher activity

	private void refreshLauncherValue() {
		String cur = androidManifestGenerator.getLauncherActivity();
		if (cur != null && cur.length() > 0) launcherValue.setText(cur);
	}

	private void showLauncherDialog() {
		View body = getLayoutInflater().inflate(R.layout.dialog_input_dropdown, null);
		final TextInputLayout til = body.findViewById(R.id.til);
		final MaterialAutoCompleteTextView edit = body.findViewById(R.id.et);
		til.setHint(R.string.mf_launcher_hint);
		edit.setSimpleItems(projectActivityNames());
		openOnTap(edit);
		edit.setText(androidManifestGenerator.getLauncherActivity());
		if (edit.getText() != null) edit.setSelection(edit.getText().length());

		new MaterialAlertDialogBuilder(this)
				.setTitle(R.string.mf_launcher_title)
				.setView(body)
				.setNegativeButton(R.string.mf_cancel, null)
				.setPositiveButton(R.string.mf_save, new DialogInterface.OnClickListener() {
					@Override
					public void onClick(DialogInterface dialog, int which) {
						String launcher = edit.getText() == null ? "" : edit.getText().toString().trim();
						if (!launcher.isEmpty()) _setLauncher(launcher);
					}
				})
				.show();
	}

	public void _setLauncher(final String _activityName) {
		if (_activityName == null || _activityName.trim().isEmpty()) {
			showMessage(getString(R.string.mf_launcher_enter));
			return;
		}

		String trimmed = _activityName.trim();

		if (trimmed.equals("MainActivity") || trimmed.equals(".MainActivity") || trimmed.equals("main")) {
			File file = new File(launcherPath);
			if (file.exists()) {
				//noinspection ResultOfMethodCallIgnored
				file.delete();
			}
			androidManifestGenerator.setLauncherActivity(".MainActivity");
			androidManifestGenerator.save(this, sc_id);
			launcherValue.setText(".MainActivity");
			return;
		}

		String converted = convertToValidActivityName(trimmed);
		FileUtil.writeFile(launcherPath, converted);
		androidManifestGenerator.setLauncherActivity(converted);
		androidManifestGenerator.save(this, sc_id);
		launcherValue.setText(converted);
		showMessage(getString(R.string.mf_launcher_updated, converted));
	}

	private String convertToValidActivityName(String input) {
		if (input == null || input.trim().isEmpty()) {
			return ".MainActivity";
		}

		String trimmed = input.trim();

		if (trimmed.startsWith(".")) return trimmed;
		if (trimmed.contains(".")) return trimmed;

		StringBuilder sb = new StringBuilder();
		boolean capitalizeNext = true;
		for (char c : trimmed.toCharArray()) {
			if (c == '_') {
				capitalizeNext = true;
			} else if (capitalizeNext) {
				sb.append(Character.toUpperCase(c));
				capitalizeNext = false;
			} else {
				sb.append(c);
			}
		}

		String camel = sb.toString();
		if (!camel.endsWith("Activity")) camel = camel + "Activity";
		return "." + camel;
	}

	// ------------------------------------------------------------------ helpers

	public void showMessage(String s) {
		Toast.makeText(getApplicationContext(), s, Toast.LENGTH_SHORT).show();
	}

	private int dp(int v) {
		return Math.round(v * getResources().getDisplayMetrics().density);
	}

	/** Tap/focus par hi poori list khol do — warna user ko type karna padta hai. */
	private void openOnTap(final com.google.android.material.textfield.MaterialAutoCompleteTextView view) {
		if (view == null) return;
		view.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				view.showDropDown();
			}
		});
		view.setOnFocusChangeListener(new View.OnFocusChangeListener() {
			@Override
			public void onFocusChange(View v, boolean hasFocus) {
				if (hasFocus) view.showDropDown();
			}
		});
		view.post(new Runnable() {
			@Override
			public void run() {
				view.showDropDown();
			}
		});
	}

	/**
	 * Activity names for the dropdown.
	 *
	 * <p>Manifest ki apni list ke saath manage view ka storage bhi padhta hai —
	 * {@code ma.b(sc_id).a()} layouts deta hai aur {@code .b()} custom views.
	 * Dono se {@code getJavaName()} liya jata hai, kyunki manifest me wahi naam jata hai.</p>
	 */
	private String[] projectActivityNames() {
		List<String> names = new ArrayList<String>();
		for (String n : activities) {
			if (n != null && n.trim().length() > 0 && !names.contains(n)) names.add(n);
		}
		try {
			ly store = ma.b(sc_id);
			if (store != null) {
				addJavaNames(names, store.a());
				addJavaNames(names, store.b());
			}
		} catch (Throwable ignore) {
			// storage kharab ho to bhi manifest ki list chalti rahe
		}
		return names.toArray(new String[0]);
	}

	private void addJavaNames(List<String> out, List<ProjectFileBean> beans) {
		if (beans == null) return;
		for (int i = 0; i < beans.size(); i++) {
			ProjectFileBean b = beans.get(i);
			if (b == null) continue;
			String name = b.getJavaName();
			if (name != null && name.trim().length() > 0 && !out.contains(name)) out.add(name);
		}
	}
}
