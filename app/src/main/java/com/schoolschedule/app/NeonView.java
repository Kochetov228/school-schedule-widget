package com.schoolschedule.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class NeonView extends View {

    private static class Ring {
        float x;
        float y;
        long start;
        int color;
    }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final List<Ring> rings = new ArrayList<>();
    private final Random random = new Random();

    private int bgColor = Color.BLACK;
    private int accent = Color.CYAN;

    public NeonView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setLayerType(LAYER_TYPE_SOFTWARE, null);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTypeface(Typeface.DEFAULT_BOLD);
    }

    public void setColors(int background, int accentColor) {
        this.bgColor = background;
        this.accent = accentColor;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(bgColor);

        textPaint.setColor(accent);
        textPaint.setTextSize(getHeight() * 0.34f);
        textPaint.setShadowLayer(24f, 0f, 0f, accent);
        canvas.drawText("∞", getWidth() / 2f, getHeight() / 2f + getHeight() * 0.12f, textPaint);
        textPaint.clearShadowLayer();

        long now = SystemClock.elapsedRealtime();
        Iterator<Ring> iterator = rings.iterator();
        while (iterator.hasNext()) {
            Ring ring = iterator.next();
            long elapsed = now - ring.start;
            if (elapsed > 1600) {
                iterator.remove();
                continue;
            }
            float t = elapsed / 1600f;
            float radius = 20f + t * Math.min(getWidth(), getHeight()) * 0.45f;
            int alpha = (int) (255 * (1f - t));
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(6f);
            paint.setColor(Color.argb(alpha, Color.red(ring.color), Color.green(ring.color), Color.blue(ring.color)));
            canvas.drawCircle(ring.x, ring.y, radius, paint);
        }

        if (!rings.isEmpty()) {
            postInvalidateOnAnimation();
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            Ring ring = new Ring();
            ring.x = event.getX();
            ring.y = event.getY();
            ring.start = SystemClock.elapsedRealtime();
            int[] palette = {
                    accent,
                    AppTheme.blend(accent, Color.WHITE, 0.4f),
                    AppTheme.blend(accent, Color.BLACK, 0.3f)
            };
            ring.color = palette[random.nextInt(palette.length)];
            rings.add(ring);
            performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            invalidate();
            return true;
        }
        return true;
    }
}
