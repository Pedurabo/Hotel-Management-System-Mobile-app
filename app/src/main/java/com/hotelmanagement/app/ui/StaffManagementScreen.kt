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
import com.hotelmanagement.app.data.model.Staff
import com.hotelmanagement.app.data.model.ShiftLog
import com.hotelmanagement.app.viewmodel.StaffViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffManagementScreen(viewModel: StaffViewModel) {
    val staffList by viewModel.allStaff.collectAsState()
    val shiftLogs by viewModel.allShiftLogs.collectAsState()
    
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Staff Roster", "Shift Logs", "Payroll")
    
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Human Resources") },
                actions = {
                    if (selectedTab == 0) {
                        IconButton(onClick = { showAddDialog = true }) {
                            Icon(Icons.Default.PersonAdd, contentDescription = "Add Staff")
                        }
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

            when (selectedTab) {
                0 -> StaffRosterTab(staffList, shiftLogs, viewModel)
                1 -> ShiftLogsTab(shiftLogs, staffList)
                2 -> PayrollTab(staffList, shiftLogs)
            }
        }
    }

    if (showAddDialog) {
        AddStaffDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, role, phone ->
                viewModel.addStaff(Staff(name = name, role = role, phone = phone))
                showAddDialog = false
            }
        )
    }
}

@Composable
fun StaffRosterTab(staffList: List<Staff>, shiftLogs: List<ShiftLog>, viewModel: StaffViewModel) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(staffList) { staff ->
            val activeShift = shiftLogs.find { it.staffId == staff.id && it.status == "In Progress" }
            StaffMemberCard(
                staff = staff,
                isActive = activeShift != null,
                onClockAction = {
                    if (activeShift == null) viewModel.clockIn(staff.id)
                    else viewModel.clockOut(staff.id)
                },
                onStatusChange = { newStatus -> viewModel.updateStaffStatus(staff.id, newStatus) }
            )
        }
    }
}

@Composable
fun ShiftLogsTab(shiftLogs: List<ShiftLog>, staffList: List<Staff>) {
    val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
    
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(shiftLogs.sortedByDescending { it.date }) { log ->
            val staff = staffList.find { it.id == log.staffId }
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.History, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(staff?.name ?: "Unknown", fontWeight = FontWeight.Bold)
                        Text(
                            "In: ${dateFormat.format(Date(log.checkInTime))}",
                            style = MaterialTheme.typography.labelSmall
                        )
                        log.checkOutTime?.let {
                            Text(
                                "Out: ${dateFormat.format(Date(it))}",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                    if (log.status == "Completed") {
                        Text(
                            String.format("%.1f hrs", log.totalHours),
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    } else {
                        Badge(containerColor = MaterialTheme.colorScheme.error) { Text("LIVE") }
                    }
                }
            }
        }
    }
}

@Composable
fun PayrollTab(staffList: List<Staff>, shiftLogs: List<ShiftLog>) {
    val hourlyRate = 15.0 // Base rate for demonstration
    
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Estimated Monthly Payroll", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
        }
        
        items(staffList) { staff ->
            val totalHours = shiftLogs.filter { it.staffId == staff.id && it.status == "Completed" }.sumOf { it.totalHours }
            val amount = totalHours * hourlyRate
            
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(staff.name, fontWeight = FontWeight.Bold)
                        Text("${String.format("%.1f", totalHours)} hours accumulated", style = MaterialTheme.typography.labelSmall)
                    }
                    Text(
                        String.format("$%.2f", amount),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF4CAF50)
                    )
                }
            }
        }
    }
}

@Composable
fun StaffMemberCard(
    staff: Staff,
    isActive: Boolean,
    onClockAction: () -> Unit,
    onStatusChange: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (isActive) Color(0xFF4CAF50) else MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = staff.name.take(1).uppercase(),
                    style = MaterialTheme.typography.titleLarge,
                    color = if (isActive) Color.White else MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(text = staff.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(text = staff.role, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                if (isActive) {
                    Text("Currently Clocked In", style = MaterialTheme.typography.labelSmall, color = Color(0xFF4CAF50), fontWeight = FontWeight.Bold)
                }
            }

            Button(
                onClick = onClockAction,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isActive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                ),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Icon(
                    if (isActive) Icons.Default.Logout else Icons.Default.Login,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (isActive) "Clock Out" else "Clock In", fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun AddStaffDialog(onDismiss: () -> Unit, onConfirm: (String, String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Register New Staff") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") })
                OutlinedTextField(value = role, onValueChange = { role = it }, label = { Text("Role (e.g. Chef, Barman)") })
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number") })
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(name, role, phone) }) { Text("Register") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
