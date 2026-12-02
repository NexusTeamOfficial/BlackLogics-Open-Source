package com.nexusteam.sdk.code;
import com.nexusteam.internal.StringResourceManager;
import android.content.Context;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import com.nexusteam.blacklogics.R;
import com.nexusteam.blacklogics.utils.FileUtil;
import com.nexusteam.sdk.lib.code_editor.CodeEditorLayout;
import com.nexusteam.sdk.lib.code_editor.ColorScheme;

public class SrcCodeEditorLegacy extends Activity {
    private CodeEditorLayout codeEditor;
    private SharedPreferences sp;

    private final View.OnClickListener changeTextSize = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            if (v.getId() == R.id.code_editor_zoomin) {
                codeEditor.increaseTextSize();
            } else if (v.getId() == R.id.code_editor_zoomout) {
                codeEditor.decreaseTextSize();
            }
        }
    };

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sp = getSharedPreferences("code_editor_pref", 0);

        setContentView(R.layout.view_code);
        TextView tv_title = findViewById(R.id.text_title);
        codeEditor = findViewById(R.id.text_content);

        if (getIntent().hasExtra("java")) {
            codeEditor.start(ColorScheme.JAVA());
        } else if (getIntent().hasExtra("xml")) {
            codeEditor.start(ColorScheme.XML());
        }

        if (getIntent().hasExtra("title") && getIntent().hasExtra("content")) {
            tv_title.setText(getIntent().getStringExtra("title"));
            codeEditor.setText(FileUtil.readFile(getIntent().getStringExtra("content")));
        }

        findViewById(R.id.code_editor_zoomin).setOnClickListener(changeTextSize);
        findViewById(R.id.code_editor_zoomout).setOnClickListener(changeTextSize);

        codeEditor.onCreateOptionsMenu(findViewById(R.id.codeeditor_more_options));
        codeEditor.getEditText().setInputType(InputType.TYPE_CLASS_TEXT
            | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
    }

    @Override
    public void onBackPressed() {
        boolean exitConfirmationDialogEnabled = sp.getBoolean("exit_confirmation_dialog", false);
        if (exitConfirmationDialogEnabled) {
            new AlertDialog.Builder(this)
                .setTitle(StringResourceManager.a().a((Context) this, R.string.ui_save_changes))
                .setMessage(StringResourceManager.a().a((Context) this, R.string.ui_do_you_want_to_save_your))
                .setPositiveButton(R.string.common_word_save,
                    new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            FileUtil.writeFile(
                                getIntent().getStringExtra("content"), codeEditor.getText());
                            Toast
                                .makeText(
                                    SrcCodeEditorLegacy.this, StringResourceManager.a().a(SrcCodeEditorLegacy.this, R.string.ui_file_saved), Toast.LENGTH_SHORT)
                                .show();
                            finish();
                        }
                    })
                .setNeutralButton(StringResourceManager.a().a((Context) this, R.string.ui_discard),
                    new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            finish();
                        }
                    })
                .setNegativeButton(R.string.common_word_cancel, null)
                .show();
        } else {
            super.onBackPressed();

            FileUtil.writeFile(getIntent().getStringExtra("content"), codeEditor.getText());
            Toast.makeText(this, StringResourceManager.a().a((Context) this, R.string.ui_file_saved), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        codeEditor.onPause();
    }
}