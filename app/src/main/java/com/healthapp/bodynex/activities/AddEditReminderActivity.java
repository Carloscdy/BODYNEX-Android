package com.healthapp.bodynex.activities;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.healthapp.bodynex.R;
import com.healthapp.bodynex.api.ApiClient;
import com.healthapp.bodynex.api.ApiService;
import com.healthapp.bodynex.models.ApiResponse;
import com.healthapp.bodynex.models.ReminderModel;
import com.healthapp.bodynex.models.ReminderRequestModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddEditReminderActivity extends AppCompatActivity {

    private RadioGroup rgType;
    private RadioButton rbWater, rbMedicine, rbWalk, rbScreen, rbSleep;
    private View sectionInterval, sectionClock;
    private TextView tvInterval, tvClock, tvScreenTitle, lblType;
    private LinearLayout llDays;
    private MaterialButton btnSave, btnUpdate, btnDelete;

    private ApiService apiService;

    private int intervalHours = 1;
    private int hour = 8, minute = 0;
    private final boolean[] daySelected = new boolean[7];
    private final TextView[] dayViews = new TextView[7];
    private final String[] dayLabels = {"M","T","W","T","F","S","S"};

    private boolean editMode = false;
    private long editId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_reminder);

        apiService = ApiClient.getApiService(this);

        setupToolbar();
        bindViews();
        buildDayChips();
        setupTypeSwitching();
        setupPickers();

        editMode = getIntent().getBooleanExtra("editMode", false);

        if (editMode) {
            prefillFromIntent();
        } else {
            rbWater.setChecked(true);
            applyType("WATER");
        }

        setupButtons();
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayShowTitleEnabled(false);
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void bindViews() {
        rgType = findViewById(R.id.rgType);
        rbWater = findViewById(R.id.rbWater);
        rbMedicine = findViewById(R.id.rbMedicine);
        rbWalk = findViewById(R.id.rbWalk);
        rbScreen = findViewById(R.id.rbScreen);
        rbSleep = findViewById(R.id.rbSleep);
        sectionInterval = findViewById(R.id.sectionInterval);
        sectionClock = findViewById(R.id.sectionClock);
        tvInterval = findViewById(R.id.tvInterval);
        tvClock = findViewById(R.id.tvClock);
        tvScreenTitle = findViewById(R.id.tvScreenTitle);
        lblType = findViewById(R.id.lblType);
        llDays = findViewById(R.id.llDays);
        btnSave = findViewById(R.id.btnSave);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);
    }

    private void buildDayChips() {
        int size = (int) (44 * getResources().getDisplayMetrics().density);
        for (int i = 0; i < 7; i++) {
            final int idx = i;
            TextView t = new TextView(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, size, 1f);
            lp.setMargins(6, 0, 6, 0);
            t.setLayoutParams(lp);
            t.setGravity(Gravity.CENTER);
            t.setText(dayLabels[i]);
            t.setTextSize(14);
            styleDay(t, false);
            t.setOnClickListener(v -> { daySelected[idx] = !daySelected[idx]; styleDay(t, daySelected[idx]); });
            dayViews[i] = t;
            llDays.addView(t);
        }
    }

    private void styleDay(TextView t, boolean selected) {
        t.setBackgroundResource(R.drawable.bg_circle_green);
        if (selected) {
            t.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.colorPrimary));
            t.setTextColor(ContextCompat.getColor(this, R.color.colorTextWhite));
        } else {
            t.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.colorDivider));
            t.setTextColor(ContextCompat.getColor(this, R.color.colorTextPrimary));
        }
    }

    private void setupTypeSwitching() {
        rgType.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbWater) applyType("WATER");
            else if (checkedId == R.id.rbMedicine) applyType("MEDICINE");
            else if (checkedId == R.id.rbWalk) applyType("WALK");
            else if (checkedId == R.id.rbScreen) applyType("SCREEN_BREAK");
            else if (checkedId == R.id.rbSleep) applyType("SLEEP");
        });
    }

    private String currentType() {
        int id = rgType.getCheckedRadioButtonId();
        if (id == R.id.rbMedicine) return "MEDICINE";
        if (id == R.id.rbWalk) return "WALK";
        if (id == R.id.rbScreen) return "SCREEN_BREAK";
        if (id == R.id.rbSleep) return "SLEEP";
        return "WATER";
    }

    private void applyType(String type) {
        boolean interval = type.equals("WATER") || type.equals("SCREEN_BREAK");
        sectionInterval.setVisibility(interval ? View.VISIBLE : View.GONE);
        sectionClock.setVisibility(interval ? View.GONE : View.VISIBLE);

        if (editMode) {
            lblType.setVisibility(View.GONE);
            rgType.setVisibility(View.GONE);
            tvScreenTitle.setText(titleFor(type));
        } else {
            tvScreenTitle.setText("Add Reminder");
        }
    }

    private String titleFor(String type) {
        switch (type) {
            case "WATER": return "Water Reminder";
            case "MEDICINE": return "Medicine Reminder";
            case "WALK": return "Walk Reminder";
            case "SCREEN_BREAK": return "Screen Break Reminder";
            case "SLEEP": return "Sleep Reminder";
            default: return "Reminder";
        }
    }

    private void setupPickers() {
        tvInterval.setText(intervalHours + " HOURS");
        tvInterval.setOnClickListener(v -> {
            String[] opts = {"1 Hour", "2 Hours", "3 Hours", "4 Hours", "6 Hours"};
            int[] vals = {1, 2, 3, 4, 6};
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Set Interval")
                    .setItems(opts, (d, w) -> { intervalHours = vals[w]; tvInterval.setText(intervalHours + " HOURS"); })
                    .show();
        });

        updateClockLabel();
        tvClock.setOnClickListener(v ->
                new TimePickerDialog(this, (tp, h, m) -> {
                    hour = h; minute = m; updateClockLabel();
                }, hour, minute, false).show());
    }

    private void updateClockLabel() {
        String ampm = hour >= 12 ? "PM" : "AM";
        int h12 = hour % 12; if (h12 == 0) h12 = 12;
        tvClock.setText(String.format(Locale.getDefault(), "%02d:%02d %s", h12, minute, ampm));
    }

    private void setupButtons() {
        btnSave.setVisibility(editMode ? View.GONE : View.VISIBLE);
        btnUpdate.setVisibility(editMode ? View.VISIBLE : View.GONE);
        btnDelete.setVisibility(editMode ? View.VISIBLE : View.GONE);

        btnSave.setOnClickListener(v -> save(false));
        btnUpdate.setOnClickListener(v -> save(true));
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    private String daysCsv() {
        List<String> out = new ArrayList<>();
        for (int i = 0; i < 7; i++) if (daySelected[i]) out.add(String.valueOf(i + 1));
        return out.isEmpty() ? "" : String.join(",", out);
    }

    private ReminderRequestModel buildRequest() {
        String type = currentType();
        boolean interval = type.equals("WATER") || type.equals("SCREEN_BREAK");
        return new ReminderRequestModel(
                type, true,
                interval ? intervalHours : null,
                interval ? null : hour,
                interval ? null : minute,
                daysCsv());
    }

    private void save(boolean update) {
        ReminderRequestModel req = buildRequest();
        if (update) apiService.updateReminder(editId, req).enqueue(cb("Updated"));
        else apiService.createReminder(req).enqueue(cb("Saved"));
    }

    private Callback<ApiResponse<ReminderModel>> cb(String okMsg) {
        return new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<ReminderModel>> call,
                                   @NonNull Response<ApiResponse<ReminderModel>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(AddEditReminderActivity.this, okMsg, Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(AddEditReminderActivity.this, "Failed", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(@NonNull Call<ApiResponse<ReminderModel>> call, @NonNull Throwable t) {
                Toast.makeText(AddEditReminderActivity.this, getString(R.string.error_network), Toast.LENGTH_LONG).show();
            }
        };
    }

    private void confirmDelete() {
        // App Behaviour: skip the confirmation if the user turned it off
        boolean askFirst = getSharedPreferences(SettingsActivity.PREFS, MODE_PRIVATE)
                .getBoolean(SettingsActivity.KEY_CONFIRM_DELETE, true);
        if (!askFirst) {
            doDelete();
            return;
        }

        androidx.appcompat.app.AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle("Delete reminder")
                .setMessage("Remove this reminder?")
                .setPositiveButton("Delete", (d, w) -> doDelete())
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(d -> {
            android.widget.Button positive = dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE);
            android.widget.Button negative = dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_NEGATIVE);

            positive.setTextColor(ContextCompat.getColor(this, R.color.colorTextWhite));
            negative.setTextColor(ContextCompat.getColor(this, R.color.colorTextWhite));

            positive.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                    ContextCompat.getColor(this, R.color.colorDanger)));
            negative.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                    ContextCompat.getColor(this, R.color.colorSuccess)));
        });

        dialog.show();
    }

    /** Runs the actual delete — used by both the dialog and the no-confirm path. */
    private void doDelete() {
        apiService.deleteReminder(editId).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<Object>> call,
                                   @NonNull Response<ApiResponse<Object>> response) {
                Toast.makeText(AddEditReminderActivity.this, "Deleted", Toast.LENGTH_SHORT).show();
                finish();
            }
            @Override
            public void onFailure(@NonNull Call<ApiResponse<Object>> call, @NonNull Throwable t) {
                Toast.makeText(AddEditReminderActivity.this, getString(R.string.error_network), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void prefillFromIntent() {
        editId = getIntent().getLongExtra("id", -1);
        String type = getIntent().getStringExtra("type");
        int iv = getIntent().getIntExtra("intervalHours", -1);
        int h = getIntent().getIntExtra("hour", -1);
        int m = getIntent().getIntExtra("minute", -1);
        String csv = getIntent().getStringExtra("daysCsv");

        switch (type == null ? "WATER" : type) {
            case "MEDICINE": rbMedicine.setChecked(true); break;
            case "WALK": rbWalk.setChecked(true); break;
            case "SCREEN_BREAK": rbScreen.setChecked(true); break;
            case "SLEEP": rbSleep.setChecked(true); break;
            default: rbWater.setChecked(true);
        }

        if (iv > 0) { intervalHours = iv; tvInterval.setText(intervalHours + " HOURS"); }
        if (h >= 0) { hour = h; minute = Math.max(m, 0); updateClockLabel(); }

        if (csv != null && !csv.isEmpty()) {
            for (String p : csv.split(",")) {
                try {
                    int d = Integer.parseInt(p.trim());
                    if (d >= 1 && d <= 7) { daySelected[d-1] = true; styleDay(dayViews[d-1], true); }
                } catch (Exception ignored) {}
            }
        }

        applyType(type == null ? "WATER" : type);

        tvScreenTitle.setText(titleFor(type == null ? "WATER" : type));
        lblType.setVisibility(View.GONE);
        rgType.setVisibility(View.GONE);
    }
}