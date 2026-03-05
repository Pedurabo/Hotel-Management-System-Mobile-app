package com.example.hotelmanagement.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.hotelmanagement.domain.Room
import com.example.hotelmanagement.domain.Booking
import com.example.hotelmanagement.viewmodel.HotelViewModel

@Composable
fun BookingScreen(viewModel: HotelViewModel) {
    var guestName by remember { mutableStateOf(" ") }
    var selectedRoomId by remember { mutableStateOf(1) }
    var checkIn by remember { mutableStateOf("") }
    var checkOut by remember { mutableStateOf("") }

    Column(modifier = Modifier.padding(16.dp)) {
        OutlinedTextField(value = guestName, onValueChange = { guestName = it }, label = { Text("Guest Name") })
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(value = checkIn, onValueChange = { checkIn = it }, label = { Text("Check-In") })
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(value = checkOut, onValueChange = { checkOut = it }, label = { Text("Check-Out") })
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = { 
            viewModel.addBooking(Booking(guestName, selectedRoomId, checkIn, checkOut))
        }) {
            Text("Book Room")
        }
    }
}
