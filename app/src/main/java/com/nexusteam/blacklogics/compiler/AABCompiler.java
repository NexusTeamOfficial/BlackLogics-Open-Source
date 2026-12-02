package com.nexusteam.blacklogics.compiler;

import android.os.Build;

import com.nexusteam.blacklogics.builder.ApplicationLoader;
import com.nexusteam.blacklogics.utils.FileUtil;
import com.nexusteam.blacklogics.apksigner.AABSigner;
import com.nexusteam.blacklogics.builder.model.Library;
import com.nexusteam.blacklogics.builder.model.Project;
import com.nexusteam.sdk.project.aab.AABHandler;
import com.nexusteam.sdk.project.keystore.ProjectKeystoreHandler;
import com.nexusteam.blacklogics.compiler.exception.CompilerException;

import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

/**
 * AAB builder.
 *
 * Debug log (crash ke baad bhi bachta hai, har line disk pe flush hoti hai):
 *   <project output>/bin/aab/aab_debug.log
 *
 * Zaroori: AAPT2Compiler ko "generated.proto.res" banana hoga (--proto-format link pass).
 */
public class AABCompiler extends Compiler {

	private static final String TAG = "AAB";
	private static final String BUNDLETOOL_ASSET = "bundletool.jar";
	private static final String PROTO_RES_NAME = "generated.proto.res";
	private static final String BUNDLETOOL_MAIN =
	"com.android.tools.build.bundletool.BundleToolMain";

	private final Project mProject;
	private File binDir;
	private File aabOutDir;
	private File baseZip;
	private File finalAab;
	private File debugLog;
	private List<File> dexFiles;

	public AABCompiler(Project project) {
		this.mProject = project;
		setProject(project);
	}

	public void setDexFiles(List<File> dexFiles) {
		this.dexFiles = dexFiles;
	}

	public File getAabFile() {
		return finalAab;
	}

	// ============================================================
	// LOGGING (logger + file, file har line pe flush/close hoti hai)
	// ============================================================

	private void log(String msg) {
		try {
			mProject.getLogger().d(TAG, msg);
		} catch (Throwable ignored) {
		}
		writeToFile("D " + msg);
	}

	private void logE(String msg) {
		try {
			mProject.getLogger().e(TAG, msg);
		} catch (Throwable ignored) {
		}
		writeToFile("E " + msg);
	}

	private void logW(String msg) {
		try {
			mProject.getLogger().w(TAG, msg);
		} catch (Throwable ignored) {
		}
		writeToFile("W " + msg);
	}

	private void logThrowable(String label, Throwable t) {
		StringWriter sw = new StringWriter();
		t.printStackTrace(new PrintWriter(sw));
		logE(label + ": " + t.getClass().getName() + ": " + t.getMessage() + "\n" + sw.toString());
	}

	private synchronized void writeToFile(String line) {
		if (debugLog == null) return;
		FileWriter fw = null;
		try {
			String time = new SimpleDateFormat("HH:mm:ss.SSS", Locale.US).format(new Date());
			fw = new FileWriter(debugLog, true);
			fw.write(time + " " + line + "\n");
			fw.flush();
		} catch (Throwable ignored) {
		} finally {
			if (fw != null) {
				try {
					fw.close();
				} catch (Throwable ignored) {
				}
			}
		}
	}

	private void logZipEntries(String label, File zip, int max) {
		ZipFile zf = null;
		try {
			zf = new ZipFile(zip);
			log(label + " -> " + zip.getName() + " (" + zip.length() + " bytes, "
			+ zf.size() + " entries)");
			Enumeration<? extends ZipEntry> en = zf.entries();
			int i = 0;
			while (en.hasMoreElements()) {
				ZipEntry e = en.nextElement();
				if (i < max) {
					log("   [" + i + "] " + e.getName() + " (" + e.getSize() + ")");
				}
				i++;
			}
			if (i > max) {
				log("   ... +" + (i - max) + " more entries");
			}
		} catch (Throwable t) {
			logThrowable("Cannot list zip " + zip.getAbsolutePath(), t);
		} finally {
			if (zf != null) {
				try {
					zf.close();
				} catch (Throwable ignored) {
				}
			}
		}
	}

