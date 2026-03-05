package com.hotelmanagement.app.data.remote

import com.hotelmanagement.app.data.model.Booking
import com.hotelmanagement.app.data.model.Guest
import com.hotelmanagement.app.data.model.Room
import retrofit2.http.*

interface HotelApiService {

    @GET("rooms")
    suspend fun getRooms(): List<Room>

    @PATCH("rooms/{number}/availability")
    suspend fun updateRoomAvailability(
        @Path("number") roomNumber: String,
        @Body availability: Map<String, Boolean>
    ): Room

    @GET("guests")
    suspend fun getGuests(): List<Guest>

    @POST("guests")
    suspend fun createGuest(@Body guest: Guest): Guest

    @DELETE("guests/{id}")
    suspend fun deleteGuest(@Path("id") guestId: Int)

    @GET("bookings")
    suspend fun getBookings(): List<Booking>

    @POST("bookings")
    suspend fun createBooking(@Body booking: Booking): Booking
}
