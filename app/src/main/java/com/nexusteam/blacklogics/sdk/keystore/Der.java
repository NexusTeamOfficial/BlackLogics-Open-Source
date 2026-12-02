package com.nexusteam.sdk.project.keystore;

import java.io.ByteArrayOutputStream;
import java.math.BigInteger;

/** Chhota DER encoder/decoder (sirf jitna signing aur certificate banane ko chahiye). */
public final class Der {

	private Der() {
	}

	public static final class Header {
		public final int tag;
		public final int contentStart;
		public final int contentLength;

		Header(int tag, int contentStart, int contentLength) {
			this.tag = tag;
			this.contentStart = contentStart;
			this.contentLength = contentLength;
		}

		public int end() {
			return contentStart + contentLength;
		}
	}

	// ---------- encode ----------

	public static byte[] tlv(int tag, byte[]... parts) {
		int len = 0;
		for (int i = 0; i < parts.length; i++) {
			len += parts[i].length;
		}
		ByteArrayOutputStream out = new ByteArrayOutputStream(len + 8);
		out.write(tag);
		writeLength(out, len);
		for (int i = 0; i < parts.length; i++) {
			out.write(parts[i], 0, parts[i].length);
		}
		return out.toByteArray();
	}

	private static void writeLength(ByteArrayOutputStream out, int len) {
		if (len < 128) {
			out.write(len);
			return;
		}
		int n = (len > 0xFFFFFF) ? 4 : (len > 0xFFFF) ? 3 : (len > 0xFF) ? 2 : 1;
		out.write(0x80 | n);
		for (int i = n - 1; i >= 0; i--) {
			out.write((len >> (8 * i)) & 0xFF);
		}
	}

	public static byte[] sequence(byte[]... p) {
		return tlv(0x30, p);
	}

	public static byte[] set(byte[]... p) {
		return tlv(0x31, p);
	}

	public static byte[] integer(BigInteger v) {
		return tlv(0x02, v.toByteArray());
	}

	public static byte[] integer(int v) {
		return integer(BigInteger.valueOf(v));
	}

	public static byte[] octetString(byte[] v) {
		return tlv(0x04, v);
	}

	public static byte[] bitString(byte[] v) {
		byte[] c = new byte[v.length + 1];
		System.arraycopy(v, 0, c, 1, v.length);
		return tlv(0x03, c);
	}

	public static byte[] nullValue() {
		return new byte[] {0x05, 0x00};
	}

	/** [n] constructed, context-specific */
	public static byte[] context(int n, byte[]... p) {
		return tlv(0xA0 | n, p);
	}

	public static byte[] oid(String dotted) {
		String[] parts = dotted.split("\\.");
		long[] arcs = new long[parts.length];
		for (int i = 0; i < parts.length; i++) {
			arcs[i] = Long.parseLong(parts[i]);
		}
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		writeBase128(out, arcs[0] * 40 + arcs[1]);
		for (int i = 2; i < arcs.length; i++) {
			writeBase128(out, arcs[i]);
		}
		return tlv(0x06, out.toByteArray());
	}

	private static void writeBase128(ByteArrayOutputStream out, long v) {
		int n = 1;
		while ((v >> (7 * n)) > 0) {
			n++;
		}
		for (int i = n - 1; i >= 0; i--) {
			int b = (int) ((v >> (7 * i)) & 0x7F);
			if (i > 0) {
				b |= 0x80;
			}
			out.write(b);
		}
	}

	// ---------- decode ----------

	public static Header header(byte[] b, int off) {
		if (off + 2 > b.length) {
			throw new IllegalArgumentException("DER truncated");
		}
		int tag = b[off] & 0xFF;
		int p = off + 1;
		int l = b[p++] & 0xFF;
		if (l >= 0x80) {
			int n = l & 0x7F;
			if (n == 0 || n > 4 || p + n > b.length) {
				throw new IllegalArgumentException("bad DER length");
			}
			l = 0;
			for (int i = 0; i < n; i++) {
				l = (l << 8) | (b[p++] & 0xFF);
			}
		}
		if (l < 0 || p + l > b.length) {
			throw new IllegalArgumentException("DER length out of range");
		}
		return new Header(tag, p, l);
	}

	public static String oidToString(byte[] b, int off, int len) {
		StringBuilder sb = new StringBuilder();
		long v = 0;
		boolean first = true;
		for (int i = off; i < off + len; i++) {
			v = (v << 7) | (b[i] & 0x7F);
			if ((b[i] & 0x80) == 0) {
				if (first) {
					long a = v < 80 ? v / 40 : 2;
					long c = v - a * 40;
					sb.append(a).append('.').append(c);
					first = false;
				} else {
					sb.append('.').append(v);
				}
				v = 0;
			}
		}
		return sb.toString();
	}
}
