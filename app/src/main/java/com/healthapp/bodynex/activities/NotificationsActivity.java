package com.healthapp.bodynex.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.healthapp.bodynex.R;
import com.healthapp.bodynex.adapters.InvitationAdapter;
import com.healthapp.bodynex.adapters.NotificationAdapter;
import com.healthapp.bodynex.api.ApiClient;
import com.healthapp.bodynex.api.ApiService;
import com.healthapp.bodynex.models.ApiResponse;
import com.healthapp.bodynex.models.FamilyMemberModel;
import com.healthapp.bodynex.models.NotificationModel;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NotificationsActivity extends AppCompatActivity {

    private RecyclerView rvInvitations, rvNotifications;
    private TextView tvEmpty;
    private LinearLayout invitesSection;

    private final List<FamilyMemberModel> invites = new ArrayList<>();
    private final List<NotificationModel> notifs = new ArrayList<>();
    private InvitationAdapter inviteAdapter;
    private NotificationAdapter notifAdapter;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);
        apiService = ApiClient.getApiService(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        rvInvitations = findViewById(R.id.rvInvitations);
        rvNotifications = findViewById(R.id.rvNotifications);
        invitesSection = findViewById(R.id.invitesSection);
        tvEmpty = findViewById(R.id.tvEmptyNotif);

        rvInvitations.setLayoutManager(new LinearLayoutManager(this));
        inviteAdapter = new InvitationAdapter(invites, new InvitationAdapter.Listener() {
            @Override public void onAccept(FamilyMemberModel m) { respond(m, true); }
            @Override public void onDecline(FamilyMemberModel m) { respond(m, false); }
        });
        rvInvitations.setAdapter(inviteAdapter);

        rvNotifications.setLayoutManager(new LinearLayoutManager(this));
        notifAdapter = new NotificationAdapter(notifs);
        rvNotifications.setAdapter(notifAdapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadInvitations();
        loadNotifications();
    }

    private void loadInvitations() {
        apiService.getInvitations().enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<List<FamilyMemberModel>>> call,
                                   @NonNull Response<ApiResponse<List<FamilyMemberModel>>> response) {
                invites.clear();
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    invites.addAll(response.body().getData());
                }
                inviteAdapter.notifyDataSetChanged();
                invitesSection.setVisibility(invites.isEmpty() ? View.GONE : View.VISIBLE);
                updateEmpty();
            }
            @Override
            public void onFailure(@NonNull Call<ApiResponse<List<FamilyMemberModel>>> call, @NonNull Throwable t) {
                invitesSection.setVisibility(View.GONE);
            }
        });
    }

    private void loadNotifications() {
        apiService.getNotifications().enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<List<NotificationModel>>> call,
                                   @NonNull Response<ApiResponse<List<NotificationModel>>> response) {
                notifs.clear();
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    notifs.addAll(response.body().getData());
                }
                notifAdapter.notifyDataSetChanged();
                updateEmpty();
            }
            @Override
            public void onFailure(@NonNull Call<ApiResponse<List<NotificationModel>>> call, @NonNull Throwable t) {
                Toast.makeText(NotificationsActivity.this, getString(R.string.error_network), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void updateEmpty() {
        boolean nothing = invites.isEmpty() && notifs.isEmpty();
        tvEmpty.setVisibility(nothing ? View.VISIBLE : View.GONE);
    }

    private void respond(FamilyMemberModel m, boolean accept) {
        Call<ApiResponse<Object>> call = accept
                ? apiService.acceptInvitation(m.getId())
                : apiService.declineInvitation(m.getId());
        call.enqueue(new Callback<>() {
            @Override public void onResponse(@NonNull Call<ApiResponse<Object>> c, @NonNull Response<ApiResponse<Object>> r) {
                Toast.makeText(NotificationsActivity.this, accept ? "Accepted!" : "Declined", Toast.LENGTH_SHORT).show();
                loadInvitations();
                loadNotifications();
            }
            @Override public void onFailure(@NonNull Call<ApiResponse<Object>> c, @NonNull Throwable t) {
                Toast.makeText(NotificationsActivity.this, getString(R.string.error_network), Toast.LENGTH_LONG).show();
            }
        });
    }
}
