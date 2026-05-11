package com.sb.quickmart

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sb.quickmart.databinding.ItemCartBinding

class CartAdapter(
    private val cartList: MutableList<CartModel>,
    private val onIncreaseClick: ((CartModel) -> Unit)? = null,
    private val onDecreaseClick: ((CartModel) -> Unit)? = null,
    private val onDeleteClick: ((CartModel) -> Unit)? = null,
    private val onItemClick: ((CartModel) -> Unit)? = null
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    inner class CartViewHolder(
        val binding: ItemCartBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): CartViewHolder {
        val binding = ItemCartBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CartViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: CartViewHolder,
        position: Int
    ) {
        val item = cartList[position]

        with(holder.binding) {

            // Product image
            ivProduct.setImageResource(item.imageRes)

            // Product name
            tvProductName.text = item.name

            // Description / Unit
            tvProductUnit.text = item.getDisplayDescription()

            // Total price (price × quantity)
            tvPrice.text = item.getFormattedPrice()

            // Quantity
            tvQuantity.text = item.quantity.toString()

            // Item click
            root.setOnClickListener {
                onItemClick?.invoke(item)
            }

            // Increase quantity
            tvPlus.setOnClickListener {
                onIncreaseClick?.invoke(item)
            }

            // Decrease quantity
            tvMinus.setOnClickListener {
                onDecreaseClick?.invoke(item)
            }

            // Delete item
            cardDelete.setOnClickListener {
                onDeleteClick?.invoke(item)
            }
        }
    }

    override fun getItemCount(): Int = cartList.size

    // ==========================================
    // Replace all cart items
    // ==========================================
    fun updateCartItems(newItems: List<CartModel>) {
        cartList.clear()
        cartList.addAll(newItems)
        notifyDataSetChanged()
    }

    // ==========================================
    // Add one item
    // ==========================================
    fun addItem(item: CartModel) {
        cartList.add(item)
        notifyItemInserted(cartList.size - 1)
    }

    // ==========================================
    // Remove item by productId
    // ==========================================
    fun removeItem(productId: String) {
        val index = cartList.indexOfFirst {
            it.productId == productId
        }

        if (index != -1) {
            cartList.removeAt(index)
            notifyItemRemoved(index)
        }
    }

    // ==========================================
    // Update single item
    // ==========================================
    fun updateItem(updatedItem: CartModel) {
        val index = cartList.indexOfFirst {
            it.productId == updatedItem.productId
        }

        if (index != -1) {
            cartList[index] = updatedItem
            notifyItemChanged(index)
        }
    }

    // ==========================================
    // Clear cart
    // ==========================================
    fun clearCart() {
        val size = cartList.size
        cartList.clear()
        notifyItemRangeRemoved(0, size)
    }

    // ==========================================
    // Get all items
    // ==========================================
    fun getItems(): List<CartModel> = cartList

    // ==========================================
    // Get subtotal
    // ==========================================
    fun getSubtotal(): Double {
        return cartList.sumOf {
            it.price * it.quantity
        }
    }

    // ==========================================
    // Get total quantity
    // ==========================================
    fun getTotalItems(): Int {
        return cartList.sumOf {
            it.quantity
        }
    }

    // ==========================================
    // Check if cart is empty
    // ==========================================
    fun isEmpty(): Boolean {
        return cartList.isEmpty()
    }
}