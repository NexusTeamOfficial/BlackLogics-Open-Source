package com.nexusteam.internal.editor.manage.image_manager;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.color.DynamicColors;
import com.google.android.material.snackbar.Snackbar;
import com.nexusteam.blacklogics.R;

import java.io.File;

/**
 * Full screen image preview with pinch-zoom and double-tap reset.
 *
 * <p>Also shows the real file facts — pixel size, format and on-disk size — which the picker
 * never told you before.</p>
 */
public class ImagePreviewActivity extends AppCompatActivity {

    public static final String EXTRA_PATH = "path";
    public static final String EXTRA_TITLE = "title";

    private static final float MIN_SCALE = 1f;
    private static final float MAX_SCALE = 6f;

    private ImageView image;
    private final Matrix matrix = new Matrix();
    private ScaleGestureDetector scaleDetector;
    private float scale = 1f;
    private float lastX, lastY;
    private int viewWidth, viewHeight;
    private String path;

    @Override
    protected void onCreate(Bundle bundle) {
        com.nexusteam.blacklogics.themepack.ThemePackUi.applyDynamicColors(this);
        super.onCreate(bundle);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat bars =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        bars.setAppearanceLightStatusBars(!night);
        bars.setAppearanceLightNavigationBars(!night);

        setContentView(R.layout.image_preview_m3);

        Intent intent = getIntent();
        this.path = intent != null ? intent.getStringExtra(EXTRA_PATH) : null;
        String title = intent != null ? intent.getStringExtra(EXTRA_TITLE) : null;

        this.image = (ImageView) findViewById(R.id.preview_image);
        setupShell(title);
        load();
        showInfo();
        setupZoom();
    }

