package com.sb.quickmart

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView

import kotlinx.coroutines.launch

class CartFragment : Fragment() {

    // =========================================================
    // Views
    // =========================================================
    private lateinit var rvCartItems: RecyclerView
    private lateinit var layoutEmptyCart: LinearLayout
    private lateinit var scrollContent: View

    // Top address section
    private lateinit var cardDeliveryLocation: MaterialCardView
    private lateinit var tvDeliveryAddress: TextView
    // =========================================================
    // Address
    // =========================================================
    private lateinit var addressRepository: AddressRepository
    private var defaultAddress: AddressEntity? = null

    // Coupon section
    private lateinit var etCoupon: EditText
    private lateinit var btnApplyCoupon: MaterialButton

    // Bill summary
    private lateinit var layoutBillHeader: LinearLayout
    private lateinit var layoutBillDetails: LinearLayout
    private lateinit var ivBillArrow: ImageView

    // Bill values
    private lateinit var tvItemCount: TextView
    private lateinit var tvItemTotal: TextView
    private lateinit var tvDeliveryFee: TextView
    private lateinit var tvDiscount: TextView
    private lateinit var tvGrandTotal: TextView

    // Footer
    private lateinit var btnCheckout: MaterialButton

    // =========================================================
    // Data
    // =========================================================
    private lateinit var cartAdapter: CartAdapter
    private val cartList = ArrayList<CartModel>()

    // Room
    private lateinit var cartRepository: CartRepository

    // Billing
    private var deliveryFee = 30.0
    private var discount = 0.0

    // Address
    private var selectedAddress: String? = null

    // Bill collapse state
    private var isBillExpanded = false

    // =========================================================
    // Lifecycle
    // =========================================================
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_cart,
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

        // Initialize Room
        val db = AppDatabase.getDatabase(requireContext())
        cartRepository = CartRepository(db.cartDao())
        addressRepository = AddressRepository(db.addressDao())

        setupRecyclerView()
        setupBillSummary()
        setupAddressSection()
        setupCouponSection()
        setupFooter()

        // Bill collapsed initially
        layoutBillDetails.visibility = View.GONE
        isBillExpanded = false

