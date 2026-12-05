package com.schoolschedule.app;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
public class SettingsActivity extends AppCompatActivity {

    private int aboutTaps = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppTheme.applyActivity(this);
        setContentView(R.layout.activity_settings);

        applyColors();
        buildThemeCards();
        buildAccentGrid();
        setupReminders();
        setupAbout();

        findViewById(R.id.backButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        findViewById(R.id.gamesButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(SettingsActivity.this, GameActivity.class));
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateExactButton();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @androidx.annotation.NonNull String[] permissions,
                                           @androidx.annotation.NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (grantResults.length > 0
                && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            NotificationScheduler.scheduleAll(this);
        }
    }

    private void applyColors() {
        AppTheme.Preset theme = AppTheme.preset(this);
        int accent = AppTheme.accent(this);

        findViewById(R.id.settingsRoot).setBackgroundColor(theme.background);
        tint(R.id.backButton, theme.textPrimary);
        tint(R.id.settingsTitle, theme.textPrimary);
        tint(R.id.sectionTheme, theme.textSecondary);
        tint(R.id.sectionAccent, theme.textSecondary);
        tint(R.id.sectionAbout, theme.textSecondary);
        tint(R.id.remindersTitle, theme.textPrimary);
        tint(R.id.remindersSub, theme.textSecondary);
        tint(R.id.exactAlarmButton, accent);
        tint(R.id.gamesButton, theme.textPrimary);
        tint(R.id.aboutTitle, theme.textPrimary);
        tint(R.id.aboutSub, theme.textSecondary);
        tint(R.id.aboutVersion, theme.textSecondary);
        tint(R.id.aboutMade, accent);

        findViewById(R.id.remindersCard).setBackground(AppTheme.rounded(this, theme.surface, 18));
        findViewById(R.id.aboutCard).setBackground(AppTheme.rounded(this, theme.surface, 18));
        findViewById(R.id.gamesCard).setBackground(AppTheme.rounded(this, theme.surface, 18));

        Switch remindersSwitch = findViewById(R.id.remindersSwitch);
        remindersSwitch.setThumbTintList(ColorStateList.valueOf(accent));
        remindersSwitch.setTrackTintList(
                ColorStateList.valueOf(AppTheme.blend(theme.surface, accent, 0.45f)));

        getWindow().setStatusBarColor(theme.background);
        getWindow().setNavigationBarColor(theme.background);
    }

    private void tint(int viewId, int color) {
        ((TextView) findViewById(viewId)).setTextColor(color);
    }

    private void buildThemeCards() {
        LinearLayout row = findViewById(R.id.themeRow);
        row.removeAllViews();

        AppTheme.Preset theme = AppTheme.preset(this);
        int accent = AppTheme.accent(this);
        int current = AppPrefs.getThemeIndex(this);

        List<Integer> indexes = new ArrayList<>();
        for (int i = 0; i < AppTheme.PRESETS.length; i++) {
            indexes.add(i);
        }
        if (AppPrefs.kosadaUnlocked(this)) {
            indexes.add(AppTheme.KOSADA_INDEX);
        }

        for (int index : indexes) {
            AppTheme.Preset preset = index == AppTheme.KOSADA_INDEX
                    ? AppTheme.kosadaPreset()
                    : AppTheme.PRESETS[index];

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(12), dp(12), dp(12), dp(12));

            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                    dp(128), ViewGroup.LayoutParams.WRAP_CONTENT);
            cardParams.setMargins(0, 0, dp(10), 0);
            card.setLayoutParams(cardParams);

            boolean selected = index == current;
            card.setBackground(AppTheme.roundedStroke(
                    this,
                    theme.surface,
                    selected ? accent : AppTheme.blend(theme.surface, theme.textSecondary, 0.25f),
                    16,
                    selected ? 2 : 1
            ));

            View swatch = new View(this);
            swatch.setBackground(AppTheme.circle(preset.accent));
            card.addView(swatch, new LinearLayout.LayoutParams(dp(22), dp(22)));

            TextView name = new TextView(this);
            name.setText(index == AppTheme.KOSADA_INDEX ? preset.name + " ∞" : preset.name);
            name.setTextSize(13);
            name.setTextColor(theme.textPrimary);
            LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            nameParams.topMargin = dp(8);
            name.setLayoutParams(nameParams);
            card.addView(name);

