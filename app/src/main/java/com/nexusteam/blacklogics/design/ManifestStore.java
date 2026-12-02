package com.nexusteam.blacklogics.design;

import android.os.Environment;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Disk storage for the manifest manager screens.
 *
 *   <sdcard>/.blacklogics/data/<sc_id>/Injection/androidmanifest/permissions.json
 *       ["android.permission.INTERNET", ...]
 *   <sdcard>/.blacklogics/data/<sc_id>/Injection/androidmanifest/application_attrs.json
 *       [{"type":"application","value":"android:allowBackup=\"true\""}, ...]
 *   <sdcard>/.blacklogics/data/<sc_id>/Injection/androidmanifest/activities.json
 *       [".MainActivity", ".SecondActivity", ...]
 *   <sdcard>/.blacklogics/data/<sc_id>/Injection/androidmanifest/activity_attrs.json
 *       {".MainActivity":[{"type":"activity","value":"android:exported=\"true\""}], ...}
 *
 * Attribute files use the same {type,value} format as AppCompat injection files.
 */
public final class ManifestStore {

	public static final String PERMISSION_PREFIX = "android.permission.";
	public static final String ATTR_TYPE = "application";
	public static final String ACTIVITY_ATTR_TYPE = "activity";

	private ManifestStore() {
	}

	// ------------------------------------------------------------------ paths

	public static File dir(String scId) {
		String root = Environment.getExternalStorageDirectory().getAbsolutePath();
		return new File(root + "/.blacklogics/data/" + scId + "/Injection/androidmanifest");
	}

	public static File permissionsFile(String scId) {
		return new File(dir(scId), "permissions.json");
	}

	public static File applicationFile(String scId) {
		return new File(dir(scId), "application_attrs.json");
	}

	public static File activitiesFile(String scId) {
		return new File(dir(scId), "activities.json");
	}

	public static File activityAttrsFile(String scId) {
		return new File(dir(scId), "activity_attrs.json");
	}

	// ------------------------------------------------------------------ permissions

	public static List<String> loadPermissions(String scId) {
		List<String> out = new ArrayList<String>();
		String raw = read(permissionsFile(scId));
		if (raw.length() == 0) return out;
		try {
			JSONArray arr = new JSONArray(raw);
			for (int i = 0; i < arr.length(); i++) {
				String p = arr.optString(i, "").trim();
				if (p.length() > 0 && !out.contains(p)) out.add(p);
			}
		} catch (JSONException ignored) {
		}
		return out;
	}

	public static void savePermissions(String scId, List<String> list) throws IOException {
		JSONArray arr = new JSONArray();
		for (int i = 0; i < list.size(); i++) arr.put(list.get(i));
		File f = permissionsFile(scId);
		if (list.isEmpty()) {
			//noinspection ResultOfMethodCallIgnored
			f.delete();
			return;
		}
		write(f, arr.toString());
	}

	/**
	 * "internet" / "INTERNET" -> android.permission.INTERNET, full names are kept as typed.
	 * Returns null when the input is not a valid permission name.
	 */
	public static String normalizePermission(String input) {
		if (input == null) return null;
		String s = input.trim().replace(' ', '_');
		if (s.length() == 0 || !s.matches("[A-Za-z0-9_.]+")) return null;
		if (s.indexOf('.') < 0) s = PERMISSION_PREFIX + s.toUpperCase();
		if (s.startsWith(".") || s.endsWith(".")) return null;
		return s;
	}

	public static String shortName(String permission) {
		int i = permission.lastIndexOf('.');
		return i >= 0 ? permission.substring(i + 1) : permission;
	}

	// ------------------------------------------------------------------ application attributes

	public static class Attr {
		public String name;
		public String value;

		public Attr(String name, String value) {
			this.name = name;
			this.value = value;
		}
	}

