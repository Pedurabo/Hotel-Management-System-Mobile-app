package model

data class Room(
    val id: Int,
    val number: String,
    val type: String,
    val price: Double,
    val isAvailable: Boolean
)