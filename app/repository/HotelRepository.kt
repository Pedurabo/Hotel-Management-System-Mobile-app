package com.example.hotelmanagement.repository

import com.example.hotelmanagement.domain.*
import java.time.LocalDate

object HotelRepository {

    val rooms = mutableListOf(
        Room(1, "101", "Single"),
        Room(2, "102", "Double"),
        Room(3, "103", "Suite"),
        Room(4, "104", "Single")
    )

    val guests = mutableListOf<Guest>()
    val bookings = mutableListOf<Booking>()

    fun bookRoom(roomId: Int, guestName: String, guestEmail: String, date: LocalDate): String {
        val room = rooms.find { it.id == roomId }
        if (room == null) return "Room not found"
        if (!room.isAvailable) return "Room not available"

        val guest = Guest(guests.size + 1, guestName, guestEmail)
        guests.add(guest)

        val booking = Booking(bookings.size + 1, room, guest, date)
        bookings.add(booking)
        room.isAvailable = false

        return "Booking successful"
    }
}
