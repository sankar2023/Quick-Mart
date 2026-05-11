package com.sb.quickmart

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class OrderSuccessFragment : Fragment() {

    // =========================================================
    // Views
    // =========================================================
    private lateinit var btnBack: ImageView
    private lateinit var tvEta: TextView

    // =========================================================
    // Repository
    // =========================================================
    private lateinit var orderRepository: OrderRepository

    // =========================================================
    // Data
    // =========================================================
    private var orderId: String? = null
    private var currentOrder: OrderEntity? = null

    // =========================================================
    // Lifecycle
    // =========================================================
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        orderId = arguments?.getString("order_id")
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_order_success,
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
        initRepository()
        setupClicks()
        loadOrder()
    }

    // =========================================================
    // Initialization
    // =========================================================
    private fun initViews(view: View) {
        btnBack = view.findViewById(R.id.btnBack)
        tvEta = view.findViewById(R.id.tvEta)
    }

    private fun initRepository() {
        val db = AppDatabase.getDatabase(requireContext())
        orderRepository = OrderRepository(db.orderDao())
    }

    private fun setupClicks() {
        btnBack.setOnClickListener {
            openHomeFragment()
        }

        // Handle device back button
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : androidx.activity.OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    openHomeFragment()
                }
            }
        )
    }

    private fun openHomeFragment() {
        parentFragmentManager.beginTransaction()
            .replace(
                R.id.homeFragmentContainer,
                HomeFragment()
            )
            .commit()

        // Update bottom navigation selected item
        activity?.findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(
            R.id.bottomNavigation
        )?.selectedItemId = R.id.nav_home
    }

    // =========================================================
    // Load Order Details
    // =========================================================
    private fun loadOrder() {
        viewLifecycleOwner.lifecycleScope.launch {

            currentOrder = if (orderId != null) {
                orderRepository.getOrderById(orderId!!)
            } else {
                // Load latest order if no ID passed
                orderRepository.getAllOrdersOnce().firstOrNull()
            }

            currentOrder?.let { order ->

                // Status subtitle
                tvEta.text = when (order.orderStatus) {
                    "Placed" ->
                        "Waiting for confirmation from the store"

                    "Confirmed" ->
                        "Your order has been confirmed"

                    "Preparing" ->
                        "The store is preparing your order"

                    "Out for Delivery" ->
                        "Your order is on the way"

                    "Delivered" ->
                        "Order delivered successfully"

                    "Cancelled" ->
                        "This order was cancelled"

                    else ->
                        "Estimated delivery in 20-30 mins"
                }
            }
        }
    }
}