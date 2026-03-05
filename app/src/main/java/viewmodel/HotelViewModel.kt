/*
package com.hotelmanagement.app.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.hotelmanagement.app.data.model.Booking
import com.hotelmanagement.app.data.model.Guest
import com.hotelmanagement.app.data.model.Room
import com.hotelmanagement.app.data.repository.HotelRepository

class HotelViewModel : ViewModel() {

    val rooms = mutableStateListOf<Room>().apply {
        addAll(HotelRepository.rooms)
    }

    val guests = mutableStateListOf<Guest>().apply {
        addAll(HotelRepository.guests)
    }

    val bookings = mutableStateListOf<Booking>().apply {
        addAll(HotelRepository.bookings)
    }

    fun createBooking(
        guestName: String,
        phone: String,
        roomNumber: String,
        checkIn: String,
        checkOut: String
    ) {

        val guest = Guest(
            id = guests.size + 1,
            name = guestName,
            phone = phone
        )

        guests.add(guest)

        val room = rooms.find { it.number == roomNumber }

        if (room != null && room.isAvailable) {

            val booking = Booking(
                id = bookings.size + 1,
                guestName = guestName,
                roomNumber = roomNumber,
                checkIn = checkIn,
                checkOut = checkOut
            )

            bookings.add(booking)

            room.isAvailable = false
        }
    }
}
*/
