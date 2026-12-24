package com.nexusteam.blacklogics.compiler;

import com.nexusteam.blacklogics.compiler.exception.CompilerException;
import com.nexusteam.blacklogics.utils.FileUtil;
import com.nexusteam.blacklogics.builder.util.Decompress;
import com.nexusteam.blacklogics.builder.model.Project;
import com.nexusteam.blacklogics.builder.model.Library;
import com.nexusteam.blacklogics.builder.ApplicationLoader;
import org.eclipse.jdt.internal.compiler.batch.Main;
import android.util.Log;
import java.io.File;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.util.List;
import java.util.ArrayList;

public class ECJCompiler extends Compiler {
	private static final String TAG = "ECJ";
	// 1.7 cannot compile lambdas, and core-lambda-stubs.jar is on the classpath below,
	// so the default must be 1.8. Build Settings still overrides this.
	private static final String DEFAULT_JAVA_VERSION = "1.8";
	private Project mProject;

	public ECJCompiler(Project project) {
		mProject = project;
	}

	@Override
	public void prepare() {
	}

	@Override
	public void run() throws CompilerException {
		onProgressUpdate("Compiling java files...");
		mProject.getLogger().d(TAG, "Running...");

		CompilerOutputStream errorOutputStream = new CompilerOutputStream(new StringBuffer());
		PrintWriter errWriter = new PrintWriter(errorOutputStream);

		CompilerOutputStream outputStream = new CompilerOutputStream(new StringBuffer());
		PrintWriter outWriter = new PrintWriter(outputStream);

		ArrayList<String> args = new ArrayList<>();

		String sourceTarget = DEFAULT_JAVA_VERSION;
		try {
			if (mProject.getBuildSettings() != null) {
				String v = mProject.getBuildSettings().getJavaVersion();
				if (v != null && !v.trim().isEmpty()) {
					sourceTarget = v.trim();
				}
			}
			mProject.getLogger().d(TAG, "Java version from build settings -> -source/-target " + sourceTarget);
		} catch (Throwable t) {
			mProject.getLogger().w(TAG, "Could not read Java version, defaulting to " + DEFAULT_JAVA_VERSION + ": " + t.getMessage());
		}

		args.add("-source");
		args.add(sourceTarget);

		args.add("-target");
		args.add(sourceTarget);

		args.add("-proc:none");
		args.add("-nowarn");


		args.add("-d");
		File file = new File(mProject.getOutputFile() + "/bin/classes/");
		file.mkdirs();
		args.add(file.getAbsolutePath());

		args.add("-cp");
		StringBuilder libraryString = new StringBuilder();
		libraryString.append(getAndroidJarFile().getAbsolutePath()).append(":");
		int classpathLibCount = 0;
		int classpathLibMissing = 0;
		for (Library library : mProject.getLibraries()) {
			File classFile = library.getClassJarFile();
			if (classFile != null && classFile.exists()) {
				libraryString.append(classFile.getAbsolutePath()).append(":");
				classpathLibCount++;
			} else {
				classpathLibMissing++;
				// Pehle ye chup-chaap skip hota tha aur baad me "cannot find symbol"
				// aata tha. Ab build log me naam ke saath dikhta hai.
				mProject.getLogger().e(TAG, "Library classes.jar missing, -cp me nahi jayegi: "
					+ library.getName() + " -> "
					+ (classFile != null ? classFile.getAbsolutePath() : "null"));
			}
		}
		// Build Settings ka "Classpath" text field - user ke apne jars/dirs.
		// (BuildSettingsActivity ke do edit text me se doosra.)
		int configuredCount = 0;
		for (File entry : getConfiguredClasspathEntries()) {
			libraryString.append(entry.getAbsolutePath()).append(":");
			configuredCount++;
		}
		if (configuredCount > 0) {
			mProject.getLogger().d(TAG, "Build Settings classpath entries added to -cp: "
					+ configuredCount);
		}

		libraryString.append(getLambdaFactoryFile().getAbsolutePath());
		args.add(libraryString.toString());
		// Real android.util.Log: this line alone tells whether the Firebase jars reached ECJ.
		Log.d(TAG, "ECJ -cp libraries: " + classpathLibCount
				+ " (missing: " + classpathLibMissing + ")"
				+ ", build-settings entries: " + configuredCount);

		// Collect sources and source roots first, so an empty file list is reported
		// clearly instead of surfacing as "no error details" from ECJ.
		ArrayList<File> sources = new ArrayList<>();
		ArrayList<File> sourceRoots = new ArrayList<>();
		for (File javaDir : mProject.getJavaFiles()) {
			if (javaDir == null) {
				continue;
			}
			if (javaDir.exists() && javaDir.isDirectory()) {
				sourceRoots.add(javaDir);
				sources.addAll(getJavaFiles(javaDir));
			} else {
				mProject.getLogger().w(TAG, "Java source dir missing, skipped: " + javaDir.getAbsolutePath());
			}
		}

		File genDir = new File(mProject.getOutputFile() + "/gen");
		if (genDir.exists() && genDir.isDirectory()) {
			sourceRoots.add(genDir);
			sources.addAll(getJavaFiles(genDir));
		} else {
			mProject.getLogger().w(TAG, "gen dir missing, skipped: " + genDir.getAbsolutePath());
		}

		// Duplicate sources hata do: java dir aur gen dir overlap kar sakte hain (ya ek hi dir do
		// baar list me aa sakti hai). Warna ECJ deta hai:
		//   "File .../BlackApplication.java is specified more than once"
		sourceRoots = dedupeFiles(sourceRoots);
		sources = dedupeFiles(sources);
		sources = dedupeByPackagePath(sources, genDir);

		if (sources.isEmpty()) {
			throw new CompilerException("ECJ: no .java source files found, so there is nothing to compile.\n"
					+ "Source roots checked: " + describeFiles(sourceRoots));
		}

		File classesDir = new File(mProject.getOutputFile() + "/bin/classes/");

		// ---- Incremental: java sources / R.java / classpath same ho to ECJ skip ----
		boolean incremental = IncrementalBuild.isEnabled(mProject);
		String javaSignature = null;
		if (incremental) {
			javaSignature = IncrementalBuild.signatureOf(sources,
					sourceTarget,
					libraryString.toString(),
					IncrementalBuild.describeCheap(getAndroidJarFile()));

			if (IncrementalBuild.isUpToDate(mProject, "ecj", javaSignature, classesDir)) {
				mProject.getLogger().d(TAG, "Incremental: java unchanged (" + sources.size()
						+ " file(s)), ECJ skipped");
				onProgressUpdate("Java unchanged, skipped");
				return;
			}

			// Koi source file delete hui ho to uska purana .class bach jaata hai aur
			// galti se dex/APK me chala jaata hai. Aise case me classes dir saaf karo.
			if (IncrementalBuild.pathSetChanged(mProject, "ecj", sources)) {
				mProject.getLogger().d(TAG, "Incremental: source list badli, bin/classes saaf ki ja rahi hai");
				IncrementalBuild.deleteRecursive(classesDir);
			}
		}

		// ---- Incremental: library R.java (androidx.appcompat.R ...) ek baar compile, phir cache ----
		// Saari AndroidX libraries ki R.java me hazaaron fields hote hain aur wo har build me
		// compile hoti thi. Agar wo files same hain aur unki .class bin/classes me maujood hain
		// to inhe source list se hata kar bin/classes ko -cp me daal dete hain.
		List<File> compileSources = sources;
		List<File> libRFiles = new ArrayList<File>();
		String libRSignature = null;
		if (incremental) {
			try {
				String genPrefix = genDir.getCanonicalPath() + File.separator;
				String pkg = mProject.getPackageName();
				String appPkgPath = (pkg != null && !pkg.trim().isEmpty())
						? pkg.trim().replace('.', '/') + "/" : "\u0000";
				boolean allClassesPresent = true;
				for (File f : sources) {
					String path = f.getCanonicalPath();
					if (!path.startsWith(genPrefix) || !f.getName().equals("R.java")) {
						continue;
					}
					String rel = path.substring(genPrefix.length()).replace(File.separatorChar, '/');
					if (rel.startsWith(appPkgPath)) {
						continue;
					}
					libRFiles.add(f);
					File cls = new File(classesDir, rel.substring(0, rel.length() - 5) + ".class");
					if (!cls.isFile()) {
						allClassesPresent = false;
					}
				}
				if (!libRFiles.isEmpty()) {
					libRSignature = IncrementalBuild.signatureOf(libRFiles, sourceTarget,
							IncrementalBuild.describeCheap(getAndroidJarFile()));
					if (allClassesPresent && IncrementalBuild.isUpToDate(mProject, "ecj_libr", libRSignature)) {
						compileSources = new ArrayList<File>(sources);
						compileSources.removeAll(libRFiles);
						int cpIdx = args.indexOf("-cp");
						if (cpIdx >= 0 && cpIdx + 1 < args.size()) {
							args.set(cpIdx + 1, args.get(cpIdx + 1) + ":" + classesDir.getAbsolutePath());
						}
						mProject.getLogger().d(TAG, "Incremental: " + libRFiles.size()
								+ " library R.java cached, skipped");
					}
				}
			} catch (Throwable t) {
				compileSources = sources;
				libRSignature = null;
				mProject.getLogger().w(TAG, "Library R cache check failed, full compile: " + t.getMessage());
			}
		}

		args.add("-sourcepath");
		StringBuilder sourcePath = new StringBuilder();
		for (File root : sourceRoots) {
			if (sourcePath.length() > 0) {
				sourcePath.append(":");
			}
			sourcePath.append(root.getAbsolutePath());
		}
		args.add(sourcePath.toString());

		for (File javaFile : compileSources) {
			args.add(javaFile.getAbsolutePath());
		}

		mProject.getLogger().d(TAG, "Compiling " + compileSources.size() + "/" + sources.size() + " java files with -source/-target " + sourceTarget);

		Main main = new Main(outWriter, errWriter, false, null, null);
		boolean compileSucceeded = false;
		Throwable thrown = null;
		try {
			compileSucceeded = main.compile(args.toArray(new String[0]));
		} catch (Throwable e) {
			thrown = e;
		}

		// ECJ writes its diagnostics through these writers. Flush them before reading
		// the buffers, and never clear a buffer here - the messages are the only record
		// of what went wrong.
		outWriter.flush();
		errWriter.flush();

		if (thrown != null) {
			throw new CompilerException(buildFailureMessage("ECJ threw an exception: " + thrown,
					outputStream, errorOutputStream, sources, args, main.globalErrorsCount));
		}

		if (main.globalErrorsCount > 0 || !compileSucceeded) {
			throw new CompilerException(buildFailureMessage(
					"ECJ reported " + main.globalErrorsCount + " error(s), compile() returned " + compileSucceeded,
					outputStream, errorOutputStream, sources, args, main.globalErrorsCount));
		}

		File[] classFiles = classesDir.listFiles();
		if (classFiles == null || classFiles.length == 0) {
			throw new CompilerException("ECJ reported success but bin/classes is empty - "
					+ "likely no Java source files were found or all were skipped. "
					+ "Compiled " + sources.size() + " file(s) from: " + describeFiles(sourceRoots));
		}

		if (incremental) {
			IncrementalBuild.markUpToDate(mProject, "ecj", javaSignature);
			IncrementalBuild.recordPathSet(mProject, "ecj", sources);
			if (libRSignature != null) {
				IncrementalBuild.markUpToDate(mProject, "ecj_libr", libRSignature);
			}
		}

		mProject.getLogger().d(TAG, "Compilation successful, " + classFiles.length + " entries in bin/classes");
	}

