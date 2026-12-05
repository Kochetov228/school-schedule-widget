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
        return result;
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
