package com.nexusteam.blacklogics.themepack;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.nexusteam.blacklogics.R;

import java.io.File;

/**
 * Theme pack import / export screen (Material 3).
 *
 * - Export: abhi active theme ki ek .bltheme file banti hai
 *   (getExternalFilesDir(null)/theme_exports/&lt;id&gt;-v&lt;version&gt;.bltheme) aur share sheet khulta hai.
 * - Import: file picker se .bltheme choose karke theme install + active ho jaata hai.
 */
public class ThemeTransferActivity extends AppCompatActivity {

    private static final int REQ_IMPORT = 5501;
    private static final String AUTHORITY = "com.nexusteam.blacklogics.provider";

    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.theme_transfer_m3);

        MaterialToolbar toolbar = (MaterialToolbar) findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setTitle("Theme packs");
            toolbar.setNavigationOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    finish();
                }
            });
        }

        status = (TextView) findViewById(R.id.status);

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

        showStatus(currentThemeLine());
    }

    private String currentThemeLine() {
        try {
            ThemePackManager m = ThemePackManager.get(this);
            ThemePack p = m.getActiveTheme();
            if (p == null) return "No theme active right now.";
            return "Active theme: " + p.name + " (v" + p.version + ")";
        } catch (Throwable t) {
            return "";
        }
    }

    private void showStatus(String s) {
        if (status != null) status.setText(s);
    }

    // ------------------------------------------------------------------

    private void doExport() {
        try {
            ThemePackManager m = ThemePackManager.get(this);
            String id = m.getActiveThemeId();
            if (id == null || id.length() == 0) {
                showStatus("Koi theme active nahi hai.");
                return;
            }
            File f = ThemePackTransfer.exportTheme(this, id);
            if (f == null) {
                showStatus("Export fail: " + id);
                return;
            }
            showStatus("Exported: " + f.getAbsolutePath());
            share(f);
        } catch (Throwable t) {
            showStatus("Export fail");
        }
    }

    private void share(File f) {
        try {
            Uri uri = FileProvider.getUriForFile(this, AUTHORITY, f);
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("application/octet-stream");
            send.putExtra(Intent.EXTRA_STREAM, uri);
            send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(send, "Share theme pack"));
        } catch (Throwable t) {
            // share sheet na khule to bhi file save ho chuki hai — path status me dikh raha hai
        }
    }

    private void pickFile() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("*/*");
            startActivityForResult(i, REQ_IMPORT);
        } catch (Throwable t) {
            showStatus("File picker nahi khula");
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQ_IMPORT || resultCode != RESULT_OK || data == null) return;
        Uri uri = data.getData();
        if (uri == null) return;
        showStatus("Importing...");
        String id = ThemePackTransfer.importTheme(this, uri);
        if (id == null) {
            showStatus("Import fail — valid .bltheme file choose karo.");
        } else {
            showStatus("Imported & active: " + id);
            recreate();
        }
    }
}
