package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "family_profile")
data class FamilyEntity(
    @PrimaryKey val id: Long = 1L,
    val name: String,
    val createdAt: Long = System.currentTimeMillis(),
    val isOnboardingComplete: Boolean = true
)

@Entity(tableName = "family_members")
data class FamilyMemberEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val roleLabel: String,
    val ageGroup: String,
    val avatarColorHex: String,
    val interestsCsv: String,
    val preferredCategoriesCsv: String
)

@Entity(tableName = "availability_slots")
data class AvailabilitySlotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val memberId: Long,
    val dayOfWeek: Int, // 0 = Pazartesi ... 6 = Pazar
    val startMinute: Int,
    val endMinute: Int
)

@Entity(tableName = "activities")
data class ActivityItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val category: String,
    val durationMinutes: Int,
    val targetValue: String,
    val isIndoor: Boolean,
    val materials: String,
    val howToDo: String,
    val communicationBenefit: String,
    val ageGroupsCsv: String,
    val isAiGenerated: Boolean = false,
    val reflectionPrompt: String = "Bugün birbirimizi daha iyi anlamak için ne yaptık?"
)

@Entity(tableName = "scheduled_activities")
data class ScheduledActivityEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val activityId: Long,
    val activityTitle: String,
    val category: String,
    val targetValue: String,
    val durationMinutes: Int,
    val dayOfWeek: Int,
    val startMinute: Int,
    val endMinute: Int,
    val reflectionPrompt: String = "Bugün birbirimizi daha iyi anlamak için ne yaptık?",
    val isCompleted: Boolean = false,
    val completedAt: Long? = null,
    val pointsAwarded: Boolean = false,
    val participatingMemberIdsCsv: String = ""
)

@Entity(tableName = "journal_entries")
data class JournalEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val memberId: Long,
    val memberName: String,
    val mood: String,
    val feelingToday: String,
    val happyMoment: String,
    val sadMoment: String,
    val familyThought: String,
    val kindActForFamily: String,
    val tomorrowWish: String,
    val freeNote: String,
    val isSharedWithFamily: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "reflection_logs")
data class ReflectionLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val scheduledActivityId: Long,
    val activityTitle: String,
    val memberId: Long,
    val memberName: String,
    val favoritePart: String,
    val howItFelt: String,
    val learnedNew: String,
    val nextWish: String,
    val thinkingQuestion: String,
    val createdAt: Long = System.currentTimeMillis()
)
