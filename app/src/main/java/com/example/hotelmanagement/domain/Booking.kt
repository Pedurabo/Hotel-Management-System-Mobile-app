package com.example.hotelmanagement.domain

data class Booking(
    val guestName: String,
    val roomId: Int,
    val checkIn: String,
    val checkOut: String
)
