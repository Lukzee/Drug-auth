package com.example.drugauth;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class ResultActivity extends AppCompatActivity {
    TextView tvStatus, tvName, tvNafdac, tvComposition, tvDosage, tvApplicant, tvManufacturer, tvApproval, tvExpiry;

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        tvStatus = findViewById(R.id.tvStatus);
        tvName = findViewById(R.id.tvName);
        tvNafdac = findViewById(R.id.tvNafdac);
        tvComposition = findViewById(R.id.tvComposition);
        tvDosage = findViewById(R.id.tvDosage);
        tvApplicant = findViewById(R.id.tvApplicant);
        tvManufacturer = findViewById(R.id.tvManufacturer);
        tvApproval = findViewById(R.id.tvApproval);
        tvExpiry = findViewById(R.id.tvExpiry);

        Intent i = getIntent();
        String scanned = i.getStringExtra("scanned_query");
        String name = i.getStringExtra("name");
        if (name == null) name = "";
        String nafdac = i.getStringExtra("nafdac");
        if (nafdac == null) nafdac = "";
        String composition = i.getStringExtra("composition");
        String dosage = i.getStringExtra("dosage");
        String applicant = i.getStringExtra("applicant");
        String manufacturer = i.getStringExtra("manufacturer");
        String approval = i.getStringExtra("approval");
        String expiry = i.getStringExtra("expiry");

        if (name.isEmpty() && nafdac.isEmpty()) {
            tvStatus.setText("NOT FOUND");
            tvStatus.setTextColor(Color.RED);
            tvName.setText("No record matched: " + scanned);
            tvNafdac.setText("");
            tvComposition.setText("");
            tvDosage.setText("");
            tvApplicant.setText("");
            tvManufacturer.setText("");
            tvApproval.setText("");
            tvExpiry.setText("");
        } else {
            tvName.setText(name);
            tvNafdac.setText("NAFDAC Reg. No: " + nafdac);
            tvComposition.setText("Composition: " + composition);
            tvDosage.setText("Dosage / Presentation: " + dosage);
            tvApplicant.setText("Applicant: " + applicant);
            tvManufacturer.setText("Manufacturer: " + manufacturer);
            tvApproval.setText("Approval Date: " + approval);
            tvExpiry.setText("Expiry Date: " + expiry);

            boolean expired = false;
            boolean nearExpiry = false;
            if (expiry != null && !expiry.isEmpty()) {
                try {
                    LocalDate ex = LocalDate.parse(expiry);
                    LocalDate now = LocalDate.now();
                    if (ex.isBefore(now) || ex.equals(now)) expired = true;
                    if (!expired && ex.isBefore(now.plusMonths(6))) nearExpiry = true;
                } catch (DateTimeParseException ex) {
                    // ignore invalid date
                }
            }

            String statusText;
            if (expired) {
                statusText = "AUTHENTIC — EXPIRED";
                tvStatus.setText(statusText);
                tvStatus.setTextColor(Color.parseColor("#d32f2f"));
            } else if (nearExpiry) {
                statusText = "AUTHENTIC — NEAR EXPIRY";
                tvStatus.setText(statusText);
                tvStatus.setTextColor(Color.parseColor("#f57c00"));
            } else {
                statusText = "AUTHENTIC";
                tvStatus.setText(statusText);
                tvStatus.setTextColor(Color.parseColor("#2e7d32"));
            }

            // Save result to history
            saveToHistory(name, nafdac, expiry, statusText);
        }

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void saveToHistory(String name, String nafdac, String expiry, String status) {
        SharedPreferences prefs = getSharedPreferences("drug_history", MODE_PRIVATE);
        String existing = prefs.getString("history", "[]");

        try {
            JSONArray arr = new JSONArray(existing);

            JSONObject obj = new JSONObject();
            obj.put("name", name);
            obj.put("nafdac", nafdac);
            obj.put("expiry", expiry);
            obj.put("status", status);
            obj.put("timestamp", System.currentTimeMillis());

            arr.put(obj);

            prefs.edit().putString("history", arr.toString()).apply();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}
