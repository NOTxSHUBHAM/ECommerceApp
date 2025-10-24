package com.example.ecommerce;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecommerce.adapters.CartAdapter;
import com.example.ecommerce.database.AppDatabase;
import com.example.ecommerce.interfaces.CartUpdateListener;
import com.example.ecommerce.models.CartItem;

import java.util.ArrayList;
import java.util.List;

public class CartActivity extends AppCompatActivity implements CartUpdateListener {
    private RecyclerView recyclerView;
    private CartAdapter adapter;
    private List<CartItem> cartItems;
    private AppDatabase database;
    private TextView textTotal, textEmpty;
    private Button btnCheckout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        initializeViews();
        setupRecyclerView();
        loadCartItems();
    }

    private void initializeViews() {
        recyclerView = findViewById(R.id.recyclerViewCart);
        textTotal = findViewById(R.id.textTotal);
        textEmpty = findViewById(R.id.textEmpty);
        btnCheckout = findViewById(R.id.btnCheckout);

        database = AppDatabase.getInstance(this);

        btnCheckout.setOnClickListener(v -> checkout());

        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        cartItems = new ArrayList<>();
        adapter = new CartAdapter(cartItems, this, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void loadCartItems() {
        new Thread(() -> {
            List<CartItem> items = database.cartDao().getAllCartItems();
            double total = database.cartDao().getTotalPrice();

            runOnUiThread(() -> {
                cartItems.clear();
                cartItems.addAll(items);
                adapter.notifyDataSetChanged();

                textTotal.setText(String.format("Total: $%.2f", total));

                if (items.isEmpty()) {
                    textEmpty.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                    btnCheckout.setEnabled(false);
                } else {
                    textEmpty.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);
                    btnCheckout.setEnabled(true);
                }
            });
        }).start();
    }

    private void checkout() {
        new Thread(() -> {
            database.cartDao().clearCart();
            runOnUiThread(() -> {
                Toast.makeText(this, "Order placed successfully!", Toast.LENGTH_SHORT).show();
                loadCartItems();
            });
        }).start();
    }

    @Override
    public void onCartUpdated() {
        loadCartItems();
    }
}