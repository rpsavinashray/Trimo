package com.example.data.local

import androidx.room.TypeConverter
import com.example.data.model.BookingStatus
import com.example.data.model.QueueStatus
import com.example.data.model.UserRole
import com.example.data.model.VerificationStatus

class Converters {
    @TypeConverter
    fun fromUserRole(value: UserRole): String = value.name

    @TypeConverter
    fun toUserRole(value: String): UserRole = try {
        UserRole.valueOf(value)
    } catch (_: Exception) {
        UserRole.CUSTOMER
    }

    @TypeConverter
    fun fromVerificationStatus(value: VerificationStatus): String = value.name

    @TypeConverter
    fun toVerificationStatus(value: String): VerificationStatus = try {
        VerificationStatus.valueOf(value)
    } catch (_: Exception) {
        VerificationStatus.PENDING
    }

    @TypeConverter
    fun fromBookingStatus(value: BookingStatus): String = value.name

    @TypeConverter
    fun toBookingStatus(value: String): BookingStatus = try {
        BookingStatus.valueOf(value)
    } catch (_: Exception) {
        BookingStatus.CONFIRMED
    }

    @TypeConverter
    fun fromQueueStatus(value: QueueStatus): String = value.name

    @TypeConverter
    fun toQueueStatus(value: String): QueueStatus = try {
        QueueStatus.valueOf(value)
    } catch (_: Exception) {
        QueueStatus.WAITING
    }
}
