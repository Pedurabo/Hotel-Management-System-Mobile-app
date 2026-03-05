package com.hotelmanagement.app.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hotelmanagement.app.LoginActivity
import com.hotelmanagement.app.viewmodel.HotelViewModel
import com.hotelmanagement.app.ui.theme.success
import com.hotelmanagement.app.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: HotelViewModel,
    onNavigate: (String) -> Unit = {}
) {
    val rooms by viewModel.rooms.collectAsState()
    val guests by viewModel.guests.collectAsState()
    val bookings by viewModel.bookings.collectAsState()
    val userRole by viewModel.userRole.collectAsState()
    val context = LocalContext.current

    val totalRooms = rooms.size
    val occupiedRooms = rooms.count { !it.available }
    val availableRooms = rooms.count { it.available }
    val maintenanceRooms = rooms.count { it.needsMaintenance }
    
    val occupancyRate = if (totalRooms > 0) (occupiedRooms.toFloat() / totalRooms * 100).toInt() else 0

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Column {
                        Text("Grand Plaza", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Control Center", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.refreshAllData() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                    IconButton(onClick = { logout(context) }) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Logout")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.surface)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Hero Occupancy Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.primaryContainer,
                tonalElevation = 4.dp
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Decorative Gradient
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    
                    Column(modifier = Modifier.padding(24.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "$occupancyRate%",
                                    style = MaterialTheme.typography.displayMedium,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Current Occupancy",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.TrendingUp,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        LinearProgressIndicator(
                            progress = { if (totalRooms > 0) occupiedRooms.toFloat() / totalRooms else 0f },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f)
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "$occupiedRooms rooms occupied out of $totalRooms",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            // Status Grid
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatusCard("Available", availableRooms.toString(), Icons.Default.CheckCircle, MaterialTheme.colorScheme.success, Modifier.weight(1f))
                StatusCard("Maintenance", maintenanceRooms.toString(), Icons.Default.Handyman, MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
            }

            // Quick Actions
            Text("Management Overview", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                QuickActionIcon(
                    icon = Icons.Default.AddBusiness, 
                    label = "New Booking", 
                    color = MaterialTheme.colorScheme.secondary, 
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(Screen.CreateBooking.route) }
                )
                QuickActionIcon(
                    icon = Icons.Default.CleaningServices, 
                    label = "Housekeeping", 
                    color = MaterialTheme.colorScheme.tertiary, 
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(Screen.Rooms.route) } // Housekeeping usually manages rooms
                )
                QuickActionIcon(
                    icon = Icons.Default.Restaurant, 
                    label = "Kitchen", 
                    color = MaterialTheme.colorScheme.primary, 
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(Screen.Kitchen.route) }
                )
                QuickActionIcon(
                    icon = Icons.Default.LocalBar, 
                    label = "Bar", 
                    color = MaterialTheme.colorScheme.primary, 
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(Screen.Bar.route) }
                )
            }

            // Recent Bookings
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Arrivals & Departures", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                TextButton(onClick = { onNavigate(Screen.Booking.route) }) {
                    Text("View All")
                }
            }
            
            if (bookings.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth().height(150.dp),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.EventBusy, null, tint = MaterialTheme.colorScheme.outline)
                            Text("No recent activities", color = MaterialTheme.colorScheme.outline)
                        }
                    }
                }
            } else {
                bookings.take(5).forEach { booking ->
                    BookingListItem(booking, onClick = { onNavigate(Screen.Booking.route) })
                }
            }
        }
    }
}

@Composable
fun StatusCard(label: String, value: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun QuickActionIcon(
    icon: ImageVector, 
    label: String, 
    color: Color, 
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.size(56.dp),
            shape = MaterialTheme.shapes.medium,
            color = color.copy(alpha = 0.1f),
            onClick = onClick
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = label, tint = color)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun BookingListItem(
    booking: com.hotelmanagement.app.data.model.Booking,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    booking.guestName.take(1).uppercase(),
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(booking.guestName, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                Text("Room ${booking.roomNumber} • ${booking.checkIn}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            
            if (booking.isCheckedIn) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.success.copy(alpha = 0.1f),
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    Text(
                        "IN",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.success,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

private fun logout(context: Context) {
    val sharedPref = context.getSharedPreferences("hotel_pref", Context.MODE_PRIVATE)
    sharedPref.edit().clear().apply()
    
    val intent = Intent(context, LoginActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
    }
    context.startActivity(intent)
}
