package com.healthapp.bodynex.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.healthapp.bodynex.R;
import com.healthapp.bodynex.api.ApiClient;
import com.healthapp.bodynex.api.ApiService;
import com.healthapp.bodynex.models.ApiResponse;
import com.healthapp.bodynex.models.GoalsModel;
import com.healthapp.bodynex.models.GoalsRequestModel;
import com.healthapp.bodynex.utils.SessionManager;

import org.json.JSONObject;

import java.io.File;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SettingsActivity extends AppCompatActivity {

    public static final String PREFS = "bodynex_prefs";
    public static final String KEY_KEEP_SCREEN_ON = "keep_screen_on";
    public static final String KEY_CONFIRM_DELETE = "confirm_delete";

    private TextInputEditText etWater, etCalories, etSteps, etSleep;
    private SwitchCompat swKeepScreen, swConfirmDelete;
    private TextView tvCacheSize, tvVersion;
    private MaterialButton btnSaveGoals;

    private ApiService apiService;
    private SessionManager session;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        apiService = ApiClient.getApiService(this);
        session = new SessionManager(this);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        etWater = findViewById(R.id.etWaterGoal);
        etCalories = findViewById(R.id.etCalorieGoal);
        etSteps = findViewById(R.id.etStepGoal);
        etSleep = findViewById(R.id.etSleepGoal);
        swKeepScreen = findViewById(R.id.switchKeepScreenOn);
        swConfirmDelete = findViewById(R.id.switchConfirmDelete);
        tvCacheSize = findViewById(R.id.tvCacheSize);
        tvVersion = findViewById(R.id.tvAppVersion);
        btnSaveGoals = findViewById(R.id.btnSaveGoals);

        setupPrefs();
        setupRows();
        showVersion();
        showCacheSize();
        loadGoals();
    }

    private void setupPrefs() {
        swKeepScreen.setChecked(prefs.getBoolean(KEY_KEEP_SCREEN_ON, true));
        swConfirmDelete.setChecked(prefs.getBoolean(KEY_CONFIRM_DELETE, true));

        swKeepScreen.setOnCheckedChangeListener((b, c) ->
                prefs.edit().putBoolean(KEY_KEEP_SCREEN_ON, c).apply());
        swConfirmDelete.setOnCheckedChangeListener((b, c) ->
                prefs.edit().putBoolean(KEY_CONFIRM_DELETE, c).apply());
    }

    private void setupRows() {
        btnSaveGoals.setOnClickListener(v -> saveGoals());
        findViewById(R.id.rowClearCache).setOnClickListener(v -> confirmClearCache());
        findViewById(R.id.rowExportData).setOnClickListener(v ->
                startActivity(new Intent(this, ReportsActivity.class)));
        findViewById(R.id.btnDeleteAccount).setOnClickListener(v -> confirmDeleteAccount());
    }

    private void showVersion() {
        try {
            tvVersion.setText(getPackageManager().getPackageInfo(getPackageName(), 0).versionName);
        } catch (Exception ignored) {
            tvVersion.setText("1.0");
        }
    }

    // ---------- GOALS ----------
    private void loadGoals() {
        apiService.getGoals().enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<GoalsModel>> call,
                                   @NonNull Response<ApiResponse<GoalsModel>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    GoalsModel g = response.body().getData();
                    etWater.setText(g.getWaterGoalL() == null ? "3.0"
                            : String.format(Locale.getDefault(), "%.1f", g.getWaterGoalL()));
                    etCalories.setText(g.getCalorieGoal() == null ? "500"
                            : String.format(Locale.getDefault(), "%.0f", g.getCalorieGoal()));
                    etSteps.setText(g.getStepGoal() == null ? "10000" : String.valueOf(g.getStepGoal()));
                    etSleep.setText(g.getSleepGoalHours() == null ? "8.0"
                            : String.format(Locale.getDefault(), "%.1f", g.getSleepGoalHours()));
                }
            }
            @Override
            public void onFailure(@NonNull Call<ApiResponse<GoalsModel>> call, @NonNull Throwable t) {
                Toast.makeText(SettingsActivity.this, getString(R.string.error_network), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void saveGoals() {
        Double water = parseD(etWater);
        Double cal = parseD(etCalories);
        Integer steps = parseI(etSteps);
        Double sleep = parseD(etSleep);

        if (water == null || cal == null || steps == null || sleep == null) {
            Toast.makeText(this, "Please enter valid numbers for all goals", Toast.LENGTH_SHORT).show();
            return;
        }
        if (water < 0.5 || water > 10) { etWater.setError("0.5 – 10 L"); return; }
        if (cal < 50 || cal > 5000) { etCalories.setError("50 – 5000"); return; }
        if (steps < 500 || steps > 100000) { etSteps.setError("500 – 100000"); return; }
        if (sleep < 3 || sleep > 14) { etSleep.setError("3 – 14 hours"); return; }

        btnSaveGoals.setEnabled(false);
        apiService.updateGoals(new GoalsRequestModel(water, cal, steps, sleep)).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<GoalsModel>> call,
                                   @NonNull Response<ApiResponse<GoalsModel>> response) {
                btnSaveGoals.setEnabled(true);
                if (response.isSuccessful()) {
                    Toast.makeText(SettingsActivity.this, "Goals saved", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(SettingsActivity.this, parseError(response), Toast.LENGTH_LONG).show();
                }
            }
            @Override
            public void onFailure(@NonNull Call<ApiResponse<GoalsModel>> call, @NonNull Throwable t) {
                btnSaveGoals.setEnabled(true);
                Toast.makeText(SettingsActivity.this, getString(R.string.error_network), Toast.LENGTH_LONG).show();
            }
        });
    }

    // ---------- CACHE ----------
    private void showCacheSize() {
        long bytes = dirSize(getCacheDir());
        tvCacheSize.setText(bytes < 1024 ? bytes + " B"
                : bytes < 1024 * 1024 ? (bytes / 1024) + " KB"
                : String.format(Locale.getDefault(), "%.1f MB", bytes / (1024.0 * 1024.0)));
    }

    private long dirSize(File dir) {
        long size = 0;
        if (dir == null) return 0;
        File[] files = dir.listFiles();
        if (files == null) return 0;
        for (File f : files) size += f.isDirectory() ? dirSize(f) : f.length();
        return size;
    }

    private void confirmClearCache() {
        AlertDialog d = new MaterialAlertDialogBuilder(this)
                .setTitle("Clear cached data")
                .setMessage("This removes temporary files only. Your health records are not affected.")
                .setPositiveButton("Clear", null)
                .setNegativeButton("Cancel", null)
                .create();
        d.setOnShowListener(x -> {
            d.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(ContextCompat.getColor(this, R.color.colorDanger));
            d.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(ContextCompat.getColor(this, R.color.colorTextSecondary));
            d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                deleteDir(getCacheDir());
                showCacheSize();
                Toast.makeText(this, "Cache cleared", Toast.LENGTH_SHORT).show();
                d.dismiss();
            });
        });
        d.show();
    }

    private void deleteDir(File dir) {
        if (dir == null) return;
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (f.isDirectory()) deleteDir(f);
            //noinspection ResultOfMethodCallIgnored
            f.delete();
        }
    }

    // ---------- DELETE ACCOUNT ----------
    private void confirmDeleteAccount() {
        EditText input = new EditText(this);

        input.setHint("Type DELETE");
        input.setInputType(InputType.TYPE_CLASS_TEXT);

        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        input.setPadding(pad, pad, pad, pad);

        AlertDialog d = new MaterialAlertDialogBuilder(this)
                .setTitle("Delete Account")
                .setMessage("All your health records will be permanently deleted. Type DELETE to confirm.")
                .setView(input)
                .setPositiveButton("Delete", null)
                .setNegativeButton("Cancel", null)
                .create();

        d.setOnShowListener(x -> {

            // -----------------------------
            // DELETE FOREVER BUTTON
            // -----------------------------
            Button deleteButton = d.getButton(AlertDialog.BUTTON_POSITIVE);

            // Red background
            deleteButton.setBackgroundTintList(
                    ColorStateList.valueOf(
                            ContextCompat.getColor(this, R.color.colorDanger)
                    )
            );

            // White text
            deleteButton.setTextColor(Color.WHITE);

            // -----------------------------
            // CANCEL BUTTON
            // -----------------------------
            Button cancelButton = d.getButton(AlertDialog.BUTTON_NEGATIVE);

            cancelButton.setBackgroundTintList(
                    ColorStateList.valueOf(
                            ContextCompat.getColor(this, R.color.colorPrimary)
                    )
            );

            cancelButton.setTextColor(Color.WHITE);

            // -----------------------------
            // DELETE CLICK
            // -----------------------------
            deleteButton.setOnClickListener(v -> {

                String typedText = input.getText().toString().trim();

                if (!"DELETE".equals(typedText)) {
                    input.setError("Type DELETE exactly");
                    return;
                }

                d.dismiss();
                deleteAccount();
            });
        });

        d.show();
    }

    private void deleteAccount() {
        apiService.deleteAccount().enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<Object>> call,
                                   @NonNull Response<ApiResponse<Object>> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(SettingsActivity.this, "Account deleted", Toast.LENGTH_LONG).show();
                    session.logout();
                    Intent i = new Intent(SettingsActivity.this, LoginActivity.class);
                    i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(i);
                    finish();
                } else {
                    Toast.makeText(SettingsActivity.this, parseError(response), Toast.LENGTH_LONG).show();
                }
            }
            @Override
            public void onFailure(@NonNull Call<ApiResponse<Object>> call, @NonNull Throwable t) {
                Toast.makeText(SettingsActivity.this, getString(R.string.error_network), Toast.LENGTH_LONG).show();
            }
        });
    }

    // ---------- helpers ----------
    private Double parseD(TextInputEditText et) {
        try { return Double.parseDouble(et.getText().toString().trim()); }
        catch (Exception e) { return null; }
    }

    private Integer parseI(TextInputEditText et) {
        try { return Integer.parseInt(et.getText().toString().trim()); }
        catch (Exception e) { return null; }
    }

    private String parseError(Response<?> r) {
        try {
            if (r.errorBody() != null) {
                JSONObject j = new JSONObject(r.errorBody().string());
                if (j.has("message")) return j.getString("message");
            }
        } catch (Exception ignored) {}
        return "Request failed (code " + r.code() + ")";
    }
}