package com.corex.vps.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import com.corex.vps.databinding.FragmentNotificationsBinding;
import com.corex.vps.notifications.MonitoringWorker;
import java.util.concurrent.TimeUnit;

public class NotificationsFragment extends Fragment {
    private FragmentNotificationsBinding binding;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentNotificationsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);

        binding.btnEnableMonitoring.setOnClickListener(v2 -> {
            PeriodicWorkRequest work = new PeriodicWorkRequest.Builder(
                    MonitoringWorker.class, 15, TimeUnit.MINUTES).build();
            WorkManager.getInstance(requireContext())
                    .enqueueUniquePeriodicWork("corex_monitor",
                            ExistingPeriodicWorkPolicy.UPDATE, work);
            binding.tvStatus.setText("Monitoring enabled (every 15 min)");
        });

        binding.btnDisableMonitoring.setOnClickListener(v2 -> {
            WorkManager.getInstance(requireContext()).cancelUniqueWork("corex_monitor");
            binding.tvStatus.setText("Monitoring disabled");
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
