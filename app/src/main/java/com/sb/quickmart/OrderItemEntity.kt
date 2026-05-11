package com.sb.quickmart

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "order_items",
    foreignKeys = [
        ForeignKey(
            entity = OrderEntity::class,
            parentColumns = ["orderId"],
            childColumns = ["orderId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("orderId")
    ]
)
data class OrderItemEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    // Parent order ID
    val orderId: String,

    // Product details
    val productId: String,
    val productName: String,
    val productUnit: String,
    val productImage: Int,

    // Pricing
    val price: Double,
    val quantity: Int
)