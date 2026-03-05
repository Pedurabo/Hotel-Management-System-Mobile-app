package com.hotelmanagement.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hotelmanagement.app.viewmodel.HotelViewModel
import com.hotelmanagement.app.viewmodel.UiState
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(viewModel: HotelViewModel, onBookingCreated: () -> Unit) {
    val rooms by viewModel.rooms.collectAsState()
    val availableRooms = remember(rooms) { 
        rooms.filter { it.available && !it.needsMaintenance } 
    }

    var guestName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var selectedRoomNumber by remember { mutableStateOf("") }
    var checkIn by remember { mutableStateOf("") }
    var checkOut by remember { mutableStateOf("") }

    var guestNameError by remember { mutableStateOf(false) }
    var phoneError by remember { mutableStateOf(false) }
    var roomError by remember { mutableStateOf(false) }

    val uiState by viewModel.uiState.collectAsState()
    
    val datePickerState = rememberDatePickerState()
    var showDatePicker by remember { mutableStateOf(false) }
    var selectingCheckIn by remember { mutableStateOf(true) }
    
    var expandedRooms by remember { mutableStateOf(false) }

    LaunchedEffect(uiState) {
        if (uiState is UiState.Success) {
            onBookingCreated()
            viewModel.clearError()
        }
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(millis))
                        if (selectingCheckIn) {
                            checkIn = date
                        } else {
                            checkOut = date
                        }
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("New Booking") },
                navigationIcon = {
                    IconButton(onClick = onBookingCreated) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            OutlinedTextField(
                value = guestName,
                onValueChange = { 
                    guestName = it
                    guestNameError = it.isBlank()
                },
                label = { Text("Guest Name *") },
                isError = guestNameError,
                supportingText = { if (guestNameError) Text("Name is required") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            OutlinedTextField(
                value = phone,
                onValueChange = { 
                    phone = it
                    phoneError = it.isBlank()
                },
                label = { Text("Phone Number *") },
                isError = phoneError,
                supportingText = { if (phoneError) Text("Phone number is required") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            // Room Selection Dropdown
            ExposedDropdownMenuBox(
                expanded = expandedRooms,
                onExpandedChange = { expandedRooms = !expandedRooms },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = if (selectedRoomNumber.isEmpty()) "Select Available Room" else "Room $selectedRoomNumber",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Room *") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedRooms) },
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    isError = roomError,
                    supportingText = { if (roomError) Text("Please select a room") }
                )
                
                ExposedDropdownMenu(
                    expanded = expandedRooms,
                    onDismissRequest = { expandedRooms = false }
                ) {
                    if (availableRooms.isEmpty()) {
                        DropdownMenuItem(
                            text = { Text("No rooms available") },
                            onClick = { expandedRooms = false },
                            enabled = false
                        )
                    } else {
                        availableRooms.forEach { room ->
                            DropdownMenuItem(
                                text = { Text("Room ${room.number} (${room.type}) - $${room.price}") },
                                onClick = {
                                    selectedRoomNumber = room.number
                                    roomError = false
                                    expandedRooms = false
                                }
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = checkIn,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Check-In Date") },
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = { 
                        IconButton(onClick = { 
                            selectingCheckIn = true
                            showDatePicker = true 
                        }) {
                            Icon(Icons.Default.DateRange, contentDescription = null)
                        }
                    }
                )
                // Add an invisible clickable layer over the text field
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable {
                            selectingCheckIn = true
                            showDatePicker = true
                        }
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = checkOut,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Check-Out Date") },
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = { 
                        IconButton(onClick = { 
                            selectingCheckIn = false
                            showDatePicker = true 
                        }) {
                            Icon(Icons.Default.DateRange, contentDescription = null)
                        }
                    }
                )
                // Add an invisible clickable layer over the text field
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable {
                            selectingCheckIn = false
                            showDatePicker = true
                        }
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            
            Button(
                onClick = {
                    guestNameError = guestName.isBlank()
                    phoneError = phone.isBlank()
                    roomError = selectedRoomNumber.isBlank()

                    if (!guestNameError && !phoneError && !roomError) {
                        viewModel.createBooking(
                            guestName = guestName,
                            phone = phone,
                            roomNumber = selectedRoomNumber,
                            checkIn = checkIn,
                            checkOut = checkOut
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = uiState !is UiState.Loading
            ) {
                if (uiState is UiState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Confirm Booking")
                }
            }

            if (uiState is UiState.Error) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = (uiState as UiState.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
