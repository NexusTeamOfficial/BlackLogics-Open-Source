package com.nexusteam.blacklogics.project.encryption.dex;

import android.content.Context;
import android.util.Log;

import com.nexusteam.blacklogics.project.encryption.FileEncryptor;
import com.nexusteam.blacklogics.project.encryption.ZipOut;
import com.nexusteam.blacklogics.project.encryption.ZipXOREncoder;
import com.nexusteam.blacklogics.project.encryption.DexFileExtractor;
import com.nexusteam.blacklogics.utils.FileUtil;
import com.apk.axml.aXMLEncoder;
import com.apk.axml.aXMLDecoder;
import com.google.gson.Gson;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * 1:1 port of original ReverseXpert / Dexpacker MainActivity._EncDex
 *
 * Flow (same as original):
 *  1. Read packageName from APK
 *  2. Decode AndroidManifest → extract android:name (Loadername)
 *  3. If name empty → fail (original shows Error)
 *  4. Replace Application → com.SecShell.SecShell.AP
 *  5. Encode binary manifest
 *  6. For each classes*.dex:
 *       XOR with packageName → assets/ijiami*.dat
 *       remove original dex entry
 *  7. Config JSON:
 *       dex       = ijiami.dat[,ijiami2.dat...]   (same Gson+replace hack)
 *       sub       = com.SecShell.SecShell.AP
 *       application = packageName + "." + stripLeadingDot(Loadername)
 *       check*    = "false"
 *  8. AES-encrypt config with packageName → assets/3676D55F84497CBEADFC614C1B1B62FC
 *  9. Inject loader classes.dex from assets
 * 10. Save APK
 */
public class ApkProtector {

    private static final String TAG = "ApkProtector";
    private static final String LOADER_APP = "com.SecShell.SecShell.AP";
    private static final String CONFIG_ASSET = "3676D55F84497CBEADFC614C1B1B62FC";

    private final Context context;
    private final Gson gson = new Gson();

    public ApkProtector(Context context) {
        this.context = context;
    }

