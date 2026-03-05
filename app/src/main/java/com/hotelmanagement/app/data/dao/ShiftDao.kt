package com.hotelmanagement.app.data.dao

import androidx.room.*
import com.hotelmanagement.app.data.model.ShiftLog
import kotlinx.coroutines.flow.Flow

@Dao
interface ShiftDao {
    @Query("SELECT * FROM shift_logs ORDER BY date DESC")
    fun getAllShiftLogs(): Flow<List<ShiftLog>>

    @Query("SELECT * FROM shift_logs WHERE staffId = :staffId ORDER BY date DESC")
    fun getShiftLogsByStaff(staffId: Int): Flow<List<ShiftLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShiftLog(log: ShiftLog)

    @Update
    suspend fun updateShiftLog(log: ShiftLog)

    @Query("SELECT * FROM shift_logs WHERE staffId = :staffId AND status = 'In Progress' LIMIT 1")
    suspend fun getActiveShift(staffId: Int): ShiftLog?
}
