package com.healthapp.bodynex.activities;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.healthapp.bodynex.R;
import com.mikhaellopez.circularprogressbar.CircularProgressBar;

import java.util.Locale;

public class SleepAnalysisActivity extends AppCompatActivity {

    private TextView tvSleepTimeValue, tvWakeTimeValue, tvTotalDurationValue;
    private TextView tvSummaryHours, tvSummaryMinutes;
    private CircularProgressBar progressQuality;
    private TextView tvQualityScore;

    private int sleepHour = 22, sleepMinute = 30;
    private int wakeHour = 6, wakeMinute = 30;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sleep_analysis);

        initToolbar();
        initViews();
        setupClickListeners();
        updateDuration();
    }

    private void initToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void initViews() {
        tvSleepTimeValue = findViewById(R.id.tvSleepTimeValue);
        tvWakeTimeValue = findViewById(R.id.tvWakeTimeValue);
        tvTotalDurationValue = findViewById(R.id.tvTotalDurationValue);
        tvSummaryHours = findViewById(R.id.tvSummaryHours);
        tvSummaryMinutes = findViewById(R.id.tvSummaryMinutes);
        progressQuality = findViewById(R.id.progressQuality);
        tvQualityScore = findViewById(R.id.tvQualityScore);

        // Initialize progress
        progressQuality.setProgressWithAnimation(100f, 1500L);
    }

    private void setupClickListeners() {
        findViewById(R.id.llSleepTime).setOnClickListener(v -> showTimePicker(true));
        findViewById(R.id.llWakeTime).setOnClickListener(v -> showTimePicker(false));

        findViewById(R.id.btnCalculateSleep).setOnClickListener(v -> showConfirmationDialog());
        findViewById(R.id.btnSaveRecord).setOnClickListener(v -> {
            Toast.makeText(this, R.string.success_record_saved, Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void showTimePicker(boolean isSleepTime) {
        int initialHour = isSleepTime ? sleepHour : wakeHour;
        int initialMinute = isSleepTime ? sleepMinute : wakeMinute;

        TimePickerDialog timePickerDialog = new TimePickerDialog(this, R.style.DialogTheme,
                (view, hourOfDay, minute) -> {
                    if (isSleepTime) {
                        sleepHour = hourOfDay;
                        sleepMinute = minute;
                        tvSleepTimeValue.setText(formatTime(hourOfDay, minute));
                    } else {
                        wakeHour = hourOfDay;
                        wakeMinute = minute;
                        tvWakeTimeValue.setText(formatTime(hourOfDay, minute));
                    }
                    updateDuration();
                }, initialHour, initialMinute, false);
        timePickerDialog.show();
    }

    private void updateDuration() {
        int totalMinutes;
        if (wakeHour > sleepHour || (wakeHour == sleepHour && wakeMinute >= sleepMinute)) {
            totalMinutes = (wakeHour * 60 + wakeMinute) - (sleepHour * 60 + sleepMinute);
        } else {
            // Over midnight
            totalMinutes = (24 * 60 - (sleepHour * 60 + sleepMinute)) + (wakeHour * 60 + wakeMinute);
        }

        int hours = totalMinutes / 60;
        int minutes = totalMinutes % 60;

        String durationStr = hours + "h " + String.format(Locale.getDefault(), "%02dm", minutes);
        tvTotalDurationValue.setText(durationStr);
        tvSummaryHours.setText(String.valueOf(hours));
        tvSummaryMinutes.setText(String.format(Locale.getDefault(), "%02d", minutes));

        // Update score based on 8 hours goal
        float score = Math.min(100f, (totalMinutes / 480f) * 100f);
        progressQuality.setProgressWithAnimation(score, 1000L);
        tvQualityScore.setText(String.valueOf((int) score));
    }

    private void showConfirmationDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_sleep_confirm, null);
        TextView tvMsg = dialogView.findViewById(R.id.tvConfirmMessage);
        TextView tvEstDuration = dialogView.findViewById(R.id.tvEstDurationValue);

        tvMsg.setText(getString(R.string.sleep_msg_format, formatTime(sleepHour, sleepMinute), formatTime(wakeHour, wakeMinute)));
        
        int totalMinutes;
        if (wakeHour > sleepHour || (wakeHour == sleepHour && wakeMinute >= sleepMinute)) {
            totalMinutes = (wakeHour * 60 + wakeMinute) - (sleepHour * 60 + sleepMinute);
        } else {
            totalMinutes = (24 * 60 - (sleepHour * 60 + sleepMinute)) + (wakeHour * 60 + wakeMinute);
        }
        tvEstDuration.setText(getString(R.string.format_hours, totalMinutes / 60));

        new MaterialAlertDialogBuilder(this, R.style.DialogTheme)
                .setView(dialogView)
                .setPositiveButton(R.string.confirm_sleep, (dialog, which) -> Toast.makeText(this, "Sleep Confirmed!", Toast.LENGTH_SHORT).show())
                .setNegativeButton(R.string.edit_time, (dialog, which) -> dialog.dismiss())
                .show();
    }

    private String formatTime(int hour, int minute) {
        String amPm = hour >= 12 ? "PM" : "AM";
        int displayHour = hour > 12 ? hour - 12 : (hour == 0 ? 12 : hour);
        return String.format(Locale.getDefault(), "%02d:%02d %s", displayHour, minute, amPm);
    }
}
