package com.schoolschedule.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;

/**
 * Ставит будильник на ближайшую границу урока (начало или конец),
 * чтобы виджет переключился вовремя.
 */
public class WidgetAlarmScheduler {
    private static final int REQUEST_CODE = 41;

    public static void scheduleNext(Context context) {
        ZonedDateTime now = ZonedDateTime.now();
        ZonedDateTime nextBoundary = null;

        List<Lesson> all = ScheduleStore.load(context);
        for (int offset = 0; offset <= 7 && nextBoundary == null; offset++) {
            LocalDate date = now.toLocalDate().plusDays(offset);
            int dayOfWeek = date.getDayOfWeek().getValue();
            for (Lesson lesson : ScheduleStore.forDay(all, dayOfWeek)) {
                ZonedDateTime midnight = date.atStartOfDay(now.getZone());
                ZonedDateTime start = midnight.plusMinutes(lesson.startMinutes);
                ZonedDateTime end = midnight.plusMinutes(lesson.endMinutes);

                if (start.isAfter(now)) {
                    nextBoundary = start;
                    break;
                }
                if (end.isAfter(now)) {
                    nextBoundary = end;
                    break;
                }
            }
        }

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) {
            return;
        }

        Intent intent = new Intent(context, ScheduleWidgetProvider.class)
                .setAction(ScheduleWidgetProvider.ACTION_REFRESH);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        if (nextBoundary == null) {
            alarmManager.cancel(pendingIntent);
            return;
        }

        long triggerAt = nextBoundary.toInstant().toEpochMilli();
        if (triggerAt <= System.currentTimeMillis() + 30_000L) {
            triggerAt = System.currentTimeMillis() + 30_000L;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent);
        } else {
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent);
        }
    }
}
