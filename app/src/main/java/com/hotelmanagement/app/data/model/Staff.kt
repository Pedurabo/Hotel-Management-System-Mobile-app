package com.hotelmanagement.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "staff")
data class Staff(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val role: String, // Manager, Chef, Receptionist, Housekeeping, Barman
    val phone: String,
    val email: String = "",
    val shiftStart: String = "09:00",
    val shiftEnd: String = "17:00",
    val workingDays: String = "Mon,Tue,Wed,Thu,Fri", // Comma separated days
    val status: String = "Active" // Active, On Leave, Inactive
)
