package com.nexusteam.blacklogics.project.encryption;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipFile;

/**
 * Post-processing pass that makes an APK acceptable to the Android R+
 * (API 30+) installer, which refuses to install when
 *   "the resources.arsc of installed APKs [is not] stored uncompressed and
 *    aligned on a 4-byte boundary"
 * (PackageManagerService / Installer error -124, and the same check in
 * "adb install").
 *
 * ApkBuilder (sdklib) and any plain ZipOutputStream write the entries
 * back-to-back, so resources.arsc ends up compressed, or stored but at an
 * arbitrary offset. This class rewrites the zip once, in place, so that:
 *   - resources.arsc is STORED and its data starts on a 4-byte boundary
 *   - every uncompressed .so starts on a 4096-byte boundary
 *   - every other STORED entry starts on a 4-byte boundary
 *
 * Run it on the unsigned APK, BEFORE signing: a v2 signature covers the whole
 * file, so the zip must not be rewritten after it is signed.
 */
public final class ZipAligner {

    private ZipAligner() {
    }

    /**
     * Aligns {@code apk} in place (through a temp file next to it) and returns
     * a one-per-line report of what was found, for the build log.
     */
    public static String alignInPlace(File apk) throws Exception {
        if (apk == null || !apk.isFile()) {
            throw new IOException("APK not found: " + apk);
        }
        long inSize = apk.length();
        int inCount = countEntries(apk);
        File tmp = new File(apk.getAbsolutePath() + ".aligned");
        if (tmp.exists() && !tmp.delete()) {
            throw new IOException("Cannot delete stale file: " + tmp);
        }

        ZipFile in = null;
        try {
            in = new ZipFile(apk);
            new ZipOut(tmp.getAbsolutePath()).setInput(in).save();
        } catch (Exception e) {
            if (tmp.exists()) tmp.delete();
            throw e;
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException ignored) {
                }
            }
        }

        // Never replace a good APK with a bad rewrite: every entry of the input
        // must be present in the output with the same size and CRC.
        String problem = checkRewrite(apk, tmp);
        if (problem != null) {
            long outSize = tmp.length();
            tmp.delete();
            return "SKIPPED - " + apk.getName() + " (" + inSize + " bytes, "
                    + inCount + " entries) left untouched: rewrite rejected ("
                    + problem + "; rewrite was " + outSize + " bytes)";
        }

        if (!apk.delete()) {
            tmp.delete();
            throw new IOException("Cannot replace " + apk.getAbsolutePath());
        }
        if (!tmp.renameTo(apk)) {
            copy(tmp, apk);
            tmp.delete();
        }
        String report = verify(apk);
        saveReport(apk, report);
        return report;
    }

    /** @return null when the rewrite is complete, otherwise what is wrong. */
    private static String checkRewrite(File src, File dst) throws IOException {
        if (!dst.isFile() || dst.length() < 22) {
            return "no output written";
        }
        ZipFile a = null;
        ZipFile b = null;
        try {
            a = new ZipFile(src);
            b = new ZipFile(dst);
            int na = a.size();
            int nb = b.size();
            if (na == 0) {
                return "input has no entries";
            }
            if (na != nb) {
                return "entry count " + na + " -> " + nb;
            }
            java.util.Enumeration<? extends java.util.zip.ZipEntry> it = a.entries();
            while (it.hasMoreElements()) {
                java.util.zip.ZipEntry x = it.nextElement();
                java.util.zip.ZipEntry y = b.getEntry(x.getName());
                if (y == null) {
                    return "missing entry " + x.getName();
                }
                if (y.getSize() != x.getSize() || y.getCrc() != x.getCrc()) {
                    return "content differs on " + x.getName();
                }
            }
            return null;
        } finally {
            if (a != null) {
                try {
                    a.close();
                } catch (IOException ignored) {
                }
            }
            if (b != null) {
                try {
                    b.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    private static int countEntries(File apk) {
        ZipFile z = null;
        try {
            z = new ZipFile(apk);
            return z.size();
        } catch (IOException e) {
            return -1;
        } finally {
            if (z != null) {
                try {
                    z.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    private static void copy(File from, File to) throws IOException {
        InputStream is = new FileInputStream(from);
        try {
            OutputStream os = new FileOutputStream(to);
            try {
                byte[] buf = new byte[64 * 1024];
                int n;
                while ((n = is.read(buf)) != -1) {
                    os.write(buf, 0, n);
                }
                os.flush();
            } finally {
                os.close();
            }
        } finally {
            is.close();
        }
    }

    /**
     * Same as {@link #verify(File)} but also drops the report next to the APK
     * as &lt;name&gt;.zipalign.txt, so the result can be shared without the log.
     */
    public static String verifyAndSave(File apk) throws IOException {
        String report = verify(apk);
        saveReport(apk, report);
        return report;
    }

    /** Best effort: never let a report file break the build. */
    private static void saveReport(File apk, String report) {
        if (apk == null) return;
        File out = new File(apk.getParentFile(), apk.getName() + ".zipalign.txt");
        OutputStream os = null;
        try {
            os = new FileOutputStream(out);
            os.write(report.getBytes("UTF-8"));
            os.flush();
        } catch (Exception ignored) {
        } finally {
            if (os != null) {
                try {
                    os.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    /**
     * Reads the zip structure back and reports the alignment of every entry
     * the installer cares about. First line is a verdict: OK or BAD.
     */
    public static String verify(File apk) throws IOException {
        List<String> lines = new ArrayList<String>();
        int entryCount = 0;
        boolean arscSeen = false;
        boolean arscOk = false;
        int badCount = 0;

        RandomAccessFile raf = new RandomAccessFile(apk, "r");
        try {
            long len = raf.length();
            long eocd = findEocd(raf, len);
            if (eocd < 0) {
                throw new IOException("Not a zip file (no end of central directory)");
            }
            raf.seek(eocd + 10);
            int totalEntries = readU16(raf);
            entryCount = totalEntries;
            readU32(raf);                 // central directory size
            long cdOffset = readU32(raf); // central directory offset
            if (cdOffset == 0xFFFFFFFFL) {
                throw new IOException("Zip64 APKs are not supported");
            }

            raf.seek(cdOffset);
            for (int i = 0; i < totalEntries; i++) {
                if (readU32(raf) != 0x02014b50L) {
                    throw new IOException("Bad central directory entry #" + i);
                }
                // Fields after the signature: skip to method(10), name len(28),
                // extra len(30), comment len(32), local header offset(42).
                raf.seek(raf.getFilePointer() + 6);
                int method = readU16(raf);
                raf.seek(raf.getFilePointer() + 16); // time, date, crc, csize, usize
                int nameLen = readU16(raf);
                int extraLen = readU16(raf);
                int commentLen = readU16(raf);
                raf.seek(raf.getFilePointer() + 8); // disk start, internal attrs, external attrs
                long localOffset = readU32(raf);

                byte[] nameBytes = new byte[nameLen];
                raf.readFully(nameBytes);
                String name = new String(nameBytes, "UTF-8");

                // Advance to the next central directory record.
                long next = raf.getFilePointer() + extraLen + commentLen;

                long saved = raf.getFilePointer();
                raf.seek(localOffset);
                if (readU32(raf) != 0x04034b50L) {
                    throw new IOException("Bad local header for " + name);
                }
                raf.seek(raf.getFilePointer() + 4);  // version, flags
                int localMethod = readU16(raf);
                raf.seek(raf.getFilePointer() + 16); // time, date, crc, csize, usize
                int localNameLen = readU16(raf);
                int localExtraLen = readU16(raf);
                long dataOffset = localOffset + 30 + localNameLen + localExtraLen;
                raf.seek(saved);
                raf.seek(next);

                boolean stored = (localMethod == 0);
                boolean isArsc = "resources.arsc".equals(name);
                boolean isSo = name.toLowerCase().endsWith(".so");

                if (isArsc) {
                    arscSeen = true;
                    arscOk = stored && (dataOffset % 4 == 0);
                    lines.add("resources.arsc: " + (stored ? "STORED" : "DEFLATED")
                            + ", data @" + dataOffset
                            + (dataOffset % 4 == 0 ? " (4-byte aligned)" : " (NOT 4-byte aligned)")
                            + (arscOk ? " OK" : " <-- INSTALL WILL FAIL"));
                    if (!arscOk) badCount++;
                } else if (stored && isSo && (dataOffset % 4096 != 0)) {
                    // Only matters when the manifest keeps libs compressed-out
                    // (android:extractNativeLibs="false"); not an install blocker
                    // for a normal APK, so reported as a note.
                    lines.add("note: " + name + ": STORED, data @" + dataOffset
                            + " is not 4096-byte aligned (matters only when"
                            + " extractNativeLibs=false)");
                }
            }
        } finally {
            raf.close();
        }

        if (!arscSeen) {
            lines.add("resources.arsc: NOT FOUND in APK");
            badCount++;
        }

        StringBuilder sb = new StringBuilder();
        sb.append(badCount == 0 ? "OK" : "BAD")
          .append(" - ").append(apk.getName())
          .append(" (").append(apk.length()).append(" bytes, ")
          .append(entryCount).append(" entries)");
        for (String line : lines) {
            sb.append('\n').append("  ").append(line);
        }
        return sb.toString();
    }

    private static long findEocd(RandomAccessFile raf, long len) throws IOException {
        long maxBack = Math.min(len, 66 * 1024L);
        for (long pos = len - 22; pos >= len - maxBack && pos >= 0; pos--) {
            raf.seek(pos);
            if (readU32(raf) == 0x06054b50L) {
                return pos;
            }
        }
        return -1;
    }

    private static int readU16(RandomAccessFile raf) throws IOException {
        int b0 = raf.read();
        int b1 = raf.read();
        if (b1 < 0) throw new IOException("Unexpected end of file");
        return (b1 << 8) | b0;
    }

    private static long readU32(RandomAccessFile raf) throws IOException {
        long b0 = raf.read();
        long b1 = raf.read();
        long b2 = raf.read();
        long b3 = raf.read();
        if (b3 < 0) throw new IOException("Unexpected end of file");
        return (b3 << 24) | (b2 << 16) | (b1 << 8) | b0;
    }
}
