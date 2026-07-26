package com.healthapp.bodynex.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.healthapp.bodynex.R;
import com.healthapp.bodynex.api.ApiClient;
import com.healthapp.bodynex.api.ApiService;
import com.healthapp.bodynex.models.ApiResponse;
import com.healthapp.bodynex.models.GoogleAuthRequestModel;
import com.healthapp.bodynex.models.LoginRequest;
import com.healthapp.bodynex.models.LoginResponse;
import com.healthapp.bodynex.utils.SessionManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etEmail, etPassword;
    private Button btnLogin;
    private MaterialButton btnGoogle;
    private TextView tvSignUp, tvForgotPassword;

    private ApiService apiService;
    private SessionManager session;

    private GoogleSignInClient googleSignInClient;
    private ActivityResultLauncher<Intent> googleLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        apiService = ApiClient.getApiService(this);
        session = new SessionManager(this);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnGoogle = findViewById(R.id.btnGoogle);
        tvSignUp = findViewById(R.id.tvSignUp);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);

        setupGoogleSignIn();

        btnLogin.setOnClickListener(v -> attemptLogin());

        tvSignUp.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));

        tvForgotPassword.setOnClickListener(v ->
                startActivity(new Intent(this, ForgotPasswordActivity.class)));

        btnGoogle.setOnClickListener(v -> startGoogleSignIn());
    }

    // ==================== EMAIL / PASSWORD LOGIN ====================
    private void attemptLogin() {
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

        if (email.isEmpty()) {
            etEmail.setError(getString(R.string.error_empty_email));
            etEmail.requestFocus();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError(getString(R.string.error_invalid_email));
            etEmail.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            etPassword.setError(getString(R.string.error_empty_password));
            etPassword.requestFocus();
            return;
        }

        setLoading(true);
        apiService.login(new LoginRequest(email, password)).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<LoginResponse>> call,
                                   @NonNull Response<ApiResponse<LoginResponse>> response) {
                setLoading(false);

                if (response.isSuccessful() && response.body() != null
                        && response.body().isSuccess() && response.body().getData() != null) {
                    goNext(response.body().getData());
                } else {
                    Toast.makeText(LoginActivity.this,
                            getString(R.string.error_login_failed), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<LoginResponse>> call, @NonNull Throwable t) {
                setLoading(false);
                Toast.makeText(LoginActivity.this,
                        getString(R.string.error_network), Toast.LENGTH_LONG).show();
            }
        });
    }

    // ==================== GOOGLE SIGN-IN ====================
    private void setupGoogleSignIn() {
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.google_web_client_id))
                .requestEmail()
                .build();
        googleSignInClient = GoogleSignIn.getClient(this, gso);

        googleLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(), result -> {
                    Task<GoogleSignInAccount> task =
                            GoogleSignIn.getSignedInAccountFromIntent(result.getData());
                    try {
                        GoogleSignInAccount account = task.getResult(ApiException.class);
                        if (account != null && account.getIdToken() != null) {
                            sendGoogleToken(account.getIdToken());
                        } else {
                            setGoogleLoading(false);
                            Toast.makeText(this, "Google sign-in returned no token",
                                    Toast.LENGTH_LONG).show();
                        }
                    } catch (ApiException e) {
                        setGoogleLoading(false);
                        // 12501 = user cancelled the picker, nothing to report
                        if (e.getStatusCode() != 12501) {
                            Toast.makeText(this,
                                    "Google sign-in failed (code " + e.getStatusCode() + ")",
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    private void startGoogleSignIn() {
        setGoogleLoading(true);
        // sign out first so the account picker always appears
        googleSignInClient.signOut().addOnCompleteListener(t ->
                googleLauncher.launch(googleSignInClient.getSignInIntent()));
    }

    private void sendGoogleToken(String idToken) {
        apiService.googleLogin(new GoogleAuthRequestModel(idToken)).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<LoginResponse>> call,
                                   @NonNull Response<ApiResponse<LoginResponse>> response) {
                setGoogleLoading(false);

                if (response.isSuccessful() && response.body() != null
                        && response.body().isSuccess() && response.body().getData() != null) {
                    goNext(response.body().getData());
                } else {
                    Toast.makeText(LoginActivity.this,
                            "Google sign-in failed on server", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<LoginResponse>> call, @NonNull Throwable t) {
                setGoogleLoading(false);
                Toast.makeText(LoginActivity.this,
                        getString(R.string.error_network), Toast.LENGTH_LONG).show();
            }
        });
    }

    // ==================== SHARED ====================
    /** Saves the session and routes to profile setup or dashboard. */
    private void goNext(LoginResponse data) {
        session.saveSession(data.getToken(), data.getFullName(),
                data.getEmail(), data.getRole(), data.isProfileComplete());

        Intent next = data.isProfileComplete()
                ? new Intent(LoginActivity.this, DashboardActivity.class)
                : new Intent(LoginActivity.this, UserInfoSetupActivity.class);
        startActivity(next);
        finishAffinity();
    }

    private void setLoading(boolean loading) {
        btnLogin.setEnabled(!loading);
        btnLogin.setText(loading ? getString(R.string.loading) : getString(R.string.btn_login));
    }

    private void setGoogleLoading(boolean loading) {
        btnGoogle.setEnabled(!loading);
        btnLogin.setEnabled(!loading);
    }
}