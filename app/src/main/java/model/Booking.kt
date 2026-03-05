package model

data class Booking(
    val id: Int,
    val guestName: String,
    val roomNumber: String,
    val checkIn: String,
    val checkOut: String
)