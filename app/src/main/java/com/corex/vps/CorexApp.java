package com.corex.vps;

import android.app.Application;
import com.corex.vps.notifications.NotificationHelper;
import com.corex.vps.utils.ThemeManager;

public class CorexApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        ThemeManager.applySavedTheme(this);
        NotificationHelper.createChannels(this);
    }
}