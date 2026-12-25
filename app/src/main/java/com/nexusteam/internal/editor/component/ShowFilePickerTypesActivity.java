package com.nexusteam.internal.editor.component;

import com.nexusteam.internal.StringResourceManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.content.res.Configuration;
import androidx.annotation.NonNull;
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
import android.view.View;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.lib.base.BaseAppCompatActivity;


public class ShowFilePickerTypesActivity extends BaseAppCompatActivity implements View.OnClickListener {

    RadioGroup f1104a;

    public void onCreate(Bundle bundle) {
        com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
        super.onCreate(bundle);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat bars =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        bars.setAppearanceLightStatusBars(!night);
        bars.setAppearanceLightNavigationBars(!night);

        setContentView(R.layout.show_file_picker_types);
        setupShell();
        setBarTitle(StringResourceManager.a().a((Context) this,
                (int) R.string.component_file_picker_title_select_mime_type));
        setSaveLabel(StringResourceManager.a().a(getApplicationContext(),
                (int) R.string.common_word_select));
        this.f1104a = (RadioGroup) findViewById(R.id.radio_group);
        ((RadioButton) findViewById(R.id.radio_all)).setText(StringResourceManager.a().a((Context) this, (int) R.string.component_file_picker_title_select_mime_type_all_files));
        ((RadioButton) findViewById(R.id.radio_image)).setText(StringResourceManager.a().a((Context) this, (int) R.string.component_file_picker_title_select_mime_type_image_files));
        ((RadioButton) findViewById(R.id.radio_audio)).setText(StringResourceManager.a().a((Context) this, (int) R.string.component_file_picker_title_select_mime_type_audio_files));
        ((RadioButton) findViewById(R.id.radio_text)).setText(StringResourceManager.a().a((Context) this, (int) R.string.component_file_picker_title_select_mime_type_text_files));

    }

    public void onResume() {
        super.onResume();


    }

    public void onClick(View view) {
        String str;
        int id = view.getId();
        if (id == R.id.fab_save) {
            if (this.f1104a.getCheckedRadioButtonId() == R.id.radio_all) {
                str = "*/*";
            } else if (this.f1104a.getCheckedRadioButtonId() == R.id.radio_image) {
                str = "image/*";
            } else {
                str = this.f1104a.getCheckedRadioButtonId() == R.id.radio_audio ? "audio/*" : "text/*";
            }
            Intent intent = new Intent();
            intent.putExtra("mime_type", str);
            setResult(-1, intent);
            finish();
        }
    }

    // ------------------------------------------------------------------ Material You chrome

    private void setupShell() {
        MaterialToolbar toolbar = (MaterialToolbar) findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setNavigationOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    finish();
                }
            });
        }
        final ExtendedFloatingActionButton fab =
                (ExtendedFloatingActionButton) findViewById(R.id.fab_save);
        if (fab != null) fab.setOnClickListener(this);

        final View root = findViewById(R.id.root);
        final AppBarLayout appBar = (AppBarLayout) findViewById(R.id.app_bar);
        final View vscroll = findViewById(R.id.vscroll);
        if (root == null || appBar == null || vscroll == null) return;

        ViewCompat.setOnApplyWindowInsetsListener(root, new OnApplyWindowInsetsListener() {
            @NonNull
            @Override
            public WindowInsetsCompat onApplyWindowInsets(@NonNull View v, @NonNull WindowInsetsCompat insets) {
                Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                        | WindowInsetsCompat.Type.displayCutout());
                appBar.setPadding(sb.left, sb.top, sb.right, 0);
                vscroll.setPadding(0, 0, 0, sb.bottom);
                if (fab != null) {
                    androidx.coordinatorlayout.widget.CoordinatorLayout.LayoutParams lp =
                            (androidx.coordinatorlayout.widget.CoordinatorLayout.LayoutParams) fab.getLayoutParams();
                    lp.bottomMargin = Math.round(16 * getResources().getDisplayMetrics().density) + sb.bottom;
                    lp.rightMargin = Math.round(16 * getResources().getDisplayMetrics().density) + sb.right;
                    fab.setLayoutParams(lp);
                }
                return insets;
            }
        });
    }

    private void setBarTitle(String title) {
        MaterialToolbar toolbar = (MaterialToolbar) findViewById(R.id.toolbar);
        if (toolbar != null) toolbar.setTitle(title);
    }

    private void setSaveLabel(String label) {
        ExtendedFloatingActionButton fab =
                (ExtendedFloatingActionButton) findViewById(R.id.fab_save);
        if (fab != null) fab.setText(label);
    }
}
