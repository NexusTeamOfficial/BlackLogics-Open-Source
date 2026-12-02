package com.nexusteam.internal;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.MotionEvent;

import com.airbnb.lottie.LottieAnimationView;
import com.nexusteam.internal.beans.ViewBean;

/**
 * Real com.airbnb.lottie.LottieAnimationView (type 46).
 * Project already has the dependency. Java 7 compatible.
 */
public class LottieWidget extends LottieAnimationView implements hq {

    private ViewBean bean;
    private boolean selected;
    private boolean fixed;
    private final Paint selectionPaint;
    private final float dip;

    public LottieWidget(Context context) {
        super(context);
        dip = kp.a(context, 1.0f);
        selectionPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        selectionPaint.setColor(0xFFA8C7FA);
        selectionPaint.setStyle(Paint.Style.STROKE);
        selectionPaint.setStrokeWidth(2 * dip);
        setClickable(false);
        setFocusable(false);
        setMinimumWidth((int) (80 * dip));
        setMinimumHeight((int) (80 * dip));
        setBackgroundColor(0xFFF5F5F5);
        setSaveEnabled(false);
        try {
            setRepeatCount(-1);
        } catch (Throwable ignored) {}
        // No asset forced — empty preview is fine; user sets file in attrs
    }

    @Override
    public ViewBean getBean() {
        return bean;
    }

    @Override
    public void setBean(ViewBean viewBean) {
        this.bean = viewBean;
        if (viewBean == null) return;
        try {
            ViewAttrs.hydrate(viewBean);
            if (viewBean.attrs != null) {
                String file = viewBean.attrs.get("app:lottie_fileName");
                if (file == null || file.length() == 0) {
                    file = viewBean.attrs.get("lottie_fileName");
                }
                if (file != null && file.length() > 0) {
                    // setAnimation(String) only reads the app's assets; the project keeps its JSON in
                    // files/assets, so the file is resolved here and handed over as JSON text.
                    loadProjectAnimation(file);
                }
                String loop = viewBean.attrs.get("app:lottie_loop");
                if ("true".equalsIgnoreCase(loop)) {
                    try { setRepeatCount(-1); } catch (Throwable ignored) {}
                }
                // Only the "Animate preview" switch may start playback: a canvas that plays on
                // every rebuild made the animation look like it kept changing on its own.
                String auto = viewBean.attrs.get("app:lottie_autoPlay");
                if ("true".equalsIgnoreCase(auto)
                        && com.nexusteam.internal.ResourceResolver.isAnimationEnabled()) {
                    try { playAnimation(); } catch (Throwable ignored) {}
                } else {
                    showStaticFrame();
                }
            } else {
                showStaticFrame();
            }
        } catch (Throwable ignored) {}
        invalidate();
    }

    /** One still frame (progress attr, else 35%) — the canvas never auto-plays. */
    private void showStaticFrame() {
        if (com.nexusteam.internal.ResourceResolver.isAnimationEnabled()) return;
        try { cancelAnimation(); } catch (Throwable ignored) {}
        float progress = 0.35f;
        try {
            String p = bean == null ? null : ViewAttrs.get(bean, "app:lottie_progress");
            if (p != null && p.trim().length() > 0) {
                float v = Float.parseFloat(p.trim());
                if (v >= 0f && v <= 1f) progress = v;
            }
        } catch (Throwable ignored) {}
        final float at = progress;
        // the composition may still be loading: apply the frame again after the first layout
        post(new Runnable() {
            @Override public void run() {
                try { setProgress(at); } catch (Throwable ignored) {}
            }
        });
        try { setProgress(at); } catch (Throwable ignored) {}
    }

    /** Finds the project's Lottie JSON and loads it (JSON text first: no stream lifetime issues). */
    private void loadProjectAnimation(String fileName) {
        String name = fileName.trim();
        if (name.startsWith("@raw/")) name = name.substring(5);
        if (name.startsWith("@raw:")) name = name.substring(5);
        if (name.startsWith("@")) name = name.substring(1);
        java.io.File f = findAnimationFile(name);
        if (f != null) {
            String json = readText(f);
            if (json != null && json.length() > 2) {
                if (invoke("setAnimationFromJson", new Class<?>[]{String.class, String.class}, new Object[]{json, f.getName()})) return;
                if (invoke("setAnimationFromJson", new Class<?>[]{String.class}, new Object[]{json})) return;
            }
            try {
                java.io.FileInputStream in = new java.io.FileInputStream(f);
                if (invoke("setAnimation", new Class<?>[]{java.io.InputStream.class, String.class}, new Object[]{in, f.getName()})) return;
            } catch (Throwable ignored) {}
        }
        // what the generated app uses: a file in the app's assets
        invoke("setAnimation", new Class<?>[]{String.class}, new Object[]{name});
    }

