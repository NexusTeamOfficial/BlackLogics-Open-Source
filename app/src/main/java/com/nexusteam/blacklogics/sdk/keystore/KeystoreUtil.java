package com.nexusteam.sdk.project.keystore;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.nio.charset.Charset;
import java.security.Key;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.SecureRandom;
import java.security.Signature;
import java.security.UnrecoverableKeyException;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.spec.PKCS8EncodedKeySpec;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

import javax.security.auth.x500.X500Principal;

/**
 * Keystore load/create helpers (koi Android dependency nahi, JVM pe bhi chalta hai).
 * Supports: PKCS12 (.p12/.pfx/.keystore), JKS (.jks/.keystore - khud ka reader), BKS (jahan available ho).
 */
public final class KeystoreUtil {

	private static final Charset UTF8 = Charset.forName("UTF-8");

	private KeystoreUtil() {
	}

	public static final class KeyMaterial {
		public final String type;
		public final String alias;
		public final PrivateKey key;
		public final X509Certificate[] chain;

		KeyMaterial(String type, String alias, PrivateKey key, X509Certificate[] chain) {
			this.type = type;
			this.alias = alias;
			this.key = key;
			this.chain = chain;
		}
	}

	// ============================================================
	// LOAD
	// ============================================================

	/**
	 * @param alias   null/empty ho to akeli key entry auto-select hoti hai
	 * @param keyPass null/empty ho to storePass use hoga
	 */
	public static KeyMaterial load(File file, char[] storePass, String alias, char[] keyPass)
	throws Exception {
		byte[] data = readFully(file);
		if (keyPass == null || keyPass.length == 0) {
			keyPass = storePass;
		}

		if (data.length > 4) {
			int magic = ((data[0] & 0xFF) << 24) | ((data[1] & 0xFF) << 16)
			| ((data[2] & 0xFF) << 8) | (data[3] & 0xFF);
			if (magic == 0xFEEDFEED) {
				return loadJks(data, storePass, alias, keyPass);
			}
			if (magic == 0xCECECECE) {
				throw new IOException("JCEKS keystore supported nahi hai. "
				+ "Isse PKCS12 ya JKS me convert karo (keytool -importkeystore).");
			}
		}

		KeyStore ks = null;
		String usedType = null;
		Exception firstErr = null;
		String[] types = new String[] {"PKCS12", "BKS"};
		for (int i = 0; i < types.length; i++) {
			try {
				KeyStore k = KeyStore.getInstance(types[i]);
				k.load(new ByteArrayInputStream(data), storePass);
				ks = k;
				usedType = types[i];
				break;
			} catch (Exception e) {
				if (firstErr == null) {
					firstErr = e;
				}
			}
		}
		if (ks == null) {
			throw new IOException("Keystore khula nahi: store password galat hai ya format "
			+ "supported nahi hai. (" + (firstErr != null ? firstErr.getMessage() : "?") + ")",
			firstErr);
		}

		List<String> keyAliases = new ArrayList<String>();
		Enumeration<String> en = ks.aliases();
		while (en.hasMoreElements()) {
			String a = en.nextElement();
			if (ks.isKeyEntry(a)) {
				keyAliases.add(a);
			}
		}
		String use = pickAlias(keyAliases, alias);

		Key k;
		try {
			k = ks.getKey(use, keyPass);
		} catch (UnrecoverableKeyException e) {
			throw new UnrecoverableKeyException(
			"Key password galat hai (alias '" + use + "')");
		}
		if (!(k instanceof PrivateKey)) {
			throw new IOException("Alias '" + use + "' me private key nahi mili");
		}

		Certificate[] raw = ks.getCertificateChain(use);
		return new KeyMaterial(usedType, use, (PrivateKey) k, toX509(raw));
	}

