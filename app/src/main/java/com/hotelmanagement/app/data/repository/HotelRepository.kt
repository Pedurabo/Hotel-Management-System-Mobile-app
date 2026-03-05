package com.hotelmanagement.app.data.repository

import android.util.Log
import com.hotelmanagement.app.data.dao.*
import com.hotelmanagement.app.data.model.*
import com.hotelmanagement.app.data.remote.HotelApiService
import kotlinx.coroutines.flow.Flow

class HotelRepository(
    private val hotelDao: HotelDao,
    private val orderDao: OrderDao,
    private val feedbackDao: FeedbackDao,
    private val inventoryDao: InventoryDao,
    private val configDao: ConfigDao,
    private val paymentDao: PaymentDao,
    private val apiService: HotelApiService
) {

    val allRooms: Flow<List<Room>> = hotelDao.getAllRooms()
    val allGuests: Flow<List<Guest>> = hotelDao.getAllGuests()
    val allBookings: Flow<List<Booking>> = hotelDao.getAllBookings()
    val allOrders: Flow<List<RoomOrder>> = orderDao.getAllOrders()
    val allFeedback: Flow<List<Feedback>> = feedbackDao.getAllFeedback()
    val allInventory: Flow<List<InventoryItem>> = inventoryDao.getAllInventory()
    val allPayments: Flow<List<Payment>> = paymentDao.getAllPayments()
    val hotelConfig: Flow<HotelConfig?> = configDao.getConfig()

    fun getOrdersByRoom(roomNumber: String): Flow<List<RoomOrder>> = orderDao.getOrdersByRoom(roomNumber)

    suspend fun createRoomOrder(order: RoomOrder) {
        orderDao.insertOrder(order)
    }

    suspend fun updateOrderStatus(orderId: Int, status: String) {
        orderDao.updateOrderStatus(orderId, status)
    }

    suspend fun submitFeedback(feedback: Feedback) {
        feedbackDao.insertFeedback(feedback)
    }

    suspend fun refreshRooms() {
        try {
            val rooms = apiService.getRooms()
            rooms.forEach { hotelDao.insertRoom(it) }
        } catch (e: Exception) {
            Log.e("HotelRepository", "Failed to refresh rooms", e)
        }
    }

    suspend fun updateRoomAvailability(roomNumber: String, available: Boolean) {
        try {
            val room = hotelDao.getRoomByNumber(roomNumber)
            room?.let {
                val updatedRoom = it.copy(available = available)
                hotelDao.updateRoom(updatedRoom)
            }
        } catch (e: Exception) {
            Log.e("HotelRepository", "Failed to update room availability", e)
        }
    }

    suspend fun updateMaintenanceStatus(roomNumber: String, needsMaintenance: Boolean) {
        try {
            hotelDao.updateMaintenanceStatus(roomNumber, needsMaintenance)
        } catch (e: Exception) {
            Log.e("HotelRepository", "Failed to update maintenance status", e)
        }
    }

    suspend fun insertGuest(guest: Guest): Long {
        return hotelDao.insertGuest(guest)
    }

    suspend fun deleteGuest(guest: Guest) {
        hotelDao.deleteGuest(guest)
    }

    suspend fun insertBooking(booking: Booking) {
        hotelDao.insertBooking(booking)
    }

    suspend fun updateBooking(booking: Booking) {
        hotelDao.updateBooking(booking)
    }

    suspend fun deleteBooking(booking: Booking) {
        hotelDao.deleteBooking(booking)
    }

    suspend fun getRoomByNumber(roomNumber: String): Room? {
        return hotelDao.getRoomByNumber(roomNumber)
    }

    // Inventory operations
    suspend fun insertInventoryItem(item: InventoryItem) {
        inventoryDao.insertItem(item)
    }

    suspend fun updateInventoryQuantity(itemId: Int, newQuantity: Int) {
        inventoryDao.updateQuantity(itemId, newQuantity)
    }

    // Config operations
    suspend fun updateConfig(config: HotelConfig) {
        configDao.updateConfig(config)
    }

    // Payment operations
    suspend fun processPayment(payment: Payment) {
        paymentDao.insertPayment(payment)
    }
}
