package com.healthapp.bodynex.activities;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.healthapp.bodynex.R;
import com.healthapp.bodynex.api.ApiClient;
import com.healthapp.bodynex.api.ApiService;
import com.healthapp.bodynex.models.AccountModel;
import com.healthapp.bodynex.models.ApiResponse;
import com.healthapp.bodynex.models.UpdateProfileRequestModel;
import com.healthapp.bodynex.utils.SessionManager;

import org.json.JSONObject;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditProfileActivity extends AppCompatActivity {

    private TextInputEditText etFullName, etAge, etHeight, etWeight, etDiseases;
    private AutoCompleteTextView acGender, acBlood;
    private TextInputLayout tilGender, tilBlood;
    private MaterialButton btnSave;

    private ApiService apiService;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        apiService = ApiClient.getApiService(this);
        session = new SessionManager(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        etFullName = findViewById(R.id.etFullName);
        etAge = findViewById(R.id.etAge);
        etHeight = findViewById(R.id.etHeight);
        etWeight = findViewById(R.id.etWeight);
        etDiseases = findViewById(R.id.etDiseases);
        acGender = findViewById(R.id.acGender);
        acBlood = findViewById(R.id.acBlood);
        tilGender = findViewById(R.id.tilGender);
        tilBlood = findViewById(R.id.tilBlood);
        btnSave = findViewById(R.id.btnSaveProfile);

        setupDropdowns();
        btnSave.setOnClickListener(v -> save());

        loadAccount();
    }

    private void setupDropdowns() {
        List<String> genders = Arrays.asList(getResources().getStringArray(R.array.gender_options));
        acGender.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, genders));
        acGender.setOnClickListener(v -> acGender.showDropDown());
        acGender.setOnItemClickListener((p, v, pos, id) -> tilGender.setError(null));

        List<String> bloods = Arrays.asList(getResources().getStringArray(R.array.blood_groups));
        acBlood.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, bloods));
        acBlood.setOnClickListener(v -> acBlood.showDropDown());
        acBlood.setOnItemClickListener((p, v, pos, id) -> tilBlood.setError(null));
    }

    private void loadAccount() {
        apiService.getAccount().enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<AccountModel>> call,
                                   @NonNull Response<ApiResponse<AccountModel>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    fill(response.body().getData());
                } else {
                    Toast.makeText(EditProfileActivity.this, "Couldn't load profile", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(@NonNull Call<ApiResponse<AccountModel>> call, @NonNull Throwable t) {
                Toast.makeText(EditProfileActivity.this, getString(R.string.error_network), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void fill(AccountModel a) {
        etFullName.setText(a.getFullName() == null ? "" : a.getFullName());
        etAge.setText(a.getAge() == null ? "" : String.valueOf(a.getAge()));
        etHeight.setText(a.getHeightCm() == null ? "" : String.format(Locale.getDefault(), "%.0f", a.getHeightCm()));
        etWeight.setText(a.getWeightKg() == null ? "" : String.format(Locale.getDefault(), "%.1f", a.getWeightKg()));
        etDiseases.setText(a.getExistingDiseases() == null ? "" : a.getExistingDiseases());
        if (a.getGender() != null) acGender.setText(a.getGender(), false);
        if (a.getBloodGroup() != null) acBlood.setText(a.getBloodGroup(), false);
    }

    private void save() {
        String name = text(etFullName);
        String ageStr = text(etAge);
        String hStr = text(etHeight);
        String wStr = text(etWeight);
        String gender = acGender.getText() == null ? "" : acGender.getText().toString().trim();
        String blood = acBlood.getText() == null ? "" : acBlood.getText().toString().trim();
        String diseases = text(etDiseases);

        if (name.isEmpty()) { etFullName.setError("Enter your name"); return; }
        if (ageStr.isEmpty()) { etAge.setError("Enter your age"); return; }
        if (hStr.isEmpty()) { etHeight.setError("Enter your height"); return; }
        if (wStr.isEmpty()) { etWeight.setError("Enter your weight"); return; }
        if (gender.isEmpty()) { tilGender.setError("Select gender"); return; }

        int age;
        double height, weight;
        try {
            age = Integer.parseInt(ageStr);
            height = Double.parseDouble(hStr);
            weight = Double.parseDouble(wStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers", Toast.LENGTH_SHORT).show();
            return;
        }

        if (age < 1 || age > 120) { etAge.setError("Enter an age between 1 and 120"); return; }
        if (height < 50 || height > 250) { etHeight.setError("Enter a height between 50 and 250 cm"); return; }
        if (weight < 10 || weight > 400) { etWeight.setError("Enter a weight between 10 and 400 kg"); return; }

        btnSave.setEnabled(false);
        UpdateProfileRequestModel req = new UpdateProfileRequestModel(
                name, height, weight, age, gender,
                blood.isEmpty() ? null : blood,
                diseases.isEmpty() ? null : diseases);

        apiService.updateAccount(req).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<AccountModel>> call,
                                   @NonNull Response<ApiResponse<AccountModel>> response) {
                btnSave.setEnabled(true);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    AccountModel a = response.body().getData();
                    if (a != null && a.getFullName() != null) session.saveName(a.getFullName());
                    Toast.makeText(EditProfileActivity.this, "Profile updated", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(EditProfileActivity.this, parseError(response), Toast.LENGTH_LONG).show();
                }
            }
            @Override
            public void onFailure(@NonNull Call<ApiResponse<AccountModel>> call, @NonNull Throwable t) {
                btnSave.setEnabled(true);
                Toast.makeText(EditProfileActivity.this, getString(R.string.error_network), Toast.LENGTH_LONG).show();
            }
        });
    }

    private String text(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }

    private String parseError(Response<?> response) {
        try {
            if (response.errorBody() != null) {
                JSONObject json = new JSONObject(response.errorBody().string());
                if (json.has("message")) return json.getString("message");
            }
        } catch (Exception ignored) {}
        return "Couldn't save (code " + response.code() + ")";
    }
}
