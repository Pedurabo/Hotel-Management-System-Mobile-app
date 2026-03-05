package com.hotelmanagement.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookings")
data class Booking(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val guestName: String,
    val roomNumber: String,
    val checkIn: String = "",
    val checkOut: String = "",
    val isCheckedIn: Boolean = false,
    val totalAmount: Double = 0.0
)
