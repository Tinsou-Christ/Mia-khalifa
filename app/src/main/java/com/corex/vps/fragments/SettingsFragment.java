package com.corex.vps.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.corex.vps.database.AppDatabase;
import com.corex.vps.database.ServerProfile;
import com.corex.vps.databinding.FragmentSettingsBinding;
import com.corex.vps.ssh.SshManager;
import com.corex.vps.ssh.SshSession;
import com.corex.vps.utils.ThemeManager;

public class SettingsFragment extends Fragment {
    private FragmentSettingsBinding binding;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);

        String[] themes = {"System Default", "Light", "Dark", "AMOLED"};
        binding.spinnerTheme.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, themes));
        binding.spinnerTheme.setSelection(ThemeManager.getMode(requireContext()));

        binding.spinnerTheme.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(android.widget.AdapterView<?> parent, View view, int pos, long id) {
                ThemeManager.setMode(requireContext(), pos);
            }
            @Override public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });

        binding.btnSaveServer.setOnClickListener(v2 -> {
            String name = binding.etServerName.getText().toString().trim();
            String host = binding.etServerHost.getText().toString().trim();
            String portStr = binding.etServerPort.getText().toString().trim();
            String user = binding.etServerUser.getText().toString().trim();
            if (host.isEmpty() || user.isEmpty()) {
                Toast.makeText(requireContext(), "Host and username required", Toast.LENGTH_SHORT).show();
                return;
            }
            int port = portStr.isEmpty() ? 22 : Integer.parseInt(portStr);
            ServerProfile profile = new ServerProfile();
            profile.name = name.isEmpty() ? host : name;
            profile.host = host;
            profile.port = port;
            profile.username = user;
            new Thread(() -> AppDatabase.get(requireContext()).serverDao().insert(profile)).start();
            Toast.makeText(requireContext(), "Server saved", Toast.LENGTH_SHORT).show();
        });

        binding.btnTestConnection.setOnClickListener(v2 -> {
            String host = binding.etServerHost.getText().toString().trim();
            String user = binding.etServerUser.getText().toString().trim();
            String pass = binding.etServerPassword.getText().toString().trim();
            if (host.isEmpty() || user.isEmpty()) {
                Toast.makeText(requireContext(), "Host and username required", Toast.LENGTH_SHORT).show();
                return;
            }
            new Thread(() -> {
                SshManager ssh = new SshManager();
                try {
                    ssh.connect(new SshSession(host, 22, user, pass, null));
                    ssh.exec("echo ok");
                    requireActivity().runOnUiThread(() ->
                        Toast.makeText(requireContext(), "Connection successful!", Toast.LENGTH_SHORT).show());
                } catch (Exception e) {
                    requireActivity().runOnUiThread(() ->
                        Toast.makeText(requireContext(), "Failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
                } finally {
                    ssh.disconnect();
                }
            }).start();
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