    private void setupShell(String title) {
        final View root = findViewById(R.id.root);
        final AppBarLayout appBar = (AppBarLayout) findViewById(R.id.app_bar);

        MaterialToolbar toolbar = (MaterialToolbar) findViewById(R.id.toolbar);
        if (toolbar != null) {
            if (title != null && !title.isEmpty()) toolbar.setTitle(title);
            toolbar.setNavigationOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    finish();
                }
            });
            toolbar.setOnMenuItemClickListener(new MaterialToolbar.OnMenuItemClickListener() {
                @Override
                public boolean onMenuItemClick(MenuItem item) {
                    if (item.getItemId() == R.id.action_copy_path) {
                        copyPath();
                        return true;
                    }
                    return false;
                }
            });
        }

        if (root == null || appBar == null) return;
        ViewCompat.setOnApplyWindowInsetsListener(root, new OnApplyWindowInsetsListener() {
            @NonNull
            @Override
            public WindowInsetsCompat onApplyWindowInsets(@NonNull View v, @NonNull WindowInsetsCompat insets) {
                Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                        | WindowInsetsCompat.Type.displayCutout());
                appBar.setPadding(sb.left, sb.top, sb.right, 0);
                return insets;
            }
        });
    }

    private void load() {
        if (this.image == null || this.path == null) return;
        File file = new File(this.path);
        if (!file.exists()) return;
        Glide.with(this).load(file).into(this.image);
    }

    /** Pixel size, format and on-disk size of the file. */
    private void showInfo() {
        TextView info = (TextView) findViewById(R.id.tv_info);
        if (info == null) return;
        if (this.path == null) {
            info.setVisibility(View.GONE);
            return;
        }
        File file = new File(this.path);
        if (!file.exists()) {
            info.setVisibility(View.GONE);
            return;
        }

        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(this.path, opts);

        String dimensions = (opts.outWidth > 0 && opts.outHeight > 0)
                ? opts.outWidth + " x " + opts.outHeight + " px"
                : "unknown size";
        String format = formatOf(opts.outMimeType, file.getName());
        String weight = humanSize(file.length());

        info.setText(dimensions + "\n" + format + " \u00b7 " + weight);
        info.setVisibility(View.VISIBLE);
    }

    private String formatOf(String mime, String name) {
        if (mime != null) {
            int slash = mime.indexOf('/');
            if (slash >= 0 && slash + 1 < mime.length()) return mime.substring(slash + 1).toUpperCase();
        }
        int dot = name.lastIndexOf('.');
        return dot >= 0 ? name.substring(dot + 1).toUpperCase() : "IMAGE";
    }

    private String humanSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return (bytes / 1024) + " KB";
        return String.format("%.1f MB", bytes / (1024f * 1024f));
    }

    private void copyPath() {
        if (this.path == null) return;
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm == null) return;
        cm.setPrimaryClip(ClipData.newPlainText("image", this.path));
        View root = findViewById(R.id.root);
        if (root != null) {
            Snackbar.make(root, getString(R.string.img_copy_path), Snackbar.LENGTH_SHORT).show();
        }
    }

    // ------------------------------------------------------------------ zoom

    private void setupZoom() {
        if (this.image == null) return;

        this.scaleDetector = new ScaleGestureDetector(this,
                new ScaleGestureDetector.SimpleOnScaleGestureListener() {
                    @Override
                    public boolean onScale(ScaleGestureDetector detector) {
                        float factor = detector.getScaleFactor();
                        float next = Math.max(MIN_SCALE, Math.min(MAX_SCALE, scale * factor));
                        factor = next / scale;
                        scale = next;
                        matrix.postScale(factor, factor, detector.getFocusX(), detector.getFocusY());
                        clamp();
                        image.setImageMatrix(matrix);
                        return true;
                    }
                });

        this.image.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                scaleDetector.onTouchEvent(event);

                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        lastX = event.getX();
                        lastY = event.getY();
                        break;
                    case MotionEvent.ACTION_MOVE:
                        if (!scaleDetector.isInProgress() && scale > 1f) {
                            matrix.postTranslate(event.getX() - lastX, event.getY() - lastY);
                            lastX = event.getX();
                            lastY = event.getY();
                            clamp();
                            image.setImageMatrix(matrix);
                        }
                        break;
                    case MotionEvent.ACTION_UP:
                        if (event.getPointerCount() == 1 && isTap(event)) {
                            resetZoom();
                        }
                        break;
                    default:
                        break;
                }
                return true;
            }
        });

        this.image.post(new Runnable() {
            @Override
            public void run() {
                viewWidth = image.getWidth();
                viewHeight = image.getHeight();
                resetZoom();
            }
        });
    }

    private float downX, downY, downTime;

    private boolean isTap(MotionEvent event) {
        // a short, still touch — treat as double-tap reset when zoomed in
        return scale > 1f && event.getEventTime() - event.getDownTime() < 200;
    }

    private void resetZoom() {
        if (this.image == null) return;
        Drawable d = this.image.getDrawable();
        if (d == null || viewWidth == 0 || viewHeight == 0) {
            matrix.reset();
            this.image.setImageMatrix(matrix);
            scale = 1f;
            return;
        }
        float dw = d.getIntrinsicWidth();
        float dh = d.getIntrinsicHeight();
        float sx = viewWidth / dw;
        float sy = viewHeight / dh;
        float fit = Math.min(sx, sy);

        matrix.reset();
        matrix.postScale(fit, fit, viewWidth / 2f, viewHeight / 2f);
        matrix.postTranslate((viewWidth - dw * fit) / 2f, (viewHeight - dh * fit) / 2f);
        this.image.setImageMatrix(matrix);
        scale = 1f;
    }

    /** Keeps the image from being dragged off screen. */
    private void clamp() {
        Drawable d = this.image.getDrawable();
        if (!(d instanceof BitmapDrawable)) return;
        float[] values = new float[9];
        matrix.getValues(values);
        float transX = values[Matrix.MTRANS_X];
        float transY = values[Matrix.MTRANS_Y];
        float width = values[Matrix.MSCALE_X] * d.getIntrinsicWidth();
        float height = values[Matrix.MSCALE_Y] * d.getIntrinsicHeight();

        float maxX = Math.max(0, width - viewWidth);
        float maxY = Math.max(0, height - viewHeight);
        float fixX = 0, fixY = 0;

        if (transX > 0) fixX = -transX;
        else if (transX < -maxX) fixX = -maxX - transX;
        if (transY > 0) fixY = -transY;
        else if (transY < -maxY) fixY = -maxY - transY;

        if (fixX != 0 || fixY != 0) matrix.postTranslate(fixX, fixY);
    }
}
