package com.example.hotelmanagement.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.hotelmanagement.repository.HotelRepository

@Composable
fun BookingsListScreen() {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        items(HotelRepository.bookings) { booking ->
            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Booking ID: \")
                    Text("Room: \ (\)")
                    Text("Guest: \ (\)")
                    Text("Date: \")
                }
            }
        }
    }
}
