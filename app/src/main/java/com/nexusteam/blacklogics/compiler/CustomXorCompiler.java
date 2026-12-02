package com.nexusteam.blacklogics.compiler;

import com.nexusteam.blacklogics.builder.ApplicationLoader;
import com.nexusteam.blacklogics.utils.FileUtil;
import com.nexusteam.blacklogics.builder.model.Project;
import com.nexusteam.blacklogics.builder.util.Decompress;
import com.nexusteam.blacklogics.compiler.exception.CompilerException;
import com.nexusteam.sdk.project.stringfog.StringfogHandler;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import android.util.Log;

/**
 * BlackLogics native string encryption (XOR + AES).
 *
 * Assets:
 *   customfog.zip  -> com/nexusteam/blacklogics/xorfog/XorStringRuntime.class
 *   aesfog.zip     -> com/nexusteam/blacklogics/aesfog/AesStringRuntime.class
 *
 * Engine from StringfogHandler: xor | aes
 * (base64/official handled by StringFogCompiler)
 *
 * Custom key mode: emits decode(byte[] data, byte[] key) so runtime matches.
 * Random mode: decode(byte[]) with DEFAULT_KEY baked in runtime class.
 */
public class CustomXorCompiler extends Compiler {

    private static final String TAG = "CustomXorFog";

    private static final String XOR_ASSET = "customfog.zip";
    private static final String AES_ASSET = "aesfog.zip";

    private static final String XOR_RUNTIME_PATH =
            "com/nexusteam/blacklogics/xorfog/XorStringRuntime.class";
    private static final String AES_RUNTIME_PATH =
            "com/nexusteam/blacklogics/aesfog/AesStringRuntime.class";

    private static final String XOR_OWNER = "com/nexusteam/blacklogics/xorfog/XorStringRuntime";
    private static final String AES_OWNER = "com/nexusteam/blacklogics/aesfog/AesStringRuntime";

    private static final byte[] XOR_DEFAULT_KEY = {
            (byte) 0x5A, (byte) 0x3C, (byte) 0xA7, (byte) 0x19,
            (byte) 0xF0, (byte) 0x6D, (byte) 0x92, (byte) 0x4B
    };

    private static final byte[] AES_DEFAULT_KEY = {
            (byte) 0x5A, (byte) 0x3C, (byte) 0xA7, (byte) 0x19,
            (byte) 0xF0, (byte) 0x6D, (byte) 0x92, (byte) 0x4B,
            (byte) 0x1E, (byte) 0xC8, (byte) 0x77, (byte) 0xB2,
            (byte) 0x0D, (byte) 0x55, (byte) 0xE3, (byte) 0x9A
    };

    private static final String[] SKIP_FRAGMENTS = {
            "xorfog/XorStringRuntime",
            "aesfog/AesStringRuntime",
            "R.class", "R$", "/BuildConfig",
    };

    private static final int ASM_API = detectAsmApi();

    private static int detectAsmApi() {
        int[] candidates = { 9 << 16, 7 << 16, 5 << 16, 4 << 16 };
        for (int cand : candidates) {
            if (hasAsmConstant(cand)) return cand;
        }
        return 4 << 16;
    }

    private static boolean hasAsmConstant(int value) {
        String[] names = { "ASM9", "ASM8", "ASM7", "ASM6", "ASM5", "ASM4" };
        for (String n : names) {
            try {
                java.lang.reflect.Field f = Opcodes.class.getField(n);
                if (f.getInt(null) == value) return true;
            } catch (Throwable ignored) { }
        }
        return false;
    }

    private final Project mProject;
    private File runtimeDir;

    private byte[] activeKey = XOR_DEFAULT_KEY;
    private int minStringLen = 1;
    private boolean useAes = false;
    private boolean useCustomKey = false;

    private int lastScannedCount;
    private String lastFailureReason;

    public CustomXorCompiler(Project project) {
        this.mProject = project;
        setProject(project);
        this.runtimeDir = new File(
                ApplicationLoader.applicationContext.getFilesDir(),
                "temp/customxorfog");
    }

    @Override
    public void prepare() throws CompilerException, IOException {
        onProgressUpdate("CustomXorFog > Preparing...");
        Log.d(TAG, "Preparing native string encryptor (ASM API=" + ASM_API + ")");

        if (!isEnabled()) {
            Log.d(TAG, "Disabled - skip prepare");
            return;
        }

        loadHandlerSettings();

        FileUtil.makeDir(runtimeDir.getAbsolutePath());
        ensureRuntimeClassExtracted();

        Log.d(TAG, "Ready engine=" + (useAes ? "AES" : "XOR")
                + " customKey=" + useCustomKey
                + " keyLen=" + activeKey.length
                + " minLen=" + minStringLen);
    }

