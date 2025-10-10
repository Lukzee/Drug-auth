package com.example.drugauth;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

public class ScanActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scan);

        // Launch ZXing scan UI
        IntentIntegrator integrator = new IntentIntegrator(this);
        integrator.setPrompt("Scan a QR or barcode");
        integrator.setBeepEnabled(true);
        integrator.setOrientationLocked(false);
        integrator.setCaptureActivity(com.journeyapps.barcodescanner.CaptureActivity.class);
        integrator.initiateScan();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        IntentResult r = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if (r != null) {
            if (r.getContents() != null) {
                String scanned = r.getContents();
                // Search DB for scanned string
                if (MainActivity.DB == null) {
                    Toast.makeText(this, "Database not loaded", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }
                // best-effort search
                com.example.drugauth.models.Drug d = MainActivity.DB.findFirstMatch(scanned);
                if (d != null) {
                    Intent i = new Intent(this, ResultActivity.class);
                    i.putExtra("scanned_query", scanned);
                    // pass fields
                    i.putExtra("name", d.name);
                    i.putExtra("nafdac", d.nafdac);
                    i.putExtra("composition", d.composition);
                    i.putExtra("dosage", d.dosageForm);
                    i.putExtra("applicant", d.applicant);
                    i.putExtra("manufacturer", d.manufacturer);
                    i.putExtra("approval", d.approvalDate);
                    i.putExtra("expiry", d.expiryDate);
                    startActivity(i);
                } else {
                    // open result page with null to show not found
                    Intent i = new Intent(this, ResultActivity.class);
                    i.putExtra("scanned_query", scanned);
                    startActivity(i);
                }
            } else {
                Toast.makeText(this, "Scan cancelled", Toast.LENGTH_SHORT).show();
            }
        } else {
            super.onActivityResult(requestCode, resultCode, data);
        }
        finish();
    }
}
