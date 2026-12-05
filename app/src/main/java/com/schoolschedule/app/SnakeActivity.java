package com.schoolschedule.app;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.TextView;

public class SnakeActivity extends BaseActivity {

    private SnakeView snakeView;
    private TextView scoreView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_snake);

        snakeView = findViewById(R.id.snakeView);
        scoreView = findViewById(R.id.snakeScore);

        findViewById(R.id.snakeRoot).setBackgroundColor(theme.background);
        tint(R.id.snakeBack, theme.textPrimary);
        tint(R.id.snakeTitle, theme.textPrimary);
        tint(R.id.snakeScore, theme.textSecondary);
        tint(R.id.snakeReset, accent);
        tint(R.id.snakeHint, theme.textSecondary);
        styleControl(R.id.snakeUp, "↑");
        styleControl(R.id.snakeDown, "↓");
        styleControl(R.id.snakeLeft, "←");
        styleControl(R.id.snakeRight, "→");
        applyWindowColors();

        findViewById(R.id.snakeBack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        findViewById(R.id.snakeUp).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                snakeView.setDirection(0, -1);
            }
        });
        findViewById(R.id.snakeDown).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                snakeView.setDirection(0, 1);
            }
        });
        findViewById(R.id.snakeLeft).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                snakeView.setDirection(-1, 0);
            }
        });
        findViewById(R.id.snakeRight).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                snakeView.setDirection(1, 0);
            }
        });
        findViewById(R.id.snakeReset).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                snakeView.reset();
            }
        });

        snakeView.setColors(theme.background, theme.surface, accent, theme.textPrimary);
        snakeView.setListener(new SnakeView.OnSnakeState() {
            @Override
            public void onState(int score, boolean gameOver) {
                int best = AppPrefs.getInt(SnakeActivity.this, "snake_best", 0);
                if (score > best) {
                    best = score;
                    AppPrefs.setInt(SnakeActivity.this, "snake_best", best);
                }
                scoreView.setText("Счёт: " + score + " · рекорд: " + best);
            }
        });
        snakeView.reset();
    }

    private void styleControl(int viewId, String text) {
        TextView view = findViewById(viewId);
        view.setText(text);
        view.setTextSize(24);
        view.setGravity(Gravity.CENTER);
        view.setTextColor(accent);
        view.setBackground(AppTheme.rounded(this, theme.surface, 14));
        view.setLayoutParams(new android.widget.LinearLayout.LayoutParams(dp(56), dp(56)));
        ((android.widget.LinearLayout.LayoutParams) view.getLayoutParams()).setMargins(
                dp(6), dp(6), dp(6), dp(6));
    }
}
