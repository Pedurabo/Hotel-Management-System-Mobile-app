package com.example.hotelmanagement.domain

data class Room(
    val id: Int,
    val name: String,
    val type: String,
    var isAvailable: Boolean = true
)