	public static List<Attr> loadAttrs(String scId) {
		List<Attr> out = new ArrayList<Attr>();
		String raw = read(applicationFile(scId));
		if (raw.length() == 0) return out;
		try {
			JSONArray arr = new JSONArray(raw);
			for (int i = 0; i < arr.length(); i++) {
				JSONObject o = arr.getJSONObject(i);
				String v = o.getString("value");
				out.add(parseAttrValue(v));
			}
		} catch (JSONException ignored) {
		}
		return out;
	}

	public static void saveAttrs(String scId, List<Attr> list) throws IOException {
		File f = applicationFile(scId);
		if (list.isEmpty()) {
			//noinspection ResultOfMethodCallIgnored
			f.delete();
			return;
		}
		try {
			JSONArray arr = new JSONArray();
			for (int i = 0; i < list.size(); i++) {
				Attr a = list.get(i);
				JSONObject o = new JSONObject();
				o.put("type", ATTR_TYPE);
				o.put("value", a.name + "=\"" + a.value.replace("\"", "&quot;") + "\"");
				arr.put(o);
			}
			write(f, arr.toString());
		} catch (JSONException e) {
			throw new IOException(e.getMessage());
		}
	}

	// ------------------------------------------------------------------ activities list

	/**
	 * Returns activity names in manifest form (e.g. ".MainActivity").
	 * Empty list when file missing.
	 */
	public static List<String> loadActivities(String scId) {
		List<String> out = new ArrayList<String>();
		String raw = read(activitiesFile(scId));
		if (raw.length() == 0) return out;
		try {
			JSONArray arr = new JSONArray(raw);
			for (int i = 0; i < arr.length(); i++) {
				String n = normalizeActivityName(arr.optString(i, ""));
				if (n != null && !out.contains(n)) out.add(n);
			}
		} catch (JSONException ignored) {
		}
		return out;
	}

	public static void saveActivities(String scId, List<String> list) throws IOException {
		JSONArray arr = new JSONArray();
		for (int i = 0; i < list.size(); i++) {
			String n = normalizeActivityName(list.get(i));
			if (n != null) arr.put(n);
		}
		File f = activitiesFile(scId);
		if (arr.length() == 0) {
			//noinspection ResultOfMethodCallIgnored
			f.delete();
			return;
		}
		write(f, arr.toString());
	}

	/**
	 * "second" / "Second" / "SecondActivity" / ".SecondActivity"
	 * -> ".SecondActivity". Returns null if invalid.
	 */
	public static String normalizeActivityName(String input) {
		if (input == null) return null;
		String trimmed = input.trim();
		if (trimmed.length() == 0) return null;
		if (trimmed.startsWith(".")) {
			if (trimmed.length() < 2) return null;
			return trimmed;
		}
		if (trimmed.contains(".")) {
			// fully-qualified package class — keep as-is
			return trimmed;
		}
		StringBuilder sb = new StringBuilder();
		boolean capitalizeNext = true;
		for (int i = 0; i < trimmed.length(); i++) {
			char c = trimmed.charAt(i);
			if (c == '_' || c == ' ' || c == '-') {
				capitalizeNext = true;
			} else if (capitalizeNext) {
				sb.append(Character.toUpperCase(c));
				capitalizeNext = false;
			} else {
				sb.append(c);
			}
		}
		String camel = sb.toString();
		if (camel.length() == 0) return null;
		if (!camel.endsWith("Activity")) camel = camel + "Activity";
		return "." + camel;
	}

	public static String simpleActivityName(String manifestName) {
		if (manifestName == null) return "";
		String n = manifestName.trim();
		int dot = n.lastIndexOf('.');
		if (dot >= 0 && dot < n.length() - 1) n = n.substring(dot + 1);
		if (n.startsWith(".")) n = n.substring(1);
		return n;
	}

	// ------------------------------------------------------------------ per-activity attributes

