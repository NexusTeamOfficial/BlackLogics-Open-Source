package com.nexusteam.blacklogics.builder.model;

import com.nexusteam.blacklogics.utils.FileUtil;
import com.nexusteam.blacklogics.builder.util.Decompress;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

public class Library {
	
	private static final String TAG = "Library";
	
	private String mLibraryName;
	private File mPath;
	private File mManifestFile;
	private File mResFile;
	private File mClassJarFile;
	private File mAarFile;
	private File mExtractedDir;
	private File mDexFile;
	private String mPackageName;
	private File mAssetsFile;
	private File mPgRulesFile;
	
	private Pattern mPackagePattern = Pattern.compile("package\\s*=\\s*\"([^\"]+)\"");
	
	public Library(String path) {
		mPath = new File(path);
		mLibraryName = mPath.getName();
		mManifestFile = new File(mPath, "AndroidManifest.xml");
		mResFile = new File(mPath, "res");
		mClassJarFile = new File(mPath, "classes.jar");
		
		System.out.println("[" + TAG + "] Initializing library: " + mLibraryName + ", Path: " + mPath.getAbsolutePath());
		if (mResFile.exists()) {
			System.out.println("[" + TAG + "] Resource path exists: " + mResFile.getAbsolutePath());
		} else {
			System.out.println("[" + TAG + "] Resource path does not exist: " + mResFile.getAbsolutePath());
		}
		File classJar = getClassJarFile();
		if (classJar.exists()) {
			System.out.println("[" + TAG + "] Classes JAR exists: " + classJar.getAbsolutePath());
		} else {
			System.out.println("[" + TAG + "] Classes JAR missing: " + classJar.getAbsolutePath());
		}
	}
	
	public static List<Library> fromFile(File file) {
		List<Library> libraries = new ArrayList<>();
		
		if (file == null || !file.exists()) {
			System.out.println("[" + TAG + "] Directory does not exist: "
			+ (file != null ? file.getAbsolutePath() : "null"));
			return libraries;
		}
		
		File[] childs = file.listFiles();
		if (childs == null) {
			System.out.println("[" + TAG + "] No files found in directory: " + file.getAbsolutePath());
			return libraries;
		}
		
		for (File child : childs) {
			if (child == null) {
				continue;
			}
			
			if (child.isDirectory()) {
				File classesJar = new File(child, "classes.jar");
				File resDir = new File(child, "res");
				File manifest = new File(child, "AndroidManifest.xml");
				
				if (classesJar.exists() || resDir.exists() || manifest.exists()
				|| containsDex(child)) {
					libraries.add(new Library(child.getAbsolutePath()));
					System.out.println("[" + TAG + "] Added library: " + child.getName()
					+ ", classes.jar: " + classesJar.getAbsolutePath());
				} else {
					// Group folder (e.g. libs/firebase/<libs>) - go one level deeper.
					List<Library> nested = fromFile(child);
					if (!nested.isEmpty()) {
						libraries.addAll(nested);
					} else {
						System.out.println("[" + TAG + "] No classes.jar found in: " + child.getAbsolutePath());
					}
				}
				continue;
			}
			
			String lowerName = child.getName().toLowerCase();
			
			// Flat .jar (Firebase / AdMob often ship this way)
			if (lowerName.endsWith(".jar")
			&& !lowerName.contains("-sources")
			&& !lowerName.contains("-javadoc")) {
				File parent = child.getParentFile();
				Library lib = new Library(parent != null ? parent.getAbsolutePath() : child.getAbsolutePath());
				lib.setName(stripExtension(child.getName()));
				lib.setClassJarFile(child);
				libraries.add(lib);
				System.out.println("[" + TAG + "] Added flat jar library: " + child.getAbsolutePath());
				continue;
			}
			
			// .aar (AndroidX / Firebase / AdMob from Gradle cache)
			if (lowerName.endsWith(".aar")) {
				Library lib = fromPath(child.getAbsolutePath(), stripExtension(child.getName()));
				if (lib != null) {
					libraries.add(lib);
					System.out.println("[" + TAG + "] Added aar library: " + child.getAbsolutePath());
				}
				continue;
			}
			
			// Prebuilt .dex sitting next to other libs
			if (lowerName.endsWith(".dex")) {
				File parent = child.getParentFile();
				Library lib = new Library(parent != null ? parent.getAbsolutePath() : child.getAbsolutePath());
				lib.setName(stripExtension(child.getName()));
				lib.setDexFile(child);
				libraries.add(lib);
				System.out.println("[" + TAG + "] Added dex-only library: " + child.getAbsolutePath());
			}
		}
		
		if (libraries.isEmpty()) {
			System.out.println("[" + TAG + "] No valid libraries found in: " + file.getAbsolutePath());
		}
		return libraries;
	}
	
