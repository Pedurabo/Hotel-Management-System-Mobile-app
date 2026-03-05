package com.hotelmanagement.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "hotel_config")
data class HotelConfig(
    @PrimaryKey val id: Int = 1,
    val name: String = "Grand Plaza Hotel",
    val address: String = "123 Luxury Ave, Manhattan",
    val contact: String = "+1 234 567 890",
    val email: String = "info@grandplaza.com",
    val currency: String = "$",
    val taxRate: Double = 10.0,
    val checkInTime: String = "14:00",
    val checkOutTime: String = "11:00",
    val logoUrl: String? = null
)
