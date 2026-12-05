package com.schoolschedule.app;

import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TicTacToeActivity extends BaseActivity {

    private static final int[][] LINES = {
            {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
            {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
            {0, 4, 8}, {2, 4, 6}
    };

    private final char[] board = new char[9];
    private final Button[] cells = new Button[9];
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random random = new Random();

    private TextView status;
    private boolean gameOver = false;
    private boolean aiThinking = false;
    private int[] winLine = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tictactoe);

        status = findViewById(R.id.tictacStatus);

        findViewById(R.id.tictacRoot).setBackgroundColor(theme.background);
        tint(R.id.tictacBack, theme.textPrimary);
        tint(R.id.tictacTitle, theme.textPrimary);
        tint(R.id.tictacStatus, theme.textSecondary);
        tint(R.id.tictacReset, accent);
        tint(R.id.tictacHint, theme.textSecondary);
        applyWindowColors();

        findViewById(R.id.tictacBack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        findViewById(R.id.tictacReset).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                reset();
            }
        });

        buildGrid();
        reset();
    }

    private void buildGrid() {
        GridLayout grid = findViewById(R.id.tictacGrid);
        grid.removeAllViews();
        for (int i = 0; i < 9; i++) {
            final int index = i;
            Button button = new Button(this);
            button.setText("");
            button.setTextSize(30);
            button.setTypeface(null, Typeface.BOLD);
            button.setAllCaps(false);
            button.setMinWidth(0);
            button.setMinHeight(0);
            button.setPadding(0, 0, 0, 0);
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = dp(84);
            params.height = dp(84);
            params.setMargins(dp(4), dp(4), dp(4), dp(4));
            button.setLayoutParams(params);
            button.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    onCell(index);
                }
            });
            cells[i] = button;
            grid.addView(button);
        }
    }

    private void onCell(int index) {
        if (gameOver || aiThinking || board[index] != ' ') {
            return;
        }
        board[index] = 'X';
        render();
        if (checkEnd()) {
            return;
        }
        aiThinking = true;
        status.setText("Ход k0sada...");
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                aiMove();
            }
        }, 350);
    }

    private void aiMove() {
        aiThinking = false;
        if (gameOver) {
            return;
        }
        int move = chooseAiMove();
        if (move < 0) {
            checkEnd();
            return;
        }
        board[move] = 'O';
        render();
        if (!checkEnd()) {
            status.setText("Твой ход: X");
        }
    }

    private int chooseAiMove() {
        int win = findLine('O');
        if (win >= 0) {
            return win;
        }
        int block = findLine('X');
        if (block >= 0) {
            return block;
        }
        if (board[4] == ' ') {
            return 4;
        }

        List<Integer> emptyCorners = new ArrayList<>();
        int[] corners = {0, 2, 6, 8};
        for (int corner : corners) {
            if (board[corner] == ' ') {
                emptyCorners.add(corner);
            }
        }
        if (!emptyCorners.isEmpty()) {
            return emptyCorners.get(random.nextInt(emptyCorners.size()));
        }

        List<Integer> empty = new ArrayList<>();
        for (int i = 0; i < 9; i++) {
            if (board[i] == ' ') {
                empty.add(i);
            }
        }
        return empty.isEmpty() ? -1 : empty.get(random.nextInt(empty.size()));
    }

    private int findLine(char symbol) {
        for (int[] line : LINES) {
            int count = 0;
            int empty = -1;
            for (int index : line) {
                if (board[index] == symbol) {
                    count++;
                } else if (board[index] == ' ') {
                    empty = index;
                }
            }
            if (count == 2 && empty != -1) {
                return empty;
            }
        }
        return -1;
    }

    private boolean checkEnd() {
        for (int[] line : LINES) {
            char first = board[line[0]];
            if (first != ' ' && first == board[line[1]] && first == board[line[2]]) {
                gameOver = true;
                winLine = line;
                render();
                status.setText(first == 'X' ? "Ты победил! ∞" : "k0sada победил");
                return true;
            }
        }

        for (char cell : board) {
            if (cell == ' ') {
                return false;
            }
        }

        gameOver = true;
        status.setText("Ничья");
        return true;
    }

    private void render() {
        for (int i = 0; i < 9; i++) {
            Button button = cells[i];
            char value = board[i];
            button.setText(value == ' ' ? "" : String.valueOf(value));
            boolean winning = winLine != null
                    && (winLine[0] == i || winLine[1] == i || winLine[2] == i);
            button.setBackground(AppTheme.rounded(
                    this,
                    winning ? accent : theme.surface,
                    16
            ));
            if (winning) {
                button.setTextColor(AppTheme.contrastText(accent));
            } else if (value == 'X') {
                button.setTextColor(accent);
            } else {
                button.setTextColor(theme.textPrimary);
            }
        }
    }

    private void reset() {
        handler.removeCallbacksAndMessages(null);
        for (int i = 0; i < 9; i++) {
            board[i] = ' ';
        }
        gameOver = false;
        aiThinking = false;
        winLine = null;
        status.setText("Твой ход: X");
        render();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
