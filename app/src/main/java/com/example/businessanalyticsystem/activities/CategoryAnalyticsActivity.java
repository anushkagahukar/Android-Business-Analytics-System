package com.example.businessanalyticsystem.activities;

import android.os.Bundle;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.businessanalyticsystem.R;
import com.example.businessanalyticsystem.models.Sale;
import com.example.businessanalyticsystem.utils.LocalDataManager;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CategoryAnalyticsActivity extends AppCompatActivity {

    private PieChart pieChart;
    private TextView tvCategoryDetails;
    private LocalDataManager dataManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category_analytics);

        pieChart = findViewById(R.id.pieChart);
        tvCategoryDetails = findViewById(R.id.tvCategoryDetails);
        dataManager = new LocalDataManager(this);

        loadCategoryData();
    }

    private void loadCategoryData() {
        List<Sale> sales = dataManager.getSales();
        if (sales == null || sales.isEmpty()) {
            pieChart.clear();
            pieChart.setNoDataText("No Sales Recorded Yet");
            pieChart.setNoDataTextColor(android.graphics.Color.GRAY);
            tvCategoryDetails.setText("No data available to display.");
            return;
        }

        Map<String, Float> categoryMap = new HashMap<>();
        for (Sale sale : sales) {
            String name = sale.getProductName();
            categoryMap.put(name, categoryMap.getOrDefault(name, 0f) + (float) sale.getTotalAmount());
        }
        updatePieChart(categoryMap);
    }

    private void updatePieChart(Map<String, Float> categoryMap) {
        ArrayList<PieEntry> entries = new ArrayList<>();
        for (Map.Entry<String, Float> entry : categoryMap.entrySet()) {
            entries.add(new PieEntry(entry.getValue(), entry.getKey()));
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        int[] colors = {
            android.graphics.Color.parseColor("#FF6384"),
            android.graphics.Color.parseColor("#36A2EB"),
            android.graphics.Color.parseColor("#FFCE56"),
            android.graphics.Color.parseColor("#4BC0C0"),
            android.graphics.Color.parseColor("#9966FF")
        };
        dataSet.setColors(colors);
        
        // Disable labels inside slices to prevent overlap
        dataSet.setDrawValues(true);
        dataSet.setXValuePosition(PieDataSet.ValuePosition.OUTSIDE_SLICE);
        dataSet.setYValuePosition(PieDataSet.ValuePosition.OUTSIDE_SLICE);
        dataSet.setValueLineColor(android.graphics.Color.DKGRAY);
        dataSet.setValueLinePart1Length(0.4f);
        dataSet.setValueLinePart2Length(0.2f);
        
        PieData data = new PieData(dataSet);
        data.setValueFormatter(new com.github.mikephil.charting.formatter.PercentFormatter(pieChart));
        data.setValueTextSize(12f);
        data.setValueTextColor(android.graphics.Color.BLACK);

        pieChart.setData(data);
        pieChart.setUsePercentValues(true);
        pieChart.setDrawEntryLabels(false); // CRITICAL: This hides the overlapping white text
        pieChart.getDescription().setEnabled(false);
        pieChart.setHoleRadius(50f);
        pieChart.setTransparentCircleRadius(55f);
        pieChart.setCenterText("Sales Share");
        pieChart.setCenterTextSize(18f);
        
        // Better Legend
        com.github.mikephil.charting.components.Legend l = pieChart.getLegend();
        l.setVerticalAlignment(com.github.mikephil.charting.components.Legend.LegendVerticalAlignment.BOTTOM);
        l.setHorizontalAlignment(com.github.mikephil.charting.components.Legend.LegendHorizontalAlignment.CENTER);
        l.setWordWrapEnabled(true);
        
        pieChart.animateY(1200);
        pieChart.invalidate();
    }
}
