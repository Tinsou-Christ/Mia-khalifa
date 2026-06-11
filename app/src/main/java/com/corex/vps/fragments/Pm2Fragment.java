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
import com.corex.vps.adapters.Pm2Adapter;
import com.corex.vps.database.AppDatabase;
import com.corex.vps.database.ServerProfile;
import com.corex.vps.databinding.FragmentPm2Binding;
import com.corex.vps.models.Pm2Process;
import com.corex.vps.ssh.SshManager;
import com.corex.vps.ssh.SshSession;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.util.ArrayList;
import java.util.List;

public class Pm2Fragment extends Fragment {
    private FragmentPm2Binding binding;
    private SshManager ssh;
    private Pm2Adapter adapter;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPm2Binding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        ssh = new SshManager();
        adapter = new Pm2Adapter(new ArrayList<>());
        binding.recyclerPm2.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerPm2.setAdapter(adapter);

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
                String json = ssh.exec("pm2 jlist 2>/dev/null || echo '[]'");
                List<Pm2Process> list = new Gson().fromJson(json, new TypeToken<List<Pm2Process>>(){}.getType());
                if (list == null) list = new ArrayList<>();
                requireActivity().runOnUiThread(() -> {
                    adapter.update(list);
                    binding.swipeRefresh.setRefreshing(false);
                });
            } catch (Exception e) {
                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(requireContext(), "PM2 error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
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
