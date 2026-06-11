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
import com.corex.vps.adapters.FileAdapter;
import com.corex.vps.database.AppDatabase;
import com.corex.vps.database.ServerProfile;
import com.corex.vps.databinding.FragmentFileManagerBinding;
import com.corex.vps.models.FileItem;
import com.corex.vps.ssh.SftpManager;
import com.corex.vps.ssh.SshManager;
import com.corex.vps.ssh.SshSession;
import java.util.ArrayList;
import java.util.List;

public class FileManagerFragment extends Fragment implements FileAdapter.OnFileClickListener {
    private FragmentFileManagerBinding binding;
    private SshManager ssh;
    private SftpManager sftp;
    private FileAdapter adapter;
    private String currentPath = "/";

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentFileManagerBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        ssh = new SshManager();
        sftp = new SftpManager(ssh);
        adapter = new FileAdapter(new ArrayList<>(), this);
        binding.recyclerFiles.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerFiles.setAdapter(adapter);
        binding.tvPath.setText(currentPath);
        AppDatabase.get(requireContext()).serverDao().getAll().observe(getViewLifecycleOwner(), profiles -> {
            if (profiles != null && !profiles.isEmpty() && !ssh.isConnected()) {
                connectAndLoad(profiles.get(0));
            }
        });
    }

    private void connectAndLoad(ServerProfile profile) {
        new Thread(() -> {
            try {
                ssh.connect(new SshSession(profile.host, profile.port, profile.username, null, null));
                loadPath(currentPath);
            } catch (Exception e) {
                requireActivity().runOnUiThread(() ->
                    Toast.makeText(requireContext(), "Connection failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void loadPath(String path) {
        new Thread(() -> {
            try {
                List<FileItem> items = sftp.list(path);
                currentPath = path;
                requireActivity().runOnUiThread(() -> {
                    binding.tvPath.setText(currentPath);
                    adapter.update(items);
                });
            } catch (Exception e) {
                requireActivity().runOnUiThread(() ->
                    Toast.makeText(requireContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    @Override
    public void onFileClick(FileItem item) {
        if (item.directory) {
            loadPath(item.fullPath());
        } else {
            Toast.makeText(requireContext(), "Selected: " + item.name, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (ssh != null) ssh.disconnect();
        binding = null;
    }
}
