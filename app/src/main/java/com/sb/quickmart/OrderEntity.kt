package com.sb.quickmart

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class OrderEntity(

    @PrimaryKey
    val orderId: String,

    // Display order number (QM20260511153022)
    val orderNumber: String,

    // Customer details
    val customerName: String,
    val customerPhone: String,

    // Delivery address
    val addressTitle: String,      // Home, Work, Other
    val addressLine1: String,
    val addressLine2: String,

    // Coordinates
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,

    // Order summary
    val totalAmount: Double,
    val itemCount: Int,

    // Payment
    val paymentMethod: String,     // Wallet, UPI, Card, Cash on Delivery

    // Status
    val orderStatus: String = "Placed",

    // Timestamps
    val createdAt: Long = System.currentTimeMillis()
)