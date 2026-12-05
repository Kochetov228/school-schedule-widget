package com.schoolschedule.app;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Random;

public class GameActivity extends AppCompatActivity {

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random random = new Random();

    private FrameLayout area;
    private TextView scoreView;
    private TextView timerView;
    private TextView clock;
    private TextView startButton;
    private TextView hint;

    private boolean playing = false;
    private int score = 0;
    private int seconds = 15;

    private final Runnable mover = new Runnable() {
        @Override
        public void run() {
            if (!playing) {
                return;
            }
            moveClock();
            handler.postDelayed(this, 650);
        }
    };

    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            if (!playing) {
                return;
            }
            seconds--;
            timerView.setText(String.valueOf(Math.max(0, seconds)));
            if (seconds <= 0) {
                endGame();
            } else {
                handler.postDelayed(this, 1000);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppTheme.applyActivity(this);
        setContentView(R.layout.activity_game);

        area = findViewById(R.id.gameArea);
        scoreView = findViewById(R.id.gameScore);
        timerView = findViewById(R.id.gameTimer);
        clock = findViewById(R.id.gameClock);
        startButton = findViewById(R.id.gameStart);
        hint = findViewById(R.id.gameHint);

        applyColors();

        findViewById(R.id.gameBack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        startButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startGame();
            }
        });

        clock.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!playing) {
                    return;
                }
                score++;
                updateScore();
                v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                moveClock();
            }
        });
    }

    private void applyColors() {
        AppTheme.Preset theme = AppTheme.preset(this);
        int accent = AppTheme.accent(this);

        findViewById(R.id.gameRoot).setBackgroundColor(theme.background);
        ((TextView) findViewById(R.id.gameBack)).setTextColor(theme.textPrimary);
        ((TextView) findViewById(R.id.gameTitle)).setTextColor(theme.textPrimary);
        scoreView.setTextColor(theme.textPrimary);
        timerView.setTextColor(accent);
        hint.setTextColor(theme.textSecondary);
        clock.setTextColor(accent);

        area.setBackground(AppTheme.rounded(this, theme.surface, 22));

        startButton.setTextColor(AppTheme.contrastText(accent));
        startButton.setBackground(AppTheme.rounded(this, accent, 18));

        getWindow().setStatusBarColor(theme.background);
        getWindow().setNavigationBarColor(theme.background);
    }

    private void startGame() {
        playing = true;
        score = 0;
        seconds = 15;
        updateScore();
        timerView.setText("15");
        startButton.setVisibility(View.GONE);
        clock.setVisibility(View.VISIBLE);
        hint.setText("Тапай по будильнику — 15 секунд!");

        area.post(new Runnable() {
            @Override
            public void run() {
                moveClock();
                handler.removeCallbacks(mover);
                handler.removeCallbacks(ticker);
                handler.postDelayed(mover, 650);
                handler.postDelayed(ticker, 1000);
            }
        });
    }

    private void endGame() {
        playing = false;
        handler.removeCallbacks(mover);
        handler.removeCallbacks(ticker);
        clock.setVisibility(View.GONE);
        startButton.setVisibility(View.VISIBLE);
        startButton.setText("ЕЩЁ РАЗ");

        int best = AppPrefs.getHighScore(this);
        if (score > best) {
            best = score;
            AppPrefs.setHighScore(this, best);
        }
        hint.setText("Счёт: " + score + " · рекорд: " + best + ". " + joke(score));
    }

    private String joke(int score) {
        if (score >= 10) {
            return "k0sada гордится тобой ∞";
        }
        if (score >= 6) {
            return "Неплохо! Будильник тебя запомнил.";
        }
        if (score >= 3) {
            return "k0sada верит в тебя.";
        }
        return "Будильник победил. В следующий раз!";
    }

    private void moveClock() {
        int areaWidth = area.getWidth();
        int areaHeight = area.getHeight();
        int clockWidth = clock.getWidth() > 0 ? clock.getWidth() : dp(64);
        int clockHeight = clock.getHeight() > 0 ? clock.getHeight() : dp(64);
        int maxX = Math.max(0, areaWidth - clockWidth);
        int maxY = Math.max(0, areaHeight - clockHeight);
        clock.setX(random.nextInt(maxX + 1));
        clock.setY(random.nextInt(maxY + 1));
    }

    private void updateScore() {
        scoreView.setText("Счёт: " + score);
    }

    private int dp(int value) {
        return Math.round(AppTheme.dp(this, value));
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(mover);
        handler.removeCallbacks(ticker);
        super.onDestroy();
    }
}
