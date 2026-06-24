package com.healthapp.bodynex.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.viewpager2.widget.ViewPager2;

import com.healthapp.bodynex.R;
import com.healthapp.bodynex.adapters.OnboardingPagerAdapter;
import com.healthapp.bodynex.models.OnboardingItem;

import java.util.ArrayList;
import java.util.List;

public class OnboardingActivity extends AppCompatActivity {

    private ViewPager2 viewPager;
    private Button btnSkip, btnNext;
    private LinearLayout layoutDots;

    private List<OnboardingItem> list;
    private TextView[] dots;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_onboarding);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            v.setPadding(
                    insets.getInsets(WindowInsetsCompat.Type.systemBars()).left,
                    insets.getInsets(WindowInsetsCompat.Type.systemBars()).top,
                    insets.getInsets(WindowInsetsCompat.Type.systemBars()).right,
                    insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom
            );
            return insets;
        });

        // INIT VIEWS
        viewPager = findViewById(R.id.viewPager);
        btnSkip = findViewById(R.id.btnSkip);
        btnNext = findViewById(R.id.btnNext);
        layoutDots = findViewById(R.id.layoutDots);

        // DATA
        list = new ArrayList<>();

        list.add(new OnboardingItem(
                R.drawable.onboarding1,
                getString(R.string.onboarding_title_1),
                getString(R.string.onboarding_desc_1)
        ));

        list.add(new OnboardingItem(
                R.drawable.onboarding2,
                getString(R.string.onboarding_title_2),
                getString(R.string.onboarding_desc_2)
        ));

        list.add(new OnboardingItem(
                R.drawable.onboarding3,
                getString(R.string.onboarding_title_3),
                getString(R.string.onboarding_desc_3)
        ));

        // ADAPTER
        OnboardingPagerAdapter adapter = new OnboardingPagerAdapter(this, list);
        viewPager.setAdapter(adapter);

        // DOTS
        addDots(0);

        // PAGE CHANGE LISTENER
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);

                addDots(position);

                if (position == list.size() - 1) {

                    // LAST PAGE UI
                    btnSkip.setVisibility(View.GONE);

                    btnNext.setText(R.string.btn_get_started);
                    btnNext.setTextColor(getColor(R.color.colorTextWhite));

                    ViewGroup.LayoutParams params = btnNext.getLayoutParams();
                    params.width = ViewGroup.LayoutParams.MATCH_PARENT;
                    btnNext.setLayoutParams(params);

                    btnNext.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);

                } else {

                    // NORMAL PAGES UI
                    btnSkip.setVisibility(View.VISIBLE);

                    btnNext.setText(R.string.btn_next);
                    btnNext.setTextColor(getColor(R.color.colorTextWhite));

                    ViewGroup.LayoutParams params = btnNext.getLayoutParams();
                    params.width = ViewGroup.LayoutParams.WRAP_CONTENT;
                    btnNext.setLayoutParams(params);

                    btnNext.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
                }
            }
        });

        // SKIP → LOGIN
        btnSkip.setOnClickListener(v -> goToLogin());

        // NEXT BUTTON
        btnNext.setOnClickListener(v -> {
            int current = viewPager.getCurrentItem();

            if (current < list.size() - 1) {
                viewPager.setCurrentItem(current + 1);
            } else {
                goToLogin();
            }
        });
    }

    // DOT INDICATOR
    private void addDots(int position) {

        layoutDots.removeAllViews();
        dots = new TextView[list.size()];

        for (int i = 0; i < list.size(); i++) {
            dots[i] = new TextView(this);
            dots[i].setText("•");
            dots[i].setTextSize(35);
            dots[i].setTextColor(getColor(R.color.colorDotInactive));
            layoutDots.addView(dots[i]);
        }

        if (dots.length > 0) {
            dots[position].setTextColor(getColor(R.color.colorDotActive));
        }
    }

    // NAVIGATE TO LOGIN
    private void goToLogin() {
        Intent intent = new Intent(OnboardingActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
    }
}