package com.example.hotelmanagement.domain

import java.time.LocalDate

data class Booking(
    val id: Int,
    val room: Room,
    val guest: Guest,
    val date: LocalDate
)
