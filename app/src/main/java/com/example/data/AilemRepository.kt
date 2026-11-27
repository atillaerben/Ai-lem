package com.example.data

import kotlinx.coroutines.flow.Flow

/**
 * Abstract data source contract designed so that the app runs seamlessly with local Room storage
 * today and can plug in a multi-device cloud synchronization provider (e.g., Firebase Firestore
 * with account-based family sync) in a future release without modifying ViewModels or UI.
 */
interface AilemDataSource {
    val familyFlow: Flow<FamilyEntity?>
    val membersFlow: Flow<List<FamilyMemberEntity>>
    val slotsFlow: Flow<List<AvailabilitySlotEntity>>
    val activitiesFlow: Flow<List<ActivityItemEntity>>
    val scheduledActivitiesFlow: Flow<List<ScheduledActivityEntity>>
    val sharedJournalFlow: Flow<List<JournalEntryEntity>>
    val reflectionsFlow: Flow<List<ReflectionLogEntity>>

    fun observeMemberJournal(memberId: Long): Flow<List<JournalEntryEntity>>

    suspend fun ensureInitialized()
    suspend fun resetToSampleFamily(markOnboardingComplete: Boolean = true)
    suspend fun startCustomFamily(familyName: String, members: List<FamilyMemberEntity>)
    suspend fun updateFamilyName(newName: String)
    suspend fun addMember(member: FamilyMemberEntity): Long
    suspend fun updateMember(member: FamilyMemberEntity)
    suspend fun deleteMember(memberId: Long)
    suspend fun addAvailabilitySlot(slot: AvailabilitySlotEntity): Long
    suspend fun deleteAvailabilitySlot(slotId: Long)
    suspend fun addCustomOrAiActivity(activity: ActivityItemEntity): Long
    suspend fun scheduleActivity(item: ScheduledActivityEntity): Long
    suspend fun deleteScheduledActivity(id: Long)
    suspend fun completeScheduledActivityOnce(id: Long, participantIds: List<Long>): Boolean
    suspend fun saveJournalEntry(entry: JournalEntryEntity): Long
    suspend fun deleteJournalEntry(entryId: Long, ownerMemberId: Long)
    suspend fun deleteAllJournalForMember(memberId: Long)
    suspend fun saveReflectionLog(log: ReflectionLogEntity): Long
    suspend fun clearAllUserDataAndRestartOnboarding()
}

