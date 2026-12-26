package com.nexusteam.blacklogics.manage.view;

import com.nexusteam.internal.ez;
import com.nexusteam.internal.kq;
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
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ProjectFileBean;
import com.nexusteam.internal.lib.base.BaseAppCompatActivity;
import java.util.ArrayList;

public class PresetSettingActivity extends BaseAppCompatActivity implements View.OnClickListener {


    /** Set false to always use the static palette. */
    private static final boolean USE_DYNAMIC_COLORS = true;

    private View root;
    private AppBarLayout appBar;
    private View vscroll;
    private ExtendedFloatingActionButton fab;

    ImageView f1379a;
    ImageView b;
    ImageView c;
    TextView d;
    int e;
    ArrayList<ProjectFileBean> g;
    int f = 0;
    boolean h = false;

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
        setContentView(R.layout.manage_screen_activity_add_view_preset_setting_m3);
        setupShell();
        setBarTitle(kq.a().a(getApplicationContext(), R.string.preset_setting_title));
        this.e = getIntent().getIntExtra("request_code", -1);
        if (getIntent().hasExtra("edit_mode")) {
            this.h = true;
        }
        this.f1379a = (ImageView) findViewById(R.id.btn_left);
        this.f1379a.setOnClickListener(this);
        this.b = (ImageView) findViewById(R.id.btn_right);
        this.b.setOnClickListener(this);
        this.c = (ImageView) findViewById(R.id.img_activity);
        this.d = (TextView) findViewById(R.id.tv_activity_name);
        if (this.e == 276) {
            this.g = ez.a();
        } else if (this.e == 277) {
            this.g = ez.b();
        } else {
            this.g = ez.c();
        }
        setSaveLabel(kq.a().a(getApplicationContext(), R.string.common_word_import));
        View okBtn = findViewById(R.id.fab_save);
        if (okBtn != null) okBtn.setOnClickListener(this);
        e(this.g.get(this.f).presetName);
    }

    @Override
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.btn_left) {
            if (this.f == 0) {
                this.f = this.g.size() - 1;
            } else {
                this.f--;
            }
            e(this.g.get(this.f).presetName);
            return;
        }
        if (id == R.id.btn_right) {
            if (this.f == this.g.size() - 1) {
                this.f = 0;
            } else {
                this.f++;
            }
            e(this.g.get(this.f).presetName);
            return;
        }
        if (id == R.id.common_dialog_cancel_button) {
            setResult(0);
            finish();
        } else {
            if (id != R.id.fab_save) {
                return;
            }
            if (!this.h) {
                d();
            } else {
                c();
            }
        }
    }

    private void c() {
        new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                .setTitle(kq.a().a(getApplicationContext(), R.string.preset_setting_title))
                .setIcon(R.drawable.ic_detail_setting_48dp)
                .setCancelable(false)
                .setMessage(kq.a().a(getApplicationContext(), R.string.preset_setting_edit_warning))
                .setNegativeButton(R.string.common_word_cancel, null)
                .setPositiveButton(R.string.common_word_ok,
                        new android.content.DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(android.content.DialogInterface dialog, int which) {
                                PresetSettingActivity.this.d();
                            }
                        })
                .show();
    }

    public void d() {
        Intent intent = new Intent();
        intent.putExtra("preset_data", this.g.get(this.f));
        setResult(-1, intent);
        finish();
    }

    private void e(String str) {
        int iD;
        switch (this.e) {
            case 276:
                iD = ez.d(str);
                break;
            case 277:
                iD = ez.e(str);
                break;
            case 278:
                iD = ez.f(str);
                break;
            default:
                iD = -1;
                break;
        }
        // ez.d/e/f unknown naam par -1 deta hai -> setImageResource(-1) crash karta tha
        // (Resources$NotFoundException). 0/-1 par image clear kar dete hain.
        if (iD > 0) {
            this.c.setImageResource(iD);
        } else {
            this.c.setImageDrawable(null);
        }
        this.d.setText(str);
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
                    setResult(0);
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
