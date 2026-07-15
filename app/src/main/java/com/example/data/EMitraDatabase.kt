package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [UserProfile::class, EMitraService::class, DoorstepBooking::class, UserNotification::class], version = 5, exportSchema = false)
abstract class EMitraDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun eMitraServiceDao(): EMitraServiceDao
    abstract fun doorstepBookingDao(): DoorstepBookingDao
    abstract fun userNotificationDao(): UserNotificationDao

    companion object {
        @Volatile
        private var INSTANCE: EMitraDatabase? = null

        fun getDatabase(context: Context): EMitraDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    EMitraDatabase::class.java,
                    "e_mitra_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
