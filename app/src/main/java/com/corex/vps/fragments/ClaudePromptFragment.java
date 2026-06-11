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
import com.corex.vps.adapters.PromptAdapter;
import com.corex.vps.database.AppDatabase;
import com.corex.vps.database.PromptEntity;
import com.corex.vps.databinding.FragmentClaudePromptBinding;
import java.util.ArrayList;
import java.util.UUID;

public class ClaudePromptFragment extends Fragment {
    private FragmentClaudePromptBinding binding;
    private PromptAdapter adapter;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentClaudePromptBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        adapter = new PromptAdapter(new ArrayList<>());
        binding.recyclerPrompts.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerPrompts.setAdapter(adapter);

        AppDatabase.get(requireContext()).promptDao().getAll().observe(getViewLifecycleOwner(), list -> {
            if (list != null) adapter.update(list);
        });

        binding.btnSave.setOnClickListener(v2 -> {
            String title = binding.etTitle.getText().toString().trim();
            String body = binding.etBody.getText().toString().trim();
            if (title.isEmpty() || body.isEmpty()) {
                Toast.makeText(requireContext(), "Title and body required", Toast.LENGTH_SHORT).show();
                return;
            }
            PromptEntity pe = new PromptEntity();
            pe.id = UUID.randomUUID().toString();
            pe.title = title;
            pe.body = body;
            pe.category = binding.etCategory.getText().toString().trim();
            new Thread(() -> AppDatabase.get(requireContext()).promptDao().insert(pe)).start();
            binding.etTitle.setText("");
            binding.etBody.setText("");
            binding.etCategory.setText("");
            Toast.makeText(requireContext(), "Prompt saved", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
