package com.hotelmanagement.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hotelmanagement.app.data.model.Booking
import com.hotelmanagement.app.data.model.Feedback
import com.hotelmanagement.app.data.model.RoomOrder
import com.hotelmanagement.app.utils.NotificationHelper
import com.hotelmanagement.app.viewmodel.HotelViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuestServiceScreen(
    viewModel: HotelViewModel,
    onNavigateToMenu: () -> Unit
) {
    val context = LocalContext.current
    val bookings by viewModel.bookings.collectAsState()
    val allOrders by viewModel.allOrders.collectAsState()
    val notificationHelper = remember { NotificationHelper(context) }
    
    var selectedRoomNumber by remember { mutableStateOf("") }
    var expandedRooms by remember { mutableStateOf(false) }
    
    val guestBooking = remember(bookings, selectedRoomNumber) {
        bookings.find { it.roomNumber == selectedRoomNumber }
    }

    val guestOrders = remember(allOrders, selectedRoomNumber) {
        allOrders.filter { it.roomNumber == selectedRoomNumber }
    }

    // Monitor for order status changes and show notification
    LaunchedEffect(allOrders) {
        guestOrders.forEach { order ->
            if (order.status == "Ready" || order.status == "Delivered") {
                notificationHelper.showOrderStatusNotification(
                    "Service Update - Room $selectedRoomNumber",
                    "Your order for '${order.items}' is now ${order.status.lowercase()}"
                )
            }
        }
    }

    var showFeedbackDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    if (showFeedbackDialog) {
        FeedbackDialog(
            onDismiss = { showFeedbackDialog = false },
            onSubmit = { rating, comment ->
                scope.launch {
                    viewModel.submitFeedback(
                        Feedback(
                            guestName = guestBooking?.guestName ?: "Guest",
                            roomNumber = selectedRoomNumber,
                            rating = rating,
                            comment = comment,
                            serviceType = "Overall"
                        )
                    )
                }
                showFeedbackDialog = false
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Guest Services") })
        },
        floatingActionButton = {
            if (selectedRoomNumber.isNotEmpty()) {
                FloatingActionButton(onClick = { showFeedbackDialog = true }) {
                    Icon(Icons.Default.RateReview, contentDescription = "Feedback")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            ExposedDropdownMenuBox(
                expanded = expandedRooms,
                onExpandedChange = { expandedRooms = !expandedRooms },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = if (selectedRoomNumber.isEmpty()) "Identify Your Room" else "Room $selectedRoomNumber",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Active Booking") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedRooms) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expandedRooms,
                    onDismissRequest = { expandedRooms = false }
                ) {
                    bookings.forEach { booking ->
                        DropdownMenuItem(
                            text = { Text("Room ${booking.roomNumber} - ${booking.guestName}") },
                            onClick = {
                                selectedRoomNumber = booking.roomNumber
                                expandedRooms = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (selectedRoomNumber.isNotEmpty()) {
                Text(
                    text = "How can we help you, ${guestBooking?.guestName ?: "Guest"}?",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    ServiceCard(title = "Restaurant", icon = Icons.Default.Restaurant, modifier = Modifier.weight(1f), onClick = onNavigateToMenu)
                    ServiceCard(title = "Housekeeping", icon = Icons.Default.CleaningServices, modifier = Modifier.weight(1f), onClick = {
                        scope.launch {
                            viewModel.createRoomOrder(RoomOrder(roomNumber = selectedRoomNumber, guestName = guestBooking?.guestName ?: "Guest", items = "Cleaning Request", totalAmount = 0.0, type = "Housekeeping"))
                        }
                    })
                }
                
                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    ServiceCard(title = "Maintenance", icon = Icons.Default.Build, modifier = Modifier.weight(1f), onClick = {
                        scope.launch {
                            viewModel.createRoomOrder(RoomOrder(roomNumber = selectedRoomNumber, guestName = guestBooking?.guestName ?: "Guest", items = "Maintenance Report", totalAmount = 0.0, type = "Maintenance"))
                        }
                    })
                    ServiceCard(title = "Reception", icon = Icons.Default.SupportAgent, modifier = Modifier.weight(1f), onClick = { /* Support */ })
                }

                Spacer(modifier = Modifier.height(32.dp))

                Text(text = "Track Status", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))

                if (guestOrders.isEmpty()) {
                    Text("No active requests", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(guestOrders) { order ->
                            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))) {
                                ListItem(
                                    headlineContent = { Text(order.items) },
                                    supportingContent = { 
                                        Column {
                                            Text("Status: ${order.status}")
                                            if (order.status == "Preparing" || order.status == "Pending") {
                                                LinearProgressIndicator(
                                                    progress = { if (order.status == "Preparing") 0.6f else 0.2f },
                                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                                )
                                            }
                                        }
                                    },
                                    leadingContent = { 
                                        Icon(
                                            imageVector = when(order.type) {
                                                "Restaurant" -> Icons.Default.Restaurant
                                                "Housekeeping" -> Icons.Default.CleaningServices
                                                else -> Icons.Default.Build
                                            },
                                            contentDescription = null
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Please select your room to access services", style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

@Composable
fun FeedbackDialog(onDismiss: () -> Unit, onSubmit: (Int, String) -> Unit) {
    var rating by remember { mutableIntStateOf(5) }
    var comment by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("How was our service?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    repeat(5) { index ->
                        IconButton(onClick = { rating = index + 1 }) {
                            Icon(
                                imageVector = if (index < rating) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = null,
                                tint = if (index < rating) Color(0xFFFFC107) else Color.Gray,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("Your comments (optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSubmit(rating, comment) }) { Text("Submit Feedback") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun ServiceCard(title: String, icon: ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(modifier = modifier.height(120.dp).clickable(onClick = onClick), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(32.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = title, style = MaterialTheme.typography.labelLarge)
        }
    }
}
