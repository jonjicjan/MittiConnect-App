package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.MittiDatabase
import com.example.data.model.AppLanguage
import com.example.data.model.JobEntity
import com.example.data.model.NotificationEntity
import com.example.data.model.StringTranslations
import com.example.data.model.TransactionEntity
import com.example.data.model.UserProfileEntity
import com.example.data.model.WorkerEntity
import com.example.data.remote.CropAnalysisResult
import com.example.data.remote.ParsedVoiceJob
import com.example.data.repository.MittiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MittiViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MittiRepository

    val allJobs: StateFlow<List<JobEntity>>
    val allWorkers: StateFlow<List<WorkerEntity>>
    val allTransactions: StateFlow<List<TransactionEntity>>
    val allNotifications: StateFlow<List<NotificationEntity>>
    val userProfile: StateFlow<UserProfileEntity?>

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _currentLanguage = MutableStateFlow(AppLanguage.ENGLISH)
    val currentLanguage: StateFlow<AppLanguage> = _currentLanguage.asStateFlow()

    private val _activeTab = MutableStateFlow(0)
    val activeTab: StateFlow<Int> = _activeTab.asStateFlow()

    private val _isFarmerRole = MutableStateFlow(true)
    val isFarmerRole: StateFlow<Boolean> = _isFarmerRole.asStateFlow()

    private val _isVoiceAssistantOpen = MutableStateFlow(false)
    val isVoiceAssistantOpen: StateFlow<Boolean> = _isVoiceAssistantOpen.asStateFlow()

    private val _isPostJobModalOpen = MutableStateFlow(false)
    val isPostJobModalOpen: StateFlow<Boolean> = _isPostJobModalOpen.asStateFlow()

    private val _isCropDiseaseModalOpen = MutableStateFlow(false)
    val isCropDiseaseModalOpen: StateFlow<Boolean> = _isCropDiseaseModalOpen.asStateFlow()

    private val _isAdminPanelOpen = MutableStateFlow(false)
    val isAdminPanelOpen: StateFlow<Boolean> = _isAdminPanelOpen.asStateFlow()

    private val _selectedInvoice = MutableStateFlow<TransactionEntity?>(null)
    val selectedInvoice: StateFlow<TransactionEntity?> = _selectedInvoice.asStateFlow()

    private val _parsedVoiceJob = MutableStateFlow<ParsedVoiceJob?>(null)
    val parsedVoiceJob: StateFlow<ParsedVoiceJob?> = _parsedVoiceJob.asStateFlow()

    private val _voiceLoading = MutableStateFlow(false)
    val voiceLoading: StateFlow<Boolean> = _voiceLoading.asStateFlow()

    private val _cropAnalysisResult = MutableStateFlow<CropAnalysisResult?>(null)
    val cropAnalysisResult: StateFlow<CropAnalysisResult?> = _cropAnalysisResult.asStateFlow()

    private val _cropLoading = MutableStateFlow(false)
    val cropLoading: StateFlow<Boolean> = _cropLoading.asStateFlow()

    private val _workerAvailable = MutableStateFlow(true)
    val workerAvailable: StateFlow<Boolean> = _workerAvailable.asStateFlow()

    private val _showToastMessage = MutableStateFlow<String?>(null)
    val showToastMessage: StateFlow<String?> = _showToastMessage.asStateFlow()

    init {
        val database = MittiDatabase.getDatabase(application)
        repository = MittiRepository(database.mittiDao())

        allJobs = repository.allJobs.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        allWorkers = repository.allWorkers.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        allTransactions = repository.allTransactions.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        allNotifications = repository.allNotifications.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        userProfile = repository.userProfile.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            null
        )

        viewModelScope.launch {
            repository.seedInitialDataIfNeeded()
        }
    }

    fun tr(key: String): String {
        return StringTranslations.get(key, _currentLanguage.value)
    }

    fun setLanguage(language: AppLanguage) {
        _currentLanguage.value = language
        viewModelScope.launch {
            val current = userProfile.value
            if (current != null) {
                repository.saveUserProfile(current.copy(language = language.code))
            }
        }
    }

    fun setActiveTab(index: Int) {
        _activeTab.value = index
    }

    fun toggleRole() {
        val newRoleIsFarmer = !_isFarmerRole.value
        _isFarmerRole.value = newRoleIsFarmer
        viewModelScope.launch {
            val current = userProfile.value
            if (current != null) {
                repository.saveUserProfile(current.copy(role = if (newRoleIsFarmer) "FARMER" else "WORKER"))
            }
        }
    }

    fun setVoiceAssistantOpen(open: Boolean) {
        _isVoiceAssistantOpen.value = open
        if (!open) {
            _parsedVoiceJob.value = null
        }
    }

    fun setPostJobModalOpen(open: Boolean) {
        _isPostJobModalOpen.value = open
    }

    fun setCropDiseaseModalOpen(open: Boolean) {
        _isCropDiseaseModalOpen.value = open
        if (!open) {
            _cropAnalysisResult.value = null
        }
    }

    fun setAdminPanelOpen(open: Boolean) {
        _isAdminPanelOpen.value = open
    }

    fun setSelectedInvoice(transaction: TransactionEntity?) {
        _selectedInvoice.value = transaction
    }

    fun toggleWorkerAvailability() {
        _workerAvailable.value = !_workerAvailable.value
    }

    fun clearToast() {
        _showToastMessage.value = null
    }

    fun processVoicePrompt(promptText: String) {
        viewModelScope.launch {
            _voiceLoading.value = true
            val parsed = repository.parseVoicePrompt(promptText)
            _parsedVoiceJob.value = parsed
            _voiceLoading.value = false
        }
    }

    fun analyzeCropDisease(crop: String, symptom: String) {
        viewModelScope.launch {
            _cropLoading.value = true
            val result = repository.analyzeCropDisease(crop, symptom)
            _cropAnalysisResult.value = result
            _cropLoading.value = false
        }
    }

    fun createJob(
        workType: String,
        workersCount: Int,
        date: String,
        location: String,
        dailyWage: Int,
        isAI: Boolean = false
    ) {
        viewModelScope.launch {
            val newJob = JobEntity(
                title = "$workType Needed",
                workType = workType,
                workersCount = workersCount,
                date = date,
                location = location,
                dailyWage = dailyWage,
                status = "OPEN",
                farmerName = userProfile.value?.name ?: "Ramesh Kumar",
                isAIGenerated = isAI
            )
            val id = repository.insertJob(newJob)

            // Auto create notification
            repository.markNotificationRead(1) // dummy trigger
            repository.allNotifications // touch
            _showToastMessage.value = "Job posted successfully! Workers in Mandya notified ✅"
            _isPostJobModalOpen.value = false
            _isVoiceAssistantOpen.value = false
        }
    }

    fun acceptJob(job: JobEntity) {
        viewModelScope.launch {
            val updated = job.copy(
                acceptedWorkersCount = job.acceptedWorkersCount + 1,
                status = if (job.acceptedWorkersCount + 1 >= job.workersCount) "IN_PROGRESS" else "OPEN"
            )
            repository.updateJob(updated)

            // Create transaction entry preview
            val fee = (job.dailyWage * 0.05).toInt()
            val transaction = TransactionEntity(
                jobId = job.id,
                jobTitle = job.title,
                amount = job.dailyWage,
                serviceFee = fee,
                type = "RECEIVED",
                date = "Today",
                status = "SUCCESS",
                partyName = job.farmerName,
                invoiceNumber = "INV-2026-${(1000..9999).random()}"
            )
            repository.insertTransaction(transaction)

            _showToastMessage.value = "Job Accepted! Payment locked in Mitti Escrow 💰"
        }
    }

    fun markJobCompleted(job: JobEntity) {
        viewModelScope.launch {
            val updated = job.copy(status = "COMPLETED")
            repository.updateJob(updated)

            val totalAmount = job.dailyWage * job.workersCount
            val fee = (totalAmount * 0.05).toInt()
            val transaction = TransactionEntity(
                jobId = job.id,
                jobTitle = "${job.workType} Payout",
                amount = totalAmount,
                serviceFee = fee,
                type = "PAID",
                date = "Today",
                status = "SUCCESS",
                partyName = "Assigned Workers (${job.workersCount})",
                invoiceNumber = "INV-2026-${(1000..9999).random()}"
            )
            repository.insertTransaction(transaction)

            _showToastMessage.value = "Job completed! ₹$totalAmount disbursed to workers."
        }
    }

    fun loginUser(name: String, phone: String, role: String, village: String, farmSize: Float) {
        val isFarmer = role == "FARMER"
        _isFarmerRole.value = isFarmer
        viewModelScope.launch {
            val profile = UserProfileEntity(
                name = name,
                phone = phone,
                role = role,
                village = village,
                farmSizeAcres = farmSize,
                language = _currentLanguage.value.code
            )
            repository.saveUserProfile(profile)
            _isLoggedIn.value = true
            _showToastMessage.value = "Welcome back, $name! Logged in as ${if (isFarmer) "Farmer" else "Worker"}"
        }
    }

    fun logoutUser() {
        _isLoggedIn.value = false
        _showToastMessage.value = "Logged out successfully"
    }
}
