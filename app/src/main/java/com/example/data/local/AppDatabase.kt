package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.data.model.AdminLog
import com.example.data.model.Booking
import com.example.data.model.NotificationItem
import com.example.data.model.QueueEntry
import com.example.data.model.Review
import com.example.data.model.Salon
import com.example.data.model.SalonService
import com.example.data.model.ServiceCategory
import com.example.data.model.StaffMember
import com.example.data.model.User

@Database(
    entities = [
        User::class,
        Salon::class,
        SalonService::class,
        StaffMember::class,
        Booking::class,
        QueueEntry::class,
        Review::class,
        NotificationItem::class,
        ServiceCategory::class,
        AdminLog::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun salonDao(): SalonDao
    abstract fun serviceDao(): SalonServiceDao
    abstract fun staffDao(): StaffDao
    abstract fun bookingDao(): BookingDao
    abstract fun queueDao(): QueueDao
    abstract fun reviewDao(): ReviewDao
    abstract fun notificationDao(): NotificationDao
    abstract fun categoryDao(): CategoryDao
    abstract fun adminLogDao(): AdminLogDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "trimo_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
