package com.nexusteam.blacklogics.parser;

import com.nexusteam.blacklogics.builder.model.Library;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads {ext}/.blacklogics/data/<sc_id>/local_library (JSON) into Library objects.
 *
 * Pehle ye parser sirf "jarPath" aur "dexPath" padhta tha aur library folder ko
 * "jar ka parent" maan leta tha. Isse jo libs .aar me aati hain (Firebase, AdMob,
 * AndroidX) ya jo flat .jar / sirf .dex hain, wo chup-chaap drop ho jaati thi.
 */
public class JsonParser {

	private static final String[] NAME_KEYS = {
		"name", "libraryName", "libName", "lib_name", "title", "id"
	};

	private static final String[] AAR_KEYS = {
		"aarPath", "aar", "aarFile", "archivePath", "aar_path"
	};

	private static final String[] JAR_KEYS = {
		"jarPath", "jar", "classesJar", "jarFile", "classPath", "jar_path"
	};

	private static final String[] DEX_KEYS = {
		"dexPath", "dex", "dexFile", "dex_path"
	};

	private static final String[] PATH_KEYS = {
		"path", "libPath", "libraryPath", "dir", "folder", "file", "source"
	};

	private static final String[] RES_KEYS = {
		"resPath", "res", "resourcePath", "resources", "res_path"
	};

	private static final String[] MANIFEST_KEYS = {
		"manifestPath", "manifest", "androidManifest", "manifest_path"
	};

	private static final String[] ARRAY_KEYS = {
		"libraries", "libs", "local_libraries", "localLibraries", "local_library", "data", "items"
	};

	private static final String[] PACKAGE_KEYS = {
		"packageName", "package", "pkg", "package_name"
	};

	private static final String[] ASSETS_KEYS = {
		"assetsPath", "assets", "assets_path", "assetPath"
	};

	private static final String[] PG_RULES_KEYS = {
		"pgRulesPath", "proguardPath", "proguardRules", "pgRules", "pg_rules_path"
	};

	public static List<Library> parseLibrariesFromJson(String jsonString) throws JSONException {
		return parseLibrariesFromJson(jsonString, null);
	}

	/**
	 * @param baseDir folder used to resolve relative paths (usually the folder
	 *                that holds the local_library JSON file). May be null.
	 */
	public static List<Library> parseLibrariesFromJson(String jsonString, File baseDir)
	throws JSONException {
		List<Library> libraries = new ArrayList<>();

		if (jsonString == null || jsonString.trim().isEmpty()) {
			System.out.println("JsonParser: JSON string is null or empty");
			return libraries;
		}

		String text = jsonString.trim();
		if (text.startsWith("\uFEFF")) {
			text = text.substring(1).trim();
		}

		JSONArray jsonArray = toArray(text);
		if (jsonArray == null) {
			System.out.println("JsonParser: JSON me library array nahi mila");
			return libraries;
		}

		for (int i = 0; i < jsonArray.length(); i++) {
			JSONObject libObject = jsonArray.optJSONObject(i);
			if (libObject == null) {
				String single = jsonArray.optString(i, "");
				if (!single.trim().isEmpty()) {
					addLibrary(libraries, single.trim(), null, baseDir);
				}
				continue;
			}
			parseEntry(libraries, libObject, baseDir);
		}

		if (libraries.isEmpty()) {
			System.out.println("JsonParser: JSON se koi valid library nahi mili");
		} else {
			System.out.println("JsonParser: " + libraries.size() + " libraries parsed");
		}
		return libraries;
	}

	private static JSONArray toArray(String text) throws JSONException {
		if (text.startsWith("[")) {
			return new JSONArray(text);
		}
		if (!text.startsWith("{")) {
			return null;
		}

		JSONObject root = new JSONObject(text);
		for (String key : ARRAY_KEYS) {
			JSONArray arr = root.optJSONArray(key);
			if (arr != null) {
				return arr;
			}
		}

		// Object of objects: { "firebase": {...}, "admob": {...} }
		JSONArray collected = new JSONArray();
		java.util.Iterator<String> keys = root.keys();
		while (keys.hasNext()) {
			String key = keys.next();
			JSONObject child = root.optJSONObject(key);
			if (child != null) {
				if (!child.has("name")) {
					try {
						child.put("name", key);
					} catch (JSONException ignored) {
					}
				}
				collected.put(child);
			}
		}
		return collected.length() > 0 ? collected : null;
	}

