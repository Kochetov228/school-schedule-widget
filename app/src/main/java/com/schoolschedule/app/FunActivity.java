package com.schoolschedule.app;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

public class FunActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fun);

        findViewById(R.id.funRoot).setBackgroundColor(theme.background);
        tint(R.id.funBack, theme.textPrimary);
        tint(R.id.funTitle, theme.textPrimary);
        tint(R.id.funSub, theme.textSecondary);
        tint(R.id.sectionGames, theme.textSecondary);
        tint(R.id.sectionToys, theme.textSecondary);
        applyWindowColors();

        findViewById(R.id.funBack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        LinearLayout games = findViewById(R.id.gamesContainer);
        LinearLayout toys = findViewById(R.id.toysContainer);

        addCard(games, "⏰", "Не проспи!", "Лови будильник — 15 секунд", GameActivity.class);
        addCard(games, "⚡", "Реакция", "Успей тапнуть по зелёному", ReactionActivity.class);
        addCard(games, "💣", "Сапёр", "9×9, 10 мин", MinesweeperActivity.class);
        addCard(games, "🐍", "Змейка", "Классика на кнопках", SnakeActivity.class);
        addCard(games, "❌⭕", "Крестики-нолики", "Против k0sada-ИИ", TicTacToeActivity.class);

        addCard(toys, "🌀", "Спиннер", "Раскрути и смотри", SpinnerActivity.class);
        addCard(toys, "✨", "Неоновая бесконечность", "Тапай — рисуй волны", NeonActivity.class);
        addCard(toys, "🫧", "Пузырчатая плёнка", "Лопай пузырики", BubbleWrapActivity.class);
    }

    private void addCard(LinearLayout container, String emoji, String title,
                         String subtitle, final Class<?> target) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(14), dp(12), dp(14), dp(12));
        row.setBackground(AppTheme.rounded(this, theme.surface, 18));
        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowParams.bottomMargin = dp(8);
        row.setLayoutParams(rowParams);

        TextView emojiView = new TextView(this);
        emojiView.setText(emoji);
        emojiView.setTextSize(24);
        emojiView.setGravity(Gravity.CENTER);
        row.addView(emojiView, new LinearLayout.LayoutParams(dp(42), dp(42)));

        LinearLayout text = new LinearLayout(this);
        text.setOrientation(LinearLayout.VERTICAL);
        text.setPadding(dp(8), 0, 0, 0);
        text.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextSize(15);
        titleView.setTypeface(null, Typeface.BOLD);
        titleView.setTextColor(theme.textPrimary);
        text.addView(titleView);

        TextView subtitleView = new TextView(this);
        subtitleView.setText(subtitle);
        subtitleView.setTextSize(12);
        subtitleView.setTextColor(theme.textSecondary);
        text.addView(subtitleView);
        row.addView(text);

        TextView arrow = new TextView(this);
        arrow.setText("›");
        arrow.setTextSize(22);
        arrow.setTextColor(theme.textSecondary);
        row.addView(arrow);

        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(FunActivity.this, target));
            }
        });
        container.addView(row);
    }
}
