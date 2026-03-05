package com.hotelmanagement.app.data.dao

import androidx.room.*
import com.hotelmanagement.app.data.model.Booking
import com.hotelmanagement.app.data.model.Guest
import com.hotelmanagement.app.data.model.Room
import kotlinx.coroutines.flow.Flow

@Dao
interface HotelDao {

    // Rooms
    @Query("SELECT * FROM rooms")
    fun getAllRooms(): Flow<List<Room>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoom(room: Room)

    @Update
    suspend fun updateRoom(room: Room)

    @Query("SELECT * FROM rooms WHERE number = :roomNumber LIMIT 1")
    suspend fun getRoomByNumber(roomNumber: String): Room?

    @Query("UPDATE rooms SET needsMaintenance = :needsMaintenance WHERE number = :roomNumber")
    suspend fun updateMaintenanceStatus(roomNumber: String, needsMaintenance: Boolean)

    // Guests
    @Query("SELECT * FROM guests")
    fun getAllGuests(): Flow<List<Guest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGuest(guest: Guest): Long

    @Delete
    suspend fun deleteGuest(guest: Guest)

    @Query("SELECT * FROM guests WHERE id = :guestId")
    suspend fun getGuestById(guestId: Int): Guest?

    // Bookings
    @Query("SELECT * FROM bookings")
    fun getAllBookings(): Flow<List<Booking>>

    @Query("SELECT * FROM bookings WHERE guestName = :guestName")
    fun getBookingsByGuestName(guestName: String): Flow<List<Booking>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: Booking)

    @Update
    suspend fun updateBooking(booking: Booking)

    @Delete
    suspend fun deleteBooking(booking: Booking)
}
