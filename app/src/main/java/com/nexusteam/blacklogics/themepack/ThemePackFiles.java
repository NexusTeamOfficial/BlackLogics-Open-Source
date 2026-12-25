package com.nexusteam.blacklogics.themepack;

import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.security.MessageDigest;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Chhoti file helpers jo theme pack system me lagti hain: text padhna/likhna, sha256,
 * aur zip extract (zip-slip safe). Sab kuch try/catch me — kabhi crash nahi.
 */
final class ThemePackFiles {

    private static final String TAG = "ThemePack";

    private ThemePackFiles() {
    }

    static String readText(File f) {
        if (f == null || !f.exists()) return null;
        FileInputStream in = null;
        try {
            in = new FileInputStream(f);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
            return new String(out.toByteArray(), "UTF-8");
        } catch (Throwable t) {
            Log.e(TAG, "readText failed " + f, t);
            return null;
        } finally {
            closeQuietly(in);
        }
    }

    static boolean writeText(File f, String text) {
        FileOutputStream out = null;
        try {
            File parent = f.getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();
            out = new FileOutputStream(f);
            out.write(text.getBytes("UTF-8"));
            out.flush();
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "writeText failed " + f, t);
            return false;
        } finally {
            closeQuietly(out);
        }
    }

    static boolean copyStream(InputStream in, File out) {
        FileOutputStream fos = null;
        try {
            File parent = out.getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();
            fos = new FileOutputStream(out);
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) != -1) fos.write(buf, 0, n);
            fos.flush();
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "copyStream failed " + out, t);
            return false;
        } finally {
            closeQuietly(fos);
        }
    }

    static String sha256(File f) {
        if (f == null || !f.exists()) return null;
        FileInputStream in = null;
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            in = new FileInputStream(f);
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) != -1) md.update(buf, 0, n);
            byte[] d = md.digest();
            StringBuilder sb = new StringBuilder(d.length * 2);
            for (int i = 0; i < d.length; i++) {
                int v = d[i] & 0xFF;
                if (v < 16) sb.append('0');
                sb.append(Integer.toHexString(v));
            }
            return sb.toString();
        } catch (Throwable t) {
            Log.e(TAG, "sha256 failed " + f, t);
            return null;
        } finally {
            closeQuietly(in);
        }
    }

    /** Zip ko outDir me extract karta hai. Zip-slip entries skip. */
    static boolean unzip(File zip, File outDir) {
        ZipInputStream zis = null;
        try {
            if (!outDir.exists()) outDir.mkdirs();
            String rootPath = outDir.getCanonicalPath() + File.separator;
            zis = new ZipInputStream(new FileInputStream(zip));
            ZipEntry e;
            while ((e = zis.getNextEntry()) != null) {
                String name = e.getName();
                if (name == null || name.length() == 0) continue;
                File target = new File(outDir, name);
                String targetPath = target.getCanonicalPath();
                if (!targetPath.startsWith(rootPath)) {
                    Log.w(TAG, "zip-slip skipped: " + name);
                    continue;
                }
                if (e.isDirectory()) {
                    target.mkdirs();
                } else {
                    File parent = target.getParentFile();
                    if (parent != null && !parent.exists()) parent.mkdirs();
                    FileOutputStream fos = new FileOutputStream(target);
                    try {
                        byte[] buf = new byte[8192];
                        int n;
                        while ((n = zis.read(buf)) != -1) fos.write(buf, 0, n);
                        fos.flush();
                    } finally {
                        closeQuietly(fos);
                    }
                }
                zis.closeEntry();
            }
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "unzip failed " + zip, t);
            return false;
        } finally {
            closeQuietly(zis);
        }
    }

    static void deleteTree(File f) {
        if (f == null || !f.exists()) return;
        try {
            if (f.isDirectory()) {
                File[] kids = f.listFiles();
                if (kids != null) {
                    for (int i = 0; i < kids.length; i++) deleteTree(kids[i]);
                }
            }
            f.delete();
        } catch (Throwable t) {
            Log.e(TAG, "deleteTree failed " + f, t);
        }
    }

    static void closeQuietly(Closeable c) {
        if (c == null) return;
        try {
            c.close();
        } catch (Throwable ignored) {
        }
    }

    static void closeQuietly(InputStream in) {
        if (in == null) return;
        try {
            in.close();
        } catch (Throwable ignored) {
        }
    }

    static void closeQuietly(OutputStream out) {
        if (out == null) return;
        try {
            out.close();
        } catch (Throwable ignored) {
        }
    }
}
