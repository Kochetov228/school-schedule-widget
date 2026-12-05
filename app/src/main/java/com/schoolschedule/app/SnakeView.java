package com.schoolschedule.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Point;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.View;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SnakeView extends View {

    public interface OnSnakeState {
        void onState(int score, boolean gameOver);
    }

    private static final int GRID = 16;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final List<Point> snake = new ArrayList<>();
    private final Random random = new Random();
    private final Handler handler = new Handler(Looper.getMainLooper());

    private int bgColor = Color.BLACK;
    private int surfaceColor = Color.DKGRAY;
    private int accentColor = Color.GREEN;
    private int textColor = Color.WHITE;

    private Point food;
    private int dirX = 1;
    private int dirY = 0;
    private int nextX = 1;
    private int nextY = 0;
    private int score = 0;
    private boolean running = false;
    private boolean gameOver = false;
    private OnSnakeState listener;

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            if (!running) {
                return;
            }
            dirX = nextX;
            dirY = nextY;
            Point head = new Point(snake.get(0).x + dirX, snake.get(0).y + dirY);
            if (head.x < 0 || head.x >= GRID || head.y < 0 || head.y >= GRID
                    || hitsSelf(head)) {
                running = false;
                gameOver = true;
                notifyState();
                invalidate();
                return;
            }
            snake.add(0, head);
            if (food != null && head.equals(food)) {
                score++;
                spawnFood();
            } else {
                snake.remove(snake.size() - 1);
            }
            notifyState();
            invalidate();
            handler.postDelayed(this, 190);
        }
    };

    public SnakeView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setLayerType(LAYER_TYPE_SOFTWARE, null);
        textPaint.setTypeface(Typeface.DEFAULT_BOLD);
        textPaint.setTextAlign(Paint.Align.CENTER);
    }

    public void setColors(int background, int surface, int accent, int text) {
        this.bgColor = background;
        this.surfaceColor = surface;
        this.accentColor = accent;
        this.textColor = text;
        invalidate();
    }

    public void setListener(OnSnakeState listener) {
        this.listener = listener;
    }

    public void reset() {
        handler.removeCallbacks(tick);
        snake.clear();
        int centerX = GRID / 2;
        int centerY = GRID / 2;
        for (int i = 0; i < 4; i++) {
            snake.add(new Point(centerX - i, centerY));
        }
        dirX = 1;
        dirY = 0;
        nextX = 1;
        nextY = 0;
        score = 0;
        gameOver = false;
        running = true;
        spawnFood();
        notifyState();
        invalidate();
        handler.postDelayed(tick, 350);
    }

    public void setDirection(int dx, int dy) {
        if (!running) {
            return;
        }
        if (dx == -dirX && dy == -dirY) {
            return;
        }
        nextX = dx;
        nextY = dy;
    }

    private boolean hitsSelf(Point head) {
        for (Point point : snake) {
            if (point.equals(head)) {
                return true;
            }
        }
        return false;
    }

    private void spawnFood() {
        for (int attempt = 0; attempt < 200; attempt++) {
            Point point = new Point(random.nextInt(GRID), random.nextInt(GRID));
            if (!snake.contains(point)) {
                food = point;
                return;
            }
        }
    }

    private void notifyState() {
        if (listener != null) {
            listener.onState(score, gameOver);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(bgColor);

        float cell = Math.min(getWidth(), getHeight()) / (float) GRID;
        float board = cell * GRID;
        float left = (getWidth() - board) / 2f;
        float top = (getHeight() - board) / 2f;

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(surfaceColor);
        canvas.drawRoundRect(new RectF(left, top, left + board, top + board),
                cell * 0.4f, cell * 0.4f, paint);

        if (food != null) {
            paint.setColor(0xFFEF5350);
            float fx = left + food.x * cell + cell / 2f;
            float fy = top + food.y * cell + cell / 2f;
            canvas.drawCircle(fx, fy, cell * 0.32f, paint);
        }

        for (int i = snake.size() - 1; i >= 0; i--) {
            Point point = snake.get(i);
            paint.setColor(i == 0
                    ? AppTheme.blend(accentColor, Color.WHITE, 0.3f)
                    : accentColor);
            float x = left + point.x * cell + cell * 0.08f;
            float y = top + point.y * cell + cell * 0.08f;
            canvas.drawRoundRect(
                    new RectF(x, y, x + cell * 0.84f, y + cell * 0.84f),
                    cell * 0.25f,
                    cell * 0.25f,
                    paint
            );
        }

        if (gameOver) {
            textPaint.setColor(textColor);
            textPaint.setTextSize(cell * 1.1f);
            canvas.drawText("GAME OVER", getWidth() / 2f, top + board / 2f, textPaint);
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        running = false;
        handler.removeCallbacks(tick);
        super.onDetachedFromWindow();
    }
}
