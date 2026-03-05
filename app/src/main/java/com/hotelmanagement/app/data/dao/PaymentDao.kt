package com.hotelmanagement.app.data.dao

import androidx.room.*
import com.hotelmanagement.app.data.model.Payment
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentDao {
    @Query("SELECT * FROM payments ORDER BY timestamp DESC")
    fun getAllPayments(): Flow<List<Payment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: Payment)

    @Query("SELECT SUM(amount) FROM payments WHERE status = 'Completed'")
    fun getTotalRevenue(): Flow<Double?>
}
