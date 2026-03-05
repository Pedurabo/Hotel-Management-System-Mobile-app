package com.hotelmanagement.app

import android.app.Application
import com.hotelmanagement.app.data.HotelDatabase
import com.hotelmanagement.app.data.remote.RetrofitClient
import com.hotelmanagement.app.data.repository.HotelRepository
import com.hotelmanagement.app.data.repository.StaffRepository
import com.hotelmanagement.app.data.worker.SyncWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

class HotelApplication : Application() {

    private val applicationScope = CoroutineScope(SupervisorJob())
    val database by lazy { HotelDatabase.getDatabase(this, applicationScope) }
    val repository by lazy { 
        HotelRepository(
            database.hotelDao(), 
            database.orderDao(),
            database.feedbackDao(),
            RetrofitClient.hotelApiService
        ) 
    }
    
    val staffRepository by lazy { StaffRepository(database.staffDao()) }

    override fun onCreate() {
        super.onCreate()
        // Schedule background data synchronization
        SyncWorker.schedulePeriodicSync(this)
    }
}
