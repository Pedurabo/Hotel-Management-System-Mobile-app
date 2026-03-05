package com.hotelmanagement.app.ui

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hotelmanagement.app.data.model.Booking
import com.hotelmanagement.app.data.model.Room
import com.hotelmanagement.app.viewmodel.HotelViewModel
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingDetailScreen(
    bookingId: Int,
    viewModel: HotelViewModel,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val bookings by viewModel.bookings.collectAsState()
    val rooms by viewModel.rooms.collectAsState()
    
    val booking = bookings.find { it.id == bookingId }
    val room = rooms.find { it.number == booking?.roomNumber }

    val nights = remember(booking) {
        if (booking == null || booking.checkIn.isEmpty() || booking.checkOut.isEmpty()) 1L
        else {
            try {
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val d1 = sdf.parse(booking.checkIn)
                val d2 = sdf.parse(booking.checkOut)
                val diff = d2?.time?.minus(d1?.time ?: 0) ?: 0
                val days = TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS)
                if (days <= 0) 1L else days
            } catch (e: Exception) {
                1L
            }
        }
    }

    val totalAmount = (room?.price ?: 0.0) * nights

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Booking Details") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (booking == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Booking not found")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Summary", style = MaterialTheme.typography.titleLarge)
                            
                            Spacer(modifier = Modifier.weight(1f))
                            
                            if (booking.isCheckedIn) {
                                SuggestionChip(
                                    onClick = { },
                                    label = { Text("Checked-In") },
                                    colors = SuggestionChipDefaults.suggestionChipColors(
                                        containerColor = Color(0xFF4CAF50).copy(alpha = 0.1f),
                                        labelColor = Color(0xFF4CAF50)
                                    )
                                )
                            }
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                        
                        DetailRow("Guest", booking.guestName)
                        DetailRow("Room", "Room ${booking.roomNumber} (${room?.type ?: "N/A"})")
                        DetailRow("Check-In", booking.checkIn)
                        DetailRow("Check-Out", booking.checkOut)
                        DetailRow("Stay Duration", "$nights nights")
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Total Amount", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "$${String.format("%.2f", totalAmount)}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                if (!booking.isCheckedIn) {
                    Button(
                        onClick = { viewModel.checkInGuest(booking) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Check-In Guest")
                    }
                }

                Button(
                    onClick = { 
                        generateAndPrintReceipt(context, booking, room, nights, totalAmount)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Icon(Icons.Default.Receipt, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Print Receipt")
                }
                
                OutlinedButton(
                    onClick = {
                        viewModel.checkoutRoom(booking)
                        onBackClick()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Checkout Now")
                }
            }
        }
    }
}

private fun generateAndPrintReceipt(
    context: Context,
    booking: Booking,
    room: Room?,
    nights: Long,
    totalAmount: Double
) {
    val webView = WebView(context)
    val htmlContent = """
        <html>
            <style>
                body { font-family: sans-serif; padding: 20px; }
                h1 { color: #2196F3; }
                .row { display: flex; justify-content: space-between; margin-bottom: 10px; }
                .footer { margin-top: 30px; border-top: 1px solid #ccc; padding-top: 10px; text-align: right; }
            </style>
            <body>
                <h1>Hotel Management Receipt</h1>
                <div class="row"><span>Guest Name:</span> <b>${booking.guestName}</b></div>
                <div class="row"><span>Room Number:</span> <b>${booking.roomNumber}</b></div>
                <div class="row"><span>Room Type:</span> <b>${room?.type ?: "Standard"}</b></div>
                <div class="row"><span>Check-In:</span> <b>${booking.checkIn}</b></div>
                <div class="row"><span>Check-Out:</span> <b>${booking.checkOut}</b></div>
                <div class="row"><span>Stay Duration:</span> <b>$nights nights</b></div>
                <div class="footer">
                    <h2>Total Amount: $${String.format("%.2f", totalAmount)}</h2>
                </div>
            </body>
        </html>
    """.trimIndent()

    webView.webViewClient = object : WebViewClient() {
        override fun onPageFinished(view: WebView, url: String) {
            val printManager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
            val jobName = "Hotel_Receipt_${booking.guestName}"
            val printAdapter = webView.createPrintDocumentAdapter(jobName)
            printManager.print(jobName, printAdapter, PrintAttributes.Builder().build())
        }
    }
    webView.loadDataWithBaseURL(null, htmlContent, "text/HTML", "UTF-8", null)
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
    }
}