	private String buildFailureMessage(String reason, CompilerOutputStream out,
			CompilerOutputStream err, List<File> sources, List<String> args, int errorCount) {
		String outText = out.getContents().trim();
		String errText = err.getContents().trim();

		StringBuilder sb = new StringBuilder();
		sb.append("Java compilation failed.\n");
		sb.append(reason).append("\n");
		sb.append("Source files: ").append(sources.size()).append("\n");

		if (!errText.isEmpty()) {
			sb.append("\n--- compiler errors ---\n").append(errText).append("\n");
		}
		if (!outText.isEmpty()) {
			sb.append("\n--- compiler output ---\n").append(outText).append("\n");
		}
		if (errText.isEmpty() && outText.isEmpty()) {
			sb.append("\nECJ printed no diagnostics at all (errors counted: ").append(errorCount).append(").\n");
			sb.append("Command line was:\n").append(joinArgs(args)).append("\n");
			sb.append("Check that the files above exist, that android.jar and the library jars in -cp exist, "
					+ "and that the source/target level is supported by the bundled ECJ.\n");
		}

		String combined = errText + "\n" + outText;
		if (combined.contains("no longer supported")) {
			sb.append("\nHint: the bundled ECJ no longer supports this -source/-target level. "
					+ "Set the Java version in Build Settings to 1.8 or higher.\n");
		}

		return sb.toString();
	}

