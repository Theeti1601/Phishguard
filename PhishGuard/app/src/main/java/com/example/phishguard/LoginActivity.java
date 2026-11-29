package com.example.phishguard;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText emailInput, passwordInput;
    private TextView statusText;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        statusText = findViewById(R.id.loginStatusText);
        Button loginButton = findViewById(R.id.loginButton);
        Button signupButton = findViewById(R.id.signupButton);

        session = new SessionManager(this);

        // If already logged in, skip straight to MainActivity
        if (session.isLoggedIn()) {
            goToMain();
        }

        loginButton.setOnClickListener(v -> doLogin());
        signupButton.setOnClickListener(v -> doSignup());
    }

    private void doLogin() {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            statusText.setText("Please enter email and password");
            return;
        }

        ApiService api = ApiClient.getApiService();
        api.login(new AuthRequest(email, password)).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().token != null) {
                    session.saveToken(response.body().token);
                    session.saveEmail(email);
                    goToMain();
                } else {
                    statusText.setText("Login failed: invalid email or password");
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                statusText.setText("Error: " + t.getMessage());
            }
        });
    }

    private void doSignup() {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            statusText.setText("Please enter email and password");
            return;
        }

        ApiService api = ApiClient.getApiService();
        api.signup(new AuthRequest(email, password)).enqueue(new Callback<SignupResponse>() {
            @Override
            public void onResponse(Call<SignupResponse> call, Response<SignupResponse> response) {
                if (response.isSuccessful()) {
                    statusText.setText("Account created! Now tap Login.");
                } else {
                    statusText.setText("Signup failed: account may already exist");
                }
            }

            @Override
            public void onFailure(Call<SignupResponse> call, Throwable t) {
                statusText.setText("Error: " + t.getMessage());
            }
        });
    }

    private void goToMain() {
        startActivity(new Intent(LoginActivity.this, MainActivity.class));
        finish();
    }
}