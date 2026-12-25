package com.nexusteam.internal.help;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.color.DynamicColors;

import com.nexusteam.blacklogics.R;
import com.nexusteam.internal.ki;
import com.nexusteam.internal.kq;
import com.nexusteam.internal.ky;
import com.nexusteam.internal.lib.base.BaseAppCompatActivity;

import java.util.Locale;

public class SystemInfoActivity extends BaseAppCompatActivity {

    // Row keys
    private static final int ROW_API_LEVEL = 0;
    private static final int ROW_ANDROID_VERSION = 1;
    private static final int ROW_RESOLUTION = 2;
    private static final int ROW_DPI = 3;
    private static final int ROW_MODEL = 4;
    private static final int ROW_DEV_OPTIONS = 5;

    // New rows
    private static final int ROW_MANUFACTURER = 6;
    private static final int ROW_BRAND = 7;
    private static final int ROW_DEVICE = 8;
    private static final int ROW_PRODUCT = 9;
    private static final int ROW_HARDWARE = 10;
    private static final int ROW_CPU_ABI = 11;
    private static final int ROW_CPU_ABIS = 12;
    private static final int ROW_BOOTLOADER = 13;
    private static final int ROW_BUILD_ID = 14;
    private static final int ROW_BUILD_TYPE = 15;
    private static final int ROW_BUILD_TAGS = 16;
    private static final int ROW_BUILD_TIME = 17;
    private static final int ROW_BUILD_FINGERPRINT = 18;
    private static final int ROW_SECURITY_PATCH = 19;
    private static final int ROW_LOCALE = 20;
    private static final int ROW_DENSITY = 21;
    private static final int ROW_DENSITY_DPI = 22;
    private static final int ROW_UPTIME = 23;
    private static final int ROW_RAM = 24;
    private static final int ROW_STORAGE = 25;
    private static final int ROW_GPU = 26;
    private static final int ROW_KERNEL = 27;
    private static final int ROW_JAVA_VM = 28;
    private static final int ROW_APP_VERSION = 29;
    private static final int ROW_APP_PACKAGE = 30;
    private static final int ROW_APP_TARGET_SDK = 31;

    /** Set false to always use the static palette. */
    private static final boolean USE_DYNAMIC_COLORS = true;

    private View root;
    private AppBarLayout appBar;
    private View vscroll;

    private Toolbar toolbar;
    private LinearLayout content;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        if (USE_DYNAMIC_COLORS) com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
        super.onCreate(savedInstanceState);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat bars =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        bars.setAppearanceLightStatusBars(!night);
        bars.setAppearanceLightNavigationBars(!night);

        setContentView(R.layout.system_info);

        root = findViewById(R.id.root);
        appBar = (AppBarLayout) findViewById(R.id.app_bar);
        vscroll = findViewById(R.id.vscroll);
        applyInsets();

        toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setHomeButtonEnabled(true);
        getSupportActionBar().setTitle(kq.a().a(getApplicationContext(),
                R.string.program_information_title_system_information));
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (ki.a()) return;
                SystemInfoActivity.this.onBackPressed();
            }
        });

        content = (LinearLayout) findViewById(R.id.content);

        // Original rows
        addApiLevelRow();
        addAndroidVersionRow();
        addResolutionRow();
        addDpiRow();
        addModelRow();
        addDeveloperOptionsRow();

        // New rows — device info
        addManufacturerRow();
        addBrandRow();
        addDeviceRow();
        addProductRow();
        addHardwareRow();
        addCpuAbiRow();
        addCpuAbisRow();
        addBootloaderRow();

        // New rows — build info
        addBuildIdRow();
        addBuildTypeRow();
        addBuildTagsRow();
        addBuildTimeRow();
        addBuildFingerprintRow();
        addSecurityPatchRow();

        // New rows — locale & density
        addLocaleRow();
        addDensityRow();
        addDensityDpiRow();

        // New rows — runtime
        addUptimeRow();
        addRamRow();
        addStorageRow();
        addGpuRow();
        addKernelRow();
        addJavaVmRow();

        // New rows — app info
        addAppVersionRow();
        addAppPackageRow();
        addAppTargetSdkRow();
    }

    // ------------------------------------------------------------------
    // Original rows
    // ------------------------------------------------------------------

    private void addApiLevelRow() {
        addInfoRow(ROW_API_LEVEL,
                kq.a().a(getApplicationContext(),
                        R.string.system_information_title_android_version),
                "API - " + Build.VERSION.SDK_INT);
    }

    private void addAndroidVersionRow() {
        addInfoRow(ROW_ANDROID_VERSION,
                kq.a().a(getApplicationContext(),
                        R.string.system_information_title_android_version),
                ky.b() + "(" + Build.VERSION.RELEASE + ")");
    }

    private void addResolutionRow() {
        int[] resolution = ky.c((Activity) this);
        addInfoRow(ROW_RESOLUTION,
                kq.a().a(getApplicationContext(),
                        R.string.system_information_system_resolution),
                resolution[0] + " x " + resolution[1]);
    }

    private void addDpiRow() {
        addInfoRow(ROW_DPI,
                kq.a().a(getApplicationContext(),
                        R.string.system_information_dpi),
                String.valueOf(ky.b((Activity) this)[0]));
    }

    private void addModelRow() {
        addInfoRow(ROW_MODEL,
                kq.a().a(getApplicationContext(),
                        R.string.system_information_model_name),
                Build.MODEL);
    }

    private void addDeveloperOptionsRow() {
        addClickableRow(ROW_DEV_OPTIONS,
                kq.a().a(getApplicationContext(),
                        R.string.system_information_developer_options));
    }

    // ------------------------------------------------------------------
    // New rows — device info
    // ------------------------------------------------------------------

    private void addManufacturerRow() {
        addInfoRow(ROW_MANUFACTURER, "Manufacturer", Build.MANUFACTURER);
    }

    private void addBrandRow() {
        addInfoRow(ROW_BRAND, "Brand", Build.BRAND);
    }

    private void addDeviceRow() {
        addInfoRow(ROW_DEVICE, "Device", Build.DEVICE);
    }

    private void addProductRow() {
        addInfoRow(ROW_PRODUCT, "Product", Build.PRODUCT);
    }

    private void addHardwareRow() {
        addInfoRow(ROW_HARDWARE, "Hardware", Build.HARDWARE);
    }

    private void addCpuAbiRow() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            addInfoRow(ROW_CPU_ABI, "CPU ABI", String.join(", ", Build.SUPPORTED_ABIS));
        } else {
            addInfoRow(ROW_CPU_ABI, "CPU ABI", Build.CPU_ABI);
        }
    }

    private void addCpuAbisRow() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            addInfoRow(ROW_CPU_ABIS, "CPU ABIs", String.join(", ", Build.SUPPORTED_ABIS));
        } else {
            addInfoRow(ROW_CPU_ABIS, "CPU ABIs", Build.CPU_ABI2);
        }
    }

    private void addBootloaderRow() {
        addInfoRow(ROW_BOOTLOADER, "Bootloader", Build.BOOTLOADER);
    }

    // ------------------------------------------------------------------
    // New rows — build info
    // ------------------------------------------------------------------

    private void addBuildIdRow() {
        addInfoRow(ROW_BUILD_ID, "Build ID", Build.ID);
    }

    private void addBuildTypeRow() {
        addInfoRow(ROW_BUILD_TYPE, "Build type", Build.TYPE);
    }

    private void addBuildTagsRow() {
        addInfoRow(ROW_BUILD_TAGS, "Build tags", Build.TAGS);
    }

    private void addBuildTimeRow() {
        long buildTime = Build.TIME;
        java.text.SimpleDateFormat sdf =
                new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        addInfoRow(ROW_BUILD_TIME, "Build time", sdf.format(new java.util.Date(buildTime)));
    }

    private void addBuildFingerprintRow() {
        addInfoRow(ROW_BUILD_FINGERPRINT, "Build fingerprint", Build.FINGERPRINT);
    }

    private void addSecurityPatchRow() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            addInfoRow(ROW_SECURITY_PATCH, "Security patch", Build.VERSION.SECURITY_PATCH);
        } else {
            addInfoRow(ROW_SECURITY_PATCH, "Security patch", "N/A");
        }
    }

    // ------------------------------------------------------------------
    // New rows — locale & density
    // ------------------------------------------------------------------

    private void addLocaleRow() {
        Locale locale = Locale.getDefault();
        addInfoRow(ROW_LOCALE, "Locale",
                locale.getLanguage() + "-" + locale.getCountry() + " (" + locale.getDisplayName() + ")");
    }

    private void addDensityRow() {
        float density = getResources().getDisplayMetrics().density;
        addInfoRow(ROW_DENSITY, "Density", String.valueOf(density));
    }

    private void addDensityDpiRow() {
        int densityDpi = getResources().getDisplayMetrics().densityDpi;
        addInfoRow(ROW_DENSITY_DPI, "Density DPI", String.valueOf(densityDpi));
    }

    // ------------------------------------------------------------------
    // New rows — runtime
    // ------------------------------------------------------------------

    private void addUptimeRow() {
        long uptime = android.os.SystemClock.elapsedRealtime();
        long hours = uptime / (1000 * 60 * 60);
        long minutes = (uptime / (1000 * 60)) % 60;
        addInfoRow(ROW_UPTIME, "Uptime", hours + "h " + minutes + "m");
    }

    private void addRamRow() {
        try {
            android.app.ActivityManager am =
                    (android.app.ActivityManager) getSystemService(ACTIVITY_SERVICE);
            android.app.ActivityManager.MemoryInfo mi = new android.app.ActivityManager.MemoryInfo();
            am.getMemoryInfo(mi);
            long totalMb = mi.totalMem / (1024 * 1024);
            long availMb = mi.availMem / (1024 * 1024);
            addInfoRow(ROW_RAM, "RAM", availMb + " MB free / " + totalMb + " MB total");
        } catch (Exception e) {
            addInfoRow(ROW_RAM, "RAM", "N/A");
        }
    }

    private void addStorageRow() {
        try {
            java.io.File path = android.os.Environment.getDataDirectory();
            android.os.StatFs stat = new android.os.StatFs(path.getPath());
            long blockSize = stat.getBlockSizeLong();
            long totalBlocks = stat.getBlockCountLong();
            long availBlocks = stat.getAvailableBlocksLong();
            long totalGb = (totalBlocks * blockSize) / (1024 * 1024 * 1024);
            long availGb = (availBlocks * blockSize) / (1024 * 1024 * 1024);
            addInfoRow(ROW_STORAGE, "Internal storage", availGb + " GB free / " + totalGb + " GB total");
        } catch (Exception e) {
            addInfoRow(ROW_STORAGE, "Internal storage", "N/A");
        }
    }

    private void addGpuRow() {
        try {
            android.app.ActivityManager am =
                    (android.app.ActivityManager) getSystemService(ACTIVITY_SERVICE);
            String glEs = am.getDeviceConfigurationInfo().getGlEsVersion();
            addInfoRow(ROW_GPU, "OpenGL ES", glEs);
        } catch (Exception e) {
            addInfoRow(ROW_GPU, "OpenGL ES", "N/A");
        }
    }

    private void addKernelRow() {
        addInfoRow(ROW_KERNEL, "Kernel", System.getProperty("os.version"));
    }

    private void addJavaVmRow() {
        addInfoRow(ROW_JAVA_VM, "Java VM", System.getProperty("java.vm.version"));
    }

    // ------------------------------------------------------------------
    // New rows — app info
    // ------------------------------------------------------------------

    private void addAppVersionRow() {
        try {
            android.content.pm.PackageInfo pi =
                    getPackageManager().getPackageInfo(getPackageName(), 0);
            addInfoRow(ROW_APP_VERSION, "App version",
                    pi.versionName + " (" + pi.versionCode + ")");
        } catch (Exception e) {
            addInfoRow(ROW_APP_VERSION, "App version", "N/A");
        }
    }

    private void addAppPackageRow() {
        addInfoRow(ROW_APP_PACKAGE, "App package", getPackageName());
    }

    private void addAppTargetSdkRow() {
        try {
            android.content.pm.ApplicationInfo ai =
                    getPackageManager().getApplicationInfo(getPackageName(), 0);
            addInfoRow(ROW_APP_TARGET_SDK, "Target SDK", String.valueOf(ai.targetSdkVersion));
        } catch (Exception e) {
            addInfoRow(ROW_APP_TARGET_SDK, "Target SDK", "N/A");
        }
    }

    // ------------------------------------------------------------------
    // Row builders
    // ------------------------------------------------------------------

    private void addClickableRow(final int key, String name) {
        View item = LayoutInflater.from(this).inflate(R.layout.hlp_one_m3, content, false);
        ((TextView) item.findViewById(R.id.name)).setText(name);
        item.setTag(Integer.valueOf(key));
        content.addView(item);

        if (key == ROW_DEV_OPTIONS) {
            View chevron = item.findViewById(R.id.chevron);
            if (chevron != null) chevron.setVisibility(View.VISIBLE);
            item.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (ki.a()) return;
                    try {
                        startActivity(new Intent(
                                android.provider.Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS));
                    } catch (ActivityNotFoundException ignored) {
                    }
                }
            });
        }
    }

    private void addInfoRow(int key, String name, String value) {
        View item = LayoutInflater.from(this).inflate(R.layout.hlp_two_m3, content, false);
        ((TextView) item.findViewById(R.id.name)).setText(name);
        ((TextView) item.findViewById(R.id.desc)).setText(value);
        item.setTag(Integer.valueOf(key));
        content.addView(item);
    }

    // ------------------------------------------------------------------
    // Edge-to-edge insets (same plumbing as the design managers)
    // ------------------------------------------------------------------

    private void applyInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(root, new OnApplyWindowInsetsListener() {
            @Override
            public WindowInsetsCompat onApplyWindowInsets(View v, WindowInsetsCompat insets) {
                Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                        | WindowInsetsCompat.Type.displayCutout());
                appBar.setPadding(sb.left, sb.top, sb.right, 0);
                vscroll.setPadding(dp(16) + sb.left, dp(8), dp(16) + sb.right,
                        dp(24) + sb.bottom);
                return insets;
            }
        });
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}