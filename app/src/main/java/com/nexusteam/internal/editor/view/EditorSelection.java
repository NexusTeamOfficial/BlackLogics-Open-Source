package com.nexusteam.internal.editor.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.Log;
import android.view.View;

/**
 * Draws Material-3 selection chrome on the design canvas.
 * - primary colour @ 24 % fill
 * - 2 dp stroke
 * - 8 dp rounded resize handles at corners
 * No animation, no endless invalidate.
 * Java 7 only.
 */
public final class EditorSelection {

    private static final String TAG = "BL_VE";
    private static final float HANDLE_DP = 8f;
    private static final float STROKE_DP = 2f;
    private static final float CORNER_RADIUS_DP = 4f;

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint handlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    private float handleSize;
    private float strokeWidth;
    private float cornerRadius;

    public EditorSelection(Context ctx) {
        if (ctx == null) {
            handleSize = 16f;
            strokeWidth = 4f;
            cornerRadius = 8f;
            return;
        }
        handleSize = EditorTheme.dp(ctx, HANDLE_DP);
        strokeWidth = EditorTheme.dp(ctx, STROKE_DP);
        cornerRadius = EditorTheme.dp(ctx, CORNER_RADIUS_DP);

        fillPaint.setStyle(Paint.Style.FILL);
        fillPaint.setColor(EditorTheme.selectionFill(ctx));

        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeWidth(strokeWidth);
        strokePaint.setColor(EditorTheme.selectionStroke(ctx));

        handlePaint.setStyle(Paint.Style.FILL);
        handlePaint.setColor(EditorTheme.colorPrimary(ctx));
    }

    /** Call from ViewPane / ViewEditor onDraw after children. */
    public void draw(Canvas canvas, View target) {
        if (canvas == null || target == null) return;
        try {
            float l = target.getLeft();
            float t = target.getTop();
            float r = target.getRight();
            float b = target.getBottom();
            rect.set(l, t, r, b);

            canvas.drawRoundRect(rect, cornerRadius, cornerRadius, fillPaint);
            canvas.drawRoundRect(rect, cornerRadius, cornerRadius, strokePaint);

            // 8 dp square handles at four corners
            float hs = handleSize;
            float half = hs / 2f;
            drawHandle(canvas, l - half, t - half);
            drawHandle(canvas, r - half, t - half);
            drawHandle(canvas, l - half, b - half);
            drawHandle(canvas, r - half, b - half);
        } catch (Throwable e) {
            Log.w(TAG, "EditorSelection.draw", e);
        }
    }

    private void drawHandle(Canvas c, float x, float y) {
        c.drawRect(x, y, x + handleSize, y + handleSize, handlePaint);
    }

    /** Update colours when theme / night mode changes. */
    public void refreshColors(Context ctx) {
        if (ctx == null) return;
        fillPaint.setColor(EditorTheme.selectionFill(ctx));
        strokePaint.setColor(EditorTheme.selectionStroke(ctx));
        handlePaint.setColor(EditorTheme.colorPrimary(ctx));
    }
}
