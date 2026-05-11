package com.sb.quickmart

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class OrderHistoryFragment : Fragment() {

    // =========================================================
    // Views
    // =========================================================
    private lateinit var btnBack: ImageView
    private lateinit var recyclerOrders: RecyclerView
    private lateinit var layoutEmptyOrders: LinearLayout

    // =========================================================
    // Data
    // =========================================================
    private lateinit var orderRepository: OrderRepository
    private lateinit var orderAdapter: OrderHistoryAdapter

    private val orderList = mutableListOf<OrderWithItems>()

    // =========================================================
    // Lifecycle
    // =========================================================
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_order_history,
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
        setupRecyclerView()
        setupClicks()
        observeOrders()
    }

    // =========================================================
    // Initialization
    // =========================================================
    private fun initViews(view: View) {
        btnBack = view.findViewById(R.id.btnBack)
        recyclerOrders = view.findViewById(R.id.recyclerOrders)
        layoutEmptyOrders =
            view.findViewById(R.id.layoutEmptyOrders)
    }

    private fun initRepository() {
        val db = AppDatabase.getDatabase(requireContext())
        orderRepository = OrderRepository(db.orderDao())
    }

    private fun setupRecyclerView() {
        orderAdapter = OrderHistoryAdapter(
            orderList = orderList,
            onTrackClick = { order ->
                openOrderTracking(order.orderId)
            }
        )

        recyclerOrders.layoutManager =
            LinearLayoutManager(requireContext())

        recyclerOrders.adapter = orderAdapter
        recyclerOrders.setHasFixedSize(true)
    }

    private fun setupClicks() {
        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }

    // =========================================================
    // Observe Orders
    // =========================================================
    private fun observeOrders() {
        orderRepository.getOrdersWithItems()
            .observe(viewLifecycleOwner, Observer { orders ->

                orderList.clear()
                orderList.addAll(orders)

                orderAdapter.notifyDataSetChanged()

                updateEmptyState()
            })
    }

    // =========================================================
    // Empty State
    // =========================================================
    private fun updateEmptyState() {
        if (orderList.isEmpty()) {
            layoutEmptyOrders.visibility = View.VISIBLE
            recyclerOrders.visibility = View.GONE
        } else {
            layoutEmptyOrders.visibility = View.GONE
            recyclerOrders.visibility = View.VISIBLE
        }
    }

    // =========================================================
    // Navigation
    // =========================================================
    private fun openOrderTracking(orderId: String) {
        val fragment = OrderSuccessFragment().apply {
            arguments = Bundle().apply {
                putString("order_id", orderId)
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
}