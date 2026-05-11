package com.sb.quickmart

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip
import kotlinx.coroutines.launch

class CategoryProductsFragment : Fragment() {

    companion object {
        private const val ARG_CATEGORY_KEY = "category_key"
        private const val ARG_CATEGORY_NAME = "category_name"

        private const val FILTER_ALL = "all"
        private const val FILTER_POPULAR = "popular"
        private const val FILTER_TRENDING = "trending"
        private const val FILTER_PRICE_LOW = "price_low"
        private const val FILTER_PRICE_HIGH = "price_high"

        fun newInstance(
            categoryKey: String,
            categoryName: String
        ): CategoryProductsFragment {
            val fragment = CategoryProductsFragment()
            val bundle = Bundle().apply {
                putString(ARG_CATEGORY_KEY, categoryKey)
                putString(ARG_CATEGORY_NAME, categoryName)
            }
            fragment.arguments = bundle
            return fragment
        }
    }

    // ================= VIEWS =================
    private lateinit var tvTitle: TextView
    private lateinit var etSearch: EditText
    private lateinit var rvProducts: RecyclerView
    private lateinit var btnBack: MaterialCardView
    private lateinit var ivClearSearch: ImageView

    // Filter Chips
    private lateinit var chipAll: Chip
    private lateinit var chipPopular: Chip
    private lateinit var chipTrending: Chip
    private lateinit var chipPriceLow: Chip
    private lateinit var chipPriceHigh: Chip

    // ================= ROOM =================
    private lateinit var cartRepository: CartRepository

    // ================= DATA =================
    private lateinit var productAdapter: ProductAdapter
    private val originalList = ArrayList<ProductModel>()
    private val filteredList = ArrayList<ProductModel>()

    private var currentFilter = FILTER_ALL
    private var currentSearchQuery = ""

    // ================= LIFECYCLE =================
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_category_products,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val categoryKey =
            arguments?.getString(ARG_CATEGORY_KEY) ?: ""

        val categoryName =
            arguments?.getString(ARG_CATEGORY_NAME) ?: "Products"

        // Initialize views
        initViews(view)

        // Initialize Room
        val db = AppDatabase.getDatabase(requireContext())
        cartRepository = CartRepository(db.cartDao())

        // Set UI
        tvTitle.text = categoryName
        etSearch.hint = "Search in $categoryName"

        // Load products for selected category
        originalList.clear()
        originalList.addAll(
            ProductRepository.getProductsByCategory(categoryKey)
        )

        // Setup
        setupRecyclerView()
        setupBackButton()
        setupSearch()
        setupFilters()

