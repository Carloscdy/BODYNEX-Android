package com.healthapp.bodynex.activities;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.healthapp.bodynex.R;
import com.healthapp.bodynex.api.ApiClient;
import com.healthapp.bodynex.api.ApiService;
import com.healthapp.bodynex.models.ApiResponse;
import com.healthapp.bodynex.models.ChangePasswordRequestModel;

import org.json.JSONObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChangePasswordActivity extends AppCompatActivity {

    private TextInputEditText etCurrent, etNew, etConfirm;
    private MaterialButton btnChange;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        apiService = ApiClient.getApiService(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        etCurrent = findViewById(R.id.etCurrentPassword);
        etNew = findViewById(R.id.etNewPassword);
        etConfirm = findViewById(R.id.etConfirmPassword);
        btnChange = findViewById(R.id.btnChangePassword);

        btnChange.setOnClickListener(v -> change());
    }

    private void change() {
        String current = text(etCurrent);
        String newPass = text(etNew);
        String confirm = text(etConfirm);

        if (current.isEmpty()) { etCurrent.setError("Enter your current password"); return; }
        if (newPass.isEmpty()) { etNew.setError("Enter a new password"); return; }
        if (newPass.length() < 6) { etNew.setError("At least 6 characters"); return; }
        if (!newPass.equals(confirm)) { etConfirm.setError("Passwords do not match"); return; }
        if (newPass.equals(current)) { etNew.setError("New password must be different"); return; }

        btnChange.setEnabled(false);
        apiService.changePassword(new ChangePasswordRequestModel(current, newPass)).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<Object>> call,
                                   @NonNull Response<ApiResponse<Object>> response) {
                btnChange.setEnabled(true);
                if (response.isSuccessful()) {
                    Toast.makeText(ChangePasswordActivity.this,
                            "Password changed successfully", Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    Toast.makeText(ChangePasswordActivity.this, parseError(response), Toast.LENGTH_LONG).show();
                }
            }
            @Override
            public void onFailure(@NonNull Call<ApiResponse<Object>> call, @NonNull Throwable t) {
                btnChange.setEnabled(true);
                Toast.makeText(ChangePasswordActivity.this, getString(R.string.error_network), Toast.LENGTH_LONG).show();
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
        return "Couldn't change password (code " + response.code() + ")";
    }
}