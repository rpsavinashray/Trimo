package com.example.ui.screens.salon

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.QueueEntry
import com.example.data.model.QueueStatus
import com.example.data.model.SalonService
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.AmberDark
import com.example.ui.theme.AmberLight
import com.example.ui.theme.GreenSuccess
import com.example.ui.theme.GreenSuccessLight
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
fun SalonDashboardScreen(
    viewModel: TrimoViewModel,
    onNavigateToServices: () -> Unit,
    onNavigateToStaff: () -> Unit,
    onNavigateToAnalytics: () -> Unit,
    modifier: Modifier = Modifier
) {
    val managedSalon by viewModel.managedSalon.collectAsState()
    val queueEntries by viewModel.managedSalonQueue.collectAsState()
    val allServices by viewModel.salonServices.collectAsState()

    val salon = managedSalon
    val salonServices = allServices.filter { it.salonId == salon?.salonId }

    val waitingCount = queueEntries.count { it.status == QueueStatus.WAITING }
    val inProgressCount = queueEntries.count { it.status == QueueStatus.IN_PROGRESS }

    var showWalkInDialog by remember { mutableStateOf(false) }
    var walkInName by remember { mutableStateOf("") }
    var walkInPhone by remember { mutableStateOf("") }
    var walkInServiceId by remember { mutableStateOf(salonServices.firstOrNull()?.serviceId ?: "") }

    if (salon == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No salon selected")
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("salon_dashboard_screen")
    ) {
        // Top Header
        Surface(
            color = NavyDark,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Storefront, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "SALON MANAGER DESK",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = AmberLight,
                                letterSpacing = 1.sp
                            )
                        }
                        Text(
                            text = salon.name,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    // Open / Closed switch
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (salon.isOpen) "OPEN" else "CLOSED",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (salon.isOpen) GreenSuccess else RedError
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Switch(
                            checked = salon.isOpen,
                            onCheckedChange = { viewModel.toggleSalonOpen(salon.salonId, it, salon.isQueuePaused) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = GreenSuccess,
                                checkedTrackColor = NavySurface
                            ),
                            modifier = Modifier.testTag("salon_open_toggle")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Action Bar: Add Walk-in & Pause Queue
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (salonServices.isNotEmpty()) {
                                walkInServiceId = salonServices.first().serviceId
                            }
                            showWalkInDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AmberAccent, contentColor = NavyDark),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1.2f).testTag("add_walkin_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Walk-in", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = { viewModel.toggleQueuePaused(salon.salonId, salon.isOpen, !salon.isQueuePaused) },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = if (salon.isQueuePaused) GreenSuccess else AmberAccent
                        ),
                        modifier = Modifier.weight(1f).testTag("pause_queue_toggle_btn")
                    ) {
                        Icon(
                            imageVector = if (salon.isQueuePaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (salon.isQueuePaused) "Resume Queue" else "Pause Queue", fontSize = 11.sp)
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Metrics Summary Cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricCard(title = "Waiting", value = "$waitingCount", color = AmberAccent, modifier = Modifier.weight(1f))
                    MetricCard(title = "In Chairs", value = "$inProgressCount", color = GreenSuccess, modifier = Modifier.weight(1f))
                    MetricCard(title = "Est. Wait", value = "~${maxOf(5, waitingCount * 12)}m", color = NavyPrimary, modifier = Modifier.weight(1f))
                    MetricCard(title = "Est. Rev", value = "$340", color = GreenSuccess, modifier = Modifier.weight(1f))
                }
            }

            // Quick Nav Links
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickNavButton(text = "Manage Services", onClick = onNavigateToServices, modifier = Modifier.weight(1f))
                    QuickNavButton(text = "Staff & Chairs", onClick = onNavigateToStaff, modifier = Modifier.weight(1f))
                    QuickNavButton(text = "Analytics", onClick = onNavigateToAnalytics, modifier = Modifier.weight(1f))
                }
            }

            // Live Queue List
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Active Queue Monitor (${queueEntries.size})",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "${salon.totalChairs} Chairs Active",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
            }

            if (queueEntries.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No customers currently in queue. Add walk-ins or wait for app bookings.", color = TextSecondary, fontSize = 13.sp)
                        }
                    }
                }
            } else {
                items(queueEntries) { entry ->
                    QueueManagementCard(
                        entry = entry,
                        onStartService = { viewModel.startService(entry.queueId) },
                        onCompleteService = { viewModel.completeService(entry.queueId) },
                        onNoShow = { viewModel.markNoShow(entry.queueId) },
                        onCancel = { viewModel.cancelQueueTicket(entry.queueId) }
                    )
                }
            }
        }
    }

    // Modal: Add Walk-in Customer
    if (showWalkInDialog) {
        AlertDialog(
            onDismissRequest = { showWalkInDialog = false },
            title = { Text("Add Walk-in Customer", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(
                        value = walkInName,
                        onValueChange = { walkInName = it },
                        label = { Text("Customer Name") },
                        placeholder = { Text("e.g. Jordan Smith") },
                        modifier = Modifier.fillMaxWidth().testTag("walkin_name_input")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = walkInPhone,
                        onValueChange = { walkInPhone = it },
                        label = { Text("Phone Number") },
                        placeholder = { Text("+1 (555) 000-0000") },
                        modifier = Modifier.fillMaxWidth().testTag("walkin_phone_input")
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = "Select Service:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    salonServices.forEach { srv ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (walkInServiceId == srv.serviceId) NavyDark else SurfaceVariantLight,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { walkInServiceId = srv.serviceId }
                                .padding(vertical = 3.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${srv.name} (${srv.durationMinutes}m)",
                                    fontSize = 12.sp,
                                    color = if (walkInServiceId == srv.serviceId) Color.White else TextPrimary
                                )
                                Text(
                                    text = "$${srv.price.toInt()}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (walkInServiceId == srv.serviceId) AmberAccent else NavyPrimary
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (walkInName.isNotBlank() && walkInServiceId.isNotBlank()) {
                            viewModel.addWalkIn(salon.salonId, walkInName, walkInPhone, walkInServiceId) {
                                showWalkInDialog = false
                                walkInName = ""
                                walkInPhone = ""
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyDark),
                    modifier = Modifier.testTag("confirm_walkin_btn")
                ) {
                    Text("Add to Queue")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showWalkInDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun MetricCard(title: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title, fontSize = 10.sp, color = TextSecondary, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Black, color = color)
        }
    }
}

@Composable
private fun QuickNavButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = SurfaceVariantLight,
        modifier = modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier.padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text = text, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = NavyPrimary)
        }
    }
}

