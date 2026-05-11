package com.sb.quickmart


import com.sb.quickmart.room.CartDao

class CartRepository(
    private val cartDao: CartDao
) {

    // =========================================================
    // OBSERVE CART DATA
    // =========================================================

    /**
     * Observe all cart items in real time.
     */
    fun getAllCartItems() = cartDao.getAllCartItems()

    /**
     * Get all cart items once.
     */
    suspend fun getAllCartItemsOnce(): List<CartItem> {
        return cartDao.getAllCartItemsOnce()
    }

    /**
     * Observe total number of items in cart.
     */
    fun getTotalItemCount() = cartDao.getTotalItemCount()

    /**
     * Observe subtotal amount of cart.
     */
    fun getCartTotal() = cartDao.getCartTotal()

    /**
     * Check whether cart is empty.
     */
    suspend fun isCartEmpty(): Boolean {
        return getAllCartItemsOnce().isEmpty()
    }
    // =========================================================
    // ADD TO CART
    // =========================================================

    suspend fun addToCart(item: CartItem) {
        val existingItem =
            cartDao.getCartItem(item.productId)

        if (existingItem == null) {
            cartDao.insertCartItem(item)
        } else {
            cartDao.updateCartItem(
                existingItem.copy(
                    quantity = existingItem.quantity + item.quantity
                )
            )
        }
    }

    // =========================================================
    // QUANTITY OPERATIONS
    // =========================================================

    suspend fun increaseQuantity(productId: String) {
        val existingItem =
            cartDao.getCartItem(productId) ?: return

        cartDao.updateCartItem(
            existingItem.copy(
                quantity = existingItem.quantity + 1
            )
        )
    }

    suspend fun decreaseQuantity(productId: String) {
        val existingItem =
            cartDao.getCartItem(productId) ?: return

        if (existingItem.quantity <= 1) {
            cartDao.deleteCartItem(productId)
        } else {
            cartDao.updateCartItem(
                existingItem.copy(
                    quantity = existingItem.quantity - 1
                )
            )
        }
    }

    /**
     * Set exact quantity.
     * If quantity <= 0, item is removed.
     */
    suspend fun updateQuantity(
        productId: String,
        quantity: Int
    ) {
        val existingItem =
            cartDao.getCartItem(productId) ?: return

        if (quantity <= 0) {
            cartDao.deleteCartItem(productId)
        } else {
            cartDao.updateCartItem(
                existingItem.copy(
                    quantity = quantity
                )
            )
        }
    }

    // =========================================================
    // REMOVE ITEM
    // =========================================================

    suspend fun removeFromCart(productId: String) {
        cartDao.deleteCartItem(productId)
    }

    suspend fun removeItem(productId: String) {
        cartDao.deleteCartItem(productId)
    }

    // =========================================================
    // CART SUMMARY
    // =========================================================

    suspend fun getCartSubtotal(): Double {
        return cartDao.getAllCartItemsOnce()
            .sumOf { it.price * it.quantity }
    }

    suspend fun getCartItemCount(): Int {
        return cartDao.getAllCartItemsOnce()
            .sumOf { it.quantity }
    }

    // =========================================================
    // CLEAR CART
    // =========================================================

    suspend fun clearCart() {
        cartDao.clearCart()
    }
}