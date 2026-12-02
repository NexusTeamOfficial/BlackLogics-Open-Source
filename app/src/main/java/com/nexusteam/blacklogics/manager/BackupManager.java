package com.nexusteam.blacklogics.manager;
import com.nexusteam.internal.StringResourceManager;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.nexusteam.blacklogics.R;
import com.nexusteam.blacklogics.bean.BackupConfig;
import com.nexusteam.blacklogics.bean.BackupResult;
import com.nexusteam.blacklogics.model.ProjectIdGenerator;
import com.nexusteam.blacklogics.utils.BackupDialogHelper;
import com.nexusteam.blacklogics.utils.BackupFactory;
import com.nexusteam.blacklogics.utils.BlackLogicsUtil;
import com.nexusteam.blacklogics.utils.SketchwareImporter;
import com.nexusteam.internal.ProjectModel;

import com.developer.filepicker.controller.DialogSelectionListener;
import com.developer.filepicker.model.DialogConfigs;
import com.developer.filepicker.model.DialogProperties;
import com.developer.filepicker.view.FilePickerDialog;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;

public class BackupManager {

    public static final int REQUEST_RESTORE_BLB = 1001;
    public static final int REQUEST_IMPORT_SWB  = 1002;
    public static final int REQUEST_STORAGE_PERMISSION = 2001;

    private static final int BUFFER = 4096;

    private final Activity activity;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private int pendingRequestCode = -1;
    private String pendingExtension;

    public interface OnImportListener {
        void onImportSuccess(String newScId, String projectName);
        void onImportError(String reason);
    }

    private OnImportListener importListener;

    public BackupManager(Activity activity) {
        this.activity = activity;
    }

    public void setOnImportListener(OnImportListener listener) {
        this.importListener = listener;
    }


    // =========================================================
    //  BACKUP
    // =========================================================

    public void backup(String sc_id, String project_name) {
        BackupConfig config = new BackupConfig(sc_id, project_name);
        showBackupOptionsDialog(config);
    }