	private static String pickAlias(List<String> keyAliases, String wanted) throws IOException {
		if (keyAliases.isEmpty()) {
			throw new IOException("Keystore me koi private key entry nahi hai");
		}
		if (wanted != null && wanted.trim().length() > 0) {
			for (int i = 0; i < keyAliases.size(); i++) {
				if (keyAliases.get(i).equalsIgnoreCase(wanted.trim())) {
					return keyAliases.get(i);
				}
			}
			throw new IOException("Alias '" + wanted + "' nahi mila. Available: " + keyAliases);
		}
		if (keyAliases.size() == 1) {
			return keyAliases.get(0);
		}
		throw new IOException("Keystore me kai aliases hain " + keyAliases + " - alias batao");
	}

	private static X509Certificate[] toX509(Certificate[] raw) throws IOException {
		if (raw == null || raw.length == 0) {
			throw new IOException("Certificate chain nahi mili");
		}
		X509Certificate[] out = new X509Certificate[raw.length];
		for (int i = 0; i < raw.length; i++) {
			if (!(raw[i] instanceof X509Certificate)) {
				throw new IOException("Non-X509 certificate in chain");
			}
			out[i] = (X509Certificate) raw[i];
		}
		return out;
	}

	// ============================================================
	// JKS reader (Android me JKS provider nahi hota, isliye khud parse)
	// ============================================================

	private static final class JksKey {
		byte[] encryptedKey;
		X509Certificate[] chain;
	}

	private static KeyMaterial loadJks(byte[] data, char[] storePass, String alias, char[] keyPass)
	throws Exception {
		byte[] pw = jksPasswordBytes(storePass);

		// integrity check = store password verify
		if (data.length < 20 + 12) {
			throw new IOException("JKS file corrupt");
		}
		MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
		sha1.update(pw);
		sha1.update("Mighty Aphrodite".getBytes(UTF8));
		sha1.update(data, 0, data.length - 20);
		byte[] calc = sha1.digest();
		boolean ok = true;
		for (int i = 0; i < 20; i++) {
			if (calc[i] != data[data.length - 20 + i]) {
				ok = false;
			}
		}
		if (!ok) {
			throw new IOException("Store password galat hai (ya JKS file corrupt hai)");
		}

		DataInputStream in = new DataInputStream(new ByteArrayInputStream(data));
		int magic = in.readInt();
		int version = in.readInt();
		if (magic != 0xFEEDFEED || (version != 1 && version != 2)) {
			throw new IOException("Unknown JKS version " + version);
		}
		int count = in.readInt();

		CertificateFactory cf = CertificateFactory.getInstance("X.509");
		Map<String, JksKey> keys = new LinkedHashMap<String, JksKey>();

		for (int i = 0; i < count; i++) {
			int tag = in.readInt();
			String a = in.readUTF();
			in.readLong(); // timestamp
			if (tag == 1) {
				JksKey jk = new JksKey();
				int len = in.readInt();
				jk.encryptedKey = new byte[len];
				in.readFully(jk.encryptedKey);
				int n = in.readInt();
				jk.chain = new X509Certificate[n];
				for (int j = 0; j < n; j++) {
					if (version == 2) {
						in.readUTF(); // cert type
					}
					int clen = in.readInt();
					byte[] c = new byte[clen];
					in.readFully(c);
					jk.chain[j] = (X509Certificate) cf.generateCertificate(new ByteArrayInputStream(c));
				}
				keys.put(a, jk);
			} else if (tag == 2) {
				if (version == 2) {
					in.readUTF();
				}
				int clen = in.readInt();
				byte[] skip = new byte[clen];
				in.readFully(skip);
			} else {
				throw new IOException("JKS: unknown entry tag " + tag);
			}
		}

		List<String> keyAliases = new ArrayList<String>(keys.keySet());
		String use = pickAlias(keyAliases, alias);
		JksKey jk = keys.get(use);

		byte[] pkcs8 = jksRecover(jk.encryptedKey, jksPasswordBytes(keyPass));
		if (pkcs8 == null) {
			throw new UnrecoverableKeyException("Key password galat hai (alias '" + use + "')");
		}

		PrivateKey pk = parsePkcs8(pkcs8);
		return new KeyMaterial("JKS", use, pk, jk.chain);
	}

	private static byte[] jksPasswordBytes(char[] pass) {
		byte[] b = new byte[pass.length * 2];
		for (int i = 0, j = 0; i < pass.length; i++) {
			b[j++] = (byte) (pass[i] >> 8);
			b[j++] = (byte) pass[i];
		}
		return b;
	}

