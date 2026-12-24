package com.nexusteam.sdk.project.library;

import com.nexusteam.internal.StringResourceManager;

import android.app.Activity;
import androidx.appcompat.app.AlertDialog;
import android.content.ClipboardManager;
import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ScrollView;
import android.net.Uri;
import android.os.AsyncTask;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.nexusteam.blacklogics.builder.util.Decompress;
import com.android.tools.r8.D8;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.nexusteam.blacklogics.R;
import com.nexusteam.blacklogics.utils.FileUtil;
import com.nexusteam.sdk.lib.JarCheck;
import com.nexusteam.sdk.lib.prdownloader.PRDownloader;
import com.nexusteam.sdk.lib.prdownloader.PRDownloader.OnCancelListener;
import com.nexusteam.sdk.lib.prdownloader.PRDownloader.OnDownloadListener;
import com.nexusteam.sdk.lib.prdownloader.PRDownloader.OnPauseListener;
import com.nexusteam.sdk.lib.prdownloader.PRDownloader.OnProgressListener;
import com.nexusteam.sdk.lib.prdownloader.PRDownloader.OnStartOrResumeListener;
import com.nexusteam.sdk.lib.prdownloader.PRDownloader.Progress;
import com.nexusteam.sdk.lib.prdownloader.PRDownloader.Status;
import com.nexusteam.sdk.util.Helper;

import com.nexusteam.blacklogics.utils.BlackLogicsUtil;

import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Local library downloader with AAR/JAR + Transitive (sub) dependency support.
 * Pure Java 7 compatible.
 *
 * Features:
 * - Main artifact download (AAR → JAR fallback)
 * - POM based transitive dependency resolution (depth 2)
 * - Highest version wins on conflict
 * - Skip already downloaded libraries
 * - Sequential stable download
 */
public class LibraryDownloader {

    public static final File CONFIGURED_REPOSITORIES_FILE =
            new File("/storage/emulated/0", ".blacklogics" + File.separator + "libs" + File.separator + "repositories.json");

    private static final String DEFAULT_REPOS_JSON =
            "[{\"url\":\"https://repo1.maven.org/maven2\",\"name\":\"Maven Central\"},"
                    + "{\"url\":\"https://dl.google.com/dl/android/maven2\",\"name\":\"Google Maven\"},"
                    + "{\"url\":\"https://jitpack.io\",\"name\":\"JitPack\"},"
                    + "{\"url\":\"https://repo.maven.apache.org/maven2\",\"name\":\"Apache Maven\"},"
                    + "{\"url\":\"https://oss.sonatype.org/content/repositories/releases\",\"name\":\"Sonatype\"},"
                    + "{\"url\":\"https://repo.spring.io/libs-milestone\",\"name\":\"Spring Milestone\"}]";

    // Max depth for transitive dependencies (1 = only direct, 2 = direct + one level)
    private static final int MAX_DEPENDENCY_DEPTH = 2;

    private final String downloadPath;
    private final ArrayList<String> repoUrls = new ArrayList<String>();
    private final ArrayList<String> repoNames = new ArrayList<String>();

    private Activity context;
    private boolean useD8;
    private OnCompleteListener listener;
    private AlertDialog dialog;

    private boolean artifactFound;
    private boolean artifactDownloaded;
    private int downloadId;
    private String libFolderName = "";
    private String currentRepoUrl = "";
    private int repoIndex;
    private boolean tryingJar;
    private ArrayList<HashMap<String, Object>> repoMap = new ArrayList<HashMap<String, Object>>();

    // ========== Transitive dependency support ==========
    private final LinkedHashMap<String, MavenCoord> resolvedCoords = new LinkedHashMap<String, MavenCoord>();
    private final List<MavenCoord> downloadQueue = new ArrayList<MavenCoord>();
    private int currentQueueIndex = 0;
    private String rootDependency = "";
    private TextView statusMessageRef;
    private ProgressBar progressBarRef;
    private EditText dependencyInputRef;
    private LinearLayout progressContainerRef;
    private LinearLayout libraryContainerRef;
    private MaterialButton btnStartRef, btnPauseRef, btnResumeRef, btnCancelRef;

    public LibraryDownloader(Activity context, boolean useD8) {
        this.context = context;
        this.useD8 = useD8;
        this.downloadPath = FileUtil.getExternalStorageDir() + "/.blacklogics/libs/local_libs/";
    }

    public interface OnCompleteListener {
        void onComplete();
    }

    // ==================== Maven Coordinate ====================
    private static class MavenCoord {
        String groupId;
        String artifactId;
        String version;
        String type; // "aar" or "jar"
        int depth;

        MavenCoord(String groupId, String artifactId, String version, String type, int depth) {
            this.groupId = groupId;
            this.artifactId = artifactId;
            this.version = version;
            this.type = type;
            this.depth = depth;
        }

        String getKey() {
            return groupId + ":" + artifactId;
        }

        String getFull() {
            return groupId + ":" + artifactId + ":" + version;
        }

        String getFolderName() {
            return artifactId + "_V_" + version;
        }

