package com.corex.vps.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.corex.vps.database.AppDatabase;
import com.corex.vps.database.ServerProfile;
import com.corex.vps.databinding.FragmentTerminalBinding;
import com.corex.vps.ssh.SshManager;
import com.corex.vps.ssh.SshSession;
import java.util.List;

public class TerminalFragment extends Fragment {
    private FragmentTerminalBinding binding;
    private SshManager ssh;
    private final StringBuilder output = new StringBuilder();

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentTerminalBinding.inflate(inflater, container, false);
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
                        appendOutput("Connected to " + p.host + "\n$ ");
                    } catch (Exception e) {
                        requireActivity().runOnUiThread(() ->
                            Toast.makeText(requireContext(), "Connection failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
                    }
                }).start();
            }
        });

        binding.btnSend.setOnClickListener(v2 -> executeCommand());
        binding.etCommand.setOnEditorActionListener((tv, actionId, ev) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                executeCommand();
                return true;
            }
            return false;
        });
    }

    private void executeCommand() {
        String cmd = binding.etCommand.getText().toString().trim();
        if (cmd.isEmpty()) return;
        binding.etCommand.setText("");
        appendOutput(cmd + "\n");
        new Thread(() -> {
            try {
                String result = ssh.exec(cmd);
                appendOutput(result + "\n$ ");
            } catch (Exception e) {
                appendOutput("Error: " + e.getMessage() + "\n$ ");
            }
        }).start();
    }

    private void appendOutput(String text) {
        requireActivity().runOnUiThread(() -> {
            output.append(text);
            binding.tvOutput.setText(output.toString());
            binding.scrollTerminal.post(() -> binding.scrollTerminal.fullScroll(View.FOCUS_DOWN));
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (ssh != null) ssh.disconnect();
        binding = null;
    }
}
