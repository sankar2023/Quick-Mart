package com.sb.quickmart

data class OrderHistoryModel(
    val orderId: String,
    val orderNumber: String,
    val orderStatus: String,
    val orderDate: Long,
    val totalAmount: Double,
    val items: List<OrderItemEntity>
)