        // Initial load
        applyFilters()
    }

    // ================= INIT VIEWS =================
    private fun initViews(view: View) {
        tvTitle = view.findViewById(R.id.tvTitle)
        etSearch = view.findViewById(R.id.etSearch)
        ivClearSearch = view.findViewById(R.id.ivClearSearch)
        rvProducts = view.findViewById(R.id.rvProducts)
        btnBack = view.findViewById(R.id.btnBack)

        chipAll = view.findViewById(R.id.chipAll)
        chipPopular = view.findViewById(R.id.chipPopular)
        chipTrending = view.findViewById(R.id.chipTrending)
        chipPriceLow = view.findViewById(R.id.chipPriceLow)
        chipPriceHigh = view.findViewById(R.id.chipPriceHigh)
    }

    // ================= RECYCLER VIEW =================
    private fun setupRecyclerView() {
        productAdapter = ProductAdapter(
            productList = filteredList,

            onProductClick = {
                // TODO: Open product details
            },

            onAddClick = { product ->
                addProductToCart(product)
            },

            onIncreaseClick = { product ->
                increaseProductQuantity(product)
            },

            onDecreaseClick = { product ->
                decreaseProductQuantity(product)
            },

            onWishlistClick = {
                // TODO: Add to wishlist
            }
        )

        rvProducts.layoutManager =
            GridLayoutManager(requireContext(), 2)

        rvProducts.adapter = productAdapter
        rvProducts.setHasFixedSize(true)
        rvProducts.isNestedScrollingEnabled = false
    }

    // ================= BACK BUTTON =================
    private fun setupBackButton() {
        btnBack.setOnClickListener {
            requireActivity()
                .supportFragmentManager
                .popBackStack()
        }
    }

    // ================= SEARCH =================
    private fun setupSearch() {

        ivClearSearch.setOnClickListener {
            etSearch.text?.clear()
        }

        etSearch.addTextChangedListener(object : TextWatcher {

            override fun afterTextChanged(s: Editable?) {
                currentSearchQuery =
                    s?.toString()?.trim() ?: ""

                ivClearSearch.visibility =
                    if (currentSearchQuery.isNotEmpty())
                        View.VISIBLE
                    else
                        View.GONE

                applyFilters()
            }

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {
            }

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
            }
        })
    }

    // ================= FILTERS =================
    private fun setupFilters() {
        chipAll.setOnClickListener {
            selectFilter(FILTER_ALL)
        }

        chipPopular.setOnClickListener {
            selectFilter(FILTER_POPULAR)
        }

        chipTrending.setOnClickListener {
            selectFilter(FILTER_TRENDING)
        }

        chipPriceLow.setOnClickListener {
            selectFilter(FILTER_PRICE_LOW)
        }

        chipPriceHigh.setOnClickListener {
            selectFilter(FILTER_PRICE_HIGH)
        }
    }

    private fun selectFilter(filter: String) {
        currentFilter = filter

        chipAll.isChecked = filter == FILTER_ALL
        chipPopular.isChecked = filter == FILTER_POPULAR
        chipTrending.isChecked = filter == FILTER_TRENDING
        chipPriceLow.isChecked = filter == FILTER_PRICE_LOW
        chipPriceHigh.isChecked = filter == FILTER_PRICE_HIGH

        applyFilters()
    }

    // ================= APPLY SEARCH + FILTER =================
    private fun applyFilters() {
        var result = originalList.toList()

        // Search
        if (currentSearchQuery.isNotEmpty()) {
            result = result.filter { product ->
                product.name.contains(
                    currentSearchQuery,
                    ignoreCase = true
                ) ||
                        product.description.contains(
                            currentSearchQuery,
                            ignoreCase = true
                        ) ||
                        product.tags.any {
                            it.contains(
                                currentSearchQuery,
                                ignoreCase = true
                            )
                        }
            }
        }

        // Filter
        result = when (currentFilter) {

            FILTER_POPULAR ->
                result.filter { it.isPopular }

            FILTER_TRENDING ->
                result.filter { it.isTrending }

            FILTER_PRICE_LOW ->
                result.sortedBy { it.price }

            FILTER_PRICE_HIGH ->
                result.sortedByDescending { it.price }

            else ->
                result
        }

        // Update list
        filteredList.clear()
        filteredList.addAll(result)
        productAdapter.notifyDataSetChanged()
    }

    // ================= CART FUNCTIONS =================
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

            updateProductQuantity(
                product.itemId,
                1
            )
        }
    }

    private fun increaseProductQuantity(product: ProductModel) {
        viewLifecycleOwner.lifecycleScope.launch {
            cartRepository.increaseQuantity(product.itemId)

            updateProductQuantity(
                product.itemId,
                product.cartQuantity + 1
            )
        }
    }

    private fun decreaseProductQuantity(product: ProductModel) {
        viewLifecycleOwner.lifecycleScope.launch {
            val newQuantity = product.cartQuantity - 1

            cartRepository.decreaseQuantity(product.itemId)

            updateProductQuantity(
                product.itemId,
                maxOf(0, newQuantity)
            )
        }
    }

    private fun updateProductQuantity(
        productId: String,
        quantity: Int
    ) {
        // Update original list
        val originalIndex =
            originalList.indexOfFirst {
                it.itemId == productId
            }

        if (originalIndex != -1) {
            originalList[originalIndex] =
                originalList[originalIndex].copy(
                    cartQuantity = quantity
                )
        }

        // Update filtered list
        val filteredIndex =
            filteredList.indexOfFirst {
                it.itemId == productId
            }

        if (filteredIndex != -1) {
            filteredList[filteredIndex] =
                filteredList[filteredIndex].copy(
                    cartQuantity = quantity
                )

            productAdapter.notifyItemChanged(
                filteredIndex
            )
        }
    }
}