        String getArtifactPath(boolean wantAar) {
            StringBuilder sb = new StringBuilder("/");
            String[] parts = groupId.split("\\.");
            for (int i = 0; i < parts.length; i++) {
                sb.append(parts[i]);
                sb.append('/');
            }
            sb.append(artifactId);
            sb.append('/');
            sb.append(version);
            sb.append('/');
            sb.append(artifactId);
            sb.append('-');
            sb.append(version);
            sb.append(wantAar ? ".aar" : ".jar");
            return sb.toString();
        }

        String getPomPath() {
            StringBuilder sb = new StringBuilder("/");
            String[] parts = groupId.split("\\.");
            for (int i = 0; i < parts.length; i++) {
                sb.append(parts[i]);
                sb.append('/');
            }
            sb.append(artifactId);
            sb.append('/');
            sb.append(version);
            sb.append('/');
            sb.append(artifactId);
            sb.append('-');
            sb.append(version);
            sb.append(".pom");
            return sb.toString();
        }
    }

    // ==================== UI ====================

    /** Quick fill chips (label, coordinate). */
    private static final String[][] SUGGESTIONS = {
            {"OkHttp", "com.squareup.okhttp3:okhttp:4.12.0"},
            {"Gson", "com.google.code.gson:gson:2.10.1"},
            {"Glide", "com.github.bumptech.glide:glide:4.16.0"},
            {"Retrofit", "com.squareup.retrofit2:retrofit:2.9.0"},
            {"Picasso", "com.squareup.picasso:picasso:2.71828"},
            {"Lottie", "com.airbnb.android:lottie:6.4.0"}
    };

    private static final Pattern DEPENDENCY_PATTERN =
            Pattern.compile("^[A-Za-z0-9_.\\-]+:[A-Za-z0-9_.\\-]+:[A-Za-z0-9_.+\\-]+$");
    private static final Pattern DEPENDENCY_EXTRACT =
            Pattern.compile("([A-Za-z0-9_.\\-]+:[A-Za-z0-9_.\\-]+:[A-Za-z0-9_.+\\-]+)");

    private boolean cancelled;
    private boolean busy;
    private TextInputLayout dependencyLayoutRef;
    private TextView infoRef;
    private View suggestionsRef;
    private ScrollView logScrollRef;
    private TextView logRef;

    private static boolean isValidDependency(String text) {
        return text != null && DEPENDENCY_PATTERN.matcher(text.trim()).matches();
    }

    /** Pulls "group:artifact:version" out of text like implementation 'g:a:v'. */
    private static String normalizeDependency(String text) {
        Matcher m = DEPENDENCY_EXTRACT.matcher(text);
        return m.find() ? m.group(1) : text.trim();
    }

