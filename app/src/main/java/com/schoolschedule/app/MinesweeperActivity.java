package com.schoolschedule.app;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

public class MinesweeperActivity extends BaseActivity {

    private TextView statusView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_minesweeper);

        statusView = findViewById(R.id.minesStatus);
        MinesweeperView minesView = findViewById(R.id.minesView);

        findViewById(R.id.minesRoot).setBackgroundColor(theme.background);
        tint(R.id.minesBack, theme.textPrimary);
        tint(R.id.minesTitle, theme.textPrimary);
        tint(R.id.minesStatus, theme.textSecondary);
        tint(R.id.minesReset, accent);
        tint(R.id.minesHint, theme.textSecondary);
        applyWindowColors();

        findViewById(R.id.minesBack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        findViewById(R.id.minesReset).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                minesView.reset();
            }
        });

        minesView.setColors(theme.background, theme.surface, theme.textPrimary, accent);
        minesView.setListener(new MinesweeperView.OnMinesState() {
            @Override
            public void onState(String status, boolean gameOver, boolean won) {
                statusView.setText(status);
            }
        });
        minesView.reset();
    }
}
