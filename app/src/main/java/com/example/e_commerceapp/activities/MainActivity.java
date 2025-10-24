package com.example.ecommerce;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.ecommerce.adapters.ProductAdapter;
import com.example.ecommerce.api.ApiService;
import com.example.ecommerce.api.RetrofitClient;
import com.example.ecommerce.database.AppDatabase;
import com.example.ecommerce.models.Product;
import com.example.ecommerce.models.CartItem;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity implements ProductAdapter.OnProductClickListener {
    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private SwipeRefreshLayout swipeRefreshLayout;
    private androidx.appcompat.widget.SearchView searchView;
    private ProductAdapter adapter;
    private List<Product> allProducts = new ArrayList<>();
    private AppDatabase database;
    private FloatingActionButton fabCart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        database = AppDatabase.getInstance(this);
        initializeViews();
        setupSearchView();
        loadProducts();
    }

    private void initializeViews() {
        recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        searchView = findViewById(R.id.searchView);
        fabCart = findViewById(R.id.fabCart);

        // Set up RecyclerView with GridLayoutManager (2 columns)
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));

        // Setup swipe to refresh
        swipeRefreshLayout.setOnRefreshListener(this::loadProducts);

        // Setup cart button
        fabCart.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, com.example.ecommerce.CartActivity.class);
            startActivity(intent);
        });
    }

    private void setupSearchView() {
        searchView.setOnQueryTextListener(new androidx.appcompat.widget.SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterProducts(newText);
                return true;
            }
        });
    }

    private void filterProducts(String query) {
        if (query.isEmpty()) {
            adapter = new ProductAdapter(allProducts, MainActivity.this, MainActivity.this);
            recyclerView.setAdapter(adapter);
        } else {
            List<Product> filteredList = new ArrayList<>();
            for (Product product : allProducts) {
                if (product.getTitle().toLowerCase().contains(query.toLowerCase()) ||
                        product.getCategory().toLowerCase().contains(query.toLowerCase())) {
                    filteredList.add(product);
                }
            }
            adapter = new ProductAdapter(filteredList, MainActivity.this, MainActivity.this);
            recyclerView.setAdapter(adapter);
        }
    }

    private void loadProducts() {
        if (!swipeRefreshLayout.isRefreshing()) {
            showLoading();
        }

        ApiService apiService = RetrofitClient.getApiService();
        Call<List<Product>> call = apiService.getProducts();

        call.enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                swipeRefreshLayout.setRefreshing(false);
                showContent();

                if (response.isSuccessful() && response.body() != null) {
                    allProducts = response.body();
                    adapter = new ProductAdapter(allProducts, MainActivity.this, MainActivity.this);
                    recyclerView.setAdapter(adapter);
                } else {
                    showError("Failed to load products");
                }
            }

            @Override
            public void onFailure(Call<List<Product>> call, Throwable t) {
                swipeRefreshLayout.setRefreshing(false);
                showError("Network error: " + t.getMessage());
            }
        });
    }

    // Add to MainActivity.java
    private void updateCartBadge() {
        new Thread(() -> {
            int cartItemCount = database.cartDao().getAllCartItems().size();
            runOnUiThread(() -> {
                // Simple badge implementation (you can use a proper badge library)
                if (cartItemCount > 0) {
                    // For now, just change the FAB color to indicate items in cart
                    fabCart.setBackgroundTintList(getColorStateList(android.R.color.holo_red_light));
                } else {
                    fabCart.setBackgroundTintList(getColorStateList(com.google.android.material.R.color.design_default_color_primary));
                }
            });
        }).start();
    }

    // Call this in onResume()
    @Override
    protected void onResume() {
        super.onResume();
        updateCartBadge();
    }

    // Loading state methods
    private void showLoading() {
        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
    }

    private void showContent() {
        progressBar.setVisibility(View.GONE);
        recyclerView.setVisibility(View.VISIBLE);
    }

    private void showError(String message) {
        progressBar.setVisibility(View.GONE);
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    // Product click listener methods
    @Override
    public void onProductClick(Product product) {
        // Navigate to product detail activity
        Intent intent = new Intent(this, com.example.ecommerce.ProductDetailActivity.class);
        intent.putExtra("product", product);
        startActivity(intent);
    }

    @Override
    public void onAddToCartClick(Product product) {
        // This will be handled by the adapter itself
        // The toast message will show from the adapter
        updateCartBadge(); // Refresh badge after adding to cart
    }
}