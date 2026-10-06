package com.healthapp.bodynex.activities;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.healthapp.bodynex.R;
import com.healthapp.bodynex.api.ApiClient;
import com.healthapp.bodynex.api.ApiService;
import com.healthapp.bodynex.models.AlertRequestModel;
import com.healthapp.bodynex.models.ApiResponse;
import com.healthapp.bodynex.models.MemberHealthModel;
import com.healthapp.bodynex.utils.ImageUtils;
import com.mikhaellopez.circularprogressbar.CircularProgressBar;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FamilyMemberDetailsActivity extends AppCompatActivity {

    private LineChart chartWeight, chartBMI;

    private long familyMemberId = -1;
    private String displayName;

    private ApiService apiService;

    private ImageView ivMemberProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_family_member_details);

        apiService = ApiClient.getApiService(this);

        familyMemberId = getIntent().getLongExtra("familyMemberId", -1);
        displayName = getIntent().getStringExtra("displayName");

        // Views
        chartWeight = findViewById(R.id.chartWeight);
        chartBMI = findViewById(R.id.chartBMI);
        ivMemberProfile = findViewById(R.id.ivMemberProfile);

        setupToolbar();
        setupClickListeners();

        // Load member data including profile image
        loadHealth();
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

        if (tvTitle != null && displayName != null && !displayName.trim().isEmpty()) {
            tvTitle.setText(displayName);
        }
    }

    private void loadHealth() {

        if (familyMemberId < 0) {
            Toast.makeText(
                    this,
                    "Invalid member",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        apiService.getMemberHealth(familyMemberId).enqueue(
                new Callback<ApiResponse<MemberHealthModel>>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<ApiResponse<MemberHealthModel>> call,
                            @NonNull Response<ApiResponse<MemberHealthModel>> response
                    ) {

                        if (response.isSuccessful()
                                && response.body() != null
                                && response.body().getData() != null) {

                            MemberHealthModel member =
                                    response.body().getData();

                            bind(member);

                        } else {

                            Toast.makeText(
                                    FamilyMemberDetailsActivity.this,
                                    "Couldn't load member health",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<ApiResponse<MemberHealthModel>> call,
                            @NonNull Throwable t
                    ) {

                        Toast.makeText(
                                FamilyMemberDetailsActivity.this,
                                getString(R.string.error_network),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

    private void bind(MemberHealthModel m) {



        loadMemberProfileImage(m.getProfileImage());



        setText(
                R.id.tvMemberName,
                m.getFullName() == null
                        ? "Member"
                        : m.getFullName()
        );

        setText(
                R.id.tvMemberInfo,
                (m.getAge() == null
                        ? "—"
                        : m.getAge() + " Years")
                        + " | "
                        + (m.getGender() == null
                        ? "—"
                        : capitalize(m.getGender()))
        );



        int score = m.getHealthScore() == null
                ? 0
                : m.getHealthScore();

        setText(
                R.id.tvMemberScore,
                String.valueOf(score)
        );

        String status = m.getHealthStatus() == null
                ? ""
                : m.getHealthStatus();

        setText(
                R.id.tvMemberStatus,
                status
        );

        int color;

        if ("Healthy".equalsIgnoreCase(status)) {
            color = ContextCompat.getColor(
                    this,
                    R.color.colorSuccess
            );
        } else {
            color = ContextCompat.getColor(
                    this,
                    R.color.colorWarning
            );
        }

        TextView tvStatus =
                findViewById(R.id.tvMemberStatus);

        if (tvStatus != null) {
            tvStatus.setTextColor(color);
        }

        CircularProgressBar cpb =
                findViewById(R.id.cpbMemberScore);

        if (cpb != null) {

            cpb.setProgressBarColor(color);

            cpb.setProgressWithAnimation(
                    score,
                    1000L
            );
        }


        setText(
                R.id.tvMemberBMI,
                m.getBmiValue() == null
                        ? "—"
                        : String.format(
                        Locale.getDefault(),
                        "%.1f",
                        m.getBmiValue()
                )
        );

        setText(
                R.id.tvMemberBMIStatus,
                m.getBmiCategory() == null
                        ? ""
                        : capitalize(m.getBmiCategory())
        );


        setText(
                R.id.tvMemberWeight,
                m.getWeightKg() == null
                        ? "—"
                        : String.format(
                        Locale.getDefault(),
                        "%.0f kg",
                        m.getWeightKg()
                )
        );



        setText(
                R.id.tvMemberHeight,
                m.getHeightCm() == null
                        ? "—"
                        : String.format(
                        Locale.getDefault(),
                        "%.0f cm",
                        m.getHeightCm()
                )
        );



        setText(
                R.id.tvMemberBlood,
                m.getBloodGroup() == null
                        ? "—"
                        : m.getBloodGroup()
        );



        setText(
                R.id.tvMemberWater,
                m.getWaterIntakeL() == null
                        ? "—"
                        : String.format(
                        Locale.getDefault(),
                        "%.1f / %.1f L",
                        m.getWaterIntakeL(),
                        m.getWaterGoalL() == null
                                ? 3.0
                                : m.getWaterGoalL()
                )
        );



        setText(
                R.id.tvMemberSleep,
                m.getSleepMinutes() == null
                        ? "—"
                        : String.format(
                        Locale.getDefault(),
                        "%.1f Hours",
                        m.getSleepMinutes() / 60.0
                )
        );



        String bp;

        if (m.getBloodPressureSystolic() == null
                || m.getBloodPressureDiastolic() == null) {

            bp = "—";

        } else {

            bp = m.getBloodPressureSystolic()
                    + "/"
                    + m.getBloodPressureDiastolic()
                    + " mmHg";
        }

        setText(
                R.id.tvMemberBp,
                bp
        );


        setupChart(
                chartWeight,
                toEntries(m.getWeightHistory())
        );

        setupChart(
                chartBMI,
                toEntries(m.getBmiHistory())
        );
    }


//      Loads the family member profile image.


    private void loadMemberProfileImage(String base64Image) {

        if (ivMemberProfile == null) {
            return;
        }

        // Always start with the default image.
        ivMemberProfile.setImageResource(
                R.drawable.outline_person_24
        );

        // Remove XML tint so a real profile image is displayed normally.
        ivMemberProfile.setImageTintList(null);

        if (base64Image == null
                || base64Image.trim().isEmpty()) {

            return;
        }

        try {

            Bitmap bitmap =
                    ImageUtils.fromBase64(base64Image);

            if (bitmap != null) {

                ivMemberProfile.setImageBitmap(bitmap);

            } else {

                // Invalid Base64 -> default image
                ivMemberProfile.setImageResource(
                        R.drawable.outline_person_24
                );
            }

        } catch (Exception e) {

            // Any decoding problem -> default image
            ivMemberProfile.setImageResource(
                    R.drawable.outline_person_24
            );
        }
    }

    private List<Entry> toEntries(List<Double> values) {

        List<Entry> entries = new ArrayList<>();

        if (values != null) {

            for (int i = 0; i < values.size(); i++) {

                Double value = values.get(i);

                if (value != null) {

                    entries.add(
                            new Entry(
                                    i,
                                    value.floatValue()
                            )
                    );
                }
            }
        }

        return entries;
    }

    private void setupChart(
            LineChart chart,
            List<Entry> entries
    ) {

        if (chart == null) {
            return;
        }

        if (entries == null || entries.isEmpty()) {

            chart.clear();
            chart.invalidate();

            return;
        }

        LineDataSet ds =
                new LineDataSet(entries, "");

        ds.setColor(
                ContextCompat.getColor(
                        this,
                        R.color.colorPrimary
                )
        );

        ds.setCircleColor(
                ContextCompat.getColor(
                        this,
                        R.color.colorPrimary
                )
        );

        ds.setLineWidth(2f);
        ds.setCircleRadius(4f);
        ds.setDrawCircleHole(false);
        ds.setDrawValues(false);
        ds.setMode(LineDataSet.Mode.CUBIC_BEZIER);

        chart.setData(
                new LineData(ds)
        );

        chart.getDescription()
                .setEnabled(false);

        chart.getLegend()
                .setEnabled(false);

        chart.getXAxis()
                .setDrawGridLines(false);

        chart.getAxisLeft()
                .setDrawGridLines(false);

        chart.getAxisRight()
                .setEnabled(false);

        chart.animateX(1000);

        chart.invalidate();
    }

    private void setupClickListeners() {

        ViewClickListener(R.id.btnSendAlert);
    }

    private void ViewClickListener(int viewId) {

        findViewById(viewId).setOnClickListener(
                v -> confirmSendAlert()
        );
    }

    private void confirmSendAlert() {

        String name =
                displayName == null
                        || displayName.trim().isEmpty()
                        ? "this member"
                        : displayName;

        AlertDialog dialog =
                new MaterialAlertDialogBuilder(this)
                        .setTitle("Send Health Alert")
                        .setMessage(
                                "Send a health alert to "
                                        + name
                                        + "?"
                        )
                        .setPositiveButton(
                                "Send",
                                null
                        )
                        .setNegativeButton(
                                "Cancel",
                                null
                        )
                        .create();

        dialog.setOnShowListener(d -> {

            android.widget.Button positive =
                    dialog.getButton(
                            AlertDialog.BUTTON_POSITIVE
                    );

            android.widget.Button negative =
                    dialog.getButton(
                            AlertDialog.BUTTON_NEGATIVE
                    );

            positive.setTextColor(
                    ContextCompat.getColor(
                            this,
                            R.color.colorTextWhite
                    )
            );

            negative.setTextColor(
                    ContextCompat.getColor(
                            this,
                            R.color.colorTextWhite
                    )
            );

            if (negative.getLayoutParams()
                    instanceof android.view.ViewGroup.MarginLayoutParams) {

                android.view.ViewGroup.MarginLayoutParams params =
                        (android.view.ViewGroup.MarginLayoutParams)
                                negative.getLayoutParams();

                params.setMarginEnd(
                        (int) (
                                12
                                        * getResources()
                                        .getDisplayMetrics()
                                        .density
                        )
                );

                negative.setLayoutParams(params);
            }

            positive.setOnClickListener(
                    v -> sendAlert()
            );
        });

        dialog.show();
    }

    private void sendAlert() {

        apiService.sendFamilyAlert(
                new AlertRequestModel(
                        familyMemberId,
                        null
                )
        ).enqueue(
                new Callback<ApiResponse<Object>>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<ApiResponse<Object>> call,
                            @NonNull Response<ApiResponse<Object>> response
                    ) {

                        Toast.makeText(
                                FamilyMemberDetailsActivity.this,
                                response.isSuccessful()
                                        ? "Alert sent!"
                                        : "Couldn't send alert",
                                Toast.LENGTH_SHORT
                        ).show();
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<ApiResponse<Object>> call,
                            @NonNull Throwable t
                    ) {

                        Toast.makeText(
                                FamilyMemberDetailsActivity.this,
                                getString(
                                        R.string.error_network
                                ),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

    private void setText(
            int id,
            String value
    ) {

        TextView tv = findViewById(id);

        if (tv != null) {

            tv.setText(
                    value == null
                            ? ""
                            : value
            );
        }
    }

    private String capitalize(String s) {

        if (s == null || s.isEmpty()) {
            return "";
        }

        return s.substring(0, 1)
                .toUpperCase(
                        Locale.getDefault()
                )
                + s.substring(1)
                .toLowerCase(
                        Locale.getDefault()
                );
    }
}