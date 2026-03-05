package com.hotelmanagement.app.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.hotelmanagement.app.data.model.Room
import com.hotelmanagement.app.viewmodel.HotelViewModel
import com.hotelmanagement.app.viewmodel.UiState

enum class RoomFilter { ALL, AVAILABLE, OCCUPIED, MAINTENANCE }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomsScreen(viewModel: HotelViewModel) {
    val rooms by viewModel.rooms.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val userRole by viewModel.userRole.collectAsState()
    val isAdmin = userRole == "admin"
    
    var searchQuery by remember { mutableStateOf("") }
    var isSearchExpanded by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableStateOf(RoomFilter.ALL) }
    var showAddRoomDialog by remember { mutableStateOf(false) }
    var showCheckInDialog by remember { mutableStateOf<Room?>(null) }

    val filteredRooms = remember(rooms, searchQuery, selectedFilter) {
        rooms.filter { room ->
            val matchesSearch = room.number.contains(searchQuery, ignoreCase = true) || 
                              room.type.contains(searchQuery, ignoreCase = true)
            val matchesFilter = when (selectedFilter) {
                RoomFilter.ALL -> true
                RoomFilter.AVAILABLE -> room.available && !room.needsMaintenance
                RoomFilter.OCCUPIED -> !room.available
                RoomFilter.MAINTENANCE -> room.needsMaintenance
            }
            matchesSearch && matchesFilter
        }
    }

    Scaffold(
        floatingActionButton = {
            if (isAdmin) {
                FloatingActionButton(
                    onClick = { showAddRoomDialog = true },
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Room")
                }
            }
        },
        topBar = {
            TopAppBar(
                title = { 
                    if (isSearchExpanded) {
                        TextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search rooms...") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                disabledContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            singleLine = true
                        )
                    } else {
                        Text("Room Management")
                    }
                },
                actions = {
                    IconButton(onClick = { 
                        isSearchExpanded = !isSearchExpanded 
                        if (!isSearchExpanded) searchQuery = ""
                    }) {
                        Icon(
                            imageVector = if (isSearchExpanded) Icons.Default.Close else Icons.Default.Search, 
                            contentDescription = "Search"
                        )
                    }
                    IconButton(onClick = { viewModel.refreshAllData() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            // Filter Chips
            LazyRow(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(RoomFilter.values()) { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { 
                            Text(filter.name.lowercase().replaceFirstChar { it.uppercase() }) 
                        },
                        leadingIcon = if (selectedFilter == filter) {
                            { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null
                    )
                }
            }

            if (filteredRooms.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.MeetingRoom, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.outline)
                        Text(
                            text = if (searchQuery.isEmpty()) "No rooms found" else "No matches found",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredRooms, key = { it.number }) { room ->
                        RoomCard(
                            room = room,
                            onClick = { 
                                if (room.available && !room.needsMaintenance) {
                                    showCheckInDialog = room
                                }
                            },
                            onToggleMaintenance = { viewModel.toggleMaintenanceStatus(room.number) },
                            isAdmin = isAdmin
                        )
                    }
                }
            }
        }
    }

    if (showAddRoomDialog) {
        AddRoomDialog(
            onDismiss = { showAddRoomDialog = false },
            onAddRoom = { number, type, price ->
                viewModel.addRoom(number, type, price)
                showAddRoomDialog = false
            }
        )
    }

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
}

@Composable
fun RoomCard(
    room: Room, 
    onClick: () -> Unit,
    onToggleMaintenance: () -> Unit,
    isAdmin: Boolean
) {
    val statusColor = when {
        room.needsMaintenance -> MaterialTheme.colorScheme.error
        !room.available -> MaterialTheme.colorScheme.secondary
        else -> Color(0xFF4CAF50)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = room.number,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(statusColor, shape = CircleShape)
                )
            }
            Text(text = room.type, style = MaterialTheme.typography.bodySmall)
            Text(
                text = "$${room.price}/night",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            val (statusText, icon) = when {
                room.needsMaintenance -> "Maintenance" to Icons.Default.Warning
                !room.available -> "Occupied" to Icons.Default.Person
                else -> "Available" to Icons.Default.CheckCircle
            }
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(14.dp), tint = statusColor)
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = statusText, style = MaterialTheme.typography.labelSmall, color = statusColor)
            }

            if (isAdmin) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                IconButton(
                    onClick = onToggleMaintenance,
                    modifier = Modifier.align(Alignment.End).size(24.dp)
                ) {
                    Icon(
                        if (room.needsMaintenance) Icons.Default.BuildCircle else Icons.Default.Build,
                        contentDescription = "Maintenance",
                        tint = if (room.needsMaintenance) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AddRoomDialog(
    onDismiss: () -> Unit,
    onAddRoom: (String, String, Double) -> Unit
) {
    var number by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Room") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = number, onValueChange = { number = it }, label = { Text("Room Number") })
                OutlinedTextField(value = type, onValueChange = { type = it }, label = { Text("Room Type") })
                OutlinedTextField(
                    value = price, 
                    onValueChange = { price = it }, 
                    label = { Text("Price per Night") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
        },
        confirmButton = {
            Button(onClick = { 
                val priceVal = price.toDoubleOrNull() ?: 0.0
                if (number.isNotBlank() && type.isNotBlank()) {
                    onAddRoom(number, type, priceVal)
                }
            }) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun CheckInDialog(
    room: Room,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Check-in: Room ${room.number}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Guest Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, phone) },
                enabled = name.isNotBlank() && phone.isNotBlank()
            ) {
                Text("Confirm Check-in")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