@Composable
private fun QueueManagementCard(
    entry: QueueEntry,
    onStartService: () -> Unit,
    onCompleteService: () -> Unit,
    onNoShow: () -> Unit,
    onCancel: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (entry.status == QueueStatus.IN_PROGRESS) NavyDark else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (entry.status == QueueStatus.IN_PROGRESS) GreenSuccess else AmberAccent
                    ) {
                        Text(
                            text = entry.ticketNumber,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = NavyDark,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = entry.customerName,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (entry.status == QueueStatus.IN_PROGRESS) Color.White else TextPrimary
                        )
                        Text(
                            text = "${entry.serviceName} (${entry.serviceDuration}m)",
                            fontSize = 11.sp,
                            color = if (entry.status == QueueStatus.IN_PROGRESS) AmberLight else TextSecondary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (entry.status == QueueStatus.IN_PROGRESS) GreenSuccessLight else SurfaceVariantLight
                ) {
                    Text(
                        text = if (entry.status == QueueStatus.IN_PROGRESS) "IN CHAIR" else "Pos #${entry.position} (~${entry.estimatedWaitMinutes}m)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (entry.status == QueueStatus.IN_PROGRESS) GreenSuccess else NavyDark,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (entry.status == QueueStatus.WAITING) {
                    Button(
                        onClick = onStartService,
                        colors = ButtonDefaults.buttonColors(containerColor = GreenSuccess),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1.3f).testTag("start_service_btn_${entry.queueId}")
                    ) {
                        Text("Start Service", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onNoShow,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f).testTag("no_show_btn_${entry.queueId}")
                    ) {
                        Text("No-Show", fontSize = 11.sp)
                    }
                    OutlinedButton(
                        onClick = onCancel,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = RedError),
                        modifier = Modifier.weight(0.9f)
                    ) {
                        Text("Cancel", fontSize = 11.sp)
                    }
                } else if (entry.status == QueueStatus.IN_PROGRESS) {
                    Button(
                        onClick = onCompleteService,
                        colors = ButtonDefaults.buttonColors(containerColor = AmberAccent, contentColor = NavyDark),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().testTag("complete_service_btn_${entry.queueId}")
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Complete Service & Free Chair", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
