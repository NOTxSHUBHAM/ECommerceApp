package com.example.ecommerce.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecommerce.database.AppDatabase;
import com.example.ecommerce.interfaces.CartUpdateListener;
import com.example.ecommerce.models.CartItem;
import com.example.ecommerce.R;

import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {
    private List<CartItem> cartItems;
    private Context context;
    private AppDatabase database;
    private CartUpdateListener cartUpdateListener;

    public CartAdapter(List<CartItem> cartItems, Context context, CartUpdateListener listener) {
        this.cartItems = cartItems;
        this.context = context;
        this.database = AppDatabase.getInstance(context);
        this.cartUpdateListener = listener;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItem cartItem = cartItems.get(position);

        holder.textTitle.setText(cartItem.getTitle());
        holder.textPrice.setText(String.format("$%.2f", cartItem.getPrice()));
        holder.textQuantity.setText(String.valueOf(cartItem.getQuantity()));
        holder.textSubtotal.setText(String.format("$%.2f",
                cartItem.getPrice() * cartItem.getQuantity()));

        holder.btnIncrease.setOnClickListener(v -> updateQuantity(cartItem, 1));
        holder.btnDecrease.setOnClickListener(v -> updateQuantity(cartItem, -1));
        holder.btnRemove.setOnClickListener(v -> removeItem(cartItem));
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    private void updateQuantity(CartItem cartItem, int change) {
        new Thread(() -> {
            int newQuantity = cartItem.getQuantity() + change;
            if (newQuantity > 0) {
                cartItem.setQuantity(newQuantity);
                database.cartDao().update(cartItem);
                if (cartUpdateListener != null) {
                    cartUpdateListener.onCartUpdated();
                }
            } else {
                removeItem(cartItem);
            }
        }).start();
    }

    private void removeItem(CartItem cartItem) {
        new Thread(() -> {
            database.cartDao().delete(cartItem);
            if (cartUpdateListener != null) {
                cartUpdateListener.onCartUpdated();
            }
        }).start();
    }

    public static class CartViewHolder extends RecyclerView.ViewHolder {
        TextView textTitle, textPrice, textQuantity, textSubtotal;
        Button btnIncrease, btnDecrease, btnRemove;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            textTitle = itemView.findViewById(R.id.textTitle);
            textPrice = itemView.findViewById(R.id.textPrice);
            textQuantity = itemView.findViewById(R.id.textQuantity);
            textSubtotal = itemView.findViewById(R.id.textSubtotal);
            btnIncrease = itemView.findViewById(R.id.btnIncrease);
            btnDecrease = itemView.findViewById(R.id.btnDecrease);
            btnRemove = itemView.findViewById(R.id.btnRemove);
        }
    }
}