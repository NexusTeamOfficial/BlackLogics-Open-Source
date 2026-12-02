package com.nexusteam.sdk.project.keystore;

import android.content.Context;

import com.nexusteam.blacklogics.builder.ApplicationLoader;

import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.security.cert.X509Certificate;
import java.text.SimpleDateFormat;
import java.util.Locale;

/**
 * Project-wise signing keystore.
 *
 * Keystore aur passwords app ke PRIVATE storage me rehte hain
 * (filesDir/project_keystores/<sc_id>/), baaki apps unhe padh nahi sakti.
 * Backup ke liye exportTo() use karo.
 */
public class ProjectKeystoreHandler {

	private static final String KS_FILE = "project.keystore";
	private static final String CFG_FILE = "config.json";

	private final String scId;
	private final File dir;

	public ProjectKeystoreHandler(String scId) {
		this.scId = scId;
		Context ctx = ApplicationLoader.applicationContext;
		this.dir = new File(ctx.getFilesDir(), "project_keystores/" + scId);
	}

	// ------------------------------------------------------------
	// config
	// ------------------------------------------------------------

	private JSONObject readConfig() {
		try {
			File f = new File(dir, CFG_FILE);
			if (!f.exists()) {
				return new JSONObject();
			}
			FileInputStream in = new FileInputStream(f);
			try {
				byte[] b = new byte[(int) f.length()];
				int off = 0;
				while (off < b.length) {
					int r = in.read(b, off, b.length - off);
					if (r < 0) {
						break;
					}
					off += r;
				}
				return new JSONObject(new String(b, 0, off, "UTF-8"));
			} finally {
				in.close();
			}
		} catch (Throwable t) {
			return new JSONObject();
		}
	}

	private void writeConfig(JSONObject o) throws IOException {
		if (!dir.exists()) {
			dir.mkdirs();
		}
		FileOutputStream out = new FileOutputStream(new File(dir, CFG_FILE));
		try {
			out.write(o.toString().getBytes("UTF-8"));
		} finally {
			out.close();
		}
	}

	// ------------------------------------------------------------
	// getters
	// ------------------------------------------------------------

	public File getKeystoreFile() {
		return new File(dir, KS_FILE);
	}

	public boolean hasKeystore() {
		return getKeystoreFile().exists() && getKeystoreFile().length() > 0
		&& readConfig().optString("alias", "").length() > 0;
	}

	/** Switch ON hai aur keystore maujood hai */
	public boolean isUseProjectKeystore() {
		return hasKeystore() && readConfig().optBoolean("enabled", true);
	}

	public boolean isEnabled() {
		return readConfig().optBoolean("enabled", true);
	}

	public void setEnabled(boolean enabled) {
		try {
			JSONObject c = readConfig();
			c.put("enabled", enabled);
			writeConfig(c);
		} catch (Exception ignored) {
		}
	}

	public String getAlias() {
		return readConfig().optString("alias", "");
	}

	public String getDisplayName() {
		return readConfig().optString("name", KS_FILE);
	}

	/** UI ke liye multi-line summary (config se, keystore dobara load nahi hota) */
	public String describe() {
		JSONObject c = readConfig();
		StringBuilder sb = new StringBuilder();
		sb.append("Alias: ").append(c.optString("alias", "?")).append('\n');
		sb.append("Type: ").append(c.optString("type", "?"))
		.append("  (").append(c.optString("source", "imported")).append(")\n");
		sb.append("Owner: ").append(c.optString("subject", "?")).append('\n');
		sb.append("Valid until: ").append(c.optString("valid_to", "?")).append('\n');
		sb.append("SHA-1: ").append(c.optString("sha1", "?")).append('\n');
		sb.append("SHA-256: ").append(c.optString("sha256", "?"));
		return sb.toString();
	}

	// ------------------------------------------------------------
	// load for signing
	// ------------------------------------------------------------

	public KeystoreUtil.KeyMaterial loadKeyMaterial() throws Exception {
		if (!hasKeystore()) {
			throw new IOException("Project keystore set nahi hai");
		}
		JSONObject c = readConfig();
		return KeystoreUtil.load(
		getKeystoreFile(),
		c.optString("store_pass", "").toCharArray(),
		c.optString("alias", ""),
		c.optString("key_pass", "").toCharArray());
	}

