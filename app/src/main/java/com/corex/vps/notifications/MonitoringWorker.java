package com.corex.vps.notifications;

import android.app.NotificationManager;
import android.content.Context;
import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.work.CoroutineWorker;
import androidx.work.WorkerParameters;
import com.corex.vps.R;
import com.corex.vps.database.AppDatabase;
import com.corex.vps.database.ServerProfile;
import com.corex.vps.models.SystemStats;
import com.corex.vps.repository.MonitoringRepository;
import com.corex.vps.ssh.SshManager;
import com.corex.vps.ssh.SshSession;
import com.corex.vps.utils.Constants;

public class MonitoringWorker extends CoroutineWorker {
    public MonitoringWorker(@NonNull Context ctx, @NonNull WorkerParameters params) {
        super(ctx, params);
    }

    @NonNull
    @Override
    public androidx.work.ListenableWorker.Result doWork() {
        try {
            java.util.List<ServerProfile> profiles =
                    AppDatabase.get(getApplicationContext()).serverDao().getAll().getValue();
            if (profiles == null || profiles.isEmpty()) return Result.success();

            ServerProfile p = profiles.get(0);
            SshManager ssh = new SshManager();
            try {
                ssh.connect(new SshSession(p.host, p.port, p.username, null, null));
                MonitoringRepository repo = new MonitoringRepository(ssh);
                SystemStats stats = repo.fetchStats();

                if (stats.cpuPercent > 90) notify("High CPU", "CPU at " + (int) stats.cpuPercent + "%");
                if (stats.ramPercent > 90) notify("High RAM", "RAM at " + (int) stats.ramPercent + "%");
                if (stats.diskPercent > 90) notify("High Disk", "Disk at " + (int) stats.diskPercent + "%");
            } finally {
                ssh.disconnect();
            }
            return androidx.work.ListenableWorker.Result.success();
        } catch (Exception e) {
            return androidx.work.ListenableWorker.Result.success();
        }
    }

    private void notify(String title, String body) {
        NotificationCompat.Builder b = new NotificationCompat.Builder(getApplicationContext(), Constants.CH_ALERTS)
                .setSmallIcon(R.drawable.ic_bell)
                .setContentTitle(title)
                .setContentText(body)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);
        NotificationManager nm = (NotificationManager) getApplicationContext().getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) nm.notify((int) System.currentTimeMillis(), b.build());
    }
}
