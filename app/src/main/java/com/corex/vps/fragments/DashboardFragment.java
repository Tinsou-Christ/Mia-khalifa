package com.corex.vps.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.corex.vps.database.AppDatabase;
import com.corex.vps.database.ServerProfile;
import com.corex.vps.databinding.FragmentDashboardBinding;
import com.corex.vps.repository.MonitoringRepository;
import com.corex.vps.ssh.SshManager;
import com.corex.vps.ssh.SshSession;
import com.corex.vps.viewmodel.DashboardViewModel;
import java.util.List;

public class DashboardFragment extends Fragment {
    private FragmentDashboardBinding binding;
    private SshManager ssh;
    private MonitoringRepository repo;
    private DashboardViewModel vm;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        ssh = new SshManager();
        repo = new MonitoringRepository(ssh);
        vm = new ViewModelProvider(this).get(DashboardViewModel.class);

        connectAndRefresh();

        vm.getStats().observe(getViewLifecycleOwner(), stats -> {
            if (stats == null) return;
            binding.tvHostname.setText(stats.hostname != null ? stats.hostname : "—");
            binding.tvIp.setText(stats.ip != null ? stats.ip : "—");
            binding.tvOs.setText(stats.os != null ? stats.os : "—");
            binding.tvKernel.setText(stats.kernel != null ? stats.kernel : "—");
            binding.tvUptime.setText(stats.uptime != null ? stats.uptime : "—");
            binding.tvCpu.setText(String.format("%.1f%%", stats.cpuPercent));
            binding.progressCpu.setProgress((int) stats.cpuPercent);
            binding.tvRam.setText(String.format("%.1f%%", stats.ramPercent));
            binding.progressRam.setProgress((int) stats.ramPercent);
            binding.tvDisk.setText(String.format("%.0f%%", stats.diskPercent));
            binding.progressDisk.setProgress((int) stats.diskPercent);
            binding.tvLoad.setText(stats.loadAvg != null ? stats.loadAvg : "—");
            binding.swipeRefresh.setRefreshing(false);
        });

        vm.getError().observe(getViewLifecycleOwner(), err -> {
            if (err != null) {
                Toast.makeText(requireContext(), err, Toast.LENGTH_LONG).show();
                binding.swipeRefresh.setRefreshing(false);
            }
        });

        binding.swipeRefresh.setOnRefreshListener(() -> vm.refresh(repo));
    }

    private void connectAndRefresh() {
        binding.swipeRefresh.setRefreshing(true);
        new Thread(() -> {
            try {
                List<ServerProfile> profiles = AppDatabase.get(requireContext()).serverDao().getAll().getValue();
                if (profiles != null && !profiles.isEmpty()) {
                    ServerProfile p = profiles.get(0);
                    ssh.connect(new SshSession(p.host, p.port, p.username, null, null));
                    vm.refresh(repo);
                } else {
                    requireActivity().runOnUiThread(() -> {
                        Toast.makeText(requireContext(), "No server configured", Toast.LENGTH_SHORT).show();
                        binding.swipeRefresh.setRefreshing(false);
                    });
                }
            } catch (Exception e) {
                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(requireContext(), "Connection failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    binding.swipeRefresh.setRefreshing(false);
                });
            }
        }).start();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (ssh != null) ssh.disconnect();
        binding = null;
    }
}
