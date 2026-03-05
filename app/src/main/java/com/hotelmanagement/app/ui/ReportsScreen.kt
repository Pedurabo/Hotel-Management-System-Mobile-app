package com.hotelmanagement.app.ui

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hotelmanagement.app.viewmodel.HotelViewModel
import java.text.NumberFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(viewModel: HotelViewModel) {
    val rooms by viewModel.rooms.collectAsState()
    val bookings by viewModel.bookings.collectAsState()
    val orders by viewModel.allOrders.collectAsState()
    val payments by viewModel.allPayments.collectAsState()

    val totalRooms = rooms.size
    val occupiedRooms = rooms.count { !it.available }
    val occupancyRate = if (totalRooms > 0) (occupiedRooms.toFloat() / totalRooms) else 0f

    val totalRevenue = payments.sumOf { it.amount }
    val roomRevenue = payments.filter { p -> bookings.any { b -> b.id == p.bookingId } }.sumOf { it.amount }
    val serviceRevenue = totalRevenue - roomRevenue

    val currencyFormatter = NumberFormat.getCurrencyInstance(Locale.US)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Executive Insights", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { viewModel.refreshAllData() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            item {
                Text(
                    "Financial Summary",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }

            // Advanced Revenue Card with Gradient
            item {
                RevenueHeroCard(
                    totalRevenue = currencyFormatter.format(totalRevenue),
                    roomRev = currencyFormatter.format(roomRevenue),
                    serviceRev = currencyFormatter.format(serviceRevenue)
                )
            }

            // Donut Chart for Revenue Sources
            item {
                RevenueDonutChart(roomRevenue, serviceRevenue)
            }

            item {
                Text(
                    "Operational Health",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            // Occupancy Analytics
            item {
                MetricCard(
                    title = "Occupancy Rate",
                    value = "${(occupancyRate * 100).toInt()}%",
                    subtitle = "$occupiedRooms of $totalRooms rooms currently booked",
                    progress = occupancyRate,
                    icon = Icons.Default.BarChart,
                    color = Color(0xFF673AB7)
                )
            }

            // ADR (Average Daily Rate) - Advanced Metric
            item {
                val adr = if (occupiedRooms > 0) roomRevenue / occupiedRooms else 0.0
                MetricCard(
                    title = "Avg. Daily Rate (ADR)",
                    value = currencyFormatter.format(adr),
                    subtitle = "Average income per occupied room",
                    progress = (adr / 200.0).toFloat().coerceIn(0f, 1f), // Assuming $200 as max for scale
                    icon = Icons.Default.TrendingUp,
                    color = Color(0xFF009688)
                )
            }

            // Maintenance Status
            item {
                val maintenanceCount = rooms.count { it.needsMaintenance }
                MetricCard(
                    title = "Asset Management",
                    value = "$maintenanceCount Rooms",
                    subtitle = if (maintenanceCount > 0) "Maintenance tickets active" else "All assets operational",
                    progress = if (totalRooms > 0) maintenanceCount.toFloat() / totalRooms else 0f,
                    icon = Icons.Default.Handyman,
                    color = if (maintenanceCount > 0) MaterialTheme.colorScheme.error else Color(0xFF4CAF50)
                )
            }
        }
    }
}

@Composable
fun RevenueDonutChart(roomRev: Double, serviceRev: Double) {
    val total = roomRev + serviceRev
    val roomSweep = if (total > 0) (roomRev / total * 360).toFloat() else 0f
    val serviceSweep = if (total > 0) (serviceRev / total * 360).toFloat() else 0f

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(120.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.size(100.dp)) {
                    drawArc(
                        color = Color(0xFF4285F4),
                        startAngle = -90f,
                        sweepAngle = roomSweep,
                        useCenter = false,
                        style = Stroke(width = 25f, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color(0xFF34A853),
                        startAngle = -90f + roomSweep,
                        sweepAngle = serviceSweep,
                        useCenter = false,
                        style = Stroke(width = 25f, cap = StrokeCap.Round)
                    )
                }
                Text(
                    text = "Sources",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.width(32.dp))
            
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ChartLegendItem(Color(0xFF4285F4), "Room Rental")
                ChartLegendItem(Color(0xFF34A853), "Guest Services")
            }
        }
    }
}

@Composable
fun ChartLegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(color))
        Spacer(modifier = Modifier.width(8.dp))
        Text(label, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun RevenueHeroCard(totalRevenue: String, roomRev: String, serviceRev: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.2f),
                            Color.Transparent
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(1000f, 1000f)
                    )
                )
                .padding(28.dp)
        ) {
            Column {
                Text(
                    "TOTAL LIFETIME REVENUE",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
                    letterSpacing = 1.sp
                )
                Text(
                    totalRevenue,
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Accommodations", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f))
                        Text(roomRev, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Amenities", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f))
                        Text(serviceRev, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    subtitle: String,
    progress: Float,
    icon: ImageVector,
    color: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(28.dp))
            }
            
            Spacer(modifier = Modifier.width(20.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black, color = color)
                }
                
                Spacer(modifier = Modifier.height(6.dp))
                
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = color,
                    trackColor = color.copy(alpha = 0.1f)
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
            }
        }
    }
}