        // Load cart data
        loadCartItems()
    }

    // =========================================================
    // Initialize Views
    // =========================================================
    private fun initViews(view: View) {
        rvCartItems = view.findViewById(R.id.rvCartItems)
        layoutEmptyCart = view.findViewById(R.id.layoutEmptyCart)
        scrollContent = view.findViewById(R.id.scrollContent)

        cardDeliveryLocation =
            view.findViewById(R.id.cardDeliveryLocation)
        tvDeliveryAddress =
            view.findViewById(R.id.tvDeliveryAddress)

        etCoupon = view.findViewById(R.id.etCoupon)
        btnApplyCoupon =
            view.findViewById(R.id.btnApplyCoupon)

        layoutBillHeader =
            view.findViewById(R.id.layoutBillHeader)
        layoutBillDetails =
            view.findViewById(R.id.layoutBillDetails)
        ivBillArrow =
            view.findViewById(R.id.ivBillArrow)

        tvItemCount = view.findViewById(R.id.tvItemCount)
        tvItemTotal = view.findViewById(R.id.tvItemTotal)
        tvDeliveryFee = view.findViewById(R.id.tvDeliveryFee)
        tvDiscount = view.findViewById(R.id.tvDiscount)
        tvGrandTotal = view.findViewById(R.id.tvGrandTotal)

        btnCheckout = view.findViewById(R.id.btnCheckout)
    }

    // =========================================================
    // RecyclerView
    // =========================================================
    private fun setupRecyclerView() {
        cartAdapter = CartAdapter(
            cartList = cartList,

            onIncreaseClick = { item ->
                increaseQuantity(item)
            },

            onDecreaseClick = { item ->
                decreaseQuantity(item)
            },

            onDeleteClick = { item ->
                removeItem(item)
            },

            onItemClick = {
                // TODO: Open product details if needed
            }
        )

        rvCartItems.layoutManager =
            LinearLayoutManager(requireContext())

        rvCartItems.adapter = cartAdapter
        rvCartItems.setHasFixedSize(true)
        rvCartItems.isNestedScrollingEnabled = false
    }

    // =========================================================
    // Load Cart Items
    // =========================================================
    private fun loadCartItems() {
        viewLifecycleOwner.lifecycleScope.launch {
            val roomItems =
                cartRepository.getAllCartItemsOnce()

            cartList.clear()

            roomItems.forEach { item ->
                cartList.add(
                    CartModel(
                        productId = item.productId,
                        name = item.name,
                        description = item.unit,
                        unit = item.unit,
                        imageRes = item.imageRes,
                        price = item.price,
                        quantity = item.quantity
                    )
                )
            }

            cartAdapter.notifyDataSetChanged()
            updateUI()
        }
    }

    // =========================================================
    // Quantity Operations
    // =========================================================
    private fun increaseQuantity(item: CartModel) {
        viewLifecycleOwner.lifecycleScope.launch {
            cartRepository.increaseQuantity(item.productId)
            loadCartItems()
        }
    }

    private fun decreaseQuantity(item: CartModel) {
        viewLifecycleOwner.lifecycleScope.launch {
            cartRepository.decreaseQuantity(item.productId)
            loadCartItems()
        }
    }

    private fun removeItem(item: CartModel) {
        viewLifecycleOwner.lifecycleScope.launch {
            cartRepository.removeFromCart(item.productId)
            loadCartItems()
        }
    }

    // =========================================================
    // Address Section
    // =========================================================
    private fun setupAddressSection() {
        cardDeliveryLocation.setOnClickListener {
            openAddressFragment()
        }

        loadDefaultAddress()
    }

    private fun loadDefaultAddress() {
        viewLifecycleOwner.lifecycleScope.launch {
            defaultAddress = addressRepository.getDefaultAddress()
            updateAddressUI()
        }
    }

    private fun updateAddressUI() {
        if (defaultAddress == null) {
            tvDeliveryAddress.text = "Add delivery address"
        } else {
            val address = defaultAddress!!

            val addressText = buildString {
                append(address.title)
                append(" • ")
                append(address.addressLine1)

                if (address.addressLine2.isNotEmpty()) {
                    append(", ")
                    append(address.addressLine2)
                }
            }

            tvDeliveryAddress.text = addressText
        }

        updateCheckoutButton()
    }

    // =========================================================
    // Coupon Section
    // =========================================================
    private fun setupCouponSection() {
        btnApplyCoupon.setOnClickListener {
            val code =
                etCoupon.text.toString().trim()
                    .uppercase()

            when (code) {
                "SAVE50" -> discount = 50.0
                "WELCOME100" -> discount = 100.0
                else -> discount = 0.0
            }

            updateBill()
        }
    }

    // =========================================================
    // Bill Summary
    // =========================================================
    private fun setupBillSummary() {
        layoutBillHeader.setOnClickListener {
            isBillExpanded = !isBillExpanded

            layoutBillDetails.visibility =
                if (isBillExpanded)
                    View.VISIBLE
                else
                    View.GONE

            ivBillArrow.rotation =
                if (isBillExpanded) 180f else 0f
        }
    }

    // =========================================================
    // Footer
    // =========================================================
    private fun setupFooter() {
        btnCheckout.setOnClickListener {
            if (defaultAddress == null) {
                openAddressFragment()
            } else {
                openPaymentFragment()
            }
        }

        updateCheckoutButton()
    }

    private fun updateCheckoutButton() {
        if (defaultAddress == null) {
            btnCheckout.text = "Add Address"
        } else {
            btnCheckout.text = "Place Order"
        }
    }

    private fun openAddressFragment() {
        parentFragmentManager.beginTransaction()
            .replace(
                R.id.homeFragmentContainer,
                AddressFragment()
            )
            .addToBackStack(null)
            .commit()
    }

    private fun openPaymentFragment() {
        parentFragmentManager.beginTransaction()
            .replace(
                R.id.homeFragmentContainer,
                PaymentFragment()
            )
            .addToBackStack(null)
            .commit()
    }

    // =========================================================
    // Update UI
    // =========================================================
    private fun updateUI() {
        val isEmpty = cartList.isEmpty()

        layoutEmptyCart.visibility =
            if (isEmpty) View.VISIBLE else View.GONE

        scrollContent.visibility =
            if (isEmpty) View.GONE else View.VISIBLE

        btnCheckout.visibility =
            if (isEmpty) View.GONE else View.VISIBLE

        if (!isEmpty) {
            updateBill()
        }
    }
    override fun onResume() {
        super.onResume()
        loadDefaultAddress()
    }
    // =========================================================
    // Billing Calculation
    // =========================================================
    private fun updateBill() {
        val itemCount = cartList.sumOf { it.quantity }

        val subtotal =
            cartList.sumOf {
                it.price * it.quantity
            }

        val finalDeliveryFee =
            if (subtotal >= 499) 0.0 else deliveryFee

        val grandTotal =
            subtotal + finalDeliveryFee - discount

        // Item count
        tvItemCount.text =
            "$itemCount item${if (itemCount > 1) "s" else ""}"

        // Bill values
        tvItemTotal.text =
            "₹${subtotal.toInt()}"

        tvDeliveryFee.text =
            if (finalDeliveryFee == 0.0)
                "FREE"
            else
                "₹${finalDeliveryFee.toInt()}"

        tvDiscount.text =
            "-₹${discount.toInt()}"

        tvGrandTotal.text =
            "₹${maxOf(0.0, grandTotal).toInt()}"
    }
}