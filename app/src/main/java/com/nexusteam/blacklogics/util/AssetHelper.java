package com.nexusteam.blacklogics.utils;
import com.nexusteam.internal.StringResourceManager;
import com.nexusteam.blacklogics.R;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.io.File;

import com.nexusteam.blacklogics.utils.BlackLogicsUtil;
import com.nexusteam.blacklogics.utils.FileUtil;
import com.nexusteam.blacklogics.activities.SrcCodeEditor;

public class AssetHelper {

    public static void openFile(Context context, String filePath, String fileName) {
        if (filePath.endsWith(".json") || filePath.endsWith(".txt")) {
            Intent launchIntent = new Intent();
            launchIntent.setClass(context, SrcCodeEditor.class);
            launchIntent.putExtra("title", fileName);
            launchIntent.putExtra("content", filePath);
            context.startActivity(launchIntent);
        } else {
            Intent viewIntent = new Intent(Intent.ACTION_VIEW);
            viewIntent.setDataAndType(Uri.fromFile(new File(filePath)), "*/*");
            viewIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(viewIntent);
        }
    }

    public static void showDeleteDialog(Context context, final String fileName, final boolean isFolder, 
                                        final Runnable onDelete) {
        new MaterialAlertDialogBuilder(context)
                .setTitle(fileName)
                .setMessage(StringResourceManager.a().a(context, R.string.ui_are_you_sure_you_want_to_3, (isFolder ? StringResourceManager.a().a(context, R.string.ui_word_folder) : StringResourceManager.a().a(context, R.string.ui_word_file))))
                .setPositiveButton(StringResourceManager.a().a(context, R.string.delete), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        onDelete.run();
                    }
                })
                .setNegativeButton(StringResourceManager.a().a(context, R.string.cancel), null)
                .show();
    }

    public static void createFile(String currentPath, String fileName) {
        FileUtil.writeFile(new File(currentPath, fileName).getAbsolutePath(), "");
        BlackLogicsUtil.toast(StringResourceManager.a().a(com.nexusteam.blacklogics.builder.ApplicationLoader.getContext(), R.string.manage_java_file_created));
    }

    public static void createFolder(String currentPath, String folderName) {
        FileUtil.makeDir(new File(currentPath, folderName).getAbsolutePath());
        BlackLogicsUtil.toast(StringResourceManager.a().a(com.nexusteam.blacklogics.builder.ApplicationLoader.getContext(), R.string.manage_java_folder_created));
    }

    public static void renameFile(String oldPath, String newPath) {
        FileUtil.renameFile(oldPath, newPath);
        BlackLogicsUtil.toast(StringResourceManager.a().a(com.nexusteam.blacklogics.builder.ApplicationLoader.getContext(), R.string.manage_resource_renamed_success));
    }
}