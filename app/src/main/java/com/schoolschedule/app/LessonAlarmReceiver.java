package com.schoolschedule.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class LessonAlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String subject = intent.getStringExtra("subject");
        String time = intent.getStringExtra("time");
        String room = intent.getStringExtra("room");
        if (subject != null && !subject.isEmpty()) {
            NotificationScheduler.show(
                    context,
                    subject,
                    time == null ? "" : time,
                    room == null ? "" : room
            );
        }
    }
}
