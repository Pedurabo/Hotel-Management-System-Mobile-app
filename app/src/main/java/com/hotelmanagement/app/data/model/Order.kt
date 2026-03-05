package com.hotelmanagement.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val roomNumber: String,
    val guestName: String,
    val items: String, // Stored as JSON string or comma-separated names
    val totalAmount: Double,
    val status: String = "Pending", // Pending, Preparing, Ready, Delivered, Cancelled
    val timestamp: Long = System.currentTimeMillis()
)
