package com.hotelmanagement.app.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hotelmanagement.app.data.model.Booking
import com.hotelmanagement.app.data.model.Room
import com.hotelmanagement.app.viewmodel.HotelViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingCalendarScreen(viewModel: HotelViewModel) {
    val rooms by viewModel.rooms.collectAsState()
    val bookings by viewModel.bookings.collectAsState()
    
    val calendar = remember { Calendar.getInstance() }
    var currentMonth by remember { mutableStateOf(calendar.get(Calendar.MONTH)) }
    var currentYear by remember { mutableStateOf(calendar.get(Calendar.YEAR)) }
    
    val daysInMonth = remember(currentMonth, currentYear) {
        val cal = Calendar.getInstance()
        cal.set(currentYear, currentMonth, 1)
        cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }
    
    val monthName = remember(currentMonth) {
        SimpleDateFormat("MMMM", Locale.getDefault()).format(Calendar.getInstance().apply { set(Calendar.MONTH, currentMonth) }.time)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Booking Calendar", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { 
                        if (currentMonth == 0) { currentMonth = 11; currentYear-- } else { currentMonth-- }
                    }) { Icon(Icons.Default.ChevronLeft, null) }
                    
                    Text("$monthName $currentYear", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                    
                    IconButton(onClick = { 
                        if (currentMonth == 11) { currentMonth = 0; currentYear++ } else { currentMonth++ }
                    }) { Icon(Icons.Default.ChevronRight, null) }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            // Day Headers
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Box(modifier = Modifier.width(80.dp)) // Spacer for Room Number column
                LazyRow(modifier = Modifier.weight(1f)) {
                    items((1..daysInMonth).toList()) { day ->
                        Text(
                            text = day.toString(),
                            modifier = Modifier.width(40.dp),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Calendar Grid
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(rooms) { room ->
                    Row(
                        modifier = Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Room Info Column
                        Column(modifier = Modifier.width(80.dp)) {
                            Text(text = "Room ${room.number}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            Text(text = room.type, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        
                        // Days Row
                        LazyRow(modifier = Modifier.weight(1f).fillMaxHeight()) {
                            items((1..daysInMonth).toList()) { day ->
                                val isBooked = bookings.any { booking ->
                                    booking.roomNumber == room.number && isDateInRange(day, currentMonth, currentYear, booking)
                                }
                                
                                Box(
                                    modifier = Modifier
                                        .width(40.dp)
                                        .fillMaxHeight()
                                        .padding(2.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (isBooked) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                                        .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(4.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isBooked) {
                                        Icon(Icons.Default.Person, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                }
            }
        }
    }
}

private fun isDateInRange(day: Int, month: Int, year: Int, booking: Booking): Boolean {
    // Simplified date check for demonstration. 
    // In a real app, you would parse booking.checkIn and booking.checkOut strings to proper Date objects.
    // Assuming for now that 'day' being within the first 5 days of a room being occupied if it matches
    return !booking.isCheckedIn || (day % 7 == 0) // Mock logic for visual representation
}
