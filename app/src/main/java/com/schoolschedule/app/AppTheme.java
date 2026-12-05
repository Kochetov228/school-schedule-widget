package com.schoolschedule.app;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;

import androidx.core.graphics.ColorUtils;

public class AppTheme {
    public static class Preset {
        public final String name;
        public final boolean dark;
        public final int background;
        public final int surface;
        public final int textPrimary;
        public final int textSecondary;
        public final int accent;

        public Preset(String name, boolean dark, String background, String surface,
                      String textPrimary, String textSecondary, String accent) {
            this.name = name;
            this.dark = dark;
            this.background = Color.parseColor(background);
            this.surface = Color.parseColor(surface);
            this.textPrimary = Color.parseColor(textPrimary);
            this.textSecondary = Color.parseColor(textSecondary);
            this.accent = Color.parseColor(accent);
        }
    }

    public static final int KOSADA_INDEX = 10;

    public static final Preset[] PRESETS = new Preset[]{
            new Preset("Светлая", false, "#F5F6FA", "#FFFFFF", "#1A1A1A", "#6B7280", "#3F51B5"),
            new Preset("Тёмная", true, "#121318", "#1E1F26", "#F2F3F7", "#A0A3B1", "#7C8CFF"),
            new Preset("AMOLED", true, "#000000", "#0A0A0A", "#FFFFFF", "#9A9A9A", "#00E5FF"),
            new Preset("Неон", true, "#0B0B12", "#15151F", "#EDEDFF", "#9A9AB8", "#B45CFF"),
            new Preset("Океан", true, "#0A1622", "#122436", "#E6F3FF", "#8FB3CC", "#2EC4FF"),
            new Preset("Закат", true, "#1A0F14", "#2A171F", "#FFE9EF", "#C99AA8", "#FF6B6B"),
            new Preset("Лес", true, "#0E1712", "#17251C", "#E8FFF0", "#9DBFA8", "#3DDC84"),
            new Preset("Розовая", false, "#FFF5F8", "#FFFFFF", "#2A1A20", "#8A6B75", "#FF4D8D"),
            new Preset("Лаванда", false, "#F7F4FF", "#FFFFFF", "#221A33", "#6F6288", "#7C4DFF"),
            new Preset("Минимал", false, "#FAFAFA", "#FFFFFF", "#111111", "#777777", "#111111")
    };

    private static final Preset KOSADA = new Preset(
            "k0sada", true, "#050805", "#0B120B", "#E9FFE9", "#8FB38F", "#39FF88"
    );

    public static final int[] ACCENTS = {
            Color.parseColor("#3F51B5"),
            Color.parseColor("#2196F3"),
            Color.parseColor("#00BCD4"),
            Color.parseColor("#009688"),
            Color.parseColor("#4CAF50"),
            Color.parseColor("#8BC34A"),
            Color.parseColor("#FFC107"),
            Color.parseColor("#FF9800"),
            Color.parseColor("#FF5722"),
            Color.parseColor("#F44336"),
            Color.parseColor("#E91E63"),
            Color.parseColor("#9C27B0"),
            Color.parseColor("#673AB7"),
            Color.parseColor("#607D8B"),
            Color.parseColor("#00E5FF"),
            Color.parseColor("#39FF88")
    };

    public static final String[] ACCENT_NAMES = {
            "Индиго", "Синий", "Циан", "Бирюза", "Зелёный", "Лайм", "Янтарь", "Оранжевый",
            "Коралл", "Красный", "Розовый", "Пурпур", "Фиолетовый", "Серо-синий", "Неон", "k0sada"
    };

    public static Preset preset(Context context) {
        int index = AppPrefs.getThemeIndex(context);
        if (index == KOSADA_INDEX && AppPrefs.kosadaUnlocked(context)) {
            return KOSADA;
        }
        if (index < 0 || index >= PRESETS.length) {
            index = 0;
        }
        return PRESETS[index];
    }

    public static Preset kosadaPreset() {
        return KOSADA;
    }

    public static int accent(Context context) {
        int index = AppPrefs.getAccentIndex(context);
        if (index >= 0 && index < ACCENTS.length) {
            return ACCENTS[index];
        }
        return preset(context).accent;
    }

    public static boolean isDark(Context context) {
        return preset(context).dark;
    }

    public static void applyActivity(Activity activity) {
        activity.setTheme(isDark(activity)
                ? R.style.Theme_SchoolSchedule_Dark
                : R.style.Theme_SchoolSchedule_Light);
    }

    public static int blend(int base, int overlay, float ratio) {
        return ColorUtils.blendARGB(base, overlay, ratio);
    }

    public static int contrastText(int color) {
        return ColorUtils.calculateLuminance(color) > 0.55
                ? Color.parseColor("#101010")
                : Color.WHITE;
    }

    public static float dp(Context context, float dp) {
        return dp * context.getResources().getDisplayMetrics().density;
    }

    public static GradientDrawable rounded(Context context, int color, float radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setColor(color);
        drawable.setCornerRadius(dp(context, radiusDp));
        return drawable;
    }

    public static GradientDrawable circle(int color) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.OVAL);
        drawable.setColor(color);
        return drawable;
    }

    public static GradientDrawable roundedStroke(Context context, int color, int strokeColor,
                                                 float radiusDp, int strokeDp) {
        GradientDrawable drawable = rounded(context, color, radiusDp);
        drawable.setStroke((int) dp(context, strokeDp), strokeColor);
        return drawable;
    }
}