	private static void parseEntry(List<Library> libraries, JSONObject libObject, File baseDir) {
		String name = firstString(libObject, NAME_KEYS);
		String aar = firstString(libObject, AAR_KEYS);
		String jar = firstString(libObject, JAR_KEYS);
		String dex = firstString(libObject, DEX_KEYS);
		String anyPath = firstString(libObject, PATH_KEYS);
		String res = firstString(libObject, RES_KEYS);
		String manifest = firstString(libObject, MANIFEST_KEYS);
		String packageName = firstString(libObject, PACKAGE_KEYS);
		String assets = firstString(libObject, ASSETS_KEYS);
		String pgRules = firstString(libObject, PG_RULES_KEYS);

		// aar > jar > generic path > dex
		String primary = !aar.isEmpty() ? aar : !jar.isEmpty() ? jar : !anyPath.isEmpty() ? anyPath : dex;

		// Resource-only libraries (jaise sketchware-resource, Resource-0):
		// inme jar/dex hota hi nahi, sirf resPath. Inki res AAPT2 compile karta hai.
		if (primary.isEmpty() && !res.isEmpty()) {
			File resDir = resolve(res, baseDir);
			if (resDir != null) {
				File parent = resDir.getParentFile();
				primary = parent != null ? parent.getAbsolutePath() : resDir.getAbsolutePath();
				System.out.println("JsonParser: Resource-only library: " + name + " -> " + primary);
			}
		}

		if (primary.isEmpty()) {
			System.out.println("JsonParser: Skipping library " + name
			+ " (koi bhi path key nahi mili: jarPath/aarPath/dexPath/path/resPath)");
			return;
		}

		Library library = addLibrary(libraries, primary, name, baseDir);
		if (library == null) {
			return;
		}

		// JSON me diya gaya jar explicitly set karo, agar folder me classes.jar nahi hai.
		if (!jar.isEmpty()) {
			File jarFile = resolve(jar, baseDir);
			if (jarFile != null && jarFile.exists() && jarFile.isFile()) {
				library.setClassJarFile(jarFile);
			}
		}

		if (!dex.isEmpty()) {
			File dexFile = resolve(dex, baseDir);
			if (dexFile != null && dexFile.exists() && dexFile.isFile()) {
				library.setDexFile(dexFile);
			}
		}

		if (!manifest.isEmpty()) {
			File manifestFile = resolve(manifest, baseDir);
			if (manifestFile != null && manifestFile.exists()) {
				library.setManifestPath(manifestFile.getAbsolutePath());
			} else {
				System.out.println("JsonParser: Manifest path missing for " + name + ": " + manifest);
			}
		}

		if (!res.isEmpty()) {
			File resFile = resolve(res, baseDir);
			if (resFile != null && resFile.exists() && resFile.isDirectory()) {
				library.setResPath(resFile.getAbsolutePath());
				System.out.println("JsonParser: Set resource path for library " + name + ": " + resFile.getAbsolutePath());
			} else {
				System.out.println("JsonParser: Invalid or non-existent resource path for library " + name + ": " + res);
			}
		}

		// Sketchware local_library me "packageName" hota hai - AAPT2 ko isi se
		// R class ka package pata chalta hai (manifest na hone par bhi).
		if (!packageName.isEmpty()) {
			library.setPackageName(packageName);
		}

		if (!assets.isEmpty()) {
			File assetsDir = resolve(assets, baseDir);
			if (assetsDir != null && assetsDir.exists() && assetsDir.isDirectory()) {
				library.setAssetsPath(assetsDir.getAbsolutePath());
				System.out.println("JsonParser: Set assets path for library " + name + ": " + assetsDir.getAbsolutePath());
			}
		}

		if (!pgRules.isEmpty()) {
			File pgFile = resolve(pgRules, baseDir);
			if (pgFile != null && pgFile.exists()) {
				library.setPgRulesPath(pgFile.getAbsolutePath());
			}
		}
	}

	private static Library addLibrary(List<Library> libraries, String path, String name, File baseDir) {
		File resolved = resolve(path, baseDir);
		if (resolved == null) {
			System.out.println("JsonParser: Library path not found: " + path);
			return null;
		}

		Library library = Library.fromPath(resolved.getAbsolutePath(), name);
		if (library == null) {
			System.out.println("JsonParser: Skipping library " + name + " (path invalid: " + path + ")");
			return null;
		}

		String jarPath = library.getClassJarFile() != null
		? library.getClassJarFile().getAbsolutePath() : "";

		for (Library existing : libraries) {
			boolean sameName = existing.getName() != null
			&& existing.getName().equals(library.getName());
			String existingJar = existing.getClassJarFile() != null
			? existing.getClassJarFile().getAbsolutePath() : "";
			if (sameName && existingJar.equals(jarPath)) {
				return existing;
			}
		}

		libraries.add(library);
		System.out.println("JsonParser: Added " + library.getName() + " | jar=" + jarPath);
		return library;
	}

	private static File resolve(String path, File baseDir) {
		if (path == null) {
			return null;
		}
		String trimmed = path.trim();
		if (trimmed.isEmpty()) {
			return null;
		}

		File direct = new File(trimmed);
		if (direct.exists()) {
			return direct;
		}

		if (!direct.isAbsolute() && baseDir != null) {
			File relative = new File(baseDir, trimmed);
			if (relative.exists()) {
				return relative;
			}
		}

		return direct;
	}

	private static String firstString(JSONObject object, String[] keys) {
		if (object == null) {
			return "";
		}
		for (String key : keys) {
			String value = object.optString(key, "");
			if (value != null && !value.trim().isEmpty()
			&& !"null".equalsIgnoreCase(value.trim())) {
				return value.trim();
			}
		}
		return "";
	}
}
