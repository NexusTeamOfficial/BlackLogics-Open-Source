package com.nexusteam.blacklogics.util;

/**
 * Advanced MainActivity Generator for Web-to-APK
 * Fully Java 7 compatible (no lambdas).
 * Features: Splash, Theme, all WebView toggles, Exit Dialog, Progress,
 * Download support, File Upload, External links, Keep screen on, Inject JS/CSS, etc.
 */
public class MainActivityGenerator {

    // Basic
    private String packageName = "com.example.webapp";
    private String layoutName = "main";
    private String url = "https://example.com";

    // WebView Settings
    private boolean javaScriptEnabled = true;
    private boolean domStorageEnabled = true;
    private boolean databaseEnabled = true;
    private boolean appCacheEnabled = true;
    private boolean zoomEnabled = true;
    private boolean builtInZoomControls = true;
    private boolean displayZoomControls = false;
    private boolean fileAccess = true;
    private boolean contentAccess = true;
    private boolean geolocationEnabled = false;
    private boolean mediaPlaybackRequiresUserGesture = false;
    private boolean mixedContentAllowed = true;
    private boolean desktopMode = false;
    private String customUserAgent = "";
    private boolean hardwareAccelerated = true;
    private boolean showProgressBar = true;
    private boolean exitDialog = true;
    private boolean cleartextTraffic = true;

    // Extra advanced
    private boolean enableDownloads = true;
    private boolean enableFileUpload = true;
    private boolean openExternalLinks = false; // true = open in browser
    private boolean keepScreenOn = false;
    private boolean immersiveMode = false;
    private String injectJs = ""; // JS to run on page finished
    private String injectCss = "";

    // Theme / UI
    private String primaryColor = "#2196F3";
    private String statusBarColor = "#1976D2";
    private boolean lightStatusBar = false;
    private String navBarColor = "#000000";
    private String orientation = "unspecified"; // portrait, landscape, unspecified, sensor
    private boolean edgeToEdge = true;

    // Splash
    private boolean splashEnabled = false;
    private int splashDuration = 2500;
    private String splashBgColor = "#FFFFFF";

    // ===== Setters =====
    public MainActivityGenerator setPackageName(String packageName) { this.packageName = packageName; return this; }
    public MainActivityGenerator setLayoutName(String layoutName) { this.layoutName = layoutName; return this; }
    public MainActivityGenerator setURL(String url) { this.url = url; return this; }

    public MainActivityGenerator setJavaScriptEnabled(boolean v) { this.javaScriptEnabled = v; return this; }
    public MainActivityGenerator setDomStorageEnabled(boolean v) { this.domStorageEnabled = v; return this; }
    public MainActivityGenerator setDatabaseEnabled(boolean v) { this.databaseEnabled = v; return this; }
    public MainActivityGenerator setAppCacheEnabled(boolean v) { this.appCacheEnabled = v; return this; }
    public MainActivityGenerator setZoomEnabled(boolean v) { this.zoomEnabled = v; return this; }
    public MainActivityGenerator setBuiltInZoomControls(boolean v) { this.builtInZoomControls = v; return this; }
    public MainActivityGenerator setDisplayZoomControls(boolean v) { this.displayZoomControls = v; return this; }
    public MainActivityGenerator setFileAccess(boolean v) { this.fileAccess = v; return this; }
    public MainActivityGenerator setContentAccess(boolean v) { this.contentAccess = v; return this; }
    public MainActivityGenerator setGeolocationEnabled(boolean v) { this.geolocationEnabled = v; return this; }
    public MainActivityGenerator setMediaPlaybackRequiresUserGesture(boolean v) { this.mediaPlaybackRequiresUserGesture = v; return this; }
    public MainActivityGenerator setMixedContentAllowed(boolean v) { this.mixedContentAllowed = v; return this; }
    public MainActivityGenerator setDesktopMode(boolean v) { this.desktopMode = v; return this; }
    public MainActivityGenerator setCustomUserAgent(String ua) { this.customUserAgent = ua != null ? ua : ""; return this; }
    public MainActivityGenerator setHardwareAccelerated(boolean v) { this.hardwareAccelerated = v; return this; }
    public MainActivityGenerator setShowProgressBar(boolean v) { this.showProgressBar = v; return this; }
    public MainActivityGenerator setExitDialog(boolean v) { this.exitDialog = v; return this; }
    public MainActivityGenerator setCleartextTraffic(boolean v) { this.cleartextTraffic = v; return this; }

