package com.sb.quickmart

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class MenuBottomSheetFragment : BottomSheetDialogFragment() {

    // =========================================================
    // Views
    // =========================================================
    private lateinit var actionOrders: LinearLayout
    private lateinit var actionAddress: LinearLayout
    private lateinit var actionCart: LinearLayout
    private lateinit var actionProfile: LinearLayout
    private lateinit var actionOffers: LinearLayout
    private lateinit var actionSupport: LinearLayout
    private lateinit var rvQuickCategories: RecyclerView

    // =========================================================
    // Lifecycle
    // =========================================================
    override fun getTheme(): Int {
        return R.style.ThemeOverlay_QuickMart_BottomSheet
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState) as BottomSheetDialog

        dialog.setOnShowListener {
            val bottomSheet = dialog.findViewById<View>(
                com.google.android.material.R.id.design_bottom_sheet
            )

            bottomSheet?.let { sheet ->
                val behavior = BottomSheetBehavior.from(sheet)

                // Open fully expanded
                behavior.state = BottomSheetBehavior.STATE_EXPANDED
                behavior.skipCollapsed = false
                behavior.isDraggable = true

                // Transparent background to show rounded corners
                sheet.setBackgroundResource(android.R.color.transparent)
            }
        }

        return dialog
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_menu_bottom_sheet,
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
        setupQuickActions()
        setupCategories()
    }

    // =========================================================
    // Initialization
    // =========================================================
    private fun initViews(view: View) {
        actionOrders = view.findViewById(R.id.actionOrders)
        actionAddress = view.findViewById(R.id.actionAddress)
        actionCart = view.findViewById(R.id.actionCart)
        actionProfile = view.findViewById(R.id.actionProfile)
        actionOffers = view.findViewById(R.id.actionOffers)
        actionSupport = view.findViewById(R.id.actionSupport)
        rvQuickCategories = view.findViewById(R.id.rvQuickCategories)
    }

    // =========================================================
    // Quick Actions
    // =========================================================
    private fun setupQuickActions() {

        actionOrders.setOnClickListener {
            dismiss()
            openFragment(OrderHistoryFragment())
        }

        actionAddress.setOnClickListener {
            dismiss()
            openFragment(AddressFragment())
        }

        actionCart.setOnClickListener {
            dismiss()
            switchBottomNav(R.id.nav_cart)
        }

        actionProfile.setOnClickListener {
            dismiss()
            switchBottomNav(R.id.nav_profile)
        }

        actionOffers.setOnClickListener {
            dismiss()
            // TODO: Open OffersFragment()
        }

        actionSupport.setOnClickListener {
            dismiss()
            // TODO: Open SupportFragment()
        }
    }

    // =========================================================
    // Categories (same as HomeFragment)
    // =========================================================
    private fun setupCategories() {

        val categoryList = arrayListOf(
            CategoryModel("Fruits", R.drawable.ic_logo, CategoryType.FRUITS),
            CategoryModel("Vegetables", R.drawable.ic_logo, CategoryType.VEGETABLES),
            CategoryModel("Dairy", R.drawable.milk, CategoryType.DAIRY),
            CategoryModel("Snacks", R.drawable.snack, CategoryType.SNACKS),
            CategoryModel("Beverages", R.drawable.lemon_tea, CategoryType.BEVERAGES),
            CategoryModel("Bakery", R.drawable.milk, CategoryType.BAKERY),
            CategoryModel("Personal Care", R.drawable.snack, CategoryType.PERSONAL_CARE),
            CategoryModel("Household", R.drawable.milk, CategoryType.HOUSEHOLD)
        )

        rvQuickCategories.layoutManager =
            androidx.recyclerview.widget.LinearLayoutManager(
                requireContext(),
                androidx.recyclerview.widget.LinearLayoutManager.HORIZONTAL,
                false
            )

        rvQuickCategories.adapter = CategoryAdapter(
            categoryList = categoryList,
            onCategoryClick = { category ->
                dismiss()

                val fragment = CategoryProductsFragment.newInstance(
                    category.categoryKey,
                    category.name
                )

                openFragment(fragment)
            }
        )

        rvQuickCategories.setHasFixedSize(true)
    }

    // =========================================================
    // Navigation Helpers
    // =========================================================
    private fun openFragment(fragment: Fragment) {
        requireActivity().supportFragmentManager.beginTransaction()
            .replace(R.id.homeFragmentContainer, fragment)
            .addToBackStack(null)
            .commit()
    }

    private fun switchBottomNav(menuId: Int) {
        activity?.findViewById<BottomNavigationView>(
            R.id.bottomNavigation
        )?.selectedItemId = menuId
    }
}