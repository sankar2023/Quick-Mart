package com.sb.quickmart

data class ProductModel(

    // ================= BASIC INFO =================
    val itemId: String,
    val name: String,
    val quantity: String,          // e.g. "1 kg", "500 ml", "12 pcs"
    val description: String,
    val imageRes: Int,

    // ================= PRICING =================
    val price: Double,
    val originalPrice: Double = price,
    val discountPercent: Int = 0,

    // ================= CATEGORY =================
    val category: String,          // e.g. "fruits", "vegetables", "dairy"

    // ================= INVENTORY =================
    val inStock: Boolean = true,
    val stockCount: Int = 100,

    // ================= FLAGS =================
    val isTrending: Boolean = false,
    val isRecommended: Boolean = false,
    val isPopular: Boolean = false,
    val isFeatured: Boolean = false,
    val isBestSeller: Boolean = false,
    val isNewArrival: Boolean = false,

    // ================= DELIVERY INFO =================
    val deliveryTime: String = "10 mins",

    // ================= RATINGS =================
    val rating: Float = 4.5f,
    val reviewCount: Int = 0,

    // ================= PRODUCT DETAILS =================
    val brand: String = "",
    val unitType: String = "",      // "kg", "ml", "pcs", "pack"
    val weightInGrams: Int = 0,

    // ================= SEARCH TAGS =================
    val tags: List<String> = emptyList(),

    // ================= OFFER INFO =================
    val offerText: String = "",     // e.g. "Buy 1 Get 1 Free"
    val couponCode: String = "",

    // ================= UI HELPERS =================
    val backgroundColor: String = "",
    val badgeText: String = "",     // e.g. "NEW", "HOT", "50% OFF"

    // ================= USER DATA =================
    val isFavorite: Boolean = false,
    val cartQuantity: Int = 0
) {

    /**
     * Whether product is available for purchase.
     */
    fun isAvailable(): Boolean {
        return inStock && stockCount > 0
    }

    /**
     * Whether product has a discount.
     */
    fun hasDiscount(): Boolean {
        return originalPrice > price
    }

    /**
     * Amount saved on this product.
     */
    fun getSavedAmount(): Double {
        return originalPrice - price
    }

    /**
     * Final discount percentage.
     */
    fun getDiscountPercentage(): Int {
        return if (originalPrice > 0) {
            (((originalPrice - price) / originalPrice) * 100).toInt()
        } else {
            discountPercent
        }
    }

    /**
     * Returns formatted price like ₹99.
     */
    fun getFormattedPrice(): String {
        return "₹${price.toInt()}"
    }

    /**
     * Returns formatted original price.
     */
    fun getFormattedOriginalPrice(): String {
        return "₹${originalPrice.toInt()}"
    }

    /**
     * Returns rating text.
     */
    fun getRatingText(): String {
        return String.format("%.1f", rating)
    }
}