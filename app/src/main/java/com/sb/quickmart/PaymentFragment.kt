package com.sb.quickmart

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class PaymentFragment : Fragment() {

    // =========================================================
    // Views
    // =========================================================
    private lateinit var btnBack: ImageView
    private lateinit var ivToggleSummary: ImageView
    private lateinit var footerCard: View

    private lateinit var tvItemCount: TextView
    private lateinit var tvOrderTotal: TextView
    private lateinit var tvFooterTotal: TextView

    private lateinit var layoutOrderDetails: LinearLayout
    private lateinit var radioGroupPayment: RadioGroup
    private lateinit var btnPayNow: MaterialButton

    // =========================================================
    // Repositories
    // =========================================================
    private lateinit var cartRepository: CartRepository
    private lateinit var addressRepository: AddressRepository
    private lateinit var orderRepository: OrderRepository

    // =========================================================
    // Data
    // =========================================================
    private var cartItems: List<CartItem> = emptyList()
    private var selectedAddress: AddressEntity? = null
    private var cartTotal: Double = 0.0
    private var isSummaryExpanded = false

    // =========================================================
    // Lifecycle
    // =========================================================
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_payment,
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
        initRepositories()
        setupClickListeners()

        // Remove default payment selection
        radioGroupPayment.clearCheck()

        // Hide footer initially
        footerCard.visibility = View.GONE

        loadPaymentData()
    }

    // =========================================================
    // Initialization
    // =========================================================
    private fun initViews(view: View) {
        btnBack = view.findViewById(R.id.btnBack)
        ivToggleSummary = view.findViewById(R.id.ivToggleSummary)

        tvItemCount = view.findViewById(R.id.tvItemCount)
        tvOrderTotal = view.findViewById(R.id.tvOrderTotal)
        tvFooterTotal = view.findViewById(R.id.tvFooterTotal)

        layoutOrderDetails =
            view.findViewById(R.id.layoutOrderDetails)

        radioGroupPayment =
            view.findViewById(R.id.radioGroupPayment)

        btnPayNow = view.findViewById(R.id.btnPayNow)

        footerCard = view.findViewById(R.id.footerCard)
    }

    private fun initRepositories() {
        val db = AppDatabase.getDatabase(requireContext())

        cartRepository = CartRepository(db.cartDao())
        addressRepository = AddressRepository(db.addressDao())
        orderRepository = OrderRepository(db.orderDao())
    }

    // =========================================================
    // Setup Clicks
    // =========================================================
    private fun setupClickListeners() {

        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        ivToggleSummary.setOnClickListener {
            toggleOrderSummary()
        }

        radioGroupPayment.setOnCheckedChangeListener { _, checkedId ->
            footerCard.visibility =
                if (checkedId != View.NO_ID) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
        }

        btnPayNow.setOnClickListener {
            placeOrder()
        }
    }

    // =========================================================
    // Load Data
    // =========================================================
    private fun loadPaymentData() {
        viewLifecycleOwner.lifecycleScope.launch {

            cartItems = cartRepository.getAllCartItemsOnce()
            selectedAddress =
                addressRepository.getDefaultAddress()

            cartTotal = cartItems.sumOf {
                it.price * it.quantity
            }

            updateOrderSummary()
            updateOrderDetails()
        }
    }

    // =========================================================
    // UI Updates
    // =========================================================
    private fun updateOrderSummary() {
        val itemCount = cartItems.sumOf { it.quantity }

        tvItemCount.text =
            "$itemCount item${if (itemCount > 1) "s" else ""}"

        val totalText = "₹%.2f".format(cartTotal)

        tvOrderTotal.text = totalText
        tvFooterTotal.text = totalText
    }

    private fun updateOrderDetails() {
        layoutOrderDetails.removeAllViews()

        cartItems.forEach { item ->
            val tv = TextView(requireContext()).apply {
                text = "${item.name} x${item.quantity}  •  ₹${
                    "%.2f".format(item.price * item.quantity)
                }"
                textSize = 14f
                setTextColor(
                    requireContext().getColor(
                        android.R.color.darker_gray
                    )
                )
                setPadding(0, 4, 0, 4)
            }

            layoutOrderDetails.addView(tv)
        }
    }

    private fun toggleOrderSummary() {
        isSummaryExpanded = !isSummaryExpanded

        layoutOrderDetails.visibility =
            if (isSummaryExpanded) View.VISIBLE
            else View.GONE

        ivToggleSummary.rotation =
            if (isSummaryExpanded) 180f else 0f
    }

    // =========================================================
    // Place Order
    // =========================================================
    private fun placeOrder() {

        if (cartItems.isEmpty()) {
            showToast("Cart is empty")
            return
        }

        if (selectedAddress == null) {
            showToast("No delivery address found")
            return
        }

        val paymentMethod = getSelectedPaymentMethod()

        viewLifecycleOwner.lifecycleScope.launch {

            val order = OrderEntity(
                orderId = UUID.randomUUID().toString(),
                orderNumber = generateOrderNumber(),
                customerName = selectedAddress!!.fullName,
                customerPhone = selectedAddress!!.phoneNumber,
                addressTitle = selectedAddress!!.title,
                addressLine1 = selectedAddress!!.addressLine1,
                addressLine2 = selectedAddress!!.addressLine2,
                latitude = selectedAddress!!.latitude,
                longitude = selectedAddress!!.longitude,
                totalAmount = cartTotal,
                itemCount = cartItems.sumOf { it.quantity },
                paymentMethod = paymentMethod,
                orderStatus = "Placed",
                createdAt = System.currentTimeMillis()
            )

            // Save order
            orderRepository.insertOrder(order)

            // Save order items
            cartItems.forEach { cartItem ->
                orderRepository.insertOrderItem(
                    OrderItemEntity(
                        orderId = order.orderId,
                        productId = cartItem.productId,
                        productName = cartItem.name,
                        productUnit = cartItem.unit,
                        productImage = cartItem.imageRes,
                        price = cartItem.price,
                        quantity = cartItem.quantity
                    )
                )
            }

            // Clear cart
            cartRepository.clearCart()

            showToast("Order placed successfully")

            // Open Order History page
            parentFragmentManager.beginTransaction()
                .replace(
                    R.id.homeFragmentContainer,
                    OrderSuccessFragment()
                )
                .commit()
        }
    }

    // =========================================================
    // Helpers
    // =========================================================
    private fun getSelectedPaymentMethod(): String {
        return when (radioGroupPayment.checkedRadioButtonId) {
            R.id.rbWallet -> "Wallet"
            R.id.rbUpi -> "UPI"
            R.id.rbCard -> "Card"
            R.id.rbCod -> "Cash on Delivery"
            else -> "Wallet"
        }
    }

    private fun generateOrderNumber(): String {
        val timestamp = SimpleDateFormat(
            "yyyyMMddHHmmss",
            Locale.getDefault()
        ).format(Date())

        return "QM$timestamp"
    }

    private fun showToast(message: String) {
        Toast.makeText(
            requireContext(),
            message,
            Toast.LENGTH_SHORT
        ).show()
    }
}