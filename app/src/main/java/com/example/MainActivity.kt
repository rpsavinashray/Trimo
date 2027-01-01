package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.BookOnline
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.AppDatabase
import com.example.data.model.UserRole
import com.example.data.repository.TrimoRepository
import com.example.ui.components.TrimoTopBar
import com.example.ui.screens.admin.AdminDashboardScreen
import com.example.ui.screens.customer.CustomerProfileScreen
import com.example.ui.screens.customer.ExploreScreen
import com.example.ui.screens.customer.HomeScreen
import com.example.ui.screens.customer.LiveQueueScreen
import com.example.ui.screens.customer.MyBookingsScreen
import com.example.ui.screens.customer.NotificationsScreen
import com.example.ui.screens.customer.SalonDetailScreen
import com.example.ui.screens.salon.SalonAnalyticsScreen
import com.example.ui.screens.salon.SalonDashboardScreen
import com.example.ui.screens.salon.SalonServicesScreen
import com.example.ui.screens.salon.SalonStaffScreen
import com.example.ui.theme.AmberAccent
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
import com.example.ui.theme.TrimoTheme
import com.example.ui.viewmodel.TrimoViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = AppDatabase.getDatabase(this)
        val repository = TrimoRepository(db)

        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return TrimoViewModel(repository) as T
            }
        }

        setContent {
            TrimoTheme {
                val viewModel: TrimoViewModel = viewModel(factory = factory)
                TrimoApp(viewModel = viewModel)
            }
        }
    }
}

sealed class Screen(val route: String) {
    // Customer Screens
    data object Home : Screen("home")
    data object Explore : Screen("explore")
    data object Bookings : Screen("bookings")
    data object Queue : Screen("queue")
    data object Profile : Screen("profile")
    data class SalonDetail(val salonId: String) : Screen("salon_detail")
    data object Notifications : Screen("notifications")

    // Salon Desk Screens
    data object SalonDashboard : Screen("salon_dashboard")
    data object SalonServices : Screen("salon_services")
    data object SalonStaff : Screen("salon_staff")
    data object SalonAnalytics : Screen("salon_analytics")

    // Admin Screens
    data object AdminDashboard : Screen("admin_dashboard")
}

