package com.corex.vps.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.corex.vps.models.SystemStats;
import com.corex.vps.repository.MonitoringRepository;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DashboardViewModel extends ViewModel {
    private final MutableLiveData<SystemStats> stats = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    public LiveData<SystemStats> getStats() { return stats; }
    public LiveData<String> getError() { return error; }

    public void refresh(MonitoringRepository repo) {
        io.execute(() -> {
            try { stats.postValue(repo.fetchStats()); }
            catch (Exception e) { error.postValue(e.getMessage()); }
        });
    }

    @Override protected void onCleared() { io.shutdownNow(); }
}