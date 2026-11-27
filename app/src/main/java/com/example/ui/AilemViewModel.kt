package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ai.AiGenerationResult
import com.example.ai.GeminiActivityAssistant
import com.example.data.ActivityItemEntity
import com.example.data.AilemDataSource
import com.example.data.AvailabilitySlotEntity
import com.example.data.FamilyEntity
import com.example.data.FamilyMemberEntity
import com.example.data.JournalEntryEntity
import com.example.data.ReflectionLogEntity
import com.example.data.ScheduledActivityEntity
import com.example.domain.ActivityRecommender
import com.example.domain.BadgeEngine
import com.example.domain.BadgeStatus
import com.example.domain.DayCommonTimeSummary
import com.example.domain.DayOfWeekTr
import com.example.domain.FamilyMemberProfile
import com.example.domain.FamilyProfile
import com.example.domain.FreeTimeCalculator
import com.example.domain.WeeklyReportData
import com.example.domain.buildFamilyProfile
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AiAssistantUiState {
    data object Idle : AiAssistantUiState
    data object Loading : AiAssistantUiState
    data class Success(val generatedActivities: List<ActivityItemEntity>) : AiAssistantUiState
    data class Error(val message: String, val fallbackSuggestions: List<ActivityItemEntity>) : AiAssistantUiState
}

data class AilemUiState(
    val isLoading: Boolean = true,
    val family: FamilyEntity? = null,
    val familyProfile: FamilyProfile = buildFamilyProfile(null, emptyList()),
    val members: List<FamilyMemberEntity> = emptyList(),
    val activeMemberId: Long = 0L,
    val selectedDay: DayOfWeekTr = DayOfWeekTr.PAZARTESI,
    val allSlots: List<AvailabilitySlotEntity> = emptyList(),
    val weeklyCommonSummary: Map<DayOfWeekTr, DayCommonTimeSummary> = emptyMap(),
    val activities: List<ActivityItemEntity> = emptyList(),
    val topThreeRecommendations: List<ActivityItemEntity> = emptyList(),
    val scheduledActivities: List<ScheduledActivityEntity> = emptyList(),
    val activeMemberJournal: List<JournalEntryEntity> = emptyList(),
    val sharedFamilyJournal: List<JournalEntryEntity> = emptyList(),
    val reflections: List<ReflectionLogEntity> = emptyList(),
    val badges: List<BadgeStatus> = emptyList(),
    val weeklyReport: WeeklyReportData = WeeklyReportData(
        completedCount = 0,
        totalMinutesTogether = 0,
        totalFamilyPoints = 0,
        categoryCounts = emptyMap(),
        valueCounts = emptyMap(),
        dailyMinutes = emptyMap(),
        unlockedBadgesCount = 0,
        totalBadgesCount = 8
    ),
    val pendingReflectionActivity: ScheduledActivityEntity? = null,
    val newlyUnlockedBadges: List<BadgeStatus> = emptyList(),
    val userMessage: String? = null
) {
    val activeMember: FamilyMemberEntity?
        get() = members.firstOrNull { it.id == activeMemberId } ?: members.firstOrNull()

    val selectedDaySummary: DayCommonTimeSummary
        get() = weeklyCommonSummary[selectedDay]
            ?: DayCommonTimeSummary(selectedDay, emptyList(), emptyList())

    val nextCommonTimeDay: DayCommonTimeSummary?
        get() = weeklyCommonSummary[selectedDay]?.takeIf { it.hasCommonTime }
            ?: DayOfWeekTr.entries.mapNotNull { weeklyCommonSummary[it] }.firstOrNull { it.hasCommonTime }
}

