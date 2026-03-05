package com.hotelmanagement.app.data.dao

import androidx.room.*
import com.hotelmanagement.app.data.model.MenuItem
import com.hotelmanagement.app.data.model.RoomOrder
import kotlinx.coroutines.flow.Flow

@Dao
interface BarDao {
    @Query("SELECT * FROM menu_items WHERE category IN ('Beverage', 'Cocktail', 'Wine', 'Spirit')")
    fun getBarMenuItems(): Flow<List<MenuItem>>

    @Query("SELECT * FROM room_orders WHERE type = 'Bar' ORDER BY timestamp DESC")
    fun getBarOrders(): Flow<List<RoomOrder>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: RoomOrder)

    @Update
    suspend fun updateOrder(order: RoomOrder)

    @Query("UPDATE menu_items SET stockCount = :newStock WHERE id = :itemId")
    suspend fun updateStock(itemId: Int, newStock: Int)
}
