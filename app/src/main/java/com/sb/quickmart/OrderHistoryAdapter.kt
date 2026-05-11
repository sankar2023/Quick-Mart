package com.sb.quickmart

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OrderHistoryAdapter(
    private val orderList: List<OrderWithItems>,
    private val onTrackClick: (OrderEntity) -> Unit
) : RecyclerView.Adapter<OrderHistoryAdapter.OrderViewHolder>() {

    inner class OrderViewHolder(view: View) :
        RecyclerView.ViewHolder(view) {

        val txtOrderId: TextView =
            view.findViewById(R.id.txtOrderId)

        val txtOrderStatus: TextView =
            view.findViewById(R.id.txtOrderStatus)

        val txtDate: TextView =
            view.findViewById(R.id.txtDate)

        val txtTotal: TextView =
            view.findViewById(R.id.txtTotal)

        val layoutItems: LinearLayout =
            view.findViewById(R.id.layoutItems)

        val btnTrackOrder: MaterialButton =
            view.findViewById(R.id.btnTrackOrder)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): OrderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(
                R.layout.item_order_history,
                parent,
                false
            )

        return OrderViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: OrderViewHolder,
        position: Int
    ) {
        val orderWithItems = orderList[position]
        val order = orderWithItems.order
        val items = orderWithItems.items

        // Order Number
        holder.txtOrderId.text = "#${order.orderNumber}"

        // Status
        holder.txtOrderStatus.text = order.orderStatus

        // Date
        holder.txtDate.text = formatDate(order.createdAt)

        // Total
        holder.txtTotal.text =
            "₹%.2f".format(order.totalAmount)

        // Status color
        applyStatusColor(
            holder.txtOrderStatus,
            order.orderStatus
        )

        // Items
        holder.layoutItems.removeAllViews()

        items.take(3).forEach { item ->
            val itemText = TextView(holder.itemView.context)
            itemText.text =
                "• ${item.productName} x${item.quantity}"
            itemText.textSize = 14f
            itemText.setTextColor(
                ContextCompat.getColor(
                    holder.itemView.context,
                    android.R.color.darker_gray
                )
            )

            val params = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            params.bottomMargin = 8

            itemText.layoutParams = params

            holder.layoutItems.addView(itemText)
        }

        // Show +N more items
        if (items.size > 3) {
            val moreText = TextView(holder.itemView.context)
            moreText.text =
                "+${items.size - 3} more items"
            moreText.textSize = 13f
            moreText.setTextColor(
                ContextCompat.getColor(
                    holder.itemView.context,
                    android.R.color.darker_gray
                )
            )

            holder.layoutItems.addView(moreText)
        }

        // Track button
        holder.btnTrackOrder.setOnClickListener {
            onTrackClick(order)
        }
    }

    override fun getItemCount(): Int = orderList.size

    // =========================================================
    // Helpers
    // =========================================================
    private fun formatDate(timestamp: Long): String {
        val sdf = SimpleDateFormat(
            "dd MMM, hh:mm a",
            Locale.getDefault()
        )
        return sdf.format(Date(timestamp))
    }

    private fun applyStatusColor(
        textView: TextView,
        status: String
    ) {
        val context = textView.context

        val color = when (status) {
            "Delivered" ->
                android.R.color.holo_green_dark

            "Cancelled" ->
                android.R.color.holo_green_dark

            "Out for Delivery" ->
                android.R.color.holo_green_dark

            "Preparing",
            "Confirmed",
            "Placed" ->
                android.R.color.holo_green_dark

            else ->
                android.R.color.holo_green_dark
        }

        textView.setTextColor(
            ContextCompat.getColor(context, color)
        )
    }
}