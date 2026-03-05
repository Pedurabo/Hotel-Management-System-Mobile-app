package com.hotelmanagement.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rooms")
data class Room(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val number: String,
    val type: String,
    val price: Double,
    val available: Boolean,
    val needsMaintenance: Boolean = false
)
