package com.healthapp.bodynex.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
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
import com.healthapp.bodynex.models.VerifyOtpRequestModel;

import org.json.JSONObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class VerifyOtpActivity extends AppCompatActivity {

    private TextInputEditText etOtp;
    private MaterialButton btnVerify;
    private View pb;
    private String email;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verify_otp);

        apiService = ApiClient.getApiService(this);
        email = getIntent().getStringExtra("email");

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        etOtp = findViewById(R.id.etOtp);
        btnVerify = findViewById(R.id.btnVerifyOtp);
        pb = findViewById(R.id.pbVerify);

        TextView tvSentTo = findViewById(R.id.tvSentTo);
        tvSentTo.setText("We sent a 6-digit code to\n" + (email == null ? "your email" : email));

        btnVerify.setOnClickListener(v -> verify());
        findViewById(R.id.tvResend).setOnClickListener(v -> resend());
    }

    private void verify() {
        String otp = etOtp.getText() == null ? "" : etOtp.getText().toString().trim();

        if (otp.length() != 6) { etOtp.setError("Enter the 6-digit code"); return; }

        setLoading(true);
        apiService.verifyOtp(new VerifyOtpRequestModel(email, otp)).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<Object>> call,
                                   @NonNull Response<ApiResponse<Object>> response) {
                setLoading(false);
                if (response.isSuccessful()) {
                    Intent i = new Intent(VerifyOtpActivity.this, ResetPasswordActivity.class);
                    i.putExtra("email", email);
                    i.putExtra("otp", otp);
                    startActivity(i);
                    finish();
                } else {
                    Toast.makeText(VerifyOtpActivity.this, parseError(response), Toast.LENGTH_LONG).show();
                }
            }
            @Override
            public void onFailure(@NonNull Call<ApiResponse<Object>> call, @NonNull Throwable t) {
                setLoading(false);
                Toast.makeText(VerifyOtpActivity.this,
                        getString(R.string.error_network), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void resend() {
        setLoading(true);
        apiService.forgotPassword(new ForgotPasswordRequestModel(email)).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<Object>> call,
                                   @NonNull Response<ApiResponse<Object>> response) {
                setLoading(false);
                Toast.makeText(VerifyOtpActivity.this,
                        "A new code has been sent to your email.", Toast.LENGTH_LONG).show();
                etOtp.setText("");
            }
            @Override
            public void onFailure(@NonNull Call<ApiResponse<Object>> call, @NonNull Throwable t) {
                setLoading(false);
                Toast.makeText(VerifyOtpActivity.this,
                        getString(R.string.error_network), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setLoading(boolean loading) {
        pb.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnVerify.setEnabled(!loading);
    }

    private String parseError(Response<?> r) {
        try {
            if (r.errorBody() != null) {
                JSONObject j = new JSONObject(r.errorBody().string());
                if (j.has("message")) return j.getString("message");
            }
        } catch (Exception ignored) {}
        return "Couldn't verify code (code " + r.code() + ")";
    }
}
