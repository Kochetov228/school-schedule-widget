package com.schoolschedule.app;

import android.os.Bundle;
import android.view.View;

public class NeonActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_neon);

        findViewById(R.id.neonRoot).setBackgroundColor(theme.background);
        tint(R.id.neonBack, theme.textPrimary);
        tint(R.id.neonTitle, theme.textPrimary);
        tint(R.id.neonHint, theme.textSecondary);

        NeonView neonView = findViewById(R.id.neonView);
        neonView.setColors(theme.background, accent);
        applyWindowColors();

        findViewById(R.id.neonBack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
}
