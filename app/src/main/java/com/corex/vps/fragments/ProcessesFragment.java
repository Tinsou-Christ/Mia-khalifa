package com.corex.vps.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.corex.vps.adapters.ProcessAdapter;
import com.corex.vps.database.AppDatabase;
import com.corex.vps.database.ServerProfile;
import com.corex.vps.databinding.FragmentProcessesBinding;
import com.corex.vps.models.LinuxProcess;
import com.corex.vps.ssh.SshManager;
import com.corex.vps.ssh.SshSession;
import java.util.ArrayList;
import java.util.List;

public class ProcessesFragment extends Fragment {
    private FragmentProcessesBinding binding;
    private SshManager ssh;
    private ProcessAdapter adapter;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProcessesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        ssh = new SshManager();
        adapter = new ProcessAdapter(new ArrayList<>());
        binding.recyclerProcesses.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerProcesses.setAdapter(adapter);
        binding.swipeRefresh.setOnRefreshListener(this::loadProcesses);
        AppDatabase.get(requireContext()).serverDao().getAll().observe(getViewLifecycleOwner(), profiles -> {
            if (profiles != null && !profiles.isEmpty() && !ssh.isConnected()) {
                connectAndLoad(profiles.get(0));
            }
        });
    }

    private void connectAndLoad(ServerProfile profile) {
        binding.swipeRefresh.setRefreshing(true);
        new Thread(() -> {
            try {
                ssh.connect(new SshSession(profile.host, profile.port, profile.username, null, null));
                loadProcesses();
            } catch (Exception e) {
                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(requireContext(), "Connection failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    binding.swipeRefresh.setRefreshing(false);
                });
            }
        }).start();
    }

    private void loadProcesses() {
        new Thread(() -> {
            try {
                String raw = ssh.exec("ps aux --sort=-%cpu | head -30");
                List<LinuxProcess> list = new ArrayList<>();
                String[] lines = raw.split("\n");
                for (int i = 1; i < lines.length; i++) {
                    String[] parts = lines[i].trim().split("\\s+");
                    if (parts.length >= 11) {
                        LinuxProcess p = new LinuxProcess();
                        p.user = parts[0];
                        try { p.pid = Integer.parseInt(parts[1]); } catch (Exception ignored) {}
                        try { p.cpu = Double.parseDouble(parts[2]); } catch (Exception ignored) {}
                        try { p.mem = Double.parseDouble(parts[3]); } catch (Exception ignored) {}
                        StringBuilder cmd = new StringBuilder();
                        for (int j = 10; j < parts.length; j++) { if (j > 10) cmd.append(" "); cmd.append(parts[j]); }
                        p.command = cmd.toString();
                        list.add(p);
                    }
                }
                requireActivity().runOnUiThread(() -> {
                    adapter.update(list);
                    binding.swipeRefresh.setRefreshing(false);
                });
            } catch (Exception e) {
                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(requireContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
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
