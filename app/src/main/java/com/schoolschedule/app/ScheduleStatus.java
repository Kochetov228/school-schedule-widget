package com.schoolschedule.app;

import java.time.Duration;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;

/**
 * Считает, что происходит прямо сейчас:
 * идёт урок, следующий урок или уроков больше нет.
 */
public class ScheduleStatus {
    public static final int TYPE_NONE = 0;
    public static final int TYPE_CURRENT = 1;
    public static final int TYPE_NEXT = 2;

    public int type = TYPE_NONE;
    public Lesson lesson;
    public long millis;      // сколько осталось до конца урока или до начала следующего
    public int dayOffset;    // 0 = сегодня, 1 = завтра ...
    public String dayLabel = "";

    public static ScheduleStatus compute(List<Lesson> all, ZonedDateTime now) {
        for (int offset = 0; offset <= 7; offset++) {
            LocalDate date = now.toLocalDate().plusDays(offset);
            int dayOfWeek = date.getDayOfWeek().getValue();
            List<Lesson> dayLessons = ScheduleStore.forDay(all, dayOfWeek);
            if (dayLessons.isEmpty()) {
                continue;
            }

            for (Lesson lesson : dayLessons) {
                ZonedDateTime midnight = date.atStartOfDay(now.getZone());
                ZonedDateTime start = midnight.plusMinutes(lesson.startMinutes);
                ZonedDateTime end = midnight.plusMinutes(lesson.endMinutes);

                if (offset == 0 && !now.isBefore(start) && now.isBefore(end)) {
                    ScheduleStatus status = new ScheduleStatus();
                    status.type = TYPE_CURRENT;
                    status.lesson = lesson;
                    status.millis = Math.max(0, Duration.between(now, end).toMillis());
                    status.dayOffset = 0;
                    status.dayLabel = "Сегодня";
                    return status;
                }

                if (now.isBefore(start)) {
                    ScheduleStatus status = new ScheduleStatus();
                    status.type = TYPE_NEXT;
                    status.lesson = lesson;
                    status.millis = Math.max(0, Duration.between(now, start).toMillis());
                    status.dayOffset = offset;
                    status.dayLabel = dayLabel(offset, dayOfWeek);
                    return status;
                }
            }
        }
        return new ScheduleStatus();
    }

    public static String dayLabel(int offset, int dayOfWeek) {
        if (offset == 0) {
            return "Сегодня";
        }
        if (offset == 1) {
            return "Завтра";
        }
        String[] names = {"", "Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс"};
        if (dayOfWeek >= 1 && dayOfWeek <= 7) {
            return names[dayOfWeek];
        }
        return "";
    }

    public static String formatDuration(long minutes) {
        if (minutes < 1) {
            return "меньше минуты";
        }
        long days = minutes / (60 * 24);
        long hours = (minutes % (60 * 24)) / 60;
        long mins = minutes % 60;

        if (days > 0) {
            return hours > 0 ? days + " дн " + hours + " ч" : days + " дн";
        }
        if (hours > 0) {
            return mins > 0 ? hours + " ч " + mins + " мин" : hours + " ч";
        }
        return mins + " мин";
    }
}
