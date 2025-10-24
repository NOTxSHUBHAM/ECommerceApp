package com.example.ecommerce;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.example.ecommerce.database.AppDatabase;
import com.example.ecommerce.models.CartItem;
import com.example.ecommerce.models.Product;
import com.example.ecommerce.R;

public class ProductDetailActivity extends AppCompatActivity {
    private Product product;
    private AppDatabase database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        database = AppDatabase.getInstance(this);
        product = (Product) getIntent().getSerializableExtra("product");

        if (product == null) {
            finish();
            return;
        }

        initializeViews();
    }

    private void initializeViews() {
        ImageView imageProduct = findViewById(R.id.imageProductDetail);
        TextView textTitle = findViewById(R.id.textTitleDetail);
        TextView textPrice = findViewById(R.id.textPriceDetail);
        TextView textDescription = findViewById(R.id.textDescriptionDetail);
        TextView textRating = findViewById(R.id.textRatingDetail);
        TextView textCategory = findViewById(R.id.textCategoryDetail);
        Button btnAddToCart = findViewById(R.id.btnAddToCartDetail);

        // Load product image
        Glide.with(this)
                .load(product.getImage())
                .into(imageProduct);

        textTitle.setText(product.getTitle());
        textPrice.setText(String.format("$%.2f", product.getPrice()));
        textDescription.setText(product.getDescription());
        textRating.setText(String.format("★ %.1f (%d reviews)",
                product.getRating().getRate(), product.getRating().getCount()));
        textCategory.setText(String.format("Category: %s", product.getCategory()));

        btnAddToCart.setOnClickListener(v -> addToCart());
    }

    private void addToCart() {
        new Thread(() -> {
            CartItem existingItem = database.cartDao().getCartItemByProductId(product.getId());

            if (existingItem != null) {
                existingItem.setQuantity(existingItem.getQuantity() + 1);
                database.cartDao().update(existingItem);
            } else {
                CartItem cartItem = new CartItem();
                cartItem.setProductId(product.getId());
                cartItem.setTitle(product.getTitle());
                cartItem.setPrice(product.getPrice());
                cartItem.setImage(product.getImage());
                cartItem.setQuantity(1);
                database.cartDao().insert(cartItem);
            }

            runOnUiThread(() -> {
                Toast.makeText(this, "Added to cart!", Toast.LENGTH_SHORT).show();
            });
        }).start();
    }
}