package com.healthapp.bodynex.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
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
import com.healthapp.bodynex.models.ForgotPasswordRequestModel;

import org.json.JSONObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ForgotPasswordActivity extends AppCompatActivity {

    private TextInputEditText etEmail;
    private MaterialButton btnSend;
    private View pb;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        apiService = ApiClient.getApiService(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        etEmail = findViewById(R.id.etForgotEmail);
        btnSend = findViewById(R.id.btnSendCode);
        pb = findViewById(R.id.pbForgot);

        btnSend.setOnClickListener(v -> sendCode());
    }

    private void sendCode() {
        String email = etEmail.getText() == null ? "" : etEmail.getText().toString().trim();

        if (email.isEmpty()) { etEmail.setError("Enter your email"); return; }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email"); return;
        }

        setLoading(true);
        apiService.forgotPassword(new ForgotPasswordRequestModel(email)).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<Object>> call,
                                   @NonNull Response<ApiResponse<Object>> response) {
                setLoading(false);
                if (response.isSuccessful()) {
                    Toast.makeText(ForgotPasswordActivity.this,
                            "Code sent. Please check your email inbox.", Toast.LENGTH_LONG).show();
                    Intent i = new Intent(ForgotPasswordActivity.this, VerifyOtpActivity.class);
                    i.putExtra("email", email);
                    startActivity(i);
                } else {
                    Toast.makeText(ForgotPasswordActivity.this,
                            parseError(response), Toast.LENGTH_LONG).show();
                }
            }
            @Override
            public void onFailure(@NonNull Call<ApiResponse<Object>> call, @NonNull Throwable t) {
                setLoading(false);
                Toast.makeText(ForgotPasswordActivity.this,
                        getString(R.string.error_network), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setLoading(boolean loading) {
        pb.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnSend.setEnabled(!loading);
    }

    private String parseError(Response<?> r) {
        try {
            if (r.errorBody() != null) {
                JSONObject j = new JSONObject(r.errorBody().string());
                if (j.has("message")) return j.getString("message");
            }
        } catch (Exception ignored) {}
        return "Couldn't send code (code " + r.code() + ")";
    }
}