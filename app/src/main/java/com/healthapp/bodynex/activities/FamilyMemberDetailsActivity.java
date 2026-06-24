package com.healthapp.bodynex.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.google.android.material.appbar.MaterialToolbar;
import com.healthapp.bodynex.R;
import com.healthapp.bodynex.models.FamilyMember;
import com.mikhaellopez.circularprogressbar.CircularProgressBar;

import java.util.ArrayList;
import java.util.List;

public class FamilyMemberDetailsActivity extends AppCompatActivity {

    private LineChart chartWeight, chartBMI;
    private FamilyMember member;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_family_member_details);

        member = (FamilyMember) getIntent().getSerializableExtra("member");

        setupToolbar();
        initViews();
        initCharts();
        setupClickListeners();
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
        
        TextView tvTitle = findViewById(R.id.tvToolbarTitle);
        if (member != null) {
            tvTitle.setText(member.getName());
        }
    }

    private void initViews() {
        if (member == null) return;

        TextView tvName = findViewById(R.id.tvMemberName);
        TextView tvInfo = findViewById(R.id.tvMemberInfo);
        TextView tvStatus = findViewById(R.id.tvMemberStatus);
        TextView tvScore = findViewById(R.id.tvMemberScore);
        TextView tvBMI = findViewById(R.id.tvMemberBMI);
        TextView tvBMIStatus = findViewById(R.id.tvMemberBMIStatus);
        TextView tvWater = findViewById(R.id.tvMemberWater);
        TextView tvSleep = findViewById(R.id.tvMemberSleep);
        TextView tvSteps = findViewById(R.id.tvMemberSteps);
        CircularProgressBar cpbScore = findViewById(R.id.cpbMemberScore);

        tvName.setText(member.getName());
        tvInfo.setText(String.format("%d Years | %s", member.getAge(), member.getGender()));
        tvStatus.setText(member.getStatus());
        tvScore.setText(String.valueOf(member.getHealthScore()));
        cpbScore.setProgress(member.getHealthScore());
        tvBMI.setText(String.format("%.1f", member.getBmi()));
        tvBMIStatus.setText(member.getBmiStatus());
        tvWater.setText(member.getWaterIntake());
        tvSleep.setText(String.format("%.1f Hours", member.getSleepHours()));
        tvSteps.setText(String.format("%,d Steps", member.getSteps()));

        if (member.getStatus().equalsIgnoreCase("Healthy")) {
            tvStatus.setTextColor(getResources().getColor(R.color.colorSuccess, null));
            cpbScore.setProgressBarColor(getResources().getColor(R.color.colorSuccess, null));
        } else {
            tvStatus.setTextColor(getResources().getColor(R.color.colorWarning, null));
            cpbScore.setProgressBarColor(getResources().getColor(R.color.colorWarning, null));
        }
    }

    private void initCharts() {
        chartWeight = findViewById(R.id.chartWeight);
        chartBMI = findViewById(R.id.chartBMI);

        setupChart(chartWeight, "Weight Progress", getDummyWeightData());
        setupChart(chartBMI, "BMI Progress", getDummyBMIData());
    }

    private void setupChart(LineChart chart, String label, List<Entry> entries) {
        LineDataSet dataSet = new LineDataSet(entries, label);
        dataSet.setColor(getResources().getColor(R.color.colorPrimary, getTheme()));
        dataSet.setCircleColor(getResources().getColor(R.color.colorPrimary, getTheme()));
        dataSet.setLineWidth(2f);
        dataSet.setCircleRadius(4f);
        dataSet.setDrawCircleHole(false);
        dataSet.setDrawValues(false);
        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);

        LineData lineData = new LineData(dataSet);
        chart.setData(lineData);
        chart.getDescription().setEnabled(false);
        chart.getLegend().setEnabled(false);
        chart.getXAxis().setDrawGridLines(false);
        chart.getAxisLeft().setDrawGridLines(false);
        chart.getAxisRight().setEnabled(false);
        chart.animateX(1000);
        chart.invalidate();
    }

    private List<Entry> getDummyWeightData() {
        List<Entry> entries = new ArrayList<>();
        entries.add(new Entry(0, 75f));
        entries.add(new Entry(1, 74.5f));
        entries.add(new Entry(2, 73.8f));
        entries.add(new Entry(3, 73.2f));
        entries.add(new Entry(4, 72.5f));
        entries.add(new Entry(5, 72f));
        return entries;
    }

    private List<Entry> getDummyBMIData() {
        List<Entry> entries = new ArrayList<>();
        entries.add(new Entry(0, 24.5f));
        entries.add(new Entry(1, 24.2f));
        entries.add(new Entry(2, 24.0f));
        entries.add(new Entry(3, 23.8f));
        entries.add(new Entry(4, 23.6f));
        entries.add(new Entry(5, 23.5f));
        return entries;
    }

    private void setupClickListeners() {
        findViewById(R.id.btnDownloadReport).setOnClickListener(v -> 
            Toast.makeText(this, "Downloading PDF Report...", Toast.LENGTH_SHORT).show());
        
        findViewById(R.id.btnShareReport).setOnClickListener(v -> 
            Toast.makeText(this, "Sharing Report...", Toast.LENGTH_SHORT).show());

        findViewById(R.id.btnSendAlert).setOnClickListener(v -> 
            Toast.makeText(this, "Alert sent to family member!", Toast.LENGTH_LONG).show());
    }
}