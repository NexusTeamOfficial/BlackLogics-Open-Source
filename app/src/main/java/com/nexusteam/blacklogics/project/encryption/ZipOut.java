package com.nexusteam.blacklogics.project.encryption;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

public class ZipOut {

    // Android R+ requires resources.arsc (and STORED native libs) to start
    // on a 4-byte boundary inside the APK. This is what "zipalign" normally
    // guarantees - we replicate the minimum needed here.
    private static final int ALIGN = 4;

    // Uncompressed native libraries are mapped straight out of the APK, so the
    // platform wants their data page aligned (the rule "zipalign -p 4096"
    // applies). Only used for entries this class stores uncompressed.
    private static final int SO_ALIGN = 4096;

    private static final int BUF_SIZE = 64 * 1024;

    private ZipFile inputZipFile;
    private final String outPath;
    private CountingOutputStream counting;
    private ZipOutputStream zos;
    private final Set<String> saveList = new HashSet<>();
    private final Set<String> removeList = new HashSet<>();
    private final List<String> entries = new ArrayList<>();
    private boolean inputOwnedByUs = false;
    private boolean closed = false;

    public ZipOut(String outPath) throws Exception {
        this.outPath = outPath;
        File out = new File(outPath);
        if (out.exists()) {
            out.delete();
        }
        File parent = out.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        this.counting = new CountingOutputStream(new FileOutputStream(out));
        this.zos = new ZipOutputStream(counting);
    }

    public ZipOut setInput(ZipFile zipFile) throws Exception {
        this.inputZipFile = zipFile;
        this.inputOwnedByUs = false;
        readZip(inputZipFile);
        return this;
    }

    public ZipOut setInput(String apkPath) throws Exception {
        this.inputZipFile = new ZipFile(apkPath);
        this.inputOwnedByUs = true;
        readZip(inputZipFile);
        return this;
    }

    public void addFile(String entry, byte[] data) throws IOException {
        if (closed) throw new IOException("ZipOut already closed");
        ZipEntry ze = new ZipEntry(entry);
        if (shouldStore(entry)) {
            writeStored(ze, data, alignmentFor(entry));
        } else {
            ze.setMethod(ZipEntry.DEFLATED);
            zos.putNextEntry(ze);
            zos.write(data);
            zos.closeEntry();
        }
        saveList.add(entry);
    }

    public void removeFile(String entry) {
        removeList.add(entry);
    }

    public void save() throws Exception {
        if (closed) return;
        if (inputZipFile == null) {
            throw new IOException("input ZipFile not set");
        }

        try {
            for (String key : entries) {
                if (removeList.contains(key) || saveList.contains(key)) {
                    continue;
                }
                ZipEntry inEntry = inputZipFile.getEntry(key);
                if (inEntry == null) continue;

                ZipEntry outEntry = new ZipEntry(key);

                boolean store = shouldStore(key) || inEntry.getMethod() == ZipEntry.STORED;

                if (store) {
                    long size = inEntry.getSize();
                    long crc = inEntry.getCrc();
                    if (size < 0 || crc < 0) {
                        // Sizes missing from the central directory: measure once.
                        CRC32 c = new CRC32();
                        long counted = 0;
                        try (InputStream cs = inputZipFile.getInputStream(inEntry)) {
                            byte[] buf = new byte[BUF_SIZE];
                            int n;
                            while ((n = cs.read(buf)) != -1) {
                                c.update(buf, 0, n);
                                counted += n;
                            }
                        }
                        size = counted;
                        crc = c.getValue();
                    }
                    try (InputStream is = inputZipFile.getInputStream(inEntry)) {
                        writeStored(outEntry, size, crc, alignmentFor(key), is);
                    }
                } else {
                    outEntry.setMethod(ZipEntry.DEFLATED);
                    zos.putNextEntry(outEntry);
                    try (InputStream is = inputZipFile.getInputStream(inEntry)) {
                        copy(is, zos);
                    }
                    zos.closeEntry();
                }
            }
        } finally {
            try {
                if (zos != null) {
                    zos.close();
                    zos = null;
                }
            } catch (IOException ignored) {
            }

            if (inputOwnedByUs && inputZipFile != null) {
                try {
                    inputZipFile.close();
                } catch (IOException ignored) {
                }
                inputZipFile = null;
            }
            closed = true;
        }
    }

    private void writeStored(ZipEntry ze, byte[] data, int align) throws IOException {
        CRC32 crc = new CRC32();
        crc.update(data);
        writeStored(ze, data.length, crc.getValue(), align,
                new java.io.ByteArrayInputStream(data));
    }

