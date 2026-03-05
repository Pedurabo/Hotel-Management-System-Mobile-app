package com.hotelmanagement.app.data.dao

import androidx.room.*
import com.hotelmanagement.app.data.model.Feedback
import kotlinx.coroutines.flow.Flow

@Dao
interface FeedbackDao {
    @Query("SELECT * FROM feedback ORDER BY timestamp DESC")
    fun getAllFeedback(): Flow<List<Feedback>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedback(feedback: Feedback)

    @Query("SELECT AVG(rating) FROM feedback WHERE serviceType = :serviceType")
    suspend fun getAverageRating(serviceType: String): Double
}