    private void loadHandlerSettings() {
        try {
            StringfogHandler h = new StringfogHandler(mProject.getId());
            String engine = h.getEngine();
            useAes = StringfogHandler.ENGINE_AES.equals(engine);

            useCustomKey = StringfogHandler.KEY_MODE_CUSTOM.equals(h.getKeyMode());
            byte[] k = h.getEffectiveKeyBytes();
            if (k != null && k.length > 0) {
                if (useAes) {
                    activeKey = normalizeAesKey(k);
                } else {
                    activeKey = k;
                }
            } else {
                activeKey = useAes ? AES_DEFAULT_KEY : XOR_DEFAULT_KEY;
            }

            if (!useCustomKey) {
                activeKey = useAes ? AES_DEFAULT_KEY : XOR_DEFAULT_KEY;
            }

            minStringLen = h.getMinLength();
        } catch (Throwable t) {
            Log.w(TAG, "Handler load failed: " + t.getMessage());
            useAes = false;
            useCustomKey = false;
            activeKey = XOR_DEFAULT_KEY;
            minStringLen = 1;
        }
    }

    private static byte[] normalizeAesKey(byte[] key) {
        if (key == null || key.length == 0) return AES_DEFAULT_KEY;
        if (key.length == 16) return key;
        byte[] out = new byte[16];
        for (int i = 0; i < 16; i++) {
            out[i] = key[i % key.length];
        }
        return out;
    }

    @Override
    public void run() throws CompilerException, IOException {
        if (!isEnabled()) {
            onProgressUpdate("CustomXorFog > Skipped (disabled)");
            return;
        }

        onProgressUpdate("CustomXorFog > Injecting decoder runtime...");
        Log.d(TAG, "Injecting runtime class(es)");

        File destDir;
        try {
            destDir = getClassOutputDir();
        } catch (CompilerException e) {
            destDir = new File(mProject.getOutputFile(), "bin/classes");
            if (!destDir.exists()) destDir.mkdirs();
        }

        int copied = copyClassFiles(runtimeDir, destDir);
        Log.d(TAG, "Injected " + copied + " runtime class file(s)");

        onProgressUpdate("CustomXorFog > Encrypting strings ("
                + (useAes ? "AES" : "XOR") + "/ASM)...");

        int transformed;
        try {
            transformed = fogDirectory(destDir);
        } catch (Throwable t) {
            Log.e(TAG, "ASM transform failed: " + t.getMessage(), t);
            throw new CompilerException("CustomXorFog ASM transform failed: " + t.getMessage());
        }

        Log.d(TAG, "Complete. Transformed classes: " + transformed);

        if (transformed == 0) {
            String reason = (lastFailureReason != null)
                    ? lastFailureReason
                    : "no eligible .class files found - " + lastScannedCount
                      + " file(s) scanned in " + destDir.getAbsolutePath();
            Log.e(TAG, "Transformed 0 classes. Reason: " + reason);
            throw new CompilerException(
                    "CustomXorFog ran but transformed 0 classes. Reason: " + reason);
        }

        onProgressUpdate("CustomXorFog > Complete (" + transformed + " classes, "
                + (useAes ? "AES" : "XOR") + ")");
    }

    private int fogDirectory(File dir) throws Exception {
        List<File> classFiles = new ArrayList<File>();
        collectClassFiles(dir, classFiles);
        lastScannedCount = classFiles.size();

        int count = 0;
        for (File classFile : classFiles) {
            String path = classFile.getAbsolutePath().replace('\\', '/');
            boolean skip = false;
            for (String frag : SKIP_FRAGMENTS) {
                if (path.contains(frag)) { skip = true; break; }
            }
            if (skip) continue;

            try {
                byte[] original = readFile(classFile);
                byte[] transformed = transformClassBytes(original);
                if (transformed != null) {
                    writeFile(classFile, transformed);
                    count++;
                }
            } catch (Throwable t) {
                Log.e(TAG, "Skip class " + classFile.getName() + ": "
                        + t.getClass().getSimpleName() + ": " + t.getMessage(), t);
                if (lastFailureReason == null) {
                    lastFailureReason = classFile.getName() + ": "
                            + t.getClass().getSimpleName() + ": " + t.getMessage();
                }
            }
        }
        return count;
    }

