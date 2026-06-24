package com.healthapp.bodynex.activities;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.healthapp.bodynex.R;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class DailyTrackingActivity extends AppCompatActivity {

    private TextView tvDate;
    private Calendar currentCalendar;
    private SimpleDateFormat dateFormat;

    private TextView tvWaterValue, tvMealsValue, tvWorkoutValue, tvMoodStatus, tvSymptomsStatus;
    private MaterialButton btnWaterPlus, btnWaterMinus, btnMealsPlus, btnMealsMinus, btnWorkoutPlus, btnWorkoutMinus, btnSaveTracking;
    private View cardMood, cardSymptoms;
    private ImageButton btnNextDate;

    private double waterAmount = 2.0;
    private int mealsCount = 2;
    private int workoutMinutes = 30;
    private String currentMood = "Good";
    private String currentSymptoms = "No Symptoms";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_daily_tracking);

        initToolbar();
        initViews();
        setupDatePicker();
        setupClickListeners();
        checkIfToday();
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

        updateUI();
    }

    private void setupDatePicker() {
        currentCalendar = Calendar.getInstance();
        dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        updateDateDisplay();

        tvDate.setOnClickListener(v -> showDatePicker());

        ImageButton btnPrevDate = findViewById(R.id.btnPrevDate);

        btnPrevDate.setOnClickListener(v -> {
            currentCalendar.add(Calendar.DAY_OF_YEAR, -1);
            updateDateDisplay();
            checkIfToday();
        });

        btnNextDate.setOnClickListener(v -> {
            if (isToday()) {
                Toast.makeText(this, "Cannot select future date", Toast.LENGTH_SHORT).show();
            } else {
                currentCalendar.add(Calendar.DAY_OF_YEAR, 1);
                updateDateDisplay();
                checkIfToday();
            }
        });
    }

    private void showDatePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    currentCalendar.set(Calendar.YEAR, year);
                    currentCalendar.set(Calendar.MONTH, month);
                    currentCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    updateDateDisplay();
                    checkIfToday();
                },
                currentCalendar.get(Calendar.YEAR),
                currentCalendar.get(Calendar.MONTH),
                currentCalendar.get(Calendar.DAY_OF_MONTH));
        
        datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    private void updateDateDisplay() {
        tvDate.setText(dateFormat.format(currentCalendar.getTime()));
    }

    private boolean isToday() {
        Calendar today = Calendar.getInstance();
        return (today.get(Calendar.YEAR) == currentCalendar.get(Calendar.YEAR) &&
                today.get(Calendar.DAY_OF_YEAR) == currentCalendar.get(Calendar.DAY_OF_YEAR));
    }

    private void checkIfToday() {
        boolean today = isToday();
        setEditingEnabled(today);

        btnNextDate.setEnabled(!today);
        btnNextDate.setAlpha(today ? 0.3f : 1.0f);

        if (!today) {
            waterAmount = 1.5;
            mealsCount = 3;
            workoutMinutes = 45;
            currentMood = "Neutral";
            currentSymptoms = "Headache";
        } else {
            waterAmount = 2.0;
            mealsCount = 2;
            workoutMinutes = 30;
            currentMood = "Good";
            currentSymptoms = "No Symptoms";
        }
        updateUI();
    }

    private void setEditingEnabled(boolean enabled) {
        btnWaterPlus.setEnabled(enabled);
        btnWaterMinus.setEnabled(enabled);
        btnMealsPlus.setEnabled(enabled);
        btnMealsMinus.setEnabled(enabled);
        btnWorkoutPlus.setEnabled(enabled);
        btnWorkoutMinus.setEnabled(enabled);
        btnSaveTracking.setEnabled(enabled);
        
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
    }

    private void setupClickListeners() {
        btnWaterPlus.setOnClickListener(v -> {
            if (waterAmount < 5.0) {
                waterAmount += 0.25;
                updateUI();
            }
        });
        btnWaterMinus.setOnClickListener(v -> {
            if (waterAmount >= 0.25) {
                waterAmount -= 0.25;
                updateUI();
            }
        });

        btnMealsPlus.setOnClickListener(v -> {
            if (mealsCount < 10) {
                mealsCount++;
                updateUI();
            }
        });
        btnMealsMinus.setOnClickListener(v -> {
            if (mealsCount > 0) {
                mealsCount--;
                updateUI();
            }
        });

        btnWorkoutPlus.setOnClickListener(v -> {
            if (workoutMinutes < 300) {
                workoutMinutes += 5;
                updateUI();
            }
        });
        btnWorkoutMinus.setOnClickListener(v -> {
            if (workoutMinutes >= 5) {
                workoutMinutes -= 5;
                updateUI();
            }
        });

        cardMood.setOnClickListener(v -> showMoodDialog());
        cardSymptoms.setOnClickListener(v -> showSymptomsDialog());

        btnSaveTracking.setOnClickListener(v -> {
            Toast.makeText(this, R.string.success_record_saved, Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void showMoodDialog() {
        final String[] moods = {"Great", "Good", "Neutral", "Sad", "Anxious", "Tired"};
        new MaterialAlertDialogBuilder(this, R.style.DialogTheme)
                .setTitle("Select your mood")
                .setItems(moods, (dialog, which) -> {
                    currentMood = moods[which];
                    updateUI();
                })
                .show();
    }

    private void showSymptomsDialog() {
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setHint("Type symptom here...");
        
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(48, 20, 48, 0);
        input.setLayoutParams(params);
        container.addView(input);

        new MaterialAlertDialogBuilder(this, R.style.DialogTheme)
                .setTitle("Enter Symptoms")
                .setView(container)
                .setPositiveButton("ADD", (dialog, which) -> {
                    String text = input.getText().toString().trim();
                    if (!text.isEmpty()) {
                        if (currentSymptoms.equals("No Symptoms") || currentSymptoms.equals("N/A")) {
                            currentSymptoms = text;
                        } else {
                            currentSymptoms = currentSymptoms + "\n" + text;
                        }
                        updateUI();
                    }
                })
                .setNegativeButton("CANCEL", (dialog, which) -> dialog.cancel())
                .show();
    }

    private void updateUI() {
        tvWaterValue.setText(String.format(Locale.getDefault(), "%.1f / 3.0 L", waterAmount));
        tvMealsValue.setText(String.format(Locale.getDefault(), "%d / 3", mealsCount));
        tvWorkoutValue.setText(String.format(Locale.getDefault(), "%d / 60 min", workoutMinutes));
        tvMoodStatus.setText(currentMood);
        tvSymptomsStatus.setText(currentSymptoms);
    }
}
