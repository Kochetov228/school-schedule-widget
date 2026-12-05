package com.schoolschedule.app;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.SystemClock;
import android.view.View;
import android.widget.RemoteViews;

import java.time.ZonedDateTime;
import java.util.List;

public class WidgetUpdater {

    public static void updateAll(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        ComponentName provider = new ComponentName(context, ScheduleWidgetProvider.class);
        int[] ids = manager.getAppWidgetIds(provider);
        for (int id : ids) {
            updateWidget(context, manager, id);
        }
        if (ids.length > 0) {
            WidgetAlarmScheduler.scheduleNext(context);
        }
    }

    public static void updateWidget(Context context, AppWidgetManager manager, int widgetId) {
        List<Lesson> lessons = ScheduleStore.load(context);
        ScheduleStatus status = ScheduleStatus.compute(lessons, ZonedDateTime.now());

        AppTheme.Preset theme = AppTheme.preset(context);
        int accent = AppTheme.accent(context);

        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_schedule);

        String title;
        String subject;
        String timeLine = "";

        if (status.type == ScheduleStatus.TYPE_CURRENT) {
            title = "Сейчас идёт";
            subject = status.lesson.subject;
            timeLine = status.lesson.startText() + "–" + status.lesson.endText();
            if (!status.lesson.room.isEmpty()) {
                timeLine += " · каб. " + status.lesson.room;
            }
        } else if (status.type == ScheduleStatus.TYPE_NEXT) {
            title = "Следующий урок";
            subject = status.lesson.subject;
            String prefix = status.dayOffset == 0 ? "" : status.dayLabel + " · ";
            timeLine = prefix + status.lesson.startText() + "–" + status.lesson.endText();
            if (!status.lesson.room.isEmpty()) {
                timeLine += " · каб. " + status.lesson.room;
            }
        } else {
            title = "Уроков нет";
            subject = "Добавь расписание";
            timeLine = "Открой приложение";
        }

        views.setTextViewText(R.id.widget_title, title);
        views.setTextViewText(R.id.widget_subject, subject);
        views.setTextViewText(R.id.widget_time, timeLine);

        int background = AppTheme.blend(theme.surface, accent, theme.dark ? 0.22f : 0.12f);
        Bitmap bitmap = Bitmap.createBitmap(480, 260, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(background);
        canvas.drawRoundRect(new RectF(0, 0, 480, 260), 32, 32, paint);
        views.setImageViewBitmap(R.id.widget_bg_image, bitmap);

        views.setTextColor(R.id.widget_title, theme.textSecondary);
        views.setTextColor(R.id.widget_subject, theme.textPrimary);
        views.setTextColor(R.id.widget_time, theme.textSecondary);
        views.setTextColor(R.id.widget_countdown_label, theme.textSecondary);
        views.setTextColor(R.id.widget_chronometer, accent);
        views.setTextColor(R.id.widget_countdown_text, accent);
        views.setTextColor(R.id.widget_brand, accent);

        long minutes = status.millis / 60_000L;
        boolean useChronometer = status.type == ScheduleStatus.TYPE_CURRENT
                || (status.type == ScheduleStatus.TYPE_NEXT
                && status.dayOffset == 0
                && status.millis <= 6L * 60L * 60L * 1000L);

        if (useChronometer) {
            views.setViewVisibility(R.id.widget_countdown_row, View.VISIBLE);
            views.setViewVisibility(R.id.widget_countdown_text, View.GONE);
            views.setTextViewText(
                    R.id.widget_countdown_label,
                    status.type == ScheduleStatus.TYPE_CURRENT ? "до конца" : "до урока"
            );
            long base = SystemClock.elapsedRealtime() + status.millis;
            views.setChronometer(R.id.widget_chronometer, base, null, true);
            views.setChronometerCountDown(R.id.widget_chronometer, true);
        } else if (status.type == ScheduleStatus.TYPE_NEXT) {
            views.setViewVisibility(R.id.widget_countdown_row, View.GONE);
            views.setViewVisibility(R.id.widget_countdown_text, View.VISIBLE);
            String text;
            if (status.dayOffset > 0) {
                text = status.dayLabel + " в " + status.lesson.startText();
            } else {
                text = "через " + ScheduleStatus.formatDuration(minutes);
            }
            views.setTextViewText(R.id.widget_countdown_text, text);
        } else {
            views.setViewVisibility(R.id.widget_countdown_row, View.GONE);
            views.setViewVisibility(R.id.widget_countdown_text, View.GONE);
        }

        Intent openIntent = new Intent(context, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                0,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        views.setOnClickPendingIntent(R.id.widget_root, pendingIntent);

        manager.updateAppWidget(widgetId, views);
    }
}
