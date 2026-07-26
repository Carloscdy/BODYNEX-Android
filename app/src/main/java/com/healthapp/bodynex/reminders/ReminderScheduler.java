package com.healthapp.bodynex.reminders;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import com.healthapp.bodynex.models.ReminderModel;

import java.util.Calendar;
import java.util.List;

public class ReminderScheduler {

    public static void reschedule(Context ctx, List<ReminderModel> reminders, boolean masterEnabled) {
        for (ReminderModel r : reminders) {
            if (masterEnabled && r.isEnabled()) schedule(ctx, r);
            else cancel(ctx, r);
        }
    }

    public static void schedule(Context ctx, ReminderModel r) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        PendingIntent pi = buildPendingIntent(ctx, r);

        long triggerAt;
        if (r.isInterval()) {
            int hrs = r.getIntervalHours() == null ? 1 : r.getIntervalHours();
            triggerAt = System.currentTimeMillis() + hrs * 60L * 60L * 1000L;
        } else {
            Calendar c = Calendar.getInstance();
            c.set(Calendar.HOUR_OF_DAY, r.getHour() == null ? 8 : r.getHour());
            c.set(Calendar.MINUTE, r.getMinute() == null ? 0 : r.getMinute());
            c.set(Calendar.SECOND, 0);
            if (c.getTimeInMillis() <= System.currentTimeMillis()) c.add(Calendar.DAY_OF_YEAR, 1);
            triggerAt = c.getTimeInMillis();
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
                am.set(AlarmManager.RTC_WAKEUP, triggerAt, pi);
            } else {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi);
            }
        } catch (SecurityException e) {
            am.set(AlarmManager.RTC_WAKEUP, triggerAt, pi);
        }
    }

    // Fires ~5 seconds from now — for testing/demo
    public static void scheduleTestIn5Seconds(Context ctx, ReminderModel r) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        PendingIntent pi = buildPendingIntent(ctx, r);
        long triggerAt = System.currentTimeMillis() + 5000;
        try {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi);
        } catch (SecurityException e) {
            am.set(AlarmManager.RTC_WAKEUP, triggerAt, pi);
        }
    }

    public static void cancel(Context ctx, ReminderModel r) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        am.cancel(buildPendingIntent(ctx, r));
    }

    private static PendingIntent buildPendingIntent(Context ctx, ReminderModel r) {
        Intent i = new Intent(ctx, ReminderReceiver.class);
        int id = r.getId() == null ? 0 : r.getId().intValue();
        i.putExtra("id", id);
        i.putExtra("type", r.getType());
        i.putExtra("title", r.title());
        i.putExtra("message", r.message());
        i.putExtra("isAlarm", r.isAlarm());
        i.putExtra("isInterval", r.isInterval());
        i.putExtra("intervalHours", r.getIntervalHours() == null ? 1 : r.getIntervalHours());
        i.putExtra("hour", r.getHour() == null ? 8 : r.getHour());
        i.putExtra("minute", r.getMinute() == null ? 0 : r.getMinute());

        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) flags |= PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getBroadcast(ctx, id, i, flags);
    }
}