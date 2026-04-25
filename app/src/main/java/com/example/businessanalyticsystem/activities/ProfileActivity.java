package com.example.businessanalyticsystem.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.businessanalyticsystem.R;
import com.example.businessanalyticsystem.utils.LocalDataManager;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvProfileName, tvProfileEmail, tvStatProducts, tvStatSales, tvLevelInfo;
    private android.widget.ProgressBar pbLevel;
    private Button btnLogout, btnClearData;
    private LocalDataManager dataManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        dataManager = new LocalDataManager(this);

        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileEmail = findViewById(R.id.tvProfileEmail);
        tvStatProducts = findViewById(R.id.tvStatProducts);
        tvStatSales = findViewById(R.id.tvStatSales);
        tvLevelInfo = findViewById(R.id.tvLevelInfo);
        pbLevel = findViewById(R.id.pbLevel);
        btnLogout = findViewById(R.id.btnLogout);
        btnClearData = findViewById(R.id.btnClearData);

        loadProfile();

        btnClearData.setOnClickListener(v -> {
            new android.app.AlertDialog.Builder(this)
                .setTitle("Reset Business Data")
                .setMessage("This will delete all products and sales. This cannot be undone.")
                .setPositiveButton("Reset Everything", (dialog, which) -> {
                    dataManager.clearAllData();
                    loadProfile();
                    android.widget.Toast.makeText(this, "All Data Cleared!", android.widget.Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
        });

        btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void loadProfile() {
        String name = dataManager.getUser();
        tvProfileName.setText(name);
        tvProfileEmail.setText(name.toLowerCase().replace(" ", ".") + "@business.local");

        int products = dataManager.getProducts().size();
        int sales = dataManager.getSales().size();

        tvStatProducts.setText(String.valueOf(products));
        tvStatSales.setText(String.valueOf(sales));

        // Logic for Business Level
        int level = 1;
        String title = "Novice Vendor";
        int progress = 20;

        if (sales > 20) {
            level = 3;
            title = "Market Leader";
            progress = 90;
        } else if (sales > 5) {
            level = 2;
            title = "Growing Entrepreneur";
            progress = 60;
        }

        tvLevelInfo.setText("Level " + level + ": " + title);
        pbLevel.setProgress(progress);
    }
}
