package com.hotelmanagement.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "room_orders")
data class RoomOrder(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val roomNumber: String,
    val guestName: String,
    val items: String, // Comma separated items
    val totalAmount: Double,
    val status: String = "Pending", // Pending, Preparing, Ready, Delivered, Cancelled
    val type: String = "Restaurant", // Restaurant, Housekeeping, Maintenance
    val timestamp: Long = System.currentTimeMillis(),
    val specialInstructions: String = "",
    val tableNumber: String? = null,
    val isPriority: Boolean = false,
    val estimatedDeliveryTime: Long? = null,
    val allergenInfo: String = ""
)
