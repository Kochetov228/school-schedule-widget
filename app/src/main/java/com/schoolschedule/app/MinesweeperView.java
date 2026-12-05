package com.schoolschedule.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;

import java.util.Random;

public class MinesweeperView extends View {

    public interface OnMinesState {
        void onState(String status, boolean gameOver, boolean won);
    }

    private static final int SIZE = 9;
    private static final int MINES = 10;
    private static final int CELLS = SIZE * SIZE;

    private static final int[] NUMBER_COLORS = {
            0, 0xFF5C9CFF, 0xFF4CAF50, 0xFFFF5252, 0xFFB388FF,
            0xFFFFAB40, 0xFF00BCD4, 0xFF9E9E9E, 0xFF757575
    };

    private final int[] state = new int[CELLS];
    private final boolean[] mines = new boolean[CELLS];
    private final int[] counts = new int[CELLS];

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random random = new Random();
    private final GestureDetector gestureDetector;

    private boolean initialized = false;
    private boolean gameOver = false;
    private boolean won = false;

    private int bgColor = Color.BLACK;
    private int surfaceColor = Color.DKGRAY;
    private int textColor = Color.WHITE;
    private int accentColor = Color.CYAN;
    private OnMinesState listener;

    public MinesweeperView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setLayerType(LAYER_TYPE_SOFTWARE, null);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTypeface(Typeface.DEFAULT_BOLD);
        setClickable(true);
        gestureDetector = new GestureDetector(context, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onSingleTapUp(MotionEvent e) {
                handleTap(e.getX(), e.getY());
                return true;
            }

            @Override
            public void onLongPress(MotionEvent e) {
                handleFlag(e.getX(), e.getY());
            }
        });
    }

    public void setColors(int background, int surface, int text, int accent) {
        this.bgColor = background;
        this.surfaceColor = surface;
        this.textColor = text;
        this.accentColor = accent;
        invalidate();
    }

    public void setListener(OnMinesState listener) {
        this.listener = listener;
    }

    public void reset() {
        for (int i = 0; i < CELLS; i++) {
            state[i] = 0;
            mines[i] = false;
            counts[i] = 0;
        }
        initialized = false;
        gameOver = false;
        won = false;
        notifyState();
        invalidate();
    }

    private void handleTap(float x, float y) {
        if (gameOver) {
            reset();
            return;
        }
        int index = indexAt(x, y);
        if (index < 0 || state[index] == 2) {
            return;
        }
        if (!initialized) {
            placeMines(index);
            initialized = true;
        }
        if (mines[index]) {
            state[index] = 1;
            gameOver = true;
            for (int i = 0; i < CELLS; i++) {
                if (mines[i]) {
                    state[i] = 1;
                }
            }
            notifyState();
            invalidate();
            return;
        }
        reveal(index);
        checkWin();
        notifyState();
        invalidate();
    }

    private void handleFlag(float x, float y) {
        if (gameOver) {
            return;
        }
        int index = indexAt(x, y);
        if (index < 0) {
            return;
        }
        if (state[index] == 0) {
            state[index] = 2;
        } else if (state[index] == 2) {
            state[index] = 0;
        }
        notifyState();
        invalidate();
    }

    private void placeMines(int safeIndex) {
        int placed = 0;
        while (placed < MINES) {
            int index = random.nextInt(CELLS);
            if (mines[index] || index == safeIndex || isNeighbor(index, safeIndex)) {
                continue;
            }
            mines[index] = true;
            placed++;
        }
        for (int i = 0; i < CELLS; i++) {
            counts[i] = 0;
            if (!mines[i]) {
                for (int neighbor : neighbors(i)) {
                    if (mines[neighbor]) {
                        counts[i]++;
                    }
                }
            }
        }
    }

    private boolean isNeighbor(int a, int b) {
        int rowA = a / SIZE;
        int colA = a % SIZE;
        int rowB = b / SIZE;
        int colB = b % SIZE;
        return Math.abs(rowA - rowB) <= 1 && Math.abs(colA - colB) <= 1;
    }

    private int[] neighbors(int index) {
        int row = index / SIZE;
        int col = index % SIZE;
        int[] temp = new int[8];
        int count = 0;
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                if (dr == 0 && dc == 0) {
                    continue;
                }
                int r = row + dr;
                int c = col + dc;
                if (r >= 0 && r < SIZE && c >= 0 && c < SIZE) {
                    temp[count++] = r * SIZE + c;
                }
            }
        }
        int[] result = new int[count];
        System.arraycopy(temp, 0, result, 0, count);
        return result;
    }

    private void reveal(int index) {
        if (state[index] != 0) {
            return;
        }
        state[index] = 1;
        if (counts[index] == 0) {
            for (int neighbor : neighbors(index)) {
                if (state[neighbor] == 0) {
                    reveal(neighbor);
                }
            }
        }
    }

    private void checkWin() {
        int revealed = 0;
        for (int value : state) {
            if (value == 1) {
                revealed++;
            }
        }
        if (revealed == CELLS - MINES) {
            won = true;
            gameOver = true;
            for (int i = 0; i < CELLS; i++) {
                if (mines[i]) {
                    state[i] = 2;
                }
            }
        }
    }

    private void notifyState() {
        if (listener == null) {
            return;
        }
        if (won) {
            listener.onState("Победа! ∞", true, true);
            return;
        }
        if (gameOver) {
            listener.onState("Взрыв! Нажми «Новая игра»", true, false);
            return;
        }
        int flags = 0;
        for (int value : state) {
            if (value == 2) {
                flags++;
            }
        }
        listener.onState("Мины: " + MINES + " · флаги: " + flags, false, false);
    }

    private int indexAt(float x, float y) {
        float cell = Math.min(getWidth(), getHeight()) / (float) SIZE;
        float board = cell * SIZE;
        float left = (getWidth() - board) / 2f;
        float top = (getHeight() - board) / 2f;
        if (x < left || y < top) {
            return -1;
        }
        int col = (int) ((x - left) / cell);
        int row = (int) ((y - top) / cell);
        if (col < 0 || col >= SIZE || row < 0 || row >= SIZE) {
            return -1;
        }
        return row * SIZE + col;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(bgColor);

        float cell = Math.min(getWidth(), getHeight()) / (float) SIZE;
        float board = cell * SIZE;
        float left = (getWidth() - board) / 2f;
        float top = (getHeight() - board) / 2f;
        textPaint.setTextSize(cell * 0.45f);

        for (int i = 0; i < CELLS; i++) {
            int row = i / SIZE;
            int col = i % SIZE;
            float x = left + col * cell;
            float y = top + row * cell;
            RectF rect = new RectF(x + 1.5f, y + 1.5f, x + cell - 1.5f, y + cell - 1.5f);

            if (state[i] == 0) {
                paint.setColor(surfaceColor);
                canvas.drawRoundRect(rect, cell * 0.16f, cell * 0.16f, paint);
            } else if (state[i] == 2) {
                paint.setColor(surfaceColor);
                canvas.drawRoundRect(rect, cell * 0.16f, cell * 0.16f, paint);
                textPaint.setColor(accentColor);
                drawCentered(canvas, "⚑", x + cell / 2f, y + cell / 2f, cell);
            } else {
                paint.setColor(AppTheme.blend(surfaceColor, bgColor, 0.5f));
                canvas.drawRoundRect(rect, cell * 0.16f, cell * 0.16f, paint);
                if (mines[i]) {
                    textPaint.setColor(0xFFEF5350);
                    drawCentered(canvas, "✹", x + cell / 2f, y + cell / 2f, cell);
                } else if (counts[i] > 0) {
                    textPaint.setColor(NUMBER_COLORS[counts[i]]);
                    drawCentered(canvas, String.valueOf(counts[i]), x + cell / 2f, y + cell / 2f, cell);
                }
            }
        }
    }

    private void drawCentered(Canvas canvas, String text, float cx, float cy, float cell) {
        float baseline = cy - (textPaint.descent() + textPaint.ascent()) / 2f;
        canvas.drawText(text, cx, baseline, textPaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        gestureDetector.onTouchEvent(event);
        return true;
    }
}