@Composable
fun TrimoApp(viewModel: TrimoViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    val activeRole = currentUser?.role ?: UserRole.CUSTOMER
    val notifications by viewModel.activeUserNotifications.collectAsState()
    val unreadNotifs = notifications.count { !it.isRead }
    val userMessage by viewModel.userMessage.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(userMessage) {
        userMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearUserMessage()
        }
    }

    var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }
    var navigationStack by remember { mutableStateOf(listOf<Screen>(Screen.Home)) }
    var showRoleModal by remember { mutableStateOf(false) }

    fun navigateTo(screen: Screen) {
        navigationStack = navigationStack + screen
        currentScreen = screen
    }

    fun navigateBack() {
        if (navigationStack.size > 1) {
            val updated = navigationStack.dropLast(1)
            navigationStack = updated
            currentScreen = updated.last()
        } else {
            currentScreen = Screen.Home
        }
    }

    // Role switcher modal
    if (showRoleModal) {
        AlertDialog(
            onDismissRequest = { showRoleModal = false },
            title = {
                Text(
                    text = "Switch Platform Role",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column {
                    Text(
                        text = "Experience Trimo from different stakeholder perspectives:",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    PersonaSwitchCard(
                        name = "Alex Morgan",
                        role = "Customer",
                        desc = "Discover salons, join live queue, book slots & rate haircuts",
                        badgeColor = GreenSuccess,
                        isSelected = activeRole == UserRole.CUSTOMER,
                        onClick = {
                            viewModel.switchUser("user_alex")
                            showRoleModal = false
                            currentScreen = Screen.Home
                            navigationStack = listOf(Screen.Home)
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    PersonaSwitchCard(
                        name = "Marcus Vance",
                        role = "Salon Owner / Desk",
                        desc = "Manage The Gent's Parlour queue, add walk-ins, chair monitor",
                        badgeColor = AmberAccent,
                        isSelected = activeRole == UserRole.SALON_OWNER,
                        onClick = {
                            viewModel.switchUser("user_marcus")
                            showRoleModal = false
                            currentScreen = Screen.SalonDashboard
                            navigationStack = listOf(Screen.SalonDashboard)
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    PersonaSwitchCard(
                        name = "Elena Rostova",
                        role = "Platform Admin",
                        desc = "Approve salons, moderate reviews, compliance & audit logs",
                        badgeColor = BlueInfo,
                        isSelected = activeRole == UserRole.ADMIN,
                        onClick = {
                            viewModel.switchUser("user_elena")
                            showRoleModal = false
                            currentScreen = Screen.AdminDashboard
                            navigationStack = listOf(Screen.AdminDashboard)
                        }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showRoleModal = false },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyDark)
                ) {
                    Text("Close")
                }
            }
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TrimoTopBar(
                role = activeRole,
                unreadNotifications = unreadNotifs,
                onNotificationClick = { navigateTo(Screen.Notifications) },
                onRoleSwitchClick = { showRoleModal = true }
            )
        },
        bottomBar = {
            // Role-Aware Navigation Bar
            NavigationBar(
                containerColor = NavyDark,
                contentColor = Color.White,
                modifier = Modifier.navigationBarsPadding()
            ) {
                when (activeRole) {
                    UserRole.CUSTOMER -> {
                        NavigationBarItem(
                            selected = currentScreen is Screen.Home,
                            onClick = {
                                currentScreen = Screen.Home
                                navigationStack = listOf(Screen.Home)
                            },
                            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                            label = { Text("Home", fontSize = 11.sp) },
                            colors = navItemColors(),
                            modifier = Modifier.testTag("nav_home")
                        )
                        NavigationBarItem(
                            selected = currentScreen is Screen.Explore,
                            onClick = {
                                currentScreen = Screen.Explore
                                navigationStack = listOf(Screen.Explore)
                            },
                            icon = { Icon(Icons.Default.Explore, contentDescription = "Explore") },
                            label = { Text("Explore", fontSize = 11.sp) },
                            colors = navItemColors(),
                            modifier = Modifier.testTag("nav_explore")
                        )
                        NavigationBarItem(
                            selected = currentScreen is Screen.Bookings,
                            onClick = {
                                currentScreen = Screen.Bookings
                                navigationStack = listOf(Screen.Bookings)
                            },
                            icon = { Icon(Icons.Default.BookOnline, contentDescription = "Bookings") },
                            label = { Text("Bookings", fontSize = 11.sp) },
                            colors = navItemColors(),
                            modifier = Modifier.testTag("nav_bookings")
                        )
                        NavigationBarItem(
                            selected = currentScreen is Screen.Queue,
                            onClick = {
                                currentScreen = Screen.Queue
                                navigationStack = listOf(Screen.Queue)
                            },
                            icon = { Icon(Icons.Default.DirectionsWalk, contentDescription = "Queue") },
                            label = { Text("Live Queue", fontSize = 11.sp) },
                            colors = navItemColors(),
                            modifier = Modifier.testTag("nav_queue")
                        )
                        NavigationBarItem(
                            selected = currentScreen is Screen.Profile,
                            onClick = {
                                currentScreen = Screen.Profile
                                navigationStack = listOf(Screen.Profile)
                            },
                            icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                            label = { Text("Profile", fontSize = 11.sp) },
                            colors = navItemColors(),
                            modifier = Modifier.testTag("nav_profile")
                        )
                    }
                    UserRole.SALON_OWNER -> {
                        NavigationBarItem(
                            selected = currentScreen is Screen.SalonDashboard,
                            onClick = {
                                currentScreen = Screen.SalonDashboard
                                navigationStack = listOf(Screen.SalonDashboard)
                            },
                            icon = { Icon(Icons.Default.Storefront, contentDescription = "Dashboard") },
                            label = { Text("Desk", fontSize = 11.sp) },
                            colors = navItemColors()
                        )
                        NavigationBarItem(
                            selected = currentScreen is Screen.SalonServices,
                            onClick = { navigateTo(Screen.SalonServices) },
                            icon = { Icon(Icons.Default.ContentCut, contentDescription = "Services") },
                            label = { Text("Services", fontSize = 11.sp) },
                            colors = navItemColors()
                        )
                        NavigationBarItem(
                            selected = currentScreen is Screen.SalonStaff,
                            onClick = { navigateTo(Screen.SalonStaff) },
                            icon = { Icon(Icons.Default.Person, contentDescription = "Staff") },
                            label = { Text("Chairs", fontSize = 11.sp) },
                            colors = navItemColors()
                        )
                        NavigationBarItem(
                            selected = currentScreen is Screen.SalonAnalytics,
                            onClick = { navigateTo(Screen.SalonAnalytics) },
                            icon = { Icon(Icons.Default.Analytics, contentDescription = "Analytics") },
                            label = { Text("Insights", fontSize = 11.sp) },
                            colors = navItemColors()
                        )
                        NavigationBarItem(
                            selected = currentScreen is Screen.Profile,
                            onClick = {
                                currentScreen = Screen.Profile
                                navigationStack = listOf(Screen.Profile)
                            },
                            icon = { Icon(Icons.Default.Person, contentDescription = "Switch") },
                            label = { Text("Role", fontSize = 11.sp) },
                            colors = navItemColors()
                        )
                    }
                    UserRole.ADMIN -> {
                        NavigationBarItem(
                            selected = currentScreen is Screen.AdminDashboard,
                            onClick = {
                                currentScreen = Screen.AdminDashboard
                                navigationStack = listOf(Screen.AdminDashboard)
                            },
                            icon = { Icon(Icons.Default.AdminPanelSettings, contentDescription = "Admin") },
                            label = { Text("Admin Desk", fontSize = 11.sp) },
                            colors = navItemColors()
                        )
                        NavigationBarItem(
                            selected = currentScreen is Screen.Explore,
                            onClick = { navigateTo(Screen.Explore) },
                            icon = { Icon(Icons.Default.Explore, contentDescription = "Salons") },
                            label = { Text("Salons", fontSize = 11.sp) },
                            colors = navItemColors()
                        )
                        NavigationBarItem(
                            selected = currentScreen is Screen.Profile,
                            onClick = {
                                currentScreen = Screen.Profile
                                navigationStack = listOf(Screen.Profile)
                            },
                            icon = { Icon(Icons.Default.Person, contentDescription = "Switch") },
                            label = { Text("Role Switch", fontSize = 11.sp) },
                            colors = navItemColors()
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val scr = currentScreen) {
                is Screen.Home -> {
                    HomeScreen(
                        viewModel = viewModel,
                        onNavigateToSalon = { salonId -> navigateTo(Screen.SalonDetail(salonId)) },
                        onNavigateToExplore = { navigateTo(Screen.Explore) },
                        onNavigateToQueue = { navigateTo(Screen.Queue) },
                        onNavigateToOwnerFlow = {
                            viewModel.switchUser("user_marcus")
                            currentScreen = Screen.SalonDashboard
                            navigationStack = listOf(Screen.SalonDashboard)
                        }
                    )
                }
                is Screen.Explore -> {
                    ExploreScreen(
                        viewModel = viewModel,
                        onNavigateToSalon = { salonId -> navigateTo(Screen.SalonDetail(salonId)) }
                    )
                }
                is Screen.Bookings -> {
                    MyBookingsScreen(
                        viewModel = viewModel,
                        onNavigateToQueue = { navigateTo(Screen.Queue) }
                    )
                }
                is Screen.Queue -> {
                    LiveQueueScreen(
                        viewModel = viewModel,
                        onNavigateToSalon = { salonId -> navigateTo(Screen.SalonDetail(salonId)) },
                        onNavigateToExplore = { navigateTo(Screen.Explore) }
                    )
                }
                is Screen.Profile -> {
                    CustomerProfileScreen(
                        viewModel = viewModel,
                        onNavigateToOwnerFlow = {
                            currentScreen = Screen.SalonDashboard
                            navigationStack = listOf(Screen.SalonDashboard)
                        },
                        onNavigateToAdminFlow = {
                            currentScreen = Screen.AdminDashboard
                            navigationStack = listOf(Screen.AdminDashboard)
                        }
                    )
                }
                is Screen.SalonDetail -> {
                    SalonDetailScreen(
                        salonId = scr.salonId,
                        viewModel = viewModel,
                        onBack = { navigateBack() },
                        onNavigateToLiveQueue = {
                            currentScreen = Screen.Queue
                            navigationStack = listOf(Screen.Queue)
                        }
                    )
                }
                is Screen.Notifications -> {
                    BackHandler { navigateBack() }
                    NotificationsScreen(viewModel = viewModel)
                }
                is Screen.SalonDashboard -> {
                    SalonDashboardScreen(
                        viewModel = viewModel,
                        onNavigateToServices = { navigateTo(Screen.SalonServices) },
                        onNavigateToStaff = { navigateTo(Screen.SalonStaff) },
                        onNavigateToAnalytics = { navigateTo(Screen.SalonAnalytics) }
                    )
                }
                is Screen.SalonServices -> {
                    SalonServicesScreen(
                        viewModel = viewModel,
                        onBack = { navigateBack() }
                    )
                }
                is Screen.SalonStaff -> {
                    SalonStaffScreen(
                        viewModel = viewModel,
                        onBack = { navigateBack() }
                    )
                }
                is Screen.SalonAnalytics -> {
                    SalonAnalyticsScreen(
                        viewModel = viewModel,
                        onBack = { navigateBack() }
                    )
                }
                is Screen.AdminDashboard -> {
                    AdminDashboardScreen(
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

@Composable
private fun navItemColors() = NavigationBarItemDefaults.colors(
    selectedIconColor = AmberAccent,
    selectedTextColor = AmberAccent,
    unselectedIconColor = TextMuted,
    unselectedTextColor = TextMuted,
    indicatorColor = NavySurface
)

@Composable
private fun PersonaSwitchCard(
    name: String,
    role: String,
    desc: String,
    badgeColor: Color,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (isSelected) NavyDark else SurfaceVariantLight,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = if (isSelected) Color.White else TextPrimary
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = badgeColor
                ) {
                    Text(
                        text = role,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = NavyDark,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = desc,
                fontSize = 11.sp,
                color = if (isSelected) AmberLight else TextSecondary
            )
        }
    }
}
