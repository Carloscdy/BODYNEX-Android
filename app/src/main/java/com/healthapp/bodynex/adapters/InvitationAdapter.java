package com.healthapp.bodynex.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.healthapp.bodynex.R;
import com.healthapp.bodynex.models.FamilyMemberModel;

import java.util.List;

public class InvitationAdapter extends RecyclerView.Adapter<InvitationAdapter.VH> {

    public interface Listener { void onAccept(FamilyMemberModel m); void onDecline(FamilyMemberModel m); }

    private final List<FamilyMemberModel> items;
    private final Listener listener;

    public InvitationAdapter(List<FamilyMemberModel> items, Listener listener) {
        this.items = items; this.listener = listener;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_invitation, parent, false);
        return new VH(v);
    }

    @Override public void onBindViewHolder(@NonNull VH h, int position) {
        FamilyMemberModel m = items.get(position);
        String from = m.getFullName() == null ? "Someone" : m.getFullName();
        h.tvFrom.setText(from + " invited you");
        h.tvRelation.setText(m.getRelation() == null || m.getRelation().isEmpty()
                ? "wants to add you to their family"
                : "as their " + m.getRelation());
        h.btnAccept.setOnClickListener(v -> listener.onAccept(m));
        h.btnDecline.setOnClickListener(v -> listener.onDecline(m));
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvFrom, tvRelation;
        MaterialButton btnAccept, btnDecline;
        VH(@NonNull View v) {
            super(v);
            tvFrom = v.findViewById(R.id.tvInviteFrom);
            tvRelation = v.findViewById(R.id.tvInviteRelation);
            btnAccept = v.findViewById(R.id.btnAccept);
            btnDecline = v.findViewById(R.id.btnDecline);
        }
    }
}
