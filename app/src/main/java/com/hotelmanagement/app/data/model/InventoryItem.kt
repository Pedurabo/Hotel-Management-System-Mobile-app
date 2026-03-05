package com.hotelmanagement.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "inventory")
data class InventoryItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val category: String, // Kitchen, Bar, Housekeeping, Maintenance
    val quantity: Int,
    val unit: String, // kg, liters, units, packs
    val minThreshold: Int, // For low stock alerts
    val lastUpdated: Long = System.currentTimeMillis(),
    val supplierName: String = "",
    val costPerUnit: Double = 0.0
)
