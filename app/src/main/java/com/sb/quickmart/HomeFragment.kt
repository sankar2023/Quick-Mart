package com.sb.quickmart

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {
    private lateinit var cartRepository: CartRepository
    //banners
    private lateinit var viewPagerBanners: ViewPager2
    private lateinit var bannerAdapter: BannerAdapter

    private val bannerList = ArrayList<BannerModel>()

    private val sliderHandler = Handler(Looper.getMainLooper())

    private val sliderRunnable = Runnable {
        if (::viewPagerBanners.isInitialized && bannerList.isNotEmpty()) {
            val nextPosition =
                (viewPagerBanners.currentItem + 1) % bannerList.size
            viewPagerBanners.currentItem = nextPosition
        }
    }
    //category
    private lateinit var rvCategories: RecyclerView
    private lateinit var categoryAdapter: CategoryAdapter
    private val categoryList = ArrayList<CategoryModel>()

    //trending
    private lateinit var rvTrending: RecyclerView
    private lateinit var trendingAdapter: ProductAdapter
    private val trendingList = ArrayList<ProductModel>()

    //recommended
    private lateinit var rvRecommended: RecyclerView
    private lateinit var recommendedAdapter: ProductAdapter
    private val recommendedList = ArrayList<ProductModel>()
    private lateinit var cardSearch: MaterialCardView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize views
        viewPagerBanners = view.findViewById(R.id.viewPagerBanners)
        val db = AppDatabase.getDatabase(requireContext())
        cartRepository = CartRepository(db.cartDao())
        cardSearch = view.findViewById(R.id.cardSearch)
        cardSearch.setOnClickListener {
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(
                    R.id.homeFragmentContainer,
                    SearchFragment()
                )
                .addToBackStack(null)
                .commit()
        }
        // Setup banners
        setupBannerData()
        setupBannerSlider()

        // Setup categories
        setupCategories()

        //Setup Trending
        setupTrendingProducts()

        //Setup Recommended
        setupRecommendedProducts()
    }

    /**
     * Create local banner data
     */
    private fun setupBannerData() {
        bannerList.clear()

        bannerList.add(
            BannerModel(
                title = "50% OFF",
                description = "On your first grocery order",
                buttonText = "Shop Now",
                imageRes = R.drawable.ic_logo,
                backgroundColor = "#1E6F46"
            )
        )

        bannerList.add(
            BannerModel(
                title = "Free Delivery",
                description = "On orders above ₹299",
                buttonText = "Order Now",
                imageRes = R.drawable.ic_logo,
                backgroundColor = "#F97316"
            )
        )

        bannerList.add(
            BannerModel(
                title = "Fresh Fruits",
                description = "Delivered in 10 minutes",
                buttonText = "Buy Now",
                imageRes = R.drawable.ic_logo,
                backgroundColor = "#8B5CF6"
            )
        )

        bannerList.add(
            BannerModel(
                title = "Flat ₹100 OFF",
                description = "Use code QUICK100",
                buttonText = "Apply Now",
                imageRes = R.drawable.ic_logo,
                backgroundColor = "#DC2626"
            )
        )
    }

    /**
     * Setup ViewPager2 and auto-scroll
     */
    private fun setupBannerSlider() {
        bannerAdapter = BannerAdapter(bannerList)
        viewPagerBanners.adapter = bannerAdapter

        // Keep adjacent pages in memory
        viewPagerBanners.offscreenPageLimit = 3

        // Allow pages to draw outside bounds
        viewPagerBanners.clipToPadding = false
        viewPagerBanners.clipChildren = false
        viewPagerBanners.getChildAt(0).overScrollMode = View.OVER_SCROLL_NEVER

        // Show full current banner with a small peek of the next one
        val sidePadding = resources.getDimensionPixelSize(R.dimen.banner_side_padding)
        viewPagerBanners.setPadding(sidePadding, 0, sidePadding, 0)

        // Smooth transformer with small scaling effect
        viewPagerBanners.setPageTransformer { page, position ->
            val absPosition = kotlin.math.abs(position)

            // Slight shrink for side pages
            val scale = 0.95f + (1 - absPosition) * 0.05f
            page.scaleY = scale

            // Slight fade for side pages
            page.alpha = 0.75f + (1 - absPosition) * 0.25f
        }

        // Auto-scroll every 3 seconds
        viewPagerBanners.registerOnPageChangeCallback(
            object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    super.onPageSelected(position)
                    sliderHandler.removeCallbacks(sliderRunnable)
                    sliderHandler.postDelayed(sliderRunnable, 3000)
                }
            }
        )
    }

    //category
    private fun setupCategories() {
        rvCategories = requireView().findViewById(R.id.rvCategories)

        categoryList.clear()

        categoryList.add(CategoryModel("Fruits", R.drawable.ic_logo, CategoryType.FRUITS))
        categoryList.add(CategoryModel("Vegetables", R.drawable.ic_logo, CategoryType.VEGETABLES))
        categoryList.add(CategoryModel("Dairy", R.drawable.milk, CategoryType.DAIRY))
        categoryList.add(CategoryModel("Snacks", R.drawable.snack, CategoryType.SNACKS))
        categoryList.add(CategoryModel("Beverages", R.drawable.lemon_tea, CategoryType.BEVERAGES))
        categoryList.add(CategoryModel("Bakery", R.drawable.milk, CategoryType.BAKERY))
        categoryList.add(CategoryModel("Personal Care", R.drawable.ic_logo, CategoryType.PERSONAL_CARE))
        categoryList.add(CategoryModel("Household", R.drawable.milk, CategoryType.HOUSEHOLD))

        categoryAdapter = CategoryAdapter(categoryList) { category ->
            val fragment = CategoryProductsFragment.newInstance(
                category.categoryKey,
                category.name
            )

            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.homeFragmentContainer, fragment)
                .addToBackStack(null)
                .commit()
        }

        rvCategories.layoutManager = LinearLayoutManager(
            requireContext(),
            LinearLayoutManager.HORIZONTAL,
            false
        )

        rvCategories.adapter = categoryAdapter
        rvCategories.setHasFixedSize(true)
        rvCategories.isNestedScrollingEnabled = false
    }

    //trending
    private fun setupTrendingProducts() {
        rvTrending = requireView().findViewById(R.id.rvTrending)

        // Clear old data
        trendingList.clear()

        // Load local trending products
        trendingList.addAll(
            ProductRepository.getTrendingProducts()
        )

        // Setup adapter
        trendingAdapter = ProductAdapter(
            productList = trendingList,

            // Product click
            onProductClick = {
                // Open product details page
                // Example:
                // val fragment = ProductDetailsFragment.newInstance(product.itemId)
                // requireActivity().supportFragmentManager.beginTransaction()
                //     .replace(R.id.homeFragmentContainer, fragment)
                //     .addToBackStack(null)
                //     .commit()
            },

            // ADD button click
            onAddClick = { product ->
                addProductToCart(product)
            },

            // Plus button click
            onIncreaseClick = { product ->
                increaseProductQuantity(product)
            },

            // Minus button click
            onDecreaseClick = { product ->
                decreaseProductQuantity(product)
            },

            // Wishlist click
            onWishlistClick = { product ->
                // TODO: Add to wishlist
            }
        )

        // Horizontal RecyclerView
        rvTrending.layoutManager = LinearLayoutManager(
            requireContext(),
            LinearLayoutManager.HORIZONTAL,
            false
        )

        rvTrending.adapter = trendingAdapter
        rvTrending.setHasFixedSize(true)
        rvTrending.isNestedScrollingEnabled = false
    }

    private fun setupRecommendedProducts() {
        rvRecommended = requireView().findViewById(R.id.rvRecommended)

        // Clear old data
        recommendedList.clear()

        // Load local recommended products
        recommendedList.addAll(
            ProductRepository.getRecommendedProducts()
        )

        // Setup adapter
        recommendedAdapter = ProductAdapter(
            productList = recommendedList,

            // Product click
            onProductClick = { product ->
                // Open product details page
                // Example:
                // val fragment = ProductDetailsFragment.newInstance(product.itemId)
                // requireActivity().supportFragmentManager.beginTransaction()
                //     .replace(R.id.homeFragmentContainer, fragment)
                //     .addToBackStack(null)
                //     .commit()
            },

            // ADD button click
            onAddClick = { product ->
                addProductToCart(product)
            },

            // Plus button click
            onIncreaseClick = { product ->
                increaseProductQuantity(product)
            },

            // Minus button click
            onDecreaseClick = { product ->
                decreaseProductQuantity(product)
            },

            // Wishlist click
            onWishlistClick = { product ->
                // TODO: Add to wishlist
            }
        )

        // Horizontal RecyclerView
        rvRecommended.layoutManager = LinearLayoutManager(
            requireContext(),
            LinearLayoutManager.HORIZONTAL,
            false
        )

        rvRecommended.adapter = recommendedAdapter
        rvRecommended.setHasFixedSize(true)
        rvRecommended.isNestedScrollingEnabled = false
    }

    //add to cart
    private fun addProductToCart(product: ProductModel) {
        viewLifecycleOwner.lifecycleScope.launch {
            cartRepository.addToCart(
                CartItem(
                    productId = product.itemId,
                    name = product.name,
                    unit = product.quantity,
                    imageRes = product.imageRes,
                    price = product.price,
                    quantity = 1
                )
            )

            updateProductQuantity(product.itemId, 1)
        }
    }

    private fun increaseProductQuantity(product: ProductModel) {
        viewLifecycleOwner.lifecycleScope.launch {
            cartRepository.increaseQuantity(product.itemId)
            updateProductQuantity(product.itemId, product.cartQuantity + 1)
        }
    }

    private fun decreaseProductQuantity(product: ProductModel) {
        viewLifecycleOwner.lifecycleScope.launch {
            val newQty = product.cartQuantity - 1
            cartRepository.decreaseQuantity(product.itemId)
            updateProductQuantity(product.itemId, maxOf(0, newQty))
        }
    }

    private fun updateProductQuantity(
        productId: String,
        quantity: Int
    ) {
        updateListQuantity(trendingList, trendingAdapter, productId, quantity)
        updateListQuantity(recommendedList, recommendedAdapter, productId, quantity)
    }

    private fun updateListQuantity(
        list: MutableList<ProductModel>,
        adapter: ProductAdapter,
        productId: String,
        quantity: Int
    ) {
        val index = list.indexOfFirst { it.itemId == productId }

        if (index != -1) {
            list[index] = list[index].copy(cartQuantity = quantity)
            adapter.notifyItemChanged(index)
        }
    }

    override fun onResume() {
        super.onResume()
        sliderHandler.postDelayed(sliderRunnable, 3000)
    }

    override fun onPause() {
        super.onPause()
        sliderHandler.removeCallbacks(sliderRunnable)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        sliderHandler.removeCallbacks(sliderRunnable)
    }
}