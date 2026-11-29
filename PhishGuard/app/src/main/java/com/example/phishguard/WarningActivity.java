package com.example.phishguard;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

public class WarningActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_warning);

        String url = getIntent().getStringExtra("url");
        double confidence = getIntent().getDoubleExtra("confidence", 0.0);

        TextView urlText = findViewById(R.id.warningUrlText);
        TextView confidenceText = findViewById(R.id.warningConfidenceText);
        Button goBackButton = findViewById(R.id.goBackButton);

        urlText.setText(url);
        confidenceText.setText(Math.round(confidence * 100) + "% confidence this is phishing");

        goBackButton.setOnClickListener(v -> {
            Intent homeIntent = new Intent(Intent.ACTION_MAIN);
            homeIntent.addCategory(Intent.CATEGORY_HOME);
            homeIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(homeIntent);
            finish();
        });
    }
}