	/**
	 * Builds a Library from one path from the local_library JSON.
	 * Accepts a library folder (classes.jar inside), a flat .jar, an .aar
	 * or a single prebuilt .dex. Returns null when the path does not exist.
	 */
	public static Library fromPath(String path, String name) {
		if (path == null || path.trim().isEmpty()) {
			return null;
		}
		
		File file = new File(path.trim());
		if (!file.exists()) {
			System.out.println("[" + TAG + "] Library path does not exist: " + file.getAbsolutePath());
			return null;
		}
		
		String lowerName = file.getName().toLowerCase();
		boolean hasName = name != null && !name.trim().isEmpty();
		
		if (file.isDirectory()) {
			Library lib = new Library(file.getAbsolutePath());
			if (hasName) {
				lib.setName(name.trim());
			}
			return lib;
		}
		
		if (lowerName.endsWith(".aar")) {
			File parent = file.getParentFile();
			Library lib = new Library(parent != null ? parent.getAbsolutePath() : file.getAbsolutePath());
			lib.mAarFile = file;
			lib.setName(hasName ? name.trim() : stripExtension(file.getName()));
			
			File extracted = lib.extractAar();
			if (extracted == null) {
				System.out.println("[" + TAG + "] AAR could not be extracted: " + file.getAbsolutePath());
				return lib;
			}
			
			lib.mPath = extracted;
			lib.mExtractedDir = extracted;
			lib.mManifestFile = new File(extracted, "AndroidManifest.xml");
			lib.mResFile = new File(extracted, "res");
			File classesJar = new File(extracted, "classes.jar");
			if (classesJar.exists()) {
				lib.mClassJarFile = classesJar;
			}
			System.out.println("[" + TAG + "] AAR extracted: " + file.getName() + " -> " + extracted.getAbsolutePath());
			return lib;
		}
		
		if (lowerName.endsWith(".jar")) {
			File parent = file.getParentFile();
			Library lib = new Library(parent != null ? parent.getAbsolutePath() : file.getAbsolutePath());
			lib.setName(hasName ? name.trim() : stripExtension(file.getName()));
			lib.setClassJarFile(file);
			System.out.println("[" + TAG + "] Flat jar library: " + file.getAbsolutePath());
			return lib;
		}
		
		if (lowerName.endsWith(".dex")) {
			File parent = file.getParentFile();
			Library lib = new Library(parent != null ? parent.getAbsolutePath() : file.getAbsolutePath());
			lib.setName(hasName ? name.trim() : stripExtension(file.getName()));
			lib.setDexFile(file);
			System.out.println("[" + TAG + "] Dex-only library: " + file.getAbsolutePath());
			return lib;
		}
		
		// Unknown file type: treat the parent folder as the library root.
		File parent = file.getParentFile();
		Library lib = new Library(parent != null ? parent.getAbsolutePath() : file.getAbsolutePath());
		if (hasName) {
			lib.setName(name.trim());
		}
		return lib;
	}
	
	private static boolean containsDex(File dir) {
		File[] children = dir.listFiles();
		if (children == null) {
			return false;
		}
		for (File child : children) {
			if (child != null && child.isFile()
			&& child.getName().toLowerCase().endsWith(".dex")) {
				return true;
			}
		}
		return false;
	}
	
	private static String stripExtension(String fileName) {
		if (fileName == null) {
			return "library";
		}
		int dot = fileName.lastIndexOf('.');
		return dot > 0 ? fileName.substring(0, dot) : fileName;
	}
	
	public File getPath() {
		return mPath;
	}
	
	public String getName() {
		return mLibraryName;
	}
	
	public void setName(String name) {
		this.mLibraryName = name;
	}
	
	public File getResourcesFile() {
		return mResFile;
	}
	
	public void setResPath(String resPath) {
		this.mResFile = new File(resPath);
	}
	
