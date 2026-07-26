package com.healthapp.bodynex.activities;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.healthapp.bodynex.R;
import com.healthapp.bodynex.api.ApiClient;
import com.healthapp.bodynex.api.ApiService;
import com.healthapp.bodynex.models.AccountModel;
import com.healthapp.bodynex.models.ApiResponse;

import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PersonalInfoActivity extends AppCompatActivity {

    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_personal_info);

        apiService = ApiClient.getApiService(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        load();
    }

    private void load() {
        apiService.getAccount().enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<AccountModel>> call,
                                   @NonNull Response<ApiResponse<AccountModel>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    bind(response.body().getData());
                } else {
                    Toast.makeText(PersonalInfoActivity.this, "Couldn't load information", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(@NonNull Call<ApiResponse<AccountModel>> call, @NonNull Throwable t) {
                Toast.makeText(PersonalInfoActivity.this, getString(R.string.error_network), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void bind(AccountModel a) {
        set(R.id.tvInfoName, a.getFullName());
        set(R.id.tvInfoEmail, a.getEmail());
        set(R.id.tvInfoAge, a.getAge() == null ? null : a.getAge() + " years");
        set(R.id.tvInfoGender, a.getGender() == null ? null : capitalize(a.getGender()));
        set(R.id.tvInfoHeight, a.getHeightCm() == null ? null
                : String.format(Locale.getDefault(), "%.0f cm", a.getHeightCm()));
        set(R.id.tvInfoWeight, a.getWeightKg() == null ? null
                : String.format(Locale.getDefault(), "%.1f kg", a.getWeightKg()));
        set(R.id.tvInfoBlood, a.getBloodGroup());
        set(R.id.tvInfoBmi, a.getBmiValue() == null ? null
                : String.format(Locale.getDefault(), "%.1f  %s", a.getBmiValue(),
                a.getBmiCategory() == null ? "" : capitalize(a.getBmiCategory())));
        set(R.id.tvInfoSince, a.getMemberSince());

        TextView tvDiseases = findViewById(R.id.tvInfoDiseases);
        String d = a.getExistingDiseases();
        tvDiseases.setText(d == null || d.trim().isEmpty() ? "None recorded" : d);
    }

    private void set(int id, String value) {
        TextView tv = findViewById(id);
        if (tv != null) tv.setText(value == null || value.trim().isEmpty() ? "—" : value);
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return "";
        return s.substring(0, 1).toUpperCase(Locale.getDefault()) + s.substring(1).toLowerCase(Locale.getDefault());
    }
}