package com.hotelmanagement.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "shift_logs")
data class ShiftLog(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val staffId: Int,
    val date: Long = System.currentTimeMillis(),
    val checkInTime: Long,
    val checkOutTime: Long? = null,
    val totalHours: Double = 0.0,
    val status: String = "In Progress" // In Progress, Completed
)