@OptIn(ExperimentalCoroutinesApi::class)
class AilemViewModel(
    private val repository: AilemDataSource,
    private val aiAssistant: GeminiActivityAssistant
) : ViewModel() {

    private val _activeMemberId = MutableStateFlow(0L)
    private val _selectedDay = MutableStateFlow(DayOfWeekTr.PAZARTESI)
    private val _pendingReflectionActivity = MutableStateFlow<ScheduledActivityEntity?>(null)
    private val _newlyUnlockedBadges = MutableStateFlow<List<BadgeStatus>>(emptyList())
    private val _userMessage = MutableStateFlow<String?>(null)

    private val _aiState = MutableStateFlow<AiAssistantUiState>(AiAssistantUiState.Idle)
    val aiState: StateFlow<AiAssistantUiState> = _aiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
        }
    }

    private val resolvedActiveMemberId = combine(
        repository.membersFlow,
        _activeMemberId
    ) { members, selectedId ->
        if (members.any { it.id == selectedId }) selectedId else (members.firstOrNull()?.id ?: 0L)
    }

    private val activeMemberJournalFlow = resolvedActiveMemberId.flatMapLatest { memberId ->
        if (memberId == 0L) flowOf(emptyList()) else repository.observeMemberJournal(memberId)
    }

    private val coreDataFlow = combine(
        repository.familyFlow,
        repository.membersFlow,
        repository.slotsFlow,
        repository.activitiesFlow,
        repository.scheduledActivitiesFlow
    ) { family, members, slots, activities, scheduled ->
        CoreSnapshot(family, members, slots, activities, scheduled)
    }

    private val interactionFlow = combine(
        resolvedActiveMemberId,
        _selectedDay,
        activeMemberJournalFlow,
        repository.sharedJournalFlow,
        repository.reflectionsFlow
    ) { activeId, day, ownJournal, sharedJournal, reflections ->
        InteractionSnapshot(activeId, day, ownJournal, sharedJournal, reflections)
    }

    private val overlayFlow = combine(
        _pendingReflectionActivity,
        _newlyUnlockedBadges,
        _userMessage
    ) { reflectionTarget, unlocked, message ->
        OverlaySnapshot(reflectionTarget, unlocked, message)
    }

    val uiState: StateFlow<AilemUiState> = combine(
        coreDataFlow,
        interactionFlow,
        overlayFlow
    ) { core, interaction, overlay ->
        val weeklyCommon = FreeTimeCalculator.calculateWeeklySummary(core.members, core.slots)
        val daySummary = weeklyCommon[interaction.selectedDay]
        val availableMinutes = daySummary?.commonIntervals?.maxOfOrNull { it.durationMinutes }
            ?: weeklyCommon.values.flatMap { it.commonIntervals }.maxOfOrNull { it.durationMinutes }
            ?: 45

        val topThree = ActivityRecommender.recommendTopThree(
            activities = core.activities,
            members = core.members,
            availableMinutes = availableMinutes
        )
        val badges = BadgeEngine.evaluateBadges(core.scheduled)
        val report = BadgeEngine.calculateWeeklyReport(core.scheduled)

        AilemUiState(
            isLoading = core.family == null,
            family = core.family,
            familyProfile = buildFamilyProfile(core.family, core.members),
            members = core.members,
            activeMemberId = interaction.activeMemberId,
            selectedDay = interaction.selectedDay,
            allSlots = core.slots,
            weeklyCommonSummary = weeklyCommon,
            activities = core.activities,
            topThreeRecommendations = topThree,
            scheduledActivities = core.scheduled,
            activeMemberJournal = interaction.ownJournal,
            sharedFamilyJournal = interaction.sharedJournal,
            reflections = interaction.reflections,
            badges = badges,
            weeklyReport = report,
            pendingReflectionActivity = overlay.pendingReflection,
            newlyUnlockedBadges = overlay.newlyUnlockedBadges,
            userMessage = overlay.userMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AilemUiState()
    )

    fun selectActiveMember(memberId: Long) {
        _activeMemberId.value = memberId
    }

    fun selectDay(day: DayOfWeekTr) {
        _selectedDay.value = day
    }

    fun clearMessage() {
        _userMessage.value = null
    }

    fun dismissBadgeCelebration() {
        _newlyUnlockedBadges.value = emptyList()
    }

    fun dismissReflectionSheet() {
        _pendingReflectionActivity.value = null
    }

    fun openReflectionForActivity(activity: ScheduledActivityEntity) {
        _pendingReflectionActivity.value = activity
    }

    fun continueWithSampleFamily() {
        viewModelScope.launch {
            repository.resetToSampleFamily(markOnboardingComplete = true)
            _userMessage.value = "Yılmaz Ailesi örnek verileriyle hazır!"
        }
    }

    fun createCustomFamily(familyName: String, members: List<FamilyMemberEntity>) {
        if (members.isEmpty()) return
        viewModelScope.launch {
            repository.startCustomFamily(familyName, members)
            _userMessage.value = "$familyName oluşturuldu! Hoş geldiniz."
        }
    }

    fun updateFamilyName(newName: String) {
        if (newName.isBlank()) return
        viewModelScope.launch {
            repository.updateFamilyName(newName)
            _userMessage.value = "Aile adı güncellendi."
        }
    }

    fun addOrUpdateMember(member: FamilyMemberEntity) {
        viewModelScope.launch {
            if (member.id == 0L) {
                val id = repository.addMember(member)
                _activeMemberId.value = id
                _userMessage.value = "${member.name} aileye eklendi."
            } else {
                repository.updateMember(member)
                _userMessage.value = "${member.name} profili güncellendi."
            }
        }
    }

    fun deleteMember(member: FamilyMemberEntity) {
        viewModelScope.launch {
            repository.deleteMember(member.id)
            _userMessage.value = "${member.name} profili kaldırıldı."
        }
    }

    fun saveMemberProfile(profile: FamilyMemberProfile) {
        addOrUpdateMember(profile.toEntity())
    }

    fun deleteMemberProfile(profile: FamilyMemberProfile) {
        deleteMember(profile.toEntity())
    }

    fun addAvailabilitySlot(memberId: Long, day: DayOfWeekTr, startMinute: Int, endMinute: Int) {
        if (endMinute <= startMinute) {
            _userMessage.value = "Bitiş saati başlangıç saatinden sonra olmalıdır."
            return
        }
        viewModelScope.launch {
            repository.addAvailabilitySlot(
                AvailabilitySlotEntity(
                    memberId = memberId,
                    dayOfWeek = day.index,
                    startMinute = startMinute,
                    endMinute = endMinute
                )
            )
            _userMessage.value = "${day.label} için uygun zaman eklendi."
        }
    }

    fun deleteAvailabilitySlot(slotId: Long) {
        viewModelScope.launch {
            repository.deleteAvailabilitySlot(slotId)
        }
    }

    fun scheduleActivity(
        activity: ActivityItemEntity,
        day: DayOfWeekTr,
        startMinute: Int
    ) {
        val endMinute = (startMinute + activity.durationMinutes).coerceAtMost(24 * 60)
        val memberIds = uiState.value.members.joinToString(",") { it.id.toString() }
        viewModelScope.launch {
            repository.scheduleActivity(
                ScheduledActivityEntity(
                    activityId = activity.id,
                    activityTitle = activity.title,
                    category = activity.category,
                    targetValue = activity.targetValue,
                    durationMinutes = activity.durationMinutes,
                    dayOfWeek = day.index,
                    startMinute = startMinute,
                    endMinute = endMinute,
                    reflectionPrompt = activity.reflectionPrompt,
                    isCompleted = false,
                    pointsAwarded = false,
                    participatingMemberIdsCsv = memberIds
                )
            )
            _userMessage.value = "'${activity.title}' ${day.label} takvimine eklendi."
        }
    }

    fun deleteScheduledActivity(id: Long) {
        viewModelScope.launch {
            repository.deleteScheduledActivity(id)
            _userMessage.value = "Planlanan etkinlik takvimden kaldırıldı."
        }
    }

    fun completeScheduledActivity(
        scheduled: ScheduledActivityEntity,
        participantIds: List<Long>
    ) {
        viewModelScope.launch {
            val previousUnlockedIds = uiState.value.badges.filter { it.isUnlocked }.map { it.id }.toSet()
            val didComplete = repository.completeScheduledActivityOnce(scheduled.id, participantIds)
            if (!didComplete) {
                _userMessage.value = "Bu etkinlik zaten tamamlandı ve aile puanı eklendi."
                return@launch
            }
            val updatedList = uiState.value.scheduledActivities.map {
                if (it.id == scheduled.id) it.copy(isCompleted = true, pointsAwarded = true) else it
            }
            val newBadges = BadgeEngine.evaluateBadges(updatedList)
                .filter { it.isUnlocked && it.id !in previousUnlockedIds }
            val earnedPoints = BadgeEngine.calculatePointsForActivity(scheduled.durationMinutes)

            if (newBadges.isNotEmpty()) {
                _newlyUnlockedBadges.value = newBadges
            }
            _pendingReflectionActivity.value = scheduled.copy(isCompleted = true, pointsAwarded = true)
            _userMessage.value = "Harika! Aileniz +$earnedPoints ortak puan kazandı."
        }
    }

    fun saveReflection(
        scheduled: ScheduledActivityEntity,
        member: FamilyMemberEntity,
        favoritePart: String,
        howItFelt: String,
        learnedNew: String,
        nextWish: String
    ) {
        viewModelScope.launch {
            repository.saveReflectionLog(
                ReflectionLogEntity(
                    scheduledActivityId = scheduled.id,
                    activityTitle = scheduled.activityTitle,
                    memberId = member.id,
                    memberName = member.name,
                    favoritePart = favoritePart.trim(),
                    howItFelt = howItFelt.trim(),
                    learnedNew = learnedNew.trim(),
                    nextWish = nextWish.trim(),
                    thinkingQuestion = scheduled.reflectionPrompt
                )
            )
            _pendingReflectionActivity.value = null
            _userMessage.value = "Aile iletişimi günlüğüne kaydedildi!"
        }
    }

    fun saveJournalEntry(entry: JournalEntryEntity) {
        viewModelScope.launch {
            repository.saveJournalEntry(entry)
            _userMessage.value = if (entry.isSharedWithFamily) {
                "Kayıt defterine ve Aile Paylaşım Alanı'na kaydedildi."
            } else {
                "Özel kaydın yalnızca senin defterine güvenle kaydedildi."
            }
        }
    }

    fun deleteJournalEntry(entry: JournalEntryEntity) {
        viewModelScope.launch {
            repository.deleteJournalEntry(entry.id, entry.memberId)
            _userMessage.value = "Defter kaydı silindi."
        }
    }

    fun clearActiveMemberJournal() {
        val member = uiState.value.activeMember ?: return
        viewModelScope.launch {
            repository.deleteAllJournalForMember(member.id)
            _userMessage.value = "${member.name} için tüm defter kayıtları temizlendi."
        }
    }

    fun resetAllDataToOnboarding() {
        viewModelScope.launch {
            repository.clearAllUserDataAndRestartOnboarding()
            _userMessage.value = "Tüm yerel veriler temizlendi."
        }
    }

    fun askGeminiForActivities(
        userRequest: String,
        durationMinutes: Int,
        desiredValue: String
    ) {
        viewModelScope.launch {
            _aiState.value = AiAssistantUiState.Loading
            val state = uiState.value
            val familyName = state.family?.name ?: "Ailemiz"

            when (
                val result = aiAssistant.generateFamilyActivities(
                    familyName = familyName,
                    members = state.members,
                    durationMinutes = durationMinutes,
                    desiredValue = desiredValue,
                    userPrompt = userRequest
                )
            ) {
                is AiGenerationResult.Success -> {
                    val savedActivities = result.activities.map { generated ->
                        val newId = repository.addCustomOrAiActivity(generated)
                        generated.copy(id = newId)
                    }
                    _aiState.value = AiAssistantUiState.Success(savedActivities)
                    _userMessage.value = "Yapay zekâ aileniz için ${savedActivities.size} özel etkinlik hazırladı!"
                }
                is AiGenerationResult.Error -> {
                    val offlineFallbacks = ActivityRecommender.recommendTopThree(
                        activities = state.activities,
                        members = state.members,
                        availableMinutes = durationMinutes
                    )
                    _aiState.value = AiAssistantUiState.Error(
                        message = result.message,
                        fallbackSuggestions = offlineFallbacks
                    )
                }
            }
        }
    }

    fun resetAiState() {
        _aiState.value = AiAssistantUiState.Idle
    }

    private data class CoreSnapshot(
        val family: FamilyEntity?,
        val members: List<FamilyMemberEntity>,
        val slots: List<AvailabilitySlotEntity>,
        val activities: List<ActivityItemEntity>,
        val scheduled: List<ScheduledActivityEntity>
    )

    private data class InteractionSnapshot(
        val activeMemberId: Long,
        val selectedDay: DayOfWeekTr,
        val ownJournal: List<JournalEntryEntity>,
        val sharedJournal: List<JournalEntryEntity>,
        val reflections: List<ReflectionLogEntity>
    )

    private data class OverlaySnapshot(
        val pendingReflection: ScheduledActivityEntity?,
        val newlyUnlockedBadges: List<BadgeStatus>,
        val userMessage: String?
    )

    class Factory(
        private val repository: AilemDataSource,
        private val aiAssistant: GeminiActivityAssistant
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AilemViewModel(repository, aiAssistant) as T
        }
    }
}
