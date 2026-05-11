package com.sb.quickmart

object ProductRepository {

    /**
     * Master product list.
     * Add, update, or delete products here.
     */
    private val products = listOf(

        ProductModel(
            itemId = "P001",
            name = "Fresh Apples",
            quantity = "1 kg",
            description = "Sweet and crispy premium apples.",
            imageRes = R.drawable.streetfood,
            price = 149.0,
            originalPrice = 199.0,
            discountPercent = 25,
            category = CategoryType.FRUITS,
            isTrending = true,
            isRecommended = true,
            tags = listOf("apple", "fruit", "fresh")
        ),

        ProductModel(
            itemId = "P002",
            name = "Banana",
            quantity = "1 dozen",
            description = "Naturally ripened bananas.",
            imageRes = R.drawable.streetfood,
            price = 60.0,
            category = CategoryType.FRUITS,
            isTrending = true,
            tags = listOf("banana", "fruit")
        ),

        ProductModel(
            itemId = "P003",
            name = "Tomato",
            quantity = "1 kg",
            description = "Fresh red tomatoes.",
            imageRes = R.drawable.streetfood,
            price = 40.0,
            category = CategoryType.VEGETABLES,
            isTrending = true,
            isRecommended = true,
            tags = listOf("tomato", "vegetable")
        ),

        ProductModel(
            itemId = "P004",
            name = "Whole Milk",
            quantity = "1 L",
            description = "Farm fresh whole milk.",
            imageRes = R.drawable.streetfood,
            price = 65.0,
            category = CategoryType.DAIRY,
            isRecommended = true,
            tags = listOf("milk", "dairy")
        ),

        ProductModel(
            itemId = "P005",
            name = "Potato Chips",
            quantity = "200 g",
            description = "Crispy salted chips.",
            imageRes = R.drawable.streetfood,
            price = 30.0,
            category = CategoryType.SNACKS,
            tags = listOf("chips", "snacks")
        ),

        ProductModel(
            itemId = "P006",
            name = "Orange Juice",
            quantity = "1 L",
            description = "Fresh orange juice.",
            imageRes = R.drawable.streetfood,
            price = 120.0,
            category = CategoryType.BEVERAGES,
            isTrending = true,
            tags = listOf("juice", "beverage")
        ),

        ProductModel(
            itemId = "P007",
            name = "Brown Bread",
            quantity = "400 g",
            description = "Healthy whole wheat bread.",
            imageRes = R.drawable.streetfood,
            price = 45.0,
            category = CategoryType.BAKERY,
            isRecommended = true,
            tags = listOf("bread", "bakery")
        ),

        ProductModel(
            itemId = "P008",
            name = "Shampoo",
            quantity = "180 ml",
            description = "Herbal hair shampoo.",
            imageRes = R.drawable.streetfood,
            price = 199.0,
            category = CategoryType.PERSONAL_CARE,
            tags = listOf("shampoo", "personal care")
        ),

        ProductModel(
            itemId = "P009",
            name = "Dish Wash Gel",
            quantity = "500 ml",
            description = "Removes grease effectively.",
            imageRes = R.drawable.streetfood,
            price = 89.0,
            category = CategoryType.HOUSEHOLD,
            tags = listOf("dish wash", "cleaning")
        )
    )

    /** All products */
    fun getAllProducts(): List<ProductModel> = products

    /** Trending products */
    fun getTrendingProducts(): List<ProductModel> =
        products.filter { it.isTrending && it.inStock }

    /** Recommended products */
    fun getRecommendedProducts(): List<ProductModel> =
        products.filter { it.isRecommended && it.inStock }

    /** Products by category */
    fun getProductsByCategory(category: String): List<ProductModel> =
        products.filter {
            it.category == category && it.inStock
        }

    /** Search products */
    fun searchProducts(query: String): List<ProductModel> =
        products.filter {
            it.name.contains(query, ignoreCase = true) ||
                    it.tags.any { tag ->
                        tag.contains(query, ignoreCase = true)
                    }
        }

    /** Get single product */
    fun getProductById(itemId: String): ProductModel? =
        products.find { it.itemId == itemId }
}