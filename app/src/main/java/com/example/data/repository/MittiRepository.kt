package com.example.data.repository

import com.example.data.local.MittiDao
import com.example.data.model.JobEntity
import com.example.data.model.NotificationEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.UserProfileEntity
import com.example.data.model.WorkerEntity
import com.example.data.remote.CropAnalysisResult
import com.example.data.remote.GeminiApiClient
import com.example.data.remote.ParsedVoiceJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class MittiRepository(private val dao: MittiDao) {

    val allJobs: Flow<List<JobEntity>> = dao.getAllJobs()
    val allWorkers: Flow<List<WorkerEntity>> = dao.getAllWorkers()
    val allTransactions: Flow<List<TransactionEntity>> = dao.getAllTransactions()
    val allNotifications: Flow<List<NotificationEntity>> = dao.getAllNotifications()
    val userProfile: Flow<UserProfileEntity?> = dao.getUserProfile()

    suspend fun seedInitialDataIfNeeded() {
        val existingProfile = userProfile.firstOrNull()
        if (existingProfile == null) {
            dao.saveUserProfile(
                UserProfileEntity(
                    id = 1,
                    name = "Ramesh Kumar",
                    phone = "+91 98765 43210",
                    role = "FARMER",
                    language = "en",
                    farmSizeAcres = 4.5f,
                    village = "Mandya",
                    district = "Mandya District",
                    state = "Karnataka",
                    isVerified = true,
                    rating = 4.9f
                )
            )

            // Seed sample jobs
            val sampleJobs = listOf(
                JobEntity(
                    title = "Paddy Harvesting 🌾",
                    workType = "Harvesting",
                    workersCount = 6,
                    date = "Tomorrow, 7:00 AM",
                    location = "Mandya Sector 4",
                    dailyWage = 650,
                    status = "OPEN",
                    farmerName = "Ramesh Kumar",
                    acceptedWorkersCount = 3
                ),
                JobEntity(
                    title = "Sugarcane Planting 🌱",
                    workType = "Planting",
                    workersCount = 4,
                    date = "Aug 5, 2026",
                    location = "Koppa Village",
                    dailyWage = 600,
                    status = "OPEN",
                    farmerName = "Ramesh Kumar",
                    acceptedWorkersCount = 2
                ),
                JobEntity(
                    title = "Tractor Plowing 🚜",
                    workType = "Tractor Driver",
                    workersCount = 1,
                    date = "Aug 6, 2026",
                    location = "Mandya North",
                    dailyWage = 1200,
                    status = "COMPLETED",
                    farmerName = "Ramesh Kumar",
                    acceptedWorkersCount = 1
                ),
                JobEntity(
                    title = "Drip Irrigation Setup 💧",
                    workType = "Irrigation",
                    workersCount = 3,
                    date = "Aug 8, 2026",
                    location = "Mandya West",
                    dailyWage = 700,
                    status = "OPEN",
                    farmerName = "Ramesh Kumar",
                    acceptedWorkersCount = 0
                )
            )
            sampleJobs.forEach { dao.insertJob(it) }

            // Seed sample workers
            val sampleWorkers = listOf(
                WorkerEntity(
                    name = "Suresh Gowda",
                    phone = "+91 91234 56789",
                    village = "Koppa",
                    skills = "Harvesting, Plowing",
                    rating = 4.9f,
                    isAvailable = true,
                    completedJobs = 24,
                    earnings = 15600
                ),
                WorkerEntity(
                    name = "Lakshmi Bai",
                    phone = "+91 92345 67890",
                    village = "Mandya",
                    skills = "Planting, Weeding",
                    rating = 4.8f,
                    isAvailable = true,
                    completedJobs = 18,
                    earnings = 11200
                ),
                WorkerEntity(
                    name = "Venkatesh M.",
                    phone = "+91 93456 78901",
                    village = "Srirangapatna",
                    skills = "Tractor Driver, Irrigation",
                    rating = 5.0f,
                    isAvailable = false,
                    completedJobs = 31,
                    earnings = 24800
                )
            )
            sampleWorkers.forEach { dao.insertWorker(it) }

            // Seed sample transactions
            val sampleTransactions = listOf(
                TransactionEntity(
                    jobId = 101,
                    jobTitle = "Tractor Plowing",
                    amount = 1200,
                    serviceFee = 60,
                    type = "PAID",
                    date = "Aug 02, 2026",
                    status = "SUCCESS",
                    partyName = "Venkatesh M.",
                    invoiceNumber = "INV-2026-0801"
                ),
                TransactionEntity(
                    jobId = 102,
                    jobTitle = "Paddy Weeding",
                    amount = 2400,
                    serviceFee = 120,
                    type = "PAID",
                    date = "Jul 28, 2026",
                    status = "SUCCESS",
                    partyName = "Lakshmi Bai & Team",
                    invoiceNumber = "INV-2026-0728"
                ),
                TransactionEntity(
                    jobId = 103,
                    jobTitle = "Worker Wage Payout",
                    amount = 1800,
                    serviceFee = 90,
                    type = "RECEIVED",
                    date = "Jul 25, 2026",
                    status = "SUCCESS",
                    partyName = "Mandya Agri Co-op",
                    invoiceNumber = "INV-2026-0725"
                )
            )
            sampleTransactions.forEach { dao.insertTransaction(it) }

            // Seed sample notifications
            val sampleNotifications = listOf(
                NotificationEntity(
                    title = "⚠️ Weather Warning",
                    message = "Heavy rain predicted in Mandya district tomorrow afternoon. Complete harvesting early!",
                    category = "ALERT_WEATHER",
                    timeAgo = "10 mins ago"
                ),
                NotificationEntity(
                    title = "🌾 Harvest Reminder",
                    message = "Your Paddy Field #2 has reached 90% maturity. Post job for workers today.",
                    category = "HARVEST_REMINDER",
                    timeAgo = "1 hour ago"
                ),
                NotificationEntity(
                    title = "🏛️ Government Scheme",
                    message = "PM-KISAN 17th Installment released. Check your linked bank account.",
                    category = "GOVT_SCHEME",
                    timeAgo = "Yesterday"
                ),
                NotificationEntity(
                    title = "👷 Worker Application",
                    message = "Suresh Gowda accepted your Paddy Harvesting job request.",
                    category = "JOB_UPDATE",
                    timeAgo = "2 days ago"
                )
            )
            sampleNotifications.forEach { dao.insertNotification(it) }
        }
    }

    suspend fun insertJob(job: JobEntity): Long {
        return dao.insertJob(job)
    }

    suspend fun updateJob(job: JobEntity) {
        dao.updateJob(job)
    }

    suspend fun deleteJob(id: Int) {
        dao.deleteJob(id)
    }

    suspend fun insertTransaction(transaction: TransactionEntity) {
        dao.insertTransaction(transaction)
    }

    suspend fun markNotificationRead(id: Int) {
        dao.markNotificationRead(id)
    }

    suspend fun saveUserProfile(profile: UserProfileEntity) {
        dao.saveUserProfile(profile)
    }

    suspend fun parseVoicePrompt(prompt: String): ParsedVoiceJob {
        return GeminiApiClient.parseVoicePromptToJob(prompt)
    }

    suspend fun analyzeCropDisease(crop: String, symptom: String): CropAnalysisResult {
        return GeminiApiClient.analyzeCropDisease(crop, symptom)
    }
}
