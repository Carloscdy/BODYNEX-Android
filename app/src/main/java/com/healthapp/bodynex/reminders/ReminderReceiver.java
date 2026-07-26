package com.healthapp.bodynex.reminders;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.healthapp.bodynex.R;
import com.healthapp.bodynex.activities.ReminderActivity;

public class ReminderReceiver extends BroadcastReceiver {

    private static final String CHANNEL_NOTIF = "bodynex_reminders";
    private static final String CHANNEL_ALARM = "bodynex_alarms";

    @Override
    public void onReceive(Context ctx, Intent intent) {
        int id = intent.getIntExtra("id", 0);
        String type = intent.getStringExtra("type");
        String title = intent.getStringExtra("title");
        String message = intent.getStringExtra("message");
        boolean isAlarm = intent.getBooleanExtra("isAlarm", false);

        createChannels(ctx);
        show(ctx, id, type, title, message, isAlarm);

        // Reschedule next occurrence (one-shot alarms don't repeat)
        // Rebuild a minimal model from extras to reschedule:
        com.healthapp.bodynex.models.ReminderModel r = new com.healthapp.bodynex.models.ReminderModel();
        r.setId((long) id);
        r.setType(type);
        r.setEnabled(true);
        r.setIntervalHours(intent.getIntExtra("intervalHours", 1));
        r.setHour(intent.getIntExtra("hour", 8));
        r.setMinute(intent.getIntExtra("minute", 0));
        ReminderScheduler.schedule(ctx, r);
    }

    private void show(Context ctx, int id, String type, String title, String message, boolean isAlarm) {
        Intent open = new Intent(ctx, ReminderActivity.class);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) flags |= PendingIntent.FLAG_IMMUTABLE;
        PendingIntent pi = PendingIntent.getActivity(ctx, id, open, flags);

        NotificationCompat.Builder b = new NotificationCompat.Builder(ctx,
                isAlarm ? CHANNEL_ALARM : CHANNEL_NOTIF)
                .setSmallIcon(iconFor(type))
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setAutoCancel(true)
                .setContentIntent(pi)
                .setPriority(isAlarm ? NotificationCompat.PRIORITY_HIGH : NotificationCompat.PRIORITY_DEFAULT);

        if (isAlarm) {
            // Heads-up banner (top), rings + vibrates, but NOT full-screen
            b.setCategory(NotificationCompat.CATEGORY_ALARM);
            b.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM));
            b.setVibrate(new long[]{0, 700, 400, 700});
            // no setFullScreenIntent -> stays as a top heads-up, not full screen
        }

        NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        nm.notify(id, b.build());
    }

    private int iconFor(String type) {
        switch (type == null ? "" : type) {
            case "WATER": return R.drawable.drinkwater;
            case "MEDICINE": return R.drawable.ic_medicine;
            case "WALK": return R.drawable.footstep;
            case "SCREEN_BREAK": return R.drawable.ic_clock;
            case "SLEEP": return R.drawable.ic_moon;
            default: return android.R.drawable.ic_popup_reminder;
        }
    }

    private void createChannels(Context ctx) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);

            NotificationChannel notif = new NotificationChannel(
                    CHANNEL_NOTIF, "Reminders", NotificationManager.IMPORTANCE_DEFAULT);
            notif.setDescription("Health reminders");
            nm.createNotificationChannel(notif);

            NotificationChannel alarm = new NotificationChannel(
                    CHANNEL_ALARM, "Medicine Alarms", NotificationManager.IMPORTANCE_HIGH);
            Uri sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
            alarm.setSound(sound, null);
            alarm.enableVibration(true);
            alarm.setDescription("Important medicine alarms");
            nm.createNotificationChannel(alarm);
        }
    }
}