	private boolean zipHas(File zip, String entryName) {
		ZipFile zf = null;
		try {
			zf = new ZipFile(zip);
			return zf.getEntry(entryName) != null;
		} catch (Throwable t) {
			return false;
		} finally {
			if (zf != null) {
				try {
					zf.close();
				} catch (Throwable ignored) {
				}
			}
		}
	}

	// ============================================================
	// PREPARE
	// ============================================================

	@Override
	public void prepare() throws CompilerException, IOException {
		onProgressUpdate("AAB > Preparing...");

		binDir = new File(mProject.getOutputFile(), "bin");
		if (!binDir.exists() && !binDir.mkdirs()) {
			throw new CompilerException("Cannot create bin dir");
		}

		aabOutDir = new File(binDir, "aab");
		FileUtil.makeDir(aabOutDir.getAbsolutePath());

		File[] old = aabOutDir.listFiles();
		if (old != null) {
			for (int i = 0; i < old.length; i++) {
				if (old[i].isFile()) {
					old[i].delete();
				}
			}
		}

		// log file cleanup ke BAAD banti hai
		debugLog = new File(aabOutDir, "aab_debug.log");

		log("===== AAB PREPARE =====");
		log("Android SDK_INT=" + Build.VERSION.SDK_INT + " device=" + Build.MANUFACTURER
		+ " " + Build.MODEL + " abi=" + Build.CPU_ABI);
		Runtime rt = Runtime.getRuntime();
		log("Heap: max=" + (rt.maxMemory() / 1048576) + "MB total=" + (rt.totalMemory() / 1048576)
		+ "MB free=" + (rt.freeMemory() / 1048576) + "MB");
		log("Project: " + mProject.getProjectName() + " id=" + mProject.getId());
		log("binDir=" + binDir.getAbsolutePath());

		baseZip = new File(aabOutDir, "base.zip");
		finalAab = new File(aabOutDir, mProject.getProjectName() + ".aab");

		File jar = getBundletoolJar();
		log("bundletool.jar=" + jar.getAbsolutePath() + " size=" + jar.length());

		File protoRes = new File(binDir, PROTO_RES_NAME);
		if (!protoRes.exists() || protoRes.length() == 0) {
			throw new CompilerException(PROTO_RES_NAME + " missing. "
			+ "AAPT2Compiler ko '--proto-format' wala second link pass chalana hoga.");
		}
		log(PROTO_RES_NAME + " size=" + protoRes.length());

		if (dexFiles == null || dexFiles.isEmpty()) {
			log("dexFiles not set, scanning bin/dex");
			File dexDir = new File(binDir, "dex");
			dexFiles = new ArrayList<File>();
			if (dexDir.exists()) {
				File[] arr = dexDir.listFiles();
				if (arr != null) {
					for (int i = 0; i < arr.length; i++) {
						if (arr[i].getName().endsWith(".dex")) {
							dexFiles.add(arr[i]);
						}
					}
				}
			}
		}

		if (dexFiles == null || dexFiles.isEmpty()) {
			throw new CompilerException("No DEX files found for AAB");
		}

		for (int i = 0; i < dexFiles.size(); i++) {
			log("DEX[" + i + "] " + dexFiles.get(i).getAbsolutePath()
			+ " (" + dexFiles.get(i).length() + ")");
		}
	}

	// ============================================================
	// RUN
	// ============================================================

	@Override
	public void run() throws CompilerException, IOException {
		try {
			runInternal();
		} catch (Throwable t) {
			logThrowable("AAB run() FAILED", t);
			String where = (debugLog != null) ? debugLog.getAbsolutePath() : "n/a";
			if (t instanceof CompilerException) {
				throw new CompilerException(t.getMessage() + "\n[AAB log: " + where + "]");
			}
			if (t instanceof IOException) {
				throw (IOException) t;
			}
			throw new CompilerException(t.getClass().getName() + ": " + t.getMessage()
			+ "\n[AAB log: " + where + "]");
		}
	}