    public void showDialog(OnCompleteListener completeListener) {
        this.listener = completeListener;
        this.cancelled = false;
        this.busy = false;

        View root = context.getLayoutInflater().inflate(R.layout.library_downloader_dialog, null);

        final LinearLayout progressContainer = (LinearLayout) root.findViewById(R.id.linear3);
        final ProgressBar progressBar = (ProgressBar) root.findViewById(R.id.progressbar1);
        final LinearLayout libraryContainer = (LinearLayout) root.findViewById(R.id.linear4);
        final TextView statusMessage = (TextView) root.findViewById(R.id.text_status);
        final TextView info = (TextView) root.findViewById(R.id.textview3);
        final MaterialButton btnStart = (MaterialButton) root.findViewById(R.id.linear9);
        final MaterialButton btnPause = (MaterialButton) root.findViewById(R.id.linear10);
        final MaterialButton btnResume = (MaterialButton) root.findViewById(R.id.linear11);
        final MaterialButton btnCancel = (MaterialButton) root.findViewById(R.id.linear12);
        final TextInputLayout dependencyLayout = (TextInputLayout) root.findViewById(R.id.til_dependency);
        final EditText dependencyInput = (EditText) root.findViewById(R.id.edittext1);
        ChipGroup suggestions = (ChipGroup) root.findViewById(R.id.chip_suggestions);

        // Keep references for later use in queue processing
        statusMessageRef = statusMessage;
        progressBarRef = progressBar;
        dependencyInputRef = dependencyInput;
        progressContainerRef = progressContainer;
        libraryContainerRef = libraryContainer;
        btnStartRef = btnStart;
        btnPauseRef = btnPause;
        btnResumeRef = btnResume;
        btnCancelRef = btnCancel;
        dependencyLayoutRef = dependencyLayout;
        infoRef = info;
        suggestionsRef = root.findViewById(R.id.scroll_suggestions);
        logScrollRef = (ScrollView) root.findViewById(R.id.scroll_log);
        logRef = (TextView) root.findViewById(R.id.text_log);

        useD8 = true;

        dialog = new MaterialAlertDialogBuilder(context)
                .setView(root)
                .setCancelable(false)
                .show();

        setButtonsInitial(btnStart, btnPause, btnResume, btnCancel);

        // quick-fill chips
        for (int i = 0; i < SUGGESTIONS.length; i++) {
            final String[] s = SUGGESTIONS[i];
            Chip chip = new Chip(context);
            chip.setText(s[0]);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dependencyInput.setText(s[1]);
                    dependencyInput.setSelection(dependencyInput.length());
                }
            });
            suggestions.addView(chip);
        }

        // paste (also understands implementation 'group:artifact:version')
        dependencyLayout.setEndIconOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip().getItemCount() > 0) {
                    CharSequence text = cm.getPrimaryClip().getItemAt(0).coerceToText(context);
                    if (text != null) {
                        dependencyInput.setText(normalizeDependency(text.toString()));
                        dependencyInput.setSelection(dependencyInput.length());
                    }
                }
            }
        });

        // live validation
        dependencyInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                String text = s.toString().trim();
                boolean valid = isValidDependency(text);
                if (text.length() == 0 || valid) {
                    dependencyLayout.setError(null);
                } else {
                    dependencyLayout.setError(context.getString(R.string.ld_error_format));
                }
                if (!busy) btnStart.setEnabled(valid);
            }
        });

        btnStart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String dependency = dependencyInput.getText().toString().trim();
                if (!isValidDependency(dependency)) {
                    dependencyLayout.setError(context.getString(R.string.ld_error_format));
                    return;
                }

                // Reset state
                resolvedCoords.clear();
                downloadQueue.clear();
                currentQueueIndex = 0;
                rootDependency = dependency;
                artifactFound = false;
                artifactDownloaded = false;
                tryingJar = false;
                repoIndex = 0;
                cancelled = false;
                busy = true;
                logRef.setText("");
                logScrollRef.setVisibility(View.GONE);

                libFolderName = downloadPath + buildLibFolderName(dependency);
                if (!FileUtil.isExistFile(libFolderName)) {
                    FileUtil.makeDir(libFolderName);
                }

                dependencyInput.setEnabled(false);
                setButtonsDownloading(btnStart, btnPause, btnResume, btnCancel);
                showProgressSection();

                loadRepositories();
                if (repoUrls.size() == 0) {
                    statusMessage.setText(StringResourceManager.a().a(v.getContext(), R.string.ui_no_repositories_configured));
                    resetUi(dependencyInput, btnStart, btnPause, btnResume, btnCancel);
                    return;
                }

                // Start with main dependency resolution + download
                statusMessage.setText("Resolving dependencies...");
                new ResolveAndDownloadTask().execute(dependency);
            }
        });

        btnPause.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (PRDownloader.getStatus(downloadId) == Status.RUNNING) {
                    PRDownloader.pause(downloadId);
                }
            }
        });

        btnResume.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (PRDownloader.getStatus(downloadId) == Status.PAUSED) {
                    PRDownloader.resume(downloadId);
                }
            }
        });

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cancelled = true;
                if (busy) {
                    PRDownloader.cancel(downloadId);
                }
                busy = false;
                dependencyInput.setEnabled(true);
                if (dialog != null && dialog.isShowing()) {
                    dialog.dismiss();
                }
            }
        });
    }

    /** Shows status + progress (first call only touches the bar once, so it doesn't flicker). */
    private void showProgressSection() {
        progressContainerRef.setVisibility(View.VISIBLE);
        if (progressBarRef.getVisibility() != View.VISIBLE) {
            progressBarRef.setVisibility(View.VISIBLE);
            progressBarRef.setIndeterminate(true);
        }
        infoRef.setVisibility(View.GONE);
        suggestionsRef.setVisibility(View.GONE);
    }

    /** Overall progress: finished libraries + the share of the current file. */
    private void updateOverallProgress(Progress progress) {
        if (progress.totalBytes > 0) {
            int percent = (int) (progress.currentBytes * 100L / progress.totalBytes);
            if (percent > 100) percent = 100;
            int total = Math.max(1, downloadQueue.size());
            int overall = (int) (((long) currentQueueIndex * 100 + percent) / total);
            if (progressBarRef.isIndeterminate()) progressBarRef.setIndeterminate(false);
            progressBarRef.setProgress(overall);
        } else if (!progressBarRef.isIndeterminate()) {
            progressBarRef.setIndeterminate(true);
        }
    }

    private void appendLog(String line) {
        if (logRef == null || logScrollRef == null) return;
        logScrollRef.setVisibility(View.VISIBLE);
        if (logRef.length() > 0) logRef.append("\n");
        logRef.append(line);
        logScrollRef.post(new Runnable() {
            @Override
            public void run() {
                logScrollRef.fullScroll(View.FOCUS_DOWN);
            }
        });
    }

    private void setButtonsInitial(MaterialButton start, MaterialButton pause,
                                   MaterialButton resume, MaterialButton cancel) {
        start.setVisibility(View.VISIBLE);
        start.setEnabled(dependencyInputRef != null
                && isValidDependency(dependencyInputRef.getText().toString()));
        pause.setVisibility(View.GONE);
        resume.setVisibility(View.GONE);
        cancel.setVisibility(View.VISIBLE);
        cancel.setEnabled(true);
    }

    private void setButtonsDownloading(MaterialButton start, MaterialButton pause,
                                       MaterialButton resume, MaterialButton cancel) {
        start.setVisibility(View.GONE);
        pause.setVisibility(View.VISIBLE);
        pause.setEnabled(true);
        resume.setVisibility(View.GONE);
        cancel.setVisibility(View.VISIBLE);
        cancel.setEnabled(true);
    }

    private void setButtonsPaused(MaterialButton start, MaterialButton pause,
                                  MaterialButton resume, MaterialButton cancel) {
        start.setVisibility(View.GONE);
        pause.setVisibility(View.GONE);
        resume.setVisibility(View.VISIBLE);
        resume.setEnabled(true);
        cancel.setVisibility(View.VISIBLE);
        cancel.setEnabled(true);
    }

    private void setButtonsBusy(MaterialButton start, MaterialButton pause,
                                MaterialButton resume, MaterialButton cancel) {
        start.setVisibility(View.GONE);
        pause.setVisibility(View.GONE);
        resume.setVisibility(View.GONE);
        cancel.setVisibility(View.GONE);
    }

    private void resetUi(EditText input, MaterialButton start, MaterialButton pause,
                         MaterialButton resume, MaterialButton cancel) {
        busy = false;
        input.setEnabled(true);
        progressBarRef.setVisibility(View.GONE);
        suggestionsRef.setVisibility(View.VISIBLE);
        setButtonsInitial(start, pause, resume, cancel);
    }

    // ==================== Helpers ====================

    private String buildArtifactPath(String dependency, boolean wantAar) {
        String[] parts = dependency.split(":");
        StringBuilder sb = new StringBuilder("/");
        for (int i = 0; i < parts.length - 1; i++) {
            sb.append(parts[i].replace('.', '/'));
            sb.append('/');
        }
        String artifact = parts[parts.length - 2];
        String version = parts[parts.length - 1];
        sb.append(version);
        sb.append('/');
        sb.append(artifact);
        sb.append('-');
        sb.append(version);
        sb.append(wantAar ? ".aar" : ".jar");
        return sb.toString();
    }

    private String buildLibFolderName(String dependency) {
        String[] parts = dependency.split(":");
        return parts[parts.length - 2] + "_V_" + parts[parts.length - 1];
    }

    private void loadRepositories() {
        repoUrls.clear();
        repoNames.clear();
        repoMap.clear();
        repoIndex = 0;

        String content = null;
        if (CONFIGURED_REPOSITORIES_FILE.exists()) {
            content = FileUtil.readFile(CONFIGURED_REPOSITORIES_FILE.getAbsolutePath());
        }

        if (content == null || content.trim().length() == 0) {
            FileUtil.writeFile(CONFIGURED_REPOSITORIES_FILE.getAbsolutePath(), DEFAULT_REPOS_JSON);
            content = DEFAULT_REPOS_JSON;
        }

        try {
            repoMap = new Gson().fromJson(content, Helper.TYPE_MAP_LIST);
        } catch (JsonParseException e) {
            BlackLogicsUtil.toastError("Repositories file invalid, using defaults", Toast.LENGTH_LONG);
            repoMap = new Gson().fromJson(DEFAULT_REPOS_JSON, Helper.TYPE_MAP_LIST);
        }

        if (repoMap == null) {
            repoMap = new ArrayList<HashMap<String, Object>>();
        }

        for (int i = 0; i < repoMap.size(); i++) {
            HashMap<String, Object> entry = repoMap.get(i);
            Object urlObj = entry.get("url");
            Object nameObj = entry.get("name");
            if (urlObj instanceof String && nameObj instanceof String) {
                repoUrls.add((String) urlObj);
                repoNames.add((String) nameObj);
            }
        }
    }

    // ==================== Core: Resolve + Download ====================

    private class ResolveAndDownloadTask extends AsyncTask<String, String, String> {

        @Override
        protected void onPreExecute() {
            // already handled in UI
        }

        @Override
        protected String doInBackground(String... params) {
            String dependency = params[0];
            try {
                // 1. Parse root
                String[] parts = dependency.split(":");
                if (parts.length < 3) {
                    return "Invalid dependency format";
                }
                String group = parts[0];
                String artifact = parts[1];
                String version = parts[2];

                MavenCoord root = new MavenCoord(group, artifact, version, "aar", 0);
                addOrUpdateCoord(root);

                // 2. Resolve transitive (depth limited)
                resolveTransitive(root, 0);

                // 3. Build download queue (skip already existing)
                downloadQueue.clear();
                for (MavenCoord coord : resolvedCoords.values()) {
                    String folder = downloadPath + coord.getFolderName();
                    if (!FileUtil.isExistFile(folder) || !FileUtil.isExistFile(folder + "/classes.jar")) {
                        downloadQueue.add(coord);
                    }
                }

                if (downloadQueue.isEmpty()) {
                    return "ALL_ALREADY_PRESENT";
                }

                return "OK:" + downloadQueue.size();
            } catch (Exception e) {
                return "ERROR:" + e.getMessage();
            }
        }

        @Override
        protected void onPostExecute(String result) {
            if (cancelled) {
                return;
            }
            if (result.startsWith("ERROR:")) {
                statusMessageRef.setText("Resolve failed: " + result.substring(6));
                resetUi(dependencyInputRef, btnStartRef, btnPauseRef, btnResumeRef, btnCancelRef);
                return;
            }

            if ("ALL_ALREADY_PRESENT".equals(result)) {
                statusMessageRef.setText("All libraries already present");
                BlackLogicsUtil.toast("All dependencies already downloaded");
                if (listener != null) {
                    listener.onComplete();
                }
                if (dialog != null && dialog.isShowing()) {
                    dialog.dismiss();
                }
                return;
            }

            // Start downloading the queue
            currentQueueIndex = 0;
            statusMessageRef.setText("Found " + downloadQueue.size() + " libraries to download");
            startNextInQueue();
        }
    }

    private void addOrUpdateCoord(MavenCoord newCoord) {
        String key = newCoord.getKey();
        if (resolvedCoords.containsKey(key)) {
            MavenCoord existing = resolvedCoords.get(key);
            // Highest version wins
            if (compareVersions(newCoord.version, existing.version) > 0) {
                resolvedCoords.put(key, newCoord);
            }
        } else {
            resolvedCoords.put(key, newCoord);
        }
    }

    private void resolveTransitive(MavenCoord parent, int currentDepth) {
        if (currentDepth >= MAX_DEPENDENCY_DEPTH) {
            return;
        }

        String pomContent = fetchPomContent(parent);
        if (pomContent == null || pomContent.length() == 0) {
            return;
        }

        List<MavenCoord> deps = parseDependenciesFromPom(pomContent, currentDepth + 1);
        for (int i = 0; i < deps.size(); i++) {
            MavenCoord dep = deps.get(i);
            addOrUpdateCoord(dep);
            // Recurse
            resolveTransitive(dep, currentDepth + 1);
        }
    }

    private String fetchPomContent(MavenCoord coord) {
        for (int r = 0; r < repoUrls.size(); r++) {
            String url = repoUrls.get(r) + coord.getPomPath();
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
                conn.setConnectTimeout(12000);
                conn.setReadTimeout(15000);
                conn.setRequestProperty("User-Agent", "BlackLogics-LibraryDownloader");
                conn.connect();

                int code = conn.getResponseCode();
                if (code == 200) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        sb.append(line).append('\n');
                    }
                    reader.close();
                    conn.disconnect();
                    return sb.toString();
                }
                conn.disconnect();
            } catch (Exception e) {
                // try next repo
            }
        }
        return null;
    }

    private List<MavenCoord> parseDependenciesFromPom(String pom, int depth) {
        List<MavenCoord> result = new ArrayList<MavenCoord>();

        // Very simple but effective extraction
        // We look for <dependency> ... </dependency> blocks
        Pattern depPattern = Pattern.compile(
                "<dependency>\\s*(.*?)</dependency>",
                Pattern.DOTALL | Pattern.CASE_INSENSITIVE);

        Matcher matcher = depPattern.matcher(pom);
        while (matcher.find()) {
            String block = matcher.group(1);

            String groupId = extractTag(block, "groupId");
            String artifactId = extractTag(block, "artifactId");
            String version = extractTag(block, "version");
            String scope = extractTag(block, "scope");
            String optional = extractTag(block, "optional");
            String type = extractTag(block, "type");

            if (groupId == null || artifactId == null || version == null) {
                continue;
            }

            // Skip optional
            if ("true".equalsIgnoreCase(optional)) {
                continue;
            }

            // Only compile / runtime (or no scope = compile)
            if (scope != null) {
                String s = scope.toLowerCase();
                if (!"compile".equals(s) && !"runtime".equals(s)) {
                    continue;
                }
            }

            if (type == null || type.length() == 0) {
                type = "jar";
            }

            // Skip some common test/android-only noise
            if (artifactId.contains("test") || groupId.contains("junit")) {
                continue;
            }

            result.add(new MavenCoord(groupId, artifactId, version, type, depth));
        }
        return result;
    }

    private String extractTag(String block, String tag) {
        Pattern p = Pattern.compile("<" + tag + ">\\s*([^<]+?)\\s*</" + tag + ">", Pattern.CASE_INSENSITIVE);
        Matcher m = p.matcher(block);
        if (m.find()) {
            return m.group(1).trim();
        }
        return null;
    }

    // Simple version compare (handles 1.2.3, 4.12.0, 1.0 etc.)
    private int compareVersions(String v1, String v2) {
        if (v1 == null) return -1;
        if (v2 == null) return 1;
        String[] a1 = v1.split("\\.");
        String[] a2 = v2.split("\\.");
        int len = Math.max(a1.length, a2.length);
        for (int i = 0; i < len; i++) {
            int n1 = 0;
            int n2 = 0;
            try {
                if (i < a1.length) n1 = Integer.parseInt(a1[i].replaceAll("[^0-9].*", ""));
            } catch (Exception ignored) {}
            try {
                if (i < a2.length) n2 = Integer.parseInt(a2[i].replaceAll("[^0-9].*", ""));
            } catch (Exception ignored) {}
            if (n1 != n2) {
                return n1 > n2 ? 1 : -1;
            }
        }
        return 0;
    }

    // ==================== Download Queue ====================

    private void startNextInQueue() {
        if (cancelled) {
            return;
        }
        if (currentQueueIndex >= downloadQueue.size()) {
            // All done
            statusMessageRef.setText("All downloads finished. Processing...");
            processAllDownloaded();
            return;
        }

        MavenCoord coord = downloadQueue.get(currentQueueIndex);
        libFolderName = downloadPath + coord.getFolderName();
        if (!FileUtil.isExistFile(libFolderName)) {
            FileUtil.makeDir(libFolderName);
        }

        tryingJar = false;
        repoIndex = 0;
        currentRepoUrl = repoUrls.get(0);
        artifactFound = false;
        artifactDownloaded = false;

        String fileName = coord.getFolderName() + ".zip";
        String fullUrl = currentRepoUrl + coord.getArtifactPath(true); // start with AAR

        statusMessageRef.setText("Downloading (" + (currentQueueIndex + 1) + "/" + downloadQueue.size() + "): " + coord.getFull());

        downloadId = startDownloadForCoord(coord, fullUrl, downloadPath, fileName);
    }

    private int startDownloadForCoord(final MavenCoord coord, final String url, final String path, final String name) {

        return PRDownloader.download(url, path, name)
                .build()
                .setOnStartOrResumeListener(new OnStartOrResumeListener() {
                    @Override
                    public void onStartOrResume() {
                        statusMessageRef.setText("Downloading (" + (currentQueueIndex + 1) + "/" + downloadQueue.size() + "): " + coord.getFull());
                        dependencyInputRef.setEnabled(false);
                        showProgressSection();
                        setButtonsDownloading(btnStartRef, btnPauseRef, btnResumeRef, btnCancelRef);
                    }
                })
                .setOnPauseListener(new OnPauseListener() {
                    @Override
                    public void onPause() {
                        statusMessageRef.setText(StringResourceManager.a().a(dependencyInputRef.getContext(), R.string.ui_download_paused));
                        setButtonsPaused(btnStartRef, btnPauseRef, btnResumeRef, btnCancelRef);
                    }
                })
                .setOnCancelListener(new OnCancelListener() {
                    @Override
                    public void onCancel() {
                        resetUi(dependencyInputRef, btnStartRef, btnPauseRef, btnResumeRef, btnCancelRef);
                    }
                })
                .setOnProgressListener(new OnProgressListener() {
                    @Override
                    public void onProgress(Progress progress) {
                        updateOverallProgress(progress);
                    }
                })
                .start(new OnDownloadListener() {
                    @Override
                    public void onDownloadComplete() {
                        artifactFound = true;
                        artifactDownloaded = true;

                        String zipPath = downloadPath + coord.getFolderName() + ".zip";
                        File zipFile = new File(zipPath);

                        if (!zipFile.exists()) {
                            statusMessageRef.setText("Downloaded file missing: " + coord.getFull());
                            appendLog("\u2717 File missing: " + coord.getFull());
                            // skip this one and continue
                            currentQueueIndex++;
                            startNextInQueue();
                            return;
                        }

                        // unzip
                        safeUnzip(zipPath, libFolderName);

                        String classesJarPath = libFolderName + "/classes.jar";
                        boolean hasClassesJar = FileUtil.isExistFile(classesJarPath);

                        // if pure JAR was downloaded, promote it
                        if (!hasClassesJar && tryingJar) {
                            File pureJar = new File(zipPath);
                            File target = new File(classesJarPath);
                            if (pureJar.exists()) {
                                try {
                                    copyFile(pureJar, target);
                                    hasClassesJar = true;
                                } catch (IOException e) {
                                    // ignore
                                }
                            }
                        }

                        if (hasClassesJar) {
                            boolean canProceed = true;
                            if (!useD8) {
                                canProceed = JarCheck.checkJar(classesJarPath, 45, 51);
                            }

                            if (canProceed) {
                                // Write config
                                String pkg = findPackageName(libFolderName + "/", coord.getFull());
                                FileUtil.writeFile(libFolderName + "/config", pkg);
                                appendLog("\u2713 " + coord.getFull());
                                cleanExtraFiles(libFolderName + "/");

                                // Exact Maven coordinate save karo (group:artifact:version).
                                // Isse export ke build.gradle me implementation 'g:a:v'
                                // 100% sahi banti hai - group guess nahi karna padta.
                                // cleanExtraFiles ke baad likhte hain, warna wo delete kar deta.
                                FileUtil.writeFile(libFolderName + "/maven.txt", coord.getFull());

                                // Dex later in batch
                                FileUtil.deleteFile(zipPath);

                                // Move to next
                                currentQueueIndex++;
                                startNextInQueue();
                            } else {
                                statusMessageRef.setText("Library contains Java 8+ classes: " + coord.getFull());
                                appendLog("\u2717 Java 8+ classes, skipped: " + coord.getFull());
                                FileUtil.deleteFile(zipPath);
                                FileUtil.deleteFile(libFolderName);
                                currentQueueIndex++;
                                startNextInQueue();
                            }
                        } else {
                            // No classes.jar → try next candidate (JAR or next repo)
                            boolean advanced = advanceToNextCandidateForCoord(coord);
                            if (!advanced) {
                                statusMessageRef.setText("No classes.jar found: " + coord.getFull());
                                appendLog("\u2717 No classes.jar: " + coord.getFull());
                                FileUtil.deleteFile(zipPath);
                                FileUtil.deleteFile(libFolderName);
                                currentQueueIndex++;
                                startNextInQueue();
                            }
                        }
                    }

                    @Override
                    public void onError(PRDownloader.Error error) {
                        if (error.isServerError()) {
                            if (!artifactDownloaded) {
                                boolean advanced = advanceToNextCandidateForCoord(coord);
                                if (!advanced) {
                                    // skip this dependency
                                    statusMessageRef.setText("Not found: " + coord.getFull() + " (skipping)");
                                    appendLog("\u2717 Not found: " + coord.getFull());
                                    FileUtil.deleteFile(libFolderName);
                                    currentQueueIndex++;
                                    startNextInQueue();
                                }
                            }
                        } else if (error.isConnectionError()) {
                            statusMessageRef.setText("Network error while downloading " + coord.getFull());
                            resetUi(dependencyInputRef, btnStartRef, btnPauseRef, btnResumeRef, btnCancelRef);
                        } else {
                            statusMessageRef.setText("Download failed: " + coord.getFull());
                            appendLog("\u2717 Failed: " + coord.getFull());
                            currentQueueIndex++;
                            startNextInQueue();
                        }
                    }
                });
    }

    private boolean advanceToNextCandidateForCoord(MavenCoord coord) {
        // First try JAR on same repo
        if (!tryingJar) {
            tryingJar = true;
            String fileName = coord.getFolderName() + ".zip";
            String fullUrl = currentRepoUrl + coord.getArtifactPath(false);
            statusMessageRef.setText("Trying JAR: " + coord.getFull());
            downloadId = startDownloadForCoord(coord, fullUrl, downloadPath, fileName);
            return true;
        }

        // Next repository, reset to AAR
        repoIndex++;
        tryingJar = false;

        if (repoIndex >= repoUrls.size()) {
            return false;
        }

        currentRepoUrl = repoUrls.get(repoIndex);
        String repoName = repoNames.get(repoIndex);
        statusMessageRef.setText("Searching in " + repoName + ": " + coord.getFull());

        String fileName = coord.getFolderName() + ".zip";
        String fullUrl = currentRepoUrl + coord.getArtifactPath(true);
        downloadId = startDownloadForCoord(coord, fullUrl, downloadPath, fileName);
        return true;
    }

    // ==================== Final Processing ====================

    private void processAllDownloaded() {
        // Now dex all newly downloaded libraries
        List<String> jarsToDex = new ArrayList<String>();

        for (MavenCoord coord : downloadQueue) {
            String folder = downloadPath + coord.getFolderName();
            String jar = folder + "/classes.jar";
            if (FileUtil.isExistFile(jar)) {
                // Pehle download hui libs me maven.txt nahi hota - yahan backfill
                // kar dete hain, taaki export me unki bhi sahi dependency bane.
                File mavenFile = new File(folder, "maven.txt");
                if (!mavenFile.exists() || mavenFile.length() == 0) {
                    FileUtil.writeFile(mavenFile.getAbsolutePath(), coord.getFull());
                }
                jarsToDex.add(jar);
            }
        }

        if (jarsToDex.isEmpty()) {
            statusMessageRef.setText("No libraries to process");
            resetUi(dependencyInputRef, btnStartRef, btnPauseRef, btnResumeRef, btnCancelRef);
            return;
        }

        // Run dex on all
        new DexAllTask().execute(jarsToDex.toArray(new String[jarsToDex.size()]));
    }

    private class DexAllTask extends AsyncTask<String, String, String> {
        private boolean success;
        private int total;
        private int current;

        @Override
        protected void onPreExecute() {
            success = true;
            busy = true;
            setButtonsBusy(btnStartRef, btnPauseRef, btnResumeRef, btnCancelRef);
            progressBarRef.setVisibility(View.VISIBLE);
            progressBarRef.setIndeterminate(true);
            statusMessageRef.setText("Dexing libraries...");
        }

        @Override
        protected String doInBackground(String... params) {
            total = params.length;
            for (int i = 0; i < params.length; i++) {
                current = i + 1;
                publishProgress("Dexing " + current + "/" + total);
                try {
                    runJarToDex(params[i]);
                } catch (Exception e) {
                    success = false;
                    return e.toString();
                }
            }
            return "ok";
        }

        @Override
        protected void onProgressUpdate(String... values) {
            statusMessageRef.setText(values[0]);
        }

        @Override
        protected void onPostExecute(String result) {
            busy = false;
            if (success) {
                BlackLogicsUtil.toast(StringResourceManager.a().a(context, R.string.ui_library_downloaded_and_imported_successfully));
                if (listener != null) {
                    listener.onComplete();
                }
            } else {
                BlackLogicsUtil.toastError("Dexing failed: " + result);
            }

            if (dialog != null && dialog.isShowing()) {
                dialog.dismiss();
            }
        }
    }

    // ==================== Existing helpers (kept) ====================

    private void safeUnzip(String zipFilePath, String destDirPath) {
        File destDir = new File(destDirPath);
        ZipInputStream zis = null;
        try {
            zis = new ZipInputStream(new FileInputStream(zipFilePath));
            ZipEntry entry;
            byte[] buffer = new byte[8192];

            while ((entry = zis.getNextEntry()) != null) {
                String entryName = entry.getName();
                if (entryName.contains("..")) {
                    zis.closeEntry();
                    continue;
                }

                File outFile = new File(destDir, entryName);
                if (entry.isDirectory()) {
                    if (!outFile.exists()) {
                        outFile.mkdirs();
                    }
                } else {
                    File parent = outFile.getParentFile();
                    if (parent != null && !parent.exists()) {
                        parent.mkdirs();
                    }
                    BufferedOutputStream bos = null;
                    try {
                        bos = new BufferedOutputStream(new FileOutputStream(outFile));
                        int count;
                        while ((count = zis.read(buffer)) != -1) {
                            bos.write(buffer, 0, count);
                        }
                        bos.flush();
                    } finally {
                        if (bos != null) {
                            try {
                                bos.close();
                            } catch (IOException ignored) {
                            }
                        }
                    }
                }
                zis.closeEntry();
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (zis != null) {
                try {
                    zis.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    private void copyFile(File src, File dst) throws IOException {
        FileInputStream in = null;
        FileOutputStream out = null;
        try {
            in = new FileInputStream(src);
            out = new FileOutputStream(dst);
            byte[] buf = new byte[8192];
            int len;
            while ((len = in.read(buf)) > 0) {
                out.write(buf, 0, len);
            }
            out.flush();
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException ignored) {
                }
            }
            if (out != null) {
                try {
                    out.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    private void runJarToDex(String jarPath) throws Exception {
        File jarFile = new File(jarPath);
        if (!jarFile.exists() || jarFile.length() == 0) {
            throw new Exception("classes.jar missing or empty: " + jarPath);
        }

        File outDir = jarFile.getParentFile();
        if (outDir == null || !outDir.exists()) {
            throw new Exception("Output directory missing for: " + jarPath);
        }

        File tempDir = new File(context.getFilesDir(), "temp");
        File libsDir = new File(context.getFilesDir(), "libs");

        File androidJar = new File(tempDir, "android.jar");

        if (!androidJar.exists() || androidJar.length() < 1024 * 1024) {
            File libsJar = new File(libsDir, "android.jar");
            if (libsJar.exists() && libsJar.length() > 1024 * 1024) {
                androidJar = libsJar;
            } else {
                if (!tempDir.exists()) {
                    tempDir.mkdirs();
                }
                com.nexusteam.blacklogics.builder.util.Decompress.unzipFromAssets(
                        context, "android.jar.zip", tempDir.getAbsolutePath());
                androidJar = new File(tempDir, "android.jar");
            }
        }

        if (!androidJar.exists() || androidJar.length() < 1024 * 1024) {
            throw new Exception("android.jar not found after extraction attempt: "
                    + androidJar.getAbsolutePath());
        }

        File lambdaStubs = new File(tempDir, "core-lambda-stubs.jar");
        if (!lambdaStubs.exists()) {
            lambdaStubs = new File(libsDir, "core-lambda-stubs.jar");
        }

        if (useD8) {
            ArrayList<String> args = new ArrayList<String>();
            args.add("--release");
            args.add("--min-api");
            args.add("14");
            args.add("--lib");
            args.add(androidJar.getAbsolutePath());
            if (lambdaStubs.exists()) {
                args.add("--classpath");
                args.add(lambdaStubs.getAbsolutePath());
            }
            args.add("--output");
            args.add(outDir.getAbsolutePath());
            args.add(jarPath);

            D8.main(args.toArray(new String[args.size()]));
        } else {
            // Dx path disabled for now (as in original)
        }
    }

    private String findPackageName(String folderPath, String fallbackDependency) {
        ArrayList<String> files = new ArrayList<String>();
        FileUtil.listDir(folderPath, files);

        for (int i = 0; i < files.size(); i++) {
            String f = files.get(i);
            if ("AndroidManifest.xml".equals(getLastSegment(f))) {
                String content = FileUtil.readFile(f);
                Pattern p = Pattern.compile("<manifest[^>]*package\\s*=\\s*\"([^\"]+)\"", Pattern.DOTALL | Pattern.CASE_INSENSITIVE);
                Matcher m = p.matcher(content);
                if (m.find()) {
                    return m.group(1);
                }
            }
        }

        if (fallbackDependency.indexOf(':') >= 0) {
            return fallbackDependency.split(":")[0];
        }
        return "";
    }

    private String getLastSegment(String path) {
        return Uri.parse(path).getLastPathSegment();
    }

    private void cleanExtraFiles(String folderPath) {
        String[] keep = {
                "res", "classes.dex", "classes.jar", "config", "maven.txt",
                "AndroidManifest.xml", "jni", "assets", "proguard.txt"
        };
        List<String> keepList = Arrays.asList(keep);

        ArrayList<String> files = new ArrayList<String>();
        FileUtil.listDir(folderPath, files);

        for (int i = 0; i < files.size(); i++) {
            String f = files.get(i);
            String name = getLastSegment(f);
            if (name == null) continue;

            if (name.startsWith("classes") && name.endsWith(".dex")) {
                continue;
            }
            if (!keepList.contains(name)) {
                FileUtil.deleteFile(f);
            }
        }
    }
}
