package com.example.drugauth;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

public class ManualEntryActivity extends AppCompatActivity {
    TextInputEditText inputQuery;
    Button btnCheck;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manual_entry);
        inputQuery = findViewById(R.id.inputQuery);
        btnCheck = findViewById(R.id.btnCheck);

        btnCheck.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String q = inputQuery.getText().toString().trim();
                if (q.isEmpty()) {
                    inputQuery.setError("Please enter a value");
                    return;
                }
                // Search DB
                if (MainActivity.DB == null) {
                    MainActivity.DB = new com.example.drugauth.data.DrugDatabase(getApplicationContext());
                }
                com.example.drugauth.models.Drug d = MainActivity.DB.findFirstMatch(q);
                Intent i = new Intent(ManualEntryActivity.this, ResultActivity.class);
                i.putExtra("scanned_query", q);
                if (d != null) {
                    i.putExtra("name", d.name);
                    i.putExtra("nafdac", d.nafdac);
                    i.putExtra("composition", d.composition);
                    i.putExtra("dosage", d.dosageForm);
                    i.putExtra("applicant", d.applicant);
                    i.putExtra("manufacturer", d.manufacturer);
                    i.putExtra("approval", d.approvalDate);
                    i.putExtra("expiry", d.expiryDate);
                }
                startActivity(i);
            }
        });
    }
}
