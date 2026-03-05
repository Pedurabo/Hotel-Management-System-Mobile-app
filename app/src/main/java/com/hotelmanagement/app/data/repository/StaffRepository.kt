package com.hotelmanagement.app.data.repository

import com.hotelmanagement.app.data.dao.StaffDao
import com.hotelmanagement.app.data.dao.ShiftDao
import com.hotelmanagement.app.data.model.Staff
import com.hotelmanagement.app.data.model.ShiftLog
import kotlinx.coroutines.flow.Flow

class StaffRepository(
    private val staffDao: StaffDao,
    private val shiftDao: ShiftDao
) {
    val allStaff: Flow<List<Staff>> = staffDao.getAllStaff()
    val allShiftLogs: Flow<List<ShiftLog>> = shiftDao.getAllShiftLogs()

    fun getStaffByRole(role: String): Flow<List<Staff>> = staffDao.getStaffByRole(role)

    suspend fun addStaff(staff: Staff) {
        staffDao.insertStaff(staff)
    }

    suspend fun updateStaff(staff: Staff) {
        staffDao.updateStaff(staff)
    }

    suspend fun deleteStaff(staff: Staff) {
        staffDao.deleteStaff(staff)
    }

    suspend fun updateStaffStatus(staffId: Int, status: String) {
        staffDao.updateStaffStatus(staffId, status)
    }

    // Shift operations
    suspend fun clockIn(staffId: Int) {
        val activeShift = shiftDao.getActiveShift(staffId)
        if (activeShift == null) {
            shiftDao.insertShiftLog(
                ShiftLog(
                    staffId = staffId,
                    checkInTime = System.currentTimeMillis(),
                    status = "In Progress"
                )
            )
        }
    }

    suspend fun clockOut(staffId: Int) {
        val activeShift = shiftDao.getActiveShift(staffId)
        activeShift?.let {
            val checkOutTime = System.currentTimeMillis()
            val durationMillis = checkOutTime - it.checkInTime
            val hours = durationMillis.toDouble() / (1000 * 60 * 60)
            
            shiftDao.updateShiftLog(
                it.copy(
                    checkOutTime = checkOutTime,
                    totalHours = hours,
                    status = "Completed"
                )
            )
        }
    }

    suspend fun getActiveShift(staffId: Int): ShiftLog? = shiftDao.getActiveShift(staffId)
    
    fun getShiftLogsByStaff(staffId: Int): Flow<List<ShiftLog>> = shiftDao.getShiftLogsByStaff(staffId)
}
