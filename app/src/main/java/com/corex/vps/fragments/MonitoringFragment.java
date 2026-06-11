package com.corex.vps.fragments;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.corex.vps.database.AppDatabase;
import com.corex.vps.database.ServerProfile;
import com.corex.vps.databinding.FragmentMonitoringBinding;
import com.corex.vps.models.SystemStats;
import com.corex.vps.repository.MonitoringRepository;
import com.corex.vps.ssh.SshManager;
import com.corex.vps.database.ServerProfile;
import com.corex.vps.ssh.SshSession;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class MonitoringFragment extends Fragment {
    private FragmentMonitoringBinding binding;
    private SshManager ssh;
    private MonitoringRepository repo;
    private Timer timer;
    private int xIndex = 0;
    private LineDataSet cpuSet, ramSet, diskSet;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMonitoringBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        ssh = new SshManager();
        repo = new MonitoringRepository(ssh);

        setupChart();
        AppDatabase.get(requireContext()).serverDao().getAll().observe(getViewLifecycleOwner(), profiles -> {
            if (profiles != null && !profiles.isEmpty() && !ssh.isConnected()) {
                connectAndStart(profiles.get(0));
            }
        });
    }

    private void setupChart() {
        binding.chart.getDescription().setEnabled(false);
        binding.chart.setTouchEnabled(true);
        binding.chart.setDragEnabled(true);
        binding.chart.setScaleEnabled(true);
        binding.chart.getAxisRight().setEnabled(false);
        YAxis left = binding.chart.getAxisLeft();
        left.setAxisMinimum(0f);
        left.setAxisMaximum(100f);

        cpuSet = new LineDataSet(new ArrayList<>(), "CPU %");
        cpuSet.setColor(Color.parseColor("#6C5CE7"));
        cpuSet.setCircleColor(Color.parseColor("#6C5CE7"));
        cpuSet.setLineWidth(2f);
        cpuSet.setDrawCircles(false);
        cpuSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);

        ramSet = new LineDataSet(new ArrayList<>(), "RAM %");
        ramSet.setColor(Color.parseColor("#00D2D3"));
        ramSet.setCircleColor(Color.parseColor("#00D2D3"));
        ramSet.setLineWidth(2f);
        ramSet.setDrawCircles(false);
        ramSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);

        diskSet = new LineDataSet(new ArrayList<>(), "Disk %");
        diskSet.setColor(Color.parseColor("#fc5c65"));
        diskSet.setCircleColor(Color.parseColor("#fc5c65"));
        diskSet.setLineWidth(2f);
        diskSet.setDrawCircles(false);
        diskSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);

        binding.chart.setData(new LineData(cpuSet, ramSet, diskSet));
    }

    private void connectAndStart(ServerProfile profile) {
        new Thread(() -> {
            try {
                ssh.connect(new SshSession(profile.host, profile.port, profile.username, null, null));
                startMonitoring();
            } catch (Exception e) {
                requireActivity().runOnUiThread(() ->
                    Toast.makeText(requireContext(), "Connection failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void startMonitoring() {
        timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override public void run() {
                try {
                    SystemStats stats = repo.fetchStats();
                    requireActivity().runOnUiThread(() -> {
                        Entry cpuEntry = new Entry(xIndex, (float) stats.cpuPercent);
                        Entry ramEntry = new Entry(xIndex, (float) stats.ramPercent);
                        Entry diskEntry = new Entry(xIndex, (float) stats.diskPercent);
                        cpuSet.addEntry(cpuEntry);
                        ramSet.addEntry(ramEntry);
                        diskSet.addEntry(diskEntry);
                        xIndex++;
                        binding.chart.getData().notifyDataChanged();
                        binding.chart.notifyDataSetChanged();
                        binding.chart.invalidate();
                    });
                } catch (Exception ignored) {}
            }
        }, 0, 5000);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (timer != null) timer.cancel();
        if (ssh != null) ssh.disconnect();
        binding = null;
    }
}
