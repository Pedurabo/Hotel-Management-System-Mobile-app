package com.hotelmanagement.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.hotelmanagement.app.data.model.*
import com.hotelmanagement.app.data.repository.HotelRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class UiState {
    object Idle : UiState()
    object Loading : UiState()
    data class Error(val message: String) : UiState()
    object Success : UiState()
}

class HotelViewModel(private val repository: HotelRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _userRole = MutableStateFlow<String?>("receptionist")
    val userRole: StateFlow<String?> = _userRole.asStateFlow()

    init {
        refreshAllData()
    }

    fun setUserRole(role: String?) {
        _userRole.value = role
    }

    val isAdmin: Boolean get() = _userRole.value == "admin"

    val rooms: StateFlow<List<Room>> = repository.allRooms
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val guests: StateFlow<List<Guest>> = repository.allGuests
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookings: StateFlow<List<Booking>> = repository.allBookings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allOrders: StateFlow<List<RoomOrder>> = repository.allOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allInventory: StateFlow<List<InventoryItem>> = repository.allInventory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        
    val allPayments: StateFlow<List<Payment>> = repository.allPayments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        
    val hotelConfig: StateFlow<HotelConfig?> = repository.hotelConfig
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
        
    val allFeedback: StateFlow<List<Feedback>> = repository.allFeedback
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun createRoomOrder(order: RoomOrder) {
        viewModelScope.launch {
            try {
                repository.createRoomOrder(order)
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Failed to place order: ${e.message}")
            }
        }
    }

    fun updateRoomOrderStatus(orderId: Int, status: String) {
        viewModelScope.launch {
            try {
                repository.updateOrderStatus(orderId, status)
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Failed to update order: ${e.message}")
            }
        }
    }

    fun submitFeedback(feedback: Feedback) {
        viewModelScope.launch {
            try {
                repository.submitFeedback(feedback)
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Failed to submit feedback: ${e.message}")
            }
        }
    }

    fun refreshAllData() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            try {
                repository.refreshRooms()
                repository.refreshGuests()
                repository.refreshBookings()
                _uiState.value = UiState.Success
            } catch (e: Exception) {
                _uiState.value = UiState.Idle
            }
        }
    }

    fun addRoom(number: String, type: String, price: Double) {
        if (!isAdmin) {
            _uiState.value = UiState.Error("Permission Denied: Only Admins can add rooms")
            return
        }
        viewModelScope.launch {
            try {
                val newRoom = Room(number = number, type = type, price = price, available = true)
                repository.insertRoom(newRoom)
                _uiState.value = UiState.Success
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Failed to add room: ${e.message}")
            }
        }
    }

    fun toggleRoomAvailability(roomNumber: String) {
        viewModelScope.launch {
            try {
                val room = repository.getRoomByNumber(roomNumber)
                room?.let {
                    repository.updateRoomAvailability(roomNumber, !it.available)
                }
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Failed to update room: ${e.message}")
            }
        }
    }

    fun checkInGuest(booking: Booking) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            try {
                val updatedBooking = booking.copy(isCheckedIn = true)
                repository.updateBooking(updatedBooking)
                _uiState.value = UiState.Success
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Check-in failed: ${e.message}")
            }
        }
    }

    fun checkoutRoom(booking: Booking) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            try {
                repository.updateRoomAvailability(booking.roomNumber, true)
                
                // Track Payment
                repository.processPayment(
                    Payment(
                        bookingId = booking.id,
                        guestName = booking.guestName,
                        amount = booking.totalAmount,
                        paymentMethod = "Card" // Default for now
                    )
                )
                
                repository.deleteBooking(booking)
                _uiState.value = UiState.Success
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Checkout failed: ${e.message}")
            }
        }
    }

    fun toggleMaintenanceStatus(roomNumber: String) {
        if (!isAdmin) {
            _uiState.value = UiState.Error("Permission Denied: Only Admins can update maintenance status")
            return
        }
        viewModelScope.launch {
            try {
                val room = repository.getRoomByNumber(roomNumber)
                room?.let {
                    repository.updateMaintenanceStatus(roomNumber, !it.needsMaintenance)
                }
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Failed to update maintenance status: ${e.message}")
            }
        }
    }

    fun deleteGuest(guest: Guest) {
        if (!isAdmin) {
            _uiState.value = UiState.Error("Permission Denied: Only Admins can delete guests")
            return
        }
        viewModelScope.launch {
            try {
                repository.refreshGuests()
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Failed to delete guest: ${e.message}")
            }
        }
    }

    fun createBooking(
        guestName: String,
        phone: String,
        roomNumber: String,
        checkIn: String = "",
        checkOut: String = ""
    ) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            try {
                val room = repository.getRoomByNumber(roomNumber)
                
                when {
                    room == null -> _uiState.value = UiState.Error("Room #$roomNumber does not exist")
                    room.needsMaintenance -> _uiState.value = UiState.Error("Room #$roomNumber needs maintenance")
                    !room.available -> _uiState.value = UiState.Error("Room #$roomNumber is occupied")
                    else -> {
                        val guest = Guest(name = guestName, phone = phone)
                        repository.insertGuest(guest)
                        val booking = Booking(guestName = guestName, roomNumber = roomNumber, checkIn = checkIn, checkOut = checkOut)
                        repository.insertBooking(booking)
                        repository.updateRoomAvailability(roomNumber, false)
                        _uiState.value = UiState.Success
                    }
                }
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Failed to create booking: ${e.message}")
            }
        }
    }

    // Inventory operations
    fun insertInventoryItem(item: InventoryItem) {
        viewModelScope.launch {
            repository.insertInventoryItem(item)
        }
    }

    fun updateInventoryQuantity(itemId: Int, newQuantity: Int) {
        viewModelScope.launch {
            repository.updateInventoryQuantity(itemId, newQuantity)
        }
    }
    
    // Config operations
    fun updateHotelConfig(config: HotelConfig) {
        viewModelScope.launch {
            repository.updateConfig(config)
        }
    }

    fun clearError() {
        _uiState.value = UiState.Idle
    }

    class Factory(private val repository: HotelRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(HotelViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return HotelViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
