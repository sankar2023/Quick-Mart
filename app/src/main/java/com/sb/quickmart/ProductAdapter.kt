package com.sb.quickmart

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sb.quickmart.databinding.ItemProductBinding

class ProductAdapter(
    private val productList: MutableList<ProductModel>,
    private val onProductClick: ((ProductModel) -> Unit)? = null,
    private val onAddClick: ((ProductModel) -> Unit)? = null,
    private val onIncreaseClick: ((ProductModel) -> Unit)? = null,
    private val onDecreaseClick: ((ProductModel) -> Unit)? = null,
    private val onWishlistClick: ((ProductModel) -> Unit)? = null
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    inner class ProductViewHolder(
        val binding: ItemProductBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ProductViewHolder {
        val binding = ItemProductBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ProductViewHolder,
        position: Int
    ) {
        val product = productList[position]

        with(holder.binding) {

            // ===============================
            // BASIC PRODUCT INFO
            // ===============================
            tvProductName.text = product.name
            tvProductUnit.text = product.quantity
            tvPrice.text = product.getFormattedPrice()
            ivProduct.setImageResource(product.imageRes)

            // ===============================
            // ORIGINAL PRICE (STRIKE THROUGH)
            // Show only if product has discount
            // ===============================
            if (product.hasDiscount()) {
                tvOriginalPrice.visibility = View.VISIBLE
                tvOriginalPrice.text = product.getFormattedOriginalPrice()
                tvOriginalPrice.paintFlags =
                    tvOriginalPrice.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                tvOriginalPrice.visibility = View.GONE
            }

            // ===============================
            // BADGE (NEW / HOT / 20% OFF)
            // ===============================
            if (product.badgeText.isNotBlank()) {
                tvBadge.visibility = View.VISIBLE
                tvBadge.text = product.badgeText
            } else {
                tvBadge.visibility = View.GONE
            }

            // ===============================
            // STOCK STATUS
            // ===============================
            if (!product.isAvailable()) {
                btnAdd.visibility = View.GONE
                layoutQuantity.visibility = View.GONE
                tvOutOfStock.visibility = View.VISIBLE
                root.alpha = 0.65f
            } else {
                tvOutOfStock.visibility = View.GONE
                root.alpha = 1f

                // ===============================
                // CART QUANTITY UI
                // ===============================
                if (product.cartQuantity > 0) {
                    btnAdd.visibility = View.GONE
                    layoutQuantity.visibility = View.VISIBLE
                    tvQuantity.text = product.cartQuantity.toString()
                } else {
                    btnAdd.visibility = View.VISIBLE
                    layoutQuantity.visibility = View.GONE
                }
            }

            // ===============================
            // PRODUCT CLICK
            // ===============================
            root.setOnClickListener {
                onProductClick?.invoke(product)
            }

            // ===============================
            // ADD BUTTON CLICK
            // ===============================
            btnAdd.setOnClickListener {
                onAddClick?.invoke(product)
            }

            // ===============================
            // PLUS CLICK
            // ===============================
            tvPlus.setOnClickListener {
                onIncreaseClick?.invoke(product)
            }

            // ===============================
            // MINUS CLICK
            // ===============================
            tvMinus.setOnClickListener {
                onDecreaseClick?.invoke(product)
            }

            // ===============================
            // WISHLIST CLICK
            // ===============================
            cardWishlist.setOnClickListener {
                onWishlistClick?.invoke(product)
            }
        }
    }

    override fun getItemCount(): Int = productList.size

    // ==========================================
    // REPLACE COMPLETE PRODUCT LIST
    // ==========================================
    fun updateProducts(newProducts: List<ProductModel>) {
        productList.clear()
        productList.addAll(newProducts)
        notifyDataSetChanged()
    }

    // ==========================================
    // UPDATE SINGLE PRODUCT
    // ==========================================
    fun updateProduct(updatedProduct: ProductModel) {
        val index = productList.indexOfFirst {
            it.itemId == updatedProduct.itemId
        }

        if (index != -1) {
            productList[index] = updatedProduct
            notifyItemChanged(index)
        }
    }

    // ==========================================
    // ADD NEW PRODUCT
    // ==========================================
    fun addProduct(product: ProductModel) {
        productList.add(product)
        notifyItemInserted(productList.size - 1)
    }

    // ==========================================
    // REMOVE PRODUCT BY POSITION
    // ==========================================
    fun removeProduct(position: Int) {
        if (position in productList.indices) {
            productList.removeAt(position)
            notifyItemRemoved(position)
        }
    }

    // ==========================================
    // CLEAR ALL PRODUCTS
    // ==========================================
    fun clearProducts() {
        val size = productList.size
        productList.clear()
        notifyItemRangeRemoved(0, size)
    }

    // ==========================================
    // GET PRODUCT BY POSITION
    // ==========================================
    fun getProduct(position: Int): ProductModel {
        return productList[position]
    }

    // ==========================================
    // GET PRODUCT LIST
    // ==========================================
    fun getProducts(): List<ProductModel> {
        return productList
    }
}