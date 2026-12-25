package com.nexusteam.blacklogics.design;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.color.DynamicColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import com.nexusteam.blacklogics.R;
import com.nexusteam.blacklogics.development.Complex;
import com.nexusteam.blacklogics.development.ProjectBuilder;
import com.nexusteam.blacklogics.lib.language.LanguageManager;
import com.nexusteam.blacklogics.utils.FileUtil;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Project ko Android Studio structure me export karta hai.
 *
 * Export ka asli kaam {@link Complex#exportProject} karta hai - wo Gradle project
 * banata hai (app/src/main/java, res, AndroidManifest.xml, build.gradle,
 * settings.gradle, gradle.properties, proguard-rules.pro) aur usko ek .zip me
 * pack kar deta hai. Ye screen bas usko chalati hai:
 *
 *   - destination folder chunna
 *   - pehle project files generate karna (ProjectBuilder) ya nahi
 *   - assets (fonts/sounds) saath export karne ka toggle
 *   - progress dikhana
 *
 * Intent extra: "sc_id"
 * Theme: @style/Theme.AppCompatManager (Material Manager / AppCompat Manager jaisa)
 */
public class ExportProjectActivity extends AppCompatActivity {

    private static final boolean USE_DYNAMIC_COLORS = true;

    /** Default export folder: /storage/emulated/0/BlackLogicsExport */
    private static final String DEFAULT_EXPORT_DIR = "BlackLogicsExport";

    private String scId;
    private Complex complex;

    private CoordinatorLayout root;
    private AppBarLayout appBar;
    private MaterialToolbar toolbar;
    private RecyclerView recycler;
    private ExtendedFloatingActionButton fab;

    private RowAdapter adapter;

    private String destinationPath = "";
    private boolean generateProjectFirst = true;
    private boolean includeAssets = true;

    private boolean exporting = false;

    // ------------------------------------------------------------------ lifecycle

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LanguageManager.apply(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        if (USE_DYNAMIC_COLORS) com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
        super.onCreate(savedInstanceState);

        scId = getIntent() != null ? getIntent().getStringExtra("sc_id") : null;
        if (scId == null) scId = "";

        complex = new Complex();
        complex.setC(this);
        complex.setId(scId);

        destinationPath = FileUtil.getExternalStorageDir() + DEFAULT_EXPORT_DIR;

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat bars =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        bars.setAppearanceLightStatusBars(!night);
        bars.setAppearanceLightNavigationBars(!night);

        // Layout file missing ho to bhi crash na ho - fallback code me UI banata hai.
        try {
            setContentView(R.layout.export_layout);
        } catch (Throwable t) {
            android.util.Log.w("ExportProject", "export_layout load fail: " + t.getMessage());
        }

        root = findViewById(R.id.root);
        appBar = findViewById(R.id.app_bar);
        toolbar = findViewById(R.id.toolbar);
        recycler = findViewById(R.id.recycler);
        fab = findViewById(R.id.fab);

        // Layout me views na mile (ya root id missing ho) to crash mat karo -
        // poora screen code me bana lete hain.
        ensureUi();

        if (toolbar != null) {
            setSupportActionBar(toolbar);
            toolbar.setTitle("Export project");
            toolbar.setNavigationOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { goBack(); }
            });
        }

        adapter = new RowAdapter();
        if (recycler != null) {
            recycler.setLayoutManager(new LinearLayoutManager(this));
            recycler.setAdapter(adapter);
            recycler.addOnScrollListener(new RecyclerView.OnScrollListener() {
                @Override public void onScrolled(@NonNull RecyclerView rv, int dx, int dy) {
                    if (fab == null) return;
                    if (dy > 4) fab.shrink();
                    else if (dy < -4) fab.extend();
                }
            });
        }

        View insetsTarget = root != null ? root : findViewById(android.R.id.content);
        if (insetsTarget != null) ViewCompat.setOnApplyWindowInsetsListener(insetsTarget, new OnApplyWindowInsetsListener() {
            @NonNull
            @Override
            public WindowInsetsCompat onApplyWindowInsets(@NonNull View v, @NonNull WindowInsetsCompat insets) {
                Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                        | WindowInsetsCompat.Type.displayCutout());
                if (appBar != null) appBar.setPadding(sb.left, sb.top, sb.right, 0);
                if (recycler != null) {
                    recycler.setPadding(dp(16) + sb.left, dp(8), dp(16) + sb.right, dp(96) + sb.bottom);
                }
                if (fab != null && fab.getLayoutParams() instanceof CoordinatorLayout.LayoutParams) {
                    CoordinatorLayout.LayoutParams lp = (CoordinatorLayout.LayoutParams) fab.getLayoutParams();
                    lp.bottomMargin = dp(16) + sb.bottom;
                    lp.rightMargin = dp(16) + sb.right;
                    lp.leftMargin = dp(16) + sb.left;
                    fab.setLayoutParams(lp);
                }
                return insets;
            }
        });

        if (fab != null) {
            fab.setText("Export");
            fab.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { startExport(); }
            });
        }

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() { goBack(); }
        });

        rebuild();
    }

    private void goBack() {
        if (exporting) {
            snack("Export chal raha hai, khatam hone do");
            return;
        }
        finish();
    }

    // ------------------------------------------------------------------ rows

    /**
     * Layout me zaroori views na mile to screen code me bana dete hain.
     * Isse galat/missing layout file ki wajah se app crash nahi hoti.
     */
    private void ensureUi() {
        if (root != null && recycler != null && fab != null && toolbar != null) {
            return;
        }

        CoordinatorLayout container = new CoordinatorLayout(this);
        container.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        AppBarLayout bar = new AppBarLayout(this);
        bar.setLayoutParams(new CoordinatorLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        MaterialToolbar tb = new MaterialToolbar(this);
        AppBarLayout.LayoutParams tbParams = new AppBarLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(56));
        tb.setLayoutParams(tbParams);
        bar.addView(tb);

        RecyclerView rv = new RecyclerView(this);
        CoordinatorLayout.LayoutParams rvParams = new CoordinatorLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        rvParams.setBehavior(new AppBarLayout.ScrollingViewBehavior());
        rv.setLayoutParams(rvParams);
        rv.setClipToPadding(false);
        rv.setPadding(dp(16), dp(8), dp(16), dp(96));

        ExtendedFloatingActionButton f = new ExtendedFloatingActionButton(this);
        CoordinatorLayout.LayoutParams fParams = new CoordinatorLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        fParams.gravity = android.view.Gravity.BOTTOM | android.view.Gravity.END;
        fParams.setMargins(dp(16), 0, dp(16), dp(16));
        f.setLayoutParams(fParams);

        container.addView(bar);
        container.addView(rv);
        container.addView(f);

        setContentView(container);

        root = container;
        appBar = bar;
        toolbar = tb;
        recycler = rv;
        fab = f;
    }

    private void rebuild() {
        List<Row> rows = new ArrayList<Row>();

        rows.add(Row.header("DESTINATION"));

        rows.add(Row.action("Export folder", destinationPath, new Runnable() {
            @Override public void run() { askDestination(); }
        }));

        rows.add(Row.action("Project name", safeProjectName(), new Runnable() {
            @Override public void run() { askProjectName(); }
        }));

        rows.add(Row.header("WHAT TO EXPORT"));

        rows.add(Row.toggle("Generate project files first",
                "Build se pehle java/res/manifest dobara likhta hai (recommended)",
                generateProjectFirst, new Row.ToggleListener() {
                    @Override public void onChanged(boolean on) {
                        generateProjectFirst = on;
                        rebuild();
                    }
                }));

        rows.add(Row.toggle("Assets bhi export karo",
                "app/src/main/assets (fonts, sounds) Android Studio project me jayenge",
                includeAssets, new Row.ToggleListener() {
                    @Override public void onChanged(boolean on) {
                        includeAssets = on;
                        rebuild();
                    }
                }));

        rows.add(Row.header("OUTPUT"));

        rows.add(Row.info("Structure",
                "app/src/main/java  •  app/src/main/res  •  app/src/main/assets\n"
                        + "AndroidManifest.xml  •  app/libs (jars)\n"
                        + "build.gradle  •  settings.gradle  •  gradle.properties"));

        rows.add(Row.info("Result",
                safeProjectName() + ".zip  (Android Studio me File > Open se khulega)"));

        adapter.setRows(rows);
    }

    private String safeProjectName() {
        String name = null;
        try {
            name = complex != null ? complex.getProjectName() : null;
        } catch (Throwable ignored) {
        }
        if (name == null || name.trim().isEmpty()) {
            name = scId == null || scId.trim().isEmpty() ? "project" : "project_" + scId;
        }
        return name;
    }

    private void askDestination() {
        final TextInputEditText input = buildInput("Folder path", destinationPath);

        new MaterialAlertDialogBuilder(this)
                .setTitle("Export folder")
                .setView(wrapInput(input))
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Set", new android.content.DialogInterface.OnClickListener() {
                    @Override public void onClick(android.content.DialogInterface dialog, int which) {
                        String value = input.getText() != null ? input.getText().toString().trim() : "";
                        if (value.isEmpty()) {
                            snack("Path khaali nahi ho sakta");
                            return;
                        }
                        destinationPath = value;
                        rebuild();
                    }
                })
                .show();
    }

    private void askProjectName() {
        final TextInputEditText input = buildInput("Project name", safeProjectName());

        new MaterialAlertDialogBuilder(this)
                .setTitle("Project name")
                .setView(wrapInput(input))
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Set", new android.content.DialogInterface.OnClickListener() {
                    @Override public void onClick(android.content.DialogInterface dialog, int which) {
                        String value = input.getText() != null ? input.getText().toString().trim() : "";
                        if (value.isEmpty()) {
                            snack("Naam khaali nahi ho sakta");
                            return;
                        }
                        try {
                            complex.setProjectName(value);
                        } catch (Throwable t) {
                            snack("Naam save nahi hua: " + t.getMessage());
                        }
                        rebuild();
                    }
                })
                .show();
    }

    private TextInputEditText buildInput(String hint, String value) {
        TextInputEditText input = new TextInputEditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setSingleLine(true);
        input.setHint(hint);
        if (value != null) input.setText(value);
        return input;
    }

    /** Dialog ke liye TextInputLayout wala padding box. */
    private View wrapInput(TextInputEditText input) {
        TextInputLayout layout = new TextInputLayout(this);
        layout.setHintEnabled(true);
        layout.setBoxBackgroundMode(TextInputLayout.BOX_BACKGROUND_OUTLINE);
        layout.addView(input, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(24);
        container.setPadding(pad, dp(8), pad, 0);
        container.addView(layout, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        return container;
    }

    // ------------------------------------------------------------------ export

    private void startExport() {
        if (exporting) return;

        if (scId == null || scId.trim().isEmpty()) {
            snack("Project id nahi mila (sc_id)");
            return;
        }
        if (destinationPath == null || destinationPath.trim().isEmpty()) {
            snack("Pehle export folder chuno");
            return;
        }

        final File exportDir = new File(destinationPath.trim());
        if (!exportDir.exists() && !exportDir.mkdirs()) {
            snack("Folder nahi ban paya: " + exportDir.getAbsolutePath());
            return;
        }

        exporting = true;
        if (fab != null) fab.setEnabled(false);

        final ProgressBar bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(100);
        bar.setProgress(0);

        final TextView label = new TextView(this);
        label.setText("Shuru kar rahe hain...");
        int pad = dp(24);
        label.setPadding(pad, dp(16), pad, dp(4));

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.addView(label);
        body.addView(bar, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        final androidx.appcompat.app.AlertDialog progressDialog = new MaterialAlertDialogBuilder(this)
                .setTitle("Exporting project")
                .setView(body)
                .setCancelable(false)
                .create();
        progressDialog.show();

        new Thread(new Runnable() {
            @Override public void run() {
                runExport(exportDir, progressDialog, bar, label);
            }
        }, "project-export").start();
    }

    /**
     * Export ka flow - sab kuch tumhare apne creators se banta hai:
     *
     *   ProjectBuilder.buildProject()
     *        -> AndroidManifestGenerator     (AndroidManifest.xml)
     *        -> SourceCodeGenerator          (java files + layout xml)
     *        -> ResourceManager              (values: colors/styles/strings/dimens)
     *        -> GradleConfigManager          (build.gradle, settings.gradle, gradle.properties)
     *        -> Complex.extractProGuardRules (proguard-rules.pro)
     *
     * Uske baad wahi generated tree (jo pehle se Android Studio structure hai)
     * export folder me copy hota hai aur zip ban jaata hai. Koi hardcoded
     * gradle string nahi likhi jaati.
     */
    private void runExport(File exportDir, final androidx.appcompat.app.AlertDialog dialog,
                           final ProgressBar bar, final TextView label) {
        try {
            complex.setC(this);
            complex.setId(scId);

            String basePath = FileUtil.getExternalStorageDir();
            File projectRoot = new File(basePath + ".blacklogics/mysc/" + scId + "/");
            File mainDir = new File(projectRoot, "app/src/main");

            boolean needGenerate = generateProjectFirst || !mainDir.isDirectory();

            // Libraries build.gradle me implementation ke roop me jaati hain
            // (libs folder copy nahi hota).
            updateUi(dialog, bar, label, 2, "Libraries resolve kar rahe hain (gradle dependencies)");
            java.util.List<String> libraryDeps = collectLibraryDependencies(projectRoot);
            android.util.Log.d("ExportProject", "library dependencies: " + libraryDeps.size());

            File gradleData = gradleDataFile();
            byte[] gradleBackup = readBytes(gradleData);
            try {
                int added = applyGradleDependencies(libraryDeps);
                android.util.Log.d("ExportProject", "gradle deps added: " + added);

                if (needGenerate) {
                    updateUi(dialog, bar, label, 3, "Project files generate kar rahe hain (ProjectBuilder)");
                    ProjectBuilder builder = new ProjectBuilder(this, complex, basePath, scId);
                    builder.setContext(this);
                    boolean ok = builder.buildProject();
                    if (!ok) {
                        throw new IllegalStateException(
                                "Project files generate nahi hue (ProjectBuilder fail). "
                                        + "Pehle ek normal build chala ke dekho.");
                    }
                } else {
                    updateUi(dialog, bar, label, 3, "Pehle se bane files + nayi gradle dependencies");
                    // Tree pehle se hai, par build.gradle me nayi deps chahiye.
                    refreshGradleFiles(projectRoot);
                }
            } finally {
                restoreBytes(gradleData, gradleBackup);
            }

            if (includeAssets) {
                updateUi(dialog, bar, label, 10, "Images / sounds / fonts copy kar rahe hain");
                copyProjectAssets(projectRoot);
            }

            String name = sanitize(safeProjectName());
            File outRoot = new File(exportDir, name);

            updateUi(dialog, bar, label, 20, "Android Studio structure copy kar rahe hain");
            deleteRecursive(outRoot);
            if (!outRoot.mkdirs() && !outRoot.isDirectory()) {
                throw new IllegalStateException("Export folder nahi ban paya: " + outRoot.getAbsolutePath());
            }

            copyTree(projectRoot, outRoot);

            updateUi(dialog, bar, label, 85, "ZIP bana rahe hain");
            File zip = new File(exportDir, name + ".zip");
            if (zip.exists() && !zip.delete()) {
                throw new IllegalStateException("Purani zip delete nahi hui: " + zip.getAbsolutePath());
            }
            zipTree(outRoot, zip, name);

            updateUi(dialog, bar, label, 100, "Ho gaya");
            onExportDone(dialog, zip.getAbsolutePath());
        } catch (final Throwable t) {
            onExportFailed(dialog, t.getMessage() != null ? t.getMessage() : t.toString());
        }
    }

    /**
     * Build ke waqt CompilerAsyncTask yahi karta hai: project ke images, sounds
     * aur fonts res/drawable-xhdpi, res/raw aur assets/fonts me daalta hai.
     * Export me bhi wahi, taaki project Android Studio me poora khule.
     */
    private void copyProjectAssets(File projectRoot) {
        try {
            com.nexusteam.internal.mb mbObj = com.nexusteam.internal.ma.c(scId);
            if (mbObj == null) {
                mbObj = new com.nexusteam.internal.mb(scId);
                if (mbObj.k()) {
                    mbObj.l();
                }
            }
            mbObj.e(new File(projectRoot, "app/src/main/res/drawable-xhdpi").getAbsolutePath());
            mbObj.f(new File(projectRoot, "app/src/main/res/raw").getAbsolutePath());
            mbObj.g(new File(projectRoot, "app/src/main/assets/fonts").getAbsolutePath());
        } catch (Throwable t) {
            // Assets optional hain - inke bina bhi project khulta hai.
            android.util.Log.w("ExportProject", "assets copy fail: " + t.getMessage());
        }
    }

    /** Project ka generated tree export folder me copy karta hai (build ke bekaar folders chhod ke). */
    private void copyTree(File source, File dest) throws java.io.IOException {
        // "libs" bhi skip: libraries ab build.gradle me implementation ke roop me jaati hain.
        String[] skip = {"bin", "gen", "build_temp", "build_cache", ".gradle", "build", "libs"};
        copyTreeInner(source, dest, skip);
    }

    private void copyTreeInner(File source, File dest, String[] skip) throws java.io.IOException {
        File[] children = source.listFiles();
        if (children == null) {
            return;
        }
        for (File child : children) {
            if (child.isDirectory()) {
                if (isSkipped(child.getName(), skip)) {
                    continue;
                }
                File sub = new File(dest, child.getName());
                if (!sub.exists() && !sub.mkdirs() && !sub.isDirectory()) {
                    throw new java.io.IOException("Folder nahi bana: " + sub.getAbsolutePath());
                }
                copyTreeInner(child, sub, skip);
            } else if (child.isFile()) {
                copyFile(child, new File(dest, child.getName()));
            }
        }
    }

    // ------------------------------------------------------------------
    //  Libraries -> gradle dependencies
    // ------------------------------------------------------------------

    /** Project ke dono libs folders se `implementation 'g:a:v'` lines. */
    private java.util.List<String> collectLibraryDependencies(File projectRoot) {
        try {
            return com.nexusteam.blacklogics.manager.LibraryDependencyResolver.resolve(
                    new File(projectRoot, "app/libs"),
                    new File(FileUtil.getExternalStorageDir() + ".blacklogics/libs/local_libs"));
        } catch (Throwable t) {
            android.util.Log.w("ExportProject", "library resolve fail: " + t.getMessage());
            return new java.util.ArrayList<String>();
        }
    }

    /**
     * Dependencies ko GradleConfigManager me daal ke save karta hai, taaki
     * ProjectBuilder ka build.gradle unhe include kare. Save sirf export ke liye
     * hai - caller iske baad project_data ko wapas restore kar deta hai.
     */
    private int applyGradleDependencies(java.util.List<String> dependencies) {
        if (dependencies == null || dependencies.isEmpty()) {
            return 0;
        }
        try {
            com.nexusteam.blacklogics.manager.GradleConfigManager gradle =
                    new com.nexusteam.blacklogics.manager.GradleConfigManager();
            gradle.load(this, scId);
            for (String dependency : dependencies) {
                gradle.addDependency(dependency);
            }
            gradle.save(this, scId);
            return dependencies.size();
        } catch (Throwable t) {
            android.util.Log.w("ExportProject", "gradle deps save fail: " + t.getMessage());
            return 0;
        }
    }

    /** Tree pehle se bana ho to sirf gradle files dobara likho. */
    private void refreshGradleFiles(File projectRoot) {
        try {
            com.nexusteam.blacklogics.manager.GradleConfigManager gradle =
                    new com.nexusteam.blacklogics.manager.GradleConfigManager();
            String root = projectRoot.getAbsolutePath();
            gradle.extractGradleFiles(scId, root);
            gradle.extractGradleProperties(scId, root);
        } catch (Throwable t) {
            android.util.Log.w("ExportProject", "gradle refresh fail: " + t.getMessage());
        }
    }

    private File gradleDataFile() {
        return new File(FileUtil.getExternalStorageDir()
                + ".blacklogics/data/" + scId + "/project_data");
    }

    private byte[] readBytes(File file) {
        if (file == null || !file.isFile()) {
            return null;
        }
        java.io.FileInputStream in = null;
        try {
            in = new java.io.FileInputStream(file);
            byte[] data = new byte[(int) file.length()];
            int offset = 0;
            while (offset < data.length) {
                int read = in.read(data, offset, data.length - offset);
                if (read <= 0) break;
                offset += read;
            }
            return data;
        } catch (Throwable ignored) {
            return null;
        } finally {
            if (in != null) try { in.close(); } catch (Throwable ignored) { }
        }
    }

    private void restoreBytes(File file, byte[] data) {
        if (data == null || file == null) {
            return;
        }
        java.io.FileOutputStream out = null;
        try {
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();
            out = new java.io.FileOutputStream(file);
            out.write(data);
            out.flush();
        } catch (Throwable t) {
            android.util.Log.w("ExportProject", "gradle config restore fail: " + t.getMessage());
        } finally {
            if (out != null) try { out.close(); } catch (Throwable ignored) { }
        }
    }

    private boolean isSkipped(String name, String[] skip) {
        for (String value : skip) {
            if (value.equals(name)) return true;
        }
        return false;
    }

    private void copyFile(File source, File dest) throws java.io.IOException {
        File parent = dest.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs() && !parent.isDirectory()) {
            throw new java.io.IOException("Folder nahi bana: " + parent.getAbsolutePath());
        }
        java.io.FileInputStream in = null;
        java.io.FileOutputStream out = null;
        try {
            in = new java.io.FileInputStream(source);
            out = new java.io.FileOutputStream(dest);
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) > 0) {
                out.write(buffer, 0, read);
            }
            out.flush();
        } finally {
            if (in != null) try { in.close(); } catch (Throwable ignored) { }
            if (out != null) try { out.close(); } catch (Throwable ignored) { }
        }
    }

    /** Folder ko zip karta hai; entries <name>/... ke andar hoti hain. */
    private void zipTree(File root, File zipFile, String entryRoot) throws java.io.IOException {
        java.util.zip.ZipOutputStream zos = new java.util.zip.ZipOutputStream(
                new java.io.BufferedOutputStream(new java.io.FileOutputStream(zipFile, false)));
        try {
            zipInner(root, entryRoot, zos);
        } finally {
            zos.close();
        }
    }

    private void zipInner(File dir, String entryPath, java.util.zip.ZipOutputStream zos)
            throws java.io.IOException {
        File[] children = dir.listFiles();
        if (children == null) {
            return;
        }
        byte[] buffer = new byte[8192];
        for (File child : children) {
            if (child.isDirectory()) {
                zipInner(child, entryPath + "/" + child.getName(), zos);
                continue;
            }
            if (!child.isFile()) {
                continue;
            }
            zos.putNextEntry(new java.util.zip.ZipEntry(entryPath + "/" + child.getName()));
            java.io.FileInputStream in = new java.io.FileInputStream(child);
            try {
                int read;
                while ((read = in.read(buffer)) > 0) {
                    zos.write(buffer, 0, read);
                }
            } finally {
                in.close();
            }
            zos.closeEntry();
        }
    }

    private String sanitize(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "project";
        }
        String cleaned = name.trim().replaceAll("[^a-zA-Z0-9._-]", "_");
        return cleaned.isEmpty() ? "project" : cleaned;
    }

    private void deleteRecursive(File file) {
        if (file == null || !file.exists()) {
            return;
        }
        File[] children = file.listFiles();
        if (children != null) {
            for (File child : children) {
                deleteRecursive(child);
            }
        }
        file.delete();
    }

    private void updateUi(final androidx.appcompat.app.AlertDialog dialog, final ProgressBar bar,
                          final TextView label, final int progress, final String message) {
        runOnUiThread(new Runnable() {
            @Override public void run() {
                if (bar != null) bar.setProgress(Math.max(0, Math.min(100, progress)));
                if (label != null) {
                    label.setText(message != null && !message.isEmpty()
                            ? message + " (" + progress + "%)"
                            : "Working... (" + progress + "%)");
                }
            }
        });
    }

    private void onExportDone(final androidx.appcompat.app.AlertDialog dialog, final String zipPath) {
        runOnUiThread(new Runnable() {
            @Override public void run() {
                exporting = false;
                if (fab != null) fab.setEnabled(true);
                if (dialog != null && dialog.isShowing()) dialog.dismiss();

                new MaterialAlertDialogBuilder(ExportProjectActivity.this)
                        .setTitle("Export ho gaya")
                        .setMessage(zipPath + "\n\nAndroid Studio me File > Open se is zip ko "
                                + "unzip karke kholein.")
                        .setPositiveButton("OK", null)
                        .show();
            }
        });
    }

    private void onExportFailed(final androidx.appcompat.app.AlertDialog dialog, final String message) {
        runOnUiThread(new Runnable() {
            @Override public void run() {
                exporting = false;
                if (fab != null) fab.setEnabled(true);
                if (dialog != null && dialog.isShowing()) dialog.dismiss();
                snack("Export fail: " + message);
            }
        });
    }

    // ------------------------------------------------------------------ adapter

    static class Row {
        enum Kind { HEADER, TOGGLE, ACTION, INFO }

        final Kind kind;
        final String title;
        final String subtitle;
        final boolean checked;
        final ToggleListener toggleListener;
        final Runnable action;

        private Row(Kind kind, String title, String subtitle, boolean checked,
                    ToggleListener toggleListener, Runnable action) {
            this.kind = kind;
            this.title = title;
            this.subtitle = subtitle;
            this.checked = checked;
            this.toggleListener = toggleListener;
            this.action = action;
        }

        static Row header(String title) {
            return new Row(Kind.HEADER, title, null, false, null, null);
        }

        static Row info(String title, String subtitle) {
            return new Row(Kind.INFO, title, subtitle, false, null, null);
        }

        static Row toggle(String title, String subtitle, boolean on, ToggleListener l) {
            return new Row(Kind.TOGGLE, title, subtitle, on, l, null);
        }

        static Row action(String title, String subtitle, Runnable r) {
            return new Row(Kind.ACTION, title, subtitle, false, null, r);
        }

        interface ToggleListener { void onChanged(boolean on); }
    }

    class RowAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
        private List<Row> rows = new ArrayList<Row>();

        void setRows(List<Row> list) {
            rows = list != null ? list : new ArrayList<Row>();
            notifyDataSetChanged();
        }

        @Override public int getItemViewType(int position) {
            return rows.get(position).kind.ordinal();
        }

        @NonNull
        @Override public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            if (viewType == Row.Kind.TOGGLE.ordinal()) {
                return createToggleHolder(parent);
            }
            if (viewType == Row.Kind.ACTION.ordinal()) {
                return createActionHolder(parent);
            }
            return createTextHolder(parent, viewType == Row.Kind.HEADER.ordinal());
        }

        @Override public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            Row row = rows.get(position);

            if (holder instanceof ToggleHolder) {
                final ToggleHolder h = (ToggleHolder) holder;
                h.title.setText(row.title);
                h.subtitle.setText(row.subtitle != null ? row.subtitle : "");
                h.toggle.setOnCheckedChangeListener(null);
                h.toggle.setChecked(row.checked);
                final Row.ToggleListener listener = row.toggleListener;
                h.toggle.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
                    @Override public void onCheckedChanged(android.widget.CompoundButton button, boolean checked) {
                        if (listener != null) listener.onChanged(checked);
                    }
                });
                return;
            }

            if (holder instanceof ActionHolder) {
                final ActionHolder h = (ActionHolder) holder;
                h.title.setText(row.title);
                h.subtitle.setText(row.subtitle != null ? row.subtitle : "");
                final Runnable action = row.action;
                h.itemView.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        if (action != null) action.run();
                    }
                });
                return;
            }

            TextHolder h = (TextHolder) holder;
            h.title.setText(row.title);
            h.subtitle.setText(row.subtitle != null ? row.subtitle : "");
            h.subtitle.setVisibility(row.kind == Row.Kind.HEADER ? View.GONE : View.VISIBLE);
        }

        @Override public int getItemCount() {
            return rows.size();
        }

        /**
         * Header / info row. Layout file ki zaroorat nahi - view yahin banti hai,
         * isliye item layouts ki koi dependency nahi rehti.
         */
        private TextHolder createTextHolder(ViewGroup parent, boolean header) {
            LinearLayout box = new LinearLayout(parent.getContext());
            box.setOrientation(LinearLayout.VERTICAL);
            box.setLayoutParams(new RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            box.setPadding(dp(4), dp(header ? 16 : 4), dp(4), dp(header ? 4 : 8));

            TextView title = new TextView(parent.getContext());
            title.setTextAppearance(header
                    ? com.google.android.material.R.style.TextAppearance_Material3_LabelLarge
                    : com.google.android.material.R.style.TextAppearance_Material3_BodyMedium);
            box.addView(title, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            TextView subtitle = new TextView(parent.getContext());
            subtitle.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_BodySmall);
            subtitle.setVisibility(header ? View.GONE : View.VISIBLE);
            box.addView(subtitle, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            return new TextHolder(box, title, subtitle);
        }

        private ToggleHolder createToggleHolder(ViewGroup parent) {
            LinearLayout row = new LinearLayout(parent.getContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(android.view.Gravity.CENTER_VERTICAL);
            row.setLayoutParams(new RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            row.setPadding(0, dp(8), 0, dp(8));

            LinearLayout texts = new LinearLayout(parent.getContext());
            texts.setOrientation(LinearLayout.VERTICAL);
            row.addView(texts, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView title = new TextView(parent.getContext());
            title.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_BodyLarge);
            texts.addView(title, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            TextView subtitle = new TextView(parent.getContext());
            subtitle.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_BodySmall);
            texts.addView(subtitle, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            MaterialSwitch toggle = new MaterialSwitch(parent.getContext());
            LinearLayout.LayoutParams toggleParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            toggleParams.setMarginStart(dp(12));
            row.addView(toggle, toggleParams);

            return new ToggleHolder(row, title, subtitle, toggle);
        }

        private ActionHolder createActionHolder(ViewGroup parent) {
            com.google.android.material.card.MaterialCardView card =
                    new com.google.android.material.card.MaterialCardView(parent.getContext());
            RecyclerView.LayoutParams cardParams = new RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cardParams.bottomMargin = dp(8);
            card.setLayoutParams(cardParams);
            card.setRadius(dp(16));
            card.setCardElevation(0f);
            card.setClickable(true);
            card.setFocusable(true);

            LinearLayout box = new LinearLayout(parent.getContext());
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(dp(16), dp(12), dp(16), dp(12));
            card.addView(box, new android.widget.FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            TextView title = new TextView(parent.getContext());
            title.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_TitleSmall);
            box.addView(title, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            TextView subtitle = new TextView(parent.getContext());
            subtitle.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_BodyMedium);
            subtitle.setSingleLine(true);
            subtitle.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
            LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            subParams.topMargin = dp(2);
            box.addView(subtitle, subParams);

            return new ActionHolder(card, title, subtitle);
        }

        class TextHolder extends RecyclerView.ViewHolder {
            final TextView title, subtitle;

            TextHolder(View itemView, TextView title, TextView subtitle) {
                super(itemView);
                this.title = title;
                this.subtitle = subtitle;
            }
        }

        class ToggleHolder extends RecyclerView.ViewHolder {
            final TextView title, subtitle;
            final MaterialSwitch toggle;

            ToggleHolder(View itemView, TextView title, TextView subtitle, MaterialSwitch toggle) {
                super(itemView);
                this.title = title;
                this.subtitle = subtitle;
                this.toggle = toggle;
            }
        }

        class ActionHolder extends RecyclerView.ViewHolder {
            final TextView title, subtitle;

            ActionHolder(View itemView, TextView title, TextView subtitle) {
                super(itemView);
                this.title = title;
                this.subtitle = subtitle;
            }
        }
    }

    // ------------------------------------------------------------------ helpers

    private void snack(String message) {
        if (root != null) {
            Snackbar.make(root, message, Snackbar.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
