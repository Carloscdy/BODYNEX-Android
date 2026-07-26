package com.healthapp.bodynex.activities;

import android.Manifest;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.provider.Settings;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.healthapp.bodynex.R;
import com.healthapp.bodynex.api.ApiClient;
import com.healthapp.bodynex.api.ApiService;
import com.healthapp.bodynex.models.ApiResponse;
import com.healthapp.bodynex.models.WalkingSessionRequestModel;
import com.healthapp.bodynex.services.WalkTrackingService;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MapTrackingActivity extends AppCompatActivity
        implements OnMapReadyCallback, WalkTrackingService.Listener {

    private GoogleMap map;
    private TextView tvDistance, tvDuration, tvSteps, tvCalories, tvStartPauseLabel;
    private MaterialButton btnStartPause, btnStop;

    private WalkTrackingService service;
    private boolean bound = false;

    private static final int REQ_LOC = 101;

    private final ServiceConnection connection = new ServiceConnection() {
        @Override public void onServiceConnected(ComponentName name, IBinder binder) {
            service = ((WalkTrackingService.LocalBinder) binder).getService();
            bound = true;
            WalkTrackingService.setListener(MapTrackingActivity.this);
            syncUi();
        }
        @Override public void onServiceDisconnected(ComponentName name) { bound = false; }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map_tracking);

        // App Behaviour: keep the screen awake while on the walking screen, if enabled
        boolean keepOn = getSharedPreferences(SettingsActivity.PREFS, MODE_PRIVATE)
                .getBoolean(SettingsActivity.KEY_KEEP_SCREEN_ON, true);
        if (keepOn) {
            getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }

        bindViews();
        setupToolbar();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS}, 200);
            }
        }

        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.mapFragment);
        if (mapFragment != null) mapFragment.getMapAsync(this);

        btnStartPause.setOnClickListener(v -> onStartPause());
        btnStop.setOnClickListener(v -> stopTracking());
    }

    @Override
    protected void onStart() {
        super.onStart();
        bindService(new Intent(this, WalkTrackingService.class), connection, 0);
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (bound) { WalkTrackingService.setListener(null); unbindService(connection); bound = false; }
    }

    private void bindViews() {
        tvDistance = findViewById(R.id.tvDistance);
        tvDuration = findViewById(R.id.tvDuration);
        tvSteps = findViewById(R.id.tvSteps);
        tvCalories = findViewById(R.id.tvCalories);
        tvStartPauseLabel = findViewById(R.id.tvStartPauseLabel);
        btnStartPause = findViewById(R.id.btnStartPause);
        btnStop = findViewById(R.id.btnStop);
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayShowTitleEnabled(false);
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        map = googleMap;
        if (hasLocationPermission()) enableMyLocation();
        else requestLocationPermission();
        drawPath();
    }

    private boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void requestLocationPermission() {
        List<String> perms = new ArrayList<>();
        perms.add(Manifest.permission.ACCESS_FINE_LOCATION);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
            perms.add(Manifest.permission.ACTIVITY_RECOGNITION);
        ActivityCompat.requestPermissions(this, perms.toArray(new String[0]), REQ_LOC);
    }

    @SuppressWarnings("MissingPermission")
    private void enableMyLocation() {
        if (map != null) map.setMyLocationEnabled(true);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_LOC && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            enableMyLocation();
        }
    }

    private boolean isGpsEnabled() {
        LocationManager lm = (LocationManager) getSystemService(LOCATION_SERVICE);
        return lm != null && lm.isProviderEnabled(LocationManager.GPS_PROVIDER);
    }

    private void promptEnableGps() {
        androidx.appcompat.app.AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle("Turn on Location")
                .setMessage("Please turn on GPS/Location to track your walk.")
                .setPositiveButton("Turn On", (d, w) ->
                        startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)))
                .setNegativeButton("Cancel", null)
                .create();
        dialog.setOnShowListener(d -> {
            dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
                    .setTextColor(ContextCompat.getColor(this, R.color.colorTextWhite));
            dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_NEGATIVE)
                    .setTextColor(ContextCompat.getColor(this, R.color.colorTextWhite));
        });
        dialog.show();
    }

    // ---- controls drive the service ----
    private void onStartPause() {
        if (!hasLocationPermission()) { requestLocationPermission(); return; }
        if (!isGpsEnabled()) { promptEnableGps(); return; }

        if (!WalkTrackingService.isRunning) {
            sendAction(WalkTrackingService.ACTION_START);
        } else if (!WalkTrackingService.isPaused) {
            sendAction(WalkTrackingService.ACTION_PAUSE);
        } else {
            sendAction(WalkTrackingService.ACTION_RESUME);
        }
        btnStop.setEnabled(true);
        btnStartPause.postDelayed(this::syncUi, 150);
    }

    private void stopTracking() {
        if (!WalkTrackingService.isRunning) return;
        double km = WalkTrackingService.km();
        int steps = WalkTrackingService.steps();
        double cal = WalkTrackingService.calories();
        long dur = WalkTrackingService.elapsedSeconds;

        sendAction(WalkTrackingService.ACTION_STOP);
        btnStop.setEnabled(false);
        saveSession(dur, steps, km, cal);
        btnStartPause.postDelayed(this::syncUi, 150);
    }

    private void sendAction(String action) {
        Intent i = new Intent(this, WalkTrackingService.class);
        i.setAction(action);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(i);
        else startService(i);
        if (!bound) bindService(new Intent(this, WalkTrackingService.class), connection, 0);
    }

    @Override
    public void onWalkUpdate() {
        runOnUiThread(this::syncUi);
    }

    private void syncUi() {
        double km = WalkTrackingService.km();
        long sec = WalkTrackingService.elapsedSeconds;
        tvDistance.setText(String.format(Locale.getDefault(), "%.2f", km));
        tvDuration.setText(String.format(Locale.getDefault(), "%02d:%02d", sec / 60, sec % 60));
        tvSteps.setText(String.valueOf(WalkTrackingService.steps()));
        tvCalories.setText(String.valueOf((int) Math.round(WalkTrackingService.calories())));

        boolean running = WalkTrackingService.isRunning;
        boolean paused = WalkTrackingService.isPaused;
        btnStop.setEnabled(running);
        if (running && !paused) {
            btnStartPause.setIconResource(android.R.drawable.ic_media_pause);
            tvStartPauseLabel.setText("Pause");
        } else {
            btnStartPause.setIconResource(android.R.drawable.ic_media_play);
            tvStartPauseLabel.setText(running ? "Resume" : "Start");
        }
        drawPath();
    }

    private void drawPath() {
        if (map == null) return;
        List<LatLng> pts = new ArrayList<>(WalkTrackingService.path);
        map.clear();
        if (!pts.isEmpty()) {
            map.addPolyline(new PolylineOptions().addAll(pts)
                    .width(12f).color(ContextCompat.getColor(this, R.color.colorPrimary)));
            map.moveCamera(CameraUpdateFactory.newLatLng(pts.get(pts.size() - 1)));
        }
    }

    private void saveSession(long durationSec, int steps, double km, double calories) {
        WalkingSessionRequestModel req = new WalkingSessionRequestModel(
                (int) durationSec, steps, Math.round(km * 100.0) / 100.0,
                Math.round(calories * 10.0) / 10.0, null);

        ApiService api = ApiClient.getApiService(this);
        api.saveWalkingSession(req).enqueue(new Callback<>() {
            @Override public void onResponse(@NonNull Call<ApiResponse<Object>> call,
                                             @NonNull Response<ApiResponse<Object>> response) {
                Toast.makeText(MapTrackingActivity.this,
                        response.isSuccessful() ? "Walk saved!" : "Save failed (code " + response.code() + ")",
                        Toast.LENGTH_SHORT).show();
            }
            @Override public void onFailure(@NonNull Call<ApiResponse<Object>> call, @NonNull Throwable t) {
                Toast.makeText(MapTrackingActivity.this,
                        "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}