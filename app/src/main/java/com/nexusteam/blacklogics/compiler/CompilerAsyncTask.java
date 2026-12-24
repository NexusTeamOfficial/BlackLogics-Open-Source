package com.nexusteam.blacklogics.compiler;
import com.nexusteam.internal.StringResourceManager;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;
import android.content.res.ColorStateList;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import android.os.Environment;

import com.nexusteam.blacklogics.manager.ProjectSettingsManager;
import com.nexusteam.blacklogics.generator.source.AndroidManifestGenerator;

import com.android.sdklib.build.ApkBuilder;
import com.nexusteam.blacklogics.apksigner.ApkSigner;
import com.nexusteam.blacklogics.utils.FileUtil;
import com.nexusteam.blacklogics.builder.model.BuildSettings;
import com.nexusteam.blacklogics.builder.model.BuildSettings.DexCompilerType;
import com.nexusteam.blacklogics.builder.model.Library;
import com.nexusteam.blacklogics.builder.model.Project;
import com.nexusteam.blacklogics.DesignActivity;
import com.nexusteam.blacklogics.R;
import com.nexusteam.blacklogics.development.Complex;
import com.nexusteam.blacklogics.development.ProjectBuilder;
import com.nexusteam.blacklogics.development.Complex;
import com.nexusteam.blacklogics.file.FileCopyUtil;
import com.nexusteam.blacklogics.interfaces.CompilerLogListener;
import com.nexusteam.blacklogics.parser.JsonParser;
import com.nexusteam.blacklogics.parser.ProjectParser;
import com.nexusteam.blacklogics.project.encryption.*;
import com.nexusteam.blacklogics.project.encryption.dex.ApkProtector;
import com.nexusteam.nexatask.NexaTask;
import com.nexusteam.blacklogics.compiler.exception.CompilerException;

import org.json.JSONException;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringWriter;
import java.io.PrintWriter;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

public class CompilerAsyncTask extends NexaTask<Project, String, CompilerResult> {
	
	private final WeakReference<Context> mContext;
	private String jsonPath; 
	private String projectJsonPath;
	private String sc_id;
	private View progressPanel;
	private TextView progressText;
	private Button cancelButton;
	private Runnable preBuildAction;
	private RecyclerView a;
	private long startTime;
	private Project project;
	public Context context;
	private CompilerLogListener logListener;
	/** Build khatam hone par (success / fail / cancel) ek baar chalta hai. */
	private Runnable onFinish;
	private LinearProgressIndicator progressBar;
	
	private final Set<String> addedResourceEntries = new HashSet<String>();
	
	private ApkProtector apkProtector;
	
	private ProjectSettingsManager projectManager;
	
	private ProjectParser parser;
	private Complex complex;
	
	public CompilerAsyncTask(Context context) {
		this.context = context;
		mContext = new WeakReference<Context>(context);
		apkProtector = new ApkProtector(context);
		complex = new Complex();
		complex.setC(context);
	}
	
	public void setProject(Project project) {
		this.project = project;
	}
	
	public void setPreBuildAction(Runnable action) {
		this.preBuildAction = action;
	}
	
	public void setProgressPanel(View panel, TextView text, Button cancel) {
		this.progressPanel = panel;
		this.progressText = text;
		this.cancelButton = cancel;
		this.progressBar = null;
		if (panel != null) {
			View bar = panel.findViewById(R.id.compile_progress);
			if (bar instanceof LinearProgressIndicator) {
				this.progressBar = (LinearProgressIndicator) bar;
			}
		}
	}
	
