package com.hotelmanagement.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "feedback")
data class Feedback(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val guestName: String,
    val roomNumber: String,
    val rating: Int, // 1 to 5
    val comment: String,
    val serviceType: String, // Restaurant, Housekeeping, Overall
    val timestamp: Long = System.currentTimeMillis()
)
