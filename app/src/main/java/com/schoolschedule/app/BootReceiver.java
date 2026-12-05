package com.schoolschedule.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * После перезагрузки телефона виджет нужно перерисовать,
 * а напоминания — заново поставить.
 */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        WidgetUpdater.updateAll(context);
        NotificationScheduler.scheduleAll(context);
    }
}
