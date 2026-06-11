package com.corex.vps.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.corex.vps.database.AppDatabase;
import com.corex.vps.database.ServerProfile;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ServerViewModel extends AndroidViewModel {
    private final AppDatabase db;
    private final LiveData<List<ServerProfile>> servers;
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    public ServerViewModel(@NonNull Application app) {
        super(app);
        db = AppDatabase.get(app);
        servers = db.serverDao().getAll();
    }

    public LiveData<List<ServerProfile>> getServers() { return servers; }

    public void insert(ServerProfile profile) {
        io.execute(() -> db.serverDao().insert(profile));
    }

    public void delete(ServerProfile profile) {
        io.execute(() -> db.serverDao().delete(profile));
    }

    @Override
    protected void onCleared() { io.shutdownNow(); }
}
