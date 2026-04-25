package com.example.businessanalyticsystem.activities;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.businessanalyticsystem.R;
import com.example.businessanalyticsystem.models.Product;
import com.example.businessanalyticsystem.models.Sale;
import com.example.businessanalyticsystem.utils.LocalDataManager;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AnalyticsActivity extends AppCompatActivity {

    private BarChart barChart;
    private PieChart pieChart;
    private TextView tvInsights;
    private LocalDataManager dataManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analytics);

        barChart = findViewById(R.id.barChart);
        pieChart = findViewById(R.id.pieChart);
        tvInsights = findViewById(R.id.tvInsights);
        dataManager = new LocalDataManager(this);

        loadData();
    }

    private void loadData() {
        List<Sale> sales = dataManager.getSales();
        updateBarChart(sales);
        updatePieChart(sales);
        generateInsights(sales);
    }

    private void updateBarChart(List<Sale> sales) {
        ArrayList<BarEntry> entries = new ArrayList<>();
        // Simple grouping by order of entry for demonstration
        for (int i = 0; i < sales.size(); i++) {
            entries.add(new BarEntry(i, (float) sales.get(i).getTotalAmount()));
        }

        BarDataSet dataSet = new BarDataSet(entries, "Sales Amount");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        BarData data = new BarData(dataSet);
        barChart.setData(data);
        barChart.invalidate();
    }

    private void updatePieChart(List<Sale> sales) {
        Map<String, Float> categoryMap = new HashMap<>();
        // In a real app, we'd fetch categories from products. 
        // For simplicity, we'll use product names as categories or aggregate.
        for (Sale sale : sales) {
            String name = sale.getProductName();
            categoryMap.put(name, categoryMap.getOrDefault(name, 0f) + (float) sale.getTotalAmount());
        }

        ArrayList<PieEntry> entries = new ArrayList<>();
        for (Map.Entry<String, Float> entry : categoryMap.entrySet()) {
            entries.add(new PieEntry(entry.getValue(), entry.getKey()));
        }

        PieDataSet dataSet = new PieDataSet(entries, "Product Share");
        dataSet.setColors(ColorTemplate.JOYFUL_COLORS);
        PieData data = new PieData(dataSet);
        pieChart.setData(data);
        pieChart.invalidate();
    }

    private void generateInsights(List<Sale> sales) {
        if (sales.isEmpty()) {
            tvInsights.setText("No data available for insights.");
            return;
        }

        double total = 0;
        for (Sale s : sales) total += s.getTotalAmount();
        
        String topProduct = getTopProduct(sales);
        
        StringBuilder insight = new StringBuilder();
        insight.append(String.format("Total Revenue: $%.2f\n", total));
        insight.append("Top Performing Product: ").append(topProduct).append("\n\n");
        
        // Smart Insights Logic
        insight.append("Smart Insights:\n");
        if (total > 500) {
            insight.append("• High Revenue: Business is performing well!\n");
        } else {
            insight.append("• Low Revenue: Consider running a promotion.\n");
        }
        
        if (!topProduct.equals("N/A")) {
            insight.append("• Focus on ").append(topProduct).append(" as it's driving your sales.\n");
        }
        
        if (sales.size() > 10) {
            insight.append("• Consistency: You have a steady stream of sales.\n");
        }

        tvInsights.setText(insight.toString());
    }

    private String getTopProduct(List<Sale> sales) {
        Map<String, Integer> countMap = new HashMap<>();
        String top = "N/A";
        int max = 0;
        for (Sale s : sales) {
            int count = countMap.getOrDefault(s.getProductName(), 0) + s.getQuantity();
            countMap.put(s.getProductName(), count);
            if (count > max) {
                max = count;
                top = s.getProductName();
            }
        }
        return top;
    }
}
