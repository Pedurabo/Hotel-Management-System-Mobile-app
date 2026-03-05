package com.hotelmanagement.app.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hotelmanagement.app.data.model.HotelConfig
import com.hotelmanagement.app.viewmodel.HotelViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: HotelViewModel) {
    val config by viewModel.hotelConfig.collectAsState()
    val payments by viewModel.allPayments.collectAsState()
    
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("General", "Payments", "Taxes & Fees")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hotel Settings & Config", fontWeight = FontWeight.Bold) },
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

            when (selectedTab) {
                0 -> GeneralSettingsTab(config, viewModel)
                1 -> PaymentHistoryTab(payments)
                2 -> TaxConfigTab(config, viewModel)
            }
        }
    }
}

@Composable
fun GeneralSettingsTab(config: HotelConfig?, viewModel: HotelViewModel) {
    var name by remember(config) { mutableStateOf(config?.name ?: "") }
    var address by remember(config) { mutableStateOf(config?.address ?: "") }
    var contact by remember(config) { mutableStateOf(config?.contact ?: "") }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SettingsHeader("Hotel Branding")
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Hotel Name") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Physical Address") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = contact, onValueChange = { contact = it }, label = { Text("Contact Number") }, modifier = Modifier.fillMaxWidth())
        
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = { 
                config?.let { viewModel.updateHotelConfig(it.copy(name = name, address = address, contact = contact)) }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Branding Settings")
        }
    }
}

@Composable
fun PaymentHistoryTab(payments: List<com.hotelmanagement.app.data.model.Payment>) {
    val totalProcessed = payments.sumOf { it.amount }
    
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Total Processed Volume", style = MaterialTheme.typography.labelMedium)
                Text(String.format("$%.2f", totalProcessed), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
            }
        }
        
        Text("Recent Transactions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(payments.sortedByDescending { it.timestamp }) { payment ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Payments, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(payment.guestName, fontWeight = FontWeight.Bold)
                            Text(payment.paymentMethod, style = MaterialTheme.typography.labelSmall)
                        }
                        Text(String.format("$%.2f", payment.amount), fontWeight = FontWeight.Black)
                    }
                }
            }
        }
    }
}

@Composable
fun TaxConfigTab(config: HotelConfig?, viewModel: HotelViewModel) {
    var taxRate by remember(config) { mutableStateOf(config?.taxRate?.toString() ?: "10.0") }
    var currency by remember(config) { mutableStateOf(config?.currency ?: "$") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SettingsHeader("Financial Configuration")
        OutlinedTextField(value = taxRate, onValueChange = { taxRate = it }, label = { Text("Tax Rate (%)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = currency, onValueChange = { currency = it }, label = { Text("Preferred Currency") }, modifier = Modifier.fillMaxWidth())
        
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = { 
                config?.let { viewModel.updateHotelConfig(it.copy(taxRate = taxRate.toDoubleOrNull() ?: 10.0, currency = currency)) }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Update Financial Config")
        }
    }
}

@Composable
fun SettingsHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(bottom = 8.dp)
    )
    HorizontalDivider()
}
