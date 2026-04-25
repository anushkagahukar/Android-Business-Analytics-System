package com.example.businessanalyticsystem.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.businessanalyticsystem.models.Product;
import com.example.businessanalyticsystem.models.Sale;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class LocalDataManager {
    private static final String PREF_NAME = "LocalData";
    private static final String KEY_PRODUCTS = "products";
    private static final String KEY_SALES = "sales";
    private static final String KEY_USER = "user_name";

    private SharedPreferences prefs;
    private Gson gson;

    public LocalDataManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    public void saveUser(String name) {
        prefs.edit().putString(KEY_USER, name).apply();
    }

    public String getUser() {
        return prefs.getString(KEY_USER, "Demo User");
    }

    public void addProduct(Product product) {
        List<Product> products = getProducts();
        products.add(product);
        String json = gson.toJson(products);
        prefs.edit().putString(KEY_PRODUCTS, json).apply();
    }

    public List<Product> getProducts() {
        String json = prefs.getString(KEY_PRODUCTS, null);
        if (json == null) return new ArrayList<>();
        Type type = new TypeToken<List<Product>>() {}.getType();
        return gson.fromJson(json, type);
    }

    public void updateProduct(Product updatedProduct) {
        List<Product> products = getProducts();
        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getId().equals(updatedProduct.getId())) {
                products.set(i, updatedProduct);
                break;
            }
        }
        String json = gson.toJson(products);
        prefs.edit().putString(KEY_PRODUCTS, json).apply();
    }

    public void addSale(Sale sale) {
        List<Sale> sales = getSales();
        sales.add(sale);
        String json = gson.toJson(sales);
        prefs.edit().putString(KEY_SALES, json).apply();
    }

    public List<Sale> getSales() {
        String json = prefs.getString(KEY_SALES, null);
        if (json == null) return new ArrayList<>();
        Type type = new TypeToken<List<Sale>>() {}.getType();
        return gson.fromJson(json, type);
    }

    public void deleteSale(String saleId) {
        List<Sale> sales = getSales();
        for (int i = 0; i < sales.size(); i++) {
            if (sales.get(i).getId().equals(saleId)) {
                sales.remove(i);
                break;
            }
        }
        String json = gson.toJson(sales);
        prefs.edit().putString(KEY_SALES, json).apply();
    }

    public void clearAllData() {
        prefs.edit().remove(KEY_PRODUCTS).remove(KEY_SALES).apply();
    }
}
