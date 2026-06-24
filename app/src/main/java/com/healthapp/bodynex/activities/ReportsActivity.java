package com.healthapp.bodynex.activities;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.healthapp.bodynex.R;

public class ReportsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);

        setupToolbar();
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
    }

    private void setupClickListeners() {
        findViewById(R.id.btnDownloadPDF).setOnClickListener(v -> 
            Toast.makeText(this, "Downloading Risk Report PDF...", Toast.LENGTH_SHORT).show());
            
        findViewById(R.id.btnShareReport).setOnClickListener(v -> 
            Toast.makeText(this, "Sharing Risk Report...", Toast.LENGTH_SHORT).show());
    }
}