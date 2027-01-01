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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Salon
import com.example.ui.components.LiveQueueHeroCard
import com.example.ui.components.SalonCard
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.AmberDark
import com.example.ui.theme.AmberLight
import com.example.ui.theme.BlueInfo
import com.example.ui.theme.GreenSuccess
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavyLight
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySurface
import com.example.ui.theme.SurfaceVariantLight
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.TrimoViewModel

@Composable
fun HomeScreen(
    viewModel: TrimoViewModel,
    onNavigateToSalon: (String) -> Unit,
    onNavigateToExplore: () -> Unit,
    onNavigateToQueue: () -> Unit,
    onNavigateToOwnerFlow: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeQueues by viewModel.customerActiveQueues.collectAsState()
    val salons by viewModel.filteredSalons.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val filterState by viewModel.filterState.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen"),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Hero Section
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(NavyDark, NavyPrimary)
                        )
                    )
                    .padding(20.dp)
            ) {
                Column {
                    // Tagline badge
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = NavySurface,
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccessTime,
                                contentDescription = null,
                                tint = AmberAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "ZERO WAITING ROOM ANXIETY",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = AmberLight,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }

                    Text(
                        text = "Stop Waiting.\nStart Trimo.",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        lineHeight = 38.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Find nearby salons, check live wait times, book a slot or join the digital queue from anywhere.",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.8f),
                        lineHeight = 20.sp
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Hero Search Box
                    OutlinedTextField(
                        value = filterState.query,
                        onValueChange = { viewModel.updateSearchQuery(it) },
                        placeholder = { Text("Search salon name, service or city...", color = TextMuted) },
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.Search, contentDescription = "Search", tint = AmberAccent)
                        },
                        trailingIcon = {
                            if (filterState.query.isNotEmpty()) {
                                Text(
                                    text = "Clear",
                                    color = AmberLight,
                                    fontSize = 12.sp,
                                    modifier = Modifier
                                        .clickable { viewModel.updateSearchQuery("") }
                                        .padding(end = 12.dp)
                                )
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = NavySurface,
                            unfocusedContainerColor = NavySurface,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = AmberAccent,
                            unfocusedBorderColor = NavyLight
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_search_input")
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Dual CTA Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onNavigateToExplore,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AmberAccent,
                                contentColor = NavyDark
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1.3f).testTag("find_salon_cta")
                        ) {
                            Text("Find a Salon", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        OutlinedButton(
                            onClick = onNavigateToOwnerFlow,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            modifier = Modifier.weight(1.2f).testTag("for_owners_cta")
                        ) {
                            Icon(Icons.Default.Storefront, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Salon Desk", fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        // Active Queue Alert Banner (If customer is currently in a queue)
        if (activeQueues.isNotEmpty()) {
            val currentTicket = activeQueues.first()
            item {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Your Active Queue Ticket",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LiveQueueHeroCard(
                        entry = currentTicket,
                        onCancelClick = { viewModel.cancelQueueTicket(currentTicket.queueId) },
                        onViewSalon = { onNavigateToSalon(currentTicket.salonId) }
                    )
                }
            }
        }

        // Categories Carousel
        item {
            Column(modifier = Modifier.padding(top = 16.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Popular Services",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "View All",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BlueInfo,
                        modifier = Modifier.clickable { onNavigateToExplore() }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(categories) { cat ->
                        val isSelected = filterState.selectedCategory == cat.name
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) NavyDark else SurfaceVariantLight,
                            modifier = Modifier
                                .clickable {
                                    viewModel.selectCategoryFilter(cat.name)
                                    onNavigateToExplore()
                                }
                                .testTag("cat_chip_${cat.categoryId}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCut,
                                    contentDescription = null,
                                    tint = if (isSelected) AmberAccent else NavyPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = cat.name,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isSelected) Color.White else TextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        // How Trimo Works Infographic Cards
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = NavyDark)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "HOW TRIMO ELIMINATES WAITING",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = AmberLight,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Save 45+ minutes on every salon visit",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StepItem(number = "1", title = "Browse", desc = "Live queue times & verified ratings")
                        StepItem(number = "2", title = "Queue", desc = "Hold your spot from home or work")
                        StepItem(number = "3", title = "Walk In", desc = "Phone buzzes when chair is ready")
                    }
                }
            }
        }

        // Nearby & Top Rated Salons
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Nearby Salons & Barbershops",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Real-time queue tracking enabled",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
                Text(
                    text = "See all (${salons.size})",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BlueInfo,
                    modifier = Modifier.clickable { onNavigateToExplore() }
                )
            }
        }

        items(salons.take(5)) { salon ->
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                SalonCard(
                    salon = salon,
                    activeQueueCount = if (salon.salonId == "salon_1") 2 else if (salon.salonId == "salon_2") 4 else 1,
                    onClick = { onNavigateToSalon(salon.salonId) },
                    onBookClick = { onNavigateToSalon(salon.salonId) }
                )
            }
        }
    }
}

@Composable
private fun StepItem(number: String, title: String, desc: String) {
    Column(
        modifier = Modifier.width(96.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(AmberAccent),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number,
                fontWeight = FontWeight.Black,
                fontSize = 15.sp,
                color = NavyDark
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = title,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = desc,
            fontSize = 10.sp,
            color = Color.White.copy(alpha = 0.7f),
            lineHeight = 13.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}
