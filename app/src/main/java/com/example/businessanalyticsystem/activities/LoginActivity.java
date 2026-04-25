package com.example.businessanalyticsystem.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.businessanalyticsystem.R;
import com.google.android.material.textfield.TextInputEditText;
import com.example.businessanalyticsystem.utils.LocalDataManager;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvRegister;
    private ProgressBar progressBar;
    private LocalDataManager dataManager;

    private static final String TAG = "LifecycleDemo";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        Log.d(TAG, "onCreate triggered");
        Toast.makeText(this, "onCreate triggered", Toast.LENGTH_SHORT).show();

        dataManager = new LocalDataManager(this);
        // ... rest of init ...
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);
        progressBar = findViewById(R.id.progressBar);

        btnLogin.setOnClickListener(v -> loginUser());

        tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart triggered");
        Toast.makeText(this, "onStart triggered", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume triggered");
        Toast.makeText(this, "onResume triggered", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause triggered");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop triggered");
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        Log.d(TAG, "onRestart triggered");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy triggered");
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email is required");
            return;
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password is required");
            return;
        }

        progressBar.setVisibility(View.VISIBLE);

        new android.os.Handler().postDelayed(() -> {
            progressBar.setVisibility(View.GONE);
            String userName = email.split("@")[0];
            dataManager.saveUser(userName);
            
            // Q1.B: Explicit Intent with Data Passing
            Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
            intent.putExtra("EXTRA_USER_NAME", userName); // Passing data
            startActivity(intent);
            finish();
        }, 1000);
    }
}
