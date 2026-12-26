package com.nexusteam.blacklogics.generator.source;

import android.content.Context;

import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Base64;

import com.nexusteam.internal.BlockStorage;
import com.nexusteam.internal.model.ComponentData;
import com.nexusteam.internal.beans.ComponentBean;
import com.nexusteam.internal.beans.ProjectFileBean;
import com.nexusteam.internal.beans.ProjectLibraryBean;
import com.nexusteam.internal.beans.BlockBean;
import com.nexusteam.internal.ly;
import com.nexusteam.internal.lw;
import com.nexusteam.internal.lz;
import com.nexusteam.internal.ma;
import com.nexusteam.internal.es;
import com.nexusteam.internal.fd;

import com.nexusteam.blacklogics.utils.FileUtil;
import com.nexusteam.blacklogics.manager.ProjectSettingsManager;
import com.nexusteam.blacklogics.design.ManifestStore;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

public class AndroidManifestGenerator {
	
	private String packageName;
	private String appName;
	private String appIcon;
	private String themeColor;
	private String applicationClassName = ".BlackApplication";
	private boolean useAndroidX;
	
	private String launcherActivity;
	private String launcherActivityPath;
	
	private List<Map<String, Object>> activities;
	private List<Map<String, Object>> services;
	private List<Map<String, Object>> receivers;
	private Set<String> permissions;
	private Map<String, String> attributes;
	
	private String customAppComponentsXml;
	private boolean needsFileProvider = false;
	private Context loadedContext = null;
	private String sc_id;
	
	// Legacy es flags
	private boolean flagSupportV4 = false;
	private boolean flagAndroidX = false;
	private boolean flagGms = false;
	private boolean flagFirebase = false;
	private boolean flagAdmob = false;
	private boolean flagMaps = false;
	private boolean flagGson = false;
	private boolean flagGlide = false;
	private boolean flagOkhttp = false;
	private boolean flagFileProvider = false;
	private String admobAppId = "";
	
	public AndroidManifestGenerator() {
		activities = new ArrayList<Map<String, Object>>();
		services = new ArrayList<Map<String, Object>>();
		receivers = new ArrayList<Map<String, Object>>();
		permissions = new LinkedHashSet<String>();
		attributes = new HashMap<String, String>();
		launcherActivityPath = null;
	}
	
	// =====================================================================
	// Setters (same as before)
	// =====================================================================
	
	public AndroidManifestGenerator setLauncherActivityPath(String path) {
		this.launcherActivityPath = path;
		return this;
	}
	
