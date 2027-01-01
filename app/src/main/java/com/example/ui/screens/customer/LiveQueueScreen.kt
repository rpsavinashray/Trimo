package com.example.ui.screens.customer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.QueueStatus
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.AmberDark
import com.example.ui.theme.AmberLight
import com.example.ui.theme.GreenSuccess
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavyLight
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySurface
import com.example.ui.theme.RedError
import com.example.ui.theme.SurfaceVariantLight
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.TrimoViewModel

@Composable
fun LiveQueueScreen(
    viewModel: TrimoViewModel,
    onNavigateToSalon: (String) -> Unit,
    onNavigateToExplore: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeQueues by viewModel.customerActiveQueues.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("live_queue_screen")
    ) {
        // Screen Header
        Surface(
            color = NavyDark,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Live Digital Queue",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Real-time position & waiting countdown",
                    fontSize = 12.sp,
                    color = AmberLight
                )
            }
        }

        if (activeQueues.isEmpty()) {
            // Empty State
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(SurfaceVariantLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.DirectionsWalk,
                            contentDescription = null,
                            tint = NavyLight,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "You're not in any queue right now",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Browse top salons nearby, check waiting times, and join the queue from anywhere without waiting inside.",
                        fontSize = 13.sp,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = onNavigateToExplore,
                        colors = ButtonDefaults.buttonColors(containerColor = NavyDark),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Explore Nearby Salons")
                    }
                }
            }
        } else {
            val ticket = activeQueues.first()

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Primary High-Impact Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = NavyDark),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            // Top Ticket & Salon
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = ticket.salonName,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = ticket.serviceName,
                                        fontSize = 13.sp,
                                        color = AmberLight
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = NavySurface
                                ) {
                                    Text(
                                        text = ticket.ticketNumber,
                                        color = AmberAccent,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // Large Visual Numbers
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(NavySurface)
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceAround,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "YOUR POSITION",
                                        color = TextMuted,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "#${ticket.position}",
                                        color = Color.White,
                                        fontSize = 42.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    Text(
                                        text = if (ticket.position <= 1) "You're next!" else "${ticket.position - 1} people ahead",
                                        color = if (ticket.position <= 1) GreenSuccess else AmberLight,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Box(modifier = Modifier.width(1.dp).height(60.dp).background(NavyLight))

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "ESTIMATED WAIT",
                                        color = TextMuted,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = if (ticket.status == QueueStatus.IN_PROGRESS) "0 min" else "${ticket.estimatedWaitMinutes} min",
                                        color = Color.White,
                                        fontSize = 36.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    Text(
                                        text = if (ticket.status == QueueStatus.IN_PROGRESS) "In Chair" else "Approx. wait time",
                                        color = TextMuted,
                                        fontSize = 12.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Status Banner
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (ticket.status == QueueStatus.IN_PROGRESS) GreenSuccess.copy(alpha = 0.2f) else AmberAccent.copy(alpha = 0.2f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (ticket.status == QueueStatus.IN_PROGRESS) Icons.Default.CheckCircle else Icons.Default.HourglassTop,
                                        contentDescription = null,
                                        tint = if (ticket.status == QueueStatus.IN_PROGRESS) GreenSuccess else AmberAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = when {
                                            ticket.status == QueueStatus.IN_PROGRESS -> "Service In Progress! Enjoy your styling."
                                            ticket.position == 1 -> "Your turn is NOW! Please head to the front desk."
                                            ticket.position == 2 -> "Your turn is approaching! Salon chair is being prepared."
                                            else -> "Queue is advancing normally. We will send you an alert when you are 2nd in line."
                                        },
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            // Action buttons
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { viewModel.cancelQueueTicket(ticket.queueId) },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).testTag("leave_queue_screen_btn"),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = RedError)
                                ) {
                                    Text("Leave Queue")
                                }
                                Button(
                                    onClick = { onNavigateToSalon(ticket.salonId) },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1.3f).testTag("view_salon_details_from_queue_btn"),
                                    colors = ButtonDefaults.buttonColors(containerColor = AmberAccent, contentColor = NavyDark)
                                ) {
                                    Text("Salon Details", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Journey Timeline
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Queue Journey",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            TimelineStep(title = "Joined Digital Queue", desc = "Ticket ${ticket.ticketNumber} assigned", isCompleted = true, isCurrent = false)
                            TimelineStep(title = "Queue Moving", desc = "Customers ahead being served", isCompleted = true, isCurrent = ticket.position > 2)
                            TimelineStep(title = "Turn Approaching", desc = "Alert sent when #2 in line", isCompleted = ticket.position <= 2, isCurrent = ticket.position in 1..2)
                            TimelineStep(title = "In Barber Chair", desc = "Stylist begins haircut", isCompleted = ticket.status == QueueStatus.IN_PROGRESS, isCurrent = ticket.status == QueueStatus.IN_PROGRESS)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimelineStep(title: String, desc: String, isCompleted: Boolean, isCurrent: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(
                    when {
                        isCurrent -> AmberAccent
                        isCompleted -> GreenSuccess
                        else -> SurfaceVariantLight
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isCompleted && !isCurrent) {
                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
            } else {
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(if (isCurrent) NavyDark else NavyLight))
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(
                text = title,
                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.SemiBold,
                fontSize = 13.sp,
                color = if (isCurrent) NavyDark else TextPrimary
            )
            Text(
                text = desc,
                fontSize = 11.sp,
                color = TextSecondary
            )
        }
    }
}
