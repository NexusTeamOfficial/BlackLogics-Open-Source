package com.nexusteam.blacklogics.generator.source;

import com.nexusteam.internal.beans.ProjectLibraryBean;
import com.nexusteam.internal.ma;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;

/**
* Full Firebase config generator for BlackLogics.
*
* Reads ProjectLibraryBean (type Firebase):
*   data      → Full Database URL  (e.g. uptime-store-5319f-default-rtdb.firebaseio.com)
*   reserved1 → mobilesdk_app_id (App ID)
*   reserved2 → api_key
*   reserved3 → storage_bucket (optional)
*
* Writes:
*   {projectRoot}/app/google-services.json
*   {projectRoot}/app/src/main/res/values/firebase_config.xml
*/
public class FirebaseConfigGenerator {
	
	public static boolean isEnabled(String scId) {
		try {
			ProjectLibraryBean fb = ma.d(scId).c();
			return fb != null && ProjectLibraryBean.LIB_USE_Y.equals(fb.useYn);
		} catch (Throwable t) {
			return false;
		}
	}
	
	public static void generateAll(String scId, String packageName, String projectRoot) {
		if (scId == null || projectRoot == null) return;
		String root = projectRoot.endsWith("/") ? projectRoot : projectRoot + "/";
		String appDir = root + "app";
		String valuesDir = appDir + "/src/main/res/values";
		writeGoogleServicesJson(scId, packageName, appDir);
		writeConfigXml(scId, valuesDir);
	}
	
	public static boolean writeGoogleServicesJson(String scId, String packageName, String appDir) {
		try {
			ProjectLibraryBean fb = ma.d(scId).c();
			if (fb == null || !ProjectLibraryBean.LIB_USE_Y.equals(fb.useYn)) {
				return false;
			}
			
			String rawData = nz(fb.data);          // Full Database URL
			String appId   = nz(fb.reserved1);     // 1:842488614177:android:xxxxx
			String apiKey  = nz(fb.reserved2);
			String bucket  = nz(fb.reserved3);
			
			// ----- Extract clean project_id from Database URL -----
			String projectId = extractProjectId(rawData);
			
			// ----- Extract project_number from App ID -----
			String projectNumber = extractProjectNumber(appId);
			
			if (projectId.isEmpty()) {
				return false;
			}
			if (bucket.isEmpty()) {
				bucket = projectId + ".appspot.com";
			}
			if (appId.isEmpty()) {
				appId = "1:" + projectNumber + ":android:" + projectId;
			}
			if (apiKey.isEmpty()) {
				apiKey = "AIzaSyREPLACE_ME";
			}
			if (packageName == null || packageName.trim().isEmpty()) {
				packageName = "com.my.app";
			} else {
				packageName = packageName.trim();
			}
			
			JSONObject root = new JSONObject();
			
			JSONObject projectInfo = new JSONObject();
			projectInfo.put("project_number", projectNumber);   // ← FIXED (pehle "0" tha)
			projectInfo.put("project_id", projectId);           // ← FIXED (clean id)
			projectInfo.put("storage_bucket", bucket);
			root.put("project_info", projectInfo);
			
			JSONObject client = new JSONObject();
			JSONObject clientInfo = new JSONObject();
			clientInfo.put("mobilesdk_app_id", appId);
			
			JSONObject androidClientInfo = new JSONObject();
			androidClientInfo.put("package_name", packageName);
			clientInfo.put("android_client_info", androidClientInfo);
			client.put("client_info", clientInfo);
			
			JSONArray apiKeyArr = new JSONArray();
			JSONObject keyObj = new JSONObject();
			keyObj.put("current_key", apiKey);
			apiKeyArr.put(keyObj);
			client.put("api_key", apiKeyArr);
			
			JSONObject services = new JSONObject();
			JSONObject appinvite = new JSONObject();
			appinvite.put("other_platform_oauth_client", new JSONArray());
			services.put("appinvite_service", appinvite);
			client.put("services", services);
			
			JSONArray clients = new JSONArray();
			clients.put(client);
			root.put("client", clients);
			root.put("configuration_version", "1");
			
			File dir = new File(appDir);
			if (!dir.exists()) {
				dir.mkdirs();
			}
			File outFile = new File(dir, "google-services.json");
			FileOutputStream fos = new FileOutputStream(outFile);
			try {
				fos.write(root.toString(2).getBytes(StandardCharsets.UTF_8));
			} finally {
				fos.close();
			}
			return true;
		} catch (Throwable t) {
			t.printStackTrace();
			return false;
		}
	}
	public static boolean writeConfigXml(String scId, String valuesDir) {
		try {
			ProjectLibraryBean fb = ma.d(scId).c();
			if (fb == null || !ProjectLibraryBean.LIB_USE_Y.equals(fb.useYn)) {
				return false;
			}
			
			String rawData   = nz(fb.data);
			String projectId = extractProjectId(rawData);
			String appId     = nz(fb.reserved1);
			String apiKey    = nz(fb.reserved2);
			String bucket    = nz(fb.reserved3);
			String projectNumber = extractProjectNumber(appId);
			
			if (bucket.isEmpty() && !projectId.isEmpty()) {
				bucket = projectId + ".appspot.com";
			}
			
			// Realtime Database URL. Agar user ne sirf project id daala hai (jaise
			// "fb-test-233c5") to host adhura reh jaata hai aur FirebaseDatabase.getInstance()
			// "Invalid Firebase Database URL" pe crash karta hai. Aise case me default
			// Realtime Database host bana dete hain.
			String dbUrl = rawData;
			if (!dbUrl.isEmpty()) {
				if (!dbUrl.startsWith("http")) {
					dbUrl = "https://" + dbUrl;
				}
				String host = dbUrl.substring(dbUrl.indexOf("://") + 3);
				int slash = host.indexOf('/');
				if (slash >= 0) {
					host = host.substring(0, slash);
				}
				if (host.indexOf('.') < 0) {
					dbUrl = "https://" + host + "-default-rtdb.firebaseio.com";
				}
			}
			
			StringBuilder xml = new StringBuilder();
			xml.append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n");
			xml.append("<resources>\n");
			
			// ===== Firebase SDK expected names (IMPORTANT) =====
			xml.append("    <string name=\"google_app_id\" translatable=\"false\">")
			.append(esc(appId)).append("</string>\n");
			xml.append("    <string name=\"gcm_defaultSenderId\" translatable=\"false\">")
			.append(esc(projectNumber)).append("</string>\n");
			xml.append("    <string name=\"google_api_key\" translatable=\"false\">")
			.append(esc(apiKey)).append("</string>\n");
			if (!dbUrl.isEmpty()) {
				xml.append("    <string name=\"firebase_database_url\" translatable=\"false\">")
				.append(esc(dbUrl)).append("</string>\n");
			}
			xml.append("    <string name=\"project_id\" translatable=\"false\">")
			.append(esc(projectId)).append("</string>\n");
			xml.append("    <string name=\"google_storage_bucket\" translatable=\"false\">")
			.append(esc(bucket)).append("</string>\n");
			
			// Optional extras
			xml.append("    <string name=\"firebase_app_id\" translatable=\"false\">")
			.append(esc(appId)).append("</string>\n");
			xml.append("    <string name=\"firebase_project_id\" translatable=\"false\">")
			.append(esc(projectId)).append("</string>\n");
			
			xml.append("</resources>\n");
			
			File dir = new File(valuesDir);
			if (!dir.exists()) dir.mkdirs();
			File out = new File(dir, "firebase_config.xml");
			FileOutputStream fos = new FileOutputStream(out);
			try {
				fos.write(xml.toString().getBytes(StandardCharsets.UTF_8));
			} finally {
				fos.close();
			}
			return true;
		} catch (Throwable t) {
			t.printStackTrace();
			return false;
		}
	}
	// ============================================================
	// Helper methods
	// ============================================================
	
