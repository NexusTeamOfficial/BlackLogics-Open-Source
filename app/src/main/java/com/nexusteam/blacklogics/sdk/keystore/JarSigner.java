package com.nexusteam.sdk.project.keystore;

import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

/**
 * Pure-Java JAR (v1) signer. AAB ko wahi signature chahiye jo jarsigner deta hai:
 * META-INF/MANIFEST.MF + META-INF/NAME.SF + META-INF/NAME.RSA (PKCS#7).
 * Android pe jarsigner binary hota nahi, isliye ye khud banata hai.
 */
public final class JarSigner {

	private static final Charset UTF8 = Charset.forName("UTF-8");

	private JarSigner() {
	}

	public static void sign(File input, File output, PrivateKey key,
	X509Certificate[] chain, String signerName) throws Exception {

		if (chain == null || chain.length == 0) {
			throw new IllegalArgumentException("Certificate chain empty");
		}

		String name = sanitizeName(signerName);

		String keyAlg = key.getAlgorithm();
		String sigAlg;
		String sigOid;
		String ext;
		boolean nullParams;
		if ("RSA".equalsIgnoreCase(keyAlg)) {
			sigAlg = "SHA256withRSA";
			sigOid = "1.2.840.113549.1.1.11";
			ext = "RSA";
			nullParams = true;
		} else if ("EC".equalsIgnoreCase(keyAlg) || "ECDSA".equalsIgnoreCase(keyAlg)) {
			sigAlg = "SHA256withECDSA";
			sigOid = "1.2.840.10045.4.3.2";
			ext = "EC";
			nullParams = false;
		} else if ("DSA".equalsIgnoreCase(keyAlg)) {
			sigAlg = "SHA256withDSA";
			sigOid = "2.16.840.1.101.3.4.3.2";
			ext = "DSA";
			nullParams = false;
		} else {
			throw new IllegalArgumentException("Unsupported key algorithm: " + keyAlg);
		}

		Base64.Encoder b64 = Base64.getEncoder();
		MessageDigest sha256 = MessageDigest.getInstance("SHA-256");

		// ---------- pass 1: har entry ka digest -> manifest ----------
		ByteArrayOutputStream manifest = new ByteArrayOutputStream();
		appendLine(manifest, "Manifest-Version: 1.0");
		appendLine(manifest, "Created-By: 1.0 (BlackLogics)");
		appendLine(manifest, "");

		List<String> names = new ArrayList<String>();
		List<byte[]> sections = new ArrayList<byte[]>();

		ZipFile zf = new ZipFile(input);
		try {
			Set<String> seen = new HashSet<String>();
			Enumeration<? extends ZipEntry> en = zf.entries();
			while (en.hasMoreElements()) {
				ZipEntry e = en.nextElement();
				String n = e.getName();
				if (e.isDirectory() || isSignatureFile(n) || !seen.add(n)) {
					continue;
				}

				sha256.reset();
				InputStream is = zf.getInputStream(e);
				try {
					byte[] buf = new byte[16384];
					int r;
					while ((r = is.read(buf)) > 0) {
						sha256.update(buf, 0, r);
					}
				} finally {
					is.close();
				}

				ByteArrayOutputStream sec = new ByteArrayOutputStream();
				appendLine(sec, "Name: " + n);
				appendLine(sec, "SHA-256-Digest: " + b64.encodeToString(sha256.digest()));
				appendLine(sec, "");
				byte[] section = sec.toByteArray();

				manifest.write(section, 0, section.length);
				names.add(n);
				sections.add(section);
			}
		} finally {
			zf.close();
		}

		byte[] manifestBytes = manifest.toByteArray();

		// ---------- .SF ----------
		ByteArrayOutputStream sf = new ByteArrayOutputStream();
		appendLine(sf, "Signature-Version: 1.0");
		appendLine(sf, "Created-By: 1.0 (BlackLogics)");
		sha256.reset();
		appendLine(sf, "SHA-256-Digest-Manifest: " + b64.encodeToString(sha256.digest(manifestBytes)));
		appendLine(sf, "");
		for (int i = 0; i < names.size(); i++) {
			appendLine(sf, "Name: " + names.get(i));
			sha256.reset();
			appendLine(sf, "SHA-256-Digest: " + b64.encodeToString(sha256.digest(sections.get(i))));
			appendLine(sf, "");
		}
		byte[] sfBytes = sf.toByteArray();

		// ---------- signature block (PKCS#7) ----------
		Signature sig = Signature.getInstance(sigAlg);
		sig.initSign(key);
		sig.update(sfBytes);
		byte[] signature = sig.sign();
		byte[] block = buildPkcs7(chain, signature, sigOid, nullParams);

		// ---------- pass 2: output zip ----------
		ZipOutputStream zos = new ZipOutputStream(
		new BufferedOutputStream(new FileOutputStream(output)));
		zf = new ZipFile(input);
		try {
			putBytes(zos, "META-INF/MANIFEST.MF", manifestBytes);
			putBytes(zos, "META-INF/" + name + ".SF", sfBytes);
			putBytes(zos, "META-INF/" + name + "." + ext, block);

			Set<String> seen = new HashSet<String>();
			Enumeration<? extends ZipEntry> en = zf.entries();
			while (en.hasMoreElements()) {
				ZipEntry e = en.nextElement();
				String n = e.getName();
				if (isSignatureFile(n) || !seen.add(n)) {
					continue;
				}
				ZipEntry ne = new ZipEntry(n);
				if (e.getTime() != -1) {
					ne.setTime(e.getTime());
				}
				zos.putNextEntry(ne);
				if (!e.isDirectory()) {
					InputStream is = zf.getInputStream(e);
					try {
						byte[] buf = new byte[16384];
						int r;
						while ((r = is.read(buf)) > 0) {
							zos.write(buf, 0, r);
						}
					} finally {
						is.close();
					}
				}
				zos.closeEntry();
			}
		} finally {
			zf.close();
			zos.close();
		}
	}

