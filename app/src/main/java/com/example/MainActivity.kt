package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.AIVoiceMicDialog
import com.example.ui.components.CropDiseaseDialog
import com.example.ui.components.InvoiceDialog
import com.example.ui.components.PostJobModal
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AuthLoginScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JobsScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.BorderLight
import com.example.ui.theme.GreenPrimary
import com.example.ui.theme.MittiConnectTheme
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.MittiViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MittiViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MittiConnectTheme {
                MittiConnectApp(viewModel)
            }
        }
    }
}

@Composable
fun MittiConnectApp(viewModel: MittiViewModel) {
    val context = LocalContext.current

    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()
    val isFarmerRole by viewModel.isFarmerRole.collectAsStateWithLifecycle()
    val currentLanguage by viewModel.currentLanguage.collectAsStateWithLifecycle()

    val jobs by viewModel.allJobs.collectAsStateWithLifecycle()
    val workers by viewModel.allWorkers.collectAsStateWithLifecycle()
    val transactions by viewModel.allTransactions.collectAsStateWithLifecycle()
    val notifications by viewModel.allNotifications.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()

    val isVoiceOpen by viewModel.isVoiceAssistantOpen.collectAsStateWithLifecycle()
    val isPostJobOpen by viewModel.isPostJobModalOpen.collectAsStateWithLifecycle()
    val isCropDoctorOpen by viewModel.isCropDiseaseModalOpen.collectAsStateWithLifecycle()
    val isAdminOpen by viewModel.isAdminPanelOpen.collectAsStateWithLifecycle()
    val selectedInvoice by viewModel.selectedInvoice.collectAsStateWithLifecycle()

    val parsedVoiceJob by viewModel.parsedVoiceJob.collectAsStateWithLifecycle()
    val voiceLoading by viewModel.voiceLoading.collectAsStateWithLifecycle()
    val cropResult by viewModel.cropAnalysisResult.collectAsStateWithLifecycle()
    val cropLoading by viewModel.cropLoading.collectAsStateWithLifecycle()
    val workerAvailable by viewModel.workerAvailable.collectAsStateWithLifecycle()
    val toastMsg by viewModel.showToastMessage.collectAsStateWithLifecycle()

    LaunchedEffect(toastMsg) {
        toastMsg?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearToast()
        }
    }

    if (!isLoggedIn) {
        AuthLoginScreen(
            currentLanguage = currentLanguage,
            onSelectLanguage = { viewModel.setLanguage(it) },
            onLoginSuccess = { name, phone, role, village, farmSize ->
                viewModel.loginUser(name, phone, role, village, farmSize)
            }
        )
        return
    }

    if (isAdminOpen) {
        AdminDashboardScreen(
            jobs = jobs,
            workers = workers,
            transactions = transactions,
            onCloseAdmin = { viewModel.setAdminPanelOpen(false) }
        )
        return
    }

    Scaffold(
        bottomBar = {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.BottomCenter
            ) {
                    NavigationBar(
                        containerColor = Color.White,
                        tonalElevation = 8.dp,
                        modifier = Modifier
                            .border(1.dp, BorderLight)
                            .testTag("bottom_navigation_bar")
                    ) {
                        val tabs = listOf(
                            Triple(0, viewModel.tr("home"), Icons.Filled.Home to Icons.Outlined.Home),
                            Triple(1, viewModel.tr("jobs"), Icons.Filled.Work to Icons.Outlined.Work),
                            Triple(-1, "", null),
                            Triple(2, viewModel.tr("wallet"), Icons.Filled.AccountBalanceWallet to Icons.Outlined.AccountBalanceWallet),
                            Triple(4, viewModel.tr("profile"), Icons.Filled.Person to Icons.Outlined.Person)
                        )

                        tabs.forEach { (index, label, iconPair) ->
                            if (index == -1) {
                                Spacer(modifier = Modifier.weight(1f))
                            } else {
                                val isSelected = activeTab == index
                                NavigationBarItem(
                                    selected = isSelected,
                                    onClick = { viewModel.setActiveTab(index) },
                                    icon = {
                                        iconPair?.let { pair ->
                                            Icon(
                                                imageVector = if (isSelected) pair.first else pair.second,
                                                contentDescription = label,
                                                tint = if (isSelected) GreenPrimary else TextSecondary
                                            )
                                        }
                                    },
                                    label = {
                                        Text(
                                            text = label,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 11.sp,
                                            color = if (isSelected) GreenPrimary else TextSecondary
                                        )
                                    },
                                    modifier = Modifier.testTag("nav_item_$index")
                                )
                            }
                        }
                    }

                    // Floating Voice Mic FAB in central navigation position
                    Box(
                        modifier = Modifier
                            .padding(bottom = 24.dp)
                            .size(60.dp)
                            .shadow(12.dp, CircleShape, spotColor = GreenPrimary.copy(alpha = 0.4f))
                            .clip(CircleShape)
                            .background(GreenPrimary)
                            .border(4.dp, Color.White, CircleShape)
                            .clickable { viewModel.setVoiceAssistantOpen(true) }
                            .testTag("central_voice_fab"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Voice Assistant",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (activeTab) {
                0 -> HomeScreen(
                    userProfile = userProfile,
                    jobs = jobs,
                    onOpenPostJob = { viewModel.setPostJobModalOpen(true) },
                    onOpenMyJobs = { viewModel.setActiveTab(1) },
                    onOpenPayments = { viewModel.setActiveTab(2) },
                    onOpenProfile = { viewModel.setActiveTab(4) },
                    onOpenVoiceAssistant = { viewModel.setVoiceAssistantOpen(true) },
                    onOpenCropDoctor = { viewModel.setCropDiseaseModalOpen(true) },
                    onAcceptJob = { viewModel.acceptJob(it) },
                    currentLanguage = currentLanguage,
                    onSelectLanguage = { viewModel.setLanguage(it) },
                    tr = { viewModel.tr(it) }
                )

                1 -> JobsScreen(
                    jobs = jobs,
                    isFarmerRole = isFarmerRole,
                    workerAvailable = workerAvailable,
                    onToggleAvailability = { viewModel.toggleWorkerAvailability() },
                    onOpenPostJob = { viewModel.setPostJobModalOpen(true) },
                    onAcceptJob = { viewModel.acceptJob(it) },
                    onMarkCompleted = { viewModel.markJobCompleted(it) },
                    tr = { viewModel.tr(it) }
                )

                2 -> WalletScreen(
                    transactions = transactions,
                    onSelectInvoice = { viewModel.setSelectedInvoice(it) },
                    tr = { viewModel.tr(it) }
                )

                3 -> NotificationsScreen(
                    notifications = notifications,
                    tr = { viewModel.tr(it) }
                )

                4 -> ProfileScreen(
                    userProfile = userProfile,
                    isFarmerRole = isFarmerRole,
                    onToggleRole = { viewModel.toggleRole() },
                    currentLanguage = currentLanguage,
                    onSelectLanguage = { viewModel.setLanguage(it) },
                    onOpenAdminPanel = { viewModel.setAdminPanelOpen(true) },
                    onLogout = { viewModel.logoutUser() },
                    tr = { viewModel.tr(it) }
                )
            }
        }
    }

    // Dialogs
    AIVoiceMicDialog(
        isOpen = isVoiceOpen,
        onDismiss = { viewModel.setVoiceAssistantOpen(false) },
        onProcessPrompt = { viewModel.processVoicePrompt(it) },
        parsedJob = parsedVoiceJob,
        isLoading = voiceLoading,
        onConfirmPost = { parsed ->
            viewModel.createJob(
                workType = parsed.workType,
                workersCount = parsed.workersCount,
                date = parsed.date,
                location = parsed.location,
                dailyWage = parsed.suggestedWage,
                isAI = true
            )
        },
        tr = { viewModel.tr(it) }
    )

    PostJobModal(
        isOpen = isPostJobOpen,
        onDismiss = { viewModel.setPostJobModalOpen(false) },
        onSubmitJob = { workType, workers, date, loc, wage ->
            viewModel.createJob(workType, workers, date, loc, wage, false)
        },
        tr = { viewModel.tr(it) }
    )

    CropDiseaseDialog(
        isOpen = isCropDoctorOpen,
        onDismiss = { viewModel.setCropDiseaseModalOpen(false) },
        onAnalyzeCrop = { crop, symptom -> viewModel.analyzeCropDisease(crop, symptom) },
        analysisResult = cropResult,
        isLoading = cropLoading
    )

    InvoiceDialog(
        transaction = selectedInvoice,
        onDismiss = { viewModel.setSelectedInvoice(null) },
        onDownload = {
            Toast.makeText(context, "Invoice PDF saved to Downloads 📄", Toast.LENGTH_SHORT).show()
            viewModel.setSelectedInvoice(null)
        }
    )
}
