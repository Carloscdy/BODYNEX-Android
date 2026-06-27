package com.healthapp.bodynex.activities;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;

import com.healthapp.bodynex.R;
import com.healthapp.bodynex.utils.SessionManager;

public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DURATION = 1800L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ProgressBar progressBar = findViewById(R.id.progressBar);
        SessionManager session = new SessionManager(this);

        ObjectAnimator animator = ObjectAnimator.ofInt(progressBar, "progress", 0, 100);
        animator.setDuration(SPLASH_DURATION);
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                routeNext(session);
            }
        });
        animator.start();
    }

    private void routeNext(SessionManager session) {
        Intent intent;
        if (session.isLoggedIn()) {
            intent = session.isProfileComplete()
                    ? new Intent(this, DashboardActivity.class)      // returning user
                    : new Intent(this, UserInfoSetupActivity.class); // signed up, setup unfinished
        } else {
            intent = new Intent(this, OnboardingActivity.class);     // logged out / first launch
        }
        startActivity(intent);
        finish();
    }
}