    /** files/assets (where the project keeps animations), then the other usual places. */
    private java.io.File findAnimationFile(String name) {
        java.io.File root = com.nexusteam.internal.ResourceResolver.getProjectRoot();
        if (root == null) return null;
        String sep = java.io.File.separator;
        String[] dirs = new String[]{"files" + sep + "assets", "files" + sep + "resource" + sep + "assets",
                "files" + sep + "resource" + sep + "raw", "files" + sep + "resource", "assets"};
        boolean json = name.toLowerCase(java.util.Locale.US).endsWith(".json");
        String[] names = json ? new String[]{name} : new String[]{name + ".json", name};
        for (int i = 0; i < dirs.length; i++) {
            for (int k = 0; k < names.length; k++) {
                java.io.File f = new java.io.File(root, dirs[i] + sep + names[k]);
                if (f.isFile()) return f;
            }
        }
        // last resort: anywhere in the project (bounded depth), so a renamed folder still works
        return searchForFile(root, names, 0);
    }

    private static java.io.File searchForFile(java.io.File dir, String[] names, int depth) {
        if (dir == null || depth > 4 || !dir.isDirectory()) return null;
        java.io.File[] kids;
        try {
            kids = dir.listFiles();
        } catch (Throwable t) {
            return null;
        }
        if (kids == null) return null;
        for (int i = 0; i < kids.length; i++) {
            if (!kids[i].isFile()) continue;
            String n = kids[i].getName();
            for (int k = 0; k < names.length; k++) {
                if (n.equalsIgnoreCase(names[k])) return kids[i];
            }
        }
        for (int i = 0; i < kids.length; i++) {
            if (!kids[i].isDirectory()) continue;
            java.io.File f = searchForFile(kids[i], names, depth + 1);
            if (f != null) return f;
        }
        return null;
    }

    private static String readText(java.io.File f) {
        java.io.FileInputStream in = null;
        try {
            in = new java.io.FileInputStream(f);
            byte[] buf = new byte[(int) Math.min(f.length(), 8 * 1024 * 1024)];
            int read = 0;
            while (read < buf.length) {
                int r = in.read(buf, read, buf.length - read);
                if (r <= 0) break;
                read += r;
            }
            return new String(buf, 0, read, "UTF-8");
        } catch (Throwable t) {
            return null;
        } finally {
            try { if (in != null) in.close(); } catch (Throwable ignored) {}
        }
    }

    /** Calls one of Lottie's setters without pinning the Lottie version this app builds against. */
    private boolean invoke(String method, Class<?>[] types, Object[] args) {
        try {
            java.lang.reflect.Method m = null;
            for (Class<?> k = getClass(); k != null && m == null; k = k.getSuperclass()) {
                try {
                    m = k.getDeclaredMethod(method, types);
                } catch (Throwable ignored) {
                    m = null;
                }
            }
            if (m == null) return false;
            m.setAccessible(true);
            m.invoke(this, args);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    @Override
    public void setSelection(boolean z) {
        selected = z;
        invalidate();
    }

    public boolean getSelection() {
        return selected;
    }

    public void setFixed(boolean z) {
        fixed = z;
    }

    @Override
    public boolean getFixed() {
        return fixed;
    }

    @Override
    public void setPadding(int l, int t, int r, int b) {
        super.setPadding((int) (l * dip), (int) (t * dip), (int) (r * dip), (int) (b * dip));
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        return false;
    }

    @Override
    protected void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
        if (selected) {
            // a filled overlay hid the animation completely (the widget looked like a teal block)
            float inset = dip;
            canvas.drawRect(inset, inset, getWidth() - inset, getHeight() - inset, selectionPaint);
        }
    }
}