    public MainActivityGenerator setEnableDownloads(boolean v) { this.enableDownloads = v; return this; }
    public MainActivityGenerator setEnableFileUpload(boolean v) { this.enableFileUpload = v; return this; }
    public MainActivityGenerator setOpenExternalLinks(boolean v) { this.openExternalLinks = v; return this; }
    public MainActivityGenerator setKeepScreenOn(boolean v) { this.keepScreenOn = v; return this; }
    public MainActivityGenerator setImmersiveMode(boolean v) { this.immersiveMode = v; return this; }
    public MainActivityGenerator setInjectJs(String js) { this.injectJs = js != null ? js : ""; return this; }
    public MainActivityGenerator setInjectCss(String css) { this.injectCss = css != null ? css : ""; return this; }

    public MainActivityGenerator setPrimaryColor(String c) { this.primaryColor = c; return this; }
    public MainActivityGenerator setStatusBarColor(String c) { this.statusBarColor = c; return this; }
    public MainActivityGenerator setLightStatusBar(boolean v) { this.lightStatusBar = v; return this; }
    public MainActivityGenerator setNavBarColor(String c) { this.navBarColor = c; return this; }
    public MainActivityGenerator setOrientation(String o) { this.orientation = o; return this; }
    public MainActivityGenerator setEdgeToEdge(boolean v) { this.edgeToEdge = v; return this; }

    public MainActivityGenerator setSplashEnabled(boolean v) { this.splashEnabled = v; return this; }
    public MainActivityGenerator setSplashDuration(int ms) { this.splashDuration = ms; return this; }
    public MainActivityGenerator setSplashBgColor(String c) { this.splashBgColor = c; return this; }