    public String protectWithDexEncryption(String inputApkPath) throws Exception {
        Log.i(TAG, "Starting DEX protection (1:1 original): " + inputApkPath);

        File inputApk = new File(inputApkPath);
        if (!inputApk.exists() || inputApk.length() < 1000) {
            throw new Exception("Input APK missing or too small: " + inputApkPath);
        }

        // ---------- packageName (original: getPackageArchiveInfo) ----------
        android.content.pm.PackageInfo pckgInfo = context.getPackageManager()
                .getPackageArchiveInfo(inputApkPath, android.content.pm.PackageManager.GET_ACTIVITIES);
        if (pckgInfo == null || pckgInfo.packageName == null || pckgInfo.packageName.trim().isEmpty()) {
            throw new Exception("Failed to parse APK package name");
        }
        pckgInfo.applicationInfo.sourceDir = inputApkPath;
        pckgInfo.applicationInfo.publicSourceDir = inputApkPath;
        final String pckgName = pckgInfo.packageName.trim();
        Log.i(TAG, "packageName=" + pckgName);

        // ---------- manifest → Loadername (original _axml2xml + _EditManifestcode) ----------
        String manifestXml = parseAndroidManifest(inputApkPath);
        String loaderName = extractApplicationName(manifestXml);

        // Original: if (originalName.equals("")) { Error; return; }
        if (loaderName == null || loaderName.trim().isEmpty()) {
            throw new Exception("AndroidManifest has no android:name on <application>. "
                    + "Original Dexpacker also refuses empty Application name. "
                    + "Set e.g. android:name=\".BlackApplication\"");
        }
        loaderName = loaderName.trim();
        Log.i(TAG, "Loadername(raw)=" + loaderName);

        // application = pckgName + "." + _h(Loadername)
        // _h = replaceFirst("\\.", "")
        final String realApplication = pckgName + "." + stripLeadingDot(loaderName);
        Log.i(TAG, "config.application=" + realApplication);

        // ---------- rewrite manifest Application → SecShell ----------
        String updatedContent = replaceApplicationName(manifestXml, LOADER_APP);
        if (updatedContent == null || !updatedContent.contains(LOADER_APP)) {
            throw new Exception("Failed to set Application to " + LOADER_APP);
        }
        byte[] encodedManifest = encodeXmlToBinary(updatedContent);
        if (encodedManifest == null || encodedManifest.length < 50) {
            throw new Exception("Binary AndroidManifest encode failed");
        }

        // ---------- temp dirs ----------
        String tempDir = context.getCacheDir().getAbsolutePath()
                + "/dexpacker_" + System.currentTimeMillis() + "/";
        String tempAssetsDir = tempDir + "assets/";
        FileUtil.makeDir(tempDir);
        FileUtil.makeDir(tempAssetsDir);

        // ---------- loader classes.dex from assets (original) ----------
        File loaderDexFile = new File(tempDir, "classes.dex");
        extractAssetToFile("classes.dex", loaderDexFile);
        if (!loaderDexFile.exists() || loaderDexFile.length() < 100) {
            cleanup(tempDir);
            throw new Exception("Loader classes.dex missing in assets/");
        }

        // original output: replace(".apk", "_encrypted.apk")
        String outputApkPath = inputApkPath.replace(".apk", "_encrypted.apk");
        if (outputApkPath.equals(inputApkPath)) {
            outputApkPath = inputApkPath + "_encrypted.apk";
        }
        File outFile = new File(outputApkPath);
        if (outFile.exists()) {
            outFile.delete();
        }

        // ---------- encrypt dex + build zip (original _EncDex loop) ----------
        try (ZipFile inputZip = new ZipFile(inputApkPath)) {
            ZipOut zipOut = new ZipOut(outputApkPath);
            zipOut.setInput(inputZip);

            List<String> dexFiles = DexFileExtractor.getDexFileNames(inputApkPath);
            if (dexFiles == null || dexFiles.isEmpty()) {
                cleanup(tempDir);
                throw new Exception("No classes*.dex in APK");
            }
            Log.i(TAG, "dex list=" + dexFiles);

            List<String> dexListForConfig = new ArrayList<String>(dexFiles);

            for (int i = 0; i < dexFiles.size(); i++) {
                String dexFile = dexFiles.get(i);

                // original: replace("classes","ijiami").replace("dex","dat")
                String dexConfig = dexFile.replace("classes", "ijiami").replace("dex", "dat");
                String localPath = tempAssetsDir + dexConfig;
                String entryName = "assets/" + dexConfig;

                File encryptedFile = new File(localPath);
                File parent = encryptedFile.getParentFile();
                if (parent != null && !parent.exists()) {
                    parent.mkdirs();
                }

                // XOR key = packageName (original)
                ZipXOREncoder encoder = new ZipXOREncoder(inputApkPath);
                encoder.encodeFileFromZip(dexFile, encryptedFile, pckgName);

                if (!encryptedFile.exists() || encryptedFile.length() < 50) {
                    cleanup(tempDir);
                    throw new Exception("XOR encrypt failed for " + dexFile);
                }

                byte[] encrypted = Files.readAllBytes(encryptedFile.toPath());
                zipOut.addFile(entryName, encrypted);
                zipOut.removeFile(dexFile);

                Log.i(TAG, "encrypted " + dexFile + " -> " + entryName
                        + " (" + encrypted.length + " bytes)");
            }

            // ---------- config (exact original Gson + replace chain) ----------
            // Original:
            //   Config.put("dex", new Gson().toJson(dexlist)
            //       .replace("]", "")
            //       .replace("classes", "ijiami")
            //       .replace("dex", "dat")
            //       .replace("[", "")
            //       .replace("\"", ""));
            String dexConfigValue = gson.toJson(dexListForConfig)
                    .replace("]", "")
                    .replace("classes", "ijiami")
                    .replace("dex", "dat")
                    .replace("[", "")
                    .replace("\"", "");

            Map<String, Object> config = new HashMap<String, Object>();
            config.put("dex", dexConfigValue);
            config.put("sub", LOADER_APP);
            config.put("application", realApplication);
            config.put("checkVPN", "false");
            config.put("checkRoot", "false");
            config.put("checkXposed", "false");
            config.put("checkVirtual", "false");

            String configJson = gson.toJson(config);
            Log.i(TAG, "config json=" + configJson);

            String configPath = tempAssetsDir + CONFIG_ASSET;
            FileUtil.writeFile(configPath, configJson);

            // AES encrypt in-place with packageName (original FileEncryptor)
            FileEncryptor fileEncryptor = new FileEncryptor(pckgName);
            fileEncryptor.encryptFile(configPath, configPath);

            File configFile = new File(configPath);
            if (!configFile.exists() || configFile.length() < 16) {
                cleanup(tempDir);
                throw new Exception("Config encrypt failed");
            }
            byte[] configData = Files.readAllBytes(configFile.toPath());
            zipOut.addFile("assets/" + CONFIG_ASSET, configData);

            // ---------- manifest + loader dex ----------
            zipOut.addFile("AndroidManifest.xml", encodedManifest);

            byte[] loaderDex = Files.readAllBytes(loaderDexFile.toPath());
            zipOut.addFile("classes.dex", loaderDex);

            zipOut.save();
        }

        File result = new File(outputApkPath);
        if (!result.exists() || result.length() < 1000) {
            cleanup(tempDir);
            throw new Exception("Protected APK not created: " + outputApkPath);
        }

        Log.i(TAG, "Protected APK ready: " + outputApkPath + " (" + result.length() + " bytes)");
        cleanup(tempDir);
        return outputApkPath;
    }

