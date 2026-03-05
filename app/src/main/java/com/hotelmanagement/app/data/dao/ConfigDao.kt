package com.hotelmanagement.app.data.dao

import androidx.room.*
import com.hotelmanagement.app.data.model.HotelConfig
import kotlinx.coroutines.flow.Flow

@Dao
interface ConfigDao {
    @Query("SELECT * FROM hotel_config WHERE id = 1")
    fun getConfig(): Flow<HotelConfig?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConfig(config: HotelConfig)

    @Update
    suspend fun updateConfig(config: HotelConfig)
}
