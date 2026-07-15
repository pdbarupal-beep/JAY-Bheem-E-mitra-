package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey val id: String, // "customer_demo", "operator_demo", "admin_demo"
    val role: String, // "CUSTOMER", "OPERATOR", "ADMIN"
    val name: String,
    val mobile: String,
    val address: String,
    val ipAddress: String = "",
    val username: String = "",
    val password: String = "1234",
    val email: String = "",
    val gender: String = "",
    val dob: String = "",
    val aadharNo: String = "",
    val janAadharNo: String = "",
    val referralCode: String = "",
    val earnings: Int = 0
)

@Entity(tableName = "e_mitra_services")
data class EMitraService(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nameHindi: String,
    val nameEnglish: String,
    val categoryHindi: String,
    val categoryEnglish: String,
    val directLink: String,
    val descriptionHindi: String,
    val descriptionEnglish: String,
    val requiredDocumentsHindi: String, // Comma or newline separated list
    val requiredDocumentsEnglish: String,
    val rating: Float = 4.8f,
    val isGovernment: Boolean = true
)

@Entity(tableName = "doorstep_bookings")
data class DoorstepBooking(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val customerName: String,
    val customerPhone: String,
    val address: String,
    val serviceId: Int,
    val serviceNameHindi: String,
    val serviceNameEnglish: String,
    val bookingDate: String,
    val bookingTime: String,
    val status: String, // "PENDING", "ASSIGNED", "IN_PROGRESS", "COMPLETED", "REJECTED"
    val documentPath: String = "", // Saved absolute file path of uploaded document image
    val remark: String = "",
    val operatorId: String = "", // Assigned operator profile id
    val operatorName: String = "",
    val paymentStatus: String = "PENDING", // "PENDING", "PAID", "FAILED"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_notifications")
data class UserNotification(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val customerPhone: String,
    val bookingId: Int,
    val serviceNameEnglish: String,
    val serviceNameHindi: String,
    val oldStatus: String,
    val newStatus: String,
    val remark: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)
