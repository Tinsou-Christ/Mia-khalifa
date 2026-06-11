package com.corex.vps.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.corex.vps.databinding.ItemFileBinding;
import com.corex.vps.models.FileItem;
import java.util.List;

public class FileAdapter extends RecyclerView.Adapter<FileAdapter.VH> {
    public interface OnFileClickListener { void onFileClick(FileItem item); }

    private List<FileItem> items;
    private final OnFileClickListener listener;

    public FileAdapter(List<FileItem> items, OnFileClickListener listener) {
        this.items = items;
        this.listener = listener;
    }

    public void update(List<FileItem> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemFileBinding b = ItemFileBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new VH(b);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        FileItem item = items.get(pos);
        h.b.tvName.setText(item.name);
        h.b.tvSize.setText(item.directory ? "[DIR]" : item.size / 1024 + " KB");
        h.b.tvPermissions.setText(item.permissions);
        h.b.getRoot().setOnClickListener(v -> listener.onFileClick(item));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        final ItemFileBinding b;
        VH(ItemFileBinding b) { super(b.getRoot()); this.b = b; }
    }
}
