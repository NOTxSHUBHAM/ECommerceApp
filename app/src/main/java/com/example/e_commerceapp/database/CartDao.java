package com.example.ecommerce.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.ecommerce.models.CartItem;
import java.util.List;

@Dao
public interface CartDao {
    @Insert
    void insert(CartItem cartItem);

    @Update
    void update(CartItem cartItem);

    @Delete
    void delete(CartItem cartItem);

    @Query("SELECT * FROM cart_items")
    List<CartItem> getAllCartItems();

    @Query("SELECT * FROM cart_items WHERE productId = :productId")
    CartItem getCartItemByProductId(int productId);

    @Query("DELETE FROM cart_items")
    void clearCart();

    @Query("SELECT SUM(price * quantity) FROM cart_items")
    double getTotalPrice();
}