package com.example.ui.screens.customer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Booking
import com.example.data.model.BookingStatus
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.GreenSuccess
import com.example.ui.theme.GreenSuccessLight
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.RedError
import com.example.ui.theme.RedErrorLight
import com.example.ui.theme.SurfaceVariantLight
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.TrimoViewModel

@Composable
fun MyBookingsScreen(
    viewModel: TrimoViewModel,
    onNavigateToQueue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bookings by viewModel.customerBookings.collectAsState()
    val allReviews by viewModel.allReviews.collectAsState()

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("All", "Upcoming", "Completed", "Cancelled")

    // Review Dialog state
    var showReviewModal by remember { mutableStateOf(false) }
    var selectedBookingToReview by remember { mutableStateOf<Booking?>(null) }
    var reviewRating by remember { mutableIntStateOf(5) }
    var reviewText by remember { mutableStateOf("") }

    val filteredBookings = when (selectedTabIndex) {
        1 -> bookings.filter { it.status == BookingStatus.CONFIRMED || it.status == BookingStatus.IN_PROGRESS }
        2 -> bookings.filter { it.status == BookingStatus.COMPLETED }
        3 -> bookings.filter { it.status == BookingStatus.CANCELLED || it.status == BookingStatus.NO_SHOW }
        else -> bookings
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("my_bookings_screen")
    ) {
        // Header
        Surface(
            color = NavyDark,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "My Bookings & Tickets",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Track your salon visits, live queue slots, and reviews",
                    fontSize = 12.sp,
                    color = AmberAccent
                )
            }
        }

        ScrollableTabRow(
            selectedTabIndex = selectedTabIndex,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = NavyDark,
            edgePadding = 16.dp
        ) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTabIndex == idx,
                    onClick = { selectedTabIndex = idx },
                    text = {
                        Text(
                            text = title,
                            fontWeight = if (selectedTabIndex == idx) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 13.sp
                        )
                    }
                )
            }
        }

        if (filteredBookings.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No bookings found in this category.",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredBookings) { booking ->
                    val isReviewed = allReviews.any { it.bookingId == booking.bookingId }

                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = booking.salonName,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                StatusChip(booking.status)
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${booking.serviceName} • $${booking.servicePrice.toInt()} (${booking.serviceDuration} mins)",
                                fontSize = 13.sp,
                                color = TextSecondary
                            )

                            Spacer(modifier = Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (booking.isQueueBooking) Icons.Default.AccessTime else Icons.Default.CalendarToday,
                                    contentDescription = null,
                                    tint = NavyPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${booking.date} • ${booking.timeSlot}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyDark
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Action buttons
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (booking.isQueueBooking && booking.status in listOf(BookingStatus.CONFIRMED, BookingStatus.IN_PROGRESS)) {
                                    Button(
                                        onClick = onNavigateToQueue,
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = AmberAccent, contentColor = NavyDark)
                                    ) {
                                        Text("View Live Ticket", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                if (booking.status == BookingStatus.COMPLETED) {
                                    if (isReviewed) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = SurfaceVariantLight
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(Icons.Default.Star, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(12.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Reviewed", fontSize = 11.sp, color = TextSecondary)
                                            }
                                        }
                                    } else {
                                        Button(
                                            onClick = {
                                                selectedBookingToReview = booking
                                                showReviewModal = true
                                            },
                                            shape = RoundedCornerShape(8.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = NavyDark)
                                        ) {
                                            Text("Write Review", fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Review Dialog
    if (showReviewModal && selectedBookingToReview != null) {
        val b = selectedBookingToReview!!
        AlertDialog(
            onDismissRequest = { showReviewModal = false },
            title = { Text("Leave a Review", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text(text = "Salon: ${b.salonName}", fontSize = 13.sp)
                    Text(text = "Service: ${b.serviceName}", fontSize = 12.sp, color = TextSecondary)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = "Rating:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Row {
                        (1..5).forEach { star ->
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = if (star <= reviewRating) AmberAccent else TextMuted,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clickable { reviewRating = star }
                                    .padding(2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = reviewText,
                        onValueChange = { reviewText = it },
                        placeholder = { Text("How was your appointment?") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.submitReview(b.bookingId, b.salonId, reviewRating, reviewText) { success, _ ->
                            if (success) {
                                showReviewModal = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyDark)
                ) {
                    Text("Submit")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showReviewModal = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun StatusChip(status: BookingStatus) {
    val (bg, fg, label) = when (status) {
        BookingStatus.CONFIRMED -> Triple(GreenSuccessLight, GreenSuccess, "Confirmed")
        BookingStatus.IN_PROGRESS -> Triple(AmberAccent.copy(alpha = 0.2f), NavyDark, "In Progress")
        BookingStatus.COMPLETED -> Triple(SurfaceVariantLight, NavyPrimary, "Completed")
        BookingStatus.CANCELLED -> Triple(RedErrorLight, RedError, "Cancelled")
        BookingStatus.NO_SHOW -> Triple(RedErrorLight, RedError, "No-Show")
        BookingStatus.PENDING -> Triple(SurfaceVariantLight, TextSecondary, "Pending")
    }

    Surface(
        shape = RoundedCornerShape(6.dp),
        color = bg
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
