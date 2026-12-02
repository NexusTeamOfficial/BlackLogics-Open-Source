package com.nexusteam.sdk.util;
import com.nexusteam.internal.StringResourceManager;
import com.nexusteam.blacklogics.R;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.Settings;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;

import com.developer.filepicker.controller.DialogSelectionListener;
import com.developer.filepicker.model.DialogConfigs;
import com.developer.filepicker.model.DialogProperties;
import com.developer.filepicker.view.FilePickerDialog;

import java.io.File;

public class UniversalFilePicker {

    public interface SimpleFileSelectionListener {
        void onFilesSelected(String[] paths);
    }

    public static void open(final Activity activity, String title, String[] extensions,
                            boolean multiMode, final SimpleFileSelectionListener listener) {

        if (!hasStoragePermission(activity)) {
            requestStoragePermission(activity);
            Toast.makeText(activity, StringResourceManager.a().a(activity, R.string.ui_storage_permission_required_2), Toast.LENGTH_LONG).show();
            return;
        }

        DialogProperties properties = new DialogProperties();
        properties.selection_mode = multiMode ? DialogConfigs.MULTI_MODE : DialogConfigs.SINGLE_MODE;
        properties.selection_type = DialogConfigs.FILE_SELECT;
        properties.root = new File(DialogConfigs.DEFAULT_DIR);
        properties.offset = new File(DialogConfigs.DEFAULT_DIR);
        properties.error_dir = new File(DialogConfigs.DEFAULT_DIR);
        properties.extensions = extensions;
        properties.show_hidden_files = false;

        FilePickerDialog dialog = new FilePickerDialog(activity, properties);
        dialog.setTitle(title);
        dialog.setPositiveBtnName("Select");
        dialog.setNegativeBtnName("Cancel");
        
        try {
            dialog.setDialogSizeByPercent(0.90f, 0.80f);
        } catch (Throwable ignored) {}

        dialog.setDialogSelectionListener(new DialogSelectionListener() {
            @Override
            public void onSelectedFilePaths(String[] files) {
                if (listener != null) {
                    listener.onFilesSelected(files);
                }
            }
        });

        dialog.show();
    }

    public static boolean hasStoragePermission(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return Environment.isExternalStorageManager();
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            return ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED;
        }
        return true;
    }

    public static void requestStoragePermission(final Activity activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            new AlertDialog.Builder(activity)
                    .setTitle(StringResourceManager.a().a(activity, R.string.ui_storage_permission_required))
                    .setMessage(StringResourceManager.a().a(activity, R.string.ui_to_browse_all_files_please_allow))
                    .setPositiveButton(StringResourceManager.a().a(activity, R.string.ui_open_settings), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            try {
                                Intent intent = new Intent(
                                        Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                                        Uri.parse("package:" + activity.getPackageName())
                                );
                                activity.startActivity(intent);
                            } catch (Exception e) {
                                Intent intent = new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION);
                                activity.startActivity(intent);
                            }
                        }
                    })
                    .setNegativeButton(StringResourceManager.a().a(activity, R.string.cancel), null)
                    .show();
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            activity.requestPermissions(
                    new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                    1001
            );
        }
    }
}