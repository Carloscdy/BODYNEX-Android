package com.healthapp.bodynex.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.healthapp.bodynex.R;

public class UserInfoSetupActivity extends AppCompatActivity {

    AutoCompleteTextView gender, bloodGroup, disease;
    Button btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_user_info_setup);

        gender = findViewById(R.id.spinnerGender);
        bloodGroup = findViewById(R.id.spinnerBloodGroup);
        disease = findViewById(R.id.spinnerDisease);
        btnSave = findViewById(R.id.btnSave);

        // Gender dropdown
        String[] genders = {"Male", "Female", "Others"};
        ArrayAdapter<String> genderAdapter =
                new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, genders);
        gender.setAdapter(genderAdapter);
        gender.setText("Male", false); // default

        // Blood group dropdown
        String[] bloodGroups = {"O+", "O-", "A+", "A-", "B+", "B-", "AB+", "AB-"};
        ArrayAdapter<String> bloodAdapter =
                new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, bloodGroups);
        bloodGroup.setAdapter(bloodAdapter);
        bloodGroup.setText("O+", false); // default

        // Disease dropdown
        String[] diseases = {"None", "Diabetes", "Hypertension", "Asthma", "Heart Disease"};
        ArrayAdapter<String> diseaseAdapter =
                new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, diseases);
        disease.setAdapter(diseaseAdapter);
        disease.setText("None", false); // default

        // Save button click → go to Dashboard
        btnSave.setOnClickListener(v -> {
            Intent intent = new Intent(UserInfoSetupActivity.this, DashboardActivity.class);
            startActivity(intent);
            finish();
        });
    }
}