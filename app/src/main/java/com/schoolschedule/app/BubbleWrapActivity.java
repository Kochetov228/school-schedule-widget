package com.schoolschedule.app;

import android.os.Bundle;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.widget.GridLayout;
import android.widget.TextView;

public class BubbleWrapActivity extends BaseActivity {

    private GridLayout grid;
    private TextView countView;
    private int popped = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bubble);

        grid = findViewById(R.id.bubbleGrid);
        countView = findViewById(R.id.bubbleCount);

        findViewById(R.id.bubbleRoot).setBackgroundColor(theme.background);
        tint(R.id.bubbleBack, theme.textPrimary);
        tint(R.id.bubbleTitle, theme.textPrimary);
        tint(R.id.bubbleCount, theme.textSecondary);
        tint(R.id.bubbleHint, theme.textSecondary);
        applyWindowColors();

        findViewById(R.id.bubbleBack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        findViewById(R.id.bubbleReset).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                buildGrid();
            }
        });

        buildGrid();
    }

    private void buildGrid() {
        grid.removeAllViews();
        popped = 0;
        updateCount();

        for (int i = 0; i < 36; i++) {
            View bubble = new View(this);
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = dp(44);
            params.height = dp(44);
            params.setMargins(dp(3), dp(3), dp(3), dp(3));
            bubble.setLayoutParams(params);
            bubble.setBackground(AppTheme.circle(AppTheme.blend(theme.surface, accent, 0.28f)));
            bubble.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (!v.isEnabled()) {
                        return;
                    }
                    v.setEnabled(false);
                    v.setAlpha(0.18f);
                    v.setScaleX(0.8f);
                    v.setScaleY(0.8f);
                    v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                    popped++;
                    updateCount();
                }
            });
            grid.addView(bubble);
        }
    }

    private void updateCount() {
        countView.setText("Лопнуто: " + popped + " / 36");
    }
}
