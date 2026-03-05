package com.example.hotelmanagement.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.hotelmanagement.repository.HotelRepository
import java.time.LocalDate

@Composable
fun BookingScreen() {
    var guestName by remember { mutableStateOf("") }
    var guestEmail by remember { mutableStateOf("") }
    var roomId by remember { mutableStateOf("") }
    var bookingDate by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    Column(modifier = Modifier.padding(16.dp)) {
        OutlinedTextField(value = guestName, onValueChange = { guestName = it }, label = { Text("Guest Name") })
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(value = guestEmail, onValueChange = { guestEmail = it }, label = { Text("Guest Email") })
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(value = roomId, onValueChange = { roomId = it }, label = { Text("Room ID") })
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(value = bookingDate, onValueChange = { bookingDate = it }, label = { Text("Booking Date YYYY-MM-DD") })
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = {
            val id = roomId.toIntOrNull() ?: 0
            val date = try { LocalDate.parse(bookingDate) } catch (e: Exception) { LocalDate.now() }
            message = HotelRepository.bookRoom(id, guestName, guestEmail, date)
        }) {
            Text("Book Room")
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(message)
    }
}
