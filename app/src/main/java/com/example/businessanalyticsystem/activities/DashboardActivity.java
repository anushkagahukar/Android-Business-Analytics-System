package com.example.businessanalyticsystem.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.businessanalyticsystem.R;
import com.example.businessanalyticsystem.models.Sale;
import com.example.businessanalyticsystem.utils.LocalDataManager;
import com.google.android.material.card.MaterialCardView;

import java.util.List;
import java.util.Random;

public class DashboardActivity extends AppCompatActivity {

    private TextView tvWelcome, tvHealthScore, tvHealthStatus, tvStrategy, tvNextGoal;
    private android.widget.ImageView ivStrategyIcon;
    private ImageButton btnRefreshStrategy;
    private MaterialCardView cardSummary, cardAddProduct, cardSalesEntry, cardAnalytics, cardCategoryAnalytics, cardPrediction, cardReports, cardProfile;
    private LocalDataManager dataManager;

    private final String[] strategies = {
        "Bundle low-selling items with your star products.",
        "Offer a limited-time discount on your top category.",
        "Reach out to customers who haven't purchased in a month.",
        "Consider expanding your 'Electronics' category.",
        "Check your 'Accessories' stock; it's moving fast!",
        "Analyze your weekend sales for potential patterns.",
        "The morning hours seem to have higher traffic.",
        "Focus on improving the profit margin of your best seller."
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        dataManager = new LocalDataManager(this);

        tvWelcome = findViewById(R.id.tvWelcome);
        tvHealthScore = findViewById(R.id.tvHealthScore);
        tvHealthStatus = findViewById(R.id.tvHealthStatus);
        tvNextGoal = findViewById(R.id.tvNextGoal);
        tvStrategy = findViewById(R.id.tvStrategy);
        ivStrategyIcon = findViewById(R.id.ivStrategyIcon);
        btnRefreshStrategy = findViewById(R.id.btnRefreshStrategy);

        cardSummary = findViewById(R.id.cardSummary);
        cardAddProduct = findViewById(R.id.cardAddProduct);
        cardSalesEntry = findViewById(R.id.cardSalesEntry);
        cardAnalytics = findViewById(R.id.cardAnalytics);
        cardCategoryAnalytics = findViewById(R.id.cardCategoryAnalytics);
        cardPrediction = findViewById(R.id.cardPrediction);
        cardReports = findViewById(R.id.cardReports);
        cardProfile = findViewById(R.id.cardProfile);

        loadUserData();
        calculateBusinessHealth();
        showRandomStrategy();

        btnRefreshStrategy.setOnClickListener(v -> showRandomStrategy());

        cardAddProduct.setOnClickListener(v -> startActivity(new Intent(this, AddProductActivity.class)));
        cardSalesEntry.setOnClickListener(v -> startActivity(new Intent(this, SalesEntryActivity.class)));
        cardAnalytics.setOnClickListener(v -> startActivity(new Intent(this, AnalyticsActivity.class)));
        cardCategoryAnalytics.setOnClickListener(v -> startActivity(new Intent(this, CategoryAnalyticsActivity.class)));
        cardPrediction.setOnClickListener(v -> startActivity(new Intent(this, PredictionActivity.class)));
        cardReports.setOnClickListener(v -> startActivity(new Intent(this, ReportsActivity.class)));
        cardProfile.setOnClickListener(v -> startActivity(new Intent(this, ProfileActivity.class)));
    }

    private void showRandomStrategy() {
        int index = new Random().nextInt(strategies.length);
        tvStrategy.setText(strategies[index]);
    }

    private void calculateBusinessHealth() {
        List<com.example.businessanalyticsystem.models.Product> products = dataManager.getProducts();
        List<Sale> sales = dataManager.getSales();
        
        int productCount = products.size();
        int salesCount = sales.size();
        
        if (productCount == 0 && salesCount == 0) {
            tvHealthScore.setText("0%");
            cardSummary.setCardBackgroundColor(getResources().getColor(android.R.color.darker_gray));
            ivStrategyIcon.setImageResource(android.R.drawable.ic_menu_help);
            ivStrategyIcon.setColorFilter(getResources().getColor(android.R.color.white));
            tvHealthStatus.setText("Ready to Start? Add products to see health.");
            tvNextGoal.setText("Goal: Add your first product.");
            return;
        }

        int score = 10; // Start with base 10 if data exists
        double totalRevenue = 0;
        for (Sale s : sales) {
            totalRevenue += s.getTotalAmount();
        }

        if (productCount > 0) score += 10;
        if (productCount > 5) score += 10;
        if (salesCount > 0) score += 10;
        if (salesCount > 5) score += 20;
        if (totalRevenue > 100) score += 20;
        if (totalRevenue > 500) score += 20;

        score = Math.min(score, 100);
        tvHealthScore.setText(score + "%");

        // Change color and icon based on score (Mood Engine)
        if (score < 40) {
            cardSummary.setCardBackgroundColor(getResources().getColor(R.color.expense_red));
            ivStrategyIcon.setImageResource(android.R.drawable.stat_notify_error);
            ivStrategyIcon.setColorFilter(getResources().getColor(R.color.expense_red));
            tvHealthStatus.setText("Survival Mode: Activity is dangerously low.");
            tvNextGoal.setText("Goal: Record 3 sales to stabilize.");
        } else if (score < 75) {
            cardSummary.setCardBackgroundColor(getResources().getColor(R.color.primaryColor));
            ivStrategyIcon.setImageResource(android.R.drawable.ic_dialog_info);
            ivStrategyIcon.setColorFilter(getResources().getColor(R.color.primaryColor));
            tvHealthStatus.setText("Growth Mode: You're doing great! Keep it up.");
            tvNextGoal.setText("Goal: Reach $1000 total revenue for Level 3.");
        } else {
            cardSummary.setCardBackgroundColor(getResources().getColor(R.color.revenue_green));
            ivStrategyIcon.setImageResource(android.R.drawable.btn_star_big_on);
            ivStrategyIcon.setColorFilter(getResources().getColor(R.color.revenue_green));
            tvHealthStatus.setText("Elite Mode: Your business is a Market Leader!");
            tvNextGoal.setText("Goal: Maintain peak performance to stay #1.");
        }
    }

    private void loadUserData() {
        String name = dataManager.getUser();
        tvWelcome.setText("Welcome, " + name);
        // Removed auto-loading of dummy data to allow clean start
    }
}
