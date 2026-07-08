package com.healthapp.bodynex.activities;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.healthapp.bodynex.R;
import com.healthapp.bodynex.api.ApiClient;
import com.healthapp.bodynex.api.ApiService;
import com.healthapp.bodynex.models.ApiResponse;
import com.healthapp.bodynex.models.SleepRequest;
import com.healthapp.bodynex.models.SleepResponse;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SleepAnalysisActivity extends AppCompatActivity {

    private TextView tvLastNightDuration, tvLastNightDate, tvSleepTime, tvWakeTime,
            tvTotalDuration, tvScoreValue, tvQualityLabel, tvStatusLabel, tvStatusMessage;
    private PieChart pieChart;
    private MaterialButton btnCalculate, btnSave;

    private int sleepHour = 22, sleepMinute = 30;
    private int wakeHour = 6, wakeMinute = 30;

    private ApiService apiService;
    private Calendar pendingStart, pendingEnd;

    private final SimpleDateFormat timeFmt = new SimpleDateFormat("hh:mm a", Locale.getDefault());
    private final SimpleDateFormat dateFmt = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
    private final SimpleDateFormat isoFmt = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sleep_analysis);

        apiService = ApiClient.getApiService(this);

        initToolbar();
        initViews();
        setupPickers();
        setupButtons();
        setupChart();

        updateTimeLabels();
        loadLatest();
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
        tvLastNightDuration = findViewById(R.id.tvLastNightDuration);
        tvLastNightDate = findViewById(R.id.tvLastNightDate);
        tvSleepTime = findViewById(R.id.tvSleepTime);
        tvWakeTime = findViewById(R.id.tvWakeTime);
        tvTotalDuration = findViewById(R.id.tvTotalDuration);
        tvScoreValue = findViewById(R.id.tvScoreValue);
        tvQualityLabel = findViewById(R.id.tvQualityLabel);
        tvStatusLabel = findViewById(R.id.tvStatusLabel);
        tvStatusMessage = findViewById(R.id.tvStatusMessage);
        pieChart = findViewById(R.id.pieChart);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnSave = findViewById(R.id.btnSave);
    }

    private void setupPickers() {
        tvSleepTime.setOnClickListener(v -> pickSleepTime(null));
        tvWakeTime.setOnClickListener(v -> pickWakeTime(null));
    }

    private void pickSleepTime(Runnable then) {
        new TimePickerDialog(this, (tp, h, m) -> {
            sleepHour = h; sleepMinute = m; updateTimeLabels();
            if (then != null) then.run();
        }, sleepHour, sleepMinute, false).show();
    }

    private void pickWakeTime(Runnable then) {
        new TimePickerDialog(this, (tp, h, m) -> {
            wakeHour = h; wakeMinute = m; updateTimeLabels();
            if (then != null) then.run();
        }, wakeHour, wakeMinute, false).show();
    }

    private void setupButtons() {
        btnCalculate.setOnClickListener(v -> showConfirmDialog());
        btnSave.setOnClickListener(v -> {
            if (pendingStart == null || pendingEnd == null) {
                Toast.makeText(this, "Please calculate sleep first", Toast.LENGTH_SHORT).show();
            } else {
                saveSleep(pendingStart, pendingEnd);
            }
        });
    }

    private void updateTimeLabels() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, sleepHour); c.set(Calendar.MINUTE, sleepMinute);
        tvSleepTime.setText(timeFmt.format(c.getTime()));
        c.set(Calendar.HOUR_OF_DAY, wakeHour); c.set(Calendar.MINUTE, wakeMinute);
        tvWakeTime.setText(timeFmt.format(c.getTime()));
    }

    private Calendar[] buildDateTimes() {
        Calendar start = Calendar.getInstance();
        start.set(Calendar.HOUR_OF_DAY, sleepHour);
        start.set(Calendar.MINUTE, sleepMinute);
        start.set(Calendar.SECOND, 0);
        start.set(Calendar.MILLISECOND, 0);

        Calendar end = Calendar.getInstance();
        end.set(Calendar.HOUR_OF_DAY, wakeHour);
        end.set(Calendar.MINUTE, wakeMinute);
        end.set(Calendar.SECOND, 0);
        end.set(Calendar.MILLISECOND, 0);

        // If bedtime is later in the clock than wake time, bedtime was the previous day
        if (start.after(end)) {
            start.add(Calendar.DAY_OF_YEAR, -1);
        }

        return new Calendar[]{start, end};
    }

    private void showConfirmDialog() {
        Calendar[] dt = buildDateTimes();
        long minutes = (dt[1].getTimeInMillis() - dt[0].getTimeInMillis()) / 60000L;
        long h = minutes / 60, m = minutes % 60;

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_sleep_confirm, null);
        TextView tvMsg = view.findViewById(R.id.tvConfirmMessage);
        TextView tvDur = view.findViewById(R.id.tvEstDurationValue);
        tvMsg.setText(String.format(Locale.getDefault(), "Did you sleep from %s to %s?",
                timeFmt.format(dt[0].getTime()), timeFmt.format(dt[1].getTime())));
        tvDur.setText(String.format(Locale.getDefault(), "%dh %02dm", h, m));

        AlertDialog dialog = new MaterialAlertDialogBuilder(this, R.style.DialogTheme)
                .setView(view)
                .setNegativeButton("EDIT TIME", (d, w) ->
                        pickSleepTime(() -> pickWakeTime(this::showConfirmDialog)))
                .setPositiveButton("CONFIRM SLEEP", (d, w) -> {
                    pendingStart = dt[0];
                    pendingEnd = dt[1];
                    previewLocally(dt[0], dt[1]);
                })
                .create();
        dialog.show();
    }

    private void previewLocally(Calendar start, Calendar end) {
        long total = (end.getTimeInMillis() - start.getTimeInMillis()) / 60000L;

        int awake = (int) Math.round(total * 0.08);
        int actualSleep = (int) total - awake;
        int deep = (int) Math.round(actualSleep * 0.20);
        int rem  = (int) Math.round(actualSleep * 0.22);
        int light = actualSleep - deep - rem;

        int score = previewScore((int) total, deep, actualSleep);
        String quality = qualityFor(score);

        String dur = String.format(Locale.getDefault(), "%dh %02dm", total / 60, total % 60);
        tvLastNightDuration.setText(dur);
        tvTotalDuration.setText(dur);
        tvLastNightDate.setText(dateFmt.format(start.getTime()));
        tvScoreValue.setText(String.format(Locale.getDefault(), "%d\n/100", score));
        tvQualityLabel.setText(prettify(quality) + " Sleep Quality");
        tvStatusLabel.setText(prettify(quality));
        tvStatusMessage.setText(statusMessage(quality));

        updateChartRaw(deep, light, rem, awake);
        Toast.makeText(this, "Preview ready — tap Save to record it", Toast.LENGTH_SHORT).show();
    }

    private int previewScore(int totalMinutes, int deepMinutes, int actualSleep) {
        double hours = totalMinutes / 60.0;
        double durationScore;
        if (hours >= 7 && hours <= 9) durationScore = 70;
        else if (hours < 7) durationScore = Math.max(0, 70 - (7 - hours) * 17.5);
        else durationScore = Math.max(40, 70 - (hours - 9) * 10);
        double deepRatio = actualSleep == 0 ? 0 : (double) deepMinutes / actualSleep;
        double deepScore = Math.min(30, (deepRatio / 0.18) * 30);
        return Math.max(0, Math.min(100, (int) Math.round(durationScore + deepScore)));
    }

    private String qualityFor(int score) {
        if (score >= 85) return "EXCELLENT";
        if (score >= 70) return "GOOD";
        if (score >= 50) return "FAIR";
        return "POOR";
    }

    private void saveSleep(Calendar start, Calendar end) {
        SleepRequest req = new SleepRequest(
                isoFmt.format(start.getTime()), isoFmt.format(end.getTime()), "MANUAL");

        android.util.Log.d("SLEEP", "sending start=" + isoFmt.format(start.getTime())
                + " end=" + isoFmt.format(end.getTime()));

        btnSave.setEnabled(false);
        apiService.saveSleep(req).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<SleepResponse>> call,
                                   @NonNull Response<ApiResponse<SleepResponse>> response) {
                btnSave.setEnabled(true);
                android.util.Log.d("SLEEP", "code=" + response.code());
                if (!response.isSuccessful()) {
                    try {
                        android.util.Log.e("SLEEP", "error=" +
                                (response.errorBody() != null ? response.errorBody().string() : "null"));
                    } catch (Exception ignored) {}
                    Toast.makeText(SleepAnalysisActivity.this,
                            "Save failed (code " + response.code() + ")", Toast.LENGTH_LONG).show();
                    return;
                }
                if (response.body() != null && response.body().isSuccess() && response.body().getData() != null) {
                    bind(response.body().getData());
                    Toast.makeText(SleepAnalysisActivity.this, R.string.success_record_saved, Toast.LENGTH_SHORT).show();
                    // no finish() — stay so the saved data is visible here
                } else {
                    Toast.makeText(SleepAnalysisActivity.this, "Save failed (empty data)", Toast.LENGTH_LONG).show();
                }
            }
            @Override
            public void onFailure(@NonNull Call<ApiResponse<SleepResponse>> call, @NonNull Throwable t) {
                btnSave.setEnabled(true);
                android.util.Log.e("SLEEP", "onFailure", t);
                Toast.makeText(SleepAnalysisActivity.this,
                        "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void loadLatest() {
        apiService.getSleepHistory().enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<List<SleepResponse>>> call,
                                   @NonNull Response<ApiResponse<List<SleepResponse>>> response) {
                if (response.isSuccessful() && response.body() != null
                        && response.body().getData() != null && !response.body().getData().isEmpty()) {
                    bind(response.body().getData().get(0));
                }
            }
            @Override public void onFailure(@NonNull Call<ApiResponse<List<SleepResponse>>> call, @NonNull Throwable t) {}
        });
    }

    private void bind(SleepResponse s) {
        int total = s.getTotalMinutes();
        String dur = String.format(Locale.getDefault(), "%dh %02dm", total / 60, total % 60);
        tvLastNightDuration.setText(dur);
        tvLastNightDate.setText(s.getSleepDate());
        tvTotalDuration.setText(dur);
        tvScoreValue.setText(String.format(Locale.getDefault(), "%d\n/100", s.getSleepScore()));

        String quality = prettify(s.getQuality());
        tvQualityLabel.setText(quality + " Sleep Quality");
        tvStatusLabel.setText(quality);
        tvStatusMessage.setText(statusMessage(s.getQuality()));

        updateChartRaw(s.getDeepSleepMinutes(), s.getLightSleepMinutes(),
                s.getRemSleepMinutes(), s.getAwakeMinutes());
    }

    private String statusMessage(String quality) {
        switch (quality.toUpperCase(Locale.getDefault())) {
            case "EXCELLENT": return "You had an excellent night of sleep";
            case "GOOD":      return "You had a good night of sleep";
            case "FAIR":      return "Your sleep was fair — try for 7–9 hours";
            default:          return "Poor sleep — aim for a consistent 7–9 hours";
        }
    }

    private void setupChart() {
        pieChart.getDescription().setEnabled(false);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleColor(android.graphics.Color.TRANSPARENT);
        pieChart.setHoleRadius(62f);
        pieChart.setTransparentCircleRadius(66f);
        pieChart.setDrawEntryLabels(false);
        pieChart.getLegend().setEnabled(true);
        pieChart.setRotationEnabled(false);
        pieChart.setHighlightPerTapEnabled(false);
    }

    private void updateChartRaw(int deep, int light, int rem, int awake) {
        List<PieEntry> entries = new ArrayList<>();
        entries.add(new PieEntry(deep, "Deep"));
        entries.add(new PieEntry(light, "Light"));
        entries.add(new PieEntry(rem, "REM"));
        entries.add(new PieEntry(awake, "Awake"));

        PieDataSet set = new PieDataSet(entries, "");
        set.setColors(
                getColor(R.color.colorPrimaryDark),
                getColor(R.color.colorPrimaryLight),
                getColor(R.color.colorInfo),
                getColor(R.color.colorTextHint));
        set.setValueTextColor(android.graphics.Color.WHITE);
        set.setValueTextSize(11f);
        set.setSliceSpace(2f);

        PieData data = new PieData(set);
        pieChart.setData(data);
        pieChart.invalidate();
        pieChart.animateY(800);
    }

    private String prettify(String s) {
        if (s == null || s.isEmpty()) return "";
        return s.substring(0, 1).toUpperCase(Locale.getDefault()) + s.substring(1).toLowerCase(Locale.getDefault());
    }
}