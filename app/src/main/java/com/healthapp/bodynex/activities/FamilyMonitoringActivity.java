package com.healthapp.bodynex.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.healthapp.bodynex.R;
import com.healthapp.bodynex.adapters.FamilyAdapter;
import com.healthapp.bodynex.models.FamilyMember;

import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class FamilyMonitoringActivity extends AppCompatActivity {

    private RecyclerView rvFamilyMembers;
    private FamilyAdapter adapter;
    private List<FamilyMember> memberList;
    private TextInputEditText etSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_family_monitoring);

        initViews();
        loadDummyData();
        setupSearch();
    }

    private void setupSearch() {
        etSearch = findViewById(R.id.etSearchFamily);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void filter(String text) {
        List<FamilyMember> filteredList = new ArrayList<>();
        for (FamilyMember item : memberList) {
            if (item.getName().toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(item);
            }
        }
        adapter.updateList(filteredList);
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
        
        findViewById(R.id.ivNotification).setOnClickListener(v -> 
            Toast.makeText(this, "Notifications", Toast.LENGTH_SHORT).show());
    }

    private void initViews() {
        rvFamilyMembers = findViewById(R.id.rvFamilyMembers);
        rvFamilyMembers.setLayoutManager(new LinearLayoutManager(this));

        findViewById(R.id.fabAddMember).setOnClickListener(v -> 
            Toast.makeText(this, "Add Family Member", Toast.LENGTH_SHORT).show());
        
        setupToolbar();
    }

    private void loadDummyData() {
        memberList = new ArrayList<>();
        memberList.add(new FamilyMember("Father", "Head", 52, "Male", 23.5f, "Normal", 8.0f, "7 / 8 glasses", 6245, 92, "Healthy"));
        memberList.add(new FamilyMember("Mother", "Member", 48, "Female", 27.1f, "Overweight", 5.5f, "3 / 8 glasses", 3245, 68, "Needs Attention"));
        memberList.add(new FamilyMember("Brother", "Member", 20, "Male", 21.3f, "Normal", 7.0f, "6 / 8 glasses", 8342, 88, "Healthy"));
        memberList.add(new FamilyMember("Sister", "Member", 16, "Female", 19.8f, "Normal", 8.5f, "7 / 8 glasses", 5621, 90, "Healthy"));
        memberList.add(new FamilyMember("Grandmother", "Member", 72, "Female", 28.2f, "Overweight", 4.0f, "2 / 8 glasses", 1234, 52, "Needs Attention"));

        adapter = new FamilyAdapter(memberList, this);
        rvFamilyMembers.setAdapter(adapter);
    }
}