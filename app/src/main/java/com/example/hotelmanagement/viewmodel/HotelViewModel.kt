package com.example.hotelmanagement.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.example.hotelmanagement.domain.Room
import com.example.hotelmanagement.domain.Booking

class HotelViewModel: ViewModel() {
    val rooms = listOf(
        Room(1, "Room 101", true),
        Room(2, "Room 102", true),
        Room(3, "Room 103", true),
        Room(4, "Room 104", true)
    )

    val bookings = mutableStateListOf<Booking>()

    fun addBooking(booking: Booking) {
        bookings.add(booking)
    }
}
