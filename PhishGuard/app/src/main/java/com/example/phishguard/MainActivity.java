package com.example.phishguard;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.ImageButton;
import java.util.concurrent.Executors;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private EditText urlInput;
    private TextView resultText;
    private AppDatabase db;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        TextView linksScannedCount = findViewById(R.id.linksScannedCount);
        TextView threatsBlockedCount = findViewById(R.id.threatsBlockedCount);

        urlInput = findViewById(R.id.urlInput);
        resultText = findViewById(R.id.resultText);
        RiskGaugeView riskGauge = findViewById(R.id.riskGauge);
        TextView riskLabel = findViewById(R.id.riskLabel);
        Button checkButton = findViewById(R.id.checkButton);
        Button historyButton = findViewById(R.id.historyButton);
        ImageButton profileButton = findViewById(R.id.profileButton);

        // db and session must be initialized BEFORE any background thread uses them
        db = AppDatabase.getInstance(getApplicationContext());
        session = new SessionManager(this);

        // If somehow not logged in, send back to login screen
        if (!session.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        Executors.newSingleThreadExecutor().execute(() -> {
            List<HistoryEntity> allHistory = db.historyDao().getAll();
            int total = allHistory.size();
            int threats = 0;
            for (HistoryEntity h : allHistory) {
                if (h.isPhishing) threats++;
            }
            int finalThreats = threats;
            runOnUiThread(() -> {
                linksScannedCount.setText(String.valueOf(total));
                threatsBlockedCount.setText(String.valueOf(finalThreats));
            });
        });

        historyButton.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, HistoryActivity.class));
        });

        profileButton.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, ProfileActivity.class));
        });

        checkButton.setOnClickListener(v -> {
            String url = urlInput.getText().toString().trim();

            if (url.isEmpty()) {
                resultText.setText("Please enter a URL");
                resultText.setTextColor(Color.GRAY);
                return;
            }

            resultText.setText("Checking...");
            resultText.setTextColor(Color.GRAY);

            String token = "Bearer " + session.getToken();
            ApiService api = ApiClient.getApiService();
            Call<CheckResponse> call = api.checkUrl(token, new UrlRequest(url));

            call.enqueue(new Callback<CheckResponse>() {
                @Override
                public void onResponse(Call<CheckResponse> call, Response<CheckResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        CheckResponse result = response.body();
                        boolean isPhishing = result.isPhishing();
                        double confidence = result.getConfidence();

                        int riskPercent = (int) Math.round(confidence * 100);

                        if (isPhishing) {
                            riskGauge.setValue(riskPercent, true);
                            riskLabel.setText("Risk - SUSPICIOUS");
                            riskLabel.setTextColor(Color.parseColor("#FF3B5C"));
                            resultText.setText("⚠️ This URL shows signs of phishing.");
                        } else {
                            riskGauge.setValue(riskPercent, false);
                            riskLabel.setText("SYSTEM SECURE");
                            riskLabel.setTextColor(Color.parseColor("#39FF14"));
                            resultText.setText("✅ No threats detected.");
                        }

                        // Also save locally for offline viewing, then refresh the counters
                        Executors.newSingleThreadExecutor().execute(() -> {
                            HistoryEntity entry = new HistoryEntity();
                            entry.url = url;
                            entry.isPhishing = isPhishing;
                            entry.timestamp = System.currentTimeMillis();
                            db.historyDao().insert(entry);

                            List<HistoryEntity> allHistory = db.historyDao().getAll();
                            int total = allHistory.size();
                            int threats = 0;
                            for (HistoryEntity h : allHistory) {
                                if (h.isPhishing) threats++;
                            }
                            int finalThreats = threats;
                            runOnUiThread(() -> {
                                linksScannedCount.setText(String.valueOf(total));
                                threatsBlockedCount.setText(String.valueOf(finalThreats));
                            });
                        });

                    } else if (response.code() == 401) {
                        resultText.setText("Session expired, please log in again");
                        session.clearSession();
                        startActivity(new Intent(MainActivity.this, LoginActivity.class));
                        finish();
                    } else {
                        resultText.setText("Error: Server returned invalid response");
                        resultText.setTextColor(Color.parseColor("#39FF14"));  // safe - neon green
                        resultText.setTextColor(Color.parseColor("#FF3B5C"));  // danger - use this instead of Color.RED;
                    }
                }

                @Override
                public void onFailure(Call<CheckResponse> call, Throwable t) {
                    resultText.setText("Error: Could not reach server (" + t.getMessage() + ")");
                    resultText.setTextColor(Color.GRAY);
                }
            });
        });
    }
}