	// ============================================================

	private static byte[] buildPkcs7(X509Certificate[] chain, byte[] signature,
	String sigOid, boolean nullParams) throws Exception {

		byte[] sha256Alg = Der.sequence(Der.oid("2.16.840.1.101.3.4.2.1"), Der.nullValue());
		byte[] sigAlgId = nullParams
		? Der.sequence(Der.oid(sigOid), Der.nullValue())
		: Der.sequence(Der.oid(sigOid));

		X509Certificate signer = chain[0];

		byte[] signerInfo = Der.sequence(
		Der.integer(1),
		Der.sequence(
		signer.getIssuerX500Principal().getEncoded(),
		Der.integer(signer.getSerialNumber())),
		sha256Alg,
		sigAlgId,
		Der.octetString(signature));

		byte[][] certs = new byte[chain.length][];
		for (int i = 0; i < chain.length; i++) {
			certs[i] = chain[i].getEncoded();
		}

		byte[] signedData = Der.sequence(
		Der.integer(1),
		Der.set(sha256Alg),
		Der.sequence(Der.oid("1.2.840.113549.1.7.1")),
		Der.context(0, certs),
		Der.set(signerInfo));

		return Der.sequence(
		Der.oid("1.2.840.113549.1.7.2"),
		Der.context(0, signedData));
	}

	private static void putBytes(ZipOutputStream zos, String name, byte[] data) throws IOException {
		zos.putNextEntry(new ZipEntry(name));
		zos.write(data, 0, data.length);
		zos.closeEntry();
	}

	private static boolean isSignatureFile(String n) {
		String u = n.toUpperCase();
		if (!u.startsWith("META-INF/")) {
			return false;
		}
		if (u.equals("META-INF/MANIFEST.MF")) {
			return true;
		}
		// sirf META-INF ke seedha andar wale .SF / .RSA / .DSA / .EC
		String rest = u.substring("META-INF/".length());
		if (rest.indexOf('/') >= 0) {
			return false;
		}
		return rest.endsWith(".SF") || rest.endsWith(".RSA")
		|| rest.endsWith(".DSA") || rest.endsWith(".EC");
	}

	private static String sanitizeName(String s) {
		if (s == null) {
			return "CERT";
		}
		StringBuilder sb = new StringBuilder();
		String u = s.toUpperCase();
		for (int i = 0; i < u.length() && sb.length() < 8; i++) {
			char c = u.charAt(i);
			if ((c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '_' || c == '-') {
				sb.append(c);
			} else {
				sb.append('_');
			}
		}
		return sb.length() == 0 ? "CERT" : sb.toString();
	}

	/** Manifest rule: line max 72 bytes, lambi lines ' ' se continue hoti hain. */
	private static void appendLine(OutputStream out, String line) throws IOException {
		byte[] b = line.getBytes(UTF8);
		int pos = 0;
		boolean first = true;
		if (b.length == 0) {
			out.write('\r');
			out.write('\n');
			return;
		}
		while (pos < b.length) {
			int max = first ? 72 : 71;
			int end = Math.min(b.length, pos + max);
			if (end < b.length) {
				while (end > pos && (b[end] & 0xC0) == 0x80) {
					end--;
				}
			}
			if (!first) {
				out.write(' ');
			}
			out.write(b, pos, end - pos);
			out.write('\r');
			out.write('\n');
			pos = end;
			first = false;
		}
	}
}
