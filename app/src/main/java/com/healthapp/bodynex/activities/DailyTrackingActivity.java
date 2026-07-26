package com.healthapp.bodynex.activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.healthapp.bodynex.R;
import com.healthapp.bodynex.api.ApiClient;
import com.healthapp.bodynex.api.ApiService;
import com.healthapp.bodynex.models.ApiResponse;
import com.healthapp.bodynex.models.DailyTrackingRequest;
import com.healthapp.bodynex.models.DailyTrackingResponse;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DailyTrackingActivity extends AppCompatActivity {

    private TextView tvDate, tvWaterValue, tvMealsValue, tvWorkoutValue, tvMoodStatus, tvSymptomsStatus;
    private MaterialButton btnWaterPlus, btnWaterMinus, btnMealsPlus, btnMealsMinus,
            btnWorkoutPlus, btnWorkoutMinus, btnSaveTracking;
    private View cardMood, cardSymptoms;
    private ImageButton btnNextDate, btnPrevDate;

    private Calendar currentCalendar;
    private final SimpleDateFormat displayFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
    private final SimpleDateFormat apiFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    private double waterAmount = 0.0;
    private double waterGoal = 3.0;
    private int mealsCount = 0, mealsGoal = 3;
    private int workoutMinutes = 0, workoutGoal = 60;
    private String currentMood = null;

    private final List<String> symptoms = new ArrayList<>();
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_daily_tracking);

        apiService = ApiClient.getApiService(this);
        currentCalendar = Calendar.getInstance();

        initToolbar();
        initViews();
        setupDatePicker();
        setupClickListeners();

        updateDateDisplay();
        loadForCurrentDate();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadForCurrentDate();   // refresh so an updated goal from Settings shows immediately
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
        tvDate = findViewById(R.id.tvDate);
        tvWaterValue = findViewById(R.id.tvWaterValue);
        tvMealsValue = findViewById(R.id.tvMealsValue);
        tvWorkoutValue = findViewById(R.id.tvWorkoutValue);
        tvMoodStatus = findViewById(R.id.tvMoodStatus);
        tvSymptomsStatus = findViewById(R.id.tvSymptomsStatus);

        btnWaterPlus = findViewById(R.id.btnWaterPlus);
        btnWaterMinus = findViewById(R.id.btnWaterMinus);
        btnMealsPlus = findViewById(R.id.btnMealsPlus);
        btnMealsMinus = findViewById(R.id.btnMealsMinus);
        btnWorkoutPlus = findViewById(R.id.btnWorkoutPlus);
        btnWorkoutMinus = findViewById(R.id.btnWorkoutMinus);
        btnSaveTracking = findViewById(R.id.btnSaveTracking);

        cardMood = findViewById(R.id.cardMood);
        cardSymptoms = findViewById(R.id.cardSymptoms);
        btnNextDate = findViewById(R.id.btnNextDate);
        btnPrevDate = findViewById(R.id.btnPrevDate);
    }

    private void setupDatePicker() {
        tvDate.setOnClickListener(v -> showDatePicker());

        btnPrevDate.setOnClickListener(v -> {
            currentCalendar.add(Calendar.DAY_OF_YEAR, -1);
            updateDateDisplay();
            loadForCurrentDate();
        });

        btnNextDate.setOnClickListener(v -> {
            if (isToday()) {
                Toast.makeText(this, "Cannot select future date", Toast.LENGTH_SHORT).show();
            } else {
                currentCalendar.add(Calendar.DAY_OF_YEAR, 1);
                updateDateDisplay();
                loadForCurrentDate();
            }
        });
    }

    private void showDatePicker() {
        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    currentCalendar.set(year, month, dayOfMonth);
                    updateDateDisplay();
                    loadForCurrentDate();
                },
                currentCalendar.get(Calendar.YEAR),
                currentCalendar.get(Calendar.MONTH),
                currentCalendar.get(Calendar.DAY_OF_MONTH));
        dialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        dialog.show();
    }

    private void updateDateDisplay() {
        tvDate.setText(displayFormat.format(currentCalendar.getTime()));
    }

    private boolean isToday() {
        Calendar today = Calendar.getInstance();
        return today.get(Calendar.YEAR) == currentCalendar.get(Calendar.YEAR)
                && today.get(Calendar.DAY_OF_YEAR) == currentCalendar.get(Calendar.DAY_OF_YEAR);
    }

    private void setEditingEnabled(boolean enabled) {
        btnWaterPlus.setEnabled(enabled);
        btnWaterMinus.setEnabled(enabled);
        btnMealsPlus.setEnabled(enabled);
        btnMealsMinus.setEnabled(enabled);
        btnWorkoutPlus.setEnabled(enabled);
        btnWorkoutMinus.setEnabled(enabled);
        cardMood.setEnabled(enabled);
        cardSymptoms.setEnabled(enabled);

        float alpha = enabled ? 1.0f : 0.5f;
        btnWaterPlus.setAlpha(alpha);
        btnWaterMinus.setAlpha(alpha);
        btnMealsPlus.setAlpha(alpha);
        btnMealsMinus.setAlpha(alpha);
        btnWorkoutPlus.setAlpha(alpha);
        btnWorkoutMinus.setAlpha(alpha);

        btnSaveTracking.setVisibility(enabled ? View.VISIBLE : View.GONE);
        btnNextDate.setEnabled(!isToday());
        btnNextDate.setAlpha(isToday() ? 0.3f : 1.0f);
    }

    private void setupClickListeners() {
        // Water + caps at the user's water goal
        btnWaterPlus.setOnClickListener(v -> {
            if (waterAmount + 0.25 <= waterGoal) { waterAmount += 0.25; updateUI(); }
            else Toast.makeText(this, "You've reached your water goal", Toast.LENGTH_SHORT).show();
        });
        btnWaterMinus.setOnClickListener(v -> { if (waterAmount >= 0.25) { waterAmount -= 0.25; updateUI(); } });

        // Meals + caps at the meals goal
        btnMealsPlus.setOnClickListener(v -> {
            if (mealsCount < mealsGoal) { mealsCount++; updateUI(); }
            else Toast.makeText(this, "You've reached your meals goal", Toast.LENGTH_SHORT).show();
        });
        btnMealsMinus.setOnClickListener(v -> { if (mealsCount > 0) { mealsCount--; updateUI(); } });

        // Workout + caps at the workout goal
        btnWorkoutPlus.setOnClickListener(v -> {
            if (workoutMinutes + 5 <= workoutGoal) { workoutMinutes += 5; updateUI(); }
            else Toast.makeText(this, "You've reached your workout goal", Toast.LENGTH_SHORT).show();
        });
        btnWorkoutMinus.setOnClickListener(v -> { if (workoutMinutes >= 5) { workoutMinutes -= 5; updateUI(); } });

        cardMood.setOnClickListener(v -> showMoodDialog());
        cardSymptoms.setOnClickListener(v -> showSymptomsDialog());

        btnSaveTracking.setOnClickListener(v -> saveTracking());
    }

    private void showMoodDialog() {
        final String[] labels = {"Happy", "Good", "Neutral", "Sad", "Stressed"};
        final String[] enums  = {"HAPPY", "GOOD", "NEUTRAL", "SAD", "STRESSED"};
        new MaterialAlertDialogBuilder(this, R.style.DialogTheme)
                .setTitle("Select your mood")
                .setItems(labels, (dialog, which) -> {
                    currentMood = enums[which];
                    updateUI();
                })
                .show();
    }

    // ---------- Symptoms dialog with per-item delete + side-by-side ADD/DONE ----------
    private void showSymptomsDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_symptoms, null);
        LinearLayout llList = dialogView.findViewById(R.id.llSymptomList);
        TextView tvHint = dialogView.findViewById(R.id.tvNoSymptomsHint);
        EditText etNew = dialogView.findViewById(R.id.etNewSymptom);
        MaterialButton btnAdd = dialogView.findViewById(R.id.btnAddSymptom);
        MaterialButton btnDone = dialogView.findViewById(R.id.btnDoneSymptom);

        renderSymptomRows(llList, tvHint);

        AlertDialog dialog = new MaterialAlertDialogBuilder(this, R.style.DialogTheme)
                .setTitle("Symptoms")
                .setView(dialogView)
                .create();

        btnAdd.setOnClickListener(v -> {
            String text = etNew.getText().toString().trim();
            if (!text.isEmpty()) {
                symptoms.add(text);
                etNew.setText("");
                renderSymptomRows(llList, tvHint);
                updateUI();
            }
        });

        btnDone.setOnClickListener(v -> {
            updateUI();
            dialog.dismiss();
        });

        dialog.show();
    }

    private void renderSymptomRows(LinearLayout container, TextView hint) {
        container.removeAllViews();
        if (symptoms.isEmpty()) {
            hint.setVisibility(View.VISIBLE);
            return;
        }
        hint.setVisibility(View.GONE);
        for (int i = 0; i < symptoms.size(); i++) {
            final int index = i;
            View row = LayoutInflater.from(this).inflate(R.layout.item_symptom, container, false);
            ((TextView) row.findViewById(R.id.tvSymptomText)).setText(symptoms.get(i));
            row.findViewById(R.id.btnRemoveSymptom).setOnClickListener(v -> {
                symptoms.remove(index);
                renderSymptomRows(container, hint);
                updateUI();
            });
            container.addView(row);
        }
    }

    private void updateUI() {
        tvWaterValue.setText(String.format(Locale.getDefault(), "%.1f / %.1f L", waterAmount, waterGoal));
        tvMealsValue.setText(String.format(Locale.getDefault(), "%d / %d", mealsCount, mealsGoal));
        tvWorkoutValue.setText(String.format(Locale.getDefault(), "%d / %d min", workoutMinutes, workoutGoal));
        tvMoodStatus.setText(currentMood == null ? "—" : prettify(currentMood));

        if (symptoms.isEmpty()) {
            tvSymptomsStatus.setText(getString(R.string.status_no_symptoms));
        } else {
            tvSymptomsStatus.setText(String.join("\n", symptoms));
        }
    }

    // ---------- Networking ----------
    private void loadForCurrentDate() {
        String date = apiFormat.format(currentCalendar.getTime());
        apiService.getTracking(date).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<DailyTrackingResponse>> call,
                                   @NonNull Response<ApiResponse<DailyTrackingResponse>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    DailyTrackingResponse d = response.body().getData();
                    waterAmount = d.getWaterIntakeL();
                    waterGoal = d.getWaterGoalL();
                    mealsCount = d.getMealsCount();
                    mealsGoal = d.getMealsGoal();
                    workoutMinutes = d.getWorkoutMinutes();
                    workoutGoal = d.getWorkoutGoalMinutes();
                    currentMood = d.getMood();

                    symptoms.clear();
                    String s = d.getSymptoms();
                    if (s != null && !s.trim().isEmpty() && !s.trim().equalsIgnoreCase("None")) {
                        for (String part : s.split("\\n")) {
                            String p = part.trim();
                            if (!p.isEmpty()) symptoms.add(p);
                        }
                    }

                    updateUI();
                    setEditingEnabled(isToday());
                }
            }
            @Override
            public void onFailure(@NonNull Call<ApiResponse<DailyTrackingResponse>> call, @NonNull Throwable t) {
                Toast.makeText(DailyTrackingActivity.this, getString(R.string.error_network), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void saveTracking() {
        if (!isToday()) {
            Toast.makeText(this, "You can only edit today's record", Toast.LENGTH_SHORT).show();
            return;
        }

        // require at least one value before saving
        boolean hasData = waterAmount > 0 || mealsCount > 0 || workoutMinutes > 0
                || currentMood != null || !symptoms.isEmpty();
        if (!hasData) {
            Toast.makeText(this, "Please enter at least one value before saving", Toast.LENGTH_SHORT).show();
            return;
        }

        String date = apiFormat.format(currentCalendar.getTime());
        String symptomsToSend = symptoms.isEmpty() ? null : String.join("\n", symptoms);

        DailyTrackingRequest req = new DailyTrackingRequest(
                date, waterAmount, mealsCount, workoutMinutes, currentMood, symptomsToSend);

        btnSaveTracking.setEnabled(false);
        apiService.saveTracking(req).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<DailyTrackingResponse>> call,
                                   @NonNull Response<ApiResponse<DailyTrackingResponse>> response) {
                btnSaveTracking.setEnabled(true);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(DailyTrackingActivity.this, R.string.success_record_saved, Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(DailyTrackingActivity.this, "Could not save", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(@NonNull Call<ApiResponse<DailyTrackingResponse>> call, @NonNull Throwable t) {
                btnSaveTracking.setEnabled(true);
                Toast.makeText(DailyTrackingActivity.this, getString(R.string.error_network), Toast.LENGTH_LONG).show();
            }
        });
    }

    private String prettify(String s) {
        if (s == null || s.isEmpty()) return "—";
        return s.substring(0, 1).toUpperCase(Locale.getDefault()) + s.substring(1).toLowerCase(Locale.getDefault());
    }
}