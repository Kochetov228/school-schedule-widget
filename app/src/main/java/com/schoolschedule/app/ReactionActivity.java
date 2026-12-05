package com.schoolschedule.app;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.widget.TextView;

import java.util.Random;

public class ReactionActivity extends BaseActivity {

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random random = new Random();

    private View area;
    private TextView message;
    private TextView bestView;
    private TextView hint;

    private int state = 0; // 0 idle, 1 waiting, 2 green, 3 result
    private long greenAt = 0;

    private final Runnable greenRunnable = new Runnable() {
        @Override
        public void run() {
            state = 2;
            greenAt = SystemClock.elapsedRealtime();
            area.setBackground(AppTheme.rounded(ReactionActivity.this, 0xFF66BB6A, 26));
            message.setTextColor(Color.WHITE);
            message.setText("ТАПАЙ!");
            hint.setText("Как можно быстрее");
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reaction);

        area = findViewById(R.id.reactionArea);
        message = findViewById(R.id.reactionMessage);
        bestView = findViewById(R.id.reactionBest);
        hint = findViewById(R.id.reactionHint);

        findViewById(R.id.reactionRoot).setBackgroundColor(theme.background);
        tint(R.id.reactionBack, theme.textPrimary);
        tint(R.id.reactionTitle, theme.textPrimary);
        tint(R.id.reactionBest, theme.textSecondary);
        tint(R.id.reactionHint, theme.textSecondary);
        message.setTextColor(theme.textPrimary);
        area.setBackground(AppTheme.rounded(this, theme.surface, 26));
        applyWindowColors();

        findViewById(R.id.reactionBack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        bestView.setText("Рекорд: " + bestText());

        area.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleTap();
            }
        });
    }

    private void handleTap() {
        if (state == 1) {
            handler.removeCallbacks(greenRunnable);
            state = 3;
            area.setBackground(AppTheme.rounded(this, theme.surface, 26));
            message.setTextColor(theme.textPrimary);
            message.setText("РАНО!");
            hint.setText("Тапни, чтобы попробовать ещё");
            return;
        }

        if (state == 2) {
            long ms = SystemClock.elapsedRealtime() - greenAt;
            state = 3;
            area.setBackground(AppTheme.rounded(this, theme.surface, 26));
            message.setTextColor(theme.textPrimary);
            message.setText(ms + " мс");
            hint.setText("Тапни, чтобы сыграть ещё");

            int best = AppPrefs.getInt(this, "reaction_best", 0);
            if (best == 0 || ms < best) {
                AppPrefs.setInt(this, "reaction_best", (int) ms);
            }
            bestView.setText("Рекорд: " + bestText());
            return;
        }

        startRound();
    }

    private void startRound() {
        state = 1;
        area.setBackground(AppTheme.rounded(this, 0xFFEF5350, 26));
        message.setTextColor(Color.WHITE);
        message.setText("ЖДИ...");
        hint.setText("Не тапай, пока не станет зелёным");
        handler.removeCallbacks(greenRunnable);
        handler.postDelayed(greenRunnable, 1500 + random.nextInt(2500));
    }

    private String bestText() {
        int best = AppPrefs.getInt(this, "reaction_best", 0);
        return best == 0 ? "—" : best + " мс";
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(greenRunnable);
        super.onDestroy();
    }
}
