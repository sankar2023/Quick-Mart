package com.sb.quickmart

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cart_items")
data class CartItem(

    // =========================================================
    // PRIMARY KEY
    // =========================================================
    @PrimaryKey
    val productId: String,

    // =========================================================
    // PRODUCT DETAILS
    // =========================================================
    val name: String,
    val description: String = "",
    val unit: String,

    // =========================================================
    // IMAGE
    // =========================================================
    val imageRes: Int,

    // =========================================================
    // PRICING
    // =========================================================
    val price: Double,
    val originalPrice: Double = price,
    val discountPercent: Int = 0,

    // =========================================================
    // QUANTITY
    // =========================================================
    val quantity: Int = 1,

    // =========================================================
    // PRODUCT META
    // =========================================================
    val category: String = "",
    val deliveryTime: String = "10 mins",
    val inStock: Boolean = true
) {

    // =========================================================
    // HELPER FUNCTIONS
    // =========================================================

    /**
     * Total price for this cart item
     * Example: ₹49 × 2 = ₹98
     */
    private fun getTotalPrice(): Double {
        return price * quantity
    }

    /**
     * Formatted total price
     * Example: ₹98
     */
    fun getFormattedTotalPrice(): String {
        return "₹${getTotalPrice().toInt()}"
    }

    /**
     * Formatted single item price
     * Example: ₹49
     */
    fun getFormattedUnitPrice(): String {
        return "₹${price.toInt()}"
    }

    /**
     * Formatted original price
     */
    fun getFormattedOriginalPrice(): String {
        return "₹${originalPrice.toInt()}"
    }

    /**
     * Check whether item has discount
     */
    fun hasDiscount(): Boolean {
        return originalPrice > price
    }

    /**
     * Total savings
     */
    private fun getSavings(): Double {
        return (originalPrice - price) * quantity
    }

    /**
     * Formatted savings
     */
    fun getFormattedSavings(): String {
        return "₹${getSavings().toInt()}"
    }

    /**
     * Display description
     */
    fun getDisplayDescription(): String {
        return description.ifBlank {
            unit
        }
    }

    /**
     * Check if available for purchase
     */
    fun isAvailable(): Boolean {
        return inStock
    }
}