	/** Map of activityName -> attribute list. */
	public static Map<String, List<Attr>> loadAllActivityAttrs(String scId) {
		Map<String, List<Attr>> out = new LinkedHashMap<String, List<Attr>>();
		String raw = read(activityAttrsFile(scId));
		if (raw.length() == 0) return out;
		try {
			JSONObject root = new JSONObject(raw);
			Iterator<String> keys = root.keys();
			while (keys.hasNext()) {
				String key = keys.next();
				String act = normalizeActivityName(key);
				if (act == null) continue;
				JSONArray arr = root.optJSONArray(key);
				if (arr == null) continue;
				List<Attr> list = new ArrayList<Attr>();
				for (int i = 0; i < arr.length(); i++) {
					JSONObject o = arr.optJSONObject(i);
					if (o == null) continue;
					String v = o.optString("value", "");
					if (v.length() == 0) continue;
					list.add(parseAttrValue(v));
				}
				out.put(act, list);
			}
		} catch (JSONException ignored) {
		}
		return out;
	}

	public static List<Attr> loadActivityAttrs(String scId, String activityName) {
		String key = normalizeActivityName(activityName);
		if (key == null) return new ArrayList<Attr>();
		Map<String, List<Attr>> all = loadAllActivityAttrs(scId);
		List<Attr> list = all.get(key);
		return list != null ? list : new ArrayList<Attr>();
	}

	public static void saveActivityAttrs(String scId, String activityName, List<Attr> list)
			throws IOException {
		String key = normalizeActivityName(activityName);
		if (key == null) throw new IOException("invalid activity name");

		Map<String, List<Attr>> all = loadAllActivityAttrs(scId);
		if (list == null || list.isEmpty()) {
			all.remove(key);
		} else {
			all.put(key, new ArrayList<Attr>(list));
		}

		File f = activityAttrsFile(scId);
		if (all.isEmpty()) {
			//noinspection ResultOfMethodCallIgnored
			f.delete();
			return;
		}
		try {
			JSONObject root = new JSONObject();
			for (Map.Entry<String, List<Attr>> e : all.entrySet()) {
				JSONArray arr = new JSONArray();
				List<Attr> attrs = e.getValue();
				for (int i = 0; i < attrs.size(); i++) {
					Attr a = attrs.get(i);
					JSONObject o = new JSONObject();
					o.put("type", ACTIVITY_ATTR_TYPE);
					o.put("value", a.name + "=\"" + a.value.replace("\"", "&quot;") + "\"");
					arr.put(o);
				}
				root.put(e.getKey(), arr);
			}
			write(f, root.toString());
		} catch (JSONException e) {
			throw new IOException(e.getMessage());
		}
	}

	// ------------------------------------------------------------------ helpers

	private static Attr parseAttrValue(String v) {
		int eq = v.indexOf('=');
		String name;
		String val;
		if (eq < 0) {
			name = v.trim();
			val = "";
		} else {
			name = v.substring(0, eq).trim();
			val = v.substring(eq + 1).trim();
			if (val.length() >= 2 && val.startsWith("\"") && val.endsWith("\"")) {
				val = val.substring(1, val.length() - 1);
			}
			val = val.replace("&quot;", "\"");
		}
		return new Attr(name, val);
	}

	// ------------------------------------------------------------------ io

	private static String read(File f) {
		if (!f.isFile()) return "";
		InputStream in = null;
		try {
			in = new FileInputStream(f);
			ByteArrayOutputStream bos = new ByteArrayOutputStream();
			byte[] buf = new byte[4096];
			int n;
			while ((n = in.read(buf)) > 0) bos.write(buf, 0, n);
			return new String(bos.toByteArray(), "UTF-8").trim();
		} catch (IOException e) {
			return "";
		} finally {
			if (in != null) {
				try {
					in.close();
				} catch (IOException ignored) {
				}
			}
		}
	}

	private static void write(File f, String text) throws IOException {
		File parent = f.getParentFile();
		if (parent != null) //noinspection ResultOfMethodCallIgnored
			parent.mkdirs();
		OutputStream out = null;
		try {
			out = new FileOutputStream(f);
			out.write(text.getBytes("UTF-8"));
		} finally {
			if (out != null) {
				try {
					out.close();
				} catch (IOException ignored) {
				}
			}
		}
	}
}
