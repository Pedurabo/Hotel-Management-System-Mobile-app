package com.hotelmanagement.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "menu_items")
data class MenuItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val description: String,
    val price: Double,
    val category: String, // e.g., Starter, Main Course, Dessert, Beverage
    val imageUrl: String = "",
    val isAvailable: Boolean = true,
    val isVegetarian: Boolean = false,
    val isGlutenFree: Boolean = false,
    val isChefSpecial: Boolean = false,
    val spiceLevel: Int = 0, // 0 to 3
    val prepTimeMinutes: Int = 15,
    val calories: Int? = null,
    val rating: Double = 4.5,
    val stockCount: Int = 100 // New field for stock management
)
