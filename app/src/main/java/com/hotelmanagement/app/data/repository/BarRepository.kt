package com.hotelmanagement.app.data.repository

import com.hotelmanagement.app.data.dao.BarDao
import com.hotelmanagement.app.data.model.MenuItem
import com.hotelmanagement.app.data.model.RoomOrder
import kotlinx.coroutines.flow.Flow

class BarRepository(private val barDao: BarDao) {

    val barMenuItems: Flow<List<MenuItem>> = barDao.getBarMenuItems()
    val barOrders: Flow<List<RoomOrder>> = barDao.getBarOrders()

    suspend fun placeBarOrder(order: RoomOrder) {
        barDao.insertOrder(order.copy(type = "Bar"))
    }

    suspend fun updateOrderStatus(order: RoomOrder, newStatus: String) {
        barDao.updateOrder(order.copy(status = newStatus))
    }

    suspend fun updateStock(itemId: Int, newStock: Int) {
        barDao.updateStock(itemId, newStock)
    }
}
