package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class UserRole {
    CUSTOMER,
    SALON_OWNER,
    ADMIN
}

enum class VerificationStatus {
    PENDING,
    APPROVED,
    REJECTED,
    SUSPENDED
}

enum class BookingStatus {
    PENDING,
    CONFIRMED,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED,
    NO_SHOW
}

enum class QueueStatus {
    WAITING,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED,
    NO_SHOW
}

@Entity(tableName = "users")
data class User(
    @PrimaryKey val uid: String,
    val name: String,
    val email: String,
    val phone: String,
    val photoUrl: String = "",
    val role: UserRole = UserRole.CUSTOMER,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "salons")
data class Salon(
    @PrimaryKey val salonId: String,
    val ownerId: String,
    val name: String,
    val description: String,
    val address: String,
    val city: String,
    val latitude: Double,
    val longitude: Double,
    val phone: String,
    val imageUrl: String,
    val rating: Double = 4.8,
    val reviewCount: Int = 120,
    val isOpen: Boolean = true,
    val openingHours: String = "09:00 AM - 08:00 PM",
    val isQueuePaused: Boolean = false,
    val verificationStatus: VerificationStatus = VerificationStatus.APPROVED,
    val startingPrice: Double = 25.0,
    val distanceKm: Double = 1.2,
    val totalChairs: Int = 4,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "services")
data class SalonService(
    @PrimaryKey val serviceId: String,
    val salonId: String,
    val name: String,
    val description: String,
    val price: Double,
    val durationMinutes: Int,
    val category: String,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "staff")
data class StaffMember(
    @PrimaryKey val staffId: String,
    val salonId: String,
    val name: String,
    val roleTitle: String,
    val isAvailable: Boolean = true,
    val chairNumber: Int = 1
)

@Entity(tableName = "bookings")
data class Booking(
    @PrimaryKey val bookingId: String,
    val customerId: String,
    val customerName: String,
    val customerPhone: String,
    val salonId: String,
    val salonName: String,
    val serviceId: String,
    val serviceName: String,
    val servicePrice: Double,
    val serviceDuration: Int,
    val date: String,
    val timeSlot: String,
    val status: BookingStatus = BookingStatus.CONFIRMED,
    val isQueueBooking: Boolean = false,
    val queuePosition: Int = 0,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "queues")
data class QueueEntry(
    @PrimaryKey val queueId: String,
    val salonId: String,
    val salonName: String,
    val customerId: String,
    val customerName: String,
    val customerPhone: String,
    val bookingId: String = "",
    val serviceId: String,
    val serviceName: String,
    val serviceDuration: Int,
    val ticketNumber: String,
    val position: Int,
    val status: QueueStatus = QueueStatus.WAITING,
    val estimatedWaitMinutes: Int = 15,
    val joinedAt: Long = System.currentTimeMillis(),
    val startedAt: Long? = null,
    val completedAt: Long? = null,
    val staffId: String? = null,
    val staffName: String? = null
)

@Entity(tableName = "reviews")
data class Review(
    @PrimaryKey val reviewId: String,
    val bookingId: String,
    val salonId: String,
    val customerId: String,
    val customerName: String,
    val customerPhoto: String = "",
    val rating: Int,
    val comment: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notifications")
data class NotificationItem(
    @PrimaryKey val notificationId: String,
    val userId: String,
    val title: String,
    val message: String,
    val type: String, // "QUEUE_UPDATE", "TURN_ALERT", "BOOKING_CONFIRMED", "SERVICE_COMPLETED"
    val isRead: Boolean = false,
    val timestamp: Long = System.currentTimeMillis(),
    val relatedId: String = ""
)

@Entity(tableName = "categories")
data class ServiceCategory(
    @PrimaryKey val categoryId: String,
    val name: String,
    val iconName: String,
    val serviceCount: Int = 0
)

@Entity(tableName = "admin_logs")
data class AdminLog(
    @PrimaryKey val logId: String,
    val adminId: String,
    val adminName: String,
    val action: String,
    val targetType: String,
    val targetId: String,
    val details: String,
    val timestamp: Long = System.currentTimeMillis()
)
