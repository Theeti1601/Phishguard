package com.example.phishguard;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.concurrent.Executors;

public class LinkAccessibilityService extends AccessibilityService {

    private String lastCheckedUrl = "";

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        AccessibilityNodeInfo source = getRootInActiveWindow();
        if (source == null) return;

        String url = UrlExtractor.extractUrlFromNode(source);

        if (url != null && !url.isEmpty() && !url.equals(lastCheckedUrl)) {
            lastCheckedUrl = url;
            Log.d("PhishGuard", "Detected URL: " + url);
            checkUrlWithBackend(url);
        }
    }

    private void checkUrlWithBackend(String url) {
        SessionManager session = new SessionManager(getApplicationContext());

        if (!session.isLoggedIn()) {
            Log.d("PhishGuard", "Not logged in, skipping check");
            return;
        }

        String token = "Bearer " + session.getToken();
        ApiService api = ApiClient.getApiService();
        api.checkUrl(token, new UrlRequest(url)).enqueue(new Callback<CheckResponse>() {
            @Override
            public void onResponse(Call<CheckResponse> call, Response<CheckResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    CheckResponse result = response.body();

                    Executors.newSingleThreadExecutor().execute(() -> {
                        AppDatabase db = AppDatabase.getInstance(getApplicationContext());
                        HistoryEntity entry = new HistoryEntity();
                        entry.url = url;
                        entry.isPhishing = result.isPhishing();
                        entry.timestamp = System.currentTimeMillis();
                        db.historyDao().insert(entry);
                    });

                    if (result.isPhishing()) {
                        showWarning(url, result.getConfidence());
                    }
                }
            }

            @Override
            public void onFailure(Call<CheckResponse> call, Throwable t) {
                Log.e("PhishGuard", "Check failed: " + t.getMessage());
            }
        });
    }

    private void showWarning(String url, double confidence) {
        Intent intent = new Intent(this, WarningActivity.class);
        intent.putExtra("url", url);
        intent.putExtra("confidence", confidence);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
    }

    @Override
    public void onInterrupt() {
        Log.d("PhishGuard", "Accessibility service interrupted");
    }

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        Log.d("PhishGuard", "Accessibility service connected");
    }
}