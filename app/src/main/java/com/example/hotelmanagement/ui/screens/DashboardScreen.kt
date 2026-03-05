package com.example.hotelmanagement.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight

@Composable
fun DashboardScreen() {

    val totalRooms = 20
    val occupiedRooms = 8
    val availableRooms = totalRooms - occupiedRooms
    val totalGuests = 12

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Hotel Dashboard",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        CardStat("Total Rooms", totalRooms.toString())
        CardStat("Occupied Rooms", occupiedRooms.toString())
        CardStat("Available Rooms", availableRooms.toString())
        CardStat("Current Guests", totalGuests.toString())
    }
}

@Composable
fun CardStat(title: String, value: String) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {

        Row(
            modifier = Modifier
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Text(title)
            Text(value, fontWeight = FontWeight.Bold)
        }
    }
}
