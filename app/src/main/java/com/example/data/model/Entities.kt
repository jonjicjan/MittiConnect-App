package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "jobs")
data class JobEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val workType: String, // e.g. Harvesting, Planting, Tractor Driver, Irrigation, Weeding, Other
    val workersCount: Int,
    val date: String,
    val location: String,
    val dailyWage: Int,
    val status: String = "OPEN", // OPEN, IN_PROGRESS, COMPLETED, CANCELLED
    val farmerName: String = "Ramesh Kumar",
    val farmerPhone: String = "+91 98765 43210",
    val createdAt: Long = System.currentTimeMillis(),
    val isAIGenerated: Boolean = false,
    val acceptedWorkersCount: Int = 0
)

@Entity(tableName = "workers")
data class WorkerEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String,
    val village: String,
    val skills: String,
    val rating: Float = 4.8f,
    val isAvailable: Boolean = true,
    val completedJobs: Int = 12,
    val earnings: Int = 7800
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val jobId: Int,
    val jobTitle: String,
    val amount: Int,
    val serviceFee: Int, // 5% fee
    val type: String, // PAID, RECEIVED
    val date: String,
    val status: String = "SUCCESS",
    val partyName: String,
    val invoiceNumber: String
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val message: String,
    val category: String, // ALERT_WEATHER, HARVEST_REMINDER, GOVT_SCHEME, JOB_UPDATE
    val timeAgo: String,
    val isRead: Boolean = false,
    val actionUrl: String? = null
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "Ramesh Kumar",
    val phone: String = "+91 98765 43210",
    val role: String = "FARMER", // FARMER, WORKER
    val language: String = "en",
    val farmSizeAcres: Float = 4.5f,
    val village: String = "Mandya",
    val district: String = "Mandya District",
    val state: String = "Karnataka",
    val isVerified: Boolean = true,
    val rating: Float = 4.9f
)
