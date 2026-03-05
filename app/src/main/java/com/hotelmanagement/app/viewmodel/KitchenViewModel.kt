package com.hotelmanagement.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.hotelmanagement.app.data.model.MenuItem
import com.hotelmanagement.app.data.model.RoomOrder
import com.hotelmanagement.app.data.repository.KitchenRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class KitchenViewModel(private val repository: KitchenRepository) : ViewModel() {

    val menuItems: StateFlow<List<MenuItem>> = repository.allMenuItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val orders: StateFlow<List<RoomOrder>> = repository.allOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateOrderStatus(order: RoomOrder, newStatus: String) {
        viewModelScope.launch {
            repository.updateOrderStatus(order, newStatus)
        }
    }

    fun updateStock(itemId: Int, newStock: Int) {
        viewModelScope.launch {
            repository.updateStock(itemId, newStock)
        }
    }

    fun addMenuItem(
        name: String, 
        description: String, 
        price: Double, 
        category: String,
        isVegetarian: Boolean = false,
        isGlutenFree: Boolean = false,
        spiceLevel: Int = 0,
        prepTimeMinutes: Int = 15,
        stockCount: Int = 100
    ) {
        viewModelScope.launch {
            val item = MenuItem(
                name = name, 
                description = description, 
                price = price, 
                category = category,
                isVegetarian = isVegetarian,
                isGlutenFree = isGlutenFree,
                spiceLevel = spiceLevel,
                prepTimeMinutes = prepTimeMinutes,
                stockCount = stockCount
            )
            repository.addMenuItem(item)
        }
    }

    fun placeOrder(
        roomNumber: String, 
        guestName: String, 
        items: List<MenuItem>, 
        totalAmount: Double,
        specialInstructions: String = "",
        allergenInfo: String = "",
        isPriority: Boolean = false
    ) {
        viewModelScope.launch {
            val itemNames = items.joinToString(", ") { it.name }
            val avgPrepTime = if (items.isNotEmpty()) items.maxOf { it.prepTimeMinutes } else 15
            val estimatedDelivery = System.currentTimeMillis() + (avgPrepTime + 10) * 60 * 1000 // prep + 10 mins delivery

            val order = RoomOrder(
                roomNumber = roomNumber,
                guestName = guestName,
                items = itemNames,
                totalAmount = totalAmount,
                status = "Pending",
                type = "Restaurant",
                specialInstructions = specialInstructions,
                allergenInfo = allergenInfo,
                isPriority = isPriority,
                estimatedDeliveryTime = estimatedDelivery
            )
            repository.placeOrder(order)
            
            // Deduct stock
            items.forEach { item ->
                repository.updateStock(item.id, (item.stockCount - 1).coerceAtLeast(0))
            }
        }
    }

    class Factory(private val repository: KitchenRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(KitchenViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return KitchenViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
