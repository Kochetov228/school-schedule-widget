package com.schoolschedule.app;

import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.TextView;

import java.util.Random;

public class SpinnerActivity extends BaseActivity {

    private final Random random = new Random();
    private TextView spinner;
    private TextView countView;
    private float rotation = 0f;
    private int spins = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_spinner);

        spinner = findViewById(R.id.spinnerEmoji);
        countView = findViewById(R.id.spinnerCount);

        findViewById(R.id.spinnerRoot).setBackgroundColor(theme.background);
        tint(R.id.spinnerBack, theme.textPrimary);
        tint(R.id.spinnerTitle, theme.textPrimary);
        tint(R.id.spinnerCount, theme.textSecondary);
        tint(R.id.spinnerHint, theme.textSecondary);
        spinner.setTextColor(accent);
        applyWindowColors();

        findViewById(R.id.spinnerBack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        spinner.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                spins++;
                countView.setText("Прокруток: " + spins);
                rotation += 720 + random.nextInt(720);
                spinner.animate()
                        .rotation(rotation)
                        .setDuration(900)
                        .setInterpolator(new DecelerateInterpolator())
                        .start();
                v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            }
        });
    }
}
