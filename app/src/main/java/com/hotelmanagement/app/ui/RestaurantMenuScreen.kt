package com.hotelmanagement.app.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hotelmanagement.app.data.model.MenuItem
import com.hotelmanagement.app.viewmodel.BarViewModel
import com.hotelmanagement.app.viewmodel.HotelViewModel
import com.hotelmanagement.app.viewmodel.KitchenViewModel
import com.hotelmanagement.app.ui.theme.success

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RestaurantMenuScreen(
    kitchenViewModel: KitchenViewModel,
    barViewModel: BarViewModel,
    hotelViewModel: HotelViewModel,
    onOrderPlaced: () -> Unit
) {
    val kitchenItems by kitchenViewModel.menuItems.collectAsState()
    val barItems by barViewModel.barMenuItems.collectAsState()
    val bookings by hotelViewModel.bookings.collectAsState()
    
    val menuItems = remember(kitchenItems, barItems) { kitchenItems + barItems }
    val categories = remember(menuItems) { menuItems.map { it.category }.distinct() }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    
    // Filtering states
    var showOnlyVeg by remember { mutableStateOf(false) }
    var showOnlyGF by remember { mutableStateOf(false) }
    
    val cart = remember { mutableStateMapOf<MenuItem, Int>() }
    var selectedRoomNumber by remember { mutableStateOf("") }
    var expandedRooms by remember { mutableStateOf(false) }
    var specialInstructions by remember { mutableStateOf("") }
    var allergenInfo by remember { mutableStateOf("") }

    val filteredItems = menuItems.filter { item ->
        (selectedCategory == null || item.category == selectedCategory) &&
        (!showOnlyVeg || item.isVegetarian) &&
        (!showOnlyGF || item.isGlutenFree)
    }
    
    val totalAmount = cart.entries.sumOf { it.key.price * it.value }

    Scaffold(
        topBar = {
            LargeTopAppBar(
                title = { 
                    Column {
                        Text("Fine Dining")
                        Text("Experience Excellence", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                actions = {
                    BadgedBox(
                        badge = {
                            if (cart.isNotEmpty()) {
                                Badge { Text(cart.values.sum().toString()) }
                            }
                        }
                    ) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = "Cart")
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            // Room Selection
            Card(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            ) {
                ExposedDropdownMenuBox(
                    expanded = expandedRooms,
                    onExpandedChange = { expandedRooms = !expandedRooms },
                    modifier = Modifier.fillMaxWidth().padding(8.dp)
                ) {
                    OutlinedTextField(
                        value = if (selectedRoomNumber.isEmpty()) "Select Your Room" else "Room $selectedRoomNumber",
                        onValueChange = {},
                        readOnly = true,
                        leadingIcon = { Icon(Icons.Default.Room, contentDescription = null) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedRooms) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        colors = TextFieldDefaults.colors(unfocusedContainerColor = Color.Transparent, focusedContainerColor = Color.Transparent)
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
            }

            // Category and Filter Chips
            Column(modifier = Modifier.fillMaxWidth()) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text("All Cuisine") }
                        )
                    }
                    items(categories) { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                            label = { Text(category) }
                        )
                    }
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = showOnlyVeg,
                        onClick = { showOnlyVeg = !showOnlyVeg },
                        label = { Text("Vegetarian") },
                        leadingIcon = { if (showOnlyVeg) Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                    FilterChip(
                        selected = showOnlyGF,
                        onClick = { showOnlyGF = !showOnlyGF },
                        label = { Text("Gluten Free") },
                        leadingIcon = { if (showOnlyGF) Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                }
            }

            // Menu Items List
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(filteredItems) { item ->
                    LuxuryMenuListItem(
                        item = item,
                        quantity = cart[item] ?: 0,
                        onAdd = { cart[item] = (cart[item] ?: 0) + 1 },
                        onRemove = {
                            val current = cart[item] ?: 0
                            if (current > 1) cart[item] = current - 1 else cart.remove(item)
                        }
                    )
                }
            }

            // Cart Summary and Place Order
            AnimatedVisibility(visible = cart.isNotEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    tonalElevation = 12.dp,
                    shadowElevation = 12.dp,
                    shape = MaterialTheme.shapes.extraLarge.copy(bottomEnd = CornerSize(0.dp), bottomStart = CornerSize(0.dp))
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        OutlinedTextField(
                            value = specialInstructions,
                            onValueChange = { specialInstructions = it },
                            placeholder = { Text("Add special instructions (e.g., Extra spicy, no onions)") },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = MaterialTheme.typography.bodySmall,
                            maxLines = 2
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = allergenInfo,
                            onValueChange = { allergenInfo = it },
                            placeholder = { Text("Allergy information") },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text("Total Investment", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("$${String.format("%.2f", totalAmount)}", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                            Button(
                                onClick = {
                                    val guestName = bookings.find { it.roomNumber == selectedRoomNumber }?.guestName ?: "Guest"
                                    
                                    val barOrderItems = cart.filter { it.key.category in listOf("Cocktail", "Wine", "Spirit") }
                                    val kitchenOrderItems = cart.filter { it.key.category !in listOf("Cocktail", "Wine", "Spirit") }

                                    if (kitchenOrderItems.isNotEmpty()) {
                                        kitchenViewModel.placeOrder(
                                            roomNumber = selectedRoomNumber,
                                            guestName = guestName,
                                            items = kitchenOrderItems.flatMap { entry -> List(entry.value) { entry.key } },
                                            totalAmount = kitchenOrderItems.entries.sumOf { it.key.price * it.value },
                                            specialInstructions = specialInstructions,
                                            allergenInfo = allergenInfo
                                        )
                                    }

                                    if (barOrderItems.isNotEmpty()) {
                                        barViewModel.placeBarOrder(
                                            roomNumber = selectedRoomNumber,
                                            guestName = guestName,
                                            items = barOrderItems.flatMap { entry -> List(entry.value) { entry.key } },
                                            totalAmount = barOrderItems.entries.sumOf { it.key.price * it.value },
                                            specialInstructions = specialInstructions
                                        )
                                    }

                                    onOrderPlaced()
                                },
                                modifier = Modifier.height(56.dp).width(180.dp),
                                shape = MaterialTheme.shapes.medium,
                                enabled = selectedRoomNumber.isNotEmpty()
                            ) {
                                Text("Place Order")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LuxuryMenuListItem(
    item: MenuItem,
    quantity: Int,
    onAdd: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (item.isChefSpecial) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    Text(item.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                
                Text(
                    item.description, 
                    style = MaterialTheme.typography.bodyMedium, 
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (item.isVegetarian) DietaryBadge("VEG", MaterialTheme.colorScheme.success)
                    if (item.isGlutenFree) DietaryBadge("GF", MaterialTheme.colorScheme.tertiary)
                    if (item.spiceLevel > 0) {
                        Row {
                            repeat(item.spiceLevel) {
                                Icon(Icons.Default.Whatshot, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${item.prepTimeMinutes}m", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text("$${String.format("%.2f", item.price)}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold)
            }
            
            Spacer(modifier = Modifier.width(16.dp))

            if (quantity > 0) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    FilledIconButton(onClick = onAdd, shape = CircleShape) {
                        Icon(Icons.Default.Add, contentDescription = "Add")
                    }
                    Text(quantity.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    IconButton(onClick = onRemove) {
                        Icon(Icons.Default.Remove, contentDescription = "Remove")
                    }
                }
            } else {
                Button(
                    onClick = onAdd,
                    shape = MaterialTheme.shapes.medium,
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Text("ADD")
                }
            }
        }
    }
}

@Composable
fun DietaryBadge(text: String, color: Color) {
    Surface(
        color = color.copy(alpha = 0.1f),
        shape = MaterialTheme.shapes.extraSmall,
        border = androidx.compose.foundation.BorderStroke(0.5.dp, color.copy(alpha = 0.5f))
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
            color = color
        )
    }
}
