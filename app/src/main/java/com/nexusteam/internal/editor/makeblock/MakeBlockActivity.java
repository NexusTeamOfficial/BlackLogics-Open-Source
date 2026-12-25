package com.nexusteam.internal.editor.makeblock;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.util.Pair;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.color.DynamicColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.BlockMakerLayout;
import com.nexusteam.internal.BlockStorage;
import com.nexusteam.internal.StringResourceManager;
import com.nexusteam.internal.beans.ProjectFileBean;
import com.nexusteam.internal.ki;
import com.nexusteam.internal.lib.base.BaseAppCompatActivity;
import com.nexusteam.internal.ma;

import java.util.ArrayList;

/**
 * "Create more block" screen (Material 3).
 *
 * Intent extras and result are unchanged:
 *   in : "sc_id", "activityName", "project_file"
 *   out: RESULT_OK with "block_name" and "block_spec" after the block was created.
 *
 * The editor itself is {@link BlockMakerLayout} (shared with the "More block" tab of
 * AddEventActivity); this class only provides the toolbar, the Create button and the
 * leave-without-saving confirmation.
 *
 * Theme: @style/Theme.AppCompatManager (Material 3 DayNight, NoActionBar) in the manifest.
 * Java 7 source level, no lambdas.
 */
public class MakeBlockActivity extends BaseAppCompatActivity {

    private static final boolean USE_DYNAMIC_COLORS = true;
    /** Set to false if the base activity manages the window itself (falls back to fitsSystemWindows). */
    private static final boolean EDGE_TO_EDGE = true;

    String f1118a;                 // sc_id
    ProjectFileBean b;             // project file
    LinearLayout c;                // container of the editor
    BlockMakerLayout d;            // the block editor
    private MaterialToolbar e;
    String activityName;

    private View rootView;
    private AppBarLayout appBar;
    private MaterialButton createButton;

