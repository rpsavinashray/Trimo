package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AdminLog
import com.example.data.model.Booking
import com.example.data.model.BookingStatus
import com.example.data.model.NotificationItem
import com.example.data.model.QueueEntry
import com.example.data.model.QueueStatus
import com.example.data.model.Review
import com.example.data.model.Salon
import com.example.data.model.SalonService
import com.example.data.model.ServiceCategory
import com.example.data.model.StaffMember
import com.example.data.model.User
import com.example.data.model.UserRole
import com.example.data.model.VerificationStatus
import com.example.data.repository.TrimoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class SalonSortOption {
    DISTANCE,
    WAIT_TIME,
    RATING,
    PRICE_LOW_HIGH
}

data class FilterState(
    val query: String = "",
    val selectedCategory: String? = null,
    val maxPrice: Double = 150.0,
    val minRating: Double = 0.0,
    val maxWaitMinutes: Int = 60,
    val openOnly: Boolean = false,
    val sortOption: SalonSortOption = SalonSortOption.DISTANCE
)

class TrimoViewModel(
    private val repository: TrimoRepository
) : ViewModel() {

    // Current active user (Alex Morgan default)
    private val _currentUserId = MutableStateFlow("user_alex")
    val currentUserId = _currentUserId.asStateFlow()

    val allUsers: StateFlow<List<User>> = repository.getAllUsers()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    // Filter & Search State
    private val _filterState = MutableStateFlow(FilterState())
    val filterState = _filterState.asStateFlow()

    // Salons
    val rawSalons: StateFlow<List<Salon>> = repository.getAllSalons()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val filteredSalons: StateFlow<List<Salon>> = combine(rawSalons, _filterState) { salons, filters ->
        salons.filter { salon ->
            val matchesQuery = filters.query.isBlank() ||
                salon.name.contains(filters.query, ignoreCase = true) ||
                salon.city.contains(filters.query, ignoreCase = true) ||
                salon.address.contains(filters.query, ignoreCase = true)
            val matchesOpen = !filters.openOnly || salon.isOpen
            val matchesRating = salon.rating >= filters.minRating
            val matchesPrice = salon.startingPrice <= filters.maxPrice
            matchesQuery && matchesOpen && matchesRating && matchesPrice
        }.sortedWith { a, b ->
            when (filters.sortOption) {
                SalonSortOption.DISTANCE -> a.distanceKm.compareTo(b.distanceKm)
                SalonSortOption.RATING -> b.rating.compareTo(a.rating)
                SalonSortOption.PRICE_LOW_HIGH -> a.startingPrice.compareTo(b.startingPrice)
                SalonSortOption.WAIT_TIME -> a.isQueuePaused.compareTo(b.isQueuePaused)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Selected Salon for details
    private val _selectedSalonId = MutableStateFlow<String?>("salon_1")
    val selectedSalonId = _selectedSalonId.asStateFlow()

    val selectedSalon: StateFlow<Salon?> = combine(rawSalons, _selectedSalonId) { salons, id ->
        salons.firstOrNull { it.salonId == id } ?: salons.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.Lazily, null)

    // Services for selected salon
    val salonServices: StateFlow<List<SalonService>> = repository.getAllServices()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Categories
    val categories: StateFlow<List<ServiceCategory>> = repository.getAllCategories()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Current Customer Active Queues
    val customerActiveQueues: StateFlow<List<QueueEntry>> = combine(
        repository.getAllActiveQueues(),
        _currentUserId
    ) { allQueues, uid ->
        allQueues.filter { it.customerId == uid && it.status in listOf(QueueStatus.WAITING, QueueStatus.IN_PROGRESS) }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Customer Bookings
    val customerBookings: StateFlow<List<Booking>> = combine(
        repository.getAllBookings(),
        _currentUserId
    ) { all, uid ->
        all.filter { it.customerId == uid }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Notifications for current user
    val userNotifications: StateFlow<List<NotificationItem>> = combine(
        repository.getNotificationsForUser("user_alex"),
        _currentUserId
    ) { _, uid ->
        // Dynamically get notifications for uid
        emptyList<NotificationItem>()
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Actual user notifications flow
    private val _activeUserNotifications = MutableStateFlow<List<NotificationItem>>(emptyList())
    val activeUserNotifications = _activeUserNotifications.asStateFlow()

    // Salon Owner view (defaults to salon_1)
    private val _managedSalonId = MutableStateFlow("salon_1")
    val managedSalonId = _managedSalonId.asStateFlow()

    val managedSalon: StateFlow<Salon?> = combine(rawSalons, _managedSalonId) { salons, id ->
        salons.firstOrNull { it.salonId == id }
    }.stateIn(viewModelScope, SharingStarted.Lazily, null)

    val managedSalonQueue: StateFlow<List<QueueEntry>> = combine(
        repository.getAllActiveQueues(),
        _managedSalonId
    ) { queues, salonId ->
        queues.filter { it.salonId == salonId && it.status in listOf(QueueStatus.WAITING, QueueStatus.IN_PROGRESS) }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val managedSalonBookings: StateFlow<List<Booking>> = combine(
        repository.getAllBookings(),
        _managedSalonId
    ) { bookings, salonId ->
        bookings.filter { it.salonId == salonId }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Admin Data
    val allAdminLogs: StateFlow<List<AdminLog>> = repository.getAllAdminLogs()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val allBookings: StateFlow<List<Booking>> = repository.getAllBookings()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val allReviews: StateFlow<List<Review>> = repository.getAllReviews()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // UI Message / Toast
    private val _userMessage = MutableStateFlow<String?>(null)
    val userMessage = _userMessage.asStateFlow()

    init {
        // Observe current user changes
        viewModelScope.launch {
            _currentUserId.collect { uid ->
                repository.getUser(uid).collect { user ->
                    _currentUser.value = user
                }
            }
        }
        viewModelScope.launch {
            _currentUserId.collect { uid ->
                repository.getNotificationsForUser(uid).collect { notifs ->
                    _activeUserNotifications.value = notifs
                }
            }
        }
    }

    // Role Switching
    fun switchUser(userId: String) {
        _currentUserId.value = userId
        if (userId == "user_marcus") {
            _managedSalonId.value = "salon_1"
        }
        _userMessage.value = "Switched to profile: ${when(userId) {
            "user_alex" -> "Alex Morgan (Customer)"
            "user_marcus" -> "Marcus Vance (Salon Owner)"
            "user_elena" -> "Elena Rostova (Admin)"
            else -> "User"
        }}"
    }

    fun selectSalon(salonId: String) {
        _selectedSalonId.value = salonId
    }

    fun setManagedSalon(salonId: String) {
        _managedSalonId.value = salonId
    }

    // Filter controls
    fun updateSearchQuery(query: String) {
        _filterState.value = _filterState.value.copy(query = query)
    }

    fun selectCategoryFilter(category: String?) {
        val current = _filterState.value.selectedCategory
        _filterState.value = _filterState.value.copy(
            selectedCategory = if (current == category) null else category
        )
    }

    fun updateSortOption(sort: SalonSortOption) {
        _filterState.value = _filterState.value.copy(sortOption = sort)
    }

    fun toggleOpenOnlyFilter() {
        _filterState.value = _filterState.value.copy(openOnly = !_filterState.value.openOnly)
    }

    fun resetFilters() {
        _filterState.value = FilterState()
    }

    // Customer Actions
    fun joinQueue(salonId: String, serviceId: String, notes: String = "", onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val uid = _currentUserId.value
            val res = repository.joinDigitalQueue(uid, salonId, serviceId, notes)
            res.fold(
                onSuccess = { entry ->
                    _userMessage.value = "Ticket ${entry.ticketNumber} confirmed! Position #${entry.position}"
                    onResult(true, "Successfully joined queue at position #${entry.position}")
                },
                onFailure = { err ->
                    _userMessage.value = err.message ?: "Failed to join queue"
                    onResult(false, err.message ?: "Could not join queue")
                }
            )
        }
    }

    fun bookAppointment(
        salonId: String,
        serviceId: String,
        date: String,
        timeSlot: String,
        notes: String = "",
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            val uid = _currentUserId.value
            val res = repository.createAppointmentBooking(uid, salonId, serviceId, date, timeSlot, notes)
            res.fold(
                onSuccess = { booking ->
                    _userMessage.value = "Appointment confirmed for ${booking.serviceName}!"
                    onResult(true, "Booking confirmed!")
                },
                onFailure = { err ->
                    _userMessage.value = err.message ?: "Booking failed"
                    onResult(false, err.message ?: "Could not create appointment")
                }
            )
        }
    }

    fun cancelQueueTicket(queueId: String) {
        viewModelScope.launch {
            repository.cancelQueueEntry(queueId)
            _userMessage.value = "Queue ticket cancelled."
        }
    }

    fun submitReview(bookingId: String, salonId: String, rating: Int, comment: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val uid = _currentUserId.value
            val res = repository.submitReview(bookingId, salonId, uid, rating, comment)
            res.fold(
                onSuccess = {
                    _userMessage.value = "Thank you! Review published."
                    onResult(true, "Review submitted successfully")
                },
                onFailure = { err ->
                    _userMessage.value = err.message ?: "Review failed"
                    onResult(false, err.message ?: "Could not submit review")
                }
            )
        }
    }

    // Salon Owner Actions
    fun startService(queueId: String, staff: StaffMember? = null) {
        viewModelScope.launch {
            repository.startService(queueId, staff)
            _userMessage.value = "Service marked as started."
        }
    }

    fun completeService(queueId: String) {
        viewModelScope.launch {
            repository.completeService(queueId)
            _userMessage.value = "Service completed! Customer notified."
        }
    }

    fun markNoShow(queueId: String) {
        viewModelScope.launch {
            repository.markNoShow(queueId)
            _userMessage.value = "Customer marked as No-Show. Queue advanced."
        }
    }

    fun addWalkIn(salonId: String, name: String, phone: String, serviceId: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            val res = repository.addWalkInCustomer(salonId, name, phone, serviceId)
            res.fold(
                onSuccess = { entry ->
                    _userMessage.value = "Walk-in ticket ${entry.ticketNumber} assigned to $name"
                    onComplete()
                },
                onFailure = { err ->
                    _userMessage.value = err.message ?: "Failed to add walk-in"
                }
            )
        }
    }

    fun toggleSalonOpen(salonId: String, isOpen: Boolean, isPaused: Boolean) {
        viewModelScope.launch {
            repository.updateSalonStatus(salonId, isOpen, isPaused)
            _userMessage.value = if (isOpen) "Salon is now OPEN" else "Salon is now CLOSED"
        }
    }

    fun toggleQueuePaused(salonId: String, isOpen: Boolean, isPaused: Boolean) {
        viewModelScope.launch {
            repository.updateSalonStatus(salonId, isOpen, isPaused)
            _userMessage.value = if (isPaused) "Queue paused. No new entries accepted." else "Queue resumed."
        }
    }

    fun addSalonService(salonId: String, name: String, desc: String, price: Double, duration: Int, category: String) {
        viewModelScope.launch {
            val service = SalonService(
                serviceId = "srv_${System.currentTimeMillis()}",
                salonId = salonId,
                name = name,
                description = desc,
                price = price,
                durationMinutes = duration,
                category = category,
                isActive = true
            )
            repository.addService(service)
            _userMessage.value = "Added service: $name"
        }
    }

    fun deleteSalonService(serviceId: String) {
        viewModelScope.launch {
            repository.deleteService(serviceId)
            _userMessage.value = "Service removed."
        }
    }

    // Admin Actions
    fun updateSalonVerification(salonId: String, status: VerificationStatus) {
        viewModelScope.launch {
            val admin = _currentUser.value
            repository.updateSalonVerification(
                adminId = admin?.uid ?: "user_elena",
                adminName = admin?.name ?: "Admin",
                salonId = salonId,
                newStatus = status,
                reason = "Admin dashboard review action"
            )
            _userMessage.value = "Salon status updated to $status"
        }
    }

    fun updateUserRole(uid: String, role: UserRole) {
        viewModelScope.launch {
            repository.updateUserRole(uid, role)
            _userMessage.value = "User role updated to $role"
        }
    }

    fun deleteReviewAdmin(reviewId: String) {
        viewModelScope.launch {
            repository.deleteReview(reviewId)
            _userMessage.value = "Review removed by administrator."
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch {
            repository.markNotificationAsRead(id)
        }
    }

    fun clearUserMessage() {
        _userMessage.value = null
    }
}
