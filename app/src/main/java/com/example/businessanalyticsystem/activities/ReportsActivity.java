package com.example.businessanalyticsystem.activities;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.businessanalyticsystem.R;
import com.example.businessanalyticsystem.adapters.SaleAdapter;
import com.example.businessanalyticsystem.models.Sale;
import com.example.businessanalyticsystem.utils.LocalDataManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class ReportsActivity extends AppCompatActivity {

    private TextView tvTotalRevenue, tvTotalSalesCount;
    private RecyclerView rvRecentSales;
    private SaleAdapter adapter;
    private List<Sale> saleList;
    private LocalDataManager dataManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);

        tvTotalRevenue = findViewById(R.id.tvTotalRevenue);
        tvTotalSalesCount = findViewById(R.id.tvTotalSalesCount);
        rvRecentSales = findViewById(R.id.rvRecentSales);

        saleList = new ArrayList<>();
        rvRecentSales.setLayoutManager(new LinearLayoutManager(this));

        dataManager = new LocalDataManager(this);

        loadSales();
    }

    private void loadSales() {
        saleList.clear();
        List<Sale> allSales = dataManager.getSales();
        double totalRevenue = 0;
        for (Sale sale : allSales) {
            saleList.add(sale);
            totalRevenue += sale.getTotalAmount();
        }

        // Show latest sales first
        Collections.reverse(saleList);
        
        adapter = new SaleAdapter(saleList, sale -> {
            new android.app.AlertDialog.Builder(this)
                .setTitle("Delete Order")
                .setMessage("Do you want to delete this order and restore stock?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    // Restore Stock
                    List<com.example.businessanalyticsystem.models.Product> products = dataManager.getProducts();
                    for (com.example.businessanalyticsystem.models.Product p : products) {
                        if (p.getId().equals(sale.getProductId())) {
                            p.setStock(p.getStock() + sale.getQuantity());
                            dataManager.updateProduct(p);
                            break;
                        }
                    }
                    // Delete Sale
                    dataManager.deleteSale(sale.getId());
                    loadSales(); // Refresh
                    Toast.makeText(this, "Order Deleted & Stock Restored", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("No", null)
                .show();
        });
        rvRecentSales.setAdapter(adapter);

        tvTotalRevenue.setText(String.format(Locale.getDefault(), "$%.2f", totalRevenue));
        tvTotalSalesCount.setText(String.valueOf(saleList.size()));
    }
}
