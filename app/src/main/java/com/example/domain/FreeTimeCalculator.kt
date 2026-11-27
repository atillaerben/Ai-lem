package com.example.domain

import com.example.data.ActivityItemEntity
import com.example.data.AvailabilitySlotEntity
import com.example.data.FamilyMemberEntity

object FreeTimeCalculator {

    /**
     * Merges overlapping or adjacent intervals for a single family member.
     */
    fun mergeIntervals(intervals: List<TimeInterval>): List<TimeInterval> {
        val valid = intervals
            .filter { it.endMinute > it.startMinute }
            .sortedBy { it.startMinute }
        if (valid.isEmpty()) return emptyList()

        val merged = mutableListOf(valid.first())
        for (i in 1 until valid.size) {
            val current = valid[i]
            val last = merged.last()
            if (current.startMinute <= last.endMinute) {
                merged[merged.lastIndex] = TimeInterval(
                    startMinute = last.startMinute,
                    endMinute = maxOf(last.endMinute, current.endMinute)
                )
            } else {
                merged.add(current)
            }
        }
        return merged
    }

    /**
     * Intersects two lists of sorted merged intervals.
     */
    fun intersectLists(a: List<TimeInterval>, b: List<TimeInterval>): List<TimeInterval> {
        val result = mutableListOf<TimeInterval>()
        var i = 0
        var j = 0
        while (i < a.size && j < b.size) {
            val start = maxOf(a[i].startMinute, b[j].startMinute)
            val end = minOf(a[i].endMinute, b[j].endMinute)
            if (end > start) {
                result.add(TimeInterval(start, end))
            }
            if (a[i].endMinute < b[j].endMinute) i++ else j++
        }
        return result
    }

    /**
     * Calculates exact common free time where ALL family members are available on [day].
     * Also computes helpful alternative suggestions when no full-family overlap exists.
     */
    fun calculateForDay(
        day: DayOfWeekTr,
        members: List<FamilyMemberEntity>,
        allSlots: List<AvailabilitySlotEntity>,
        minOverlapMinutes: Int = 15
    ): DayCommonTimeSummary {
        if (members.isEmpty()) {
            return DayCommonTimeSummary(day, emptyList(), emptyList())
        }

        val daySlotsByMember = members.associate { member ->
            val memberIntervals = allSlots
                .filter { it.memberId == member.id && it.dayOfWeek == day.index }
                .map { TimeInterval(it.startMinute, it.endMinute) }
            member to mergeIntervals(memberIntervals)
        }

        // Exact intersection across ALL members
        var common: List<TimeInterval>? = null
        for ((_, intervals) in daySlotsByMember) {
            common = if (common == null) {
                intervals
            } else {
                intersectLists(common, intervals)
            }
        }
        val finalCommon = (common ?: emptyList()).filter { it.durationMinutes >= minOverlapMinutes }

        if (finalCommon.isNotEmpty()) {
            return DayCommonTimeSummary(day, finalCommon, emptyList())
        }

        // No full overlap: find best partial overlaps (e.g. N-1 members free) using sweep line
        val alternatives = findPartialOverlaps(day, daySlotsByMember, minOverlapMinutes)
        return DayCommonTimeSummary(day, emptyList(), alternatives)
    }

