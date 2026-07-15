package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profiles WHERE id = :id LIMIT 1")
    suspend fun getUserProfileById(id: String): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(profile: UserProfile)

    @Query("SELECT * FROM user_profiles")
    fun getAllUserProfiles(): Flow<List<UserProfile>>
}

@Dao
interface EMitraServiceDao {
    @Query("SELECT * FROM e_mitra_services ORDER BY categoryEnglish ASC")
    fun getAllServices(): Flow<List<EMitraService>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertService(service: EMitraService)

    @Query("DELETE FROM e_mitra_services WHERE id = :id")
    suspend fun deleteServiceById(id: Int)
}

@Dao
interface DoorstepBookingDao {
    @Query("SELECT * FROM doorstep_bookings ORDER BY timestamp DESC")
    fun getAllBookings(): Flow<List<DoorstepBooking>>

    @Query("SELECT * FROM doorstep_bookings WHERE customerPhone = :phone ORDER BY timestamp DESC")
    fun getBookingsByPhone(phone: String): Flow<List<DoorstepBooking>>

    @Query("SELECT * FROM doorstep_bookings WHERE operatorId = :operatorId ORDER BY timestamp DESC")
    fun getBookingsByOperator(operatorId: String): Flow<List<DoorstepBooking>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: DoorstepBooking)

    @Query("UPDATE doorstep_bookings SET status = :status, remark = :remark, operatorId = :operatorId, operatorName = :operatorName WHERE id = :id")
    suspend fun updateBookingStatusAndOperator(id: Int, status: String, remark: String, operatorId: String, operatorName: String)

    @Query("UPDATE doorstep_bookings SET status = :status, remark = :remark WHERE id = :id")
    suspend fun updateBookingStatusOnly(id: Int, status: String, remark: String)

    @Query("UPDATE doorstep_bookings SET paymentStatus = :paymentStatus WHERE id = :id")
    suspend fun updatePaymentStatus(id: Int, paymentStatus: String)

    @Query("DELETE FROM doorstep_bookings WHERE id = :id")
    suspend fun deleteBookingById(id: Int)
}

@Dao
interface UserNotificationDao {
    @Query("SELECT * FROM user_notifications WHERE customerPhone = :phone ORDER BY timestamp DESC")
    fun getNotificationsByPhone(phone: String): Flow<List<UserNotification>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: UserNotification)

    @Query("UPDATE user_notifications SET isRead = 1 WHERE id = :id")
    suspend fun markAsRead(id: Int)

    @Query("UPDATE user_notifications SET isRead = 1 WHERE customerPhone = :phone")
    suspend fun markAllAsRead(phone: String)

    @Query("DELETE FROM user_notifications WHERE id = :id")
    suspend fun deleteNotificationById(id: Int)

    @Query("DELETE FROM user_notifications WHERE customerPhone = :phone")
    suspend fun clearAllNotifications(phone: String)
}