	/** Sun JKS key protector (OID 1.3.6.1.4.1.42.2.17.1.1) ko reverse karta hai. */
	private static byte[] jksRecover(byte[] encryptedPrivateKeyInfo, byte[] pw) throws Exception {
		Der.Header top = Der.header(encryptedPrivateKeyInfo, 0);
		Der.Header algSeq = Der.header(encryptedPrivateKeyInfo, top.contentStart);
		Der.Header oid = Der.header(encryptedPrivateKeyInfo, algSeq.contentStart);
		String oidStr = Der.oidToString(encryptedPrivateKeyInfo, oid.contentStart, oid.contentLength);
		if (!"1.3.6.1.4.1.42.2.17.1.1".equals(oidStr)) {
			throw new IOException("Unsupported JKS key protection algorithm: " + oidStr);
		}
		Der.Header enc = Der.header(encryptedPrivateKeyInfo, algSeq.end());
		byte[] prot = new byte[enc.contentLength];
		System.arraycopy(encryptedPrivateKeyInfo, enc.contentStart, prot, 0, enc.contentLength);

		final int SALT = 20;
		final int DIG = 20;
		int keyLen = prot.length - SALT - DIG;
		if (keyLen <= 0) {
			throw new IOException("JKS key blob corrupt");
		}

		byte[] salt = new byte[SALT];
		System.arraycopy(prot, 0, salt, 0, SALT);
		byte[] encr = new byte[keyLen];
		System.arraycopy(prot, SALT, encr, 0, keyLen);

		MessageDigest md = MessageDigest.getInstance("SHA-1");
		int rounds = keyLen / DIG;
		if (keyLen % DIG != 0) {
			rounds++;
		}
		byte[] xor = new byte[keyLen];
		byte[] digest = salt;
		int off = 0;
		for (int i = 0; i < rounds; i++, off += DIG) {
			md.update(pw);
			md.update(digest);
			digest = md.digest();
			md.reset();
			int n = Math.min(DIG, keyLen - off);
			System.arraycopy(digest, 0, xor, off, n);
		}

		byte[] plain = new byte[keyLen];
		for (int i = 0; i < keyLen; i++) {
			plain[i] = (byte) (encr[i] ^ xor[i]);
		}

		md.update(pw);
		md.update(plain);
		byte[] check = md.digest();
		for (int i = 0; i < DIG; i++) {
			if (check[i] != prot[SALT + keyLen + i]) {
				return null;
			}
		}
		return plain;
	}

	private static PrivateKey parsePkcs8(byte[] pkcs8) throws Exception {
		Der.Header top = Der.header(pkcs8, 0);
		Der.Header ver = Der.header(pkcs8, top.contentStart);
		Der.Header algSeq = Der.header(pkcs8, ver.end());
		Der.Header oid = Der.header(pkcs8, algSeq.contentStart);
		String o = Der.oidToString(pkcs8, oid.contentStart, oid.contentLength);
		String alg;
		if ("1.2.840.113549.1.1.1".equals(o)) {
			alg = "RSA";
		} else if ("1.2.840.10045.2.1".equals(o)) {
			alg = "EC";
		} else if ("1.2.840.10040.4.1".equals(o)) {
			alg = "DSA";
		} else {
			throw new IOException("Unsupported key type OID " + o);
		}
		return KeyFactory.getInstance(alg).generatePrivate(new PKCS8EncodedKeySpec(pkcs8));
	}

	// ============================================================
	// CREATE  (PKCS12 + khud ka self-signed X.509, BouncyCastle ki zarurat nahi)
	// ============================================================

	public static void createPkcs12(File out, String alias, char[] password, String dn,
	int validityYears, int keySize) throws Exception {

		KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
		kpg.initialize(keySize, new SecureRandom());
		KeyPair kp = kpg.generateKeyPair();

		X509Certificate cert = selfSign(kp, dn, validityYears);

		KeyStore ks = KeyStore.getInstance("PKCS12");
		ks.load(null, null);
		ks.setKeyEntry(alias, kp.getPrivate(), password, new Certificate[] {cert});

		File parent = out.getParentFile();
		if (parent != null && !parent.exists()) {
			parent.mkdirs();
		}
		FileOutputStream fos = new FileOutputStream(out);
		try {
			ks.store(fos, password);
		} finally {
			fos.close();
		}
	}