    private byte[] transformClassBytes(byte[] original) {
        ClassReader reader = new ClassReader(original);
        ClassWriter writer = new ClassWriter(
                reader, ClassWriter.COMPUTE_MAXS | ClassWriter.COMPUTE_FRAMES);
        final boolean[] changed = {false};

        ClassVisitor cv = new ClassVisitor(ASM_API, writer) {
            @Override
            public MethodVisitor visitMethod(int access, final String name, String descriptor,
                                              String signature, String[] exceptions) {
                MethodVisitor mv = super.visitMethod(
                        access, name, descriptor, signature, exceptions);
                if ("<clinit>".equals(name)) {
                    return mv;
                }
                return new MethodVisitor(ASM_API, mv) {
                    @Override
                    public void visitLdcInsn(Object value) {
                        if (value instanceof String) {
                            String s = (String) value;
                            if (s.length() >= minStringLen) {
                                emitDecodedString(this.mv, s);
                                changed[0] = true;
                                return;
                            }
                        }
                        super.visitLdcInsn(value);
                    }
                };
            }
        };

        try {
            reader.accept(cv, 0);
        } catch (Throwable t) {
            if (lastFailureReason == null) {
                lastFailureReason = t.getClass().getSimpleName() + ": " + t.getMessage();
            }
            return null;
        }

        return changed[0] ? writer.toByteArray() : null;
    }

    private void emitDecodedString(MethodVisitor mv, String s) {
        if (useAes) {
            emitAes(mv, s);
        } else {
            emitXor(mv, s);
        }
    }

    private void emitXor(MethodVisitor mv, String s) {
        byte[] raw;
        try {
            raw = s.getBytes("UTF-8");
        } catch (Exception e) {
            raw = s.getBytes();
        }
        byte[] key = (activeKey != null && activeKey.length > 0) ? activeKey : XOR_DEFAULT_KEY;
        byte[] enc = new byte[raw.length];
        for (int i = 0; i < raw.length; i++) {
            enc[i] = (byte) (raw[i] ^ key[i % key.length]);
        }

        pushByteArray(mv, enc);

        if (useCustomKey) {
            pushByteArray(mv, key);
            mv.visitMethodInsn(Opcodes.INVOKESTATIC, XOR_OWNER, "decode",
                    "([B[B)Ljava/lang/String;");
        } else {
            mv.visitMethodInsn(Opcodes.INVOKESTATIC, XOR_OWNER, "decode",
                    "([B)Ljava/lang/String;");
        }
    }

    private void emitAes(MethodVisitor mv, String s) {
        byte[] key = (activeKey != null && activeKey.length > 0)
                ? normalizeAesKey(activeKey) : AES_DEFAULT_KEY;
        byte[] payload;
        try {
            payload = aesEncrypt(s, key);
        } catch (Exception e) {
            Log.e(TAG, "AES encrypt failed, leave LDC: " + e.getMessage());
            mv.visitLdcInsn(s);
            return;
        }

        pushByteArray(mv, payload);

        if (useCustomKey) {
            pushByteArray(mv, key);
            mv.visitMethodInsn(Opcodes.INVOKESTATIC, AES_OWNER, "decode",
                    "([B[B)Ljava/lang/String;");
        } else {
            mv.visitMethodInsn(Opcodes.INVOKESTATIC, AES_OWNER, "decode",
                    "([B)Ljava/lang/String;");
        }
    }

    private byte[] aesEncrypt(String plain, byte[] key16) throws Exception {
        byte[] iv = new byte[16];
        new SecureRandom().nextBytes(iv);

        SecretKeySpec spec = new SecretKeySpec(key16, "AES");
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, spec, new IvParameterSpec(iv));
        byte[] ct = cipher.doFinal(plain.getBytes("UTF-8"));

