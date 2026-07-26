package com.healthapp.bodynex.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.healthapp.bodynex.R;
import com.healthapp.bodynex.adapters.InvitationAdapter;
import com.healthapp.bodynex.api.ApiClient;
import com.healthapp.bodynex.api.ApiService;
import com.healthapp.bodynex.models.ApiResponse;
import com.healthapp.bodynex.models.FamilyMemberModel;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class InvitationsActivity extends AppCompatActivity {

    private RecyclerView rv;
    private TextView tvEmpty;
    private final List<FamilyMemberModel> items = new ArrayList<>();
    private InvitationAdapter adapter;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_invitations);
        apiService = ApiClient.getApiService(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        rv = findViewById(R.id.rvInvitations);
        tvEmpty = findViewById(R.id.tvEmptyInvites);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new InvitationAdapter(items, new InvitationAdapter.Listener() {
            @Override public void onAccept(FamilyMemberModel m) { respond(m, true); }
            @Override public void onDecline(FamilyMemberModel m) { respond(m, false); }
        });
        rv.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        load();
    }

    private void load() {
        apiService.getInvitations().enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<List<FamilyMemberModel>>> call,
                                   @NonNull Response<ApiResponse<List<FamilyMemberModel>>> response) {
                items.clear();
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    items.addAll(response.body().getData());
                }
                adapter.notifyDataSetChanged();
                boolean empty = items.isEmpty();
                tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
                rv.setVisibility(empty ? View.GONE : View.VISIBLE);
            }
            @Override
            public void onFailure(@NonNull Call<ApiResponse<List<FamilyMemberModel>>> call, @NonNull Throwable t) {
                Toast.makeText(InvitationsActivity.this, getString(R.string.error_network), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void respond(FamilyMemberModel m, boolean accept) {
        Call<ApiResponse<Object>> call = accept
                ? apiService.acceptInvitation(m.getId())
                : apiService.declineInvitation(m.getId());
        call.enqueue(new Callback<>() {
            @Override public void onResponse(@NonNull Call<ApiResponse<Object>> c, @NonNull Response<ApiResponse<Object>> r) {
                Toast.makeText(InvitationsActivity.this, accept ? "Accepted!" : "Declined", Toast.LENGTH_SHORT).show();
                load();
            }
            @Override public void onFailure(@NonNull Call<ApiResponse<Object>> c, @NonNull Throwable t) {
                Toast.makeText(InvitationsActivity.this, getString(R.string.error_network), Toast.LENGTH_LONG).show();
            }
        });
    }
}