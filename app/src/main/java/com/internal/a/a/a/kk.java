package com.nexusteam.internal;
import com.nexusteam.blacklogics.R;

import android.content.Context;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import android.util.Log;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.IOException;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class kk {
    
    boolean f334a;
    
    public kk() {
        this(false);
    }
    
    public kk(boolean z) {
        this.f334a = false;
        this.f334a = z;
    }
    
    public boolean a(String str) {
        return new File(str).exists();
    }
    
    public void b(String str) {
        d(str);
        c(str);
    }
    
    public boolean c(String str) {
        if (!a(str)) {
            return new File(str).mkdirs();
        }
        return false;
    }
    
    public void a(Context context, String assetName, String destPath) {
        InputStream inputStream = null;
        FileOutputStream outputStream = null;
        
        try {

            int lastIndex = destPath.lastIndexOf(File.separator);
            if (lastIndex > 0) {
                String dirPath = destPath.substring(0, lastIndex);
                c(dirPath);
            }
            
            inputStream = context.getAssets().open(assetName);
            outputStream = new FileOutputStream(destPath, false);
            
            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }
            
            if (f334a) {
                Log.d(getClass().getSimpleName(),
                "assetFile =>" + destPath + " copy success.");
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (inputStream != null) {
                try { inputStream.close(); } catch (IOException e) { e.printStackTrace(); }
            }
            if (outputStream != null) {
                try { outputStream.close(); } catch (IOException e) { e.printStackTrace(); }
            }
        }
    }
    
    public void a(File file, File file2) {
        if (!file.isDirectory()) {
            a(file.getAbsolutePath(), file2.getAbsolutePath());
        } else if (file2.exists() || file2.mkdirs()) {
            String[] list = file.list();
            if (list != null) {
                for (int i = 0; i < list.length; i++) {
                    a(new File(file, list[i]), new File(file2, list[i]));
                }
            }
        } else {

        }
    }
    
    public void a(String srcPath, String destPath) {
        FileInputStream fis = null;
        FileOutputStream fos = null;
        try {
            fis = new FileInputStream(srcPath);
            fos = new FileOutputStream(destPath, false);
            
            byte[] buffer = new byte[1024];
            int bytesRead;
            
            if (this.f334a) {
                String tag = this.getClass().getSimpleName();
                String msg = "src=" + srcPath + ", dest=" + destPath;
                android.util.Log.d(tag, msg);
            }
            
            while ((bytesRead = fis.read(buffer)) > 0) {
                fos.write(buffer, 0, bytesRead);
            }
            
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if (fis != null) fis.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
            try {
                if (fos != null) fos.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
    
    
    public void d(String str) {
        a(str, true);
    }
    
    public void a(File file) {
        a(file, true);
    }
    
    public void a(File file, boolean z) {
        if (file.exists()) {
            File[] listFiles = file.listFiles();
            if (listFiles != null) {
                for (File file2 : listFiles) {
                    if (file2.isDirectory()) {
                        a(file2);
                    }
                    if (file2.isFile()) {
                        if (file2.delete()) {
                            if (this.f334a) {
                                Log.d(getClass().getSimpleName(), "Delete file success." + file2.getAbsolutePath());
                            }
                        } else if (this.f334a) {
                            Log.d(getClass().getSimpleName(), "Delete file failed." + file2.getAbsolutePath());
                        }
                    }
                }
            }
            if (z) {
                file.delete();
            }
        }
    }
    
    public void a(String str, boolean z) {
        a(new File(str), z);
    }
    
    public void e(String str) {
        b(new File(str));
    }
    
    public void b(File file) {
        file.delete();
    }
    

    // ---------- Fixed: text write (errors ab log hote hain) ----------
    public void b(String str, String str2) {
        int lastIndexOf = str.lastIndexOf(File.separator);
        if (lastIndexOf > 0) {
            c(str.substring(0, lastIndexOf));
        }
        try (FileWriter fileWriter = new FileWriter(new File(str), false)) {
            fileWriter.write(str2);
            fileWriter.flush();
            if (this.f334a) {
                Log.d(getClass().getSimpleName(), str + " saved");
            }
        } catch (Exception e) {
            Log.e("KK", "text write fail " + str, e);
        }
    }

    // ---------- Fixed: binary write (project file yahin se likhi jati hai) ----------
    public void a(String str, byte[] bArr) {
        if (bArr == null) {
            Log.e("KK", "write skipped, data null: " + str);
            return;
        }
        int lastIndexOf = str.lastIndexOf(File.separator);
        if (lastIndexOf > 0) {
            c(str.substring(0, lastIndexOf));
        }
        try (FileOutputStream fos = new FileOutputStream(new File(str), false)) {
            fos.write(bArr);
            fos.flush();
        } catch (Exception e) {
            Log.e("KK", "write fail " + str, e);
        }
    }

    // ---------- Fixed: binary read ----------
    public byte[] f(String str) {
        try (FileInputStream fis = new FileInputStream(new File(str))) {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = fis.read(buf)) != -1) {
                bos.write(buf, 0, n);
            }
            byte[] out = bos.toByteArray();
            if (out.length == 0) {
                Log.e("KK", "empty file " + str);
                return null;
            }
            return out;
        } catch (Exception e) {
            Log.e("KK", "read fail " + str, e);
            return null;
        }
    }

    // ---------- Fixed: AES encrypt / decrypt (errors log hote hain) ----------
    public byte[] a(byte[] bArr) {
        try {
            Cipher instance = Cipher.getInstance("AES/CBC/PKCS5Padding");
            byte[] bytes = "sketchwaresecure".getBytes(StandardCharsets.UTF_8);
            instance.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(bytes, "AES"), new IvParameterSpec(bytes));
            return instance.doFinal(bArr);
        } catch (Exception e) {
            Log.e("KK", "encrypt fail", e);
            return null;
        }
    }

    public byte[] g(String str) {
        try {
            return a(str.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            Log.e("KK", "g() fail", e);
            return null;
        }
    }

    public String b(byte[] bArr) {
        try {
            byte[] dec = c(bArr);
            if (dec == null) return null;
            return new String(dec, StandardCharsets.UTF_8);
        } catch (Exception e) {
            Log.e("KK", "b() fail", e);
            return null;
        }
    }

    public byte[] c(byte[] bArr) {
        try {
            Cipher instance = Cipher.getInstance("AES/CBC/PKCS5Padding");
            byte[] bytes = "sketchwaresecure".getBytes(StandardCharsets.UTF_8);
            instance.init(Cipher.DECRYPT_MODE, new SecretKeySpec(bytes, "AES"), new IvParameterSpec(bytes));
            return instance.doFinal(bArr);
        } catch (Exception e) {
            Log.e("KK", "decrypt fail", e);
            return null;
        }
    }

    public String h(String str) {
        if (str == null || str.isEmpty()) {
            return "";
        }
        String result = c(new File(str));
        return result != null ? result : "";
    }

    // ---------- Fixed: text read ----------
    public String c(File file) {
        StringBuilder sb = new StringBuilder();
        try (FileReader fileReader = new FileReader(file)) {
            char[] cArr = new char[1024];
            int read;
            while ((read = fileReader.read(cArr)) > 0) {
                sb.append(cArr, 0, read);
            }
            return sb.toString();
        } catch (Exception e) {
            Log.e("KK", "text read fail " + file, e);
            return null;
        }
    }

    public long a(Context context, String assetName) {
        long size = -1;
        InputStream is = null;
        
        try {
            is = context.getAssets().open(assetName);
            size = (long) is.available();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (is != null) {
                try {
                    is.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        
        return size;
    }
    
    public String b(Context context, String assetName) {
        StringBuilder sb = new StringBuilder();
        BufferedReader reader = null;
        
        try {

            InputStream is = context.getAssets().open(assetName.trim());
            reader = new BufferedReader(new InputStreamReader(is, "UTF-8"));
            
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\r\n");
            }
            
        } catch (IOException e) {
            e.printStackTrace();
            
        } finally {

            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        
        return sb.toString();
    }
    
}
