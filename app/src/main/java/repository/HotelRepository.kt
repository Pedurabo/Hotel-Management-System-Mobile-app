package repository

import com.hotelmanagement.app.data.model.Room
import com.hotelmanagement.app.data.model.Guest
import com.hotelmanagement.app.data.model.Booking

object HotelRepository {

    val rooms = mutableListOf(
        Room(1,"101","Single",50.0,true),
        Room(2,"102","Double",80.0,false),
        Room(3,"103","Suite",120.0,true)
    )

    val guests = mutableListOf(
        Guest(1,"John Doe","0700000000"),
        Guest(2,"Jane Smith","0711111111")
    )

    val bookings = mutableListOf<Booking>()

}