	private void runInternal() throws CompilerException, IOException {
		log("===== AAB RUN =====");

		onProgressUpdate("AAB > Building base module...");
		createBaseModuleZip();

		onProgressUpdate("AAB > Running bundletool...");
		runBundletool();

		if (!finalAab.exists() || finalAab.length() < 1000) {
			throw new CompilerException("AAB not generated: " + finalAab.getAbsolutePath());
		}

		log("AAB created: " + finalAab.getAbsolutePath() + " (" + finalAab.length() + " bytes)");

		// ===== SIGN =====
		boolean strictSigning = false;
		try {
			AABHandler handler = new AABHandler(mProject.getId());
			if (handler.isSignAab()) {
				ProjectKeystoreHandler ksHandler = new ProjectKeystoreHandler(mProject.getId());
				// project keystore chuna hai to signing fail hone pe build fail karo
				// (galat/test key se signed AAB chupchap Play Store tak na pahunche)
				strictSigning = ksHandler.isUseProjectKeystore();

				onProgressUpdate("AAB > Signing...");
				log("Signing AAB... (project keystore: " + strictSigning + ")");
				File signed = new File(aabOutDir, mProject.getProjectName() + "-signed.aab");

				AABSigner signer = new AABSigner(
				mProject,
				finalAab.getAbsolutePath(),
				signed.getAbsolutePath(),
				AABSigner.Mode.AUTO
				);
				signer.sign();
				log("Signed with: " + signer.getSignerInfo());

				if (signed.exists() && signed.length() > 1000) {
					finalAab.delete();
					signed.renameTo(finalAab);
					log("AAB signed successfully (" + finalAab.length() + " bytes)");
				} else {
					throw new CompilerException("Signer ran but signed file missing/too small");
				}
			} else {
				log("AAB signing skipped (disabled)");
			}
		} catch (Throwable t) {
			logThrowable("AAB signing failed", t);
			if (strictSigning) {
				throw new CompilerException("AAB signing failed with project keystore: "
				+ t.getMessage());
			}
			logW("Signing failed, unsigned AAB rakha");
		}

		onProgressUpdate("AAB > Complete");
		log("===== AAB DONE =====");
	}

	// ============================================================
	// base.zip  (bundletool base module layout)
	//   manifest/AndroidManifest.xml
	//   resources.pb
	//   res/...
	//   assets/...
	//   dex/classes.dex, classes2.dex ...
	//   lib/<abi>/*.so
	// ============================================================

	private void createBaseModuleZip() throws CompilerException, IOException {
		File protoRes = new File(binDir, PROTO_RES_NAME);

		// sanity check: proto format hai ya nahi
		if (!zipHas(protoRes, "resources.pb")) {
			logZipEntries("BAD proto res", protoRes, 40);
			throw new CompilerException(PROTO_RES_NAME + " me resources.pb nahi mila. "
			+ "AAPT2 link me --proto-format use nahi hua.");
		}

		Set<String> added = new HashSet<String>();
		ZipOutputStream zos = new ZipOutputStream(
		new BufferedOutputStream(new FileOutputStream(baseZip)));
		int fromRes = 0;
		int fromAssets = 0;
		int fromLibs = 0;

		try {
			// 1) AAPT2 proto output
			ZipFile zf = new ZipFile(protoRes);
			try {
				Enumeration<? extends ZipEntry> en = zf.entries();
				while (en.hasMoreElements()) {
					ZipEntry e = en.nextElement();
					String name = e.getName();
					if (e.isDirectory() || name.startsWith("META-INF/")) continue;
					if (name.equals("AndroidManifest.xml")) {
						name = "manifest/AndroidManifest.xml";
					}
					InputStream is = zf.getInputStream(e);
					try {
						if (putEntry(zos, added, name, is)) fromRes++;
					} finally {
						is.close();
					}
				}
			} finally {
				zf.close();
			}

			// 2) dex  -> dex/
			for (int i = 0; i < dexFiles.size(); i++) {
				File f = dexFiles.get(i);
				FileInputStream in = new FileInputStream(f);
				try {
					putEntry(zos, added, "dex/" + f.getName(), in);
				} finally {
					in.close();
				}
			}

			// 3) assets (AAPT2 -A se already aaye ho to duplicate skip ho jata hai)
			File assetsDir = mProject.getAssetsFile();
			if (assetsDir != null && assetsDir.exists() && assetsDir.isDirectory()) {
				List<File> all = new ArrayList<File>();
				collectFiles(assetsDir, all);
				String base = assetsDir.getAbsolutePath();
				for (int i = 0; i < all.size(); i++) {
					File f = all.get(i);
					String rel = f.getAbsolutePath().substring(base.length() + 1).replace('\\', '/');
					FileInputStream in = new FileInputStream(f);
					try {
						if (putEntry(zos, added, "assets/" + rel, in)) fromAssets++;
					} finally {
						in.close();
					}
				}
			}

			// 4) native libs
			List<Library> libs = mProject.getLibraries();
			if (libs != null) {
				for (int i = 0; i < libs.size(); i++) {
					File libDir = new File(libs.get(i).getPath(), "lib");
					if (!libDir.exists() || !libDir.isDirectory()) continue;
					List<File> all = new ArrayList<File>();
					collectFiles(libDir, all);
					String base = libDir.getAbsolutePath();
					for (int j = 0; j < all.size(); j++) {
						File f = all.get(j);
						String rel = f.getAbsolutePath().substring(base.length() + 1)
						.replace('\\', '/');
						FileInputStream in = new FileInputStream(f);
						try {
							if (putEntry(zos, added, "lib/" + rel, in)) fromLibs++;
						} finally {
							in.close();
						}
					}
				}
			}
		} finally {
			zos.close();
		}

		log("base.zip built: " + baseZip.length() + " bytes | res=" + fromRes
		+ " assets(extra)=" + fromAssets + " libs=" + fromLibs);
		logZipEntries("base.zip", baseZip, 60);

		// bundletool ke liye minimum zaroori entries
		if (!zipHas(baseZip, "manifest/AndroidManifest.xml")) {
			throw new CompilerException("base.zip me manifest/AndroidManifest.xml nahi hai");
		}
		if (!zipHas(baseZip, "resources.pb")) {
			throw new CompilerException("base.zip me resources.pb nahi hai");
		}
		if (!zipHas(baseZip, "dex/classes.dex")) {
			throw new CompilerException("base.zip me dex/classes.dex nahi hai "
			+ "(dex file ka naam classes.dex hona chahiye)");
		}
	}

