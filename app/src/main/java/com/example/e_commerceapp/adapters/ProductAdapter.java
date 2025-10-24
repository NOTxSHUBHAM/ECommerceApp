package com.example.ecommerce.adapters;

import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.ecommerce.database.AppDatabase;
import com.example.ecommerce.models.CartItem;
import com.example.ecommerce.models.Product;
import com.example.ecommerce.R;

import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {
    private List<Product> productList;
    private Context context;
    private AppDatabase database;
    private OnProductClickListener listener;

    public interface OnProductClickListener {
        void onProductClick(Product product);
        void onAddToCartClick(Product product);
    }

    public ProductAdapter(List<Product> productList, Context context, OnProductClickListener listener) {
        this.productList = productList;
        this.context = context;
        this.database = AppDatabase.getInstance(context);
        this.listener = listener;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = productList.get(position);

        holder.textTitle.setText(product.getTitle());
        holder.textPrice.setText(String.format("$%.2f", product.getPrice()));
        holder.textRating.setText(String.format("★ %.1f (%d)",
                product.getRating().getRate(), product.getRating().getCount()));

        // Load product image using Glide
        Glide.with(context)
                .load(product.getImage())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .into(holder.imageProduct);

        // Product click
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onProductClick(product);
            }
        });

        // Add to cart click
        holder.btnAddToCart.setOnClickListener(v -> {
            addToCart(product);
            if (listener != null) {
                listener.onAddToCartClick(product);
            }
        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    private void addToCart(Product product) {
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

            ((Activity) context).runOnUiThread(() ->
                    Toast.makeText(context, "Added to cart!", Toast.LENGTH_SHORT).show());
        }).start();
    }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView imageProduct;
        TextView textTitle, textPrice, textRating;
        Button btnAddToCart;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            imageProduct = itemView.findViewById(R.id.imageProduct);
            textTitle = itemView.findViewById(R.id.textTitle);
            textPrice = itemView.findViewById(R.id.textPrice);
            textRating = itemView.findViewById(R.id.textRating);
            btnAddToCart = itemView.findViewById(R.id.btnAddToCart);
        }
    }
}