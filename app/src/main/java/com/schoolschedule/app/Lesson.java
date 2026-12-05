package com.schoolschedule.app;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Locale;

/**
 * Один урок в расписании.
 * Время хранится в минутах от начала суток, чтобы не возиться с парсингом строк.
 */
public class Lesson {
    public int day;            // 1 = понедельник ... 7 = воскресенье
    public int startMinutes;   // например, 8 * 60 = 480
    public int endMinutes;
    public String subject;
    public String room;

    public Lesson(int day, int startMinutes, int endMinutes, String subject, String room) {
        this.day = day;
        this.startMinutes = startMinutes;
        this.endMinutes = endMinutes;
        this.subject = subject == null ? "" : subject;
        this.room = room == null ? "" : room;
    }

    public JSONObject toJson() throws JSONException {
        JSONObject o = new JSONObject();
        o.put("day", day);
        o.put("start", startMinutes);
        o.put("end", endMinutes);
        o.put("subject", subject);
        o.put("room", room);
        return o;
    }

    public static Lesson fromJson(JSONObject o) throws JSONException {
        return new Lesson(
                o.optInt("day", 1),
                o.optInt("start", 0),
                o.optInt("end", 0),
                o.optString("subject", ""),
                o.optString("room", "")
        );
    }

    public String startText() {
        return formatMinutes(startMinutes);
    }

    public String endText() {
        return formatMinutes(endMinutes);
    }

    public static String formatMinutes(int minutes) {
        int m = ((minutes % (24 * 60)) + 24 * 60) % (24 * 60);
        return String.format(Locale.getDefault(), "%02d:%02d", m / 60, m % 60);
    }
}
