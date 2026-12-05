package com.schoolschedule.app;

import android.content.Context;
import android.content.SharedPreferences;

public class AppPrefs {
    private static final String PREFS = "app_prefs";
    private static final String KEY_THEME = "theme_index";
    private static final String KEY_ACCENT = "accent_index";
    private static final String KEY_REMINDERS = "reminders_enabled";
    private static final String KEY_HIGH_SCORE = "high_score";
    private static final String KEY_KOSADA = "kosada_unlocked";
    private static final String KEY_V13 = "migration_v13";

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static int getThemeIndex(Context context) {
        return prefs(context).getInt(KEY_THEME, 0);
    }

    public static void setThemeIndex(Context context, int value) {
        prefs(context).edit().putInt(KEY_THEME, value).apply();
    }

    public static int getAccentIndex(Context context) {
        return prefs(context).getInt(KEY_ACCENT, -1);
    }

    public static void setAccentIndex(Context context, int value) {
        prefs(context).edit().putInt(KEY_ACCENT, value).apply();
    }

    public static boolean remindersEnabled(Context context) {
        return prefs(context).getBoolean(KEY_REMINDERS, true);
    }

    public static void setRemindersEnabled(Context context, boolean value) {
        prefs(context).edit().putBoolean(KEY_REMINDERS, value).apply();
    }

    public static int getHighScore(Context context) {
        return prefs(context).getInt(KEY_HIGH_SCORE, 0);
    }

    public static void setHighScore(Context context, int value) {
        prefs(context).edit().putInt(KEY_HIGH_SCORE, value).apply();
    }

    public static boolean kosadaUnlocked(Context context) {
        return prefs(context).getBoolean(KEY_KOSADA, false);
    }

    public static void setKosadaUnlocked(Context context, boolean value) {
        prefs(context).edit().putBoolean(KEY_KOSADA, value).apply();
    }

    public static boolean isV13Done(Context context) {
        return prefs(context).getBoolean(KEY_V13, false);
    }

    public static void setV13Done(Context context, boolean value) {
        prefs(context).edit().putBoolean(KEY_V13, value).apply();
    }

    public static int getInt(Context context, String key, int defaultValue) {
        return prefs(context).getInt(key, defaultValue);
    }

    public static void setInt(Context context, String key, int value) {
        prefs(context).edit().putInt(key, value).apply();
    }
}
