package com.healthapp.bodynex.activities;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.healthapp.bodynex.R;
import com.healthapp.bodynex.adapters.BmiHistoryAdapter;
import com.healthapp.bodynex.api.ApiClient;
import com.healthapp.bodynex.api.ApiService;
import com.healthapp.bodynex.models.ApiResponse;
import com.healthapp.bodynex.models.BmiRequest;
import com.healthapp.bodynex.models.BmiResponse;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BMICalculatorActivity extends AppCompatActivity {

    private SeekBar seekHeight, seekWeight;
    private TextView tvHeightValue, tvWeightValue, tvHeightUnit, tvWeightUnit, tvHeightLabel, tvWeightLabel;
    private TextView tvBMIResult, tvBMICategory, tvNoHistory;
    private ImageView ivIndicator;
    private MaterialButton btnMetric, btnUS, btnSaveBMI;
    private RecyclerView rvBmiHistory;

    private boolean isMetric = true;

    private ApiService apiService;
    private final List<BmiResponse> historyItems = new ArrayList<>();
    private BmiHistoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bmicalculator);

        apiService = ApiClient.getApiService(this);

        setupToolbar();
        initViews();
        setupHistory();
        setupBackPress();

        loadHistory();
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

    private void setupBackPress() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();
            }
        });
    }

    private void initViews() {
        seekHeight = findViewById(R.id.seekHeight);
        seekWeight = findViewById(R.id.seekWeight);

        tvHeightValue = findViewById(R.id.tvHeightValue);
        tvWeightValue = findViewById(R.id.tvWeightValue);
        tvHeightUnit = findViewById(R.id.tvHeightUnit);
        tvWeightUnit = findViewById(R.id.tvWeightUnit);
        tvHeightLabel = findViewById(R.id.tvHeightLabel);
        tvWeightLabel = findViewById(R.id.tvWeightLabel);

        tvBMIResult = findViewById(R.id.tvBMIResult);
        tvBMICategory = findViewById(R.id.tvBMICategory);
        ivIndicator = findViewById(R.id.ivIndicator);
        tvNoHistory = findViewById(R.id.tvNoHistory);
        rvBmiHistory = findViewById(R.id.rvBmiHistory);

        btnMetric = findViewById(R.id.btnMetric);
        btnUS = findViewById(R.id.btnUS);
        btnSaveBMI = findViewById(R.id.btnSaveBMI);

        MaterialButton btnCalculateBMI = findViewById(R.id.btnCalculateBMI);
        MaterialButtonToggleGroup toggleUnit = findViewById(R.id.toggleUnit);

        toggleUnit.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                updateUnitSystem(checkedId == R.id.btnMetric);
            }
        });

        btnMetric.post(() -> updateUnitSystem(true));

        SeekBar.OnSeekBarChangeListener listener = new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (seekBar.getId() == R.id.seekHeight) {
                    tvHeightValue.setText(String.valueOf(progress));
                } else {
                    tvWeightValue.setText(String.valueOf(progress));
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        };

        seekHeight.setOnSeekBarChangeListener(listener);
        seekWeight.setOnSeekBarChangeListener(listener);

        btnCalculateBMI.setOnClickListener(v -> calculateBMI());
        btnSaveBMI.setOnClickListener(v -> saveBmi());

        calculateBMI();
    }

    private void setupHistory() {
        adapter = new BmiHistoryAdapter(historyItems, this::confirmDelete);
        rvBmiHistory.setLayoutManager(new LinearLayoutManager(this));
        rvBmiHistory.setAdapter(adapter);
    }

    private void updateUnitSystem(boolean metric) {
        isMetric = metric;
        if (isMetric) {
            btnMetric.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.colorPrimary)));
            btnMetric.setTextColor(ContextCompat.getColor(this, R.color.colorTextWhite));
            btnUS.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.colorCard)));
            btnUS.setTextColor(ContextCompat.getColor(this, R.color.colorTextPrimary));

            tvHeightLabel.setText(getString(R.string.label_height_cm));
            tvWeightLabel.setText(getString(R.string.label_weight_kg));
            tvHeightUnit.setText(getString(R.string.unit_cm));
            tvWeightUnit.setText(getString(R.string.unit_kg));

            seekHeight.setMax(250);
            seekHeight.setProgress(175);
            seekWeight.setMax(200);
            seekWeight.setProgress(68);
        } else {
            btnUS.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.colorPrimary)));
            btnUS.setTextColor(ContextCompat.getColor(this, R.color.colorTextWhite));
            btnMetric.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.colorCard)));
            btnMetric.setTextColor(ContextCompat.getColor(this, R.color.colorTextPrimary));

            tvHeightLabel.setText(getString(R.string.label_height_in));
            tvWeightLabel.setText(getString(R.string.label_weight_lbs));
            tvHeightUnit.setText(getString(R.string.unit_in));
            tvWeightUnit.setText(getString(R.string.unit_lbs));

            seekHeight.setMax(100);
            seekHeight.setProgress(69);
            seekWeight.setMax(450);
            seekWeight.setProgress(150);
        }
        calculateBMI();
    }

    private void calculateBMI() {
        double bmi = getCalculatedBMI();
        tvBMIResult.setText(getString(R.string.format_bmi, bmi));

        if (bmi < 18.5) {
            tvBMICategory.setText(getString(R.string.bmi_underweight));
            tvBMICategory.setTextColor(ContextCompat.getColor(this, R.color.colorBMI));
        } else if (bmi < 25) {
            tvBMICategory.setText(getString(R.string.bmi_normal));
            tvBMICategory.setTextColor(ContextCompat.getColor(this, R.color.colorSuccess));
        } else if (bmi < 30) {
            tvBMICategory.setText(getString(R.string.bmi_overweight));
            tvBMICategory.setTextColor(ContextCompat.getColor(this, R.color.colorWarning));
        } else {
            tvBMICategory.setText(getString(R.string.bmi_obese));
            tvBMICategory.setTextColor(ContextCompat.getColor(this, R.color.colorDanger));
        }

        updateIndicator(bmi);
    }

    private double getCalculatedBMI() {
        if (isMetric) {
            double heightM = seekHeight.getProgress() / 100.0;
            double weightKg = seekWeight.getProgress();
            return (heightM == 0) ? 0 : weightKg / (heightM * heightM);
        } else {
            double heightInches = seekHeight.getProgress();
            double weightLbs = seekWeight.getProgress();
            return (heightInches == 0) ? 0 : 703 * weightLbs / (heightInches * heightInches);
        }
    }

    private double heightCmForSave() {
        return isMetric ? seekHeight.getProgress() : seekHeight.getProgress() * 2.54;
    }

    private double weightKgForSave() {
        return isMetric ? seekWeight.getProgress() : seekWeight.getProgress() * 0.453592;
    }

    private void saveBmi() {
        double heightCm = heightCmForSave();
        double weightKg = weightKgForSave();

        if (heightCm < 50 || weightKg < 10) {
            Toast.makeText(this, "Enter valid height and weight", Toast.LENGTH_SHORT).show();
            return;
        }

        btnSaveBMI.setEnabled(false);
        apiService.saveBmi(new BmiRequest(heightCm, weightKg)).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<BmiResponse>> call,
                                   @NonNull Response<ApiResponse<BmiResponse>> response) {
                btnSaveBMI.setEnabled(true);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(BMICalculatorActivity.this, "Saved to your records", Toast.LENGTH_SHORT).show();
                    loadHistory();
                } else {
                    Toast.makeText(BMICalculatorActivity.this, "Could not save", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(@NonNull Call<ApiResponse<BmiResponse>> call, @NonNull Throwable t) {
                btnSaveBMI.setEnabled(true);
                Toast.makeText(BMICalculatorActivity.this, getString(R.string.error_network), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void loadHistory() {
        apiService.getBmiHistory().enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<List<BmiResponse>>> call,
                                   @NonNull Response<ApiResponse<List<BmiResponse>>> response) {
                if (response.isSuccessful() && response.body() != null
                        && response.body().isSuccess() && response.body().getData() != null) {
                    historyItems.clear();
                    historyItems.addAll(response.body().getData());
                    adapter.notifyDataSetChanged();
                    tvNoHistory.setVisibility(historyItems.isEmpty() ? TextView.VISIBLE : TextView.GONE);
                }
            }
            @Override
            public void onFailure(@NonNull Call<ApiResponse<List<BmiResponse>>> call, @NonNull Throwable t) {
                // silent; history stays empty on network error
            }
        });
    }

    private void confirmDelete(BmiResponse item) {
        // App Behaviour: skip the confirmation if the user turned it off
        boolean askFirst = getSharedPreferences(SettingsActivity.PREFS, MODE_PRIVATE)
                .getBoolean(SettingsActivity.KEY_CONFIRM_DELETE, true);
        if (!askFirst) {
            deleteBmi(item);
            return;
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Delete record")
                .setMessage("Remove this BMI record?")
                .setPositiveButton("Delete", (d, w) -> deleteBmi(item))
                .setNegativeButton("Cancel", null)
                .create();

        dialog.show();

        android.widget.Button positive = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        android.widget.Button negative = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);

        positive.setTextColor(ContextCompat.getColor(this, R.color.colorTextWhite));
        negative.setTextColor(ContextCompat.getColor(this, R.color.colorTextWhite));

        positive.setBackgroundTintList(ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.colorDanger)));
        negative.setBackgroundTintList(ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.colorSuccess)));

        if (negative.getLayoutParams() instanceof android.view.ViewGroup.MarginLayoutParams) {
            android.view.ViewGroup.MarginLayoutParams params =
                    (android.view.ViewGroup.MarginLayoutParams) negative.getLayoutParams();
            params.setMarginEnd((int) (12 * getResources().getDisplayMetrics().density));
            negative.setLayoutParams(params);
        }
    }

    private void deleteBmi(BmiResponse item) {
        apiService.deleteBmi(item.getId()).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<Object>> call,
                                   @NonNull Response<ApiResponse<Object>> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(BMICalculatorActivity.this, "Deleted", Toast.LENGTH_SHORT).show();
                    loadHistory();
                } else {
                    Toast.makeText(BMICalculatorActivity.this, "Could not delete", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(@NonNull Call<ApiResponse<Object>> call, @NonNull Throwable t) {
                Toast.makeText(BMICalculatorActivity.this, getString(R.string.error_network), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void updateIndicator(double bmi) {
        float bias;
        if (bmi <= 18.5) {
            bias = (float) (Math.max(0, bmi - 10) / (18.5 - 10) * 0.25);
        } else if (bmi <= 25) {
            bias = (float) (0.25 + (bmi - 18.5) / (25 - 18.5) * 0.25);
        } else if (bmi <= 30) {
            bias = (float) (0.5 + (bmi - 25) / (30 - 25) * 0.25);
        } else {
            bias = (float) (0.75 + Math.min(15, bmi - 30) / (45 - 30) * 0.25);
        }
        if (bias < 0) bias = 0;
        if (bias > 1) bias = 1;

        ConstraintLayout.LayoutParams params = (ConstraintLayout.LayoutParams) ivIndicator.getLayoutParams();
        params.horizontalBias = bias;
        ivIndicator.setLayoutParams(params);
    }
}