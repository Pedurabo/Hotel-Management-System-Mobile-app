package com.hotelmanagement.app.data.dao

import androidx.room.*
import com.hotelmanagement.app.data.model.InventoryItem
import kotlinx.coroutines.flow.Flow

@Dao
interface InventoryDao {
    @Query("SELECT * FROM inventory ORDER BY category ASC")
    fun getAllInventory(): Flow<List<InventoryItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: InventoryItem)

    @Update
    suspend fun updateItem(item: InventoryItem)

    @Delete
    suspend fun deleteItem(item: InventoryItem)

    @Query("UPDATE inventory SET quantity = :newQuantity WHERE id = :itemId")
    suspend fun updateQuantity(itemId: Int, newQuantity: Int)

    @Query("SELECT * FROM inventory WHERE quantity <= minThreshold")
    fun getLowStockItems(): Flow<List<InventoryItem>>
}
