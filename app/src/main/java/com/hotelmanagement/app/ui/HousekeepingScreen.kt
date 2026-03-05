package com.hotelmanagement.app.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hotelmanagement.app.data.model.Room
import com.hotelmanagement.app.viewmodel.HotelViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HousekeepingScreen(viewModel: HotelViewModel) {
    val rooms by viewModel.rooms.collectAsState()
    val roomsNeedingAttention = rooms.filter { it.needsMaintenance || !it.available }
    
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Cleaning Tasks", "All Rooms")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Housekeeping Management", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { viewModel.refreshAllData() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) }
                    )
                }
            }

            if (selectedTab == 0) {
                if (roomsNeedingAttention.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.DoneAll, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color(0xFF4CAF50))
                            Text("All rooms are clean!", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.outline)
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(roomsNeedingAttention) { room ->
                            HousekeepingTaskCard(
                                room = room,
                                onAction = { viewModel.toggleMaintenanceStatus(room.number) }
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(rooms) { room ->
                        HousekeepingRoomRow(room)
                    }
                }
            }
        }
    }
}

@Composable
fun HousekeepingTaskCard(room: Room, onAction: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (room.needsMaintenance) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (room.needsMaintenance) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (room.needsMaintenance) Icons.Default.CleaningServices else Icons.Default.Bed,
                    contentDescription = null,
                    tint = Color.White
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Room ${room.number}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    text = if (room.needsMaintenance) "Priority: Cleaning Required" else "Status: Occupied",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (room.needsMaintenance) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )
            }

            if (room.needsMaintenance) {
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Done")
                }
            }
        }
    }
}

@Composable
fun HousekeepingRoomRow(room: Room) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text("Room ${room.number}", fontWeight = FontWeight.Bold)
            Text(room.type, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
        }
        
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = when {
                room.needsMaintenance -> MaterialTheme.colorScheme.errorContainer
                !room.available -> MaterialTheme.colorScheme.secondaryContainer
                else -> Color(0xFFE8F5E9)
            }
        ) {
            Text(
                text = when {
                    room.needsMaintenance -> "DIRTY"
                    !room.available -> "OCCUPIED"
                    else -> "CLEAN"
                },
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = when {
                    room.needsMaintenance -> MaterialTheme.colorScheme.error
                    !room.available -> MaterialTheme.colorScheme.secondary
                    else -> Color(0xFF2E7D32)
                }
            )
        }
    }
    HorizontalDivider(modifier = Modifier.padding(top = 8.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
}
