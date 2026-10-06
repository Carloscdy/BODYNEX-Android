package com.healthapp.bodynex.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.healthapp.bodynex.R;
import com.healthapp.bodynex.api.ApiClient;
import com.healthapp.bodynex.api.ApiService;
import com.healthapp.bodynex.models.AccountModel;
import com.healthapp.bodynex.models.ApiResponse;
import com.healthapp.bodynex.models.ProfileImageRequestModel;
import com.healthapp.bodynex.utils.ImageUtils;
import com.healthapp.bodynex.utils.SessionManager;
import com.yalantis.ucrop.UCrop;

import java.io.File;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileActivity extends AppCompatActivity {

    private ImageView ivAvatar;
    private TextView tvName, tvEmail, tvThemeState;
    private View pbAvatar;
    private SwitchCompat switchTheme;

    private ApiService apiService;
    private SessionManager session;

    private Uri cameraUri;
    private ActivityResultLauncher<Uri> cameraLauncher;
    private ActivityResultLauncher<String> galleryLauncher;
    private ActivityResultLauncher<String> cameraPermissionLauncher;
    private ActivityResultLauncher<Intent> cropLauncher;

    private static final String PREFS = "bodynex_prefs";
    private static final String KEY_DARK = "dark_theme";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        apiService = ApiClient.getApiService(this);
        session = new SessionManager(this);

        bindViews();
        setupToolbar();
        registerLaunchers();
        setupRows();
        setupTheme();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAccount();
    }

    private void bindViews() {
        ivAvatar = findViewById(R.id.ivAvatar);
        tvName = findViewById(R.id.tvProfileName);
        tvEmail = findViewById(R.id.tvProfileEmail);
        pbAvatar = findViewById(R.id.pbAvatar);
        switchTheme = findViewById(R.id.switchTheme);
        tvThemeState = findViewById(R.id.tvThemeState);
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupRows() {
        findViewById(R.id.btnEditPhoto).setOnClickListener(v -> showPhotoOptions());
        ivAvatar.setOnClickListener(v -> showPhotoOptions());

        findViewById(R.id.rowEditProfile).setOnClickListener(v ->
                startActivity(new Intent(this, EditProfileActivity.class)));
        findViewById(R.id.rowPersonalInfo).setOnClickListener(v ->
                startActivity(new Intent(this, PersonalInfoActivity.class)));
        findViewById(R.id.rowChangePassword).setOnClickListener(v ->
                startActivity(new Intent(this, ChangePasswordActivity.class)));
        findViewById(R.id.rowNotifSettings).setOnClickListener(v ->
                startActivity(new Intent(this, NotificationSettingsActivity.class)));
        findViewById(R.id.rowTerms).setOnClickListener(v ->
                startActivity(new Intent(this, TermsActivity.class)));
        findViewById(R.id.rowAbout).setOnClickListener(v ->
                startActivity(new Intent(this, AboutActivity.class)));

        MaterialButton btnLogout = findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(v -> confirmLogout());
    }

    // ---------------- Theme ----------------
    private void setupTheme() {
        boolean dark = getSharedPreferences(PREFS, MODE_PRIVATE).getBoolean(KEY_DARK, false);
        switchTheme.setChecked(dark);
        tvThemeState.setText(dark ? R.string.theme_on : R.string.theme_off);

        switchTheme.setOnCheckedChangeListener((b, checked) -> {
            getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean(KEY_DARK, checked).apply();
            tvThemeState.setText(checked ? R.string.theme_on : R.string.theme_off);
            AppCompatDelegate.setDefaultNightMode(checked
                    ? AppCompatDelegate.MODE_NIGHT_YES
                    : AppCompatDelegate.MODE_NIGHT_NO);
        });
    }

    // ---------------- Account ----------------
    private void loadAccount() {
        apiService.getAccount().enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<AccountModel>> call,
                                   @NonNull Response<ApiResponse<AccountModel>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    bind(response.body().getData());
                } else {
                    Toast.makeText(ProfileActivity.this, "Couldn't load profile", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(@NonNull Call<ApiResponse<AccountModel>> call, @NonNull Throwable t) {
                Toast.makeText(ProfileActivity.this, getString(R.string.error_network), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void bind(AccountModel a) {
        tvName.setText(a.getFullName() == null ? getString(R.string.dash) : a.getFullName());
        tvEmail.setText(a.getEmail() == null ? getString(R.string.dash) : a.getEmail());

        if (a.getProfileImage() != null && !a.getProfileImage().isEmpty()) {
            Bitmap bmp = ImageUtils.fromBase64(a.getProfileImage());
            if (bmp != null) {
                ivAvatar.setImageBitmap(bmp);
                ivAvatar.setImageTintList(null);
            }
        } else {
            ivAvatar.setImageResource(R.drawable.outline_person_24);
            ivAvatar.setImageTintList(android.content.res.ColorStateList.valueOf(
                    ContextCompat.getColor(this, R.color.colorTextSecondary)));
        }
    }

    // ---------------- Photo ----------------
    private void registerLaunchers() {
        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicture(), success -> {
                    if (success && cameraUri != null) startCrop(cameraUri);
                });

        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(), uri -> {
                    if (uri != null) startCrop(uri);
                });

        cameraPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(), granted -> {
                    if (granted) openCamera();
                    else Toast.makeText(this, "Camera permission is needed to take a photo",
                            Toast.LENGTH_LONG).show();
                });

        // uCrop returns its result as an Activity result
        cropLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(), result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri cropped = UCrop.getOutput(result.getData());
                        if (cropped != null) handleCroppedImage(cropped);
                    } else if (result.getResultCode() == UCrop.RESULT_ERROR && result.getData() != null) {
                        Throwable err = UCrop.getError(result.getData());
                        Toast.makeText(this, "Crop failed: " + (err == null ? "" : err.getMessage()),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void showPhotoOptions() {
        String[] options = {"Take Photo", "Choose from Gallery", "Remove Photo"};
        new MaterialAlertDialogBuilder(this)
                .setTitle("Profile Photo")
                .setItems(options, (d, which) -> {
                    if (which == 0) requestCamera();
                    else if (which == 1) galleryLauncher.launch("image/*");
                    else confirmRemovePhoto();
                })
                .show();
    }

    private void requestCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            openCamera();
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void openCamera() {
        try {
            File dir = new File(getCacheDir(), "images");
            if (!dir.exists() && !dir.mkdirs()) {
                Toast.makeText(this, "Couldn't prepare storage for the photo", Toast.LENGTH_LONG).show();
                return;
            }
            File photo = new File(dir, "avatar_" + System.currentTimeMillis() + ".jpg");
            cameraUri = FileProvider.getUriForFile(this,
                    getPackageName() + ".fileprovider", photo);
            cameraLauncher.launch(cameraUri);
        } catch (Exception e) {
            Toast.makeText(this, "Couldn't open camera: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    /** Launches the uCrop screen for the chosen image (square crop, circular preview). */
    private void startCrop(Uri source) {
        File out = new File(getCacheDir(), "cropped_" + System.currentTimeMillis() + ".jpg");
        Uri dest = Uri.fromFile(out);

        UCrop.Options options = new UCrop.Options();
        options.setCircleDimmedLayer(true);          // circular crop overlay, matches the avatar
        options.setShowCropGrid(false);
        options.setHideBottomControls(false);
        options.setCompressionQuality(90);
        options.setToolbarTitle("Crop Photo");
        options.setToolbarColor(ContextCompat.getColor(this, R.color.colorPrimary));
        options.setStatusBarColor(ContextCompat.getColor(this, R.color.colorPrimary));
        options.setActiveControlsWidgetColor(ContextCompat.getColor(this, R.color.colorPrimary));
        options.setToolbarWidgetColor(ContextCompat.getColor(this, R.color.colorTextWhite));

        Intent intent = UCrop.of(source, dest)
                .withAspectRatio(1, 1)               // square
                .withMaxResultSize(512, 512)
                .withOptions(options)
                .getIntent(this);

        cropLauncher.launch(intent);
    }

    @SuppressWarnings("deprecation")
    private void handleCroppedImage(Uri uri) {
        try {
            Bitmap bitmap;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                bitmap = ImageDecoder.decodeBitmap(
                        ImageDecoder.createSource(getContentResolver(), uri));
            } else {
                bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
            }
            if (bitmap == null) {
                Toast.makeText(this, "Couldn't read image", Toast.LENGTH_SHORT).show();
                return;
            }
            ivAvatar.setImageBitmap(bitmap);
            ivAvatar.setImageTintList(null);
            uploadImage(ImageUtils.toBase64(bitmap));
        } catch (Exception e) {
            Toast.makeText(this, "Couldn't load image: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void uploadImage(String base64) {
        pbAvatar.setVisibility(View.VISIBLE);
        apiService.uploadProfileImage(new ProfileImageRequestModel(base64)).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<AccountModel>> call,
                                   @NonNull Response<ApiResponse<AccountModel>> response) {
                pbAvatar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(ProfileActivity.this, "Photo updated", Toast.LENGTH_SHORT).show();
                    if (response.body().getData() != null) bind(response.body().getData());
                } else {
                    Toast.makeText(ProfileActivity.this, "Couldn't upload photo", Toast.LENGTH_LONG).show();
                    loadAccount();
                }
            }
            @Override
            public void onFailure(@NonNull Call<ApiResponse<AccountModel>> call, @NonNull Throwable t) {
                pbAvatar.setVisibility(View.GONE);
                Toast.makeText(ProfileActivity.this, getString(R.string.error_network), Toast.LENGTH_LONG).show();
                loadAccount();
            }
        });
    }

    private void confirmRemovePhoto() {
        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle("Remove Photo")
                .setMessage("Remove your profile photo?")
                .setPositiveButton("Remove", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(d -> {

            // Remove button - RED background + WHITE text
            Button removeButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);

            removeButton.setTextColor(
                    ContextCompat.getColor(this, R.color.colorTextWhite)
            );

            removeButton.setBackgroundTintList(
                    ColorStateList.valueOf(
                            ContextCompat.getColor(this, R.color.colorDanger)
                    )
            );

            // Cancel button
            Button cancelButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);

            cancelButton.setTextColor(
                    ContextCompat.getColor(this, R.color.colorTextWhite)
            );

            // Remove photo action
            removeButton.setOnClickListener(v -> {
                removePhoto();
                dialog.dismiss();
            });
        });

        dialog.show();
    }

    private void removePhoto() {
        pbAvatar.setVisibility(View.VISIBLE);
        apiService.removeProfileImage().enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<AccountModel>> call,
                                   @NonNull Response<ApiResponse<AccountModel>> response) {
                pbAvatar.setVisibility(View.GONE);
                Toast.makeText(ProfileActivity.this, "Photo removed", Toast.LENGTH_SHORT).show();
                loadAccount();
            }
            @Override
            public void onFailure(@NonNull Call<ApiResponse<AccountModel>> call, @NonNull Throwable t) {
                pbAvatar.setVisibility(View.GONE);
                Toast.makeText(ProfileActivity.this, getString(R.string.error_network), Toast.LENGTH_LONG).show();
            }
        });
    }

    // ---------------- Logout ----------------
    private void confirmLogout() {
        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Logout", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(d -> {

            // Logout button
            Button logoutButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);

            logoutButton.setTextColor(
                    ContextCompat.getColor(this, R.color.colorTextWhite)
            );

            logoutButton.setBackgroundTintList(
                    ColorStateList.valueOf(
                            ContextCompat.getColor(this, R.color.colorDanger)
                    )
            );

            // Cancel button
            Button cancelButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);

            cancelButton.setTextColor(
                    ContextCompat.getColor(this, R.color.colorTextWhite)
            );

            // Logout action
            logoutButton.setOnClickListener(v -> {
                session.logout();

                Intent i = new Intent(this, LoginActivity.class);
                i.setFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK |
                                Intent.FLAG_ACTIVITY_CLEAR_TASK
                );

                startActivity(i);
                finish();
            });
        });

        dialog.show();
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return "";
        return s.substring(0, 1).toUpperCase(Locale.getDefault()) + s.substring(1).toLowerCase(Locale.getDefault());
    }
}