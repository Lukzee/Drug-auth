package com.example.drugauth;

import androidx.appcompat.app.AppCompatActivity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ListView;
import android.widget.ArrayAdapter;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {
    ListView listView;
    ArrayAdapter<String> adapter;
    ArrayList<String> historyList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        listView = findViewById(R.id.historyList);
        historyList = new ArrayList<>();

        loadHistory();
    }

    private void loadHistory() {
        SharedPreferences prefs = getSharedPreferences("drug_history", MODE_PRIVATE);
        String historyJson = prefs.getString("history", "[]");

        try {
            JSONArray array = new JSONArray(historyJson);
            historyList.clear();

            for (int i = array.length() - 1; i >= 0; i--) { // reverse order
                JSONObject obj = array.getJSONObject(i);
                String name = obj.getString("name");
                String nafdac = obj.getString("nafdac");
                String expiry = obj.getString("expiry");
                String status = obj.getString("status");
                long time = obj.getLong("timestamp");

                String dateStr = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
                        .format(new Date(time));

                historyList.add(name + "\nNAFDAC: " + nafdac + "\nExpiry: " + expiry + "\nStatus: " + status + "\nChecked: " + dateStr);
            }

            adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, historyList);
            listView.setAdapter(adapter);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.history_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_clear) {
            getSharedPreferences("drug_history", MODE_PRIVATE).edit().putString("history", "[]").apply();
            loadHistory();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
