package ru.motivatsiya.app;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

public class MotivationAlarmReceiver extends BroadcastReceiver {
    private static final String CHANNEL_ID = "daily_motivation";

    @Override
    public void onReceive(Context context, Intent intent) {
        android.content.SharedPreferences prefs =
                context.getSharedPreferences(MainActivity.PREFS, Context.MODE_PRIVATE);
        if (!prefs.getBoolean(MainActivity.KEY_ENABLED, false)) return;

        String previous = prefs.getString(MainActivity.KEY_LAST, "");
        String quote = QuoteBank.randomDifferent(previous);
        prefs.edit().putString(MainActivity.KEY_LAST, quote).apply();

        NotificationManager manager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "Ежедневная мотивация",
                    NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Ежедневные мотивационные фразы");
            channel.enableVibration(true);
            manager.createNotificationChannel(channel);
        }

        if (Build.VERSION.SDK_INT >= 33 &&
                context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
            AlarmScheduler.schedule(context);
            return;
        }

        Intent open = new Intent(context, MainActivity.class);
        open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent content = PendingIntent.getActivity(
                context, 2001, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Notification.Builder builder = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? new Notification.Builder(context, CHANNEL_ID)
                : new Notification.Builder(context);

        Notification notification = builder
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("✦ ТВОЯ МОТИВАЦИЯ")
                .setContentText(quote)
                .setStyle(new Notification.BigTextStyle()
                        .bigText("«" + quote + "»\n\nТы справишься. Сделай сегодня ещё один шаг к своей цели."))
                .setSubText("Время действовать")
                .setCategory(Notification.CATEGORY_ALARM)
                .setPriority(Notification.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(content)
                .addAction(android.R.drawable.ic_menu_view, "Открыть приложение", content)
                .build();

        manager.notify(3001, notification);
        AlarmScheduler.schedule(context);
    }
}
