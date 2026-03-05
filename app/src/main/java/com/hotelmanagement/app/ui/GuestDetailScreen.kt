package com.hotelmanagement.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hotelmanagement.app.data.model.Booking
import com.hotelmanagement.app.data.model.Guest
import com.hotelmanagement.app.viewmodel.HotelViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuestDetailScreen(
    guestId: Int,
    viewModel: HotelViewModel,
    onBackClick: () -> Unit
) {
    val guests by viewModel.guests.collectAsState()
    val guest = guests.find { it.id == guestId }
    
    // We'll need a way to filter bookings by guest name
    val bookings by viewModel.bookings.collectAsState()
    val guestBookings = remember(guest, bookings) {
        bookings.filter { it.guestName == guest?.name }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Guest Details") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (guest == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Guest not found")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    GuestInfoCard(guest)
                }
                
                item {
                    Text(
                        text = "Booking History",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                
                if (guestBookings.isEmpty()) {
                    item {
                        Text(
                            text = "No booking history found for this guest.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    items(guestBookings) { booking ->
                        BookingHistoryItem(booking)
                    }
                }
            }
        }
    }
}

@Composable
fun GuestInfoCard(guest: Guest) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(32.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Text(text = guest.name, style = MaterialTheme.typography.headlineSmall)
            }
            
            Divider(modifier = Modifier.padding(vertical = 12.dp))
            
            InfoRow(icon = Icons.Default.Phone, text = guest.phone)
            if (guest.email.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                InfoRow(icon = Icons.Default.Email, text = guest.email)
            }
        }
    }
}

@Composable
fun InfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = text, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
fun BookingHistoryItem(booking: Booking) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(text = "Room ${booking.roomNumber}", style = MaterialTheme.typography.titleMedium)
                Text(text = "#${booking.id}", style = MaterialTheme.typography.bodySmall)
            }
            Text(
                text = "${booking.checkIn} to ${booking.checkOut}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
