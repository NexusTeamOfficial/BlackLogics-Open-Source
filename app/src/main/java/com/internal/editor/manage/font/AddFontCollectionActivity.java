package com.nexusteam.internal.editor.manage.font;

import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

//import com.google.android.gms.analytics.HitBuilders;
import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.beans.ProjectResourceBean;
import com.nexusteam.internal.fc;
import com.nexusteam.internal.fe;
import com.nexusteam.internal.ki;
import com.nexusteam.internal.kq;
import com.nexusteam.internal.kz;
import com.nexusteam.internal.lib.base.BaseDialogActivity;
import com.nexusteam.internal.lib.ui.EasyDeleteEditText;
import com.nexusteam.internal.lo;

import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import android.content.Context;
import android.content.res.Configuration;
import com.google.android.material.color.DynamicColors;
import com.nexusteam.blacklogics.lib.language.LanguageManager;

public class AddFontCollectionActivity extends BaseDialogActivity implements View.OnClickListener {

    private static final int REQ_PICK_FONT = 229;

    private String scId;
    private int requestCode;
    private EditText nameInput;
    private EasyDeleteEditText nameContainer;
    private lo nameValidator;
    private ImageView filePicker;
    private TextView preview;
    private TextView collectionLabel;
    private CheckBox collectionChk;
    private boolean fontLoaded;
    private ArrayList<ProjectResourceBean> fonts;
    private ProjectResourceBean editTarget;

    private boolean editMode = false;
    private Uri pickedUri = null;

    
    private static final boolean USE_DYNAMIC_COLORS = true;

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
        if (USE_DYNAMIC_COLORS) {
            DynamicColors.applyToActivityIfAvailable(this);
        }
        super.onCreate(savedInstanceState);
        a(kq.a().a(this, R.string.design_manager_font_title_add_font));
        b(kq.a().a(this, R.string.common_word_save));
        c(kq.a().a(this, R.string.common_word_cancel));
        setContentView(R.layout.manage_font_add_m3);

        Intent intent = getIntent();
        scId = intent.getStringExtra("sc_id");
        fonts = intent.getParcelableArrayListExtra("fonts");
        requestCode = intent.getIntExtra("request_code", -1);
        editTarget = (ProjectResourceBean) intent.getParcelableExtra("edit_target");
        if (editTarget != null) editMode = true;

        collectionChk = (CheckBox) findViewById(R.id.chk_collection);
        collectionChk.setVisibility(View.GONE);
        collectionLabel = (TextView) findViewById(R.id.tv_collection);
        collectionLabel.setVisibility(View.GONE);
        nameContainer = (EasyDeleteEditText) findViewById(R.id.ed_input);
        filePicker = (ImageView) findViewById(R.id.select_file);
        preview = (TextView) findViewById(R.id.font_preview);

        nameInput = nameContainer.getEditText();
        nameContainer.setHint(kq.a().a(this, R.string.design_manager_font_hint_enter_font_name));
        nameValidator = new lo(this, nameContainer.getTextInputLayout(), fc.b, allFontNames());
        nameInput.setPrivateImeOptions("defaultInputmode=english;");

        preview.setText(kq.a().a(this, R.string.design_manager_font_description_look_like_this));
        collectionLabel.setText(kq.a().a(this, R.string.design_manager_title_add_to_collection));

        filePicker.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (ki.a()) return;
                openFontPicker();
            }
        });

        this.Q.setOnClickListener(this);
        this.ABC.setOnClickListener(this);

        if (editMode) {
            a(kq.a().a(this, R.string.design_manager_font_title_edit_font_name));
            nameValidator = new lo(this, nameContainer.getTextInputLayout(), fc.b, allFontNames(), editTarget.resName);
            nameInput.setText(editTarget.resName);
            preview.setTypeface(Typeface.createFromFile(resourcePath(editTarget)));
        }
    }

    @Override
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.common_dialog_cancel_button) {
            finish();
        } else if (id == R.id.common_dialog_ok_button) {
            try {
                handleSave();
            } catch (Throwable t) {
                t.printStackTrace();
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
       // this.J.setScreenName(getClass().getSimpleName());
       // this.J.send(new HitBuilders.ScreenViewBuilder().build());
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_PICK_FONT && filePicker != null && resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri == null) return;
            this.pickedUri = uri;
            try {
                String path = kz.a(this, this.pickedUri);
                if (path == null) return;
                path.substring(path.lastIndexOf("."));
                this.fontLoaded = true;
                preview.setTypeface(Typeface.createFromFile(path));
                if (nameInput.getText() == null || nameInput.getText().length() <= 0) {
                    int sepIdx = path.lastIndexOf("/");
                    int extIdx = path.lastIndexOf(".");
                    if (extIdx <= 0) extIdx = path.length();
                    nameInput.setText(path.substring(sepIdx + 1, extIdx));
                }
                preview.setVisibility(View.VISIBLE);
            } catch (Exception e) {
                this.fontLoaded = false;
                preview.setVisibility(View.GONE);
                e.printStackTrace();
            }
        }
    }

    protected boolean validate(lo validator) {
        if (!validator.a()) return false;
        if ((fontLoaded && pickedUri != null) || editMode) return true;
        filePicker.startAnimation(AnimationUtils.loadAnimation(this, R.anim.ani_1));
        return false;
    }

    private void handleSave() throws Throwable {
        if (!validate(nameValidator)) return;
        ProjectResourceBean bean = new ProjectResourceBean(
                ProjectResourceBean.PROJECT_RES_TYPE_FILE,
                nameInput.getText().toString(),
                pickedUri != null ? pickedUri.getPath() : (editTarget != null ? editTarget.resFullName : ""));
        Intent result = new Intent();
        result.putExtra("resource_bean", bean);
        setResult(android.app.Activity.RESULT_OK, result);
        finish();
    }

    private void openFontPicker() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        startActivityForResult(
                Intent.createChooser(intent,
                        kq.a().a(this, R.string.common_word_choose)),
                REQ_PICK_FONT);
    }

    private ArrayList<String> allFontNames() {
        ArrayList<String> names = new ArrayList<>();
        names.add("app_icon");
        for (ProjectResourceBean bean : fonts) {
            names.add(bean.resName);
        }
        return names;
    }

    private String resourcePath(ProjectResourceBean bean) {
        return fe.w() + File.separator + "font" + File.separator
                + "data" + File.separator + bean.resFullName;
    }
}