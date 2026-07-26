package com.healthapp.bodynex.activities;

import android.Manifest;
import android.app.AlarmManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.healthapp.bodynex.R;
import com.healthapp.bodynex.adapters.ReminderAdapter;
import com.healthapp.bodynex.api.ApiClient;
import com.healthapp.bodynex.api.ApiService;
import com.healthapp.bodynex.models.ApiResponse;
import com.healthapp.bodynex.models.ReminderModel;
import com.healthapp.bodynex.reminders.ReminderScheduler;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReminderActivity extends AppCompatActivity {

    private RecyclerView rv;
    private TextView tvEmpty;
    private SwitchCompat switchMaster;

    private ApiService apiService;
    private final List<ReminderModel> items = new ArrayList<>();
    private ReminderAdapter adapter;

    private ActivityResultLauncher<String> notifPermLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reminder);

        apiService = ApiClient.getApiService(this);

        setupToolbar();
        bindViews();
        setupList();
        setupMaster();
        setupPermission();

        findViewById(R.id.btnAddReminder).setOnClickListener(v ->
                startActivity(new Intent(this, AddEditReminderActivity.class)));

        checkExactAlarmPermission();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadReminders();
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

    private void bindViews() {
        rv = findViewById(R.id.rvReminders);
        tvEmpty = findViewById(R.id.tvEmpty);
        switchMaster = findViewById(R.id.switchMaster);
    }

    private void setupList() {
        adapter = new ReminderAdapter(items, new ReminderAdapter.Listener() {
            @Override public void onClick(ReminderModel r) {
                Intent i = new Intent(ReminderActivity.this, AddEditReminderActivity.class);
                i.putExtra("editMode", true);                                  // explicit flag
                i.putExtra("id", r.getId() == null ? -1L : r.getId());         // primitive long
                i.putExtra("type", r.getType());
                i.putExtra("enabled", r.isEnabled());
                i.putExtra("intervalHours", r.getIntervalHours() == null ? -1 : r.getIntervalHours());
                i.putExtra("hour", r.getHour() == null ? -1 : r.getHour());
                i.putExtra("minute", r.getMinute() == null ? -1 : r.getMinute());
                i.putExtra("daysCsv", r.getDaysCsv());
                startActivity(i);
            }
            @Override public void onToggle(ReminderModel r, boolean enabled) {
                toggleReminder(r, enabled);
            }
            @Override public void onLongClick(ReminderModel r) {
                ReminderScheduler.scheduleTestIn5Seconds(ReminderActivity.this, r);
                Toast.makeText(ReminderActivity.this, "Test: firing in 5 seconds", Toast.LENGTH_SHORT).show();
            }
        });
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);
    }

    private void setupMaster() {
        boolean master = getSharedPreferences("bodynex_reminders", MODE_PRIVATE)
                .getBoolean("master_enabled", true);
        switchMaster.setChecked(master);
        switchMaster.setOnCheckedChangeListener((b, checked) -> {
            getSharedPreferences("bodynex_reminders", MODE_PRIVATE)
                    .edit().putBoolean("master_enabled", checked).apply();
            ReminderScheduler.reschedule(this, items, checked);
            Toast.makeText(this, checked ? "Reminders on" : "Reminders off", Toast.LENGTH_SHORT).show();
        });
    }

    private void setupPermission() {
        notifPermLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(), granted -> {
                    if (!granted) Toast.makeText(this,
                            "Enable notifications to receive reminders", Toast.LENGTH_LONG).show();
                });
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }

    private void checkExactAlarmPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            AlarmManager am = (AlarmManager) getSystemService(ALARM_SERVICE);
            if (am != null && !am.canScheduleExactAlarms()) {
                try {
                    startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM));
                } catch (Exception ignored) {}
            }
        }
    }

    private void loadReminders() {
        apiService.getReminders().enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<List<ReminderModel>>> call,
                                   @NonNull Response<ApiResponse<List<ReminderModel>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    items.clear();
                    items.addAll(response.body().getData());
                    adapter.notifyDataSetChanged();
                    boolean empty = items.isEmpty();
                    tvEmpty.setVisibility(empty ? TextView.VISIBLE : TextView.GONE);
                    rv.setVisibility(empty ? RecyclerView.GONE : RecyclerView.VISIBLE);

                    boolean master = getSharedPreferences("bodynex_reminders", MODE_PRIVATE)
                            .getBoolean("master_enabled", true);
                    ReminderScheduler.reschedule(ReminderActivity.this, items, master);
                }
            }
            @Override
            public void onFailure(@NonNull Call<ApiResponse<List<ReminderModel>>> call, @NonNull Throwable t) {
                Toast.makeText(ReminderActivity.this, getString(R.string.error_network), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void toggleReminder(ReminderModel r, boolean enabled) {
        Map<String, Boolean> body = new HashMap<>();
        body.put("enabled", enabled);
        apiService.toggleReminder(r.getId(), body).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<ReminderModel>> call,
                                   @NonNull Response<ApiResponse<ReminderModel>> response) {
                r.setEnabled(enabled);
                boolean master = getSharedPreferences("bodynex_reminders", MODE_PRIVATE)
                        .getBoolean("master_enabled", true);
                if (master && enabled) ReminderScheduler.schedule(ReminderActivity.this, r);
                else ReminderScheduler.cancel(ReminderActivity.this, r);
            }
            @Override
            public void onFailure(@NonNull Call<ApiResponse<ReminderModel>> call, @NonNull Throwable t) {
                Toast.makeText(ReminderActivity.this, "Couldn't update", Toast.LENGTH_SHORT).show();
                loadReminders();
            }
        });
    }
}