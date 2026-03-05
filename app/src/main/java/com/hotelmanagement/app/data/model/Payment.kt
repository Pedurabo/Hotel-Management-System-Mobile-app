package com.hotelmanagement.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "payments")
data class Payment(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val bookingId: Int,
    val guestName: String,
    val amount: Double,
    val paymentMethod: String, // Cash, Card, Mobile Money
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "Completed" // Completed, Pending, Refunded
)