	/** 
* Extracts clean project_id from Database URL.
* Example: "uptime-store-5319f-default-rtdb.firebaseio.com" → "uptime-store-5319f"
*/	
	private static String extractProjectId(String raw) {
		if (raw == null || raw.isEmpty()) return "";
		raw = raw.trim().toLowerCase();
		
		// Remove https:// if present
		if (raw.startsWith("https://")) {
			raw = raw.substring(8);
		} else if (raw.startsWith("http://")) {
			raw = raw.substring(7);
		}
		
		// Remove .firebaseio.com / .firebasedatabase.app etc.
		int idx = raw.indexOf(".firebaseio.com");
		if (idx == -1) idx = raw.indexOf(".firebasedatabase.app");
		if (idx == -1) idx = raw.indexOf(".appspot.com");
		if (idx > 0) {
			raw = raw.substring(0, idx);
		}
		
		// Remove -default-rtdb if present
		if (raw.endsWith("-default-rtdb")) {
			raw = raw.substring(0, raw.length() - "-default-rtdb".length());
		}
		
		return raw;
	}
	
	/**
* Extracts project_number from App ID.
* Example: "1:842488614177:android:5eb15e691154528b654260" → "842488614177"
*/	
	private static String extractProjectNumber(String appId) {
		if (appId == null || appId.isEmpty()) return "0";
		try {
			String[] parts = appId.split(":");
			if (parts.length >= 2) {
				return parts[1];
			}
		} catch (Exception ignored) {}
		return "0";
	}
	
	private static String nz(String s) {
		return s == null ? "" : s.trim();
	}
	
	private static String esc(String s) {
		if (s == null) return "";
		return s.replace("&", "&amp;")
		.replace("<", "&lt;")
		.replace(">", "&gt;")
		.replace("\"", "&quot;")
		.replace("'", "&apos;");
	}
}
