package com.example.moneymanager.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.color.MaterialColors;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.example.moneymanager.R;
import com.example.moneymanager.model.Transaction;
import com.example.moneymanager.util.FormatUtils;

/** Adapter RecyclerView untuk daftar transaksi */
public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.VH> {

    public interface Callbacks {
        void onItemClick(Transaction t);

        void onItemLongClick(Transaction t);

        void onItemMenuClick(View anchor, Transaction t);
    }

    private final List<Transaction> items = new ArrayList<>();
    private final Set<Long> selected = new HashSet<>();
    private final Callbacks callbacks;

    public TransactionAdapter(Callbacks callbacks) {
        this.callbacks = callbacks;
    }

    public void setItems(List<Transaction> data) {
        items.clear();
        items.addAll(data);
        pruneSelection();
        notifyDataSetChanged();
    }

    // ---------- selection (untuk contextual action bar) ----------

    public void toggleSelection(long id) {
        if (!selected.remove(id)) selected.add(id);
        notifyDataSetChanged();
    }

    public void clearSelection() {
        selected.clear();
        notifyDataSetChanged();
    }

    public int getSelectedCount() {
        return selected.size();
    }

    public List<Long> getSelectedIds() {
        return new ArrayList<>(selected);
    }

    /** Hapus id terpilih yang sudah tidak ada di daftar. */
    public void pruneSelection() {
        Set<Long> present = new HashSet<>();
        for (Transaction t : items) present.add(t.getId());
        selected.retainAll(present);
    }

    // ---------- RecyclerView.Adapter ----------

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_transaction, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        final Transaction t = items.get(position);
        Context ctx = h.itemView.getContext();

        int color = ContextCompat.getColor(ctx, t.isIncome() ? R.color.income : R.color.expense);

        h.title.setText(t.getTitle());
        h.title.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, t.isImportant() ? R.drawable.ic_star : 0, 0);
        h.subtitle.setText(ctx.getString(R.string.item_subtitle, t.getCategory(),
                FormatUtils.formatDate(t.getTimeMillis())));
        h.amount.setText((t.isIncome() ? "+ " : "- ") + FormatUtils.formatRupiah(t.getAmount()));
        h.amount.setTextColor(color);
        h.icon.setImageResource(t.isIncome() ? R.drawable.ic_trending_up : R.drawable.ic_trending_down);
        ImageViewCompat.setImageTintList(h.icon, ColorStateList.valueOf(color));

        if (selected.contains(t.getId())) {
            h.card.setCardBackgroundColor(MaterialColors.getColor(h.card,
                    com.google.android.material.R.attr.colorSecondaryContainer));
        } else {
            h.card.setCardBackgroundColor(h.defaultBackground);
        }

        h.card.setOnClickListener(v -> callbacks.onItemClick(t));
        h.card.setOnLongClickListener(v -> {
            callbacks.onItemLongClick(t);
            return true;
        });
        h.menuButton.setOnClickListener(v -> callbacks.onItemMenuClick(v, t));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final MaterialCardView card;
        final ImageView icon;
        final TextView title;
        final TextView subtitle;
        final TextView amount;
        final ImageButton menuButton;
        final ColorStateList defaultBackground;

        VH(@NonNull View itemView) {
            super(itemView);
            card = itemView.findViewById(R.id.card_root);
            icon = itemView.findViewById(R.id.iv_type);
            title = itemView.findViewById(R.id.tv_title);
            subtitle = itemView.findViewById(R.id.tv_subtitle);
            amount = itemView.findViewById(R.id.tv_amount);
            menuButton = itemView.findViewById(R.id.btn_menu);
            defaultBackground = card.getCardBackgroundColor();
        }
    }
}