    private fun findPartialOverlaps(
        day: DayOfWeekTr,
        slotsByMember: Map<FamilyMemberEntity, List<TimeInterval>>,
        minDuration: Int
    ): List<AlternativeTimeSuggestion> {
        if (slotsByMember.size < 2) return emptyList()

        val timePoints = slotsByMember.values
            .flatten()
            .flatMap { listOf(it.startMinute, it.endMinute) }
            .distinct()
            .sorted()

        if (timePoints.size < 2) return emptyList()

        val rawSuggestions = mutableListOf<AlternativeTimeSuggestion>()
        for (idx in 0 until timePoints.lastIndex) {
            val start = timePoints[idx]
            val end = timePoints[idx + 1]
            if (end - start < minDuration) continue

            val available = slotsByMember.entries
                .filter { (_, intervals) -> intervals.any { it.startMinute <= start && it.endMinute >= end } }
                .map { it.key }
            val missing = slotsByMember.keys.filter { it !in available }

            if (available.size >= maxOf(2, slotsByMember.size - 1)) {
                val missingNames = missing.map { it.name }
                val note = if (missingNames.size == 1) {
                    val missingMember = missing.first()
                    val nearestGap = findNearestGapMinutes(slotsByMember[missingMember].orEmpty(), start, end)
                    if (nearestGap != null && nearestGap in 1..60) {
                        "${missingMember.name} programını $nearestGap dk kaydırabilirse tüm aile buluşabilir."
                    } else {
                        "${missingMember.name} bu aralıkta uygun değil; diğer ${available.size} kişi uygun."
                    }
                } else {
                    "${available.size} aile bireyi bu saat aralığında ortak zaman paylaşabilir."
                }
                rawSuggestions.add(
                    AlternativeTimeSuggestion(
                        dayOfWeek = day,
                        interval = TimeInterval(start, end),
                        availableMemberNames = available.map { it.name },
                        missingMemberNames = missingNames,
                        suggestionNote = note
                    )
                )
            }
        }

        // Merge consecutive suggestions with identical member sets
        val merged = mutableListOf<AlternativeTimeSuggestion>()
        for (s in rawSuggestions) {
            val prev = merged.lastOrNull()
            if (prev != null &&
                prev.interval.endMinute == s.interval.startMinute &&
                prev.availableMemberNames == s.availableMemberNames
            ) {
                merged[merged.lastIndex] = prev.copy(
                    interval = TimeInterval(prev.interval.startMinute, s.interval.endMinute)
                )
            } else {
                merged.add(s)
            }
        }

        return merged
            .sortedWith(
                compareByDescending<AlternativeTimeSuggestion> { it.availableMemberNames.size }
                    .thenByDescending { it.interval.durationMinutes }
            )
            .take(3)
    }

    private fun findNearestGapMinutes(
        memberIntervals: List<TimeInterval>,
        targetStart: Int,
        targetEnd: Int
    ): Int? {
        if (memberIntervals.isEmpty()) return null
        return memberIntervals.minOf { interval ->
            when {
                interval.endMinute <= targetStart -> targetStart - interval.endMinute
                interval.startMinute >= targetEnd -> interval.startMinute - targetEnd
                else -> 0
            }
        }
    }

    fun calculateWeeklySummary(
        members: List<FamilyMemberEntity>,
        allSlots: List<AvailabilitySlotEntity>
    ): Map<DayOfWeekTr, DayCommonTimeSummary> {
        return DayOfWeekTr.entries.associateWith { day ->
            calculateForDay(day, members, allSlots)
        }
    }
}

object ActivityRecommender {
    /**
     * Recommends 3 distinct activities tailored to the family's age groups, preferred categories,
     * interests, and available common free time duration.
     */
    fun recommendTopThree(
        activities: List<ActivityItemEntity>,
        members: List<FamilyMemberEntity>,
        availableMinutes: Int,
        preferredIndoor: Boolean? = null
    ): List<ActivityItemEntity> {
        if (activities.isEmpty()) return emptyList()

        val familyAgeGroups = members.map { it.ageGroup }.toSet()
        val preferredCategories = members
            .flatMap { it.preferredCategoriesCsv.split(",").map(String::trim) }
            .filter { it.isNotBlank() }
            .toSet()
        val maxDuration = if (availableMinutes > 0) availableMinutes else 60

        val scored = activities.map { activity ->
            var score = 0
            if (activity.durationMinutes <= maxDuration) {
                score += 40
                if (activity.durationMinutes >= maxDuration / 3) score += 10
            } else {
                score -= 20
            }

            val activityAges = activity.ageGroupsCsv.split(",").map(String::trim).toSet()
            val matchedAges = familyAgeGroups.count { it in activityAges }
            score += matchedAges * 12

            if (activity.category in preferredCategories) {
                score += 18
            }

            if (preferredIndoor != null && activity.isIndoor == preferredIndoor) {
                score += 12
            }

            if (activity.isAiGenerated) {
                score += 15
            }

            activity to score
        }.sortedByDescending { it.second }

        // Ensure 3 varied categories/values when possible
        val picked = mutableListOf<ActivityItemEntity>()
        val usedCategories = mutableSetOf<String>()
        for ((activity, _) in scored) {
            if (picked.size == 3) break
            if (activity.category !in usedCategories) {
                picked.add(activity)
                usedCategories.add(activity.category)
            }
        }
        for ((activity, _) in scored) {
            if (picked.size == 3) break
            if (activity !in picked) {
                picked.add(activity)
            }
        }
        return picked
    }
}
