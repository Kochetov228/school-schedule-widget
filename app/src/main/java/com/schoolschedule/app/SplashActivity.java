package com.schoolschedule.app;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final String[] statuses = {
            "Загрузка k0sada.dll...",
            "Компиляция перемен...",
            "Подключение к SCHOOL ENGINE...",
            "Проверка бесконечности...",
            "Готово."
    };
    private int statusIndex = 0;
    private int infinityTaps = 0;
    private boolean started = false;

    private final Runnable statusRunnable = new Runnable() {
        @Override
        public void run() {
            if (statusIndex < statuses.length - 1) {
                statusIndex++;
                ((TextView) findViewById(R.id.splashStatus)).setText(statuses[statusIndex]);
                handler.postDelayed(this, 420);
            }
        }
    };

    private final Runnable finishRunnable = new Runnable() {
        @Override
        public void run() {
            openMain();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        int accent = AppTheme.accent(this);
        if (AppPrefs.kosadaUnlocked(this) && AppPrefs.getThemeIndex(this) == AppTheme.KOSADA_INDEX) {
            accent = Color.parseColor("#39FF88");
        }

        TextView infinity = findViewById(R.id.splashInfinity);
        infinity.setTextColor(accent);
        infinity.setAlpha(0f);
        infinity.setScaleX(0.6f);
        infinity.setScaleY(0.6f);
        infinity.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(650)
                .start();

        ProgressBar progress = findViewById(R.id.splashProgress);
        progress.setIndeterminateTintList(android.content.res.ColorStateList.valueOf(accent));

        TextView status = findViewById(R.id.splashStatus);
        status.setText(statuses[0]);

        infinity.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                infinityTaps++;
                if (infinityTaps >= 3) {
                    infinityTaps = 0;
                    if (!AppPrefs.kosadaUnlocked(SplashActivity.this)) {
                        AppPrefs.setKosadaUnlocked(SplashActivity.this, true);
                        Toast.makeText(SplashActivity.this, "k0sada mode unlocked ∞", Toast.LENGTH_SHORT).show();
                        status.setText("k0sada mode: ON");
                    } else {
                        Toast.makeText(SplashActivity.this, "k0sada уже с тобой ∞", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });

        View root = findViewById(R.id.splashRoot);
        root.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openMain();
            }
        });

        handler.postDelayed(statusRunnable, 420);
        handler.postDelayed(finishRunnable, 2200);

        getWindow().setStatusBarColor(Color.parseColor("#07080C"));
        getWindow().setNavigationBarColor(Color.parseColor("#07080C"));
    }

    private void openMain() {
        if (started) {
            return;
        }
        started = true;
        handler.removeCallbacks(statusRunnable);
        handler.removeCallbacks(finishRunnable);
        startActivity(new Intent(this, MainActivity.class));
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(statusRunnable);
        handler.removeCallbacks(finishRunnable);
        super.onDestroy();
    }
}