	private String joinArgs(List<String> args) {
		StringBuilder sb = new StringBuilder();
		for (String arg : args) {
			if (sb.length() > 0) {
				sb.append(" ");
			}
			sb.append(arg);
		}
		return sb.toString();
	}

	private String describeFiles(List<File> files) {
		StringBuilder sb = new StringBuilder();
		for (File f : files) {
			if (sb.length() > 0) {
				sb.append(", ");
			}
			sb.append(f.getAbsolutePath());
		}
		return sb.length() == 0 ? "(none)" : sb.toString();
	}

	private File getLambdaFactoryFile() {
		File check = new File(ApplicationLoader.applicationContext.getFilesDir() + "/temp/core-lambda-stubs.jar");
		if (check.exists()) {
			return check;
		}

		Decompress.unzipFromAssets(ApplicationLoader.applicationContext, "core-lambda-stubs.zip", check.getParentFile().getAbsolutePath());

		return check;
	}

	/**
	 * Same class do jagah se aa raha ho (jaise project ka java dir aur files/java dir) to pehla
	 * rakhta hai. ECJ isi case me deta hai: "File X is specified more than once".
	 *
	 * Key:
	 *  - "/java/" ke baad ka rasta (package + file name), ya
	 *  - gen/ ke andar ho to gen/ ke relative rasta (androidx/appcompat/R.java ...).
	 *
	 * FIX: pehle gen/ ki files ka key sirf file ka naam ("R.java") tha, isliye app ki R.java ke
	 * baad baaki saari library R.java (androidx.appcompat.R, material.R ...) "duplicate" maan kar
	 * hata di jaati thi. Nateeja: bin/classes me androidx/appcompat/R$drawable.class nahi banti aur
	 * app runtime pe ClassNotFoundException: androidx.appcompat.R$drawable deta tha.
	 */
	private ArrayList<File> dedupeByPackagePath(List<File> in, File genDir) {
		ArrayList<File> out = new ArrayList<>();
		if (in == null) return out;
		String genPrefix = null;
		if (genDir != null) {
			try {
				genPrefix = genDir.getCanonicalPath() + File.separator;
			} catch (Throwable t) {
				genPrefix = genDir.getAbsolutePath() + File.separator;
			}
		}
		java.util.HashMap<String, File> seen = new java.util.HashMap<>();
		for (File f : in) {
			if (f == null) continue;
			String path;
			try {
				path = f.getCanonicalPath();
			} catch (Throwable t) {
				path = f.getAbsolutePath();
			}
			String key;
			int idx = path.indexOf("/java/");
			if (idx >= 0) {
				key = path.substring(idx + 6);
			} else if (genPrefix != null && path.startsWith(genPrefix)) {
				key = "gen:" + path.substring(genPrefix.length());
			} else {
				// Pehchaan nahi hui: poora path hi key (kabhi galti se duplicate nahi banega).
				key = path;
			}
			File first = seen.get(key);
			if (first == null) {
				seen.put(key, f);
				out.add(f);
			} else {
				if (mProject != null && mProject.getLogger() != null) {
					mProject.getLogger().w(TAG, "Duplicate source skipped: " + path
							+ " (already have " + first.getAbsolutePath() + ")");
				}
			}
		}
		return out;
	}