    // ============================================================
    // Original helpers
    // ============================================================

    /** Original: _h(str) = str.replaceFirst("\\.", "") */
    static String stripLeadingDot(String str) {
        if (str == null || str.isEmpty()) return "";
        return str.replaceFirst("\\.", "");
    }

    /**
     * Original regex:
     *   <application(\s[^>]*)?\sandroid:name="([^"]*)"
     */
    private String extractApplicationName(String manifestXml) {
        if (manifestXml == null) return "";
        Pattern pattern = Pattern.compile(
                "<application(\\s[^>]*)?\\sandroid:name=\"([^\"]*)\"");
        Matcher matcher = pattern.matcher(manifestXml);
        if (matcher.find()) {
            String name = matcher.group(2);
            return name == null ? "" : name;
        }
        return "";
    }

    /**
     * Original replace:
     *   replaceAll("<application(\\s[^>]*)?\\sandroid:name=\"[^\"]*\"",
     *              "<application$1 android:name=\"com.SecShell.SecShell.AP\"")
     *   if unchanged:
     *   replaceAll("<application(\\s[^>]*)?>",
     *              "<application$1 android:name=\"com.SecShell.SecShell.AP\">")
     */
    private String replaceApplicationName(String originalXml, String newAppName) {
        if (originalXml == null) return null;

        String updated = originalXml.replaceAll(
                "<application(\\s[^>]*)?\\sandroid:name=\"[^\"]*\"",
                "<application$1 android:name=\"" + newAppName + "\""
        );

        if (originalXml.equals(updated)) {
            updated = originalXml.replaceAll(
                    "<application(\\s[^>]*)?>",
                    "<application$1 android:name=\"" + newAppName + "\">"
            );
        }
        return updated;
    }

    private String parseAndroidManifest(String apkPath) throws Exception {
        ZipFile zip = null;
        try {
            zip = new ZipFile(apkPath);
            ZipEntry entry = zip.getEntry("AndroidManifest.xml");
            if (entry == null) {
                throw new IOException("AndroidManifest.xml missing");
            }
            InputStream is = zip.getInputStream(entry);
            try {
                String xml = new aXMLDecoder().decode(is);
                if (xml == null) {
                    throw new IOException("aXMLDecoder returned null");
                }
                return xml.trim();
            } finally {
                is.close();
            }
        } finally {
            if (zip != null) {
                try {
                    zip.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    private byte[] encodeXmlToBinary(String xml) throws Exception {
        aXMLEncoder encoder = new aXMLEncoder();
        return encoder.encodeString(context, xml);
    }

    private void extractAssetToFile(String assetName, File dest) throws Exception {
        InputStream input = null;
        OutputStream output = null;
        try {
            input = context.getAssets().open(assetName);
            File parent = dest.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            output = new FileOutputStream(dest);
            byte[] buf = new byte[8192];
            int len;
            while ((len = input.read(buf)) > 0) {
                output.write(buf, 0, len);
            }
            output.flush();
        } catch (Exception e) {
            throw new Exception("Failed to extract asset: " + assetName, e);
        } finally {
            try {
                if (output != null) output.close();
            } catch (IOException ignored) {
            }
            try {
                if (input != null) input.close();
            } catch (IOException ignored) {
            }
        }
    }

    private void cleanup(String tempDir) {
        try {
            FileUtil.deleteFile(tempDir);
        } catch (Exception ignored) {
        }
    }
}