        byte[] out = new byte[16 + ct.length];
        System.arraycopy(iv, 0, out, 0, 16);
        System.arraycopy(ct, 0, out, 16, ct.length);
        return out;
    }

    private void pushByteArray(MethodVisitor mv, byte[] data) {
        pushInt(mv, data.length);
        mv.visitIntInsn(Opcodes.NEWARRAY, Opcodes.T_BYTE);
        for (int i = 0; i < data.length; i++) {
            mv.visitInsn(Opcodes.DUP);
            pushInt(mv, i);
            pushByte(mv, data[i]);
            mv.visitInsn(Opcodes.BASTORE);
        }
    }

    private void pushInt(MethodVisitor mv, int v) {
        if (v >= -1 && v <= 5) {
            mv.visitInsn(Opcodes.ICONST_0 + v);
        } else if (v >= Byte.MIN_VALUE && v <= Byte.MAX_VALUE) {
            mv.visitIntInsn(Opcodes.BIPUSH, v);
        } else if (v >= Short.MIN_VALUE && v <= Short.MAX_VALUE) {
            mv.visitIntInsn(Opcodes.SIPUSH, v);
        } else {
            mv.visitLdcInsn(Integer.valueOf(v));
        }
    }

    private void pushByte(MethodVisitor mv, byte b) {
        pushInt(mv, b);
    }

    private void ensureRuntimeClassExtracted() throws CompilerException {
        if (runtimeDir.exists()) {
            deleteRecursive(runtimeDir);
        }
        FileUtil.makeDir(runtimeDir.getAbsolutePath());

        String asset = useAes ? AES_ASSET : XOR_ASSET;
        String marker = useAes ? AES_RUNTIME_PATH : XOR_RUNTIME_PATH;

        Log.d(TAG, "Extracting runtime from " + asset);
        try {
            Decompress.unzipFromAssets(
                    ApplicationLoader.applicationContext,
                    asset,
                    runtimeDir.getAbsolutePath());
        } catch (Exception e) {
            throw new CompilerException(
                    "String encrypt runtime missing. Put " + asset + " in assets/\n"
                    + e.getMessage());
        }

        if (!new File(runtimeDir, marker).exists()) {
            throw new CompilerException("Runtime class missing after extraction: " + marker);
        }
        Log.d(TAG, "Runtime extracted OK: " + marker);
    }

    private boolean isEnabled() {
        try {
            Class<?> cls = Class.forName(
                    "com.nexusteam.sdk.project.stringfog.StringfogHandler");
            Object h = cls.getConstructor(String.class).newInstance(mProject.getId());
            Object r = cls.getMethod("isStringfogEnabled").invoke(h);
            if (!(r instanceof Boolean) || !((Boolean) r)) {
                return false;
            }
            Object eng = cls.getMethod("getEngine").invoke(h);
            String e = eng != null ? eng.toString() : "xor";
            return StringfogHandler.ENGINE_XOR.equals(e)
                    || StringfogHandler.ENGINE_AES.equals(e);
        } catch (Throwable t) {
            Log.d(TAG, "Handler check: " + t.getMessage());
            return false;
        }
    }

    private int copyClassFiles(File srcRoot, File destRoot) throws IOException {
        return copyClassFilesRecursive(srcRoot, srcRoot, destRoot);
    }

    private int copyClassFilesRecursive(File root, File current, File destRoot) throws IOException {
        int count = 0;
        File[] files = current.listFiles();
        if (files == null) return 0;

        for (File f : files) {
            if (f.isDirectory()) {
                count += copyClassFilesRecursive(root, f, destRoot);
            } else if (f.getName().endsWith(".class")) {
                String rel = f.getAbsolutePath()
                        .substring(root.getAbsolutePath().length() + 1)
                        .replace('\\', '/');
                File dest = new File(destRoot, rel);
                File parent = dest.getParentFile();
                if (parent != null && !parent.exists()) parent.mkdirs();
                copyFile(f, dest);
                count++;
            }
        }
        return count;
    }

    private void collectClassFiles(File dir, List<File> out) {
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (f.isDirectory()) {
                collectClassFiles(f, out);
            } else if (f.getName().endsWith(".class")) {
                out.add(f);
            }
        }
    }

    private void copyFile(File src, File dest) throws IOException {
        FileInputStream in = new FileInputStream(src);
        FileOutputStream out = new FileOutputStream(dest);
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
    }

    private byte[] readFile(File f) throws IOException {
        InputStream in = new FileInputStream(f);
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream((int) f.length());
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) bos.write(buf, 0, n);
            return bos.toByteArray();
        } finally {
            in.close();
        }
    }

    private void writeFile(File f, byte[] data) throws IOException {
        FileOutputStream out = new FileOutputStream(f);
        try {
            out.write(data);
        } finally {
            out.close();
        }
    }

    private void deleteRecursive(File f) {
        if (f == null || !f.exists()) return;
        File[] c = f.listFiles();
        if (c != null) {
            for (File x : c) deleteRecursive(x);
        }
        f.delete();
    }
}
