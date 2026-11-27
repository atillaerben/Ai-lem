package com.example

import com.example.data.AvailabilitySlotEntity
import com.example.data.FamilyMemberEntity
import com.example.data.ScheduledActivityEntity
import com.example.data.SeedData
import com.example.domain.ActivityCategory
import com.example.domain.AgeGroup
import com.example.domain.BadgeEngine
import com.example.domain.DayOfWeekTr
import com.example.domain.FreeTimeCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AilemCoreUnitTest {

    private val sampleMembers = listOf(
        FamilyMemberEntity(1, "Ayşe", "Anne", AgeGroup.AGE_18_PLUS.label, "#D96846", "", ""),
        FamilyMemberEntity(2, "Mehmet", "Baba", AgeGroup.AGE_18_PLUS.label, "#4A8B7C", "", ""),
        FamilyMemberEntity(3, "Deniz", "Çocuk (10)", AgeGroup.AGE_10_13.label, "#D4912A", "", ""),
        FamilyMemberEntity(4, "Ece", "Çocuk (13)", AgeGroup.AGE_10_13.label, "#7C6BA8", "", "")
    )

    @Test
    fun commonFreeTime_matchesPromptExampleExactly_1900to2000() {
        // Anne: 18.00-20.00, Baba: 19.00-21.00, Çocuk 1: 18.30-20.30, Çocuk 2: 19.00-20.00
        val slots = listOf(
            AvailabilitySlotEntity(1, memberId = 1, dayOfWeek = 0, startMinute = 18 * 60, endMinute = 20 * 60),
            AvailabilitySlotEntity(2, memberId = 2, dayOfWeek = 0, startMinute = 19 * 60, endMinute = 21 * 60),
            AvailabilitySlotEntity(3, memberId = 3, dayOfWeek = 0, startMinute = 18 * 60 + 30, endMinute = 20 * 60 + 30),
            AvailabilitySlotEntity(4, memberId = 4, dayOfWeek = 0, startMinute = 19 * 60, endMinute = 20 * 60)
        )

        val summary = FreeTimeCalculator.calculateForDay(DayOfWeekTr.PAZARTESI, sampleMembers, slots)
        assertTrue(summary.hasCommonTime)
        assertEquals(1, summary.commonIntervals.size)
        assertEquals("19.00 - 20.00", summary.commonIntervals.first().formatRange())
        assertEquals(60, summary.totalCommonMinutes)
    }

    @Test
    fun noFullOverlap_producesAlternativeTimeSuggestions() {
        val slots = listOf(
            AvailabilitySlotEntity(1, memberId = 1, dayOfWeek = 1, startMinute = 18 * 60, endMinute = 20 * 60),
            AvailabilitySlotEntity(2, memberId = 2, dayOfWeek = 1, startMinute = 19 * 60 + 30, endMinute = 21 * 60),
            AvailabilitySlotEntity(3, memberId = 3, dayOfWeek = 1, startMinute = 17 * 60, endMinute = 19 * 60),
            AvailabilitySlotEntity(4, memberId = 4, dayOfWeek = 1, startMinute = 18 * 60, endMinute = 20 * 60 + 30)
        )

        val summary = FreeTimeCalculator.calculateForDay(DayOfWeekTr.SALI, sampleMembers, slots)
        assertFalse(summary.hasCommonTime)
        assertTrue(summary.alternativeSuggestions.isNotEmpty())
        assertEquals(3, summary.alternativeSuggestions.first().availableMemberNames.size)
    }

    @Test
    fun badgeEngine_awardsOnlyCompletedActivitiesAndUnlocksExpectedBadges() {
        val scheduled = listOf(
            ScheduledActivityEntity(
                id = 1, activityId = 1, activityTitle = "Empati 1",
                category = ActivityCategory.SOHBET.label, targetValue = "Empati ve Sevgi",
                durationMinutes = 20, dayOfWeek = 0, startMinute = 1140, endMinute = 1160,
                isCompleted = true, pointsAwarded = true
            ),
            ScheduledActivityEntity(
                id = 2, activityId = 3, activityTitle = "Birlikte Üretiyoruz",
                category = ActivityCategory.KITAP_SANAT.label, targetValue = "İş Birliği ve Empati",
                durationMinutes = 40, dayOfWeek = 2, startMinute = 1140, endMinute = 1180,
                isCompleted = true, pointsAwarded = true
            ),
            ScheduledActivityEntity(
                id = 3, activityId = 7, activityTitle = "Henüz Tamamlanmadı",
                category = ActivityCategory.DOGA.label, targetValue = "Empati",
                durationMinutes = 45, dayOfWeek = 5, startMinute = 660, endMinute = 705,
                isCompleted = false, pointsAwarded = false
            )
        )

        val badges = BadgeEngine.evaluateBadges(scheduled)
        assertTrue(badges.first { it.id == "ilk_adim" }.isUnlocked)
        assertTrue(badges.first { it.id == "birlikte_60_dk" }.isUnlocked)
        assertTrue(badges.first { it.id == "birlikte_uretiyoruz" }.isUnlocked)
        assertFalse(badges.first { it.id == "aile_kasifleri" }.isUnlocked)
        assertFalse(badges.first { it.id == "empati_elcisi" }.isUnlocked)
    }

    @Test
    fun seedData_containsAtLeast20ActivitiesAcrossAllCategories() {
        val activities = SeedData.defaultActivities()
        assertTrue("Expected at least 20 activities", activities.size >= 20)
        val categoriesPresent = activities.map { it.category }.toSet()
        assertEquals(ActivityCategory.entries.size, categoriesPresent.size)
    }

    @Test
    fun familyProfile_mapsRoundTripAndFindsSharedInterests() {
        val m1 = com.example.domain.FamilyMemberProfile(
            id = 1L,
            name = "Ayşe",
            roleLabel = "Anne",
            ageGroup = AgeGroup.AGE_18_PLUS,
            avatarColorHex = "#D96846",
            interests = listOf("Kitap okuma", "Doğa yürüyüşü", "Origami"),
            preferredCategories = listOf(ActivityCategory.KITAP_SANAT, ActivityCategory.DOGA)
        )
        val m2 = com.example.domain.FamilyMemberProfile(
            id = 2L,
            name = "Deniz",
            roleLabel = "Çocuk",
            ageGroup = AgeGroup.AGE_10_13,
            avatarColorHex = "#D4912A",
            interests = listOf("Kutu oyunları", "Origami", "Doğa yürüyüşü"),
            preferredCategories = listOf(ActivityCategory.OYUN, ActivityCategory.DOGA)
        )

        val roundTripped = com.example.domain.buildFamilyProfile(
            family = com.example.data.FamilyEntity(name = "Güneş Ailesi", isOnboardingComplete = true),
            members = listOf(m1.toEntity(), m2.toEntity())
        )

        assertEquals("Güneş Ailesi", roundTripped.familyName)
        assertEquals(2, roundTripped.members.size)
        assertEquals(listOf(AgeGroup.AGE_10_13, AgeGroup.AGE_18_PLUS), roundTripped.representedAgeGroups())
        assertTrue("Origami" in roundTripped.sharedInterests())
        assertTrue("Doğa yürüyüşü" in roundTripped.sharedInterests())
        assertFalse("Kutu oyunları" in roundTripped.sharedInterests())
    }
}