	private void showPanel() {
		if (progressPanel != null) {
			progressPanel.setKeepScreenOn(true);
			progressPanel.setVisibility(View.VISIBLE);
		}
		if (progressBar != null) {
			// determinate bar 0% par khali track jaisa dikhta hai — build ke waqt indeterminate chalao
			progressBar.setVisibility(View.VISIBLE);
			progressBar.setIndeterminate(true);
			progressBar.setProgressCompat(0, false);
		}
		if (progressText != null) {
			progressText.setText(StringResourceManager.a().a(context, R.string.ui_starting_build));
		}
		if (cancelButton != null) {
			cancelButton.setEnabled(true);
			cancelButton.setOnClickListener(new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					if (progressText != null) {
						progressText.setText(StringResourceManager.a().a(v.getContext(), R.string.ui_cancelling_build));
					}
					cancelButton.setEnabled(false);
					cancel(true);
				}
			});
		}
	}
	
	private void hidePanel() {
		if (progressBar != null) {
			progressBar.setIndeterminate(false);
			progressBar.setProgressCompat(0, false);
		}
		if (progressPanel != null) {
			progressPanel.setKeepScreenOn(false);
			progressPanel.setVisibility(View.GONE);
		}
		if (cancelButton != null) {
			cancelButton.setOnClickListener(null);
		}
	}
	
	public void setRecycler(RecyclerView a) {
		this.a = a;
	}
	
	public void setLibraryJsonPath(String jsonPath) {
		this.jsonPath = jsonPath;
	}
	
	public void setProjectJson(String projectJsonPath) {
		this.projectJsonPath = projectJsonPath;
	}
	
	public void setScId(String sc_id) {
		this.sc_id = sc_id;
		this.projectManager = new ProjectSettingsManager(sc_id);
		this.projectManager.load(context);
		if (complex != null) {
			complex.setId(sc_id);
		}
	}
	
	public void setLogListener(CompilerLogListener listener) {
		this.logListener = listener;
	}
	
	public void setOnFinish(Runnable r) {
		this.onFinish = r;
	}
	
	private void notifyFinish() {
		if (onFinish != null) {
			try {
				onFinish.run();
			} catch (Throwable t) {
				android.util.Log.e("CompilerAsyncTask", "onFinish failed", t);
			}
		}
	}
	
	@Override
	public void onPreExecute() {
		Context context = mContext.get();
		startTime = System.currentTimeMillis();
		
		if (context != null) {
			showPanel();
		}
	}
	
	@Override
	public CompilerResult doInBackground(Project... params) {
		project = params[0];
		try {
			if (preBuildAction != null) {
				publishProgress("Preparing project...");
				preBuildAction.run();
			}
			if (isCancelled()) return null;
			project.getLogger().d("CompilerAsyncTask", "Starting build process");
			
			if (sc_id == null || sc_id.trim().isEmpty()) {
				project.getLogger().e("CompilerAsyncTask", "Invalid sc_id");
				return new CompilerResult("Invalid sc_id", true);
			}
			
			try {
				generateProjectSource();
			} catch (Exception e) {
				project.getLogger().e("ProjectBuilder", "Failed to generate source: " + e.getMessage());
				return new CompilerResult("Failed to generate source: " + e.getMessage(), true);
			}
			
			if (!hasStoragePermission()) {
				project.getLogger().e("CompilerAsyncTask", "Storage permission not granted");
				return new CompilerResult("Storage permission not granted", true);
			}
			
			if (jsonPath != null && !jsonPath.trim().isEmpty()) {
				try {
					String jsonInput = FileUtil.readFile(jsonPath);
					if (jsonInput == null || jsonInput.trim().isEmpty()) {
						project.getLogger().e("JsonParser", "Library JSON file is empty or invalid: " + jsonPath);
						return new CompilerResult("Library JSON file is empty or invalid: " + jsonPath, true);
					}
					
					try {
						File jsonFile = new File(jsonPath);
						List<Library> libraries = JsonParser.parseLibrariesFromJson(
						jsonInput,
						jsonFile.getParentFile());
						if (libraries == null || libraries.isEmpty()) {
							project.getLogger().w("JsonParser", "No libraries found in JSON file: " + jsonPath);
						}
						// Merge: JSON libs ko add karo, pehle se maujood libs
						// (app/libs, AndroidX, Firebase, AdMob, Google Maps) mat hatao.
						project.setLibraries(mergeLibraries(project.getLibraries(), libraries));
						logLibraries(project, "JsonParser");
					} catch (JSONException e) {
						project.getLogger().e("JsonParser", "Failed to parse library JSON: " + e.getMessage());
						return new CompilerResult("Failed to parse JSON libraries: " + e.getMessage(), true);
					}
				} catch (Exception e) {
					project.getLogger().e("JsonParser", "Failed to read JSON file: " + e.getMessage());
					return new CompilerResult("Failed to read JSON file: " + e.getMessage(), true);
				}
			}
            
                        // ============ SKETCHWARE STYLE RESOURCE COPY ============
            publishProgress("Copying resources...");
            
            com.nexusteam.internal.mb mbObj = com.nexusteam.internal.ma.c(sc_id);
            if (mbObj == null) {
                mbObj = new com.nexusteam.internal.mb(sc_id);
                if (mbObj.k()) {
                    mbObj.l();
                }
            }
            
            String buildRes    = FileUtil.getExternalStorageDir() + "/.blacklogics/mysc/" + sc_id + "/app/src/main/res";
            String buildAssets = FileUtil.getExternalStorageDir() + "/.blacklogics/mysc/" + sc_id + "/app/src/main/assets";
            
            // Images
            mbObj.e(buildRes + "/drawable-xhdpi");
            project.getLogger().d("CompilerAsyncTask", "Copied images to " + buildRes + "/drawable-xhdpi");
            
            // Sounds
            mbObj.f(buildRes + "/raw");
            project.getLogger().d("CompilerAsyncTask", "Copied sounds to " + buildRes + "/raw");
            
            // Fonts
            mbObj.g(buildAssets + "/fonts");
            project.getLogger().d("CompilerAsyncTask", "Copied fonts to " + buildAssets + "/fonts");
            
            // Icon
            String iconPath = FileUtil.getExternalStorageDir() + "/.blacklogics/resources/icons/" + sc_id + "/icon.png";
            File iconFile = new File(iconPath);
            if (iconFile.exists() && iconFile.length() > 0) {
                com.nexusteam.internal.fg buildManager = new com.nexusteam.internal.fg(context, sc_id);
                buildManager.a(iconPath);
                project.getLogger().d("CompilerAsyncTask", "Copied icon to res/drawable-xhdpi/app_icon.png");
            } else {
                project.getLogger().w("CompilerAsyncTask", "No custom icon found at " + iconPath);
            }
           
			
			publishProgress("Compiling resources with AAPT2...");
			Compiler aapt2Compiler = new AAPT2Compiler(project);
			aapt2Compiler.setProject(project);
			aapt2Compiler.setProgressListener(new Compiler.OnProgressUpdateListener() {
				@Override
				public void onProgressUpdate(String... update) {
					publishProgress(update);
				}
			});
			if (complex.getAndroidXEnable()) {
				aapt2Compiler.enableAndroidX();
			}
			long tAapt = System.currentTimeMillis();
			aapt2Compiler.prepare();
			if (isCancelled()) return null;
			aapt2Compiler.run();
			project.getLogger().d("BuildTime", "AAPT2 (res compile + link): " + (System.currentTimeMillis() - tAapt) + "ms");
			
			publishProgress("Compiling Java sources with ECJ...");
			Compiler ecjCompiler = new ECJCompiler(project);
			ecjCompiler.setProject(project);
			ecjCompiler.setProgressListener(new Compiler.OnProgressUpdateListener() {
				@Override
				public void onProgressUpdate(String... update) {
					publishProgress(update);
				}
			});
			long tEcj = System.currentTimeMillis();
			ecjCompiler.prepare();
			if (isCancelled()) return null;
			ecjCompiler.run();
			project.getLogger().d("BuildTime", "ECJ (java compile): " + (System.currentTimeMillis() - tEcj) + "ms");
			
			BuildSettings.DexCompilerType dexCompilerType = project.getBuildSettings().getDexCompilerType();
			
			boolean shouldRunProguard = false;
			try {
				com.nexusteam.sdk.project.proguard.ProguardHandler proguardHandler =
				new com.nexusteam.sdk.project.proguard.ProguardHandler(sc_id);
				shouldRunProguard = proguardHandler.isProguardEnabled();
			} catch (Throwable t) {
				try {
					if (projectManager != null && projectManager.isObfuscateCode()) {
						shouldRunProguard = true;
					}
				} catch (Throwable ignored) {}
			}
			
			if (shouldRunProguard) {
				publishProgress("Running ProGuard...");
				project.getLogger().d("CompilerAsyncTask", "ProGuard enabled → running ProguardCompiler (compiler=" + dexCompilerType + ")");

				File proguardInput = new File(project.getOutputFile(), "bin/classes");
				File proguardOutput = new File(project.getOutputFile(), "bin/classes_proguard");
				// getProguardFile() path String deta hai, describeCheap() File leta hai.
				String rulesPath = project.getProguardFile();
				File rulesFile = (rulesPath != null && !rulesPath.trim().isEmpty())
						? new File(rulesPath) : null;
				String rulesSig = "rules=" + (rulesFile != null
						? IncrementalBuild.describe(rulesFile) : "none");
				boolean proguardUpToDate = false;
				if (IncrementalBuild.isEnabled(project)) {
					String proguardSignature = IncrementalBuild.signatureCheap(proguardInput,
							IncrementalBuild.librariesSignature(project),
							rulesSig);
					proguardUpToDate = IncrementalBuild.isUpToDate(project, "proguard",
							proguardSignature, proguardOutput);
					if (proguardUpToDate) {
						project.getLogger().d("CompilerAsyncTask",
								"Incremental: classes unchanged, ProGuard skipped");
						publishProgress("ProGuard skipped (unchanged)");
					} else {
						project.getLogger().d("CompilerAsyncTask",
								"Incremental: ProGuard chalega (classes ya rules badle)");
					}
				}

				try {
					if (proguardUpToDate) {
						// classes_proguard pichhle build se hi maujood hai.
					} else {
					Compiler proguardCompiler = new ProguardCompiler(project);
					proguardCompiler.setProject(project);
					proguardCompiler.setProgressListener(new Compiler.OnProgressUpdateListener() {
						@Override
						public void onProgressUpdate(String... update) {
							publishProgress(update);
						}
					});
					proguardCompiler.prepare();
					if (isCancelled()) return null;
					proguardCompiler.run();
					project.getLogger().d("CompilerAsyncTask", "ProGuard completed successfully — classes_proguard ready");
					if (IncrementalBuild.isEnabled(project)) {
						IncrementalBuild.markUpToDate(project, "proguard",
								IncrementalBuild.signatureCheap(proguardInput,
										IncrementalBuild.librariesSignature(project),
										rulesSig));
					}
					}
				} catch (CompilerException e) {
					project.getLogger().e("CompilerAsyncTask", "ProGuard failed: " + e.getMessage());
					return new CompilerResult("ProGuard error: " + e.getMessage(), true);
				} catch (Throwable t) {
					StringWriter sw = new StringWriter();
					PrintWriter pw = new PrintWriter(sw);
					t.printStackTrace(pw);
					String msg = "ProGuard unexpected error: " + t.getMessage() + "\n" + sw.toString();
					project.getLogger().e("CompilerAsyncTask", msg);
					return new CompilerResult(msg, true);
				}
			} else {
				project.getLogger().d("CompilerAsyncTask", "ProGuard not enabled → skipping ProGuard step");
			}
			
			try {
				com.nexusteam.sdk.project.stringfog.StringfogHandler sfHandler =
				new com.nexusteam.sdk.project.stringfog.StringfogHandler(sc_id);
				
				if (sfHandler.isStringfogEnabled()) {
					String engine = sfHandler.getEngine();
					project.getLogger().d("CompilerAsyncTask",
					"String encryption ON → engine=" + engine
					+ " keyMode=" + sfHandler.getKeyMode());
					
					Compiler fogCompiler;
					if (com.nexusteam.sdk.project.stringfog.StringfogHandler.ENGINE_OFFICIAL.equals(engine)
					|| com.nexusteam.sdk.project.stringfog.StringfogHandler.ENGINE_BASE64.equals(engine)) {
						// Official megatronking StringFog (base64 mode inside plugin)
						publishProgress("Running StringFog (" + engine + ")...");
						fogCompiler = new StringFogCompiler(project);
					} else {
						// BlackLogics native XOR (AES path can share CustomXorCompiler later)
						publishProgress("Running CustomXorFog (" + engine + ")...");
						fogCompiler = new CustomXorCompiler(project);
					}
					
					fogCompiler.setProject(project);
					fogCompiler.setProgressListener(new Compiler.OnProgressUpdateListener() {
						@Override
						public void onProgressUpdate(String... update) {
							publishProgress(update);
						}
					});
					
					fogCompiler.prepare();
					if (isCancelled()) return null;
					
					fogCompiler.run();
					project.getLogger().d("CompilerAsyncTask", "String encryption done (" + engine + ")");
				} else {
					project.getLogger().d("CompilerAsyncTask", "String encryption OFF");
				}
			} catch (CompilerException e) {
				project.getLogger().e("CompilerAsyncTask", "StringFog failed: " + e.getMessage());
				return new CompilerResult("StringFog error: " + e.getMessage(), true);
			} catch (Throwable t) {
				StringWriter sw = new StringWriter();
				PrintWriter pw = new PrintWriter(sw);
				t.printStackTrace(pw);
				String msg = "StringFog unexpected error: " + t.getMessage() + "\n" + sw.toString();
				project.getLogger().e("CompilerAsyncTask", msg);
				return new CompilerResult(msg, true);
			}
			// ============================================================
			
			
			publishProgress("Generating DEX files...");
			long tDex = System.currentTimeMillis();
			Compiler dexCompiler = null;

			// ---- Incremental: classes + libs + minSdk same hain to dex skip ----
			File dexClassDir = resolveClassDirForDex(project);
			File dexOutDir = new File(project.getOutputFile(), "bin/dex");
			// Libraries wale project me dex skip nahi karte - library ke prebuilt dex
			// aur R classes har build me merge hone chahiye.
			boolean noLibraries = project.getLibraries() == null || project.getLibraries().isEmpty();
			boolean dexUpToDate = false;
			if (IncrementalBuild.isEnabled(project) && noLibraries) {
				String dexSignature = IncrementalBuild.signatureCheap(dexClassDir,
						IncrementalBuild.librariesSignature(project),
						"minSdk=" + project.getMinSdk(),
						"dexer=" + dexCompilerType);
				dexUpToDate = IncrementalBuild.isUpToDate(project, "dex", dexSignature, dexOutDir);
				if (dexUpToDate) {
					project.getLogger().d("CompilerAsyncTask",
							"Incremental: classes unchanged, DEX skipped");
					publishProgress("DEX skipped (unchanged)");
				} else {
					project.getLogger().d("CompilerAsyncTask",
							"Incremental: DEX chalega (classes/libs badle)");
				}
			}

			if (dexCompilerType == BuildSettings.DexCompilerType.R8) {
				publishProgress("Using R8 Compiler...");
				project.getLogger().d("CompilerAsyncTask", "Running R8 compiler");
				dexCompiler = new R8Compiler(project);
				
			} else if (dexCompilerType == BuildSettings.DexCompilerType.DX) {
				publishProgress("Using DX Compiler...");
				project.getLogger().d("CompilerAsyncTask", "Running DX compiler (legacy)");
				Compiler dxCompiler = new DXCompiler(project);
				dxCompiler.setProject(project);
				dxCompiler.setProgressListener(new Compiler.OnProgressUpdateListener() {
					@Override
					public void onProgressUpdate(String... update) {
						publishProgress(update);
					}
				});
				if (!dexUpToDate) {
					dxCompiler.prepare();
					if (isCancelled()) return null;
					try {
						dxCompiler.run();
					} catch (CompilerException e) {
						project.getLogger().e("CompilerAsyncTask", "DX compiler failed: " + e.getMessage());
						return new CompilerResult("DX compiler error: " + e.getMessage(), true);
					}
				}
				dexCompiler = null;
				
			} else if (dexCompilerType == BuildSettings.DexCompilerType.D8) {
				publishProgress("Using D8 Compiler...");
				project.getLogger().d("CompilerAsyncTask", "Running D8 compiler");
				dexCompiler = new D8Compiler(project);
				
			} else {
				project.getLogger().w("CompilerAsyncTask", "Unknown compiler type, using D8 as default");
				publishProgress("Using D8 Compiler (fallback)...");
				dexCompiler = new D8Compiler(project);
			}
			
			if (dexCompiler != null && !dexUpToDate) {
				dexCompiler.setProject(project);
				dexCompiler.setProgressListener(new Compiler.OnProgressUpdateListener() {
					@Override
					public void onProgressUpdate(String... update) {
						publishProgress(update);
					}
				});
				dexCompiler.prepare();
				if (isCancelled()) return null;
				try {
					dexCompiler.run();
				} catch (CompilerException e) {
					String errorMsg = e.getMessage();
					project.getLogger().e("DEX Compiler", "DEX compilation failed: " + errorMsg);
					
					if (errorMsg == null || errorMsg.isEmpty()) {
						StringWriter sw = new StringWriter();
						PrintWriter pw = new PrintWriter(sw);
						e.printStackTrace(pw);
						errorMsg = "DEX compilation failed with no message. Stack trace: " + sw.toString();
					}
					
					return new CompilerResult("DEX compilation error: " + errorMsg, true);
				}
			}

			if (IncrementalBuild.isEnabled(project) && noLibraries && !dexUpToDate) {
				IncrementalBuild.markUpToDate(project, "dex",
						IncrementalBuild.signatureCheap(dexClassDir,
								IncrementalBuild.librariesSignature(project),
								"minSdk=" + project.getMinSdk(),
								"dexer=" + dexCompilerType));
			}

			project.getLogger().d("BuildTime", "DEX: " + (System.currentTimeMillis() - tDex) + "ms");
			publishProgress("Packaging APK...");
			project.getLogger().d("APK Builder", "Packaging APK");

			File binDir = new File(project.getOutputFile(), "bin");
			File dexDir = new File(binDir, "dex");
			File apkPath = new File(binDir, "gen.apk");

			// ---- Incremental: dex + resources + libs same aur signed APK maujood
			//      hai to packaging, signing aur AAB sab skip ----
			File signedApkFile = new File(binDir, project.getProjectName() + ".apk");
			File resFileForSig = new File(binDir, "generated.apk.res");
			if (IncrementalBuild.isEnabled(project) && noLibraries) {
				String apkSignature = IncrementalBuild.signatureCheap(dexDir,
						IncrementalBuild.describeCheap(resFileForSig),
						IncrementalBuild.librariesSignature(project),
						"name=" + project.getProjectName(),
						"encrypt=" + safeIsResourceEncrypt(),
						"obf=" + safeIsObfuscateCode());
				if (IncrementalBuild.isUpToDate(project, "apk", apkSignature, signedApkFile)) {
					long skipTime = System.currentTimeMillis() - startTime;
					project.getLogger().d("CompilerAsyncTask",
							"Incremental: kuch nahi badla, packaging + signing skipped (" + skipTime + "ms)");
					publishProgress("APK already up to date");
					return new CompilerResult("Success", false);
				}
				project.getLogger().d("CompilerAsyncTask",
						"Incremental: packaging chalega (dex/res/libs badle ya APK missing)");
			}
			
			try {
				if (!binDir.exists() && !binDir.mkdirs()) {
					return new CompilerResult("Failed to create bin directory: " + binDir.getAbsolutePath(), true);
				}
				if (!apkPath.exists() && !apkPath.createNewFile()) {
					return new CompilerResult("Failed to create APK file: " + apkPath.getAbsolutePath(), true);
				}
			} catch (IOException e) {
				return new CompilerResult("IO error during file creation: " + e.getMessage(), true);
			}
			
			File resPath = new File(binDir, "generated.apk.res");
			if (!resPath.exists()) {
				return new CompilerResult("Resource file not found: " + resPath.getAbsolutePath(), true);
			}
			
			List<File> dexFiles = new ArrayList<File>();
			
			if (dexCompiler instanceof D8Compiler) {
				dexFiles = ((D8Compiler) dexCompiler).getDexFiles();
				project.getLogger().d("APK Builder", "Using D8 dex files: " + dexFiles.size());
				
			} else if (dexCompiler instanceof R8Compiler) {
				dexFiles = ((R8Compiler) dexCompiler).getDexFiles();
				project.getLogger().d("APK Builder", "Using R8 dex files: " + dexFiles.size());
				for (File f : dexFiles) {
					project.getLogger().d("APK Builder", "✅ Found R8 dex: " + f.getName() + " (" + f.length() + " bytes)");
				}
				
				if (dexFiles.isEmpty()) {
					project.getLogger().e("APK Builder", "❌ No dex files found in: " + dexDir.getAbsolutePath());
					return new CompilerResult("No DEX files found in: " + dexDir.getAbsolutePath(), true);
				}
				
			} else if (dexCompiler instanceof DXCompiler) {
				dexFiles = ((DXCompiler) dexCompiler).getDexFiles();
				project.getLogger().d("APK Builder", "Using DX dex files: " + dexFiles.size());
				
			} else {
				File[] dexArr = dexDir.listFiles();
				if (dexArr != null) {
					for (File f : dexArr) {
						if (f.getName().endsWith(".dex")) {
							dexFiles.add(f);
							project.getLogger().d("APK Builder", "Found dex: " + f.getName());
						}
					}
				}
			}
			
			// Prebuilt .dex-only libraries (classes.jar ke bina) - D8 inhe program input
			// ke roop me merge karta hai, baaki dexers ke liye seedha APK me daal do.
			if (!(dexCompiler instanceof D8Compiler)) {
				for (Library library : project.getLibraries()) {
					File libJar = library.getClassJarFile();
					if (libJar != null && libJar.exists()) continue;
					for (File prebuilt : library.getPrebuiltDexFiles()) {
						if ("classes.dex".equals(prebuilt.getName())) {
							project.getLogger().w("APK Builder", "Skipping prebuilt classes.dex from "
							+ library.getName() + " (naam clash)");
							continue;
						}
						if (!dexFiles.contains(prebuilt)) {
							dexFiles.add(prebuilt);
							project.getLogger().d("APK Builder", "Added prebuilt library dex: "
							+ prebuilt.getName() + " (" + library.getName() + ")");
						}
					}
				}
			}
			
			java.util.Collections.sort(dexFiles, new java.util.Comparator<File>() {
				@Override
				public int compare(File a, File b) {
					String nameA = a.getName();
					String nameB = b.getName();
					if ("classes.dex".equals(nameA)) return -1;
					if ("classes.dex".equals(nameB)) return 1;
					return nameA.compareTo(nameB);
				}
			});
			
			if (dexFiles.isEmpty()) {
				return new CompilerResult("No DEX files found in: " + dexDir.getAbsolutePath(), true);
			}
			
			project.getLogger().d("APK Builder", "📦 Total dex files: " + dexFiles.size());
			for (File f : dexFiles) {
				project.getLogger().d("APK Builder", "  - " + f.getName() + " (" + f.length() + " bytes)");
			}
			
			ApkBuilder builder = new ApkBuilder(apkPath, resPath, dexFiles.get(0), null, null);
			for (int i = 1; i < dexFiles.size(); i++) {
				File extra = dexFiles.get(i);
				if ("classes.dex".equals(extra.getName())) {
					project.getLogger().w("APK Builder", "Skipping duplicate classes.dex entry");
					continue;
				}
				try {
					builder.addFile(extra, extra.getName());
					project.getLogger().d("APK Builder", "Added dex file: " + extra.getName());
				} catch (Exception e) {
					return new CompilerResult("Error adding dex file: " + e.getMessage(), true);
				}
			}
			
			addedResourceEntries.clear();
			for (Library library : project.getLibraries()) {
				// getClassJarFile() AAR/flat-jar wali libs ke liye bhi sahi jar deta hai.
				File classesJar = library.getClassJarFile();
				if (classesJar != null && classesJar.exists()) {
					try {
						addLibraryResourcesDeduped(builder, classesJar);
					} catch (Exception e) {
						return new CompilerResult("Error adding library resources: " + e.getMessage(), true);
					}
				}

				// local_library JSON ka "assetsPath" (jaise filepicker ke assets).
				File libAssets = library.getAssetsFile();
				if (libAssets != null && libAssets.isDirectory()) {
					try {
						addLibraryAssets(builder, libAssets);
					} catch (Exception e) {
						project.getLogger().w("APK Builder", "Library assets add nahi hue ("
						+ library.getName() + "): " + e.getMessage());
					}
				}
			}
			
			builder.setDebugMode(false);
			if (isCancelled()) return null;
			try {
				builder.sealApk();
			} catch (Exception e) {
				return new CompilerResult("APK packaging error: " + e.getMessage(), true);
			}
			
			// Android R+ (API 30+) refuses to install an APK whose resources.arsc is
			// compressed or not 4-byte aligned (install error -124). ApkBuilder writes
			// the entries back to back and never aligns them, so align here - before
			// signing, because a v2 signature covers the whole file.
			try {
				String alignReport = ZipAligner.alignInPlace(apkPath);
				if (alignReport.startsWith("OK")) {
					project.getLogger().d("ZipAlign", alignReport);
				} else {
					project.getLogger().w("ZipAlign", alignReport);
				}
			} catch (Exception e) {
				// Never stop the build over this: log what happened and let the APK
				// through. Without alignment an R+ device will refuse to install it.
				project.getLogger().e("ZipAlign", "Alignment failed, APK left as built "
						+ "(may not install on Android 11+): " + e.getMessage());
			}
			
			if (projectManager.isResourceEncrypt()) {
				encryptResources();
			}
			if (projectManager.isObfuscateCode()) {
				publishProgress("Obfuscating Code...");
				project.getLogger().d("DexProtection", "Starting Dex protection");
				
				try {
					String unsignedApkPath = project.getOutputFile() + "/bin/gen.apk";
					
					
					String protectedApkPath = apkProtector.protectWithDexEncryption(unsignedApkPath);
					
					
					File originalApk = new File(unsignedApkPath);
					File protectedApk = new File(protectedApkPath);
					
					if (protectedApk.exists()) {
						if (originalApk.exists()) {
							originalApk.delete();
						}
						
						protectedApk.renameTo(originalApk);
					}
				} catch (Exception e) {
					project.getLogger().e("DexProtection", "Dex protection failed: " + e.getMessage());
					
				}
			}
			
			
			
			publishProgress("Signing APK...");
			project.getLogger().d("APK Signer", "Signing APK");
			String unsignedApk = project.getOutputFile() + "/bin/gen.apk";
			String signedApk = project.getOutputFile() + "/bin/" + project.getProjectName() + ".apk";
			File binDir1 = new File(project.getOutputFile(), "bin");
			try {
				new ApkSigner(project, apkPath.getAbsolutePath(), binDir1 + "/" + project.getProjectName() + ".apk", ApkSigner.Mode.TEST).sign();
			} catch (Exception e) {
				project.getLogger().e("APK Signer", "Signing error: " + e.getMessage());
				return new CompilerResult("Signing error: " + e.getMessage(), true);
			}
			
			// Confirms the signer kept resources.arsc stored and 4-byte aligned.
			// A "BAD" line here means the signer rewrote the zip.
			try {
				String signedReport = ZipAligner.verifyAndSave(new File(signedApk));
				if (signedReport.startsWith("OK")) {
					project.getLogger().d("ZipAlign", "signed APK: " + signedReport);
				} else {
					project.getLogger().w("ZipAlign", "signed APK: " + signedReport);
				}
			} catch (Exception e) {
				project.getLogger().w("ZipAlign", "Could not verify signed APK: " + e.getMessage());
			}
			
			new File(unsignedApk).delete();

			if (IncrementalBuild.isEnabled(project) && noLibraries) {
				IncrementalBuild.markUpToDate(project, "apk",
						IncrementalBuild.signatureCheap(dexDir,
								IncrementalBuild.describeCheap(resFileForSig),
								IncrementalBuild.librariesSignature(project),
								"name=" + project.getProjectName(),
								"encrypt=" + safeIsResourceEncrypt(),
								"obf=" + safeIsObfuscateCode()));
			}

			// ==================== AAB GENERATION (SAFE) ====================
			try {
				com.nexusteam.sdk.project.aab.AABHandler aabHandler =
				new com.nexusteam.sdk.project.aab.AABHandler(sc_id);
				
				boolean shouldBuildAab = false;
				try {
					shouldBuildAab = aabHandler.isAabEnabled() || aabHandler.isGenerateWithApk();
				} catch (Throwable ignored) {
					shouldBuildAab = false;
				}
				
				if (shouldBuildAab) {
					publishProgress("Generating App Bundle (AAB)...");
					project.getLogger().d("AAB", "AAB generation started");
					
					try {
						AABCompiler aabCompiler = new AABCompiler(project);
						aabCompiler.setDexFiles(dexFiles);
						aabCompiler.setProject(project);
						aabCompiler.setProgressListener(new Compiler.OnProgressUpdateListener() {
							@Override
							public void onProgressUpdate(String... update) {
								if (update != null && update.length > 0) {
									publishProgress(update);
								}
							}
						});
						
						aabCompiler.prepare();
						
						if (!isCancelled()) {
							aabCompiler.run();
							
							File aabFile = aabCompiler.getAabFile();
							if (aabFile != null && aabFile.exists()) {
								project.getLogger().d("AAB",
								"SUCCESS → " + aabFile.getAbsolutePath()
								+ " (" + aabFile.length() + " bytes)");
							} else {
								project.getLogger().e("AAB", "AAB file was not created");
							}
						} else {
							project.getLogger().w("AAB", "Cancelled before AAB run");
						}
						
					} catch (Throwable aabError) {
						String msg = aabError.getMessage();
						if (msg == null) msg = aabError.getClass().getName();
						
						project.getLogger().e("AAB", "========== AAB FAILED ==========");
						project.getLogger().e("AAB", "Reason: " + msg);
						
						java.io.StringWriter sw = new java.io.StringWriter();
						java.io.PrintWriter pw = new java.io.PrintWriter(sw);
						aabError.printStackTrace(pw);
						project.getLogger().e("AAB", sw.toString());
						project.getLogger().e("AAB", "================================");
						
						if (logListener != null) {
							logListener.onErrorLog("[AAB Error] " + msg);
						}
					}
				} else {
					project.getLogger().d("AAB", "AAB disabled in settings – skipped");
				}
				
			} catch (Throwable outer) {
				try {
					project.getLogger().e("AAB", "Outer AAB block error: " + outer.getMessage());
				} catch (Throwable ignored) {
				}
			}
			// ==================== END AAB ====================
			
			long time = System.currentTimeMillis() - startTime;
			project.getLogger().d("CompilerAsyncTask", "Build completed successfully in " + time + "ms");
			return new CompilerResult("Success", false);
			
		} catch (CompilerException e) {
			project.getLogger().e("CompilerAsyncTask", "Compilation error: " + e.getMessage());
			StringWriter sw = new StringWriter();
			PrintWriter pw = new PrintWriter(sw);
			e.printStackTrace(pw);
			return new CompilerResult("Compilation error: " + e.getMessage() + "\nStack trace: " + sw.toString(), true);
		} catch (Exception e) {
			project.getLogger().e("CompilerAsyncTask", "Unexpected error: " + e.getMessage());
			StringWriter sw = new StringWriter();
			PrintWriter pw = new PrintWriter(sw);
			e.printStackTrace(pw);
			return new CompilerResult("Unexpected error: " + e.getMessage() + "\nStack trace: " + sw.toString(), true);
		}
	}
	
	private String safeIsResourceEncrypt() {
		try {
			return String.valueOf(projectManager.isResourceEncrypt());
		} catch (Throwable t) {
			return "?";
		}
	}

	private String safeIsObfuscateCode() {
		try {
			return String.valueOf(projectManager.isObfuscateCode());
		} catch (Throwable t) {
			return "?";
		}
	}

	/**
	 * Dex ka input class dir: ProGuard chalа ho to classes_proguard, warna classes.
	 * Compiler.getClassOutputDir() jaisa hi order, par yahan throw nahi karta.
	 */
	private File resolveClassDirForDex(Project project) {
		File proguardDir = new File(project.getOutputFile(), "bin/classes_proguard");
		if (proguardDir.isDirectory()) {
			File[] check = proguardDir.listFiles();
			if (check != null && check.length > 0) {
				return proguardDir;
			}
		}
		return new File(project.getOutputFile(), "bin/classes");
	}

	private boolean hasStoragePermission() {
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
			boolean granted = Environment.isExternalStorageManager();
			if (!granted) {
				project.getLogger().e(
				"CompilerAsyncTask",
				"MANAGE_EXTERNAL_STORAGE not granted"
				);
			}
			return granted;
		}
		
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
			boolean writeGranted =
			context.checkSelfPermission(
			android.Manifest.permission.WRITE_EXTERNAL_STORAGE
			) == PackageManager.PERMISSION_GRANTED;
			return writeGranted;
		}
		
		return true;
	}
	
	private String readJsonFromFile(String filePath) {
		if (filePath == null || filePath.trim().isEmpty()) {
			project.getLogger().w("JsonParser", "File path is null or empty");
			return null;
		}
		
		File file = new File(filePath);
		if (!file.exists()) {
			project.getLogger().w("JsonParser", "JSON file not found: " + filePath);
			return null;
		}
		
		if (file.length() <= 0) {
			project.getLogger().w("JsonParser", "JSON file is empty: " + filePath);
			return null;
		}
		
		try {
			return FileUtil.readFile(filePath);
		} catch (Exception e) {
			project.getLogger().w("JsonParser", "Error reading JSON file: " + filePath);
			return null;
		}
	}
	
	@Override
	public void onProgressUpdate(String... update) {
		if (!isCancelled() && progressText != null && update != null && update.length > 0) {
			progressText.setText(update[0]);
		}
	}
	
	@Override
	public void onPostExecute(CompilerResult result) {
		if (a != null) {
			a.setVisibility(View.GONE);
		}
		hidePanel();
		if (result != null && result.isError()) {
			if (logListener != null) {
				logListener.onErrorLog(result.getMessage());
			}
		} else {
			if (logListener != null) {
				logListener.onLog("[SUCCESS] Build completed");
			}
			installApk(project.getOutputFile() + "/bin/" + project.getProjectName() + ".apk");
		}
		notifyFinish();
	}
	
	@Override
	protected void onCancelled() {
		super.onCancelled();
		if (a != null) {
			a.setVisibility(View.GONE);
		}
		hidePanel();
		notifyFinish();
	}
	
	public void installApk(final String apk) {
		String PATH = apk;
		java.io.File file = new java.io.File(PATH);
		if (file.exists()) {
			Intent intent = new Intent(Intent.ACTION_VIEW);
			intent.setDataAndType(uriFromFile(context, new java.io.File(PATH)), "application/vnd.android.package-archive");
			intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
			intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
			try {
				context.startActivity(intent);
			} catch (Exception e) {
				e.printStackTrace();
				Log.e("TAG", "Error in opening the file!");
			}
		} else {
			Toast.makeText(context, StringResourceManager.a().a(context, R.string.ui_apk_not_found), Toast.LENGTH_LONG).show();
		}
	}
	
	Uri uriFromFile(Context context, java.io.File file) {
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
			return androidx.core.content.FileProvider.getUriForFile(context, context.getApplicationContext().getPackageName() + ".provider", file);
		} else {
			return Uri.fromFile(file);
		}
	}
	
	public void initlizeLibs() {
		
	}
	
	private void addLibraryAssets(ApkBuilder builder, File assetsDir) throws Exception {
		java.util.List<File> files = new ArrayList<File>();
		collectFiles(assetsDir, files);
		String base = assetsDir.getAbsolutePath();
		int added = 0;
		for (File file : files) {
			String rel = file.getAbsolutePath().substring(base.length() + 1).replace('\\', '/');
			String entry = "assets/" + rel;
			if (!addedResourceEntries.add(entry)) {
				continue;
			}
			builder.addFile(file, entry);
			added++;
		}
		project.getLogger().d("APK Builder", "Library assets added: " + added
			+ " file(s) from " + base);
	}

	private void collectFiles(File dir, java.util.List<File> out) {
		File[] children = dir.listFiles();
		if (children == null) return;
		for (File child : children) {
			if (child.isDirectory()) {
				collectFiles(child, out);
			} else {
				out.add(child);
			}
		}
	}

	private void addLibraryResourcesDeduped(ApkBuilder builder, File jarFile) throws Exception {
		ZipFile zipFile = new ZipFile(jarFile);
		File tempJar = File.createTempFile("lib_res_", ".jar", jarFile.getParentFile());
		boolean hasNewEntries = false;
		
		try {
			ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(tempJar));
			try {
				java.util.Enumeration<? extends ZipEntry> entries = zipFile.entries();
				while (entries.hasMoreElements()) {
					ZipEntry entry = entries.nextElement();
					String name = entry.getName();
					
					if (name.endsWith(".class")) {
						continue;
					}
					
					// Sirf res/ aur assets/ APK me jaane chahiye. Pehle classes.jar ka har
					// non-class entry (META-INF, *.properties, R.txt, proguard.txt) APK root
					// me chala jaata tha, isse APK root me kachra aa raha tha.
					if (!name.startsWith("res/") && !name.startsWith("assets/")) {
						continue;
					}
					
					if (!addedResourceEntries.add(name)) {
						project.getLogger().d("APK Builder", "Skipping duplicate resource entry: "
						+ name + " (from " + jarFile.getParentFile().getName() + ")");
						continue;
					}
					
					hasNewEntries = true;
					zos.putNextEntry(new ZipEntry(name));
					if (!entry.isDirectory()) {
						InputStream is = zipFile.getInputStream(entry);
						try {
							byte[] buf = new byte[8192];
							int len;
							while ((len = is.read(buf)) > 0) {
								zos.write(buf, 0, len);
							}
						} finally {
							is.close();
						}
					}
					zos.closeEntry();
				}
			} finally {
				zos.close();
			}
		} finally {
			zipFile.close();
		}
		
		if (hasNewEntries) {
			builder.addResourcesFromJar(tempJar);
		}
		tempJar.delete();
	}
	
	private void encryptResources() throws Exception {
		publishProgress("Encrypting resources...");
		project.getLogger().d("ResourceEncryption", "Starting resource obfuscation");
		
		String unsignedApk = project.getOutputFile() + "/bin/gen.apk";
		new EncryptResourceTask(unsignedApk, unsignedApk);
		
		project.getLogger().d("ResourceEncryption", "Resource obfuscation completed on gen.apk");
	}
	
	/**
	 * JSON libraries ko project ki maujooda libraries me add karta hai.
	 * Pehle yahan project.setLibraries(jsonLibs) hota tha, jisse app/libs +
	 * AndroidX + Firebase + AdMob + Google Maps libs poori tarah drop ho jaati thi.
	 */
	private List<Library> mergeLibraries(List<Library> existing, List<Library> incoming) {
		List<Library> merged = new ArrayList<Library>();
		if (existing != null) {
			for (Library lib : existing) {
				if (lib != null && !containsLibrary(merged, lib)) {
					merged.add(lib);
				}
			}
		}
		int added = 0;
		if (incoming != null) {
			for (Library lib : incoming) {
				if (lib != null && !containsLibrary(merged, lib)) {
					merged.add(lib);
					added++;
				}
			}
		}
		if (project != null && project.getLogger() != null) {
			project.getLogger().d("JsonParser", "Merged libraries: " + added
			+ " new from JSON, total " + merged.size());
		}
		return merged;
	}

	private boolean containsLibrary(List<Library> libraries, Library candidate) {
		String candidateJar = candidate.getClassJarFile() != null
		? candidate.getClassJarFile().getAbsolutePath() : "";
		for (Library existing : libraries) {
			if (existing == null) continue;
			if (existing.getName() != null && existing.getName().equals(candidate.getName())) {
				return true;
			}
			String existingJar = existing.getClassJarFile() != null
			? existing.getClassJarFile().getAbsolutePath() : "";
			if (!candidateJar.isEmpty() && candidateJar.equals(existingJar)) {
				return true;
			}
		}
		return false;
	}

	/** Build log me har library ka jar/res dikhata hai, taaki missing lib turant pata chale. */
	private void logLibraries(Project project, String tag) {
		if (project == null || project.getLogger() == null) return;
		List<Library> libs = project.getLibraries();
		if (libs == null) return;

		int usable = 0;
		for (Library lib : libs) {
			if (lib == null) continue;
			File jar = lib.getClassJarFile();
			boolean jarOk = jar != null && jar.exists();
			if (jarOk) usable++;
			project.getLogger().d(tag, "LIB " + lib.getName()
			+ " | jar=" + (jar != null ? jar.getAbsolutePath() : "null")
			+ " (" + (jarOk ? "OK" : "MISSING") + ")"
			+ " | res=" + (lib.getResourcesFile() != null ? lib.getResourcesFile().getAbsolutePath() : "null"));
			if (!jarOk) {
				project.getLogger().w(tag, "Library \"" + lib.getName()
				+ "\" me classes.jar nahi mila - ye compile classpath me nahi jayegi.");
			}
		}
		project.getLogger().d(tag, "Libraries with usable classes.jar: " + usable + "/" + libs.size());
	}

	public void generateProjectSource() throws Exception {
		publishProgress("Generating source code...");
		
		Context context = mContext.get();
		if (context == null) {
			throw new Exception("Context is null");
		}
		
		Complex complex = new Complex();
		complex.setId(sc_id);
		
		AndroidManifestGenerator freshManifest = new AndroidManifestGenerator();
		freshManifest.load(context, sc_id);
		String freshPackageName = freshManifest.getPackageName();
		complex.setPkgName(freshPackageName != null && !freshPackageName.trim().isEmpty()
		? freshPackageName
		: project.getPackageName());
		
		ProjectBuilder builder = new ProjectBuilder(
		context,
		complex,
		FileUtil.getExternalStorageDir(),
		sc_id
		);
		builder.setContext(context);
		builder.buildProject();
		
		project.getLogger().d("ProjectBuilder", "Source code generated successfully");
		
		// ========== FIREBASE: libs + google-services.json + firebase_config.xml ==========
		// Progress stays "Generating source code..." so UI does not look stuck on another step.
		publishProgress("Generating source code...");
		try {
			FirebaseBuildSupport.setupIfEnabled(
			project,
			sc_id,
			new FirebaseBuildSupport.Progress() {
				@Override
				public void onProgress(String message) {
					publishProgress("Generating source code...");
				}
			}
			);
			
			AdMobBuildSupport.setupIfEnabled(project, sc_id,
			new AdMobBuildSupport.Progress() {
				@Override
				public void onProgress(String message) {
					publishProgress("Generating source code...");
				}
			});
			GoogleMapBuildSupport.setupIfEnabled(project, sc_id,
			new GoogleMapBuildSupport.Progress() {
				@Override
				public void onProgress(String message) {
					publishProgress("Generating source code...");
				}
			});
			
			// secrets.xml: google_play_services_version, firebase ids, google_maps_key
			GoogleSecretsSupport.writeIfNeeded(project, sc_id);
		} catch (Throwable fbEx) {
			project.getLogger().e("CompilerAsyncTask",
			"Firebase setup error (build continues): " + fbEx.getMessage());
		}
		
		publishProgress("Generating source code...");
		// ========== END FIREBASE ==========
        
        
	}
	
}
