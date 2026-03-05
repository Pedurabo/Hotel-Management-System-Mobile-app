package com.hotelmanagement.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.hotelmanagement.app.data.model.Booking
import com.hotelmanagement.app.data.model.Room
import com.hotelmanagement.app.data.model.RoomOrder
import com.hotelmanagement.app.viewmodel.HotelViewModel
import com.hotelmanagement.app.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomManagementScreen(viewModel: HotelViewModel) {
    val rooms by viewModel.rooms.collectAsState()
    val bookings by viewModel.bookings.collectAsState()
    val orders by viewModel.allOrders.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    
    var selectedFilter by remember { mutableStateOf("All") }
    var showCheckInDialog by remember { mutableStateOf<Room?>(null) }
    var showCheckoutDialog by remember { mutableStateOf<Booking?>(null) }
    var showReceipt by remember { mutableStateOf<Booking?>(null) }

    val filteredRooms = when (selectedFilter) {
        "Available" -> rooms.filter { it.available && !it.needsMaintenance }
        "Occupied" -> rooms.filter { !it.available }
        "Maintenance" -> rooms.filter { it.needsMaintenance }
        else -> rooms
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Room Management") },
                actions = {
                    IconButton(onClick = { viewModel.refreshAllData() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            // Status Summary
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatusBadge("All", rooms.size, selectedFilter == "All") { selectedFilter = "All" }
                StatusBadge("Available", rooms.count { it.available && !it.needsMaintenance }, selectedFilter == "Available") { selectedFilter = "Available" }
                StatusBadge("Occupied", rooms.count { !it.available }, selectedFilter == "Occupied") { selectedFilter = "Occupied" }
                StatusBadge("Alerts", rooms.count { it.needsMaintenance }, selectedFilter == "Maintenance") { selectedFilter = "Maintenance" }
            }

            if (rooms.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredRooms) { room ->
                        RoomCard(
                            room = room,
                            onClick = { 
                                if (room.available && !room.needsMaintenance) {
                                    showCheckInDialog = room
                                } else if (!room.available) {
                                    val booking = bookings.find { it.roomNumber == room.number }
                                    showCheckoutDialog = booking
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    // Check-in Dialog
    showCheckInDialog?.let { room ->
        CheckInDialog(
            room = room,
            onDismiss = { showCheckInDialog = null },
            onConfirm = { name, phone ->
                viewModel.createBooking(name, phone, room.number)
                showCheckInDialog = null
            }
        )
    }

    // Checkout Dialog
    showCheckoutDialog?.let { booking ->
        val roomOrders = orders.filter { it.roomNumber == booking.roomNumber && it.guestName == booking.guestName }
        val room = rooms.find { it.number == booking.roomNumber }
        
        CheckoutDialog(
            booking = booking,
            room = room,
            orders = roomOrders,
            onDismiss = { showCheckoutDialog = null },
            onConfirm = {
                viewModel.checkoutRoom(booking)
                showCheckoutDialog = null
                showReceipt = booking.copy(totalAmount = (room?.price ?: 0.0) + roomOrders.sumOf { it.totalAmount })
            }
        )
    }

    // Receipt Delivery Dialog
    showReceipt?.let { receipt ->
        ReceiptDialog(
            booking = receipt,
            orders = orders.filter { it.roomNumber == receipt.roomNumber && it.guestName == receipt.guestName },
            onDismiss = { showReceipt = null }
        )
    }

    // Error Snackbar
    if (uiState is UiState.Error) {
        val message = (uiState as UiState.Error).message
        LaunchedEffect(uiState) {
            println("Error: $message")
            viewModel.clearError()
        }
    }
}

@Composable
fun CheckoutDialog(
    booking: Booking,
    room: Room?,
    orders: List<RoomOrder>,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Checkout: Room ${booking.roomNumber}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Guest: ${booking.guestName}", fontWeight = FontWeight.Bold)
                HorizontalDivider()
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Room Charges (${room?.type ?: "N/A"})")
                    Text("$${room?.price ?: 0.0}")
                }
                
                if (orders.isNotEmpty()) {
                    Text("Service Orders:", style = MaterialTheme.typography.labelMedium)
                    orders.forEach { order ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("- ${order.items}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            Text("$${order.totalAmount}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                
                HorizontalDivider()
                val total = (room?.price ?: 0.0) + orders.sumOf { it.totalAmount }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total Amount", fontWeight = FontWeight.Bold)
                    Text("$${total}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }
        },
        confirmButton = {
            Button(onClick = onConfirm) {
                Text("Confirm Checkout")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Back")
            }
        }
    )
}

@Composable
fun ReceiptDialog(
    booking: Booking,
    orders: List<RoomOrder>,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text("Checkout Successful")
            }
        },
        text = {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("GRAND PLAZA HOTEL", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                    Text("Official Receipt", style = MaterialTheme.typography.labelSmall, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Guest: ${booking.guestName}")
                    Text("Room: ${booking.roomNumber}")
                    Text("Date: ${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault()).format(java.util.Date())}")
                    
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    
                    orders.forEach { order ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(order.items, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            Text("$${order.totalAmount}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("TOTAL PAID", fontWeight = FontWeight.Bold)
                        Text("$${booking.totalAmount}", fontWeight = FontWeight.Bold)
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Thank you for staying with us!", style = MaterialTheme.typography.labelSmall, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text("Close & Deliver Receipt")
            }
        }
    )
}

@Composable
fun StatusBadge(label: String, count: Int, isSelected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = isSelected,
        onClick = onClick,
        label = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(label)
                Spacer(modifier = Modifier.width(4.dp))
                Badge(containerColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primaryContainer) {
                    Text(count.toString())
                }
            }
        }
    )
}

@Composable
fun RoomCard(room: Room, onClick: () -> Unit) {
    val statusColor = when {
        room.needsMaintenance -> MaterialTheme.colorScheme.error
        !room.available -> MaterialTheme.colorScheme.secondary
        else -> Color(0xFF4CAF50) // Success Green
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = room.number,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(statusColor, shape = CircleShape)
                )
            }
            Text(text = room.type, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "$${room.price}/night",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            val (statusText, icon) = when {
                room.needsMaintenance -> "Maintenance" to Icons.Default.Warning
                !room.available -> "Occupied" to Icons.Default.Person
                else -> "Available" to Icons.Default.CheckCircle
            }
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = statusColor)
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = statusText, style = MaterialTheme.typography.labelSmall, color = statusColor)
            }
        }
    }
}
