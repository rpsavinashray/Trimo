package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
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
import com.example.data.model.VerificationStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE uid = :uid")
    fun getUser(uid: String): Flow<User?>

    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<User>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(users: List<User>)

    @Update
    suspend fun updateUser(user: User)
}

@Dao
interface SalonDao {
    @Query("SELECT * FROM salons")
    fun getAllSalons(): Flow<List<Salon>>

    @Query("SELECT * FROM salons WHERE salonId = :salonId")
    fun getSalon(salonId: String): Flow<Salon?>

    @Query("SELECT * FROM salons WHERE ownerId = :ownerId")
    fun getSalonsByOwner(ownerId: String): Flow<List<Salon>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSalon(salon: Salon)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSalons(salons: List<Salon>)

    @Update
    suspend fun updateSalon(salon: Salon)

    @Query("UPDATE salons SET isOpen = :isOpen, isQueuePaused = :isPaused WHERE salonId = :salonId")
    suspend fun updateSalonStatus(salonId: String, isOpen: Boolean, isPaused: Boolean)

    @Query("UPDATE salons SET verificationStatus = :status WHERE salonId = :salonId")
    suspend fun updateVerificationStatus(salonId: String, status: VerificationStatus)
}

@Dao
interface SalonServiceDao {
    @Query("SELECT * FROM services WHERE salonId = :salonId")
    fun getServicesForSalon(salonId: String): Flow<List<SalonService>>

    @Query("SELECT * FROM services")
    fun getAllServices(): Flow<List<SalonService>>

    @Query("SELECT * FROM services WHERE serviceId = :serviceId")
    fun getService(serviceId: String): Flow<SalonService?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertService(service: SalonService)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServices(services: List<SalonService>)

    @Update
    suspend fun updateService(service: SalonService)

    @Query("DELETE FROM services WHERE serviceId = :serviceId")
    suspend fun deleteService(serviceId: String)
}

@Dao
interface StaffDao {
    @Query("SELECT * FROM staff WHERE salonId = :salonId")
    fun getStaffForSalon(salonId: String): Flow<List<StaffMember>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStaff(staff: List<StaffMember>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStaffMember(staff: StaffMember)

    @Query("UPDATE staff SET isAvailable = :isAvailable WHERE staffId = :staffId")
    suspend fun updateStaffAvailability(staffId: String, isAvailable: Boolean)

    @Query("DELETE FROM staff WHERE staffId = :staffId")
    suspend fun deleteStaffMember(staffId: String)
}

@Dao
interface BookingDao {
    @Query("SELECT * FROM bookings WHERE customerId = :customerId ORDER BY createdAt DESC")
    fun getBookingsForCustomer(customerId: String): Flow<List<Booking>>

    @Query("SELECT * FROM bookings WHERE salonId = :salonId ORDER BY createdAt DESC")
    fun getBookingsForSalon(salonId: String): Flow<List<Booking>>

    @Query("SELECT * FROM bookings ORDER BY createdAt DESC")
    fun getAllBookings(): Flow<List<Booking>>

    @Query("SELECT * FROM bookings WHERE bookingId = :bookingId")
    fun getBooking(bookingId: String): Flow<Booking?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: Booking)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookings(bookings: List<Booking>)

    @Query("UPDATE bookings SET status = :status WHERE bookingId = :bookingId")
    suspend fun updateBookingStatus(bookingId: String, status: BookingStatus)
}

@Dao
interface QueueDao {
    @Query("SELECT * FROM queues WHERE salonId = :salonId AND status IN ('WAITING', 'IN_PROGRESS') ORDER BY position ASC, joinedAt ASC")
    fun getActiveQueueForSalon(salonId: String): Flow<List<QueueEntry>>

    @Query("SELECT * FROM queues WHERE salonId = :salonId ORDER BY joinedAt DESC")
    fun getAllQueueHistoryForSalon(salonId: String): Flow<List<QueueEntry>>

    @Query("SELECT * FROM queues WHERE customerId = :customerId AND status IN ('WAITING', 'IN_PROGRESS') ORDER BY joinedAt DESC")
    fun getActiveQueueForCustomer(customerId: String): Flow<List<QueueEntry>>

    @Query("SELECT * FROM queues WHERE status IN ('WAITING', 'IN_PROGRESS') ORDER BY position ASC")
    fun getAllActiveQueues(): Flow<List<QueueEntry>>

    @Query("SELECT * FROM queues WHERE queueId = :queueId")
    fun getQueueEntry(queueId: String): Flow<QueueEntry?>

    @Query("SELECT * FROM queues WHERE bookingId = :bookingId")
    fun getQueueEntryByBookingId(bookingId: String): Flow<QueueEntry?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQueueEntry(entry: QueueEntry)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQueueEntries(entries: List<QueueEntry>)

    @Update
    suspend fun updateQueueEntry(entry: QueueEntry)

    @Query("UPDATE queues SET status = :status, startedAt = :time WHERE queueId = :queueId")
    suspend fun markServiceStarted(queueId: String, status: QueueStatus, time: Long)

    @Query("UPDATE queues SET status = :status, completedAt = :time WHERE queueId = :queueId")
    suspend fun markServiceCompleted(queueId: String, status: QueueStatus, time: Long)

    @Query("UPDATE queues SET status = :status WHERE queueId = :queueId")
    suspend fun updateQueueStatus(queueId: String, status: QueueStatus)

    @Query("UPDATE queues SET position = :newPosition, estimatedWaitMinutes = :newWait WHERE queueId = :queueId")
    suspend fun updatePositionAndWait(queueId: String, newPosition: Int, newWait: Int)

    @Query("DELETE FROM queues WHERE queueId = :queueId")
    suspend fun deleteQueueEntry(queueId: String)
}

@Dao
interface ReviewDao {
    @Query("SELECT * FROM reviews WHERE salonId = :salonId ORDER BY createdAt DESC")
    fun getReviewsForSalon(salonId: String): Flow<List<Review>>

    @Query("SELECT * FROM reviews WHERE bookingId = :bookingId")
    fun getReviewForBooking(bookingId: String): Flow<Review?>

    @Query("SELECT * FROM reviews ORDER BY createdAt DESC")
    fun getAllReviews(): Flow<List<Review>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: Review)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReviews(reviews: List<Review>)

    @Query("DELETE FROM reviews WHERE reviewId = :reviewId")
    suspend fun deleteReview(reviewId: String)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications WHERE userId = :userId ORDER BY timestamp DESC")
    fun getNotificationsForUser(userId: String): Flow<List<NotificationItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationItem)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(notifications: List<NotificationItem>)

    @Query("UPDATE notifications SET isRead = 1 WHERE notificationId = :notificationId")
    suspend fun markAsRead(notificationId: String)

    @Query("UPDATE notifications SET isRead = 1 WHERE userId = :userId")
    suspend fun markAllAsRead(userId: String)
}

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories")
    fun getAllCategories(): Flow<List<ServiceCategory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(categories: List<ServiceCategory>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: ServiceCategory)

    @Query("DELETE FROM categories WHERE categoryId = :categoryId")
    suspend fun deleteCategory(categoryId: String)
}

@Dao
interface AdminLogDao {
    @Query("SELECT * FROM admin_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<AdminLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: AdminLog)
}