	public File getClassJarFile() {
		if (mClassJarFile != null && mClassJarFile.exists()) {
			return mClassJarFile;
		}
		File defaultJar = new File(mPath, "classes.jar");
		if (defaultJar.exists()) {
			mClassJarFile = defaultJar;
			return defaultJar;
		}
		// AAR: classes.jar lives inside the archive, extract it once.
		if (mAarFile != null) {
			File extracted = ensureAarExtracted();
			if (extracted != null) {
				File jar = new File(extracted, "classes.jar");
				if (jar.exists()) {
					mClassJarFile = jar;
					return jar;
				}
			}
		}
		return defaultJar;
	}
	
	public File getManifestFile() {
		if (mManifestFile != null && mManifestFile.exists()) {
			return mManifestFile;
		}
		File defaultManifest = new File(mPath, "AndroidManifest.xml");
		if (defaultManifest.exists()) {
			mManifestFile = defaultManifest;
		}
		return defaultManifest;
	}
	
	public void setManifestPath(String manifestPath) {
		this.mManifestFile = new File(manifestPath);
	}
	
	public boolean isAar() {
		return mAarFile != null && mAarFile.exists();
	}
	
	public File getAarFile() {
		return mAarFile;
	}
	
	/** Only the .dex files that already sit in the library folder (no classes.jar needed). */
	public List<File> getPrebuiltDexFiles() {
		List<File> files = new ArrayList<>();
		if (mDexFile != null && mDexFile.exists()) {
			files.add(mDexFile);
			return files;
		}
		File[] fileArr = mPath.listFiles();
		if (fileArr == null) {
			return files;
		}
		for (File file : fileArr) {
			if (file.isFile() && file.getName().toLowerCase().endsWith(".dex")) {
				files.add(file);
			}
		}
		return files;
	}
	
	public List<File> getDexFiles() {
		List<File> files = new ArrayList<>();
		
		List<File> prebuilt = getPrebuiltDexFiles();
		if (!prebuilt.isEmpty()) {
			files.addAll(prebuilt);
			System.out.println("[" + TAG + "] Found " + prebuilt.size()
			+ " DEX file(s) in: " + mPath.getAbsolutePath());
			return files;
		}
		
		File classJar = getClassJarFile();
		if (classJar.exists()) {
			files.add(classJar);
			System.out.println("[" + TAG + "] No DEX files, using JAR: " + classJar.getAbsolutePath());
		} else {
			System.out.println("[" + TAG + "] No DEX or JAR files found in: " + mPath.getAbsolutePath());
		}
		
		return files;
	}
	
	public boolean requiresResourceFile() {
		boolean exists = getResourcesFile() != null && getResourcesFile().exists();
		if (!exists) {
			System.out.println("[" + TAG + "] Resource file missing for library " + mLibraryName + ": "
			+ (mResFile != null ? mResFile.getAbsolutePath() : "null"));
		}
		return exists;
	}
	
	public String getPackageName() {
		// local_library JSON me "packageName" diya hota hai (Sketchware format).
		// Wo manifest se zyada bharosemand hai, kyunki kai libs me manifest hi nahi hota.
		if (mPackageName != null && !mPackageName.trim().isEmpty()) {
			return mPackageName.trim();
		}
		return getManifestPackageName();
	}

	public void setPackageName(String packageName) {
		this.mPackageName = packageName;
	}

	/** Sirf JSON/local_library me declare kiya gaya package (manifest se nahi). */
	public String getDeclaredPackageName() {
		return mPackageName != null && !mPackageName.trim().isEmpty()
			? mPackageName.trim() : null;
	}

	/** Sirf manifest se padha gaya package (JSON wala nahi). */
	public String getManifestPackageName() {
		File manifestFile = getManifestFile();
		if (manifestFile == null || !manifestFile.exists()) {
			System.out.println("[" + TAG + "] Manifest file empty or missing for library: " + mLibraryName);
			return null;
		}
		
		String manifest = FileUtil.readFile(manifestFile.getAbsolutePath());
		if (manifest == null || manifest.isEmpty()) {
			System.out.println("[" + TAG + "] Manifest file empty or missing for library: " + mLibraryName);
			return null;
		}
		
		Matcher matcher = mPackagePattern.matcher(manifest);
		if (matcher.find()) {
			String packageName = matcher.group(1).trim();
			System.out.println("[" + TAG + "] Package name for " + mLibraryName + ": " + packageName);
			return packageName;
		}
		System.out.println("[" + TAG + "] Package name not found in manifest for: " + mLibraryName);
		return null;
	}
	
