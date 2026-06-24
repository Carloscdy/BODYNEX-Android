package com.healthapp.bodynex.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.healthapp.bodynex.R;
import com.mikhaellopez.circularprogressbar.CircularProgressBar;

public class DashboardActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private MaterialToolbar toolbar;
    private BottomNavigationView bottomNav;
    private FloatingActionButton fabAdd;
    private CircularProgressBar progressHealth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        initViews();
        setupToolbar();
        setupHealthScore();
        setupBottomNavigation();
        setupDrawerNavigation();
        setupFab();
        setupBackPress();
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

    private void initViews() {
        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        toolbar = findViewById(R.id.toolbar);
        bottomNav = findViewById(R.id.bottomNav);
        progressHealth = findViewById(R.id.progressHealth);
        fabAdd = findViewById(R.id.fabAdd);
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

    private void setupHealthScore() {
        progressHealth.setProgressWithAnimation(82f, 1500L);
    }

    private void setupBottomNavigation() {
        bottomNav.setBackground(null); // To remove the background color
        bottomNav.getMenu().getItem(2).setEnabled(false); // Disable placeholder item in the middle

        bottomNav.setSelectedItemId(R.id.nav_home);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                return true;
            } else if (id == R.id.nav_tracker) {
                startActivity(new Intent(DashboardActivity.this, DailyTrackingActivity.class));
                return true;
            } else if (id == R.id.nav_reports) {
                startActivity(new Intent(DashboardActivity.this, ReportsActivity.class));
                return true;
            } else if (id == R.id.nav_family) {
                startActivity(new Intent(DashboardActivity.this, FamilyMonitoringActivity.class));
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(DashboardActivity.this, ProfileActivity.class));
                return true;
            }
            return false;
        });
    }

    private void setupFab() {
        fabAdd.setOnClickListener(v -> {
            Toast.makeText(this, "Add New Record", Toast.LENGTH_SHORT).show();
            // Start Activity for adding a new record
            // startActivity(new Intent(this, AddRecordActivity.class));
        });
    }

    private void setupDrawerNavigation() {
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.menu_bmi) {
                startActivity(new Intent(DashboardActivity.this, BMICalculatorActivity.class));
            } else if (id == R.id.menu_health) {
                startActivity(new Intent(DashboardActivity.this, HealthMonitorActivity.class));
            } else if (id == R.id.menu_sleep) {
                startActivity(new Intent(DashboardActivity.this, SleepAnalysisActivity.class));
            } else if (id == R.id.menu_family) {
                startActivity(new Intent(DashboardActivity.this, FamilyMonitoringActivity.class));
            } else if (id == R.id.menu_risk) {
                startActivity(new Intent(DashboardActivity.this, RiskPredictionActivity.class));
            } else if (id == R.id.menu_reminder) {
                startActivity(new Intent(DashboardActivity.this, ReminderActivity.class));
            } else if (id == R.id.menu_map) {
                startActivity(new Intent(DashboardActivity.this, MapTrackingActivity.class));
            } else if (id == R.id.menu_notifications) {
                Toast.makeText(this, "Notifications", Toast.LENGTH_SHORT).show();
            } else if (id == R.id.menu_settings) {
                Toast.makeText(this, "Settings", Toast.LENGTH_SHORT).show();
            } else if (id == R.id.menu_help) {
                Toast.makeText(this, "Help & Support", Toast.LENGTH_SHORT).show();
            } else if (id == R.id.menu_about) {
                Toast.makeText(this, "About BODYNEX", Toast.LENGTH_SHORT).show();
            } else if (id == R.id.menu_logout) {
                finish();
            }
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });
    }
}