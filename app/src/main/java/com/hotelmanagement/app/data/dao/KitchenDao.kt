package com.hotelmanagement.app.data.dao

import androidx.room.*
import com.hotelmanagement.app.data.model.MenuItem
import com.hotelmanagement.app.data.model.RoomOrder
import kotlinx.coroutines.flow.Flow

@Dao
interface KitchenDao {
    @Query("SELECT * FROM menu_items")
    fun getAllMenuItems(): Flow<List<MenuItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMenuItem(item: MenuItem)

    @Update
    suspend fun updateMenuItem(item: MenuItem)

    @Delete
    suspend fun deleteMenuItem(item: MenuItem)

    @Query("SELECT * FROM room_orders WHERE type = 'Restaurant' ORDER BY timestamp DESC")
    fun getAllOrders(): Flow<List<RoomOrder>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: RoomOrder)

    @Update
    suspend fun updateOrder(order: RoomOrder)

    @Query("UPDATE menu_items SET stockCount = :newStock WHERE id = :itemId")
    suspend fun updateStock(itemId: Int, newStock: Int)
}
