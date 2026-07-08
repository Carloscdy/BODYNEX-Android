package com.healthapp.bodynex.activities;

import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.google.android.material.appbar.MaterialToolbar;
import com.healthapp.bodynex.R;
import com.healthapp.bodynex.api.ApiClient;
import com.healthapp.bodynex.api.ApiService;
import com.healthapp.bodynex.models.ApiResponse;
import com.healthapp.bodynex.models.FullReport;
import com.mikhaellopez.circularprogressbar.CircularProgressBar;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReportsActivity extends AppCompatActivity {

    private CircularProgressBar reportProgress;
    private TextView tvReportScore, tvReportLevel, tvReportSummary,
            tvValAge, tvValGender, tvValBmi, tvValBp, tvValSugar, tvValSleep;

    private ApiService apiService;
    private FullReport report;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);

        apiService = ApiClient.getApiService(this);

        setupToolbar();
        bindViews();
        setupButtons();
        loadReport();
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void bindViews() {
        reportProgress = findViewById(R.id.reportProgress);
        tvReportScore = findViewById(R.id.tvReportScore);
        tvReportLevel = findViewById(R.id.tvReportLevel);
        tvReportSummary = findViewById(R.id.tvReportSummary);
        tvValAge = findViewById(R.id.tvValAge);
        tvValGender = findViewById(R.id.tvValGender);
        tvValBmi = findViewById(R.id.tvValBmi);
        tvValBp = findViewById(R.id.tvValBp);
        tvValSugar = findViewById(R.id.tvValSugar);
        tvValSleep = findViewById(R.id.tvValSleep);
    }

    private void setupButtons() {
        findViewById(R.id.btnDownloadPDF).setOnClickListener(v -> {
            if (report == null) {
                Toast.makeText(this, "Report still loading, please wait", Toast.LENGTH_SHORT).show();
                return;
            }
            downloadToPublicDownloads();
        });

        findViewById(R.id.btnShareReport).setOnClickListener(v -> {
            if (report == null) {
                Toast.makeText(this, "Report still loading, please wait", Toast.LENGTH_SHORT).show();
                return;
            }
            shareReport();
        });
    }

    private void loadReport() {
        apiService.getFullReport().enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<FullReport>> call,
                                   @NonNull Response<ApiResponse<FullReport>> response) {
                if (response.isSuccessful() && response.body() != null
                        && response.body().isSuccess() && response.body().getData() != null) {
                    report = response.body().getData();
                    bind(report);
                } else {
                    Toast.makeText(ReportsActivity.this, "Couldn't load report", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(@NonNull Call<ApiResponse<FullReport>> call, @NonNull Throwable t) {
                Toast.makeText(ReportsActivity.this, getString(R.string.error_network), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void bind(FullReport r) {
        int color = colorForLevel(r.getRiskLevel());
        tvReportScore.setText(String.valueOf(r.getRiskScore()));
        tvReportLevel.setText(r.getHeadline());
        tvReportLevel.setTextColor(color);
        tvReportSummary.setText(r.getSummary());
        reportProgress.setProgressBarColor(color);
        reportProgress.setProgressWithAnimation((float) r.getRiskScore(), 1200L);

        tvValAge.setText(r.getAge() == null ? "—" : r.getAge() + " Years");
        tvValGender.setText(r.getGender() == null ? "—" : capitalize(r.getGender()));
        tvValBmi.setText(r.getBmiValue() == null ? "—"
                : String.format(Locale.getDefault(), "%.1f", r.getBmiValue()));
        tvValBp.setText(r.getBloodPressure() == null ? "—" : r.getBloodPressure() + " mmHg");
        tvValSugar.setText(r.getBloodSugar() == null ? "—" : r.getBloodSugar());
        if (r.getSleepMinutes() == null) {
            tvValSleep.setText("—");
        } else {
            int m = r.getSleepMinutes();
            tvValSleep.setText(String.format(Locale.getDefault(), "%dh %02dm", m / 60, m % 60));
        }
    }

    // ===================== Build the PDF bytes =====================
    private byte[] buildPdfBytes() {
        try {
            PdfDocument doc = new PdfDocument();
            PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
            PdfDocument.Page page = doc.startPage(pageInfo);
            Canvas canvas = page.getCanvas();

            Paint title = new Paint(); title.setColor(Color.parseColor("#2E7D32"));
            title.setTextSize(24); title.setFakeBoldText(true);
            Paint h = new Paint(); h.setColor(Color.BLACK); h.setTextSize(16); h.setFakeBoldText(true);
            Paint p = new Paint(); p.setColor(Color.DKGRAY); p.setTextSize(13);

            int x = 40; int y = 60;
            canvas.drawText("BODYNEX Health Risk Report", x, y, title); y += 30;
            canvas.drawText("Name: " + report.getFullName(), x, y, p); y += 20;
            String gen = report.getGeneratedAt() == null ? "" : report.getGeneratedAt().replace("T", " ");
            if (gen.length() > 16) gen = gen.substring(0, 16);
            canvas.drawText("Generated: " + gen, x, y, p); y += 30;

            canvas.drawText("Overall Risk: " + report.getHeadline()
                    + "  (" + report.getRiskScore() + "/100)", x, y, h); y += 22;
            for (String linePart : wrap(report.getSummary(), 80)) {
                canvas.drawText(linePart, x, y, p); y += 18;
            }
            y += 16;

            canvas.drawText("Health Snapshot", x, y, h); y += 22;
            y = line(canvas, x, y, p, "Age", report.getAge() == null ? "—" : report.getAge() + " Years");
            y = line(canvas, x, y, p, "Gender", report.getGender() == null ? "—" : capitalize(report.getGender()));
            y = line(canvas, x, y, p, "BMI", report.getBmiValue() == null ? "—"
                    : String.format(Locale.getDefault(), "%.1f (%s)", report.getBmiValue(),
                    report.getBmiCategory() == null ? "" : capitalize(report.getBmiCategory())));
            y = line(canvas, x, y, p, "Blood Pressure", report.getBloodPressure() == null ? "—"
                    : report.getBloodPressure() + " mmHg (" + safe(report.getBloodPressureStatus()) + ")");
            y = line(canvas, x, y, p, "Blood Sugar", report.getBloodSugar() == null ? "—"
                    : report.getBloodSugar() + " (" + safe(report.getBloodSugarStatus()) + ")");
            y = line(canvas, x, y, p, "Sleep", report.getSleepMinutes() == null ? "—"
                    : (report.getSleepMinutes() / 60) + "h " + (report.getSleepMinutes() % 60) + "m ("
                    + safe(report.getSleepQuality()) + ")");
            y += 20;

            canvas.drawText("Recommendations", x, y, h); y += 22;
            List<String> recs = report.getRecommendations();
            if (recs != null) {
                for (String rec : recs) {
                    for (String linePart : wrap(rec, 80)) {
                        canvas.drawText("• " + linePart, x, y, p); y += 18;
                    }
                    y += 4;
                }
            }

            doc.finishPage(page);

            java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
            doc.writeTo(bos);
            doc.close();
            return bos.toByteArray();
        } catch (Exception e) {
            Toast.makeText(this, "PDF build failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
            return null;
        }
    }

    private String fileName() {
        String stamp = new SimpleDateFormat("yyyy_MM_dd_HH_mm", Locale.US).format(new Date());
        return "Health_Report_" + stamp + ".pdf";
    }

    // ===================== DOWNLOAD to public Downloads/BodyNex =====================
    private void downloadToPublicDownloads() {
        byte[] bytes = buildPdfBytes();
        if (bytes == null) return;
        String name = fileName();

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                // Android 10+ : MediaStore, no permission needed
                ContentValues values = new ContentValues();
                values.put(MediaStore.Downloads.DISPLAY_NAME, name);
                values.put(MediaStore.Downloads.MIME_TYPE, "application/pdf");
                values.put(MediaStore.Downloads.RELATIVE_PATH,
                        Environment.DIRECTORY_DOWNLOADS + "/BodyNex");
                values.put(MediaStore.Downloads.IS_PENDING, 1);

                Uri collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);
                Uri item = getContentResolver().insert(collection, values);
                if (item == null) { Toast.makeText(this, "Could not create file", Toast.LENGTH_SHORT).show(); return; }

                try (OutputStream out = getContentResolver().openOutputStream(item)) {
                    if (out != null) out.write(bytes);
                }
                values.clear();
                values.put(MediaStore.Downloads.IS_PENDING, 0);
                getContentResolver().update(item, values, null, null);

                Toast.makeText(this, "Saved to Downloads/BodyNex/" + name, Toast.LENGTH_LONG).show();
            } else {
                // Android 9 and below : write directly to public Downloads
                File dir = new File(Environment.getExternalStoragePublicDirectory(
                        Environment.DIRECTORY_DOWNLOADS), "BodyNex");
                if (!dir.exists()) dir.mkdirs();
                File file = new File(dir, name);
                try (FileOutputStream fos = new FileOutputStream(file)) {
                    fos.write(bytes);
                }
                Toast.makeText(this, "Saved to Downloads/BodyNex/" + name, Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Download failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    // ===================== SHARE via native share sheet =====================
    private void shareReport() {
        byte[] bytes = buildPdfBytes();
        if (bytes == null) return;

        try {
            // Write to cache (app-private) then expose via FileProvider — safe for sharing
            File cacheDir = new File(getCacheDir(), "reports");
            if (!cacheDir.exists()) cacheDir.mkdirs();
            File file = new File(cacheDir, fileName());
            try (FileOutputStream fos = new FileOutputStream(file)) {
                fos.write(bytes);
            }

            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", file);

            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("application/pdf");
            share.putExtra(Intent.EXTRA_STREAM, uri);
            share.putExtra(Intent.EXTRA_SUBJECT, "My BODYNEX Health Report");
            share.putExtra(Intent.EXTRA_TEXT, "Here is my health report from BODYNEX.");
            share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            startActivity(Intent.createChooser(share, "Share report via"));
        } catch (Exception e) {
            Toast.makeText(this, "Share failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    // ===================== helpers =====================
    private int line(Canvas c, int x, int y, Paint p, String label, String value) {
        c.drawText(label + ":  " + value, x, y, p);
        return y + 20;
    }

    private List<String> wrap(String text, int max) {
        List<String> out = new ArrayList<>();
        if (text == null) return out;
        StringBuilder cur = new StringBuilder();
        for (String word : text.split(" ")) {
            if (cur.length() + word.length() > max) { out.add(cur.toString()); cur = new StringBuilder(); }
            cur.append(word).append(" ");
        }
        if (cur.length() > 0) out.add(cur.toString());
        return out;
    }

    private int colorForLevel(String level) {
        if (level == null) return getColor(R.color.colorSuccess);
        switch (level) {
            case "LOW": return getColor(R.color.colorSuccess);
            case "MODERATE": return getColor(R.color.colorWarning);
            default: return getColor(R.color.colorDanger);
        }
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return "—";
        return s.substring(0, 1).toUpperCase(Locale.getDefault()) + s.substring(1).toLowerCase(Locale.getDefault());
    }
    private String safe(String s) { return s == null ? "—" : capitalize(s); }
}