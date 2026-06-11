package com.corex.vps.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.corex.vps.databinding.ItemProcessBinding;
import com.corex.vps.models.LinuxProcess;
import java.util.List;

public class ProcessAdapter extends RecyclerView.Adapter<ProcessAdapter.VH> {
    private List<LinuxProcess> items;

    public ProcessAdapter(List<LinuxProcess> items) { this.items = items; }

    public void update(List<LinuxProcess> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemProcessBinding b = ItemProcessBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new VH(b);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        LinuxProcess p = items.get(pos);
        h.b.tvPid.setText("PID: " + p.pid);
        h.b.tvUser.setText(p.user != null ? p.user : "—");
        h.b.tvCommand.setText(p.command != null ? p.command : "—");
        h.b.tvCpuMem.setText(String.format("CPU: %.1f%% | Mem: %.1f%%", p.cpu, p.mem));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        final ItemProcessBinding b;
        VH(ItemProcessBinding b) { super(b.getRoot()); this.b = b; }
    }
}
