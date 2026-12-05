package com.schoolschedule.app;

import android.Manifest;
import android.app.Activity;
import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;

import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;

public class NotificationScheduler {
    public static final String CHANNEL_ID = "lesson_reminders";
    private static final int MAX_CODES = 800;
    private static final int PERMISSION_REQUEST = 501;

    public static void ensureChannel(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }
        NotificationManager manager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) {
            return;
        }
        if (manager.getNotificationChannel(CHANNEL_ID) == null) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Напоминания об уроках",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Уведомление за 5 минут до начала урока");
            channel.enableVibration(true);
            manager.createNotificationChannel(channel);
        }
    }

    public static boolean hasNotificationPermission(Context context) {
        if (Build.VERSION.SDK_INT < 33) {
            return true;
        }
        return ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED;
    }

    public static void requestNotificationPermission(Activity activity) {
        if (Build.VERSION.SDK_INT >= 33 && !hasNotificationPermission(activity)) {
            ActivityCompat.requestPermissions(
                    activity,
                    new String[]{Manifest.permission.POST_NOTIFICATIONS},
                    PERMISSION_REQUEST
            );
        }
    }

    public static boolean canScheduleExact(Context context) {
        if (Build.VERSION.SDK_INT < 31) {
            return true;
        }
        AlarmManager manager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        return manager != null && manager.canScheduleExactAlarms();
    }

    public static void openExactAlarmSettings(Activity activity) {
        if (Build.VERSION.SDK_INT < 31) {
            return;
        }
        try {
            Intent intent = new Intent(
                    Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                    Uri.parse("package:" + activity.getPackageName())
            );
            activity.startActivity(intent);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void cancelAll(Context context) {
        AlarmManager manager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (manager == null) {
            return;
        }
        for (int code = 0; code < MAX_CODES; code++) {
            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    context,
                    code,
                    new Intent(context, LessonAlarmReceiver.class),
                    PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE
            );
            if (pendingIntent != null) {
                manager.cancel(pendingIntent);
                pendingIntent.cancel();
            }
        }
    }

    public static void scheduleAll(Context context) {
        ensureChannel(context);
        cancelAll(context);

        if (!AppPrefs.remindersEnabled(context) || !hasNotificationPermission(context)) {
            return;
        }

        List<Lesson> lessons = ScheduleStore.load(context);
        if (lessons.isEmpty()) {
            return;
        }

        AlarmManager manager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (manager == null) {
            return;
        }

        boolean exact = canScheduleExact(context);
        ZonedDateTime now = ZonedDateTime.now();

        for (int offset = 0; offset <= 7; offset++) {
            LocalDate date = now.toLocalDate().plusDays(offset);
            int dayOfWeek = date.getDayOfWeek().getValue();
            List<Lesson> dayLessons = ScheduleStore.forDay(lessons, dayOfWeek);

            for (int index = 0; index < dayLessons.size(); index++) {
                Lesson lesson = dayLessons.get(index);
                ZonedDateTime start = date.atStartOfDay(now.getZone())
                        .plusMinutes(lesson.startMinutes);
                ZonedDateTime notifyAt = start.minusMinutes(5);

                if (!notifyAt.isAfter(now.plusSeconds(15))) {
                    continue;
                }

                Intent intent = new Intent(context, LessonAlarmReceiver.class)
                        .putExtra("subject", lesson.subject)
                        .putExtra("time", lesson.startText())
                        .putExtra("room", lesson.room);

                int code = offset * 100 + index;
                PendingIntent pendingIntent = PendingIntent.getBroadcast(
                        context,
                        code,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                );

                long triggerAt = notifyAt.toInstant().toEpochMilli();
                if (exact) {
                    manager.setExactAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent);
                } else {
                    manager.setAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent);
                }
            }
        }
    }

    public static void show(Context context, String subject, String time, String room) {
        if (!hasNotificationPermission(context)) {
            return;
        }

        Intent openIntent = new Intent(context, MainActivity.class);
        PendingIntent contentIntent = PendingIntent.getActivity(
                context,
                0,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        String text = subject + " · " + time;
        if (room != null && !room.isEmpty()) {
            text += " · каб. " + room;
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("Скоро урок · 5 минут")
                .setContentText(text)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(text))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setAutoCancel(true)
                .setContentIntent(contentIntent);

        try {
            NotificationManagerCompat.from(context).notify(
                    (int) (System.currentTimeMillis() % 100000),
                    builder.build()
            );
        } catch (SecurityException e) {
            e.printStackTrace();
        }
    }
}