	/** Canonical path ke hisaab se duplicates hataata hai (order wahi rehta hai). */
	private static ArrayList<File> dedupeFiles(List<File> in) {
		ArrayList<File> out = new ArrayList<>();
		if (in == null) return out;
		java.util.HashSet<String> seen = new java.util.HashSet<>();
		for (File f : in) {
			if (f == null) continue;
			String key;
			try {
				key = f.getCanonicalPath();
			} catch (Throwable t) {
				key = f.getAbsolutePath();
			}
			if (seen.add(key)) {
				out.add(f);
			}
		}
		return out;
	}

	private List<File> getJavaFiles(File dir) {
		List<File> files = new ArrayList<>();
		File[] childs = dir.listFiles();
		if (childs != null) {
			for (File child : childs) {
				if (child.isDirectory()) {
					files.addAll(getJavaFiles(child));
					continue;
				}
				if (child.getName().endsWith(".java")) {
					files.add(child);
				}
			}
		}
		return files;
	}

	private class CompilerOutputStream extends OutputStream {
		private final StringBuffer buffer;
		private int loggedLength = 0;

		CompilerOutputStream(StringBuffer buffer) {
			this.buffer = buffer;
		}

		@Override
		public synchronized void write(int b) {
			buffer.append((char) b);
		}

		@Override
		public synchronized void flush() {
			// Log only what is new; keep everything so the failure message can report it.
			if (buffer.length() > loggedLength) {
				mProject.getLogger().d(TAG, buffer.substring(loggedLength));
				loggedLength = buffer.length();
			}
		}

		@Override
		public synchronized void close() {
			flush();
		}

		synchronized String getContents() {
			return buffer.toString();
		}
	}
}
