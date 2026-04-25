package com.example.businessanalyticsystem.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.businessanalyticsystem.R;
import com.example.businessanalyticsystem.models.Product;
import com.google.android.material.textfield.TextInputEditText;
import com.example.businessanalyticsystem.utils.LocalDataManager;
import java.util.UUID;

public class AddProductActivity extends AppCompatActivity {

    private TextInputEditText etProductName, etCategory, etPrice, etStock;
    private Button btnAddProduct;
    private LocalDataManager dataManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_product);

        dataManager = new LocalDataManager(this);

        etProductName = findViewById(R.id.etProductName);
        etCategory = findViewById(R.id.etCategory);
        etPrice = findViewById(R.id.etPrice);
        etStock = findViewById(R.id.etStock);
        btnAddProduct = findViewById(R.id.btnAddProduct);

        btnAddProduct.setOnClickListener(v -> saveProduct());
    }

    private void saveProduct() {
        String name = etProductName.getText().toString().trim();
        String category = etCategory.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();
        String stockStr = etStock.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(category) || TextUtils.isEmpty(priceStr) || TextUtils.isEmpty(stockStr)) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        double price = Double.parseDouble(priceStr);
        int stock = Integer.parseInt(stockStr);

        String id = UUID.randomUUID().toString();
        Product product = new Product(id, name, category, price, stock);

        dataManager.addProduct(product);
        Toast.makeText(AddProductActivity.this, "Product Added Locally", Toast.LENGTH_SHORT).show();
        finish();
    }
}