            card.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    AppPrefs.setThemeIndex(SettingsActivity.this, index);
                    recreate();
                }
            });
            row.addView(card);
        }
    }

    private void buildAccentGrid() {
        GridLayout grid = findViewById(R.id.accentGrid);
        grid.removeAllViews();

        AppTheme.Preset theme = AppTheme.preset(this);
        int accent = AppTheme.accent(this);
        int current = AppPrefs.getAccentIndex(this);

        TextView auto = new TextView(this);
        auto.setText("Авто");
        auto.setTextSize(11);
        auto.setGravity(Gravity.CENTER);
        boolean autoSelected = current < 0;
        auto.setTextColor(autoSelected ? AppTheme.contrastText(accent) : theme.textSecondary);
        auto.setBackground(AppTheme.roundedStroke(
                this,
                autoSelected ? accent : theme.surface,
                autoSelected ? AppTheme.contrastText(accent)
                        : AppTheme.blend(theme.surface, theme.textSecondary, 0.25f),
                12,
                autoSelected ? 2 : 1
        ));
        GridLayout.LayoutParams autoParams = new GridLayout.LayoutParams();
        autoParams.width = dp(52);
        autoParams.height = dp(40);
        autoParams.setMargins(dp(4), dp(4), dp(4), dp(4));
        auto.setLayoutParams(autoParams);
        auto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AppPrefs.setAccentIndex(SettingsActivity.this, -1);
                recreate();
            }
        });
        grid.addView(auto);

        for (int i = 0; i < AppTheme.ACCENTS.length; i++) {
            final int index = i;
            int color = AppTheme.ACCENTS[i];
            boolean selected = i == current;

            FrameLayout cell = new FrameLayout(this);
            GridLayout.LayoutParams cellParams = new GridLayout.LayoutParams();
            cellParams.width = dp(52);
            cellParams.height = dp(52);
            cellParams.setMargins(dp(4), dp(4), dp(4), dp(4));
            cell.setLayoutParams(cellParams);
            cell.setContentDescription(AppTheme.ACCENT_NAMES[i]);

            View dot = new View(this);
            FrameLayout.LayoutParams dotParams = new FrameLayout.LayoutParams(
                    dp(36), dp(36), Gravity.CENTER);
            dot.setLayoutParams(dotParams);
            dot.setBackground(AppTheme.roundedStroke(
                    this,
                    color,
                    selected ? AppTheme.contrastText(color) : Color.TRANSPARENT,
                    1000,
                    selected ? 3 : 1
            ));
            cell.addView(dot);
            cell.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    AppPrefs.setAccentIndex(SettingsActivity.this, index);
                    recreate();
                }
            });
            grid.addView(cell);
        }
    }

    private void setupReminders() {
        Switch remindersSwitch = findViewById(R.id.remindersSwitch);
        remindersSwitch.setChecked(AppPrefs.remindersEnabled(this));
        remindersSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            AppPrefs.setRemindersEnabled(SettingsActivity.this, isChecked);
            if (isChecked) {
                NotificationScheduler.requestNotificationPermission(SettingsActivity.this);
                NotificationScheduler.scheduleAll(SettingsActivity.this);
            } else {
                NotificationScheduler.cancelAll(SettingsActivity.this);
            }
            updateExactButton();
        });

        findViewById(R.id.exactAlarmButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                NotificationScheduler.openExactAlarmSettings(SettingsActivity.this);
            }
        });
        updateExactButton();
    }

    private void updateExactButton() {
        View button = findViewById(R.id.exactAlarmButton);
        boolean needed = AppPrefs.remindersEnabled(this)
                && Build.VERSION.SDK_INT >= 31
                && !NotificationScheduler.canScheduleExact(this);
        button.setVisibility(needed ? View.VISIBLE : View.GONE);
    }

    private void setupAbout() {
        TextView version = findViewById(R.id.aboutVersion);
        version.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                aboutTaps++;
                if (aboutTaps >= 7) {
                    aboutTaps = 0;
                    if (!AppPrefs.kosadaUnlocked(SettingsActivity.this)) {
                        AppPrefs.setKosadaUnlocked(SettingsActivity.this, true);
                        Toast.makeText(
                                SettingsActivity.this,
                                "k0sada mode unlocked ∞ Загляни в темы",
                                Toast.LENGTH_LONG
                        ).show();
                        recreate();
                    } else {
                        Toast.makeText(
                                SettingsActivity.this,
                                "k0sada уже разблокирован ∞",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
            }
        });
    }

    private int dp(int value) {
        return Math.round(AppTheme.dp(this, value));
    }
}
