package com.healthapp.bodynex.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.healthapp.bodynex.R;
import com.healthapp.bodynex.adapters.FamilyAdapter;
import com.healthapp.bodynex.api.ApiClient;
import com.healthapp.bodynex.api.ApiService;
import com.healthapp.bodynex.models.ApiResponse;
import com.healthapp.bodynex.models.FamilyMemberModel;
import com.healthapp.bodynex.models.FamilyOverviewModel;
import com.healthapp.bodynex.models.InviteRequestModel;
import com.mikhaellopez.circularprogressbar.CircularProgressBar;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FamilyMonitoringActivity extends AppCompatActivity {

    private RecyclerView rvFamilyMembers;
    private FamilyAdapter adapter;
    private final List<FamilyMemberModel> memberList = new ArrayList<>();
    private final List<FamilyMemberModel> fullList = new ArrayList<>();
    private TextInputEditText etSearch;

    private TextView tvTotal, tvHealthy, tvAttention, tvFamilyScore, tvSummary;
    private CircularProgressBar cpbFamilyScore;

    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_family_monitoring);

        apiService = ApiClient.getApiService(this);

        initViews();
        setupSearch();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFamily();
    }

    private void initViews() {
        rvFamilyMembers = findViewById(R.id.rvFamilyMembers);
        rvFamilyMembers.setLayoutManager(new LinearLayoutManager(this));
        adapter = new FamilyAdapter(memberList, this, this::confirmRemove);
        rvFamilyMembers.setAdapter(adapter);

        tvTotal = findViewById(R.id.tvTotalMembers);
        tvHealthy = findViewById(R.id.tvHealthyCount);
        tvAttention = findViewById(R.id.tvAttentionCount);
        tvFamilyScore = findViewById(R.id.tvFamilyScore);
        tvSummary = findViewById(R.id.tvFamilySummary);
        cpbFamilyScore = findViewById(R.id.cpbFamilyScore);

        findViewById(R.id.fabAddMember).setOnClickListener(v -> showInviteDialog());

        setupToolbar();
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        View bell = findViewById(R.id.ivNotification);
        if (bell != null) bell.setOnClickListener(v ->
                startActivity(new Intent(this, NotificationsActivity.class)));
    }

    private void setupSearch() {
        etSearch = findViewById(R.id.etSearchFamily);
        if (etSearch == null) return;
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { filter(s.toString()); }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void filter(String text) {
        List<FamilyMemberModel> filtered = new ArrayList<>();
        for (FamilyMemberModel m : fullList) {
            String name = m.displayName() == null ? "" : m.displayName().toLowerCase();
            String email = m.getEmail() == null ? "" : m.getEmail().toLowerCase();
            if (name.contains(text.toLowerCase()) || email.contains(text.toLowerCase())) filtered.add(m);
        }
        adapter.updateList(filtered);
    }

    private void loadFamily() {
        apiService.getFamily().enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<FamilyOverviewModel>> call,
                                   @NonNull Response<ApiResponse<FamilyOverviewModel>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    FamilyOverviewModel o = response.body().getData();
                    bindOverview(o);
                    fullList.clear();
                    if (o.getMembers() != null) fullList.addAll(o.getMembers());
                    memberList.clear();
                    memberList.addAll(fullList);
                    adapter.updateList(memberList);
                } else {
                    Toast.makeText(FamilyMonitoringActivity.this, "Couldn't load family", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<FamilyOverviewModel>> call, @NonNull Throwable t) {
                Toast.makeText(FamilyMonitoringActivity.this, getString(R.string.error_network), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void bindOverview(FamilyOverviewModel o) {
        if (tvTotal != null) tvTotal.setText(String.valueOf(o.getTotalMembers()));
        if (tvHealthy != null) tvHealthy.setText(String.valueOf(o.getHealthyCount()));
        if (tvAttention != null) tvAttention.setText(String.valueOf(o.getAttentionCount()));
        if (tvFamilyScore != null) tvFamilyScore.setText(o.getFamilyScore() + "%");
        if (tvSummary != null) tvSummary.setText(o.getSummary());
        if (cpbFamilyScore != null) {
            cpbFamilyScore.setProgressMax(100f);
            cpbFamilyScore.setProgressWithAnimation((float) o.getFamilyScore(), 1000L);
        }
    }

    // ---------- REMOVE MEMBER (long-press on a card) ----------
    private void confirmRemove(FamilyMemberModel m) {
        // App Behaviour: skip the confirmation if the user turned it off
        boolean askFirst = getSharedPreferences(SettingsActivity.PREFS, MODE_PRIVATE)
                .getBoolean(SettingsActivity.KEY_CONFIRM_DELETE, true);
        if (!askFirst) {
            removeMember(m);
            return;
        }

        String name = m.displayName();
        String msg = m.isPending()
                ? "Cancel the invitation sent to " + name + "?"
                : "Remove " + name + " from your family? You will no longer see their health data.";

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(m.isPending() ? "Cancel Invitation" : "Remove Member")
                .setMessage(msg)
                .setPositiveButton(m.isPending() ? "Cancel Invite" : "Remove", null)
                .setNegativeButton("Keep", null)
                .create();

        dialog.setOnShowListener(d -> {
            android.widget.Button positive = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            android.widget.Button negative = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);

            positive.setTextColor(ContextCompat.getColor(this, R.color.colorTextWhite));
            negative.setTextColor(ContextCompat.getColor(this, R.color.colorTextWhite));

            positive.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                    ContextCompat.getColor(this, R.color.colorDanger)));
            negative.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                    ContextCompat.getColor(this, R.color.colorSuccess)));

            positive.setOnClickListener(v -> {
                removeMember(m);
                dialog.dismiss();
            });
        });
        dialog.show();
    }

    private void removeMember(FamilyMemberModel m) {
        apiService.removeFamilyMember(m.getId()).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<Object>> call,
                                   @NonNull Response<ApiResponse<Object>> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(FamilyMonitoringActivity.this, "Removed", Toast.LENGTH_SHORT).show();
                    loadFamily();
                } else {
                    Toast.makeText(FamilyMonitoringActivity.this,
                            parseError(response), Toast.LENGTH_LONG).show();
                }
            }
            @Override
            public void onFailure(@NonNull Call<ApiResponse<Object>> call, @NonNull Throwable t) {
                Toast.makeText(FamilyMonitoringActivity.this, getString(R.string.error_network), Toast.LENGTH_LONG).show();
            }
        });
    }

    // ---------- INVITE ----------
    private void showInviteDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_invite_member, null);
        TextInputEditText etEmail = dialogView.findViewById(R.id.etInviteEmail);
        AutoCompleteTextView acRelation = dialogView.findViewById(R.id.etInviteRelation);
        TextInputLayout tilRelation = dialogView.findViewById(R.id.tilInviteRelation);

        List<String> relations = Arrays.asList(getResources().getStringArray(R.array.family_relations));
        ArrayAdapter<String> relationAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_list_item_1, relations);
        acRelation.setAdapter(relationAdapter);
        acRelation.setOnClickListener(v -> acRelation.showDropDown());
        acRelation.setOnItemClickListener((parent, view, position, id) -> tilRelation.setError(null));

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle("Invite Family Member")
                .setView(dialogView)
                .setPositiveButton("Send Invite", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(d -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setTextColor(ContextCompat.getColor(this, R.color.colorTextWhite));
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                    .setTextColor(ContextCompat.getColor(this, R.color.colorTextWhite));
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String email = etEmail.getText() == null ? "" : etEmail.getText().toString().trim();
                String relation = acRelation.getText() == null ? "" : acRelation.getText().toString().trim();

                if (email.isEmpty()) {
                    etEmail.setError("Enter an email");
                    return;
                }
                if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    etEmail.setError("Enter a valid email");
                    return;
                }
                if (relation.isEmpty()) {
                    tilRelation.setError("Select a relation");
                    return;
                }
                if (!relations.contains(relation)) {
                    tilRelation.setError("Choose a relation from the list");
                    return;
                }
                tilRelation.setError(null);
                sendInvite(email, relation, dialog);
            });
        });
        dialog.show();
    }

    private void sendInvite(String email, String relation, AlertDialog dialog) {
        apiService.inviteFamily(new InviteRequestModel(email, relation)).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<FamilyMemberModel>> call,
                                   @NonNull Response<ApiResponse<FamilyMemberModel>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    FamilyMemberModel m = response.body().getData();
                    boolean registered = m != null && m.isRegistered();
                    Toast.makeText(FamilyMonitoringActivity.this,
                            registered ? "Invitation sent!"
                                    : "Invitation saved. " + email + " isn't on BODYNEX yet — "
                                    + "they'll see it once they register with this email.",
                            Toast.LENGTH_LONG).show();
                    dialog.dismiss();
                    loadFamily();
                } else {
                    Toast.makeText(FamilyMonitoringActivity.this,
                            parseError(response), Toast.LENGTH_LONG).show();
                }
            }
            @Override
            public void onFailure(@NonNull Call<ApiResponse<FamilyMemberModel>> call, @NonNull Throwable t) {
                Toast.makeText(FamilyMonitoringActivity.this, getString(R.string.error_network), Toast.LENGTH_LONG).show();
            }
        });
    }

    private String parseError(Response<?> response) {
        try {
            if (response.errorBody() != null) {
                String raw = response.errorBody().string();
                JSONObject json = new JSONObject(raw);
                if (json.has("message")) return json.getString("message");
            }
        } catch (Exception ignored) {}
        return "Request failed (code " + response.code() + ")";
    }
}