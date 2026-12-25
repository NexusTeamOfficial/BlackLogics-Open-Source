package com.nexusteam.blacklogics.themepack;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.nexusteam.blacklogics.R;

import java.io.File;

/**
 * Theme packs — import / export screen (Material 3).
 *
 * Export: saves the active theme as a .bltheme file and opens the share sheet.
 * Import: pick a .bltheme file, it is validated, installed and made active.
 */
public class ThemeTransferActivity extends AppCompatActivity {

    private static final int REQ_IMPORT = 5501;
    private static final String AUTHORITY = "com.nexusteam.blacklogics.provider";

    private TextView status;
    private TextView activeLine;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemePackUi.applyDynamicColors(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.theme_transfer_m3);

        MaterialToolbar toolbar = (MaterialToolbar) findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setTitle(getString(R.string.tt_title));
            toolbar.setNavigationOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    finish();
                }
            });
        }

        status = (TextView) findViewById(R.id.status);
        activeLine = (TextView) findViewById(R.id.active_theme);

        MaterialButton export = (MaterialButton) findViewById(R.id.btn_export);
        if (export != null) {
            export.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    doExport();
                }
            });
        }

        MaterialButton importBtn = (MaterialButton) findViewById(R.id.btn_import);
        if (importBtn != null) {
            importBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    pickFile();
                }
            });
        }

        refreshActiveLine();
        showStatus(getString(R.string.tt_status_ready));
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshActiveLine();
    }

    private void refreshActiveLine() {
        if (activeLine == null) return;
        try {
            ThemePack p = ThemePackManager.get(this).getActiveTheme();
            activeLine.setText(p == null
                    ? getString(R.string.tt_active_none)
                    : getString(R.string.tt_active, p.name, p.version));
        } catch (Throwable t) {
            activeLine.setText("");
        }
    }

    private void showStatus(String s) {
        if (status != null) status.setText(s);
    }

    // ------------------------------------------------------------------

    private void doExport() {
        String id = "";
        try {
            ThemePackManager m = ThemePackManager.get(this);
            id = m.getActiveThemeId();
            if (id == null || id.length() == 0) {
                showStatus(getString(R.string.tt_export_none));
                return;
            }
            File f = ThemePackTransfer.exportTheme(this, id);
            if (f == null) {
                showStatus(getString(R.string.tt_export_failed, id));
                return;
            }
            showStatus(getString(R.string.tt_exported_to, f.getAbsolutePath()));
            share(f);
        } catch (Throwable t) {
            showStatus(getString(R.string.tt_export_failed, id == null ? "" : id));
        }
    }

    private void share(File f) {
        try {
            Uri uri = FileProvider.getUriForFile(this, AUTHORITY, f);
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("application/octet-stream");
            send.putExtra(Intent.EXTRA_STREAM, uri);
            send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(send, getString(R.string.tt_share_title)));
        } catch (Throwable t) {
            // share sheet could not open — the file is still saved, path is in the status text
        }
    }

    private void pickFile() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("*/*");
            startActivityForResult(i, REQ_IMPORT);
        } catch (Throwable t) {
            showStatus("Could not open the file picker.");
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQ_IMPORT || resultCode != RESULT_OK || data == null) return;
        Uri uri = data.getData();
        if (uri == null) return;
        showStatus(getString(R.string.tt_importing));
        String id = ThemePackTransfer.importTheme(this, uri);
        if (id == null) {
            String err = ThemePackTransfer.lastError;
            if (err == null || err.length() == 0) err = "Not a valid .bltheme file";
            showStatus(getString(R.string.tt_import_failed, err));
        } else {
            showStatus(getString(R.string.tt_imported, id));
            refreshActiveLine();
            recreate();
        }
    }
}