    /**
     * Writes one uncompressed entry, padding its extra field so the data
     * starts on an {@code align}-byte boundary. Size and CRC must be known
     * up front (that is a requirement of STORED entries).
     */
    private void writeStored(ZipEntry ze, long size, long crc, int align, InputStream in)
            throws IOException {
        ze.setMethod(ZipEntry.STORED);
        ze.setSize(size);
        ze.setCompressedSize(size);
        ze.setCrc(crc);
        alignEntry(ze, align);
        zos.putNextEntry(ze);
        copy(in, zos);
        zos.closeEntry();
    }

    /**
     * Pads the entry's extra field so the file data lands on an ALIGN-byte
     * boundary in the output zip. This is what the Android R+ installer
     * checks for resources.arsc (and what zipalign normally does for every
     * STORED entry). Without this, STORED-but-unaligned entries fail with:
     * "resources.arsc of installed APKs to be stored uncompressed and
     * aligned on a 4-byte boundary".
     */
    private void alignEntry(ZipEntry ze, int align) {
        try {
            byte[] nameBytes = ze.getName().getBytes("UTF-8");
            byte[] existingExtra = ze.getExtra();
            int existingLen = existingExtra != null ? existingExtra.length : 0;

            long headerStart = counting.getCount();
            // 30 = fixed size of a ZIP local file header.
            long dataOffsetNoPad = headerStart + 30L + nameBytes.length + existingLen;
            int rem = (int) (dataOffsetNoPad % align);
            int padLen = (rem == 0) ? 0 : (align - rem);

            if (padLen == 0) {
                return;
            }
            if (padLen < 4) {
                // Need at least 4 bytes to hold a valid extra-field sub-header.
                // Adding one full `align` keeps the remainder unchanged.
                padLen += align;
            }

            int dataLen = padLen - 4;
            byte[] padExtra = new byte[padLen];
            // Sub-field header: id = 0x0000 (ignored/padding), little-endian size.
            padExtra[0] = 0x00;
            padExtra[1] = 0x00;
            padExtra[2] = (byte) (dataLen & 0xFF);
            padExtra[3] = (byte) ((dataLen >> 8) & 0xFF);
            // remaining bytes default to 0

            byte[] combined;
            if (existingLen > 0) {
                combined = new byte[existingLen + padLen];
                System.arraycopy(existingExtra, 0, combined, 0, existingLen);
                System.arraycopy(padExtra, 0, combined, existingLen, padLen);
            } else {
                combined = padExtra;
            }
            ze.setExtra(combined);
        } catch (UnsupportedEncodingException e) {
            // Should never happen (UTF-8 is always supported); skip alignment
            // rather than fail the whole build.
        }
    }

    private static boolean shouldStore(String name) {
        if (name == null) return false;
        String n = name.toLowerCase();
        return n.equals("resources.arsc")
                || n.endsWith(".so")
                || n.endsWith(".arsc");
    }

    /** Alignment (bytes) the data of a STORED entry must start on. */
    static int alignmentFor(String name) {
        if (name == null) return ALIGN;
        return name.toLowerCase().endsWith(".so") ? SO_ALIGN : ALIGN;
    }

    private void readZip(ZipFile zip) throws Exception {
        entries.clear();
        // LinkedHashSet: keep input order but never write the same name twice
        // (ZipOutputStream throws on a duplicate entry).
        Set<String> seen = new java.util.LinkedHashSet<>();
        Enumeration<? extends ZipEntry> enums = zip.entries();
        while (enums.hasMoreElements()) {
            String name = enums.nextElement().getName();
            if (seen.add(name)) {
                entries.add(name);
            }
        }
    }

    /** Streams one entry at a time so a large asset never has to sit in RAM. */
    private static void copy(InputStream in, OutputStream out) throws IOException {
        byte[] buf = new byte[BUF_SIZE];
        int n;
        while ((n = in.read(buf)) != -1) {
            out.write(buf, 0, n);
        }
    }

    /**
     * Tracks exact bytes written so far to the underlying file, so we know
     * the real offset of the next local file header before writing it.
     */
    private static class CountingOutputStream extends FilterOutputStream {
        private long count = 0;

        CountingOutputStream(OutputStream out) {
            super(out);
        }

        @Override
        public void write(int b) throws IOException {
            out.write(b);
            count++;
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            out.write(b, off, len);
            count += len;
        }

        long getCount() {
            return count;
        }
    }
}