    @Override
    public void onCreate(Bundle bundle) {
        if (USE_DYNAMIC_COLORS) com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
        super.onCreate(bundle);
        if (!super.n()) {
            finish();
        }

        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        if (EDGE_TO_EDGE) {
            WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
            boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                    == Configuration.UI_MODE_NIGHT_YES;
            WindowInsetsControllerCompat bars =
                    WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
            bars.setAppearanceLightStatusBars(!night);
            bars.setAppearanceLightNavigationBars(!night);
        }

        setContentView(R.layout.make_block_m3);

        if (bundle == null) {
            this.f1118a = getIntent().getStringExtra("sc_id");
            this.activityName = getIntent().getStringExtra("activityName");
            this.b = (ProjectFileBean) getIntent().getParcelableExtra("project_file");
        } else {
            this.f1118a = bundle.getString("sc_id");
            this.activityName = bundle.getString("activityName");
            this.b = (ProjectFileBean) bundle.getParcelable("project_file");
        }

        rootView = findViewById(R.id.root);
        appBar = (AppBarLayout) findViewById(R.id.app_bar);
        this.e = (MaterialToolbar) findViewById(R.id.toolbar);
        createButton = (MaterialButton) findViewById(R.id.create_button);

        setupInsets();

        setSupportActionBar(this.e);
        getSupportActionBar().setTitle((CharSequence) StringResourceManager.a().a(getApplicationContext(),
                (int) R.string.logic_editor_more_block_actionbar_title_create_more_block));
        if (this.activityName != null && this.activityName.length() > 0) {
            getSupportActionBar().setSubtitle(this.activityName);
        }
        getSupportActionBar().setHomeButtonEnabled(true);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        this.e.setNavigationOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                if (!ki.a()) {
                    MakeBlockActivity.this.onBackPressed();
                }
            }
        });

        this.d = new BlockMakerLayout(this);
        this.d.setFuncNameValidator(ma.a(this.f1118a).b(this.b));
        this.c = (LinearLayout) findViewById(R.id.makeblock_view);
        // fill the container so the form scrolls and the preview stays on top
        this.c.addView(this.d, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT));

        createButton.setText(StringResourceManager.a().a(getApplicationContext(),
                (int) R.string.common_word_create));
        createButton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                if (!ki.a()) {
                    MakeBlockActivity.this.createBlock();
                }
            }
        });
    }

    private void setupInsets() {
        if (!EDGE_TO_EDGE) {
            rootView.setFitsSystemWindows(true);
            return;
        }
        ViewCompat.setOnApplyWindowInsetsListener(rootView, new OnApplyWindowInsetsListener() {
            @NonNull
            @Override
            public WindowInsetsCompat onApplyWindowInsets(@NonNull View v,
                                                          @NonNull WindowInsetsCompat insets) {
                Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                        | WindowInsetsCompat.Type.displayCutout());
                Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
                appBar.setPadding(0, sb.top, 0, 0);
                rootView.setPadding(sb.left, 0, sb.right, Math.max(sb.bottom, ime.bottom));
                return insets;
            }
        });
    }

    @Override
    public void onSaveInstanceState(Bundle bundle) {
        bundle.putString("sc_id", this.f1118a);
        bundle.putString("activityName", this.activityName);
        bundle.putParcelable("project_file", this.b);
        super.onSaveInstanceState(bundle);
    }

    /** Same checks and result as the old toolbar "Create" action. */
    private void createBlock() {
        if (this.d.isEmpty()) {
            Snackbar.make(rootView, StringResourceManager.a().a(getApplicationContext(),
                    (int) R.string.logic_editor_message_name_requied), Snackbar.LENGTH_SHORT)
                    .setAnchorView(createButton).show();
            return;
        }
        if (this.d.isValid()) {
            Pair<String, String> blockInformation = this.d.getBlockInformation();
            String blockName = (String) blockInformation.first;
            String blockSpec = (String) blockInformation.second;

            saveMoreBlockToRepository(blockName, blockSpec);

            Intent intent = new Intent();
            intent.putExtra("block_name", blockName);
            intent.putExtra("block_spec", blockSpec);
            setResult(-1, intent);
            finish();
        }
        // not valid: BlockMakerLayout.isValid() already told the user what is wrong
    }

    // Toasts (not Snackbars) on purpose: the screen closes right after saving.
    private void saveMoreBlockToRepository(final String blockName, final String blockSpec) {
        try {
            String key = this.activityName + ".java";

            ArrayList<Pair<String, String>> existingFunctions = BlockStorage.loadFunctions(key);
            if (existingFunctions == null) {
                existingFunctions = new ArrayList<Pair<String, String>>();
            }

            for (Pair<String, String> func : existingFunctions) {
                String existingName = func.first;
                if (blockName.equals(existingName)) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(MakeBlockActivity.this,
                                    StringResourceManager.a().a(MakeBlockActivity.this,
                                            R.string.ui_error_saving_function_already_exists),
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
                    return;
                }
            }

            existingFunctions.add(new Pair<String, String>(blockName, blockSpec));
            BlockStorage.saveFunctions(key, existingFunctions);

            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Toast.makeText(MakeBlockActivity.this,
                            StringResourceManager.a().a(MakeBlockActivity.this,
                                    R.string.ui_function_saved_successfully, blockName),
                            Toast.LENGTH_SHORT).show();
                }
            });

        } catch (final Exception e) {
            e.printStackTrace();
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Toast.makeText(MakeBlockActivity.this,
                            StringResourceManager.a().a(MakeBlockActivity.this,
                                    R.string.ui_error_saving_function, e.getMessage()),
                            Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (!super.n()) {
            finish();
        }
    }

    @Override
    public void onBackPressed() {
        if (this.d.isEmpty()) {
            super.onBackPressed();
        } else {
            a();
        }
    }

    /** "Leave without saving?" confirmation. */
    private void a() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(StringResourceManager.a().a(getApplicationContext(),
                        (int) R.string.logic_editor_more_block_dialog_message_confirm_goback))
                .setIcon(R.drawable.exit_96)
                .setMessage(StringResourceManager.a().a(getApplicationContext(),
                        (int) R.string.logic_editor_more_block_dialog_description_goback))
                .setNegativeButton(StringResourceManager.a().a(getApplicationContext(),
                        (int) R.string.common_word_cancel), null)
                .setPositiveButton(StringResourceManager.a().a(getApplicationContext(),
                        (int) R.string.common_word_goback), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (!ki.a()) {
                            MakeBlockActivity.this.finish();
                        }
                    }
                })
                .show();
    }
}
