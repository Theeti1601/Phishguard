package com.example.phishguard;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

public class ProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        TextView profileEmail = findViewById(R.id.profileEmail);
        Button logoutButton = findViewById(R.id.logoutButton);

        SessionManager session = new SessionManager(this);
        String email = session.getEmail();
        profileEmail.setText(email != null ? email : "Unknown user");

        logoutButton.setOnClickListener(v -> {
            session.clearSession();
            startActivity(new Intent(ProfileActivity.this, LoginActivity.class));
            finish();
        });
    }
}