package com.example.businessanalyticsystem.activities;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.businessanalyticsystem.R;
import com.example.businessanalyticsystem.models.Product;
import com.example.businessanalyticsystem.models.Sale;
import com.example.businessanalyticsystem.utils.LocalDataManager;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class SalesEntryActivity extends AppCompatActivity {

    private Spinner spinnerProducts;
    private TextInputEditText etQuantity;
    private TextView tvTotalAmount;
    private Button btnSaveSale;
    private LocalDataManager dataManager;
    private List<Product> productList;
    private Product selectedProduct;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sales_entry);

        dataManager = new LocalDataManager(this);
        productList = new ArrayList<>();

        spinnerProducts = findViewById(R.id.spinnerProducts);
        etQuantity = findViewById(R.id.etQuantity);
        tvTotalAmount = findViewById(R.id.tvTotalAmount);
        btnSaveSale = findViewById(R.id.btnSaveSale);

        loadProducts();

        spinnerProducts.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedProduct = productList.get(position);
                calculateTotal();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        etQuantity.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                calculateTotal();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnSaveSale.setOnClickListener(v -> saveSale());
    }

    private void loadProducts() {
        productList = dataManager.getProducts();
        List<String> productNames = new ArrayList<>();
        for (Product product : productList) {
            productNames.add(product.getName() + " ($" + product.getPrice() + ")");
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(SalesEntryActivity.this,
                android.R.layout.simple_spinner_item, productNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerProducts.setAdapter(adapter);
    }

    private void calculateTotal() {
        String qtyStr = etQuantity.getText().toString();
        if (selectedProduct != null && !TextUtils.isEmpty(qtyStr)) {
            try {
                int qty = Integer.parseInt(qtyStr);
                if (qty > selectedProduct.getStock()) {
                    etQuantity.setError("Only " + selectedProduct.getStock() + " in stock!");
                    tvTotalAmount.setText("Insufficient Stock");
                    tvTotalAmount.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                } else {
                    etQuantity.setError(null);
                    double total = qty * selectedProduct.getPrice();
                    tvTotalAmount.setText(String.format(Locale.getDefault(), "Total: $%.2f", total));
                    tvTotalAmount.setTextColor(getResources().getColor(android.R.color.black));
                }
            } catch (NumberFormatException e) {
                tvTotalAmount.setText("Total: $0.00");
            }
        } else {
            tvTotalAmount.setText("Total: $0.00");
            tvTotalAmount.setTextColor(getResources().getColor(android.R.color.black));
        }
    }

    private void saveSale() {
        String qtyStr = etQuantity.getText().toString();
        if (selectedProduct == null || TextUtils.isEmpty(qtyStr)) {
            Toast.makeText(this, "Please select product and enter quantity", Toast.LENGTH_SHORT).show();
            return;
        }

        int qty = Integer.parseInt(qtyStr);

        if (qty > selectedProduct.getStock()) {
            Toast.makeText(this, "Not enough items in stock!", Toast.LENGTH_LONG).show();
            return;
        }

        double total = qty * selectedProduct.getPrice();
        String id = UUID.randomUUID().toString();
        Sale sale = new Sale(id, selectedProduct.getId(), selectedProduct.getName(), qty, total, System.currentTimeMillis());

        // Update Stock
        selectedProduct.setStock(selectedProduct.getStock() - qty);
        dataManager.updateProduct(selectedProduct);

        dataManager.addSale(sale);
        Toast.makeText(SalesEntryActivity.this, "Order Placed Successfully! 🚀", Toast.LENGTH_SHORT).show();
        finish();
    }
}
