package com.hotelmanagement.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.hotelmanagement.app.data.model.Staff
import com.hotelmanagement.app.data.model.ShiftLog
import com.hotelmanagement.app.data.repository.StaffRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StaffViewModel(private val repository: StaffRepository) : ViewModel() {

    val allStaff: StateFlow<List<Staff>> = repository.allStaff
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        
    val allShiftLogs: StateFlow<List<ShiftLog>> = repository.allShiftLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addStaff(staff: Staff) {
        viewModelScope.launch {
            repository.addStaff(staff)
        }
    }

    fun updateStaff(staff: Staff) {
        viewModelScope.launch {
            repository.updateStaff(staff)
        }
    }

    fun deleteStaff(staff: Staff) {
        viewModelScope.launch {
            repository.deleteStaff(staff)
        }
    }

    fun updateStaffStatus(staffId: Int, status: String) {
        viewModelScope.launch {
            repository.updateStaffStatus(staffId, status)
        }
    }

    // Shift methods
    fun clockIn(staffId: Int) {
        viewModelScope.launch {
            repository.clockIn(staffId)
        }
    }

    fun clockOut(staffId: Int) {
        viewModelScope.launch {
            repository.clockOut(staffId)
        }
    }

    class Factory(private val repository: StaffRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(StaffViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return StaffViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