    private void showBackupOptionsDialog(final BackupConfig config) {
        android.view.View optionsView =
                BackupDialogHelper.createBackupOptionsView(activity, config);

        new MaterialAlertDialogBuilder(activity)
                .setIcon(R.drawable.ic_backup)
                .setTitle(StringResourceManager.a().a(activity, R.string.ui_backup_options))
                .setView(optionsView)
                .setPositiveButton(StringResourceManager.a().a(activity, R.string.ui_back_up), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                        executeBackup(config);
                    }
                })
                .setNegativeButton(StringResourceManager.a().a(activity, R.string.cancel), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                })
                .show();
    }

    private void executeBackup(final BackupConfig config) {
        final ProgressDialog pd = new ProgressDialog(activity);
        pd.setMessage(StringResourceManager.a().a(activity, R.string.ui_creating_backup));
        pd.setCancelable(false);
        pd.show();

        new Thread(new Runnable() {
            public void run() {
                final BackupFactory factory = new BackupFactory(config.getProjectId());
                factory.setBackupLocalLibs(config.isIncludeLocalLibraries());
                factory.setBackupCustomBlocks(config.isIncludeCustomBlocks());
                final BackupResult result = factory.backup(config.getProjectName());

                mainHandler.post(new Runnable() {
                    public void run() {
                        if (pd.isShowing()) pd.dismiss();
                        if (result.isSuccess()) {
                            BlackLogicsUtil.toast(StringResourceManager.a().a(activity, R.string.ui_backup_saved, result.getOutputFile().getAbsolutePath()));
                        } else {
                            BlackLogicsUtil.toastError("Backup failed: "
                                    + result.getError(), Toast.LENGTH_LONG);
                        }
                    }
                });
            }
        }).start();
    }


    // =========================================================
    //  RESTORE
    // =========================================================

    public void restore() {
        openFilePicker(REQUEST_RESTORE_BLB, BackupFactory.EXTENSION);
    }

    private void executeRestore(final File sourceFile, final boolean restoreLocalLibs) {
        final ProgressDialog pd = new ProgressDialog(activity);
        pd.setMessage(StringResourceManager.a().a(activity, R.string.ui_restoring));
        pd.setCancelable(false);
        pd.show();

        new Thread(new Runnable() {
            public void run() {
                try {
                    File tempFile = copyFileToTemp(sourceFile, "restore_temp.blb");

                    String newScId = ProjectIdGenerator.getNewScId();
                    BackupFactory factory = new BackupFactory(newScId);
                    factory.setBackupLocalLibs(restoreLocalLibs);
                    final BackupResult result = factory.restore(tempFile);
                    tempFile.delete();

                    mainHandler.post(new Runnable() {
                        public void run() {
                            if (pd.isShowing()) pd.dismiss();
                            if (result.isSuccess()) {
                                BlackLogicsUtil.toast(StringResourceManager.a().a(activity, R.string.ui_restored_successfully));
                                if (importListener != null) {
                                    importListener.onImportSuccess(null, null);
                                }
                            } else {
                                BlackLogicsUtil.toastError("Restore failed: "
                                        + result.getError(), Toast.LENGTH_LONG);
                            }
                        }
                    });
                } catch (final Exception e) {
                    mainHandler.post(new Runnable() {
                        public void run() {
                            if (pd.isShowing()) pd.dismiss();
                            BlackLogicsUtil.toastError("Error: " + e.getMessage(),
                                    Toast.LENGTH_LONG);
                        }
                    });
                }
            }
        }).start();
    }


    // =========================================================
    //  IMPORT
    // =========================================================

    public void importFromSketchware() {
        new MaterialAlertDialogBuilder(activity)
                .setTitle(StringResourceManager.a().a(activity, R.string.ui_import_project))
                .setMessage(StringResourceManager.a().a(activity, R.string.ui_choose_backup_type_to_import))
                .setPositiveButton(StringResourceManager.a().a(activity, R.string.ui_sketchware_swb), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        openFilePicker(REQUEST_IMPORT_SWB, "swb");
                    }
                })
                .setNegativeButton(StringResourceManager.a().a(activity, R.string.ui_blacklogics_blb), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        restore();
                    }
                })
                .setNeutralButton(StringResourceManager.a().a(activity, R.string.cancel), null)
                .show();
    }

    private void executeSketchwareImport(final File sourceFile) {
        final ProgressDialog pd = new ProgressDialog(activity);
        pd.setMessage(StringResourceManager.a().a(activity, R.string.ui_importing_from_sketchware));
        pd.setCancelable(false);
        pd.show();

        new Thread(new Runnable() {
            public void run() {
                try {
                    final File tempSwb = copyFileToTemp(sourceFile, "import_temp.swb");
                    final String newScId = ProjectIdGenerator.getNewScId();

                    final ProjectModel model =
                            SketchwareImporter.importSwbSync(activity, tempSwb, newScId);

                    tempSwb.delete();

                    mainHandler.post(new Runnable() {
                        public void run() {
                            if (pd.isShowing()) pd.dismiss();
                            String msg = "Imported: " + model.getAppName()
                                    + " (ID: " + newScId + ")";
                            BlackLogicsUtil.toast(msg);
                            if (importListener != null) {
                                importListener.onImportSuccess(newScId,
                                        model.getProjectName());
                            }
                        }
                    });

                } catch (final Exception e) {
                    mainHandler.post(new Runnable() {
                        public void run() {
                            if (pd.isShowing()) pd.dismiss();
                            BlackLogicsUtil.toastError(
                                    "Import failed: " + e.getMessage(),
                                    Toast.LENGTH_LONG);
                            if (importListener != null) {
                                importListener.onImportError(e.getMessage());
                            }
                        }
                    });
                }
            }
        }).start();
    }


    // =========================================================
    //  FILE PICKER + PERMISSION
    // =========================================================

    /**
     * Picker kholne se pehle permission check karein.
     */
    private void openFilePicker(int requestCode, String extension) {
        pendingRequestCode = requestCode;
        pendingExtension = extension;

        if (hasRequiredAccess()) {
            showPickerDialog(extension);
        } else {
            requestStorageAccess();
        }
    }

    /**
     * Storage access available hai ya nahi.
     */
    private boolean hasRequiredAccess() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return Environment.isExternalStorageManager();
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            return ContextCompat.checkSelfPermission(
                    activity,
                    android.Manifest.permission.READ_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED;
        }
        return true;
    }

    /**
     * Permission request flow (Android version ke hisaab se).
     */
    private void requestStorageAccess() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            showAllFilesAccessDialog();
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            activity.requestPermissions(
                    new String[]{android.Manifest.permission.READ_EXTERNAL_STORAGE},
                    REQUEST_STORAGE_PERMISSION
            );
        }
    }

    private void showAllFilesAccessDialog() {
        new MaterialAlertDialogBuilder(activity)
                .setTitle(StringResourceManager.a().a(activity, R.string.ui_storage_permission_required))
                .setMessage(StringResourceManager.a().a(activity, R.string.ui_to_browse_all_files_and_folders))
                .setPositiveButton(StringResourceManager.a().a(activity, R.string.ui_open_settings), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        openAllFilesAccessSettings();
                    }
                })
                .setNegativeButton(StringResourceManager.a().a(activity, R.string.cancel), null)
                .show();
    }

    private void openAllFilesAccessSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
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
    }

    /**
     * Activity ke onRequestPermissionsResult se call karein.
     */
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        if (requestCode == REQUEST_STORAGE_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                if (pendingRequestCode != -1 && pendingExtension != null) {
                    showPickerDialog(pendingExtension);
                }
            } else {
                BlackLogicsUtil.toastError(
                        "Storage permission is required to browse files.",
                        Toast.LENGTH_LONG);
                pendingRequestCode = -1;
                pendingExtension = null;
            }
        }
    }

    /**
     * Actual picker dialog dikhayein.
     */
    private void showPickerDialog(String extension) {
        DialogProperties properties = new DialogProperties();
        properties.selection_mode = DialogConfigs.SINGLE_MODE;
        properties.selection_type = DialogConfigs.FILE_SELECT;
        properties.root = new File(DialogConfigs.DEFAULT_DIR);
        properties.offset = new File(DialogConfigs.DEFAULT_DIR);
        properties.error_dir = new File(DialogConfigs.DEFAULT_DIR);
        properties.extensions = new String[]{extension};
        properties.show_hidden_files = false;

        FilePickerDialog dialog = new FilePickerDialog(activity, properties);
        dialog.setTitle(StringResourceManager.a().a(activity, R.string.ui_select_backup_file));
        dialog.setPositiveBtnName("Select");
        dialog.setNegativeBtnName("Cancel");

        dialog.setDialogSelectionListener(new DialogSelectionListener() {
            @Override
            public void onSelectedFilePaths(String[] files) {
                final int capturedRequestCode = pendingRequestCode;
                pendingRequestCode = -1;
                pendingExtension = null;

                if (files == null || files.length == 0) {
                    mainHandler.post(new Runnable() {
                        public void run() {
                            BlackLogicsUtil.toastError("No file selected", Toast.LENGTH_SHORT);
                        }
                    });
                    return;
                }

                final File picked = new File(files[0]);
                mainHandler.post(new Runnable() {
                    public void run() {
                        handlePickedFile(capturedRequestCode, picked);
                    }
                });
            }
        });

        dialog.show();
    }


    // =========================================================
    //  PICKED FILE HANDLING
    // =========================================================

    private void handlePickedFile(int requestCode, final File picked) {
        if (picked == null || !picked.exists()) {
            BlackLogicsUtil.toastError("File not found", Toast.LENGTH_LONG);
            return;
        }

        if (requestCode == REQUEST_RESTORE_BLB) {
            final boolean hasLocalLibs = BackupFactory.zipContainsFile(
                    picked.getAbsolutePath(), "local_libs");

            if (hasLocalLibs) {
                new MaterialAlertDialogBuilder(activity)
                        .setTitle(StringResourceManager.a().a(activity, R.string.warning))
                        .setMessage(StringResourceManager.a().a(activity, R.string.ui_this_backup_contains_local_libraries_copy))
                        .setPositiveButton(StringResourceManager.a().a(activity, R.string.ui_copy), new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int which) {
                                executeRestore(picked, true);
                            }
                        })
                        .setNegativeButton(StringResourceManager.a().a(activity, R.string.ui_don_t_copy), new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int which) {
                                executeRestore(picked, false);
                            }
                        })
                        .setNeutralButton(StringResourceManager.a().a(activity, R.string.cancel), null)
                        .show();
            } else {
                executeRestore(picked, false);
            }

        } else if (requestCode == REQUEST_IMPORT_SWB) {
            executeSketchwareImport(picked);
        }
    }


    // =========================================================
    //  UTILS
    // =========================================================

    private File copyFileToTemp(File source, String tempName) throws Exception {
        File tempFile = new File(activity.getCacheDir(), tempName);
        InputStream is = null;
        FileOutputStream fos = null;
        try {
            is  = new FileInputStream(source);
            fos = new FileOutputStream(tempFile);
            byte[] buf = new byte[BUFFER];
            int len;
            while ((len = is.read(buf)) > 0) {
                fos.write(buf, 0, len);
            }
        } finally {
            if (is  != null) try { is.close();  } catch (Exception ignored) {}
            if (fos != null) try { fos.close(); } catch (Exception ignored) {}
        }
        return tempFile;
    }
}