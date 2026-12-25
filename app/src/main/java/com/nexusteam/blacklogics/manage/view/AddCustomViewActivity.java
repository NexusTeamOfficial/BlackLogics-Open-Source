package com.nexusteam.blacklogics.manage.view;

import com.nexusteam.internal.ez;
import com.nexusteam.internal.fc;
import com.nexusteam.internal.ke;
import com.nexusteam.internal.kq;
import com.nexusteam.internal.ActivityNameValidator;
import android.content.Intent;
import android.os.Bundle;
import android.content.res.Configuration;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.color.DynamicColors;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import androidx.annotation.NonNull;
import com.google.android.material.textfield.TextInputLayout;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ProjectFileBean;
import com.nexusteam.internal.beans.ViewBean;
import com.nexusteam.internal.lib.base.BaseAppCompatActivity;
import java.util.ArrayList;

public class AddCustomViewActivity extends BaseAppCompatActivity implements View.OnClickListener {


    /** Set false to always use the static palette. */
    private static final boolean USE_DYNAMIC_COLORS = true;

    private View root;
    private AppBarLayout appBar;
    private View vscroll;
    private ExtendedFloatingActionButton fab;

    private EditText f1351a;
    private TextView b;
    private ArrayList<String> c;
    private ActivityNameValidator d;
    private String e;

    @Override
    public void onCreate(Bundle bundle) {
        if (USE_DYNAMIC_COLORS) com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
        super.onCreate(bundle);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat bars =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        bars.setAppearanceLightStatusBars(!night);
        bars.setAppearanceLightNavigationBars(!night);
        setContentView(R.layout.manage_screen_custom_view_add_m3);
        setupShell();
        setBarTitle(kq.a().a(getApplicationContext(), R.string.design_manager_view_title_add_custom_view));
        setSaveLabel(kq.a().a(getApplicationContext(), R.string.common_word_add));
        this.c = getIntent().getStringArrayListExtra("screen_names");
        this.f1351a = (EditText) findViewById(R.id.ed_input);
        ((TextInputLayout) findViewById(R.id.ti_input)).setHint(kq.a().a(getApplicationContext(), R.string.design_manager_view_hint_enter_view_name));
        this.b = (TextView) findViewById(R.id.tv_desc);
        this.b.setText(kq.a().a(getApplicationContext(), R.string.design_manager_view_description_guide_use_custom_view));
        this.d = new ActivityNameValidator(this, (TextInputLayout) findViewById(R.id.ti_input), fc.b, this.c);
        this.f1351a.setPrivateImeOptions("defaultInputmode=english;");
        this.f1351a.setImeOptions(5);
        this.f1351a.setLines(1);
        View okBtn = findViewById(R.id.fab_save);
        View presetBtn = findViewById(R.id.btn_preset);
        if (okBtn != null) okBtn.setOnClickListener(this);
        if (presetBtn != null) presetBtn.setOnClickListener(this);
    }

    protected boolean a(ActivityNameValidator lqVar) {
        return lqVar.a();
    }

    @Override
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.common_dialog_cancel_button) {
            finish();
            return;
        }
        if (id != R.id.btn_preset) {
            if (id == R.id.fab_save && a(this.d)) {
                Intent intent = new Intent();
                intent.putExtra("project_file", new ProjectFileBean(1, this.f1351a.getText().toString()));
                if (this.e != null) {
                    intent.putExtra("preset_views", e(this.e));
                }
                setResult(-1, intent);
                snack(kq.a().a(getApplicationContext(), R.string.design_manager_message_add_complete));
                finish();
                return;
            }
            return;
        }
        Intent intent2 = new Intent(getApplicationContext(), (Class<?>) PresetSettingActivity.class);
        intent2.putExtra("request_code", 277);
        startActivityForResult(intent2, 277);
    }

    @Override
    public void onActivityResult(int i, int i2, Intent intent) {
        if (i == 277 && i2 == -1) {
            this.e = ((ProjectFileBean) intent.getParcelableExtra("preset_data")).presetName;
        }
    }

    private ArrayList<ViewBean> e(String str) {
        return ez.b(str);
    }

    // ------------------------------------------------------------------
    // Full-activity chrome
    // ------------------------------------------------------------------

    private void setupShell() {
        this.root = findViewById(R.id.root);
        this.appBar = (AppBarLayout) findViewById(R.id.app_bar);
        this.vscroll = findViewById(R.id.vscroll);
        this.fab = (ExtendedFloatingActionButton) findViewById(R.id.fab_save);
        applyInsets();

        MaterialToolbar toolbar = (MaterialToolbar) findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setNavigationOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    finish();
                }
            });
        }
    }

    private void applyInsets() {
        if (this.root == null || this.appBar == null || this.vscroll == null) return;
        ViewCompat.setOnApplyWindowInsetsListener(this.root, new OnApplyWindowInsetsListener() {
            @NonNull
            @Override
            public WindowInsetsCompat onApplyWindowInsets(@NonNull View v,
                                                          @NonNull WindowInsetsCompat insets) {
                Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                        | WindowInsetsCompat.Type.displayCutout());
                appBar.setPadding(sb.left, sb.top, sb.right, 0);
                vscroll.setPadding(0, 0, 0, sb.bottom);
                return insets;
            }
        });
    }

    private void setBarTitle(String title) {
        MaterialToolbar toolbar = (MaterialToolbar) findViewById(R.id.toolbar);
        if (toolbar != null) toolbar.setTitle(title);
    }

    private void setSaveLabel(String label) {
        if (this.fab != null) this.fab.setText(label);
    }

    private void snack(String message) {
        if (this.root != null) Snackbar.make(this.root, message, Snackbar.LENGTH_SHORT).show();
    }

}
