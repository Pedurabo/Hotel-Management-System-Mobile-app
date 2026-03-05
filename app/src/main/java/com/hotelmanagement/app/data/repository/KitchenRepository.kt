package com.hotelmanagement.app.data.repository

import com.hotelmanagement.app.data.dao.KitchenDao
import com.hotelmanagement.app.data.dao.InventoryDao
import com.hotelmanagement.app.data.model.MenuItem
import com.hotelmanagement.app.data.model.RoomOrder
import com.hotelmanagement.app.data.model.InventoryItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class KitchenRepository(
    private val kitchenDao: KitchenDao,
    private val inventoryDao: InventoryDao
) {

    val allMenuItems: Flow<List<MenuItem>> = kitchenDao.getAllMenuItems()
    val allOrders: Flow<List<RoomOrder>> = kitchenDao.getAllOrders()

    suspend fun addMenuItem(item: MenuItem) {
        kitchenDao.insertMenuItem(item)
    }

    suspend fun updateMenuItem(item: MenuItem) {
        kitchenDao.updateMenuItem(item)
    }

    suspend fun deleteMenuItem(item: MenuItem) {
        kitchenDao.deleteMenuItem(item)
    }

    suspend fun placeOrder(order: RoomOrder) {
        kitchenDao.insertOrder(order)
    }

    suspend fun updateOrderStatus(order: RoomOrder, newStatus: String) {
        kitchenDao.updateOrder(order.copy(status = newStatus))
        
        // Automation: When order is delivered, deduct general inventory if mapped
        if (newStatus == "Delivered") {
            autoDeductInventory(order)
        }
    }

    private suspend fun autoDeductInventory(order: RoomOrder) {
        // Logic to map menu items to general inventory
        // For demonstration, we'll deduct "Coffee Beans" if "Coffee" is in the order
        val allInventory = inventoryDao.getAllInventory().first()
        
        if (order.items.contains("Coffee", ignoreCase = true)) {
            val coffeeItem = allInventory.find { it.name.contains("Coffee", ignoreCase = true) }
            coffeeItem?.let {
                inventoryDao.updateQuantity(it.id, (it.quantity - 1).coerceAtLeast(0))
            }
        }

        if (order.items.contains("Wine", ignoreCase = true)) {
            val wineItem = allInventory.find { it.name.contains("Wine", ignoreCase = true) }
            wineItem?.let {
                inventoryDao.updateQuantity(it.id, (it.quantity - 1).coerceAtLeast(0))
            }
        }
    }

    suspend fun updateStock(itemId: Int, newStock: Int) {
        kitchenDao.updateStock(itemId, newStock)
    }
}
