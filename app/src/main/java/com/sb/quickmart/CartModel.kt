package com.sb.quickmart

data class CartModel(
    val productId: String,
    val name: String,
    val description: String,
    val unit: String,
    val imageRes: Int,
    val price: Double,
    val quantity: Int
) {
    fun getFormattedPrice(): String {
        return "₹${(price * quantity).toInt()}"
    }

    fun getSingleItemPrice(): String {
        return "₹${price.toInt()}"
    }

    fun getDisplayDescription(): String {
        return if (description.isNotBlank()) {
            description
        } else {
            unit
        }
    }
}