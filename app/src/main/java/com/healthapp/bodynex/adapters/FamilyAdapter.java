package com.healthapp.bodynex.adapters;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.healthapp.bodynex.R;
import com.healthapp.bodynex.activities.FamilyMemberDetailsActivity;
import com.healthapp.bodynex.models.FamilyMemberModel;
import com.healthapp.bodynex.utils.ImageUtils;
import com.mikhaellopez.circularprogressbar.CircularProgressBar;

import java.util.List;
import java.util.Locale;

public class FamilyAdapter extends RecyclerView.Adapter<FamilyAdapter.VH> {

    public interface OnMemberLongClick { void onLongClick(FamilyMemberModel m); }

    private List<FamilyMemberModel> items;
    private final Context context;
    private final OnMemberLongClick longClickListener;

    public FamilyAdapter(List<FamilyMemberModel> items, Context context, OnMemberLongClick longClickListener) {
        this.items = items;
        this.context = context;
        this.longClickListener = longClickListener;
    }

    public void updateList(List<FamilyMemberModel> newList) {
        this.items = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_family_member, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        FamilyMemberModel m = items.get(position);

        h.tvName.setText(m.displayName());
        h.tvRelationTag.setText(m.getRelation() == null || m.getRelation().isEmpty() ? "Member" : m.getRelation());

        // Profile picture (same Base64 approach as the Profile screen)
        if (m.getProfileImage() != null && !m.getProfileImage().isEmpty()) {
            Bitmap bmp = ImageUtils.fromBase64(m.getProfileImage());
            if (bmp != null) {
                h.ivProfile.setImageBitmap(bmp);
                h.ivProfile.setImageTintList(null);
            } else {
                h.ivProfile.setImageResource(R.drawable.outline_person_24);
            }
        } else {
            h.ivProfile.setImageResource(R.drawable.outline_person_24);
        }

        if (m.isAccepted()) {
            String ag = (m.getAge() == null ? "" : m.getAge() + " Years")
                    + (m.getGender() == null ? "" : " • " + capitalize(m.getGender()));
            h.tvAgeGender.setText(ag);

            h.tvBMI.setText(m.getBmiValue() == null ? "BMI —"
                    : String.format(Locale.getDefault(), "BMI %.1f", m.getBmiValue()));
            h.tvSleep.setText(m.getBmiCategory() == null ? "" : capitalize(m.getBmiCategory()));
            h.tvWater.setText("Tap to view");
            h.tvSteps.setText("");

            int score = m.getHealthScore() == null ? 0 : m.getHealthScore();
            h.tvScoreValue.setText(String.valueOf(score));
            h.scoreProgress.setProgress(score);

            String status = m.getHealthStatus() == null ? "" : m.getHealthStatus();
            h.tvStatusLabel.setText(status);
            int color = "Healthy".equals(status)
                    ? ContextCompat.getColor(context, R.color.colorSuccess)
                    : ContextCompat.getColor(context, R.color.colorWarning);
            h.tvStatusLabel.setTextColor(color);
            h.scoreProgress.setProgressBarColor(color);
            h.scoreProgress.setVisibility(View.VISIBLE);
            h.tvScoreValue.setVisibility(View.VISIBLE);
            h.btnDetails.setVisibility(View.VISIBLE);

            h.itemView.setOnClickListener(v -> openDetail(m));
            h.btnDetails.setOnClickListener(v -> openDetail(m));

        } else {
            h.tvAgeGender.setText(m.getEmail());
            if (m.isPending()) {
                h.tvBMI.setText(m.isRegistered() ? "Pending — waiting to accept" : "Not on BODYNEX yet");
            } else {
                h.tvBMI.setText("Declined");
            }
            h.tvSleep.setText("");
            h.tvWater.setText(m.isPending() && !m.isRegistered()
                    ? "They'll see it after they register"
                    : "Long-press to remove");
            h.tvSteps.setText("");
            h.tvStatusLabel.setText(m.isPending() ? "Pending" : "Declined");
            h.tvStatusLabel.setTextColor(ContextCompat.getColor(context,
                    m.isPending() ? R.color.colorWarning : R.color.colorTextSecondary));
            h.scoreProgress.setVisibility(View.INVISIBLE);
            h.tvScoreValue.setVisibility(View.INVISIBLE);
            h.btnDetails.setVisibility(View.GONE);
            h.itemView.setOnClickListener(v -> {});
        }

        h.itemView.setOnLongClickListener(v -> {
            if (longClickListener != null) longClickListener.onLongClick(m);
            return true;
        });
    }

    private void openDetail(FamilyMemberModel m) {
        Intent i = new Intent(context, FamilyMemberDetailsActivity.class);
        i.putExtra("familyMemberId", m.getId());
        i.putExtra("displayName", m.displayName());
        context.startActivity(i);
    }

    @Override
    public int getItemCount() { return items == null ? 0 : items.size(); }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return "";
        return s.substring(0, 1).toUpperCase(Locale.getDefault()) + s.substring(1).toLowerCase(Locale.getDefault());
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView ivProfile;
        TextView tvName, tvRelationTag, tvAgeGender, tvBMI, tvSleep, tvWater, tvSteps, tvScoreValue, tvStatusLabel;
        CircularProgressBar scoreProgress;
        View btnDetails;
        VH(@NonNull View v) {
            super(v);
            ivProfile = v.findViewById(R.id.ivProfile);
            tvName = v.findViewById(R.id.tvName);
            tvRelationTag = v.findViewById(R.id.tvRelationTag);
            tvAgeGender = v.findViewById(R.id.tvAgeGender);
            tvBMI = v.findViewById(R.id.tvBMI);
            tvSleep = v.findViewById(R.id.tvSleep);
            tvWater = v.findViewById(R.id.tvWater);
            tvSteps = v.findViewById(R.id.tvSteps);
            tvScoreValue = v.findViewById(R.id.tvScoreValue);
            tvStatusLabel = v.findViewById(R.id.tvStatusLabel);
            scoreProgress = v.findViewById(R.id.scoreProgress);
            btnDetails = v.findViewById(R.id.btnDetails);
        }
    }
}