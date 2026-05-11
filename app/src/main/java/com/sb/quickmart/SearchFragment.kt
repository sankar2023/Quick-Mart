package com.sb.quickmart

import android.content.Context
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
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class SearchFragment : Fragment() {

    // =========================================================
    // Views
    // =========================================================
    private lateinit var btnBack: ImageView
    private lateinit var btnClear: ImageView
    private lateinit var edtSearch: EditText
    private lateinit var tvClearRecent: TextView

    private lateinit var layoutRecentHeader: LinearLayout
    private lateinit var rvRecentSearches: RecyclerView

    private lateinit var tvSuggestionsTitle: TextView
    private lateinit var rvSuggestions: RecyclerView

    private lateinit var layoutEmptyState: LinearLayout

    // =========================================================
    // Adapters
    // =========================================================
    private lateinit var recentAdapter: SearchAdapter
    private lateinit var suggestionAdapter: SearchAdapter

    // =========================================================
    // Data
    // =========================================================
    private val recentSearchList = mutableListOf<SearchItemModel>()
    private val suggestionList = mutableListOf<SearchItemModel>()

    private val prefs by lazy {
        requireContext().getSharedPreferences(
            "search_prefs",
            Context.MODE_PRIVATE
        )
    }

    companion object {
        private const val KEY_RECENT_SEARCHES = "recent_searches"
        private const val MAX_RECENT_SEARCHES = 10
    }

    // =========================================================
    // Lifecycle
    // =========================================================
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_search,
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
        setupRecyclerViews()
        setupClicks()
        setupSearchInput()
        loadRecentSearches()
        updateUiForEmptySearch()
    }

    // =========================================================
    // Initialization
    // =========================================================
    private fun initViews(view: View) {
        btnBack = view.findViewById(R.id.btnBack)
        btnClear = view.findViewById(R.id.btnClear)
        edtSearch = view.findViewById(R.id.edtSearch)
        tvClearRecent = view.findViewById(R.id.tvClearRecent)

        layoutRecentHeader =
            view.findViewById(R.id.layoutRecentHeader)
        rvRecentSearches =
            view.findViewById(R.id.rvRecentSearches)

        tvSuggestionsTitle =
            view.findViewById(R.id.tvSuggestionsTitle)
        rvSuggestions =
            view.findViewById(R.id.rvSuggestions)

        layoutEmptyState =
            view.findViewById(R.id.layoutEmptyState)
    }

    // =========================================================
    // RecyclerViews
    // =========================================================
    private fun setupRecyclerViews() {

        // Recent searches
        recentAdapter = SearchAdapter(
            searchList = recentSearchList,
            isRecentSearch = true,
            onItemClick = { item ->
                performSearch(item.text)
            },
            onRemoveClick = { _, position ->
                recentSearchList.removeAt(position)
                recentAdapter.notifyItemRemoved(position)
                saveRecentSearches()
                updateUiForEmptySearch()
            }
        )

        rvRecentSearches.layoutManager =
            LinearLayoutManager(requireContext())

        rvRecentSearches.adapter = recentAdapter

        // Suggestions
        suggestionAdapter = SearchAdapter(
            searchList = suggestionList,
            isRecentSearch = false,
            onItemClick = { item ->
                performSearch(item.text)
            }
        )

        rvSuggestions.layoutManager =
            LinearLayoutManager(requireContext())

        rvSuggestions.adapter = suggestionAdapter
    }

    // =========================================================
    // Click Listeners
    // =========================================================
    private fun setupClicks() {

        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        btnClear.setOnClickListener {
            edtSearch.setText("")
            updateUiForEmptySearch()
        }

        tvClearRecent.setOnClickListener {
            recentSearchList.clear()
            recentAdapter.notifyDataSetChanged()
            saveRecentSearches()
            updateUiForEmptySearch()
        }
    }

    // =========================================================
    // Search Input
    // =========================================================
    private fun setupSearchInput() {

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

                    if (query.isEmpty()) {
                        updateUiForEmptySearch()
                    } else {
                        loadSuggestions(query)
                    }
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
                val query = edtSearch.text.toString().trim()

                if (query.isNotEmpty()) {
                    performSearch(query)
                }

                true
            } else {
                false
            }
        }
    }

    // =========================================================
    // Suggestions
    // =========================================================
    private fun loadSuggestions(query: String) {

        // Replace this with ProductRepository search
        val allProducts = ProductRepository.getAllProducts()

        val results = allProducts
            .filter {
                it.name.contains(
                    query,
                    ignoreCase = true
                )
            }
            .take(20)
            .map {
                SearchItemModel(it.name)
            }

        suggestionList.clear()
        suggestionList.addAll(results)
        suggestionAdapter.notifyDataSetChanged()

        // Toggle UI
        layoutRecentHeader.visibility = View.GONE
        rvRecentSearches.visibility = View.GONE

        tvSuggestionsTitle.visibility = View.VISIBLE

        if (results.isEmpty()) {
            rvSuggestions.visibility = View.GONE
            layoutEmptyState.visibility = View.VISIBLE
        } else {
            rvSuggestions.visibility = View.VISIBLE
            layoutEmptyState.visibility = View.GONE
        }
    }

    // =========================================================
    // Perform Search
    // =========================================================
    private fun performSearch(query: String) {

        saveRecentSearch(query)

        // Open search results page
        val fragment = SearchResultFragment().apply {
            arguments = Bundle().apply {
                putString("query", query)
            }
        }

        parentFragmentManager.beginTransaction()
            .replace(
                R.id.homeFragmentContainer,
                fragment
            )
            .addToBackStack(null)
            .commit()
    }

    // =========================================================
    // Recent Searches
    // =========================================================
    private fun saveRecentSearch(query: String) {

        // Remove duplicate
        recentSearchList.removeAll {
            it.text.equals(query, ignoreCase = true)
        }

        // Add to top
        recentSearchList.add(
            0,
            SearchItemModel(query)
        )

        // Keep max 10
        while (recentSearchList.size >
            MAX_RECENT_SEARCHES
        ) {
            recentSearchList.removeAt(
                recentSearchList.lastIndex
            )
        }

        saveRecentSearches()
    }

    private fun saveRecentSearches() {
        val searchTexts = recentSearchList
            .map { it.text }
            .toSet()

        prefs.edit()
            .putStringSet(
                KEY_RECENT_SEARCHES,
                searchTexts
            )
            .apply()
    }

    private fun loadRecentSearches() {
        recentSearchList.clear()

        val saved = prefs.getStringSet(
            KEY_RECENT_SEARCHES,
            emptySet()
        ) ?: emptySet()

        // Reverse so latest comes first
        saved.toList()
            .reversed()
            .forEach {
                recentSearchList.add(
                    SearchItemModel(it)
                )
            }

        recentAdapter.notifyDataSetChanged()
    }

    // =========================================================
    // UI State
    // =========================================================
    private fun updateUiForEmptySearch() {

        val hasRecent = recentSearchList.isNotEmpty()

        layoutRecentHeader.visibility =
            if (hasRecent) View.VISIBLE
            else View.GONE

        rvRecentSearches.visibility =
            if (hasRecent) View.VISIBLE
            else View.GONE

        tvSuggestionsTitle.visibility = View.GONE
        rvSuggestions.visibility = View.GONE
        layoutEmptyState.visibility = View.GONE
    }
}