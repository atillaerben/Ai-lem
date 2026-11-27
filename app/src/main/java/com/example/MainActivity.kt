package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.GeminiActivityAssistant
import com.example.ai.configureAppCheck
import com.example.data.ActivityItemEntity
import com.example.data.AilemDatabase
import com.example.data.LocalAilemRepository
import com.example.data.ScheduledActivityEntity
import com.example.domain.MoodType
import com.example.ui.AilemViewModel
import com.example.ui.components.ActivityDetailBottomSheet
import com.example.ui.components.AddToCalendarDialog
import com.example.ui.components.CompleteActivityConfirmDialog
import com.example.ui.components.PostActivityReflectionBottomSheet
import com.example.ui.components.badgeIcon
import com.example.ui.navigation.AilemTab
import com.example.ui.screens.ActivitiesScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.FamilyProfileScreen
import com.example.ui.screens.FamilyScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JournalScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.theme.AilemTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent BEFORE UI, ViewModels, or Firebase calls
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        val database = AilemDatabase.getInstance(applicationContext)
        val repository = LocalAilemRepository(database.ailemDao())
        val aiAssistant = GeminiActivityAssistant()

        setContent {
            AilemTheme {
                val viewModel: AilemViewModel = viewModel(
                    factory = AilemViewModel.Factory(repository, aiAssistant)
                )
                AilemAppRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun AilemAppRoot(viewModel: AilemViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(AilemTab.HOME) }
    var showFamilyProfileConfig by remember { mutableStateOf(false) }
    var detailActivity by remember { mutableStateOf<ActivityItemEntity?>(null) }
    var scheduleTargetActivity by remember { mutableStateOf<ActivityItemEntity?>(null) }
    var completeTargetScheduled by remember { mutableStateOf<ScheduledActivityEntity?>(null) }
    var quickMoodForJournal by remember { mutableStateOf<MoodType?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.userMessage) {
        val message = uiState.userMessage
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearMessage()
        }
    }

    if (currentTab != AilemTab.HOME) {
        BackHandler {
            currentTab = AilemTab.HOME
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        when {
            uiState.isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Ai-LEM hazırlanıyor...", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            uiState.family?.isOnboardingComplete != true -> {
                OnboardingScreen(
                    onUseSampleFamily = { viewModel.continueWithSampleFamily() },
                    onCreateCustomFamily = { familyName, members ->
                        viewModel.createCustomFamily(familyName, members)
                    }
                )
            }

            showFamilyProfileConfig -> {
                FamilyProfileScreen(
                    familyProfile = uiState.familyProfile,
                    onNavigateBack = { showFamilyProfileConfig = false },
                    onSaveFamilyName = viewModel::updateFamilyName,
                    onSaveMemberProfile = viewModel::saveMemberProfile,
                    onDeleteMemberProfile = viewModel::deleteMemberProfile
                )
            }

            else -> {
                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    bottomBar = {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 4.dp
                        ) {
                            AilemTab.entries.forEach { tab ->
                                val isSelected = currentTab == tab
                                NavigationBarItem(
                                    selected = isSelected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (currentTab) {
                            AilemTab.HOME -> HomeScreen(
                                uiState = uiState,
                                onSelectMember = viewModel::selectActiveMember,
                                onNavigateTab = { currentTab = it },
                                onOpenFamilyProfile = { showFamilyProfileConfig = true },
                                onOpenActivityDetail = { detailActivity = it },
                                onAddActivityToCalendar = { scheduleTargetActivity = it },
                                onRequestCompleteScheduled = { completeTargetScheduled = it },
                                onQuickMoodSelected = { mood ->
                                    quickMoodForJournal = mood
                                    currentTab = AilemTab.JOURNAL
                                }
                            )

                            AilemTab.CALENDAR -> CalendarScreen(
                                uiState = uiState,
                                onSelectDay = viewModel::selectDay,
                                onAddSlot = viewModel::addAvailabilitySlot,
                                onDeleteSlot = viewModel::deleteAvailabilitySlot,
                                onNavigateToActivities = { currentTab = AilemTab.ACTIVITIES },
                                onRequestCompleteScheduled = { completeTargetScheduled = it },
                                onOpenReflection = viewModel::openReflectionForActivity,
                                onDeleteScheduled = viewModel::deleteScheduledActivity
                            )

                            AilemTab.ACTIVITIES -> ActivitiesScreen(
                                uiState = uiState,
                                aiState = aiState,
                                onAskGemini = viewModel::askGeminiForActivities,
                                onOpenActivityDetail = { detailActivity = it },
                                onAddActivityToCalendar = { scheduleTargetActivity = it }
                            )

                            AilemTab.JOURNAL -> JournalScreen(
                                uiState = uiState,
                                preselectedMood = quickMoodForJournal,
                                onClearPreselectedMood = { quickMoodForJournal = null },
                                onSelectMember = viewModel::selectActiveMember,
                                onSaveEntry = viewModel::saveJournalEntry,
                                onDeleteEntry = viewModel::deleteJournalEntry
                            )

                            AilemTab.FAMILY -> FamilyScreen(
                                uiState = uiState,
                                onOpenFamilyProfileConfig = { showFamilyProfileConfig = true },
                                onUpdateFamilyName = viewModel::updateFamilyName,
                                onSaveMember = viewModel::addOrUpdateMember,
                                onDeleteMember = viewModel::deleteMember,
                                onClearActiveMemberJournal = viewModel::clearActiveMemberJournal,
                                onResetSampleFamily = { viewModel.continueWithSampleFamily() },
                                onClearAllData = viewModel::resetAllDataToOnboarding
                            )
                        }
                    }
                }
            }
        }
    }

    // Activity Detail Sheet
    detailActivity?.let { activity ->
        ActivityDetailBottomSheet(
            activity = activity,
            onDismiss = { detailActivity = null },
            onScheduleClick = {
                detailActivity = null
                scheduleTargetActivity = activity
            }
        )
    }

    // Add to Calendar Dialog
    scheduleTargetActivity?.let { activity ->
        AddToCalendarDialog(
            activity = activity,
            weeklyCommonSummary = uiState.weeklyCommonSummary,
            initialDay = uiState.selectedDay,
            onDismiss = { scheduleTargetActivity = null },
            onConfirm = { day, startMinute ->
                viewModel.scheduleActivity(activity, day, startMinute)
                scheduleTargetActivity = null
            }
        )
    }

    // Complete Activity Confirmation Dialog (Anti-duplicate points check)
    completeTargetScheduled?.let { scheduled ->
        CompleteActivityConfirmDialog(
            scheduled = scheduled,
            members = uiState.members,
            onDismiss = { completeTargetScheduled = null },
            onConfirmComplete = { participantIds ->
                viewModel.completeScheduledActivity(scheduled, participantIds)
                completeTargetScheduled = null
            }
        )
    }

    // Post-Activity Family Communication Reflection Sheet (Section 8)
    uiState.pendingReflectionActivity?.let { scheduled ->
        PostActivityReflectionBottomSheet(
            scheduled = scheduled,
            activeMember = uiState.activeMember,
            members = uiState.members,
            onSelectMember = viewModel::selectActiveMember,
            onDismiss = viewModel::dismissReflectionSheet,
            onSave = { member, fav, felt, learned, next ->
                viewModel.saveReflection(scheduled, member, fav, felt, learned, next)
            }
        )
    }

    // Badge Unlocked Celebration Dialog
    if (uiState.newlyUnlockedBadges.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = viewModel::dismissBadgeCelebration,
            title = {
                Text(
                    text = "Yeni Aile Rozeti Kazanıldı!",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Birlikte başardınız! Ailenizin ortak başarısı büyüyor:",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    uiState.newlyUnlockedBadges.forEach { badge ->
                        val accent = Color(badge.accentHex)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = accent.copy(alpha = 0.14f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = badgeIcon(badge.id),
                                    contentDescription = badge.title,
                                    tint = accent,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(badge.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(badge.description, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = viewModel::dismissBadgeCelebration) {
                    Text("Harika!")
                }
            }
        )
    }
}
