package com.example.drugauth.data;

import android.content.Context;
import android.util.Log;

import com.example.drugauth.models.Drug;
import com.example.drugauth.util.CsvUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class DrugDatabase {
    private static final String TAG = "DrugDatabase";
    private List<Drug> drugs = new ArrayList<>();

    public DrugDatabase(Context ctx) {
        loadFromAssets(ctx);
    }

    private void loadFromAssets(Context ctx) {
        try {
            InputStream is = ctx.getAssets().open("drugs.csv");
            BufferedReader reader = new BufferedReader(new InputStreamReader(is));
            String headerLine = reader.readLine();
            if (headerLine == null) {
                reader.close();
                return;
            }
            List<String> headers = CsvUtils.parseLine(headerLine);
            HashMap<String, Integer> idx = new HashMap<>();
            for (int i = 0; i < headers.size(); i++) {
                String h = headers.get(i).trim().toLowerCase();
                idx.put(h, i);
            }

            String line;
            while ((line = reader.readLine()) != null) {
                List<String> fields = CsvUtils.parseLine(line);
                Drug d = new Drug();
                d.name = safeGet(fields, idx, "name of product");
                d.nafdac = safeGet(fields, idx, "nafdac reg. no");
                d.composition = safeGet(fields, idx, "composition");
                d.dosageForm = safeGet(fields, idx, "dosage form - presentation");
                d.applicant = safeGet(fields, idx, "name & address of applicant");
                d.manufacturer = safeGet(fields, idx, "name and address of manufacturer");
                d.approvalDate = safeGet(fields, idx, "approval date");
                d.expiryDate = safeGet(fields, idx, "expiry date");
                // Only keep rows that have at least a name or nafdac
                if ((d.name != null && !d.name.isEmpty()) || (d.nafdac != null && !d.nafdac.isEmpty())) {
                    drugs.add(d);
                }
            }
            reader.close();
            Log.i(TAG, "Loaded " + drugs.size() + " drug records.");
        } catch (IOException e) {
            Log.e(TAG, "Error loading drugs.csv", e);
        }
    }

    private String safeGet(List<String> fields, HashMap<String,Integer> idx, String header) {
        Integer pos = null;
        // header may be stored with slightly different spacing/punctuation; check keys approximately
        for (String key : idx.keySet()) {
            if (key.equalsIgnoreCase(header) || key.contains(header.split(" ")[0])) {
                pos = idx.get(key);
                break;
            }
        }
        if (pos == null && idx.containsKey(header.toLowerCase())) pos = idx.get(header.toLowerCase());
        if (pos == null) return "";
        if (pos >= fields.size()) return "";
        return fields.get(pos).trim();
    }

    // best-effort search: returns first match
    public Drug findFirstMatch(String query) {
        if (query == null) return null;
        String q = query.trim().toLowerCase();
        // exact nafdac match first
        for (Drug d : drugs) {
            if (d.nafdac != null && d.nafdac.trim().toLowerCase().equals(q)) return d;
        }
        // substring search
        for (Drug d : drugs) {
            if (d.matchesQuery(q)) return d;
        }
        return null;
    }

    public List<Drug> findAllMatches(String query) {
        List<Drug> out = new ArrayList<>();
        if (query == null) return out;
        String q = query.trim().toLowerCase();
        for (Drug d : drugs) {
            if (d.matchesQuery(q) || (d.nafdac != null && d.nafdac.toLowerCase().contains(q))) {
                out.add(d);
            }
        }
        return out;
    }
}
