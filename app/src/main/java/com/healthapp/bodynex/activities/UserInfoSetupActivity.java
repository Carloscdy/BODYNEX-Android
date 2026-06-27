package com.healthapp.bodynex.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.healthapp.bodynex.R;
import com.healthapp.bodynex.api.ApiClient;
import com.healthapp.bodynex.api.ApiService;
import com.healthapp.bodynex.models.ApiResponse;
import com.healthapp.bodynex.models.HealthProfileRequest;
import com.healthapp.bodynex.utils.SessionManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UserInfoSetupActivity extends AppCompatActivity {

    private TextInputEditText etHeight, etWeight, etAge;
    private AutoCompleteTextView gender, bloodGroup, disease;
    private Button btnSave;

    private ApiService apiService;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_user_info_setup);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        apiService = ApiClient.getApiService(this);
        session = new SessionManager(this);

        etHeight = findViewById(R.id.etHeight);
        etWeight = findViewById(R.id.etWeight);
        etAge = findViewById(R.id.etAge);
        gender = findViewById(R.id.spinnerGender);
        bloodGroup = findViewById(R.id.spinnerBloodGroup);
        disease = findViewById(R.id.spinnerDisease);
        btnSave = findViewById(R.id.btnSave);

        String[] genders = {"Male", "Female", "Others"};
        gender.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, genders));
        gender.setText("Male", false);

        String[] bloodGroups = {"O+", "O-", "A+", "A-", "B+", "B-", "AB+", "AB-"};
        bloodGroup.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, bloodGroups));
        bloodGroup.setText("O+", false);

        String[] diseases = {"None", "Diabetes", "Hypertension", "Asthma", "Heart Disease"};
        disease.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, diseases));
        disease.setText("None", false);

        btnSave.setOnClickListener(v -> validateAndSave());
    }

    private void validateAndSave() {
        String heightStr = text(etHeight);
        String weightStr = text(etWeight);
        String ageStr = text(etAge);

        if (heightStr.isEmpty()) { etHeight.setError("Enter height"); etHeight.requestFocus(); return; }
        if (weightStr.isEmpty()) { etWeight.setError("Enter weight"); etWeight.requestFocus(); return; }
        if (ageStr.isEmpty())    { etAge.setError("Enter age"); etAge.requestFocus(); return; }

        double height, weight;
        int age;
        try {
            height = Double.parseDouble(heightStr);
            weight = Double.parseDouble(weightStr);
            age = Integer.parseInt(ageStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter valid numbers", Toast.LENGTH_SHORT).show();
            return;
        }

        if (height < 50 || height > 260) { etHeight.setError("Height looks off (50–260 cm)"); etHeight.requestFocus(); return; }
        if (weight < 10 || weight > 400) { etWeight.setError("Weight looks off (10–400 kg)"); etWeight.requestFocus(); return; }
        if (age < 1 || age > 120)        { etAge.setError("Age looks off (1–120)"); etAge.requestFocus(); return; }

        // Backend expects MALE / FEMALE / OTHER
        String genderValue;
        switch (gender.getText().toString()) {
            case "Female": genderValue = "FEMALE"; break;
            case "Others": genderValue = "OTHER";  break;
            default:       genderValue = "MALE";   break;
        }

        HealthProfileRequest request = new HealthProfileRequest(
                height, weight, age, genderValue,
                bloodGroup.getText().toString(),
                disease.getText().toString());

        setLoading(true);

        apiService.saveProfile(request).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<Object>> call,
                                   @NonNull Response<ApiResponse<Object>> response) {
                setLoading(false);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    session.setProfileComplete(true);   // future logins skip this screen
                    Toast.makeText(UserInfoSetupActivity.this,
                            getString(R.string.success_profile_saved), Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(UserInfoSetupActivity.this, DashboardActivity.class);
                    startActivity(intent);
                    finishAffinity();
                } else if (response.code() == 401 || response.code() == 403) {
                    Toast.makeText(UserInfoSetupActivity.this,
                            "Session expired. Please log in again.", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(UserInfoSetupActivity.this,
                            "Could not save profile", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<Object>> call, @NonNull Throwable t) {
                setLoading(false);
                Toast.makeText(UserInfoSetupActivity.this,
                        getString(R.string.error_network), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setLoading(boolean loading) {
        btnSave.setEnabled(!loading);
        btnSave.setText(loading ? getString(R.string.loading) : getString(R.string.btn_save_continue));
    }

    private String text(TextInputEditText e) {
        return e.getText() != null ? e.getText().toString().trim() : "";
    }
}