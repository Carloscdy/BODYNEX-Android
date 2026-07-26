package com.healthapp.bodynex.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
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
import com.healthapp.bodynex.models.ResetPasswordRequestModel;

import org.json.JSONObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ResetPasswordActivity extends AppCompatActivity {

    private TextInputEditText etNew, etConfirm;
    private MaterialButton btnReset;
    private View pb;
    private String email, otp;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        apiService = ApiClient.getApiService(this);
        email = getIntent().getStringExtra("email");
        otp = getIntent().getStringExtra("otp");

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        etNew = findViewById(R.id.etNewPassword);
        etConfirm = findViewById(R.id.etConfirmNewPassword);
        btnReset = findViewById(R.id.btnResetPassword);
        pb = findViewById(R.id.pbReset);

        btnReset.setOnClickListener(v -> reset());
    }

    private void reset() {
        String newPass = etNew.getText() == null ? "" : etNew.getText().toString().trim();
        String confirm = etConfirm.getText() == null ? "" : etConfirm.getText().toString().trim();

        if (newPass.isEmpty()) { etNew.setError("Enter a new password"); return; }
        if (newPass.length() < 6) { etNew.setError("At least 6 characters"); return; }
        if (!newPass.equals(confirm)) { etConfirm.setError("Passwords do not match"); return; }

        setLoading(true);
        apiService.resetPassword(new ResetPasswordRequestModel(email, otp, newPass)).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<Object>> call,
                                   @NonNull Response<ApiResponse<Object>> response) {
                setLoading(false);
                if (response.isSuccessful()) {
                    Toast.makeText(ResetPasswordActivity.this,
                            "Password reset successfully. Please log in.", Toast.LENGTH_LONG).show();
                    Intent i = new Intent(ResetPasswordActivity.this, LoginActivity.class);
                    i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(i);
                    finish();
                } else {
                    Toast.makeText(ResetPasswordActivity.this, parseError(response), Toast.LENGTH_LONG).show();
                }
            }
            @Override
            public void onFailure(@NonNull Call<ApiResponse<Object>> call, @NonNull Throwable t) {
                setLoading(false);
                Toast.makeText(ResetPasswordActivity.this,
                        getString(R.string.error_network), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setLoading(boolean loading) {
        pb.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnReset.setEnabled(!loading);
    }

    private String parseError(Response<?> r) {
        try {
            if (r.errorBody() != null) {
                JSONObject j = new JSONObject(r.errorBody().string());
                if (j.has("message")) return j.getString("message");
            }
        } catch (Exception ignored) {}
        return "Couldn't reset password (code " + r.code() + ")";
    }
}
