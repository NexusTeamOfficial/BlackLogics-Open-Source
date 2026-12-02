package com.nexusteam.internal.lib.base;
import com.nexusteam.blacklogics.R;

import com.nexusteam.internal.eo;
import com.nexusteam.internal.kd;
import com.nexusteam.internal.ke;
import com.nexusteam.internal.ki;
import com.nexusteam.internal.kq;
import com.nexusteam.internal.ky;
import android.content.ActivityNotFoundException;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import android.view.View;



public abstract class BaseSessionAppCompatActivity extends BaseAppCompatActivity {

    private int f1586a = 0;
    private final int b = 9001;
    private final int c = 9002;
    // Request code of the pending Android 11+ "All files access" settings screen (-1 = none)
    private int storageRequestCode = -1;

    public abstract void a();

    public abstract void a(int i);

    public abstract void a(int i, String str);

    public abstract void b();

    public abstract void b(int i);

    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
    }

    public boolean n() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // Android 11+: needs MANAGE_EXTERNAL_STORAGE ("All files access")
            return Environment.isExternalStorageManager();
        }
        return ContextCompat.checkSelfPermission(getApplicationContext(), "android.permission.WRITE_EXTERNAL_STORAGE") == 0 && ContextCompat.checkSelfPermission(getApplicationContext(), "android.permission.READ_EXTERNAL_STORAGE") == 0;
    }

    /** Opens the Android 11+ "All files access" settings page for this app. */
    private void requestAllFilesAccess(int requestCode) {
        this.storageRequestCode = requestCode;
        try {
            Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
            intent.setData(Uri.parse("package:" + getPackageName()));
            startActivityForResult(intent, requestCode);
        } catch (ActivityNotFoundException e) {
            startActivityForResult(new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION), requestCode);
        }
    }

    public boolean d(int i) {
        boolean n = n();
        if (!n) {
            e(i);
        }
        return n;
    }

    public void e(final int i) {
        if (!eo.f120a) {
            final kd kdVar = new kd(this);
            kdVar.a(kq.a().a(getApplicationContext(), R.string.common_message_permission_title_storage));
            kdVar.a(R.drawable.break_warning_96_red);
            kdVar.b(kq.a().a(getApplicationContext(), R.string.common_message_permission_storage));
            kdVar.a(kq.a().a(getApplicationContext(), R.string.common_word_ok), new View.OnClickListener() {
                public void onClick(View view) {
                    if (!ki.a()) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                            BaseSessionAppCompatActivity.this.requestAllFilesAccess(i);
                        } else {
                            ActivityCompat.requestPermissions(BaseSessionAppCompatActivity.this, new String[]{"android.permission.WRITE_EXTERNAL_STORAGE", "android.permission.READ_EXTERNAL_STORAGE"}, i);
                        }
                        kdVar.dismiss();
                    }
                }
            });
            kdVar.b(kq.a().a(getApplicationContext(), R.string.common_word_cancel), new View.OnClickListener() {
                public void onClick(View view) {
                    BaseSessionAppCompatActivity.this.a();
                    kdVar.dismiss();
                }
            });
            kdVar.setOnDismissListener(new DialogInterface.OnDismissListener() {
                public void onDismiss(DialogInterface dialogInterface) {
                    eo.f120a = false;
                }
            });
            kdVar.setCancelable(false);
            kdVar.setCanceledOnTouchOutside(false);
            kdVar.show();
            eo.f120a = true;
        }
    }

    public void f(final int i) {
        if (!eo.f120a) {
            final kd kdVar = new kd(this);
            kdVar.a(kq.a().a(getApplicationContext(), R.string.common_message_permission_title_storage));
            kdVar.a(R.drawable.break_warning_96_red);
            kdVar.b(kq.a().a(getApplicationContext(), R.string.common_message_permission_storage1));
            kdVar.a(kq.a().a(getApplicationContext(), R.string.common_word_settings), new View.OnClickListener() {
                public void onClick(View view) {
                    if (!ki.a()) {
                        BaseSessionAppCompatActivity.this.a(i);
                        kdVar.dismiss();
                    }
                }
            });
            kdVar.b(kq.a().a(getApplicationContext(), R.string.common_word_cancel), new View.OnClickListener() {
                public void onClick(View view) {
                    BaseSessionAppCompatActivity.this.b();
                    kdVar.dismiss();
                }
            });
            kdVar.setOnDismissListener(new DialogInterface.OnDismissListener() {
                public void onDismiss(DialogInterface dialogInterface) {
                    eo.f120a = false;
                }
            });
            kdVar.setCancelable(false);
            kdVar.setCanceledOnTouchOutside(false);
            kdVar.show();
            eo.f120a = true;
        }
    }

    public void onRequestPermissionsResult(int i, @NonNull String[] strArr, @NonNull int[] iArr) {
        super.onRequestPermissionsResult(i, strArr, iArr);
        for (String equals : strArr) {
            if ("android.permission.WRITE_EXTERNAL_STORAGE".equals(equals)) {
                if (iArr.length > 1 && iArr[0] == 0 && iArr[1] == 0) {
                    b(i);
                } else {
                    f(i);
                    return;
                }
            }
        }
    }

    public void g(int i) {
        if (!ky.d(getApplicationContext())) {
            ke.a(getBaseContext(), (CharSequence) kq.a().a(getApplicationContext(), R.string.common_message_check_network), 0).show();
            return;
        }
        this.f1586a = i;
        if (!this.N.b()) {
            c(9001);
        } else if (this.N.g().isEmpty()) {
            h(9002);
        } else {
            a(this.f1586a, this.N.o());
        }
    }

    private void c(int i) {
    }

    private void h(int i) {
    }

    public void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        // Back from Android 11+ "All files access" settings screen
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && i == this.storageRequestCode) {
            this.storageRequestCode = -1;
            if (Environment.isExternalStorageManager()) {
                b(i);
            } else {
                f(i);
            }
            return;
        }
        switch (i) {
            case 9001:
                if (i2 != -1) {
                    return;
                }
                if (this.N.g().isEmpty()) {
                    h(9002);
                    return;
                } else {
                    a(this.f1586a, this.N.o());
                    return;
                }
            case 9002:
                if (i2 == -1) {
                    a(this.f1586a, this.N.o());
                    return;
                }
                return;
            default:
                return;
        }
    }
}