package com.nexusteam.sdk.project.keystore;
import androidx.appcompat.app.AppCompatActivity;
import android.content.res.Configuration;
import com.google.android.material.color.DynamicColors;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.graphics.Insets;
import androidx.annotation.NonNull;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.appbar.AppBarLayout;
import com.nexusteam.internal.StringResourceManager;
import android.content.Context;

import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.text.InputType;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.nexusteam.blacklogics.R;
import com.nexusteam.sdk.util.Helper;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Project Keystore Manager.
 * Intent extra: "sc_id" (project id)
 *
 * AndroidManifest me register karna mat bhoolna:
 * <activity android:name="com.nexusteam.sdk.project.keystore.ManageKeystoreActivity" />
 */
public class ManageKeystoreActivity extends AppCompatActivity
implements View.OnClickListener, CompoundButton.OnCheckedChangeListener {

	private static final int REQ_PICK = 4101;
	private static final int REQ_EXPORT = 4102;

	private ProjectKeystoreHandler handler;

	private MaterialSwitch swUse;
	private TextView tvTitle;
	private TextView tvDetails;
	private View btnImport;
	private View btnCreate;
	private View btnExport;
	private View btnRemove;

	private boolean updatingUi = false;

	/** Set false to always use the static palette. */
	private static final boolean USE_DYNAMIC_COLORS = true;

	private View root;
	private AppBarLayout appBar;
	private MaterialToolbar toolbar;
	private View scroll;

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

		setContentView(R.layout.manage_keystore);

		root = findViewById(R.id.root);
		appBar = (AppBarLayout) findViewById(R.id.app_bar);
		toolbar = (MaterialToolbar) findViewById(R.id.toolbar);
		scroll = findViewById(R.id.vscroll2);
		applyInsets();

		swUse = (MaterialSwitch) findViewById(R.id.sw_use_keystore);
		tvTitle = (TextView) findViewById(R.id.tv_ks_title);
		tvDetails = (TextView) findViewById(R.id.tv_ks_details);
		btnImport = findViewById(R.id.btn_import);
		btnCreate = findViewById(R.id.btn_create);
		btnExport = findViewById(R.id.btn_export);
		btnRemove = findViewById(R.id.btn_remove);

		swUse.setOnCheckedChangeListener(this);
		btnImport.setOnClickListener(this);
		btnCreate.setOnClickListener(this);
		btnExport.setOnClickListener(this);
		btnRemove.setOnClickListener(this);

		toolbar.setNavigationOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				finish();
			}
		});
		toolbar.setTitle(StringResourceManager.a().a((Context) this, R.string.design_drawer_menu_keystore));

		String scId = getIntent().getStringExtra("sc_id");
		if (scId == null || scId.trim().isEmpty()) {
			finish();
			return;
		}
		handler = new ProjectKeystoreHandler(scId);
		refresh();
	}

	// ------------------------------------------------------------
	// UI state
	// ------------------------------------------------------------

	private void refresh() {
		boolean has = handler.hasKeystore();

		updatingUi = true;
		swUse.setEnabled(has);
		swUse.setChecked(has && handler.isEnabled());
		updatingUi = false;

		btnExport.setEnabled(has);
		btnRemove.setEnabled(has);

		if (has) {
			tvTitle.setText(handler.getDisplayName());
			tvDetails.setText(handler.describe());
		} else {
			tvTitle.setText(StringResourceManager.a().a((Context) this, R.string.ui_no_keystore_set));
			tvDetails.setText(StringResourceManager.a().a((Context) this, R.string.ui_import_an_existing_keystore_jks_keystore));
		}
	}

	// ------------------------------------------------------------
	// Edge-to-edge insets (same plumbing as the other M3 manager screens)
	// ------------------------------------------------------------

	private void applyInsets() {
		ViewCompat.setOnApplyWindowInsetsListener(root, new OnApplyWindowInsetsListener() {
			@NonNull
			@Override
			public WindowInsetsCompat onApplyWindowInsets(@NonNull View v,
			                                              @NonNull WindowInsetsCompat insets) {
				Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars()
						| WindowInsetsCompat.Type.displayCutout());
				appBar.setPadding(sb.left, sb.top, sb.right, 0);
				scroll.setPadding(sb.left, 0, sb.right, dp(24) + sb.bottom);
				return insets;
			}
		});
	}

	@Override
	public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
		if (updatingUi) {
			return;
		}
		if (buttonView.getId() == R.id.sw_use_keystore) {
			handler.setEnabled(isChecked);
		}
	}

	@Override
	public void onClick(View v) {
		int id = v.getId();
		if (id == R.id.btn_import) {
			Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
			i.addCategory(Intent.CATEGORY_OPENABLE);
			i.setType("*/*");
			startActivityForResult(i, REQ_PICK);
		} else if (id == R.id.btn_create) {
			showCreateDialog(null);
		} else if (id == R.id.btn_export) {
			Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
			i.addCategory(Intent.CATEGORY_OPENABLE);
			i.setType("application/octet-stream");
			i.putExtra(Intent.EXTRA_TITLE, handler.getSuggestedExportName());
			startActivityForResult(i, REQ_EXPORT);
		} else if (id == R.id.btn_remove) {
			confirmRemove();
		}
	}

	@Override
	protected void onActivityResult(int requestCode, int resultCode, Intent data) {
		super.onActivityResult(requestCode, resultCode, data);
		if (resultCode != RESULT_OK || data == null || data.getData() == null) {
			return;
		}
		Uri uri = data.getData();

		if (requestCode == REQ_PICK) {
			showImportDialog(uri, queryName(uri), null);
		} else if (requestCode == REQ_EXPORT) {
			try {
				OutputStream os = getContentResolver().openOutputStream(uri);
				if (os == null) {
					throw new IOException("Destination open nahi hui");
				}
				try {
					handler.exportTo(os);
				} finally {
					os.close();
				}
				toast(StringResourceManager.a().a((Context) this, R.string.ui_backup_saved_2));
			} catch (Exception e) {
				toast(StringResourceManager.a().a((Context) this, R.string.ui_export_failed, e.getMessage()));
			}
		}
	}

	// ------------------------------------------------------------
	// Import
	// ------------------------------------------------------------

	private void showImportDialog(final Uri uri, final String name, String error) {
		LinearLayout box = new LinearLayout(this);
		box.setOrientation(LinearLayout.VERTICAL);
		box.setPadding(dp(24), dp(8), dp(24), 0);

		if (error != null) {
			TextView t = new TextView(this);
			t.setText(StringResourceManager.a().a((Context) this, R.string.ui_import_failed, error));
			t.setTextColor(0xFFE57373);
			t.setPadding(0, 0, 0, dp(8));
			box.addView(t);
		}

		final EditText etStore = field(box, "Keystore password", true, null);
		final EditText etAlias = field(box, "Key alias (optional if only one key)", false, null);
		final EditText etKey = field(box, "Key password (optional, defaults to keystore password)",
		true, null);

		final AlertDialog dlg = new MaterialAlertDialogBuilder(this)
		.setTitle(StringResourceManager.a().a((Context) this, R.string.ui_import, name))
		.setView(scroll(box))
		.setNegativeButton(StringResourceManager.a().a((Context) this, R.string.cancel), null)
		.setPositiveButton(StringResourceManager.a().a((Context) this, R.string.ui_import_2), null)
		.create();
		dlg.show();

		dlg.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				String sp = etStore.getText().toString();
				if (sp.length() == 0) {
					etStore.setError(StringResourceManager.a().a(ManageKeystoreActivity.this, R.string.ui_required));
					return;
				}
				dlg.dismiss();
				runImport(uri, name, sp, etAlias.getText().toString().trim(),
				etKey.getText().toString());
			}
		});
	}

	private void runImport(final Uri uri, final String name, final String storePass,
	final String alias, final String keyPass) {

		final AlertDialog busy = busyDialog("Checking keystore...");
		new Thread(new Runnable() {
			@Override
			public void run() {
				String err = null;
				KeystoreUtil.KeyMaterial km = null;
				try {
					InputStream in = getContentResolver().openInputStream(uri);
					if (in == null) {
						throw new IOException("File open nahi hui");
					}
					km = handler.importKeystore(in, name, storePass, alias, keyPass);
				} catch (Throwable t) {
					err = t.getMessage() != null ? t.getMessage() : t.getClass().getSimpleName();
				}

				final String fErr = err;
				final KeystoreUtil.KeyMaterial fKm = km;
				runOnUiThread(new Runnable() {
					@Override
					public void run() {
						if (isFinishing()) {
							return;
						}
						busy.dismiss();
						if (fErr != null) {
							showImportDialog(uri, name, fErr);
						} else {
							refresh();
							toast(StringResourceManager.a().a(ManageKeystoreActivity.this, R.string.ui_keystore_imported_alias, fKm.alias));
						}
					}
				});
			}
		}).start();
	}

	// ------------------------------------------------------------
	// Create
	// ------------------------------------------------------------

	private void showCreateDialog(String error) {
		LinearLayout box = new LinearLayout(this);
		box.setOrientation(LinearLayout.VERTICAL);
		box.setPadding(dp(24), dp(8), dp(24), 0);

		if (error != null) {
			TextView t = new TextView(this);
			t.setText(error);
			t.setTextColor(0xFFE57373);
			t.setPadding(0, 0, 0, dp(8));
			box.addView(t);
		}

		final EditText etAlias = field(box, "Key alias", false, "key0");
		final EditText etPass = field(box, "Password (min 6 characters)", true, null);
		final EditText etPass2 = field(box, "Confirm password", true, null);
		final EditText etName = field(box, "Your name / app name (CN)", false, null);
		final EditText etOrg = field(box, "Organization (optional)", false, null);
		final EditText etCountry = field(box, "Country code, e.g. IN (optional)", false, null);
		final EditText etYears = field(box, "Validity in years (Google Play needs 25+)", false, "30");
		etYears.setInputType(InputType.TYPE_CLASS_NUMBER);

		final AlertDialog dlg = new MaterialAlertDialogBuilder(this)
		.setTitle(StringResourceManager.a().a((Context) this, R.string.ui_create_new_keystore))
		.setView(scroll(box))
		.setNegativeButton(StringResourceManager.a().a((Context) this, R.string.cancel), null)
		.setPositiveButton(StringResourceManager.a().a((Context) this, R.string.common_word_create), null)
		.create();
		dlg.show();

		dlg.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				String alias = etAlias.getText().toString().trim();
				String pass = etPass.getText().toString();
				String pass2 = etPass2.getText().toString();
				String cn = etName.getText().toString().trim();
				String org = etOrg.getText().toString().trim();
				String country = etCountry.getText().toString().trim();

				if (alias.length() == 0) {
					etAlias.setError(StringResourceManager.a().a(ManageKeystoreActivity.this, R.string.ui_required));
					return;
				}
				if (pass.length() < 6) {
					etPass.setError(StringResourceManager.a().a(ManageKeystoreActivity.this, R.string.ui_at_least_6_characters));
					return;
				}
				if (!pass.equals(pass2)) {
					etPass2.setError(StringResourceManager.a().a(ManageKeystoreActivity.this, R.string.ui_passwords_do_not_match));
					return;
				}
				if (cn.length() == 0) {
					etName.setError(StringResourceManager.a().a(ManageKeystoreActivity.this, R.string.ui_required));
					return;
				}
				if (country.length() != 0 && country.length() != 2) {
					etCountry.setError(StringResourceManager.a().a(ManageKeystoreActivity.this, R.string.ui_2_letters_e_g_in));
					return;
				}
				int years;
				try {
					years = Integer.parseInt(etYears.getText().toString().trim());
				} catch (NumberFormatException e) {
					etYears.setError(StringResourceManager.a().a(ManageKeystoreActivity.this, R.string.ui_number));
					return;
				}
				if (years < 1 || years > 100) {
					etYears.setError("1 - 100");
					return;
				}

				dlg.dismiss();
				runCreate(alias, pass, KeystoreUtil.buildDn(cn, org, null, country), years);
			}
		});
	}

	private void runCreate(final String alias, final String pass, final String dn, final int years) {
		final AlertDialog busy = busyDialog("Creating keystore...\n"
		+ "Generating a 2048-bit key can take a few seconds.");
		new Thread(new Runnable() {
			@Override
			public void run() {
				String err = null;
				try {
					handler.createKeystore(alias, pass, dn, years);
				} catch (Throwable t) {
					err = t.getMessage() != null ? t.getMessage() : t.getClass().getSimpleName();
				}

				final String fErr = err;
				runOnUiThread(new Runnable() {
					@Override
					public void run() {
						if (isFinishing()) {
							return;
						}
						busy.dismiss();
						if (fErr != null) {
							showCreateDialog("Create failed: " + fErr);
						} else {
							refresh();
							new MaterialAlertDialogBuilder(ManageKeystoreActivity.this)
							.setTitle(StringResourceManager.a().a(ManageKeystoreActivity.this, R.string.ui_keystore_created))
							.setMessage(StringResourceManager.a().a(ManageKeystoreActivity.this, R.string.ui_use_export_backup_now_and_keep))
							.setPositiveButton(StringResourceManager.a().a(ManageKeystoreActivity.this, R.string.ui_ok), null)
							.show();
						}
					}
				});
			}
		}).start();
	}

	// ------------------------------------------------------------
	// Remove
	// ------------------------------------------------------------

	private void confirmRemove() {
		new MaterialAlertDialogBuilder(this)
		.setTitle(StringResourceManager.a().a((Context) this, R.string.ui_remove_keystore))
		.setMessage(StringResourceManager.a().a((Context) this, R.string.ui_this_deletes_the_keystore_and_its))
		.setNegativeButton(StringResourceManager.a().a((Context) this, R.string.cancel), null)
		.setPositiveButton(StringResourceManager.a().a((Context) this, R.string.remove), new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				handler.clear();
				refresh();
			}
		})
		.show();
	}

	// ------------------------------------------------------------
	// helpers
	// ------------------------------------------------------------

	private EditText field(LinearLayout parent, String hint, boolean password, String initial) {
		EditText e = new EditText(this);
		e.setHint(hint);
		e.setInputType(password
		? (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD)
		: InputType.TYPE_CLASS_TEXT);
		if (initial != null) {
			e.setText(initial);
		}
		parent.addView(e, new LinearLayout.LayoutParams(
		ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
		return e;
	}

	private ScrollView scroll(View child) {
		ScrollView sv = new ScrollView(this);
		sv.addView(child);
		return sv;
	}

	private AlertDialog busyDialog(String message) {
		return new MaterialAlertDialogBuilder(this)
		.setMessage(message)
		.setCancelable(false)
		.show();
	}

	private String queryName(Uri uri) {
		String n = null;
		Cursor c = null;
		try {
			c = getContentResolver().query(uri, new String[] {OpenableColumns.DISPLAY_NAME},
			null, null, null);
			if (c != null && c.moveToFirst()) {
				n = c.getString(0);
			}
		} catch (Throwable ignored) {
		} finally {
			if (c != null) {
				c.close();
			}
		}
		if (n == null || n.length() == 0) {
			n = uri.getLastPathSegment();
		}
		return n == null ? "keystore" : n;
	}

	private int dp(int v) {
		return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
	}

	private void toast(String s) {
		Toast.makeText(this, s, Toast.LENGTH_LONG).show();
	}
}