	public void setClassJarFile(File classJar) {
		this.mClassJarFile = classJar;
	}
	
	public void setDexFile(File dexFile) {
		this.mDexFile = dexFile;
	}

	public File getAssetsFile() {
		return mAssetsFile;
	}

	public void setAssetsPath(String assetsPath) {
		this.mAssetsFile = new File(assetsPath);
	}

	public File getPgRulesFile() {
		return mPgRulesFile;
	}

	public void setPgRulesPath(String pgRulesPath) {
		this.mPgRulesFile = new File(pgRulesPath);
	}
	
	/**
	 * Extracts the .aar (classes.jar, res/, AndroidManifest.xml, jni/, assets/)
	 * into files/temp/aar/<key> and returns that folder. Cached with a marker,
	 * so a broken half-extraction gets re-done instead of being reused forever.
	 */
	private File ensureAarExtracted() {
		if (mExtractedDir != null) {
			File cachedJar = new File(mExtractedDir, "classes.jar");
			if (cachedJar.exists() || new File(mExtractedDir, "res").exists()) {
				return mExtractedDir;
			}
		}
		return extractAar();
	}
	
	private File extractAar() {
		if (mAarFile == null || !mAarFile.exists()) {
			return null;
		}
		
		File dir = getAarCacheDir(mAarFile);
		File marker = new File(dir, ".extracted_ok");
		File jar = new File(dir, "classes.jar");
		
		if (marker.exists() && (jar.exists() || new File(dir, "res").exists())) {
			mExtractedDir = dir;
			return dir;
		}
		
		deleteRecursive(dir);
		if (!dir.exists() && !dir.mkdirs()) {
			System.out.println("[" + TAG + "] Cannot create AAR cache dir: " + dir.getAbsolutePath());
			return null;
		}
		
		try {
			Decompress.unzip(mAarFile.getAbsolutePath(), dir.getAbsolutePath());
		} catch (Throwable t) {
			System.out.println("[" + TAG + "] AAR unzip failed: " + t.getMessage());
		}
		
		if (!jar.exists() && !new File(dir, "res").exists()
		&& !new File(dir, "AndroidManifest.xml").exists()) {
			System.out.println("[" + TAG + "] AAR extraction produced nothing usable: "
			+ mAarFile.getAbsolutePath());
			return null;
		}
		
		try {
			FileOutputStream fos = new FileOutputStream(marker);
			fos.write(("ok@" + System.currentTimeMillis()).getBytes());
			fos.close();
		} catch (Exception ignored) {
		}
		
		mExtractedDir = dir;
		return dir;
	}
	
	public static File getAarCacheDir(File aar) {
		File root;
		try {
			android.content.Context ctx =
			com.nexusteam.blacklogics.builder.ApplicationLoader.applicationContext;
			root = (ctx != null)
			? new File(ctx.getFilesDir(), "temp/aar")
			: new File(aar.getParentFile(), ".aar_extracted");
		} catch (Throwable t) {
			root = new File(aar.getParentFile(), ".aar_extracted");
		}
		
		String key = aar.getName().replaceAll("[^a-zA-Z0-9._-]", "_")
		+ "_" + aar.length() + "_" + aar.lastModified();
		return new File(root, key);
	}
	
	private static void deleteRecursive(File file) {
		if (file == null || !file.exists()) {
			return;
		}
		if (file.isDirectory()) {
			File[] children = file.listFiles();
			if (children != null) {
				for (File child : children) {
					deleteRecursive(child);
				}
			}
		}
		if (!file.delete()) {
			System.out.println("[" + TAG + "] Could not delete: " + file.getAbsolutePath());
		}
	}
	
	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;
		Library library = (Library) o;
		return Objects.equals(mLibraryName, library.mLibraryName) &&
		Objects.equals(mPath.getAbsolutePath(), library.mPath.getAbsolutePath());
	}
	
	@Override
	public int hashCode() {
		return Objects.hash(mLibraryName, mPath.getAbsolutePath());
	}
}
