package com.sb.quickmart.room

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.sb.quickmart.CartItem

@Dao
interface CartDao {

    // =========================================================
    // GET ALL CART ITEMS (REAL-TIME OBSERVER)
    // =========================================================
    @Query("SELECT * FROM cart_items ORDER BY name ASC")
    fun getAllCartItems(): LiveData<List<CartItem>>

    // =========================================================
    // GET ALL CART ITEMS ONCE (FOR SUSPEND FUNCTIONS)
    // =========================================================
    @Query("SELECT * FROM cart_items ORDER BY name ASC")
    suspend fun getAllCartItemsOnce(): List<CartItem>

    // =========================================================
    // GET SINGLE CART ITEM
    // =========================================================
    @Query("SELECT * FROM cart_items WHERE productId = :productId LIMIT 1")
    suspend fun getCartItem(productId: String): CartItem?

    // =========================================================
    // INSERT ITEM
    // =========================================================
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCartItem(item: CartItem)

    // =========================================================
    // UPDATE ITEM
    // =========================================================
    @Update
    suspend fun updateCartItem(item: CartItem)

    // =========================================================
    // DELETE SINGLE ITEM
    // =========================================================
    @Query("DELETE FROM cart_items WHERE productId = :productId")
    suspend fun deleteCartItem(productId: String)

    // =========================================================
    // CLEAR COMPLETE CART
    // =========================================================
    @Query("DELETE FROM cart_items")
    suspend fun clearCart()

    // =========================================================
    // TOTAL QUANTITY OF ALL ITEMS
    // =========================================================
    @Query("SELECT COALESCE(SUM(quantity), 0) FROM cart_items")
    fun getTotalItemCount(): LiveData<Int>

    // =========================================================
    // CART SUBTOTAL
    // =========================================================
    @Query("SELECT COALESCE(SUM(price * quantity), 0) FROM cart_items")
    fun getCartTotal(): LiveData<Double>

    // =========================================================
    // TOTAL UNIQUE PRODUCTS
    // =========================================================
    @Query("SELECT COUNT(*) FROM cart_items")
    fun getUniqueProductCount(): LiveData<Int>

    // =========================================================
    // CHECK IF ITEM EXISTS
    // =========================================================
    @Query("SELECT EXISTS(SELECT 1 FROM cart_items WHERE productId = :productId)")
    suspend fun isItemInCart(productId: String): Boolean
}