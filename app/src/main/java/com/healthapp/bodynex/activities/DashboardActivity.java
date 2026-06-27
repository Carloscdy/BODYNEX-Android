package com.healthapp.bodynex.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;
import com.healthapp.bodynex.R;
import com.healthapp.bodynex.api.ApiClient;
import com.healthapp.bodynex.api.ApiService;
import com.healthapp.bodynex.models.ApiResponse;
import com.healthapp.bodynex.models.Dashboard;
import com.healthapp.bodynex.utils.SessionManager;
import com.mikhaellopez.circularprogressbar.CircularProgressBar;

import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DashboardActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private MaterialToolbar toolbar;
    private BottomNavigationView bottomNav;
    private CircularProgressBar progressHealth;

    private TextView tvHealthScore, tvHealthStatus, tvBMIValue, tvBMIStatus,
            tvStepsValue, tvSleepValue, tvBPValue, tvBPStatus, tvWaterValue, tvCaloriesValue;

    private ApiService apiService;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        apiService = ApiClient.getApiService(this);
        session = new SessionManager(this);

        initViews();
        setupToolbar();
        setupDrawerHeader();
        setupDrawerNavigation();
        setupBottomNavigation();
        setupBackPress();
    }

    @Override
    protected void onResume() {
        super.onResume();
        bottomNav.setSelectedItemId(R.id.nav_home);
        fetchDashboard();
    }

    private void initViews() {
        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        toolbar = findViewById(R.id.toolbar);
        bottomNav = findViewById(R.id.bottomNav);
        progressHealth = findViewById(R.id.progressHealth);

        tvHealthScore = findViewById(R.id.tvHealthScore);
        tvHealthStatus = findViewById(R.id.tvHealthStatus);
        tvBMIValue = findViewById(R.id.tvBMIValue);
        tvBMIStatus = findViewById(R.id.tvBMIStatus);
        tvStepsValue = findViewById(R.id.tvStepsValue);
        tvSleepValue = findViewById(R.id.tvSleepValue);
        tvBPValue = findViewById(R.id.tvBPValue);
        tvBPStatus = findViewById(R.id.tvBPStatus);
        tvWaterValue = findViewById(R.id.tvWaterValue);
        tvCaloriesValue = findViewById(R.id.tvCaloriesValue);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar, R.string.app_name, R.string.app_name);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
    }

    private void setupDrawerHeader() {
        View header = navigationView.getHeaderView(0);
        TextView name = header.findViewById(R.id.tvNavName);
        TextView email = header.findViewById(R.id.tvNavEmail);
        name.setText(session.getName());
        email.setText(session.getEmail());
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_toolbar, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_notification) {
            Toast.makeText(this, "Notifications", Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void setupBottomNavigation() {
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                return true;
            } else if (id == R.id.nav_tracker) {
                startActivity(new Intent(this, DailyTrackingActivity.class));
                return true;
            } else if (id == R.id.nav_reports) {
                startActivity(new Intent(this, ReportsActivity.class));
                return true;
            } else if (id == R.id.nav_family) {
                startActivity(new Intent(this, FamilyMonitoringActivity.class));
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                return true;
            }
            return false;
        });
    }

    private void setupDrawerNavigation() {
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.menu_bmi) {
                startActivity(new Intent(this, BMICalculatorActivity.class));
            } else if (id == R.id.menu_health) {
                startActivity(new Intent(this, HealthMonitorActivity.class));
            } else if (id == R.id.menu_sleep) {
                startActivity(new Intent(this, SleepAnalysisActivity.class));
            } else if (id == R.id.menu_family) {
                startActivity(new Intent(this, FamilyMonitoringActivity.class));
            } else if (id == R.id.menu_risk) {
                startActivity(new Intent(this, RiskPredictionActivity.class));
            } else if (id == R.id.menu_reminder) {
                startActivity(new Intent(this, ReminderActivity.class));
            } else if (id == R.id.menu_map) {
                startActivity(new Intent(this, MapTrackingActivity.class));
            } else if (id == R.id.menu_notifications) {
                Toast.makeText(this, "Notifications", Toast.LENGTH_SHORT).show();
            } else if (id == R.id.menu_settings) {
                Toast.makeText(this, "Settings", Toast.LENGTH_SHORT).show();
            } else if (id == R.id.menu_help) {
                Toast.makeText(this, "Help & Support", Toast.LENGTH_SHORT).show();
            } else if (id == R.id.menu_about) {
                Toast.makeText(this, "About BODYNEX", Toast.LENGTH_SHORT).show();
            } else if (id == R.id.menu_logout) {
                logout();
                return true;
            }

            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });
    }

    private void logout() {
        session.logout();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void forceReLogin() {
        Toast.makeText(this, "Session expired. Please log in again.", Toast.LENGTH_LONG).show();
        logout();
    }

    // ===================== DATA =====================
    private void fetchDashboard() {
        apiService.getDashboard().enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<Dashboard>> call,
                                   @NonNull Response<ApiResponse<Dashboard>> response) {
                if (response.isSuccessful() && response.body() != null
                        && response.body().isSuccess() && response.body().getData() != null) {
                    bind(response.body().getData());
                } else if (response.code() == 401 || response.code() == 403) {
                    forceReLogin();
                } else {
                    Toast.makeText(DashboardActivity.this, "Couldn't load dashboard", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<Dashboard>> call, @NonNull Throwable t) {
                Toast.makeText(DashboardActivity.this,
                        getString(R.string.error_network), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void bind(Dashboard d) {
        // Health score
        tvHealthScore.setText(String.valueOf(d.getHealthScore()));
        tvHealthStatus.setText(d.getHealthScoreStatus() == null ? "—" : d.getHealthScoreStatus());
        progressHealth.setProgressWithAnimation((float) d.getHealthScore(), 1200L);

        // BMI
        tvBMIValue.setText(d.getBmiValue() == null ? "0.0"
                : String.format(Locale.getDefault(), "%.1f", d.getBmiValue()));
        String cat = d.getBmiCategory();
        tvBMIStatus.setText(cat == null ? "—" : capitalize(cat));
        tvBMIStatus.setTextColor(colorForBmi(cat));

        // Steps
        tvStepsValue.setText(String.format(Locale.getDefault(), "%,d", d.getSteps()));

        // Sleep
        int mins = d.getSleepMinutes() == null ? 0 : d.getSleepMinutes();
        tvSleepValue.setText(String.format(Locale.getDefault(), "%dh %dm", mins / 60, mins % 60));

        // Blood pressure
        Integer sys = d.getBloodPressureSystolic();
        Integer dia = d.getBloodPressureDiastolic();
        if (sys != null && dia != null) {
            tvBPValue.setText(String.format(Locale.getDefault(), "%d/%d", sys, dia));
            tvBPStatus.setText(d.getBloodPressureStatus() == null
                    ? getString(R.string.unit_mmhg) : capitalize(d.getBloodPressureStatus()));
        } else {
            tvBPValue.setText("0/0");
            tvBPStatus.setText(getString(R.string.unit_mmhg));
        }

        // Today's overview
        double water = d.getWaterIntakeL() == null ? 0.0 : d.getWaterIntakeL();
        double waterGoal = d.getWaterGoalL() == null ? 3.0 : d.getWaterGoalL();
        tvWaterValue.setText(String.format(Locale.getDefault(), "%.1f / %.1f L", water, waterGoal));

        double cal = d.getCaloriesBurned() == null ? 0.0 : d.getCaloriesBurned();
        double calGoal = d.getCaloriesGoal() == null ? 500.0 : d.getCaloriesGoal();
        tvCaloriesValue.setText(String.format(Locale.getDefault(), "%.0f / %.0f kcal", cal, calGoal));
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return s.substring(0, 1).toUpperCase(Locale.getDefault()) + s.substring(1).toLowerCase(Locale.getDefault());
    }

    private int colorForBmi(String category) {
        if (category == null) return getColor(R.color.colorTextSecondary);
        switch (category) {
            case "NORMAL":     return getColor(R.color.colorSuccess);
            case "OBESE":      return getColor(R.color.colorDanger);
            default:           return getColor(R.color.colorWarning); // UNDER/OVER
        }
    }

    private void setupBackPress() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }
}