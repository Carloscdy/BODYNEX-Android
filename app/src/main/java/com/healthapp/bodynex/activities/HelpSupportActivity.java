package com.healthapp.bodynex.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.healthapp.bodynex.R;

public class HelpSupportActivity extends AppCompatActivity {

    private static final String SUPPORT_EMAIL = "bodynexadmin@gmail.com";

    private static final String[][] FAQ = {
            {"How is my BMI calculated?",
                    "BMI is your weight in kilograms divided by your height in metres squared. Under 18.5 is underweight, 18.5 to 24.9 is normal, 25 to 29.9 is overweight, and 30 or above is obese."},
            {"How is my health score calculated?",
                    "Your score combines BMI, water intake, sleep quality, daily steps and blood pressure. Each part contributes a share of the total, and only the parts you have data for are counted."},
            {"Why do my steps and calories reset every day?",
                    "The dashboard shows today's activity only, so it starts fresh at midnight. Nothing is lost — every walking session stays saved in your history."},
            {"How are calories burned estimated?",
                    "We use the standard MET formula: MET value multiplied by body weight in kilograms multiplied by hours of activity. Walking has a MET of about 3.5."},
            {"Can my family see my data without permission?",
                    "No. A family member can only see your health information after you accept their invitation. You can decline it, or remove the link later at any time."},
            {"What happens if I remove a family member?",
                    "The link is deleted immediately and they can no longer see any of your health data. You can invite them again later if you want."},
            {"Is my password stored safely?",
                    "Yes. Passwords are hashed before being stored, so the actual password is never saved anywhere and cannot be read by anyone."}
    };

    private static final String[][] TROUBLE = {
            {"My reminder didn't go off",
                    "Open Settings, then Apps, then BODYNEX. Allow notifications, allow Alarms & reminders under Special access, and set Battery to 'Don't optimize'. Some phones stop background alarms aggressively."},
            {"The map doesn't move while I walk",
                    "GPS needs a clear view of the sky, so test outdoors. Keep the app open with the screen on, allow location permission, and walk at least 30 to 50 metres before the distance changes."},
            {"My steps show 0",
                    "Your phone may not have a hardware step sensor. In that case the app estimates steps from the distance you walked instead."},
            {"Can't connect to the server",
                    "Check that your phone and the server are on the same Wi-Fi network, and that the backend is running. A network error message means the request never reached the server."},
            {"A family member's data shows dashes",
                    "They haven't recorded that measurement yet. Once they log a BMI, blood pressure or sleep entry, it appears on their card automatically."}
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help_support);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        buildList(findViewById(R.id.faqContainer), FAQ);
        buildList(findViewById(R.id.troubleContainer), TROUBLE);

        findViewById(R.id.btnAmbulance).setOnClickListener(v -> dial("102"));
        findViewById(R.id.btnPolice).setOnClickListener(v -> dial("100"));
        findViewById(R.id.btnFeedback).setOnClickListener(v -> email("BODYNEX Feedback"));
        findViewById(R.id.btnReportBug).setOnClickListener(v -> email("BODYNEX Bug Report"));
    }

    private void buildList(LinearLayout container, String[][] data) {
        LayoutInflater inflater = LayoutInflater.from(this);
        for (int i = 0; i < data.length; i++) {
            View row = inflater.inflate(R.layout.item_faq, container, false);
            TextView q = row.findViewById(R.id.tvQuestion);
            TextView a = row.findViewById(R.id.tvAnswer);
            ImageView chevron = row.findViewById(R.id.ivChevron);
            View divider = row.findViewById(R.id.faqDivider);

            q.setText(data[i][0]);
            a.setText(data[i][1]);
            if (i == data.length - 1) divider.setVisibility(View.GONE);

            row.findViewById(R.id.faqHeader).setOnClickListener(v -> {
                boolean open = a.getVisibility() == View.VISIBLE;
                a.setVisibility(open ? View.GONE : View.VISIBLE);
                chevron.setRotation(open ? 0f : 90f);
            });
            container.addView(row);
        }
    }

    private void dial(String number) {
        try {
            startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + number)));
        } catch (Exception e) {
            Toast.makeText(this, "Couldn't open the dialer", Toast.LENGTH_SHORT).show();
        }
    }

    private void email(String subject) {
        String version = "1.0";
        try {
            version = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Exception ignored) {}

        String body = "\n\n---\nApp version: " + version
                + "\nDevice: " + android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL
                + "\nAndroid: " + android.os.Build.VERSION.RELEASE;

        Intent i = new Intent(Intent.ACTION_SENDTO);
        i.setData(Uri.parse("mailto:" + SUPPORT_EMAIL));
        i.putExtra(Intent.EXTRA_SUBJECT, subject);
        i.putExtra(Intent.EXTRA_TEXT, body);
        try {
            startActivity(Intent.createChooser(i, "Send email"));
        } catch (Exception e) {
            Toast.makeText(this, "No email app found", Toast.LENGTH_SHORT).show();
        }
    }
}