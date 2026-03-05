package com.hotelmanagement.app.data.dao

import androidx.room.*
import com.hotelmanagement.app.data.model.Staff
import kotlinx.coroutines.flow.Flow

@Dao
interface StaffDao {
    @Query("SELECT * FROM staff")
    fun getAllStaff(): Flow<List<Staff>>

    @Query("SELECT * FROM staff WHERE role = :role")
    fun getStaffByRole(role: String): Flow<List<Staff>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStaff(staff: Staff)

    @Update
    suspend fun updateStaff(staff: Staff)

    @Delete
    suspend fun deleteStaff(staff: Staff)

    @Query("UPDATE staff SET status = :status WHERE id = :staffId")
    suspend fun updateStaffStatus(staffId: Int, status: String)
}