    // ===== Generate MainActivity (Java 7) =====
    public String generateMainActivity() {
        StringBuilder sb = new StringBuilder();

        sb.append("package ").append(packageName).append(";\n\n");

        // Imports
        sb.append("import android.annotation.SuppressLint;\n");
        sb.append("import android.app.Activity;\n");
        sb.append("import android.app.AlertDialog;\n");
        sb.append("import android.app.DownloadManager;\n");
        sb.append("import android.content.Context;\n");
        sb.append("import android.content.DialogInterface;\n");
        sb.append("import android.content.Intent;\n");
        sb.append("import android.content.pm.ActivityInfo;\n");
        sb.append("import android.graphics.Bitmap;\n");
        sb.append("import android.graphics.Color;\n");
        sb.append("import android.net.Uri;\n");
        sb.append("import android.os.Build;\n");
        sb.append("import android.os.Bundle;\n");
        sb.append("import android.os.Environment;\n");
        sb.append("import android.view.View;\n");
        sb.append("import android.view.Window;\n");
        sb.append("import android.view.WindowManager;\n");
        sb.append("import android.webkit.CookieManager;\n");
        sb.append("import android.webkit.DownloadListener;\n");
        sb.append("import android.webkit.GeolocationPermissions;\n");
        sb.append("import android.webkit.URLUtil;\n");
        sb.append("import android.webkit.ValueCallback;\n");
        sb.append("import android.webkit.WebChromeClient;\n");
        sb.append("import android.webkit.WebResourceRequest;\n");
        sb.append("import android.webkit.WebSettings;\n");
        sb.append("import android.webkit.WebView;\n");
        sb.append("import android.webkit.WebViewClient;\n");
        sb.append("import android.widget.FrameLayout;\n");
        sb.append("import android.widget.ProgressBar;\n");
        sb.append("import android.widget.Toast;\n\n");

        sb.append("public class MainActivity extends Activity {\n\n");
        sb.append("    private WebView webView;\n");
        if (showProgressBar) {
            sb.append("    private ProgressBar progressBar;\n");
        }
        if (enableFileUpload) {
            sb.append("    private ValueCallback<Uri[]> filePathCallback;\n");
            sb.append("    private static final int FILE_CHOOSER_REQUEST = 1001;\n");
        }
        sb.append("\n");

        // onCreate
        sb.append("    @SuppressLint(\"SetJavaScriptEnabled\")\n");
        sb.append("    @Override\n");
        sb.append("    protected void onCreate(Bundle savedInstanceState) {\n");
        sb.append("        super.onCreate(savedInstanceState);\n\n");

        // Orientation
        if ("portrait".equalsIgnoreCase(orientation)) {
            sb.append("        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);\n");
        } else if ("landscape".equalsIgnoreCase(orientation)) {
            sb.append("        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);\n");
        } else if ("sensor".equalsIgnoreCase(orientation)) {
            sb.append("        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR);\n");
        }

        if (keepScreenOn) {
            sb.append("        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);\n");
        }

        sb.append("        setupSystemBars();\n\n");
        sb.append("        setContentView(R.layout.").append(layoutName).append(");\n");
        sb.append("        initialize();\n");
        sb.append("    }\n\n");

        // setupSystemBars
        sb.append("    private void setupSystemBars() {\n");
        sb.append("        Window window = getWindow();\n");
        if (edgeToEdge || immersiveMode) {
            sb.append("        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {\n");
            sb.append("            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);\n");
            sb.append("            window.setStatusBarColor(Color.parseColor(\"").append(statusBarColor).append("\"));\n");
            sb.append("            window.setNavigationBarColor(Color.parseColor(\"").append(navBarColor).append("\"));\n");
            sb.append("        }\n");
            if (lightStatusBar) {
                sb.append("        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {\n");
                sb.append("            View decor = window.getDecorView();\n");
                sb.append("            int flags = decor.getSystemUiVisibility();\n");
                sb.append("            flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;\n");
                sb.append("            decor.setSystemUiVisibility(flags);\n");
                sb.append("        }\n");
            }
            if (immersiveMode) {
                sb.append("        // Immersive\n");
                sb.append("        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {\n");
                sb.append("            window.getDecorView().setSystemUiVisibility(\n");
                sb.append("                View.SYSTEM_UI_FLAG_LAYOUT_STABLE\n");
                sb.append("                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION\n");
                sb.append("                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN\n");
                sb.append("                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION\n");
                sb.append("                | View.SYSTEM_UI_FLAG_FULLSCREEN\n");
                sb.append("                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);\n");
                sb.append("        }\n");
            }
        }
        sb.append("    }\n\n");

        // initialize
        sb.append("    private void initialize() {\n");
        sb.append("        webView = (WebView) findViewById(R.id.webView);\n");
        if (showProgressBar) {
            sb.append("        progressBar = (ProgressBar) findViewById(R.id.progressBar);\n");
        }
        sb.append("\n");

        sb.append("        WebSettings ws = webView.getSettings();\n");
        sb.append("        ws.setJavaScriptEnabled(").append(javaScriptEnabled).append(");\n");
        sb.append("        ws.setDomStorageEnabled(").append(domStorageEnabled).append(");\n");
        sb.append("        ws.setDatabaseEnabled(").append(databaseEnabled).append(");\n");
        if (appCacheEnabled) {
            sb.append("        try { ws.setAppCacheEnabled(true); } catch (Exception e) { /* ignored */ }\n");
        }
        sb.append("        ws.setLoadWithOverviewMode(true);\n");
        sb.append("        ws.setUseWideViewPort(true);\n");
        sb.append("        ws.setSupportZoom(").append(zoomEnabled).append(");\n");
        sb.append("        ws.setBuiltInZoomControls(").append(builtInZoomControls).append(");\n");
        sb.append("        ws.setDisplayZoomControls(").append(displayZoomControls).append(");\n");
        sb.append("        ws.setAllowFileAccess(").append(fileAccess).append(");\n");
        sb.append("        ws.setAllowContentAccess(").append(contentAccess).append(");\n");
        sb.append("        ws.setGeolocationEnabled(").append(geolocationEnabled).append(");\n");
        sb.append("        ws.setMediaPlaybackRequiresUserGesture(").append(mediaPlaybackRequiresUserGesture).append(");\n");
        sb.append("        ws.setCacheMode(WebSettings.LOAD_DEFAULT);\n");
        sb.append("        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {\n");
        sb.append("            ws.setMixedContentMode(").append(mixedContentAllowed ? "WebSettings.MIXED_CONTENT_ALWAYS_ALLOW" : "WebSettings.MIXED_CONTENT_NEVER_ALLOW").append(");\n");
        sb.append("        }\n");

        if (desktopMode) {
            sb.append("        String desktopUA = \"Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36\";\n");
            sb.append("        ws.setUserAgentString(desktopUA);\n");
        } else if (customUserAgent != null && customUserAgent.trim().length() > 0) {
            sb.append("        ws.setUserAgentString(\"").append(escape(customUserAgent)).append("\");\n");
        }

        if (hardwareAccelerated) {
            sb.append("        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {\n");
            sb.append("            webView.setLayerType(View.LAYER_TYPE_HARDWARE, null);\n");
            sb.append("        }\n");
        } else {
            sb.append("        webView.setLayerType(View.LAYER_TYPE_SOFTWARE, null);\n");
        }

        sb.append("\n");

        // WebViewClient
        sb.append("        webView.setWebViewClient(new WebViewClient() {\n");
        sb.append("            @Override\n");
        sb.append("            public boolean shouldOverrideUrlLoading(WebView view, String url) {\n");
        if (openExternalLinks) {
            sb.append("                if (url != null && (url.startsWith(\"http://\") || url.startsWith(\"https://\"))) {\n");
            sb.append("                    if (!url.contains(\"").append(extractHost(url)).append("\")) {\n");
            sb.append("                        try {\n");
            sb.append("                            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));\n");
            sb.append("                            startActivity(i);\n");
            sb.append("                            return true;\n");
            sb.append("                        } catch (Exception e) { }\n");
            sb.append("                    }\n");
            sb.append("                }\n");
        }
        sb.append("                view.loadUrl(url);\n");
        sb.append("                return true;\n");
        sb.append("            }\n\n");

        sb.append("            @Override\n");
        sb.append("            public void onPageStarted(WebView view, String url, Bitmap favicon) {\n");
        sb.append("                super.onPageStarted(view, url, favicon);\n");
        if (showProgressBar) {
            sb.append("                if (progressBar != null) progressBar.setVisibility(View.VISIBLE);\n");
        }
        sb.append("            }\n\n");

        sb.append("            @Override\n");
        sb.append("            public void onPageFinished(WebView view, String url) {\n");
        sb.append("                super.onPageFinished(view, url);\n");
        if (showProgressBar) {
            sb.append("                if (progressBar != null) progressBar.setVisibility(View.GONE);\n");
        }
        // Inject CSS
        if (injectCss != null && injectCss.trim().length() > 0) {
            sb.append("                String css = \"").append(escape(injectCss)).append("\";\n");
            sb.append("                String jsCss = \"var style = document.createElement('style'); style.innerHTML = '\" + css + \"'; document.head.appendChild(style);\";\n");
            sb.append("                view.loadUrl(\"javascript:\" + jsCss);\n");
        }
        // Inject JS
        if (injectJs != null && injectJs.trim().length() > 0) {
            sb.append("                view.loadUrl(\"javascript:").append(escape(injectJs)).append("\");\n");
        }
        sb.append("            }\n");
        sb.append("        });\n\n");

        // WebChromeClient
        sb.append("        webView.setWebChromeClient(new WebChromeClient() {\n");
        if (showProgressBar) {
            sb.append("            @Override\n");
            sb.append("            public void onProgressChanged(WebView view, int newProgress) {\n");
            sb.append("                if (progressBar != null) {\n");
            sb.append("                    progressBar.setProgress(newProgress);\n");
            sb.append("                    if (newProgress >= 100) {\n");
            sb.append("                        progressBar.setVisibility(View.GONE);\n");
            sb.append("                    } else {\n");
            sb.append("                        progressBar.setVisibility(View.VISIBLE);\n");
            sb.append("                    }\n");
            sb.append("                }\n");
            sb.append("            }\n");
        }
        if (geolocationEnabled) {
            sb.append("            @Override\n");
            sb.append("            public void onGeolocationPermissionsShowPrompt(String origin, GeolocationPermissions.Callback callback) {\n");
            sb.append("                callback.invoke(origin, true, false);\n");
            sb.append("            }\n");
        }
        if (enableFileUpload) {
            sb.append("            // File Upload support\n");
            sb.append("            @Override\n");
            sb.append("            public boolean onShowFileChooser(WebView webView, ValueCallback<Uri[]> filePathCallback,\n");
            sb.append("                    WebChromeClient.FileChooserParams fileChooserParams) {\n");
            sb.append("                if (MainActivity.this.filePathCallback != null) {\n");
            sb.append("                    MainActivity.this.filePathCallback.onReceiveValue(null);\n");
            sb.append("                }\n");
            sb.append("                MainActivity.this.filePathCallback = filePathCallback;\n");
            sb.append("                Intent intent = fileChooserParams.createIntent();\n");
            sb.append("                try {\n");
            sb.append("                    startActivityForResult(intent, FILE_CHOOSER_REQUEST);\n");
            sb.append("                } catch (Exception e) {\n");
            sb.append("                    MainActivity.this.filePathCallback = null;\n");
            sb.append("                    return false;\n");
            sb.append("                }\n");
            sb.append("                return true;\n");
            sb.append("            }\n");
        }
        sb.append("        });\n\n");

        // Download Listener
        if (enableDownloads) {
            sb.append("        webView.setDownloadListener(new DownloadListener() {\n");
            sb.append("            @Override\n");
            sb.append("            public void onDownloadStart(String url, String userAgent, String contentDisposition,\n");
            sb.append("                    String mimeType, long contentLength) {\n");
            sb.append("                try {\n");
            sb.append("                    DownloadManager.Request request = new DownloadManager.Request(Uri.parse(url));\n");
            sb.append("                    request.setMimeType(mimeType);\n");
            sb.append("                    String cookies = CookieManager.getInstance().getCookie(url);\n");
            sb.append("                    request.addRequestHeader(\"cookie\", cookies);\n");
            sb.append("                    request.addRequestHeader(\"User-Agent\", userAgent);\n");
            sb.append("                    request.setDescription(\"Downloading file...\");\n");
            sb.append("                    request.setTitle(URLUtil.guessFileName(url, contentDisposition, mimeType));\n");
            sb.append("                    request.allowScanningByMediaScanner();\n");
            sb.append("                    request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);\n");
            sb.append("                    request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS,\n");
            sb.append("                            URLUtil.guessFileName(url, contentDisposition, mimeType));\n");
            sb.append("                    DownloadManager dm = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);\n");
            sb.append("                    dm.enqueue(request);\n");
            sb.append("                    Toast.makeText(getApplicationContext(), \"Downloading...\", Toast.LENGTH_SHORT).show();\n");
            sb.append("                } catch (Exception e) {\n");
            sb.append("                    Toast.makeText(getApplicationContext(), \"Download failed\", Toast.LENGTH_SHORT).show();\n");
            sb.append("                }\n");
            sb.append("            }\n");
            sb.append("        });\n\n");
        }

        sb.append("        webView.loadUrl(\"").append(escape(url)).append("\");\n");
        sb.append("    }\n\n");

        // onActivityResult for file upload
        if (enableFileUpload) {
            sb.append("    @Override\n");
            sb.append("    protected void onActivityResult(int requestCode, int resultCode, Intent data) {\n");
            sb.append("        if (requestCode == FILE_CHOOSER_REQUEST) {\n");
            sb.append("            if (filePathCallback == null) return;\n");
            sb.append("            Uri[] results = null;\n");
            sb.append("            if (resultCode == Activity.RESULT_OK && data != null) {\n");
            sb.append("                String dataString = data.getDataString();\n");
            sb.append("                if (dataString != null) {\n");
            sb.append("                    results = new Uri[]{Uri.parse(dataString)};\n");
            sb.append("                }\n");
            sb.append("            }\n");
            sb.append("            filePathCallback.onReceiveValue(results);\n");
            sb.append("            filePathCallback = null;\n");
            sb.append("        } else {\n");
            sb.append("            super.onActivityResult(requestCode, resultCode, data);\n");
            sb.append("        }\n");
            sb.append("    }\n\n");
        }

        // onBackPressed
        sb.append("    @Override\n");
        sb.append("    public void onBackPressed() {\n");
        sb.append("        if (webView != null && webView.canGoBack()) {\n");
        sb.append("            webView.goBack();\n");
        sb.append("        } else {\n");
        if (exitDialog) {
            sb.append("            new AlertDialog.Builder(this)\n");
            sb.append("                .setTitle(\"Exit\")\n");
            sb.append("                .setMessage(\"Do you want to exit the app?\")\n");
            sb.append("                .setPositiveButton(\"Yes\", new DialogInterface.OnClickListener() {\n");
            sb.append("                    @Override\n");
            sb.append("                    public void onClick(DialogInterface dialog, int which) {\n");
            sb.append("                        MainActivity.super.onBackPressed();\n");
            sb.append("                    }\n");
            sb.append("                })\n");
            sb.append("                .setNegativeButton(\"No\", null)\n");
            sb.append("                .show();\n");
        } else {
            sb.append("            super.onBackPressed();\n");
        }
        sb.append("        }\n");
        sb.append("    }\n\n");

        // onDestroy
        sb.append("    @Override\n");
        sb.append("    protected void onDestroy() {\n");
        sb.append("        if (webView != null) {\n");
        sb.append("            webView.stopLoading();\n");
        sb.append("            webView.loadUrl(\"about:blank\");\n");
        sb.append("            webView.clearHistory();\n");
        sb.append("            webView.removeAllViews();\n");
        sb.append("            webView.destroy();\n");
        sb.append("            webView = null;\n");
        sb.append("        }\n");
        sb.append("        super.onDestroy();\n");
        sb.append("    }\n");

        sb.append("}\n");
        return sb.toString();
    }

