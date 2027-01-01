package com.example.ui.screens.salon

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.GreenSuccess
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySurface
import com.example.ui.theme.SurfaceVariantLight
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.TrimoViewModel

@Composable
fun SalonAnalyticsScreen(
    viewModel: TrimoViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val managedSalon by viewModel.managedSalon.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("salon_analytics_screen")
    ) {
        Surface(color = NavyDark, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Column {
                    Text(text = "Salon Analytics & Queue Insights", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(text = "${managedSalon?.name}", color = AmberAccent, fontSize = 12.sp)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // KPI Grid
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KpiCard(title = "Today's Volume", value = "18 clients", icon = Icons.Default.People, modifier = Modifier.weight(1f))
                    KpiCard(title = "Estimated GMV", value = "$580.00", icon = Icons.Default.AttachMoney, modifier = Modifier.weight(1f))
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KpiCard(title = "Avg. Queue Wait", value = "14.2 mins", icon = Icons.Default.AccessTime, modifier = Modifier.weight(1f))
                    KpiCard(title = "Completion Rate", value = "96.4%", icon = Icons.Default.CheckCircle, modifier = Modifier.weight(1f))
                }
            }

            // Peak Hours Breakdown
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Peak Waiting Hours", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextPrimary)
                        Text(text = "Queue density by time of day", fontSize = 12.sp, color = TextSecondary)
                        Spacer(modifier = Modifier.height(14.dp))

                        HourBar(time = "09:00 AM - 11:00 AM", percentage = 0.45f, clients = "4 clients")
                        Spacer(modifier = Modifier.height(8.dp))
                        HourBar(time = "11:00 AM - 02:00 PM (Peak)", percentage = 0.90f, clients = "9 clients")
                        Spacer(modifier = Modifier.height(8.dp))
                        HourBar(time = "02:00 PM - 05:00 PM", percentage = 0.60f, clients = "5 clients")
                        Spacer(modifier = Modifier.height(8.dp))
                        HourBar(time = "05:00 PM - 08:00 PM (Peak)", percentage = 0.85f, clients = "8 clients")
                    }
                }
            }

            // Top Services
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Most Requested Services", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextPrimary)
                        Spacer(modifier = Modifier.height(10.dp))
                        ServiceStat(name = "Signature Master Haircut", count = 12, rev = "$420")
                        ServiceStat(name = "Beard Sculpt & Shave", count = 8, rev = "$200")
                        ServiceStat(name = "Clarifying Scalp Detox", count = 4, rev = "$112")
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiCard(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(imageVector = icon, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = value, fontSize = 18.sp, fontWeight = FontWeight.Black, color = NavyPrimary)
            Text(text = title, fontSize = 11.sp, color = TextSecondary)
        }
    }
}

@Composable
private fun HourBar(time: String, percentage: Float, clients: String) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = time, fontSize = 12.sp, color = TextPrimary)
            Text(text = clients, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = NavyPrimary)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(SurfaceVariantLight)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(percentage)
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (percentage > 0.7f) AmberAccent else NavyPrimary)
            )
        }
    }
}

@Composable
private fun ServiceStat(name: String, count: Int, rev: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = name, fontSize = 13.sp, color = TextPrimary, fontWeight = FontWeight.Medium)
        Row {
            Text(text = "$count cuts", fontSize = 12.sp, color = TextSecondary)
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = rev, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GreenSuccess)
        }
    }
}
