package com.sb.quickmart

import androidx.lifecycle.LiveData

class OrderRepository(
    private val orderDao: OrderDao
) {

    // =========================================================
    // INSERT
    // =========================================================

    suspend fun insertOrder(order: OrderEntity) {
        orderDao.insertOrder(order)
    }

    suspend fun insertOrderItem(orderItem: OrderItemEntity) {
        orderDao.insertOrderItem(orderItem)
    }

    suspend fun insertOrderItems(
        orderItems: List<OrderItemEntity>
    ) {
        orderDao.insertOrderItems(orderItems)
    }

    /**
     * Save complete order with all items.
     */
    suspend fun placeOrder(
        order: OrderEntity,
        items: List<OrderItemEntity>
    ) {
        orderDao.insertOrder(order)
        orderDao.insertOrderItems(items)
    }

    // =========================================================
    // READ
    // =========================================================

    fun getAllOrders(): LiveData<List<OrderEntity>> {
        return orderDao.getAllOrders()
    }

    fun getOrdersWithItems():
            LiveData<List<OrderWithItems>> {
        return orderDao.getOrdersWithItems()
    }

    suspend fun getAllOrdersOnce(): List<OrderEntity> {
        return orderDao.getAllOrdersOnce()
    }

    suspend fun getOrderById(
        orderId: String
    ): OrderEntity? {
        return orderDao.getOrderById(orderId)
    }

    suspend fun getOrderItems(
        orderId: String
    ): List<OrderItemEntity> {
        return orderDao.getOrderItems(orderId)
    }

    suspend fun getOrderWithItems(
        orderId: String
    ): OrderWithItems? {
        return orderDao.getOrderWithItems(orderId)
    }

    // =========================================================
    // UPDATE
    // =========================================================

    suspend fun updateOrderStatus(
        orderId: String,
        status: String
    ) {
        orderDao.updateOrderStatus(orderId, status)
    }

    // =========================================================
    // DELETE
    // =========================================================

    suspend fun clearAllOrders() {
        orderDao.clearOrderItems()
        orderDao.clearOrders()
    }
}