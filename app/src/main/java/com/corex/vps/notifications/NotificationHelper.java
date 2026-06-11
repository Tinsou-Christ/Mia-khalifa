package com.corex.vps.notifications;

import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;
import com.corex.vps.utils.Constants;

public class NotificationHelper {
    public static void createChannels(Application app) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel(
                    Constants.CH_ALERTS, "Server Alerts",
                    NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription("CPU / RAM / Disk threshold alerts");
            NotificationManager nm = app.getSystemService(NotificationManager.class);
            if (nm != null) nm.createNotificationChannel(ch);
        }
    }
}
