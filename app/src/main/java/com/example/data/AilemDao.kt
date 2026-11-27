package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AilemDao {
    // Family Profile
    @Query("SELECT * FROM family_profile WHERE id = 1 LIMIT 1")
    fun observeFamily(): Flow<FamilyEntity?>

    @Query("SELECT * FROM family_profile WHERE id = 1 LIMIT 1")
    suspend fun getFamilyOnce(): FamilyEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFamily(family: FamilyEntity)

    // Members
    @Query("SELECT * FROM family_members ORDER BY id ASC")
    fun observeMembers(): Flow<List<FamilyMemberEntity>>

    @Query("SELECT * FROM family_members ORDER BY id ASC")
    suspend fun getMembersOnce(): List<FamilyMemberEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: FamilyMemberEntity): Long

    @Update
    suspend fun updateMember(member: FamilyMemberEntity)

    @Query("DELETE FROM family_members WHERE id = :memberId")
    suspend fun deleteMember(memberId: Long)

    // Availability Slots
    @Query("SELECT * FROM availability_slots ORDER BY dayOfWeek ASC, startMinute ASC")
    fun observeAllSlots(): Flow<List<AvailabilitySlotEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSlot(slot: AvailabilitySlotEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSlots(slots: List<AvailabilitySlotEntity>)

    @Query("DELETE FROM availability_slots WHERE id = :slotId")
    suspend fun deleteSlot(slotId: Long)

    @Query("DELETE FROM availability_slots WHERE memberId = :memberId")
    suspend fun deleteSlotsForMember(memberId: Long)

    // Activities Catalog
    @Query("SELECT * FROM activities ORDER BY isAiGenerated DESC, id ASC")
    fun observeActivities(): Flow<List<ActivityItemEntity>>

    @Query("SELECT COUNT(*) FROM activities")
    suspend fun countActivities(): Int

    @Query("SELECT title FROM activities")
    suspend fun getActivityTitlesOnce(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivity(activity: ActivityItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivities(activities: List<ActivityItemEntity>)

    // Scheduled Calendar Activities
    @Query("SELECT * FROM scheduled_activities ORDER BY isCompleted ASC, dayOfWeek ASC, startMinute ASC")
    fun observeScheduledActivities(): Flow<List<ScheduledActivityEntity>>

    @Query("SELECT * FROM scheduled_activities WHERE id = :id LIMIT 1")
    suspend fun getScheduledActivityById(id: Long): ScheduledActivityEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScheduledActivity(item: ScheduledActivityEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScheduledActivities(items: List<ScheduledActivityEntity>)

    @Update
    suspend fun updateScheduledActivity(item: ScheduledActivityEntity)

    @Query("DELETE FROM scheduled_activities WHERE id = :id")
    suspend fun deleteScheduledActivity(id: Long)

    // Emotion & Thought Journal — Strict Privacy Isolation!
    // Private entries (isSharedWithFamily = 0) are ONLY queried for the owning memberId.
    @Query("SELECT * FROM journal_entries WHERE memberId = :memberId ORDER BY createdAt DESC")
    fun observeMemberOwnJournal(memberId: Long): Flow<List<JournalEntryEntity>>

    // Family shared board ONLY shows explicitly shared entries (isSharedWithFamily = 1).
    @Query("SELECT * FROM journal_entries WHERE isSharedWithFamily = 1 ORDER BY createdAt DESC")
    fun observeSharedFamilyJournal(): Flow<List<JournalEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJournalEntry(entry: JournalEntryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJournalEntries(entries: List<JournalEntryEntity>)

    @Update
    suspend fun updateJournalEntry(entry: JournalEntryEntity)

    @Query("DELETE FROM journal_entries WHERE id = :entryId AND memberId = :memberId")
    suspend fun deleteJournalEntryForOwner(entryId: Long, memberId: Long)

    @Query("DELETE FROM journal_entries WHERE memberId = :memberId")
    suspend fun deleteAllJournalEntriesForMember(memberId: Long)

    // Family Communication Reflections
    @Query("SELECT * FROM reflection_logs ORDER BY createdAt DESC")
    fun observeReflectionLogs(): Flow<List<ReflectionLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReflectionLog(log: ReflectionLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReflectionLogs(logs: List<ReflectionLogEntity>)

    // Reset / Privacy Cleanup
    @Query("DELETE FROM reflection_logs")
    suspend fun clearReflectionLogs()

    @Query("DELETE FROM journal_entries")
    suspend fun clearAllJournalEntries()

    @Query("DELETE FROM scheduled_activities")
    suspend fun clearScheduledActivities()

    @Query("DELETE FROM availability_slots")
    suspend fun clearAvailabilitySlots()

    @Query("DELETE FROM family_members")
    suspend fun clearMembers()

    @Query("DELETE FROM activities")
    suspend fun clearActivities()

    @Query("DELETE FROM family_profile")
    suspend fun clearFamilyProfile()
}
