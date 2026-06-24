package com.healthapp.bodynex.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.healthapp.bodynex.R;
import com.healthapp.bodynex.activities.FamilyMemberDetailsActivity;
import com.healthapp.bodynex.models.FamilyMember;
import com.mikhaellopez.circularprogressbar.CircularProgressBar;

import java.util.List;

public class FamilyAdapter extends RecyclerView.Adapter<FamilyAdapter.ViewHolder> {

    private List<FamilyMember> members;
    private Context context;

    public FamilyAdapter(List<FamilyMember> members, Context context) {
        this.members = members;
        this.context = context;
    }

    public void updateList(List<FamilyMember> newList) {
        this.members = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_family_member, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FamilyMember member = members.get(position);
        holder.tvName.setText(member.getName());
        holder.tvRelationTag.setText(member.getRelationship());
        holder.tvAgeGender.setText(String.format("%d Years • %s", member.getAge(), member.getGender()));
        holder.tvBMI.setText(String.format("BMI %.1f %s", member.getBmi(), member.getBmiStatus()));
        holder.tvSleep.setText(String.format("Sleep %.1f hrs", member.getSleepHours()));
        holder.tvWater.setText(String.format("Water %s", member.getWaterIntake()));
        holder.tvSteps.setText(String.format("Steps %,d", member.getSteps()));
        
        holder.scoreProgress.setProgress(member.getHealthScore());
        holder.tvScoreValue.setText(String.valueOf(member.getHealthScore()));
        holder.tvStatusLabel.setText(member.getStatus());

        if (member.getStatus().equalsIgnoreCase("Healthy")) {
            holder.tvStatusLabel.setTextColor(context.getResources().getColor(R.color.colorSuccess, null));
            holder.scoreProgress.setProgressBarColor(context.getResources().getColor(R.color.colorSuccess, null));
        } else {
            holder.tvStatusLabel.setTextColor(context.getResources().getColor(R.color.colorWarning, null));
            holder.scoreProgress.setProgressBarColor(context.getResources().getColor(R.color.colorWarning, null));
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, FamilyMemberDetailsActivity.class);
            intent.putExtra("member", member);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return members.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvRelationTag, tvAgeGender, tvBMI, tvSleep, tvWater, tvSteps, tvScoreValue, tvStatusLabel;
        CircularProgressBar scoreProgress;
        ImageView ivProfile;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvRelationTag = itemView.findViewById(R.id.tvRelationTag);
            tvAgeGender = itemView.findViewById(R.id.tvAgeGender);
            tvBMI = itemView.findViewById(R.id.tvBMI);
            tvSleep = itemView.findViewById(R.id.tvSleep);
            tvWater = itemView.findViewById(R.id.tvWater);
            tvSteps = itemView.findViewById(R.id.tvSteps);
            tvScoreValue = itemView.findViewById(R.id.tvScoreValue);
            tvStatusLabel = itemView.findViewById(R.id.tvStatusLabel);
            scoreProgress = itemView.findViewById(R.id.scoreProgress);
            ivProfile = itemView.findViewById(R.id.ivProfile);
        }
    }
}