package com.example.businessanalyticsystem.activities;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.businessanalyticsystem.R;
import com.example.businessanalyticsystem.models.Sale;
import com.example.businessanalyticsystem.utils.LocalDataManager;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class PredictionActivity extends AppCompatActivity {

    private TextView tvPredictedSales, tvConfidence;
    private LineChart lineChart;
    private LocalDataManager dataManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_prediction);

        tvPredictedSales = findViewById(R.id.tvPredictedSales);
        tvConfidence = findViewById(R.id.tvConfidence);
        lineChart = findViewById(R.id.lineChart);
        dataManager = new LocalDataManager(this);

        loadSalesData();
    }

    private void loadSalesData() {
        List<Sale> sales = dataManager.getSales();
        processPrediction(sales);
    }

    private void processPrediction(List<Sale> sales) {
        if (sales.size() < 2) {
            tvPredictedSales.setText("Need more data for prediction");
            return;
        }

        // Simple Linear Regression: y = mx + c
        // x = time (index), y = sales amount
        
        double sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0;
        int n = sales.size();

        ArrayList<Entry> entries = new ArrayList<>();
        
        for (int i = 0; i < n; i++) {
            double x = i;
            double y = sales.get(i).getTotalAmount();
            
            sumX += x;
            sumY += y;
            sumXY += (x * y);
            sumX2 += (x * x);
            
            entries.add(new Entry((float) x, (float) y));
        }

        double m = (n * sumXY - sumX * sumY) / (n * sumX2 - sumX * sumX);
        double c = (sumY - m * sumX) / n;

        // Predict next month (n-th index)
        double predictedValue = m * n + c;
        if (predictedValue < 0) predictedValue = 0;

        tvPredictedSales.setText(String.format("$%.2f", predictedValue));
        
        // Add predicted point to chart
        entries.add(new Entry((float) n, (float) predictedValue));

        LineDataSet dataSet = new LineDataSet(entries, "Sales Trend & Prediction");
        dataSet.setColor(Color.BLUE);
        dataSet.setCircleColor(Color.RED);
        dataSet.setLineWidth(2f);
        
        LineData lineData = new LineData(dataSet);
        lineChart.setData(lineData);
        lineChart.invalidate();
    }
}
