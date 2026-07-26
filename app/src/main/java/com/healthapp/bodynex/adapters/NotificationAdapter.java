package com.healthapp.bodynex.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.healthapp.bodynex.R;
import com.healthapp.bodynex.models.NotificationModel;

import java.util.List;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.VH> {

    private final List<NotificationModel> items;
    public NotificationAdapter(List<NotificationModel> items) { this.items = items; }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notification, parent, false);
        return new VH(v);
    }

    @Override public void onBindViewHolder(@NonNull VH h, int position) {
        NotificationModel n = items.get(position);
        h.title.setText(n.getTitle());
        h.message.setText(n.getMessage());
        String time = n.getSentAt();
        if (time != null && time.contains("T")) {
            time = time.replace("T", " ");
            if (time.length() >= 16) time = time.substring(0, 16);
        }
        h.time.setText(time == null ? "" : time);
        h.icon.setImageResource(iconFor(n.getType()));
    }

    private int iconFor(String type) {
        if ("ALERT".equals(type)) return R.drawable.ic_heart_filled;
        if ("INVITE".equals(type)) return R.drawable.family;
        return R.drawable.outline_notifications_24;
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        ImageView icon; TextView title, message, time;
        VH(@NonNull View v) {
            super(v);
            icon = v.findViewById(R.id.ivNotifIcon);
            title = v.findViewById(R.id.tvNotifTitle);
            message = v.findViewById(R.id.tvNotifMessage);
            time = v.findViewById(R.id.tvNotifTime);
        }
    }
}