	/** @return true agar entry add hui, false agar duplicate thi */
	private boolean putEntry(ZipOutputStream zos, Set<String> added, String name, InputStream in)
	throws IOException {
		if (!added.add(name)) {
			writeToFile("D   duplicate skipped: " + name);
			return false;
		}
		zos.putNextEntry(new ZipEntry(name));
		byte[] buf = new byte[8192];
		int n;
		while ((n = in.read(buf)) > 0) {
			zos.write(buf, 0, n);
		}
		zos.closeEntry();
		return true;
	}

	private void collectFiles(File dir, List<File> out) {
		File[] kids = dir.listFiles();
		if (kids == null) return;
		for (int i = 0; i < kids.length; i++) {
			if (kids[i].isDirectory()) {
				collectFiles(kids[i], out);
			} else {
				out.add(kids[i]);
			}
		}
	}

	// ============================================================
	// bundletool
	// ============================================================

	/** stdout/stderr ko original + buffer dono me bhejta hai */
	private static class TeeOutputStream extends OutputStream {
		private final OutputStream a;
		private final OutputStream b;

		TeeOutputStream(OutputStream a, OutputStream b) {
			this.a = a;
			this.b = b;
		}

		@Override
		public void write(int c) throws IOException {
			a.write(c);
			b.write(c);
		}

		@Override
		public void write(byte[] buf, int off, int len) throws IOException {
			a.write(buf, off, len);
			b.write(buf, off, len);
		}

		@Override
		public void flush() throws IOException {
			a.flush();
			b.flush();
		}
	}

