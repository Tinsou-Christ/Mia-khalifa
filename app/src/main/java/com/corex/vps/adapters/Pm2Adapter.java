package com.corex.vps.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.corex.vps.databinding.ItemPm2Binding;
import com.corex.vps.models.Pm2Process;
import java.util.List;

public class Pm2Adapter extends RecyclerView.Adapter<Pm2Adapter.VH> {
    private List<Pm2Process> items;

    public Pm2Adapter(List<Pm2Process> items) { this.items = items; }

    public void update(List<Pm2Process> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPm2Binding b = ItemPm2Binding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new VH(b);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Pm2Process p = items.get(pos);
        h.b.tvName.setText(p.name != null ? p.name : "—");
        h.b.tvId.setText("PM2 ID: " + p.pmId);
        h.b.tvStatus.setText(p.status != null ? p.status : "—");
        h.b.tvCpuMem.setText(String.format("CPU: %.1f%% | Mem: %.1f MB", p.cpu, p.memoryMb));
        h.b.tvRestarts.setText("Restarts: " + p.restarts);
        h.b.tvUptime.setText(p.uptime != null ? p.uptime : "—");

        int statusColor;
        if ("online".equalsIgnoreCase(p.status)) {
            statusColor = Color.parseColor("#26de81");
        } else if ("errored".equalsIgnoreCase(p.status)) {
            statusColor = Color.parseColor("#fc5c65");
        } else {
            statusColor = Color.parseColor("#fed330");
        }
        h.b.tvStatus.setTextColor(statusColor);
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        final ItemPm2Binding b;
        VH(ItemPm2Binding b) { super(b.getRoot()); this.b = b; }
    }
}
