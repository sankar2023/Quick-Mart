package com.sb.quickmart

import android.os.Bundle
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.ChipGroup

class SearchResultFragment : Fragment() {

    // =========================================================
    // Views
    // =========================================================
    private lateinit var btnBack: ImageView
    private lateinit var btnClear: ImageView
    private lateinit var edtSearch: EditText
    private lateinit var chipGroupFilters: ChipGroup
    private lateinit var tvResultCount: TextView
    private lateinit var rvSearchResults: RecyclerView
    private lateinit var layoutEmptyState: LinearLayout

    // =========================================================
    // Adapter
    // =========================================================
    private lateinit var productAdapter: ProductAdapter

    // =========================================================
    // Data
    // =========================================================
    private val productList = mutableListOf<ProductModel>()
    private var currentQuery: String = ""

    // =========================================================
    // Lifecycle
    // =========================================================
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        currentQuery = arguments?.getString("query") ?: ""
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_search_result,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        initViews(view)
        setupRecyclerView()
        setupClicks()
        setupSearchBar()
        setupFilters()

        edtSearch.setText(currentQuery)
        searchProducts(currentQuery)
    }

    // =========================================================
    // Initialization
    // =========================================================
    private fun initViews(view: View) {
        btnBack = view.findViewById(R.id.btnBack)
        btnClear = view.findViewById(R.id.btnClear)
        edtSearch = view.findViewById(R.id.edtSearch)
        chipGroupFilters =
            view.findViewById(R.id.chipGroupFilters)
        tvResultCount =
            view.findViewById(R.id.tvResultCount)
        rvSearchResults =
            view.findViewById(R.id.rvSearchResults)
        layoutEmptyState =
            view.findViewById(R.id.layoutEmptyState)
    }

    // =========================================================
    // RecyclerView
    // =========================================================
    private fun setupRecyclerView() {
        productAdapter = ProductAdapter(
            productList = productList,
            onProductClick = { product ->
                // TODO: Open ProductDetailsFragment
            },
            onAddClick = { product ->
                // TODO: Add to cart
            }
        )

        rvSearchResults.layoutManager =
            GridLayoutManager(requireContext(), 2)

        rvSearchResults.adapter = productAdapter
        rvSearchResults.setHasFixedSize(true)
    }

    // =========================================================
    // Clicks
    // =========================================================
    private fun setupClicks() {
        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        btnClear.setOnClickListener {
            edtSearch.setText("")
        }
    }

    // =========================================================
    // Search Bar
    // =========================================================
    private fun setupSearchBar() {

        btnClear.visibility =
            if (currentQuery.isNotEmpty())
                View.VISIBLE
            else
                View.GONE

        edtSearch.addTextChangedListener(
            object : android.text.TextWatcher {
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
                    val query = s.toString().trim()

                    btnClear.visibility =
                        if (query.isNotEmpty())
                            View.VISIBLE
                        else
                            View.GONE
                }

                override fun afterTextChanged(
                    s: android.text.Editable?
                ) {
                }
            }
        )

        edtSearch.setOnEditorActionListener {
                _, actionId, event ->

            val isSearchAction =
                actionId == EditorInfo.IME_ACTION_SEARCH

            val isEnterKey =
                event?.keyCode == KeyEvent.KEYCODE_ENTER &&
                        event.action == KeyEvent.ACTION_DOWN

            if (isSearchAction || isEnterKey) {
                val query = edtSearch.text
                    .toString()
                    .trim()

                if (query.isNotEmpty()) {
                    currentQuery = query
                    searchProducts(query)
                }

                true
            } else {
                false
            }
        }
    }

    // =========================================================
    // Filters
    // =========================================================
    private fun setupFilters() {
        chipGroupFilters.setOnCheckedStateChangeListener {
                _, _ ->
            applyCurrentFilter()
        }
    }

    // =========================================================
    // Search Logic
    // =========================================================
    private fun searchProducts(query: String) {

        val allProducts =
            ProductRepository.getAllProducts()

        val exactMatches = allProducts.filter {
            it.name.equals(
                query,
                ignoreCase = true
            )
        }

        val partialMatches = allProducts.filter {
            it.name.contains(
                query,
                ignoreCase = true
            ) && !exactMatches.contains(it)
        }

        // Find category of first exact/partial match
        val matchedCategory =
            (exactMatches.firstOrNull()
                ?: partialMatches.firstOrNull())
                ?.category

        val relatedProducts = if (matchedCategory != null) {
            allProducts.filter {
                it.category.equals(
                    matchedCategory,
                    ignoreCase = true
                ) &&
                        !exactMatches.contains(it) &&
                        !partialMatches.contains(it)
            }
        } else {
            emptyList()
        }

        val finalResults = mutableListOf<ProductModel>()
        finalResults.addAll(exactMatches)
        finalResults.addAll(partialMatches)
        finalResults.addAll(relatedProducts)

        productList.clear()
        productList.addAll(finalResults)

        applyCurrentFilter()
    }

    // =========================================================
    // Apply Filters
    // =========================================================
    private fun applyCurrentFilter() {

        when (chipGroupFilters.checkedChipId) {

            R.id.chipPriceLow -> {
                productList.sortBy { it.price }
            }

            R.id.chipPriceHigh -> {
                productList.sortByDescending { it.price }
            }

            R.id.chipOffers -> {
                productList.sortByDescending {
                    it.originalPrice > it.price
                }
            }

            else -> {
                // Keep relevance order
            }
        }

        productAdapter.notifyDataSetChanged()
        updateUi()
    }

    // =========================================================
    // UI State
    // =========================================================
    private fun updateUi() {

        val count = productList.size

        tvResultCount.text =
            "$count product${if (count != 1) "s" else ""} found"

        if (count == 0) {
            rvSearchResults.visibility = View.GONE
            layoutEmptyState.visibility = View.VISIBLE
        } else {
            rvSearchResults.visibility = View.VISIBLE
            layoutEmptyState.visibility = View.GONE
        }
    }
}