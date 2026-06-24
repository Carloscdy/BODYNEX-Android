package com.healthapp.bodynex.activities;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.healthapp.bodynex.R;

public class BMICalculatorActivity extends AppCompatActivity {

    private SeekBar seekHeight, seekWeight;
    private TextView tvHeightValue, tvWeightValue, tvHeightUnit, tvWeightUnit, tvHeightLabel, tvWeightLabel;
    private TextView tvBMIResult, tvBMICategory;
    private ImageView ivIndicator;
    private MaterialButton btnMetric, btnUS;

    private boolean isMetric = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bmicalculator);

        setupToolbar();
        initViews();
        setupBackPress();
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

        btnMetric = findViewById(R.id.btnMetric);
        btnUS = findViewById(R.id.btnUS);

        MaterialButton btnCalculateBMI = findViewById(R.id.btnCalculateBMI);
        MaterialButtonToggleGroup toggleUnit = findViewById(R.id.toggleUnit);

        toggleUnit.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                updateUnitSystem(checkedId == R.id.btnMetric);
            }
        });

        // Initialize with Metric - Ensure visually correct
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

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        };

        seekHeight.setOnSeekBarChangeListener(listener);
        seekWeight.setOnSeekBarChangeListener(listener);

        btnCalculateBMI.setOnClickListener(v -> calculateBMI());

        calculateBMI();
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