	private static X509Certificate selfSign(KeyPair kp, String dn, int years) throws Exception {
		byte[] name = new X500Principal(dn).getEncoded();

		long now = System.currentTimeMillis();
		Date notBefore = new Date(now - 24L * 3600L * 1000L);
		Date notAfter = new Date(now + years * 365L * 24L * 3600L * 1000L);

		byte[] sigAlg = Der.sequence(Der.oid("1.2.840.113549.1.1.11"), Der.nullValue());

		BigInteger serial = new BigInteger(63, new SecureRandom()).add(BigInteger.ONE);

		byte[] tbs = Der.sequence(
		Der.context(0, Der.integer(2)),
		Der.integer(serial),
		sigAlg,
		name,
		Der.sequence(derTime(notBefore), derTime(notAfter)),
		name,
		kp.getPublic().getEncoded());

		Signature s = Signature.getInstance("SHA256withRSA");
		s.initSign(kp.getPrivate());
		s.update(tbs);
		byte[] sig = s.sign();

		byte[] cert = Der.sequence(tbs, sigAlg, Der.bitString(sig));
		return (X509Certificate) CertificateFactory.getInstance("X.509")
		.generateCertificate(new ByteArrayInputStream(cert));
	}

	private static byte[] derTime(Date d) {
		java.util.Calendar c = java.util.Calendar.getInstance(TimeZone.getTimeZone("UTC"));
		c.setTime(d);
		boolean generalized = c.get(java.util.Calendar.YEAR) >= 2050;
		SimpleDateFormat f = new SimpleDateFormat(generalized ? "yyyyMMddHHmmss'Z'" : "yyMMddHHmmss'Z'");
		f.setTimeZone(TimeZone.getTimeZone("UTC"));
		return Der.tlv(generalized ? 0x18 : 0x17, f.format(d).getBytes(UTF8));
	}

	/** User input se safe X.500 DN banata hai. */
	public static String buildDn(String cn, String org, String ou, String country) {
		StringBuilder sb = new StringBuilder();
		append(sb, "CN", cn);
		append(sb, "OU", ou);
		append(sb, "O", org);
		if (country != null && country.trim().length() == 2) {
			append(sb, "C", country.trim().toUpperCase());
		}
		if (sb.length() == 0) {
			sb.append("CN=Unknown");
		}
		return sb.toString();
	}

	private static void append(StringBuilder sb, String key, String value) {
		if (value == null || value.trim().length() == 0) {
			return;
		}
		if (sb.length() > 0) {
			sb.append(", ");
		}
		sb.append(key).append('=');
		String v = value.trim();
		for (int i = 0; i < v.length(); i++) {
			char c = v.charAt(i);
			if (",+\"\\<>;=#".indexOf(c) >= 0) {
				sb.append('\\');
			}
			sb.append(c);
		}
	}

	// ============================================================
	// misc
	// ============================================================

	public static String fingerprint(X509Certificate cert, String algorithm) {
		try {
			byte[] d = MessageDigest.getInstance(algorithm).digest(cert.getEncoded());
			StringBuilder sb = new StringBuilder();
			for (int i = 0; i < d.length; i++) {
				if (i > 0) {
					sb.append(':');
				}
				sb.append(String.format("%02X", d[i] & 0xFF));
			}
			return sb.toString();
		} catch (Exception e) {
			return "?";
		}
	}

	private static byte[] readFully(File f) throws IOException {
		FileInputStream in = new FileInputStream(f);
		try {
			byte[] buf = new byte[(int) f.length()];
			int off = 0;
			while (off < buf.length) {
				int r = in.read(buf, off, buf.length - off);
				if (r < 0) {
					break;
				}
				off += r;
			}
			return buf;
		} finally {
			in.close();
		}
	}
}
