package com.nexusteam.blacklogics;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.View;

import androidx.core.content.ContextCompat;

import java.util.Random;

/** Lightweight falling snow. Java 7 safe. */
public class SnowView extends View {

    private static final int COUNT = 40;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float[] x = new float[COUNT];
    private final float[] y = new float[COUNT];
    private final float[] r = new float[COUNT];
    private final int[] alpha = new int[COUNT];
    private long last;

    public SnowView(Context context, AttributeSet attrs) {
        super(context, attrs);
        paint.setColor(ContextCompat.getColor(context, R.color.xmas_snow));
        Random random = new Random();
        float density = getResources().getDisplayMetrics().density;
        for (int i = 0; i < COUNT; i++) {
            x[i] = random.nextFloat();
            y[i] = random.nextFloat();
            r[i] = (1.2f + random.nextFloat() * 2f) * density;
            alpha[i] = 90 + random.nextInt(110);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        long now = SystemClock.uptimeMillis();
        float dt = last == 0 ? 0f : Math.min(now - last, 50) / 1000f;
        last = now;

        float density = getResources().getDisplayMetrics().density;
        int w = getWidth();
        int h = getHeight();
        if (h == 0) return;

        for (int i = 0; i < COUNT; i++) {
            y[i] += dt * r[i] * 22f / h;
            if (y[i] > 1f) y[i] -= 1f;
            float sway = (float) Math.sin(now / 700.0 + i) * 6f * density;
            paint.setAlpha(alpha[i]);
            canvas.drawCircle(x[i] * w + sway, y[i] * h, r[i], paint);
        }
        postInvalidateOnAnimation();
    }
}
