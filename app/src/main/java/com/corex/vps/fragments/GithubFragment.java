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
import com.corex.vps.databinding.FragmentGithubBinding;
import com.corex.vps.ssh.SshManager;
import com.corex.vps.ssh.SshSession;
import java.util.List;

public class GithubFragment extends Fragment {
    private FragmentGithubBinding binding;
    private SshManager ssh;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentGithubBinding.inflate(inflater, container, false);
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
                    } catch (Exception e) {
                        requireActivity().runOnUiThread(() ->
                            Toast.makeText(requireContext(), "Connection failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
                    }
                }).start();
            }
        });

        binding.btnPull.setOnClickListener(v2 -> runGit("git pull"));
        binding.btnPush.setOnClickListener(v2 -> runGit("git push"));
        binding.btnStatus.setOnClickListener(v2 -> runGit("git status"));
        binding.btnClone.setOnClickListener(v2 -> {
            String repo = binding.etRepoUrl.getText().toString().trim();
            if (repo.isEmpty()) {
                Toast.makeText(requireContext(), "Enter repo URL", Toast.LENGTH_SHORT).show();
                return;
            }
            runGit("git clone " + repo);
        });
    }

    private void runGit(String cmd) {
        new Thread(() -> {
            try {
                String result = ssh.exec(cmd);
                requireActivity().runOnUiThread(() -> binding.tvOutput.setText(result));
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
