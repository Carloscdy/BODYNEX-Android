package com.healthapp.bodynex.services;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.location.Location;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.model.LatLng;
import com.healthapp.bodynex.R;
import com.healthapp.bodynex.activities.MapTrackingActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class WalkTrackingService extends Service implements SensorEventListener {

    public static final String ACTION_START  = "walk_start";
    public static final String ACTION_PAUSE  = "walk_pause";
    public static final String ACTION_RESUME = "walk_resume";
    public static final String ACTION_STOP   = "walk_stop";

    private static final String CHANNEL_ID = "walk_tracking";
    private static final int NOTIF_ID = 5001;
    private static final double DEFAULT_WEIGHT_KG = 70.0;

    // ---- shared state, readable by the bound activity ----
    public static boolean isRunning = false;
    public static boolean isPaused = false;
    public static double distanceMeters = 0;
    public static long elapsedSeconds = 0;
    public static int sensorSteps = 0;
    public static final List<LatLng> path = new ArrayList<>();

    // listener so the activity can redraw live
    public interface Listener { void onWalkUpdate(); }
    private static Listener listener;
    public static void setListener(Listener l) { listener = l; }

    private FusedLocationProviderClient fusedClient;
    private LocationCallback locationCallback;
    private SensorManager sensorManager;
    private Sensor stepSensor;
    private float stepBaseline = -1;
    private Location lastLocation;

    private final Handler timerHandler = new Handler(Looper.getMainLooper());
    private Runnable timerRunnable;

    private final android.os.IBinder binder = new LocalBinder();
    public class LocalBinder extends android.os.Binder {
        public WalkTrackingService getService() { return WalkTrackingService.this; }
    }
    @Override public IBinder onBind(Intent intent) { return binder; }

    @Override
    public void onCreate() {
        super.onCreate();
        fusedClient = LocationServices.getFusedLocationProviderClient(this);
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);
        createChannel();
        setupTimer();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent == null ? null : intent.getAction();
        if (ACTION_START.equals(action)) startWalk();
        else if (ACTION_PAUSE.equals(action)) pauseWalk();
        else if (ACTION_RESUME.equals(action)) resumeWalk();
        else if (ACTION_STOP.equals(action)) stopWalk();
        return START_STICKY;
    }

    private void startWalk() {
        if (isRunning) return;
        // reset
        distanceMeters = 0; elapsedSeconds = 0; sensorSteps = 0;
        stepBaseline = -1; lastLocation = null; path.clear();

        isRunning = true; isPaused = false;
        startForeground(NOTIF_ID, buildNotification());
        startLocationUpdates();
        registerStepSensor();
        timerHandler.postDelayed(timerRunnable, 1000);
    }

    private void pauseWalk() {
        isPaused = true;
        stopLocationUpdates();
        unregisterStepSensor();
        updateNotification();
    }

    private void resumeWalk() {
        isPaused = false;
        lastLocation = null;
        startLocationUpdates();
        registerStepSensor();
    }

    private void stopWalk() {
        isRunning = false; isPaused = false;
        stopLocationUpdates();
        unregisterStepSensor();
        timerHandler.removeCallbacks(timerRunnable);
        if (listener != null) listener.onWalkUpdate();
        stopForeground(true);
        stopSelf();
    }

    // ---- location ----
    @SuppressWarnings("MissingPermission")
    private void startLocationUpdates() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) return;
        LocationRequest req = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 3000)
                .setMinUpdateIntervalMillis(2000).build();
        locationCallback = new LocationCallback() {
            @Override public void onLocationResult(LocationResult result) {
                for (Location loc : result.getLocations()) onNewLocation(loc);
            }
        };
        fusedClient.requestLocationUpdates(req, locationCallback, Looper.getMainLooper());
    }

    private void stopLocationUpdates() {
        if (locationCallback != null) fusedClient.removeLocationUpdates(locationCallback);
    }

    private void onNewLocation(Location loc) {
        path.add(new LatLng(loc.getLatitude(), loc.getLongitude()));
        if (lastLocation != null) distanceMeters += lastLocation.distanceTo(loc);
        lastLocation = loc;
        pushUpdate();
    }

    // ---- steps ----
    private void registerStepSensor() {
        if (stepSensor != null) sensorManager.registerListener(this, stepSensor, SensorManager.SENSOR_DELAY_UI);
    }
    private void unregisterStepSensor() {
        if (stepSensor != null) sensorManager.unregisterListener(this);
    }
    @Override public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_STEP_COUNTER) {
            float total = event.values[0];
            if (stepBaseline < 0) stepBaseline = total;
            sensorSteps = (int) (total - stepBaseline);
            pushUpdate();
        }
    }
    @Override public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    // ---- timer ----
    private void setupTimer() {
        timerRunnable = new Runnable() {
            @Override public void run() {
                if (isRunning && !isPaused) {
                    elapsedSeconds++;
                    pushUpdate();
                }
                timerHandler.postDelayed(this, 1000);
            }
        };
    }

    private void pushUpdate() {
        updateNotification();
        if (listener != null) listener.onWalkUpdate();
    }

    // ---- computed stats ----
    public static double km() { return distanceMeters / 1000.0; }
    public static int steps() {
        if (sensorSteps > 0) return sensorSteps;
        return (int) Math.round(km() * 1300);
    }
    public static double calories() {
        double hours = elapsedSeconds / 3600.0;
        return 3.5 * DEFAULT_WEIGHT_KG * hours;
    }

    // ---- notification ----
    private void createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel(
                    CHANNEL_ID, "Walk Tracking", NotificationManager.IMPORTANCE_LOW);
            ch.setDescription("Shows your live walk stats");
            NotificationManager nm = getSystemService(NotificationManager.class);
            if (nm != null) nm.createNotificationChannel(ch);
        }
    }

    private Notification buildNotification() {
        Intent open = new Intent(this, MapTrackingActivity.class);
        open.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pi = PendingIntent.getActivity(this, 0, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        long m = elapsedSeconds / 60, s = elapsedSeconds % 60;
        String content = String.format(Locale.getDefault(),
                "%.2f km  •  %02d:%02d  •  %d steps  •  %d kcal",
                km(), m, s, steps(), (int) Math.round(calories()));

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.footstep)
                .setContentTitle(isPaused ? "Walk paused" : "Walk in progress")
                .setContentText(content)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(content))
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setContentIntent(pi)
                .build();
    }

    private void updateNotification() {
        NotificationManager nm = getSystemService(NotificationManager.class);
        if (nm != null && isRunning) nm.notify(NOTIF_ID, buildNotification());
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        stopLocationUpdates();
        unregisterStepSensor();
        timerHandler.removeCallbacks(timerRunnable);
    }
}