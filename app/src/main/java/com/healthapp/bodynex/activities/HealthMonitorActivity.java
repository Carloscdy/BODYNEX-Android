package com.healthapp.bodynex.activities;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.healthapp.bodynex.R;
import com.healthapp.bodynex.api.ApiClient;
import com.healthapp.bodynex.api.ApiService;
import com.healthapp.bodynex.models.ApiResponse;
import com.healthapp.bodynex.models.BpRequest;
import com.healthapp.bodynex.models.BpResponse;
import com.healthapp.bodynex.models.SugarRequest;
import com.healthapp.bodynex.models.SugarResponse;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HealthMonitorActivity extends AppCompatActivity {

    private TextView tvMainValue, tvMainUnit, tvMainStatus, tvCurrentDateTime;
    private TextView labelLow, labelNormal, labelHigh;
    private ImageView ivGaugePointer;
    private LinearLayout llHistory;
    private MaterialButtonToggleGroup toggleGroup;
    private MaterialButton btnBloodPressure, btnBloodSugar, btnAddNewReading;

    private boolean isSugarMode = false;

    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_health_monitor);

        apiService = ApiClient.getApiService(this);

        initViews();
        setupToolbar();
        setupToggle();
        refresh();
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
        tvCurrentDateTime.setText(new SimpleDateFormat("MMM dd, yyyy  hh:mm a", Locale.getDefault())
                .format(new java.util.Date()));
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
                isSugarMode = (checkedId == R.id.btnBloodSugar);
                updateToggleStyles();
                refresh();
            }
        });
        toggleGroup.check(R.id.btnBloodPressure);
        updateToggleStyles();
    }

    private void updateToggleStyles() {
        int activeBg = getColor(R.color.colorPrimary);
        int activeText = getColor(R.color.colorTextWhite);
        int inactiveBg = getColor(R.color.colorCard);
        int inactiveText = getColor(R.color.colorTextPrimary);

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

    // ---------- Gauge label setup per mode ----------
    private void applyModeLabels() {
        if (isSugarMode) {
            labelLow.setText(R.string.label_normal);
            labelNormal.setText(R.string.label_prediabetes);
            labelHigh.setText(R.string.label_diabetes);
            tvMainUnit.setText(getString(R.string.unit_mgdl));
        } else {
            labelLow.setText(R.string.label_low);
            labelNormal.setText(R.string.label_normal);
            labelHigh.setText(R.string.label_high);
            tvMainUnit.setText(getString(R.string.unit_mmhg));
        }
    }

    // ---------- Load latest + history from backend ----------
    private void refresh() {
        applyModeLabels();
        llHistory.removeAllViews();
        if (isSugarMode) loadSugar(); else loadBp();
    }

    private void loadBp() {
        apiService.getBpHistory().enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<List<BpResponse>>> call,
                                   @NonNull Response<ApiResponse<List<BpResponse>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    List<BpResponse> list = response.body().getData();
                    if (isSugarMode) return; // user switched while loading
                    llHistory.removeAllViews();
                    if (list.isEmpty()) {
                        showEmptyMain();
                    } else {
                        BpResponse latest = list.get(0);
                        tvMainValue.setText(String.format(Locale.getDefault(), "%d/%d",
                                latest.getSystolic(), latest.getDiastolic()));
                        applyBpGauge(latest.getSystolic(), latest.getDiastolic(), latest.getStatus());
                        for (BpResponse r : list) {
                            addHistoryItem(datePart(r.getRecordedAt()),
                                    r.getSystolic() + "/" + r.getDiastolic() + " mmHg");
                        }
                    }
                }
            }
            @Override public void onFailure(@NonNull Call<ApiResponse<List<BpResponse>>> call, @NonNull Throwable t) {}
        });
    }

    private void loadSugar() {
        apiService.getSugarHistory().enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<List<SugarResponse>>> call,
                                   @NonNull Response<ApiResponse<List<SugarResponse>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    List<SugarResponse> list = response.body().getData();
                    if (!isSugarMode) return;
                    llHistory.removeAllViews();
                    if (list.isEmpty()) {
                        showEmptyMain();
                    } else {
                        SugarResponse latest = list.get(0);
                        tvMainValue.setText(String.valueOf(latest.getSugarLevel()));
                        applySugarGauge(latest.getStatus());
                        for (SugarResponse r : list) {
                            String ctx = "FASTING".equals(r.getContext()) ? " (Fasting)"
                                    : "POST_PRANDIAL".equals(r.getContext()) ? " (PP)" : " (Random)";
                            addHistoryItem(datePart(r.getRecordedAt()), r.getSugarLevel() + " mg/dL" + ctx);
                        }
                    }
                }
            }
            @Override public void onFailure(@NonNull Call<ApiResponse<List<SugarResponse>>> call, @NonNull Throwable t) {}
        });
    }

    private void showEmptyMain() {
        tvMainValue.setText("--");
        tvMainStatus.setText("No readings yet");
        tvMainStatus.setTextColor(getColor(R.color.colorTextSecondary));
    }

    // ---------- Gauge helpers (status comes from backend) ----------
    private void applyBpGauge(int sys, int dia, String status) {
        float bias; int color;
        switch (status) {
            case "LOW":      bias = 0.15f; color = getColor(R.color.colorWarning); break;
            case "NORMAL":   bias = 0.4f;  color = getColor(R.color.colorSuccess); break;
            case "ELEVATED": bias = 0.6f;  color = getColor(R.color.colorWarning); break;
            default:         bias = 0.85f; color = getColor(R.color.colorDanger);  break; // HIGH
        }
        setGauge(bias, prettify(status), color);
    }

    private void applySugarGauge(String status) {
        float bias; int color;
        switch (status) {
            case "LOW":         bias = 0.1f;  color = getColor(R.color.colorWarning); break;
            case "NORMAL":      bias = 0.2f;  color = getColor(R.color.colorSuccess); break;
            case "PREDIABETES": bias = 0.5f;  color = getColor(R.color.colorWarning); break;
            default:            bias = 0.85f; color = getColor(R.color.colorDanger);  break; // DIABETES
        }
        setGauge(bias, prettify(status), color);
    }

    private void setGauge(float bias, String status, int color) {
        tvMainStatus.setText(status);
        tvMainStatus.setTextColor(color);
        ConstraintLayout.LayoutParams params = (ConstraintLayout.LayoutParams) ivGaugePointer.getLayoutParams();
        params.horizontalBias = bias;
        ivGaugePointer.setLayoutParams(params);
        ivGaugePointer.setColorFilter(color);
    }

    // ---------- Add reading dialog ----------
    private void showAddReadingDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_reading, null);
        View llBPInputs = dialogView.findViewById(R.id.llBPInputs);
        View llSugarInputs = dialogView.findViewById(R.id.llSugarInputs);
        TextInputEditText etSystolic = dialogView.findViewById(R.id.etSystolic);
        TextInputEditText etDiastolic = dialogView.findViewById(R.id.etDiastolic);
        TextInputEditText etSugar = dialogView.findViewById(R.id.etSugar);
        RadioButton rbFasting = dialogView.findViewById(R.id.rbFasting);

        llBPInputs.setVisibility(isSugarMode ? View.GONE : View.VISIBLE);
        llSugarInputs.setVisibility(isSugarMode ? View.VISIBLE : View.GONE);

        new MaterialAlertDialogBuilder(this, R.style.DialogTheme)
                .setTitle(isSugarMode ? R.string.label_blood_sugar : R.string.label_blood_pressure)
                .setView(dialogView)
                .setPositiveButton(R.string.btn_save, (dialog, which) -> {
                    if (isSugarMode) {
                        String s = text(etSugar);
                        if (validateSugar(s)) {
                            String ctx = rbFasting.isChecked() ? "FASTING" : "POST_PRANDIAL";
                            saveSugar(Integer.parseInt(s), ctx);
                        }
                    } else {
                        String sys = text(etSystolic), dia = text(etDiastolic);
                        if (validateBP(sys, dia)) {
                            saveBp(Integer.parseInt(sys), Integer.parseInt(dia));
                        }
                    }
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    private void saveBp(int systolic, int diastolic) {
        apiService.saveBp(new BpRequest(systolic, diastolic, null)).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<BpResponse>> call,
                                   @NonNull Response<ApiResponse<BpResponse>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(HealthMonitorActivity.this, R.string.success_record_saved, Toast.LENGTH_SHORT).show();
                    refresh();
                } else {
                    Toast.makeText(HealthMonitorActivity.this, "Could not save", Toast.LENGTH_SHORT).show();
                }
            }
            @Override public void onFailure(@NonNull Call<ApiResponse<BpResponse>> call, @NonNull Throwable t) {
                Toast.makeText(HealthMonitorActivity.this, getString(R.string.error_network), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void saveSugar(int value, String context) {
        apiService.saveSugar(new SugarRequest(value, context)).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<SugarResponse>> call,
                                   @NonNull Response<ApiResponse<SugarResponse>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(HealthMonitorActivity.this, R.string.success_record_saved, Toast.LENGTH_SHORT).show();
                    refresh();
                } else {
                    Toast.makeText(HealthMonitorActivity.this, "Could not save", Toast.LENGTH_SHORT).show();
                }
            }
            @Override public void onFailure(@NonNull Call<ApiResponse<SugarResponse>> call, @NonNull Throwable t) {
                Toast.makeText(HealthMonitorActivity.this, getString(R.string.error_network), Toast.LENGTH_LONG).show();
            }
        });
    }

    // ---------- Validation ----------
    private boolean validateSugar(String s) {
        if (s.isEmpty()) { toast(R.string.error_required_field); return false; }
        try {
            int v = Integer.parseInt(s);
            if (v < 30 || v > 600) { toast(R.string.error_invalid_sugar); return false; }
        } catch (NumberFormatException e) { return false; }
        return true;
    }

    private boolean validateBP(String sysStr, String diaStr) {
        if (sysStr.isEmpty() || diaStr.isEmpty()) { toast(R.string.error_required_field); return false; }
        try {
            int sys = Integer.parseInt(sysStr), dia = Integer.parseInt(diaStr);
            if (sys < 70 || sys > 250 || dia < 40 || dia > 150) { toast(R.string.error_invalid_bp); return false; }
        } catch (NumberFormatException e) { return false; }
        return true;
    }

    // ---------- Helpers ----------
    private void addHistoryItem(String date, String value) {
        View view = LayoutInflater.from(this).inflate(R.layout.item_health_history, llHistory, false);
        ((TextView) view.findViewById(R.id.tvHistoryDate)).setText(date);
        ((TextView) view.findViewById(R.id.tvHistoryValue)).setText(value);
        llHistory.addView(view);
    }

    private String datePart(String iso) {
        // iso like 2026-07-03T10:21:33 -> 2026-07-03
        if (iso == null) return "";
        return iso.length() >= 10 ? iso.substring(0, 10) : iso;
    }

    private String prettify(String s) {
        if (s == null || s.isEmpty()) return "";
        return s.substring(0, 1).toUpperCase(Locale.getDefault()) + s.substring(1).toLowerCase(Locale.getDefault());
    }

    private String text(TextInputEditText e) {
        return (e != null && e.getText() != null) ? e.getText().toString().trim() : "";
    }

    private void toast(int resId) {
        Toast.makeText(this, resId, Toast.LENGTH_SHORT).show();
    }
}