	private void runBundletool() throws CompilerException, IOException {
		log("===== BUNDLETOOL =====");

		if (Build.VERSION.SDK_INT < 26) {
			throw new CompilerException("AAB build ke liye Android 8.0 (API 26)+ chahiye. "
			+ "Device API=" + Build.VERSION.SDK_INT);
		}

		File jar = getBundletoolJar();

		if (finalAab.exists()) {
			finalAab.delete();
		}

		String[] args = new String[] {
			"build-bundle",
			"--modules=" + baseZip.getAbsolutePath(),
			"--output=" + finalAab.getAbsolutePath(),
			"--overwrite"
		};
		log("args: " + java.util.Arrays.toString(args));

		// ---- jar ke andar ke dex ByteBuffers me ----
		ArrayList<ByteBuffer> dexList = new ArrayList<ByteBuffer>();
		ZipFile zip = new ZipFile(jar);
		try {
			Enumeration<? extends ZipEntry> entries = zip.entries();
			while (entries.hasMoreElements()) {
				ZipEntry e = entries.nextElement();
				String name = e.getName();
				if (name.endsWith(".dex") && !e.isDirectory()) {
					InputStream is = zip.getInputStream(e);
					ByteArrayOutputStream bos = new ByteArrayOutputStream();
					byte[] buf = new byte[8192];
					int n;
					while ((n = is.read(buf)) > 0) {
						bos.write(buf, 0, n);
					}
					is.close();
					byte[] bytes = bos.toByteArray();
					dexList.add(ByteBuffer.wrap(bytes));
					log("Loaded dex from jar: " + name + " (" + bytes.length + ")");
				}
			}
		} finally {
			zip.close();
		}

		if (dexList.isEmpty()) {
			logZipEntries("bundletool.jar contents", jar, 30);
			throw new CompilerException("bundletool.jar ke andar .dex nahi mili. "
			+ "assets/bundletool.jar DEX-converted (d8) hona chahiye, normal jar nahi.");
		}

		// ---- System.exit() pakadne ka setup ----
		final ByteArrayOutputStream captured = new ByteArrayOutputStream();
		final PrintStream origOut = System.out;
		final PrintStream origErr = System.err;

		Thread hook = new Thread() {
			@Override
			public void run() {
				writeToFile("!!! JVM SHUTDOWN while bundletool running -> kisi ne System.exit() "
				+ "call kiya (bundletool error pe aisa karta hai)");
				writeToFile("bundletool output (stdout+stderr) abhi tak:\n" + captured.toString());
				// exit() call karne wala thread hook ke wait me atka hota hai,
				// uska stack batata hai ki exit kisne bulaya
				try {
					for (java.util.Map.Entry<Thread, StackTraceElement[]> en
					: Thread.getAllStackTraces().entrySet()) {
						StringBuilder sb = new StringBuilder();
						sb.append("THREAD '").append(en.getKey().getName())
						.append("' state=").append(en.getKey().getState());
						StackTraceElement[] st = en.getValue();
						for (int i = 0; i < st.length && i < 40; i++) {
							sb.append("\n      at ").append(st[i]);
						}
						writeToFile(sb.toString());
					}
				} catch (Throwable ignored) {
				}
			}
		};

		// worker thread me uncaught exception ho to uska stack log karo, phir purana handler chalao
		final Thread.UncaughtExceptionHandler prevHandler =
		Thread.getDefaultUncaughtExceptionHandler();
		Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
			@Override
			public void uncaughtException(Thread t, Throwable e) {
				logThrowable("UNCAUGHT EXCEPTION in thread '" + t.getName() + "'", e);
				if (prevHandler != null) {
					prevHandler.uncaughtException(t, e);
				}
			}
		});

		boolean hookAdded = false;
		try {
			Runtime.getRuntime().addShutdownHook(hook);
			hookAdded = true;
		} catch (Throwable t) {
			logThrowable("Cannot add shutdown hook", t);
		}

		try {
			System.setOut(new PrintStream(new TeeOutputStream(captured, origOut), true));
			System.setErr(new PrintStream(new TeeOutputStream(captured, origErr), true));

			ByteBuffer[] buffers = dexList.toArray(new ByteBuffer[dexList.size()]);

			dalvik.system.InMemoryDexClassLoader loader =
			new dalvik.system.InMemoryDexClassLoader(buffers, getClass().getClassLoader());

			invokeBundletool(loader, args);

		} catch (Throwable t) {
			logThrowable("bundletool invoke failed (raw)", t);

			Throwable real = t;
			int guard = 0;
			while (real.getCause() != null && real.getCause() != real && guard < 8) {
				real = real.getCause();
				guard++;
			}
			logThrowable("bundletool root cause", real);

			throw new CompilerException("bundletool failed: " + real.getClass().getName()
			+ ": " + real.getMessage());
		} finally {
			System.setOut(origOut);
			System.setErr(origErr);
			Thread.setDefaultUncaughtExceptionHandler(prevHandler);
			if (hookAdded) {
				try {
					Runtime.getRuntime().removeShutdownHook(hook);
				} catch (Throwable ignored) {
				}
			}
			String out = captured.toString();
			if (out.length() > 0) {
				log("bundletool output:\n" + out);
			} else {
				log("bundletool output: (empty)");
			}
		}

		if (!finalAab.exists() || finalAab.length() < 1000) {
			throw new CompilerException("bundletool did not produce AAB: "
			+ finalAab.getAbsolutePath());
		}

		log("bundletool OK, AAB size=" + finalAab.length());
	}

	/**
	 * Pehle BuildBundleCommand ko seedha chalata hai (System.exit nahi hota).
	 * Agar bundletool ke classes/methods nahi mile to purane tareeke (main) pe fallback.
	 */
	private void invokeBundletool(ClassLoader loader, String[] args) throws Exception {
		Object command = null;
		Class<?> cmdClass = null;

		try {
			Class<?> flagParserC = loader.loadClass(
			"com.android.tools.build.bundletool.flags.FlagParser");
			Class<?> parsedFlagsC = loader.loadClass(
			"com.android.tools.build.bundletool.flags.ParsedFlags");
			cmdClass = loader.loadClass(
			"com.android.tools.build.bundletool.commands.BuildBundleCommand");

			Object parser = flagParserC.getDeclaredConstructor().newInstance();
			Method parse = flagParserC.getMethod("parse", String[].class);
			Object flags = parse.invoke(parser, (Object) args);
			log("FlagParser OK");

			Method fromFlags = null;
			Method[] all = cmdClass.getMethods();
			for (int i = 0; i < all.length; i++) {
				Method m = all[i];
				if (m.getName().equals("fromFlags")) {
					log("found " + m.toString());
					Class<?>[] pt = m.getParameterTypes();
					if (pt.length == 1 && pt[0].equals(parsedFlagsC)) {
						fromFlags = m;
					}
				}
			}

			if (fromFlags != null) {
				command = fromFlags.invoke(null, flags);
				log("BuildBundleCommand created");
			} else {
				logW("BuildBundleCommand.fromFlags(ParsedFlags) nahi mila");
			}
		} catch (java.lang.reflect.InvocationTargetException ite) {
			// asli bundletool error (jaise bad flags) - fallback nahi, upar bhej do
			throw ite;
		} catch (Throwable t) {
			logThrowable("Direct API setup failed, main() fallback use hoga", t);
			command = null;
		}

		if (command != null) {
			log(">>> BuildBundleCommand.execute()");
			Method execute = cmdClass.getMethod("execute");
			execute.invoke(command);
			log("<<< BuildBundleCommand.execute() returned normally");
			return;
		}

		// ---- fallback: main() (error/success pe System.exit kar sakta hai) ----
		Class<?> mainClass = loader.loadClass(BUNDLETOOL_MAIN);
		Method mainMethod = mainClass.getMethod("main", String[].class);
		log(">>> FALLBACK invoking BundleToolMain.main (System.exit ka risk)");
		mainMethod.invoke(null, (Object) args);
		log("<<< BundleToolMain.main returned normally");
	}

	/** assets/bundletool.jar ko filesDir/temp me extract karta hai (ek hi jagah, ek hi check) */
	private File getBundletoolJar() throws CompilerException, IOException {
		File dir = new File(ApplicationLoader.applicationContext.getFilesDir(), "temp");
		if (!dir.exists()) {
			dir.mkdirs();
		}

		File jar = new File(dir, "bundletool.jar");
		if (jar.exists() && jar.length() > 500000) {
			return jar;
		}

		try {
			if (jar.exists()) {
				jar.delete();
			}

			InputStream in = ApplicationLoader.applicationContext.getAssets().open(BUNDLETOOL_ASSET);
			FileOutputStream out = new FileOutputStream(jar);
			byte[] buf = new byte[8192];
			int n;
			while ((n = in.read(buf)) > 0) {
				out.write(buf, 0, n);
			}
			out.close();
			in.close();

			if (!jar.exists() || jar.length() < 100000) {
				throw new CompilerException("bundletool.jar extract failed (size="
				+ jar.length() + ")");
			}

			log("Extracted bundletool.jar (" + jar.length() + " bytes)");
			return jar;
		} catch (CompilerException ce) {
			throw ce;
		} catch (Exception e) {
			throw new CompilerException("Failed to extract bundletool.jar from assets. "
			+ "Put bundletool.jar in assets/\n" + e.getMessage());
		}
	}

}
