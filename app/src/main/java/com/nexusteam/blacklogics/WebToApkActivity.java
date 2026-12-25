package com.nexusteam.blacklogics;
import android.content.res.Configuration;
import com.google.android.material.color.DynamicColors;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.graphics.Insets;
import androidx.annotation.NonNull;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.appbar.AppBarLayout;
import com.nexusteam.blacklogics.lib.language.LanguageManager;
import com.nexusteam.internal.StringResourceManager;

import android.animation.*;
import android.app.*;
import android.content.*;
import android.content.res.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.media.*;
import android.net.*;
import android.os.*;
import android.text.*;
import android.text.style.*;
import android.util.*;
import android.view.*;
import android.view.View;
import android.view.View.*;
import android.view.animation.*;
import android.webkit.*;
import android.widget.*;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.annotation.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.*;
import com.google.android.material.button.*;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.*;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.radiobutton.MaterialRadioButton;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.RequestConfiguration;
import com.nexusteam.blacklogics.widget.AdLayout;
import com.nexusteam.blacklogics.utils.Helper;
import com.nexusteam.blacklogics.util.FileUtils;
import com.nexusteam.blacklogics.util.MainActivityGenerator;
import com.nexusteam.blacklogics.builder.model.*;
import com.nexusteam.blacklogics.builder.*;
import com.nexusteam.blacklogics.builder.compiler.*;
import com.nexusteam.blacklogics.compiler.exception.*;
import com.nexusteam.blacklogics.compiler.Compiler;
import com.nexusteam.blacklogics.compiler.*;
import com.nexusteam.blacklogics.builder.logger.*;
import com.nexusteam.blacklogics.builder.compiler.compiler2.CompilerAsyncTask;
import java.io.*;
import java.util.*;

/**
 * Advanced Web-to-APK Activity
 * Full featured: Splash, Theme, Colors, Orientation, many WebView toggles, Exit dialog, Progress, Pull-to-Refresh etc.
 */
public class WebToApkActivity extends AppCompatActivity {

    // UI References
    private ScrollView vscroll2;
    private MaterialToolbar toolbar;
    private LinearLayout linear1;

    // App Info
    private TextInputEditText appName;
    private TextInputEditText pkgName;
    private TextInputEditText edittext3; // versionCode
    private TextInputEditText edittext4; // versionName
    private TextInputEditText edittext5; // web URL
    private TextInputEditText minSdkInput;
    private TextInputEditText targetSdkInput;

    // Splash
    private MaterialSwitch switch_splash;
    private TextInputEditText splashDurationInput;
    private TextInputEditText splashBgColorInput;

    // Theme & UI
    private TextInputEditText primaryColorInput;
    private TextInputEditText statusBarColorInput;
    private MaterialSwitch switch_light_status;
    private TextInputEditText navBarColorInput;
    private RadioGroup orientationGroup;
    private MaterialSwitch switch_edge_to_edge;

    // WebView Toggles
    private MaterialSwitch switch_javascript;
    private MaterialSwitch switch_dom_storage;
    private MaterialSwitch switch_database;
    private MaterialSwitch switch_app_cache;
    private MaterialSwitch switch_zoom;
    private MaterialSwitch switch_builtin_zoom;
    private MaterialSwitch switch_file_access;
    private MaterialSwitch switch_content_access;
    private MaterialSwitch switch_geolocation;
    private MaterialSwitch switch_media_autoplay;
    private MaterialSwitch switch_mixed_content;
    private MaterialSwitch switch_desktop_mode;
    private TextInputEditText userAgentInput;
    private MaterialSwitch switch_hardware;
    private MaterialSwitch switch_pull_refresh;
    private MaterialSwitch switch_progress_bar;
    private MaterialSwitch switch_exit_dialog;

    // Build Options
    private MaterialSwitch switch_debuggable;
    private MaterialSwitch switch_proguard;
    private MaterialSwitch switch_cleartext;

    private RecyclerView recyclerview1;
    private MaterialButton btn_build_apk;
    private MaterialButton btn_pick_icon;
    private MaterialButton btn_pick_splash;
    private ImageView img_app_icon;
    private ImageView img_splash_preview;
    private AdLayout adLayout;

    private Logger mLogger;
    private String asset = "";
    private String library = "";