    // ===== Splash Activity (Java 7) =====
    public String generateSplashActivity() {
        if (!splashEnabled) return null;

        StringBuilder sb = new StringBuilder();
        sb.append("package ").append(packageName).append(";\n\n");
        sb.append("import android.app.Activity;\n");
        sb.append("import android.content.Intent;\n");
        sb.append("import android.graphics.Color;\n");
        sb.append("import android.os.Bundle;\n");
        sb.append("import android.os.Handler;\n");
        sb.append("import android.view.Gravity;\n");
        sb.append("import android.view.View;\n");
        sb.append("import android.view.Window;\n");
        sb.append("import android.view.WindowManager;\n");
        sb.append("import android.widget.ImageView;\n");
        sb.append("import android.widget.LinearLayout;\n\n");

        sb.append("public class SplashActivity extends Activity {\n\n");
        sb.append("    @Override\n");
        sb.append("    protected void onCreate(Bundle savedInstanceState) {\n");
        sb.append("        super.onCreate(savedInstanceState);\n\n");
        sb.append("        requestWindowFeature(Window.FEATURE_NO_TITLE);\n");
        sb.append("        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,\n");
        sb.append("                WindowManager.LayoutParams.FLAG_FULLSCREEN);\n\n");

        sb.append("        LinearLayout root = new LinearLayout(this);\n");
        sb.append("        root.setOrientation(LinearLayout.VERTICAL);\n");
        sb.append("        root.setBackgroundColor(Color.parseColor(\"").append(splashBgColor).append("\"));\n");
        sb.append("        root.setGravity(Gravity.CENTER);\n\n");

        sb.append("        ImageView logo = new ImageView(this);\n");
        sb.append("        try {\n");
        sb.append("            // Try splash_logo first, then app icon\n");
        sb.append("            int resId = getResources().getIdentifier(\"splash_logo\", \"drawable\", getPackageName());\n");
        sb.append("            if (resId == 0) resId = getResources().getIdentifier(\"ic_launcher\", \"mipmap\", getPackageName());\n");
        sb.append("            if (resId != 0) logo.setImageResource(resId);\n");
        sb.append("        } catch (Exception e) { }\n");
        sb.append("        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(120), dp(120));\n");
        sb.append("        logo.setLayoutParams(lp);\n");
        sb.append("        root.addView(logo);\n\n");

        sb.append("        setContentView(root);\n\n");

        sb.append("        new Handler().postDelayed(new Runnable() {\n");
        sb.append("            @Override\n");
        sb.append("            public void run() {\n");
        sb.append("                Intent intent = new Intent(SplashActivity.this, MainActivity.class);\n");
        sb.append("                startActivity(intent);\n");
        sb.append("                finish();\n");
        sb.append("                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);\n");
        sb.append("            }\n");
        sb.append("        }, ").append(splashDuration).append(");\n");
        sb.append("    }\n\n");

        sb.append("    private int dp(int value) {\n");
        sb.append("        float density = getResources().getDisplayMetrics().density;\n");
        sb.append("        return (int) (value * density + 0.5f);\n");
        sb.append("    }\n");
        sb.append("}\n");
        return sb.toString();
    }

    private String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
    }

    private String extractHost(String url) {
        try {
            if (url == null) return "example.com";
            // simple extract
            String u = url.replace("https://", "").replace("http://", "");
            int slash = u.indexOf('/');
            if (slash > 0) u = u.substring(0, slash);
            return u;
        } catch (Exception e) {
            return "example.com";
        }
    }
}