	/**
	 * Test key. Subject "CN=Android Debug" rakha hai taaki Google Play isse sign hua AAB
	 * reject kare (ye key app ke private storage me hai, kho gayi to Play pe update nahi ho paega).
	 */
	public static synchronized KeystoreUtil.KeyMaterial loadDebugKey() throws Exception {
		Context ctx = ApplicationLoader.applicationContext;
		File d = new File(ctx.getFilesDir(), "temp");
		if (!d.exists()) {
			d.mkdirs();
		}
		File f = new File(d, "aab_test_key.p12");
		char[] pw = "android".toCharArray();
		if (!f.exists() || f.length() < 500) {
			KeystoreUtil.createPkcs12(f, "androiddebugkey", pw,
			"CN=Android Debug, O=Android, C=US", 30, 2048);
		}
		return KeystoreUtil.load(f, pw, "androiddebugkey", pw);
	}

	// ------------------------------------------------------------
	// import / create / export / clear
	// ------------------------------------------------------------

	/**
	 * @param alias   khali ho to keystore ki akeli key auto-select hoti hai
	 * @param keyPass khali ho to store password hi key password maana jata hai
	 */
	public KeystoreUtil.KeyMaterial importKeystore(InputStream in, String displayName,
	String storePass, String alias, String keyPass) throws Exception {

		if (!dir.exists()) {
			dir.mkdirs();
		}
		File tmp = new File(dir, KS_FILE + ".tmp");
		FileOutputStream out = new FileOutputStream(tmp);
		try {
			byte[] buf = new byte[8192];
			int n;
			while ((n = in.read(buf)) > 0) {
				out.write(buf, 0, n);
			}
		} finally {
			out.close();
			in.close();
		}

		try {
			String effKeyPass = (keyPass == null || keyPass.length() == 0) ? storePass : keyPass;
			KeystoreUtil.KeyMaterial km = KeystoreUtil.load(
			tmp, storePass.toCharArray(), alias, effKeyPass.toCharArray());
			commit(tmp, displayName, "imported", km, storePass, effKeyPass);
			return km;
		} catch (Exception e) {
			tmp.delete();
			throw e;
		}
	}

	/** Naya PKCS12 keystore + self-signed certificate (store aur key password same) */
	public KeystoreUtil.KeyMaterial createKeystore(String alias, String password, String dn,
	int validityYears) throws Exception {

		if (!dir.exists()) {
			dir.mkdirs();
		}
		File tmp = new File(dir, KS_FILE + ".tmp");
		try {
			KeystoreUtil.createPkcs12(tmp, alias, password.toCharArray(), dn, validityYears, 2048);
			KeystoreUtil.KeyMaterial km = KeystoreUtil.load(
			tmp, password.toCharArray(), alias, password.toCharArray());
			commit(tmp, alias + ".p12", "created", km, password, password);
			return km;
		} catch (Exception e) {
			tmp.delete();
			throw e;
		}
	}

	private void commit(File tmp, String displayName, String source, KeystoreUtil.KeyMaterial km,
	String storePass, String keyPass) throws Exception {

		File dest = getKeystoreFile();
		if (dest.exists()) {
			dest.delete();
		}
		if (!tmp.renameTo(dest)) {
			throw new IOException("Keystore save nahi ho paya");
		}

		X509Certificate c = km.chain[0];
		JSONObject cfg = new JSONObject();
		cfg.put("enabled", true);
		cfg.put("name", displayName == null ? KS_FILE : displayName);
		cfg.put("source", source);
		cfg.put("type", km.type);
		cfg.put("alias", km.alias);
		cfg.put("store_pass", storePass);
		cfg.put("key_pass", keyPass);
		cfg.put("subject", c.getSubjectX500Principal().getName());
		cfg.put("valid_to", new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(c.getNotAfter()));
		cfg.put("sha1", KeystoreUtil.fingerprint(c, "SHA-1"));
		cfg.put("sha256", KeystoreUtil.fingerprint(c, "SHA-256"));
		writeConfig(cfg);
	}

	/** Backup: keystore file bahar bhejo (passwords nahi jate, wo user ko khud yaad rakhne hain) */
	public void exportTo(OutputStream out) throws IOException {
		FileInputStream in = new FileInputStream(getKeystoreFile());
		try {
			byte[] buf = new byte[8192];
			int n;
			while ((n = in.read(buf)) > 0) {
				out.write(buf, 0, n);
			}
			out.flush();
		} finally {
			in.close();
		}
	}

	public String getSuggestedExportName() {
		String n = getDisplayName();
		return (n == null || n.length() == 0) ? "project.keystore" : n;
	}

	public void clear() {
		new File(dir, KS_FILE).delete();
		new File(dir, KS_FILE + ".tmp").delete();
		new File(dir, CFG_FILE).delete();
	}

	public String getScId() {
		return scId;
	}
}
