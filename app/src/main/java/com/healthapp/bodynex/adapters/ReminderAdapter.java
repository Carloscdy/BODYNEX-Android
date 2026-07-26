package com.healthapp.bodynex.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.SwitchCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.healthapp.bodynex.R;
import com.healthapp.bodynex.models.ReminderModel;

import java.util.List;

public class ReminderAdapter extends RecyclerView.Adapter<ReminderAdapter.VH> {

    public interface Listener {
        void onClick(ReminderModel r);
        void onToggle(ReminderModel r, boolean enabled);
        void onLongClick(ReminderModel r);
    }

    private final List<ReminderModel> items;
    private final Listener listener;

    public ReminderAdapter(List<ReminderModel> items, Listener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_reminder, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        ReminderModel r = items.get(position);
        h.title.setText(r.title());
        h.subtitle.setText(r.subtitle());
        h.icon.setImageResource(iconFor(r.getType()));

        h.sw.setOnCheckedChangeListener(null);
        h.sw.setChecked(r.isEnabled());
        h.sw.setOnCheckedChangeListener((btn, checked) -> listener.onToggle(r, checked));

        h.itemView.setOnClickListener(v -> listener.onClick(r));
        h.itemView.setOnLongClickListener(v -> { listener.onLongClick(r); return true; });
    }

    @Override
    public int getItemCount() { return items.size(); }

    private int iconFor(String type) {
        switch (type == null ? "" : type) {
            case "WATER": return R.drawable.drinkwater;
            case "MEDICINE": return R.drawable.ic_medicine;
            case "WALK": return R.drawable.footstep;
            case "SCREEN_BREAK": return R.drawable.ic_screen;
            case "SLEEP": return R.drawable.ic_moon;
            default: return R.drawable.ic_alarm;
        }
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView icon;
        TextView title, subtitle;
        SwitchCompat sw;
        VH(@NonNull View v) {
            super(v);
            icon = v.findViewById(R.id.ivIcon);
            title = v.findViewById(R.id.tvTitle);
            subtitle = v.findViewById(R.id.tvSubtitle);
            sw = v.findViewById(R.id.switchEnabled);
        }
    }
}
