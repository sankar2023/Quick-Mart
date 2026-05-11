package com.sb.quickmart

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
interface OrderDao {

    // =========================================================
    // INSERT
    // =========================================================

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderItem(orderItem: OrderItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderItems(orderItems: List<OrderItemEntity>)

    // =========================================================
    // READ ORDERS
    // =========================================================

    @Query("""
        SELECT * FROM orders
        ORDER BY createdAt DESC
    """)
    fun getAllOrders(): LiveData<List<OrderEntity>>

    @Query("""
        SELECT * FROM orders
        ORDER BY createdAt DESC
    """)
    suspend fun getAllOrdersOnce(): List<OrderEntity>

    @Query("""
        SELECT * FROM orders
        WHERE orderId = :orderId
        LIMIT 1
    """)
    suspend fun getOrderById(orderId: String): OrderEntity?

    // =========================================================
    // READ ORDER ITEMS
    // =========================================================

    @Query("""
        SELECT * FROM order_items
        WHERE orderId = :orderId
    """)
    suspend fun getOrderItems(orderId: String): List<OrderItemEntity>

    // =========================================================
    // UPDATE
    // =========================================================

    @Query("""
        UPDATE orders
        SET orderStatus = :status
        WHERE orderId = :orderId
    """)
    suspend fun updateOrderStatus(
        orderId: String,
        status: String
    )

    // =========================================================
    // DELETE
    // =========================================================

    @Query("""
        DELETE FROM orders
    """)
    suspend fun clearOrders()

    @Query("""
        DELETE FROM order_items
    """)
    suspend fun clearOrderItems()

    // =========================================================
    // RELATION
    // =========================================================

    @Transaction
    @Query("""
        SELECT * FROM orders
        ORDER BY createdAt DESC
    """)
    fun getOrdersWithItems():
            LiveData<List<OrderWithItems>>

    @Transaction
    @Query("""
        SELECT * FROM orders
        WHERE orderId = :orderId
        LIMIT 1
    """)
    suspend fun getOrderWithItems(
        orderId: String
    ): OrderWithItems?
}