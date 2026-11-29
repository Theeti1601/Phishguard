package com.example.phishguard;

import androidx.appcompat.app.AppCompatActivity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;

public class HistoryActivity extends AppCompatActivity {

    private AppDatabase db;
    private ListView listView;
    private ArrayAdapter<HistoryEntity> adapter;
    private List<HistoryEntity> historyList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        listView = findViewById(R.id.historyListView);
        Button clearAllButton = findViewById(R.id.clearAllButton);
        db = AppDatabase.getInstance(getApplicationContext());
        historyList = new ArrayList<>();

        loadHistory();

        clearAllButton.setOnClickListener(v -> {
            Executors.newSingleThreadExecutor().execute(() -> {
                db.historyDao().deleteAll();
                runOnUiThread(() -> {
                    Toast.makeText(this, "History cleared", Toast.LENGTH_SHORT).show();
                    loadHistory();
                });
            });
        });
    }

    private void loadHistory() {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<HistoryEntity> result = db.historyDao().getAll();
            runOnUiThread(() -> {
                historyList.clear();
                historyList.addAll(result);
                setupAdapter();
            });
        });
    }

    private void setupAdapter() {
        adapter = new ArrayAdapter<HistoryEntity>(this, 0, historyList) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                if (convertView == null) {
                    convertView = LayoutInflater.from(getContext())
                            .inflate(R.layout.item_history, parent, false);
                }
                HistoryEntity entry = getItem(position);

                TextView rowUrl = convertView.findViewById(R.id.rowUrl);
                TextView rowTime = convertView.findViewById(R.id.rowTime);
                TextView rowVerdict = convertView.findViewById(R.id.rowVerdict);
                TextView rowDelete = convertView.findViewById(R.id.rowDelete);

                rowUrl.setText(entry.url);
                rowTime.setText(new SimpleDateFormat("MM-dd HH:mm", Locale.getDefault())
                        .format(entry.timestamp));

                if (entry.isPhishing) {
                    rowVerdict.setText("PHISHING");
                    rowVerdict.setTextColor(Color.parseColor("#FF3B5C"));
                } else {
                    rowVerdict.setText("SAFE");
                    rowVerdict.setTextColor(Color.parseColor("#39FF14"));
                }

                rowDelete.setOnClickListener(v -> {
                    Executors.newSingleThreadExecutor().execute(() -> {
                        db.historyDao().delete(entry);
                        runOnUiThread(HistoryActivity.this::loadHistory);
                    });
                });

                return convertView;
            }
        };
        listView.setAdapter(adapter);
    }
}