    // App Icon & Splash image support
    private String selectedIconPath = null;
    private String selectedSplashPath = null;
    private static final int REQUEST_ICON = 2001;
    private static final int REQUEST_SPLASH = 2002;
    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LanguageManager.apply(newBase));
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
        super.onCreate(savedInstanceState);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat bars =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        bars.setAppearanceLightStatusBars(!night);
        bars.setAppearanceLightNavigationBars(!night);

        setContentView(R.layout.web_to_apk);
        setupM3Bar();
        initialize(savedInstanceState);

        MobileAds.initialize(this);
        List<String> testDeviceIds = Arrays.asList();
        MobileAds.setRequestConfiguration(
                new RequestConfiguration.Builder().setTestDeviceIds(testDeviceIds).build());

        initializeLogic();
    }

    private void initialize(Bundle savedInstanceState) {
        // Find all views (assuming layout has these IDs - adjust if needed)
        vscroll2 = findViewById(R.id.vscroll2);
        linear1 = findViewById(R.id.linear1);

        appName = findViewById(R.id.appName);
        pkgName = findViewById(R.id.pkgName);
        edittext3 = findViewById(R.id.edittext3);
        edittext4 = findViewById(R.id.edittext4);
        edittext5 = findViewById(R.id.edittext5);
        minSdkInput = findViewById(R.id.minSdkInput);
        targetSdkInput = findViewById(R.id.targetSdkInput);

        switch_splash = findViewById(R.id.switch_splash);
        // Optional extra fields - if not in layout they will be null (safe)
        splashDurationInput = findViewById(R.id.splashDurationInput);
        splashBgColorInput = findViewById(R.id.splashBgColorInput);

        primaryColorInput = findViewById(R.id.primaryColorInput);
        statusBarColorInput = findViewById(R.id.statusBarColorInput);
        switch_light_status = findViewById(R.id.switch_light_status);
        navBarColorInput = findViewById(R.id.navBarColorInput);
        orientationGroup = findViewById(R.id.orientationGroup);
        switch_edge_to_edge = findViewById(R.id.switch_edge_to_edge);

        switch_javascript = findViewById(R.id.switch_javascript);
        switch_dom_storage = findViewById(R.id.switch_dom_storage);
        switch_database = findViewById(R.id.switch_database);
        switch_app_cache = findViewById(R.id.switch_app_cache);
        switch_zoom = findViewById(R.id.switch_zoom);
        switch_builtin_zoom = findViewById(R.id.switch_builtin_zoom);
        switch_file_access = findViewById(R.id.switch_file_access);
        switch_content_access = findViewById(R.id.switch_content_access);
        switch_geolocation = findViewById(R.id.switch_geolocation);
        switch_media_autoplay = findViewById(R.id.switch_media_autoplay);
        switch_mixed_content = findViewById(R.id.switch_mixed_content);
        switch_desktop_mode = findViewById(R.id.switch_desktop_mode);
        userAgentInput = findViewById(R.id.userAgentInput);
        switch_hardware = findViewById(R.id.switch_hardware);
        switch_pull_refresh = findViewById(R.id.switch_pull_refresh);
        switch_progress_bar = findViewById(R.id.switch_progress_bar);
        switch_exit_dialog = findViewById(R.id.switch_exit_dialog);

        switch_debuggable = findViewById(R.id.switch_debuggable);
        switch_proguard = findViewById(R.id.switch_proguard);
        switch_cleartext = findViewById(R.id.switch_cleartext);

        recyclerview1 = findViewById(R.id.recyclerview1);
        btn_build_apk = findViewById(R.id.btn_build_apk);
        btn_pick_icon = findViewById(R.id.btn_pick_icon);
        btn_pick_splash = findViewById(R.id.btn_pick_splash);
        img_app_icon = findViewById(R.id.img_app_icon);
        img_splash_preview = findViewById(R.id.img_splash_preview);
        adLayout = findViewById(R.id.adLayout);

        // Set sensible defaults if views exist
        setDefaultValues();

        if (btn_build_apk != null) {
            btn_build_apk.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    startBuild();
                }
            });
        }

        if (btn_pick_icon != null) {
            btn_pick_icon.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    pickImage(REQUEST_ICON);
                }
            });
        }

        if (btn_pick_splash != null) {
            btn_pick_splash.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    pickImage(REQUEST_SPLASH);
                }
            });
        }
    }

    private void pickImage(int requestCode) {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        try {
            startActivityForResult(Intent.createChooser(intent, "Select Image"), requestCode);
        } catch (Exception e) {
            toast(StringResourceManager.a().a((Context) this, R.string.ui_no_file_manager_found));
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) return;

        Uri uri = data.getData();
        String path = getPathFromUri(uri);
        if (path == null) {
            toast(StringResourceManager.a().a((Context) this, R.string.ui_could_not_get_image_path));
            return;
        }

        if (requestCode == REQUEST_ICON) {
            selectedIconPath = path;
            if (img_app_icon != null) {
                img_app_icon.setImageURI(uri);
            }
            toast(StringResourceManager.a().a((Context) this, R.string.ui_app_icon_selected));
        } else if (requestCode == REQUEST_SPLASH) {
            selectedSplashPath = path;
            if (img_splash_preview != null) {
                img_splash_preview.setImageURI(uri);
            }
            toast(StringResourceManager.a().a((Context) this, R.string.ui_splash_image_selected));
        }
    }

    private String getPathFromUri(Uri uri) {
        if (uri == null) return null;
        try {
            // Try direct path first
            if ("file".equalsIgnoreCase(uri.getScheme())) {
                return uri.getPath();
            }
            // For content:// copy to cache
            InputStream is = getContentResolver().openInputStream(uri);
            if (is == null) return null;
            File cacheFile = new File(getCacheDir(), "picked_" + System.currentTimeMillis() + ".png");
            FileOutputStream fos = new FileOutputStream(cacheFile);
            byte[] buffer = new byte[4096];
            int len;
            while ((len = is.read(buffer)) != -1) {
                fos.write(buffer, 0, len);
            }
            fos.close();
            is.close();
            return cacheFile.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private void setDefaultValues() {
        if (minSdkInput != null && TextUtils.isEmpty(minSdkInput.getText())) minSdkInput.setText("21");
        if (targetSdkInput != null && TextUtils.isEmpty(targetSdkInput.getText())) targetSdkInput.setText("34");
        if (edittext3 != null && TextUtils.isEmpty(edittext3.getText())) edittext3.setText("1");
        if (edittext4 != null && TextUtils.isEmpty(edittext4.getText())) edittext4.setText("1.0");

        // Default toggles ON for best experience
        safeSetChecked(switch_javascript, true);
        safeSetChecked(switch_dom_storage, true);
        safeSetChecked(switch_database, true);
        safeSetChecked(switch_app_cache, true);
        safeSetChecked(switch_zoom, true);
        safeSetChecked(switch_builtin_zoom, true);
        safeSetChecked(switch_file_access, true);
        safeSetChecked(switch_content_access, true);
        safeSetChecked(switch_mixed_content, true);
        safeSetChecked(switch_hardware, true);
        safeSetChecked(switch_pull_refresh, true);
        safeSetChecked(switch_progress_bar, true);
        safeSetChecked(switch_exit_dialog, true);
        safeSetChecked(switch_cleartext, true);
        safeSetChecked(switch_edge_to_edge, true);

        if (primaryColorInput != null && TextUtils.isEmpty(primaryColorInput.getText()))
            primaryColorInput.setText("#2196F3");
        if (statusBarColorInput != null && TextUtils.isEmpty(statusBarColorInput.getText()))
            statusBarColorInput.setText("#1976D2");
        if (navBarColorInput != null && TextUtils.isEmpty(navBarColorInput.getText()))
            navBarColorInput.setText("#000000");
        if (splashBgColorInput != null && TextUtils.isEmpty(splashBgColorInput.getText()))
            splashBgColorInput.setText("#FFFFFF");
        if (splashDurationInput != null && TextUtils.isEmpty(splashDurationInput.getText()))
            splashDurationInput.setText("2500");
    }

    private void safeSetChecked(MaterialSwitch sw, boolean checked) {
        if (sw != null) sw.setChecked(checked);
    }

    private boolean safeIsChecked(MaterialSwitch sw, boolean defaultValue) {
        return sw != null ? sw.isChecked() : defaultValue;
    }

    private String safeText(TextInputEditText et, String defaultValue) {
        if (et == null || et.getText() == null) return defaultValue;
        String t = et.getText().toString().trim();
        return t.isEmpty() ? defaultValue : t;
    }

    private void setupM3Bar() {
        final View root = findViewById(R.id.root);
        final AppBarLayout appBar = (AppBarLayout) findViewById(R.id.app_bar);
        final View scroll = findViewById(R.id.vscroll2);
        toolbar = (MaterialToolbar) findViewById(R.id.toolbar);
        ViewCompat.setOnApplyWindowInsetsListener(root, new OnApplyWindowInsetsListener() {
            @NonNull
            @Override
            public WindowInsetsCompat onApplyWindowInsets(@NonNull View v,
                                                          @NonNull WindowInsetsCompat insets) {
                Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                        | WindowInsetsCompat.Type.displayCutout());
                appBar.setPadding(sb.left, sb.top, sb.right, 0);
                scroll.setPadding(sb.left, 0, sb.right,
                        Math.round(24 * getResources().getDisplayMetrics().density) + sb.bottom);
                return insets;
            }
        });
    }

    private void initializeLogic() {
        if (adLayout != null) adLayout.loadBannerAd();

        toolbar.setTitle(StringResourceManager.a().a((Context) this, R.string.ui_web_to_apk_advanced));
        toolbar.setNavigationOnClickListener(Helper.getBackPressedClickListener(this));

        mLogger = new Logger();
        if (recyclerview1 != null) mLogger.attach(recyclerview1);
    }

    private void startBuild() {
        try {
            // ===== Validation =====
            String packageName = safeText(pkgName, "");
            String appLabel = safeText(appName, "");
            String webUrl = safeText(edittext5, "");
            String versionCodeStr = safeText(edittext3, "1");
            String versionNameStr = safeText(edittext4, "1.0");
            String minSdkStr = safeText(minSdkInput, "21");
            String targetSdkStr = safeText(targetSdkInput, "34");

            if (packageName.isEmpty()) {
                toast(StringResourceManager.a().a((Context) this, R.string.ui_enter_package_name));
                if (pkgName != null) pkgName.requestFocus();
                return;
            }
            if (appLabel.isEmpty()) {
                toast(StringResourceManager.a().a((Context) this, R.string.ui_enter_app_name));
                if (appName != null) appName.requestFocus();
                return;
            }
            if (webUrl.isEmpty()) {
                toast(StringResourceManager.a().a((Context) this, R.string.ui_enter_web_url));
                if (edittext5 != null) edittext5.requestFocus();
                return;
            }
            if (!webUrl.startsWith("http://") && !webUrl.startsWith("https://")) {
                webUrl = "https://" + webUrl;
            }

            int versionCode = Integer.parseInt(versionCodeStr);
            int minSdk = Integer.parseInt(minSdkStr);
            int targetSdk = Integer.parseInt(targetSdkStr);

            // ===== Prepare directories =====
            FileUtils.extractZipFromAssets(this, "webviewtemplate.zip", ".blacklogics/temp");

            String packagePath = packageName.replace(".", "/");
            File projectDir = new File(Environment.getExternalStorageDirectory(), ".blacklogics/temp");
            File javaDir = new File(projectDir, "app/src/main/java/" + packagePath);
            File mainDir = new File(projectDir, "app/src/main");
            File resValuesDir = new File(projectDir, "app/src/main/res/values");
            File resLayoutDir = new File(projectDir, "app/src/main/res/layout");
            File outPut = new File(projectDir, "bin");

            javaDir.mkdirs();
            mainDir.mkdirs();
            resValuesDir.mkdirs();
            resLayoutDir.mkdirs();
            outPut.mkdirs();

            // ===== Collect all settings =====
            boolean splashOn = safeIsChecked(switch_splash, false);
            int splashDuration = 2500;
            try {
                splashDuration = Integer.parseInt(safeText(splashDurationInput, "2500"));
            } catch (Exception ignored) {}
            String splashBg = safeText(splashBgColorInput, "#FFFFFF");

            String primaryColor = safeText(primaryColorInput, "#2196F3");
            String statusBarColor = safeText(statusBarColorInput, "#1976D2");
            boolean lightStatus = safeIsChecked(switch_light_status, false);
            String navBarColor = safeText(navBarColorInput, "#000000");
            boolean edgeToEdge = safeIsChecked(switch_edge_to_edge, true);

            String orientation = "unspecified";
            if (orientationGroup != null) {
                int checkedId = orientationGroup.getCheckedRadioButtonId();
                // You can map IDs: R.id.radio_portrait etc.
                // For now default
            }

            // ===== Generate MainActivity with all options =====
            MainActivityGenerator gen = new MainActivityGenerator()
                    .setPackageName(packageName)
                    .setLayoutName("main")
                    .setURL(webUrl)
                    .setJavaScriptEnabled(safeIsChecked(switch_javascript, true))
                    .setDomStorageEnabled(safeIsChecked(switch_dom_storage, true))
                    .setDatabaseEnabled(safeIsChecked(switch_database, true))
                    .setAppCacheEnabled(safeIsChecked(switch_app_cache, true))
                    .setZoomEnabled(safeIsChecked(switch_zoom, true))
                    .setBuiltInZoomControls(safeIsChecked(switch_builtin_zoom, true))
                    .setDisplayZoomControls(false)
                    .setFileAccess(safeIsChecked(switch_file_access, true))
                    .setContentAccess(safeIsChecked(switch_content_access, true))
                    .setGeolocationEnabled(safeIsChecked(switch_geolocation, false))
                    .setMediaPlaybackRequiresUserGesture(!safeIsChecked(switch_media_autoplay, false))
                    .setMixedContentAllowed(safeIsChecked(switch_mixed_content, true))
                    .setDesktopMode(safeIsChecked(switch_desktop_mode, false))
                    .setCustomUserAgent(safeText(userAgentInput, ""))
                    .setHardwareAccelerated(safeIsChecked(switch_hardware, true))
                    .setShowProgressBar(safeIsChecked(switch_progress_bar, true))
                    .setExitDialog(safeIsChecked(switch_exit_dialog, true))
                    .setCleartextTraffic(safeIsChecked(switch_cleartext, true))
                    // Extra advanced features (always on for best experience, can be toggled later)
                    .setEnableDownloads(true)
                    .setEnableFileUpload(true)
                    .setOpenExternalLinks(false)
                    .setKeepScreenOn(false)
                    .setImmersiveMode(false)
                    .setPrimaryColor(primaryColor)
                    .setStatusBarColor(statusBarColor)
                    .setLightStatusBar(lightStatus)
                    .setNavBarColor(navBarColor)
                    .setOrientation(orientation)
                    .setEdgeToEdge(edgeToEdge)
                    .setSplashEnabled(splashOn)
                    .setSplashDuration(splashDuration)
                    .setSplashBgColor(splashBg);

            // Write MainActivity
            File mainActivityFile = new File(javaDir, "MainActivity.java");
            FileUtils.writeStringToFile(mainActivityFile, gen.generateMainActivity());

            // Write SplashActivity if enabled
            if (splashOn) {
                String splashCode = gen.generateSplashActivity();
                if (splashCode != null) {
                    File splashFile = new File(javaDir, "SplashActivity.java");
                    FileUtils.writeStringToFile(splashFile, splashCode);
                }
            }

            // Generate Debug + Logger + Application (improved)
            generateDebugSupport(packageName, javaDir);

            // Generate layout/main.xml with progress bar
            generateMainLayout(resLayoutDir, safeIsChecked(switch_progress_bar, true));

            // AndroidManifest
            String launcher = splashOn ? ".SplashActivity" : ".MainActivity";
            String manifestContent = generateAdvancedManifest(packageName, appLabel, launcher,
                    safeIsChecked(switch_cleartext, true),
                    safeIsChecked(switch_debuggable, false),
                    splashOn);
            File manifestFile = new File(mainDir, "AndroidManifest.xml");
            FileUtils.writeStringToFile(manifestFile, manifestContent);

            // strings.xml
            String stringsXml = "<resources>\n" +
                    "    <string name=\"app_name\" translatable=\"false\">" + escapeXml(appLabel) + "</string>\n" +
                    "</resources>";
            File stringsFile = new File(resValuesDir, "strings.xml");
            FileUtils.writeStringToFile(stringsFile, stringsXml);

            // colors.xml (optional nice touch)
            String colorsXml = "<resources>\n" +
                    "    <color name=\"colorPrimary\">" + primaryColor + "</color>\n" +
                    "    <color name=\"colorPrimaryDark\">" + statusBarColor + "</color>\n" +
                    "    <color name=\"colorAccent\">" + primaryColor + "</color>\n" +
                    "</resources>";
            File colorsFile = new File(resValuesDir, "colors.xml");
            FileUtils.writeStringToFile(colorsFile, colorsXml);

            // ===== App Icon Support =====
            File resDir = resValuesDir.getParentFile(); // res/
            if (selectedIconPath != null && new File(selectedIconPath).exists()) {
                copyIconToMipmap(resDir, selectedIconPath);
            }

            // ===== Splash Image Support =====
            if (selectedSplashPath != null && new File(selectedSplashPath).exists()) {
                File drawableDir = new File(resDir, "drawable");
                if (!drawableDir.exists()) drawableDir.mkdirs();
                File destSplash = new File(drawableDir, "splash_logo.png");
                copyFile(new File(selectedSplashPath), destSplash);
            }

            toast(StringResourceManager.a().a((Context) this, R.string.ui_project_generated_at, projectDir.getAbsolutePath()));

            // ===== Start Compilation =====
            SystemLogPrinter.start(mLogger);

            Project project = new Project();
            project.setLibraries(Library.fromFile(new File(library)));

            File workingDir = new File(projectDir, "build_temp");
            if (!workingDir.exists() && !workingDir.mkdirs()) {
                throw new RuntimeException("Failed to create working directory");
            }
            project.setWorkingDirectory(workingDir);

            List<File> resourceDirs = new ArrayList<>();
            resourceDirs.add(resValuesDir.getParentFile()); // res/
            project.setResourcesFiles(resourceDirs);
            project.setJavaFile(javaDir);
            project.setManifestFile(manifestFile);
            project.setOutputFile(outPut);

            project.setVersionName(versionNameStr);
            project.setVersionCode(versionCode);
            if (!TextUtils.isEmpty(asset)) project.setAssetsFile(new File(asset));

            project.setLogger(mLogger);
            project.setMinSdk(minSdk);
            project.setTargetSdk(targetSdk);

            // ProGuard / R8
            // (CompilerAsyncTask should respect project flags if available)

            CompilerAsyncTask task = new CompilerAsyncTask(WebToApkActivity.this);
            task.execute(project);

        } catch (Exception e) {
            e.printStackTrace();
            toast(StringResourceManager.a().a((Context) this, R.string.ui_build_failed, e.getMessage()));
        }
    }

    private void generateDebugSupport(String packageName, File javaDir) throws IOException {
        // DebugActivity
        StringBuilder debug = new StringBuilder();
        debug.append("package ").append(packageName).append(";\n\n");
        debug.append("import android.app.Activity;\n");
        debug.append("import android.content.Intent;\n");
        debug.append("import android.os.Bundle;\n");
        debug.append("import android.text.SpannableStringBuilder;\n");
        debug.append("import android.widget.HorizontalScrollView;\n");
        debug.append("import android.widget.ScrollView;\n");
        debug.append("import android.widget.TextView;\n");
        debug.append("import java.util.HashMap;\n");
        debug.append("import java.util.Map;\n\n");
        debug.append("public class DebugActivity extends Activity {\n");
        debug.append("    private static final Map<String, String> exceptionMap = new HashMap<String, String>() {{\n");
        debug.append("        put(\"StringIndexOutOfBoundsException\", \"Invalid string operation\\n\");\n");
        debug.append("        put(\"IndexOutOfBoundsException\", \"Invalid list operation\\n\");\n");
        debug.append("        put(\"ArithmeticException\", \"Invalid arithmetical operation\\n\");\n");
        debug.append("        put(\"NumberFormatException\", \"Invalid toNumber block operation\\n\");\n");
        debug.append("        put(\"ActivityNotFoundException\", \"Invalid intent operation\\n\");\n");
        debug.append("    }};\n\n");
        debug.append("    @Override\n");
        debug.append("    protected void onCreate(Bundle savedInstanceState) {\n");
        debug.append("        super.onCreate(savedInstanceState);\n");
        debug.append("        SpannableStringBuilder formattedMessage = new SpannableStringBuilder();\n");
        debug.append("        Intent intent = getIntent();\n");
        debug.append("        String errorMessage = intent != null ? intent.getStringExtra(\"error\") : \"\";\n");
        debug.append("        if (errorMessage != null && !errorMessage.isEmpty()) {\n");
        debug.append("            String[] split = errorMessage.split(\"\\n\");\n");
        debug.append("            String exceptionType = split[0];\n");
        debug.append("            String message = exceptionMap.containsKey(exceptionType) ? exceptionMap.get(exceptionType) : \"\";\n");
        debug.append("            if (!message.isEmpty()) formattedMessage.append(message);\n");
        debug.append("            for (int i = 1; i < split.length; i++) {\n");
        debug.append("                formattedMessage.append(split[i]).append(\"\\n\");\n");
        debug.append("            }\n");
        debug.append("        } else {\n");
        debug.append("            formattedMessage.append(\"No error message available.\");\n");
        debug.append("        }\n");
        debug.append("        setTitle(getTitle() + \" Crashed\");\n");
        debug.append("        TextView errorView = new TextView(this);\n");
        debug.append("        errorView.setText(formattedMessage);\n");
        debug.append("        errorView.setTextIsSelectable(true);\n");
        debug.append("        HorizontalScrollView hscroll = new HorizontalScrollView(this);\n");
        debug.append("        ScrollView vscroll = new ScrollView(this);\n");
        debug.append("        hscroll.addView(vscroll);\n");
        debug.append("        vscroll.addView(errorView);\n");
        debug.append("        setContentView(hscroll);\n");
        debug.append("    }\n");
        debug.append("}\n");
        FileUtils.writeStringToFile(new File(javaDir, "DebugActivity.java"), debug.toString());

        // BlackLogger
        StringBuilder logger = new StringBuilder();
        logger.append("package ").append(packageName).append(";\n\n");
        logger.append("import android.content.Context;\n");
        logger.append("import android.content.Intent;\n");
        logger.append("import java.io.BufferedReader;\n");
        logger.append("import java.io.IOException;\n");
        logger.append("import java.io.InputStreamReader;\n\n");
        logger.append("public class BlackLogger {\n");
        logger.append("    private static volatile boolean isRunning = false;\n");
        logger.append("    private static Thread loggerThread = new Thread() {\n");
        logger.append("        @Override public void run() {\n");
        logger.append("            isRunning = true;\n");
        logger.append("            try {\n");
        logger.append("                Runtime.getRuntime().exec(\"logcat -c\");\n");
        logger.append("                Process process = Runtime.getRuntime().exec(\"logcat\");\n");
        logger.append("                try (BufferedReader br = new BufferedReader(new InputStreamReader(process.getInputStream()))) {\n");
        logger.append("                    String logTxt;\n");
        logger.append("                    while (isRunning && (logTxt = br.readLine()) != null) {\n");
        logger.append("                        broadcastLog(logTxt);\n");
        logger.append("                    }\n");
        logger.append("                }\n");
        logger.append("            } catch (IOException e) {\n");
        logger.append("                broadcastLog(e.getMessage());\n");
        logger.append("            }\n");
        logger.append("        }\n");
        logger.append("    };\n");
        logger.append("    public static synchronized void startLogging() {\n");
        logger.append("        if (!isRunning) loggerThread.start();\n");
        logger.append("    }\n");
        logger.append("    public static void broadcastLog(String log) {\n");
        logger.append("        Context context = BlackApplication.getContext();\n");
        logger.append("        if (context == null) return;\n");
        logger.append("        Intent intent = new Intent(\"pro.sketchware.ACTION_NEW_DEBUG_LOG\");\n");
        logger.append("        intent.putExtra(\"log\", log);\n");
        logger.append("        intent.putExtra(\"packageName\", context.getPackageName());\n");
        logger.append("        context.sendBroadcast(intent);\n");
        logger.append("    }\n");
        logger.append("}\n");
        FileUtils.writeStringToFile(new File(javaDir, "BlackLogger.java"), logger.toString());

        // BlackApplication
        StringBuilder app = new StringBuilder();
        app.append("package ").append(packageName).append(";\n\n");
        app.append("import android.app.Application;\n");
        app.append("import android.content.Context;\n");
        app.append("import android.content.Intent;\n");
        app.append("import android.os.Process;\n");
        app.append("import android.util.Log;\n\n");
        app.append("public class BlackApplication extends Application {\n");
        app.append("    private static Context mApplicationContext;\n");
        app.append("    public static Context getContext() { return mApplicationContext; }\n\n");
        app.append("    @Override public void onCreate() {\n");
        app.append("        mApplicationContext = getApplicationContext();\n");
        app.append("        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {\n");
        app.append("            Intent intent = new Intent(getApplicationContext(), DebugActivity.class);\n");
        app.append("            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);\n");
        app.append("            intent.putExtra(\"error\", Log.getStackTraceString(throwable));\n");
        app.append("            startActivity(intent);\n");
        app.append("            BlackLogger.broadcastLog(Log.getStackTraceString(throwable));\n");
        app.append("            Process.killProcess(Process.myPid());\n");
        app.append("            System.exit(1);\n");
        app.append("        });\n");
        app.append("        BlackLogger.startLogging();\n");
        app.append("        super.onCreate();\n");
        app.append("    }\n");
        app.append("}\n");
        FileUtils.writeStringToFile(new File(javaDir, "BlackApplication.java"), app.toString());
    }

    private void generateMainLayout(File resLayoutDir, boolean progress) throws IOException {
        StringBuilder layout = new StringBuilder();
        layout.append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n");
        layout.append("<FrameLayout xmlns:android=\"http://schemas.android.com/apk/res/android\"\n");
        layout.append("    android:layout_width=\"match_parent\"\n");
        layout.append("    android:layout_height=\"match_parent\">\n\n");

        layout.append("    <WebView\n");
        layout.append("        android:id=\"@+id/webView\"\n");
        layout.append("        android:layout_width=\"match_parent\"\n");
        layout.append("        android:layout_height=\"match_parent\" />\n\n");

        if (progress) {
            layout.append("    <ProgressBar\n");
            layout.append("        android:id=\"@+id/progressBar\"\n");
            layout.append("        style=\"?android:attr/progressBarStyleHorizontal\"\n");
            layout.append("        android:layout_width=\"match_parent\"\n");
            layout.append("        android:layout_height=\"4dp\"\n");
            layout.append("        android:layout_gravity=\"top\"\n");
            layout.append("        android:indeterminate=\"false\"\n");
            layout.append("        android:max=\"100\"\n");
            layout.append("        android:progress=\"0\"\n");
            layout.append("        android:visibility=\"gone\" />\n");
        }

        layout.append("</FrameLayout>\n");
        FileUtils.writeStringToFile(new File(resLayoutDir, "main.xml"), layout.toString());
    }

    private String generateAdvancedManifest(String packageName, String appLabel, String launcher,
                                            boolean cleartext, boolean debuggable, boolean hasSplash) {
        StringBuilder m = new StringBuilder();
        m.append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n");
        m.append("<manifest xmlns:android=\"http://schemas.android.com/apk/res/android\"\n");
        m.append("    package=\"").append(packageName).append("\">\n\n");

        m.append("    <uses-permission android:name=\"android.permission.INTERNET\" />\n");
        m.append("    <uses-permission android:name=\"android.permission.ACCESS_NETWORK_STATE\" />\n");
        m.append("    <uses-permission android:name=\"android.permission.WRITE_EXTERNAL_STORAGE\" android:maxSdkVersion=\"28\" />\n");
        m.append("    <uses-permission android:name=\"android.permission.READ_EXTERNAL_STORAGE\" android:maxSdkVersion=\"32\" />\n");
        if (safeIsChecked(switch_geolocation, false)) {
            m.append("    <uses-permission android:name=\"android.permission.ACCESS_FINE_LOCATION\" />\n");
            m.append("    <uses-permission android:name=\"android.permission.ACCESS_COARSE_LOCATION\" />\n");
        }

        m.append("\n    <application\n");
        m.append("        android:name=\".BlackApplication\"\n");
        m.append("        android:allowBackup=\"true\"\n");
        m.append("        android:icon=\"@mipmap/ic_launcher\"\n");
        m.append("        android:label=\"@string/app_name\"\n");
        m.append("        android:theme=\"@style/NoActionBar\"\n");
        m.append("        android:usesCleartextTraffic=\"").append(cleartext).append("\"\n");
        m.append("        android:requestLegacyExternalStorage=\"true\"\n");
        if (debuggable) m.append("        android:debuggable=\"true\"\n");
        m.append("        android:supportsRtl=\"true\">\n\n");

        if (hasSplash) {
            m.append("        <activity\n");
            m.append("            android:name=\".SplashActivity\"\n");
            m.append("            android:exported=\"true\"\n");
            m.append("            android:theme=\"@style/FullScreen\">\n");
            m.append("            <intent-filter>\n");
            m.append("                <action android:name=\"android.intent.action.MAIN\" />\n");
            m.append("                <category android:name=\"android.intent.category.LAUNCHER\" />\n");
            m.append("            </intent-filter>\n");
            m.append("        </activity>\n\n");

            m.append("        <activity\n");
            m.append("            android:name=\".MainActivity\"\n");
            m.append("            android:exported=\"false\"\n");
            m.append("            android:configChanges=\"orientation|keyboardHidden|screenSize|screenLayout|smallestScreenSize\"\n");
            m.append("            android:hardwareAccelerated=\"true\"\n");
            m.append("            android:windowSoftInputMode=\"adjustResize\" />\n\n");
        } else {
            m.append("        <activity\n");
            m.append("            android:name=\".MainActivity\"\n");
            m.append("            android:exported=\"true\"\n");
            m.append("            android:configChanges=\"orientation|keyboardHidden|screenSize|screenLayout|smallestScreenSize\"\n");
            m.append("            android:hardwareAccelerated=\"true\"\n");
            m.append("            android:windowSoftInputMode=\"adjustResize\">\n");
            m.append("            <intent-filter>\n");
            m.append("                <action android:name=\"android.intent.action.MAIN\" />\n");
            m.append("                <category android:name=\"android.intent.category.LAUNCHER\" />\n");
            m.append("            </intent-filter>\n");
            m.append("        </activity>\n\n");
        }

        m.append("        <activity android:name=\".DebugActivity\" android:exported=\"false\" />\n");
        m.append("    </application>\n");
        m.append("</manifest>\n");
        return m.toString();
    }

    private String escapeXml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&apos;");
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    // ===== Deprecated helpers (kept for compatibility) =====
    @Deprecated
    public void showMessage(String _s) {
        Toast.makeText(getApplicationContext(), _s, Toast.LENGTH_SHORT).show();
    }

    @Deprecated
    public int getLocationX(View _v) {
        int[] _location = new int[2];
        _v.getLocationInWindow(_location);
        return _location[0];
    }

    @Deprecated
    public int getLocationY(View _v) {
        int[] _location = new int[2];
        _v.getLocationInWindow(_location);
        return _location[1];
    }

    @Deprecated
    public int getRandom(int _min, int _max) {
        return new Random().nextInt(_max - _min + 1) + _min;
    }

    @Deprecated
    public ArrayList<Double> getCheckedItemPositionsToArray(ListView _list) {
        ArrayList<Double> _result = new ArrayList<>();
        SparseBooleanArray _arr = _list.getCheckedItemPositions();
        for (int i = 0; i < _arr.size(); i++) {
            if (_arr.valueAt(i)) _result.add((double) _arr.keyAt(i));
        }
        return _result;
    }

    @Deprecated
    public float getDip(int _input) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, _input, getResources().getDisplayMetrics());
    }

    @Deprecated
    public int getDisplayWidthPixels() {
        return getResources().getDisplayMetrics().widthPixels;
    }

    @Deprecated
    public int getDisplayHeightPixels() {
        return getResources().getDisplayMetrics().heightPixels;
    }

    // ==================== ICON & FILE HELPERS ====================

    private void copyIconToMipmap(File resDir, String iconPath) {
        try {
            File src = new File(iconPath);
            if (!src.exists()) return;

            // Copy to multiple densities for better quality
            String[] densities = {"mipmap-mdpi", "mipmap-hdpi", "mipmap-xhdpi", "mipmap-xxhdpi", "mipmap-xxxhdpi"};
            for (int i = 0; i < densities.length; i++) {
                File densDir = new File(resDir, densities[i]);
                if (!densDir.exists()) densDir.mkdirs();
                File dest = new File(densDir, "ic_launcher.png");
                copyFile(src, dest);
            }

            // Also put in drawable as fallback
            File drawableDir = new File(resDir, "drawable");
            if (!drawableDir.exists()) drawableDir.mkdirs();
            copyFile(src, new File(drawableDir, "ic_launcher.png"));
            copyFile(src, new File(drawableDir, "app_icon.png"));

        } catch (Exception e) {
            e.printStackTrace();
            toast(StringResourceManager.a().a((Context) this, R.string.ui_icon_copy_failed, e.getMessage()));
        }
    }

    private void copyFile(File src, File dest) throws IOException {
        if (src == null || !src.exists()) return;
        File parent = dest.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();

        InputStream in = new FileInputStream(src);
        OutputStream out = new FileOutputStream(dest);
        byte[] buf = new byte[4096];
        int len;
        while ((len = in.read(buf)) > 0) {
            out.write(buf, 0, len);
        }
        in.close();
        out.close();
    }
}
