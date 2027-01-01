package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.DemoDataSeeder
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class TrimoRepository(
    private val db: AppDatabase,
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.IO)
) {
    private val userDao = db.userDao()
    private val salonDao = db.salonDao()
    private val serviceDao = db.serviceDao()
    private val staffDao = db.staffDao()
    private val bookingDao = db.bookingDao()
    private val queueDao = db.queueDao()
    private val reviewDao = db.reviewDao()
    private val notificationDao = db.notificationDao()
    private val categoryDao = db.categoryDao()
    private val adminLogDao = db.adminLogDao()

    init {
        scope.launch {
            seedDatabaseIfEmpty()
        }
    }

    private suspend fun seedDatabaseIfEmpty() = withContext(Dispatchers.IO) {
        val existingUsers = userDao.getAllUsers().first()
        if (existingUsers.isEmpty()) {
            userDao.insertUsers(DemoDataSeeder.demoUsers)
            categoryDao.insertCategories(DemoDataSeeder.demoCategories)
            salonDao.insertSalons(DemoDataSeeder.demoSalons)
            serviceDao.insertServices(DemoDataSeeder.demoServices)
            staffDao.insertStaff(DemoDataSeeder.demoStaff)
            queueDao.insertQueueEntries(DemoDataSeeder.demoQueueEntries)
            bookingDao.insertBookings(DemoDataSeeder.demoBookings)
            reviewDao.insertReviews(DemoDataSeeder.demoReviews)
            notificationDao.insertNotifications(DemoDataSeeder.demoNotifications)
            for (log in DemoDataSeeder.demoAdminLogs) {
                adminLogDao.insertLog(log)
            }
        }
    }

    // ================= User & Auth Flow =================
    fun getUser(uid: String): Flow<User?> = userDao.getUser(uid)
    fun getAllUsers(): Flow<List<User>> = userDao.getAllUsers()

    suspend fun saveUser(user: User) = withContext(Dispatchers.IO) {
        userDao.insertUser(user)
    }

    suspend fun updateUserRole(uid: String, newRole: UserRole) = withContext(Dispatchers.IO) {
        val user = userDao.getUser(uid).first() ?: return@withContext
        userDao.updateUser(user.copy(role = newRole))
    }

    // ================= Salons =================
    fun getAllSalons(): Flow<List<Salon>> = salonDao.getAllSalons()
    fun getSalon(salonId: String): Flow<Salon?> = salonDao.getSalon(salonId)
    fun getSalonsByOwner(ownerId: String): Flow<List<Salon>> = salonDao.getSalonsByOwner(ownerId)

    suspend fun updateSalonStatus(salonId: String, isOpen: Boolean, isQueuePaused: Boolean) = withContext(Dispatchers.IO) {
        salonDao.updateSalonStatus(salonId, isOpen, isQueuePaused)
    }

    suspend fun updateSalon(salon: Salon) = withContext(Dispatchers.IO) {
        salonDao.updateSalon(salon)
    }

    // ================= Services =================
    fun getServicesForSalon(salonId: String): Flow<List<SalonService>> = serviceDao.getServicesForSalon(salonId)
    fun getAllServices(): Flow<List<SalonService>> = serviceDao.getAllServices()

    suspend fun addService(service: SalonService) = withContext(Dispatchers.IO) {
        serviceDao.insertService(service)
    }

    suspend fun updateService(service: SalonService) = withContext(Dispatchers.IO) {
        serviceDao.updateService(service)
    }

    suspend fun deleteService(serviceId: String) = withContext(Dispatchers.IO) {
        serviceDao.deleteService(serviceId)
    }

    // ================= Staff =================
    fun getStaffForSalon(salonId: String): Flow<List<StaffMember>> = staffDao.getStaffForSalon(salonId)

    suspend fun addStaffMember(staff: StaffMember) = withContext(Dispatchers.IO) {
        staffDao.insertStaffMember(staff)
    }

    suspend fun toggleStaffAvailability(staffId: String, isAvailable: Boolean) = withContext(Dispatchers.IO) {
        staffDao.updateStaffAvailability(staffId, isAvailable)
    }

    // ================= Bookings =================
    fun getBookingsForCustomer(customerId: String): Flow<List<Booking>> = bookingDao.getBookingsForCustomer(customerId)
    fun getBookingsForSalon(salonId: String): Flow<List<Booking>> = bookingDao.getBookingsForSalon(salonId)
    fun getAllBookings(): Flow<List<Booking>> = bookingDao.getAllBookings()

    suspend fun createAppointmentBooking(
        customerId: String,
        salonId: String,
        serviceId: String,
        date: String,
        timeSlot: String,
        notes: String = ""
    ): Result<Booking> = withContext(Dispatchers.IO) {
        val user = userDao.getUser(customerId).first() ?: return@withContext Result.failure(Exception("Customer not found"))
        val salon = salonDao.getSalon(salonId).first() ?: return@withContext Result.failure(Exception("Salon not found"))
        val service = serviceDao.getService(serviceId).first() ?: return@withContext Result.failure(Exception("Service not found"))

        if (!salon.isOpen) {
            return@withContext Result.failure(Exception("Salon is currently closed"))
        }

        val bookingId = "bk_${UUID.randomUUID().toString().take(8)}"
        val booking = Booking(
            bookingId = bookingId,
            customerId = customerId,
            customerName = user.name,
            customerPhone = user.phone,
            salonId = salonId,
            salonName = salon.name,
            serviceId = serviceId,
            serviceName = service.name,
            servicePrice = service.price,
            serviceDuration = service.durationMinutes,
            date = date,
            timeSlot = timeSlot,
            status = BookingStatus.CONFIRMED,
            isQueueBooking = false,
            notes = notes,
            createdAt = System.currentTimeMillis()
        )
        bookingDao.insertBooking(booking)

        // Send confirmation notification
        notificationDao.insertNotification(
            NotificationItem(
                notificationId = "notif_${UUID.randomUUID().toString().take(8)}",
                userId = customerId,
                title = "Booking Confirmed at ${salon.name}",
                message = "Your appointment for ${service.name} is confirmed on $date at $timeSlot.",
                type = "BOOKING_CONFIRMED",
                relatedId = bookingId
            )
        )

        Result.success(booking)
    }

    // ================= Digital Queue Engine =================
    fun getActiveQueueForSalon(salonId: String): Flow<List<QueueEntry>> = queueDao.getActiveQueueForSalon(salonId)
    fun getActiveQueueForCustomer(customerId: String): Flow<List<QueueEntry>> = queueDao.getActiveQueueForCustomer(customerId)
    fun getAllActiveQueues(): Flow<List<QueueEntry>> = queueDao.getAllActiveQueues()

    suspend fun joinDigitalQueue(
        customerId: String,
        salonId: String,
        serviceId: String,
        notes: String = ""
    ): Result<QueueEntry> = withContext(Dispatchers.IO) {
        val user = userDao.getUser(customerId).first() ?: return@withContext Result.failure(Exception("Customer not found"))
        val salon = salonDao.getSalon(salonId).first() ?: return@withContext Result.failure(Exception("Salon not found"))
        val service = serviceDao.getService(serviceId).first() ?: return@withContext Result.failure(Exception("Service not found"))

        if (!salon.isOpen) {
            return@withContext Result.failure(Exception("Salon is currently closed"))
        }
        if (salon.isQueuePaused) {
            return@withContext Result.failure(Exception("Digital queue is temporarily paused by the salon"))
        }

        // Check if customer already has an active queue at this salon
        val existingActive = queueDao.getActiveQueueForCustomer(customerId).first()
        if (existingActive.any { it.salonId == salonId && it.status in listOf(QueueStatus.WAITING, QueueStatus.IN_PROGRESS) }) {
            return@withContext Result.failure(Exception("You already hold an active queue ticket at this salon"))
        }

        val activeList = queueDao.getActiveQueueForSalon(salonId).first()
        val waitingCount = activeList.count { it.status == QueueStatus.WAITING }
        val position = waitingCount + 1

        // Calculate dynamic wait time
        val chairs = maxOf(salon.totalChairs, 1)
        val estimatedWait = calculateEstimatedWait(activeList, service.durationMinutes, chairs)

        val ticketNumber = "T-${(100..999).random()}"
        val queueId = "q_${UUID.randomUUID().toString().take(8)}"
        val bookingId = "bk_q_${UUID.randomUUID().toString().take(8)}"

        val booking = Booking(
            bookingId = bookingId,
            customerId = customerId,
            customerName = user.name,
            customerPhone = user.phone,
            salonId = salonId,
            salonName = salon.name,
            serviceId = serviceId,
            serviceName = service.name,
            servicePrice = service.price,
            serviceDuration = service.durationMinutes,
            date = "Today",
            timeSlot = "Ticket $ticketNumber",
            status = BookingStatus.CONFIRMED,
            isQueueBooking = true,
            queuePosition = position,
            notes = notes,
            createdAt = System.currentTimeMillis()
        )
        bookingDao.insertBooking(booking)

        val queueEntry = QueueEntry(
            queueId = queueId,
            salonId = salonId,
            salonName = salon.name,
            customerId = customerId,
            customerName = user.name,
            customerPhone = user.phone,
            bookingId = bookingId,
            serviceId = serviceId,
            serviceName = service.name,
            serviceDuration = service.durationMinutes,
            ticketNumber = ticketNumber,
            position = position,
            status = QueueStatus.WAITING,
            estimatedWaitMinutes = estimatedWait,
            joinedAt = System.currentTimeMillis()
        )
        queueDao.insertQueueEntry(queueEntry)

        // Notification
        notificationDao.insertNotification(
            NotificationItem(
                notificationId = "notif_${UUID.randomUUID().toString().take(8)}",
                userId = customerId,
                title = "Joined Live Queue: #$position ($ticketNumber)",
                message = "You are #$position in line at ${salon.name}. Est. wait: $estimatedWait mins.",
                type = "QUEUE_UPDATE",
                relatedId = queueId
            )
        )

        Result.success(queueEntry)
    }

    suspend fun addWalkInCustomer(
        salonId: String,
        customerName: String,
        customerPhone: String,
        serviceId: String
    ): Result<QueueEntry> = withContext(Dispatchers.IO) {
        val salon = salonDao.getSalon(salonId).first() ?: return@withContext Result.failure(Exception("Salon not found"))
        val service = serviceDao.getService(serviceId).first() ?: return@withContext Result.failure(Exception("Service not found"))

        val activeList = queueDao.getActiveQueueForSalon(salonId).first()
        val waitingCount = activeList.count { it.status == QueueStatus.WAITING }
        val position = waitingCount + 1
        val chairs = maxOf(salon.totalChairs, 1)
        val estimatedWait = calculateEstimatedWait(activeList, service.durationMinutes, chairs)

        val ticketNumber = "W-${(100..999).random()}"
        val queueId = "q_walkin_${UUID.randomUUID().toString().take(8)}"
        val bookingId = "bk_walkin_${UUID.randomUUID().toString().take(8)}"

        val booking = Booking(
            bookingId = bookingId,
            customerId = "walkin_guest",
            customerName = customerName,
            customerPhone = customerPhone,
            salonId = salonId,
            salonName = salon.name,
            serviceId = serviceId,
            serviceName = service.name,
            servicePrice = service.price,
            serviceDuration = service.durationMinutes,
            date = "Today",
            timeSlot = "Walk-in $ticketNumber",
            status = BookingStatus.CONFIRMED,
            isQueueBooking = true,
            queuePosition = position,
            notes = "Walk-in customer added by salon desk",
            createdAt = System.currentTimeMillis()
        )
        bookingDao.insertBooking(booking)

        val entry = QueueEntry(
            queueId = queueId,
            salonId = salonId,
            salonName = salon.name,
            customerId = "walkin_guest",
            customerName = customerName,
            customerPhone = customerPhone,
            bookingId = bookingId,
            serviceId = serviceId,
            serviceName = service.name,
            serviceDuration = service.durationMinutes,
            ticketNumber = ticketNumber,
            position = position,
            status = QueueStatus.WAITING,
            estimatedWaitMinutes = estimatedWait,
            joinedAt = System.currentTimeMillis()
        )
        queueDao.insertQueueEntry(entry)
        Result.success(entry)
    }

    suspend fun startService(queueId: String, staffMember: StaffMember?) = withContext(Dispatchers.IO) {
        val entry = queueDao.getQueueEntry(queueId).first() ?: return@withContext
        val now = System.currentTimeMillis()

        val updatedEntry = entry.copy(
            status = QueueStatus.IN_PROGRESS,
            startedAt = now,
            staffId = staffMember?.staffId,
            staffName = staffMember?.name
        )
        queueDao.updateQueueEntry(updatedEntry)

        if (entry.bookingId.isNotEmpty()) {
            bookingDao.updateBookingStatus(entry.bookingId, BookingStatus.IN_PROGRESS)
        }

        // Notify customer
        if (entry.customerId != "walkin_guest") {
            notificationDao.insertNotification(
                NotificationItem(
                    notificationId = "notif_${UUID.randomUUID().toString().take(8)}",
                    userId = entry.customerId,
                    title = "Service Started!",
                    message = "Your service (${entry.serviceName}) has started at ${entry.salonName} with ${staffMember?.name ?: "your stylist"}.",
                    type = "SERVICE_STARTED",
                    relatedId = queueId
                )
            )
        }

        recalculateQueueForSalon(entry.salonId)
    }

    suspend fun completeService(queueId: String) = withContext(Dispatchers.IO) {
        val entry = queueDao.getQueueEntry(queueId).first() ?: return@withContext
        val now = System.currentTimeMillis()

        queueDao.markServiceCompleted(queueId, QueueStatus.COMPLETED, now)
        if (entry.bookingId.isNotEmpty()) {
            bookingDao.updateBookingStatus(entry.bookingId, BookingStatus.COMPLETED)
        }

        // Notify customer that service is done & they can review
        if (entry.customerId != "walkin_guest") {
            notificationDao.insertNotification(
                NotificationItem(
                    notificationId = "notif_${UUID.randomUUID().toString().take(8)}",
                    userId = entry.customerId,
                    title = "Service Completed! ✨",
                    message = "Thank you for visiting ${entry.salonName}. Please take a second to rate your experience!",
                    type = "SERVICE_COMPLETED",
                    relatedId = entry.bookingId
                )
            )
        }

        recalculateQueueForSalon(entry.salonId)
    }

    suspend fun cancelQueueEntry(queueId: String, reason: String = "Cancelled by user") = withContext(Dispatchers.IO) {
        val entry = queueDao.getQueueEntry(queueId).first() ?: return@withContext
        queueDao.updateQueueStatus(queueId, QueueStatus.CANCELLED)
        if (entry.bookingId.isNotEmpty()) {
            bookingDao.updateBookingStatus(entry.bookingId, BookingStatus.CANCELLED)
        }

        if (entry.customerId != "walkin_guest") {
            notificationDao.insertNotification(
                NotificationItem(
                    notificationId = "notif_${UUID.randomUUID().toString().take(8)}",
                    userId = entry.customerId,
                    title = "Queue Entry Cancelled",
                    message = "Your queue ticket ${entry.ticketNumber} at ${entry.salonName} was cancelled.",
                    type = "QUEUE_UPDATE",
                    relatedId = queueId
                )
            )
        }

        recalculateQueueForSalon(entry.salonId)
    }

    suspend fun markNoShow(queueId: String) = withContext(Dispatchers.IO) {
        val entry = queueDao.getQueueEntry(queueId).first() ?: return@withContext
        queueDao.updateQueueStatus(queueId, QueueStatus.NO_SHOW)
        if (entry.bookingId.isNotEmpty()) {
            bookingDao.updateBookingStatus(entry.bookingId, BookingStatus.NO_SHOW)
        }
        recalculateQueueForSalon(entry.salonId)
    }

    private suspend fun recalculateQueueForSalon(salonId: String) {
        val activeEntries = queueDao.getActiveQueueForSalon(salonId).first()
        val salon = salonDao.getSalon(salonId).first()
        val totalChairs = maxOf(salon?.totalChairs ?: 3, 1)

        val waitingEntries = activeEntries.filter { it.status == QueueStatus.WAITING }.sortedBy { it.joinedAt }

        var runningAccumulatedMinutes = 0
        waitingEntries.forEachIndexed { index, item ->
            val newPos = index + 1
            runningAccumulatedMinutes += (item.serviceDuration / totalChairs)
            val newWait = maxOf(5, runningAccumulatedMinutes)
            queueDao.updatePositionAndWait(item.queueId, newPos, newWait)

            // Alert customer when position drops to 1 or 2!
            if (newPos in 1..2 && item.customerId != "walkin_guest") {
                notificationDao.insertNotification(
                    NotificationItem(
                        notificationId = "notif_${UUID.randomUUID().toString().take(8)}",
                        userId = item.customerId,
                        title = "Your Turn is Approaching! (#$newPos in line)",
                        message = "Only ${newPos - 1} customer(s) ahead of you at ${item.salonName}. Please be near the salon entrance.",
                        type = "TURN_ALERT",
                        relatedId = item.queueId
                    )
                )
            }
        }
    }

    private fun calculateEstimatedWait(activeList: List<QueueEntry>, newServiceDuration: Int, chairs: Int): Int {
        val waitingDurationSum = activeList
            .filter { it.status == QueueStatus.WAITING }
            .sumOf { it.serviceDuration }
        val inProgressEstimatedRemaining = activeList
            .filter { it.status == QueueStatus.IN_PROGRESS }
            .sumOf { 10 } // estimate ~10 mins remaining for in-progress chairs
        val totalLoad = waitingDurationSum + inProgressEstimatedRemaining
        return maxOf(5, totalLoad / chairs)
    }

    // ================= Reviews =================
    fun getReviewsForSalon(salonId: String): Flow<List<Review>> = reviewDao.getReviewsForSalon(salonId)
    fun getAllReviews(): Flow<List<Review>> = reviewDao.getAllReviews()
    fun getReviewForBooking(bookingId: String): Flow<Review?> = reviewDao.getReviewForBooking(bookingId)

    suspend fun submitReview(
        bookingId: String,
        salonId: String,
        customerId: String,
        rating: Int,
        comment: String
    ): Result<Review> = withContext(Dispatchers.IO) {
        val booking = bookingDao.getBooking(bookingId).first() ?: return@withContext Result.failure(Exception("Booking not found"))
        if (booking.status != BookingStatus.COMPLETED) {
            return@withContext Result.failure(Exception("Reviews are only allowed after a service has been completed."))
        }

        val existing = reviewDao.getReviewForBooking(bookingId).first()
        if (existing != null) {
            return@withContext Result.failure(Exception("You have already reviewed this booking."))
        }

        val user = userDao.getUser(customerId).first()
        val review = Review(
            reviewId = "rev_${UUID.randomUUID().toString().take(8)}",
            bookingId = bookingId,
            salonId = salonId,
            customerId = customerId,
            customerName = user?.name ?: "Customer",
            customerPhoto = user?.photoUrl ?: "",
            rating = rating.coerceIn(1, 5),
            comment = comment.trim(),
            createdAt = System.currentTimeMillis()
        )
        reviewDao.insertReview(review)

        // Recalculate salon average rating
        val allSalonReviews = reviewDao.getReviewsForSalon(salonId).first()
        val avgRating = allSalonReviews.map { it.rating }.average()
        val salon = salonDao.getSalon(salonId).first()
        if (salon != null) {
            val rounded = (Math.round(avgRating * 10.0) / 10.0).coerceAtLeast(3.0)
            salonDao.updateSalon(salon.copy(rating = rounded, reviewCount = allSalonReviews.size))
        }

        Result.success(review)
    }

    suspend fun deleteReview(reviewId: String) = withContext(Dispatchers.IO) {
        reviewDao.deleteReview(reviewId)
    }

    // ================= Notifications =================
    fun getNotificationsForUser(userId: String): Flow<List<NotificationItem>> = notificationDao.getNotificationsForUser(userId)

    suspend fun markNotificationAsRead(notificationId: String) = withContext(Dispatchers.IO) {
        notificationDao.markAsRead(notificationId)
    }

    suspend fun markAllNotificationsAsRead(userId: String) = withContext(Dispatchers.IO) {
        notificationDao.markAllAsRead(userId)
    }

    // ================= Categories =================
    fun getAllCategories(): Flow<List<ServiceCategory>> = categoryDao.getAllCategories()

    suspend fun addCategory(category: ServiceCategory) = withContext(Dispatchers.IO) {
        categoryDao.insertCategory(category)
    }

    suspend fun deleteCategory(categoryId: String) = withContext(Dispatchers.IO) {
        categoryDao.deleteCategory(categoryId)
    }

    // ================= Admin Operations =================
    fun getAllAdminLogs(): Flow<List<AdminLog>> = adminLogDao.getAllLogs()

    suspend fun updateSalonVerification(
        adminId: String,
        adminName: String,
        salonId: String,
        newStatus: VerificationStatus,
        reason: String
    ) = withContext(Dispatchers.IO) {
        salonDao.updateVerificationStatus(salonId, newStatus)
        adminLogDao.insertLog(
            AdminLog(
                logId = "log_${UUID.randomUUID().toString().take(8)}",
                adminId = adminId,
                adminName = adminName,
                action = "VERIFICATION_CHANGE",
                targetType = "Salon",
                targetId = salonId,
                details = "Updated verification status to $newStatus. Reason: $reason",
                timestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun logAdminAction(adminId: String, adminName: String, action: String, targetType: String, targetId: String, details: String) = withContext(Dispatchers.IO) {
        adminLogDao.insertLog(
            AdminLog(
                logId = "log_${UUID.randomUUID().toString().take(8)}",
                adminId = adminId,
                adminName = adminName,
                action = action,
                targetType = targetType,
                targetId = targetId,
                details = details,
                timestamp = System.currentTimeMillis()
            )
        )
    }
}