	public String getLauncherActivityFromPath() {
		if (launcherActivityPath == null) return null;
		try {
			File file = new File(launcherActivityPath);
			if (!file.exists()) return null;
			String content = new String(
			Files.readAllBytes(file.toPath()),
			StandardCharsets.UTF_8);
			if (content == null || content.trim().isEmpty()) return null;
			return content.trim();
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}
	
	public AndroidManifestGenerator setPackageName(String name) {
		this.packageName = name;
		return this;
	}
	
	public AndroidManifestGenerator setAppName(String name) {
		this.appName = name;
		return this;
	}
	
	public AndroidManifestGenerator setAppIcon(String icon) {
		this.appIcon = icon;
		return this;
	}
	
	public AndroidManifestGenerator setThemeColor(String color) {
		this.themeColor = color;
		return this;
	}
	
	public AndroidManifestGenerator setApplicationClassName(String name) {
		if (name != null && !name.trim().isEmpty()) {
			this.applicationClassName = name.trim();
		}
		return this;
	}
	
	@Deprecated
	public AndroidManifestGenerator setAndroidX(boolean enable) {
		this.useAndroidX = enable;
		return this;
	}
	
	public boolean isUseAndroidX() {
		return this.useAndroidX;
	}
	
	public String getPackageName() {
		return packageName;
	}
	
	// =====================================================================
	// LEGACY: es flags populate (fg.java ka exact logic)
	// =====================================================================
	
	/**
* fg.java ke fg.a(lz, ly, lw, boolean) jaisa exact logic.
* lz = project library config
* ly = project file manager (activities)
* lw = view manager (components + blocks)
*/	
	private void populateEsFlagsFromLegacy(ly lyObj, lw lwObj, lz lzObj) {
		try {
			// Reset flags
			flagSupportV4 = false;
			flagAndroidX = false;
			flagGms = false;
			flagFirebase = false;
			flagAdmob = false;
			flagMaps = false;
			flagGson = false;
			flagGlide = false;
			flagOkhttp = false;
			flagFileProvider = false;
			admobAppId = "";
			
			if (lzObj == null) return;
			
			// Firebase
			try {
				ProjectLibraryBean fb = lzObj.c();
				if (fb != null && "Y".equals(fb.useYn)) {
					flagFirebase = true;
					flagAndroidX = true;
					flagSupportV4 = true;
					flagGms = true;
					addPermissionBit(2);   // INTERNET
					addPermissionBit(8);   // ACCESS_NETWORK_STATE
				}
			} catch (Throwable t) { t.printStackTrace(); }
			
			// AppCompat
			try {
				ProjectLibraryBean ac = lzObj.d();
				if (ac != null && "Y".equals(ac.useYn)) {
					flagAndroidX = true;
					flagSupportV4 = true;
				}
			} catch (Throwable t) { t.printStackTrace(); }
			
			// Admob
			try {
				ProjectLibraryBean ad = lzObj.e();
				if (ad != null && "Y".equals(ad.useYn)) {
					flagAdmob = true;
					flagGms = true;
					if (ad.data != null) admobAppId = ad.data.trim();
					addPermissionBit(2);
					addPermissionBit(8);
				}
			} catch (Throwable t) { t.printStackTrace(); }
			
			// Maps
			try {
				ProjectLibraryBean mp = lzObj.f();
				if (mp != null && "Y".equals(mp.useYn)) {
					flagMaps = true;
					flagGms = true;
					addPermissionBit(2);
					addPermissionBit(8);
				}
			} catch (Throwable t) { t.printStackTrace(); }
			
			// Per-activity + per-component + per-block scan
			if (lyObj != null && lwObj != null) {
				ArrayList<ProjectFileBean> actList = lyObj.a();
				if (actList != null) {
					for (int i = 0; i < actList.size(); i++) {
						ProjectFileBean bean = actList.get(i);
						if (bean == null) continue;
						
						String activityName = bean.getActivityName();
						if (activityName == null) continue;
						
						// hasActivityOption(4) → exported
						if (bean.hasActivityOption(4)) {
							// mark exported
							// (activity will be added later with attrs)
						}
						
						// Components scan
						ArrayList<ComponentBean> comps = lwObj.k(bean.getJavaName());
						if (comps != null) {
							for (int j = 0; j < comps.size(); j++) {
								ComponentBean cb = comps.get(j);
								if (cb == null) continue;
								applyComponentType(cb.type);
							}
						}
						
						// Blocks scan
						HashMap<String, ArrayList<BlockBean>> blocksMap =
						lwObj.l(bean.getJavaName());
						if (blocksMap != null) {
							for (Map.Entry<String, ArrayList<BlockBean>> entry
							: blocksMap.entrySet()) {
								ArrayList<BlockBean> blocks = entry.getValue();
								if (blocks == null) continue;
								for (int k = 0; k < blocks.size(); k++) {
									applyBlockOpCode(blocks.get(k));
								}
							}
						}
					}
				}
			}
		} catch (Throwable t) {
			t.printStackTrace();
		}
	}
	
	/**
* ComponentBean.type → es flags (fg.java se exact copy).
*/	
	private void applyComponentType(int type) {
		// 22=RewardedVideoAd, 28=FirebasePhoneAuth, 30=FirebaseCloudMessage, 31=GoogleLogin
		if (type == 22 || type == 28 || type == 30 || type == 31) {
			flagFirebase = true;
			flagGms = true;
			flagAndroidX = true;
			addPermissionBit(2);
			addPermissionBit(8);
		}
		if (type == 15) {                    // WebView
			flagSupportV4 = true;
			flagFileProvider = true;
			addPermissionBit(16);            // CAMERA
			addPermissionBit(32);            // READ_EXTERNAL
			addPermissionBit(64);            // WRITE_EXTERNAL
		}
		if (type == 16) {
			addPermissionBit(32);
		}
		if (type == 14) {                    // FilePicker
			addPermissionBit(32);
			addPermissionBit(64);
		}
		if (type == 4) {
			addPermissionBit(4);             // VIBRATE
		}
		if (type == 12) {
			// b flag — some other permission (silent)
		}
		if (type == 17) {                    // AdView
			flagGson = true;
			flagOkhttp = true;
			addPermissionBit(2);             // INTERNET
			addPermissionBit(8);             // ACCESS_NETWORK_STATE
		}
		if (type == 19) {
			addPermissionBit(128);           // RECORD_AUDIO
		}
		if (type == 20) {
			addPermissionBit(256);           // BLUETOOTH
			addPermissionBit(512);           // BLUETOOTH_ADMIN
		}
		if (type == 21) {                    // LocationManager
			addPermissionBit(1024);          // ACCESS_FINE_LOCATION
		}
	}
	
	/**
* BlockBean.opCode → es flags (fg.java se exact copy).
*/	
	private void applyBlockOpCode(BlockBean block) {
		if (block == null || block.opCode == null) return;
		String op = block.opCode;
		
		// Intent action → CALL_PHONE
		if ("intentSetAction".equals(op)) {
			try {
				Object param = block.parameters.get(1);
				if (param instanceof String) {
					String action = (String) param;
					if (action != null && action.contains("CALL")) {
						addPermissionBit(1);   // CALL_PHONE
					}
				}
			} catch (Throwable ignore) {}
			return;
		}
		
		// File read (1-11) → READ_EXTERNAL
		if ("fileutilread".equals(op) || "fileutilisexist".equals(op)
		|| "fileutillistdir".equals(op) || "fileutilisdir".equals(op)
		|| "fileutilisfile".equals(op) || "fileutillength".equals(op)
		|| "fileutilStartsWith".equals(op) || "fileutilEndsWith".equals(op)
		|| "getJpegRotate".equals(op) || "setImageFilePath".equals(op)
		|| "fileutilGetLastSegmentPath".equals(op)) {
			addPermissionBit(32);
			return;
		}
		
		// File write (12-27) → READ + WRITE
		if ("fileutilwrite".equals(op) || "fileutilcopy".equals(op)
		|| "fileutilmove".equals(op) || "fileutildelete".equals(op)
		|| "fileutilmakedir".equals(op)
		|| "resizeBitmapFileRetainRatio".equals(op)
		|| "resizeBitmapFileToSquare".equals(op)
		|| "resizeBitmapFileToCircle".equals(op)
		|| "resizeBitmapFileWithRoundedBorder".equals(op)
		|| "cropBitmapFileFromCenter".equals(op)
		|| "rotateBitmapFile".equals(op) || "scaleBitmapFile".equals(op)
		|| "skewBitmapFile".equals(op)
		|| "setBitmapFileColorFilter".equals(op)
		|| "setBitmapFileBrightness".equals(op)
		|| "setBitmapFileContrast".equals(op)) {
			addPermissionBit(32);
			addPermissionBit(64);
			return;
		}
		
		// JSON map/string (28-31) → gson
		if ("strToMap".equals(op) || "mapToStr".equals(op)
		|| "strToListMap".equals(op) || "listMapToStr".equals(op)) {
			flagGson = true;
			return;
		}
		
		// Glide image (32) → INTERNET + ACCESS_NETWORK_STATE + glide
		if ("setImageUrl".equals(op)) {
			flagGlide = true;
			addPermissionBit(2);
			addPermissionBit(8);
			return;
		}
		
		// WebView URL (33) → INTERNET
		if ("webViewLoadUrl".equals(op)) {
			addPermissionBit(2);
			addPermissionBit(8);
		}
	}
	
	private void addPermissionBit(int bit) {
		if (bit == 1) addPermission("android.permission.CALL_PHONE");
		else if (bit == 2) addPermission("android.permission.INTERNET");
		else if (bit == 4) addPermission("android.permission.VIBRATE");
		else if (bit == 8) addPermission("android.permission.ACCESS_NETWORK_STATE");
		else if (bit == 16) addPermission("android.permission.CAMERA");
		else if (bit == 32) addPermission("android.permission.READ_EXTERNAL_STORAGE");
		else if (bit == 64) addPermission("android.permission.WRITE_EXTERNAL_STORAGE");
		else if (bit == 128) addPermission("android.permission.RECORD_AUDIO");
		else if (bit == 256) addPermission("android.permission.BLUETOOTH");
		else if (bit == 512) addPermission("android.permission.BLUETOOTH_ADMIN");
		else if (bit == 1024) addPermission("android.permission.ACCESS_FINE_LOCATION");
	}
	
	// =====================================================================
	// Legacy ProjectFileBean attrs apply (he.java ka exact logic)
	// =====================================================================
	
	private void applyLegacyProjectFileBeanAttrs(ly lyObj, lz lzObj) {
		try {
			if (lyObj == null) return;
			ArrayList<ProjectFileBean> list = lyObj.a();
			if (list == null) return;
			
			for (int i = 0; i < list.size(); i++) {
				ProjectFileBean bean = list.get(i);
				if (bean == null) continue;
				if (bean.fileType != ProjectFileBean.PROJECT_FILE_TYPE_ACTIVITY) continue;
				
				String javaName = bean.getJavaName();
				if (javaName == null) continue;
				if (javaName.endsWith(".java")) {
					javaName = javaName.substring(0, javaName.length() - 5);
				}
				
				int orientation = bean.orientation;
				boolean fullScreen = bean.hasActivityOption(2);
				boolean noStatusBar = bean.hasActivityOption(1);
				
				String keyboard = "";
				try { keyboard = fd.a(bean.keyboardSetting); } catch (Throwable ignore) {}
				
				// Launcher: legacy "main" fileName
				boolean isLauncher = "main".equals(bean.fileName)
				|| "MainActivity".equalsIgnoreCase(javaName);
				
				applyProjectFileBeanAttrs(
				javaName, orientation, keyboard,
				fullScreen, noStatusBar, isLauncher, null);
				
				if (isLauncher) launcherActivity = "." + javaName;
			}
		} catch (Throwable t) {
			t.printStackTrace();
		}
	}
	
	public AndroidManifestGenerator applyProjectFileBeanAttrs(
	String activityName,
	int orientation,
	String keyboardSetting,
	boolean fullScreen,
	boolean noStatusBar,
	boolean isLauncher,
	String themeOverride) {
		
		String name = resolveActivityName(activityName);
		Map<String, String> attrs = new HashMap<String, String>();
		
		attrs.put("exported", isLauncher ? "true" : "false");
		attrs.put("configChanges", "orientation|screenSize");
		
		if (keyboardSetting != null && !keyboardSetting.trim().isEmpty()) {
			attrs.put("windowSoftInputMode", keyboardSetting.trim());
		} else {
			attrs.put("windowSoftInputMode", "adjustResize");
		}
		
		if (orientation == 0) {
			attrs.put("screenOrientation", "portrait");
		} else if (orientation == 1) {
			attrs.put("screenOrientation", "landscape");
		}
		
		// Legacy theme logic (he.java exact)
		if (themeOverride != null && !themeOverride.trim().isEmpty()) {
			attrs.put("theme", "@style/" + themeOverride.trim());
		} else if (flagAndroidX) {
			if (fullScreen) attrs.put("theme", "@style/AppTheme.FullScreen");
		} else {
			if (fullScreen) {
				attrs.put("theme", noStatusBar ? "@style/NoStatusBar" : "@style/FullScreen");
			} else if (!noStatusBar) {
				attrs.put("theme", "@style/NoActionBar");
			}
		}
		
		if (isLauncher) attrs.put("launchMode", "singleTop");
		
		return addActivity(name, attrs);
	}
	
	// =====================================================================
	// Activity / Service / Receiver / Permission (dedupe)
	// =====================================================================
	
	public AndroidManifestGenerator addActivity(String name, Map<String, String> attrs) {
		if (name == null || name.trim().isEmpty()) return this;
		String resolved = resolveActivityName(name.trim());
		Map<String, Object> existing = find(activities, resolved);
		
		Map<String, String> merged = new HashMap<String, String>();
		if (attrs != null) merged.putAll(attrs);
		
		if (existing != null) {
			Object oldObj = existing.get("attrs");
			if (oldObj instanceof Map) {
				@SuppressWarnings("unchecked")
				Map<String, String> old = (Map<String, String>) oldObj;
				for (Map.Entry<String, String> e : old.entrySet()) {
					if (!merged.containsKey(e.getKey())) {
						merged.put(e.getKey(), e.getValue());
					}
				}
			}
			existing.put("name", resolved);
			existing.put("attrs", merged);
			return this;
		}
		
		Map<String, Object> map = new HashMap<String, Object>();
		map.put("name", resolved);
		map.put("attrs", merged);
		activities.add(map);
		return this;
	}
	
	public AndroidManifestGenerator removeActivity(String name) {
		if (name == null || name.trim().isEmpty()) return this;
		name = name.trim();
		String alt = name.startsWith(".") ? name.substring(1) : "." + name;
		for (int i = activities.size() - 1; i >= 0; i--) {
			Object n = activities.get(i).get("name");
			if (n == null) continue;
			String sn = String.valueOf(n);
			if (name.equals(sn) || alt.equals(sn)) activities.remove(i);
		}
		if (launcherActivity != null
		&& (name.equals(launcherActivity) || alt.equals(launcherActivity))) {
			launcherActivity = null;
		}
		return this;
	}
	
	public AndroidManifestGenerator addService(String name, Map<String, String> attrs) {
		if (name == null || name.trim().isEmpty()) return this;
		if (!exists(services, name)) {
			Map<String, Object> map = new HashMap<String, Object>();
			map.put("name", name);
			map.put("attrs", attrs != null ? attrs : new HashMap<String, String>());
			services.add(map);
		}
		return this;
	}
	
	public AndroidManifestGenerator addReceiver(String name, Map<String, String> attrs) {
		if (name == null || name.trim().isEmpty()) return this;
		if (!exists(receivers, name)) {
			Map<String, Object> map = new HashMap<String, Object>();
			map.put("name", name);
			map.put("attrs", attrs != null ? attrs : new HashMap<String, String>());
			receivers.add(map);
		}
		return this;
	}
	
	public AndroidManifestGenerator addPermission(String name) {
		if (name != null && !name.trim().isEmpty()) {
			permissions.add(name.trim());
		}
		return this;
	}
	
	public AndroidManifestGenerator setAttribute(String key, String value) {
		if (key != null && value != null) attributes.put(key, value);
		return this;
	}
	
	public AndroidManifestGenerator setLauncherActivity(String name) {
		if (name == null || name.trim().isEmpty()) return this;
		String resolved = resolveActivityName(name.trim());
		for (int i = 0; i < activities.size(); i++) {
			Object attrsObj = activities.get(i).get("attrs");
			if (attrsObj instanceof Map) {
				@SuppressWarnings("unchecked")
				Map<String, String> attrs = (Map<String, String>) attrsObj;
				attrs.put("exported", "false");
			}
		}
		Map<String, String> launcherAttrs = new HashMap<String, String>();
		launcherAttrs.put("exported", "true");
		launcherAttrs.put("configChanges", "orientation|keyboardHidden|screenSize");
		launcherAttrs.put("windowSoftInputMode", "adjustResize");
		launcherAttrs.put("launchMode", "singleTop");
		addActivity(resolved, launcherAttrs);
		launcherActivity = resolved;
		return this;
	}
	
	public String getLauncherActivity() { return launcherActivity; }
	
	public AndroidManifestGenerator addLauncherActivity(String name) {
		return setLauncherActivity(name);
	}
	
	private String resolveActivityName(String raw) {
		if (raw == null || raw.trim().isEmpty()) return ".MainActivity";
		raw = raw.trim();
		if (raw.startsWith(".")) return raw;
		if (raw.contains(".")) return raw;
		StringBuilder sb = new StringBuilder();
		boolean capitalizeNext = true;
		for (int i = 0; i < raw.length(); i++) {
			char c = raw.charAt(i);
			if (c == '_') { capitalizeNext = true; }
			else if (capitalizeNext) {
				sb.append(Character.toUpperCase(c));
				capitalizeNext = false;
			} else sb.append(c);
		}
		String camel = sb.toString();
		if (!camel.endsWith("Activity")) camel = camel + "Activity";
		return "." + camel;
	}
	
	// =====================================================================
	// Auto-register activities (disk scan)
	// =====================================================================
	
	public AndroidManifestGenerator autoRegisterActivities(String sc_id) {
		try {
			Set<String> existingSimple = new HashSet<String>();
			for (int i = 0; i < activities.size(); i++) {
				Object name = activities.get(i).get("name");
				if (name != null) {
					String s = simpleComponentName(String.valueOf(name));
					if (s.length() > 0) existingSimple.add(s);
				}
			}
			
			List<String> list = new ArrayList<String>();
			
			collectActivityNamesFromJsonFile(
			new File(FileUtil.getExternalStorageDir()
			+ "/.blacklogics/data/" + sc_id + "/java/"), list);
			
			File javaDir = new File(FileUtil.getExternalStorageDir()
			+ "/.blacklogics/data/" + sc_id + "/files/java/");
			if (javaDir.exists() && javaDir.isDirectory()) {
				File[] kids = javaDir.listFiles();
				if (kids != null) {
					for (int i = 0; i < kids.length; i++) {
						File f = kids[i];
						if (f == null || !f.isFile()) continue;
						String n = f.getName();
						if (n.endsWith(".java")) list.add(n.substring(0, n.length() - 5));
					}
				}
			}
			
			collectActivityNamesFromActivitiesConfig(sc_id, list);
			
			for (int i = 0; i < list.size(); i++) {
				String fullName = list.get(i);
				if (fullName == null) continue;
				fullName = fullName.trim();
				if (fullName.isEmpty()) continue;
				
				String className;
				int lastDot = fullName.lastIndexOf('.');
				className = (lastDot >= 0) ? fullName.substring(lastDot + 1) : fullName;
				if (className.isEmpty()) continue;
				
				String manifestName = "." + className;
				if (existingSimple.contains(className)
				|| find(activities, manifestName) != null) continue;
				
				Map<String, String> attrs = new HashMap<String, String>();
				attrs.put("exported", "false");
				attrs.put("configChanges", "orientation|keyboardHidden|screenSize");
				attrs.put("windowSoftInputMode", "adjustResize");
				
				Map<String, Object> activity = new HashMap<String, Object>();
				activity.put("name", manifestName);
				activity.put("attrs", attrs);
				activities.add(activity);
				existingSimple.add(className);
			}
		} catch (Exception e) { e.printStackTrace(); }
		return this;
	}
	
	private void collectActivityNamesFromJsonFile(File file, List<String> out) {
		try {
			if (file == null || !file.exists() || !file.isFile()) return;
			String json = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
			if (json.trim().isEmpty()) return;
			List<String> list = new Gson().fromJson(json,
			new TypeToken<List<String>>() { }.getType());
			if (list == null) return;
			for (int i = 0; i < list.size(); i++) {
				String s = list.get(i);
				if (s != null && !s.trim().isEmpty()) out.add(s.trim());
			}
		} catch (Exception ignored) {}
	}
	
	private void collectActivityNamesFromActivitiesConfig(String sc_id, List<String> out) {
		try {
			File logic = new File(FileUtil.getExternalStorageDir()
			+ "/.blacklogics/data/" + sc_id + "/project_data");
			if (!logic.exists() || !logic.isFile()) return;
			String raw = new String(Files.readAllBytes(logic.toPath()), StandardCharsets.UTF_8);
			if (raw.trim().isEmpty()) return;
			JSONObject root = new JSONObject(raw);
			if (!root.has("activities_config")) return;
			String encoded = root.optString("activities_config", "");
			if (encoded == null || encoded.trim().isEmpty()) return;
			String decoded = new String(Base64.getDecoder().decode(encoded.trim()),
			StandardCharsets.UTF_8);
			Map<String, Object> map = new Gson().fromJson(decoded,
			new TypeToken<Map<String, Object>>() { }.getType());
			if (map == null) return;
			for (String key : map.keySet()) {
				if (key == null || key.trim().isEmpty()) continue;
				String k = key.trim();
				if (!k.endsWith("Activity") && !k.equalsIgnoreCase("Main")
				&& !k.equalsIgnoreCase("Debug")) {
					if (k.equalsIgnoreCase("Main")) out.add("MainActivity");
					else if (Character.isUpperCase(k.charAt(0)))
					out.add(k.endsWith("Activity") ? k : k + "Activity");
					else out.add(k);
				} else out.add(k);
			}
		} catch (Exception ignored) {}
	}
	
	// =====================================================================
	// Manual permissions file
	// =====================================================================
	
	
	/**
* Register MyFirebaseMessagingService when FirebaseCloudMessage component is used.
* Class file is generated by ProjectBuilder via Lx.k().
*/	
	public AndroidManifestGenerator autoRegisterFirebaseMessagingService(String sc_id) {
		if (sc_id == null || sc_id.trim().isEmpty()) return this;
		boolean needsFcm = false;
		try {
			ly lyObj = ma.b(sc_id);
			lw lwObj = ma.a(sc_id, true);
			if (lyObj != null && lwObj != null) {
				ArrayList<ProjectFileBean> actList = lyObj.a();
				if (actList != null) {
					for (int i = 0; i < actList.size(); i++) {
						ProjectFileBean bean = actList.get(i);
						if (bean == null) continue;
						ArrayList<ComponentBean> comps = lwObj.k(bean.getJavaName());
						if (comps == null) continue;
						for (int j = 0; j < comps.size(); j++) {
							ComponentBean cb = comps.get(j);
							if (cb == null) continue;
							if (cb.type == 30) {
								needsFcm = true;
								break;
							}
						}
						if (needsFcm) break;
					}
				}
			}
		} catch (Throwable t) {
			t.printStackTrace();
		}
		if (!needsFcm) {
			try {
				Set<String> types = new HashSet<String>();
				collectTypesFromProjectLogic(sc_id, types, "ManifestFCM");
				if (types.contains("FirebaseCloudMessage")
				|| types.contains("FirebaseMessaging")
				|| types.contains("Cloud Message")) {
					needsFcm = true;
				}
			} catch (Throwable ignore) {}
		}
		if (!needsFcm) return this;
		
		flagFirebase = true;
		flagGms = true;
		addPermission("android.permission.INTERNET");
		addPermission("android.permission.ACCESS_NETWORK_STATE");
		addPermission("android.permission.POST_NOTIFICATIONS");
		addPermission("com.google.android.c2dm.permission.RECEIVE");
		
		Map<String, String> attrs = new HashMap<String, String>();
		attrs.put("exported", "false");
		attrs.put("intentFilterAction", "com.google.firebase.MESSAGING_EVENT");
		addService(".MyFirebaseMessagingService", attrs);
		return this;
	}
	
	public AndroidManifestGenerator autoRegisterPermissions(String sc_id) {
		try {
			File file = new File(FileUtil.getExternalStorageDir()
			+ "/.blacklogics/data/" + sc_id + "/permission");
			if (!file.exists() || !file.isFile()) return this;
			String json = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
			if (json.trim().isEmpty()) return this;
			List<String> list = new Gson().fromJson(json,
			new TypeToken<List<String>>() { }.getType());
			if (list == null) return this;
			for (int i = 0; i < list.size(); i++) {
				String permission = list.get(i);
				if (permission == null) continue;
				permission = permission.trim();
				if (permission.isEmpty()) continue;
				addPermission(permission);
			}
		} catch (Exception e) { e.printStackTrace(); }
		return this;
	}
	
	public AndroidManifestGenerator autoRegisterServices(String sc_id) {
		try {
			File file = new File(FileUtil.getExternalStorageDir()
			+ "/.blacklogics/data/" + sc_id + "/service");
			if (!file.exists() || !file.isFile()) return this;
			String json = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
			if (json.trim().isEmpty()) return this;
			List<String> list = new Gson().fromJson(json,
			new TypeToken<List<String>>() { }.getType());
			if (list == null) return this;
			
			Set<String> existingNames = new HashSet<String>();
			for (int i = 0; i < services.size(); i++) {
				String name = (String) services.get(i).get("name");
				if (name != null) existingNames.add(name);
			}
			
			for (int i = 0; i < list.size(); i++) {
				String fullName = list.get(i);
				if (fullName == null) continue;
				fullName = fullName.trim();
				if (fullName.isEmpty()) continue;
				String className;
				int lastDot = fullName.lastIndexOf('.');
				className = (lastDot >= 0) ? fullName.substring(lastDot + 1) : fullName;
				if (className.isEmpty()) continue;
				String manifestName = "." + className;
				if (existingNames.contains(manifestName)) continue;
				Map<String, String> attrs = new HashMap<String, String>();
				Map<String, Object> service = new HashMap<String, Object>();
				service.put("name", manifestName);
				service.put("attrs", attrs);
				services.add(service);
				existingNames.add(manifestName);
			}
		} catch (Exception e) { e.printStackTrace(); }
		return this;
	}
	
	public AndroidManifestGenerator registerDefaultDebugActivity() {
		String debugName = ".DebugActivity";
		if (find(activities, debugName) != null) return this;
		Map<String, String> attrs = new HashMap<String, String>();
		attrs.put("screenOrientation", "portrait");
		attrs.put("theme", "@style/AppTheme.DebugActivity");
		attrs.put("exported", "false");
		Map<String, Object> activity = new HashMap<String, Object>();
		activity.put("name", debugName);
		activity.put("attrs", attrs);
		activities.add(activity);
		return this;
	}
	
	public AndroidManifestGenerator applyCustomAppComponents(String sc_id) {
		try {
			File file = new File(FileUtil.getExternalStorageDir()
			+ "/.blacklogics/data/" + sc_id
			+ "/Injection/androidmanifest/app_components.txt");
			if (!file.exists() || !file.isFile()) {
				customAppComponentsXml = null;
				return this;
			}
			String content = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
			if (content == null || content.trim().isEmpty()) {
				customAppComponentsXml = null;
				return this;
			}
			customAppComponentsXml = content.trim();
		} catch (Exception e) {
			e.printStackTrace();
			customAppComponentsXml = null;
		}
		return this;
	}
	
	private void applyProjectSettings() {
		try {
			if (this.sc_id == null || this.sc_id.trim().isEmpty()) return;
			File settingsFile = new File("/storage/emulated/0/.blacklogics/data/"
			+ this.sc_id.trim() + "/settings");
			if (!settingsFile.exists()) return;
			ProjectSettingsManager ps = new ProjectSettingsManager(this.sc_id.trim());
			ps.load(null);
			String cls = ps.getApplicationClassName();
			if (cls != null && !cls.trim().isEmpty()) this.applicationClassName = cls.trim();
		} catch (Throwable t) { t.printStackTrace(); }
	}
	
	// =====================================================================
	// Component permissions (auto from project_logic.bin + BlockStorage)
	// =====================================================================
	
	private static final String[] PERM_STORAGE = {
		"android.permission.READ_EXTERNAL_STORAGE",
		"android.permission.WRITE_EXTERNAL_STORAGE",
		"android.permission.READ_MEDIA_IMAGES",
		"android.permission.READ_MEDIA_VIDEO",
		"android.permission.READ_MEDIA_AUDIO"
	};
	
	private static final String[] PERM_NET = {
		"android.permission.INTERNET",
		"android.permission.ACCESS_NETWORK_STATE"
	};
	
	private static final Map<String, String[]> COMPONENT_PERMISSIONS =
	new HashMap<String, String[]>();
	
	static {
		COMPONENT_PERMISSIONS.put("FilePicker",
		concat(PERM_STORAGE, new String[]{"android.permission.MANAGE_EXTERNAL_STORAGE"}));
		COMPONENT_PERMISSIONS.put("Camera",
		concat(new String[]{"android.permission.CAMERA"}, PERM_STORAGE));
		COMPONENT_PERMISSIONS.put("Camera2 API",
		new String[]{"android.permission.CAMERA"});
		COMPONENT_PERMISSIONS.put("FirebaseDB", PERM_NET);
		COMPONENT_PERMISSIONS.put("FirebaseAuth", PERM_NET);
		COMPONENT_PERMISSIONS.put("FirebaseStorage", concat(PERM_NET, PERM_STORAGE));
		COMPONENT_PERMISSIONS.put("InterstitialAd", PERM_NET);
		COMPONENT_PERMISSIONS.put("DownloadManager", concat(PERM_NET, PERM_STORAGE));
		COMPONENT_PERMISSIONS.put("ConnectivityManager",
		new String[]{"android.permission.ACCESS_NETWORK_STATE"});
		COMPONENT_PERMISSIONS.put("LocationManager",
		new String[]{
			"android.permission.ACCESS_FINE_LOCATION",
			"android.permission.ACCESS_COARSE_LOCATION"});
		COMPONENT_PERMISSIONS.put("Vibrator",
		new String[]{"android.permission.VIBRATE"});
		COMPONENT_PERMISSIONS.put("PowerManager",
		new String[]{"android.permission.WAKE_LOCK"});
		COMPONENT_PERMISSIONS.put("TelephonyManager",
		new String[]{"android.permission.READ_PHONE_STATE"});
		COMPONENT_PERMISSIONS.put("AccountManager",
		new String[]{"android.permission.GET_ACCOUNTS"});
		COMPONENT_PERMISSIONS.put("Notification",
		new String[]{"android.permission.POST_NOTIFICATIONS"});
		COMPONENT_PERMISSIONS.put("RequestNetwork", PERM_NET);
		COMPONENT_PERMISSIONS.put("FirebaseCloudMessage", PERM_NET);
		COMPONENT_PERMISSIONS.put("FirebaseMessaging", PERM_NET);
		COMPONENT_PERMISSIONS.put("FirebasePhoneAuth", PERM_NET);
		COMPONENT_PERMISSIONS.put("FirebaseGoogleLogin", PERM_NET);
		COMPONENT_PERMISSIONS.put("RewardedVideoAd", PERM_NET);
		COMPONENT_PERMISSIONS.put("SpeechToText",
		new String[]{
			"android.permission.RECORD_AUDIO",
			"android.permission.INTERNET"});
		COMPONENT_PERMISSIONS.put("BluetoothConnect",
		new String[]{
			"android.permission.BLUETOOTH",
			"android.permission.BLUETOOTH_ADMIN",
			"android.permission.BLUETOOTH_CONNECT",
			"android.permission.BLUETOOTH_SCAN"});
		COMPONENT_PERMISSIONS.put("BluetoothAdapter",
		new String[]{
			"android.permission.BLUETOOTH",
			"android.permission.BLUETOOTH_ADMIN",
			"android.permission.BLUETOOTH_CONNECT",
			"android.permission.BLUETOOTH_SCAN"});
	}
	
	private static String[] concat(String[] a, String[] b) {
		String[] r = new String[a.length + b.length];
		System.arraycopy(a, 0, r, 0, a.length);
		System.arraycopy(b, 0, r, a.length, b.length);
		return r;
	}
	
	private void collectTypesFromProjectLogic(String sc_id, Set<String> out, String tag) {
		try {
			File f = new File("/storage/emulated/0/.blacklogics/data/" + sc_id
			+ "/project_logic.bin");
			if (!f.exists() || f.length() == 0) return;
			byte[] decoded = android.util.Base64.decode(
			Files.readAllBytes(f.toPath()), android.util.Base64.DEFAULT);
			com.google.gson.JsonElement rootEl = new com.google.gson.JsonParser()
			.parse(new String(decoded, StandardCharsets.UTF_8));
			if (rootEl == null || !rootEl.isJsonObject()) return;
			com.google.gson.JsonElement comps =
			rootEl.getAsJsonObject().get("components");
			if (comps == null || !comps.isJsonObject()) return;
			for (Map.Entry<String, com.google.gson.JsonElement> act
			: comps.getAsJsonObject().entrySet()) {
				if (act.getValue() == null || !act.getValue().isJsonArray()) continue;
				for (com.google.gson.JsonElement item : act.getValue().getAsJsonArray()) {
					if (item == null || !item.isJsonObject()) continue;
					com.google.gson.JsonElement n =
					item.getAsJsonObject().get("componentName");
					if (n != null && n.isJsonPrimitive()) out.add(n.getAsString());
				}
			}
		} catch (Throwable t) {
			android.util.Log.d(tag, "project_logic read failed: " + t);
		}
	}
	
	private void collectTypesFromBlockStorage(String sc_id, Set<String> out, String tag) {
		try {
			BlockStorage.setScId(sc_id);
			Object[] all = BlockStorage.readAll();
			if (all == null || all.length < 3 || !(all[2] instanceof Map)) return;
			for (Object listObj : ((Map<?, ?>) all[2]).values()) {
				if (!(listObj instanceof List)) continue;
				for (Object o : (List<?>) listObj) {
					if (!(o instanceof ComponentData)) continue;
					ComponentData d = (ComponentData) o;
					if (d.extraData != null && d.extraData.length() > 0) out.add(d.extraData);
					try {
						String byType = ComponentBean.getComponentTypeName(d.type);
						if (byType != null && byType.length() > 0) out.add(byType);
					} catch (Throwable ignored) {}
				}
			}
		} catch (Throwable t) {
			android.util.Log.d(tag, "BlockStorage read failed: " + t);
		}
	}
	
	public AndroidManifestGenerator autoRegisterComponentPermissions(String sc_id) {
		needsFileProvider = false;
		if (sc_id == null || sc_id.trim().isEmpty()) return this;
		sc_id = sc_id.trim();
		final String TAG = "ManifestPerm";
		try {
			Set<String> types = new HashSet<String>();
			collectTypesFromProjectLogic(sc_id, types, TAG);
			collectTypesFromBlockStorage(sc_id, types, TAG);
			for (String typeName : types) {
				if ("Camera".equals(typeName)) needsFileProvider = true;
				String[] perms = COMPONENT_PERMISSIONS.get(typeName);
				if (perms == null) continue;
				for (int i = 0; i < perms.length; i++) addPermission(perms[i]);
			}
		} catch (Throwable t) { t.printStackTrace(); }
		return this;
	}
	
	// =====================================================================
	// generate(sc_id) — ALL logic (legacy es/ly + disk)
	// =====================================================================
	
	public String generate(String sc_id) {
		if (sc_id != null && !sc_id.trim().isEmpty()) {
			this.sc_id = sc_id.trim();
		}
		
		if (this.sc_id != null) {
			try {
				this.useAndroidX =
				com.nexusteam.blacklogics.manager.ProjectCompatResolver
				.isAndroidXEnabled(this.sc_id);
			} catch (Throwable ignored) {}
		}
		
		// 1. Load previous state
		if (this.sc_id != null) {
			loadState(this.sc_id);
		}
		
		// 2. LEGACY: es flags from ProjectLibraryBean + ly + lw
		if (this.sc_id != null) {
			try {
				ly lyObj = ma.b(this.sc_id);
				lz lzObj = ma.d(this.sc_id);
				lw lwObj = ma.a(this.sc_id, true);
				if (lyObj != null) {
					populateEsFlagsFromLegacy(lyObj, lwObj, lzObj);
					applyLegacyProjectFileBeanAttrs(lyObj, lzObj);
				}
			} catch (Throwable t) {
				t.printStackTrace();
			}
		}
		
		// 3. Auto-register from disk
		if (this.sc_id != null) {
			autoRegisterActivities(this.sc_id);
			autoRegisterPermissions(this.sc_id);
			autoRegisterComponentPermissions(this.sc_id);
			autoRegisterServices(this.sc_id);
			autoRegisterFirebaseMessagingService(this.sc_id);
			// Project settings -> "Enable logging": OFF ho to DebugActivity (logcat screen)
			// manifest me nahi jaati.
			if (isLoggingEnabled()) registerDefaultDebugActivity();
			applyCustomAppComponents(this.sc_id);
			applyProjectSettings();
			applyManifestInjection(this.sc_id);
		}
		
		// 4. Defaults
		if (packageName == null || packageName.trim().isEmpty()) packageName = "com.my.app";
		if (appIcon == null || appIcon.trim().isEmpty()) appIcon = "@drawable/app_icon";
		if (themeColor == null || themeColor.trim().isEmpty()) themeColor = "AppTheme";
		if (applicationClassName == null || applicationClassName.trim().isEmpty())
		applicationClassName = ".BlackApplication";
		
		// 5. Build XML (same as before)
		return buildXml();
	}
	
	public String generate() {
		return generate(this.sc_id);
	}
	
	/**
* Backward-compatible wrapper — same as generate(sc_id).
* Old code (AndroidManifestEditorActivity, SourceCodeGenerator) ise call karta hai.
*/	
	public String generateFull(String sc_id) {
		return generate(sc_id);
	}
	
	
	/**
* Apply Injection/androidmanifest/* written by the Manifest Manager UI:
*   permissions.json, application_attrs.json, activities.json, activity_attrs.json
*/	
	private void applyManifestInjection(String sc_id) {
		if (sc_id == null || sc_id.trim().isEmpty()) return;
		try {
			// Permissions
			java.util.List<String> perms = ManifestStore.loadPermissions(sc_id);
			for (int i = 0; i < perms.size(); i++) {
				addPermission(perms.get(i));
			}
			
			// Application attributes
			java.util.List<ManifestStore.Attr> appAttrs = ManifestStore.loadAttrs(sc_id);
			for (int i = 0; i < appAttrs.size(); i++) {
				ManifestStore.Attr a = appAttrs.get(i);
				if (a == null || a.name == null) continue;
				String key = a.name.trim();
				if (key.startsWith("android:")) key = key.substring(8);
				if (key.length() == 0) continue;
				setAttribute(key, a.value != null ? a.value : "");
			}
			
			// Explicit activities list
			java.util.List<String> acts = ManifestStore.loadActivities(sc_id);
			for (int i = 0; i < acts.size(); i++) {
				String name = acts.get(i);
				if (name == null || name.trim().isEmpty()) continue;
				java.util.Map<String, String> attrs = new java.util.HashMap<String, String>();
				java.util.List<ManifestStore.Attr> actAttrs = ManifestStore.loadActivityAttrs(sc_id, name);
				for (int j = 0; j < actAttrs.size(); j++) {
					ManifestStore.Attr a = actAttrs.get(j);
					if (a == null || a.name == null) continue;
					String key = a.name.trim();
					if (key.startsWith("android:")) key = key.substring(8);
					if (key.length() == 0) continue;
					attrs.put(key, a.value != null ? a.value : "");
				}
				addActivity(name, attrs);
			}
			
			// Activity attrs for activities not in the explicit list (still apply if present)
			java.util.Map<String, java.util.List<ManifestStore.Attr>> all =
			ManifestStore.loadAllActivityAttrs(sc_id);
			for (java.util.Map.Entry<String, java.util.List<ManifestStore.Attr>> e : all.entrySet()) {
				String name = e.getKey();
				if (name == null) continue;
				java.util.Map<String, String> attrs = new java.util.HashMap<String, String>();
				java.util.List<ManifestStore.Attr> list = e.getValue();
				if (list == null) continue;
				for (int j = 0; j < list.size(); j++) {
					ManifestStore.Attr a = list.get(j);
					if (a == null || a.name == null) continue;
					String key = a.name.trim();
					if (key.startsWith("android:")) key = key.substring(8);
					if (key.length() == 0) continue;
					attrs.put(key, a.value != null ? a.value : "");
				}
				addActivity(name, attrs);
			}
		} catch (Throwable t) {
			t.printStackTrace();
		}
	}
	
	/**
* targetSdkVersion of this project (gradle / project settings), used for the attributes that
* only exist on newer platforms. Falls back to 34 when the project is not loaded.
*/	
	/** Project settings -> "Allow backup". */
	private boolean isAllowBackup() {
		try {
			if (sc_id != null && !sc_id.trim().isEmpty() && loadedContext != null) {
				com.nexusteam.blacklogics.manager.ProjectSettingsManager s =
						new com.nexusteam.blacklogics.manager.ProjectSettingsManager(sc_id);
				s.load(loadedContext);
				return s.isBackupEnabled();
			}
		} catch (Throwable ignored) {
		}
		return true;
	}

	/** Project settings -> "Enable logging". */
	private boolean isLoggingEnabled() {
		try {
			if (sc_id != null && !sc_id.trim().isEmpty() && loadedContext != null) {
				com.nexusteam.blacklogics.manager.ProjectSettingsManager s =
						new com.nexusteam.blacklogics.manager.ProjectSettingsManager(sc_id);
				s.load(loadedContext);
				return s.isEnableLogging();
			}
		} catch (Throwable ignored) {
		}
		return true;
	}

	/** Build settings -> "Don't include http-legacy-28.dex". */
	private boolean isNoHttpLegacy() {
		try {
			if (sc_id != null && !sc_id.trim().isEmpty()) {
				com.nexusteam.blacklogics.model.BuildSettings bs =
						new com.nexusteam.blacklogics.model.BuildSettings(sc_id);
				com.nexusteam.blacklogics.bean.BuildSettingsConfig c = bs.loadConfig();
				return c != null && c.isNoHttpLegacy();
			}
		} catch (Throwable ignored) {
		}
		return false;
	}

	private int resolveTargetSdk() {
		int target = 34;
		try {
			if (sc_id != null && loadedContext != null) {
				com.nexusteam.blacklogics.manager.ProjectSettingsManager s =
				new com.nexusteam.blacklogics.manager.ProjectSettingsManager(sc_id);
				s.load(loadedContext);
				target = s.getTargetSdk();
			}
		} catch (Throwable ignored) {
		}
		return target;
	}
	
	private String buildXml() {
		StringBuilder xml = new StringBuilder();
		xml.append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n");
		xml.append("<manifest\n");
		xml.append("    xmlns:android=\"http://schemas.android.com/apk/res/android\"\n");
		xml.append("    package=\"").append(safe(packageName)).append("\">\n\n");
		
		if (!permissions.isEmpty()) {
			for (String permission : permissions) {
				xml.append("    <uses-permission android:name=\"")
				.append(safe(permission)).append("\" />\n");
			}
			xml.append("\n");
		} else {
			// Sketchware Pro always ships at least these two (every generated app talks to the
			// network); before this the default manifest had no <uses-permission> at all.
			xml.append("    <uses-permission android:name=\"android.permission.INTERNET\" />\n");
			xml.append("    <uses-permission android:name=\"android.permission.ACCESS_NETWORK_STATE\" />\n\n");
		}
		
		// <queries> — Android 11+ package visibility, the same block Sketchware Pro emits
		// (text-to-speech, speech recognition, browser / custom tabs).
		xml.append("    <queries>\n");
		xml.append("        <intent>\n");
		xml.append("            <action android:name=\"android.intent.action.TTS_SERVICE\" />\n");
		xml.append("        </intent>\n");
		xml.append("        <intent>\n");
		xml.append("            <action android:name=\"android.speech.RecognitionService\" />\n");
		xml.append("        </intent>\n");
		xml.append("        <intent>\n");
		xml.append("            <action android:name=\"android.intent.action.VIEW\" />\n");
		xml.append("            <category android:name=\"android.intent.category.BROWSABLE\" />\n");
		xml.append("            <data android:scheme=\"https\" />\n");
		xml.append("        </intent>\n");
		xml.append("        <intent>\n");
		xml.append("            <action android:name=\"android.support.customtabs.action.CustomTabsService\" />\n");
		xml.append("        </intent>\n");
		xml.append("    </queries>\n\n");
		
		xml.append("    <application\n");
		xml.append("        android:allowBackup=\"")
				.append(isAllowBackup() ? "true" : "false").append("\"\n");
		xml.append("        android:icon=\"").append(safe(appIcon)).append("\"\n");
		xml.append("        android:label=\"@string/app_name\"\n");
		xml.append("        android:name=\"").append(safe(applicationClassName)).append("\"\n");
		xml.append("        android:theme=\"@style/").append(safe(themeColor)).append("\"\n");
		if (resolveTargetSdk() >= 28) {
			xml.append("        android:requestLegacyExternalStorage=\"true\"\n");
		}
		xml.append("        android:usesCleartextTraffic=\"true\"");
		
		if (!attributes.isEmpty()) {
			xml.append("\n");
			int i = 0;
			for (Map.Entry<String, String> entry : attributes.entrySet()) {
				xml.append("        android:").append(entry.getKey())
				.append("=\"").append(safe(entry.getValue())).append("\"");
				if (i < attributes.size() - 1) xml.append("\n");
				i++;
			}
		}
		xml.append(">\n\n");
		
		// Resolve launcher
		String finalLauncher = null;
		String launcherFromPath = getLauncherActivityFromPath();
		if (launcherFromPath != null && !launcherFromPath.trim().isEmpty()) {
			String resolved = resolveActivityName(launcherFromPath.trim());
			if (activityExists(resolved)) finalLauncher = resolved;
		}
		if (finalLauncher == null && launcherActivity != null
		&& !launcherActivity.trim().isEmpty()) {
			if (activityExists(launcherActivity)) finalLauncher = launcherActivity;
		}
		if (finalLauncher == null) {
			for (int i = 0; i < activities.size(); i++) {
				Object n = activities.get(i).get("name");
				if (n != null && simpleComponentName(String.valueOf(n))
				.equalsIgnoreCase("MainActivity")) {
					finalLauncher = String.valueOf(n);
					break;
				}
			}
		}
		
		// Clear exported on all
		for (int i = 0; i < activities.size(); i++) {
			Object attrsObj = activities.get(i).get("attrs");
			if (attrsObj instanceof Map) {
				@SuppressWarnings("unchecked")
				Map<String, String> a = (Map<String, String>) attrsObj;
				a.put("exported", "false");
			}
		}
		
		// Activities
		for (int i = 0; i < activities.size(); i++) {
			Map<String, Object> activity = activities.get(i);
			String name = (String) activity.get("name");
			Object attrsObj = activity.get("attrs");
			Map<String, String> attrs = null;
			if (attrsObj instanceof Map) {
				@SuppressWarnings("unchecked")
				Map<String, String> m = (Map<String, String>) attrsObj;
				attrs = m;
			}
			boolean isLauncher = finalLauncher != null
			&& name != null && name.equals(finalLauncher);
			if (isLauncher) {
				attrs = (attrs != null) ? new HashMap<String, String>(attrs)
				: new HashMap<String, String>();
				attrs.put("exported", "true");
				// Sketchware Pro's default set: a rotated / resized / multi-window launch must not
				// recreate the activity and lose state.
				if (!attrs.containsKey("configChanges"))
				attrs.put("configChanges",
				"orientation|screenSize|keyboardHidden|smallestScreenSize|screenLayout");
				if (!attrs.containsKey("hardwareAccelerated"))
				attrs.put("hardwareAccelerated", "true");
				if (!attrs.containsKey("windowSoftInputMode"))
				attrs.put("windowSoftInputMode", "adjustResize");
			} else {
				if (attrs == null) attrs = new HashMap<String, String>();
				attrs.put("exported", "false");
			}
			xml.append("        <activity\n");
			xml.append("            android:name=\"").append(safe(name)).append("\"");
			for (Map.Entry<String, String> entry : attrs.entrySet()) {
				xml.append("\n            android:").append(entry.getKey())
				.append("=\"").append(safe(entry.getValue())).append("\"");
			}
			if (isLauncher) {
				xml.append(">\n");
				xml.append("            <intent-filter>\n");
				xml.append("                <action android:name=\"android.intent.action.MAIN\" />\n");
				xml.append("                <category android:name=\"android.intent.category.LAUNCHER\" />\n");
				xml.append("            </intent-filter>\n");
				xml.append("        </activity>\n");
			} else xml.append(" />\n");
			xml.append("\n");
		}
		
		// Services
		for (int i = 0; i < services.size(); i++) {
			Map<String, Object> service = services.get(i);
			String name = (String) service.get("name");
			Object attrsObj = service.get("attrs");
			String intentFilterAction = null;
			xml.append("        <service\n");
			xml.append("            android:name=\"").append(safe(name)).append("\"");
			if (attrsObj instanceof Map) {
				@SuppressWarnings("unchecked")
				Map<String, String> attrs = (Map<String, String>) attrsObj;
				for (Map.Entry<String, String> entry : attrs.entrySet()) {
					if ("intentFilterAction".equals(entry.getKey())) {
						intentFilterAction = entry.getValue();
						continue;
					}
					xml.append("\n            android:").append(entry.getKey())
					.append("=\"").append(safe(entry.getValue())).append("\"");
				}
			}
			if (intentFilterAction != null && intentFilterAction.length() > 0) {
				xml.append(">\n");
				xml.append("            <intent-filter>\n");
				xml.append("                <action android:name=\"")
				.append(safe(intentFilterAction)).append("\" />\n");
				xml.append("            </intent-filter>\n");
				xml.append("        </service>\n\n");
			} else {
				xml.append(" />\n\n");
			}
		}
		
		// Receivers
		for (int i = 0; i < receivers.size(); i++) {
			Map<String, Object> receiver = receivers.get(i);
			String name = (String) receiver.get("name");
			Object attrsObj = receiver.get("attrs");
			xml.append("        <receiver\n");
			xml.append("            android:name=\"").append(safe(name)).append("\"");
			if (attrsObj instanceof Map) {
				@SuppressWarnings("unchecked")
				Map<String, String> attrs = (Map<String, String>) attrsObj;
				for (Map.Entry<String, String> entry : attrs.entrySet()) {
					xml.append("\n            android:").append(entry.getKey())
					.append("=\"").append(safe(entry.getValue())).append("\"");
				}
			}
			xml.append(" />\n\n");
		}
		
		// Google services (he.java logic): AdActivity, gms version, FirebaseInitProvider, Maps key
		appendGoogleServicesComponents(xml);
		
		// FileProvider (legacy flagFileProvider or needsFileProvider)
		boolean providerNeeded = needsFileProvider || flagFileProvider;
		if (providerNeeded && (useAndroidX || flagAndroidX)
		&& (customAppComponentsXml == null
		|| !customAppComponentsXml.contains("FileProvider"))) {
			String fpClass = (useAndroidX || flagAndroidX)
			? "androidx.core.content.FileProvider"
			: "android.support.v4.content.FileProvider";
			xml.append("        <provider\n");
			xml.append("            android:name=\"").append(fpClass).append("\"\n");
			xml.append("            android:authorities=\"").append(safe(packageName)).append(".provider\"\n");
			xml.append("            android:exported=\"false\"\n");
			xml.append("            android:grantUriPermissions=\"true\">\n");
			xml.append("            <meta-data\n");
			xml.append("                android:name=\"android.support.FILE_PROVIDER_PATHS\"\n");
			xml.append("                android:resource=\"@xml/provider_paths\" />\n");
			xml.append("        </provider>\n\n");
		}
		
		// Custom
		if (customAppComponentsXml != null && !customAppComponentsXml.trim().isEmpty()) {
			xml.append(customAppComponentsXml);
			xml.append("\n\n");
		}
		
		// ---- Build Settings: "Don't include http-legacy-28.dex" ----
		// OFF (default) -> apache http legacy library manifest me jaati hai (purane devices
		// ke liye zaroori). ON -> nahi jaati.
		if (!isNoHttpLegacy()) {
			xml.append("        <uses-library\n");
			xml.append("            android:name=\"org.apache.http.legacy\"\n");
			xml.append("            android:required=\"false\" />\n\n");
		}

		xml.append("    </application>\n");
		xml.append("</manifest>\n");
		return xml.toString();
	}
	
	// =====================================================================
	// Google services components (he.java ka exact logic)
	// =====================================================================
	
	private boolean customHas(String token) {
		return customAppComponentsXml != null && customAppComponentsXml.contains(token);
	}
	
	/**
* he.java ke a()/b()/c() + AdActivity jaisa.
* Custom app_components.txt me already ho to duplicate nahi likhta.
*/	
	private void appendGoogleServicesComponents(StringBuilder xml) {
		// AdMob → AdActivity (he: this.c.m)
		if (flagAdmob && !customHas("com.google.android.gms.ads.AdActivity")) {
			xml.append("        <activity\n");
			xml.append("            android:name=\"com.google.android.gms.ads.AdActivity\"\n");
			xml.append("            android:configChanges=\"keyboard|keyboardHidden|orientation|screenLayout|uiMode|screenSize|smallestScreenSize\"\n");
			xml.append("            android:theme=\"@android:style/Theme.Translucent\"\n");
			xml.append("            android:exported=\"false\" />\n\n");
		}
		
		// AdMob → APPLICATION_ID (naye Mobile Ads SDK me zaroori). ManageAdmobActivity se set hota hai
		if (flagAdmob && !customHas("com.google.android.gms.ads.APPLICATION_ID")) {
			String appId = (admobAppId != null && admobAppId.length() > 0)
			? admobAppId : "ca-app-pub-3940256099942544~3347511713"; // Google sample/test App ID
			xml.append("        <meta-data\n");
			xml.append("            android:name=\"com.google.android.gms.ads.APPLICATION_ID\"\n");
			xml.append("            android:value=\"").append(safe(appId)).append("\" />\n\n");
		}
		
		// Firebase / AdMob / Maps → play services version (he: this.c.h)
		if (flagGms && !customHas("com.google.android.gms.version")) {
			xml.append("        <meta-data\n");
			xml.append("            android:name=\"com.google.android.gms.version\"\n");
			xml.append("            android:value=\"@integer/google_play_services_version\" />\n\n");
		}
		
		// Firebase → FirebaseInitProvider (he: this.c.l)
		if (flagFirebase && !customHas("FirebaseInitProvider")) {
			xml.append("        <provider\n");
			xml.append("            android:name=\"com.google.firebase.provider.FirebaseInitProvider\"\n");
			xml.append("            android:authorities=\"").append(safe(packageName)).append(".firebaseinitprovider\"\n");
			xml.append("            android:exported=\"false\"\n");
			xml.append("            android:initOrder=\"100\" />\n\n");
		}
		
		// Firebase → ComponentDiscoveryService + registrar meta-data.
		// Gradle build me ye entries har AAR ke apne manifest se aati hain aur manifest merger
		// unhe jod deta hai. Ye IDE khud manifest likhta hai aur AAR ka manifest merge nahi hota,
		// isliye inhe yahan emit karna padta hai. Inke bina FirebaseApp ban jaata hai par uske
		// andar koi Firebase SDK register nahi hota, aur FirebaseDatabase.getInstance()
		// "Firebase Database component is not present." pe Activity construction me crash karta hai.
		if (flagFirebase && !customHas("ComponentDiscoveryService")) {
			xml.append("        <service\n");
			xml.append("            android:name=\"com.google.firebase.components.ComponentDiscoveryService\"\n");
			xml.append("            android:directBootAware=\"true\"\n");
			xml.append("            android:exported=\"false\">\n");
			appendFirebaseRegistrar(xml, "com.google.firebase.auth.FirebaseAuthRegistrar");
			appendFirebaseRegistrar(xml, "com.google.firebase.database.DatabaseRegistrar");
			appendFirebaseRegistrar(xml, "com.google.firebase.storage.StorageRegistrar");
			// FCM: messaging ka registrar installations par depend karta hai, isliye dono saath.
			appendFirebaseRegistrar(xml, "com.google.firebase.messaging.FirebaseMessagingRegistrar");
			appendFirebaseRegistrar(xml, "com.google.firebase.installations.FirebaseInstallationsRegistrar");
			xml.append("        </service>\n\n");
		}
		
		// Maps → API key (he: this.c.o). Value secrets.xml (GoogleSecretsSupport) se aati hai
		if (flagMaps && !customHas("com.google.android.geo.API_KEY")) {
			xml.append("        <meta-data\n");
			xml.append("            android:name=\"com.google.android.geo.API_KEY\"\n");
			xml.append("            android:value=\"").append("@string/google_maps_key").append("\" />\n\n");
		}
	}
	
	/** ComponentDiscoveryService ke andar ek registrar meta-data entry. */
	private void appendFirebaseRegistrar(StringBuilder xml, String registrarClass) {
		xml.append("            <meta-data\n");
		xml.append("                android:name=\"com.google.firebase.components:")
		.append(safe(registrarClass)).append("\"\n");
		xml.append("                android:value=\"com.google.firebase.components.ComponentRegistrar\" />\n");
	}
	
	// =====================================================================
	// Load state only
	// =====================================================================
	
	private void loadState(String sc_id) {
		try {
			File dir = new File(FileUtil.getExternalStorageDir()
			+ "/.blacklogics/data/" + sc_id);
			File file = new File(dir, "project_data");
			if (!file.exists()) return;
			
			JSONObject json = new JSONObject(new String(
			Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));
			if (!json.has("manifest_data")) return;
			
			String decoded = new String(
			Base64.getDecoder().decode(json.getString("manifest_data")),
			StandardCharsets.UTF_8);
			if (decoded == null || decoded.trim().isEmpty()) return;
			
			Map<String, Object> data = new Gson().fromJson(decoded,
			new TypeToken<Map<String, Object>>() { }.getType());
			
			Object manifestObj = data.get("manifest");
			if (!(manifestObj instanceof Map)) return;
			
			@SuppressWarnings("unchecked")
			Map<String, Object> manifest = (Map<String, Object>) manifestObj;
			
			if (manifest.get("package") != null) packageName = (String) manifest.get("package");
			if (manifest.get("appName") != null) appName = (String) manifest.get("appName");
			if (manifest.get("appIcon") != null) appIcon = (String) manifest.get("appIcon");
			if (manifest.get("themeColor") != null) themeColor = (String) manifest.get("themeColor");
			if (manifest.get("applicationClassName") != null) {
				Object raw = manifest.get("applicationClassName");
				if (raw instanceof String && !((String) raw).trim().isEmpty())
				applicationClassName = ((String) raw).trim();
			}
			if (manifest.get("launcher") != null) launcherActivity = (String) manifest.get("launcher");
			
			Object activitiesObj = manifest.get("activities");
			if (activitiesObj instanceof List) {
				@SuppressWarnings("unchecked")
				List<Map<String, Object>> acts = (List<Map<String, Object>>) activitiesObj;
				for (int i = 0; i < acts.size(); i++) {
					Map<String, Object> act = acts.get(i);
					if (act == null) continue;
					Object name = act.get("name");
					if (name == null) continue;
					@SuppressWarnings("unchecked")
					Map<String, String> a = (Map<String, String>) act.get("attrs");
					addActivity(String.valueOf(name), a);
				}
			}
			
			Object servicesObj = manifest.get("services");
			if (servicesObj instanceof List) {
				@SuppressWarnings("unchecked")
				List<Map<String, Object>> svcs = (List<Map<String, Object>>) servicesObj;
				for (int i = 0; i < svcs.size(); i++) {
					Map<String, Object> svc = svcs.get(i);
					if (svc == null) continue;
					String name = (String) svc.get("name");
					if (name == null) continue;
					@SuppressWarnings("unchecked")
					Map<String, String> a = (Map<String, String>) svc.get("attrs");
					addService(name, a);
				}
			}
			
			Object receiversObj = manifest.get("receivers");
			if (receiversObj instanceof List) {
				@SuppressWarnings("unchecked")
				List<Map<String, Object>> recvs = (List<Map<String, Object>>) receiversObj;
				for (int i = 0; i < recvs.size(); i++) {
					Map<String, Object> rec = recvs.get(i);
					if (rec == null) continue;
					String name = (String) rec.get("name");
					if (name == null) continue;
					@SuppressWarnings("unchecked")
					Map<String, String> a = (Map<String, String>) rec.get("attrs");
					addReceiver(name, a);
				}
			}
			
			Object permissionsObj = manifest.get("permissions");
			if (permissionsObj instanceof List) {
				@SuppressWarnings("unchecked")
				List<String> perms = (List<String>) permissionsObj;
				for (int i = 0; i < perms.size(); i++) addPermission(perms.get(i));
			}
			
			Object attributesObj = manifest.get("attributes");
			if (attributesObj instanceof Map) {
				@SuppressWarnings("unchecked")
				Map<String, String> attrs = (Map<String, String>) attributesObj;
				attributes.putAll(attrs);
			}
		} catch (Exception e) { e.printStackTrace(); }
	}
	
	public void load(Context context, String sc_id) {
		this.sc_id = sc_id;
		if (context != null) this.loadedContext = context;
		loadState(sc_id);
	}
	
	public void extractManifest(String sc_id, String outputPath) {
		try {
			String launcherPath = FileUtil.getExternalStorageDir()
			.concat("/.blacklogics/data/".concat(sc_id.concat("/Injection/androidmanifest/activity_launcher.txt")));
			setLauncherActivityPath(launcherPath);
			String savedLauncherPath = this.launcherActivityPath;
			String xml = generateFull(sc_id);
			if (savedLauncherPath != null) this.launcherActivityPath = savedLauncherPath;
			
			File out = new File(outputPath + "/AndroidManifest.xml");
			File parent = out.getParentFile();
			if (parent != null && !parent.exists()) parent.mkdirs();
			
			FileOutputStream fos = new FileOutputStream(out);
			try { fos.write(xml.getBytes(StandardCharsets.UTF_8)); }
			finally { fos.close(); }
		} catch (Exception e) { e.printStackTrace(); }
	}
	
	public void save(Context context, String sc_id) {
		try {
			File dir = new File(FileUtil.getExternalStorageDir()
			+ "/.blacklogics/data/" + sc_id);
			if (!dir.exists()) dir.mkdirs();
			
			File file = new File(dir, "project_data");
			JSONObject output = new JSONObject();
			if (file.exists()) {
				try {
					String existing = new String(
					Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
					if (existing != null && !existing.trim().isEmpty())
					output = new JSONObject(existing);
				} catch (Exception ignored) {}
			}
			
			Map<String, Object> manifest = new HashMap<String, Object>();
			manifest.put("package", packageName);
			manifest.put("appName", appName);
			manifest.put("appIcon", appIcon);
			manifest.put("themeColor", themeColor);
			manifest.put("applicationClassName", applicationClassName);
			manifest.put("launcher", launcherActivity);
			manifest.put("activities", activities);
			manifest.put("services", services);
			manifest.put("receivers", receivers);
			manifest.put("permissions", new ArrayList<String>(permissions));
			manifest.put("attributes", attributes);
			
			Map<String, Object> root = new HashMap<String, Object>();
			root.put("manifest", manifest);
			
			String json = new Gson().toJson(root);
			String encoded = Base64.getEncoder().encodeToString(
			json.getBytes(StandardCharsets.UTF_8));
			
			output.put("manifest_data", encoded);
			
			FileOutputStream fos = new FileOutputStream(file);
			try { fos.write(output.toString(2).getBytes(StandardCharsets.UTF_8)); }
			finally { fos.close(); }
		} catch (Exception e) { e.printStackTrace(); }
	}
	
	// =====================================================================
	// Helpers
	// =====================================================================
	
	private String simpleComponentName(String name) {
		if (name == null) return "";
		String n = name.trim();
		if (n.isEmpty()) return "";
		int lastDot = n.lastIndexOf('.');
		if (lastDot >= 0 && lastDot < n.length() - 1) n = n.substring(lastDot + 1);
		if (n.startsWith(".")) n = n.substring(1);
		return n;
	}
	
	private boolean exists(List<Map<String, Object>> list, String name) {
		return find(list, name) != null;
	}
	
	private Map<String, Object> find(List<Map<String, Object>> list, String name) {
		if (name == null || list == null) return null;
		String target = simpleComponentName(name);
		if (target.length() == 0) return null;
		for (int i = 0; i < list.size(); i++) {
			Map<String, Object> item = list.get(i);
			Object n = item.get("name");
			if (n == null) continue;
			String sn = simpleComponentName(String.valueOf(n));
			if (sn.length() > 0 && sn.equals(target)) return item;
		}
		return null;
	}
	
	private boolean activityExists(String name) {
		return find(activities, name) != null;
	}
	
	private String safe(String value) {
		if (value == null) return "";
		return value
		.replace("&", "&amp;")
		.replace("\"", "&quot;")
		.replace("<", "&lt;")
		.replace(">", "&gt;");
	}
}
