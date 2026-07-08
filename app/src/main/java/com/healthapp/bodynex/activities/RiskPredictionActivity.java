package com.healthapp.bodynex.activities;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.healthapp.bodynex.R;
import com.healthapp.bodynex.api.ApiClient;
import com.healthapp.bodynex.api.ApiService;
import com.healthapp.bodynex.models.ApiResponse;
import com.healthapp.bodynex.models.RiskFactor;
import com.healthapp.bodynex.models.RiskPredictionResponse;
import com.mikhaellopez.circularprogressbar.CircularProgressBar;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RiskPredictionActivity extends AppCompatActivity {

    private TextView tvRiskLevel, tvRiskSummary, tvRiskScore, tvRiskBadge;
    private CircularProgressBar riskProgress;
    private LinearLayout llFactors, llRecommendations;

    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_risk_prediction);

        apiService = ApiClient.getApiService(this);

        setupToolbar();
        bindViews();

        findViewById(R.id.btnViewFullReport).setOnClickListener(v ->
                startActivity(new Intent(this, ReportsActivity.class)));

        loadRisk();
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void bindViews() {
        tvRiskLevel = findViewById(R.id.tvRiskLevel);
        tvRiskSummary = findViewById(R.id.tvRiskSummary);
        tvRiskScore = findViewById(R.id.tvRiskScore);
        tvRiskBadge = findViewById(R.id.tvRiskBadge);
        riskProgress = findViewById(R.id.riskProgress);
        llFactors = findViewById(R.id.llFactors);
        llRecommendations = findViewById(R.id.llRecommendations);
    }

    private void loadRisk() {
        apiService.getRiskPrediction().enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<RiskPredictionResponse>> call,
                                   @NonNull Response<ApiResponse<RiskPredictionResponse>> response) {
                if (response.isSuccessful() && response.body() != null
                        && response.body().isSuccess() && response.body().getData() != null) {
                    bind(response.body().getData());
                } else {
                    Toast.makeText(RiskPredictionActivity.this, "Couldn't load risk", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(@NonNull Call<ApiResponse<RiskPredictionResponse>> call, @NonNull Throwable t) {
                Toast.makeText(RiskPredictionActivity.this, getString(R.string.error_network), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void bind(RiskPredictionResponse r) {
        int levelColor = colorForLevel(r.getRiskLevel());

        tvRiskLevel.setText(r.getHeadline());
        tvRiskLevel.setTextColor(levelColor);
        tvRiskSummary.setText(r.getSummary());
        tvRiskScore.setText(String.valueOf(r.getRiskScore()));

        tvRiskBadge.setText(r.getHeadline());
        if (tvRiskBadge.getBackground() != null) {
            tvRiskBadge.getBackground().setTint(levelColor);
        }

        riskProgress.setProgressBarColor(levelColor);
        riskProgress.setProgressWithAnimation((float) r.getRiskScore(), 1200L);

        // Factors
        llFactors.removeAllViews();
        List<RiskFactor> factors = r.getFactors();
        if (factors != null) {
            for (RiskFactor f : factors) {
                if (!f.isHasData()) continue;
                View row = LayoutInflater.from(this).inflate(R.layout.item_risk_factor, llFactors, false);

                ImageViewSafeSetIcon(row, f.getName());

                TextView name = row.findViewById(R.id.tvFactorName);
                TextView value = row.findViewById(R.id.tvFactorValue);
                TextView rec = row.findViewById(R.id.tvFactorRec);
                ProgressBar bar = row.findViewById(R.id.pbFactor);

                name.setText(f.getName());
                value.setText(f.getScore() + "/100");
                rec.setText(f.getRecommendation());

                int c = colorForStatus(f.getStatus());
                bar.setProgress(f.getScore());
                bar.setProgressTintList(ColorStateList.valueOf(c));
                value.setTextColor(c);

                llFactors.addView(row);
            }
        }

        // Recommendations
        llRecommendations.removeAllViews();
        List<String> recs = r.getRecommendations();
        if (recs != null) {
            for (String rec : recs) {
                View row = LayoutInflater.from(this).inflate(R.layout.item_recommendation, llRecommendations, false);
                ((TextView) row.findViewById(R.id.tvRecText)).setText(rec);
                llRecommendations.addView(row);
            }
        }
    }

    // Sets the proper icon per factor name (uses your existing drawables)
    private void ImageViewSafeSetIcon(View row, String factorName) {
        android.widget.ImageView icon = row.findViewById(R.id.ivFactorIcon);
        if (icon == null) return;
        int res;
        switch (factorName) {
            case "Blood Pressure": res = R.drawable.bloodpressure; break;
            case "Blood Sugar":    res = R.drawable.sugarbloodlevel; break;
            case "BMI":            res = R.drawable.bmi; break;
            case "Sleep":          res = R.drawable.dream; break;
            default:               res = R.drawable.medicalreport; break;
        }
        icon.setImageResource(res);
    }

    private int colorForLevel(String level) {
        switch (level) {
            case "LOW": return getColor(R.color.colorSuccess);
            case "MODERATE": return getColor(R.color.colorWarning);
            default: return getColor(R.color.colorDanger);
        }
    }

    private int colorForStatus(String status) {
        switch (status) {
            case "GOOD": return getColor(R.color.colorSuccess);
            case "MODERATE": return getColor(R.color.colorWarning);
            case "HIGH": return getColor(R.color.colorDanger);
            default: return getColor(R.color.colorTextSecondary);
        }
    }
}