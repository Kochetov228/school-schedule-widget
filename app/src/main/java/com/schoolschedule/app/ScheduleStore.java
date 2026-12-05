package com.schoolschedule.app;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Хранение расписания в SharedPreferences в виде JSON.
 * Для школьного расписания этого более чем достаточно.
 */
public class ScheduleStore {
    private static final String PREFS = "school_schedule";
    private static final String KEY = "lessons";

    public static List<Lesson> load(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        if (!prefs.contains(KEY)) {
            seedFromAssets(context, prefs);
        }
        String raw = prefs.getString(KEY, "[]");
        List<Lesson> result = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                result.add(Lesson.fromJson(array.getJSONObject(i)));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        if (!AppPrefs.isV13Done(context)) {
            boolean changed = false;
            changed |= addIfMissing(result, new Lesson(6, 630, 800, "Айти", ""));
            changed |= addIfMissing(result, new Lesson(1, 1140, 1245, "Зал", ""));
            changed |= addIfMissing(result, new Lesson(3, 1140, 1245, "Зал", ""));
            if (changed) {
                save(context, result);
            }
            AppPrefs.setV13Done(context, true);
        }

        return result;
    }

    private static boolean addIfMissing(List<Lesson> lessons, Lesson candidate) {
        for (Lesson lesson : lessons) {
            if (lesson.day == candidate.day
                    && lesson.startMinutes == candidate.startMinutes
                    && lesson.subject.equalsIgnoreCase(candidate.subject)) {
                return false;
            }
        }
        lessons.add(candidate);
        return true;
    }

    /**
     * При самом первом запуске (когда пользователь ещё ничего не сохранял)
     * подставляет расписание из assets/default_schedule.json.
     * Если пользователь уже что-то сохранял, ключ KEY существует и подстановка не происходит.
     */
    private static void seedFromAssets(Context context, SharedPreferences prefs) {
        String json = "[]";
        try {
            java.io.InputStream is = context.getAssets().open("default_schedule.json");
            java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int read;
            while ((read = is.read(buffer)) != -1) {
                bos.write(buffer, 0, read);
            }
            is.close();
            String candidate = bos.toString("UTF-8");
            new JSONArray(candidate);
            json = candidate;
        } catch (Exception e) {
            e.printStackTrace();
        }
        prefs.edit().putString(KEY, json).apply();
    }

    public static void save(Context context, List<Lesson> lessons) {
        JSONArray array = new JSONArray();
        for (Lesson lesson : lessons) {
            try {
                array.put(lesson.toJson());
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY, array.toString())
                .apply();
    }

    /** Уроки конкретного дня, отсортированные по времени начала. */
    public static List<Lesson> forDay(List<Lesson> all, int day) {
        List<Lesson> result = new ArrayList<>();
        for (Lesson lesson : all) {
            if (lesson.day == day) {
                result.add(lesson);
            }
        }
        Collections.sort(result, new Comparator<Lesson>() {
            @Override
            public int compare(Lesson a, Lesson b) {
                return Integer.compare(a.startMinutes, b.startMinutes);
            }
        });
        return result;
    }
}
