package com.corex.vps.fragments;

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
import com.corex.vps.databinding.FragmentLogsBinding;
import com.corex.vps.ssh.SshManager;
import com.corex.vps.ssh.SshSession;
import java.util.List;

public class LogsFragment extends Fragment {
    private FragmentLogsBinding binding;
    private SshManager ssh;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentLogsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        ssh = new SshManager();

        AppDatabase.get(requireContext()).serverDao().getAll().observe(getViewLifecycleOwner(), profiles -> {
            if (profiles != null && !profiles.isEmpty() && !ssh.isConnected()) {
                new Thread(() -> {
                    try {
                        ServerProfile p = profiles.get(0);
                        ssh.connect(new SshSession(p.host, p.port, p.username, null, null));
                        loadLogs("syslog");
                    } catch (Exception e) {
                        requireActivity().runOnUiThread(() ->
                            Toast.makeText(requireContext(), "Connection failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
                    }
                }).start();
            }
        });

        binding.btnSyslog.setOnClickListener(v2 -> loadLogs("syslog"));
        binding.btnAuth.setOnClickListener(v2 -> loadLogs("auth"));
        binding.btnCustom.setOnClickListener(v2 -> {
            String path = binding.etLogPath.getText().toString().trim();
            if (!path.isEmpty()) loadLogs("custom:" + path);
        });
    }

    private void loadLogs(String type) {
        new Thread(() -> {
            try {
                String cmd;
                switch (type) {
                    case "syslog": cmd = "tail -100 /var/log/syslog 2>/dev/null || journalctl -n 100 --no-pager"; break;
                    case "auth": cmd = "tail -100 /var/log/auth.log 2>/dev/null || journalctl -u sshd -n 100 --no-pager"; break;
                    default:
                        String path = type.replace("custom:", "");
                        cmd = "tail -100 " + path;
                        break;
                }
                String result = ssh.exec(cmd);
                requireActivity().runOnUiThread(() -> {
                    binding.tvLogContent.setText(result);
                    binding.scrollLogs.post(() -> binding.scrollLogs.fullScroll(View.FOCUS_DOWN));
                });
            } catch (Exception e) {
                requireActivity().runOnUiThread(() ->
                    Toast.makeText(requireContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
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
