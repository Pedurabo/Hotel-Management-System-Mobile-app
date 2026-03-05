package com.hotelmanagement.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.hotelmanagement.app.data.model.MenuItem
import com.hotelmanagement.app.data.model.RoomOrder
import com.hotelmanagement.app.data.repository.BarRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BarViewModel(private val repository: BarRepository) : ViewModel() {

    val barMenuItems: StateFlow<List<MenuItem>> = repository.barMenuItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val barOrders: StateFlow<List<RoomOrder>> = repository.barOrders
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

    fun placeBarOrder(
        roomNumber: String,
        guestName: String,
        items: List<MenuItem>,
        totalAmount: Double,
        specialInstructions: String = ""
    ) {
        viewModelScope.launch {
            val itemNames = items.joinToString(", ") { it.name }
            val order = RoomOrder(
                roomNumber = roomNumber,
                guestName = guestName,
                items = itemNames,
                totalAmount = totalAmount,
                status = "Pending",
                type = "Bar",
                specialInstructions = specialInstructions
            )
            repository.placeBarOrder(order)
            
            // Deduct stock
            items.forEach { item ->
                repository.updateStock(item.id, (item.stockCount - 1).coerceAtLeast(0))
            }
        }
    }

    class Factory(private val repository: BarRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(BarViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return BarViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