class LocalAilemRepository(
    private val dao: AilemDao
) : AilemDataSource {

    override val familyFlow: Flow<FamilyEntity?> = dao.observeFamily()
    override val membersFlow: Flow<List<FamilyMemberEntity>> = dao.observeMembers()
    override val slotsFlow: Flow<List<AvailabilitySlotEntity>> = dao.observeAllSlots()
    override val activitiesFlow: Flow<List<ActivityItemEntity>> = dao.observeActivities()
    override val scheduledActivitiesFlow: Flow<List<ScheduledActivityEntity>> = dao.observeScheduledActivities()
    override val sharedJournalFlow: Flow<List<JournalEntryEntity>> = dao.observeSharedFamilyJournal()
    override val reflectionsFlow: Flow<List<ReflectionLogEntity>> = dao.observeReflectionLogs()

    override fun observeMemberJournal(memberId: Long): Flow<List<JournalEntryEntity>> =
        dao.observeMemberOwnJournal(memberId)

    override suspend fun ensureInitialized() {
        val existingFamily = dao.getFamilyOnce()
        if (existingFamily == null) {
            // Seed sample family with onboarding shown first so user can either
            // create their own family OR immediately test with the pre-seeded family!
            SeedData.seedSampleFamily(dao, markOnboardingComplete = false)
        } else {
            val existingTitles = dao.getActivityTitlesOnce().toSet()
            val missingDefaults = SeedData.defaultActivities().filter { it.title !in existingTitles }
            if (missingDefaults.isNotEmpty()) {
                dao.insertActivities(missingDefaults)
            }
        }
    }

    override suspend fun resetToSampleFamily(markOnboardingComplete: Boolean) {
        SeedData.seedSampleFamily(dao, markOnboardingComplete = markOnboardingComplete)
    }

    override suspend fun startCustomFamily(familyName: String, members: List<FamilyMemberEntity>) {
        dao.clearReflectionLogs()
        dao.clearAllJournalEntries()
        dao.clearScheduledActivities()
        dao.clearAvailabilitySlots()
        dao.clearMembers()

        dao.upsertFamily(
            FamilyEntity(
                id = 1L,
                name = familyName.trim().ifBlank { "Ailemiz" },
                isOnboardingComplete = true
            )
        )

        val insertedIds = members.map { dao.insertMember(it) }
        // Give each new member a helpful starter evening slot (19:00-20:00) on weekdays so they can adjust easily
        val starterSlots = insertedIds.flatMap { memberId ->
            listOf(0, 2, 4).map { dayIdx ->
                AvailabilitySlotEntity(
                    memberId = memberId,
                    dayOfWeek = dayIdx,
                    startMinute = 19 * 60,
                    endMinute = 20 * 60
                )
            }
        }
        dao.insertSlots(starterSlots)

        if (dao.countActivities() == 0) {
            dao.insertActivities(SeedData.defaultActivities())
        }
    }

    override suspend fun updateFamilyName(newName: String) {
        val current = dao.getFamilyOnce() ?: FamilyEntity(name = newName)
        dao.upsertFamily(current.copy(name = newName.trim().ifBlank { current.name }, isOnboardingComplete = true))
    }

    override suspend fun addMember(member: FamilyMemberEntity): Long {
        return dao.insertMember(member)
    }

    override suspend fun updateMember(member: FamilyMemberEntity) {
        dao.updateMember(member)
    }

    override suspend fun deleteMember(memberId: Long) {
        dao.deleteSlotsForMember(memberId)
        dao.deleteAllJournalEntriesForMember(memberId)
        dao.deleteMember(memberId)
    }

    override suspend fun addAvailabilitySlot(slot: AvailabilitySlotEntity): Long {
        return dao.insertSlot(slot)
    }

    override suspend fun deleteAvailabilitySlot(slotId: Long) {
        dao.deleteSlot(slotId)
    }

    override suspend fun addCustomOrAiActivity(activity: ActivityItemEntity): Long {
        return dao.insertActivity(activity)
    }

    override suspend fun scheduleActivity(item: ScheduledActivityEntity): Long {
        return dao.insertScheduledActivity(item)
    }

    override suspend fun deleteScheduledActivity(id: Long) {
        dao.deleteScheduledActivity(id)
    }

    /**
     * Marks a scheduled activity as completed ONCE.
     * Returns true ONLY if it was not already completed/awarded, preventing duplicate point farming.
     */
    override suspend fun completeScheduledActivityOnce(id: Long, participantIds: List<Long>): Boolean {
        val current = dao.getScheduledActivityById(id) ?: return false
        if (current.isCompleted || current.pointsAwarded) {
            return false
        }
        dao.updateScheduledActivity(
            current.copy(
                isCompleted = true,
                completedAt = System.currentTimeMillis(),
                pointsAwarded = true,
                participatingMemberIdsCsv = participantIds.joinToString(",")
            )
        )
        return true
    }

    override suspend fun saveJournalEntry(entry: JournalEntryEntity): Long {
        return if (entry.id == 0L) {
            dao.insertJournalEntry(entry)
        } else {
            dao.updateJournalEntry(entry.copy(updatedAt = System.currentTimeMillis()))
            entry.id
        }
    }

    override suspend fun deleteJournalEntry(entryId: Long, ownerMemberId: Long) {
        dao.deleteJournalEntryForOwner(entryId, ownerMemberId)
    }

    override suspend fun deleteAllJournalForMember(memberId: Long) {
        dao.deleteAllJournalEntriesForMember(memberId)
    }

    override suspend fun saveReflectionLog(log: ReflectionLogEntity): Long {
        return dao.insertReflectionLog(log)
    }

    override suspend fun clearAllUserDataAndRestartOnboarding() {
        dao.clearReflectionLogs()
        dao.clearAllJournalEntries()
        dao.clearScheduledActivities()
        dao.clearAvailabilitySlots()
        dao.clearMembers()
        dao.upsertFamily(
            FamilyEntity(
                id = 1L,
                name = "",
                isOnboardingComplete = false
            )
        )
    }
}
