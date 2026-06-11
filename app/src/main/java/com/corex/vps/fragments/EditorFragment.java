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
import com.corex.vps.databinding.FragmentEditorBinding;
import com.corex.vps.ssh.SftpManager;
import com.corex.vps.ssh.SshManager;
import com.corex.vps.ssh.SshSession;
import java.io.File;
import java.io.FileWriter;
import java.util.List;

public class EditorFragment extends Fragment {
    private FragmentEditorBinding binding;
    private SshManager ssh;
    private SftpManager sftp;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentEditorBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        ssh = new SshManager();
        sftp = new SftpManager(ssh);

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

        binding.btnSave.setOnClickListener(v2 -> {
            String path = binding.etFilePath.getText().toString().trim();
            String content = binding.etEditor.getText().toString();
            if (path.isEmpty()) {
                Toast.makeText(requireContext(), "Enter file path", Toast.LENGTH_SHORT).show();
                return;
            }
            new Thread(() -> {
                try {
                    File tmp = File.createTempFile("corex_edit_", ".tmp", requireContext().getCacheDir());
                    FileWriter fw = new FileWriter(tmp);
                    fw.write(content);
                    fw.close();
                    sftp.upload(tmp.getAbsolutePath(), path);
                    tmp.delete();
                    requireActivity().runOnUiThread(() ->
                        Toast.makeText(requireContext(), "Saved!", Toast.LENGTH_SHORT).show());
                } catch (Exception e) {
                    requireActivity().runOnUiThread(() ->
                        Toast.makeText(requireContext(), "Save failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
                }
            }).start();
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (ssh != null) ssh.disconnect();
        binding = null;
    }
}
