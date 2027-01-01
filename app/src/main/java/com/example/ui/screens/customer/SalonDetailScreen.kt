package com.example.ui.screens.customer

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.BookingStatus
import com.example.data.model.QueueStatus
import com.example.data.model.Salon
import com.example.data.model.SalonService
import com.example.ui.components.ServiceListItem
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.AmberDark
import com.example.ui.theme.AmberLight
import com.example.ui.theme.BlueInfo
import com.example.ui.theme.GreenSuccess
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavyLight
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySurface
import com.example.ui.theme.RedError
import com.example.ui.theme.RedErrorLight
import com.example.ui.theme.SurfaceVariantLight
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.TrimoViewModel

@Composable
fun SalonDetailScreen(
    salonId: String,
    viewModel: TrimoViewModel,
    onBack: () -> Unit,
    onNavigateToLiveQueue: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val rawSalons by viewModel.rawSalons.collectAsState()
    val salon = rawSalons.firstOrNull { it.salonId == salonId } ?: rawSalons.firstOrNull()

    val allServices by viewModel.salonServices.collectAsState()
    val salonServices = allServices.filter { it.salonId == salonId }

    val allReviews by viewModel.allReviews.collectAsState()
    val salonReviews = allReviews.filter { it.salonId == salonId }

    val customerBookings by viewModel.customerBookings.collectAsState()
    val completedBookingForSalon = customerBookings.firstOrNull {
        it.salonId == salonId && it.status == BookingStatus.COMPLETED
    }

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Services", "Live Queue", "About & Hours", "Reviews")

    // Booking / Queue Modal Dialog states
    var selectedServiceForAction by remember { mutableStateOf<SalonService?>(null) }
    var actionType by remember { mutableStateOf("QUEUE") }
    var selectedDate by remember { mutableStateOf("Today") }
    var selectedTimeSlot by remember { mutableStateOf("11:30 AM") }
    var customerNotes by remember { mutableStateOf("") }
    var showActionDialog by remember { mutableStateOf(false) }

    // Review Dialog state
    var showReviewDialog by remember { mutableStateOf(false) }
    var reviewRating by remember { mutableIntStateOf(5) }
    var reviewComment by remember { mutableStateOf("") }

    if (salon == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Salon not found", color = TextPrimary)
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("salon_detail_screen")
    ) {
        // Top Hero Image with Back Button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
        ) {
            AsyncImage(
                model = salon.imageUrl,
                contentDescription = salon.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Black.copy(alpha = 0.5f), Color.Transparent, Color.Black.copy(alpha = 0.85f))
                        )
                    )
            )

            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.6f))
                        .testTag("salon_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (salon.isOpen) GreenSuccess else RedError
                ) {
                    Text(
                        text = if (salon.isOpen) "OPEN NOW" else "CLOSED",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // Bottom Info Overlay
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Text(
                    text = salon.name,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${salon.address}, ${salon.city} • ${salon.distanceKm} km",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }

        // Live Queue Status Bar
        Surface(
            color = if (salon.isQueuePaused) RedErrorLight else NavyDark,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (salon.isQueuePaused) RedError else AmberAccent)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = if (salon.isQueuePaused) "Queue Temporarily Paused" else "Digital Queue Active",
                            color = if (salon.isQueuePaused) RedError else Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (salon.isQueuePaused) "Check back soon" else "2 people currently waiting • ~15m wait",
                            color = if (salon.isQueuePaused) TextSecondary else AmberLight,
                            fontSize = 11.sp
                        )
                    }
                }

                if (!salon.isQueuePaused && salon.isOpen) {
                    Button(
                        onClick = {
                            val defaultService = salonServices.firstOrNull()
                            if (defaultService != null) {
                                selectedServiceForAction = defaultService
                                actionType = "QUEUE"
                                showActionDialog = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AmberAccent,
                            contentColor = NavyDark
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("join_queue_top_btn")
                    ) {
                        Text("Join Queue", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Scrollable Tabs
        ScrollableTabRow(
            selectedTabIndex = selectedTabIndex,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = NavyDark,
            edgePadding = 16.dp
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = { selectedTabIndex = index },
                    text = {
                        Text(
                            text = title,
                            fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 13.sp
                        )
                    }
                )
            }
        }

        // Tab Content
        Box(modifier = Modifier.weight(1f)) {
            when (selectedTabIndex) {
                0 -> {
                    // Services list
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(salonServices) { srv ->
                            ServiceListItem(
                                service = srv,
                                onBookClick = {
                                    selectedServiceForAction = srv
                                    actionType = "APPOINTMENT"
                                    showActionDialog = true
                                },
                                onQueueClick = {
                                    selectedServiceForAction = srv
                                    actionType = "QUEUE"
                                    showActionDialog = true
                                }
                            )
                        }
                    }
                }
                1 -> {
                    // Live Queue view
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = NavyDark)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "LIVE CHAIR MONITOR",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AmberLight,
                                        letterSpacing = 1.sp
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "${salon.totalChairs} Active Grooming Chairs",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Chairs status
                                    ChairRow(chairNum = 1, barber = "Marcus Vance", status = "In Progress", client = "Daniel Kim")
                                    Spacer(modifier = Modifier.height(6.dp))
                                    ChairRow(chairNum = 2, barber = "Leo Martinez", status = "Ready for Next", client = "Sam Taylor")
                                    Spacer(modifier = Modifier.height(6.dp))
                                    ChairRow(chairNum = 3, barber = "David Brody", status = "Sanitizing Station", client = "Available")
                                }
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Queue Waiting List (2 Ahead)",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        item {
                            QueuePreviewRow(pos = 1, ticket = "T-043", service = "Beard Sculpt & Shave", wait = "5m")
                            Spacer(modifier = Modifier.height(6.dp))
                            QueuePreviewRow(pos = 2, ticket = "T-044", service = "Signature Master Haircut", wait = "15m")
                        }
                    }
                }
                2 -> {
                    // About & Hours
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        item {
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(text = "About the Salon", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(text = salon.description, fontSize = 13.sp, color = TextSecondary, lineHeight = 18.sp)

                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(text = "Opening Hours", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.AccessTime, contentDescription = null, tint = GreenSuccess, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(text = "Monday - Sunday: ${salon.openingHours}", fontSize = 13.sp, color = TextPrimary)
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(text = "Contact & Location", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Call, contentDescription = null, tint = BlueInfo, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(text = salon.phone, fontSize = 13.sp, color = TextPrimary)
                                    }
                                }
                            }
                        }
                    }
                }
                3 -> {
                    // Reviews
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Star, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(text = "${salon.rating}", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                                        Text(text = " / 5.0 (${salonReviews.size} reviews)", fontSize = 13.sp, color = TextSecondary)
                                    }
                                }

                                if (completedBookingForSalon != null) {
                                    Button(
                                        onClick = { showReviewDialog = true },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = NavyDark)
                                    ) {
                                        Text("Write Review", fontSize = 12.sp)
                                    }
                                }
                            }
                        }

                        items(salonReviews) { rev ->
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(text = rev.customerName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Row {
                                            repeat(rev.rating) {
                                                Icon(Icons.Default.Star, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(14.dp))
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(text = rev.comment, fontSize = 13.sp, color = TextSecondary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Dialog: Confirm Appointment or Queue Entry
    if (showActionDialog && selectedServiceForAction != null) {
        val service = selectedServiceForAction!!
        AlertDialog(
            onDismissRequest = { showActionDialog = false },
            title = {
                Text(
                    text = if (actionType == "QUEUE") "Join Live Queue" else "Book Appointment",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column {
                    Text(text = "Salon: ${salon.name}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text(text = "Service: ${service.name} ($${service.price.toInt()})", fontSize = 13.sp, color = TextSecondary)
                    Text(text = "Duration: ${service.durationMinutes} minutes", fontSize = 13.sp, color = TextSecondary)

                    Spacer(modifier = Modifier.height(12.dp))

                    if (actionType == "APPOINTMENT") {
                        Text(text = "Choose Date:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Today", "Tomorrow", "In 2 Days").forEach { d ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (selectedDate == d) NavyDark else SurfaceVariantLight,
                                    modifier = Modifier.clickable { selectedDate = d }
                                ) {
                                    Text(
                                        text = d,
                                        fontSize = 12.sp,
                                        color = if (selectedDate == d) Color.White else TextPrimary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(text = "Choose Time Slot:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("11:30 AM", "02:00 PM", "04:30 PM").forEach { t ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (selectedTimeSlot == t) NavyDark else SurfaceVariantLight,
                                    modifier = Modifier.clickable { selectedTimeSlot = t }
                                ) {
                                    Text(
                                        text = t,
                                        fontSize = 12.sp,
                                        color = if (selectedTimeSlot == t) Color.White else TextPrimary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        // Queue explanation
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = AmberLight.copy(alpha = 0.5f)
                        ) {
                            Text(
                                text = "Your ticket will be assigned immediately. You can track your exact position in real time from anywhere.",
                                fontSize = 12.sp,
                                color = NavyDark,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = customerNotes,
                        onValueChange = { customerNotes = it },
                        placeholder = { Text("Special styling requests or notes...", fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (actionType == "QUEUE") {
                            viewModel.joinQueue(salon.salonId, service.serviceId, customerNotes) { success, _ ->
                                if (success) {
                                    showActionDialog = false
                                    onNavigateToLiveQueue()
                                }
                            }
                        } else {
                            viewModel.bookAppointment(salon.salonId, service.serviceId, selectedDate, selectedTimeSlot, customerNotes) { success, _ ->
                                if (success) {
                                    showActionDialog = false
                                }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyDark)
                ) {
                    Text(if (actionType == "QUEUE") "Confirm & Enter Queue" else "Confirm Booking")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showActionDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Review Dialog
    if (showReviewDialog && completedBookingForSalon != null) {
        AlertDialog(
            onDismissRequest = { showReviewDialog = false },
            title = { Text("Rate & Review") },
            text = {
                Column {
                    Text(text = "How was your haircut at ${salon.name}?", fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(10.dp))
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
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = reviewComment,
                        onValueChange = { reviewComment = it },
                        placeholder = { Text("Write your thoughts...") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.submitReview(completedBookingForSalon.bookingId, salon.salonId, reviewRating, reviewComment) { success, _ ->
                            if (success) {
                                showReviewDialog = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyDark)
                ) {
                    Text("Publish Review")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showReviewDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun ChairRow(chairNum: Int, barber: String, status: String, client: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = NavySurface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = AmberAccent
                ) {
                    Text(
                        text = "#$chairNum",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = NavyDark,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(text = barber, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text(text = "Client: $client", color = TextMuted, fontSize = 11.sp)
                }
            }
            Text(
                text = status,
                color = if (status == "In Progress") GreenSuccess else AmberLight,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun QueuePreviewRow(pos: Int, ticket: String, service: String, wait: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = SurfaceVariantLight,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "#$pos",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = NavyDark
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(text = "Ticket $ticket", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextPrimary)
                    Text(text = service, fontSize = 11.sp, color = TextSecondary)
                }
            }
            Text(text = "~$wait wait", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AmberDark)
        }
    }
}
