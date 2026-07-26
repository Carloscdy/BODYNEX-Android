package com.healthapp.bodynex.activities;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.healthapp.bodynex.R;

public class NotificationSettingsActivity extends AppCompatActivity {

    // Same prefs file the Smart Reminders module uses
    private static final String PREFS = "bodynex_reminders";
    private static final String KEY_MASTER = "master_enabled";
    private static final String KEY_WATER = "notif_water";
    private static final String KEY_MEDICINE = "notif_medicine";
    private static final String KEY_WALK = "notif_walk";
    private static final String KEY_SLEEP = "notif_sleep";
    private static final String KEY_SCREEN = "notif_screen_break";
    private static final String KEY_FAMILY = "notif_family";

    private SharedPreferences prefs;
    private SwitchCompat swMaster, swWater, swMedicine, swWalk, swSleep, swScreen, swFamily;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification_settings);

        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        swMaster = findViewById(R.id.switchMasterNotif);
        swWater = findViewById(R.id.switchWater);
        swMedicine = findViewById(R.id.switchMedicine);
        swWalk = findViewById(R.id.switchWalk);
        swSleep = findViewById(R.id.switchSleep);
        swScreen = findViewById(R.id.switchScreenBreak);
        swFamily = findViewById(R.id.switchFamilyAlerts);

        loadState();
        setupListeners();
    }

    private void loadState() {
        boolean master = prefs.getBoolean(KEY_MASTER, true);
        swMaster.setChecked(master);
        swWater.setChecked(prefs.getBoolean(KEY_WATER, true));
        swMedicine.setChecked(prefs.getBoolean(KEY_MEDICINE, true));
        swWalk.setChecked(prefs.getBoolean(KEY_WALK, true));
        swSleep.setChecked(prefs.getBoolean(KEY_SLEEP, true));
        swScreen.setChecked(prefs.getBoolean(KEY_SCREEN, true));
        swFamily.setChecked(prefs.getBoolean(KEY_FAMILY, true));
        setChildrenEnabled(master);
    }

    private void setupListeners() {
        swMaster.setOnCheckedChangeListener((b, checked) -> {
            prefs.edit().putBoolean(KEY_MASTER, checked).apply();
            setChildrenEnabled(checked);
            Toast.makeText(this, checked ? "Notifications enabled" : "All notifications turned off",
                    Toast.LENGTH_SHORT).show();
        });

        bind(swWater, KEY_WATER);
        bind(swMedicine, KEY_MEDICINE);
        bind(swWalk, KEY_WALK);
        bind(swSleep, KEY_SLEEP);
        bind(swScreen, KEY_SCREEN);
        bind(swFamily, KEY_FAMILY);
    }

    private void bind(SwitchCompat sw, String key) {
        sw.setOnCheckedChangeListener((b, checked) -> prefs.edit().putBoolean(key, checked).apply());
    }

    private void setChildrenEnabled(boolean enabled) {
        swWater.setEnabled(enabled);
        swMedicine.setEnabled(enabled);
        swWalk.setEnabled(enabled);
        swSleep.setEnabled(enabled);
        swScreen.setEnabled(enabled);
        swFamily.setEnabled(enabled);
    }
}
