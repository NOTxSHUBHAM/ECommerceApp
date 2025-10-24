package com.example.ecommerce.interfaces;


import android.util.Log;

// Create AnalyticsHelper.java
public class AnalyticsHelper {
    public static void logProductView(com.example.ecommerce.models.Product product) {
        Log.d("Analytics", "Product viewed: " + product.getTitle());
    }

    public static void logAddToCart(com.example.ecommerce.models.Product product) {
        Log.d("Analytics", "Product added to cart: " + product.getTitle());
    }

    public static void logPurchase(double total) {
        Log.d("Analytics", "Purchase completed: $" + total);
    }
}