package com.hotelmanagement.app.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.hotelmanagement.app.data.model.MenuItem
import com.hotelmanagement.app.data.model.RoomOrder
import com.hotelmanagement.app.viewmodel.BarViewModel
import com.hotelmanagement.app.ui.theme.success
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarScreen(viewModel: BarViewModel) {
    val orders by viewModel.barOrders.collectAsState()
    val barItems by viewModel.barMenuItems.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    var showStockDialog by remember { mutableStateOf(false) }
    val tabs = listOf("New Orders", "Preparing", "Served")

    val filteredOrders = when (selectedTab) {
        0 -> orders.filter { it.status == "Pending" }
        1 -> orders.filter { it.status == "Preparing" }
        else -> orders.filter { it.status == "Ready" || it.status == "Delivered" }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Column {
                        Text("Signature Bar")
                        Text("Mixology & Spirits", style = MaterialTheme.typography.labelSmall)
                    }
                },
                actions = {
                    IconButton(onClick = { showStockDialog = true }) {
                        Icon(Icons.Default.Inventory, contentDescription = "Manage Stock")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                tabs.forEachIndexed { index, title ->
                    val count = when(index) {
                        0 -> orders.count { it.status == "Pending" }
                        1 -> orders.count { it.status == "Preparing" }
                        else -> orders.count { it.status == "Ready" || it.status == "Delivered" }
                    }
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { 
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(title)
                                if (count > 0) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Badge { Text(count.toString()) }
                                }
                            }
                        }
                    )
                }
            }

            if (filteredOrders.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.LocalBar, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.outline)
                        Text("No active bar orders", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.outline)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(filteredOrders, key = { it.id }) { order ->
                        BarOrderItem(
                            order = order,
                            onUpdateStatus = { newStatus -> 
                                viewModel.updateOrderStatus(order, newStatus)
                            }
                        )
                    }
                }
            }
        }
    }

    if (showStockDialog) {
        BarStockDialog(
            menuItems = barItems,
            onUpdateStock = { item, newStock -> viewModel.updateStock(item.id, newStock) },
            onDismiss = { showStockDialog = false }
        )
    }
}

@Composable
fun BarStockDialog(
    menuItems: List<MenuItem>,
    onUpdateStock: (MenuItem, Int) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth().fillMaxHeight(0.8f),
            shape = MaterialTheme.shapes.large,
            tonalElevation = 8.dp
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "Bar Inventory",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))

                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(menuItems) { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.name, style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    "Stock: ${item.stockCount}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (item.stockCount < 5) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { onUpdateStock(item, (item.stockCount - 1).coerceAtLeast(0)) }) {
                                    Icon(Icons.Default.Remove, contentDescription = null)
                                }
                                Text(item.stockCount.toString(), modifier = Modifier.padding(horizontal = 8.dp))
                                IconButton(onClick = { onUpdateStock(item, item.stockCount + 1) }) {
                                    Icon(Icons.Default.Add, contentDescription = null)
                                }
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    }
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End).padding(top = 16.dp)
                ) {
                    Text("Close")
                }
            }
        }
    }
}

@Composable
fun BarOrderItem(order: RoomOrder, onUpdateStatus: (String) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ROOM ${order.roomNumber}", 
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = order.guestName, 
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
                Text(
                    text = timeFormat.format(Date(order.timestamp)),
                    style = MaterialTheme.typography.labelMedium
                )
            }
            
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
            
            Text(
                text = "DRINKS",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = order.items, 
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            
            if (order.specialInstructions.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Notes: ${order.specialInstructions}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                when (order.status) {
                    "Pending" -> {
                        Button(onClick = { onUpdateStatus("Preparing") }) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("START MIXING")
                        }
                    }
                    "Preparing" -> {
                        Button(
                            onClick = { onUpdateStatus("Ready") },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.success)
                        ) {
                            Icon(Icons.Default.Done, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("MARK AS READY")
                        }
                    }
                }
            }
        }
    }
}
