package com.hotelmanagement.app.data.dao

import androidx.room.*
import com.hotelmanagement.app.data.model.RoomOrder
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderDao {
    @Query("SELECT * FROM room_orders ORDER BY timestamp DESC")
    fun getAllOrders(): Flow<List<RoomOrder>>

    @Query("SELECT * FROM room_orders WHERE roomNumber = :roomNumber ORDER BY timestamp DESC")
    fun getOrdersByRoom(roomNumber: String): Flow<List<RoomOrder>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: RoomOrder)

    @Update
    suspend fun updateOrder(order: RoomOrder)

    @Delete
    suspend fun deleteOrder(order: RoomOrder)

    @Query("UPDATE room_orders SET status = :status WHERE id = :orderId")
    suspend fun updateOrderStatus(orderId: Int, status: String)
}
