package com.corex.vps.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.corex.vps.databinding.ItemPromptBinding;
import com.corex.vps.database.PromptEntity;
import java.util.List;

public class PromptAdapter extends RecyclerView.Adapter<PromptAdapter.VH> {
    private List<PromptEntity> items;

    public PromptAdapter(List<PromptEntity> items) { this.items = items; }

    public void update(List<PromptEntity> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPromptBinding b = ItemPromptBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new VH(b);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        PromptEntity p = items.get(pos);
        h.b.tvTitle.setText(p.title != null ? p.title : "—");
        h.b.tvBody.setText(p.body != null ? p.body : "");
        h.b.tvCategory.setText(p.category != null && !p.category.isEmpty() ? p.category : "General");
        h.b.tvFavorite.setText(p.favorite ? "★" : "☆");
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        final ItemPromptBinding b;
        VH(ItemPromptBinding b) { super(b.getRoot()); this.b = b; }
    }
}
