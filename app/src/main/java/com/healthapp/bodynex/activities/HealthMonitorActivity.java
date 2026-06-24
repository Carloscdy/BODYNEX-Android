package com.healthapp.bodynex.activities;

import android.app.DatePickerDialog;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.healthapp.bodynex.R;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class HealthMonitorActivity extends AppCompatActivity {

    private TextView tvMainValue, tvMainUnit, tvMainStatus, tvCurrentDateTime;
    private TextView labelLow, labelNormal, labelHigh;
    private ImageView ivGaugePointer;
    private LinearLayout llHistory;
    private MaterialButtonToggleGroup toggleGroup;
    private MaterialButton btnBloodPressure, btnBloodSugar, btnAddNewReading;

    private boolean isSugarMode = false; // Default to Blood Pressure
    private Calendar selectedDate = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_health_monitor);

        initViews();
        setupToolbar();
        setupToggle();
        updateUI();
    }

    private void initViews() {
        tvMainValue = findViewById(R.id.tvMainValue);
        tvMainUnit = findViewById(R.id.tvMainUnit);
        tvMainStatus = findViewById(R.id.tvMainStatus);
        tvCurrentDateTime = findViewById(R.id.tvCurrentDateTime);
        ivGaugePointer = findViewById(R.id.ivGaugePointer);
        llHistory = findViewById(R.id.llHistory);
        toggleGroup = findViewById(R.id.toggleGroup);
        btnBloodPressure = findViewById(R.id.btnBloodPressure);
        btnBloodSugar = findViewById(R.id.btnBloodSugar);
        btnAddNewReading = findViewById(R.id.btnAddNewReading);
        
        labelLow = findViewById(R.id.labelLow);
        labelNormal = findViewById(R.id.labelNormal);
        labelHigh = findViewById(R.id.labelHigh);

        btnAddNewReading.setOnClickListener(v -> showAddReadingDialog());
        findViewById(R.id.tvCurrentDateTime).setOnClickListener(v -> showDatePicker());
        // Also make the row clickable if needed, but the user specifically mentioned clicking the time.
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

    private void setupToggle() {
        toggleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                if (checkedId == R.id.btnBloodPressure) {
                    isSugarMode = false;
                } else if (checkedId == R.id.btnBloodSugar) {
                    isSugarMode = true;
                }
                updateToggleStyles();
                updateUI();
            }
        });
        
        // Set default selection
        toggleGroup.check(R.id.btnBloodPressure);
        updateToggleStyles();
    }

    private void updateToggleStyles() {
        int activeBg = getResources().getColor(R.color.colorPrimary, getTheme());
        int activeText = getResources().getColor(R.color.colorTextWhite, getTheme());
        int inactiveBg = getResources().getColor(R.color.colorCard, getTheme());
        int inactiveText = getResources().getColor(R.color.colorTextPrimary, getTheme());

        if (isSugarMode) {
            btnBloodSugar.setBackgroundTintList(ColorStateList.valueOf(activeBg));
            btnBloodSugar.setTextColor(activeText);
            btnBloodPressure.setBackgroundTintList(ColorStateList.valueOf(inactiveBg));
            btnBloodPressure.setTextColor(inactiveText);
        } else {
            btnBloodPressure.setBackgroundTintList(ColorStateList.valueOf(activeBg));
            btnBloodPressure.setTextColor(activeText);
            btnBloodSugar.setBackgroundTintList(ColorStateList.valueOf(inactiveBg));
            btnBloodSugar.setTextColor(inactiveText);
        }
    }

    private void showDatePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            selectedDate.set(Calendar.YEAR, year);
            selectedDate.set(Calendar.MONTH, month);
            selectedDate.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy  hh:mm a", Locale.getDefault());
            tvCurrentDateTime.setText(sdf.format(selectedDate.getTime()));
            
            // In a real app, here you would fetch history for this specific date from backend
            Toast.makeText(this, "Showing records for " + new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(selectedDate.getTime()), Toast.LENGTH_SHORT).show();
        }, selectedDate.get(Calendar.YEAR), selectedDate.get(Calendar.MONTH), selectedDate.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }

    private void showAddReadingDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_reading, null);
        
        View llBPInputs = dialogView.findViewById(R.id.llBPInputs);
        View llSugarInputs = dialogView.findViewById(R.id.llSugarInputs);
        
        TextInputEditText etSystolic = dialogView.findViewById(R.id.etSystolic);
        TextInputEditText etDiastolic = dialogView.findViewById(R.id.etDiastolic);
        TextInputEditText etSugar = dialogView.findViewById(R.id.etSugar);
        RadioButton rbFasting = dialogView.findViewById(R.id.rbFasting);

        if (isSugarMode) {
            llBPInputs.setVisibility(View.GONE);
            llSugarInputs.setVisibility(View.VISIBLE);
        } else {
            llBPInputs.setVisibility(View.VISIBLE);
            llSugarInputs.setVisibility(View.GONE);
        }

        new MaterialAlertDialogBuilder(this, R.style.DialogTheme)
                .setTitle(isSugarMode ? R.string.label_blood_sugar : R.string.label_blood_pressure)
                .setView(dialogView)
                .setPositiveButton(R.string.btn_save, (dialog, which) -> {
                    if (isSugarMode) {
                        String sugarStr = etSugar != null && etSugar.getText() != null ? etSugar.getText().toString().trim() : "";
                        if (validateSugar(sugarStr)) {
                            saveSugarReading(Integer.parseInt(sugarStr), rbFasting.isChecked());
                        }
                    } else {
                        String systolicStr = etSystolic != null && etSystolic.getText() != null ? etSystolic.getText().toString().trim() : "";
                        String diastolicStr = etDiastolic != null && etDiastolic.getText() != null ? etDiastolic.getText().toString().trim() : "";
                        if (validateBP(systolicStr, diastolicStr)) {
                            saveBPReading(Integer.parseInt(systolicStr), Integer.parseInt(diastolicStr));
                        }
                    }
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    private boolean validateSugar(String sugarStr) {
        if (sugarStr.isEmpty()) {
            Toast.makeText(this, R.string.error_required_field, Toast.LENGTH_SHORT).show();
            return false;
        }
        try {
            int val = Integer.parseInt(sugarStr);
            if (val < 50 || val > 500) {
                Toast.makeText(this, R.string.error_invalid_sugar, Toast.LENGTH_LONG).show();
                return false;
            }
        } catch (NumberFormatException e) {
            return false;
        }
        return true;
    }

    private boolean validateBP(String sysStr, String diaStr) {
        if (sysStr.isEmpty() || diaStr.isEmpty()) {
            Toast.makeText(this, R.string.error_required_field, Toast.LENGTH_SHORT).show();
            return false;
        }
        try {
            int sys = Integer.parseInt(sysStr);
            int dia = Integer.parseInt(diaStr);
            if (sys < 70 || sys > 250 || dia < 40 || dia > 150) {
                Toast.makeText(this, R.string.error_invalid_bp, Toast.LENGTH_LONG).show();
                return false;
            }
        } catch (NumberFormatException e) {
            return false;
        }
        return true;
    }

    private void saveSugarReading(int value, boolean isFasting) {
        tvMainValue.setText(String.valueOf(value));
        tvMainUnit.setText(getString(R.string.unit_mgdl));
        
        float bias;
        String status;
        int color;

        if (isFasting) {
            if (value < 100) {
                bias = 0.15f; status = getString(R.string.label_normal); color = getResources().getColor(R.color.colorSuccess, getTheme());
            } else if (value <= 125) {
                bias = 0.5f; status = getString(R.string.label_prediabetes); color = getResources().getColor(R.color.colorWarning, getTheme());
            } else {
                bias = 0.85f; status = getString(R.string.label_diabetes); color = getResources().getColor(R.color.colorDanger, getTheme());
            }
        } else {
            // Post-Prandial
            if (value < 140) {
                bias = 0.15f; status = getString(R.string.label_normal); color = getResources().getColor(R.color.colorSuccess, getTheme());
            } else if (value <= 199) {
                bias = 0.5f; status = getString(R.string.label_prediabetes); color = getResources().getColor(R.color.colorWarning, getTheme());
            } else {
                bias = 0.85f; status = getString(R.string.label_diabetes); color = getResources().getColor(R.color.colorDanger, getTheme());
            }
        }

        updateGauge(bias, status, color);
        addHistoryRecord(value + " mg/dL" + (isFasting ? " (Fasting)" : " (PP)"));
    }

    private void saveBPReading(int systolic, int diastolic) {
        tvMainValue.setText(String.format(Locale.getDefault(), "%d/%d", systolic, diastolic));
        tvMainUnit.setText(getString(R.string.unit_mmhg));

        float bias;
        String status;
        int color;

        if (systolic < 90) {
            bias = 0.15f; status = getString(R.string.label_low); color = getResources().getColor(R.color.colorWarning, getTheme());
        } else if (systolic <= 120) {
            bias = 0.5f; status = getString(R.string.label_normal); color = getResources().getColor(R.color.colorSuccess, getTheme());
        } else {
            bias = 0.85f; status = getString(R.string.label_high); color = getResources().getColor(R.color.colorDanger, getTheme());
        }

        updateGauge(bias, status, color);
        addHistoryRecord(systolic + "/" + diastolic + " mmHg");
    }

    private void updateGauge(float bias, String status, int color) {
        tvMainStatus.setText(status);
        tvMainStatus.setTextColor(color);
        
        ConstraintLayout.LayoutParams params = (ConstraintLayout.LayoutParams) ivGaugePointer.getLayoutParams();
        params.horizontalBias = bias;
        ivGaugePointer.setLayoutParams(params);
        ivGaugePointer.setColorFilter(color);
        
        tvCurrentDateTime.setText(new SimpleDateFormat("MMM dd, yyyy  hh:mm a", Locale.getDefault()).format(new Date()));
    }

    private void addHistoryRecord(String value) {
        String date = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(new Date());
        addHistoryItem(date, value);
        Toast.makeText(this, R.string.success_record_saved, Toast.LENGTH_SHORT).show();
    }

    private void updateUI() {
        llHistory.removeAllViews();
        
        if (isSugarMode) {
            labelLow.setText(R.string.label_normal);
            labelNormal.setText(R.string.label_prediabetes);
            labelHigh.setText(R.string.label_diabetes);
            
            tvMainValue.setText("125");
            tvMainUnit.setText(getString(R.string.unit_mgdl));
            updateGauge(0.5f, getString(R.string.label_prediabetes), getResources().getColor(R.color.colorWarning, getTheme()));
            
            addHistoryItem("May 14, 2025", "118 mg/dL (Fasting)");
            addHistoryItem("May 13, 2025", "125 mg/dL (PP)");
        } else {
            labelLow.setText(R.string.label_low);
            labelNormal.setText(R.string.label_normal);
            labelHigh.setText(R.string.label_high);
            
            tvMainValue.setText("120/80");
            tvMainUnit.setText(getString(R.string.unit_mmhg));
            updateGauge(0.5f, getString(R.string.label_normal), getResources().getColor(R.color.colorSuccess, getTheme()));

            addHistoryItem("May 14, 2025", "122/82 mmHg");
            addHistoryItem("May 13, 2025", "118/78 mmHg");
        }
    }

    private void addHistoryItem(String date, String value) {
        View view = LayoutInflater.from(this).inflate(R.layout.item_health_history, llHistory, false);
        TextView tvDate = view.findViewById(R.id.tvHistoryDate);
        TextView tvValue = view.findViewById(R.id.tvHistoryValue);
        tvDate.setText(date);
        tvValue.setText(value);
        llHistory.addView(view, 0);
    }
}