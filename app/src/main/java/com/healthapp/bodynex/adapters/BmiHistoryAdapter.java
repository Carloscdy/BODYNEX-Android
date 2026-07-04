package com.healthapp.bodynex.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.healthapp.bodynex.R;
import com.healthapp.bodynex.models.BmiResponse;

import java.util.List;
import java.util.Locale;

public class BmiHistoryAdapter extends RecyclerView.Adapter<BmiHistoryAdapter.VH> {

    public interface OnDeleteListener {
        void onDelete(BmiResponse item);
    }

    private final List<BmiResponse> items;
    private final OnDeleteListener deleteListener;

    public BmiHistoryAdapter(List<BmiResponse> items, OnDeleteListener deleteListener) {
        this.items = items;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_bmi_history, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        BmiResponse item = items.get(position);
        h.tvBmi.setText(String.format(Locale.getDefault(), "%.1f", item.getBmiValue()));
        h.tvCategory.setText(capitalize(item.getCategory()));
        h.tvMeta.setText(String.format(Locale.getDefault(), "%.0f cm · %.0f kg · %s",
                item.getHeightCm(), item.getWeightKg(), item.getRecordDate()));
        h.btnDelete.setOnClickListener(v -> deleteListener.onDelete(item));
    }

    @Override
    public int getItemCount() { return items.size(); }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return "";
        return s.substring(0, 1).toUpperCase(Locale.getDefault())
                + s.substring(1).toLowerCase(Locale.getDefault());
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvBmi, tvCategory, tvMeta;
        ImageButton btnDelete;
        VH(@NonNull View v) {
            super(v);
            tvBmi = v.findViewById(R.id.tvItemBmi);
            tvCategory = v.findViewById(R.id.tvItemCategory);
            tvMeta = v.findViewById(R.id.tvItemMeta);
            btnDelete = v.findViewById(R.id.btnDelete);
        }
    }
}